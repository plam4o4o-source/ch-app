# TEMPORARY (debug/w30-check; results in emulator-results/v155check): emulator check of the 1.2.55 release candidate
# 22b505eb (wave35/integ) against release 1.2.54 (main 4f3b0ebe). New in the candidate: the „Моето“ redesign — reader
# header card (tap → the card, shared element), „Днес“ (all good / due soon / due today / overdue, „Удължи“), „Сега чета“
# with due rings, three quick actions + a compact list, „Членство“ (library + chitalishte), the year card big in Dec/Jan
# else a slim band with „Сподели годината“, guest hero, staggered entrance once a day, pull-to-refresh with shevitsa,
# reading stats + donut hidden on poor data + count-up / stitched bars, reading goal (set / edit / remove, reached),
# badges (+ sheet), „Преди година четеше…“, „Следваща книга за теб“.
# Loaded by run.sh after w34c.sh; uses the functions of the older parts (w34c: bring_up, count_swipes, burst, set_date34,
# w34_cfg, own_spec …). Builds (one throwaway key, x86_64 added): app.apk = 1.2.55 prodRelease (2001500), app-base.apk =
# 1.2.54 prodRelease (2001400), app-devstamp.apk = devDebug 1.2.55 with w35-devstamp.py (demo reader „Тихомир Демо
# Читател“, no FLAG_SECURE, the demo renewal confirmed at once, loan-state flags), app-dev-base.apk / app-dev-ns.apk =
# devDebug 1.2.54 / 1.2.55 with --nosecure (the upgrade with the reader, the „Моето“ opening times).
# Parts (names ending in 26 — API 26, in 36x — API 36; phone pixel_6 1080x2400 at 420 dpi):
#   w35f_26 / w35f_36x — A: release, guest „Моето“ (rotation, font 1.3 / 2.0), then the older crawl
#   w35rl_36x / w35rd_36x / w35rn_36x / w35rm_36x — B + F: the signed-in hub (devstamp) in Яворец light (owner set),
#       dark, Нощ (+ Нощ dark; owner Нощ set), reduced motion; w35r_26 — API 26 with rotation and font 2.0
#   w35t_36x           — A / F: tablet 1600x2560 at 320 dpi (devstamp signed in, guest), landscape and portrait
#   w35c_36x           — C: cold start 1.2.54 against 1.2.55 (20 + 20 per mode); „Моето“ opening (devDebug, reader)
#   w35u_36x           — D: release upgrade with guest data; w35d_26 / w35d_36x — devDebug upgrade with the reader
# Nothing reaches the library: „Удължи“ only in the devstamp demo build with the demo reader signed in; no e-mail, no
# join, no member-card sign-in.
W35C_PARTS=" w35gl_36x w35gn_36x w35f_26 w35f_36x w35rl_36x w35rd_36x w35rn_36x w35rm_36x w35r_26 w35t_36x w35c_36x w35u_36x w35d_26 w35d_36x "
W20_PARTS="$W20_PARTS $W35C_PARTS"
W35=$H_/w35c.py
OCT_DATE=101510002026.00          # 15.10.2026 — the year band slim, the goal for 2026 in progress
NEXT_DAY=121910002026.00
# the owner sets (full size): ~22 phone light, ~7 Нощ
OWN_LIGHT35="01-hub-top 02-today-overdue 03-today-due-soon 04-today-due-today 05-today-all-good 06-today-renew 07-now-reading 08-quick-actions 09-membership 10-year-big 11-year-band 12-year-share 13-reading-stats 14-entrance-mid 15-goal-unset 16-goal-sheet 17-goal-progress 18-goal-reached 19-badges 20-badge-sheet 21-year-ago 22-next-book 23-refresh-mid 24-card-fly 25-guest-hub"
OWN_NIGHT35="01-hub-top 02-today-overdue 07-now-reading 13-reading-stats 17-goal-progress 19-badges 25-guest-hub"

