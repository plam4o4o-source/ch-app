# TEMPORARY (debug/w30-check; results in emulator-results/v151check): emulator check of the 1.2.51 release candidate
# 0690d960 (wave32/integ) against release 1.2.50 (main 10f56a26). New in the candidate: Home („Из галерията“, the
# time-of-day greeting, quick actions for a guest / a reader, photo event cards), the reading thread of long articles
# and site pages, the palette „Нощ“, the splash logo flying into the Home header, the About story, Lottie animations,
# the creator link in „За приложението“.
# Loaded by run.sh after w31c.sh; uses the functions of the older parts. Builds (one throwaway key, x86_64 added):
#   app.apk = 1.2.51 prodRelease (minified, versionCode 2001100), app-base.apk = 1.2.50 prodRelease (2001000),
#   app-dev.apk = devDebug of 0690d960 (org.chyavorec.app.dev, demo sign-in DEMO-0001).
# Parts (names ending in 26 — API 26, in 36x — API 36, in 33 — API 33; phone pixel_6 1080x2400 at 420 dpi):
#   w32f_26 / w32f_36x — crash crawl: the new screens (Home to the end, quick actions, gallery section, About story,
#       the four palettes, the article / site page thread, Settings › Известия, „За приложението“), then part_w30f
#   w32t_36x — tablet 1600x2560 at 320 dpi, landscape: Home to the end (no ANR, gfxinfo), the new screens, rotation
#   w32s_26 / w32s_33 / w32s_36x — splash: cold start frames (light / dark, normal and ×5 slow), deep link (fade),
#       reduced motion, battery saver
#   w32c_36x — cold start TotalTime, 1.2.50 against 1.2.51, 2 rounds × 5 (as installed, then speed-profile)
#   w32l_26 / w32l_36x — Lottie frames (search, Известия bell, event bell, „Искам да прочета“, About horo, error
#       state), then the same with reduced motion (animator duration scale 0)
#   w32o_36x — owner screenshots (light, Яворец): Home guest / reader (devDebug demo sign-in) / gallery, article and
#       site page with the thread, About story, palette picker, „За приложението“ with phdigital.eu
#   w32n_36x — the palette „Нощ“ in light and dark: Home, catalogue, book, events, Settings
#   w32u_26 / w32u_36x — upgrade 1.2.50 → 1.2.51 with data (bells, „Искам да прочета“, palette Шевица)
W32C_PARTS=" w32e_36x w32r_36x w32f_26 w32f_36x w32t_36x w32s_26 w32s_33 w32s_36x w32c_36x w32l_26 w32l_36x w32o_36x w32n_36x w32u_26 w32u_36x "
W20_PARTS="$W20_PARTS $W32C_PARTS"
W32=$H_/w32c.py
L_HELLO='Добро утро|Добър ден|Добър вечер|Good morning|Good afternoon|Good evening'
L_GALLERY_H='Из галерията|From the gallery'
L_ALLPHOTOS='=Всички снимки|=All photos'
ABOUT_URL="$SITE/about"
HISTORY_URL="$SITE/history"
LONG_ART="$SITE/news/chetem-zaedno-madrostta-na-pokoleniyata"
# the palettes by their description (the name of the current one is also the supporting text of „Палитра“)
PAL_DESC_levski='Зелено и сребро'; PAL_DESC_shevitsa='Червено, черно и слонова кост'; PAL_DESC_night='Тъмносиньо и виолетово'; PAL_DESC_yavorets='Злато и жито'
ABOUT_SECTIONS='Пътят ни през годините:02-history
Из архива:03-archive
Групи и състави:04-groups-horo
Клубове и кръжоци:05-clubs
С какво се гордеем:06-achievements
Реализирани проекти:07-projects
Стани част от нашата общност:08-end'

