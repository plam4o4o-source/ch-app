# Wave 27 perf: catalogue typing and cold start — NEW (b12889aa) against BASE = main (638b8a33), emulator A/B

TEMPORARY A/B on debug/w30-type (wave 27, stream perf): typing in the catalogue search and the cold start — main
638b8a33 (1.2.45) against the candidate wave27/perf. Harness: w29.sh (typing, part_y) + w30.sh (cold start), analysis
w29.py (main-thread CPU (Running) per doFrame of each interaction, as in [../v143type/index.md](../v143type/index.md))
and w30.py (cold starts).

- BASE = main 638b8a33 (`base`, org.chyavorec.app.b), NEW = wave27/perf (`x`, org.chyavorec.app), MID = main
  638b8a33 + `w30-start.patch` (`h`, org.chyavorec.app.c; DEBUG ONLY, never released: profileable by shell, trace
  sections `w30 …` around the steps of Application.onCreate and MainActivity.onCreate, markers when the root content is
  composed without/with the settings, async sections `w30 bg …` for the background warm-up, and every main-looper
  message as a section `msg …`). All prodRelease (minified) x86_64, throwaway key, compiled speed-profile from the
  APK's baseline profile (as installed from the store).
- Parts `wa33`/`wa36x` (API 33/36): typing as in v143type (test IME, a letter every 350 ms, 3 words with × after each,
  then a word at 120 ms per letter and ×), 8 rounds, each variant in a new process, the order alternating.
  Columns: `worst` — the highest CPU of one doFrame of the interaction; frames over 16/25/30 ms in total;
  `CPU of all frames` — the sum over the doFrames; `main-thread CPU` — all Running time of the main thread.
- Parts `cs33`/`cs36x`: cold starts (`am force-stop` of all three, Home, `am start -W`; the page cache stays warm),
  untraced, CS_R rounds × base/x/h alternating → TotalTime medians; then traced cold starts (Perfetto: sched, atrace
  gfx view am dalvik input wm res binder, the app sections) analysed by `w30.py start`: the startup window
  (android_startups), the phases (bindApplication, activityStart, activityResume, the first doFrame), the main thread
  running / runnable / sleeping / io, the top main-thread slices by CPU, the busiest threads of the app, the share
  of all CPUs busy.
- Host CPUs of the runners differ: compare variants within one part.
- Run 1 (parts `wa33`/`wa36x`, `cs33`/`cs36x`): NEW = wave27/perf 09d4394e (the arriving catalogue rows get their
  cover a frame later). Cold start (h traces): the app's own code on the main thread is a few ms; the time goes to
  waiting — binder under a saturated 2-CPU emulator, the RenderThread creating the EGL context / loading the GL driver
  (API 36: `earlyPreloadGlContext` 1–2 s, which `activityResume` waits for), Skia shader compilation (cache misses) of
  the first frame; from the app: the 5 font files opened again on the main thread in the first frame (the warm-up via
  Resources.getFont does not fill Compose's cache) and background work competing for the CPU.
- Run 2 (parts `cs33`/`cs36x`, CS_R 20): NEW = wave27/perf b12889aa (+ the fonts warmed through Compose's
  FontFamily.Resolver; WorkManager scheduling, download/share pruning and the widget after the first drawn frame).
  `main_fonts` — font files opened on the main thread during the startup.

## Runs and parts

debug/w30-type (runs in runs.txt, latest 47563380471 @ 8c50cb9). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x (API 36). Per-part table: <part>/table.md; screen recordings as frames in <part>/frames/<name>/ and contact sheets in <part>/sheets/. The previous A/B: [../v143type/index.md](../v143type/index.md).

| part | status |
|---|---|
| cs33 | COMPLETE; part=cs33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| cs36x | COMPLETE; part=cs36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| wa33 | COMPLETE; part=wa33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| wa36x | COMPLETE; part=wa36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE)
1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h)
1.2.45 b12889a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW)
app.apk 4766198 bytes
app-base.apk 4763018 bytes
app-mid.apk 4764522 bytes
```

## cs33

```
part cs33; APK: 1.2.45 b12889a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4766198 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 b12889a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4766198 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 7763 64-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 6656 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~8ln_Zckal-l1xH3qT5omNA==/org.chyavorec.app-F8O_MKOhMoOu-Yk84B7MfA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3154 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~IHjacj9J3E0Da8X1JbrunQ==/org.chyavorec.app.b-j0aEAojirUcWIlF_6ow5ng==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /data/app/~~4QBZvWYNuO0FFmS7hJvOSA==/org.chyavorec.app.c-OwkX7WEuwytDKm0WzBIUng==/base.apk| x86_64: [status=verify] [reason=install]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 3380 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~4QBZvWYNuO0FFmS7hJvOSA==/org.chyavorec.app.c-OwkX7WEuwytDKm0WzBIUng==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
the starts: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE);1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h);1.2.45 b12889a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW);
## C0. Warm-up: one cold start of each variant (not counted)
## C1. Round 1: an untraced cold start (am start -W) of each variant, the order alternating
## C2. Round 2: an untraced cold start (am start -W) of each variant, the order alternating
## C3. Round 3: an untraced cold start (am start -W) of each variant, the order alternating
## C4. Round 4: an untraced cold start (am start -W) of each variant, the order alternating
## C5. Round 5: an untraced cold start (am start -W) of each variant, the order alternating
## C6. Round 6: an untraced cold start (am start -W) of each variant, the order alternating
## C7. Round 7: an untraced cold start (am start -W) of each variant, the order alternating
## C8. Round 8: an untraced cold start (am start -W) of each variant, the order alternating
## C9. Round 9: an untraced cold start (am start -W) of each variant, the order alternating
## C10. Round 10: an untraced cold start (am start -W) of each variant, the order alternating
## C11. Round 11: an untraced cold start (am start -W) of each variant, the order alternating
## C12. Round 12: an untraced cold start (am start -W) of each variant, the order alternating
## C13. Round 13: an untraced cold start (am start -W) of each variant, the order alternating
## C14. Round 14: an untraced cold start (am start -W) of each variant, the order alternating
## C15. Round 15: an untraced cold start (am start -W) of each variant, the order alternating
## C16. Round 16: an untraced cold start (am start -W) of each variant, the order alternating
## C17. Round 17: an untraced cold start (am start -W) of each variant, the order alternating
## C18. Round 18: an untraced cold start (am start -W) of each variant, the order alternating
## C19. Round 19: an untraced cold start (am start -W) of each variant, the order alternating
## C20. Round 20: an untraced cold start (am start -W) of each variant, the order alternating
## CT. Traced cold starts (Perfetto): h (MAIN with the startup sections) ×6, base and x ×3
C h@1: startup 2606 ms (TotalTime 2606); main thread: running 177, runnable 485, sleeping 1911, io 9 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 39 ms)
  phases: bindApplication @346 +59 (cpu 33); activityStart @405 +342 (cpu 16); activityResume @786 +219 (cpu 3); first doFrame @1023 +143 (cpu 12); settings ready @1704; end @2606
  w30 (main): Application.super.onCreate @401 +0.0, AppDiagnostics.install @401 +0.3, AppContainer() @401 +0.7, watchReader @402 +0.0, launch setUpBackground @402 +2.6, installSplashScreen @446 +18.7, Activity.super.onCreate @465 +0.2, EdgeToEdge @734 +0.0, onUiStart @734 +5.1, setContent @740 +6.1, AppPerf.attach @746 +0.1, compose content @1041 +0.0, settings null @1041 +0.0, compose content @1704 +0.0, settings ready @1704 +0.0
  w30 (bg): bg setUpBackground @410 +55, bg warmFonts @748 +241, bg warmData @989 +38, bg warmDecor @990 +4
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 99/1206×3, bindApplication 33/59, msg Handler (android.app.ActivityThread$H)  null: # 23/604×4, msg Handler (android.os.Handler)  ad: # 2/4×2, ZygoteInit 2/3, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 1/1×6, ActivityThreadMain 1/241, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/2×2, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  null: # 0/1
  main self wall: binder transaction 813×71, traversal 767×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 534, performCreate:org.chyavorec.app.MainActivity 117, activityResume 43, Compose:recompose 27×42, TextStringSimpleNode::measure 17×28, Compose:initializeView 16, AndroidOwner:measureAndLayout 15×2, TextLayout:initLayout 14×68, Compose:applyChanges 12×42, AndroidOwner:onMeasure 10×4, ResourcesManager#applyConfigurationToResources 8×3, w# setContent 6, bindApplication 6, TextAnnotatedStringNode:measure 6×7, activityStart 5, LZ# decompress block 5×10, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 4, AndroidOwner:draw 4×2, msg Handler (android.os.Handler)  ad: # 4×2, msg Handler (android.app.ActivityThread$H)  null: # 4×4
  threads (running ms): RenderThread 1091, chyavorec.app.c 177, RenderThread 29, DefaultDispatch 27, DefaultDispatch 23, DefaultDispatch 9, DefaultDispatch 5, Signal Catcher 3, Profile Saver 3
  first frame self: binder transaction 73, binder transaction 46, Compose:initializeView 16, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 4, traversal 1, binder transaction 1, Compose:recompose 1, Choreographer#doFrame 0, dispatchApplyInsets 0, binder transaction 0
C h@2: startup 2716 ms (TotalTime 2716); main thread: running 129, runnable 382, sleeping 2029, io 151 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 27 ms)
  phases: bindApplication @198 +616 (cpu 30); activityStart @814 +218 (cpu 8); activityResume @1033 +47 (cpu 2); first doFrame @1082 +8 (cpu 4); settings ready @1961; end @2716
  w30 (main): Application.super.onCreate @780 +0.0, AppDiagnostics.install @780 +0.4, AppContainer() @781 +0.7, watchReader @782 +0.0, launch setUpBackground @782 +0.4, installSplashScreen @999 +3.7, Activity.super.onCreate @1003 +0.2, EdgeToEdge @1027 +0.0, onUiStart @1027 +3.9, setContent @1031 +0.1, AppPerf.attach @1031 +0.1, compose content @1085 +0.0, settings null @1086 +0.0, compose content @1961 +0.0, settings ready @1961 +0.0
  w30 (bg): bg setUpBackground @782 +194, bg warmDecor @1031 +24, bg warmFonts @1100 +337, bg warmData @1118 +6
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 63/760×2, bindApplication 30/616, msg Handler (android.app.ActivityThread$H)  null: # 11/275×4, ZygoteInit 4/4, msg Handler (android.os.Handler)  ad: # 1/1, ActivityThreadMain 1/18, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 0/869, PostFork 0/1, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, MountEmulatedStorage 0/1, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  null: # 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3
  main self wall: msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 869, traversal 590×2, binder transaction 486×70, activityStart 155, Fixup classes 121, postAndWait 76, activityResume 37, AndroidOwner:draw 27×2, bindApplication 26, Compose:recompose 18×21, AppImage:Updating 14, Fixup fields 14, TextLayout:initLayout 14×28, TextStringSimpleNode::measure 10×22, LoadApkAssets(/data/app/~~#QBZvWYNuO#FFmS#hJvOSA==/org.chyavorec.app.c-OwkX#WEuwytDKm#WzBI 10, MapImageFile 10, msg Handler (android.app.ActivityThread$H)  null: # 10×4, createClassloaderNamespace 7×3, setupAngle 5, Compose:applyChanges 5×21, ZygoteInit 4, ID#w=#;h=#;src=AssetInputStream{s=null} 3
  threads (running ms): RenderThread 703, chyavorec.app.c 129, RenderThread 27, DefaultDispatch 20, DefaultDispatch 18, DefaultDispatch 13, Runtime worker  5, ConnectivityThr 4, DefaultDispatch 3
  first frame self: binder transaction 2, traversal 2, Compose:initializeView 1, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, binder transaction 0, animation 0
C h@3: startup 2734 ms (TotalTime 2734); main thread: running 154, runnable 461, sleeping 2088, io 0 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 115 ms)
  phases: bindApplication @136 +103 (cpu 37); activityStart @239 +11 (cpu 6); activityResume @251 +922 (cpu 3); first doFrame @1175 +157 (cpu 4); settings ready @1659; end @2734
  w30 (main): Application.super.onCreate @232 +0.0, AppDiagnostics.install @232 +0.3, AppContainer() @232 +6.4, watchReader @238 +0.0, launch setUpBackground @238 +0.6, installSplashScreen @243 +0.4, Activity.super.onCreate @244 +0.2, EdgeToEdge @246 +0.0, onUiStart @246 +1.8, setContent @248 +0.2, AppPerf.attach @248 +0.1, compose content @1181 +0.0, settings null @1181 +0.0, compose content @1659 +0.0, settings ready @1659 +0.0
  w30 (bg): bg setUpBackground @286 +3355, bg warmDecor @287 +131, bg warmFonts @473 +55, bg warmData @628 +154
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 82/1290×3, bindApplication 37/103, msg Handler (android.app.ActivityThread$H)  null: # 10/935×4, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 4/41×2, ZygoteInit 2/3, msg Handler (android.os.Handler)  ad: # 2/2×2, ActivityThreadMain 1/72, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.os.Handler)  rm#: # 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  null: # 0/0
  main self wall: traversal 710×3, binder transaction 705×71, activityResume 500, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 284, Compose:recompose 114×28, AndroidOwner:draw 95×3, TextStringSimpleNode::measure 88×22, postAndWait 76×2, MapImageFile 44, Compose:applyChanges 18×28, TextLayout:initLayout 10×58, createClassloaderNamespace 8×3, w# AppContainer() 6, ResourcesImpl#updateConfiguration 4×4, makeApplication 4, Open oat file /system_ext/framework/oat/x#_#/androidx.window.sidecar.odex 4, AndroidOwner:onMeasure 4×4, Fixup methods 3, AndroidOwner:outOfFrameExecutor 3×2, ID#w=#;h=#;src=AssetInputStream{s=null} 3, Setup proxies 3, bindApplication 3
  threads (running ms): RenderThread 802, chyavorec.app.c 154, EmojiCompatInit 47, DefaultDispatch 41, RenderThread 24, DefaultDispatch 18, RenderThread 11, Runtime worker  6, Runtime worker  5
  first frame self: binder transaction 145, traversal 4, binder transaction 4, Compose:initializeView 1, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 0, Choreographer#doFrame 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, binder transaction 0
C h@4: startup 2850 ms (TotalTime 2849); main thread: running 165, runnable 622, sleeping 2019, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 27 ms)
  phases: bindApplication @119 +440 (cpu 33); activityStart @559 +287 (cpu 11); activityResume @846 +178 (cpu 3); first doFrame @1025 +30 (cpu 7); settings ready @1708; end @2850
  w30 (main): Application.super.onCreate @546 +0.0, AppDiagnostics.install @546 +0.3, AppContainer() @547 +0.7, watchReader @547 +0.0, launch setUpBackground @547 +0.4, installSplashScreen @778 +15.2, Activity.super.onCreate @793 +0.2, EdgeToEdge @834 +0.0, onUiStart @835 +4.2, setContent @839 +0.1, AppPerf.attach @839 +0.1, compose content @1029 +0.0, settings null @1029 +0.0, compose content @1707 +0.0, settings ready @1708 +0.0
  w30 (bg): bg setUpBackground @549 +229, bg warmDecor @841 +11, bg warmFonts @854 +214, bg warmData @1068 +149
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 88/1259×3, bindApplication 33/440, msg Handler (android.app.ActivityThread$H)  null: # 15/467×4, msg Handler (android.os.Handler)  ad: # 5/8×2, ZygoteInit 4/4, PostFork 2/3, ActivityThreadMain 1/17, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/1×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/1×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 0/647, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0
  main self wall: traversal 802×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 647, binder transaction 628×71, activityResume 176, postAndWait 156×2, Compose:recompose 87×36, setSystemFontMap 58, AndroidOwner:draw 55×3, LoadApkAssets(/data/app/~~#QBZvWYNuO#FFmS#hJvOSA==/org.chyavorec.app.c-OwkX#WEuwytDKm#WzBI 39, MapImageFile 31, initializeJavaContextClassLoader 18, AssetManager::OpenXmlAsset(res/#G.xml) 17, TextLayout:initLayout 14×58, TextStringSimpleNode::measure 11×22, Compose:applyChanges 11×36, performCreate:org.chyavorec.app.MainActivity 8, msg Handler (android.os.Handler)  ad: # 7×2, AssetManager::SetApkAssets 6×2, AndroidOwner:onMeasure 5×4, ZygoteInit 4, Compose:onRemembered 4×20, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 4
  threads (running ms): RenderThread 703, chyavorec.app.c 165, RenderThread 89, DefaultDispatch 32, DefaultDispatch 14, DefaultDispatch 10, DefaultDispatch 9, DefaultDispatch 9, Runtime worker  5
  first frame self: binder transaction 21, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 4, traversal 2, Compose:initializeView 1, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, Choreographer#scheduleVsyncLocked 0, Compose:applyChanges 0, AndroidOwner:onMeasure 0
C h@5: startup 2661 ms (TotalTime 2661); main thread: running 162, runnable 535, sleeping 1944, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 41 ms)
  phases: bindApplication @319 +524 (cpu 29); activityStart @843 +7 (cpu 5); activityResume @850 +219 (cpu 2); first doFrame @1070 +10 (cpu 4); settings ready @1420; end @2661
  w30 (main): Application.super.onCreate @842 +0.0, AppDiagnostics.install @842 +0.3, AppContainer() @842 +0.6, watchReader @842 +0.0, launch setUpBackground @842 +0.3, installSplashScreen @846 +0.2, Activity.super.onCreate @846 +0.2, EdgeToEdge @848 +0.0, onUiStart @848 +0.8, setContent @849 +0.1, AppPerf.attach @849 +0.1, compose content @1073 +0.0, settings null @1073 +0.0, compose content @1420 +0.0, settings ready @1420 +0.0
  w30 (bg): bg setUpBackground @854 +3212, bg warmDecor @854 +191, bg warmFonts @856 +220, bg warmData @1076 +57
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 94/1553×3, bindApplication 29/524, msg Handler (android.app.ActivityThread$H)  null: # 8/227×4, ActivityThreadMain 4/114, PostFork 3/3, msg Handler (android.os.Handler)  ad: # 3/5×2, ZygoteInit 2/2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/6×2, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, MountEmulatedStorage 0/0, CreateThreadPool 0/0
  main self wall: traversal 1066×2, binder transaction 534×70, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 334, activityResume 206, AppImage:UpdateCodeItemAndNterp 94, AndroidOwner:onMeasure 65×4, Compose:recompose 35×33, TextLayout:initLayout 25×28, TextStringSimpleNode::measure 15×22, MapImageFile 13, ID#w=#;h=#;src=AssetInputStream{s=null} 6, createClassloaderNamespace 5×3, msg Handler (android.os.Handler)  ad: # 5×2, Fixup objects 5, AndroidOwner:draw 4×2, Compose:applyChanges 4×21, bindApplication 4, PostFork 3, postAndWait 2, AndroidOwner:onLayout 2×2
  threads (running ms): RenderThread 866, chyavorec.app.c 162, DefaultDispatch 22, RenderThread 20, DefaultDispatch 18, DefaultDispatch 15, ConnectivityThr 3, Runtime worker  3, Runtime worker  2
  first frame self: binder transaction 5, Compose:initializeView 1, Compose:recompose 1, traversal 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 0, dispatchApplyInsets 0, binder transaction 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, binder transaction 0
