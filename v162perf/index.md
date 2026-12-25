# Smoothness of 1.2.62 49f433c1 (wave42/integ) against 1.2.60 (2f9f0f0a) on a weak emulator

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

## Runs and parts

debug/w30-check (runs in runs.txt, latest 51796016659 @ 2b098ea). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w42c_28 | COMPLETE; part=w42c_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42c_36x | COMPLETE; part=w42c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42k_28 | COMPLETE; part=w42k_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42k_36x | COMPLETE; part=w42k_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42m_28 | COMPLETE; part=w42m_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42m_36x | COMPLETE; part=w42m_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w42s_28 | COMPLETE; part=w42s_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| w42s_36x | COMPLETE; part=w42s_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
devRelease 1.2.60 2f9f0f0 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002000; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE)
devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE)
app-rel-base.apk 6194236 bytes
app-rel-new.apk 6250944 bytes
helper.apk 25115 bytes
```


### APK size, 1.2.61 against 1.2.58 (same build setup)


## w42c_28

```
part w42c_28; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
first-install catalogue results after 2108 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_28-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_28-new: no hint for the other card at the end of the hub
MEMBER-IN w42c_28-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2169 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42c_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## C. Cards: the reader card full screen, the member card (open, tilt sheen, flip to QR) — 3 rounds
POS new: my tab [540 2211] home [99 2211] tabs [216 1232 | 540 904 | 900 904] card y 626
G42 card-open [new r1]: frames 12, janky 91.7% | total P50/P90/P95/P99 400/650/750/750 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 282.1/423.9/496.6 ms, >16.7 91%, >32 91% | slow UI 10, slow draw 9
CARD screen new: content-desc="Затвори" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" 
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [new r1]: frames 12, janky 91.7% | total P50/P90/P95/P99 400/600/700/700 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 280.5/407.7/409.6 ms, >16.7 91%, >32 91% | slow UI 7, slow draw 10
MEMBER screen new: content-desc="Затвори" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" 
G42 member-tilt [new r1]: frames 31, janky 96.8% | total P50/P90/P95/P99 69/450/450/500 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 226.0/257.6/265.7 ms, >16.7 87%, >32 84% | slow UI 11, slow draw 30
IDLE member-screen [new]: 1 frames in 8 s without input (no continuous redraw)
FLIP new: no „Покажи QR кода“
POS base: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
G42 card-open [base r1]: frames 12, janky 91.7% | total P50/P90/P95/P99 250/450/650/650 ms | GPU P50/P90 -/- | UI thread (last 11) P50/P90/P99 217.3/403.3/418.5 ms, >16.7 91%, >32 91% | slow UI 7, slow draw 11
CARD screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [base r1]: frames 9, janky 88.9% | total P50/P90/P95/P99 250/600/600/600 ms | GPU P50/P90 -/- | UI thread (last 8) P50/P90/P99 272.7/350.4/442.9 ms, >16.7 88%, >32 88% | slow UI 6, slow draw 8
MEMBER screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
G42 member-tilt [base r1]: frames 41, janky 95.1% | total P50/P90/P95/P99 113/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 41) P50/P90/P99 99.9/182.9/198.7 ms, >16.7 76%, >32 61% | slow UI 3, slow draw 39
IDLE member-screen [base]: 1 frames in 8 s without input (no continuous redraw)
G42 member-flip [base r1]: frames 7, janky 85.7% | total P50/P90/P95/P99 300/500/500/500 ms | GPU P50/P90 -/- | UI thread (last 7) P50/P90/P99 339.0/508.3/514.3 ms, >16.7 71%, >32 71% | slow UI 4, slow draw 6
FLIP base: QR shown yes
POS new: my tab [540 2211] home [99 2211] tabs [ |  | ] card y 724
G42 card-open [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CARD screen new: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
MEMBER screen new: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
G42 member-tilt [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
FLIP new: no „Покажи QR кода“
POS base: my tab [540 2211] home [99 2211] tabs [ |  | ] card y 724
G42 card-open [base r2]: frames 9, janky 88.9% | total P50/P90/P95/P99 250/500/500/500 ms | GPU P50/P90 -/- | UI thread (last 8) P50/P90/P99 278.3/354.5/401.9 ms, >16.7 88%, >32 88% | slow UI 6, slow draw 8
CARD screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [base r2]: frames 10, janky 90.0% | total P50/P90/P95/P99 200/450/450/450 ms | GPU P50/P90 -/- | UI thread (last 9) P50/P90/P99 225.7/315.6/435.6 ms, >16.7 89%, >32 89% | slow UI 8, slow draw 9
MEMBER screen base: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
G42 member-tilt [base r2]: frames 38, janky 97.4% | total P50/P90/P95/P99 150/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 38) P50/P90/P99 175.1/214.3/296.5 ms, >16.7 89%, >32 74% | slow UI 11, slow draw 37
IDLE member-screen [base]: 1 frames in 8 s without input (no continuous redraw)
FLIP base: no „Покажи QR кода“
POS new: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
G42 card-open [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CARD screen new: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
MEMBER screen new: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
G42 member-tilt [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
FLIP new: no „Покажи QR кода“
POS base: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
G42 card-open [base r3]: frames 9, janky 88.9% | total P50/P90/P95/P99 89/550/550/550 ms | GPU P50/P90 -/- | UI thread (last 8) P50/P90/P99 263.5/345.5/346.5 ms, >16.7 88%, >32 88% | slow UI 5, slow draw 8
CARD screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [base r3]: frames 10, janky 90.0% | total P50/P90/P95/P99 200/500/500/500 ms | GPU P50/P90 -/- | UI thread (last 9) P50/P90/P99 250.5/277.9/307.2 ms, >16.7 89%, >32 89% | slow UI 6, slow draw 8
MEMBER screen base: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
G42 member-tilt [base r3]: frames 38, janky 94.7% | total P50/P90/P95/P99 150/200/250/350 ms | GPU P50/P90 -/- | UI thread (last 39) P50/P90/P99 134.2/206.1/271.0 ms, >16.7 79%, >32 56% | slow UI 12, slow draw 36
IDLE member-screen [base]: 1 frames in 8 s without input (no continuous redraw)
FLIP base: no „Покажи QR кода“
## C-T. Once more with a trace
POS new: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
G42 card-open [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS card-open-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 4.9 s, pid 11250, 0 main-thread slices, no thread states; offset assumed 0)
TR card-open-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
CARD screen new: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS member-open-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 5.5 s, pid 11250, 0 main-thread slices, no thread states; offset assumed 0)
TR member-open-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
MEMBER screen new: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
G42 member-tilt [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS member-tilt-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 5.2 s, pid 11250, 0 main-thread slices, no thread states; offset assumed 0)
TR member-tilt-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-flip [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS member-flip-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 4.3 s, pid 11250, 0 main-thread slices, no thread states; offset assumed 0)
TR member-flip-new (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
FLIP new: QR shown yes
POS base: my tab [540 2211] home [99 2211] tabs [ |  | ] card y 724
G42 card-open [base rt]: frames 8, janky 100.0% | total P50/P90/P95/P99 250/600/600/600 ms | GPU P50/P90 -/- | UI thread (last 7) P50/P90/P99 309.7/353.7/362.4 ms, >16.7 86%, >32 86% | slow UI 8, slow draw 7
FS card-open-base: frames=7 | UI thread as JankStats (vsync→sync done): >32ms 6, >80ms 6, max 362 | total: >32ms 6, >80ms 6, max 653
  FRAME ui=362 total=582 ms at +372 ms flags=0 [delay 352.3 input 0.2 anim 4.6 layout 0.1 draw 3.6 | rt 219.9]
  FRAME ui=354 total=393 ms at +338 ms flags=0 [delay 25.9 input 0.1 anim 3.2 layout 0.1 draw 0.9 | rt 43.9]
  FRAME ui=330 total=653 ms at +32 ms flags=0 [delay 283.6 input 0.1 anim 18.7 layout 0.1 draw 18.6 | rt 323.8]
  FRAME ui=310 total=345 ms at +15 ms flags=0 [delay 5.4 input 0.1 anim 6.8 layout 0.1 draw 132.5 | rt 47.9]
  FRAME ui=235 total=438 ms at +757 ms flags=0 [delay 216.6 input 0.5 anim 12.1 layout 0.1 draw 0.4 | rt 203.2]
  FRAME ui=216 total=252 ms at +740 ms flags=0 [delay 2.4 input 0.1 anim 7.0 layout 0.1 draw 35.0 | rt 36.3]
   (atrace 4.0 s, pid 12405, 310 main-thread slices, no thread states; offset assumed 0)
TR card-open-base (atrace): doFrame n=13; main-thread CPU per frame: >16ms 5, >32ms 4, >80ms 3, max 361.0 (wall max 361, mostly waiting for the RenderThread: DrawFrame max 325); outside frames: max 24.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 361.0 ms (wall 361.0) at +1147 ms | Choreographer#doFrame
      cpu  340.3 / wall  340.3 ms  d1  traversal
        cpu  325.2 / wall  325.2 ms  d2  draw
      self CPU by slice (ms): draw 324.3, Choreographer#doFrame 17.5, traversal 15.2, Compose:sideeffects 2.0, AndroidOwner:measureAndLayout 0.5
  FRAME cpu 291.9 ms (wall 291.9) at +804 ms | Choreographer#doFrame
      cpu  285.0 / wall  285.0 ms  d1  traversal
        cpu  284.9 / wall  284.9 ms  d2  draw
          cpu  132.5 / wall  132.5 ms  d3  Record View#draw()
            cpu  117.4 / wall  117.4 ms  d4  AndroidOwner:measureAndLayout
              cpu   48.2 / wall   48.2 ms  d5  Compose:recompose
              cpu   47.2 / wall   47.2 ms  d5  Compose:applyChanges
                cpu   24.5 / wall   24.5 ms  d6  Lock contention on Region lock (owner tid: 12410)
            cpu   14.9 / wall   14.9 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 152.4, Compose:recompose 54.0, Lock contention on Region lock (owner tid: 12410) 24.5, Compose:applyChanges 23.2, AndroidOwner:draw 14.9, AndroidOwner:measureAndLayout 14.6, TextLayout:initLayout 3.7, TextStringSimpleNode::measure 2.9
      other app threads meanwhile: Jit thread pool: Compiling 34.6; Jit thread pool: JIT compiling java.time.LocalTime java.time.LocalTime.of(int 34.7
  FRAME cpu 213.7 ms (wall 213.7) at +1525 ms | Choreographer#doFrame
      cpu    7.0 / wall    7.0 ms  d1  animation
        cpu    6.7 / wall    6.7 ms  d2  Recomposer:recompose
      cpu  206.5 / wall  206.5 ms  d1  traversal
        cpu  206.4 / wall  206.4 ms  d2  draw
          cpu   34.9 / wall   34.9 ms  d3  Record View#draw()
            cpu   34.6 / wall   34.6 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): draw 171.5, AndroidOwner:measureAndLayout 34.6, Compose:onForgotten 3.3, Compose:Composer.dispose 1.2, Compose:applyChanges 1.1, Compose:recompose 0.6
  FRAME cpu 47.2 ms (wall 47.2) at +1099 ms | Choreographer#doFrame
      cpu   18.7 / wall   18.7 ms  d1  animation
        cpu    4.2 / wall    4.2 ms  d2  Recomposer:recompose
      cpu   28.3 / wall   28.3 ms  d1  traversal
        cpu   28.2 / wall   28.2 ms  d2  draw
          cpu   18.5 / wall   18.5 ms  d3  Record View#draw()
            cpu   17.7 / wall   17.7 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): AndroidOwner:measureAndLayout 15.1, animation 14.0, draw 9.7, Compose:recompose 2.8, TextStringSimpleNode::measure 1.7, TextLayout:initLayout 1.0, Compose:applyChanges 0.7, AndroidOwner:draw 0.6
  MSG cpu 24.3 ms (wall 24.3) at +1857 ms | monitor contention with owner DefaultDispatcher-worker-2 (12437) at boolean android.os.MessageQueue.
      self CPU by slice (ms): monitor contention with owner DefaultDispatcher-worker-2 (12 24.3
      other app threads meanwhile: Jit thread pool: Compiling 85.1; Jit thread pool: JIT compiling java.lang.Object j24.b(rg1) 85.3; DefaultDispatch: monitor contention with owner DefaultDispatcher-worker-2 (12 22.5
CARD screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [base rt]: frames 8, janky 87.5% | total P50/P90/P95/P99 250/600/600/600 ms | GPU P50/P90 -/- | UI thread (last 7) P50/P90/P99 271.6/396.5/406.9 ms, >16.7 86%, >32 86% | slow UI 6, slow draw 6
FS member-open-base: frames=7 | UI thread as JankStats (vsync→sync done): >32ms 6, >80ms 6, max 407 | total: >32ms 6, >80ms 6, max 645
  FRAME ui=407 total=412 ms at +316 ms flags=0 [delay 19.3 input 0.1 anim 1.1 layout 0.3 draw 6.5 | rt 14.3]
  FRAME ui=396 total=566 ms at +335 ms flags=0 [delay 379.2 input 0.1 anim 4.9 layout 0.1 draw 4.9 | rt 170.0]
  FRAME ui=302 total=644 ms at +42 ms flags=0 [delay 255.8 input 0.1 anim 4.0 layout 0.1 draw 11.9 | rt 353.3]
  FRAME ui=272 total=307 ms at +25 ms flags=0 [delay 1.3 input 0.1 anim 5.5 layout 0.1 draw 69.0 | rt 36.6]
  FRAME ui=186 total=371 ms at +772 ms flags=0 [delay 174.5 input 0.1 anim 1.1 layout 0.1 draw 7.6 | rt 186.9]
  FRAME ui=179 total=219 ms at +734 ms flags=0 [delay 18.2 input 0.1 anim 22.3 layout 0.1 draw 1.1 | rt 46.7]
   (atrace 5.5 s, pid 12405, 308 main-thread slices, no thread states; offset assumed 0)
TR member-open-base (atrace): doFrame n=13; main-thread CPU per frame: >16ms 5, >32ms 4, >80ms 3, max 378.6 (wall max 379, mostly waiting for the RenderThread: DrawFrame max 361); outside frames: max 3.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 378.6 ms (wall 378.6) at +1601 ms | Choreographer#doFrame
      cpu  377.3 / wall  377.3 ms  d1  traversal
        cpu  377.0 / wall  377.0 ms  d2  draw
      self CPU by slice (ms): draw 370.5, AndroidOwner:measureAndLayout 5.9
  FRAME cpu 269.6 ms (wall 269.6) at +1292 ms | Choreographer#doFrame
      cpu  263.9 / wall  263.9 ms  d1  traversal
        cpu  263.8 / wall  263.8 ms  d2  draw
          cpu   68.9 / wall   68.9 ms  d3  Record View#draw()
            cpu   63.7 / wall   63.7 ms  d4  AndroidOwner:measureAndLayout
              cpu   24.1 / wall   24.1 ms  d5  Compose:recompose
              cpu   12.4 / wall   12.4 ms  d5  Compose:applyChanges
              cpu   10.5 / wall   10.5 ms  d5  TextStringSimpleNode::measure
      self CPU by slice (ms): draw 194.9, Compose:recompose 28.7, TextStringSimpleNode::measure 14.3, Compose:applyChanges 13.6, AndroidOwner:measureAndLayout 6.8, TextLayout:initLayout 4.6, AndroidOwner:draw 3.4, Record View#draw() 1.8
  FRAME cpu 160.3 ms (wall 160.3) at +2018 ms | Choreographer#doFrame
      cpu   22.2 / wall   22.2 ms  d1  animation
        cpu    8.0 / wall    8.0 ms  d2  Recomposer:animation
        cpu   14.2 / wall   14.2 ms  d2  Recomposer:recompose
          cpu    7.8 / wall    7.8 ms  d3  Compose:applyChanges
      cpu  137.9 / wall  137.9 ms  d1  traversal
        cpu  137.8 / wall  137.8 ms  d2  draw
      self CPU by slice (ms): draw 136.8, Recomposer:animation 8.0, Compose:applyChanges 7.9, Compose:onForgotten 3.4, Compose:recompose 1.8, AndroidOwner:measureAndLayout 0.6, Compose:Composer.dispose 0.6
  FRAME cpu 36.1 ms (wall 36.1) at +1564 ms | Choreographer#doFrame
      cpu    3.9 / wall    3.9 ms  d1  animation
        cpu    3.2 / wall    3.2 ms  d2  Recomposer:recompose
          cpu    1.3 / wall    1.3 ms  d3  Compose:recompose
      cpu   31.9 / wall   31.9 ms  d1  traversal
        cpu   31.9 / wall   31.9 ms  d2  draw
          cpu   11.8 / wall   11.8 ms  d3  Record View#draw()
            cpu   10.8 / wall   10.8 ms  d4  AndroidOwner:measureAndLayout
              cpu    5.7 / wall    5.7 ms  d5  TextStringSimpleNode::measure
                cpu    1.7 / wall    1.7 ms  d6  TextLayout:initLayout
      self CPU by slice (ms): draw 20.1, TextStringSimpleNode::measure 5.6, TextLayout:initLayout 2.6, AndroidOwner:measureAndLayout 2.6, Compose:recompose 1.8, AndroidOwner:draw 0.8, Compose:applyChanges 0.8, Recomposer:animation 0.5
  FRAME cpu 21.9 ms (wall 21.9) at +1980 ms | Choreographer#doFrame
      cpu    4.8 / wall    4.8 ms  d1  animation
        cpu    3.8 / wall    3.8 ms  d2  Recomposer:recompose
          cpu    3.4 / wall    3.4 ms  d3  Compose:applyChanges
      cpu   16.8 / wall   16.8 ms  d1  traversal
        cpu   16.8 / wall   16.8 ms  d2  draw
          cpu    4.9 / wall    4.9 ms  d3  Record View#draw()
            cpu    3.5 / wall    3.5 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): draw 11.9, Compose:applyChanges 3.5, AndroidOwner:measureAndLayout 2.4, Record View#draw() 0.9, TextStringSimpleNode::measure 0.8, Recomposer:animation 0.5
MEMBER screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
G42 member-tilt [base rt]: frames 39, janky 94.9% | total P50/P90/P95/P99 113/200/200/200 ms | GPU P50/P90 -/- | UI thread (last 39) P50/P90/P99 86.6/178.5/224.0 ms, >16.7 77%, >32 64% | slow UI 7, slow draw 36
FS member-tilt-base: frames=39 | UI thread as JankStats (vsync→sync done): >32ms 25, >80ms 21, max 224 | total: >32ms 37, >80ms 37, max 285
  FRAME ui=224 total=267 ms at +1921 ms flags=0 [delay 5.7 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 43.3]
  FRAME ui=190 total=212 ms at +1697 ms flags=0 [delay 9.7 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 22.6]
  FRAME ui=183 total=272 ms at +3115 ms flags=0 [delay 2.4 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 89.8]
  FRAME ui=179 total=219 ms at +1474 ms flags=0 [delay 5.3 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 41.4]
  FRAME ui=178 total=224 ms at +1007 ms flags=0 [delay 31.1 input 0.1 anim 0.1 layout 0.1 draw 0.2 | rt 46.9]
  FRAME ui=172 total=285 ms at +560 ms flags=0 [delay 5.5 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 114.9]
  FRAME ui=171 total=217 ms at +2648 ms flags=0 [delay 6.7 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 46.2]
  FRAME ui=167 total=218 ms at +1250 ms flags=0 [delay 7.2 input 0.1 anim 0.0 layout 0.1 draw 0.1 | rt 51.2]
   (atrace 5.6 s, pid 12405, 241 main-thread slices, no thread states; offset assumed 0)
TR member-tilt-base (atrace): doFrame n=39; main-thread CPU per frame: >16ms 27, >32ms 24, >80ms 20, max 244.8 (wall max 245, mostly waiting for the RenderThread: DrawFrame max 232); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 244.8 ms (wall 244.8) at +2976 ms | Choreographer#doFrame
      cpu  244.5 / wall  244.5 ms  d1  traversal
        cpu  218.4 / wall  218.4 ms  d2  draw
      self CPU by slice (ms): draw 218.3, traversal 26.1
  FRAME cpu 187.9 ms (wall 187.9) at +2088 ms | Choreographer#doFrame
      cpu  166.3 / wall  166.3 ms  d1  traversal
        cpu  158.9 / wall  158.9 ms  d2  draw
      self CPU by slice (ms): draw 158.8, Choreographer#doFrame 21.5, traversal 7.4
  FRAME cpu 184.0 ms (wall 184.0) at +4166 ms | Choreographer#doFrame
      cpu  183.8 / wall  183.8 ms  d1  traversal
        cpu  183.8 / wall  183.8 ms  d2  draw
      self CPU by slice (ms): draw 183.7
  FRAME cpu 181.1 ms (wall 181.1) at +2757 ms | Choreographer#doFrame
      cpu  180.9 / wall  180.9 ms  d1  traversal
        cpu  180.8 / wall  180.8 ms  d2  draw
      self CPU by slice (ms): draw 180.7
  FRAME cpu 177.3 ms (wall 177.3) at +1099 ms | Choreographer#doFrame
      cpu  157.9 / wall  157.9 ms  d1  traversal
        cpu  149.3 / wall  149.3 ms  d2  draw
          cpu    8.9 / wall    8.9 ms  d3  Record View#draw()
      self CPU by slice (ms): draw 140.4, Choreographer#doFrame 19.3, traversal 8.6, Record View#draw() 8.5
IDLE member-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-flip [base rt]: frames 9, janky 88.9% | total P50/P90/P95/P99 200/400/400/400 ms | GPU P50/P90 -/- | UI thread (last 9) P50/P90/P99 214.4/290.5/410.7 ms, >16.7 78%, >32 78% | slow UI 5, slow draw 8
FS member-flip-base: frames=9 | UI thread as JankStats (vsync→sync done): >32ms 7, >80ms 7, max 411 | total: >32ms 8, >80ms 8, max 536
  FRAME ui=411 total=454 ms at +563 ms flags=0 [delay 156.9 input 0.1 anim 0.4 layout 0.1 draw 4.1 | rt 44.6]
  FRAME ui=290 total=486 ms at +727 ms flags=0 [delay 245.8 input 0.1 anim 0.0 layout 0.1 draw 4.0 | rt 195.9]
  FRAME ui=283 total=536 ms at +436 ms flags=0 [delay 118.7 input 0.1 anim 0.8 layout 0.1 draw 0.7 | rt 252.9]
  FRAME ui=280 total=446 ms at +273 ms flags=0 [delay 157.1 input 0.1 anim 0.9 layout 0.1 draw 1.7 | rt 166.1]
  FRAME ui=214 total=333 ms at +218 ms flags=0 [delay 43.3 input 0.1 anim 0.9 layout 0.1 draw 0.7 | rt 122.5]
  FRAME ui=203 total=378 ms at +50 ms flags=0 [delay 163.8 input 0.1 anim 6.1 layout 0.1 draw 16.8 | rt 176.1]
  FRAME ui=172 total=218 ms at +33 ms flags=0 [delay 3.5 input 0.0 anim 0.9 layout 0.1 draw 0.1 | rt 45.7]
  FRAME ui=4 total=188 ms at +17 ms flags=0 [delay 2.8 input 0.1 anim 0.6 layout 0.1 draw 0.1 | rt 184.3]
   (atrace 4.0 s, pid 12405, 122 main-thread slices, no thread states; offset assumed 0)
TR member-flip-base (atrace): doFrame n=9; main-thread CPU per frame: >16ms 7, >32ms 7, >80ms 5, max 252.3 (wall max 252, mostly waiting for the RenderThread: DrawFrame max 253); outside frames: max 0.4 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 252.3 ms (wall 252.3) at +1902 ms | Choreographer#doFrame
      cpu  251.8 / wall  251.8 ms  d1  traversal
        cpu  251.7 / wall  251.7 ms  d2  draw
      self CPU by slice (ms): draw 247.6, AndroidOwner:measureAndLayout 2.9, Record View#draw() 0.9
  FRAME cpu 169.7 ms (wall 169.7) at +1218 ms | Choreographer#doFrame
      cpu  168.3 / wall  168.3 ms  d1  traversal
        cpu  168.3 / wall  168.3 ms  d2  draw
      self CPU by slice (ms): draw 168.3
  FRAME cpu 168.0 ms (wall 168.0) at +1443 ms | Choreographer#doFrame
      cpu  166.8 / wall  166.8 ms  d1  traversal
        cpu  166.8 / wall  166.8 ms  d2  draw
      self CPU by slice (ms): draw 166.1
  FRAME cpu 165.1 ms (wall 165.1) at +1736 ms | Choreographer#doFrame
      cpu  164.1 / wall  164.1 ms  d1  traversal
        cpu  164.1 / wall  164.1 ms  d2  draw
      self CPU by slice (ms): draw 163.4
  FRAME cpu 125.0 ms (wall 125.0) at +1611 ms | Choreographer#doFrame
      cpu  123.9 / wall  123.9 ms  d1  traversal
        cpu  123.8 / wall  123.8 ms  d2  draw
      self CPU by slice (ms): draw 122.1, AndroidOwner:measureAndLayout 1.4
FLIP base: QR shown yes
interaction | ver | rounds | frames | janky % | P50 | P90 | P99 | UI P90 | UI P99 | UI >16.7 % | GPU P90
---|---|---|---|---|---|---|---|---|---|---|---
card-open | new | 4 | 0 (0–12) | 0 (0–92) | 4950 (400–4950) | 4950 (650–4950) | 4950 (750–4950) | 424 | 497 | 0 (0–91) | -
member-open | new | 4 | 0 (0–12) | 0 (0–92) | 4950 (400–4950) | 4950 (600–4950) | 4950 (700–4950) | 408 | 410 | 0 (0–91) | -
member-tilt | new | 4 | 0 (0–31) | 0 (0–97) | 4950 (69–4950) | 4950 (450–4950) | 4950 (500–4950) | 258 | 266 | 0 (0–87) | -
card-open | base | 4 | 9 (8–12) | 90 (89–100) | 250 (89–250) | 525 (450–600) | 575 (500–650) | 354 (346–403) | 382 (346–418) | 88 (86–91) | -
member-open | base | 4 | 10 (8–10) | 89 (88–90) | 225 (200–250) | 550 (450–600) | 550 (450–600) | 333 (278–396) | 421 (307–443) | 88 (86–89) | -
member-tilt | base | 4 | 38 (38–41) | 95 (95–97) | 132 (113–150) | 200 (150–350) | 275 (200–350) | 194 (178–214) | 248 (199–296) | 78 (76–90) | -
member-flip | base | 2 | 8 (7–9) | 87 (86–89) | 250 (200–300) | 450 (400–500) | 450 (400–500) | 399 (290–508) | 462 (411–514) | 75 (71–78) | -
member-flip | new | 1 | 0 | 0 | 4950 | 4950 | 4950 | - | - | 0 | -
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42c_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42c_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1583 мс, последен 1560 мс | Пълно показване: медиана 2015 мс, последно 1920 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1583 мс, последен 1560 мс" text="Пълно показване: медиана 2015 мс, последно 1920 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['6038', '7589', '7772', '8745', '9146', '11250']): 126 in 79 groups
       8  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       3  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       2  W/BasicSecureTextField: 	at go#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       2  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       2  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:#)
       2  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:#)
       2  W/BasicSecureTextField: 	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:#)
       2  W/BasicSecureTextField: 	at android.view.ViewRootImpl.draw(ViewRootImpl.java:#)
       2  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:#)
       2  W/BasicSecureTextField: 	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:#)
       2  W/BasicSecureTextField: 	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:#)
       2  W/BasicSecureTextField: 	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:#)
       2  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       2  W/BasicSecureTextField: 	at android.view.Choreographer.doCallbacks(Choreographer.java:#)
       2  W/BasicSecureTextField: 	at android.view.Choreographer.doFrame(Choreographer.java:#)
       2  W/BasicSecureTextField: 	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:#)
       2  W/BasicSecureTextField: 	at android.os.Handler.handleCallback(Handler.java:#)
       2  W/BasicSecureTextField: 	at android.os.Handler.dispatchMessage(Handler.java:#)
       2  W/BasicSecureTextField: 	at android.os.Looper.loop(Looper.java:#)
       2  W/BasicSecureTextField: 	at android.app.ActivityThread.main(ActivityThread.java:#)
       2  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
       2  W/BasicSecureTextField: 	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:#)
       2  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
       1  W/yavorec.app.de: Long monitor contention with owner DefaultDispatcher-worker-# (#) at long java.util.regex.Pattern.compileImpl(
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9344', '10226', '10402', '10995', '12157', '12405']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=46 total=320
== Davey: 30
   davey events=30 max=1152ms median=776ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42c_36x

```
part w42c_36x; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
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
first-install catalogue results after 2961 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_36x-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_36x-new: no hint for the other card at the end of the hub
MEMBER-IN w42c_36x-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2854 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42c_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42c_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42c_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## C. Cards: the reader card full screen, the member card (open, tilt sheen, flip to QR) — 3 rounds
POS new: my tab [540 2274] home [100 2274] tabs [214 1297 | 540 969 | 900 969] card y 691
G42 card-open [new r1]: frames 28, janky 100.0% | total P50/P90/P95/P99 300/550/700/750 ms | GPU P50/P90 4950/4950 | UI thread (last 27) P50/P90/P99 177.6/491.2/555.0 ms, >16.7 100%, >32 100% | slow UI 7, slow draw 28
CARD screen new: content-desc="Затвори" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" 
IDLE card-screen [new]: 47 frames in 8 s without input (REDRAWS while idle)
G42 member-open [new r1]: frames 31, janky 100.0% | total P50/P90/P95/P99 300/500/600/700 ms | GPU P50/P90 4950/4950 | UI thread (last 30) P50/P90/P99 132.6/360.4/561.7 ms, >16.7 93%, >32 93% | slow UI 6, slow draw 31
MEMBER screen new: content-desc="Затвори" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" 
G42 member-tilt [new r1]: frames 30, janky 100.0% | total P50/P90/P95/P99 350/550/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 29) P50/P90/P99 194.3/361.5/419.5 ms, >16.7 90%, >32 90% | slow UI 10, slow draw 30
IDLE member-screen [new]: 45 frames in 8 s without input (REDRAWS while idle)
FLIP new: no „Покажи QR кода“
POS base: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 card-open [base r1]: frames 9, janky 100.0% | total P50/P90/P95/P99 350/500/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 8) P50/P90/P99 267.9/333.1/475.8 ms, >16.7 88%, >32 88% | slow UI 6, slow draw 9
CARD screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [base r1]: frames 35, janky 100.0% | total P50/P90/P95/P99 150/250/350/600 ms | GPU P50/P90 4950/4950 | UI thread (last 35) P50/P90/P99 88.9/246.3/365.3 ms, >16.7 94%, >32 91% | slow UI 7, slow draw 35
MEMBER screen base: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
G42 member-tilt [base r1]: frames 48, janky 95.8% | total P50/P90/P95/P99 200/300/350/400 ms | GPU P50/P90 4950/4950 | UI thread (last 47) P50/P90/P99 110.5/207.3/277.1 ms, >16.7 91%, >32 87% | slow UI 12, slow draw 46
IDLE member-screen [base]: 71 frames in 8 s without input (REDRAWS while idle)
FLIP base: no „Покажи QR кода“
POS new: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 card-open [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CARD screen new: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
MEMBER screen new: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
G42 member-tilt [new r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
FLIP new: no „Покажи QR кода“
POS base: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 card-open [base r2]: frames 11, janky 100.0% | total P50/P90/P95/P99 300/450/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 10) P50/P90/P99 218.1/380.0/642.5 ms, >16.7 80%, >32 80% | slow UI 6, slow draw 11
CARD screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [base r2]: frames 33, janky 100.0% | total P50/P90/P95/P99 150/300/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 32) P50/P90/P99 93.5/192.7/509.6 ms, >16.7 91%, >32 91% | slow UI 8, slow draw 33
MEMBER screen base: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
G42 member-tilt [base r2]: frames 46, janky 97.8% | total P50/P90/P95/P99 200/300/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 45) P50/P90/P99 111.6/223.4/339.3 ms, >16.7 89%, >32 87% | slow UI 15, slow draw 45
IDLE member-screen [base]: 71 frames in 8 s without input (REDRAWS while idle)
FLIP base: no „Покажи QR кода“
POS new: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 card-open [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
CARD screen new: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
MEMBER screen new: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
G42 member-tilt [new r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
FLIP new: no „Покажи QR кода“
POS base: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
G42 card-open [base r3]: frames 33, janky 100.0% | total P50/P90/P95/P99 150/250/350/450 ms | GPU P50/P90 4950/4950 | UI thread (last 32) P50/P90/P99 84.8/164.2/581.8 ms, >16.7 91%, >32 84% | slow UI 4, slow draw 33
CARD screen base: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
IDLE card-screen [base]: 69 frames in 8 s without input (REDRAWS while idle)
G42 member-open [base r3]: frames 9, janky 100.0% | total P50/P90/P95/P99 300/500/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 8) P50/P90/P99 296.3/332.4/477.9 ms, >16.7 88%, >32 88% | slow UI 5, slow draw 9
MEMBER screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
G42 member-tilt [base r3]: frames 34, janky 100.0% | total P50/P90/P95/P99 200/250/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 34) P50/P90/P99 89.8/165.3/221.9 ms, >16.7 88%, >32 88% | slow UI 0, slow draw 34
IDLE member-screen [base]: 5 frames in 8 s without input (REDRAWS while idle)
G42 member-flip [base r3]: frames 12, janky 100.0% | total P50/P90/P95/P99 250/400/400/400 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 189.7/319.9/522.0 ms, >16.7 83%, >32 83% | slow UI 6, slow draw 12
FLIP base: QR shown yes
## C-T. Once more with a trace
POS new: my tab [540 2274] home [100 2274] tabs [ |  | ] card y 789
G42 card-open [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS card-open-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 6.4 s, pid 10073, 37 main-thread slices / 9 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.8 ms CPU
CARD screen new: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
IDLE card-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-open [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS member-open-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 6.0 s, pid 10073, 15 main-thread slices / 9 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-open-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.4 ms CPU
MEMBER screen new: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
G42 member-tilt [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS member-tilt-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 6.6 s, pid 10073, 7 main-thread slices / 7 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-tilt-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.3 ms CPU
IDLE member-screen [new]: 0 frames in 8 s without input (no continuous redraw)
G42 member-flip [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS member-flip-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 5.3 s, pid 10073, 0 main-thread slices / 0 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-flip-new (perfetto): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.4 ms CPU
FLIP new: QR shown yes
POS base: my tab [540 2274] home [100 2274] tabs [ |  | ] card y 789
G42 card-open [base rt]: frames 34, janky 97.1% | total P50/P90/P95/P99 200/300/350/450 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 89.8/187.6/567.1 ms, >16.7 91%, >32 88% | slow UI 4, slow draw 33
FS card-open-base: frames=33 | UI thread as JankStats (vsync→sync done): >32ms 29, >80ms 22, max 567 | total: >32ms 33, >80ms 33, max 682
  FRAME ui=567 total=682 ms at +33 ms flags=0 [delay 352.5 input 0.0 anim 4.5 layout 0.0 draw 3.2 | rt 115.1]
  FRAME ui=362 total=584 ms at +17 ms flags=0 [delay 0.6 input 0.0 anim 2.5 layout 0.0 draw 4.8 | rt 221.4]
  FRAME ui=244 total=404 ms at +400 ms flags=0 [delay 203.0 input 0.0 anim 4.2 layout 0.0 draw 1.1 | rt 159.7]
  FRAME ui=188 total=273 ms at +617 ms flags=0 [delay 31.5 input 0.0 anim 3.0 layout 0.0 draw 0.5 | rt 85.4]
  FRAME ui=162 total=378 ms at +1150 ms flags=0 [delay 5.8 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 215.8]
  FRAME ui=159 total=349 ms at +650 ms flags=0 [delay 158.3 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 190.3]
  FRAME ui=136 total=336 ms at +3100 ms flags=0 [delay 2.4 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 200.3]
  FRAME ui=133 total=251 ms at +867 ms flags=0 [delay 0.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 118.8]
   (trace 6.5 s, pid 10992, 906 main-thread slices / 199 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR card-open-base (perfetto): doFrame n=76; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 7.6 (wall max 368, mostly waiting for the RenderThread: DrawFrame max 190); outside frames: max 2.6 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 567/cpu 9, ui 362/cpu 7, ui 244/cpu 6, ui 188/cpu 3, ui 3/cpu 2, ui 159/cpu 1, ui 127/cpu 0, ui 4/cpu 0
CARD screen base: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
IDLE card-screen [base]: 68 frames in 8 s without input (REDRAWS while idle)
G42 member-open [base rt]: frames 8, janky 100.0% | total P50/P90/P95/P99 400/550/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 7) P50/P90/P99 324.5/375.4/433.1 ms, >16.7 86%, >32 86% | slow UI 5, slow draw 8
FS member-open-base: frames=7 | UI thread as JankStats (vsync→sync done): >32ms 6, >80ms 6, max 433 | total: >32ms 7, >80ms 7, max 729
  FRAME ui=433 total=678 ms at +367 ms flags=0 [delay 192.5 input 0.0 anim 1.2 layout 0.0 draw 1.4 | rt 245.0]
  FRAME ui=375 total=707 ms at +183 ms flags=0 [delay 179.4 input 0.0 anim 0.8 layout 0.0 draw 1.0 | rt 333.8]
  FRAME ui=367 total=594 ms at +567 ms flags=0 [delay 259.4 input 0.0 anim 2.7 layout 0.0 draw 0.6 | rt 226.5]
  FRAME ui=324 total=729 ms at +33 ms flags=0 [delay 137.4 input 0.0 anim 6.0 layout 0.0 draw 7.3 | rt 404.8]
  FRAME ui=249 total=444 ms at +833 ms flags=0 [delay 103.4 input 0.0 anim 0.7 layout 0.0 draw 0.4 | rt 195.5]
  FRAME ui=152 total=490 ms at +17 ms flags=0 [delay 0.4 input 0.0 anim 1.4 layout 0.0 draw 8.4 | rt 339.4]
  FRAME ui=2 total=130 ms at +0 ms flags=0 [delay 0.3 input 0.0 anim 0.8 layout 0.0 draw 1.0 | rt 127.8]
   (trace 6.0 s, pid 10992, 458 main-thread slices / 85 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-open-base (perfetto): doFrame n=18; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 8.9 (wall max 266, mostly waiting for the RenderThread: DrawFrame max 243); outside frames: max 2.9 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 152/cpu 9, ui 324/cpu 8, ui 367/cpu 5, ui 375/cpu 3, ui 433/cpu 3, ui 249/cpu 2, ui 2/cpu 2
MEMBER screen base: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покаж
G42 member-tilt [base rt]: frames 34, janky 100.0% | total P50/P90/P95/P99 200/250/250/250 ms | GPU P50/P90 4950/4950 | UI thread (last 33) P50/P90/P99 109.0/169.1/239.4 ms, >16.7 88%, >32 88% | slow UI 3, slow draw 34
FS member-tilt-base: frames=33 | UI thread as JankStats (vsync→sync done): >32ms 29, >80ms 24, max 239 | total: >32ms 33, >80ms 33, max 381
  FRAME ui=239 total=340 ms at +833 ms flags=0 [delay 1.6 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 100.8]
  FRAME ui=181 total=342 ms at +1117 ms flags=0 [delay 0.2 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 161.4]
  FRAME ui=173 total=316 ms at +2950 ms flags=0 [delay 0.4 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 142.6]
  FRAME ui=169 total=309 ms at +4167 ms flags=0 [delay 0.7 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 140.3]
  FRAME ui=161 total=377 ms at +3733 ms flags=0 [delay 0.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 216.2]
  FRAME ui=156 total=310 ms at +2383 ms flags=0 [delay 0.5 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 154.2]
  FRAME ui=153 total=277 ms at +150 ms flags=0 [delay 8.6 input 0.0 anim 0.0 layout 0.1 draw 0.2 | rt 124.4]
  FRAME ui=147 total=362 ms at +1517 ms flags=0 [delay 0.6 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 214.6]
   (trace 6.6 s, pid 10992, 383 main-thread slices / 89 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-tilt-base (perfetto): doFrame n=38; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 1.1 (wall max 239, mostly waiting for the RenderThread: DrawFrame max 256); outside frames: max 1.6 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 69/cpu 1, ui 133/cpu 0, ui 103/cpu 0, ui 173/cpu 0, ui 63/cpu 0, ui 153/cpu 0, ui 65/cpu 0, ui 131/cpu 0
IDLE member-screen [base]: 0 frames in 8 s without input (no continuous redraw)
G42 member-flip [base rt]: frames 13, janky 100.0% | total P50/P90/P95/P99 250/250/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 197.2/246.8/272.0 ms, >16.7 85%, >32 85% | slow UI 6, slow draw 13
FS member-flip-base: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 11, >80ms 11, max 272 | total: >32ms 13, >80ms 13, max 442
  FRAME ui=272 total=442 ms at +133 ms flags=0 [delay 166.6 input 0.0 anim 3.6 layout 0.0 draw 8.9 | rt 170.2]
  FRAME ui=247 total=420 ms at +50 ms flags=0 [delay 78.3 input 0.0 anim 0.4 layout 0.0 draw 0.3 | rt 173.3]
  FRAME ui=217 total=383 ms at +300 ms flags=0 [delay 115.8 input 0.0 anim 0.7 layout 0.0 draw 1.5 | rt 168.2]
  FRAME ui=209 total=382 ms at +617 ms flags=0 [delay 107.3 input 0.0 anim 0.2 layout 0.0 draw 0.7 | rt 173.5]
  FRAME ui=207 total=365 ms at +833 ms flags=0 [delay 101.3 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 157.7]
  FRAME ui=201 total=366 ms at +417 ms flags=0 [delay 99.0 input 0.0 anim 0.7 layout 0.0 draw 0.8 | rt 167.1]
  FRAME ui=197 total=367 ms at +733 ms flags=0 [delay 92.2 input 0.0 anim 0.2 layout 0.0 draw 0.2 | rt 170.0]
  FRAME ui=190 total=352 ms at +533 ms flags=0 [delay 82.4 input 0.0 anim 0.2 layout 0.1 draw 1.8 | rt 161.7]
   (trace 4.9 s, pid 10992, 268 main-thread slices / 82 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR member-flip-base (perfetto): doFrame n=22; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 12.3 (wall max 171, mostly waiting for the RenderThread: DrawFrame max 170); outside frames: max 0.6 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 217/cpu 14, ui 272/cpu 12, ui 3/cpu 2, ui 201/cpu 2, ui 209/cpu 2, ui 190/cpu 2, ui 247/cpu 1, ui 93/cpu 1
FLIP base: QR shown yes
interaction | ver | rounds | frames | janky % | P50 | P90 | P99 | UI P90 | UI P99 | UI >16.7 % | GPU P90
---|---|---|---|---|---|---|---|---|---|---|---
card-open | new | 4 | 0 (0–28) | 0 (0–100) | 4950 (300–4950) | 4950 (550–4950) | 4950 (750–4950) | 491 | 555 | 0 (0–100) | 4950 (4950–4950)
member-open | new | 4 | 0 (0–31) | 0 (0–100) | 4950 (300–4950) | 4950 (500–4950) | 4950 (700–4950) | 360 | 562 | 0 (0–93) | 4950 (4950–4950)
member-tilt | new | 4 | 0 (0–30) | 0 (0–100) | 4950 (350–4950) | 4950 (550–4950) | 4950 (600–4950) | 362 | 420 | 0 (0–90) | 4950 (4950–4950)
card-open | base | 4 | 22 (9–34) | 100 (97–100) | 250 (150–350) | 375 (250–500) | 450 (450–500) | 260 (164–380) | 574 (476–642) | 89 (80–91) | 4950 (4950–4950)
member-open | base | 4 | 21 (8–35) | 100 (100–100) | 225 (150–400) | 400 (250–550) | 525 (450–600) | 289 (193–375) | 456 (365–510) | 89 (86–94) | 4950 (4950–4950)
member-tilt | base | 4 | 40 (34–48) | 99 (96–100) | 200 (200–200) | 275 (250–300) | 275 (250–400) | 188 (165–223) | 258 (222–339) | 89 (88–92) | 4950 (4950–4950)
member-flip | base | 2 | 12 (12–13) | 100 (100–100) | 250 (250–250) | 325 (250–400) | 350 (300–400) | 283 (247–320) | 397 (272–522) | 84 (83–85) | 4950 (4950–4950)
member-flip | new | 1 | 0 | 0 | 4950 | 4950 | 4950 | - | - | 0 | 4950
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42c_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42c_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 5 | Първи кадър: медиана 1062 мс, последен 1329 мс | Пълно показване: медиана 1396 мс, последно 1396 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 5" text="Първи кадър: медиана 1062 мс, последен 1329 мс" text="Пълно показване: медиана 1396 мс, последно 1396 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4640', '6155', '6399', '7475', '7902', '10073']): 617 in 107 groups
     132  W/Codec2Client: query -- param skipped: index = #.
      96  W/ColorUtils: expected specified color aspects (#:#:#:#)
      40  W/HWUI: Image decoding logging dropped!
      33  E/MediaCodec: Media Quality Service not found.
      33  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      33  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       6  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       6  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       6  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       6  W/HWUI: Unknown dataspace #
       6  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#f#
       4  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#a#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#f
       2  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at go# qo#.i(long, java.lang.String)(r
       2  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8156', '9065', '9256', '9814', '10992']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=36 total=165
== Davey: 111
   davey events=111 max=1012ms median=751ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42k_28

```
part w42k_28; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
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
first-install catalogue results after 1724 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42k_28-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42k_28-new: no hint for the other card at the end of the hub
MEMBER-IN w42k_28-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1676 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42k_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42k_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42k_28-base: demo member NOT shown: 
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## K. Catalogue: fling (the bottom bar slides away and back in 1.2.62), shelf view — 3 rounds
G42 cat-fling [new r1]: frames 75, janky 84.0% | total P50/P90/P95/P99 53/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 75) P50/P90/P99 63.2/106.6/113.8 ms, >16.7 69%, >32 69% | slow UI 18, slow draw 49
G42 cat-shelf [new r1]: frames 99, janky 91.9% | total P50/P90/P95/P99 69/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 99) P50/P90/P99 97.2/124.7/139.9 ms, >16.7 86%, >32 86% | slow UI 32, slow draw 70
G42 cat-fling [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-shelf [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-fling [new r2]: frames 70, janky 85.7% | total P50/P90/P95/P99 53/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 70) P50/P90/P99 64.9/99.5/116.2 ms, >16.7 67%, >32 67% | slow UI 17, slow draw 44
G42 cat-shelf [new r2]: frames 103, janky 94.2% | total P50/P90/P95/P99 77/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 103) P50/P90/P99 96.5/119.0/144.5 ms, >16.7 89%, >32 89% | slow UI 30, slow draw 75
G42 cat-fling [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-shelf [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-fling [new r3]: frames 71, janky 85.9% | total P50/P90/P95/P99 57/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 71) P50/P90/P99 60.6/108.6/133.6 ms, >16.7 69%, >32 68% | slow UI 20, slow draw 55
G42 cat-shelf [new r3]: frames 111, janky 93.7% | total P50/P90/P95/P99 73/150/200/200 ms | GPU P50/P90 -/- | UI thread (last 111) P50/P90/P99 98.3/120.0/139.8 ms, >16.7 87%, >32 86% | slow UI 28, slow draw 78
G42 cat-fling [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-shelf [base r3]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
## K-T. Once more with a trace
G42 cat-fling [new rt]: frames 97, janky 88.7% | total P50/P90/P95/P99 65/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 97) P50/P90/P99 77.2/106.9/132.3 ms, >16.7 77%, >32 75% | slow UI 28, slow draw 72
FS cat-fling-new: frames=97 | UI thread as JankStats (vsync→sync done): >32ms 73, >80ms 47, max 145 | total: >32ms 86, >80ms 73, max 210
  FRAME ui=146 total=173 ms at +4738 ms flags=0 [delay 85.0 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 27.4]
  FRAME ui=132 total=154 ms at +8158 ms flags=0 [delay 73.5 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 26.1]
  FRAME ui=132 total=141 ms at +2924 ms flags=0 [delay 24.3 input 0.0 anim 0.3 layout 1.0 draw 0.1 | rt 25.6]
  FRAME ui=131 total=163 ms at +7986 ms flags=0 [delay 74.5 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 31.4]
  FRAME ui=131 total=198 ms at +7318 ms flags=0 [delay 92.6 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 67.4]
  FRAME ui=127 total=185 ms at +6872 ms flags=0 [delay 71.5 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 58.8]
  FRAME ui=111 total=185 ms at +7764 ms flags=0 [delay 85.9 input 0.0 anim 0.4 layout 0.0 draw 0.1 | rt 74.9]
  FRAME ui=109 total=137 ms at +6493 ms flags=0 [delay 20.4 input 0.2 anim 2.6 layout 0.0 draw 0.5 | rt 28.3]
   (atrace 11.7 s, pid 11033, 1912 main-thread slices, no thread states; offset assumed 0)
TR cat-fling-new (atrace): doFrame n=118; main-thread CPU per frame: >16ms 70, >32ms 51, >80ms 19, max 106.9 (wall max 107, mostly waiting for the RenderThread: DrawFrame max 104); outside frames: max 16.5 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 106.9 ms (wall 106.9) at +7717 ms | Choreographer#doFrame
      cpu  106.9 / wall  106.9 ms  d1  traversal
        cpu  106.9 / wall  106.9 ms  d2  draw
      self CPU by slice (ms): draw 106.4
  FRAME cpu 94.2 ms (wall 94.2) at +5982 ms | Choreographer#doFrame
      cpu    5.7 / wall    5.7 ms  d1  animation
        cpu    5.5 / wall    5.5 ms  d2  AndroidOwner:measureAndLayout
      cpu   88.4 / wall   88.4 ms  d1  traversal
        cpu   88.4 / wall   88.4 ms  d2  draw
      self CPU by slice (ms): draw 87.9, AndroidOwner:measureAndLayout 4.0, Compose:recompose 0.7
  FRAME cpu 91.3 ms (wall 91.3) at +590 ms | Choreographer#doFrame
      cpu   91.2 / wall   91.2 ms  d1  traversal
        cpu   91.1 / wall   91.1 ms  d2  draw
      self CPU by slice (ms): draw 91.0
  FRAME cpu 90.8 ms (wall 90.8) at +3362 ms | Choreographer#doFrame
      cpu   90.5 / wall   90.5 ms  d1  traversal
        cpu   89.5 / wall   89.5 ms  d2  draw
      self CPU by slice (ms): draw 89.4, traversal 1.0
      other app threads meanwhile: Jit thread pool: Compiling 19.9; Jit thread pool: JIT compiling java.lang.String xe1.b(java.lang.String) 20.0
  FRAME cpu 90.8 ms (wall 90.8) at +706 ms | Choreographer#doFrame
      cpu   90.7 / wall   90.7 ms  d1  traversal
        cpu   90.7 / wall   90.7 ms  d2  draw
      self CPU by slice (ms): draw 90.6
G42 cat-shelf [new rt]: frames 91, janky 93.4% | total P50/P90/P95/P99 77/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 91) P50/P90/P99 93.3/121.2/144.5 ms, >16.7 87%, >32 87% | slow UI 21, slow draw 70
FS cat-shelf-new: frames=91 | UI thread as JankStats (vsync→sync done): >32ms 79, >80ms 59, max 145 | total: >32ms 85, >80ms 83, max 225
  FRAME ui=145 total=171 ms at +5703 ms flags=0 [delay 85.9 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 26.4]
  FRAME ui=144 total=165 ms at +3403 ms flags=0 [delay 80.0 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 27.0]
  FRAME ui=138 total=161 ms at +6031 ms flags=0 [delay 78.4 input 0.0 anim 3.2 layout 0.0 draw 0.0 | rt 23.3]
  FRAME ui=132 total=225 ms at +6826 ms flags=0 [delay 93.1 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 92.5]
  FRAME ui=127 total=152 ms at +5858 ms flags=0 [delay 18.5 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 24.5]
  FRAME ui=127 total=167 ms at +6791 ms flags=0 [delay 21.7 input 0.0 anim 0.1 layout 0.0 draw 0.0 | rt 39.5]
  FRAME ui=126 total=148 ms at +2227 ms flags=0 [delay 67.7 input 0.0 anim 0.0 layout 0.0 draw 2.0 | rt 26.0]
  FRAME ui=122 total=216 ms at +6567 ms flags=0 [delay 102.6 input 0.0 anim 0.1 layout 0.0 draw 0.2 | rt 95.0]
   (atrace 9.3 s, pid 11033, 844 main-thread slices, no thread states; offset assumed 0)
TR cat-shelf-new (atrace): doFrame n=101; main-thread CPU per frame: >16ms 73, >32ms 48, >80ms 24, max 114.0 (wall max 114, mostly waiting for the RenderThread: DrawFrame max 114); outside frames: max 5.9 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 114.0 ms (wall 114.0) at +6657 ms | Choreographer#doFrame
      cpu  112.7 / wall  112.7 ms  d1  traversal
        cpu  112.7 / wall  112.7 ms  d2  draw
      self CPU by slice (ms): draw 112.4, Compose:recompose 0.8
  FRAME cpu 112.8 ms (wall 112.8) at +5053 ms | Choreographer#doFrame
      cpu  112.6 / wall  112.6 ms  d1  traversal
        cpu  112.6 / wall  112.6 ms  d2  draw
      self CPU by slice (ms): draw 112.4
  FRAME cpu 109.2 ms (wall 109.2) at +5979 ms | Choreographer#doFrame
      cpu  109.2 / wall  109.2 ms  d1  traversal
        cpu  109.1 / wall  109.1 ms  d2  draw
      self CPU by slice (ms): draw 109.0
  FRAME cpu 105.7 ms (wall 105.7) at +6915 ms | Choreographer#doFrame
      cpu  105.6 / wall  105.6 ms  d1  traversal
        cpu  105.6 / wall  105.6 ms  d2  draw
      self CPU by slice (ms): draw 105.6
  FRAME cpu 102.8 ms (wall 102.8) at +4924 ms | Choreographer#doFrame
      cpu  101.6 / wall  101.6 ms  d1  traversal
        cpu  101.6 / wall  101.6 ms  d2  draw
      self CPU by slice (ms): draw 101.4, Recomposer:animation 1.2
G42 cat-fling [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
FS cat-fling-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 11.0 s, pid , 0 main-thread slices, no thread states; offset assumed 0)
TR cat-fling-base (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
G42 cat-shelf [base rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
FS cat-shelf-base: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (atrace 8.0 s, pid , 0 main-thread slices, no thread states; offset assumed 0)
TR cat-shelf-base (atrace): doFrame n=0; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.0 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
## K-B. The bottom bar: hides on scrolling down, returns on scrolling up and at the top; stays with touch exploration (TalkBack)
BAR 1.2.62: at the top [VISIBLE (y 2190–2232)]; after scrolling down [HIDDEN (not in the tree)] (expected HIDDEN); after scrolling a little up [VISIBLE (y 2190–2232)] (expected VISIBLE)
BAR 1.2.62: hidden [HIDDEN (not in the tree)] → another tab [HIDDEN (not in the tree)] (expected VISIBLE)
BAR 1.2.60 after scrolling down: [VISIBLE (y 2190–2232)] (1.2.60 does not hide it)
BAR with TalkBack: checked on API 36 only (the mouse-wheel scroll needs input scroll of API 33+)
interaction | ver | rounds | frames | janky % | P50 | P90 | P99 | UI P90 | UI P99 | UI >16.7 % | GPU P90
---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 4 | 73 (70–97) | 86 (84–89) | 55 (53–65) | 150 (150–150) | 150 (150–200) | 107 (100–109) | 124 (114–134) | 69 (67–77) | -
cat-shelf | new | 4 | 101 (91–111) | 94 (92–94) | 75 (69–77) | 150 (150–150) | 200 (200–200) | 121 (119–125) | 142 (140–144) | 87 (86–89) | -
cat-fling | base | 4 | 0 (0–0) | 0 (0–0) | - | - | - | - | - | 0 (0–0) | -
cat-shelf | base | 4 | 0 (0–0) | 0 (0–0) | - | - | - | - | - | 0 (0–0) | -
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42k_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42k_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 5 | Първи кадър: медиана 1080 мс, последен 1118 мс | Пълно показване: медиана 1371 мс, последно 1445 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 5" text="Първи кадър: медиана 1080 мс, последен 1118 мс" text="Пълно показване: медиана 1371 мс, последно 1445 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['6176', '7417', '7591', '8568', '8967', '11033']): 101 in 77 groups
       7  E/eglCodecCommon: glUtilsParamSize: unknow param #
       6  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
       6  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       2  W/BasicSecureTextField: 	at go#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bbe#a-c#-#b#a-b#-b#df#a#, generation=#)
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
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9157', '10046', '10219', '10795', '14129']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=39 total=143
== Davey: 4
   davey events=4 max=931ms median=866ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42k_36x

```
part w42k_36x; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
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
first-install catalogue results after 3104 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42k_36x-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42k_36x-new: no hint for the other card at the end of the hub
MEMBER-IN w42k_36x-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3058 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42k_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42k_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42k_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## K. Catalogue: fling (the bottom bar slides away and back in 1.2.62), shelf view — 3 rounds
G42 cat-fling [new r1]: frames 57, janky 98.2% | total P50/P90/P95/P99 300/550/600/650 ms | GPU P50/P90 4950/4950 | UI thread (last 57) P50/P90/P99 211.9/338.1/408.7 ms, >16.7 81%, >32 81% | slow UI 15, slow draw 56
G42 cat-shelf [new r1]: frames 64, janky 100.0% | total P50/P90/P95/P99 250/350/350/400 ms | GPU P50/P90 4950/4950 | UI thread (last 64) P50/P90/P99 196.6/267.0/287.2 ms, >16.7 91%, >32 91% | slow UI 31, slow draw 64
G42 cat-fling [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-shelf [base r1]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-fling [new r2]: frames 88, janky 98.9% | total P50/P90/P95/P99 250/300/350/400 ms | GPU P50/P90 4950/4950 | UI thread (last 88) P50/P90/P99 190.9/245.3/262.6 ms, >16.7 94%, >32 92% | slow UI 53, slow draw 87
G42 cat-shelf [new r2]: frames 48, janky 95.8% | total P50/P90/P95/P99 300/550/550/600 ms | GPU P50/P90 4950/4950 | UI thread (last 48) P50/P90/P99 188.6/398.9/564.0 ms, >16.7 75%, >32 75% | slow UI 16, slow draw 46
G42 cat-fling [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-shelf [base r2]: frames 0, janky 0.0% | total P50/P90/P95/P99 -/-/-/- ms | GPU P50/P90 -/- | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI -, slow draw -
G42 cat-fling [new r3]: frames 70, janky 100.0% | total P50/P90/P95/P99 250/350/350/400 ms | GPU P50/P90 4950/4950 | UI thread (last 70) P50/P90/P99 192.2/264.7/290.9 ms, >16.7 91%, >32 90% | slow UI 33, slow draw 70
G42 cat-shelf [new r3]: frames 58, janky 100.0% | total P50/P90/P95/P99 300/350/400/500 ms | GPU P50/P90 4950/4950 | UI thread (last 58) P50/P90/P99 228.6/276.5/322.3 ms, >16.7 93%, >32 93% | slow UI 21, slow draw 58
G42 cat-fling [base r3]: frames 67, janky 98.5% | total P50/P90/P95/P99 250/400/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 67) P50/P90/P99 143.9/301.2/369.0 ms, >16.7 73%, >32 70% | slow UI 16, slow draw 66
G42 cat-shelf [base r3]: frames 72, janky 100.0% | total P50/P90/P95/P99 250/300/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 72) P50/P90/P99 192.1/228.5/251.9 ms, >16.7 93%, >32 93% | slow UI 41, slow draw 72
## K-T. Once more with a trace
G42 cat-fling [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS cat-fling-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 13.2 s, pid 10188, 7 main-thread slices / 7 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-fling-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 1.4 (wall max 3, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 1.4 ms CPU
G42 cat-shelf [new rt]: frames 0, janky 0.0% | total P50/P90/P95/P99 4950/4950/4950/4950 ms | GPU P50/P90 4950/4950 | UI thread (last 0) P50/P90/P99 -/-/- ms, >16.7 0%, >32 0% | slow UI 0, slow draw 0
FS cat-shelf-new: frames=0 | UI thread as JankStats (vsync→sync done): >32ms 0, >80ms 0, max 0 | total: >32ms 0, >80ms 0, max 0
   (trace 11.5 s, pid 10188, 9 main-thread slices / 9 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-shelf-new (perfetto): doFrame n=1; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 0.1 (wall max 0, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 0.4 ms CPU
G42 cat-fling [base rt]: frames 58, janky 96.5% | total P50/P90/P95/P99 250/400/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 58) P50/P90/P99 126.7/293.8/344.2 ms, >16.7 64%, >32 64% | slow UI 14, slow draw 56
FS cat-fling-base: frames=58 | UI thread as JankStats (vsync→sync done): >32ms 37, >80ms 35, max 389 | total: >32ms 58, >80ms 58, max 584
  FRAME ui=390 total=579 ms at +1167 ms flags=0 [delay 104.6 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 189.6]
  FRAME ui=344 total=521 ms at +6800 ms flags=0 [delay 228.2 input 0.3 anim 1.5 layout 0.0 draw 0.9 | rt 176.9]
  FRAME ui=333 total=546 ms at +8000 ms flags=0 [delay 157.3 input 0.0 anim 0.1 layout 0.0 draw 0.1 | rt 213.4]
  FRAME ui=316 total=556 ms at +9300 ms flags=0 [delay 150.2 input 0.0 anim 0.3 layout 0.0 draw 0.3 | rt 240.9]
  FRAME ui=309 total=488 ms at +8917 ms flags=0 [delay 220.8 input 0.4 anim 0.2 layout 0.0 draw 1.0 | rt 178.7]
  FRAME ui=303 total=574 ms at +6000 ms flags=0 [delay 158.9 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 271.8]
  FRAME ui=294 total=584 ms at +2083 ms flags=0 [delay 166.0 input 0.0 anim 0.4 layout 0.0 draw 0.1 | rt 290.0]
  FRAME ui=283 total=430 ms at +3383 ms flags=0 [delay 0.2 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 147.1]
   (trace 13.8 s, pid 11777, 2151 main-thread slices / 537 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-fling-base (perfetto): doFrame n=94; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 4.4 (wall max 295, mostly waiting for the RenderThread: DrawFrame max 300); outside frames: max 6.1 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 248/cpu 5, ui 182/cpu 4, ui 258/cpu 3, ui 242/cpu 3, ui 200/cpu 3, ui 252/cpu 3, ui 247/cpu 3, ui 344/cpu 3
G42 cat-shelf [base rt]: frames 63, janky 98.4% | total P50/P90/P95/P99 200/300/300/300 ms | GPU P50/P90 4950/4950 | UI thread (last 63) P50/P90/P99 169.1/228.3/251.9 ms, >16.7 87%, >32 84% | slow UI 31, slow draw 62
FS cat-shelf-base: frames=63 | UI thread as JankStats (vsync→sync done): >32ms 53, >80ms 49, max 283 | total: >32ms 63, >80ms 58, max 428
  FRAME ui=282 total=371 ms at +6283 ms flags=0 [delay 110.5 input 0.0 anim 47.2 layout 0.0 draw 0.3 | rt 88.3]
  FRAME ui=252 total=400 ms at +3350 ms flags=0 [delay 139.5 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 148.5]
  FRAME ui=248 total=359 ms at +4750 ms flags=0 [delay 109.2 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 111.3]
  FRAME ui=242 total=428 ms at +2250 ms flags=0 [delay 133.9 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 186.6]
  FRAME ui=239 total=419 ms at +3250 ms flags=0 [delay 80.1 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 180.0]
  FRAME ui=231 total=378 ms at +5267 ms flags=0 [delay 131.9 input 0.1 anim 0.0 layout 0.0 draw 0.3 | rt 147.2]
  FRAME ui=228 total=385 ms at +5167 ms flags=0 [delay 94.0 input 0.0 anim 0.3 layout 0.0 draw 0.0 | rt 156.9]
  FRAME ui=227 total=330 ms at +2500 ms flags=0 [delay 108.1 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 103.3]
   (trace 11.1 s, pid 11777, 1428 main-thread slices / 475 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-shelf-base (perfetto): doFrame n=118; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 4.5 (wall max 178, mostly waiting for the RenderThread: DrawFrame max 173); outside frames: max 2.4 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 129/cpu 5, ui 282/cpu 3, ui 103/cpu 3, ui 204/cpu 3, ui 210/cpu 3, ui 134/cpu 2, ui 216/cpu 2, ui 178/cpu 2
## K-B. The bottom bar: hides on scrolling down, returns on scrolling up and at the top; stays with touch exploration (TalkBack)
BAR 1.2.62: at the top [VISIBLE (y 2253–2295)]; after scrolling down [VISIBLE (y 2253–2295)] (expected HIDDEN); after scrolling a little up [VISIBLE (y 2253–2295)] (expected VISIBLE)
BAR 1.2.62: hidden [VISIBLE (y 2253–2295)] → another tab [VISIBLE (y 2253–2295)] (expected VISIBLE)
BAR 1.2.60 after scrolling down: [VISIBLE (y 2253–2295)] (1.2.60 does not hide it)
WHEEL sanity (no TalkBack): 
BAR after a mouse-wheel scroll, no TalkBack: [VISIBLE (y 2253–2295)]
A11Y service: 12-25 14:29:10.665 13802 13802 I PCA11Y  : connected flags=80
touch exploration true: touchExplorationEnabled=true
BAR with touch exploration (as TalkBack) after a mouse-wheel scroll: [VISIBLE (y 2253–2295)] (expected VISIBLE)
touch exploration false: touchExplorationEnabled=false
interaction | ver | rounds | frames | janky % | P50 | P90 | P99 | UI P90 | UI P99 | UI >16.7 % | GPU P90
---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 4 | 64 (0–88) | 99 (0–100) | 275 (250–4950) | 450 (300–4950) | 525 (400–4950) | 265 (245–338) | 291 (263–409) | 86 (0–94) | 4950 (4950–4950)
cat-shelf | new | 4 | 53 (0–64) | 98 (0–100) | 300 (250–4950) | 450 (350–4950) | 550 (400–4950) | 276 (267–399) | 322 (287–564) | 83 (0–93) | 4950 (4950–4950)
cat-fling | base | 4 | 29 (0–67) | 48 (0–99) | 250 (250–250) | 400 (400–400) | 500 (500–500) | 298 (294–301) | 357 (344–369) | 32 (0–73) | 4950 (4950–4950)
cat-shelf | base | 4 | 32 (0–72) | 49 (0–100) | 225 (200–250) | 300 (300–300) | 300 (300–300) | 228 (228–228) | 252 (252–252) | 44 (0–93) | 4950 (4950–4950)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42k_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42k_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.62-dev (2002200) | Профил: компилиран | Студен старт · 6 | Първи кадър: медиана 1777 мс, последен 1654 мс | Пълно показване: медиана 2126 мс, последно 1919 мс | Топъл старт · 4 | Първи кадър: медиана 434 мс, последен 750 мс | Насечени кадри по екрани 
DIAG SCREEN (scrolled): text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.62-dev (2002200)" text="Профил: компилиран" text="Студен старт · 6" text="Първи кадър: медиана 1777 мс, последен 1654 мс" text="Пълно показване: медиана 2126 мс, последно 1919 мс" text="Топъл старт · 4" text="Първи кадър: медиана 434 мс, последен 750 мс" text="Насечени кадри по екрани" text="catalog: 2,5 % от 558 кадъра · най-бавен 318 мс" text="CPU време на кадъра (без видеокартата): средно 293 мс, най-бавен 739 мс" text="home: 0,0 % от 354 кадъра · най-бавен 609 мс" text="CPU време на кадъра (без в
APP W/E lines (pids ['4702', '6347', '6599', '7635', '8047', '10188']): 544 in 107 groups
     132  W/Codec2Client: query -- param skipped: index = #.
      90  W/ColorUtils: expected specified color aspects (#:#:#:#)
      41  W/HWUI: Image decoding logging dropped!
      33  E/MediaCodec: Media Quality Service not found.
      33  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      33  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       6  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       6  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       6  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       6  W/HWUI: Unknown dataspace #
       6  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@f#dd#
       3  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ro#.l()(r#-map-id-f#e#aeed#ffd#dfbd#
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#a#ab#
       2  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/BasicSecureTextField: 	at go#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       2  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@e#e#d
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#d#d
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=cae#f#e#-#-#a#-#c#-#bb#, generation=#)
       1  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at void qz#.flush()(r#-map-id-f#e#aeed
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4702', '6347', '6599', '7635', '8047', '10188']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=58 total=200
== Davey: 23
   davey events=23 max=1272ms median=843ms
== NativeLink: 6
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
part w42s_28; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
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
first-install catalogue results after 1824 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42s_28-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
(hub38: not on the tab root — back: )
HINT w42s_28-new: no hint for the other card at the end of the hub
MEMBER-IN w42s_28-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1813 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42s_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42s_28-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42s_28-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Членски внос за 2026" text="Платен" content
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## S. Cold start: 6 per build, alternating (am start -W TotalTime)
COLD new: TotalTime ms [ 868 1053 ]; median 868
COLD base: TotalTime ms [ 1480 1293 ]; median 1293
COLD new: TotalTime ms [ 1428 973 ]; median 973
COLD base: TotalTime ms [ 1622 1112 ]; median 1112
COLD new: TotalTime ms [ 1440 1034 ]; median 1034
COLD base: TotalTime ms [ 1336 1201 ]; median 1201
## S-M. Memory after five minutes of use (each build)
POS new: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
MEM 5min-new         PSS=77016KB  Java=10496KB  Native=24964KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=?KB  Views=7 Activities=1
PROCESS new: 12121 alive after 5 min
POS base: my tab [540 2211] home [99 2211] tabs [216 1290 |  | ] card y 684
MEM 5min-base        PSS=116943KB  Java=21328KB  Native=46984KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=?KB  Views=14 Activities=1
PROCESS base: 12258 alive after 5 min
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42s_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42s_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: Settings not found
APP W/E lines (pids ['6373', '7596', '7776', '8802', '9195', '11504', '11586', '11775', '11846', '12042', '12121']): 191 in 77 groups
      11  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      11  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      11  E/eglCodecCommon: glUtilsParamSize: unknow param #
      11  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       4  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at v#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at go#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at j#.invoke(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at zz#.c(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at zz#.invoke(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at nh#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at l#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at wu#.f(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at zz#.e(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at zz#.f(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at xa.invoke(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at qo#.x(Unknown Source:#)
       2  W/BasicSecureTextField: 	at bl#.n(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at h#.j(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at fm#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at zk#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at h#.B(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at ph#.m(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at kh#.V(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9385', '10562', '10732', '11293', '11646', '11714', '11915', '11982', '12181', '12258']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=38 total=133
== Davey: 3
   davey events=3 max=845ms median=710ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w42s_36x

```
part w42s_36x; APK: devRelease 1.2.62 49f433c (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002200; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6250944 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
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
first-install catalogue results after 3162 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42s_36x-new. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42s_36x-new: no hint for the other card at the end of the hub
MEMBER-IN w42s_36x-new: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
STATE new: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2556 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-w42s_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT w42s_36x-base: [text="Член си и на читалището? Добави членската си карта" ]
MEMBER-IN w42s_36x-base: DEMO MEMBER SHOWN: content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Покажи QR кода" text="Докосни картата, за да я обърнеш" text="Добави в бързите настройки" content-desc="Н
STATE base: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
COMPILE new: Success
COMPILE base: Success
## S. Cold start: 6 per build, alternating (am start -W TotalTime)
COLD new: TotalTime ms [ 1745 2584 ]; median 1745
COLD base: TotalTime ms [ 1560 1661 ]; median 1560
COLD new: TotalTime ms [ 1497 1619 ]; median 1497
COLD base: TotalTime ms [ 1702 1555 ]; median 1555
COLD new: TotalTime ms [ 1461 2008 ]; median 1461
COLD base: TotalTime ms [ 1603 1596 ]; median 1596
## S-M. Memory after five minutes of use (each build)
POS new: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
MEM 5min-new         PSS=46513KB  Java=160KB  Native=308KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=74)  RSS=129616KB  Views=7 Activities=1
PROCESS new: 10693 alive after 5 min
POS base: my tab [540 2274] home [100 2274] tabs [214 1355 |  | ] card y 749
MEM 5min-base        PSS=96628KB  Java=15868KB  Native=40512KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=46)  RSS=212396KB  Views=14 Activities=1
PROCESS base: 10844 alive after 5 min
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w42s_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w42s_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60-dev (2002000) | Профил: компилиран | Студен старт · 10 | Първи кадър: медиана 1358 мс, последен 1387 мс | Пълно показване: медиана 1444 мс, последно 1413 мс | Топъл старт · 2 | Първи кадър: медиана 258 мс, последен 267 мс | Насечени кадри по екрани
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60-dev (2002000)" text="Профил: компилиран" text="Студен старт · 10" text="Първи кадър: медиана 1358 мс, последен 1387 мс" text="Пълно показване: медиана 1444 мс, последно 1413 мс" text="Топъл старт · 2" text="Първи кад
APP W/E lines (pids ['4672', '6159', '6400', '7438', '7842', '9937', '10041', '10296', '10375', '10610', '10693']): 789 in 106 groups
     208  W/Codec2Client: query -- param skipped: index = #.
     144  W/ColorUtils: expected specified color aspects (#:#:#:#)
      64  W/HWUI: Image decoding logging dropped!
      52  E/MediaCodec: Media Quality Service not found.
      52  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      52  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      11  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      11  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      11  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      11  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      11  W/HWUI: Unknown dataspace #
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#c
       5  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#d#ee
       3  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=aq#@#b#
       2  W/yavorec.app.dev: Suspending all threads took: #.#ms
       2  W/BasicSecureTextField: 	at go#.a(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at rm#.d(r#-map-id-f#e#aeed#ffd#dfbd#eb#bf#a#e#dc#b#cfe#d#bc#c#b#b#fc:#)
       2  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       2  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@bbaa#d#
       2  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ro#.l()(r#-map-id-f#e#aeed#ffd#dfbd#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#abad#-#dd#-#-a#f#-a#cd#d#, generation=#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8062', '8968', '9156', '9696', '10118', '10209', '10456', '10534', '10769', '10844']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=64 total=319
== Davey: 69
   davey events=69 max=1061ms median=731ms
== NativeLink: 10
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

