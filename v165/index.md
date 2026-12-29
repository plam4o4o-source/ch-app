# 1.2.65 6c050a48 (wave45/integ) against 1.2.64 (a71e561b) on a weak emulator: functional pass and performance

Release gate of the 1.2.65 candidate (wave45/integ 6c050a485) against the released 1.2.64 (v1.2.64 = a71e561ba).
Both builds: devRelease org.chyavorec.app.dev, x86_64, the same throwaway key, w45-devstamp.py (w38 --member + the ЯВОРА
demo/guard of w39): the demo reader and member of the dev flavour, nothing of the reader, member or ЯВОРА reaches a server.
Parts: g5u_* — the in-place update 1.2.64 → 1.2.65 with data, the daily catalogue book, sign-out offline + kill;
g5m_* — „Моето“ tabs (screenshot bursts), renew / „Удължи всички“ (demo), the year story with animations off;
g5p_* — first / cold start, PSS after a forced GC, the „Моята карта“ widget after the deferred start, idle frames / CPU.
Summary lines per part: <part>/g45-summary.txt.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 52414366368 @ 26c1ece). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| g5f_28 | COMPLETE; part=g5f_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| g5f_36x | COMPLETE; part=g5f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| g5m_26 | COMPLETE; part=g5m_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| g5m_36x | COMPLETE; part=g5m_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| g5o_36x | COMPLETE; part=g5o_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| g5p_28 | COMPLETE; part=g5p_28 target=google_apis api=28 gpu=swangle_indirect emulator-step=success |
| g5p_36x | COMPLETE; part=g5p_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| g5s_26 | COMPLETE; part=g5s_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| g5s_36x | COMPLETE; part=g5s_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| g5u_26 | COMPLETE; part=g5u_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| g5u_36x | COMPLETE; part=g5u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
devRelease 1.2.64 a71e561 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002400; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE)
devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE)
app-rel-base.apk 6252838 bytes
app-rel-new.apk 6631052 bytes
helper.apk 25115 bytes
```


### APK size, 1.2.61 against 1.2.58 (same build setup)


## g5f_28

```
part g5f_28; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
## F0. 3 minutes of quiet after the boot (the system settles), then the builds alternate: base, new, base, new …
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 1 base: TotalTime 1083 ms, fully drawn +1s83ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 1 new: TotalTime 899 ms, fully drawn +899ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 2 base: TotalTime 1007 ms, fully drawn +1s7ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 2 new: TotalTime 1039 ms, fully drawn +1s39ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 3 base: TotalTime 973 ms, fully drawn +973ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 3 new: TotalTime 869 ms, fully drawn +869ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 4 base: TotalTime 852 ms, fully drawn +852ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 4 new: TotalTime 810 ms, fully drawn +810ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 5 base: TotalTime 800 ms, fully drawn +800ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST45 round 5 new: TotalTime 909 ms, fully drawn +909ms
CHECK 6 first start (alternating, 5 each): 1.2.65 [ 899 1039 869 810 909 ] median 899 ms; 1.2.64 [ 1083 1007 973 852 800 ] median 973 ms; fully drawn 1.2.65 [ +899ms +1s39ms +869ms +810ms +909ms ], 1.2.64 [ +1s83ms +1s7ms +973ms +852ms +800ms ]
CHECK 6 third start (no data change, not compiled): 1.2.65 [ 849 897 806 990 863 ] median 863 ms; 1.2.64 [ 907 742 994 977 864 ] median 907 ms
CHECK g5f crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5f_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5f_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 810 мс, последен 903 мс | Пълно показване: медиана 810 мс, последно 903 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 810 мс, последен 903 мс" text="Пълно показване: медиана 810 мс, последно 903 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['6769', '6868', '6927', '7214', '7308', '7355', '7513', '7607', '7656', '7806', '7906', '7953', '8093', '8193', '8246', '8385', '8474', '8522', '8668', '8759', '8809', '8951', '9042', '9088', '9232', '9318', '9368', '9502', '9597', '9646', '9716']): 140 in 16 groups
      35  E/eglCodecCommon: glUtilsParamSize: unknow param #
      31  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      31  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      31  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#fa#c-#-#f#-a#-daf#b#, generation=#)
       1  W/yavorec.app.de: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object gk.a()(r#-map-id-#b#de#d
       1  W/yavorec.app.de: Long wait of #.#ms for Thread[#,tid=#,Suspended,Thread*=#,peer=#,"DefaultDispatcher-worker-#"] suspension!
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=b#ee#d#-#c#-#f-b#d#-fcb#c#c#d#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bebdbb-bf#-#b#c-#d-ed#ab#b#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#f#-dbb#-#-a#e#-c#acaf#a#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#cdd#f#-#-#bcc-a#-#d#ebc#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#-fb#d-#e#-#c#-#c#b, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=bf#-#-#-#-#ddd#e#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=f#b#-#f#-#be#-bb#-#c#cd#bb, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#-d#e-#-#e#-#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#d#-#b#-#e#c-#a-eef#e#ea#, generation=#)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6769', '6868', '6927', '7214', '7308', '7355', '7513', '7607', '7656', '7806', '7906', '7953', '8093', '8193', '8246', '8385', '8474', '8522', '8668', '8759', '8809', '8951', '9042', '9088', '9232', '9318', '9368', '9502', '9597', '9646', '9716']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 1
   davey events=1 max=708ms median=708ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'SIGNAL': 1} → crashes.txt