sofia_hour() { TZ=Europe/Sofia date -d "@$(a date +%s | tr -d '\r')" +%H; }
QA_RX='text="(Събития|Галерия|За читалището|Контакти|Моите книги|Читателска карта|Искам да прочета)"'
qa_scroll() {  # scrolls Начало down (short swipes) until the quick-action labels are on the screen → 0
  local i
  for i in 0 1 2 3 4; do
    dump; python3 $W32 qa $OUT/ui.xml $H | grep -qE ' / .* / ' && return 0
    a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*45/100)) 600; sleep 1.2
  done
  return 1
}
home_info() {  # $1 — label: the greeting line (at the top) and the quick actions (scrolled to them if needed)
  local g h q
  dump; g=$(grep -oE "text=\"($L_HELLO)[^\"]*\"" $OUT/ui.xml | head -1); h=$(sofia_hour)
  qa_scroll; q=$(python3 $W32 qa $OUT/ui.xml $H)
  log "HOME $1: greeting [${g:-NONE}] (Sofia $h h → expected „$(python3 $W32 part $h)…“); quick actions [$q]"
}
# Run 1: top_of()'s fast swipes from y = H/4 start on the Home search pill when Начало is already at the top and open
# the search on API 36 too (the Night shots showed it open) — the swipes start lower, and an open search is closed.
hs_close() { local p; dump; hs_open || return 0; p=$(xy content-desc '=Назад|=Back' --maxy $((H/4))); [ -n "$p" ] && { a input tap $p; sleep 1.5; dump; }; hs_open && { back 1.5; back 1.5; dump; }; ! hs_open; }
home_top() {
  local i
  ready >/dev/null; tab home >/dev/null; sleep 3
  for i in 1 2 3 4 5; do a input swipe $((W/2)) $((H*55/100)) $((W/2)) $((H*92/100)) 150; sleep 0.35; done
  sleep 1; hs_close || log "HOME: the Home search stays open"
  dump; has 'text="(Начало|Home)"' || { ready >/dev/null; tab home >/dev/null; sleep 2; hs_close; }
  sleep 1
}
# Fast swipes to the end of the current list: until the dump repeats twice (or 40 swipes); dump failures are logged.
SCROLL_N=0; SCROLL_FAIL=0
scroll_end() {  # $1 — label, [$2 — capture function for each new screen: cap name]
  local i prev="" cur same=0
  SCROLL_N=0; SCROLL_FAIL=0
  for i in $(seq 1 40); do
    a input swipe $((W/2)) $((H*78/100)) $((W/2)) $((H*28/100)) 300; sleep 1.3; SCROLL_N=$i
    if dump; then cur=$(python3 $H_/find.py $OUT/ui.xml --texts | md5sum | cut -c1-10); else SCROLL_FAIL=$((SCROLL_FAIL + 1)); cur="fail$i"; log "SCROLL $1 #$i: uiautomator dump FAILED (screen never idle?)"; fi
    [ -n "${2:-}" ] && $2 $1 $i
    if [ "$cur" = "$prev" ]; then same=$((same + 1)); [ $same -ge 2 ] && break; else same=0; fi
    prev=$cur
  done
}
home_gal_cap() {  # scroll_end hook: the „Из галерията“ section once, when its header is in the upper half
  local y
  [ -n "${GAL_DONE:-}" ] && return 0
  y=$(python3 $WY nodes $OUT/ui.xml "$L_GALLERY_H" | head -1 | cut -d' ' -f2)
  [ -n "$y" ] && [ "$y" -lt $((H*55/100)) ] || return 0
  GAL_DONE=1; sleep 2; cap $1-gallery-section 0
  log "HOME gallery section ($1): header at y=$y; nodes below it: $(python3 $WY nodes $OUT/ui.xml '.' | awk -v y=$y '$2 > y' | cut -d'|' -f2 | head -8 | tr '\n' ',' | cut -c1-300)"
}
home_walk() {  # $1 — label: Начало from the top to the end (gfxinfo, dump failures, the gallery section)
  sec "NH-$1. Начало: greeting, quick actions, then to the end ($CAND, $(cfg_desc))"
  mark nh-$1
  home_top; cap $1-home-top 0; home_info $1-top; home_top
  gfx_reset; GAL_DONE=""
  local t0; t0=$(now_ms)
  scroll_end home-$1 home_gal_cap
  cap $1-home-end 0
  log "HOME-END $1: $SCROLL_N swipes in $(( ($(now_ms) - t0) / 1000 )) s, uiautomator dump failures $SCROLL_FAIL; last texts: $(texts 8 | cut -c1-200); front $(infront)"
  gfx_save home-scroll-$1
  [ -z "$GAL_DONE" ] && log "HOME $1: the „Из галерията“ section NOT seen"
  top_of; sleep 1
  log "HOME $1: $(since_fatal nh-$1)"
}
qa_walk() {  # $1 — label: each quick action → where it leads, back
  local l p
  sec "NQ-$1. Quick actions on Начало → where they lead ($CAND)"
  mark nq-$1
  for l in Събития Галерия 'За читалището' Контакти 'Моите книги' 'Читателска карта' 'Искам да прочета'; do
    home_top; qa_scroll; p=$(xy text "=$l" --maxy $((H*85/100)))
    [ -n "$p" ] || continue
    a input tap $p; sleep 3.5; dump
    log "QA $1 „$l“ @ $p → front $(infront); back arrow $(has "$RX_BACK" && echo yes || echo no); $(texts 6 | cut -c1-170)"
    shot tour/$CFG/$1-qa-$(echo "$l" | md5sum | cut -c1-6) >/dev/null
    leave
  done
  # „Из галерията“: a photo, then „Всички снимки“
  home_top
  local i y
  for i in $(seq 1 14); do dump; y=$(python3 $WY nodes $OUT/ui.xml "$L_GALLERY_H" | head -1 | cut -d' ' -f2); [ -n "$y" ] && [ "$y" -lt $((H*45/100)) ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 450; sleep 1.2; done
  if [ -n "$y" ]; then
    p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $((y + 60)) $((H*85/100)) 150)
    [ -n "$p" ] && { a input tap $p; sleep 3.5; dump; log "QA $1 gallery photo @ $p → $(texts 5 | cut -c1-170); $(viewer_page)"; shot tour/$CFG/$1-gal-photo >/dev/null; back 2; }
    dump; tap text "$L_ALLPHOTOS" >/dev/null && { sleep 3; dump; log "QA $1 „Всички снимки“ → $(texts 5 | cut -c1-170)"; shot tour/$CFG/$1-gal-all >/dev/null; back 2; }
  else log "QA $1: no „Из галерията“ header on Начало"; fi
  leave
  log "QA $1: $(since_fatal nq-$1)"
}

# ---------------------------------------------------------------- the About story
about_sec_hook() {  # scroll hook: a shot of each section when its heading is in the upper half
  local h name y
  while IFS=: read -r h name; do
    [ -n "$h" ] || continue
    case " $ABOUT_SEEN " in *" $name "*) continue;; esac
    y=$(python3 $WY nodes $OUT/ui.xml "$h" | head -1 | cut -d' ' -f2)
    if [ -n "$y" ] && [ "$y" -lt $((H*50/100)) ]; then
      ABOUT_SEEN="$ABOUT_SEEN $name"
      $ABOUT_CAP $ABOUT_PFX-$name $( [ "$name" = 04-groups-horo ] && echo 3 || echo 1.5 )
    fi
  done <<< "$ABOUT_SECTIONS"
}
about_story() {  # $1 — prefix, $2 — cap | ocap; via the deep link chyavorec.org/about (the same screen as Още › За читалището)
  ABOUT_PFX=$1; ABOUT_CAP=$2; ABOUT_SEEN=""
  leave; link "$ABOUT_URL" >/dev/null; sleep 6; dump
  log "ABOUT $1 opened: front $(infront); $(texts 10 | cut -c1-300)"
  $2 $1-01-hero 0
  local i prev="" cur same=0
  for i in $(seq 1 60); do
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1.3
    dump || { log "ABOUT $1 #$i: dump failed"; continue; }
    about_sec_hook
    cur=$(python3 $H_/find.py $OUT/ui.xml --texts | md5sum | cut -c1-10)
    if [ "$cur" = "$prev" ]; then same=$((same + 1)); [ $same -ge 2 ] && break; else same=0; fi
    prev=$cur
  done
  $2 $1-09-bottom 1
  log "ABOUT $1: $i swipes; sections seen:$ABOUT_SEEN; bottom: $(texts 10 | cut -c1-300)"
}
about_walk() {  # crash walk: the story, a card, Още › За читалището, the bare fallback
  sec "NA-$1. „За читалището“ story ($CAND)"
  mark na-$1
  about_story $1-about cap
  # a card in the story → its page, back
  local p; dump; p=$(python3 $H_/find.py $OUT/ui.xml --first-clickable $((H/5)) $((H*80/100)) 150)
  [ -n "$p" ] && { a input tap $p; sleep 4; dump; log "ABOUT $1 bottom target @ $p → front $(infront); $(texts 5 | cut -c1-170)"; has "package=\"$PKG\"" || back 2; leave; }
  more_tile '=За читалището|=About the chitalishte|=About' && { sleep 3; dump; log "ABOUT $1 from Още: $(texts 6 | cut -c1-200)"; cap $1-about-from-more 0; leave; }
  log "ABOUT $1: $(since_fatal na-$1)"
}