C h@6: startup 2819 ms (TotalTime 2819); main thread: running 199, runnable 423, sleeping 2175, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 94 ms)
  phases: bindApplication @261 +146 (cpu 33); activityStart @407 +325 (cpu 9); activityResume @743 +85 (cpu 2); first doFrame @872 +44 (cpu 9); settings ready @1692; end @2819
  w30 (main): Application.super.onCreate @402 +0.0, AppDiagnostics.install @402 +0.3, AppContainer() @402 +0.6, watchReader @403 +0.0, launch setUpBackground @403 +0.4, installSplashScreen @422 +0.6, Activity.super.onCreate @423 +0.2, EdgeToEdge @615 +0.0, onUiStart @615 +20.0, setContent @635 +0.2, AppPerf.attach @635 +0.1, compose content @881 +0.0, settings null @881 +0.0, compose content @1692 +0.0, settings ready @1692 +0.0
  w30 (bg): bg setUpBackground @407 +3366, bg warmFonts @737 +120, bg warmData @857 +315, bg warmDecor @857 +4
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 115/1169×2, bindApplication 33/146, msg Handler (android.app.ActivityThread$H)  null: # 12/465×4, ActivityThreadMain 7/77, ZygoteInit 1/1, PostFork 0/0, msg Handler (android.os.Handler)  ad: # 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/1×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/4×3, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, CreateThreadPool 0/0
  main self wall: traversal 946×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 772, binder transaction 495×71, performCreate:org.chyavorec.app.MainActivity 135, AndroidOwner:draw 38×2, TextLayout:initLayout 32×28, activityResume 30, ActivityThreadMain 30, Compose:recompose 30×21, TextStringSimpleNode::measure 19×22, Waiting for workers 18, Compose:applyChanges 7×21, AndroidOwner:onMeasure 6×4, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 5, LZ# decompress block 5×4, createClassloaderNamespace 4×3, postAndWait 4, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 4×3, AssetManager::OpenNonAssetFd(res/X#.ttf) 3, AssetManager::OpenNonAssetFd(res/w#.ttf) 3, makeApplication 3, LoadApkAssets(/data/app/~~#QBZvWYNuO#FFmS#hJvOSA==/org.chyavorec.app.c-OwkX#WEuwytDKm#WzBI 3
  threads (running ms): RenderThread 1108, chyavorec.app.c 199, DefaultDispatch 20, RenderThread 20, DefaultDispatch 17, DefaultDispatch 17, DefaultDispatch 11, ADB-JDWP Connec 3, ConnectivityThr 3
  first frame self: binder transaction 17, binder transaction 9, traversal 7, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 5, binder transaction 2, Compose:initializeView 2, Compose:recompose 1, dispatchApplyInsets 0, Compose:applyChanges 0, AndroidOwner:onLayout 0
C base@1: startup 2029 ms (TotalTime 2029); main thread: running 152, runnable 445, sleeping 1403, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 28 ms)
  phases: bindApplication @263 +409 (cpu 36); activityStart @673 +186 (cpu 7); activityResume @859 +143 (cpu 7); first doFrame @1039 +131 (cpu 5); end @2029
  main top-level by cpu: Choreographer#doFrame 73/831×3, bindApplication 36/409, activityStart 7/186, activityResume 7/143, ZygoteInit 2/2, ActivityThreadMain 1/4, AndroidOwner:outOfFrameExecutor 0/1×2, PostFork 0/1, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, EmojiCompat.EmojiCompatInitializer.run 0/0, CreateThreadPool 0/0
  main self wall: binder transaction 615×70, traversal 356×2, postAndWait 99, activityResume 87, ProcessLifecycleInitializer 64×2, Compose:recompose 40×29, LZ# decompress block 24×10, bindApplication 16, AndroidOwner:draw 15×2, TextLayout:initLayout 14×28, PlatformInitializer 12, Choreographer#doFrame 12×3, createClassloaderNamespace 11×3, TextStringSimpleNode::measure 9×22, Fixup classes 8, ResourcesImpl#updateConfiguration 5×4, Compose:applyChanges 5×21, dispatchApplyInsets 4×2, ID#w=#;h=#;src=AssetInputStream{s=null} 4, Setup proxies 4, setSystemFontMap 4, performCreate:org.chyavorec.app.MainActivity 3
  threads (running ms): RenderThread 434, chyavorec.app.b 152, RenderThread 38, DefaultDispatch 19, DefaultDispatch 17, DefaultDispatch 16, DefaultDispatch 5, shader-pool 2, DefaultDispatch 1
  first frame self: binder transaction 86, binder transaction 35, dispatchApplyInsets 4, Compose:initializeView 2, traversal 2, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 1, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, setMaxDequeuedBufferCount 0
C x@1: startup 2668 ms (TotalTime 2668); main thread: running 131, runnable 374, sleeping 2134, io 0 ms; all CPUs busy 98% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @303 +90 (cpu 37); activityStart @393 +279 (cpu 14); activityResume @693 +47 (cpu 3); first doFrame @741 +15 (cpu 5); end @2668
  main top-level by cpu: Choreographer#doFrame 58/1242×2, bindApplication 37/90, activityStart 14/279, ZygoteInit 4/24, activityResume 3/47, ActivityThreadMain 1/51, AndroidOwner:outOfFrameExecutor 0/0×2, PostFork 0/0, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, CreateThreadPool 0/0, MSG_INSETS_CONTROL_CHANGED 0/0
  main self wall: traversal 976×2, binder transaction 344×71, postAndWait 146, Theme::ApplyStyle 95×7, ZygoteInit 24, Compose:recompose 21×21, performCreate:org.chyavorec.app.MainActivity 20, activityResume 17, MapImageFile 14, TextLayout:initLayout 14×28, AndroidOwner:draw 8×2, bindApplication 8, AssetManager::GetResourceLocales 8×4, ID#w=#;h=#;src=AssetInputStream{s=null} 5, activityStart 5, Lock contention on a monitor lock (owner tid: #) 4×2, Compose:applyChanges 4×21, makeApplication 4, /system_ext/framework/androidx.window.sidecar.jar 3, AndroidOwner:onMeasure 3×4, Fixup fields 3, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 3
  threads (running ms): RenderThread 1050, g.chyavorec.app 131, RenderThread 32, DefaultDispatch 26, DefaultDispatch 8, binder:15106_2 6, DefaultDispatch 6, Runtime worker  6, Runtime worker  3
  first frame self: traversal 7, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 3, Compose:initializeView 2, binder transaction 2, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, binder transaction 0, AndroidOwner:onMeasure 0, binder transaction 0
C base@2: startup 3002 ms (TotalTime 3002); main thread: running 183, runnable 259, sleeping 2537, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 39 ms)
  phases: bindApplication @132 +197 (cpu 25); activityStart @329 +18 (cpu 16); activityResume @348 +471 (cpu 11); first doFrame @820 +392 (cpu 4); end @3002
  main top-level by cpu: Choreographer#doFrame 117/1270×3, bindApplication 25/197, activityStart 16/18, activityResume 11/471, ZygoteInit 1/1, ActivityThreadMain 1/96, AndroidOwner:outOfFrameExecutor 0/33×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, MSG_INSETS_CONTROL_CHANGED 0/0, CreateThreadPool 0/0
  main self wall: binder transaction 845×71, traversal 629×3, activityResume 283, AndroidOwner:draw 69×3, Compose:recompose 46×36, Fixup classes 23, postAndWait 20, TextLayout:initLayout 20×58, TextStringSimpleNode::measure 10×22, Compose:applyChanges 9×36, performCreate:org.chyavorec.app.MainActivity 9, computePalette 9×13, dispatchApplyInsets 8×2, bindApplication 7, Choreographer#doFrame 7×3, AndroidOwner:onMeasure 7×4, ID#w=#;h=#;src=AssetInputStream{s=null} 6, activityStart 5, TextAnnotatedStringNode:measure 5×7, MapImageFile 5, AssetManager::OpenNonAssetFd(res/nw.ttf) 4, Setup proxies 3
  threads (running ms): RenderThread 1151, chyavorec.app.b 183, RenderThread 37, DefaultDispatch 36, RenderThread 36, DefaultDispatch 21, DefaultDispatch 12, DefaultDispatch 9, DefaultDispatch 3
  first frame self: binder transaction 360, binder transaction 14, dispatchApplyInsets 8, binder transaction 7, traversal 1, Compose:initializeView 1, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0
C x@2: startup 2578 ms (TotalTime 2577); main thread: running 158, runnable 580, sleeping 1816, io 0 ms; all CPUs busy 98% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @195 +775 (cpu 24); activityStart @969 +145 (cpu 8); activityResume @1122 +66 (cpu 3); first doFrame @1190 +72 (cpu 8); end @2578
  main top-level by cpu: Choreographer#doFrame 98/1103×3, bindApplication 24/775, activityStart 8/145, ActivityThreadMain 4/144, perfetto_hprof init. 3/3, activityResume 3/66, ZygoteInit 1/1, AndroidOwner:outOfFrameExecutor 1/1×2, PostFork 0/0, MountEmulatedStorage 0/0, MSG_INSETS_CONTROL_CHANGED 0/0, CreateThreadPool 0/0
  main self wall: binder transaction 984×70, traversal 766×2, setSystemFontMap 95, postAndWait 41, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 38, activityResume 35, AndroidOwner:draw 31×2, Compose:recompose 31×32, TextLayout:initLayout 26×28, dispatchApplyInsets 22×2, Compose:applyChanges 10×21, AndroidOwner:onMeasure 6×4, performCreate:org.chyavorec.app.MainActivity 6, MapImageFile 6, TextStringSimpleNode::measure 5×22, bindApplication 5, ID#w=#;h=#;src=AssetInputStream{s=null} 5, ActivityThreadMain 4, makeApplication 3, perfetto_hprof init. 3, Choreographer#doFrame 3×3, VdexFile::OpenAtAddress /data/app/~~#ln_Zckal-l#xH#qT#omNA==/org.chyavorec.app-F#O_MKOhMoO 3
  threads (running ms): RenderThread 796, g.chyavorec.app 158, RenderThread 34, DefaultDispatch 17, DefaultDispatch 7, DefaultDispatch 4, Runtime worker  3, Runtime worker  2, shader-pool 2
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 38, dispatchApplyInsets 21, binder transaction 7, traversal 3, Compose:initializeView 1, Compose:recompose 1, AndroidOwner:onLayout 0, measure 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0
C base@3: startup 2371 ms (TotalTime 2370); main thread: running 133, runnable 272, sleeping 1915, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 28 ms)
  phases: bindApplication @213 +398 (cpu 30); activityStart @611 +14 (cpu 6); activityResume @626 +330 (cpu 4); first doFrame @956 +77 (cpu 5); end @2371
  main top-level by cpu: Choreographer#doFrame 64/931×2, bindApplication 30/398, activityStart 6/14, activityResume 4/330, CreateThreadPool 3/6, ActivityThreadMain 3/72, ZygoteInit 2/6, AndroidOwner:outOfFrameExecutor 0/9×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, MSG_INSETS_CONTROL_CHANGED 0/2
  main self wall: traversal 762×2, binder transaction 591×71, activityResume 197, postAndWait 33, Compose:recompose 19×21, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 14, TextLayout:initLayout 13×28, Fixup imt 12, MapImageFile 10, TextStringSimpleNode::measure 10×22, makeApplication 10, madvising /data/app/~~IHjacj#J#E#Da#X#JbrunQ==/org.chyavorec.app.b-j#aEAojirUcWIlF_#ow#ng= 9×3, Open oat file /data/app/~~IHjacj#J#E#Da#X#JbrunQ==/org.chyavorec.app.b-j#aEAojirUcWIlF_#ow 8, createClassloaderNamespace 8×3, CreateThreadPool 6, ZygoteInit 6, Compose:applyChanges 5×21, bindApplication 4, ResourcesManager#getResources 4×3, AndroidOwner:draw 3×2, AndroidOwner:onMeasure 3×4, ID#w=#;h=#;src=AssetInputStream{s=null} 3
  threads (running ms): RenderThread 865, chyavorec.app.b 133, RenderThread 37, DefaultDispatch 24, DefaultDispatch 15, DefaultDispatch 13, DefaultDispatch 8, Runtime worker  5, shader-pool 5
  first frame self: binder transaction 30, binder transaction 23, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 14, traversal 6, Compose:initializeView 2, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, binder transaction 0
C x@3: startup 2738 ms (TotalTime 2738); main thread: running 181, runnable 466, sleeping 2005, io 4 ms; all CPUs busy 94% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @284 +440 (cpu 28); activityStart @724 +106 (cpu 18); activityResume @834 +266 (cpu 8); first doFrame @1101 +16 (cpu 4); end @2738
  main top-level by cpu: Choreographer#doFrame 97/1437×3, bindApplication 28/440, activityStart 18/106, activityResume 8/266, ZygoteInit 4/4, ActivityThreadMain 1/73, perfetto_hprof init. 0/0, CreateThreadPool 0/0, PostFork 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, MountEmulatedStorage 0/0, MSG_INSETS_CONTROL_CHANGED 0/1
  main self wall: traversal 1141×3, binder transaction 544×70, activityResume 235, postAndWait 172×2, Compose:recompose 32×36, TextLayout:initLayout 31×58, ResourcesImpl#updateConfiguration 22×4, LZ# decompress block 17, Lock contention on a monitor lock (owner tid: #) 16, AppImage:UpdateCodeItemAndNterp 15, ResourcesManager#createBaseActivityResources 12, Compose:applyChanges 7×36, performCreate:org.chyavorec.app.MainActivity 6, ID#w=#;h=#;src=AssetInputStream{s=null} 6, makeApplication 5, AndroidOwner:onMeasure 5×4, activityStart 5, AndroidOwner:draw 5×3, bindApplication 4, Compose:onRemembered 4×20, AssetManager::OpenXmlAsset(res/layout/screen_simple.xml) 4, ZygoteInit 4
  threads (running ms): RenderThread 1045, g.chyavorec.app 181, RenderThread 36, DefaultDispatch 21, DefaultDispatch 6, DefaultDispatch 6, DefaultDispatch 4, Runtime worker  4, DefaultDispatch 2
  first frame self: binder transaction 8, binder transaction 2, traversal 2, Compose:initializeView 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, binder transaction 0
## CZ. Totals (untraced cold starts; base = MAIN 638b8a33, x = candidate, h = MAIN + trace sections)
TOTALS base: n 20, TotalTime median 2605 ms (IQR 2364–2740), mean 2585, min 2211, max 3199; WaitTime median 2612; all: 3199 2667 2732 2303 2658 2937 2576 2806 2807 2545 2485 2335 2662 2634 2227 2453 2211 2236 2476 2742
TOTALS x: n 20, TotalTime median 2491 ms (IQR 2335–2858), mean 2576, min 2132, max 3132; WaitTime median 2507; all: 2874 2497 2808 2233 2440 2788 2965 2310 2702 2877 2200 2132 2394 3132 2893 2376 2725 2485 2325 2366
TOTALS h: n 20, TotalTime median 2531 ms (IQR 2388–2763), mean 2634, min 2138, max 3697; WaitTime median 2534; all: 3697 2728 2138 2931 3087 2713 2858 2767 2369 2387 2371 2500 2503 2439 2752 2535 2697 2527 2390 2288
traced cold starts, medians (ms; busy_pct — all CPUs) | n | total | startup | run | runnable | sleep | io | busy_pct | bind | bind_cpu | astart | astart_cpu | aresume | gap_resume_first | first_at | first | first_cpu | ready_at | main_fonts
---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
h | 6 | 2725 | 2725 | 164 | 473 | 2024 | 0 | 98 | 293 | 33 | 252 | 8 | 199 | 1 | 1048 | 37 | 6 | 1698 | 5
base | 3 | 2370 | 2371 | 152 | 272 | 1915 | 0 | 98 | 398 | 30 | 18 | 8 | 330 | 0 | 956 | 130 | 5 | - | 5
x | 3 | 2668 | 2668 | 158 | 466 | 2005 | 0 | 98 | 440 | 28 | 145 | 14 | 66 | 1 | 1101 | 16 | 5 | - | 0
CRASH: FATAL 0; ANR 0; traces kept: 6
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5477', '8412', '9103', '9349', '9846', '10077', '10306', '10564', '10788', '11015', '11267', '11492', '11730', '11968', '12285', '12532', '12766', '12991', '13234', '13535', '13777', '14003', '14255', '15106', '15292', '15478']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 89
   skipped-frames events=89 max=182 total=4608
== Davey: 116
   davey events=116 max=3977ms median=1358ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## cs36x

