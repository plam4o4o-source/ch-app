# Check of 1.2.61 2d576661 (wave41/integ: news every ~2 h inside MessagePollWorker) — release 1.2.58 (7cad1cec) for the size only

Emulator check of 1.2.61 (wave41/integ 2d576661): new-article notifications are checked about every 2 hours by day
inside MessagePollWorker, quiet 21:00–8:00 device time. devDebug only. `/data/news.json` and `/data/app-messages.json`
are answered INSIDE the app (w41-devstamp.py: TestSiteFake — an application interceptor with an ETag and 304 for a
matching If-None-Match; TestSiteGuard — a network interceptor that blocks and counts any request to them); the files
are written into the app's files/ with run-as before the first start. Everything else is the public site, read-only.
The clock is moved as root; the one-time MessagePollWorker job is run with `cmd jobscheduler run -f` (its delay is
elapsed time). Device time zone GMT.

- `w41n_36x` — first check only remembers; +2 h 05 min → one „Нова публикация“ and the tap; 22:30 nothing, 08:05 once;
  a new site message still notifies; the fake-site log, the guard count, the next-run delay as JobScheduler holds it.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 51783877364 @ 3b1d0de). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w41n_36x | COMPLETE; part=w41n_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest)
devDebug 1.2.61 2d57666 (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2002100, w41-devstamp.py (fake site: news.json / app-messages.json answered inside the app + guard; yavora demo: /api/javora answered inside the app, the network guard; no FLAG_SECURE, demo reader Тихомир))
1.2.61 2d57666 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002100; update manifest: the real one (releases/latest)
app-base.apk 5456252 bytes
app-devstamp.apk 33421671 bytes
app.apk 6170764 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4633780 | 9062792
res | 997412 | 3375359
resources.arsc | 446268 | 446268
assets/dexopt | 24211 | 24211
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 6025 | 27472
META-INF | 847 | 1288
TOTAL (entries) | 6130534 | 12988334

### APK size, 1.2.61 against 1.2.58 (same build setup)

group | 1.2.58 (bytes, compressed) | 1.2.61 | delta
---|---|---|---
dex | 4460726 | 4633780 | +173054
res (other) | 498378 | 997412 | +499034
resources.arsc | 409828 | 446268 | +36440
assets | 23898 | 24211 | +313
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5929 | 6025 | +96
META-INF | 847 | 847 | +0
APK file | 5456252 | 6170764 | +714512 (+697.8 KiB, +13.10 %)
without lib/x86_64 (the shipped ABIs) | | | +714512 (+697.8 KiB)

## w41n_36x