# ---------------------------------------------------------------- helpers
hshot() {  # $1 — name: a full screenshot → shots/owner/$OWN_DIR/$1 (when in OWN_ONLY) or shots/hub/$CFG35/$1; texts logged
  local d
  if [ -n "$OWN_DIR" ] && case " ${OWN_ONLY:-} " in *" $1 "*) true;; *) false;; esac; then d=owner/$OWN_DIR; else d=hub/$CFG35; fi
  shot $d/$1 >/dev/null
  dump; log "SHOT $d/$1: $(texts 12 | cut -c1-330)"
}
card_closed() {  # run 1: a fling that started on the header card opened the card screen — closed here
  dump; if has 'content-desc="(Затвори|Close)"' && has 'Покажи картата|Show card'; then log "(the card screen was open — closed)"; back 1.5; dump; fi
}
hub_top() {  # flings down from the lower half (never on the header card) → the top of the hub
  local i; for i in 1 2 3 4 5 6 7 8; do a input swipe $((W/2)) $((H*55/100)) $((W/2)) $((H*95/100)) 150; sleep 0.3; done; sleep 1; card_closed
}
loans_closed() {  # run 2: the light tour ended up on „Моите книги“ (pushed from the hub) — back to the hub
  dump; if has 'text="Взета на' && ! has 'text="(ДНЕС|Днес)"'; then log "(the loans screen was open — back)"; back 1.5; dump; fi
}
hub_open() {  # „Моето“ from the top (run 1: four flings did not reach the top of the long hub)
  ready >/dev/null; tab my >/dev/null; sleep 3; card_closed; loans_closed; hub_top
}
sbtn() {  # a button of the goal sheet → P_FOUND (run 2: bring_up swiped inside the sheet and closed it) — no swipe down
  P_FOUND=""; dump; P_FOUND=$(xy text "$1")
  if [ -z "$P_FOUND" ]; then a input swipe $((W/2)) $((H*80/100)) $((W/2)) $((H*55/100)) 600; sleep 1.2; dump; P_FOUND=$(xy text "$1"); fi
  [ -n "$P_FOUND" ] || { log "SHEET '$1': not found: $(texts 14 | cut -c1-300)"; return 1; }
}
bring_up2() {  # bring_up for a text OR a content-desc (the share icon of the year band has only a content-desc)
  local i y
  P_FOUND=""
  for i in $(seq 1 ${2:-14}); do
    dump; P_FOUND=$(xy text "$1" --maxy $((H*88/100))); [ -n "$P_FOUND" ] || P_FOUND=$(xy content-desc "$1" --maxy $((H*88/100)))
    if [ -n "$P_FOUND" ]; then
      y=${P_FOUND#* }; [ $y -ge $((H*12/100)) ] && return 0
    fi
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1
  done
  return 1
}
hub_refresh() {  # pull to refresh on „Моето“ (refreshes the profile and the loans), then wait
  loans_closed; hub_top; a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*88/100)) 1200; sleep 6; card_closed
}
hub_flags() {  # the loan-state flags: $@ — the flags to switch on (all others off)
  local f
  for f in demo-calm demo-soon demo-today demo-noloans; do dflag off $f >/dev/null; done
  for f in "$@"; do dflag on $f >/dev/null; done
  log "FLAGS loans: [$*]"
}
elements() {  # $1 — label: the hub scrolled from top to bottom; which new elements were seen (texts) + screenshots
  local i seen="" e all=""
  hub_open
  : > $OUT/hub-$1.txt; rm -f $OUT/ui-prev.xml
  # run 1: the dump of the hub holds every node (a scrolling Column), so equal dumps did not mean the end — 10 swipes
  for i in $(seq 0 10); do
    dump; grep -oE '(text|content-desc)="[^"]+"' $OUT/ui.xml >> $OUT/hub-$1.txt
    shot hub/$CFG35/scroll-$1-$(printf %02d $i) >/dev/null
    a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*35/100)) 600; sleep 1.5
  done
  for e in 'Днес' 'Всичко е наред|Срокът наближава|Просроч|просроч' 'Сега чета' '"Карта"' '"Книги"' 'Искам да прочета' 'Членство' 'Библиотеката · статус' 'Читалището · ' 'Моята читателска година|Сподели годината' 'Моето четене' 'книги тази година|книга тази година' 'Цел за|Постави цел' 'Значки' 'Преди година четеше' 'Следваща книга за теб' 'Известия' 'Прочетени книги' 'Моят профил'; do
    grep -qiE "$e" $OUT/hub-$1.txt && all="$all ✓$e" || all="$all ✗$e"
  done
  log "ELEMENTS $1 ($CFG35, after $i swipes):$all"
  log "ELEMENTS $1 donut „По раздели“: $(grep -qE 'По раздели' $OUT/hub-$1.txt && echo shown || echo hidden)"
  hub_top
}
gbtn() {  # tap the first node matching $1 (find.py syntax; a text or a content-desc), scrolled into view → 0
  bring_up2 "$1" 8 || { log "TAP '$1': not found"; return 1; }
  a input tap $P_FOUND; sleep 2
}

