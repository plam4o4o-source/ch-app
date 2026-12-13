# Check of the 1.2.48 events hotfix (70dfb4aa) against 1.2.47 (8ff0e84c)

TEMPORARY check on debug/w29-check: the events hotfix 70dfb4aa on claude/charming-rubin-3lzor2 (the 1.2.48
candidate) against release 1.2.47 (main 8ff0e84c). Both built as prodRelease (minified) x86_64 with the same
throwaway key and the same applicationId org.chyavorec.app, so `adb install -r` of the candidate over 1.2.47 is a
real update that keeps the data. No app code is changed. The live site chyavorec.org serves the calendar
(`/javora/index.json` and `/data/events-2027.json`). Device clock 13 Dec 2026 10:00 Europe/Sofia unless stated.

- `w29u26` / `w29u36x`: 1 upgrade — on 1.2.47 bells on Игнажден (20.12), Силивистри (15.01, rolled to 2027) and,
  informational, Богоявление (06.01; the 2027 site title is „Богоявление · Йордановден“, so the migration is
  expected to drop it); pinned shortcuts to Игнажден and Силивистри; state before / after in `state/` (event_reminders,
  WorkManager specs, event-keys prefs, public cache files: `events:list` = 6124…, `events:v2` = 28be…), shortcuts in
  `shortcut-*-app.txt`; 2 the list (`events-dec13.txt`, the checks in summary.txt as EVCHECK), the calendar marks, the
  leaves of Коледа / „Празник на пелина“ / Игнажден; 3 Home (`home/`) and the main widget; 4 the clock at 21 Dec 2026
  and 1 Jan 2027 10:00 (`events-dec21.txt`, `events-jan01.txt`; the list is collected down to mid-January only, so
  the December 2027 entries of the 2027 calendar are not part of the check).
- `w29n26` / `w29n36x`: 5 fresh install of the candidate; Settings › Известия › „Събития“ off → the bell of Игнажден
  → snackbar „Включи“ → tapped; off again → clock to 19 Dec 18:00:20 (the reminder time) → no reminder (if the
  WorkManager job does not run by itself after the clock jump it is forced with `cmd jobscheduler run -f` for that
  job only); on → bell on „Нова година“ (reminder 20 Dec 18:00) → clock to 20 Dec 18:00:20 → the reminder arrives.

## Runs and parts

debug/w29-check (runs in runs.txt, latest 49156065435 @ 9946970). google_apis x86_64, -gpu swangle_indirect (software GPU); part names ending in 26 — API 26, in 36x — API 36. Screenshots are JPEG, scaled down; sheets/ = contact sheets. Per part: summary.txt (the log), state/<step>/ (DB, WorkManager, prefs, cache listing), events-*.txt (the collected list rows), shots/, a11y/ (uiautomator dumps), crashes*.txt.

