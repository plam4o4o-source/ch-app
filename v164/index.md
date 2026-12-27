# 1.2.64 5bfa4c72 (wave44/integ) against 1.2.63 (7219eb2b) on a weak emulator: functional pass and performance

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

debug/w30-check (runs in runs.txt, latest 52182916649 @ 1a55cb9). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| p4f_28 | incomplete; part=p4f_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=cancelled |
| p4f_36x | COMPLETE; part=p4f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| v4a_26 | COMPLETE; part=v4a_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| v4a_36x | COMPLETE; part=v4a_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
devRelease 1.2.63 7219eb2 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002300; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE)
devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE)
app-rel-base.apk 6250944 bytes
app-rel-new.apk 6252838 bytes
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
G42 catload-large [new r1] valid: frames 310, janky 99.3% | total P50/P90/P95/P99 150/300/350/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 176.2/206.8/282.4 ms, >16.7 100%, >32 99% | main-thread work P50/P90 0.7/2.2 (layout P90 0.1) | RenderThread P50/P90 110.4/161.1 ms | slow UI 157, slow draw 295
  burst catload-large-r1 (24 frames): BOOK: not seen in 23 frames from t=1.2s (max 0.3% in 2856.png)
      t=0.0s book 0.1%   t=2.9s book 0.3%   t=4.5s book 0.3%   t=6.3s book 0.3%   t=7.6s book 0.3%   t=8.8s book 0.3%   t=10.2s book 0.3%   t=11.8s book 0.3%   t=13.6s book 0.3%   t=15.2s book 0.3%   t=16.4s book 0.3%   t=17.5s book 0.3%   t=18.4s book 0.3%   t=19.3s book 0.3%   t=20.4s book 0.3%   t=21.4s book 0.3%   t=22.2s book 0.3%   t=23.3s book 0.3%   t=24.4s book 0.3%   t=25.3s book 0.3%   t=26.3s book 0.3%   t=27.3s book 0.3%   t=28.2s book 0.3%   t=29.0s book 0.3% 
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 catload-small [new r1] valid: frames 290, janky 100.0% | total P50/P90/P95/P99 150/300/350/600 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 177.8/215.2/262.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.9/3.1 (layout P90 0.1) | RenderThread P50/P90 107.1/160.5 ms | slow UI 173, slow draw 283
  burst catload-small-r1 (28 frames): BOOK: seen in 1/27 frames from t=1.2s, first t=2.1s, last t=2.1s; most in 2076.png (8.5%); last frame 0.0% at t=30.0s
      t=0.0s book 0.0%   t=2.1s book 8.5%  ← book   t=2.8s book 0.0%   t=5.2s book 0.0%   t=6.4s book 0.0%   t=7.5s book 0.0%   t=8.5s book 0.0%   t=10.0s book 0.0%   t=11.1s book 0.0%   t=12.3s book 0.0%   t=13.4s book 0.0%   t=14.5s book 0.0%   t=15.5s book 0.0%   t=16.4s book 0.0%   t=17.5s book 0.0%   t=18.5s book 0.0%   t=19.7s book 0.0%   t=20.5s book 0.0%   t=21.3s book 0.0%   t=22.4s book 0.0%   t=23.2s book 0.0%   t=24.2s book 0.0%   t=25.2s book 0.0%   t=26.1s book 0.0%   t=26.9s book 0.0%   t=27.9s book 0.0%   t=29.0s book 0.0%   t=30.0s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r2] valid: frames 318, janky 100.0% | total P50/P90/P95/P99 150/300/300/350 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 175.9/203.6/273.4 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.7/2.6 (layout P90 0.1) | RenderThread P50/P90 109.5/163.9 ms | slow UI 145, slow draw 311
  burst catload-large-r2 (31 frames): BOOK: seen in 1/30 frames from t=1.2s, first t=1.7s, last t=1.7s; most in 1746.png (8.6%); last frame 0.3% at t=29.9s
      t=0.0s book 0.1%   t=1.7s book 8.6%  ← book   t=2.6s book 0.3%   t=3.4s book 0.3%   t=4.3s book 0.3%   t=5.3s book 0.3%   t=6.3s book 0.3%   t=7.4s book 0.3%   t=8.3s book 0.3%   t=9.1s book 0.3%   t=10.4s book 0.3%   t=11.6s book 0.3%   t=12.8s book 0.3%   t=13.9s book 0.3%   t=14.8s book 0.3%   t=15.7s book 0.3%   t=16.7s book 0.3%   t=17.6s book 0.3%   t=18.6s book 0.3%   t=19.4s book 0.3%   t=20.3s book 0.3%   t=21.3s book 0.3%   t=22.2s book 0.3%   t=23.2s book 0.3%   t=24.2s book 0.3%   t=25.2s book 0.3%   t=25.9s book 0.3%   t=26.9s book 0.3%   t=27.9s book 0.3%   t=29.0s book 0.3%   t=29.9s book 0.3% 
