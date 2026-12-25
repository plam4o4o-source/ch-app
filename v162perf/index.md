# Smoothness of 1.2.62 7a824455 (wave42/integ) against 1.2.60 (2f9f0f0a) on a weak emulator

Smoothness of 1.2.62 (wave42/integ 49f433c1) against 1.2.60 (v1.2.60) on a deliberately weak emulator: 2 cores, API 28
with 1.5 GB and API 36 with 2 GB, software GPU (swangle). Both apps are devRelease (R8, the baseline profile merged into
main, `cmd package compile -m speed-profile` after the first start), x86_64, throwaway key, with w38-devstamp.py --member
(the demo reader of the dev flavour and the member card answered inside the app; no real sign-in, nothing sent).
1.2.62 = org.chyavorec.app.dev, 1.2.60 = org.chyavorec.app.devb, installed side by side; rounds alternate new/base,
3 rounds + one traced round. Animations on (scale 1).

Each measured window: `dumpsys gfxinfo reset` → the action (adb input; positions found before) → `dumpsys gfxinfo
framestats`: HWUI total-frame P50/P90/P95/P99 and janky % of all frames, GPU P50/P90, UI-thread P50/P90/P99 and share
over 16.7 ms of the last ≤120 frames (G42 lines; table w42-table.md per part). Traces: Perfetto (36) / atrace (28),
the slow frames as main-thread slice trees (w27.py).

Columns: "UI" = vsync → the RenderThread starts issuing draw commands (as JankStats; includes waiting for the previous
frame). "main work" = the app's own main-thread work per frame without waiting (input + animation + measure/layout +
draw recording); "layout" = measure/layout alone; "RenderThread" = sync → frame completed (on the emulator this is the
software GPU). Main work is the part that carries over to a phone; RenderThread time mostly does not.
Idle: 8 s right after the action; on the card screens in round 1 also 8 s after 17 s without input (CardTilt rests after 15 s).
Run 2 (4090c585, after the review of run 1): both builds are org.chyavorec.app.dev and each is measured ALONE (install
it, demo reader + demo member, 3 rounds + 1 profiled round, then the other). Before every window: the package in front
and the expected screen by text, positions found again; < 5 frames, a failed assertion or a wrong screen after the
action → INVALID (row kept with the reason), retried once; the table counts valid rows of rounds 1–3 only. The
profiled round (p) adds Perfetto (36) / atrace (28) and simpleperf (cpu-clock, by thread and function; R8 names mapped
back with the mapping). Idle: 8 s right after the action, on the card screens again after 17 s more (CardTilt rests
after 15 s); a redraw is profiled the same way. w42f: the functional pass on API 36 and 26 (update from 1.2.60 and
the news channel, tabs keep place, swipes vs taps, the bar in the catalogue list and news and with touch exploration,
„Удължи всички“ with the demo reader, „В календара“ through the helper's catcher, tooltips on long press).

## Runs and parts

debug/w30-check (runs in runs.txt, latest 51819438119 @ fb01f89). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w42a_28 | COMPLETE; part=w42a_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42a_36x | COMPLETE; part=w42a_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42b_28 | COMPLETE; part=w42b_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42b_36x | COMPLETE; part=w42b_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42c_28 | COMPLETE; part=w42c_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42c_36x | COMPLETE; part=w42c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42d_28 | COMPLETE; part=w42d_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42d_36x | COMPLETE; part=w42d_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42f_26 | COMPLETE; part=w42f_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w42f_36x | COMPLETE; part=w42f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42k_28 | COMPLETE; part=w42k_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42k_36x | COMPLETE; part=w42k_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42m_28 | COMPLETE; part=w42m_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42m_36x | COMPLETE; part=w42m_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42s_28 | COMPLETE; part=w42s_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42s_36x | COMPLETE; part=w42s_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42t_36x | COMPLETE; part=w42t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42w_28 | COMPLETE; part=w42w_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42w_36x | COMPLETE; part=w42w_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42x_26 | COMPLETE; part=w42x_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w42x_36x | COMPLETE; part=w42x_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
devRelease 1.2.60 2f9f0f0 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002000; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE)
devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE)
app-rel-base.apk 6194232 bytes
app-rel-new.apk 6250944 bytes
helper.apk 25115 bytes
```


### APK size, 1.2.61 against 1.2.58 (same build setup)


## w42a_28

```
part w42a_28; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
simpleperf: simpleperf I command.cpp:131] Simpleperf version 1.74f2a594236e
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
## w42a_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1934 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
HARNESS: the demo member is NOT signed in for new (wallet: none (no switch))
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [new r1] valid: frames 28, janky 100.0% | total P50/P90/P95/P99 150/350/350/450 ms | GPU P50/P90 -/- | UI thread (last 28) P50/P90/P99 194.6/219.7/464.2 ms, >16.7 93%, >32 93% | main-thread work P50/P90 1.3/9.4 (layout P90 0.1) | RenderThread P50/P90 137.2/179.5 ms | slow UI 14, slow draw 26
G42 my-scroll [new r1] valid: frames 119, janky 95.0% | total P50/P90/P95/P99 73/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 119) P50/P90/P99 187.3/218.5/252.9 ms, >16.7 90%, >32 90% | main-thread work P50/P90 0.6/3.3 (layout P90 0.0) | RenderThread P50/P90 44.9/191.0 ms | slow UI 39, slow draw 112
G42 my-scroll-1screen [new r1] valid: frames 57, janky 86.0% | total P50/P90/P95/P99 77/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 57) P50/P90/P99 137.0/182.0/214.3 ms, >16.7 72%, >32 72% | main-thread work P50/P90 1.2/2.4 (layout P90 0.0) | RenderThread P50/P90 46.5/148.9 ms | slow UI 19, slow draw 47
G42 my-refresh [new r1] valid: frames 19, janky 94.7% | total P50/P90/P95/P99 69/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 19) P50/P90/P99 199.2/215.9/222.7 ms, >16.7 89%, >32 89% | main-thread work P50/P90 1.0/3.5 (layout P90 0.0) | RenderThread P50/P90 41.2/193.6 ms | slow UI 8, slow draw 18
G42 my-open [new r2] valid: frames 26, janky 100.0% | total P50/P90/P95/P99 150/400/450/450 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 177.3/274.6/364.2 ms, >16.7 85%, >32 81% | main-thread work P50/P90 0.9/4.2 (layout P90 0.0) | RenderThread P50/P90 55.9/181.9 ms | slow UI 8, slow draw 25
G42 my-scroll [new r2] valid: frames 110, janky 94.5% | total P50/P90/P95/P99 77/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 110) P50/P90/P99 181.1/221.1/244.1 ms, >16.7 89%, >32 89% | main-thread work P50/P90 0.6/1.9 (layout P90 0.0) | RenderThread P50/P90 50.2/184.2 ms | slow UI 37, slow draw 101
G42 my-scroll-1screen [new r2] valid: frames 58, janky 86.2% | total P50/P90/P95/P99 57/250/300/350 ms | GPU P50/P90 -/- | UI thread (last 58) P50/P90/P99 135.4/179.3/206.2 ms, >16.7 72%, >32 72% | main-thread work P50/P90 1.1/2.5 (layout P90 0.0) | RenderThread P50/P90 40.0/159.1 ms | slow UI 15, slow draw 47
G42 my-refresh [new r2] valid: frames 23, janky 95.7% | total P50/P90/P95/P99 57/350/350/400 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 189.4/212.4/222.0 ms, >16.7 91%, >32 91% | main-thread work P50/P90 0.8/2.5 (layout P90 0.0) | RenderThread P50/P90 39.4/185.0 ms | slow UI 9, slow draw 21
G42 my-open [new r3] valid: frames 26, janky 100.0% | total P50/P90/P95/P99 150/400/400/500 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 187.3/249.4/289.6 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.8/13.2 (layout P90 0.1) | RenderThread P50/P90 110.0/179.5 ms | slow UI 19, slow draw 26
G42 my-scroll [new r3] valid: frames 124, janky 94.3% | total P50/P90/P95/P99 129/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 179.2/213.7/296.9 ms, >16.7 90%, >32 90% | main-thread work P50/P90 0.6/2.1 (layout P90 0.0) | RenderThread P50/P90 102.7/187.2 ms | slow UI 49, slow draw 117
G42 my-scroll-1screen [new r3] valid: frames 63, janky 88.9% | total P50/P90/P95/P99 97/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 63) P50/P90/P99 147.6/185.6/222.8 ms, >16.7 78%, >32 78% | main-thread work P50/P90 1.0/2.5 (layout P90 0.0) | RenderThread P50/P90 71.7/159.1 ms | slow UI 20, slow draw 56
G42 my-refresh [new r3] valid: frames 23, janky 95.7% | total P50/P90/P95/P99 69/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 202.4/217.3/225.2 ms, >16.7 91%, >32 91% | main-thread work P50/P90 0.9/4.3 (layout P90 0.1) | RenderThread P50/P90 46.0/188.1 ms | slow UI 6, slow draw 21
G42 my-open [new rp] valid: frames 26, janky 100.0% | total P50/P90/P95/P99 150/350/450/450 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 197.8/256.1/353.2 ms, >16.7 81%, >32 77% | main-thread work P50/P90 0.7/8.4 (layout P90 0.1) | RenderThread P50/P90 45.9/187.5 ms | slow UI 9, slow draw 26
FS my-open-new: frames=22 | UI thread as JankStats (vsync→sync done): >32ms 18, >80ms 18, max 353 | total: >32ms 22, >80ms 22, max 521
  FRAME ui=353 total=390 ms at +438 ms flags=0 [delay 143.5 input 0.0 anim 7.9 layout 0.0 draw 68.5 | rt 37.9]
  FRAME ui=295 total=521 ms at +842 ms flags=0 [delay 262.0 input 0.0 anim 7.1 layout 0.0 draw 1.2 | rt 227.0]
  FRAME ui=294 total=328 ms at +809 ms flags=0 [delay 21.2 input 0.0 anim 0.5 layout 0.1 draw 5.0 | rt 34.0]
  FRAME ui=256 total=289 ms at +1112 ms flags=0 [delay 27.7 input 0.0 anim 10.5 layout 0.0 draw 0.8 | rt 36.9]
  FRAME ui=242 total=513 ms at +590 ms flags=0 [delay 204.0 input 0.0 anim 2.6 layout 0.0 draw 2.4 | rt 273.3]
  FRAME ui=224 total=422 ms at +1837 ms flags=0 [delay 186.4 input 0.0 anim 0.2 layout 0.0 draw 0.4 | rt 197.3]
  FRAME ui=223 total=405 ms at +1179 ms flags=0 [delay 187.0 input 0.0 anim 0.7 layout 0.0 draw 0.5 | rt 183.2]
  FRAME ui=220 total=394 ms at +2073 ms flags=0 [delay 187.4 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 174.3]
   (atrace 6.7 s, pid 8386, 1036 main-thread slices, no thread states; offset assumed 0)
TR my-open-new (atrace): doFrame n=74; main-thread CPU per frame: >16ms 37, >32ms 35, >80ms 26, max 273.6 (wall max 274, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 1.1 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 273.6 ms (wall 273.6) at +3849 ms | Choreographer#doFrame
      cpu  273.0 / wall  273.0 ms  d1  traversal
        cpu  272.9 / wall  272.9 ms  d2  draw
      self CPU by slice (ms): draw 267.9, AndroidOwner:draw 4.7
  FRAME cpu 225.2 ms (wall 225.2) at +4159 ms | Choreographer#doFrame
      cpu   10.5 / wall   10.5 ms  d1  animation
      cpu  214.6 / wall  214.6 ms  d1  traversal
        cpu  214.6 / wall  214.6 ms  d2  draw
      self CPU by slice (ms): draw 213.8, Compose:onForgotten 4.6, Recomposer:animation 4.0, Compose:applyChanges 1.1, Compose:recompose 0.5
  FRAME cpu 210.7 ms (wall 210.7) at +3601 ms | Choreographer#doFrame
      cpu    7.9 / wall    7.9 ms  d1  animation
        cpu    7.7 / wall    7.7 ms  d2  Recomposer:recompose
      cpu  202.7 / wall  202.7 ms  d1  traversal
        cpu  202.7 / wall  202.7 ms  d2  draw
          cpu   68.5 / wall   68.5 ms  d3  Record View#draw()
            cpu   65.2 / wall   65.2 ms  d4  AndroidOwner:measureAndLayout
              cpu   18.0 / wall   18.0 ms  d5  Compose:recompose
              cpu    7.2 / wall    7.2 ms  d5  TextAnnotatedStringNode:measure
      self CPU by slice (ms): draw 134.2, Compose:recompose 26.9, AndroidOwner:measureAndLayout 23.9, TextAnnotatedStringNode:measure 7.8, Compose:onRemembered 6.1, AndroidOwner:draw 3.1, Compose:applyChanges 3.0, TextStringSimpleNode::measure 2.5
      other app threads meanwhile: Jit thread pool: Compiling 18.7; Jit thread pool: JIT compiling r04 i33.c(u04, java.util.List, long) 19.2
  FRAME cpu 204.0 ms (wall 204.0) at +35 ms | Choreographer#doFrame
      cpu  203.5 / wall  203.5 ms  d1  traversal
        cpu  203.4 / wall  203.4 ms  d2  draw
      self CPU by slice (ms): draw 201.8, Record View#draw() 0.9
  FRAME cpu 198.5 ms (wall 198.5) at +5080 ms | Choreographer#doFrame
      cpu  198.4 / wall  198.4 ms  d1  traversal
        cpu  198.1 / wall  198.1 ms  d2  draw
      self CPU by slice (ms): draw 197.6
SP my-open-new: CPU samples by thread — main 7%, RenderThread 93%, other threads 1%
  main: _raw_spin_unlock_irq 0.4%; art_quick_imt_conflict_trampoline 0.3%; preempt_schedule_irq 0.3%; @plt 0.1%; _ZNSt3__110__function6__funcIZNK16SkRasterPipeline7compileEvE3$_3NS_9allocatorIS3_EEFvmmmmEEclEOmS8_S8_S8_$cad 0.1%; __check_heap_object 0.1%; _raw_spin_unlock_irqrestore 0.1%; a50.R 0.1%; android.animation.ObjectAnimator.initAnimation 0.1%; android.graphics.Canvas.save 0.1%
  RenderThread: transfer_max_buffers 69.7%; preempt_schedule_irq 6.5%; get_user_pages_fast 5.3%; _raw_spin_unlock_irqrestore 2.0%; put_page 2.0%; __bpf_prog_run 0.4%; __softirqentry_text_start 0.4%; android::uirenderer::skiapipeline::SkiaDisplayList::prepareListAndChildren(android::uirenderer::TreeObserver&, 0.4%; @plt 0.3%; _raw_spin_unlock_irq 0.3%
G42 my-scroll [new rp] valid: frames 119, janky 95.8% | total P50/P90/P95/P99 133/350/350/400 ms | GPU P50/P90 -/- | UI thread (last 119) P50/P90/P99 191.3/227.5/297.8 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.6/3.6 (layout P90 0.0) | RenderThread P50/P90 56.0/190.4 ms | slow UI 45, slow draw 112
FS my-scroll-new: frames=119 BUFFER-FULL(120) | UI thread as JankStats (vsync→sync done): >32ms 109, >80ms 109, max 300 | total: >32ms 114, >80ms 114, max 440
  FRAME ui=300 total=337 ms at +5120 ms flags=0 [delay 163.2 input 0.0 anim 0.0 layout 0.1 draw 0.2 | rt 37.4]
  FRAME ui=298 total=331 ms at +13081 ms flags=0 [delay 186.8 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 33.4]
  FRAME ui=253 total=285 ms at +3781 ms flags=0 [delay 152.6 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 32.6]
  FRAME ui=240 total=274 ms at +3076 ms flags=0 [delay 35.7 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 34.2]
  FRAME ui=240 total=440 ms at +11235 ms flags=0 [delay 204.9 input 0.0 anim 1.6 layout 0.0 draw 0.5 | rt 200.1]
  FRAME ui=239 total=406 ms at +3112 ms flags=0 [delay 238.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 167.2]
  FRAME ui=239 total=407 ms at +9643 ms flags=0 [delay 177.7 input 0.0 anim 0.1 layout 0.0 draw 0.3 | rt 173.7]
  FRAME ui=235 total=426 ms at +6314 ms flags=0 [delay 217.8 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 190.4]
   (atrace 18.0 s, pid 8386, 1212 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-new (atrace): doFrame n=132; main-thread CPU per frame: >16ms 95, >32ms 79, >80ms 58, max 222.2 (wall max 222, mostly waiting for the RenderThread: DrawFrame max 223); outside frames: max 0.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 222.2 ms (wall 222.2) at +13697 ms | Choreographer#doFrame
      cpu  221.7 / wall  221.7 ms  d1  traversal
        cpu  221.7 / wall  221.7 ms  d2  draw
      self CPU by slice (ms): draw 221.4
  FRAME cpu 220.3 ms (wall 220.3) at +14403 ms | Choreographer#doFrame
      cpu  216.5 / wall  216.5 ms  d1  traversal
        cpu  216.4 / wall  216.4 ms  d2  draw
      self CPU by slice (ms): draw 216.0, animation 2.9, Compose:recompose 0.5
  FRAME cpu 218.2 ms (wall 218.2) at +5591 ms | Choreographer#doFrame
      cpu  218.1 / wall  218.1 ms  d1  traversal
        cpu  218.1 / wall  218.1 ms  d2  draw
      self CPU by slice (ms): draw 217.9
  FRAME cpu 217.8 ms (wall 217.8) at +9029 ms | Choreographer#doFrame
      cpu  214.3 / wall  214.3 ms  d1  traversal
        cpu  214.3 / wall  214.3 ms  d2  draw
      self CPU by slice (ms): draw 214.1, animation 3.4
  FRAME cpu 209.1 ms (wall 209.1) at +13253 ms | Choreographer#doFrame
      cpu  208.8 / wall  208.8 ms  d1  traversal
        cpu  205.5 / wall  205.5 ms  d2  draw
      self CPU by slice (ms): draw 205.2, traversal 3.3
SP my-scroll-new: CPU samples by thread — main 4%, RenderThread 88%, other threads 7%
  main: exit_to_usermode_loop 0.3%; _raw_spin_unlock_irqrestore 0.1%; @plt 0.1%; __bpf_prog_run 0.1%; __softirqentry_text_start 0.1%; ..B1.2 0.1%; MterpInvokeStatic 0.1%; SkPathRef::Iter::next(SkPoint*) 0.1%; System_nanoTime 0.1%; __virt_addr_valid 0.1%
  RenderThread: transfer_max_buffers 64.9%; get_user_pages_fast 5.1%; preempt_schedule_irq 5.0%; put_page 2.8%; _raw_spin_unlock_irqrestore 1.9%; _raw_spin_unlock_irq 0.8%; __softirqentry_text_start 0.7%; exit_to_usermode_loop 0.6%; __bpf_prog_run 0.3%; @plt 0.2%
G42 my-scroll-1screen [new rp] valid: frames 56, janky 85.7% | total P50/P90/P95/P99 73/250/250/300 ms | GPU P50/P90 -/- | UI thread (last 56) P50/P90/P99 141.6/181.9/187.4 ms, >16.7 71%, >32 71% | main-thread work P50/P90 1.2/3.7 (layout P90 0.0) | RenderThread P50/P90 38.9/157.0 ms | slow UI 16, slow draw 47
FS my-scroll-1screen-new: frames=56 | UI thread as JankStats (vsync→sync done): >32ms 40, >80ms 40, max 192 | total: >32ms 48, >80ms 48, max 332
  FRAME ui=192 total=230 ms at +5592 ms flags=0 [delay 34.7 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 38.9]
  FRAME ui=187 total=217 ms at +3464 ms flags=0 [delay 48.6 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 30.8]
  FRAME ui=186 total=321 ms at +6538 ms flags=0 [delay 152.6 input 2.9 anim 0.6 layout 0.0 draw 0.7 | rt 137.3]
  FRAME ui=186 total=220 ms at +1420 ms flags=0 [delay 15.6 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 37.2]
  FRAME ui=185 total=332 ms at +220 ms flags=0 [delay 152.5 input 0.4 anim 0.4 layout 0.1 draw 0.3 | rt 147.3]
  FRAME ui=182 total=325 ms at +2298 ms flags=0 [delay 158.7 input 0.3 anim 0.6 layout 0.0 draw 0.6 | rt 143.7]
  FRAME ui=181 total=321 ms at +3329 ms flags=0 [delay 124.3 input 0.3 anim 0.4 layout 0.0 draw 0.3 | rt 140.2]
  FRAME ui=170 total=326 ms at +5457 ms flags=0 [delay 130.1 input 0.4 anim 0.6 layout 0.0 draw 0.6 | rt 157.3]
   (atrace 12.0 s, pid 8386, 720 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-1screen-new (atrace): doFrame n=72; main-thread CPU per frame: >16ms 40, >32ms 36, >80ms 24, max 177.1 (wall max 177, mostly waiting for the RenderThread: DrawFrame max 172); outside frames: max 0.4 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 177.1 ms (wall 177.1) at +9716 ms | Choreographer#doFrame
      cpu  176.9 / wall  176.9 ms  d1  traversal
        cpu  176.6 / wall  176.6 ms  d2  draw
      self CPU by slice (ms): draw 176.6
  FRAME cpu 173.1 ms (wall 173.1) at +6534 ms | Choreographer#doFrame
      cpu  173.0 / wall  173.0 ms  d1  traversal
        cpu  173.0 / wall  173.0 ms  d2  draw
      self CPU by slice (ms): draw 173.0
  FRAME cpu 169.7 ms (wall 169.7) at +3394 ms | Choreographer#doFrame
      cpu  169.6 / wall  169.6 ms  d1  traversal
        cpu  169.6 / wall  169.6 ms  d2  draw
      self CPU by slice (ms): draw 169.6
  FRAME cpu 168.8 ms (wall 168.8) at +4247 ms | Choreographer#doFrame
      cpu  168.0 / wall  168.0 ms  d1  traversal
        cpu  168.0 / wall  168.0 ms  d2  draw
      self CPU by slice (ms): draw 167.7
  FRAME cpu 166.0 ms (wall 166.0) at +8484 ms | Choreographer#doFrame
      cpu  165.0 / wall  165.0 ms  d1  traversal
        cpu  165.0 / wall  165.0 ms  d2  draw
      self CPU by slice (ms): draw 164.8
SP my-scroll-1screen-new: CPU samples by thread — main 6%, RenderThread 94%, other threads 1%
  main: _raw_spin_unlock_irq 0.3%; art_quick_imt_conflict_trampoline 0.3%; km4.o1 0.3%; __fget_light 0.1%; al6.h 0.1%; android.os.MessageQueue.postSyncBarrier 0.1%; android.view.Choreographer.doCallbacks 0.1%; android.view.MotionEvent.obtain 0.1%; android.view.View.removeCallbacks 0.1%; ar5.j 0.1%
  RenderThread: transfer_max_buffers 64.6%; preempt_schedule_irq 7.5%; get_user_pages_fast 4.4%; _raw_spin_unlock_irqrestore 2.6%; put_page 2.1%; __softirqentry_text_start 1.9%; _raw_spin_unlock_irq 1.4%; __bpf_prog_run 0.7%; exit_to_usermode_loop 0.6%; __errno 0.4%
G42 my-refresh [new rp] valid: frames 19, janky 94.7% | total P50/P90/P95/P99 113/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 19) P50/P90/P99 191.1/216.5/234.6 ms, >16.7 89%, >32 89% | main-thread work P50/P90 1.0/4.3 (layout P90 0.1) | RenderThread P50/P90 112.4/184.5 ms | slow UI 10, slow draw 18
FS my-refresh-new: frames=19 | UI thread as JankStats (vsync→sync done): >32ms 17, >80ms 17, max 235 | total: >32ms 18, >80ms 18, max 427
  FRAME ui=235 total=427 ms at +1307 ms flags=0 [delay 219.2 input 0.0 anim 2.4 layout 0.0 draw 0.5 | rt 192.6]
  FRAME ui=217 total=249 ms at +396 ms flags=0 [delay 32.8 input 7.2 anim 0.5 layout 0.0 draw 0.3 | rt 31.8]
  FRAME ui=216 total=254 ms at +1287 ms flags=0 [delay 0.7 input 0.0 anim 0.2 layout 0.3 draw 0.2 | rt 37.7]
  FRAME ui=209 total=384 ms at +435 ms flags=0 [delay 178.7 input 0.3 anim 0.3 layout 0.0 draw 0.2 | rt 174.6]
  FRAME ui=208 total=383 ms at +653 ms flags=0 [delay 178.9 input 0.4 anim 0.5 layout 0.0 draw 0.2 | rt 175.4]
  FRAME ui=205 total=237 ms at +831 ms flags=0 [delay 32.1 input 0.0 anim 1.4 layout 0.0 draw 0.4 | rt 32.4]
  FRAME ui=204 total=389 ms at +1564 ms flags=0 [delay 199.0 input 0.0 anim 0.5 layout 0.0 draw 0.0 | rt 184.5]
  FRAME ui=203 total=377 ms at +871 ms flags=0 [delay 197.6 input 0.0 anim 0.9 layout 0.0 draw 3.4 | rt 174.5]
   (atrace 6.1 s, pid 8386, 200 main-thread slices, no thread states; offset assumed 0)
TR my-refresh-new (atrace): doFrame n=21; main-thread CPU per frame: >16ms 13, >32ms 11, >80ms 9, max 217.6 (wall max 218, mostly waiting for the RenderThread: DrawFrame max 218); outside frames: max 0.4 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 217.6 ms (wall 217.6) at +3694 ms | Choreographer#doFrame
      cpu  217.5 / wall  217.5 ms  d1  traversal
        cpu  217.5 / wall  217.5 ms  d2  draw
      self CPU by slice (ms): draw 217.2
  FRAME cpu 217.6 ms (wall 217.6) at +3437 ms | Choreographer#doFrame
      cpu  217.4 / wall  217.4 ms  d1  traversal
        cpu  217.2 / wall  217.2 ms  d2  draw
      self CPU by slice (ms): draw 217.1
      other app threads meanwhile: Jit thread pool: Compiling 8.8; Jit thread pool: JIT compiling void wt5.D(int, int, int) 9.0; arch_disk_io_2: Lock contention on a thread wait mutex (owner tid: 8431) 4.8
  FRAME cpu 203.9 ms (wall 203.9) at +3013 ms | Choreographer#doFrame
      cpu  202.4 / wall  202.4 ms  d1  traversal
        cpu  186.5 / wall  186.5 ms  d2  draw
      self CPU by slice (ms): draw 186.1, traversal 16.0, animation 0.6, Compose:recompose 0.6
  FRAME cpu 191.3 ms (wall 191.3) at +3240 ms | Choreographer#doFrame
      cpu  189.3 / wall  189.3 ms  d1  traversal
        cpu  176.6 / wall  176.6 ms  d2  draw
      self CPU by slice (ms): draw 176.4, traversal 12.7, Choreographer#doFrame 1.9
  FRAME cpu 187.2 ms (wall 187.2) at +2794 ms | Choreographer#doFrame
      cpu  186.7 / wall  186.7 ms  d1  traversal
        cpu  186.7 / wall  186.7 ms  d2  draw
      self CPU by slice (ms): draw 186.5
SP my-refresh-new: CPU samples by thread — main 4%, RenderThread 87%, other threads 9%
  main: exit_to_usermode_loop 0.6%; QuickImtConflictTrampoline 0.3%; SkPathRef::Iter::next(SkPoint*) 0.3%; android.view.ViewTreeObserver$CopyOnWriteArray.start 0.3%; art::InvokeWithVarArgs(art::ScopedObjectAccessAlreadyRunnable const&, _jobject*, _jmethodID*, __va_list_tag*) 0.3%; com.android.internal.policy.DecorView.onContentDrawn 0.3%; eb2.t 0.3%; fa.p 0.3%; java.lang.ThreadLocal.get 0.3%; km4.h1 0.3%
  RenderThread: transfer_max_buffers 66.4%; preempt_schedule_irq 5.3%; get_user_pages_fast 3.6%; put_page 3.4%; _raw_spin_unlock_irqrestore 1.7%; seccomp_phase1 0.6%; (anonymous namespace)::tessellate((anonymous namespace)::VertexList const&, SkArenaAlloc&) 0.3%; GrDrawingManager::getPathRenderer(GrPathRenderer::CanDrawPathArgs const&, bool, GrPathRendererChain::DrawType, 0.3%; GrFragmentProcessor::instantiate(GrResourceProvider*) const 0.3%; GrRenderTargetOpList::onPrepare(GrOpFlushState*) 0.3%
## w42a_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2104 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42a_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42a_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42a_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [base r1] valid: frames 26, janky 96.2% | total P50/P90/P95/P99 150/400/400/400 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 212.4/276.0/335.3 ms, >16.7 84%, >32 84% | main-thread work P50/P90 0.8/11.1 (layout P90 0.1) | RenderThread P50/P90 45.2/208.1 ms | slow UI 8, slow draw 25
G42 my-scroll [base r1] valid: frames 99, janky 89.9% | total P50/P90/P95/P99 89/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 99) P50/P90/P99 160.1/200.5/255.2 ms, >16.7 80%, >32 80% | main-thread work P50/P90 1.1/4.3 (layout P90 0.0) | RenderThread P50/P90 47.6/170.8 ms | slow UI 36, slow draw 88
G42 my-scroll-1screen [base r1] valid: frames 55, janky 85.5% | total P50/P90/P95/P99 93/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 55) P50/P90/P99 137.8/191.1/208.8 ms, >16.7 69%, >32 69% | main-thread work P50/P90 1.1/3.1 (layout P90 0.0) | RenderThread P50/P90 40.3/175.8 ms | slow UI 17, slow draw 45
G42 my-refresh [base r1] valid: frames 17, janky 94.1% | total P50/P90/P95/P99 57/400/450/450 ms | GPU P50/P90 -/- | UI thread (last 17) P50/P90/P99 202.4/223.4/240.4 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.8/3.1 (layout P90 0.0) | RenderThread P50/P90 37.4/200.6 ms | slow UI 4, slow draw 16
G42 my-open [base r2] valid: frames 28, janky 100.0% | total P50/P90/P95/P99 150/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 27) P50/P90/P99 204.7/234.3/294.8 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.8/11.9 (layout P90 0.0) | RenderThread P50/P90 95.5/196.2 ms | slow UI 12, slow draw 28
G42 my-scroll [base r2] valid: frames 85, janky 85.9% | total P50/P90/P95/P99 57/300/350/350 ms | GPU P50/P90 -/- | UI thread (last 85) P50/P90/P99 149.6/197.8/210.7 ms, >16.7 72%, >32 72% | main-thread work P50/P90 0.9/1.6 (layout P90 0.0) | RenderThread P50/P90 39.7/169.6 ms | slow UI 25, slow draw 70
G42 my-scroll-1screen [base r2] valid: frames 55, janky 85.5% | total P50/P90/P95/P99 53/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 55) P50/P90/P99 146.3/189.2/197.5 ms, >16.7 67%, >32 67% | main-thread work P50/P90 1.0/1.6 (layout P90 0.0) | RenderThread P50/P90 36.6/169.2 ms | slow UI 14, slow draw 44
G42 my-refresh [base r2] valid: frames 22, janky 95.5% | total P50/P90/P95/P99 150/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 22) P50/P90/P99 218.2/247.9/287.3 ms, >16.7 91%, >32 91% | main-thread work P50/P90 0.9/1.3 (layout P90 0.0) | RenderThread P50/P90 44.8/200.2 ms | slow UI 11, slow draw 21
G42 my-open [base r3] valid: frames 27, janky 100.0% | total P50/P90/P95/P99 129/400/400/400 ms | GPU P50/P90 -/- | UI thread (last 27) P50/P90/P99 199.1/256.9/301.1 ms, >16.7 89%, >32 89% | main-thread work P50/P90 1.0/9.0 (layout P90 0.1) | RenderThread P50/P90 117.9/205.2 ms | slow UI 14, slow draw 25
G42 my-scroll [base r3] valid: frames 84, janky 85.7% | total P50/P90/P95/P99 57/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 84) P50/P90/P99 152.1/191.5/214.6 ms, >16.7 71%, >32 71% | main-thread work P50/P90 1.1/2.3 (layout P90 0.0) | RenderThread P50/P90 39.7/168.5 ms | slow UI 18, slow draw 72
G42 my-scroll-1screen [base r3] valid: frames 55, janky 85.5% | total P50/P90/P95/P99 53/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 55) P50/P90/P99 148.7/199.4/209.0 ms, >16.7 71%, >32 71% | main-thread work P50/P90 1.0/2.3 (layout P90 0.0) | RenderThread P50/P90 39.4/171.9 ms | slow UI 22, slow draw 46
G42 my-refresh [base r3] valid: frames 21, janky 95.2% | total P50/P90/P95/P99 85/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 21) P50/P90/P99 207.2/234.9/239.2 ms, >16.7 90%, >32 90% | main-thread work P50/P90 0.9/4.1 (layout P90 0.0) | RenderThread P50/P90 47.2/203.0 ms | slow UI 6, slow draw 20
G42 my-open [base rp] valid: frames 25, janky 100.0% | total P50/P90/P95/P99 150/400/400/400 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 196.7/223.0/295.4 ms, >16.7 80%, >32 76% | main-thread work P50/P90 0.9/5.5 (layout P90 0.1) | RenderThread P50/P90 123.9/199.9 ms | slow UI 10, slow draw 24
FS my-open-base: frames=21 | UI thread as JankStats (vsync→sync done): >32ms 17, >80ms 17, max 295 | total: >32ms 21, >80ms 21, max 445
  FRAME ui=295 total=332 ms at +1404 ms flags=0 [delay 95.8 input 0.0 anim 0.3 layout 0.0 draw 1.0 | rt 37.1]
  FRAME ui=231 total=419 ms at +1506 ms flags=0 [delay 194.3 input 0.0 anim 0.3 layout 0.0 draw 0.7 | rt 188.5]
  FRAME ui=223 total=249 ms at +660 ms flags=0 [delay 220.8 input 0.0 anim 0.4 layout 0.0 draw 1.0 | rt 26.5]
  FRAME ui=223 total=252 ms at +1709 ms flags=0 [delay 28.8 input 0.0 anim 0.1 layout 0.0 draw 0.5 | rt 35.5]
  FRAME ui=221 total=445 ms at +423 ms flags=0 [delay 215.1 input 0.0 anim 2.9 layout 0.0 draw 2.5 | rt 224.2]
  FRAME ui=220 total=229 ms at +914 ms flags=0 [delay 0.8 input 0.0 anim 0.6 layout 0.0 draw 0.6 | rt 25.7]
  FRAME ui=219 total=419 ms at +1742 ms flags=0 [delay 217.1 input 0.0 anim 0.7 layout 0.2 draw 0.6 | rt 199.7]
  FRAME ui=218 total=418 ms at +1979 ms flags=0 [delay 183.6 input 0.0 anim 0.2 layout 0.0 draw 0.4 | rt 200.3]
   (atrace 6.3 s, pid 14444, 1183 main-thread slices, no thread states; offset assumed 0)
TR my-open-base (atrace): doFrame n=72; main-thread CPU per frame: >16ms 33, >32ms 29, >80ms 25, max 235.3 (wall max 235, mostly waiting for the RenderThread: DrawFrame max 235); outside frames: max 1.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 235.3 ms (wall 235.3) at +3522 ms | Choreographer#doFrame
      cpu  234.6 / wall  234.6 ms  d1  traversal
        cpu  234.6 / wall  234.6 ms  d2  draw
      self CPU by slice (ms): draw 233.4, AndroidOwner:draw 0.9
  FRAME cpu 221.8 ms (wall 221.8) at +4615 ms | Choreographer#doFrame
      cpu  221.7 / wall  221.7 ms  d1  traversal
        cpu  195.3 / wall  195.3 ms  d2  draw
      self CPU by slice (ms): draw 194.8, traversal 26.4
  FRAME cpu 220.3 ms (wall 220.3) at +3792 ms | Choreographer#doFrame
      cpu  219.6 / wall  219.6 ms  d1  traversal
        cpu  219.3 / wall  219.3 ms  d2  draw
      self CPU by slice (ms): draw 218.7
  FRAME cpu 217.6 ms (wall 217.6) at +5076 ms | Choreographer#doFrame
      cpu  204.8 / wall  204.8 ms  d1  traversal
        cpu  204.5 / wall  204.5 ms  d2  draw
      self CPU by slice (ms): draw 204.1, Choreographer#doFrame 12.4
  FRAME cpu 207.2 ms (wall 207.2) at +3297 ms | Choreographer#doFrame
      cpu  188.4 / wall  188.4 ms  d1  traversal
        cpu  185.1 / wall  185.1 ms  d2  draw
          cpu   65.9 / wall   65.9 ms  d3  Record View#draw()
            cpu   56.4 / wall   56.4 ms  d4  AndroidOwner:measureAndLayout
              cpu   11.4 / wall   11.4 ms  d5  Compose:recompose
              cpu    8.5 / wall    8.5 ms  d5  TextStringSimpleNode::measure
                cpu    8.4 / wall    8.4 ms  d6  TextLayout:initLayout
            cpu    9.3 / wall    9.3 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 119.2, Compose:recompose 18.8, AndroidOwner:measureAndLayout 17.2, Choreographer#doFrame 15.6, TextLayout:initLayout 11.3, AndroidOwner:draw 9.3, Compose:applyChanges 5.7, TextStringSimpleNode::measure 4.2
      other app threads meanwhile: HeapTaskDaemon: Background concurrent copying GC 196.8; Jit thread pool: Compiling 64.8; Jit thread pool: JIT compiling void yd5.b(sd5, boolean, float, m74, tj2, int) 64.9
SP my-open-base: CPU samples by thread — main 8%, RenderThread 89%, other threads 3%
  main: _raw_spin_unlock_irq 0.6%; art::ReadBarrier::Mark(art::mirror::Object*) 0.4%; csd_lock_wait 0.4%; android.content.ContextWrapper.getBasePackageName [DEDUPED] 0.3%; QuickImtConflictTrampoline 0.1%; __sb_end_write 0.1%; ab4.j 0.1%; android.content.res.Resources.getDisplayAdjustments 0.1%; android.content.res.XmlBlock.nativeGetAttributeData [DEDUPED] 0.1%; android.graphics.Paint.setClassVariablesFrom 0.1%
  RenderThread: transfer_max_buffers 62.8%; preempt_schedule_irq 7.2%; get_user_pages_fast 4.8%; _raw_spin_unlock_irqrestore 2.8%; put_page 2.4%; _raw_spin_unlock_irq 0.7%; security_file_permission 0.7%; __errno 0.4%; SkLiteDL::draw(SkCanvas*) const 0.3%; entry_SYSCALL_64_fastpath 0.3%
G42 my-scroll [base rp] valid: frames 111, janky 91.0% | total P50/P90/P95/P99 150/350/350/400 ms | GPU P50/P90 -/- | UI thread (last 111) P50/P90/P99 171.3/218.9/310.3 ms, >16.7 81%, >32 81% | main-thread work P50/P90 1.4/5.3 (layout P90 0.0) | RenderThread P50/P90 54.3/188.1 ms | slow UI 42, slow draw 96
FS my-scroll-base: frames=111 | UI thread as JankStats (vsync→sync done): >32ms 90, >80ms 90, max 326 | total: >32ms 101, >80ms 101, max 467
  FRAME ui=326 total=349 ms at +12811 ms flags=0 [delay 105.4 input 0.0 anim 0.9 layout 0.0 draw 0.3 | rt 35.0]
  FRAME ui=310 total=344 ms at +13405 ms flags=0 [delay 116.7 input 0.0 anim 3.7 layout 0.0 draw 0.3 | rt 35.3]
  FRAME ui=265 total=299 ms at +13966 ms flags=0 [delay 38.8 input 0.0 anim 0.1 layout 0.0 draw 3.4 | rt 35.5]
  FRAME ui=256 total=442 ms at +14017 ms flags=0 [delay 228.1 input 0.0 anim 0.3 layout 0.0 draw 0.3 | rt 186.4]
  FRAME ui=252 total=282 ms at +3636 ms flags=0 [delay 152.7 input 17.7 anim 0.4 layout 0.0 draw 1.4 | rt 33.2]
  FRAME ui=242 total=467 ms at +13762 ms flags=0 [delay 190.0 input 0.0 anim 0.2 layout 0.0 draw 0.3 | rt 225.3]
  FRAME ui=241 total=247 ms at +4282 ms flags=0 [delay 33.6 input 0.0 anim 0.6 layout 0.0 draw 0.9 | rt 7.0]
  FRAME ui=230 total=427 ms at +12930 ms flags=0 [delay 210.1 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 197.5]
   (atrace 17.4 s, pid 17532, 1544 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-base (atrace): doFrame n=130; main-thread CPU per frame: >16ms 84, >32ms 70, >80ms 52, max 236.7 (wall max 237, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 3.6 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 236.7 ms (wall 236.7) at +16281 ms | Choreographer#doFrame
      cpu  236.5 / wall  236.5 ms  d1  traversal
        cpu  236.5 / wall  236.5 ms  d2  draw
      self CPU by slice (ms): draw 233.1, AndroidOwner:draw 3.4
      other app threads meanwhile: DefaultDispatch: monitor contention with owner arch_disk_io_3 (17593) at void 49.1; arch_disk_io_1: Lock contention on a thread wait mutex (owner tid: 17555) 26.1
  FRAME cpu 223.3 ms (wall 223.3) at +15193 ms | Choreographer#doFrame
      cpu  222.3 / wall  222.3 ms  d1  traversal
        cpu  222.3 / wall  222.3 ms  d2  draw
      self CPU by slice (ms): draw 221.9, Compose:recompose 0.6
  FRAME cpu 212.7 ms (wall 212.7) at +15437 ms | Choreographer#doFrame
      cpu  212.6 / wall  212.6 ms  d1  traversal
        cpu  212.5 / wall  212.5 ms  d2  draw
      self CPU by slice (ms): draw 212.3
  FRAME cpu 208.5 ms (wall 208.5) at +6592 ms | Choreographer#doFrame
      cpu  207.7 / wall  207.7 ms  d1  traversal
        cpu  207.6 / wall  207.6 ms  d2  draw
      self CPU by slice (ms): draw 206.8, AndroidOwner:draw 0.9
  FRAME cpu 205.7 ms (wall 205.7) at +17006 ms | Choreographer#doFrame
      cpu  205.7 / wall  205.7 ms  d1  traversal
        cpu  205.6 / wall  205.6 ms  d2  draw
      self CPU by slice (ms): draw 205.2
SP my-scroll-base: CPU samples by thread — main 5%, RenderThread 90%, other threads 4%
  main: preempt_schedule_irq 0.3%; _raw_spin_unlock_irq 0.2%; exit_to_usermode_loop 0.2%; SkGraphics::GetFontCachePointSizeLimit() 0.2%; art_quick_lock_object 0.2%; _raw_spin_unlock_irqrestore 0.1%; android.view.ViewRootImpl.doTraversal 0.1%; artInstanceOfFromCode 0.1%; gk6.d 0.1%; m60.b 0.1%
  RenderThread: transfer_max_buffers 60.8%; get_user_pages_fast 5.7%; preempt_schedule_irq 4.6%; _raw_spin_unlock_irqrestore 2.8%; put_page 2.3%; __softirqentry_text_start 1.8%; _raw_spin_unlock_irq 0.9%; exit_to_usermode_loop 0.4%; @plt 0.4%; GrTessellator::PathToTriangles(SkPath const&, float, SkRect const&, GrTessellator::VertexAllocator*, bool, uns 0.2%
G42 my-scroll-1screen [base rp] valid: frames 55, janky 85.5% | total P50/P90/P95/P99 61/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 55) P50/P90/P99 147.0/194.8/203.8 ms, >16.7 71%, >32 71% | main-thread work P50/P90 1.0/3.0 (layout P90 0.0) | RenderThread P50/P90 41.5/172.3 ms | slow UI 16, slow draw 44
FS my-scroll-1screen-base: frames=55 | UI thread as JankStats (vsync→sync done): >32ms 39, >80ms 39, max 210 | total: >32ms 47, >80ms 47, max 368
  FRAME ui=210 total=229 ms at +6787 ms flags=0 [delay 40.6 input 0.0 anim 0.3 layout 0.0 draw 0.4 | rt 19.8]
  FRAME ui=204 total=250 ms at +1466 ms flags=0 [delay 23.6 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 45.9]
  FRAME ui=198 total=229 ms at +4497 ms flags=0 [delay 31.9 input 0.3 anim 0.5 layout 0.0 draw 0.2 | rt 36.8]
  FRAME ui=198 total=208 ms at +7881 ms flags=0 [delay 2.4 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 32.7]
  FRAME ui=196 total=351 ms at +4530 ms flags=0 [delay 165.7 input 0.3 anim 0.5 layout 0.0 draw 0.3 | rt 155.2]
  FRAME ui=195 total=230 ms at +3570 ms flags=0 [delay 25.2 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 35.0]
  FRAME ui=194 total=207 ms at +33 ms flags=0 [delay 0.8 input 0.2 anim 0.2 layout 0.0 draw 0.2 | rt 37.0]
  FRAME ui=193 total=361 ms at +6635 ms flags=0 [delay 149.5 input 0.6 anim 1.2 layout 0.0 draw 1.0 | rt 173.7]
   (atrace 12.3 s, pid 17532, 710 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-1screen-base (atrace): doFrame n=71; main-thread CPU per frame: >16ms 36, >32ms 29, >80ms 23, max 198.2 (wall max 198, mostly waiting for the RenderThread: DrawFrame max 184); outside frames: max 0.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 198.2 ms (wall 198.2) at +3763 ms | Choreographer#doFrame
      cpu  198.1 / wall  198.1 ms  d1  traversal
        cpu  198.0 / wall  198.0 ms  d2  draw
      self CPU by slice (ms): draw 198.0
  FRAME cpu 194.7 ms (wall 194.7) at +10157 ms | Choreographer#doFrame
      cpu  194.6 / wall  194.6 ms  d1  traversal
        cpu  194.6 / wall  194.6 ms  d2  draw
      self CPU by slice (ms): draw 194.6
  FRAME cpu 194.5 ms (wall 194.5) at +5869 ms | Choreographer#doFrame
      cpu  194.3 / wall  194.3 ms  d1  traversal
        cpu  194.3 / wall  194.3 ms  d2  draw
      self CPU by slice (ms): draw 194.3
  FRAME cpu 185.5 ms (wall 185.5) at +2307 ms | Choreographer#doFrame
      cpu  185.1 / wall  185.1 ms  d1  traversal
        cpu  185.1 / wall  185.1 ms  d2  draw
      self CPU by slice (ms): draw 184.8
  FRAME cpu 184.0 ms (wall 184.0) at +4633 ms | Choreographer#doFrame
      cpu  183.0 / wall  183.0 ms  d1  traversal
        cpu  166.1 / wall  166.1 ms  d2  draw
      self CPU by slice (ms): draw 165.8, traversal 16.9
SP my-scroll-1screen-base: CPU samples by thread — main 5%, RenderThread 94%, other threads 0%
  main: exit_to_usermode_loop 0.4%; QuickImtConflictTrampoline 0.1%; __softirqentry_text_start 0.1%; _raw_spin_unlock_irqrestore 0.1%; android.os.Handler.dispatchMessage 0.1%; android.view.Choreographer.doCallbacks 0.1%; android.view.Choreographer.doFrame 0.1%; android.view.Choreographer.scheduleFrameLocked 0.1%; android.view.RenderNode.getTranslationZ 0.1%; android.view.ViewRootImpl.finishInputEvent 0.1%
  RenderThread: transfer_max_buffers 65.2%; preempt_schedule_irq 6.2%; get_user_pages_fast 3.9%; put_page 3.4%; __softirqentry_text_start 2.7%; _raw_spin_unlock_irqrestore 2.5%; __bpf_prog_run 0.5%; exit_to_usermode_loop 0.5%; memcpy 0.4%; @plt 0.3%
G42 my-refresh [base rp] valid: frames 21, janky 95.2% | total P50/P90/P95/P99 73/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 21) P50/P90/P99 205.8/226.3/242.0 ms, >16.7 90%, >32 90% | main-thread work P50/P90 0.8/4.2 (layout P90 0.0) | RenderThread P50/P90 45.0/196.4 ms | slow UI 10, slow draw 20
FS my-refresh-base: frames=21 | UI thread as JankStats (vsync→sync done): >32ms 19, >80ms 19, max 242 | total: >32ms 20, >80ms 20, max 438
  FRAME ui=242 total=275 ms at +1353 ms flags=0 [delay 14.9 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 33.6]
  FRAME ui=241 total=438 ms at +1387 ms flags=0 [delay 210.3 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 196.4]
  FRAME ui=226 total=418 ms at +241 ms flags=0 [delay 197.9 input 0.3 anim 0.3 layout 0.0 draw 0.3 | rt 192.3]
  FRAME ui=224 total=250 ms at +1833 ms flags=0 [delay 27.8 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 31.0]
  FRAME ui=222 total=254 ms at +446 ms flags=0 [delay 21.0 input 0.4 anim 1.3 layout 0.0 draw 0.2 | rt 41.2]
  FRAME ui=221 total=399 ms at +480 ms flags=0 [delay 188.7 input 0.3 anim 0.4 layout 0.0 draw 0.2 | rt 178.8]
  FRAME ui=218 total=254 ms at +1114 ms flags=0 [delay 37.3 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 36.3]
  FRAME ui=217 total=410 ms at +1867 ms flags=0 [delay 185.7 input 0.0 anim 4.2 layout 0.0 draw 0.0 | rt 193.0]
   (atrace 6.0 s, pid 17532, 229 main-thread slices, no thread states; offset assumed 0)
TR my-refresh-base (atrace): doFrame n=24; main-thread CPU per frame: >16ms 19, >32ms 15, >80ms 10, max 229.4 (wall max 229, mostly waiting for the RenderThread: DrawFrame max 227); outside frames: max 0.4 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 229.4 ms (wall 229.4) at +3321 ms | Choreographer#doFrame
      cpu  229.3 / wall  229.3 ms  d1  traversal
        cpu  229.3 / wall  229.3 ms  d2  draw
      self CPU by slice (ms): draw 229.0
      other app threads meanwhile: Jit thread pool: Compiling 26.6; Jit thread pool: JIT compiling java.lang.Object yg2.t(kg0, int, t61) 26.7
  FRAME cpu 210.9 ms (wall 210.9) at +2181 ms | Choreographer#doFrame
      cpu  210.3 / wall  210.3 ms  d1  traversal
        cpu  210.3 / wall  210.3 ms  d2  draw
      self CPU by slice (ms): draw 210.0
  FRAME cpu 209.8 ms (wall 209.8) at +4040 ms | Choreographer#doFrame
      cpu  209.5 / wall  209.5 ms  d1  traversal
        cpu  190.8 / wall  190.8 ms  d2  draw
      self CPU by slice (ms): draw 190.4, traversal 18.8
  FRAME cpu 201.8 ms (wall 201.8) at +2420 ms | Choreographer#doFrame
      cpu  200.1 / wall  200.1 ms  d1  traversal
        cpu  200.1 / wall  200.1 ms  d2  draw
      self CPU by slice (ms): draw 199.9, animation 1.3
  FRAME cpu 196.2 ms (wall 196.2) at +3583 ms | Choreographer#doFrame
      cpu  194.1 / wall  194.1 ms  d1  traversal
        cpu  194.0 / wall  194.0 ms  d2  draw
      self CPU by slice (ms): draw 193.6, Compose:recompose 1.5
      other app threads meanwhile: Jit thread pool: Compiling 30.0; Jit thread pool: JIT compiling void qg8.j(java.util.List, java.util.Map, nh2, 70.0
SP my-refresh-base: CPU samples by thread — main 3%, RenderThread 80%, other threads 17%
  main: android.app.admin.DevicePolicyManager.myUserId [DEDUPED] 0.2%; android.graphics.FontFamily.nGetBuilderReleaseFunc [DEDUPED] 0.2%; android.graphics.Path.reset 0.2%; android.view.Choreographer.doFrame 0.2%; art_quick_alloc_object_resolved_tlab 0.2%; bx.h 0.2%; csd_lock_wait 0.2%; eb4.t 0.2%; he7.g 0.2%; hk6.d 0.2%
  RenderThread: transfer_max_buffers 55.4%; preempt_schedule_irq 7.3%; get_user_pages_fast 5.2%; _raw_spin_unlock_irqrestore 2.2%; put_page 1.5%; _raw_spin_unlock_irq 1.3%; __softirqentry_text_start 0.7%; __fget 0.4%; @plt 0.2%; AutoTmpPath::AutoTmpPath(SkPath const&, SkPath**) 0.2%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 3/3 | 26 (26–28) | 100 (100–100) | 150 (150–150) | 400 (350–400) | 450 (450–500) | 249 (220–275) | 85 (85–93) | 0.9 (0.8–1.3) | 9.4 (4.2–13) | 0.1 (0.0–0.1) | 180 (180–182)
my-scroll | new | 3/3 | 119 (110–124) | 95 (94–95) | 77 (73–129) | 350 (350–350) | 350 (350–400) | 218 (214–221) | 90 (89–90) | 0.6 (0.6–0.6) | 2.1 (1.9–3.3) | 0.0 (0.0–0.0) | 187 (184–191)
my-scroll-1screen | new | 3/3 | 58 (57–63) | 86 (86–89) | 77 (57–97) | 250 (250–250) | 300 (300–350) | 182 (179–186) | 72 (72–78) | 1.1 (1.0–1.2) | 2.5 (2.4–2.5) | 0.0 (0.0–0.0) | 159 (149–159)
my-refresh | new | 3/3 | 23 (19–23) | 96 (95–96) | 69 (57–69) | 350 (350–350) | 350 (350–400) | 216 (212–217) | 91 (90–91) | 0.9 (0.8–1.0) | 3.5 (2.5–4.3) | 0.0 (0.0–0.1) | 188 (185–194)
my-open | base | 3/3 | 27 (26–28) | 100 (96–100) | 150 (129–150) | 400 (350–400) | 400 (400–400) | 257 (234–276) | 89 (84–93) | 0.8 (0.8–1.0) | 11 (9.0–12) | 0.1 (0.0–0.1) | 205 (196–208)
my-scroll | base | 3/3 | 85 (84–99) | 86 (86–90) | 57 (57–89) | 300 (300–300) | 350 (350–350) | 198 (192–200) | 72 (71–80) | 1.1 (0.9–1.1) | 2.3 (1.6–4.3) | 0.0 (0.0–0.0) | 170 (168–171)
my-scroll-1screen | base | 3/3 | 55 (55–55) | 85 (85–85) | 53 (53–93) | 300 (300–300) | 350 (300–350) | 191 (189–199) | 69 (67–71) | 1.0 (1.0–1.1) | 2.3 (1.6–3.1) | 0.0 (0.0–0.0) | 172 (169–176)
my-refresh | base | 3/3 | 21 (17–22) | 95 (94–95) | 85 (57–150) | 350 (350–400) | 400 (400–450) | 235 (223–248) | 90 (88–91) | 0.9 (0.8–0.9) | 3.1 (1.3–4.1) | 0.0 (0.0–0.0) | 201 (200–203)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42a_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42a_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  (card not on screen) Искай отключване за личните екрани | Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона. | ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО | Проверка на членска карта | Вход с код от администратора | ИНФОРМАЦИЯ | Политика за поверителност | Изтриване на профила и данните | Искане за изтриване на читателския профил и свързаните с него
DIAG SCREEN (scrolled): text="Искай отключване за личните екрани" text="Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона." text="ЗА СЛУЖИТЕЛИТЕ НА ЧИТАЛИЩЕТО" text="Проверка на членска карта" text="Вход с код от администратора" text="ИНФОРМАЦИЯ" text="Политика за поверителност" text="Изтриване на профила и данните" text="Искане за изтриване на читателския профил и свързаните с него данни (chyavorec.org)" text="Условия за използване" text="За приложението" text="Версия 1.2.60-dev" text="Диагностика" text="Дневник на грешките — само на този телефон" content-desc="Назад" text="Настройки" 
APP W/E lines (pids ['5897', '7387', '7562', '7920', '8084', '8270', '8386', '12478', '13383', '13548', '14131', '14323', '14444', '17532']): 623 in 127 groups
      18  E/eglCodecCommon: glUtilsParamSize: unknow param #
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      14  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      14  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      14  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       8  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       8  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       8  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
       8  W/BasicSecureTextField: 	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:#)
       8  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
       8  W/BasicSecureTextField: 	at hk#.d(r#-map-id-#e#eaf#ce#ccf#b#efcbf#ac#bf#d#cc#cbbeb#e#d:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5897', '7387', '7562', '7920', '8084', '8270', '8386', '12478', '13383', '13548', '14131', '14323', '14444', '17532']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 15
   skipped-frames events=15 max=54 total=589
== Davey: 20
   davey events=20 max=1085ms median=864ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42a_36x

```
part w42a_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
## w42a_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3871 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [new r1] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 500/550/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 387.2/423.9/488.7 ms, >16.7 92%, >32 92% | main-thread work P50/P90 2.3/11.9 (layout P90 0.0) | RenderThread P50/P90 343.6/365.5 ms | slow UI 10, slow draw 14
G42 my-scroll [new r1] valid: frames 76, janky 100.0% | total P50/P90/P95/P99 400/600/650/700 ms | GPU P50/P90 4950/4950 | UI thread (last 76) P50/P90/P99 303.3/496.4/576.5 ms, >16.7 84%, >32 83% | main-thread work P50/P90 0.8/3.0 (layout P90 0.0) | RenderThread P50/P90 301.4/399.8 ms | slow UI 37, slow draw 76
G42 my-scroll-1screen [new r1] valid: frames 48, janky 100.0% | total P50/P90/P95/P99 250/450/450/550 ms | GPU P50/P90 4950/4950 | UI thread (last 48) P50/P90/P99 177.3/347.5/457.0 ms, >16.7 71%, >32 69% | main-thread work P50/P90 1.0/2.8 (layout P90 0.0) | RenderThread P50/P90 190.3/308.4 ms | slow UI 20, slow draw 48
G42 my-refresh [new r1] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 450/550/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 319.2/392.5/441.6 ms, >16.7 83%, >32 83% | main-thread work P50/P90 1.4/6.1 (layout P90 0.0) | RenderThread P50/P90 348.3/359.6 ms | slow UI 6, slow draw 12
G42 my-open [new r2] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 450/550/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 341.6/439.0/467.3 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.7/10.3 (layout P90 0.0) | RenderThread P50/P90 242.8/363.2 ms | slow UI 6, slow draw 14
G42 my-scroll [new r2] valid: frames 71, janky 98.6% | total P50/P90/P95/P99 350/600/700/850 ms | GPU P50/P90 4950/4950 | UI thread (last 71) P50/P90/P99 304.0/479.0/704.1 ms, >16.7 83%, >32 83% | main-thread work P50/P90 1.0/5.1 (layout P90 0.0) | RenderThread P50/P90 284.3/443.8 ms | slow UI 38, slow draw 70
WARN: tab bar not reached
G42 my-scroll-1screen [new r2] valid: frames 49, janky 100.0% | total P50/P90/P95/P99 250/500/500/550 ms | GPU P50/P90 4950/4950 | UI thread (last 49) P50/P90/P99 184.7/356.2/463.0 ms, >16.7 76%, >32 76% | main-thread work P50/P90 1.1/3.7 (layout P90 0.0) | RenderThread P50/P90 194.8/309.6 ms | slow UI 20, slow draw 49
G42 my-refresh [new r2] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 500/550/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 366.3/408.5/417.6 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.9/2.7 (layout P90 0.0) | RenderThread P50/P90 332.4/358.7 ms | slow UI 9, slow draw 17
G42 my-open [new r3] valid: frames 13, janky 92.3% | total P50/P90/P95/P99 400/550/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 362.4/453.7/606.1 ms, >16.7 92%, >32 92% | main-thread work P50/P90 1.2/12.4 (layout P90 0.0) | RenderThread P50/P90 300.4/400.3 ms | slow UI 8, slow draw 12
G42 my-scroll [new r3] valid: frames 74, janky 97.3% | total P50/P90/P95/P99 450/650/700/800 ms | GPU P50/P90 4950/4950 | UI thread (last 74) P50/P90/P99 327.0/490.2/682.0 ms, >16.7 85%, >32 85% | main-thread work P50/P90 1.0/4.6 (layout P90 0.0) | RenderThread P50/P90 286.1/443.4 ms | slow UI 37, slow draw 72
G42 my-scroll-1screen [new r3] valid: frames 49, janky 100.0% | total P50/P90/P95/P99 250/400/450/600 ms | GPU P50/P90 4950/4950 | UI thread (last 49) P50/P90/P99 124.5/309.3/509.9 ms, >16.7 69%, >32 67% | main-thread work P50/P90 1.2/4.8 (layout P90 0.0) | RenderThread P50/P90 191.9/294.4 ms | slow UI 18, slow draw 49
G42 my-refresh [new r3] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 450/550/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 321.6/466.5/489.4 ms, >16.7 85%, >32 85% | main-thread work P50/P90 1.1/6.3 (layout P90 0.0) | RenderThread P50/P90 317.8/378.3 ms | slow UI 3, slow draw 13
G42 my-open [new rp] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 450/550/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 372.1/518.7/539.2 ms, >16.7 100%, >32 100% | main-thread work P50/P90 2.3/12.5 (layout P90 0.0) | RenderThread P50/P90 330.8/381.0 ms | slow UI 5, slow draw 13
FS my-open-new: frames=11 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 10, max 539 | total: >32ms 11, >80ms 11, max 861
  FRAME ui=539 total=861 ms at +283 ms flags=0 [delay 336.5 input 0.0 anim 0.4 layout 0.0 draw 3.1 | rt 322.3]
  FRAME ui=519 total=849 ms at +100 ms flags=0 [delay 167.7 input 0.0 anim 0.9 layout 0.0 draw 1.3 | rt 330.8]
  FRAME ui=386 total=661 ms at +1017 ms flags=0 [delay 187.9 input 0.0 anim 0.2 layout 0.0 draw 0.7 | rt 274.7]
  FRAME ui=384 total=709 ms at +1700 ms flags=0 [delay 192.3 input 0.0 anim 1.1 layout 0.0 draw 0.4 | rt 325.0]
  FRAME ui=375 total=708 ms at +633 ms flags=0 [delay 190.9 input 0.0 anim 3.3 layout 0.0 draw 5.0 | rt 333.3]
  FRAME ui=372 total=673 ms at +833 ms flags=0 [delay 178.4 input 0.0 anim 4.7 layout 0.0 draw 0.9 | rt 302.4]
  FRAME ui=353 total=617 ms at +1217 ms flags=0 [delay 187.2 input 0.0 anim 0.2 layout 0.0 draw 0.8 | rt 264.1]
  FRAME ui=303 total=674 ms at +1583 ms flags=0 [delay 104.9 input 0.0 anim 0.2 layout 0.0 draw 0.4 | rt 370.6]
   (trace 7.2 s, pid 9339, 974 main-thread slices / 126 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-new (perfetto): doFrame n=46; main-thread CPU per frame: >16ms 1, >32ms 1, >80ms 0, max 34.8 (wall max 352, mostly waiting for the RenderThread: DrawFrame max 352); outside frames: max 4.0 ms CPU
  FRAME cpu 34.8 ms (wall 89.0) at +3642 ms | Choreographer#doFrame 84354
      main thread states (ms): Running 34.8 S 31.5 R 22.2 R+ 0.5
      cpu    1.6 / wall    1.8 ms  d1  animation
        cpu    1.4 / wall    1.4 ms  d2  Recomposer:recompose
      cpu   33.1 / wall   87.2 ms  d1  traversal
        cpu   32.9 / wall   72.1 ms  d2  draw-VRI[MainActivity]
          cpu   32.9 / wall   40.3 ms  d3  Record View#draw()
            cpu   30.5 / wall   37.9 ms  d4  AndroidOwner:measureAndLayout
              cpu    3.4 / wall    8.7 ms  d5  Compose:recompose
              cpu    1.2 / wall    1.2 ms  d5  Compose:applyChanges
              cpu    2.1 / wall    2.1 ms  d5  TextStringSimpleNode::measure
                cpu    2.1 / wall    2.1 ms  d6  TextLayout:initLayout
                  cpu    2.1 / wall    2.1 ms  d7  Constructing StaticLayout
              cpu    3.6 / wall    3.7 ms  d5  Compose:recompose
            cpu    2.2 / wall    2.2 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): AndroidOwner:measureAndLayout 13.6, Compose:recompose 9.7, Constructing StaticLayout 3.0, AndroidOwner:draw 2.2, Compose:applyChanges 2.1, TextStringSimpleNode::measure 1.3, TextLayout:initLayout 0.7, TextAnnotatedStringNode:measure 0.7
      other app threads meanwhile: Jit thread pool: JIT compiling java.lang.Object ue4.invoke(java.lang.Object,  8.1; Jit thread pool: Compiling baseline 7.6; Profile Saver: void art::ProfileSaver::FetchAndCacheResolvedClassesAndMetho 28.3; Profile Saver: bool art::ProfileCompilationInfo::Save(const std::string &,  4.4; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 56.
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 250/cpu 39, ui 75/cpu 35, ui 519/cpu 6, ui 375/cpu 5, ui 539/cpu 4, ui 372/cpu 2, ui 386/cpu 2, ui 265/cpu 1
SP my-open-new: CPU samples by thread — main 3%, RenderThread 97%, other threads 0%
  main: exit_to_user_mode_loop 0.3%; QuickImtConflictTrampoline 0.1%; SkPathRef::CreateEmpty() 0.1%; __rb_reserve_next 0.1%; android.content.res.ColorStateList.getColorForState 0.1%; android.os.PerfettoTrace.end 0.1%; android.view.ViewGroup.invalidateChild 0.1%; android::IPCThreadState::transact(int, unsigned int, android::Parcel const&, android::Parcel*, unsigned int) 0.1%; android::PaintGlue::setStartHyphenEdit(long, int) (.__uniq.295321301672566532533700490907482056561) 0.1%; android::TransactionState::getLayerState(android::sp<android::SurfaceControl> const&) 0.1%
  RenderThread: goldfish_pipe_read_write 78.9%; internal_get_user_pages_fast 6.9%; preempt_schedule_irq 4.1%; unpin_user_pages 2.3%; mod_node_page_state 0.9%; handle_softirqs 0.7%; android::uirenderer::RenderNode::prepareTreeImpl(android::uirenderer::TreeObserver&, android::uirenderer::Tree 0.2%; fsnotify_perm 0.2%; qemu_pipe_read 0.2%; read 0.2%
G42 my-scroll [new rp] valid: frames 72, janky 100.0% | total P50/P90/P95/P99 450/600/650/750 ms | GPU P50/P90 4950/4950 | UI thread (last 72) P50/P90/P99 346.6/497.7/556.8 ms, >16.7 86%, >32 86% | main-thread work P50/P90 1.1/3.3 (layout P90 0.1) | RenderThread P50/P90 299.3/393.2 ms | slow UI 26, slow draw 72
FS my-scroll-new: frames=72 | UI thread as JankStats (vsync→sync done): >32ms 62, >80ms 61, max 565 | total: >32ms 72, >80ms 70, max 1010
  FRAME ui=565 total=1010 ms at +10050 ms flags=0 [delay 334.5 input 0.1 anim 0.2 layout 0.0 draw 0.9 | rt 445.2]
  FRAME ui=557 total=843 ms at +10900 ms flags=0 [delay 169.6 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 286.1]
  FRAME ui=548 total=819 ms at +11083 ms flags=0 [delay 375.3 input 0.0 anim 0.1 layout 0.0 draw 1.8 | rt 271.4]
  FRAME ui=527 total=829 ms at +2467 ms flags=0 [delay 224.6 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 302.0]
  FRAME ui=517 total=821 ms at +4367 ms flags=0 [delay 293.0 input 0.6 anim 0.1 layout 0.0 draw 0.1 | rt 303.7]
  FRAME ui=515 total=926 ms at +9867 ms flags=0 [delay 165.3 input 2.8 anim 5.7 layout 0.0 draw 0.7 | rt 411.1]
  FRAME ui=504 total=876 ms at +3150 ms flags=0 [delay 248.3 input 0.6 anim 1.1 layout 0.4 draw 0.1 | rt 374.6]
  FRAME ui=498 total=894 ms at +3400 ms flags=0 [delay 253.8 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 397.7]
   (trace 18.2 s, pid 9339, 1980 main-thread slices / 640 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-new (perfetto): doFrame n=142; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 5.1 (wall max 388, mostly waiting for the RenderThread: DrawFrame max 389); outside frames: max 1.1 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 392/cpu 5, ui 515/cpu 4, ui 357/cpu 3, ui 479/cpu 3, ui 328/cpu 3, ui 334/cpu 3, ui 367/cpu 3, ui 437/cpu 2
SP my-scroll-new: CPU samples by thread — main 1%, RenderThread 98%, other threads 1%
  main: NterpGetShorty 0.0%; do_epoll_wait 0.0%; exit_to_user_mode_loop 0.0%; ExecuteNterpImpl 0.0%; __virt_addr_valid 0.0%; a6.j 0.0%; android.graphics.RenderNode.beginRecording 0.0%; android.os.ThreadLocalWorkSource.restore 0.0%; android.util.SparseArray.get 0.0%; android.view.ViewRootImpl.performDraw 0.0%
  RenderThread: goldfish_pipe_read_write 78.0%; internal_get_user_pages_fast 8.0%; preempt_schedule_irq 3.8%; unpin_user_pages 2.8%; mod_node_page_state 1.2%; finish_task_switch 0.2%; ksys_read 0.2%; syscall_enter_from_user_mode 0.2%; exit_to_user_mode_loop 0.1%; __seccomp_filter 0.1%
G42 my-scroll-1screen [new rp] valid: frames 56, janky 100.0% | total P50/P90/P95/P99 300/500/500/550 ms | GPU P50/P90 4950/4950 | UI thread (last 56) P50/P90/P99 212.5/366.2/410.1 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.1/5.0 (layout P90 0.0) | RenderThread P50/P90 234.7/326.9 ms | slow UI 22, slow draw 56
FS my-scroll-1screen-new: frames=56 | UI thread as JankStats (vsync→sync done): >32ms 44, >80ms 40, max 419 | total: >32ms 56, >80ms 53, max 712
  FRAME ui=419 total=712 ms at +3167 ms flags=0 [delay 200.3 input 0.6 anim 1.0 layout 0.0 draw 0.3 | rt 293.2]
  FRAME ui=410 total=679 ms at +4333 ms flags=0 [delay 161.2 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 269.1]
  FRAME ui=409 total=696 ms at +7933 ms flags=0 [delay 187.8 input 0.0 anim 0.6 layout 0.0 draw 0.2 | rt 287.3]
  FRAME ui=394 total=686 ms at +8700 ms flags=0 [delay 192.1 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 292.0]
  FRAME ui=368 total=665 ms at +3383 ms flags=0 [delay 203.0 input 0.0 anim 2.4 layout 0.0 draw 0.4 | rt 296.8]
  FRAME ui=366 total=661 ms at +4500 ms flags=0 [delay 244.4 input 1.7 anim 12.4 layout 0.0 draw 4.8 | rt 294.7]
  FRAME ui=347 total=674 ms at +7750 ms flags=0 [delay 168.4 input 0.0 anim 7.1 layout 0.0 draw 0.4 | rt 326.9]
  FRAME ui=341 total=673 ms at +3950 ms flags=0 [delay 206.4 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 331.9]
   (trace 14.0 s, pid 9339, 1688 main-thread slices / 534 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-1screen-new (perfetto): doFrame n=112; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 13.1 (wall max 273, mostly waiting for the RenderThread: DrawFrame max 294); outside frames: max 2.9 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 366/cpu 13, ui 209/cpu 4, ui 328/cpu 4, ui 281/cpu 3, ui 347/cpu 3, ui 368/cpu 3, ui 206/cpu 2, ui 208/cpu 2
SP my-scroll-1screen-new: CPU samples by thread — main 2%, RenderThread 96%, other threads 3%
  main: finish_task_switch 0.1%; NterpGetMethod 0.1%; [DEDUPED] 0.1%; exit_to_user_mode_loop 0.1%; NterpGetShorty 0.0%; QuickImtConflictTrampoline 0.0%; SkRefCntBase::internal_dispose() const 0.0%; __vfprintf 0.0%; _raw_spin_unlock_irqrestore 0.0%; ac4.c 0.0%
  RenderThread: goldfish_pipe_read_write 76.6%; internal_get_user_pages_fast 7.9%; preempt_schedule_irq 3.6%; unpin_user_pages 2.8%; mod_node_page_state 0.9%; syscall_enter_from_user_mode 0.2%; finish_task_switch 0.2%; __set_errno_internal 0.1%; exit_to_user_mode_loop 0.1%; fsnotify_perm 0.1%
G42 my-refresh [new rp] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 400/550/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 331.2/438.9/456.5 ms, >16.7 83%, >32 83% | main-thread work P50/P90 0.8/2.0 (layout P90 0.0) | RenderThread P50/P90 313.7/368.5 ms | slow UI 8, slow draw 12
FS my-refresh-new: frames=12 | UI thread as JankStats (vsync→sync done): >32ms 10, >80ms 10, max 457 | total: >32ms 12, >80ms 12, max 807
  FRAME ui=456 total=630 ms at +583 ms flags=0 [delay 206.7 input 1.4 anim 5.9 layout 0.0 draw 0.3 | rt 175.2]
  FRAME ui=439 total=807 ms at +1233 ms flags=0 [delay 284.1 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 368.5]
  FRAME ui=409 total=655 ms at +383 ms flags=0 [delay 195.4 input 1.4 anim 0.2 layout 0.0 draw 0.2 | rt 249.0]
  FRAME ui=405 total=678 ms at +1533 ms flags=0 [delay 143.3 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 273.1]
  FRAME ui=400 total=725 ms at +1117 ms flags=0 [delay 111.8 input 0.0 anim 0.2 layout 0.0 draw 0.3 | rt 324.9]
  FRAME ui=331 total=622 ms at +250 ms flags=0 [delay 129.7 input 1.2 anim 0.3 layout 0.1 draw 0.2 | rt 293.5]
  FRAME ui=326 total=640 ms at +50 ms flags=0 [delay 199.5 input 0.6 anim 0.2 layout 0.0 draw 0.3 | rt 313.7]
  FRAME ui=294 total=645 ms at +800 ms flags=0 [delay 242.1 input 0.0 anim 0.6 layout 0.0 draw 0.2 | rt 351.1]
   (trace 7.9 s, pid 9339, 340 main-thread slices / 135 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-refresh-new (perfetto): doFrame n=24; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 2.5 (wall max 288, mostly waiting for the RenderThread: DrawFrame max 292); outside frames: max 1.3 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 456/cpu 3, ui 124/cpu 2, ui 331/cpu 2, ui 294/cpu 2, ui 400/cpu 1, ui 326/cpu 1, ui 409/cpu 1, ui 405/cpu 1
SP my-refresh-new: CPU samples by thread — main 1%, RenderThread 97%, other threads 2%
  main: [DEDUPED] 0.1%; [DEDUPED] ?.equals 0.1%; android.os.Looper.loopOnce 0.1%; art::CodeInfo::GetStackMapForNativePcOffset(unsigned long, art::InstructionSet) const 0.1%; void art::StackVisitor::WalkStack<(art::StackVisitor::CountTransitions)0>(bool) 0.1%; zb0.invoke 0.1%
  RenderThread: goldfish_pipe_read_write 79.0%; internal_get_user_pages_fast 7.8%; unpin_user_pages 2.7%; preempt_schedule_irq 1.8%; mod_node_page_state 1.0%; __x64_sys_read 0.4%; __seccomp_filter 0.3%; read 0.3%; selinux_file_permission 0.3%; vfs_read 0.3%
## w42a_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3295 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42a_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42a_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42a_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [base r1] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 600/750/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 397.0/527.2/616.8 ms, >16.7 91%, >32 91% | main-thread work P50/P90 1.6/10.9 (layout P90 0.0) | RenderThread P50/P90 406.6/488.2 ms | slow UI 7, slow draw 12
G42 my-scroll [base r1] valid: frames 63, janky 98.4% | total P50/P90/P95/P99 350/600/650/800 ms | GPU P50/P90 4950/4950 | UI thread (last 63) P50/P90/P99 257.3/387.4/485.0 ms, >16.7 71%, >32 71% | main-thread work P50/P90 1.1/2.5 (layout P90 0.0) | RenderThread P50/P90 293.4/405.5 ms | slow UI 27, slow draw 62
G42 my-scroll-1screen [base r1] valid: frames 42, janky 100.0% | total P50/P90/P95/P99 600/750/800/900 ms | GPU P50/P90 4950/4950 | UI thread (last 42) P50/P90/P99 411.8/635.3/764.0 ms, >16.7 86%, >32 86% | main-thread work P50/P90 1.1/10.4 (layout P90 0.2) | RenderThread P50/P90 425.7/515.7 ms | slow UI 18, slow draw 42
WARN: tab bar not reached
G42 my-refresh [base r1] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 600/800/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 439.2/554.1/578.8 ms, >16.7 83%, >32 83% | main-thread work P50/P90 1.8/9.2 (layout P90 0.0) | RenderThread P50/P90 405.1/487.6 ms | slow UI 9, slow draw 12
G42 my-open [base r2] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 550/850/850/850 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 368.2/599.4/602.1 ms, >16.7 91%, >32 91% | main-thread work P50/P90 2.5/11.5 (layout P90 0.0) | RenderThread P50/P90 398.2/472.3 ms | slow UI 6, slow draw 12
G42 my-scroll [base r2] valid: frames 66, janky 100.0% | total P50/P90/P95/P99 450/700/800/850 ms | GPU P50/P90 4950/4950 | UI thread (last 66) P50/P90/P99 299.2/553.7/640.7 ms, >16.7 85%, >32 85% | main-thread work P50/P90 1.3/5.5 (layout P90 0.0) | RenderThread P50/P90 348.4/491.9 ms | slow UI 25, slow draw 66
G42 my-scroll-1screen [base r2] valid: frames 41, janky 97.6% | total P50/P90/P95/P99 650/850/900/1000 ms | GPU P50/P90 4950/4950 | UI thread (last 41) P50/P90/P99 466.3/658.5/843.5 ms, >16.7 85%, >32 85% | main-thread work P50/P90 1.1/4.8 (layout P90 0.1) | RenderThread P50/P90 439.4/544.4 ms | slow UI 27, slow draw 40
G42 my-refresh [base r2] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 600/900/950/950 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 467.5/575.0/633.5 ms, >16.7 86%, >32 86% | main-thread work P50/P90 0.5/4.7 (layout P90 0.0) | RenderThread P50/P90 391.5/539.6 ms | slow UI 5, slow draw 14
G42 my-open [base r3] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 600/700/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 472.2/562.6/691.2 ms, >16.7 92%, >32 92% | main-thread work P50/P90 1.6/8.8 (layout P90 0.0) | RenderThread P50/P90 438.9/489.5 ms | slow UI 8, slow draw 13
G42 my-scroll [base r3] valid: frames 61, janky 100.0% | total P50/P90/P95/P99 350/600/700/800 ms | GPU P50/P90 4950/4950 | UI thread (last 61) P50/P90/P99 207.9/495.0/646.5 ms, >16.7 62%, >32 62% | main-thread work P50/P90 1.1/2.6 (layout P90 0.0) | RenderThread P50/P90 260.2/466.1 ms | slow UI 17, slow draw 61
G42 my-scroll-1screen [base r3] valid: frames 40, janky 100.0% | total P50/P90/P95/P99 300/600/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 40) P50/P90/P99 174.8/439.8/543.0 ms, >16.7 60%, >32 60% | main-thread work P50/P90 1.0/2.1 (layout P90 0.0) | RenderThread P50/P90 275.3/411.2 ms | slow UI 12, slow draw 40
G42 my-refresh [base r3] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 650/850/900/900 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 517.4/592.8/700.2 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.8/2.1 (layout P90 0.0) | RenderThread P50/P90 445.1/528.6 ms | slow UI 10, slow draw 17
G42 my-open [base rp] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 550/700/700/700 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 436.1/586.8/599.5 ms, >16.7 100%, >32 100% | main-thread work P50/P90 1.7/8.5 (layout P90 0.0) | RenderThread P50/P90 347.5/445.4 ms | slow UI 8, slow draw 13
FS my-open-base: frames=11 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 11, max 600 | total: >32ms 11, >80ms 11, max 961
  FRAME ui=600 total=899 ms at +450 ms flags=0 [delay 362.2 input 0.0 anim 5.4 layout 0.0 draw 3.1 | rt 299.9]
  FRAME ui=587 total=901 ms at +1950 ms flags=0 [delay 250.6 input 0.0 anim 0.5 layout 0.0 draw 0.5 | rt 314.5]
  FRAME ui=544 total=782 ms at +267 ms flags=0 [delay 177.1 input 0.0 anim 0.5 layout 0.0 draw 1.2 | rt 238.0]
  FRAME ui=532 total=961 ms at +1667 ms flags=0 [delay 273.6 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 429.1]
  FRAME ui=439 total=816 ms at +1067 ms flags=0 [delay 186.7 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 377.3]
  FRAME ui=436 total=784 ms at +817 ms flags=0 [delay 245.7 input 0.0 anim 0.7 layout 0.0 draw 4.9 | rt 347.5]
  FRAME ui=421 total=867 ms at +1517 ms flags=0 [delay 139.1 input 0.0 anim 0.3 layout 0.0 draw 0.6 | rt 445.4]
  FRAME ui=388 total=877 ms at +1267 ms flags=0 [delay 243.0 input 0.0 anim 0.4 layout 0.0 draw 0.5 | rt 490.0]
   (trace 7.2 s, pid 14782, 1154 main-thread slices / 127 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-base (perfetto): doFrame n=46; main-thread CPU per frame: >16ms 1, >32ms 1, >80ms 0, max 73.6 (wall max 368, mostly waiting for the RenderThread: DrawFrame max 368); outside frames: max 3.0 ms CPU
  FRAME cpu 73.6 ms (wall 108.3) at +3629 ms | Choreographer#doFrame 151857
      main thread states (ms): Running 73.6 S 32.5 R+ 1.5 R 0.7
      cpu   72.0 / wall  106.6 ms  d1  traversal
        cpu   71.9 / wall  106.4 ms  d2  draw-VRI[MainActivity]
          cpu   71.9 / wall   73.8 ms  d3  Record View#draw()
            cpu   62.1 / wall   64.0 ms  d4  AndroidOwner:measureAndLayout
              cpu    2.4 / wall    2.4 ms  d5  Compose:applyChanges
              cpu   25.8 / wall   26.4 ms  d5  Compose:recompose
              cpu    2.4 / wall    2.5 ms  d5  TextStringSimpleNode::measure
              cpu    3.4 / wall    3.9 ms  d5  TextStringSimpleNode::measure
                cpu    3.2 / wall    3.6 ms  d6  TextLayout:initLayout
                  cpu    3.2 / wall    3.6 ms  d7  Constructing StaticLayout
              cpu    5.2 / wall    5.3 ms  d5  TextStringSimpleNode::measure
              cpu    2.3 / wall    2.5 ms  d5  Compose:recompose
            cpu    9.7 / wall    9.8 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 31.3, AndroidOwner:measureAndLayout 11.1, TextStringSimpleNode::measure 9.7, AndroidOwner:draw 9.6, Constructing StaticLayout 5.1, Compose:applyChanges 4.8, TextLayout:initLayout 0.6
      other app threads meanwhile: Jit thread pool: JIT compiling void b23.a(ne0, m74, float, boolean, boolean,  34.3; Jit thread pool: Compiling baseline 34.1; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 73.0
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 109/cpu 74, ui 247/cpu 63, ui 436/cpu 12, ui 600/cpu 8, ui 326/cpu 4, ui 544/cpu 4, ui 439/cpu 2, ui 587/cpu 1
SP my-open-base: CPU samples by thread — main 4%, RenderThread 96%, other threads 0%
  main: exit_to_user_mode_loop 0.5%; smp_call_function_many_cond 0.5%; nterp_helper 0.2%; NterpGetMethod 0.2%; NterpGetShorty 0.1%; [DEDUPED] za4.? 0.1%; _raw_spin_unlock_irqrestore 0.1%; android.os.Handler.dispatchMessage 0.1%; android.text.Layout$SpannedEllipsizer.nextSpanTransition 0.1%; art::gc::space::RegionSpace::Contains(art::mirror::Object const*) const 0.1%
  RenderThread: goldfish_pipe_read_write 77.2%; internal_get_user_pages_fast 8.0%; preempt_schedule_irq 2.5%; unpin_user_pages 2.3%; mod_node_page_state 1.5%; finish_task_switch 0.4%; read 0.2%; syscall_enter_from_user_mode 0.2%; security_file_permission 0.2%; CircularRRectOp::onPrepareDraws(GrMeshDrawTarget*) 0.1%
G42 my-scroll [base rp] valid: frames 63, janky 95.2% | total P50/P90/P95/P99 350/600/650/750 ms | GPU P50/P90 4950/4950 | UI thread (last 63) P50/P90/P99 218.7/515.5/594.4 ms, >16.7 70%, >32 70% | main-thread work P50/P90 1.4/6.1 (layout P90 0.0) | RenderThread P50/P90 299.5/433.8 ms | slow UI 22, slow draw 60
FS my-scroll-base: frames=63 | UI thread as JankStats (vsync→sync done): >32ms 44, >80ms 43, max 651 | total: >32ms 63, >80ms 62, max 1027
  FRAME ui=651 total=908 ms at +50 ms flags=0 [delay 400.7 input 6.5 anim 0.3 layout 0.0 draw 3.9 | rt 256.8]
  FRAME ui=594 total=1027 ms at +1250 ms flags=0 [delay 349.3 input 2.9 anim 0.9 layout 0.0 draw 1.3 | rt 432.5]
  FRAME ui=566 total=883 ms at +11633 ms flags=0 [delay 248.6 input 2.7 anim 3.0 layout 0.0 draw 0.4 | rt 317.2]
  FRAME ui=564 total=908 ms at +9450 ms flags=0 [delay 239.0 input 2.7 anim 0.3 layout 0.0 draw 0.3 | rt 344.3]
  FRAME ui=533 total=884 ms at +11883 ms flags=0 [delay 316.6 input 0.0 anim 0.8 layout 0.0 draw 0.3 | rt 351.3]
  FRAME ui=522 total=956 ms at +12600 ms flags=0 [delay 254.6 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 433.8]
  FRAME ui=516 total=969 ms at +1083 ms flags=0 [delay 150.5 input 5.6 anim 0.3 layout 0.0 draw 0.3 | rt 453.8]
  FRAME ui=515 total=897 ms at +1600 ms flags=0 [delay 245.9 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 382.6]
   (trace 18.0 s, pid 14782, 2084 main-thread slices / 695 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-base (perfetto): doFrame n=125; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 4.3 (wall max 416, mostly waiting for the RenderThread: DrawFrame max 387); outside frames: max 2.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 6/cpu 4, ui 533/cpu 4, ui 95/cpu 4, ui 566/cpu 3, ui 219/cpu 3, ui 594/cpu 3, ui 515/cpu 3, ui 296/cpu 3
SP my-scroll-base: CPU samples by thread — main 1%, RenderThread 97%, other threads 1%
  main: finish_task_switch 0.1%; _raw_spin_unlock_irqrestore 0.1%; __ioctl 0.0%; ak1.k0 0.0%; android.view.View.draw 0.0%; android.view.ViewGroup.onDescendantInvalidated 0.0%; android.view.ViewRootImpl.addFrameCommitCallbackIfNeeded 0.0%; android::SkMatrixGlue::getValues(_JNIEnv*, _jobject*, long, _jfloatArray*) 0.0%; android::android_view_MotionEvent_obtainAsCopy(_JNIEnv*, android::MotionEvent const&) 0.0%; art::CodeInfo::CodeInfo(unsigned char const*, unsigned long*) 0.0%
  RenderThread: goldfish_pipe_read_write 78.2%; internal_get_user_pages_fast 8.3%; preempt_schedule_irq 3.7%; unpin_user_pages 2.5%; mod_node_page_state 1.0%; finish_task_switch 0.2%; syscall_enter_from_user_mode 0.2%; __x64_sys_read 0.1%; _raw_spin_unlock_irqrestore 0.1%; read 0.1%
G42 my-scroll-1screen [base rp] valid: frames 39, janky 94.9% | total P50/P90/P95/P99 400/700/800/850 ms | GPU P50/P90 4950/4950 | UI thread (last 39) P50/P90/P99 219.3/485.1/571.6 ms, >16.7 67%, >32 67% | main-thread work P50/P90 1.4/3.3 (layout P90 0.0) | RenderThread P50/P90 373.6/450.9 ms | slow UI 16, slow draw 37
FS my-scroll-1screen-base: frames=39 | UI thread as JankStats (vsync→sync done): >32ms 26, >80ms 25, max 572 | total: >32ms 39, >80ms 39, max 980
  FRAME ui=572 total=937 ms at +1617 ms flags=0 [delay 287.1 input 2.2 anim 0.8 layout 0.0 draw 7.9 | rt 366.1]
  FRAME ui=502 total=940 ms at +1400 ms flags=0 [delay 204.0 input 1.2 anim 0.3 layout 0.0 draw 0.2 | rt 438.1]
  FRAME ui=492 total=802 ms at +7083 ms flags=0 [delay 150.0 input 6.9 anim 0.3 layout 0.0 draw 0.2 | rt 309.7]
  FRAME ui=486 total=871 ms at +1917 ms flags=0 [delay 271.3 input 0.0 anim 3.7 layout 0.0 draw 0.4 | rt 385.7]
  FRAME ui=485 total=812 ms at +6133 ms flags=0 [delay 294.7 input 1.9 anim 0.4 layout 0.0 draw 0.2 | rt 327.1]
  FRAME ui=460 total=980 ms at +50 ms flags=0 [delay 365.4 input 0.7 anim 0.3 layout 0.0 draw 0.4 | rt 520.7]
  FRAME ui=445 total=827 ms at +5033 ms flags=0 [delay 243.9 input 0.5 anim 0.6 layout 0.0 draw 0.3 | rt 383.3]
  FRAME ui=444 total=784 ms at +3800 ms flags=0 [delay 208.3 input 0.6 anim 0.4 layout 0.0 draw 0.2 | rt 341.0]
   (trace 15.1 s, pid 14782, 1380 main-thread slices / 474 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-1screen-base (perfetto): doFrame n=82; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 3.8 (wall max 391, mostly waiting for the RenderThread: DrawFrame max 390); outside frames: max 0.9 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 435/cpu 4, ui 572/cpu 4, ui 443/cpu 2, ui 397/cpu 2, ui 427/cpu 2, ui 415/cpu 2, ui 370/cpu 2, ui 427/cpu 2
SP my-scroll-1screen-base: CPU samples by thread — main 1%, RenderThread 99%, other threads 0%
  main: _raw_spin_unlock_irqrestore 0.1%; finish_task_switch 0.1%; QuickImtConflictTrampoline 0.0%; SkDPoint::ApproximatelyEqual(SkPoint const&, SkPoint const&) 0.0%; SkImageInfo::refColorSpace() const 0.0%; [DEDUPED] 0.0%; __vfprintf 0.0%; ag3.c 0.0%; android::InputChannel::receiveMessage() 0.0%; android::android_view_RenderNode_isValid(long) (.__uniq.317308322416686821681536579661143593440) 0.0%
  RenderThread: goldfish_pipe_read_write 81.3%; internal_get_user_pages_fast 7.8%; preempt_schedule_irq 2.7%; unpin_user_pages 2.0%; mod_node_page_state 1.1%; finish_task_switch 0.2%; __fget_files 0.2%; security_file_permission 0.2%; __seccomp_filter 0.1%; mutex_unlock 0.1%
G42 my-refresh [base rp] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 600/750/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 405.4/590.8/658.0 ms, >16.7 85%, >32 85% | main-thread work P50/P90 1.2/6.3 (layout P90 0.0) | RenderThread P50/P90 410.5/467.4 ms | slow UI 7, slow draw 13
FS my-refresh-base: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 11, max 658 | total: >32ms 13, >80ms 13, max 1026
  FRAME ui=658 total=1026 ms at +1250 ms flags=0 [delay 382.9 input 0.0 anim 0.1 layout 0.0 draw 0.4 | rt 368.8]
  FRAME ui=591 total=932 ms at +2067 ms flags=0 [delay 225.5 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 341.1]
  FRAME ui=514 total=925 ms at +2300 ms flags=0 [delay 358.2 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 410.5]
  FRAME ui=466 total=978 ms at +750 ms flags=0 [delay 240.4 input 0.0 anim 0.9 layout 0.0 draw 0.3 | rt 512.1]
  FRAME ui=455 total=919 ms at +533 ms flags=0 [delay 200.5 input 2.3 anim 2.6 layout 0.0 draw 0.4 | rt 464.5]
  FRAME ui=414 total=881 ms at +50 ms flags=0 [delay 338.3 input 5.8 anim 0.2 layout 0.0 draw 0.3 | rt 467.4]
  FRAME ui=405 total=852 ms at +1650 ms flags=0 [delay 258.1 input 0.0 anim 6.4 layout 0.0 draw 0.6 | rt 446.4]
  FRAME ui=401 total=767 ms at +1233 ms flags=0 [delay 0.5 input 0.0 anim 0.2 layout 0.0 draw 0.3 | rt 368.5]
   (trace 7.8 s, pid 14782, 349 main-thread slices / 131 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-refresh-base (perfetto): doFrame n=26; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 5.9 (wall max 399, mostly waiting for the RenderThread: DrawFrame max 417); outside frames: max 0.7 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 405/cpu 6, ui 455/cpu 3, ui 466/cpu 2, ui 331/cpu 2, ui 367/cpu 1, ui 414/cpu 1, ui 4/cpu 1, ui 2/cpu 1
SP my-refresh-base: CPU samples by thread — main 1%, RenderThread 96%, other threads 3%
  main: finish_task_switch 0.2%; android.os.MessageQueue.nextLegacy 0.1%; art::JNI<false>::GetFloatField(_JNIEnv*, _jobject*, _jfieldID*) 0.1%; art::System_arraycopy(_JNIEnv*, _jclass*, _jobject*, int, _jobject*, int, int) (.__uniq.1107174649386437508213 0.1%; exit_to_user_mode_loop 0.1%; m11.h 0.1%; pthread_mutex_lock 0.1%; void art::ClassAccessor::VisitMembers<art::ClassAccessor::Method, std::__1::function<void (art::ClassAccessor: 0.1%
  RenderThread: goldfish_pipe_read_write 78.5%; internal_get_user_pages_fast 7.9%; unpin_user_pages 3.4%; preempt_schedule_irq 1.9%; mod_node_page_state 1.0%; selinux_file_permission 0.3%; __set_errno_internal 0.2%; finish_task_switch 0.2%; read 0.2%; skgpu::ganesh::OpsTask::onExecute(GrOpFlushState*) 0.2%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 3/3 | 14 (13–15) | 93 (92–100) | 450 (400–500) | 550 (550–550) | 600 (550–600) | 439 (424–454) | 92 (92–93) | 1.2 (0.7–2.3) | 12 (10–12) | 0.0 (0.0–0.0) | 366 (363–400)
my-scroll | new | 3/3 | 74 (71–76) | 99 (97–100) | 400 (350–450) | 600 (600–650) | 800 (700–850) | 490 (479–496) | 84 (83–85) | 1.0 (0.8–1.0) | 4.6 (3.0–5.1) | 0.0 (0.0–0.0) | 443 (400–444)
my-scroll-1screen | new | 3/3 | 49 (48–49) | 100 (100–100) | 250 (250–250) | 450 (400–500) | 550 (550–600) | 348 (309–356) | 71 (69–76) | 1.1 (1.0–1.2) | 3.7 (2.8–4.8) | 0.0 (0.0–0.0) | 308 (294–310)
my-refresh | new | 3/3 | 13 (12–17) | 100 (100–100) | 450 (450–500) | 550 (550–550) | 550 (550–600) | 408 (392–466) | 85 (83–88) | 1.1 (0.9–1.4) | 6.1 (2.7–6.3) | 0.0 (0.0–0.0) | 360 (359–378)
my-open | base | 3/3 | 12 (12–13) | 100 (100–100) | 600 (550–600) | 750 (700–850) | 800 (750–850) | 563 (527–599) | 91 (91–92) | 1.6 (1.6–2.5) | 11 (8.8–12) | 0.0 (0.0–0.0) | 488 (472–490)
my-scroll | base | 3/3 | 63 (61–66) | 100 (98–100) | 350 (350–450) | 600 (600–700) | 800 (800–850) | 495 (387–554) | 71 (62–85) | 1.1 (1.1–1.3) | 2.6 (2.5–5.5) | 0.0 (0.0–0.0) | 466 (406–492)
my-scroll-1screen | base | 3/3 | 41 (40–42) | 100 (98–100) | 600 (300–650) | 750 (600–850) | 900 (650–1000) | 635 (440–658) | 85 (60–86) | 1.1 (1.0–1.1) | 4.8 (2.1–10) | 0.1 (0.0–0.2) | 516 (411–544)
my-refresh | base | 3/3 | 14 (12–17) | 100 (100–100) | 600 (600–650) | 850 (800–900) | 900 (800–950) | 575 (554–593) | 86 (83–88) | 0.8 (0.5–1.8) | 4.7 (2.1–9.2) | 0.0 (0.0–0.0) | 529 (488–540)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42a_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42a_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 7 | Първи кадър: медиана 2689 мс, последен 2042 мс | Пълно показване: медиана 3226 мс, последно 2088 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 7" text="Първи кадър: медиана 2689 мс, последен 2042 мс" text="Пълно показване: медиана 3226 мс, последно 2088 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4432', '6210', '6398', '6938', '7161', '7426', '7560', '9339', '11573', '12422', '12611', '13252', '13505', '13652', '14782']): 1469 in 174 groups
     323  W/Codec2Client: query -- param skipped: index = #.
     230  W/ColorUtils: expected specified color aspects (#:#:#:#)
      97  W/HWUI: Image decoding logging dropped!
      81  E/MediaCodec: Media Quality Service not found.
      81  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      81  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      21  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      15  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      15  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      15  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      15  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      15  W/HWUI: Unknown dataspace #
      15  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      15  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      15  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       5  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       5  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       5  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       5  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/BasicSecureTextField: 	at po#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4432', '6210', '6398', '6938', '7161', '7426', '7560', '9339', '11573', '12422', '12611', '13252', '13505', '13652', '14782']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 60
   skipped-frames events=60 max=163 total=2979
== Davey: 509
   davey events=509 max=1972ms median=806ms
== NativeLink: 15
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42b_28

```
part w42b_28; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
simpleperf: simpleperf I command.cpp:131] Simpleperf version 1.74f2a594236e
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
## w42b_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2221 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 5: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
AT my-wallet [new] swipe start (918,684): View[] > View[] > View[c] > View[] > Button[]
G42 my-wallet [new r1] valid: frames 31, janky 96.8% | total P50/P90/P95/P99 200/550/600/750 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 224.2/387.9/598.3 ms, >16.7 90%, >32 90% | main-thread work P50/P90 1.4/11.4 (layout P90 0.3) | RenderThread P50/P90 118.2/295.1 ms | slow UI 20, slow draw 30
G42 my-tabs [new r1] valid: frames 31, janky 93.5% | total P50/P90/P95/P99 200/500/550/550 ms | GPU P50/P90 -/- | UI thread (last 29) P50/P90/P99 240.0/347.5/380.4 ms, >16.7 93%, >32 93% | main-thread work P50/P90 3.8/34.8 (layout P90 0.1) | RenderThread P50/P90 77.8/226.1 ms | slow UI 21, slow draw 27
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
G42 my-wallet [new r2] valid: frames 20, janky 90.0% | total P50/P90/P95/P99 200/650/650/650 ms | GPU P50/P90 -/- | UI thread (last 20) P50/P90/P99 298.2/360.5/386.2 ms, >16.7 80%, >32 80% | main-thread work P50/P90 0.9/4.8 (layout P90 0.1) | RenderThread P50/P90 204.1/324.4 ms | slow UI 10, slow draw 18
G42 my-tabs [new r2] valid: frames 20, janky 85.0% | total P50/P90/P95/P99 250/600/600/600 ms | GPU P50/P90 -/- | UI thread (last 17) P50/P90/P99 285.6/332.5/580.1 ms, >16.7 65%, >32 65% | main-thread work P50/P90 5.1/26.1 (layout P90 0.1) | RenderThread P50/P90 38.4/294.1 ms | slow UI 8, slow draw 17
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
G42 my-wallet [new r3] valid: frames 28, janky 92.9% | total P50/P90/P95/P99 350/700/750/800 ms | GPU P50/P90 -/- | UI thread (last 29) P50/P90/P99 230.9/409.7/432.1 ms, >16.7 86%, >32 86% | main-thread work P50/P90 1.3/14.1 (layout P90 0.2) | RenderThread P50/P90 62.6/383.5 ms | slow UI 16, slow draw 26
G42 my-tabs [new r3] valid: frames 26, janky 92.3% | total P50/P90/P95/P99 150/450/600/750 ms | GPU P50/P90 -/- | UI thread (last 24) P50/P90/P99 163.5/312.5/427.3 ms, >16.7 83%, >32 83% | main-thread work P50/P90 4.0/41.0 (layout P90 0.2) | RenderThread P50/P90 45.1/288.0 ms | slow UI 16, slow draw 23
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
G42 my-wallet [new rp] valid: frames 30, janky 93.3% | total P50/P90/P95/P99 150/550/600/650 ms | GPU P50/P90 -/- | UI thread (last 30) P50/P90/P99 226.9/353.1/445.5 ms, >16.7 87%, >32 87% | main-thread work P50/P90 1.8/22.7 (layout P90 0.2) | RenderThread P50/P90 55.0/294.8 ms | slow UI 18, slow draw 27
FS my-wallet-new: frames=30 | UI thread as JankStats (vsync→sync done): >32ms 26, >80ms 26, max 446 | total: >32ms 28, >80ms 28, max 682
  FRAME ui=446 total=471 ms at +308 ms flags=0 [delay 154.0 input 1.4 anim 1.4 layout 3.4 draw 0.4 | rt 26.0]
  FRAME ui=397 total=675 ms at +2289 ms flags=0 [delay 348.9 input 0.1 anim 2.9 layout 0.1 draw 3.2 | rt 278.2]
  FRAME ui=393 total=448 ms at +2237 ms flags=0 [delay 31.6 input 0.1 anim 27.0 layout 0.1 draw 76.9 | rt 55.0]
  FRAME ui=353 total=372 ms at +2647 ms flags=0 [delay 39.5 input 0.6 anim 1.1 layout 0.1 draw 18.8 | rt 28.7]
  FRAME ui=320 total=682 ms at +1947 ms flags=0 [delay 284.4 input 21.1 anim 0.3 layout 0.1 draw 0.3 | rt 362.9]
  FRAME ui=316 total=357 ms at +1111 ms flags=0 [delay 24.9 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 43.2]
  FRAME ui=312 total=603 ms at +820 ms flags=0 [delay 261.2 input 0.1 anim 0.8 layout 0.2 draw 0.7 | rt 292.3]
  FRAME ui=308 total=362 ms at +769 ms flags=0 [delay 21.7 input 0.1 anim 25.8 layout 0.1 draw 1.2 | rt 53.8]
   (atrace 7.1 s, pid 9773, 520 main-thread slices, no thread states; offset assumed 0)
TR my-wallet-new (atrace): doFrame n=37; main-thread CPU per frame: >16ms 25, >32ms 23, >80ms 15, max 361.9 (wall max 362, mostly waiting for the RenderThread: DrawFrame max 364); outside frames: max 0.6 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 361.9 ms (wall 361.9) at +4708 ms | Choreographer#doFrame
      cpu   27.0 / wall   27.0 ms  d1  animation
        cpu   26.4 / wall   26.4 ms  d2  Recomposer:recompose
          cpu   13.6 / wall   13.6 ms  d3  Compose:recompose
      cpu  334.7 / wall  334.7 ms  d1  traversal
        cpu  334.7 / wall  334.7 ms  d2  draw
          cpu   76.8 / wall   76.8 ms  d3  Record View#draw()
            cpu   75.1 / wall   75.1 ms  d4  AndroidOwner:measureAndLayout
              cpu   16.1 / wall   16.1 ms  d5  TextAnnotatedStringNode:measure
                cpu   15.4 / wall   15.4 ms  d6  TextLayout:initLayout
              cpu   13.2 / wall   13.2 ms  d5  TextStringSimpleNode::measure
      self CPU by slice (ms): draw 257.8, TextLayout:initLayout 28.9, Compose:recompose 21.9, AndroidOwner:measureAndLayout 14.5, TextStringSimpleNode::measure 14.2, Compose:applyChanges 13.4, Compose:onForgotten 5.7, AndroidOwner:draw 1.5
      other app threads meanwhile: Jit thread pool: Compiling 104.7; Jit thread pool: JIT compiling void ym8.d(oo3, ni2, b94, cl2, int) 106.0; Jit thread pool: Compiling 4.2; Jit thread pool: JIT compiling java.lang.Object q91.f(java.lang.Object, java. 5.1; Jit thread pool: Compiling 18.8; Jit thread pool: JIT compiling java.lang.Object eo4.invoke(java.lang.Object,  19.0
  FRAME cpu 305.0 ms (wall 305.0) at +5126 ms | Choreographer#doFrame
      cpu  303.2 / wall  303.2 ms  d1  traversal
        cpu  303.1 / wall  303.1 ms  d2  draw
          cpu   18.8 / wall   18.8 ms  d3  Record View#draw()
            cpu   17.6 / wall   17.6 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 284.4, AndroidOwner:draw 17.6, AndroidOwner:measureAndLayout 0.9, Choreographer#doFrame 0.7
      other app threads meanwhile: Jit thread pool: Compiling 4.1; Jit thread pool: JIT compiling void ij8.c(fh3, float, long, float, float, at6 20.9
  FRAME cpu 294.2 ms (wall 294.2) at +2901 ms | Choreographer#doFrame
      cpu  288.8 / wall  288.8 ms  d1  traversal
        cpu  287.5 / wall  287.5 ms  d2  draw
      self CPU by slice (ms): draw 287.3, Choreographer#doFrame 4.0, traversal 1.3
      other app threads meanwhile: Jit thread pool: Compiling 119.3; Jit thread pool: JIT compiling void b88.e(l34, yi2, b94, boolean, cl2, int) 120.8
  FRAME cpu 292.7 ms (wall 292.7) at +4370 ms | Choreographer#doFrame
      cpu  289.2 / wall  289.2 ms  d1  traversal
        cpu  288.6 / wall  288.6 ms  d2  draw
      self CPU by slice (ms): draw 288.5, input 1.9, Choreographer#doFrame 0.9, traversal 0.6
  FRAME cpu 289.7 ms (wall 289.7) at +3574 ms | Choreographer#doFrame
      cpu  289.5 / wall  289.5 ms  d1  traversal
        cpu  289.4 / wall  289.4 ms  d2  draw
      self CPU by slice (ms): draw 289.3
SP my-wallet-new: CPU samples by thread — main 11%, RenderThread 82%, other threads 7%
  main: read_hpet 4.1%; _raw_spin_unlock_irq 1.5%; [vdso][+bbf] 0.8%; _raw_spin_unlock_irqrestore 0.4%; [vdso][+cf5] 0.1%; __bpf_prog_run 0.1%; __do_page_fault 0.1%; am4.e 0.1%; android.graphics.Path.nIsRect [DEDUPED] 0.1%; android::android_os_Trace_nativeAsyncTraceBegin(_JNIEnv*, _jclass*, long, _jstring*, int) 0.1%
  RenderThread: transfer_max_buffers 58.5%; preempt_schedule_irq 6.4%; _raw_spin_unlock_irq 3.0%; _raw_spin_unlock_irqrestore 2.3%; [vdso][+bbf] 1.7%; get_user_pages_fast 1.4%; __softirqentry_text_start 1.0%; put_page 0.8%; read_hpet 0.8%; __bpf_prog_run 0.4%
G42 my-tabs [new rp] valid: frames 28, janky 96.4% | total P50/P90/P95/P99 150/500/700/800 ms | GPU P50/P90 -/- | UI thread (last 28) P50/P90/P99 195.4/334.7/599.4 ms, >16.7 75%, >32 75% | main-thread work P50/P90 7.5/64.2 (layout P90 0.4) | RenderThread P50/P90 63.9/217.6 ms | slow UI 20, slow draw 23
FS my-tabs-new: frames=28 | UI thread as JankStats (vsync→sync done): >32ms 21, >80ms 20, max 599 | total: >32ms 26, >80ms 25, max 828
  FRAME ui=599 total=608 ms at +269 ms flags=0 [delay 45.6 input 0.1 anim 4.8 layout 0.1 draw 2.5 | rt 38.6]
  FRAME ui=552 total=828 ms at +327 ms flags=0 [delay 524.9 input 11.2 anim 4.3 layout 0.1 draw 0.5 | rt 277.2]
  FRAME ui=465 total=470 ms at +3080 ms flags=0 [delay 218.4 input 0.1 anim 20.1 layout 0.1 draw 53.7 | rt 38.5]
  FRAME ui=335 total=530 ms at +1776 ms flags=0 [delay 302.8 input 0.1 anim 0.9 layout 0.1 draw 1.1 | rt 199.5]
  FRAME ui=314 total=349 ms at +1757 ms flags=0 [delay 17.8 input 0.1 anim 3.4 layout 0.2 draw 3.5 | rt 34.9]
  FRAME ui=290 total=338 ms at +868 ms flags=0 [delay 11.2 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 47.7]
  FRAME ui=262 total=776 ms at +50 ms flags=0 [delay 208.8 input 0.4 anim 14.1 layout 0.1 draw 2.3 | rt 516.6]
  FRAME ui=254 total=391 ms at +3307 ms flags=0 [delay 228.3 input 0.1 anim 6.6 layout 0.1 draw 3.0 | rt 147.2]
   (atrace 9.0 s, pid 9773, 946 main-thread slices, no thread states; offset assumed 0)
TR my-tabs-new (atrace): doFrame n=29; main-thread CPU per frame: >16ms 20, >32ms 17, >80ms 10, max 535.6 (wall max 536, mostly waiting for the RenderThread: DrawFrame max 519); outside frames: max 1.8 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 535.6 ms (wall 535.6) at +3077 ms | Choreographer#doFrame
      cpu  530.6 / wall  530.6 ms  d1  traversal
        cpu  530.5 / wall  530.5 ms  d2  draw
      self CPU by slice (ms): draw 528.1, Compose:applyChanges 1.8, AndroidOwner:draw 1.7, Choreographer#doFrame 1.0, Compose:recompose 0.9, AndroidOwner:measureAndLayout 0.6
  FRAME cpu 303.9 ms (wall 303.9) at +4538 ms | Choreographer#doFrame
      cpu  300.2 / wall  300.2 ms  d1  traversal
        cpu  300.2 / wall  300.2 ms  d2  draw
      self CPU by slice (ms): draw 296.7, AndroidOwner:measureAndLayout 2.3, Choreographer#doFrame 2.2, AndroidOwner:draw 1.1
  FRAME cpu 284.5 ms (wall 284.5) at +3642 ms | Choreographer#doFrame
      cpu  281.7 / wall  281.7 ms  d1  traversal
        cpu  281.6 / wall  281.6 ms  d2  draw
      self CPU by slice (ms): draw 281.5, Choreographer#doFrame 2.7
  FRAME cpu 229.2 ms (wall 229.2) at +4273 ms | Choreographer#doFrame
      cpu  228.0 / wall  228.0 ms  d1  traversal
        cpu  227.9 / wall  227.9 ms  d2  draw
      self CPU by slice (ms): draw 225.1, Record View#draw() 2.4
  FRAME cpu 227.7 ms (wall 227.7) at +5829 ms | Choreographer#doFrame
      cpu   62.5 / wall   62.5 ms  d1  animation
        cpu   62.0 / wall   62.0 ms  d2  Recomposer:recompose
          cpu   60.4 / wall   60.4 ms  d3  Compose:recompose
      cpu  164.9 / wall  164.9 ms  d1  traversal
        cpu  164.9 / wall  164.9 ms  d2  draw
      self CPU by slice (ms): draw 163.5, Compose:recompose 60.9, AndroidOwner:measureAndLayout 0.9, Recomposer:recompose 0.5
SP my-tabs-new: CPU samples by thread — main 20%, RenderThread 79%, other threads 1%
  main: read_hpet 6.0%; _raw_spin_unlock_irq 2.2%; [vdso][+bbf] 1.3%; exit_to_usermode_loop 1.0%; _raw_spin_unlock_irqrestore 0.8%; preempt_schedule_irq 0.8%; handle_mm_fault 0.3%; java.text.ParsePosition.getErrorIndex [DEDUPED] 0.3%; __bpf_prog_run 0.2%; __lru_cache_add 0.2%
  RenderThread: transfer_max_buffers 54.2%; preempt_schedule_irq 6.0%; _raw_spin_unlock_irq 4.7%; read_hpet 3.0%; get_user_pages_fast 1.5%; _raw_spin_unlock_irqrestore 1.3%; [vdso][+bbf] 1.2%; put_page 0.7%; __softirqentry_text_start 0.3%; goldfish_pipe_read_write 0.3%
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
## w42b_28 — idle „Моето“ [new]
IDLE my-today [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-reading [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-profile [new]: 0 frames in 8 s without input (no continuous redraw)
## w42b_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2350 ms
(appfront38: not yet — fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity)
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42b_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42b_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42b_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
AT my-wallet [base] swipe start (918,684): View[] > View[] > View[c] > View[] > Button[]
G42 my-wallet [base r1] valid: frames 31, janky 96.8% | total P50/P90/P95/P99 200/450/550/600 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 250.9/376.7/541.0 ms, >16.7 90%, >32 87% | main-thread work P50/P90 1.3/6.5 (layout P90 0.1) | RenderThread P50/P90 164.3/251.2 ms | slow UI 16, slow draw 29
G42 my-wallet [base r2] valid: frames 19, janky 89.5% | total P50/P90/P95/P99 200/650/700/700 ms | GPU P50/P90 -/- | UI thread (last 19) P50/P90/P99 277.8/382.3/450.7 ms, >16.7 79%, >32 79% | main-thread work P50/P90 0.8/2.2 (layout P90 0.1) | RenderThread P50/P90 159.5/311.9 ms | slow UI 8, slow draw 17
G42 my-wallet [base r3] valid: frames 16, janky 87.5% | total P50/P90/P95/P99 350/900/1000/1000 ms | GPU P50/P90 -/- | UI thread (last 16) P50/P90/P99 391.8/523.3/537.0 ms, >16.7 75%, >32 75% | main-thread work P50/P90 1.0/4.7 (layout P90 0.1) | RenderThread P50/P90 282.6/510.1 ms | slow UI 6, slow draw 14
G42 my-wallet [base rp] valid: frames 23, janky 95.7% | total P50/P90/P95/P99 400/450/500/650 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 259.4/319.9/621.6 ms, >16.7 91%, >32 91% | main-thread work P50/P90 3.4/45.0 (layout P90 0.2) | RenderThread P50/P90 71.6/243.2 ms | slow UI 16, slow draw 22
FS my-wallet-base: frames=23 | UI thread as JankStats (vsync→sync done): >32ms 21, >80ms 21, max 622 | total: >32ms 22, >80ms 22, max 682
  FRAME ui=622 total=682 ms at +50 ms flags=0 [delay 384.5 input 20.9 anim 107.9 layout 0.2 draw 107.1 | rt 60.3]
  FRAME ui=393 total=444 ms at +33 ms flags=0 [delay 6.4 input 1.7 anim 0.3 layout 0.1 draw 0.1 | rt 52.1]
  FRAME ui=320 total=546 ms at +2373 ms flags=0 [delay 250.1 input 0.1 anim 0.6 layout 0.1 draw 0.1 | rt 226.1]
  FRAME ui=289 total=532 ms at +444 ms flags=0 [delay 228.3 input 0.1 anim 49.5 layout 0.1 draw 1.9 | rt 243.2]
  FRAME ui=289 total=478 ms at +744 ms flags=0 [delay 234.0 input 0.1 anim 1.0 layout 0.1 draw 2.2 | rt 189.1]
  FRAME ui=287 total=493 ms at +1824 ms flags=0 [delay 250.4 input 0.1 anim 5.7 layout 0.1 draw 1.3 | rt 206.7]
  FRAME ui=287 total=353 ms at +2338 ms flags=0 [delay 30.1 input 0.1 anim 9.2 layout 0.1 draw 1.1 | rt 71.6]
  FRAME ui=284 total=330 ms at +2639 ms flags=0 [delay 57.1 input 0.1 anim 0.7 layout 3.2 draw 0.4 | rt 48.1]
   (atrace 7.5 s, pid 19411, 597 main-thread slices, no thread states; offset assumed 0)
TR my-wallet-base (atrace): doFrame n=25; main-thread CPU per frame: >16ms 21, >32ms 20, >80ms 11, max 394.4 (wall max 394, mostly waiting for the RenderThread: DrawFrame max 406); outside frames: max 0.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 394.4 ms (wall 394.4) at +2727 ms | Choreographer#doFrame
      cpu  391.5 / wall  391.5 ms  d1  traversal
        cpu  385.0 / wall  385.0 ms  d2  draw
      self CPU by slice (ms): draw 384.9, traversal 6.5, input 1.3, Choreographer#doFrame 0.9
  FRAME cpu 263.1 ms (wall 263.1) at +4498 ms | Choreographer#doFrame
      cpu  257.7 / wall  257.7 ms  d1  traversal
        cpu  257.6 / wall  257.6 ms  d2  draw
      self CPU by slice (ms): draw 257.1, animation 4.5, AndroidOwner:draw 0.5
  FRAME cpu 252.4 ms (wall 252.4) at +5056 ms | Choreographer#doFrame
      cpu    9.2 / wall    9.2 ms  d1  animation
        cpu    8.4 / wall    8.4 ms  d2  Recomposer:recompose
      cpu  242.9 / wall  242.9 ms  d1  traversal
        cpu  242.9 / wall  242.9 ms  d2  draw
      self CPU by slice (ms): draw 242.3, Compose:applyChanges 7.4, animation 0.5
  FRAME cpu 244.4 ms (wall 244.4) at +3421 ms | Choreographer#doFrame
      cpu   19.3 / wall   19.3 ms  d1  animation
        cpu   10.1 / wall   10.1 ms  d2  Recomposer:animation
        cpu    9.1 / wall    9.1 ms  d2  Recomposer:recompose
      cpu  224.0 / wall  224.0 ms  d1  traversal
        cpu  223.9 / wall  223.9 ms  d2  draw
      self CPU by slice (ms): draw 216.8, Recomposer:animation 10.1, Recomposer:recompose 4.7, Compose:recompose 4.2, Record View#draw() 2.7, AndroidOwner:measureAndLayout 1.8, AndroidOwner:draw 1.7, Choreographer#doFrame 1.1
      other app threads meanwhile: Profile Saver: bool art::ProfileCompilationInfo::Save(const std::string &,  33.5
  FRAME cpu 237.2 ms (wall 237.2) at +3122 ms | Choreographer#doFrame
      cpu   20.4 / wall   20.4 ms  d1  input
      cpu  107.4 / wall  107.4 ms  d1  animation
        cpu  105.3 / wall  105.3 ms  d2  Recomposer:recompose
          cpu   47.2 / wall   47.2 ms  d3  Compose:recompose
          cpu   44.0 / wall   44.0 ms  d3  Compose:applyChanges
          cpu   11.7 / wall   11.7 ms  d3  Compose:onForgotten
      cpu  108.3 / wall  108.3 ms  d1  traversal
        cpu  108.1 / wall  108.1 ms  d2  draw
          cpu  107.1 / wall  107.1 ms  d3  Record View#draw()
            cpu   99.9 / wall   99.9 ms  d4  AndroidOwner:measureAndLayout
              cpu    9.5 / wall    9.5 ms  d5  Lock contention on Region lock (owner tid: 19422)
      self CPU by slice (ms): Compose:recompose 60.4, Compose:applyChanges 44.3, AndroidOwner:measureAndLayout 35.5, input 19.8, TextStringSimpleNode::measure 19.4, Compose:onForgotten 11.7, TextLayout:initLayout 11.6, Lock contention on Region lock (owner tid: 19422) 9.5
      other app threads meanwhile: Jit thread pool: GarbageCollectCache 36.0; Jit thread pool: Compiling 49.8; Jit thread pool: JIT compiling java.lang.Object q02.j(java.lang.Object) 50.0; Jit thread pool: Compiling 24.3; Jit thread pool: JIT compiling java.lang.Object qd5.j(java.lang.Object) 24.6; Jit thread pool: Compiling 4.9
SP my-wallet-base: CPU samples by thread — main 16%, RenderThread 76%, other threads 8%
  main: _raw_spin_unlock_irq 3.4%; read_hpet 3.0%; [vdso][+bbf] 1.3%; _raw_spin_unlock_irqrestore 0.8%; mutex_spin_on_owner.isra.5 0.4%; art::DoGetCalleeSaveMethodCaller(art::ArtMethod*, unsigned long, bool) (.llvm.1130003550) 0.3%; art::JniMethodStart(art::Thread*) 0.3%; memcpy 0.3%; preempt_schedule_irq 0.3%; QuickToInterpreterBridge 0.1%
  RenderThread: transfer_max_buffers 55.3%; preempt_schedule_irq 3.6%; get_user_pages_fast 3.2%; _raw_spin_unlock_irq 2.4%; [vdso][+bbf] 1.8%; _raw_spin_unlock_irqrestore 1.3%; put_page 1.1%; read_hpet 1.0%; __softirqentry_text_start 0.6%; __bpf_prog_run 0.3%
## w42b_28 — idle „Моето“ [base]
IDLE my-today [base]: 0 frames in 8 s without input (no continuous redraw)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-wallet | new | 3/3 | 28 (20–31) | 93 (90–97) | 200 (200–350) | 650 (550–700) | 750 (650–800) | 388 (360–410) | 86 (80–90) | 1.3 (0.9–1.4) | 11 (4.8–14) | 0.2 (0.1–0.3) | 324 (295–384)
my-tabs | new | 3/3 | 26 (20–31) | 92 (85–94) | 200 (150–250) | 500 (450–600) | 600 (550–750) | 332 (312–348) | 83 (65–93) | 4.0 (3.8–5.1) | 35 (26–41) | 0.1 (0.1–0.2) | 288 (226–294)
my-carousel | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
my-wallet | base | 3/3 | 19 (16–31) | 89 (88–97) | 200 (200–350) | 650 (450–900) | 700 (600–1000) | 382 (377–523) | 79 (75–90) | 1.0 (0.8–1.3) | 4.7 (2.2–6.5) | 0.1 (0.1–0.1) | 312 (251–510)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42b_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42b_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1432 мс, последен 1463 мс | Пълно показване: медиана 1905 мс, последно 1862 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1432 мс, последен 1463 мс" text="Пълно показване: медиана 1905 мс, последно 1862 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['5948', '7556', '7735', '8122', '8295', '9642', '9773', '17364', '18364', '18528', '19100', '19295', '19411']): 633 in 126 groups
      15  E/eglCodecCommon: glUtilsParamSize: unknow param #
      15  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      13  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      13  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       8  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       8  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5948', '7556', '7735', '8122', '8295', '9642', '9773', '17364', '18364', '18528', '19100', '19295', '19411']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 24
   skipped-frames events=24 max=55 total=895
== Davey: 45
   davey events=45 max=1059ms median=777ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42b_36x

```
part w42b_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
## w42b_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5294 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Ако върнеш времето назад」)
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「налична  ·  2015 · книга · за възрастни」)
  (want42 5: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
AT my-wallet [new] swipe start (918,749): View[] > View[] > View[c] > View[] > Button[]
G42 my-wallet [new r1] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 600/750/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 18) P50/P90/P99 416.7/499.9/628.6 ms, >16.7 89%, >32 83% | main-thread work P50/P90 0.6/1.2 (layout P90 0.0) | RenderThread P50/P90 391.0/469.1 ms | slow UI 7, slow draw 18
G42 my-tabs [new r1] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 750/1150/1450/1450 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 566.5/807.1/991.6 ms, >16.7 89%, >32 89% | main-thread work P50/P90 2.0/17.7 (layout P90 0.0) | RenderThread P50/P90 510.3/553.8 ms | slow UI 13, slow draw 20
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
G42 my-wallet [new r2] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 750/850/950/950 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 556.0/609.2/639.3 ms, >16.7 92%, >32 83% | main-thread work P50/P90 0.4/0.8 (layout P90 0.0) | RenderThread P50/P90 550.6/575.9 ms | slow UI 5, slow draw 12
G42 my-tabs [new r2] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 800/1000/1050/1050 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 557.1/718.1/961.7 ms, >16.7 95%, >32 95% | main-thread work P50/P90 1.7/10.1 (layout P90 0.0) | RenderThread P50/P90 518.8/688.4 ms | slow UI 12, slow draw 20
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
G42 my-wallet [new r3] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 700/850/900/900 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 483.7/609.9/727.2 ms, >16.7 89%, >32 89% | main-thread work P50/P90 1.1/2.6 (layout P90 0.0) | RenderThread P50/P90 465.2/569.7 ms | slow UI 10, slow draw 18
G42 my-tabs [new r3] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 700/1050/1200/1200 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 521.5/693.9/854.8 ms, >16.7 95%, >32 95% | main-thread work P50/P90 1.1/9.8 (layout P90 0.0) | RenderThread P50/P90 482.1/652.5 ms | slow UI 12, slow draw 20
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
G42 my-wallet [new rp] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 650/1000/1250/1250 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 510.6/666.1/1057.7 ms, >16.7 88%, >32 88% | main-thread work P50/P90 1.6/6.2 (layout P90 0.0) | RenderThread P50/P90 437.0/617.0 ms | slow UI 10, slow draw 17
FS my-wallet-new: frames=17 | UI thread as JankStats (vsync→sync done): >32ms 15, >80ms 15, max 1058 | total: >32ms 17, >80ms 17, max 1401
  FRAME ui=1058 total=1401 ms at +2117 ms flags=0 [delay 360.0 input 5.5 anim 14.7 layout 0.0 draw 31.2 | rt 343.6]
  FRAME ui=705 total=1291 ms at +2483 ms flags=0 [delay 695.4 input 0.0 anim 1.9 layout 0.0 draw 0.9 | rt 585.9]
  FRAME ui=666 total=1060 ms at +3200 ms flags=0 [delay 391.0 input 0.0 anim 0.5 layout 0.0 draw 1.8 | rt 393.6]
  FRAME ui=618 total=1184 ms at +917 ms flags=0 [delay 309.7 input 0.0 anim 0.4 layout 0.0 draw 0.0 | rt 566.8]
  FRAME ui=579 total=1196 ms at +617 ms flags=0 [delay 292.0 input 0.0 anim 0.5 layout 0.0 draw 0.0 | rt 617.0]
  FRAME ui=548 total=1074 ms at +50 ms flags=0 [delay 507.1 input 5.9 anim 0.2 layout 0.0 draw 0.0 | rt 525.6]
  FRAME ui=527 total=1156 ms at +1950 ms flags=0 [delay 155.9 input 4.2 anim 0.2 layout 0.0 draw 0.0 | rt 630.3]
  FRAME ui=522 total=843 ms at +3883 ms flags=0 [delay 252.7 input 0.0 anim 0.5 layout 0.0 draw 0.6 | rt 321.8]
   (trace 9.6 s, pid 8948, 688 main-thread slices / 181 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-wallet-new (perfetto): doFrame n=40; main-thread CPU per frame: >16ms 2, >32ms 0, >80ms 0, max 21.1 (wall max 699, mostly waiting for the RenderThread: DrawFrame max 525); outside frames: max 1.2 ms CPU
  FRAME cpu 21.1 ms (wall 698.7) at +5977 ms | Choreographer#doFrame 97365
      main thread states (ms): S 646.3 Running 21.1 R+ 20.7 R 10.6
      cpu   21.0 / wall  698.5 ms  d1  Choreographer#doFrame - resynced to 97380 in 23,6ms
        cpu    5.6 / wall   14.7 ms  d2  animation
          cpu    5.1 / wall   14.1 ms  d3  Recomposer:recompose
            cpu    3.3 / wall    8.0 ms  d4  Compose:recompose
            cpu    1.0 / wall    1.0 ms  d4  Compose:applyChanges
        cpu   14.6 / wall  678.3 ms  d2  traversal
          cpu   14.5 / wall  678.0 ms  d3  draw-VRI[MainActivity]
            cpu   14.4 / wall   31.2 ms  d4  Record View#draw()
              cpu   11.8 / wall   28.5 ms  d5  AndroidOwner:measureAndLayout
              cpu    2.5 / wall    2.5 ms  d5  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 5.5, AndroidOwner:measureAndLayout 4.1, AndroidOwner:draw 2.5, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.3, TextLayout:initLayout 0.8, TextAnnotatedStringNode:measure 0.6
      other app threads meanwhile: HeapTaskDaemon: Background concurrent mark compact GC 247.0; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 238.6
  FRAME cpu 21.0 ms (wall 698.5) at +5977 ms | Choreographer#doFrame - resynced to 97380 in 23,6ms | inside: Choreographer#doFrame 97365
      main thread states (ms): S 646.3 Running 21.0 R+ 20.6 R 10.6
      cpu    5.6 / wall   14.7 ms  d1  animation
        cpu    5.1 / wall   14.1 ms  d2  Recomposer:recompose
          cpu    3.3 / wall    8.0 ms  d3  Compose:recompose
          cpu    1.0 / wall    1.0 ms  d3  Compose:applyChanges
      cpu   14.6 / wall  678.3 ms  d1  traversal
        cpu   14.5 / wall  678.0 ms  d2  draw-VRI[MainActivity]
          cpu   14.4 / wall   31.2 ms  d3  Record View#draw()
            cpu   11.8 / wall   28.5 ms  d4  AndroidOwner:measureAndLayout
            cpu    2.5 / wall    2.5 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 5.5, AndroidOwner:measureAndLayout 4.1, AndroidOwner:draw 2.5, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.3, TextLayout:initLayout 0.8, TextAnnotatedStringNode:measure 0.6
      other app threads meanwhile: HeapTaskDaemon: Background concurrent mark compact GC 247.0; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 238.6
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 705/cpu 23, ui 1058/cpu 21, ui 666/cpu 3, ui 401/cpu 2, ui 486/cpu 2, ui 522/cpu 1, ui 397/cpu 1, ui 548/cpu 1
SP my-wallet-new: CPU samples by thread — main 1%, RenderThread 98%, other threads 1%
  main: finish_task_switch 0.2%; @plt 0.1%; NterpDoPackedSwitch 0.1%; NterpGetShorty 0.1%; __skb_datagram_iter 0.1%; android::android_view_RenderNode_setLeftTopRightBottom(long, int, int, int, int) (.__uniq.31730832241668682168 0.1%; art::ResolveFieldWithAccessChecks(art::Thread*, art::ClassLinker*, unsigned short, art::ArtMethod*, bool, bool 0.1%; blit_aaa_trapezoid_row(AdditiveBlitter*, int, int, int, int, int, int, int, unsigned char, unsigned char*, boo 0.1%; cf.doFrame 0.1%; cl2.n 0.1%
  RenderThread: goldfish_pipe_read_write 75.7%; internal_get_user_pages_fast 8.2%; preempt_schedule_irq 6.0%; unpin_user_pages 2.7%; finish_task_switch 1.0%; mod_node_page_state 0.8%; read 0.3%; __fget_files 0.2%; syscall_enter_from_user_mode 0.2%; vfs_read 0.2%
G42 my-tabs [new rp] valid: frames 23, janky 95.7% | total P50/P90/P95/P99 400/950/1000/1000 ms | GPU P50/P90 4950/4950 | UI thread (last 22) P50/P90/P99 303.4/706.9/854.5 ms, >16.7 95%, >32 95% | main-thread work P50/P90 3.3/23.8 (layout P90 0.1) | RenderThread P50/P90 312.9/638.6 ms | slow UI 15, slow draw 22
FS my-tabs-new: frames=22 | UI thread as JankStats (vsync→sync done): >32ms 21, >80ms 20, max 855 | total: >32ms 22, >80ms 22, max 1434
  FRAME ui=854 total=1420 ms at +517 ms flags=0 [delay 431.5 input 0.0 anim 0.4 layout 0.0 draw 0.2 | rt 565.6]
  FRAME ui=802 total=1199 ms at +950 ms flags=0 [delay 423.7 input 0.0 anim 0.0 layout 0.0 draw 0.4 | rt 397.5]
  FRAME ui=707 total=1020 ms at +2383 ms flags=0 [delay 297.1 input 0.0 anim 0.9 layout 0.0 draw 0.5 | rt 312.9]
  FRAME ui=698 total=1434 ms at +250 ms flags=0 [delay 265.6 input 0.0 anim 3.2 layout 0.0 draw 1.9 | rt 736.9]
  FRAME ui=651 total=792 ms at +3550 ms flags=0 [delay 248.6 input 0.0 anim 6.5 layout 0.0 draw 21.9 | rt 143.2]
  FRAME ui=485 total=628 ms at +3800 ms flags=0 [delay 402.4 input 0.0 anim 1.8 layout 0.0 draw 12.1 | rt 143.3]
  FRAME ui=478 total=1261 ms at +33 ms flags=0 [delay 215.2 input 0.0 anim 7.3 layout 0.0 draw 2.3 | rt 783.8]
  FRAME ui=447 total=810 ms at +1783 ms flags=0 [delay 428.7 input 0.0 anim 0.9 layout 0.0 draw 0.9 | rt 362.4]
   (trace 10.4 s, pid 8948, 1235 main-thread slices / 166 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-tabs-new (perfetto): doFrame n=43; main-thread CPU per frame: >16ms 3, >32ms 0, >80ms 0, max 25.1 (wall max 432, mostly waiting for the RenderThread: DrawFrame max 436); outside frames: max 3.4 ms CPU
  FRAME cpu 25.1 ms (wall 228.1) at +3492 ms | Choreographer#doFrame 98707
      main thread states (ms): S 201.1 Running 25.1 R 1.8
      cpu    6.0 / wall    6.7 ms  d1  animation
        cpu    5.8 / wall    6.4 ms  d2  Recomposer:recompose
          cpu    4.4 / wall    5.0 ms  d3  Compose:recompose
          cpu    1.1 / wall    1.1 ms  d3  Compose:applyChanges
      cpu   19.1 / wall  221.5 ms  d1  traversal
        cpu   19.1 / wall  221.4 ms  d2  draw-VRI[MainActivity]
          cpu   19.0 / wall   20.0 ms  d3  Record View#draw()
            cpu   14.3 / wall   14.9 ms  d4  AndroidOwner:measureAndLayout
            cpu    4.6 / wall    5.0 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 6.8, AndroidOwner:measureAndLayout 5.0, AndroidOwner:draw 4.3, TextStringSimpleNode::measure 3.1, Constructing StaticLayout 2.2, Compose:applyChanges 2.0, TextLayout:initLayout 0.8
      other app threads meanwhile: RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 164.0
  FRAME cpu 21.5 ms (wall 405.5) at +7270 ms | Choreographer#doFrame 98965
      main thread states (ms): S 372.9 Running 21.5 R 10.8 R+ 0.2
      cpu   21.4 / wall  401.3 ms  d1  Choreographer#doFrame - resynced to 98973 in 22,2ms
        cpu    1.8 / wall    6.5 ms  d2  animation
          cpu    1.3 / wall    5.9 ms  d3  Recomposer:recompose
        cpu   19.6 / wall  394.8 ms  d2  traversal
          cpu   19.5 / wall  394.8 ms  d3  draw-VRI[MainActivity]
            cpu   19.5 / wall   21.9 ms  d4  Record View#draw()
              cpu   17.3 / wall   19.7 ms  d5  AndroidOwner:measureAndLayout
                cpu    3.4 / wall    4.5 ms  d6  Compose:recompose
                cpu    1.2 / wall    1.2 ms  d6  Compose:applyChanges
              cpu    2.1 / wall    2.2 ms  d5  AndroidOwner:draw
      self CPU by slice (ms): AndroidOwner:measureAndLayout 5.9, Compose:recompose 4.7, TextStringSimpleNode::measure 2.8, AndroidOwner:draw 2.1, Constructing StaticLayout 2.1, Compose:applyChanges 1.6, TextLayout:initLayout 0.6
      other app threads meanwhile: HeapTaskDaemon: Background concurrent mark compact GC 55.9; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 167.8
  FRAME cpu 21.4 ms (wall 401.3) at +7274 ms | Choreographer#doFrame - resynced to 98973 in 22,2ms | inside: Choreographer#doFrame 98965
      main thread states (ms): S 372.7 Running 21.4 R 7.0 R+ 0.2
      cpu    1.8 / wall    6.5 ms  d1  animation
        cpu    1.3 / wall    5.9 ms  d2  Recomposer:recompose
      cpu   19.6 / wall  394.8 ms  d1  traversal
        cpu   19.5 / wall  394.8 ms  d2  draw-VRI[MainActivity]
          cpu   19.5 / wall   21.9 ms  d3  Record View#draw()
            cpu   17.3 / wall   19.7 ms  d4  AndroidOwner:measureAndLayout
              cpu    3.4 / wall    4.5 ms  d5  Compose:recompose
              cpu    1.2 / wall    1.2 ms  d5  Compose:applyChanges
            cpu    2.1 / wall    2.2 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): AndroidOwner:measureAndLayout 5.9, Compose:recompose 4.7, TextStringSimpleNode::measure 2.8, AndroidOwner:draw 2.1, Constructing StaticLayout 2.1, Compose:applyChanges 1.6, TextLayout:initLayout 0.6
      other app threads meanwhile: HeapTaskDaemon: Background concurrent mark compact GC 55.9; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 167.8
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 485/cpu 25, ui 228/cpu 25, ui 651/cpu 22, ui 478/cpu 16, ui 185/cpu 10, ui 698/cpu 9, ui 382/cpu 9, ui 447/cpu 9
SP my-tabs-new: CPU samples by thread — main 3%, RenderThread 96%, other threads 1%
  main: exit_to_user_mode_loop 0.1%; wn5.d 0.1%; SkRuntimeEffect::makeShader(sk_sp<SkData const>, SkSpan<SkRuntimeEffect::ChildPtr const>, SkMatrix const*) con 0.1%; SkSL::Lexer::next() 0.1%; SkSL::SymbolTable::instantiateSymbolRef(SkSL::Context const&, std::__1::basic_string_view<char, std::__1::char 0.1%; [DEDUPED] 0.1%; [DEDUPED] ?.<init> 0.1%; a21.c 0.1%; ab4.c 0.1%; android.os.MessageQueue.removeMessagesLegacy 0.1%
  RenderThread: goldfish_pipe_read_write 74.8%; internal_get_user_pages_fast 7.6%; preempt_schedule_irq 4.8%; unpin_user_pages 2.7%; mod_node_page_state 1.1%; finish_task_switch 0.6%; read 0.3%; vfs_read 0.2%; __seccomp_filter 0.2%; _raw_spin_unlock_irqrestore 0.2%
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 1)
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []; texts with чета/прочета: ; rows: ) (attempt 2)
## w42b_36x — idle „Моето“ [new]
IDLE my-today [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-reading [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-profile [new]: 0 frames in 8 s without input (no continuous redraw)
## w42b_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3400 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42b_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42b_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42b_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
AT my-wallet [base] swipe start (918,749): View[] > View[] > View[c] > View[] > Button[]
G42 my-wallet [base r1] valid: frames 19, janky 94.7% | total P50/P90/P95/P99 600/750/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 423.5/766.0/791.4 ms, >16.7 84%, >32 84% | main-thread work P50/P90 0.4/1.3 (layout P90 0.1) | RenderThread P50/P90 465.4/568.4 ms | slow UI 8, slow draw 18
G42 my-wallet [base r2] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 700/850/950/950 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 532.5/631.8/719.9 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.7/3.1 (layout P90 0.0) | RenderThread P50/P90 484.4/580.5 ms | slow UI 8, slow draw 17
G42 my-wallet [base r3] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 700/900/900/900 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 552.5/617.9/684.9 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.5/2.5 (layout P90 0.0) | RenderThread P50/P90 523.8/577.4 ms | slow UI 7, slow draw 17
G42 my-wallet [base rp] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 750/800/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 460.7/562.8/577.3 ms, >16.7 79%, >32 79% | main-thread work P50/P90 0.6/2.9 (layout P90 0.0) | RenderThread P50/P90 502.1/560.1 ms | slow UI 6, slow draw 14
FS my-wallet-base: frames=14 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 11, max 577 | total: >32ms 14, >80ms 14, max 1101
  FRAME ui=577 total=1091 ms at +300 ms flags=0 [delay 270.8 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 513.5]
  FRAME ui=563 total=1101 ms at +583 ms flags=0 [delay 294.4 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 538.6]
  FRAME ui=561 total=1062 ms at +2600 ms flags=0 [delay 316.3 input 0.0 anim 0.7 layout 0.0 draw 0.0 | rt 502.1]
  FRAME ui=545 total=1020 ms at +1767 ms flags=0 [delay 276.5 input 0.7 anim 1.0 layout 0.0 draw 0.0 | rt 475.7]
  FRAME ui=540 total=957 ms at +2917 ms flags=0 [delay 244.1 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 418.0]
  FRAME ui=517 total=1026 ms at +50 ms flags=0 [delay 245.5 input 2.7 anim 0.3 layout 0.0 draw 0.0 | rt 509.0]
  FRAME ui=517 total=1077 ms at +883 ms flags=0 [delay 263.8 input 0.0 anim 2.2 layout 0.0 draw 0.0 | rt 560.1]
  FRAME ui=461 total=1058 ms at +2333 ms flags=0 [delay 250.9 input 0.0 anim 0.4 layout 0.0 draw 0.0 | rt 597.5]
   (trace 8.4 s, pid 17201, 342 main-thread slices / 136 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-wallet-base (perfetto): doFrame n=29; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 1.5 (wall max 332, mostly waiting for the RenderThread: DrawFrame max 366); outside frames: max 2.8 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 517/cpu 2, ui 545/cpu 1, ui 2/cpu 1, ui 540/cpu 1, ui 561/cpu 1, ui 461/cpu 1, ui 2/cpu 1, ui 517/cpu 1
SP my-wallet-base: CPU samples by thread — main 0%, RenderThread 99%, other threads 0%
  main: __errno 0.1%; _raw_spin_unlock 0.1%; _raw_spin_unlock_irqrestore 0.1%; android::elapsedRealtime() 0.1%; art::JValue art::InvokeVirtualOrInterfaceWithVarArgs<_jmethodID*>(art::ScopedObjectAccessAlreadyRunnable const 0.1%; art::jni::SmallLrtAllocator::Allocate(unsigned long, std::__1::basic_string<char, std::__1::char_traits<char>, 0.1%; nterp_op_array_length 0.1%
  RenderThread: goldfish_pipe_read_write 77.5%; internal_get_user_pages_fast 8.8%; preempt_schedule_irq 5.0%; unpin_user_pages 3.3%; mod_node_page_state 1.1%; finish_task_switch 0.7%; read 0.4%; __errno 0.2%; __fget_files 0.2%; QemuPipeStream::commitBufferAndReadFully(unsigned long, void*, unsigned long) 0.1%
## w42b_36x — idle „Моето“ [base]
IDLE my-today [base]: 0 frames in 8 s without input (no continuous redraw)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-wallet | new | 3/3 | 18 (12–18) | 100 (100–100) | 700 (600–750) | 850 (750–850) | 900 (800–950) | 609 (500–610) | 90 (89–92) | 0.6 (0.4–1.1) | 1.2 (0.8–2.6) | 0.0 (0.0–0.0) | 570 (469–576)
my-tabs | new | 3/3 | 20 (20–20) | 100 (100–100) | 750 (700–800) | 1050 (1000–1150) | 1200 (1050–1450) | 718 (694–807) | 95 (90–95) | 1.7 (1.1–2.0) | 10 (9.8–18) | 0.0 (0.0–0.0) | 652 (554–688)
my-carousel | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
my-wallet | base | 3/3 | 17 (17–19) | 100 (95–100) | 700 (600–700) | 850 (750–900) | 900 (800–950) | 632 (618–766) | 88 (84–88) | 0.5 (0.4–0.7) | 2.5 (1.3–3.1) | 0.0 (0.0–0.1) | 577 (568–580)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42b_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42b_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 3159 мс, последен 3428 мс | Пълно показване: медиана 3708 мс, последно 3848 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 3159 мс, последен 3428 мс" text="Пълно показване: медиана 3708 мс, последно 3848 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4397', '6585', '6819', '7233', '7423', '8794', '8948', '15243', '16069', '16253', '16822', '17054', '17201']): 1549 in 173 groups
     283  W/Codec2Client: query -- param skipped: index = #.
     204  W/ColorUtils: expected specified color aspects (#:#:#:#)
      85  W/HWUI: Image decoding logging dropped!
      71  E/MediaCodec: Media Quality Service not found.
      71  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      71  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      14  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      14  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      13  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      10  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       7  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       7  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       7  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4397', '6585', '6819', '7233', '7423', '8794', '8948', '15243', '16069', '16253', '16822', '17054', '17201']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 144
   skipped-frames events=144 max=190 total=6283
== Davey: 1331
   davey events=1331 max=4049ms median=854ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42c_28

```
part w42c_28; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
simpleperf: simpleperf I command.cpp:131] Simpleperf version 1.74f2a594236e
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
## w42c_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2188 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [new r1] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 113/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 114.8/283.4/340.6 ms, >16.7 86%, >32 86% | main-thread work P50/P90 1.8/4.7 (layout P90 0.1) | RenderThread P50/P90 100.4/178.4 ms | slow UI 6, slow draw 10
G42 member-open [new r1]: INVALID — set-up: no member card in the wallet (attempt 1)
G42 member-open [new r1] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 121/250/350/350 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 141.3/249.7/317.4 ms, >16.7 93%, >32 86% | main-thread work P50/P90 3.3/16.9 (layout P90 0.1) | RenderThread P50/P90 33.4/131.9 ms | slow UI 7, slow draw 12
G42 card-open [new r2] valid: frames 16, janky 87.5% | total P50/P90/P95/P99 93/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 15) P50/P90/P99 107.6/252.8/267.6 ms, >16.7 87%, >32 87% | main-thread work P50/P90 1.6/9.6 (layout P90 0.1) | RenderThread P50/P90 25.9/195.5 ms | slow UI 8, slow draw 12
G42 member-open [new r2] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 150/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 15) P50/P90/P99 134.6/262.6/266.3 ms, >16.7 80%, >32 80% | main-thread work P50/P90 1.8/10.3 (layout P90 3.0) | RenderThread P50/P90 65.1/147.1 ms | slow UI 8, slow draw 13
G42 card-open [new r3] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 73/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 15) P50/P90/P99 113.2/235.2/247.8 ms, >16.7 87%, >32 87% | main-thread work P50/P90 1.7/13.8 (layout P90 0.1) | RenderThread P50/P90 27.6/199.6 ms | slow UI 4, slow draw 11
G42 member-open [new r3] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 93/250/350/350 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 102.9/274.3/338.4 ms, >16.7 93%, >32 93% | main-thread work P50/P90 1.5/4.8 (layout P90 0.1) | RenderThread P50/P90 29.6/118.0 ms | slow UI 6, slow draw 11
G42 card-open [new rp] valid: frames 14, janky 92.9% | total P50/P90/P95/P99 105/400/450/450 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 96.9/312.7/330.8 ms, >16.7 86%, >32 71% | main-thread work P50/P90 3.4/20.7 (layout P90 0.2) | RenderThread P50/P90 34.5/173.5 ms | slow UI 6, slow draw 10
FS card-open-new: frames=14 | UI thread as JankStats (vsync→sync done): >32ms 10, >80ms 10, max 331 | total: >32ms 13, >80ms 13, max 504
  FRAME ui=331 total=504 ms at +185 ms flags=0 [delay 297.1 input 0.1 anim 4.3 layout 0.1 draw 21.3 | rt 173.5]
  FRAME ui=313 total=346 ms at +167 ms flags=0 [delay 8.8 input 0.1 anim 0.6 layout 0.1 draw 1.2 | rt 34.5]
  FRAME ui=197 total=298 ms at +529 ms flags=0 [delay 192.7 input 0.1 anim 1.1 layout 0.1 draw 2.3 | rt 101.1]
  FRAME ui=179 total=206 ms at +512 ms flags=0 [delay 7.3 input 0.1 anim 19.1 layout 0.1 draw 1.4 | rt 28.5]
  FRAME ui=154 total=177 ms at +753 ms flags=0 [delay 80.4 input 0.1 anim 0.0 layout 0.1 draw 0.4 | rt 23.1]
  FRAME ui=134 total=434 ms at +44 ms flags=0 [delay 101.1 input 3.4 anim 3.5 layout 0.1 draw 1.2 | rt 305.1]
  FRAME ui=126 total=145 ms at +28 ms flags=0 [delay 7.6 input 0.1 anim 1.5 layout 3.0 draw 8.2 | rt 28.1]
  FRAME ui=97 total=121 ms at +943 ms flags=0 [delay 4.7 input 0.1 anim 0.0 layout 0.1 draw 0.1 | rt 24.5]
   (atrace 7.2 s, pid 8501, 805 main-thread slices, no thread states; offset assumed 0)
TR card-open-new (atrace): doFrame n=212; main-thread CPU per frame: >16ms 11, >32ms 8, >80ms 7, max 305.4 (wall max 305, mostly waiting for the RenderThread: DrawFrame max 306); outside frames: max 1.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 305.4 ms (wall 305.4) at +2773 ms | Choreographer#doFrame
      cpu  304.6 / wall  304.6 ms  d1  traversal
        cpu  304.5 / wall  304.5 ms  d2  draw
      self CPU by slice (ms): draw 303.4, AndroidOwner:measureAndLayout 0.5
  FRAME cpu 175.6 ms (wall 175.6) at +3117 ms | Choreographer#doFrame
      cpu   19.1 / wall   19.1 ms  d1  animation
        cpu   19.0 / wall   19.0 ms  d2  Recomposer:recompose
          cpu   13.2 / wall   13.2 ms  d3  Compose:applyChanges
      cpu  156.4 / wall  156.4 ms  d1  traversal
        cpu  156.3 / wall  156.3 ms  d2  draw
      self CPU by slice (ms): draw 154.9, Compose:applyChanges 13.3, Recomposer:recompose 2.3, Compose:onForgotten 2.2, AndroidOwner:measureAndLayout 0.7, Compose:recompose 0.7, Compose:Composer.dispose 0.6, AndroidOwner:draw 0.5
  FRAME cpu 109.8 ms (wall 109.8) at +2633 ms | Choreographer#doFrame
      cpu  105.3 / wall  105.3 ms  d1  traversal
        cpu  105.2 / wall  105.2 ms  d2  draw
          cpu    5.2 / wall    5.2 ms  d3  Record View#draw()
      self CPU by slice (ms): draw 100.0, Record View#draw() 3.6, Choreographer#doFrame 3.1, AndroidOwner:measureAndLayout 1.3
      other app threads meanwhile: Jit thread pool: JIT compiling void jo8.a(java.lang.String, java.lang.String, 40.7
  FRAME cpu 101.6 ms (wall 101.6) at +3703 ms | Choreographer#doFrame
      cpu  101.1 / wall  101.1 ms  d1  traversal
        cpu  100.7 / wall  100.7 ms  d2  draw
      self CPU by slice (ms): draw 100.5
  FRAME cpu 93.5 ms (wall 93.5) at +3545 ms | Choreographer#doFrame
      cpu   93.3 / wall   93.3 ms  d1  traversal
        cpu   93.2 / wall   93.2 ms  d2  draw
      self CPU by slice (ms): draw 93.1
SP card-open-new: CPU samples by thread — main 34%, RenderThread 61%, other threads 5%
  main: _raw_spin_unlock_irq 8.5%; read_hpet 7.8%; [vdso][+bbf] 6.6%; _raw_spin_unlock_irqrestore 2.3%; exit_to_usermode_loop 0.8%; preempt_schedule_irq 0.8%; ..___tag_value_log.3 0.4%; android.icu.util.Currency.getInstance 0.4%; android.os.MessageQueue.enqueueMessage 0.4%; android::Parcel::errorCheck() const 0.4%
  RenderThread: transfer_max_buffers 39.5%; preempt_schedule_irq 5.4%; _raw_spin_unlock_irq 3.1%; [vdso][+bbf] 2.7%; get_user_pages_fast 2.7%; read_hpet 1.9%; _raw_spin_unlock_irqrestore 1.2%; entry_SYSCALL_64_after_swapgs 0.8%; ChecksumCalculator::writeChecksum(void*, unsigned long) 0.4%; GL2Encoder::s_glPixelStorei(void*, unsigned int, int) 0.4%
G42 member-open [new rp] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 117/300/350/350 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 132.9/193.2/204.0 ms, >16.7 86%, >32 86% | main-thread work P50/P90 4.4/28.7 (layout P90 0.1) | RenderThread P50/P90 34.0/139.4 ms | slow UI 9, slow draw 12
FS member-open-new: frames=14 | UI thread as JankStats (vsync→sync done): >32ms 12, >80ms 11, max 204 | total: >32ms 13, >80ms 13, max 382
  FRAME ui=204 total=343 ms at +244 ms flags=0 [delay 178.7 input 0.1 anim 0.8 layout 0.1 draw 1.2 | rt 139.4]
  FRAME ui=193 total=222 ms at +224 ms flags=0 [delay 11.0 input 0.1 anim 7.0 layout 0.1 draw 18.4 | rt 29.2]
  FRAME ui=190 total=382 ms at +35 ms flags=0 [delay 175.9 input 0.1 anim 9.1 layout 0.1 draw 3.6 | rt 191.7]
  FRAME ui=188 total=206 ms at +18 ms flags=0 [delay 4.3 input 0.1 anim 6.4 layout 0.1 draw 109.1 | rt 18.2]
  FRAME ui=163 total=198 ms at +426 ms flags=0 [delay 23.6 input 1.1 anim 7.0 layout 1.0 draw 4.8 | rt 34.8]
  FRAME ui=159 total=270 ms at +467 ms flags=0 [delay 125.4 input 0.1 anim 0.6 layout 0.1 draw 3.4 | rt 111.9]
  FRAME ui=135 total=255 ms at +791 ms flags=0 [delay 104.1 input 0.1 anim 0.1 layout 0.1 draw 0.2 | rt 128.3]
  FRAME ui=133 total=148 ms at +609 ms flags=0 [delay 19.8 input 0.1 anim 22.4 layout 0.1 draw 6.1 | rt 15.5]
   (atrace 6.1 s, pid 8501, 359 main-thread slices, no thread states; offset assumed 0)
TR member-open-new (atrace): doFrame n=16; main-thread CPU per frame: >16ms 12, >32ms 8, >80ms 6, max 188.1 (wall max 188, mostly waiting for the RenderThread: DrawFrame max 192); outside frames: max 11.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 188.1 ms (wall 188.1) at +2118 ms | Choreographer#doFrame
      cpu    6.4 / wall    6.4 ms  d1  animation
        cpu    5.9 / wall    5.9 ms  d2  Recomposer:recompose
      cpu  180.4 / wall  180.4 ms  d1  traversal
        cpu  180.3 / wall  180.3 ms  d2  draw
          cpu  109.1 / wall  109.1 ms  d3  Record View#draw()
            cpu   95.6 / wall   95.6 ms  d4  AndroidOwner:measureAndLayout
              cpu   15.5 / wall   15.5 ms  d5  Compose:recompose
                cpu    8.1 / wall    8.1 ms  d6  AssetManager::GetBag
              cpu   27.4 / wall   27.4 ms  d5  TextStringSimpleNode::measure
                cpu   27.3 / wall   27.3 ms  d6  TextLayout:initLayout
              cpu    9.2 / wall    9.2 ms  d5  TextStringSimpleNode::measure
                cpu    9.1 / wall    9.1 ms  d6  TextLayout:initLayout
              cpu   14.7 / wall   14.7 ms  d5  TextStringSimpleNode::measure
            cpu   13.3 / wall   13.3 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 71.2, TextLayout:initLayout 37.2, AndroidOwner:measureAndLayout 19.7, TextStringSimpleNode::measure 17.3, AndroidOwner:draw 13.3, Compose:recompose 9.6, AssetManager::GetBag 8.1, Compose:applyChanges 7.9
      other app threads meanwhile: Jit thread pool: Compiling 38.5; Jit thread pool: JIT compiling boolean c66.K0() 76.1
  FRAME cpu 187.7 ms (wall 187.7) at +2331 ms | Choreographer#doFrame
      cpu    6.9 / wall    6.9 ms  d1  animation
        cpu    6.5 / wall    6.5 ms  d2  Recomposer:recompose
      cpu  180.2 / wall  180.2 ms  d1  traversal
        cpu  179.7 / wall  179.7 ms  d2  draw
          cpu   18.4 / wall   18.4 ms  d3  Record View#draw()
            cpu   17.7 / wall   17.7 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 161.3, AndroidOwner:draw 17.7, Compose:recompose 5.4, Compose:applyChanges 0.6, AndroidOwner:measureAndLayout 0.6, Choreographer#doFrame 0.5, traversal 0.5
  FRAME cpu 142.2 ms (wall 142.2) at +2546 ms | Choreographer#doFrame
      cpu    5.9 / wall    5.9 ms  d1  animation
        cpu    5.0 / wall    5.0 ms  d2  Recomposer:recompose
      cpu  132.8 / wall  132.8 ms  d1  traversal
        cpu  132.7 / wall  132.7 ms  d2  draw
          cpu    4.7 / wall    4.7 ms  d3  Record View#draw()
      self CPU by slice (ms): draw 128.1, Compose:applyChanges 3.8, Choreographer#doFrame 3.5, AndroidOwner:measureAndLayout 2.6, Compose:recompose 1.2, TextStringSimpleNode::measure 0.8, Recomposer:animation 0.8, AndroidOwner:draw 0.5
  FRAME cpu 134.4 ms (wall 134.4) at +3031 ms | Choreographer#doFrame
      cpu  132.4 / wall  132.4 ms  d1  traversal
        cpu  131.9 / wall  131.9 ms  d2  draw
      self CPU by slice (ms): draw 131.8, Choreographer#doFrame 1.9, traversal 0.5
  FRAME cpu 114.4 ms (wall 114.4) at +2725 ms | Choreographer#doFrame
      cpu   22.4 / wall   22.4 ms  d1  animation
        cpu   21.9 / wall   21.9 ms  d2  Recomposer:recompose
          cpu   14.8 / wall   14.8 ms  d3  Compose:applyChanges
          cpu    4.3 / wall    4.3 ms  d3  Compose:onForgotten
      cpu   91.8 / wall   91.8 ms  d1  traversal
        cpu   91.8 / wall   91.8 ms  d2  draw
      self CPU by slice (ms): draw 88.8, Compose:applyChanges 14.9, Compose:onForgotten 3.9, AndroidOwner:measureAndLayout 1.6, Recomposer:recompose 1.0, Record View#draw() 1.0, Compose:recompose 0.9, Compose:onRemembered 0.7
      other app threads meanwhile: DefaultDispatch: monitor contention with owner OkHttp https://chyavorec.org/. 4.5
SP member-open-new: CPU samples by thread — main 38%, RenderThread 53%, other threads 10%
  main: _raw_spin_unlock_irq 11.0%; read_hpet 9.0%; [vdso][+bbf] 2.5%; preempt_schedule_irq 2.5%; __softirqentry_text_start 1.6%; exit_to_usermode_loop 0.8%; java.util.ArrayList.remove 0.8%; _raw_spin_unlock_irqrestore 0.4%; ab3.a 0.4%; android.graphics.drawable.RippleDrawable.draw 0.4%
  RenderThread: transfer_max_buffers 32.6%; _raw_spin_unlock_irq 5.3%; read_hpet 4.5%; preempt_schedule_irq 2.5%; get_user_pages_fast 1.6%; _raw_spin_unlock_irqrestore 1.2%; put_page 1.2%; [vdso][+bbf] 0.8%; GrGLAttribArrayState::set(GrGLGpu*, int, GrBuffer const*, GrVertexAttribType, int, unsigned long, int) 0.4%; SkShadowUtils::DrawShadow(SkCanvas*, SkPath const&, SkPoint3 const&, SkPoint3 const&, float, unsigned int, uns 0.4%
## w42c_28 — idle card screens [new] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE card-screen-after-17s [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen-after-17s [new]: 0 frames in 8 s without input (no continuous redraw)
## w42c_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1785 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42c_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [base r1] valid: frames 16, janky 87.5% | total P50/P90/P95/P99 121/200/400/400 ms | GPU P50/P90 -/- | UI thread (last 15) P50/P90/P99 111.1/289.1/305.7 ms, >16.7 80%, >32 67% | main-thread work P50/P90 2.4/20.1 (layout P90 0.2) | RenderThread P50/P90 94.2/130.1 ms | slow UI 6, slow draw 13
G42 member-open [base r1] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 109/300/400/400 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 136.1/223.0/233.4 ms, >16.7 86%, >32 86% | main-thread work P50/P90 1.8/29.4 (layout P90 0.1) | RenderThread P50/P90 68.6/140.8 ms | slow UI 6, slow draw 12
G42 card-open [base r2] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 89/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 16) P50/P90/P99 123.5/182.7/188.8 ms, >16.7 81%, >32 81% | main-thread work P50/P90 4.5/10.0 (layout P90 0.1) | RenderThread P50/P90 72.4/141.5 ms | slow UI 8, slow draw 12
G42 member-open [base r2] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 81/250/350/350 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 114.8/248.6/374.2 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.6/11.8 (layout P90 0.2) | RenderThread P50/P90 26.5/111.2 ms | slow UI 3, slow draw 10
G42 card-open [base r3] valid: frames 16, janky 87.5% | total P50/P90/P95/P99 113/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 15) P50/P90/P99 105.7/275.8/284.0 ms, >16.7 67%, >32 67% | main-thread work P50/P90 3.3/10.2 (layout P90 1.0) | RenderThread P50/P90 29.3/153.0 ms | slow UI 5, slow draw 11
G42 member-open [base r3] valid: frames 15, janky 93.3% | total P50/P90/P95/P99 109/400/400/400 ms | GPU P50/P90 -/- | UI thread (last 14) P50/P90/P99 122.3/283.9/289.4 ms, >16.7 86%, >32 86% | main-thread work P50/P90 1.7/12.0 (layout P90 0.1) | RenderThread P50/P90 29.8/125.1 ms | slow UI 5, slow draw 13
G42 card-open [base rp] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 125/400/400/400 ms | GPU P50/P90 -/- | UI thread (last 15) P50/P90/P99 138.8/286.8/295.5 ms, >16.7 87%, >32 80% | main-thread work P50/P90 5.7/21.3 (layout P90 3.2) | RenderThread P50/P90 40.9/159.2 ms | slow UI 9, slow draw 14
FS card-open-base: frames=15 | UI thread as JankStats (vsync→sync done): >32ms 12, >80ms 12, max 295 | total: >32ms 14, >80ms 14, max 444
  FRAME ui=296 total=318 ms at +301 ms flags=0 [delay 16.6 input 0.1 anim 0.6 layout 0.1 draw 4.9 | rt 33.2]
  FRAME ui=287 total=444 ms at +336 ms flags=0 [delay 250.6 input 0.1 anim 2.9 layout 0.1 draw 3.1 | rt 159.2]
  FRAME ui=258 total=278 ms at +36 ms flags=0 [delay 119.9 input 0.1 anim 21.3 layout 0.1 draw 4.6 | rt 22.7]
  FRAME ui=183 total=289 ms at +635 ms flags=0 [delay 167.3 input 0.1 anim 1.3 layout 0.1 draw 2.4 | rt 107.8]
  FRAME ui=182 total=216 ms at +600 ms flags=0 [delay 24.1 input 0.1 anim 5.4 layout 0.1 draw 0.9 | rt 34.5]
  FRAME ui=163 total=200 ms at +986 ms flags=0 [delay 84.2 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 40.9]
  FRAME ui=155 total=424 ms at +160 ms flags=0 [delay 132.1 input 0.1 anim 6.4 layout 0.1 draw 1.8 | rt 269.6]
  FRAME ui=139 total=238 ms at +828 ms flags=0 [delay 99.6 input 0.1 anim 0.0 layout 3.2 draw 0.2 | rt 102.9]
   (atrace 7.1 s, pid 13860, 781 main-thread slices, no thread states; offset assumed 0)
TR card-open-base (atrace): doFrame n=197; main-thread CPU per frame: >16ms 12, >32ms 10, >80ms 7, max 268.9 (wall max 269, mostly waiting for the RenderThread: DrawFrame max 270); outside frames: max 0.9 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 268.9 ms (wall 268.9) at +2847 ms | Choreographer#doFrame
      cpu  268.1 / wall  268.1 ms  d1  traversal
        cpu  268.1 / wall  268.1 ms  d2  draw
      self CPU by slice (ms): draw 263.2, AndroidOwner:measureAndLayout 4.4
  FRAME cpu 165.1 ms (wall 165.1) at +3153 ms | Choreographer#doFrame
      cpu    5.4 / wall    5.4 ms  d1  animation
        cpu    5.4 / wall    5.4 ms  d2  Recomposer:recompose
      cpu  159.5 / wall  159.5 ms  d1  traversal
        cpu  159.4 / wall  159.4 ms  d2  draw
      self CPU by slice (ms): draw 158.8, Compose:applyChanges 2.3, Compose:onForgotten 1.7, Compose:recompose 0.7
  FRAME cpu 136.0 ms (wall 136.0) at +2685 ms | Choreographer#doFrame
      cpu   21.2 / wall   21.2 ms  d1  animation
        cpu    9.7 / wall    9.7 ms  d2  Recomposer:animation
        cpu   11.3 / wall   11.3 ms  d2  Recomposer:recompose
      cpu  114.5 / wall  114.5 ms  d1  traversal
        cpu  114.5 / wall  114.5 ms  d2  draw
          cpu    4.5 / wall    4.5 ms  d3  Record View#draw()
      self CPU by slice (ms): draw 110.0, Recomposer:animation 9.7, Compose:recompose 4.7, Recomposer:recompose 4.6, AndroidOwner:draw 3.1, Compose:onForgotten 1.2, AndroidOwner:measureAndLayout 0.9
      other app threads meanwhile: Jit thread pool: Compiling 5.9; Jit thread pool: JIT compiling void ma6.<init>(oa6) 6.4
  FRAME cpu 122.3 ms (wall 122.3) at +2549 ms | Choreographer#doFrame
      cpu    3.9 / wall    3.9 ms  d1  animation
      cpu  118.2 / wall  118.2 ms  d1  traversal
        cpu  118.1 / wall  118.1 ms  d2  draw
          cpu   17.2 / wall   17.2 ms  d3  Record View#draw()
            cpu   15.6 / wall   15.6 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): draw 100.9, AndroidOwner:measureAndLayout 7.5, Compose:recompose 6.6, TextStringSimpleNode::measure 2.1, AndroidOwner:draw 1.5, Compose:applyChanges 0.9, TextLayout:initLayout 0.9, Recomposer:recompose 0.7
  FRAME cpu 105.0 ms (wall 105.0) at +3740 ms | Choreographer#doFrame
      cpu  100.5 / wall  100.5 ms  d1  traversal
        cpu  100.4 / wall  100.4 ms  d2  draw
          cpu    4.2 / wall    4.2 ms  d3  Record View#draw()
            cpu    4.0 / wall    4.0 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 96.2, Choreographer#doFrame 4.4, AndroidOwner:draw 4.0
      other app threads meanwhile: DefaultExecutor: Lock contention on a monitor lock (owner tid: 13860) 11.7
SP card-open-base: CPU samples by thread — main 32%, RenderThread 65%, other threads 4%
  main: read_hpet 7.3%; _raw_spin_unlock_irq 7.0%; [vdso][+bbf] 6.0%; __softirqentry_text_start 2.0%; _raw_spin_unlock_irqrestore 1.3%; MterpShouldSwitchInterpreters 0.3%; [vdso][+cf5] 0.3%; android.view.ViewRootImpl.onDescendantInvalidated 0.3%; art::CatchHandlerIterator::Init(art::CodeItemDataAccessor const&, int) 0.3%; artInstanceOfFromCode 0.3%
  RenderThread: transfer_max_buffers 43.5%; _raw_spin_unlock_irq 4.3%; get_user_pages_fast 3.6%; preempt_schedule_irq 3.6%; _raw_spin_unlock_irqrestore 2.0%; read_hpet 2.0%; put_page 1.0%; [vdso][+bbf] 0.7%; CircleOp::fixedFunctionFlags() const 0.3%; GrResourceCache::dumpMemoryStatistics(SkTraceMemoryDump*) const 0.3%
G42 member-open [base rp] valid: frames 14, janky 85.7% | total P50/P90/P95/P99 121/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 126.4/268.9/275.9 ms, >16.7 77%, >32 77% | main-thread work P50/P90 3.1/20.8 (layout P90 0.2) | RenderThread P50/P90 43.1/132.1 ms | slow UI 5, slow draw 10
FS member-open-base: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 10, >80ms 9, max 276 | total: >32ms 12, >80ms 12, max 422
  FRAME ui=276 total=284 ms at +213 ms flags=0 [delay 1.6 input 0.1 anim 0.9 layout 0.2 draw 1.9 | rt 8.2]
  FRAME ui=269 total=401 ms at +233 ms flags=0 [delay 258.7 input 0.1 anim 4.6 layout 0.1 draw 4.4 | rt 132.1]
  FRAME ui=173 total=422 ms at +40 ms flags=0 [delay 145.0 input 10.5 anim 3.8 layout 0.1 draw 6.5 | rt 249.5]
  FRAME ui=166 total=188 ms at +24 ms flags=0 [delay 2.0 input 0.1 anim 3.4 layout 0.1 draw 61.6 | rt 28.3]
  FRAME ui=148 total=191 ms at +690 ms flags=0 [delay 85.1 input 0.1 anim 0.5 layout 0.1 draw 0.4 | rt 43.1]
  FRAME ui=128 total=136 ms at +880 ms flags=0 [delay 2.1 input 0.1 anim 0.1 layout 0.1 draw 0.2 | rt 29.0]
  FRAME ui=126 total=134 ms at +518 ms flags=0 [delay 119.6 input 0.1 anim 0.4 layout 0.1 draw 0.8 | rt 11.9]
  FRAME ui=97 total=196 ms at +785 ms flags=0 [delay 74.1 input 0.1 anim 4.8 layout 0.1 draw 0.2 | rt 99.0]
   (atrace 6.1 s, pid 13860, 356 main-thread slices, no thread states; offset assumed 0)
TR member-open-base (atrace): doFrame n=16; main-thread CPU per frame: >16ms 9, >32ms 7, >80ms 6, max 275.6 (wall max 276, mostly waiting for the RenderThread: DrawFrame max 268); outside frames: max 2.9 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 275.6 ms (wall 275.6) at +2231 ms | Choreographer#doFrame
      cpu  273.9 / wall  273.9 ms  d1  traversal
        cpu  273.8 / wall  273.8 ms  d2  draw
      self CPU by slice (ms): draw 271.9, AndroidOwner:draw 1.5, Choreographer#doFrame 0.9
      other app threads meanwhile: Jit thread pool: Compiling 12.8; Jit thread pool: JIT compiling void hl8.e(j34, nh2, m74, tj2, int) 13.4; Jit thread pool: Compiling 18.5; Jit thread pool: JIT compiling void hl8.c(l02, tj2, int) 45.8
  FRAME cpu 158.9 ms (wall 158.9) at +2041 ms | Choreographer#doFrame
      cpu  155.3 / wall  155.3 ms  d1  traversal
        cpu  155.3 / wall  155.3 ms  d2  draw
          cpu   61.5 / wall   61.5 ms  d3  Record View#draw()
            cpu   53.0 / wall   53.0 ms  d4  AndroidOwner:measureAndLayout
              cpu   15.4 / wall   15.4 ms  d5  Compose:recompose
              cpu   13.6 / wall   13.6 ms  d5  TextStringSimpleNode::measure
      self CPU by slice (ms): draw 93.7, TextStringSimpleNode::measure 22.5, Compose:recompose 17.4, AndroidOwner:measureAndLayout 12.2, Record View#draw() 6.4, AndroidOwner:draw 2.1, Compose:applyChanges 1.6, TextLayout:initLayout 1.0
      other app threads meanwhile: Jit thread pool: Compiling 61.1; Jit thread pool: JIT compiling void al8.a(qt1, float, m74, boolean, tj2, int) 66.3; Jit thread pool: Compiling 4.8; Jit thread pool: JIT compiling java.lang.Object f34.f(java.lang.Object, java. 5.0; Jit thread pool: Compiling 4.7; Jit thread pool: JIT compiling c08 zi8.c(float, float, float, int) 4.8
  FRAME cpu 133.5 ms (wall 133.5) at +2520 ms | Choreographer#doFrame
      cpu  133.0 / wall  133.0 ms  d1  traversal
        cpu  133.0 / wall  133.0 ms  d2  draw
      self CPU by slice (ms): draw 132.6
  FRAME cpu 113.4 ms (wall 113.4) at +2898 ms | Choreographer#doFrame
      cpu  113.2 / wall  113.2 ms  d1  traversal
        cpu  113.1 / wall  113.1 ms  d2  draw
      self CPU by slice (ms): draw 113.0
  FRAME cpu 89.1 ms (wall 89.1) at +2697 ms | Choreographer#doFrame
      cpu   84.7 / wall   84.7 ms  d1  traversal
        cpu   84.7 / wall   84.7 ms  d2  draw
      self CPU by slice (ms): draw 84.4, Choreographer#doFrame 2.0, input 1.1
SP member-open-base: CPU samples by thread — main 33%, RenderThread 49%, other threads 18%
  main: read_hpet 11.8%; _raw_spin_unlock_irq 10.1%; _raw_spin_unlock_irqrestore 2.2%; [vdso][+bbf] 0.9%; preempt_schedule_irq 0.9%; [vdso][+cf5] 0.4%; ac2.get 0.4%; android.os.MessageQueue.removeMessages 0.4%; art::InvokeVirtualOrInterfaceWithVarArgs(art::ScopedObjectAccessAlreadyRunnable const&, _jobject*, _jmethodID* 0.4%; artInstanceOfFromCode 0.4%
  RenderThread: transfer_max_buffers 26.8%; preempt_schedule_irq 7.0%; _raw_spin_unlock_irq 3.5%; [vdso][+bbf] 3.1%; read_hpet 3.1%; get_user_pages_fast 1.3%; _raw_spin_unlock_irqrestore 0.9%; GrProcessorSet::visitProxies(std::__1::function<void (GrSurfaceProxy*)> const&) const 0.4%; SkGpuDevice::drawRect(SkRect const&, SkPaint const&) 0.4%; flat_send_IPI_mask 0.4%
## w42c_28 — idle card screens [base] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [base]: 0 frames in 8 s without input (no continuous redraw)
IDLE card-screen-after-17s [base]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen [base]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen-after-17s [base]: 0 frames in 8 s without input (no continuous redraw)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
card-open | new | 3/3 | 16 (15–16) | 93 (88–94) | 93 (73–113) | 350 (300–350) | 400 (300–400) | 253 (235–283) | 87 (86–87) | 1.7 (1.6–1.8) | 9.6 (4.7–14) | 0.1 (0.1–0.1) | 196 (178–200)
member-open | new | 3/4 | 15 (15–16) | 93 (93–94) | 121 (93–150) | 250 (250–350) | 350 (350–350) | 263 (250–274) | 93 (80–93) | 1.8 (1.5–3.3) | 10 (4.8–17) | 0.1 (0.1–3.0) | 132 (118–147)
card-open | base | 3/3 | 16 (16–16) | 88 (88–94) | 113 (89–121) | 250 (200–350) | 400 (300–400) | 276 (183–289) | 80 (67–81) | 3.3 (2.4–4.5) | 10 (10–20) | 0.2 (0.1–1.0) | 142 (130–153)
member-open | base | 3/3 | 15 (15–15) | 93 (93–93) | 109 (81–109) | 300 (250–400) | 400 (350–400) | 249 (223–284) | 86 (79–86) | 1.7 (1.6–1.8) | 12 (12–29) | 0.1 (0.1–0.2) | 125 (111–141)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42c_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42c_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1051 мс, последен 1000 мс | Пълно показване: медиана 1215 мс, последно 1108 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1051 мс, последен 1000 мс" text="Пълно показване: медиана 1215 мс, последно 1108 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['6347', '7508', '7673', '8023', '8187', '8383', '8501', '11874', '12775', '12958', '13507', '13699', '13860']): 651 in 127 groups
      16  E/eglCodecCommon: glUtilsParamSize: unknow param #
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      13  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      13  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       9  W/BasicSecureTextField: 	at hk#.d(r#-map-id-#e#eaf#ce#ccf#b#efcbf#ac#bf#d#cc#cbbeb#e#d:#)
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       8  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6347', '7508', '7673', '8023', '8187', '8383', '8501', '11874', '12775', '12958', '13507', '13699', '13860']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=37 total=67
== Davey: 1
   davey events=1 max=765ms median=765ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42c_36x

```
part w42c_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532292 kB; emulation EGL
## w42c_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2908 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [new r1] valid: frames 34, janky 97.1% | total P50/P90/P95/P99 150/350/400/550 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 123.0/266.6/513.1 ms, >16.7 91%, >32 85% | main-thread work P50/P90 0.1/2.5 (layout P90 0.0) | RenderThread P50/P90 181.0/209.9 ms | slow UI 11, slow draw 33
G42 member-open [new r1] valid: frames 17, janky 94.1% | total P50/P90/P95/P99 200/400/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 201.7/359.4/408.0 ms, >16.7 94%, >32 94% | main-thread work P50/P90 0.9/11.0 (layout P90 0.0) | RenderThread P50/P90 196.8/271.3 ms | slow UI 8, slow draw 16
G42 card-open [new r2] valid: frames 36, janky 100.0% | total P50/P90/P95/P99 200/250/350/450 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 98.9/212.0/503.3 ms, >16.7 89%, >32 83% | main-thread work P50/P90 0.1/4.7 (layout P90 0.0) | RenderThread P50/P90 188.9/220.4 ms | slow UI 11, slow draw 36
G42 member-open [new r2] valid: frames 19, janky 100.0% | total P50/P90/P95/P99 250/450/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 18) P50/P90/P99 193.6/280.6/410.8 ms, >16.7 94%, >32 94% | main-thread work P50/P90 1.7/7.8 (layout P90 0.0) | RenderThread P50/P90 217.0/253.0 ms | slow UI 8, slow draw 19
G42 card-open [new r3] valid: frames 34, janky 100.0% | total P50/P90/P95/P99 200/300/350/600 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 109.8/276.3/350.5 ms, >16.7 94%, >32 94% | main-thread work P50/P90 0.1/4.3 (layout P90 0.0) | RenderThread P50/P90 195.0/234.9 ms | slow UI 8, slow draw 34
G42 member-open [new r3] valid: frames 18, janky 94.4% | total P50/P90/P95/P99 250/450/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 237.7/303.3/305.5 ms, >16.7 94%, >32 94% | main-thread work P50/P90 0.9/8.7 (layout P90 0.0) | RenderThread P50/P90 227.2/271.2 ms | slow UI 6, slow draw 17
G42 card-open [new rp] valid: frames 36, janky 100.0% | total P50/P90/P95/P99 200/250/300/400 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 122.1/223.2/429.0 ms, >16.7 97%, >32 97% | main-thread work P50/P90 0.2/9.4 (layout P90 0.0) | RenderThread P50/P90 187.0/218.3 ms | slow UI 13, slow draw 36
FS card-open-new: frames=35 | UI thread as JankStats (vsync→sync done): >32ms 34, >80ms 26, max 429 | total: >32ms 35, >80ms 35, max 575
  FRAME ui=429 total=575 ms at +33 ms flags=0 [delay 237.8 input 0.0 anim 2.0 layout 0.0 draw 11.2 | rt 149.6]
  FRAME ui=300 total=417 ms at +283 ms flags=0 [delay 176.1 input 0.0 anim 1.3 layout 0.0 draw 5.5 | rt 119.8]
  FRAME ui=249 total=442 ms at +17 ms flags=0 [delay 0.9 input 0.0 anim 1.6 layout 0.0 draw 7.8 | rt 192.5]
  FRAME ui=223 total=418 ms at +1650 ms flags=0 [delay 96.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 194.7]
  FRAME ui=196 total=403 ms at +1433 ms flags=0 [delay 90.4 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 207.7]
  FRAME ui=192 total=379 ms at +1217 ms flags=0 [delay 49.4 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 187.0]
  FRAME ui=190 total=330 ms at +650 ms flags=0 [delay 93.7 input 0.0 anim 0.2 layout 0.0 draw 0.8 | rt 140.5]
  FRAME ui=183 total=368 ms at +2300 ms flags=0 [delay 74.3 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 184.8]
   (trace 8.9 s, pid 7511, 1013 main-thread slices / 219 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-new (perfetto): doFrame n=93; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 9.2 (wall max 249, mostly waiting for the RenderThread: DrawFrame max 170); outside frames: max 0.8 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 249/cpu 9, ui 176/cpu 7, ui 429/cpu 6, ui 180/cpu 5, ui 159/cpu 5, ui 300/cpu 4, ui 177/cpu 4, ui 170/cpu 3
SP card-open-new: CPU samples by thread — main 1%, RenderThread 97%, other threads 1%
  main: finish_task_switch 0.3%; exit_to_user_mode_loop 0.1%; NterpGetInstanceFieldOffset 0.1%; [DEDUPED] ?.contains 0.1%; a21.c 0.1%; android.content.ContextWrapper.getDeviceId 0.1%; android.view.Choreographer.doCallbacks 0.1%; android::GetReferent(_JNIEnv*, _jobject*) 0.1%; android::Parcel::readParcelable(android::Parcelable*) const 0.1%; art::JNI<false>::CallObjectMethodV(_JNIEnv*, _jobject*, _jmethodID*, __va_list_tag*) 0.1%
  RenderThread: goldfish_pipe_read_write 72.1%; preempt_schedule_irq 9.6%; internal_get_user_pages_fast 9.3%; unpin_user_pages 2.8%; mod_node_page_state 0.8%; __vfprintf 0.2%; finish_task_switch 0.2%; handle_softirqs 0.2%; selinux_file_permission 0.2%; strlen 0.1%
G42 member-open [new rp] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 300/450/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 215.9/309.8/438.5 ms, >16.7 94%, >32 94% | main-thread work P50/P90 1.1/7.2 (layout P90 0.0) | RenderThread P50/P90 217.1/237.0 ms | slow UI 10, slow draw 18
FS member-open-new: frames=17 | UI thread as JankStats (vsync→sync done): >32ms 16, >80ms 15, max 439 | total: >32ms 17, >80ms 17, max 622
  FRAME ui=438 total=622 ms at +33 ms flags=0 [delay 294.9 input 0.0 anim 3.0 layout 0.0 draw 4.2 | rt 184.0]
  FRAME ui=335 total=491 ms at +1350 ms flags=0 [delay 161.7 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 157.2]
  FRAME ui=310 total=508 ms at +817 ms flags=0 [delay 140.9 input 0.0 anim 0.8 layout 0.0 draw 0.4 | rt 198.3]
  FRAME ui=307 total=454 ms at +17 ms flags=0 [delay 0.4 input 0.0 anim 1.5 layout 0.0 draw 10.0 | rt 147.3]
  FRAME ui=283 total=545 ms at +517 ms flags=0 [delay 249.4 input 0.0 anim 0.4 layout 0.0 draw 0.7 | rt 262.4]
  FRAME ui=271 total=490 ms at +1233 ms flags=0 [delay 105.0 input 0.0 anim 1.3 layout 0.0 draw 0.1 | rt 219.1]
  FRAME ui=259 total=496 ms at +967 ms flags=0 [delay 179.1 input 0.0 anim 0.1 layout 0.0 draw 0.4 | rt 237.0]
  FRAME ui=252 total=430 ms at +483 ms flags=0 [delay 31.4 input 0.0 anim 0.9 layout 0.0 draw 0.9 | rt 178.5]
   (trace 8.0 s, pid 7511, 555 main-thread slices / 94 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-open-new (perfetto): doFrame n=28; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 8.9 (wall max 307, mostly waiting for the RenderThread: DrawFrame max 222); outside frames: max 3.4 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 307/cpu 9, ui 179/cpu 8, ui 438/cpu 7, ui 259/cpu 4, ui 170/cpu 4, ui 271/cpu 3, ui 310/cpu 3, ui 252/cpu 3
SP member-open-new: CPU samples by thread — main 2%, RenderThread 94%, other threads 4%
  main: [DEDUPED] ?.hasNext 0.1%; _raw_spin_unlock_irqrestore 0.1%; android.text.SpannableStringInternal.length 0.1%; android.view.View.canHaveDisplayList 0.1%; android::AssetManager2::FindEntryInternal(android::AssetManager2::PackageGroup const&, unsigned char, unsigned 0.1%; art::CodeInfo::CodeInfo(unsigned char const*, unsigned long*) 0.1%; art::CodeInfo::GetStackMapForNativePcOffset(unsigned long, art::InstructionSet) const 0.1%; art::JNI<false>::CallObjectMethodV(_JNIEnv*, _jobject*, _jmethodID*, __va_list_tag*) 0.1%; art::QuickExceptionHandler::FindCatch(art::ObjPtr<art::mirror::Throwable>, bool) 0.1%; art_quick_unlock_object 0.1%
  RenderThread: goldfish_pipe_read_write 72.2%; internal_get_user_pages_fast 8.4%; preempt_schedule_irq 5.8%; unpin_user_pages 2.7%; finish_task_switch 0.8%; mod_node_page_state 0.8%; handle_softirqs 0.3%; _raw_spin_unlock_irqrestore 0.2%; syscall_enter_from_user_mode 0.2%; @plt 0.1%
## w42c_36x — idle card screens [new] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [new]: 74 frames in 8 s without input (REDRAWS while idle)
FS idle-card-screen-new: frames=50 | UI thread as JankStats (vsync→sync done): >32ms 43, >80ms 23, max 166 | total: >32ms 50, >80ms 50, max 327
  FRAME ui=166 total=322 ms at +4200 ms flags=0 [delay 1.3 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 156.0]
  FRAME ui=132 total=269 ms at +1350 ms flags=0 [delay 5.3 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 137.3]
  FRAME ui=131 total=280 ms at +2250 ms flags=0 [delay 0.3 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 149.7]
  FRAME ui=130 total=237 ms at +1950 ms flags=0 [delay 0.1 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 106.8]
  FRAME ui=126 total=268 ms at +917 ms flags=0 [delay 0.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 142.4]
  FRAME ui=120 total=257 ms at +50 ms flags=0 [delay 117.8 input 0.0 anim 0.7 layout 0.0 draw 0.1 | rt 137.9]
  FRAME ui=118 total=327 ms at +2450 ms flags=0 [delay 0.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 209.4]
  FRAME ui=115 total=188 ms at +3950 ms flags=0 [delay 0.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 73.0]
   (trace 12.5 s, pid 7511, 1483 main-thread slices / 343 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR idle-card-screen-new (perfetto): doFrame n=166; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 3.4 (wall max 227, mostly waiting for the RenderThread: DrawFrame max 226); outside frames: max 3.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 78/cpu 3, ui 120/cpu 1, ui 30/cpu 0, ui 1/cpu 0, ui 66/cpu 0, ui 22/cpu 0, ui 86/cpu 0, ui 52/cpu 0
SP idle-card-screen-new: CPU samples by thread — main 1%, RenderThread 99%, other threads 0%
  main: [DEDUPED] 0.1%; QuickImtConflictTrampoline 0.1%; __fget_files 0.1%; __mod_node_page_state 0.1%; _raw_write_unlock_irq 0.1%; android.os.PerfettoTrace.end 0.1%; android::Paint::getJavaFlags() const 0.1%; art_jni_trampoline 0.1%; art_quick_imt_conflict_trampoline 0.1%; binder_transaction 0.1%
  RenderThread: goldfish_pipe_read_write 74.6%; preempt_schedule_irq 9.2%; internal_get_user_pages_fast 7.7%; unpin_user_pages 2.9%; mod_node_page_state 1.1%; handle_softirqs 0.2%; read 0.2%; selinux_file_permission 0.2%; finish_task_switch 0.1%; __set_errno_internal 0.1%
IDLE card-screen-after-17s [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen [new]: 1 frames in 8 s without input (no continuous redraw)
IDLE member-screen-after-17s [new]: 0 frames in 8 s without input (no continuous redraw)
## w42c_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2606 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42c_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [base r1] valid: frames 36, janky 100.0% | total P50/P90/P95/P99 150/300/400/550 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 103.3/228.5/334.6 ms, >16.7 91%, >32 86% | main-thread work P50/P90 0.1/3.2 (layout P90 0.0) | RenderThread P50/P90 183.5/207.5 ms | slow UI 5, slow draw 36
G42 member-open [base r1] valid: frames 19, janky 100.0% | total P50/P90/P95/P99 200/400/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 18) P50/P90/P99 154.4/311.5/393.8 ms, >16.7 89%, >32 89% | main-thread work P50/P90 1.1/3.0 (layout P90 0.0) | RenderThread P50/P90 182.8/233.9 ms | slow UI 9, slow draw 19
G42 card-open [base r2] valid: frames 35, janky 97.1% | total P50/P90/P95/P99 200/300/400/650 ms | GPU P50/P90 4950/4950 | UI thread (last 36) P50/P90/P99 120.3/283.3/358.1 ms, >16.7 94%, >32 92% | main-thread work P50/P90 0.1/2.8 (layout P90 0.0) | RenderThread P50/P90 187.1/242.1 ms | slow UI 6, slow draw 34
G42 member-open [base r2] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 250/450/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 173.3/268.8/399.6 ms, >16.7 94%, >32 94% | main-thread work P50/P90 0.5/3.3 (layout P90 0.0) | RenderThread P50/P90 219.1/245.6 ms | slow UI 5, slow draw 18
G42 card-open [base r3] valid: frames 36, janky 91.7% | total P50/P90/P95/P99 150/300/400/650 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 94.7/294.4/377.7 ms, >16.7 86%, >32 83% | main-thread work P50/P90 0.1/5.7 (layout P90 0.0) | RenderThread P50/P90 177.3/209.7 ms | slow UI 9, slow draw 33
G42 member-open [base r3] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 300/450/700/700 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 225.7/392.7/471.2 ms, >16.7 93%, >32 93% | main-thread work P50/P90 1.1/8.2 (layout P90 0.1) | RenderThread P50/P90 218.7/341.6 ms | slow UI 8, slow draw 16
G42 card-open [base rp] valid: frames 36, janky 97.2% | total P50/P90/P95/P99 200/300/300/450 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 113.1/257.9/446.1 ms, >16.7 91%, >32 91% | main-thread work P50/P90 0.2/3.8 (layout P90 0.0) | RenderThread P50/P90 183.1/218.1 ms | slow UI 13, slow draw 35
FS card-open-base: frames=35 | UI thread as JankStats (vsync→sync done): >32ms 32, >80ms 28, max 446 | total: >32ms 35, >80ms 35, max 638
  FRAME ui=446 total=638 ms at +33 ms flags=0 [delay 288.8 input 0.0 anim 1.8 layout 0.0 draw 5.7 | rt 192.2]
  FRAME ui=303 total=537 ms at +17 ms flags=0 [delay 0.3 input 0.0 anim 2.0 layout 0.0 draw 3.7 | rt 234.7]
  FRAME ui=265 total=483 ms at +1383 ms flags=0 [delay 113.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 218.1]
  FRAME ui=258 total=430 ms at +333 ms flags=0 [delay 146.6 input 0.0 anim 1.6 layout 0.0 draw 2.0 | rt 172.2]
  FRAME ui=225 total=370 ms at +483 ms flags=0 [delay 110.1 input 0.0 anim 3.0 layout 0.0 draw 0.8 | rt 144.4]
  FRAME ui=214 total=396 ms at +1900 ms flags=0 [delay 109.4 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 182.8]
  FRAME ui=208 total=408 ms at +1667 ms flags=0 [delay 128.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 200.6]
  FRAME ui=206 total=335 ms at +600 ms flags=0 [delay 126.3 input 0.0 anim 0.3 layout 0.0 draw 0.9 | rt 130.1]
   (trace 8.2 s, pid 12499, 950 main-thread slices / 195 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-base (perfetto): doFrame n=78; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 6.9 (wall max 304, mostly waiting for the RenderThread: DrawFrame max 188); outside frames: max 2.9 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 129/cpu 7, ui 303/cpu 6, ui 123/cpu 5, ui 446/cpu 4, ui 258/cpu 4, ui 155/cpu 3, ui 225/cpu 3, ui 2/cpu 2
SP card-open-base: CPU samples by thread — main 1%, RenderThread 98%, other threads 0%
  main: exit_to_user_mode_loop 0.2%; wk5.d 0.1%; ExecuteNterpImpl 0.1%; SkImage::SkImage(SkImageInfo const&, unsigned int) 0.1%; __strlen_chk 0.1%; android::elapsedRealtime() 0.1%; art::Monitor::MonitorEnter(art::Thread*, art::ObjPtr<art::mirror::Object>, bool) 0.1%; avtab_search_node 0.1%; fk5.a 0.1%; fy4.a 0.1%
  RenderThread: goldfish_pipe_read_write 74.1%; preempt_schedule_irq 9.1%; internal_get_user_pages_fast 8.7%; unpin_user_pages 2.7%; mod_node_page_state 0.9%; finish_task_switch 0.1%; handle_softirqs 0.1%; scudo::Allocator<scudo::AndroidNormalConfig, &scudo_malloc_postinit>::quarantineOrDeallocateChunk(scudo::Optio 0.1%; (anonymous namespace)::FillRectOpImpl::onCombineIfPossible(GrOp*, SkArenaAlloc*, GrCaps const&) (.__uniq.29653 0.1%; @plt 0.1%
G42 member-open [base rp] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 300/500/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 225.4/326.7/434.2 ms, >16.7 88%, >32 88% | main-thread work P50/P90 1.1/8.3 (layout P90 0.0) | RenderThread P50/P90 221.0/281.2 ms | slow UI 9, slow draw 18
FS member-open-base: frames=17 | UI thread as JankStats (vsync→sync done): >32ms 15, >80ms 14, max 434 | total: >32ms 17, >80ms 17, max 678
  FRAME ui=434 total=678 ms at +33 ms flags=0 [delay 124.4 input 0.0 anim 2.0 layout 0.0 draw 6.3 | rt 244.2]
  FRAME ui=339 total=654 ms at +167 ms flags=0 [delay 307.2 input 0.0 anim 1.1 layout 0.0 draw 6.1 | rt 315.5]
  FRAME ui=327 total=608 ms at +517 ms flags=0 [delay 233.7 input 0.0 anim 1.3 layout 0.0 draw 0.6 | rt 281.2]
  FRAME ui=312 total=531 ms at +850 ms flags=0 [delay 228.2 input 0.0 anim 0.7 layout 0.0 draw 0.4 | rt 219.5]
  FRAME ui=270 total=395 ms at +1600 ms flags=0 [delay 88.1 input 0.0 anim 0.2 layout 0.1 draw 0.1 | rt 125.1]
  FRAME ui=266 total=486 ms at +483 ms flags=0 [delay 23.3 input 0.0 anim 0.3 layout 0.0 draw 0.7 | rt 220.6]
  FRAME ui=244 total=487 ms at +767 ms flags=0 [delay 81.7 input 0.0 anim 8.5 layout 0.0 draw 0.6 | rt 243.7]
  FRAME ui=235 total=353 ms at +1917 ms flags=0 [delay 0.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 118.5]
   (trace 8.0 s, pid 12499, 545 main-thread slices / 96 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-open-base (perfetto): doFrame n=28; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 8.3 (wall max 313, mostly waiting for the RenderThread: DrawFrame max 266); outside frames: max 3.9 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 139/cpu 8, ui 339/cpu 7, ui 434/cpu 5, ui 312/cpu 4, ui 244/cpu 4, ui 327/cpu 2, ui 2/cpu 2, ui 266/cpu 2
SP member-open-base: CPU samples by thread — main 2%, RenderThread 96%, other threads 2%
  main: ExecuteNterpImpl 0.1%; _raw_spin_unlock_irqrestore 0.1%; android::gui::BpDisplayEventConnection::requestNextVsync() 0.1%; art::ClassTable::Lookup(std::__1::basic_string_view<char, std::__1::char_traits<char>>, unsigned long) 0.1%; art::CodeInfo::CodeInfo(unsigned char const*, unsigned long*) 0.1%; art::JValue art::InvokeVirtualOrInterfaceWithVarArgs<_jmethodID*>(art::ScopedObjectAccessAlreadyRunnable const 0.1%; art_quick_alloc_object_initialized_tlab 0.1%; art_quick_imt_conflict_trampoline 0.1%; exit_to_user_mode_loop 0.1%; finish_task_switch 0.1%
  RenderThread: goldfish_pipe_read_write 70.5%; internal_get_user_pages_fast 11.1%; preempt_schedule_irq 5.6%; unpin_user_pages 3.3%; mod_node_page_state 0.6%; handle_softirqs 0.4%; __errno 0.2%; avc_node_free 0.2%; finish_task_switch 0.2%; read 0.2%
## w42c_36x — idle card screens [base] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [base]: 75 frames in 8 s without input (REDRAWS while idle)
FS idle-card-screen-base: frames=49 | UI thread as JankStats (vsync→sync done): >32ms 38, >80ms 22, max 129 | total: >32ms 49, >80ms 49, max 314
  FRAME ui=129 total=314 ms at +1833 ms flags=0 [delay 5.0 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 186.7]
  FRAME ui=124 total=256 ms at +4733 ms flags=0 [delay 7.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 132.5]
  FRAME ui=119 total=258 ms at +2983 ms flags=0 [delay 1.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 138.3]
  FRAME ui=118 total=297 ms at +5133 ms flags=0 [delay 1.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 178.9]
  FRAME ui=118 total=306 ms at +4033 ms flags=0 [delay 2.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 188.7]
  FRAME ui=116 total=312 ms at +717 ms flags=0 [delay 1.8 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 196.1]
  FRAME ui=100 total=279 ms at +4283 ms flags=0 [delay 3.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 179.3]
  FRAME ui=98 total=272 ms at +517 ms flags=0 [delay 2.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 174.0]
   (trace 12.6 s, pid 12499, 1507 main-thread slices / 349 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR idle-card-screen-base (perfetto): doFrame n=167; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.4 (wall max 194, mostly waiting for the RenderThread: DrawFrame max 211); outside frames: max 5.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 119/cpu 1, ui 96/cpu 0, ui 76/cpu 0, ui 129/cpu 0, ui 4/cpu 0, ui 68/cpu 0, ui 78/cpu 0, ui 86/cpu 0
SP idle-card-screen-base: CPU samples by thread — main 1%, RenderThread 99%, other threads 0%
  main: [DEDUPED] 0.0%; _raw_spin_unlock_irq 0.0%; android::RefBase::decStrong(void const*) const 0.0%; art_jni_trampoline 0.0%; binder_do_set_priority 0.0%; en6.a 0.0%; gk6.d 0.0%; in2.G 0.0%; java.lang.ThreadLocal.getMap 0.0%; ln6.f 0.0%
  RenderThread: goldfish_pipe_read_write 72.0%; internal_get_user_pages_fast 10.3%; preempt_schedule_irq 9.3%; unpin_user_pages 2.6%; mod_node_page_state 1.2%; finish_task_switch 0.2%; __seccomp_filter 0.1%; __set_errno_internal 0.1%; fput 0.1%; read 0.1%
IDLE card-screen-after-17s [base]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen [base]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen-after-17s [base]: 0 frames in 8 s without input (no continuous redraw)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
card-open | new | 3/3 | 34 (34–36) | 100 (97–100) | 200 (150–200) | 300 (250–350) | 550 (450–600) | 267 (212–276) | 91 (89–94) | 0.1 (0.1–0.1) | 4.3 (2.5–4.7) | 0.0 (0.0–0.0) | 220 (210–235)
member-open | new | 3/3 | 18 (17–19) | 94 (94–100) | 250 (200–250) | 450 (400–450) | 550 (450–550) | 303 (281–359) | 94 (94–94) | 0.9 (0.9–1.7) | 8.7 (7.8–11) | 0.0 (0.0–0.0) | 271 (253–271)
card-open | base | 3/3 | 36 (35–36) | 97 (92–100) | 150 (150–200) | 300 (300–300) | 650 (550–650) | 283 (228–294) | 91 (86–94) | 0.1 (0.1–0.1) | 3.2 (2.8–5.7) | 0.0 (0.0–0.0) | 210 (208–242)
member-open | base | 3/3 | 18 (16–19) | 100 (100–100) | 250 (200–300) | 450 (400–450) | 450 (450–700) | 312 (269–393) | 93 (89–94) | 1.1 (0.5–1.1) | 3.3 (3.0–8.2) | 0.0 (0.0–0.1) | 246 (234–342)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42c_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w42c_36x app FATAL blocks: 0; ANR of the app: 0
12-25 16:25:55.500   642  2980 E ActivityManager: ANR in com.google.android.gms.persistent
12-25 16:25:55.500   642  2980 E ActivityManager: PID: 1352
12-25 16:25:55.500   642  2980 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1526 мс, последен 1537 мс | Пълно показване: медиана 1902 мс, последно 1866 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1526 мс, последен 1537 мс" text="Пълно показване: медиана 1902 мс, последно 1866 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4749', '6274', '6514', '6897', '7149', '7371', '7511', '10487', '11320', '11506', '12140', '12358', '12499']): 1470 in 169 groups
     280  W/Codec2Client: query -- param skipped: index = #.
     193  W/ColorUtils: expected specified color aspects (#:#:#:#)
      85  W/HWUI: Image decoding logging dropped!
      70  E/MediaCodec: Media Quality Service not found.
      70  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      70  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      26  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      23  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      13  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
      13  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      12  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      10  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       9  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       7  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       7  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       7  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       6  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       6  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4749', '6274', '6514', '6897', '7149', '7371', '7511', '10487', '11320', '11506', '12140', '12358', '12499']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 14
   skipped-frames events=14 max=77 total=694
== Davey: 48
   davey events=48 max=1234ms median=760ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w42d_28

```
part w42d_28; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
simpleperf: simpleperf I command.cpp:131] Simpleperf version 1.74f2a594236e
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
## w42d_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1780 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 member-tilt [new r1] valid: frames 46, janky 93.5% | total P50/P90/P95/P99 97/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 46) P50/P90/P99 57.4/122.2/148.8 ms, >16.7 57%, >32 54% | main-thread work P50/P90 0.3/1.9 (layout P90 0.1) | RenderThread P50/P90 90.5/149.3 ms | slow UI 3, slow draw 41
G42 member-flip [new r1] valid: frames 10, janky 90.0% | total P50/P90/P95/P99 250/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 10) P50/P90/P99 156.5/329.3/348.8 ms, >16.7 80%, >32 80% | main-thread work P50/P90 0.9/6.9 (layout P90 0.1) | RenderThread P50/P90 130.3/146.4 ms | slow UI 4, slow draw 9
G42 member-tilt [new r2] valid: frames 48, janky 95.8% | total P50/P90/P95/P99 93/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 48) P50/P90/P99 33.7/141.4/147.5 ms, >16.7 65%, >32 50% | main-thread work P50/P90 0.3/1.3 (layout P90 0.1) | RenderThread P50/P90 91.2/149.7 ms | slow UI 9, slow draw 45
G42 member-flip [new r2] valid: frames 10, janky 90.0% | total P50/P90/P95/P99 150/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 10) P50/P90/P99 144.2/242.4/334.8 ms, >16.7 80%, >32 80% | main-thread work P50/P90 1.3/15.8 (layout P90 0.1) | RenderThread P50/P90 57.0/190.8 ms | slow UI 6, slow draw 9
G42 member-tilt [new r3] valid: frames 48, janky 95.8% | total P50/P90/P95/P99 101/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 48) P50/P90/P99 66.2/143.3/163.4 ms, >16.7 71%, >32 50% | main-thread work P50/P90 0.3/0.3 (layout P90 0.1) | RenderThread P50/P90 94.0/151.5 ms | slow UI 6, slow draw 45
G42 member-flip [new r3] valid: frames 11, janky 90.9% | total P50/P90/P95/P99 150/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 174.2/220.3/309.7 ms, >16.7 82%, >32 82% | main-thread work P50/P90 1.0/5.2 (layout P90 0.1) | RenderThread P50/P90 93.9/180.7 ms | slow UI 4, slow draw 10
G42 member-tilt [new rp] valid: frames 47, janky 93.6% | total P50/P90/P95/P99 101/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 47) P50/P90/P99 74.5/143.6/151.1 ms, >16.7 79%, >32 57% | main-thread work P50/P90 0.4/5.4 (layout P90 0.2) | RenderThread P50/P90 95.5/150.4 ms | slow UI 8, slow draw 43
FS member-tilt-new: frames=47 | UI thread as JankStats (vsync→sync done): >32ms 27, >80ms 22, max 151 | total: >32ms 44, >80ms 43, max 250
  FRAME ui=151 total=246 ms at +2395 ms flags=0 [delay 8.5 input 0.1 anim 0.0 layout 0.1 draw 0.1 | rt 95.5]
  FRAME ui=148 total=250 ms at +500 ms flags=0 [delay 16.1 input 0.1 anim 14.3 layout 0.1 draw 0.5 | rt 102.7]
  FRAME ui=147 total=178 ms at +1550 ms flags=0 [delay 21.1 input 1.5 anim 3.5 layout 0.1 draw 0.3 | rt 31.4]
  FRAME ui=146 total=183 ms at +1740 ms flags=0 [delay 7.7 input 9.4 anim 2.7 layout 0.2 draw 0.2 | rt 36.7]
  FRAME ui=144 total=230 ms at +1172 ms flags=0 [delay 0.8 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 85.9]
  FRAME ui=144 total=182 ms at +793 ms flags=0 [delay 3.4 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 38.9]
  FRAME ui=142 total=244 ms at +207 ms flags=0 [delay 12.8 input 0.1 anim 0.1 layout 0.1 draw 0.2 | rt 102.6]
  FRAME ui=142 total=167 ms at +3256 ms flags=0 [delay 1.0 input 0.1 anim 0.0 layout 0.1 draw 0.1 | rt 26.0]
   (atrace 7.5 s, pid 8509, 301 main-thread slices, no thread states; offset assumed 0)
TR member-tilt-new (atrace): doFrame n=48; main-thread CPU per frame: >16ms 37, >32ms 25, >80ms 20, max 166.3 (wall max 166, mostly waiting for the RenderThread: DrawFrame max 164); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 166.3 ms (wall 166.3) at +3294 ms | Choreographer#doFrame
      cpu  146.6 / wall  146.6 ms  d1  traversal
        cpu  140.7 / wall  140.7 ms  d2  draw
      self CPU by slice (ms): draw 140.5, Choreographer#doFrame 19.6, traversal 5.9
  FRAME cpu 162.9 ms (wall 162.9) at +4435 ms | Choreographer#doFrame
      cpu  162.7 / wall  162.7 ms  d1  traversal
        cpu  162.6 / wall  162.6 ms  d2  draw
      self CPU by slice (ms): draw 162.4
  FRAME cpu 158.1 ms (wall 158.1) at +5755 ms | Choreographer#doFrame
      cpu  157.9 / wall  157.9 ms  d1  traversal
        cpu  156.6 / wall  156.6 ms  d2  draw
      self CPU by slice (ms): draw 156.5, traversal 1.2
  FRAME cpu 145.8 ms (wall 145.8) at +3671 ms | Choreographer#doFrame
      cpu  145.7 / wall  145.7 ms  d1  traversal
        cpu  144.9 / wall  144.9 ms  d2  draw
      self CPU by slice (ms): draw 144.8, traversal 0.7
  FRAME cpu 145.3 ms (wall 145.3) at +4246 ms | Choreographer#doFrame
      cpu  133.0 / wall  133.0 ms  d1  traversal
        cpu  130.8 / wall  130.8 ms  d2  draw
      self CPU by slice (ms): draw 130.6, Choreographer#doFrame 11.1, traversal 2.2, animation 0.8
SP member-tilt-new: CPU samples by thread — main 15%, RenderThread 85%, other threads 0%
  main: _raw_spin_unlock_irq 4.0%; read_hpet 3.9%; [vdso][+bbf] 1.4%; __softirqentry_text_start 0.6%; exit_to_usermode_loop 0.5%; mutex_spin_on_owner.isra.5 0.5%; __bpf_prog_run 0.3%; _raw_spin_unlock_irqrestore 0.3%; art::gc::space::ImageSpace::CanMoveObjects() const 0.3%; w87.onSensorChanged 0.3%
  RenderThread: transfer_max_buffers 57.4%; preempt_schedule_irq 7.0%; _raw_spin_unlock_irq 3.5%; read_hpet 3.2%; _raw_spin_unlock_irqrestore 1.8%; get_user_pages_fast 1.8%; [vdso][+bbf] 1.6%; __softirqentry_text_start 1.1%; put_page 1.1%; SkPathRef::growForVerb(int, float) 0.3%
G42 member-flip [new rp] valid: frames 9, janky 100.0% | total P50/P90/P95/P99 150/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 9) P50/P90/P99 153.0/252.1/292.4 ms, >16.7 78%, >32 78% | main-thread work P50/P90 5.0/12.0 (layout P90 0.2) | RenderThread P50/P90 125.8/163.0 ms | slow UI 4, slow draw 9
FS member-flip-new: frames=9 | UI thread as JankStats (vsync→sync done): >32ms 7, >80ms 7, max 292 | total: >32ms 8, >80ms 8, max 422
  FRAME ui=292 total=326 ms at +503 ms flags=0 [delay 117.2 input 0.1 anim 0.3 layout 0.1 draw 2.3 | rt 33.9]
  FRAME ui=252 total=376 ms at +242 ms flags=0 [delay 129.5 input 0.1 anim 0.8 layout 0.2 draw 4.1 | rt 123.5]
  FRAME ui=246 total=422 ms at +373 ms flags=0 [delay 122.9 input 0.1 anim 0.9 layout 0.1 draw 0.8 | rt 176.5]
  FRAME ui=196 total=359 ms at +634 ms flags=0 [delay 164.5 input 0.1 anim 0.0 layout 0.1 draw 0.3 | rt 163.0]
  FRAME ui=153 total=300 ms at +66 ms flags=0 [delay 137.4 input 0.1 anim 5.0 layout 0.1 draw 9.9 | rt 147.0]
  FRAME ui=151 total=270 ms at +223 ms flags=0 [delay 1.6 input 0.1 anim 4.3 layout 0.1 draw 0.5 | rt 125.8]
  FRAME ui=142 total=183 ms at +33 ms flags=0 [delay 16.4 input 7.9 anim 1.5 layout 0.1 draw 2.5 | rt 41.4]
  FRAME ui=9 total=154 ms at +17 ms flags=0 [delay 2.9 input 0.1 anim 0.3 layout 0.2 draw 0.0 | rt 145.5]
   (atrace 5.6 s, pid 8509, 122 main-thread slices, no thread states; offset assumed 0)
TR member-flip-new (atrace): doFrame n=9; main-thread CPU per frame: >16ms 7, >32ms 6, >80ms 5, max 177.6 (wall max 178, mostly waiting for the RenderThread: DrawFrame max 177); outside frames: max 0.6 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 177.6 ms (wall 177.6) at +2855 ms | Choreographer#doFrame
      cpu  177.2 / wall  177.2 ms  d1  traversal
        cpu  176.2 / wall  176.2 ms  d2  draw
      self CPU by slice (ms): draw 173.9, AndroidOwner:measureAndLayout 1.6, traversal 1.0
  FRAME cpu 153.8 ms (wall 153.8) at +2284 ms | Choreographer#doFrame
      cpu  144.3 / wall  144.3 ms  d1  traversal
        cpu  144.2 / wall  144.2 ms  d2  draw
      self CPU by slice (ms): draw 143.4, Choreographer#doFrame 8.0, Record View#draw() 0.8, Recomposer:animation 0.8
  FRAME cpu 146.4 ms (wall 146.4) at +2459 ms | Choreographer#doFrame
      cpu  141.9 / wall  141.9 ms  d1  traversal
        cpu  141.9 / wall  141.9 ms  d2  draw
      self CPU by slice (ms): draw 141.4, animation 2.4, Recomposer:recompose 1.0
  FRAME cpu 124.8 ms (wall 124.8) at +2730 ms | Choreographer#doFrame
      cpu  123.7 / wall  123.7 ms  d1  traversal
        cpu  123.7 / wall  123.7 ms  d2  draw
      self CPU by slice (ms): draw 123.0
  FRAME cpu 123.9 ms (wall 123.9) at +2606 ms | Choreographer#doFrame
      cpu  122.8 / wall  122.8 ms  d1  traversal
        cpu  122.8 / wall  122.8 ms  d2  draw
          cpu    4.1 / wall    4.1 ms  d3  Record View#draw()
            cpu    3.8 / wall    3.8 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): draw 118.7, AndroidOwner:measureAndLayout 3.8
SP member-flip-new: CPU samples by thread — main 14%, RenderThread 83%, other threads 4%
  main: _raw_spin_unlock_irq 4.7%; read_hpet 3.0%; [vdso][+bbf] 1.3%; [vdso][+cf5] 0.4%; android.app.backup.BackupDataInput.dtor [DEDUPED] 0.4%; art::ClassTable::Lookup(char const*, unsigned long) 0.4%; art::JNIEnvExt::GetEnvHandler(art::JavaVMExt*, void**, int) 0.4%; art::mirror::PrimitiveArray<float>* art::JNI::DecodeAndCheckArrayType<_jfloatArray*, float, art::mirror::Primi 0.4%; art_quick_imt_conflict_trampoline 0.4%; dh3.<init> 0.4%
  RenderThread: transfer_max_buffers 54.5%; preempt_schedule_irq 7.7%; [vdso][+bbf] 5.1%; _raw_spin_unlock_irq 2.5%; _raw_spin_unlock_irqrestore 1.7%; exit_to_usermode_loop 1.3%; put_page 1.3%; read_hpet 0.8%; ComposeOneFragmentProcessor::OptFlags(GrFragmentProcessor const*, SkBlendMode, ComposeOneFragmentProcessor::Ch 0.4%; GL2Encoder::s_glGetIntegerv(void*, unsigned int, int*) 0.4%
## w42d_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1934 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42d_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42d_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42d_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 member-tilt [base r1] valid: frames 49, janky 93.9% | total P50/P90/P95/P99 69/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 49) P50/P90/P99 28.2/134.7/141.1 ms, >16.7 61%, >32 49% | main-thread work P50/P90 0.3/1.2 (layout P90 0.1) | RenderThread P50/P90 69.5/148.5 ms | slow UI 5, slow draw 45
G42 member-flip [base r1] valid: frames 11, janky 90.9% | total P50/P90/P95/P99 150/300/400/400 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 160.8/277.4/296.6 ms, >16.7 82%, >32 82% | main-thread work P50/P90 2.9/8.0 (layout P90 0.1) | RenderThread P50/P90 105.3/155.7 ms | slow UI 6, slow draw 10
G42 member-tilt [base r2]: INVALID — set-up: the member card screen did not open:  (attempt 1)
G42 member-tilt [base r2] valid: frames 47, janky 93.6% | total P50/P90/P95/P99 93/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 47) P50/P90/P99 54.6/143.7/154.8 ms, >16.7 72%, >32 55% | main-thread work P50/P90 0.3/1.1 (layout P90 0.1) | RenderThread P50/P90 88.9/151.9 ms | slow UI 7, slow draw 43
G42 member-flip [base r2] valid: frames 10, janky 90.0% | total P50/P90/P95/P99 150/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 9) P50/P90/P99 176.2/245.2/328.5 ms, >16.7 89%, >32 89% | main-thread work P50/P90 1.3/4.8 (layout P90 0.1) | RenderThread P50/P90 96.7/155.5 ms | slow UI 4, slow draw 9
G42 member-tilt [base r3] valid: frames 49, janky 93.9% | total P50/P90/P95/P99 81/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 49) P50/P90/P99 42.2/143.6/155.6 ms, >16.7 71%, >32 53% | main-thread work P50/P90 0.3/3.4 (layout P90 0.1) | RenderThread P50/P90 75.4/153.1 ms | slow UI 8, slow draw 46
G42 member-flip [base r3] valid: frames 12, janky 91.7% | total P50/P90/P95/P99 150/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 174.5/222.6/297.3 ms, >16.7 83%, >32 83% | main-thread work P50/P90 1.2/3.8 (layout P90 0.1) | RenderThread P50/P90 124.6/155.5 ms | slow UI 3, slow draw 11
G42 member-tilt [base rp] valid: frames 46, janky 95.7% | total P50/P90/P95/P99 105/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 46) P50/P90/P99 26.0/146.6/167.3 ms, >16.7 59%, >32 50% | main-thread work P50/P90 0.4/3.6 (layout P90 0.4) | RenderThread P50/P90 41.6/155.1 ms | slow UI 6, slow draw 43
FS member-tilt-base: frames=46 | UI thread as JankStats (vsync→sync done): >32ms 23, >80ms 21, max 167 | total: >32ms 44, >80ms 44, max 230
  FRAME ui=167 total=182 ms at +2942 ms flags=0 [delay 1.5 input 0.1 anim 0.0 layout 0.1 draw 0.1 | rt 15.3]
  FRAME ui=158 total=177 ms at +761 ms flags=0 [delay 2.3 input 0.1 anim 0.0 layout 0.1 draw 0.1 | rt 34.2]
  FRAME ui=150 total=191 ms at +946 ms flags=0 [delay 3.7 input 0.1 anim 0.0 layout 0.1 draw 0.1 | rt 41.6]
  FRAME ui=149 total=183 ms at +392 ms flags=0 [delay 2.2 input 0.1 anim 0.1 layout 0.1 draw 0.1 | rt 34.4]
  FRAME ui=147 total=178 ms at +1149 ms flags=0 [delay 3.1 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 35.1]
  FRAME ui=147 total=182 ms at +2554 ms flags=0 [delay 2.1 input 0.1 anim 0.1 layout 0.2 draw 0.3 | rt 36.1]
  FRAME ui=146 total=157 ms at +2018 ms flags=0 [delay 3.4 input 0.1 anim 0.4 layout 2.1 draw 0.4 | rt 39.4]
  FRAME ui=145 total=176 ms at +1815 ms flags=0 [delay 2.5 input 1.4 anim 0.0 layout 0.1 draw 0.1 | rt 32.3]
   (atrace 7.0 s, pid 13908, 289 main-thread slices, no thread states; offset assumed 0)
TR member-tilt-base (atrace): doFrame n=47; main-thread CPU per frame: >16ms 25, >32ms 22, >80ms 20, max 168.2 (wall max 168, mostly waiting for the RenderThread: DrawFrame max 161); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 168.2 ms (wall 168.2) at +4957 ms | Choreographer#doFrame
      cpu  167.1 / wall  167.1 ms  d1  traversal
        cpu  167.1 / wall  167.1 ms  d2  draw
      self CPU by slice (ms): draw 166.9, Choreographer#doFrame 1.0
  FRAME cpu 162.0 ms (wall 162.0) at +5326 ms | Choreographer#doFrame
      cpu    6.2 / wall    6.2 ms  d1  input
      cpu  140.6 / wall  140.6 ms  d1  traversal
        cpu  133.2 / wall  133.2 ms  d2  draw
      self CPU by slice (ms): draw 133.0, Choreographer#doFrame 15.1, traversal 7.5, input 6.2
  FRAME cpu 158.6 ms (wall 158.6) at +4570 ms | Choreographer#doFrame
      cpu  157.4 / wall  157.4 ms  d1  traversal
        cpu  146.1 / wall  146.1 ms  d2  draw
      self CPU by slice (ms): draw 145.8, traversal 11.3, Choreographer#doFrame 1.1
  FRAME cpu 154.3 ms (wall 154.3) at +2964 ms | Choreographer#doFrame
      cpu  154.1 / wall  154.1 ms  d1  traversal
        cpu  154.1 / wall  154.1 ms  d2  draw
      self CPU by slice (ms): draw 154.0
  FRAME cpu 150.1 ms (wall 150.1) at +2408 ms | Choreographer#doFrame
      cpu  149.8 / wall  149.8 ms  d1  traversal
        cpu  149.8 / wall  149.8 ms  d2  draw
      self CPU by slice (ms): draw 149.7
SP member-tilt-base: CPU samples by thread — main 13%, RenderThread 86%, other threads 1%
  main: read_hpet 4.7%; _raw_spin_unlock_irq 2.7%; [vdso][+bbf] 2.6%; _raw_spin_unlock_irqrestore 0.6%; SkPaint::setColor(unsigned int) 0.1%; __epoll_pwait 0.1%; ag3.b 0.1%; android.os.LocaleList.get 0.1%; android.util.Pair.equals [DEDUPED] 0.1%; android.view.View.updateDisplayListIfDirty 0.1%
  RenderThread: transfer_max_buffers 58.0%; preempt_schedule_irq 8.7%; _raw_spin_unlock_irq 4.4%; get_user_pages_fast 2.4%; read_hpet 2.0%; [vdso][+bbf] 1.8%; __softirqentry_text_start 1.8%; put_page 1.4%; _raw_spin_unlock_irqrestore 0.9%; exit_to_usermode_loop 0.6%
G42 member-flip [base rp] valid: frames 8, janky 87.5% | total P50/P90/P95/P99 200/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 8) P50/P90/P99 243.9/338.6/350.0 ms, >16.7 75%, >32 75% | main-thread work P50/P90 1.8/6.4 (layout P90 0.1) | RenderThread P50/P90 153.6/191.1 ms | slow UI 3, slow draw 7
FS member-flip-base: frames=8 | UI thread as JankStats (vsync→sync done): >32ms 6, >80ms 6, max 350 | total: >32ms 7, >80ms 7, max 538
  FRAME ui=350 total=538 ms at +303 ms flags=0 [delay 198.5 input 0.1 anim 0.8 layout 0.1 draw 0.7 | rt 191.1]
  FRAME ui=339 total=354 ms at +526 ms flags=0 [delay 125.6 input 0.1 anim 0.3 layout 0.1 draw 1.0 | rt 17.4]
  FRAME ui=279 total=432 ms at +218 ms flags=0 [delay 72.3 input 0.1 anim 0.8 layout 0.1 draw 0.8 | rt 153.6]
  FRAME ui=244 total=450 ms at +45 ms flags=0 [delay 165.6 input 0.1 anim 1.9 layout 0.1 draw 18.4 | rt 206.7]
  FRAME ui=219 total=362 ms at +663 ms flags=0 [delay 200.8 input 0.1 anim 0.0 layout 0.1 draw 0.5 | rt 144.1]
  FRAME ui=161 total=259 ms at +28 ms flags=0 [delay 1.1 input 0.0 anim 3.8 layout 0.2 draw 2.4 | rt 97.9]
  FRAME ui=2 total=171 ms at +12 ms flags=0 [delay 1.6 input 0.1 anim 0.3 layout 0.1 draw 0.0 | rt 169.0]
   (atrace 6.0 s, pid 13908, 109 main-thread slices, no thread states; offset assumed 0)
TR member-flip-base (atrace): doFrame n=8; main-thread CPU per frame: >16ms 6, >32ms 5, >80ms 4, max 212.0 (wall max 212, mostly waiting for the RenderThread: DrawFrame max 207); outside frames: max 0.5 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 212.0 ms (wall 212.0) at +3430 ms | Choreographer#doFrame
      cpu  211.5 / wall  211.5 ms  d1  traversal
        cpu  211.4 / wall  211.4 ms  d2  draw
      self CPU by slice (ms): draw 210.5, AndroidOwner:measureAndLayout 0.7
  FRAME cpu 211.5 ms (wall 211.5) at +3068 ms | Choreographer#doFrame
      cpu  210.3 / wall  210.3 ms  d1  traversal
        cpu  210.2 / wall  210.2 ms  d2  draw
      self CPU by slice (ms): draw 209.5
  FRAME cpu 171.3 ms (wall 171.3) at +2808 ms | Choreographer#doFrame
      cpu  167.3 / wall  167.3 ms  d1  traversal
        cpu  157.0 / wall  157.0 ms  d2  draw
      self CPU by slice (ms): draw 157.0, traversal 10.3, Recomposer:animation 1.4, Choreographer#doFrame 1.1, Compose:recompose 0.8, animation 0.6
      other app threads meanwhile: Jit thread pool: Compiling 72.2; Jit thread pool: JIT compiling java.lang.Object x04.f(java.lang.Object, java. 74.8
  FRAME cpu 149.4 ms (wall 149.4) at +3280 ms | Choreographer#doFrame
      cpu  148.4 / wall  148.4 ms  d1  traversal
        cpu  148.4 / wall  148.4 ms  d2  draw
      self CPU by slice (ms): draw 147.7
  FRAME cpu 78.5 ms (wall 78.5) at +2989 ms | Choreographer#doFrame
      cpu   76.5 / wall   76.5 ms  d1  traversal
        cpu   76.4 / wall   76.4 ms  d2  draw
          cpu   18.4 / wall   18.4 ms  d3  Record View#draw()
            cpu   17.4 / wall   17.4 ms  d4  AndroidOwner:measureAndLayout
              cpu   10.4 / wall   10.4 ms  d5  TextStringSimpleNode::measure
                cpu   10.1 / wall   10.1 ms  d6  TextLayout:initLayout
              cpu    5.3 / wall    5.3 ms  d5  Compose:recompose
      self CPU by slice (ms): draw 58.0, TextLayout:initLayout 10.2, Compose:recompose 5.9, AndroidOwner:measureAndLayout 1.0, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.7, Compose:applyChanges 0.6
      other app threads meanwhile: RenderThread: Shader Compile 4.9; RenderThread: Shader Compile 4.2; RenderThread: Shader Compile 4.2; RenderThread: Shader Compile 4.6; RenderThread: Shader Compile 4.3; Jit thread pool: Compiling 13.2
SP member-flip-base: CPU samples by thread — main 9%, RenderThread 82%, other threads 9%
  main: _raw_spin_unlock_irq 2.3%; read_hpet 2.3%; [vdso][+bbf] 1.3%; art::BuildQuickShadowFrameVisitor::Visit() 0.3%; art::JNI::CallVoidMethodV(_JNIEnv*, _jobject*, _jmethodID*, __va_list_tag*) 0.3%; art::ResolveVerifyAndClinit(art::dex::TypeIndex, art::ArtMethod*, art::Thread*, bool, bool) 0.3%; dv3.O0 0.3%; enumToU(UConverterMBCSTable*, signed char*, int, unsigned int, unsigned int, signed char (*)(void const*, unsi 0.3%; jniGetReferent 0.3%; ln.j 0.3%
  RenderThread: transfer_max_buffers 59.5%; get_user_pages_fast 3.7%; preempt_schedule_irq 3.7%; _raw_spin_unlock_irq 2.7%; [vdso][+bbf] 1.7%; _raw_spin_unlock_irqrestore 1.3%; generate_distance_field_from_image(unsigned char*, unsigned char const*, int, int) (.llvm.2024421842) 1.3%; read_hpet 1.3%; GrProxyProvider::findOrCreateProxyByUniqueKey(GrUniqueKey const&, GrSurfaceOrigin) 0.7%; put_page 0.7%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
member-tilt | new | 3/3 | 48 (46–48) | 96 (93–96) | 97 (93–101) | 150 (150–150) | 150 (150–150) | 141 (122–143) | 65 (56–71) | 0.3 (0.3–0.3) | 1.3 (0.3–1.9) | 0.1 (0.1–0.1) | 150 (149–152)
member-flip | new | 3/3 | 10 (10–11) | 90 (90–91) | 150 (150–250) | 300 (250–350) | 300 (300–350) | 242 (220–329) | 80 (80–82) | 1.0 (0.9–1.3) | 6.9 (5.2–16) | 0.1 (0.1–0.1) | 181 (146–191)
member-tilt | base | 3/4 | 49 (47–49) | 94 (94–94) | 81 (69–93) | 150 (150–150) | 150 (150–150) | 144 (135–144) | 71 (61–72) | 0.3 (0.3–0.3) | 1.2 (1.1–3.4) | 0.1 (0.1–0.1) | 152 (148–153)
member-flip | base | 3/3 | 11 (10–12) | 91 (90–92) | 150 (150–150) | 300 (300–300) | 300 (300–400) | 245 (223–277) | 83 (82–89) | 1.3 (1.2–2.9) | 4.8 (3.8–8.0) | 0.1 (0.1–0.1) | 156 (156–156)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42d_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42d_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 7 | Първи кадър: медиана 1240 мс, последен 1137 мс | Пълно показване: медиана 1549 мс, последно 1247 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 7" text="Първи кадър: медиана 1240 мс, последен 1137 мс" text="Пълно показване: медиана 1549 мс, последно 1247 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['6027', '7490', '7659', '8017', '8188', '8391', '8509', '10321', '11211', '11383', '11954', '12152', '12275', '13908']): 592 in 125 groups
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      14  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      14  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      14  E/eglCodecCommon: glUtilsParamSize: unknow param #
      14  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       8  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       8  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       8  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       8  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
       8  W/BasicSecureTextField: 	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:#)
       8  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6027', '7490', '7659', '8017', '8188', '8391', '8509', '10321', '11211', '11383', '11954', '12152', '12275', '13908']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=47 total=251
== Davey: 13
   davey events=13 max=1257ms median=753ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42d_36x

```
part w42d_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
## w42d_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2956 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 member-tilt [new r1] valid: frames 39, janky 100.0% | total P50/P90/P95/P99 200/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 38) P50/P90/P99 110.9/165.7/207.0 ms, >16.7 95%, >32 89% | main-thread work P50/P90 0.2/0.2 (layout P90 0.0) | RenderThread P50/P90 211.3/238.8 ms | slow UI 0, slow draw 39
G42 member-flip [new r1] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 300/350/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 196.6/285.4/359.6 ms, >16.7 75%, >32 75% | main-thread work P50/P90 1.0/5.1 (layout P90 0.0) | RenderThread P50/P90 178.6/242.1 ms | slow UI 3, slow draw 12
G42 member-tilt [new r2] valid: frames 36, janky 100.0% | total P50/P90/P95/P99 200/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 111.2/153.4/183.7 ms, >16.7 94%, >32 89% | main-thread work P50/P90 0.2/0.2 (layout P90 0.1) | RenderThread P50/P90 215.0/237.9 ms | slow UI 0, slow draw 36
G42 member-flip [new r2] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 200/300/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 171.1/209.6/294.3 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.8/6.5 (layout P90 0.0) | RenderThread P50/P90 165.4/186.1 ms | slow UI 5, slow draw 13
G42 member-tilt [new r3] valid: frames 38, janky 100.0% | total P50/P90/P95/P99 200/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 37) P50/P90/P99 110.2/143.5/157.4 ms, >16.7 95%, >32 89% | main-thread work P50/P90 0.2/0.2 (layout P90 0.0) | RenderThread P50/P90 208.0/240.4 ms | slow UI 2, slow draw 38
G42 member-flip [new r3] valid: frames 13, janky 92.3% | total P50/P90/P95/P99 200/250/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 167.3/217.5/228.9 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.7/4.0 (layout P90 0.0) | RenderThread P50/P90 143.5/205.2 ms | slow UI 7, slow draw 12
G42 member-tilt [new rp] valid: frames 37, janky 97.3% | total P50/P90/P95/P99 200/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 36) P50/P90/P99 114.1/162.6/205.4 ms, >16.7 97%, >32 89% | main-thread work P50/P90 0.2/0.2 (layout P90 0.0) | RenderThread P50/P90 209.0/244.0 ms | slow UI 2, slow draw 36
FS member-tilt-new: frames=36 | UI thread as JankStats (vsync→sync done): >32ms 32, >80ms 24, max 205 | total: >32ms 36, >80ms 36, max 380
  FRAME ui=205 total=349 ms at +1150 ms flags=0 [delay 0.2 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 143.7]
  FRAME ui=184 total=378 ms at +367 ms flags=0 [delay 0.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 195.1]
  FRAME ui=172 total=365 ms at +1417 ms flags=0 [delay 0.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 193.6]
  FRAME ui=163 total=380 ms at +3633 ms flags=0 [delay 0.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 220.9]
  FRAME ui=155 total=328 ms at +2917 ms flags=0 [delay 0.3 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 173.8]
  FRAME ui=146 total=360 ms at +2300 ms flags=0 [delay 0.3 input 0.0 anim 0.0 layout 0.0 draw 2.0 | rt 213.7]
  FRAME ui=146 total=355 ms at +4050 ms flags=0 [delay 0.4 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 209.0]
  FRAME ui=146 total=293 ms at +67 ms flags=0 [delay 1.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 147.3]
   (trace 8.7 s, pid 7412, 417 main-thread slices / 96 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-tilt-new (perfetto): doFrame n=41; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.5 (wall max 206, mostly waiting for the RenderThread: DrawFrame max 217); outside frames: max 4.5 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 64/cpu 2, ui 28/cpu 0, ui 59/cpu 0, ui 117/cpu 0, ui 88/cpu 0, ui 23/cpu 0, ui 115/cpu 0, ui 184/cpu 0
SP member-tilt-new: CPU samples by thread — main 0%, RenderThread 96%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 76.0%; internal_get_user_pages_fast 9.8%; preempt_schedule_irq 6.0%; unpin_user_pages 3.0%; mod_node_page_state 1.0%
G42 member-flip [new rp] valid: frames 14, janky 92.9% | total P50/P90/P95/P99 200/250/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 168.1/188.0/198.2 ms, >16.7 86%, >32 86% | main-thread work P50/P90 0.9/8.5 (layout P90 0.0) | RenderThread P50/P90 140.5/152.9 ms | slow UI 4, slow draw 13
FS member-flip-new: frames=14 | UI thread as JankStats (vsync→sync done): >32ms 12, >80ms 11, max 198 | total: >32ms 14, >80ms 14, max 330
  FRAME ui=198 total=283 ms at +183 ms flags=0 [delay 43.8 input 0.0 anim 1.2 layout 0.0 draw 8.4 | rt 85.1]
  FRAME ui=188 total=328 ms at +233 ms flags=0 [delay 150.5 input 0.0 anim 0.4 layout 0.0 draw 0.6 | rt 140.5]
  FRAME ui=181 total=320 ms at +517 ms flags=0 [delay 85.3 input 0.0 anim 7.8 layout 0.0 draw 0.7 | rt 138.8]
  FRAME ui=177 total=330 ms at +50 ms flags=0 [delay 118.6 input 0.0 anim 3.5 layout 0.0 draw 0.3 | rt 152.9]
  FRAME ui=173 total=325 ms at +700 ms flags=0 [delay 86.0 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 152.3]
  FRAME ui=169 total=312 ms at +800 ms flags=0 [delay 73.7 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 143.2]
  FRAME ui=168 total=316 ms at +433 ms flags=0 [delay 72.7 input 0.0 anim 0.5 layout 0.0 draw 0.5 | rt 148.4]
  FRAME ui=168 total=314 ms at +617 ms flags=0 [delay 82.2 input 0.0 anim 0.2 layout 0.0 draw 0.7 | rt 145.8]
   (trace 7.0 s, pid 7412, 296 main-thread slices / 87 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-flip-new (perfetto): doFrame n=24; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 9.6 (wall max 156, mostly waiting for the RenderThread: DrawFrame max 147); outside frames: max 0.5 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 198/cpu 10, ui 188/cpu 5, ui 177/cpu 4, ui 3/cpu 2, ui 106/cpu 1, ui 181/cpu 1, ui 168/cpu 1, ui 168/cpu 1
SP member-flip-new: CPU samples by thread — main 0%, RenderThread 90%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 64.2%; preempt_schedule_irq 12.5%; internal_get_user_pages_fast 9.8%; unpin_user_pages 2.3%; mod_node_page_state 1.0%; finish_task_switch 0.8%
## w42d_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2944 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42d_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42d_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42d_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 member-tilt [base r1] valid: frames 39, janky 100.0% | total P50/P90/P95/P99 200/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 38) P50/P90/P99 93.4/156.2/224.0 ms, >16.7 92%, >32 89% | main-thread work P50/P90 0.2/0.2 (layout P90 0.0) | RenderThread P50/P90 207.5/238.0 ms | slow UI 2, slow draw 39
G42 member-flip [base r1] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 250/300/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 175.0/246.4/296.8 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.7/6.0 (layout P90 0.0) | RenderThread P50/P90 166.7/190.5 ms | slow UI 8, slow draw 13
G42 member-tilt [base r2] valid: frames 37, janky 100.0% | total P50/P90/P95/P99 200/200/250/300 ms | GPU P50/P90 4950/4950 | UI thread (last 36) P50/P90/P99 101.6/153.8/172.3 ms, >16.7 97%, >32 94% | main-thread work P50/P90 0.2/0.2 (layout P90 0.0) | RenderThread P50/P90 210.0/242.5 ms | slow UI 3, slow draw 37
G42 member-flip [base r2] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 200/300/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 158.4/224.0/236.6 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.8/6.1 (layout P90 0.1) | RenderThread P50/P90 174.5/193.6 ms | slow UI 5, slow draw 13
G42 member-tilt [base r3] valid: frames 36, janky 100.0% | total P50/P90/P95/P99 200/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 93.3/143.2/191.8 ms, >16.7 80%, >32 74% | main-thread work P50/P90 0.2/0.2 (layout P90 0.0) | RenderThread P50/P90 207.7/235.8 ms | slow UI 0, slow draw 36
G42 member-flip [base r3] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 200/250/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 169.0/202.0/291.7 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.7/5.4 (layout P90 0.1) | RenderThread P50/P90 148.0/189.1 ms | slow UI 5, slow draw 13
G42 member-tilt [base rp] valid: frames 38, janky 100.0% | total P50/P90/P95/P99 200/200/200/200 ms | GPU P50/P90 4950/4950 | UI thread (last 38) P50/P90/P99 106.3/125.0/145.0 ms, >16.7 95%, >32 95% | main-thread work P50/P90 0.2/0.2 (layout P90 0.0) | RenderThread P50/P90 201.4/230.3 ms | slow UI 1, slow draw 38
FS member-tilt-base: frames=38 | UI thread as JankStats (vsync→sync done): >32ms 36, >80ms 31, max 145 | total: >32ms 38, >80ms 37, max 373
  FRAME ui=145 total=309 ms at +3100 ms flags=0 [delay 0.8 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 163.9]
  FRAME ui=140 total=373 ms at +217 ms flags=0 [delay 0.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 233.2]
  FRAME ui=138 total=341 ms at +383 ms flags=0 [delay 2.6 input 0.0 anim 0.0 layout 0.1 draw 0.2 | rt 203.7]
  FRAME ui=133 total=352 ms at +1500 ms flags=0 [delay 1.0 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 219.2]
  FRAME ui=125 total=301 ms at +767 ms flags=0 [delay 0.9 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 176.4]
  FRAME ui=124 total=347 ms at +2250 ms flags=0 [delay 0.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 222.8]
  FRAME ui=123 total=309 ms at +1767 ms flags=0 [delay 2.3 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 186.7]
  FRAME ui=121 total=311 ms at +2517 ms flags=0 [delay 0.8 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 189.7]
   (trace 8.7 s, pid 11045, 421 main-thread slices / 94 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-tilt-base (perfetto): doFrame n=41; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 3.3 (wall max 161, mostly waiting for the RenderThread: DrawFrame max 178); outside frames: max 2.5 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 53/cpu 3, ui 94/cpu 3, ui 125/cpu 0, ui 80/cpu 0, ui 138/cpu 0, ui 120/cpu 0, ui 0/cpu 0, ui 133/cpu 0
SP member-tilt-base: CPU samples by thread — main 0%, RenderThread 96%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 77.4%; internal_get_user_pages_fast 10.0%; preempt_schedule_irq 3.7%; unpin_user_pages 3.2%; mod_node_page_state 0.7%; finish_task_switch 0.5%
G42 member-flip [base rp] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 150/250/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 124.0/215.6/235.3 ms, >16.7 85%, >32 85% | main-thread work P50/P90 1.1/7.6 (layout P90 0.0) | RenderThread P50/P90 155.1/177.7 ms | slow UI 5, slow draw 13
FS member-flip-base: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 11, max 235 | total: >32ms 13, >80ms 12, max 370
  FRAME ui=235 total=333 ms at +167 ms flags=0 [delay 86.1 input 0.0 anim 1.3 layout 0.0 draw 7.8 | rt 99.4]
  FRAME ui=216 total=370 ms at +617 ms flags=0 [delay 214.6 input 0.0 anim 0.3 layout 0.0 draw 0.6 | rt 154.6]
  FRAME ui=201 total=350 ms at +50 ms flags=0 [delay 105.4 input 0.0 anim 2.3 layout 0.0 draw 0.3 | rt 149.1]
  FRAME ui=184 total=340 ms at +550 ms flags=0 [delay 66.0 input 0.0 anim 0.1 layout 0.0 draw 1.3 | rt 156.2]
  FRAME ui=184 total=341 ms at +267 ms flags=0 [delay 134.3 input 0.0 anim 0.3 layout 0.0 draw 0.5 | rt 159.0]
  FRAME ui=165 total=343 ms at +450 ms flags=0 [delay 97.8 input 0.0 anim 0.5 layout 0.0 draw 7.0 | rt 177.7]
  FRAME ui=124 total=284 ms at +417 ms flags=0 [delay 32.0 input 0.0 anim 0.5 layout 0.0 draw 0.6 | rt 159.9]
  FRAME ui=119 total=283 ms at +33 ms flags=0 [delay 0.2 input 0.0 anim 0.4 layout 0.0 draw 0.1 | rt 163.9]
   (trace 7.0 s, pid 11045, 272 main-thread slices / 83 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-flip-base (perfetto): doFrame n=21; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 6.4 (wall max 212, mostly waiting for the RenderThread: DrawFrame max 135); outside frames: max 0.6 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 165/cpu 7, ui 184/cpu 5, ui 235/cpu 5, ui 3/cpu 3, ui 216/cpu 1, ui 184/cpu 1, ui 124/cpu 1, ui 201/cpu 1
SP member-flip-base: CPU samples by thread — main 0%, RenderThread 91%, other threads 2%
  main: 
  RenderThread: goldfish_pipe_read_write 71.8%; internal_get_user_pages_fast 7.6%; preempt_schedule_irq 5.6%; unpin_user_pages 3.7%; mod_node_page_state 0.7%; _raw_spin_unlock_irqrestore 0.4%; exit_to_user_mode_loop 0.4%; read 0.4%; vfs_read 0.4%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
member-tilt | new | 3/3 | 38 (36–39) | 100 (100–100) | 200 (200–200) | 200 (200–200) | 250 (250–250) | 153 (144–166) | 95 (94–95) | 0.2 (0.2–0.2) | 0.2 (0.2–0.2) | 0.0 (0.0–0.1) | 239 (238–240)
member-flip | new | 3/3 | 13 (12–13) | 100 (92–100) | 200 (200–300) | 300 (250–350) | 300 (300–350) | 218 (210–285) | 85 (75–85) | 0.8 (0.7–1.0) | 5.1 (4.0–6.5) | 0.0 (0.0–0.0) | 205 (186–242)
member-tilt | base | 3/3 | 37 (36–39) | 100 (100–100) | 200 (200–200) | 200 (200–200) | 250 (250–300) | 154 (143–156) | 92 (80–97) | 0.2 (0.2–0.2) | 0.2 (0.2–0.2) | 0.0 (0.0–0.0) | 238 (236–242)
member-flip | base | 3/3 | 13 (13–13) | 100 (100–100) | 200 (200–250) | 300 (250–300) | 300 (300–350) | 224 (202–246) | 85 (85–85) | 0.7 (0.7–0.8) | 6.0 (5.4–6.1) | 0.1 (0.0–0.1) | 190 (189–194)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42d_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42d_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1517 мс, последен 1487 мс | Пълно показване: медиана 1612 мс, последно 1519 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1517 мс, последен 1487 мс" text="Пълно показване: медиана 1612 мс, последно 1519 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4689', '6171', '6421', '6801', '7036', '7263', '7412', '9101', '9924', '10108', '10687', '10909', '11045']): 1405 in 163 groups
     280  W/Codec2Client: query -- param skipped: index = #.
     189  W/ColorUtils: expected specified color aspects (#:#:#:#)
      85  W/HWUI: Image decoding logging dropped!
      70  E/MediaCodec: Media Quality Service not found.
      70  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      70  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      26  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      23  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      13  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      13  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      12  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       6  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       6  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4689', '6171', '6421', '6801', '7036', '7263', '7412', '9101', '9924', '10108', '10687', '10909', '11045']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 14
   skipped-frames events=14 max=105 total=803
== Davey: 34
   davey events=34 max=1662ms median=816ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42f_26

```
part w42f_26; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-25 16:25:27  4882  4882 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## F1. Update from 1.2.60: the news channel (news_sound, importance 3, with sound) and no old „news“
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CHANNELS 1.2.60: UPDATES(importance 2, sound content://settings/system/notification_s, deleted false); RETAIL_MODE(importance 2, sound content://settings/system/notification_s, deleted false); CAR_MODE(importance 2, sound content://settings/system/notification_s, deleted false); VIRTUAL_KEYBOARD(importance 2, sound content://settings/system/notification_s, deleted false); SECURITY(importance 2, sound content://settings/system/notification_s, deleted false); NETWORK_AVAILABLE(importance 2, sound content://settings/system/notification_s, deleted false); ALERTS(importance 3, sound content://settings/system/notification_s, deleted false); digest(importance 2, sound content://settings/system/notification_s, deleted false); events(importance 3, sound content://settings/system/notification_s, deleted false); holidays(importance 3, sound content://settings/system/notification_s, deleted false); messages(importance 3, sound content://settings/system/notification_s, deleted false); news(importance 2, sound content://settings/system/notification_s, deleted false); loans(importance 4, sound content://settings/system/notification_s, deleted false); library(importance 3, sound content://settings/system/notification_s, deleted false); messages_important(importance 4, sound content://settings/system/notification_s, deleted false); member_dues(importance 3, sound content://settings/system/notification_s, deleted false)
UPDATE to 1.2.62 (adb install -r, data kept): Success;  versionName=1.2.62-dev
CHANNELS 1.2.62 after the update: UPDATES(importance 2, sound content://settings/system/notification_s, deleted false); RETAIL_MODE(importance 2, sound content://settings/system/notification_s, deleted false); CAR_MODE(importance 2, sound content://settings/system/notification_s, deleted false); VIRTUAL_KEYBOARD(importance 2, sound content://settings/system/notification_s, deleted false); SECURITY(importance 2, sound content://settings/system/notification_s, deleted false); NETWORK_AVAILABLE(importance 2, sound content://settings/system/notification_s, deleted false); ALERTS(importance 3, sound content://settings/system/notification_s, deleted false); digest(importance 2, sound content://settings/system/notification_s, deleted false); events(importance 3, sound content://settings/system/notification_s, deleted false); holidays(importance 3, sound content://settings/system/notification_s, deleted false); messages(importance 3, sound content://settings/system/notification_s, deleted false); news(importance 2, sound content://settings/system/notification_s, deleted true); loans(importance 4, sound content://settings/system/notification_s, deleted false); library(importance 3, sound content://settings/system/notification_s, deleted false); reader_card(importance 3, sound content://settings/system/notification_s, deleted false); news_sound(importance 3, sound content://settings/system/notification_s, deleted false); messages_important(importance 4, sound content://settings/system/
CHECK news channel: PASS (news_sound importance 3 present; old „news“ gone or deleted)
## F2. The demo reader; a horizontal swipe on the ONE card (no member yet) — does it end as a tap?
## W. First launch and warm-up
first-install catalogue results after 1669 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
SWIPE lone-card-300: start (918,422) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-300 (300 ms): no tap; wallet [none (no switch)] → [none (no switch)]; screen content cad74666 → cad74666
SWIPE lone-card-700: start (918,422) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-700 (700 ms): no tap; wallet [none (no switch)] → [none (no switch)]; screen content cad74666 → cad74666
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Бал на чувствата Най-доброто парти праве」)
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
MEMBER42 new: wallet switch library
MEMBER: wallet [library]
## F3. The tabs of „Моето“ keep their place
CHECK tabs keep place: Четене → Home tab → back [Четене]; app to background → back [Четене] → PASS
CHECK tabs keep place: Профил → Каталог → back [Профил] → PASS
## F4. The wallet swipe and the carousel swipe: no stolen gesture, no tap at the end
AT my-wallet [new] swipe start (918,684): View[] > View[] > View[c] > View[] > Button[]
SWIPE wallet-300: start (918,684) is on: View[] > View[] > View[c] > View[] > Button[]
SWIPE wallet-300 (300 ms): no tap; wallet [library] → [centre]; screen content 312d65fa → 02700fc4
AT my-wallet [new] swipe start (918,724): View[] > View[] > View[c] > View[]「Членска карта. НЧ „Васил Левски – 1922“.」 > Button[]
SWIPE wallet-700: start (918,724) is on: View[] > View[] > View[c] > View[]「Членска карта. НЧ „Васил Левски – 1922“.」 > Button[]
SWIPE wallet-700 (700 ms): no tap; wallet [centre] → [library]; screen content 02700fc4 → 14ed5c53
SWIPE carousel: NOT RUN — no carousel row on screen (header []; texts with чета/прочета: ; rows: )
## F5. The bottom bar: the catalogue LIST, a tab switch while hidden, news; touch exploration
BAR catalogue list (chip „Полица“ not selected): top [VISIBLE (y 2190–2232)]
CHECK bar catalogue list: after scrolling down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2190–2232)] (VISIBLE expected) → PASS
  tab switch while hidden (the pinned-shortcut intent for „Новини“ — ACTION_VIEW takes only https site links): Status: ok 
CHECK bar after a tab switch while hidden (pinned shortcut to „Новини“): before [HIDDEN (not in the tree)], after [VISIBLE (y 2190–2232)] on [text="Новини" text="Календар" text="Търси в новините" ] → PASS
CHECK bar after switching tabs from a scrolled list: hidden [HIDDEN (not in the tree)] → (shown, „Новини“) [VISIBLE (y 2190–2232)] → back to the scrolled catalogue [VISIBLE (y 2190–2232)] → PASS
CHECK bar after Back while hidden: [HIDDEN (not in the tree)] → [VISIBLE (y 2190–2232)] on [text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непр]
CHECK bar news: after scrolling down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2190–2232)] (VISIBLE expected) → PASS
CHECK bar with touch exploration: API 26 — checked on API 36 only (the mouse-wheel scroll needs API 33+; a finger swipe is taken by touch exploration)
## F6. „Удължи всички“ with the demo reader (DemoInvLibServices: answered inside the app) and „В календара“
LOANS screen: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" 
LOANS: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Отпред: Библиотека" content-desc="Читателска карта. Изтича след 6 дни. Валидна до 31 
CHECK renew all: NOT SHOWN — „Удължи всички“ not on the loans screen (needs ≥ 2 renewable loans): text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
LOANS screen: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" 
CHECK „В календара“: NOT FOUND on the loans screen
## F7. Tooltip on long press does not press the button (the save button of the first news row; the search button)
CHECK tooltip long press (news save): popup windows right after [0]; the button before [content-desc="Запази: Коледно тържество събра приятели и самодейци в читалището в Яворец"] after [content-desc="Запази: Коледно тържество събра приятели и самодейци в читалището в Яворец"] → PASS (not pressed)
CHECK tooltip long press (search): popup windows [0]; screen [text="Новини" text="Календар" text="Търси в новините" ] 8507d907 → [text="Новини" text="Календар" text="Търси в новините" ] 8507d907 → unchanged → PASS (not pressed)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42f_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42f_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: няма | Първи старт след обновяването | Първи кадър 1000 мс, пълно показване 1292 мс | Студен старт · 4 | Първи кадър: медиана 992 мс, последен 1020 мс | Пълно показване: медиана 1320 мс, последно 1272 мс | Топъл старт · 1 | 
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1000 мс, пълно показване 1292 мс" text="Студен старт · 4" text="Първи кадър: медиана 992 мс, последен 1020 мс" text="Пълно показване: медиана 1320 мс, последно 1272 мс" text="Топъл старт · 1" text="Първи кадър: медиана 159 мс, последен 159 мс" text="Насечени кадри по екрани" text="my: 71,8 % от 174 кадъра · най-бавен 420 мс" text="CPU време на кадъра (без видеокартата): средно 236 мс, най-бавен 536 мс" text="home: 27,6 % от 239 кадъра · най-бавен 717 мс" text
APP W/E lines (pids ['5639', '5988', '6099', '7010', '8556', '8881', '9044']): 250 in 78 groups
       7  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       7  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  E/ResourceType: Style contains key with bad entry: #
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/BasicSecureTextField: 	at po#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       3  W/BasicSecureTextField: 	at d#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at r#.invoke(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at d#.invoke(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at if#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at t#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at d#.e(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at d#.f(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at wa.invoke(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at a#.C(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at cl#.n(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at k#.j(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at lm#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at al#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at k#.B(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at qh#.m(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at lh#.V(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at cx#.invoke(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5639', '5988', '6099', '7010', '8556', '8881', '9044']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=46 total=188
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42f_36x

```
part w42f_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
## F1. Update from 1.2.60: the news channel (news_sound, importance 3, with sound) and no old „news“
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CHANNELS 1.2.60: phone_feedback(importance 2, sound null, deleted false); phone_default(importance 3, sound content://settings/system/notification_s, deleted false); NETWORK_STATUS(importance 2, sound content://settings/system/notification_s, deleted false); PHYSICAL_KEYBOARD(importance 2, sound content://settings/system/notification_s, deleted false); HEAVY_WEIGHT_APP(importance 3, sound null, deleted false); ACCOUNT(importance 2, sound content://settings/system/notification_s, deleted false); DEVICE_ADMIN_ALERTS(importance 4, sound content://settings/system/notification_s, deleted false); ACCESSIBILITY_SECURITY_POLICY(importance 2, sound content://settings/system/notification_s, deleted false); FOREGROUND_SERVICE(importance 2, sound content://settings/system/notification_s, deleted false); USB(importance 1, sound content://settings/system/notification_s, deleted false); VPN(importance 2, sound content://settings/system/notification_s, deleted false); TIME(importance 3, sound content://settings/system/notification_s, deleted false); safety_center_recommendation(importance 3, sound content://settings/system/notification_s, deleted false); UPDATES(importance 2, sound content://settings/system/notification_s, deleted false); safety_center_information(importance 2, sound content://settings/system/notification_s, deleted false); RETAIL_MODE(importance 2, sound content://settings/system/notification_s, deleted false); CAR_MODE(importance 2, sound content://settings/system/notifica
UPDATE to 1.2.62 (adb install -r, data kept): Success;  versionName=1.2.62-dev
CHANNELS 1.2.62 after the update: phone_feedback(importance 2, sound null, deleted false); phone_default(importance 3, sound content://settings/system/notification_s, deleted false); NETWORK_STATUS(importance 2, sound content://settings/system/notification_s, deleted false); PHYSICAL_KEYBOARD(importance 2, sound content://settings/system/notification_s, deleted false); HEAVY_WEIGHT_APP(importance 3, sound null, deleted false); ACCOUNT(importance 2, sound content://settings/system/notification_s, deleted false); DEVICE_ADMIN_ALERTS(importance 4, sound content://settings/system/notification_s, deleted false); ACCESSIBILITY_SECURITY_POLICY(importance 2, sound content://settings/system/notification_s, deleted false); FOREGROUND_SERVICE(importance 2, sound content://settings/system/notification_s, deleted false); USB(importance 1, sound content://settings/system/notification_s, deleted false); VPN(importance 2, sound content://settings/system/notification_s, deleted false); TIME(importance 3, sound content://settings/system/notification_s, deleted false); safety_center_recommendation(importance 3, sound content://settings/system/notification_s, deleted false); UPDATES(importance 2, sound content://settings/system/notification_s, deleted false); safety_center_information(importance 2, sound content://settings/system/notification_s, deleted false); RETAIL_MODE(importance 2, sound content://settings/system/notification_s, deleted false); CAR_MODE(importance 2, sound content://setting
CHECK news channel: PASS (news_sound importance 3 present; old „news“ gone or deleted)
## F2. The demo reader; a horizontal swipe on the ONE card (no member yet) — does it end as a tap?
## W. First launch and warm-up
first-install catalogue results after 5719 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
SWIPE lone-card-300: start (918,487) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-300 (300 ms): no tap; wallet [none (no switch)] → [none (no switch)]; screen content cad74666 → cad74666
SWIPE lone-card-700: start (918,487) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-700 (700 ms): no tap; wallet [none (no switch)] → [none (no switch)]; screen content cad74666 → cad74666
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Аз обичам Ню Йорк」)
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Потър, Александра」)
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
MEMBER42 new: wallet switch library
MEMBER: wallet [library]
## F3. The tabs of „Моето“ keep their place
CHECK tabs keep place: Четене → Home tab → back [Четене]; app to background → back [Четене] → PASS
CHECK tabs keep place: Профил → Каталог → back [Профил] → PASS
## F4. The wallet swipe and the carousel swipe: no stolen gesture, no tap at the end
AT my-wallet [new] swipe start (918,749): View[] > View[] > View[c] > View[] > Button[]
SWIPE wallet-300: start (918,749) is on: View[] > View[] > View[c] > View[] > Button[]
SWIPE wallet-300 (300 ms): no tap; wallet [library] → [library]; screen content 312d65fa → 312d65fa
AT my-wallet [new] swipe start (918,749): View[] > View[] > View[c] > View[] > Button[]
SWIPE wallet-700: start (918,749) is on: View[] > View[] > View[c] > View[] > Button[]
SWIPE wallet-700 (700 ms): no tap; wallet [library] → [centre]; screen content 312d65fa → 02700fc4
SWIPE carousel: NOT RUN — no carousel row on screen (header []; texts with чета/прочета: ; rows: )
## F5. The bottom bar: the catalogue LIST, a tab switch while hidden, news; touch exploration
BAR catalogue list (chip „Полица“ not selected): top [VISIBLE (y 2253–2295)]
CHECK bar catalogue list: after scrolling down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2253–2295)] (VISIBLE expected) → PASS
  tab switch while hidden (the pinned-shortcut intent for „Новини“ — ACTION_VIEW takes only https site links): Status: ok 
CHECK bar after a tab switch while hidden (pinned shortcut to „Новини“): before [HIDDEN (not in the tree)], after [VISIBLE (y 2253–2295)] on [text="Новини" text="Календар" text="Търси в новините" ] → PASS
CHECK bar after switching tabs from a scrolled list: hidden [HIDDEN (not in the tree)] → (shown, „Новини“) [VISIBLE (y 2253–2295)] → back to the scrolled catalogue [VISIBLE (y 2253–2295)] → PASS
CHECK bar after Back while hidden: [HIDDEN (not in the tree)] → [VISIBLE (y 2253–2295)] on [text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непр]
CHECK bar news: after scrolling down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2253–2295)] (VISIBLE expected) → PASS
BAR control (mouse wheel, no TalkBack): [HIDDEN (not in the tree)], the list moved aed82e31 → b0fee2cb (must be HIDDEN for the next check to mean anything)
A11Y service: 12-25 16:46:18.463 12522 12522 I PCA11Y  : connected flags=80
touch exploration true: touchExplorationEnabled=true
CHECK bar with touch exploration (as TalkBack): [HIDDEN (not in the tree)], the list moved aed82e31 → 56318aab → FAIL
touch exploration false: touchExplorationEnabled=false
## F6. „Удължи всички“ with the demo reader (DemoInvLibServices: answered inside the app) and „В календара“
WARN: tab bar not reached
LOANS screen: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" 
LOANS: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище" content-desc="Читателска карта. Изтича след 6 дни. Валидна до 31 декември 2026 г.. Как се подновява
CHECK renew all: NOT SHOWN — „Удължи всички“ not on the loans screen (needs ≥ 2 renewable loans): text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
LOANS screen: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" 
CHECK „В календара“: NOT FOUND on the loans screen
## F7. Tooltip on long press does not press the button (the save button of the first news row; the search button)
CHECK tooltip long press (news save): popup windows right after [0]; the button before [content-desc="Запази: Коледно тържество събра приятели и самодейци в читалището в Яворец"] after [content-desc="Запази: Коледно тържество събра приятели и самодейци в читалището в Яворец"] → PASS (not pressed)
CHECK tooltip long press (search): popup windows [0]; screen [text="Новини" text="Календар" text="Търси в новините" ] 8507d907 → [text="Новини" text="Календар" text="Търси в новините" ] 8507d907 → unchanged → PASS (not pressed)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42f_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=2; FATAL lines 0, ANR lines 3, app process deaths 0
W30C w42f_36x app FATAL blocks: 0; ANR of the app: 0
12-25 16:25:48.830   584  2576 E ActivityManager: ANR in com.google.android.as
12-25 16:25:48.830   584  2576 E ActivityManager: PID: 1646
12-25 16:25:48.830   584  2576 E ActivityManager: Reason: No response to onStartJob
--
12-25 16:26:47.708   584  4181 E ActivityManager: ANR in com.google.android.gms.persistent
12-25 16:26:47.708   584  4181 E ActivityManager: PID: 1339
12-25 16:26:47.708   584  4181 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-25 16:27:42.289   584  5080 E ActivityManager: ANR in com.google.android.gms.persistent
12-25 16:27:42.289   584  5080 E ActivityManager: PID: 4366
12-25 16:27:42.289   584  5080 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: чака | Първи старт след обновяването | Първи кадър 4636 мс, пълно показване 5987 мс | Студен старт · 5 | Първи кадър: медиана 5702 мс, последен 5756 мс | Пълно показване: медиана 6393 мс, последно 6456 мс | Топъл старт · 1 |
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 4636 мс, пълно показване 5987 мс" text="Студен старт · 5" text="Първи кадър: медиана 5702 мс, последен 5756 мс" text="Пълно показване: медиана 6393 мс, последно 6456 мс" text="Топъл старт · 1" text="Първи кадър: медиана 1566 мс, последен 1566 мс" text="Насечени кадри по екрани" text="home: 0,0 % от 138 кадъра · най-бавен 2398 мс" text="CPU време на кадъра (без видеокартата): средно 634 мс, най-бавен 3521 мс" text="my: 0,0 % от 92 кадъра · най-бавен 837 мс" te
APP W/E lines (pids ['4104', '5099', '5315', '7169', '8704', '9092', '9299', '13011']): 988 in 112 groups
     202  W/Codec2Client: query -- param skipped: index = #.
     146  W/ColorUtils: expected specified color aspects (#:#:#:#)
      58  W/HWUI: Image decoding logging dropped!
      51  E/MediaCodec: Media Quality Service not found.
      51  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      51  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       9  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       9  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/HWUI: Unknown dataspace #
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at t#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at mw#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at hh#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at nw#.O#(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at nw#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at q#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at wg#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@cc#a
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4104', '5099', '5315', '7169', '8704', '9092', '9299', '13011']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 102
   skipped-frames events=102 max=271 total=4864
== Davey: 750
   davey events=750 max=3571ms median=856ms
== NativeLink: 7
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 3 block(s) {'ANR': 3} → crashes.txt
```

## w42k_28

```
part w42k_28; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
simpleperf: simpleperf I command.cpp:131] Simpleperf version 1.74f2a594236e
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
## w42k_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1835 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [new r1] valid: frames 95, janky 88.4% | total P50/P90/P95/P99 57/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 95) P50/P90/P99 71.7/99.7/131.4 ms, >16.7 77%, >32 77% | main-thread work P50/P90 2.1/9.2 (layout P90 0.1) | RenderThread P50/P90 36.9/83.4 ms | slow UI 36, slow draw 70
G42 cat-shelf [new r1] valid: frames 114, janky 95.6% | total P50/P90/P95/P99 69/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 114) P50/P90/P99 91.3/112.7/144.7 ms, >16.7 89%, >32 88% | main-thread work P50/P90 0.7/5.2 (layout P90 0.1) | RenderThread P50/P90 51.0/91.2 ms | slow UI 48, slow draw 90
G42 cat-fling [new r2] valid: frames 98, janky 90.8% | total P50/P90/P95/P99 61/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 98) P50/P90/P99 72.2/102.6/129.1 ms, >16.7 77%, >32 77% | main-thread work P50/P90 1.2/7.3 (layout P90 0.1) | RenderThread P50/P90 33.4/79.6 ms | slow UI 35, slow draw 69
G42 cat-shelf [new r2] valid: frames 120, janky 96.7% | total P50/P90/P95/P99 77/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 86.4/112.9/132.3 ms, >16.7 91%, >32 91% | main-thread work P50/P90 0.6/2.9 (layout P90 0.1) | RenderThread P50/P90 58.5/91.4 ms | slow UI 43, slow draw 97
G42 cat-fling [new r3] valid: frames 68, janky 83.8% | total P50/P90/P95/P99 57/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 68) P50/P90/P99 55.7/94.0/117.1 ms, >16.7 65%, >32 63% | main-thread work P50/P90 2.2/7.0 (layout P90 0.1) | RenderThread P50/P90 49.8/87.1 ms | slow UI 18, slow draw 53
G42 cat-shelf [new r3] valid: frames 107, janky 92.5% | total P50/P90/P95/P99 73/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 107) P50/P90/P99 91.2/117.3/148.4 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.6/3.1 (layout P90 0.1) | RenderThread P50/P90 53.4/94.3 ms | slow UI 34, slow draw 88
G42 cat-fling [new rp] valid: frames 70, janky 85.7% | total P50/P90/P95/P99 69/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 70) P50/P90/P99 72.2/107.8/121.4 ms, >16.7 69%, >32 66% | main-thread work P50/P90 3.7/9.2 (layout P90 0.6) | RenderThread P50/P90 44.3/94.1 ms | slow UI 31, slow draw 56
FS cat-fling-new: frames=70 | UI thread as JankStats (vsync→sync done): >32ms 46, >80ms 28, max 129 | total: >32ms 60, >80ms 53, max 212
  FRAME ui=129 total=138 ms at +8305 ms flags=0 [delay 19.9 input 0.8 anim 4.2 layout 0.1 draw 0.3 | rt 44.3]
  FRAME ui=121 total=212 ms at +8323 ms flags=0 [delay 103.7 input 0.1 anim 2.6 layout 0.1 draw 4.6 | rt 91.3]
  FRAME ui=121 total=192 ms at +1071 ms flags=0 [delay 91.1 input 0.1 anim 1.5 layout 0.1 draw 0.3 | rt 75.1]
  FRAME ui=113 total=202 ms at +162 ms flags=0 [delay 108.8 input 0.1 anim 1.1 layout 0.1 draw 0.2 | rt 88.8]
  FRAME ui=112 total=144 ms at +4516 ms flags=0 [delay 51.8 input 0.6 anim 1.3 layout 0.1 draw 2.0 | rt 31.9]
  FRAME ui=108 total=206 ms at +6446 ms flags=0 [delay 106.7 input 0.1 anim 0.7 layout 0.2 draw 0.2 | rt 98.0]
  FRAME ui=108 total=136 ms at +1051 ms flags=0 [delay 11.9 input 6.9 anim 21.1 layout 0.1 draw 1.2 | rt 27.7]
  FRAME ui=108 total=138 ms at +5533 ms flags=0 [delay 14.5 input 0.1 anim 0.5 layout 0.1 draw 0.2 | rt 31.1]
   (atrace 13.0 s, pid 7788, 1550 main-thread slices, no thread states; offset assumed 0)
TR cat-fling-new (atrace): doFrame n=78; main-thread CPU per frame: >16ms 37, >32ms 33, >80ms 18, max 124.1 (wall max 124, mostly waiting for the RenderThread: DrawFrame max 104); outside frames: max 8.4 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 124.1 ms (wall 124.1) at +1983 ms | Choreographer#doFrame
      cpu  122.7 / wall  122.7 ms  d1  traversal
        cpu  122.7 / wall  122.7 ms  d2  draw
      self CPU by slice (ms): draw 122.3, Recomposer:animation 1.0
  FRAME cpu 119.7 ms (wall 119.7) at +8266 ms | Choreographer#doFrame
      cpu   10.9 / wall   10.9 ms  d1  animation
        cpu    9.6 / wall    9.6 ms  d2  AndroidOwner:measureAndLayout
      cpu  107.4 / wall  107.4 ms  d1  traversal
        cpu  106.3 / wall  106.3 ms  d2  draw
      self CPU by slice (ms): draw 103.9, AndroidOwner:measureAndLayout 3.8, TextStringSimpleNode::measure 2.2, AndroidOwner:draw 2.2, Compose:recompose 1.2, traversal 1.1, input 1.0, Compose:unobserve 0.8
  FRAME cpu 107.3 ms (wall 107.3) at +5544 ms | Choreographer#doFrame
      cpu  103.9 / wall  103.9 ms  d1  traversal
        cpu  103.7 / wall  103.7 ms  d2  draw
      self CPU by slice (ms): draw 103.5, Choreographer#doFrame 2.2, Recomposer:animation 0.9
  FRAME cpu 106.6 ms (wall 106.6) at +10285 ms | Choreographer#doFrame
      cpu    7.2 / wall    7.2 ms  d1  animation
        cpu    4.5 / wall    4.5 ms  d2  Recomposer:recompose
      cpu   98.9 / wall   98.9 ms  d1  traversal
        cpu   98.9 / wall   98.9 ms  d2  draw
      self CPU by slice (ms): draw 97.4, Recomposer:animation 2.4, Recomposer:recompose 1.4, Compose:recompose 1.3, Compose:applyChanges 1.1, AndroidOwner:measureAndLayout 0.8, Compose:onForgotten 0.5
      other app threads meanwhile: Jit thread pool: Compiling 5.5; Jit thread pool: JIT compiling void b72.i(vy5, ni2, yi2, cj2, cj2, b94, java. 5.7
  FRAME cpu 101.7 ms (wall 101.7) at +6513 ms | Choreographer#doFrame
      cpu   99.3 / wall   99.3 ms  d1  traversal
        cpu   95.5 / wall   95.5 ms  d2  draw
      self CPU by slice (ms): draw 95.2, traversal 3.8, Recomposer:animation 1.9
SP cat-fling-new: CPU samples by thread — main 28%, RenderThread 70%, other threads 3%
  main: read_hpet 8.4%; [vdso][+bbf] 4.8%; _raw_spin_unlock_irq 3.3%; _raw_spin_unlock_irqrestore 0.9%; __softirqentry_text_start 0.3%; android::Looper::pushResponse(int, android::Looper::Request const&) 0.3%; art::JNI::CallVoidMethodV(_JNIEnv*, _jobject*, _jmethodID*, __va_list_tag*) 0.3%; artInstanceOfFromCode 0.3%; exit_to_usermode_loop 0.3%; MterpCommonTakenBranch 0.1%
  RenderThread: transfer_max_buffers 42.1%; preempt_schedule_irq 3.2%; _raw_spin_unlock_irq 3.0%; _raw_spin_unlock_irqrestore 3.0%; [vdso][+bbf] 2.9%; read_hpet 2.5%; get_user_pages_fast 2.0%; put_page 1.2%; GrAtlasTextContext::drawTextBlob(GrContext*, GrTextUtils::Target*, GrClip const&, SkPaint const&, SkMatrix con 0.6%; exit_to_usermode_loop 0.6%
G42 cat-shelf [new rp]: INVALID — set-up: the chip „Полица“ is not selected after tapping it (attempt 1)
G42 cat-shelf [new rp] valid: frames 107, janky 89.7% | total P50/P90/P95/P99 77/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 107) P50/P90/P99 85.6/110.8/156.5 ms, >16.7 84%, >32 83% | main-thread work P50/P90 1.4/5.0 (layout P90 0.4) | RenderThread P50/P90 59.2/95.5 ms | slow UI 33, slow draw 85
FS cat-shelf-new: frames=107 | UI thread as JankStats (vsync→sync done): >32ms 89, >80ms 66, max 159 | total: >32ms 98, >80ms 95, max 243
  FRAME ui=159 total=181 ms at +5270 ms flags=0 [delay 93.4 input 0.1 anim 0.5 layout 0.1 draw 0.3 | rt 22.2]
  FRAME ui=156 total=169 ms at +2808 ms flags=0 [delay 85.4 input 2.0 anim 0.4 layout 0.1 draw 0.3 | rt 14.1]
  FRAME ui=155 total=168 ms at +329 ms flags=0 [delay 106.0 input 0.1 anim 0.0 layout 0.1 draw 0.3 | rt 13.1]
  FRAME ui=144 total=148 ms at +1731 ms flags=0 [delay 64.8 input 0.1 anim 0.0 layout 0.1 draw 0.3 | rt 10.2]
  FRAME ui=141 total=215 ms at +619 ms flags=0 [delay 102.6 input 0.1 anim 0.0 layout 0.1 draw 1.0 | rt 73.9]
  FRAME ui=124 total=243 ms at +7069 ms flags=0 [delay 118.1 input 0.1 anim 0.7 layout 0.1 draw 0.3 | rt 119.8]
  FRAME ui=122 total=126 ms at +7192 ms flags=0 [delay 2.3 input 0.0 anim 0.4 layout 0.1 draw 1.3 | rt 5.0]
  FRAME ui=121 total=193 ms at +5234 ms flags=0 [delay 17.6 input 0.1 anim 10.3 layout 0.1 draw 0.6 | rt 72.6]
   (atrace 12.4 s, pid 7788, 937 main-thread slices, no thread states; offset assumed 0)
TR cat-shelf-new (atrace): doFrame n=115; main-thread CPU per frame: >16ms 73, >32ms 51, >80ms 32, max 126.7 (wall max 127, mostly waiting for the RenderThread: DrawFrame max 127); outside frames: max 1.9 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 126.7 ms (wall 126.7) at +9702 ms | Choreographer#doFrame
      cpu    8.1 / wall    8.1 ms  d1  animation
        cpu    7.5 / wall    7.5 ms  d2  Recomposer:recompose
          cpu    6.4 / wall    6.4 ms  d3  Compose:recompose
      cpu  118.4 / wall  118.4 ms  d1  traversal
        cpu  107.3 / wall  107.3 ms  d2  draw
      self CPU by slice (ms): draw 106.9, traversal 11.1, Compose:recompose 7.0
      other app threads meanwhile: <...>: Compiling 37.3; <...>: JIT compiling int java.lang.Long.hashCode(long) 64.3
  FRAME cpu 120.4 ms (wall 120.4) at +8799 ms | Choreographer#doFrame
      cpu  117.9 / wall  117.9 ms  d1  traversal
        cpu  117.8 / wall  117.8 ms  d2  draw
      self CPU by slice (ms): draw 117.2, Compose:recompose 1.1
  FRAME cpu 119.6 ms (wall 119.6) at +9837 ms | Choreographer#doFrame
      cpu  119.0 / wall  119.0 ms  d1  traversal
        cpu  119.0 / wall  119.0 ms  d2  draw
      self CPU by slice (ms): draw 117.7, Record View#draw() 1.3
  FRAME cpu 113.9 ms (wall 113.9) at +6620 ms | Choreographer#doFrame
      cpu  112.3 / wall  112.3 ms  d1  traversal
        cpu  112.2 / wall  112.2 ms  d2  draw
      self CPU by slice (ms): draw 112.0, Choreographer#doFrame 1.6
  FRAME cpu 110.0 ms (wall 110.0) at +7895 ms | Choreographer#doFrame
      cpu   10.2 / wall   10.2 ms  d1  animation
        cpu    8.0 / wall    8.0 ms  d2  Recomposer:recompose
          cpu    6.4 / wall    6.4 ms  d3  Compose:recompose
      cpu   99.3 / wall   99.3 ms  d1  traversal
        cpu   98.7 / wall   98.7 ms  d2  draw
      self CPU by slice (ms): draw 98.1, Compose:recompose 7.1, animation 2.0, traversal 0.5, Choreographer#doFrame 0.5
SP cat-shelf-new: CPU samples by thread — main 14%, RenderThread 84%, other threads 2%
  main: read_hpet 3.0%; [vdso][+bbf] 1.8%; _raw_spin_unlock_irq 1.6%; _raw_spin_unlock_irqrestore 0.7%; csd_lock_wait 0.4%; exit_to_usermode_loop 0.4%; je_malloc 0.3%; mutex_spin_on_owner.isra.5 0.3%; [vdso][+cf5] 0.2%; preempt_schedule_irq 0.2%
  RenderThread: transfer_max_buffers 53.1%; _raw_spin_unlock_irq 4.6%; get_user_pages_fast 4.4%; preempt_schedule_irq 4.4%; read_hpet 3.9%; [vdso][+bbf] 2.2%; _raw_spin_unlock_irqrestore 1.6%; put_page 1.2%; exit_to_usermode_loop 1.1%; GrGLGpu::setupGeometry(GrPrimitiveProcessor const&, GrBuffer const*, GrBuffer const*, int, GrBuffer const*, in 0.2%
## w42k_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install: NO catalogue results
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [base r1] valid: frames 68, janky 85.3% | total P50/P90/P95/P99 69/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 68) P50/P90/P99 63.2/102.3/116.2 ms, >16.7 63%, >32 60% | main-thread work P50/P90 1.6/8.6 (layout P90 0.1) | RenderThread P50/P90 51.4/91.9 ms | slow UI 18, slow draw 50
G42 cat-shelf [base r1] valid: frames 100, janky 94.0% | total P50/P90/P95/P99 81/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 100) P50/P90/P99 103.1/130.5/165.8 ms, >16.7 90%, >32 89% | main-thread work P50/P90 0.7/4.2 (layout P90 0.1) | RenderThread P50/P90 54.3/102.0 ms | slow UI 40, slow draw 80
G42 cat-fling [base r2] valid: frames 67, janky 85.1% | total P50/P90/P95/P99 53/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 67) P50/P90/P99 56.7/99.8/122.6 ms, >16.7 63%, >32 61% | main-thread work P50/P90 1.4/8.3 (layout P90 0.1) | RenderThread P50/P90 36.8/90.4 ms | slow UI 19, slow draw 50
G42 cat-shelf [base r2] valid: frames 113, janky 94.7% | total P50/P90/P95/P99 81/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 113) P50/P90/P99 101.2/132.9/148.1 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.7/4.1 (layout P90 0.1) | RenderThread P50/P90 60.2/102.0 ms | slow UI 44, slow draw 93
G42 cat-fling [base r3] valid: frames 101, janky 91.1% | total P50/P90/P95/P99 69/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 101) P50/P90/P99 82.6/112.0/137.9 ms, >16.7 79%, >32 76% | main-thread work P50/P90 1.0/7.0 (layout P90 0.1) | RenderThread P50/P90 50.9/91.9 ms | slow UI 32, slow draw 75
G42 cat-shelf [base r3] valid: frames 114, janky 93.0% | total P50/P90/P95/P99 73/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 114) P50/P90/P99 96.5/123.0/150.3 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.5/3.9 (layout P90 0.1) | RenderThread P50/P90 59.1/97.3 ms | slow UI 48, slow draw 90
G42 cat-fling [base rp] valid: frames 61, janky 83.6% | total P50/P90/P95/P99 73/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 61) P50/P90/P99 59.0/104.1/120.8 ms, >16.7 56%, >32 52% | main-thread work P50/P90 2.1/12.6 (layout P90 0.2) | RenderThread P50/P90 41.8/90.2 ms | slow UI 22, slow draw 49
FS cat-fling-base: frames=61 | UI thread as JankStats (vsync→sync done): >32ms 32, >80ms 18, max 122 | total: >32ms 51, >80ms 47, max 205
  FRAME ui=122 total=149 ms at +989 ms flags=0 [delay 24.4 input 2.8 anim 4.8 layout 0.1 draw 0.6 | rt 27.5]
  FRAME ui=121 total=137 ms at +5511 ms flags=0 [delay 12.2 input 0.1 anim 0.5 layout 0.1 draw 0.2 | rt 29.0]
  FRAME ui=115 total=205 ms at +1023 ms flags=0 [delay 91.7 input 0.1 anim 0.1 layout 0.1 draw 0.2 | rt 90.2]
  FRAME ui=114 total=143 ms at +3660 ms flags=0 [delay 16.7 input 1.9 anim 11.7 layout 0.1 draw 0.8 | rt 41.7]
  FRAME ui=109 total=131 ms at +2788 ms flags=0 [delay 17.4 input 0.1 anim 0.4 layout 0.1 draw 0.2 | rt 27.6]
  FRAME ui=107 total=135 ms at +7264 ms flags=0 [delay 8.1 input 0.1 anim 0.7 layout 0.1 draw 0.2 | rt 41.8]
  FRAME ui=104 total=135 ms at +123 ms flags=0 [delay 10.3 input 0.1 anim 0.2 layout 0.1 draw 0.1 | rt 31.2]
  FRAME ui=102 total=135 ms at +8179 ms flags=0 [delay 3.1 input 0.1 anim 0.4 layout 0.1 draw 0.2 | rt 32.6]
   (atrace 13.0 s, pid 13027, 1463 main-thread slices, no thread states; offset assumed 0)
TR cat-fling-base (atrace): doFrame n=72; main-thread CPU per frame: >16ms 31, >32ms 23, >80ms 10, max 106.2 (wall max 106, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 33.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 106.2 ms (wall 106.2) at +2282 ms | Choreographer#doFrame
      cpu  105.8 / wall  105.8 ms  d1  traversal
        cpu  105.7 / wall  105.7 ms  d2  draw
      self CPU by slice (ms): draw 105.6
  FRAME cpu 105.4 ms (wall 105.4) at +10331 ms | Choreographer#doFrame
      cpu  104.9 / wall  104.9 ms  d1  traversal
        cpu  104.8 / wall  104.8 ms  d2  draw
      self CPU by slice (ms): draw 104.7
      other app threads meanwhile: HeapTaskDaemon: Background concurrent copying GC 55.2
  FRAME cpu 105.3 ms (wall 105.3) at +4954 ms | Choreographer#doFrame
      cpu  104.7 / wall  104.7 ms  d1  traversal
        cpu  104.6 / wall  104.6 ms  d2  draw
      self CPU by slice (ms): draw 104.4
  FRAME cpu 104.1 ms (wall 104.1) at +7672 ms | Choreographer#doFrame
      cpu  103.4 / wall  103.4 ms  d1  traversal
        cpu  103.3 / wall  103.3 ms  d2  draw
      self CPU by slice (ms): draw 103.2
  FRAME cpu 98.0 ms (wall 98.0) at +3161 ms | Choreographer#doFrame
      cpu    4.8 / wall    4.8 ms  d1  animation
        cpu    4.1 / wall    4.1 ms  d2  AndroidOwner:measureAndLayout
      cpu   89.9 / wall   89.9 ms  d1  traversal
        cpu   89.9 / wall   89.9 ms  d2  draw
      self CPU by slice (ms): draw 89.3, input 2.3, AndroidOwner:measureAndLayout 1.6, Compose:recompose 1.0, TextStringSimpleNode::measure 0.6, Choreographer#doFrame 0.5, animation 0.5
SP cat-fling-base: CPU samples by thread — main 26%, RenderThread 70%, other threads 4%
  main: read_hpet 7.2%; _raw_spin_unlock_irq 4.2%; [vdso][+bbf] 3.6%; _raw_spin_unlock_irqrestore 0.7%; exit_to_usermode_loop 0.7%; art::System_arraycopy(_JNIEnv*, _jclass*, _jobject*, int, _jobject*, int, int) 0.3%; n62.e 0.3%; preempt_schedule_irq 0.3%; za4.g 0.3%; SkPathRef::growForVerb(int, float) 0.2%
  RenderThread: transfer_max_buffers 41.1%; preempt_schedule_irq 4.4%; [vdso][+bbf] 4.2%; read_hpet 2.9%; _raw_spin_unlock_irq 2.8%; get_user_pages_fast 2.6%; _raw_spin_unlock_irqrestore 1.9%; put_page 1.6%; exit_to_usermode_loop 0.8%; mutex_spin_on_owner.isra.5 0.8%
G42 cat-shelf [base rp] valid: frames 101, janky 92.1% | total P50/P90/P95/P99 77/200/200/200 ms | GPU P50/P90 -/- | UI thread (last 101) P50/P90/P99 100.0/126.0/163.7 ms, >16.7 84%, >32 84% | main-thread work P50/P90 1.1/7.4 (layout P90 0.2) | RenderThread P50/P90 66.0/102.5 ms | slow UI 46, slow draw 87
FS cat-shelf-base: frames=101 | UI thread as JankStats (vsync→sync done): >32ms 85, >80ms 74, max 167 | total: >32ms 93, >80ms 91, max 234
  FRAME ui=167 total=172 ms at +6182 ms flags=0 [delay 29.7 input 0.1 anim 7.6 layout 0.1 draw 0.5 | rt 7.9]
  FRAME ui=164 total=184 ms at +7219 ms flags=0 [delay 87.6 input 1.3 anim 0.5 layout 6.9 draw 2.5 | rt 32.8]
  FRAME ui=149 total=178 ms at +3929 ms flags=0 [delay 109.2 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 29.1]
  FRAME ui=147 total=156 ms at +7505 ms flags=0 [delay 24.5 input 0.1 anim 0.4 layout 0.1 draw 0.1 | rt 10.9]
  FRAME ui=139 total=234 ms at +7523 ms flags=0 [delay 129.8 input 0.1 anim 1.3 layout 0.1 draw 0.1 | rt 95.1]
  FRAME ui=134 total=204 ms at +7165 ms flags=0 [delay 28.4 input 0.1 anim 2.3 layout 0.1 draw 0.6 | rt 70.3]
  FRAME ui=132 total=228 ms at +2838 ms flags=0 [delay 106.0 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 95.7]
  FRAME ui=128 total=139 ms at +6360 ms flags=0 [delay 6.5 input 0.0 anim 2.7 layout 0.1 draw 0.1 | rt 10.6]
   (atrace 12.7 s, pid 13027, 956 main-thread slices, no thread states; offset assumed 0)
TR cat-shelf-base (atrace): doFrame n=109; main-thread CPU per frame: >16ms 73, >32ms 57, >80ms 33, max 135.6 (wall max 136, mostly waiting for the RenderThread: DrawFrame max 133); outside frames: max 7.1 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 135.6 ms (wall 135.6) at +8540 ms | Choreographer#doFrame
      cpu    7.5 / wall    7.5 ms  d1  animation
        cpu    6.8 / wall    6.8 ms  d2  Recomposer:recompose
          cpu    5.6 / wall    5.6 ms  d3  Compose:recompose
      cpu  127.8 / wall  127.8 ms  d1  traversal
        cpu  127.7 / wall  127.7 ms  d2  draw
      self CPU by slice (ms): draw 127.2, Compose:recompose 6.2, animation 0.6
      other app threads meanwhile: Okio Watchdog: Lock contention on a thread wait mutex (owner tid: 14285) 8.7
  FRAME cpu 125.7 ms (wall 125.7) at +6240 ms | Choreographer#doFrame
      cpu  125.5 / wall  125.5 ms  d1  traversal
        cpu  124.4 / wall  124.4 ms  d2  draw
      self CPU by slice (ms): draw 124.1, traversal 1.1
  FRAME cpu 124.1 ms (wall 124.1) at +7949 ms | Choreographer#doFrame
      cpu  123.2 / wall  123.2 ms  d1  traversal
        cpu  107.0 / wall  107.0 ms  d2  draw
      self CPU by slice (ms): draw 107.0, traversal 16.2, Recomposer:animation 0.5
  FRAME cpu 123.4 ms (wall 123.4) at +6099 ms | Choreographer#doFrame
      cpu  123.2 / wall  123.2 ms  d1  traversal
        cpu  123.1 / wall  123.1 ms  d2  draw
      self CPU by slice (ms): draw 122.8
  FRAME cpu 122.5 ms (wall 122.5) at +9858 ms | Choreographer#doFrame
      cpu  121.9 / wall  121.9 ms  d1  traversal
        cpu  121.8 / wall  121.8 ms  d2  draw
      self CPU by slice (ms): draw 121.8
SP cat-shelf-base: CPU samples by thread — main 12%, RenderThread 85%, other threads 3%
  main: read_hpet 2.9%; [vdso][+bbf] 1.9%; _raw_spin_unlock_irq 1.8%; _raw_spin_unlock_irqrestore 0.8%; android.os.Handler.dispatchMessage 0.2%; exit_to_usermode_loop 0.2%; preempt_schedule_irq 0.2%; SkCanvas::internalRestore() 0.1%; SkCanvas::restore() 0.1%; SkMatrix::preTranslate(float, float) 0.1%
  RenderThread: transfer_max_buffers 52.1%; get_user_pages_fast 5.4%; preempt_schedule_irq 4.7%; _raw_spin_unlock_irq 3.4%; [vdso][+bbf] 3.1%; read_hpet 2.7%; put_page 2.0%; _raw_spin_unlock_irqrestore 1.9%; exit_to_usermode_loop 0.9%; __softirqentry_text_start 0.5%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 3/3 | 95 (68–98) | 88 (84–91) | 57 (57–61) | 150 (150–150) | 150 (150–150) | 100 (94–103) | 76 (65–77) | 2.1 (1.2–2.2) | 7.3 (7.0–9.2) | 0.1 (0.1–0.1) | 83 (80–87)
cat-shelf | new | 3/3 | 114 (107–120) | 96 (93–97) | 73 (69–77) | 150 (150–150) | 150 (150–200) | 113 (113–117) | 90 (85–91) | 0.6 (0.6–0.7) | 3.1 (2.9–5.2) | 0.1 (0.1–0.1) | 91 (91–94)
cat-fling | base | 3/3 | 68 (67–101) | 85 (85–91) | 69 (53–69) | 150 (150–150) | 150 (150–150) | 102 (100–112) | 63 (63–79) | 1.4 (1.0–1.6) | 8.3 (7.0–8.6) | 0.1 (0.1–0.1) | 92 (90–92)
cat-shelf | base | 3/3 | 113 (100–114) | 94 (93–95) | 81 (73–81) | 150 (150–150) | 200 (150–200) | 130 (123–133) | 88 (88–90) | 0.7 (0.5–0.7) | 4.1 (3.9–4.2) | 0.1 (0.1–0.1) | 102 (97–102)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42k_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42k_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 1101 мс, последен 1203 мс | Пълно показване: медиана 1305 мс, последно 1529 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 1101 мс, последен 1203 мс" text="Пълно показване: медиана 1305 мс, последно 1529 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['5996', '7457', '7666', '7788', '10280', '12694', '12902', '13027']): 328 in 123 groups
      10  E/eglCodecCommon: glUtilsParamSize: unknow param #
       8  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
       8  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       4  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       4  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       4  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5996', '7457', '7666', '7788', '10280', '12694', '12902', '13027']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=43 total=118
== Davey: 8
   davey events=8 max=1003ms median=846ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42k_36x

```
part w42k_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
## w42k_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4567 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [new r1] valid: frames 50, janky 100.0% | total P50/P90/P95/P99 400/550/600/850 ms | GPU P50/P90 4950/4950 | UI thread (last 49) P50/P90/P99 285.8/403.4/549.8 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.7/4.7 (layout P90 0.0) | RenderThread P50/P90 286.3/412.7 ms | slow UI 25, slow draw 50
G42 cat-shelf [new r1] valid: frames 42, janky 100.0% | total P50/P90/P95/P99 350/450/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 42) P50/P90/P99 266.7/371.4/435.8 ms, >16.7 81%, >32 81% | main-thread work P50/P90 0.6/3.2 (layout P90 0.0) | RenderThread P50/P90 242.0/309.8 ms | slow UI 19, slow draw 42
G42 cat-fling [new r2] valid: frames 51, janky 100.0% | total P50/P90/P95/P99 400/650/750/950 ms | GPU P50/P90 4950/4950 | UI thread (last 51) P50/P90/P99 234.3/536.2/661.1 ms, >16.7 86%, >32 86% | main-thread work P50/P90 0.7/5.3 (layout P90 0.0) | RenderThread P50/P90 392.9/466.7 ms | slow UI 22, slow draw 51
G42 cat-shelf [new r2] valid: frames 54, janky 100.0% | total P50/P90/P95/P99 300/450/500/550 ms | GPU P50/P90 4950/4950 | UI thread (last 54) P50/P90/P99 235.9/350.3/393.7 ms, >16.7 81%, >32 81% | main-thread work P50/P90 0.7/3.0 (layout P90 0.0) | RenderThread P50/P90 220.2/295.5 ms | slow UI 21, slow draw 54
G42 cat-fling [new r3] valid: frames 52, janky 100.0% | total P50/P90/P95/P99 400/650/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 52) P50/P90/P99 269.2/511.2/585.4 ms, >16.7 77%, >32 73% | main-thread work P50/P90 1.6/4.9 (layout P90 0.0) | RenderThread P50/P90 386.8/439.2 ms | slow UI 16, slow draw 52
G42 cat-shelf [new r3] valid: frames 50, janky 100.0% | total P50/P90/P95/P99 300/450/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 50) P50/P90/P99 248.8/367.3/468.8 ms, >16.7 84%, >32 84% | main-thread work P50/P90 0.9/7.2 (layout P90 0.0) | RenderThread P50/P90 221.1/301.8 ms | slow UI 25, slow draw 50
G42 cat-fling [new rp] valid: frames 48, janky 100.0% | total P50/P90/P95/P99 350/650/650/800 ms | GPU P50/P90 4950/4950 | UI thread (last 48) P50/P90/P99 272.3/498.1/621.3 ms, >16.7 77%, >32 73% | main-thread work P50/P90 1.9/6.1 (layout P90 0.0) | RenderThread P50/P90 329.9/433.1 ms | slow UI 16, slow draw 48
FS cat-fling-new: frames=48 | UI thread as JankStats (vsync→sync done): >32ms 35, >80ms 34, max 621 | total: >32ms 48, >80ms 48, max 908
  FRAME ui=621 total=908 ms at +4467 ms flags=0 [delay 405.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 286.4]
  FRAME ui=587 total=858 ms at +4283 ms flags=0 [delay 171.0 input 1.9 anim 2.5 layout 0.0 draw 0.4 | rt 271.2]
  FRAME ui=583 total=887 ms at +1133 ms flags=0 [delay 245.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 304.1]
  FRAME ui=576 total=866 ms at +7700 ms flags=0 [delay 214.6 input 0.4 anim 2.6 layout 0.0 draw 0.4 | rt 290.5]
  FRAME ui=563 total=860 ms at +200 ms flags=0 [delay 206.8 input 0.0 anim 0.3 layout 0.0 draw 0.2 | rt 297.1]
  FRAME ui=498 total=768 ms at +9283 ms flags=0 [delay 109.9 input 0.0 anim 6.0 layout 0.0 draw 0.1 | rt 270.6]
  FRAME ui=495 total=779 ms at +10117 ms flags=0 [delay 275.4 input 0.6 anim 0.5 layout 0.0 draw 0.3 | rt 283.6]
  FRAME ui=451 total=904 ms at +6533 ms flags=0 [delay 180.2 input 0.5 anim 1.4 layout 0.0 draw 0.1 | rt 453.2]
   (trace 17.3 s, pid 6740, 1993 main-thread slices / 501 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-fling-new (perfetto): doFrame n=97; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 15.7 (wall max 417, mostly waiting for the RenderThread: DrawFrame max 419); outside frames: max 4.3 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 406/cpu 16, ui 27/cpu 10, ui 299/cpu 8, ui 194/cpu 6, ui 26/cpu 5, ui 359/cpu 5, ui 369/cpu 4, ui 587/cpu 4
SP cat-fling-new: CPU samples by thread — main 2%, RenderThread 98%, other threads 0%
  main: finish_task_switch 0.1%; [DEDUPED] 0.1%; art::JValue art::InvokeVirtualOrInterfaceWithVarArgs<_jmethodID*>(art::ScopedObjectAccessAlreadyRunnable const 0.1%; _raw_spin_unlock_irqrestore 0.1%; NterpGetShorty 0.0%; RoughlyEqualUlps(float, float) 0.0%; SkNoPixelsDevice::resetForNextPicture(SkIRect const&) 0.0%; SkOpContour::addLine(SkPoint*) 0.0%; SkPath::operator=(SkPath const&) 0.0%; android.graphics.Canvas.save 0.0%
  RenderThread: goldfish_pipe_read_write 78.4%; internal_get_user_pages_fast 8.4%; unpin_user_pages 3.6%; preempt_schedule_irq 3.1%; mod_node_page_state 1.1%; read 0.3%; syscall_enter_from_user_mode 0.3%; __seccomp_filter 0.2%; finish_task_switch 0.2%; do_syscall_64 0.1%
G42 cat-shelf [new rp] valid: frames 54, janky 96.3% | total P50/P90/P95/P99 300/400/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 54) P50/P90/P99 261.8/361.8/389.2 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.4/6.5 (layout P90 0.0) | RenderThread P50/P90 231.1/284.9 ms | slow UI 29, slow draw 52
FS cat-shelf-new: frames=54 | UI thread as JankStats (vsync→sync done): >32ms 50, >80ms 49, max 394 | total: >32ms 54, >80ms 53, max 620
  FRAME ui=394 total=566 ms at +2900 ms flags=0 [delay 231.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 172.4]
  FRAME ui=389 total=620 ms at +7367 ms flags=0 [delay 241.1 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 231.5]
  FRAME ui=383 total=451 ms at +4833 ms flags=0 [delay 216.7 input 0.0 anim 6.4 layout 0.0 draw 53.1 | rt 68.4]
  FRAME ui=375 total=616 ms at +6450 ms flags=0 [delay 166.0 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 244.1]
  FRAME ui=363 total=527 ms at +2767 ms flags=0 [delay 133.0 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 164.1]
  FRAME ui=362 total=578 ms at +533 ms flags=0 [delay 106.0 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 216.8]
  FRAME ui=357 total=620 ms at +7250 ms flags=0 [delay 113.8 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 263.3]
  FRAME ui=356 total=576 ms at +650 ms flags=0 [delay 275.8 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 220.1]
   (trace 13.9 s, pid 6740, 1526 main-thread slices / 373 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-shelf-new (perfetto): doFrame n=99; main-thread CPU per frame: >16ms 2, >32ms 1, >80ms 0, max 32.0 (wall max 286, mostly waiting for the RenderThread: DrawFrame max 261); outside frames: max 3.1 ms CPU
  FRAME cpu 32.0 ms (wall 167.5) at +8498 ms | Choreographer#doFrame 44544
      main thread states (ms): S 107.2 Running 32.0 R 27.0 R+ 1.2
      cpu   31.6 / wall  166.6 ms  d1  Choreographer#doFrame - resynced to 44559 in 17,4ms
        cpu    5.3 / wall    6.4 ms  d2  animation
          cpu    5.0 / wall    6.1 ms  d3  Recomposer:recompose
            cpu    3.3 / wall    4.0 ms  d4  Compose:applyChanges
        cpu   26.2 / wall  160.2 ms  d2  traversal
          cpu   26.2 / wall  160.1 ms  d3  draw-VRI[MainActivity]
            cpu   26.1 / wall   53.1 ms  d4  Record View#draw()
              cpu   23.9 / wall   50.9 ms  d5  AndroidOwner:measureAndLayout
                cpu    5.1 / wall    5.2 ms  d6  Compose:recompose
                cpu    1.4 / wall    1.4 ms  d6  Compose:applyChanges
                cpu    2.7 / wall    2.8 ms  d6  Compose:recompose
                cpu    2.5 / wall    2.6 ms  d6  Compose:recompose
                cpu    1.2 / wall    1.2 ms  d6  Compose:recompose
              cpu    2.0 / wall    2.0 ms  d5  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 12.7, AndroidOwner:measureAndLayout 7.6, Compose:applyChanges 5.7, AndroidOwner:draw 2.0, Constructing StaticLayout 1.0, TextStringSimpleNode::measure 1.0
  FRAME cpu 31.6 ms (wall 166.6) at +8499 ms | Choreographer#doFrame - resynced to 44559 in 17,4ms | inside: Choreographer#doFrame 44544
      main thread states (ms): S 106.8 Running 31.6 R 27.0 R+ 1.2
      cpu    5.3 / wall    6.4 ms  d1  animation
        cpu    5.0 / wall    6.1 ms  d2  Recomposer:recompose
          cpu    3.3 / wall    4.0 ms  d3  Compose:applyChanges
      cpu   26.2 / wall  160.2 ms  d1  traversal
        cpu   26.2 / wall  160.1 ms  d2  draw-VRI[MainActivity]
          cpu   26.1 / wall   53.1 ms  d3  Record View#draw()
            cpu   23.9 / wall   50.9 ms  d4  AndroidOwner:measureAndLayout
              cpu    5.1 / wall    5.2 ms  d5  Compose:recompose
              cpu    1.4 / wall    1.4 ms  d5  Compose:applyChanges
              cpu    2.7 / wall    2.8 ms  d5  Compose:recompose
              cpu    2.5 / wall    2.6 ms  d5  Compose:recompose
              cpu    1.2 / wall    1.2 ms  d5  Compose:recompose
            cpu    2.0 / wall    2.0 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 12.7, AndroidOwner:measureAndLayout 7.6, Compose:applyChanges 5.7, AndroidOwner:draw 2.0, Constructing StaticLayout 1.0, TextStringSimpleNode::measure 1.0
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 177/cpu 40, ui 383/cpu 33, ui 280/cpu 12, ui 178/cpu 6, ui 284/cpu 4, ui 306/cpu 4, ui 198/cpu 3, ui 255/cpu 3
SP cat-shelf-new: CPU samples by thread — main 2%, RenderThread 98%, other threads 0%
  main: smp_call_function_many_cond 0.1%; preempt_schedule_irq 0.1%; syscall_enter_from_user_mode 0.1%; NterpGetMethod 0.0%; [DEDUPED] ?.h 0.0%; [DEDUPED] ?.size 0.0%; [DEDUPED] nc4.? 0.0%; _raw_spin_unlock_irqrestore 0.0%; _raw_write_unlock_irq 0.0%; a21.c 0.0%
  RenderThread: goldfish_pipe_read_write 72.8%; internal_get_user_pages_fast 8.8%; preempt_schedule_irq 6.8%; unpin_user_pages 3.0%; mod_node_page_state 1.2%; handle_softirqs 0.6%; syscall_enter_from_user_mode 0.3%; __fget_files 0.3%; finish_task_switch 0.3%; read 0.2%
## w42k_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3243 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [base r1] valid: frames 54, janky 96.3% | total P50/P90/P95/P99 400/550/550/700 ms | GPU P50/P90 4950/4950 | UI thread (last 54) P50/P90/P99 327.2/464.2/496.5 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.6/8.4 (layout P90 0.0) | RenderThread P50/P90 315.8/363.9 ms | slow UI 29, slow draw 52
G42 cat-shelf [base r1] valid: frames 51, janky 98.0% | total P50/P90/P95/P99 300/450/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 51) P50/P90/P99 241.1/349.4/467.9 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.8/6.7 (layout P90 0.0) | RenderThread P50/P90 207.9/297.4 ms | slow UI 26, slow draw 50
G42 cat-fling [base r2] valid: frames 61, janky 98.4% | total P50/P90/P95/P99 350/550/550/650 ms | GPU P50/P90 4950/4950 | UI thread (last 61) P50/P90/P99 231.6/401.2/437.4 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.1/4.4 (layout P90 0.0) | RenderThread P50/P90 314.9/368.8 ms | slow UI 14, slow draw 60
G42 cat-shelf [base r2] valid: frames 57, janky 100.0% | total P50/P90/P95/P99 350/450/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 57) P50/P90/P99 277.4/356.5/396.3 ms, >16.7 96%, >32 96% | main-thread work P50/P90 0.3/5.4 (layout P90 0.0) | RenderThread P50/P90 242.8/298.0 ms | slow UI 28, slow draw 57
G42 cat-fling [base r3] valid: frames 61, janky 98.4% | total P50/P90/P95/P99 400/600/600/650 ms | GPU P50/P90 4950/4950 | UI thread (last 61) P50/P90/P99 236.3/438.4/509.9 ms, >16.7 89%, >32 89% | main-thread work P50/P90 0.7/5.6 (layout P90 0.1) | RenderThread P50/P90 341.9/404.3 ms | slow UI 23, slow draw 60
G42 cat-shelf [base r3] valid: frames 49, janky 98.0% | total P50/P90/P95/P99 350/450/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 49) P50/P90/P99 264.4/339.8/404.2 ms, >16.7 84%, >32 84% | main-thread work P50/P90 0.5/4.9 (layout P90 0.0) | RenderThread P50/P90 234.2/295.8 ms | slow UI 22, slow draw 48
G42 cat-fling [base rp] valid: frames 52, janky 100.0% | total P50/P90/P95/P99 350/550/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 52) P50/P90/P99 171.6/449.2/516.9 ms, >16.7 71%, >32 71% | main-thread work P50/P90 1.4/4.1 (layout P90 0.1) | RenderThread P50/P90 327.7/390.2 ms | slow UI 15, slow draw 52
FS cat-fling-base: frames=52 | UI thread as JankStats (vsync→sync done): >32ms 37, >80ms 37, max 560 | total: >32ms 52, >80ms 52, max 822
  FRAME ui=560 total=817 ms at +6917 ms flags=0 [delay 331.1 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 256.6]
  FRAME ui=517 total=810 ms at +1417 ms flags=0 [delay 227.7 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 293.1]
  FRAME ui=492 total=735 ms at +3467 ms flags=0 [delay 156.2 input 1.9 anim 2.3 layout 0.1 draw 0.5 | rt 243.7]
  FRAME ui=463 total=719 ms at +10100 ms flags=0 [delay 270.3 input 0.6 anim 0.5 layout 0.0 draw 0.4 | rt 257.0]
  FRAME ui=450 total=822 ms at +9183 ms flags=0 [delay 234.8 input 0.0 anim 0.3 layout 0.0 draw 0.2 | rt 371.9]
  FRAME ui=449 total=768 ms at +3633 ms flags=0 [delay 329.8 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 319.5]
  FRAME ui=442 total=775 ms at +8017 ms flags=0 [delay 250.8 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 333.1]
  FRAME ui=426 total=699 ms at +6817 ms flags=0 [delay 91.2 input 1.5 anim 1.6 layout 0.0 draw 0.5 | rt 272.3]
   (trace 17.2 s, pid 10368, 2112 main-thread slices / 522 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-fling-base (perfetto): doFrame n=106; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 5.1 (wall max 340, mostly waiting for the RenderThread: DrawFrame max 340); outside frames: max 3.4 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 108/cpu 5, ui 184/cpu 5, ui 410/cpu 5, ui 492/cpu 4, ui 450/cpu 4, ui 367/cpu 4, ui 262/cpu 4, ui 372/cpu 4
SP cat-fling-base: CPU samples by thread — main 2%, RenderThread 98%, other threads 1%
  main: QuickImtConflictTrampoline 0.1%; exit_to_user_mode_loop 0.1%; memset_generic 0.1%; NterpGetShorty 0.0%; SkBitmap::SkBitmap() 0.0%; SkDrawable::SkDrawable() 0.0%; android.text.Layout.draw 0.0%; android.text.SpannableStringInternal.getSpans 0.0%; android.text.SpannableStringInternal.setSpan 0.0%; android.view.ThreadedRenderer.draw 0.0%
  RenderThread: goldfish_pipe_read_write 80.4%; internal_get_user_pages_fast 7.6%; preempt_schedule_irq 2.8%; unpin_user_pages 2.4%; mod_node_page_state 0.9%; syscall_enter_from_user_mode 0.2%; do_syscall_64 0.2%; __fget_files 0.1%; finish_task_switch 0.1%; __fdget_pos 0.1%
G42 cat-shelf [base rp] valid: frames 51, janky 98.0% | total P50/P90/P95/P99 350/450/500/550 ms | GPU P50/P90 4950/4950 | UI thread (last 51) P50/P90/P99 272.2/354.9/509.5 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.9/6.6 (layout P90 0.1) | RenderThread P50/P90 237.5/299.8 ms | slow UI 24, slow draw 50
FS cat-shelf-base: frames=51 | UI thread as JankStats (vsync→sync done): >32ms 45, >80ms 45, max 510 | total: >32ms 51, >80ms 49, max 718
  FRAME ui=510 total=691 ms at +7333 ms flags=0 [delay 201.2 input 0.0 anim 0.0 layout 0.0 draw 5.5 | rt 182.7]
  FRAME ui=452 total=696 ms at +5317 ms flags=0 [delay 285.6 input 0.0 anim 0.4 layout 0.0 draw 0.3 | rt 244.1]
  FRAME ui=422 total=659 ms at +6483 ms flags=0 [delay 238.0 input 0.0 anim 0.0 layout 0.0 draw 4.4 | rt 237.5]
  FRAME ui=366 total=538 ms at +4233 ms flags=0 [delay 311.9 input 0.0 anim 10.5 layout 0.0 draw 38.3 | rt 173.1]
  FRAME ui=356 total=600 ms at +7550 ms flags=0 [delay 292.5 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 245.4]
  FRAME ui=355 total=654 ms at +6367 ms flags=0 [delay 110.2 input 0.0 anim 0.0 layout 0.1 draw 0.2 | rt 299.8]
  FRAME ui=351 total=697 ms at +5183 ms flags=0 [delay 129.7 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 346.6]
  FRAME ui=345 total=516 ms at +5783 ms flags=0 [delay 173.4 input 0.6 anim 0.2 layout 0.0 draw 0.6 | rt 170.9]
   (trace 14.0 s, pid 10368, 1566 main-thread slices / 387 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-shelf-base (perfetto): doFrame n=92; main-thread CPU per frame: >16ms 4, >32ms 0, >80ms 0, max 23.4 (wall max 313, mostly waiting for the RenderThread: DrawFrame max 308); outside frames: max 1.6 ms CPU
  FRAME cpu 23.4 ms (wall 313.3) at +7686 ms | Choreographer#doFrame 78362
      main thread states (ms): S 282.8 Running 23.4 R 5.7 R+ 1.4
      cpu   23.4 / wall  313.3 ms  d1  Choreographer#doFrame - resynced to 78364 in 19,6ms
        cpu    2.0 / wall    2.0 ms  d2  animation
          cpu    1.5 / wall    1.6 ms  d3  Recomposer:recompose
        cpu   21.4 / wall  311.2 ms  d2  traversal
          cpu   21.3 / wall  311.2 ms  d3  draw-VRI[MainActivity]
            cpu   21.3 / wall   23.9 ms  d4  Record View#draw()
              cpu   18.5 / wall   21.0 ms  d5  AndroidOwner:measureAndLayout
                cpu    6.4 / wall    8.5 ms  d6  Compose:recompose
                cpu    1.2 / wall    1.2 ms  d6  TextStringSimpleNode::measure
                cpu    1.7 / wall    1.7 ms  d6  Compose:recompose
              cpu    2.6 / wall    2.7 ms  d5  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 10.3, AndroidOwner:measureAndLayout 3.7, AndroidOwner:draw 2.6, TextStringSimpleNode::measure 2.2, Compose:applyChanges 1.7, Constructing StaticLayout 1.1
  FRAME cpu 23.4 ms (wall 313.3) at +7686 ms | Choreographer#doFrame - resynced to 78364 in 19,6ms | inside: Choreographer#doFrame 78362
      main thread states (ms): S 282.8 Running 23.4 R 5.7 R+ 1.4
      cpu    2.0 / wall    2.0 ms  d1  animation
        cpu    1.5 / wall    1.6 ms  d2  Recomposer:recompose
      cpu   21.4 / wall  311.2 ms  d1  traversal
        cpu   21.3 / wall  311.2 ms  d2  draw-VRI[MainActivity]
          cpu   21.3 / wall   23.9 ms  d3  Record View#draw()
            cpu   18.5 / wall   21.0 ms  d4  AndroidOwner:measureAndLayout
              cpu    6.4 / wall    8.5 ms  d5  Compose:recompose
              cpu    1.2 / wall    1.2 ms  d5  TextStringSimpleNode::measure
              cpu    1.7 / wall    1.7 ms  d5  Compose:recompose
            cpu    2.6 / wall    2.7 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 10.3, AndroidOwner:measureAndLayout 3.7, AndroidOwner:draw 2.6, TextStringSimpleNode::measure 2.2, Compose:applyChanges 1.7, Constructing StaticLayout 1.1
  FRAME cpu 17.8 ms (wall 53.4) at +8001 ms | Choreographer#doFrame 78370
      main thread states (ms): R+ 19.1 Running 17.8 R 12.7 S 3.9
      cpu   17.3 / wall   52.8 ms  d1  Choreographer#doFrame - resynced to 78393 in 22,0ms
        cpu    4.6 / wall   10.5 ms  d2  animation
          cpu    4.2 / wall   10.1 ms  d3  Recomposer:recompose
            cpu    1.3 / wall    1.3 ms  d4  Compose:recompose
        cpu   12.8 / wall   42.3 ms  d2  traversal
          cpu   12.7 / wall   42.2 ms  d3  draw-VRI[MainActivity]
            cpu   12.7 / wall   38.3 ms  d4  Record View#draw()
              cpu    7.1 / wall   12.5 ms  d5  AndroidOwner:measureAndLayout
                cpu    3.4 / wall    8.6 ms  d6  Compose:recompose
              cpu    4.3 / wall   23.8 ms  d5  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 6.8, AndroidOwner:draw 4.3, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 1.3, Record View#draw() 1.3
      other app threads meanwhile: Jit thread pool: JIT compiling java.lang.Object wi0.f(java.lang.Object, java. 30.0; Jit thread pool: Compiling baseline 29.3; HeapTaskDaemon: Background concurrent mark compact GC 87.3; DefaultDispatch: binder transaction 33.0; DefaultDispatch: binder transaction 6.7
  FRAME cpu 17.3 ms (wall 52.8) at +8001 ms | Choreographer#doFrame - resynced to 78393 in 22,0ms | inside: Choreographer#doFrame 78370
      main thread states (ms): R+ 18.9 Running 17.3 R 12.7 S 3.9
      cpu    4.6 / wall   10.5 ms  d1  animation
        cpu    4.2 / wall   10.1 ms  d2  Recomposer:recompose
          cpu    1.3 / wall    1.3 ms  d3  Compose:recompose
      cpu   12.8 / wall   42.3 ms  d1  traversal
        cpu   12.7 / wall   42.2 ms  d2  draw-VRI[MainActivity]
          cpu   12.7 / wall   38.3 ms  d3  Record View#draw()
            cpu    7.1 / wall   12.5 ms  d4  AndroidOwner:measureAndLayout
              cpu    3.4 / wall    8.6 ms  d5  Compose:recompose
            cpu    4.3 / wall   23.8 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 6.8, AndroidOwner:draw 4.3, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 1.3, Record View#draw() 1.3
      other app threads meanwhile: Jit thread pool: JIT compiling java.lang.Object wi0.f(java.lang.Object, java. 30.0; Jit thread pool: Compiling baseline 29.3; HeapTaskDaemon: Background concurrent mark compact GC 87.3; DefaultDispatch: binder transaction 33.0; DefaultDispatch: binder transaction 6.7
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 366/cpu 39, ui 339/cpu 24, ui 157/cpu 23, ui 309/cpu 9, ui 217/cpu 7, ui 8/cpu 5, ui 163/cpu 4, ui 88/cpu 3
SP cat-shelf-base: CPU samples by thread — main 2%, RenderThread 97%, other threads 1%
  main: exit_to_user_mode_loop 0.1%; memmove 0.1%; _raw_spin_unlock_irqrestore 0.1%; art::JNI<false>::GetStringLength(_JNIEnv*, _jstring*) 0.1%; @plt 0.0%; SkBitmap::SkBitmap() 0.0%; [DEDUPED] 0.0%; __virt_addr_valid 0.0%; ab4.l 0.0%; ak1.k0 0.0%
  RenderThread: goldfish_pipe_read_write 77.7%; internal_get_user_pages_fast 7.1%; preempt_schedule_irq 5.5%; unpin_user_pages 2.4%; mod_node_page_state 0.9%; finish_task_switch 0.3%; syscall_enter_from_user_mode 0.2%; exit_to_user_mode_loop 0.2%; read 0.2%; _raw_spin_unlock_irqrestore 0.1%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 3/3 | 51 (50–52) | 100 (100–100) | 400 (400–400) | 650 (550–650) | 850 (750–950) | 511 (403–536) | 86 (77–92) | 0.7 (0.7–1.6) | 4.9 (4.7–5.3) | 0.0 (0.0–0.0) | 439 (413–467)
cat-shelf | new | 3/3 | 50 (42–54) | 100 (100–100) | 300 (300–350) | 450 (450–450) | 500 (500–550) | 367 (350–371) | 82 (81–84) | 0.7 (0.6–0.9) | 3.2 (3.0–7.2) | 0.0 (0.0–0.0) | 302 (296–310)
cat-fling | base | 3/3 | 61 (54–61) | 98 (96–98) | 400 (350–400) | 550 (550–600) | 650 (650–700) | 438 (401–464) | 85 (79–88) | 0.7 (0.6–1.1) | 5.6 (4.4–8.4) | 0.0 (0.0–0.1) | 369 (364–404)
cat-shelf | base | 3/3 | 51 (49–57) | 98 (98–100) | 350 (300–350) | 450 (450–450) | 500 (500–500) | 349 (340–356) | 88 (84–96) | 0.5 (0.3–0.8) | 5.4 (4.9–6.7) | 0.0 (0.0–0.0) | 297 (296–298)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42k_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42k_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 2649 мс, последен 3117 мс | Пълно показване: медиана 2923 мс, последно 3379 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 2649 мс, последен 3117 мс" text="Пълно показване: медиана 2923 мс, последно 3379 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4389', '6268', '6554', '6740', '9143', '9992', '10216', '10368']): 879 in 155 groups
     180  W/Codec2Client: query -- param skipped: index = #.
     128  W/ColorUtils: expected specified color aspects (#:#:#:#)
      55  W/HWUI: Image decoding logging dropped!
      45  E/MediaCodec: Media Quality Service not found.
      45  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      45  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Unknown dataspace #
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4389', '6268', '6554', '6740', '9143', '9992', '10216', '10368']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 31
   skipped-frames events=31 max=202 total=1641
== Davey: 83
   davey events=83 max=3811ms median=856ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42m_28

```
part w42m_28; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
INSTALL new: Success 6250944 bytes
INSTALL base: Success 6194236 bytes
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3209 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42m_28-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42m_28-new: no hint for the other card at the end of the hub
MEMBER-IN w42m_28-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name no; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1821 ms
(appfront38: not yet — fg org.chyavorec.app.devb/org.chyavorec.app.MainActivity)
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42m_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42m_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42m_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## M. „Моето“: open, scroll the page, wallet, tabs, cover carousel, pull to refresh (3 rounds, alternating)
POS new: my tab [540 2211] home [99 2211] tabs [216 1232 | 540 904 | 900 904] card y 626
G42 my-open [new r1]: frames 39, janky 100.0% | total P50/P90/P95/P99 97/150/250/250 ms | GPU P50/P90 -/- | UI thread (last 39) P50/P90/P99 102.6/149.3/302.4 ms, >16.7 85%, >32 82% | slow UI 13, slow draw 30
G42 my-scroll [new r1]: frames 226, janky 94.2% | total P50/P90/P95/P99 97/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 102.4/124.1/156.7 ms, >16.7 93%, >32 93% | slow UI 83, slow draw 163
G42 my-wallet [new r1]: frames 36, janky 91.7% | total P50/P90/P95/P99 113/300/350/500 ms | GPU P50/P90 -/- | UI thread (last 36) P50/P90/P99 109.5/267.6/388.0 ms, >16.7 67%, >32 67% | slow UI 13, slow draw 27
WARN: tab bar not reached
G42 my-tabs [new r1]: frames 49, janky 95.9% | total P50/P90/P95/P99 113/200/300/300 ms | GPU P50/P90 -/- | UI thread (last 46) P50/P90/P99 106.2/179.5/331.3 ms, >16.7 96%, >32 96% | slow UI 22, slow draw 37
CAROUSEL new: header [] → swipe y none
G42 my-refresh [new r1]: frames 31, janky 96.8% | total P50/P90/P95/P99 53/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 102.8/110.4/120.1 ms, >16.7 94%, >32 94% | slow UI 8, slow draw 24
POS base: my tab [540 2211] home [99 2211] tabs [180 904 | 540 904 | 900 904] card y 626
G42 my-open [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 my-scroll [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 my-wallet [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 my-refresh [base r1]: frames 26, janky 96.2% | total P50/P90/P95/P99 101/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 129.8/142.8/198.5 ms, >16.7 92%, >32 92% | slow UI 11, slow draw 19
POS new: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
G42 my-open [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CAROUSEL new: header [748 1469 1017 1566] → swipe y 1854
G42 my-carousel [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
WARN: tab bar not reached
G42 my-refresh [new r2]: frames 32, janky 96.9% | total P50/P90/P95/P99 89/200/200/200 ms | GPU P50/P90 -/- | UI thread (last 32) P50/P90/P99 114.3/134.7/159.9 ms, >16.7 94%, >32 94% | slow UI 14, slow draw 24
POS base: my tab [540 2211] home [99 2211] tabs [216 1232 | 540 904 | 900 904] card y 626
G42 my-open [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-refresh [base r2]: frames 26, janky 96.2% | total P50/P90/P95/P99 150/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 130.7/152.0/213.9 ms, >16.7 92%, >32 92% | slow UI 9, slow draw 20
POS new: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
G42 my-open [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CAROUSEL new: header [748 1534 1017 1631] → swipe y 1919
G42 my-carousel [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
WARN: tab bar not reached
G42 my-refresh [new r3]: frames 27, janky 96.3% | total P50/P90/P95/P99 81/200/200/200 ms | GPU P50/P90 -/- | UI thread (last 27) P50/P90/P99 103.8/120.6/168.8 ms, >16.7 89%, >32 89% | slow UI 10, slow draw 20
POS base: my tab [540 2211] home [99 2211] tabs [216 1232 | 540 904 | 900 904] card y 626
G42 my-open [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-refresh [base r3]: frames 23, janky 95.7% | total P50/P90/P95/P99 44/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 131.4/148.9/156.6 ms, >16.7 91%, >32 91% | slow UI 6, slow draw 19
## M-T. 1.2.62 and 1.2.60 once more with a trace
POS new: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
G42 my-open [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-open-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 5.0 s, pid 18251, 0 main-thread slices, no thread states; offset assumed 0)
TR my-open-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
G42 my-scroll [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-scroll-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 19.0 s, pid 18251, 0 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
G42 my-wallet [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-wallet-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 4.8 s, pid 18251, 0 main-thread slices, no thread states; offset assumed 0)
TR my-wallet-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
CAROUSEL new: header [748 1528 1017 1625] → swipe y 1913
G42 my-carousel [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-carousel-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 6.1 s, pid 18251, 0 main-thread slices, no thread states; offset assumed 0)
TR my-carousel-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
WARN: tab bar not reached
G42 my-refresh [new rt]: frames 31, janky 96.8% | total P50/P90/P95/P99 69/200/200/200 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 110.0/131.3/163.3 ms, >16.7 94%, >32 94% | slow UI 17, slow draw 24
FS my-refresh-new: frames=31 | UI thread as JankStats (vsync→sync done): >32ms 29, >80ms 28, max 163 | total: >32ms 30, >80ms 29, max 251
  FRAME ui=163 total=168 ms at +1225 ms flags=0 [delay 44.5 input 0.1 anim 0.4 layout 0.1 draw 0.3 | rt 5.7]
  FRAME ui=152 total=157 ms at +1782 ms flags=0 [delay 22.3 input 0.1 anim 0.0 layout 0.1 draw 0.8 | rt 5.2]
  FRAME ui=131 total=251 ms at +1135 ms flags=0 [delay 84.1 input 0.1 anim 0.4 layout 0.1 draw 0.4 | rt 120.3]
  FRAME ui=131 total=239 ms at +1675 ms flags=0 [delay 98.1 input 0.1 anim 0.5 layout 0.1 draw 0.1 | rt 111.1]
  FRAME ui=131 total=240 ms at +1531 ms flags=0 [delay 90.8 input 0.1 anim 0.3 layout 0.1 draw 0.1 | rt 108.4]
  FRAME ui=130 total=221 ms at +739 ms flags=0 [delay 99.6 input 0.1 anim 2.2 layout 0.1 draw 0.3 | rt 93.0]
  FRAME ui=124 total=223 ms at +613 ms flags=0 [delay 94.9 input 0.8 anim 0.6 layout 0.1 draw 0.4 | rt 99.5]
  FRAME ui=119 total=136 ms at +470 ms flags=0 [delay 16.9 input 0.5 anim 3.4 layout 0.1 draw 0.3 | rt 29.7]
   (atrace 5.8 s, pid 20893, 304 main-thread slices, no thread states; offset assumed 0)
TR my-refresh-new (atrace): doFrame n=31; main-thread CPU per frame: >16ms 27, >32ms 17, >80ms 14, max 130.6 (wall max 131, mostly waiting for the RenderThread: DrawFrame max 131); outside frames: max 0.8 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 130.6 ms (wall 130.6) at +2777 ms | Choreographer#doFrame
      cpu  130.3 / wall  130.3 ms  d1  traversal
        cpu  130.2 / wall  130.2 ms  d2  draw
      self CPU by slice (ms): draw 129.5, AndroidOwner:draw 0.6
  FRAME cpu 117.7 ms (wall 117.7) at +2242 ms | Choreographer#doFrame
      cpu  117.1 / wall  117.1 ms  d1  traversal
        cpu  117.0 / wall  117.0 ms  d2  draw
      self CPU by slice (ms): draw 116.7
  FRAME cpu 111.9 ms (wall 111.9) at +1840 ms | Choreographer#doFrame
      cpu  110.2 / wall  110.2 ms  d1  traversal
        cpu  108.5 / wall  108.5 ms  d2  draw
      self CPU by slice (ms): draw 108.5, traversal 1.8, Recomposer:animation 1.1
  FRAME cpu 108.9 ms (wall 108.9) at +2636 ms | Choreographer#doFrame
      cpu  107.1 / wall  107.1 ms  d1  traversal
        cpu  107.0 / wall  107.0 ms  d2  draw
      self CPU by slice (ms): draw 107.0, Recomposer:animation 1.3
  FRAME cpu 102.8 ms (wall 102.8) at +1967 ms | Choreographer#doFrame
      cpu  102.4 / wall  102.4 ms  d1  traversal
        cpu  102.4 / wall  102.4 ms  d2  draw
      self CPU by slice (ms): draw 102.1
POS base: my tab [540 2211] home [99 2211] tabs [216 1232 | 540 904 | 900 904] card y 626
G42 my-open [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-open-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 4.3 s, pid 14042, 0 main-thread slices, no thread states; offset assumed 0)
TR my-open-base (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
G42 my-scroll [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-scroll-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 21.8 s, pid 14042, 0 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-base (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
G42 my-wallet [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-wallet-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 4.6 s, pid 14042, 0 main-thread slices, no thread states; offset assumed 0)
TR my-wallet-base (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
G42 my-refresh [base rt]: frames 27, janky 96.3% | total P50/P90/P95/P99 57/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 27) P50/P90/P99 138.2/152.8/194.8 ms, >16.7 93%, >32 93% | slow UI 14, slow draw 23
FS my-refresh-base: frames=27 | UI thread as JankStats (vsync→sync done): >32ms 25, >80ms 25, max 195 | total: >32ms 26, >80ms 26, max 299
  FRAME ui=195 total=299 ms at +1436 ms flags=0 [delay 176.8 input 0.1 anim 15.5 layout 0.1 draw 1.5 | rt 104.6]
  FRAME ui=160 total=284 ms at +796 ms flags=0 [delay 134.3 input 0.1 anim 1.1 layout 0.1 draw 0.3 | rt 123.5]
  FRAME ui=153 total=177 ms at +779 ms flags=0 [delay 7.9 input 0.1 anim 5.2 layout 0.1 draw 0.5 | rt 30.1]
  FRAME ui=153 total=273 ms at +174 ms flags=0 [delay 124.2 input 0.5 anim 0.4 layout 0.1 draw 0.3 | rt 122.3]
  FRAME ui=153 total=266 ms at +1125 ms flags=0 [delay 125.0 input 0.3 anim 1.6 layout 0.1 draw 0.4 | rt 117.4]
  FRAME ui=153 total=287 ms at +1281 ms flags=0 [delay 118.9 input 0.1 anim 16.1 layout 0.1 draw 0.3 | rt 139.9]
  FRAME ui=150 total=196 ms at +1419 ms flags=0 [delay 9.3 input 3.1 anim 0.3 layout 0.1 draw 0.3 | rt 46.5]
  FRAME ui=150 total=183 ms at +1090 ms flags=0 [delay 21.6 input 0.1 anim 0.4 layout 0.1 draw 0.3 | rt 34.0]
   (atrace 5.9 s, pid 14042, 280 main-thread slices, no thread states; offset assumed 0)
TR my-refresh-base (atrace): doFrame n=31; main-thread CPU per frame: >16ms 24, >32ms 15, >80ms 12, max 142.9 (wall max 143, mostly waiting for the RenderThread: DrawFrame max 140); outside frames: max 0.5 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 142.9 ms (wall 142.9) at +1864 ms | Choreographer#doFrame
      cpu    5.1 / wall    5.1 ms  d1  animation
      cpu  137.6 / wall  137.6 ms  d1  traversal
        cpu  137.5 / wall  137.5 ms  d2  draw
      self CPU by slice (ms): draw 137.0, Compose:applyChanges 3.2, animation 0.8, Compose:recompose 0.7
      other app threads meanwhile: Jit thread pool: Compiling 4.3; Jit thread pool: JIT compiling void ij0.<init>(ui6, byte) 4.4
  FRAME cpu 142.6 ms (wall 142.6) at +2506 ms | Choreographer#doFrame
      cpu  139.2 / wall  139.2 ms  d1  traversal
        cpu  139.1 / wall  139.1 ms  d2  draw
      self CPU by slice (ms): draw 138.9, Choreographer#doFrame 3.1
      other app threads meanwhile: arch_disk_io_0: Lock contention on a thread wait mutex (owner tid: 21909) 10.1
  FRAME cpu 141.8 ms (wall 141.8) at +1571 ms | Choreographer#doFrame
      cpu  137.4 / wall  137.4 ms  d1  traversal
        cpu  137.3 / wall  137.3 ms  d2  draw
      self CPU by slice (ms): draw 137.1, AndroidOwner:onTouch 1.8, Choreographer#doFrame 1.5, animation 0.8
  FRAME cpu 135.3 ms (wall 135.3) at +2189 ms | Choreographer#doFrame
      cpu  134.3 / wall  134.3 ms  d1  traversal
        cpu  134.2 / wall  134.2 ms  d2  draw
      self CPU by slice (ms): draw 134.0, Choreographer#doFrame 0.6
  FRAME cpu 133.1 ms (wall 133.1) at +1242 ms | Choreographer#doFrame
      cpu  127.2 / wall  127.2 ms  d1  traversal
        cpu  127.1 / wall  127.1 ms  d2  draw
      self CPU by slice (ms): draw 126.9, Choreographer#doFrame 5.2
## M-I. Idle: „Моето“ (wavy due line, cards) without input
IDLE my-top [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-reading [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-top [base]: 0 frames in 8 s without input (no continuous redraw)
## M-C. Checks: the tabs keep their place; wallet and carousel swipes do not take each other's gesture
POS new: my tab [540 2211] home [99 2211] tabs [216 1232 | 540 904 | 900 904] card y 626
TABS KEEP: after Home and back the selected tab is [Четене] (expected Четене)
TABS KEEP (app to background and back): [Четене]
(dismissed '=Не сега': text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" )
(dismissed '=Не сега': text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" )
(dismissed '=Не сега': text="ДЕМО ДАННИ — само за разработка, не са реални" text="Всички години" text="2026" )
CAROUSEL new: header [206 1051 954 1100] → swipe y 1388
GESTURE carousel swipe: wallet [none (no switch)] → [none (no switch)] (must not change); carousel content 23b8ce48 → 23b8ce48
GESTURE wallet swipe: wallet [none (no switch)] → [none (no switch)] (should change); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
interaction | ver | rounds | frames | janky % | P50 | P90 | P99 | UI P90 | UI P99 | UI >16.7 % | GPU P90
---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 4 | 0 (0–39) | 0 (0–100) | 4950 (97–4950) | 4950 (150–4950) | 4950 (250–4950) | 149 | 302 | 0 (0–85) | -
my-scroll | new | 4 | 0 (0–226) | 0 (0–94) | 4950 (97–4950) | 4950 (250–4950) | 4950 (250–4950) | 124 | 157 | 0 (0–93) | -
my-wallet | new | 4 | 0 (0–36) | 0 (0–92) | 4950 (113–4950) | 4950 (300–4950) | 4950 (500–4950) | 268 | 388 | 0 (0–67) | -
my-tabs | new | 1 | 49 | 96 | 113 | 200 | 300 | 180 | 331 | 96 | -
my-refresh | new | 4 | 31 (27–32) | 97 (96–97) | 75 (53–89) | 200 (150–200) | 200 (150–200) | 126 (110–135) | 162 (120–169) | 94 (89–94) | -
my-open | base | 4 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | -
my-scroll | base | 4 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | -
my-wallet | base | 4 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | -
my-refresh | base | 4 | 26 (23–27) | 96 (96–96) | 79 (44–150) | 225 (200–250) | 250 (250–250) | 150 (143–153) | 197 (157–214) | 92 (91–93) | -
my-carousel | new | 3 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | -
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42m_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42m_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: компилиран | Студен старт · 11 | Първи кадър: медиана 1114 мс, последен 1071 мс | Пълно показване: медиана 1243 мс, последно 1221 мс | Топъл старт · 4 | Първи кадър: медиана 478 мс, последен 292 мс | Насечени кадри по екрани
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: компилиран" text="Студен старт · 11" text="Първи кадър: медиана 1114 мс, последен 1071 мс" text="Пълно показване: медиана 1243 мс, последно 1221 мс" text="Топъл старт · 4" text="Първи кадър: медиана 478 мс, последен 292 мс" text="Насечени кадри по екрани" text="card/full: 63,5 % от 52 кадъра · най-бавен 385 мс" text="CPU време на кадъра (без видеокартата): средно 224 мс, най-бавен 571 мс" text="my: 48,9 % от 3615 кадъра · най-бавен 269 мс" text="CPU време на кадъра (без видеокартата): средно 159 мс
APP W/E lines (pids ['6046', '7544', '7731', '8696', '9094', '11246', '12447', '15674', '18251', '20893', '22682']): 123 in 79 groups
      12  E/eglCodecCommon: glUtilsParamSize: unknow param #
      11  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      11  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      11  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       2  W/BasicSecureTextField: 	at go#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#bd#-#-#ec-#ba-#eae#d#, generation=#)
       1  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       1  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       1  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       1  W/BasicSecureTextField: 	at v#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at v#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at j#.invoke(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at zz#.c(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at zz#.invoke(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at nh#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at l#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at wu#.f(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at zz#.e(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at zz#.f(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at xa.invoke(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at qo#.x(Unknown Source:#)
       1  W/BasicSecureTextField: 	at bl#.n(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at h#.j(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at fm#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at zk#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       1  W/BasicSecureTextField: 	at h#.B(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6046', '7544', '7731', '8696', '9094', '11246', '12447', '15674', '18251', '20893', '22682']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 6
   skipped-frames events=6 max=48 total=216
== Davey: 1
   davey events=1 max=878ms median=878ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42m_36x

```
part w42m_36x; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
INSTALL new: Success 6250944 bytes
INSTALL base: Success 6194236 bytes
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2827 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42m_36x-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42m_36x-new: no hint for the other card at the end of the hub
MEMBER-IN w42m_36x-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3644 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42m_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42m_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42m_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## M. „Моето“: open, scroll the page, wallet, tabs, cover carousel, pull to refresh (3 rounds, alternating)
POS new: my tab [540 2274] home [100 2274] tabs [214 1297 | 540 969 | 900 969] card y 691
G42 my-open [new r1]: frames 24, janky 100.0% | total P50/P90/P95/P99 300/400/400/400 ms | GPU P50/P90 4950/4950 | UI thread (last 23) P50/P90/P99 218.9/302.1/307.0 ms, >16.7 91%, >32 91% | slow UI 12, slow draw 24
G42 my-scroll [new r1]: frames 94, janky 100.0% | total P50/P90/P95/P99 400/800/800/950 ms | GPU P50/P90 4950/4950 | UI thread (last 94) P50/P90/P99 322.0/586.6/719.9 ms, >16.7 89%, >32 89% | slow UI 46, slow draw 94
G42 my-wallet [new r1]: frames 25, janky 100.0% | total P50/P90/P95/P99 400/550/600/850 ms | GPU P50/P90 4950/4950 | UI thread (last 25) P50/P90/P99 306.0/497.7/588.8 ms, >16.7 88%, >32 88% | slow UI 16, slow draw 25
WARN: tab bar not reached
G42 my-tabs [new r1]: frames 29, janky 100.0% | total P50/P90/P95/P99 300/500/500/600 ms | GPU P50/P90 4950/4950 | UI thread (last 28) P50/P90/P99 258.2/376.8/586.5 ms, >16.7 93%, >32 93% | slow UI 21, slow draw 29
CAROUSEL new: header [] → swipe y none
G42 my-refresh [new r1]: frames 20, janky 100.0% | total P50/P90/P95/P99 300/300/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 20) P50/P90/P99 238.7/258.3/268.6 ms, >16.7 90%, >32 90% | slow UI 9, slow draw 20
POS base: my tab [540 2274] home [100 2274] tabs [180 969 | 540 969 | 900 969] card y 691
G42 my-open [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 my-scroll [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 my-wallet [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 my-refresh [base r1]: frames 14, janky 100.0% | total P50/P90/P95/P99 650/750/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 476.6/605.8/715.2 ms, >16.7 86%, >32 86% | slow UI 8, slow draw 14
POS new: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 my-open [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CAROUSEL new: header [748 1493 1017 1590] → swipe y 1878
G42 my-carousel [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
WARN: tab bar not reached
G42 my-refresh [new r2]: frames 23, janky 100.0% | total P50/P90/P95/P99 300/350/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 23) P50/P90/P99 251.0/293.4/306.9 ms, >16.7 91%, >32 91% | slow UI 13, slow draw 23
POS base: my tab [540 2274] home [100 2274] tabs [214 1297 | 540 969 | 900 969] card y 691
G42 my-open [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-refresh [base r2]: frames 14, janky 100.0% | total P50/P90/P95/P99 600/900/900/900 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 474.9/684.8/785.3 ms, >16.7 86%, >32 86% | slow UI 7, slow draw 14
POS new: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 my-open [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CAROUSEL new: header [748 1350 1017 1447] → swipe y 1735
G42 my-carousel [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
WARN: tab bar not reached
G42 my-refresh [new r3]: frames 18, janky 100.0% | total P50/P90/P95/P99 300/350/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 18) P50/P90/P99 241.9/278.0/326.6 ms, >16.7 89%, >32 83% | slow UI 12, slow draw 18
POS base: my tab [540 2274] home [100 2274] tabs [214 1297 | 540 969 | 900 969] card y 691
G42 my-open [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-scroll [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-wallet [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
G42 my-refresh [base r3]: frames 19, janky 100.0% | total P50/P90/P95/P99 700/800/850/850 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 494.3/593.3/725.3 ms, >16.7 89%, >32 89% | slow UI 16, slow draw 19
## M-T. 1.2.62 and 1.2.60 once more with a trace
POS new: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 my-open [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-open-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 5.3 s, pid 16324, 9 main-thread slices / 9 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 2.9 (wall max 5, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 1.5 ms CPU
G42 my-scroll [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-scroll-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 21.6 s, pid 16324, 20 main-thread slices / 13 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-new (perfetto): doFrame n=2; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.6 ms CPU
G42 my-wallet [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-wallet-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 6.8 s, pid 16324, 13 main-thread slices / 11 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-wallet-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.6 ms CPU
CAROUSEL new: header [748 1496 1017 1593] → swipe y 1881
G42 my-carousel [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-carousel-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 7.1 s, pid 16324, 33 main-thread slices / 9 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-carousel-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 1, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.8 ms CPU
WARN: tab bar not reached
G42 my-refresh [new rt]: frames 18, janky 100.0% | total P50/P90/P95/P99 300/350/400/400 ms | GPU P50/P90 4950/4950 | UI thread (last 18) P50/P90/P99 245.7/289.5/313.7 ms, >16.7 89%, >32 89% | slow UI 11, slow draw 18
FS my-refresh-new: frames=18 | UI thread as JankStats (vsync→sync done): >32ms 16, >80ms 15, max 314 | total: >32ms 18, >80ms 17, max 502
  FRAME ui=314 total=501 ms at +1700 ms flags=0 [delay 189.1 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 187.8]
  FRAME ui=306 total=500 ms at +1583 ms flags=0 [delay 113.3 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 194.4]
  FRAME ui=290 total=385 ms at +533 ms flags=0 [delay 112.9 input 0.4 anim 0.2 layout 0.0 draw 0.7 | rt 95.5]
  FRAME ui=268 total=458 ms at +650 ms flags=0 [delay 173.9 input 0.5 anim 0.7 layout 0.0 draw 0.2 | rt 190.1]
  FRAME ui=265 total=473 ms at +1300 ms flags=0 [delay 146.0 input 0.0 anim 11.7 layout 0.0 draw 0.3 | rt 208.4]
  FRAME ui=256 total=449 ms at +133 ms flags=0 [delay 135.5 input 0.6 anim 0.3 layout 0.0 draw 0.3 | rt 193.3]
  FRAME ui=250 total=453 ms at +1050 ms flags=0 [delay 148.1 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 204.6]
  FRAME ui=247 total=502 ms at +1450 ms flags=0 [delay 125.7 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 256.2]
   (trace 7.0 s, pid 18671, 434 main-thread slices / 154 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-refresh-new (perfetto): doFrame n=33; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 3.2 (wall max 196, mostly waiting for the RenderThread: DrawFrame max 192); outside frames: max 1.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 197/cpu 4, ui 247/cpu 3, ui 265/cpu 3, ui 246/cpu 2, ui 16/cpu 2, ui 256/cpu 2, ui 268/cpu 1, ui 290/cpu 1
POS base: my tab [540 2274] home [100 2274] tabs [214 1297 | 540 969 | 900 969] card y 691
G42 my-open [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-open-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 5.0 s, pid 12639, 2 main-thread slices / 2 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-base (perfetto): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.5 ms CPU
G42 my-scroll [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-scroll-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 22.5 s, pid 12639, 31 main-thread slices / 12 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-base (perfetto): doFrame n=3; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 2.9 (wall max 85, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 1.6 ms CPU
G42 my-wallet [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS my-wallet-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 6.8 s, pid 12639, 13 main-thread slices / 11 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-wallet-base (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.5 ms CPU
G42 my-refresh [base rt]: frames 19, janky 100.0% | total P50/P90/P95/P99 600/850/900/900 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 428.5/594.6/784.4 ms, >16.7 89%, >32 89% | slow UI 12, slow draw 19
FS my-refresh-base: frames=19 | UI thread as JankStats (vsync→sync done): >32ms 17, >80ms 17, max 784 | total: >32ms 19, >80ms 19, max 1054
  FRAME ui=784 total=1054 ms at +467 ms flags=0 [delay 312.0 input 0.7 anim 0.4 layout 0.0 draw 0.3 | rt 273.5]
  FRAME ui=645 total=951 ms at +2883 ms flags=0 [delay 339.9 input 0.0 anim 1.7 layout 0.0 draw 1.4 | rt 306.5]
  FRAME ui=595 total=937 ms at +2117 ms flags=0 [delay 339.5 input 0.0 anim 0.2 layout 0.0 draw 0.3 | rt 342.5]
  FRAME ui=570 total=923 ms at +1883 ms flags=0 [delay 229.6 input 0.0 anim 0.2 layout 0.0 draw 0.3 | rt 353.3]
  FRAME ui=556 total=1018 ms at +783 ms flags=0 [delay 471.7 input 0.0 anim 5.1 layout 0.0 draw 1.0 | rt 463.0]
  FRAME ui=522 total=938 ms at +1350 ms flags=0 [delay 349.2 input 0.0 anim 1.1 layout 0.0 draw 0.0 | rt 416.1]
  FRAME ui=518 total=941 ms at +3650 ms flags=0 [delay 312.7 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 424.2]
  FRAME ui=505 total=852 ms at +2717 ms flags=0 [delay 157.5 input 0.0 anim 0.2 layout 0.0 draw 0.3 | rt 346.7]
   (trace 7.3 s, pid 12639, 433 main-thread slices / 145 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-refresh-base (perfetto): doFrame n=37; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 3.6 (wall max 475, mostly waiting for the RenderThread: DrawFrame max 469); outside frames: max 0.8 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 556/cpu 5, ui 645/cpu 3, ui 428/cpu 2, ui 784/cpu 2, ui 414/cpu 1, ui 595/cpu 1, ui 404/cpu 1, ui 412/cpu 1
## M-I. Idle: „Моето“ (wavy due line, cards) without input
IDLE my-top [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-reading [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-top [base]: 0 frames in 8 s without input (no continuous redraw)
## M-C. Checks: the tabs keep their place; wallet and carousel swipes do not take each other's gesture
POS new: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
CAROUSEL new: header [748 1186 1017 1283] → swipe y 1571
GESTURE carousel swipe: wallet [library] → [none (no switch)] (must not change); carousel content ff7a2fa6 → 3aec4414
WARN: tab bar not reached
GESTURE wallet swipe: wallet [none (no switch)] → [none (no switch)] (should change); text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
interaction | ver | rounds | frames | janky % | P50 | P90 | P99 | UI P90 | UI P99 | UI >16.7 % | GPU P90
---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 4 | 0 (0–24) | 0 (0–100) | 4950 (300–4950) | 4950 (400–4950) | 4950 (400–4950) | 302 | 307 | 0 (0–91) | 4950 (4950–4950)
my-scroll | new | 4 | 0 (0–94) | 0 (0–100) | 4950 (400–4950) | 4950 (800–4950) | 4950 (950–4950) | 587 | 720 | 0 (0–89) | 4950 (4950–4950)
my-wallet | new | 4 | 0 (0–25) | 0 (0–100) | 4950 (400–4950) | 4950 (550–4950) | 4950 (850–4950) | 498 | 589 | 0 (0–88) | 4950 (4950–4950)
my-tabs | new | 1 | 29 | 100 | 300 | 500 | 600 | 377 | 586 | 93 | 4950
my-refresh | new | 4 | 19 (18–23) | 100 (100–100) | 300 (300–300) | 350 (300–350) | 350 (350–400) | 284 (258–293) | 310 (269–327) | 89 (89–91) | 4950 (4950–4950)
my-open | base | 4 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | 4950 (4950–4950)
my-scroll | base | 4 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | 4950 (4950–4950)
my-wallet | base | 4 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | 4950 (4950–4950)
my-refresh | base | 4 | 16 (14–19) | 100 (100–100) | 625 (600–700) | 825 (750–900) | 875 (750–900) | 600 (593–685) | 755 (715–785) | 88 (86–90) | 4950 (4950–4950)
my-carousel | new | 3 | 0 (0–0) | 0 (0–0) | 4950 (4950–4950) | 4950 (4950–4950) | 4950 (4950–4950) | - | - | 0 (0–0) | 4950 (4950–4950)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42m_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42m_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: компилиран | Студен старт · 11 | Първи кадър: медиана 2618 мс, последен 1214 мс | Пълно показване: медиана 2868 мс, последно 1319 мс | Топъл старт · 7 | Първи кадър: медиана 980 мс, последен 980 мс | Насечени кадри по екрани
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: компилиран" text="Студен старт · 11" text="Първи кадър: медиана 2618 мс, последен 1214 мс" text="Пълно показване: медиана 2868 мс, последно 1319 мс" text="Топъл старт · 7" text="Първи кадър: медиана 980 мс, последен 980 мс" text="Насечени кадри по екрани" text="my: 1,3 % от 1618 кадъра · най-бавен 521 мс" text="CPU време на кадъра (без видеокартата): средно 412 мс, най-бавен 1081 мс" text="card/full: 0,6 % от 158 кадъра · най-бавен 590 мс" text="CPU време на кадъра (без видеокартата): средно 544 мс, най-бавен 1006 мс" 
APP W/E lines (pids ['4546', '6327', '6515', '7564', '7977', '10078', '11239', '14048', '16324', '18671', '20828']): 965 in 114 groups
     232  W/Codec2Client: query -- param skipped: index = #.
     167  W/ColorUtils: expected specified color aspects (#:#:#:#)
      71  W/HWUI: Image decoding logging dropped!
      58  E/MediaCodec: Media Quality Service not found.
      58  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      58  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      17  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      11  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      11  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      11  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      11  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      11  W/HWUI: Unknown dataspace #
      11  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#df#f#
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#e#f#
       4  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       3  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       3  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ro#.l()(r#-map-id-f#e#aeed#ffd#dfbd#
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@be#f#f
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#e#ec
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#c#
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4546', '6327', '6515', '7564', '7977', '10078', '11239', '14048', '16324', '18671', '20828']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 41
   skipped-frames events=41 max=161 total=2070
== Davey: 320
   davey events=320 max=1963ms median=790ms
== NativeLink: 11
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42s_28

```
part w42s_28; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
simpleperf: simpleperf I command.cpp:131] Simpleperf version 1.74f2a594236e
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
## S — new alone: cold start ×5 (am start -W TotalTime), then the memory after five minutes of use
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2022 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
(hub38: not on the tab root — back: )
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COLD new: TotalTime ms [ 1216 1419 1375 1348 1546 ]; median 1375
PROCESS new: pid before the 5 min 9143, after 9143 (the same process — never killed); in front: org.chyavorec.app.dev/org.chyavorec.app.MainActivity
MEM 5min-new         PSS=108522KB  Java=16496KB  Native=40472KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=?KB  Views=14 Activities=1
  MEM new:  Native Heap 40565 40472 0 0 57344 42284 15059
  MEM new:  Java Heap: 16496
  MEM new:  Native Heap: 40472
  MEM new:  TOTAL: 108522 TOTAL SWAP PSS: 0
## S — base alone: cold start ×5 (am start -W TotalTime), then the memory after five minutes of use
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1920 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42s_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42s_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42s_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COLD base: TotalTime ms [ 1133 1278 1315 1273 1223 ]; median 1273
PROCESS base: pid before the 5 min 14472, after 14472 (the same process — never killed); in front: org.chyavorec.app.dev/org.chyavorec.app.MainActivity
MEM 5min-base        PSS=101191KB  Java=14432KB  Native=39612KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=?KB  Views=14 Activities=1
  MEM base:  Native Heap 39696 39612 0 0 55296 41049 14246
  MEM base:  Java Heap: 14432
  MEM base:  Native Heap: 39612
  MEM base:  TOTAL: 101191 TOTAL SWAP PSS: 0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42s_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42s_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 11 | Първи кадър: медиана 1210 мс, последен 1142 мс | Пълно показване: медиана 1370 мс, последно 1183 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 11" text="Първи кадър: медиана 1210 мс, последен 1142 мс" text="Пълно показване: медиана 1370 мс, последно 1183 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['6145', '7608', '7784', '8130', '8362', '8559', '8676', '8860', '8935', '9009', '9073', '9143', '12007', '12904', '13081', '13678', '13883', '14009', '14195', '14257', '14336', '14404', '14472']): 709 in 127 groups
      32  E/eglCodecCommon: glUtilsParamSize: unknow param #
      23  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      23  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      23  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
      17  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       9  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: 	at hk#.d(r#-map-id-#e#eaf#ce#ccf#b#efcbf#ac#bf#d#cc#cbbeb#e#d:#)
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       8  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       8  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       8  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6145', '7608', '7784', '8130', '8362', '8559', '8676', '8860', '8935', '9009', '9073', '9143', '12007', '12904', '13081', '13678', '13883', '14009', '14195', '14257', '14336', '14404', '14472']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 33
   skipped-frames events=33 max=44 total=1132
== Davey: 48
   davey events=48 max=1292ms median=798ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42s_36x

```
part w42s_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532296 kB; emulation EGL
## S — new alone: cold start ×5 (am start -W TotalTime), then the memory after five minutes of use
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2737 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COLD new: TotalTime ms [ 2414 1928 1756 1855 1958 ]; median 1928
PROCESS new: pid before the 5 min 7996, after 7996 (the same process — never killed); in front: org.chyavorec.app.dev/org.chyavorec.app.MainActivity
MEM 5min-new         PSS=91952KB  Java=10932KB  Native=37148KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=60)  RSS=203252KB  Views=14 Activities=1
  MEM new:  Native Heap 37242 37148 80 30 38148 51920 40067 7109
  MEM new:  Java Heap: 10932 31284
  MEM new:  Native Heap: 37148 38148
  MEM new:  TOTAL PSS: 91952 TOTAL RSS: 203252 TOTAL SWAP PSS: 288
## S — base alone: cold start ×5 (am start -W TotalTime), then the memory after five minutes of use
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2806 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42s_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42s_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42s_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COLD base: TotalTime ms [ 1707 2101 2039 2064 1796 ]; median 2039
PROCESS base: pid before the 5 min 12732, after 12732 (the same process — never killed); in front: org.chyavorec.app.dev/org.chyavorec.app.MainActivity
MEM 5min-base        PSS=91464KB  Java=9404KB  Native=37984KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=76)  RSS=201612KB  Views=14 Activities=1
  MEM base:  Native Heap 38078 37984 80 30 38984 51868 40311 7381
  MEM base:  Java Heap: 9404 29736
  MEM base:  Native Heap: 37984 38984
  MEM base:  TOTAL PSS: 91464 TOTAL RSS: 201612 TOTAL SWAP PSS: 293
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42s_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42s_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 11 | Първи кадър: медиана 1730 мс, последен 1484 мс | Пълно показване: медиана 2029 мс, последно 2029 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 11" text="Първи кадър: медиана 1730 мс, последен 1484 мс" text="Пълно показване: медиана 2029 мс, последно 2029 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['4515', '6190', '6433', '6870', '7054', '7318', '7473', '7675', '7755', '7834', '7915', '7996', '10187', '11017', '11199', '11797', '12066', '12213', '12419', '12500', '12576', '12652', '12732']): 2311 in 173 groups
     552  W/Codec2Client: query -- param skipped: index = #.
     385  W/ColorUtils: expected specified color aspects (#:#:#:#)
     163  W/HWUI: Image decoding logging dropped!
     138  E/MediaCodec: Media Quality Service not found.
     138  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     138  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      25  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      23  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      23  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      23  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      23  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      23  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      23  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      23  W/HWUI: Unknown dataspace #
      19  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      15  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      12  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      12  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=fo#@#bc#a
      11  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@#
       7  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       7  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       7  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       7  W/BasicSecureTextField: 	at hk#.d(r#-map-id-#e#eaf#ce#ccf#b#efcbf#ac#bf#d#cc#cbbeb#e#d:#)
       6  W/BasicSecureTextField: 	at d#.c(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4515', '6190', '6433', '6870', '7054', '7318', '7473', '7675', '7755', '7834', '7915', '7996', '10187', '11017', '11199', '11797', '12066', '12213', '12419', '12500', '12576', '12652', '12732']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 31
   skipped-frames events=31 max=130 total=1514
== Davey: 113
   davey events=113 max=1559ms median=777ms
== NativeLink: 23
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42t_36x

```
part w42t_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4988 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## T. The bottom bar with touch exploration (as TalkBack), verdict by screenshots — no uiautomator between turning it on and the verdict
T0 control (no TalkBack, uiautomator allowed here): top [VISIBLE (y 2253–2295)] → mouse wheel down [HIDDEN (not in the tree)], the list moved aed82e31 → b0fee2cb; touch exploration now [system touchExplorationEnabled=false; app process: TX flg=0x400000 cmp=org.pc.helper/.Cmd }] → control OK (visible and hidden reference screenshots taken)
A11Y service: 12-25 17:15:36.420  7396  7396 I PCA11Y  : connected flags=80
touch exploration true: touchExplorationEnabled=true
  T1-turned-on-while-running: before the scroll [system touchExplorationEnabled=true; app process: TX flg=0x400000 cmp=org.pc.helper/.Cmd }], after [system touchExplorationEnabled=true; app process: TX flg=0x400000 cmp=org.pc.helper/.Cmd }]; before: VISIBLE (Δ to the visible bar 0.0, to hidden 37.7)
CHECK T1-turned-on-while-running: INCONCLUSIVE — touch exploration not on in both readings; bar after [VISIBLE (Δ to the visible bar 0.0, to hidden 37.7)], +5 s [VISIBLE (Δ to the visible bar 0.0, to hidden 37.7)]
  cold start with touch exploration on, straight into the catalogue (no tap): Status: ok
  T2-started-with-it-on: before the scroll [system touchExplorationEnabled=true; app process: TX flg=0x400000 cmp=org.pc.helper/.Cmd }], after [system touchExplorationEnabled=true; app process: TX flg=0x400000 cmp=org.pc.helper/.Cmd }]; before: VISIBLE (Δ to the visible bar 0.0, to hidden 37.7)
CHECK T2-started-with-it-on: INCONCLUSIVE — touch exploration not on in both readings; bar after [VISIBLE (Δ to the visible bar 0.0, to hidden 37.7)], +5 s [VISIBLE (Δ to the visible bar 0.0, to hidden 37.7)]
touch exploration false: touchExplorationEnabled=false
T3 touch exploration off again: [system touchExplorationEnabled=false; app process: TX flg=0x400000 cmp=org.pc.helper/.Cmd }]
CHECK T3 control after turning it off: VISIBLE (Δ to the visible bar 0.0, to hidden 37.7) (HIDDEN expected)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42t_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w42t_36x app FATAL blocks: 0; ANR of the app: 0
12-25 17:09:31.456   640  2527 E ActivityManager: ANR in com.google.android.gms.persistent
12-25 17:09:31.456   640  2527 E ActivityManager: PID: 1364
12-25 17:09:31.456   640  2527 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: компилиран | Студен старт · 5 | Първи кадър: медиана 3292 мс, последен 3127 мс | Пълно показване: медиана 3852 мс, последно 3192 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: компилиран" text="Студен старт · 5" text="Първи кадър: медиана 3292 мс, последен 3127 мс" text="Пълно показване: медиана 3852 мс, последно 3192 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4060', '6499', '6752', '6914', '7586']): 496 in 111 groups
     104  W/Codec2Client: query -- param skipped: index = #.
      80  W/ColorUtils: expected specified color aspects (#:#:#:#)
      29  W/HWUI: Image decoding logging dropped!
      27  E/MediaCodec: Media Quality Service not found.
      27  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      27  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       5  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       5  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       5  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       5  W/HWUI: Unknown dataspace #
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       4  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/AccessibilityDelegate: Drawing order is not available, was AccessibilityNodeInfo requested for a child node before its parent?
       3  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@a#fbfd#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@c#f#f
       2  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at fo# po#.i(long, java.lang.String)(r
       2  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4060', '6499', '6752', '6914', '7586']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 25
   skipped-frames events=25 max=163 total=1456
== Davey: 85
   davey events=85 max=3073ms median=912ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w42w_28

```
part w42w_28; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 28
simpleperf: simpleperf I command.cpp:131] Simpleperf version 1.74f2a594236e
DEVICE: Android SDK built for x86_64 API 28; cpus ; MemTotal 1530900 kB;  EGL
## w42w_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2010 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
(hub38: not on the tab root — back: )
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 news-scroll [new r1] valid: frames 76, janky 93.4% | total P50/P90/P95/P99 89/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 76) P50/P90/P99 112.5/147.3/166.2 ms, >16.7 86%, >32 83% | main-thread work P50/P90 0.5/4.2 (layout P90 0.1) | RenderThread P50/P90 59.6/113.8 ms | slow UI 26, slow draw 68
G42 news-scroll [new r2] valid: frames 37, janky 83.8% | total P50/P90/P95/P99 73/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 37) P50/P90/P99 78.4/130.6/174.1 ms, >16.7 65%, >32 62% | main-thread work P50/P90 1.1/3.9 (layout P90 0.0) | RenderThread P50/P90 61.9/103.9 ms | slow UI 11, slow draw 30
G42 news-scroll [new r3] valid: frames 45, janky 86.7% | total P50/P90/P95/P99 77/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 45) P50/P90/P99 79.8/133.4/181.1 ms, >16.7 71%, >32 67% | main-thread work P50/P90 1.3/10.2 (layout P90 0.0) | RenderThread P50/P90 62.3/102.5 ms | slow UI 17, slow draw 39
G42 news-scroll [new rp] valid: frames 41, janky 85.4% | total P50/P90/P95/P99 65/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 41) P50/P90/P99 78.1/124.0/133.4 ms, >16.7 68%, >32 63% | main-thread work P50/P90 1.0/5.9 (layout P90 0.0) | RenderThread P50/P90 46.5/101.4 ms | slow UI 15, slow draw 34
FS news-scroll-new: frames=41 | UI thread as JankStats (vsync→sync done): >32ms 26, >80ms 20, max 133 | total: >32ms 35, >80ms 32, max 241
  FRAME ui=133 total=241 ms at +306 ms flags=0 [delay 95.8 input 0.0 anim 0.8 layout 0.0 draw 0.1 | rt 108.1]
  FRAME ui=129 total=167 ms at +272 ms flags=0 [delay 27.5 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 38.1]
  FRAME ui=128 total=230 ms at +171 ms flags=0 [delay 91.1 input 0.0 anim 0.2 layout 0.0 draw 2.8 | rt 103.0]
  FRAME ui=125 total=159 ms at +1926 ms flags=0 [delay 37.4 input 0.5 anim 4.4 layout 0.0 draw 1.1 | rt 38.8]
  FRAME ui=124 total=161 ms at +137 ms flags=0 [delay 23.9 input 0.0 anim 0.5 layout 0.0 draw 0.1 | rt 37.5]
  FRAME ui=123 total=224 ms at +4793 ms flags=0 [delay 97.6 input 0.0 anim 0.3 layout 0.0 draw 0.2 | rt 101.0]
  FRAME ui=120 total=212 ms at +1968 ms flags=0 [delay 82.5 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 95.0]
  FRAME ui=118 total=139 ms at +4776 ms flags=0 [delay 0.4 input 0.0 anim 1.8 layout 0.0 draw 0.1 | rt 25.3]
   (atrace 13.4 s, pid 7742, 904 main-thread slices, no thread states; offset assumed 0)
TR news-scroll-new (atrace): doFrame n=84; main-thread CPU per frame: >16ms 26, >32ms 21, >80ms 12, max 113.9 (wall max 114, mostly waiting for the RenderThread: DrawFrame max 119); outside frames: max 17.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 113.9 ms (wall 113.9) at +7335 ms | Choreographer#doFrame
      cpu  112.1 / wall  112.1 ms  d1  traversal
        cpu  112.1 / wall  112.1 ms  d2  draw
      self CPU by slice (ms): draw 111.9, Recomposer:animation 1.8
  FRAME cpu 102.0 ms (wall 102.0) at +2858 ms | Choreographer#doFrame
      cpu  101.8 / wall  101.8 ms  d1  traversal
        cpu  101.7 / wall  101.7 ms  d2  draw
      self CPU by slice (ms): draw 101.6
  FRAME cpu 100.6 ms (wall 100.6) at +2719 ms | Choreographer#doFrame
      cpu  100.1 / wall  100.1 ms  d1  traversal
        cpu   99.8 / wall   99.8 ms  d2  draw
      self CPU by slice (ms): draw 99.7
  FRAME cpu 100.3 ms (wall 100.3) at +6416 ms | Choreographer#doFrame
      cpu  100.1 / wall  100.1 ms  d1  traversal
        cpu  100.1 / wall  100.1 ms  d2  draw
      self CPU by slice (ms): draw 100.1
  FRAME cpu 99.9 ms (wall 99.9) at +3639 ms | Choreographer#doFrame
      cpu   99.9 / wall   99.9 ms  d1  traversal
        cpu   99.8 / wall   99.8 ms  d2  draw
      self CPU by slice (ms): draw 99.8
SP news-scroll-new: CPU samples by thread — main 13%, RenderThread 86%, other threads 1%
  main: _raw_spin_unlock_irq 0.8%; @plt 0.5%; _raw_spin_unlock_irqrestore 0.5%; android.view.Choreographer.doFrame 0.5%; QuickImtConflictTrampoline 0.2%; __do_page_fault 0.2%; android.graphics.Outline.<init> 0.2%; android.inputmethodservice.AbstractInputMethodService$AbstractInputMethodSessionImpl.isEnabled [DEDUPED] 0.2%; android.os.Looper.loop 0.2%; android.view.InputEventReceiver.dispatchInputEvent 0.2%
  RenderThread: transfer_max_buffers 61.9%; get_user_pages_fast 5.2%; preempt_schedule_irq 4.7%; put_page 2.5%; __softirqentry_text_start 2.0%; _raw_spin_unlock_irqrestore 1.5%; entry_SYSCALL_64_after_swapgs 0.8%; GrRenderTargetContext::addDrawOp(GrClip const&, std::__1::unique_ptr<GrDrawOp, std::__1::default_delete<GrDraw 0.5%; __bpf_prog_run 0.5%; GrAtlasTextBlob::computeSubRunBounds(SkRect*, int, int, SkMatrix const&, float, float) 0.2%
## w42w_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1955 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 news-scroll [base r1] valid: frames 137, janky 94.9% | total P50/P90/P95/P99 105/200/200/300 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 123.7/159.7/264.6 ms, >16.7 90%, >32 90% | main-thread work P50/P90 0.3/3.7 (layout P90 0.1) | RenderThread P50/P90 69.3/116.5 ms | slow UI 52, slow draw 127
G42 news-scroll [base r2] valid: frames 50, janky 88.0% | total P50/P90/P95/P99 89/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 50) P50/P90/P99 103.0/149.1/193.6 ms, >16.7 80%, >32 74% | main-thread work P50/P90 0.7/3.3 (layout P90 0.1) | RenderThread P50/P90 37.4/118.3 ms | slow UI 14, slow draw 43
G42 news-scroll [base r3] valid: frames 31, janky 80.7% | total P50/P90/P95/P99 48/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 79.2/112.5/139.8 ms, >16.7 58%, >32 58% | main-thread work P50/P90 1.4/7.0 (layout P90 0.0) | RenderThread P50/P90 39.1/112.6 ms | slow UI 9, slow draw 25
G42 news-scroll [base rp] valid: frames 33, janky 81.8% | total P50/P90/P95/P99 89/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 33) P50/P90/P99 76.3/118.1/152.5 ms, >16.7 58%, >32 52% | main-thread work P50/P90 1.5/6.7 (layout P90 0.0) | RenderThread P50/P90 78.6/114.0 ms | slow UI 13, slow draw 25
FS news-scroll-base: frames=33 | UI thread as JankStats (vsync→sync done): >32ms 17, >80ms 15, max 152 | total: >32ms 27, >80ms 27, max 222
  FRAME ui=152 total=180 ms at +997 ms flags=0 [delay 79.5 input 0.3 anim 3.6 layout 0.0 draw 0.4 | rt 28.5]
  FRAME ui=148 total=181 ms at +4784 ms flags=0 [delay 32.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 35.6]
  FRAME ui=132 total=182 ms at +2976 ms flags=0 [delay 15.7 input 0.0 anim 0.4 layout 0.0 draw 0.1 | rt 50.3]
  FRAME ui=118 total=151 ms at +3897 ms flags=0 [delay 0.3 input 0.0 anim 0.1 layout 0.0 draw 0.3 | rt 33.4]
  FRAME ui=117 total=213 ms at +58 ms flags=0 [delay 91.3 input 0.3 anim 3.1 layout 0.0 draw 0.5 | rt 99.8]
  FRAME ui=112 total=129 ms at +41 ms flags=0 [delay 2.3 input 0.5 anim 0.3 layout 0.0 draw 1.8 | rt 21.7]
  FRAME ui=108 total=222 ms at +2885 ms flags=0 [delay 75.0 input 0.8 anim 18.0 layout 0.0 draw 0.1 | rt 116.2]
  FRAME ui=107 total=154 ms at +2089 ms flags=0 [delay 9.7 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 47.2]
   (atrace 12.0 s, pid 10907, 758 main-thread slices, no thread states; offset assumed 0)
TR news-scroll-base (atrace): doFrame n=72; main-thread CPU per frame: >16ms 18, >32ms 14, >80ms 9, max 122.9 (wall max 123, mostly waiting for the RenderThread: DrawFrame max 140); outside frames: max 18.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 122.9 ms (wall 122.9) at +6067 ms | Choreographer#doFrame
      cpu  122.8 / wall  122.8 ms  d1  traversal
        cpu  122.7 / wall  122.7 ms  d2  draw
      self CPU by slice (ms): draw 122.5
  FRAME cpu 116.0 ms (wall 116.0) at +5162 ms | Choreographer#doFrame
      cpu  115.6 / wall  115.6 ms  d1  traversal
        cpu  115.6 / wall  115.6 ms  d2  draw
      self CPU by slice (ms): draw 115.5
  FRAME cpu 112.5 ms (wall 112.5) at +6987 ms | Choreographer#doFrame
      cpu  112.5 / wall  112.5 ms  d1  traversal
        cpu  112.5 / wall  112.5 ms  d2  draw
      self CPU by slice (ms): draw 112.3
  FRAME cpu 110.2 ms (wall 110.2) at +4269 ms | Choreographer#doFrame
      cpu  110.1 / wall  110.1 ms  d1  traversal
        cpu  110.1 / wall  110.1 ms  d2  draw
      self CPU by slice (ms): draw 109.8
  FRAME cpu 105.6 ms (wall 105.6) at +2213 ms | Choreographer#doFrame
      cpu  104.7 / wall  104.7 ms  d1  traversal
        cpu  104.7 / wall  104.7 ms  d2  draw
      self CPU by slice (ms): draw 102.9, AndroidOwner:measureAndLayout 1.3
SP news-scroll-base: CPU samples by thread — main 16%, RenderThread 80%, other threads 5%
  main: csd_lock_wait 0.9%; exit_to_usermode_loop 0.9%; art::CodeInfoEncoding::CodeInfoEncoding(void const*) 0.6%; artInstanceOfFromCode 0.6%; preempt_schedule_irq 0.6%; @plt 0.3%; Sk3DView::Sk3DView() 0.3%; __bpf_prog_run 0.3%; __fget_light 0.3%; __vfprintf 0.3%
  RenderThread: transfer_max_buffers 56.2%; preempt_schedule_irq 6.6%; get_user_pages_fast 4.3%; _raw_spin_unlock_irqrestore 1.4%; __softirqentry_text_start 0.9%; _raw_spin_unlock_irq 0.9%; goldfish_pipe_read_write 0.9%; put_page 0.9%; exit_to_usermode_loop 0.6%; @plt 0.3%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
news-scroll | new | 3/3 | 45 (37–76) | 87 (84–93) | 77 (73–89) | 150 (150–200) | 200 (200–250) | 133 (131–147) | 71 (65–86) | 1.1 (0.5–1.3) | 4.2 (3.9–10) | 0.0 (0.0–0.1) | 104 (102–114)
news-scroll | base | 3/3 | 50 (31–137) | 88 (81–95) | 89 (48–105) | 200 (150–200) | 250 (200–300) | 149 (112–160) | 80 (58–90) | 0.7 (0.3–1.4) | 3.7 (3.3–7.0) | 0.1 (0.0–0.1) | 116 (113–118)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42w_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42w_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 1330 мс, последен 1554 мс | Пълно показване: медиана 1587 мс, последно 1926 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 1330 мс, последен 1554 мс" text="Пълно показване: медиана 1587 мс, последно 1926 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['5897', '7415', '7618', '7742', '9684', '10588', '10779', '10907']): 328 in 122 groups
      10  E/eglCodecCommon: glUtilsParamSize: unknow param #
       8  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
       8  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       4  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       4  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5897', '7415', '7618', '7742', '9684', '10588', '10779', '10907']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=54 total=280
== Davey: 8
   davey events=8 max=1249ms median=812ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42w_36x

```
part w42w_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
## w42w_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3425 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 news-scroll [new r1] valid: frames 58, janky 93.1% | total P50/P90/P95/P99 150/250/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 58) P50/P90/P99 149.2/211.0/231.3 ms, >16.7 90%, >32 88% | main-thread work P50/P90 0.4/5.6 (layout P90 0.0) | RenderThread P50/P90 118.5/153.2 ms | slow UI 22, slow draw 54
G42 news-scroll [new r2] valid: frames 42, janky 100.0% | total P50/P90/P95/P99 129/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 42) P50/P90/P99 63.0/172.4/218.0 ms, >16.7 69%, >32 64% | main-thread work P50/P90 1.5/5.9 (layout P90 0.0) | RenderThread P50/P90 109.8/149.8 ms | slow UI 13, slow draw 42
G42 news-scroll [new r3] valid: frames 41, janky 95.1% | total P50/P90/P95/P99 125/200/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 41) P50/P90/P99 68.7/163.3/217.2 ms, >16.7 68%, >32 59% | main-thread work P50/P90 1.2/5.9 (layout P90 0.0) | RenderThread P50/P90 113.8/140.1 ms | slow UI 8, slow draw 39
G42 news-scroll [new rp] valid: frames 41, janky 92.7% | total P50/P90/P95/P99 150/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 41) P50/P90/P99 57.7/162.9/195.9 ms, >16.7 68%, >32 61% | main-thread work P50/P90 1.5/10.0 (layout P90 0.0) | RenderThread P50/P90 112.8/149.9 ms | slow UI 19, slow draw 38
FS news-scroll-new: frames=41 | UI thread as JankStats (vsync→sync done): >32ms 25, >80ms 16, max 196 | total: >32ms 38, >80ms 32, max 325
  FRAME ui=196 total=325 ms at +100 ms flags=0 [delay 130.4 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 129.3]
  FRAME ui=188 total=294 ms at +300 ms flags=0 [delay 101.7 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 107.5]
  FRAME ui=178 total=289 ms at +4583 ms flags=0 [delay 94.6 input 0.0 anim 0.3 layout 0.0 draw 0.2 | rt 112.1]
  FRAME ui=172 total=279 ms at +1750 ms flags=0 [delay 49.7 input 112.6 anim 4.2 layout 0.0 draw 0.3 | rt 107.6]
  FRAME ui=163 total=277 ms at +233 ms flags=0 [delay 66.2 input 0.0 anim 0.4 layout 0.0 draw 0.4 | rt 114.3]
  FRAME ui=161 total=278 ms at +2650 ms flags=0 [delay 82.9 input 0.6 anim 0.8 layout 0.0 draw 0.1 | rt 117.3]
  FRAME ui=156 total=283 ms at +4500 ms flags=0 [delay 70.8 input 0.9 anim 8.7 layout 0.0 draw 0.4 | rt 127.1]
  FRAME ui=149 total=262 ms at +3633 ms flags=0 [delay 97.2 input 0.0 anim 0.3 layout 0.1 draw 0.1 | rt 112.8]
   (trace 14.3 s, pid 6734, 2084 main-thread slices / 674 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR news-scroll-new (perfetto): doFrame n=102; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 9.8 (wall max 134, mostly waiting for the RenderThread: DrawFrame max 149); outside frames: max 4.5 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 94/cpu 10, ui 156/cpu 8, ui 147/cpu 8, ui 172/cpu 6, ui 58/cpu 6, ui 10/cpu 6, ui 161/cpu 5, ui 54/cpu 5
SP news-scroll-new: CPU samples by thread — main 6%, RenderThread 93%, other threads 0%
  main: exit_to_user_mode_loop 0.8%; [DEDUPED] 0.2%; art_quick_alloc_object_initialized_tlab 0.2%; finish_task_switch 0.2%; km4.o1 0.2%; @plt 0.1%; QuickImtConflictTrampoline 0.1%; __alloc_pages 0.1%; _raw_spin_unlock_irqrestore 0.1%; aa3.a 0.1%
  RenderThread: goldfish_pipe_read_write 69.3%; preempt_schedule_irq 10.5%; internal_get_user_pages_fast 7.7%; unpin_user_pages 1.2%; finish_task_switch 0.7%; mod_node_page_state 0.5%; _raw_spin_unlock_irqrestore 0.3%; syscall_enter_from_user_mode 0.3%; exit_to_user_mode_loop 0.2%; handle_softirqs 0.2%
## w42w_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3333 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 news-scroll [base r1] valid: frames 80, janky 98.8% | total P50/P90/P95/P99 250/350/350/400 ms | GPU P50/P90 4950/4950 | UI thread (last 80) P50/P90/P99 189.0/281.8/326.9 ms, >16.7 91%, >32 90% | main-thread work P50/P90 0.5/6.0 (layout P90 0.0) | RenderThread P50/P90 144.0/242.9 ms | slow UI 38, slow draw 79
G42 news-scroll [base r2] valid: frames 74, janky 94.6% | total P50/P90/P95/P99 250/350/350/450 ms | GPU P50/P90 4950/4950 | UI thread (last 74) P50/P90/P99 199.2/297.9/322.0 ms, >16.7 92%, >32 91% | main-thread work P50/P90 0.3/5.5 (layout P90 0.0) | RenderThread P50/P90 180.7/245.8 ms | slow UI 38, slow draw 70
G42 news-scroll [base r3] valid: frames 45, janky 97.8% | total P50/P90/P95/P99 150/250/250/350 ms | GPU P50/P90 4950/4950 | UI thread (last 45) P50/P90/P99 141.1/206.8/252.7 ms, >16.7 82%, >32 82% | main-thread work P50/P90 1.0/6.3 (layout P90 0.0) | RenderThread P50/P90 135.8/170.1 ms | slow UI 18, slow draw 44
G42 news-scroll [base rp] valid: frames 34, janky 94.1% | total P50/P90/P95/P99 150/200/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 34) P50/P90/P99 55.1/176.7/184.9 ms, >16.7 65%, >32 65% | main-thread work P50/P90 1.5/5.9 (layout P90 0.1) | RenderThread P50/P90 128.6/146.7 ms | slow UI 7, slow draw 32
FS news-scroll-base: frames=34 | UI thread as JankStats (vsync→sync done): >32ms 22, >80ms 14, max 185 | total: >32ms 34, >80ms 25, max 319
  FRAME ui=185 total=314 ms at +2700 ms flags=0 [delay 91.0 input 0.0 anim 0.4 layout 0.0 draw 0.1 | rt 131.2]
  FRAME ui=182 total=313 ms at +1850 ms flags=0 [delay 93.1 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 131.3]
  FRAME ui=178 total=319 ms at +4300 ms flags=0 [delay 81.2 input 0.6 anim 7.2 layout 0.0 draw 10.5 | rt 140.9]
  FRAME ui=177 total=308 ms at +1767 ms flags=0 [delay 67.6 input 4.5 anim 0.8 layout 0.0 draw 0.3 | rt 132.5]
  FRAME ui=175 total=305 ms at +2617 ms flags=0 [delay 73.6 input 4.6 anim 16.6 layout 0.0 draw 0.5 | rt 131.0]
  FRAME ui=143 total=290 ms at +50 ms flags=0 [delay 51.1 input 0.7 anim 2.1 layout 0.0 draw 0.3 | rt 146.7]
  FRAME ui=139 total=275 ms at +4250 ms flags=0 [delay 39.7 input 4.0 anim 0.4 layout 0.0 draw 0.3 | rt 145.0]
  FRAME ui=138 total=268 ms at +3417 ms flags=0 [delay 129.7 input 0.5 anim 2.5 layout 0.0 draw 0.6 | rt 130.2]
   (trace 14.2 s, pid 9777, 1854 main-thread slices / 628 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR news-scroll-base (perfetto): doFrame n=87; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 9.9 (wall max 108, mostly waiting for the RenderThread: DrawFrame max 109); outside frames: max 1.9 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 175/cpu 10, ui 178/cpu 8, ui 185/cpu 6, ui 8/cpu 6, ui 135/cpu 6, ui 8/cpu 6, ui 138/cpu 4, ui 143/cpu 3
SP news-scroll-base: CPU samples by thread — main 5%, RenderThread 93%, other threads 2%
  main: [DEDUPED] 0.4%; exit_to_user_mode_loop 0.4%; __seccomp_filter 0.1%; __strlen_chk 0.1%; _raw_spin_unlock_irqrestore 0.1%; _raw_write_unlock_irq 0.1%; android.os.PerfettoTrackEventExtra$Builder.init 0.1%; android.view.ThreadedRenderer.draw 0.1%; android.view.View.onFilterTouchEventForSecurity 0.1%; android.view.ViewGroup.dispatchGetDisplayList 0.1%
  RenderThread: goldfish_pipe_read_write 69.9%; internal_get_user_pages_fast 7.8%; preempt_schedule_irq 7.7%; unpin_user_pages 1.3%; mod_node_page_state 0.9%; finish_task_switch 0.6%; exit_to_user_mode_loop 0.5%; QemuPipeStream::commitBufferAndReadFully(unsigned long, void*, unsigned long) 0.4%; __seccomp_filter 0.2%; read 0.2%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
news-scroll | new | 3/3 | 42 (41–58) | 95 (93–100) | 129 (125–150) | 200 (200–250) | 250 (250–250) | 172 (163–211) | 69 (68–90) | 1.2 (0.4–1.5) | 5.9 (5.6–5.9) | 0.0 (0.0–0.0) | 150 (140–153)
news-scroll | base | 3/3 | 74 (45–80) | 98 (95–99) | 250 (150–250) | 350 (250–350) | 400 (350–450) | 282 (207–298) | 91 (82–92) | 0.5 (0.3–1.0) | 6.0 (5.5–6.3) | 0.0 (0.0–0.0) | 243 (170–246)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42w_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42w_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 2175 мс, последен 3245 мс | Пълно показване: медиана 2468 мс, последно 3833 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 2175 мс, последен 3245 мс" text="Пълно показване: медиана 2468 мс, последно 3833 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4499', '6295', '6548', '6734', '8526', '9408', '9622', '9777']): 1263 in 160 groups
     320  W/Codec2Client: query -- param skipped: index = #.
     221  W/ColorUtils: expected specified color aspects (#:#:#:#)
      90  W/HWUI: Image decoding logging dropped!
      80  E/MediaCodec: Media Quality Service not found.
      80  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      80  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Unknown dataspace #
       8  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at hk#.d(r#-map-id-#e#eaf#ce#ccf#b#efcbf#ac#bf#d#cc#cbbeb#e#d:#)
       3  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4499', '6295', '6548', '6734', '8526', '9408', '9622', '9777']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 25
   skipped-frames events=25 max=117 total=1076
== Davey: 69
   davey events=69 max=2513ms median=940ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42x_26

```
part w42x_26; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-25 17:20:13  4964  4964 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1962 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「налична  ·  2011 · книга · за възрастни」)
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## X1. „Удължи всички“ (DemoInvLibServices — the demo reader inside the app; nothing real) with confirm and summary
LOANS: the quick action „Книги“ at [797 1944] (ScrollView[s] > View[] > View[c] > TextView[]「Книги」 > Button[])
CHECK title „Моите книги“: PASS
RENEW-ALL dialog: text="Удължаване на 2 книги" text="За всяка книга изпращаме отделна заявка до библиотеката. Новият срок ще видиш тук, когато тя го потвърди." text="Останалите ти книги не могат да се удължат сега." text="Удължи" text="Отказ" 
RENEW-ALL summary: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Всички заявки са приети" text="Заявено е удължаване на 2 книги. Библиотеката ще удължи сроковете при следващото обновяване на програмата си." text="Добре" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 15.11.2026" text="Срокът изтече на 22.12.2026" text="У
CHECK „Удължи всички“: confirm dialog shown, „Удължи“ tapped → summary [text="Всички заявки са приети"] → PASS
## X2. „В календара“ (the image has no calendar app: the helper's catcher takes the ACTION_INSERT and logs its fields)
LOANS: the quick action „Книги“ at [797 1944] (ScrollView[s] > View[] > View[c] > TextView[]「Книги」 > Button[])
CALENDAR: a chooser of the system: text="Изпълняване на действието чрез" text="Календар" text="PC catcher" text="САМО ВЕДНЪЖ" text="ВИНАГИ" 
CALENDAR: after the choice: org.pc.helper/org.pc.helper.Catch
CALENDAR: in front org.pc.helper/org.pc.helper.Catch; fields: action=android.intent.action.INSERT data=content://com.android.calendar/events | description=Краен срок за връщане в: Библиотека при НЧ „Васил Левски – 1922“, с. Яворец
CHECK „В календара“: FAIL (fields missing — see CALENDAR)
## X3. The cover carousel of „Четене“ by screenshots (no uiautomator in the measured part), idle frames
IDLE5 dnes-top: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Днес“ top: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 dnes-scrolled-to-Сега-чета: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator there: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 chetene: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Четене“: UI hierchary dumped to: /sdcard/x42.xml
CAROUSEL: header [], scrolling row [] → swipe y 1320 (start on: View[] > Button[] > View[c] > View[] > Button[])
CHECK carousel swipe (300 ms): the cover row changed by 22.6 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
CHECK carousel swipe (700 ms): the cover row changed by 13.7 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
IDLE5 chetene-after-swipes: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42x_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42x_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 1017 мс, последен 1006 мс | Пълно показване: медиана 1170 мс, последно 1129 мс | Топъл старт · 1 | Първи кадър: медиана 85 мс, последен 85 мс | Насечени кадри по екрани | my: 74
DIAG SCREEN (scrolled): text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 1017 мс, последен 1006 мс" text="Пълно показване: медиана 1170 мс, последно 1129 мс" text="Топъл старт · 1" text="Първи кадър: медиана 85 мс, последен 85 мс" text="Насечени кадри по екрани" text="my: 74,4 % от 234 кадъра · най-бавен 336 мс" text="CPU време на кадъра (без видеокартата): средно 282 мс, най-бавен 603 мс" text="loans: 62,9 % от 70 кадъра · най-бавен 249 мс" text="CPU време на кадъра (без видеокартата
APP W/E lines (pids ['5623', '6782', '7911', '8021']): 164 in 76 groups
       5  E/eglCodecCommon: glUtilsParamSize: unknow param #
       4  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       4  E/ResourceType: Style contains key with bad entry: #
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       3  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at d#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at po#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at r#.invoke(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at d#.invoke(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at if#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at t#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at av#.f(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at d#.e(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at d#.f(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at wa.invoke(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at a#.C(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at cl#.n(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at k#.j(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at lm#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at al#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at k#.B(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at qh#.m(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at lh#.V(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5623', '6782', '7911', '8021']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=38 total=166
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42x_36x

```
part w42x_36x; APK: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 7a82445 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532296 kB; emulation EGL
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3098 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Аз обичам Париж」)
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Бал на чувствата Най-доброто парти праве」)
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## X1. „Удължи всички“ (DemoInvLibServices — the demo reader inside the app; nothing real) with confirm and summary
LOANS: the quick action „Книги“ at [797 2009] (ScrollView[s] > View[] > View[c] > TextView[]「Книги」 > Button[])
CHECK title „Моите книги“: PASS
RENEW-ALL dialog: text="Удължаване на 2 книги" text="За всяка книга изпращаме отделна заявка до библиотеката. Новият срок ще видиш тук, когато тя го потвърди." text="Останалите ти книги не могат да се удължат сега." text="Удължи" text="Отказ" 
RENEW-ALL summary: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Всички заявки са приети" text="Заявено е удължаване на 2 книги. Библиотеката ще удължи сроковете при следващото обновяване на програмата си." text="Добре" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 15.11.2026" text="Срокът изтече на 22.12.2026" text="У
CHECK „Удължи всички“: confirm dialog shown, „Удължи“ tapped → summary [text="Всички заявки са приети"] → PASS
## X2. „В календара“ (the image has no calendar app: the helper's catcher takes the ACTION_INSERT and logs its fields)
LOANS: the quick action „Книги“ at [797 2009] (ScrollView[s] > View[] > View[c] > TextView[]「Книги」 > Button[])
CALENDAR: a chooser of the system: text="Complete action using" text="Calendar" text="PC helper" text="PC catcher" text="Just once" text="Always" 
CALENDAR: after the choice: org.pc.helper/org.pc.helper.Catch
CALENDAR: in front org.pc.helper/org.pc.helper.Catch; fields: action=android.intent.action.INSERT data=content://com.android.calendar/events | description=Краен срок за връщане в: Библиотека при НЧ „Васил Левски – 1922“, с. Яворец
CHECK „В календара“: FAIL (fields missing — see CALENDAR)
## X3. The cover carousel of „Четене“ by screenshots (no uiautomator in the measured part), idle frames
IDLE5 dnes-top: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Днес“ top: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 dnes-scrolled-to-Сега-чета: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator there: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 chetene: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Четене“: UI hierchary dumped to: /sdcard/x42.xml
CAROUSEL: header [], scrolling row [] → swipe y 1320 (start on: View[] > Button[] > View[c] > View[] > Button[])
CHECK carousel swipe (300 ms): the cover row changed by 15.2 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
CHECK carousel swipe (700 ms): the cover row changed by 20.8 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
IDLE5 chetene-after-swipes: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42x_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w42x_36x app FATAL blocks: 0; ANR of the app: 0
12-25 17:19:10.991   644  2800 E ActivityManager: ANR in com.google.android.gms.persistent
12-25 17:19:10.991   644  2800 E ActivityManager: PID: 1353
12-25 17:19:10.991   644  2800 E ActivityManager: Reason: Broadcast of Intent { act=android.safetycenter.action.REFRESH_SAFETY_SOURCES flg=0x10000010 xflg=0x4 pkg=com.google.android.gms cmp=com.google.android.gms/.chimera.GmsIntentOperation
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 1694 мс, последен 1103 мс | Пълно показване: медиана 1913 мс, последно 1215 мс | Топъл старт · 1 | Първи кадър: медиана 107 мс, последен 107 мс | Насечени кадри по екрани 
DIAG SCREEN (scrolled): text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 1694 мс, последен 1103 мс" text="Пълно показване: медиана 1913 мс, последно 1215 мс" text="Топъл старт · 1" text="Първи кадър: медиана 107 мс, последен 107 мс" text="Насечени кадри по екрани" text="loans: 6,2 % от 65 кадъра · най-бавен 923 мс" text="CPU време на кадъра (без видеокартата): средно 338 мс, най-бавен 1167 мс" text="my: 2,6 % от 189 кадъра · най-бавен 443 мс" text="CPU време на кадъра (без видео
APP W/E lines (pids ['4493', '6166', '7538', '7701']): 463 in 104 groups
      92  W/Codec2Client: query -- param skipped: index = #.
      62  W/ColorUtils: expected specified color aspects (#:#:#:#)
      28  W/HWUI: Image decoding logging dropped!
      23  E/MediaCodec: Media Quality Service not found.
      23  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      23  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       5  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@e#df#
       4  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       4  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/HWUI: Unknown dataspace #
       4  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       3  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at t#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at mw#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at hh#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at nw#.O#(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at nw#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at q#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at wg#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@#a#
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4493', '6166', '7538', '7701']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=71 total=223
== Davey: 20
   davey events=20 max=1171ms median=822ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

