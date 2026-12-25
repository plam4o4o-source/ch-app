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

debug/w30-check (runs in runs.txt, latest 51816789745 @ 4fd299e). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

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
part w42a_28; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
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
## w42a_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1891 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [new r1] valid: frames 32, janky 96.9% | total P50/P90/P95/P99 113/250/250/300 ms | GPU P50/P90 -/- | UI thread (last 32) P50/P90/P99 140.8/154.4/228.2 ms, >16.7 81%, >32 81% | main-thread work P50/P90 0.5/4.1 (layout P90 0.0) | RenderThread P50/P90 68.2/133.6 ms | slow UI 11, slow draw 26
G42 my-scroll [new r1] valid: frames 140, janky 96.4% | total P50/P90/P95/P99 125/300/350/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 156.1/196.9/275.0 ms, >16.7 96%, >32 96% | main-thread work P50/P90 0.3/1.1 (layout P90 0.0) | RenderThread P50/P90 95.1/173.1 ms | slow UI 37, slow draw 109
G42 my-refresh [new r1] valid: frames 23, janky 95.7% | total P50/P90/P95/P99 61/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 142.1/170.7/174.0 ms, >16.7 91%, >32 91% | main-thread work P50/P90 0.6/1.0 (layout P90 0.0) | RenderThread P50/P90 40.7/143.2 ms | slow UI 6, slow draw 20
G42 my-open [new r2] valid: frames 32, janky 100.0% | total P50/P90/P95/P99 105/250/250/300 ms | GPU P50/P90 -/- | UI thread (last 32) P50/P90/P99 141.4/157.2/162.5 ms, >16.7 81%, >32 78% | main-thread work P50/P90 0.6/8.3 (layout P90 0.0) | RenderThread P50/P90 101.4/141.9 ms | slow UI 11, slow draw 25
G42 my-scroll [new r2] valid: frames 124, janky 96.0% | total P50/P90/P95/P99 121/350/350/400 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 157.4/213.6/254.4 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.4/3.4 (layout P90 0.0) | RenderThread P50/P90 89.9/183.4 ms | slow UI 48, slow draw 94
G42 my-refresh [new r2] valid: frames 26, janky 96.2% | total P50/P90/P95/P99 150/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 142.3/158.0/223.1 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.6/1.0 (layout P90 0.0) | RenderThread P50/P90 82.3/136.1 ms | slow UI 6, slow draw 17
G42 my-open [new r3] valid: frames 32, janky 93.8% | total P50/P90/P95/P99 89/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 137.7/186.9/206.4 ms, >16.7 90%, >32 90% | main-thread work P50/P90 0.5/2.7 (layout P90 0.0) | RenderThread P50/P90 76.2/135.5 ms | slow UI 10, slow draw 25
G42 my-scroll [new r3] valid: frames 130, janky 95.4% | total P50/P90/P95/P99 109/300/350/400 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 159.9/210.1/240.7 ms, >16.7 94%, >32 94% | main-thread work P50/P90 0.4/1.1 (layout P90 0.0) | RenderThread P50/P90 80.3/178.7 ms | slow UI 39, slow draw 100
G42 my-refresh [new r3] valid: frames 25, janky 96.0% | total P50/P90/P95/P99 113/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 133.6/164.4/198.5 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.6/1.6 (layout P90 0.0) | RenderThread P50/P90 82.1/138.7 ms | slow UI 10, slow draw 21
G42 my-open [new rp] valid: frames 31, janky 96.8% | total P50/P90/P95/P99 117/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 139.8/185.1/204.3 ms, >16.7 84%, >32 84% | main-thread work P50/P90 0.6/6.7 (layout P90 0.0) | RenderThread P50/P90 103.1/137.2 ms | slow UI 11, slow draw 24
FS my-open-new: frames=26 | UI thread as JankStats (vsync→sync done): >32ms 23, >80ms 23, max 204 | total: >32ms 26, >80ms 26, max 372
  FRAME ui=204 total=232 ms at +655 ms flags=0 [delay 19.9 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 27.9]
  FRAME ui=203 total=228 ms at +1881 ms flags=0 [delay 101.0 input 0.0 anim 0.1 layout 0.0 draw 0.3 | rt 25.6]
  FRAME ui=199 total=342 ms at +689 ms flags=0 [delay 185.4 input 0.0 anim 3.0 layout 0.0 draw 0.8 | rt 143.6]
  FRAME ui=185 total=372 ms at +487 ms flags=0 [delay 160.0 input 0.0 anim 0.4 layout 0.0 draw 0.9 | rt 186.9]
  FRAME ui=168 total=202 ms at +471 ms flags=0 [delay 10.6 input 0.0 anim 0.4 layout 0.0 draw 0.8 | rt 34.0]
  FRAME ui=163 total=189 ms at +1192 ms flags=0 [delay 26.0 input 0.0 anim 0.1 layout 0.0 draw 0.4 | rt 25.9]
  FRAME ui=158 total=187 ms at +1680 ms flags=0 [delay 22.4 input 0.0 anim 0.1 layout 0.0 draw 0.4 | rt 29.7]
  FRAME ui=156 total=184 ms at +1360 ms flags=0 [delay 21.4 input 0.0 anim 0.2 layout 0.0 draw 0.4 | rt 28.9]
   (atrace 6.9 s, pid 8482, 1138 main-thread slices, no thread states; offset assumed 0)
TR my-open-new (atrace): doFrame n=94; main-thread CPU per frame: >16ms 49, >32ms 34, >80ms 26, max 198.3 (wall max 198, mostly waiting for the RenderThread: DrawFrame max 187); outside frames: max 1.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 198.3 ms (wall 198.3) at +3621 ms | Choreographer#doFrame
      cpu  198.1 / wall  198.1 ms  d1  traversal
        cpu  198.0 / wall  198.0 ms  d2  draw
      self CPU by slice (ms): draw 197.6
  FRAME cpu 165.9 ms (wall 165.9) at +3427 ms | Choreographer#doFrame
      cpu  165.5 / wall  165.5 ms  d1  traversal
        cpu  165.3 / wall  165.3 ms  d2  draw
      self CPU by slice (ms): draw 164.5
  FRAME cpu 156.8 ms (wall 156.8) at +908 ms | Choreographer#doFrame
      cpu  156.7 / wall  156.7 ms  d1  traversal
        cpu  156.7 / wall  156.7 ms  d2  draw
      self CPU by slice (ms): draw 156.6
  FRAME cpu 138.9 ms (wall 138.9) at +2 ms | Choreographer#doFrame
      cpu  138.7 / wall  138.7 ms  d1  traversal
        cpu  138.6 / wall  138.6 ms  d2  draw
      self CPU by slice (ms): draw 137.9
  FRAME cpu 138.7 ms (wall 138.7) at +4164 ms | Choreographer#doFrame
      cpu  138.6 / wall  138.6 ms  d1  traversal
        cpu  138.6 / wall  138.6 ms  d2  draw
      self CPU by slice (ms): draw 138.2
SP my-open-new: CPU samples by thread — main 6%, RenderThread 90%, other threads 3%
  main: csd_lock_wait 0.7%; exit_to_usermode_loop 0.3%; preempt_schedule_irq 0.3%; QuickImtConflictTrampoline 0.2%; SkDashImpl::SkDashImpl(float const*, int, float) 0.2%; SkPath::addRect(SkRect const&, SkPath::Direction, unsigned int) 0.2%; SkTextBlobBuilder::SkTextBlobBuilder() 0.2%; __softirqentry_text_start 0.2%; _raw_spin_unlock_irq 0.2%; _raw_spin_unlock_irqrestore 0.2%
  RenderThread: transfer_max_buffers 65.0%; preempt_schedule_irq 5.4%; get_user_pages_fast 3.6%; _raw_spin_unlock_irqrestore 3.1%; put_page 3.1%; _raw_spin_unlock_irq 1.6%; __softirqentry_text_start 1.5%; __bpf_prog_run 0.7%; mutex_unlock 0.5%; SkLiteDL::draw(SkCanvas*) const 0.3%
G42 my-scroll [new rp] valid: frames 125, janky 95.2% | total P50/P90/P95/P99 117/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 154.2/209.2/238.6 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.5/1.7 (layout P90 0.0) | RenderThread P50/P90 92.0/184.7 ms | slow UI 39, slow draw 88
FS my-scroll-new: frames=120 BUFFER-FULL(120) | UI thread as JankStats (vsync→sync done): >32ms 111, >80ms 110, max 287 | total: >32ms 116, >80ms 116, max 415
  FRAME ui=287 total=309 ms at +2144 ms flags=0 [delay 173.6 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 22.1]
  FRAME ui=239 total=266 ms at +9291 ms flags=0 [delay 124.1 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 27.7]
  FRAME ui=228 total=256 ms at +3913 ms flags=0 [delay 25.0 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 27.7]
  FRAME ui=225 total=233 ms at +3284 ms flags=0 [delay 22.4 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 27.8]
  FRAME ui=224 total=253 ms at +8848 ms flags=0 [delay 134.2 input 0.0 anim 0.5 layout 0.0 draw 0.2 | rt 29.0]
  FRAME ui=222 total=409 ms at +3948 ms flags=0 [delay 205.8 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 186.5]
  FRAME ui=219 total=232 ms at +10584 ms flags=0 [delay 139.5 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 27.0]
  FRAME ui=218 total=242 ms at +6262 ms flags=0 [delay 27.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 24.3]
   (atrace 16.4 s, pid 8482, 1257 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-new (atrace): doFrame n=139; main-thread CPU per frame: >16ms 102, >32ms 64, >80ms 60, max 224.1 (wall max 224, mostly waiting for the RenderThread: DrawFrame max 204); outside frames: max 16.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 224.1 ms (wall 224.1) at +4861 ms | Choreographer#doFrame
      cpu  224.0 / wall  224.0 ms  d1  traversal
        cpu  215.9 / wall  215.9 ms  d2  draw
      self CPU by slice (ms): draw 212.8, traversal 8.1, AndroidOwner:draw 3.1
  FRAME cpu 214.4 ms (wall 214.4) at +6137 ms | Choreographer#doFrame
      cpu  214.4 / wall  214.4 ms  d1  traversal
        cpu  214.3 / wall  214.3 ms  d2  draw
      self CPU by slice (ms): draw 214.2
  FRAME cpu 209.5 ms (wall 209.5) at +6784 ms | Choreographer#doFrame
      cpu  209.5 / wall  209.5 ms  d1  traversal
        cpu  209.5 / wall  209.5 ms  d2  draw
      self CPU by slice (ms): draw 209.4
  FRAME cpu 204.9 ms (wall 204.9) at +5505 ms | Choreographer#doFrame
      cpu  199.3 / wall  199.3 ms  d1  traversal
        cpu  199.2 / wall  199.2 ms  d2  draw
      self CPU by slice (ms): draw 199.2, Choreographer#doFrame 5.5
  FRAME cpu 191.7 ms (wall 191.7) at +8488 ms | Choreographer#doFrame
      cpu  191.7 / wall  191.7 ms  d1  traversal
        cpu  191.6 / wall  191.6 ms  d2  draw
      self CPU by slice (ms): draw 191.5
SP my-scroll-new: CPU samples by thread — main 3%, RenderThread 92%, other threads 5%
  main: _raw_spin_unlock_irq 0.2%; exit_to_usermode_loop 0.1%; bz3.a 0.1%; fo1.b 0.1%; k21.o 0.1%; __vfprintf 0.1%; android.os.Looper.loop 0.1%; android.util.MemoryIntArray.enforceValidIndex 0.1%; android.view.Choreographer$FrameDisplayEventReceiver.run 0.1%; android.view.Choreographer.scheduleFrameLocked 0.1%
  RenderThread: transfer_max_buffers 69.4%; preempt_schedule_irq 4.7%; get_user_pages_fast 4.4%; put_page 2.8%; _raw_spin_unlock_irqrestore 2.7%; __bpf_prog_run 0.7%; __softirqentry_text_start 0.7%; _raw_spin_unlock_irq 0.5%; mutex_unlock 0.2%; __vfs_read 0.1%
G42 my-refresh [new rp] valid: frames 26, janky 96.2% | total P50/P90/P95/P99 113/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 140.7/155.2/178.3 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.7/1.6 (layout P90 0.0) | RenderThread P50/P90 33.2/136.8 ms | slow UI 2, slow draw 18
FS my-refresh-new: frames=26 | UI thread as JankStats (vsync→sync done): >32ms 24, >80ms 24, max 178 | total: >32ms 25, >80ms 25, max 309
  FRAME ui=178 total=187 ms at +1095 ms flags=0 [delay 20.5 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 13.9]
  FRAME ui=159 total=293 ms at +326 ms flags=0 [delay 135.5 input 0.3 anim 0.2 layout 0.0 draw 0.2 | rt 133.9]
  FRAME ui=157 total=294 ms at +1300 ms flags=0 [delay 155.9 input 0.0 anim 0.2 layout 0.0 draw 0.4 | rt 136.8]
  FRAME ui=155 total=174 ms at +1283 ms flags=0 [delay 0.4 input 0.0 anim 0.3 layout 0.0 draw 0.3 | rt 18.7]
  FRAME ui=154 total=288 ms at +804 ms flags=0 [delay 121.0 input 0.0 anim 0.4 layout 0.0 draw 0.2 | rt 134.0]
  FRAME ui=154 total=309 ms at +1129 ms flags=0 [delay 139.6 input 0.0 anim 0.1 layout 0.1 draw 0.3 | rt 156.0]
  FRAME ui=153 total=176 ms at +309 ms flags=0 [delay 11.4 input 0.3 anim 3.6 layout 0.0 draw 0.2 | rt 24.0]
  FRAME ui=152 total=174 ms at +941 ms flags=0 [delay 19.3 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 22.9]
   (atrace 6.1 s, pid 8482, 261 main-thread slices, no thread states; offset assumed 0)
TR my-refresh-new (atrace): doFrame n=28; main-thread CPU per frame: >16ms 22, >32ms 13, >80ms 12, max 170.9 (wall max 171, mostly waiting for the RenderThread: DrawFrame max 156); outside frames: max 0.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 170.9 ms (wall 170.9) at +3523 ms | Choreographer#doFrame
      cpu  170.5 / wall  170.5 ms  d1  traversal
        cpu  170.5 / wall  170.5 ms  d2  draw
      self CPU by slice (ms): draw 170.2
      other app threads meanwhile: HeapTaskDaemon: Background concurrent copying GC 113.9; DefaultDispatch: Lock contention on a monitor lock (owner tid: 8533) 5.7; DefaultDispatch: monitor contention with owner arch_disk_io_0 (8533) at void  5.8
  FRAME cpu 153.0 ms (wall 153.0) at +3355 ms | Choreographer#doFrame
      cpu  152.9 / wall  152.9 ms  d1  traversal
        cpu  152.8 / wall  152.8 ms  d2  draw
      self CPU by slice (ms): draw 152.7
  FRAME cpu 141.1 ms (wall 141.1) at +2560 ms | Choreographer#doFrame
      cpu  137.2 / wall  137.2 ms  d1  traversal
        cpu  137.2 / wall  137.2 ms  d2  draw
      self CPU by slice (ms): draw 136.9, animation 3.6
  FRAME cpu 136.5 ms (wall 136.5) at +2398 ms | Choreographer#doFrame
      cpu  135.9 / wall  135.9 ms  d1  traversal
        cpu  135.9 / wall  135.9 ms  d2  draw
      self CPU by slice (ms): draw 135.7
  FRAME cpu 133.9 ms (wall 133.9) at +2725 ms | Choreographer#doFrame
      cpu  133.3 / wall  133.3 ms  d1  traversal
        cpu  133.3 / wall  133.3 ms  d2  draw
      self CPU by slice (ms): draw 133.1
SP my-refresh-new: CPU samples by thread — main 3%, RenderThread 87%, other threads 10%
  main: _raw_spin_unlock_irqrestore 0.5%; SkMatrix::preScale(float, float) 0.3%; __do_page_fault 0.3%; __softirqentry_text_start 0.3%; android.graphics.Canvas.restore 0.3%; art_quick_alloc_object_initialized_tlab 0.3%; art_quick_imt_conflict_trampoline 0.3%; art_quick_unlock_object 0.3%; java.util.concurrent.atomic.AtomicInteger.addAndGet 0.3%; mm6.g 0.3%
  RenderThread: transfer_max_buffers 61.0%; preempt_schedule_irq 6.1%; get_user_pages_fast 4.8%; _raw_spin_unlock_irqrestore 4.2%; put_page 3.2%; __softirqentry_text_start 0.8%; _raw_spin_unlock_irq 0.8%; fput 0.5%; skpaint_to_grpaint_impl(GrContext*, GrColorSpaceInfo const&, SkPaint const&, SkMatrix const&, std::__1::unique 0.5%; Convexicator::addVec(SkPoint const&) 0.3%
## w42a_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1777 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42a_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42a_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42a_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [base r1] valid: frames 32, janky 100.0% | total P50/P90/P95/P99 113/250/300/350 ms | GPU P50/P90 -/- | UI thread (last 32) P50/P90/P99 154.2/195.1/218.4 ms, >16.7 81%, >32 78% | main-thread work P50/P90 0.7/5.5 (layout P90 0.0) | RenderThread P50/P90 82.6/151.1 ms | slow UI 11, slow draw 23
G42 my-scroll [base r1] valid: frames 104, janky 90.4% | total P50/P90/P95/P99 89/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 104) P50/P90/P99 118.6/155.0/173.5 ms, >16.7 81%, >32 81% | main-thread work P50/P90 0.9/4.0 (layout P90 0.0) | RenderThread P50/P90 38.6/124.9 ms | slow UI 31, slow draw 79
G42 my-refresh [base r1] valid: frames 25, janky 96.0% | total P50/P90/P95/P99 133/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 149.4/189.5/211.6 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.6/1.4 (layout P90 0.0) | RenderThread P50/P90 88.5/154.0 ms | slow UI 9, slow draw 20
G42 my-open [base r2] valid: frames 27, janky 96.3% | total P50/P90/P95/P99 113/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 27) P50/P90/P99 162.7/196.6/227.0 ms, >16.7 89%, >32 85% | main-thread work P50/P90 0.7/7.5 (layout P90 0.1) | RenderThread P50/P90 84.9/150.8 ms | slow UI 14, slow draw 21
G42 my-scroll [base r2] valid: frames 87, janky 86.2% | total P50/P90/P95/P99 57/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 87) P50/P90/P99 108.4/141.4/155.5 ms, >16.7 72%, >32 72% | main-thread work P50/P90 0.8/1.4 (layout P90 0.0) | RenderThread P50/P90 34.9/124.0 ms | slow UI 22, slow draw 64
G42 my-refresh [base r2] valid: frames 25, janky 96.0% | total P50/P90/P95/P99 65/250/250/300 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 155.4/172.3/180.5 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.6/1.6 (layout P90 0.0) | RenderThread P50/P90 42.6/146.1 ms | slow UI 10, slow draw 21
G42 my-open [base r3] valid: frames 31, janky 100.0% | total P50/P90/P95/P99 105/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 145.1/168.1/276.5 ms, >16.7 84%, >32 84% | main-thread work P50/P90 0.6/3.5 (layout P90 0.0) | RenderThread P50/P90 92.9/147.9 ms | slow UI 11, slow draw 23
G42 my-scroll [base r3] valid: frames 94, janky 86.2% | total P50/P90/P95/P99 48/200/250/300 ms | GPU P50/P90 -/- | UI thread (last 94) P50/P90/P99 109.4/149.0/169.7 ms, >16.7 74%, >32 73% | main-thread work P50/P90 0.6/1.1 (layout P90 0.0) | RenderThread P50/P90 35.4/129.3 ms | slow UI 21, slow draw 62
G42 my-refresh [base r3] valid: frames 24, janky 95.8% | total P50/P90/P95/P99 129/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 24) P50/P90/P99 154.3/174.2/205.4 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.6/0.9 (layout P90 0.0) | RenderThread P50/P90 85.4/149.0 ms | slow UI 11, slow draw 20
G42 my-open [base rp] valid: frames 36, janky 97.2% | total P50/P90/P95/P99 109/250/250/300 ms | GPU P50/P90 -/- | UI thread (last 36) P50/P90/P99 120.3/185.0/245.5 ms, >16.7 75%, >32 75% | main-thread work P50/P90 0.6/7.2 (layout P90 0.0) | RenderThread P50/P90 100.1/146.5 ms | slow UI 12, slow draw 30
FS my-open-base: frames=30 | UI thread as JankStats (vsync→sync done): >32ms 24, >80ms 21, max 245 | total: >32ms 30, >80ms 30, max 330
  FRAME ui=246 total=267 ms at +655 ms flags=0 [delay 102.7 input 0.0 anim 15.9 layout 0.0 draw 1.8 | rt 24.8]
  FRAME ui=219 total=250 ms at +1259 ms flags=0 [delay 82.3 input 0.0 anim 0.1 layout 0.0 draw 0.6 | rt 31.6]
  FRAME ui=204 total=295 ms at +940 ms flags=0 [delay 174.1 input 0.0 anim 0.3 layout 0.1 draw 0.9 | rt 90.9]
  FRAME ui=185 total=221 ms at +924 ms flags=0 [delay 1.8 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 35.7]
  FRAME ui=184 total=319 ms at +1159 ms flags=0 [delay 78.1 input 0.0 anim 0.6 layout 0.0 draw 0.5 | rt 136.4]
  FRAME ui=175 total=305 ms at +2031 ms flags=0 [delay 158.1 input 0.0 anim 0.2 layout 0.0 draw 0.4 | rt 129.7]
  FRAME ui=174 total=302 ms at +1863 ms flags=0 [delay 139.0 input 0.0 anim 0.1 layout 0.0 draw 0.4 | rt 129.3]
  FRAME ui=173 total=321 ms at +1511 ms flags=0 [delay 147.0 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 148.6]
   (atrace 7.2 s, pid 13504, 1320 main-thread slices, no thread states; offset assumed 0)
TR my-open-base (atrace): doFrame n=104; main-thread CPU per frame: >16ms 51, >32ms 41, >80ms 27, max 188.9 (wall max 189, mostly waiting for the RenderThread: DrawFrame max 180); outside frames: max 0.9 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 188.9 ms (wall 188.9) at +3912 ms | Choreographer#doFrame
      cpu  188.6 / wall  188.6 ms  d1  traversal
        cpu  188.6 / wall  188.6 ms  d2  draw
      self CPU by slice (ms): draw 188.1
  FRAME cpu 152.8 ms (wall 152.8) at +4671 ms | Choreographer#doFrame
      cpu  152.6 / wall  152.6 ms  d1  traversal
        cpu  152.6 / wall  152.6 ms  d2  draw
      self CPU by slice (ms): draw 152.1
  FRAME cpu 152.5 ms (wall 152.5) at +5024 ms | Choreographer#doFrame
      cpu  132.3 / wall  132.3 ms  d1  traversal
        cpu  132.2 / wall  132.2 ms  d2  draw
      self CPU by slice (ms): draw 131.9, Choreographer#doFrame 20.1
  FRAME cpu 146.8 ms (wall 146.8) at +5342 ms | Choreographer#doFrame
      cpu  146.5 / wall  146.5 ms  d1  traversal
        cpu  146.5 / wall  146.5 ms  d2  draw
      self CPU by slice (ms): draw 145.7, AndroidOwner:draw 0.7
  FRAME cpu 145.9 ms (wall 145.9) at +4499 ms | Choreographer#doFrame
      cpu  145.7 / wall  145.7 ms  d1  traversal
        cpu  145.7 / wall  145.7 ms  d2  draw
      self CPU by slice (ms): draw 145.3
