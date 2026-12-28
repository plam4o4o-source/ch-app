# TEMPORARY (debug/w30-check; results in emulator-results/v164/store): store screenshots of the released 1.2.64
# (v1.2.64 = a71e561ba). Screenshots only, nothing measured. The devDebug build of the tag with w39-devstamp.py (as the
# 1.2.60 pictures: no FLAG_SECURE; ЯВОРА's /api/javora answered INSIDE the app, the network guard — nothing of ЯВОРА
# reaches the site; run 1 used w41-devstamp, whose TestSiteGuard always blocks /data/news.json — home and news were
# „Няма връзка“; run 2 uses w39 only, so news / photos are the real public site, read-only GETs). No real sign-in (only the dev flavour's demo reader DEMO-0001, for the optional year story, taken last), no
# form, no hold, nothing shared. Status bar: SystemUI demo mode, 10:00. Full-size PNGs in $OUT/store (not converted).
W45S_PARTS=" s45_36x "
W20_PARTS="$W20_PARTS $W45S_PARTS"

sbdemo() {  # the clean status bar: demo mode, 10:00, full battery and Wi-Fi, no notification icons
  a settings put global sysui_demo_allowed 1
  local c
  for c in "enter" "clock -e hhmm 1000" "battery -e level 100 -e plugged false -e powersave false" \
    "network -e wifi show -e level 4 -e fully true" "network -e mobile hide" \
    "network -e airplane hide" "notifications -e visible false" \
    "status -e volume hide -e bluetooth hide -e location hide -e alarm hide -e sync hide -e mute hide -e speakerphone hide -e zen hide"; do
    a am broadcast -a com.android.systemui.demo -e command $c >/dev/null 2>&1
  done
  [ "${1:-}" = q ] || log "STATUS BAR demo mode: sysui_demo_allowed $(a settings get global sysui_demo_allowed | tr -d '\r'), demo on $(a settings get global sysui_tuner_demo_on | tr -d '\r')"
}
sshot() {  # $1 — name ($OUT/store/$1.png, full size): banner and texts logged
  local f=$OUT/store/$1.png
  mkdir -p "$(dirname "$f")"; sbdemo q; sleep 1.2; dump
  a screencap -p /sdcard/st.png && timeout 30 adb pull /sdcard/st.png "$f" >/dev/null 2>&1
  log "STORE $1: $(python3 -c 'import sys; from PIL import Image; print("%dx%d" % Image.open(sys.argv[1]).size)' "$f" 2>/dev/null || echo 'NO FILE'); demo banner $(has 'ДЕМО ДАННИ|DEMO DATA' && echo 'SHOWN (not for the store)' || echo none); [$(texts 12 | cut -c1-420)]"
}
imgwait() {  # $1 — max s: until no progress indicator is in the dump (photos and lists loaded), then 2 s more
  local i
  for i in $(seq 1 ${1:-15}); do dump; grep -q 'ProgressBar' $OUT/ui.xml 2>/dev/null || break; sleep 1; done; sleep 2
}
part_s45() {
  local p i t
  helper_install; mark w30c; ime_init; anims 1
  CFG39=store; CFG40=store; OWN_DIR=""
  [ -f app-devstamp.apk ] || { log "no app-devstamp.apk"; w30_end; return; }
  sbdemo
  sec "S0. Fresh install of the devDebug 1.2.64 (v1.2.64 + w39-devstamp), Bulgarian; first start, prompts dismissed"
  yinst fresh || { w30_end; return; }
  a am force-stop $PKG; launch >/dev/null; sleep 7; dismiss; ready >/dev/null; dims
  sec "S1. (extra) The catalogue at its first opening — the large open book"
  tab catalog >/dev/null; t=$SECONDS
  for i in 1 2 3 4 5 6; do sleep 1.2; sshot extra/catalog-first-$i >/dev/null; done
  log "CATALOG first opening: 6 shots in $((SECONDS - t)) s"
  waitfor "$RX_RESULTS" 150 >/dev/null; sleep 2; sshot extra/catalog-first-loaded
  sec "S2. home — „Начало“ with the real news and photos"
  tab home >/dev/null; sleep 2; top38 >/dev/null 2>&1; imgwait 20; sleep 4; sshot home; sleep 7; sshot home-alt
  sec "S3. home-en — the same in English"
  a cmd locale set-app-locales $PKG --locales en-US; a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 7; dismiss; ready >/dev/null
  tab home >/dev/null; sleep 2; top38 >/dev/null 2>&1; imgwait 20; sleep 4; sshot home-en; sleep 7; sshot home-en-alt
  log "app locale now: $(a cmd locale get-app-locales $PKG | tr -d '\r')"
  a cmd locale set-app-locales $PKG --locales bg-BG; a am force-stop $PKG; sleep 1; launch >/dev/null; sleep 6; dismiss; ready >/dev/null
  sec "S4. yavora — „Кога е роден Васил Левски?“ answered from the site (locally, no consent, nothing to BgGPT)"
  yflags
  if yopen more; then
    YWAIT=40 yask "Кога е роден Васил Левски?" store; sleep 2; sshot yavora
    a input swipe $((W/2)) $((H*45/100)) $((W/2)) $((H*75/100)) 600; sleep 1.5; sshot yavora-alt
  else log "STORE yavora: FAIL — ЯВОРА did not open"; fi
  leave
  sec "S5. article — „С хоро и песен във Водица“ opened from the news"
  ready >/dev/null; tab news >/dev/null; sleep 5
  if bring_any 'С хоро и песен във Водица' 40; then a input tap $P_FOUND; sleep 4; imgwait 20; sleep 3; sshot article
  else log "STORE article: FAIL — „С хоро и песен във Водица“ not found in Новини: $(texts 8 | cut -c1-200)"; fi
  leave
  sec "S6. stefan-en — English editor of 27.12.2026"
  a cmd locale set-app-locales $PKG --locales en-US; a am force-stop $PKG; sleep 1
  eopen 2026-12-27; sleep 3; sshot stefan-en; back 1.5
  a cmd locale set-app-locales $PKG --locales bg-BG; a am force-stop $PKG; sleep 1
  sec "S7. xmas — the editor of 25.12.2026"
  eopen 2026-12-25; sleep 3; sshot xmas; back 1.5
  sec "S8. ivan — 07.01.2027: Ваня (the letter), the personal line „За баба Мария“"
  eopen 2027-01-07; sleep 2
  p=$(echip 'Ваня'); if [ -n "$p" ]; then a input tap $p; sleep 3; dump; log "LETTER Ваня: [$(python3 $W40 chipsel $OUT/ui.xml)]"; else log "LETTER Ваня: chip not found"; fi
  ime_use pc; bring_any 'Лично за' 3 >/dev/null; dump; p=$(python3 $W39 field $OUT/ui.xml)
  if [ -n "$p" ]; then set -- $p; a input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )); sleep 1.5; ime_type "За баба Мария" 80
    for i in $(seq 1 15); do sleep 1; dump; has 'text="За баба Мария"' && break; done
    log "LINE: field $(has 'text="За баба Мария"' && echo OK || echo FAIL); preview [$(grep -oE 'content-desc="Преглед на картичката[^"]*"' $OUT/ui.xml | head -1 | cut -c1-260)]"
    top38 >/dev/null 2>&1; sleep 1.5; sshot ivan
  else log "STORE ivan: FAIL — no personal-line field"; fi
  back 1.5; dump; has 'Честитка от Яворец' && back 1.5
  a settings put global auto_time 1; sleep 3; log "CLOCK back to network time: $(a date | tr -d '\r')"
  sec "S9. (extra) „Моята читателска година“ — first slide (the dev flavour's demo reader DEMO-0001)"
  ready >/dev/null; tab my >/dev/null; sleep 3; dump; log "MY before sign-in: [$(texts 40 | cut -c1-900)]"
  if DEVSTAMP_PKG=$PKG reader_in38; then
    if VER=new openyear44; then sleep 2.5; sshot extra/year-first; sleep 3; sshot extra/year-first-later
    else log "STORE year: FAIL — no „Моята читателска година“ ($SU_WHY)"; fi
  else log "STORE year: the demo reader did not sign in"; fi
  yend
  a am force-stop $PKG
  ls -la $OUT/store $OUT/store/extra 2>&1 | tee -a $SUM | head -40
  grep -E '^STORE|^STATUS BAR|^LINE|^LETTER|^EDITOR|^ANSWER|^YAVORA SAFETY|^SAFETY|^CLOCK' $SUM | cut -c1-700 > $OUT/store-summary.txt
  w30_end
}
part_w45s_all() {
  case "$W45S_PARTS" in *" $PART "*) ;; *) return 1;; esac
  CAND=$(cut -d' ' -f1 apk-ref.txt 2>/dev/null)
  part_s45
  return 0
}