# ---------------------------------------------------------------- the signed-in hub tour
hub_tour() {  # $1 — config label (light, dark, night, nightdark, reduced, rot), $2 — full | short
  local C=$1 M=${2:-full} p
  CFG35=$C
  sec "H-$C. „Моето“ signed in ($(cfg_desc)): every element, the „Днес“ states, the goal, the badges, the year band"
  mark h-$C
  hub_flags
  hub_open; hub_refresh; sleep 2
  hshot 01-hub-top; rchk hub-top-$C
  elements top-$C
  # „Днес“ states (demo loans shaped by the flags; pull to refresh reloads the loans)
  hshot 02-today-overdue
  if [ $M = full ] || [ $C = night ] || [ $C = reduced ]; then
    hub_flags demo-soon; hub_refresh; hshot 03-today-due-soon
    if [ $M = full ]; then
      # „Удължи“ on the „Днес“ card (demo only — the guard checks the demo build and the demo reader)
      if w34_guard_demo; then
        hub_open; dump; p=$(xy text '=Удължи|=Renew' --maxy $((H*85/100)))
        if [ -n "$p" ]; then a input tap $p; burst 06-today-renew 8; [ -n "$OWN_DIR" ] || mv $OUT/shots/owner/cand/06-today-renew $OUT/shots/burst-06-today-renew-$C 2>/dev/null
          dump; log "RENEW-TODAY $C: $(texts 10 | cut -c1-260)"; else log "RENEW-TODAY $C: no „Удължи“ on the card: $(texts 10 | cut -c1-200)"; fi
      fi
      hub_flags demo-soon demo-today; hub_refresh; hshot 04-today-due-today
    fi
    hub_flags demo-calm; hub_refresh; hshot 05-today-all-good
    [ $M = full ] && { hub_flags demo-noloans; hub_refresh; hshot 05b-today-no-loans; }
    hub_flags; hub_refresh
  fi
  # the parts of the hub, each brought up
  hub_open
  bring_up 'Сега чета' 10 && { hshot 07-now-reading; rchk shelf-$C; }
  hub_open; bring_up 'Искам да прочета' 10 && hshot 08-quick-actions
  hub_open; bring_up 'Членство' 14 && { hshot 09-membership; rchk membership-$C; }
  hub_open; bring_up 'Моята читателска година|Сподели годината' 14 && hshot 10-year-big
  hub_open; bring_up 'Моето четене' 16 && { hshot 13-reading-stats; rchk stats-$C; }
  hub_open; bring_up 'Значки' 18 && hshot 19-badges
  if [ $M = full ] && bring_up 'Значки' 2; then
    dump; p=$(python3 $W35 below $OUT/ui.xml 'Значки' 2>/dev/null)
    [ -n "$p" ] && { a input tap $p; sleep 2; hshot 20-badge-sheet; back 1.5; }
  fi
  hub_open; bring_up 'Преди година четеше' 20 && hshot 21-year-ago
  hub_open; bring_up 'Следваща книга за теб' 22 && hshot 22-next-book
  hub_open; bring_up 'Цел за|Постави цел' 20 && hshot 15b-goal-december
  # pull-to-refresh mid-frame and the header card → the card (shared element)
  if [ $M = full ] || [ $C = night ]; then
    hub_open; ( a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*90/100)) 2500 & ); burst 23-refresh-mid 6; sleep 4
    [ -n "$OWN_DIR" ] || mv $OUT/shots/owner/cand/23-refresh-mid $OUT/shots/burst-23-refresh-mid-$C 2>/dev/null
    hub_open; dump; p=$(xy text 'Тихомир Демо Читател' --maxy $((H*40/100)))
    [ -n "$p" ] && { a input tap $p; burst 24-card-fly 8; sleep 2; dump; log "CARD $C: $(texts 6 | cut -c1-160)"; rchk card-$C; back 2; }
    [ -n "$OWN_DIR" ] || mv $OUT/shots/owner/cand/24-card-fly $OUT/shots/burst-24-card-fly-$C 2>/dev/null
  fi
  leave
  log "H-$C: $(since_fatal h-$C)"
}
hub_october() {  # $1 — config: 15.10.2026 — the slim year band, „Сподели годината“, the goal for 2026, the staggered entrance
  local C=$1 p
  CFG35=$C
  sec "H2-$C. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day"
  mark h2-$C
  w29_tz; set_date34 $OCT_DATE; w29_sysdlg
  a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 7; dismiss; ready >/dev/null; sleep 1; dump
  if [ -z "${OCT_GOAL_ONLY:-}" ]; then
  # the staggered entrance (the first opening of „Моето“ that day)
  a input tap $(python3 $H_/find.py $OUT/ui.xml --tab '=My library|=Моето' '=More|=Още'); burst 14-entrance-mid 8
  [ -n "$OWN_DIR" ] || mv $OUT/shots/owner/cand/14-entrance-mid $OUT/shots/burst-14-entrance-mid-$C 2>/dev/null
  log "ENTRANCE $C (first opening on 15.10): $(python3 $W35 still $OUT/shots/owner/cand/14-entrance-mid $OUT/shots/burst-14-entrance-mid-$C 2>&1 | tail -1)"
  sleep 2; tab home >/dev/null; sleep 2; dump
  a input tap $(python3 $H_/find.py $OUT/ui.xml --tab '=My library|=Моето' '=More|=Още'); burst 14b-entrance-again 5
  log "ENTRANCE $C (second opening the same day — expected without the entrance): $(python3 $W35 still $OUT/shots/owner/cand/14b-entrance-again 2>&1 | tail -1)"
  mv $OUT/shots/owner/cand/14b-entrance-again $OUT/shots/burst-14b-entrance-again-$C 2>/dev/null
  hub_open; elements oct-$C
  hub_open; bring_up2 'Сподели годината' 14 && { hshot 11-year-band; a input tap $P_FOUND; sleep 5; hshot 12-year-share; log "SHARE $C: front $(fg)"; back 2; dump; has "package=\"$PKG\"" || back 2; }
  hub_open; bring_up 'Моето четене' 16 && hshot 13b-reading-stats-oct
  fi
  # the goal: unset → the sheet → 52 (progress) → edit → 6 (reached) → remove
  hub_open
  if bring_up 'Постави цел' 20; then
    hshot 15-goal-unset
    a input tap $P_FOUND; sleep 2.5; hshot 16-goal-sheet
    tap text 'по една на седмица' >/dev/null; sleep 1
    sbtn '=Запази целта' && { a input tap $P_FOUND; sleep 2.5; bring_up 'Цел за' 4; hshot 17-goal-progress; log "GOAL $C set: $(grep -oE 'text="(Цел за [0-9]+|[0-9]+ от [0-9]+[^"]*|Промени целта)"' $OUT/ui.xml | tr '\n' ' ')"; }
    if gbtn '=Промени целта'; then
      sleep 1.5; tap text 'по една на два месеца' >/dev/null; sleep 1; dump
      sbtn '=Запази целта' && { a input tap $P_FOUND; burst 18-goal-reached 10; [ -n "$OWN_DIR" ] || mv $OUT/shots/owner/cand/18-goal-reached $OUT/shots/burst-18-goal-reached-$C 2>/dev/null; }
      sleep 2; bring_up 'Целта е постигната|Цел за' 4; hshot 18b-goal-reached-after
      rchk goal-$C
      a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 7; dismiss; hub_open; bring_up 'Целта е постигната|Цел за' 20
      log "GOAL $C after a restart: $(grep -oE 'text="(Целта е постигната!|Цел за [0-9]+|[0-9]+ от [0-9]+|Браво[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"
      if gbtn '=Промени целта' && sbtn '=Премахни целта'; then a input tap $P_FOUND; sleep 2; bring_up 'Постави цел|Цел за' 6; log "GOAL $C removed: $(grep -oE 'text="(Постави цел|Цел за [0-9]+)"' $OUT/ui.xml | tr '\n' ' ')"; hshot 15c-goal-removed; fi
    fi
  else log "GOAL $C: no „Постави цел“ on 15.10"; fi
  ft_date_restore; ft_app_restart
  log "H2-$C: $(since_fatal h2-$C)"
}
guest_hub() {  # $1 — config: sign out (diary kept) → the guest hub; sign in again
  local C=$1
  CFG35=$C
  sec "G-$C. The guest hub (signed out): sample card, three benefits, one „Вход“"
  mark g-$C
  dv_signout keep g-$C >/dev/null
  hub_open; hshot 25-guest-hub; rchk guest-$C
  elements guest-$C
  log "GUEST $C: benefits $(grep -cE 'Сроковете на книгите ти|Напомняне, преди да изтече|Прочетените книги и твоята' $OUT/hub-guest-$C.txt), title $(grep -qE 'Твоята читателска карта — в телефона' $OUT/hub-guest-$C.txt && echo shown || echo ABSENT), „Вход“ $(grep -cE 'text="Вход"' $OUT/hub-guest-$C.txt)"
  w33_signin back-$C no
}
font_hub() {  # $1 — font scale: the signed-in hub with large text
  CFG35=font-$1
  sec "FONT-$1. „Моето“ with font_scale $1"
  a settings put system font_scale $1; sleep 2; ft_app_restart
  elements font$1
  hub_open; bring_up 'Членство' 14; shot hub/font-$1/membership >/dev/null
  a settings put system font_scale 1.0; sleep 2; ft_app_restart
}
r35_install() {
  use_pkg $DEVSTAMP_PKG
  timeout 180 adb install -r app-devstamp.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  log "installed devstamp: $(cat apk-devstamp-ref.txt 2>/dev/null); $(ver)"
  CAND="$(cut -d' ' -f2 apk-devstamp-ref.txt 2>/dev/null)-devstamp"
  ft_app_restart; warmup
}
part_w35r() {
  local C C2=""
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  REC_HOW=emu
  r35_install
  case $PART in w35rl*) C=light;; w35rd*) C=dark;; w35rn*) C=night; C2=nightdark;; w35rm*) C=reduced;; *) C=rot;; esac
  RM=""; [ $C = reduced ] && RM=reduced
  OWN_DIR=""; OWN_ONLY=""; [ "$SDK" -ge 34 ] && case $C in light) OWN_DIR=phone-light; OWN_ONLY="$OWN_LIGHT35";; night) OWN_DIR=phone-night; OWN_ONLY="$OWN_NIGHT35";; esac
  [ $C = rot ] && ROTCHK=1
  w34_cfg $([ $C = rot ] && echo light || echo $C)
  w33_signin r-$C no || log "R-$C: sign-in FAILED"
  case $C in
    light) t_ok tour && hub_tour $C full; t_ok oct && hub_october $C; t_ok guest && guest_hub $C; t_ok font && { font_hub 1.3; font_hub 2.0; };;
    rot) t_ok tour && hub_tour $C full; t_ok oct && hub_october $C; t_ok guest && guest_hub $C; ROTCHK=0; t_ok font && font_hub 2.0;;
    *) t_ok tour && hub_tour $C short; t_ok oct && hub_october $C; t_ok guest && guest_hub $C;;
  esac
  ROTCHK=0
  if [ -n "$C2" ] && t_ok "$C2"; then
    [ -n "$OWN_DIR" ] && OWN_DIR=phone-night-dark
    OWN_ONLY="01-hub-top 07-now-reading 13-reading-stats 19-badges"
    w34_cfg $C2
    hub_tour $C2 short
    dark no
  fi
  anims 1
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^ELEMENTS|^GOAL|^ENTRANCE|^SHARE|^GUEST|^RENEW-TODAY|^CARD|^SHOT owner' $SUM | cut -c1-420 > $OUT/h-summary.txt
  w30_end
}