CRASHES: 0 block(s)  → crashes.txt
```

## p4f_36x

```
part p4f_36x; APK: devRelease 1.2.64 5bfa4c7 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w38-devstamp.py --member: member demo + the demo reader of the dev flavour, no FLAG_SECURE) size 6252838 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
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
## F — new alone: the catalogue first load (slow network), 3 × large (pm clear) and 3 × small (catalogue cache cleared)
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r1] valid: frames 22, janky 100.0% | total P50/P90/P95/P99 600/800/850/850 ms | GPU P50/P90 4950/4950 | UI thread (last 21) P50/P90/P99 406.1/595.3/778.5 ms, >16.7 100%, >32 100% | main-thread work P50/P90 19.1/118.1 (layout P90 0.1) | RenderThread P50/P90 309.8/520.2 ms | slow UI 19, slow draw 22
  burst catload-large-r1 (39 frames): BOOK: not seen in 38 frames from t=1.2s (max 0.0% in 2399.png)
      t=0.0s book 10.7%  ← book   t=2.4s book 0.0%   t=4.2s book 0.0%   t=5.1s book 0.0%   t=5.8s book 0.0%   t=6.6s book 0.0%   t=7.3s book 0.0%   t=7.9s book 0.0%   t=8.4s book 0.0%   t=9.1s book 0.0%   t=9.8s book 0.0%   t=10.4s book 0.0%   t=11.0s book 0.0%   t=11.6s book 0.0%   t=12.1s book 0.0%   t=12.7s book 0.0%   t=13.4s book 0.0%   t=14.2s book 0.0%   t=15.1s book 0.0%   t=16.3s book 0.0%   t=17.2s book 0.0%   t=18.2s book 0.0%   t=19.4s book 0.0%   t=20.4s book 0.0%   t=20.9s book 0.0%   t=21.5s book 0.0%   t=22.1s book 0.0%   t=23.1s book 0.0%   t=24.0s book 0.0%   t=24.8s book 0.0%   t=25.3s book 0.0%   t=25.8s book 0.0%   t=26.5s book 0.0%   t=27.1s book 0.0%   t=27.6s book 0.0%   t=28.2s book 0.0%   t=28.7s book 0.0%   t=29.3s book 0.0%   t=29.9s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [new r1] valid: frames 78, janky 100.0% | total P50/P90/P95/P99 500/750/1050/1500 ms | GPU P50/P90 4950/4950 | UI thread (last 78) P50/P90/P99 391.3/597.2/943.8 ms, >16.7 100%, >32 100% | main-thread work P50/P90 4.8/27.9 (layout P90 0.1) | RenderThread P50/P90 306.7/465.6 ms | slow UI 66, slow draw 78
  burst catload-small-r1 (29 frames): BOOK: seen in 3/28 frames from t=1.2s, first t=3.3s, last t=8.2s; most in 3296.png (8.5%); last frame 0.0% at t=29.8s
      t=0.0s book 0.0%   t=3.3s book 8.5%  ← book   t=4.1s book 8.5%  ← book   t=6.8s book 0.0%   t=8.2s book 7.0%  ← book   t=9.9s book 0.2%   t=11.9s book 0.2%   t=13.8s book 0.2%   t=16.0s book 0.2%   t=18.0s book 0.2%   t=19.9s book 0.0%   t=21.3s book 0.0%   t=22.9s book 0.0%   t=23.4s book 0.0%   t=23.8s book 0.0%   t=24.3s book 0.0%   t=24.7s book 0.0%   t=25.1s book 0.0%   t=25.6s book 0.0%   t=26.0s book 0.0%   t=26.4s book 0.0%   t=26.8s book 0.0%   t=27.3s book 0.0%   t=27.7s book 0.0%   t=28.1s book 0.0%   t=28.6s book 0.0%   t=29.0s book 0.0%   t=29.4s book 0.0%   t=29.8s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r2] valid: frames 22, janky 100.0% | total P50/P90/P95/P99 450/600/650/900 ms | GPU P50/P90 4950/4950 | UI thread (last 21) P50/P90/P99 343.7/498.8/541.6 ms, >16.7 95%, >32 95% | main-thread work P50/P90 7.2/137.2 (layout P90 0.1) | RenderThread P50/P90 266.5/387.9 ms | slow UI 17, slow draw 22
  burst catload-large-r2 (64 frames): BOOK: not seen in 63 frames from t=1.2s (max 0.0% in 1493.png)
      t=0.0s book 0.5%   t=1.5s book 0.0%   t=2.4s book 0.0%   t=3.4s book 0.0%   t=4.0s book 0.0%   t=4.4s book 0.0%   t=4.8s book 0.0%   t=5.3s book 0.0%   t=5.7s book 0.0%   t=6.1s book 0.0%   t=6.5s book 0.0%   t=7.0s book 0.0%   t=7.4s book 0.0%   t=7.8s book 0.0%   t=8.2s book 0.0%   t=8.7s book 0.0%   t=9.1s book 0.0%   t=9.5s book 0.0%   t=10.0s book 0.0%   t=10.4s book 0.0%   t=10.8s book 0.0%   t=11.2s book 0.0%   t=11.7s book 0.0%   t=12.1s book 0.0%   t=12.5s book 0.0%   t=13.0s book 0.0%   t=13.5s book 0.0%   t=13.9s book 0.0%   t=14.5s book 0.0%   t=14.9s book 0.0%   t=15.3s book 0.0%   t=15.8s book 0.0%   t=16.2s book 0.0%   t=16.6s book 0.0%   t=17.0s book 0.0%   t=17.4s book 0.0%   t=17.8s book 0.0%   t=18.3s book 0.0%   t=18.7s book 0.0%   t=19.1s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [new r2] valid: frames 66, janky 98.5% | total P50/P90/P95/P99 450/650/750/1050 ms | GPU P50/P90 4950/4950 | UI thread (last 66) P50/P90/P99 374.0/466.0/1032.9 ms, >16.7 100%, >32 100% | main-thread work P50/P90 3.0/44.3 (layout P90 0.1) | RenderThread P50/P90 282.7/367.3 ms | slow UI 54, slow draw 65
  burst catload-small-r2 (37 frames): BOOK: seen in 1/36 frames from t=1.2s, first t=4.7s, last t=4.7s; most in 4744.png (8.5%); last frame 0.0% at t=30.0s
      t=0.0s book 0.0%   t=4.7s book 8.5%  ← book   t=6.6s book 0.0%   t=7.8s book 0.1%   t=9.3s book 0.2%   t=11.3s book 0.2%   t=13.0s book 0.2%   t=15.2s book 0.0%   t=16.4s book 0.0%   t=18.1s book 0.0%   t=18.6s book 0.0%   t=19.2s book 0.0%   t=19.7s book 0.0%   t=20.1s book 0.0%   t=20.5s book 0.0%   t=20.9s book 0.0%   t=21.4s book 0.0%   t=21.8s book 0.0%   t=22.2s book 0.0%   t=22.7s book 0.0%   t=23.1s book 0.0%   t=23.6s book 0.0%   t=24.0s book 0.0%   t=24.4s book 0.0%   t=24.9s book 0.0%   t=25.3s book 0.0%   t=25.7s book 0.0%   t=26.1s book 0.0%   t=26.6s book 0.0%   t=27.0s book 0.0%   t=27.4s book 0.0%   t=27.8s book 0.0%   t=28.3s book 0.0%   t=28.7s book 0.0%   t=29.1s book 0.0%   t=29.5s book 0.0%   t=30.0s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [new r3] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 400/750/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 300.5/536.5/565.9 ms, >16.7 89%, >32 89% | main-thread work P50/P90 8.8/151.3 (layout P90 0.1) | RenderThread P50/P90 261.4/440.1 ms | slow UI 13, slow draw 20
  burst catload-large-r3 (65 frames): BOOK: not seen in 64 frames from t=1.2s (max 0.0% in 1517.png)
      t=0.0s book 0.5%   t=1.5s book 0.0%   t=2.9s book 0.0%   t=3.7s book 0.0%   t=4.1s book 0.0%   t=4.6s book 0.0%   t=5.0s book 0.0%   t=5.4s book 0.0%   t=5.9s book 0.0%   t=6.3s book 0.0%   t=6.7s book 0.0%   t=7.2s book 0.0%   t=7.6s book 0.0%   t=8.0s book 0.0%   t=8.4s book 0.0%   t=8.9s book 0.0%   t=9.3s book 0.0%   t=9.7s book 0.0%   t=10.1s book 0.0%   t=10.6s book 0.0%   t=11.0s book 0.0%   t=11.6s book 0.0%   t=12.1s book 0.0%   t=12.5s book 0.0%   t=13.0s book 0.0%   t=13.4s book 0.0%   t=13.8s book 0.0%   t=14.2s book 0.0%   t=14.6s book 0.0%   t=15.0s book 0.0%   t=15.5s book 0.0%   t=15.9s book 0.0%   t=16.3s book 0.0%   t=16.7s book 0.0%   t=17.2s book 0.0%   t=17.6s book 0.0%   t=18.0s book 0.0%   t=18.4s book 0.0%   t=18.8s book 0.0%   t=19.2s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [new r3] valid: frames 60, janky 100.0% | total P50/P90/P95/P99 450/650/850/1250 ms | GPU P50/P90 4950/4950 | UI thread (last 60) P50/P90/P99 372.2/550.5/856.0 ms, >16.7 100%, >32 100% | main-thread work P50/P90 3.9/71.4 (layout P90 0.1) | RenderThread P50/P90 289.8/357.3 ms | slow UI 46, slow draw 60
  burst catload-small-r3 (41 frames): BOOK: seen in 1/40 frames from t=1.2s, first t=4.4s, last t=4.4s; most in 4379.png (8.5%); last frame 0.0% at t=29.8s
      t=0.0s book 0.0%   t=4.4s book 8.5%  ← book   t=6.0s book 0.0%   t=7.5s book 0.3%   t=9.4s book 0.2%   t=11.5s book 0.2%   t=12.9s book 0.2%   t=14.2s book 0.0%   t=15.4s book 0.0%   t=16.6s book 0.0%   t=17.1s book 0.0%   t=17.5s book 0.0%   t=17.9s book 0.0%   t=18.3s book 0.0%   t=18.8s book 0.0%   t=19.2s book 0.0%   t=19.6s book 0.0%   t=20.0s book 0.0%   t=20.4s book 0.0%   t=20.9s book 0.0%   t=21.3s book 0.0%   t=21.8s book 0.0%   t=22.3s book 0.0%   t=22.7s book 0.0%   t=23.1s book 0.0%   t=23.6s book 0.0%   t=24.0s book 0.0%   t=24.4s book 0.0%   t=24.8s book 0.0%   t=25.2s book 0.0%   t=25.6s book 0.0%   t=26.0s book 0.0%   t=26.5s book 0.0%   t=26.9s book 0.0%   t=27.3s book 0.0%   t=27.7s book 0.0%   t=28.1s book 0.0%   t=28.5s book 0.0%   t=28.9s book 0.0%   t=29.3s book 0.0% 
  network full: OK / OK
