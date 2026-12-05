# Wave 27 perf: catalogue typing and cold start — NEW (09d4394e) against BASE = main (638b8a33), emulator A/B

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

## Runs and parts

debug/w30-type (runs in runs.txt, latest 47557886945 @ 845a2de). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x (API 36). Per-part table: <part>/table.md; screen recordings as frames in <part>/frames/<name>/ and contact sheets in <part>/sheets/. The previous A/B: [../v143type/index.md](../v143type/index.md).

| part | status |
|---|---|
| cs33 | COMPLETE; part=cs33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| cs36x | COMPLETE; part=cs36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| wa33 | COMPLETE; part=wa33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| wa36x | COMPLETE; part=wa36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE)
1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h)
1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW)
app.apk 4763774 bytes
app-base.apk 4763018 bytes
app-mid.apk 4764522 bytes
```

## cs33

```
part cs33; APK: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15983 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  AMD EPYC 9V74 80-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3493 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~9ye2wKVODFz-ePU5zV7jlQ==/org.chyavorec.app-UwDnnTJMWMpqJVRVH7dtgw==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 2807 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~yULBTpFIuBCpwVwncADEjA==/org.chyavorec.app.b-M0gnwtpAURC2SKVWm1uqww==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /data/app/~~KVQuJ6G3BKghTJWlqqbbow==/org.chyavorec.app.c-EsMUrDdeF3piFbj8iUm1ZQ==/base.apk| x86_64: [status=verify] [reason=install]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 2992 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~KVQuJ6G3BKghTJWlqqbbow==/org.chyavorec.app.c-EsMUrDdeF3piFbj8iUm1ZQ==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
the starts: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE);1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h);1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW);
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
## CT. Traced cold starts (Perfetto): h (MAIN with the startup sections) ×6, base and x ×3
C h@1: startup 2235 ms (TotalTime 2235); main thread: running 148, runnable 446, sleeping 1590, io 20 ms; all CPUs busy 94% of 2
  phases: bindApplication @109 +431 (cpu 24); activityStart @540 +90 (cpu 8); activityResume @645 +426 (cpu 3); first doFrame @1072 +24 (cpu 8); settings ready @1468; end @2235
  w30 (main): Application.super.onCreate @532 +0.0, AppDiagnostics.install @532 +0.4, AppContainer() @533 +3.8, watchReader @536 +0.0, launch setUpBackground @536 +3.6, installSplashScreen @553 +0.5, Activity.super.onCreate @554 +0.2, EdgeToEdge @560 +0.0, onUiStart @560 +69.7, setContent @630 +0.2, AppPerf.attach @630 +0.1, compose content @1080 +0.0, settings null @1081 +0.0, compose content @1468 +0.0, settings ready @1468 +0.0
  w30 (bg): bg setUpBackground @615 +3125, bg warmDecor @675 +395, bg warmFonts @675 +466, bg warmData @1070 +50
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 76/957×3, bindApplication 24/431, msg Handler (android.app.ActivityThread$H)  null: # 12/532×4, PostFork 6/27, msg Handler (android.os.Handler)  ad: # 2/2×2, ZygoteInit 2/2, ActivityThreadMain 1/6, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 1/1×6, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, perfetto_hprof init. 0/0, msg Handler (android.os.Handler)  rm#: # 0/0
  main self wall: traversal 525×3, binder transaction 484×70, activityResume 421, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 370, Compose:recompose 52×38, AssetManager::OpenNonAssetFd(res/EG.ttf) 51, AndroidOwner:draw 40×2, TextLayout:initLayout 33×58, PostFork 27, bindApplication 25, TextStringSimpleNode::measure 23×22, AndroidOwner:measureAndLayout 12×2, Compose:applyChanges 12×37, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 11, Record View#draw() 11×2, Theme::ApplyStyle 5×7, MapImageFile 5, w# AppContainer() 4, AndroidOwner:onMeasure 4×4, w# launch setUpBackground 4, reportFullyDrawn() for {org.chyavorec.app.c/org.chyavorec.app.MainActivity} 3, w# onUiStart 3
  threads (running ms): RenderThread 578, chyavorec.app.c 148, RenderThread 19, DefaultDispatch 19, DefaultDispatch 18, ADB-JDWP Connec 9, DefaultDispatch 8, Profile Saver 6, ConnectivityThr 5
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 11, traversal 7, binder transaction 2, Compose:initializeView 1, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, Choreographer#doFrame 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0
C h@2: startup 1927 ms (TotalTime 1926); main thread: running 137, runnable 455, sleeping 1313, io 8 ms; all CPUs busy 96% of 2
  phases: bindApplication @349 +344 (cpu 39); activityStart @693 +19 (cpu 12); activityResume @713 +59 (cpu 4); first doFrame @773 +13 (cpu 4); settings ready @1185; end @1927
  w30 (main): Application.super.onCreate @689 +0.0, AppDiagnostics.install @689 +0.3, AppContainer() @689 +0.6, watchReader @690 +0.0, launch setUpBackground @690 +0.3, installSplashScreen @700 +0.2, Activity.super.onCreate @701 +0.2, EdgeToEdge @706 +0.0, onUiStart @706 +0.8, setContent @707 +0.3, AppPerf.attach @707 +0.1, compose content @778 +0.0, settings null @778 +0.0, compose content @1184 +0.0, settings ready @1185 +0.0
  w30 (bg): bg setUpBackground @712 +3111, bg warmFonts @797 +236, bg warmData @1033 +48, bg warmDecor @1033 +2
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 63/895×3, bindApplication 39/344, msg Handler (android.app.ActivityThread$H)  null: # 17/80×4, msg Handler (android.os.Handler)  ad: # 2/2×2, ZygoteInit 2/2, ActivityThreadMain 1/50, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 1/1×6, perfetto_hprof init. 1/1, PostFork 1/15, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, MountEmulatedStorage 0/0
  main self wall: traversal 552×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 397, binder transaction 230×71, Waiting for workers 91, postAndWait 48, ResourcesManager#applyConfigurationToResources 46×3, Compose:recompose 35×21, LZ# decompress block 33×3, activityResume 30, AppImage:InternString 23, Lock contention on ClassLinker classes lock (owner tid: #) 23, Choreographer#scheduleVsyncLocked 19×4, AndroidOwner:draw 18×2, PostFork 15, TextStringSimpleNode::measure 15×22, TextLayout:initLayout 9×28, performCreate:org.chyavorec.app.MainActivity 7, bindApplication 5, Compose:applyChanges 4×21, Compose:onRemembered 4×17, EmojiCompatInitializer 4, Setup proxies 3
  threads (running ms): RenderThread 585, chyavorec.app.c 137, RenderThread 37, DefaultDispatch 32, RenderThread 29, DefaultDispatch 21, DefaultDispatch 8, DefaultDispatch 5, Runtime worker  5
  first frame self: binder transaction 7, traversal 4, Compose:initializeView 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 0, Compose:recompose 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0, binder transaction 0