# ---------------------------------------------------------------- A: release (guest) and tablet
part_w35f() {
  local t
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1; mark w30c; ime_init
  warmup
  w30_cfg fn; DENS=$(dens); OWN_DIR=""; CFG35=release-guest
  sec "N0. „Моето“ as a guest on the release build ($CAND): every element, rotation, font 1.3 / 2.0, pull to refresh, the links"
  ROTCHK=1
  hub_open; hshot guest-top; rchk guest-hub
  elements release-guest
  hub_refresh; hshot guest-after-refresh
  for t in '=Карта' '=Искам да прочета' '=Членство' 'Библиотеката · ' 'Читалището · ' '=Вход'; do
    hub_open; if bring_up "$t" 12; then a input tap $P_FOUND; sleep 3; dump; log "LINK '$t' → $(texts 5 | cut -c1-160)"; rchk link-$(echo "$t" | tr -dc 'a-zA-Z0-9' | head -c 8)x; back 2; leave; fi
  done
  ROTCHK=0
  font_hub 1.3; font_hub 2.0
  sec "F0. Tabs: Начало, Каталог, Моето, Новини, Още ($CAND)"
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap tab-$t 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 400; cap tab-$t-2 1.5; top_of; done
  t_ok crawl && crawl_section
  t_ok book && book_section
  t_ok misc && misc_section
  t_ok join2 && w27_join2
  t_ok search && w27_search
  w30_end
}
part_w35t() {
  helper_install
  anims 1; mark w30c; ime_init
  [ -f app-devstamp.apk ] || { w30_end; return; }
  REC_HOW=emu
  sec "T0. Tablet 1600x2560 px at density 320, the signed-in hub (devstamp) in landscape and portrait, rotation"
  a wm size 1600x2560; a wm density 320; sleep 4
  r35_install
  w34_cfg light; DENS=$(dens)
  w33_signin t no
  OWN_DIR=tablet; OWN_ONLY="01-hub-top 07-now-reading 13-reading-stats 19-badges 25-guest-hub"
  rot 1; ft_app_restart; dims; log "TABLET landscape: $(cfg_desc)"
  ROTCHK=1
  hub_tour tablet-land short
  ROTCHK=0
  rot 0; sleep 3; ft_app_restart; dims; OWN_DIR=tablet-port
  hub_tour tablet-port short
  guest_hub tablet-port
  t_ok rot && { w30_cfg tablet-rot; t_rotations; }
  rot 0; a wm size reset; a wm density reset; sleep 3; dims
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

# ---------------------------------------------------------------- C: cold start and the opening of „Моето“
my_open_round() {  # $1 — base | new: devDebug with the demo reader; 6 openings of „Моето“ (3 fresh, 3 after > 3 min)
  local L=$1 apk ref i t0 t
  case $L in base) apk=app-dev-base.apk; ref=apk-dev-base-ref.txt;; *) apk=app-dev-ns.apk; ref=apk-dev-ns-ref.txt;; esac
  sec "C-my-$L. $(cut -c1-60 $ref): opening „Моето“ (tap → the reader's name in a dump; gfxinfo of the opening)"
  use_pkg $DEVSTAMP_PKG
  a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r $apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  ft_app_restart; warmup
  w33_signin my-$L no
  for i in 1 2 3 4 5 6; do
    [ $i = 4 ] && { log "C-my-$L: waiting 200 s (the loans cache older than 3 min)"; tab home >/dev/null; sleep 200; }
    a am force-stop $PKG; sleep 2; launch >/dev/null; sleep 7; dismiss; ready >/dev/null; sleep 2; dump
    a dumpsys gfxinfo $PKG reset >/dev/null 2>&1
    t0=$(now_ms)
    a input tap $(python3 $H_/find.py $OUT/ui.xml --tab '=My library|=Моето' '=More|=Още')
    waitfor 'Тихомир Демо Читател' 15 >/dev/null; t=$WAITED
    sleep 4; a dumpsys gfxinfo $PKG > $OUT/gfx-my-$L-$i.txt 2>/dev/null
    log "MYOPEN $L #$i$([ $i -ge 4 ] && echo ' (cache > 3 min)'): name in a dump after $t ms; $(python3 $W34 jank $OUT/gfx-my-$L-$i.txt)"
  done
  a am force-stop $PKG; use_pkg org.chyavorec.app
}
part_w35c() {
  local L
  helper_install
  a am force-stop $PKG
  anims 1; mark w30c
  [ -f app-base.apk ] || log "app-base.apk MISSING — no 1.2.54 to compare"
  w30_cfg cs; CAND_SAVE=$CAND
  for L in base-1 new-1 new-2 base-2 base-3 new-3 new-4 base-4; do t_ok "cs $L" && { cs_round $L; CAND=$CAND_SAVE; }; done
  sec "C9. Cold start summary (TotalTime of am start -W, ms; 20 per build and mode when every round ran)"
  cat $OUT/start-base-*-installed.txt > $OUT/start-base-installed-all.txt; cat $OUT/start-new-*-installed.txt > $OUT/start-new-installed-all.txt
  cat $OUT/start-base-*-sp.txt > $OUT/start-base-sp-all.txt; cat $OUT/start-new-*-sp.txt > $OUT/start-new-sp-all.txt
  for f in base-installed-all new-installed-all base-sp-all new-sp-all; do python3 $H_/parse.py starts $OUT/start-$f.txt "$f" | tee -a $SUM; done
  for L in base new; do t_ok "my $L" && my_open_round $L; done
  grep -h '^START \|^MYOPEN ' $SUM | cut -c1-240 > $OUT/cs-summary.txt
  w30_end
}