## F — base alone: the catalogue first load (slow network), 3 × large (pm clear) and 3 × small (catalogue cache cleared)
INSTALL base alone: Success 6250944 bytes; 1 chyavorec package(s) on the device
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r1] valid: frames 20, janky 100.0% | total P50/P90/P95/P99 350/600/800/800 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 258.5/432.2/541.3 ms, >16.7 89%, >32 89% | main-thread work P50/P90 8.1/60.1 (layout P90 0.1) | RenderThread P50/P90 270.3/359.9 ms | slow UI 13, slow draw 20
  burst catload-large-r1 (66 frames): BOOK: not seen in 103 frames from t=1.2s (max 0.0% in 1294.png)
      t=0.0s book 0.5%   t=0.0s book 10.7%  ← book   t=1.3s book 0.0%   t=2.1s book 0.0%   t=2.4s book 0.0%   t=3.2s book 0.0%   t=3.7s book 0.0%   t=4.1s book 0.0%   t=4.2s book 0.0%   t=4.5s book 0.0%   t=5.0s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.8s book 0.0%   t=5.8s book 0.0%   t=6.2s book 0.0%   t=6.6s book 0.0%   t=6.7s book 0.0%   t=7.1s book 0.0%   t=7.3s book 0.0%   t=7.5s book 0.0%   t=7.9s book 0.0%   t=7.9s book 0.0%   t=8.3s book 0.0%   t=8.4s book 0.0%   t=8.7s book 0.0%   t=9.1s book 0.0%   t=9.2s book 0.0%   t=9.6s book 0.0%   t=9.8s book 0.0%   t=10.0s book 0.0%   t=10.4s book 0.0%   t=10.5s book 0.0%   t=11.0s book 0.0%   t=11.0s book 0.0%   t=11.4s book 0.0%   t=11.6s book 0.0%   t=11.8s book 0.0%   t=12.1s book 0.0%   t=12.3s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [base r1] valid: frames 50, janky 98.0% | total P50/P90/P95/P99 450/750/950/1500 ms | GPU P50/P90 4950/4950 | UI thread (last 50) P50/P90/P99 347.7/675.1/1001.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 4.4/66.8 (layout P90 0.2) | RenderThread P50/P90 264.1/395.4 ms | slow UI 42, slow draw 49
  burst catload-small-r1 (46 frames): BOOK: seen in 5/73 frames from t=1.2s, first t=2.6s, last t=8.2s; most in 2589.png (8.5%); last frame 0.0% at t=29.9s
      t=0.0s book 11.2%  ← book   t=0.0s book 0.0%   t=2.6s book 8.5%  ← book   t=3.3s book 8.5%  ← book   t=3.7s book 8.5%  ← book   t=4.1s book 8.5%  ← book   t=5.7s book 0.0%   t=6.8s book 0.0%   t=7.9s book 0.0%   t=8.2s book 7.0%  ← book   t=9.9s book 0.0%   t=9.9s book 0.2%   t=11.7s book 0.0%   t=11.9s book 0.2%   t=12.5s book 0.0%   t=13.8s book 0.2%   t=14.0s book 0.0%   t=14.5s book 0.0%   t=14.9s book 0.0%   t=15.4s book 0.0%   t=15.8s book 0.0%   t=16.0s book 0.2%   t=16.2s book 0.0%   t=16.6s book 0.0%   t=17.1s book 0.0%   t=17.5s book 0.0%   t=17.9s book 0.0%   t=18.0s book 0.2%   t=18.3s book 0.0%   t=18.7s book 0.0%   t=19.2s book 0.0%   t=19.7s book 0.0%   t=19.9s book 0.0%   t=20.1s book 0.0%   t=20.5s book 0.0%   t=21.0s book 0.0%   t=21.3s book 0.0%   t=21.4s book 0.0%   t=21.8s book 0.0%   t=22.2s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r2] valid: frames 22, janky 100.0% | total P50/P90/P95/P99 400/600/650/700 ms | GPU P50/P90 4950/4950 | UI thread (last 21) P50/P90/P99 312.1/441.7/516.2 ms, >16.7 95%, >32 95% | main-thread work P50/P90 7.3/106.4 (layout P90 1.6) | RenderThread P50/P90 244.9/362.8 ms | slow UI 19, slow draw 22
  burst catload-large-r2 (65 frames): BOOK: not seen in 127 frames from t=1.2s (max 0.0% in 1493.png)
      t=0.0s book 0.6%  ← book   t=0.0s book 0.5%   t=1.5s book 0.0%   t=1.6s book 0.0%   t=2.4s book 0.0%   t=2.6s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=4.0s book 0.0%   t=4.1s book 0.0%   t=4.4s book 0.0%   t=4.5s book 0.0%   t=4.8s book 0.0%   t=4.9s book 0.0%   t=5.3s book 0.0%   t=5.4s book 0.0%   t=5.7s book 0.0%   t=5.8s book 0.0%   t=6.1s book 0.0%   t=6.2s book 0.0%   t=6.5s book 0.0%   t=6.7s book 0.0%   t=7.0s book 0.0%   t=7.2s book 0.0%   t=7.4s book 0.0%   t=7.6s book 0.0%   t=7.8s book 0.0%   t=8.0s book 0.0%   t=8.2s book 0.0%   t=8.4s book 0.0%   t=8.7s book 0.0%   t=8.9s book 0.0%   t=9.1s book 0.0%   t=9.3s book 0.0%   t=9.5s book 0.0%   t=9.7s book 0.0%   t=10.0s book 0.0%   t=10.2s book 0.0%   t=10.4s book 0.0%   t=10.6s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [base r2] valid: frames 61, janky 100.0% | total P50/P90/P95/P99 400/650/700/950 ms | GPU P50/P90 4950/4950 | UI thread (last 61) P50/P90/P99 358.2/509.3/965.2 ms, >16.7 100%, >32 100% | main-thread work P50/P90 3.5/55.0 (layout P90 0.1) | RenderThread P50/P90 269.2/334.9 ms | slow UI 53, slow draw 61
  burst catload-small-r2 (40 frames): BOOK: seen in 1/75 frames from t=1.2s, first t=4.7s, last t=4.7s; most in 4744.png (8.5%); last frame 0.0% at t=30.0s
      t=0.0s book 0.0%   t=0.0s book 0.0%   t=4.7s book 8.5%  ← book   t=5.3s book 0.0%   t=6.4s book 0.0%   t=6.6s book 0.0%   t=7.8s book 0.1%   t=7.9s book 0.0%   t=9.3s book 0.2%   t=9.7s book 0.0%   t=11.3s book 0.2%   t=11.7s book 0.0%   t=13.0s book 0.2%   t=13.7s book 0.0%   t=15.2s book 0.0%   t=15.2s book 0.0%   t=16.4s book 0.0%   t=16.4s book 0.0%   t=16.8s book 0.0%   t=17.3s book 0.0%   t=17.7s book 0.0%   t=18.1s book 0.0%   t=18.1s book 0.0%   t=18.6s book 0.0%   t=18.6s book 0.0%   t=19.0s book 0.0%   t=19.2s book 0.0%   t=19.4s book 0.0%   t=19.7s book 0.0%   t=19.9s book 0.0%   t=20.1s book 0.0%   t=20.3s book 0.0%   t=20.5s book 0.0%   t=20.7s book 0.0%   t=20.9s book 0.0%   t=21.1s book 0.0%   t=21.4s book 0.0%   t=21.6s book 0.0%   t=21.8s book 0.0%   t=22.1s book 0.0% 
  network full: OK / OK
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 catload-large [base r3] valid: frames 12, janky 100.0% | total P50/P90/P95/P99 400/650/750/750 ms | GPU P50/P90 4950/4950 | UI thread (last 11) P50/P90/P99 309.9/438.0/556.6 ms, >16.7 82%, >32 82% | main-thread work P50/P90 20.3/100.5 (layout P90 0.1) | RenderThread P50/P90 268.1/422.0 ms | slow UI 8, slow draw 12
  burst catload-large-r3 (68 frames): BOOK: not seen in 131 frames from t=1.2s (max 0.0% in 1517.png)
      t=0.0s book 0.5%   t=0.0s book 0.5%   t=1.5s book 0.0%   t=1.6s book 0.0%   t=2.2s book 0.0%   t=2.6s book 0.0%   t=2.9s book 0.0%   t=3.0s book 0.0%   t=3.4s book 0.0%   t=3.7s book 0.0%   t=3.8s book 0.0%   t=4.1s book 0.0%   t=4.3s book 0.0%   t=4.6s book 0.0%   t=4.7s book 0.0%   t=5.0s book 0.0%   t=5.1s book 0.0%   t=5.4s book 0.0%   t=5.5s book 0.0%   t=5.9s book 0.0%   t=5.9s book 0.0%   t=6.3s book 0.0%   t=6.3s book 0.0%   t=6.7s book 0.0%   t=6.8s book 0.0%   t=7.2s book 0.0%   t=7.2s book 0.0%   t=7.6s book 0.0%   t=7.6s book 0.0%   t=8.0s book 0.0%   t=8.0s book 0.0%   t=8.4s book 0.0%   t=8.4s book 0.0%   t=8.9s book 0.0%   t=8.9s book 0.0%   t=9.3s book 0.0%   t=9.3s book 0.0%   t=9.7s book 0.0%   t=9.7s book 0.0%   t=10.1s book 0.0% 
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 catload-small [base r3] valid: frames 65, janky 100.0% | total P50/P90/P95/P99 450/650/850/1050 ms | GPU P50/P90 4950/4950 | UI thread (last 65) P50/P90/P99 346.1/493.6/866.5 ms, >16.7 100%, >32 100% | main-thread work P50/P90 3.7/65.9 (layout P90 0.1) | RenderThread P50/P90 268.9/348.0 ms | slow UI 48, slow draw 65
  burst catload-small-r3 (39 frames): BOOK: seen in 1/78 frames from t=1.2s, first t=4.4s, last t=4.4s; most in 4379.png (8.5%); last frame 0.0% at t=29.9s
      t=0.0s book 0.0%   t=0.0s book 0.0%   t=4.4s book 8.5%  ← book   t=6.0s book 0.0%   t=6.1s book 0.0%   t=7.5s book 0.0%   t=7.5s book 0.3%   t=9.3s book 0.0%   t=9.4s book 0.2%   t=10.8s book 0.0%   t=11.5s book 0.2%   t=12.8s book 0.0%   t=12.9s book 0.2%   t=14.2s book 0.0%   t=14.7s book 0.0%   t=15.4s book 0.0%   t=16.1s book 0.0%   t=16.6s book 0.0%   t=17.1s book 0.0%   t=17.3s book 0.0%   t=17.5s book 0.0%   t=17.7s book 0.0%   t=17.9s book 0.0%   t=18.1s book 0.0%   t=18.3s book 0.0%   t=18.5s book 0.0%   t=18.8s book 0.0%   t=19.0s book 0.0%   t=19.2s book 0.0%   t=19.4s book 0.0%   t=19.6s book 0.0%   t=19.8s book 0.0%   t=20.0s book 0.0%   t=20.2s book 0.0%   t=20.4s book 0.0%   t=20.6s book 0.0%   t=20.9s book 0.0%   t=21.1s book 0.0%   t=21.3s book 0.0%   t=21.5s book 0.0% 
  network full: OK / OK
