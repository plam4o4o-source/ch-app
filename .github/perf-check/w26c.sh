# TEMPORARY (debug/w26-check; results in emulator-results/v144check): emulator check of the merged wave 26
# (aa31b92f on claude/charming-rubin-3lzor2, the 1.2.44 candidate). Loaded by run.sh after ft.sh; uses the functions
# of the older parts. Builds: app.apk — prodRelease (minified) x86_64 of aa31b92f, org.chyavorec.app;
# app-base.apk — main 474be27 (release 1.2.43) as org.chyavorec.app.b (A/B steps in the same emulator run).
# Parts (API 33; names ending in 36x — API 36):
#   w26a33 / w26a36x — 1 guest „Моето“ and its tiles, 2 gallery counts (probe, force-stop + relaunch, recording + OCR),
#                      3 „За читалището“ counters, 4 article pill / paragraphs / drop cap / last line, 8 timeline,
#                      9 theme and palette reveal (recordings), 10 catalogue search typing; on API 33 also the A/B
#                      steps (guest tiles, gallery) on 1.2.43
#   w26b33 / w26b36x — 5 English: every screen (tour) + Cyrillic scan of the dumps, font 1.5 English; 6 tablet Home
#                      (1600x2560 px at density 320 = 800x1280 dp, portrait and landscape)
#   w26w33 / w26w36x — 7 both widgets pinned from Settings; the opening-hours line; the device clock across 16:30 on
#                      a Monday (the alarm at nextChange + 1 s) and a jump to Tuesday 07:59 → 08:00; English
W26C_PARTS=" w26a33 w26a36x w26b33 w26b36x w26w33 w26w36x "
W20_PARTS="$W20_PARTS $W26C_PARTS"
WC=$H_/w26c.py
RX_GUEST='Влез, за да видиш|Sign in to see'
RX_EXPIRED='Сесията е изтекла|session has expired'
L_ABOUT='=За читалището|=About us'
REC_SS=0

