# Check of wave 40 a3433eed (wave40/integ: greeting cards, the 8:00 notice) against release 1.2.58 (7cad1cec)

Emulator check of wave 40 (wave40/integ a3433eed): greeting cards („Честитки“) and the 8:00 notice „Празници и имени
дни“. Only the devDebug build (org.chyavorec.app.dev, no FLAG_SECURE) is used. The device clock is moved as root
(`settings put global auto_time 0`, `date`, TIME_SET), the editor is opened through the app's own non-exported link
entry (`day/<date>/greeting`, as the notice does). Nothing is sent anywhere: no sign-in, no form, no e-mail; „Сподели“
only opens the system share sheet. Times in the logs are the device's (GMT).

- `w40n_26` / `w40n_35` / `w40n_36x` — the notice (times of posting, the alarms, picture, buttons, lock screen, taps,
  no second notice, the next day, framework restart, Doze on 35 / 36, quiet day); API 26: the card render time.
- `w40p_36x` — Settings › Известия, „Моите хора“, „от твоя списък“, the lock screen.
- `w40e_36x` — the editor (light), the shared file. `w40d_35` — dark, large font, English.

## Runs and parts

debug/w30-check (runs in runs.txt, latest 51613458423 @ 7357b51). google_apis x86_64, -gpu swangle_indirect (software GPU), pixel_6 1080x2400 at 420 dpi; part names ending in 26 — API 26, in 33 — API 33, in 36x — API 36. Screenshots are JPEG; shots/owner/ full size, shots/anim/ the picks of each recording at 1/3 size; sheets/ = one contact sheet per recording (~2 frames a second + the frames of the motion). Per part: summary.txt (the log), shots/, raw.tgz (uiautomator dumps), crashes*.txt (retraced with the mapping of the part's build).

| part | status |
|---|---|
| w40d_35 | COMPLETE; part=w40d_35 target=google_apis api=35 gpu=swangle_indirect emulator-step=success |
| w40e_36x | COMPLETE; part=w40e_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w40g_36x | COMPLETE; part=w40g_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w40n_26 | COMPLETE; part=w40n_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w40n_35 | COMPLETE; part=w40n_35 target=google_apis api=35 gpu=swangle_indirect emulator-step=success |
| w40n_36x | COMPLETE; part=w40n_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w40p_36x | COMPLETE; part=w40p_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w40q_26 | COMPLETE; part=w40q_26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w40q_35 | COMPLETE; part=w40q_35 target=google_apis api=35 gpu=swangle_indirect emulator-step=success |
| w40q_36x | COMPLETE; part=w40q_36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest)
devDebug 1.2.60 f88281b (org.chyavorec.app.dev, demo sign-in DEMO-0001, shared debug key, versionCode 2002000, w39-devstamp.py (yavora demo: /api/javora answered inside the app, the network guard; no FLAG_SECURE, demo reader Тихомир))
1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest)
app-base.apk 5456252 bytes
app-devstamp.apk 33405287 bytes
app.apk 6165788 bytes
helper.apk 25115 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4628836 | 9058500
res | 997412 | 3375359
resources.arsc | 446268 | 446268
assets/dexopt | 24176 | 24176
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 6025 | 27472
META-INF | 846 | 1288
TOTAL (entries) | 6125554 | 12984007

### APK size, wave 40 against 1.2.58 (same build setup)

group | 1.2.58 (bytes, compressed) | wave40 | delta
---|---|---|---
dex | 4460726 | 4628836 | +168110
res (other) | 498378 | 997412 | +499034
resources.arsc | 409828 | 446268 | +36440
assets | 23898 | 24176 | +278
lib/arm64-v8a | 8498 | 8498 | +0
lib/x86_64 | 6970 | 6970 | +0
lib/armeabi-v7a | 6523 | 6523 | +0
other | 5929 | 6025 | +96
META-INF | 847 | 846 | -1
APK file | 5456252 | 6165788 | +709536 (+692.9 KiB, +13.00 %)
without lib/x86_64 (the shipped ABIs) | | | +709536 (+692.9 KiB)

## w40d_35