SP my-open-base: CPU samples by thread — main 6%, RenderThread 92%, other threads 1%
  main: artInstanceOfFromCode 0.3%; preempt_schedule_irq 0.3%; (anonymous namespace)::RunFont::RunFont(SkPaint const&) 0.1%; @plt 0.1%; SkPathRef::CreateTransformedCopy(sk_sp<SkPathRef>*, SkPathRef const&, SkMatrix const&) 0.1%; _raw_spin_unlock_irq 0.1%; _raw_spin_unlock_irqrestore 0.1%; ag3.c 0.1%; android.text.Layout.ellipsize 0.1%; android.text.TextLine.handleRun 0.1%
  RenderThread: transfer_max_buffers 68.4%; preempt_schedule_irq 7.4%; get_user_pages_fast 3.4%; put_page 3.3%; _raw_spin_unlock_irqrestore 2.4%; __bpf_prog_run 1.0%; _raw_spin_unlock_irq 0.7%; __softirqentry_text_start 0.4%; __vfs_read 0.3%; fput 0.3%
G42 my-scroll [base rp] valid: frames 86, janky 84.9% | total P50/P90/P95/P99 44/200/250/250 ms | GPU P50/P90 -/- | UI thread (last 86) P50/P90/P99 102.3/136.3/161.4 ms, >16.7 72%, >32 72% | main-thread work P50/P90 0.9/1.6 (layout P90 0.0) | RenderThread P50/P90 28.5/123.4 ms | slow UI 11, slow draw 53
FS my-scroll-base: frames=86 | UI thread as JankStats (vsync→sync done): >32ms 62, >80ms 60, max 194 | total: >32ms 74, >80ms 74, max 278
  FRAME ui=194 total=224 ms at +1265 ms flags=0 [delay 121.7 input 0.0 anim 0.0 layout 0.0 draw 0.0 | rt 30.6]
  FRAME ui=161 total=188 ms at +155 ms flags=0 [delay 19.8 input 0.3 anim 0.9 layout 0.1 draw 1.4 | rt 27.1]
  FRAME ui=154 total=273 ms at +189 ms flags=0 [delay 137.1 input 0.3 anim 0.3 layout 0.0 draw 0.3 | rt 118.5]
  FRAME ui=146 total=268 ms at +6110 ms flags=0 [delay 119.3 input 0.3 anim 0.3 layout 0.0 draw 23.9 | rt 123.0]
  FRAME ui=144 total=152 ms at +8112 ms flags=0 [delay 0.3 input 0.0 anim 0.3 layout 0.0 draw 0.6 | rt 17.4]
  FRAME ui=141 total=264 ms at +5134 ms flags=0 [delay 118.2 input 0.2 anim 0.3 layout 0.0 draw 0.3 | rt 123.3]
  FRAME ui=141 total=250 ms at +4192 ms flags=0 [delay 101.6 input 0.3 anim 0.4 layout 0.0 draw 0.2 | rt 113.3]
  FRAME ui=140 total=166 ms at +9845 ms flags=0 [delay 17.9 input 0.2 anim 0.3 layout 0.0 draw 0.3 | rt 25.9]
   (atrace 15.6 s, pid 13504, 1071 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-base (atrace): doFrame n=110; main-thread CPU per frame: >16ms 57, >32ms 38, >80ms 35, max 151.3 (wall max 151, mostly waiting for the RenderThread: DrawFrame max 149); outside frames: max 0.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 151.3 ms (wall 151.3) at +2741 ms | Choreographer#doFrame
      cpu  150.1 / wall  150.1 ms  d1  traversal
        cpu  150.0 / wall  150.0 ms  d2  draw
      self CPU by slice (ms): draw 148.6, AndroidOwner:measureAndLayout 0.7
  FRAME cpu 151.0 ms (wall 151.0) at +10678 ms | Choreographer#doFrame
      cpu  150.7 / wall  150.7 ms  d1  traversal
        cpu  150.7 / wall  150.7 ms  d2  draw
      self CPU by slice (ms): draw 150.0, AndroidOwner:draw 0.6
  FRAME cpu 132.4 ms (wall 132.4) at +7841 ms | Choreographer#doFrame
      cpu  132.3 / wall  132.3 ms  d1  traversal
        cpu  132.3 / wall  132.3 ms  d2  draw
      self CPU by slice (ms): draw 132.3
  FRAME cpu 131.3 ms (wall 131.3) at +11506 ms | Choreographer#doFrame
      cpu  130.7 / wall  130.7 ms  d1  traversal
        cpu  130.6 / wall  130.6 ms  d2  draw
      self CPU by slice (ms): draw 130.4
  FRAME cpu 130.1 ms (wall 130.1) at +11654 ms | Choreographer#doFrame
      cpu  130.0 / wall  130.0 ms  d1  traversal
        cpu  129.9 / wall  129.9 ms  d2  draw
      self CPU by slice (ms): draw 129.9
SP my-scroll-base: CPU samples by thread — main 5%, RenderThread 95%, other threads 0%
  main: _raw_spin_unlock_irqrestore 0.3%; SkOpContour::setBounds() 0.1%; __bpf_prog_run 0.1%; __softirqentry_text_start 0.1%; _raw_spin_unlock_irq 0.1%; ab4.l 0.1%; android.app.Activity.dispatchTouchEvent 0.1%; android.view.View.invalidate 0.1%; android.view.View.isOpaque 0.1%; android.view.ViewGroup.dispatchTouchEvent 0.1%
  RenderThread: transfer_max_buffers 67.2%; preempt_schedule_irq 6.1%; put_page 2.9%; get_user_pages_fast 2.8%; _raw_spin_unlock_irqrestore 2.1%; __softirqentry_text_start 1.4%; _raw_spin_unlock_irq 1.1%; __bpf_prog_run 0.6%; @plt 0.4%; exit_to_usermode_loop 0.4%
G42 my-refresh [base rp] valid: frames 27, janky 96.3% | total P50/P90/P95/P99 121/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 27) P50/P90/P99 151.2/163.2/218.5 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.5/0.9 (layout P90 0.0) | RenderThread P50/P90 84.7/144.6 ms | slow UI 9, slow draw 22
FS my-refresh-base: frames=27 | UI thread as JankStats (vsync→sync done): >32ms 25, >80ms 25, max 218 | total: >32ms 26, >80ms 26, max 316
  FRAME ui=218 total=246 ms at +926 ms flags=0 [delay 135.9 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 28.1]
  FRAME ui=216 total=242 ms at +673 ms flags=0 [delay 138.0 input 0.3 anim 0.3 layout 0.0 draw 0.2 | rt 26.9]
  FRAME ui=168 total=316 ms at +1363 ms flags=0 [delay 142.4 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 148.4]
  FRAME ui=163 total=298 ms at +1548 ms flags=0 [delay 136.0 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 139.8]
  FRAME ui=160 total=180 ms at +320 ms flags=0 [delay 17.9 input 0.2 anim 0.4 layout 0.1 draw 0.1 | rt 24.0]
  FRAME ui=160 total=302 ms at +1716 ms flags=0 [delay 132.4 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 142.9]
  FRAME ui=158 total=297 ms at +1885 ms flags=0 [delay 137.2 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 138.4]
  FRAME ui=157 total=186 ms at +152 ms flags=0 [delay 33.5 input 0.1 anim 0.2 layout 0.0 draw 0.2 | rt 28.7]
   (atrace 6.0 s, pid 13504, 272 main-thread slices, no thread states; offset assumed 0)
TR my-refresh-base (atrace): doFrame n=28; main-thread CPU per frame: >16ms 24, >32ms 15, >80ms 13, max 151.2 (wall max 151, mostly waiting for the RenderThread: DrawFrame max 157); outside frames: max 0.6 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 151.2 ms (wall 151.2) at +3431 ms | Choreographer#doFrame
      cpu  151.1 / wall  151.1 ms  d1  traversal
        cpu  148.9 / wall  148.9 ms  d2  draw
      self CPU by slice (ms): draw 148.7, traversal 2.2
      other app threads meanwhile: arch_disk_io_2: Lock contention on a thread wait mutex (owner tid: 13526) 36.9
  FRAME cpu 148.7 ms (wall 148.7) at +3258 ms | Choreographer#doFrame
      cpu  148.6 / wall  148.6 ms  d1  traversal
        cpu  148.6 / wall  148.6 ms  d2  draw
      self CPU by slice (ms): draw 148.5
  FRAME cpu 147.9 ms (wall 147.9) at +3609 ms | Choreographer#doFrame
      cpu  147.8 / wall  147.8 ms  d1  traversal
        cpu  147.8 / wall  147.8 ms  d2  draw
      self CPU by slice (ms): draw 147.6
      other app threads meanwhile: DefaultDispatch: Lock contention on a thread wait mutex (owner tid: 13557) 5.6; arch_disk_io_2: Lock contention on a thread wait mutex (owner tid: 13526) 36.9
  FRAME cpu 143.9 ms (wall 143.9) at +3955 ms | Choreographer#doFrame
      cpu  143.8 / wall  143.8 ms  d1  traversal
        cpu  143.8 / wall  143.8 ms  d2  draw
      self CPU by slice (ms): draw 143.8
  FRAME cpu 142.2 ms (wall 142.2) at +2996 ms | Choreographer#doFrame
      cpu  141.7 / wall  141.7 ms  d1  traversal
        cpu  141.7 / wall  141.7 ms  d2  draw
      self CPU by slice (ms): draw 141.5