# ---------------------------------------------------------------- common
# Screen recording around one command: frames (JPEG, 540 px wide) in $OUT/frames/<name>/ and a contact sheet.
wc_rec() {  # $1 — name, $2 — seconds after the command, $3 — frames/s, $4… — the command
  local name=$1 secs=$2 fps=$3 f t0 t1 rp n; shift 3
  mkdir -p $OUT/rec $OUT/frames/$name; rm -f $OUT/frames/$name/*; f=$OUT/rec/$name.mp4; rm -f $f; a rm -f /sdcard/rec.mp4
  adb shell screenrecord --time-limit $((secs + 4)) --size 540x1200 --bit-rate 6000000 /sdcard/rec.mp4 >/dev/null 2>&1 &
  rp=$!; t0=$(now_ms); sleep 2
  t1=$(now_ms); "$@"
  wait $rp 2>/dev/null; sleep 1
  timeout 40 adb pull /sdcard/rec.mp4 $f >/dev/null 2>&1
  if [ -s $f ]; then
    REC_SS=$(python3 -c "print(max(0, ($t1 - $t0) / 1000.0 - 0.3))")
    ffmpeg -loglevel error -ss $REC_SS -t $((secs + 1)) -i $f -vf fps=$fps,scale=540:-2 -q:v 4 $OUT/frames/$name/f%03d.jpg
    n=$(ls $OUT/frames/$name 2>/dev/null | wc -l)
    python3 $A6 sheets $OUT/sheets/frames-$name 20 $(ls $OUT/frames/$name/*.jpg | sort) >/dev/null 2>&1
    log "REC $name: $n frames at $fps/s, frame 1 ≈ 0.3 s before the command (frame k ≈ command + (k-1)/$fps s - 0.3 s; a tap lands ~0.3-0.8 s after the command starts)"
  else log "REC $name: no recording file"; fi
}
# The "N снимки" labels read by tesseract in each frame of the last recording (10/s, scaled 2×).
wc_ocr() {  # $1 — recording name
  command -v tesseract >/dev/null || { log "OCR $1: tesseract not installed"; return 0; }
  [ -s "$OUT/rec/$1.mp4" ] || { log "OCR $1: no recording"; return 0; }
  local d=$OUT/ocrtmp f t
  rm -rf $d; mkdir -p $d
  ffmpeg -loglevel error -ss $REC_SS -t 4 -i $OUT/rec/$1.mp4 -vf fps=10,scale=1080:-2 $d/f%03d.png
  for f in $d/*.png; do
    t=$(timeout 25 tesseract $f - -l bul+eng --psm 11 2>/dev/null | tr '\n' ' ' | grep -oE '[0-9]+ *(сним|cним|снuм|photo)[^ ]*' | grep -oE '^[0-9]+' | tr '\n' ',')
    echo "$(basename $f .png):${t%,}"
  done > $OUT/ocr-$1.txt
  rm -rf $d
  log "OCR $1 (frame:counts read, 10 frames/s from 0.3 s before the tap): $(tr '\n' ' ' < $OUT/ocr-$1.txt | cut -c1-900)"
}
wc_cfg() { CFG=$1; DENS=$(dens); dims; : > $OUT/a11y-$CFG.txt; }
ftext() { grep -oE '<node [^>]*class="android.widget.EditText"[^>]*>' $OUT/ui.xml 2>/dev/null | head -1 | grep -oE ' text="[^"]*"' | head -1; }
wc_end() {
  sec "Z0. Crashes and ANRs of the whole part"
  log "W26C $PART (API $SDK): $(since_fatal w26c); FATAL lines $(grep -c 'FATAL EXCEPTION' $OUT/logcat-live.txt), ANR lines $(grep -c 'ANR in ' $OUT/logcat-live.txt), app process deaths $(grep -cE 'Process org\.chyavorec\.app[^ ]* .*has died' $OUT/logcat-live.txt)"
  grep -E 'FATAL EXCEPTION|ANR in |Process: org\.chyavorec' -A2 $OUT/logcat-live.txt | head -20 | cut -c1-240 | tee -a $SUM
  all_sheets
  diag_end
}

# ---------------------------------------------------------------- 1. guest „Моето“
my_tile() {  # $1 — tile label (exact, bg|en): on „Моето“, scrolled to it → tapped
  local i p=""
  ready >/dev/null; tab my >/dev/null; sleep 2.5; dims
  for i in 1 2 3 4 5; do dump; p=$(xy text "$1" --maxy $((H*92/100))); [ -n "$p" ] && break; sw_up 400; sleep 1; done
  [ -n "$p" ] || { log "MY tile '$1' not found: $(texts 20 | cut -c1-300)"; debug_ui my-tile; return 1; }
  a input tap $p; sleep 4
}
guest_log() { dump; log "GUEST $1: invitation $(has "$RX_GUEST" && echo SHOWN || echo absent); 'session expired' $(has "$RX_EXPIRED" && echo SHOWN || echo absent); sign-in button $(has 'text="(Вход|Sign in)"' && echo yes || echo no); $(texts 12 | cut -c1-420)"; }
w_guest() {  # $1 — new | base
  local L=$1
  wc_cfg guest-$L
  sec "1-$L. Guest, never signed in: „Моето“, its tiles „Моите книги“ / „Моето членство“ and the history link"
  ready; tab my; sleep 3; cap 01-my 0
  log "GUEST $L Моето: tiles with '· след вход': $(grep -oE 'text="[^"]*(след вход|after sign-in)[^"]*"' $OUT/ui.xml | tr '\n' ' ')"
  log "GUEST $L Моето texts: $(texts 30 | cut -c1-700)"
  sw_up 500; cap 01b-my-2 1.5; top_of
  if my_tile '=Моите книги|=My books'; then cap 02-loans 0; guest_log "$L Моите книги"; sw_up 400; cap 02b-loans-2 1; fi
  leave
  if my_tile '=Моето членство|=My membership'; then cap 03-membership 0; guest_log "$L Моето членство"; fi
  leave
  open_link_dev my/history 5; cap 04-history 0; guest_log "$L history (deep link my/history)"; leave
  open_link_dev my/loans 5; cap 05-loans-link 0; guest_log "$L loans (deep link my/loans)"; leave
}

# ---------------------------------------------------------------- 2. gallery counts
gcount() { python3 $WC counts $OUT/ui.xml; }
w_gallery() {  # $1 — new | base
  local L=$1 i t0 c pg k
  sec "2-$L. Gallery on a fresh install: the album counts while the photos are probed (every 2 s for ~25 s), albums 1 and 3, the viewer"
  mark gal-$L
  open_gallery || { log "GALLERY $L: not opened"; leave; return 1; }
  t0=$(now_ms)
  waitfor "$RX_GALLERY_LOADED" 40 || { log "GALLERY $L: no counts in 40 s: $(texts 10 | cut -c1-200)"; shot w26/gal-$L-noload >/dev/null; leave; return 1; }
  shot w26/gal-$L-01-first >/dev/null
  log "GALLERY $L first counts (${WAITED} ms after the screen opened): [$(gcount)]"
  log "GALLERY $L albums: $(texts 40 | cut -c1-800)"
  for i in $(seq 1 10); do sleep 2; dump; c=$(gcount); log "GALLERY $L counts at +$(( ($(now_ms) - t0) / 1000 )) s: [$c]"; done
  shot w26/gal-$L-02-after-25s >/dev/null
  for k in 1 3; do
    dump; open_album $k >/dev/null || { log "GALLERY $L: no album $k"; continue; }
    if wait_cells 20; then
      sleep 4; dump; shot w26/gal-$L-1$k-album >/dev/null
      log "ALBUM $L $k: '$(texts 3 | cut -c1-160)'; visible cells $(photo_cells | wc -l)"
      if open_photo 1 >/dev/null; then sleep 2; pg=$(viewer_page); shot w26/gal-$L-1$k-viewer >/dev/null; log "VIEWER $L album $k: $pg"; back 1.5; fi
    else log "ALBUM $L $k: no cells: $(texts 8 | cut -c1-200)"; fi
    back 1.5; sleep 1.5; dump; log "GALLERY $L counts after album $k: [$(gcount)]"
  done
  shot w26/gal-$L-03-end >/dev/null
  log "GALLERY $L: $(since_fatal gal-$L)"
  leave
}
w_gallery_pd() {  # $1 — new | base
  local L=$1 i p="" pg
  sec "2b-$L. Force-stop and relaunch: Gallery and album 1 must show the corrected counts at once (screen recording 15/s, OCR of the counts)"
  sleep 5; a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 5; dismiss; ready >/dev/null
  tab more >/dev/null; sleep 2.5; dims
  for i in 1 2 3 4; do dump; p=$(xy text "$L_GALLERY"); [ -n "$p" ] && break; sw_up 300; sleep 1; done
  [ -n "$p" ] || { log "GALLERY-PD $L: Gallery tile not found"; leave; return 1; }
  mark gpd-$L
  log "GALLERY-PD $L: app pid $(pidof_app) (new process after force-stop)"
  wc_rec gal-pd-$L 4 15 a input tap $p
  dump; log "GALLERY-PD $L counts in the dump after the recording (~5 s): [$(gcount)]"; shot w26/gal-$L-pd-01 >/dev/null
  wc_ocr gal-pd-$L
  dump; p=$(xy --all text 'снимки|снимка|photos|photo' | sed -n 1p)
  if [ -n "$p" ]; then
    wc_rec gal-pd-album-$L 3 10 a input tap $p
    wait_cells 15 >/dev/null; shot w26/gal-$L-pd-02-album >/dev/null; log "GALLERY-PD $L album 1: visible cells $(photo_cells | wc -l); $(texts 3 | cut -c1-140)"
    if open_photo 1 >/dev/null; then sleep 1.5; pg=$(viewer_page); shot w26/gal-$L-pd-03-viewer >/dev/null; log "GALLERY-PD $L viewer album 1: $pg"; back 1.5; fi
    back 1.5
  fi
  sec "2c-$L. Process killed in the background (am kill) and the viewer restored: page counter"
  if open_gallery && waitfor "$RX_GALLERY_LOADED" 20 && open_album 1 >/dev/null && open_photo 2 >/dev/null; then
    sleep 1.5; log "GALLERY-PK $L viewer before: $(viewer_page)"
    go_home 2; a am kill $PKG; sleep 2.5; log "GALLERY-PK $L: process after am kill: '$(pidof_app)'"
    launch >/dev/null; sleep 1; shot w26/gal-$L-pk-01-restored-1s >/dev/null; sleep 3; pg=$(viewer_page); shot w26/gal-$L-pk-02-restored >/dev/null
    log "GALLERY-PK $L viewer after the restore: $pg; $(texts 4 | cut -c1-120)"
  fi
  log "GALLERY-PD $L: $(since_fatal gpd-$L)"
  leave
}

# ---------------------------------------------------------------- 3. About counters
w_about() {
  local i n
  wc_cfg about
  sec "3. „За читалището“ (About): the counters as separate stat cards"
  mark about
  more_tile "$L_ABOUT" || return 1
  sleep 5; cap 01-top 0
  for i in $(seq 1 14); do
    dump; n=$(python3 $WC stats $OUT/ui.xml | grep -cE "^  .*'(1922|7 ?200)")
    [ "$n" -gt 0 ] && break
    a input swipe $((W/2)) $((H*72/100)) $((W/2)) $((H*40/100)) 500; sleep 1.2
  done
  cap 02-counters 1
  log "ABOUT counters ($i swipes): $(python3 $WC stats $OUT/ui.xml | tr '\n' '|' | cut -c1-1200)"
  a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*45/100)) 500; cap 03-counters-2 1.5
  a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*45/100)) 500; cap 04-counters-3 1.5
  log "ABOUT: $(since_fatal about)"
  leave
}

# ---------------------------------------------------------------- 4. article
pill() { dump; python3 $WC pill $OUT/ui.xml $W $H; }
w_article() {
  local i s prev=""
  wc_cfg article
  sec "4. Article: the action pill hides on reading down and returns on scroll up and at the end; paragraphs, drop cap, the last line"
  mark art
  ART_URL=$(timeout 90 python3 $H_/find_article.py long 2>/dev/null | cut -f1)
  log "ARTICLE (the longest in news.json): ${ART_URL:-none found → the first in the list}"
  open_article || log "ARTICLE: 'Режим за четене' not seen after opening: $(texts 8 | cut -c1-200)"
  sleep 2; cap 01-top 0; log "PILL top: $(pill)"
  a input swipe $((W/2)) $((H*65/100)) $((W/2)) $((H*40/100)) 700; sleep 1.5; cap 02-down 0; log "PILL after a short scroll down: $(pill)"
  a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*60/100)) 600; sleep 1.5; cap 03-up 0; log "PILL after a short scroll up: $(pill)"
  a input swipe $((W/2)) $((H*60/100)) $((W/2)) $((H*52/100)) 2500; sleep 1.5; cap 04-slow-down 0; log "PILL after a slow drag down (~$((H*8/100)) px in 2.5 s): $(pill)"
  a input swipe $((W/2)) $((H*50/100)) $((W/2)) $((H*53/100)) 1500; sleep 1.5; log "PILL after a tiny drag up ($((H*3/100)) px): $(pill)"
  a input swipe $((W/2)) $((H*50/100)) $((W/2)) $((H*60/100)) 1500; sleep 1.5; cap 05-slow-up 0; log "PILL after a slow drag up ($((H*10/100)) px): $(pill)"
  for i in $(seq 1 40); do
    a input swipe $((W/2)) $((H*80/100)) $((W/2)) $((H*20/100)) 150; sleep 0.6
    if [ $((i % 3)) = 0 ]; then dump; s=$(texts 80 | md5sum); [ "$s" = "$prev" ] && break; prev=$s; fi
  done
  sleep 2; cap 06-end 0; log "PILL at the end ($i flings): $(pill)"
  a input swipe $((W/2)) $((H*50/100)) $((W/2)) $((H*80/100)) 400; sleep 1.5; cap 07-end-up 0; log "PILL a bit above the end: $(pill)"
  for i in 1 2 3; do a input swipe $((W/2)) $((H*80/100)) $((W/2)) $((H*20/100)) 150; sleep 0.6; done
  sleep 2; cap 08-end-again 0; log "PILL at the end again: $(pill)"
  log "ARTICLE: $(since_fatal art)"
  back 2; leave
}

# ---------------------------------------------------------------- 8. timeline
w_timeline() {
  wc_cfg timeline
  sec "8. Timeline: the embroidered thread stitches"
  mark tl
  more_tile "$L_TIMELINE" || return 1
  sleep 4; cap 01-top 0
  a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*40/100)) 800; cap 02 2
  swipes3; cap 03 2
  swipes3; cap 04 2
  log "TIMELINE: $(since_fatal tl)"
  leave
}

# ---------------------------------------------------------------- 9. theme reveal
burst() {  # $1 — name, $2 — "x y": tap + 4 screencaps at once + one after 1.5 s
  local f
  a "rm -f /sdcard/rv*.png; input tap $2; screencap -p /sdcard/rv1.png; screencap -p /sdcard/rv2.png; screencap -p /sdcard/rv3.png; screencap -p /sdcard/rv4.png; sleep 1.5; screencap -p /sdcard/rv5.png" >/dev/null 2>&1
  mkdir -p $OUT/shots/theme
  for f in 1 2 3 4 5; do timeout 20 adb pull /sdcard/rv$f.png $OUT/shots/theme/$1-$f.png >/dev/null 2>&1; done
  log "BURST $1: $(for f in 1 2 3 4 5; do printf '%s ' "$(python3 $FT lum $OUT/shots/theme/$1-$f.png 2>/dev/null | tail -1)"; done) (mean brightness of each screencap)"
}
theme_pick() {  # $1 — option label: Settings › Тема → the dialog → TP (position of the option) or 1
  local i p=""
  for i in 1 2 3; do dump; p=$(xy text '=Тема|=Theme'); [ -n "$p" ] && break; sw_down 300; sleep 1; done
  [ -n "$p" ] || { log "THEME: row 'Тема' not found"; return 1; }
  a input tap $p; sleep 2; dump; TP=$(xy text "$1" --last)
  [ -n "$TP" ] || { log "THEME: option '$1' not found: $(texts 12 | cut -c1-200)"; back 1.5; return 1; }
}
w_theme() {
  local i p
  wc_cfg theme
  sec "9. Settings: palette and theme changes with the circular reveal (recordings 20 frames/s, a screencap burst), logcat"
  anims 1; log "$(anim_state)"
  mark theme
  open_settings || return 1
  sleep 1.5; cap 01-settings 0
  for i in 1 2 3 4; do dump; p=$(xy text '=Шевица|=Shevitsa'); [ -n "$p" ] && break; sw_up 300; sleep 1; done
  if [ -n "$p" ]; then
    wc_rec palette-shevitsa 2 20 a input tap $p
    cap 02-shevitsa 1; log "PALETTE → Шевица: $(python3 $FT lum $OUT/shots/tour/theme/02-shevitsa.png 2>/dev/null | tail -1)"
    dump; p=$(xy text '=Яворец|=Yavorets'); [ -n "$p" ] && { burst yavorets "$p"; cap 03-yavorets 1; }
    dump; p=$(xy text '=Левски|=Levski'); [ -n "$p" ] && { wc_rec palette-levski 2 20 a input tap $p; cap 03b-levski 1; }
    dump; p=$(xy text '=Яворец|=Yavorets'); [ -n "$p" ] && { a input tap $p; sleep 2; }
  else log "PALETTE: swatch 'Шевица' not found: $(texts 20 | cut -c1-300)"; fi
  top_of
  if theme_pick '=Тъмна|=Dark'; then cap 04-theme-dialog 0; wc_rec theme-dark 2 20 a input tap $TP; cap 05-dark 1; fi
  for i in 1 2 3; do dump; p=$(xy text 'OLED'); [ -n "$p" ] && break; sw_up 300; sleep 1; done
  if [ -n "$p" ]; then wc_rec oled-on 2 20 a input tap $p; cap 06-oled 1; dump; p=$(xy text 'OLED'); [ -n "$p" ] && { a input tap $p; sleep 2; }; else log "THEME: no OLED switch in dark"; fi
  top_of
  if theme_pick '=Светла|=Light'; then wc_rec theme-light 2 20 a input tap $TP; cap 07-light 1; fi
  top_of
  if theme_pick '=Както системата|=System default'; then a input tap $TP; sleep 2; cap 08-system 1; fi
  log "THEME logcat lines (errors / exceptions since the marker): $(since theme 'FATAL|AndroidRuntime|ANR in|IllegalState|OutOfMemory|Exception' | grep -v PERFCHECK | head -8 | cut -c1-220 | tr '\n' '|')"
  log "THEME: $(since_fatal theme)"
  leave
}

# ---------------------------------------------------------------- 10. catalogue search typing
w_search() {
  local n0
  wc_cfg search
  sec "10. Catalogue search: typing through the test IME (Cyrillic), the row under the field, „×“ clears, deleting"
  mark srch
  ime_init
  ready; tab catalog; waitfor "$RX_RESULTS" 60 >/dev/null; n0=$(rcount); cap 01-all 0; log "SEARCH all: $n0 results"
  ime_use pc
  tap text "$L_SEARCH" >/dev/null || tap class EditText >/dev/null; sleep 1.5; cap 02-focused 0; log "SEARCH focused: IME $(ime_shown); $(texts 14 | cut -c1-300)"
  ime_type "ва" 300; sleep 1.2; cap 03-va 0; log "SEARCH 'ва': field [$(ftext)] $(rcount) results; $(texts 14 | cut -c1-300)"
  ime_type "зов" 300; sleep 4; cap 04-vazov 0; log "SEARCH 'вазов': field [$(ftext)] $(rcount) results; $(texts 14 | cut -c1-300)"
  dump; if tap content-desc '=Изчисти|=Clear' >/dev/null; then sleep 2.5; cap 05-cleared 0; log "SEARCH after „×“: field [$(ftext)] $(rcount) results (all: $n0); IME $(ime_shown)"; else log "SEARCH: no „×“ (Изчисти/Clear) button: $(texts 14 | cut -c1-300)"; fi
  ime_type "12" 300; sleep 3; cap 06-12 0; log "SEARCH '12': field [$(ftext)] $(rcount) results"
  ime_del 2 300; sleep 3; cap 07-deleted 0; log "SEARCH after deleting both: field [$(ftext)] $(rcount) results (all: $n0)"
  ime_type "щъркел" 120; sleep 4; cap 08-shtarkel 0; log "SEARCH 'щъркел': field [$(ftext)] $(rcount) results; $(texts 10 | cut -c1-240)"
  dump; tap content-desc '=Изчисти|=Clear' >/dev/null; sleep 2; dump; log "SEARCH cleared again: field [$(ftext)] $(rcount) results"
  ime_use default; hide_ime
  log "SEARCH: $(since_fatal srch)"
  leave
}

part_w26a() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w26c
  warmup
  w_guest new
  w_gallery new
  w_gallery_pd new
  w_about
  w_article
  w_timeline
  w_theme
  w_search
  if [ "$SDK" = 33 ] && [ -f app-base.apk ]; then
    sec "AB. The same guest and gallery steps on main 474be27 (release 1.2.43, org.chyavorec.app.b)"
    timeout 240 adb install -r app-base.apk 2>&1 | tail -1
    use_pkg org.chyavorec.app.b
    a cmd locale set-app-locales $PKG --locales bg-BG; a pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
    log "BASE installed: $(cat apk-base-ref.txt 2>/dev/null | cut -c1-120); $(ver)"
    launch >/dev/null; sleep 7; dismiss; ready >/dev/null; dims
    tab catalog >/dev/null; waitfor "$RX_RESULTS" 120 >/dev/null; tab home >/dev/null; sleep 3
    w_guest base
    w_gallery base
    w_gallery_pd base
    a am force-stop $PKG
    use_pkg org.chyavorec.app
  fi
  wc_end
}

# ---------------------------------------------------------------- 5. English, 6. tablet
w_bigfont_en() {
  local t
  a settings put system font_scale 1.5; ft_app_restart; wc_cfg font150-en
  sec "5b. Font scale 1.5, English: tab labels, Home covers, the other tabs"
  tab home >/dev/null; capx 01-home 3; log "TABS $CFG: $(python3 $WC tabs $OUT/ui.xml $H)"
  sw_up 500; capx 01b-home-2 1.5; sw_up 500; capx 01c-home-3 1.5; sw_up 500; capx 01d-home-4 1.5; top_of
  for t in catalog news my more; do tab $t >/dev/null; sleep 3; capx 02-$t 1; done
  log "TABS $CFG (on More): $(python3 $WC tabs $OUT/ui.xml $H)"
  a settings put system font_scale 1.0; sleep 2
}
w_tablet() {
  sec "6. Tablet: 1600x2560 px at density 320 (800x1280 dp, Home = TABLET) and landscape (1280x800 dp, Home = SPLIT)"
  a wm size 1600x2560; a wm density 320; sleep 4; ft_app_restart; wc_cfg tablet-portrait
  log "TABLET: $(cfg_desc)"
  tab home >/dev/null; cap 01-home 4; sw_up 600; cap 01b-home-2 1.5; sw_up 600; cap 01c-home-3 1.5; top_of
  rot 1; sleep 3; ready >/dev/null; wc_cfg tablet-landscape
  log "TABLET: $(cfg_desc)"
  tab home >/dev/null; cap 01-home 4; sw_up 500; cap 01b-home-2 1.5; sw_up 500; cap 01c-home-3 1.5; top_of
  ft_lang en-US; ft_app_restart; wc_cfg tablet-landscape-en; tab home >/dev/null; cap 01-home 4; sw_up 500; cap 01b-home-2 1.5
  ft_lang bg-BG
  rot 0; a wm size reset; a wm density reset; sleep 3; dims
  ft_app_restart
}
part_w26b() {
  helper_install
  a am force-stop $PKG
  anims 1
  mark w26c
  warmup
  sec "5a. English (app locale en-US): every screen; texts with Cyrillic letters on each screen"
  ft_lang en-US
  tour en-light
  python3 $WC cyr $PKG $(ls $OUT/a11y/en-light/*.xml 2>/dev/null | sort) > $OUT/cyr-en-light.txt 2>&1
  cut -c1-600 $OUT/cyr-en-light.txt | tee -a $SUM
  wc_cfg en-extra
  link "$SITE/kontakti" >/dev/null; sleep 4
  for i in 1 2 3 4 5; do dump; has 'Monday|Mon|Opening hours|Hours' && break; a input swipe $((W/2)) $((H*70/100)) $((W/2)) $((H*45/100)) 500; sleep 1; done
  cap 01-contacts-hours 1; log "CONTACTS en hours: $(grep -oE 'text="[^"]*([0-9]{2}:[0-9]{2}|Monday|Friday|Saturday|Sunday|closed|почивен|[Пп]онеделник|[Пп]етък|[Сс]ъбота|[Нн]еделя)[^"]*"' $OUT/ui.xml | tr '\n' ' ' | cut -c1-600)"
  back 2
  python3 $WC cyr $PKG $(ls $OUT/a11y/en-extra/*.xml 2>/dev/null) | cut -c1-600 | tee -a $SUM
  w_bigfont_en
  python3 $WC cyr $PKG $(ls $OUT/a11y/font150-en/*.xml 2>/dev/null | sort) | cut -c1-600 | tee -a $SUM
  ft_lang bg-BG
  w_tablet
  wc_end
}

# ---------------------------------------------------------------- 7. widgets
wpoll() {  # → WOPEN: the opening-hours line of the main widget (the home page with the widget)
  local i
  go_home 2
  for i in 0 1 2; do
    dump; grep -q "$PKG:id/widget_open_text" $OUT/ui.xml && break
    [ $i -lt 2 ] && { a input swipe $((W*88/100)) $((H*55/100)) $((W*12/100)) $((H*55/100)) 220; sleep 2; }
  done
  WOPEN=$(python3 $WC nodes $OUT/ui.xml 'id/widget_open_text$' | head -1 | grep -oE " text='[^']*'" | head -1 | sed "s/^ text=//")
}
wst() { log "WSTATUS $1 (device $(a "date '+%a %H:%M:%S %Z'" | tr -d '\r')): $(python3 $WC nodes $OUT/ui.xml 'id/widget_(open_text|open|open_dot|title|scan|catalog|sign_in|guest_text|logo|book_title|book_author)$' | tr '\n' '|' | cut -c1-1400)"; }
walarm() { log "ALARM $1: $(a dumpsys alarm 2>/dev/null | tr -d '\r' | grep -A3 'OPEN_STATUS' | tr -s ' ' | head -8 | tr '\n' '|' | cut -c1-600)"; }
wnudge() { a am broadcast -a org.chyavorec.app.widget.OPEN_STATUS -n $PKG/org.chyavorec.app.widget.ChitalishteWidgetReceiver 2>&1 | tr -d '\r' | tail -1; }
wwatch() {  # $1 — label, $2 — HHMMSS on the device to watch until: the line every ~15 s, a shot when it changes
  local last="$WOPEN" now k=0
  while :; do
    now=$(a "date +%H%M%S" | tr -d '\r')
    [ "$now" \> "$2" ] && break
    k=$((k + 1)); [ $k -gt 40 ] && break
    sleep 12; wpoll
    log "WATCH $1 $(a "date '+%H:%M:%S'" | tr -d '\r'): [$WOPEN]$([ "$WOPEN" != "$last" ] && echo '  ← CHANGED')"
    [ "$WOPEN" != "$last" ] && shot widget/$1-changed-$(a "date +%H%M%S" | tr -d '\r') >/dev/null
    last="$WOPEN"
  done
}
part_w26w() {
  helper_install
  anims 1
  a svc power stayon true; a settings put system screen_off_timeout 1800000
  mark w26c
  warmup
  log "launcher: $(launcher)"
  sec "7a. Both widgets pinned from Settings › Уиджети (guest, device clock as the runner's)"
  pin_from_settings 'Добави уиджета|Add the .* widget|Add the widget' main; wd_state 10-main
  pin_from_settings 'Добави „Книга на деня“|Книга на деня|Book of the day' book; wd_state 20-both
  wst 20-both
  wpoll; log "WIDGET line now: [$WOPEN]"; walarm 20-both
  sec "7b. Device clock Monday 30 Nov 16:28:40 Europe/Sofia (Mon–Thu 08:00–16:30): expect „Затваря в 16:30“, then by itself after 16:30:01 (+ alarm window ≤ 2 min) „Затворено · утре 08:00“"
  ft_tz Europe/Sofia
  set_date 113016282026.40; ft_sysdlg
  log "nudge (the alarm's own broadcast, OPEN_STATUS): $(wnudge)"; sleep 6
  wd_state 30-mon-1628; wst 30-mon-1628; wpoll; log "WIDGET line at $(a "date '+%H:%M:%S'" | tr -d '\r'): [$WOPEN]"; walarm 30-mon-1628
  wwatch mon 163330
  wd_state 31-mon-after; wst 31-mon-after; walarm 31-mon-after
  sec "7c. Clock jumped forward to Tuesday 1 Dec 07:59:20 (the midnight alarm is now in the past), then 08:00 opening"
  set_date 120107592026.20; ft_sysdlg; sleep 8
  wpoll; log "WIDGET line after the jump at $(a "date '+%H:%M:%S'" | tr -d '\r'): [$WOPEN]"; shot widget/40-tue-0759 >/dev/null; wst 40-tue-0759; walarm 40-tue-0759
  wwatch tue 080300
  wd_state 41-tue-after; wst 41-tue-after; walarm 41-tue-after
  sec "7d. Friday 4 Dec 15:59:20 → 16:00 („Затваря скоро“ on Friday, closes 16:00)"
  set_date 120415592026.20; ft_sysdlg; log "nudge: $(wnudge)"; sleep 6
  wpoll; log "WIDGET line at $(a "date '+%H:%M:%S'" | tr -d '\r'): [$WOPEN]"; shot widget/50-fri-1559 >/dev/null; walarm 50-fri-1559
  wwatch fri 160300
  wd_state 51-fri-after; wst 51-fri-after
  sec "7e. English (app language) and dark, Saturday 12:00 (closed, the longest line „Closed · Mon 08:00“)"
  set_date 120512002026.00; ft_sysdlg
  ft_lang en-US; log "nudge: $(wnudge)"; sleep 6; wd_state 60-en-sat; wst 60-en-sat
  a cmd uimode night yes; sleep 5; log "nudge: $(wnudge)"; sleep 5; wd_state 61-en-sat-dark; wst 61-en-sat-dark
  a cmd uimode night no; ft_lang bg-BG; log "nudge: $(wnudge)"; sleep 5; wd_state 62-bg-sat; wst 62-bg-sat
  ft_date_restore
  wd_state 70-restored; wst 70-restored
  a svc power stayon false
  wc_end
}

part_w26c() {
  case "$W26C_PARTS" in *" $PART "*) ;; *) return 1;; esac
  case $PART in
    w26a*) part_w26a;;
    w26b*) part_w26b;;
    w26w*) part_w26w;;
  esac
  return 0
}