```
part cs36x; APK: 1.2.45 b12889a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4766198 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 b12889a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4766198 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3838 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~x2OGs21lkPtNHNsQJyy85Q==/org.chyavorec.app-sYr6TDMvza-N2SmmvEtP0Q==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~sJTCpJpfGStdgegIMcjYgA==/org.chyavorec.app.b-JXxocCo-VzfRSeGqkWjPbw==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3044 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~sJTCpJpfGStdgegIMcjYgA==/org.chyavorec.app.b-JXxocCo-VzfRSeGqkWjPbw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~i1UNl8enZRn8MaLriK5CVA==/org.chyavorec.app.c-UoRxhbUsDPnOVUlYHxugzg==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 3255 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~i1UNl8enZRn8MaLriK5CVA==/org.chyavorec.app.c-UoRxhbUsDPnOVUlYHxugzg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]|
the starts: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE);1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h);1.2.45 b12889a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW);
## C0. Warm-up: one cold start of each variant (not counted)
## C1. Round 1: an untraced cold start (am start -W) of each variant, the order alternating
## C2. Round 2: an untraced cold start (am start -W) of each variant, the order alternating
## C3. Round 3: an untraced cold start (am start -W) of each variant, the order alternating
## C4. Round 4: an untraced cold start (am start -W) of each variant, the order alternating
## C5. Round 5: an untraced cold start (am start -W) of each variant, the order alternating
## C6. Round 6: an untraced cold start (am start -W) of each variant, the order alternating
## C7. Round 7: an untraced cold start (am start -W) of each variant, the order alternating
## C8. Round 8: an untraced cold start (am start -W) of each variant, the order alternating
## C9. Round 9: an untraced cold start (am start -W) of each variant, the order alternating
## C10. Round 10: an untraced cold start (am start -W) of each variant, the order alternating
## C11. Round 11: an untraced cold start (am start -W) of each variant, the order alternating
## C12. Round 12: an untraced cold start (am start -W) of each variant, the order alternating
## C13. Round 13: an untraced cold start (am start -W) of each variant, the order alternating
## C14. Round 14: an untraced cold start (am start -W) of each variant, the order alternating
## C15. Round 15: an untraced cold start (am start -W) of each variant, the order alternating
## C16. Round 16: an untraced cold start (am start -W) of each variant, the order alternating
## C17. Round 17: an untraced cold start (am start -W) of each variant, the order alternating
## C18. Round 18: an untraced cold start (am start -W) of each variant, the order alternating
## C19. Round 19: an untraced cold start (am start -W) of each variant, the order alternating
## C20. Round 20: an untraced cold start (am start -W) of each variant, the order alternating
## CT. Traced cold starts (Perfetto): h (MAIN with the startup sections) ×6, base and x ×3
C h@1: startup 2074 ms (TotalTime 2073); main thread: running 138, runnable 759, sleeping 1121, io 19 ms; all CPUs busy 95% of 2; font files opened on main 5 (their parent slices 75 ms)
  phases: bindApplication @450 +295 (cpu 23); activityStart @764 +197 (cpu 6); activityResume @996 +824 (cpu 12); first doFrame @1830 +15 (cpu 6); settings ready @1850; end @2074
  w30 (main): Application.super.onCreate @737 +0.0, AppDiagnostics.install @737 +0.3, AppContainer() @738 +0.5, watchReader @738 +0.0, launch setUpBackground @738 +0.3, installSplashScreen @847 +5.8, Activity.super.onCreate @853 +0.1, EdgeToEdge @919 +0.0, onUiStart @919 +15.2, setContent @934 +0.1, AppPerf.attach @934 +0.0, compose content @1836 +0.0, settings null @1836 +0.0, compose content @1849 +0.0, settings ready @1850 +0.0
  w30 (bg): bg setUpBackground @746 +184, bg warmDecor @948 +5, bg warmFonts @953 +141, bg warmData @1094 +64
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 65/233×3, bindApplication 23/295, msg Handler (android.app.ActivityThread$H)  null: # 22/1061×5, msg Handler (android.os.Handler)  ad: # 4/14×2, setCoreSettings 3/14, ZygoteInit 1/34, ActivityThreadMain 1/29, MountEmulatedStorage 0/1, PostFork 0/14, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/3×3
  main self wall: activityResume 779, binder transaction 271×75, LZ# decompress block 113×9, activityStart 71, traversal 67×2, Compose:applyChanges 65×21, ZygoteInit 34, performCreate:org.chyavorec.app.MainActivity 29, postAndWait 24, Compose:recompose 24×21, ActivityThreadMain 22, Fixup objects 18, onPostCreate 16, TextStringSimpleNode::measure 16×22, performStart:org.chyavorec.app.MainActivity 15, PostFork 14, setCoreSettings 14, msg Handler (android.os.Handler)  ad: # 14×2, AssetManager::SetConfiguration 13×6, performResume:org.chyavorec.app.MainActivity 11, makeApplication 6, getAndroidPixels 5
  threads (running ms): RenderThread 498, chyavorec.app.c 138, DefaultDispatch 28, DefaultDispatch 18, hwuiTask0 11, DefaultDispatch 6, shader-pool 4, DefaultDispatch 3, TracingMuxer 3
  first frame self: binder transaction 5, traversal 4, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 3, binder transaction 1, Compose:initializeView 1, Compose:recompose 0, binder transaction 0, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0
C h@2: startup 2556 ms (TotalTime 2556); main thread: running 140, runnable 770, sleeping 523, io 999 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 18 ms)
  phases: bindApplication @640 +1307 (cpu 37); activityStart @1958 +73 (cpu 9); activityResume @2033 +190 (cpu 4); first doFrame @2224 +62 (cpu 3); settings ready @2287; end @2556
  w30 (main): Application.super.onCreate @1936 +0.0, AppDiagnostics.install @1936 +0.3, AppContainer() @1936 +3.6, watchReader @1940 +0.0, launch setUpBackground @1940 +0.4, installSplashScreen @1973 +0.2, Activity.super.onCreate @1974 +0.1, EdgeToEdge @2028 +0.0, onUiStart @2028 +1.9, setContent @2030 +0.3, AppPerf.attach @2031 +0.0, compose content @2232 +0.0, settings null @2232 +0.0, compose content @2287 +0.0, settings ready @2287 +0.0
  w30 (bg): bg setUpBackground @1952 +75, bg warmDecor @2032 +16, bg warmFonts @2048 +151, bg warmData @2198 +18
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 67/391×4, bindApplication 37/1307, msg Handler (android.app.ActivityThread$H)  null: # 15/272×5, PostFork 4/63, msg Handler (android.os.Handler)  ad: # 2/3×2, ZygoteInit 2/36, ActivityThreadMain 1/60, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, MountEmulatedStorage 0/0, setCoreSettings 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/1×3
  main self wall: Open oat file /data/app/~~i#UNl#enZRn#MaLriK#CVA==/org.chyavorec.app.c-UoRxhbUsDPnOVUlYHxu 800, activityResume 177, Lock contention on a monitor lock (owner tid: #) 175, LZ# decompress block 154×9, binder transaction 140×79, AppImage:Updating 118, traversal 100×3, Compose:recompose 82×28, postAndWait 78×2, PostFork 63, AndroidOwner:draw 57×3, bindApplication 45, Theme::ApplyStyle 39×7, setSystemFontMap 37, Fixup methods 36, ZygoteInit 36, ActivityThreadMain 31, AssetManager::SetConfiguration 24×6, TextStringSimpleNode::measure 16×22, Fixup classes 9, activityStart 9, Compose:initializeView 6
  threads (running ms): chyavorec.app.c 140, RenderThread 112, hwuiTask1 66, DefaultDispatch 16, DefaultDispatch 14, DefaultDispatch 5, DefaultDispatch 5, DefaultDispatch 4, binder:12559_2 3
  first frame self: traversal 39, binder transaction 10, Compose:initializeView 6, binder transaction 5, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, binder transaction 0, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0, dispatchApplyInsets 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C h@3: startup 2681 ms (TotalTime 2680); main thread: running 110, runnable 492, sleeping 2055, io 8 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 140 ms)
  phases: bindApplication @237 +95 (cpu 27); activityStart @338 +32 (cpu 5); activityResume @370 +1629 (cpu 5); first doFrame @1999 +23 (cpu 7); settings ready @2115; end @2681
  w30 (main): Application.super.onCreate @328 +0.0, AppDiagnostics.install @328 +0.3, AppContainer() @328 +0.5, watchReader @329 +0.0, launch setUpBackground @329 +0.2, installSplashScreen @351 +0.2, Activity.super.onCreate @352 +0.1, EdgeToEdge @363 +0.0, onUiStart @363 +0.7, setContent @364 +0.1, AppPerf.attach @364 +0.0, compose content @2006 +0.0, settings null @2006 +0.0, compose content @2115 +0.0, settings ready @2115 +0.0
  w30 (bg): bg setUpBackground @334 +3268, bg warmDecor @366 +159, bg warmFonts @367 +72, bg warmData @438 +458
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 50/587×2, bindApplication 27/95, msg Handler (android.app.ActivityThread$H)  null: # 11/1667×5, ZygoteInit 3/11, ActivityThreadMain 1/39, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 0/92, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.os.Handler)  ad: # 0/8, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3
  main self wall: activityResume 1610, postAndWait 219, TextStringSimpleNode::measure 116×22, binder transaction 108×78, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 92, Compose:recompose 80×21, traversal 65×2, Fixup imt 22, ActivityThreadMain 21, Compose:applyChanges 19×21, Decoding #x# bitmap 19, LZ# decompress block 18×9, getAndroidPixels 16, ZygoteInit 11, performCreate:org.chyavorec.app.MainActivity 9, activityStart 9, msg Handler (android.os.Handler)  ad: # 8, bindApplication 8, AndroidOwner:draw 7×2, Constructing StaticLayout 6×24, dispatchApplyInsets 4×2, CommonPool 4
  threads (running ms): RenderThread 552, chyavorec.app.c 110, hwuiTask0 91, DefaultDispatch 30, DefaultDispatch 22, DefaultDispatch 7, TracingMuxer 3, shader-pool 2, DefaultDispatch 2
  first frame self: binder transaction 9, binder transaction 5, dispatchApplyInsets 4, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, traversal 1, Compose:initializeView 1, binder transaction 1, Choreographer#doFrame 1, Compose:recompose 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C h@4: startup 2289 ms (TotalTime 2288); main thread: running 102, runnable 715, sleeping 1244, io 28 ms; all CPUs busy 99% of 2; font files opened on main 5 (their parent slices 39 ms)
  phases: bindApplication @280 +486 (cpu 29); activityStart @835 +123 (cpu 5); activityResume @958 +979 (cpu 3); first doFrame @1940 +8 (cpu 4); settings ready @1957; end @2289
  w30 (main): Application.super.onCreate @731 +0.0, AppDiagnostics.install @731 +0.4, AppContainer() @731 +0.6, watchReader @732 +0.0, launch setUpBackground @732 +24.8, installSplashScreen @914 +0.2, Activity.super.onCreate @915 +0.1, EdgeToEdge @931 +0.0, onUiStart @932 +7.6, setContent @939 +0.1, AppPerf.attach @939 +0.0, compose content @1943 +0.0, settings null @1943 +0.0, compose content @1957 +0.0, settings ready @1957 +0.0
  w30 (bg): bg setUpBackground @779 +3207, bg warmDecor @980 +94, bg warmFonts @1074 +183, bg warmData @1258 +27
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 45/327×3, bindApplication 29/486, msg Handler (android.app.ActivityThread$H)  null: # 9/1144×5, ZygoteInit 3/8, msg Handler (android.os.Handler)  ad: # 2/12×2, ActivityThreadMain 1/8, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 0/16, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/5×3
  main self wall: activityResume 960, bindApplication 181, binder transaction 159×76, postAndWait 98, Fixup classes 88, traversal 78×2, Compose:recompose 56×21, AssetManager::SetConfiguration 52×6, AppImage:UpdateCodeItemAndNterp 48, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 36, TextStringSimpleNode::measure 27×22, w# launch setUpBackground 25, AndroidOwner:draw 17×2, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 16, Compose:applyChanges 15×21, Open oat file /data/app/~~i#UNl#enZRn#MaLriK#CVA==/org.chyavorec.app.c-UoRxhbUsDPnOVUlYHxu 15, getAndroidPixels 13, msg Handler (android.os.Handler)  ad: # 12×2, performCreate:org.chyavorec.app.MainActivity 12, EmojiCompatInitializer 12, madvising /data/app/~~i#UNl#enZRn#MaLriK#CVA==/org.chyavorec.app.c-UoRxhbUsDPnOVUlYHxugzg= 10×3, activityStart 9
  threads (running ms): RenderThread 413, chyavorec.app.c 102, DefaultDispatch 32, DefaultDispatch 19, DefaultDispatch 11, hwuiTask0 10, perfetto_hprof_ 6, DefaultDispatch 5, ADB-JDWP Connec 4
  first frame self: binder transaction 2, binder transaction 2, Compose:initializeView 1, traversal 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 1, binder transaction 0, dispatchApplyInsets 0, binder transaction 0, binder transaction 0
C h@5: startup 1799 ms (TotalTime 1798); main thread: running 98, runnable 447, sleeping 1055, io 156 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 9 ms)
  phases: bindApplication @375 +123 (cpu 25); activityStart @502 +40 (cpu 9); activityResume @546 +924 (cpu 3); first doFrame @1471 +132 (cpu 3); settings ready @1614; end @1799
  w30 (main): Application.super.onCreate @491 +0.0, AppDiagnostics.install @491 +0.3, AppContainer() @492 +0.5, watchReader @492 +0.0, launch setUpBackground @492 +0.3, installSplashScreen @526 +0.2, Activity.super.onCreate @527 +0.1, EdgeToEdge @542 +0.0, onUiStart @542 +0.4, setContent @542 +0.1, AppPerf.attach @542 +0.0, compose content @1474 +0.0, settings null @1474 +0.0, compose content @1614 +0.0, settings ready @1614 +0.0
  w30 (bg): bg setUpBackground @499 +3404, bg warmDecor @788 +311, bg warmFonts @1100 +355, bg warmData @1456 +153
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 46/316×3, bindApplication 25/123, msg Handler (android.app.ActivityThread$H)  null: # 13/977×6, ZygoteInit 1/5, ActivityThreadMain 1/18, MountEmulatedStorage 0/32, perfetto_hprof init. 0/1, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/1×2, PostFork 0/0, msg Handler (android.os.Handler)  ad: # 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/10×3, setCoreSettings 0/0
  main self wall: activityResume 912, binder transaction 118×77, ViewRootImpl#setFrameRate #.# compatibility # 102, traversal 69×2, bindApplication 61, AndroidOwner:draw 45×2, MountEmulatedStorage 32, LZ# decompress block 18×9, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 16, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 10×3, Compose:recompose 10×21, /data/app/~~i#UNl#enZRn#MaLriK#CVA==/org.chyavorec.app.c-UoRxhbUsDPnOVUlYHxugzg==/base.apk 9, activityStart 9, PlatformInitializer 8, TextStringSimpleNode::measure 7×22, ZygoteInit 5, AssetManager::SetConfiguration 5×6, performStart:org.chyavorec.app.MainActivity 4, makeApplication 3, getAndroidPixels 3, Compose:applyChanges 3×21, hintActivityLaunch 3
  threads (running ms): RenderThread 233, chyavorec.app.c 98, DefaultDispatch 28, DefaultDispatch 17, DefaultDispatch 7, hwuiTask1 5, DefaultDispatch 4, shader-pool 3, DefaultDispatch 2
  first frame self: ViewRootImpl#setFrameRate #.# compatibility # 102, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 16, traversal 5, binder transaction 4, Compose:initializeView 2, binder transaction 2, Compose:recompose 0, dispatchApplyInsets 0, binder transaction 0, AndroidOwner:onLayout 0
C h@6: startup 2466 ms (TotalTime 2465); main thread: running 95, runnable 702, sleeping 1625, io 28 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 7 ms)
  phases: bindApplication @128 +134 (cpu 23); activityStart @282 +258 (cpu 8); activityResume @541 +1372 (cpu 6); first doFrame @1914 +11 (cpu 3); settings ready @1976; end @2466
  w30 (main): Application.super.onCreate @249 +0.0, AppDiagnostics.install @249 +0.3, AppContainer() @249 +0.5, watchReader @250 +0.0, launch setUpBackground @250 +0.2, installSplashScreen @320 +0.2, Activity.super.onCreate @320 +0.2, EdgeToEdge @451 +0.0, onUiStart @451 +87.4, setContent @538 +0.1, AppPerf.attach @539 +0.0, compose content @1918 +0.0, settings null @1918 +0.0, compose content @1976 +0.0, settings ready @1976 +0.0
  w30 (bg): bg setUpBackground @268 +284, bg warmDecor @552 +204, bg warmFonts @757 +305, bg warmData @1062 +162
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 44/501×3, bindApplication 23/134, msg Handler (android.app.ActivityThread$H)  null: # 16/1682×6, ZygoteInit 1/1, ActivityThreadMain 1/65, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, MountEmulatedStorage 0/0, msg Handler (android.os.Handler)  ad: # 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/49×3, setCoreSettings 0/0
  main self wall: activityResume 1335, binder transaction 428×77, res/oU.webp 118, Lock contention on thread list lock (owner tid: #) 87, traversal 71×2, Compose:recompose 51×21, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 49×3, postAndWait 45, ActivityThreadMain 33, AssetManager::SetConfiguration 32×6, LZ# decompress block 23×9, bindApplication 22, performCreate:org.chyavorec.app.MainActivity 19, Lock contention on InternTable lock (owner tid: #) 18, Adding image space 12, Compose:onRemembered 8×17, makeApplication 8, activityStart 7, AndroidOwner:draw 7×2, TextStringSimpleNode::measure 6×22, AssetManager::OpenXmlAsset(res/Br.xml) 6×3, /data/app/~~i#UNl#enZRn#MaLriK#CVA==/org.chyavorec.app.c-UoRxhbUsDPnOVUlYHxugzg==/base.apk 5
  threads (running ms): RenderThread 347, hwuiTask0 96, chyavorec.app.c 95, DefaultDispatch 25, DefaultDispatch 25, DefaultDispatch 11, shader-pool 5, DefaultDispatch 1, ConnectivityThr 1
  first frame self: binder transaction 5, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 2, Compose:initializeView 1, traversal 1, Compose:recompose 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, binder transaction 0, dispatchApplyInsets 0, binder transaction 0, AndroidOwner:onLayout 0
C base@1: startup 2098 ms (TotalTime 2098); main thread: running 112, runnable 517, sleeping 702, io 550 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 16 ms)
  phases: bindApplication @398 +807 (cpu 26); activityStart @1217 +46 (cpu 7); activityResume @1269 +441 (cpu 3); first doFrame @1711 +16 (cpu 3); end @2098
  main top-level by cpu: Choreographer#doFrame 49/485×4, bindApplication 26/807, clientTransactionExecuted 11/494×2, ZygoteInit 5/80, ActivityThreadMain 1/75, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/5, PostFork 0/0, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/0, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: LZ# decompress block 582×9, activityResume 426, binder transaction 191×76, postAndWait 186×2, ImageDecoder#decodeDrawable 134, Open oat file /data/app/~~sJTCpJpfGStdgegIMcjYgA==/org.chyavorec.app.b-JXxocCo-VzfRSeGqkWj 95, ZygoteInit 80, traversal 47×3, Compose:recompose 36×36, getAndroidPixels 29, performCreate:org.chyavorec.app.MainActivity 29, Fixup classes 16, TextStringSimpleNode::measure 14×22, activityStart 11, Lock contention on runtime shutdown lock (owner tid: #) 6, EmojiCompatInitializer 6, Fixup methods 5, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 5, setupAngle 4, AndroidOwner:draw 4×3, /data/app/~~sJTCpJpfGStdgegIMcjYgA==/org.chyavorec.app.b-JXxocCo-VzfRSeGqkWjPbw==/base.apk 4, bindApplication 3
  threads (running ms): RenderThread 276, chyavorec.app.b 112, DefaultDispatch 20, DefaultDispatch 15, hwuiTask0 7, DefaultDispatch 3, DefaultDispatch 2, DefaultDispatch 2, shader-pool 2
  first frame self: Compose:recompose 5, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 5, traversal 2, binder transaction 2, Compose:initializeView 1, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0, ViewRootImpl#setFrameRate #.# compatibility # 0, binder transaction 0, dispatchApplyInsets 0, binder transaction 0
C x@1: startup 2342 ms (TotalTime 2342); main thread: running 115, runnable 726, sleeping 1403, io 35 ms; all CPUs busy 99% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @187 +114 (cpu 44); activityStart @505 +112 (cpu 5); activityResume @618 +1266 (cpu 3); first doFrame @1897 +24 (cpu 3); end @2342
  main top-level by cpu: bindApplication 44/114, Choreographer#doFrame 41/517×4, clientTransactionExecuted 10/1379×3, ZygoteInit 6/13, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/105, ActivityThreadMain 1/75, PostFork 0/0, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0, setCoreSettings 0/0
  main self wall: activityResume 1142, binder transaction 465×80, postAndWait 185×2, Compose:recompose 127×36, getAndroidPixels 75, traversal 42×3, LZ# decompress block 30×9, ZygoteInit 13, Decoding #x# bitmap 12, Fixup classes 11, bindApplication 11, AndroidOwner:draw 10×3, AssetManager::SetConfiguration 8×6, performCreate:org.chyavorec.app.MainActivity 7, madvising /data/app/~~x#OGs#lkPtNHNsQJyy#Q==/org.chyavorec.app-sYr#TDMvza-N#SmmvEtP#Q==/oa 7, createClassloaderNamespace 5, activityStart 5, makeApplication 4, AssetManager::OpenXmlAsset(res/Br.xml) 3×3, Open dex file /data/app/~~x#OGs#lkPtNHNsQJyy#Q==/org.chyavorec.app-sYr#TDMvza-N#SmmvEtP#Q= 3×2, TextStringSimpleNode::measure 2×22, Compose:applyChanges 2×36
  threads (running ms): RenderThread 254, g.chyavorec.app 115, hwuiTask1 70, DefaultDispatch 18, DefaultDispatch 16, DefaultDispatch 3, shader-pool 2, DefaultDispatch 2, binder:13235_2 1
  first frame self: binder transaction 16, binder transaction 2, binder transaction 2, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, traversal 1, Compose:initializeView 1, Compose:recompose 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, layout 0
C base@2: startup 2558 ms (TotalTime 2557); main thread: running 101, runnable 825, sleeping 940, io 624 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 7 ms)
  phases: bindApplication @95 +978 (cpu 37); activityStart @1562 +16 (cpu 5); activityResume @1578 +726 (cpu 4); first doFrame @2305 +9 (cpu 5); end @2558
  main top-level by cpu: bindApplication 37/978, Choreographer#doFrame 36/266×3, clientTransactionExecuted 10/743×3, ZygoteInit 1/1, ActivityThreadMain 1/12, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/489, PostFork 0/0, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/0, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: bindApplication 708, activityResume 627, Lock contention on a monitor lock (owner tid: #) 524×2, EmojiCompatInitializer 164, binder transaction 128×77, Compose:recompose 50×35, traversal 42×3, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 39, Constructing StaticLayout 28×55, AndroidOwner:measureAndLayout 22×2, madvising /data/app/~~sJTCpJpfGStdgegIMcjYgA==/org.chyavorec.app.b-JXxocCo-VzfRSeGqkWjPbw= 8×3, performCreate:org.chyavorec.app.MainActivity 7, TextStringSimpleNode::measure 5×22, Fixup classes 4, ResourcesManager#applyConfigurationToResources 4×3, LZ# decompress block 4×9, Open oat file /data/app/~~sJTCpJpfGStdgegIMcjYgA==/org.chyavorec.app.b-JXxocCo-VzfRSeGqkWj 4, Compose:applyChanges 3×35, AndroidOwner:draw 3×2, Compose:initializeView 2
  threads (running ms): RenderThread 207, chyavorec.app.b 101, DefaultDispatch 21, hwuiTask1 12, DefaultDispatch 10, DefaultDispatch 8, DefaultDispatch 3, shader-pool 2, DefaultDispatch 2
  first frame self: Compose:initializeView 2, binder transaction 2, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Choreographer#doFrame 1, traversal 1, Compose:recompose 0, dispatchApplyInsets 0, binder transaction 0, AIDL::cpp::IDisplayEventConnection::getLatestVsyncEventData::cppClient 0, AndroidOwner:onLayout 0
C x@2: startup 2502 ms (TotalTime 2502); main thread: running 130, runnable 394, sleeping 1921, io 21 ms; all CPUs busy 99% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @239 +249 (cpu 34); activityStart @503 +21 (cpu 6); activityResume @524 +1636 (cpu 4); first doFrame @2168 +14 (cpu 6); end @2502
  main top-level by cpu: Choreographer#doFrame 65/738×4, bindApplication 34/249, clientTransactionExecuted 10/1657×2, ZygoteInit 1/22, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/1, ActivityThreadMain 1/15, MountEmulatedStorage 0/0, PostFork 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0, setCoreSettings 0/0
  main self wall: activityResume 1626, setSystemFontMap 167, postAndWait 136, AndroidOwner:onMeasure 66×4, binder transaction 53×76, traversal 47×3, Compose:recompose 32×45, ZygoteInit 22, bindApplication 12, performCreate:org.chyavorec.app.MainActivity 11, Compose:applyChanges 11×44, ReadImageHeader 10, AssetManager::SetConfiguration 10×6, AndroidOwner:measureAndLayout 7×2, Compose:onRemembered 6×27, Fixup classes 5, getAndroidPixels 5, LZ# decompress block 5×9, AndroidOwner:draw 4×2, chooseDriver 4, ResourcesManager#applyConfigurationToResources 4×3, setupAngle 4
  threads (running ms): RenderThread 452, g.chyavorec.app 130, DefaultDispatch 22, DefaultDispatch 13, hwuiTask0 12, DefaultDispatch 7, DefaultDispatch 7, Profile Saver 3, DefaultDispatch 3
  first frame self: Compose:recompose 3, binder transaction 2, binder transaction 2, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, binder transaction 1, Compose:initializeView 1, traversal 1, measure 0, binder transaction 0, dispatchApplyInsets 0
C base@3: startup 2089 ms (TotalTime 2089); main thread: running 110, runnable 478, sleeping 1272, io 60 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 10 ms)
  phases: bindApplication @438 +24 (cpu 16); activityStart @463 +182 (cpu 8); activityResume @669 +1055 (cpu 3); first doFrame @1724 +6 (cpu 3); end @2089
  main top-level by cpu: Choreographer#doFrame 59/650×3, bindApplication 16/24, clientTransactionExecuted 12/1261×2, ZygoteInit 5/102, ActivityThreadMain 1/11, PostFork 0/28, perfetto_hprof init. 0/16, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/2×2, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 0/1, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 997, binder transaction 255×75, traversal 202×3, ZygoteInit 102, Compose:recompose 78×38, PostFork 28, AndroidOwner:draw 26×2, activityStart 19, postAndWait 17, perfetto_hprof init. 16, AndroidOwner:measureAndLayout 10×2, TextStringSimpleNode::measure 7×22, CommonPool 5, Compose:applyChanges 4×37, reportFullyDrawn() for {org.chyavorec.app.b/org.chyavorec.app.MainActivity} 3, bindApplication 3, LZ# decompress block 3×9, AndroidOwner:onMeasure 2×4, getAndroidPixels 2
  threads (running ms): RenderThread 409, chyavorec.app.b 110, DefaultDispatch 27, hwuiTask0 22, DefaultDispatch 17, DefaultDispatch 4, Jit thread pool 4, shader-pool 2, DefaultDispatch 1
  first frame self: binder transaction 2, Compose:initializeView 1, Choreographer#doFrame 1, traversal 0, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 0, Compose:recompose 0, binder transaction 0, binder transaction 0, dispatchApplyInsets 0, binder transaction 0
C x@3: startup 1996 ms (TotalTime 1995); main thread: running 113, runnable 312, sleeping 1536, io 13 ms; all CPUs busy 98% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @121 +133 (cpu 21); activityStart @267 +18 (cpu 8); activityResume @288 +1221 (cpu 6); first doFrame @1514 +28 (cpu 3); end @1996
  main top-level by cpu: Choreographer#doFrame 56/1007×5, bindApplication 21/133, clientTransactionExecuted 15/1243×3, MountEmulatedStorage 3/8, ZygoteInit 1/1, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/1, ActivityThreadMain 1/76, PostFork 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/0, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 1201, binder transaction 336×78, postAndWait 147×2, Compose:recompose 72×39, traversal 51×4, AndroidOwner:measureAndLayout 38×3, AndroidOwner:draw 25×3, Compose:applyChanges 15×38, performResume:org.chyavorec.app.MainActivity 11, MountEmulatedStorage 8, bindApplication 8, performCreate:org.chyavorec.app.MainActivity 6, activityStart 6, makeApplication 6, LZ# decompress block 5×9, ResourcesManager#applyConfigurationToResources 5×3, TextAnnotatedStringNode:measure 4×7, AndroidOwner:onMeasure 4×4, Choreographer#doFrame 4×7, TextStringSimpleNode::measure 3×22, getAndroidPixels 3, AssetManager::SetApkAssets 2×2
  threads (running ms): RenderThread 460, g.chyavorec.app 113, DefaultDispatch 33, DefaultDispatch 18, hwuiTask0 17, DefaultDispatch 10, binder:13684_1 4, shader-pool 3, ConnectivityThr 1
  first frame self: binder transaction 12, binder transaction 7, traversal 6, Compose:initializeView 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, binder transaction 0, ViewRootImpl#setFrameRate #.# compatibility # 0
## CZ. Totals (untraced cold starts; base = MAIN 638b8a33, x = candidate, h = MAIN + trace sections)
TOTALS base: n 20, TotalTime median 2086 ms (IQR 1934–2402), mean 2147, min 1727, max 2741; WaitTime median 2088; all: 2430 1929 1951 2267 1987 2519 1926 2080 2741 1880 2150 2318 2494 1764 1727 1958 2537 1990 2093 2205
TOTALS x: n 20, TotalTime median 2226 ms (IQR 2104–2478), mean 2276, min 1895, max 2746; WaitTime median 2234; all: 2128 2177 1945 2318 1966 2470 2223 2480 2364 2168 2073 2225 2227 2746 2577 2276 2670 2096 1895 2486
TOTALS h: n 20, TotalTime median 2286 ms (IQR 2114–2379), mean 2266, min 1713, max 2665; WaitTime median 2334; all: 2344 2092 2280 2365 1713 2384 2516 2246 2074 2645 2310 2665 2180 2182 1931 2292 2087 2271 2439 2302
traced cold starts, medians (ms; busy_pct — all CPUs) | n | total | startup | run | runnable | sleep | io | busy_pct | bind | bind_cpu | astart | astart_cpu | aresume | gap_resume_first | first_at | first | first_cpu | ready_at | main_fonts
---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
h | 6 | 2376 | 2377 | 106 | 709 | 1183 | 28 | 97 | 215 | 26 | 98 | 7 | 952 | 1 | 1927 | 19 | 4 | 1966 | 5
base | 3 | 2098 | 2098 | 110 | 517 | 940 | 550 | 98 | 807 | 26 | 46 | 8 | 726 | 0 | 1724 | 9 | 3 | - | 5
x | 3 | 2342 | 2342 | 115 | 394 | 1536 | 21 | 99 | 133 | 34 | 21 | 6 | 1266 | 8 | 1897 | 24 | 3 | - | 0
CRASH: FATAL 0; ANR 0; traces kept: 6
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4088', '5951', '6717', '7038', '7305', '7584', '7846', '8121', '8404', '8668', '8951', '9235', '9500', '9776', '10044', '10323', '10586', '10844', '11132', '11396', '11694', '11979', '12246', '13235', '13457', '13684']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 43
   skipped-frames events=43 max=119 total=2654
== Davey: 82
   davey events=82 max=2873ms median=1218ms
== NativeLink: 26
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## wa33

```
part wa33; APK: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 4157 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~vWCV2U13qv3Hc5tSFzvIFw==/org.chyavorec.app-0bziWDL93h4ajWh-3biD7A==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3509 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~CrrsM5X9L7hwcXVMZF3PXw==/org.chyavorec.app.b-hBfIXr_j4e63TL3Iu6MeZg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /data/app/~~9zw-l3xQOTRkPFp_SvyJ5A==/org.chyavorec.app.c-00aWlszOcNgkdHGHFMZ5Tg==/base.apk| x86_64: [status=verify] [reason=install]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 2807 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~9zw-l3xQOTRkPFp_SvyJ5A==/org.chyavorec.app.c-00aWlszOcNgkdHGHFMZ5Tg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 25.0 ms CPU (rows composed in it 0); frames >16 4, >25 1, >30 0 of 35 (10 with >= 3 ms); entry frame 21.1 + next 0.4 (from the entry: 21.1, 0.4, 0.4, 2.1); frames 139 ms, main thread 172 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 6.0, Compose:recompose 5.3, AndroidOwner:measureAndLayout 4.9, TextStringSimpleNode::measure 3.3, AndroidOwner:draw 2.1, TextLayout:initLayout 2.0
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 27.2 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (1 with >= 3 ms); entry frame 27.2 + next 0.3 (from the entry: 27.2, 0.3, 0.3, 0.3); frames 33 ms, main thread 44 ms; marks 
  worst frame self: AndroidOwner:draw 7.4, AndroidOwner:measureAndLayout 5.4, Compose:applyChanges 5.0, TextStringSimpleNode::measure 3.8, Compose:recompose 3.7, TextLayout:initLayout 1.1