SP my-refresh-base: CPU samples by thread — main 4%, RenderThread 87%, other threads 10%
  main: _raw_spin_unlock_irqrestore 0.3%; android::SkMatrixGlue::reset(long) 0.3%; art::CodeInfoEncoding::CodeInfoEncoding(void const*) 0.3%; art::JNI::SetIntField(_JNIEnv*, _jobject*, _jfieldID*, int) 0.3%; art_quick_lock_object 0.3%; com.android.internal.policy.DecorView.onContentDrawn 0.3%; exit_to_usermode_loop 0.3%; java.lang.Object.hashCode 0.3%; java.util.concurrent.atomic.AtomicBoolean.<init> [DEDUPED] 0.3%; m1.invoke 0.3%
  RenderThread: transfer_max_buffers 63.9%; _raw_spin_unlock_irqrestore 4.8%; preempt_schedule_irq 4.8%; get_user_pages_fast 3.0%; put_page 3.0%; exit_to_usermode_loop 1.1%; selinux_file_permission 0.8%; (anonymous namespace)::simplify((anonymous namespace)::VertexList*, (anonymous namespace)::Comparator&, SkAren 0.3%; GLSharedGroup::isShaderOrProgramObject(unsigned int) 0.3%; GrDefaultPathRenderer::onCanDrawPath(GrPathRenderer::CanDrawPathArgs const&) const 0.3%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 3/3 | 32 (32–32) | 97 (94–100) | 105 (89–113) | 250 (250–250) | 300 (300–300) | 157 (154–187) | 81 (81–90) | 0.5 (0.5–0.6) | 4.1 (2.7–8.3) | 0.0 (0.0–0.0) | 136 (134–142)
my-scroll | new | 3/3 | 130 (124–140) | 96 (95–96) | 121 (109–125) | 300 (300–350) | 400 (350–400) | 210 (197–214) | 94 (92–96) | 0.4 (0.3–0.4) | 1.1 (1.1–3.4) | 0.0 (0.0–0.0) | 179 (173–183)
my-refresh | new | 3/3 | 25 (23–26) | 96 (96–96) | 113 (61–150) | 250 (250–250) | 250 (250–250) | 164 (158–171) | 92 (91–92) | 0.6 (0.6–0.6) | 1.0 (1.0–1.6) | 0.0 (0.0–0.0) | 139 (136–143)
my-open | base | 3/3 | 31 (27–32) | 100 (96–100) | 113 (105–113) | 250 (250–300) | 300 (300–350) | 195 (168–197) | 84 (81–89) | 0.7 (0.6–0.7) | 5.5 (3.5–7.5) | 0.0 (0.0–0.1) | 151 (148–151)
my-scroll | base | 3/3 | 94 (87–104) | 86 (86–90) | 57 (48–89) | 200 (200–200) | 250 (250–300) | 149 (141–155) | 74 (72–81) | 0.8 (0.6–0.9) | 1.4 (1.1–4.0) | 0.0 (0.0–0.0) | 125 (124–129)
my-refresh | base | 3/3 | 25 (24–25) | 96 (96–96) | 129 (65–133) | 250 (250–300) | 300 (300–300) | 174 (172–190) | 92 (92–92) | 0.6 (0.6–0.6) | 1.4 (0.9–1.6) | 0.0 (0.0–0.0) | 149 (146–154)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42a_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42a_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1053 мс, последен 999 мс | Пълно показване: медиана 1289 мс, последно 1068 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1053 мс, последен 999 мс" text="Пълно показване: медиана 1289 мс, последно 1068 мс" text="Няма записани грешки." content-des
APP W/E lines (pids ['6219', '7484', '7657', '7994', '8166', '8363', '8482', '11508', '12429', '12600', '13180', '13376', '13504']): 502 in 124 groups
      17  E/eglCodecCommon: glUtilsParamSize: unknow param #
      13  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      13  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
      12  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       8  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       6  W/BasicSecureTextField: 	at d#.c(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       6  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       6  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       6  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6219', '7484', '7657', '7994', '8166', '8363', '8482', '11508', '12429', '12600', '13180', '13376', '13504']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=37 total=231
== Davey: 7
   davey events=7 max=982ms median=785ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42a_36x

```
part w42a_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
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
## w42a_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6038 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [new r1] valid: frames 15, janky 100.0% | total P50/P90/P95/P99 550/650/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 380.1/518.9/539.2 ms, >16.7 92%, >32 92% | main-thread work P50/P90 2.4/18.0 (layout P90 0.1) | RenderThread P50/P90 370.2/419.2 ms | slow UI 9, slow draw 15
G42 my-scroll [new r1] valid: frames 51, janky 98.0% | total P50/P90/P95/P99 800/950/1050/1150 ms | GPU P50/P90 4950/4950 | UI thread (last 51) P50/P90/P99 650.1/725.9/856.2 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.8/3.2 (layout P90 0.1) | RenderThread P50/P90 559.0/621.9 ms | slow UI 25, slow draw 50
G42 my-refresh [new r1] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 450/600/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 398.5/465.9/487.7 ms, >16.7 88%, >32 88% | main-thread work P50/P90 1.3/2.9 (layout P90 0.0) | RenderThread P50/P90 312.8/375.2 ms | slow UI 7, slow draw 15
G42 my-open [new r2] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 500/600/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 397.6/446.2/467.9 ms, >16.7 92%, >32 92% | main-thread work P50/P90 2.4/10.0 (layout P90 0.0) | RenderThread P50/P90 354.1/383.5 ms | slow UI 7, slow draw 13
G42 my-scroll [new r2] valid: frames 55, janky 100.0% | total P50/P90/P95/P99 650/900/900/950 ms | GPU P50/P90 4950/4950 | UI thread (last 55) P50/P90/P99 435.3/697.5/713.9 ms, >16.7 84%, >32 82% | main-thread work P50/P90 1.2/4.9 (layout P90 0.1) | RenderThread P50/P90 430.8/595.4 ms | slow UI 26, slow draw 55
G42 my-refresh [new r2] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 500/600/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 396.5/480.3/528.3 ms, >16.7 88%, >32 88% | main-thread work P50/P90 1.2/2.5 (layout P90 0.0) | RenderThread P50/P90 352.4/376.3 ms | slow UI 7, slow draw 16
G42 my-open [new r3] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 450/650/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 435.8/476.6/521.9 ms, >16.7 92%, >32 92% | main-thread work P50/P90 4.2/10.3 (layout P90 0.1) | RenderThread P50/P90 333.8/387.5 ms | slow UI 8, slow draw 13
G42 my-scroll [new r3] valid: frames 59, janky 100.0% | total P50/P90/P95/P99 550/850/900/950 ms | GPU P50/P90 4950/4950 | UI thread (last 59) P50/P90/P99 422.8/631.2/700.7 ms, >16.7 83%, >32 83% | main-thread work P50/P90 1.6/6.3 (layout P90 0.0) | RenderThread P50/P90 386.7/563.4 ms | slow UI 36, slow draw 59
G42 my-refresh [new r3] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 550/600/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 417.2/518.1/577.1 ms, >16.7 88%, >32 88% | main-thread work P50/P90 1.1/2.5 (layout P90 0.0) | RenderThread P50/P90 347.2/426.6 ms | slow UI 8, slow draw 16
G42 my-open [new rp] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 500/600/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 388.8/442.0/519.1 ms, >16.7 100%, >32 100% | main-thread work P50/P90 1.3/14.3 (layout P90 0.1) | RenderThread P50/P90 336.8/380.3 ms | slow UI 9, slow draw 13
FS my-open-new: frames=11 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 11, max 519 | total: >32ms 11, >80ms 11, max 821
  FRAME ui=519 total=821 ms at +483 ms flags=0 [delay 247.1 input 0.0 anim 7.4 layout 0.0 draw 0.8 | rt 302.4]
  FRAME ui=442 total=764 ms at +1650 ms flags=0 [delay 171.5 input 0.0 anim 0.3 layout 0.0 draw 0.8 | rt 325.8]
  FRAME ui=441 total=777 ms at +733 ms flags=0 [delay 309.0 input 0.0 anim 2.9 layout 0.0 draw 11.3 | rt 336.8]
  FRAME ui=412 total=781 ms at +317 ms flags=0 [delay 164.3 input 0.0 anim 0.5 layout 0.1 draw 0.7 | rt 369.3]
  FRAME ui=402 total=775 ms at +1833 ms flags=0 [delay 261.4 input 0.0 anim 0.4 layout 0.0 draw 0.5 | rt 372.8]
  FRAME ui=389 total=769 ms at +1183 ms flags=0 [delay 236.3 input 0.0 anim 0.2 layout 0.1 draw 0.6 | rt 380.3]
  FRAME ui=386 total=738 ms at +1433 ms flags=0 [delay 202.6 input 0.0 anim 0.3 layout 0.0 draw 0.7 | rt 352.1]
  FRAME ui=366 total=699 ms at +1050 ms flags=0 [delay 124.6 input 0.0 anim 0.4 layout 0.0 draw 0.6 | rt 332.6]
   (trace 7.4 s, pid 7571, 954 main-thread slices / 121 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-new (perfetto): doFrame n=44; main-thread CPU per frame: >16ms 1, >32ms 1, >80ms 0, max 48.5 (wall max 301, mostly waiting for the RenderThread: DrawFrame max 273); outside frames: max 2.2 ms CPU
  FRAME cpu 48.5 ms (wall 150.4) at +3796 ms | Choreographer#doFrame 63700
      main thread states (ms): S 78.8 Running 48.5 D 10.1 R 8.7 R+ 4.2
      cpu    5.1 / wall    5.4 ms  d1  animation
        cpu    4.8 / wall    5.1 ms  d2  Recomposer:recompose
          cpu    1.7 / wall    1.7 ms  d3  Compose:recompose
          cpu    2.7 / wall    3.0 ms  d3  Compose:applyChanges
      cpu   43.4 / wall  145.0 ms  d1  traversal
        cpu   43.2 / wall  144.7 ms  d2  draw-VRI[MainActivity]
          cpu   43.0 / wall   62.8 ms  d3  Record View#draw()
            cpu   39.7 / wall   59.5 ms  d4  AndroidOwner:measureAndLayout
              cpu    6.3 / wall   24.8 ms  d5  TextAnnotatedStringNode:measure
                cpu    5.6 / wall   24.1 ms  d6  TextLayout:initLayout
                  cpu    5.6 / wall   24.1 ms  d7  Constructing StaticLayout
              cpu   12.0 / wall   12.8 ms  d5  Compose:recompose
              cpu    3.0 / wall    3.0 ms  d5  Compose:applyChanges
            cpu    3.2 / wall    3.2 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 16.4, AndroidOwner:measureAndLayout 7.4, Constructing StaticLayout 7.2, Compose:applyChanges 7.0, AndroidOwner:draw 3.2, TextStringSimpleNode::measure 2.5, TextLayout:initLayout 1.7, TextAnnotatedStringNode:measure 1.5
      other app threads meanwhile: RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 66.9
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 298/cpu 50, ui 155/cpu 48, ui 441/cpu 9, ui 519/cpu 5, ui 313/cpu 4, ui 412/cpu 3, ui 442/cpu 2, ui 386/cpu 2
SP my-open-new: CPU samples by thread — main 0%, RenderThread 91%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 69.0%; internal_get_user_pages_fast 11.0%; unpin_user_pages 4.8%; preempt_schedule_irq 3.3%; mod_node_page_state 0.8%; syscall_enter_from_user_mode 0.6%; read 0.5%; exit_to_user_mode_loop 0.4%; finish_task_switch 0.4%
G42 my-scroll [new rp] valid: frames 60, janky 96.7% | total P50/P90/P95/P99 500/900/900/1000 ms | GPU P50/P90 4950/4950 | UI thread (last 60) P50/P90/P99 363.0/654.0/741.8 ms, >16.7 73%, >32 73% | main-thread work P50/P90 1.7/5.5 (layout P90 0.0) | RenderThread P50/P90 358.7/575.5 ms | slow UI 23, slow draw 58
FS my-scroll-new: frames=60 | UI thread as JankStats (vsync→sync done): >32ms 44, >80ms 44, max 770 | total: >32ms 60, >80ms 60, max 1324
  FRAME ui=770 total=1232 ms at +4633 ms flags=0 [delay 348.9 input 0.0 anim 0.0 layout 0.0 draw 0.6 | rt 462.0]
  FRAME ui=742 total=1324 ms at +3533 ms flags=0 [delay 352.6 input 0.6 anim 0.2 layout 0.0 draw 1.3 | rt 582.7]
  FRAME ui=719 total=1290 ms at +3900 ms flags=0 [delay 379.4 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 575.5]
  FRAME ui=702 total=1312 ms at +3183 ms flags=0 [delay 336.3 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 610.9]
  FRAME ui=697 total=1246 ms at +4283 ms flags=0 [delay 335.0 input 0.0 anim 0.0 layout 0.1 draw 31.0 | rt 548.8]
  FRAME ui=667 total=1230 ms at +5600 ms flags=0 [delay 338.3 input 0.0 anim 0.0 layout 0.0 draw 5.4 | rt 564.1]
  FRAME ui=654 total=1156 ms at +5950 ms flags=0 [delay 321.8 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 502.7]
  FRAME ui=612 total=1085 ms at +6283 ms flags=0 [delay 324.5 input 0.0 anim 0.0 layout 0.0 draw 0.4 | rt 473.6]
   (trace 20.2 s, pid 7571, 1904 main-thread slices / 611 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-new (perfetto): doFrame n=126; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 5.2 (wall max 423, mostly waiting for the RenderThread: DrawFrame max 423); outside frames: max 3.7 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 611/cpu 8, ui 459/cpu 5, ui 337/cpu 5, ui 347/cpu 4, ui 496/cpu 4, ui 400/cpu 2, ui 520/cpu 2, ui 452/cpu 2
SP my-scroll-new: CPU samples by thread — main 0%, RenderThread 92%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 70.9%; internal_get_user_pages_fast 12.4%; unpin_user_pages 3.7%; preempt_schedule_irq 3.1%; mod_node_page_state 0.8%; syscall_enter_from_user_mode 0.6%; read 0.5%; selinux_file_permission 0.3%
G42 my-refresh [new rp] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 550/650/700/700 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 370.8/560.6/584.4 ms, >16.7 86%, >32 86% | main-thread work P50/P90 1.9/7.7 (layout P90 0.1) | RenderThread P50/P90 334.2/438.1 ms | slow UI 8, slow draw 14
FS my-refresh-new: frames=14 | UI thread as JankStats (vsync→sync done): >32ms 12, >80ms 12, max 584 | total: >32ms 14, >80ms 14, max 945
  FRAME ui=584 total=823 ms at +1050 ms flags=0 [delay 338.5 input 0.0 anim 0.4 layout 0.0 draw 0.3 | rt 240.0]
  FRAME ui=561 total=867 ms at +2267 ms flags=0 [delay 276.5 input 0.0 anim 0.0 layout 0.1 draw 0.4 | rt 306.6]
  FRAME ui=525 total=945 ms at +2017 ms flags=0 [delay 239.8 input 0.0 anim 0.4 layout 0.0 draw 0.0 | rt 420.2]
  FRAME ui=451 total=795 ms at +933 ms flags=0 [delay 111.5 input 0.0 anim 5.6 layout 0.0 draw 0.4 | rt 345.1]
  FRAME ui=423 total=744 ms at +500 ms flags=0 [delay 145.0 input 0.7 anim 1.2 layout 0.0 draw 0.5 | rt 321.1]
  FRAME ui=387 total=825 ms at +650 ms flags=0 [delay 274.8 input 0.7 anim 0.3 layout 0.0 draw 1.1 | rt 438.1]
  FRAME ui=377 total=750 ms at +267 ms flags=0 [delay 227.0 input 8.2 anim 0.5 layout 0.0 draw 0.3 | rt 373.9]
  FRAME ui=371 total=816 ms at +1883 ms flags=0 [delay 125.7 input 0.0 anim 0.6 layout 0.0 draw 0.0 | rt 445.2]
   (trace 8.3 s, pid 7571, 374 main-thread slices / 143 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-refresh-new (perfetto): doFrame n=28; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 5.6 (wall max 339, mostly waiting for the RenderThread: DrawFrame max 346); outside frames: max 3.3 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 451/cpu 8, ui 369/cpu 5, ui 377/cpu 4, ui 423/cpu 3, ui 5/cpu 2, ui 226/cpu 2, ui 584/cpu 2, ui 339/cpu 2
SP my-refresh-new: CPU samples by thread — main 0%, RenderThread 92%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 71.1%; internal_get_user_pages_fast 12.4%; unpin_user_pages 4.1%; preempt_schedule_irq 1.8%; mod_node_page_state 0.8%; read 0.6%; __fget_files 0.5%; @plt 0.4%; finish_task_switch 0.4%
## w42a_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3211 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42a_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42a_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42a_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-open [base r1] valid: frames 10, janky 100.0% | total P50/P90/P95/P99 700/1150/1150/1150 ms | GPU P50/P90 4950/4950 | UI thread (last 9) P50/P90/P99 525.4/782.0/827.4 ms, >16.7 89%, >32 89% | main-thread work P50/P90 5.3/13.7 (layout P90 0.0) | RenderThread P50/P90 496.8/653.1 ms | slow UI 7, slow draw 10
G42 my-scroll [base r1] valid: frames 58, janky 98.3% | total P50/P90/P95/P99 500/700/850/950 ms | GPU P50/P90 4950/4950 | UI thread (last 58) P50/P90/P99 325.9/536.0/620.8 ms, >16.7 84%, >32 83% | main-thread work P50/P90 1.9/5.6 (layout P90 0.1) | RenderThread P50/P90 398.7/531.4 ms | slow UI 21, slow draw 57
G42 my-refresh [base r1] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 750/950/1100/1100 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 664.0/822.3/855.7 ms, >16.7 85%, >32 85% | main-thread work P50/P90 0.7/2.5 (layout P90 0.0) | RenderThread P50/P90 600.9/638.6 ms | slow UI 5, slow draw 13
G42 my-open [base r2] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 550/850/900/900 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 306.0/787.5/818.1 ms, >16.7 88%, >32 88% | main-thread work P50/P90 2.2/23.1 (layout P90 0.0) | RenderThread P50/P90 328.3/564.3 ms | slow UI 7, slow draw 16
G42 my-scroll [base r2] valid: frames 55, janky 100.0% | total P50/P90/P95/P99 550/1050/1150/1350 ms | GPU P50/P90 4950/4950 | UI thread (last 55) P50/P90/P99 390.6/700.7/788.4 ms, >16.7 71%, >32 69% | main-thread work P50/P90 1.2/3.4 (layout P90 0.0) | RenderThread P50/P90 433.4/640.2 ms | slow UI 23, slow draw 55
G42 my-refresh [base r2] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 900/1100/1100/1100 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 648.4/879.2/960.1 ms, >16.7 88%, >32 88% | main-thread work P50/P90 1.1/7.6 (layout P90 0.0) | RenderThread P50/P90 590.9/721.6 ms | slow UI 11, slow draw 16
G42 my-open [base r3] valid: frames 11, janky 100.0% | total P50/P90/P95/P99 700/850/950/950 ms | GPU P50/P90 4950/4950 | UI thread (last 10) P50/P90/P99 470.1/652.5/771.5 ms, >16.7 90%, >32 90% | main-thread work P50/P90 4.5/13.2 (layout P90 0.1) | RenderThread P50/P90 445.7/562.6 ms | slow UI 7, slow draw 11
G42 my-scroll [base r3] valid: frames 56, janky 100.0% | total P50/P90/P95/P99 400/650/750/900 ms | GPU P50/P90 4950/4950 | UI thread (last 56) P50/P90/P99 216.6/503.2/758.6 ms, >16.7 61%, >32 61% | main-thread work P50/P90 1.4/2.9 (layout P90 0.0) | RenderThread P50/P90 293.3/464.5 ms | slow UI 11, slow draw 56
G42 my-refresh [base r3] valid: frames 15, janky 100.0% | total P50/P90/P95/P99 800/950/1150/1150 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 596.2/866.7/921.8 ms, >16.7 87%, >32 87% | main-thread work P50/P90 1.5/5.0 (layout P90 0.0) | RenderThread P50/P90 544.0/672.2 ms | slow UI 9, slow draw 15
G42 my-open [base rp] valid: frames 10, janky 100.0% | total P50/P90/P95/P99 700/1000/1000/1000 ms | GPU P50/P90 4950/4950 | UI thread (last 8) P50/P90/P99 524.9/578.1/796.1 ms, >16.7 100%, >32 100% | main-thread work P50/P90 4.3/18.9 (layout P90 0.0) | RenderThread P50/P90 538.3/597.9 ms | slow UI 9, slow draw 10
FS my-open-base: frames=8 | UI thread as JankStats (vsync→sync done): >32ms 8, >80ms 8, max 796 | total: >32ms 8, >80ms 8, max 1283
  FRAME ui=796 total=1283 ms at +883 ms flags=0 [delay 481.8 input 0.0 anim 0.2 layout 0.0 draw 1.0 | rt 487.3]
  FRAME ui=578 total=1013 ms at +783 ms flags=0 [delay 91.8 input 0.0 anim 2.2 layout 0.1 draw 0.7 | rt 435.2]
  FRAME ui=562 total=1125 ms at +1683 ms flags=0 [delay 213.5 input 0.0 anim 0.8 layout 0.0 draw 0.9 | rt 563.6]
  FRAME ui=525 total=1123 ms at +1367 ms flags=0 [delay 315.1 input 0.0 anim 0.3 layout 0.0 draw 0.5 | rt 597.9]
  FRAME ui=506 total=1107 ms at +367 ms flags=0 [delay 405.0 input 0.0 anim 3.1 layout 0.0 draw 1.1 | rt 601.9]
  FRAME ui=496 total=958 ms at +183 ms flags=0 [delay 172.7 input 0.0 anim 3.1 layout 0.0 draw 15.8 | rt 462.3]
  FRAME ui=248 total=786 ms at +17 ms flags=0 [delay 164.9 input 0.0 anim 3.4 layout 0.0 draw 8.8 | rt 538.3]
  FRAME ui=175 total=420 ms at +0 ms flags=0 [delay 1.1 input 0.0 anim 2.9 layout 0.0 draw 40.2 | rt 244.9]
   (trace 7.3 s, pid 12749, 1183 main-thread slices / 117 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-base (perfetto): doFrame n=39; main-thread CPU per frame: >16ms 3, >32ms 1, >80ms 0, max 41.7 (wall max 489, mostly waiting for the RenderThread: DrawFrame max 489); outside frames: max 9.3 ms CPU
  FRAME cpu 41.7 ms (wall 175.7) at +3625 ms | Choreographer#doFrame 123122
      main thread states (ms): S 131.2 Running 41.7 R 2.6 R+ 0.2
      cpu    2.5 / wall    2.9 ms  d1  animation
        cpu    2.1 / wall    2.2 ms  d2  Recomposer:recompose
          cpu    1.5 / wall    1.6 ms  d3  Compose:recompose
      cpu   39.2 / wall  172.8 ms  d1  traversal
        cpu   39.0 / wall  172.5 ms  d2  draw-VRI[MainActivity]
          cpu   39.0 / wall   40.2 ms  d3  Record View#draw()
            cpu   33.4 / wall   34.4 ms  d4  AndroidOwner:measureAndLayout
              cpu    8.5 / wall    8.7 ms  d5  Compose:recompose
              cpu    2.2 / wall    2.4 ms  d5  Compose:applyChanges
            cpu    5.5 / wall    5.7 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 13.0, AndroidOwner:measureAndLayout 8.0, AndroidOwner:draw 5.4, Compose:applyChanges 4.5, TextStringSimpleNode::measure 4.2, Constructing StaticLayout 2.8, TextLayout:initLayout 1.4, Compose:onRemembered 0.5
      other app threads meanwhile: Jit thread pool: JIT compiling void b23.a(ne0, m74, float, boolean, boolean,  36.4; Jit thread pool: Compiling baseline 35.1; HeapTaskDaemon: Background concurrent mark compact GC 95.8; Profile Saver: void art::ProfileSaver::FetchAndCacheResolvedClassesAndMetho 6.9; Profile Saver: GC: Wait For Completion ProfileSaver 10.4; Profile Saver: bool art::ProfileCompilat
  FRAME cpu 19.0 ms (wall 128.2) at +1289 ms | Choreographer#doFrame 123007
      main thread states (ms): S 103.5 Running 19.0 R 5.5 R+ 0.2
      cpu   18.9 / wall  128.0 ms  d1  Choreographer#doFrame - resynced to 123016 in 18,5ms
        cpu    8.5 / wall    9.4 ms  d2  animation
          cpu    7.1 / wall    8.1 ms  d3  Recomposer:animation
            cpu    6.9 / wall    7.7 ms  d4  AndroidOwner:measureAndLayout
          cpu    1.3 / wall    1.3 ms  d3  Recomposer:recompose
        cpu   10.4 / wall  118.5 ms  d2  traversal
          cpu   10.4 / wall  118.5 ms  d3  draw-VRI[MainActivity]
            cpu   10.3 / wall   13.2 ms  d4  Record View#draw()
              cpu    9.6 / wall   12.5 ms  d5  AndroidOwner:measureAndLayout
      self CPU by slice (ms): AndroidOwner:measureAndLayout 16.4, Compose:recompose 0.7
      other app threads meanwhile: RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 63.6
  FRAME cpu 18.9 ms (wall 128.0) at +1289 ms | Choreographer#doFrame - resynced to 123016 in 18,5ms | inside: Choreographer#doFrame 123007
      main thread states (ms): S 103.5 Running 18.9 R 5.5
      cpu    8.5 / wall    9.4 ms  d1  animation
        cpu    7.1 / wall    8.1 ms  d2  Recomposer:animation
          cpu    6.9 / wall    7.7 ms  d3  AndroidOwner:measureAndLayout
        cpu    1.3 / wall    1.3 ms  d2  Recomposer:recompose
      cpu   10.4 / wall  118.5 ms  d1  traversal
        cpu   10.4 / wall  118.5 ms  d2  draw-VRI[MainActivity]
          cpu   10.3 / wall   13.2 ms  d3  Record View#draw()
            cpu    9.6 / wall   12.5 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): AndroidOwner:measureAndLayout 16.4, Compose:recompose 0.7
      other app threads meanwhile: RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 63.6
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 175/cpu 42, ui 248/cpu 37, ui 496/cpu 14, ui 506/cpu 6, ui 578/cpu 3, ui 562/cpu 2, ui 796/cpu 2, ui 525/cpu 2
SP my-open-base: CPU samples by thread — main 0%, RenderThread 90%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 69.1%; internal_get_user_pages_fast 12.7%; unpin_user_pages 4.0%; preempt_schedule_irq 2.3%; mod_node_page_state 0.8%; syscall_enter_from_user_mode 0.6%; read 0.5%
G42 my-scroll [base rp] valid: frames 54, janky 100.0% | total P50/P90/P95/P99 550/800/850/950 ms | GPU P50/P90 4950/4950 | UI thread (last 54) P50/P90/P99 238.3/639.7/766.4 ms, >16.7 69%, >32 69% | main-thread work P50/P90 1.9/4.2 (layout P90 0.0) | RenderThread P50/P90 436.9/569.1 ms | slow UI 17, slow draw 54
FS my-scroll-base: frames=54 | UI thread as JankStats (vsync→sync done): >32ms 37, >80ms 35, max 770 | total: >32ms 54, >80ms 54, max 1225
  FRAME ui=770 total=1225 ms at +11950 ms flags=0 [delay 430.1 input 0.1 anim 0.3 layout 0.0 draw 0.4 | rt 455.5]
  FRAME ui=766 total=1212 ms at +14583 ms flags=0 [delay 438.7 input 0.0 anim 0.4 layout 0.2 draw 0.0 | rt 445.9]
  FRAME ui=755 total=1201 ms at +14267 ms flags=0 [delay 302.3 input 0.0 anim 0.4 layout 0.0 draw 0.3 | rt 446.1]
  FRAME ui=746 total=1204 ms at +11633 ms flags=0 [delay 300.5 input 2.3 anim 1.1 layout 0.0 draw 0.8 | rt 458.7]
  FRAME ui=665 total=1080 ms at +12750 ms flags=0 [delay 314.9 input 0.7 anim 0.9 layout 0.1 draw 0.5 | rt 415.8]
  FRAME ui=640 total=1190 ms at +50 ms flags=0 [delay 255.3 input 2.5 anim 3.6 layout 0.0 draw 0.3 | rt 550.7]
  FRAME ui=623 total=1038 ms at +9000 ms flags=0 [delay 245.5 input 0.6 anim 1.4 layout 0.0 draw 0.4 | rt 414.6]
  FRAME ui=605 total=1069 ms at +13433 ms flags=0 [delay 157.7 input 0.0 anim 0.3 layout 0.0 draw 0.2 | rt 464.0]
   (trace 20.2 s, pid 14525, 1983 main-thread slices / 672 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-base (perfetto): doFrame n=120; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 9.6 (wall max 460, mostly waiting for the RenderThread: DrawFrame max 556); outside frames: max 3.0 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 524/cpu 11, ui 640/cpu 5, ui 500/cpu 5, ui 11/cpu 5, ui 6/cpu 4, ui 248/cpu 3, ui 746/cpu 3, ui 4/cpu 3
SP my-scroll-base: CPU samples by thread — main 0%, RenderThread 92%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 70.2%; internal_get_user_pages_fast 13.1%; unpin_user_pages 3.4%; preempt_schedule_irq 2.8%; mod_node_page_state 1.1%; syscall_enter_from_user_mode 1.1%; read 0.7%
G42 my-refresh [base rp] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 800/1000/1050/1050 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 635.2/897.5/918.1 ms, >16.7 85%, >32 85% | main-thread work P50/P90 1.6/11.0 (layout P90 0.0) | RenderThread P50/P90 552.4/661.1 ms | slow UI 7, slow draw 13
FS my-refresh-base: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 11, max 918 | total: >32ms 13, >80ms 13, max 1401
  FRAME ui=918 total=1401 ms at +650 ms flags=0 [delay 525.0 input 2.5 anim 3.8 layout 0.0 draw 8.0 | rt 482.8]
  FRAME ui=898 total=1332 ms at +3150 ms flags=0 [delay 412.6 input 0.0 anim 0.4 layout 0.0 draw 0.0 | rt 434.9]
  FRAME ui=779 total=1351 ms at +2783 ms flags=0 [delay 359.0 input 0.0 anim 0.3 layout 0.0 draw 0.3 | rt 572.3]
  FRAME ui=746 total=1172 ms at +1183 ms flags=0 [delay 387.5 input 0.0 anim 3.0 layout 0.0 draw 0.3 | rt 426.0]
  FRAME ui=708 total=1367 ms at +2433 ms flags=0 [delay 349.0 input 0.0 anim 10.5 layout 0.0 draw 0.4 | rt 659.0]
  FRAME ui=702 total=1226 ms at +467 ms flags=0 [delay 179.6 input 0.9 anim 0.4 layout 0.0 draw 0.3 | rt 524.4]
  FRAME ui=635 total=1305 ms at +2133 ms flags=0 [delay 287.6 input 0.0 anim 0.3 layout 0.0 draw 0.3 | rt 669.6]
  FRAME ui=592 total=1253 ms at +50 ms flags=0 [delay 406.7 input 2.3 anim 0.3 layout 0.0 draw 0.3 | rt 661.1]
   (trace 8.8 s, pid 14525, 363 main-thread slices / 132 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-refresh-base (perfetto): doFrame n=28; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 5.8 (wall max 523, mostly waiting for the RenderThread: DrawFrame max 526); outside frames: max 2.7 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 708/cpu 6, ui 918/cpu 6, ui 779/cpu 5, ui 746/cpu 2, ui 635/cpu 2, ui 592/cpu 2, ui 702/cpu 2, ui 4/cpu 1
SP my-refresh-base: CPU samples by thread — main 0%, RenderThread 92%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 71.1%; internal_get_user_pages_fast 13.2%; unpin_user_pages 3.5%; preempt_schedule_irq 1.4%; mod_node_page_state 1.1%; read 0.6%; syscall_enter_from_user_mode 0.6%; handle_softirqs 0.5%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 3/3 | 13 (13–15) | 100 (100–100) | 500 (450–550) | 650 (600–650) | 650 (600–650) | 477 (446–519) | 92 (92–92) | 2.4 (2.4–4.2) | 10 (10–18) | 0.1 (0.0–0.1) | 388 (384–419)
my-scroll | new | 3/3 | 55 (51–59) | 100 (98–100) | 650 (550–800) | 900 (850–950) | 950 (950–1150) | 698 (631–726) | 84 (83–92) | 1.2 (0.8–1.6) | 4.9 (3.2–6.3) | 0.1 (0.0–0.1) | 595 (563–622)
my-refresh | new | 3/3 | 16 (16–16) | 100 (94–100) | 500 (450–550) | 600 (600–600) | 650 (600–750) | 480 (466–518) | 88 (88–88) | 1.2 (1.1–1.3) | 2.5 (2.5–2.9) | 0.0 (0.0–0.0) | 376 (375–427)
my-open | base | 3/3 | 11 (10–16) | 100 (100–100) | 700 (550–700) | 850 (850–1150) | 950 (900–1150) | 782 (652–788) | 89 (88–90) | 4.5 (2.2–5.3) | 14 (13–23) | 0.0 (0.0–0.1) | 564 (563–653)
my-scroll | base | 3/3 | 56 (55–58) | 100 (98–100) | 500 (400–550) | 700 (650–1050) | 950 (900–1350) | 536 (503–701) | 71 (61–84) | 1.4 (1.2–1.9) | 3.4 (2.9–5.6) | 0.0 (0.0–0.1) | 531 (464–640)
my-refresh | base | 3/3 | 15 (13–16) | 100 (100–100) | 800 (750–900) | 950 (950–1100) | 1100 (1100–1150) | 867 (822–879) | 87 (85–88) | 1.1 (0.7–1.5) | 5.0 (2.5–7.6) | 0.0 (0.0–0.0) | 672 (639–722)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42a_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42a_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 8 | Първи кадър: медиана 3028 мс, последен 4261 мс | Пълно показване: медиана 3879 мс, последно 4608 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 8" text="Първи кадър: медиана 3028 мс, последен 4261 мс" text="Пълно показване: медиана 3879 мс, последно 4608 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4486', '6357', '6564', '6976', '7170', '7429', '7571', '10198', '11046', '11231', '11826', '12054', '12217', '12749', '14525']): 1737 in 173 groups
     320  W/Codec2Client: query -- param skipped: index = #.
     235  W/ColorUtils: expected specified color aspects (#:#:#:#)
      97  W/HWUI: Image decoding logging dropped!
      80  E/MediaCodec: Media Quality Service not found.
      80  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      80  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      17  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      15  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      15  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      15  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      15  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      15  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      15  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      15  W/HWUI: Unknown dataspace #
      15  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: 	at hk#.d(r#-map-id-#e#eaf#ce#ccf#b#efcbf#ac#bf#d#cc#cbbeb#e#d:#)
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       8  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4486', '6357', '6564', '6976', '7170', '7429', '7571', '10198', '11046', '11231', '11826', '12054', '12217', '12749', '14525']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 128
   skipped-frames events=128 max=175 total=5427
== Davey: 740
   davey events=740 max=3268ms median=880ms
== NativeLink: 15
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42b_28

```
part w42b_28; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
## w42b_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2089 ms
LOGIN v1: fields not found: 
READER-IN attempt 1: the hub does NOT show the demo reader: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Т
LOGIN v2: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 2): the hub shows „Тихомир Демо Читател“
SAFETY: no „ТЕСТОВО ДЕМО“ on the member sign-in screen — nothing typed: 
HARNESS: the demo member is NOT signed in for new (wallet: none (no switch))
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 my-wallet [new r1]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 1)
G42 my-wallet [new r1]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 2)
G42 my-tabs [new r1] valid: frames 37, janky 91.9% | total P50/P90/P95/P99 150/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 35) P50/P90/P99 185.5/283.7/376.9 ms, >16.7 91%, >32 91% | main-thread work P50/P90 3.3/27.5 (layout P90 0.1) | RenderThread P50/P90 43.2/197.7 ms | slow UI 24, slow draw 33
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
G42 my-wallet [new r2]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 1)
G42 my-wallet [new r2]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 2)
G42 my-tabs [new r2] valid: frames 26, janky 92.3% | total P50/P90/P95/P99 150/350/400/400 ms | GPU P50/P90 -/- | UI thread (last 24) P50/P90/P99 162.3/269.2/332.2 ms, >16.7 83%, >32 79% | main-thread work P50/P90 4.4/57.2 (layout P90 0.2) | RenderThread P50/P90 39.8/235.0 ms | slow UI 15, slow draw 22
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
G42 my-wallet [new r3]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 1)
G42 my-wallet [new r3]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 2)
G42 my-tabs [new r3] valid: frames 28, janky 89.3% | total P50/P90/P95/P99 129/400/400/450 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 167.5/259.0/321.2 ms, >16.7 84%, >32 84% | main-thread work P50/P90 4.6/61.9 (layout P90 0.4) | RenderThread P50/P90 41.3/210.4 ms | slow UI 14, slow draw 25
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
G42 my-wallet [new rp]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 1)
G42 my-wallet [new rp]: INVALID — set-up: one card only (no member card): none (no switch) (attempt 2)
G42 my-tabs [new rp] valid: frames 30, janky 93.3% | total P50/P90/P95/P99 150/400/400/600 ms | GPU P50/P90 -/- | UI thread (last 28) P50/P90/P99 114.9/313.3/432.1 ms, >16.7 75%, >32 71% | main-thread work P50/P90 5.2/17.4 (layout P90 0.4) | RenderThread P50/P90 44.7/153.2 ms | slow UI 16, slow draw 26
FS my-tabs-new: frames=28 | UI thread as JankStats (vsync→sync done): >32ms 20, >80ms 19, max 432 | total: >32ms 25, >80ms 24, max 635
  FRAME ui=432 total=460 ms at +1659 ms flags=0 [delay 143.5 input 0.1 anim 5.1 layout 0.3 draw 7.1 | rt 44.7]
  FRAME ui=383 total=635 ms at +67 ms flags=0 [delay 367.3 input 1.0 anim 9.0 layout 0.1 draw 4.4 | rt 252.1]
  FRAME ui=375 total=398 ms at +33 ms flags=0 [delay 8.6 input 0.5 anim 103.1 layout 0.1 draw 149.0 | rt 29.1]
  FRAME ui=313 total=465 ms at +1812 ms flags=0 [delay 281.3 input 0.0 anim 2.2 layout 0.1 draw 0.7 | rt 153.2]
  FRAME ui=275 total=433 ms at +468 ms flags=0 [delay 243.7 input 0.0 anim 0.5 layout 0.1 draw 0.3 | rt 159.1]
  FRAME ui=256 total=291 ms at +450 ms flags=0 [delay 2.6 input 0.1 anim 1.6 layout 0.4 draw 0.7 | rt 36.2]
  FRAME ui=188 total=198 ms at +3110 ms flags=0 [delay 7.7 input 0.1 anim 20.1 layout 0.1 draw 1.1 | rt 14.9]
  FRAME ui=182 total=206 ms at +2113 ms flags=0 [delay 12.0 input 0.1 anim 7.1 layout 0.1 draw 0.1 | rt 26.8]
   (atrace 8.0 s, pid 8677, 853 main-thread slices, no thread states; offset assumed 0)