interaction | ver | valid/attempts | frames | janky % | P50 | P90 | P99 | UI P90 | UI >16.7 % | main work P50 | main work P90 | layout P90 | RenderThread P90
---|---|---|---|---|---|---|---|---|---|---|---|---|---
catload-large | new | 3/3 | 22 (20–22) | 100 (100–100) | 450 (400–600) | 750 (600–800) | 850 (800–900) | 536 (499–595) | 95 (90–100) | 8.8 (7.2–19) | 137 (118–151) | 0.1 (0.1–0.1) | 440 (388–520)
catload-small | new | 3/3 | 66 (60–78) | 100 (98–100) | 450 (450–500) | 650 (650–750) | 1250 (1050–1500) | 550 (466–597) | 100 (100–100) | 3.9 (3.0–4.8) | 44 (28–71) | 0.1 (0.1–0.1) | 367 (357–466)
catload-large | base | 3/3 | 20 (12–22) | 100 (100–100) | 400 (350–400) | 600 (600–650) | 750 (700–800) | 438 (432–442) | 90 (82–95) | 8.1 (7.3–20) | 100 (60–106) | 0.1 (0.1–1.6) | 363 (360–422)
catload-small | base | 3/3 | 61 (50–65) | 100 (98–100) | 450 (400–450) | 650 (650–750) | 1050 (950–1500) | 509 (494–675) | 100 (100–100) | 3.7 (3.5–4.4) | 66 (55–67) | 0.1 (0.1–0.2) | 348 (335–395)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C p4f_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C p4f_36x app FATAL blocks: 0; ANR of the app: 0
12-27 22:51:57.653   616  2499 E ActivityManager: ANR in com.google.android.gms.persistent
12-27 22:51:57.653   616  2499 E ActivityManager: PID: 1363
12-27 22:51:57.653   616  2499 E ActivityManager: Reason: Broadcast of Intent { act=android.safetycenter.action.REFRESH_SAFETY_SOURCES flg=0x10000010 xflg=0x4 pkg=com.google.android.gms cmp=com.google.android.gms/.chimera.GmsIntentOperation
contact sheets: 18 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.63-dev (2002300) | Профил: чака | Студен старт · 2 | Първи кадър: медиана 4640 мс, последен 4370 мс | Пълно показване: медиана 4802 мс, последно 4694 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.63-dev (2002300)" text="Профил: чака" text="Студен старт · 2" text="Първи кадър: медиана 4640 мс, последен 4370 мс" text="Пълно показване: медиана 4802 мс, последно 4694 мс" text="Няма записани грешки." content-desc="На
APP W/E lines (pids ['4337', '5628', '6295', '7164', '7643', '8418', '9009', '9745', '10260', '11005', '11479', '12278']): 488 in 41 groups
     114  W/Codec2Client: query -- param skipped: index = #.
      83  W/ColorUtils: expected specified color aspects (#:#:#:#)
      45  W/HWUI: Image decoding logging dropped!
      29  E/MediaCodec: Media Quality Service not found.
      29  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      29  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      12  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      12  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      12  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      12  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      12  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      12  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      12  W/HWUI: Unknown dataspace #
      12  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      12  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  W/yavorec.app.dev: Missing inline cache for java.lang.Object wa#.t(java.lang.Object)
       5  W/yavorec.app.dev: Missing inline cache for java.lang.Object ia#.t(java.lang.Object)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@#fb#
       3  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at void g#.flush()(r#-map-id-#cb#dd#dc
       2  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ip#.A()(r#-map-id-#cb#dd#dc#f#f#a#c#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@e#d#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@f#fe#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@ea#b
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=nq#@f#fe#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ced#c#-fafd-#e#-a#e#-#dce#d#c#, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@f#c#
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at boolean android.os.MessageQueue.enqueueMe
contact sheets: 19 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4337', '5628', '6295', '7164', '7643', '8418', '9009', '9745', '10260', '11005', '11479', '12278']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 49
   skipped-frames events=49 max=188 total=2568
== Davey: 142
   davey events=142 max=3326ms median=878ms
== NativeLink: 6
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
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
simpleperf: simpleperf I 12-27 22:52:00  5050  5050 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## A1. Clean install, slow network (gprs): the first catalogue load — the large book once, then the list at once
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 cat-first-large [new r1] valid: frames 601, janky 100.0% | total P50/P90/P95/P99 125/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 120.5/155.6/180.0 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.6/1.3 (layout P90 0.1) | RenderThread P50/P90 66.0/99.0 ms | slow UI 317, slow draw 600
  burst cat-first-large-r1 (75 frames): BOOK: seen in 1/73 frames from t=1.2s, first t=1.5s, last t=1.5s; most in 1458.png (8.7%); last frame 0.3% at t=39.8s
      t=0.0s book 0.1%   t=1.0s book 0.0%   t=1.5s book 8.7%  ← book   t=2.0s book 0.3%   t=2.5s book 0.5%   t=2.9s book 0.3%   t=3.5s book 0.3%   t=4.0s book 0.3%   t=4.6s book 0.3%   t=5.2s book 0.3%   t=5.7s book 0.3%   t=6.1s book 0.3%   t=6.7s book 0.3%   t=7.3s book 0.3%   t=7.8s book 0.3%   t=8.4s book 0.3%   t=9.0s book 0.3%   t=9.5s book 0.3%   t=9.9s book 0.3%   t=10.5s book 0.3%   t=11.1s book 0.3%   t=11.6s book 0.3%   t=12.2s book 0.3%   t=12.7s book 0.3%   t=13.1s book 0.3%   t=13.6s book 0.3%   t=14.1s book 0.3%   t=14.6s book 0.3%   t=15.1s book 0.3%   t=15.6s book 0.3%   t=16.1s book 0.3%   t=16.5s book 0.3%   t=16.9s book 0.3%   t=17.3s book 0.3%   t=17.9s book 0.3%   t=18.4s book 0.3%   t=18.9s book 0.3%   t=19.3s book 0.3%   t=19.7s book 0.3%   t=20.2s book 0.3% 
  the list after 40 s: NOT shown
IDLE5 catalogue-list-after-large: 97 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 97 frames while idle
CHECK A1 large book on the first catalogue load: PASS? book seen — BOOK: seen in 1/73 frames from t=1.2s, first t=1.5s, last t=1.5s; most in 1458.png (8.7%); last frame 0.3% at t=39.8s (the list replaced it: see b44 frames)
## A2. Second start after clearing ONLY the catalogue cache, slow network: the small book, not the large one
  catalogue cache cleared (index db + 4 cache keys); left: 
G42 cat-second-small [new r1] valid: frames 585, janky 100.0% | total P50/P90/P95/P99 129/150/150/200 ms | GPU P50/P90 -/- | UI thread (last 120) P50/P90/P99 123.7/151.9/164.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 0.9/2.1 (layout P90 0.1) | RenderThread P50/P90 68.5/91.0 ms | slow UI 340, slow draw 585
  burst cat-second-small-r1 (80 frames): BOOK: not seen in 78 frames from t=1.2s (max 0.0% in 1857.png)
      t=0.0s book 0.0%   t=0.8s book 8.5%  ← book   t=1.4s book 0.0%   t=1.9s book 0.0%   t=2.5s book 0.0%   t=3.0s book 0.0%   t=3.5s book 0.0%   t=4.0s book 0.0%   t=4.5s book 0.0%   t=4.9s book 0.0%   t=5.3s book 0.0%   t=5.7s book 0.0%   t=6.1s book 0.0%   t=6.7s book 0.0%   t=7.2s book 0.0%   t=7.8s book 0.0%   t=8.2s book 0.0%   t=8.7s book 0.0%   t=9.2s book 0.0%   t=9.7s book 0.0%   t=10.3s book 0.0%   t=10.7s book 0.0%   t=11.2s book 0.0%   t=11.6s book 0.0%   t=12.0s book 0.0%   t=12.6s book 0.0%   t=13.1s book 0.0%   t=13.6s book 0.0%   t=14.2s book 0.0%   t=14.6s book 0.0%   t=15.1s book 0.0%   t=15.6s book 0.0%   t=16.0s book 0.0%   t=16.5s book 0.0%   t=16.9s book 0.0%   t=17.4s book 0.0%   t=17.8s book 0.0%   t=18.3s book 0.0%   t=18.8s book 0.0%   t=19.3s book 0.0% 
IDLE5 catalogue-list-after-small: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CHECK A2 small book after clearing the catalogue cache: BOOK: not seen in 78 frames from t=1.2s (max 0.0% in 1857.png) (large ≈ 5–9 % of the middle, small ≈ 1–3 %)
## A3. Fast network, the catalogue already on the phone (a normal next start): no flash of a book
  network full: OK / OK
G42 cat-cached-fast [new r1] valid: frames 74, janky 100.0% | total P50/P90/P95/P99 150/200/400/800 ms | GPU P50/P90 -/- | UI thread (last 74) P50/P90/P99 161.5/203.7/698.8 ms, >16.7 100%, >32 100% | main-thread work P50/P90 2.5/14.5 (layout P90 0.2) | RenderThread P50/P90 84.3/119.2 ms | slow UI 49, slow draw 74
  burst cat-cached-fast-r1 (26 frames): BOOK: not seen in 24 frames from t=1.2s (max 0.0% in 1812.png)
      t=0.0s book 0.0%   t=0.9s book 8.5%  ← book   t=1.3s book 0.0%   t=1.8s book 0.0%   t=2.4s book 0.0%   t=2.9s book 0.0%   t=3.6s book 0.0%   t=4.1s book 0.0%   t=4.7s book 0.0%   t=5.2s book 0.0%   t=5.7s book 0.0%   t=6.4s book 0.0%   t=6.7s book 0.0%   t=7.0s book 0.0%   t=7.4s book 0.0%   t=7.7s book 0.0%   t=7.9s book 0.0%   t=8.1s book 0.0%   t=8.3s book 0.0%   t=8.6s book 0.0%   t=8.8s book 0.0%   t=9.0s book 0.0%   t=9.3s book 0.0%   t=9.5s book 0.0%   t=9.7s book 0.0%   t=9.9s book 0.0% 
CHECK A3 no book flash with the catalogue on the phone: PASS — BOOK: not seen in 24 frames from t=1.2s (max 0.0% in 1812.png)
## A4. Fast network, catalogue cache cleared: a book only if the load is felt (> 200 ms)
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 cat-cleared-fast [new r1] valid: frames 70, janky 100.0% | total P50/P90/P95/P99 150/250/450/600 ms | GPU P50/P90 -/- | UI thread (last 70) P50/P90/P99 158.2/207.1/474.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 2.4/16.4 (layout P90 0.3) | RenderThread P50/P90 79.2/129.6 ms | slow UI 47, slow draw 70
  burst cat-cleared-fast-r1 (69 frames): BOOK: not seen in 66 frames from t=1.2s (max 0.0% in 2007.png)
      t=0.0s book 0.0%   t=0.8s book 8.5%  ← book   t=1.2s book 8.5%  ← book   t=1.6s book 0.0%   t=2.0s book 0.0%   t=2.6s book 0.0%   t=3.1s book 0.0%   t=3.6s book 0.0%   t=4.2s book 0.0%   t=4.8s book 0.0%   t=5.3s book 0.0%   t=5.9s book 0.0%   t=6.3s book 0.0%   t=6.8s book 0.0%   t=7.2s book 0.0%   t=7.4s book 0.0%   t=7.7s book 0.0%   t=8.1s book 0.0%   t=8.4s book 0.0%   t=8.6s book 0.0%   t=8.9s book 0.0%   t=9.1s book 0.0%   t=9.3s book 0.0%   t=9.5s book 0.0%   t=9.8s book 0.0%   t=10.0s book 0.0%   t=10.2s book 0.0%   t=10.5s book 0.0%   t=10.7s book 0.0%   t=10.9s book 0.0%   t=11.1s book 0.0%   t=11.3s book 0.0%   t=11.5s book 0.0%   t=11.8s book 0.0%   t=12.0s book 0.0%   t=12.2s book 0.0%   t=12.5s book 0.0%   t=12.7s book 0.0%   t=12.9s book 0.0%   t=13.1s book 0.0% 
  A4 (information): BOOK: not seen in 66 frames from t=1.2s (max 0.0% in 2007.png)
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4a_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4a_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 961 мс, последен 923 мс | Пълно показване: медиана 1068 мс, последно 1016 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 961 мс, последен 923 мс" text="Пълно показване: медиана 1068 мс, последно 1016 мс" text="Няма записани грешки." content-desc="Наза
APP W/E lines (pids ['5445', '8642', '11270', '11620']): 17 in 5 groups
       4  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       4  E/ResourceType: Style contains key with bad entry: #
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  E/eglCodecCommon: glUtilsParamSize: unknow param #
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#dcbdf-#f#-#fe#-#b-#c#c, generation=#)
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5445', '8642', '11270', '11620']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=37 total=101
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
## A1. Clean install, slow network (gprs): the first catalogue load — the large book once, then the list at once
INSTALL new alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
  network slow: OK / OK
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
G42 cat-first-large [new r1] valid: frames 38, janky 100.0% | total P50/P90/P95/P99 600/900/950/1100 ms | GPU P50/P90 4950/4950 | UI thread (last 37) P50/P90/P99 442.2/695.3/906.6 ms, >16.7 97%, >32 97% | main-thread work P50/P90 15.8/129.8 (layout P90 0.0) | RenderThread P50/P90 306.5/532.2 ms | slow UI 34, slow draw 38
  burst cat-first-large-r1 (39 frames): BOOK: seen in 1/38 frames from t=1.2s, first t=2.1s, last t=2.1s; most in 2120.png (6.4%); last frame 0.0% at t=40.0s
      t=0.0s book 0.5%   t=2.1s book 6.4%  ← book   t=4.2s book 0.0%   t=6.3s book 0.0%   t=8.0s book 0.0%   t=8.9s book 0.0%   t=9.7s book 0.0%   t=10.8s book 0.0%   t=11.9s book 0.0%   t=13.1s book 0.0%   t=13.6s book 0.0%   t=14.3s book 0.0%   t=14.8s book 0.0%   t=15.6s book 0.0%   t=16.2s book 0.0%   t=17.0s book 0.0%   t=18.2s book 0.0%   t=19.0s book 0.0%   t=20.7s book 0.0%   t=22.2s book 0.0%   t=22.9s book 0.0%   t=24.2s book 0.0%   t=25.3s book 0.0%   t=25.8s book 0.0%   t=26.6s book 0.0%   t=27.5s book 0.0%   t=28.5s book 0.0%   t=29.1s book 0.0%   t=30.0s book 0.0%   t=30.6s book 0.0%   t=31.6s book 0.0%   t=32.7s book 0.0%   t=33.7s book 0.0%   t=35.0s book 0.0%   t=36.4s book 0.0%   t=37.6s book 0.0%   t=38.6s book 0.0%   t=39.4s book 0.0%   t=40.0s book 0.0% 
  the list after 42 s: shown
IDLE5 catalogue-list-after-large: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CHECK A1 large book on the first catalogue load: PASS? book seen — BOOK: seen in 1/38 frames from t=1.2s, first t=2.1s, last t=2.1s; most in 2120.png (6.4%); last frame 0.0% at t=40.0s (the list replaced it: see b44 frames)
## A2. Second start after clearing ONLY the catalogue cache, slow network: the small book, not the large one
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 cat-second-small [new r1] valid: frames 63, janky 100.0% | total P50/P90/P95/P99 450/650/750/1300 ms | GPU P50/P90 4950/4950 | UI thread (last 63) P50/P90/P99 365.9/533.6/1099.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 7.4/35.8 (layout P90 0.0) | RenderThread P50/P90 274.6/326.8 ms | slow UI 54, slow draw 63
  burst cat-second-small-r1 (64 frames): BOOK: not seen in 63 frames from t=1.2s (max 0.0% in 6137.png)
      t=0.0s book 0.0%   t=4.8s book 0.0%   t=6.1s book 0.0%   t=7.6s book 0.0%   t=9.1s book 0.0%   t=11.4s book 0.0%   t=14.1s book 0.0%   t=16.0s book 0.0%   t=17.4s book 0.0%   t=18.0s book 0.0%   t=18.6s book 0.0%   t=19.1s book 0.0%   t=19.5s book 0.0%   t=19.9s book 0.0%   t=20.2s book 0.0%   t=20.6s book 0.0%   t=21.0s book 0.0%   t=21.4s book 0.0%   t=21.8s book 0.0%   t=22.2s book 0.0%   t=22.6s book 0.0%   t=23.0s book 0.0%   t=23.3s book 0.0%   t=23.8s book 0.0%   t=24.2s book 0.0%   t=24.5s book 0.0%   t=24.9s book 0.0%   t=25.3s book 0.0%   t=25.7s book 0.0%   t=26.1s book 0.0%   t=26.5s book 0.0%   t=26.9s book 0.0%   t=27.3s book 0.0%   t=27.7s book 0.0%   t=28.1s book 0.0%   t=28.5s book 0.0%   t=28.9s book 0.0%   t=29.3s book 0.0%   t=29.7s book 0.0%   t=30.1s book 0.0% 
IDLE5 catalogue-list-after-small: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CHECK A2 small book after clearing the catalogue cache: BOOK: not seen in 63 frames from t=1.2s (max 0.0% in 6137.png) (large ≈ 5–9 % of the middle, small ≈ 1–3 %)
## A3. Fast network, the catalogue already on the phone (a normal next start): no flash of a book
  network full: OK / OK
G42 cat-cached-fast [new r1] valid: frames 18, janky 100.0% | total P50/P90/P95/P99 600/750/850/850 ms | GPU P50/P90 4950/4950 | UI thread (last 19) P50/P90/P99 486.2/675.0/770.7 ms, >16.7 100%, >32 100% | main-thread work P50/P90 10.3/205.6 (layout P90 1.1) | RenderThread P50/P90 325.3/466.8 ms | slow UI 17, slow draw 18
  burst cat-cached-fast-r1 (9 frames): BOOK: not seen in 8 frames from t=1.2s (max 0.0% in 5715.png)
      t=0.0s book 0.0%   t=4.7s book 0.0%   t=5.7s book 0.0%   t=6.8s book 0.0%   t=8.2s book 0.0%   t=8.6s book 0.0%   t=9.0s book 0.0%   t=9.4s book 0.0%   t=9.8s book 0.0% 
CHECK A3 no book flash with the catalogue on the phone: PASS — BOOK: not seen in 8 frames from t=1.2s (max 0.0% in 5715.png)
## A4. Fast network, catalogue cache cleared: a book only if the load is felt (> 200 ms)
  catalogue cache cleared (index db + 4 cache keys); left: chitalishte.db chitalishte.db-shm chitalishte.db-wal 
G42 cat-cleared-fast [new r1] valid: frames 47, janky 100.0% | total P50/P90/P95/P99 500/750/850/1050 ms | GPU P50/P90 4950/4950 | UI thread (last 47) P50/P90/P99 407.9/544.0/1115.6 ms, >16.7 100%, >32 100% | main-thread work P50/P90 6.9/84.1 (layout P90 0.1) | RenderThread P50/P90 289.3/395.4 ms | slow UI 43, slow draw 47
  burst cat-cleared-fast-r1 (24 frames): BOOK: seen in 1/23 frames from t=1.2s, first t=2.5s, last t=2.5s; most in 2490.png (8.5%); last frame 0.0% at t=19.6s
      t=0.0s book 0.0%   t=2.5s book 8.5%  ← book   t=4.0s book 0.0%   t=5.5s book 0.0%   t=7.4s book 0.0%   t=9.6s book 0.0%   t=11.0s book 0.0%   t=12.3s book 0.0%   t=13.7s book 0.0%   t=14.1s book 0.0%   t=14.5s book 0.0%   t=14.9s book 0.0%   t=15.3s book 0.0%   t=15.7s book 0.0%   t=16.1s book 0.0%   t=16.5s book 0.0%   t=16.9s book 0.0%   t=17.3s book 0.0%   t=17.7s book 0.0%   t=18.0s book 0.0%   t=18.4s book 0.0%   t=18.9s book 0.0%   t=19.2s book 0.0%   t=19.6s book 0.0% 
  A4 (information): BOOK: seen in 1/23 frames from t=1.2s, first t=2.5s, last t=2.5s; most in 2490.png (8.5%); last frame 0.0% at t=19.6s
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C v4a_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C v4a_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 7 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 3263 мс, последен 2948 мс | Пълно показване: медиана 3461 мс, последно 3289 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 3263 мс, последен 2948 мс" text="Пълно показване: медиана 3461 мс, последно 3289 мс" text="Няма записани грешки." content-desc="На
APP W/E lines (pids ['4277', '5672', '6625', '6885']): 98 in 21 groups
      16  W/Codec2Client: query -- param skipped: index = #.
      12  W/ColorUtils: expected specified color aspects (#:#:#:#)
       9  W/HWUI: Image decoding logging dropped!
       4  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       4  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       4  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       4  W/HWUI: Unknown dataspace #
       4  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       4  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  E/MediaCodec: Media Quality Service not found.
       4  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       4  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@cd#bf#
       3  W/yavorec.app.dev: Missing inline cache for java.lang.Object wa#.t(java.lang.Object)
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@#c#af
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#c#-c#-#-#c-e#cf#b#, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=rr#@c#be#
contact sheets: 8 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4277', '5672', '6625', '6885']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 17
   skipped-frames events=17 max=78 total=717
== Davey: 55
   davey events=55 max=2275ms median=886ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