# Run 1: on the tablet in landscape the list of Още is the left pane and the swipes at W/2 hit the empty detail pane.
open_settings() {
  local i p=""
  ready; tab more; sleep 3; dims
  for i in 1 2 3 4 5 6; do dump; p=$(xy text '=Settings|=Настройки'); [ -n "$p" ] && break; a input swipe $((W*30/100)) $((H*75/100)) $((W*30/100)) $((H*30/100)) 300; sleep 1; done
  [ -n "$p" ] || { log "WARN: Settings not found"; debug_ui settings; return 1; }
  a input tap $p; sleep 3
}
# ---------------------------------------------------------------- palettes
pal_info() { dump; python3 $W32 pal $OUT/ui.xml; }
pal_picker() {  # Settings, scrolled so that the whole picker is on the screen → 0
  local i y
  open_settings || return 1
  for i in 1 2 3 4 5; do
    dump; y=$(python3 $WY nodes $OUT/ui.xml "$PAL_DESC_yavorets" | head -1 | cut -d' ' -f2)
    [ -n "$y" ] && [ "$y" -lt $((H*70/100)) ] && return 0
    a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*45/100)) 500; sleep 1.2
  done
  dump; [ -n "$(xy text "$PAL_DESC_yavorets")" ]
}
pal_set() {  # $1 — levski | shevitsa | night | yavorets (Settings open on the picker)
  local d; eval "d=\$PAL_DESC_$1"
  dump; tap text "$d" >/dev/null || { log "PALETTE $1: option „$d“ not found: $(texts 14 | cut -c1-260)"; return 1; }
  sleep 3.5
}
palettes_walk() {  # $1 — label, [$2 — capture function]: every palette in turn, back to Яворец
  local p f=${2:-cap}
  sec "NP-$1. The four palettes in Settings ($CAND, $(cfg_desc))"
  mark np-$1
  pal_picker || { log "PALETTE $1: no picker"; leave; return 1; }
  $f $1-pal-0-picker 0.5; log "PALETTE $1 at the start: $(pal_info)"
  for p in levski shevitsa night yavorets; do
    pal_set $p || continue
    $f $1-pal-$p 0; log "PALETTE $1 → $p: $(pal_info)"
  done
  leave; ready >/dev/null; tab home >/dev/null; sleep 2
  log "PALETTE $1: $(since_fatal np-$1)"
}

# ---------------------------------------------------------------- the reading thread
thread_page() {  # $1 — label, $2 — url, $3 — capture function: top, 1/3, 2/3, end; the thread found in each shot
  local k f=$3 n
  leave; link "$2" >/dev/null; sleep 6; dump
  log "THREAD $1 opened $2: front $(infront); $(texts 4 | cut -c1-160)"
  $f $1-0-top 0
  for k in 1 2 3 4 5 6 7 8; do
    a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 600; sleep 1.5
    case $k in 2|4) n=$1-$k-scrolled; $f $n 0; log "THREAD $1 after $k swipes: $(python3 $W32 thread $(ls -t $OUT/shots/*/*/$n.png $OUT/shots/*/$n.png 2>/dev/null | head -1) $DENS 2>&1)";; esac
  done
  for k in 1 2 3 4 5 6; do a input swipe $((W/2)) $((H*78/100)) $((W/2)) $((H*25/100)) 300; sleep 1; done
  sleep 1; n=$1-9-end; $f $n 0; log "THREAD $1 at the end: $(python3 $W32 thread $(ls -t $OUT/shots/*/*/$n.png $OUT/shots/*/$n.png 2>/dev/null | head -1) $DENS 2>&1)"
  log "THREAD $1 top: $(python3 $W32 thread $(ls -t $OUT/shots/*/*/$1-0-top.png $OUT/shots/*/$1-0-top.png 2>/dev/null | head -1) $DENS 2>&1) (expected none at the top)"
  back 2; leave
}
thread_walk() {
  sec "NT-$1. The reading thread: the longest news article and the site page /history ($CAND)"
  mark nt-$1
  thread_page $1-article "$LONG_ART" ${2:-cap}
  thread_page $1-history "$HISTORY_URL" ${2:-cap}
  # a short article: no thread expected
  thread_page $1-short "$SITE/news/s-horo-i-pesen-vav-voditsa" ${2:-cap}
  log "THREAD $1: $(since_fatal nt-$1)"
}

# ---------------------------------------------------------------- Settings › Известия, „За приложението“
notif_open() { open_settings && settings_item '=Избери известията|=Choose notifications' >/dev/null && sleep 2.5; }
appabout_walk() {  # $1 — label, [$2 — capture function]: „За приложението“ to the bottom, the creator link
  local f=${2:-cap} p
  sec "NB-$1. „За приложението“: the bottom with the creator logo and phdigital.eu; the link ($CAND)"
  mark nb-$1
  open_settings && settings_item '=За приложението|=About the app' >/dev/null || { log "APPABOUT $1: not found"; leave; return 1; }
  sleep 2.5; scroll_end appabout-$1; sleep 1
  $f $1-appabout-bottom 0
  log "APPABOUT $1 bottom: phdigital.eu text $(has 'text="phdigital.eu"' && echo PRESENT || echo absent); link node [$(grep -oE 'content-desc="[^"]*phdigital[^"]*"' $OUT/ui.xml | head -1)] clickable $(python3 $WY nodes $OUT/ui.xml 'phdigital' | head -2 | tr '\n' ' ')"
  mark nb-link-$1
  p=$(xy content-desc 'phdigital'); [ -n "$p" ] || p=$(xy text 'phdigital')
  if [ -n "$p" ]; then
    a input tap $p; sleep 4
    log "APPABOUT $1 tap on the creator link @ $p: front now $(fg); intent: $(since nb-link-$1 'START u0|ActivityTaskManager.*phdigital|phdigital' | head -2 | cut -c1-260 | tr '\n' ' ')"
    shot tour/$CFG/$1-appabout-link-opened >/dev/null
    dump; has "package=\"$PKG\"" || { a am force-stop com.android.chrome 2>/dev/null; launch >/dev/null; sleep 3; }
  fi
  leave
  log "APPABOUT $1: $(since_fatal nb-$1)"
}
new_screens() {  # $1 — label: crash walk of everything new in 1.2.51
  home_walk $1
  t_ok qa && qa_walk $1
  t_ok about && about_walk $1
  t_ok palettes && palettes_walk $1
  t_ok thread && thread_walk $1
  t_ok notif && { sec "NN-$1. Settings › Известия"; mark nn-$1; notif_open && { cap $1-notifications 0; scroll_end notif-$1; cap $1-notifications-end 0; }; leave; log "NOTIF $1: $(since_fatal nn-$1)"; }
  t_ok appabout && appabout_walk $1
}