TR my-tabs-new (atrace): doFrame n=30; main-thread CPU per frame: >16ms 21, >32ms 16, >80ms 10, max 384.5 (wall max 385, mostly waiting for the RenderThread: DrawFrame max 253); outside frames: max 1.4 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 384.5 ms (wall 384.5) at +2073 ms | Choreographer#doFrame
      cpu  103.1 / wall  103.1 ms  d1  animation
        cpu   99.6 / wall   99.6 ms  d2  Recomposer:recompose
          cpu   51.4 / wall   51.4 ms  d3  Compose:recompose
          cpu   47.7 / wall   47.7 ms  d3  Compose:applyChanges
      cpu  280.8 / wall  280.8 ms  d1  traversal
        cpu  280.7 / wall  280.7 ms  d2  draw
          cpu  148.9 / wall  148.9 ms  d3  Record View#draw()
            cpu  132.3 / wall  132.3 ms  d4  AndroidOwner:measureAndLayout
              cpu   13.7 / wall   13.7 ms  d5  TextStringSimpleNode::measure
            cpu   16.4 / wall   16.4 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 131.8, AndroidOwner:measureAndLayout 60.2, Compose:recompose 58.7, Compose:applyChanges 48.8, TextStringSimpleNode::measure 39.5, TextLayout:initLayout 18.6, AndroidOwner:draw 16.2, Recomposer:animation 3.3
      other app threads meanwhile: Jit thread pool: Compiling 118.4; Jit thread pool: JIT compiling h92 wj6.a(long, long) 118.5; Jit thread pool: Compiling 11.3; Jit thread pool: JIT compiling void ee1.g(by0, yi2, cl2, int) 11.5; Jit thread pool: Compiling 34.5; Jit thread pool: JIT compiling zr5 jl8.e(bs5, int, rd1, cl2, int, int) 35.3
  FRAME cpu 287.5 ms (wall 287.5) at +3833 ms | Choreographer#doFrame
      cpu  282.1 / wall  282.1 ms  d1  traversal
        cpu  281.9 / wall  281.9 ms  d2  draw
      self CPU by slice (ms): draw 274.8, AndroidOwner:draw 4.6, Compose:onForgotten 1.8, AndroidOwner:measureAndLayout 1.5, Recomposer:animation 1.0, Compose:applyChanges 0.9, TextLayout:initLayout 0.7
  FRAME cpu 259.0 ms (wall 259.0) at +2483 ms | Choreographer#doFrame
      cpu  257.1 / wall  257.1 ms  d1  traversal
        cpu  256.8 / wall  256.8 ms  d2  draw
      self CPU by slice (ms): draw 256.1, Compose:recompose 0.7, AndroidOwner:draw 0.5
  FRAME cpu 175.9 ms (wall 175.9) at +5149 ms | Choreographer#doFrame
      cpu   20.1 / wall   20.1 ms  d1  animation
        cpu   19.4 / wall   19.4 ms  d2  Recomposer:recompose
          cpu   16.5 / wall   16.5 ms  d3  Compose:recompose
      cpu  155.6 / wall  155.6 ms  d1  traversal
        cpu  155.6 / wall  155.6 ms  d2  draw
      self CPU by slice (ms): draw 154.5, Compose:recompose 18.4, AndroidOwner:measureAndLayout 0.8, Recomposer:animation 0.6, Recomposer:recompose 0.5
  FRAME cpu 168.4 ms (wall 168.4) at +4156 ms | Choreographer#doFrame
      cpu    7.0 / wall    7.0 ms  d1  animation
        cpu    6.8 / wall    6.8 ms  d2  Recomposer:recompose
          cpu    6.5 / wall    6.5 ms  d3  Compose:applyChanges
      cpu  160.7 / wall  160.7 ms  d1  traversal
        cpu  160.6 / wall  160.6 ms  d2  draw
      self CPU by slice (ms): draw 160.5, Compose:applyChanges 6.5, Choreographer#doFrame 0.7
