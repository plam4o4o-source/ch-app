# Check of the 1.2.55 candidate 22b505eb (wave35/integ) against 1.2.54 (main 4f3b0ebe)

TEMPORARY check on debug/w30-check of the 1.2.55 candidate 22b505eb (wave35/integ, the „Моето“ redesign) against
release 1.2.54 (main 4f3b0ebe). prodRelease (minified) x86_64 with a throwaway key, versionCode 2001500 (1.2.54:
2001400). The signed-in hub is checked on devDebug builds with `w35-devstamp.py` (test only; the reader services are the
local demo): the demo reader „Тихомир Демо Читател“, no FLAG_SECURE (screenshots of „Моето“), the demo renewal confirmed
at once, and flag files that shape the demo loans for the „Днес“ states (demo-soon, demo-today, demo-calm, demo-noloans;
default = one book overdue). pixel_6 1080x2400 at 420 dpi, Bulgarian. Nothing reaches the library: „Удължи“ only in
the devstamp demo build with the demo reader signed in; no e-mail, no join, no member-card sign-in.

Screenshots: the curated owner set is in `owner/` (moved there from the parts) — full size; the other configs in `shots/hub/<config>/` (scaled). Animations are
captured as screenshots back to back (`shots/owner/cand/<name>/` or `shots/burst-<name>-<config>/`); `ENTRANCE … STILL /
MOVES` = the share of the screen that differs from the last shot. `ELEMENTS` lines: which elements were seen while the
hub was scrolled from top to bottom (texts), ✓ / ✗.

- A `w35f_26` / `w35f_36x` — release build, guest „Моето“ (every element, rotation, font 1.3 / 2.0, pull to refresh,
  the links), then the older crawl; `w35t_36x` — tablet, signed-in hub in landscape (rotation) and portrait, guest,
  rotation of every main screen; the reader parts turn each part of the hub to landscape and back on API 26 (`w35r_26`).
- B + F `w35rl_36x` (Яворец light, owner set) / `w35rd_36x` (dark) / `w35rn_36x` (Нощ, then Нощ dark) / `w35rm_36x`
  (reduced motion) / `w35r_26` (API 26, rotation, font 2.0): the hub top, the „Днес“ states (overdue, due soon, due
  today, all good, no loans) and „Удължи“, „Сега чета“, quick actions, „Членство“, the year card (big in December),
  stats, badges + sheet, „Преди година“, „Следваща книга“, pull-to-refresh, the header card → the card; then on
  15.10.2026: the slim year band + „Сподели годината“, the staggered entrance (first opening of the day, then again),
  the goal (unset → 52 → 6 = reached → removed); the guest hub; font 1.3 / 2.0.
- C `w35c_36x` — cold start TotalTime, 1.2.54 and 1.2.55 alternately in 8 rounds (20 + 20 per build and mode); the
  opening of „Моето“ with the demo reader (devDebug 1.2.54 / 1.2.55): tap → the reader's name in a dump, gfxinfo of the
  opening, 3 fresh + 3 after the loans cache is older than 3 min.
- D `w35u_36x` — release 1.2.54 with guest data (bell, want list, Шевица) → 1.2.55; `w35d_26` / `w35d_36x` — devDebug
  1.2.54 with the demo reader signed in → 1.2.55: still signed in, data kept, the goal store new (no goal).
- E — `size/apk-delta.txt`.

## Results (runs 50523438071, 50531352151, 50538097799, 50541305538)

| part | result |
|---|---|
| A crash / ANR crawl | **PASS** — 0 app FATAL / 0 app ANR in all 14 parts (phone API 26 + 36, tablet land / port, rotation, font 1.3 / 2.0, guest + signed-in demo). The only ANRs in logcat are `com.google.android.gms.persistent` (w35gn_36x), not the app. Font 2.0: the quick actions become list rows, nothing clipped. |
| B rendering (light / dark / Нощ / Нощ dark / reduced motion / API 26) | **PASS** — ELEMENTS all ✓ for the signed-in hub in every config (run 2). „Днес“ overdue / due soon / due today / all good; „Удължи“ (demo) → „Удължено до 04.01.2027“ + confetti → all good. Slim year band on 15.10 + „Сподели годината“ → chooser; big year card in December. Goal on device: unset → 52 („29 от 52 книги“) → edit (pencil) → 6 → „Целта е постигната!“ + confetti; the restart keeps it („Браво! …“); removed → „Постави цел“. The staggered entrance runs on the first opening of the day only; reduced motion settles at once. The donut „По раздели“ is hidden in every config, as designed for the thin demo data, so the donut itself is not seen. |
| C cold start / opening „Моето“ | **PASS** — cold start median of 20: 1.2.54 2453 → 1.2.55 2382 ms (installed), 2260 → 2238 ms (speed-profile). Opening „Моето“ (devDebug, tap → the reader's name in a dump; this method has about 1 s of noise): 1.2.54 median ≈5.3 s (4.2–6.1), 1.2.55 median ≈5.9 s (4.9–6.2). That may be about +0.5 s, so it is worth a look on a real phone. gfxinfo is about the same (software GPU: every frame janky in both builds). Openings with a cache older than 3 min look like fresh ones. |
| D upgrade 1.2.54 → 1.2.55 | **PASS** — devDebug with the demo reader signed in (d26, d36): still signed in, Шевица kept, want list kept, bell kept (Силивистри SET, d36), the goal store is new (no goal; „Цел за 2027 / Постави цел“ in December). Release with guest data (u36): OK. The all-✗ ELEMENTS line in w35d_26 is a run-1 harness artefact: a fling opened the card screen, and the walk stopped after 1 swipe. The part's own upgraded-hub-top shows the signed-in hub. |
| E APK size | 5,253,695 → 5,312,375 B: **+58,680 B (+57.3 KiB, +1.12 %)** — dex +48.6 KB, resources.arsc +10.2 KB. |
| F owner screenshots | **DONE** — `owner/` below. |

Possible problem (not confirmed): at the top of the hub, the harness's fast flicks (adb swipe of 40 % of the screen in 150 ms) that started on a clickable element acted as a tap. In run 1 they opened the card screen from the header card. In runs 2 and 3 they opened „Моите книги“ from the „Днес“ card in its due-soon state. Slow pull-to-refresh drags (1200 ms) never opened anything. This may only be the emulator's input timing. A quick downward flick on the header card / „Днес“ card on a real phone would settle it.

### Owner set (`owner/`, full size 1080x2400 JPEG; the tablet 1600x2560)

- `owner/phone-light/` (25): 01-hub-top (also the overdue „Днес“), 03-today-due-soon, 04-today-due-today, 05-today-all-good,
  06-today-renew (snackbar + confetti), 07-now-reading, 08-quick-actions, 09-membership, 10-year-big (December),
  11-year-band (15.10), 12-year-share, 13-reading-stats, 14-entrance-mid, 15-goal-unset, 16-goal-sheet,
  17-goal-progress, 18-goal-reached (confetti), 18b-goal-reached-after, 19-badges, 20-badge-sheet, 21-year-ago,
  22-next-book, 23-refresh-mid, 24-card-fly (mid-flight, animations ×5), 25-guest-hub
- `owner/phone-night/` (6): 01-hub-top, 07-now-reading, 13-reading-stats, 17-goal-progress, 19-badges, 25-guest-hub
- `owner/phone-night-dark/` (4): 01-hub-top, 07-now-reading, 13-reading-stats, 19-badges
- `owner/tablet/` (landscape, 2): 01-hub-top, 07-now-reading; `owner/tablet-port/` (5): 01, 07, 13, 19, 25

## Runs and parts

debug/w30-check (runs in runs.txt, latest 50541305538 @ cd0aaf5). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w35c_36x | COMPLETE; part=w35c_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35d_26 | COMPLETE; part=w35d_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w35d_36x | COMPLETE; part=w35d_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35f_26 | COMPLETE; part=w35f_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w35f_36x | COMPLETE; part=w35f_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35gl_36x | COMPLETE; part=w35gl_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35gn_36x | COMPLETE; part=w35gn_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35r_26 | COMPLETE; part=w35r_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w35rd_36x | COMPLETE; part=w35rd_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35rl_36x | COMPLETE; part=w35rl_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35rm_36x | COMPLETE; part=w35rm_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35rn_36x | COMPLETE; part=w35rn_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35t_36x | COMPLETE; part=w35t_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w35u_36x | COMPLETE; part=w35u_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest)
devDebug 1.2.54 4f3b0eb (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001400, w35-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py --nosecure (no FLAG_SECURE, demo reader Тихомир))
devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE))
1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest)
app-base.apk 5253695 bytes
app-dev-base.apk 31733618 bytes
app-dev-ns.apk 31958854 bytes
app-devstamp.apk 31958854 bytes
app.apk 5312375 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4363512 | 8497736
res | 487523 | 1394878
resources.arsc | 376860 | 376860
assets/dexopt | 23588 | 23588
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5792 | 25780
META-INF | 847 | 1288
TOTAL (entries) | 5280113 | 10371074

### APK size, 1.2.55 against 1.2.54 (same build setup)

group | 1.2.54 (bytes, compressed) | 1.2.55 | delta
---|---|---|---
dex | 4314939 | 4363512 | +48573
res (other) | 487534 | 487523 | -11
resources.arsc | 366660 | 376860 | +10200
assets | 23672 | 23588 | -84
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5793 | 5792 | -1
META-INF | 847 | 847 | +0
APK file | 5253695 | 5312375 | +58680 (+57.3 KiB, +1.12 %)
without lib/x86_64 (the shipped ABIs) | | | +58680 (+57.3 KiB)

## w35c_36x