# ---------------------------------------------------------------- part f: crash crawl (new screens + part_w30f)
part_w32f() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg fn
  DENS=$(dens)
  new_screens fn
  sec "F0. Tabs: Начало, Каталог, Моето, Новини, Още ($CAND)"
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap tab-$t 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*30/100)) 400; cap tab-$t-2 1.5; top_of; done
  t_ok crawl && crawl_section
  t_ok catalog && { sec "F2. Catalogue: Cyrillic search, clear, every sort order, filters ($CAND)"; fn_catalog; }
  t_ok catalog2 && cat_section
  t_ok book && book_section
  t_ok events && events_section
  t_ok gallery && gallery_section
  t_ok misc && misc_section
  t_ok join && w27_join2
  t_ok scan && scan_section
  t_ok search && w27_search
  w30_end
}

# ---------------------------------------------------------------- part t: tablet
part_w32t() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  sec "T0. Tablet 1600x2560 px at density 320 (800x1280 dp), landscape — 1.2.51 ($CAND)"
  a wm size 1600x2560; a wm density 320; sleep 4; rot 1; ft_app_restart; w30_cfg tablet-land
  DENS=$(dens); log "TABLET: $(cfg_desc)"
  home_walk tab-land
  # the scroll again, slowly (short swipes) — smooth to the end?
  sec "T1. Начало on the tablet: slow scroll to the end (short swipes), gfxinfo"
  home_top; gfx_reset; mark tslow
  local i prev="" cur same=0
  for i in $(seq 1 60); do
    a input swipe $((W/2)) $((H*62/100)) $((W/2)) $((H*42/100)) 700; sleep 0.9
    if [ $((i % 3)) = 0 ]; then dump || log "TSLOW #$i: dump failed"; cur=$(python3 $H_/find.py $OUT/ui.xml --texts | md5sum | cut -c1-10); [ "$cur" = "$prev" ] && { same=$((same + 1)); [ $same -ge 2 ] && break; } || same=0; prev=$cur; fi
  done
  cap tab-land-home-end-slow 0; gfx_save home-slow-tab-land
  log "TSLOW: $i swipes; $(since_fatal tslow)"
  t_ok tnew && { qa_walk tab-land; about_walk tab-land; palettes_walk tab-land; thread_walk tab-land; appabout_walk tab-land; }
  sec "T2. Rotation of the new screens"
  mark trot2
  home_top; t_rot home-top; scroll_end home-rot; t_rot home-end; top_of
  link "$ABOUT_URL" >/dev/null; sleep 6; t_rot about-top; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*30/100)) 500; sleep 2; t_rot about-scrolled; leave
  link "$LONG_ART" >/dev/null; sleep 6; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 600; sleep 2; t_rot article-mid; leave
  link "$HISTORY_URL" >/dev/null; sleep 6; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 600; sleep 2; t_rot history-mid; leave
  pal_picker && { t_rot palette-picker; pal_set night && t_rot palette-night; pal_set yavorets; leave; }
  log "T2: $(since_fatal trot2)"
  t_ok rot && { w30_cfg tablet-rot; t_rotations; }
  # portrait: Начало to the end
  t_ok port && { rot 0; sleep 3; ft_app_restart; w30_cfg tablet-port; home_walk tab-port; }
  rot 0; a wm size reset; a wm density reset; sleep 3; dims
  w30_end
}

