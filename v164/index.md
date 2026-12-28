# 1.2.64 386db370 (wave44/integ) against 1.2.63 (7219eb2b) on a weak emulator: functional pass and performance

1.2.64 (wave44/integ 5bfa4c72: Sofia Sans +1 sp, 10 icons, three micro motions, the Canvas „living book“) against the released
1.2.63 (7219eb2b), on emulators with 2 cores (API 26 / 28 with 1.5–2 GB, API 36 with 2 GB), software GPU. Both builds devRelease
org.chyavorec.app.dev (R8, the baseline profile, speed-profile after the first start), x86_64, throwaway key, with
w38-devstamp.py --member: the demo reader (DemoInvLibServices — holds and renewals never leave the app) and the demo member
(TestMemberDemo inside the app). Each build is installed and measured alone; the demo reader and member are asserted before
any measurement (SIGNED-IN lines). The catalogue's slow network is the emulator's own (`adb emu network speed edge` + `delay gprs`);
katalog.json is a public read-only GET. „Only the catalogue cache“ = databases/catalog-index.db* and the four catalog:* files of
no_backup/cache/public. Motion and idle verdicts come from screenshots and gfxinfo (no uiautomator in the 5 s before an idle
count). The book in the catalogue is found in screenshots by its burgundy cover in the middle of the screen (w44p.py book; the
large book ≈ 5–9 % of the middle, the small one ≈ 1–3 %); 1.2.63 shows the Lottie page_flip instead (its frames are the baseline).
Performance tables: valid rows of rounds 1–3 (P50/P90/P99, main-thread work, RenderThread), as in v162perf.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 52263516552 @ aafc4f7). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| p4f_28 | COMPLETE; part=p4f_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| p4f_36x | COMPLETE; part=p4f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| p4k_28 | COMPLETE; part=p4k_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| p4k_36x | COMPLETE; part=p4k_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| p4m_28 | COMPLETE; part=p4m_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| p4m_36x | COMPLETE; part=p4m_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| p4s_28 | COMPLETE; part=p4s_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| p4s_36x | COMPLETE; part=p4s_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| s45_36x | COMPLETE; part=s45_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| v4a_26 | COMPLETE; part=v4a_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| v4a_36x | COMPLETE; part=v4a_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| v4b_26 | COMPLETE; part=v4b_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| v4b_36x | COMPLETE; part=v4b_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| v4c_26 | COMPLETE; part=v4c_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| v4c_36x | COMPLETE; part=v4c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| v4d_26 | COMPLETE; part=v4d_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| v4d_36x | COMPLETE; part=v4d_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| v4f_26 | COMPLETE; part=v4f_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| v4f_36x | COMPLETE; part=v4f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
devDebug 1.2.64 a71e561 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2002400, w39-devstamp.py (real site news; yavora demo: /api/javora answered inside the app, the network guard; no FLAG_SECURE, demo reader Тихомир))
app-devstamp.apk 33594774 bytes
helper.apk 25115 bytes
```


### APK size, 1.2.61 against 1.2.58 (same build setup)


## p4f_28

```
part p4f_28; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## F — new alone: the catalogue first load (slow network), 3 × large (pm clear) and 3 × small (catalogue cache cleared)
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r1] valid: frames 270, janky 98.9% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 169.5/208.4/256.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.6/2.0 (layout P90 0.1) | RenderThread P50/P90 97.7/160.9 ms | slow UI 107, slow draw 253
  burst catload-large-r1 (24 frames): BOOK: not seen in 24 frames (max 0.3% in 3250.png)
      t=0.0s book 0.1%   t=2.2s book 0.3%   t=3.2s book 0.3%   t=4.2s book 0.3%   t=5.3s book 0.3%   t=6.2s book 0.3%   t=7.4s book 0.3%   t=8.5s book 0.3%   t=9.7s book 0.3%   t=10.6s book 0.3%   t=11.6s book 0.3%   t=12.7s book 0.3%   t=13.7s book 0.3%   t=14.6s book 0.3%   t=15.7s book 0.3%   t=16.6s book 0.3%   t=17.6s book 0.3%   t=18.5s book 0.3%   t=19.4s book 0.3%   t=20.4s book 0.3%   t=21.5s book 0.3%   t=22.5s book 0.3%   t=23.2s book 0.3%   t=24.2s book 0.3% 
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 catload-small [new r1] valid: frames 277, janky 100.0% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 177.1/226.8/283.4 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.9/2.8 (layout P90 0.1) | RenderThread P50/P90 104.0/159.9 ms | slow UI 138, slow draw 270
  burst catload-small-r1 (25 frames): BOOK: not seen in 25 frames (max 0.1% in 24.png)
      t=0.0s book 0.1%   t=1.3s book 0.0%   t=2.3s book 0.0%   t=3.4s book 0.0%   t=4.5s book 0.0%   t=5.5s book 0.0%   t=6.9s book 0.0%   t=8.0s book 0.0%   t=8.9s book 0.0%   t=9.9s book 0.0%   t=10.9s book 0.0%   t=12.0s book 0.0%   t=13.0s book 0.0%   t=13.9s book 0.0%   t=15.0s book 0.0%   t=15.9s book 0.0%   t=16.7s book 0.0%   t=17.8s book 0.0%   t=18.7s book 0.0%   t=19.7s book 0.0%   t=20.6s book 0.0%   t=21.5s book 0.0%   t=22.5s book 0.0%   t=23.5s book 0.0%   t=24.4s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r2] valid: frames 276, janky 99.6% | total P50/P90/P95/P99 150/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 168.1/198.3/245.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.7/3.9 (layout P90 0.1) | RenderThread P50/P90 101.7/154.1 ms | slow UI 120, slow draw 269
  burst catload-large-r2 (25 frames): BOOK: not seen in 25 frames (max 0.3% in 2613.png)
      t=0.0s book 0.1%   t=1.7s book 0.3%   t=2.6s book 0.3%   t=3.5s book 0.3%   t=4.5s book 0.3%   t=5.5s book 0.3%   t=6.6s book 0.3%   t=7.6s book 0.3%   t=8.4s book 0.3%   t=9.3s book 0.3%   t=10.4s book 0.3%   t=11.3s book 0.3%   t=12.2s book 0.3%   t=13.2s book 0.3%   t=14.3s book 0.3%   t=15.1s book 0.3%   t=16.2s book 0.3%   t=17.0s book 0.3%   t=17.9s book 0.3%   t=18.8s book 0.3%   t=19.8s book 0.3%   t=20.9s book 0.3%   t=21.8s book 0.3%   t=22.9s book 0.3%   t=23.9s book 0.3% 
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 catload-small [new r2] valid: frames 273, janky 99.6% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 178.3/215.6/254.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 1.1/3.5 (layout P90 0.1) | RenderThread P50/P90 99.2/162.0 ms | slow UI 133, slow draw 267
  burst catload-small-r2 (26 frames): BOOK: not seen in 26 frames (max 0.1% in 24.png)
      t=0.0s book 0.1%   t=1.8s book 0.0%   t=2.9s book 0.0%   t=3.8s book 0.0%   t=4.8s book 0.0%   t=5.7s book 0.0%   t=6.6s book 0.0%   t=7.4s book 0.0%   t=8.4s book 0.0%   t=9.3s book 0.0%   t=10.3s book 0.0%   t=11.2s book 0.0%   t=12.1s book 0.0%   t=13.0s book 0.0%   t=13.9s book 0.0%   t=14.8s book 0.0%   t=15.7s book 0.0%   t=16.6s book 0.0%   t=17.6s book 0.0%   t=18.6s book 0.0%   t=19.5s book 0.0%   t=20.4s book 0.0%   t=21.4s book 0.0%   t=22.4s book 0.0%   t=23.3s book 0.0%   t=24.2s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r3] valid: frames 281, janky 99.3% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 167.0/206.5/250.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.6/2.3 (layout P90 0.1) | RenderThread P50/P90 96.6/160.5 ms | slow UI 107, slow draw 266
  burst catload-large-r3 (25 frames): BOOK: seen in 1/25 frames, first t=1.6s, last t=1.6s; most in 1582.png (5.3%); last frame 0.3% at t=24.2s
      t=0.0s book 0.1%   t=1.6s book 5.3%  ← book   t=2.6s book 0.3%   t=3.7s book 0.3%   t=4.7s book 0.3%   t=5.7s book 0.3%   t=6.6s book 0.3%   t=7.6s book 0.3%   t=8.6s book 0.3%   t=9.7s book 0.3%   t=10.6s book 0.3%   t=11.7s book 0.3%   t=12.6s book 0.3%   t=13.5s book 0.3%   t=14.5s book 0.3%   t=15.5s book 0.3%   t=16.5s book 0.3%   t=17.5s book 0.3%   t=18.3s book 0.3%   t=19.1s book 0.3%   t=20.2s book 0.3%   t=21.2s book 0.3%   t=22.1s book 0.3%   t=23.0s book 0.3%   t=24.2s book 0.3% 
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 catload-small [new r3] valid: frames 271, janky 100.0% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 177.7/222.5/271.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 1.0/2.7 (layout P90 0.1) | RenderThread P50/P90 103.3/160.9 ms | slow UI 130, slow draw 263
  burst catload-small-r3 (26 frames): BOOK: not seen in 26 frames (max 0.1% in 25.png)
      t=0.0s book 0.1%   t=1.4s book 0.0%   t=2.3s book 0.0%   t=3.7s book 0.0%   t=4.8s book 0.0%   t=5.7s book 0.0%   t=6.7s book 0.0%   t=7.6s book 0.0%   t=8.7s book 0.0%   t=9.6s book 0.0%   t=10.4s book 0.0%   t=11.4s book 0.0%   t=12.4s book 0.0%   t=13.2s book 0.0%   t=14.1s book 0.0%   t=15.1s book 0.0%   t=16.1s book 0.0%   t=16.8s book 0.0%   t=17.8s book 0.0%   t=18.8s book 0.0%   t=19.6s book 0.0%   t=20.5s book 0.0%   t=21.5s book 0.0%   t=22.5s book 0.0%   t=23.3s book 0.0%   t=24.1s book 0.0% 
  network full: OK / OK
## F — base alone: the catalogue first load (slow network), 3 × large (pm clear) and 3 × small (catalogue cache cleared)
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r1] valid: frames 292, janky 100.0% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 168.8/201.9/245.0 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.6/3.0 (layout P90 0.1) | RenderThread P50/P90 110.3/151.7 ms | slow UI 148, slow draw 279
  burst catload-large-r1 (25 frames): BOOK: not seen in 49 frames (max 0.3% in 3250.png)
      t=0.0s book 0.1%   t=0.0s book 0.1%   t=1.8s book 0.0%   t=2.2s book 0.3%   t=3.0s book 0.1%   t=3.2s book 0.3%   t=4.2s book 0.1%   t=4.2s book 0.3%   t=5.2s book 0.1%   t=5.3s book 0.3%   t=6.1s book 0.1%   t=6.2s book 0.3%   t=7.2s book 0.1%   t=7.4s book 0.3%   t=8.0s book 0.1%   t=8.5s book 0.3%   t=9.1s book 0.1%   t=9.7s book 0.3%   t=10.1s book 0.1%   t=10.6s book 0.3%   t=11.0s book 0.1%   t=11.6s book 0.3%   t=12.0s book 0.1%   t=12.7s book 0.3%   t=12.9s book 0.1%   t=13.7s book 0.3%   t=13.9s book 0.1%   t=14.6s book 0.3%   t=14.8s book 0.1%   t=15.6s book 0.1%   t=15.7s book 0.3%   t=16.6s book 0.3%   t=16.8s book 0.1%   t=17.6s book 0.3%   t=17.7s book 0.1%   t=18.5s book 0.1%   t=18.5s book 0.3%   t=19.4s book 0.3%   t=19.5s book 0.1%   t=20.4s book 0.3% 
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 catload-small [base r1] valid: frames 283, janky 100.0% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 164.2/202.2/243.8 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.7/3.6 (layout P90 0.1) | RenderThread P50/P90 102.3/155.2 ms | slow UI 144, slow draw 270
  burst catload-small-r1 (25 frames): BOOK: not seen in 50 frames (max 0.1% in 29.png)
      t=0.0s book 0.1%   t=0.0s book 0.1%   t=1.3s book 0.0%   t=1.4s book 0.0%   t=2.3s book 0.0%   t=2.4s book 0.1%   t=3.4s book 0.1%   t=3.4s book 0.0%   t=4.3s book 0.1%   t=4.5s book 0.0%   t=5.3s book 0.1%   t=5.5s book 0.0%   t=6.2s book 0.1%   t=6.9s book 0.0%   t=7.1s book 0.1%   t=8.0s book 0.0%   t=8.2s book 0.1%   t=8.9s book 0.0%   t=9.2s book 0.1%   t=9.9s book 0.0%   t=10.3s book 0.1%   t=10.9s book 0.0%   t=11.1s book 0.1%   t=12.0s book 0.0%   t=12.1s book 0.1%   t=13.0s book 0.0%   t=13.0s book 0.1%   t=13.9s book 0.0%   t=14.0s book 0.1%   t=15.0s book 0.0%   t=15.1s book 0.1%   t=15.9s book 0.0%   t=16.0s book 0.1%   t=16.7s book 0.0%   t=16.9s book 0.1%   t=17.8s book 0.0%   t=18.0s book 0.1%   t=18.7s book 0.0%   t=19.1s book 0.1%   t=19.7s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r2] valid: frames 294, janky 100.0% | total P50/P90/P95/P99 150/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 167.9/211.4/241.5 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.6/1.1 (layout P90 0.1) | RenderThread P50/P90 95.3/152.7 ms | slow UI 142, slow draw 279
  burst catload-large-r2 (26 frames): BOOK: not seen in 51 frames (max 0.3% in 2613.png)
      t=0.0s book 0.1%   t=0.0s book 0.1%   t=1.5s book 0.0%   t=1.7s book 0.3%   t=2.4s book 0.1%   t=2.6s book 0.3%   t=3.5s book 0.3%   t=3.6s book 0.1%   t=4.5s book 0.3%   t=4.7s book 0.1%   t=5.5s book 0.3%   t=5.7s book 0.1%   t=6.6s book 0.3%   t=6.8s book 0.1%   t=7.6s book 0.3%   t=7.6s book 0.1%   t=8.4s book 0.3%   t=8.8s book 0.1%   t=9.3s book 0.3%   t=9.8s book 0.1%   t=10.4s book 0.3%   t=10.6s book 0.1%   t=11.3s book 0.3%   t=11.5s book 0.1%   t=12.2s book 0.3%   t=12.5s book 0.1%   t=13.2s book 0.3%   t=13.5s book 0.1%   t=14.3s book 0.3%   t=14.5s book 0.1%   t=15.1s book 0.3%   t=15.4s book 0.1%   t=16.2s book 0.3%   t=16.3s book 0.1%   t=17.0s book 0.3%   t=17.2s book 0.1%   t=17.9s book 0.3%   t=18.1s book 0.1%   t=18.8s book 0.3%   t=19.0s book 0.1% 
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 catload-small [base r2] valid: frames 290, janky 99.7% | total P50/P90/P95/P99 150/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 168.2/205.8/257.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.6/2.7 (layout P90 0.1) | RenderThread P50/P90 97.8/153.6 ms | slow UI 139, slow draw 278
  burst catload-small-r2 (26 frames): BOOK: not seen in 52 frames (max 0.1% in 27.png)
      t=0.0s book 0.1%   t=0.0s book 0.1%   t=1.4s book 0.0%   t=1.8s book 0.0%   t=2.4s book 0.1%   t=2.9s book 0.0%   t=3.5s book 0.1%   t=3.8s book 0.0%   t=4.6s book 0.1%   t=4.8s book 0.0%   t=5.7s book 0.0%   t=5.8s book 0.1%   t=6.6s book 0.0%   t=6.9s book 0.1%   t=7.4s book 0.0%   t=7.6s book 0.1%   t=8.4s book 0.0%   t=8.6s book 0.1%   t=9.3s book 0.0%   t=9.5s book 0.1%   t=10.3s book 0.0%   t=10.3s book 0.1%   t=11.2s book 0.0%   t=11.2s book 0.1%   t=12.1s book 0.0%   t=12.3s book 0.1%   t=13.0s book 0.0%   t=13.3s book 0.1%   t=13.9s book 0.0%   t=14.2s book 0.1%   t=14.8s book 0.0%   t=15.2s book 0.1%   t=15.7s book 0.0%   t=16.2s book 0.1%   t=16.6s book 0.0%   t=17.1s book 0.1%   t=17.6s book 0.0%   t=18.0s book 0.1%   t=18.6s book 0.0%   t=19.0s book 0.1% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r3] valid: frames 272, janky 99.6% | total P50/P90/P95/P99 150/300/350/400 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 179.7/229.1/295.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.7/2.7 (layout P90 0.1) | RenderThread P50/P90 118.9/166.0 ms | slow UI 144, slow draw 265
  burst catload-large-r3 (25 frames): BOOK: seen in 1/50 frames, first t=1.6s, last t=1.6s; most in 1582.png (5.3%); last frame 0.1% at t=24.3s
      t=0.0s book 0.1%   t=0.0s book 0.1%   t=1.4s book 0.0%   t=1.6s book 5.3%  ← book   t=2.4s book 0.1%   t=2.6s book 0.3%   t=3.6s book 0.1%   t=3.7s book 0.3%   t=4.6s book 0.1%   t=4.7s book 0.3%   t=5.6s book 0.1%   t=5.7s book 0.3%   t=6.6s book 0.1%   t=6.6s book 0.3%   t=7.6s book 0.3%   t=7.6s book 0.1%   t=8.5s book 0.1%   t=8.6s book 0.3%   t=9.4s book 0.1%   t=9.7s book 0.3%   t=10.3s book 0.1%   t=10.6s book 0.3%   t=11.3s book 0.1%   t=11.7s book 0.3%   t=12.3s book 0.1%   t=12.6s book 0.3%   t=13.3s book 0.1%   t=13.5s book 0.3%   t=14.1s book 0.1%   t=14.5s book 0.3%   t=15.2s book 0.1%   t=15.5s book 0.3%   t=16.3s book 0.1%   t=16.5s book 0.3%   t=17.3s book 0.1%   t=17.5s book 0.3%   t=18.3s book 0.1%   t=18.3s book 0.3%   t=19.1s book 0.1%   t=19.1s book 0.3% 
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 catload-small [base r3] valid: frames 277, janky 100.0% | total P50/P90/P95/P99 150/300/300/400 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 182.0/236.2/309.0 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.7/2.1 (layout P90 0.1) | RenderThread P50/P90 113.3/159.0 ms | slow UI 141, slow draw 266
  burst catload-small-r3 (26 frames): BOOK: not seen in 52 frames (max 0.1% in 30.png)
      t=0.0s book 0.1%   t=0.0s book 0.1%   t=1.4s book 0.0%   t=1.8s book 0.1%   t=2.3s book 0.0%   t=3.1s book 0.1%   t=3.7s book 0.0%   t=3.9s book 0.1%   t=4.8s book 0.0%   t=4.9s book 0.1%   t=5.7s book 0.0%   t=5.8s book 0.1%   t=6.5s book 0.1%   t=6.7s book 0.0%   t=7.4s book 0.1%   t=7.6s book 0.0%   t=8.3s book 0.1%   t=8.7s book 0.0%   t=9.3s book 0.1%   t=9.6s book 0.0%   t=10.1s book 0.1%   t=10.4s book 0.0%   t=11.0s book 0.1%   t=11.4s book 0.0%   t=11.8s book 0.1%   t=12.4s book 0.0%   t=12.6s book 0.1%   t=13.2s book 0.0%   t=13.6s book 0.1%   t=14.1s book 0.0%   t=14.6s book 0.1%   t=15.1s book 0.0%   t=15.8s book 0.1%   t=16.1s book 0.0%   t=16.8s book 0.0%   t=16.9s book 0.1%   t=17.8s book 0.0%   t=18.0s book 0.1%   t=18.8s book 0.0%   t=19.0s book 0.1% 
  network full: OK / OK
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
catload-large | new | 3/3 | 276 (270–281) | 99 (99–100) | 150 (150–150) | 300 (300–300) | 350 (300–350) | 206 (198–208) | 100 (100–100) | 0.6 (0.6–0.7) | 2.3 (2.0–3.9) | 0.1 (0.1–0.1) | 160 (154–161)
catload-small | new | 3/3 | 273 (271–277) | 100 (100–100) | 150 (150–150) | 300 (300–300) | 350 (350–350) | 222 (216–227) | 100 (100–100) | 1.0 (0.9–1.1) | 2.8 (2.7–3.5) | 0.1 (0.1–0.1) | 161 (160–162)
catload-large | base | 3/3 | 292 (272–294) | 100 (100–100) | 150 (150–150) | 300 (300–300) | 350 (300–400) | 211 (202–229) | 100 (100–100) | 0.6 (0.6–0.7) | 2.7 (1.1–3.0) | 0.1 (0.1–0.1) | 153 (152–166)
catload-small | base | 3/3 | 283 (277–290) | 100 (100–100) | 150 (150–150) | 300 (300–300) | 350 (300–400) | 206 (202–236) | 100 (100–100) | 0.7 (0.6–0.7) | 2.7 (2.1–3.6) | 0.1 (0.1–0.1) | 155 (154–159)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4f_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4f_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 12 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 1395 мс, последен 1469 мс | Пълно показване: медиана 17053 мс, последно 32785 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 1395 мс, последен 1469 мс" text="Пълно показване: медиана 17053 мс, последно 32785 мс" text="Няма записани грешки." content-desc="
APP W/E lines (pids ['6097', '8061', '9176', '10281', '11329', '12405', '13615', '14734', '15835', '16871', '17915', '18947']): 62 in 14 groups
      15  E/eglCodecCommon: glUtilsParamSize: unknow param #
      12  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      12  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=e#b#c#-f#-#d-#-#d#a#c#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#b#d#d-#e#-#-b#-cf#ebee#e#, generation=#)
       1  W/ConnectivityManager.CallbackHandler: callback not found for CALLBACK_AVAILABLE message
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#adf#f-#a#-#a#-beb#-#c#cfc#, generation=#)
       1  W/yavorec.app.de: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object sx#.getValue()(r#-map-id
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#-ee#-#f#e-b#-#f#b#fba, generation=#)
       1  W/yavorec.app.de: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void java.lang.Thread.unpark$()(Thread.ja
       1  W/yavorec.app.de: Long monitor contention with owner DefaultDispatcher-worker-# (#) at long android.content.res.AssetManager.nat
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#e-#f#f-#-#a-#a#c#eb#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#dfcbf#-c#-#e#-#ef-#a#ca#d#, generation=#)
contact sheets: 13 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6097', '8061', '9176', '10281', '11329', '12405', '13615', '14734', '15835', '16871', '17915', '18947']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 19
   skipped-frames events=19 max=53 total=711
== Davey: 24
   davey events=24 max=1398ms median=811ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'SIGNAL': 1} → crashes.txt
```

## p4f_36x

```
part p4f_36x; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
simpleperf: simpleperf I command.cpp:262] Simpleperf version 1.build.13894323
DEVICE: sdk_gphone64_x86_64 API 36; cpus 2; MemTotal 2532304 kB; emulation EGL
## F — new alone: the catalogue first load (slow network), 3 × large (pm clear) and 3 × small (catalogue cache cleared)
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r1] valid: frames 10, janky 100.0% | total P50/P90/P95/P99 300/950/950/950 ms | GPU P50/P90 4950/4950 | UI thread (last 8) P50/P90/P99 474.2/558.5/683.9 ms, >16.7 62%, >32 62% | main-thread work P50/P90 15.9/297.3 (layout P90 0.0) | RenderThread P50/P90 262.7/540.5 ms | slow UI 8, slow draw 10
  burst catload-large-r1 (38 frames): BOOK: seen in 1/38 frames, first t=0.0s, last t=0.0s; most in 20.png (6.2%); last frame 0.0% at t=24.8s
      t=0.0s book 6.2%  ← book   t=1.6s book 0.0%   t=2.9s book 0.0%   t=3.5s book 0.0%   t=4.2s book 0.0%   t=5.5s book 0.0%   t=6.2s book 0.0%   t=7.5s book 0.0%   t=8.4s book 0.0%   t=9.4s book 0.0%   t=10.2s book 0.0%   t=10.8s book 0.0%   t=11.3s book 0.0%   t=12.1s book 0.0%   t=13.3s book 0.0%   t=14.2s book 0.0%   t=14.9s book 0.0%   t=15.7s book 0.0%   t=16.4s book 0.0%   t=17.3s book 0.0%   t=17.9s book 0.0%   t=18.4s book 0.0%   t=19.0s book 0.0%   t=19.4s book 0.0%   t=20.0s book 0.0%   t=20.4s book 0.0%   t=20.8s book 0.0%   t=21.2s book 0.0%   t=21.6s book 0.0%   t=21.9s book 0.0%   t=22.3s book 0.0%   t=22.6s book 0.0%   t=23.0s book 0.0%   t=23.4s book 0.0%   t=23.7s book 0.0%   t=24.1s book 0.0%   t=24.5s book 0.0%   t=24.8s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [new r1] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 350/450/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 299.2/473.6/549.4 ms, >16.7 80%, >32 80% | main-thread work P50/P90 6.5/74.7 (layout P90 0.1) | RenderThread P50/P90 227.3/337.1 ms | slow UI 13, slow draw 17
  burst catload-small-r1 (69 frames): BOOK: seen in 1/69 frames, first t=0.0s, last t=0.0s; most in 44.png (2.4%); last frame 0.0% at t=24.9s
      t=0.0s book 2.4%  ← book   t=1.1s book 0.0%   t=1.8s book 0.0%   t=2.4s book 0.0%   t=2.9s book 0.0%   t=3.2s book 0.0%   t=3.6s book 0.0%   t=3.9s book 0.0%   t=4.3s book 0.0%   t=4.6s book 0.0%   t=5.0s book 0.0%   t=5.3s book 0.0%   t=5.6s book 0.0%   t=6.0s book 0.0%   t=6.3s book 0.0%   t=6.6s book 0.0%   t=7.0s book 0.0%   t=7.3s book 0.0%   t=7.6s book 0.0%   t=8.0s book 0.0%   t=8.3s book 0.0%   t=8.7s book 0.0%   t=9.0s book 0.0%   t=9.4s book 0.0%   t=9.8s book 0.0%   t=10.1s book 0.0%   t=10.4s book 0.0%   t=10.8s book 0.0%   t=11.1s book 0.0%   t=11.5s book 0.0%   t=11.8s book 0.0%   t=12.1s book 0.0%   t=12.5s book 0.0%   t=12.8s book 0.0%   t=13.2s book 0.0%   t=13.5s book 0.0%   t=13.9s book 0.0%   t=14.2s book 0.0%   t=14.6s book 0.0%   t=14.9s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r2] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 300/550/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 276.2/327.9/373.3 ms, >16.7 84%, >32 84% | main-thread work P50/P90 5.6/44.2 (layout P90 0.1) | RenderThread P50/P90 208.2/348.8 ms | slow UI 13, slow draw 20
  burst catload-large-r2 (62 frames): BOOK: seen in 1/62 frames, first t=0.0s, last t=0.0s; most in 22.png (10.7%); last frame 0.0% at t=24.7s
      t=0.0s book 10.7%  ← book   t=1.2s book 0.0%   t=2.2s book 0.0%   t=2.6s book 0.0%   t=3.0s book 0.0%   t=3.3s book 0.0%   t=3.7s book 0.0%   t=4.1s book 0.0%   t=4.4s book 0.0%   t=4.8s book 0.0%   t=5.2s book 0.0%   t=5.6s book 0.0%   t=5.9s book 0.0%   t=6.3s book 0.0%   t=6.7s book 0.0%   t=7.1s book 0.0%   t=7.4s book 0.0%   t=7.8s book 0.0%   t=8.2s book 0.0%   t=8.7s book 0.0%   t=9.3s book 0.0%   t=9.8s book 0.0%   t=10.3s book 0.0%   t=10.7s book 0.0%   t=11.1s book 0.0%   t=11.5s book 0.0%   t=11.9s book 0.0%   t=12.2s book 0.0%   t=12.6s book 0.0%   t=12.9s book 0.0%   t=13.3s book 0.0%   t=13.7s book 0.0%   t=14.0s book 0.0%   t=14.4s book 0.0%   t=14.7s book 0.0%   t=15.1s book 0.0%   t=15.4s book 0.0%   t=15.8s book 0.0%   t=16.1s book 0.0%   t=16.4s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [new r2] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 400/550/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 274.6/468.7/483.5 ms, >16.7 87%, >32 80% | main-thread work P50/P90 10.1/52.1 (layout P90 0.0) | RenderThread P50/P90 196.7/371.0 ms | slow UI 13, slow draw 16
  burst catload-small-r2 (65 frames): BOOK: seen in 1/65 frames, first t=0.0s, last t=0.0s; most in 37.png (6.2%); last frame 0.0% at t=24.9s
      t=0.0s book 6.2%  ← book   t=1.3s book 0.0%   t=2.4s book 0.0%   t=2.8s book 0.0%   t=3.2s book 0.0%   t=3.5s book 0.0%   t=3.9s book 0.0%   t=4.3s book 0.0%   t=4.6s book 0.0%   t=5.0s book 0.0%   t=5.4s book 0.0%   t=5.7s book 0.0%   t=6.1s book 0.0%   t=6.5s book 0.0%   t=6.8s book 0.0%   t=7.2s book 0.0%   t=7.5s book 0.0%   t=7.9s book 0.0%   t=8.2s book 0.0%   t=8.6s book 0.0%   t=9.0s book 0.0%   t=9.4s book 0.0%   t=9.8s book 0.0%   t=10.2s book 0.0%   t=10.6s book 0.0%   t=10.9s book 0.0%   t=11.3s book 0.0%   t=11.6s book 0.0%   t=12.0s book 0.0%   t=12.3s book 0.0%   t=12.7s book 0.0%   t=13.0s book 0.0%   t=13.4s book 0.0%   t=13.7s book 0.0%   t=14.1s book 0.0%   t=14.4s book 0.0%   t=14.8s book 0.0%   t=15.2s book 0.0%   t=15.5s book 0.0%   t=15.9s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r3] valid: frames 15, janky 100.0% | total P50/P90/P95/P99 200/500/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 114.3/653.1/721.4 ms, >16.7 62%, >32 62% | main-thread work P50/P90 5.5/178.1 (layout P90 0.0) | RenderThread P50/P90 189.1/294.8 ms | slow UI 6, slow draw 15
  burst catload-large-r3 (67 frames): BOOK: seen in 1/67 frames, first t=0.0s, last t=0.0s; most in 17.png (10.7%); last frame 0.0% at t=24.8s
      t=0.0s book 10.7%  ← book   t=1.3s book 0.0%   t=1.9s book 0.0%   t=2.3s book 0.0%   t=2.6s book 0.0%   t=3.0s book 0.0%   t=3.3s book 0.0%   t=3.7s book 0.0%   t=4.0s book 0.0%   t=4.3s book 0.0%   t=4.7s book 0.0%   t=5.0s book 0.0%   t=5.4s book 0.0%   t=5.8s book 0.0%   t=6.1s book 0.0%   t=6.5s book 0.0%   t=6.8s book 0.0%   t=7.2s book 0.0%   t=7.5s book 0.0%   t=7.9s book 0.0%   t=8.2s book 0.0%   t=8.6s book 0.0%   t=9.0s book 0.0%   t=9.4s book 0.0%   t=9.7s book 0.0%   t=10.1s book 0.0%   t=10.5s book 0.0%   t=10.8s book 0.0%   t=11.2s book 0.0%   t=11.6s book 0.0%   t=11.9s book 0.0%   t=12.3s book 0.0%   t=12.6s book 0.0%   t=13.0s book 0.0%   t=13.3s book 0.0%   t=13.7s book 0.0%   t=14.0s book 0.0%   t=14.4s book 0.0%   t=14.7s book 0.0%   t=15.1s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [new r3] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 350/550/700/700 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 237.8/364.7/412.0 ms, >16.7 92%, >32 92% | main-thread work P50/P90 16.1/139.5 (layout P90 0.1) | RenderThread P50/P90 263.3/357.0 ms | slow UI 9, slow draw 14
  burst catload-small-r3 (68 frames): BOOK: seen in 1/68 frames, first t=0.0s, last t=0.0s; most in 17.png (2.4%); last frame 0.0% at t=24.9s
      t=0.0s book 2.4%  ← book   t=1.0s book 0.0%   t=2.0s book 0.0%   t=2.4s book 0.0%   t=2.7s book 0.0%   t=3.1s book 0.0%   t=3.4s book 0.0%   t=3.8s book 0.0%   t=4.1s book 0.0%   t=4.5s book 0.0%   t=4.8s book 0.0%   t=5.2s book 0.0%   t=5.5s book 0.0%   t=5.9s book 0.0%   t=6.2s book 0.0%   t=6.6s book 0.0%   t=6.9s book 0.0%   t=7.3s book 0.0%   t=7.6s book 0.0%   t=7.9s book 0.0%   t=8.3s book 0.0%   t=8.7s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.8s book 0.0%   t=10.2s book 0.0%   t=10.5s book 0.0%   t=10.9s book 0.0%   t=11.2s book 0.0%   t=11.5s book 0.0%   t=11.9s book 0.0%   t=12.2s book 0.0%   t=12.6s book 0.0%   t=12.9s book 0.0%   t=13.3s book 0.0%   t=13.6s book 0.0%   t=14.0s book 0.0%   t=14.3s book 0.0%   t=14.7s book 0.0%   t=15.0s book 0.0% 
  network full: OK / OK