```
part w41n_36x; APK: 1.2.61 2d57666 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002100; update manifest: the real one (releases/latest) size 6170764 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.61 2d57666 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002100; update manifest: the real one (releases/latest) size 6170764 bytes
installed:  versionCode=2002100 minSdk=26 targetSdk=37  versionName=1.2.61 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
FAKE fake-site: 2 bytes on the device (2 local)
FAKE fake-news.json: 1650 bytes on the device (1650 local)
FAKE fake-messages.json: 161 bytes on the device (161 local)
## S1. 28.12.2026 ~10:00: first start, „Новини“ on; the first check only remembers the articles
CLOCK → 122809582026.00: device Mon Dec 28 09:58:05 UTC 2026
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5472 ms
SWITCH Новини: checked=true selected=false bounds=[0,757][1080,946]; Съобщения checked=true selected=false bounds=[0,516][1080,757]
WM s1-first-before: 66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 0 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;c7b27d39-1b99-4ed9-a60b-cc927f4efe69 MessagePollWorker 3 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;
RUN s1-first: job 3 [] → Could not find job 3 in package org.chyavorec.app.dev / user 0 at device 10:00:31
WM s1-first-after: 66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 0 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;c7b27d39-1b99-4ed9-a60b-cc927f4efe69 MessagePollWorker 3 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;
AFTER s1-first: fake-site [GET /data/app-messages.json 200;GET /data/news.json 200;]; news posts 0 → 0; message posts 0 → 0; leak 0; next job 3 []
FIRST CHECK: news posts 0 (must be 0 — only remembered); fake-site log [GET /data/app-messages.json 200;GET /data/news.json 200;]
## S2. A new article; the clock +2 h 05 min → one „Нова публикация“, the tap opens the article
FAKE fake-news.json: 2250 bytes on the device (2250 local)
CLOCK → 122812052026.00: device Mon Dec 28 12:05:02 UTC 2026
WM s2-new-before: 66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 0 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;c7b27d39-1b99-4ed9-a60b-cc927f4efe69 MessagePollWorker 3 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;
RUN s2-new: job 3 [] → Could not find job 3 in package org.chyavorec.app.dev / user 0 at device 12:05:07
WM s2-new-after: 66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 0 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;d8bd0329-4eac-4eb8-b83d-1fe1ffacf87c MessagePollWorker 7 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;
AFTER s2-new: fake-site [GET /data/news.json 200;GET /data/app-messages.json 200;GET /data/news.json 200;]; news posts 1 → 1; message posts 0 → 0; leak 0; next job 7 []
NEWS NOTICE s2: title=[Нова публикация] text=[Нова тестова публикация 1 — концерт в читалището] bigText=[Нова тестова публикация 1 — концерт в читалището] actions=['Сподели'] picture=no template=BigTextStyle channel=news vis=PUBLIC publicVersion=no timeout=PT72H when=2026-12-28 12:05:03 (runner TZ) records=1
SHADE s2: [text="Нова публикация" text="Нова тестова публикация 1 — концерт в читалището" ]
TAP s2: front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; article title on the screen YES; [text="СЪБИТИЕ  ·  28 декември 2026 г." text="Нова тестова публикация 1 — концерт в читалището" text="Нова тестова публикация 1 — концерт в читалището." text="Тестов текст само за проверката на известията (v161check)." content-desc="Режим за]
## S3. Another article at 22:30 (quiet hours): nothing at night; at 08:05 next morning it comes once
FAKE fake-news.json: 2817 bytes on the device (2817 local)
CLOCK → 122822302026.00: device Mon Dec 28 22:30:02 UTC 2026
WM s3-night-before: 66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 0 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;45c49089-efc8-4cc6-b800-cdcdb0280e97 MessagePollWorker 9 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;
RUN s3-night: job 9 [] → Could not find job 9 in package org.chyavorec.app.dev / user 0 at device 22:30:07
WM s3-night-after: 2c1abdc9-1cf7-4744-802f-3a64d2299ff4 MessagePollWorker 11 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 12 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;
AFTER s3-night: fake-site [GET /data/app-messages.json 200;GET /data/news.json 200;GET /data/app-messages.json 200;]; news posts 1 → 1; message posts 0 → 0; leak 0; next job 11 []
CLOCK → 122908052026.00: device Tue Dec 29 08:05:02 UTC 2026
WM s3-morning-before: 2c1abdc9-1cf7-4744-802f-3a64d2299ff4 MessagePollWorker 11 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 12 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;
RUN s3-morning: job 11 [] → Could not find job 11 in package org.chyavorec.app.dev / user 0 at device 08:05:07
WM s3-morning-after: 6b9964b1-df1b-4a1f-9ef5-52283c8aed66 MessagePollWorker 15 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 12 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;
AFTER s3-morning: fake-site [GET /data/app-messages.json 200;GET /data/app-messages.json 200;GET /data/news.json 200;]; news posts 2 → 2; message posts 0 → 0; leak 0; next job 15 []
NEWS NOTICE s3: title=[Нова публикация] text=[Нова тестова публикация 2 — вечерна новина] bigText=[Нова тестова публикация 2 — вечерна новина] actions=['Сподели'] picture=no template=BigTextStyle channel=news vis=PUBLIC publicVersion=no timeout=PT72H when=2026-12-29 08:05:03 (runner TZ) records=1
SHADE s3: [text="Нова публикация" text="Нова тестова публикация 2 — вечерна новина" ]
WM s3-again-before: 6b9964b1-df1b-4a1f-9ef5-52283c8aed66 MessagePollWorker 15 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 12 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;
RUN s3-again: job 15 [] → Could not find job 15 in package org.chyavorec.app.dev / user 0 at device 08:05:37
WM s3-again-after: 6b9964b1-df1b-4a1f-9ef5-52283c8aed66 MessagePollWorker 15 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 12 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;
AFTER s3-again: fake-site [GET /data/app-messages.json 200;GET /data/app-messages.json 200;GET /data/news.json 200;]; news posts 2 → 2; message posts 0 → 0; leak 0; next job 15 []
## S4. Site messages: a new message in app-messages.json still notifies
FAKE fake-messages.json: 345 bytes on the device (345 local)
CLOCK → 122915002026.00: device Tue Dec 29 15:00:02 UTC 2026
WM s4-message-before: 6b9964b1-df1b-4a1f-9ef5-52283c8aed66 MessagePollWorker 15 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 12 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;
RUN s4-message: job 15 [] → Could not find job 15 in package org.chyavorec.app.dev / user 0 at device 15:00:07
WM s4-message-after: 5e6d84ad-9022-43e6-93f1-54b08aeff5a0 MessagePollWorker 20 ENQUEUED message-poll-next org.chyavorec.app.messages.MessagePollWorker ;66f643c8-35fc-4188-8a52-7025d7fbba95 PeriodicSyncWorker 12 ENQUEUED periodic-sync org.chyavorec.app.notifications.PeriodicSyncWorker ;
AFTER s4-message: fake-site [GET /data/news.json 200;GET /data/app-messages.json 200;GET /data/news.json 304;]; news posts 2 → 2; message posts 1 → 1; leak 0; next job 20 []
MESSAGE NOTICE: NOTIF id=44224 tag=null channel=messages title=[Тестово съобщение 2 — ново] text=[Ново тестово съобщение (v161check).] bigText=[Ново тестово съобщение (v161check).] actions=[] NOTIF total for org.chyavorec.app.dev: 2 
SAFETY: requests to news.json / app-messages.json that reached the network: 0 (must be 0); answered inside the app: 9
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w41n_36x (API 36, 1.2.61): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w41n_36x app FATAL blocks: 0; ANR of the app: 0
12-25 12:28:13.726   646  3074 E ActivityManager: ANR in com.google.android.gms.persistent
12-25 12:28:13.726   646  3074 E ActivityManager: PID: 1367
12-25 12:28:13.726   646  3074 E ActivityManager: Reason: Broadcast of Intent { act=android.intent.action.SIM_STATE_CHANGED flg=0x15000010 xflg=0x4 cmp=com.google.android.gms/.chimera.GmsIntentOperationService$PersistentTrustedReceiver (has
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.61 (2002100) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 2121 мс, последен 2121 мс | Пълно показване: медиана 2121 мс, последно 2121 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.61 (2002100)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 2121 мс, последен 2121 мс" text="Пълно показване: медиана 2121 мс, последно 2121 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4547', '7613']): 97 in 33 groups
      16  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      16  W/Codec2Client: query -- param skipped: index = #.
      11  W/ColorUtils: expected specified color aspects (#:#:#:#)
       8  W/HWUI: Image decoding logging dropped!
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       4  E/MediaCodec: Media Quality Service not found.
       4  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       4  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/yavorec.app.dev: Suspending all threads took: #.#ms
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of long okio.Timeout.deadlineNanoTime() took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Verification of java.lang.Object androidx.datastore.preferences.protobuf.GeneratedMessageLite.newMessageInfo(a
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.app.messages.MessagePollWorker.poll(org.chyavorec.app.di.AppCon
       1  W/yavorec.app.dev: Verification of void androidx.datastore.preferences.protobuf.ExtensionSchemas.<clinit>() took #.#ms (#.# bytec
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.screens.home.HomeScreenKt.HeroPoster-DzVHIIc(java.lang.String, float
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.screens.home.HomeScreenKt.HomeScreen(kotlin.jvm.functions.Function#,
       1  W/yavorec.app.dev: Verification of java.util.List org.chyavorec.app.ui.screens.home.HomeScreenKt.quickActions(org.chyavorec.app.u
       1  W/yavorec.app.dev: Verification of void okhttp#.internal.http#.Settings.<clinit>() took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#ea#-e#f#-#ee-bb#d-a#a#dfede#d, generation=#)
       1  W/yavorec.app.dev: Verification of int org.chyavorec.data.catalog.ReadingRecommender.authorScore(org.chyavorec.domain.model.Catal
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7613']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=46 total=88
== Davey: 2
   davey events=2 max=1105ms median=920ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