M type@base@r1-2: worst 25.4 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 40 (5 with >= 3 ms); entry frame 25.4 + next 0.4 (from the entry: 25.4, 0.4, 0.3, 0.3); frames 83 ms, main thread 113 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.4, TextStringSimpleNode::measure 5.1, Compose:applyChanges 4.9, AndroidOwner:measureAndLayout 4.8, AndroidOwner:draw 1.3, TextLayout:initLayout 1.1
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 23.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 23.0 + next 0.4 (from the entry: 23.0, 0.4, 0.3, 0.4); frames 31 ms, main thread 43 ms; marks 
  worst frame self: Compose:applyChanges 7.8, AndroidOwner:draw 4.4, TextStringSimpleNode::measure 4.3, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.1, TextLayout:initLayout 0.9
M type@base@r1-3: worst 29.4 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 38 (5 with >= 3 ms); entry frame 29.4 + next 0.4 (from the entry: 29.4, 0.4, 0.3, 1.2); frames 79 ms, main thread 106 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.0, Compose:recompose 6.5, TextLayout:initLayout 5.2, TextStringSimpleNode::measure 5.0, Compose:applyChanges 1.9, AndroidOwner:draw 1.9
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 25.9 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (2 with >= 3 ms); entry frame 25.9 + next 0.3 (from the entry: 25.9, 0.3, 0.3, 0.3); frames 35 ms, main thread 44 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 9.2, TextStringSimpleNode::measure 4.7, AndroidOwner:draw 4.5, Compose:recompose 4.1, Compose:applyChanges 1.8, TextLayout:initLayout 1.0
M typef@base@r1: worst 5.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 42 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 39 ms, main thread 58 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9, animation 0.7
  after fast type (base):  results
M clearf@base@r1: worst 23.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 23.3 + next 0.4 (from the entry: 23.3, 0.4, 0.4, 0.3); frames 30 ms, main thread 40 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 8.8, Compose:applyChanges 4.4, TextStringSimpleNode::measure 4.0, Compose:recompose 2.6, AndroidOwner:draw 1.8, TextLayout:initLayout 1.1
M type@x@r1-1: worst 32.4 ms CPU (rows composed in it 0); frames >16 3, >25 1, >30 1 of 37 (11 with >= 3 ms); entry frame 32.4 + next 5.0 (from the entry: 32.4, 5.0, 0.2, 1.9); frames 138 ms, main thread 166 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 12.1, AndroidOwner:measureAndLayout 10.3, Compose:applyChanges 4.6, Compose:recompose 3.0, AndroidOwner:draw 0.8, TextLayout:initLayout 0.6
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 15.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 15.8 + next 3.9 (from the entry: 15.8, 3.9, 0.5, 0.3); frames 25 ms, main thread 37 ms; marks 
  worst frame self: Compose:recompose 4.8, AndroidOwner:measureAndLayout 3.7, Compose:onForgotten 3.2, Compose:applyChanges 1.3, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.6
M type@x@r1-2: worst 17.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 32 (7 with >= 3 ms); entry frame 8.1 + next 4.0 (from the entry: 8.1, 4.0, 0.3, 4.5); frames 64 ms, main thread 85 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.8, AndroidOwner:draw 4.1, TextStringSimpleNode::measure 3.9, AndroidOwner:measureAndLayout 2.0, TextLayout:initLayout 1.6, Compose:applyChanges 0.6
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 20.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 20.3 + next 8.4 (from the entry: 20.3, 8.4, 0.3, 0.4); frames 38 ms, main thread 47 ms; marks 
  worst frame self: Compose:recompose 10.9, TextLayout:initLayout 2.5, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.7, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.0
M type@x@r1-3: worst 19.8 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 34 (8 with >= 3 ms); entry frame 8.9 + next 0.6 (from the entry: 8.9, 0.6, 2.3, 0.3); frames 105 ms, main thread 129 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.5, AndroidOwner:measureAndLayout 5.8, Compose:applyChanges 3.1, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8, TextLayout:initLayout 0.6
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 15.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 15.3 + next 9.4 (from the entry: 15.3, 9.4, 0.3, 0.3); frames 34 ms, main thread 44 ms; marks 
  worst frame self: Compose:applyChanges 4.3, AndroidOwner:draw 3.8, Compose:recompose 2.1, TextLayout:initLayout 1.9, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 0.9
M typef@x@r1: worst 18.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 40 (4 with >= 3 ms); entry frame 18.0 + next 4.1 (from the entry: 18.0, 4.1, 1.4, 0.3); frames 57 ms, main thread 81 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.0, Compose:applyChanges 4.7, TextStringSimpleNode::measure 4.1, Compose:recompose 2.3, AndroidOwner:draw 0.6, TextLayout:initLayout 0.6
  after fast type (x):  results
M clearf@x@r1: worst 7.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 32 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 0.9, Compose:applyChanges 0.7, AndroidOwner:draw 0.6
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r2-1: worst 26.7 ms CPU (rows composed in it 0); frames >16 4, >25 2, >30 0 of 36 (10 with >= 3 ms); entry frame 20.7 + next 4.2 (from the entry: 20.7, 4.2, 0.3, 4.5); frames 144 ms, main thread 168 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.3, Compose:recompose 4.7, TextStringSimpleNode::measure 4.5, AndroidOwner:draw 4.2, Compose:applyChanges 1.6, TextLayout:initLayout 0.6
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 13.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 13.4 + next 9.3 (from the entry: 13.4, 9.3, 0.3, 0.3); frames 29 ms, main thread 42 ms; marks 
  worst frame self: TextStringSimpleNode::measure 4.0, TextLayout:initLayout 3.5, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.1, AndroidOwner:draw 0.6
M type@x@r2-2: worst 24.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 38 (8 with >= 3 ms); entry frame 9.4 + next 7.6 (from the entry: 9.4, 7.6, 0.3, 0.3); frames 77 ms, main thread 99 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 10.9, Compose:recompose 5.8, Compose:applyChanges 4.7, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.8, TextLayout:initLayout 0.5
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 20.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 20.9 + next 4.3 (from the entry: 20.9, 4.3, 0.3, 0.3); frames 32 ms, main thread 42 ms; marks 
  worst frame self: Compose:recompose 8.9, AndroidOwner:draw 4.8, Compose:applyChanges 3.8, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 0.9
M type@x@r2-3: worst 20.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 36 (9 with >= 3 ms); entry frame 15.2 + next 11.0 (from the entry: 15.2, 11.0, 0.7, 0.3); frames 102 ms, main thread 138 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.8, AndroidOwner:measureAndLayout 4.8, Compose:applyChanges 4.4, TextStringSimpleNode::measure 3.8, AndroidOwner:draw 0.8
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 17.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 17.8 + next 9.7 (from the entry: 17.8, 9.7, 0.3, 0.3); frames 36 ms, main thread 50 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.6, Compose:recompose 3.7, TextLayout:initLayout 3.6, Compose:applyChanges 3.5, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.7
M typef@x@r2: worst 19.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 41 (5 with >= 3 ms); entry frame 19.5 + next 6.9 (from the entry: 19.5, 6.9, 2.1, 2.0); frames 80 ms, main thread 107 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.4, TextStringSimpleNode::measure 3.3, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 1.9, TextLayout:initLayout 1.4, animation 1.2
  after fast type (x):  results
M clearf@x@r2: worst 9.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 9.2 + next 7.2 (from the entry: 9.2, 7.2, 0.3, 0.3); frames 23 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 4.6, AndroidOwner:measureAndLayout 1.3, TextStringSimpleNode::measure 1.0, Compose:applyChanges 0.7, TextLayout:initLayout 0.6
M type@base@r2-1: worst 34.2 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 2 of 38 (6 with >= 3 ms); entry frame 34.2 + next 0.5 (from the entry: 34.2, 0.5, 4.9, 0.3); frames 120 ms, main thread 151 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.3, TextStringSimpleNode::measure 6.3, AndroidOwner:draw 5.0, Compose:applyChanges 4.4, TextLayout:initLayout 4.2, AndroidOwner:measureAndLayout 3.0
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 16.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 16.0 + next 0.4 (from the entry: 16.0, 0.4, 0.3, 0.6); frames 23 ms, main thread 38 ms; marks 
  worst frame self: Compose:recompose 4.6, AndroidOwner:draw 3.4, TextLayout:initLayout 2.9, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1