## F — base alone: the catalogue first load (slow network), 3 × large (pm clear) and 3 × small (catalogue cache cleared)
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r1] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 300/500/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 268.1/452.2/459.7 ms, >16.7 88%, >32 88% | main-thread work P50/P90 14.9/91.4 (layout P90 0.0) | RenderThread P50/P90 222.0/354.6 ms | slow UI 15, slow draw 18
  burst catload-large-r1 (67 frames): BOOK: seen in 2/105 frames, first t=0.0s, last t=0.0s; most in 32.png (6.2%); last frame 0.0% at t=25.0s
      t=0.0s book 6.2%  ← book   t=0.0s book 6.2%  ← book   t=1.2s book 0.0%   t=1.6s book 0.0%   t=1.8s book 0.0%   t=2.7s book 0.0%   t=2.9s book 0.0%   t=3.1s book 0.0%   t=3.4s book 0.0%   t=3.5s book 0.0%   t=3.8s book 0.0%   t=4.1s book 0.0%   t=4.2s book 0.0%   t=4.5s book 0.0%   t=4.8s book 0.0%   t=5.2s book 0.0%   t=5.5s book 0.0%   t=5.5s book 0.0%   t=5.8s book 0.0%   t=6.2s book 0.0%   t=6.2s book 0.0%   t=6.6s book 0.0%   t=6.9s book 0.0%   t=7.3s book 0.0%   t=7.5s book 0.0%   t=7.6s book 0.0%   t=8.0s book 0.0%   t=8.3s book 0.0%   t=8.4s book 0.0%   t=8.7s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.5s book 0.0%   t=9.9s book 0.0%   t=10.2s book 0.0%   t=10.2s book 0.0%   t=10.6s book 0.0%   t=10.8s book 0.0%   t=11.0s book 0.0%   t=11.3s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [base r1] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 350/550/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 264.1/533.1/546.2 ms, >16.7 87%, >32 80% | main-thread work P50/P90 13.4/50.5 (layout P90 0.1) | RenderThread P50/P90 219.0/362.2 ms | slow UI 14, slow draw 17
  burst catload-small-r1 (64 frames): BOOK: seen in 2/133 frames, first t=0.0s, last t=0.0s; most in 19.png (6.2%); last frame 0.0% at t=24.9s
      t=0.0s book 6.2%  ← book   t=0.0s book 2.4%  ← book   t=1.1s book 0.0%   t=1.3s book 0.0%   t=1.8s book 0.0%   t=2.2s book 0.0%   t=2.4s book 0.0%   t=2.9s book 0.0%   t=3.0s book 0.0%   t=3.2s book 0.0%   t=3.3s book 0.0%   t=3.6s book 0.0%   t=3.7s book 0.0%   t=3.9s book 0.0%   t=4.0s book 0.0%   t=4.3s book 0.0%   t=4.4s book 0.0%   t=4.6s book 0.0%   t=4.8s book 0.0%   t=5.0s book 0.0%   t=5.1s book 0.0%   t=5.3s book 0.0%   t=5.5s book 0.0%   t=5.6s book 0.0%   t=5.8s book 0.0%   t=6.0s book 0.0%   t=6.2s book 0.0%   t=6.3s book 0.0%   t=6.5s book 0.0%   t=6.6s book 0.0%   t=6.9s book 0.0%   t=7.0s book 0.0%   t=7.2s book 0.0%   t=7.3s book 0.0%   t=7.6s book 0.0%   t=7.6s book 0.0%   t=8.0s book 0.0%   t=8.0s book 0.0%   t=8.3s book 0.0%   t=8.3s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r2] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 350/500/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 278.5/390.6/398.5 ms, >16.7 86%, >32 86% | main-thread work P50/P90 8.6/85.5 (layout P90 0.0) | RenderThread P50/P90 218.6/362.7 ms | slow UI 12, slow draw 16
  burst catload-large-r2 (65 frames): BOOK: seen in 2/127 frames, first t=0.0s, last t=0.0s; most in 22.png (10.7%); last frame 0.0% at t=24.8s
      t=0.0s book 10.7%  ← book   t=0.0s book 6.2%  ← book   t=1.2s book 0.0%   t=1.2s book 0.0%   t=2.0s book 0.0%   t=2.2s book 0.0%   t=2.6s book 0.0%   t=2.6s book 0.0%   t=3.0s book 0.0%   t=3.0s book 0.0%   t=3.3s book 0.0%   t=3.3s book 0.0%   t=3.7s book 0.0%   t=3.7s book 0.0%   t=4.0s book 0.0%   t=4.1s book 0.0%   t=4.4s book 0.0%   t=4.4s book 0.0%   t=4.8s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.2s book 0.0%   t=5.5s book 0.0%   t=5.6s book 0.0%   t=5.8s book 0.0%   t=5.9s book 0.0%   t=6.2s book 0.0%   t=6.3s book 0.0%   t=6.6s book 0.0%   t=6.7s book 0.0%   t=6.9s book 0.0%   t=7.1s book 0.0%   t=7.3s book 0.0%   t=7.4s book 0.0%   t=7.7s book 0.0%   t=7.8s book 0.0%   t=8.0s book 0.0%   t=8.2s book 0.0%   t=8.4s book 0.0%   t=8.7s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [base r2] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 300/500/600/600 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 293.1/392.1/506.8 ms, >16.7 87%, >32 87% | main-thread work P50/P90 8.7/67.0 (layout P90 0.1) | RenderThread P50/P90 183.4/277.6 ms | slow UI 14, slow draw 17
  burst catload-small-r2 (68 frames): BOOK: seen in 2/133 frames, first t=0.0s, last t=0.0s; most in 19.png (6.2%); last frame 0.0% at t=24.9s
      t=0.0s book 6.2%  ← book   t=0.0s book 6.2%  ← book   t=1.0s book 0.0%   t=1.3s book 0.0%   t=1.7s book 0.0%   t=2.4s book 0.0%   t=2.7s book 0.0%   t=2.8s book 0.0%   t=3.0s book 0.0%   t=3.2s book 0.0%   t=3.4s book 0.0%   t=3.5s book 0.0%   t=3.7s book 0.0%   t=3.9s book 0.0%   t=4.1s book 0.0%   t=4.3s book 0.0%   t=4.4s book 0.0%   t=4.6s book 0.0%   t=4.8s book 0.0%   t=5.0s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.5s book 0.0%   t=5.7s book 0.0%   t=5.8s book 0.0%   t=6.1s book 0.0%   t=6.1s book 0.0%   t=6.5s book 0.0%   t=6.5s book 0.0%   t=6.8s book 0.0%   t=6.8s book 0.0%   t=7.2s book 0.0%   t=7.2s book 0.0%   t=7.5s book 0.0%   t=7.5s book 0.0%   t=7.8s book 0.0%   t=7.9s book 0.0%   t=8.2s book 0.0%   t=8.2s book 0.0%   t=8.5s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r3] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 350/550/700/700 ms | GPU P50/P90 4950/4950 | UI thread (last 16) P50/P90/P99 294.5/488.9/495.6 ms, >16.7 81%, >32 81% | main-thread work P50/P90 5.2/82.3 (layout P90 0.0) | RenderThread P50/P90 227.7/373.0 ms | slow UI 14, slow draw 18
  burst catload-large-r3 (66 frames): BOOK: seen in 1/133 frames, first t=0.0s, last t=0.0s; most in 17.png (10.7%); last frame 0.0% at t=24.9s
      t=0.0s book 10.7%  ← book   t=0.0s book 0.0%   t=1.0s book 0.0%   t=1.3s book 0.0%   t=1.7s book 0.0%   t=1.9s book 0.0%   t=2.3s book 0.0%   t=2.6s book 0.0%   t=2.6s book 0.0%   t=3.0s book 0.0%   t=3.1s book 0.0%   t=3.3s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=3.8s book 0.0%   t=4.0s book 0.0%   t=4.2s book 0.0%   t=4.3s book 0.0%   t=4.5s book 0.0%   t=4.7s book 0.0%   t=4.9s book 0.0%   t=5.0s book 0.0%   t=5.3s book 0.0%   t=5.4s book 0.0%   t=5.6s book 0.0%   t=5.8s book 0.0%   t=6.0s book 0.0%   t=6.1s book 0.0%   t=6.3s book 0.0%   t=6.5s book 0.0%   t=6.7s book 0.0%   t=6.8s book 0.0%   t=7.0s book 0.0%   t=7.2s book 0.0%   t=7.4s book 0.0%   t=7.5s book 0.0%   t=7.7s book 0.0%   t=7.9s book 0.0%   t=8.1s book 0.0%   t=8.2s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [base r3] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 400/600/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 284.3/436.4/443.9 ms, >16.7 93%, >32 86% | main-thread work P50/P90 7.3/100.3 (layout P90 0.1) | RenderThread P50/P90 228.4/344.6 ms | slow UI 11, slow draw 16
  burst catload-small-r3 (68 frames): BOOK: seen in 2/136 frames, first t=0.0s, last t=0.0s; most in 35.png (6.2%); last frame 0.0% at t=24.9s
      t=0.0s book 2.4%  ← book   t=0.0s book 6.2%  ← book   t=1.0s book 0.0%   t=1.1s book 0.0%   t=2.0s book 0.0%   t=2.1s book 0.0%   t=2.4s book 0.0%   t=2.7s book 0.0%   t=2.7s book 0.0%   t=3.1s book 0.0%   t=3.1s book 0.0%   t=3.4s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=3.8s book 0.0%   t=4.1s book 0.0%   t=4.1s book 0.0%   t=4.4s book 0.0%   t=4.5s book 0.0%   t=4.7s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.2s book 0.0%   t=5.4s book 0.0%   t=5.5s book 0.0%   t=5.8s book 0.0%   t=5.9s book 0.0%   t=6.1s book 0.0%   t=6.2s book 0.0%   t=6.5s book 0.0%   t=6.6s book 0.0%   t=6.8s book 0.0%   t=6.9s book 0.0%   t=7.1s book 0.0%   t=7.3s book 0.0%   t=7.5s book 0.0%   t=7.6s book 0.0%   t=7.8s book 0.0%   t=7.9s book 0.0%   t=8.2s book 0.0% 
  network full: OK / OK
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
catload-large | new | 3/3 | 15 (10–20) | 100 (100–100) | 300 (200–300) | 550 (500–950) | 750 (550–950) | 558 (328–653) | 62 (62–84) | 5.6 (5.5–16) | 178 (44–297) | 0.0 (0.0–0.1) | 349 (295–540)
catload-small | new | 3/3 | 16 (14–17) | 100 (100–100) | 350 (350–400) | 550 (450–550) | 550 (550–700) | 469 (365–474) | 87 (80–92) | 10 (6.5–16) | 75 (52–140) | 0.1 (0.0–0.1) | 357 (337–371)
catload-large | base | 3/3 | 18 (16–18) | 100 (100–100) | 350 (300–350) | 500 (500–550) | 500 (500–700) | 452 (391–489) | 86 (81–88) | 8.6 (5.2–15) | 86 (82–91) | 0.0 (0.0–0.0) | 363 (355–373)
catload-small | base | 3/3 | 17 (16–17) | 100 (100–100) | 350 (300–400) | 550 (500–600) | 650 (600–650) | 436 (392–533) | 87 (87–93) | 8.7 (7.3–13) | 67 (50–100) | 0.1 (0.1–0.1) | 345 (278–362)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4f_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4f_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 16 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 2413 мс, последен 2250 мс | Пълно показване: медиана 2715 мс, последно 2853 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 2413 мс, последен 2250 мс" text="Пълно показване: медиана 2715 мс, последно 2853 мс" text="Няма записани грешки." content-desc="На
APP W/E lines (pids ['4506', '5732', '6815', '7686', '8532', '9353', '10271', '11067', '11873', '12661', '13461', '14243']): 809 in 35 groups
     240  W/Codec2Client: query -- param skipped: index = #.
     171  W/ColorUtils: expected specified color aspects (#:#:#:#)
      78  W/HWUI: Image decoding logging dropped!
      60  E/MediaCodec: Media Quality Service not found.
      60  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      60  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      12  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      12  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      12  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      12  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      12  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      12  W/HWUI: Unknown dataspace #
      12  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      11  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       6  W/yavorec.app.dev: Missing inline cache for java.lang.Object wa#.t(java.lang.Object)
       5  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  W/yavorec.app.dev: Missing inline cache for java.lang.Object ia#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@#d#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@d#a#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@d#cabc#
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ip#.m()(r#-map-id-#cb#dd#dc#f#f#a#c#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@f#f
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#a#aad
       1  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#-efaf-#d#-b#e#-#f#f#cd, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@fcb#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#d#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#aa#b-#c#-#c#-ae#-#c#ff#, generation=#)
contact sheets: 17 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4506', '5732', '6815', '7686', '8532', '9353', '10271', '11067', '11873', '12661', '13461', '14243']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 24
   skipped-frames events=24 max=129 total=1118
== Davey: 60
   davey events=60 max=1654ms median=906ms
== NativeLink: 12
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## p4k_28

```
part p4k_28; APK: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## p4k_28 — new (1.2.64) alone
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2274 ms
LOGIN v1: fields not found: 
READER-IN attempt 1: the hub does NOT show the demo reader: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Т
LOGIN v2: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 2): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
G42 cat-fling [new r1] valid: frames 143, janky 95.1% | total P50/P90/P95/P99 65/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 77.1/101.2/137.8 ms, >16.7 90%, >32 89% | main-thread work P50/P90 0.8/7.9 (layout P90 0.1) | RenderThread P50/P90 52.4/79.4 ms | slow UI 55, slow draw 109
G42 news-scroll [new r1] valid: frames 98, janky 94.9% | total P50/P90/P95/P99 53/129/133/150 ms | GPU P50/P90 -/- | UI thread (last 98) P50/P90/P99 68.3/85.4/100.5 ms, >16.7 87%, >32 86% | main-thread work P50/P90 0.8/6.8 (layout P90 0.1) | RenderThread P50/P90 30.7/65.3 ms | slow UI 35, slow draw 71
G42 cat-fling [new r2] valid: frames 98, janky 90.8% | total P50/P90/P95/P99 53/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 98) P50/P90/P99 65.7/98.4/121.5 ms, >16.7 78%, >32 78% | main-thread work P50/P90 1.3/10.4 (layout P90 0.1) | RenderThread P50/P90 30.6/77.7 ms | slow UI 38, slow draw 70
G42 news-scroll [new r2] valid: frames 51, janky 86.3% | total P50/P90/P95/P99 48/97/113/125 ms | GPU P50/P90 -/- | UI thread (last 51) P50/P90/P99 48.1/78.5/114.4 ms, >16.7 69%, >32 59% | main-thread work P50/P90 2.0/8.7 (layout P90 0.1) | RenderThread P50/P90 41.6/64.8 ms | slow UI 17, slow draw 38
G42 cat-fling [new r3] valid: frames 87, janky 92.0% | total P50/P90/P95/P99 57/150/150/350 ms | GPU P50/P90 -/- | UI thread (last 87) P50/P90/P99 71.5/107.2/259.4 ms, >16.7 80%, >32 80% | main-thread work P50/P90 1.5/9.4 (layout P90 0.1) | RenderThread P50/P90 45.5/79.9 ms | slow UI 34, slow draw 63
G42 news-scroll [new r3] valid: frames 102, janky 95.1% | total P50/P90/P95/P99 57/117/125/150 ms | GPU P50/P90 -/- | UI thread (last 102) P50/P90/P99 66.3/85.0/103.3 ms, >16.7 89%, >32 86% | main-thread work P50/P90 0.9/6.7 (layout P90 0.1) | RenderThread P50/P90 40.6/63.3 ms | slow UI 33, slow draw 83
G42 cat-fling [new rp] valid: frames 73, janky 86.3% | total P50/P90/P95/P99 61/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 73) P50/P90/P99 59.8/98.4/107.4 ms, >16.7 68%, >32 66% | main-thread work P50/P90 3.4/10.3 (layout P90 0.2) | RenderThread P50/P90 52.3/78.2 ms | slow UI 25, slow draw 55
FS cat-fling-new: frames=73 | UI thread as JankStats (vsync→sync done): >32ms 48, >80ms 21, max 113 | total: >32ms 62, >80ms 47, max 179
  FRAME ui=113 total=140 ms at +4687 ms flags=0 [delay 51.9 input 0.1 anim 0.5 layout 0.1 draw 0.3 | rt 31.3]
  FRAME ui=107 total=125 ms at +8229 ms flags=0 [delay 46.4 input 1.4 anim 3.6 layout 0.1 draw 0.8 | rt 20.6]
  FRAME ui=106 total=130 ms at +7336 ms flags=0 [delay 19.1 input 1.2 anim 5.1 layout 0.1 draw 0.6 | rt 30.4]
  FRAME ui=105 total=171 ms at +181 ms flags=0 [delay 83.8 input 0.1 anim 0.5 layout 0.1 draw 0.3 | rt 65.7]
  FRAME ui=104 total=112 ms at +1058 ms flags=0 [delay 10.7 input 0.1 anim 0.3 layout 0.1 draw 0.2 | rt 28.0]
  FRAME ui=102 total=179 ms at +6391 ms flags=0 [delay 85.2 input 0.1 anim 0.5 layout 0.1 draw 0.2 | rt 77.5]
  FRAME ui=99 total=128 ms at +6364 ms flags=0 [delay 23.3 input 0.5 anim 12.0 layout 0.1 draw 0.6 | rt 30.0]
  FRAME ui=98 total=120 ms at +164 ms flags=0 [delay 9.2 input 0.1 anim 0.6 layout 0.1 draw 0.2 | rt 31.7]
   (atrace 13.7 s, pid 8874, 1693 main-thread slices, no thread states; offset assumed 0)
TR cat-fling-new (atrace): doFrame n=83; main-thread CPU per frame: >16ms 47, >32ms 30, >80ms 8, max 94.0 (wall max 94, mostly waiting for the RenderThread: DrawFrame max 92); outside frames: max 14.8 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 94.0 ms (wall 94.0) at +8321 ms | Choreographer#doFrame
      cpu   73.1 / wall   73.1 ms  d1  traversal
        cpu   72.0 / wall   72.0 ms  d2  draw
      self CPU by slice (ms): draw 71.8, Choreographer#doFrame 20.2, traversal 1.1, Recomposer:animation 0.6
  FRAME cpu 91.4 ms (wall 91.4) at +2958 ms | Choreographer#doFrame
      cpu   90.6 / wall   90.6 ms  d1  traversal
        cpu   90.6 / wall   90.6 ms  d2  draw
      self CPU by slice (ms): draw 90.4
  FRAME cpu 86.9 ms (wall 86.9) at +9172 ms | Choreographer#doFrame
      cpu   12.0 / wall   12.0 ms  d1  animation
        cpu   11.6 / wall   11.6 ms  d2  AndroidOwner:measureAndLayout
      cpu   74.3 / wall   74.3 ms  d1  traversal
        cpu   74.2 / wall   74.2 ms  d2  draw
      self CPU by slice (ms): draw 73.6, AndroidOwner:measureAndLayout 6.3, TextAnnotatedStringNode:measure 2.6, Compose:recompose 0.9, TextStringSimpleNode::measure 0.7
  FRAME cpu 84.6 ms (wall 84.6) at +7331 ms | Choreographer#doFrame
      cpu    7.9 / wall    7.9 ms  d1  input
      cpu   10.5 / wall   10.5 ms  d1  animation
        cpu    9.7 / wall    9.7 ms  d2  AndroidOwner:measureAndLayout
          cpu    7.2 / wall    7.2 ms  d3  TextStringSimpleNode::measure
      cpu   65.9 / wall   65.9 ms  d1  traversal
        cpu   65.9 / wall   65.9 ms  d2  draw
      self CPU by slice (ms): draw 63.7, input 7.8, TextStringSimpleNode::measure 6.3, AndroidOwner:draw 1.9, Compose:recompose 1.1, AndroidOwner:measureAndLayout 1.1, TextLayout:initLayout 1.0
  FRAME cpu 83.8 ms (wall 83.8) at +3072 ms | Choreographer#doFrame
      cpu   83.1 / wall   83.1 ms  d1  traversal
        cpu   65.8 / wall   65.8 ms  d2  draw
      self CPU by slice (ms): draw 65.6, traversal 17.3
SP cat-fling-new: CPU samples by thread — main 27%, RenderThread 68%, other threads 5%
  main: read_hpet 6.6%; [vdso][+bbf] 6.0%; _raw_spin_unlock_irq 3.4%; exit_to_usermode_loop 1.0%; _raw_spin_unlock_irqrestore 0.8%; java.lang.Object.equals [DEDUPED] 0.3%; preempt_schedule_irq 0.3%; r82.e 0.3%; MterpCheckCast 0.2%; System_nanoTime 0.2%
  RenderThread: transfer_max_buffers 41.1%; preempt_schedule_irq 4.0%; [vdso][+bbf] 3.1%; _raw_spin_unlock_irq 3.1%; read_hpet 2.8%; get_user_pages_fast 2.3%; _raw_spin_unlock_irqrestore 2.1%; put_page 1.9%; __softirqentry_text_start 0.7%; SkLiteDL::draw(SkCanvas*) const 0.5%
G42 news-scroll [new rp] valid: frames 46, janky 84.8% | total P50/P90/P95/P99 48/125/133/150 ms | GPU P50/P90 -/- | UI thread (last 46) P50/P90/P99 47.0/78.3/94.4 ms, >16.7 67%, >32 61% | main-thread work P50/P90 3.0/10.9 (layout P90 0.2) | RenderThread P50/P90 29.9/61.6 ms | slow UI 21, slow draw 33
FS news-scroll-new: frames=46 | UI thread as JankStats (vsync→sync done): >32ms 28, >80ms 4, max 94 | total: >32ms 38, >80ms 24, max 146
  FRAME ui=94 total=146 ms at +1031 ms flags=0 [delay 78.1 input 2.5 anim 12.3 layout 0.1 draw 0.7 | rt 51.2]
  FRAME ui=87 total=146 ms at +4721 ms flags=0 [delay 69.8 input 0.1 anim 0.5 layout 0.2 draw 0.3 | rt 60.2]
  FRAME ui=86 total=139 ms at +2821 ms flags=0 [delay 52.0 input 0.5 anim 11.5 layout 0.1 draw 0.4 | rt 59.4]
  FRAME ui=81 total=96 ms at +2804 ms flags=0 [delay 5.6 input 0.8 anim 0.2 layout 0.1 draw 0.1 | rt 27.5]
  FRAME ui=80 total=139 ms at +1939 ms flags=0 [delay 69.2 input 4.0 anim 5.1 layout 0.1 draw 0.6 | rt 60.1]
  FRAME ui=78 total=104 ms at +4703 ms flags=0 [delay 15.9 input 0.0 anim 4.9 layout 0.1 draw 0.5 | rt 25.9]
  FRAME ui=78 total=98 ms at +1014 ms flags=0 [delay 6.6 input 0.1 anim 0.2 layout 0.1 draw 0.1 | rt 20.3]
  FRAME ui=77 total=132 ms at +117 ms flags=0 [delay 70.2 input 0.1 anim 0.5 layout 0.1 draw 0.6 | rt 60.6]
   (atrace 13.5 s, pid 8874, 1088 main-thread slices, no thread states; offset assumed 0)
TR news-scroll-new (atrace): doFrame n=89; main-thread CPU per frame: >16ms 29, >32ms 17, >80ms 3, max 87.9 (wall max 88, mostly waiting for the RenderThread: DrawFrame max 68); outside frames: max 8.9 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 87.9 ms (wall 87.9) at +3702 ms | Choreographer#doFrame
      cpu   87.5 / wall   87.5 ms  d1  traversal
        cpu   76.7 / wall   76.7 ms  d2  draw
      self CPU by slice (ms): draw 76.6, traversal 10.8
  FRAME cpu 82.1 ms (wall 82.1) at +2782 ms | Choreographer#doFrame
      cpu    3.8 / wall    3.8 ms  d1  animation
        cpu    3.3 / wall    3.3 ms  d2  AndroidOwner:measureAndLayout
      cpu   77.5 / wall   77.5 ms  d1  traversal
        cpu   77.5 / wall   77.5 ms  d2  draw
          cpu    3.5 / wall    3.5 ms  d3  Record View#draw()
            cpu    3.2 / wall    3.2 ms  d4  AndroidOwner:measureAndLayout
      self CPU by slice (ms): draw 73.9, AndroidOwner:measureAndLayout 4.0, Compose:recompose 1.8
  FRAME cpu 81.0 ms (wall 81.0) at +3808 ms | Choreographer#doFrame
      cpu   80.4 / wall   80.4 ms  d1  traversal
        cpu   64.0 / wall   64.0 ms  d2  draw
      self CPU by slice (ms): draw 63.9, traversal 16.4
  FRAME cpu 77.2 ms (wall 77.2) at +4611 ms | Choreographer#doFrame
      cpu    5.0 / wall    5.0 ms  d1  animation
        cpu    4.4 / wall    4.4 ms  d2  AndroidOwner:measureAndLayout
          cpu    2.6 / wall    2.6 ms  d3  PausedComposition:applyChanges
      cpu   71.5 / wall   71.5 ms  d1  traversal
        cpu   71.5 / wall   71.5 ms  d2  draw
      self CPU by slice (ms): draw 71.1, PausedComposition:applyChanges 2.1, AndroidOwner:measureAndLayout 1.1
  FRAME cpu 72.0 ms (wall 72.0) at +7400 ms | Choreographer#doFrame
      cpu    4.9 / wall    4.9 ms  d1  animation
        cpu    4.8 / wall    4.8 ms  d2  Recomposer:animation
      cpu   67.0 / wall   67.0 ms  d1  traversal
        cpu   66.9 / wall   66.9 ms  d2  draw
      self CPU by slice (ms): draw 66.4, Recomposer:animation 4.8
SP news-scroll-new: CPU samples by thread — main 33%, RenderThread 65%, other threads 1%
  main: read_hpet 7.3%; [vdso][+bbf] 5.9%; _raw_spin_unlock_irq 4.5%; exit_to_usermode_loop 1.4%; art_quick_imt_conflict_trampoline 1.1%; _raw_spin_unlock_irqrestore 0.6%; artInstanceOfFromCode 0.6%; .j 0.3%; @plt 0.3%; __bpf_prog_run 0.3%
  RenderThread: transfer_max_buffers 38.5%; preempt_schedule_irq 5.9%; [vdso][+bbf] 3.6%; get_user_pages_fast 3.4%; read_hpet 3.4%; _raw_spin_unlock_irq 3.1%; put_page 1.4%; __softirqentry_text_start 0.8%; _raw_spin_unlock_irqrestore 0.8%; android::uirenderer::skiapipeline::SkiaDisplayList::prepareListAndChildren(android::uirenderer::TreeObserver&, 0.6%
## p4k_28 — base (1.2.63) alone
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1700 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-p4k_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4k_28-base: no hint for the other card at the end of the hub
MEMBER-IN p4k_28-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
G42 cat-fling [base r1] valid: frames 84, janky 86.9% | total P50/P90/P95/P99 48/133/150/150 ms | GPU P50/P90 -/- | UI thread (last 84) P50/P90/P99 52.1/86.4/108.2 ms, >16.7 68%, >32 67% | main-thread work P50/P90 1.5/6.2 (layout P90 0.1) | RenderThread P50/P90 30.5/74.8 ms | slow UI 21, slow draw 59
G42 news-scroll [base r1] valid: frames 90, janky 94.4% | total P50/P90/P95/P99 53/125/129/150 ms | GPU P50/P90 -/- | UI thread (last 90) P50/P90/P99 64.5/82.9/107.4 ms, >16.7 87%, >32 84% | main-thread work P50/P90 0.9/3.9 (layout P90 0.1) | RenderThread P50/P90 34.1/66.3 ms | slow UI 30, slow draw 67
G42 cat-fling [base r2] valid: frames 95, janky 90.5% | total P50/P90/P95/P99 53/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 95) P50/P90/P99 68.2/96.6/117.7 ms, >16.7 77%, >32 76% | main-thread work P50/P90 1.5/7.6 (layout P90 0.2) | RenderThread P50/P90 42.0/79.7 ms | slow UI 30, slow draw 66
G42 news-scroll [base r2] valid: frames 94, janky 94.7% | total P50/P90/P95/P99 57/117/133/133 ms | GPU P50/P90 -/- | UI thread (last 94) P50/P90/P99 66.8/84.2/105.2 ms, >16.7 86%, >32 83% | main-thread work P50/P90 0.8/9.9 (layout P90 0.1) | RenderThread P50/P90 34.7/65.5 ms | slow UI 38, slow draw 74
G42 cat-fling [base r3] valid: frames 110, janky 90.9% | total P50/P90/P95/P99 61/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 110) P50/P90/P99 69.5/96.4/118.6 ms, >16.7 81%, >32 81% | main-thread work P50/P90 1.4/6.8 (layout P90 0.1) | RenderThread P50/P90 31.5/78.7 ms | slow UI 32, slow draw 83
G42 news-scroll [base r3]: INVALID — set-up: no news rows with the save button:  (attempt 1)
G42 news-scroll [base r3] valid: frames 118, janky 96.6% | total P50/P90/P95/P99 65/125/150/150 ms | GPU P50/P90 -/- | UI thread (last 118) P50/P90/P99 69.3/88.3/100.5 ms, >16.7 93%, >32 91% | main-thread work P50/P90 0.7/8.2 (layout P90 0.1) | RenderThread P50/P90 42.3/64.1 ms | slow UI 44, slow draw 93
G42 cat-fling [base rp] valid: frames 95, janky 89.5% | total P50/P90/P95/P99 57/150/150/150 ms | GPU P50/P90 -/- | UI thread (last 95) P50/P90/P99 71.0/110.1/128.4 ms, >16.7 76%, >32 76% | main-thread work P50/P90 2.1/13.7 (layout P90 0.2) | RenderThread P50/P90 46.8/84.2 ms | slow UI 34, slow draw 71
FS cat-fling-base: frames=95 | UI thread as JankStats (vsync→sync done): >32ms 72, >80ms 42, max 219 | total: >32ms 86, >80ms 68, max 257
  FRAME ui=219 total=257 ms at +8772 ms flags=0 [delay 102.2 input 0.1 anim 0.6 layout 0.1 draw 23.0 | rt 38.0]
  FRAME ui=128 total=147 ms at +1950 ms flags=0 [delay 32.9 input 0.3 anim 0.7 layout 0.1 draw 0.1 | rt 29.6]
  FRAME ui=124 total=189 ms at +7980 ms flags=0 [delay 68.5 input 0.1 anim 0.0 layout 0.2 draw 1.6 | rt 65.4]
  FRAME ui=122 total=193 ms at +8910 ms flags=0 [delay 84.6 input 0.0 anim 0.6 layout 0.1 draw 0.1 | rt 71.8]
  FRAME ui=118 total=123 ms at +8186 ms flags=0 [delay 1.4 input 0.1 anim 0.0 layout 0.1 draw 0.3 | rt 5.6]
  FRAME ui=116 total=133 ms at +3863 ms flags=0 [delay 24.1 input 0.1 anim 0.8 layout 0.1 draw 0.1 | rt 17.9]
  FRAME ui=116 total=140 ms at +7360 ms flags=0 [delay 20.6 input 0.7 anim 10.4 layout 0.1 draw 0.7 | rt 29.9]
  FRAME ui=112 total=193 ms at +1873 ms flags=0 [delay 72.6 input 2.1 anim 30.1 layout 0.1 draw 1.2 | rt 84.7]
   (atrace 13.4 s, pid 15126, 1951 main-thread slices, no thread states; offset assumed 0)
TR cat-fling-base (atrace): doFrame n=107; main-thread CPU per frame: >16ms 65, >32ms 44, >80ms 20, max 117.6 (wall max 118, mostly waiting for the RenderThread: DrawFrame max 121); outside frames: max 21.0 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 117.6 ms (wall 117.6) at +11027 ms | Choreographer#doFrame
      cpu  116.8 / wall  116.8 ms  d1  traversal
        cpu  116.7 / wall  116.7 ms  d2  draw
          cpu   23.0 / wall   23.0 ms  d3  Record View#draw()
            cpu   22.9 / wall   22.9 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): draw 93.8, AndroidOwner:draw 22.9
  FRAME cpu 116.6 ms (wall 116.6) at +10341 ms | Choreographer#doFrame
      cpu  116.4 / wall  116.4 ms  d1  traversal
        cpu  116.4 / wall  116.4 ms  d2  draw
      self CPU by slice (ms): draw 116.1
  FRAME cpu 109.9 ms (wall 109.9) at +10915 ms | Choreographer#doFrame
      cpu   99.4 / wall   99.4 ms  d1  traversal
        cpu   99.4 / wall   99.4 ms  d2  draw
      self CPU by slice (ms): draw 98.7, Choreographer#doFrame 8.6, Compose:recompose 1.0
  FRAME cpu 100.7 ms (wall 100.7) at +10584 ms | Choreographer#doFrame
      cpu   97.8 / wall   97.8 ms  d1  traversal
        cpu   80.1 / wall   80.1 ms  d2  draw
      self CPU by slice (ms): draw 79.7, traversal 17.7, input 2.1, AndroidOwner:onTouch 0.7
  FRAME cpu 93.1 ms (wall 93.1) at +9533 ms | Choreographer#doFrame
      cpu   10.3 / wall   10.3 ms  d1  animation
        cpu    9.8 / wall    9.8 ms  d2  AndroidOwner:measureAndLayout
          cpu    4.5 / wall    4.5 ms  d3  Compose:recompose
          cpu    3.2 / wall    3.2 ms  d3  TextStringSimpleNode::measure
      cpu   82.0 / wall   82.0 ms  d1  traversal
        cpu   79.6 / wall   79.6 ms  d2  draw
      self CPU by slice (ms): draw 79.0, Compose:recompose 4.6, TextStringSimpleNode::measure 3.4, traversal 2.4, AndroidOwner:measureAndLayout 1.4, input 0.5
SP cat-fling-base: CPU samples by thread — main 25%, RenderThread 70%, other threads 5%
  main: read_hpet 6.6%; [vdso][+bbf] 3.7%; _raw_spin_unlock_irq 3.2%; _raw_spin_unlock_irqrestore 0.7%; exit_to_usermode_loop 0.6%; preempt_schedule_irq 0.6%; __softirqentry_text_start 0.5%; artInstanceOfFromCode 0.5%; [vdso][+cf5] 0.3%; csd_lock_wait 0.2%
  RenderThread: transfer_max_buffers 39.0%; [vdso][+bbf] 4.7%; preempt_schedule_irq 4.2%; read_hpet 4.2%; _raw_spin_unlock_irq 3.3%; get_user_pages_fast 2.6%; _raw_spin_unlock_irqrestore 1.8%; put_page 1.3%; __softirqentry_text_start 0.5%; exit_to_usermode_loop 0.5%
G42 news-scroll [base rp] valid: frames 87, janky 93.1% | total P50/P90/P95/P99 57/125/133/150 ms | GPU P50/P90 -/- | UI thread (last 87) P50/P90/P99 69.2/84.2/97.2 ms, >16.7 86%, >32 83% | main-thread work P50/P90 1.6/10.1 (layout P90 0.2) | RenderThread P50/P90 40.0/64.6 ms | slow UI 41, slow draw 70
FS news-scroll-base: frames=87 | UI thread as JankStats (vsync→sync done): >32ms 72, >80ms 16, max 98 | total: >32ms 81, >80ms 67, max 151
  FRAME ui=98 total=122 ms at +1247 ms flags=0 [delay 58.9 input 0.1 anim 14.4 layout 0.1 draw 0.7 | rt 25.3]
  FRAME ui=97 total=129 ms at +1708 ms flags=0 [delay 29.3 input 0.1 anim 1.1 layout 0.1 draw 9.4 | rt 31.5]
  FRAME ui=91 total=148 ms at +1656 ms flags=0 [delay 48.3 input 0.1 anim 8.5 layout 0.1 draw 0.5 | rt 68.7]
  FRAME ui=90 total=142 ms at +4230 ms flags=0 [delay 60.7 input 0.1 anim 0.0 layout 0.1 draw 0.3 | rt 52.4]
  FRAME ui=90 total=111 ms at +3371 ms flags=0 [delay 23.2 input 0.1 anim 0.0 layout 0.1 draw 0.3 | rt 23.0]
  FRAME ui=89 total=151 ms at +3572 ms flags=0 [delay 84.9 input 0.6 anim 0.0 layout 0.1 draw 0.4 | rt 62.3]
  FRAME ui=88 total=113 ms at +1349 ms flags=0 [delay 26.6 input 0.1 anim 2.6 layout 0.1 draw 0.1 | rt 25.9]
  FRAME ui=86 total=117 ms at +1110 ms flags=0 [delay 37.3 input 0.8 anim 10.6 layout 0.1 draw 2.3 | rt 31.8]
   (atrace 13.4 s, pid 15126, 1500 main-thread slices, no thread states; offset assumed 0)
TR news-scroll-base (atrace): doFrame n=125; main-thread CPU per frame: >16ms 69, >32ms 41, >80ms 2, max 86.8 (wall max 87, mostly waiting for the RenderThread: DrawFrame max 95); outside frames: max 15.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 86.8 ms (wall 86.8) at +6020 ms | Choreographer#doFrame
      cpu   85.5 / wall   85.5 ms  d1  traversal
        cpu   85.4 / wall   85.4 ms  d2  draw
      self CPU by slice (ms): draw 85.1, Choreographer#doFrame 1.3
  FRAME cpu 86.1 ms (wall 86.1) at +5380 ms | Choreographer#doFrame
      cpu    3.0 / wall    3.0 ms  d1  input
      cpu   82.0 / wall   82.0 ms  d1  traversal
        cpu   75.8 / wall   75.8 ms  d2  draw
      self CPU by slice (ms): draw 75.6, traversal 6.2, input 2.8, AndroidOwner:measureAndLayout 0.5
  FRAME cpu 77.8 ms (wall 77.8) at +4589 ms | Choreographer#doFrame
      cpu   76.7 / wall   76.7 ms  d1  traversal
        cpu   76.6 / wall   76.6 ms  d2  draw
      self CPU by slice (ms): draw 76.5, Recomposer:animation 0.8
  FRAME cpu 76.3 ms (wall 76.3) at +3826 ms | Choreographer#doFrame
      cpu    2.5 / wall    2.5 ms  d1  animation
      cpu   73.6 / wall   73.6 ms  d1  traversal
        cpu   73.5 / wall   73.5 ms  d2  draw
      self CPU by slice (ms): draw 73.4, AndroidOwner:measureAndLayout 1.8
  FRAME cpu 70.5 ms (wall 70.5) at +7450 ms | Choreographer#doFrame
      cpu   70.2 / wall   70.2 ms  d1  traversal
        cpu   70.2 / wall   70.2 ms  d2  draw
      self CPU by slice (ms): draw 70.1
SP news-scroll-base: CPU samples by thread — main 26%, RenderThread 71%, other threads 3%
  main: read_hpet 7.5%; [vdso][+bbf] 4.5%; _raw_spin_unlock_irq 2.7%; [vdso][+cf5] 0.6%; _raw_spin_unlock_irqrestore 0.3%; a82.g 0.3%; artInstanceOfFromCode 0.3%; art_quick_alloc_object_resolved_tlab 0.3%; preempt_schedule_irq 0.3%; Bitmap_isPremultiplied(_JNIEnv*, _jobject*, long) 0.1%
  RenderThread: transfer_max_buffers 45.1%; read_hpet 4.5%; [vdso][+bbf] 4.0%; _raw_spin_unlock_irq 3.9%; preempt_schedule_irq 3.3%; get_user_pages_fast 2.1%; _raw_spin_unlock_irqrestore 1.6%; put_page 0.9%; __softirqentry_text_start 0.5%; SkLiteDL::draw(SkCanvas*) const 0.3%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 3/3 | 98 (87–143) | 92 (91–95) | 57 (53–65) | 150 (150–150) | 150 (150–350) | 101 (98–107) | 80 (78–90) | 1.3 (0.8–1.5) | 9.4 (7.9–10) | 0.1 (0.1–0.1) | 79 (78–80)
news-scroll | new | 3/3 | 98 (51–102) | 95 (86–95) | 53 (48–57) | 117 (97–129) | 150 (125–150) | 85 (78–85) | 87 (69–89) | 0.9 (0.8–2.0) | 6.8 (6.7–8.7) | 0.1 (0.1–0.1) | 65 (63–65)
cat-fling | base | 3/3 | 95 (84–110) | 91 (87–91) | 53 (48–61) | 150 (133–150) | 150 (150–200) | 96 (86–97) | 77 (68–81) | 1.5 (1.4–1.5) | 6.8 (6.2–7.6) | 0.1 (0.1–0.2) | 79 (75–80)
news-scroll | base | 3/4 | 94 (90–118) | 95 (94–97) | 57 (53–65) | 125 (117–125) | 150 (133–150) | 84 (83–88) | 87 (86–93) | 0.8 (0.7–0.9) | 8.2 (3.9–9.9) | 0.1 (0.1–0.1) | 66 (64–66)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4k_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4k_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: компилиран | Студен старт · 10 | Първи кадър: медиана 1049 мс, последен 1190 мс | Пълно показване: медиана 1225 мс, последно 1261 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: компилиран" text="Студен старт · 10" text="Първи кадър: медиана 1049 мс, последен 1190 мс" text="Пълно показване: медиана 1225 мс, последно 1261 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['6329', '7081', '7880', '8042', '8388', '8552', '8748', '8874', '11688', '12588', '12756', '13713', '14110', '14303', '14428', '14617', '14956', '15126']): 702 in 129 groups
      20  E/eglCodecCommon: glUtilsParamSize: unknow param #
      18  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      18  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      18  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      12  W/BasicSecureTextField: 	at lo#.d(r#-map-id-f#d#bfb#e#f#eabd#f#f#ca#cf#e#b#:#)
       9  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       9  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       9  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       9  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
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
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6329', '7081', '7880', '8042', '8388', '8552', '8748', '8874', '11688', '12588', '12756', '13713', '14110', '14303', '14428', '14617', '14956', '15126']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=35 total=132
== Davey: 6
   davey events=6 max=850ms median=790ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## p4k_36x

```
part p4k_36x; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## p4k_36x — new (1.2.64) alone
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2685 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
G42 cat-fling [new r1] valid: frames 48, janky 100.0% | total P50/P90/P95/P99 300/500/550/600 ms | GPU P50/P90 4950/4950 | UI thread (last 48) P50/P90/P99 218.7/349.1/778.5 ms, >16.7 83%, >32 81% | main-thread work P50/P90 0.9/4.9 (layout P90 0.0) | RenderThread P50/P90 281.6/355.1 ms | slow UI 16, slow draw 48
G42 news-scroll [new r1] valid: frames 66, janky 100.0% | total P50/P90/P95/P99 150/200/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 66) P50/P90/P99 129.2/174.4/225.0 ms, >16.7 91%, >32 86% | main-thread work P50/P90 0.3/6.2 (layout P90 0.0) | RenderThread P50/P90 101.3/122.2 ms | slow UI 35, slow draw 66
G42 cat-fling [new r2] valid: frames 64, janky 96.9% | total P50/P90/P95/P99 300/450/550/600 ms | GPU P50/P90 4950/4950 | UI thread (last 64) P50/P90/P99 269.3/341.6/418.9 ms, >16.7 95%, >32 94% | main-thread work P50/P90 0.3/3.0 (layout P90 0.0) | RenderThread P50/P90 244.6/358.1 ms | slow UI 31, slow draw 62
G42 news-scroll [new r2] valid: frames 48, janky 97.9% | total P50/P90/P95/P99 113/150/200/200 ms | GPU P50/P90 4950/4950 | UI thread (last 48) P50/P90/P99 71.7/154.2/200.5 ms, >16.7 73%, >32 69% | main-thread work P50/P90 1.0/5.3 (layout P90 0.0) | RenderThread P50/P90 102.5/119.8 ms | slow UI 17, slow draw 47
G42 cat-fling [new r3] valid: frames 52, janky 98.1% | total P50/P90/P95/P99 350/550/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 52) P50/P90/P99 185.5/432.6/525.6 ms, >16.7 79%, >32 77% | main-thread work P50/P90 1.0/5.5 (layout P90 0.1) | RenderThread P50/P90 307.2/392.1 ms | slow UI 19, slow draw 51
G42 news-scroll [new r3] valid: frames 43, janky 95.3% | total P50/P90/P95/P99 129/150/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 43) P50/P90/P99 52.4/151.3/197.2 ms, >16.7 72%, >32 65% | main-thread work P50/P90 1.7/7.9 (layout P90 0.0) | RenderThread P50/P90 103.8/130.4 ms | slow UI 18, slow draw 41
G42 cat-fling [new rp] valid: frames 48, janky 100.0% | total P50/P90/P95/P99 350/550/550/700 ms | GPU P50/P90 4950/4950 | UI thread (last 48) P50/P90/P99 224.7/435.2/563.4 ms, >16.7 81%, >32 81% | main-thread work P50/P90 1.4/6.4 (layout P90 0.1) | RenderThread P50/P90 297.0/393.6 ms | slow UI 18, slow draw 48
FS cat-fling-new: frames=48 | UI thread as JankStats (vsync→sync done): >32ms 39, >80ms 38, max 563 | total: >32ms 48, >80ms 48, max 808
  FRAME ui=563 total=808 ms at +2100 ms flags=0 [delay 214.5 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 244.6]
  FRAME ui=538 total=801 ms at +7017 ms flags=0 [delay 210.1 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 262.9]
  FRAME ui=530 total=782 ms at +1267 ms flags=0 [delay 308.6 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 251.4]
  FRAME ui=471 total=745 ms at +1100 ms flags=0 [delay 159.0 input 1.7 anim 0.9 layout 0.0 draw 0.5 | rt 274.1]
  FRAME ui=468 total=724 ms at +50 ms flags=0 [delay 152.2 input 2.3 anim 3.5 layout 0.0 draw 0.5 | rt 255.5]
  FRAME ui=435 total=797 ms at +3967 ms flags=0 [delay 231.9 input 0.0 anim 0.1 layout 0.0 draw 0.7 | rt 361.6]
  FRAME ui=398 total=651 ms at +5117 ms flags=0 [delay 78.7 input 0.0 anim 0.1 layout 0.1 draw 0.1 | rt 254.4]
  FRAME ui=395 total=673 ms at +9000 ms flags=0 [delay 197.6 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 278.3]
   (trace 15.7 s, pid 7301, 1907 main-thread slices / 460 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-fling-new (perfetto): doFrame n=80; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 10.7 (wall max 353, mostly waiting for the RenderThread: DrawFrame max 357); outside frames: max 2.6 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 186/cpu 11, ui 381/cpu 10, ui 82/cpu 8, ui 168/cpu 5, ui 468/cpu 5, ui 563/cpu 4, ui 6/cpu 4, ui 291/cpu 4
SP cat-fling-new: CPU samples by thread — main 2%, RenderThread 98%, other threads 1%
  main: [DEDUPED] 0.1%; _raw_spin_unlock_irqrestore 0.1%; finish_task_switch 0.1%; j91.v 0.1%; @plt 0.0%; SkOpSpan::sortableTop(SkOpContour*) 0.0%; SkRRect::setRectRadii(SkRect const&, SkPoint const*) 0.0%; SkTypeface_FreeType::onGlyphMaskNeedsCurrentColor() const 0.0%; __epoll_pwait 0.0%; __vfprintf 0.0%
  RenderThread: goldfish_pipe_read_write 75.2%; internal_get_user_pages_fast 9.6%; unpin_user_pages 3.5%; preempt_schedule_irq 2.3%; mod_node_page_state 1.1%; read 0.7%; syscall_enter_from_user_mode 0.6%; finish_task_switch 0.4%; selinux_file_permission 0.2%; exit_to_user_mode_loop 0.2%
G42 news-scroll [new rp] valid: frames 42, janky 97.6% | total P50/P90/P95/P99 121/200/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 42) P50/P90/P99 68.1/153.6/189.8 ms, >16.7 67%, >32 62% | main-thread work P50/P90 2.0/6.8 (layout P90 0.0) | RenderThread P50/P90 105.5/134.7 ms | slow UI 15, slow draw 41
FS news-scroll-new: frames=42 | UI thread as JankStats (vsync→sync done): >32ms 26, >80ms 19, max 190 | total: >32ms 37, >80ms 35, max 303
  FRAME ui=190 total=303 ms at +83 ms flags=0 [delay 115.4 input 0.0 anim 0.3 layout 0.0 draw 0.2 | rt 113.7]
  FRAME ui=169 total=284 ms at +1800 ms flags=0 [delay 113.3 input 1.7 anim 3.2 layout 0.0 draw 0.4 | rt 117.2]
  FRAME ui=164 total=273 ms at +933 ms flags=0 [delay 81.4 input 0.5 anim 4.3 layout 0.0 draw 0.5 | rt 109.1]
  FRAME ui=158 total=259 ms at +200 ms flags=0 [delay 73.6 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 101.3]
  FRAME ui=154 total=272 ms at +4367 ms flags=0 [delay 138.2 input 8.3 anim 5.2 layout 0.0 draw 1.1 | rt 118.5]
  FRAME ui=145 total=250 ms at +283 ms flags=0 [delay 78.7 input 0.0 anim 0.4 layout 0.0 draw 0.3 | rt 105.2]
  FRAME ui=143 total=237 ms at +1917 ms flags=0 [delay 51.2 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 95.3]
  FRAME ui=140 total=257 ms at +50 ms flags=0 [delay 25.2 input 0.3 anim 1.8 layout 0.1 draw 0.3 | rt 117.5]
   (trace 14.2 s, pid 7301, 2146 main-thread slices / 681 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR news-scroll-new (perfetto): doFrame n=101; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 6.2 (wall max 153, mostly waiting for the RenderThread: DrawFrame max 142); outside frames: max 3.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 154/cpu 8, ui 67/cpu 6, ui 9/cpu 5, ui 164/cpu 5, ui 14/cpu 5, ui 128/cpu 4, ui 169/cpu 4, ui 124/cpu 4
SP news-scroll-new: CPU samples by thread — main 5%, RenderThread 94%, other threads 1%
  main: art::ResolveFieldWithAccessChecks(art::Thread*, art::ClassLinker*, unsigned short, art::ArtMethod*, bool, bool 0.2%; q82.e 0.2%; NterpGetShorty 0.1%; NterpGetStaticField 0.1%; QuickImtConflictTrampoline 0.1%; SkAutoDescriptor::reset(unsigned long) 0.1%; SkPath::reset() 0.1%; [DEDUPED] 0.1%; __rb_reserve_next 0.1%; __vfprintf 0.1%
  RenderThread: goldfish_pipe_read_write 69.3%; internal_get_user_pages_fast 8.3%; preempt_schedule_irq 6.2%; unpin_user_pages 2.6%; syscall_enter_from_user_mode 1.0%; mod_node_page_state 0.7%; fsnotify_perm 0.6%; @plt 0.4%; qemu_pipe_read 0.3%; read 0.3%
## p4k_36x — base (1.2.63) alone
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3048 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-p4k_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4k_36x-base: no hint for the other card at the end of the hub
MEMBER-IN p4k_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## M-p4k_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4k_36x-base: no hint for the other card at the end of the hub
MEMBER-IN p4k_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
SIGNED-IN base: demo reader yes, demo member NO — HARNESS: not both; rows of this build are marked
G42 cat-fling [base r1] valid: frames 55, janky 100.0% | total P50/P90/P95/P99 300/550/650/750 ms | GPU P50/P90 4950/4950 | UI thread (last 55) P50/P90/P99 192.1/442.4/547.7 ms, >16.7 78%, >32 76% | main-thread work P50/P90 1.2/8.0 (layout P90 0.0) | RenderThread P50/P90 258.7/383.4 ms | slow UI 24, slow draw 55
G42 news-scroll [base r1] valid: frames 63, janky 98.4% | total P50/P90/P95/P99 150/200/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 63) P50/P90/P99 142.0/170.1/211.4 ms, >16.7 94%, >32 94% | main-thread work P50/P90 0.4/5.0 (layout P90 0.0) | RenderThread P50/P90 113.3/134.4 ms | slow UI 39, slow draw 62
G42 cat-fling [base r2] valid: frames 50, janky 100.0% | total P50/P90/P95/P99 350/550/600/700 ms | GPU P50/P90 4950/4950 | UI thread (last 50) P50/P90/P99 202.5/411.9/561.7 ms, >16.7 78%, >32 78% | main-thread work P50/P90 1.0/4.9 (layout P90 0.0) | RenderThread P50/P90 328.6/389.9 ms | slow UI 14, slow draw 50
G42 news-scroll [base r2] valid: frames 54, janky 98.2% | total P50/P90/P95/P99 150/150/200/250 ms | GPU P50/P90 4950/4950 | UI thread (last 54) P50/P90/P99 95.9/160.8/184.5 ms, >16.7 80%, >32 78% | main-thread work P50/P90 0.4/5.2 (layout P90 0.0) | RenderThread P50/P90 103.9/130.2 ms | slow UI 21, slow draw 53
G42 cat-fling [base r3] valid: frames 55, janky 98.2% | total P50/P90/P95/P99 300/550/700/750 ms | GPU P50/P90 4950/4950 | UI thread (last 55) P50/P90/P99 204.6/458.8/508.8 ms, >16.7 73%, >32 73% | main-thread work P50/P90 1.3/3.8 (layout P90 0.0) | RenderThread P50/P90 286.2/396.1 ms | slow UI 17, slow draw 54
G42 news-scroll [base r3] valid: frames 43, janky 100.0% | total P50/P90/P95/P99 129/150/200/200 ms | GPU P50/P90 4950/4950 | UI thread (last 43) P50/P90/P99 61.8/152.9/192.3 ms, >16.7 70%, >32 63% | main-thread work P50/P90 1.2/6.4 (layout P90 0.0) | RenderThread P50/P90 103.6/120.4 ms | slow UI 18, slow draw 43
G42 cat-fling [base rp] valid: frames 63, janky 100.0% | total P50/P90/P95/P99 300/550/600/650 ms | GPU P50/P90 4950/4950 | UI thread (last 63) P50/P90/P99 247.9/410.8/491.6 ms, >16.7 87%, >32 86% | main-thread work P50/P90 1.5/7.1 (layout P90 0.0) | RenderThread P50/P90 264.4/374.0 ms | slow UI 26, slow draw 63
FS cat-fling-base: frames=63 | UI thread as JankStats (vsync→sync done): >32ms 54, >80ms 50, max 549 | total: >32ms 63, >80ms 63, max 794
  FRAME ui=549 total=764 ms at +10050 ms flags=0 [delay 329.4 input 0.0 anim 1.4 layout 0.0 draw 7.3 | rt 216.0]
  FRAME ui=492 total=733 ms at +6450 ms flags=0 [delay 196.1 input 0.0 anim 0.0 layout 0.0 draw 0.1 | rt 241.5]
  FRAME ui=457 total=710 ms at +4400 ms flags=0 [delay 156.2 input 2.2 anim 3.2 layout 0.0 draw 0.4 | rt 253.2]
  FRAME ui=451 total=705 ms at +3217 ms flags=0 [delay 247.8 input 0.6 anim 3.5 layout 0.0 draw 0.4 | rt 253.8]
  FRAME ui=428 total=792 ms at +9950 ms flags=0 [delay 94.9 input 0.0 anim 1.6 layout 0.0 draw 1.2 | rt 363.7]
  FRAME ui=418 total=673 ms at +8667 ms flags=0 [delay 105.2 input 0.1 anim 0.5 layout 0.0 draw 0.4 | rt 255.6]
  FRAME ui=411 total=781 ms at +9633 ms flags=0 [delay 303.4 input 0.0 anim 9.7 layout 0.0 draw 7.5 | rt 370.0]
  FRAME ui=406 total=509 ms at +10383 ms flags=0 [delay 224.1 input 0.0 anim 6.2 layout 0.0 draw 0.3 | rt 102.8]
   (trace 16.3 s, pid 15496, 2659 main-thread slices / 522 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR cat-fling-base (perfetto): doFrame n=117; main-thread CPU per frame: >16ms 2, >32ms 0, >80ms 0, max 26.1 (wall max 348, mostly waiting for the RenderThread: DrawFrame max 358); outside frames: max 4.6 ms CPU
  FRAME cpu 26.1 ms (wall 122.0) at +14287 ms | Choreographer#doFrame 152066
      main thread states (ms): S 83.0 Running 26.1 R+ 8.5 R 4.4
      cpu   26.0 / wall  115.4 ms  d1  Choreographer#doFrame - resynced to 152082 in 17,3ms
        cpu    1.9 / wall    2.4 ms  d2  animation
          cpu    1.7 / wall    2.2 ms  d3  Recomposer:recompose
        cpu   24.1 / wall  112.9 ms  d2  traversal
          cpu   24.0 / wall  112.9 ms  d3  draw-VRI[MainActivity]
            cpu   24.0 / wall   29.8 ms  d4  Record View#draw()
              cpu   22.0 / wall   23.6 ms  d5  AndroidOwner:measureAndLayout
                cpu    5.7 / wall    5.7 ms  d6  Compose:recompose
                cpu    3.2 / wall    4.7 ms  d6  TextStringSimpleNode::measure
                cpu    3.3 / wall    3.3 ms  d6  TextStringSimpleNode::measure
              cpu    1.9 / wall    6.1 ms  d5  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 7.9, TextStringSimpleNode::measure 7.6, AndroidOwner:measureAndLayout 5.0, AndroidOwner:draw 1.9, Compose:applyChanges 1.3, Constructing StaticLayout 0.8, TextLayout:initLayout 0.5
  FRAME cpu 26.0 ms (wall 115.4) at +14293 ms | Choreographer#doFrame - resynced to 152082 in 17,3ms | inside: Choreographer#doFrame 152066
      main thread states (ms): S 83.0 Running 26.0 R 4.4 R+ 2.1
      cpu    1.9 / wall    2.4 ms  d1  animation
        cpu    1.7 / wall    2.2 ms  d2  Recomposer:recompose
      cpu   24.1 / wall  112.9 ms  d1  traversal
        cpu   24.0 / wall  112.9 ms  d2  draw-VRI[MainActivity]
          cpu   24.0 / wall   29.8 ms  d3  Record View#draw()
            cpu   22.0 / wall   23.6 ms  d4  AndroidOwner:measureAndLayout
              cpu    5.7 / wall    5.7 ms  d5  Compose:recompose
              cpu    3.2 / wall    4.7 ms  d5  TextStringSimpleNode::measure
              cpu    3.3 / wall    3.3 ms  d5  TextStringSimpleNode::measure
            cpu    1.9 / wall    6.1 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 7.9, TextStringSimpleNode::measure 7.6, AndroidOwner:measureAndLayout 5.0, AndroidOwner:draw 1.9, Compose:applyChanges 1.3, Constructing StaticLayout 0.8, TextLayout:initLayout 0.5
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 321/cpu 27, ui 116/cpu 18, ui 406/cpu 15, ui 371/cpu 11, ui 295/cpu 11, ui 549/cpu 8, ui 411/cpu 8, ui 264/cpu 7
SP cat-fling-base: CPU samples by thread — main 2%, RenderThread 97%, other threads 0%
  main: exit_to_user_mode_loop 0.1%; preempt_schedule_irq 0.1%; NterpGetShorty 0.1%; [DEDUPED] 0.1%; wo1.run 0.1%; ExecuteNterpImpl 0.0%; QuickImtConflictTrampoline 0.0%; SkNoPixelsDevice::isClipEmpty() const 0.0%; SkStrikeCache::GlobalStrikeCache() 0.0%; __rcu_read_unlock 0.0%
  RenderThread: goldfish_pipe_read_write 75.5%; internal_get_user_pages_fast 8.9%; unpin_user_pages 3.6%; preempt_schedule_irq 2.5%; mod_node_page_state 1.2%; read 0.6%; syscall_enter_from_user_mode 0.6%; QemuPipeStream::commitBufferAndReadFully(unsigned long, void*, unsigned long) 0.3%; __set_errno_internal 0.3%; __errno 0.2%
G42 news-scroll [base rp] valid: frames 47, janky 97.9% | total P50/P90/P95/P99 125/200/200/200 ms | GPU P50/P90 4950/4950 | UI thread (last 47) P50/P90/P99 68.0/148.5/219.1 ms, >16.7 68%, >32 62% | main-thread work P50/P90 1.4/7.3 (layout P90 0.0) | RenderThread P50/P90 103.9/137.3 ms | slow UI 20, slow draw 46
FS news-scroll-base: frames=47 | UI thread as JankStats (vsync→sync done): >32ms 29, >80ms 22, max 219 | total: >32ms 42, >80ms 39, max 328
  FRAME ui=219 total=328 ms at +150 ms flags=0 [delay 128.7 input 0.0 anim 3.2 layout 0.0 draw 0.1 | rt 108.8]
  FRAME ui=211 total=282 ms at +933 ms flags=0 [delay 139.2 input 0.0 anim 28.2 layout 0.0 draw 0.1 | rt 71.2]
  FRAME ui=177 total=302 ms at +100 ms flags=0 [delay 45.6 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 124.8]
  FRAME ui=170 total=282 ms at +4400 ms flags=0 [delay 96.2 input 0.4 anim 3.4 layout 0.0 draw 1.0 | rt 112.1]
  FRAME ui=167 total=265 ms at +283 ms flags=0 [delay 86.0 input 0.0 anim 0.5 layout 0.0 draw 0.1 | rt 98.3]
  FRAME ui=148 total=240 ms at +1817 ms flags=0 [delay 143.0 input 2.3 anim 2.9 layout 0.0 draw 0.2 | rt 91.7]
  FRAME ui=148 total=263 ms at +4500 ms flags=0 [delay 71.1 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 115.2]
  FRAME ui=147 total=254 ms at +4583 ms flags=0 [delay 90.7 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 107.2]
   (trace 14.3 s, pid 15496, 2227 main-thread slices / 694 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR news-scroll-base (perfetto): doFrame n=108; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 8.1 (wall max 157, mostly waiting for the RenderThread: DrawFrame max 132); outside frames: max 6.3 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 11/cpu 8, ui 26/cpu 7, ui 170/cpu 6, ui 145/cpu 6, ui 12/cpu 5, ui 54/cpu 4, ui 106/cpu 4, ui 96/cpu 3
SP news-scroll-base: CPU samples by thread — main 6%, RenderThread 94%, other threads 0%
  main: exit_to_user_mode_loop 0.5%; __vfprintf 0.2%; smp_call_function_many_cond 0.2%; QuickImtConflictTrampoline 0.1%; [DEDUPED] 0.1%; [DEDUPED] ?.equals 0.1%; __futex_wait_ex(void volatile*, bool, int, bool, timespec const*) 0.1%; _raw_spin_unlock_irq 0.1%; _raw_spin_unlock_irqrestore 0.1%; an6.remove 0.1%
  RenderThread: goldfish_pipe_read_write 71.5%; internal_get_user_pages_fast 8.2%; preempt_schedule_irq 5.8%; unpin_user_pages 1.9%; mod_node_page_state 1.0%; syscall_enter_from_user_mode 0.9%; _raw_spin_unlock_irqrestore 0.4%; finish_task_switch 0.3%; selinux_file_permission 0.3%; __read_chk 0.2%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
cat-fling | new | 3/3 | 52 (48–64) | 98 (97–100) | 300 (300–350) | 500 (450–550) | 600 (600–650) | 349 (342–433) | 83 (79–95) | 0.9 (0.3–1.0) | 4.9 (3.0–5.5) | 0.0 (0.0–0.1) | 358 (355–392)
news-scroll | new | 3/3 | 48 (43–66) | 98 (95–100) | 129 (113–150) | 150 (150–200) | 250 (200–250) | 154 (151–174) | 73 (72–91) | 1.0 (0.3–1.7) | 6.2 (5.3–7.9) | 0.0 (0.0–0.0) | 122 (120–130)
cat-fling | base | 3/3 | 55 (50–55) | 100 (98–100) | 300 (300–350) | 550 (550–550) | 750 (700–750) | 442 (412–459) | 78 (73–78) | 1.2 (1.0–1.3) | 4.9 (3.8–8.0) | 0.0 (0.0–0.0) | 390 (383–396)
news-scroll | base | 3/3 | 54 (43–63) | 98 (98–100) | 150 (129–150) | 150 (150–200) | 250 (200–250) | 161 (153–170) | 80 (70–94) | 0.4 (0.4–1.2) | 5.2 (5.0–6.4) | 0.0 (0.0–0.0) | 130 (120–134)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4k_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4k_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: компилиран | Студен старт · 10 | Първи кадър: медиана 2550 мс, последен 3227 мс | Пълно показване: медиана 2983 мс, последно 3379 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: компилиран" text="Студен старт · 10" text="Първи кадър: медиана 2550 мс, последен 3227 мс" text="Пълно показване: медиана 2983 мс, последно 3379 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['4480', '6105', '6331', '6736', '6933', '7148', '7301', '11270', '12106', '12320', '13241', '13648', '13865', '14001', '14202', '15087', '15496']): 2066 in 165 groups
     524  W/Codec2Client: query -- param skipped: index = #.
     367  W/ColorUtils: expected specified color aspects (#:#:#:#)
     152  W/HWUI: Image decoding logging dropped!
     131  E/MediaCodec: Media Quality Service not found.
     131  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     131  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      17  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      17  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      17  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      17  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      17  W/HWUI: Unknown dataspace #
      17  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      17  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       9  W/BasicSecureTextField: 	at jo#.d(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       8  W/BasicSecureTextField: 	at s#.h(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       5  W/BasicSecureTextField: 	at l#.d(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       5  W/BasicSecureTextField: 	at sx#.a(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       5  W/BasicSecureTextField: 	at ci#.c(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4480', '6105', '6331', '6736', '6933', '7148', '7301', '11270', '12106', '12320', '13241', '13648', '13865', '14001', '14202', '15087', '15496']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 22
   skipped-frames events=22 max=125 total=1182
== Davey: 60
   davey events=60 max=2105ms median=856ms
== NativeLink: 17
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## p4m_28

```
part p4m_28; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## p4m_28 — new (1.2.64) alone
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1697 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
(hub38: not on the tab root — back: )
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
G42 my-open [new r1] valid: frames 37, janky 97.3% | total P50/P90/P95/P99 85/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 37) P50/P90/P99 124.5/182.5/216.0 ms, >16.7 81%, >32 78% | main-thread work P50/P90 0.8/7.3 (layout P90 0.1) | RenderThread P50/P90 66.4/137.2 ms | slow UI 11, slow draw 31
G42 my-scroll-1screen [new r1] valid: frames 75, janky 88.0% | total P50/P90/P95/P99 65/200/250/250 ms | GPU P50/P90 -/- | UI thread (last 75) P50/P90/P99 96.9/145.4/155.8 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.3/5.9 (layout P90 0.1) | RenderThread P50/P90 33.9/125.0 ms | slow UI 23, slow draw 54
G42 search-open-close [new r1] valid: frames 82, janky 96.3% | total P50/P90/P95/P99 113/250/250/400 ms | GPU P50/P90 -/- | UI thread (last 66) P50/P90/P99 77.4/302.8/375.6 ms, >16.7 76%, >32 74% | main-thread work P50/P90 0.3/80.6 (layout P90 70.5) | RenderThread P50/P90 48.4/110.1 ms | slow UI 21, slow draw 50
G42 my-open [new r2] valid: frames 24, janky 95.8% | total P50/P90/P95/P99 113/250/250/350 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 140.5/191.1/197.3 ms, >16.7 96%, >32 96% | main-thread work P50/P90 1.4/16.2 (layout P90 0.1) | RenderThread P50/P90 54.7/130.3 ms | slow UI 13, slow draw 18
G42 my-scroll-1screen [new r2] valid: frames 67, janky 88.1% | total P50/P90/P95/P99 53/150/200/250 ms | GPU P50/P90 -/- | UI thread (last 67) P50/P90/P99 87.6/126.2/139.0 ms, >16.7 76%, >32 76% | main-thread work P50/P90 1.2/4.1 (layout P90 0.1) | RenderThread P50/P90 31.8/99.9 ms | slow UI 19, slow draw 44
G42 search-open-close [new r2] valid: frames 36, janky 83.3% | total P50/P90/P95/P99 150/250/250/300 ms | GPU P50/P90 -/- | UI thread (last 28) P50/P90/P99 132.6/283.9/403.9 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.4/94.7 (layout P90 93.4) | RenderThread P50/P90 37.3/97.5 ms | slow UI 21, slow draw 26
G42 my-open [new r3] valid: frames 24, janky 95.8% | total P50/P90/P95/P99 121/250/250/300 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 130.6/175.2/181.0 ms, >16.7 96%, >32 96% | main-thread work P50/P90 2.3/8.1 (layout P90 1.8) | RenderThread P50/P90 74.0/121.2 ms | slow UI 12, slow draw 21
G42 my-scroll-1screen [new r3] valid: frames 72, janky 88.9% | total P50/P90/P95/P99 53/200/200/300 ms | GPU P50/P90 -/- | UI thread (last 72) P50/P90/P99 93.9/134.5/167.0 ms, >16.7 81%, >32 81% | main-thread work P50/P90 1.2/3.7 (layout P90 0.1) | RenderThread P50/P90 29.9/110.7 ms | slow UI 20, slow draw 51
G42 search-open-close [new r3] valid: frames 36, janky 83.3% | total P50/P90/P95/P99 150/250/250/350 ms | GPU P50/P90 -/- | UI thread (last 28) P50/P90/P99 154.7/302.2/325.5 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.5/99.1 (layout P90 84.5) | RenderThread P50/P90 42.3/99.1 ms | slow UI 20, slow draw 25
G42 my-open [new rp] valid: frames 23, janky 95.7% | total P50/P90/P95/P99 113/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 22) P50/P90/P99 152.8/179.5/220.2 ms, >16.7 95%, >32 95% | main-thread work P50/P90 3.5/16.9 (layout P90 0.2) | RenderThread P50/P90 35.4/141.1 ms | slow UI 18, slow draw 21
FS my-open-new: frames=22 | UI thread as JankStats (vsync→sync done): >32ms 21, >80ms 21, max 220 | total: >32ms 21, >80ms 21, max 367
  FRAME ui=220 total=367 ms at +186 ms flags=0 [delay 187.2 input 0.1 anim 6.2 layout 0.2 draw 2.5 | rt 147.2]
  FRAME ui=213 total=234 ms at +168 ms flags=0 [delay 17.1 input 0.1 anim 2.9 layout 0.1 draw 1.1 | rt 30.7]
  FRAME ui=180 total=308 ms at +415 ms flags=0 [delay 147.6 input 0.0 anim 3.1 layout 0.1 draw 0.8 | rt 128.9]
  FRAME ui=178 total=211 ms at +380 ms flags=0 [delay 26.4 input 0.1 anim 15.9 layout 1.5 draw 0.9 | rt 35.5]
  FRAME ui=166 total=305 ms at +1106 ms flags=0 [delay 142.7 input 0.2 anim 14.8 layout 0.1 draw 0.6 | rt 141.1]
  FRAME ui=163 total=294 ms at +769 ms flags=0 [delay 135.0 input 0.1 anim 2.2 layout 3.3 draw 0.6 | rt 130.7]
  FRAME ui=160 total=184 ms at +575 ms flags=0 [delay 29.7 input 0.1 anim 0.4 layout 0.1 draw 0.6 | rt 24.9]
  FRAME ui=156 total=170 ms at +1265 ms flags=0 [delay 4.8 input 0.2 anim 0.4 layout 0.1 draw 1.2 | rt 14.6]
   (atrace 6.0 s, pid 8611, 609 main-thread slices, no thread states; offset assumed 0)
TR my-open-new (atrace): doFrame n=23; main-thread CPU per frame: >16ms 20, >32ms 15, >80ms 11, max 187.4 (wall max 187, mostly waiting for the RenderThread: DrawFrame max 0); outside frames: max 1.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 187.4 ms (wall 187.4) at +3019 ms | Choreographer#doFrame
      cpu  184.3 / wall  184.3 ms  d1  traversal
        cpu  184.2 / wall  184.2 ms  d2  draw
      self CPU by slice (ms): draw 183.1, Recomposer:animation 1.6, Compose:recompose 0.6, AndroidOwner:draw 0.5
      other app threads meanwhile: Jit thread pool: Compiling 47.4; Jit thread pool: JIT compiling boolean fj5.equals(java.lang.Object) 49.8; HeapTaskDaemon: Background concurrent copying GC 123.4
  FRAME cpu 158.8 ms (wall 158.8) at +4104 ms | Choreographer#doFrame
      cpu  158.1 / wall  158.1 ms  d1  traversal
        cpu  158.1 / wall  158.1 ms  d2  draw
      self CPU by slice (ms): draw 156.9, Record View#draw() 0.9
  FRAME cpu 149.8 ms (wall 149.8) at +3241 ms | Choreographer#doFrame
      cpu   15.8 / wall   15.8 ms  d1  animation
        cpu   11.9 / wall   11.9 ms  d2  Recomposer:recompose
          cpu    6.5 / wall    6.5 ms  d3  Compose:onForgotten
            cpu    4.8 / wall    4.8 ms  d4  Compose:onForgotten
              cpu    4.7 / wall    4.7 ms  d5  Compose:onForgotten
      cpu  133.7 / wall  133.7 ms  d1  traversal
        cpu  132.2 / wall  132.2 ms  d2  draw
      self CPU by slice (ms): draw 131.3, Compose:onForgotten 6.2, Recomposer:recompose 3.5, animation 3.4, traversal 1.5, Compose:applyChanges 1.3, Recomposer:animation 0.6, AndroidOwner:draw 0.5
  FRAME cpu 145.3 ms (wall 145.3) at +3937 ms | Choreographer#doFrame
      cpu  144.8 / wall  144.8 ms  d1  traversal
        cpu  144.7 / wall  144.7 ms  d2  draw
      self CPU by slice (ms): draw 144.3
  FRAME cpu 139.6 ms (wall 139.6) at +3598 ms | Choreographer#doFrame
      cpu  137.9 / wall  137.9 ms  d1  traversal
        cpu  137.9 / wall  137.9 ms  d2  draw
      self CPU by slice (ms): draw 134.2, Record View#draw() 3.2, Recomposer:recompose 1.1
SP my-open-new: CPU samples by thread — main 17%, RenderThread 74%, other threads 10%
  main: read_hpet 5.9%; [vdso][+bbf] 1.1%; _raw_spin_unlock_irq 0.8%; _raw_spin_unlock_irqrestore 0.5%; a31.x 0.5%; preempt_schedule_irq 0.5%; MterpCommonTakenBranch 0.3%; MterpGetObjStatic 0.3%; __softirqentry_text_start 0.3%; ai3.c 0.3%
  RenderThread: transfer_max_buffers 43.9%; preempt_schedule_irq 8.1%; _raw_spin_unlock_irqrestore 3.5%; _raw_spin_unlock_irq 3.0%; read_hpet 2.7%; [vdso][+bbf] 2.4%; get_user_pages_fast 2.2%; put_page 1.9%; __softirqentry_text_start 0.5%; (anonymous namespace)::glUniform4fv_enc(void*, int, int, float const*) 0.3%
G42 my-scroll-1screen [new rp] valid: frames 73, janky 89.0% | total P50/P90/P95/P99 61/200/250/250 ms | GPU P50/P90 -/- | UI thread (last 73) P50/P90/P99 104.3/156.0/184.0 ms, >16.7 78%, >32 78% | main-thread work P50/P90 2.8/8.5 (layout P90 0.2) | RenderThread P50/P90 37.2/125.5 ms | slow UI 31, slow draw 60
FS my-scroll-1screen-new: frames=73 | UI thread as JankStats (vsync→sync done): >32ms 57, >80ms 50, max 191 | total: >32ms 65, >80ms 63, max 309
  FRAME ui=192 total=309 ms at +7779 ms flags=0 [delay 143.5 input 0.1 anim 0.4 layout 0.1 draw 0.3 | rt 136.3]
  FRAME ui=184 total=277 ms at +4073 ms flags=0 [delay 141.1 input 1.4 anim 24.3 layout 0.1 draw 0.6 | rt 95.5]
  FRAME ui=177 total=302 ms at +8122 ms flags=0 [delay 153.9 input 0.1 anim 1.1 layout 0.1 draw 0.1 | rt 126.6]
  FRAME ui=174 total=200 ms at +3191 ms flags=0 [delay 54.1 input 0.1 anim 0.4 layout 0.1 draw 0.1 | rt 27.8]
  FRAME ui=173 total=191 ms at +8105 ms flags=0 [delay 13.3 input 0.0 anim 3.0 layout 0.1 draw 0.1 | rt 25.1]
  FRAME ui=162 total=189 ms at +7762 ms flags=0 [delay 15.8 input 0.1 anim 0.5 layout 0.1 draw 0.4 | rt 29.9]
  FRAME ui=158 total=183 ms at +7934 ms flags=0 [delay 27.0 input 0.1 anim 4.4 layout 0.2 draw 0.7 | rt 27.7]
  FRAME ui=156 total=198 ms at +4055 ms flags=0 [delay 10.3 input 0.7 anim 1.6 layout 0.1 draw 1.4 | rt 42.6]
   (atrace 12.0 s, pid 8611, 907 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-1screen-new (atrace): doFrame n=88; main-thread CPU per frame: >16ms 53, >32ms 41, >80ms 27, max 157.5 (wall max 157, mostly waiting for the RenderThread: DrawFrame max 154); outside frames: max 5.8 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 157.5 ms (wall 157.5) at +10886 ms | Choreographer#doFrame
      cpu  153.9 / wall  153.9 ms  d1  traversal
        cpu  153.8 / wall  153.8 ms  d2  draw
      self CPU by slice (ms): draw 153.8, Recomposer:animation 2.9, Choreographer#doFrame 0.6
      other app threads meanwhile: arch_disk_io_1: monitor contention with owner DefaultDispatcher-worker-1 (86 4.6
  FRAME cpu 150.6 ms (wall 150.6) at +11066 ms | Choreographer#doFrame
      cpu  150.4 / wall  150.4 ms  d1  traversal
        cpu  150.3 / wall  150.3 ms  d2  draw
      self CPU by slice (ms): draw 147.8, AndroidOwner:draw 2.4
  FRAME cpu 147.7 ms (wall 147.7) at +6834 ms | Choreographer#doFrame
      cpu  145.4 / wall  145.4 ms  d1  traversal
        cpu  145.2 / wall  145.2 ms  d2  draw
      self CPU by slice (ms): draw 143.8, Compose:applyChanges 0.7, AndroidOwner:measureAndLayout 0.6
  FRAME cpu 144.6 ms (wall 144.6) at +10546 ms | Choreographer#doFrame
      cpu  143.9 / wall  143.9 ms  d1  traversal
        cpu  143.8 / wall  143.8 ms  d2  draw
      self CPU by slice (ms): draw 143.5
      other app threads meanwhile: DefaultDispatch: Lock contention on a thread wait mutex (owner tid: 8627) 33.3; DefaultDispatch: Lock contention on a monitor lock (owner tid: 8663) 36.8; arch_disk_io_3: Lock contention on a monitor lock (owner tid: 8627) 14.6; arch_disk_io_3: monitor contention with owner DefaultDispatcher-worker-1 (86 14.8
  FRAME cpu 134.7 ms (wall 134.7) at +4861 ms | Choreographer#doFrame
      cpu  130.3 / wall  130.3 ms  d1  traversal
        cpu  129.2 / wall  129.2 ms  d2  draw
      self CPU by slice (ms): draw 127.8, Choreographer#doFrame 2.2, traversal 1.1, input 0.8, animation 0.8, AndroidOwner:measureAndLayout 0.7, AndroidOwner:draw 0.5
SP my-scroll-1screen-new: CPU samples by thread — main 13%, RenderThread 74%, other threads 13%
  main: read_hpet 2.4%; [vdso][+bbf] 1.6%; _raw_spin_unlock_irq 1.0%; exit_to_usermode_loop 0.5%; [vdso][+cf5] 0.3%; _raw_spin_unlock_irqrestore 0.3%; csd_lock_wait 0.3%; mutex_spin_on_owner.isra.5 0.3%; preempt_schedule_irq 0.3%; QuickImtConflictTrampoline 0.2%
  RenderThread: transfer_max_buffers 45.7%; preempt_schedule_irq 4.9%; get_user_pages_fast 3.2%; _raw_spin_unlock_irq 2.9%; read_hpet 2.7%; [vdso][+bbf] 2.6%; _raw_spin_unlock_irqrestore 1.3%; put_page 1.2%; __softirqentry_text_start 0.7%; exit_to_usermode_loop 0.5%
G42 search-open-close [new rp] valid: frames 36, janky 83.3% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 29) P50/P90/P99 123.3/340.9/370.4 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.7/74.7 (layout P90 44.7) | RenderThread P50/P90 45.3/109.6 ms | slow UI 25, slow draw 25
FS search-open-close-new: frames=29 | UI thread as JankStats (vsync→sync done): >32ms 23, >80ms 21, max 370 | total: >32ms 23, >80ms 22, max 507
  FRAME ui=370 total=422 ms at +1478 ms flags=0 [delay 198.9 input 0.2 anim 0.8 layout 0.1 draw 0.6 | rt 51.7]
  FRAME ui=360 total=507 ms at +1307 ms flags=0 [delay 172.2 input 0.0 anim 0.7 layout 44.7 draw 1.5 | rt 147.2]
  FRAME ui=353 total=358 ms at +2247 ms flags=0 [delay 216.1 input 0.1 anim 0.6 layout 33.4 draw 1.0 | rt 5.5]
  FRAME ui=341 total=377 ms at +2119 ms flags=0 [delay 109.6 input 0.1 anim 1.3 layout 40.7 draw 1.9 | rt 35.8]
  FRAME ui=269 total=312 ms at +26 ms flags=1 [delay 219.2 input 0.1 anim 1.5 layout 11.0 draw 5.0 | rt 43.4]
  FRAME ui=234 total=300 ms at +1221 ms flags=0 [delay 82.5 input 0.1 anim 0.4 layout 31.8 draw 0.4 | rt 66.0]
  FRAME ui=223 total=293 ms at +472 ms flags=0 [delay 178.0 input 0.3 anim 0.8 layout 0.1 draw 0.4 | rt 69.9]
  FRAME ui=215 total=341 ms at +1114 ms flags=1 [delay 100.3 input 0.1 anim 0.3 layout 86.8 draw 0.5 | rt 152.6]
   (atrace 7.3 s, pid 8611, 495 main-thread slices, no thread states; offset assumed 0)
TR search-open-close-new (atrace): doFrame n=38; main-thread CPU per frame: >16ms 23, >32ms 22, >80ms 12, max 234.5 (wall max 234, mostly waiting for the RenderThread: DrawFrame max 187); outside frames: max 15.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 234.5 ms (wall 234.5) at +4270 ms | Choreographer#doFrame
      cpu  233.0 / wall  233.0 ms  d1  traversal
        cpu   33.0 / wall   33.0 ms  d2  draw
        cpu  192.4 / wall  192.4 ms  d2  draw
      self CPU by slice (ms): draw 223.3, traversal 7.6, AndroidOwner:measureAndLayout 1.3, animation 1.2
  FRAME cpu 228.1 ms (wall 228.1) at +2056 ms | Choreographer#doFrame
      cpu   65.3 / wall   65.3 ms  d1  animation
        cpu   63.8 / wall   63.8 ms  d2  Recomposer:recompose
          cpu   57.7 / wall   57.7 ms  d3  Compose:onRemembered
      cpu  161.9 / wall  161.9 ms  d1  traversal
        cpu   13.8 / wall   13.8 ms  d2  draw
          cpu    8.4 / wall    8.4 ms  d3  Record View#draw()
        cpu   17.4 / wall   17.4 ms  d2  Compose:recompose
        cpu    7.3 / wall    7.3 ms  d2  measure
          cpu    7.2 / wall    7.2 ms  d3  AndroidOwner:onMeasure
      self CPU by slice (ms): traversal 121.0, Compose:onRemembered 58.7, Compose:recompose 24.0, draw 5.4, AndroidOwner:draw 5.4, AndroidOwner:measureAndLayout 2.6, AndroidOwner:onMeasure 2.4, Compose:applyChanges 1.8
  FRAME cpu 217.6 ms (wall 217.6) at +3501 ms | Choreographer#doFrame
      cpu  196.8 / wall  196.8 ms  d1  traversal
        cpu   44.5 / wall   44.5 ms  d2  draw
        cpu  151.8 / wall  151.8 ms  d2  draw
      self CPU by slice (ms): draw 193.5, Choreographer#doFrame 20.1, AndroidOwner:measureAndLayout 1.5, Compose:onPositionedCallbacks 0.6, traversal 0.5
  FRAME cpu 210.4 ms (wall 210.4) at +3718 ms | Choreographer#doFrame
      cpu  209.3 / wall  209.3 ms  d1  traversal
        cpu  209.2 / wall  209.2 ms  d2  draw
      self CPU by slice (ms): draw 208.7, animation 0.6
  FRAME cpu 171.8 ms (wall 171.8) at +2520 ms | Choreographer#doFrame
      cpu  170.9 / wall  170.9 ms  d1  traversal
        cpu   84.0 / wall   84.0 ms  d2  draw
        cpu   86.7 / wall   86.7 ms  d2  draw
      self CPU by slice (ms): draw 170.0
SP search-open-close-new: CPU samples by thread — main 16%, RenderThread 84%, other threads 1%
  main: read_hpet 2.9%; _raw_spin_unlock_irq 2.7%; [vdso][+bbf] 1.6%; _raw_spin_unlock_irqrestore 1.1%; preempt_schedule_irq 0.5%; ul2.S 0.5%; ai3.f 0.3%; android.app.ContextImpl.getUser [DEDUPED] 0.3%; android.content.res.Configuration.readFromParcel 0.3%; android.graphics.Matrix.nPostRotate [DEDUPED] 0.3%
  RenderThread: transfer_max_buffers 55.2%; preempt_schedule_irq 6.1%; [vdso][+bbf] 3.2%; get_user_pages_fast 3.2%; _raw_spin_unlock_irq 2.9%; read_hpet 2.4%; put_page 1.6%; _raw_spin_unlock_irqrestore 1.1%; SkLiteDL::draw(SkCanvas*) const 0.5%; __softirqentry_text_start 0.5%
## p4m_28 — base (1.2.63) alone
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1943 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-p4m_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4m_28-base: no hint for the other card at the end of the hub
MEMBER-IN p4m_28-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## M-p4m_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4m_28-base: no hint for the other card at the end of the hub
MEMBER-IN p4m_28-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
SIGNED-IN base: demo reader yes, demo member NO — HARNESS: not both; rows of this build are marked
G42 my-open [base r1] valid: frames 35, janky 100.0% | total P50/P90/P95/P99 89/200/250/250 ms | GPU P50/P90 -/- | UI thread (last 35) P50/P90/P99 107.0/157.8/236.3 ms, >16.7 83%, >32 80% | main-thread work P50/P90 1.0/8.2 (layout P90 0.1) | RenderThread P50/P90 57.1/108.3 ms | slow UI 14, slow draw 29
G42 my-scroll-1screen [base r1] valid: frames 69, janky 88.4% | total P50/P90/P95/P99 77/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 69) P50/P90/P99 96.2/127.0/164.2 ms, >16.7 75%, >32 75% | main-thread work P50/P90 1.4/5.3 (layout P90 0.1) | RenderThread P50/P90 38.9/104.7 ms | slow UI 30, slow draw 52
G42 search-open-close [base r1] valid: frames 90, janky 96.7% | total P50/P90/P95/P99 101/250/250/400 ms | GPU P50/P90 -/- | UI thread (last 70) P50/P90/P99 56.5/297.7/428.6 ms, >16.7 73%, >32 69% | main-thread work P50/P90 0.4/72.1 (layout P90 65.2) | RenderThread P50/P90 39.3/100.1 ms | slow UI 16, slow draw 53
G42 my-open [base r2] valid: frames 32, janky 96.9% | total P50/P90/P95/P99 113/200/250/250 ms | GPU P50/P90 -/- | UI thread (last 31) P50/P90/P99 121.9/159.6/171.5 ms, >16.7 97%, >32 97% | main-thread work P50/P90 1.5/6.9 (layout P90 0.1) | RenderThread P50/P90 52.5/121.2 ms | slow UI 14, slow draw 25
G42 my-scroll-1screen [base r2] valid: frames 71, janky 90.1% | total P50/P90/P95/P99 69/150/200/250 ms | GPU P50/P90 -/- | UI thread (last 71) P50/P90/P99 91.2/119.7/158.3 ms, >16.7 80%, >32 80% | main-thread work P50/P90 1.2/5.6 (layout P90 0.1) | RenderThread P50/P90 57.9/103.8 ms | slow UI 22, slow draw 54
G42 search-open-close [base r2]: INVALID — set-up: no „Моето“ tab (attempt 1)
G42 search-open-close [base r2] valid: frames 37, janky 86.5% | total P50/P90/P95/P99 133/200/250/300 ms | GPU P50/P90 -/- | UI thread (last 30) P50/P90/P99 90.3/263.5/439.4 ms, >16.7 77%, >32 73% | main-thread work P50/P90 1.3/89.0 (layout P90 87.6) | RenderThread P50/P90 27.7/107.8 ms | slow UI 6, slow draw 4
G42 my-open [base r3] valid: frames 27, janky 96.3% | total P50/P90/P95/P99 61/200/250/300 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 117.7/155.1/188.9 ms, >16.7 96%, >32 96% | main-thread work P50/P90 1.0/5.0 (layout P90 0.1) | RenderThread P50/P90 31.1/105.4 ms | slow UI 12, slow draw 20
G42 my-scroll-1screen [base r3] valid: frames 73, janky 90.4% | total P50/P90/P95/P99 53/200/200/200 ms | GPU P50/P90 -/- | UI thread (last 73) P50/P90/P99 98.5/123.0/141.2 ms, >16.7 79%, >32 79% | main-thread work P50/P90 1.2/3.8 (layout P90 0.1) | RenderThread P50/P90 31.6/105.0 ms | slow UI 25, slow draw 55
G42 search-open-close [base r3] valid: frames 35, janky 80.0% | total P50/P90/P95/P99 150/250/250/250 ms | GPU P50/P90 -/- | UI thread (last 28) P50/P90/P99 130.9/262.5/321.0 ms, >16.7 79%, >32 79% | main-thread work P50/P90 0.9/109.6 (layout P90 108.3) | RenderThread P50/P90 43.9/106.9 ms | slow UI 21, slow draw 24
G42 my-open [base rp] valid: frames 25, janky 92.0% | total P50/P90/P95/P99 109/200/250/300 ms | GPU P50/P90 -/- | UI thread (last 24) P50/P90/P99 125.6/166.0/209.7 ms, >16.7 96%, >32 96% | main-thread work P50/P90 4.4/15.7 (layout P90 1.1) | RenderThread P50/P90 33.8/116.5 ms | slow UI 16, slow draw 22
FS my-open-base: frames=24 | UI thread as JankStats (vsync→sync done): >32ms 23, >80ms 23, max 210 | total: >32ms 23, >80ms 23, max 354
  FRAME ui=210 total=242 ms at +136 ms flags=0 [delay 28.1 input 0.1 anim 1.5 layout 0.1 draw 2.7 | rt 33.1]
  FRAME ui=205 total=354 ms at +173 ms flags=0 [delay 172.5 input 0.1 anim 1.0 layout 0.1 draw 1.0 | rt 148.9]
  FRAME ui=166 total=198 ms at +362 ms flags=0 [delay 26.7 input 0.9 anim 26.8 layout 0.1 draw 1.0 | rt 32.7]
  FRAME ui=161 total=268 ms at +400 ms flags=0 [delay 129.8 input 0.0 anim 1.3 layout 0.1 draw 0.7 | rt 107.2]
  FRAME ui=140 total=244 ms at +703 ms flags=0 [delay 131.2 input 0.1 anim 4.7 layout 0.1 draw 0.5 | rt 104.2]
  FRAME ui=138 total=170 ms at +533 ms flags=0 [delay 32.5 input 0.1 anim 10.4 layout 1.1 draw 4.1 | rt 33.8]
  FRAME ui=133 total=140 ms at +1535 ms flags=0 [delay 2.8 input 0.1 anim 0.5 layout 0.4 draw 0.4 | rt 7.5]
  FRAME ui=129 total=241 ms at +1119 ms flags=0 [delay 114.5 input 0.1 anim 0.4 layout 0.1 draw 0.5 | rt 111.9]
   (atrace 5.5 s, pid 15617, 609 main-thread slices, no thread states; offset assumed 0)
TR my-open-base (atrace): doFrame n=25; main-thread CPU per frame: >16ms 20, >32ms 17, >80ms 12, max 181.8 (wall max 182, mostly waiting for the RenderThread: DrawFrame max 181); outside frames: max 0.7 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 181.8 ms (wall 181.8) at +2917 ms | Choreographer#doFrame
      cpu  180.1 / wall  180.1 ms  d1  traversal
        cpu  180.0 / wall  180.0 ms  d2  draw
      self CPU by slice (ms): draw 177.4, AndroidOwner:draw 2.2
  FRAME cpu 139.5 ms (wall 139.5) at +3142 ms | Choreographer#doFrame
      cpu   26.7 / wall   26.7 ms  d1  animation
        cpu    7.3 / wall    7.3 ms  d2  Recomposer:animation
        cpu   19.3 / wall   19.3 ms  d2  Recomposer:recompose
          cpu    4.5 / wall    4.5 ms  d3  Compose:applyChanges
          cpu   12.1 / wall   12.1 ms  d3  Compose:onForgotten
            cpu   10.1 / wall   10.1 ms  d4  Compose:onForgotten
              cpu   10.0 / wall   10.0 ms  d5  Compose:onForgotten
                cpu    8.5 / wall    8.5 ms  d6  Compose:onForgotten
      cpu  111.7 / wall  111.7 ms  d1  traversal
        cpu  111.6 / wall  111.6 ms  d2  draw
      self CPU by slice (ms): draw 110.7, Compose:onForgotten 11.4, Recomposer:animation 7.3, Compose:applyChanges 4.5, Compose:recompose 1.5, Choreographer#doFrame 1.1, Recomposer:recompose 1.0, AndroidOwner:draw 0.5
      other app threads meanwhile: HeapTaskDaemon: Background concurrent copying GC 129.4
  FRAME cpu 134.0 ms (wall 134.0) at +4291 ms | Choreographer#doFrame
      cpu  132.5 / wall  132.5 ms  d1  traversal
        cpu  129.8 / wall  129.8 ms  d2  draw
      self CPU by slice (ms): draw 129.4, traversal 2.7, Choreographer#doFrame 1.0
  FRAME cpu 127.8 ms (wall 127.8) at +3459 ms | Choreographer#doFrame
      cpu  127.2 / wall  127.2 ms  d1  traversal
        cpu  127.1 / wall  127.1 ms  d2  draw
      self CPU by slice (ms): draw 126.6
  FRAME cpu 120.0 ms (wall 120.0) at +3866 ms | Choreographer#doFrame
      cpu  119.4 / wall  119.4 ms  d1  traversal
        cpu  119.4 / wall  119.4 ms  d2  draw
      self CPU by slice (ms): draw 118.9
SP my-open-base: CPU samples by thread — main 16%, RenderThread 73%, other threads 11%
  main: read_hpet 4.8%; [vdso][+bbf] 1.0%; _raw_spin_unlock_irq 0.8%; _raw_spin_unlock_irqrestore 0.8%; MterpShouldSwitchInterpreters 0.5%; exit_to_usermode_loop 0.5%; preempt_schedule_irq 0.5%; QuickImtConflictTrampoline 0.2%; QuickToInterpreterBridge 0.2%; __bpf_prog_run 0.2%
  RenderThread: transfer_max_buffers 49.8%; preempt_schedule_irq 6.1%; _raw_spin_unlock_irq 4.0%; get_user_pages_fast 2.5%; [vdso][+bbf] 2.0%; read_hpet 2.0%; _raw_spin_unlock_irqrestore 1.5%; put_page 0.8%; __softirqentry_text_start 0.5%; queue_work_on 0.5%
G42 my-scroll-1screen [base rp] valid: frames 72, janky 87.5% | total P50/P90/P95/P99 77/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 72) P50/P90/P99 100.8/134.5/153.8 ms, >16.7 78%, >32 76% | main-thread work P50/P90 1.7/7.8 (layout P90 0.1) | RenderThread P50/P90 53.1/105.6 ms | slow UI 27, slow draw 55
FS my-scroll-1screen-base: frames=72 | UI thread as JankStats (vsync→sync done): >32ms 55, >80ms 49, max 162 | total: >32ms 64, >80ms 64, max 270
  FRAME ui=162 total=270 ms at +5989 ms flags=0 [delay 146.7 input 0.1 anim 0.0 layout 0.1 draw 0.2 | rt 107.8]
  FRAME ui=154 total=162 ms at +3310 ms flags=0 [delay 32.2 input 0.0 anim 0.5 layout 0.1 draw 0.3 | rt 24.4]
  FRAME ui=151 total=165 ms at +6440 ms flags=0 [delay 24.5 input 0.7 anim 0.6 layout 0.1 draw 4.2 | rt 31.3]
  FRAME ui=144 total=171 ms at +4280 ms flags=0 [delay 78.9 input 0.1 anim 0.3 layout 0.1 draw 0.1 | rt 31.5]
  FRAME ui=144 total=244 ms at +5693 ms flags=0 [delay 134.2 input 0.1 anim 0.0 layout 0.1 draw 0.4 | rt 100.0]
  FRAME ui=138 total=233 ms at +6475 ms flags=0 [delay 122.7 input 1.7 anim 0.9 layout 0.1 draw 0.4 | rt 102.9]
  FRAME ui=137 total=144 ms at +4127 ms flags=0 [delay 15.3 input 0.1 anim 0.0 layout 1.4 draw 0.1 | rt 37.5]
  FRAME ui=134 total=163 ms at +5520 ms flags=0 [delay 20.7 input 0.1 anim 0.0 layout 0.1 draw 0.8 | rt 29.0]
   (atrace 12.3 s, pid 15617, 837 main-thread slices, no thread states; offset assumed 0)
TR my-scroll-1screen-base (atrace): doFrame n=88; main-thread CPU per frame: >16ms 49, >32ms 37, >80ms 24, max 161.5 (wall max 161, mostly waiting for the RenderThread: DrawFrame max 127); outside frames: max 0.5 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 161.5 ms (wall 161.5) at +8517 ms | Choreographer#doFrame
      cpu  161.3 / wall  161.3 ms  d1  traversal
        cpu  153.9 / wall  153.9 ms  d2  draw
      self CPU by slice (ms): draw 153.6, traversal 7.4
  FRAME cpu 141.6 ms (wall 141.6) at +8229 ms | Choreographer#doFrame
      cpu  141.4 / wall  141.4 ms  d1  traversal
        cpu  129.5 / wall  129.5 ms  d2  draw
      self CPU by slice (ms): draw 129.3, traversal 11.8
  FRAME cpu 132.8 ms (wall 132.8) at +9007 ms | Choreographer#doFrame
      cpu  131.4 / wall  131.4 ms  d1  traversal
        cpu  131.3 / wall  131.3 ms  d2  draw
          cpu    4.2 / wall    4.2 ms  d3  Record View#draw()
      self CPU by slice (ms): draw 127.1, AndroidOwner:draw 3.0, Record View#draw() 0.9, input 0.5
  FRAME cpu 121.4 ms (wall 121.4) at +2683 ms | Choreographer#doFrame
      cpu  119.5 / wall  119.5 ms  d1  traversal
        cpu  119.4 / wall  119.4 ms  d2  draw
          cpu    5.4 / wall    5.4 ms  d3  Record View#draw()
            cpu    4.9 / wall    4.9 ms  d4  AndroidOwner:measureAndLayout
              cpu    3.8 / wall    3.8 ms  d5  TextStringSimpleNode::measure
      self CPU by slice (ms): draw 114.0, TextStringSimpleNode::measure 3.3, TextLayout:initLayout 0.9, AndroidOwner:measureAndLayout 0.8
  FRAME cpu 119.2 ms (wall 119.2) at +8381 ms | Choreographer#doFrame
      cpu  119.0 / wall  119.0 ms  d1  traversal
        cpu  118.9 / wall  118.9 ms  d2  draw
      self CPU by slice (ms): draw 118.7
SP my-scroll-1screen-base: CPU samples by thread — main 15%, RenderThread 84%, other threads 1%
  main: read_hpet 4.3%; [vdso][+bbf] 2.9%; _raw_spin_unlock_irq 1.3%; exit_to_usermode_loop 0.8%; [vdso][+cf5] 0.3%; __softirqentry_text_start 0.3%; _raw_spin_unlock_irqrestore 0.3%; __errno 0.2%; __sfvwrite 0.2%; android.view.View.updateDisplayListIfDirty 0.2%
  RenderThread: transfer_max_buffers 50.4%; preempt_schedule_irq 5.4%; _raw_spin_unlock_irq 4.5%; get_user_pages_fast 4.3%; [vdso][+bbf] 4.0%; _raw_spin_unlock_irqrestore 2.6%; read_hpet 2.6%; put_page 1.1%; __softirqentry_text_start 0.8%; mutex_spin_on_owner.isra.5 0.8%
G42 search-open-close [base rp] valid: frames 36, janky 83.3% | total P50/P90/P95/P99 150/300/350/350 ms | GPU P50/P90 -/- | UI thread (last 29) P50/P90/P99 109.7/280.7/420.8 ms, >16.7 76%, >32 76% | main-thread work P50/P90 1.8/92.3 (layout P90 87.1) | RenderThread P50/P90 43.0/78.3 ms | slow UI 8, slow draw 5
FS search-open-close-base: frames=29 | UI thread as JankStats (vsync→sync done): >32ms 22, >80ms 18, max 421 | total: >32ms 22, >80ms 22, max 462
  FRAME ui=421 total=462 ms at +2108 ms flags=0 [delay 236.3 input 0.1 anim 0.3 layout 107.9 draw 0.1 | rt 41.8]
  FRAME ui=347 total=387 ms at +1040 ms flags=0 [delay 338.0 input 0.1 anim 0.5 layout 6.9 draw 0.4 | rt 40.6]
  FRAME ui=310 total=335 ms at +1425 ms flags=0 [delay 125.5 input 0.1 anim 4.2 layout 87.1 draw 0.9 | rt 27.6]
  FRAME ui=281 total=351 ms at +2354 ms flags=0 [delay 196.0 input 0.0 anim 0.8 layout 34.0 draw 1.4 | rt 74.6]
  FRAME ui=269 total=331 ms at +2073 ms flags=1 [delay 2.7 input 1.8 anim 0.0 layout 218.7 draw 4.4 | rt 62.0]
  FRAME ui=269 total=332 ms at +1565 ms flags=0 [delay 168.0 input 0.1 anim 0.5 layout 0.1 draw 1.3 | rt 67.7]
  FRAME ui=253 total=273 ms at +38 ms flags=1 [delay 155.3 input 0.1 anim 3.3 layout 34.5 draw 4.3 | rt 21.2]
  FRAME ui=230 total=341 ms at +1005 ms flags=1 [delay 37.8 input 2.0 anim 0.9 layout 169.8 draw 0.9 | rt 127.8]
   (atrace 7.7 s, pid 15617, 496 main-thread slices, no thread states; offset assumed 0)
TR search-open-close-base (atrace): doFrame n=39; main-thread CPU per frame: >16ms 20, >32ms 19, >80ms 11, max 335.0 (wall max 335, mostly waiting for the RenderThread: DrawFrame max 138); outside frames: max 3.3 ms CPU [no thread states: CPU = wall minus RenderThread waits]
  FRAME cpu 335.0 ms (wall 335.0) at +3138 ms | Choreographer#doFrame
      cpu  332.0 / wall  332.0 ms  d1  traversal
        cpu   20.9 / wall   20.9 ms  d2  draw
      self CPU by slice (ms): traversal 310.3, draw 20.1, Choreographer#doFrame 2.1, Recomposer:animation 0.8, Record View#draw() 0.6
  FRAME cpu 268.5 ms (wall 268.5) at +4172 ms | Choreographer#doFrame
      cpu  266.5 / wall  266.5 ms  d1  traversal
        cpu   45.5 / wall   45.5 ms  d2  draw
        cpu   47.9 / wall   47.9 ms  d2  draw
      self CPU by slice (ms): traversal 172.3, draw 86.3, TextStringSimpleNode::measure 3.2, AndroidOwner:measureAndLayout 2.4, Choreographer#doFrame 1.9, compose:lazy:cache_window:keepAroundItems 1.0
  FRAME cpu 186.1 ms (wall 186.1) at +4441 ms | Choreographer#doFrame
      cpu  185.7 / wall  185.7 ms  d1  traversal
        cpu   73.0 / wall   73.0 ms  d2  draw
        cpu   77.7 / wall   77.7 ms  d2  draw
      self CPU by slice (ms): draw 148.7, traversal 34.9, AndroidOwner:measureAndLayout 1.9
  FRAME cpu 182.2 ms (wall 182.2) at +3647 ms | Choreographer#doFrame
      cpu  177.8 / wall  177.8 ms  d1  traversal
        cpu   86.9 / wall   86.9 ms  d2  draw
        cpu   90.8 / wall   90.8 ms  d2  draw
      self CPU by slice (ms): draw 175.2, Recomposer:animation 3.7, AndroidOwner:measureAndLayout 1.6
  FRAME cpu 145.1 ms (wall 145.1) at +2118 ms | Choreographer#doFrame
      cpu   58.9 / wall   58.9 ms  d1  animation
        cpu    5.5 / wall    5.5 ms  d2  Recomposer:animation
        cpu   53.3 / wall   53.3 ms  d2  Recomposer:recompose
          cpu   49.2 / wall   49.2 ms  d3  Compose:onRemembered
      cpu   85.9 / wall   85.9 ms  d1  traversal
        cpu   26.6 / wall   26.6 ms  d2  draw
          cpu    5.5 / wall    5.5 ms  d3  Record View#draw()
            cpu    5.0 / wall    5.0 ms  d4  AndroidOwner:measureAndLayout
        cpu    9.4 / wall    9.4 ms  d2  Compose:recompose
        cpu   16.5 / wall   16.5 ms  d2  measure
          cpu   16.4 / wall   16.4 ms  d3  AndroidOwner:onMeasure
      self CPU by slice (ms): Compose:onRemembered 51.7, traversal 28.4, Compose:recompose 22.9, draw 21.0, Recomposer:animation 5.5, AndroidOwner:measureAndLayout 4.5, AndroidOwner:onMeasure 2.6, Compose:applyChanges 1.6
      other app threads meanwhile: Binder:15617_5: monitor contention with owner main (15617) at boolean androi 9.3
SP search-open-close-base: CPU samples by thread — main 17%, RenderThread 83%, other threads 0%
  main: read_hpet 4.2%; _raw_spin_unlock_irq 3.1%; [vdso][+bbf] 1.8%; _raw_spin_unlock_irqrestore 1.6%; exit_to_usermode_loop 0.7%; [vdso][+cf5] 0.2%; _sk_srcover_sse41_lowp 0.2%; an.D 0.2%; android.animation.ValueAnimator.endAnimation 0.2%; android.text.StaticLayout.generate 0.2%
  RenderThread: transfer_max_buffers 56.0%; preempt_schedule_irq 4.2%; [vdso][+bbf] 3.1%; _raw_spin_unlock_irq 2.7%; get_user_pages_fast 2.5%; put_page 2.2%; read_hpet 1.8%; _raw_spin_unlock_irqrestore 1.3%; __bpf_prog_run 0.5%; entry_SYSCALL_64_after_swapgs 0.5%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 3/3 | 24 (24–37) | 96 (96–97) | 113 (85–121) | 250 (250–250) | 300 (300–350) | 182 (175–191) | 96 (81–96) | 1.4 (0.8–2.3) | 8.1 (7.3–16) | 0.1 (0.1–1.8) | 130 (121–137)
my-scroll-1screen | new | 3/3 | 72 (67–75) | 88 (88–89) | 53 (53–65) | 200 (150–200) | 250 (250–300) | 134 (126–145) | 79 (76–81) | 1.2 (1.2–1.3) | 4.1 (3.7–5.9) | 0.1 (0.1–0.1) | 111 (100–125)
search-open-close | new | 3/3 | 36 (36–82) | 83 (83–96) | 150 (113–150) | 250 (250–250) | 350 (300–400) | 302 (284–303) | 79 (76–79) | 1.4 (0.3–1.5) | 95 (81–99) | 84 (70–93) | 99 (98–110)
my-open | base | 3/3 | 32 (27–35) | 97 (96–100) | 89 (61–113) | 200 (200–200) | 250 (250–300) | 158 (155–160) | 96 (83–97) | 1.0 (1.0–1.5) | 6.9 (5.0–8.2) | 0.1 (0.1–0.1) | 108 (105–121)
my-scroll-1screen | base | 3/3 | 71 (69–73) | 90 (88–90) | 69 (53–77) | 150 (150–200) | 200 (200–250) | 123 (120–127) | 80 (75–80) | 1.2 (1.2–1.4) | 5.3 (3.8–5.6) | 0.1 (0.1–0.1) | 105 (104–105)
search-open-close | base | 3/4 | 37 (35–90) | 86 (80–97) | 133 (101–150) | 250 (200–250) | 300 (250–400) | 264 (262–298) | 77 (73–79) | 0.9 (0.4–1.3) | 89 (72–110) | 88 (65–108) | 107 (100–108)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4m_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4m_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: компилиран | Студен старт · 10 | Първи кадър: медиана 1059 мс, последен 918 мс | Пълно показване: медиана 1135 мс, последно 1106 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: компилиран" text="Студен старт · 10" text="Първи кадър: медиана 1059 мс, последен 918 мс" text="Пълно показване: медиана 1135 мс, последно 1106 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['6039', '7623', '7794', '8137', '8299', '8494', '8611', '11346', '12243', '12411', '13374', '13772', '13968', '14098', '14286', '15223', '15617']): 385 in 124 groups
      21  E/eglCodecCommon: glUtilsParamSize: unknow param #
      17  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      17  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       5  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       5  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       5  W/BasicSecureTextField: 	at jo#.d(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       4  W/BasicSecureTextField: 	at aq#.a(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       4  W/BasicSecureTextField: 	at s#.h(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       4  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at cn#.d(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       3  W/BasicSecureTextField: 	at m#.a(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at d#.invoke(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at r#.c(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at r#.invoke(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at gj#.b(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at f#.a(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at r#.e(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at r#.f(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at wa.invoke(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at jp#.H(Unknown Source:#)
       3  W/BasicSecureTextField: 	at ul#.n(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at a#.j(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       3  W/BasicSecureTextField: 	at wn#.a(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6039', '7623', '7794', '8137', '8299', '8494', '8611', '11346', '12243', '12411', '13374', '13772', '13968', '14098', '14286', '15223', '15617']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=37 total=230
== Davey: 9
   davey events=9 max=978ms median=829ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## p4m_36x

```
part p4m_36x; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## p4m_36x — new (1.2.64) alone
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3443 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
G42 my-open [new r1] valid: frames 15, janky 100.0% | total P50/P90/P95/P99 400/600/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 365.6/419.6/450.0 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.8/6.3 (layout P90 0.0) | RenderThread P50/P90 305.7/366.0 ms | slow UI 6, slow draw 15
G42 my-scroll-1screen [new r1] valid: frames 48, janky 100.0% | total P50/P90/P95/P99 250/450/550/600 ms | GPU P50/P90 4950/4950 | UI thread (last 48) P50/P90/P99 213.9/341.3/488.7 ms, >16.7 75%, >32 73% | main-thread work P50/P90 1.0/2.5 (layout P90 0.0) | RenderThread P50/P90 189.8/308.4 ms | slow UI 22, slow draw 48
G42 search-open-close [new r1] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 600/950/1050/1050 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 513.8/743.3/804.7 ms, >16.7 91%, >32 82% | main-thread work P50/P90 3.2/30.0 (layout P90 0.5) | RenderThread P50/P90 257.0/447.1 ms | slow UI 11, slow draw 17
G42 my-open [new r2] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 300/350/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 230.7/272.5/374.4 ms, >16.7 94%, >32 94% | main-thread work P50/P90 0.8/7.6 (layout P90 0.0) | RenderThread P50/P90 180.4/225.8 ms | slow UI 10, slow draw 18
G42 my-scroll-1screen [new r2] valid: frames 53, janky 100.0% | total P50/P90/P95/P99 250/450/500/550 ms | GPU P50/P90 4950/4950 | UI thread (last 53) P50/P90/P99 173.2/361.2/417.0 ms, >16.7 70%, >32 70% | main-thread work P50/P90 0.9/2.3 (layout P90 0.0) | RenderThread P50/P90 189.2/309.0 ms | slow UI 17, slow draw 53
G42 search-open-close [new r2] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 550/950/1250/1250 ms | GPU P50/P90 4950/4950 | UI thread (last 7) P50/P90/P99 587.8/888.0/1293.3 ms, >16.7 71%, >32 71% | main-thread work P50/P90 6.1/158.6 (layout P90 0.0) | RenderThread P50/P90 229.0/292.8 ms | slow UI 13, slow draw 16
G42 my-open [new r3] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 450/550/650/650 ms | GPU P50/P90 4950/4950 | UI thread (last 12) P50/P90/P99 331.6/507.6/549.2 ms, >16.7 92%, >32 92% | main-thread work P50/P90 2.3/7.8 (layout P90 0.0) | RenderThread P50/P90 325.6/372.5 ms | slow UI 7, slow draw 13
G42 my-scroll-1screen [new r3] valid: frames 47, janky 100.0% | total P50/P90/P95/P99 250/450/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 47) P50/P90/P99 179.3/319.6/432.6 ms, >16.7 68%, >32 68% | main-thread work P50/P90 1.0/2.5 (layout P90 0.0) | RenderThread P50/P90 194.7/311.2 ms | slow UI 15, slow draw 47
G42 search-open-close [new r3] valid: frames 15, janky 100.0% | total P50/P90/P95/P99 550/950/1350/1350 ms | GPU P50/P90 4950/4950 | UI thread (last 7) P50/P90/P99 572.0/628.5/1108.2 ms, >16.7 71%, >32 71% | main-thread work P50/P90 8.8/39.0 (layout P90 0.0) | RenderThread P50/P90 315.2/398.6 ms | slow UI 14, slow draw 14
G42 my-open [new rp] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 400/500/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 336.3/381.7/386.8 ms, >16.7 92%, >32 92% | main-thread work P50/P90 1.3/4.7 (layout P90 0.0) | RenderThread P50/P90 284.6/347.7 ms | slow UI 9, slow draw 14
FS my-open-new: frames=13 | UI thread as JankStats (vsync→sync done): >32ms 12, >80ms 12, max 387 | total: >32ms 13, >80ms 12, max 683
  FRAME ui=387 total=656 ms at +133 ms flags=0 [delay 242.1 input 0.0 anim 0.9 layout 0.0 draw 1.4 | rt 269.8]
  FRAME ui=382 total=680 ms at +867 ms flags=0 [delay 190.2 input 0.0 anim 0.3 layout 0.0 draw 0.5 | rt 298.7]
  FRAME ui=372 total=619 ms at +1617 ms flags=0 [delay 188.3 input 0.0 anim 0.3 layout 0.0 draw 0.5 | rt 247.4]
  FRAME ui=359 total=637 ms at +1250 ms flags=0 [delay 120.7 input 0.0 anim 0.2 layout 0.0 draw 0.4 | rt 278.8]
  FRAME ui=343 total=576 ms at +1817 ms flags=0 [delay 174.3 input 0.0 anim 0.4 layout 0.0 draw 0.5 | rt 233.0]
  FRAME ui=341 total=576 ms at +33 ms flags=0 [delay 94.4 input 0.0 anim 1.9 layout 0.0 draw 1.6 | rt 235.2]
  FRAME ui=336 total=637 ms at +717 ms flags=0 [delay 147.6 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 300.6]
  FRAME ui=335 total=683 ms at +1383 ms flags=0 [delay 228.7 input 0.0 anim 0.3 layout 0.0 draw 0.4 | rt 347.7]
   (trace 7.0 s, pid 7427, 708 main-thread slices / 90 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-new (perfetto): doFrame n=26; main-thread CPU per frame: >16ms 1, >32ms 1, >80ms 0, max 57.8 (wall max 247, mostly waiting for the RenderThread: DrawFrame max 270); outside frames: max 1.1 ms CPU
  FRAME cpu 57.8 ms (wall 106.9) at +3466 ms | Choreographer#doFrame 58940
      main thread states (ms): Running 57.8 S 47.6 R+ 0.8 R 0.8
      cpu   56.3 / wall  105.5 ms  d1  traversal
        cpu   56.2 / wall  105.4 ms  d2  draw-VRI[MainActivity]
          cpu   56.2 / wall   57.7 ms  d3  Record View#draw()
            cpu   47.9 / wall   49.3 ms  d4  AndroidOwner:measureAndLayout
              cpu    4.3 / wall    4.4 ms  d5  Compose:applyChanges
              cpu    8.2 / wall    8.3 ms  d5  Compose:recompose
              cpu    6.2 / wall    6.4 ms  d5  TextStringSimpleNode::measure
              cpu    4.8 / wall    5.1 ms  d5  Compose:recompose
              cpu    8.3 / wall    8.4 ms  d5  TextStringSimpleNode::measure
            cpu    5.1 / wall    5.1 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): TextStringSimpleNode::measure 15.4, Compose:recompose 15.3, AndroidOwner:measureAndLayout 9.5, Compose:applyChanges 6.1, AndroidOwner:draw 5.1, Record View#draw() 3.2, Constructing StaticLayout 0.9, TextLayout:initLayout 0.8
      other app threads meanwhile: Jit thread pool: JIT compiling java.lang.Object ag4.invoke(java.lang.Object,  43.0; Jit thread pool: Compiling baseline 42.9; Profile Saver: void art::ProfileSaver::FetchAndCacheResolvedClassesAndMetho 6.8; Profile Saver: void art::ProfileSaver::GetClassesAndMethodsHelper::CollectC 6.4; RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 72
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 110/cpu 58, ui 341/cpu 49, ui 329/cpu 5, ui 335/cpu 4, ui 387/cpu 3, ui 4/cpu 3, ui 326/cpu 2, ui 359/cpu 2
SP my-open-new: CPU samples by thread — main 3%, RenderThread 96%, other threads 1%
  main: exit_to_user_mode_loop 0.6%; ExecuteNterpImpl 0.1%; [DEDUPED] 0.1%; ___rmqueue_pcplist 0.1%; android.os.MessageQueue.postSyncBarrier 0.1%; android::android_view_RenderNode_isValid(long) (.__uniq.317308322416686821681536579661143593440) 0.1%; art::JNI<false>::GetFloatField(_JNIEnv*, _jobject*, _jfieldID*) 0.1%; art::JValue art::InvokeWithVarArgs<_jmethodID*>(art::ScopedObjectAccessAlreadyRunnable const&, _jobject*, _jme 0.1%; atrace_int_body 0.1%; finish_task_switch 0.1%
  RenderThread: goldfish_pipe_read_write 74.7%; internal_get_user_pages_fast 8.5%; preempt_schedule_irq 3.7%; unpin_user_pages 3.0%; mod_node_page_state 0.9%; finish_task_switch 0.4%; handle_softirqs 0.4%; selinux_file_permission 0.4%; do_syscall_64 0.2%; mutex_lock_interruptible 0.2%
G42 my-scroll-1screen [new rp] valid: frames 47, janky 100.0% | total P50/P90/P95/P99 250/400/400/450 ms | GPU P50/P90 4950/4950 | UI thread (last 47) P50/P90/P99 120.4/309.3/429.3 ms, >16.7 66%, >32 60% | main-thread work P50/P90 1.2/2.8 (layout P90 0.0) | RenderThread P50/P90 186.9/291.8 ms | slow UI 12, slow draw 47
FS my-scroll-1screen-new: frames=47 | UI thread as JankStats (vsync→sync done): >32ms 28, >80ms 26, max 429 | total: >32ms 47, >80ms 41, max 666
  FRAME ui=429 total=666 ms at +3867 ms flags=0 [delay 250.0 input 5.3 anim 0.8 layout 0.0 draw 1.0 | rt 237.2]
  FRAME ui=346 total=511 ms at +4133 ms flags=0 [delay 221.8 input 0.0 anim 0.2 layout 0.0 draw 0.0 | rt 164.4]
  FRAME ui=344 total=514 ms at +367 ms flags=0 [delay 200.9 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 170.2]
  FRAME ui=316 total=623 ms at +3800 ms flags=0 [delay 57.7 input 1.1 anim 0.3 layout 0.0 draw 0.3 | rt 306.4]
  FRAME ui=310 total=602 ms at +167 ms flags=0 [delay 195.1 input 2.0 anim 1.4 layout 0.0 draw 2.9 | rt 291.6]
  FRAME ui=309 total=601 ms at +50 ms flags=0 [delay 111.9 input 1.4 anim 0.6 layout 0.0 draw 0.2 | rt 292.3]
  FRAME ui=304 total=462 ms at +5217 ms flags=0 [delay 130.7 input 0.4 anim 0.3 layout 0.0 draw 0.3 | rt 158.0]
  FRAME ui=298 total=470 ms at +5050 ms flags=0 [delay 155.5 input 0.5 anim 0.9 layout 0.1 draw 0.3 | rt 173.4]
   (trace 13.5 s, pid 7427, 1577 main-thread slices / 534 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-1screen-new (perfetto): doFrame n=88; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 3.8 (wall max 259, mostly waiting for the RenderThread: DrawFrame max 261); outside frames: max 4.3 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 244/cpu 5, ui 310/cpu 4, ui 429/cpu 3, ui 344/cpu 2, ui 229/cpu 2, ui 250/cpu 2, ui 184/cpu 2, ui 264/cpu 2
SP my-scroll-1screen-new: CPU samples by thread — main 2%, RenderThread 98%, other threads 0%
  main: finish_task_switch 0.2%; exit_to_user_mode_loop 0.1%; nterp_helper 0.1%; NterpGetShorty 0.1%; QuickImtConflictTrampoline 0.1%; [DEDUPED] 0.1%; android.os.MessageQueue.nextLegacy 0.1%; android.view.ViewGroup.getClipChildren 0.1%; android::BpBinder::transact(unsigned int, android::Parcel const&, android::Parcel*, unsigned int) 0.1%; android::IPCThreadState::transact(int, unsigned int, android::Parcel const&, android::Parcel*, unsigned int) 0.1%
  RenderThread: goldfish_pipe_read_write 75.7%; internal_get_user_pages_fast 8.5%; preempt_schedule_irq 4.9%; unpin_user_pages 3.2%; mod_node_page_state 1.1%; syscall_enter_from_user_mode 0.4%; __fget_files 0.3%; _raw_spin_unlock_irqrestore 0.2%; finish_task_switch 0.2%; mutex_lock_interruptible 0.2%
G42 search-open-close [new rp] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 550/900/1100/1100 ms | GPU P50/P90 4950/4950 | UI thread (last 8) P50/P90/P99 608.5/773.7/844.8 ms, >16.7 75%, >32 75% | main-thread work P50/P90 8.1/245.8 (layout P90 192.2) | RenderThread P50/P90 309.5/496.0 ms | slow UI 12, slow draw 15
FS search-open-close-new: frames=8 | UI thread as JankStats (vsync→sync done): >32ms 6, >80ms 6, max 845 | total: >32ms 8, >80ms 8, max 1154
  FRAME ui=845 total=1154 ms at +1917 ms flags=0 [delay 360.2 input 0.0 anim 3.2 layout 241.9 draw 0.7 | rt 309.5]
  FRAME ui=774 total=1113 ms at +2283 ms flags=0 [delay 515.2 input 0.0 anim 254.9 layout 0.0 draw 1.2 | rt 339.1]
  FRAME ui=740 total=897 ms at +3067 ms flags=0 [delay 203.8 input 0.0 anim 0.2 layout 0.0 draw 0.1 | rt 157.9]
  FRAME ui=608 total=691 ms at +33 ms flags=0 [delay 515.1 input 0.0 anim 1.2 layout 0.0 draw 0.3 | rt 82.8]
  FRAME ui=541 total=1036 ms at +550 ms flags=0 [delay 180.7 input 0.0 anim 0.5 layout 192.2 draw 0.3 | rt 496.0]
  FRAME ui=466 total=1010 ms at +2800 ms flags=0 [delay 262.1 input 0.0 anim 0.3 layout 0.0 draw 0.1 | rt 543.9]
  FRAME ui=9 total=275 ms at +17 ms flags=0 [delay 0.6 input 0.0 anim 7.2 layout 0.0 draw 0.9 | rt 266.5]
  FRAME ui=2 total=97 ms at +0 ms flags=0 [delay 0.2 input 0.0 anim 0.6 layout 0.0 draw 0.5 | rt 95.6]
   (trace 9.9 s, pid 7427, 640 main-thread slices / 179 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR search-open-close-new (perfetto): doFrame n=24; main-thread CPU per frame: >16ms 1, >32ms 0, >80ms 0, max 16.0 (wall max 551, mostly waiting for the RenderThread: DrawFrame max 540); outside frames: max 1.4 ms CPU
  FRAME cpu 16.0 ms (wall 475.3) at +3461 ms | Choreographer#doFrame 61903
      main thread states (ms): S 409.8 R 45.6 Running 16.0 R+ 3.8
      cpu    4.7 / wall    7.2 ms  d1  animation
        cpu    4.4 / wall    6.7 ms  d2  Recomposer:recompose
          cpu    1.6 / wall    1.6 ms  d3  Compose:recompose
          cpu    2.3 / wall    4.6 ms  d3  Compose:onRemembered
      cpu   11.3 / wall  468.1 ms  d1  traversal
        cpu    1.1 / wall    1.1 ms  d2  Compose:recompose
        cpu    3.5 / wall    7.9 ms  d2  measure
          cpu    3.5 / wall    7.9 ms  d3  AndroidOwner:onMeasure
        cpu    2.7 / wall  164.4 ms  d2  draw-VRI[MainActivity]
          cpu    2.6 / wall    9.7 ms  d3  Record View#draw()
            cpu    2.4 / wall    9.5 ms  d4  AndroidOwner:draw
      self CPU by slice (ms): Compose:recompose 3.7, AndroidOwner:draw 2.5, Compose:onRemembered 2.5, Compose:applyChanges 1.0, AndroidOwner:onMeasure 1.0, traversal 0.8, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis= 0.7, AndroidOwner:onLayout 0.5
      other app threads meanwhile: RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 71.4; RenderThread: auto skgpu::ganesh::OpsTask::onExecute(GrOpFlushState *)::(a 13.6; RenderThread: binder transaction 56.6; allocateBuffers: binder transaction 43.2; allocateBuffers: binder transaction 91.7
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 774/cpu 13, ui 466/cpu 11, ui 608/cpu 10, ui 9/cpu 6, ui 541/cpu 5, ui 845/cpu 5, ui 2/cpu 1, ui 740/cpu 1
SP search-open-close-new: CPU samples by thread — main 3%, RenderThread 93%, other threads 3%
  main: exit_to_user_mode_loop 0.3%; [DEDUPED] 0.1%; _raw_spin_unlock_irqrestore 0.1%; android.util.ArrayMap.indexOf 0.1%; android.view.DisplayInfo.<init> 0.1%; android::SkiaCanvas::drawLine(float, float, float, float, android::Paint const&) 0.1%; clear_page_orig 0.1%; e2.size 0.1%; ea4.k1 0.1%; finish_task_switch 0.1%
  RenderThread: goldfish_pipe_read_write 71.4%; internal_get_user_pages_fast 6.3%; preempt_schedule_irq 5.9%; unpin_user_pages 3.1%; mod_node_page_state 1.4%; finish_task_switch 0.4%; syscall_enter_from_user_mode 0.4%; android::uirenderer::RenderNode::prepareTreeImpl(android::uirenderer::TreeObserver&, android::uirenderer::Tree 0.3%; vfs_read 0.3%; (anonymous namespace)::CircularRRectEffect::Impl::onSetData(GrGLSLProgramDataManager const&, GrFragmentProcess 0.1%
## p4m_36x — base (1.2.63) alone
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3189 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-p4m_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4m_36x-base: no hint for the other card at the end of the hub
MEMBER-IN p4m_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## M-p4m_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4m_36x-base: no hint for the other card at the end of the hub
MEMBER-IN p4m_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
SIGNED-IN base: demo reader yes, demo member NO — HARNESS: not both; rows of this build are marked
G42 my-open [base r1] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 350/400/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 284.4/355.3/397.9 ms, >16.7 93%, >32 93% | main-thread work P50/P90 0.9/6.6 (layout P90 0.0) | RenderThread P50/P90 227.5/274.9 ms | slow UI 10, slow draw 16
G42 my-scroll-1screen [base r1] valid: frames 60, janky 98.3% | total P50/P90/P95/P99 250/350/350/400 ms | GPU P50/P90 4950/4950 | UI thread (last 60) P50/P90/P99 178.3/266.2/362.8 ms, >16.7 75%, >32 75% | main-thread work P50/P90 0.9/4.7 (layout P90 0.0) | RenderThread P50/P90 192.4/235.1 ms | slow UI 19, slow draw 59
G42 search-open-close [base r1] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 850/1200/1300/1300 ms | GPU P50/P90 4950/4950 | UI thread (last 9) P50/P90/P99 697.7/862.7/928.2 ms, >16.7 89%, >32 78% | main-thread work P50/P90 2.1/176.5 (layout P90 0.1) | RenderThread P50/P90 326.2/517.1 ms | slow UI 12, slow draw 14
G42 my-open [base r2] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 300/450/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 252.8/355.0/448.6 ms, >16.7 93%, >32 93% | main-thread work P50/P90 1.1/33.2 (layout P90 0.0) | RenderThread P50/P90 208.6/308.2 ms | slow UI 9, slow draw 16
G42 my-scroll-1screen [base r2] valid: frames 47, janky 100.0% | total P50/P90/P95/P99 250/450/600/650 ms | GPU P50/P90 4950/4950 | UI thread (last 47) P50/P90/P99 177.6/377.0/465.9 ms, >16.7 72%, >32 70% | main-thread work P50/P90 1.0/2.7 (layout P90 0.0) | RenderThread P50/P90 205.2/348.5 ms | slow UI 17, slow draw 47
G42 search-open-close [base r2] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 600/1050/1250/1250 ms | GPU P50/P90 4950/4950 | UI thread (last 7) P50/P90/P99 433.5/730.0/998.1 ms, >16.7 71%, >32 71% | main-thread work P50/P90 5.6/88.6 (layout P90 0.0) | RenderThread P50/P90 345.3/442.1 ms | slow UI 9, slow draw 13
G42 my-open [base r3] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 300/450/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 253.5/365.1/415.2 ms, >16.7 93%, >32 93% | main-thread work P50/P90 1.3/6.5 (layout P90 0.0) | RenderThread P50/P90 200.7/313.3 ms | slow UI 9, slow draw 16
G42 my-scroll-1screen [base r3] valid: frames 49, janky 100.0% | total P50/P90/P95/P99 200/350/350/350 ms | GPU P50/P90 4950/4950 | UI thread (last 49) P50/P90/P99 166.8/241.6/325.2 ms, >16.7 67%, >32 63% | main-thread work P50/P90 0.9/4.1 (layout P90 0.0) | RenderThread P50/P90 183.0/230.8 ms | slow UI 16, slow draw 49
G42 search-open-close [base r3] valid: frames 14, janky 100.0% | total P50/P90/P95/P99 600/950/1150/1150 ms | GPU P50/P90 4950/4950 | UI thread (last 7) P50/P90/P99 631.0/914.1/1001.2 ms, >16.7 86%, >32 86% | main-thread work P50/P90 10.2/236.4 (layout P90 163.3) | RenderThread P50/P90 187.4/352.0 ms | slow UI 11, slow draw 14
G42 my-open [base rp] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 350/400/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 15) P50/P90/P99 277.7/357.7/423.3 ms, >16.7 93%, >32 93% | main-thread work P50/P90 1.1/16.3 (layout P90 0.0) | RenderThread P50/P90 217.9/307.0 ms | slow UI 13, slow draw 15
FS my-open-base: frames=15 | UI thread as JankStats (vsync→sync done): >32ms 14, >80ms 14, max 423 | total: >32ms 15, >80ms 14, max 659
  FRAME ui=423 total=659 ms at +133 ms flags=0 [delay 213.1 input 0.0 anim 0.7 layout 0.0 draw 0.9 | rt 235.8]
  FRAME ui=358 total=521 ms at +350 ms flags=0 [delay 208.8 input 0.0 anim 0.3 layout 0.0 draw 2.9 | rt 163.7]
  FRAME ui=305 total=487 ms at +567 ms flags=0 [delay 159.0 input 0.0 anim 15.4 layout 0.0 draw 0.8 | rt 182.2]
  FRAME ui=303 total=609 ms at +33 ms flags=0 [delay 92.6 input 0.0 anim 5.0 layout 0.0 draw 9.2 | rt 307.0]
  FRAME ui=296 total=486 ms at +1400 ms flags=0 [delay 147.8 input 0.0 anim 0.2 layout 0.0 draw 0.5 | rt 191.6]
  FRAME ui=282 total=494 ms at +1817 ms flags=0 [delay 148.3 input 0.0 anim 0.4 layout 0.0 draw 1.6 | rt 212.2]
  FRAME ui=278 total=487 ms at +1267 ms flags=0 [delay 126.7 input 0.0 anim 0.3 layout 0.0 draw 0.5 | rt 209.0]
  FRAME ui=278 total=495 ms at +983 ms flags=0 [delay 141.9 input 0.0 anim 0.3 layout 0.0 draw 0.6 | rt 217.9]
   (trace 7.0 s, pid 13965, 703 main-thread slices / 98 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-open-base (perfetto): doFrame n=30; main-thread CPU per frame: >16ms 1, >32ms 1, >80ms 0, max 54.7 (wall max 216, mostly waiting for the RenderThread: DrawFrame max 221); outside frames: max 3.1 ms CPU
  FRAME cpu 54.7 ms (wall 105.2) at +3473 ms | Choreographer#doFrame 138798
      main thread states (ms): Running 54.7 S 49.2 R 0.8 R+ 0.5
      cpu   53.2 / wall  103.8 ms  d1  traversal
        cpu   53.2 / wall  103.7 ms  d2  draw-VRI[MainActivity]
          cpu   53.1 / wall   54.0 ms  d3  Record View#draw()
            cpu   45.3 / wall   45.9 ms  d4  AndroidOwner:measureAndLayout
              cpu    8.8 / wall    8.9 ms  d5  Compose:recompose
              cpu    6.9 / wall    6.9 ms  d5  Compose:applyChanges
              cpu    3.5 / wall    3.5 ms  d5  Compose:recompose
              cpu    3.2 / wall    3.4 ms  d5  TextStringSimpleNode::measure
                cpu    3.1 / wall    3.4 ms  d6  TextLayout:initLayout
                  cpu    3.1 / wall    3.4 ms  d7  Constructing StaticLayout
              cpu    6.2 / wall    6.3 ms  d5  Compose:applyChanges
            cpu    7.6 / wall    7.9 ms  d4  AndroidOwner:draw
              cpu    3.0 / wall    3.0 ms  d5  computePalette
      self CPU by slice (ms): Compose:recompose 15.0, Compose:applyChanges 14.0, AndroidOwner:measureAndLayout 10.4, AndroidOwner:draw 4.6, Constructing StaticLayout 4.1, computePalette 3.1, TextStringSimpleNode::measure 1.1, TextAnnotatedStringNode:measure 0.7
      other app threads meanwhile: RenderThread: auto skgpu::ganesh::OpsTask::onPrepare(GrOpFlushState *)::(a 57.6
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 108/cpu 55, ui 303/cpu 46, ui 305/cpu 7, ui 242/cpu 6, ui 358/cpu 4, ui 423/cpu 3, ui 4/cpu 3, ui 282/cpu 1
SP my-open-base: CPU samples by thread — main 4%, RenderThread 96%, other threads 0%
  main: exit_to_user_mode_loop 0.5%; finish_task_switch 0.2%; preempt_schedule_irq 0.2%; ExecuteNterpImpl 0.1%; NterpGetStaticField 0.1%; SkPixmap::getColor(int, int) const 0.1%; SkRasterPipeline::appendStore(SkColorType, SkRasterPipeline_MemoryCtx const*) 0.1%; [DEDUPED] 0.1%; aaa_fill_path(SkPath const&, SkIRect const&, AdditiveBlitter*, int, int, bool, bool, bool) (.__uniq.2642071116 0.1%; android.view.Choreographer.doCallbacks 0.1%
  RenderThread: goldfish_pipe_read_write 72.7%; preempt_schedule_irq 9.1%; internal_get_user_pages_fast 7.1%; unpin_user_pages 2.0%; mod_node_page_state 1.4%; QemuPipeStream::commitBufferAndReadFully(unsigned long, void*, unsigned long) 0.4%; syscall_enter_from_user_mode 0.2%; GrOp::cutChain() 0.1%; SkContourMeasureIter::Impl::compute_cubic_segs(SkPoint const*, float, int, int, unsigned int, int) 0.1%; SkIDChangeListener::List::~List() 0.1%
G42 my-scroll-1screen [base rp] valid: frames 47, janky 100.0% | total P50/P90/P95/P99 250/500/600/700 ms | GPU P50/P90 4950/4950 | UI thread (last 47) P50/P90/P99 185.6/378.2/551.7 ms, >16.7 74%, >32 74% | main-thread work P50/P90 1.1/3.4 (layout P90 0.0) | RenderThread P50/P90 210.7/368.4 ms | slow UI 16, slow draw 47
FS my-scroll-1screen-base: frames=47 | UI thread as JankStats (vsync→sync done): >32ms 35, >80ms 32, max 552 | total: >32ms 47, >80ms 42, max 878
  FRAME ui=552 total=798 ms at +6100 ms flags=0 [delay 377.4 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 247.5]
  FRAME ui=504 total=878 ms at +1783 ms flags=0 [delay 257.9 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 374.4]
  FRAME ui=496 total=818 ms at +5917 ms flags=0 [delay 180.8 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 322.1]
  FRAME ui=460 total=688 ms at +2300 ms flags=0 [delay 184.3 input 0.5 anim 0.3 layout 0.0 draw 0.2 | rt 227.8]
  FRAME ui=423 total=808 ms at +1617 ms flags=0 [delay 158.6 input 0.0 anim 0.0 layout 0.0 draw 0.2 | rt 385.2]
  FRAME ui=378 total=843 ms at +2050 ms flags=0 [delay 239.0 input 0.0 anim 0.0 layout 0.0 draw 0.7 | rt 464.8]
  FRAME ui=355 total=591 ms at +6483 ms flags=0 [delay 168.0 input 0.0 anim 0.0 layout 0.0 draw 0.3 | rt 237.7]
  FRAME ui=344 total=555 ms at +3517 ms flags=0 [delay 215.3 input 1.1 anim 0.3 layout 3.6 draw 0.3 | rt 210.7]
   (trace 14.2 s, pid 13965, 1454 main-thread slices / 490 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR my-scroll-1screen-base (perfetto): doFrame n=95; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 3.0 (wall max 380, mostly waiting for the RenderThread: DrawFrame max 332); outside frames: max 1.4 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 6/cpu 3, ui 186/cpu 3, ui 282/cpu 3, ui 259/cpu 2, ui 177/cpu 2, ui 304/cpu 2, ui 5/cpu 2, ui 344/cpu 2
SP my-scroll-1screen-base: CPU samples by thread — main 1%, RenderThread 98%, other threads 0%
  main: ExecuteNterpImpl 0.0%; _raw_spin_unlock_irq 0.0%; android.os.ThreadLocalWorkSource.restore 0.0%; android.view.Choreographer.doCallbacks 0.0%; android.view.ViewRootImpl$ConsumeBatchedInputRunnable.run 0.0%; android::IPCThreadState::executeCommand(int) 0.0%; art::CodeInfo::GetStackMapForNativePcOffset(unsigned long, art::InstructionSet) const 0.0%; art_quick_alloc_object_initialized_tlab 0.0%; binder_do_deferred_txn_copies 0.0%; cd4.b 0.0%
  RenderThread: goldfish_pipe_read_write 77.5%; internal_get_user_pages_fast 8.5%; preempt_schedule_irq 5.3%; unpin_user_pages 2.6%; mod_node_page_state 1.1%; read 0.4%; finish_task_switch 0.3%; syscall_enter_from_user_mode 0.2%; __fget_files 0.1%; __seccomp_filter 0.1%
G42 search-open-close [base rp] valid: frames 15, janky 100.0% | total P50/P90/P95/P99 500/850/1550/1550 ms | GPU P50/P90 4950/4950 | UI thread (last 7) P50/P90/P99 521.7/801.9/1147.1 ms, >16.7 71%, >32 71% | main-thread work P50/P90 7.8/126.2 (layout P90 0.1) | RenderThread P50/P90 236.4/434.2 ms | slow UI 11, slow draw 15
FS search-open-close-base: frames=7 | UI thread as JankStats (vsync→sync done): >32ms 5, >80ms 5, max 1147 | total: >32ms 7, >80ms 7, max 1665
  FRAME ui=1147 total=1665 ms at +2200 ms flags=0 [delay 662.1 input 0.0 anim 381.6 layout 0.0 draw 1.0 | rt 525.5]
  FRAME ui=802 total=1236 ms at +2917 ms flags=0 [delay 430.1 input 0.0 anim 0.2 layout 0.1 draw 0.0 | rt 434.2]
  FRAME ui=740 total=976 ms at +1833 ms flags=0 [delay 358.8 input 0.0 anim 14.8 layout 0.0 draw 0.7 | rt 236.4]
  FRAME ui=522 total=689 ms at +483 ms flags=0 [delay 40.8 input 0.0 anim 0.5 layout 125.3 draw 0.4 | rt 171.4]
  FRAME ui=442 total=617 ms at +33 ms flags=0 [delay 434.9 input 0.0 anim 1.3 layout 0.0 draw 0.2 | rt 176.0]
  FRAME ui=8 total=274 ms at +17 ms flags=0 [delay 0.2 input 0.0 anim 6.1 layout 0.0 draw 1.8 | rt 265.9]
  FRAME ui=3 total=93 ms at +0 ms flags=0 [delay 0.9 input 0.0 anim 1.4 layout 0.0 draw 0.7 | rt 89.6]
   (trace 10.0 s, pid 13965, 638 main-thread slices / 179 names, thread states yes, MONOTONIC→trace offset -0 ms)
TR search-open-close-base (perfetto): doFrame n=27; main-thread CPU per frame: >16ms 0, >32ms 0, >80ms 0, max 15.3 (wall max 582, mostly waiting for the RenderThread: DrawFrame max 474); outside frames: max 3.2 ms CPU
  FS frames over 40 ms (ui) → main-thread CPU in [vsync, sync]: ui 442/cpu 10, ui 1147/cpu 10, ui 802/cpu 6, ui 740/cpu 5, ui 8/cpu 4, ui 522/cpu 3, ui 3/cpu 2
SP search-open-close-base: CPU samples by thread — main 3%, RenderThread 96%, other threads 0%
  main: nterp_helper 0.3%; ExecuteNterpImpl 0.1%; android.os.PerfettoTrackEventExtra$Builder.endNested 0.1%; android.view.ViewRootImpl.performDraw 0.1%; art::ClassTable::Lookup(std::__1::basic_string_view<char, std::__1::char_traits<char>>, unsigned long) 0.1%; art::CodeInfo::GetStackMapForNativePcOffset(unsigned long, art::InstructionSet) const 0.1%; art::Monitor::GetHashCode() 0.1%; art::mirror::Class::FindClassMethod(art::ObjPtr<art::mirror::DexCache>, unsigned int, art::PointerSize) 0.1%; art_quick_lock_object 0.1%; bn6.d 0.1%
  RenderThread: goldfish_pipe_read_write 74.3%; preempt_schedule_irq 7.6%; internal_get_user_pages_fast 6.9%; unpin_user_pages 2.0%; mod_node_page_state 0.7%; finish_task_switch 0.4%; handle_softirqs 0.4%; memmove 0.3%; read 0.3%; syscall_enter_from_user_mode 0.3%
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
my-open | new | 3/3 | 15 (13–18) | 100 (100–100) | 400 (300–450) | 550 (350–600) | 650 (450–650) | 420 (272–508) | 93 (92–94) | 0.8 (0.8–2.3) | 7.6 (6.3–7.8) | 0.0 (0.0–0.0) | 366 (226–372)
my-scroll-1screen | new | 3/3 | 48 (47–53) | 100 (100–100) | 250 (250–250) | 450 (450–450) | 550 (500–600) | 341 (320–361) | 70 (68–75) | 1.0 (0.9–1.0) | 2.5 (2.3–2.5) | 0.0 (0.0–0.0) | 309 (308–311)
search-open-close | new | 3/3 | 16 (15–17) | 100 (100–100) | 550 (550–600) | 950 (950–950) | 1250 (1050–1350) | 743 (628–888) | 71 (71–91) | 6.1 (3.2–8.8) | 39 (30–159) | 0.0 (0.0–0.5) | 399 (293–447)
my-open | base | 3/3 | 16 (16–16) | 100 (100–100) | 300 (300–350) | 450 (400–450) | 450 (450–550) | 355 (355–365) | 93 (93–93) | 1.1 (0.9–1.3) | 6.6 (6.5–33) | 0.0 (0.0–0.0) | 308 (275–313)
my-scroll-1screen | base | 3/3 | 49 (47–60) | 100 (98–100) | 250 (200–250) | 350 (350–450) | 400 (350–650) | 266 (242–377) | 72 (67–75) | 0.9 (0.9–1.0) | 4.1 (2.7–4.7) | 0.0 (0.0–0.0) | 235 (231–348)
search-open-close | base | 3/3 | 14 (13–14) | 100 (100–100) | 600 (600–850) | 1050 (950–1200) | 1250 (1150–1300) | 863 (730–914) | 86 (71–89) | 5.6 (2.1–10) | 176 (89–236) | 0.1 (0.0–163) | 442 (352–517)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4m_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4m_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: компилиран | Студен старт · 10 | Първи кадър: медиана 2552 мс, последен 2176 мс | Пълно показване: медиана 3029 мс, последно 2288 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: компилиран" text="Студен старт · 10" text="Първи кадър: медиана 2552 мс, последен 2176 мс" text="Пълно показване: медиана 3029 мс, последно 2288 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['4535', '6257', '6443', '6842', '7051', '7276', '7427', '9757', '10573', '10761', '11661', '12070', '12292', '12451', '12677', '13565', '13965']): 1653 in 193 groups
     364  W/Codec2Client: query -- param skipped: index = #.
     255  W/ColorUtils: expected specified color aspects (#:#:#:#)
     110  W/HWUI: Image decoding logging dropped!
      91  E/MediaCodec: Media Quality Service not found.
      91  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      91  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      19  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      19  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      17  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      17  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      17  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      17  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      17  W/HWUI: Unknown dataspace #
      17  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      17  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      17  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at jo#.d(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       8  W/BasicSecureTextField: 	at s#.h(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#b#c#
       7  E/ImeBackDispatcher: Ime callback not found. Ignoring unregisterReceivedCallback. callbackId: #
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@#bc#
       5  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       5  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       5  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       5  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4535', '6257', '6443', '6842', '7051', '7276', '7427', '9757', '10573', '10761', '11661', '12070', '12292', '12451', '12677', '13565', '13965']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 41
   skipped-frames events=41 max=146 total=1917
== Davey: 178
   davey events=178 max=1570ms median=794ms
== NativeLink: 17
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## p4s_28

```
part p4s_28; APK: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
APK SIZE: 1.2.64 6252838 bytes, 1.2.63 6250944 bytes (devRelease x86_64 + arm; the release AAB differs)
## S — new alone: cold start ×5; five minutes of use; 3 memory readings after a forced GC (same route, same screen); before/after the living book (year story)
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2352 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
SAFETY: no „ТЕСТОВО ДЕМО“ on the member sign-in screen — nothing typed: 
  (member42: second attempt)
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
COLD new: TotalTime ms [ 935 882 1092 1132 941 ]; median 941
PROCESS new: pid 9171 → 9171 (the same process)
MEMGC new-gc1 [new pid 9171]: Java heap 12384 KB, native 43160 KB, total PSS 108321 KB (after GC + trim)
MEMGC new-gc2 [new pid 9171]: Java heap 13688 KB, native 39300 KB, total PSS 106084 KB (after GC + trim)
MEMGC new-gc3 [new pid 9171]: Java heap 13496 KB, native 38216 KB, total PSS 104886 KB (after GC + trim)
MEMGC new-before-book [new pid 9171]: Java heap 13492 KB, native 37444 KB, total PSS 104130 KB (after GC + trim)
MEMGC new-after-book [new pid 9171]: Java heap 13588 KB, native 38024 KB, total PSS 104960 KB (after GC + trim)
MEM 5min-new         PSS=105152KB  Java=13764KB  Native=38024KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=?KB  Views=14 Activities=1
## S — base alone: cold start ×5; five minutes of use; 3 memory readings after a forced GC (same route, same screen); before/after the living book (year story)
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1734 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-p4s_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4s_28-base: no hint for the other card at the end of the hub
MEMBER-IN p4s_28-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
(hub38: not on the tab root — back: )
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
COLD base: TotalTime ms [ 1022 1221 1090 1068 961 ]; median 1068
PROCESS base: pid 17335 → 17335 (the same process)
MEMGC base-gc1 [base pid 17335]: Java heap 13696 KB, native 42336 KB, total PSS 105503 KB (after GC + trim)
MEMGC base-gc2 [base pid 17335]: Java heap 13504 KB, native 39792 KB, total PSS 103186 KB (after GC + trim)
MEMGC base-gc3 [base pid 17335]: Java heap 11948 KB, native 39428 KB, total PSS 101267 KB (after GC + trim)
MEMGC base-before-book [base pid 17335]: Java heap 11940 KB, native 37760 KB, total PSS 99590 KB (after GC + trim)
MEMGC base-after-book [base pid 17335]: Java heap 13456 KB, native 39468 KB, total PSS 103333 KB (after GC + trim)
MEM 5min-base        PSS=103523KB  Java=13640KB  Native=39468KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=16)  RSS=?KB  Views=14 Activities=1
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4s_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4s_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: компилиран | Студен старт · 15 | Първи кадър: медиана 1051 мс, последен 884 мс | Пълно показване: медиана 1246 мс, последно 1179 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: компилиран" text="Студен старт · 15" text="Първи кадър: медиана 1051 мс, последен 884 мс" text="Пълно показване: медиана 1246 мс, последно 1179 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['6001', '7427', '7599', '7855', '8200', '8371', '8558', '8679', '8871', '8942', '9026', '9095', '9171', '13419', '14318', '14489', '15446', '15843', '16034', '16161', '16332', '16726', '16896', '17064', '17126', '17198', '17264', '17335']): 814 in 127 groups
      36  E/eglCodecCommon: glUtilsParamSize: unknow param #
      28  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      28  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      28  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
      19  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      12  W/BasicSecureTextField: 	at lo#.d(r#-map-id-f#d#bfb#e#f#eabd#f#f#ca#cf#e#b#:#)
      10  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
      10  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       9  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       9  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       9  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       9  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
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
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6001', '7427', '7599', '7855', '8200', '8371', '8558', '8679', '8871', '8942', '9026', '9095', '9171', '13419', '14318', '14489', '15446', '15843', '16034', '16161', '16332', '16726', '16896', '17064', '17126', '17198', '17264', '17335']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=42 total=271
== Davey: 7
   davey events=7 max=845ms median=705ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## p4s_36x

```
part p4s_36x; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
APK SIZE: 1.2.64 6252838 bytes, 1.2.63 6250944 bytes (devRelease x86_64 + arm; the release AAB differs)
## S — new alone: cold start ×5, memory after five minutes of use
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3193 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
COLD new: TotalTime ms [ 2094 2155 2074 1943 2268 ]; median 2094
PROCESS new: pid 8001 → 8001 (the same process)
MEM 5min-new         PSS=92073KB  Java=10772KB  Native=35312KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=69)  RSS=202020KB  Views=14 Activities=1
  MEM new:  Native Heap 35402 35312 80 29 36284 49944 38147 7222
  MEM new:  Java Heap: 10772 31404
  MEM new:  Native Heap: 35312 36284
  MEM new:  TOTAL PSS: 92073 TOTAL RSS: 202020 TOTAL SWAP PSS: 285
## S — base alone: cold start ×5, memory after five minutes of use
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3086 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-p4s_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4s_36x-base: no hint for the other card at the end of the hub
MEMBER-IN p4s_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## M-p4s_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT p4s_36x-base: no hint for the other card at the end of the hub
MEMBER-IN p4s_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
SIGNED-IN base: demo reader yes, demo member NO — HARNESS: not both; rows of this build are marked
COLD base: TotalTime ms [ 2089 1626 2094 1713 1814 ]; median 1814
PROCESS base: pid 14916 → 14916 (the same process)
MEM 5min-base        PSS=95473KB  Java=14164KB  Native=35200KB  Graphics=0KB (GL=? EGL=? GfxDev=? OtherDev=62)  RSS=204384KB  Views=14 Activities=1
  MEM base:  Native Heap 35294 35200 84 30 36164 48052 38587 6166
  MEM base:  Java Heap: 14164 34452
  MEM base:  Native Heap: 35200 36164
  MEM base:  TOTAL PSS: 95473 TOTAL RSS: 204384 TOTAL SWAP PSS: 299
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4s_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C p4s_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: компилиран | Студен старт · 15 | Първи кадър: медиана 1651 мс, последен 1501 мс | Пълно показване: медиана 1875 мс, последно 1619 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: компилиран" text="Студен старт · 15" text="Първи кадър: медиана 1651 мс, последен 1501 мс" text="Пълно показване: медиана 1875 мс, последно 1619 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['4587', '6189', '6425', '6792', '7053', '7284', '7433', '7660', '7739', '7819', '7903', '8001', '10183', '11034', '11221', '12112', '12531', '12768', '12906', '13109', '13990', '14406', '14592', '14680', '14759', '14836', '14916']): 2539 in 172 groups
     636  W/Codec2Client: query -- param skipped: index = #.
     448  W/ColorUtils: expected specified color aspects (#:#:#:#)
     188  W/HWUI: Image decoding logging dropped!
     159  E/MediaCodec: Media Quality Service not found.
     159  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     159  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      27  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      27  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      27  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      27  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      27  W/HWUI: Unknown dataspace #
      27  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      27  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      19  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      12  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      10  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@fca#d
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#aaa#f#
       8  W/AMessage: failed to deliver message as target handler # is gone.
       8  W/BasicSecureTextField: 	at jo#.d(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       8  W/BasicSecureTextField: 	at s#.h(r#-map-id-#cb#dd#dc#f#f#a#c#e#d#faf#aaa#d#a#eade#ed#e#d#d#a#f#:#)
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4587', '6189', '6425', '6792', '7053', '7284', '7433', '7660', '7739', '7819', '7903', '8001', '10183', '11034', '11221', '12112', '12531', '12768', '12906', '13109', '13990', '14406', '14592', '14680', '14759', '14836', '14916']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 23
   skipped-frames events=23 max=123 total=1078
== Davey: 59
   davey events=59 max=1298ms median=807ms
== NativeLink: 27
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## s45_36x

```
part s45_36x; APK: devDebug 1.2.64 a71e561 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2002400, w39-devstamp.py (real site news; yavora demo: /api/javora answered inside the app, the network guard; no FLAG_SECURE, demo reader Тихомир)) size 33594774 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devDebug 1.2.64 a71e561 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2002400, w39-devstamp.py (real site news; yavora demo: /api/javora answered inside the app, the network guard; no FLAG_SECURE, demo reader Тихомир)) size 33594774 bytes
installed: 
app locale: Unknown package org.chyavorec.app for userId 0
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
STATUS BAR demo mode: sysui_demo_allowed 1, demo on 0
## S0. Fresh install of the devDebug 1.2.64 (v1.2.64 + w39-devstamp), Bulgarian; first start, prompts dismissed
installed the ЯВОРА demo build:  versionCode=2002400 minSdk=26 targetSdk=37  versionName=1.2.64-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## S1. (extra) The catalogue at its first opening — the large open book
STORE extra/catalog-first-1: 1080x2400; demo banner none; [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 24.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." ]
STORE extra/catalog-first-2: 1080x2400; demo banner none; [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 24.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." ]
STORE extra/catalog-first-3: 1080x2400; demo banner none; [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 24.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." ]
STORE extra/catalog-first-4: 1080x2400; demo banner none; [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 24.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." ]
STORE extra/catalog-first-5: 1080x2400; demo banner none; [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 24.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." ]
STORE extra/catalog-first-6: 1080x2400; demo banner none; [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 24.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." ]
CATALOG first opening: 6 shots in 37 s
STORE extra/catalog-first-loaded: 1080x2400; demo banner none; [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екземпляра  ·  данни от InvLib към 24.12.2026" text="Джиан, Филип" text="налична  ·  2016 · книга · за възрастни" text="12 -те вятъра" text="Гарфилд, Джудит и др." ]
## S2. home — „Начало“ with the real news and photos
STORE home: 1080x2400; demo banner none; [text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина…" content-desc="Попитай ЯВОРА" content-desc="Сканирай баркод" text="28 декември 2026 г. · Св. 20 хиляди мъченици, изгорени в Никомидия" content-desc="Последни новини" text="ПРОЕКТИ" text=" · 25 декември 2026 г." ]
STORE home-alt: 1080x2400; demo banner none; [text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добро утро" content-desc="Лента за търсене" text="Търси книга, новина…" content-desc="Попитай ЯВОРА" content-desc="Сканирай баркод" text="28 декември 2026 г. · Св. 20 хиляди мъченици, изгорени в Никомидия" content-desc="Последни новини" text="СЪБИТИЕ" text=" · 25 декември 2026 г." ]
## S3. home-en — the same in English
STORE home-en: 1080x2400; demo banner none; [text="“Vasil Levski – 1922”" text="Yavorets village" content-desc="Messages" text="Good morning" content-desc="Search" text="Search books, news…" content-desc="Ask YAVORA" content-desc="Scan barcode" text="28 December 2026 · Св. 20 хиляди мъченици, изгорени в Никомидия" content-desc="Latest news" text="PROJECTS" text=" · 25 December 2026" ]
STORE home-en-alt: 1080x2400; demo banner none; [text="“Vasil Levski – 1922”" text="Yavorets village" content-desc="Messages" text="Good morning" content-desc="Search" text="Search books, news…" content-desc="Ask YAVORA" content-desc="Scan barcode" text="28 December 2026 · Св. 20 хиляди мъченици, изгорени в Никомидия" content-desc="Latest news" text="EVENT" text=" · 25 December 2026" ]
app locale now: Locales for org.chyavorec.app.dev for user 0 are [en-US]
## S4. yavora — „Кога е роден Васил Левски?“ answered from the site (locally, no consent, nothing to BgGPT)
YFLAGS []: 
OPENED via more: title yes; text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; какво
IME now: org.pc.helper/.Ime
ANSWER store [Кога е роден Васил Левски?]: Васил Левски – рождена дата | Васил Левски е роден в Карлово. Приетата дата е 18 юли 1837 г. (6 юли по стар стил). Според по-нови проучвания е възможно годината да е 1840. | Източник: История | Питахте за друго? | Попитай BgGPT
STORE yavora: 1080x2400; demo banner none; [text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — изкуствен интелект, който чете сайта, а при нужда и Уикипедия." text="Кога е роден Васил Левски?" content-desc="Вие: Кога ]
STORE yavora-alt: 1080x2400; demo banner none; [text="ЯВОРА" text="отговаря от данните на сайта, а при нужда — с BgGPT" text="Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная." text="Ако отговорът ми не стига, под него натиснете „Попитай BgGPT“ — изкуствен интелект, който чете сайта, а при нужда и Уикипедия." text="Кога е роден Васил Левски?" content-desc="Вие: Кога ]
## S5. article — „С хоро и песен във Водица“ opened from the news
STORE article: 1080x2400; demo banner none; [content-desc="С хоро и песен във Водица" text="СЪБИТИЕ · 26 септември 2026 г." text="С хоро и песен във Водица" text="През почивните дни фолклорна група „Явор“ към НЧ „Васил Левски – 1922“ – с. Яворец взе участие във фестивала „С хоро и песен във Водица всяка есен“, който се проведе в с. Водица, община Попово." text="С много настроение, обич към българския фолклор и усмивки нашите изпълнители представиха традиционнит]
## S6. stefan-en — English editor of 27.12.2026
CLOCK → 122710002026.00: device Sun Dec 27 10:00:03 UTC 2026
EDITOR 2026-12-27: opened NO; kinds []; preview []
STORE stefan-en: 1080x2400; demo banner none; [content-desc="Drag handle" text="A greeting from Yavorets" text="The card is made on your phone and leaves it only when you share it." content-desc="Card preview: Happy St Stephen’s Day!. The name Stefan comes from the Greek word for “wreath”. Wear it with health and joy!. The First Martyr and Archdeacon Stephen — the third day of Christmas. Celebrating: Stefan, Stefka, Stefania, Stoyan, Stoyanka, Stanislav and other]
## S7. xmas — the editor of 25.12.2026
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
EDITOR 2026-12-25: opened NO; kinds []; preview []
STORE xmas: 1080x2400; demo banner none; [content-desc="Манипулатор за преместване с плъзгане" text="Честитка от Яворец" text="Картичката се създава на телефона и излиза от него само когато я споделиш." text="Празник" text="Имен ден" content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песн]
## S8. ivan — 07.01.2027: Ваня (the letter), the personal line „За баба Мария“
CLOCK → 010710002027.00: device Thu Jan  7 10:00:03 UTC 2027
EDITOR 2027-01-07: opened yes; kinds []; preview [content-desc="Преглед на картичката: Честит Ивановден!. Името Иван означава „Бог е милостив“. Бъдете здрави и обградени с верни приятели!. Днес именниците се къпят или ги пръскат с вода за здраве. Св. Йоан Кръстител се почита като покровител на кумството и побратимството. Празнуват Иван, Иванка, Ивайло, Йоан, Ваня, Жана и други"]
LETTER Ваня: [Ваня | all: Иван, Иванка, Ивайло, Йоан, Ваня]
IME now: org.pc.helper/.Ime
LINE: field OK; preview [content-desc="Преглед на картичката: Честит Ивановден!. За баба Мария. Името Иван означава „Бог е милостив“. Бъдете здрави и обградени с верни приятели!. Днес именниците се къпят или ги пръскат с вода за здраве. Св. Йоан Кръстител се почита като покровител на ]
STORE ivan: 1080x2400; demo banner none; [content-desc="Манипулатор за преместване с плъзгане" text="Честитка от Яворец" text="Картичката се създава на телефона и излиза от него само когато я споделиш." content-desc="Преглед на картичката: Честит Ивановден!. За баба Мария. Името Иван означава „Бог е милостив“. Бъдете здрави и обградени с верни приятели!. Днес именниците се къпят или ги пръскат с вода за здраве. Св. Йоан Кръстител се почита като покровител на]
CLOCK back to network time: Mon Dec 28 09:26:50 UTC 2026
## S9. (extra) „Моята читателска година“ — first slide (the dev flavour's demo reader DEMO-0001)
MY before sign-in: [text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читателска карта" text="Член съм на читалището" text="Членската карта с QR код и членският внос" text="Искам да стана член" text="Танци, песни, клубове — заявление за членство" text="Моето" content-desc="Търсене" text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" ]
LOGIN v1: fields not found: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Т
READER-IN attempt 1: the hub does NOT show the demo reader: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Т
LOGIN v2: fields not found: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Т
READER-IN attempt 2: the hub does NOT show the demo reader: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Чета в библиотеката" text="Читателската карта, сроковете и удължаване" content-desc="Примерна читателска карта с име, номер и баркод" text="Т
STORE year: the demo reader did not sign in
YAVORA SAFETY store: requests answered inside the app: 1 (POST ask 0, reports 0); BLOCKED at the network guard: 0 (must be 0); YAVORA-LEAK lines in logcat: 0
out/s45_36x/store:
total 7208
drwxr-xr-x 3 runner runner    4096 Dec 28 09:26 .
drwxr-xr-x 4 runner runner    4096 Dec 28 09:30 ..
-rw-r--r-- 1 runner runner  692570 Dec 28 09:24 article.png
drwxr-xr-x 2 runner runner    4096 Dec 28 09:20 extra
-rw-r--r-- 1 runner runner 1002210 Dec 28 09:21 home-alt.png
-rw-r--r-- 1 runner runner 1000351 Dec 28 09:22 home-en-alt.png
-rw-r--r-- 1 runner runner  952539 Dec 28 09:22 home-en.png
-rw-r--r-- 1 runner runner  966532 Dec 28 09:21 home.png
-rw-r--r-- 1 runner runner  978852 Dec 28 09:26 ivan.png
-rw-r--r-- 1 runner runner  867430 Dec 28 09:25 stefan-en.png
-rw-r--r-- 1 runner runner  436033 Dec 28 09:25 xmas.png
-rw-r--r-- 1 runner runner  228585 Dec 28 09:23 yavora-alt.png
-rw-r--r-- 1 runner runner  228585 Dec 28 09:23 yavora.png

out/s45_36x/store/extra:
total 3060
drwxr-xr-x 2 runner runner   4096 Dec 28 09:20 .
drwxr-xr-x 3 runner runner   4096 Dec 28 09:26 ..
-rw-r--r-- 1 runner runner 443214 Dec 28 09:20 catalog-first-1.png
-rw-r--r-- 1 runner runner 443214 Dec 28 09:20 catalog-first-2.png
-rw-r--r-- 1 runner runner 443214 Dec 28 09:20 catalog-first-3.png
-rw-r--r-- 1 runner runner 443214 Dec 28 09:20 catalog-first-4.png
-rw-r--r-- 1 runner runner 443214 Dec 28 09:20 catalog-first-5.png
-rw-r--r-- 1 runner runner 443214 Dec 28 09:20 catalog-first-6.png
-rw-r--r-- 1 runner runner 443214 Dec 28 09:20 catalog-first-loaded.png
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C s45_36x (API 36, devDebug): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C s45_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: чака | Студен старт · 8 | Първи кадър: медиана 3745 мс, последен 2650 мс | Пълно показване: медиана 4340 мс, последно 3309 мс | Насечени кадри по екрани | catalog: 50,0 % от 34 кадъра · най-бавен 2192 мс | CPU време на кадър
DIAG SCREEN (scrolled): text="Версия 1.2.64-dev (2002400)" text="Профил: чака" text="Студен старт · 8" text="Първи кадър: медиана 3745 мс, последен 2650 мс" text="Пълно показване: медиана 4340 мс, последно 3309 мс" text="Насечени кадри по екрани" text="catalog: 50,0 % от 34 кадъра · най-бавен 2192 мс" text="CPU време на кадъра (без видеокартата): средно 517 мс, най-бавен 2545 мс" text="more: 40,0 % от 30 кадъра · най-бавен 1204 мс" text="CPU време на кадъра (без видеокартата): средно 342 мс, най-бавен 1490 мс" text="yavora: 5,0 % от 100 кадъра · най-бавен 370 мс" text="CPU време на кадъра (без видеокартата): средно 70 мс, най-бавен 510 мс" text="news: 3,5 % от 113 кадъра · най-бавен 430 мс" text="CPU време на кадър
APP W/E lines (pids ['4293', '6316', '6768', '7961', '8200', '9530', '10147', '10361']): 1107 in 128 groups
     224  W/Codec2Client: query -- param skipped: index = #.
     157  W/ColorUtils: expected specified color aspects (#:#:#:#)
      65  W/HWUI: Image decoding logging dropped!
      56  E/MediaCodec: Media Quality Service not found.
      56  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      56  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/HWUI: Unknown dataspace #
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       6  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       5  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4293', '6316', '6768', '7961', '8200', '9530', '10147', '10361']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 42
   skipped-frames events=42 max=164 total=2169
== Davey: 112
   davey events=112 max=3692ms median=944ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4a_26

```
part v4a_26; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-27 22:33:22  5119  5119 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## A1. Clean install, slow network: the first catalogue load — the large book once, then the list at once
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 cat-first-large [new r1] valid: frames 350, janky 100.0% | total P50/P90/P95/P99 150/200/250/300 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 170.2/207.4/257.4 ms, >16.7 100%, >32 99% | main-thread work P50/P90 0.6/1.2 (layout P90 0.1) | RenderThread P50/P90 90.8/134.8 ms | slow UI 182, slow draw 350
  burst cat-first-large-r1 (45 frames): BOOK: not seen in 45 frames (max 0.5% in 2387.png)
      t=0.0s book 0.1%   t=1.0s book 0.0%   t=1.7s book 0.3%   t=2.4s book 0.5%   t=3.1s book 0.3%   t=3.8s book 0.3%   t=4.5s book 0.3%   t=5.1s book 0.3%   t=5.7s book 0.3%   t=6.4s book 0.3%   t=7.1s book 0.3%   t=7.8s book 0.3%   t=8.4s book 0.3%   t=9.1s book 0.3%   t=9.8s book 0.3%   t=10.3s book 0.3%   t=10.9s book 0.3%   t=11.6s book 0.3%   t=12.2s book 0.3%   t=12.9s book 0.3%   t=13.7s book 0.3%   t=14.3s book 0.3%   t=14.9s book 0.3%   t=15.6s book 0.3%   t=16.2s book 0.3%   t=16.8s book 0.3%   t=17.5s book 0.3%   t=18.2s book 0.3%   t=18.7s book 0.3%   t=19.5s book 0.3%   t=20.2s book 0.3%   t=21.0s book 0.3%   t=21.6s book 0.3%   t=22.3s book 0.3%   t=22.9s book 0.3%   t=23.6s book 0.3%   t=24.2s book 0.3%   t=24.8s book 0.3%   t=25.5s book 0.3%   t=26.2s book 0.3% 
  after the burst: list NOT shown yet — text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" 
IDLE5 catalogue-list-after-large: 72 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 72 frames while idle
CHECK A1 large book on the first catalogue load: PASS (book shown, then the list) — BOOK: not seen in 45 frames (max 0.5% in 2387.png)
## A2. Second start after clearing ONLY the catalogue cache, slow network: the small book, not the large one
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 cat-second-small [new r1] valid: frames 353, janky 100.0% | total P50/P90/P95/P99 150/200/200/250 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 169.0/210.7/246.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 1.0/2.7 (layout P90 0.1) | RenderThread P50/P90 90.6/130.7 ms | slow UI 214, slow draw 352
  burst cat-second-small-r1 (47 frames): BOOK: not seen in 47 frames (max 0.1% in 24.png)
      t=0.0s book 0.1%   t=1.1s book 0.0%   t=1.7s book 0.0%   t=2.4s book 0.0%   t=3.0s book 0.0%   t=3.7s book 0.0%   t=4.3s book 0.0%   t=5.0s book 0.0%   t=5.7s book 0.0%   t=6.5s book 0.0%   t=7.0s book 0.0%   t=7.7s book 0.0%   t=8.2s book 0.0%   t=8.9s book 0.0%   t=9.5s book 0.0%   t=10.1s book 0.0%   t=10.7s book 0.0%   t=11.4s book 0.0%   t=12.1s book 0.0%   t=12.8s book 0.0%   t=13.3s book 0.0%   t=13.9s book 0.0%   t=14.6s book 0.0%   t=15.2s book 0.0%   t=15.7s book 0.0%   t=16.3s book 0.0%   t=16.9s book 0.0%   t=17.4s book 0.0%   t=18.1s book 0.0%   t=18.7s book 0.0%   t=19.2s book 0.0%   t=19.8s book 0.0%   t=20.5s book 0.0%   t=21.0s book 0.0%   t=21.7s book 0.0%   t=22.4s book 0.0%   t=23.0s book 0.0%   t=23.7s book 0.0%   t=24.4s book 0.0%   t=25.1s book 0.0% 
IDLE5 catalogue-list-after-small: 70 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 70 frames while idle
CHECK A2 small book after clearing the catalogue cache: BOOK: not seen in 47 frames (max 0.1% in 24.png) (the large book covers ~5–9 % of the middle, the small one ~1–3 %; see shots/w44/owner-catalog-small-book)
## A3. Fast network, the catalogue already on the phone (a normal next start): no flash of a book
  network full: OK / OK
G42 cat-cached-fast [new r1] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 150/250/300/300 ms | GPU P50/P90 -/- | UI thread (last 18) P50/P90/P99 139.4/253.6/376.7 ms, >16.7 94%, >32 94% | main-thread work P50/P90 2.2/19.4 (layout P90 0.1) | RenderThread P50/P90 82.3/139.4 ms | slow UI 13, slow draw 17
  burst cat-cached-fast-r1 (26 frames): BOOK: seen in 1/26 frames, first t=0.0s, last t=0.0s; most in 19.png (10.9%); last frame 0.0% at t=7.8s
      t=0.0s book 10.9%  ← book   t=1.0s book 0.0%   t=1.4s book 0.0%   t=1.9s book 0.0%   t=2.1s book 0.0%   t=2.4s book 0.0%   t=2.7s book 0.0%   t=3.0s book 0.0%   t=3.2s book 0.0%   t=3.5s book 0.0%   t=3.8s book 0.0%   t=4.0s book 0.0%   t=4.3s book 0.0%   t=4.6s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.6s book 0.0%   t=5.9s book 0.0%   t=6.1s book 0.0%   t=6.4s book 0.0%   t=6.7s book 0.0%   t=7.0s book 0.0%   t=7.2s book 0.0%   t=7.5s book 0.0%   t=7.8s book 0.0% 
CHECK A3 no book flash with the catalogue on the phone: FAIL — BOOK: seen in 1/26 frames, first t=0.0s, last t=0.0s; most in 19.png (10.9%); last frame 0.0% at t=7.8s
## A4. Fast network, catalogue cache cleared: a book only if the load is felt (> 200 ms)
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 cat-cleared-fast [new r1] valid: frames 16, janky 93.8% | total P50/P90/P95/P99 150/300/300/300 ms | GPU P50/P90 -/- | UI thread (last 16) P50/P90/P99 180.4/220.3/283.7 ms, >16.7 94%, >32 94% | main-thread work P50/P90 4.6/57.9 (layout P90 0.1) | RenderThread P50/P90 98.5/142.8 ms | slow UI 12, slow draw 15
  burst cat-cleared-fast-r1 (53 frames): BOOK: seen in 1/53 frames, first t=0.0s, last t=0.0s; most in 13.png (10.9%); last frame 0.0% at t=14.8s
      t=0.0s book 10.9%  ← book   t=0.8s book 0.0%   t=1.2s book 0.0%   t=1.7s book 0.0%   t=2.0s book 0.0%   t=2.2s book 0.0%   t=2.5s book 0.0%   t=2.7s book 0.0%   t=3.0s book 0.0%   t=3.3s book 0.0%   t=3.5s book 0.0%   t=3.8s book 0.0%   t=4.0s book 0.0%   t=4.3s book 0.0%   t=4.6s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.7s book 0.0%   t=5.9s book 0.0%   t=6.2s book 0.0%   t=6.4s book 0.0%   t=6.7s book 0.0%   t=7.0s book 0.0%   t=7.2s book 0.0%   t=7.5s book 0.0%   t=7.7s book 0.0%   t=8.0s book 0.0%   t=8.3s book 0.0%   t=8.5s book 0.0%   t=8.8s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.6s book 0.0%   t=9.9s book 0.0%   t=10.1s book 0.0%   t=10.4s book 0.0%   t=10.7s book 0.0%   t=10.9s book 0.0%   t=11.2s book 0.0% 
  A4 (information): BOOK: seen in 1/53 frames, first t=0.0s, last t=0.0s; most in 13.png (10.9%); last frame 0.0% at t=14.8s
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4a_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4a_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 1058 мс, последен 1064 мс | Пълно показване: медиана 1850 мс, последно 1681 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 1058 мс, последен 1064 мс" text="Пълно показване: медиана 1850 мс, последно 1681 мс" text="Няма записани грешки." content-desc="На
APP W/E lines (pids ['5564', '7515', '8896', '9368']): 18 in 5 groups
       5  E/eglCodecCommon: glUtilsParamSize: unknow param #
       4  E/ResourceType: Style contains key with bad entry: #
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=e#-#d-#a-a#fa-#f#be#d#ab, generation=#)
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5564', '7515', '8896', '9368']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=37 total=142
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4a_36x

```
part v4a_36x; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## A1. Clean install, slow network: the first catalogue load — the large book once, then the list at once
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 cat-first-large [new r1] valid: frames 13, janky 100.0% | total P50/P90/P95/P99 150/850/1000/1000 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 18.0/805.9/891.6 ms, >16.7 55%, >32 45% | main-thread work P50/P90 12.4/266.0 (layout P90 0.0) | RenderThread P50/P90 193.7/396.0 ms | slow UI 10, slow draw 13
  burst cat-first-large-r1 (72 frames): BOOK: seen in 1/72 frames, first t=0.0s, last t=0.0s; most in 36.png (6.2%); last frame 0.0% at t=29.8s
      t=0.0s book 6.2%  ← book   t=2.1s book 0.0%   t=2.8s book 0.0%   t=3.7s book 0.0%   t=4.5s book 0.0%   t=5.2s book 0.0%   t=5.6s book 0.0%   t=6.0s book 0.0%   t=6.7s book 0.0%   t=7.0s book 0.0%   t=7.5s book 0.0%   t=7.9s book 0.0%   t=8.3s book 0.0%   t=8.8s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.9s book 0.0%   t=10.3s book 0.0%   t=10.7s book 0.0%   t=11.0s book 0.0%   t=11.3s book 0.0%   t=11.8s book 0.0%   t=12.1s book 0.0%   t=12.5s book 0.0%   t=12.8s book 0.0%   t=13.1s book 0.0%   t=13.5s book 0.0%   t=13.8s book 0.0%   t=14.2s book 0.0%   t=14.6s book 0.0%   t=14.9s book 0.0%   t=15.3s book 0.0%   t=15.7s book 0.0%   t=16.2s book 0.0%   t=16.8s book 0.0%   t=17.5s book 0.0%   t=18.1s book 0.0%   t=18.5s book 0.0%   t=19.0s book 0.0%   t=19.7s book 0.0% 
  after the burst: list shown — text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" 
IDLE5 catalogue-list-after-large: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CHECK A1 large book on the first catalogue load: PASS (book shown, then the list) — BOOK: seen in 1/72 frames, first t=0.0s, last t=0.0s; most in 36.png (6.2%); last frame 0.0% at t=29.8s
## A2. Second start after clearing ONLY the catalogue cache, slow network: the small book, not the large one
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 cat-second-small [new r1] valid: frames 12, janky 91.7% | total P50/P90/P95/P99 300/450/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 161.5/393.3/474.4 ms, >16.7 64%, >32 55% | main-thread work P50/P90 8.6/123.8 (layout P90 0.0) | RenderThread P50/P90 163.5/312.3 ms | slow UI 7, slow draw 11
  burst cat-second-small-r1 (101 frames): BOOK: seen in 1/101 frames, first t=0.0s, last t=0.0s; most in 15.png (6.2%); last frame 0.0% at t=29.8s
      t=0.0s book 6.2%  ← book   t=1.0s book 0.0%   t=1.7s book 0.0%   t=1.9s book 0.0%   t=2.2s book 0.0%   t=2.5s book 0.0%   t=2.8s book 0.0%   t=3.1s book 0.0%   t=3.3s book 0.0%   t=3.6s book 0.0%   t=3.9s book 0.0%   t=4.2s book 0.0%   t=4.5s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.7s book 0.0%   t=6.0s book 0.0%   t=6.2s book 0.0%   t=6.5s book 0.0%   t=6.8s book 0.0%   t=7.1s book 0.0%   t=7.4s book 0.0%   t=7.7s book 0.0%   t=8.0s book 0.0%   t=8.2s book 0.0%   t=8.5s book 0.0%   t=8.8s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.6s book 0.0%   t=9.9s book 0.0%   t=10.2s book 0.0%   t=10.5s book 0.0%   t=10.8s book 0.0%   t=11.1s book 0.0%   t=11.4s book 0.0%   t=11.7s book 0.0%   t=12.0s book 0.0%   t=12.3s book 0.0% 
IDLE5 catalogue-list-after-small: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CHECK A2 small book after clearing the catalogue cache: BOOK: seen in 1/101 frames, first t=0.0s, last t=0.0s; most in 15.png (6.2%); last frame 0.0% at t=29.8s (the large book covers ~5–9 % of the middle, the small one ~1–3 %; see shots/w44/owner-catalog-small-book)
## A3. Fast network, the catalogue already on the phone (a normal next start): no flash of a book
  network full: OK / OK
G42 cat-cached-fast [new r1] valid: frames 24, janky 100.0% | total P50/P90/P95/P99 300/450/450/450 ms | GPU P50/P90 4950/4950 | UI thread (last 22) P50/P90/P99 270.9/346.5/391.4 ms, >16.7 91%, >32 91% | main-thread work P50/P90 7.8/58.3 (layout P90 0.0) | RenderThread P50/P90 170.6/288.9 ms | slow UI 18, slow draw 24
  burst cat-cached-fast-r1 (22 frames): BOOK: seen in 1/22 frames, first t=0.0s, last t=0.0s; most in 32.png (2.4%); last frame 0.0% at t=8.0s
      t=0.0s book 2.4%  ← book   t=1.1s book 0.0%   t=1.6s book 0.0%   t=2.6s book 0.0%   t=3.0s book 0.0%   t=3.3s book 0.0%   t=3.6s book 0.0%   t=3.9s book 0.0%   t=4.1s book 0.0%   t=4.4s book 0.0%   t=4.7s book 0.0%   t=5.0s book 0.0%   t=5.3s book 0.0%   t=5.6s book 0.0%   t=5.9s book 0.0%   t=6.2s book 0.0%   t=6.5s book 0.0%   t=6.8s book 0.0%   t=7.1s book 0.0%   t=7.4s book 0.0%   t=7.7s book 0.0%   t=8.0s book 0.0% 
CHECK A3 no book flash with the catalogue on the phone: FAIL — BOOK: seen in 1/22 frames, first t=0.0s, last t=0.0s; most in 32.png (2.4%); last frame 0.0% at t=8.0s
## A4. Fast network, catalogue cache cleared: a book only if the load is felt (> 200 ms)
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 cat-cleared-fast [new r1] valid: frames 23, janky 100.0% | total P50/P90/P95/P99 300/450/450/500 ms | GPU P50/P90 4950/4950 | UI thread (last 22) P50/P90/P99 207.4/389.3/398.2 ms, >16.7 91%, >32 86% | main-thread work P50/P90 6.7/46.3 (layout P90 0.0) | RenderThread P50/P90 167.1/312.1 ms | slow UI 19, slow draw 23
  burst cat-cleared-fast-r1 (47 frames): BOOK: seen in 1/47 frames, first t=0.0s, last t=0.0s; most in 25.png (2.4%); last frame 0.0% at t=15.0s
      t=0.0s book 2.4%  ← book   t=1.2s book 0.0%   t=2.0s book 0.0%   t=2.5s book 0.0%   t=2.8s book 0.0%   t=3.1s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=4.0s book 0.0%   t=4.2s book 0.0%   t=4.5s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.3s book 0.0%   t=5.6s book 0.0%   t=5.9s book 0.0%   t=6.2s book 0.0%   t=6.5s book 0.0%   t=6.7s book 0.0%   t=7.1s book 0.0%   t=7.3s book 0.0%   t=7.7s book 0.0%   t=8.0s book 0.0%   t=8.3s book 0.0%   t=8.5s book 0.0%   t=8.8s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.7s book 0.0%   t=10.0s book 0.0%   t=10.3s book 0.0%   t=10.5s book 0.0%   t=10.8s book 0.0%   t=11.1s book 0.0%   t=11.4s book 0.0%   t=11.7s book 0.0%   t=12.0s book 0.0%   t=12.3s book 0.0%   t=12.6s book 0.0%   t=12.8s book 0.0% 
  A4 (information): BOOK: seen in 1/47 frames, first t=0.0s, last t=0.0s; most in 25.png (2.4%); last frame 0.0% at t=15.0s
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4a_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4a_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 2286 мс, последен 1306 мс | Пълно показване: медиана 2611 мс, последно 2347 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 2286 мс, последен 1306 мс" text="Пълно показване: медиана 2611 мс, последно 2347 мс" text="Няма записани грешки." content-desc="На
APP W/E lines (pids ['4391', '6144', '7317', '7803']): 264 in 22 groups
      80  W/Codec2Client: query -- param skipped: index = #.
      55  W/ColorUtils: expected specified color aspects (#:#:#:#)
      25  W/HWUI: Image decoding logging dropped!
      20  E/MediaCodec: Media Quality Service not found.
      20  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      20  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       4  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       4  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/HWUI: Unknown dataspace #
       4  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       3  W/yavorec.app.dev: Missing inline cache for java.lang.Object wa#.t(java.lang.Object)
       2  W/yavorec.app.dev: Suspending all threads took: #.#ms
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#e#
       1  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void hp#.f(xo#, boolean)(r#-map-id-#cb#dd
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@c#bc#b
       1  W/AMessage: failed to deliver message as target handler # is gone.
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4391', '6144', '7317', '7803']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 8
   skipped-frames events=8 max=79 total=350
== Davey: 24
   davey events=24 max=1741ms median=850ms
== NativeLink: 4
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4b_26

```
part v4b_26; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-27 22:34:00  5010  5010 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## B. 1.2.63 with the demo reader, member and „Искам да прочета“ → adb install -r the candidate (data kept) → starts, same state
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1785 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-v4b_26-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT v4b_26-base: no hint for the other card at the end of the hub
MEMBER-IN v4b_26-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## M-v4b_26-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT v4b_26-base: no hint for the other card at the end of the hub
MEMBER-IN v4b_26-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
SIGNED-IN base: demo reader yes, demo member NO — HARNESS: not both; rows of this build are marked
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「налична  ·  2011 · книга · за възрастни」)
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Бал на чувствата Най-доброто парти праве」)
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
BEFORE (1.2.63): wallet [none (no switch)]; reader yes; want-to-read []
UPDATE: Success;  versionName=1.2.64-dev
AFTER (1.2.64): wallet [none (no switch)]; reader yes; want-to-read []; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity
CHECK B update keeps the data and starts: PASS
## B2. The catalogue after the update (data cached): no large book expected
G42 cat-after-update [new r1] valid: frames 24, janky 100.0% | total P50/P90/P95/P99 150/200/350/400 ms | GPU P50/P90 -/- | UI thread (last 24) P50/P90/P99 161.1/233.5/266.0 ms, >16.7 92%, >32 92% | main-thread work P50/P90 1.9/34.4 (layout P90 0.1) | RenderThread P50/P90 85.6/154.4 ms | slow UI 15, slow draw 24
  burst cat-after-update-r1 (34 frames): BOOK: seen in 1/34 frames, first t=0.0s, last t=0.0s; most in 15.png (10.9%); last frame 0.0% at t=9.8s
      t=0.0s book 10.9%  ← book   t=0.8s book 0.0%   t=1.3s book 0.0%   t=1.8s book 0.0%   t=2.0s book 0.0%   t=2.3s book 0.0%   t=2.6s book 0.0%   t=2.9s book 0.0%   t=3.1s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=3.9s book 0.0%   t=4.2s book 0.0%   t=4.5s book 0.0%   t=4.8s book 0.0%   t=5.0s book 0.0%   t=5.3s book 0.0%   t=5.6s book 0.0%   t=5.8s book 0.0%   t=6.1s book 0.0%   t=6.4s book 0.0%   t=6.7s book 0.0%   t=6.9s book 0.0%   t=7.2s book 0.0%   t=7.4s book 0.0%   t=7.7s book 0.0%   t=8.0s book 0.0%   t=8.2s book 0.0%   t=8.5s book 0.0%   t=8.8s book 0.0%   t=9.0s book 0.0%   t=9.3s book 0.0%   t=9.5s book 0.0%   t=9.8s book 0.0% 
  B2 (information): BOOK: seen in 1/34 frames, first t=0.0s, last t=0.0s; most in 15.png (10.9%); last frame 0.0% at t=9.8s
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4b_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4b_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: няма | Първи старт след обновяването | Първи кадър 1281 мс, пълно показване 1643 мс | Студен старт · 1 | Първи кадър: медиана 1091 мс, последен 1091 мс | Пълно показване: медиана 1528 мс, последно 1528 мс | Преди това · Верс
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1281 мс, пълно показване 1643 мс" text="Студен старт · 1" text="Първи кадър: медиана 1091 мс, последен 1091 мс" text="Пълно по
APP W/E lines (pids ['5536', '6760', '6928', '7878', '8256', '8439', '8559', '8733', '9669', '10047', '11118', '11494', '11659']): 201 in 77 groups
      15  E/eglCodecCommon: glUtilsParamSize: unknow param #
      13  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      13  E/ResourceType: Style contains key with bad entry: #
      13  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/BasicSecureTextField: 	at cn#.d(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at k#.a(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at so#.a(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at w#.invoke(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at a#.c(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at a#.invoke(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at ex#.b(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at y#.a(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at dv#.f(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at a#.e(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at a#.f(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at xa.invoke(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at q#.I(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at dl#.n(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at j#.j(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at um#.a(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at bl#.a(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at j#.B(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at vh#.m(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/BasicSecureTextField: 	at qh#.V(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5536', '6760', '6928', '7878', '8256', '8439', '8559', '8733', '9669', '10047', '11118', '11494', '11659']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=38 total=231
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4b_36x

```
part v4b_36x; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## B. 1.2.63 with the demo reader, member and „Искам да прочета“ → adb install -r the candidate (data kept) → starts, same state
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2918 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-v4b_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT v4b_36x-base: no hint for the other card at the end of the hub
MEMBER-IN v4b_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
## M-v4b_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT v4b_36x-base: no hint for the other card at the end of the hub
MEMBER-IN v4b_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
SIGNED-IN base: demo reader yes, demo member NO — HARNESS: not both; rows of this build are marked
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 5: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Андахази, Федерико」)
  (want42 6: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「2 екземпляра · 2 на рафта  ·  2014 · кни」)
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
BEFORE (1.2.63): wallet [none (no switch)]; reader yes; want-to-read []
UPDATE: Success;  versionName=1.2.64-dev
AFTER (1.2.64): wallet [none (no switch)]; reader yes; want-to-read []; in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity
CHECK B update keeps the data and starts: PASS
## B2. The catalogue after the update (data cached): no large book expected
G42 cat-after-update [new r1] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 250/750/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 219.6/546.7/605.9 ms, >16.7 64%, >32 55% | main-thread work P50/P90 9.3/269.7 (layout P90 0.0) | RenderThread P50/P90 189.2/360.7 ms | slow UI 7, slow draw 12
  burst cat-after-update-r1 (25 frames): BOOK: seen in 1/25 frames, first t=0.0s, last t=0.0s; most in 29.png (6.7%); last frame 0.0% at t=9.7s
      t=0.0s book 6.7%  ← book   t=1.5s book 0.0%   t=2.2s book 0.0%   t=2.5s book 0.0%   t=2.8s book 0.0%   t=3.2s book 0.0%   t=3.5s book 0.0%   t=3.9s book 0.0%   t=4.2s book 0.0%   t=4.5s book 0.0%   t=4.9s book 0.0%   t=5.2s book 0.0%   t=5.6s book 0.0%   t=5.9s book 0.0%   t=6.2s book 0.0%   t=6.6s book 0.0%   t=6.9s book 0.0%   t=7.2s book 0.0%   t=7.6s book 0.0%   t=7.9s book 0.0%   t=8.3s book 0.0%   t=8.6s book 0.0%   t=9.0s book 0.0%   t=9.3s book 0.0%   t=9.7s book 0.0% 
  B2 (information): BOOK: seen in 1/25 frames, first t=0.0s, last t=0.0s; most in 29.png (6.7%); last frame 0.0% at t=9.7s
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4b_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4b_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: чака | Първи старт след обновяването | Първи кадър 4410 мс, пълно показване 5110 мс | Студен старт · 1 | Първи кадър: медиана 2673 мс, последен 2673 мс | Пълно показване: медиана 2999 мс, последно 2999 мс | Преди това · Верс
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 4410 мс, пълно показване 5110 мс" text="Студен старт · 1" text="Първи кадър: медиана 2673 мс, последен 2673 мс" text="Пълно по
APP W/E lines (pids ['4567', '6368', '6555', '7551', '7958', '8176', '8325', '8544', '9480', '9909', '11429', '11835', '12031']): 1060 in 109 groups
     272  W/Codec2Client: query -- param skipped: index = #.
     191  W/ColorUtils: expected specified color aspects (#:#:#:#)
      82  W/HWUI: Image decoding logging dropped!
      68  E/MediaCodec: Media Quality Service not found.
      68  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      68  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      13  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      13  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  W/HWUI: Unknown dataspace #
      13  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@#b#c#
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       5  W/BasicSecureTextField: 	at cn#.d(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@#cbf#
       3  W/BasicSecureTextField: 	at w#.d(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       3  W/BasicSecureTextField: 	at qw#.a(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       3  W/BasicSecureTextField: 	at mh#.c(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       3  W/BasicSecureTextField: 	at rw#.O#(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       3  W/BasicSecureTextField: 	at rw#.d(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       3  W/BasicSecureTextField: 	at t#.c(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       3  W/BasicSecureTextField: 	at bh#.d(r#-map-id-#c#c#ebd#d#b#e#d#efbe#bfa#d#a#c#bc#d:#)
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4567', '6368', '6555', '7551', '7958', '8176', '8325', '8544', '9480', '9909', '11429', '11835', '12031']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 31
   skipped-frames events=31 max=181 total=2003
== Davey: 140
   davey events=140 max=1848ms median=763ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4c_26

```
part v4c_26; APK: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-27 23:33:28  4995  4995 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1987 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
## C3. Add a book to „Искам да прочета“: the snackbar with the small book and the tick (screenshots)
CHECK C3 snackbar: the snackbar text not in the dump after ~4 s (it may have gone) — see the screenshots: text="66 градуса Северна ширина" text="Ридпат, Майкъл" text="Налична" text="Наличност към 24.12.2026" text="Отдел: за въ
## C4. „Моята читателска година“: the first slide plays, the next slides work, Back works
  year first slide: 0.4 s → 3 s the middle changed by 41.7 (the book plays)
IDLE5 year-first-slide-after-3s: 45 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 45 frames while idle
  (the story auto-advances every 5.5 s with a progress bar — YearStory SLIDE_MS; frames while it plays are by design)
IDLE5 year-after-the-last-slide: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CHECK C4 year: slide 1→2 changed by 10.6, 2→3 by 24.4; Back: back on „Моето“ → slides advance; Back PASS
## C5. The widget link book-of-the-day/<inv> (the widget's own PendingIntent: OPEN_LINK to the non-exported alias), and the old link
  inv 8
  book-of-the-day/8: Status: ok
CHECK C5 book-of-the-day/8: [label „Книга на деня“] on [text="Книга на деня" text="Сянката на войната" text="Ивана Пенчева" text="Налична" ]; after one Back: [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ] → the book page is gone after one Back (opened once)
  catalog/book/8: Status: ok
CHECK C5 catalog/book/8: [no label] on [text="Сянката на войната" text="Ивана Пенчева" text="Налична" text="Наличност към 24.12.2026" ]; after one Back: [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ] → the book page is gone after one Back (opened once)
## C6. Home search: lens → arrow on opening, the arrow closes the search, arrow → lens; again with animator scale 0
CHECK C6 (animator scale 1): opened → the back arrow „Назад“ present; first frame after the tap vs the end state (icon corner) Δ 26.2 ; the arrow closes the search: closed; the closed bar vs before Δ 0.5 (lens back)
CHECK C6 (animator scale 0): opened → the back arrow „Назад“ present; first frame after the tap vs the end state (icon corner) Δ 26.6 (scale 0: expected ~0 — end state at once); the arrow closes the search: closed; the closed bar vs before Δ 0.0 (lens back)
CHECK C6 living book with animator scale 0 (year first slide): 1 s → 3 s the middle changed by 25.7 (≈ 0 = a still picture)
IDLE5 year-scale0: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
## C7. „Удължи срока“ on a demo loan (DemoInvLibServices — inside the app): the arrow in the chip once, nothing keeps moving
LOANS: the quick action „Книги“ at [251 1840] (View[] > View[] > View[c] > TextView[]「Моите книги」 > Button[])
IDLE5 loans-after-renewal: 5 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → REDRAWS — 5 frames while idle
IDLE5 loans-12s-after-renewal: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
CHECK C7 renew: chip „Заявено удължаване · чака библиотеката“ shown; idle after: 0 frames in 5 s → PASS
## C8. Idle frames (5 s, ≥ 5 s after the last dump): Начало, Каталог (list), Моето Днес / Четене
IDLE5 nachalo: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
IDLE5 katalog-list: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
IDLE5 moeto-dnes: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
IDLE5 moeto-chetene: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
## C9. Owner screenshots: Още, a news article
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4c_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4c_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: няма | Студен старт · 9 | Първи кадър: медиана 1049 мс, последен 980 мс | Пълно показване: медиана 1283 мс, последно 1023 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: няма" text="Студен старт · 9" text="Първи кадър: медиана 1049 мс, последен 980 мс" text="Пълно показване: медиана 1283 мс, последно 1023 мс" text="Няма записани грешки." content-desc="Наз
APP W/E lines (pids ['5500', '6755', '6916', '7252', '7418', '7602', '7724', '8588', '8712']): 282 in 79 groups
       9  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       9  E/ResourceType: Style contains key with bad entry: #
       9  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  E/eglCodecCommon: glUtilsParamSize: unknow param #
       7  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/BasicSecureTextField: 	at lo#.d(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at cq#.a(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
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
       4  W/BasicSecureTextField: 	at java.lang.reflect.Method.invoke(Native Method)
       4  W/BasicSecureTextField: 	at com.android.internal.os.Zygote$MethodAndArgsCaller.run(Zygote.java:#)
       4  W/BasicSecureTextField: 	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:#)
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5500', '6755', '6916', '7252', '7418', '7602', '7724', '8588', '8712']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 6
   skipped-frames events=6 max=43 total=220
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4c_36x

```
part v4c_36x; APK: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4989 ms
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
## C3. Add a book to „Искам да прочета“: the snackbar with the small book and the tick (screenshots)
CHECK C3 snackbar: the snackbar text not in the dump after ~4 s (it may have gone) — see the screenshots: text="6 дни в Ал Араф" text="Райт, Мишел" text="Налична" text="Наличност към 24.12.2026" text="Отдел: за възрастни" 
## C4. „Моята читателска година“: the first slide plays, the next slides work, Back works
  year first slide: 0.4 s → 3 s the middle changed by 52.9 (the book plays)
IDLE5 year-first-slide-after-3s: 22 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 22 frames while idle
  (the story auto-advances every 5.5 s with a progress bar — YearStory SLIDE_MS; frames while it plays are by design)
IDLE5 year-after-the-last-slide: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CHECK C4 year: slide 1→2 changed by 10.7, 2→3 by 14.4; Back: back on „Моето“ → slides advance; Back PASS
## C5. The widget link book-of-the-day/<inv> (the widget's own PendingIntent: OPEN_LINK to the non-exported alias), and the old link
  inv 8
  book-of-the-day/8: Status: ok
CHECK C5 book-of-the-day/8: [label „Книга на деня“] on [text="Книга на деня" text="Сянката на войната" text="Ивана Пенчева" text="Налична" ]; after one Back: [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ] → the book page is gone after one Back (opened once)
  catalog/book/8: Status: ok
CHECK C5 catalog/book/8: [no label] on [text="Сянката на войната" text="Ивана Пенчева" text="Налична" text="Наличност към 24.12.2026" ]; after one Back: [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" ] → the book page is gone after one Back (opened once)
## C6. Home search: lens → arrow on opening, the arrow closes the search, arrow → lens; again with animator scale 0
CHECK C6 (animator scale 1): opened → the back arrow „Назад“ present; first frame after the tap vs the end state (icon corner) Δ 22.3 ; the arrow closes the search: closed; the closed bar vs before Δ 0.5 (lens back)
CHECK C6 (animator scale 0): opened → the back arrow „Назад“ present; first frame after the tap vs the end state (icon corner) Δ 22.7 (scale 0: expected ~0 — end state at once); the arrow closes the search: closed; the closed bar vs before Δ 0.0 (lens back)
CHECK C6 living book with animator scale 0 (year first slide): 1 s → 3 s the middle changed by 37.0 (≈ 0 = a still picture)
IDLE5 year-scale0: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
## C7. „Удължи срока“ on a demo loan (DemoInvLibServices — inside the app): the arrow in the chip once, nothing keeps moving
LOANS: the quick action „Книги“ at [250 1905] (View[] > View[] > View[c] > TextView[]「Моите книги」 > Button[])
IDLE5 loans-after-renewal: 2 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
IDLE5 loans-12s-after-renewal: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
CHECK C7 renew: chip „Заявено удължаване · чака библиотеката“ shown; idle after: 0 frames in 5 s → PASS
## C8. Idle frames (5 s, ≥ 5 s after the last dump): Начало, Каталог (list), Моето Днес / Четене
IDLE5 nachalo: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
IDLE5 katalog-list: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
IDLE5 moeto-dnes: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
IDLE5 moeto-chetene: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.OpenLink) → PASS (no continuous redraw)
## C9. Owner screenshots: Още, a news article
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4c_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4c_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: компилиран | Студен старт · 9 | Първи кадър: медиана 3486 мс, последен 3486 мс | Пълно показване: медиана 4140 мс, последно 3609 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: компилиран" text="Студен старт · 9" text="Първи кадър: медиана 3486 мс, последен 3486 мс" text="Пълно показване: медиана 4140 мс, последно 3609 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4143', '6471', '6684', '7029', '7245', '7487', '7622', '8527', '8664']): 945 in 117 groups
     188  W/Codec2Client: query -- param skipped: index = #.
     137  W/ColorUtils: expected specified color aspects (#:#:#:#)
      61  W/HWUI: Image decoding logging dropped!
      47  E/MediaCodec: Media Quality Service not found.
      47  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      47  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       9  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       9  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       9  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  W/HWUI: Unknown dataspace #
       9  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/BasicSecureTextField: 	at lo#.d(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@d#b#
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       4  W/BasicSecureTextField: 	at cq#.a(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at m#.d(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at vx#.a(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at di#.c(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at wx#.O#(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at wx#.d(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at e#.c(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at sh#.d(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
       4  W/BasicSecureTextField: 	at j#.h(r#-map-id-f#f#bff#a#fc#fe#cc#c#c#cd#f#cbbd#bc#dea#:#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4143', '6471', '6684', '7029', '7245', '7487', '7622', '8527', '8664']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 56
   skipped-frames events=56 max=179 total=2587
== Davey: 353
   davey events=353 max=2380ms median=810ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4d_26

```
part v4d_26; APK: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-27 23:33:27  4985  4985 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## D1. Clean install, slow network: the first plain opening — the large book as the first item of the list, once
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 d1-clean-slow [new r1] valid: frames 373, janky 100.0% | total P50/P90/P95/P99 200/250/300/400 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 208.9/241.9/303.4 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.9/2.1 (layout P90 0.3) | RenderThread P50/P90 110.2/174.0 ms | slow UI 217, slow draw 371
  burst d1-clean-slow (50 frames): BOOK: seen in 1/49 frames from t=1.2s, first t=1.9s, last t=1.9s; most in 1944.png (8.8%); last frame 0.5% at t=39.7s
      t=0.0s book 0.1%   t=1.2s book 0.0%   t=1.9s book 8.8%  ← book   t=2.7s book 0.6%   t=3.6s book 0.5%   t=4.4s book 0.5%   t=5.2s book 0.5%   t=6.0s book 0.5%   t=6.9s book 0.5%   t=7.7s book 0.5%   t=8.5s book 0.5%   t=9.3s book 0.5%   t=10.3s book 0.5%   t=11.2s book 0.5%   t=12.1s book 0.5%   t=12.7s book 0.5%   t=13.3s book 0.5%   t=14.1s book 0.5%   t=14.8s book 0.5%   t=15.5s book 0.5%   t=16.1s book 0.5%   t=16.9s book 0.5%   t=17.7s book 0.5%   t=18.4s book 0.5%   t=19.2s book 0.5%   t=20.1s book 0.5%   t=20.8s book 0.5%   t=21.5s book 0.5%   t=22.3s book 0.5%   t=23.1s book 0.5%   t=23.9s book 0.5%   t=24.7s book 0.5%   t=25.4s book 0.5%   t=26.2s book 0.5%   t=27.1s book 0.5%   t=27.9s book 0.5%   t=28.6s book 0.5%   t=29.3s book 0.5%   t=30.1s book 0.5%   t=30.8s book 0.5% 
CHECK D1 clean install, slow network: BOOK: seen in 1/49 frames from t=1.2s, first t=1.9s, last t=1.9s; most in 1944.png (8.8%); last frame 0.5% at t=39.7s; the list NOT shown
IDLE5 d1-list-idle: 60 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 60 frames while idle
## D2. Second plain opening (same install): no large book
G42 d2-second-open [new r1] valid: frames 108, janky 100.0% | total P50/P90/P95/P99 200/250/300/900 ms | GPU P50/P90 -/- | UI thread (last 110) P50/P90/P99 207.2/248.8/848.3 ms, >16.7 100%, >32 100% | main-thread work P50/P90 1.7/6.6 (layout P90 0.1) | RenderThread P50/P90 111.1/146.0 ms | slow UI 76, slow draw 108
  burst d2-second-open (16 frames): BOOK: seen in 1/14 frames from t=1.2s, first t=1.6s, last t=1.6s; most in 1612.png (12.1%); last frame 0.0% at t=11.8s
      t=0.0s book 0.0%   t=0.9s book 12.1%  ← book   t=1.6s book 12.1%  ← book   t=2.1s book 0.0%   t=3.3s book 0.0%   t=4.1s book 0.0%   t=4.8s book 0.0%   t=5.6s book 0.0%   t=6.3s book 0.0%   t=7.2s book 0.0%   t=8.0s book 0.0%   t=8.7s book 0.0%   t=9.5s book 0.0%   t=10.3s book 0.0%   t=11.1s book 0.0%   t=11.8s book 0.0% 
CHECK D2 second opening: a book seen? — BOOK: seen in 1/14 frames from t=1.2s, first t=1.6s, last t=1.6s; most in 1612.png (12.1%); last frame 0.0% at t=11.8s
## D3. Only the catalogue cache cleared, slow network: the small (loading) book, not the large one
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 d3-cache-cleared-slow [new r1] valid: frames 350, janky 100.0% | total P50/P90/P95/P99 200/250/300/450 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 214.4/268.4/366.8 ms, >16.7 100%, >32 100% | main-thread work P50/P90 1.0/1.9 (layout P90 0.1) | RenderThread P50/P90 113.4/159.1 ms | slow UI 220, slow draw 350
  burst d3-cache-cleared-slow (54 frames): BOOK: seen in 1/53 frames from t=1.2s, first t=1.3s, last t=1.3s; most in 1274.png (12.1%); last frame 0.0% at t=39.3s
      t=0.0s book 0.0%   t=1.3s book 12.1%  ← book   t=1.9s book 0.0%   t=2.8s book 0.0%   t=3.6s book 0.0%   t=4.2s book 0.0%   t=5.0s book 0.0%   t=5.8s book 0.0%   t=6.4s book 0.0%   t=7.2s book 0.0%   t=7.9s book 0.0%   t=8.7s book 0.0%   t=9.5s book 0.0%   t=10.0s book 0.0%   t=10.7s book 0.0%   t=11.4s book 0.0%   t=12.2s book 0.0%   t=12.9s book 0.0%   t=13.7s book 0.0%   t=14.4s book 0.0%   t=15.1s book 0.0%   t=15.9s book 0.0%   t=16.7s book 0.0%   t=17.4s book 0.0%   t=18.1s book 0.0%   t=18.8s book 0.0%   t=19.4s book 0.0%   t=20.1s book 0.0%   t=20.8s book 0.0%   t=21.4s book 0.0%   t=22.0s book 0.0%   t=22.7s book 0.0%   t=23.4s book 0.0%   t=24.1s book 0.0%   t=24.8s book 0.0%   t=25.5s book 0.0%   t=26.3s book 0.0%   t=26.9s book 0.0%   t=27.7s book 0.0%   t=28.4s book 0.0% 
CHECK D3 small book: BOOK: seen in 1/53 frames from t=1.2s, first t=1.3s, last t=1.3s; most in 1274.png (12.1%); last frame 0.0% at t=39.3s (small ≈ 1–3 % of the middle, large more)
IDLE5 d3-list-idle: 59 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 59 frames while idle
## D4. Clean install, fast network: the large book as the first item, the scrubber and the bottom bar with it
  network full: OK / OK
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 d4-clean-fast [new r1] valid: frames 25, janky 100.0% | total P50/P90/P95/P99 250/350/350/350 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 251.0/344.9/410.2 ms, >16.7 100%, >32 96% | main-thread work P50/P90 5.3/46.8 (layout P90 0.1) | RenderThread P50/P90 143.0/200.2 ms | slow UI 20, slow draw 25
  burst d4-clean-fast (54 frames): BOOK: seen in 1/53 frames from t=1.2s, first t=1.9s, last t=1.9s; most in 1927.png (7.0%); last frame 0.5% at t=19.9s
      t=0.0s book 0.7%  ← book   t=1.3s book 0.0%   t=1.9s book 7.0%  ← book   t=2.5s book 0.3%   t=3.0s book 0.5%   t=3.3s book 0.5%   t=3.7s book 0.5%   t=4.0s book 0.5%   t=4.4s book 0.5%   t=4.7s book 0.5%   t=5.1s book 0.5%   t=5.4s book 0.5%   t=5.7s book 0.5%   t=6.1s book 0.5%   t=6.4s book 0.5%   t=6.8s book 0.5%   t=7.1s book 0.5%   t=7.4s book 0.5%   t=7.8s book 0.5%   t=8.1s book 0.5%   t=8.5s book 0.5%   t=8.8s book 0.5%   t=9.1s book 0.5%   t=9.5s book 0.5%   t=9.8s book 0.5%   t=10.2s book 0.5%   t=10.5s book 0.5%   t=10.9s book 0.5%   t=11.2s book 0.5%   t=11.6s book 0.5%   t=11.9s book 0.5%   t=12.3s book 0.5%   t=12.6s book 0.5%   t=13.0s book 0.5%   t=13.3s book 0.5%   t=13.6s book 0.5%   t=14.0s book 0.5%   t=14.3s book 0.5%   t=14.7s book 0.5%   t=15.0s book 0.5% 
CHECK D4 clean install, fast network: BOOK: seen in 1/53 frames from t=1.2s, first t=1.9s, last t=1.9s; most in 1927.png (7.0%); last frame 0.5% at t=19.9s; the list shown
  top: bar [VISIBLE (y 2189–2234)]; first rows: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем
CHECK D4 scrubber: no letters found: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" cont
CHECK D4 bottom bar with the book item: down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2189–2234)] (VISIBLE expected) → PASS
IDLE5 d4-list-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## D4b. Rotate once while the book item is showing (a fresh first opening): no crash
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CHECK D4b rotation with the book showing: in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; process 13123 (see shots d4b-*)
## D5. 1.2.63 (catalogue used) → adb install -r the candidate: the large book once at the first catalogue opening
  install 1.2.63: Success
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
  1.2.63 catalogue: loaded
  update: Success
G42 d5-after-update [new r1] valid: frames 25, janky 100.0% | total P50/P90/P95/P99 250/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 224.2/284.8/316.3 ms, >16.7 100%, >32 96% | main-thread work P50/P90 1.4/41.2 (layout P90 0.1) | RenderThread P50/P90 129.5/181.6 ms | slow UI 17, slow draw 25
  burst d5-after-update (41 frames): BOOK: seen in 1/39 frames from t=1.2s, first t=2.4s, last t=2.4s; most in 2436.png (0.6%); last frame 0.5% at t=15.0s
      t=0.0s book 0.8%  ← book   t=1.0s book 0.0%   t=1.8s book 0.3%   t=2.4s book 0.6%  ← book   t=2.8s book 0.5%   t=3.2s book 0.5%   t=3.5s book 0.5%   t=3.9s book 0.5%   t=4.2s book 0.5%   t=4.5s book 0.5%   t=4.9s book 0.5%   t=5.2s book 0.5%   t=5.6s book 0.5%   t=5.9s book 0.5%   t=6.2s book 0.5%   t=6.6s book 0.5%   t=6.9s book 0.5%   t=7.2s book 0.5%   t=7.6s book 0.5%   t=7.9s book 0.5%   t=8.2s book 0.5%   t=8.6s book 0.5%   t=8.9s book 0.5%   t=9.2s book 0.5%   t=9.6s book 0.5%   t=9.9s book 0.5%   t=10.3s book 0.5%   t=10.6s book 0.5%   t=10.9s book 0.5%   t=11.3s book 0.5%   t=11.6s book 0.5%   t=11.9s book 0.5%   t=12.3s book 0.5%   t=12.6s book 0.5%   t=12.9s book 0.5%   t=13.3s book 0.5%   t=13.6s book 0.5%   t=14.0s book 0.5%   t=14.3s book 0.5%   t=14.7s book 0.5% 
CHECK D5 after the update, first opening: BOOK: seen in 1/39 frames from t=1.2s, first t=2.4s, last t=2.4s; most in 2436.png (0.6%); last frame 0.5% at t=15.0s
G42 d5-after-update-second [new r1] valid: frames 21, janky 100.0% | total P50/P90/P95/P99 200/550/800/900 ms | GPU P50/P90 -/- | UI thread (last 21) P50/P90/P99 207.9/464.8/918.1 ms, >16.7 100%, >32 100% | main-thread work P50/P90 9.8/163.2 (layout P90 1.4) | RenderThread P50/P90 106.1/136.5 ms | slow UI 19, slow draw 19
  burst d5-after-update-second (24 frames): BOOK: seen in 1/23 frames from t=1.2s, first t=1.5s, last t=1.5s; most in 1467.png (12.1%); last frame 0.0% at t=9.7s
      t=0.0s book 0.0%   t=1.5s book 12.1%  ← book   t=1.9s book 0.0%   t=2.5s book 0.0%   t=3.0s book 0.0%   t=3.7s book 0.0%   t=4.1s book 0.0%   t=4.4s book 0.0%   t=4.7s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.7s book 0.0%   t=6.0s book 0.0%   t=6.4s book 0.0%   t=6.7s book 0.0%   t=7.0s book 0.0%   t=7.4s book 0.0%   t=7.7s book 0.0%   t=8.0s book 0.0%   t=8.4s book 0.0%   t=8.7s book 0.0%   t=9.0s book 0.0%   t=9.4s book 0.0%   t=9.7s book 0.0% 
CHECK D5 after the update, second opening: a book seen? — BOOK: seen in 1/23 frames from t=1.2s, first t=1.5s, last t=1.5s; most in 1467.png (12.1%); last frame 0.0% at t=9.7s
IDLE5 d5-list-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4d_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4d_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 12 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: няма | Първи старт след обновяването | Първи кадър 1442 мс, пълно показване 1911 мс | Студен старт · 1 | Първи кадър: медиана 1202 мс, последен 1202 мс | Пълно показване: медиана 1331 мс, последно 1331 мс | Преди това · Верс
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1442 мс, пълно показване 1911 мс" text="Студен старт · 1" text="Първи кадър: медиана 1202 мс, последен 1202 мс" text="Пълно по
APP W/E lines (pids ['5286', '8053', '9469', '12063', '13123', '13374', '13629', '14164']): 40 in 9 groups
      10  E/ResourceType: Style contains key with bad entry: #
       9  E/eglCodecCommon: glUtilsParamSize: unknow param #
       8  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       8  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=ee#df#c-fca#-#f-#f-#baa#f#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#b-#f-#-#e#-#d#d#b#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#e#a#-ad#b-#a#-#a#-#c#a#af, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=e#de#-#e#-#-#-#e#bc#dcb, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#f#-d#-#b#-bd#-bc#d#b#be, generation=#)
contact sheets: 13 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5286', '8053', '9469', '12063', '13123', '13374', '13629', '14164']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=42 total=193
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4d_36x

```
part v4d_36x; APK: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 c47e4f5 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
## D1. Clean install, slow network: the first plain opening — the large book as the first item of the list, once
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 d1-clean-slow [new r1] valid: frames 28, janky 100.0% | total P50/P90/P95/P99 450/550/600/700 ms | GPU P50/P90 4950/4950 | UI thread (last 27) P50/P90/P99 321.7/479.1/557.9 ms, >16.7 96%, >32 96% | main-thread work P50/P90 9.8/108.0 (layout P90 0.0) | RenderThread P50/P90 242.6/380.8 ms | slow UI 23, slow draw 28
  burst d1-clean-slow (62 frames): BOOK: not seen in 61 frames from t=1.2s (max 0.5% in 2272.png)
      t=0.0s book 0.7%  ← book   t=2.3s book 0.5%   t=4.1s book 0.3%   t=5.0s book 0.3%   t=5.7s book 0.3%   t=6.4s book 0.3%   t=6.9s book 0.3%   t=7.4s book 0.3%   t=8.1s book 0.3%   t=8.6s book 0.3%   t=9.2s book 0.3%   t=9.8s book 0.3%   t=10.2s book 0.3%   t=10.7s book 0.3%   t=11.2s book 0.3%   t=11.8s book 0.3%   t=12.4s book 0.3%   t=13.0s book 0.3%   t=13.7s book 0.3%   t=14.8s book 0.3%   t=15.8s book 0.3%   t=16.6s book 0.3%   t=17.4s book 0.3%   t=18.3s book 0.3%   t=19.1s book 0.3%   t=19.5s book 0.3%   t=19.9s book 0.3%   t=20.6s book 0.3%   t=21.2s book 0.3%   t=21.9s book 0.3%   t=22.6s book 0.3%   t=23.2s book 0.3%   t=23.7s book 0.3%   t=24.2s book 0.3%   t=24.6s book 0.3%   t=25.3s book 0.3%   t=26.1s book 0.3%   t=26.6s book 0.3%   t=27.4s book 0.3%   t=27.9s book 0.3% 
CHECK D1 clean install, slow network: BOOK: not seen in 61 frames from t=1.2s (max 0.5% in 2272.png); the list shown
IDLE5 d1-list-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## D2. Second plain opening (same install): no large book
G42 d2-second-open [new r1] valid: frames 22, janky 100.0% | total P50/P90/P95/P99 450/550/700/750 ms | GPU P50/P90 4950/4950 | UI thread (last 22) P50/P90/P99 295.8/515.8/768.3 ms, >16.7 100%, >32 100% | main-thread work P50/P90 18.4/181.3 (layout P90 0.5) | RenderThread P50/P90 198.8/391.6 ms | slow UI 19, slow draw 22
  burst d2-second-open (12 frames): BOOK: seen in 1/11 frames from t=1.2s, first t=4.3s, last t=4.3s; most in 4306.png (12.1%); last frame 0.0% at t=11.8s
      t=0.0s book 0.0%   t=4.3s book 12.1%  ← book   t=5.8s book 0.0%   t=6.6s book 0.0%   t=7.2s book 0.0%   t=8.4s book 0.0%   t=9.1s book 0.0%   t=9.7s book 0.0%   t=10.3s book 0.0%   t=10.9s book 0.0%   t=11.3s book 0.0%   t=11.8s book 0.0% 
CHECK D2 second opening: a book seen? — BOOK: seen in 1/11 frames from t=1.2s, first t=4.3s, last t=4.3s; most in 4306.png (12.1%); last frame 0.0% at t=11.8s
## D3. Only the catalogue cache cleared, slow network: the small (loading) book, not the large one
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 d3-cache-cleared-slow [new r1] valid: frames 62, janky 100.0% | total P50/P90/P95/P99 350/500/650/750 ms | GPU P50/P90 4950/4950 | UI thread (last 62) P50/P90/P99 267.5/377.6/677.5 ms, >16.7 100%, >32 100% | main-thread work P50/P90 4.7/107.0 (layout P90 0.1) | RenderThread P50/P90 204.9/284.9 ms | slow UI 53, slow draw 62
  burst d3-cache-cleared-slow (88 frames): BOOK: seen in 1/87 frames from t=1.2s, first t=3.4s, last t=3.4s; most in 3358.png (12.1%); last frame 0.0% at t=40.0s
      t=0.0s book 0.0%   t=3.4s book 12.1%  ← book   t=4.6s book 0.0%   t=5.8s book 0.0%   t=7.0s book 0.0%   t=8.4s book 0.0%   t=9.7s book 0.0%   t=10.9s book 0.0%   t=11.4s book 0.0%   t=12.5s book 0.0%   t=12.9s book 0.0%   t=13.2s book 0.0%   t=13.6s book 0.0%   t=13.9s book 0.0%   t=14.3s book 0.0%   t=14.6s book 0.0%   t=14.9s book 0.0%   t=15.3s book 0.0%   t=15.6s book 0.0%   t=16.0s book 0.0%   t=16.3s book 0.0%   t=16.7s book 0.0%   t=17.0s book 0.0%   t=17.4s book 0.0%   t=17.7s book 0.0%   t=18.1s book 0.0%   t=18.4s book 0.0%   t=18.8s book 0.0%   t=19.1s book 0.0%   t=19.5s book 0.0%   t=19.8s book 0.0%   t=20.2s book 0.0%   t=20.5s book 0.0%   t=20.9s book 0.0%   t=21.2s book 0.0%   t=21.6s book 0.0%   t=21.9s book 0.0%   t=22.3s book 0.0%   t=22.7s book 0.0%   t=23.0s book 0.0% 
CHECK D3 small book: BOOK: seen in 1/87 frames from t=1.2s, first t=3.4s, last t=3.4s; most in 3358.png (12.1%); last frame 0.0% at t=40.0s (small ≈ 1–3 % of the middle, large more)
IDLE5 d3-list-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## D4. Clean install, fast network: the large book as the first item, the scrubber and the bottom bar with it
  network full: OK / OK
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 d4-clean-fast [new r1] valid: frames 19, janky 94.7% | total P50/P90/P95/P99 400/550/550/550 ms | GPU P50/P90 4950/4950 | UI thread (last 18) P50/P90/P99 263.8/370.3/428.7 ms, >16.7 94%, >32 94% | main-thread work P50/P90 6.8/67.6 (layout P90 0.1) | RenderThread P50/P90 226.0/336.9 ms | slow UI 14, slow draw 18
  burst d4-clean-fast (53 frames): BOOK: not seen in 52 frames from t=1.2s (max 0.0% in 1266.png)
      t=0.0s book 0.0%   t=1.3s book 0.0%   t=2.2s book 0.0%   t=2.7s book 0.0%   t=3.0s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=4.1s book 0.0%   t=4.4s book 0.0%   t=4.7s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.8s book 0.0%   t=6.1s book 0.0%   t=6.4s book 0.0%   t=6.8s book 0.0%   t=7.1s book 0.0%   t=7.5s book 0.0%   t=7.8s book 0.0%   t=8.2s book 0.0%   t=8.5s book 0.0%   t=8.9s book 0.0%   t=9.3s book 0.0%   t=9.6s book 0.0%   t=10.0s book 0.0%   t=10.3s book 0.0%   t=10.7s book 0.0%   t=11.0s book 0.0%   t=11.4s book 0.0%   t=11.7s book 0.0%   t=12.0s book 0.0%   t=12.4s book 0.0%   t=12.7s book 0.0%   t=13.1s book 0.0%   t=13.4s book 0.0%   t=13.8s book 0.0%   t=14.1s book 0.0%   t=14.5s book 0.0%   t=14.8s book 0.0%   t=15.1s book 0.0% 
CHECK D4 clean install, fast network: BOOK: not seen in 52 frames from t=1.2s (max 0.0% in 1266.png); the list shown
  top: bar [VISIBLE (y 2252–2297)]; first rows: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем
CHECK D4 scrubber: no letters found: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" cont
CHECK D4 bottom bar with the book item: down [HIDDEN (not in the tree)] (HIDDEN expected), a little up [VISIBLE (y 2252–2297)] (VISIBLE expected) → PASS
IDLE5 d4-list-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## D4b. Rotate once while the book item is showing (a fresh first opening): no crash
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CHECK D4b rotation with the book showing: in front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; process 8359 (see shots d4b-*)
## D5. 1.2.63 (catalogue used) → adb install -r the candidate: the large book once at the first catalogue opening
  install 1.2.63: Success
(dismissed '=Skip': text="Skip" text="Chitalishte Yavorets" text="Community Centre “Vasil Levski – 1922”" )
(dismissed '=Not now': text="Notifications from the community centre" text="Would you like notifications about book due dates, messages, events)
  1.2.63 catalogue: loaded
  update: Success
G42 d5-after-update [new r1] valid: frames 25, janky 100.0% | total P50/P90/P95/P99 300/500/500/500 ms | GPU P50/P90 4950/4950 | UI thread (last 24) P50/P90/P99 255.8/374.2/411.9 ms, >16.7 92%, >32 92% | main-thread work P50/P90 5.9/73.2 (layout P90 0.1) | RenderThread P50/P90 223.9/326.1 ms | slow UI 17, slow draw 25
  burst d5-after-update (39 frames): BOOK: seen in 1/38 frames from t=1.2s, first t=1.4s, last t=1.4s; most in 1362.png (8.4%); last frame 0.3% at t=14.7s
      t=0.0s book 10.9%  ← book   t=1.4s book 8.4%  ← book   t=2.0s book 0.1%   t=3.1s book 0.3%   t=3.4s book 0.3%   t=3.7s book 0.3%   t=4.0s book 0.3%   t=4.3s book 0.3%   t=4.7s book 0.3%   t=5.0s book 0.3%   t=5.3s book 0.3%   t=5.6s book 0.3%   t=6.0s book 0.3%   t=6.3s book 0.3%   t=6.6s book 0.3%   t=7.0s book 0.3%   t=7.3s book 0.3%   t=7.6s book 0.3%   t=8.0s book 0.3%   t=8.3s book 0.3%   t=8.6s book 0.3%   t=9.0s book 0.3%   t=9.4s book 0.3%   t=9.7s book 0.3%   t=10.1s book 0.3%   t=10.4s book 0.3%   t=10.7s book 0.3%   t=11.1s book 0.3%   t=11.4s book 0.3%   t=11.7s book 0.3%   t=12.1s book 0.3%   t=12.4s book 0.3%   t=12.7s book 0.3%   t=13.0s book 0.3%   t=13.4s book 0.3%   t=13.7s book 0.3%   t=14.0s book 0.3%   t=14.4s book 0.3%   t=14.7s book 0.3% 
CHECK D5 after the update, first opening: BOOK: seen in 1/38 frames from t=1.2s, first t=1.4s, last t=1.4s; most in 1362.png (8.4%); last frame 0.3% at t=14.7s
G42 d5-after-update-second [new r1] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 400/750/900/900 ms | GPU P50/P90 4950/4950 | UI thread (last 20) P50/P90/P99 306.0/509.8/943.1 ms, >16.7 100%, >32 100% | main-thread work P50/P90 11.5/181.9 (layout P90 0.1) | RenderThread P50/P90 197.7/344.1 ms | slow UI 16, slow draw 20
  burst d5-after-update-second (14 frames): BOOK: not seen in 13 frames from t=1.2s (max 0.0% in 4762.png)
      t=0.0s book 0.0%   t=3.9s book 0.0%   t=4.8s book 0.0%   t=5.4s book 0.0%   t=6.5s book 0.0%   t=7.0s book 0.0%   t=7.3s book 0.0%   t=7.7s book 0.0%   t=8.0s book 0.0%   t=8.4s book 0.0%   t=8.7s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.8s book 0.0% 
CHECK D5 after the update, second opening: PASS (no book) — BOOK: not seen in 13 frames from t=1.2s (max 0.0% in 4762.png)
IDLE5 d5-list-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4d_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4d_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 11 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="No errors recorded."  Performance | Start-up times and screen smoothness measured on this phone — screen names only, no personal data. | Version 1.2.64-dev (2002400) | Profile: waiting | First start after the update | First frame 3161 ms, fully drawn 3552 ms | Cold start · 1 | First frame: median 2482 ms, last 2482 ms | Fully drawn: median 2751 ms, last 2751 ms | Earlier · Version 1.2.63-dev (2002300) | Cold start · 1 
DIAG SCREEN (scrolled): text="The app records technical errors here (time, place in the code and type of error) so they can be found and fixed. No personal data: numbers, PINs, names and addresses are removed. The log stays on this phone only — it leaves it only if you choose to share it." text="Share" text="Clear" text="Performance" text="Start-up times and screen smoothness measured on this phone — screen names only, no personal data." text="Version 1.2.64-dev (2002400)" text="Profile: waiting" text="First start after the update" text="First frame 3161 ms, fully drawn 3552 ms" text="Cold start · 1" text="First frame: median 2482 ms, last 2482 ms" text="Fully drawn: median 2751 ms, last 2751 ms" text="Earlier · Ve
APP W/E lines (pids ['4390', '5799', '6376', '7308', '8359', '8636', '8956', '9485']): 349 in 32 groups
      88  W/Codec2Client: query -- param skipped: index = #.
      62  W/ColorUtils: expected specified color aspects (#:#:#:#)
      34  W/HWUI: Image decoding logging dropped!
      22  E/MediaCodec: Media Quality Service not found.
      22  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      22  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/HWUI: Unknown dataspace #
       8  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       6  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       5  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  W/yavorec.app.dev: Missing inline cache for java.lang.Object ta#.t(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@bbd#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@#e#b
       2  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@#df#f#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@f#ecf#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#-#-#f#-b#ca-d#f#d#, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@#fdf#
       1  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ed#e-#-#b-#efb-#c#f#, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@d#a#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e-cb#-#c#f-b#e-#d#bdd#, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@#d#ef#
contact sheets: 12 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4390', '5799', '6376', '7308', '8359', '8636', '8956', '9485']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 19
   skipped-frames events=19 max=72 total=811
== Davey: 58
   davey events=58 max=1568ms median=852ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4f_26

```
part v4f_26; APK: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-28 00:17:44  4985  4985 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
  network full: OK / OK
## F1. Clean install, fast network, first opening by the TAB: the large book plays once and stays
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 f1-first-tab [new r1] valid: frames 26, janky 100.0% | total P50/P90/P95/P99 200/350/350/450 ms | GPU P50/P90 -/- | UI thread (last 26) P50/P90/P99 198.0/328.2/411.8 ms, >16.7 100%, >32 100% | main-thread work P50/P90 2.2/34.6 (layout P90 0.1) | RenderThread P50/P90 123.0/172.0 ms | slow UI 16, slow draw 26
  burst f1-first-tab (34 frames): BOOK: not seen in 32 frames from t=1.2s (max 0.6% in 2292.png)
      t=0.0s book 0.8%  ← book   t=1.1s book 0.0%   t=1.8s book 0.3%   t=2.3s book 0.6%   t=2.7s book 0.5%   t=3.1s book 0.5%   t=3.4s book 0.5%   t=3.6s book 0.5%   t=4.0s book 0.5%   t=4.3s book 0.5%   t=4.7s book 0.5%   t=5.0s book 0.5%   t=5.3s book 0.5%   t=5.6s book 0.5%   t=5.9s book 0.5%   t=6.2s book 0.5%   t=6.5s book 0.5%   t=6.8s book 0.5%   t=7.1s book 0.5%   t=7.4s book 0.5%   t=7.8s book 0.5%   t=8.1s book 0.5%   t=8.4s book 0.5%   t=8.7s book 0.5%   t=9.1s book 0.5%   t=9.4s book 0.5%   t=9.7s book 0.5%   t=10.0s book 0.5%   t=10.3s book 0.5%   t=10.6s book 0.5%   t=10.9s book 0.5%   t=11.2s book 0.5%   t=11.6s book 0.5%   t=11.9s book 0.5% 
IDLE5 f1-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F4. The reader's own search while the book shows: results without the book; cleared: the list without the book; no hits: the empty state
  search field [346 318]
CHECK F4 search „66“: text="66" content-desc="Изчисти" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" text="Заглавие" text="Автор" 
CHECK F4 cleared: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" text="Заглавие" text="Автор" 
CHECK F4 no hits: „Не открихме книги по това търсене“ shown — PASS
## F1-2. Second opening (cold start straight into the catalogue) by the TAB: no book, no „Не открихме книги“
G42 f1-second-tab [new r1] valid: frames 30, janky 100.0% | total P50/P90/P95/P99 150/300/350/400 ms | GPU P50/P90 -/- | UI thread (last 30) P50/P90/P99 143.2/241.2/322.5 ms, >16.7 97%, >32 90% | main-thread work P50/P90 1.7/19.2 (layout P90 0.1) | RenderThread P50/P90 79.5/164.0 ms | slow UI 21, slow draw 30
  burst f1-second-tab (40 frames): BOOK: not seen in 38 frames from t=1.2s (max 0.0% in 1482.png)
      t=0.0s book 0.8%  ← book   t=0.7s book 0.0%   t=1.5s book 0.0%   t=2.0s book 0.0%   t=2.3s book 0.0%   t=2.6s book 0.0%   t=2.9s book 0.0%   t=3.2s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=4.0s book 0.0%   t=4.3s book 0.0%   t=4.6s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.6s book 0.0%   t=5.9s book 0.0%   t=6.2s book 0.0%   t=6.5s book 0.0%   t=6.8s book 0.0%   t=7.0s book 0.0%   t=7.3s book 0.0%   t=7.6s book 0.0%   t=7.9s book 0.0%   t=8.1s book 0.0%   t=8.4s book 0.0%   t=8.6s book 0.0%   t=8.9s book 0.0%   t=9.2s book 0.0%   t=9.4s book 0.0%   t=9.7s book 0.0%   t=10.0s book 0.0%   t=10.3s book 0.0%   t=10.5s book 0.0%   t=10.8s book 0.0%   t=11.1s book 0.0%   t=11.4s book 0.0%   t=11.6s book 0.0%   t=11.9s book 0.0% 
CHECK F1-2 after the second opening: no empty state now; list shown
IDLE5 f1-second-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F2. Clean install, fast network, first opening by the TAB: the large book plays once and stays
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 f2-first-tab [new r1] valid: frames 30, janky 100.0% | total P50/P90/P95/P99 150/250/400/400 ms | GPU P50/P90 -/- | UI thread (last 30) P50/P90/P99 168.4/207.5/323.9 ms, >16.7 97%, >32 97% | main-thread work P50/P90 1.3/23.5 (layout P90 0.1) | RenderThread P50/P90 93.0/134.0 ms | slow UI 18, slow draw 30
  burst f2-first-tab (39 frames): BOOK: not seen in 37 frames from t=1.2s (max 0.5% in 2156.png)
      t=0.0s book 0.8%  ← book   t=0.9s book 0.0%   t=1.6s book 0.3%   t=2.2s book 0.5%   t=2.5s book 0.5%   t=2.8s book 0.5%   t=3.1s book 0.5%   t=3.4s book 0.5%   t=3.6s book 0.5%   t=3.9s book 0.5%   t=4.2s book 0.5%   t=4.5s book 0.5%   t=4.7s book 0.5%   t=5.0s book 0.5%   t=5.3s book 0.5%   t=5.6s book 0.5%   t=5.8s book 0.5%   t=6.1s book 0.5%   t=6.4s book 0.5%   t=6.7s book 0.5%   t=7.0s book 0.5%   t=7.2s book 0.5%   t=7.5s book 0.5%   t=7.8s book 0.5%   t=8.1s book 0.5%   t=8.4s book 0.5%   t=8.6s book 0.5%   t=8.9s book 0.5%   t=9.2s book 0.5%   t=9.5s book 0.5%   t=9.8s book 0.5%   t=10.0s book 0.5%   t=10.3s book 0.5%   t=10.6s book 0.5%   t=10.8s book 0.5%   t=11.1s book 0.5%   t=11.4s book 0.5%   t=11.7s book 0.5%   t=12.0s book 0.5% 
IDLE5 f2-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F2-2. Second opening (cold start straight into the catalogue) by the INTENT: no book, no „Не открихме книги“
G42 f2-second-intent [new r1] valid: frames 22, janky 100.0% | total P50/P90/P95/P99 200/500/550/850 ms | GPU P50/P90 -/- | UI thread (last 22) P50/P90/P99 181.5/414.8/873.2 ms, >16.7 100%, >32 100% | main-thread work P50/P90 8.9/149.4 (layout P90 8.6) | RenderThread P50/P90 80.0/130.8 ms | slow UI 18, slow draw 22
  burst f2-second-intent (36 frames): BOOK: not seen in 34 frames from t=1.2s (max 0.0% in 1531.png)
      t=0.0s book 0.0%   t=1.1s book 12.1%  ← book   t=1.5s book 0.0%   t=2.2s book 0.0%   t=2.7s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=3.9s book 0.0%   t=4.2s book 0.0%   t=4.5s book 0.0%   t=4.8s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.7s book 0.0%   t=6.0s book 0.0%   t=6.3s book 0.0%   t=6.6s book 0.0%   t=6.9s book 0.0%   t=7.2s book 0.0%   t=7.5s book 0.0%   t=7.8s book 0.0%   t=8.0s book 0.0%   t=8.3s book 0.0%   t=8.6s book 0.0%   t=8.9s book 0.0%   t=9.1s book 0.0%   t=9.4s book 0.0%   t=9.7s book 0.0%   t=9.9s book 0.0%   t=10.2s book 0.0%   t=10.5s book 0.0%   t=10.8s book 0.0%   t=11.1s book 0.0%   t=11.3s book 0.0%   t=11.6s book 0.0%   t=11.9s book 0.0% 
CHECK F2-2 after the second opening: no empty state now; list shown
IDLE5 f2-second-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F3. Clean install, fast network, first opening by the INTENT: the large book plays once and stays
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 f3-first-intent [new r1] valid: frames 30, janky 96.7% | total P50/P90/P95/P99 150/200/250/300 ms | GPU P50/P90 -/- | UI thread (last 29) P50/P90/P99 157.4/219.1/309.1 ms, >16.7 97%, >32 97% | main-thread work P50/P90 3.3/21.4 (layout P90 0.1) | RenderThread P50/P90 95.4/127.2 ms | slow UI 20, slow draw 28
  burst f3-first-intent (38 frames): BOOK: seen in 1/36 frames from t=1.2s, first t=1.4s, last t=1.4s; most in 1429.png (8.7%); last frame 0.5% at t=11.9s
      t=0.0s book 0.7%  ← book   t=0.7s book 0.0%   t=1.4s book 8.7%  ← book   t=2.1s book 0.3%   t=2.7s book 0.5%   t=3.0s book 0.5%   t=3.2s book 0.5%   t=3.5s book 0.5%   t=3.8s book 0.5%   t=4.1s book 0.5%   t=4.4s book 0.5%   t=4.6s book 0.5%   t=4.9s book 0.5%   t=5.2s book 0.5%   t=5.4s book 0.5%   t=5.7s book 0.5%   t=6.0s book 0.5%   t=6.3s book 0.5%   t=6.6s book 0.5%   t=6.8s book 0.5%   t=7.1s book 0.5%   t=7.4s book 0.5%   t=7.7s book 0.5%   t=8.0s book 0.5%   t=8.2s book 0.5%   t=8.5s book 0.5%   t=8.8s book 0.5%   t=9.1s book 0.5%   t=9.4s book 0.5%   t=9.7s book 0.5%   t=9.9s book 0.5%   t=10.2s book 0.5%   t=10.5s book 0.5%   t=10.8s book 0.5%   t=11.1s book 0.5%   t=11.4s book 0.5%   t=11.6s book 0.5%   t=11.9s book 0.5% 
IDLE5 f3-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F3-2. Second opening (cold start straight into the catalogue) by the TAB: no book, no „Не открихме книги“
G42 f3-second-tab [new r1] valid: frames 25, janky 100.0% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 25) P50/P90/P99 146.2/227.5/303.3 ms, >16.7 100%, >32 100% | main-thread work P50/P90 3.1/55.4 (layout P90 0.3) | RenderThread P50/P90 84.0/134.5 ms | slow UI 16, slow draw 24
  burst f3-second-tab (41 frames): BOOK: not seen in 38 frames from t=1.2s (max 0.0% in 1817.png)
      t=0.0s book 0.8%  ← book   t=0.8s book 0.0%   t=1.1s book 0.0%   t=1.8s book 0.0%   t=2.1s book 0.0%   t=2.4s book 0.0%   t=2.6s book 0.0%   t=2.9s book 0.0%   t=3.2s book 0.0%   t=3.5s book 0.0%   t=3.8s book 0.0%   t=4.0s book 0.0%   t=4.3s book 0.0%   t=4.6s book 0.0%   t=4.9s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.7s book 0.0%   t=6.0s book 0.0%   t=6.2s book 0.0%   t=6.5s book 0.0%   t=6.8s book 0.0%   t=7.1s book 0.0%   t=7.4s book 0.0%   t=7.6s book 0.0%   t=7.9s book 0.0%   t=8.2s book 0.0%   t=8.5s book 0.0%   t=8.7s book 0.0%   t=9.0s book 0.0%   t=9.3s book 0.0%   t=9.5s book 0.0%   t=9.8s book 0.0%   t=10.1s book 0.0%   t=10.3s book 0.0%   t=10.6s book 0.0%   t=10.9s book 0.0%   t=11.2s book 0.0%   t=11.4s book 0.0%   t=11.7s book 0.0% 
CHECK F3-2 after the second opening: no empty state now; list shown
IDLE5 f3-second-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F5. 1.2.63 (Bulgarian, catalogue used) → install -r the candidate: the book once at the first opening, then none
  install 1.2.63: Success
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
  1.2.63 catalogue: loaded
  update: Success
G42 f5-after-update [new r1] valid: frames 28, janky 96.4% | total P50/P90/P95/P99 200/250/300/350 ms | GPU P50/P90 -/- | UI thread (last 27) P50/P90/P99 181.7/224.1/281.4 ms, >16.7 96%, >32 96% | main-thread work P50/P90 1.5/26.2 (layout P90 0.1) | RenderThread P50/P90 108.8/139.8 ms | slow UI 16, slow draw 27
  burst f5-after-update (37 frames): BOOK: not seen in 35 frames from t=1.2s (max 0.5% in 2030.png)
      t=0.0s book 11.2%  ← book   t=0.9s book 0.0%   t=1.4s book 0.3%   t=2.0s book 0.5%   t=2.6s book 0.5%   t=2.9s book 0.5%   t=3.2s book 0.5%   t=3.5s book 0.5%   t=3.7s book 0.5%   t=4.0s book 0.5%   t=4.3s book 0.5%   t=4.6s book 0.5%   t=4.9s book 0.5%   t=5.2s book 0.5%   t=5.5s book 0.5%   t=5.8s book 0.5%   t=6.0s book 0.5%   t=6.3s book 0.5%   t=6.6s book 0.5%   t=6.9s book 0.5%   t=7.2s book 0.5%   t=7.5s book 0.5%   t=7.8s book 0.5%   t=8.1s book 0.5%   t=8.3s book 0.5%   t=8.6s book 0.5%   t=8.9s book 0.5%   t=9.2s book 0.5%   t=9.5s book 0.5%   t=9.8s book 0.5%   t=10.1s book 0.5%   t=10.4s book 0.5%   t=10.7s book 0.5%   t=11.0s book 0.5%   t=11.2s book 0.5%   t=11.6s book 0.5%   t=11.8s book 0.5% 
IDLE5 f5-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
G42 f5-after-update-second [new r1] valid: frames 23, janky 100.0% | total P50/P90/P95/P99 150/550/800/950 ms | GPU P50/P90 -/- | UI thread (last 23) P50/P90/P99 168.0/502.8/969.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 6.9/152.4 (layout P90 24.5) | RenderThread P50/P90 83.7/211.1 ms | slow UI 18, slow draw 23
  burst f5-after-update-second (29 frames): BOOK: seen in 1/27 frames from t=1.2s, first t=1.4s, last t=1.4s; most in 1428.png (12.1%); last frame 0.0% at t=9.8s
      t=0.0s book 0.0%   t=0.9s book 12.1%  ← book   t=1.4s book 12.1%  ← book   t=1.9s book 0.0%   t=2.4s book 0.0%   t=3.1s book 0.0%   t=3.6s book 0.0%   t=3.9s book 0.0%   t=4.2s book 0.0%   t=4.4s book 0.0%   t=4.7s book 0.0%   t=5.0s book 0.0%   t=5.3s book 0.0%   t=5.6s book 0.0%   t=5.8s book 0.0%   t=6.1s book 0.0%   t=6.4s book 0.0%   t=6.7s book 0.0%   t=7.0s book 0.0%   t=7.3s book 0.0%   t=7.5s book 0.0%   t=7.8s book 0.0%   t=8.1s book 0.0%   t=8.4s book 0.0%   t=8.7s book 0.0%   t=8.9s book 0.0%   t=9.2s book 0.0%   t=9.5s book 0.0%   t=9.8s book 0.0% 
IDLE5 f5-end-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4f_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4f_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 32 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: няма | Първи старт след обновяването | Първи кадър 1316 мс, пълно показване 1778 мс | Студен старт · 1 | Първи кадър: медиана 1154 мс, последен 1154 мс | Пълно показване: медиана 1338 мс, последно 1338 мс | Преди това · Верс
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1316 мс, пълно показване 1778 мс" text="Студен старт · 1" text="Първи кадър: медиана 1154 мс, последен 1154 мс" text="Пълно по
APP W/E lines (pids ['5281', '6896', '7628', '8258', '8786', '9365', '9998', '10241', '10806']): 42 in 8 groups
      11  E/eglCodecCommon: glUtilsParamSize: unknow param #
       9  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       9  E/ResourceType: Style contains key with bad entry: #
       9  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#-#c#-#ab#-a#f-#ed#db#a, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#af#-#e#-#-#e-#cf#d#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#af#-#fc#-#a#b-a#ef-#c#b#e, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#ff#c#-#e#-#dbd-bacd-#c#b#a#, generation=#)
contact sheets: 33 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5281', '6896', '7628', '8258', '8786', '9365', '9998', '10241', '10806']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=44 total=152
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## v4f_36x

```
part v4f_36x; APK: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.64 386db37 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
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
  network full: OK / OK
## F1. Clean install, fast network, first opening by the TAB: the large book plays once and stays
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 f1-first-tab [new r1] valid: frames 15, janky 100.0% | total P50/P90/P95/P99 700/1400/1550/1550 ms | GPU P50/P90 4950/4950 | UI thread (last 13) P50/P90/P99 581.2/1018.8/1023.3 ms, >16.7 69%, >32 69% | main-thread work P50/P90 6.1/569.6 (layout P90 0.0) | RenderThread P50/P90 419.4/687.6 ms | slow UI 12, slow draw 15
  burst f1-first-tab (11 frames): BOOK: not seen in 10 frames from t=1.2s (max 0.6% in 4209.png)
      t=0.0s book 6.4%  ← book   t=2.6s book 0.0%   t=4.2s book 0.6%   t=5.4s book 0.6%   t=6.5s book 0.6%   t=7.3s book 0.6%   t=8.2s book 0.6%   t=9.1s book 0.6%   t=9.8s book 0.6%   t=10.5s book 0.6%   t=11.4s book 0.6% 
IDLE5 f1-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F4. The reader's own search while the book shows: results without the book; cleared: the list without the book; no hits: the empty state
  search field [346 383]
CHECK F4 search „66“: text="66" content-desc="Изчисти" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" text="Заглавие" text="Автор" 
CHECK F4 cleared: text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="Всичко" text="Заглавие" text="Автор" 
CHECK F4 no hits: „Не открихме книги по това търсене“ shown — PASS
## F1-2. Second opening (cold start straight into the catalogue) by the TAB: no book, no „Не открихме книги“
G42 f1-second-tab [new r1] valid: frames 28, janky 100.0% | total P50/P90/P95/P99 500/900/1150/1450 ms | GPU P50/P90 4950/4950 | UI thread (last 26) P50/P90/P99 382.1/749.6/1333.1 ms, >16.7 77%, >32 77% | main-thread work P50/P90 8.5/97.1 (layout P90 0.0) | RenderThread P50/P90 300.2/463.4 ms | slow UI 23, slow draw 28
  burst f1-second-tab (18 frames): BOOK: not seen in 17 frames from t=1.2s (max 0.0% in 2105.png)
      t=0.0s book 6.2%  ← book   t=2.1s book 0.0%   t=3.5s book 0.0%   t=4.6s book 0.0%   t=5.8s book 0.0%   t=6.5s book 0.0%   t=6.9s book 0.0%   t=7.4s book 0.0%   t=7.8s book 0.0%   t=8.3s book 0.0%   t=8.7s book 0.0%   t=9.1s book 0.0%   t=9.6s book 0.0%   t=10.0s book 0.0%   t=10.5s book 0.0%   t=10.9s book 0.0%   t=11.3s book 0.0%   t=11.8s book 0.0% 
CHECK F1-2 after the second opening: no empty state now; list shown
IDLE5 f1-second-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F2. Clean install, fast network, first opening by the TAB: the large book plays once and stays
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 f2-first-tab [new r1] valid: frames 16, janky 100.0% | total P50/P90/P95/P99 650/800/950/950 ms | GPU P50/P90 4950/4950 | UI thread (last 14) P50/P90/P99 469.8/769.4/825.8 ms, >16.7 79%, >32 79% | main-thread work P50/P90 4.2/131.1 (layout P90 0.0) | RenderThread P50/P90 320.0/453.1 ms | slow UI 12, slow draw 16
  burst f2-first-tab (22 frames): BOOK: not seen in 21 frames from t=1.2s (max 0.3% in 3835.png)
      t=0.0s book 6.2%  ← book   t=1.4s book 0.0%   t=2.5s book 0.1%   t=3.8s book 0.3%   t=4.2s book 0.3%   t=4.7s book 0.3%   t=5.1s book 0.3%   t=5.5s book 0.3%   t=6.0s book 0.3%   t=6.4s book 0.3%   t=6.8s book 0.3%   t=7.2s book 0.3%   t=7.6s book 0.3%   t=8.0s book 0.3%   t=8.4s book 0.3%   t=8.9s book 0.3%   t=9.3s book 0.3%   t=9.8s book 0.3%   t=10.3s book 0.3%   t=10.7s book 0.3%   t=11.1s book 0.3%   t=11.6s book 0.3% 
IDLE5 f2-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F2-2. Second opening (cold start straight into the catalogue) by the INTENT: no book, no „Не открихме книги“
G42 f2-second-intent [new r1] valid: frames 21, janky 100.0% | total P50/P90/P95/P99 600/800/1250/1600 ms | GPU P50/P90 4950/4950 | UI thread (last 21) P50/P90/P99 552.3/816.5/1098.4 ms, >16.7 100%, >32 100% | main-thread work P50/P90 19.9/218.8 (layout P90 16.2) | RenderThread P50/P90 346.3/513.5 ms | slow UI 19, slow draw 21
  burst f2-second-intent (9 frames): BOOK: seen in 1/8 frames from t=1.2s, first t=5.1s, last t=5.1s; most in 5137.png (12.1%); last frame 0.0% at t=11.9s
      t=0.0s book 0.0%   t=5.1s book 12.1%  ← book   t=6.8s book 0.0%   t=8.2s book 0.0%   t=9.3s book 0.0%   t=10.5s book 0.0%   t=11.0s book 0.0%   t=11.5s book 0.0%   t=11.9s book 0.0% 
CHECK F2-2 after the second opening: no empty state now; list shown
IDLE5 f2-second-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F3. Clean install, fast network, first opening by the INTENT: the large book plays once and stays
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 f3-first-intent [new r1] valid: frames 21, janky 100.0% | total P50/P90/P95/P99 550/700/700/700 ms | GPU P50/P90 4950/4950 | UI thread (last 20) P50/P90/P99 406.6/533.2/592.5 ms, >16.7 100%, >32 100% | main-thread work P50/P90 9.5/69.6 (layout P90 0.0) | RenderThread P50/P90 336.3/422.9 ms | slow UI 18, slow draw 21
  burst f3-first-intent (22 frames): BOOK: not seen in 21 frames from t=1.2s (max 0.3% in 3844.png)
      t=0.0s book 10.9%  ← book   t=1.8s book 0.0%   t=2.7s book 0.1%   t=3.8s book 0.3%   t=4.3s book 0.3%   t=4.7s book 0.3%   t=5.1s book 0.3%   t=5.5s book 0.3%   t=5.9s book 0.3%   t=6.4s book 0.3%   t=6.8s book 0.3%   t=7.3s book 0.3%   t=7.7s book 0.3%   t=8.1s book 0.3%   t=8.5s book 0.3%   t=9.0s book 0.3%   t=9.4s book 0.3%   t=9.8s book 0.3%   t=10.3s book 0.3%   t=10.7s book 0.3%   t=11.1s book 0.3%   t=11.6s book 0.3% 
IDLE5 f3-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F3-2. Second opening (cold start straight into the catalogue) by the TAB: no book, no „Не открихме книги“
G42 f3-second-tab [new r1] valid: frames 25, janky 100.0% | total P50/P90/P95/P99 500/700/750/850 ms | GPU P50/P90 4950/4950 | UI thread (last 24) P50/P90/P99 366.4/665.1/782.8 ms, >16.7 88%, >32 88% | main-thread work P50/P90 14.9/121.1 (layout P90 0.0) | RenderThread P50/P90 303.3/437.9 ms | slow UI 21, slow draw 25
  burst f3-second-tab (21 frames): BOOK: not seen in 20 frames from t=1.2s (max 0.0% in 2086.png)
      t=0.0s book 10.9%  ← book   t=2.1s book 0.0%   t=3.1s book 0.0%   t=4.3s book 0.0%   t=4.9s book 0.0%   t=5.3s book 0.0%   t=5.7s book 0.0%   t=6.2s book 0.0%   t=6.6s book 0.0%   t=7.0s book 0.0%   t=7.5s book 0.0%   t=7.9s book 0.0%   t=8.3s book 0.0%   t=8.7s book 0.0%   t=9.2s book 0.0%   t=9.6s book 0.0%   t=10.0s book 0.0%   t=10.5s book 0.0%   t=10.9s book 0.0%   t=11.3s book 0.0%   t=11.8s book 0.0% 
CHECK F3-2 after the second opening: no empty state now; list shown
IDLE5 f3-second-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## F5. 1.2.63 (Bulgarian, catalogue used) → install -r the candidate: the book once at the first opening, then none
  install 1.2.63: Success
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
  1.2.63 catalogue: loaded
  update: Success
G42 f5-after-update [new r1] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 450/700/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 395.0/486.1/620.1 ms, >16.7 88%, >32 82% | main-thread work P50/P90 11.6/104.9 (layout P90 0.1) | RenderThread P50/P90 284.1/430.5 ms | slow UI 14, slow draw 17
  burst f5-after-update (23 frames): BOOK: not seen in 22 frames from t=1.2s (max 0.3% in 2834.png)
      t=0.0s book 6.2%  ← book   t=1.7s book 0.1%   t=2.8s book 0.3%   t=3.9s book 0.3%   t=4.3s book 0.3%   t=4.7s book 0.3%   t=5.1s book 0.3%   t=5.5s book 0.3%   t=5.9s book 0.3%   t=6.3s book 0.3%   t=6.7s book 0.3%   t=7.2s book 0.3%   t=7.6s book 0.3%   t=8.0s book 0.3%   t=8.4s book 0.3%   t=8.9s book 0.3%   t=9.3s book 0.3%   t=9.7s book 0.3%   t=10.1s book 0.3%   t=10.5s book 0.3%   t=11.0s book 0.3%   t=11.5s book 0.3%   t=11.9s book 0.3% 
IDLE5 f5-book-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
G42 f5-after-update-second [new r1] valid: frames 17, janky 100.0% | total P50/P90/P95/P99 800/1200/1700/1700 ms | GPU P50/P90 4950/4950 | UI thread (last 17) P50/P90/P99 659.9/818.1/1428.0 ms, >16.7 100%, >32 100% | main-thread work P50/P90 34.1/188.2 (layout P90 15.1) | RenderThread P50/P90 489.5/650.3 ms | slow UI 17, slow draw 17
  burst f5-after-update-second (4 frames): BOOK: seen in 1/3 frames from t=1.2s, first t=5.7s, last t=5.7s; most in 5744.png (12.1%); last frame 0.0% at t=9.6s
      t=0.0s book 0.0%   t=5.7s book 12.1%  ← book   t=7.7s book 0.0%   t=9.6s book 0.0% 
IDLE5 f5-end-idle: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4f_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=1; FATAL lines 0, ANR lines 2, app process deaths 0
W30C v4f_36x app FATAL blocks: 0; ANR of the app: 0
12-28 00:17:01.160   639  2330 E ActivityManager: ANR in com.google.android.gms.persistent
12-28 00:17:01.160   639  2330 E ActivityManager: PID: 1376
12-28 00:17:01.160   639  2330 E ActivityManager: Reason: Broadcast of Intent { act=android.safetycenter.action.REFRESH_SAFETY_SOURCES flg=0x10000010 xflg=0x4 pkg=com.google.android.gms cmp=com.google.android.gms/.chimera.GmsIntentOperation
--
12-28 00:18:02.377   639  4079 E ActivityManager: ANR in com.google.android.gms.persistent
12-28 00:18:02.377   639  4079 E ActivityManager: PID: 2735
12-28 00:18:02.377   639  4079 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
contact sheets: 19 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: чака | Първи старт след обновяването | Първи кадър 4372 мс, пълно показване 5312 мс | Студен старт · 1 | Първи кадър: медиана 4467 мс, последен 4467 мс | Пълно показване: медиана 4863 мс, последно 4863 мс | Преди това · Верс
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 4372 мс, пълно показване 5312 мс" text="Студен старт · 1" text="Първи кадър: медиана 4467 мс, последен 4467 мс" text="Пълно по
APP W/E lines (pids ['4064', '5894', '6825', '7342', '7676', '8119', '8585', '8869', '9341']): 552 in 42 groups
     149  W/Codec2Client: query -- param skipped: index = #.
     111  W/ColorUtils: expected specified color aspects (#:#:#:#)
      48  W/HWUI: Image decoding logging dropped!
      38  E/MediaCodec: Media Quality Service not found.
      38  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      38  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       9  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       9  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       9  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       9  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       9  W/HWUI: Unknown dataspace #
       9  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@b#ec#
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       3  W/yavorec.app.dev: Missing inline cache for java.lang.Object ta#.t(java.lang.Object)
       3  W/InputMethodManager: Timeout waiting for IME to handle input event after # ms: com.google.android.inputmethod.latin/com.android.inp
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       3  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=tr#@ed#
       2  W/yavorec.app.dev: Long monitor contention with owner nr# Dispatcher (#) at void h#.flush()(r#-map-id-f#d#bfb#e#f#eabd#f#f#ca#cf#
       2  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.view.ImeBackAnimationController@b#b#b#c
       2  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at android.content.SharedPreferences android
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#-#d#c-#c-b#-f#c#e#c#d#e, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@#bd#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ec#a#-bc#-#aa-bf#d-#fab#, generation=#)
contact sheets: 20 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4064', '5894', '6825', '7342', '7676', '8119', '8585', '8869', '9341']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 59
   skipped-frames events=59 max=209 total=2903
== Davey: 196
   davey events=196 max=4493ms median=886ms
== NativeLink: 7
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

