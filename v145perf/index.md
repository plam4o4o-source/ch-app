# Wave 27 perf: catalogue typing and cold start — NEW (2de2f7a1) against BASE = main (638b8a33), emulator A/B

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
- Run 2 result: TotalTime medians base → x: API 33 2605 → 2491 ms, API 36 2086 → 2226 ms (20 each; within the noise,
  permutation p 0.63 / 0.15); `main_fonts` 5 → 0. The deferral of the background work was dropped.
- Run 3 (parts `cs33`/`cs36x`, CS_R 20): NEW = wave27/perf 2de2f7a1, the final head (the deferred rows of run 1 + only
  the font warm-up through Compose for the start).

## Runs and parts

debug/w30-type (runs in runs.txt, latest 47566696687 @ be465a4). API 33 google_apis x86_64, -gpu swangle_indirect (software GPU) unless the part name ends in 36x (API 36). Per-part table: <part>/table.md; screen recordings as frames in <part>/frames/<name>/ and contact sheets in <part>/sheets/. The previous A/B: [../v143type/index.md](../v143type/index.md).

| part | status |
|---|---|
| cs33 | COMPLETE; part=cs33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| cs36x | COMPLETE; part=cs36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| wa33 | COMPLETE; part=wa33 target=google_apis api=33 gpu=swangle_indirect emulator-step=success |
| wa36x | COMPLETE; part=wa36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE)
1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h)
1.2.45 2de2f7a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW)
app.apk 4763366 bytes
app-base.apk 4763018 bytes
app-mid.apk 4764522 bytes
```

## cs33

```
part cs33; APK: 1.2.45 2de2f7a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763366 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15982 MB RAM
android 13 sdk 33; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 2de2f7a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763366 bytes
installed:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
host cpu:  INTEL(R) XEON(R) PLATINUM 8573C
## S0. NEW (org.chyavorec.app) and BASE (org.chyavorec.app.b) side by side; first launch to the catalogue, speed-profile
S x:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S x: catalogue after 3333 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~bCz4t8IGv06-mdL8b-7nzQ==/org.chyavorec.app-Xy68s4esz8xordsIo2rpGg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/ProxyHandler/ProxyHandler.apk| x86_64: [status=verify] [reason=prebuilt]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3527 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~j9UTtRLY4g4F6BJzZESYmA==/org.chyavorec.app.b-8Yi0y2oIijMTrYwKNxFnog==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /data/app/~~f17k4GXTeBX57qftqAk22A==/org.chyavorec.app.c-oX9Hcort7KPJgIHhFABLYg==/base.apk| x86_64: [status=verify] [reason=install]|
tabs: catalog [320 2274] home [99 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 33
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 2802 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~f17k4GXTeBX57qftqAk22A==/org.chyavorec.app.c-oX9Hcort7KPJgIHhFABLYg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline]| path: /system/priv-app/LiveWallpapersPicker/LiveWallpapersPicker.apk| x86_64: [status=verify] [reason=prebuilt]|
the starts: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE);1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h);1.2.45 2de2f7a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW);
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
C h@1: startup 2769 ms (TotalTime 2768); main thread: running 150, runnable 867, sleeping 1671, io 0 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 40 ms)
  phases: bindApplication @306 +118 (cpu 29); activityStart @424 +612 (cpu 13); activityResume @1112 +357 (cpu 4); first doFrame @1469 +118 (cpu 9); settings ready @1980; end @2769
  w30 (main): Application.super.onCreate @406 +0.0, AppDiagnostics.install @406 +0.5, AppContainer() @407 +2.0, watchReader @409 +0.0, launch setUpBackground @409 +3.3, installSplashScreen @525 +98.5, Activity.super.onCreate @624 +0.4, EdgeToEdge @1010 +0.0, onUiStart @1011 +18.9, setContent @1030 +0.2, AppPerf.attach @1030 +0.1, compose content @1488 +0.0, settings null @1488 +0.0, compose content @1980 +0.0, settings ready @1980 +0.0
  w30 (bg): bg setUpBackground @412 +63, bg warmDecor @1030 +94, bg warmFonts @1293 +8, bg warmData @1301 +199
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 75/1168×3, bindApplication 29/118, msg Handler (android.app.ActivityThread$H)  null: # 18/1045×4, msg Handler (android.os.Handler)  ad: # 3/3×2, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 2/2, ZygoteInit 2/3, ActivityThreadMain 1/14, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 1/27×2, PostFork 1/150, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/2×3, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0
  main self wall: binder transaction 837×71, traversal 597×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 363, FrameLayout 163, PostFork 150, activityResume 136, postAndWait 77, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 68, Compose:recompose 32×34, MapImageFile 29, Choreographer#doFrame 18×3, performCreate:org.chyavorec.app.MainActivity 15, AndroidOwner:draw 15×2, TextLayout:initLayout 11×28, TextStringSimpleNode::measure 9×22, AppImage:UpdateClassLoaders 8, Lock contention on ClassLinker classes lock (owner tid: #) 7, Compose:applyChanges 7×34, activityStart 6, createClassloaderNamespace 5×3, AndroidOwner:onLayout 5×2, Recomposer:recompose 5×2
  threads (running ms): RenderThread 828, chyavorec.app.c 150, RenderThread 46, DefaultDispatch 39, DefaultDispatch 24, Runtime worker  9, DefaultDispatch 8, DefaultDispatch 5, Runtime worker  4
  first frame self: relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 68, binder transaction 22, Compose:recompose 9, traversal 5, AndroidOwner:onLayout 4, Choreographer#doFrame 3, binder transaction 3, Compose:initializeView 2, dispatchApplyInsets 0, layout 0
C h@2: startup 2623 ms (TotalTime 2622); main thread: running 171, runnable 501, sleeping 1902, io 0 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 24 ms)
  phases: bindApplication @208 +195 (cpu 26); activityStart @403 +8 (cpu 7); activityResume @412 +317 (cpu 3); first doFrame @731 +138 (cpu 6); settings ready @1716; end @2623
  w30 (main): Application.super.onCreate @401 +0.0, AppDiagnostics.install @401 +0.3, AppContainer() @401 +0.9, watchReader @402 +0.0, launch setUpBackground @402 +0.4, installSplashScreen @407 +0.2, Activity.super.onCreate @407 +0.2, EdgeToEdge @409 +0.0, onUiStart @409 +0.9, setContent @410 +0.2, AppPerf.attach @411 +0.1, compose content @736 +0.0, settings null @736 +0.0, compose content @1716 +0.0, settings ready @1716 +0.0
  w30 (bg): bg setUpBackground @415 +3032, bg warmDecor @415 +26, bg warmFonts @427 +13, bg warmData @441 +18
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 85/1370×3, bindApplication 26/195, msg Handler (android.app.ActivityThread$H)  null: # 11/328×4, ActivityThreadMain 4/23, msg Handler (android.os.Handler)  ad: # 4/10×2, ZygoteInit 2/6, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 1/1×6, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 1/9×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/1×3, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 0/745
  main self wall: msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 745, traversal 723×2, binder transaction 316×71, activityResume 288, Compose:recompose 66×33, AndroidOwner:draw 48×2, LZ# decompress block 31, ID#w=#;h=#;src=AssetInputStream{s=null} 13, TextStringSimpleNode::measure 11×22, createClassloaderNamespace 11×3, msg Handler (android.os.Handler)  ad: # 10×2, AndroidOwner:onMeasure 9×4, /system_ext/framework/androidx.window.sidecar.jar 9, TextLayout:initLayout 9×28, Compose:applyChanges 7×21, ZygoteInit 6, bindApplication 4, ActivityThreadMain 4, postAndWait 3
  threads (running ms): RenderThread 860, chyavorec.app.c 171, DefaultDispatch 35, RenderThread 23, DefaultDispatch 15, DefaultDispatch 7, Runtime worker  6, DefaultDispatch 5, DefaultDispatch 3
  first frame self: binder transaction 107, binder transaction 23, traversal 3, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 2, Compose:initializeView 1, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, binder transaction 0