# ---------------------------------------------------------------- splash
rec_do() {  # $1 — name, $2 — seconds, $3 — command (eval'd 1.5 s into the recording) → $OUT/rec-tmp/$1/f (frames, times)
  # Run 2: on API 36 the device's screenrecord stopped writing frames soon after the first change (the snackbars and
  # most splash exits were missing) — there the emulator's own recorder is used (host side, constant rate).
  local n=$1 s=$2 d=$OUT/rec-tmp/$1 rp f t0 how=${REC_HOW:-dev}
  [ "$SDK" -ge 34 ] && how=${REC_HOW:-emu}
  rm -rf $d; mkdir -p $d
  if [ $how = emu ]; then
    f=$(realpath -m $d/r.webm)
    timeout 10 adb emu screenrecord start --time-limit $((s + 4)) $f >/dev/null 2>&1; t0=$(now_ms); sleep 1.5
    eval "$3"
    while [ $(( $(now_ms) - t0 )) -lt $((s * 1000)) ]; do sleep 0.5; done
    timeout 10 adb emu screenrecord stop >/dev/null 2>&1; sleep 3
  else
    f=$d/r.mp4; a rm -f /sdcard/r.mp4
    adb shell screenrecord --time-limit $s --bit-rate 16000000 /sdcard/r.mp4 >/dev/null 2>&1 & rp=$!
    sleep 1.5
    eval "$3"
    wait $rp 2>/dev/null; sleep 1
    timeout 60 adb pull /sdcard/r.mp4 $f >/dev/null 2>&1
  fi
  [ -s $f ] || { log "REC $n ($how): no recording"; return 1; }
  log "REC $n ($how): $(python3 $W32 frames $f $d/f ${REC_FPS:-30} 2>&1 | tail -1)"
}
sbar_flags() {  # the system bar appearance of the app window (dumpsys window)
  a dumpsys window windows 2>/dev/null | tr -d '\r' | awk -v p="$PKG/" 'index($0, "Window #") && index($0, p) {f=1} f && /LIGHT_STATUS|apr=|sysuil=|systemUiVisibility|mAppearance/ {print; n++} n >= 3 {exit}' | grep -oE 'apr=[A-Z_ ]*|LIGHT_STATUS_BARS?|sysuil=[^ ]*|vis=[^ ]*|mAppearance=[^ ]*' | sort -u | tr '\n' ' '
}
splash_rec() {  # $1 — name, $2 — animator scale (1 normal, 5 slow), [$3 — launch command; default the launcher]
  local n=splash-$1 cmd=${3:-launch}
  sec "S-$1. Cold start with the screen recorded ($CAND, API $SDK, animator scale $2, night $(a cmd uimode night 2>/dev/null | tr -d '\r' | grep -oE 'yes|no' | head -1))"
  mark $n
  a am force-stop $PKG; sleep 2
  anims $2
  REC_FPS=30 rec_do $n $((7 + 2 * $2)) "$cmd | tr '\n' ' ' > $OUT/launch-$n.txt"
  log "S-$1 launch: $(cat $OUT/launch-$n.txt 2>/dev/null | cut -c1-200)"
  sleep 1; dump; log "S-$1 then: front $(infront); $(texts 5 | cut -c1-160); bars: $(sbar_flags)"
  shot owner/splash/$n-final-screen >/dev/null
  [ -d $OUT/rec-tmp/$n/f ] && log "$(python3 $W32 splash $OUT/rec-tmp/$n/f $OUT/shots/owner/splash $n $OUT/frames/$n $DENS $2 2>&1 | tail -2)"
  jsheets $OUT/frames/$n >/dev/null 2>&1
  rm -rf $OUT/rec-tmp/$n
  anims 1
  log "S-$1: $(since_fatal $n)"
  leave >/dev/null 2>&1
}
power_save() {  # $1 — on | off
  if [ $1 = on ]; then a dumpsys battery unplug; a settings put global low_power 1; a cmd power set-mode 1 >/dev/null 2>&1
  else a cmd power set-mode 0 >/dev/null 2>&1; a settings put global low_power 0; a dumpsys battery reset; fi
  sleep 2; log "POWER SAVE $1: low_power=$(a settings get global low_power | tr -d '\r'); $(a dumpsys power 2>/dev/null | tr -d '\r' | grep -m2 -oE 'mLowPowerModeEnabled=[a-z]+|mBatterySaverEnabled=[a-z]+|mIsPowered=[a-z]+' | tr '\n' ' ')"
}
part_w32s() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w30c
  warmup
  w30_cfg splash; DENS=$(dens)
  # two plain cold starts first (the first after install still shows the intro / the notifications question)
  ft_app_restart; ft_app_restart; home_info splash-ready
  splash_rec light-1x 1
  splash_rec light-5x 5
  splash_rec light-1x-b 1
  sec "S-D. Dark theme"
  dark yes; ft_app_restart
  splash_rec dark-1x 1
  splash_rec dark-5x 5
  splash_rec dark-5x-b 5
  splash_rec dark-1x-b 1
  dark no; ft_app_restart
  # launched to another screen: a deep link (contacts, events) — a fade expected
  splash_rec link-kontakti-1x 1 "a am start -W -a android.intent.action.VIEW -d https://chyavorec.org/kontakti -n $ACT"
  splash_rec link-kontakti-5x 5 "a am start -W -a android.intent.action.VIEW -d https://chyavorec.org/kontakti -n $ACT"
  splash_rec link-events-5x 5 "a am start -W -a android.intent.action.VIEW -d https://chyavorec.org/events $PKG"
  # the entry of the app's own notifications and widget (OpenLink with the extra „deep_link“) — a fade expected
  splash_rec notif-messages-5x 5 "a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link messages"
  splash_rec notif-events-1x 1 "a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link events"
  # reduced motion (animator duration scale 0) and battery saver — a fade expected
  sec "S-R. Reduced motion"
  mark sred; a am force-stop $PKG; sleep 2; anims 0
  REC_FPS=30 rec_do splash-reduced 8 "launch | tr '\n' ' ' > $OUT/launch-splash-reduced.txt"
  [ -d $OUT/rec-tmp/splash-reduced/f ] && log "$(python3 $W32 splash $OUT/rec-tmp/splash-reduced/f $OUT/shots/owner/splash splash-reduced $OUT/frames/splash-reduced $DENS 1 2>&1 | tail -2)"
  jsheets $OUT/frames/splash-reduced >/dev/null 2>&1; rm -rf $OUT/rec-tmp/splash-reduced; anims 1
  log "S-R: $(since_fatal sred)"
  power_save on
  splash_rec powersave-1x 1
  splash_rec powersave-5x 5
  power_save off
  # a dark cold start at normal speed once more on Начало with the Night palette (light mode)
  if pal_picker; then pal_set night; leave; splash_rec night-light-5x 5; pal_picker && { pal_set yavorets; leave; }; fi
  w30_end
}

# ---------------------------------------------------------------- part c: cold start 1.2.50 against 1.2.51
cs_round() {  # $1 — label (base-1, new-1 …)
  local L=$1 apk ref i
  case $L in base*) apk=app-base.apk; ref=apk-base-ref.txt;; *) apk=app.apk; ref=apk-ref.txt;; esac
  sec "C-$L. $(cut -c1-60 $ref): fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile"
  inst $apk $L $ref || return 1
  anims 1
  launch >/dev/null; sleep 8; dismiss; ready >/dev/null; dims
  tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; tab home >/dev/null; sleep 3
  ft_app_restart; sleep 12   # the second launch; ProfileInstaller writes the baseline profile ~5 s after a start
  a am force-stop $PKG; sleep 3; launch >/dev/null; sleep 5   # one more, not counted
  : > $OUT/start-$L-installed.txt
  for i in 1 2 3 4 5; do a am force-stop $PKG; sleep 4; launch | tee -a $OUT/start-$L-installed.txt | tr '\n' ' '; echo; sleep 5; done
  python3 $H_/parse.py starts $OUT/start-$L-installed.txt "cold $L installed" | tee -a $SUM
  log "compile: $(a cmd package compile -m speed-profile -f $PKG 2>&1 | tr -d '\r' | tail -1); $(a dumpsys package dexopt 2>/dev/null | tr -d '\r' | grep -A3 "\[$PKG\]" | grep -m1 -oE 'status=[^]]*\]|filter=[a-z-]+' | tr '\n' ' ')"
  a am force-stop $PKG; sleep 3; launch >/dev/null; sleep 5
  : > $OUT/start-$L-sp.txt
  for i in 1 2 3 4 5; do a am force-stop $PKG; sleep 4; launch | tee -a $OUT/start-$L-sp.txt | tr '\n' ' '; echo; sleep 5; done
  python3 $H_/parse.py starts $OUT/start-$L-sp.txt "cold $L speed-prof" | tee -a $SUM
  shot cs/$L-home >/dev/null
}
part_w32c() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  [ -f app-base.apk ] || { log "app-base.apk MISSING — no 1.2.50 to compare"; }
  w30_cfg cs; CAND_SAVE=$CAND
  cs_round base-1; CAND=$CAND_SAVE; cs_round new-1; cs_round new-2; cs_round base-2
  sec "C9. Cold start summary (TotalTime of am start -W, ms)"
  cat $OUT/start-base-*-installed.txt > $OUT/start-base-installed-all.txt; cat $OUT/start-new-*-installed.txt > $OUT/start-new-installed-all.txt
  cat $OUT/start-base-*-sp.txt > $OUT/start-base-sp-all.txt; cat $OUT/start-new-*-sp.txt > $OUT/start-new-sp-all.txt
  for f in base-installed-all new-installed-all base-sp-all new-sp-all; do python3 $H_/parse.py starts $OUT/start-$f.txt "$f" | tee -a $SUM; done
  grep -h '^START ' $SUM | cut -c1-200 > $OUT/cs-summary.txt
  w30_end
}