M type@base@r2-2: worst 31.2 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 1 of 38 (5 with >= 3 ms); entry frame 31.2 + next 0.3 (from the entry: 31.2, 0.3, 0.3, 0.3); frames 75 ms, main thread 95 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 10.0, AndroidOwner:measureAndLayout 6.8, Compose:recompose 5.8, AndroidOwner:draw 5.2, TextStringSimpleNode::measure 1.7, TextLayout:initLayout 1.0
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 21.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 21.3 + next 0.4 (from the entry: 21.3, 0.4, 0.3, 0.3); frames 31 ms, main thread 43 ms; marks 
  worst frame self: Compose:recompose 5.7, AndroidOwner:measureAndLayout 5.0, Compose:applyChanges 3.5, TextStringSimpleNode::measure 3.0, AndroidOwner:draw 2.5, TextLayout:initLayout 0.8
M type@base@r2-3: worst 21.9 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 35 (7 with >= 3 ms); entry frame 12.5 + next 0.3 (from the entry: 12.5, 0.3, 0.3, 1.9); frames 102 ms, main thread 133 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, Compose:applyChanges 4.6, TextStringSimpleNode::measure 4.0, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 2.0, TextLayout:initLayout 0.6
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 15.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 15.4 + next 2.4 (from the entry: 15.4, 2.4, 0.5, 0.3); frames 26 ms, main thread 36 ms; marks 
  worst frame self: Compose:applyChanges 4.6, TextLayout:initLayout 3.9, Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.9, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.0
M typef@base@r2: worst 5.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 41 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 41 ms, main thread 71 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.0
  after fast type (base):  results
M clearf@base@r2: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 15.9 + next 0.3 (from the entry: 15.9, 0.3, 0.3, 0.3); frames 22 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 5.7, AndroidOwner:measureAndLayout 5.2, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 1.3, TextLayout:initLayout 1.0, Compose:applyChanges 1.0
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 22.9 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 39 (9 with >= 3 ms); entry frame 21.3 + next 0.3 (from the entry: 21.3, 0.3, 0.3, 5.4); frames 122 ms, main thread 148 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.1, Compose:applyChanges 4.9, AndroidOwner:measureAndLayout 4.9, TextStringSimpleNode::measure 3.8, AndroidOwner:draw 1.4, TextLayout:initLayout 1.2
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 32.3 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 1 of 17 (1 with >= 3 ms); entry frame 32.3 + next 0.3 (from the entry: 32.3, 0.3, 0.3, 0.3); frames 38 ms, main thread 48 ms; marks 
  worst frame self: Compose:recompose 9.1, AndroidOwner:measureAndLayout 8.7, TextLayout:initLayout 7.0, AndroidOwner:draw 3.4, Compose:applyChanges 1.8, TextStringSimpleNode::measure 1.6
M type@base@r3-2: worst 27.4 ms CPU (rows composed in it 0); frames >16 2, >25 2, >30 0 of 33 (4 with >= 3 ms); entry frame 27.4 + next 0.4 (from the entry: 27.4, 0.4, 0.4, 3.8); frames 74 ms, main thread 102 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7, TextStringSimpleNode::measure 5.0, AndroidOwner:draw 4.8, Run checkpoint function 4.3, Compose:applyChanges 3.7, AndroidOwner:measureAndLayout 2.2
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 22.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 22.9 + next 0.3 (from the entry: 22.9, 0.3, 0.3, 0.3); frames 32 ms, main thread 41 ms; marks 
  worst frame self: Compose:applyChanges 6.2, Compose:recompose 6.2, AndroidOwner:draw 4.3, AndroidOwner:measureAndLayout 2.3, TextStringSimpleNode::measure 2.2, TextLayout:initLayout 1.0
M type@base@r3-3: worst 26.2 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 34 (6 with >= 3 ms); entry frame 17.4 + next 0.4 (from the entry: 17.4, 0.4, 0.3, 2.0); frames 89 ms, main thread 111 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.1, Compose:applyChanges 4.3, AndroidOwner:draw 4.2, TextStringSimpleNode::measure 4.0, AndroidOwner:measureAndLayout 2.1, TextLayout:initLayout 0.7
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 17.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 17.1 + next 0.4 (from the entry: 17.1, 0.4, 0.3, 0.6); frames 27 ms, main thread 36 ms; marks 
  worst frame self: Compose:recompose 8.6, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, TextLayout:initLayout 0.8
M typef@base@r3: worst 6.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 40 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 37 ms, main thread 55 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.9, animation 0.7
  after fast type (base):  results
M clearf@base@r3: worst 7.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.8, TextLayout:initLayout 0.8, Compose:applyChanges 0.7
M type@x@r3-1: worst 19.6 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 39 (9 with >= 3 ms); entry frame 19.6 + next 4.4 (from the entry: 19.6, 4.4, 0.3, 0.3); frames 111 ms, main thread 137 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.1, AndroidOwner:draw 3.7, TextStringSimpleNode::measure 3.3, TextLayout:initLayout 3.0, Compose:recompose 2.7, AndroidOwner:measureAndLayout 1.9
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 13.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 13.1 + next 5.6 (from the entry: 13.1, 5.6, 0.3, 0.3); frames 23 ms, main thread 31 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.5, Compose:recompose 2.3, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.6, TextLayout:initLayout 0.5
M type@x@r3-2: worst 21.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 36 (6 with >= 3 ms); entry frame 9.0 + next 4.3 (from the entry: 9.0, 4.3, 0.3, 1.9); frames 65 ms, main thread 88 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 9.2, TextStringSimpleNode::measure 4.6, Compose:recompose 2.8, Compose:applyChanges 1.8, AndroidOwner:draw 1.0, TextLayout:initLayout 0.9
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 15.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 15.4 + next 5.7 (from the entry: 15.4, 5.7, 0.4, 0.3); frames 29 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 5.1, TextStringSimpleNode::measure 4.0, Compose:applyChanges 3.3, AndroidOwner:measureAndLayout 1.4, AndroidOwner:draw 0.6
M type@x@r3-3: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 35 (7 with >= 3 ms); entry frame 12.7 + next 4.9 (from the entry: 12.7, 4.9, 0.7, 0.5); frames 70 ms, main thread 91 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.6, TextStringSimpleNode::measure 3.2, Compose:recompose 1.9, Compose:applyChanges 1.3, AndroidOwner:draw 0.6
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 19 (4 with >= 3 ms); entry frame 12.2 + next 6.6 (from the entry: 12.2, 6.6, 0.3, 0.3); frames 28 ms, main thread 37 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.6, Compose:recompose 1.8, Compose:applyChanges 1.3, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.5
M typef@x@r3: worst 6.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 41 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 35 ms, main thread 55 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7
  after fast type (x):  results
M clearf@x@r3: worst 11.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 11.5 + next 6.4 (from the entry: 11.5, 6.4, 0.4, 0.3); frames 25 ms, main thread 35 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.5, TextLayout:initLayout 2.6, Compose:recompose 1.9, TextStringSimpleNode::measure 0.8, Compose:applyChanges 0.7, AndroidOwner:draw 0.6
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r4-1: worst 23.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 36 (7 with >= 3 ms); entry frame 8.2 + next 6.4 (from the entry: 8.2, 6.4, 0.3, 0.3); frames 99 ms, main thread 122 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.4, AndroidOwner:draw 3.8, Compose:recompose 3.7, TextLayout:initLayout 3.6, Compose:applyChanges 3.5, TextStringSimpleNode::measure 2.1
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 7.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 19 ms, main thread 27 ms; marks 
  worst frame self: TextLayout:initLayout 4.4, Compose:recompose 0.9, AndroidOwner:draw 0.6
M type@x@r4-2: worst 21.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 35 (7 with >= 3 ms); entry frame 13.5 + next 4.2 (from the entry: 13.5, 4.2, 1.2, 0.3); frames 70 ms, main thread 96 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, TextStringSimpleNode::measure 3.7, AndroidOwner:draw 3.0, AndroidOwner:measureAndLayout 2.6, Compose:applyChanges 2.0, TextLayout:initLayout 1.0
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 7.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 21 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.7
M type@x@r4-3: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 35 (9 with >= 3 ms); entry frame 14.0 + next 4.2 (from the entry: 14.0, 4.2, 0.7, 0.4); frames 87 ms, main thread 113 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.6, TextLayout:initLayout 3.2, Compose:applyChanges 2.3, AndroidOwner:measureAndLayout 1.7, Compose:recompose 1.7, TextStringSimpleNode::measure 0.6
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 14.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (3 with >= 3 ms); entry frame 14.4 + next 7.7 (from the entry: 14.4, 7.7, 0.4, 0.4); frames 31 ms, main thread 39 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.7, TextLayout:initLayout 3.5, Compose:applyChanges 2.2, Compose:recompose 2.0, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6
M typef@x@r4: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 41 (4 with >= 3 ms); entry frame 8.7 + next 3.9 (from the entry: 8.7, 3.9, 0.3, 0.4); frames 43 ms, main thread 63 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.5, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.7, animation 0.6
  after fast type (x):  results
M clearf@x@r4: worst 7.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 19 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.7, TextStringSimpleNode::measure 1.0, Compose:applyChanges 0.7, TextLayout:initLayout 0.5, AndroidOwner:draw 0.5
M type@base@r4-1: worst 24.3 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 38 (8 with >= 3 ms); entry frame 16.1 + next 0.3 (from the entry: 16.1, 0.3, 3.5, 0.3); frames 103 ms, main thread 128 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 8.7, TextStringSimpleNode::measure 4.6, AndroidOwner:draw 4.4, Compose:recompose 3.0, Compose:applyChanges 1.7, TextLayout:initLayout 1.2
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 7.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 13 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.2, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 0.9, TextLayout:initLayout 0.6
M type@base@r4-2: worst 24.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 38 (5 with >= 3 ms); entry frame 16.0 + next 0.3 (from the entry: 16.0, 0.3, 0.3, 0.3); frames 63 ms, main thread 86 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.2, TextStringSimpleNode::measure 3.7, AndroidOwner:measureAndLayout 2.8, Compose:onPositionedCallbacks 2.7, Compose:applyChanges 1.8, AndroidOwner:draw 1.3
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 18.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 18.6 + next 0.3 (from the entry: 18.6, 0.3, 0.3, 0.3); frames 29 ms, main thread 39 ms; marks 
  worst frame self: Compose:recompose 5.5, AndroidOwner:measureAndLayout 4.9, Compose:applyChanges 4.5, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 1.1, TextLayout:initLayout 0.8
M type@base@r4-3: worst 27.1 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 38 (3 with >= 3 ms); entry frame 27.1 + next 0.3 (from the entry: 27.1, 0.3, 0.3, 0.3); frames 69 ms, main thread 89 ms; marks  [no input slice: from the trace start]
  worst frame self: TextLayout:initLayout 8.6, AndroidOwner:measureAndLayout 5.0, Compose:recompose 3.6, Compose:applyChanges 2.8, AndroidOwner:draw 2.7, TextStringSimpleNode::measure 2.3
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 14.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 14.8 + next 0.2 (from the entry: 14.8, 0.2, 0.4, 0.3); frames 23 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 7.9, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.1, TextLayout:initLayout 0.9
M typef@base@r4: worst 6.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 45 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 33 ms, main thread 52 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.3, Compose:recompose 0.9, Compose:applyChanges 0.6, Compose:onForgotten 0.5
  after fast type (base):  results
M clearf@base@r4: worst 17.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 17.9 + next 0.2 (from the entry: 17.9, 0.2, 0.2, 0.3); frames 24 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 9.0, AndroidOwner:draw 3.3, AndroidOwner:measureAndLayout 1.7, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.2, TextLayout:initLayout 0.9
## T5. Round 5: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r5-1: worst 19.3 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 39 (6 with >= 3 ms); entry frame 19.3 + next 0.4 (from the entry: 19.3, 0.4, 0.3, 0.3); frames 79 ms, main thread 107 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.2, Compose:recompose 4.7, AndroidOwner:draw 2.5, TextStringSimpleNode::measure 2.4, Compose:applyChanges 1.6, TextLayout:initLayout 1.2
  after type 'приказ' (base): 250 results
M clear@base@r5-1: worst 19.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 19.9 + next 0.3 (from the entry: 19.9, 0.3, 0.3, 0.3); frames 25 ms, main thread 33 ms; marks 
  worst frame self: Compose:recompose 5.6, AndroidOwner:measureAndLayout 5.1, TextStringSimpleNode::measure 4.4, AndroidOwner:draw 2.0, Compose:applyChanges 1.4, TextLayout:initLayout 0.8
M type@base@r5-2: worst 19.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 38 (5 with >= 3 ms); entry frame 19.0 + next 0.2 (from the entry: 19.0, 0.2, 0.3, 0.5); frames 66 ms, main thread 86 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.5, AndroidOwner:draw 4.3, TextLayout:initLayout 3.9, Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.7, TextStringSimpleNode::measure 1.6
  after type 'любов' (base): 196 results
M clear@base@r5-2: worst 24.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 24.8 + next 0.5 (from the entry: 24.8, 0.5, 0.3, 0.3); frames 32 ms, main thread 40 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 8.4, Compose:applyChanges 5.1, TextStringSimpleNode::measure 4.6, Compose:recompose 3.3, AndroidOwner:draw 1.4, TextLayout:initLayout 1.0
M type@base@r5-3: worst 24.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 38 (6 with >= 3 ms); entry frame 11.5 + next 0.7 (from the entry: 11.5, 0.7, 1.0, 2.1); frames 83 ms, main thread 102 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.5, Compose:applyChanges 4.4, AndroidOwner:draw 4.4, AndroidOwner:measureAndLayout 2.5, Recomposer:recompose 2.4, TextStringSimpleNode::measure 1.2
  after type 'мария' (base): 44 results
M clear@base@r5-3: worst 27.5 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (2 with >= 3 ms); entry frame 27.5 + next 0.3 (from the entry: 27.5, 0.3, 0.3, 0.3); frames 35 ms, main thread 43 ms; marks 
  worst frame self: Compose:recompose 8.7, Choreographer#doFrame 112106 6.1, AndroidOwner:measureAndLayout 4.0, Compose:onRemembered 3.7, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.2
M typef@base@r5: worst 3.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 43 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 33 ms, main thread 49 ms; marks  [no input slice: from the trace start]
  worst frame self: Recomposer:animation 3.1
  after fast type (base):  results
M clearf@base@r5: worst 14.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 14.5 + next 0.4 (from the entry: 14.5, 0.4, 0.3, 0.3); frames 21 ms, main thread 30 ms; marks 
  worst frame self: TextLayout:initLayout 4.0, AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.3, AndroidOwner:draw 1.8, TextStringSimpleNode::measure 1.7, Compose:applyChanges 0.9
M type@x@r5-1: worst 20.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 38 (9 with >= 3 ms); entry frame 20.7 + next 5.9 (from the entry: 20.7, 5.9, 0.9, 0.9); frames 97 ms, main thread 123 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 6.4, Compose:recompose 5.8, AndroidOwner:measureAndLayout 5.4, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.6, TextLayout:initLayout 0.5
  after type 'приказ' (x): 250 results
M clear@x@r5-1: worst 13.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 13.9 + next 3.3 (from the entry: 13.9, 3.3, 0.4, 0.3); frames 22 ms, main thread 29 ms; marks 
  worst frame self: Compose:recompose 8.1, Compose:applyChanges 1.6, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.6, TextLayout:initLayout 0.5
M type@x@r5-2: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 35 (7 with >= 3 ms); entry frame 12.2 + next 10.5 (from the entry: 12.2, 10.5, 6.3, 6.7); frames 61 ms, main thread 80 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.0, AndroidOwner:measureAndLayout 2.8, Compose:applyChanges 1.9, TextStringSimpleNode::measure 1.5, TextLayout:initLayout 0.8, AndroidOwner:draw 0.8
  after type 'любов' (x): 196 results
M clear@x@r5-2: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 12.8 + next 10.0 (from the entry: 12.8, 10.0, 0.3, 0.3); frames 30 ms, main thread 39 ms; marks 
  worst frame self: Compose:recompose 5.1, Compose:applyChanges 3.9, AndroidOwner:measureAndLayout 1.3, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6, TextLayout:initLayout 0.5
M type@x@r5-3: worst 16.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 34 (9 with >= 3 ms); entry frame 13.6 + next 6.9 (from the entry: 13.6, 6.9, 0.6, 1.2); frames 96 ms, main thread 121 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.1, Compose:applyChanges 2.4, AndroidOwner:measureAndLayout 1.7, TextStringSimpleNode::measure 0.6, AndroidOwner:draw 0.5
  after type 'мария' (x): 44 results
M clear@x@r5-3: worst 7.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 29 ms; marks 
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.5
M typef@x@r5: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 41 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 41 ms, main thread 58 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.2, Compose:recompose 0.8, Compose:applyChanges 0.5
  after fast type (x):  results
M clearf@x@r5: worst 10.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 10.7 + next 3.6 (from the entry: 10.7, 3.6, 0.6, 0.4); frames 20 ms, main thread 28 ms; marks 
  worst frame self: TextStringSimpleNode::measure 3.9, Compose:recompose 2.8, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 0.7, AndroidOwner:draw 0.5
## T6. Round 6: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r6-1: worst 17.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 41 (9 with >= 3 ms); entry frame 11.2 + next 4.8 (from the entry: 11.2, 4.8, 0.3, 0.3); frames 94 ms, main thread 116 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.1, AndroidOwner:draw 3.6, Recomposer:recompose 3.3, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.6
  after type 'приказ' (x): 250 results
M clear@x@r6-1: worst 14.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 14.0 + next 3.7 (from the entry: 14.0, 3.7, 0.3, 0.3); frames 23 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 5.3, TextStringSimpleNode::measure 4.0, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.4, AndroidOwner:draw 0.6, TextLayout:initLayout 0.5
M type@x@r6-2: worst 16.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 34 (5 with >= 3 ms); entry frame 16.4 + next 9.2 (from the entry: 16.4, 9.2, 0.4, 1.9); frames 65 ms, main thread 85 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.9, AndroidOwner:draw 4.5, TextStringSimpleNode::measure 3.1, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.3, TextLayout:initLayout 0.6
  after type 'любов' (x): 196 results
M clear@x@r6-2: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 12.1 + next 3.7 (from the entry: 12.1, 3.7, 0.3, 0.3); frames 23 ms, main thread 31 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.4, Compose:applyChanges 3.2, Compose:recompose 1.9, TextStringSimpleNode::measure 0.9, TextLayout:initLayout 0.6
M type@x@r6-3: worst 18.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 36 (8 with >= 3 ms); entry frame 13.7 + next 8.9 (from the entry: 13.7, 8.9, 0.6, 0.4); frames 91 ms, main thread 110 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.3, Compose:onForgotten 3.4, TextStringSimpleNode::measure 2.7, AndroidOwner:measureAndLayout 2.5, Compose:applyChanges 2.2, AndroidOwner:draw 0.7
  after type 'мария' (x): 44 results