```
part w35c_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## C-base-1. 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-1: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-1 installed n=5 min=2418ms median=2653ms max=3149ms  all=[3149, 2653, 2418, 2444, 2936]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-1 speed-prof n=5 min=2058ms median=2363ms max=2853ms  all=[2853, 2058, 2246, 2363, 2588]  states=['COLD']
## C-new-1. 1.2.55 22b505e built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-1: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375;  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-1 installed n=5 min=2195ms median=2335ms max=2471ms  all=[2267, 2471, 2335, 2195, 2412]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-1 speed-prof n=5 min=2049ms median=2427ms max=2569ms  all=[2049, 2428, 2427, 2268, 2569]  states=['COLD']
## C-new-2. 1.2.55 22b505e built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-2: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375;  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-2 installed n=5 min=2088ms median=2397ms max=2437ms  all=[2397, 2398, 2088, 2168, 2437]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-2 speed-prof n=5 min=2180ms median=2207ms max=2779ms  all=[2180, 2390, 2198, 2779, 2207]  states=['COLD']
## C-base-2. 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-2: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-2 installed n=5 min=2149ms median=2409ms max=2576ms  all=[2430, 2409, 2193, 2149, 2576]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-2 speed-prof n=5 min=1851ms median=2175ms max=2779ms  all=[2153, 2347, 2779, 1851, 2175]  states=['COLD']
## C-base-3. 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-3: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-3 installed n=5 min=2168ms median=2523ms max=2576ms  all=[2570, 2500, 2576, 2523, 2168]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-3 speed-prof n=5 min=2012ms median=2213ms max=2262ms  all=[2259, 2262, 2033, 2012, 2213]  states=['COLD']
## C-new-3. 1.2.55 22b505e built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-3: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375;  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-3 installed n=5 min=1961ms median=2373ms max=2752ms  all=[2391, 2101, 2752, 1961, 2373]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-3 speed-prof n=5 min=2057ms median=2288ms max=2449ms  all=[2287, 2057, 2288, 2379, 2449]  states=['COLD']
## C-new-4. 1.2.55 22b505e built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed new-4: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375;  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold new-4 installed n=5 min=2228ms median=2455ms max=2795ms  all=[2228, 2703, 2795, 2266, 2455]  states=['COLD']
compile: Success; status=speed-profile] 
START cold new-4 speed-prof n=5 min=1794ms median=2128ms max=2209ms  all=[2128, 1983, 2171, 1794, 2209]  states=['COLD']
## C-base-4. 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, a: fresh install, first launch, then 5 cold starts as installed and 5 after speed-profile
installed base-4: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
START cold base-4 installed n=5 min=1866ms median=2236ms max=2575ms  all=[2138, 1866, 2575, 2236, 2462]  states=['COLD']
compile: Success; status=speed-profile] 
START cold base-4 speed-prof n=5 min=1918ms median=2326ms max=2431ms  all=[2399, 2326, 2273, 2431, 1918]  states=['COLD']
## C9. Cold start summary (TotalTime of am start -W, ms; 20 per build and mode when every round ran)
START base-installed-all n=20 min=1866ms median=2453ms max=3149ms  all=[3149, 2653, 2418, 2444, 2936, 2430, 2409, 2193, 2149, 2576, 2570, 2500, 2576, 2523, 2168, 2138, 1866, 2575, 2236, 2462]  states=['COLD']
START new-installed-all  n=20 min=1961ms median=2382ms max=2795ms  all=[2267, 2471, 2335, 2195, 2412, 2397, 2398, 2088, 2168, 2437, 2391, 2101, 2752, 1961, 2373, 2228, 2703, 2795, 2266, 2455]  states=['COLD']
START base-sp-all        n=20 min=1851ms median=2260ms max=2853ms  all=[2853, 2058, 2246, 2363, 2588, 2153, 2347, 2779, 1851, 2175, 2259, 2262, 2033, 2012, 2213, 2399, 2326, 2273, 2431, 1918]  states=['COLD']
START new-sp-all         n=20 min=1794ms median=2238ms max=2779ms  all=[2049, 2428, 2427, 2268, 2569, 2180, 2390, 2198, 2779, 2207, 2287, 2057, 2288, 2379, 2449, 2128, 1983, 2171, 1794, 2209]  states=['COLD']
## C-my-base. devDebug 1.2.54 4f3b0eb (org.chyavorec.app.dev, demo sign-in: opening „Моето“ (tap → the reader's name in a dump; gfxinfo of the opening)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4864 ms
LOGIN my-base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
MYOPEN base #1: name in a dump after 6142 ms; frames 28, janky 28 (100.00%), p50 300ms, p90 950ms, p95 1500ms, p99 1700ms, slow UI thread 21
MYOPEN base #2: name in a dump after 5133 ms; frames 23, janky 23 (100.00%), p50 300ms, p90 950ms, p95 950ms, p99 1200ms, slow UI thread 17
MYOPEN base #3: name in a dump after 4171 ms; frames 24, janky 24 (100.00%), p50 350ms, p90 500ms, p95 1150ms, p99 1350ms, slow UI thread 22
C-my-base: waiting 200 s (the loans cache older than 3 min)
MYOPEN base #4 (cache > 3 min): name in a dump after 5546 ms; frames 19, janky 19 (100.00%), p50 300ms, p90 1000ms, p95 1650ms, p99 1650ms, slow UI thread 14
MYOPEN base #5 (cache > 3 min): name in a dump after 5463 ms; frames 22, janky 22 (100.00%), p50 350ms, p90 900ms, p95 900ms, p99 1100ms, slow UI thread 19
MYOPEN base #6 (cache > 3 min): name in a dump after 4160 ms; frames 24, janky 24 (100.00%), p50 300ms, p90 500ms, p95 800ms, p99 950ms, slow UI thread 19
## C-my-new. devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in: opening „Моето“ (tap → the reader's name in a dump; gfxinfo of the opening)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5132 ms
LOGIN my-new: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
MYOPEN new #1: name in a dump after 6186 ms; frames 28, janky 28 (100.00%), p50 250ms, p90 900ms, p95 1300ms, p99 2650ms, slow UI thread 18
MYOPEN new #2: name in a dump after 5976 ms; frames 25, janky 25 (100.00%), p50 400ms, p90 750ms, p95 1150ms, p99 1750ms, slow UI thread 18
MYOPEN new #3: name in a dump after 5749 ms; frames 23, janky 23 (100.00%), p50 300ms, p90 1100ms, p95 1100ms, p99 1450ms, slow UI thread 15
C-my-new: waiting 200 s (the loans cache older than 3 min)
MYOPEN new #4 (cache > 3 min): name in a dump after 4934 ms; frames 23, janky 23 (100.00%), p50 500ms, p90 950ms, p95 950ms, p99 1000ms, slow UI thread 16
MYOPEN new #5 (cache > 3 min): name in a dump after 6087 ms; frames 27, janky 27 (100.00%), p50 300ms, p90 900ms, p95 1250ms, p99 2500ms, slow UI thread 19
MYOPEN new #6 (cache > 3 min): name in a dump after 5823 ms; frames 22, janky 22 (100.00%), p50 600ms, p90 900ms, p95 1150ms, p99 1750ms, slow UI thread 18
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35c_36x (API 36, 1.2.55): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w35c_36x app FATAL blocks: 0; ANR of the app: 0
12-19 18:35:15.394   641  2688 E ActivityManager: ANR in com.google.android.gms.persistent
12-19 18:35:15.394   641  2688 E ActivityManager: PID: 1333
12-19 18:35:15.394   641  2688 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.54 (2001400) | Профил: компилиран | Студен старт · 14 | Първи кадър: медиана 1864 мс, последен 1443 мс | Пълно показване: медиана 2209 мс, последно 1958 мс | Топъл старт · 14 | Първи кадър: медиана 294 мс, последен 326 мс | Насечени кадри по екрани | 
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.54 (2001400)" text="Профил: компилиран" text="Студен старт · 14" text="Първи кадър: медиана 1864 мс, последен 1443 мс" text="Пълно показване: медиана 2209 мс, последно 1958 мс" text="Топъл старт · 14" text="Първи кадър:
APP W/E lines (pids ['4258', '5138', '5538', '5670', '5991', '6067', '6140', '6257', '6353', '6453', '6524', '6603', '6696', '6770', '7053', '7347', '7486', '7560', '7634', '7707', '7778', '7848', '7944', '8020', '8093', '8167', '8262', '8334', '8565', '8862', '9002', '9076', '9146', '9215', '9287', '9358', '9455', '9527', '9600', '9670', '9743', '9816', '10051', '10337', '10464', '10543', '10613', '10687', '10759', '10831', '10925', '10998', '11067', '11138', '11230', '11301', '11561', '11868', '11999', '12069', '12140', '12211', '12283', '12354', '12448', '12526', '12596', '12670', '12742', '12816', '13034', '13316', '13444', '13517', '13588', '13660', '13732', '13802', '13896', '13967', '14039', '14109', '14180', '14266', '14491', '14784', '14913', '14986', '15057', '15128', '15200', '15271', '15365', '15439', '15509', '15582', '15654', '15728', '15940', '16230', '16361', '16435', '16508', '16579', '16651', '16722', '16819', '16890', '16969', '17041', '17112', '17205', '17403', '18176', '18460', '18669', '18956', '19211', '19416', '19741', '20478', '20742', '20950', '21205', '21442', '21671']): 7712 in 177 groups
    2204  W/Codec2Client: query -- param skipped: index = #.
    1583  W/ColorUtils: expected specified color aspects (#:#:#:#)
     684  W/HWUI: Image decoding logging dropped!
     551  E/MediaCodec: Media Quality Service not found.
     551  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     477  E/g.chyavorec.app: Failed to query component interface for required system resources: #
     130  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
     130  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
     126  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
     126  W/HWUI: Unknown dataspace #
     112  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
     112  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
     112  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      74  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      25  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
      19  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      18  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      18  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      14  W/AMessage: failed to deliver message as target handler # is gone.
      14  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
      14  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@b#fafb
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zg#@b#fafb
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      11  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zg#@#
      11  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@ba#a
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4258', '5138', '5538', '5670', '5991', '6067', '6140', '6257', '6353', '6453', '6524', '6603', '6696', '6770', '7053', '7347', '7486', '7560', '7634', '7707', '7778', '7848', '7944', '8020', '8093', '8167', '8262', '8334', '8565', '8862', '9002', '9076', '9146', '9215', '9287', '9358', '9455', '9527', '9600', '9670', '9743', '9816', '10051', '10337', '10464', '10543', '10613', '10687', '10759', '10831', '10925', '10998', '11067', '11138', '11230', '11301', '11561', '11868', '11999', '12069', '12140', '12211', '12283', '12354', '12448', '12526', '12596', '12670', '12742', '12816', '13034', '13316', '13444', '13517', '13588', '13660', '13732', '13802', '13896', '13967', '14039', '14109', '14180', '14266', '14491', '14784', '14913', '14986', '15057', '15128', '15200', '15271', '15365', '15439', '15509', '15582', '15654', '15728', '15940', '16230', '16361', '16435', '16508', '16579', '16651', '16722', '16819', '16890', '16969', '17041', '17112', '17205']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 130
   skipped-frames events=130 max=115 total=5041
== Davey: 320
   davey events=320 max=1548ms median=896ms
== NativeLink: 112
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w35d_26

```
part w35d_26; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1592 ms
## D1. On 1.2.54 devDebug: the demo reader signed in, a bell, want list ×2, palette Шевица
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
CAP dev-base/d-bell-ignazhden: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Неделя, 20 декември 2026 г., · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Маршрут
BELL 'Игнажден': now none; snackbar []; leaf: content-desc="Неделя, 20 декември 2026 г., Игнажден, след 1 ден" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." tex
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.54: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## D2. adb install -r of the 1.2.55 devDebug: the first launch, „Моето“ (no goal yet — the goal store is new)
adb install -r: Success; now:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" cont
SHOT hub/dev-upgraded/upgraded-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
D2 Моето: still SIGNED IN
ELEMENTS upgraded (dev-upgraded, after 1 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✗"Карта" ✗"Книги" ✗Искам да прочета ✗Членство ✗Библиотеката · статус ✗Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✗Известия ✗Прочетени книги ✗Моят профил
ELEMENTS upgraded donut „По раздели“: hidden
SHOT hub/dev-upgraded/upgraded-goal: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
D2 goal: text="Цел за 2027" text="Постави цел" 
D3 bell Игнажден: none (expected SET)
WARN: 'Want to read' tile not found in My
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35d_26 (API 26, 1.2.55-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35d_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 1030 мс, последен 1030 мс | Пълно показване: медиана 1030 мс, последно 1030 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 1030 мс, последен 1030 мс" text="Пълно показване: медиана 1030 мс, последно 1030 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['5515', '7426', '9299']): 233 in 106 groups
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  E/eglCodecCommon: glUtilsParamSize: unknow param #
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       4  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       3  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       3  E/ResourceType: Style contains key with bad entry: #
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       3  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       2  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       2  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       2  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9299']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=44 total=44
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35d_36x

```
part w35d_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 10103 ms
## D1. On 1.2.54 devDebug: the demo reader signed in, a bell, want list ×2, palette Шевица
LOGIN base: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ТД" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="Активно" text="2026" text="Моята читателска година" text="Книгите ти, люб
CAP dev-base/d-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 27 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.54: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## D2. adb install -r of the 1.2.55 devDebug: the first launch, „Моето“ (no goal yet — the goal store is new)
adb install -r: Success; now:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
WHATS-NEW d-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения (1 непрочетено)" text="1" text="Добър вечер, Тихомир" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" cont
SHOT hub/dev-upgraded/upgraded-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
D2 Моето: still SIGNED IN
ELEMENTS upgraded (dev-upgraded, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS upgraded donut „По раздели“: hidden
SHOT hub/dev-upgraded/upgraded-goal: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
D2 goal: text="Цел за 2027" text="Постави цел" 
D3 bell Силивистри: SET (expected SET)
WARN: 'Want to read' tile not found in My
D3 palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
DEV UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35d_36x (API 36, 1.2.55-dev): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w35d_36x app FATAL blocks: 0; ANR of the app: 0
12-19 19:53:31.922   635  2855 E ActivityManager: ANR in com.google.android.as
12-19 19:53:31.922   635  2855 E ActivityManager: PID: 1626
12-19 19:53:31.922   635  2855 E ActivityManager: Reason: No response to onStopJob
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 6 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 3017 мс, последен 3017 мс | Пълно показване: медиана 3017 мс, последно 3017 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 3017 мс, последен 3017 мс" text="Пълно показване: медиана 3017 мс, последно 3017 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4022', '7541', '9773']): 500 in 140 groups
      80  W/Codec2Client: query -- param skipped: index = #.
      61  W/ColorUtils: expected specified color aspects (#:#:#:#)
      23  W/HWUI: Image decoding logging dropped!
      21  E/MediaCodec: Media Quality Service not found.
      21  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      16  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       4  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       3  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
contact sheets: 7 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['9773']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=83 total=295
== Davey: 14
   davey events=14 max=1884ms median=978ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w35f_26

```
part w35f_26; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 1561 ms
## N0. „Моето“ as a guest on the release build (1.2.55): every element, rotation, font 1.3 / 2.0, pull to refresh, the links
SHOT hub/release-guest/guest-top: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският ном
ROT guest-hub: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT guest-hub: back (0): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателск; FATAL(any process)=0 of the app=0 ANR=0
ELEMENTS release-guest (release-guest, after 1 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✗Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS release-guest donut „По раздели“: hidden
SHOT hub/release-guest/guest-after-refresh: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският ном
LINK '=Карта' → text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата карти
ROT link-x: turned (0 → 1): front app; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката пе
ROT link-x: back (0): front app; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Cod; FATAL(any process)=0 of the app=0 ANR=0
LINK '=Искам да прочета' → text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам
ROT link-x: turned (0 → 1): front app; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" t
ROT link-x: back (0): front app; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на ; FATAL(any process)=0 of the app=0 ANR=0
LINK '=Членство' → text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="
ROT link-x: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT link-x: back (0): front app; text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне; FATAL(any process)=0 of the app=0 ANR=0
LINK 'Библиотеката · ' → text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският н
ROT link-x: turned (0 → 1): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Чита
ROT link-x: back (0): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за г; FATAL(any process)=0 of the app=0 ANR=0
LINK 'Читалището · ' → text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text=
ROT link-x: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT link-x: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
LINK '=Вход' → content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от 
ROT link-x: turned (0 → 1): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" content-desc="Назад" text="В
ROT link-x: back (0): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели; FATAL(any process)=0 of the app=0 ANR=0
## FONT-1.3. „Моето“ with font_scale 1.3
ELEMENTS font1.3 (font-1.3, after 2 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✗Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS font1.3 donut „По раздели“: hidden
## FONT-2.0. „Моето“ with font_scale 2.0
ELEMENTS font2.0 (font-2.0, after 3 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✗Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS font2.0 donut „По раздели“: hidden
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.55)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=33 ellipsized=0 | Последни новини · СЪСТАВИ · · 14 ноември 2026 г. · 20 години - Празник на райск · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Твоята читателска карта — в  · Сроковете на книгите ти и уд · Напомняне, преди да изтече с · Прочетените книги и твоята ч
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Сроковете на книгите ти и уд · Напомняне, преди да изтече с · Прочетените книги и твоята ч · Вход · Читателският номер и ПИН-ът  · Добави читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=26 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.55)
CRAWL home page 0: 8 targets: Лента за търсене|Сканирай баркод|БИБЛИОТЕКА|Събития|Галерия|За читалището|Контакти|Всички|
CRAWL home/0 'Лента за търсене' @ 540 482 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Сканирай баркод' @ 966 483 → app; back arrow yes; tabs hidden; text="Въведи номера на ръка" text="Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'БИБЛИОТЕКА' @ 631 1108 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Събития' @ 166 1709 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Галерия' @ 415 1709 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'За читалището' @ 664 1730 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Контакти' @ 913 1709 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Всички' @ 969 2018 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 11 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|
CRAWL home/1 'СЪБИТИЕ' @ 449 330 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1436 → app; back arrow yes; tabs hidden; content-desc="Петък, 18 декември 2026 г., днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1407 → app; back arrow yes; tabs hidden; content-desc="Неделя, 20 декември 2026 г., Игнажден, след 1 ден" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 895 1738 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 1943 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Сградата на читалището в Яворец' @ 860 1943 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 11 targets: Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1354 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 900 1652 → app; back arrow no; tabs visible; text="Търси навсякъде" content-desc="Сканирай баркод" content-desc="Подреждане: Най-подходящи" text="Най-подходящи" content-desc="Филтри" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 1939 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 1939 → app; back arrow yes; tabs hidden; text="Гласът на реката" text="Петър Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 1939 → app; back arrow yes; tabs hidden; text="Забравеният морето — том 3" text="Анета Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 9 targets: Снимка 1|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|
CRAWL home/3 'Пътят на пътя' @ 194 1862 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Огънят на здрача' @ 536 1862 → app; back arrow yes; tabs hidden; text="Огънят на здрача" text="Радост Георгиева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Дъхът на любовта' @ 878 1862 → app; back arrow yes; tabs hidden; text="Дъхът на любовта" text="разказ за пътя" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 8 targets: Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|Всички|СЪБИТИЕ  ·  16 октомври 2026 г.|
CRAWL home/4 'Място 1' @ 230 1509 → app; back arrow yes; tabs hidden; text="Далечният морето" text="Анета Пенчева" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 1509 → app; back arrow yes; tabs hidden; text="Дългият пътя" text="Димитър Димитров" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 1509 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'СЪБИТИЕ  ·  16 октомври 2026 г.' @ 540 2001 → app; back arrow no; tabs visible; text="Читалище · Затворено · отваря в понеделник в 08:00" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на реката" content-desc="Забравеният морето — том; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 4 targets: Вход|Добави читателска карта|Карта|Искам да прочета|
CRAWL my/0 'Вход' @ 540 1506 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1696 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Карта' @ 283 1938 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 797 1938 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 7 targets: Вход|Добави читателска карта|Карта|Искам да прочета|Известия|Моето членство|Членска карта|
CRAWL my/1 'Известия' @ 540 1457 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самия телефон — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на прил; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/1 'Моето членство' @ 540 1744 → app; back arrow yes; tabs hidden; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/1 'Членска карта' @ 540 1917 → app; back arrow yes; tabs hidden; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 13 targets: Съобщения|Събития|Дейности|Контакти|За читалището|Стани член|Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|
CRAWL more/0 'Съобщения' @ 154 366 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 411 366 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 668 366 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 925 366 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 540 666 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 818 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 970 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1122 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1274 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1544 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1049 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1201 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Прекъсване от войните" text="Проект „Глобални библиотеки“" text="Общностен и информационен це; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1471 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1623 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1775 → app; back arrow no; tabs hidden; content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Добави на началния екран" text="Пряк път на началния екран на телефона, к; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1927 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.55 (2001500)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 305 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 306 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 151 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 444 453 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 54 targets opened; left the app: 0; FATAL lines 0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.55)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 10 минути" conten
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=1 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 14.12.2026 · Отдел: за деца · Затворено · отваря в понедел
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библ
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=3 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 14.12.2026 · Отдел: краеведски · Затворено · отваря в понедел
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря в понедел · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 11 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всич
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.55)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Адрес · пл. „9-ти септември“ 3, с. Я · Лица за контакт · Председател: Пламен Христов · Обади се на Пламен Христов:  · 0897 284 168
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Злато и жито · Левски · Зелено и сребро · Шевица · Червено, черно и слонова кос
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.55 (2001500) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1667|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1865|FIELD [0888000000] focused=false y=2063|FIELD [test@] focused=true y=2261|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | ЗАЩО ДА СТАНЕШ ЧЛЕН · Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1102|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1300|FIELD [0888000000] focused=false y=1498|FIELD [test@] focused=true y=1696|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=22 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=323|FIELD [0888000000] focused=false y=521|FIELD [test@] focused=true y=719|FIELD [] focused=false y=1605|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=231|FIELD [с. Яворец, ул. Тестова 1] focused=false y=322|FIELD [0888000000] focused=false y=520|FIELD [test@] focused=true y=718|FIELD [] focused=false y=1496|FIELD [] focused=false y=0|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО · Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес *
JOIN minor-parent: FIELD [Тест Тестов Тестов] focused=false y=474|FIELD [с. Яворец, ул. Тестова 1] focused=false y=672|FIELD [0888000000] focused=false y=870|FIELD [test@] focused=false y=1068|FIELD [Родител Тестов] focused=true y=1954|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=23 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=14 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=18 ellipsized=0 | Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов · Име на родител / настойник *
JOIN dark: FIELD [Родител Тестов] focused=true y=745|FIELD [] focused=false y=1523|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,1911][1038,2175]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Събития · Галерия · За читалището · Контакти · КАЛЕНДАР · Предстоящи събития
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=38 ellipsized=0 | Събития · Галерия · За читалището · Контакти · КАЛЕНДАР · Предстоящи събития
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=101 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
SEARCH 'кога работи библиотеката': quick answer absent; [Новини] cx=232 (21% of W) bounds=(160, 284, 304, 327)|[Новини и събития] cx=398 (36% of W) bounds=(164, 110, 632, 183)|[Новини] cx=760 (70% of W) bounds=(699, 2190, 822, 2232)|
    texts: text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" text="Декември 2026" content-desc="Следващ месец" text="Пн" text="Вт" text="Ср" text="Чт" text="Пт" text="Сб" text="Нд" content-desc="1 декември 2026 г." text="1" 