# ---------------------------------------------------------------- part l: Lottie
lottie_rec() {  # $1 — name, $2 — seconds, $3 — command (the action), [$4 — reduced]: frames → shots/owner/lottie/
  local n=lottie-$1
  REC_FPS=30 rec_do $n $2 "$3" || return 1
  log "$(python3 $W32 motion $OUT/rec-tmp/$n/f 1.0 $OUT/shots/owner/lottie $1 $OUT/frames/$n ${4:-} 2>&1 | tail -1)"
  jsheets $OUT/frames/$n >/dev/null 2>&1
  rm -rf $OUT/rec-tmp/$n
}
lt_search() {  # $1 — suffix (normal | reduced), $2 — reduced?
  local p
  sec "L1-$1. Global search for nonsense (the empty search Lottie)"
  mark l1-$1
  leave; ready >/dev/null; tab more >/dev/null; sleep 2.5; dump
  tap content-desc '=Търсене|=Search' >/dev/null || { log "L1: no „Търсене“ in the top bar of Още: $(texts 8 | cut -c1-200)"; return 1; }
  sleep 2.5; dump; tap class EditText >/dev/null; sleep 1.5
  # run 2: typing the whole nonsense word took most of the recording on API 26 — a prefix with results first, then
  # the rest is recorded (the empty state, and its Lottie, appear only once the results run out)
  ime_use pc; dump; tap class EditText >/dev/null; sleep 1
  ime_type "книга" 80; sleep 5; dump; log "L1-$1 prefix: $(texts 8 | cut -c1-200)"
  lottie_rec search-empty-$1 9 "ime_type zqxj 80" ${2:-}
  ime_use default
  sleep 1; dump; log "L1-$1: $(texts 8 | cut -c1-240)"; shot owner/lottie/search-empty-$1-screen >/dev/null
  back 1.5; back 1.5; leave
}
lt_notif() {
  local p q
  sec "L2-$1. Settings › Известия: a notification switched on (the bell rings)"
  mark l2-$1
  notif_open || { log "L2: Известия not opened"; leave; return 1; }
  dump; python3 $W32 switches $OUT/ui.xml | head -12 | tee -a $SUM
  p=$(python3 $W32 switches $OUT/ui.xml | awk '$3 == "checked=false" {print $1, $2; exit}')
  if [ -z "$p" ]; then
    q=$(python3 $W32 switches $OUT/ui.xml | awk '$3 == "checked=true" {print $1, $2; exit}')
    [ -n "$q" ] && { a input tap $q; sleep 2; log "L2-$1: every switch was on — switched one off first @ $q"; p=$q; }
  fi
  [ -n "$p" ] || { log "L2-$1: no switch found"; leave; return 1; }
  sleep 1.5
  lottie_rec bell-$1 6 "a input tap $p" ${2:-}
  dump; log "L2-$1 after: $(python3 $W32 switches $OUT/ui.xml | head -8 | tr '\n' ';' | cut -c1-300)"
  shot owner/lottie/bell-$1-screen >/dev/null
  a input tap $p; sleep 2   # back off
  leave
}
lt_event() {
  local s
  sec "L3-$1. An event: the bell (the calendar Lottie in the snackbar) — Игнажден"
  mark l3-$1
  ev_open "$T_IGN" || { leave; return 1; }
  s=$(bell_state); log "L3-$1 bell before: $s"
  [ "$s" = SET ] && { bell_tap; sleep 5; s=$(bell_state); log "L3-$1 bell switched off first: $s"; }
  dump; local p; p=$(xy text "$L_REMIND" --maxy $((H*92/100))); [ -z "$p" ] && p=$(xy content-desc "$L_REMIND" --maxy $((H*92/100)))
  [ -n "$p" ] || { log "L3-$1: no „Напомни ми“: $(texts 12 | cut -c1-240)"; leave; return 1; }
  lottie_rec event-bell-$1 7 "a input tap $p" ${2:-}
  dump; log "L3-$1 after: bell $(bell_state); snackbar [$(grep -oE 'text="(Ще получиш напомняне|Напомнянията|Известията|Събитието)[^"]*"' $OUT/ui.xml | head -1)]"
  shot owner/lottie/event-bell-$1-screen >/dev/null
  leave
}
lt_want() {
  local p i
  sec "L4-$1. A book: „Искам да прочета“ (the open book Lottie in the snackbar)"
  mark l4-$1
  link "$BOOK_URL" >/dev/null; sleep 5
  for i in 1 2 3 4; do dump; p=$(xy text "$L_WANT" --maxy $((H*90/100))); [ -n "$p" ] && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1.2; done
  [ -n "$p" ] || { log "L4-$1: no „Искам да прочета“ on the book: $(texts 12 | cut -c1-240)"; leave; return 1; }
  if xy --state text "$L_WANT" | grep -q 'checked=true'; then a input tap $p; sleep 5; log "L4-$1: was on — switched off first"; fi
  lottie_rec want-$1 7 "a input tap $p" ${2:-}
  dump; log "L4-$1 after: [$(xy --state text "$L_WANT")]; snackbar [$(grep -oE 'text="Добавена[^"]*"' $OUT/ui.xml | head -1)]"
  shot owner/lottie/want-$1-screen >/dev/null
  dump; p=$(xy text "$L_WANT" --maxy $((H*90/100))); [ -n "$p" ] && { sleep 4; a input tap $p; sleep 2; }   # off again
  back 2; leave
}
lt_horo() {  # the groups' horo in About: normal swipes until the heading „Групи и състави“ first shows (the horo is
  # under it, not yet on the screen), then the next swipe is recorded (run 2: replaying a count of slow swipes did not
  # land in the same place, the horo was never reached)
  local i y=""
  sec "L5-$1. „За читалището“: the horo (Lottie) above the groups"
  mark l5-$1
  leave; link "$ABOUT_URL" >/dev/null; sleep 6
  for i in $(seq 1 60); do
    a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*50/100)) 600; sleep 1.2
    dump; y=$(python3 $WY nodes $OUT/ui.xml 'Групи и състави' | head -1 | cut -d' ' -f2)
    [ -n "$y" ] && break
  done
  [ -n "$y" ] || { log "L5-$1: „Групи и състави“ not found"; leave; return 1; }
  log "L5-$1: the heading first seen after $i swipes at y=$y (of $H)"
  lottie_rec horo-$1 8 "a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 900" ${2:-}
  dump; log "L5-$1 after: $(python3 $WY nodes $OUT/ui.xml 'Групи и състави' | head -1)"
  shot owner/lottie/horo-$1-screen >/dev/null
  leave
}
lt_error() {  # offline, a page not opened before → the error state (Lottie)
  sec "L6-$1. The error state offline (a site page not loaded before)"
  mark l6-$1
  offline
  lottie_rec error-$1 9 "a am start -a android.intent.action.VIEW -d https://chyavorec.org/dostapnost -n $ACT >/dev/null 2>&1" ${2:-}
  dump; log "L6-$1: $(texts 8 | cut -c1-240)"; shot owner/lottie/error-$1-screen >/dev/null
  leave; online; sleep 4
}
part_w32l() {
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg lottie; DENS=$(dens)
  lt_search normal; lt_notif normal; lt_event normal; lt_want normal; lt_horo normal; lt_error normal
  sec "LR. Reduced motion: animator duration scale 0 — the final frame at once"
  anims 0; ft_app_restart
  lt_search reduced reduced; lt_notif reduced reduced; lt_event reduced reduced; lt_want reduced reduced; lt_horo reduced reduced
  anims 1
  sec "L9. Summary lines"
  grep -E '^MOTION ' $SUM | cut -c1-300 > $OUT/l-summary.txt; cat $OUT/l-summary.txt >> $SUM
  w30_end
}