| part | status |
|---|---|
| w29n26 | COMPLETE; part=w29n26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w29n36x | COMPLETE; part=w29n36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |
| w29u26 | COMPLETE; part=w29u26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w29u36x | COMPLETE; part=w29u36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest)
1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest)
app-base.apk 4841642 bytes
app.apk 4859414 bytes
helper.apk 21019 bytes
```

group | compressed bytes | uncompressed bytes
---|---|---
dex | 4023693 | 7868692
res | 421307 | 798540
resources.arsc | 336696 | 336696
assets/dexopt | 22605 | 22605
lib/arm64-v8a | 8498 | 20328
lib/x86_64 | 6970 | 17528
lib/armeabi-v7a | 6523 | 13088
other | 5781 | 25608
META-INF | 847 | 1288
TOTAL (entries) | 4832920 | 9104373

## w29n26

```
part w29n26; APK: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
base APK: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642 bytes
host: 4 cpu, 15700 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
installed:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 21:22 EET
TZ: Sun 2026-12-13 21:22:58 EET; persist.sys.timezone Europe/Sofia
## 5a. Candidate fresh install, clock 13 Dec 2026 10:00 Europe/Sofia; the switch Settings › Известия › „Събития“ off
device date now: Sun Dec 13 10:00:02 EET 2026
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CAP notif/switch-off-1797189842: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
SWITCH „Събития“ → off: before [checked=true @ 540 987 (node android.view.View [0,867][1080,1108])] after [checked=false @ 540 987 (node android.view.View [0,867][1080,1108])]; desc: text="Напомнянията, зададени със звънчето на събитие"
SWITCH state read back: checked=false @ 540 987 (node android.view.View [0,867][1080,1108])
STATE n-switch-off: REMINDERS (0): 
WORK (0 event-reminder / live-update specs):
STATE n-switch-off: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-switch-off: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-switch-off: app jobs in JobScheduler: 0 []
## 5b. With the switch off, tap the bell of Игнажден: the snackbar with „Включи“; tap „Включи“ → switch on and the bell set
BELL before: off
CAP notif/n-snackbar: targets=9 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=2 | front: app | texts=12 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Виж публикацията
SNACKBAR: text SHOWN [text="Напомнянията за събития са изключени в Настройки › Известия."]; action „Включи“ SHOWN; bell not set
CAP notif/n-after-vklyuchi: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
AFTER „Включи“: bell SET; snackbar []
SWITCH state after „Включи“: checked=true @ 540 987 (node android.view.View [0,867][1080,1108])
STATE n-after-vklyuchi: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-after-vklyuchi: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-after-vklyuchi: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-after-vklyuchi: app jobs in JobScheduler: 0 []
## 5c. Switch off again; clock → 19 Dec 2026 18:00:20 (the Игнажден reminder time, 18:00 the day before): NO reminder
CAP notif/switch-off-1797190014: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
SWITCH „Събития“ → off: before [checked=true @ 540 987 (node android.view.View [0,867][1080,1108])] after [checked=false @ 540 987 (node android.view.View [0,867][1080,1108])]; desc: text="Напомнянията, зададени със звънчето на събитие"
SWITCH state: checked=false @ 540 987 (node android.view.View [0,867][1080,1108])
STATE n-before-off-fire: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-before-off-fire: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-before-off-fire: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-before-off-fire: app jobs in JobScheduler: 3 [JOB #u0a77/0: JOB #u0a77/5: JOB #u0a77/6: ]
EVENT REMINDER NOTIFICATIONS: 0 
device date now: Sat Dec 19 18:00:22 EET 2026
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
OFF: after 60 s at the reminder time: event-reminder notifications 0 (before 0)
STATE n-off-wait: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-off-wait: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-off-wait: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-off-wait: app jobs in JobScheduler: 3 [JOB #u0a77/0: JOB #u0a77/5: JOB #u0a77/6: ]
OFF: the Игнажден work is still ENQUEUED (no natural run after the clock jump) → cmd jobscheduler run -f org.chyavorec.app 5: Running job [FORCED]
EVENT REMINDER NOTIFICATIONS: 0 
OFF RESULT: event-reminder notifications 0 (before 0) — expected none new
STATE n-off-end: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-off-end: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-off-end: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-off-end: app jobs in JobScheduler: 2 [JOB #u0a77/7: JOB #u0a77/8: ]
OFF: WM lines since the jump: 
## 5d. Switch on; bell on „Нова година“ (21–23 Dec → reminder 20 Dec 18:00); clock → 20 Dec 2026 18:00:20: the reminder ARRIVES
CAP notif/switch-on-1797190195: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
SWITCH „Събития“ → on: before [checked=false @ 540 987 (node android.view.View [0,867][1080,1108])] after [checked=true @ 540 987 (node android.view.View [0,867][1080,1108])]; desc: text="Напомнянията, зададени със звънчето на събитие"
SWITCH state: checked=true @ 540 987 (node android.view.View [0,867][1080,1108])
(top_of opened a screen: content-desc="Петък, 18 декември 2026, днес" text="Коледа — Дядо Коледа пристига" text="18–23 декемв → back)
Игнажден bell after the silent reminder (informational): SET
CAP notif/n-ignazhden-after-off: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
CAP notif/n-bell-novagodina: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Понеделник, 21 декември 2026 · Нова година · 21–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Новогодишни тържества и прог · Добави в календара
BELL 'Нова година': now SET; snackbar []; leaf: content-desc="Понеделник, 21 декември 2026, Ден на св. Юлиания, след 2 дни" text="Нова година" text="21–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Но
STATE n-before-on-fire: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2026-12-21~2026-12-23:нова-година [Нова година] at 2026-12-20 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2026-12-20 18:00 EET job 10 ids ['ev:2026-12-21~2026-12-23:нова-година'] strings ['Нова година', '.ev:2026-12-21~2026-12-23:нова-година'] tags ['event-reminder:2031422445']
STATE n-before-on-fire: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-before-on-fire: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-before-on-fire: app jobs in JobScheduler: 3 [JOB #u0a77/10: JOB #u0a77/8: JOB #u0a77/9: ]
EVENT REMINDER NOTIFICATIONS: 0 
device date now: Sun Dec 20 18:00:22 EET 2026
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
ON: after up to 60 s at the reminder time: event-reminder notifications 0 (before 0)
STATE n-on-wait: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2026-12-21~2026-12-23:нова-година [Нова година] at 2026-12-20 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2026-12-20 18:00 EET job 10 ids ['ev:2026-12-21~2026-12-23:нова-година'] strings ['Нова година', '.ev:2026-12-21~2026-12-23:нова-година'] tags ['event-reminder:2031422445']
STATE n-on-wait: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-on-wait: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-on-wait: app jobs in JobScheduler: 3 [JOB #u0a77/10: JOB #u0a77/8: JOB #u0a77/9: ]
ON: the Нова година work is still ENQUEUED → cmd jobscheduler run -f org.chyavorec.app 10: Running job [FORCED]
EVENT REMINDER NOTIFICATIONS: 1 [Нова година]
ON RESULT: event-reminder notifications 1 (before 0) — expected one new for „Нова година“
ON shade: text="Android" content-desc="Батерията се зарежда – 100 процента." text="100%" text="16:01" content-desc="16:01" text="Вкл." content-desc="Wi-Fi,Сигналът за Wi-Fi е пълен.,AndroidWifi" text="Изкл." content-desc="Не безпокойте." text="Изкл." content-desc="Задали сте Вертикален режим,Автоматично завъртане на екрана" text="Изкл." content-desc="Режим за запазване на батерията" text="Вкл." content-desc
STATE n-on-end: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2026-12-21~2026-12-23:нова-година [Нова година] at 2026-12-20 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker SUCCEEDED due 2026-12-20 18:00 EET job 10 ids ['ev:2026-12-21~2026-12-23:нова-година'] strings ['Нова година', '.ev:2026-12-21~2026-12-23:нова-година'] tags ['event-reminder:2031422445']
STATE n-on-end: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-on-end: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-on-end: app jobs in JobScheduler: 2 [JOB #u0a77/11: JOB #u0a77/12: ]
ON: WM lines since the jump: 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-20 16:01 UTC
device date now: Sun Dec 13 19:33:26 UTC 2026
## Z0. Crashes and ANRs of the whole part
W29C w29n26 (API 26): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W29C w29n26 app FATAL blocks: 0; ANR of the app: 0
W29C w29n26 app log lines with events.key-migration / EventKey / WM errors: 
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.48 (2000800) | Профил: няма | Студен старт · 4 | Първи кадър: медиана 1001 мс, последен 1031 мс | Пълно показване: медиана 1304 мс, последно 1429 мс | Топъл старт · 1 | Първи кадър: медиана 149 мс, последен 149 мс | Насечени кадри по екрани | home:
DIAG SCREEN (scrolled): text="Версия 1.2.48 (2000800)" text="Профил: няма" text="Студен старт · 4" text="Първи кадър: медиана 1001 мс, последен 1031 мс" text="Пълно показване: медиана 1304 мс, последно 1429 мс" text="Топъл старт · 1" text="Първи кадър: медиана 149 мс, последен 149 мс" text="Насечени кадри по екрани" text="home: 74,0 % от 50 кадъра · най-бавен 396 мс" text="CPU време на кадъра (без видеокартата): средно 214 мс, най-бавен 521 мс" text="news: 64,5 % от 155 кадъра · най-бавен 206 мс" text="CPU време на кадъра (без видеокартата): средно 160 мс, най-бавен 390 мс" text="settings: 62,4 % от 410 кадъра · най-бавен 208 мс" text="CPU време на кадъра (без видеокартата): средно 142 мс, най-бавен 414 мс" text="e
APP W/E lines (pids ['5638', '6826', '7696', '10500']): 18 in 5 groups
       5  E/eglCodecCommon: glUtilsParamSize: unknow param #
       4  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       4  E/ResourceType: Style contains key with bad entry: #
       4  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#-e#f-#ec-#b#-b#a#c, generation=#)
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5638', '6826', '7696', '10500']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 4
   skipped-frames events=4 max=39 total=149
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w29n36x

```
part w29n36x; APK: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
base APK: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642 bytes
host: 4 cpu, 15983 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
installed:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 22:03 EET
TZ: Sun 2026-12-13 22:03:44 EET; persist.sys.timezone Europe/Sofia
## 5a. Candidate fresh install, clock 13 Dec 2026 10:00 Europe/Sofia; the switch Settings › Известия › „Събития“ off
device date now: Sun Dec 13 10:00:04 EET 2026
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CAP notif/switch-off-1797192353: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
SWITCH „Събития“ → off: before [checked=true @ 540 1052 (node android.view.View [0,932][1080,1173])] after [checked=false @ 540 1052 (node android.view.View [0,932][1080,1173])]; desc: text="Напомнянията, зададени със звънчето на събитие"
SWITCH state read back: checked=false @ 540 1052 (node android.view.View [0,932][1080,1173])
STATE n-switch-off: REMINDERS (0): 
WORK (0 event-reminder / live-update specs):
STATE n-switch-off: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-switch-off: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-switch-off: app jobs in JobScheduler: 0 []
## 5b. With the switch off, tap the bell of Игнажден: the snackbar with „Включи“; tap „Включи“ → switch on and the bell set
BELL before: off
CAP notif/n-snackbar: targets=10 MISSING=2 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=3 | front: app | texts=12 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Виж публикацията
SNACKBAR: text SHOWN [text="Напомнянията за събития са изключени в Настройки › Известия."]; action „Включи“ SHOWN; bell not set
CAP notif/n-after-vklyuchi: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
AFTER „Включи“: bell SET; snackbar []
SWITCH state after „Включи“: checked=true @ 540 1052 (node android.view.View [0,932][1080,1173])
STATE n-after-vklyuchi: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-after-vklyuchi: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-after-vklyuchi: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-after-vklyuchi: app jobs in JobScheduler: 0 []
## 5c. Switch off again; clock → 19 Dec 2026 18:00:20 (the Игнажден reminder time, 18:00 the day before): NO reminder
CAP notif/switch-off-1797192631: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
SWITCH „Събития“ → off: before [checked=true @ 540 1052 (node android.view.View [0,932][1080,1173])] after [checked=false @ 540 1052 (node android.view.View [0,932][1080,1173])]; desc: text="Напомнянията, зададени със звънчето на събитие"
SWITCH state: checked=false @ 540 1052 (node android.view.View [0,932][1080,1173])
STATE n-before-off-fire: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-before-off-fire: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-before-off-fire: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-before-off-fire: app jobs in JobScheduler: 0 []
EVENT REMINDER NOTIFICATIONS: 0 
device date now: Sat Dec 19 18:00:23 EET 2026
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
OFF: after 60 s at the reminder time: event-reminder notifications 0 (before 0)
STATE n-off-wait: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-off-wait: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-off-wait: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-off-wait: app jobs in JobScheduler: 0 []
OFF: the Игнажден work is still ENQUEUED (no natural run after the clock jump) → forced run of job 5: Could not find job 5 in package org.chyavorec.app / user 0; with -n androidx.work.systemjobscheduler: Running job [FORCED]
EVENT REMINDER NOTIFICATIONS: 0 
OFF RESULT: event-reminder notifications 0 (before 0) — expected none new
STATE n-off-end: REMINDERS (1): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
STATE n-off-end: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 0 ]
STATE n-off-end: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-off-end: app jobs in JobScheduler: 0 []
OFF: WM lines since the jump: 
## 5d. Switch on; bell on „Нова година“ (21–23 Dec → reminder 20 Dec 18:00); clock → 20 Dec 2026 18:00:20: the reminder ARRIVES
CAP notif/switch-on-1797192856: targets=9 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=18 ellipsized=0 | Известията се подготвят на с · Съобщения · Съобщения, изпратени от чита · Новини · Нова публикация в сайта · Събития
SWITCH „Събития“ → on: before [checked=false @ 540 1052 (node android.view.View [0,932][1080,1173])] after [checked=true @ 540 1052 (node android.view.View [0,932][1080,1173])]; desc: text="Напомнянията, зададени със звънчето на събитие"
SWITCH state: checked=true @ 540 1052 (node android.view.View [0,932][1080,1173])
Игнажден bell after the silent reminder (informational): SET
CAP notif/n-ignazhden-after-off: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
CAP notif/n-bell-novagodina: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Понеделник, 21 декември 2026 · Нова година · 21–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Новогодишни тържества и прог · Добави в календара
BELL 'Нова година': now SET; snackbar []; leaf: content-desc="Понеделник, 21 декември 2026, Ден на св. Юлиания, след 2 дни" text="Нова година" text="21–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Но
STATE n-before-on-fire: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2026-12-21~2026-12-23:нова-година [Нова година] at 2026-12-20 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2026-12-20 18:00 EET job 10 ids ['ev:2026-12-21~2026-12-23:нова-година'] strings ['Нова година', '.ev:2026-12-21~2026-12-23:нова-година'] tags ['event-reminder:2031422445']
STATE n-before-on-fire: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-before-on-fire: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-before-on-fire: app jobs in JobScheduler: 0 []
EVENT REMINDER NOTIFICATIONS: 0 
device date now: Sun Dec 20 18:00:23 EET 2026
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
EVENT REMINDER NOTIFICATIONS: 0 
ON: after up to 60 s at the reminder time: event-reminder notifications 0 (before 0)
STATE n-on-wait: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2026-12-21~2026-12-23:нова-година [Нова година] at 2026-12-20 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2026-12-20 18:00 EET job 10 ids ['ev:2026-12-21~2026-12-23:нова-година'] strings ['Нова година', '.ev:2026-12-21~2026-12-23:нова-година'] tags ['event-reminder:2031422445']
STATE n-on-wait: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-on-wait: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-on-wait: app jobs in JobScheduler: 0 []
ON: the Нова година work is still ENQUEUED → forced run of job 10: Could not find job 10 in package org.chyavorec.app / user 0; with -n androidx.work.systemjobscheduler: Running job [FORCED]
EVENT REMINDER NOTIFICATIONS: 1 [Нова година] when 2026-12-20 18:01 EET
ON RESULT: event-reminder notifications 1 (before 0) — expected one new for „Нова година“
ON shade: text="Chitalishte Yavorets" text="•" text="now" content-desc="Alerted" content-desc="Collapse" text="Напомняне за събитие" text="Нова година" text="Добави в календара" content-desc="Добави в календара" text="Маршрут" content-desc="Маршрут" text="Silent" content-desc="Clear all silent notifications" text="Need time to focus?" text="•" text="1 minute ago" 
STATE n-on-end: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2026-12-21~2026-12-23:нова-година [Нова година] at 2026-12-20 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job 5 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker SUCCEEDED due 2026-12-20 18:00 EET job 10 ids ['ev:2026-12-21~2026-12-23:нова-година'] strings ['Нова година', '.ev:2026-12-21~2026-12-23:нова-година'] tags ['event-reminder:2031422445']
STATE n-on-end: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events [PREF notify_events = 1 ]
STATE n-on-end: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 13 files
STATE n-on-end: app jobs in JobScheduler: 0 []
ON: WM lines since the jump: 
timezone → Etc/UTC: prop Etc/UTC; device Sun 2026-12-20 16:02 UTC
device date now: Sun Dec 13 20:18:37 UTC 2026
## Z0. Crashes and ANRs of the whole part
W29C w29n36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 1, app process deaths 0
W29C w29n36x app FATAL blocks: 0; ANR of the app: 0
12-13 20:03:05.447   638  2553 E ActivityManager: ANR in com.google.android.gms.persistent
12-13 20:03:05.447   638  2553 E ActivityManager: PID: 1339
12-13 20:03:05.447   638  2553 E ActivityManager: Reason: Broadcast of Intent { act=android.safetycenter.action.REFRESH_SAFETY_SOURCES flg=0x10000010 xflg=0x4 pkg=com.google.android.gms cmp=com.google.android.gms/.chimera.GmsIntentOperation
W29C w29n36x app log lines with events.key-migration / EventKey / WM errors: 12-13 20:03:25.839  2689  3443 I WM-WorkerWrapper: androidx.work.impl.WorkerStoppedException|
contact sheets: 2 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.48 (2000800) | Профил: чака | Студен старт · 4 | Първи кадър: медиана 2685 мс, последен 1952 мс | Пълно показване: медиана 3485 мс, последно 2449 мс | Топъл старт · 1 | Първи кадър: медиана 1591 мс, последен 1591 мс | Насечени кадри по екрани | not
DIAG SCREEN (scrolled): text="Профил: чака" text="Студен старт · 4" text="Първи кадър: медиана 2685 мс, последен 1952 мс" text="Пълно показване: медиана 3485 мс, последно 2449 мс" text="Топъл старт · 1" text="Първи кадър: медиана 1591 мс, последен 1591 мс" text="Насечени кадри по екрани" text="notifications: 5,4 % от 56 кадъра · най-бавен 249 мс" text="CPU време на кадъра (без видеокартата): средно 239 мс, най-бавен 492 мс" text="more: 4,6 % от 131 кадъра · най-бавен 335 мс" text="CPU време на кадъра (без видеокартата): средно 279 мс, най-бавен 642 мс" text="settings: 2,1 % от 237 кадъра · най-бавен 534 мс" text="CPU време на кадъра (без видеокартата): средно 330 мс, най-бавен 881 мс" text="event: 2,0 % от 50 кадър
APP W/E lines (pids ['4705', '6745', '7713', '11047']): 503 in 22 groups
     152  W/Codec2Client: query -- param skipped: index = #.
     110  W/ColorUtils: expected specified color aspects (#:#:#:#)
      44  W/HWUI: Image decoding logging dropped!
      39  E/MediaCodec: Media Quality Service not found.
      39  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      39  E/g.chyavorec.app: Failed to query component interface for required system resources: #
       9  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       7  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
       7  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
       7  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
       7  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
       7  W/HWUI: Unknown dataspace #
       5  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
       4  W/g.chyavorec.app: Missing inline cache for java.lang.Object w#.u(java.lang.Object)
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#
       4  W/g.chyavorec.app: Missing inline cache for void lt#.u()
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#d#-e#-#f#-#e#-d#d#df#e#, generation=#)
       2  W/g.chyavorec.app: Suspending all threads took: #.#ms
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at android.net.NetworkRequest android.net.Co
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(wmsSync-VRI[MainActivity]##) as ready
       2  E/SurfaceSyncGroup: Failed to receive transaction ready in #ms. Marking SurfaceSyncGroup(VRI[MainActivity]##) as ready
contact sheets: 3 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4705', '6745', '7713', '11047']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 42
   skipped-frames events=42 max=94 total=2084
== Davey: 68
   davey events=68 max=2948ms median=1018ms
== NativeLink: 7
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 1 block(s) {'ANR': 1} → crashes.txt
```

## w29u26

```
part w29u26; APK: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
base APK: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
installed:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
app locale: 
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
DEVICE locale -> bg-BG: data="LOCALE ok bg-BG"; config now: config: mcc310-mnc260-bg-rBG-ldltr-sw411dp-w411dp-h842dp-normal-long-notround-lowdr-nowidecg-port-notnight-420dpi-finger-keysexposed-nokeys-navhidden-nonav-v26
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 21:23 EET
TZ: Sun 2026-12-13 21:23:52 EET; persist.sys.timezone Europe/Sofia
## 1a. Install 1.2.47 (1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; ver) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia
device date now: Sun Dec 13 10:00:02 EET 2026
installed base: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642;  versionCode=2000700 minSdk=26 targetSdk=37  versionName=1.2.47 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
EVENTS base (13 Dec 2026 10:01 EET): 28 rows
EVLIST ref: 19 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН || 6 / ЯНУ / Богоявление / Традиционен народен и религиозен празник. / НА || 7 / ЯНУ / Ивановден · Стоян Михайловски / 170 г. от рождението на Стоя || 12 / ЯНУ / Джек Лондон / 150 г. от рождението на Джек Лондон — америка || 13 / ЯНУ / Тодор Каблешков / 175 г. от рождението на Тодор Каблешков — || 15 / ЯНУ / Силивистри / Св. Силвестър по стар стил (по нов стил — 2 ян || 17 / ЯНУ / Бенджамин Франклин / 320 г. от рождението на Бенджамин Фран || 18 / Райна Княгиня / 170 г. от рождението на Райна Княгиня — българска
1.2.47 list (reference): Новини|Абонирай се за календара|Изглед календар|# Календар|Всички|Библиотека|Народен обичай|20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН ОБИЧАЙ|6 / ЯНУ / Богоявление / Традиционен народен и религиозен празник. / НАРОДЕН ОБИЧ|7 / ЯНУ / Ивановден · Стоян Михайловски / 170 г. от рождението на Стоян Михайлов|12 / ЯНУ / Джек Лондон / 150 г. от рождението на Джек Лондон — американски писат|13 / ЯНУ / Тодор Каблешков / 175 г. от рождението на Тодор Каблешков — революцио|# Начало|# Каталог|
## 1b. On 1.2.47: bells on Игнажден (20.12), Силивистри (15.01, rolled to 2027) and — informational — Богоявление (06.01; the 2027 site title is „Богоявление · Йордановден“); pinned shortcuts to Игнажден and Силивистри
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, 
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Лев
CAP base/b-bell-bogoyavlenie: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Сряда, 6 януари 2027, Честит · Богоявление · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара
BELL 'Богоявление': now SET; snackbar []; leaf: content-desc="Сряда, 6 януари 2027, Честит Йордановден!, след 24 дни" text="Богоявление" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левск
PIN b-pin-ignazhden dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Игнажден" text="1 × 1" content-desc="Ширина 1 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
PIN b-pin-ignazhden: after the dialog: fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, 
PIN b-pin-silivistri dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Силивистри" text="1 × 1" content-desc="Ширина 1 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
PIN b-pin-silivistri: after the dialog: fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Лев
SHORTCUTS before:  |id=card flags=0x1a4 [ImMIrSr] shortLabel=Читателска карта disabledMessage=null dat=chyavorec://app/my/card  |id=scan flags=0x1a4 [ImMIrSr] shortLabel=Сканирай disabledMessage=null dat=chyavorec://app/scan  |id=catalog flags=0x1a4 [ImMIrSr] shortLabel=Каталог disabledMessage=null dat=chyavorec://app/catalog  |id=pin-event-65a25873 flags=0x86 [PIrSr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/event/event-72  |id=pin-event-eaae62c5 flags=0x86 [PIrSr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/event/event-05 
STATE before: REMINDERS (3): event-72 [Игнажден] at 2026-12-19 18:00 EET ; event-01 [Богоявление] at 2027-01-05 18:00 EET ; event-05 [Силивистри] at 2027-01-14 18:00 EET
WORK (3 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['event-72'] strings ['Игнажден', 'event-72'] tags ['event-reminder:278068974']
  EventReminderWorker ENQUEUED due 2027-01-05 18:00 EET job 6 ids ['event-01'] strings ['Богоявление', 'event-01'] tags ['event-reminder:278068756']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['event-05'] strings ['Силивистри', 'event-05'] tags ['event-reminder:278068760']
STATE before: event-keys prefs []; notify_events []
STATE before: public cache — events:list PRESENT, events:list#sha256 PRESENT, events:v2 absent, events:v2#sha256 absent; 12 files
STATE before: app jobs in JobScheduler: 0 []
## 1c. adb install -r of the candidate over 1.2.47 (data kept), then open it
adb install -r: Success; now:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
SHORTCUTS after-install-not-opened:  |id=card flags=0x1a4 [ImMIrSr] shortLabel=Читателска карта disabledMessage=null dat=chyavorec://app/my/card  |id=scan flags=0x1a4 [ImMIrSr] shortLabel=Сканирай disabledMessage=null dat=chyavorec://app/scan  |id=catalog flags=0x1a4 [ImMIrSr] shortLabel=Каталог disabledMessage=null dat=chyavorec://app/catalog  |id=pin-event-65a25873 flags=0x86 [PIrSr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/event/event-72  |id=pin-event-eaae62c5 flags=0x86 [PIrSr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/event/event-05 
first launch after the update: Status: ok TotalTime: 1214 WaitTime: 1226 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий п
after the first launch: FATAL(any process)=0 of the app=0 ANR=0; process 8951
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (5 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 9 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker CANCELLED due 2026-12-19 18:00 EET job None ids ['event-72'] strings ['Игнажден', 'event-72'] tags ['event-reminder:278068974']
  EventReminderWorker CANCELLED due 2027-01-05 18:00 EET job None ids ['event-01'] strings ['Богоявление', 'event-01'] tags ['event-reminder:278068756']
  EventReminderWorker CANCELLED due 2027-01-14 18:00 EET job None ids ['event-05'] strings ['Силивистри', 'event-05'] tags ['event-reminder:278068760']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 12 files
STATE after-open: app jobs in JobScheduler: 4 [JOB #u0a79/10: JOB #u0a79/7: JOB #u0a79/8: JOB #u0a79/9: ]
SHORTCUTS after-open:  |id=card flags=0x1a4 [ImMIrSr] shortLabel=Читателска карта disabledMessage=null dat=chyavorec://app/my/card  |id=scan flags=0x1a4 [ImMIrSr] shortLabel=Сканирай disabledMessage=null dat=chyavorec://app/scan  |id=catalog flags=0x1a4 [ImMIrSr] shortLabel=Каталог disabledMessage=null dat=chyavorec://app/catalog  |id=pin-event-65a25873 flags=0x86 [PIrSr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/event/ev:2026-12-20:игнажден  |id=pin-event-eaae62c5 flags=0x86 [PIrSr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/event/ev:2027-01-15:силивистри 
## 1d. The bells in the UI after the update (leaves of Игнажден, Силивистри, Богоявление); the pinned shortcuts
(top_of opened a screen: content-desc="Петък, 18 декември 2026, след 5 дни" text="Коледа — Дядо Коледа пристига" text="18–23  → back)
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-leaf-bogoyavlenie: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Сряда, 6 януари 2027, Честит · Богоявление · Йордановден · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара · Напомни ми
UPGRADE bell Богоявление · Йордановден (informational): off
CAP upgraded/u-sc-ignazhden-opened: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
HOME SHORTCUT 'Игнажден' tapped → fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="Добави в календара" text="Премахни напомнянето" text="Маршрут" text="Виж публикацията" content-desc=
CAP upgraded/u-sc-silivistri-opened: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
HOME SHORTCUT 'Силивистри' tapped → fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по нов стил — 2 януари). Традиционен народен празник." text="Добави в календара" text="Премахни напомняне
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (5 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 9 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker CANCELLED due 2026-12-19 18:00 EET job None ids ['event-72'] strings ['Игнажден', 'event-72'] tags ['event-reminder:278068974']
  EventReminderWorker CANCELLED due 2027-01-05 18:00 EET job None ids ['event-01'] strings ['Богоявление', 'event-01'] tags ['event-reminder:278068756']
  EventReminderWorker CANCELLED due 2027-01-14 18:00 EET job None ids ['event-05'] strings ['Силивистри', 'event-05'] tags ['event-reminder:278068760']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 12 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## 2. The events list on the candidate (13 Dec 2026 10:00): cards, order, the calendar, the leaves
EVENTS dec13 (13 Dec 2026 10:09 EET): 27 rows
EVLIST dec13: 18 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в чита || 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН || 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалищ || ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск || 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен || 7 / ЯНУ / Ивановден / Традиционен народен и религиозен празник. / НАРО
  PASS no „Повтаря се всяка година“ text in the list
  PASS Никулден (6 Dec, past) absent: absent
  PASS Коледа listed with 18–23 and ДЕК: 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в читалището и ДГ „Дъга“. / КОЛЕДНО
  PASS Игнажден listed with 20: 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН ОБИЧАЙ
  PASS Нова година listed with 21–23: 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалището. / КОЛЕДНО
  PASS Празник на пелина listed with no day (month only): ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. / ФОЛКЛОР
  PASS Блага Димитрова 2 ЯНУ: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  PASS Умберто Еко 5 ЯНУ: 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италиански писател и философ (1932–2016). / БИБЛИ
  PASS order Коледа < Игнажден < Нова година < Празник на пелина < Блага Димитрова < Умберто Еко: [7, 8, 9, 10, 11, 20]
  PASS no 2026 January event (Джек Лондон, Тодор Каблешков, Бенджамин Франклин, Райна Княгиня, Стоян Михайловски, old „Богоявление“) in the list: []
  PASS the 2027 „Богоявление · Йордановден“ is listed: 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен празник. / НАРОДЕН ОБИЧАЙ
EVCHECK dec13: PASS (11/11)
CAP list-dec13/cal-dec13: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=96 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CALENDAR dec13: marked days: [18, 19, 20, 21, 22, 23]; today cell: [13 декември 2026, днес]; header: text="Декември 2026" 
CAP list-dec13/leaf-xmas: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026, сле · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec13/leaf-xmas-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026, сле · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec13/leaf-xmas-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026, сле · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
LEAF leaf-xmas: content-desc="Петък, 18 декември 2026, след 5 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Напомни ми" text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-xmas: „Повтаря се“ absent; bell not set (Напомни ми)
LEAF Коледа: period line „18–23 декември 2026“ SHOWN
CAP list-dec13/leaf-pelin: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | „Празник на пелина“ · декември 2026 — без точен де · Фолклор · НЧ „Васил Левски – 1922“, пл · Участие на фолклорната група · Маршрут
CAP list-dec13/leaf-pelin-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | „Празник на пелина“ · декември 2026 — без точен де · Фолклор · НЧ „Васил Левски – 1922“, пл · Участие на фолклорната група · Маршрут
CAP list-dec13/leaf-pelin-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | „Празник на пелина“ · декември 2026 — без точен де · Фолклор · НЧ „Васил Левски – 1922“, пл · Участие на фолклорната група · Маршрут
LEAF leaf-pelin: text="„Празник на пелина“" text="декември 2026 — без точен ден" text="Фолклор" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Участие на фолклорната група — с. Змейово." text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-pelin: „Повтаря се“ absent; bell no bell button
LEAF Празник на пелина: undated line SHOWN („декември 2026 — без точен ден“)
CAP list-dec13/leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
CAP list-dec13/leaf-ignazhden-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
CAP list-dec13/leaf-ignazhden-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
LEAF leaf-ignazhden: content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="Добави в календара" text="Премахни напомнянето" text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-ignazhden: „Повтаря се“ absent; bell SET (Премахни напомнянето)
## 3. Home: „Предстоящи събития“ and the 30-day count (expected 8: Коледа, Игнажден, Нова година, Блага Димитрова, Умберто Еко, Богоявление · Йордановден, Ивановден, Стефан Кралев); the main widget
PIN main dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Читалище Яворец" text="4 × 2" content-desc="Ширина 4 и височина 2" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
WIDGET widget-dec13: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-dec13: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_logo widget_next_event_label widget_open widget_open_do]; bounds [44 490 830 1196]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристиг
WIDGET widget-dec13: bound ids [id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET dec13 texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Игнажден|20 декември 2026|
## 4a. Clock → 21 Dec 2026 10:00: Коледа is ongoing
device date now: Mon Dec 21 10:00:02 EET 2026
EVENTS dec21 (21 Dec 2026 10:00 EET): 27 rows
EVLIST dec21: 18 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в чита || 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалищ || ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск || 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен || 7 / ЯНУ / Ивановден / Традиционен народен и религиозен празник. / НАРО || 9 / ЯНУ / Стефан Кралев / 100 г. от рождението на Стефан Кралев — бълг
  PASS no „Повтаря се всяка година“ text in the list
  PASS Коледа (18–23, ongoing) still listed: 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в читалището и ДГ „Дъга“. / КОЛЕДНО
  PASS Коледа comes before Нова година and January: (7, 8, 10)
  PASS Игнажден (20 Dec, past) absent: absent
  PASS Нова година (21–23) listed: 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалището. / КОЛЕДНО
  PASS Празник на пелина (December, no day) still listed: ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. / ФОЛКЛОР
  PASS Блага Димитрова listed: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  PASS no 2026 January event: []
EVCHECK dec21: PASS (8/8)
CAP list-dec21/leaf-xmas-dec21: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026, дне · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec21/leaf-xmas-dec21-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026, дне · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec21/leaf-xmas-dec21-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026, дне · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
LEAF leaf-xmas-dec21: content-desc="Петък, 18 декември 2026, днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-xmas-dec21: „Повтаря се“ absent; bell no bell button
LEAF Коледа on 21 Dec: countdown 'днес' shown
WIDGET widget-dec21: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-dec21: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_logo widget_next_event_label widget_open widget_open_do]; bounds [44 490 830 1196]; texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 20
WIDGET widget-dec21: bound ids [id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET dec21 texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Нова година|21–23 декември 2026|
STATE dec21: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job None ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE dec21: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE dec21: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 17 files
STATE dec21: app jobs in JobScheduler: 3 [JOB #u0a79/10: JOB #u0a79/16: JOB #u0a79/17: ]
EVENT REMINDER NOTIFICATIONS: 1 [Игнажден]
## 4b. Clock → 1 Jan 2027 10:00: December is gone, January 2027 is listed
device date now: Fri Jan  1 10:00:02 EET 2027
EVENTS jan01 (01 Jan 2027 10:00 EET): 28 rows
EVLIST jan01: 19 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск || 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен || 7 / ЯНУ / Ивановден / Традиционен народен и религиозен празник. / НАРО || 9 / ЯНУ / Стефан Кралев / 100 г. от рождението на Стефан Кралев — бълг || БИБЛИОТЕКА || 15 / ЯНУ / Силивистри / Св. Силвестър по стар стил (по нов стил — 2 ян || 15 / ЯНУ / Жан-Батист Молиер / 405 г. от рождението на Жан-Батист Моли
  PASS no „Повтаря се всяка година“ text in the list
  PASS no December 2026 event (Коледа, Игнажден, Нова година, Празник на пелина): []
  PASS January 2027 listed: Блага Димитрова (2 ЯНУ) before Умберто Еко: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  PASS Умберто Еко listed: 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италиански писател и философ (1932–2016). / БИБЛИ
  PASS no 2026 January event: []
EVCHECK jan01: PASS (5/5)
CAP list-jan01/cal-jan01: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=95 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Януари 2027
CALENDAR jan01: marked days: [2, 5, 6, 7, 9, 15, 18, 21, 23, 31]; today cell: [1 януари 2027, днес]; header: text="Януари 2027" 
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME jan01 count: [45-ти общински фолклорен събор на народното творчество „От Т | 105 години история | 2446 документа в каталога | 11 събития през следващите 30 дни]
WIDGET widget-jan01: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-jan01: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_logo widget_next_event_label widget_open widget_open_do]; bounds [44 490 830 1196]; texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|Блага Димитрова|2 януари 2027|Умберто Еко|5 яну
WIDGET widget-jan01: bound ids [id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET jan01 texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|Блага Димитрова|2 януари 2027|Умберто Еко|5 януари 2027|
STATE jan01: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE jan01: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE jan01: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 18 files
STATE jan01: app jobs in JobScheduler: 3 [JOB #u0a79/10: JOB #u0a79/19: JOB #u0a79/20: ]
timezone → Etc/UTC: prop Etc/UTC; device Fri 2027-01-01 08:02 UTC
device date now: Sun Dec 13 19:41:58 UTC 2026
## Z0. Crashes and ANRs of the whole part
W29C w29u26 (API 26): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W29C w29u26 app FATAL blocks: 0; ANR of the app: 0
W29C w29u26 app log lines with events.key-migration / EventKey / WM errors: 
contact sheets: 13 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.48 (2000800) | Профил: няма | Първи старт след обновяването | Първи кадър 1193 мс, пълно показване 1623 мс | Студен старт · 5 | Първи кадър: медиана 1213 мс, последен 1034 мс | Пълно показване: медиана 1556 мс, последно 1245 мс | Топъл старт · 2 | 
DIAG SCREEN (scrolled): text="Пълно показване: медиана 1556 мс, последно 1245 мс" text="Топъл старт · 2" text="Първи кадър: медиана 279 мс, последен 233 мс" text="Насечени кадри по екрани" text="event: 69,5 % от 167 кадъра · най-бавен 255 мс" text="CPU време на кадъра (без видеокартата): средно 172 мс, най-бавен 558 мс" text="news: 68,5 % от 689 кадъра · най-бавен 257 мс" text="CPU време на кадъра (без видеокартата): средно 178 мс, най-бавен 413 мс" text="settings: 45,5 % от 33 кадъра · най-бавен 211 мс" text="CPU време на кадъра (без видеокартата): средно 159 мс, най-бавен 440 мс" text="home: 42,3 % от 777 кадъра · най-бавен 789 мс" text="CPU време на кадъра (без видеокартата): средно 214 мс, най-бавен 948 мс" tex
APP W/E lines (pids ['6052', '8951', '10457', '12697', '13276', '14703', '15940']): 45 in 8 groups
      12  E/eglCodecCommon: glUtilsParamSize: unknow param #
       9  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       9  E/ResourceType: Style contains key with bad entry: #
       9  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=a#df#-#ca#-#ea#-a#-#f#c#f#d, generation=#)
       2  W/zygote64: Long wait of #.#ms for Thread[#,tid=#,Suspended,Thread*=#,peer=#,"DefaultDispatcher-worker-#"] suspension!
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#ed#-#c-#cd-#a#d-c#e#b#cfb, generation=#)
       1  W/zygote64: No such thread id for suspend: #
contact sheets: 14 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['6052', '8951', '10457', '12697', '13276', '14703', '15940']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 9
   skipped-frames events=9 max=40 total=317
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

## w29u36x

```
part w29u36x; APK: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
base APK: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642 bytes
host: 4 cpu, 15700 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
installed:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 21:23 EET
TZ: Sun 2026-12-13 21:23:46 EET; persist.sys.timezone Europe/Sofia
## 1a. Install 1.2.47 (1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; ver) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia
device date now: Sun Dec 13 10:00:03 EET 2026
installed base: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642;  versionCode=2000700 minSdk=26 targetSdk=37  versionName=1.2.47 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
EVENTS base (13 Dec 2026 10:01 EET): 24 rows
EVLIST ref: 20 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || Читалище || 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН || 6 / ЯНУ / Богоявление / Традиционен народен и религиозен празник. / НА || 7 / ЯНУ / Ивановден · Стоян Михайловски / 170 г. от рождението на Стоя || 12 / ЯНУ / Джек Лондон / 150 г. от рождението на Джек Лондон — америка || 13 / ЯНУ / Тодор Каблешков / 175 г. от рождението на Тодор Каблешков — || Силивистри || 15 / ЯНУ / Силивистри / Св. Силвестър по стар стил (по нов стил — 2 ян
1.2.47 list (reference): Новини|Абонирай се за календара|Изглед календар|# Календар|Всички|Библиотека|Народен обичай|Читалище|20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН ОБИЧАЙ|6 / ЯНУ / Богоявление / Традиционен народен и религиозен празник. / НАРОДЕН ОБИЧ|7 / ЯНУ / Ивановден · Стоян Михайловски / 170 г. от рождението на Стоян Михайлов|12 / ЯНУ / Джек Лондон / 150 г. от рождението на Джек Лондон — американски писат|13 / ЯНУ / Тодор Каблешков / 175 г. от рождението на Тодор Каблешков — революцио|Силивистри|
## 1b. On 1.2.47: bells on Игнажден (20.12), Силивистри (15.01, rolled to 2027) and — informational — Богоявление (06.01; the 2027 site title is „Богоявление · Йордановден“); pinned shortcuts to Игнажден and Силивистри
CAP base/b-bell-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара
BELL 'Игнажден': now SET; snackbar []; leaf: content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, 
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Лев
CAP base/b-bell-bogoyavlenie: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Сряда, 6 януари 2027, Честит · Богоявление · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара
BELL 'Богоявление': now SET; snackbar []; leaf: content-desc="Сряда, 6 януари 2027, Честит Йордановден!, след 24 дни" text="Богоявление" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левск
PIN b-pin-ignazhden dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Игнажден widget, 1 wide by 1 high" text="Игнажден" text="1 × 1" text="Cancel" text="Add to home screen" 
PIN b-pin-ignazhden: after the dialog: fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, 
PIN b-pin-silivistri dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Силивистри widget, 1 wide by 1 high" text="Силивистри" text="1 × 1" text="Cancel" text="Add to home screen" 
PIN b-pin-silivistri: after the dialog: fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Лев
SHORTCUTS before:  |id=pin-event-eaae62c5 flags=0x86 [PinIc-rStr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/...  |id=pin-event-65a25873 flags=0x86 [PinIc-rStr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/...  |id=catalog flags=0x1a4 [ImManIc-rStr] shortLabel=Catalogue disabledMessage=null dat=chyavorec://app/...  |id=scan flags=0x1a4 [ImManIc-rStr] shortLabel=Scan disabledMessage=null dat=chyavorec://app/...  |id=card flags=0x1a4 [ImManIc-rStr] shortLabel=Library card disabledMessage=null dat=chyavorec://app/... 
STATE before: REMINDERS (3): event-72 [Игнажден] at 2026-12-19 18:00 EET ; event-01 [Богоявление] at 2027-01-05 18:00 EET ; event-05 [Силивистри] at 2027-01-14 18:00 EET
WORK (3 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 4 ids ['event-72'] strings ['Игнажден', 'event-72'] tags ['event-reminder:278068974']
  EventReminderWorker ENQUEUED due 2027-01-05 18:00 EET job 6 ids ['event-01'] strings ['Богоявление', 'event-01'] tags ['event-reminder:278068756']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 5 ids ['event-05'] strings ['Силивистри', 'event-05'] tags ['event-reminder:278068760']
STATE before: event-keys prefs []; notify_events []
STATE before: public cache — events:list PRESENT, events:list#sha256 PRESENT, events:v2 absent, events:v2#sha256 absent; 12 files
STATE before: app jobs in JobScheduler: 0 []
## 1c. adb install -r of the candidate over 1.2.47 (data kept), then open it
adb install -r: Success; now:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
SHORTCUTS after-install-not-opened:  |id=pin-event-eaae62c5 flags=0x86 [PinIc-rStr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/...  |id=pin-event-65a25873 flags=0x86 [PinIc-rStr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/...  |id=catalog flags=0x1a4 [ImManIc-rStr] shortLabel=Catalogue disabledMessage=null dat=chyavorec://app/...  |id=scan flags=0x1a4 [ImManIc-rStr] shortLabel=Scan disabledMessage=null dat=chyavorec://app/...  |id=card flags=0x1a4 [ImManIc-rStr] shortLabel=Library card disabledMessage=null dat=chyavorec://app/... 
first launch after the update: Status: ok LaunchState: COLD TotalTime: 1957 WaitTime: 2032 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий п
after the first launch: FATAL(any process)=0 of the app=0 ANR=0; process 8064
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (5 event-reminder / live-update specs):
  EventReminderWorker CANCELLED due 2026-12-19 18:00 EET job None ids ['event-72'] strings ['Игнажден', 'event-72'] tags ['event-reminder:278068974']
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 9 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker CANCELLED due 2027-01-05 18:00 EET job None ids ['event-01'] strings ['Богоявление', 'event-01'] tags ['event-reminder:278068756']
  EventReminderWorker CANCELLED due 2027-01-14 18:00 EET job None ids ['event-05'] strings ['Силивистри', 'event-05'] tags ['event-reminder:278068760']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 12 files
STATE after-open: app jobs in JobScheduler: 0 []
SHORTCUTS after-open:  |id=pin-event-eaae62c5 flags=0x86 [PinIc-rStr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/...  |id=pin-event-65a25873 flags=0x86 [PinIc-rStr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/...  |id=catalog flags=0x1a4 [ImManIc-rStr] shortLabel=Catalogue disabledMessage=null dat=chyavorec://app/...  |id=scan flags=0x1a4 [ImManIc-rStr] shortLabel=Scan disabledMessage=null dat=chyavorec://app/...  |id=card flags=0x1a4 [ImManIc-rStr] shortLabel=Library card disabledMessage=null dat=chyavorec://app/... 
## 1d. The bells in the UI after the update (leaves of Игнажден, Силивистри, Богоявление); the pinned shortcuts
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
UPGRADE bell Игнажден: SET (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-leaf-bogoyavlenie: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Сряда, 6 януари 2027, Честит · Богоявление · Йордановден · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара · Напомни ми
UPGRADE bell Богоявление · Йордановден (informational): off
CAP upgraded/u-sc-ignazhden-opened: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
HOME SHORTCUT 'Игнажден' tapped → fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="Добави в календара" text="Премахни напомнянето" text="Маршрут" text="Виж публикацията" content-desc=
CAP upgraded/u-sc-silivistri-opened: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
HOME SHORTCUT 'Силивистри' tapped → fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по нов стил — 2 януари). Традиционен народен празник." text="Добави в календара" text="Премахни напомняне
STATE after-ui: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (5 event-reminder / live-update specs):
  EventReminderWorker CANCELLED due 2026-12-19 18:00 EET job None ids ['event-72'] strings ['Игнажден', 'event-72'] tags ['event-reminder:278068974']
  EventReminderWorker ENQUEUED due 2026-12-19 18:00 EET job 9 ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker CANCELLED due 2027-01-05 18:00 EET job None ids ['event-01'] strings ['Богоявление', 'event-01'] tags ['event-reminder:278068756']
  EventReminderWorker CANCELLED due 2027-01-14 18:00 EET job None ids ['event-05'] strings ['Силивистри', 'event-05'] tags ['event-reminder:278068760']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 12 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## 2. The events list on the candidate (13 Dec 2026 10:00): cards, order, the calendar, the leaves
EVENTS dec13 (13 Dec 2026 10:11 EET): 23 rows
EVLIST dec13: 19 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || Читалище || 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в чита || 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН || 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалищ || ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || Умберто Еко || НАРОДЕН ОБИЧАЙ
  PASS no „Повтаря се всяка година“ text in the list
  PASS Никулден (6 Dec, past) absent: absent
  PASS Коледа listed with 18–23 and ДЕК: 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в читалището и ДГ „Дъга“. / КОЛЕДНО
  PASS Игнажден listed with 20: 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН ОБИЧАЙ
  PASS Нова година listed with 21–23: 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалището. / КОЛЕДНО
  PASS Празник на пелина listed with no day (month only): ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. / ФОЛКЛОР
  PASS Блага Димитрова 2 ЯНУ: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  PASS Умберто Еко 5 ЯНУ: 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италиански писател и философ (1932–2016). / БИБЛИ
  PASS order Коледа < Игнажден < Нова година < Празник на пелина < Блага Димитрова < Умберто Еко: [8, 9, 10, 11, 12, 18]
  PASS no 2026 January event (Джек Лондон, Тодор Каблешков, Бенджамин Франклин, Райна Княгиня, Стоян Михайловски, old „Богоявление“) in the list: []
  PASS the 2027 „Богоявление · Йордановден“ is listed: 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен празник. / НАРОДЕН ОБИЧАЙ
EVCHECK dec13: PASS (11/11)
CAP list-dec13/cal-dec13: targets=20 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=97 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Декември 2026
CALENDAR dec13: marked days: [18, 19, 20, 21, 22, 23]; today cell: [13 декември 2026, днес]; header: text="Декември 2026" 
CAP list-dec13/leaf-xmas: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026, сле · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec13/leaf-xmas-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026, сле · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec13/leaf-xmas-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 18 декември 2026, сле · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
LEAF leaf-xmas: content-desc="Петък, 18 декември 2026, след 5 дни" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Напомни ми" text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-xmas: „Повтаря се“ absent; bell not set (Напомни ми)
LEAF Коледа: period line „18–23 декември 2026“ SHOWN
CAP list-dec13/leaf-pelin: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | „Празник на пелина“ · декември 2026 — без точен де · Фолклор · НЧ „Васил Левски – 1922“, пл · Участие на фолклорната група · Маршрут
CAP list-dec13/leaf-pelin-2: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | „Празник на пелина“ · декември 2026 — без точен де · Фолклор · НЧ „Васил Левски – 1922“, пл · Участие на фолклорната група · Маршрут
CAP list-dec13/leaf-pelin-3: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | „Празник на пелина“ · декември 2026 — без точен де · Фолклор · НЧ „Васил Левски – 1922“, пл · Участие на фолклорната група · Маршрут
LEAF leaf-pelin: text="„Празник на пелина“" text="декември 2026 — без точен ден" text="Фолклор" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Участие на фолклорната група — с. Змейово." text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-pelin: „Повтаря се“ absent; bell no bell button
LEAF Празник на пелина: undated line SHOWN („декември 2026 — без точен ден“)
CAP list-dec13/leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
CAP list-dec13/leaf-ignazhden-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
CAP list-dec13/leaf-ignazhden-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Премахни напомнянето
LEAF leaf-ignazhden: content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="Добави в календара" text="Премахни напомнянето" text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-ignazhden: „Повтаря се“ absent; bell SET (Премахни напомнянето)
## 3. Home: „Предстоящи събития“ and the 30-day count (expected 8: Коледа, Игнажден, Нова година, Блага Димитрова, Умберто Еко, Богоявление · Йордановден, Ивановден, Стефан Кралев); the main widget
HOME dec13 upcoming: Предстоящи събития | Всички | Начало | Каталог | Моето | Новини | Още
HOME dec13 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 20 | ДЕК | Игнажден | Традиционен народен обичай — Игнажден. | НАРОДЕН ОБИЧАЙ | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec13 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 20 | ДЕК | Игнажден | Традиционен народен обичай — Игнажден. | НАРОДЕН ОБИЧАЙ | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec13 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 20 | ДЕК | Игнажден | Традиционен народен обичай — Игнажден. | НАРОДЕН ОБИЧАЙ | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec13 count: [45-ти общински фолклорен събор на народното творчество „От Т | 104 години история | 2446 документа в каталога | 8 събития през следващите 30 дни]
PIN main dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Chitalishte Yavorets" text="Touch &amp; hold the widget to move it around the home screen" content-desc="Chitalishte Yavorets widget, 4 wide by 2 high Due dates, the next event and a quick scan" content-desc="Chitalishte Yavorets" text="Chitalishte Yavorets" text="Scan" text="Catalogue" text="
WIDGET widget-dec13: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-dec13: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 538 1013 1126]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа присти
WIDGET widget-dec13: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET dec13 texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Игнажден|20 декември 2026|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
## 4a. Clock → 21 Dec 2026 10:00: Коледа is ongoing
device date now: Mon Dec 21 10:00:02 EET 2026
EVENTS dec21 (21 Dec 2026 10:01 EET): 24 rows
EVLIST dec21: 20 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || Читалище || 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в чита || 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалищ || ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск || КОЛЕДНО || 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен
  PASS no „Повтаря се всяка година“ text in the list
  PASS Коледа (18–23, ongoing) still listed: 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в читалището и ДГ „Дъга“. / КОЛЕДНО
  PASS Коледа comes before Нова година and January: (8, 9, 11)
  PASS Игнажден (20 Dec, past) absent: absent
  PASS Нова година (21–23) listed: 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалището. / КОЛЕДНО
  PASS Празник на пелина (December, no day) still listed: ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. / ФОЛКЛОР
  PASS Блага Димитрова listed: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  PASS no 2026 January event: []
EVCHECK dec21: PASS (8/8)
CAP list-dec21/leaf-xmas-dec21: targets=6 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 18 декември 2026, дне · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec21/leaf-xmas-dec21-2: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026, дне · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
CAP list-dec21/leaf-xmas-dec21-3: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Петък, 18 декември 2026, дне · Коледа — Дядо Коледа пристиг · 18–23 декември 2026 · НЧ „Васил Левски – 1922“, пл · Коледни тържества в читалище · Добави в календара
LEAF leaf-xmas-dec21: content-desc="Петък, 18 декември 2026, днес" text="Коледа — Дядо Коледа пристига" text="18–23 декември 2026" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Коледни тържества в читалището и ДГ „Дъга“." text="Добави в календара" text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-xmas-dec21: „Повтаря се“ absent; bell no bell button
LEAF Коледа on 21 Dec: countdown 'днес' shown
HOME dec21 upcoming: Предстоящи събития | Всички | Начало | Каталог | Моето | Новини | Още
HOME dec21 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 21–23 | ДЕК | Нова година | Новогодишни тържества и програма в читалището. | КОЛЕДНО | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec21 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 21–23 | ДЕК | Нова година | Новогодишни тържества и програма в читалището. | КОЛЕДНО | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec21 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 21–23 | ДЕК | Нова година | Новогодишни тържества и програма в читалището. | КОЛЕДНО | БИБЛИОТЕКА | Нови постъпления | Към каталога
WIDGET widget-dec21: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-dec21: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 538 1013 1126]; texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2
WIDGET widget-dec21: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET dec21 texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Нова година|21–23 декември 2026|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
STATE dec21: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (2 event-reminder / live-update specs):
  EventReminderWorker SUCCEEDED due 2026-12-19 18:00 EET job None ids ['ev:2026-12-20:игнажден'] strings ['Игнажден', 'ev:2026-12-20:игнажден'] tags ['event-reminder:42000038']
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE dec21: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE dec21: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 14 files
STATE dec21: app jobs in JobScheduler: 0 []
EVENT REMINDER NOTIFICATIONS: 1 [Игнажден] when 2026-12-21 10:00 EET
## 4b. Clock → 1 Jan 2027 10:00: December is gone, January 2027 is listed
device date now: Fri Jan  1 10:00:03 EET 2027
EVENTS jan01 (01 Jan 2027 10:01 EET): 24 rows
EVLIST jan01: 20 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || Читалище || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск || 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен || 7 / ЯНУ / Ивановден / Традиционен народен и религиозен празник. / НАРО || 9 / ЯНУ / Стефан Кралев / 100 г. от рождението на Стефан Кралев — бълг || Силивистри || 5 / ЯНУ / 95 г. от рождението на Умберто Еко — италиански писател и фи
  PASS no „Повтаря се всяка година“ text in the list
  PASS no December 2026 event (Коледа, Игнажден, Нова година, Празник на пелина): []
  PASS January 2027 listed: Блага Димитрова (2 ЯНУ) before Умберто Еко: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  PASS Умберто Еко listed: 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италиански писател и философ (1932–2016). / БИБЛИ
  PASS no 2026 January event: []
EVCHECK jan01: PASS (5/5)
CAP list-jan01/cal-jan01: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=97 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Януари 2027
CALENDAR jan01: marked days: [2, 5, 6, 7, 9, 15, 18, 21, 23, 31]; today cell: [1 януари 2027, днес]; header: text="Януари 2027" 
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
WIDGET widget-jan01: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-jan01: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 538 1013 1126]; texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|Блага Димитрова|2 януари 2027|Умберто Еко|5 ян
WIDGET widget-jan01: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET jan01 texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|Блага Димитрова|2 януари 2027|Умберто Еко|5 януари 2027|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
STATE jan01: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK (1 event-reminder / live-update specs):
  EventReminderWorker ENQUEUED due 2027-01-14 18:00 EET job 10 ids ['ev:2027-01-15:силивистри'] strings ['Силивистри', '"ev:2027-01-15:силивистри'] tags ['event-reminder:1940081566']
STATE jan01: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE jan01: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 15 files
STATE jan01: app jobs in JobScheduler: 0 []
timezone → Etc/UTC: prop Etc/UTC; device Fri 2027-01-01 08:02 UTC
device date now: Sun Dec 13 19:46:48 UTC 2026
## Z0. Crashes and ANRs of the whole part
W29C w29u36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W29C w29u36x app FATAL blocks: 0; ANR of the app: 0
W29C w29u36x app log lines with events.key-migration / EventKey / WM errors: 
contact sheets: 13 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.48 (2000800) | Профил: чака | Първи старт след обновяването | Първи кадър 1584 мс, пълно показване 1876 мс | Студен старт · 5 | Първи кадър: медиана 2185 мс, последен 1656 мс | Пълно показване: медиана 2623 мс, последно 2037 мс | Топъл старт · 2 | 
DIAG SCREEN (scrolled): text="Студен старт · 5" text="Първи кадър: медиана 2185 мс, последен 1656 мс" text="Пълно показване: медиана 2623 мс, последно 2037 мс" text="Топъл старт · 2" text="Първи кадър: медиана 706 мс, последен 470 мс" text="Насечени кадри по екрани" text="news: 0,4 % от 536 кадъра · най-бавен 244 мс" text="CPU време на кадъра (без видеокартата): средно 256 мс, най-бавен 633 мс" text="home: 0,2 % от 1083 кадъра · най-бавен 1217 мс" text="CPU време на кадъра (без видеокартата): средно 285 мс, най-бавен 1744 мс" text="event: 0,0 % от 92 кадъра · най-бавен 786 мс" text="CPU време на кадъра (без видеокартата): средно 302 мс, най-бавен 1285 мс" text="settings: 0,0 % от 37 кадъра · най-бавен 213 мс" text=
APP W/E lines (pids ['4570', '8064', '9671', '11798', '12434', '14300', '15622']): 1141 in 33 groups
     356  W/Codec2Client: query -- param skipped: index = #.
     255  W/ColorUtils: expected specified color aspects (#:#:#:#)
     104  W/HWUI: Image decoding logging dropped!
      89  E/MediaCodec: Media Quality Service not found.
      89  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      89  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      19  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      13  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      13  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
      13  W/HWUI: Unknown dataspace #
       6  W/g.chyavorec.app: Suspending all threads took: #.#ms
       5  W/AMessage: failed to deliver message as target handler # is gone.
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#ccbde#
       4  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bfcf#-#fe-#a-#aae-#f#b#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#bc#c#-#f#d-#e#-b#-#d#d#d#, generation=#)
       2  W/JobService: onNetworkChanged() not implemented in androidx.work.impl.background.systemjob.SystemJobService. Must override 
       2  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object u#.u(java.lang.Object)
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object lt#.u(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=a#@#f
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=a#@d#ea#c
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=a#@#c#d#
       2  W/g.chyavorec.app: Long monitor contention with owner DefaultDispatcher-worker-# (#) at void df#.m()(r#-map-id-a#bd#beac#f#ad#e#c
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#f#d#
contact sheets: 14 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4570', '8064', '9671', '11798', '12434', '14300', '15622']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 37
   skipped-frames events=37 max=107 total=1858
== Davey: 75
   davey events=75 max=1939ms median=1106ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