M clear@x@r6-3: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 12.1 + next 5.5 (from the entry: 12.1, 5.5, 0.3, 0.3); frames 26 ms, main thread 34 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.4, Compose:applyChanges 3.2, Compose:recompose 2.0, TextStringSimpleNode::measure 0.9, TextLayout:initLayout 0.5
M typef@x@r6: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 40 (5 with >= 3 ms); entry frame 10.3 + next 0.1 (from the entry: 10.3, 0.1, 0.0, 4.7); frames 47 ms, main thread 64 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.5
  after fast type (x):  results
M clearf@x@r6: worst 7.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 20 ms, main thread 28 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.5, TextLayout:initLayout 2.3, Compose:recompose 1.0, AndroidOwner:draw 0.7
M type@base@r6-1: worst 25.0 ms CPU (rows composed in it 0); frames >16 4, >25 1, >30 0 of 40 (9 with >= 3 ms); entry frame 19.3 + next 0.3 (from the entry: 19.3, 0.3, 0.3, 4.0); frames 127 ms, main thread 156 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, TextStringSimpleNode::measure 5.1, AndroidOwner:draw 4.8, AndroidOwner:measureAndLayout 3.1, Compose:applyChanges 1.6, TextLayout:initLayout 1.2
  after type 'приказ' (base): 250 results
M clear@base@r6-1: worst 16.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 16.2 + next 0.3 (from the entry: 16.2, 0.3, 0.3, 0.3); frames 22 ms, main thread 31 ms; marks 
  worst frame self: Compose:applyChanges 4.6, TextStringSimpleNode::measure 4.2, Compose:recompose 2.5, AndroidOwner:measureAndLayout 1.7, Compose:onForgotten 1.1, AndroidOwner:draw 0.9
M type@base@r6-2: worst 18.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 39 (5 with >= 3 ms); entry frame 18.9 + next 0.3 (from the entry: 18.9, 0.3, 0.3, 0.3); frames 60 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.8, Compose:applyChanges 4.5, Recomposer:recompose 3.2, Compose:recompose 2.4, AndroidOwner:draw 1.4, TextStringSimpleNode::measure 1.3
  after type 'любов' (base): 196 results
M clear@base@r6-2: worst 18.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 18.6 + next 0.3 (from the entry: 18.6, 0.3, 0.3, 0.3); frames 26 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 5.5, AndroidOwner:draw 4.2, TextLayout:initLayout 3.9, AndroidOwner:measureAndLayout 1.9, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1
M type@base@r6-3: worst 23.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 36 (7 with >= 3 ms); entry frame 15.2 + next 0.3 (from the entry: 15.2, 0.3, 0.2, 1.9); frames 91 ms, main thread 111 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.6, AndroidOwner:draw 5.6, Compose:recompose 4.8, Compose:applyChanges 4.0, TextStringSimpleNode::measure 1.2, TextLayout:initLayout 0.6
  after type 'мария' (base): 44 results
M clear@base@r6-3: worst 22.7 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 22.7 + next 0.4 (from the entry: 22.7, 0.4, 0.3, 0.3); frames 31 ms, main thread 41 ms; marks 
  worst frame self: TextStringSimpleNode::measure 7.5, Compose:applyChanges 4.4, AndroidOwner:draw 4.1, Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.9, TextLayout:initLayout 1.8
M typef@base@r6: worst 10.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 42 (4 with >= 3 ms); entry frame 10.0 + next 1.3 (from the entry: 10.0, 1.3, 3.3, 0.3); frames 44 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.8, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.8, TextLayout:initLayout 0.8
  after fast type (base):  results
M clearf@base@r6: worst 17.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 17.2 + next 0.2 (from the entry: 17.2, 0.2, 0.2, 0.3); frames 23 ms, main thread 31 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.0, Compose:recompose 4.4, Compose:applyChanges 4.1, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.2, TextLayout:initLayout 0.8
## T7. Round 7: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r7-1: worst 21.1 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 39 (4 with >= 3 ms); entry frame 21.1 + next 0.4 (from the entry: 21.1, 0.4, 0.4, 1.4); frames 88 ms, main thread 109 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.3, AndroidOwner:measureAndLayout 3.7, AndroidOwner:draw 2.6, TextStringSimpleNode::measure 1.9, Compose:applyChanges 1.7, TextLayout:initLayout 1.2
  after type 'приказ' (base): 250 results
M clear@base@r7-1: worst 26.0 ms CPU (rows composed in it 0); frames >16 1, >25 1, >30 0 of 17 (1 with >= 3 ms); entry frame 26.0 + next 0.3 (from the entry: 26.0, 0.3, 0.6, 0.3); frames 31 ms, main thread 40 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 6.0, AndroidOwner:draw 4.8, Compose:recompose 4.6, Compose:applyChanges 4.6, TextStringSimpleNode::measure 4.4, TextLayout:initLayout 0.9
M type@base@r7-2: worst 13.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 38 (3 with >= 3 ms); entry frame 11.4 + next 0.3 (from the entry: 11.4, 0.3, 0.3, 2.3); frames 44 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.4, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.0, TextStringSimpleNode::measure 1.8, TextLayout:initLayout 1.2, AndroidOwner:draw 1.1
  after type 'любов' (base): 196 results
M clear@base@r7-2: worst 18.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (1 with >= 3 ms); entry frame 18.4 + next 0.3 (from the entry: 18.4, 0.3, 0.3, 0.3); frames 25 ms, main thread 32 ms; marks 
  worst frame self: Compose:recompose 7.7, AndroidOwner:measureAndLayout 4.9, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.2, TextLayout:initLayout 1.1
M type@base@r7-3: worst 21.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 34 (5 with >= 3 ms); entry frame 9.6 + next 0.3 (from the entry: 9.6, 0.3, 0.4, 1.3); frames 88 ms, main thread 113 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7, Compose:applyChanges 5.0, AndroidOwner:measureAndLayout 4.3, TextLayout:initLayout 3.8, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 0.9
  after type 'мария' (base): 44 results
M clear@base@r7-3: worst 18.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 18.9 + next 0.3 (from the entry: 18.9, 0.3, 0.3, 0.3); frames 27 ms, main thread 34 ms; marks 
  worst frame self: AndroidOwner:draw 6.2, TextLayout:initLayout 3.9, Compose:recompose 3.8, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.5, TextStringSimpleNode::measure 1.1
M typef@base@r7: worst 3.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 43 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 29 ms, main thread 46 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.8
  after fast type (base):  results
M clearf@base@r7: worst 13.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 13.2 + next 3.4 (from the entry: 13.2, 3.4, 0.3, 0.3); frames 22 ms, main thread 31 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.4, Compose:recompose 4.4, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.0, Compose:applyChanges 1.0, TextLayout:initLayout 0.8
M type@x@r7-1: worst 17.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 41 (10 with >= 3 ms); entry frame 14.0 + next 9.9 (from the entry: 14.0, 9.9, 0.3, 5.1); frames 114 ms, main thread 141 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 7.8, Compose:recompose 3.9, TextStringSimpleNode::measure 1.6, Compose:applyChanges 1.5, AndroidOwner:draw 0.8, TextLayout:initLayout 0.7
  after type 'приказ' (x): 250 results
M clear@x@r7-1: worst 11.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 11.6 + next 8.5 (from the entry: 11.6, 8.5, 0.3, 0.3); frames 25 ms, main thread 34 ms; marks 
  worst frame self: TextLayout:initLayout 3.6, AndroidOwner:measureAndLayout 2.5, Compose:recompose 2.3, Compose:applyChanges 1.3, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.5
M type@x@r7-2: worst 26.9 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 39 (4 with >= 3 ms); entry frame 26.9 + next 3.7 (from the entry: 26.9, 3.7, 0.3, 0.3); frames 73 ms, main thread 99 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 11.6, Compose:applyChanges 10.4, Compose:recompose 2.1, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.5
  after type 'любов' (x): 196 results
M clear@x@r7-2: worst 13.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 13.1 + next 7.0 (from the entry: 13.1, 7.0, 0.3, 0.3); frames 29 ms, main thread 41 ms; marks 
  worst frame self: Compose:recompose 5.0, AndroidOwner:measureAndLayout 4.4, Compose:applyChanges 1.4, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.5
M type@x@r7-3: worst 16.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 39 (7 with >= 3 ms); entry frame 16.5 + next 10.4 (from the entry: 16.5, 10.4, 0.8, 0.4); frames 82 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.2, Record View#draw() 3.1, TextStringSimpleNode::measure 1.6, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.3, Recomposer:recompose 1.1
  after type 'мария' (x): 44 results
M clear@x@r7-3: worst 14.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 14.2 + next 6.8 (from the entry: 14.2, 6.8, 2.8, 0.3); frames 32 ms, main thread 41 ms; marks 
  worst frame self: AndroidOwner:draw 4.6, TextStringSimpleNode::measure 3.8, Compose:recompose 1.9, Compose:applyChanges 1.4, AndroidOwner:measureAndLayout 1.4
M typef@x@r7: worst 5.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 41 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 38 ms, main thread 59 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.3, animation 0.9, Compose:recompose 0.6
  after fast type (x):  results
M clearf@x@r7: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 12.7 + next 8.7 (from the entry: 12.7, 8.7, 0.3, 0.3); frames 30 ms, main thread 42 ms; marks 
  worst frame self: Compose:recompose 5.1, TextStringSimpleNode::measure 4.0, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 0.7, AndroidOwner:draw 0.5
## T8. Round 8: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r8-1: worst 19.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 37 (10 with >= 3 ms); entry frame 12.2 + next 5.2 (from the entry: 12.2, 5.2, 0.3, 2.0); frames 109 ms, main thread 138 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 5.9, TextStringSimpleNode::measure 4.4, AndroidOwner:draw 3.6, Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.0
  after type 'приказ' (x): 250 results
M clear@x@r8-1: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 15.7 + next 3.9 (from the entry: 15.7, 3.9, 0.3, 0.3); frames 25 ms, main thread 33 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.5, Compose:recompose 4.4, Compose:applyChanges 4.0, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.7, TextLayout:initLayout 0.6
M type@x@r8-2: worst 25.6 ms CPU (rows composed in it 0); frames >16 2, >25 1, >30 0 of 37 (5 with >= 3 ms); entry frame 16.0 + next 10.8 (from the entry: 16.0, 10.8, 0.4, 0.3); frames 77 ms, main thread 97 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 17.0, Compose:recompose 3.6, Compose:applyChanges 1.6, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.8, TextLayout:initLayout 0.6
  after type 'любов' (x): 196 results
M clear@x@r8-2: worst 15.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 17 (2 with >= 3 ms); entry frame 15.4 + next 3.6 (from the entry: 15.4, 3.6, 0.3, 0.3); frames 26 ms, main thread 35 ms; marks 
  worst frame self: Compose:applyChanges 6.2, Compose:recompose 5.1, AndroidOwner:measureAndLayout 1.5, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6
M type@x@r8-3: worst 17.3 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 39 (7 with >= 3 ms); entry frame 13.2 + next 6.7 (from the entry: 13.2, 6.7, 0.7, 0.4); frames 87 ms, main thread 113 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.4, AndroidOwner:measureAndLayout 4.3, Compose:applyChanges 3.5, AndroidOwner:draw 1.5, TextStringSimpleNode::measure 1.2, TextLayout:initLayout 0.6
  after type 'мария' (x): 44 results
M clear@x@r8-3: worst 17.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 17 (3 with >= 3 ms); entry frame 17.6 + next 9.0 (from the entry: 17.6, 9.0, 0.3, 0.3); frames 35 ms, main thread 44 ms; marks 
  worst frame self: Compose:applyChanges 5.4, Compose:recompose 5.3, AndroidOwner:draw 3.6, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 0.9, TextLayout:initLayout 0.5
M typef@x@r8: worst 3.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 43 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 32 ms, main thread 52 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.0
  after fast type (x):  results
M clearf@x@r8: worst 12.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (2 with >= 3 ms); entry frame 12.3 + next 12.7 (from the entry: 12.3, 12.7, 0.3, 0.3); frames 31 ms, main thread 38 ms; marks 
  worst frame self: Compose:recompose 7.0, AndroidOwner:draw 3.7
M type@base@r8-1: worst 12.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 41 (9 with >= 3 ms); entry frame 9.9 + next 0.2 (from the entry: 9.9, 0.2, 0.3, 0.3); frames 77 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.8, TextStringSimpleNode::measure 2.1, Compose:applyChanges 1.6, AndroidOwner:draw 1.3, TextLayout:initLayout 1.3
  after type 'приказ' (base): 250 results
M clear@base@r8-1: worst 18.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 18.5 + next 0.3 (from the entry: 18.5, 0.3, 0.3, 0.3); frames 24 ms, main thread 35 ms; marks 
  worst frame self: Compose:applyChanges 7.1, TextStringSimpleNode::measure 4.3, Compose:recompose 2.6, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.0, TextLayout:initLayout 0.9
M type@base@r8-2: worst 11.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 38 (3 with >= 3 ms); entry frame 9.4 + next 0.3 (from the entry: 9.4, 0.3, 0.3, 2.8); frames 41 ms, main thread 63 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.9, AndroidOwner:measureAndLayout 2.5, Compose:applyChanges 2.1, TextStringSimpleNode::measure 1.4, AndroidOwner:draw 0.9, TextLayout:initLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r8-2: worst 19.0 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (1 with >= 3 ms); entry frame 19.0 + next 0.3 (from the entry: 19.0, 0.3, 0.3, 0.4); frames 26 ms, main thread 36 ms; marks 
  worst frame self: Compose:applyChanges 7.7, AndroidOwner:measureAndLayout 5.0, Compose:recompose 2.4, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, TextLayout:initLayout 0.9
M type@base@r8-3: worst 16.8 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 33 (6 with >= 3 ms); entry frame 13.6 + next 0.4 (from the entry: 13.6, 0.4, 0.3, 4.4); frames 73 ms, main thread 98 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.8, Compose:applyChanges 3.0, Compose:recompose 2.8, TextStringSimpleNode::measure 2.6, AndroidOwner:draw 1.7, TextLayout:initLayout 1.0
  after type 'мария' (base): 44 results
M clear@base@r8-3: worst 21.2 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 16 (2 with >= 3 ms); entry frame 21.2 + next 0.3 (from the entry: 21.2, 0.3, 0.4, 0.3); frames 29 ms, main thread 37 ms; marks 
  worst frame self: TextStringSimpleNode::measure 5.8, AndroidOwner:draw 4.1, TextLayout:initLayout 4.1, Compose:recompose 2.5, Compose:applyChanges 2.1, AndroidOwner:measureAndLayout 1.9
M typef@base@r8: worst 5.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 44 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 38 ms, main thread 56 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.4, Compose:recompose 0.7, Compose:applyChanges 0.5
  after fast type (base):  results
M clearf@base@r8: worst 13.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 18 (1 with >= 3 ms); entry frame 13.9 + next 0.3 (from the entry: 13.9, 0.3, 0.3, 0.3); frames 20 ms, main thread 29 ms; marks 
  worst frame self: Compose:applyChanges 4.2, Compose:recompose 3.3, AndroidOwner:measureAndLayout 2.0, AndroidOwner:draw 1.3, TextLayout:initLayout 1.3, TextStringSimpleNode::measure 1.1
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >16 ms (total) | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---|---
type | base | 24 | 23.9 / 22.8 / 34.2 | 18.9 | 0.3 | 45 | 11 | 3 | 81 (70–99) | 106 (91–124) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 24 | 19.5 / 19.9 / 32.4 | 13.6 | 5.6 | 36 | 5 | 1 | 89 (71–104) | 113 (96–135) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | base | 24 | 19.4 / 20.6 / 32.3 | 19.4 | 0.3 | 21 | 5 | 1 | 28 (25–32) | 38 (34–42) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 24 | 13.9 / 13.9 / 20.9 | 13.9 | 5.7 | 4 | 0 | 0 | 27 (23–32) | 37 (31–42) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | base | 8 | 5.7 / 5.8 / 10.0 | 0.0 | 0.0 | 0 | 0 | 0 | 37 (33–41) | 56 (50–64) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 8 | 7.8 / 9.8 / 19.5 | 4.3 | 0.1 | 3 | 0 | 0 | 42 (36–54) | 61 (56–76) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | base | 8 | 15.2 / 15.4 / 23.3 | 15.2 | 0.3 | 3 | 0 | 0 | 22 (20–24) | 31 (29–33) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 8 | 9.9 / 9.8 / 12.7 | 9.9 | 5.0 | 0 | 0 | 0 | 22 (20–29) | 33 (29–37) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 18
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5885', '8560', '9718', '10512', '12032', '12591', '14179', '14633', '16016', '16477']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 34
   skipped-frames events=34 max=97 total=1856
== Davey: 44
   davey events=44 max=2540ms median=1342ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## wa36x