# ---------------------------------------------------------------- part o: owner screenshots (phone, light, Яворец)
o_home_gallery() {
  local i y
  home_top
  for i in $(seq 1 16); do dump; y=$(python3 $WY nodes $OUT/ui.xml "$L_GALLERY_H" | head -1 | cut -d' ' -f2); [ -n "$y" ] && [ "$y" -lt $((H*30/100)) ] && break; a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*40/100)) 600; sleep 1.3; done
  [ -n "$y" ] && [ "$y" -gt $((H*20/100)) ] && { a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*50/100)) 800; sleep 1.2; }
  sleep 2; ocap home-03-gallery-section 0
  top_of
}
o_greeting_hours() {  # the greeting at 09:00 and 14:00 Sofia (the device clock moved; restored after)
  sec "O-H. The greeting at 09:00, 14:00 and 20:00 on 16 Dec (Europe/Sofia; run 1 used 17 Dec, a name day — the greeting gives way to it by design): device clock moved"
  w29_tz
  set_date 121609002026.00; ft_app_restart; home_top; ocap home-hello-0900 0; home_info at-0900
  set_date 121614002026.00; ft_app_restart; home_top; ocap home-hello-1400 0; home_info at-1400
  set_date 121620002026.00; ft_app_restart; home_top; ocap home-hello-2000 0; home_info at-2000
  ft_date_restore; ft_app_restart
}
part_w32o() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg phone-light; DENS=$(dens)
  sec "O-$CFG. Owner screenshots ($(cfg_desc))"
  mark own
  home_top; ocap home-01-guest-top 1; home_info guest
  a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 600; ocap home-02-guest-scrolled 1.5; top_of
  o_home_gallery
  thread_page article "$LONG_ART" ocap
  thread_page sitepage-history "$HISTORY_URL" ocap
  about_story about ocap
  pal_picker && { ocap settings-01-palette-picker 1; leave; }
  appabout_walk owner ocap
  t_ok hours && o_greeting_hours
  if t_ok dev && [ -f app-dev.apk ]; then
    sec "O-R. The reader signed in (devDebug of 0690d960, demo sign-in DEMO-0001)"
    dev_install; ft_app_restart; warmup
    if dv_login; then
      w30_cfg phone-light-reader
      home_top; oeshot home-04-reader-top; home_info reader; oeshot home-05b-reader-quick-actions
      a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 600; sleep 1.5; oeshot home-05-reader-scrolled; top_of
      ft_night yes; ft_app_restart; w30_cfg phone-dark-reader; home_top; oeshot home-06-reader-top-dark; home_info reader-dark; oeshot home-07-reader-quick-actions-dark; ft_night no; ft_app_restart
      qa_walk reader
    else log "OWNER: the demo sign-in failed — no reader Home"; fi
    a am force-stop $PKG; use_pkg org.chyavorec.app
  else log "OWNER: no devDebug build (app-dev.apk)"; fi
  log "OWNER: $(since_fatal own)"
  w30_end
}

# ---------------------------------------------------------------- part n: the palette „Нощ“ in light and dark
n_set() {  # $1 — label
  local i
  sec "N-$1. Палитра „Нощ“ ($(cfg_desc))"
  mark n-$1
  home_top; ocap home-01-top 1
  a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 600; ocap home-02-scrolled 1.5; top_of
  cat_open; ocap catalog-01 0
  link "$BOOK_URL" >/dev/null; sleep 5; ocap book-01 0; a input swipe $((W/2)) $((H*75/100)) $((W/2)) $((H*40/100)) 500; ocap book-02-scrolled 1.5; back 2
  link "$BOOK_OFF" >/dev/null; sleep 5; ocap book-03-off-shelf 0; back 2
  link_pkg "$EVENTS_URL" >/dev/null; sleep 5; cal_checked || segment calendar
  dump; has 'content-desc="(List view|Изглед списък)"' && { tap content-desc '=List view|=Изглед списък' >/dev/null; sleep 2; }
  ocap events-01-list 1
  open_event 1 && { ocap events-02-leaf 1; back 2; }
  leave
  pal_picker && { ocap settings-01-palette 1; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*35/100)) 600; ocap settings-02-scrolled 1.5; leave; }
  ready >/dev/null; tab more >/dev/null; sleep 2.5; ocap more-01 0
  link_pkg "$SITE/news" >/dev/null; sleep 5; ocap news-01 0; leave
  log "NIGHT $1: $(since_fatal n-$1)"
}
part_w32n() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  warmup
  w30_cfg night-light; DENS=$(dens)
  pal_picker && { pal_set night; log "PALETTE now: $(pal_info)"; leave; }
  n_set light
  ft_night yes; ft_app_restart; w30_cfg night-dark; n_set dark
  t_ok oled && { pal_picker && { dump; tap text 'Черно (OLED)|Black (OLED)' >/dev/null; sleep 3; w30_cfg night-dark-oled; ocap settings-oled 0; leave; home_top; ocap home-oled 1; }; }
  ft_night no; ft_app_restart
  t_ok font && { a settings put system font_scale 2.0; ft_app_restart; w30_cfg night-light-font200; home_top; ocap home-01-top 1; pal_picker && { ocap settings-01-palette 1; leave; }; a settings put system font_scale 1.0; ft_app_restart; }
  w30_end
}