```
part w40d_35; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 15 sdk 35; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3194 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## E1. The editor (dark): 25.12 (Празник / Имен ден), 27.12 (names, personal line, share), 22.12 (Имен ден / Сезон), 01.01.2027, 02.05.2027, 06.05.2027, 17.12.2027
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
EDITOR 2026-12-25: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
EDITOR 2026-12-25 name day: [content-desc="Преглед на картичката: Честит имен ден!. Нека радостта, родена днес, свети в дома ви през цялата година!. Името Христо идва от гръцкото „Христос“ — „помазаник“. Именният му ден е на самото Рождество Христово. Празнуват Христо, Христина, Емил, Младен, Радослав, Радослава и други"]; chips []
CLOCK → 122710002026.00: device Sun Dec 27 10:00:02 UTC 2026
EDITOR 2026-12-27: opened yes; kinds []; preview [content-desc="Преглед на картичката: Честит Стефановден!. Името Стефан идва от гръцката дума за „венец“. Носете го със здраве и радост!. Св. първомъченик и архидякон Стефан — третият ден на Коледа. Празнуват Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други"]
EDITOR 2026-12-27 chips: [text="Буквата на картичката" text="" text="" text="Стефан" text="" text="" text="Стефка" text="" text="" text="Стефания" text="" text="" text="Стоян" text="" text="" text="" text="" text="Сподели картичката" text="" ]
IME now: org.pc.helper/.Ime
SHARE dark-27-12: system sheet after 3039 ms (tap → sheet in front, incl. the card render; adb overhead ~0.1–0.3 s); front com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher; [text="Sharing image" text="Честит Стефановден!&#10;Името Стефан идва от гръцката дума за „венец“. Носете го със здраве и радост!&#10;Имен ден: Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав, Венч]
SHARED FILE dark-27-12: cache/share/chyavorec-greeting-nameday-1798365638288.jpg, 256740 bytes, 65536x4293001688
CLOCK → 122110002026.00: device Mon Dec 21 10:00:02 UTC 2026
EDITOR 2026-12-21: opened yes; kinds [text="Имен ден" text="Сезон" ]; preview [content-desc="Преглед на картичката: Честит имен ден!. Нека и в най-късите дни край вас е светло — от обич и добри хора!. Св. мъченица Юлиания живяла в Никомидия, в Мала Азия. Почитаме я на 21 декември, дни преди Коледа. Празнуват Юлиана, Юлияна, Юлиян, Юлиан"]
EDITOR 2026-12-21 season: [content-desc="Преглед на картичката: Светла зима!. Оттук нататък денят расте — нека светлината и топлината растат и във вашия дом!. Днес е зимното слънцестоене — най-късият ден в годината, у нас около 9 часа. Започва астрономическата зима"]
CLOCK → 010110002027.00: device Fri Jan  1 10:00:02 UTC 2027
EDITOR 2027-01-01: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Сурва, весела година!. Сурва, сурва година, весела година!&#10;Златен клас на нива, червена ябълка в градина.&#10;Живо-здраво догодина, догодина, до амина!. На 1 януари, Васильовден, най-малките сурвакат близките си с украсена дрянова сурвачка — за здраве през годината"]
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
## E2. Dark: the 8:00 notice of 06.01.2027 (run 1: 27.12 was already shown at 10:00 when the editor moved the clock there)
CLOCK → 010607592027.00: device Wed Jan  6 07:59:03 UTC 2027
NOTICE 06.01-dark: APPEARED at device 08:00:02 (after 59 s of waiting); posts so far 4; enqueue event [01-06 08:00:01.006]
NOTICE 06.01-dark detail: title=[Днес е Йордановден] text=[Честит празник Богоявление! Изпрати на близките си честитка от Яворец. Имен ден имат Йордан, Йорданка, Божидар, Богдан, Боян, Бояна и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M59.048S when=2027-01-06 08:00:01 (runner TZ) records=1
## E3. Large font (1.5), light: the editor of 25.12
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
EDITOR 2026-12-25: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
EDITOR 2026-12-25 name day: [content-desc="Преглед на картичката: Честит имен ден!. Нека радостта, родена днес, свети в дома ви през цялата година!. Името Христо идва от гръцкото „Христос“ — „помазаник“. Именният му ден е на самото Рождество Христово. Празнуват Христо, Христина, Емил, Младен, Радослав, Радослава и други"]; chips []
## E4. English: the editor of 27.12, the day sheet and the 8:00 notice of 01.01.2027
CLOCK → 122710002026.00: device Sun Dec 27 10:00:02 UTC 2026
EDITOR 2026-12-27: opened NO; kinds []; preview []
DAY SHEET EN 27.12: [content-desc="Close sheet" content-desc="Drag handle" text="SUNDAY, 27 DECEMBER 2026" text="St Stephen’s Day" text="Name day" text="Stefan, Stefka, Stefania, Stoyan, Stoyanka, Stanislav, Vencho, Ventsislav, Ventsislava, Zapryan, Stamen, Stamena, Stan, Stana, Stane, Stanimir, Stanimira, Stanislava, S]
CLOCK → 010707592027.00: device Thu Jan  7 07:59:02 UTC 2027
NOTICE 07.01-en: APPEARED at device 08:00:02 (after 59 s of waiting); posts so far 5; enqueue event [01-07 08:00:01.102]
NOTICE 07.01-en detail: title=[Today is St John’s Day] text=[Name day: Ivan, Ivanka, Ivaylo, Yoan, Vanya, Zhana and others. Send them a greeting card.] bigText=[-] actions=['Send a card', 'All names'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.999S when=2027-01-07 08:00:01 (runner TZ) records=1
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40d_35 (API 35, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w40d_35 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1451 мс, последен 1451 мс | Пълно показване: медиана 1451 мс, последно 1451 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1451 мс, последен 1451 мс" text="Пълно показване: медиана 1451 мс, последно 1451 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4260', '6856', '7288']): 204 in 48 groups
     127  E/HeifDecoderImpl: getSize: not supported!
      12  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       5  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       5  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/HWUI: Unknown dataspace #
       3  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object kotlin.SynchronizedLazyI
       3  W/JobService: onNetworkChanged() not implemented in androidx.work.impl.background.systemjob.SystemJobService. Must override 
       2  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       2  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  W/ziparchive: Unable to open '/data/app/~~zZeCgnVR#Dy#TrazfhLv#g==/org.chyavorec.app.dev-yHJnUVEXgSL_dE-#kKVH#A==/base.dm': 
       2  W/yavorec.app.dev: Accessing hidden method Landroid/os/SystemProperties;->addChangeCallback(Ljava/lang/Runnable;)V (unsupported, 
       2  W/g.chyavorec.app: Missing inline cache for void bg#.u()
       1  W/yavorec.app.dev: Verification of void okio.ByteString.<init>(byte[]) took #.#ms (#.# bytecodes/s) (#B approximate peak alloc)
       1  W/yavorec.app.dev: Verification of androidx.graphics.shapes.RoundedPolygon androidx.graphics.shapes.ShapesKt.rectangle(androidx.g
       1  W/yavorec.app.dev: Verification of boolean androidx.metrics.performance.DelegatingFrameMetricsListener$Companion.addDelegateToWin
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#df#-be#-#-aec#-#c#f#, generation=#)
       1  W/yavorec.app.dev: Verification of void org.chyavorec.data.repository.SiteRepository.<init>(org.chyavorec.domain.service.SiteCont
       1  W/yavorec.app.dev: Verification of java.util.List org.chyavorec.domain.occasion.HolidayCalendar.occasionsOn(java.time.LocalDate, 
       1  W/yavorec.app.dev: Verification of void org.jsoup.parser.TreeBuilder.trackNodePosition(org.jsoup.nodes.Node, boolean) took #.#ms 
       1  W/yavorec.app.dev: Verification of void coil#.network.ConcurrentRequestStrategy.<clinit>() took #.#ms (#.# bytecodes/s) (#B appro
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#ccc#
       1  W/yavorec.app.dev: Accessing hidden method Landroid/view/ViewTreeObserver;->dispatchOnScrollChanged()V (unsupported, reflection, 
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@#a#ca#c
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at coil#.disk.DiskLruCache$Snapshot coil#.di
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#f#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#cd#ce
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#bf#ea
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@#b#
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7288']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=48 total=48
== Davey: 2
   davey events=2 max=1216ms median=1102ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w40e_36x

```
part w40e_36x; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2769 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## E1. The editor (light): 25.12 (Празник / Имен ден), 27.12 (names, personal line, share), 22.12 (Имен ден / Сезон), 01.01.2027, 02.05.2027, 06.05.2027, 17.12.2027
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
EDITOR 2026-12-25: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
EDITOR 2026-12-25 name day: [content-desc="Преглед на картичката: Честит имен ден!. Нека радостта, родена днес, свети в дома ви през цялата година!. Името Христо идва от гръцкото „Христос“ — „помазаник“. Именният му ден е на самото Рождество Христово. Празнуват Христо, Христина, Емил, Младен, Радослав, Радослава и други"]; chips []
CLOCK → 122710002026.00: device Sun Dec 27 10:00:02 UTC 2026
EDITOR 2026-12-27: opened yes; kinds []; preview [content-desc="Преглед на картичката: Честит Стефановден!. Името Стефан идва от гръцката дума за „венец“. Носете го със здраве и радост!. Св. първомъченик и архидякон Стефан — третият ден на Коледа. Празнуват Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други"]
EDITOR 2026-12-27 chips: [text="Буквата на картичката" text="" text="" text="Стефан" text="" text="" text="Стефка" text="" text="" text="Стефания" text="" text="" text="Стоян" text="" text="" text="" text="" text="Сподели картичката" text="" ]
IME now: org.pc.helper/.Ime
SHARE light-27-12: system sheet after 2973 ms (tap → sheet in front, incl. the card render; adb overhead ~0.1–0.3 s); front com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher; [text="Sharing image" text="Честит Стефановден!&#10;Името Стефан идва от гръцката дума за „венец“. Носете го със здраве и радост!&#10;Имен ден: Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав, Венч]
SHARED FILE light-27-12: cache/share/chyavorec-greeting-nameday-1798365637504.jpg, 256757 bytes, 65536x4293001688
CLOCK → 122110002026.00: device Mon Dec 21 10:00:02 UTC 2026
EDITOR 2026-12-21: opened NO; kinds []; preview []
EDITOR 2026-12-21 season: [content-desc="Преглед на картичката: Светла зима!. Оттук нататък денят расте — нека светлината и топлината растат и във вашия дом!. Днес е зимното слънцестоене — най-късият ден в годината, у нас около 9 часа. Започва астрономическата зима"]
CLOCK → 122210002026.00: device Tue Dec 22 10:00:02 UTC 2026
EDITOR 2026-12-22: opened yes; kinds []; preview [content-desc="Преглед на картичката: Честит имен ден!. Името Анастасия означава „възкресение“. Нека всеки ден ви носи ново начало!. Св. Анастасия носела храна и дрехи на затворниците и лекувала болни. Затова е почитана и от лекари и аптекари. Празнуват Анастасия, Ася, Сийка, Сия"]
CLOCK → 010110002027.00: device Fri Jan  1 10:00:02 UTC 2027
EDITOR 2027-01-01: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Сурва, весела година!. Сурва, сурва година, весела година!&#10;Златен клас на нива, червена ябълка в градина.&#10;Живо-здраво догодина, догодина, до амина!. На 1 януари, Васильовден, най-малките сурвакат близките си с украсена дрянова сурвачка — за здраве през годината"]
CLOCK → 050210002027.00: device Sun May  2 10:00:02 UTC 2027
EDITOR 2027-05-02: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Христос воскресе!. Воистина воскресе! Нека първото червено яйце донесе здраве на целия дом. Първото яйце се боядисва в червено на Велики четвъртък — по обичай от най-възрастната жена в семейството — и се пази до следващия Великден"]
CLOCK → 050610002027.00: device Thu May  6 10:00:02 UTC 2027
EDITOR 2027-05-06: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Честит Гергьовден!. Нека свети Георги пази дома ви, а зелената клонка на вратата посрещне здраве и берекет!. Къщите се кичат със зелени клонки и цветя, а на зелено дърво се връзват люлки — люлеят се за здраве. 6 май е и Ден на храбростта"]
CLOCK → 121710002027.00: device Fri Dec 17 10:00:02 UTC 2027
EDITOR 2027-12-17: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Честит рожден ден, читалище!. За още много години с книги, песни и хора, които се събират около тях!. На 17 декември 1922 г. читалището в Яворец се възобновява след войните като Народно читалище „Васил Левски“"]
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
DAY SHEET 25.12: [content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="ПЕТЪК, 25 ДЕКЕМВРИ 2026 Г." text="Рождество Христово" text="Честита Коледа!" text="Имен ден имат" text="Христо, Христина, Емил, Младен, Радослав, Радослава, Ицо, Ичо, Радомир, Радомира, Радостин, Радостина, Христалина, Христи, Христин и Христофор" text="Изпрати честитка" ]
CLOCK → 122710002026.00: device Sun Dec 27 10:00:02 UTC 2026
DAY SHEET 27.12: [content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="НЕДЕЛЯ, 27 ДЕКЕМВРИ 2026 Г." text="Стефановден" text="Имен ден имат" text="Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав, Венчо, Венцислав, Венцислава, Запрян, Стамен, Стамена, Стан, Стана, Стане, Станимир, Станимира, Станислава, Станчо, Стефана, Стефанка, Стефи, Стефко, Стефчо, Стоил, Стоила, Ст]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40e_36x (API 36, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w40e_36x app FATAL blocks: 0; ANR of the app: 0
12-24 13:54:56.487   666  3160 E ActivityManager: ANR in com.google.android.as
12-24 13:54:56.487   666  3160 E ActivityManager: PID: 1737
12-24 13:54:56.487   666  3160 E ActivityManager: Reason: No response to onStartJob
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1767 мс, последен 1767 мс | Пълно показване: медиана 1767 мс, последно 1767 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1767 мс, последен 1767 мс" text="Пълно показване: медиана 1767 мс, последно 1767 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4449', '7703']): 212 in 40 groups
      56  W/Codec2Client: query -- param skipped: index = #.
      40  W/ColorUtils: expected specified color aspects (#:#:#:#)
      18  W/HWUI: Image decoding logging dropped!
      14  E/MediaCodec: Media Quality Service not found.
      14  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      13  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
      10  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       2  W/yavorec.app.dev: Weak pointer dereference blocked for # milliseconds.
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=c#ef#c-#f#-#b#-afbc-a#b#d#cf, generation=#)
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of void okio.internal.ResourceFileSystem.<clinit>() took #.#ms (#.# bytecodes/s) (#B arena alloc)
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.data.local.FilePayloadCache.<init>(java.io.File, org.chyavorec.app.data
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of java.util.List org.jsoup.parser.Parser.parseXmlFragment(java.lang.String, java.lang.String) to
       1  W/yavorec.app.dev: Long monitor contention with owner OkHttp Dispatcher (#) at okio.Sink okhttp#.internal.cache.DiskLruCache$Edit
       1  W/yavorec.app.dev: Long monitor contention with owner OkHttp https://chyavorec.org/... (#) at okhttp#.internal.cache.DiskLruCache
       1  W/yavorec.app.dev: Suspending all threads took: #.#ms
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@e#f
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Activity$$ExternalSyntheticLambda#@#c
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@d#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#e#f
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@be#c#
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7703']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w40g_36x

```
part w40g_36x; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 3425 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## G1. 07.01.2027: the letter chips; Иван → Ваня changes the letter on the preview
CLOCK → 010710002027.00: device Thu Jan  7 10:00:02 UTC 2027
EDITOR 2027-01-07: opened yes; kinds []; preview [content-desc="Преглед на картичката: Честит Ивановден!. Името Иван означава „Бог е милостив“. Бъдете здрави и обградени с верни приятели!. Днес именниците се къпят или ги пръскат с вода за здраве. Св. Йоан Кръстител се почита като покровител на кумството и побратимството. Празнуват Иван, Иванка, Ивайло, Йоан, Ваня, Жана и други"]
LETTER chips: [Иван | all: Иван, Иванка, Ивайло, Йоан, Ваня]; preview [content-desc="Преглед на картичката: Честит Ивановден!. Името Иван означава „Бог е милостив“. Бъдете здрави и обградени с верни приятели!. Днес именниците се къпят или ги пръскат с вода за здраве. Св.]
LETTER Ваня: selected [Ваня | all: Иван, Иванка, Ивайло, Йоан, Ваня]; preview changed 0.37 % of its pixels (box 149 489 931 1880)
## G2. The personal line „За баба Мария“ (typed in full, no delete, no Back): in the preview, then shared
IME now: org.pc.helper/.Ime
LINE: field OK [За баба Мария]; in the preview description YES; [content-desc="Преглед на картичката: Честит Ивановден!. За баба Мария. Името Иван означава „Бог е милостив“. Бъдете здрави и обградени с верни приятели!. Днес именниците се къпят или ги пръскат с вода за здраве. Св. Йоан Кръстител се почита като покровител на ]
SHARE g-07-01-line: system sheet after 3154 ms (tap → sheet in front, incl. the card render; adb overhead ~0.1–0.3 s); front com.android.intentresolver/com.android.intentresolver.ChooserActivityLauncher; [text="Sharing image" text="Честит Ивановден!&#10;За баба Мария&#10;Името Иван означава „Бог е милостив“. Бъдете здрави и обградени с верни приятели!&#10;Имен ден: Иван, Иванка, Ивайло, Йоан, Ваня, Жан]
SHARED FILE g-07-01-line: cache/share/chyavorec-greeting-nameday-1799316054316.jpg, 297187 bytes
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40g_36x (API 36, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W30C w40g_36x app FATAL blocks: 0; ANR of the app: 0
12-24 15:30:37.942   657  3155 E ActivityManager: ANR in com.google.android.as
12-24 15:30:37.942   657  3155 E ActivityManager: PID: 1666
12-24 15:30:37.942   657  3155 E ActivityManager: Reason: No response to onStartJob
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1763 мс, последен 1763 мс | Пълно показване: медиана 1763 мс, последно 1763 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1763 мс, последен 1763 мс" text="Пълно показване: медиана 1763 мс, последно 1763 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4488', '6528']): 140 in 28 groups
      40  W/Codec2Client: query -- param skipped: index = #.
      26  W/ColorUtils: expected specified color aspects (#:#:#:#)
      14  W/HWUI: Image decoding logging dropped!
      10  E/MediaCodec: Media Quality Service not found.
      10  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       6  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Unknown dataspace #
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.data.repository.LoginThrottle.restore(kotlin.coroutines.Continu
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#c#a#e#-#b#-#f#-bd#f-a#f#d#bf#, generation=#)
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.app.update.AppUpdater.check(boolean, kotlin.coroutines.Continua
       1  W/yavorec.app.dev: Verification of org.jsoup.nodes.Attributes org.jsoup.parser.Parser.parseAttributes(java.lang.String) took #.#m
       1  W/yavorec.app.dev: Suspending all threads took: #.#ms
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#a#-#e#e-#c#-b#e-cc#ce#f, generation=#)
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=up#@e#e#
       1  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object y#.t(java.lang.Object)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6528']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=41 total=41
== Davey: 1
   davey events=1 max=1061ms median=1061ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w40n_26

```
part w40n_26; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1744 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## N1. 25.12.2026: clock 07:58 → the notice at 8:00 (once, picture, „Изпрати честитка“ / „За празника“)
CLOCK → 122507582026.00: device Fri Dec 25 07:58:02 UTC 2026
ALARM n1-0758: RTC_WAKEUP #1: Alarm{b336e23 type 0 when 1798185601000 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=0 whenElapsed=+1m58s699ms when=2026-12-25 08:00:01 RTC_WAKEUP #0: Alarm{e59ba9e type 0 when 1798185601000 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=0 whenElapsed=+1m58s699ms when=2026-12-25 08:00:01 
NOTICE 25.12: APPEARED at device 08:00:02 (after 121 s of waiting); posts so far 1; enqueue event [12-25 08:00:02.651]
NOTICE 25.12 detail: title=[Днес е Рождество Христово] text=[Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays: vis=PUBLIC publicVersion=no timeout=1970-01-01 when=? (runner TZ) records=1
SHADE 25.12: [text="Android" content-desc="Батерията се зарежда – 100 процента." text="100%" text="8:00" content-desc="8:00" text="Вкл." content-desc="Wi-Fi,Сигналът за Wi-Fi е пълен.,AndroidWifi" text="Изкл." content-desc="Не безпокойте." text="Изкл." content-desc="Задали сте Вертикален режим,Автоматично завъртане на екрана" text="Изкл." content-desc="Режим за запазване на батерията" text="Вкл." ]
LOCK owner/notice-n26/n02-25-12-lockscreen: keyguard isStatusBarKeyguard=false; [text="25 декември" content-desc="25 декември" text="ПЕТЪК, 2026 Г." content-desc="петък, 2026 г." text="Maps" content-desc="Maps" content-desc="Търсене" content-desc="Списък с приложения" text="Телефон" content-desc="Телефон" text="Messages" content-desc="Messages" text="Gmail" content-desc="Gmail" ]
## N2. „Изпрати честитка“ → the editor for 25.12; then reopen and a clock change after 8:00 → no second notice
TAP send 25.12: editor no; front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
AFTER the tap: notice still shown 0
CLOCK → 122508302026.00: device Fri Dec 25 08:30:02 UTC 2026
NO SECOND 25.12: shown now 0; posts for the day 1 (must be 1)
## N2b. API 26: the card render time (share)
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
EDITOR 2026-12-25: opened NO; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
SHARE render-n26: system sheet after 1468 ms (tap → sheet in front, incl. the card render; adb overhead ~0.1–0.3 s); front android/com.android.internal.app.ChooserActivity; [text="Сподели" text="Запазване в Диск" text="Качване във Фото" text="НЧ Яворец" text="Add to Maps" text="Gmail" ]
SHARED FILE render-n26: cache/share/chyavorec-greeting-christmas-1798192809980.jpg, 230443 bytes, 65536x4292542531
CLOCK → 122510002026.00: device Fri Dec 25 10:00:02 UTC 2026
EDITOR 2026-12-25: opened yes; kinds [text="Празник" text="Имен ден" ]; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
SHARE render-n26-2: system sheet after 1778 ms (tap → sheet in front, incl. the card render; adb overhead ~0.1–0.3 s); front android/com.android.internal.app.ChooserActivity; [text="Сподели" text="Запазване в Диск" text="Качване във Фото" text="НЧ Яворец" text="Add to Maps" text="Gmail" ]
SHARED FILE render-n26-2: cache/share/chyavorec-greeting-christmas-1798192809980.jpg, 230443 bytes, 65536x4292542531
## N3. 27.12.2026 Стефановден: 07:59 → the notice; next day „Всички имена“ keeps the date
CLOCK → 122707592026.00: device Sun Dec 27 07:59:02 UTC 2026
NOTICE 27.12: APPEARED at device 08:00:02 (after 60 s of waiting); posts so far 2; enqueue event [12-27 08:00:01.869]
NOTICE 27.12 detail: title=[Днес е Стефановден] text=[Имен ден имат Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други. Честити им с картичка.] bigText=[-] actions=['Изпрати честитка', 'Всички имена'] picture=YES template=BigPictureStyle channel=holidays: vis=PUBLIC publicVersion=no timeout=1970-01-01 when=? (runner TZ) records=1
CLOCK → 122809002026.00: device Mon Dec 28 09:00:02 UTC 2026
NEXT DAY 28.12 09:00: the 27.12 notice still shown 1
TAP all names (28.12): sheet date 27 декември NO; Стефан yes; [content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="НЕДЕЛЯ, 27 ДЕКЕМВРИ 2026 Г." text="Стефановден" text="Имен ден имат" text="Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав, Венчо, Венцислав, Венцислава, Запрян, Стамен, Стамена, Стан, Стана, Стане, Станимир, Станимира, Станислава, Станчо, Стефана, Стефанка, Стефи, Стефко, Стефчо, Стоил, Стоила, Ст]
## N4. 01.01.2027: clock 07:56, framework restart before 8:00 → the notice still comes
CLOCK → 010107562027.00: device Fri Jan  1 07:56:02 UTC 2027
ALARM n4-before: RTC_WAKEUP #3: Alarm{da11614 type 0 when 1798790401000 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=0 whenElapsed=+3m58s743ms when=2027-01-01 08:00:01 RTC_WAKEUP #2: Alarm{2de2cb2 type 0 when 1798790401000 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=0 whenElapsed=+3m58s743ms when=2027-01-01 08:00:01 +335ms running, 6 wakeups, 6 alarms: u0a79:org.chyavorec.app.dev *walarm*:org.chyavorec.app.action.DAY_NOTICE +328ms running, 0 wakeups, 34 alarms: u0a12:com.google.android.gms +335ms 6 wakes 6 alarms, last -36s197ms: *walarm*:org.chyavorec.app.action.DAY_NOTICE  
SOFT RESTART at device 07:56:02
SOFT RESTART done at device 07:56:37 (after 28 s); boot broadcasts to the app: 13
ALARM n4-after-restart: RTC_WAKEUP #1: Alarm{830f7f1 type 0 when 1798790401000 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=0 whenElapsed=+3m22s821ms when=2027-01-01 08:00:01 RTC_WAKEUP #0: Alarm{8657144 type 0 when 1798790401000 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=0 whenElapsed=+3m22s821ms when=2027-01-01 08:00:01 
NOTICE 01.01: APPEARED at device 08:00:02 (after 205 s of waiting); posts so far 3; enqueue event [01-01 08:00:01.309]
NOTICE 01.01 detail: title=[Днес е Нова година] text=[Честита Нова година! Изпрати на близките си честитка от Яворец. Имен ден имат Васил, Василка, Веселин, Весела, Веселина и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays: vis=PUBLIC publicVersion=no timeout=1970-01-01 when=? (runner TZ) records=1
## N5. 19.02.2027 (quiet: no card button, no picture)
CLOCK → 021907592027.00: device Fri Feb 19 07:59:02 UTC 2027
NOTICE 19.02: APPEARED at device 07:59:02 (after 0 s of waiting); posts so far 3; enqueue event [01-01 08:00:01.309]
NOTICE 19.02 detail: title=[Днес е Нова година] text=[Честита Нова година! Изпрати на близките си честитка от Яворец. Имен ден имат Васил, Василка, Веселин, Весела, Веселина и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays: vis=PUBLIC publicVersion=no timeout=1970-01-01 when=? (runner TZ) records=1
SHADE 19.02: [text="Android" content-desc="Батерията се зарежда – 100 процента." text="100%" text="7:59" content-desc="7:59" text="Вкл." content-desc="Wi-Fi,Сигналът за Wi-Fi е пълен.,AndroidWifi" text="Изкл." content-desc="Не безпокойте." text="Изкл." content-desc="Задали сте Вертикален режим,Автоматично завъртане на екрана" text="Изкл." ]
POSTS of the whole part: 3 (25.12, 27.12, 01.01, 19.02 → 4 expected)
POST times: 12-25 08:00:02.651 12-27 08:00:01.869 01-01 08:00:01.309 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40n_26 (API 26, 1.2.60): FATAL(any process)=6 of the app=0 ANR=0; FATAL lines 6, ANR lines 0, app process deaths 0
W30C w40n_26 app FATAL blocks: 0; ANR of the app: 0
01-01 07:56:02.415  1931  2149 E AndroidRuntime: FATAL EXCEPTION: DcHandlerThread
01-01 07:56:02.415  1931  2149 E AndroidRuntime: Process: com.android.phone, PID: 1931
01-01 07:56:02.415  1931  2149 E AndroidRuntime: DeadSystemException: The system died; earlier logs will point to the root cause
--
01-01 07:56:02.491  5768  8011 E AndroidRuntime: FATAL EXCEPTION: SignalCollector.ScannerThread
01-01 07:56:02.491  5768  8011 E AndroidRuntime: Process: com.google.android.gms.persistent, PID: 5768
01-01 07:56:02.491  5768  8011 E AndroidRuntime: DeadSystemException: The system died; earlier logs will point to the root cause
--
01-01 07:56:02.540  2545  2904 E AndroidRuntime: FATAL EXCEPTION: GcoreGoogleApiClient
01-01 07:56:02.540  2545  2904 E AndroidRuntime: Process: com.google.android.googlequicksearchbox:search, PID: 2545
01-01 07:56:02.540  2545  2904 E AndroidRuntime: DeadSystemException: The system died; earlier logs will point to the root cause
--
01-01 07:56:02.541  2456  2456 E AndroidRuntime: FATAL EXCEPTION: main
01-01 07:56:02.541  2456  2456 E AndroidRuntime: Process: com.google.android.apps.nexuslauncher, PID: 2456
01-01 07:56:02.541  2456  2456 E AndroidRuntime: DeadSystemException: The system died; earlier logs will point to the root cause
--
01-01 07:56:02.542  7607  7607 E AndroidRuntime: FATAL EXCEPTION: main
01-01 07:56:02.542  7607  7607 E AndroidRuntime: Process: com.google.android.apps.wallpaper, PID: 7607
01-01 07:56:02.542  7607  7607 E AndroidRuntime: DeadSystemException: The system died; earlier logs will point to the root cause
--
01-01 07:56:02.548  2425  2425 E AndroidRuntime: FATAL EXCEPTION: main
01-01 07:56:02.548  2425  2425 E AndroidRuntime: Process: com.google.android.dialer, PID: 2425
01-01 07:56:02.548  2425  2425 E AndroidRuntime: DeadSystemException: The system died; earlier logs will point to the root cause
contact sheets: 3 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: няма | Студен старт · 1 | Първи кадър: медиана 503 мс, последен 503 мс | Пълно показване: медиана 503 мс, последно 503 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: няма" text="Студен старт · 1" text="Първи кадър: медиана 503 мс, последен 503 мс" text="Пълно показване: медиана 503 мс, последно 503 мс" text="Няма записани грешки." content-desc="Назад" tex
APP W/E lines (pids ['5849', '9803', '10811', '11159']): 53 in 30 groups
       4  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       4  W/IInputConnectionWrapper: beginBatchEdit on inactive InputConnection
       4  W/IInputConnectionWrapper: getTextBeforeCursor on inactive InputConnection
       4  W/IInputConnectionWrapper: getTextAfterCursor on inactive InputConnection
       4  W/IInputConnectionWrapper: getSelectedText on inactive InputConnection
       4  W/IInputConnectionWrapper: endBatchEdit on inactive InputConnection
       2  E/ResourceType: Style contains key with bad entry: #
       2  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  E/eglCodecCommon: glUtilsParamSize: unknow param #
       2  W/ImageReader_JNI: Unable to acquire a buffer item, very likely client tried to acquire more than maxImages buffers
       2  E/StrictMode: 	at okhttp#.internal.http#.Http#Connection$ReaderRunnable.invoke(Http#Connection.kt:#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#ead#-#d-#f#-b#-#f#a#, generation=#)
       1  E/StrictMode: A resource was acquired at attached stack trace but never released. See java.io.Closeable for information on a
       1  E/StrictMode: java.lang.Throwable: Explicit termination method 'close' not called
       1  E/StrictMode: 	at dalvik.system.CloseGuard.open(CloseGuard.java:#)
       1  E/StrictMode: 	at java.net.AbstractPlainSocketImpl.create(AbstractPlainSocketImpl.java:#)
       1  E/StrictMode: 	at java.net.Socket.createImpl(Socket.java:#)
       1  E/StrictMode: 	at java.net.Socket.getImpl(Socket.java:#)
       1  E/StrictMode: 	at java.net.Socket.shutdownOutput(Socket.java:#)
       1  E/StrictMode: 	at okio.internal.DefaultSocket$SocketSink.close(DefaultSocket.kt:#)
       1  E/StrictMode: 	at okio.RealBufferedSink.close(RealBufferedSink.kt:#)
       1  E/StrictMode: 	at okhttp#.internal.http#.Http#Writer.close(Http#Writer.kt:#)
       1  E/StrictMode: 	at okhttp#.internal.http#.Http#Connection.close$okhttp(Http#Connection.kt:#)
       1  E/StrictMode: 	at okhttp#.internal.concurrent.TaskQueue$execute$#.runOnce(TaskQueue.kt:#)
       1  E/StrictMode: 	at okhttp#.internal.concurrent.TaskRunner$runnable$#.run(TaskRunner.kt:#)
       1  E/StrictMode: 	at java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:#)
       1  E/StrictMode: 	at java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:#)
       1  E/StrictMode: 	at java.lang.Thread.run(Thread.java:#)
       1  W/Sensors: sensorservice died [#]
contact sheets: 4 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11159']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 6 block(s) {'FATAL': 6} → crashes.txt
```

## w40n_35

```
part w40n_35; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 15 sdk 35; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 5048 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## N1. 25.12.2026: clock 07:58 → the notice at 8:00 (once, picture, „Изпрати честитка“ / „За празника“)
CLOCK → 122507582026.00: device Fri Dec 25 07:58:03 UTC 2026
ALARM n1-0758: RTC_WAKEUP #8: Alarm{ab81cc1 type 0 origWhen 1798185549264 whenElapsed 234934 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2026-12-25 07:59:09.264 window=+51s736ms repeatInterval=0 count=0 flags=0x0 RTC_WAKEUP #9: Alarm{a8b3854 type 0 origWhen 1798185549264 whenElapsed 234934 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2026-12-25 07:59:09.264 window=+51s730ms repeatInterval=0 count=0 flags=0x20 
NOTICE 25.12: APPEARED at device 08:00:01 (after 118 s of waiting); posts so far 1; enqueue event [12-25 08:00:01.069]
NOTICE 25.12 detail: title=[Днес е Рождество Христово] text=[Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M59.004S when=2026-12-25 08:00:01 (runner TZ) records=1
SHADE 25.12: [text="Internet, AndroidWifi" content-desc="Internet,AndroidWifi" text="Internet" text="Bluetooth, On" content-desc="Bluetooth." text="Bluetooth" text="Flashlight, Camera in use" text="Flashlight" text="Do Not Disturb, Off" content-desc="Do Not Disturb." text="Do Not Disturb" text="Chitalishte Yavorets (dev)" text="•" text="now" ]
LOCK owner/notice-n35/n02-25-12-lockscreen: keyguard KeyguardShowing=false; [content-desc="At a glance" text="Fri, Dec 25" content-desc="Fri, Dec 25" text="Gmail" content-desc="Gmail" text="Photos" content-desc="Photos" text="YouTube" content-desc="YouTube" content-desc="Home" text="Phone" content-desc="Phone" text="Messages" content-desc="Messages" ]
## N2. „Изпрати честитка“ → the editor for 25.12; then reopen and a clock change after 8:00 → no second notice
TAP send 25.12: editor OPENED; front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
AFTER the tap: notice still shown 0
CLOCK → 122508302026.00: device Fri Dec 25 08:30:03 UTC 2026
NO SECOND 25.12: shown now 0; posts for the day 1 (must be 1)
## N3. 27.12.2026 Стефановден: 07:59 → the notice; next day „Всички имена“ keeps the date
CLOCK → 122707592026.00: device Sun Dec 27 07:59:03 UTC 2026
NOTICE 27.12: APPEARED at device 08:00:01 (after 58 s of waiting); posts so far 2; enqueue event [12-27 08:00:01.037]
NOTICE 27.12 detail: title=[Днес е Стефановден] text=[Имен ден имат Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други. Честити им с картичка.] bigText=[-] actions=['Изпрати честитка', 'Всички имена'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M59.017S when=2026-12-27 08:00:01 (runner TZ) records=1
CLOCK → 122809002026.00: device Mon Dec 28 09:00:02 UTC 2026
NEXT DAY 28.12 09:00: the 27.12 notice still shown 1
TAP all names (28.12): sheet date 27 декември NO; Стефан yes; [content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="НЕДЕЛЯ, 27 ДЕКЕМВРИ 2026 Г." text="Стефановден" text="Имен ден имат" text="Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав, Венчо, Венцислав, Венцислава, Запрян, Стамен, Стамена, Стан, Стана, Стане, Станимир, Станимира, Станислава, Станчо, Стефана, Стефанка, Стефи, Стефко, Стефчо, Стоил, Стоила, Ст]
## N4. 01.01.2027: clock 07:56, framework restart before 8:00 → the notice still comes
CLOCK → 010107562027.00: device Fri Jan  1 07:56:03 UTC 2027
ALARM n4-before: RTC_WAKEUP #8: Alarm{21f8b30 type 0 origWhen 1798790297930 whenElapsed 600225 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-01-01 07:58:17.930 window=+1m43s70ms repeatInterval=0 count=0 flags=0x0 RTC_WAKEUP #9: Alarm{e70d2e type 0 origWhen 1798790297930 whenElapsed 600225 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-01-01 07:58:17.930 window=+1m43s29ms repeatInterval=0 count=0 flags=0x20 +1s253ms running, 8 wakeups, 8 alarms: u0a211:org.chyavorec.app.dev *walarm*:org.chyavorec.app.action.DAY_NOTICE +1s196ms running, 3 wakeups, 3 alarms: u0a135:com.google.android.apps.messaging +1s253ms 8 wakes 8 alarms, last -3s945ms: *walarm*:org.chyavorec.app.action.DAY_NOTICE  
SOFT RESTART at device 07:56:04
SOFT RESTART done at device 07:56:42 (after 31 s); boot broadcasts to the app: 69
ALARM n4-after-restart: (no DAY_NOTICE alarm) 
NOTICE 01.01: APPEARED at device 08:00:01 (after 198 s of waiting); posts so far 3; enqueue event [01-01 08:00:01.135]
NOTICE 01.01 detail: title=[Днес е Нова година] text=[Честита Нова година! Изпрати на близките си честитка от Яворец. Имен ден имат Васил, Василка, Веселин, Весела, Веселина и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.993S when=2027-01-01 08:00:01 (runner TZ) records=1
## N5. 19.02.2027 (quiet: no card button, no picture); the device forced into Doze before 8:00
CLOCK → 021907552027.00: device Fri Feb 19 07:55:03 UTC 2027
ALARM n5-before: RTC_WAKEUP #10: Alarm{abe50cf type 0 origWhen 1803023872508 whenElapsed 889975 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.508 window=+2m8s492ms repeatInterval=0 count=0 flags=0x0 RTC_WAKEUP #11: Alarm{7fe4e3a type 0 origWhen 1803023872508 whenElapsed 889975 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.508 window=+2m8s483ms repeatInterval=0 count=0 flags=0x20 +1s333ms running, 4 wakeups, 4 alarms: u0a211:org.chyavorec.app.dev *walarm*:org.chyavorec.app.action.DAY_NOTICE +1s137ms running, 0 wakeups, 4 alarms: u0a143:com.google.android.gms +1s333ms 4 wakes 4 alarms, last -3s144ms: *walarm*:org.chyavorec.app.action.DAY_NOTICE  
DOZE: Now forced in to deep idle mode ; state IDLE at device 07:55:06
NOTICE 19.02-doze: APPEARED at device 07:55:06 (after 1 s of waiting); posts so far 3; enqueue event [01-01 08:00:01.135]
DOZE state when it came: IDLE
NOTICE 19.02 detail: title=[Днес е Нова година] text=[Честита Нова година! Изпрати на близките си честитка от Яворец. Имен ден имат Васил, Василка, Веселин, Весела, Веселина и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.993S when=2027-01-01 08:00:01 (runner TZ) records=1
SHADE 19.02: [text="Internet, AndroidWifi" content-desc="Internet,AndroidWifi" text="Internet" text="Bluetooth, On" content-desc="Bluetooth." text="Bluetooth" text="Flashlight, Camera in use" text="Flashlight" text="Do Not Disturb, Off" content-desc="Do Not Disturb." text="Do Not Disturb" text="Chitalishte Yavorets (dev)" ]
POSTS of the whole part: 3 (25.12, 27.12, 01.01, 19.02 → 4 expected)
POST times: 12-25 08:00:01.069 12-27 08:00:01.037 01-01 08:00:01.135 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40n_35 (API 35, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w40n_35 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1513 мс, последен 1513 мс | Пълно показване: медиана 1513 мс, последно 1513 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1513 мс, последен 1513 мс" text="Пълно показване: медиана 1513 мс, последно 1513 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4133', '8586', '10324']): 114 in 42 groups
      58  E/HeifDecoderImpl: getSize: not supported!
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       2  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       2  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  W/ziparchive: Unable to open '/data/app/~~mIg#TG#e#uMsXk#_Edf#g==/org.chyavorec.app.dev-hMFI#RoFh#V#vmiIX#UyA==/base.dm': No
       2  W/HWUI: Unknown dataspace #
       2  W/JobService: onNetworkChanged() not implemented in androidx.work.impl.background.systemjob.SystemJobService. Must override 
       2  W/g.chyavorec.app: Missing inline cache for void bg#.u()
       1  W/yavorec.app.dev: Verification of okhttp#.Request okhttp#.internal.authenticator.JavaNetAuthenticator.authenticate(okhttp#.Route
       1  W/yavorec.app.dev: Verification of androidx.work.Operation androidx.work.impl.WorkManagerImpl.cancelAllWork() took #.#ms (#.# byt
       1  W/yavorec.app.dev: Verification of java.util.Set androidx.room.RoomDatabase.getRequiredAutoMigrationSpecClasses() took #.#ms (#.#
       1  W/yavorec.app.dev: Verification of boolean kotlin.sequences.SequencesKt___SequencesKt.filterIndexed$lambda$#$SequencesKt___Sequen
       1  W/yavorec.app.dev: Verification of androidx.room.RoomDatabase androidx.room.RoomDatabase$Builder.build() took #.#ms (#.# bytecode
       1  W/yavorec.app.dev: Verification of void androidx.compose.ui.layout.WindowInsetsRulersKt.<clinit>() took #.#ms (#.# bytecodes/s) (
       1  W/yavorec.app.dev: Accessing hidden method Landroid/os/SystemProperties;->addChangeCallback(Ljava/lang/Runnable;)V (unsupported, 
       1  W/yavorec.app.dev: Verification of java.lang.String okhttp#.internal._HostnamesCommonKt.idnToAscii(java.lang.String) took #.#ms (
       1  W/yavorec.app.dev: Verification of void androidx.work.WorkInfo$PeriodicityInfo.<init>(long, long) took #.#ms (#.# bytecodes/s) (#
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.app.messages.MessageCenter.markRead(java.util.Collection, kotli
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#e#-f#c#-#f#-#-c#acfc#, generation=#)
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at coil#.disk.DiskLruCache$Snapshot coil#.di
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at coil#.disk.DiskLruCache$Editor coil#.disk
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.diagnostics.RouteFrames.<clinit>() took #.#ms (#.# bytecodes/s) (#B app
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       1  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#ff#
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=android.app.Dialog$$ExternalSyntheticLambda#@#e#ae#
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['10324']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=42 total=42
== Davey: 2
   davey events=2 max=787ms median=785ms
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w40n_36x

```
part w40n_36x; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6617 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## N1. 25.12.2026: clock 07:58 → the notice at 8:00 (once, picture, „Изпрати честитка“ / „За празника“)
CLOCK → 122507582026.00: device Fri Dec 25 07:58:03 UTC 2026
ALARM n1-0758: RTC_WAKEUP #8: Alarm{b96dcec type 0 origWhen 1798185549609 whenElapsed 263303 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2026-12-25 07:59:09.609 window=+51s381ms repeatInterval=0 count=0 flags=0x20 RTC_WAKEUP #9: Alarm{227aabb type 0 origWhen 1798185549609 whenElapsed 263304 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2026-12-25 07:59:09.609 window=+51s391ms repeatInterval=0 count=0 flags=0x0 
NOTICE 25.12: APPEARED at device 08:00:01 (after 118 s of waiting); posts so far 1; enqueue event [12-25 08:00:01.121]
NOTICE 25.12 detail: title=[Днес е Рождество Христово] text=[Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.997S when=2026-12-25 08:00:01 (runner TZ) records=1
SHADE 25.12: [text="Chitalishte Yavorets (dev)" text="•" text="now" content-desc="Alerted" content-desc="Collapse" text="Днес е Рождество Христово" text="Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други." text="Изпрати честитка" content-desc="Изпрати честитка" text="За празника" content-desc="За празника" text="Silent" text="Android System" text="•" ]
LOCK owner/notice-n36/n02-25-12-lockscreen: keyguard KeyguardShowing=false; [content-desc="At a glance" text="Fri, Dec 25" content-desc="Fri, Dec 25" text="Gmail" content-desc="Gmail" text="Photos" content-desc="Photos" text="YouTube" content-desc="YouTube" content-desc="Home" text="Phone" content-desc="Phone" text="Messages" content-desc="Messages" ]
## N2. „Изпрати честитка“ → the editor for 25.12; then reopen and a clock change after 8:00 → no second notice
TAP send 25.12: editor OPENED; front org.chyavorec.app.dev/org.chyavorec.app.MainActivity; preview [content-desc="Преглед на картичката: Честито Рождество Христово!. Нека коледарските благословии за здраве и берекет стигнат и до вашия дом. В нощта срещу Коледа коледарите тръгват в полунощ и обикалят къщите до сутринта — с песни и благословии за здраве и плодородие"]
AFTER the tap: notice still shown 0
CLOCK → 122508302026.00: device Fri Dec 25 08:30:02 UTC 2026
NO SECOND 25.12: shown now 0; posts for the day 1 (must be 1)
## N3. 27.12.2026 Стефановден: 07:59 → the notice; next day „Всички имена“ keeps the date
CLOCK → 122707592026.00: device Sun Dec 27 07:59:02 UTC 2026
NOTICE 27.12: APPEARED at device 08:00:03 (after 61 s of waiting); posts so far 2; enqueue event [12-27 08:00:01.067]
NOTICE 27.12 detail: title=[Днес е Стефановден] text=[Имен ден имат Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други. Честити им с картичка.] bigText=[-] actions=['Изпрати честитка', 'Всички имена'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.998S when=2026-12-27 08:00:01 (runner TZ) records=1
CLOCK → 122809002026.00: device Mon Dec 28 09:00:02 UTC 2026
NEXT DAY 28.12 09:00: the 27.12 notice still shown 1
TAP all names (28.12): sheet date 27 декември NO; Стефан yes; [content-desc="Затваряне на таблицата" content-desc="Манипулатор за преместване с плъзгане" text="НЕДЕЛЯ, 27 ДЕКЕМВРИ 2026 Г." text="Стефановден" text="Имен ден имат" text="Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав, Венчо, Венцислав, Венцислава, Запрян, Стамен, Стамена, Стан, Стана, Стане, Станимир, Станимира, Станислава, Станчо, Стефана, Стефанка, Стефи, Стефко, Стефчо, Стоил, Стоила, Ст]
## N4. 01.01.2027: clock 07:56, framework restart before 8:00 → the notice still comes
CLOCK → 010107562027.00: device Fri Jan  1 07:56:02 UTC 2027
ALARM n4-before: RTC_WAKEUP #7: Alarm{ea5def8 type 0 origWhen 1798790297854 whenElapsed 629681 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-01-01 07:58:17.854 window=+1m43s146ms repeatInterval=0 count=0 flags=0x0 RTC_WAKEUP #8: Alarm{6f5ba36 type 0 origWhen 1798790297854 whenElapsed 629681 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-01-01 07:58:17.854 window=+1m43s144ms repeatInterval=0 count=0 flags=0x20 +1s243ms running, 10 wakeups, 10 alarms: u0a218:org.chyavorec.app.dev *walarm*:org.chyavorec.app.action.DAY_NOTICE +1s190ms running, 4 wakeups, 4 alarms: 1000:android +1s243ms 10 wakes 10 alarms, last -2s680ms: *walarm*:org.chyavorec.app.action.DAY_NOTICE  
SOFT RESTART at device 07:56:02
SOFT RESTART done at device 07:56:41 (after 31 s); boot broadcasts to the app: 100
ALARM n4-after-restart: (no DAY_NOTICE alarm) 
NOTICE 01.01: APPEARED at device 08:00:01 (after 193 s of waiting); posts so far 3; enqueue event [01-01 08:00:01.175]
NOTICE 01.01 detail: title=[Днес е Нова година] text=[Честита Нова година! Изпрати на близките си честитка от Яворец. Имен ден имат Васил, Василка, Веселин, Весела, Веселина и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.997S when=2027-01-01 08:00:01 (runner TZ) records=1
## N5. 19.02.2027 (quiet: no card button, no picture); the device forced into Doze before 8:00
CLOCK → 021907552027.00: device Fri Feb 19 07:55:02 UTC 2027
ALARM n5-before: RTC_WAKEUP #9: Alarm{5382734 type 0 origWhen 1803023872458 whenElapsed 921329 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.458 window=+2m8s542ms repeatInterval=0 count=0 flags=0x0 RTC_WAKEUP #10: Alarm{8e60fa3 type 0 origWhen 1803023872458 whenElapsed 921329 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.458 window=+2m8s536ms repeatInterval=0 count=0 flags=0x20 +1s286ms running, 6 wakeups, 6 alarms: u0a218:org.chyavorec.app.dev *walarm*:org.chyavorec.app.action.DAY_NOTICE +1s263ms running, 0 wakeups, 1 alarms: 1000:android +1s286ms 6 wakes 6 alarms, last -2s855ms: *walarm*:org.chyavorec.app.action.DAY_NOTICE  
DOZE: Now forced in to deep idle mode ; state IDLE at device 07:55:06
NOTICE 19.02-doze: APPEARED at device 07:55:06 (after 0 s of waiting); posts so far 3; enqueue event [01-01 08:00:01.175]
DOZE state when it came: IDLE
NOTICE 19.02 detail: title=[Днес е Нова година] text=[Честита Нова година! Изпрати на близките си честитка от Яворец. Имен ден имат Васил, Василка, Веселин, Весела, Веселина и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.997S when=2027-01-01 08:00:01 (runner TZ) records=1
SHADE 19.02: [text="Chitalishte Yavorets (dev)" text="•" text="49 days ago" content-desc="Collapse" text="Днес е Нова година" text="Честита Нова година! Изпрати на близките си честитка от Яворец. Имен ден имат Васил, Василка, Веселин, Весела, Веселина и други." text="Изпрати честитка" content-desc="Изпрати честитка" text="За празника" content-desc="За празника" text="Navigate using your keyboard" text="•" ]
POSTS of the whole part: 3 (25.12, 27.12, 01.01, 19.02 → 4 expected)
POST times: 12-25 08:00:01.121 12-27 08:00:01.067 01-01 08:00:01.175 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40n_36x (API 36, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w40n_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1423 мс, последен 1423 мс | Пълно показване: медиана 1423 мс, последно 1423 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1423 мс, последен 1423 мс" text="Пълно показване: медиана 1423 мс, последно 1423 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['3897', '9979', '11289']): 180 in 48 groups
      40  W/Codec2Client: query -- param skipped: index = #.
      30  W/ColorUtils: expected specified color aspects (#:#:#:#)
      14  W/HWUI: Image decoding logging dropped!
      10  E/MediaCodec: Media Quality Service not found.
      10  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       8  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       6  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       4  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       3  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       3  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       3  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       3  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object kotlin.SynchronizedLazyI
       3  W/yavorec.app.dev: Suspending all threads took: #.#ms
       2  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       2  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       2  W/HWUI: Unknown dataspace #
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
       1  W/yavorec.app.dev: Verification of java.util.List androidx.compose.runtime.Recomposer.performInsertValues(java.util.List, android
       1  W/yavorec.app.dev: Verification of java.lang.String org.chyavorec.app.widget.WidgetState.toString() took #.#ms (#.# bytecodes/s) 
       1  W/yavorec.app.dev: Verification of okhttp#.internal.cache.CacheRequest okhttp#.Cache.put$okhttp(okhttp#.Response) took #.#ms (#.#
       1  W/yavorec.app.dev: Verification of org.chyavorec.data.site.SiteCalendar org.chyavorec.data.site.ChyavorecSiteService.fetchEventsI
       1  W/yavorec.app.dev: Verification of java.lang.Object kotlinx.coroutines.flow.internal.CombineKt$combineInternal$#.invokeSuspend(ja
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.screens.home.HomeScreenKt.HomeScreen(kotlin.jvm.functions.Function#,
       1  W/yavorec.app.dev: Verification of void okhttp#.internal.http#.Http#Connection$ReaderRunnable.ping(boolean, int, int) took #.#ms 
       1  W/yavorec.app.dev: Long monitor contention with owner OkHttp chyavorec.org (#) at void okhttp#.internal.http#.Http#Stream$Framing
       1  W/yavorec.app.dev: Verification of androidx.work.WorkInfo$PeriodicityInfo androidx.work.impl.model.WorkSpec$WorkInfoPojo.getPerio
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.data.repository.SiteRepository.feastToday(kotlin.coroutines.Con
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['11289']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 1
   skipped-frames events=1 max=77 total=77
== Davey: 4
   davey events=4 max=1509ms median=762ms
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w40p_36x

```
part w40p_36x; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 8479 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
CLOCK → 122110002026.00: device Mon Dec 21 10:00:02 UTC 2026
## P1. Settings › Известия: the three switches; „Само за моите хора“ on; Стефан and Лазар added
SWITCHES: Празници checked=true selected=false bounds=[0,1367][1080,1556]; Имени дни checked=true selected=false bounds=[0,1556][1080,1745]; Само за моите хора checked=false selected=false bounds=[0,1745][1080,1986]
ONLY MINE on: [text="Моите хора (0 от 50)" text="Добави поне едно име — докато списъкът е празен, известия за имени дни няма." text="Име" ]
IME now: org.pc.helper/.Ime
PERSON Стефан typed: OK — field [Стефан]; hint [text="Имен ден: 27 декември · Стефановден"]
PERSON Стефан after „Добави“: listed yes; title [text="Моите хора (1 от 50)"]
PERSON Лазар typed: OK — field [Лазар]; hint [text="Имен ден: 24 април · Лазаровден"]
PERSON Лазар after „Добави“: listed yes; title [text="Моите хора (2 от 50)"]
PEOPLE: []
## P1b. 22.12.2026: a pure name day of names not in the list (Анастасия …) — must stay silent
CLOCK → 122207592026.00: device Tue Dec 22 07:59:02 UTC 2026
SILENT 22.12: posts 0 → 0 (must stay); device 08:01:33; shown now 0
## P3. 27.12.2026: „от твоя списък“; the lock screen with a PIN hides the names
CLOCK → 122707592026.00: device Sun Dec 27 07:59:02 UTC 2026
NOTICE 27.12: APPEARED at device 08:00:02 (after 60 s of waiting); posts so far 1; enqueue event [12-27 08:00:01.110]
NOTICE 27.12 detail: title=[Днес е Стефановден] text=[Имен ден има Стефан от твоя списък. Изпрати честитка от Яворец.] bigText=[-] actions=['Изпрати честитка', 'Всички имена'] picture=YES template=BigPictureStyle channel=holidays vis=PRIVATE publicVersion=yes timeout=PT15H59M58.992S when=2026-12-27 08:00:01 (runner TZ) records=1
LOCK owner/notice-settings/p06-27-12-lock-pin-hide-sensitive: keyguard KeyguardShowing=true; [text="Днес има имен ден" text="•" text="now" content-desc="Alerted" content-desc="Expand" content-desc="Lock screen" text="T-Mobile" content-desc="Wifi signal full." content-desc="T-Mobile, three bars." content-desc="Battery charging, 100 percent." text="100%" text="8:00" content-desc="8:00" text="Sun, Dec 27" ]
LOCK owner/notice-settings/p07-27-12-lock-pin-show-all: keyguard KeyguardShowing=true; [text="Днес е Стефановден" text="•" text="now" text="Имен ден има Стефан от твоя списък. Изпрати честитка от Яворец." content-desc="Expand" content-desc="Lock screen" text="T-Mobile" content-desc="Wifi signal full." content-desc="T-Mobile, three bars." content-desc="Battery charging, 100 percent." text="100%" text="8:00" content-desc="8:00" text="Sun, Dec 27" ]
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40p_36x (API 36, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w40p_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: tab bar not reached
WARN: Settings not found
APP W/E lines (pids ['4233', '7355']): 108 in 32 groups
      24  W/Codec2Client: query -- param skipped: index = #.
      18  W/ColorUtils: expected specified color aspects (#:#:#:#)
       9  W/HWUI: Image decoding logging dropped!
       6  E/MediaCodec: Media Quality Service not found.
       6  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       6  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       4  W/yavorec.app.dev: Suspending all threads took: #.#ms
       4  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       3  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/HWUI: Unknown dataspace #
       2  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at java.lang.Object kotlin.SynchronizedLazyI
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of android.graphics.Typeface androidx.core.graphics.TypefaceCompatBaseImpl.createFromFontInfo(and
       1  W/yavorec.app.dev: Verification of androidx.graphics.shapes.MeasuredPolygon androidx.graphics.shapes.MeasuredPolygon.cutAndShift(
       1  W/yavorec.app.dev: Verification of kotlin.sequences.Sequence kotlin.sequences.SequencesKt___SequencesKt.minus(kotlin.sequences.Se
       1  W/yavorec.app.dev: Verification of androidx.work.WorkContinuation androidx.work.WorkManager.beginUniqueWork(java.lang.String, and
       1  W/yavorec.app.dev: Verification of kotlin.Unit org.chyavorec.app.ui.screens.home.HomeScreenKt.HeroCarousel_oilTxCY$lambda$#$#$#$#
       1  W/yavorec.app.dev: Verification of java.lang.Object androidx.datastore.preferences.PreferencesProto$StringSet.dynamicMethod(andro
       1  W/yavorec.app.dev: Verification of java.lang.AutoCloseable kotlin.jdk#.AutoCloseableKt.AutoCloseable(kotlin.jvm.functions.Functio
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=dba#bd-#-#-adf#-e#be#d#a#, generation=#)
       1  W/yavorec.app.dev: Verification of java.lang.String org.jsoup.parser.Parser.unescape(java.lang.String, boolean) took #.#ms (#.# b
       1  W/yavorec.app.dev: Verification of void org.jsoup.nodes.Document.<init>(java.lang.String, java.lang.String, org.jsoup.parser.Pars
       1  W/yavorec.app.dev: Long monitor contention with owner binder:#_# (#) at boolean android.os.MessageQueue.enqueueMessageLegacy(andr
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7355']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 3
   skipped-frames events=3 max=33 total=96
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w40q_26

```
part w40q_26; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.googlequicksearchbox/com.google.android.voicesearch.ime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 1594 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## Q1. 25.12.2026 07:59 → the notice; the lock screen (with a PIN)
CLOCK → 122507592026.00: device Fri Dec 25 07:59:02 UTC 2026
NOTICE 25.12: APPEARED at device 08:00:03 (after 61 s of waiting); posts so far 1; enqueue event [12-25 08:00:01.211]
NOTICE 25.12 detail: title=[Днес е Рождество Христово] text=[Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays: vis=PUBLIC publicVersion=no timeout=1970-01-01 when=? (runner TZ) records=1
LOCK owner/notice-q26/q01-25-12-lockscreen-pin: keyguard isStatusBarKeyguard=true; [text="Заредена" content-desc="Гласова помощ" content-desc="Unlock" content-desc="Камера" text="Читалище Яворец (dev)" text="•" text="сега" content-desc="Expand" text="Днес е Рождество Христово" text="Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други." text="Android System" text="USB debugging connected" text="Tap to]
## Q1b. API 26: the editor opened from the notice — is the personal line focused / the keyboard up? (run 1 screenshot)
(ntap: no „Изпрати честитка“ on the screen: text="Заредена" content-desc="Гласова помощ" content-desc="Unlock" content-desc="Камера" text="Читалище Яворец (dev)" text="•" text="сега" content-desc="Expand" text="Днес е Рождество Христово" text="Честита Коледа! Изпрати на близките си ч)
FOCUS from the notice: keyboard mInputShown=false; focused []; IME com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME
FOCUS from the link (cold): keyboard mInputShown=false; focused []
## Q2. 19.02.2027 (quiet: no card button, no picture)
CLOCK → 021907592027.00: device Fri Feb 19 07:59:02 UTC 2027
NOTICE 19.02: APPEARED at device 08:00:03 (after 61 s of waiting); posts so far 2; enqueue event [02-19 08:00:01.959]
NOTICE 19.02 detail: title=[Днес почитаме паметта на Васил Левски] text=[Поклон пред Апостола на свободата, чието име носи нашето читалище.] bigText=[Поклон пред Апостола на свободата, чието име носи нашето читалище.] actions=['За деня'] picture=no template=BigTextStyle channel=holidays: vis=PUBLIC publicVersion=no timeout=1970-01-01 when=? (runner TZ) records=1
SHADE 19.02: [content-desc="Гласова помощ" content-desc="Unlock" content-desc="Камера" text="Android" content-desc="Батерията се зарежда – 100 процента." text="100%" text="8:00" content-desc="8:00" text="Вкл." content-desc="Wi-Fi,Сигналът за Wi-Fi е пълен.,AndroidWifi" text="Изкл." content-desc="Не безпокойте." ]
POST times: 12-25 08:00:01.211 02-19 08:00:01.959 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40q_26 (API 26, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w40q_26 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
WARN: tab bar not reached
WARN: Settings not found
APP W/E lines (pids ['5814', '6730', '7175']): 16 in 7 groups
       4  E/eglCodecCommon: glUtilsParamSize: unknow param #
       3  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       3  E/ResourceType: Style contains key with bad entry: #
       3  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#f#bf-ff#a-#fa-bce#-#eac#a#b#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#-f#-#f#-#b#e-#e#b#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=fa#-c#-#a#-bbc#-db#d#a#db#, generation=#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7175']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w40q_35

```
part w40q_35; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 15 sdk 35; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 2678 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## Q1. 25.12.2026 07:59 → the notice; the lock screen (with a PIN)
CLOCK → 122507592026.00: device Fri Dec 25 07:59:02 UTC 2026
NOTICE 25.12: APPEARED at device 08:00:01 (after 59 s of waiting); posts so far 1; enqueue event [12-25 08:00:01.057]
NOTICE 25.12 detail: title=[Днес е Рождество Христово] text=[Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.996S when=2026-12-25 08:00:01 (runner TZ) records=1
LOCK owner/notice-q35/q01-25-12-lockscreen-pin: keyguard KeyguardShowing=true; [text="Днес е Рождество Христово" text="•" text="now" content-desc="Alerted" text="Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други." content-desc="Expand" text="8:00" content-desc="8:00" text="Fri, Dec 25" content-desc="Fri, Dec 25" text="T-Mobile" content-desc="Wifi signal full." content-desc="Phone three bars." c]
## Q2. 19.02.2027 (quiet: no card button, no picture); the device forced into Doze before 8:00
CLOCK → 021907552027.00: device Fri Feb 19 07:55:02 UTC 2027
ALARM q2-before: RTC_WAKEUP #10: Alarm{68529e3 type 0 origWhen 1803023872155 whenElapsed 395762 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.155 window=+2m8s831ms repeatInterval=0 count=0 flags=0x20 RTC_WAKEUP #11: Alarm{1c4795e type 0 origWhen 1803023872155 whenElapsed 395763 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.155 window=+2m8s845ms repeatInterval=0 count=0 flags=0x0 +498ms running, 8 wakeups, 8 alarms: u0a211:org.chyavorec.app.dev *walarm*:org.chyavorec.app.action.DAY_NOTICE +424ms running, 2 wakeups, 2 alarms: u0a100:com.android.providers.calendar +498ms 8 wakes 8 alarms, last -2s613ms: *walarm*:org.chyavorec.app.action.DAY_NOTICE  
DOZE: Now forced in to deep idle mode ; state IDLE at device 07:55:05
NOTICE 19.02-doze: APPEARED at device 08:00:02 (after 296 s of waiting); posts so far 2; enqueue event [02-19 08:00:01.021]
DOZE state when it came: IDLE
NOTICE 19.02 detail: title=[Днес почитаме паметта на Васил Левски] text=[Поклон пред Апостола на свободата, чието име носи нашето читалище.] bigText=[Поклон пред Апостола на свободата, чието име носи нашето читалище.] actions=['За деня'] picture=no template=BigTextStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M59.003S when=2027-02-19 08:00:01 (runner TZ) records=1
SHADE 19.02: [text="Internet, AndroidWifi" content-desc="Internet,AndroidWifi" text="Internet" text="Bluetooth, On" content-desc="Bluetooth." text="Bluetooth" text="Flashlight, Camera in use" text="Flashlight" text="Do Not Disturb, Off" content-desc="Do Not Disturb." text="Do Not Disturb" text="Chitalishte Yavorets (dev)" ]
POST times: 12-25 08:00:01.057 02-19 08:00:01.021 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40q_35 (API 35, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w40q_35 app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1052 мс, последен 1052 мс | Пълно показване: медиана 1052 мс, последно 1052 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1052 мс, последен 1052 мс" text="Пълно показване: медиана 1052 мс, последно 1052 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4429', '6321']): 89 in 27 groups
      57  E/HeifDecoderImpl: getSize: not supported!
       2  W/HWUI: Unknown dataspace #
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       2  W/g.chyavorec.app: Missing inline cache for void bg#.u()
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object rr.t(java.lang.Object)
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/ziparchive: Unable to open '/data/app/~~AyMweE#ooseXzsoxcTuuQ==/org.chyavorec.app.dev-i#tY#-sbWYNQQSnuJB#A==/base.dm': No 
       1  W/yavorec.app.dev: Accessing hidden method Landroid/os/SystemProperties;->addChangeCallback(Ljava/lang/Runnable;)V (unsupported, 
       1  W/yavorec.app.dev: Verification of void androidx.compose.ui.text.TextStyle.<init>(androidx.compose.ui.graphics.Brush, float, long
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.data.repository.CatalogRepository.findSearcher(boolean, kotlin.
       1  W/yavorec.app.dev: Verification of void org.chyavorec.data.site.ChyavorecSiteService$$ExternalSyntheticLambda#.<init>(org.chyavor
       1  W/yavorec.app.dev: Verification of java.lang.Object kotlinx.serialization.internal.NullableSerializer.deserialize(kotlinx.seriali
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#be#ba-#d#-#c#-#fed-#b#ed#d#b, generation=#)
       1  W/JobService: onNetworkChanged() not implemented in androidx.work.impl.background.systemjob.SystemJobService. Must override 
       1  W/yavorec.app.dev: Verification of void org.jsoup.parser.XmlTreeBuilder$#.<clinit>() took #.#ms (#.# bytecodes/s) (#B approximate
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       1  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=up#@b#f#
       1  W/g.chyavorec.app: Missing inline cache for java.lang.Object y#.t(java.lang.Object)
       1  W/g.chyavorec.app: Missing inline cache for boolean a#.w(xy#)
       1  W/g.chyavorec.app: Suspending all threads took: #.#ms
       1  W/System: A resource failed to call release. 
       1  W/g.chyavorec.app: Missing inline cache for boolean r#.e(android.content.Context, hk#)
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6321']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 0
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w40q_36x

```
part w40q_36x; APK: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
base APK: 1.2.58 7cad1ce built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2001800; update manifest: the real one (releases/latest) size 5456252 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.60 a3433ee built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2002000; update manifest: the real one (releases/latest) size 6165788 bytes
installed:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
IME: default com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME; enabled: com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME com.google.android.tts/com.google.android.apps.speech.tts.googletts.settings.asr.voiceime.VoiceInputMethodService org.pc.helper/.Ime org.pc.helper/.ImeKb 
installed the ЯВОРА demo build:  versionCode=2002000 minSdk=26 targetSdk=37  versionName=1.2.60-dev 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
## W. First launch and warm-up
first-install catalogue results after 6062 ms
CHANNEL holidays: NotificationChannel{mId='holidays', mName=Празници и имени дни, mDescription=hasDescription , mImportance=3, mBypassDnd=false, mLockscreenVisibility=-1000, mSound=content://settings/system/notification_sound, mLights=fal
## Q1. 25.12.2026 07:59 → the notice; the lock screen (with a PIN)
CLOCK → 122507592026.00: device Fri Dec 25 07:59:03 UTC 2026
NOTICE 25.12: APPEARED at device 08:00:02 (after 60 s of waiting); posts so far 1; enqueue event [12-25 08:00:01.075]
NOTICE 25.12 detail: title=[Днес е Рождество Христово] text=[Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други.] bigText=[-] actions=['Изпрати честитка', 'За празника'] picture=YES template=BigPictureStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M59.003S when=2026-12-25 08:00:01 (runner TZ) records=1
LOCK owner/notice-q36/q01-25-12-lockscreen-pin: keyguard KeyguardShowing=true; [text="Днес е Рождество Христово" text="•" text="now" content-desc="Alerted" text="Честита Коледа! Изпрати на близките си честитка от Яворец. Имен ден имат Христо, Христина, Емил, Младен, Радослав, Радослава и други." content-desc="Expand" content-desc="Lock screen" text="T-Mobile" content-desc="Wifi signal full." content-desc="T-Mobile, signal full." content-desc="Battery charging, 100 percent." t]
## Q2. 19.02.2027 (quiet: no card button, no picture); the device forced into Doze before 8:00
CLOCK → 021907552027.00: device Fri Feb 19 07:55:02 UTC 2027
ALARM q2-before: RTC_WAKEUP #10: Alarm{6bb6ace type 0 origWhen 1803023872164 whenElapsed 438870 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.164 window=+2m8s836ms repeatInterval=0 count=0 flags=0x0 RTC_WAKEUP #11: Alarm{28bf385 type 0 origWhen 1803023872164 whenElapsed 438870 org.chyavorec.app.dev} tag=*walarm*:org.chyavorec.app.action.DAY_NOTICE type=RTC_WAKEUP origWhen=2027-02-19 07:57:52.164 window=+2m8s826ms repeatInterval=0 count=0 flags=0x20 +484ms 4 wakes 4 alarms, last -2s602ms: *walarm*:org.chyavorec.app.action.DAY_NOTICE  
DOZE: Now forced in to deep idle mode ; state IDLE at device 07:55:05
NOTICE 19.02-doze: APPEARED at device 08:00:01 (after 295 s of waiting); posts so far 2; enqueue event [02-19 08:00:01.021]
DOZE state when it came: IDLE
NOTICE 19.02 detail: title=[Днес почитаме паметта на Васил Левски] text=[Поклон пред Апостола на свободата, чието име носи нашето читалище.] bigText=[Поклон пред Апостола на свободата, чието име носи нашето читалище.] actions=['За деня'] picture=no template=BigTextStyle channel=holidays vis=PUBLIC publicVersion=no timeout=PT15H59M58.997S when=2027-02-19 08:00:01 (runner TZ) records=1
SHADE 19.02: [text="Chitalishte Yavorets (dev)" text="•" text="now" content-desc="Alerted" content-desc="Collapse" text="Днес почитаме паметта на Васил Левски" text="Поклон пред Апостола на свободата, чието име носи нашето читалище." text="За деня" content-desc="За деня" text="Silent" text="Android System" text="•" ]
POST times: 12-25 08:00:01.075 02-19 08:00:01.021 
## Z0. Crashes and ANRs of the whole part; accessibility findings
W30C w40q_36x (API 36, 1.2.60): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W30C w40q_36x app FATAL blocks: 0; ANR of the app: 0
contact sheets: 1 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
DIAG SCREEN: text="Няма записани грешки."  Бързодействие | Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни. | Версия 1.2.60 (2002000) | Профил: чака | Студен старт · 1 | Първи кадър: медиана 1964 мс, последен 1964 мс | Пълно показване: медиана 1964 мс, последно 1964 мс | Няма записани грешки. | Диагностика
DIAG SCREEN (scrolled): text="Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш." text="Сподели" text="Изчисти" text="Бързодействие" text="Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни." text="Версия 1.2.60 (2002000)" text="Профил: чака" text="Студен старт · 1" text="Първи кадър: медиана 1964 мс, последен 1964 мс" text="Пълно показване: медиана 1964 мс, последно 1964 мс" text="Няма записани грешки." content-desc="Назад"
APP W/E lines (pids ['4202', '7179']): 148 in 34 groups
      40  W/Codec2Client: query -- param skipped: index = #.
      30  W/ColorUtils: expected specified color aspects (#:#:#:#)
      14  W/HWUI: Image decoding logging dropped!
      10  E/MediaCodec: Media Quality Service not found.
      10  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
       6  E/yavorec.app.dev: Failed to query component interface for required system resources: #
       4  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       3  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       2  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       2  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       2  W/HWUI: Unknown dataspace #
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=androidx.navigationevent.OnBackInvokedInput$createOnBackAnima
       1  W/yavorec.app.dev: Unexpected CPU variant for x#: x#_#.
       1  W/yavorec.app.dev: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  W/yavorec.app.dev: Verification of void org.chyavorec.app.ui.navigation.AppShortcuts.launched(android.content.Context, java.lang.
       1  W/yavorec.app.dev: Verification of java.lang.Object org.chyavorec.data.site.ChyavorecSiteService.fetchMessages(kotlin.coroutines.
       1  W/yavorec.app.dev: Verification of boolean org.chyavorec.app.data.local.YavoraConsent.agreed(boolean) took #.#ms (#.# bytecodes/s
       1  W/yavorec.app.dev: Verification of java.util.Set kotlin.text.StringsKt___StringsKt.toSet(java.lang.CharSequence) took #.#ms (#.# 
       1  W/yavorec.app.dev: Verification of java.util.List androidx.work.impl.WorkDatabase_Impl.createAutoMigrations(java.util.Map) took #
       1  W/yavorec.app.dev: Verification of void androidx.compose.ui.text.SpanStyle.<init>(long, long, androidx.compose.ui.text.font.FontW
       1  W/yavorec.app.dev: Cleared Reference was only reachable from finalizer (only reported once)
       1  W/yavorec.app.dev: Verification of long okhttp#.internal.cache.DiskLruCache$Snapshot.getLength(int) took #.#ms (#.# bytecodes/s) 
       1  W/yavorec.app.dev: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void okhttp#.internal.cache.DiskLruCache.
       1  W/yavorec.app.dev: Verification of org.jsoup.nodes.Attributes org.jsoup.parser.Parser.parseAttributes(java.lang.String) took #.#m
       1  W/yavorec.app.dev: Suspending all threads took: #.#ms
       1  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       1  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       1  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
contact sheets: 2 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['7179']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 2
   skipped-frames events=2 max=37 total=72
== Davey: 0
== NativeLink: 1
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