C h@3: startup 2721 ms (TotalTime 2721); main thread: running 147, runnable 544, sleeping 2018, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 23 ms)
  phases: bindApplication @108 +210 (cpu 37); activityStart @318 +24 (cpu 17); activityResume @343 +291 (cpu 4); first doFrame @638 +269 (cpu 7); settings ready @1644; end @2721
  w30 (main): Application.super.onCreate @314 +0.0, AppDiagnostics.install @314 +0.4, AppContainer() @314 +2.8, watchReader @317 +0.0, launch setUpBackground @317 +0.4, installSplashScreen @325 +4.0, Activity.super.onCreate @329 +3.1, EdgeToEdge @339 +0.0, onUiStart @340 +1.3, setContent @341 +0.1, AppPerf.attach @341 +0.4, compose content @646 +0.0, settings null @646 +0.0, compose content @1644 +0.0, settings ready @1644 +0.0
  w30 (bg): bg setUpBackground @354 +3492, bg warmDecor @363 +304, bg warmFonts @764 +78, bg warmData @843 +5
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 66/1342×2, bindApplication 37/210, msg Handler (android.app.ActivityThread$H)  null: # 21/320×4, msg Handler (android.os.Handler)  ad: # 2/9×2, ZygoteInit 2/4, ActivityThreadMain 1/4, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 1/1×2, PostFork 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/3×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 0/732, MountEmulatedStorage 0/0
  main self wall: traversal 978×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 732, binder transaction 444×71, activityResume 192, ResourcesManager#applyConfigurationToResources 65×3, AndroidOwner:draw 28×2, MapImageFile 22, Compose:recompose 21×21, TextLayout:initLayout 11×28, postAndWait 10, TextStringSimpleNode::measure 9×22, msg Handler (android.os.Handler)  ad: # 9×2, Lock contention on a monitor lock (owner tid: #) 6×2, makeApplication 6, msg Handler (android.app.ActivityThread$H)  null: # 5×4, Compose:applyChanges 5×21, Compose:initializeView 5, Fixup classes 4, createClassloaderNamespace 4×3, setSystemFontMap 4, AndroidOwner:onMeasure 4×4, bindApplication 4
  threads (running ms): RenderThread 945, chyavorec.app.c 147, RenderThread 40, DefaultDispatch 28, DefaultDispatch 13, DefaultDispatch 13, ConnectivityThr 9, shader-pool 8, DefaultDispatch 7
  first frame self: binder transaction 164, binder transaction 93, Compose:initializeView 5, traversal 2, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, binder transaction 1, Compose:recompose 1, binder transaction 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0
C h@4: startup 2507 ms (TotalTime 2507); main thread: running 198, runnable 600, sleeping 1673, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 24 ms)
  phases: bindApplication @103 +223 (cpu 54); activityStart @327 +178 (cpu 9); activityResume @511 +164 (cpu 5); first doFrame @677 +135 (cpu 13); settings ready @1533; end @2507
  w30 (main): Application.super.onCreate @311 +0.0, AppDiagnostics.install @311 +0.6, AppContainer() @311 +0.8, watchReader @312 +0.0, launch setUpBackground @312 +0.5, installSplashScreen @446 +35.5, Activity.super.onCreate @481 +0.4, EdgeToEdge @503 +0.0, onUiStart @503 +1.0, setContent @504 +0.2, AppPerf.attach @504 +0.1, compose content @696 +0.0, settings null @696 +0.0, compose content @1458 +0.0, settings ready @1533 +0.0
  w30 (bg): bg setUpBackground @372 +118, bg warmDecor @512 +62, bg warmFonts @602 +151, bg warmData @793 +367
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 85/1327×3, bindApplication 54/223, msg Handler (android.app.ActivityThread$H)  null: # 15/351×4, msg Handler (android.os.Handler)  ad: # 8/8×2, ZygoteInit 7/9, ActivityThreadMain 1/14, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/43×2, PostFork 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  null: # 0/3, MountEmulatedStorage 0/0
  main self wall: traversal 849×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 591, binder transaction 560×71, Compose:recompose 114×25, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 46, AndroidOwner:draw 34×2, /system_ext/framework/androidx.window.sidecar.jar 26, activityResume 19, AssetManager::SetApkAssets 16×2, makeApplication 15, TextLayout:initLayout 11×28, createClassloaderNamespace 11×3, TextStringSimpleNode::measure 10×22, ZygoteInit 9, LZ# decompress block 9×10, msg Handler (android.os.Handler)  ad: # 8×2, Choreographer#doFrame 7×3, animation 6×3, Compose:applyChanges 5×21, DexChecksumUpToDate(vdex) 5×3, Fixup classes 5, AppImage:UpdateCodeItemAndNterp 4
  threads (running ms): RenderThread 914, chyavorec.app.c 198, RenderThread 35, DefaultDispatch 27, DefaultDispatch 23, DefaultDispatch 17, DefaultDispatch 13, shader-pool 6, DefaultDispatch 4
  first frame self: binder transaction 56, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 46, binder transaction 14, traversal 10, Compose:recompose 6, Compose:initializeView 4, dispatchApplyInsets 0, AndroidOwner:onLayout 0, measure 0, AndroidOwner:onMeasure 0
C h@5: startup 3065 ms (TotalTime 3065); main thread: running 194, runnable 567, sleeping 2142, io 2 ms; all CPUs busy 99% of 2; font files opened on main 5 (their parent slices 170 ms)
  phases: bindApplication @315 +76 (cpu 44); activityStart @394 +21 (cpu 8); activityResume @568 +216 (cpu 4); first doFrame @785 +349 (cpu 7); settings ready @1773; end @3065
  w30 (main): Application.super.onCreate @383 +0.0, AppDiagnostics.install @383 +0.4, AppContainer() @383 +3.8, watchReader @387 +0.0, launch setUpBackground @387 +0.4, installSplashScreen @405 +0.3, Activity.super.onCreate @405 +0.2, EdgeToEdge @412 +0.0, onUiStart @412 +2.2, setContent @414 +0.1, AppPerf.attach @415 +0.1, compose content @793 +0.0, settings null @793 +0.0, compose content @1772 +0.0, settings ready @1773 +0.0
  w30 (bg): bg setUpBackground @388 +31, bg warmDecor @418 +3, bg warmFonts @421 +14, bg warmData @435 +10
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 99/1639×3, bindApplication 44/76, msg Handler (android.app.ActivityThread$H)  null: # 14/391×4, perfetto_hprof init. 3/4, msg Handler (android.os.Handler)  ad: # 2/2×2, ZygoteInit 2/31, ActivityThreadMain 1/46, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 1/6×2, PostFork 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  null: # 0/1, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/78×3
  main self wall: traversal 890×3, binder transaction 677×71, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 554, postAndWait 128×2, TextLayout:initLayout 106×58, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 78×3, activityResume 75, TextStringSimpleNode::measure 57×22, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 49, Compose:recompose 45×28, ZygoteInit 31, AndroidOwner:draw 14×3, AndroidOwner:onMeasure 12×4, Compose:applyChanges 11×28, createClassloaderNamespace 8×3, activityStart 8, LZ# decompress block 7×5, performCreate:org.chyavorec.app.MainActivity 6, msg Handler (android.app.ActivityThread$H)  null: # 4×4, w# AppContainer() 4, perfetto_hprof init. 4, Fixup imt 4
  threads (running ms): RenderThread 834, chyavorec.app.c 194, RenderThread 45, DefaultDispatch 28, DefaultDispatch 16, DefaultDispatch 6, Runtime worker  5, Runtime worker  5, RenderThread 4
  first frame self: binder transaction 264, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 49, binder transaction 25, traversal 9, Compose:initializeView 1, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, Choreographer#doFrame 0, AndroidOwner:onMeasure 0