# ---------------------------------------------------------------- part u: upgrade 1.2.50 → 1.2.51 with data
part_w32u() {
  local r s
  helper_install
  [ "$SDK" -lt 33 ] && { dev_locale bg-BG || true; }
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w30c
  sec "U0. Install 1.2.50 ($(cut -c1-90 apk-base-ref.txt)) — fresh"
  inst app-base.apk base apk-base-ref.txt || { log "BASE install failed — part stops"; w30_end; return; }
  CAND=1.2.50
  w30_cfg base; DENS=$(dens)
  launch >/dev/null; sleep 8; dismiss; ready; dims
  warmup
  sec "U1. On 1.2.50: bells on Игнажден and Силивистри; „Искам да прочета“ on two books; palette Шевица"
  bell_set "$T_IGN" b-bell-ignazhden; leave
  bell_set "$T_SIL" b-bell-silivistri; leave
  want_add "$BOOK_URL" && log "WANT: 399560 added" || log "WANT: 399560 not added"
  want_add "$BOOK_GRP" && log "WANT: $INV_GRP added" || log "WANT: $INV_GRP not added"
  if open_want_list; then cap b-want-list 1; log "WANT list on 1.2.50: $(texts 14 | cut -c1-300)"; fi
  leave
  if pal_picker; then pal_set shevitsa; cap b-palette 0; log "PALETTE on 1.2.50: $(pal_info)"; leave; fi
  home_top; cap b-home 0
  a am force-stop $PKG; sleep 2
  w29_pull before
  sec "U2. adb install -r of 1.2.51 over 1.2.50, then the first launch"
  mark upd-pre
  r=$(timeout 180 adb install -r app.apk 2>&1 | tr -d '\r' | tail -1)
  log "adb install -r: $r; now: $(ver)"
  CAND=$(cut -d' ' -f1 apk-ref.txt)
  sleep 3
  mark upd-first
  w30_cfg upgraded
  r=$(launch | tr '\n' ' '); log "first launch after the update: $r"
  sleep 4; wn36 01-whats-new && { tap text '=Добре|=OK|=Разбрах|=Got it|=Затвори|=Close' >/dev/null || back 2; }
  sleep 2; dismiss; ready >/dev/null; cap u-01-first-screen 0
  home_info upgraded
  sleep 15
  log "UPGRADE first launch: $(since_fatal upd-first); process $(a pidof $PKG | tr -d '\r')"
  w29_pull after-open
  sec "U3. After the update: the bells, „Искам да прочета“, the palette, every tab"
  ev_open "$T_IGN" && { s=$(bell_state); cap u-leaf-ignazhden 0; log "UPGRADE bell Игнажден: $s (expected SET)"; }; leave
  ev_open "$T_SIL" && { s=$(bell_state); cap u-leaf-silivistri 0; log "UPGRADE bell Силивистри: $s (expected SET)"; }; leave
  if open_want_list; then cap u-want-list 1; log "WANT list on 1.2.51: $(texts 14 | cut -c1-300)"; fi
  leave
  if pal_picker; then cap u-palette 0; log "UPGRADE palette: $(pal_info) (expected Шевица)"; leave; fi
  for t in home catalog my news more; do ready >/dev/null; tab $t >/dev/null; sleep 4; cap u-tab-$t 0; done
  a am force-stop $PKG; sleep 1; w29_pull after-ui
  log "UPGRADE: $(since_fatal upd-pre)"
  a svc power stayon false
  w30_end
}

# ---------------------------------------------------------------- part r: the reader's Home (devDebug demo sign-in)
part_w32r() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  ime_init
  [ -f app-dev.apk ] || { log "no app-dev.apk"; w30_end; return; }
  dev_install; ft_app_restart; warmup
  if dv_login; then
    w30_cfg phone-light-reader; DENS=$(dens)
    home_top; oeshot home-04-reader-top; home_info reader
    oeshot home-05-reader-quick-actions
    qa_walk reader
    ft_night yes; ft_app_restart; w30_cfg phone-dark-reader; home_top; oeshot home-06-reader-top-dark; home_info reader-dark; oeshot home-07-reader-quick-actions-dark; ft_night no; ft_app_restart
  else log "READER: the demo sign-in failed"; fi
  a am force-stop $PKG; use_pkg org.chyavorec.app
  w30_end
}

# ---------------------------------------------------------------- part e: the notification / widget / shortcut entries
# Run 3: the OpenLink launches lacked the action org.chyavorec.app.action.OPEN_LINK, so the app ignored the link and
# opened Начало (and flew, correctly for Начало). With the action — the path of the app's own notifications and widget.
part_w32e() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w30c
  warmup
  w30_cfg splash; DENS=$(dens)
  ft_app_restart; ft_app_restart
  splash_rec notif-messages-5x 5 "a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link messages"
  splash_rec notif-events-5x 5 "a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link events"
  splash_rec notif-loans-1x 1 "a am start -W -a org.chyavorec.app.action.OPEN_LINK -n $PKG/org.chyavorec.app.OpenLink --es deep_link my/loans"
  splash_rec shortcut-scan-5x 5 "a am start -W -a org.chyavorec.app.SHORTCUT -d chyavorec://app/scan -n $ACT"
  splash_rec home-control-5x 5
  w30_end
}

part_w32c_all() {
  case "$W32C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  case $PART in
    w32f*) part_w32f;;
    w32t*) part_w32t;;
    w32s*) part_w32s;;
    w32c*) part_w32c;;
    w32l*) part_w32l;;
    w32o*) part_w32o;;
    w32n*) part_w32n;;
    w32u*) part_w32u;;
    w32r*) part_w32r;;
    w32e*) part_w32e;;
  esac
  return 0
}