SP my-tabs-new: CPU samples by thread — main 22%, RenderThread 69%, other threads 9%
  main: read_hpet 7.4%; _raw_spin_unlock_irq 3.0%; [vdso][+bbf] 0.9%; exit_to_usermode_loop 0.8%; _raw_spin_unlock_irqrestore 0.6%; __softirqentry_text_start 0.4%; artInstanceOfFromCode 0.4%; mt4.a 0.4%; preempt_schedule_irq 0.4%; SkDeque::push_back() 0.2%
  RenderThread: transfer_max_buffers 40.8%; preempt_schedule_irq 7.2%; _raw_spin_unlock_irq 5.7%; [vdso][+bbf] 3.0%; _raw_spin_unlock_irqrestore 1.7%; read_hpet 1.7%; get_user_pages_fast 1.1%; exit_to_usermode_loop 0.6%; queue_work_on 0.6%; (anonymous namespace)::insert_edge_below((anonymous namespace)::Edge*, (anonymous namespace)::Vertex*, (anonym 0.4%
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
## w42b_28 — idle „Моето“ [new]
IDLE my-today [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-reading [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-profile [new]: 0 frames in 8 s without input (no continuous redraw)
## w42b_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1989 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42b_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42b_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42b_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
AT my-wallet [base] swipe start (918,684): View[] > View[] > View[c] > View[] > Button[]
G42 my-wallet [base r1] valid: frames 30, janky 96.7% | total P50/P90/P95/P99 250/550/550/650 ms | GPU P50/P90 -/- | UI thread (last 30) P50/P90/P99 236.4/370.5/574.7 ms, >16.7 90%, >32 90% | main-thread work P50/P90 1.0/5.8 (layout P90 0.1) | RenderThread P50/P90 149.1/280.5 ms | slow UI 15, slow draw 29
G42 my-wallet [base r2] valid: frames 30, janky 93.3% | total P50/P90/P95/P99 200/550/550/700 ms | GPU P50/P90 -/- | UI thread (last 30) P50/P90/P99 239.2/369.3/389.9 ms, >16.7 87%, >32 87% | main-thread work P50/P90 1.1/18.8 (layout P90 0.1) | RenderThread P50/P90 64.2/272.5 ms | slow UI 15, slow draw 28
G42 my-wallet [base r3] valid: frames 19, janky 89.5% | total P50/P90/P95/P99 200/600/650/650 ms | GPU P50/P90 -/- | UI thread (last 19) P50/P90/P99 277.9/357.9/403.9 ms, >16.7 79%, >32 79% | main-thread work P50/P90 0.8/2.9 (layout P90 0.1) | RenderThread P50/P90 139.9/322.0 ms | slow UI 10, slow draw 17
G42 my-wallet [base rp] valid: frames 25, janky 96.0% | total P50/P90/P95/P99 250/550/650/800 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 266.2/433.1/478.5 ms, >16.7 92%, >32 92% | main-thread work P50/P90 3.4/37.6 (layout P90 1.2) | RenderThread P50/P90 137.2/298.1 ms | slow UI 16, slow draw 20
FS my-wallet-base: frames=25 | UI thread as JankStats (vsync→sync done): >32ms 23, >80ms 23, max 479 | total: >32ms 24, >80ms 24, max 862
  FRAME ui=478 total=508 ms at +456 ms flags=0 [delay 29.6 input 0.1 anim 70.3 layout 0.1 draw 144.9 | rt 45.2]
  FRAME ui=474 total=695 ms at +491 ms flags=0 [delay 430.6 input 0.1 anim 2.6 layout 30.3 draw 4.6 | rt 221.1]
  FRAME ui=433 total=862 ms at +50 ms flags=0 [delay 391.1 input 0.8 anim 7.2 layout 0.1 draw 0.1 | rt 429.6]
  FRAME ui=423 total=434 ms at +2704 ms flags=0 [delay 149.9 input 0.1 anim 2.9 layout 0.3 draw 0.3 | rt 10.7]
  FRAME ui=403 total=449 ms at +33 ms flags=0 [delay 6.5 input 0.6 anim 0.2 layout 0.1 draw 0.1 | rt 45.9]
  FRAME ui=335 total=345 ms at +1527 ms flags=0 [delay 103.4 input 0.0 anim 0.8 layout 0.1 draw 0.6 | rt 10.5]
  FRAME ui=318 total=573 ms at +3160 ms flags=0 [delay 275.2 input 0.1 anim 3.0 layout 0.1 draw 2.1 | rt 254.4]
  FRAME ui=298 total=335 ms at +3143 ms flags=0 [delay 4.0 input 0.1 anim 0.7 layout 0.1 draw 0.5 | rt 43.1]
   (atrace 7.1 s, pid 17242, 651 main-thread slices, no thread states; offset assumed 0)
TR my-wallet-base (atrace): doFrame n=27; main-thread CPU per frame: >16ms 20, >32ms 18, >80ms 13, max 433.8 (wall max 434, mostly waiting for the RenderThread: DrawFrame max 430); outside frames: max 1.8 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 433.8 ms (wall 433.8) at +2766 ms | Choreographer#doFrame
      cpu   70.2 / wall   70.2 ms  d1  animation
        cpu   69.8 / wall   69.8 ms  d2  Recomposer:recompose
          cpu   33.2 / wall   33.2 ms  d3  Compose:recompose
          cpu   24.7 / wall   24.7 ms  d3  Compose:applyChanges
      cpu  363.3 / wall  363.3 ms  d1  traversal
        cpu  363.3 / wall  363.3 ms  d2  draw
          cpu  144.9 / wall  144.9 ms  d3  Record View#draw()
            cpu  121.3 / wall  121.3 ms  d4  AndroidOwner:measureAndLayout
              cpu   13.6 / wall   13.6 ms  d5  Compose:applyChanges
            cpu   23.2 / wall   23.2 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 218.4, AndroidOwner:measureAndLayout 61.2, Compose:recompose 38.0, TextStringSimpleNode::measure 29.2, Compose:applyChanges 28.6, AndroidOwner:draw 23.2, FullSuspendCheck 11.8, Compose:onForgotten 10.6
      other app threads meanwhile: Jit thread pool: Compiling 56.1; Jit thread pool: JIT compiling ch2 e21.d(op2, tj2, int, int) 119.0; Jit thread pool: Compiling 51.2; Jit thread pool: JIT compiling void gr5.l(l13, yb2, m74, long, long, tj2, int 51.4; Jit thread pool: Compiling 28.0; Jit thread pool: JIT compiling void yd5.a(rd5, ch2, m74, tj2, int) 33.7
  FRAME cpu 398.3 ms (wall 398.3) at +2320 ms | Choreographer#doFrame
      cpu  397.3 / wall  397.3 ms  d1  traversal
        cpu  397.3 / wall  397.3 ms  d2  draw
      self CPU by slice (ms): draw 397.2
  FRAME cpu 288.2 ms (wall 288.2) at +5427 ms | Choreographer#doFrame
      cpu  287.3 / wall  287.3 ms  d1  traversal
        cpu  287.2 / wall  287.2 ms  d2  draw
      self CPU by slice (ms): draw 286.8
  FRAME cpu 284.4 ms (wall 284.4) at +5130 ms | Choreographer#doFrame
      cpu  276.7 / wall  276.7 ms  d1  traversal
        cpu  275.9 / wall  275.9 ms  d2  draw
      self CPU by slice (ms): draw 275.6, Choreographer#doFrame 4.8, Recomposer:animation 1.1, Recomposer:recompose 0.8, traversal 0.8, animation 0.8
      other app threads meanwhile: Jit thread pool: Compiling 59.4; Jit thread pool: JIT compiling java.lang.String r53.p(z14, tj2) 61.1
  FRAME cpu 262.8 ms (wall 262.8) at +5761 ms | Choreographer#doFrame
      cpu  262.1 / wall  262.1 ms  d1  traversal
        cpu  262.1 / wall  262.1 ms  d2  draw
      self CPU by slice (ms): draw 261.9
SP my-wallet-base: CPU samples by thread — main 17%, RenderThread 69%, other threads 14%
  main: read_hpet 5.5%; _raw_spin_unlock_irq 3.0%; [vdso][+bbf] 1.1%; [vdso][+cf5] 0.5%; _raw_spin_unlock_irqrestore 0.3%; exit_to_usermode_loop 0.3%; __softirqentry_text_start 0.2%; art_quick_alloc_object_resolved_tlab 0.2%; art_quick_read_barrier_mark_reg00 0.2%; ashmem_get_size_region 0.2%
  RenderThread: transfer_max_buffers 48.9%; preempt_schedule_irq 4.8%; _raw_spin_unlock_irq 2.7%; [vdso][+bbf] 1.5%; __softirqentry_text_start 1.3%; put_page 1.3%; read_hpet 1.2%; get_user_pages_fast 0.9%; exit_to_usermode_loop 0.8%; _raw_spin_unlock_irqrestore 0.7%
## w42b_28 — idle „Моето“ [base]
IDLE my-today [base]: 0 frames in 8 s without input (no continuous redraw)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-wallet | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
my-tabs | new | 3/3 | 28 (26–37) | 92 (89–92) | 150 (129–150) | 350 (350–400) | 400 (400–450) | 269 (259–284) | 84 (83–91) | 4.4 (3.3–4.6) | 57 (28–62) | 0.2 (0.1–0.4) | 210 (198–235)
my-carousel | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
my-wallet | base | 3/3 | 30 (19–30) | 93 (89–97) | 200 (200–250) | 550 (550–600) | 650 (650–700) | 369 (358–370) | 87 (79–90) | 1.0 (0.8–1.1) | 5.8 (2.9–19) | 0.1 (0.1–0.1) | 280 (272–322)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42b_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42b_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1509 мс, последен 1432 мс | Пълно показване: медиана 1964 мс, последно 1909 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1509 мс, последен 1432 мс" text="Пълно показване: медиана 1964 мс, последно 1909 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['6004', '7163', '7940', '8115', '8367', '8556', '8677', '14747', '15266', '16177', '16353', '16922', '17120', '17242']): 719 in 124 groups
      18  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      17  E/eglCodecCommon: glUtilsParamSize: unknow param #
      14  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      14  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      14  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
      12  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
      10  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       9  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       9  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       9  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       9  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       9  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       9  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       9  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       9  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       9  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       9  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       9  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       9  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
       9  W/BasicSecureTextField: 	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:#)
       9  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6004', '7163', '7940', '8115', '8367', '8556', '8677', '14747', '15266', '16177', '16353', '16922', '17120', '17242']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 24
   skipped-frames events=24 max=52 total=900
== Davey: 26
   davey events=26 max=1363ms median=854ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42b_36x

```
part w42b_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
## w42b_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3328 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
AT my-wallet [new] swipe start (918,749): View[] > View[] > View[c] > View[] > Button[]
G42 my-wallet [new r1] valid: frames 27, janky 100.0% | total P50/P90/P95/P99 400/550/550/600 ms | GPU P50/P90 4950/4950 | UI thread (last 27) P50/P90/P99 309.7/399.0/538.1 ms, >16.7 96%, >32 93% | main-thread work P50/P90 1.0/4.3 (layout P90 0.0) | RenderThread P50/P90 277.1/334.9 ms | slow UI 15, slow draw 27
G42 my-tabs [new r1] valid: frames 32, janky 100.0% | total P50/P90/P95/P99 350/500/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 31) P50/P90/P99 242.5/396.6/546.8 ms, >16.7 97%, >32 97% | main-thread work P50/P90 3.8/15.6 (layout P90 0.0) | RenderThread P50/P90 218.2/364.0 ms | slow UI 21, slow draw 32
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new r1]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
G42 my-wallet [new r2] valid: frames 29, janky 100.0% | total P50/P90/P95/P99 350/450/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 29) P50/P90/P99 239.3/292.5/332.5 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.9/5.0 (layout P90 0.0) | RenderThread P50/P90 244.6/271.7 ms | slow UI 13, slow draw 29
G42 my-tabs [new r2] valid: frames 32, janky 93.8% | total P50/P90/P95/P99 250/400/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 31) P50/P90/P99 159.9/346.2/399.4 ms, >16.7 87%, >32 84% | main-thread work P50/P90 1.3/12.8 (layout P90 0.0) | RenderThread P50/P90 220.8/289.6 ms | slow UI 13, slow draw 30
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new r2]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
G42 my-wallet [new r3] valid: frames 32, janky 100.0% | total P50/P90/P95/P99 350/450/450/550 ms | GPU P50/P90 4950/4950 | UI thread (last 32) P50/P90/P99 285.4/346.1/378.5 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.9/4.3 (layout P90 0.0) | RenderThread P50/P90 262.0/294.8 ms | slow UI 17, slow draw 32
G42 my-tabs [new r3] valid: frames 32, janky 100.0% | total P50/P90/P95/P99 250/450/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 31) P50/P90/P99 148.4/341.8/560.4 ms, >16.7 90%, >32 90% | main-thread work P50/P90 1.5/7.9 (layout P90 0.0) | RenderThread P50/P90 219.9/305.6 ms | slow UI 15, slow draw 32
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new r3]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
G42 my-wallet [new rp] valid: frames 29, janky 100.0% | total P50/P90/P95/P99 400/450/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 31) P50/P90/P99 278.9/344.5/427.8 ms, >16.7 94%, >32 94% | main-thread work P50/P90 1.0/3.4 (layout P90 0.0) | RenderThread P50/P90 255.0/306.3 ms | slow UI 13, slow draw 29
FS my-wallet-new: frames=31 | UI thread as JankStats (vsync→sync done): >32ms 29, >80ms 29, max 428 | total: >32ms 31, >80ms 31, max 658
  FRAME ui=428 total=526 ms at +283 ms flags=0 [delay 140.1 input 2.3 anim 59.7 layout 0.1 draw 5.9 | rt 98.1]
  FRAME ui=353 total=658 ms at +2250 ms flags=0 [delay 184.6 input 0.0 anim 2.5 layout 0.0 draw 0.8 | rt 305.3]
  FRAME ui=350 total=587 ms at +2617 ms flags=0 [delay 150.9 input 0.0 anim 0.4 layout 0.0 draw 1.6 | rt 237.3]
  FRAME ui=344 total=589 ms at +1333 ms flags=0 [delay 227.2 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 245.0]
  FRAME ui=343 total=613 ms at +4083 ms flags=0 [delay 180.6 input 0.0 anim 0.5 layout 0.0 draw 0.5 | rt 270.4]
  FRAME ui=339 total=564 ms at +2783 ms flags=0 [delay 186.2 input 0.0 anim 0.5 layout 0.0 draw 0.7 | rt 225.0]
  FRAME ui=333 total=571 ms at +3217 ms flags=0 [delay 179.1 input 0.0 anim 0.3 layout 0.0 draw 0.5 | rt 239.8]
  FRAME ui=333 total=624 ms at +2100 ms flags=0 [delay 146.5 input 0.0 anim 32.5 layout 0.0 draw 24.6 | rt 291.5]
   (trace 8.7 s, pid 7456, 921 main-thread slices / 215 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-wallet-new (perfetto): doFrame n=60; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 12.2 (wall max 289, mostly waiting for the RenderThread: DrawFrame max 271); outside frames: max 1.0 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 353/cpu 14, ui 333/cpu 13, ui 428/cpu 9, ui 286/cpu 7, ui 313/cpu 4, ui 350/cpu 3, ui 214/cpu 2, ui 305/cpu 2
SP my-wallet-new: CPU samples by thread — main 0%, RenderThread 93%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 74.2%; internal_get_user_pages_fast 10.3%; preempt_schedule_irq 5.0%; unpin_user_pages 2.2%; mod_node_page_state 1.1%; _raw_spin_unlock_irqrestore 0.5%
G42 my-tabs [new rp] valid: frames 32, janky 96.9% | total P50/P90/P95/P99 200/500/500/550 ms | GPU P50/P90 4950/4950 | UI thread (last 31) P50/P90/P99 146.8/366.3/478.8 ms, >16.7 90%, >32 90% | main-thread work P50/P90 1.6/10.1 (layout P90 0.0) | RenderThread P50/P90 213.8/295.3 ms | slow UI 15, slow draw 31
FS my-tabs-new: frames=31 | UI thread as JankStats (vsync→sync done): >32ms 28, >80ms 28, max 479 | total: >32ms 31, >80ms 31, max 764
  FRAME ui=479 total=728 ms at +433 ms flags=0 [delay 286.0 input 0.0 anim 0.4 layout 0.0 draw 0.3 | rt 249.7]
  FRAME ui=469 total=764 ms at +250 ms flags=0 [delay 169.4 input 0.0 anim 0.7 layout 0.0 draw 0.5 | rt 295.3]
  FRAME ui=372 total=554 ms at +2967 ms flags=0 [delay 116.0 input 0.0 anim 1.4 layout 0.0 draw 30.0 | rt 189.1]
  FRAME ui=366 total=537 ms at +2100 ms flags=0 [delay 189.1 input 0.0 anim 0.4 layout 0.0 draw 0.8 | rt 171.1]
  FRAME ui=338 total=554 ms at +1950 ms flags=0 [delay 135.1 input 0.0 anim 0.7 layout 0.0 draw 0.5 | rt 216.5]
  FRAME ui=304 total=504 ms at +3083 ms flags=0 [delay 293.7 input 0.0 anim 6.8 layout 0.0 draw 1.9 | rt 199.8]
  FRAME ui=285 total=741 ms at +133 ms flags=0 [delay 113.0 input 0.0 anim 5.7 layout 0.0 draw 1.4 | rt 455.8]
  FRAME ui=263 total=369 ms at +1500 ms flags=0 [delay 0.8 input 0.0 anim 1.9 layout 0.0 draw 11.6 | rt 106.5]
   (trace 9.7 s, pid 7456, 1291 main-thread slices / 170 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-tabs-new (perfetto): doFrame n=55; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 11.5 (wall max 299, mostly waiting for the RenderThread: DrawFrame max 300); outside frames: max 1.9 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 304/cpu 15, ui 372/cpu 12, ui 105/cpu 10, ui 191/cpu 6, ui 263/cpu 5, ui 469/cpu 5, ui 285/cpu 4, ui 129/cpu 4
SP my-tabs-new: CPU samples by thread — main 0%, RenderThread 92%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 75.8%; internal_get_user_pages_fast 9.1%; preempt_schedule_irq 3.9%; unpin_user_pages 2.4%; mod_node_page_state 0.9%
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []) (attempt 1)
G42 my-carousel [new rp]: INVALID — set-up: no carousel row on screen (header []) (attempt 2)
## w42b_36x — idle „Моето“ [new]
IDLE my-today [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-reading [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE my-profile [new]: 0 frames in 8 s without input (no continuous redraw)
## w42b_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2920 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42b_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42b_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42b_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
AT my-wallet [base] swipe start (918,749): View[] > View[] > View[c] > View[] > Button[]
G42 my-wallet [base r1] valid: frames 21, janky 100.0% | total P50/P90/P95/P99 350/600/600/650 ms | GPU P50/P90 4950/4950 | UI thread (last 21) P50/P90/P99 277.0/426.2/547.1 ms, >16.7 81%, >32 81% | main-thread work P50/P90 0.8/1.1 (layout P90 0.0) | RenderThread P50/P90 262.5/393.9 ms | slow UI 8, slow draw 21
G42 my-wallet [base r2] valid: frames 23, janky 100.0% | total P50/P90/P95/P99 450/550/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 23) P50/P90/P99 315.6/435.3/467.6 ms, >16.7 91%, >32 91% | main-thread work P50/P90 1.1/5.7 (layout P90 0.0) | RenderThread P50/P90 323.7/374.7 ms | slow UI 13, slow draw 23
G42 my-wallet [base r3] valid: frames 25, janky 100.0% | total P50/P90/P95/P99 400/550/550/700 ms | GPU P50/P90 4950/4950 | UI thread (last 25) P50/P90/P99 293.1/408.9/568.6 ms, >16.7 92%, >32 92% | main-thread work P50/P90 1.3/3.9 (layout P90 0.0) | RenderThread P50/P90 285.5/360.8 ms | slow UI 12, slow draw 25
G42 my-wallet [base rp] valid: frames 22, janky 95.5% | total P50/P90/P95/P99 450/600/600/700 ms | GPU P50/P90 4950/4950 | UI thread (last 22) P50/P90/P99 315.3/442.4/536.6 ms, >16.7 91%, >32 91% | main-thread work P50/P90 1.3/3.7 (layout P90 0.0) | RenderThread P50/P90 285.7/400.4 ms | slow UI 15, slow draw 21
FS my-wallet-base: frames=22 | UI thread as JankStats (vsync→sync done): >32ms 20, >80ms 20, max 537 | total: >32ms 22, >80ms 22, max 842
  FRAME ui=537 total=821 ms at +1217 ms flags=0 [delay 196.2 input 0.0 anim 0.4 layout 0.0 draw 0.9 | rt 284.3]
  FRAME ui=510 total=721 ms at +2083 ms flags=0 [delay 196.0 input 1.8 anim 19.8 layout 0.0 draw 3.0 | rt 210.9]
  FRAME ui=442 total=625 ms at +2850 ms flags=0 [delay 165.1 input 0.0 anim 0.3 layout 0.0 draw 1.6 | rt 182.8]
  FRAME ui=427 total=812 ms at +1850 ms flags=0 [delay 229.0 input 0.0 anim 0.8 layout 0.0 draw 2.8 | rt 386.1]
  FRAME ui=425 total=842 ms at +983 ms flags=0 [delay 228.7 input 0.0 anim 0.8 layout 0.0 draw 1.7 | rt 416.7]
  FRAME ui=425 total=675 ms at +2283 ms flags=0 [delay 315.9 input 0.0 anim 0.3 layout 0.0 draw 0.5 | rt 250.1]
  FRAME ui=419 total=819 ms at +1417 ms flags=0 [delay 341.5 input 0.0 anim 2.6 layout 0.0 draw 0.6 | rt 400.4]
  FRAME ui=388 total=642 ms at +317 ms flags=0 [delay 204.7 input 0.0 anim 20.7 layout 0.0 draw 34.7 | rt 254.9]
   (trace 8.3 s, pid 14671, 982 main-thread slices / 168 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-wallet-base (perfetto): doFrame n=42; main-thread CPU per frame: >16ms 2, >32ms 0, >80ms 0, max 25.3 (wall max 345, mostly waiting for the RenderThread: DrawFrame max 345); outside frames: max 3.2 ms CPU
  FRAME cpu 25.3 ms (wall 236.2) at +3978 ms | Choreographer#doFrame 140314
      main thread states (ms): S 131.7 R 74.1 Running 25.3 R+ 5.1
      cpu   25.2 / wall  236.1 ms  d1  Choreographer#doFrame - resynced to 140322 in 28,8ms
        cpu    6.9 / wall   20.7 ms  d2  animation
          cpu    6.5 / wall   19.8 ms  d3  Recomposer:recompose
            cpu    4.2 / wall    8.3 ms  d4  Compose:recompose
            cpu    1.3 / wall    1.3 ms  d4  Compose:applyChanges
        cpu   18.3 / wall  215.4 ms  d2  traversal
          cpu   18.1 / wall  215.1 ms  d3  draw-VRI[MainActivity]
            cpu   18.1 / wall   34.7 ms  d4  Record View#draw()
              cpu   14.7 / wall   27.4 ms  d5  AndroidOwner:measureAndLayout
              cpu    3.2 / wall    7.2 ms  d5  AndroidOwner:draw
      self CPU by slice (ms): AndroidOwner:measureAndLayout 8.4, Compose:recompose 6.7, AndroidOwner:draw 3.2, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.2
      other app threads meanwhile: Jit thread pool: JIT compiling void b23.a(ne0, m74, float, boolean, boolean,  36.9; Jit thread pool: Compiling baseline 36.7; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 148.8; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 137.2
  FRAME cpu 25.2 ms (wall 236.1) at +3978 ms | Choreographer#doFrame - resynced to 140322 in 28,8ms | inside: Choreographer#doFrame 140314
      main thread states (ms): S 131.7 R 74.1 Running 25.2 R+ 5.0
      cpu    6.9 / wall   20.7 ms  d1  animation
        cpu    6.5 / wall   19.8 ms  d2  Recomposer:recompose
          cpu    4.2 / wall    8.3 ms  d3  Compose:recompose
          cpu    1.3 / wall    1.3 ms  d3  Compose:applyChanges
      cpu   18.3 / wall  215.4 ms  d1  traversal
        cpu   18.1 / wall  215.1 ms  d2  draw-VRI[MainActivity]
          cpu   18.1 / wall   34.7 ms  d3  Record View#draw()
            cpu   14.7 / wall   27.4 ms  d4  AndroidOwner:measureAndLayout
            cpu    3.2 / wall    7.2 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): AndroidOwner:measureAndLayout 8.4, Compose:recompose 6.7, AndroidOwner:draw 3.2, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.2
      other app threads meanwhile: Jit thread pool: JIT compiling void b23.a(ne0, m74, float, boolean, boolean,  36.9; Jit thread pool: Compiling baseline 36.7; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 148.8; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 137.2
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 315/cpu 26, ui 388/cpu 26, ui 510/cpu 10, ui 425/cpu 10, ui 361/cpu 7, ui 203/cpu 3, ui 425/cpu 3, ui 442/cpu 2
SP my-wallet-base: CPU samples by thread — main 0%, RenderThread 94%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 75.7%; internal_get_user_pages_fast 10.3%; preempt_schedule_irq 4.4%; unpin_user_pages 2.8%; mod_node_page_state 1.0%
## w42b_36x — idle „Моето“ [base]
IDLE my-today [base]: 0 frames in 8 s without input (no continuous redraw)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-wallet | new | 3/3 | 29 (27–32) | 100 (100–100) | 350 (350–400) | 450 (450–550) | 550 (500–600) | 346 (292–399) | 93 (88–96) | 0.9 (0.9–1.0) | 4.3 (4.3–5.0) | 0.0 (0.0–0.0) | 295 (272–335)
my-tabs | new | 3/3 | 32 (32–32) | 100 (94–100) | 250 (250–350) | 450 (400–500) | 500 (500–550) | 346 (342–397) | 90 (87–97) | 1.5 (1.3–3.8) | 13 (7.9–16) | 0.0 (0.0–0.0) | 306 (290–364)
my-carousel | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
my-wallet | base | 3/3 | 23 (21–25) | 100 (100–100) | 400 (350–450) | 550 (550–600) | 650 (600–700) | 426 (409–435) | 91 (81–92) | 1.1 (0.8–1.3) | 3.9 (1.1–5.7) | 0.0 (0.0–0.0) | 375 (361–394)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42b_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42b_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1725 мс, последен 1847 мс | Пълно показване: медиана 2008 мс, последно 1920 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1725 мс, последен 1847 мс" text="Пълно показване: медиана 2008 мс, последно 1920 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4637', '6213', '6400', '6835', '7061', '7283', '7456', '12717', '13560', '13746', '14296', '14509', '14671']): 1468 in 170 groups
     280  W/Codec2Client: query -- param skipped: index = #.
     196  W/ColorUtils: expected specified color aspects (#:#:#:#)
      85  W/HWUI: Image decoding logging dropped!
      70  E/MediaCodec: Media Quality Service not found.
      70  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      70  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      26  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      23  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      14  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      14  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      13  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      13  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  W/HWUI: Unknown dataspace #
      13  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       8  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       7  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4637', '6213', '6400', '6835', '7061', '7283', '7456', '12717', '13560', '13746', '14296', '14509', '14671']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 11
   skipped-frames events=11 max=94 total=495
== Davey: 57
   davey events=57 max=1741ms median=831ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42c_28

```
part w42c_28; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
## w42c_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1972 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [new r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 12, janky 91.7% | total P50/P90/P95/P99 250/450/500/500 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 234.4/386.0/458.7 ms, >16.7 91%, >32 82% | main-thread work P50/P90 2.9/11.9 (layout P90 0.1) | RenderThread P50/P90 123.4/245.8 ms | slow UI 4, slow draw 10
G42 card-open [new r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 13, janky 92.3% | total P50/P90/P95/P99 150/400/450/450 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 219.8/293.2/445.9 ms, >16.7 83%, >32 83% | main-thread work P50/P90 3.7/12.7 (layout P90 0.1) | RenderThread P50/P90 192.2/220.3 ms | slow UI 6, slow draw 11
G42 member-open [new r1] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 200/550/650/650 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 220.2/377.7/379.0 ms, >16.7 83%, >32 83% | main-thread work P50/P90 5.5/55.0 (layout P90 0.1) | RenderThread P50/P90 184.8/287.3 ms | slow UI 9, slow draw 11
G42 card-open [new r2] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 14, janky 92.9% | total P50/P90/P95/P99 150/450/500/500 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 230.9/289.6/302.4 ms, >16.7 92%, >32 85% | main-thread work P50/P90 4.8/22.8 (layout P90 1.1) | RenderThread P50/P90 42.0/254.4 ms | slow UI 5, slow draw 13
G42 card-open [new r2] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 14, janky 92.9% | total P50/P90/P95/P99 150/450/500/500 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 225.3/300.0/306.3 ms, >16.7 92%, >32 85% | main-thread work P50/P90 2.9/25.5 (layout P90 1.6) | RenderThread P50/P90 46.6/242.7 ms | slow UI 8, slow draw 12
G42 member-open [new r2] valid: frames 12, janky 91.7% | total P50/P90/P95/P99 150/500/600/600 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 222.0/344.1/347.5 ms, >16.7 82%, >32 82% | main-thread work P50/P90 5.3/25.8 (layout P90 0.4) | RenderThread P50/P90 40.7/193.4 ms | slow UI 8, slow draw 11
G42 card-open [new r3]: INVALID — set-up: no reader card (attempt 1)
G42 card-open [new r3] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 13, janky 92.3% | total P50/P90/P95/P99 129/450/500/500 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 236.7/276.5/337.0 ms, >16.7 92%, >32 92% | main-thread work P50/P90 4.8/37.0 (layout P90 1.0) | RenderThread P50/P90 113.2/242.8 ms | slow UI 9, slow draw 12
G42 member-open [new r3] valid: frames 12, janky 91.7% | total P50/P90/P95/P99 150/500/600/600 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 206.2/387.2/387.5 ms, >16.7 82%, >32 82% | main-thread work P50/P90 3.6/15.7 (layout P90 0.3) | RenderThread P50/P90 37.7/201.1 ms | slow UI 7, slow draw 11
G42 card-open [new rp]: INVALID — set-up: no reader card (attempt 1)
G42 card-open [new rp] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 14, janky 92.9% | total P50/P90/P95/P99 200/450/550/550 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 230.4/304.3/312.4 ms, >16.7 92%, >32 92% | main-thread work P50/P90 8.4/43.7 (layout P90 0.7) | RenderThread P50/P90 54.0/257.7 ms | slow UI 10, slow draw 13
FS card-open-new: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 12, >80ms 12, max 312 | total: >32ms 12, >80ms 12, max 577
  FRAME ui=312 total=335 ms at +551 ms flags=0 [delay 29.1 input 0.1 anim 0.5 layout 0.7 draw 0.9 | rt 31.7]
  FRAME ui=304 total=577 ms at +277 ms flags=0 [delay 253.9 input 0.1 anim 38.2 layout 0.1 draw 4.1 | rt 275.8]
  FRAME ui=294 total=502 ms at +593 ms flags=0 [delay 261.5 input 0.1 anim 0.6 layout 4.1 draw 3.6 | rt 207.7]
  FRAME ui=272 total=321 ms at +256 ms flags=0 [delay 12.3 input 0.1 anim 12.5 layout 0.1 draw 8.5 | rt 51.3]
  FRAME ui=240 total=432 ms at +910 ms flags=0 [delay 210.5 input 0.1 anim 1.2 layout 0.1 draw 13.5 | rt 192.1]
  FRAME ui=234 total=492 ms at +33 ms flags=0 [delay 196.3 input 0.1 anim 4.6 layout 0.1 draw 24.7 | rt 257.7]
  FRAME ui=230 total=282 ms at +868 ms flags=0 [delay 20.6 input 0.1 anim 68.8 layout 0.1 draw 1.8 | rt 54.0]
  FRAME ui=219 total=403 ms at +1185 ms flags=0 [delay 162.2 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 189.2]
   (atrace 7.4 s, pid 8516, 674 main-thread slices, no thread states; offset assumed 0)
TR card-open-new (atrace): doFrame n=157; main-thread CPU per frame: >16ms 12, >32ms 11, >80ms 6, max 274.4 (wall max 274, mostly waiting for the RenderThread: DrawFrame max 276); outside frames: max 1.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 274.4 ms (wall 274.4) at +3226 ms | Choreographer#doFrame
      cpu  273.8 / wall  273.8 ms  d1  traversal
        cpu  273.7 / wall  273.7 ms  d2  draw
      self CPU by slice (ms): draw 272.9, AndroidOwner:measureAndLayout 0.5
  FRAME cpu 261.4 ms (wall 261.4) at +2914 ms | Choreographer#doFrame
      cpu   12.5 / wall   12.5 ms  d1  animation
        cpu   11.9 / wall   11.9 ms  d2  Recomposer:recompose
          cpu    9.9 / wall    9.9 ms  d3  Compose:recompose
      cpu  248.7 / wall  248.7 ms  d1  traversal
        cpu  248.1 / wall  248.1 ms  d2  draw
          cpu    8.4 / wall    8.4 ms  d3  Record View#draw()
      self CPU by slice (ms): draw 239.7, Compose:recompose 10.3, AndroidOwner:measureAndLayout 7.7, Recomposer:recompose 0.8, Compose:applyChanges 0.7, AndroidOwner:draw 0.6, traversal 0.6
      other app threads meanwhile: Jit thread pool: Compiling 24.7; Jit thread pool: JIT compiling void zf3.c(long) 34.3
  FRAME cpu 208.4 ms (wall 208.4) at +3535 ms | Choreographer#doFrame
      cpu   68.8 / wall   68.8 ms  d1  animation
        cpu   68.7 / wall   68.7 ms  d2  Recomposer:recompose
          cpu    9.7 / wall    9.7 ms  d3  Compose:applyChanges
          cpu   57.3 / wall   57.3 ms  d3  Compose:onForgotten
            cpu   42.1 / wall   42.1 ms  d4  Compose:onForgotten
              cpu   11.7 / wall   11.7 ms  d5  Compose:onForgotten
      cpu  139.4 / wall  139.4 ms  d1  traversal
        cpu  139.3 / wall  139.3 ms  d2  draw
      self CPU by slice (ms): draw 137.9, Compose:onForgotten 53.4, Compose:applyChanges 9.8, Compose:Composer.dispose 3.9, Compose:recompose 1.1, AndroidOwner:measureAndLayout 0.9
  FRAME cpu 201.9 ms (wall 201.9) at +2673 ms | Choreographer#doFrame
      cpu   25.0 / wall   25.0 ms  d1  animation
        cpu   24.4 / wall   24.4 ms  d2  Recomposer:recompose
          cpu    8.4 / wall    8.4 ms  d3  Compose:recompose
          cpu   13.1 / wall   13.1 ms  d3  Compose:applyChanges
      cpu  175.6 / wall  175.6 ms  d1  traversal
        cpu  175.0 / wall  175.0 ms  d2  draw
          cpu   17.9 / wall   17.9 ms  d3  Record View#draw()
            cpu   13.8 / wall   13.8 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): draw 157.1, Compose:applyChanges 14.6, Compose:recompose 12.4, AndroidOwner:measureAndLayout 5.5, AndroidOwner:draw 3.4, TextStringSimpleNode::measure 2.1, Recomposer:recompose 2.1, Choreographer#doFrame 1.3
      other app threads meanwhile: Jit thread pool: Compiling 50.8; Jit thread pool: JIT compiling void rg3.c(java.lang.String, ni2, dj2, f35, ja 56.0; Jit thread pool: Compiling 9.8; Jit thread pool: JIT compiling void d20.<init>(j35, int, java.lang.Object, by 9.9
  FRAME cpu 185.8 ms (wall 185.8) at +4071 ms | Choreographer#doFrame
      cpu  182.0 / wall  182.0 ms  d1  traversal
        cpu  181.9 / wall  181.9 ms  d2  draw
      self CPU by slice (ms): draw 181.8, Recomposer:animation 3.5
SP card-open-new: CPU samples by thread — main 28%, RenderThread 63%, other threads 9%
  main: read_hpet 6.6%; _raw_spin_unlock_irq 4.6%; [vdso][+bbf] 3.8%; _raw_spin_unlock_irqrestore 1.8%; mutex_spin_on_owner.isra.5 0.8%; __softirqentry_text_start 0.5%; art::CodeInfo::GetStackMapForNativePcOffset(unsigned int, art::CodeInfoEncoding const&) const 0.5%; preempt_schedule_irq 0.5%; ..B1.2 0.3%; [vdso][+cf5] 0.3%
  RenderThread: transfer_max_buffers 42.6%; preempt_schedule_irq 8.4%; _raw_spin_unlock_irq 4.1%; get_user_pages_fast 1.5%; __softirqentry_text_start 1.3%; put_page 1.0%; [vdso][+bbf] 0.8%; read_hpet 0.8%; GrResourceCache::notifyCntReachedZero(GrGpuResource*, unsigned int) 0.3%; SkArenaAlloc::~SkArenaAlloc() 0.3%
G42 member-open [new rp] valid: frames 9, janky 100.0% | total P50/P90/P95/P99 300/500/500/500 ms | GPU P50/P90 -/- | UI thread (last 8) P50/P90/P99 225.5/367.7/371.1 ms, >16.7 88%, >32 88% | main-thread work P50/P90 26.4/39.1 (layout P90 0.1) | RenderThread P50/P90 151.4/200.1 ms | slow UI 8, slow draw 8
FS member-open-new: frames=8 | UI thread as JankStats (vsync→sync done): >32ms 7, >80ms 7, max 371 | total: >32ms 7, >80ms 7, max 513
  FRAME ui=371 total=413 ms at +402 ms flags=0 [delay 235.7 input 0.1 anim 17.4 layout 0.1 draw 8.8 | rt 42.8]
  FRAME ui=368 total=513 ms at +32 ms flags=0 [delay 316.7 input 0.1 anim 6.2 layout 0.1 draw 32.7 | rt 151.4]
  FRAME ui=346 total=374 ms at +15 ms flags=0 [delay 0.7 input 0.1 anim 3.8 layout 0.1 draw 268.1 | rt 44.5]
  FRAME ui=226 total=412 ms at +860 ms flags=0 [delay 204.8 input 0.1 anim 0.4 layout 0.1 draw 0.7 | rt 194.6]
  FRAME ui=198 total=250 ms at +823 ms flags=0 [delay 29.2 input 1.8 anim 1.0 layout 0.1 draw 0.4 | rt 52.1]
  FRAME ui=182 total=406 ms at +366 ms flags=0 [delay 29.1 input 0.1 anim 36.9 layout 0.1 draw 1.1 | rt 225.8]
  FRAME ui=163 total=362 ms at +659 ms flags=0 [delay 160.1 input 0.1 anim 1.0 layout 0.1 draw 0.5 | rt 200.1]
   (atrace 7.0 s, pid 8516, 318 main-thread slices, no thread states; offset assumed 0)
TR member-open-new (atrace): doFrame n=14; main-thread CPU per frame: >16ms 6, >32ms 5, >80ms 4, max 331.6 (wall max 332, mostly waiting for the RenderThread: DrawFrame max 227); outside frames: max 6.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 331.6 ms (wall 331.6) at +2804 ms | Choreographer#doFrame
      cpu  327.5 / wall  327.5 ms  d1  traversal
        cpu  327.2 / wall  327.2 ms  d2  draw
          cpu  268.0 / wall  268.0 ms  d3  Record View#draw()
            cpu  252.9 / wall  252.9 ms  d4  AndroidOwner:measureAndLayout
              cpu   68.7 / wall   68.7 ms  d5  Compose:recompose
                cpu   10.9 / wall   10.9 ms  d6  Lock contention on a monitor lock (owner tid: 8534)
              cpu   11.9 / wall   11.9 ms  d5  Compose:applyChanges
              cpu   93.6 / wall   93.6 ms  d5  FullSuspendCheck
              cpu   37.4 / wall   37.4 ms  d5  TextStringSimpleNode::measure
                cpu   21.4 / wall   21.4 ms  d6  TextLayout:initLayout
            cpu   14.8 / wall   14.8 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): FullSuspendCheck 93.6, Compose:recompose 60.8, draw 59.2, AndroidOwner:measureAndLayout 31.3, TextStringSimpleNode::measure 23.4, TextLayout:initLayout 22.5, AndroidOwner:draw 14.8, Compose:applyChanges 12.6
      other app threads meanwhile: HeapTaskDaemon: Lock contention on Region lock (owner tid: 8534) 20.9; HeapTaskDaemon: Background concurrent copying GC 545.9; Jit thread pool: Compiling 270.6; Jit thread pool: JIT compiling java.lang.Object tg4.invoke(java.lang.Object,  270.7; Jit thread pool: Compiling 6.0; Jit thread pool: JIT compiling void zn8.c(wu1, float, b94, boolean, cl2, int) 6.8
  FRAME cpu 197.6 ms (wall 197.6) at +3406 ms | Choreographer#doFrame
      cpu   17.4 / wall   17.4 ms  d1  animation
        cpu   16.9 / wall   16.9 ms  d2  Recomposer:recompose
          cpu   15.1 / wall   15.1 ms  d3  Compose:applyChanges
      cpu  159.8 / wall  159.8 ms  d1  traversal
        cpu  159.7 / wall  159.7 ms  d2  draw
          cpu    8.8 / wall    8.8 ms  d3  Record View#draw()
            cpu    6.0 / wall    6.0 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): draw 151.0, Choreographer#doFrame 20.4, Compose:applyChanges 15.2, AndroidOwner:measureAndLayout 5.7, AndroidOwner:draw 2.7, Compose:recompose 1.0, Recomposer:recompose 0.7
      other app threads meanwhile: HeapTaskDaemon: Background concurrent copying GC 545.9; Jit thread pool: Compiling 90.9; Jit thread pool: JIT compiling sm5 fe6.f(gd6) 91.1; Jit thread pool: Compiling 9.2; Jit thread pool: JIT compiling boolean z84.i(yi2) 9.4
  FRAME cpu 193.0 ms (wall 193.0) at +3639 ms | Choreographer#doFrame
      cpu  167.7 / wall  167.7 ms  d1  traversal
        cpu  167.0 / wall  167.0 ms  d2  draw
      self CPU by slice (ms): draw 166.7, Choreographer#doFrame 23.5, input 0.9, Recomposer:animation 0.8, traversal 0.7
      other app threads meanwhile: Jit thread pool: Compiling 52.6; Jit thread pool: JIT compiling java.time.LocalTime java.time.LocalTime.of(int 52.8
  FRAME cpu 151.7 ms (wall 151.7) at +3183 ms | Choreographer#doFrame
      cpu   36.8 / wall   36.8 ms  d1  animation
        cpu   36.6 / wall   36.6 ms  d2  Recomposer:recompose
          cpu   10.2 / wall   10.2 ms  d3  Compose:recompose
          cpu    7.7 / wall    7.7 ms  d3  Compose:onForgotten
      cpu  114.6 / wall  114.6 ms  d1  traversal
        cpu  114.5 / wall  114.5 ms  d2  draw
      self CPU by slice (ms): draw 113.4, Recomposer:recompose 16.7, Compose:recompose 10.4, Compose:onForgotten 7.6, Compose:applyChanges 1.6, AndroidOwner:measureAndLayout 0.6
      other app threads meanwhile: HeapTaskDaemon: Background concurrent copying GC 545.9; Jit thread pool: JIT compiling java.lang.String zn8.o(wu1, java.lang.String,  90.0; Jit thread pool: Compiling 54.4; Jit thread pool: JIT compiling void go8.e(w44, yi2, b94, cl2, int) 65.6; Jit thread pool: JIT compiling void go8.a(java.lang.String, java.lang.String, 4.6
  FRAME cpu 45.3 ms (wall 45.3) at +3136 ms | Choreographer#doFrame
      cpu    6.1 / wall    6.1 ms  d1  animation
        cpu    4.9 / wall    4.9 ms  d2  Recomposer:recompose
          cpu    2.5 / wall    2.5 ms  d3  Compose:recompose
      cpu   38.9 / wall   38.9 ms  d1  traversal
        cpu   38.9 / wall   38.9 ms  d2  draw
          cpu   32.7 / wall   32.7 ms  d3  Record View#draw()
            cpu    5.0 / wall    5.0 ms  d4  AndroidOwner:measureAndLayout
            cpu    9.9 / wall    9.9 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Record View#draw() 17.8, AndroidOwner:draw 9.9, draw 6.2, Compose:recompose 3.4, AndroidOwner:measureAndLayout 2.6, TextStringSimpleNode::measure 1.7, Recomposer:animation 0.9, Compose:applyChanges 0.8
      other app threads meanwhile: HeapTaskDaemon: Background concurrent copying GC 545.9; Jit thread pool: Compiling 17.7; Jit thread pool: JIT compiling java.lang.String kj8.g(double, java.lang.Strin 18.3; Jit thread pool: Compiling 8.6; Jit thread pool: JIT compiling java.lang.String zn8.o(wu1, java.lang.String,  90.0
SP member-open-new: CPU samples by thread — main 32%, RenderThread 43%, other threads 26%
  main: _raw_spin_unlock_irq 8.6%; read_hpet 4.9%; preempt_schedule_irq 2.0%; [vdso][+bbf] 1.7%; _raw_spin_unlock_irqrestore 1.1%; exit_to_usermode_loop 1.1%; csd_lock_wait 0.9%; cg7.<init> 0.6%; lm6.d 0.6%; mm6.s 0.6%
  RenderThread: transfer_max_buffers 25.5%; preempt_schedule_irq 8.3%; _raw_spin_unlock_irq 2.3%; read_hpet 1.1%; [vdso][+bbf] 0.9%; exit_to_usermode_loop 0.9%; _raw_spin_unlock_irqrestore 0.6%; android::uirenderer::skiapipeline::RenderNodeDrawable::forceDraw(SkCanvas*) 0.6%; GLClientState::setVertexAttribBinding(int, int) 0.3%; SkPathRef::Editor::Editor(sk_sp<SkPathRef>*, int, int) 0.3%
## w42c_28 — idle card screens [new] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [new]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
IDLE card-screen-after-17s [new]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen-after-17s [new]: 0 frames in 8 s without input (no continuous redraw)
## w42c_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2563 ms
LOGIN v1: NOT signed in: 
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42c_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [base r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 14, janky 92.9% | total P50/P90/P95/P99 200/400/400/400 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 217.9/309.1/320.6 ms, >16.7 85%, >32 85% | main-thread work P50/P90 3.0/12.5 (layout P90 1.3) | RenderThread P50/P90 157.3/209.9 ms | slow UI 8, slow draw 11
G42 card-open [base r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 14, janky 92.9% | total P50/P90/P95/P99 200/450/500/500 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 220.9/277.5/320.5 ms, >16.7 92%, >32 92% | main-thread work P50/P90 2.4/47.7 (layout P90 0.1) | RenderThread P50/P90 39.6/258.0 ms | slow UI 6, slow draw 12
G42 member-open [base r1] valid: frames 13, janky 92.3% | total P50/P90/P95/P99 150/400/500/500 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 203.6/341.8/464.4 ms, >16.7 92%, >32 83% | main-thread work P50/P90 4.6/7.1 (layout P90 3.0) | RenderThread P50/P90 168.5/203.2 ms | slow UI 7, slow draw 12
G42 card-open [base r2]: INVALID — set-up: no reader card (attempt 1)
G42 card-open [base r2] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 14, janky 92.9% | total P50/P90/P95/P99 150/450/500/500 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 225.0/301.8/303.2 ms, >16.7 92%, >32 92% | main-thread work P50/P90 3.5/10.6 (layout P90 0.2) | RenderThread P50/P90 40.5/259.4 ms | slow UI 7, slow draw 12
G42 member-open [base r2] valid: frames 13, janky 92.3% | total P50/P90/P95/P99 200/400/450/450 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 221.3/338.5/410.4 ms, >16.7 92%, >32 83% | main-thread work P50/P90 5.3/18.3 (layout P90 0.1) | RenderThread P50/P90 129.9/196.8 ms | slow UI 7, slow draw 12
G42 card-open [base r3] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 12, janky 100.0% | total P50/P90/P95/P99 150/600/750/750 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 229.7/466.3/468.2 ms, >16.7 83%, >32 83% | main-thread work P50/P90 2.8/16.0 (layout P90 0.1) | RenderThread P50/P90 112.5/303.7 ms | slow UI 6, slow draw 11
G42 card-open [base r3] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 13, janky 92.3% | total P50/P90/P95/P99 200/450/500/500 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 232.5/295.7/301.7 ms, >16.7 92%, >32 83% | main-thread work P50/P90 3.9/22.4 (layout P90 0.1) | RenderThread P50/P90 133.1/261.7 ms | slow UI 9, slow draw 12
G42 member-open [base r3] valid: frames 14, janky 92.9% | total P50/P90/P95/P99 250/450/550/550 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 221.6/335.7/560.3 ms, >16.7 83%, >32 83% | main-thread work P50/P90 2.3/23.5 (layout P90 0.1) | RenderThread P50/P90 50.6/196.2 ms | slow UI 8, slow draw 13
G42 card-open [base rp]: INVALID — set-up: no reader card (attempt 1)
G42 card-open [base rp] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 13, janky 92.3% | total P50/P90/P95/P99 150/500/500/500 ms | GPU P50/P90 -/- | UI thread (last 12) P50/P90/P99 255.3/303.5/376.7 ms, >16.7 83%, >32 83% | main-thread work P50/P90 14.3/31.0 (layout P90 0.2) | RenderThread P50/P90 116.6/261.6 ms | slow UI 9, slow draw 12
FS card-open-base: frames=12 | UI thread as JankStats (vsync→sync done): >32ms 10, >80ms 10, max 377 | total: >32ms 11, >80ms 11, max 559
  FRAME ui=377 total=413 ms at +619 ms flags=0 [delay 257.3 input 0.1 anim 0.5 layout 0.1 draw 1.0 | rt 36.6]
  FRAME ui=304 total=344 ms at +260 ms flags=0 [delay 31.9 input 5.4 anim 20.5 layout 0.7 draw 4.4 | rt 41.1]
  FRAME ui=298 total=559 ms at +311 ms flags=0 [delay 256.1 input 0.5 anim 17.6 layout 0.1 draw 8.2 | rt 261.6]
  FRAME ui=271 total=386 ms at +601 ms flags=0 [delay 8.1 input 0.1 anim 1.0 layout 0.2 draw 5.8 | rt 116.6]
  FRAME ui=256 total=297 ms at +1267 ms flags=0 [delay 23.9 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 44.8]
  FRAME ui=255 total=524 ms at +33 ms flags=0 [delay 209.4 input 0.1 anim 16.9 layout 0.1 draw 12.1 | rt 268.8]
  FRAME ui=246 total=270 ms at +17 ms flags=0 [delay 13.2 input 0.1 anim 22.9 layout 0.1 draw 77.9 | rt 45.4]
  FRAME ui=221 total=260 ms at +1028 ms flags=0 [delay 20.1 input 0.1 anim 12.5 layout 0.1 draw 1.6 | rt 40.2]
   (atrace 6.5 s, pid 14473, 755 main-thread slices, no thread states; offset assumed 0)
TR card-open-base (atrace): doFrame n=184; main-thread CPU per frame: >16ms 10, >32ms 8, >80ms 6, max 274.3 (wall max 274, mostly waiting for the RenderThread: DrawFrame max 270); outside frames: max 6.4 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 274.3 ms (wall 274.3) at +2158 ms | Choreographer#doFrame
      cpu   19.9 / wall   19.9 ms  d1  animation
        cpu   14.0 / wall   14.0 ms  d2  Recomposer:recompose
      cpu  247.7 / wall  247.7 ms  d1  traversal
        cpu  247.7 / wall  247.7 ms  d2  draw
      self CPU by slice (ms): draw 243.3, Recomposer:recompose 12.3, Recomposer:animation 4.7, input 4.6, AndroidOwner:measureAndLayout 3.8, Choreographer#doFrame 2.1, Compose:recompose 1.4, animation 1.2
      other app threads meanwhile: Jit thread pool: Compiling 5.4; Jit thread pool: JIT compiling boolean o95.equals(java.lang.Object) 11.8; Jit thread pool: Compiling 5.0; Jit thread pool: JIT compiling java.lang.String vk8.h(m20, tj2) 11.1
  FRAME cpu 266.0 ms (wall 266.0) at +2476 ms | Choreographer#doFrame
      cpu  264.8 / wall  264.8 ms  d1  traversal
        cpu  264.7 / wall  264.7 ms  d2  draw
      self CPU by slice (ms): draw 259.0, AndroidOwner:draw 4.9, AndroidOwner:measureAndLayout 0.8
  FRAME cpu 238.8 ms (wall 238.8) at +3157 ms | Choreographer#doFrame
      cpu  238.6 / wall  238.6 ms  d1  traversal
        cpu  232.5 / wall  232.5 ms  d2  draw
      self CPU by slice (ms): draw 232.4, traversal 6.0
  FRAME cpu 212.2 ms (wall 212.2) at +1896 ms | Choreographer#doFrame
      cpu   22.8 / wall   22.8 ms  d1  animation
        cpu   22.4 / wall   22.4 ms  d2  Recomposer:recompose
          cpu    7.2 / wall    7.2 ms  d3  Compose:recompose
          cpu   11.7 / wall   11.7 ms  d3  Compose:recompose
      cpu  189.2 / wall  189.2 ms  d1  traversal
        cpu  189.1 / wall  189.1 ms  d2  draw
          cpu   77.9 / wall   77.9 ms  d3  Record View#draw()
            cpu   68.0 / wall   68.0 ms  d4  AndroidOwner:measureAndLayout
              cpu   33.8 / wall   33.8 ms  d5  Compose:applyChanges
            cpu    6.9 / wall    6.9 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 111.2, Compose:applyChanges 37.9, Compose:recompose 23.3, AndroidOwner:measureAndLayout 21.5, AndroidOwner:draw 6.9, FullSuspendCheck 3.0, Record View#draw() 3.0, TextStringSimpleNode::measure 2.0
      other app threads meanwhile: DefaultDispatch: Lock contention on a thread wait mutex (owner tid: 14473) 5.1; Jit thread pool: Compiling 71.9; Jit thread pool: JIT compiling java.lang.Object j4.t(java.lang.Object) 72.1; HeapTaskDaemon: Background concurrent copying GC 173.9
  FRAME cpu 209.7 ms (wall 209.7) at +2915 ms | Choreographer#doFrame
      cpu   12.5 / wall   12.5 ms  d1  animation
        cpu   12.4 / wall   12.4 ms  d2  Recomposer:recompose
          cpu    9.6 / wall    9.6 ms  d3  Compose:recompose
      cpu  195.9 / wall  195.9 ms  d1  traversal
        cpu  190.4 / wall  190.4 ms  d2  draw
      self CPU by slice (ms): draw 188.8, Compose:recompose 10.2, traversal 5.5, Compose:onForgotten 1.7, AndroidOwner:draw 1.3, Choreographer#doFrame 1.3
SP card-open-base: CPU samples by thread — main 30%, RenderThread 57%, other threads 13%
  main: read_hpet 8.6%; _raw_spin_unlock_irq 6.5%; [vdso][+bbf] 2.9%; _raw_spin_unlock_irqrestore 2.9%; preempt_schedule_irq 1.0%; exit_to_usermode_loop 0.5%; __softirqentry_text_start 0.3%; android.os.Handler.dispatchMessage 0.3%; android.os.Looper.myLooper 0.3%; android::SortedVector<android::key_value_pair_t<int, android::Looper::Request> >::do_compare(void const*, void 0.3%
  RenderThread: transfer_max_buffers 36.5%; preempt_schedule_irq 8.6%; _raw_spin_unlock_irq 2.9%; [vdso][+bbf] 1.3%; _raw_spin_unlock_irqrestore 1.3%; get_user_pages_fast 1.3%; put_page 1.3%; read_hpet 1.0%; __softirqentry_text_start 0.5%; (anonymous namespace)::AAFillRectOp::AAFillRectOp(GrSimpleMeshDrawOpHelper::MakeArgs const&, unsigned int, SkM 0.3%
G42 member-open [base rp] valid: frames 14, janky 92.9% | total P50/P90/P95/P99 250/400/600/600 ms | GPU P50/P90 -/- | UI thread (last 13) P50/P90/P99 243.0/324.9/393.1 ms, >16.7 92%, >32 92% | main-thread work P50/P90 5.4/22.2 (layout P90 1.3) | RenderThread P50/P90 55.3/216.6 ms | slow UI 9, slow draw 13
FS member-open-base: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 12, >80ms 12, max 393 | total: >32ms 12, >80ms 12, max 628
  FRAME ui=393 total=432 ms at +366 ms flags=0 [delay 304.0 input 0.1 anim 7.7 layout 0.1 draw 4.9 | rt 39.8]
  FRAME ui=325 total=628 ms at +36 ms flags=0 [delay 301.2 input 0.1 anim 7.2 layout 0.1 draw 2.8 | rt 303.1]
  FRAME ui=317 total=410 ms at +348 ms flags=0 [delay 14.1 input 0.1 anim 3.8 layout 1.3 draw 6.6 | rt 94.0]
  FRAME ui=289 total=340 ms at +19 ms flags=0 [delay 4.4 input 0.1 anim 18.3 layout 0.1 draw 88.3 | rt 51.2]
  FRAME ui=256 total=446 ms at +1304 ms flags=0 [delay 250.7 input 0.1 anim 0.1 layout 0.1 draw 0.2 | rt 190.7]
  FRAME ui=246 total=432 ms at +817 ms flags=0 [delay 240.1 input 0.1 anim 1.3 layout 0.2 draw 2.7 | rt 185.5]
  FRAME ui=243 total=291 ms at +1268 ms flags=0 [delay 27.6 input 0.1 anim 1.8 layout 0.1 draw 1.2 | rt 48.2]
  FRAME ui=215 total=262 ms at +799 ms flags=0 [delay 6.6 input 0.1 anim 19.7 layout 0.1 draw 2.3 | rt 50.4]
   (atrace 7.0 s, pid 14473, 357 main-thread slices, no thread states; offset assumed 0)
TR member-open-base (atrace): doFrame n=16; main-thread CPU per frame: >16ms 10, >32ms 9, >80ms 7, max 307.4 (wall max 307, mostly waiting for the RenderThread: DrawFrame max 304); outside frames: max 5.5 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 307.4 ms (wall 307.4) at +3181 ms | Choreographer#doFrame
      cpu  303.4 / wall  303.4 ms  d1  traversal
        cpu  303.4 / wall  303.4 ms  d2  draw
      self CPU by slice (ms): draw 296.8, TextStringSimpleNode::measure 2.8, Compose:recompose 2.2, AndroidOwner:measureAndLayout 2.1, TextLayout:initLayout 1.2, Compose:applyChanges 0.5
      other app threads meanwhile: Jit thread pool: Compiling 152.0; Jit thread pool: JIT compiling java.lang.String mg8.g(double, java.lang.Strin 152.2; Jit thread pool: Compiling 24.4; Jit thread pool: JIT compiling void hl8.e(j34, nh2, m74, tj2, int) 24.8; Jit thread pool: Compiling 9.8; Jit thread pool: JIT compiling void hl8.a(java.lang.String, java.lang.String, 10.0
  FRAME cpu 294.2 ms (wall 294.2) at +2842 ms | Choreographer#doFrame
      cpu   18.2 / wall   18.2 ms  d1  animation
        cpu   17.9 / wall   17.9 ms  d2  Recomposer:recompose
          cpu   11.6 / wall   11.6 ms  d3  Compose:recompose
      cpu  275.7 / wall  275.7 ms  d1  traversal
        cpu  272.8 / wall  272.8 ms  d2  draw
          cpu   88.2 / wall   88.2 ms  d3  Record View#draw()
            cpu   85.1 / wall   85.1 ms  d4  AndroidOwner:measureAndLayout
              cpu   55.1 / wall   55.1 ms  d5  Compose:recompose
      self CPU by slice (ms): draw 184.7, Compose:recompose 67.4, AndroidOwner:measureAndLayout 18.7, TextStringSimpleNode::measure 6.0, Compose:applyChanges 5.9, traversal 2.9, AndroidOwner:draw 2.9, TextLayout:initLayout 2.2
      other app threads meanwhile: Jit thread pool: Compiling 11.5; Jit thread pool: JIT compiling java.lang.Object cf4.invoke(java.lang.Object,  12.5; Jit thread pool: Compiling 129.2; Jit thread pool: JIT compiling void mf3.c(java.lang.String, ch2, sh2, c15, ja 145.2; Jit thread pool: Compiling 6.3; Jit thread pool: JIT compiling java.lang.String al8.l(qt1, java.lang.String,  6.5
  FRAME cpu 257.4 ms (wall 257.4) at +4114 ms | Choreographer#doFrame
      cpu  233.5 / wall  233.5 ms  d1  traversal
        cpu  214.3 / wall  214.3 ms  d2  draw
      self CPU by slice (ms): draw 213.2, Choreographer#doFrame 22.1, traversal 19.2, animation 1.5, AndroidOwner:draw 1.1
  FRAME cpu 207.3 ms (wall 207.3) at +3624 ms | Choreographer#doFrame
      cpu   19.6 / wall   19.6 ms  d1  animation
        cpu   18.5 / wall   18.5 ms  d2  Recomposer:recompose
          cpu   14.6 / wall   14.6 ms  d3  Compose:onForgotten
            cpu    6.7 / wall    6.7 ms  d4  Compose:Composer.dispose
      cpu  187.4 / wall  187.4 ms  d1  traversal
        cpu  187.3 / wall  187.3 ms  d2  draw
      self CPU by slice (ms): draw 185.2, Compose:onForgotten 7.8, Compose:Composer.dispose 6.9, Compose:applyChanges 2.4, Record View#draw() 1.4, Recomposer:animation 1.0, Compose:recompose 0.7, Recomposer:recompose 0.5
  FRAME cpu 180.1 ms (wall 180.1) at +3893 ms | Choreographer#doFrame
      cpu  178.5 / wall  178.5 ms  d1  traversal
        cpu  178.5 / wall  178.5 ms  d2  draw
      self CPU by slice (ms): draw 178.2, Compose:recompose 0.6
      other app threads meanwhile: DefaultDispatch: monitor contention with owner DefaultDispatcher-worker-4 (14 6.3
SP member-open-base: CPU samples by thread — main 26%, RenderThread 55%, other threads 18%
  main: _raw_spin_unlock_irq 8.7%; read_hpet 4.1%; [vdso][+bbf] 1.9%; _raw_spin_unlock_irqrestore 1.1%; __softirqentry_text_start 0.8%; uj6.r 0.8%; csd_lock_wait 0.5%; mutex_spin_on_owner.isra.5 0.5%; preempt_schedule_irq 0.5%; ..___tag_value_atan2.3 0.3%
  RenderThread: transfer_max_buffers 31.5%; preempt_schedule_irq 10.6%; _raw_spin_unlock_irq 3.5%; get_user_pages_fast 1.9%; [vdso][+bbf] 1.4%; _raw_spin_unlock_irqrestore 1.1%; put_page 0.8%; read_hpet 0.8%; GrProgramDesc::Build(GrProgramDesc*, GrPrimitiveProcessor const&, bool, GrPipeline const&, GrShaderCaps const& 0.5%; __softirqentry_text_start 0.5%
## w42c_28 — idle card screens [base] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [base]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
IDLE card-screen-after-17s [base]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
card-open | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
member-open | new | 3/3 | 12 (12–12) | 92 (92–100) | 150 (150–200) | 500 (500–550) | 600 (600–650) | 378 (344–387) | 82 (82–83) | 5.3 (3.6–5.5) | 26 (16–55) | 0.3 (0.1–0.4) | 201 (193–287)
card-open | base | 0/6 | - | - | - | - | - | - | - | - | - | - | -
member-open | base | 3/3 | 13 (13–14) | 92 (92–93) | 200 (150–250) | 400 (400–450) | 500 (450–550) | 338 (336–342) | 92 (83–92) | 4.6 (2.3–5.3) | 18 (7.1–24) | 0.1 (0.1–3.0) | 197 (196–203)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42c_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42c_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1481 мс, последен 1580 мс | Пълно показване: медиана 1816 мс, последно 1683 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1481 мс, последен 1580 мс" text="Пълно показване: медиана 1816 мс, последно 1683 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['5935', '7518', '7691', '8035', '8208', '8399', '8516', '12507', '13410', '13579', '14153', '14353', '14473']): 565 in 125 groups
      18  E/eglCodecCommon: glUtilsParamSize: unknow param #
      13  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      13  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
      13  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       7  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       7  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       7  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       7  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       7  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       7  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       7  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       7  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       7  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       7  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       7  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5935', '7518', '7691', '8035', '8208', '8399', '8516', '12507', '13410', '13579', '14153', '14353', '14473']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 34
   skipped-frames events=34 max=54 total=1190
== Davey: 51
   davey events=51 max=1254ms median=818ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42c_36x

```
part w42c_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
## w42c_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2791 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [new r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 34, janky 97.1% | total P50/P90/P95/P99 200/350/450/550 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 143.5/238.4/423.8 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.2/4.0 (layout P90 0.0) | RenderThread P50/P90 192.7/245.9 ms | slow UI 9, slow draw 33
G42 card-open [new r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 36, janky 100.0% | total P50/P90/P95/P99 150/250/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 119.3/212.7/358.2 ms, >16.7 83%, >32 83% | main-thread work P50/P90 0.2/2.8 (layout P90 0.0) | RenderThread P50/P90 186.1/213.4 ms | slow UI 9, slow draw 36
G42 member-open [new r1] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 300/450/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 234.1/382.8/443.8 ms, >16.7 88%, >32 88% | main-thread work P50/P90 1.7/3.4 (layout P90 0.0) | RenderThread P50/P90 214.9/275.5 ms | slow UI 8, slow draw 18
G42 card-open [new r2] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 37, janky 100.0% | total P50/P90/P95/P99 150/300/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 36) P50/P90/P99 111.1/197.8/331.8 ms, >16.7 86%, >32 83% | main-thread work P50/P90 0.1/3.7 (layout P90 0.0) | RenderThread P50/P90 181.2/221.0 ms | slow UI 8, slow draw 37
G42 card-open [new r2] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 34, janky 97.1% | total P50/P90/P95/P99 200/350/500/600 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 101.1/243.1/527.8 ms, >16.7 86%, >32 83% | main-thread work P50/P90 0.1/4.7 (layout P90 0.0) | RenderThread P50/P90 188.9/224.4 ms | slow UI 8, slow draw 33
G42 member-open [new r2] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 300/450/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 247.3/327.9/419.8 ms, >16.7 92%, >32 92% | main-thread work P50/P90 1.3/8.3 (layout P90 0.0) | RenderThread P50/P90 203.0/272.1 ms | slow UI 9, slow draw 14
G42 card-open [new r3] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 34, janky 100.0% | total P50/P90/P95/P99 200/350/450/550 ms | GPU P50/P90 4950/4950 | UI thread (last 34) P50/P90/P99 118.6/257.9/519.4 ms, >16.7 88%, >32 88% | main-thread work P50/P90 0.2/4.8 (layout P90 0.0) | RenderThread P50/P90 184.6/223.4 ms | slow UI 10, slow draw 34
G42 card-open [new r3] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 36, janky 97.2% | total P50/P90/P95/P99 150/300/400/450 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 125.9/235.2/296.3 ms, >16.7 94%, >32 91% | main-thread work P50/P90 0.2/5.2 (layout P90 0.0) | RenderThread P50/P90 180.3/219.1 ms | slow UI 8, slow draw 35
G42 member-open [new r3] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 300/400/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 237.4/337.2/417.3 ms, >16.7 75%, >32 75% | main-thread work P50/P90 1.6/10.0 (layout P90 0.0) | RenderThread P50/P90 222.6/295.0 ms | slow UI 7, slow draw 17
G42 card-open [new rp] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 35, janky 100.0% | total P50/P90/P95/P99 200/300/350/550 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 108.3/215.0/452.5 ms, >16.7 94%, >32 91% | main-thread work P50/P90 0.2/6.1 (layout P90 0.0) | RenderThread P50/P90 190.9/228.8 ms | slow UI 8, slow draw 35
FS card-open-new: frames=33 | UI thread as JankStats (vsync→sync done): >32ms 30, >80ms 23, max 453 | total: >32ms 33, >80ms 33, max 695
  FRAME ui=452 total=536 ms at +250 ms flags=0 [delay 224.8 input 0.0 anim 3.6 layout 0.0 draw 4.8 | rt 83.8]
  FRAME ui=441 total=695 ms at +33 ms flags=0 [delay 212.2 input 0.0 anim 111.3 layout 0.0 draw 2.4 | rt 254.1]
  FRAME ui=303 total=431 ms at +483 ms flags=0 [delay 222.5 input 0.0 anim 0.3 layout 0.0 draw 0.8 | rt 127.9]
  FRAME ui=215 total=415 ms at +17 ms flags=0 [delay 0.3 input 0.0 anim 1.8 layout 0.0 draw 4.3 | rt 200.1]
  FRAME ui=206 total=398 ms at +2183 ms flags=0 [delay 48.8 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 192.0]
  FRAME ui=185 total=375 ms at +1633 ms flags=0 [delay 123.3 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 189.6]
  FRAME ui=176 total=365 ms at +967 ms flags=0 [delay 58.4 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 189.5]
  FRAME ui=174 total=322 ms at +1433 ms flags=0 [delay 51.1 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 148.0]
   (trace 8.8 s, pid 7447, 977 main-thread slices / 212 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-new (perfetto): doFrame n=86; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 7.2 (wall max 231, mostly waiting for the RenderThread: DrawFrame max 228); outside frames: max 1.7 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 441/cpu 8, ui 143/cpu 8, ui 452/cpu 6, ui 215/cpu 5, ui 138/cpu 2, ui 2/cpu 2, ui 303/cpu 2, ui 133/cpu 1
SP card-open-new: CPU samples by thread — main 0%, RenderThread 95%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 76.0%; internal_get_user_pages_fast 9.1%; preempt_schedule_irq 7.2%; unpin_user_pages 2.2%; mod_node_page_state 0.5%
G42 card-open [new rp] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 34, janky 100.0% | total P50/P90/P95/P99 200/300/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 118.2/234.4/488.4 ms, >16.7 94%, >32 91% | main-thread work P50/P90 0.2/6.0 (layout P90 0.1) | RenderThread P50/P90 202.9/233.0 ms | slow UI 10, slow draw 34
FS card-open-new: frames=33 | UI thread as JankStats (vsync→sync done): >32ms 30, >80ms 25, max 488 | total: >32ms 33, >80ms 33, max 683
  FRAME ui=488 total=683 ms at +150 ms flags=0 [delay 89.7 input 0.0 anim 5.0 layout 0.0 draw 1.0 | rt 195.0]
  FRAME ui=472 total=673 ms at +250 ms flags=0 [delay 390.4 input 0.0 anim 0.9 layout 0.0 draw 5.2 | rt 202.9]
  FRAME ui=240 total=450 ms at +1383 ms flags=0 [delay 152.3 input 0.0 anim 0.0 layout 0.1 draw 0.1 | rt 211.0]
  FRAME ui=234 total=422 ms at +1650 ms flags=0 [delay 102.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 189.2]
  FRAME ui=230 total=382 ms at +733 ms flags=0 [delay 145.8 input 0.0 anim 0.7 layout 0.1 draw 0.5 | rt 151.2]
  FRAME ui=222 total=373 ms at +650 ms flags=0 [delay 70.9 input 0.0 anim 8.2 layout 0.0 draw 0.6 | rt 150.6]
  FRAME ui=210 total=395 ms at +1900 ms flags=0 [delay 72.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 185.0]
  FRAME ui=206 total=647 ms at +33 ms flags=0 [delay 102.7 input 0.0 anim 2.0 layout 0.1 draw 7.0 | rt 441.2]
   (trace 8.4 s, pid 7447, 907 main-thread slices / 195 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-new (perfetto): doFrame n=77; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 8.5 (wall max 400, mostly waiting for the RenderThread: DrawFrame max 399); outside frames: max 3.1 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 222/cpu 9, ui 115/cpu 6, ui 206/cpu 5, ui 33/cpu 3, ui 472/cpu 3, ui 230/cpu 3, ui 488/cpu 2, ui 2/cpu 2
SP card-open-new: CPU samples by thread — main 0%, RenderThread 96%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 73.8%; preempt_schedule_irq 9.9%; internal_get_user_pages_fast 8.7%; unpin_user_pages 2.4%; mod_node_page_state 0.8%; __seccomp_filter 0.3%
G42 member-open [new rp] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 250/400/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 243.1/297.5/346.4 ms, >16.7 88%, >32 88% | main-thread work P50/P90 2.5/31.4 (layout P90 0.0) | RenderThread P50/P90 214.3/263.8 ms | slow UI 12, slow draw 17
FS member-open-new: frames=16 | UI thread as JankStats (vsync→sync done): >32ms 14, >80ms 13, max 346 | total: >32ms 16, >80ms 16, max 609
  FRAME ui=346 total=534 ms at +333 ms flags=0 [delay 157.1 input 0.0 anim 0.9 layout 0.0 draw 3.7 | rt 188.3]
  FRAME ui=298 total=502 ms at +1283 ms flags=0 [delay 126.0 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 204.7]
  FRAME ui=291 total=609 ms at +33 ms flags=0 [delay 258.7 input 0.0 anim 5.5 layout 0.0 draw 25.9 | rt 318.7]
  FRAME ui=278 total=481 ms at +883 ms flags=0 [delay 199.4 input 0.0 anim 2.4 layout 0.0 draw 0.4 | rt 203.0]
  FRAME ui=270 total=425 ms at +17 ms flags=0 [delay 0.5 input 0.0 anim 2.7 layout 0.0 draw 68.5 | rt 155.6]
  FRAME ui=268 total=502 ms at +500 ms flags=0 [delay 183.5 input 0.0 anim 1.4 layout 0.0 draw 1.0 | rt 233.4]
  FRAME ui=253 total=451 ms at +783 ms flags=0 [delay 95.0 input 0.0 anim 0.8 layout 0.0 draw 0.3 | rt 197.8]
  FRAME ui=243 total=483 ms at +1167 ms flags=0 [delay 106.0 input 0.0 anim 4.0 layout 0.0 draw 0.1 | rt 243.1]
   (trace 8.0 s, pid 7447, 550 main-thread slices / 96 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-open-new (perfetto): doFrame n=27; main-thread CPU per frame: >16ms 1, >32ms 1, >80ms 0, max 35.0 (wall max 274, mostly waiting for the RenderThread: DrawFrame max 191); outside frames: max 1.3 ms CPU
  FRAME cpu 35.0 ms (wall 273.9) at +3468 ms | Choreographer#doFrame 77787
      main thread states (ms): S 219.0 Running 35.0 D 10.0 R 6.5 R+ 3.4
      cpu    1.7 / wall    2.7 ms  d1  animation
        cpu    1.5 / wall    2.4 ms  d2  Recomposer:recompose
      cpu   33.3 / wall  271.3 ms  d1  traversal
        cpu   33.2 / wall  268.7 ms  d2  draw-VRI[MainActivity]
          cpu   33.1 / wall   68.5 ms  d3  Record View#draw()
            cpu   30.1 / wall   65.5 ms  d4  AndroidOwner:measureAndLayout
              cpu    6.1 / wall    6.2 ms  d5  TextStringSimpleNode::measure
                cpu    3.1 / wall    3.1 ms  d6  TextLayout:initLayout
                  cpu    3.0 / wall    3.0 ms  d7  Constructing StaticLayout
              cpu   12.8 / wall   13.0 ms  d5  Compose:recompose
            cpu    2.8 / wall    2.8 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 14.2, AndroidOwner:measureAndLayout 8.5, TextStringSimpleNode::measure 3.5, Constructing StaticLayout 3.3, AndroidOwner:draw 2.8, Compose:applyChanges 1.1, FullSuspendCheck 0.5
      other app threads meanwhile: HeapTaskDaemon: Background concurrent mark compact GC 94.3; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 117.6; DefaultDispatch: binder transaction 6.4
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 291/cpu 41, ui 270/cpu 35, ui 189/cpu 6, ui 189/cpu 5, ui 278/cpu 3, ui 268/cpu 3, ui 346/cpu 3, ui 253/cpu 3
SP member-open-new: CPU samples by thread — main 0%, RenderThread 90%, other threads 1%
  main: smp_call_function_many_cond 0.5%
  RenderThread: goldfish_pipe_read_write 71.2%; internal_get_user_pages_fast 10.2%; preempt_schedule_irq 4.6%; unpin_user_pages 2.7%; mod_node_page_state 1.2%; finish_task_switch 0.6%
## w42c_36x — idle card screens [new] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [new]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
IDLE card-screen-after-17s [new]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen-after-17s [new]: 0 frames in 8 s without input (no continuous redraw)
## w42c_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2790 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42c_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
MEMBER base: two-card wallet (library)
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 card-open [base r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 35, janky 97.1% | total P50/P90/P95/P99 150/300/300/500 ms | GPU P50/P90 4950/4950 | UI thread (last 34) P50/P90/P99 93.8/238.3/493.0 ms, >16.7 88%, >32 85% | main-thread work P50/P90 0.1/2.7 (layout P90 0.0) | RenderThread P50/P90 184.2/215.8 ms | slow UI 7, slow draw 34
G42 card-open [base r1] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 34, janky 100.0% | total P50/P90/P95/P99 150/400/500/600 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 104.5/313.6/520.8 ms, >16.7 97%, >32 94% | main-thread work P50/P90 0.1/5.9 (layout P90 0.0) | RenderThread P50/P90 176.9/258.2 ms | slow UI 6, slow draw 34
G42 member-open [base r1] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 200/500/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 130.3/330.9/462.1 ms, >16.7 84%, >32 79% | main-thread work P50/P90 0.3/8.6 (layout P90 0.0) | RenderThread P50/P90 228.1/276.8 ms | slow UI 7, slow draw 20
G42 card-open [base r2] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 37, janky 100.0% | total P50/P90/P95/P99 150/300/400/600 ms | GPU P50/P90 4950/4950 | UI thread (last 36) P50/P90/P99 98.0/299.0/345.9 ms, >16.7 92%, >32 92% | main-thread work P50/P90 0.2/5.6 (layout P90 0.0) | RenderThread P50/P90 185.5/215.6 ms | slow UI 11, slow draw 37
G42 card-open [base r2] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 32, janky 100.0% | total P50/P90/P95/P99 200/400/450/650 ms | GPU P50/P90 4950/4950 | UI thread (last 32) P50/P90/P99 101.9/256.8/621.1 ms, >16.7 97%, >32 88% | main-thread work P50/P90 0.2/9.0 (layout P90 0.0) | RenderThread P50/P90 198.4/233.0 ms | slow UI 11, slow draw 32
G42 member-open [base r2] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 250/450/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 275.4/328.0/436.8 ms, >16.7 94%, >32 88% | main-thread work P50/P90 1.2/8.9 (layout P90 0.2) | RenderThread P50/P90 235.9/282.7 ms | slow UI 9, slow draw 17
G42 card-open [base r3] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 32, janky 96.9% | total P50/P90/P95/P99 200/300/400/450 ms | GPU P50/P90 4950/4950 | UI thread (last 31) P50/P90/P99 106.6/238.9/546.8 ms, >16.7 87%, >32 87% | main-thread work P50/P90 0.2/3.3 (layout P90 0.0) | RenderThread P50/P90 205.4/245.0 ms | slow UI 6, slow draw 31
G42 card-open [base r3] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 30, janky 100.0% | total P50/P90/P95/P99 250/400/500/550 ms | GPU P50/P90 4950/4950 | UI thread (last 30) P50/P90/P99 127.0/262.7/566.6 ms, >16.7 97%, >32 97% | main-thread work P50/P90 0.2/2.7 (layout P90 0.0) | RenderThread P50/P90 208.2/254.8 ms | slow UI 8, slow draw 30
G42 member-open [base r3] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 350/450/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 283.7/311.6/456.2 ms, >16.7 94%, >32 94% | main-thread work P50/P90 1.8/9.7 (layout P90 0.0) | RenderThread P50/P90 246.7/287.5 ms | slow UI 8, slow draw 17
G42 card-open [base rp] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 33, janky 97.0% | total P50/P90/P95/P99 200/250/350/400 ms | GPU P50/P90 4950/4950 | UI thread (last 32) P50/P90/P99 108.4/270.5/546.9 ms, >16.7 94%, >32 88% | main-thread work P50/P90 0.2/1.9 (layout P90 0.0) | RenderThread P50/P90 194.4/230.6 ms | slow UI 6, slow draw 32
FS card-open-base: frames=32 | UI thread as JankStats (vsync→sync done): >32ms 28, >80ms 23, max 547 | total: >32ms 32, >80ms 32, max 663
  FRAME ui=547 total=663 ms at +33 ms flags=0 [delay 317.8 input 0.0 anim 5.2 layout 0.0 draw 7.9 | rt 116.1]
  FRAME ui=322 total=562 ms at +17 ms flags=0 [delay 0.3 input 0.0 anim 1.8 layout 0.0 draw 4.1 | rt 239.9]
  FRAME ui=313 total=437 ms at +3033 ms flags=0 [delay 155.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 124.6]
  FRAME ui=270 total=434 ms at +367 ms flags=0 [delay 217.3 input 0.0 anim 12.3 layout 0.0 draw 1.1 | rt 163.7]
  FRAME ui=211 total=413 ms at +1217 ms flags=0 [delay 89.4 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 201.8]
  FRAME ui=209 total=395 ms at +1467 ms flags=0 [delay 90.9 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 185.8]
  FRAME ui=201 total=459 ms at +1700 ms flags=0 [delay 85.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 258.0]
  FRAME ui=198 total=386 ms at +2017 ms flags=0 [delay 43.7 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 188.3]
   (trace 8.9 s, pid 13104, 954 main-thread slices / 204 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-base (perfetto): doFrame n=82; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 13.2 (wall max 326, mostly waiting for the RenderThread: DrawFrame max 217); outside frames: max 3.7 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 547/cpu 17, ui 270/cpu 6, ui 322/cpu 6, ui 151/cpu 3, ui 2/cpu 2, ui 92/cpu 1, ui 209/cpu 1, ui 191/cpu 1
SP card-open-base: CPU samples by thread — main 0%, RenderThread 95%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 74.4%; internal_get_user_pages_fast 9.9%; preempt_schedule_irq 7.0%; unpin_user_pages 2.5%; mod_node_page_state 0.7%; finish_task_switch 0.4%; read 0.4%
G42 card-open [base rp] INVALID: after the action the screen is not /content-desc="(Затвори|Close)"/: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" t: frames 35, janky 97.1% | total P50/P90/P95/P99 200/350/400/500 ms | GPU P50/P90 4950/4950 | UI thread (last 34) P50/P90/P99 123.8/270.2/448.8 ms, >16.7 91%, >32 88% | main-thread work P50/P90 0.2/4.9 (layout P90 0.0) | RenderThread P50/P90 188.5/229.7 ms | slow UI 11, slow draw 34
FS card-open-base: frames=34 | UI thread as JankStats (vsync→sync done): >32ms 30, >80ms 26, max 449 | total: >32ms 34, >80ms 34, max 711
  FRAME ui=449 total=643 ms at +200 ms flags=0 [delay 179.1 input 0.0 anim 0.9 layout 0.0 draw 1.0 | rt 194.5]
  FRAME ui=406 total=537 ms at +383 ms flags=0 [delay 265.9 input 0.0 anim 1.6 layout 0.0 draw 4.9 | rt 131.6]
  FRAME ui=342 total=711 ms at +33 ms flags=0 [delay 164.1 input 0.0 anim 2.2 layout 0.0 draw 2.3 | rt 368.9]
  FRAME ui=270 total=418 ms at +1133 ms flags=0 [delay 122.4 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 147.9]
  FRAME ui=228 total=362 ms at +650 ms flags=0 [delay 144.1 input 0.0 anim 11.8 layout 0.0 draw 0.5 | rt 134.1]
  FRAME ui=220 total=435 ms at +1583 ms flags=0 [delay 127.8 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 215.4]
  FRAME ui=176 total=586 ms at +17 ms flags=0 [delay 1.1 input 0.0 anim 2.1 layout 0.0 draw 4.0 | rt 409.5]
  FRAME ui=175 total=324 ms at +1883 ms flags=0 [delay 60.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 148.4]
   (trace 9.0 s, pid 13104, 1033 main-thread slices / 218 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-base (perfetto): doFrame n=87; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 6.1 (wall max 270, mostly waiting for the RenderThread: DrawFrame max 273); outside frames: max 1.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 228/cpu 10, ui 161/cpu 7, ui 406/cpu 6, ui 176/cpu 6, ui 342/cpu 5, ui 449/cpu 4, ui 133/cpu 2, ui 2/cpu 2
SP card-open-base: CPU samples by thread — main 0%, RenderThread 96%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 74.9%; internal_get_user_pages_fast 10.7%; preempt_schedule_irq 5.5%; unpin_user_pages 2.7%; mod_node_page_state 1.0%; finish_task_switch 0.6%; handle_softirqs 0.4%
G42 member-open [base rp] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 300/450/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 204.8/324.3/351.1 ms, >16.7 88%, >32 88% | main-thread work P50/P90 2.5/7.7 (layout P90 0.1) | RenderThread P50/P90 250.2/316.7 ms | slow UI 9, slow draw 17
FS member-open-base: frames=16 | UI thread as JankStats (vsync→sync done): >32ms 14, >80ms 14, max 351 | total: >32ms 16, >80ms 16, max 641
  FRAME ui=351 total=614 ms at +367 ms flags=0 [delay 159.9 input 0.0 anim 2.5 layout 0.0 draw 1.4 | rt 263.2]
  FRAME ui=324 total=641 ms at +33 ms flags=0 [delay 201.7 input 0.0 anim 7.0 layout 0.0 draw 6.5 | rt 316.7]
  FRAME ui=312 total=619 ms at +533 ms flags=0 [delay 188.1 input 0.0 anim 3.5 layout 0.0 draw 0.7 | rt 307.2]
  FRAME ui=293 total=565 ms at +733 ms flags=0 [delay 162.5 input 0.0 anim 2.3 layout 0.0 draw 0.6 | rt 271.7]
  FRAME ui=292 total=541 ms at +900 ms flags=0 [delay 220.8 input 0.0 anim 1.1 layout 0.1 draw 0.5 | rt 250.2]
  FRAME ui=273 total=557 ms at +250 ms flags=0 [delay 108.4 input 0.0 anim 0.8 layout 0.0 draw 1.6 | rt 285.4]
  FRAME ui=259 total=468 ms at +1367 ms flags=0 [delay 182.1 input 0.0 anim 3.6 layout 0.2 draw 0.1 | rt 209.0]
  FRAME ui=205 total=414 ms at +1133 ms flags=0 [delay 58.5 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 210.4]
   (trace 8.0 s, pid 13104, 533 main-thread slices / 94 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-open-base (perfetto): doFrame n=25; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 7.8 (wall max 216, mostly waiting for the RenderThread: DrawFrame max 225); outside frames: max 2.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 116/cpu 8, ui 324/cpu 7, ui 351/cpu 4, ui 293/cpu 4, ui 4/cpu 3, ui 292/cpu 3, ui 273/cpu 2, ui 312/cpu 2
SP member-open-base: CPU samples by thread — main 0%, RenderThread 93%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 74.1%; internal_get_user_pages_fast 12.1%; preempt_schedule_irq 3.7%; unpin_user_pages 2.4%; mod_node_page_state 0.8%; read 0.3%
## w42c_36x — idle card screens [base] (right after opening, and after 17 s more without input — CardTilt rests after 15 s)
IDLE card-screen [base]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
IDLE card-screen-after-17s [base]: NOT MEASURED — the screen is not /content-desc="(Затвори|Close)"/ (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски 
IDLE member-screen [base]: 0 frames in 8 s without input (no continuous redraw)
IDLE member-screen-after-17s [base]: 0 frames in 8 s without input (no continuous redraw)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
card-open | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
member-open | new | 3/3 | 17 (14–18) | 100 (100–100) | 300 (300–300) | 450 (400–450) | 650 (450–650) | 337 (328–383) | 88 (75–92) | 1.6 (1.3–1.7) | 8.3 (3.4–10) | 0.0 (0.0–0.0) | 276 (272–295)
card-open | base | 0/6 | - | - | - | - | - | - | - | - | - | - | -
member-open | base | 3/3 | 17 (17–20) | 100 (100–100) | 250 (200–350) | 450 (450–500) | 500 (450–550) | 328 (312–331) | 94 (84–94) | 1.2 (0.3–1.8) | 8.9 (8.6–9.7) | 0.0 (0.0–0.2) | 283 (277–288)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42c_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42c_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1694 мс, последен 1515 мс | Пълно показване: медиана 1928 мс, последно 1816 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1694 мс, последен 1515 мс" text="Пълно показване: медиана 1928 мс, последно 1816 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4581', '6224', '6462', '6838', '7033', '7285', '7447', '11098', '11932', '12134', '12731', '12963', '13104']): 1488 in 164 groups
     280  W/Codec2Client: query -- param skipped: index = #.
     195  W/ColorUtils: expected specified color aspects (#:#:#:#)
      85  W/HWUI: Image decoding logging dropped!
      70  E/MediaCodec: Media Quality Service not found.
      70  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      70  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      27  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      25  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      14  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      14  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      13  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      13  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       8  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       7  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4581', '6224', '6462', '6838', '7033', '7285', '7447', '11098', '11932', '12134', '12731', '12963', '13104']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 11
   skipped-frames events=11 max=78 total=608
== Davey: 86
   davey events=86 max=1384ms median=734ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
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
part w42f_26; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-25 15:34:18  4962  4962 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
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
first-install catalogue results after 1622 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
SWIPE lone-card-300: start (918,422) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-300 (300 ms): FAIL — the swipe ended as a TAP (opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом)
SWIPE lone-card-700: start (918,422) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-700 (700 ms): FAIL — the swipe ended as a TAP (opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом)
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
SWIPE carousel: NOT RUN — no carousel row on screen (header [])
## F5. The bottom bar: the catalogue LIST, a tab switch while hidden, news; touch exploration
CHECK bar catalogue list: NOT RUN — no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text=
CHECK bar news: after scrolling down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2190–2232)] (VISIBLE expected) → PASS
CHECK bar with touch exploration: API 26 — checked on API 36 only (the mouse-wheel scroll needs API 33+; a finger swipe is taken by touch exploration)
## F6. „Удължи всички“ with the demo reader (DemoInvLibServices: answered inside the app) and „В календара“
SAFETY: the loans screen does not show the demo data — nothing tapped: text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" text="Събитие" text="Библиотека" text="Тази Коледа ще остане специална за Яворец! След десетилетия прекъсване един о
## F7. Tooltip on long press does not press the button (the save button of the first news row; the search button)
CHECK tooltip long press (news save): popup windows right after [0]; the button before [content-desc="Запази: Коледно тържество събра приятели и самодейци в читалището в Яворец"] after [content-desc="Премахни от запазените: Коледно тържество събра приятели и самодейци в читалището в Яворец"] → FAIL (pressed or not found)
CHECK tooltip long press (search): popup windows [0]; the search OPENED → FAIL
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42f_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42f_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: Settings not found
APP W/E lines (pids ['5671', '6119', '6202', '7122', '7766', '8091', '8249']): 249 in 77 groups
       7  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       6  E/ResourceType: Style contains key with bad entry: #
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  W/BasicSecureTextField: 	at d#.c(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at no#.a(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       3  W/BasicSecureTextField: 	at d#.a(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at r#.invoke(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at d#.invoke(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at if#.c(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at t#.a(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at d#.e(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at d#.f(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at wa.invoke(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at a#.C(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at cl#.n(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at k#.j(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at lm#.a(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at al#.a(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at k#.B(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at qh#.m(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at lh#.V(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5671', '6119', '6202', '7122', '7766', '8091', '8249']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=41 total=148
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42f_36x

```
part w42f_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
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
## F1. Update from 1.2.60: the news channel (news_sound, importance 3, with sound) and no old „news“
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CHANNELS 1.2.60: phone_feedback(importance 2, sound null, deleted false); phone_default(importance 3, sound content://settings/system/notification_s, deleted false); NETWORK_STATUS(importance 2, sound content://settings/system/notification_s, deleted false); PHYSICAL_KEYBOARD(importance 2, sound content://settings/system/notification_s, deleted false); HEAVY_WEIGHT_APP(importance 3, sound null, deleted false); ACCOUNT(importance 2, sound content://settings/system/notification_s, deleted false); DEVICE_ADMIN_ALERTS(importance 4, sound content://settings/system/notification_s, deleted false); ACCESSIBILITY_SECURITY_POLICY(importance 2, sound content://settings/system/notification_s, deleted false); FOREGROUND_SERVICE(importance 2, sound content://settings/system/notification_s, deleted false); USB(importance 1, sound content://settings/system/notification_s, deleted false); VPN(importance 2, sound content://settings/system/notification_s, deleted false); TIME(importance 3, sound content://settings/system/notification_s, deleted false); safety_center_recommendation(importance 3, sound content://settings/system/notification_s, deleted false); UPDATES(importance 2, sound content://settings/system/notification_s, deleted false); safety_center_information(importance 2, sound content://settings/system/notification_s, deleted false); RETAIL_MODE(importance 2, sound content://settings/system/notification_s, deleted false); CAR_MODE(importance 2, sound content://settings/system/notifica
UPDATE to 1.2.62 (adb install -r, data kept): Success;  versionName=1.2.62-dev
CHANNELS 1.2.62 after the update: phone_feedback(importance 2, sound null, deleted false); phone_default(importance 3, sound content://settings/system/notification_s, deleted false); NETWORK_STATUS(importance 2, sound content://settings/system/notification_s, deleted false); PHYSICAL_KEYBOARD(importance 2, sound content://settings/system/notification_s, deleted false); HEAVY_WEIGHT_APP(importance 3, sound null, deleted false); ACCOUNT(importance 2, sound content://settings/system/notification_s, deleted false); DEVICE_ADMIN_ALERTS(importance 4, sound content://settings/system/notification_s, deleted false); ACCESSIBILITY_SECURITY_POLICY(importance 2, sound content://settings/system/notification_s, deleted false); FOREGROUND_SERVICE(importance 2, sound content://settings/system/notification_s, deleted false); USB(importance 1, sound content://settings/system/notification_s, deleted false); VPN(importance 2, sound content://settings/system/notification_s, deleted false); TIME(importance 3, sound content://settings/system/notification_s, deleted false); safety_center_recommendation(importance 3, sound content://settings/system/notification_s, deleted false); UPDATES(importance 2, sound content://settings/system/notification_s, deleted false); safety_center_information(importance 2, sound content://settings/system/notification_s, deleted false); RETAIL_MODE(importance 2, sound content://settings/system/notification_s, deleted false); CAR_MODE(importance 2, sound content://setting
CHECK news channel: PASS (news_sound importance 3 present; old „news“ gone or deleted)
## F2. The demo reader; a horizontal swipe on the ONE card (no member yet) — does it end as a tap?
## W. First launch and warm-up
first-install catalogue results after 3737 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
SWIPE lone-card-300: start (918,487) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-300 (300 ms): FAIL — the swipe ended as a TAP (opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом)
SWIPE lone-card-700: start (918,487) is on: View[] > ScrollView[s] > View[c] > View[] > Button[]
SWIPE lone-card-700 (700 ms): FAIL — the swipe ended as a TAP (opened: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом)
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
SWIPE carousel: NOT RUN — no carousel row on screen (header [])
## F5. The bottom bar: the catalogue LIST, a tab switch while hidden, news; touch exploration
CHECK bar catalogue list: NOT RUN — no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text=
CHECK bar news: after scrolling down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2253–2295)] (VISIBLE expected) → PASS
CHECK bar with touch exploration: API 36 — checked on API 36 only (the mouse-wheel scroll needs API 33+; a finger swipe is taken by touch exploration)
## F6. „Удължи всички“ with the demo reader (DemoInvLibServices: answered inside the app) and „В календара“
SAFETY: the loans screen does not show the demo data — nothing tapped: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем
## F7. Tooltip on long press does not press the button (the save button of the first news row; the search button)
CHECK tooltip long press (news save): popup windows right after [0]; the button before [content-desc="Запази: Коледно тържество събра приятели и самодейци в читалището в Яворец"] after [content-desc="Запази: Коледно тържество събра приятели и самодейци в читалището в Яворец"] → PASS (not pressed)
CHECK tooltip long press (search): popup windows [0]; the search OPENED → FAIL
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42f_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w42f_36x app FATAL blocks: 0; ANR of the app: 0
12-25 15:34:11.253   645  2765 E ActivityManager: ANR in com.google.android.gms.persistent
12-25 15:34:11.253   645  2765 E ActivityManager: PID: 1322
12-25 15:34:11.253   645  2765 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: чака | Първи старт след обновяването | Първи кадър 2989 мс, пълно показване 3430 мс | Студен старт · 4 | Първи кадър: медиана 2222 мс, последен 2363 мс | Пълно показване: медиана 2704 мс, последно 2797 мс | Топъл старт · 1 |
DIAG SCREEN (scrolled): text="Версия 1.2.62-dev (2002200)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 2989 мс, пълно показване 3430 мс" text="Студен старт · 4" text="Първи кадър: медиана 2222 мс, последен 2363 мс" text="Пълно показване: медиана 2704 мс, последно 2797 мс" text="Топъл старт · 1" text="Първи кадър: медиана 1214 мс, последен 1214 мс" text="Насечени кадри по екрани" text="my: 1,0 % от 96 кадъра · най-бавен 348 мс" text="CPU време на кадъра (без видеокартата): средно 439 мс, най-бавен 867 мс" text="home: 0,0 % от 193 кадъра · най-бавен 670 мс" text="CPU време на кадъра (без видеокартата): средно 293 мс, най-бавен 1075 мс" text="Преди това · Версия 1.2.60-dev (2002000)" tex
APP W/E lines (pids ['4503', '5169', '5291', '6518', '7232', '7567', '7758']): 799 in 109 groups
     168  W/Codec2Client: query -- param skipped: index = #.
     115  W/ColorUtils: expected specified color aspects (#:#:#:#)
      49  W/HWUI: Image decoding logging dropped!
      42  E/MediaCodec: Media Quality Service not found.
      42  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      42  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      12  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       7  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       7  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/HWUI: Unknown dataspace #
       6  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@f#b#
       6  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       5  W/BasicSecureTextField: 	at d#.c(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at no#.a(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       3  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4503', '5169', '5291', '6518', '7232', '7567', '7758']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 17
   skipped-frames events=17 max=83 total=726
== Davey: 44
   davey events=44 max=1531ms median=780ms
== NativeLink: 6
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w42k_28

```
part w42k_28; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
## w42k_28 — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2029 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [new r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new r3]: INVALID — set-up: no list/shelf switch:  (attempt 1)
G42 cat-shelf [new r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
## w42k_28 — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1916 ms
(appfront38: not yet — fg org.chyavorec.app.dev/org.chyavorec.app.MainActivity)
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
cat-shelf | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
cat-fling | base | 0/6 | - | - | - | - | - | - | - | - | - | - | -
cat-shelf | base | 0/6 | - | - | - | - | - | - | - | - | - | - | -
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42k_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42k_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 1124 мс, последен 1113 мс | Пълно показване: медиана 1337 мс, последно 1379 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 1124 мс, последен 1113 мс" text="Пълно показване: медиана 1337 мс, последно 1379 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['5836', '7432', '7626', '7757', '9796', '10800', '10993', '11118']): 257 in 121 groups
      10  E/eglCodecCommon: glUtilsParamSize: unknow param #
       8  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
       8  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       3  W/BasicSecureTextField: 	at d#.c(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       3  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       3  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       3  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       3  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       3  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       3  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       3  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       3  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5836', '7432', '7626', '7757', '9796', '10800', '10993', '11118']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 6
   skipped-frames events=6 max=44 total=223
== Davey: 11
   davey events=11 max=971ms median=814ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42k_36x

```
part w42k_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
## w42k_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5753 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [new r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [new r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [new r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [new r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [new rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
## w42k_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3169 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 cat-fling [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base r1]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base r2]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base r3]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-fling [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-fling [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
G42 cat-shelf [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 1)
G42 cat-shelf [base rp]: INVALID — set-up: no list/shelf switch: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text= (attempt 2)
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
cat-shelf | new | 0/6 | - | - | - | - | - | - | - | - | - | - | -
cat-fling | base | 0/6 | - | - | - | - | - | - | - | - | - | - | -
cat-shelf | base | 0/6 | - | - | - | - | - | - | - | - | - | - | -
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42k_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42k_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 3079 мс, последен 3952 мс | Пълно показване: медиана 3611 мс, последно 4064 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 3079 мс, последен 3952 мс" text="Пълно показване: медиана 3611 мс, последно 4064 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4168', '6483', '6767', '6934', '9086', '9935', '10157', '10317']): 899 in 161 groups
     183  W/Codec2Client: query -- param skipped: index = #.
     133  W/ColorUtils: expected specified color aspects (#:#:#:#)
      55  W/HWUI: Image decoding logging dropped!
      46  E/MediaCodec: Media Quality Service not found.
      46  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      46  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/HWUI: Unknown dataspace #
       8  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       5  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4168', '6483', '6767', '6934', '9086', '9935', '10157', '10317']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 51
   skipped-frames events=51 max=234 total=2992
== Davey: 176
   davey events=176 max=4378ms median=844ms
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
part w42w_36x; APK: devRelease 1.2.62 4090c58 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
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
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532292 kB; emulation EGL
## w42w_36x — new (1.2.62) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3563 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 news-scroll [new r1] valid: frames 92, janky 98.9% | total P50/P90/P95/P99 200/300/350/550 ms | GPU P50/P90 4950/4950 | UI thread (last 92) P50/P90/P99 172.8/288.7/355.9 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.7/7.6 (layout P90 0.0) | RenderThread P50/P90 128.1/218.7 ms | slow UI 51, slow draw 91
G42 news-scroll [new r2]: INVALID — set-up: not in front (attempt 1)
G42 news-scroll [new r2]: INVALID — set-up: not in front (attempt 2)
G42 news-scroll [new r3]: INVALID — set-up: not in front (attempt 1)
G42 news-scroll [new r3]: INVALID — set-up: not in front (attempt 2)
G42 news-scroll [new rp]: INVALID — set-up: not in front (attempt 1)
G42 news-scroll [new rp]: INVALID — set-up: not in front (attempt 2)
## w42w_36x — base (1.2.60) alone: install, demo reader and member, 3 rounds + 1 profiled
INSTALL base alone: Success 6194232 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2976 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
G42 news-scroll [base r1] valid: frames 84, janky 98.8% | total P50/P90/P95/P99 200/350/400/500 ms | GPU P50/P90 4950/4950 | UI thread (last 84) P50/P90/P99 187.7/259.5/343.3 ms, >16.7 96%, >32 96% | main-thread work P50/P90 0.6/6.3 (layout P90 0.0) | RenderThread P50/P90 150.5/217.0 ms | slow UI 50, slow draw 83
G42 news-scroll [base r2] valid: frames 57, janky 94.7% | total P50/P90/P95/P99 150/200/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 57) P50/P90/P99 122.6/175.3/203.9 ms, >16.7 86%, >32 82% | main-thread work P50/P90 1.2/5.3 (layout P90 0.0) | RenderThread P50/P90 123.2/134.7 ms | slow UI 25, slow draw 54
G42 news-scroll [base r3] valid: frames 37, janky 100.0% | total P50/P90/P95/P99 133/200/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 37) P50/P90/P99 60.2/149.3/207.1 ms, >16.7 68%, >32 68% | main-thread work P50/P90 1.4/7.5 (layout P90 0.0) | RenderThread P50/P90 118.4/133.5 ms | slow UI 15, slow draw 37
G42 news-scroll [base rp] valid: frames 35, janky 97.1% | total P50/P90/P95/P99 129/200/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 53.6/151.8/206.6 ms, >16.7 57%, >32 57% | main-thread work P50/P90 2.2/7.1 (layout P90 0.0) | RenderThread P50/P90 123.0/165.8 ms | slow UI 12, slow draw 34
FS news-scroll-base: frames=35 | UI thread as JankStats (vsync→sync done): >32ms 20, >80ms 13, max 207 | total: >32ms 35, >80ms 28, max 334
  FRAME ui=207 total=331 ms at +817 ms flags=0 [delay 112.6 input 2.2 anim 0.7 layout 0.0 draw 2.4 | rt 124.5]
  FRAME ui=193 total=334 ms at +1800 ms flags=0 [delay 141.9 input 0.7 anim 3.9 layout 0.0 draw 0.5 | rt 141.2]
  FRAME ui=161 total=295 ms at +4533 ms flags=0 [delay 72.6 input 0.0 anim 0.4 layout 6.5 draw 0.2 | rt 138.7]
  FRAME ui=152 total=283 ms at +4450 ms flags=0 [delay 71.0 input 0.6 anim 18.7 layout 0.0 draw 0.5 | rt 130.9]
  FRAME ui=148 total=275 ms at +50 ms flags=0 [delay 49.6 input 5.2 anim 7.4 layout 0.0 draw 0.4 | rt 126.8]
  FRAME ui=131 total=241 ms at +2750 ms flags=0 [delay 41.7 input 0.6 anim 0.8 layout 0.0 draw 0.2 | rt 113.5]
  FRAME ui=127 total=268 ms at +800 ms flags=0 [delay 8.7 input 1.2 anim 0.8 layout 0.0 draw 0.4 | rt 141.3]
  FRAME ui=127 total=253 ms at +1783 ms flags=0 [delay 1.3 input 0.8 anim 0.5 layout 0.0 draw 0.1 | rt 126.5]
   (trace 14.3 s, pid 9253, 1921 main-thread slices / 650 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR news-scroll-base (perfetto): doFrame n=89; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 8.5 (wall max 156, mostly waiting for the RenderThread: DrawFrame max 159); outside frames: max 11.4 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 152/cpu 9, ui 148/cpu 7, ui 115/cpu 6, ui 54/cpu 6, ui 5/cpu 4, ui 5/cpu 4, ui 161/cpu 3, ui 122/cpu 3
SP news-scroll-base: CPU samples by thread — main 0%, RenderThread 87%, other threads 0%
  main: 
  RenderThread: goldfish_pipe_read_write 66.5%; preempt_schedule_irq 6.9%; internal_get_user_pages_fast 6.8%; unpin_user_pages 3.3%; mod_node_page_state 0.8%; syscall_enter_from_user_mode 0.7%; handle_softirqs 0.5%; __errno 0.4%; _raw_spin_unlock_irqrestore 0.4%; finish_task_switch 0.4%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
news-scroll | new | 1/5 | 92 | 99 | 200 | 300 | 550 | 289 | 94 | 0.7 | 7.6 | 0.0 | 219
news-scroll | base | 3/3 | 57 (37–84) | 99 (95–100) | 150 (133–200) | 200 (200–350) | 250 (250–500) | 175 (149–260) | 86 (68–96) | 1.2 (0.6–1.4) | 6.3 (5.3–7.5) | 0.0 (0.0–0.0) | 135 (134–217)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42w_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42w_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 2221 мс, последен 2978 мс | Пълно показване: медиана 2635 мс, последно 3094 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 2221 мс, последен 2978 мс" text="Пълно показване: медиана 2635 мс, последно 3094 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4547', '6285', '6504', '6697', '7970', '8848', '9094', '9253']): 1233 in 156 groups
     316  W/Codec2Client: query -- param skipped: index = #.
     223  W/ColorUtils: expected specified color aspects (#:#:#:#)
      89  W/HWUI: Image decoding logging dropped!
      79  E/MediaCodec: Media Quality Service not found.
      79  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      79  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Unknown dataspace #
       8  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       5  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       5  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       4  W/BasicSecureTextField: 	at c#.h(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       3  W/BasicSecureTextField: 	at d#.c(r#-map-id-#f#a#f#dda#ffd#a#c#ddbbcc#aae#f#c#:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4547', '6285', '6504', '6697', '7970', '8848', '9094', '9253']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 20
   skipped-frames events=20 max=117 total=1048
== Davey: 43
   davey events=43 max=2021ms median=1030ms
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
simpleperf: simpleperf I 12-25 16:56:34  5003  5003 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1964 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Бал на чувствата Най-доброто парти праве」)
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
CALENDAR: in front android/com.android.internal.app.ResolverActivity; fields: 
CHECK „В календара“: FAIL (fields missing — see CALENDAR)
## X3. The cover carousel of „Четене“ by screenshots (no uiautomator in the measured part), idle frames
IDLE5 dnes-top: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Днес“ top: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 dnes-scrolled-to-Сега-чета: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator there: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 chetene: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Четене“: UI hierchary dumped to: /sdcard/x42.xml
CAROUSEL: header [], scrolling row [] → swipe y 1320 (start on: View[] > Button[] > View[c] > View[] > Button[])
CHECK carousel swipe (300 ms): the cover row changed by 15.7 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
CHECK carousel swipe (700 ms): the cover row changed by 20.1 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
IDLE5 chetene-after-swipes: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42x_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42x_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 1035 мс, последен 1048 мс | Пълно показване: медиана 1302 мс, последно 1323 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 1035 мс, последен 1048 мс" text="Пълно показване: медиана 1302 мс, последно 1323 мс" text="Няма записани грешки." content-desc="На
APP W/E lines (pids ['5620', '6732', '7860', '7975']): 173 in 76 groups
       6  E/eglCodecCommon: glUtilsParamSize: unknow param #
       5  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       4  E/ResourceType: Style contains key with bad entry: #
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       3  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at t#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at mw#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at hh#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at nw#.O#(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at nw#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at q#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       3  W/BasicSecureTextField: 	at wg#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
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
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5620', '6732', '7860', '7975']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=32 total=94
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
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532300 kB; emulation EGL
INSTALL new alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3592 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Ако върнеш времето назад」)
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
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
CALENDAR: in front android/com.android.internal.app.ResolverActivity; fields: 
CHECK „В календара“: FAIL (fields missing — see CALENDAR)
## X3. The cover carousel of „Четене“ by screenshots (no uiautomator in the measured part), idle frames
IDLE5 dnes-top: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Днес“ top: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 dnes-scrolled-to-Сега-чета: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator there: UI hierchary dumped to: /sdcard/x42.xml
IDLE5 chetene: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
  uiautomator on „Четене“: UI hierchary dumped to: /sdcard/x42.xml
CAROUSEL: header [], scrolling row [] → swipe y 1320 (start on: View[] > Button[] > View[c] > View[] > Button[])
CHECK carousel swipe (300 ms): the cover row changed by 8.5 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
CHECK carousel swipe (700 ms): the cover row changed by 19.5 (mean |Δ| 0–255), the title bar by 0.0; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity → PASS (the row moved, no book page opened)
IDLE5 chetene-after-swipes: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42x_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42x_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: компилиран | Студен старт · 4 | Първи кадър: медиана 2094 мс, последен 2085 мс | Пълно показване: медиана 2296 мс, последно 2109 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: компилиран" text="Студен старт · 4" text="Първи кадър: медиана 2094 мс, последен 2085 мс" text="Пълно показване: медиана 2296 мс, последно 2109 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4679', '6221', '7556', '7719']): 453 in 103 groups
      92  W/Codec2Client: query -- param skipped: index = #.
      66  W/ColorUtils: expected specified color aspects (#:#:#:#)
      28  W/HWUI: Image decoding logging dropped!
      23  E/MediaCodec: Media Quality Service not found.
      23  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      23  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@#f#
       4  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       4  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/BasicSecureTextField: 	at zm#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=eq#@#
       2  W/BasicSecureTextField: 	at po#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at d#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at t#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at mw#.a(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at hh#.c(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at nw#.O#(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
       2  W/BasicSecureTextField: 	at nw#.d(r#-map-id-#e#eafd#db#b#b#fde#af#ccf#df#bcb#dbf#:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4679', '6221', '7556', '7719']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=77 total=249
== Davey: 13
   davey events=13 max=1541ms median=881ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