C h@3: startup 2195 ms (TotalTime 2195); main thread: running 132, runnable 286, sleeping 1714, io 0 ms; all CPUs busy 97% of 2
  phases: bindApplication @385 +206 (cpu 22); activityStart @592 +20 (cpu 5); activityResume @613 +79 (cpu 2); first doFrame @695 +13 (cpu 4); settings ready @1251; end @2195
  w30 (main): Application.super.onCreate @590 +0.0, AppDiagnostics.install @590 +0.3, AppContainer() @591 +0.6, watchReader @591 +0.0, launch setUpBackground @591 +0.3, installSplashScreen @608 +0.3, Activity.super.onCreate @609 +0.2, EdgeToEdge @610 +0.0, onUiStart @611 +1.2, setContent @612 +0.1, AppPerf.attach @612 +0.1, compose content @701 +0.0, settings null @701 +0.0, compose content @1250 +0.0, settings ready @1251 +0.0
  w30 (bg): bg setUpBackground @593 +3041, bg warmDecor @619 +35, bg warmFonts @730 +7, bg warmData @737 +5
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 80/954×2, bindApplication 22/206, msg Handler (android.app.ActivityThread$H)  null: # 11/103×3, ActivityThreadMain 4/22, ZygoteInit 1/1, msg Handler (android.os.Handler)  ad: # 1/1, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  null: # 0/12
  main self wall: traversal 811×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 540, binder transaction 170×70, activityResume 77, ResourcesManager#applyConfigurationToResources 28×3, AndroidOwner:draw 27×2, Compose:recompose 26×21, bindApplication 19, postAndWait 14, TextLayout:initLayout 14×28, AndroidOwner:onMeasure 13×4, TextStringSimpleNode::measure 11×22, Fixup objects 9, MapImageFile 8, dispatchApplyInsets 7×2, Record View#draw() 6, ActivityThreadMain 5, ID#w=#;h=#;src=AssetInputStream{s=null} 4, Compose:applyChanges 4×21, msg Handler (android.app.ActivityThread$H)  null: # 4×3, createClassloaderNamespace 3×3, AppImage:InternString 3
  threads (running ms): RenderThread 826, chyavorec.app.c 132, RenderThread 21, DefaultDispatch 17, DefaultDispatch 14, ConnectivityThr 10, Runtime worker  6, DefaultDispatch 5, DefaultDispatch 4
  first frame self: binder transaction 6, traversal 4, Compose:initializeView 1, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0, Compose:onRemembered 0