C h@6: startup 2969 ms (TotalTime 2969); main thread: running 197, runnable 558, sleeping 2186, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 27 ms)
  phases: bindApplication @140 +430 (cpu 49); activityStart @570 +65 (cpu 11); activityResume @722 +52 (cpu 4); first doFrame @775 +76 (cpu 22); settings ready @1443; end @2969
  w30 (main): Application.super.onCreate @538 +0.0, AppDiagnostics.install @539 +0.9, AppContainer() @539 +0.8, watchReader @540 +0.0, launch setUpBackground @540 +15.6, installSplashScreen @624 +0.3, Activity.super.onCreate @624 +0.3, EdgeToEdge @628 +0.0, onUiStart @628 +4.2, setContent @632 +0.4, AppPerf.attach @632 +0.1, compose content @830 +0.0, settings null @830 +0.0, compose content @1443 +0.0, settings ready @1443 +0.0
  w30 (bg): bg setUpBackground @590 +3612, bg warmDecor @728 +468, bg warmFonts @830 +268, bg warmData @846 +292
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 93/1580×2, bindApplication 49/430, msg Handler (android.app.ActivityThread$H)  null: # 16/204×4, msg Handler (android.os.Handler)  ad: # 5/5×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$$Extern 3/6, ZygoteInit 2/2, ActivityThreadMain 1/8, PostFork 1/1, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/1×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/1×3, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0
  main self wall: traversal 1266×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 590, binder transaction 446×71, makeApplication 121, postAndWait 76, activityResume 48, Compose:initializeView 41, AndroidOwner:draw 31×2, Compose:recompose 24×21, w# launch setUpBackground 16, Theme::ApplyStyle 13×7, madvising /data/app/~~f#k#GXTeBX#qftqAk#A==/org.chyavorec.app.c-oX#Hcort#KPJgIHhFABLYg==/o 13×3, TextLayout:initLayout 13×28, TextStringSimpleNode::measure 11×22, AndroidOwner:onMeasure 10×4, LZ# decompress block 10×10, msg Handler (android.app.ActivityThread$H)  null: # 7×4, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$$Extern 6, Compose:applyChanges 5×21, msg Handler (android.os.Handler)  ad: # 5×2, AndroidOwner:onLayout 5×2, Fixup classes 5
  threads (running ms): RenderThread 1301, chyavorec.app.c 197, DefaultDispatch 44, DefaultDispatch 26, RenderThread 24, DefaultDispatch 7, DefaultDispatch 4, DefaultDispatch 3, shader-pool 3
  first frame self: Compose:initializeView 41, traversal 13, binder transaction 7, binder transaction 6, AndroidOwner:onLayout 3, measure 2, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, dispatchApplyInsets 0, binder transaction 0