```
part wa36x; APK: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime 
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 9V45 96-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 4182 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~xsCyLToOaN72Hpbsu4K9dA==/org.chyavorec.app-hYQNKSeuKwlyb1P_RcS1Hg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~boCGs3g3QcWgEMEsTwvXsQ==/org.chyavorec.app.b-eOGr5_SMjdDsebcm68IGOw==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3125 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~boCGs3g3QcWgEMEsTwvXsQ==/org.chyavorec.app.b-eOGr5_SMjdDsebcm68IGOw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~kJyL5rtDAOP-d-XnZ04rwA==/org.chyavorec.app.c-61yh6gAZ2_EhqYbkZB-LAA==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 2534 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~kJyL5rtDAOP-d-XnZ04rwA==/org.chyavorec.app.c-61yh6gAZ2_EhqYbkZB-LAA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~YpTNDMV41bMpGbVWR96uuA==/org.pc.helper-dGm3W_G4V85V1jtSaN00lQ==/base.apk| x86_64: [status=run-from-apk] [reason=unknown] [primary-abi]|
IME now: org.pc.helper/.Ime
## T1. Round 1: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r1-1: worst 16.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 65 (6 with >= 3 ms); entry frame 16.1 + next 0.7 (from the entry: 16.1, 0.7, 0.7, 1.1); frames 112 ms, main thread 105 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.0, AndroidOwner:measureAndLayout 3.7, Constructing StaticLayout 2.1, TextStringSimpleNode::measure 2.0, Compose:applyChanges 1.6, AndroidOwner:draw 1.4
  after type 'приказ' (base): 250 results
M clear@base@r1-1: worst 6.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.1, AndroidOwner:draw 0.8, Compose:applyChanges 0.7, TextStringSimpleNode::measure 0.7
M type@base@r1-2: worst 13.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 52 (2 with >= 3 ms); entry frame 9.1 + next 0.4 (from the entry: 9.1, 0.4, 0.5, 0.5); frames 56 ms, main thread 68 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.1, AndroidOwner:measureAndLayout 3.4, AndroidOwner:draw 1.7, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.3, Constructing StaticLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r1-2: worst 23.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 23.4 + next 0.3 (from the entry: 23.4, 0.3, 0.5, 0.4); frames 33 ms, main thread 41 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 5.0, Compose:recompose 4.8, Compose:applyChanges 4.3, TextStringSimpleNode::measure 4.3, AndroidOwner:draw 3.1, Constructing StaticLayout 0.9
M type@base@r1-3: worst 17.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 59 (7 with >= 3 ms); entry frame 17.1 + next 0.5 (from the entry: 17.1, 0.5, 0.3, 0.3); frames 119 ms, main thread 96 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.4, Compose:recompose 4.3, AndroidOwner:measureAndLayout 3.1, AndroidOwner:draw 1.4, Compose:applyChanges 1.3, Constructing StaticLayout 0.8
  after type 'мария' (base): 44 results
M clear@base@r1-3: worst 12.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 12.3 + next 0.4 (from the entry: 12.3, 0.4, 0.3, 0.5); frames 24 ms, main thread 37 ms; marks 
  worst frame self: Compose:recompose 4.5, TextStringSimpleNode::measure 2.3, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.3, AndroidOwner:draw 0.9, Constructing StaticLayout 0.9
M typef@base@r1: worst 5.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 90 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 63 ms, main thread 73 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:onForgotten 1.9, Compose:recompose 0.9, AndroidOwner:draw 0.6, Compose:applyChanges 0.5
  after fast type (base):  results
M clearf@base@r1: worst 6.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 22 ms, main thread 32 ms; marks 
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6, Compose:applyChanges 0.6
M type@x@r1-1: worst 15.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 66 (14 with >= 3 ms); entry frame 15.2 + next 3.1 (from the entry: 15.2, 3.1, 0.3, 0.4); frames 124 ms, main thread 106 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, Constructing StaticLayout 2.1, AndroidOwner:measureAndLayout 1.5, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.1
  after type 'приказ' (x): 250 results
M clear@x@r1-1: worst 8.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 8.2 + next 3.3 (from the entry: 8.2, 3.3, 3.3, 0.5); frames 22 ms, main thread 26 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 2.3, Compose:recompose 2.0, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6
M type@x@r1-2: worst 24.0 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 53 (8 with >= 3 ms); entry frame 24.0 + next 23.9 (from the entry: 24.0, 23.9, 5.4, 5.3); frames 113 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.0, AndroidOwner:measureAndLayout 5.9, TextStringSimpleNode::measure 4.4, Compose:onForgotten 3.2, Compose:applyChanges 1.6, AndroidOwner:draw 0.9
  after type 'любов' (x): 196 results
M clear@x@r1-2: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (5 with >= 3 ms); entry frame 8.7 + next 8.6 (from the entry: 8.7, 8.6, 3.8, 3.7); frames 38 ms, main thread 34 ms; marks 
  worst frame self: Compose:recompose 3.3, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.6
M type@x@r1-3: worst 17.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 59 (13 with >= 3 ms); entry frame 13.1 + next 14.8 (from the entry: 13.1, 14.8, 0.4, 0.4); frames 143 ms, main thread 135 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 5.2, Compose:applyChanges 4.3, Compose:recompose 3.7, AndroidOwner:draw 1.1, TextStringSimpleNode::measure 1.1, Constructing StaticLayout 0.7
  after type 'мария' (x): 44 results
M clear@x@r1-3: worst 7.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 22 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.8, Constructing StaticLayout 0.5
M typef@x@r1: worst 8.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 81 (10 with >= 3 ms); entry frame 8.6 + next 8.6 (from the entry: 8.6, 8.6, 7.7, 7.6); frames 120 ms, main thread 101 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 2.3, Compose:recompose 2.0, Compose:applyChanges 1.0, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.7
  after fast type (x):  results
M clearf@x@r1: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 21 ms, main thread 29 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.7, Compose:recompose 0.8, AndroidOwner:draw 0.7
## T2. Round 2: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r2-1: worst 17.2 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 65 (11 with >= 3 ms); entry frame 8.8 + next 9.0 (from the entry: 8.8, 9.0, 8.9, 1.2); frames 141 ms, main thread 113 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.4, Compose:applyChanges 5.6, AndroidOwner:measureAndLayout 1.7, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.7
  after type 'приказ' (x): 250 results
M clear@x@r2-1: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 9.6 + next 4.2 (from the entry: 9.6, 4.2, 4.1, 0.4); frames 26 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.6, AndroidOwner:measureAndLayout 1.8, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 0.8, Constructing StaticLayout 0.6
M type@x@r2-2: worst 10.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (8 with >= 3 ms); entry frame 10.4 + next 6.2 (from the entry: 10.4, 6.2, 0.3, 0.4); frames 76 ms, main thread 78 ms; marks  [no input slice: from the trace start]
  worst frame self: Constructing StaticLayout 2.6, Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.4, AndroidOwner:draw 1.4, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0
  after type 'любов' (x): 196 results
M clear@x@r2-2: worst 6.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 33 ms, main thread 29 ms; marks 
  worst frame self: TextStringSimpleNode::measure 2.5, AndroidOwner:draw 1.4, Compose:recompose 0.7
M type@x@r2-3: worst 9.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 62 (6 with >= 3 ms); entry frame 9.1 + next 4.2 (from the entry: 9.1, 4.2, 0.7, 0.6); frames 72 ms, main thread 79 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 2.3, Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 0.7
  after type 'мария' (x): 44 results
M clear@x@r2-3: worst 7.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 25 ms, main thread 29 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6
M typef@x@r2: worst 4.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 82 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 61 ms, main thread 62 ms; marks  [no input slice: from the trace start]
  worst frame self: Choreographer#doFrame 65501 4.2
  after fast type (x):  results
M clearf@x@r2: worst 4.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 26 ms; marks 
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.6
M type@base@r2-1: worst 11.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 67 (10 with >= 3 ms); entry frame 11.2 + next 0.3 (from the entry: 11.2, 0.3, 5.3, 0.4); frames 132 ms, main thread 102 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.7, TextStringSimpleNode::measure 2.3, AndroidOwner:measureAndLayout 1.9, AndroidOwner:draw 1.3, Compose:applyChanges 1.2, Constructing StaticLayout 1.0
  after type 'приказ' (base): 250 results
M clear@base@r2-1: worst 9.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 9.6 + next 0.5 (from the entry: 9.6, 0.5, 0.5, 0.5); frames 19 ms, main thread 26 ms; marks 
  worst frame self: Compose:recompose 3.0, AndroidOwner:measureAndLayout 1.5, AndroidOwner:draw 1.2, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.1, Constructing StaticLayout 0.8
M type@base@r2-2: worst 18.6 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 52 (5 with >= 3 ms); entry frame 18.6 + next 0.5 (from the entry: 18.6, 0.5, 0.6, 4.2); frames 69 ms, main thread 68 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.5, TextStringSimpleNode::measure 4.3, AndroidOwner:measureAndLayout 4.3, Compose:applyChanges 1.7, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r2-2: worst 15.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 15.6 + next 15.5 (from the entry: 15.6, 15.5, 0.4, 0.4); frames 45 ms, main thread 40 ms; marks 
  worst frame self: Constructing StaticLayout 6.8, Compose:recompose 2.5, AndroidOwner:measureAndLayout 2.0, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1
M type@base@r2-3: worst 14.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 62 (12 with >= 3 ms); entry frame 8.0 + next 0.3 (from the entry: 8.0, 0.3, 0.4, 0.3); frames 141 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 5.6, Compose:applyChanges 2.7, Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.0
  after type 'мария' (base): 44 results
M clear@base@r2-3: worst 8.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 26 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.4, AndroidOwner:draw 1.0, Compose:applyChanges 1.0, TextStringSimpleNode::measure 1.0, Constructing StaticLayout 0.9
M typef@base@r2: worst 2.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 83 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 60 ms, main thread 64 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 0.8
  after fast type (base):  results
M clearf@base@r2: worst 5.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 1.4, AndroidOwner:measureAndLayout 1.0, AndroidOwner:draw 0.8, TextStringSimpleNode::measure 0.7, Constructing StaticLayout 0.5
## T3. Round 3: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r3-1: worst 20.4 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 64 (3 with >= 3 ms); entry frame 8.8 + next 0.3 (from the entry: 8.8, 0.3, 0.3, 0.4); frames 74 ms, main thread 84 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 6.9, Constructing StaticLayout 3.8, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.3
  after type 'приказ' (base): 250 results
M clear@base@r3-1: worst 8.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 8.9 + next 0.4 (from the entry: 8.9, 0.4, 0.4, 0.3); frames 17 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
M type@base@r3-2: worst 9.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 58 (2 with >= 3 ms); entry frame 8.3 + next 0.2 (from the entry: 8.3, 0.2, 0.2, 0.3); frames 50 ms, main thread 62 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.3, AndroidOwner:measureAndLayout 2.3, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.7
  after type 'любов' (base): 196 results
M clear@base@r3-2: worst 11.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 11.8 + next 0.4 (from the entry: 11.8, 0.4, 0.4, 0.4); frames 23 ms, main thread 30 ms; marks 
  worst frame self: AndroidOwner:draw 3.6, AndroidOwner:measureAndLayout 2.4, Compose:recompose 2.3, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, Constructing StaticLayout 0.7
M type@base@r3-3: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 56 (10 with >= 3 ms); entry frame 12.2 + next 0.2 (from the entry: 12.2, 0.2, 0.4, 0.3); frames 87 ms, main thread 80 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 4.4, Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.8, TextStringSimpleNode::measure 1.3, Compose:applyChanges 1.1, Constructing StaticLayout 0.7
  after type 'мария' (base): 44 results
M clear@base@r3-3: worst 19.7 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 19.7 + next 19.6 (from the entry: 19.7, 19.6, 0.3, 0.3); frames 49 ms, main thread 35 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.6, Compose:applyChanges 4.2, TextStringSimpleNode::measure 4.1, Compose:onRemembered 2.4, Compose:recompose 2.0, AndroidOwner:draw 0.9
M typef@base@r3: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 86 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 71 ms, main thread 68 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 6.2
  after fast type (base):  results
M clearf@base@r3: worst 5.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 21 ms; marks 
  worst frame self: Compose:recompose 1.4, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.7, Constructing StaticLayout 0.5
M type@x@r3-1: worst 19.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 69 (14 with >= 3 ms); entry frame 19.1 + next 19.0 (from the entry: 19.1, 19.0, 12.1, 12.0); frames 150 ms, main thread 109 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.8, TextStringSimpleNode::measure 4.3, AndroidOwner:measureAndLayout 4.2, AndroidOwner:draw 1.8, Compose:applyChanges 1.4, Constructing StaticLayout 0.5
  after type 'приказ' (x): 250 results
M clear@x@r3-1: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 22 ms, main thread 26 ms; marks 
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.7, Constructing StaticLayout 0.5
M type@x@r3-2: worst 9.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 56 (3 with >= 3 ms); entry frame 9.0 + next 2.3 (from the entry: 9.0, 2.3, 1.3, 1.3); frames 53 ms, main thread 62 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.1, Compose:recompose 2.0, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6
  after type 'любов' (x): 196 results
M clear@x@r3-2: worst 11.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 11.3 + next 2.7 (from the entry: 11.3, 2.7, 2.7, 0.5); frames 24 ms, main thread 28 ms; marks 
  worst frame self: Compose:recompose 4.6, Compose:applyChanges 2.6, AndroidOwner:measureAndLayout 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6
M type@x@r3-3: worst 19.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 60 (11 with >= 3 ms); entry frame 11.1 + next 2.2 (from the entry: 11.1, 2.2, 0.4, 0.4); frames 119 ms, main thread 110 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 8.0, TextStringSimpleNode::measure 4.2, AndroidOwner:measureAndLayout 3.0, AndroidOwner:draw 1.4, Compose:applyChanges 1.2, Constructing StaticLayout 0.6
  after type 'мария' (x): 44 results
M clear@x@r3-3: worst 5.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 28 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 23 ms, main thread 28 ms; marks 
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.1, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.6
M typef@x@r3: worst 4.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 89 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 65 ms, main thread 61 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.5, Compose:applyChanges 0.6
  after fast type (x):  results
M clearf@x@r3: worst 5.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 24 ms; marks 
  worst frame self: Constructing StaticLayout 2.6, Compose:recompose 0.7, AndroidOwner:draw 0.6
## T4. Round 4: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r4-1: worst 13.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 70 (13 with >= 3 ms); entry frame 9.2 + next 2.2 (from the entry: 9.2, 2.2, 0.3, 0.4); frames 126 ms, main thread 102 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.8, AndroidOwner:measureAndLayout 3.5, Constructing StaticLayout 2.4, Compose:applyChanges 0.7, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6
  after type 'приказ' (x): 250 results
M clear@x@r4-1: worst 9.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (5 with >= 3 ms); entry frame 9.0 + next 4.6 (from the entry: 9.0, 4.6, 4.6, 0.4); frames 31 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 2.0, TextStringSimpleNode::measure 1.7, Compose:applyChanges 1.4, AndroidOwner:measureAndLayout 1.3, AndroidOwner:draw 1.0
M type@x@r4-2: worst 10.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 56 (3 with >= 3 ms); entry frame 8.5 + next 2.9 (from the entry: 8.5, 2.9, 2.9, 0.4); frames 56 ms, main thread 62 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 3.1, Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.6
  after type 'любов' (x): 196 results
M clear@x@r4-2: worst 5.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 16 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.0, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.6, AndroidOwner:draw 0.6
M type@x@r4-3: worst 15.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 62 (16 with >= 3 ms); entry frame 10.7 + next 10.7 (from the entry: 10.7, 10.7, 4.5, 4.4); frames 124 ms, main thread 94 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.5, Constructing StaticLayout 3.3, Record View#draw() 2.1, Compose:recompose 1.9, Compose:applyChanges 1.4, TextStringSimpleNode::measure 0.6
  after type 'мария' (x): 44 results
M clear@x@r4-3: worst 6.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 26 ms; marks 
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.1, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6
M typef@x@r4: worst 3.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 84 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 59 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.0, Compose:applyChanges 0.6, TextStringSimpleNode::measure 0.5
  after fast type (x):  results
M clearf@x@r4: worst 6.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 20 ms, main thread 30 ms; marks 
  worst frame self: Constructing StaticLayout 3.4, Compose:recompose 0.8, AndroidOwner:draw 0.6, AndroidOwner:measureAndLayout 0.5, TextStringSimpleNode::measure 0.5
M type@base@r4-1: worst 11.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 64 (12 with >= 3 ms); entry frame 9.0 + next 0.9 (from the entry: 9.0, 0.9, 0.3, 0.3); frames 119 ms, main thread 101 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.2, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.2, Constructing StaticLayout 1.1, AndroidOwner:draw 0.9
  after type 'приказ' (base): 250 results
M clear@base@r4-1: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 10.3 + next 0.4 (from the entry: 10.3, 0.4, 0.3, 0.4); frames 19 ms, main thread 25 ms; marks 
  worst frame self: AndroidOwner:draw 3.6, Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.7
M type@base@r4-2: worst 18.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 51 (2 with >= 3 ms); entry frame 18.9 + next 0.3 (from the entry: 18.9, 0.3, 0.2, 0.4); frames 56 ms, main thread 68 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 4.3, Compose:recompose 4.2, AndroidOwner:measureAndLayout 3.4, Compose:onForgotten 3.2, AndroidOwner:draw 1.2, Compose:applyChanges 1.0
  after type 'любов' (base): 196 results
M clear@base@r4-2: worst 8.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 25 ms, main thread 24 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.3, AndroidOwner:draw 1.2, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.7
M type@base@r4-3: worst 19.4 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 62 (8 with >= 3 ms); entry frame 19.4 + next 0.4 (from the entry: 19.4, 0.4, 0.4, 1.2); frames 117 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 9.4, AndroidOwner:measureAndLayout 4.8, TextStringSimpleNode::measure 1.3, Compose:applyChanges 1.1, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
  after type 'мария' (base): 44 results
M clear@base@r4-3: worst 7.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 27 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 26 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M typef@base@r4: worst 4.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 90 (6 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 75 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.5
  after fast type (base):  results
M clearf@base@r4: worst 5.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 15 ms, main thread 21 ms; marks 
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.1, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.7, Constructing StaticLayout 0.6, Compose:applyChanges 0.6
## T5. Round 5: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r5-1: worst 11.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 74 (9 with >= 3 ms); entry frame 11.8 + next 0.2 (from the entry: 11.8, 0.2, 0.3, 0.4); frames 110 ms, main thread 98 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 3.9, Compose:recompose 3.1, AndroidOwner:measureAndLayout 1.5, TextStringSimpleNode::measure 1.1, Constructing StaticLayout 0.8, AndroidOwner:draw 0.7
  after type 'приказ' (base): 250 results
M clear@base@r5-1: worst 15.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 15.9 + next 0.4 (from the entry: 15.9, 0.4, 0.3, 0.4); frames 23 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 6.3, TextStringSimpleNode::measure 3.3, AndroidOwner:draw 1.8, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.2, Constructing StaticLayout 0.8
M type@base@r5-2: worst 11.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (5 with >= 3 ms); entry frame 9.1 + next 0.2 (from the entry: 9.1, 0.2, 0.5, 0.4); frames 68 ms, main thread 65 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.0, Compose:recompose 2.8, TextStringSimpleNode::measure 1.4, Compose:applyChanges 1.3, AndroidOwner:draw 1.2, Constructing StaticLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r5-2: worst 7.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 28 ms; marks 
  worst frame self: Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.1, AndroidOwner:draw 1.0, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.7
M type@base@r5-3: worst 11.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 62 (6 with >= 3 ms); entry frame 8.6 + next 0.4 (from the entry: 8.6, 0.4, 1.0, 1.0); frames 86 ms, main thread 74 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 3.8, AndroidOwner:draw 2.9, Compose:recompose 1.7, Compose:applyChanges 1.2, TextStringSimpleNode::measure 0.6, Constructing StaticLayout 0.6
  after type 'мария' (base): 44 results
M clear@base@r5-3: worst 8.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 8.7 + next 0.4 (from the entry: 8.7, 0.4, 0.3, 0.5); frames 19 ms, main thread 27 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.1, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
M typef@base@r5: worst 4.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 84 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 59 ms, main thread 65 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 3.9
  after fast type (base):  results
M clearf@base@r5: worst 21.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 21.1 + next 0.3 (from the entry: 21.1, 0.3, 0.4, 0.3); frames 29 ms, main thread 35 ms; marks 
  worst frame self: Compose:recompose 8.6, AndroidOwner:draw 3.1, AndroidOwner:measureAndLayout 2.9, Compose:applyChanges 2.5, TextStringSimpleNode::measure 1.6, Constructing StaticLayout 1.2
M type@x@r5-1: worst 15.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 64 (9 with >= 3 ms); entry frame 10.9 + next 2.9 (from the entry: 10.9, 2.9, 0.3, 0.4); frames 121 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 7.0, AndroidOwner:measureAndLayout 4.6, Compose:applyChanges 0.7, AndroidOwner:draw 0.7, TextStringSimpleNode::measure 0.7
  after type 'приказ' (x): 250 results
M clear@x@r5-1: worst 11.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 11.6 + next 7.3 (from the entry: 11.6, 7.3, 7.3, 0.4); frames 33 ms, main thread 34 ms; marks 
  worst frame self: Constructing StaticLayout 3.7, Compose:recompose 2.3, AndroidOwner:measureAndLayout 1.6, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 0.6
M type@x@r5-2: worst 11.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 55 (7 with >= 3 ms); entry frame 11.5 + next 3.8 (from the entry: 11.5, 3.8, 3.7, 0.3); frames 64 ms, main thread 71 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.0, TextStringSimpleNode::measure 3.8, Compose:recompose 1.3, Compose:applyChanges 0.9, AndroidOwner:draw 0.6
  after type 'любов' (x): 196 results
M clear@x@r5-2: worst 12.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (3 with >= 3 ms); entry frame 12.1 + next 3.7 (from the entry: 12.1, 3.7, 3.6, 0.4); frames 27 ms, main thread 31 ms; marks 
  worst frame self: Constructing StaticLayout 4.5, AndroidOwner:measureAndLayout 3.2, Compose:recompose 1.5, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.5
M type@x@r5-3: worst 17.5 ms CPU (rows composed in it 0); frames >16 3, >25 0, >30 0 of 61 (11 with >= 3 ms); entry frame 12.4 + next 2.9 (from the entry: 12.4, 2.9, 0.4, 0.3); frames 126 ms, main thread 110 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.9, AndroidOwner:measureAndLayout 3.8, TextLayout:initLayout 3.2, Compose:applyChanges 1.1, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.9
  after type 'мария' (x): 44 results
M clear@x@r5-3: worst 9.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 9.9 + next 2.7 (from the entry: 9.9, 2.7, 2.6, 0.5); frames 27 ms, main thread 32 ms; marks 
  worst frame self: AndroidOwner:draw 4.0, Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.7, Constructing StaticLayout 0.6
M typef@x@r5: worst 3.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 86 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 67 ms, main thread 67 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:draw 3.3
  after fast type (x):  results
M clearf@x@r5: worst 4.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 16 ms, main thread 24 ms; marks 
  worst frame self: Compose:recompose 1.1, AndroidOwner:measureAndLayout 0.8, TextStringSimpleNode::measure 0.5
## T6. Round 6: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r6-1: worst 18.5 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 70 (14 with >= 3 ms); entry frame 18.5 + next 3.6 (from the entry: 18.5, 3.6, 3.6, 0.6); frames 121 ms, main thread 110 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.9, Constructing StaticLayout 3.6, Compose:recompose 3.3, Compose:applyChanges 1.4, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 0.8
  after type 'приказ' (x): 250 results
M clear@x@r6-1: worst 6.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 21 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 19 ms, main thread 23 ms; marks 
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6
M type@x@r6-2: worst 12.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 51 (6 with >= 3 ms); entry frame 12.9 + next 3.1 (from the entry: 12.9, 3.1, 0.4, 0.3); frames 78 ms, main thread 71 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.9, Constructing StaticLayout 3.3, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.6
  after type 'любов' (x): 196 results
M clear@x@r6-2: worst 13.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 13.9 + next 2.6 (from the entry: 13.9, 2.6, 2.5, 0.5); frames 28 ms, main thread 35 ms; marks 
  worst frame self: TextStringSimpleNode::measure 4.1, Compose:applyChanges 3.2, Compose:recompose 2.0, AndroidOwner:measureAndLayout 1.5, AndroidOwner:draw 1.4, Constructing StaticLayout 0.5
M type@x@r6-3: worst 17.1 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 61 (9 with >= 3 ms); entry frame 10.3 + next 2.5 (from the entry: 10.3, 2.5, 0.4, 0.3); frames 107 ms, main thread 103 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.5, Compose:recompose 3.7, AndroidOwner:draw 3.1, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.5
  after type 'мария' (x): 44 results
M clear@x@r6-3: worst 13.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (5 with >= 3 ms); entry frame 13.6 + next 3.2 (from the entry: 13.6, 3.2, 3.1, 0.5); frames 33 ms, main thread 38 ms; marks 
  worst frame self: Compose:recompose 4.2, AndroidOwner:measureAndLayout 3.3, Compose:applyChanges 3.1, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.6
M typef@x@r6: worst 4.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 84 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 68 ms, main thread 74 ms; marks  [no input slice: from the trace start]
  worst frame self: Record View#draw() 3.2, Compose:recompose 0.8
  after fast type (x):  results
M clearf@x@r6: worst 11.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 11.0 + next 3.0 (from the entry: 11.0, 3.0, 0.4, 0.4); frames 24 ms, main thread 32 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 4.0, TextStringSimpleNode::measure 3.2, Compose:recompose 1.5, Compose:applyChanges 0.6, AndroidOwner:draw 0.6
M type@base@r6-1: worst 19.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 69 (7 with >= 3 ms); entry frame 19.0 + next 0.3 (from the entry: 19.0, 0.3, 0.3, 0.5); frames 122 ms, main thread 118 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 5.7, Compose:applyChanges 3.4, AndroidOwner:draw 3.4, Compose:recompose 2.8, AndroidOwner:measureAndLayout 2.5, Constructing StaticLayout 1.0
  after type 'приказ' (base): 250 results
M clear@base@r6-1: worst 9.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (1 with >= 3 ms); entry frame 9.7 + next 0.5 (from the entry: 9.7, 0.5, 0.4, 0.4); frames 18 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 1.9, AndroidOwner:draw 1.3, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.2, Constructing StaticLayout 0.9
M type@base@r6-2: worst 10.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 56 (9 with >= 3 ms); entry frame 10.8 + next 10.7 (from the entry: 10.8, 10.7, 1.0, 1.0); frames 90 ms, main thread 74 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.4, AndroidOwner:measureAndLayout 2.4, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.2, Constructing StaticLayout 0.9
  after type 'любов' (base): 196 results
M clear@base@r6-2: worst 9.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (5 with >= 3 ms); entry frame 9.1 + next 0.4 (from the entry: 9.1, 0.4, 0.4, 0.4); frames 26 ms, main thread 31 ms; marks 
  worst frame self: Compose:recompose 2.4, AndroidOwner:draw 1.9, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.8
M type@base@r6-3: worst 10.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 55 (8 with >= 3 ms); entry frame 10.7 + next 10.6 (from the entry: 10.7, 10.6, 2.6, 2.5); frames 102 ms, main thread 89 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.5, TextStringSimpleNode::measure 1.3, AndroidOwner:draw 1.2, Compose:applyChanges 1.0, Constructing StaticLayout 0.8
  after type 'мария' (base): 44 results
M clear@base@r6-3: worst 14.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 14.4 + next 0.6 (from the entry: 14.4, 0.6, 0.5, 0.4); frames 26 ms, main thread 33 ms; marks 
  worst frame self: TextStringSimpleNode::measure 3.9, AndroidOwner:draw 3.0, Compose:recompose 2.8, Compose:applyChanges 2.0, AndroidOwner:measureAndLayout 1.2, Constructing StaticLayout 0.7
M typef@base@r6: worst 4.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 89 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 66 ms, main thread 71 ms; marks  [no input slice: from the trace start]
  worst frame self: AIDL::cpp::IDisplayEventConnection::getLatestVsyncEventData: 3.6, AndroidOwner:draw 0.5
  after fast type (base):  results
M clearf@base@r6: worst 5.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 24 ms; marks 
  worst frame self: Compose:recompose 1.3, AndroidOwner:measureAndLayout 1.0, AndroidOwner:draw 0.7, TextStringSimpleNode::measure 0.6, Constructing StaticLayout 0.5
## T7. Round 7: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@base@r7-1: worst 19.5 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 70 (8 with >= 3 ms); entry frame 19.0 + next 0.3 (from the entry: 19.0, 0.3, 0.3, 0.3); frames 130 ms, main thread 120 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 6.6, Constructing StaticLayout 4.1, Compose:recompose 3.2, TextStringSimpleNode::measure 1.6, AndroidOwner:draw 1.5, Compose:applyChanges 1.3
  after type 'приказ' (base): 250 results
M clear@base@r7-1: worst 7.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 20 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 14 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M type@base@r7-2: worst 16.8 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 51 (5 with >= 3 ms); entry frame 11.2 + next 0.2 (from the entry: 11.2, 0.2, 0.3, 0.4); frames 81 ms, main thread 65 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 5.7, Compose:recompose 5.2, AndroidOwner:measureAndLayout 1.9, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r7-2: worst 7.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 26 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.1, AndroidOwner:draw 0.9, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.7
M type@base@r7-3: worst 10.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 63 (9 with >= 3 ms); entry frame 9.8 + next 0.3 (from the entry: 9.8, 0.3, 0.4, 0.4); frames 118 ms, main thread 99 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.3, AndroidOwner:measureAndLayout 4.1
  after type 'мария' (base): 44 results
M clear@base@r7-3: worst 8.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (3 with >= 3 ms); entry frame 8.4 + next 0.4 (from the entry: 8.4, 0.4, 0.3, 0.4); frames 23 ms, main thread 30 ms; marks 
  worst frame self: Compose:recompose 2.1, AndroidOwner:measureAndLayout 1.4, Compose:applyChanges 1.2, AndroidOwner:draw 1.2, TextStringSimpleNode::measure 0.9, Constructing StaticLayout 0.8
M typef@base@r7: worst 5.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 80 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 61 ms, main thread 64 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 3.5, Compose:recompose 0.7
  after fast type (base):  results
M clearf@base@r7: worst 6.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 26 ms; marks 
  worst frame self: Compose:recompose 1.4, AndroidOwner:measureAndLayout 1.4, AndroidOwner:draw 1.3, TextStringSimpleNode::measure 0.7, Constructing StaticLayout 0.6
M type@x@r7-1: worst 12.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 70 (11 with >= 3 ms); entry frame 12.6 + next 8.7 (from the entry: 12.6, 8.7, 1.1, 1.0); frames 100 ms, main thread 100 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.9, Compose:recompose 3.1, Compose:applyChanges 1.2, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 0.7
  after type 'приказ' (x): 250 results
M clear@x@r7-1: worst 6.0 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 19 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 1.1, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.6, AndroidOwner:draw 0.6
M type@x@r7-2: worst 12.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 54 (3 with >= 3 ms); entry frame 9.0 + next 4.7 (from the entry: 9.0, 4.7, 0.3, 0.4); frames 57 ms, main thread 68 ms; marks  [no input slice: from the trace start]
  worst frame self: AndroidOwner:measureAndLayout 4.0, Constructing StaticLayout 2.8, Compose:recompose 2.0, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.6
  after type 'любов' (x): 196 results
M clear@x@r7-2: worst 6.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 25 ms; marks 
  worst frame self: Compose:recompose 1.7, AndroidOwner:measureAndLayout 1.1, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.8, AndroidOwner:draw 0.5
M type@x@r7-3: worst 12.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 58 (15 with >= 3 ms); entry frame 12.2 + next 12.0 (from the entry: 12.2, 12.0, 6.8, 6.6); frames 116 ms, main thread 88 ms; marks  [no input slice: from the trace start]
  worst frame self: Record View#draw() 3.2, AndroidOwner:measureAndLayout 2.8, Compose:recompose 2.1, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.8
  after type 'мария' (x): 44 results
M clear@x@r7-3: worst 8.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 28 (3 with >= 3 ms); entry frame 8.8 + next 3.0 (from the entry: 8.8, 3.0, 2.9, 0.3); frames 25 ms, main thread 32 ms; marks 
  worst frame self: AndroidOwner:measureAndLayout 3.1, Constructing StaticLayout 1.5, Compose:recompose 1.5, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.6
M typef@x@r7: worst 6.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 87 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 68 ms, main thread 66 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:onForgotten 3.5, Compose:recompose 0.8, Compose:applyChanges 0.6
  after fast type (x):  results
M clearf@x@r7: worst 4.9 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 19 ms, main thread 27 ms; marks 
  worst frame self: AndroidOwner:draw 2.2, Compose:recompose 0.7
## T8. Round 8: per variant a new process; typing 3 words (test IME, a letter every 350 ms) and × after each, then a word at 120 ms per letter and ×
M type@x@r8-1: worst 13.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 69 (14 with >= 3 ms); entry frame 10.2 + next 3.6 (from the entry: 10.2, 3.6, 0.4, 0.4); frames 112 ms, main thread 102 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:applyChanges 4.9, Compose:recompose 2.7, AndroidOwner:measureAndLayout 2.0, TextStringSimpleNode::measure 1.2, AndroidOwner:draw 0.6, Constructing StaticLayout 0.5
  after type 'приказ' (x): 250 results
M clear@x@r8-1: worst 5.6 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 24 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 18 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 1.5, AndroidOwner:measureAndLayout 0.9, Compose:applyChanges 0.9, TextStringSimpleNode::measure 0.7
M type@x@r8-2: worst 13.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 52 (5 with >= 3 ms); entry frame 10.8 + next 3.4 (from the entry: 10.8, 3.4, 3.3, 0.2); frames 59 ms, main thread 65 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 4.6, AndroidOwner:measureAndLayout 3.1, Compose:onRemembered 1.7, Compose:applyChanges 1.3, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.6
  after type 'любов' (x): 196 results
M clear@x@r8-2: worst 6.5 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 23 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 1.6, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 1.1, TextStringSimpleNode::measure 0.7, AndroidOwner:draw 0.6
M type@x@r8-3: worst 15.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 64 (6 with >= 3 ms); entry frame 8.5 + next 0.6 (from the entry: 8.5, 0.6, 0.3, 0.3); frames 85 ms, main thread 87 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 10.0, AndroidOwner:measureAndLayout 2.2, Compose:applyChanges 0.9, AndroidOwner:draw 0.7, TextStringSimpleNode::measure 0.6
  after type 'мария' (x): 44 results
M clear@x@r8-3: worst 7.2 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 23 (3 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 29 ms, main thread 27 ms; marks 
  worst frame self: Compose:recompose 1.7, TextStringSimpleNode::measure 1.3, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.1, AndroidOwner:draw 0.5
M typef@x@r8: worst 2.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 89 (0 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 60 ms, main thread 60 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 0.7, Compose:applyChanges 0.5
  after fast type (x):  results
M clearf@x@r8: worst 3.7 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (4 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 22 ms, main thread 24 ms; marks 
  worst frame self: Compose:recompose 1.0, AndroidOwner:draw 0.6, Constructing StaticLayout 0.5
M type@base@r8-1: worst 19.9 ms CPU (rows composed in it 0); frames >16 1, >25 0, >30 0 of 70 (8 with >= 3 ms); entry frame 19.9 + next 0.5 (from the entry: 19.9, 0.5, 0.4, 1.1); frames 103 ms, main thread 88 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 5.7, Lfi0; 3.6, AndroidOwner:measureAndLayout 2.8, Constructing StaticLayout 1.7, TextStringSimpleNode::measure 1.7, AndroidOwner:draw 1.5
  after type 'приказ' (base): 250 results
M clear@base@r8-1: worst 7.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 22 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 13 ms, main thread 19 ms; marks 
  worst frame self: Compose:recompose 1.8, AndroidOwner:measureAndLayout 1.2, Compose:applyChanges 1.0, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.8, Constructing StaticLayout 0.7
M type@base@r8-2: worst 8.4 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 57 (4 with >= 3 ms); entry frame 8.4 + next 0.2 (from the entry: 8.4, 0.2, 0.4, 0.3); frames 50 ms, main thread 54 ms; marks  [no input slice: from the trace start]
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.4, TextStringSimpleNode::measure 1.2, Compose:applyChanges 1.2, AndroidOwner:draw 1.1, Constructing StaticLayout 0.8
  after type 'любов' (base): 196 results
M clear@base@r8-2: worst 10.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 28 (1 with >= 3 ms); entry frame 10.3 + next 0.3 (from the entry: 10.3, 0.3, 0.3, 0.4); frames 20 ms, main thread 27 ms; marks 
  worst frame self: Compose:recompose 3.1, AndroidOwner:draw 2.0, AndroidOwner:measureAndLayout 1.3, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, Constructing StaticLayout 0.9
M type@base@r8-3: worst 17.1 ms CPU (rows composed in it 0); frames >16 2, >25 0, >30 0 of 62 (11 with >= 3 ms); entry frame 14.9 + next 0.3 (from the entry: 14.9, 0.3, 0.3, 0.3); frames 139 ms, main thread 104 ms; marks  [no input slice: from the trace start]
  worst frame self: TextStringSimpleNode::measure 6.9, Compose:recompose 3.8, Compose:applyChanges 2.3, AndroidOwner:measureAndLayout 1.8, AndroidOwner:draw 0.9, Constructing StaticLayout 0.5
  after type 'мария' (base): 44 results
M clear@base@r8-3: worst 7.8 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 26 (1 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 17 ms, main thread 22 ms; marks 
  worst frame self: Compose:recompose 1.9, AndroidOwner:measureAndLayout 1.5, Compose:applyChanges 1.1, TextStringSimpleNode::measure 1.0, AndroidOwner:draw 0.9, Constructing StaticLayout 0.7
M typef@base@r8: worst 7.1 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 91 (2 with >= 3 ms); entry frame 0.0 + next 0.0 (from the entry: ); frames 63 ms, main thread 70 ms; marks  [no input slice: from the trace start]
  worst frame self: postAndWait 4.2, Compose:recompose 0.8, Compose:applyChanges 0.5
  after fast type (base):  results
M clearf@base@r8: worst 11.3 ms CPU (rows composed in it 0); frames >16 0, >25 0, >30 0 of 25 (1 with >= 3 ms); entry frame 11.3 + next 0.2 (from the entry: 11.3, 0.2, 0.3, 0.3); frames 19 ms, main thread 24 ms; marks 
  worst frame self: Compose:recompose 4.0, Constructing StaticLayout 2.8, AndroidOwner:measureAndLayout 1.6, TextStringSimpleNode::measure 0.9, AndroidOwner:draw 0.9, Compose:applyChanges 0.6
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
## Z. The table: main-thread CPU (Running) per doFrame, by interaction and variant
kind | variant | n | worst frame CPU ms: median / mean / max | entry frame median | next frame median | frames >16 ms (total) | frames >25 ms (total) | frames >30 ms (total) | CPU of all frames: median (IQR) | main-thread CPU of the window: median (IQR) | marks per interaction, median: screen / bar / search / chip / sug / item / row / fresh
---|---|---|---|---|---|---|---|---|---|---|---
type | base | 24 | 13.9 / 14.7 / 20.4 | 11.2 | 0.3 | 16 | 0 | 0 | 102 (70–119) | 88 (68–102) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
type | x | 24 | 14.4 / 14.7 / 24.0 | 10.9 | 3.6 | 13 | 0 | 0 | 112 (73–124) | 97 (73–108) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | base | 24 | 9.0 / 10.6 / 23.4 | 9.0 | 0.4 | 3 | 0 | 0 | 19 (17–26) | 26 (25–31) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clear | x | 24 | 7.7 / 8.4 / 13.9 | 0.0 | 0.0 | 0 | 0 | 0 | 25 (20–29) | 29 (25–32) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | base | 8 | 4.8 / 5.1 / 7.1 | 0.0 | 0.0 | 0 | 0 | 0 | 63 (60–70) | 67 (64–70) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
typef | x | 8 | 4.5 / 4.9 / 8.6 | 0.0 | 0.0 | 0 | 0 | 0 | 66 (60–68) | 66 (61–72) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | base | 8 | 5.9 / 8.3 / 21.1 | 0.0 | 0.0 | 1 | 0 | 0 | 17 (15–21) | 25 (22–31) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
clearf | x | 8 | 5.2 / 6.0 / 11.0 | 0.0 | 0.0 | 0 | 0 | 0 | 19 (17–22) | 26 (24–30) | 0 / 0 / 0 / 0 / 0 / 0 / 0 / 0
CRASH new: FATAL 0, base: FATAL 0; ANR 0; traces kept: 0
contact sheets: 0 in sheets/
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4527', '6074', '7387', '7887', '9374', '9845', '11314', '11787', '13169', '13636']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 17
   skipped-frames events=17 max=86 total=925
== Davey: 32
   davey events=32 max=1632ms median=1024ms
== NativeLink: 10
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