# ---------------------------------------------------------------- D: upgrade 1.2.54 → 1.2.55
part_w35u() {
  local r s
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c
  sec "U0. Install 1.2.54 ($(cut -c1-90 apk-base-ref.txt)) — fresh; bells, want list, Шевица, a self card? (guest)"
  inst app-base.apk base apk-base-ref.txt || { w30_end; return; }
  CAND=1.2.54; w30_cfg base; DENS=$(dens)
  launch >/dev/null; sleep 8; dismiss; ready; dims; warmup
  bell_set "$T_SIL" b-bell-ignazhden; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added"; want_add "$BOOK_GRP" && log "WANT: $INV_GRP added"
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.54: $(pal_info)"; leave; fi
  a am force-stop $PKG; sleep 2
  sec "U2. adb install -r of 1.2.55, the first launch, „Моето“"
  mark upd-first
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt); w30_cfg upgraded; CFG35=upgraded; OWN_DIR=""
  launch >/dev/null; sleep 10; wn36 01-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub_open; hshot upgraded-guest-hub; elements upgraded
  ev_open "$T_SIL" && { s=$(bell_state); log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then log "WANT list on 1.2.55: $(texts 14 | cut -c1-300)"; fi; leave
  if pal_picker; then log "UPGRADE palette: $(pal_info) (expected Шевица)"; leave; fi
  log "UPGRADE: $(since_fatal upd-first)"
  w30_end
}
part_w35d() {
  local r s
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1; mark w30c; ime_init
  [ -f app-dev-base.apk ] && [ -f app-dev-ns.apk ] || { log "dev apks missing"; w30_end; return; }
  REC_HOW=emu
  use_pkg $DEVSTAMP_PKG
  a am force-stop $PKG; timeout 60 adb uninstall $PKG >/dev/null 2>&1
  timeout 180 adb install -r app-dev-base.apk 2>&1 | tail -1
  a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS
  CAND=1.2.54-dev; launch >/dev/null; sleep 8; dismiss; ready; dims; warmup
  w30_cfg dev-base; DENS=$(dens)
  sec "D1. On 1.2.54 devDebug: the demo reader signed in, a bell, want list ×2, palette Шевица"
  w33_signin base no || log "D1: sign-in FAILED"
  bell_set "$T_SIL" d-bell-ignazhden; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added"; want_add "$BOOK_GRP" && log "WANT: $INV_GRP added"
  if pal_picker; then pal_set shevitsa; log "PALETTE on 1.2.54: $(pal_info)"; leave; fi
  hub_open; shot hub/dev-base/hub-1.2.54 >/dev/null
  a am force-stop $PKG; sleep 2
  sec "D2. adb install -r of the 1.2.55 devDebug: the first launch, „Моето“ (no goal yet — the goal store is new)"
  mark dupd
  r=$(timeout 180 adb install -r app-dev-ns.apk 2>&1 | tr -d '\r' | tail -1); log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f2 apk-dev-ns-ref.txt 2>/dev/null)-dev; w30_cfg dev-upgraded; CFG35=dev-upgraded; OWN_DIR=""
  launch >/dev/null; sleep 10; wn36 d-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  dismiss; ready >/dev/null
  hub_open; hshot upgraded-hub-top
  log "D2 Моето: $(has 'Тихомир Демо Читател' && echo 'still SIGNED IN' || echo 'NOT signed in')"
  elements upgraded
  hub_open; bring_up 'Цел за|Постави цел' 20 && { hshot upgraded-goal; log "D2 goal: $(grep -oE 'text="(Постави цел|Цел за [0-9]+|Започва на 1 януари[^"]*)"' $OUT/ui.xml | tr '\n' ' ')"; }
  ev_open "$T_SIL" && { s=$(bell_state); log "D3 bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then log "D3 want list: $(texts 14 | cut -c1-300)"; fi; leave
  if pal_picker; then log "D3 palette: $(pal_info) (expected Шевица)"; leave; fi
  log "DEV UPGRADE: $(since_fatal dupd)"
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

# ---------------------------------------------------------------- run 3: the owner shots run 2 missed
part_w35g() {  # w35gl — light: „Днес“ due today / all good, the card fly (animations ×5), the goal; w35gn — Нощ: the goal
  local C p
  helper_install
  anims 1; mark w30c; ime_init
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  REC_HOW=emu
  r35_install
  case $PART in
    w35gn*) C=night; OWN_DIR=phone-night; OWN_ONLY="17-goal-progress 18b-goal-reached-after";;
    *) C=light; OWN_DIR=phone-light; OWN_ONLY="04-today-due-today 05-today-all-good 17-goal-progress 18b-goal-reached-after";;
  esac
  RM=""; CFG35=$C
  w34_cfg $C
  w33_signin g-$C no || log "G-$C: sign-in FAILED"
  sec "G-$C. The owner shots run 2 missed: the „Днес“ states, the card fly, the goal (unset → 52 → 6 = reached → removed)"
  mark g-$C
  if [ $C = light ]; then
    hub_open
    hub_flags demo-soon demo-today; hub_refresh; hshot 04-today-due-today
    hub_flags demo-calm; hub_refresh; hshot 05-today-all-good
    # „Удължи“ (demo only — the guard checks the demo build and the demo reader)
    hub_flags demo-soon; hub_refresh
    if w34_guard_demo; then
      loans_closed; dump; p=$(xy text '=Удължи|=Renew' --maxy $((H*85/100)))
      if [ -n "$p" ]; then a input tap $p; burst 06-today-renew 8; sleep 2; dump; log "RENEW-TODAY $C: $(texts 10 | cut -c1-260)"
      else log "RENEW-TODAY $C: no „Удължи“ on the card: $(texts 10 | cut -c1-200)"; fi
    fi
    hub_flags; hub_refresh
    hub_open; dump; p=$(xy text 'Тихомир Демо Читател' --maxy $((H*40/100)))
    if [ -n "$p" ]; then anims 5; a input tap $p; burst 24-card-fly 10; sleep 4; anims 1; dump; log "CARD $C (animations ×5): $(texts 6 | cut -c1-160)"; back 2.5
    else log "CARD $C: the name on the header card not found"; fi
  fi
  t_ok oct && OCT_GOAL_ONLY=1 hub_october $C
  anims 1
  a am force-stop $PKG; use_pkg org.chyavorec.app
  grep -E '^GOAL|^CARD|^SHEET|^SHOT owner|^TAP|^RENEW-TODAY' $SUM | cut -c1-420 > $OUT/h-summary.txt
  log "G-$C: $(since_fatal g-$C)"
  w30_end
}

part_w35c_all() {
  case "$W35C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w35f*) part_w35f;;
    w35t*) part_w35t;;
    w35r*) part_w35r;;
    w35g*) part_w35g;;
    w35c*) part_w35c;;
    w35u*) part_w35u;;
    w35d*) part_w35d;;
  esac
  return 0
}