C base@1: startup 2225 ms (TotalTime 2224); main thread: running 163, runnable 423, sleeping 1598, io 20 ms; all CPUs busy 99% of 2; font files opened on main 5 (their parent slices 25 ms)
  phases: bindApplication @323 +59 (cpu 35); activityStart @383 +12 (cpu 8); activityResume @396 +585 (cpu 3); first doFrame @1096 +103 (cpu 9); end @2225
  main top-level by cpu: Choreographer#doFrame 72/897×3, bindApplication 35/59, activityStart 8/12, ZygoteInit 5/7, activityResume 3/585, ActivityThreadMain 1/41, AndroidOwner:outOfFrameExecutor 1/31×2, perfetto_hprof init. 0/5, PostFork 0/0, MountEmulatedStorage 0/0, CreateThreadPool 0/0, EmojiCompat.EmojiCompatInitializer.run 0/0
  main self wall: binder transaction 446×71, activityResume 440, traversal 349×2, AndroidOwner:draw 59×2, Compose:recompose 37×28, postAndWait 26, Lock contention on a monitor lock (owner tid: #) 13×2, TextLayout:initLayout 11×28, LZ# decompress block 10×8, TextStringSimpleNode::measure 9×22, ZygoteInit 7, AndroidOwner:onLayout 6×2, Compose:applyChanges 5×21, perfetto_hprof init. 5, bindApplication 5, ID#w=#;h=#;src=AssetInputStream{s=null} 5, Open oat file /data/app/~~j#UTtRLY#g#F#BJzZESYmA==/org.chyavorec.app.b-#Yi#y#oIijMTrYwKNxF 4, ResourcesManager#applyConfigurationToResources 4×3, AndroidOwner:onMeasure 4×4, performCreate:org.chyavorec.app.MainActivity 3, makeApplication 3, createClassloaderNamespace 2×3
  threads (running ms): RenderThread 661, chyavorec.app.b 163, RenderThread 44, EmojiCompatInit 34, DefaultDispatch 27, DefaultDispatch 23, DefaultDispatch 16, DefaultDispatch 6, shader-pool 5
  first frame self: binder transaction 78, binder transaction 15, AndroidOwner:onLayout 4, Compose:initializeView 2, traversal 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onMeasure 0, Choreographer#doFrame 0
C x@1: startup 2334 ms (TotalTime 2333); main thread: running 136, runnable 526, sleeping 1620, io 4 ms; all CPUs busy 98% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @104 +126 (cpu 42); activityStart @230 +67 (cpu 8); activityResume @297 +15 (cpu 2); first doFrame @318 +280 (cpu 6); end @2334
  main top-level by cpu: Choreographer#doFrame 58/1245×3, bindApplication 42/126, activityStart 8/67, activityResume 2/15, ActivityThreadMain 2/10, ZygoteInit 1/10, AndroidOwner:outOfFrameExecutor 0/1×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, CreateThreadPool 0/0, EmojiCompat.EmojiCompatInitializer.run 0/0
  main self wall: traversal 495×2, binder transaction 394×71, Compose:recompose 94×26, Compose:applyChanges 62×21, activityResume 13, ResourcesManager#createBaseActivityResources 12, TextLayout:initLayout 11×28, ZygoteInit 10, LZ# decompress block 9×3, MapImageFile 8, bindApplication 8, AndroidOwner:draw 8×2, performCreate:org.chyavorec.app.MainActivity 5, Fixup classes 5, createClassloaderNamespace 5×3, makeApplication 4, postAndWait 4, AndroidOwner:onMeasure 3×4, TextStringSimpleNode::measure 3×22, ID#w=#;h=#;src=AssetInputStream{s=null} 3, AssetManager::SetApkAssets 3×2, /system_ext/framework/androidx.window.extensions.jar 2
  threads (running ms): RenderThread 865, g.chyavorec.app 136, RenderThread 23, DefaultDispatch 19, DefaultDispatch 16, DefaultDispatch 12, DefaultDispatch 7, Runtime worker  6, shader-pool 5
  first frame self: binder transaction 266, binder transaction 5, traversal 4, Compose:initializeView 2, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 2, Compose:recompose 1, dispatchApplyInsets 0, AndroidOwner:onLayout 0, Choreographer#doFrame 0, AndroidOwner:onMeasure 0
C base@2: startup 2969 ms (TotalTime 2968); main thread: running 163, runnable 372, sleeping 2408, io 0 ms; all CPUs busy 95% of 2; font files opened on main 5 (their parent slices 33 ms)
  phases: bindApplication @222 +131 (cpu 33); activityStart @353 +85 (cpu 15); activityResume @583 +73 (cpu 5); first doFrame @657 +22 (cpu 14); end @2969
  main top-level by cpu: Choreographer#doFrame 82/1213×3, bindApplication 33/131, activityStart 15/85, activityResume 5/73, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 3/9, ZygoteInit 2/2, ActivityThreadMain 1/113, AndroidOwner:outOfFrameExecutor 1/1×2, perfetto_hprof init. 0/1, PostFork 0/0, MountEmulatedStorage 0/0, CreateThreadPool 0/0
  main self wall: traversal 801×3, binder transaction 434×71, postAndWait 293×2, Compose:recompose 28×36, activityResume 26, /data/app/~~j#UTtRLY#g#F#BJzZESYmA==/org.chyavorec.app.b-#Yi#y#oIijMTrYwKNxFnog==/base.apk 21, TextStringSimpleNode::measure 21×22, MapImageFile 18, AssetManager::SetApkAssets 16×2, TextLayout:initLayout 11×58, createClassloaderNamespace 11×3, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 9, bindApplication 7, AndroidOwner:draw 6×3, Compose:applyChanges 6×36, Choreographer#doFrame 6×3, activityStart 5, Compose:initializeView 5, dispatchApplyInsets 4×2, AndroidOwner:onMeasure 4×4, performCreate:org.chyavorec.app.MainActivity 3, ID#w=#;h=#;src=AssetInputStream{s=null} 3
  threads (running ms): RenderThread 975, chyavorec.app.b 163, DefaultDispatch 30, RenderThread 29, DefaultDispatch 16, DefaultDispatch 11, DefaultDispatch 8, DefaultDispatch 7, binder:14158_2 5
  first frame self: traversal 6, binder transaction 6, Compose:initializeView 5, dispatchApplyInsets 4, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 1, AndroidOwner:onLayout 0, AndroidOwner:onMeasure 0, binder transaction 0, animation 0
C x@2: startup 2485 ms (TotalTime 2484); main thread: running 190, runnable 831, sleeping 1450, io 0 ms; all CPUs busy 96% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @909 +178 (cpu 37); activityStart @1086 +54 (cpu 7); activityResume @1158 +117 (cpu 3); first doFrame @1275 +117 (cpu 9); end @2485
  main top-level by cpu: Choreographer#doFrame 115/1266×3, bindApplication 37/178, activityStart 7/54, ActivityThreadMain 6/450, activityResume 3/117, ZygoteInit 2/123, perfetto_hprof init. 1/3, PostFork 1/46, AndroidOwner:outOfFrameExecutor 0/4×2, MountEmulatedStorage 0/0, CreateThreadPool 0/0, EmojiCompat.EmojiCompatInitializer.run 0/0
  main self wall: binder transaction 653×70, traversal 642×2, ZygoteInit 123, dispatchApplyInsets 121×2, activityResume 86, PostFork 46, Compose:recompose 31×32, draw 29, TextLayout:initLayout 19×28, Recomposer:recompose 19×2, makeApplication 18, MapImageFile 16, createClassloaderNamespace 11×3, AndroidOwner:onMeasure 10×4, ID#w=#;h=#;src=AssetInputStream{s=null} 10, TextStringSimpleNode::measure 10×22, Choreographer#doFrame 6×3, bindApplication 6, ActivityThreadMain 6, animation 5×3, Fixup classes 5, AndroidOwner:draw 4×2
  threads (running ms): RenderThread 511, g.chyavorec.app 190, RenderThread 26, ConnectivityThr 23, DefaultDispatch 17, DefaultDispatch 12, Runtime worker  10, DefaultDispatch 9, DefaultDispatch 7
  first frame self: dispatchApplyInsets 101, binder transaction 6, AndroidOwner:onMeasure 3, traversal 2, Compose:recompose 2, Compose:initializeView 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, AndroidOwner:onLayout 0, measure 0, binder transaction 0
C base@3: startup 2958 ms (TotalTime 2957); main thread: running 169, runnable 693, sleeping 2034, io 0 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 76 ms)
  phases: bindApplication @221 +672 (cpu 41); activityStart @892 +28 (cpu 13); activityResume @922 +155 (cpu 4); first doFrame @1088 +86 (cpu 6); end @2958
  main top-level by cpu: Choreographer#doFrame 96/1052×2, bindApplication 41/672, activityStart 13/28, activityResume 4/155, ZygoteInit 1/1, notifyContentCapture(START) for {org.chyavorec.app.b/org.chyavorec.app.MainActivity} 1/1, ActivityThreadMain 1/35, AndroidOwner:outOfFrameExecutor 0/1×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/2, CreateThreadPool 0/0
  main self wall: traversal 745×2, binder transaction 477×70, MapImageFile 169, Setup proxies 123, postAndWait 87, activityResume 79, TextStringSimpleNode::measure 63×22, ResourcesImpl#updateConfiguration 37×4, Compose:recompose 35×21, makeApplication 24, Compose:applyChanges 15×21, Lock contention on ClassLinker classes lock (owner tid: #) 11×4, Open oat file /system_ext/framework/oat/x#_#/androidx.window.extensions.odex 11, activityStart 8, TextLayout:initLayout 8×28, bindApplication 8, AndroidOwner:draw 7×2, layout 4×2, ProcessLifecycleInitializer 4×2, createClassloaderNamespace 4×3, AndroidOwner:onMeasure 4×4, ID#w=#;h=#;src=AssetInputStream{s=null} 4
  threads (running ms): RenderThread 996, chyavorec.app.b 169, RenderThread 31, DefaultDispatch 31, DefaultDispatch 20, DefaultDispatch 15, DefaultDispatch 12, DefaultDispatch 4, binder:14336_1 4
  first frame self: binder transaction 21, binder transaction 19, binder transaction 16, traversal 13, Lock contention on ClassLinker classes lock (owner tid: #) 11, binder transaction 3, Compose:initializeView 2, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, measure 0
C x@3: startup 3085 ms (TotalTime 3085); main thread: running 152, runnable 363, sleeping 2525, io 0 ms; all CPUs busy 97% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @125 +139 (cpu 46); activityStart @264 +283 (cpu 9); activityResume @769 +508 (cpu 4); first doFrame @1278 +142 (cpu 9); end @3085
  main top-level by cpu: Choreographer#doFrame 66/1574×2, bindApplication 46/139, activityStart 9/283, ActivityThreadMain 4/33, activityResume 4/508, ZygoteInit 2/2, PostFork 0/4, AndroidOwner:outOfFrameExecutor 0/0×2, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, CreateThreadPool 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: binder transaction 1264×68, traversal 1195×2, performCreate:org.chyavorec.app.MainActivity 64, activityResume 34, LZ# decompress block 30×10, Compose:recompose 28×21, AndroidOwner:draw 21×2, Fixup classes 12, postAndWait 12, AppImage:InternString 11, TextLayout:initLayout 10×28, Compose:applyChanges 8×21, bindApplication 5, Compose:initializeView 5, createClassloaderNamespace 5×3, PostFork 4, ActivityThreadMain 4, ResourcesImpl#updateConfiguration 4×4, DexChecksumUpToDate(vdex) 3×3, OpenDexFilesFromOat(/system_ext/framework/androidx.window.sidecar.jar) 3, AndroidOwner:onMeasure 3×4, makeApplication 3
  threads (running ms): RenderThread 850, g.chyavorec.app 152, EmojiCompatInit 57, RenderThread 43, DefaultDispatch 37, DefaultDispatch 14, RenderThread 3, perfetto_hprof_ 3, Jit thread pool 3
  first frame self: binder transaction 71, binder transaction 48, binder transaction 9, Compose:initializeView 5, binder transaction 4, traversal 2, Compose:recompose 1, relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Choreographer#scheduleVsyncLocked 0, Choreographer#doFrame 0
## CZ. Totals (untraced cold starts; base = MAIN 638b8a33, x = candidate, h = MAIN + trace sections)
TOTALS base: n 20, TotalTime median 2749 ms (IQR 2573–3000), mean 2777, min 2320, max 3210; WaitTime median 2761; all: 3007 2943 2424 2813 3071 3153 2978 3143 2790 2556 2446 2498 2863 2680 2320 2627 3210 2623 2708 2690
TOTALS x: n 20, TotalTime median 2640 ms (IQR 2469–2857), mean 2721, min 2370, max 3479; WaitTime median 2645; all: 2515 2415 2636 3148 2437 3052 3314 2454 2564 2630 2893 2602 2446 2688 2713 2662 2643 2370 2750 3479
TOTALS h: n 20, TotalTime median 2700 ms (IQR 2453–2920), mean 2682, min 2031, max 3169; WaitTime median 2712; all: 2655 2478 2898 2800 2418 2709 2422 2734 3136 3169 3008 2865 2928 2290 2473 2446 2988 2506 2692 2031
traced cold starts, medians (ms; busy_pct — all CPUs) | n | total | startup | run | runnable | sleep | io | busy_pct | bind | bind_cpu | astart | astart_cpu | aresume | gap_resume_first | first_at | first | first_cpu | ready_at | main_fonts
---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
h | 6 | 2744 | 2745 | 183 | 562 | 1960 | 0 | 98 | 202 | 40 | 45 | 10 | 253 | 1 | 753 | 137 | 8 | 1680 | 5
base | 3 | 2957 | 2958 | 163 | 423 | 2034 | 0 | 97 | 130 | 35 | 28 | 13 | 155 | 10 | 1088 | 86 | 10 | - | 5
x | 3 | 2484 | 2485 | 152 | 526 | 1620 | 0 | 97 | 139 | 42 | 67 | 8 | 117 | 2 | 1276 | 142 | 9 | - | 0
CRASH: FATAL 0; ANR 0; traces kept: 6
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4689', '7949', '8637', '8882', '9117', '9362', '9574', '9793', '10006', '10272', '10520', '10735', '10957', '11186', '11480', '11709', '11924', '12136', '12357', '12565', '12777', '12989', '13212', '14070', '14245', '14426']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 92
   skipped-frames events=92 max=100 total=4667
== Davey: 117
   davey events=117 max=2517ms median=1240ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## cs36x

```
part cs36x; APK: 1.2.45 2de2f7a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763366 bytes
base APK: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE) size 4763018 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.45 2de2f7a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW) size 4763366 bytes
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
S x: catalogue after 4128 ms
X compile org.chyavorec.app: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~TxnhwSGK7kZpRP7FHYai4Q==/org.chyavorec.app-T3P_Dgv2X3vQw26_ecYtHg==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~v4bvneddL9Xr3r6gmn_IgQ==/org.chyavorec.app.b-V2kLy34M-b2-KedTy015DA==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
S base:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S base: catalogue after 3865 ms
X compile org.chyavorec.app.b: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~v4bvneddL9Xr3r6gmn_IgQ==/org.chyavorec.app.b-V2kLy34M-b2-KedTy015DA==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]| path: /data/app/~~jxVZZdRJpdoBfCLYegdcxQ==/org.chyavorec.app.c-40Vy6epc01axCPUFk27F2w==/base.apk| x86_64: [status=verify] [reason=install] [primary-abi]|
tabs: catalog [320 2274] home [100 2274] news [760 2274] more [980 2274]
tab my [540 2274]
gestures: 6 flings up (540,1800 → 540,600 in 60 ms, 0.9 s apart), then 4 down; one shell script on the device
trace analysis: trace_processor_shell: /home/runner/.local/share/perfetto/prebuilts/trace_processor_shell-2434129a3af4dc9e
TRACE MODE perfetto; atrace categories: gfx view am dalvik input wm res binder_driver aidl sched; mapping app-mapping.txt; android 36
## S1. MAIN (org.chyavorec.app.c, variant m): first launch to the catalogue, speed-profile
S m:  versionCode=2000200 minSdk=26 targetSdk=37  versionName=1.2.45 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
S m: catalogue after 2970 ms
X compile org.chyavorec.app.c: profile broadcast result=1; compile: Success; dexopt:  path: /data/app/~~jxVZZdRJpdoBfCLYegdcxQ==/org.chyavorec.app.c-40Vy6epc01axCPUFk27F2w==/base.apk| x86_64: [status=speed-profile] [reason=cmdline] [primary-abi]|
the starts: 1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.b, throwaway key, versionCode 2000200 (BASE);1.2.45 638b8a3 prodRelease (minified), x86_64 added, applicationId org.chyavorec.app.c, throwaway key, versionCode 2000200 (MAIN + w30-start.patch, DEBUG ONLY: startup trace sections, variant h);1.2.45 2de2f7a prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key, versionCode 2000200 (NEW);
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
C h@1: startup 2698 ms (TotalTime 2697); main thread: running 143, runnable 903, sleeping 1618, io 0 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 28 ms)
  phases: bindApplication @263 +124 (cpu 28); activityStart @394 +489 (cpu 7); activityResume @884 +920 (cpu 4); first doFrame @1815 +20 (cpu 6); settings ready @1837; end @2698
  w30 (main): Application.super.onCreate @369 +0.0, AppDiagnostics.install @369 +9.4, AppContainer() @379 +0.5, watchReader @379 +0.0, launch setUpBackground @379 +0.3, installSplashScreen @443 +6.5, Activity.super.onCreate @636 +0.2, EdgeToEdge @773 +0.0, onUiStart @773 +108.8, setContent @882 +0.1, AppPerf.attach @882 +0.0, compose content @1822 +0.0, settings null @1822 +0.0, compose content @1837 +0.0, settings ready @1837 +0.0
  w30 (bg): bg setUpBackground @381 +504, bg warmDecor @885 +2, bg warmFonts @887 +8, bg warmData @1031 +96
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 80/882×3, bindApplication 28/124, msg Handler (android.app.ActivityThread$H)  null: # 13/1417×5, ZygoteInit 4/33, ActivityThreadMain 4/48, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/1×3, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0, msg Handler (android.os.Handler)  ad: # 0/0, setCoreSettings 0/0
  main self wall: activityResume 700, traversal 488×2, binder transaction 383×76, Lock contention on InternTable lock (owner tid: #) 187×7, postAndWait 168, CommonPool 105, Compose:applyChanges 66×21, performCreate:org.chyavorec.app.MainActivity 47, Compose:recompose 35×21, ZygoteInit 33, LZ# decompress block 31×9, draw-VRI[MainActivity] 28, TextStringSimpleNode::measure 24×22, getAndroidPixels 22, makeApplication 21, ActivityThreadMain 20, w# onUiStart 18, performResume:org.chyavorec.app.MainActivity 14, bindApplication 13, AndroidOwner:draw 13×2, Fixup classes 10, /data/app/~~jxVZZdRJpdoBfCLYegdcxQ==/org.chyavorec.app.c-#Vy#epc#axCPUFk#F#w==/base.apk 10
  threads (running ms): RenderThread 649, chyavorec.app.c 143, DefaultDispatch 15, DefaultDispatch 13, hwuiTask0 9, DefaultDispatch 9, shader-pool 6, binder:12700_2 4, DefaultDispatch 4
  first frame self: binder transaction 6, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 5, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 4, binder transaction 2, traversal 1, Compose:initializeView 1, Compose:recompose 0, dispatchApplyInsets 0, binder transaction 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C h@2: startup 2676 ms (TotalTime 2676); main thread: running 103, runnable 892, sleeping 842, io 800 ms; all CPUs busy 95% of 2; font files opened on main 5 (their parent slices 7 ms)
  phases: bindApplication @365 +1127 (cpu 22); activityStart @1507 +35 (cpu 9); activityResume @1554 +616 (cpu 9); first doFrame @2182 +39 (cpu 3); settings ready @2222; end @2676
  w30 (main): Application.super.onCreate @1480 +0.0, AppDiagnostics.install @1480 +0.3, AppContainer() @1481 +0.7, watchReader @1481 +0.0, launch setUpBackground @1481 +0.3, installSplashScreen @1521 +0.3, Activity.super.onCreate @1521 +0.1, EdgeToEdge @1525 +0.0, onUiStart @1526 +3.9, setContent @1530 +0.1, AppPerf.attach @1530 +0.0, compose content @2184 +0.0, settings null @2184 +0.0, compose content @2222 +0.0, settings ready @2222 +0.0
  w30 (bg): bg setUpBackground @1495 +3292, bg warmDecor @1596 +201, bg warmFonts @1642 +164, bg warmData @1806 +69
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 34/559×4, bindApplication 22/1127, msg Handler (android.app.ActivityThread$H)  null: # 20/669×5, PostFork 2/9, msg Handler (android.os.Handler)  ad: # 2/164×2, ZygoteInit 1/38, ActivityThreadMain 1/32, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 1/2×6, MountEmulatedStorage 0/1, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3
  main self wall: EmojiCompatInitializer 792, activityResume 599, binder transaction 490×79, msg Handler (android.os.Handler)  ad: # 164×2, traversal 75×2, ZygoteInit 38, bindApplication 20, activityStart 19, ViewRootImpl#setFrameRate #.# compatibility # 19, AssetManager::SetConfiguration 18×6, ActivityThreadMain 16, makeApplication 12, Compose:recompose 11×21, LZ# decompress block 9×9, PostFork 9, performResume:org.chyavorec.app.MainActivity 7, TextStringSimpleNode::measure 6×22, PlatformInitializer 5, Lock contention on a monitor lock (owner tid: #) 5×2, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 5, /data/app/~~jxVZZdRJpdoBfCLYegdcxQ==/org.chyavorec.app.c-#Vy#epc#axCPUFk#F#w==/base.apk 5, madvising /data/app/~~jxVZZdRJpdoBfCLYegdcxQ==/org.chyavorec.app.c-#Vy#epc#axCPUFk#F#w==/o 5
  threads (running ms): RenderThread 221, chyavorec.app.c 103, hwuiTask1 33, DefaultDispatch 30, DefaultDispatch 25, DefaultDispatch 24, DefaultDispatch 6, DefaultDispatch 4, shader-pool 3
  first frame self: ViewRootImpl#setFrameRate #.# compatibility # 19, binder transaction 8, binder transaction 5, traversal 4, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:initializeView 1, Compose:recompose 0, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0, binder transaction 0, dispatchApplyInsets 0
C h@3: startup 2536 ms (TotalTime 2535); main thread: running 147, runnable 487, sleeping 1835, io 23 ms; all CPUs busy 96% of 2; font files opened on main 5 (their parent slices 127 ms)
  phases: bindApplication @170 +161 (cpu 22); activityStart @382 +68 (cpu 6); activityResume @454 +1691 (cpu 3); first doFrame @2146 +13 (cpu 3); settings ready @2163; end @2536
  w30 (main): Application.super.onCreate @313 +0.0, AppDiagnostics.install @313 +0.3, AppContainer() @313 +0.6, watchReader @314 +0.0, launch setUpBackground @314 +15.0, installSplashScreen @443 +0.3, Activity.super.onCreate @444 +0.2, EdgeToEdge @448 +0.0, onUiStart @448 +0.8, setContent @449 +0.1, AppPerf.attach @449 +0.0, compose content @2149 +0.0, settings null @2149 +0.0, compose content @2163 +0.0, settings ready @2163 +0.0
  w30 (bg): bg setUpBackground @341 +3219, bg warmDecor @450 +72, bg warmFonts @450 +13, bg warmData @463 +301
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 89/391×4, bindApplication 22/161, msg Handler (android.app.ActivityThread$H)  null: # 11/1813×5, ZygoteInit 4/6, ActivityThreadMain 4/89, msg Handler (android.os.Handler)  ad: # 2/3×2, msg Handler (android.os.Handler)  DispatchedContinuation[Dispatchers.Main.immediate, Conti 0/0×4, PostFork 0/0, MountEmulatedStorage 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/2×2, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3
  main self wall: activityResume 1672, binder transaction 211×77, TextStringSimpleNode::measure 106×70, traversal 82×3, Compose:recompose 55×47, ActivityThreadMain 40, activityStart 35, getAndroidPixels 33, Compose:applyChanges 30×47, makeApplication 23, AndroidOwner:measureAndLayout 18×2, w# launch setUpBackground 15, bindApplication 12, AssetManager::OpenXmlAsset(res/Br.xml) 12×3, AndroidOwner:draw 11×3, Setup proxies 9, ResourcesManager#createBaseActivityResources 7, TextAnnotatedStringNode:measure 6×7, msg Handler (android.app.ActivityThread$H)  null: # 6×5, Decoding #x# bitmap 6, ZygoteInit 6, LZ# decompress block 5×9
  threads (running ms): RenderThread 490, chyavorec.app.c 147, hwuiTask1 30, DefaultDispatch 29, DefaultDispatch 20, DefaultDispatch 10, DefaultDispatch 7, DefaultDispatch 6, Profile Saver 5
  first frame self: traversal 7, binder transaction 2, Compose:initializeView 1, binder transaction 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, dispatchApplyInsets 0, binder transaction 0, binder transaction 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C h@4: startup 2752 ms (TotalTime 2751); main thread: running 164, runnable 855, sleeping 1612, io 15 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 13 ms)
  phases: bindApplication @284 +645 (cpu 31); activityStart @964 +125 (cpu 13); activityResume @1089 +1273 (cpu 6); first doFrame @2367 +12 (cpu 6); settings ready @2392; end @2752
  w30 (main): Application.super.onCreate @902 +0.0, AppDiagnostics.install @902 +0.3, AppContainer() @903 +0.7, watchReader @903 +0.0, launch setUpBackground @903 +5.6, installSplashScreen @1025 +8.9, Activity.super.onCreate @1034 +0.1, EdgeToEdge @1083 +0.0, onUiStart @1083 +5.4, setContent @1088 +0.1, AppPerf.attach @1089 +0.0, compose content @2372 +0.0, settings null @2372 +0.0, compose content @2391 +0.0, settings ready @2392 +0.0
  w30 (bg): bg setUpBackground @909 +3268, bg warmDecor @1166 +7, bg warmFonts @1173 +591, bg warmData @1379 +230
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 87/378×4, bindApplication 31/645, msg Handler (android.app.ActivityThread$H)  null: # 21/1431×5, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 3/4×2, msg Handler (android.os.Handler)  ad: # 1/1×2, ZygoteInit 1/1, ActivityThreadMain 1/133, PostFork 0/1, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/8×3, setCoreSettings 0/0
  main self wall: activityResume 1264, binder transaction 432×77, LoadedArsc::Load 162×3, LZ# decompress block 129×9, postAndWait 105×2, traversal 73×3, Compose:onRemembered 62×20, ActivityThreadMain 56, Compose:recompose 30×28, performCreate:org.chyavorec.app.MainActivity 29, activityStart 27, makeApplication 23, AndroidOwner:draw 23×3, createClassloaderNamespace 21, AssetManager::SetConfiguration 18×6, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 14, Lock contention on InternTable lock (owner tid: #) 12, TextStringSimpleNode::measure 10×22, bindApplication 10, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 8×3, Compose:applyChanges 7×28, Theme::ApplyStyle 6×7
  threads (running ms): RenderThread 479, chyavorec.app.c 164, hwuiTask0 56, DefaultDispatch 28, DefaultDispatch 16, DefaultDispatch 12, shader-pool 6, DefaultDispatch 6, binder:13055_3 4
  first frame self: binder transaction 4, traversal 4, Compose:initializeView 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 1, dispatchApplyInsets 0, binder transaction 0, binder transaction 0, Compose:applyChanges 0, binder transaction 0
C h@5: startup 3078 ms (TotalTime 3078); main thread: running 147, runnable 427, sleeping 2242, io 5 ms; all CPUs busy 96% of 2; font files opened on main 5 (their parent slices 94 ms)
  phases: bindApplication @650 +69 (cpu 42); activityStart @744 +19 (cpu 5); activityResume @764 +2003 (cpu 3); first doFrame @2773 +17 (cpu 4); settings ready @2792; end @3078
  w30 (main): Application.super.onCreate @709 +0.0, AppDiagnostics.install @709 +0.3, AppContainer() @710 +0.5, watchReader @710 +0.0, launch setUpBackground @710 +0.3, installSplashScreen @751 +1.6, Activity.super.onCreate @752 +0.1, EdgeToEdge @760 +0.0, onUiStart @760 +0.5, setContent @761 +0.1, AppPerf.attach @761 +0.0, compose content @2776 +0.0, settings null @2776 +0.0, compose content @2792 +0.0, settings ready @2792 +0.0
  w30 (bg): bg setUpBackground @713 +13, bg warmDecor @761 +10, bg warmFonts @772 +414, bg warmData @1183 +385
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 74/302×3, bindApplication 42/69, msg Handler (android.app.ActivityThread$H)  null: # 9/2029×5, ActivityThreadMain 5/336, perfetto_hprof init. 2/2, ZygoteInit 1/30, PostFork 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  f#: # 0/0×2, MountEmulatedStorage 0/0, msg Handler (android.os.Handler)  ad: # 0/156×2, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/0×3, setCoreSettings 0/0
  main self wall: activityResume 1839, binder transaction 417×73, msg Handler (android.os.Handler)  ad: # 156×2, ActivityThreadMain 124, traversal 77×2, Compose:applyChanges 57×21, TextStringSimpleNode::measure 33×22, Compose:recompose 30×21, ZygoteInit 30, AndroidOwner:onMeasure 29×4, AssetManager::OpenNonAssetFd(res/X#.ttf) 16, Constructing StaticLayout 11×24, AssetManager::OpenNonAssetFd(res/EG.ttf) 11, LZ# decompress block 10×9, AIDL::cpp::IServiceManager::checkService#::cppServer 8×9, Fixup classes 7, Lock contention on a monitor lock (owner tid: #) 7×2, getAndroidPixels 7, madvising /data/app/~~jxVZZdRJpdoBfCLYegdcxQ==/org.chyavorec.app.c-#Vy#epc#axCPUFk#F#w==/b 6×2, performCreate:org.chyavorec.app.MainActivity 4, makeApplication 3, AndroidOwner:draw 3×2
  threads (running ms): RenderThread 528, chyavorec.app.c 147, hwuiTask1 23, DefaultDispatch 18, DefaultDispatch 17, DefaultDispatch 11, DefaultDispatch 11, shader-pool 6, DefaultDispatch 5
  first frame self: binder transaction 4, binder transaction 3, binder transaction 2, Compose:initializeView 1, traversal 1, binder transaction 1, binder transaction 1, AndroidOwner:onLayout 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0
C h@6: startup 2457 ms (TotalTime 2457); main thread: running 148, runnable 419, sleeping 1644, io 200 ms; all CPUs busy 95% of 2; font files opened on main 5 (their parent slices 238 ms)
  phases: bindApplication @297 +60 (cpu 40); activityStart @362 +90 (cpu 17); activityResume @463 +1394 (cpu 4); first doFrame @1857 +9 (cpu 4); settings ready @1921; end @2457
  w30 (main): Application.super.onCreate @350 +0.0, AppDiagnostics.install @350 +0.3, AppContainer() @350 +0.6, watchReader @351 +0.0, launch setUpBackground @351 +3.3, installSplashScreen @395 +3.4, Activity.super.onCreate @399 +0.1, EdgeToEdge @440 +0.0, onUiStart @440 +3.2, setContent @443 +0.1, AppPerf.attach @443 +0.0, compose content @1860 +0.0, settings null @1860 +0.0, compose content @1921 +0.0, settings ready @1921 +0.0
  w30 (bg): bg setUpBackground @361 +3850, bg warmDecor @441 +712, bg warmFonts @443 +599, bg warmData @1043 +329
  main top-level by cpu: msg Handler (android.view.Choreographer$FrameHandler)  android.view.Choreographer$FrameDis 61/554×2, bindApplication 40/60, msg Handler (android.app.ActivityThread$H)  null: # 25/1500×5, ActivityThreadMain 4/16, ZygoteInit 1/1, PostFork 0/1, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 0/22×3, msg Handler (android.os.Handler)  ad: # 0/0, setCoreSettings 0/0, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 0/32
  main self wall: activityResume 1357, Constructing StaticLayout 223×24, binder transaction 126×77, traversal 108×2, postAndWait 75, AndroidOwner:draw 59×2, Compose:recompose 36×21, performCreate:org.chyavorec.app.MainActivity 36, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  android.view.ViewRootImpl$#: # 32, msg Handler (android.view.ViewRootImpl$ViewRootHandler)  au#: # 22×3, TextStringSimpleNode::measure 14×22, LZ# decompress block 10×9, getAndroidPixels 9, ActivityThreadMain 5, AndroidOwner:onLayout 5×2, bindApplication 5, activityStart 4, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 4, Compose:applyChanges 3×21, AppImage:UpdateCodeItemAndNterp 3, w# launch setUpBackground 3, LoadApkAssets(/data/resource-cache/product@overlay@NavigationBarModeGestural@NavigationBar 3
  threads (running ms): RenderThread 366, chyavorec.app.c 148, hwuiTask0 24, DefaultDispatch 23, DefaultDispatch 13, DefaultDispatch 6, DefaultDispatch 6, DefaultDispatch 4, shader-pool 3
  first frame self: binder transaction 3, Compose:initializeView 1, binder transaction 1, traversal 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Choreographer#doFrame 1, Compose:recompose 0, binder transaction 0, binder transaction 0, dispatchApplyInsets 0
C base@1: startup 2870 ms (TotalTime 2869); main thread: running 171, runnable 1535, sleeping 830, io 310 ms; all CPUs busy 97% of 2; font files opened on main 5 (their parent slices 14 ms)
  phases: bindApplication @254 +1126 (cpu 29); activityStart @1433 +411 (cpu 19); activityResume @1846 +572 (cpu 4); first doFrame @2431 +148 (cpu 7); end @2870
  main top-level by cpu: Choreographer#doFrame 97/859×4, bindApplication 29/1126, clientTransactionExecuted 24/986×3, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 4/26, PostFork 3/3, ZygoteInit 1/33, ActivityThreadMain 1/33, AndroidOwner:outOfFrameExecutor 0/1×2, MountEmulatedStorage 0/0, perfetto_hprof init. 0/0, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 553, binder transaction 545×81, postAndWait 446×2, AssetManager::OpenXmlAsset(res/Br.xml) 334×3, ResourcesManager#createBaseActivityResources 157, Fixup classes 130, bindApplication 126, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 120, Compose:applyChanges 114×46, Open oat file /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b#-KedTy#DA 77, madvising /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b#-KedTy#DA==/o 69, traversal 61×3, LZ# decompress block 57×9, setSystemFontMap 47, ZygoteInit 33, AndroidOwner:draw 32×3, madvising /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b#-KedTy#DA==/b 19×2, Compose:recompose 18×46, AssetManager::OpenXmlAsset(res/interpolator/fast_out_linear_in.xml) 15, TextStringSimpleNode::measure 13×66, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 13, setupGpuLayers 12
  threads (running ms): RenderThread 338, chyavorec.app.b 171, DefaultDispatch 20, DefaultDispatch 19, hwuiTask0 4, DefaultDispatch 4, DefaultDispatch 4, DefaultDispatch 4, DefaultDispatch 3
  first frame self: VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 120, binder transaction 9, traversal 7, binder transaction 7, Compose:initializeView 4, binder transaction 1, ViewRootImpl#setFrameRate #.# compatibility # 1, Compose:recompose 0, dispatchApplyInsets 0, AndroidOwner:onLayout 0
C x@1: startup 2683 ms (TotalTime 2682); main thread: running 131, runnable 598, sleeping 1568, io 366 ms; all CPUs busy 99% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @277 +451 (cpu 45); activityStart @935 +111 (cpu 6); activityResume @1047 +1146 (cpu 4); first doFrame @2193 +12 (cpu 3); end @2683
  main top-level by cpu: Choreographer#doFrame 60/802×4, bindApplication 45/451, clientTransactionExecuted 10/1259×3, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/142, ZygoteInit 1/1, ActivityThreadMain 1/218, AndroidOwner:outOfFrameExecutor 0/6×2, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0, setCoreSettings 0/0
  main self wall: activityResume 868, binder transaction 495×80, LZ# decompress block 383×9, Lock contention on ClassLinker classes lock (owner tid: #) 232, traversal 170×3, Compose:recompose 138×36, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 96, getAndroidPixels 42, Lock contention on thread list lock (owner tid: #) 20, performCreate:org.chyavorec.app.MainActivity 12, Constructing StaticLayout 11×54, Compose:applyChanges 11×36, madvising /data/app/~~TxnhwSGK#kZpRP#FHYai#Q==/org.chyavorec.app-T#P_Dgv#X#vQw#_ecYtHg==/b 11×2, bindApplication 10, postAndWait 10, madvising /data/app/~~TxnhwSGK#kZpRP#FHYai#Q==/org.chyavorec.app-T#P_Dgv#X#vQw#_ecYtHg==/o 9, AndroidOwner:onMeasure 7×4, activityStart 7, Choreographer#doFrame 7×6, AndroidOwner:draw 6×2, Open oat file /data/app/~~TxnhwSGK#kZpRP#FHYai#Q==/org.chyavorec.app-T#P_Dgv#X#vQw#_ecYtHg 6, TextLayout:initLayout 5×58
  threads (running ms): RenderThread 197, g.chyavorec.app 131, DefaultDispatch 37, hwuiTask0 24, DefaultDispatch 22, DefaultDispatch 12, DefaultDispatch 7, DefaultDispatch 7, DefaultDispatch 4
  first frame self: Compose:initializeView 3, binder transaction 2, traversal 2, binder transaction 2, Lxv#; 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, binder transaction 0, binder transaction 0, dispatchApplyInsets 0
C base@2: startup 2906 ms (TotalTime 2905); main thread: running 169, runnable 991, sleeping 693, io 673 ms; all CPUs busy 98% of 2; font files opened on main 5 (their parent slices 29 ms)
  phases: bindApplication @563 +1217 (cpu 41); activityStart @1791 +235 (cpu 11); activityResume @2079 +368 (cpu 3); first doFrame @2447 +12 (cpu 4); end @2906
  main top-level by cpu: Choreographer#doFrame 91/960×3, bindApplication 41/1217, clientTransactionExecuted 15/656×3, MountEmulatedStorage 3/3, ZygoteInit 1/5, ActivityThreadMain 1/20, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/11, PostFork 0/0, AndroidOwner:outOfFrameExecutor 0/1×2, perfetto_hprof init. 0/0, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: LZ# decompress block 910×9, binder transaction 372×77, activityResume 357, Compose:onPositionedCallbacks 196×3, bindApplication 111, activityStart 65, traversal 53×3, Compose:recompose 36×46, madvising /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b#-KedTy#DA==/b 26×2, Constructing StaticLayout 25×84, TextStringSimpleNode::measure 24×66, AssetManager::GetResourceLocales 19×4, AndroidOwner:measureAndLayout 18×2, performCreate:org.chyavorec.app.MainActivity 15, /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b#-KedTy#DA==/base.apk 14, postAndWait 13, AndroidOwner:draw 12×2, VdexFile::OpenAtAddress /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b 11, makeApplication 11, PlatformInitializer 10, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 9, madvising /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b#-KedTy#DA==/o 7
  threads (running ms): RenderThread 271, chyavorec.app.b 169, DefaultDispatch 23, DefaultDispatch 21, hwuiTask0 13, DefaultDispatch 13, DefaultDispatch 11, DefaultDispatch 10, shader-pool 8
  first frame self: binder transaction 3, binder transaction 3, binder transaction 1, traversal 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:initializeView 1, Choreographer#doFrame 1, Compose:recompose 0, binder transaction 0, dispatchApplyInsets 0
C x@2: startup 2829 ms (TotalTime 2829); main thread: running 128, runnable 457, sleeping 2214, io 0 ms; all CPUs busy 98% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @193 +122 (cpu 32); activityStart @336 +25 (cpu 6); activityResume @363 +1721 (cpu 4); first doFrame @2086 +29 (cpu 4); end @2829
  main top-level by cpu: Choreographer#doFrame 64/724×4, bindApplication 32/122, clientTransactionExecuted 11/1749×3, ActivityThreadMain 4/145, ZygoteInit 1/2, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/5, MountEmulatedStorage 1/1, PostFork 0/1, AndroidOwner:outOfFrameExecutor 0/74×2, perfetto_hprof init. 0/0, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 1713, postAndWait 242×2, binder transaction 201×78, traversal 190×3, Compose:recompose 117×36, ActivityThreadMain 92, Compose:onRemembered 64×20, AndroidOwner:draw 28×3, LZ# decompress block 26×9, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 19, layout 11×2, Fixup imt 9, ResourcesManager#applyConfigurationToResources 8×3, Compose:applyChanges 7×36, AssetManager::SetConfiguration 6×6, Constructing StaticLayout 6×52, makeApplication 6, TextAnnotatedStringNode:measure 5×7, Decoding #x# bitmap 5, VerifyClassLoaderContextMatch 5, /data/app/~~TxnhwSGK#kZpRP#FHYai#Q==/org.chyavorec.app-T#P_Dgv#X#vQw#_ecYtHg==/base.apk 4, AndroidOwner:measureAndLayout 4×2
  threads (running ms): RenderThread 782, g.chyavorec.app 128, hwuiTask0 60, DefaultDispatch 30, DefaultDispatch 20, DefaultDispatch 17, DefaultDispatch 6, ConnectivityThr 4, shader-pool 3
  first frame self: VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 19, traversal 3, Compose:initializeView 2, binder transaction 2, binder transaction 1, binder transaction 0, binder transaction 0, Compose:recompose 0, dispatchApplyInsets 0, binder transaction 0
C base@3: startup 3260 ms (TotalTime 3260); main thread: running 153, runnable 660, sleeping 2311, io 0 ms; all CPUs busy 99% of 2; font files opened on main 5 (their parent slices 36 ms)
  phases: bindApplication @309 +227 (cpu 35); activityStart @540 +29 (cpu 6); activityResume @569 +1714 (cpu 3); first doFrame @2284 +129 (cpu 11); end @3260
  main top-level by cpu: Choreographer#doFrame 93/870×3, bindApplication 35/227, clientTransactionExecuted 10/1744×3, ZygoteInit 1/69, ActivityThreadMain 1/55, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/4, PostFork 0/0, perfetto_hprof init. 0/0, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/2×2, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 1698, postAndWait 459×2, binder transaction 263×80, ZygoteInit 69, traversal 64×3, Choreographer#doFrame 57×6, Compose:recompose 47×28, AndroidOwner:draw 38×3, bindApplication 31, LZ# decompress block 31×9, TextStringSimpleNode::measure 28×22, AssetManager::OpenXmlAsset(res/Br.xml) 17×3, Constructing StaticLayout 14×54, Compose:applyChanges 13×28, Adding image space 12, getAndroidPixels 12, Compose:initializeView 11, AndroidOwner:onLayout 9×2, Fixup classes 8, Lock contention on thread list lock (owner tid: #) 7, /data/app/~~v#bvneddL#Xr#r#gmn_IgQ==/org.chyavorec.app.b-V#kLy#M-b#-KedTy#DA==/base.apk 6, AssetManager::SetConfiguration 6×6
  threads (running ms): RenderThread 718, chyavorec.app.b 153, hwuiTask0 19, DefaultDispatch 18, DefaultDispatch 17, DefaultDispatch 9, binder:13860_2 5, binder:13860_5 4, shader-pool 3
  first frame self: Choreographer#doFrame 56, binder transaction 29, binder transaction 16, Compose:initializeView 11, traversal 10, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 3, Compose:recompose 2, layout 1, dispatchApplyInsets 0, ViewRootImpl#setFrameRate #.# compatibility # 0
C x@3: startup 3068 ms (TotalTime 3068); main thread: running 141, runnable 449, sleeping 2438, io 0 ms; all CPUs busy 98% of 2; font files opened on main 0 (their parent slices 0 ms)
  phases: bindApplication @89 +200 (cpu 29); activityStart @305 +89 (cpu 14); activityResume @394 +2281 (cpu 5); first doFrame @2680 +11 (cpu 3); end @3068
  main top-level by cpu: Choreographer#doFrame 64/379×4, bindApplication 29/200, clientTransactionExecuted 19/2370×2, ActivityThreadMain 4/26, ZygoteInit 1/2, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 1/14, PostFork 0/0, MountEmulatedStorage 0/0, AndroidOwner:outOfFrameExecutor 0/1×2, perfetto_hprof init. 0/0, setCoreSettings 0/0, bool art::jit::JitMemoryRegion::Initialize(size_t, size_t, bool, bool, std::string *) 0/0
  main self wall: activityResume 2262, binder transaction 175×76, Compose:recompose 111×36, traversal 86×3, postAndWait 69×2, LZ# decompress block 54×9, AppImage:Updating 35, activityStart 35, Adding image space 20, TextStringSimpleNode::measure 10×22, AndroidOwner:onMeasure 10×4, TextAnnotatedStringNode:measure 9×7, getAndroidPixels 9, performCreate:org.chyavorec.app.MainActivity 9, AndroidOwner:measureAndLayout 8×2, Setup proxies 8, broadcastReceiveComp: android.intent.action.BOOT_COMPLETED 7, AndroidOwner:draw 7×3, Open oat file /data/app/~~TxnhwSGK#kZpRP#FHYai#Q==/org.chyavorec.app-T#P_Dgv#X#vQw#_ecYtHg 7, bindApplication 6, performResume:org.chyavorec.app.MainActivity 6, Compose:applyChanges 4×36
  threads (running ms): RenderThread 589, g.chyavorec.app 141, hwuiTask0 83, DefaultDispatch 38, DefaultDispatch 34, shader-pool 4, DefaultDispatch 3, DefaultDispatch 3, DefaultDispatch 3
  first frame self: binder transaction 5, ViewRootImpl#setFrameRate #.# compatibility # 1, traversal 1, Compose:initializeView 1, VRI[MainActivity]-relayoutWindow#first=true/resize=true/vis=false/params=true/force=false 1, Compose:recompose 0, AIDL::cpp::IDisplayEventConnection::requestNextVsync::cppClient 0, dispatchApplyInsets 0, binder transaction 0, binder transaction 0
## CZ. Totals (untraced cold starts; base = MAIN 638b8a33, x = candidate, h = MAIN + trace sections)
TOTALS base: n 20, TotalTime median 2646 ms (IQR 2358–2801), mean 2598, min 2185, max 3170; WaitTime median 2656; all: 2642 2735 2800 2381 2450 2263 3170 2860 2651 2339 2350 2224 2815 2450 2532 2768 2801 2818 2734 2185
TOTALS x: n 20, TotalTime median 2774 ms (IQR 2416–3043), mean 2753, min 2260, max 3326; WaitTime median 2866; all: 2871 2594 2403 3060 2260 2972 3119 2325 3326 2537 2678 2454 2339 2294 2880 2992 2642 3111 3222 2982
TOTALS h: n 20, TotalTime median 2963 ms (IQR 2590–3081), mean 2826, min 2080, max 3490; WaitTime median 2982; all: 3164 2372 2429 2651 2964 3040 2962 2080 2789 2577 3006 2994 2986 3131 2355 3490 3171 3095 2631 2628
traced cold starts, medians (ms; busy_pct — all CPUs) | n | total | startup | run | runnable | sleep | io | busy_pct | bind | bind_cpu | astart | astart_cpu | aresume | gap_resume_first | first_at | first | first_cpu | ready_at | main_fonts
---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
h | 6 | 2686 | 2687 | 147 | 671 | 1631 | 19 | 96 | 142 | 30 | 79 | 8 | 1333 | 5 | 2164 | 15 | 4 | 2193 | 5
base | 3 | 2905 | 2906 | 169 | 991 | 830 | 310 | 98 | 1126 | 35 | 235 | 11 | 572 | 1 | 2431 | 129 | 7 | - | 5
x | 3 | 2829 | 2829 | 131 | 457 | 2214 | 0 | 98 | 200 | 32 | 89 | 6 | 1721 | 2 | 2193 | 12 | 3 | - | 0
CRASH: FATAL 0; ANR 0; traces kept: 6
contact sheets: 0 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4115', '6179', '6899', '7261', '7536', '7798', '8057', '8356', '8635', '8932', '9224', '9507', '9783', '10050', '10309', '10581', '10865', '11128', '11413', '11679', '11973', '12236', '12497', '13494', '13749', '13970']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 63
   skipped-frames events=63 max=180 total=3760
== Davey: 131
   davey events=131 max=3748ms median=1123ms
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