SEARCH 04-qa-library-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[БЪРЗ ОТГОВОР] cx=288 (26% of W) bounds=(158, 461, 419, 495)|[Източник: Контакти] cx=296 (27% of W) bounds=(85, 657, 507, 710)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=382 (35% of W) bounds=(324, 302, 440, 346)|[Новини] cx=617 (57% of W) bounds=(545, 302, 689, 346)|[Събития] cx=882 (81% of W) bounds=(794, 302, 970, 346)|[Страници] cx=1077 (99% of W) bounds=(1075, 302, 1080, 346)|[СТРАНИЦИ] cx=210 (19% of W) bounds=(116, 465, 304, 499)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH result rows: rows 2, without text 0
CAP gsearch/09-results-dark: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/10-qa-dark: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кога работи библиотеката · Лента за търсене · Назад · Изчисти · Всички · Книги
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35f_26 (API 26, 1.2.55): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35f_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=2 DOUBLE=0 SAME-LABEL=3 SMALL(<48dp)=32
== MISSING: 2 distinct
   View@[0,471][1001,569]  [1 screens: tab-catalog-2]
   View@[42,231][1038,245]  [1 screens: tab-more-2]
== SMALL: 20 distinct
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Всички'  [4 screens: 11-collapsed-dark, b-10-off-shelf, tab-home, tab-news-2]
   'Тест Тестов Тестов'  [3 screens: 52-minor, 53-org, 62-dark-2]
   'test@ Имейл (ако имаш)'  [2 screens: 50-fields-top, 60-dark-top]
   'Клубове и кръжоци'  [2 screens: 52-minor, 62-dark-2]
   'Доброволчество'  [2 screens: 52-minor, 62-dark-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Полица'  [1 screens: tab-catalog-2]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
   'Събитие'  [1 screens: tab-news-2]
   ''  [1 screens: tab-more-2]
   'Белият дома'  [1 screens: b-20-grouped]
   'Времето на спомените'  [1 screens: b-20-grouped]
   'Огънят на дома'  [1 screens: b-20-grouped]
   'Сезонни украси'  [1 screens: m-05-settings]
   'Отвори сайта'  [1 screens: m-11-about]
   'Индивидуално — спомагателен чл'  [1 screens: 51-fields]
   'Политика за поверителност'  [1 screens: 63-dark-3]
== SAME-LABEL: 1 distinct
   'Всички' x2  [3 screens: b-10-off-shelf, b-20-grouped, b-21-grouped-2]
== DOUBLE: 0 distinct
contact sheets: 16 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: няма | Студен старт · 5 | Първи кадър: медиана 980 мс, последен 985 мс | Пълно показване: медиана 1321 мс, последно 1321 мс | Насечени кадри по екрани | membership: 69,4 % от 62 кадъра · най-бавен 170 мс | CPU време на кадъра (б
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: няма" text="Студен старт · 5" text="Първи кадър: медиана 980 мс, последен 985 мс" text="Пълно показване: медиана 1321 мс, последно 1321 мс" text="Насечени кадри по екрани" text="membership: 69,4 % от 62 кадъра · най-бавен 170 мс" text="CPU време на кадъра (без видеокартата): средно 145 мс, най-бавен 265 мс" text="want-to-read: 54,5 % от 277 кадъра · най-бавен 160 мс" text="CPU време на кадъра (без видеокартата): средно 122 мс, най-бавен 270 мс" text="my: 50,3 % от 1353 кадъра · най-бавен 234 мс" text="
APP W/E lines (pids ['5038', '8497', '9205', '9366', '10139']): 497 in 87 groups
      35  E/ResourceType: Style contains key with bad entry: #
      12  W/BasicSecureTextField: 	at ye#.d(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
      12  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      12  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at ta#.a(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at s#.d(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at bs#.a(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at dd#.c(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at cs#.O#(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at cs#.d(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at z#.c(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at sc#.d(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at t#.h(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at r#.h(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at dh.c(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at rw#.h(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at qq#.h(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at ug.c(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at bh.h(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at p#.b(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at p#.o(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at p#.k(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at x#.s(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at x#.dispatchDraw(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.drawChild(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:#)
       6  W/BasicSecureTextField: 	at com.android.internal.policy.DecorView.draw(DecorView.java:#)
contact sheets: 17 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5038', '8497', '9205', '9366', '10139']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=35 total=69
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35f_36x

```
part w35f_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## W. First launch and warm-up
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
first-install catalogue results after 4666 ms
## N0. „Моето“ as a guest on the release build (1.2.55): every element, rotation, font 1.3 / 2.0, pull to refresh, the links
SHOT hub/release-guest/guest-top: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският ном
ROT guest-hub: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT guest-hub: back (0): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателск; FATAL(any process)=0 of the app=0 ANR=0
ELEMENTS release-guest (release-guest, after 1 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✗Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS release-guest donut „По раздели“: hidden
SHOT hub/release-guest/guest-after-refresh: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският ном
LINK '=Карта' → text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата карти
ROT link-x: turned (0 → 1): front app; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката пе
ROT link-x: back (0): front app; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Cod; FATAL(any process)=0 of the app=0 ANR=0
LINK '=Искам да прочета' → text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам
ROT link-x: turned (0 → 1): front app; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" t
ROT link-x: back (0): front app; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на ; FATAL(any process)=0 of the app=0 ANR=0
LINK '=Членство' → text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="
ROT link-x: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT link-x: back (0): front app; text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените ; FATAL(any process)=0 of the app=0 ANR=0
LINK 'Библиотеката · ' → text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският н
ROT link-x: turned (0 → 1): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Чита
ROT link-x: back (0): front app; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за г; FATAL(any process)=0 of the app=0 ANR=0
LINK 'Читалището · ' → text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text=
ROT link-x: turned (0 → 1): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалище
ROT link-x: back (0): front app; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската к; FATAL(any process)=0 of the app=0 ANR=0
LINK '=Вход' → content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от 
ROT link-x: turned (0 → 1): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" content-desc="Назад" text="В
ROT link-x: back (0): front app; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели; FATAL(any process)=0 of the app=0 ANR=0
## FONT-1.3. „Моето“ with font_scale 1.3
ELEMENTS font1.3 (font-1.3, after 2 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✗Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS font1.3 donut „По раздели“: hidden
## FONT-2.0. „Моето“ with font_scale 2.0
ELEMENTS font2.0 (font-2.0, after 3 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✗Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS font2.0 donut „По раздели“: hidden
## F0. Tabs: Начало, Каталог, Моето, Новини, Още (1.2.55)
CAP fn/tab-home: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP fn/tab-home-2: targets=16 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=32 ellipsized=0 | Последни новини · СЪБИТИЕ · · 15 декември 2026 г. · Коледна магия в Яворец – теа · Събития · Галерия
CAP fn/tab-catalog: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-catalog-2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=38 ellipsized=0 | Търси навсякъде · Сканирай баркод · Подреждане: Най-подходящи · Най-подходящи · Филтри · Филтри
CAP fn/tab-my: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Примерна читателска карта с  · Така ще изглежда картата ти · Твоята читателска карта — в  · Сроковете на книгите ти и уд · Напомняне, преди да изтече с · Прочетените книги и твоята ч
CAP fn/tab-my-2: targets=12 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | Сроковете на книгите ти и уд · Напомняне, преди да изтече с · Прочетените книги и твоята ч · Вход · Читателският номер и ПИН-ът  · Добави читателска карта
CAP fn/tab-news: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-news-2: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=4 | front: app | texts=27 ellipsized=0 | Новини · Календар · Търси в новините · Всички · Запазени · Събитие
CAP fn/tab-more: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=31 ellipsized=0 | Съобщения · Събития · Дейности · Контакти · ЧИТАЛИЩЕТО · За читалището
CAP fn/tab-more-2: targets=16 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=25 ellipsized=0 | Дари спомен · Стари снимки за фотоархива · Документи и архив · Устав, отчети, юбилейният ве · ЗАНИМАНИЯ · Извези шевица
## F1. Crawl: every tappable target on Начало, Моето (guest), Новини and Още — where it leads, then back (1.2.55)
CRAWL home page 0: 4 targets: Всички|Книги|Новини|Събития|
CRAWL home/0 'Всички' @ 150 389 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Книги' @ 379 389 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Новини' @ 612 389 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/0 'Събития' @ 875 389 → app; back arrow no; tabs visible; text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 1: 11 targets: СЪБИТИЕ|Събития|Галерия|За читалището|Контакти|Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|
CRAWL home/1 'СЪБИТИЕ' @ 449 388 → app; back arrow yes; tabs hidden; content-desc="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="СЪБИТИЕ  ·  15 декември 2026 г." text="Коледна магия в Яворец – театър, у; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Галерия' @ 415 987 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'За читалището' @ 664 1008 → app; back arrow no; tabs visible; content-desc="Последни новини" text="СЪБИТИЕ" text=" · 15 декември 2026 г." text="Коледна магия в Яворец – театър, усмивки и незабравима среща с Дядо Коледа!" text="Събит; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Контакти' @ 913 987 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '18–23' @ 409 1552 → app; back arrow yes; tabs hidden; text="ми " content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 '20' @ 944 1523 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Всички снимки' @ 897 1854 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Снимка 1' @ 352 2032 → app; back arrow no; tabs hidden; content-desc="Снимка 1 от 9" content-desc="Затвори" text="1 / 9" content-desc="Сподели" content-desc="Отвори в сайта" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/1 'Сградата на читалището в Яворец' @ 860 2032 → app; back arrow yes; tabs hidden; text="ю" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 2: 11 targets: Всички|18–23|20|Всички снимки|Снимка 1|Сградата на читалището в Яворец|Фолклорен състав при читалището|Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|
CRAWL home/2 'Фолклорен състав при читалището' @ 860 1409 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Към каталога' @ 902 1707 → app; back arrow no; tabs hidden; content-desc="Фолклорен състав при читалището" content-desc="Затвори" text="3 / 9  ·  Фолклорен състав при читалището" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Дъхът на спомените — том 3' @ 194 1998 → app; back arrow yes; tabs hidden; text="Дъхът на спомените — том 3" text="Анета Ангелова" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Гласът на реката' @ 536 1998 → app; back arrow yes; tabs hidden; text="ми ж" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/2 'Забравеният морето — том 3' @ 878 1998 → app; back arrow no; tabs hidden; content-desc="Сградата на читалището в Яворец" content-desc="Затвори" text="2 / 9  ·  Сградата на читалището в Яворец" content-desc="Сподели" content-desc="Отвори в сайта; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 3: 11 targets: Всички|Книги|Новини|Събития|Покажи всички (8)|Райт, Мишел|Гергана Димитрова|Мила Здравкова|Кринчев, Страшимир|Страшимиров, Антон|Покажи всички (20)|
CRAWL home/3 'Покажи всички (8)' @ 865 563 → app; back arrow yes; tabs hidden; text="ми" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Райт, Мишел' @ 540 699 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Гергана Димитрова' @ 540 846 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Мила Здравкова' @ 540 993 → app; back arrow no; tabs visible; text="ГАЛЕРИЯ" text="Из галерията" text="Всички снимки" content-desc="Снимка 1" text="Фотодокументална изложба" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Кринчев, Страшимир' @ 540 1140 → app; back arrow yes; tabs hidden; text="ми" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Страшимиров, Антон' @ 540 1287 → app; back arrow yes; tabs hidden; content-desc="20 години - Празник на райската ябълка в с. Хрищени" text="СЪСТАВИ  ·  14 ноември 2026 г." text="20 години - Празник на райската ябълка в с. Хрищени" text="; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/3 'Покажи всички (20)' @ 853 1457 → app; back arrow no; tabs visible; text="За читалището" text="КАЛЕНДАР" text="Предстоящи събития" text="Всички" text="18–23" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home page 4: 10 targets: Към каталога|Дъхът на спомените — том 3|Гласът на реката|Забравеният морето — том 3|Пътят на пътя|Огънят на здрача|Дъхът на любовта|Място 1|Място 2|Място 3|
CRAWL home/4 'Пътят на пътя' @ 194 1559 → app; back arrow yes; tabs hidden; text="Пътят на пътя" text="Георги Георгиев" text="Налична" text="Наличност към 14.12.2026" text="Отдел: за деца" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Огънят на здрача' @ 536 1559 → app; back arrow yes; tabs hidden; text="Св " content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Дъхът на любовта' @ 878 1559 → app; back arrow no; tabs visible; content-desc="Снимка 1" text="9 снимки" content-desc="Фолклорен състав при читалището" text="БИБЛИОТЕКА" text="Нови постъпления" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 1' @ 230 2071 → app; back arrow yes; tabs hidden; content-desc="Лента за търсене" content-desc="Назад" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 2' @ 636 2071 → app; back arrow no; tabs visible; text="Нови постъпления" text="Към каталога" text="Читалище · Затворено · отваря в понеделник в 08:00" content-desc="Дъхът на спомените — том 3" content-desc="Гласът на ре; FATAL(any process)=0 of the app=0 ANR=0
CRAWL home/4 'Място 3' @ 962 2071 → app; back arrow yes; tabs hidden; text="Дъхът на планините" text="разказ за дома" text="Ангел Василев" text="Налична" text="Наличност към 14.12.2026" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 0: 4 targets: Вход|Добави читателска карта|Карта|Искам да прочета|
CRAWL my/0 'Вход' @ 540 1571 → app; back arrow yes; tabs hidden; content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Вход за читатели" text="Читателски номер" text="ПИН (от библиотека; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Добави читателска карта' @ 540 1761 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Карта' @ 283 2002 → app; back arrow yes; tabs hidden; text="Дигитална карта" text="Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите." text=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/0 'Искам да прочета' @ 797 2002 → app; back arrow yes; tabs hidden; text="Списъкът е празен" text="Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта." content-desc="Назад" text="Искам да прочет; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my page 1: 7 targets: Вход|Добави читателска карта|Карта|Искам да прочета|Известия|Моето членство|Членска карта|
CRAWL my/1 'Известия' @ 540 1520 → app; back arrow yes; tabs hidden; text="Известията се подготвят на самия телефон — без рекламни или проследяващи услуги." text="Съобщения" text="Съобщения, изпратени от читалището до потребителите на прил; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/1 'Моето членство' @ 540 1807 → app; back arrow yes; tabs hidden; text="Влез, за да видиш членството си" text="След вход тук е членството ти в читалището — номер, валидност и QR код за гишето." text="Вход" text="Читателският номер и ПИН; FATAL(any process)=0 of the app=0 ANR=0
CRAWL my/1 'Членска карта' @ 540 1980 → app; back arrow yes; tabs hidden; text="Електронна членска карта" text="За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището." text="Членски н; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: 13 targets: Съобщения|Събития|Дейности|Контакти|За читалището|Стани член|Галерия|Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|
CRAWL more/0 'Съобщения' @ 154 431 → app; back arrow yes; tabs hidden; text="Няма съобщения от читалището" text="Някои съобщения са само за членове. Въведи читателската си карта (или влез) в „Моето“, за да ги виждаш." content-desc="Назад" te; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Събития' @ 411 431 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дейности' @ 668 431 → app; back arrow yes; tabs hidden; text="Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org." text="За нас" text="Клубове и кръжоци" text="Клуб за ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Контакти' @ 925 431 → app; back arrow yes; tabs hidden; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'За читалището' @ 540 731 → app; back arrow yes; tabs hidden; content-desc="Историческа снимка на читалището" text="НАРОДНО ЧИТАЛИЩЕ" text="„Васил Левски – 1922“" text="с. Яворец · основано през 1922 г." text="Народно читалище „Васи; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Стани член' @ 540 883 → app; back arrow yes; tabs hidden; text="Стани член на читалището" text="Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място." text="2,00 €" text="годишен членс; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Галерия' @ 540 1035 → app; back arrow yes; tabs hidden; text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Дари спомен' @ 540 1187 → app; back arrow yes; tabs hidden; text="Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото." text="СНИМКИ" text="До 10 снимки ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Документи и архив' @ 540 1339 → app; back arrow yes; tabs hidden; text="Документи" text="Исторически публикации" text="Декларации · 14.05.2026 · 1,8 МБ" text="Декларации за частни интереси" text="Декларациите по чл. 19а от Закона за нар; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/0 'Извези шевица' @ 540 1609 → app; back arrow yes; tabs hidden; content-desc="Платно за шевица, 15 на 15 клетки, 0 бода. Рисува се с пръст; за екранен четец има режим с курсор." text="Цвят на конеца" content-desc="Бордо" content-desc=; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 0: stopped after 10 targets
CRAWL more page 1: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more/1 'Лента на времето' @ 540 1112 → app; back arrow yes; tabs hidden; text="Лента на времето" text="От 1900 г. до днес" content-desc="1900. Театрален кръжец и зараждане на идеята. Ученици от Севлиевската гимназия основават театрална група. ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Познай Яворец' @ 540 1264 → app; back arrow yes; tabs hidden; text="Въпрос 1 от 5" text="Какво се случва в читалището през 1958 г.?" text="Прекъсване от войните" text="Проект „Глобални библиотеки“" text="Общностен и информационен це; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Настройки' @ 540 1534 → app; back arrow yes; tabs hidden; text="ИЗГЛЕД" text="Тема" text="Както системата" text="Размер на текста" text="Стандартен" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Политика за поверителност' @ 540 1686 → app; back arrow yes; tabs hidden; text="Виж и: Политика за поверителност" text="Последна актуализация: 13 декември 2026 г." text="Кой обработва данните" text="Приложението „Читалище Яворец“ е официалното ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'Добави на началния екран' @ 540 1838 → app; back arrow no; tabs visible; text="Галерия" text="Снимки от сайта" text="Дари спомен" text="Стари снимки за фотоархива" text="Документи и архив" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more/1 'За приложението' @ 540 1990 → app; back arrow yes; tabs hidden; text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Версия 1.2.55 (2001500)" text="Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Я; FATAL(any process)=0 of the app=0 ANR=0
CRAWL more page 2: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL more page 3: 10 targets: Дари спомен|Документи и архив|Извези шевица|Старият вестник|Лента на времето|Познай Яворец|Настройки|Политика за поверителност|Добави на началния екран|За приложението|
CRAWL news page 0: 11 targets: Новини|Абонирай се за календара|Изглед календар|Всички|Библиотека|Народен обичай|18–23|20|21–23|ДЕК|2|
CRAWL news/0 'Новини' @ 232 370 → app; back arrow no; tabs visible; text="Новини" text="Календар" text="Търси в новините" text="Всички" text="Запазени" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Абонирай се за календара' @ 871 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед календар" text="Всички" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Изглед календар' @ 997 371 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Всички' @ 150 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news/0 'Библиотека' @ 440 518 → app; back arrow no; tabs visible; text="Новини" text="Календар" content-desc="Абонирай се за календара" content-desc="Изглед списък" content-desc="Предишен месец" ; FATAL(any process)=0 of the app=0 ANR=0
CRAWL news page 0: stopped after 5 targets
CRAWL total: 59 targets opened; left the app: 0; FATAL lines 0
## B. Book page actions (the hold is never tapped): details, „Искам да прочета“ on/off, share, more actions; a book off the shelf („Попитай“, „Кажи ми“); a grouped book (1.2.55)
CAP fn/b-01-on-shelf: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
BOOK on the shelf: text="12 -те вятъра" text="Гарфилд, Джудит и др." text="Налична" text="Наличност към 14.12.2026" text="Отдел: за възрастни" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Вид" text="книга" text="Инвентарен номер" text="399560" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 12 минути" conten
CAP fn/b-02-on-shelf-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-03-details: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=22 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-05-want-on: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-06-want-off: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP fn/b-07-share: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=1 [Карта с QR код — за Instagram,] | Затваряне на таблицата · Манипулатор за преместване с · Сподели · Сподели като картинка · Карта с QR код — за Instagra · Сподели връзката
CAP fn/b-08-more-actions: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=1 ellipsized=0 | Добави на началния екран
CAP fn/b-10-off-shelf: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=28 ellipsized=0 | Белият детството · Симеон Колев · Не е на рафта · Наличност към 14.12.2026 · Отдел: за деца · Затворено · отваря в понедел
BOOK off the shelf: text="Белият детството" text="Симеон Колев" text="Не е на рафта" text="Наличност към 14.12.2026" text="Отдел: за деца" text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" content-desc="Попитай библиотеката" content-desc="Кажи ми, когато е на рафта" text="Библиографски данни" text="Всички" text="Издателство" text="Сиела, Плевен" text="ISBN" text="9789544762942" text="Ключови думи" text="философия, биография, документалистика" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библ
CAP fn/b-20-grouped: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Белият дома · Николай Симеонов · Налична · Наличност към 14.12.2026 · Отдел: краеведски · Затворено · отваря в понедел
CAP fn/b-21-grouped-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | Затворено · отваря в понедел · Година · Сигнатура · Раздел · Език · Искам да прочета
BOOK grouped: text="Затворено · отваря в понеделник в 08:00" text="Година" text="Сигнатура" text="Раздел" text="Език" text="Искам да прочета" text="Библиографски данни" text="Всички" text="Издателство" text="Труд, Пловдив" text="ISBN" text="9789542251262" text="Ключови думи" text="учебник, фантастика, религия" text="Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна." text="Последна синхронизация: преди 13 минути" text="7 екземпляра: 5 налични" text="От същия автор" text="Всич
BOOK: FATAL(any process)=0 of the app=0 ANR=0
## M. Contacts, documents, settings (rows, theme / language dialogs, notifications), messages (1.2.55)
CAP fn/m-01-contacts: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP fn/m-02-contacts-hours: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=27 ellipsized=0 | Покажи читалището на картата · Карта · Отвори сайта на читалището · Сайт · Адрес · пл. „9-ти септември“ 3, с. Я
CAP fn/m-03-documents: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-04-documents-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=0 | Документи · Исторически публикации · Декларации · 14.05.2026 · 1, · Декларации за частни интерес · Декларациите по чл. 19а от З · Отвори с приложение за PDF: 
CAP fn/m-05-settings: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP fn/m-06-settings-2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Яворец · Яворец · Злато и жито · Левски · Зелено и сребро · Шевица
CAP fn/m-07-theme: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Тема · Както системата · Светла · Тъмна · Затвори
CAP fn/m-08-language: targets=4 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Език · Както системата · Български · English · Затвори
CAP fn/m-09-text-size: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=7 ellipsized=0 | Размер на текста · Умножава размера на шрифта о · Малък · Стандартен · Голям · Много голям
CAP fn/m-10-notifications: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
CAP fn/m-11-about: targets=2 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Читалище Яворец · НЧ „Васил Левски – 1922“ · Версия 1.2.55 (2001500) · Официалното мобилно приложен · Откъде идват данните · Новини, събития, снимки, док
CAP fn/m-12-messages: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
MISC: FATAL(any process)=0 of the app=0 ANR=0
## 3e. „Стани член“ (run 2, NO send tap): fields typed, kind adult → minor (parent field) → org (org field) → minor; light and dark
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP join2/50-fields-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
JOIN filled: FIELD [Тест Тестов Тестов] focused=false y=1732|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1930|FIELD [0888000000] focused=false y=2128|FIELD [test@] focused=true y=2326|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/51-fields: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Безплатен достъп до библиоте · Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални — 
JOIN filled-2: FIELD [Тест Тестов Тестов] focused=false y=1159|FIELD [с. Яворец, ул. Тестова 1] focused=false y=1357|FIELD [0888000000] focused=false y=1555|FIELD [test@] focused=true y=1753|; parent field absent; org field absent; offline notice absent; sent no; consent absent
CAP join2/52-minor: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
JOIN minor: FIELD [Тест Тестов Тестов] focused=false y=296|FIELD [с. Яворец, ул. Тестова 1] focused=false y=431|FIELD [0888000000] focused=false y=629|FIELD [test@] focused=true y=827|FIELD [] focused=false y=1713|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
CAP join2/53-org: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=20 ellipsized=0 | Тест Тестов Тестов · Име, презиме и фамилия * · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон *
JOIN org: FIELD [Тест Тестов Тестов] focused=false y=308|FIELD [с. Яворец, ул. Тестова 1] focused=false y=506|FIELD [0888000000] focused=false y=704|FIELD [test@] focused=true y=902|FIELD [] focused=false y=1680|; parent field absent; org field SHOWN; offline notice absent; sent no; consent absent
CAP join2/54-minor-parent: targets=15 MISSING=1 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@ · Имейл (ако имаш)
JOIN minor-parent: FIELD [с. Яворец, ул. Тестова 1] focused=false y=296|FIELD [0888000000] focused=false y=454|FIELD [test@] focused=false y=652|FIELD [Родител Тестов] focused=true y=1538|FIELD [] focused=false y=2316|; parent field SHOWN; org field absent; offline notice absent; sent no; consent absent
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
CAP join2/60-dark-top: targets=5 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=24 ellipsized=0 | Стани член на читалището · Попълни заявлението — то оти · 2,00 € · годишен членски внос · от 1922 · в служба на Яворец
CAP join2/61-dark-1: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=21 ellipsized=0 | Участие в самодейните групи, · Ранна информация за предстоя · Право на глас в Общото събра · Принос към общностния живот  · Членовете са индивидуални —  · ЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО
CAP join2/62-dark-2: targets=15 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=21 ellipsized=0 | Тест Тестов Тестов · с. Яворец, ул. Тестова 1 · Населено място и адрес * · 0888000000 · Телефон * · test@
CAP join2/63-dark-3: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | ВИД ЧЛЕНСТВО · Индивидуално — действителен  · Индивидуално — спомагателен  · Колективно — организация · За член до 18 г. заявлението · Родител Тестов
JOIN dark: FIELD [Родител Тестов] focused=true y=983|FIELD [] focused=false y=1761|; parent field SHOWN; org field absent; offline notice absent; sent no; consent checkable=true checked=false bounds=[42,2149][1038,2337]
JOIN2 (no send tap): FATAL(any process)=0 of the app=0 ANR=0
## 4. Global search on Home: the pill (collapsed / expanded), quick answers „кога работи библиотеката“ and „кой е председателят“ with the source
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
IME now: org.pc.helper/.Ime
CAP gsearch/01-home-collapsed: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Коледни тържества в читалище · КОЛЕДНО · НАРОДЕН ОБИЧАЙ · ГАЛЕРИЯ · Из галерията · Всички снимки
SEARCH collapsed: field none for /Търси книга|Search books/
CAP gsearch/02-expanded-empty: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=30 ellipsized=0 | Коледни тържества в читалище · КОЛЕДНО · НАРОДЕН ОБИЧАЙ · ГАЛЕРИЯ · Из галерията · Всички снимки
SEARCH expanded: field none for /Търси книга|Search books/; IME mInputShown=false
CAP gsearch/03-qa-library: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=1 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
SEARCH 'кога работи библиотеката': quick answer absent; none for /^(Бърз отговор|БЪРЗ ОТГОВОР|Quick answer|QUICK ANSWER|Източник:|Source:|Книги|Страници|Новини|Събития|Автори|КНИГИ|СТРАНИЦИ|НОВИНИ|СЪБИТИЯ|АВТОРИ)/|
    texts: text="9 снимки" text="Фотодокументална изложба" text="4 снимки" text="Фолклорна група „Явор“" text="4 снимки" text="Клуб за народни танци" text="7 снимки" text="Ансамбъл „Яворски хлапета“" text="6 снимки" text="6 снимки" content-desc="Назад" text="Галерия" 
SEARCH 04-qa-library-source: no „Източник:“
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=false
CAP gsearch/05-qa-chairman: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=13 ellipsized=0 | кой е председателят · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'кой е председателят': quick answer SHOWN; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[БЪРЗ ОТГОВОР] cx=286 (26% of W) bounds=(158, 526, 414, 560)|[Източник: Контакти] cx=293 (27% of W) bounds=(85, 722, 502, 775)|
    texts: text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="БЪРЗ ОТГОВОР" text="Председател" text="Председател на читалището е Пламен Христов." text="Източник: Контакти" 
CAP gsearch/06-qa-chairman-source: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
SEARCH 06-qa-chairman-source: after the source tap: fg org.chyavorec.app/org.chyavorec.app.MainActivity; text="НЧ „Васил Левски – 1922“" content-desc="Обади се на читалището" text="Обади се" content-desc="Изпрати имейл на читалището" text="Имейл" content-desc="Покажи читалището на картата" text="Карта" content-desc="Отвори сайта на читалището" text="Сайт" text="Адрес" 
SEARCH 06-qa-chairman-source: after Back: expanded=yes query-12=no hint=no tabbar=no app-in-front=yes IME mInputShown=false; text="кой е председателят" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" 
SEARCH reopened: expanded=yes query-12=no hint=yes tabbar=no app-in-front=yes IME mInputShown=true
CAP gsearch/07-results-vazov: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=16 ellipsized=2 […❖ 175 години от рождението на; …Иван Вазов Не помня кога е ос] | вазов · Лента за търсене · Назад · Изчисти · Всички · Книги
SEARCH 'вазов': quick answer absent; [Книги] cx=379 (35% of W) bounds=(322, 367, 436, 411)|[Новини] cx=612 (56% of W) bounds=(541, 367, 683, 411)|[Събития] cx=875 (81% of W) bounds=(788, 367, 962, 411)|[Страници] cx=1073 (99% of W) bounds=(1067, 367, 1080, 411)|[СТРАНИЦИ] cx=208 (19% of W) bounds=(116, 530, 300, 564)|
    texts: text="вазов" content-desc="Лента за търсене" content-desc="Назад" content-desc="Изчисти" text="Всички" text="Книги" text="Новини" text="Събития" text="Страници" text="СТРАНИЦИ" text="Годишни отчети" text="Отчет за дейността през 2025 г." text="…❖ 175 години от рождението на Иван Вазов, български народен поет, писател и общественик ❖ 125 години от рождението на Антоан Дьо…" text="Статия 14 · Спомени" text="Трудностите не ни плашеха" text="…Иван Вазов Не помня кога е основано с. Яворец. читалището в Сомням си само, че като ученик в първо или второ отделение читалищното…" 
CAP gsearch/08-results-vazov-noime: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
SEARCH result rows: rows 7, without text 0
CAP gsearch/09-results-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
CAP gsearch/10-qa-dark: targets=1 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=4 ellipsized=0 | Няма съобщения от читалището · Някои съобщения са само за ч · Назад · Съобщения
CAP gsearch/11-collapsed-dark: targets=13 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=24 ellipsized=1 [Търси книга, новина, събитие…] | НЧ „Васил Левски – 1922“ · с. Яворец · Съобщения · Добър вечер · Лента за търсене · Търси книга, новина, събитие
IME now: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
SEARCH: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35f_36x (API 36, 1.2.55): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35f_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 51 screens analysed, 0 dumps failed; totals MISSING=6 DOUBLE=0 SAME-LABEL=4 SMALL(<48dp)=22
== MISSING: 6 distinct
   View@[42,296][1038,308]  [1 screens: tab-more-2]
   View@[84,2306][538,2400]  [1 screens: 53-org]
   View@[559,2306][974,2400]  [1 screens: 53-org]
   EditText@[84,2316][996,2400]  [1 screens: 54-minor-parent]
   View@[84,2322][538,2400]  [1 screens: 62-dark-2]
   View@[559,2322][974,2400]  [1 screens: 62-dark-2]
== SMALL: 13 distinct
   'Всички'  [5 screens: 08-results-vazov-noime, 09-results-dark, 11-collapsed-dark, tab-home, tab-news-2]
   'Инвентарен номер 399560'  [5 screens: b-01-on-shelf, b-02-on-shelf-2, b-03-details, b-05-want-on, b-06-want-off]
   'Тест Тестов Тестов'  [2 screens: 52-minor, 62-dark-2]
   'Фолклорен състав при читалищет'  [1 screens: tab-home-2]
   'Подреждане: Най-подходящи Най-'  [1 screens: tab-catalog-2]
   'Филтри'  [1 screens: tab-catalog-2]
   'Запази: Ден на четенето 2026 –'  [1 screens: tab-news]
   'Запазени'  [1 screens: tab-news-2]
   'Събитие'  [1 screens: tab-news-2]
   'Запази: Четем заедно – мъдрост'  [1 screens: tab-news-2]
   ''  [1 screens: tab-more-2]
   'Покажи читалището на картата К'  [1 screens: m-02-contacts-hours]
   'Отвори сайта на читалището Сай'  [1 screens: m-02-contacts-hours]
== SAME-LABEL: 2 distinct
   'Всички' x2  [3 screens: b-10-off-shelf, b-20-grouped, b-21-grouped-2]
   '6 снимки' x2  [1 screens: 03-qa-library]
== DOUBLE: 0 distinct
contact sheets: 16 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 5 | Първи кадър: медиана 2293 мс, последен 2496 мс | Пълно показване: медиана 2767 мс, последно 2803 мс | Насечени кадри по екрани | membership: 3,0 % от 33 кадъра · най-бавен 286 мс | CPU време на кадъра (
DIAG SCREEN (scrolled): text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 5" text="Първи кадър: медиана 2293 мс, последен 2496 мс" text="Пълно показване: медиана 2767 мс, последно 2803 мс" text="Насечени кадри по екрани" text="membership: 3,0 % от 33 кадъра · най-бавен 286 мс" text="CPU време на кадъра (без видеокартата): средно 282 мс, най-бавен 602 мс" text="my: 1,7 % от 1012 кадъра · най-бавен 413 мс" text="CPU време на кадъра (без видеокартата): средно 261 мс, най-бавен 589 мс" text="want-to-read: 0,7 % от 140 кадъра · най-бавен 310 мс" text="C
APP W/E lines (pids ['4221', '7964', '8638', '8814', '9516']): 1395 in 177 groups
     260  W/Codec2Client: query -- param skipped: index = #.
     183  W/ColorUtils: expected specified color aspects (#:#:#:#)
      81  W/HWUI: Image decoding logging dropped!
      65  E/MediaCodec: Media Quality Service not found.
      65  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      65  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      33  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app>
      21  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@#b#
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app>
      11  W/BasicSecureTextField: 	at ye#.d(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
      10  W/BasicSecureTextField: 	at android.view.View.draw(View.java:#)
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
      10  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       8  W/BasicSecureTextField: 	at ta#.a(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       6  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       6  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       6  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       6  W/BasicSecureTextField: 	at wv#.a(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at gv#.invoke(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at zx#.c(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at zx#.invoke(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at s#.g(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at iv#.a(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
       6  W/BasicSecureTextField: 	at zx#.e(r#-map-id-d#f#dd#b#ff#f#dc#cc#e#cb#c#cd#e#ebcbd#:#)
contact sheets: 17 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4221', '7964', '8638', '8814', '9516']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 66
   skipped-frames events=66 max=101 total=2649
== Davey: 214
   davey events=214 max=1664ms median=837ms
== NativeLink: 5
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35gl_36x

```
part w35gl_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4865 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN g-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## G-light. The owner shots run 2 missed: the „Днес“ states, the card fly, the goal (unset → 52 → 6 = reached → removed)
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-soon on: files/ datastore demo-soon profileInstalled 
FLAG demo-today on: files/ datastore demo-soon demo-today profileInstalled 
FLAGS loans: [demo-soon demo-today]
SHOT owner/phone-light/04-today-due-today: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Срокът е днес" text="Върни до 19.12: Демо заглавие (наближава срок)" text="Срокът е днес" text="В събота библиотеката не работи" c
FLAG demo-calm off: files/ datastore demo-soon demo-today profileInstalled 
FLAG demo-soon off: files/ datastore demo-today profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-calm on: files/ datastore demo-calm profileInstalled 
FLAGS loans: [demo-calm]
SHOT owner/phone-light/05-today-all-good: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Всичко е наред" text="Следващият срок е 26.12 — „Под игото“" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги"
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-soon on: files/ datastore demo-soon profileInstalled 
FLAGS loans: [demo-soon]
BURST 06-today-renew: 8 screenshots
RENEW-TODAY light: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Всичко е наред" text="Следващият срок е 26.12 — „Под игото“"
FLAG demo-calm off: files/ datastore demo-soon profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
BURST 24-card-fly: 10 screenshots
CARD light (animations ×5): text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
## H2-light. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 23:38 EET
TZ: Sat 2026-12-19 23:38:55 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Oct 15 10:00:02 EEST 2026 (set as UTC 101507002026.00 for 101510002026.00 Europe/Sofia)
SHOT hub/light/15-goal-unset: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се пази само на телефона ти." text="Постави цел" t
SHOT hub/light/16-goal-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026?" text="6 книги" text="по една на два месеца" text="12 книги" text="по една на месец" text="24 книги" text="по две на месец" text="52 книги" text="по една на седмица" 
SHOT owner/phone-light/17-goal-progress: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" content-desc="Промени целта" content-desc="Цел за 2026: 29 от 52 книги" text="Остават 23 книги — по око
GOAL light set: text="Цел за 2026" text="1 от 5 раздела" 
BURST 18-goal-reached: 10 screenshots
SHOT owner/phone-light/18b-goal-reached-after: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" content-desc="Промени целта" content-desc="Целта е постигната! Цел за 2026: 29 от 6 книги" text="Браво!
GOAL light after a restart: text="Цел за 2026" text="Браво! Всяка следваща книга е подарък за теб." 
GOAL light removed: text="Цел за 2026" text="Постави цел" 
SHOT hub/light/15c-goal-removed: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се па
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-10-15 07:03 UTC
device date now: Sat Dec 19 21:42:56 UTC 2026
H2-light: FATAL(any process)=0 of the app=0 ANR=0
G-light: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35gl_36x (API 36, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w35gl_36x app FATAL blocks: 0; ANR of the app: 0
12-19 21:31:13.730   620  2762 E ActivityManager: ANR in com.google.android.gms.persistent
12-19 21:31:13.730   620  2762 E ActivityManager: PID: 1311
12-19 21:31:13.730   620  2762 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 5 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2086 мс, последен 2086 мс | Пълно показване: медиана 2086 мс, последно 2086 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2086 мс, последен 2086 мс" text="Пълно показване: медиана 2086 мс, последно 2086 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4529', '6038', '8303', '9215', '9909', '10101']): 768 in 126 groups
     168  W/Codec2Client: query -- param skipped: index = #.
     118  W/ColorUtils: expected specified color aspects (#:#:#:#)
      52  W/HWUI: Image decoding logging dropped!
      42  E/MediaCodec: Media Quality Service not found.
      42  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      37  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      14  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      12  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       8  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       8  W/HWUI: Unknown dataspace #
       8  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       8  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       7  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       7  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       4  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       4  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       4  W/AMessage: failed to deliver message as target handler # is gone.
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       2  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       2  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       2  W/BasicSecureTextField: 	at android.provider.Settings.parseIntSetting(Settings.java:#)
       2  W/BasicSecureTextField: 	at android.provider.Settings.-$$Nest$smparseIntSetting(Unknown Source:#)
contact sheets: 6 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10101']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=44 total=75
== Davey: 9
   davey events=9 max=1401ms median=805ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w35gn_36x

```
part w35gn_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7163 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN g-night: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## G-night. The owner shots run 2 missed: the „Днес“ states, the card fly, the goal (unset → 52 → 6 = reached → removed)
## H2-night. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 23:06 EET
TZ: Sat 2026-12-19 23:06:04 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Oct 15 10:00:02 EEST 2026 (set as UTC 101507002026.00 for 101510002026.00 Europe/Sofia)
SHOT hub/night/15-goal-unset: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се пази само на телефона ти." text="Постави цел" t
SHOT hub/night/16-goal-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026?" text="6 книги" text="по една на два месеца" text="12 книги" text="по една на месец" text="24 книги" text="по две на месец" text="52 книги" text="по една на седмица" 
SHOT owner/phone-night/17-goal-progress: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" content-desc="Промени целта" content-desc="Цел за 2026: 29 от 52 книги" text="Остават 23 книги — по око
GOAL night set: text="Цел за 2026" text="1 от 5 раздела" 
TAP '=Промени целта': not found
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-10-15 07:02 UTC
device date now: Sat Dec 19 21:09:00 UTC 2026
H2-night: FATAL(any process)=0 of the app=0 ANR=0
G-night: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35gn_36x (API 36, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=2; FATAL lines 0, ANR lines 3, app process deaths 0
W30C w35gn_36x app FATAL blocks: 0; ANR of the app: 0
12-19 21:01:14.136   621  2922 E ActivityManager: ANR in com.google.android.gms.persistent
12-19 21:01:14.136   621  2922 E ActivityManager: PID: 1343
12-19 21:01:14.136   621  2922 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
--
12-19 21:01:41.863   621  3760 E ActivityManager: ANR in com.google.android.gms.persistent
12-19 21:01:41.863   621  3760 E ActivityManager: PID: 3062
12-19 21:01:41.863   621  3760 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
--
12-19 21:02:06.770   621  4326 E ActivityManager: ANR in com.google.android.gms.persistent
12-19 21:02:06.770   621  4326 E ActivityManager: PID: 3908
12-19 21:02:06.770   621  4326 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.DOMAINS_NEED_VERIFICATION flg=0x10000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedRecei
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2322 мс, последен 2322 мс | Пълно показване: медиана 2322 мс, последно 2322 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2322 мс, последен 2322 мс" text="Пълно показване: медиана 2322 мс, последно 2322 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4116', '6068', '7245', '8336', '8542']): 679 in 142 groups
     131  W/Codec2Client: query -- param skipped: index = #.
      96  W/ColorUtils: expected specified color aspects (#:#:#:#)
      40  W/HWUI: Image decoding logging dropped!
      33  E/MediaCodec: Media Quality Service not found.
      33  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      28  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      10  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       8  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       6  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       6  W/HWUI: Unknown dataspace #
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       6  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       5  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       5  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       5  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['8542']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 5
   skipped-frames events=5 max=76 total=240
== Davey: 14
   davey events=14 max=1793ms median=970ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 3 block(s) {'ANR': 3} → crashes.txt
```

## w35r_26

```
part w35r_26; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1775 ms
THEME (in-app, API 26) → no
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0; animator 1
LOGIN r-rot: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## H-rot. „Моето“ signed in (1080x2400 px, density 420, font_scale 1.0, night no, app locale , rotation 0): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore 
FLAG demo-soon off: files/ datastore 
FLAG demo-today off: files/ datastore 
FLAG demo-noloans off: files/ datastore 
FLAGS loans: []
SHOT hub/rot/01-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
ROT hub-top-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT hub-top-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Актив; FATAL(any process)=0 of the app=0 ANR=0
ELEMENTS top-rot (rot, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS top-rot donut „По раздели“: hidden
SHOT hub/rot/02-today-overdue: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като и
FLAG demo-calm off: files/ datastore 
FLAG demo-soon off: files/ datastore 
FLAG demo-today off: files/ datastore 
FLAG demo-noloans off: files/ datastore 
FLAG demo-soon on: files/ datastore demo-soon 
FLAGS loans: [demo-soon]
SHOT hub/rot/03-today-due-soon: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Срокът наближава" text="Върни до 21.12: Демо заглавие (наближава срок)" text="остават 2 дни" content-desc="Удължи срока на „Демо з
BURST 06-today-renew: 8 screenshots
RENEW-TODAY rot: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Всичко е наред" text="Следващият срок е 26.12 — „Под игото“"
FLAG demo-calm off: files/ datastore demo-soon 
FLAG demo-soon off: files/ datastore 
FLAG demo-today off: files/ datastore 
FLAG demo-noloans off: files/ datastore 
FLAG demo-soon on: files/ datastore demo-soon 
FLAG demo-today on: files/ datastore demo-soon demo-today 
FLAGS loans: [demo-soon demo-today]
SHOT hub/rot/04-today-due-today: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Срокът е днес" text="Върни до 19.12: Демо заглавие (наближава срок)" text="Срокът е днес" text="В събота библиотеката не работи" c
FLAG demo-calm off: files/ datastore demo-soon demo-today 
FLAG demo-soon off: files/ datastore demo-today 
FLAG demo-today off: files/ datastore 
FLAG demo-noloans off: files/ datastore 
FLAG demo-calm on: files/ datastore demo-calm 
FLAGS loans: [demo-calm]
SHOT hub/rot/05-today-all-good: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Всичко е наред" text="Следващият срок е 26.12 — „Под игото“" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги"
FLAG demo-calm off: files/ datastore 
FLAG demo-soon off: files/ datastore 
FLAG demo-today off: files/ datastore 
FLAG demo-noloans off: files/ datastore 
FLAG demo-noloans on: files/ datastore demo-noloans 
FLAGS loans: [demo-noloans]
SHOT hub/rot/05b-today-no-loans: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Нямаш заети книги" text="Разгледай каталога — може би нещо ще те заинтригува." content-desc="Назад" text="Моите книги" 
FLAG demo-calm off: files/ datastore demo-noloans 
FLAG demo-soon off: files/ datastore demo-noloans 
FLAG demo-today off: files/ datastore demo-noloans 
FLAG demo-noloans off: files/ datastore 
FLAGS loans: []
SHOT hub/rot/07-now-reading: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
ROT shelf-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT shelf-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Актив; FATAL(any process)=0 of the app=0 ANR=0
SHOT hub/rot/08-quick-actions: text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" 
SHOT hub/rot/09-membership: text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" 
ROT membership-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT membership-rot: back (0): front app; text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" ; FATAL(any process)=0 of the app=0 ANR=0
SHOT hub/rot/10-year-big: text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж ис
SHOT hub/rot/13-reading-stats: text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазо
ROT stats-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT stats-rot: back (0): front app; text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" ; FATAL(any process)=0 of the app=0 ANR=0
SHOT hub/rot/19-badges: text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред"
SHOT hub/rot/20-badge-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Първа книга" text="Спечелена" text="За първата прочетена и върната книга — началото на всяко четене." text="Шевицата „семе“ — малък ромб, от който всичко започва." text="Затвори" 
SHOT hub/rot/21-year-ago: text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" 
SHOT hub/rot/22-next-book: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" 
SHOT hub/rot/15b-goal-december: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
BURST 23-refresh-mid: 6 screenshots
BURST 24-card-fly: 8 screenshots
CARD rot: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
ROT card-rot: turned (0 → 1): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" content-desc="Назад" text="Читателска кар
ROT card-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихом; FATAL(any process)=0 of the app=0 ANR=0
H-rot: FATAL(any process)=0 of the app=0 ANR=0
## H2-rot. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 22:09 EET
TZ: Sat 2026-12-19 22:09:32 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Oct 15 10:00:02 EEST 2026 (set as UTC 101507002026.00 for 101510002026.00 Europe/Sofia)
BURST 14-entrance-mid: 8 screenshots
ENTRANCE rot (first opening on 15.10): MOVES: 8 shots, changed vs the last: 58.1% 14.4% 0.3% 0.0% 0.0% 0.0% 0.0% 0.0%
BURST 14b-entrance-again: 5 screenshots
ENTRANCE rot (second opening the same day — expected without the entrance): MOVES: 5 shots, changed vs the last: 59.6% 0.8% 0.0% 0.0% 0.0%
ELEMENTS oct-rot (rot, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS oct-rot donut „По раздели“: hidden
SHOT hub/rot/11-year-band: text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" 
SHOT hub/rot/12-year-share: text="Сподели" text="Запазване в Диск" text="Качване във Фото" text="НЧ Яворец" text="Add to Maps" text="Gmail" text="Messages" text="PC share" 
SHARE rot: front android/com.android.internal.app.ChooserActivity
SHOT hub/rot/13b-reading-stats-oct: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="МОЕТО ЧЕТЕНЕ" text="2026" text="Моята читателска година 2026" 
SHOT hub/rot/15-goal-unset: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се пази само на телефона ти." text="Постави цел" t
SHOT hub/rot/16-goal-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026?" text="6 книги" text="по една на два месеца" text="12 книги" text="по една на месец" text="24 книги" text="по две на месец" text="52 книги" text="по една на седмица" 
TAP '=Запази целта': not found
TAP '=Промени целта': not found
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-10-15 07:04 UTC
device date now: Sat Dec 19 20:14:24 UTC 2026
H2-rot: FATAL(any process)=0 of the app=0 ANR=0
## G-rot. The guest hub (signed out): sample card, three benefits, one „Вход“
SIGNOUT g-rot dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT g-rot after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT g-rot confirmed: guest (Вход on the screen); text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читате
SHOT hub/rot/25-guest-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята 
ROT guest-rot: turned (0 → 1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT guest-rot: back (0): front app; text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text; FATAL(any process)=0 of the app=0 ANR=0
ELEMENTS guest-rot (rot, after 10 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS guest-rot donut „По раздели“: hidden
GUEST rot: benefits 33, title shown, „Вход“ 11
LOGIN back-rot: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## FONT-2.0. „Моето“ with font_scale 2.0
ELEMENTS font2.0 (font-2.0, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✗Членство ✗Библиотеката · статус ✗Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS font2.0 donut „По раздели“: hidden
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35r_26 (API 26, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35r_26 app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 15 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 858 мс, последен 858 мс | Пълно показване: медиана 858 мс, последно 858 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 858 мс, последен 858 мс" text="Пълно показване: медиана 858 мс, последно 858 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5576', '6448', '13821', '16483', '18414', '19747', '19897']): 474 in 107 groups
      29  E/ResourceType: Style contains key with bad entry: #
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      11  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  E/eglCodecCommon: glUtilsParamSize: unknow param #
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       8  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
       7  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       7  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.recreateChildDisplayList(ViewGroup.java:#)
       7  W/BasicSecureTextField: 	at android.view.ViewGroup.dispatchGetDisplayList(ViewGroup.java:#)
       4  W/BasicSecureTextField: Failed to fetch show password setting, using value: true
       4  W/BasicSecureTextField: android.provider.Settings$SettingNotFoundException: show_password
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getIntForUser(Settings.java:#)
       4  W/BasicSecureTextField: 	at android.provider.Settings$System.getInt(Settings.java:#)
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.PlatformPasswordVisibilitySettingImpl.getSystemShowPasswordSetting(BasicS
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextField_androidKt.rememberPlatformPasswordVisibilitySettings
       4  W/BasicSecureTextField: 	at androidx.compose.foundation.text.BasicSecureTextFieldKt.BasicSecureTextField-ltb#GB#(BasicSecureTextField.
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt.OutlinedSecureTextField_XvU#IwQ$lambda$#(SecureTextField.kt:#
       4  W/BasicSecureTextField: 	at androidx.compose.material#.SecureTextFieldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
contact sheets: 16 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['19897']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35rd_36x

```
part w35rd_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5080 ms
CONFIG dark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
LOGIN r-dark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## H-dark. „Моето“ signed in (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT hub/dark/01-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
ELEMENTS top-dark (dark, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS top-dark donut „По раздели“: hidden
SHOT hub/dark/02-today-overdue: text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазов" text="любим автор" text="11" text="месеца поред — рекорд" text="Книги по месеци" text="Цялата история" 
SHOT hub/dark/07-now-reading: text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" 
SHOT hub/dark/08-quick-actions: text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" 
SHOT hub/dark/09-membership: text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" 
SHOT hub/dark/10-year-big: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като и
SHOT hub/dark/13-reading-stats: text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазов" text="любим а
SHOT hub/dark/19-badges: content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел"
SHOT hub/dark/21-year-ago: text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" 
SHOT hub/dark/22-next-book: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" 
SHOT hub/dark/15b-goal-december: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
H-dark: FATAL(any process)=0 of the app=0 ANR=0
## H2-dark. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 22:07 EET
TZ: Sat 2026-12-19 22:07:59 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Oct 15 10:00:02 EEST 2026 (set as UTC 101507002026.00 for 101510002026.00 Europe/Sofia)
BURST 14-entrance-mid: 8 screenshots
ENTRANCE dark (first opening on 15.10): MOVES: 8 shots, changed vs the last: 45.7% 28.4% 28.4% 15.2% 0.2% 0.0% 0.0% 0.0%
BURST 14b-entrance-again: 5 screenshots
ENTRANCE dark (second opening the same day — expected without the entrance): MOVES: 5 shots, changed vs the last: 47.2% 0.1% 0.0% 0.0% 0.0%
ELEMENTS oct-dark (dark, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS oct-dark donut „По раздели“: hidden
SHOT hub/dark/11-year-band: text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" 
SHOT hub/dark/12-year-share: text="Sharing image" text="Моята читателска година 2026 в библиотеката на НЧ „Васил Левски – 1922“ — https://chyavorec.org" text="No recommended people to share with" text="Quick Share" text="Messages" text="Gmail" text="Chat" text="Photos" text="Upload to Photos" text="Drive" 
SHARE dark: front com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher
SHOT hub/dark/13b-reading-stats-oct: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="МОЕТО ЧЕТЕНЕ" text="2026" text="Моята читателска година 2026" 
SHOT hub/dark/15-goal-unset: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се пази само на телефона ти." text="Постави цел" t
SHOT hub/dark/16-goal-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026?" text="6 книги" text="по една на два месеца" text="12 книги" text="по една на месец" text="24 книги" text="по две на месец" text="52 книги" text="по една на седмица" 
TAP '=Запази целта': not found
TAP '=Промени целта': not found
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-10-15 07:06 UTC
device date now: Sat Dec 19 20:14:29 UTC 2026
H2-dark: FATAL(any process)=0 of the app=0 ANR=0
## G-dark. The guest hub (signed out): sample card, three benefits, one „Вход“
SIGNOUT g-dark dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT g-dark after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT g-dark confirmed: guest (Вход on the screen); text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читате
SHOT hub/dark/25-guest-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята 
ELEMENTS guest-dark (dark, after 10 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS guest-dark donut „По раздели“: hidden
GUEST dark: benefits 33, title shown, „Вход“ 11
LOGIN back-dark: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35rd_36x (API 36, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35rd_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 8 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2536 мс, последен 2536 мс | Пълно показване: медиана 2536 мс, последно 2536 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2536 мс, последен 2536 мс" text="Пълно показване: медиана 2536 мс, последно 2536 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4477', '5991', '11049', '13674', '15418']): 852 in 130 groups
     128  W/Codec2Client: query -- param skipped: index = #.
      87  W/ColorUtils: expected specified color aspects (#:#:#:#)
      42  W/HWUI: Image decoding logging dropped!
      32  E/MediaCodec: Media Quality Service not found.
      32  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      27  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      10  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      10  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       6  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       6  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/HWUI: Unknown dataspace #
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       6  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
contact sheets: 9 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['15418']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=95 total=234
== Davey: 8
   davey events=8 max=1522ms median=1195ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35rl_36x

```
part w35rl_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4975 ms
CONFIG light: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN r-light: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## H-light. „Моето“ signed in (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT owner/phone-light/01-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
ELEMENTS top-light (light, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS top-light donut „По раздели“: hidden
SHOT owner/phone-light/02-today-overdue: text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="3
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-soon on: files/ datastore demo-soon profileInstalled 
FLAGS loans: [demo-soon]
SHOT owner/phone-light/03-today-due-soon: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Срокът наближава" text="Върни до 21.12: Демо заглавие (наближава срок)" text="остават 2 дни" content-desc="Удължи срока на „Демо з
RENEW-TODAY light: no „Удължи“ on the card: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (наближава срок)" text="Демо автор" text="остават 2 дни" text="Взета на 21.11.2026" text
FLAG demo-calm off: files/ datastore demo-soon profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-soon on: files/ datastore demo-soon profileInstalled 
FLAG demo-today on: files/ datastore demo-soon demo-today profileInstalled 
FLAGS loans: [demo-soon demo-today]
SHOT owner/phone-light/04-today-due-today: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (наближава срок)" text="Демо автор" text="Срокът е днес" text="Взета на 21.11.2026" text="Връщане: 19.12.2026" text="В събота библиотеката не работи" text="Удължи срока" text="Удължавана 1 път" text="Под игото" text="И
FLAG demo-calm off: files/ datastore demo-soon demo-today profileInstalled 
FLAG demo-soon off: files/ datastore demo-today profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-calm on: files/ datastore demo-calm profileInstalled 
FLAGS loans: [demo-calm]
SHOT owner/phone-light/05-today-all-good: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Под игото" text="Иван Вазов" text="остават 7 дни" text="Взета на 05.12.2026" text="Връщане: 26.12.2026" text="В събота библиотеката не работи — върни книгата до сряда 12:00" text="Удължи срока" content-desc="Назад" text="Моите книги
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-noloans on: files/ datastore demo-noloans profileInstalled 
FLAGS loans: [demo-noloans]
SHOT hub/light/05b-today-no-loans: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Нямаш заети книги" text="Разгледай каталога — може би нещо ще те заинтригува." content-desc="Назад" text="Моите книги" 
FLAG demo-calm off: files/ datastore demo-noloans profileInstalled 
FLAG demo-soon off: files/ datastore demo-noloans profileInstalled 
FLAG demo-today off: files/ datastore demo-noloans profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT owner/phone-light/07-now-reading: text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" 
SHOT owner/phone-light/08-quick-actions: text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" 
SHOT owner/phone-light/09-membership: text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" 
SHOT owner/phone-light/10-year-big: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като и
SHOT owner/phone-light/13-reading-stats: text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазов" text="любим а
SHOT owner/phone-light/19-badges: text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред"
SHOT owner/phone-light/20-badge-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Първа книга" text="Спечелена" text="За първата прочетена и върната книга — началото на всяко четене." text="Шевицата „семе“ — малък ромб, от който всичко започва." text="Затвори" 
SHOT owner/phone-light/21-year-ago: text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025
SHOT owner/phone-light/22-next-book: text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" 
SHOT hub/light/15b-goal-december: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
BURST 23-refresh-mid: 6 screenshots
BURST 24-card-fly: 8 screenshots
CARD light: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
H-light: FATAL(any process)=0 of the app=0 ANR=0
## H2-light. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 22:11 EET
TZ: Sat 2026-12-19 22:11:42 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Oct 15 10:00:02 EEST 2026 (set as UTC 101507002026.00 for 101510002026.00 Europe/Sofia)
BURST 14-entrance-mid: 8 screenshots
ENTRANCE light (first opening on 15.10): MOVES: 8 shots, changed vs the last: 56.1% 56.1% 32.4% 6.6% 0.0% 0.0% 0.0% 0.0%
BURST 14b-entrance-again: 5 screenshots
ENTRANCE light (second opening the same day — expected without the entrance): MOVES: 5 shots, changed vs the last: 57.7% 0.4% 0.0% 0.0% 0.0%
ELEMENTS oct-light (light, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS oct-light donut „По раздели“: hidden
SHOT owner/phone-light/11-year-band: text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" 
SHOT owner/phone-light/12-year-share: text="Sharing image" text="Моята читателска година 2026 в библиотеката на НЧ „Васил Левски – 1922“ — https://chyavorec.org" text="No recommended people to share with" text="Quick Share" text="Messages" text="Gmail" text="Chat" text="Photos" text="Upload to Photos" text="Drive" 
SHARE light: front com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher
SHOT hub/light/13b-reading-stats-oct: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="МОЕТО ЧЕТЕНЕ" text="2026" text="Моята читателска година 2026" 
SHOT owner/phone-light/15-goal-unset: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се пази само на телефона ти." text="Постави цел" t
SHOT owner/phone-light/16-goal-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026?" text="6 книги" text="по една на два месеца" text="12 книги" text="по една на месец" text="24 книги" text="по две на месец" text="52 книги" text="по една на седмица" 
TAP '=Запази целта': not found
TAP '=Промени целта': not found
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-10-15 07:06 UTC
device date now: Sat Dec 19 20:18:12 UTC 2026
H2-light: FATAL(any process)=0 of the app=0 ANR=0
## G-light. The guest hub (signed out): sample card, three benefits, one „Вход“
SIGNOUT g-light dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT g-light after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT g-light confirmed: guest (Вход on the screen); text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читате
SHOT owner/phone-light/25-guest-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята 
ELEMENTS guest-light (light, after 10 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS guest-light donut „По раздели“: hidden
GUEST light: benefits 33, title shown, „Вход“ 11
WARN: tab bar not reached
LOGIN back-light: NOT signed in: 
## FONT-1.3. „Моето“ with font_scale 1.3
ELEMENTS font1.3 (font-1.3, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS font1.3 donut „По раздели“: hidden
## FONT-2.0. „Моето“ with font_scale 2.0
ELEMENTS font2.0 (font-2.0, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✗Членство ✗Библиотеката · статус ✗Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS font2.0 donut „По раздели“: hidden
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35rl_36x (API 36, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w35rl_36x app FATAL blocks: 0; ANR of the app: 0
12-19 19:53:28.871   622  2632 E ActivityManager: ANR in com.google.android.gms.persistent
12-19 19:53:28.871   622  2632 E ActivityManager: PID: 1321
12-19 19:53:28.871   622  2632 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 15 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2058 мс, последен 2058 мс | Пълно показване: медиана 2058 мс, последно 2058 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2058 мс, последен 2058 мс" text="Пълно показване: медиана 2058 мс, последно 2058 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4452', '6034', '12519', '15094', '16958', '18182', '18399', '19612', '19806']): 1139 in 141 groups
     208  W/Codec2Client: query -- param skipped: index = #.
     144  W/ColorUtils: expected specified color aspects (#:#:#:#)
      66  W/HWUI: Image decoding logging dropped!
      52  E/MediaCodec: Media Quality Service not found.
      52  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      47  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      16  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      13  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      10  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      10  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      10  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      10  W/HWUI: Unknown dataspace #
       9  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       9  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       9  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       8  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
contact sheets: 16 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['19806']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=35 total=103
== Davey: 9
   davey events=9 max=1543ms median=878ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w35rm_36x

```
part w35rm_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 7293 ms
CONFIG reduced: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 0
LOGIN r-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## H-reduced. „Моето“ signed in (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT hub/reduced/01-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
ELEMENTS top-reduced (reduced, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS top-reduced donut „По раздели“: hidden
SHOT hub/reduced/02-today-overdue: text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж ис
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-soon on: files/ datastore demo-soon profileInstalled 
FLAGS loans: [demo-soon]
SHOT hub/reduced/03-today-due-soon: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Демо заглавие (наближава срок)" text="Демо автор" text="остават 2 дни" text="Взета на 21.11.2026" text="Връщане: 21.12.2026" text="Удължи срока" text="Удължавана 1 път" text="Под игото" text="Иван Вазов" text="остават 7 дни" 
FLAG demo-calm off: files/ datastore demo-soon profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-calm on: files/ datastore demo-calm profileInstalled 
FLAGS loans: [demo-calm]
SHOT hub/reduced/05-today-all-good: text="ДЕМО ДАННИ — само за разработка, не са реални" text="Последна синхронизация: току-що" text="Под игото" text="Иван Вазов" text="остават 7 дни" text="Взета на 05.12.2026" text="Връщане: 26.12.2026" text="В събота библиотеката не работи — върни книгата до сряда 12:00" text="Удължи срока" content-desc="Назад" text="Моите книги
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT hub/reduced/07-now-reading: text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" 
SHOT hub/reduced/08-quick-actions: text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" 
SHOT hub/reduced/09-membership: text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" 
SHOT hub/reduced/10-year-big: text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж ис
SHOT hub/reduced/13-reading-stats: text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазо
SHOT hub/reduced/19-badges: content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел"
SHOT hub/reduced/21-year-ago: text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025
SHOT hub/reduced/22-next-book: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" 
SHOT hub/reduced/15b-goal-december: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
H-reduced: FATAL(any process)=0 of the app=0 ANR=0
## H2-reduced. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 22:08 EET
TZ: Sat 2026-12-19 22:08:46 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Oct 15 10:00:02 EEST 2026 (set as UTC 101507002026.00 for 101510002026.00 Europe/Sofia)
BURST 14-entrance-mid: 8 screenshots
ENTRANCE reduced (first opening on 15.10): MOVES: 8 shots, changed vs the last: 56.2% 16.7% 0.0% 0.0% 0.0% 0.0% 0.0% 0.0%
BURST 14b-entrance-again: 5 screenshots
ENTRANCE reduced (second opening the same day — expected without the entrance): MOVES: 5 shots, changed vs the last: 58.0% 0.0% 0.0% 0.0% 0.0%
ELEMENTS oct-reduced (reduced, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS oct-reduced donut „По раздели“: hidden
SHOT hub/reduced/11-year-band: text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" 
SHOT hub/reduced/12-year-share: text="Sharing image" text="Моята читателска година 2026 в библиотеката на НЧ „Васил Левски – 1922“ — https://chyavorec.org" text="No recommended people to share with" text="Quick Share" text="Messages" text="Gmail" text="Chat" text="Photos" text="Upload to Photos" text="Drive" 
SHARE reduced: front com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher
SHOT hub/reduced/13b-reading-stats-oct: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="МОЕТО ЧЕТЕНЕ" text="2026" text="Моята читателска година 2026" 
SHOT hub/reduced/15-goal-unset: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се пази само на телефона ти." text="Постави цел" t
SHOT hub/reduced/16-goal-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026?" text="6 книги" text="по една на два месеца" text="12 книги" text="по една на месец" text="24 книги" text="по две на месец" text="52 книги" text="по една на седмица" 
TAP '=Запази целта': not found
TAP '=Промени целта': not found
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-10-15 07:06 UTC
device date now: Sat Dec 19 20:14:52 UTC 2026
H2-reduced: FATAL(any process)=0 of the app=0 ANR=0
## G-reduced. The guest hub (signed out): sample card, three benefits, one „Вход“
SIGNOUT g-reduced dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT g-reduced after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT g-reduced confirmed: guest (Вход on the screen); text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читате
SHOT hub/reduced/25-guest-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята 
ELEMENTS guest-reduced (reduced, after 10 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS guest-reduced donut „По раздели“: hidden
GUEST reduced: benefits 33, title shown, „Вход“ 11
LOGIN back-reduced: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35rm_36x (API 36, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35rm_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 9 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1699 мс, последен 1699 мс | Пълно показване: медиана 1699 мс, последно 1699 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1699 мс, последен 1699 мс" text="Пълно показване: медиана 1699 мс, последно 1699 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4296', '5841', '11282', '13882', '15550']): 900 in 142 groups
     112  W/Codec2Client: query -- param skipped: index = #.
      82  W/ColorUtils: expected specified color aspects (#:#:#:#)
      38  W/HWUI: Image decoding logging dropped!
      28  E/MediaCodec: Media Quality Service not found.
      28  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      23  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      14  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      10  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
      10  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.BoxMeasurePolicy.measure-#p#s#s(Box.kt:#)
      10  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.ScaffoldLayout_FMILGgc$lambda$#$#(Scaffold.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt.$r#$lambda$A#Ql#frQ#rgxvKFg-ckjH#Pbi#A(Unknown Source:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState$createMeasurePolicy$#.measure-#p#s#s(SubcomposeL
       8  W/BasicSecureTextField: 	at androidx.compose.foundation.layout.FillNode.measure-#p#s#s(Size.kt:#)
       8  W/BasicSecureTextField: 	at androidx.compose.ui.node.MeasurePassDelegate.measure-BRTryo#(MeasurePassDelegate.kt:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       7  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
contact sheets: 10 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['15550']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=56 total=199
== Davey: 9
   davey events=9 max=1741ms median=1133ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35rn_36x

```
part w35rn_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4833 ms
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG night: 1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN r-night: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
## H-night. „Моето“ signed in (1080x2400 px, density 420, font_scale 1.0, night no, app locale [bg-BG], rotation 0): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT owner/phone-night/01-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
ELEMENTS top-night (night, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS top-night donut „По раздели“: hidden
SHOT owner/phone-night/02-today-overdue: text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж ис
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-soon on: files/ datastore demo-soon profileInstalled 
FLAGS loans: [demo-soon]
SHOT hub/night/03-today-due-soon: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Срокът наближава" text="Върни до 21.12: Демо заглавие (наближава срок)" text="остават 2 дни" content-desc="Удължи срока на „Демо з
FLAG demo-calm off: files/ datastore demo-soon profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAG demo-calm on: files/ datastore demo-calm profileInstalled 
FLAGS loans: [demo-calm]
SHOT hub/night/05-today-all-good: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="Всичко е наред" text="Следващият срок е 26.12 — „Под игото“" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги"
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT owner/phone-night/07-now-reading: text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" 
SHOT hub/night/08-quick-actions: text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" 
SHOT hub/night/09-membership: text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" 
SHOT hub/night/10-year-big: text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж ис
SHOT owner/phone-night/13-reading-stats: text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазов" text="любим а
SHOT owner/phone-night/19-badges: text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред"
SHOT hub/night/21-year-ago: text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" 
SHOT hub/night/22-next-book: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" 
SHOT hub/night/15b-goal-december: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
BURST 23-refresh-mid: 6 screenshots
BURST 24-card-fly: 8 screenshots
CARD night: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Тихомир Демо Читател" text="Читателски № DEMO
H-night: FATAL(any process)=0 of the app=0 ANR=0
## H2-night. 15.10.2026: the slim year band + „Сподели годината“, the goal (unset → set 52 → edit to 6 = reached → remove), the entrance of a new day
timezone → Europe/Sofia: prop Europe/Sofia; device Sat 2026-12-19 22:09 EET
TZ: Sat 2026-12-19 22:09:54 EET; persist.sys.timezone Europe/Sofia
device date now: Thu Oct 15 10:00:02 EEST 2026 (set as UTC 101507002026.00 for 101510002026.00 Europe/Sofia)
BURST 14-entrance-mid: 8 screenshots
ENTRANCE night (first opening on 15.10): MOVES: 8 shots, changed vs the last: 56.8% 31.6% 11.1% 0.0% 0.0% 0.0% 0.0% 0.0%
BURST 14b-entrance-again: 5 screenshots
ENTRANCE night (second opening the same day — expected without the entrance): MOVES: 5 shots, changed vs the last: 58.2% 0.7% 0.0% 0.0% 0.0%
ELEMENTS oct-night (night, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS oct-night donut „По раздели“: hidden
SHOT hub/night/11-year-band: content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" 
SHOT hub/night/12-year-share: text="Sharing image" text="Моята читателска година 2026 в библиотеката на НЧ „Васил Левски – 1922“ — https://chyavorec.org" text="No recommended people to share with" text="Quick Share" text="Messages" text="Gmail" text="Chat" text="Photos" text="Upload to Photos" text="Drive" 
SHARE night: front com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher
SHOT hub/night/13b-reading-stats-oct: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="МОЕТО ЧЕТЕНЕ" text="2026" text="Моята читателска година 2026" 
SHOT hub/night/15-goal-unset: content-desc="30 книги за последните 12 месеца, най-много през август" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026? Целта се пази само на телефона ти." text="Постави цел" t
SHOT hub/night/16-goal-sheet: content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="Цел за 2026" text="Колко книги искаш да прочетеш през 2026?" text="6 книги" text="по една на два месеца" text="12 книги" text="по една на месец" text="24 книги" text="по две на месец" text="52 книги" text="по една на седмица" 
TAP '=Запази целта': not found
TAP '=Промени целта': not found
timezone → Etc/UTC: prop Etc/UTC; device Thu 2026-10-15 07:06 UTC
device date now: Sat Dec 19 20:16:14 UTC 2026
H2-night: FATAL(any process)=0 of the app=0 ANR=0
## G-night. The guest hub (signed out): sample card, three benefits, one „Вход“
SIGNOUT g-night dialog: checkbox [label not found]; text="Изход от профила?" text="Сесията и всички запазени на телефона читателски данни ще бъдат изтрити." text="Изход" text="Отказ" 
SIGNOUT g-night after a tap on the checkbox: [label not found]; the note „остават само на този телефон“ absent
SIGNOUT g-night confirmed: guest (Вход on the screen); text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският номер и ПИН-ът са от библиотеката." text="Добави читате
SHOT owner/phone-night/25-guest-hub: text="ДЕМО ДАННИ — само за разработка, не са реални" content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята 
ELEMENTS guest-night (night, after 10 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS guest-night donut „По раздели“: hidden
GUEST night: benefits 33, title shown, „Вход“ 11
LOGIN back-night: SIGNED IN: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="
PALETTE: current (under „Палитра“) [Нощ]; selected option ['Нощ']
CONFIG nightdark: 1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0; animator 1
## H-nightdark. „Моето“ signed in (1080x2400 px, density 420, font_scale 1.0, night yes, app locale [bg-BG], rotation 0): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT owner/phone-night-dark/01-hub-top: text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" 
ELEMENTS top-nightdark (nightdark, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS top-nightdark donut „По раздели“: hidden
SHOT hub/nightdark/02-today-overdue: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като и
SHOT owner/phone-night-dark/07-now-reading: text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" 
SHOT hub/nightdark/08-quick-actions: text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" text="Книги" text="Искам да прочета" 
SHOT hub/nightdark/09-membership: text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" content-desc="Последният звездите" 
SHOT hub/nightdark/10-year-big: text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като и
SHOT owner/phone-night-dark/13-reading-stats: text="Известия" text="Кои да получаваш: срокове, събития, новини" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" content-desc="Сподели годината" text="МОЕТО ЧЕТЕНЕ" text="30" text="книги тази година" text="Иван Вазо
SHOT owner/phone-night-dark/19-badges: content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел"
SHOT hub/nightdark/21-year-ago: text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025
SHOT hub/nightdark/22-next-book: text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5 раздела" text="Преди година четеше…" text="Демо заглавие (миналата година)" text="Друг автор" text="Взе я на 19 декември 2025 г." text="ПО ТВОЕТО ЧЕТЕНЕ" text="Следваща книга за теб" 
SHOT hub/nightdark/15b-goal-december: text="Книги по месеци" text="Цялата история" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се 
H-nightdark: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35rn_36x (API 36, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35rn_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 0 screens analysed, 0 dumps failed; totals 
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 14 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1759 мс, последен 1759 мс | Пълно показване: медиана 1759 мс, последно 1759 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1759 мс, последен 1759 мс" text="Пълно показване: медиана 1759 мс, последно 1759 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4330', '5808', '11575', '14178', '16116', '20309']): 932 in 128 groups
     148  W/Codec2Client: query -- param skipped: index = #.
     102  W/ColorUtils: expected specified color aspects (#:#:#:#)
      48  W/HWUI: Image decoding logging dropped!
      37  E/MediaCodec: Media Quality Service not found.
      37  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      32  E/yavorec.app.dev: Failed to query component interface for required system resources: #
      15  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
      14  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
      12  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
      12  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
      11  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
      10  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      10  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       8  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       8  W/BasicSecureTextField: 	at android.view.View.updateDisplayListIfDirty(View.java:#)
       8  W/BasicSecureTextField: 	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:#)
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       7  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/HWUI: Unknown dataspace #
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.measure-BRTryo#(LookaheadPassDelegate.kt:#)
       7  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutModifierNodeCoordinator$LookaheadDelegateForLayoutModifierNode.measure-BRTr
       7  W/BasicSecureTextField: 	at androidx.compose.ui.graphics.BlockGraphicsLayerModifier.measure-#p#s#s(GraphicsLayerModifier.kt:#)
contact sheets: 15 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['20309']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=45 total=75
== Davey: 5
   davey events=5 max=1194ms median=736ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35t_36x

```
part w35t_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
## T0. Tablet 1600x2560 px at density 320, the signed-in hub (devstamp) in landscape and portrait, rotation
installed devstamp: devDebug 1.2.55 22b505e (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2001500, w35-devstamp.py applied (demo reader Тихомир, renewal confirmed at once, flags, loan states, no FLAG_SECURE));  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 10322 ms
CONFIG light: 1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0; animator 1
LOGIN t: SIGNED IN: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" 
TABLET landscape: 2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1
## H-tablet-land. „Моето“ signed in (2560x1600 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 1): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT owner/tablet/01-hub-top: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" 
ROT hub-top-tablet-land: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT hub-top-tablet-land: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
ELEMENTS top-tablet-land (tablet-land, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✗"Карта" ✗"Книги" ✗Искам да прочета ✗Членство ✗Библиотеката · статус ✗Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✗Известия ✗Прочетени книги ✗Моят профил
ELEMENTS top-tablet-land donut „По раздели“: hidden
SHOT hub/tablet-land/02-today-overdue: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" 
SHOT owner/tablet/07-now-reading: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" 
ROT shelf-tablet-land: turned (1 → 0): front app; text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" 
ROT shelf-tablet-land: back (1): front app; text="Начало" text="Каталог" text="Моето" text="Новини" ; FATAL(any process)=0 of the app=0 ANR=0
H-tablet-land: FATAL(any process)=0 of the app=0 ANR=0
## H-tablet-port. „Моето“ signed in (1600x2560 px, density 320, font_scale 1.0, night no, app locale [bg-BG], rotation 0): every element, the „Днес“ states, the goal, the badges, the year band
FLAG demo-calm off: files/ datastore profileInstalled 
FLAG demo-soon off: files/ datastore profileInstalled 
FLAG demo-today off: files/ datastore profileInstalled 
FLAG demo-noloans off: files/ datastore profileInstalled 
FLAGS loans: []
SHOT owner/tablet-port/01-hub-top: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" 
ELEMENTS top-tablet-port (tablet-port, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS top-tablet-port donut „По раздели“: hidden
SHOT hub/tablet-port/02-today-overdue: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" 
SHOT owner/tablet-port/07-now-reading: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" 
SHOT hub/tablet-port/08-quick-actions: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДНЕС" text="1 книга е просрочена" text="Демо заглавие (просрочено)" text="просрочена с 3 дни" text="Моите книги" text="СЕГА ЧЕТА" content-desc="Всички заети книги" 
SHOT hub/tablet-port/09-membership: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочете
SHOT hub/tablet-port/10-year-big: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="просрочена" text="Демо заглавие (просрочено)" text="остават 2 дни" text="Демо заглавие (наближава срок)" text="остават 7 дни" text="Под игото" text="Карта" 
SHOT owner/tablet-port/13-reading-stats: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="Карта" text="Книги" text="Искам да прочета" text="Прочетени книги" text="Историята на четенето и подобни книги" text="Моят профил" text="Читателски данни" 
SHOT owner/tablet-port/19-badges: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="30" text="книги тази година" text="Иван Вазов" text="любим автор" text="11" text="месеца поред — рекорд" text="Книги по месеци" 
SHOT hub/tablet-port/21-year-ago: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочете
SHOT hub/tablet-port/22-next-book: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочете
SHOT hub/tablet-port/15b-goal-december: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="2026" text="Моята читателска година" text="Книгите ти, любимият автор и рекордният месец — като история на цял екран." text="30 книги" text="Виж историята" text="МОЕТО ЧЕТЕНЕ" text="30" 
H-tablet-port: FATAL(any process)=0 of the app=0 ANR=0
## G-tablet-port. The guest hub (signed out): sample card, three benefits, one „Вход“
SIGNOUT g-tablet-port: no „Изход“ in Моето: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" content-desc="30 книги за последните 12 месеца, най-много през октомври" text="6 седмици поред" text="Всяка седмица — поне една върната книга" text="Изчислено на телефона от историята ти — нищо не се изпраща." text="Цел за 2027" text="Колко книги искаш да прочетеш през 2027? Целта се пази само на телефона ти." text="Постави цел" text="Значки" text="Първа книга" text="10 книги" text="4 седмици подред" text="5 раздела" text="1 от 5
SHOT owner/tablet-port/25-guest-hub: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DEMO-0001" text="ДНЕС" 
ELEMENTS guest-tablet-port (tablet-port, after 10 swipes): ✓Днес ✓Всичко е наред|Срокът наближава|Просроч|просроч ✓Сега чета ✓"Карта" ✓"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✓Моята читателска година|Сподели годината ✓Моето четене ✓книги тази година|книга тази година ✓Цел за|Постави цел ✓Значки ✓Преди година четеше ✓Следваща книга за теб ✓Известия ✓Прочетени книги ✓Моят профил
ELEMENTS guest-tablet-port donut „По раздели“: hidden
GUEST tablet-port: benefits 0, title ABSENT, „Вход“ 0
LOGIN back-tablet-port: no 'Вход' on Моето: text="Начало" text="Каталог" text="Моето" text="Новини" text="Още" text="ДЕМО ДАННИ — само за разработка, не са реални" text="ЧИТАТЕЛСКА КАРТА" text="НЧ „Васил Левски – 1922“" text="Активно" text="Тихомир Демо Читател" text="Читателски № DE
## TR-tablet-rot. Rotation on every main screen (1.2.55-devstamp)
CAP tablet-rot/r-home-land: targets=17 MISSING=4 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-rot/r-home-port: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
CAP tablet-rot/r-home-land2: targets=17 MISSING=4 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=40 ellipsized=1 [Търси книга, новина, събитие…] | Начало · Каталог · Моето · Новини · Още · НЧ „Васил Левски – 1922“
ROTATE home: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-catalog-land: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=53 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-land2: targets=17 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-shelf-land: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-shelf-port: targets=51 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=20 | front: app | texts=57 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-shelf-land2: targets=47 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=17 | front: app | texts=54 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE shelf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-catalog-book-land: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=59 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-catalog-book-port: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | "Ох..." · Джиан, Филип · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP tablet-rot/r-catalog-book-land2: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=59 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE catalog-book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-book-land: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=59 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
CAP tablet-rot/r-book-port: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=23 ellipsized=0 | 12 -те вятъра · Гарфилд, Джудит и др. · Налична · Наличност към 14.12.2026 · Отдел: за възрастни · Затворено · отваря в понедел
CAP tablet-rot/r-book-land2: targets=26 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=59 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Търси навсякъде
ROTATE book: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-my-land: targets=14 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ДЕМО ДАННИ — само за разрабо
CAP tablet-rot/r-my-port: targets=19 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=39 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ДЕМО ДАННИ — само за разрабо
CAP tablet-rot/r-my-land2: targets=14 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=27 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · ДЕМО ДАННИ — само за разрабо
ROTATE my: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-news-land: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-news-port: targets=23 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=35 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-news-land2: targets=18 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=19 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE news: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-article-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-article-port: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Групата за народни танци при · СЪБИТИЕ  ·  25 юли 2026 г. · Групата за народни танци при · Групата за народни танци при · С много настроение, талант и · Нашите танцьори представиха 
CAP tablet-rot/r-article-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=31 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE article: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-events-land: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-events-port: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=73 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
CAP tablet-rot/r-events-land2: targets=21 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=47 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Новини
ROTATE events: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-event-leaf-land: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг · 18–23 декември 2026
CAP tablet-rot/r-event-leaf-port: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг · 18–23 декември 2026
CAP tablet-rot/r-event-leaf-land2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026 г.,  · Добави в календара · Маршрут · Виж публикацията · Коледа — Дядо Коледа пристиг · 18–23 декември 2026
ROTATE event-leaf: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-more-land: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-more-port: targets=22 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=36 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-more-land2: targets=18 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=32 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
ROTATE more: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-gallery-land: targets=28 MISSING=3 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=45 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Съобщения
CAP tablet-rot/r-gallery-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
CAP tablet-rot/r-gallery-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=22 ellipsized=0 | 9 снимки · Фотодокументална изложба · 4 снимки · Фолклорна група „Явор“ · 4 снимки · Клуб за народни танци
ROTATE gallery: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-album-land: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot/r-album-port: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
CAP tablet-rot/r-album-land2: targets=11 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Имаш стари снимки? Дари спом · Снимка 1 · Сградата на читалището в Яво · Фолклорен състав при читалищ · Хорът на сцена · 70-те години
ROTATE album: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-photo-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot/r-photo-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
CAP tablet-rot/r-photo-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=5 ellipsized=0 | Снимка 1 от 9 · Затвори · 1 / 9 · Сподели · Отвори в сайта
ROTATE photo: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-settings-land: targets=27 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=49 ellipsized=0 | Начало · Каталог · Моето · Новини · Още · Галерия
CAP tablet-rot/r-settings-port: targets=15 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=34 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
CAP tablet-rot/r-settings-land2: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=23 ellipsized=0 | ИЗГЛЕД · Тема · Както системата · Размер на текста · Стандартен · Палитра
ROTATE settings: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-contacts-land: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot/r-contacts-port: targets=10 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=37 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
CAP tablet-rot/r-contacts-land2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=25 ellipsized=0 | НЧ „Васил Левски – 1922“ · Обади се на читалището · Обади се · Изпрати имейл на читалището · Имейл · Покажи читалището на картата
ROTATE contacts: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-search-land: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot/r-search-port: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
CAP tablet-rot/r-search-land2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=9 ellipsized=1 [Книги, автори, новини, събития] | Всички · Книги · Новини · Събития · Страници · Какво търсиш?
ROTATE search: front app; FATAL(any process)=0 of the app=0 ANR=0
CAP tablet-rot/r-scanner-land: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot/r-scanner-port: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
CAP tablet-rot/r-scanner-land2: targets=3 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=8 ellipsized=0 | Въведи номера на ръка · Скенерът на баркодове идва с · ISBN-ът (10 или 13 цифри под · ISBN или инвентарен номер · Отказ · Търси
ROTATE scanner: front app; FATAL(any process)=0 of the app=0 ANR=0
ROTATIONS tablet-rot: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35t_36x (API 36, 1.2.55-devstamp): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35t_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 54 screens analysed, 0 dumps failed; totals MISSING=25 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=63
== MISSING: 15 distinct
   View@[1738,1478][1935,1600]  [2 screens: r-home-land, r-home-land2]
   View@[1935,1478][2132,1600]  [2 screens: r-home-land, r-home-land2]
   View@[2132,1478][2330,1600]  [2 screens: r-home-land, r-home-land2]
   View@[2330,1478][2528,1600]  [2 screens: r-home-land, r-home-land2]
   View@[329,1478][605,1574]  [2 screens: r-my-land, r-my-land2]
   View@[629,1478][906,1574]  [2 screens: r-my-land, r-my-land2]
   View@[930,1478][1207,1574]  [2 screens: r-my-land, r-my-land2]
   View@[329,1274][1041,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1073,1274][1785,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1817,1274][2528,1536]  [2 screens: r-news-land, r-news-land2]
   View@[1273,1460][1676,1556]  [1 screens: r-gallery-land]
   View@[1700,1460][2102,1556]  [1 screens: r-gallery-land]
   View@[2126,1460][2528,1556]  [1 screens: r-gallery-land]
   View@[329,176][1207,185]  [1 screens: r-settings-land]
   View@[329,1529][1207,1600]  [1 screens: r-settings-land]
== SMALL: 15 distinct
   '12 -те вятъра, Гарфилд, Джудит'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Аз обичам Ню Йорк, Келк, Линдз'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Ако върнеш времето назад, Потъ'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Алтъна, Никова, Ивелина'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Анатомът, Андахази, Федерико'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Безсрамна добродетел, Робъртс,'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Белият звездите, Диана Христов'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Белият здрача, Мартин Тонев'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Белият изгрева, Георги Тодоров'  [3 screens: r-shelf-land, r-shelf-land2, r-shelf-port]
   'Инвентарен номер 399666'  [3 screens: r-catalog-book-land, r-catalog-book-land2, r-catalog-book-port]
   'Инвентарен номер 399560'  [3 screens: r-book-land, r-book-land2, r-book-port]
   'Белият морето, Радост Георгиев'  [2 screens: r-shelf-land, r-shelf-land2]
contact sheets: 15 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2645 мс, последен 2645 мс | Пълно показване: медиана 2645 мс, последно 2645 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2645 мс, последен 2645 мс" text="Пълно показване: медиана 2645 мс, последно 2645 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4192', '6170', '7034', '12793', '21964']): 1806 in 150 groups
     532  W/Codec2Client: query -- param skipped: index = #.
     403  W/ColorUtils: expected specified color aspects (#:#:#:#)
     138  E/MediaCodec: Media Quality Service not found.
     138  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
     133  E/yavorec.app.dev: Failed to query component interface for required system resources: #
     125  W/HWUI: Image decoding logging dropped!
      10  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_HIDE_ANIMATION::#@#@org.chyavorec.app.dev>
       9  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       9  W/FrameTracker: Missed SF frame:JANK_COMPOSER, #, #, CUJ=J<IME_INSETS_SHOW_ANIMATION::#@#@org.chyavorec.app.dev>
       7  W/yavorec.app.dev: Suspending all threads took: #.#ms
       6  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       6  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.internal.ComposableLambdaImpl.invoke(ComposableLambda.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.ui.layout.LayoutNodeSubcompositionsState.subcompose(SubcomposeLayout.kt:#)
       6  W/BasicSecureTextField: 	at androidx.compose.runtime.snapshots.SnapshotStateObserver.observeReads(SnapshotStateObserver.kt:#)
       5  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       5  W/HWUI: Unknown dataspace #
       5  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       4  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/AMessage: failed to deliver message as target handler # is gone.
       4  W/BasicSecureTextField: 	at androidx.compose.material#.ScaffoldKt$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.InnerNodeCoordinator$LookaheadDelegateImpl.measure-BRTryo#(InnerNodeCoordinator.k
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasureBlock$lambda$#(LookaheadPassDelegate.kt:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate$$ExternalSyntheticLambda#.invoke(D#$$SyntheticClass:#)
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.performMeasure-BRTryo#$androidx_compose_ui_ui(LookaheadPass
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LayoutNodeLayoutDelegate.performLookaheadMeasure-BRTryo#$androidx_compose_ui_ui(L
       4  W/BasicSecureTextField: 	at androidx.compose.ui.node.LookaheadPassDelegate.remeasure-BRTryo#(LookaheadPassDelegate.kt:#)
contact sheets: 16 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['21964']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 7
   skipped-frames events=7 max=55 total=253
== Davey: 21
   davey events=21 max=1668ms median=809ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w35u_36x

```
part w35u_36x; APK: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
base APK: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.55 22b505e built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001500; update manifest: the real one (releases/latest) size 5312375 bytes
installed:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
## U0. Install 1.2.54 (1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app) — fresh; bells, want list, Шевица, a self card? (guest)
installed base: 1.2.54 4f3b0eb built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001400; update manifest: the real one (releases/latest) size 5253695;  versionCode=2001400 minSdk=26 targetSdk=37  versionName=1.2.54 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 4030 ms
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 15 януари 2027 г., Св · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027 г., Св. Гавриил Лесновски, след 27 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по
WANT: 399560 added
WANT: 312 added
PALETTE on 1.2.54: current (under „Палитра“) [Шевица]; selected option ['Шевица']
## U2. adb install -r of 1.2.55, the first launch, „Моето“
adb install -r: Success; now:  versionCode=2001500 minSdk=26 targetSdk=37  versionName=1.2.55 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Добър вечер" content-desc="Лента за търсене" text="Търси книга, новина, събитие…" content-desc="Сканирай баркод" text="1
SHOT hub/upgraded/upgraded-guest-hub: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text="Вход" text="Читателският ном
ELEMENTS upgraded (upgraded, after 10 swipes): ✗Днес ✗Всичко е наред|Срокът наближава|Просроч|просроч ✗Сега чета ✓"Карта" ✗"Книги" ✓Искам да прочета ✓Членство ✓Библиотеката · статус ✓Читалището ·  ✗Моята читателска година|Сподели годината ✗Моето четене ✗книги тази година|книга тази година ✗Цел за|Постави цел ✗Значки ✗Преди година четеше ✗Следваща книга за теб ✓Известия ✗Прочетени книги ✗Моят профил
ELEMENTS upgraded donut „По раздели“: hidden
UPGRADE bell Силивистри: SET (expected SET)
WANT list on 1.2.55: content-desc="Примерна читателска карта с име, номер и баркод" text="Така ще изглежда картата ти" text="Твоята читателска карта — в телефона" text="Сроковете на книгите ти и удължаване с едно докосване" text="Напомняне, преди да изтече срокът" text="Прочетените книги и твоята читателска година" text
UPGRADE palette: current (under „Палитра“) [Шевица]; selected option ['Шевица'] (expected Шевица)
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w35u_36x (API 36, 1.2.55): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w35u_36x app FATAL blocks: 0; ANR of the app: 0
A11Y AGG: 1 screens analysed, 0 dumps failed; totals MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0
== MISSING: 0 distinct
== SMALL: 0 distinct
== SAME-LABEL: 0 distinct
== DOUBLE: 0 distinct
contact sheets: 4 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.55 (2001500) | Профил: чака | Първи старт след обновяването | Първи кадър 2043 мс, пълно показване 2511 мс | Преди това · Версия 1.2.54 (2001400) | Студен старт · 1 | Първи кадър: медиана 1899 мс, последен 1899 мс | Пълно показване: медиана 1899 мс, п
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.55 (2001500)" text="Профил: чака" text="Първи старт след обновяването" text="Първи кадър 2043 мс, пълно показване 2511 мс" text="Преди това · Версия 1.2.54 (2001400)" text="Студен старт · 1" text="Първи кадър: медиана 1
APP W/E lines (pids ['4440', '6574']): 161 in 22 groups
      48  W/Codec2Client: query -- param skipped: index = #.
      33  W/ColorUtils: expected specified color aspects (#:#:#:#)
      15  W/HWUI: Image decoding logging dropped!
      12  E/MediaCodec: Media Quality Service not found.
      12  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      12  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       4  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       2  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=zg#@fa#f#e
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#c#-#-#d#-#bf#-f#b#b#, generation=#)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object n#.t(java.lang.Object)
       1  W/AMessage: failed to deliver message as target handler # is gone.
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=gi#@ecf#
       1  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void il#.l()(r#-map-id-d#f#dd#b#ff#f#dc#c
contact sheets: 5 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4440', '6574']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 6
   skipped-frames events=6 max=48 total=229
== Davey: 19
   davey events=19 max=1343ms median=798ms
== NativeLink: 2
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