C h@4: startup 1835 ms (TotalTime 1834); main thread: running 164, runnable 482, sleeping 1167, io 0 ms; all CPUs busy 97% of 2
  phases: bindApplication @109 +251 (cpu 35); activityStart @360 +7 (cpu 5); activityResume @367 +343 (cpu 2); first doFrame @722 +88 (cpu 6); settings ready @830; end @1835
  w30 (main): Application.super.onCreate @358 +0.0, AppDiagnostics.install @358 +0.3, AppContainer() @359 +0.6, watchReader @359 +0.0, launch setUpBackground @359 +0.3, installSplashScreen @363 +0.2, Activity.super.onCreate @363 +0.3, EdgeToEdge @365 +0.0, onUiStart @365 +0.6, setContent @366 +0.1, AppPerf.attach @366 +0.1, compose content @728 +0.0, settings null @728 +0.0, compose content @830 +0.0, settings ready @830 +0.0
  w30 (bg): bg setUpBackground @537 +3070, bg warmDecor @539 +79, bg warmFonts @618 +17, bg warmData @635 +54
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 94/1234×3, bindApplication 35/251, msg Handler (android.app.ActivityThread$H)  null: # 8/362×4, msg Handler (android.os.Handler)  ad: # 2/2×2, ZygoteInit 1/2, ActivityThreadMain 1/3, PostFork 1/1, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/11×3, MountEmulatedStorage 0/0, msg Handler (android.os.Handler)  rm#: # 0/0
  main self wall: traversal 419×2, binder transaction 353×71, activityResume 304, Compose:recompose 105×29, draw 95, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 73, AndroidOwner:draw 60×2, postAndWait 60, Fixup classes 45, TextStringSimpleNode::measure 43×22, AndroidOwner:onMeasure 20×4, AppImage:UpdateCodeItemAndNterp 17, TextLayout:initLayout 17×28, MapImageFile 16, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 11×3, AssetManager::OpenNonAssetFd(res/w#.ttf) 9, Compose:applyChanges 8×21, setupGraphicsSupport 6, ID#w=#;h=#;src=AssetInputStream{s=null} 6, setSystemFontMap 5, Compose:onRemembered 5×17, makeApplication 4
  threads (running ms): RenderThread 617, chyavorec.app.c 164, RenderThread 32, DefaultDispatch 27, DefaultDispatch 22, DefaultDispatch 10, Runtime worker  8, DefaultDispatch 6, DefaultDispatch 4
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 73, traversal 4, binder transaction 4, binder transaction 3, Compose:initializeView 1, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, Choreographer#scheduleVsyncLocked 0, AndroidOwner:onMeasure 0
C h@5: startup 2151 ms (TotalTime 2151); main thread: running 168, runnable 265, sleeping 1662, io 0 ms; all CPUs busy 98% of 2
  phases: bindApplication @110 +250 (cpu 27); activityStart @360 +96 (cpu 5); activityResume @457 +15 (cpu 2); first doFrame @473 +21 (cpu 8); settings ready @1435; end @2151
  w30 (main): Application.super.onCreate @336 +0.0, AppDiagnostics.install @336 +0.4, AppContainer() @337 +0.6, watchReader @337 +0.0, launch setUpBackground @337 +0.3, installSplashScreen @451 +0.2, Activity.super.onCreate @451 +0.2, EdgeToEdge @453 +0.0, onUiStart @453 +0.6, setContent @453 +0.1, AppPerf.attach @454 +0.0, compose content @483 +0.0, settings null @483 +0.0, compose content @1435 +0.0, settings ready @1435 +0.0
  w30 (bg): bg setUpBackground @338 +66, bg warmDecor @462 +4, bg warmFonts @466 +685, bg warmData @1140 +6
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 92/798×3, bindApplication 27/250, msg Handler (android.app.ActivityThread$H)  null: # 8/112×4, msg Handler (android.os.Handler)  ad: # 2/2×2, ZygoteInit 1/2, ActivityThreadMain 1/7, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 1/1×6, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0
  main self wall: msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 938, traversal 511×3, binder transaction 290×70, TextStringSimpleNode::measure 86×56, Compose:recompose 46×46, AndroidOwner:draw 34×2, createClassloaderNamespace 15×3, activityResume 13, Setup proxies 13, Fixup classes 10, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 8, TextLayout:initLayout 8×94, AndroidOwner:measureAndLayout 7×2, Compose:applyChanges 6×46, LZ# decompress block 5×5, Compose:onRemembered 5×29, activityStart 4, dispatchApplyInsets 4×2, AppImage:UpdateCodeItemAndNterp 3, bindApplication 3, ID#w=#;h=#;src=AssetInputStream{s=null} 3, Choreographer#doFrame 3×3
  threads (running ms): RenderThread 784, chyavorec.app.c 168, DefaultDispatch 21, RenderThread 16, DefaultDispatch 15, DefaultDispatch 12, DefaultDispatch 11, DefaultDispatch 10, DefaultDispatch 7
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 8, traversal 8, binder transaction 2, Compose:initializeView 1, Compose:recompose 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0, binder transaction 0
C h@6: startup 2349 ms (TotalTime 2348); main thread: running 151, runnable 597, sleeping 1535, io 55 ms; all CPUs busy 98% of 2
  phases: bindApplication @190 +187 (cpu 32); activityStart @378 +282 (cpu 9); activityResume @688 +105 (cpu 3); first doFrame @794 +278 (cpu 13); settings ready @1307; end @2349
  w30 (main): Application.super.onCreate @363 +0.0, AppDiagnostics.install @363 +0.4, AppContainer() @364 +0.7, watchReader @364 +0.0, launch setUpBackground @364 +0.4, installSplashScreen @597 +0.4, Activity.super.onCreate @598 +0.2, EdgeToEdge @655 +0.0, onUiStart @655 +4.4, setContent @659 +0.2, AppPerf.attach @660 +0.1, compose content @868 +0.0, settings null @868 +0.0, compose content @1307 +0.0, settings ready @1307 +0.0
  w30 (bg): bg setUpBackground @365 +220, bg warmDecor @694 +8, bg warmFonts @783 +93, bg warmData @877 +6
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 89/1318×2, bindApplication 32/187, msg Handler (android.app.ActivityThread$H)  null: # 17/416×4, ZygoteInit 1/2, msg Handler (android.os.Handler)  ad: # 1/29×2, ActivityThreadMain 1/81, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 1/2×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 1/1×3, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  null: # 0/0, MountEmulatedStorage 0/0
  main self wall: traversal 902×2, binder transaction 408×71, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 231, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 159, activityResume 94, Compose:recompose 84×21, AndroidOwner:draw 56×2, AssetManager::SetApkAssets 55×2, LinearLayout 55, LZ# decompress block 52×3, ResourcesManager#applyConfigurationToResources 32×3, msg Handler (android.os.Handler)  ad: # 29×2, TextStringSimpleNode::measure 15×22, TextLayout:initLayout 13×28, VdexFile::OpenAtAddress /system_ext/framework/oat/x#_#/androidx.window.extensions.vdex 8, ID#w=#;h=#;src=AssetInputStream{s=null} 7, Compose:initializeView 7, msg Handler (android.app.ActivityThread$H)  null: # 5×4, postAndWait 5, AndroidOwner:onLayout 5×2, Fixup classes 5, Compose:applyChanges 4×21
  threads (running ms): RenderThread 725, chyavorec.app.c 151, RenderThread 22, DefaultDispatch 12, DefaultDispatch 11, ConnectivityThr 9, DefaultDispatch 8, DefaultDispatch 8, DefaultDispatch 7
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 159, Compose:recompose 65, binder transaction 43, Compose:initializeView 7, binder transaction 2, traversal 2, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0
C base@1: startup 2823 ms (TotalTime 2823); main thread: running 147, runnable 664, sleeping 1970, io 0 ms; all CPUs busy 98% of 2
  phases: bindApplication @532 +510 (cpu 34); activityStart @1042 +426 (cpu 9); activityResume @1518 +15 (cpu 2); first doFrame @1534 +46 (cpu 5); end @2823
  main top-level by cpu: Choreographer#doFrame 67/1142×2, bindApplication 34/510, activityStart 9/426, ZygoteInit 4/4, CreateThreadPool 3/3, activityResume 2/15, ActivityThreadMain 1/131, PostFork 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, MSG_INSETS_CONTROL_CHANGED 0/0
  main self wall: binder transaction 1019×69, traversal 830×2, Compose:recompose 116×21, postAndWait 97, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 37, ActivityThreadMain 22, MapImageFile 19, TextLayout:initLayout 10×28, activityResume 9, Compose:onRemembered 9×17, /data/app/~~yULBTpFIuBCpwVwncADEjA==/org.chyavorec.app.b-M#gnwtpAURC#SKVWm#uqww==/base.apk 9, TextStringSimpleNode::measure 8×22, ResourcesImpl#updateConfiguration 8×4, performCreate:org.chyavorec.app.MainActivity 8, bindApplication 7, createClassloaderNamespace 6×3, draw 6, makeApplication 5, Compose:applyChanges 5×21, ID#w=#;h=#;src=AssetInputStream{s=null} 4, ZygoteInit 4, ResourcesManager#applyConfigurationToResources 4×3
  threads (running ms): RenderThread 647, chyavorec.app.b 147, DefaultDispatch 26, RenderThread 18, DefaultDispatch 15, DefaultDispatch 9, RenderThread 7, Runtime worker  6, Runtime worker  2
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 37, binder transaction 3, Compose:initializeView 2, traversal 1, binder transaction 1, Compose:recompose 1, AndroidOwner:onLayout 0, dispatchApplyInsets 0, Choreographer#doFrame 0, AndroidOwner:onMeasure 0
C x@1: startup 2057 ms (TotalTime 2057); main thread: running 166, runnable 182, sleeping 1689, io 0 ms; all CPUs busy 99% of 2
  phases: bindApplication @111 +153 (cpu 35); activityStart @263 +16 (cpu 14); activityResume @280 +43 (cpu 4); first doFrame @323 +8 (cpu 5); end @2057
  main top-level by cpu: Choreographer#doFrame 88/789×3, bindApplication 35/153, activityStart 14/16, activityResume 4/43, ActivityThreadMain 4/23, ZygoteInit 1/2, AndroidOwner:outOfFrameExecutor 0/0×2, PostFork 0/0, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, MSG_INSETS_CONTROL_CHANGED 0/0, EmojiCompat.EmojiCompatInitializer.run 0/0
  main self wall: traversal 360×3, postAndWait 250×2, binder transaction 144×71, activityResume 41, Compose:recompose 27×28, setSystemFontMap 23, TextLayout:initLayout 22×58, createClassloaderNamespace 17×3, AndroidOwner:draw 15×3, bindApplication 12, /data/app/~~#ye#wKVODFz-ePU#zV#jlQ==/org.chyavorec.app-UwDnnTJMWMpqJVRVH#dtgw==/base.apk 12, LZ# decompress block 9×4, TextStringSimpleNode::measure 8×22, ID#w=#;h=#;src=AssetInputStream{s=null} 8, performCreate:org.chyavorec.app.MainActivity 7, AndroidOwner:onMeasure 7×4, Setup proxies 5, Compose:applyChanges 5×28, activityStart 4, AndroidOwner:onLayout 4×2, AndroidOwner:measureAndLayout 4×2, ActivityThreadMain 4
  threads (running ms): RenderThread 672, g.chyavorec.app 166, DefaultDispatch 23, DefaultDispatch 22, RenderThread 13, DefaultDispatch 7, binder:13820_1 6, DefaultDispatch 6, DefaultDispatch 5
  first frame self: binder transaction 2, AndroidOwner:onMeasure 2, traversal 1, Compose:initializeView 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, Choreographer#scheduleVsyncLocked 0, binder transaction 0
C base@2: startup 2521 ms (TotalTime 2520); main thread: running 154, runnable 429, sleeping 1925, io 0 ms; all CPUs busy 99% of 2
  phases: bindApplication @158 +213 (cpu 48); activityStart @371 +569 (cpu 7); activityResume @952 +33 (cpu 2); first doFrame @985 +66 (cpu 5); end @2521
  main top-level by cpu: Choreographer#doFrame 77/1134×3, bindApplication 48/213, activityStart 7/569, ZygoteInit 5/5, activityResume 2/33, ActivityThreadMain 1/88, AndroidOwner:outOfFrameExecutor 0/4×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, MSG_INSETS_CONTROL_CHANGED 0/0, CreateThreadPool 0/0
  main self wall: binder transaction 833×71, traversal 750×3, postAndWait 131×2, TextStringSimpleNode::measure 81×66, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 39, AndroidOwner:draw 26×3, bindApplication 25, Compose:recompose 25×46, Lock contention on InternTable lock (owner tid: #) 17, Fixup classes 17, TextLayout:initLayout 11×96, LZ# decompress block 9×10, AndroidOwner:measureAndLayout 9×2, createClassloaderNamespace 8×3, Compose:applyChanges 6×46, activityResume 6, ZygoteInit 5, /system_ext/framework/androidx.window.extensions.jar 5, dispatchApplyInsets 4×2, Setup proxies 4, AndroidOwner:onMeasure 4×4, performCreate:org.chyavorec.app.MainActivity 3
  threads (running ms): RenderThread 682, chyavorec.app.b 154, RenderThread 31, DefaultDispatch 27, RenderThread 27, DefaultDispatch 15, DefaultDispatch 13, DefaultDispatch 13, DefaultDispatch 8
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 39, binder transaction 8, traversal 6, binder transaction 6, dispatchApplyInsets 4, Compose:initializeView 1, Compose:recompose 1, AndroidOwner:onLayout 0, Choreographer#doFrame 0, AndroidOwner:onMeasure 0
C x@2: startup 2090 ms (TotalTime 2089); main thread: running 131, runnable 393, sleeping 1550, io 0 ms; all CPUs busy 97% of 2
  phases: bindApplication @137 +298 (cpu 31); activityStart @435 +335 (cpu 11); activityResume @775 +49 (cpu 5); first doFrame @831 +13 (cpu 5); end @2090
  main top-level by cpu: Choreographer#doFrame 71/936×3, bindApplication 31/298, activityStart 11/335, activityResume 5/49, ZygoteInit 1/1, ActivityThreadMain 1/18, AndroidOwner:outOfFrameExecutor 0/0×2, PostFork 0/1, perfetto_hprof init. 0/0, MSG_INSETS_CONTROL_CHANGED 0/1, MountEmulatedStorage 0/0, EmojiCompat.EmojiCompatInitializer.run 0/0
  main self wall: traversal 599×2, binder transaction 511×70, postAndWait 107, activityStart 45, activityResume 44, LZ# decompress block 42×6, Compose:recompose 35×21, AssetManager::OpenXmlAsset(res/interpolator/linear_out_slow_in.xml) 28, performCreate:org.chyavorec.app.MainActivity 13, TextStringSimpleNode::measure 9×22, createClassloaderNamespace 9×3, TextLayout:initLayout 8×28, makeApplication 7, Compose:applyChanges 7×21, bindApplication 5, ID#w=#;h=#;src=AssetInputStream{s=null} 5, Fixup classes 5, VerifyClassLoaderContextMatch 3×3, AndroidOwner:draw 3×2, AppImage:UpdateCodeItemAndNterp 3, AndroidOwner:onMeasure 2×4, AndroidOwner:onLayout 2×2
  threads (running ms): RenderThread 675, g.chyavorec.app 131, DefaultDispatch 30, DefaultDispatch 25, RenderThread 20, DefaultDispatch 13, android.bg 3, ConnectivityThr 3, shader-pool 2
  first frame self: traversal 5, binder transaction 4, Compose:initializeView 1, AndroidOwner:onLayout 1, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 0, dispatchApplyInsets 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0, binder transaction 0
C base@3: startup 2137 ms (TotalTime 2137); main thread: running 139, runnable 427, sleeping 1538, io 0 ms; all CPUs busy 97% of 2
  phases: bindApplication @203 +120 (cpu 30); activityStart @324 +161 (cpu 6); activityResume @499 +125 (cpu 3); first doFrame @644 +79 (cpu 6); end @2137
  main top-level by cpu: Choreographer#doFrame 65/746×2, bindApplication 30/120, activityStart 6/161, MountEmulatedStorage 3/3, activityResume 3/125, ZygoteInit 2/5, ActivityThreadMain 1/22, AndroidOwner:outOfFrameExecutor 0/0×2, PostFork 0/0, perfetto_hprof init. 0/0, CreateThreadPool 0/0, MSG_INSETS_CONTROL_CHANGED 0/15
  main self wall: traversal 458×2, binder transaction 398×70, Compose:recompose 106×21, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 61, AndroidOwner:draw 60×2, makeApplication 19, activityResume 18, TextLayout:initLayout 11×28, Fixup classes 10, TextStringSimpleNode::measure 9×22, MapImageFile 8, Status 7×24, Compose:applyChanges 7×21, ZygoteInit 5, AppImage:UpdateCodeItemAndNterp 4, AndroidOwner:onMeasure 4×4, bindApplication 4, ID#w=#;h=#;src=AssetInputStream{s=null} 4, MountEmulatedStorage 3, Compose:initializeView 3, Setup proxies 3, performCreate:org.chyavorec.app.MainActivity 2
  threads (running ms): RenderThread 651, chyavorec.app.b 139, RenderThread 29, DefaultDispatch 18, DefaultDispatch 14, DefaultDispatch 10, Runtime worker  4, DefaultDispatch 3, ConnectivityThr 2
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 61, binder transaction 10, Compose:initializeView 3, traversal 2, Compose:recompose 1, dispatchApplyInsets 1, layout 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, Choreographer#scheduleVsyncLocked 0
C x@3: startup 2205 ms (TotalTime 2205); main thread: running 152, runnable 650, sleeping 1391, io 0 ms; all CPUs busy 96% of 2
  phases: bindApplication @123 +466 (cpu 38); activityStart @589 +431 (cpu 7); activityResume @1033 +153 (cpu 3); first doFrame @1237 +56 (cpu 6); end @2205
  main top-level by cpu: Choreographer#doFrame 88/1002×3, bindApplication 38/466, activityStart 7/431, ZygoteInit 3/3, activityResume 3/153, ActivityThreadMain 1/13, AndroidOwner:outOfFrameExecutor 0/2×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, MSG_INSETS_CONTROL_CHANGED 0/3, EmojiCompat.EmojiCompatInitializer.run 0/0
  main self wall: binder transaction 799×70, traversal 440×2, /system_ext/framework/androidx.window.extensions.jar 107, postAndWait 88, Fixup classes 82, createClassloaderNamespace 49×3, Compose:recompose 43×33, activityResume 36, activityStart 26, Compose:onRemembered 16×22, TextLayout:initLayout 15×28, TextStringSimpleNode::measure 8×22, Compose:applyChanges 8×33, bindApplication 7, AndroidOwner:draw 6×2, LZ# decompress block 5×10, performCreate:org.chyavorec.app.MainActivity 5, makeApplication 5, Compose:initializeView 4, dispatchApplyInsets 4×2, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 3, ZygoteInit 3
  threads (running ms): RenderThread 541, g.chyavorec.app 152, DefaultDispatch 20, DefaultDispatch 18, RenderThread 17, DefaultDispatch 9, DefaultDispatch 6, ConnectivityThr 5, DefaultDispatch 4
  first frame self: binder transaction 30, binder transaction 13, Compose:initializeView 4, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 3, Choreographer#doFrame 2, traversal 1, Compose:recompose 1, binder transaction 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0
## CZ. Totals (untraced cold starts; base = MAIN 638b8a33, x = candidate, h = MAIN + trace sections)
TOTALS base: n 14, TotalTime median 2139 ms (IQR 2016–2356), mean 2160, min 1783, max 2551; WaitTime median 2154; all: 2227 1921 2064 2048 2341 2024 1991 2403 1783 2551 2168 2399 2215 2110
TOTALS x: n 14, TotalTime median 2300 ms (IQR 2031–2418), mean 2289, min 1718, max 3255; WaitTime median 2310; all: 3255 2400 2041 2248 2522 2182 2368 2322 1718 2277 2474 2001 1912 2332
TOTALS h: n 14, TotalTime median 2198 ms (IQR 2012–2416), mean 2224, min 1748, max 2727; WaitTime median 2227; all: 2686 2202 2136 1748 2098 2057 2389 2194 1876 2465 2399 2319 1846 2727
traced cold starts, medians (ms; busy_pct — all CPUs) | n | total | startup | run | runnable | sleep | io | busy_pct | bind | bind_cpu | astart | astart_cpu | aresume | gap_resume_first | first_at | first | first_cpu | ready_at
---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
h | 6 | 2173 | 2173 | 150 | 451 | 1562 | 4 | 97 | 250 | 30 | 55 | 7 | 92 | 1 | 747 | 22 | 7 | 1279
base | 3 | 2520 | 2521 | 147 | 429 | 1925 | 0 | 98 | 213 | 34 | 426 | 6 | 33 | 0 | 985 | 66 | 5 | -
x | 3 | 2089 | 2090 | 152 | 394 | 1550 | 0 | 97 | 298 | 35 | 335 | 11 | 49 | 6 | 830 | 13 | 5 | -
CRASH: FATAL 0; ANR 0; traces kept: 6
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6132', '8610', '9304', '9618', '9995', '10248', '10477', '10715', '10967', '11194', '11436', '11668', '11895', '12135', '12483', '12717', '12946', '13820', '14083', '14277']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 66
   skipped-frames events=66 max=89 total=3120
== Davey: 91
   davey events=91 max=2423ms median=1106ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## cs36x

```
part cs36x; APK: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763774 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
host cpu:  AMD EPYC 7763 64-Core Processor
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 7079 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~UtpUiM5Cj_qhWHVqmS2hJg==/org.chyavorec.app-ReUEA3zNXA0xEwTpVQyAOg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~S4y0ciaFG1IsNSjLgaM7bg==/org.chyavorec.app.b-d-WiZki1i6TIaW5c3KPZTA==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3844 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~S4y0ciaFG1IsNSjLgaM7bg==/org.chyavorec.app.b-d-WiZki1i6TIaW5c3KPZTA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~e9e3UBmHiGmsb10KoVkQ4g==/org.chyavorec.app.c-tA2llCjx1lYineJpY906PA==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 3364 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~e9e3UBmHiGmsb10KoVkQ4g==/org.chyavorec.app.c-tA2llCjx1lYineJpY906PA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]|
the starts: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE);1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h);1.2.45 09d4394 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW);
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
## CT. Traced cold starts (Perfetto): h (MAIN with the startup sections) ×6, base and x ×3
C h@1: startup 3010 ms (TotalTime 3009); main thread: running 179, runnable 829, sleeping 1835, io 122 ms; all CPUs busy 96% of 2
  phases: bindApplication @309 +124 (cpu 34); activityStart @569 +672 (cpu 13); activityResume @1241 +1355 (cpu 7); first doFrame @2603 +12 (cpu 6); settings ready @2619; end @3010
  w30 (main): Application.super.onCreate @429 +0.0, AppDiagnostics.install @429 +0.3, AppContainer() @429 +0.5, watchReader @429 +0.0, launch setUpBackground @429 +0.4, installSplashScreen @1211 +6.1, Activity.super.onCreate @1217 +0.2, EdgeToEdge @1229 +0.0, onUiStart @1229 +10.9, setContent @1240 +0.1, AppPerf.attach @1240 +0.0, compose content @2608 +0.0, settings null @2608 +0.0, compose content @2619 +0.0, settings ready @2619 +0.0
  w30 (bg): bg setUpBackground @433 +797, bg warmDecor @1251 +368, bg warmFonts @1619 +229, bg warmData @1848 +140
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 87/397×4, bindApplication 34/124, msg Handler (android.app.ActivityThread$H)  null: # 22/2162×6, ZygoteInit 5/193, MountEmulatedStorage 3/18, msg Handler (android.os.Handler)  ad: # 2/5×2, ActivityThreadMain 1/30, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, setCoreSettings 0/0
  main self wall: activityResume 1335, binder transaction 565×79, ZygoteInit 193, Compose:recompose 168×36, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 130, hintActivityLaunch 122, activityStart 83, traversal 81×3, postAndWait 70×2, ResourcesManager#applyConfigurationToResources 21×3, MountEmulatedStorage 18, bindApplication 15, TextStringSimpleNode::measure 14×22, LZ# decompress block 14×9, ResourcesImpl#updateConfiguration 11×6, Record View#draw() 9×2, AndroidOwner:onMeasure 8×4, TextAnnotatedStringNode:measure 6×7, AndroidOwner:draw 5×3, performCreate:org.chyavorec.app.MainActivity 5, msg Handler (android.os.Handler)  ad: # 5×2, AndroidOwner:measureAndLayout 5×2
  threads (running ms): RenderThread 616, chyavorec.app.c 179, DefaultDispatch 39, DefaultDispatch 25, hwuiTask0 12, DefaultDispatch 8, DefaultDispatch 8, DefaultDispatch 5, android.bg 4
  first frame self: traversal 3, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 2, binder transaction 2, binder transaction 1, Compose:initializeView 1, Compose:recompose 0, binder transaction 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, binder transaction 0
C h@2: startup 2580 ms (TotalTime 2579); main thread: running 139, runnable 831, sleeping 471, io 843 ms; all CPUs busy 97% of 2
  phases: bindApplication @748 +1152 (cpu 38); activityStart @1907 +91 (cpu 8); activityResume @2067 +144 (cpu 4); first doFrame @2216 +13 (cpu 5); settings ready @2233; end @2580
  w30 (main): Application.super.onCreate @1858 +0.0, AppDiagnostics.install @1858 +0.5, AppContainer() @1859 +10.6, watchReader @1885 +0.0, launch setUpBackground @1885 +0.4, installSplashScreen @1987 +0.2, Activity.super.onCreate @1988 +0.1, EdgeToEdge @1994 +0.0, onUiStart @1995 +3.8, setContent @1998 +0.1, AppPerf.attach @1998 +0.0, compose content @2220 +0.0, settings null @2220 +0.0, compose content @2233 +0.0, settings ready @2233 +0.0
  w30 (bg): bg setUpBackground @1885 +105, bg warmFonts @2070 +92, bg warmData @2096 +11, bg warmDecor @2107 +69
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 62/734×4, bindApplication 38/1152, msg Handler (android.app.ActivityThread$H)  null: # 17/309×4, PostFork 3/4, ActivityThreadMain 2/166, ZygoteInit 1/14, msg Handler (android.os.Handler)  ad: # 1/1×2, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, setCoreSettings 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3
  main self wall: DexChecksumUpToDate 514, binder transaction 446×74, Open oat file /data/app/~~e#e#UBmHiGmsb#KoVkQ#g==/org.chyavorec.app.c-tA#llCjx#lYineJpY#PA 212, activityResume 131, AndroidOwner:measureAndLayout 127×2, Compose:recompose 113×26, Constructing StaticLayout 79×30, traversal 72×3, EmojiCompatInitializer 67, AIDL::cpp::IServiceManager::checkService#::cppServer 65×9, Fixup classes 65, bindApplication 58, TextStringSimpleNode::measure 19×22, ZygoteInit 14, LZ# decompress block 13×9, Decoding #x# bitmap 11, w# AppContainer() 11, Lock contention on ClassLinker classes lock (owner tid: #) 9, getAndroidPixels 8, makeApplication 6, Lock contention on a monitor lock (owner tid: #) 4, ActivityThreadMain 4
  threads (running ms): RenderThread 174, chyavorec.app.c 139, hwuiTask0 59, DefaultDispatch 57, DefaultDispatch 18, DefaultDispatch 17, DefaultDispatch 6, DefaultDispatch 5, DefaultDispatch 4
  first frame self: traversal 4, binder transaction 3, Compose:initializeView 2, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, binder transaction 1, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0, Compose:recompose 0, binder transaction 0, dispatchApplyInsets 0, binder transaction 0
C h@3: startup 3065 ms (TotalTime 3065); main thread: running 145, runnable 878, sleeping 1931, io 39 ms; all CPUs busy 97% of 2
  phases: bindApplication @695 +119 (cpu 32); activityStart @901 +429 (cpu 18); activityResume @1331 +1396 (cpu 4); first doFrame @2727 +19 (cpu 3); settings ready @2747; end @3065
  w30 (main): Application.super.onCreate @792 +0.0, AppDiagnostics.install @792 +0.4, AppContainer() @792 +0.5, watchReader @792 +0.0, launch setUpBackground @792 +1.8, installSplashScreen @1263 +24.7, Activity.super.onCreate @1288 +0.2, EdgeToEdge @1321 +0.0, onUiStart @1321 +6.5, setContent @1328 +0.1, AppPerf.attach @1328 +0.0, compose content @2729 +0.0, settings null @2729 +0.0, compose content @2747 +0.0, settings ready @2747 +0.0
  w30 (bg): bg setUpBackground @795 +439, bg warmDecor @1327 +300, bg warmFonts @1628 +126, bg warmData @1754 +139
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 70/494×4, bindApplication 32/119, msg Handler (android.app.ActivityThread$H)  null: # 24/1908×5, ZygoteInit 2/55, msg Handler (android.os.Handler)  ad: # 1/1×2, ActivityThreadMain 1/79, PostFork 1/1, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/1×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 0/0
  main self wall: activityResume 1366, activityStart 194, binder transaction 191×74, Lock contention on a monitor lock (owner tid: #) 178×2, traversal 88×3, Compose:recompose 72×26, ActivityThreadMain 69, ZygoteInit 55, TextStringSimpleNode::measure 53×22, getAndroidPixels 29, performResume:org.chyavorec.app.MainActivity 24, Fixup classes 18, TextLayout:initLayout 16×51, LZ# decompress block 15×9, Constructing StaticLayout 14×47, Compose:applyChanges 13×26, AssetManager::SetConfiguration 10×6, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 7, bindApplication 7, AssetManager::OpenNonAssetFd(res/#Z.ttf) 7, w# onUiStart 6, Compose:onRemembered 6×20
  threads (running ms): RenderThread 313, chyavorec.app.c 145, DefaultDispatch 27, DefaultDispatch 13, hwuiTask0 8, DefaultDispatch 6, DefaultDispatch 5, DefaultDispatch 5, shader-pool 3
  first frame self: binder transaction 7, traversal 5, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 3, binder transaction 1, Compose:initializeView 1, Compose:recompose 0, binder transaction 0, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0, binder transaction 0, dispatchApplyInsets 0
C h@4: startup 2886 ms (TotalTime 2886); main thread: running 161, runnable 921, sleeping 651, io 997 ms; all CPUs busy 95% of 2
  phases: bindApplication @430 +1308 (cpu 41); activityStart @1746 +42 (cpu 12); activityResume @1855 +583 (cpu 12); first doFrame @2456 +20 (cpu 4); settings ready @2678; end @2886
  w30 (main): Application.super.onCreate @1727 +0.0, AppDiagnostics.install @1727 +0.3, AppContainer() @1728 +0.5, watchReader @1728 +0.0, launch setUpBackground @1728 +0.3, installSplashScreen @1762 +6.9, Activity.super.onCreate @1769 +0.1, EdgeToEdge @1787 +0.0, onUiStart @1787 +0.6, setContent @1788 +0.1, AppPerf.attach @1788 +0.0, compose content @2460 +0.0, settings null @2460 +0.0, compose content @2678 +0.0, settings ready @2678 +0.0
  w30 (bg): bg setUpBackground @1729 +13, bg warmDecor @1790 +27, bg warmFonts @1818 +378, bg warmData @2219 +205
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 68/678×4, bindApplication 41/1308, msg Handler (android.app.ActivityThread$H)  null: # 25/697×5, ZygoteInit 5/82, msg Handler (android.os.Handler)  ad: # 2/4×2, ActivityThreadMain 1/13, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 1/5×2, MountEmulatedStorage 0/0, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/47×3, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: Open oat file /data/app/~~e#e#UBmHiGmsb#KoVkQ#g==/org.chyavorec.app.c-tA#llCjx#lYineJpY#PA 732, activityResume 407, binder transaction 293×76, EmojiCompatInitializer 234, Choreographer#doFrame 150×6, ResourcesManager#applyConfigurationToResources 97×3, LZ# decompress block 94×9, traversal 94×2, ZygoteInit 82, bindApplication 79, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 69×5, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 47×3, CommonPool 18, Compose:recompose 14×21, performCreate:org.chyavorec.app.MainActivity 9, Fixup objects 8, TextStringSimpleNode::measure 7×22, ReadImageHeader 7, madvising /data/app/~~e#e#UBmHiGmsb#KoVkQ#g==/org.chyavorec.app.c-tA#llCjx#lYineJpY#PA==/o 6, /data/app/~~e#e#UBmHiGmsb#KoVkQ#g==/org.chyavorec.app.c-tA#llCjx#lYineJpY#PA==/base.apk 5, AndroidOwner:draw 4×2, activityStart 4
  threads (running ms): RenderThread 320, chyavorec.app.c 161, DefaultDispatch 21, DefaultDispatch 19, hwuiTask0 10, DefaultDispatch 7, DefaultDispatch 5, DefaultDispatch 5, DefaultDispatch 5
  first frame self: traversal 8, binder transaction 5, binder transaction 2, binder transaction 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:initializeView 1, Compose:recompose 1, dispatchApplyInsets 0, binder transaction 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C h@5: startup 2466 ms (TotalTime 2466); main thread: running 168, runnable 759, sleeping 1299, io 201 ms; all CPUs busy 97% of 2
  phases: bindApplication @489 +293 (cpu 50); activityStart @801 +383 (cpu 8); activityResume @1185 +938 (cpu 7); first doFrame @2127 +7 (cpu 3); settings ready @2145; end @2466
  w30 (main): Application.super.onCreate @765 +0.0, AppDiagnostics.install @765 +0.3, AppContainer() @765 +0.6, watchReader @766 +0.0, launch setUpBackground @766 +0.6, installSplashScreen @1123 +0.6, Activity.super.onCreate @1123 +0.1, EdgeToEdge @1135 +0.0, onUiStart @1135 +3.6, setContent @1180 +0.2, AppPerf.attach @1180 +0.1, compose content @2129 +0.0, settings null @2129 +0.0, compose content @2144 +0.0, settings ready @2145 +0.0
  w30 (bg): bg setUpBackground @774 +406, bg warmDecor @1180 +76, bg warmFonts @1256 +208, bg warmData @1465 +145
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 71/789×4, bindApplication 50/293, msg Handler (android.app.ActivityThread$H)  null: # 16/1327×5, msg Handler (android.os.Handler)  ad: # 4/5×2, ActivityThreadMain 4/58, PostFork 3/3, ZygoteInit 2/193, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 921, Lock contention on a monitor lock (owner tid: #) 201, ZygoteInit 193, Fixup classes 166, binder transaction 122×76, Compose:recompose 121×21, activityStart 101, traversal 78×2, Lock contention on InternTable lock (owner tid: #) 41, /data/app/~~e#e#UBmHiGmsb#KoVkQ#g==/org.chyavorec.app.c-tA#llCjx#lYineJpY#PA==/base.apk 33, Constructing StaticLayout 31×24, TextStringSimpleNode::measure 23×22, bindApplication 16, Choreographer#doFrame 16×4, Decoding #x# bitmap 13, Compose:applyChanges 12×21, performCreate:org.chyavorec.app.MainActivity 11, AssetManager::SetConfiguration 9×6, CreateContextForClassLoader 8×2, getAndroidPixels 8, performResume:org.chyavorec.app.MainActivity 6, msg Handler (android.os.Handler)  ad: # 5×2
  threads (running ms): RenderThread 407, chyavorec.app.c 168, hwuiTask0 63, DefaultDispatch 36, DefaultDispatch 29, DefaultDispatch 5, DefaultDispatch 5, DefaultDispatch 3, shader-pool 3
  first frame self: binder transaction 2, traversal 1, Compose:initializeView 1, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, binder transaction 0, binder transaction 0, binder transaction 0, dispatchApplyInsets 0
C h@6: startup 2577 ms (TotalTime 2576); main thread: running 172, runnable 567, sleeping 947, io 850 ms; all CPUs busy 94% of 2
  phases: bindApplication @192 +521 (cpu 43); activityStart @724 +607 (cpu 8); activityResume @1335 +649 (cpu 5); first doFrame @1997 +36 (cpu 4); settings ready @2038; end @2577
  w30 (main): Application.super.onCreate @639 +0.0, AppDiagnostics.install @639 +0.7, AppContainer() @639 +12.0, watchReader @651 +0.0, launch setUpBackground @651 +0.7, installSplashScreen @845 +0.4, Activity.super.onCreate @846 +1.2, EdgeToEdge @1319 +0.0, onUiStart @1319 +9.4, setContent @1329 +0.1, AppPerf.attach @1329 +0.0, compose content @2010 +0.0, settings null @2010 +0.0, compose content @2038 +0.0, settings ready @2038 +0.0
  w30 (bg): bg setUpBackground @657 +266, bg warmFonts @1633 +342, bg warmData @1976 +36, bg warmDecor @1976 +15
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 77/817×4, bindApplication 43/521, msg Handler (android.app.ActivityThread$H)  null: # 14/1273×5, msg Handler (android.os.Handler)  ad: # 5/10×2, ZygoteInit 5/5, ActivityThreadMain 1/75, PostFork 0/1, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/1×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/1×3, setCoreSettings 0/0
  main self wall: activityResume 638, AssetManager::OpenXmlAsset(res/interpolator/fast_out_linear_in.xml) 415, binder transaction 396×74, postAndWait 269×2, Constructing StaticLayout 175×54, ReadImageHeader 169, Compose:recompose 169×36, traversal 80×3, AssetManager::OpenXmlAsset(res/Br.xml) 60×3, EmojiCompatInitializer 59, AppImage:UpdateCodeItemAndNterp 19, bindApplication 17, TextStringSimpleNode::measure 16×22, makeApplication 15, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 15, AssetManager::SetConfiguration 14×6, TextAnnotatedStringNode:measure 12×7, w# AppContainer() 12, LZ# decompress block 12×9, activityStart 10, msg Handler (android.os.Handler)  ad: # 10×2, AndroidOwner:draw 10×3
  threads (running ms): RenderThread 261, chyavorec.app.c 172, hwuiTask0 39, DefaultDispatch 29, DefaultDispatch 28, DefaultDispatch 22, DefaultDispatch 8, DefaultDispatch 5, binder:11567_2 4
  first frame self: VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 15, traversal 6, Compose:initializeView 6, binder transaction 5, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 1, binder transaction 1, Compose:recompose 0, dispatchApplyInsets 0, binder transaction 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C base@1: startup 2814 ms (TotalTime 2813); main thread: running 171, runnable 642, sleeping 1954, io 1 ms; all CPUs busy 97% of 2
  phases: bindApplication @295 +76 (cpu 43); activityStart @375 +211 (cpu 9); activityResume @591 +1546 (cpu 5); first doFrame @2137 +73 (cpu 5); end @2814
  main top-level by cpu: Choreographer#doFrame 94/703×3, bindApplication 43/76, clientTransactionExecuted 14/1763×3, ZygoteInit 1/2, ActivityThreadMain 1/232, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/1, setCoreSettings 1/1, AndroidOwner:outOfFrameExecutor 0/1×2, perfetto_hprof init. 0/0, PostFork 0/0, MountEmulatedStorage 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 1321, binder transaction 478×81, postAndWait 305×2, Lock contention on thread list lock (owner tid: #) 170×2, traversal 127×3, performResume:org.chyavorec.app.MainActivity 111, Compose:recompose 44×36, AndroidOwner:draw 36×3, Compose:applyChanges 31×36, Lock contention on ClassLinker classes lock (owner tid: #) 26×2, madvising /data/app/~~S#y#ciaFG#IsNSjLgaM#bg==/org.chyavorec.app.b-d-WiZki#i#TIaW#c#KPZTA= 24×3, TextStringSimpleNode::measure 12×22, getAndroidPixels 9, LZ# decompress block 7×9, Constructing StaticLayout 6×54, AndroidOwner:onMeasure 6×4, AssetManager::SetConfiguration 5×6, performCreate:org.chyavorec.app.MainActivity 4, AndroidOwner:onLayout 4×2, Open oat file /data/app/~~S#y#ciaFG#IsNSjLgaM#bg==/org.chyavorec.app.b-d-WiZki#i#TIaW#c#KP 4, TextAnnotatedStringNode:measure 4×7, bindApplication 4
  threads (running ms): RenderThread 496, chyavorec.app.b 171, DefaultDispatch 36, DefaultDispatch 23, hwuiTask0 13, DefaultDispatch 8, DefaultDispatch 7, DefaultDispatch 7, shader-pool 3
  first frame self: traversal 63, binder transaction 3, binder transaction 2, Compose:initializeView 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Choreographer#doFrame 1, binder transaction 1, Compose:recompose 1, dispatchApplyInsets 0, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0
C x@1: startup 2360 ms (TotalTime 2359); main thread: running 147, runnable 674, sleeping 1312, io 176 ms; all CPUs busy 97% of 2
  phases: bindApplication @307 +393 (cpu 36); activityStart @702 +133 (cpu 9); activityResume @835 +1130 (cpu 10); first doFrame @1966 +34 (cpu 4); end @2360
  main top-level by cpu: Choreographer#doFrame 73/277×3, bindApplication 36/393, clientTransactionExecuted 20/1265×3, ZygoteInit 2/128, ActivityThreadMain 1/113, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/1, AndroidOwner:outOfFrameExecutor 0/9×2, PostFork 0/0, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, AIDL::cpp::IServiceManager::checkService#::cppServer 0/0, setCoreSettings 0/0
  main self wall: activityResume 1095, binder transaction 233×78, Open oat file /data/app/~~UtpUiM#Cj_qhWHVqmS#hJg==/org.chyavorec.app-ReUEA#zNXA#xEwTpVQyAO 171, ZygoteInit 128, ProfileInstallerInitializer 97, Lock contention on a monitor lock (owner tid: #) 89, traversal 73×2, Compose:recompose 63×21, Compose:applyChanges 42×21, performCreate:org.chyavorec.app.MainActivity 28, TextStringSimpleNode::measure 26×22, ResourcesManager#applyConfigurationToResources 17×3, getAndroidPixels 11, DexChecksumUpToDate 10, bindApplication 9, AssetManager::SetConfiguration 9×6, postAndWait 8, ReadImageHeader 8, performResume:org.chyavorec.app.MainActivity 7, EmojiCompatInitializer 5, LZ# decompress block 5×9, AndroidOwner:draw 4×2
  threads (running ms): RenderThread 285, g.chyavorec.app 147, hwuiTask0 121, DefaultDispatch 29, DefaultDispatch 20, DefaultDispatch 13, DefaultDispatch 6, DefaultDispatch 5, ConnectivityThr 5
  first frame self: traversal 19, binder transaction 4, binder transaction 3, binder transaction 2, binder transaction 2, Compose:initializeView 2, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, dispatchApplyInsets 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C base@2: startup 3327 ms (TotalTime 3326); main thread: running 134, runnable 1204, sleeping 1774, io 173 ms; all CPUs busy 99% of 2
  phases: bindApplication @209 +417 (cpu 29); activityStart @809 +664 (cpu 10); activityResume @1478 +1238 (cpu 5); first doFrame @2726 +20 (cpu 4); end @3327
  main top-level by cpu: Choreographer#doFrame 61/774×4, bindApplication 29/417, clientTransactionExecuted 15/1907×3, ZygoteInit 1/5, ActivityThreadMain 1/53, PostFork 0/1, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 0/8, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0, setCoreSettings 0/0
  main self wall: activityResume 1165, binder transaction 1002×77, postAndWait 355×2, LZ# decompress block 181×9, hintActivityLaunch 130, activityStart 76, Compose:recompose 72×36, AndroidOwner:draw 72×3, traversal 60×3, bindApplication 53, setSystemFontMap 20, Fixup classes 19, AssetManager::GetResourceLocales 16×4, EmojiCompatInitializer 11, TextStringSimpleNode::measure 10×22, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 8, makeApplication 5, Compose:applyChanges 5×36, ZygoteInit 5, AssetManager::OpenXmlAsset(res/Br.xml) 4×3, draw-VRI[MainActivity] 4×2, performCreate:org.chyavorec.app.MainActivity 4
  threads (running ms): RenderThread 440, chyavorec.app.b 134, DefaultDispatch 28, DefaultDispatch 21, hwuiTask0 16, DefaultDispatch 15, DefaultDispatch 6, DefaultDispatch 4, android.bg 4
  first frame self: traversal 8, binder transaction 5, binder transaction 2, binder transaction 2, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:initializeView 1, Compose:recompose 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C x@2: startup 3128 ms (TotalTime 3128); main thread: running 161, runnable 778, sleeping 2029, io 99 ms; all CPUs busy 98% of 2
  phases: bindApplication @503 +53 (cpu 20); activityStart @573 +55 (cpu 8); activityResume @635 +2122 (cpu 4); first doFrame @2763 +13 (cpu 3); end @3128
  main top-level by cpu: Choreographer#doFrame 107/507×4, bindApplication 20/53, clientTransactionExecuted 12/2185×2, ZygoteInit 2/89, ActivityThreadMain 1/50, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/5, PostFork 1/1, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/26, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 1885, binder transaction 345×76, postAndWait 196×2, ZygoteInit 89, Compose:recompose 83×36, TextStringSimpleNode::measure 63×22, AndroidOwner:draw 62×3, traversal 53×3, perfetto_hprof init. 26, LZ# decompress block 13×9, performResume:org.chyavorec.app.MainActivity 9, performCreate:org.chyavorec.app.MainActivity 9, CommonPool 8, Compose:applyChanges 8×36, getAndroidPixels 8, TextAnnotatedStringNode:measure 8×7, performStart:org.chyavorec.app.MainActivity 7, bindApplication 7, AndroidOwner:onMeasure 4×4, activityStart 2
  threads (running ms): RenderThread 268, g.chyavorec.app 161, hwuiTask0 46, DefaultDispatch 28, DefaultDispatch 17, DefaultDispatch 15, DefaultDispatch 9, DefaultDispatch 6, shader-pool 5
  first frame self: binder transaction 4, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 2, binder transaction 2, traversal 1, Compose:initializeView 1, binder transaction 1, Compose:recompose 0, dispatchApplyInsets 0, Compose:onRemembered 0, binder transaction 0
C base@3: startup 3033 ms (TotalTime 3033); main thread: running 127, runnable 545, sleeping 2280, io 49 ms; all CPUs busy 98% of 2
  phases: bindApplication @393 +105 (cpu 42); activityStart @527 +750 (cpu 10); activityResume @1286 +1408 (cpu 5); first doFrame @2701 +14 (cpu 5); end @3033
  main top-level by cpu: bindApplication 42/105, Choreographer#doFrame 42/319×3, clientTransactionExecuted 16/2168×3, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 2/27, ZygoteInit 1/2, ActivityThreadMain 1/234, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 1297, binder transaction 660×78, Lock contention on ClassLinker classes lock (owner tid: #) 264×3, Compose:recompose 158×21, activityStart 115, traversal 64×2, Theme::ApplyStyle 49×7, performCreate:org.chyavorec.app.MainActivity 44, performResume:org.chyavorec.app.MainActivity 42, CommonPool 23, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 18, setSystemFontMap 13, MapImageFile 12, bindApplication 12, LZ# decompress block 10×9, /data/app/~~S#y#ciaFG#IsNSjLgaM#bg==/org.chyavorec.app.b-d-WiZki#i#TIaW#c#KPZTA==/base.apk 10, TextStringSimpleNode::measure 6×22, Fixup methods 4, AssetManager::SetConfiguration 4×6, getAndroidPixels 3, Compose:applyChanges 3×21, AndroidOwner:draw 3×2
  threads (running ms): RenderThread 453, chyavorec.app.b 127, DefaultDispatch 25, DefaultDispatch 20, hwuiTask0 10, DefaultDispatch 8, DefaultDispatch 3, shader-pool 3, DefaultDispatch 2
  first frame self: binder transaction 4, binder transaction 3, traversal 2, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 2, Compose:recompose 1, Compose:initializeView 1, binder transaction 0, dispatchApplyInsets 0, binder transaction 0, AndroidOwner:onLayout 0
C x@3: startup 2720 ms (TotalTime 2719); main thread: running 144, runnable 743, sleeping 1718, io 44 ms; all CPUs busy 97% of 2
  phases: bindApplication @310 +276 (cpu 36); activityStart @658 +455 (cpu 14); activityResume @1125 +963 (cpu 6); first doFrame @2099 +17 (cpu 4); end @2720
  main top-level by cpu: Choreographer#doFrame 63/711×4, bindApplication 36/276, clientTransactionExecuted 24/1433×3, ActivityThreadMain 4/23, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 2/68, ZygoteInit 1/1, MountEmulatedStorage 0/0, PostFork 0/0, perfetto_hprof init. 0/0, AndroidOwner:outOfFrameExecutor 0/0×2, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0, setCoreSettings 0/0
  main self wall: activityResume 954, binder transaction 422×78, postAndWait 331×2, Lock contention on ClassLinker classes lock (owner tid: #) 232, traversal 122×3, AndroidOwner:onMeasure 73×4, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 59, bindApplication 39, hintActivityLaunch 32, Compose:recompose 30×28, getAndroidPixels 24, TextStringSimpleNode::measure 22×22, activityStart 19, AndroidOwner:draw 16×3, performCreate:org.chyavorec.app.MainActivity 13, Lock contention on a monitor lock (owner tid: #) 12×2, LZ# decompress block 11×9, performStart:org.chyavorec.app.MainActivity 11, EmojiCompatInitializer 10, AssetManager::SetConfiguration 9×6, dispatchApplyInsets 8×2, MapImageFile 6
  threads (running ms): RenderThread 526, g.chyavorec.app 144, DefaultDispatch 25, DefaultDispatch 21, hwuiTask0 20, DefaultDispatch 18, binder:12262_3 6, DefaultDispatch 4, DefaultDispatch 4
  first frame self: binder transaction 3, binder transaction 3, binder transaction 2, traversal 2, binder transaction 1, binder transaction 1, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 1, Compose:initializeView 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0
## CZ. Totals (untraced cold starts; base = MAIN 638b8a33, x = candidate, h = MAIN + trace sections)
TOTALS base: n 14, TotalTime median 2834 ms (IQR 2596–3089), mean 2837, min 2265, max 3168; WaitTime median 2860; all: 2595 2823 3047 2524 2888 2596 3126 3168 2827 3077 3128 2840 2811 2265
TOTALS x: n 14, TotalTime median 2942 ms (IQR 2630–3052), mean 2918, min 2617, max 3471; WaitTime median 2973; all: 3471 3385 2715 2810 2983 2631 2621 3040 2952 2617 2931 2985 3086 2628
TOTALS h: n 14, TotalTime median 2874 ms (IQR 2664–3056), mean 2873, min 2348, max 3608; WaitTime median 2882; all: 2526 2534 2879 3608 2348 2708 2884 2870 3094 2738 3028 3044 2720 3243
traced cold starts, medians (ms; busy_pct — all CPUs) | n | total | startup | run | runnable | sleep | io | busy_pct | bind | bind_cpu | astart | astart_cpu | aresume | gap_resume_first | first_at | first | first_cpu | ready_at
---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
h | 6 | 2732 | 2733 | 165 | 830 | 1123 | 522 | 96 | 407 | 40 | 406 | 10 | 794 | 6 | 2336 | 16 | 4 | 2426
base | 3 | 3033 | 3033 | 134 | 642 | 1954 | 49 | 98 | 105 | 42 | 664 | 10 | 1408 | 6 | 2701 | 20 | 5 | -
x | 3 | 2719 | 2720 | 147 | 743 | 1718 | 99 | 97 | 276 | 36 | 133 | 9 | 1130 | 5 | 2099 | 16 | 4 | -
CRASH: FATAL 0; ANR 0; traces kept: 6
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['3961', '6232', '6931', '7296', '7564', '7825', '8086', '8358', '8649', '8911', '9197', '9470', '9727', '9995', '10259', '10537', '10815', '11788', '12042', '12262']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 55
   skipped-frames events=55 max=152 total=3005
== Davey: 112
   davey events=112 max=3651ms median=1044ms
== NativeLink: 20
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