```

## g5f_36x

```
part g5f_36x; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
## F0. 3 minutes of quiet after the boot (the system settles), then the builds alternate: base, new, base, new …
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
FIRST45 round 1 base: TotalTime 4821 ms, fully drawn +4s821ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
FIRST45 round 1 new: TotalTime 3471 ms, fully drawn +3s471ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
FIRST45 round 2 base: TotalTime 3721 ms, fully drawn +3s721ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
FIRST45 round 2 new: TotalTime 4276 ms, fully drawn +4s276ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
FIRST45 round 3 base: TotalTime 3874 ms, fully drawn +3s874ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
FIRST45 round 3 new: TotalTime 3698 ms, fully drawn +3s698ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
FIRST45 round 4 base: TotalTime 3924 ms, fully drawn +3s924ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
FIRST45 round 4 new: TotalTime 4370 ms, fully drawn +4s370ms
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
FIRST45 round 5 base: TotalTime 3606 ms, fully drawn +3s606ms
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
FIRST45 round 5 new: TotalTime 3790 ms, fully drawn +3s790ms
CHECK 6 first start (alternating, 5 each): 1.2.65 [ 3471 4276 3698 4370 3790 ] median 3790 ms; 1.2.64 [ 4821 3721 3874 3924 3606 ] median 3874 ms; fully drawn 1.2.65 [ +3s471ms +4s276ms +3s698ms +4s370ms +3s790ms ], 1.2.64 [ +4s821ms +3s721ms +3s874ms +3s924ms +3s606ms ]
CHECK 6 third start (no data change, not compiled): 1.2.65 [ 4685 4785 4858 4578 4386 ] median 4685 ms; 1.2.64 [ 5017 4092 3697 4162 4221 ] median 4162 ms
CHECK g5f crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5f_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5f_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 0 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
WARN: settings item =Диагностика|=Diagnostics not found
APP W/E lines (pids ['5422', '5520', '5596', '5807', '5880', '5935', '6124', '6222', '6278', '6451', '6527', '6579', '6765', '6836', '6892', '7066', '7139', '7190', '7378', '7447', '7503', '7674', '7742', '7793', '7958', '8027', '8082', '8269', '8342', '8398', '8476']): 316 in 29 groups
      31  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      31  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      31  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      31  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      31  W/HWUI: Unknown dataspace #
      31  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      31  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      20  W/Codec2Client: query -- param skipped: index = #.
      18  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      16  W/HWUI: Image decoding logging dropped!
      13  W/ColorUtils: expected specified color aspects (#:#:#:#)
       5  E/MediaCodec: Media Quality Service not found.
       5  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       5  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       2  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object tx#.getValue()(r#-map-id
       2  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#ee-#dc-#e#-bb#e-#b#f#edec, generation=#)
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void gl#.run()(r#-map-id-#b#de#d#c#efe#ee
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void ll#.run()(r#-map-id-bfb#d#bc#f#ba#aa
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=d#c#aae#-b#d#-#bed-#c#-fa#b#e#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#-#c#-#bf#-#c#-dd#c#ec#d, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#a#-d#b-#-#-f#bd#c#c#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=cc#ec#-eb#-#f#-#e-ac#d#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#fbbe-#c#f-#c#-b#-f#da#f#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#cf-e#-#d-a#b-#cd#bd#f#, generation=#)
       1  W/yavorec.app.dev: Suspending all threads took: #.#ms
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#-c#ca-#f#d-#b#d-#ca#a#, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ks#@#db#a
       1  W/yavorec.app.dev: Missing inline cache for java.lang.Object ya#.t(java.lang.Object)
contact sheets: 1 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5422', '5520', '5596', '5807', '5880', '5935', '6124', '6222', '6278', '6451', '6527', '6579', '6765', '6836', '6892', '7066', '7139', '7190', '7378', '7447', '7503', '7674', '7742', '7793', '7958', '8027', '8082', '8269', '8342', '8398', '8476']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 114
   skipped-frames events=114 max=186 total=5385
== Davey: 238
   davey events=238 max=3726ms median=1018ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5m_26

```
part g5m_26; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-28 23:08:42  5096  5096 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## M0. 1.2.65 alone: install, demo reader + member
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2294 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Аз обичам Париж」)
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Бал на чувствата Най-доброто парти праве」)
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
## M1. Днес / Четене / Профил: screenshots right after each tap (an empty content area = a flash)
FLASH45 r1-today-to-reading [new]: 2 frames; frames 2; flattest t=14 ms busy 26.7%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-reading-to-profile [new]: 1 frames; frames 1; flattest t=26 ms busy 60.8%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-profile-to-today [new]: 4 frames; frames 4; flattest t=1129 ms busy 15.1%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-today-to-profile [new]: 4 frames; frames 4; flattest t=774 ms busy 15.3%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-profile-to-reading [new]: 4 frames; frames 4; flattest t=1248 ms busy 15.1%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-reading-to-today [new]: 5 frames; frames 5; flattest t=1057 ms busy 15.3%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-today-to-reading [new]: 5 frames; frames 5; flattest t=17 ms busy 15.3%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-reading-to-profile [new]: 4 frames; frames 4; flattest t=1245 ms busy 15.3%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-profile-to-today [new]: 4 frames; frames 4; flattest t=727 ms busy 15.1%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-today-to-profile [new]: 4 frames; frames 4; flattest t=647 ms busy 15.3%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-profile-to-reading [new]: 4 frames; frames 4; flattest t=1194 ms busy 15.1%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-reading-to-today [new]: 4 frames; frames 4; flattest t=1164 ms busy 15.3%; empty-looking frames (<1.5 %): 0 []
## M2. Renew one book in „Моите книги“ (demo), back: „Днес“ shows the same; then „Удължи всички“
M2 Днес before: [text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" ]
LOANS: the quick action „Книги“ at [251 1840] (View[] > View[] > View[c] > TextView[]「Моите книги」 > Button[])
M2 loans after the renewal: [text="Заявено удължаване · чака библиотеката" ]
M2 Днес after Back (same visit): [text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" ] — on „Днес“: selected
CHECK 4 renew → Днес: CHECK SCREENS (the renewed state not found in both dumps)
M2 Днес after a fresh visit: [text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" ]
LOANS: the quick action „Книги“ at [251 1840] (View[] > View[] > View[c] > TextView[]「Моите книги」 > Button[])
M2 „Удължи всички“ dialog: [text="Удължаване на 2 книги" text="За всяка книга изпращаме отделна заявка до библиотеката. Новият срок ще видиш тук, когато тя го потвърди." text="Останалите ти книги не могат да се удължат сега." text="Удължи" text="Отказ" ]
CHECK 4 „Удължи всички“: [text="Всички заявки са приети" ] → PASS (works)
  loans after „Удължи всички“: [1 pending chips]
## M3. The year story: system animations switched off by adb while it is open — no jump to the last slide
M3 slide texts: open [content-desc="2026 — твоята година с книгите"]; 2.5 s after anims 0 [content-desc="През 2026 г. взе 30 книги от библиотеката. в 10 различни месеца"]; 6.5 s after [content-desc="През 2026 г. взе 30 книги от библиотеката. в 10 различни месеца"]; last slide [content-desc="Благодарим ти, че четеш с нас! Библиотеката на читалището те очаква и през 2027 г. Твоята шевица: лента, избродирана от 30 книги през годината."]
CHECK 5 year with animations off: PASS (not on the last slide)
CHECK 5 „Моето“ after animations back on: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK 5 living book after animations back on: 0.4 s → 3 s the middle changed by 92.0 (> 5 = it plays)
CHECK g5m crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5m_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5m_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: няма | Студен старт · 10 | Първи кадър: медиана 1109 мс, последен 1065 мс | Пълно показване: медиана 1450 мс, последно 1396 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: няма" text="Студен старт · 10" text="Първи кадър: медиана 1109 мс, последен 1065 мс" text="Пълно показване: медиана 1450 мс, последно 1396 мс" text="Няма записани грешки." content-desc="Н
APP W/E lines (pids ['5670', '6905', '7081', '7418', '7573', '8694', '8818', '10702', '11770', '12244']): 340 in 79 groups
      12  E/eglCodecCommon: glUtilsParamSize: unknow param #
      10  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      10  E/ResourceType: Style contains key with bad entry: #
      10  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at rp#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       5  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at h#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at nr#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at b#.invoke(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at a#.c(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at a#.invoke(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at hp#.e(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at d#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at a#.e(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at a#.f(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at ya.invoke(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at o#.I(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at im#.n(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at j#.j(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at so#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at gm#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at j#.B(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at vi#.m(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5670', '6905', '7081', '7418', '7573', '8694', '8818', '10702', '11770', '12244']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=46 total=322
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5m_36x

```
part g5m_36x; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
## M0. 1.2.65 alone: install, demo reader + member
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7356 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「налична  ·  2014 · книга · за възрастни」)
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
## M1. Днес / Четене / Профил: screenshots right after each tap (an empty content area = a flash)
FLASH45 r1-today-to-reading [new]: 1 frames; frames 1; flattest t=14 ms busy 30.4%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-reading-to-profile [new]: 2 frames; frames 2; flattest t=1498 ms busy 22.9%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-profile-to-today [new]: 2 frames; frames 2; flattest t=1410 ms busy 14.8%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-today-to-profile [new]: 3 frames; frames 3; flattest t=18 ms busy 15.0%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-profile-to-reading [new]: 2 frames; frames 2; flattest t=1229 ms busy 14.8%; empty-looking frames (<1.5 %): 0 []
FLASH45 r1-reading-to-today [new]: 2 frames; frames 2; flattest t=1401 ms busy 15.0%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-today-to-reading [new]: 2 frames; frames 2; flattest t=1164 ms busy 15.2%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-reading-to-profile [new]: 2 frames; frames 2; flattest t=1003 ms busy 15.0%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-profile-to-today [new]: 2 frames; frames 2; flattest t=1526 ms busy 14.8%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-today-to-profile [new]: 2 frames; frames 2; flattest t=1419 ms busy 15.0%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-profile-to-reading [new]: 2 frames; frames 2; flattest t=1477 ms busy 14.8%; empty-looking frames (<1.5 %): 0 []
FLASH45 r2-reading-to-today [new]: 2 frames; frames 2; flattest t=18 ms busy 15.0%; empty-looking frames (<1.5 %): 0 []
## M2. Renew one book in „Моите книги“ (demo), back: „Днес“ shows the same; then „Удължи всички“
M2 Днес before: [text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" ]
LOANS: the quick action „Книги“ at [250 1905] (View[] > View[] > View[c] > TextView[]「Моите книги」 > Button[])
M2 loans after the renewal: [text="Заявено удължаване · чака библиотеката" ]
M2 Днес after Back (same visit): [text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" ] — on „Днес“: selected
CHECK 4 renew → Днес: CHECK SCREENS (the renewed state not found in both dumps)
M2 Днес after a fresh visit: [text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" ]
LOANS: the quick action „Книги“ at [250 1905] (View[] > View[] > View[c] > TextView[]「Моите книги」 > Button[])
M2 „Удължи всички“ dialog: [text="Удължаване на 2 книги" text="За всяка книга изпращаме отделна заявка до библиотеката. Новият срок ще видиш тук, когато тя го потвърди." text="Останалите ти книги не могат да се удължат сега." text="Удължи" text="Отказ" ]
CHECK 4 „Удължи всички“: [text="Всички заявки са приети" ] → PASS (works)
  loans after „Удължи всички“: [1 pending chips]
## M3. The year story: system animations switched off by adb while it is open — no jump to the last slide
M3 slide texts: open [content-desc="2026 — твоята година с книгите"]; 2.5 s after anims 0 [content-desc="През 2026 г. взе 30 книги от библиотеката. в 10 различни месеца"]; 6.5 s after [content-desc="През 2026 г. взе 30 книги от библиотеката. в 10 различни месеца"]; last slide [content-desc="Благодарим ти, че четеш с нас! Библиотеката на читалището те очаква и през 2027 г. Твоята шевица: лента, избродирана от 30 книги през годината."]
CHECK 5 year with animations off: PASS (not on the last slide)
CHECK 5 „Моето“ after animations back on: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK 5 living book after animations back on: 0.4 s → 3 s the middle changed by 97.8 (> 5 = it plays)
CHECK g5m crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5m_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 2, app process deaths 0
W30C g5m_36x app FATAL blocks: 0; ANR of the app: 0
12-28 23:08:08.577   648  2473 E ActivityManager: ANR in com.google.android.gms.persistent
12-28 23:08:08.577   648  2473 E ActivityManager: PID: 1361
12-28 23:08:08.577   648  2473 E ActivityManager: Reason: Broadcast of Intent { act=android.safetycenter.action.REFRESH_SAFETY_SOURCES flg=0x10000010 xflg=0x4 pkg=com.google.android.gms cmp=com.google.android.gms/.chimera.GmsIntentOperation
--
12-28 23:08:35.729   648  3628 E ActivityManager: ANR in com.google.android.dialer
12-28 23:08:35.729   648  3628 E ActivityManager: PID: 3033
12-28 23:08:35.729   648  3628 E ActivityManager: Reason: No response to onStartJob
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: компилиран | Студен старт · 10 | Първи кадър: медиана 3557 мс, последен 2464 мс | Пълно показване: медиана 4036 мс, последно 3415 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: компилиран" text="Студен старт · 10" text="Първи кадър: медиана 3557 мс, последен 2464 мс" text="Пълно показване: медиана 4036 мс, последно 3415 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['4414', '6514', '6712', '7123', '7333', '8501', '8656', '10116', '11165', '11700']): 1052 in 119 groups
     212  W/Codec2Client: query -- param skipped: index = #.
     155  W/ColorUtils: expected specified color aspects (#:#:#:#)
      67  W/HWUI: Image decoding logging dropped!
      53  E/MediaCodec: Media Quality Service not found.
      53  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      53  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      10  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      10  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      10  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      10  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      10  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      10  W/HWUI: Unknown dataspace #
       9  W/BasicSecureTextField: 	at rp#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       9  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ks#@#a#e
       6  W/yavorec.app.dev: Suspending all threads took: #.#ms
       5  W/BasicSecureTextField: 	at y#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       5  W/BasicSecureTextField: 	at ky#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       5  W/BasicSecureTextField: 	at mi#.c(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       5  W/BasicSecureTextField: 	at ly#.M#(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       5  W/BasicSecureTextField: 	at ly#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       5  W/BasicSecureTextField: 	at i#.c(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       5  W/BasicSecureTextField: 	at bi#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4414', '6514', '6712', '7123', '7333', '8501', '8656', '10116', '11165', '11700']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 82
   skipped-frames events=82 max=168 total=3837
== Davey: 506
   davey events=506 max=2489ms median=844ms
== NativeLink: 10
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

## g5o_36x

```
part g5o_36x; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5179 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
## O1. „Моето“: Днес, Четене, Профил
OWNER v165/01-moeto-dnes: [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище"]
OWNER v165/02-moeto-chetene: [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище"]
OWNER v165/03-moeto-profil: [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище"]
## O2. „Моите книги“ after a demo renewal
LOANS: the quick action „Книги“ at [250 1905] (View[] > View[] > View[c] > TextView[]「Моите книги」 > Button[])
OWNER v165/04-moite-knigi-renewed: [text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (просрочено)" text="Демо автор" text="просрочена с 3 дни" text="Взета на 19.11.2026" tex]
## O3. The catalogue on the next app day: the large book
CLOCK → 123008002026.00: device Wed Dec 30 08:00:02 UTC 2026
OWNER v165/05-catalog-daily-book: [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
## O4. The year story, first slide
OWNER v165/06-year-first-slide: [content-desc="2026 — твоята година с книгите" text="Моята читателска година" text="2026" content-desc="Затвори" text="Сподели" ]
CHECK g5o crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5o_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5o_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: компилиран | Студен старт · 8 | Първи кадър: медиана 2430 мс, последен 1823 мс | Пълно показване: медиана 2812 мс, последно 2374 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: компилиран" text="Студен старт · 8" text="Първи кадър: медиана 2430 мс, последен 1823 мс" text="Пълно показване: медиана 2812 мс, последно 2374 мс" text="Няма записани грешки." content-de
APP W/E lines (pids ['4400', '6255', '6497', '6899', '7084', '7328', '7478', '8479']): 832 in 114 groups
     172  W/Codec2Client: query -- param skipped: index = #.
     119  W/ColorUtils: expected specified color aspects (#:#:#:#)
      53  W/HWUI: Image decoding logging dropped!
      43  E/MediaCodec: Media Quality Service not found.
      43  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      43  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      12  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       8  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       8  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       8  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Unknown dataspace #
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       8  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       7  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       6  W/BasicSecureTextField: 	at rp#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/BasicSecureTextField: 	at nr#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       3  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4400', '6255', '6497', '6899', '7084', '7328', '7478', '8479']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 15
   skipped-frames events=15 max=105 total=739
== Davey: 47
   davey events=47 max=1678ms median=801ms
== NativeLink: 8
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5p_28

```
part g5p_28; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15700 MB RAM
android 9 sdk 28; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
## P — new (1.2.65) alone: first start ×3, cold start ×5, memory, the widget, idle
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST new: TotalTime ms [ 1505 1058 1148 ]; median 1148
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2374 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
COLD new: TotalTime ms [ 841 947 957 1003 823 ]; median 947
PROCESS new: pid 9658 → 9658 (the same process)
MEMGC new-gc1 [new pid 9658]: Java heap 12308 KB, native 39584 KB, total PSS 103886 KB (after GC + trim)
MEMGC new-gc2 [new pid 9658]: Java heap 12296 KB, native 38364 KB, total PSS 102981 KB (after GC + trim)
MEMGC new-gc3 [new pid 9658]: Java heap 13572 KB, native 39104 KB, total PSS 105029 KB (after GC + trim)
## P-W new: the „Моята карта“ widget: placed; after a cold start (the deferred start work) a sign-out / sign-in in the app reaches it
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Моята карта" text="4 × 1" content-desc="Ширина 4 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
WIDGET bound: 1 (ids id=2 ); options 
WIDGET found on home page 1 (resource namespace org.chyavorec.app.dev)
WIDGET45 new placed: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [56 105 822 402]; texts: Читателска карта. Срокът изтече на 26 декември · преди 3 дни. Отваря баркода.|Баркод|изтекъл|Членска карта на читалището. Отваря QR кода.|QR код|; error text: 
SIGNOUT45 w-new dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
CHECK 6 widget after the in-app sign-out [new]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [56 105 822 402]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
LOGIN w-new: no 'Вход' on Моето: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Известия" t
CHECK 6 widget after signing in again [new]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [56 105 822 402]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
## P-I new: idle (frames and CPU) on Начало, Каталог, Моето
IDLE5 nachalo-new: 72 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 72 frames while idle
CPU45 nachalo [new]: 820 ms CPU in 10 s idle (82 ticks)
IDLE5 katalog-new: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 katalog [new]: 20 ms CPU in 10 s idle (2 ticks)
IDLE5 moeto-new: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 moeto [new]: 10 ms CPU in 10 s idle (1 ticks)
CHECK g5p new crashes: FATAL(any process)=0 of the app=0 ANR=0
## P — base (1.2.64) alone: first start ×3, cold start ×5, memory, the widget, idle
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
FIRST base: TotalTime ms [ 737 883 1171 ]; median 883
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-2274x1080-v28
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2319 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-g5p_28-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT g5p_28-base: no hint for the other card at the end of the hub
MEMBER-IN g5p_28-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
COLD base: TotalTime ms [ 880 873 932 1023 916 ]; median 916
PROCESS base: pid 19611 → 19611 (the same process)
MEMGC base-gc1 [base pid 19611]: Java heap 13692 KB, native 42012 KB, total PSS 104014 KB (after GC + trim)
MEMGC base-gc2 [base pid 19611]: Java heap 14028 KB, native 39760 KB, total PSS 102226 KB (after GC + trim)
MEMGC base-gc3 [base pid 19611]: Java heap 13836 KB, native 38772 KB, total PSS 101137 KB (after GC + trim)
## P-W base: the „Моята карта“ widget: placed; after a cold start (the deferred start work) a sign-out / sign-in in the app reaches it
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Моята карта" text="4 × 1" content-desc="Ширина 4 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
WIDGET bound: 1 (ids id=3 ); options 
WIDGET found on home page 1 (resource namespace org.chyavorec.app.dev)
WIDGET45 base placed: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [56 105 822 402]; texts: Читателска карта. Срокът изтече на 26 декември · преди 3 дни. Отваря баркода.|Баркод|изтекъл|Членска карта на читалището. Отваря QR кода.|QR код|; error text: 
SIGNOUT45 w-base dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
CHECK 6 widget after the in-app sign-out [base]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [56 105 822 402]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
LOGIN w-base: no 'Вход' on Моето: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Известия" t
CHECK 6 widget after signing in again [base]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [56 105 822 402]; texts: Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
## P-I base: idle (frames and CPU) on Начало, Каталог, Моето
IDLE5 nachalo-base: 74 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 74 frames while idle
CPU45 nachalo [base]: 1230 ms CPU in 10 s idle (123 ticks)
IDLE5 katalog-base: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 katalog [base]: 0 ms CPU in 10 s idle (0 ticks)
IDLE5 moeto-base: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 moeto [base]: 10 ms CPU in 10 s idle (1 ticks)
CHECK g5p base crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5p_28 (API 28, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5p_28 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: компилиран | Студен старт · 17 | Първи кадър: медиана 967 мс, последен 787 мс | Пълно показване: медиана 1162 мс, последно 811 мс | Топъл старт · 2 | Първи кадър: медиана 114 мс, последен 117 мс | Насечени кадри по екрани | 
DIAG SCREEN (scrolled): text="Студен старт · 17" text="Първи кадър: медиана 967 мс, последен 787 мс" text="Пълно показване: медиана 1162 мс, последно 811 мс" text="Топъл старт · 2" text="Първи кадър: медиана 114 мс, последен 117 мс" text="Насечени кадри по екрани" text="card: 52,7 % от 55 кадъра · най-бавен 264 мс" text="CPU време на кадъра (без видеокартата): средно 235 мс, най-бавен 498 мс" text="my: 51,2 % от 1408 кадъра · най-бавен 353 мс" text="CPU време на кадъра (без видеокартата): средно 221 мс, най-бавен 599 мс" text="settings: 46,9 % от 96 кадъра · най-бавен 263 мс" text="CPU време на кадъра (без видеокартата): средно 140 мс, най-бавен 467 мс" text="news: 43,3 % от 353 кадъра · най-бавен 168 мс" text="CPU
APP W/E lines (pids ['5858', '6824', '6980', '7145', '8149', '8348', '8700', '8873', '9068', '9193', '9378', '9442', '9515', '9580', '9658', '13769', '13879', '15218', '15371', '15520', '15682', '16616', '16796', '17756', '18153', '18347', '18475', '18660', '19001', '19173', '19339', '19403', '19475', '19538', '19611', '23667', '23772']): 754 in 132 groups
      47  E/eglCodecCommon: glUtilsParamSize: unknow param #
      37  W/yavorec.app.de: Unexpected CPU variant for X# using defaults: x#_#
      37  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      37  E/eglCodecCommon: GoldfishAddressSpaceHostMemoryAllocator: ioctl_ping failed for device_type=#, ret=-#
      16  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       8  W/BasicSecureTextField: 	at rp#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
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
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5858', '6824', '6980', '7145', '8149', '8348', '8700', '8873', '9068', '9193', '9378', '9442', '9515', '9580', '9658', '13769', '13879', '15218', '15371', '15520', '15682', '16616', '16796', '17756', '18153', '18347', '18475', '18660', '19001', '19173', '19339', '19403', '19475', '19538', '19611', '23667', '23772']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 21
   skipped-frames events=21 max=44 total=769
== Davey: 19
   davey events=19 max=1041ms median=800ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5p_36x

```
part g5p_36x; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
## P — new (1.2.65) alone: first start ×3, cold start ×5, memory, the widget, idle
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
FIRST new: TotalTime ms [ 6972 7783 5702 ]; median 6972
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7908 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
COLD new: TotalTime ms [ 4222 4120 5122 4748 5756 ]; median 4748
PROCESS new: pid 8893 → 8893 (the same process)
MEMGC new-gc1 [new pid 8893]: Java heap 5404 KB, native 23148 KB, total PSS 76913 KB (after GC + trim)
MEMGC new-gc2 [new pid 8893]: Java heap 8388 KB, native 27280 KB, total PSS 88964 KB (after GC + trim)
MEMGC new-gc3 [new pid 8893]: Java heap 9692 KB, native 28496 KB, total PSS 91421 KB (after GC + trim)
## P-W new: the „Моята карта“ widget: placed; after a cold start (the deferred start work) a sign-out / sign-in in the app reaches it
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets (dev)" text="Touch &amp; hold the widget to move it around the home screen" content-desc="My card widget, 4 wide by 1 high Your nearest due date and your barcode or QR code — one tap away" content-desc="My card" content-desc="Читателска карта. Връщане до 15 октомври · оста
WIDGET bound: 1 (ids id=2 ); options 
WIDGET found on home page 2 (resource namespace org.chyavorec.app.dev)
WIDGET45 new placed: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 26 декември · преди 3 дни. Отваря баркода.|Баркод|Просрочено · 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
SIGNOUT45 w-new dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
CHECK 6 widget after the in-app sign-out [new]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
LOGIN w-new: no 'Вход' on Моето: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Известия" t
CHECK 6 widget after signing in again [new]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
## P-I new: idle (frames and CPU) on Начало, Каталог, Моето
IDLE5 nachalo-new: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 nachalo [new]: 0 ms CPU in 10 s idle (0 ticks)
IDLE5 katalog-new: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 katalog [new]: 10 ms CPU in 10 s idle (1 ticks)
IDLE5 moeto-new: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 moeto [new]: 20 ms CPU in 10 s idle (2 ticks)
CHECK g5p new crashes: FATAL(any process)=0 of the app=0 ANR=0
## P — base (1.2.64) alone: first start ×3, cold start ×5, memory, the widget, idle
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
FIRST base: TotalTime ms [ 4314 3922 4593 ]; median 4314
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4122 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-g5p_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT g5p_36x-base: no hint for the other card at the end of the hub
MEMBER-IN g5p_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
COLD base: TotalTime ms [ 5067 4926 4150 6460 4794 ]; median 4926
PROCESS base: pid 17726 → 17726 (the same process)
MEMGC base-gc1 [base pid 17726]: Java heap 7764 KB, native 26760 KB, total PSS 81005 KB (after GC + trim)
MEMGC base-gc2 [base pid 17726]: Java heap 10432 KB, native 29404 KB, total PSS 91541 KB (after GC + trim)
MEMGC base-gc3 [base pid 17726]: Java heap 10048 KB, native 29476 KB, total PSS 91097 KB (after GC + trim)
## P-W base: the „Моята карта“ widget: placed; after a cold start (the deferred start work) a sign-out / sign-in in the app reaches it
WIDGET Settings row: [text="Добави „Моята карта“" ]
PIN mycard dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets (dev)" text="Touch &amp; hold the widget to move it around the home screen" content-desc="My card widget, 4 wide by 1 high Your nearest due date and your barcode or QR code — one tap away" content-desc="My card" text="Barcode" text="By 15 October · 3 days left" text="QR co
WIDGET bound: 1 (ids id=3 ); options 
WIDGET found on home page 1 (resource namespace org.chyavorec.app.dev)
WIDGET45 base placed: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_icon widget_card_line widget_card_title ]; bounds [67 223 1013 496]; texts: Читателска карта. Срокът изтече на 26 декември · преди 3 дни. Отваря баркода.|Баркод|Просрочено · 3 дни|Членска карта на читалището. Отваря QR кода.|QR код|Членска карта|; error text: 
SIGNOUT45 w-base dialog: []
CHECK 6 widget after the in-app sign-out [base]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
LOGIN w-base: no 'Вход' on Моето: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Членска карта. НЧ „Васил Левски – 1922“. Тихомир Демо Член. Член № 1. Действителен член. Член от 2019 г. · 7 години. Активно членство" text="Докосни за QR кода" text="Вносът за 2026 е платен" text="Искам да прочета" text="Известия" t
CHECK 6 widget after signing in again [base]: views from org.chyavorec.app.dev: 1 [ids: widget_card widget_card_line widget_card_logo widget_card_pill widget_card_pill_icon widget_card_pill_text widget_card_title ]; bounds [67 223 1013 496]; texts: Членска карта на читалището. Отваря QR кода.|Членска карта|QR код|НЧ „Васил Левски – 1922“|; error text: 
## P-I base: idle (frames and CPU) on Начало, Каталог, Моето
IDLE5 nachalo-base: 5 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → REDRAWS — 5 frames while idle
CPU45 nachalo [base]: 0 ms CPU in 10 s idle (0 ticks)
IDLE5 katalog-base: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 katalog [base]: 20 ms CPU in 10 s idle (2 ticks)
IDLE5 moeto-base: 0 frames in 5 s without touch (front org.chyavorec.app.dev/org.chyavorec.app.MainActivity) → PASS (no continuous redraw)
CPU45 moeto [base]: 10 ms CPU in 10 s idle (1 ticks)
CHECK g5p base crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5p_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5p_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.64-dev (2002400) | Профил: компилиран | Студен старт · 17 | Първи кадър: медиана 3948 мс, последен 5842 мс | Пълно показване: медиана 4537 мс, последно 6292 мс | Топъл старт · 2 | Първи кадър: медиана 1350 мс, последен 1816 мс | Насечени кадри по екра
DIAG SCREEN (scrolled): text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.64-dev (2002400)" text="Профил: компилиран" text="Студен старт · 17" text="Първи кадър: медиана 3948 мс, последен 5842 мс" text="Пълно показване: медиана 4537 мс, последно 6292 мс" text="Топъл старт · 2" text="Първи кадър: медиана 1350 мс, последен 1816 мс" text="Насечени кадри по екрани" text="my: 4,3 % от 138 кадъра · най-бавен 2767 мс" text="CPU време на кадъра (без видеокартата): средно 772 мс, най-бавен 3138 мс" text="home: 0,4 % от 255 кадъра · най-бавен 2807 мс" text="CPU време на кадъра (без видеокартата): средно 537 мс, най-бавен 3042 мс" te
APP W/E lines (pids ['4014', '4608', '5015', '5372', '7196', '7394', '7737', '7956', '8189', '8356', '8559', '8643', '8725', '8808', '8893', '11764', '11885', '13243', '13402', '13549', '13744', '14590', '14777', '15686', '16099', '16334', '16480', '16694', '17026', '17213', '17409', '17490', '17567', '17648', '17726', '20485', '20607']): 2932 in 188 groups
     672  W/Codec2Client: query -- param skipped: index = #.
     485  W/ColorUtils: expected specified color aspects (#:#:#:#)
     207  W/HWUI: Image decoding logging dropped!
     168  E/MediaCodec: Media Quality Service not found.
     168  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     168  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      37  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      37  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      37  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      37  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      37  W/HWUI: Unknown dataspace #
      37  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      37  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      27  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      17  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      17  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      16  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      16  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       9  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       8  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       8  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       8  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       8  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       8  W/BasicSecureTextField: 	at rp#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       8  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4014', '4608', '5015', '5372', '7196', '7394', '7737', '7956', '8189', '8356', '8559', '8643', '8725', '8808', '8893', '11764', '11885', '13243', '13402', '13549', '13744', '14590', '14777', '15686', '16099', '16334', '16480', '16694', '17026', '17213', '17409', '17490', '17567', '17648', '17726', '20485', '20607']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 221
   skipped-frames events=221 max=223 total=12258
== Davey: 1197
   davey events=1197 max=3725ms median=856ms
== NativeLink: 31
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5s_26

```
part g5s_26; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-29 00:20:29  4943  4943 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2274 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
## S1. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“
SIGNOUT45 s1 dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
  network OFF: Active default network: none
SIGNOUT45 s1: confirmed and killed at once (pid now: )
  network ON: Active default network: 103
CHECK 2 after the offline sign-out + kill + start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0 → PASS (signed out)
LOGIN again: through the hint „Четеш и в библиотеката?“ (member-only state): [text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text="Номер на картата" text="Главн]
LOGIN again: → „Вход с читателски данни“
LOGIN45 again: right after the sign-in — reader shown; tabs [Днес absent, Четене absent, Профил absent]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" ]
LOGIN again: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище"
CHECK 2 sign in again: tabs right after [Днес absent, Четене absent, Профил absent] → FAIL (not on „Днес“)
CHECK 2 after a cold start: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK g5s crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5s_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5s_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: няма | Студен старт · 11 | Първи кадър: медиана 810 мс, последен 871 мс | Пълно показване: медиана 919 мс, последно 1063 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: няма" text="Студен старт · 11" text="Първи кадър: медиана 810 мс, последен 871 мс" text="Пълно показване: медиана 919 мс, последно 1063 мс" text="Няма записани грешки." content-desc="Наза
APP W/E lines (pids ['5606', '6743', '6910', '7233', '7393', '7575', '7689', '7863', '8334', '8419', '9564']): 275 in 80 groups
      14  E/eglCodecCommon: glUtilsParamSize: unknow param #
      11  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      11  E/ResourceType: Style contains key with bad entry: #
      11  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/BasicSecureTextField: 	at nr#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       6  W/BasicSecureTextField: 	at rp#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       3  W/BasicSecureTextField: 	at h#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at h#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at b#.invoke(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at a#.c(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at a#.invoke(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at hp#.e(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at d#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at a#.e(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at a#.f(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at ya.invoke(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at o#.I(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at im#.n(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at j#.j(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at so#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at gm#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at j#.B(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at vi#.m(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       3  W/BasicSecureTextField: 	at qi#.V(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5606', '6743', '6910', '7233', '7393', '7575', '7689', '7863', '8334', '8419', '9564']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=35 total=132
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5s_36x

```
part g5s_36x; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
INSTALL new alone: Success 6631052 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7594 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
MEMBER42 new: wallet switch library
MEMBER new: two-card wallet (library)
COMPILE new: Success
STATE new: doors 0; library line []; hint []; wallet switch library; reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
SIGNED-IN new: demo reader yes, demo member yes — both confirmed
## S1. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“
SIGNOUT45 s1 dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
  network OFF: Active default network: none
SIGNOUT45 s1: confirmed and killed at once (pid now: )
  network ON: Active default network: 104
CHECK 2 after the offline sign-out + kill + start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0 → PASS (signed out)
LOGIN again: through the hint „Четеш и в библиотеката?“ (member-only state): [text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text="Номер на картата" text="Главн]
LOGIN again: → „Вход с читателски данни“
LOGIN45 again: right after the sign-in — reader shown; tabs [Днес absent, Четене absent, Профил absent]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" ]
LOGIN again: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Библиотека" text="Читалище"
CHECK 2 sign in again: tabs right after [Днес absent, Четене absent, Профил absent] → FAIL (not on „Днес“)
CHECK 2 after a cold start: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK g5s crashes: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5s_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5s_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: компилиран | Студен старт · 11 | Първи кадър: медиана 3611 мс, последен 3380 мс | Пълно показване: медиана 4216 мс, последно 4129 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: компилиран" text="Студен старт · 11" text="Първи кадър: медиана 3611 мс, последен 3380 мс" text="Пълно показване: медиана 4216 мс, последно 4129 мс" text="Няма записани грешки." content-d
APP W/E lines (pids ['4427', '6496', '6724', '7095', '7306', '7541', '7679', '7916', '8278', '8394', '9445']): 1253 in 118 groups
     235  W/Codec2Client: query -- param skipped: index = #.
     172  W/ColorUtils: expected specified color aspects (#:#:#:#)
      70  W/HWUI: Image decoding logging dropped!
      59  E/MediaCodec: Media Quality Service not found.
      59  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      59  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      16  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/BasicSecureTextField: 	at rp#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
      12  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      12  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
      11  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      11  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      11  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      11  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      11  W/HWUI: Unknown dataspace #
      11  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      11  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      11  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/BasicSecureTextField: 	at y#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       7  W/BasicSecureTextField: 	at ky#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       7  W/BasicSecureTextField: 	at mi#.c(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       7  W/BasicSecureTextField: 	at ly#.M#(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       7  W/BasicSecureTextField: 	at ly#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       7  W/BasicSecureTextField: 	at i#.c(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       7  W/BasicSecureTextField: 	at bi#.d(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       6  W/BasicSecureTextField: 	at nr#.a(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       6  W/BasicSecureTextField: 	at p#.h(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
       6  W/BasicSecureTextField: 	at xx#.h(r#-map-id-bfb#d#bc#f#ba#aa#d#a#c#f#a#dfc#f#b#afe:#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4427', '6496', '6724', '7095', '7306', '7541', '7679', '7916', '8278', '8394', '9445']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 56
   skipped-frames events=56 max=190 total=3407
== Davey: 143
   davey events=143 max=4061ms median=897ms
== NativeLink: 11
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5u_26

```
part g5u_26; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15982 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
installed: 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE atrace; atrace categories: gfx view am dalvik input wm res binder_driver sched; mapping app-mapping.txt; android 26
simpleperf: simpleperf I 12-28 23:34:30  5088  5088 main.cpp:49] Simpleperf version 1, revision 2a52d9d531cc
DEVICE: Android SDK built for x86_64 API 26; cpus ; MemTotal 2046988 kB;  EGL
## U0. 1.2.64 alone: install, demo reader + member, „Искам да прочета“, a bell (the catalogue opened in the warm-up = the book seen on 1.2.64)
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2441 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-g5u_26-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT g5u_26-base: no hint for the other card at the end of the hub
MEMBER-IN g5u_26-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Аз обичам Париж」)
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
CAP g45-g5u_26/u0-bell: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Сряда, 6 януари 2027 г., Чес · Богоявление · Йордановден · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара · Премахни напомнянето
BELL 'Богоявление': now SET; snackbar []; leaf: content-desc="Сряда, 6 януари 2027 г., Честит Йордановден!, след 8 дни" text="Богоявление · Йордановден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен
BELL45 'Богоявление': SET
U0 state 1.2.64: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
U0 want 1.2.64: []
CATBOOK base-again [base]: the large book no (result line at y=596 of 2400, after 10 s; shots/w44/cat-base-again.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
## U1. adb install -r of 1.2.65 over it (the same key): still signed in, card, list and bell kept, no crash
U1 adb install -r: Success; now:  versionCode=2002500 minSdk=26 targetSdk=37  versionName=1.2.65-dev 
WHATS-NEW u1-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина…" content-desc=
CHECK 1 hub after the update: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK 1 want after the update: [] → CHECK SCREENS (differs or empty)
CHECK 1 bell after the update 'Богоявление': SET
CHECK 1 crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## U2. The large book after the update (1.2.64 had shown it): first opening today → shown; second → not
CATBOOK after-update-1 [new]: the large book yes (result line at y=1171 of 2400, after 10 s; shots/w44/cat-after-update-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK after-update-2 [new]: the large book no (result line at y=596 of 2400, after 9 s; shots/w44/cat-after-update-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 after the update: first yes (expected yes), second no (expected no) → PASS
## U3. The process killed, cold start: still signed in
CHECK 1 after kill + cold start: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
## U4. The next day (the clock +1 day, 10:00): the book once again, then not
CLOCK → 123008002026.00: device Wed Dec 30 08:00:02 UTC 2026
CATBOOK next-day-1 [new]: the large book yes (result line at y=1171 of 2400, after 10 s; shots/w44/cat-next-day-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK next-day-2 [new]: the large book no (result line at y=596 of 2400, after 9 s; shots/w44/cat-next-day-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 next day: first yes (expected yes), second no (expected no) → PASS
  clock back to network time: Mon Dec 28 23:50:51 UTC 2026
## U5. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“
SIGNOUT45 u5 dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
  network OFF: Active default network: none
SIGNOUT45 u5: confirmed and killed at once (pid now: )
  network ON: Active default network: 103
CHECK 2 after the offline sign-out + kill + start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0 → PASS (signed out)
  once more after a second cold start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0
LOGIN again: through the hint „Четеш и в библиотеката?“ (member-only state)
LOGIN again: the sign-in button NOT found
CHECK 2 sign in again: HARNESS — the sign-in did not complete
CHECK g5u crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5u_26 (API 26, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C g5u_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1
== MISSING: 0 distinct
== SMALL: 1 distinct
   'Виж публикацията'  [1 screens: u0-bell]
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: няма | Първи старт след обновяването | Първи кадър 1262 мс, пълно показване 1623 мс | Студен старт · 10 | Първи кадър: медиана 1152 мс, последен 1335 мс | Пълно показване: медиана 1562 мс, последно 1760 мс | Преди това · Вер
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: няма" text="Първи старт след обновяването" text="Първи кадър 1262 мс, пълно показване 1623 мс" text="Студен старт · 10" text="Първи кадър: медиана 1152 мс, последен 1335 мс" text="Пълно п
APP W/E lines (pids ['5724', '6873', '7087', '8041', '8431', '8616', '8734', '8903', '9226', '9382', '10776', '11438', '11692', '12701', '12780', '13073', '13557', '14108', '14190', '14369', '14446', '15572']): 388 in 79 groups
      26  E/eglCodecCommon: glUtilsParamSize: unknow param #
      22  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
      22  E/ResourceType: Style contains key with bad entry: #
      22  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/BasicSecureTextField: 	at ko#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       8  W/BasicSecureTextField: 	at t#.h(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at n#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at fq#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at b#.invoke(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at t#.c(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at t#.invoke(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at ao#.e(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at d#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at t#.e(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at t#.f(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at ya.invoke(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at j#.I(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at xl#.n(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at c#.j(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at xn#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at vl#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at c#.B(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at ii#.m(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/BasicSecureTextField: 	at di#.V(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5724', '6873', '7087', '8041', '8431', '8616', '8734', '8903', '9226', '9382', '10776', '11438', '11692', '12701', '12780', '13073', '13557', '14108', '14190', '14369', '14446', '15572']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 19
   skipped-frames events=19 max=47 total=685
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## g5u_36x

```
part g5u_36x; APK: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
base APK:  size  bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: devRelease 1.2.65 6c050a4 (R8, baseline profile merged, x86_64 added, throwaway key, versionCode 2002500; w45-devstamp.py: member demo + the demo reader of the dev flavour, yavora demo + guard, no FLAG_SECURE) size 6631052 bytes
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
## U0. 1.2.64 alone: install, demo reader + member, „Искам да прочета“, a bell (the catalogue opened in the warm-up = the book seen on 1.2.64)
INSTALL base alone: Success 6252838 bytes; 1 chyavorec package(s) on the device
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6708 ms
LOGIN45 v1: right after the sign-in — reader shown; tabs [Днес selected, Четене not selected, Профил not selected]; [text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И]
LOGIN v1: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" content-desc="Читателска карта. И
READER-IN asserted (attempt 1): the hub shows „Тихомир Демо Читател“
## M-g5u_36x-base. Member sign-in in the DEMO build (dummy 1 / 000000 answered by TestMemberDemo inside the app)
HINT g5u_36x-base: no hint for the other card at the end of the hub
MEMBER-IN g5u_36x-base: no way to the member sign-in found: text="просрочена" text="Демо заглавие (просрочено)" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="В
HARNESS: the demo member is NOT signed in for base (wallet: none (no switch))
COMPILE base: Success
STATE base: doors 0; library line []; hint []; wallet switch none (no switch); reader name yes; member name no; dues []; scan absent; old „Членство“ group gone
MEMBER42 new: wallet switch library
SIGNED-IN base: demo reader yes, demo member yes — both confirmed
  (want42 1: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「налична  ·  2014 · книга · за възрастни」)
  (want42 2: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
  (want42 3: tapping the row under (W/2, 55 %): View[] > View[] > View[s] > View[c] > TextView[]「Потър, Александра」)
  (want42 4: tapping the row under (W/2, 55 %): View[] > View[] > View[] > View[s] > View[c])
WANT: 4 books added to „Искам да прочета“ (local list) for the carousel
CAP g45-g5u_36x/u0-bell: targets=8 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Сряда, 6 януари 2027 г., Чес · Богоявление · Йордановден · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара · Премахни напомнянето
BELL 'Богоявление': now SET; snackbar []; leaf: content-desc="Сряда, 6 януари 2027 г., Честит Йордановден!, след 8 дни" text="Богоявление · Йордановден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен
BELL45 'Богоявление': SET
U0 state 1.2.64: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
U0 want 1.2.64: []
CATBOOK base-again [base]: the large book no (result line at y=661 of 2400, after 12 s; shots/w44/cat-base-again.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
## U1. adb install -r of 1.2.65 over it (the same key): still signed in, card, list and bell kept, no crash
U1 adb install -r: Success; now:  versionCode=2002500 minSdk=26 targetSdk=37  versionName=1.2.65-dev 
WHATS-NEW u1-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина…" content-desc=
CHECK 1 hub after the update: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
CHECK 1 want after the update: [] → CHECK SCREENS (differs or empty)
CHECK 1 bell after the update 'Богоявление': SET
CHECK 1 crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## U2. The large book after the update (1.2.64 had shown it): first opening today → shown; second → not
CATBOOK after-update-1 [new]: the large book yes (result line at y=1236 of 2400, after 12 s; shots/w44/cat-after-update-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK after-update-2 [new]: the large book no (result line at y=661 of 2400, after 12 s; shots/w44/cat-after-update-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 after the update: first yes (expected yes), second no (expected no) → PASS
## U3. The process killed, cold start: still signed in
CHECK 1 after kill + cold start: reader SIGNED-IN; card [text="ЧИТАТЕЛСКА КАРТА" ]; wallet library; tabs [Днес selected]; guest doors 0
## U4. The next day (the clock +1 day, 10:00): the book once again, then not
CLOCK → 123008002026.00: device Wed Dec 30 08:00:02 UTC 2026
CATBOOK next-day-1 [new]: the large book yes (result line at y=1236 of 2400, after 13 s; shots/w44/cat-next-day-1.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CATBOOK next-day-2 [new]: the large book no (result line at y=661 of 2400, after 15 s; shots/w44/cat-next-day-2.png); top [text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" text="Филтри" text="Полица" text="764 резултата  ·  2446 екзем]
CHECK 3 next day: first yes (expected yes), second no (expected no) → PASS
  clock back to network time: Mon Dec 28 23:58:12 UTC 2026
## U5. Sign-out with the network off, the app killed right after the tap; start again: signed out; sign in again: „Моето“ on „Днес“
SIGNOUT45 u5 dialog: [text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" ]
  network OFF: Active default network: none
SIGNOUT45 u5: confirmed and killed at once (pid now: )
  network ON: Active default network: 103
CHECK 2 after the offline sign-out + kill + start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0 → PASS (signed out)
  once more after a second cold start: reader signed-out; card []; wallet none (no switch); tabs [Днес absent]; guest doors 0
LOGIN again: through the hint „Четеш и в библиотеката?“ (member-only state)
LOGIN again: the sign-in button NOT found
CHECK 2 sign in again: HARNESS — the sign-in did not complete
CHECK g5u crashes since the update: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C g5u_36x (API 36, devRelease): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 2, app process deaths 0
W30C g5u_36x app FATAL blocks: 0; ANR of the app: 0
12-28 23:34:25.717   626  2834 E ActivityManager: ANR in com.google.android.gms.persistent
12-28 23:34:25.717   626  2834 E ActivityManager: PID: 1349
12-28 23:34:25.717   626  2834 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
--
12-28 23:34:38.087   626  3333 E ActivityManager: ANR in com.google.android.as
12-28 23:34:38.087   626  3333 E ActivityManager: PID: 1671
12-28 23:34:38.087   626  3333 E ActivityManager: Reason: executing service com.google.android.as/com.google.android.apps.miphone.aiai.app.AiAiPredictionService, waited 20020ms
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 1 distinct
   View@[303,2297][777,2400]  [1 screens: u0-bell]
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.65-dev (2002500) | Профил: чака | Първи старт след обновяването | Първи кадър 3967 мс, пълно показване 4693 мс | Студен старт · 10 | Първи кадър: медиана 3506 мс, последен 2830 мс | Пълно показване: медиана 4208 мс, последно 4042 мс | Преди това · Вер
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.65-dev (2002500)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 3967 мс, пълно показване 4693 мс" text="Студен старт · 10" text="Първи кадър: медиана 3506 мс, последен 2830 мс" text="Пълно п
APP W/E lines (pids ['4645', '6504', '6693', '7671', '8081', '8299', '8458', '8671', '9006', '9199', '10602', '11307', '11622', '12672', '12796', '13203', '13958', '14351', '14465', '14687', '14791', '15774']): 1766 in 133 groups
     452  W/Codec2Client: query -- param skipped: index = #.
     327  W/ColorUtils: expected specified color aspects (#:#:#:#)
     136  W/HWUI: Image decoding logging dropped!
     113  E/MediaCodec: Media Quality Service not found.
     113  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     113  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      22  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      22  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      22  E/yavorec.app.dev: Not starting debugger since process cannot load the jdwp agent.
      22  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      22  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      22  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      22  W/HWUI: Unknown dataspace #
      22  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       6  W/BasicSecureTextField: 	at ko#.d(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       6  W/BasicSecureTextField: 	at t#.h(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       6  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       6  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=pr#@f#c#
       4  W/BasicSecureTextField: 	at fq#.a(r#-map-id-#b#de#d#c#efe#eeb#c#fafd#a#fecd#a#f#:#)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=ks#@f#c#
       3  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       3  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       3  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       3  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4645', '6504', '6693', '7671', '8081', '8299', '8458', '8671', '9006', '9199', '10602', '11307', '11622', '12672', '12796', '13203', '13958', '14351', '14465', '14687', '14791', '15774']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 76
   skipped-frames events=76 max=194 total=4381
== Davey: 387
   davey events=387 max=3102ms median=810ms
== NativeLink: 22
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'ANR': 2} → crashes.txt
```

