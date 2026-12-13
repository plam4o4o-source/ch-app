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

debug/w29-check (runs in runs.txt, latest 49131284826 @ 7533cf9). google_apis x86_64, -gpu swangle_indirect (software GPU); part names ending in 26 — API 26, in 36x — API 36. Screenshots are JPEG, scaled down; sheets/ = contact sheets. Per part: summary.txt (the log), state/<step>/ (DB, WorkManager, prefs, cache listing), events-*.txt (the collected list rows), shots/, a11y/ (uiautomator dumps), crashes*.txt.

| part | status |
|---|---|
| w29n26 | incomplete; part=w29n26 target=google_apis api=26 gpu=swangle_indirect emulator-step=failure |
| w29n36x | incomplete; part=w29n36x target=google_apis api=36 gpu=swangle_indirect emulator-step=failure |
| w29u26 | COMPLETE; part=w29u26 target=google_apis api=26 gpu=swangle_indirect emulator-step=success |
| w29u36x | COMPLETE; part=w29u36x target=google_apis api=36 gpu=swangle_indirect emulator-step=success |

```
1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest)
app-base.apk 4841642 bytes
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
part w29n26; APK:  size  bytes
base APK: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642 bytes
host: 4 cpu, 15983 MB RAM
android 8.0.0 sdk 26; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part:  size  bytes
RESULT: install failed
CRASHES: 0 block(s)  → crashes.txt
```

## w29n36x

```
part w29n36x; APK:  size  bytes
base APK: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part:  size  bytes
RESULT: install failed
CRASHES: 0 block(s)  → crashes.txt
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
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 17:43 EET
TZ: Sun 2026-12-13 17:43:38 EET; persist.sys.timezone Europe/Sofia
## 1a. Install 1.2.47 (1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; ver) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia
device date now: Sun Dec 13 10:00:02 EET 2026
installed base: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642;  versionCode=2000700 minSdk=26 targetSdk=37  versionName=1.2.47 
WARN: tab bar not reached
EVENTS list: no known title after 30 s: text="Системен ПИ спря" text="Затваряне на приложението" 
EVENTS list: no known title after 30 s: text="Системен ПИ спря" text="Затваряне на приложението" 
EVENTS base (13 Dec 2026 10:03 EET): 11 rows
EVLIST ref: 1 cards collected; first 14: Напред
1.2.47 list (reference): # Читалище Яворец|# НЧ „Васил Левски – 1922“|# Официалното приложение на читалището — винаги актуално от сайта chyavorec.org.|# Новини и събития|# Концерти, празници и срещи — с напомняне и добавяне в календара.|# Каталог и „Искам да прочета“|# Търси книгите на библиотеката и си запази желаните — ще ти кажем, щом са на ра|# Читателска карта|# Картата в телефона — с баркод, който се сканира на гишето.|# Страница 1 от 3|Напред|
## 1b. On 1.2.47: bells on Игнажден (20.12), Силивистри (15.01, rolled to 2027) and — informational — Богоявление (06.01; the 2027 site title is „Богоявление · Йордановден“); pinned shortcuts to Игнажден and Силивистри
EVENTS list: no known title after 30 s: text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" text="Официалното приложение на читалището — винаги актуално от сайта chyavorec.org." text="Новини и събития" text="Концерти, празници и срещи — с напомняне и добавяне в календара." text="Каталог и „Искам да прочета“" text="Търси
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
CAP base/b-bell-silivistri: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара
BELL 'Силивистри': now SET; snackbar []; leaf: content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Лев
CAP base/b-bell-bogoyavlenie: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=12 ellipsized=0 | Сряда, 6 януари 2027, Честит · Богоявление · Събитие от годишния календар · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара
BELL 'Богоявление': now SET; snackbar []; leaf: content-desc="Сряда, 6 януари 2027, Честит Йордановден!, след 24 дни" text="Богоявление" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левск
PIN b-pin-ignazhden dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Игнажден" text="1 × 1" content-desc="Ширина 1 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
PIN b-pin-ignazhden: after the dialog: fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Левски – 1922“, 
PIN b-pin-silivistri dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Силивистри" text="1 × 1" content-desc="Ширина 1 и височина 1" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
PIN b-pin-silivistri: after the dialog: fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="Събитие от годишния календар на читалището — повтаря се всяка година на тази дата." text="НЧ „Васил Лев
SHORTCUTS before:  |id=card flags=0x1a4 [ImMIrSr] shortLabel=Читателска карта disabledMessage=null dat=chyavorec://app/my/card  |id=scan flags=0x1a4 [ImMIrSr] shortLabel=Сканирай disabledMessage=null dat=chyavorec://app/scan  |id=catalog flags=0x1a4 [ImMIrSr] shortLabel=Каталог disabledMessage=null dat=chyavorec://app/catalog  |id=pin-event-65a25873 flags=0x86 [PIrSr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/event/event-72  |id=pin-event-eaae62c5 flags=0x86 [PIrSr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/event/event-05 
STATE before: REMINDERS (2): event-01 [Богоявление] at 2027-01-05 18:00 EET ; event-05 [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
STATE before: event-keys prefs []; notify_events []
STATE before: public cache — events:list PRESENT, events:list#sha256 PRESENT, events:v2 absent, events:v2#sha256 absent; 12 files
STATE before: app jobs in JobScheduler: 0 []
## 1c. adb install -r of the candidate over 1.2.47 (data kept), then open it
adb install -r: Success; now:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
SHORTCUTS after-install-not-opened:  |id=card flags=0x1a4 [ImMIrSr] shortLabel=Читателска карта disabledMessage=null dat=chyavorec://app/my/card  |id=scan flags=0x1a4 [ImMIrSr] shortLabel=Сканирай disabledMessage=null dat=chyavorec://app/scan  |id=catalog flags=0x1a4 [ImMIrSr] shortLabel=Каталог disabledMessage=null dat=chyavorec://app/catalog  |id=pin-event-65a25873 flags=0x86 [PIrSr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/event/event-72  |id=pin-event-eaae62c5 flags=0x86 [PIrSr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/event/event-05 
first launch after the update: Status: ok TotalTime: 1151 WaitTime: 1247 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий п
after the first launch: FATAL(any process)=0 of the app=0 ANR=0; process 9291
STATE after-open: REMINDERS (1): ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
STATE after-open: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-open: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 12 files
STATE after-open: app jobs in JobScheduler: 3 [JOB #u0a79/10: JOB #u0a79/8: JOB #u0a79/9: ]
SHORTCUTS after-open:  |id=card flags=0x1a4 [ImMIrSr] shortLabel=Читателска карта disabledMessage=null dat=chyavorec://app/my/card  |id=scan flags=0x1a4 [ImMIrSr] shortLabel=Сканирай disabledMessage=null dat=chyavorec://app/scan  |id=catalog flags=0x1a4 [ImMIrSr] shortLabel=Каталог disabledMessage=null dat=chyavorec://app/catalog  |id=pin-event-65a25873 flags=0x86 [PIrSr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/event/ev:2026-12-20:игнажден  |id=pin-event-eaae62c5 flags=0x86 [PIrSr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/event/ev:2027-01-15:силивистри 
## 1d. The bells in the UI after the update (leaves of Игнажден, Силивистри, Богоявление); the pinned shortcuts
CAP upgraded/u-leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Напомни ми
UPGRADE bell Игнажден: off (expected SET)
CAP upgraded/u-leaf-silivistri: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
UPGRADE bell Силивистри: SET (expected SET)
CAP upgraded/u-leaf-bogoyavlenie: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Сряда, 6 януари 2027, Честит · Богоявление · Йордановден · НЧ „Васил Левски – 1922“, пл · Традиционен народен и религи · Добави в календара · Напомни ми
UPGRADE bell Богоявление · Йордановден (informational): off
CAP upgraded/u-sc-ignazhden-opened: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Напомни ми
HOME SHORTCUT 'Игнажден' tapped → fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="Добави в календара" text="Напомни ми" text="Маршрут" text="Виж публикацията" content-desc="Назад" co
CAP upgraded/u-sc-silivistri-opened: targets=7 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=10 ellipsized=0 | Петък, 15 януари 2027, Св. Г · Силивистри · НЧ „Васил Левски – 1922“, пл · Св. Силвестър по стар стил ( · Добави в календара · Премахни напомнянето
HOME SHORTCUT 'Силивистри' tapped → fg org.chyavorec.app/org.chyavorec.app.MainActivity; content-desc="Петък, 15 януари 2027, Св. Гавриил Лесновски, след 33 дни" text="Силивистри" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Св. Силвестър по стар стил (по нов стил — 2 януари). Традиционен народен празник." text="Добави в календара" text="Премахни напомняне
STATE after-ui: REMINDERS (1): ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 12 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## 2. The events list on the candidate (13 Dec 2026 10:00): cards, order, the calendar, the leaves
EVENTS dec13 (13 Dec 2026 10:11 EET): 27 rows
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
CAP list-dec13/leaf-ignazhden: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=1 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Напомни ми
CAP list-dec13/leaf-ignazhden-2: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Напомни ми
CAP list-dec13/leaf-ignazhden-3: targets=8 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=11 ellipsized=0 | Неделя, 20 декември 2026, Иг · Игнажден · НЧ „Васил Левски – 1922“, пл · Традиционен народен обичай — · Добави в календара · Напомни ми
LEAF leaf-ignazhden: content-desc="Неделя, 20 декември 2026, Игнажден, след 7 дни" text="Игнажден" text="НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец" text="Традиционен народен обичай — Игнажден." text="Добави в календара" text="Напомни ми" text="Маршрут" text="Виж публикацията" content-desc="Назад" content-desc="Сподели" content-desc="Още действия" 
LEAF leaf-ignazhden: „Повтаря се“ absent; bell not set (Напомни ми)
## 3. Home: „Предстоящи събития“ and the 30-day count (expected 8: Коледа, Игнажден, Нова година, Блага Димитрова, Умберто Еко, Богоявление · Йордановден, Ивановден, Стефан Кралев); the main widget
HOME dec13 upcoming: Предстоящи събития | Всички | Начало | Каталог | Моето | Новини | Още
HOME dec13 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 20 | ДЕК | Игнажден | Традиционен народен обичай — Игнажден. | НАРОДЕН ОБИЧАЙ | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec13 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 20 | ДЕК | Игнажден | Традиционен народен обичай — Игнажден. | НАРОДЕН ОБИЧАЙ | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec13 upcoming: Предстоящи събития | Всички | 18–23 | ДЕК | Коледа — Дядо Коледа пристига | Коледни тържества в читалището и ДГ „Дъга“. | КОЛЕДНО | 20 | ДЕК | Игнажден | Традиционен народен обичай — Игнажден. | НАРОДЕН ОБИЧАЙ | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME dec13 count: [45-ти общински фолклорен събор на народното творчество „От Т | 104 години история | 2446 документа в каталога | 8 събития през следващите 30 дни]
PIN main dialog: fg com.google.android.apps.nexuslauncher/com.android.launcher3.dragndrop.AddItemActivity; text="Добавяне към началния екран" text="Докоснете и задръжте, за да поставите ръчно" text="Читалище Яворец" text="4 × 2" content-desc="Ширина 4 и височина 2" text="ОТКАЗ" text="АВТОМАТИЧНО ДОБАВЯНЕ" 
WIDGET widget-dec13: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-dec13: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_logo widget_next_event_label widget_open widget_open_do]; bounds [44 490 830 1196]; texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристиг
WIDGET widget-dec13: bound ids [id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET dec13 texts: Читалище Яворец|Затворено · утре 08:00|Читалище · Затворено · отваря утре в 08:00|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Игнажден|20 декември 2026|
## 4a. Clock → 21 Dec 2026 10:00: Коледа is ongoing
device date now: Mon Dec 21 10:00:02 EET 2026
EVENTS dec21 (21 Dec 2026 10:00 EET): 8 rows
EVLIST dec21: 4 cards collected; first 14: НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец || Добави в календара || Маршрут || Виж публикацията
  PASS no „Повтаря се всяка година“ text in the list
  FAIL Коледа (18–23, ongoing) still listed: absent
  FAIL Коледа comes before Нова година and January: (-1, -1, -1)
  PASS Игнажден (20 Dec, past) absent: absent
  FAIL Нова година (21–23) listed: absent
  FAIL Празник на пелина (December, no day) still listed: absent
  FAIL Блага Димитрова listed: absent
  PASS no 2026 January event: []
EVCHECK dec21: FAIL (3/8)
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
HOME dec21 count: [45-ти общински фолклорен събор на народното творчество „От Т | 104 години история | 2446 документа в каталога | 10 събития през следващите 30 дни]
WIDGET widget-dec21: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-dec21: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_logo widget_next_event_label widget_open widget_open_do]; bounds [44 490 830 1196]; texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 20
WIDGET widget-dec21: bound ids [id=3 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET dec21 texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Нова година|21–23 декември 2026|
STATE dec21: REMINDERS (1): ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
STATE dec21: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE dec21: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 14 files
STATE dec21: app jobs in JobScheduler: 3 [JOB #u0a79/10: JOB #u0a79/16: JOB #u0a79/17: ]
EVENT REMINDER NOTIFICATIONS: 0 
## 4b. Clock → 1 Jan 2027 10:00: December is gone, January 2027 is listed
device date now: Fri Jan  1 10:00:02 EET 2027
EVENTS jan01 (01 Jan 2027 10:00 EET): 26 rows
EVLIST jan01: 17 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск || 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен || 7 / ЯНУ / Ивановден / Традиционен народен и религиозен празник. / НАРО || 9 / ЯНУ / Стефан Кралев / 100 г. от рождението на Стефан Кралев — бълг || 15 / ЯНУ / Силивистри / Св. Силвестър по стар стил (по нов стил — 2 ян || 15 / ЯНУ / Жан-Батист Молиер / 405 г. от рождението на Жан-Батист Моли || 18 / ЯНУ / Алън Милн / 145 г. от рождението на Алън Милн — английски п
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
STATE jan01: REMINDERS (1): ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
STATE jan01: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE jan01: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 15 files
STATE jan01: app jobs in JobScheduler: 3 [JOB #u0a79/10: JOB #u0a79/19: JOB #u0a79/20: ]
timezone → Etc/UTC: prop Etc/UTC; device Fri 2027-01-01 08:02 UTC
device date now: Sun Dec 13 16:03:33 UTC 2026
## Z0. Crashes and ANRs of the whole part
W29C w29u26 (API 26): FATAL(any process)=1 of the app=0 ANR=0; FATAL lines 1, ANR lines 0, app process deaths 0
W29C w29u26 app FATAL blocks: 0; ANR of the app: 0
12-13 17:43:37.308  1813  1813 E AndroidRuntime: FATAL EXCEPTION: main
12-13 17:43:37.308  1813  1813 E AndroidRuntime: Process: com.android.systemui, PID: 1813
12-13 17:43:37.308  1813  1813 E AndroidRuntime: java.lang.NullPointerException: id == null
W29C w29u26 app log lines with events.key-migration / EventKey / WM errors: 
contact sheets: 14 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.48 (2000800) | Профил: няма | Първи старт след обновяването | Първи кадър 1089 мс, пълно показване 1369 мс | Студен старт · 5 | Първи кадър: медиана 1095 мс, последен 1223 мс | Пълно показване: медиана 1515 мс, последно 1658 мс | Топъл старт · 2 | 
DIAG SCREEN (scrolled): text="Първи кадър: медиана 1095 мс, последен 1223 мс" text="Пълно показване: медиана 1515 мс, последно 1658 мс" text="Топъл старт · 2" text="Първи кадър: медиана 252 мс, последен 262 мс" text="Насечени кадри по екрани" text="news: 70,7 % от 553 кадъра · най-бавен 245 мс" text="CPU време на кадъра (без видеокартата): средно 185 мс, най-бавен 440 мс" text="event: 69,6 % от 316 кадъра · най-бавен 291 мс" text="CPU време на кадъра (без видеокартата): средно 163 мс, най-бавен 506 мс" text="more: 64,4 % от 45 кадъра · най-бавен 199 мс" text="CPU време на кадъра (без видеокартата): средно 167 мс, най-бавен 261 мс" text="home: 44,5 % от 848 кадъра · най-бавен 774 мс" text="CPU време на кадъра (без в
APP W/E lines (pids ['5911', '9291', '10646', '12619', '13218', '14561', '15723']): 42 in 7 groups
      10  E/ResourceType: Style contains key with bad entry: #
       9  W/zygote64: Unexpected CPU variant for X# using defaults: x#_#
       9  W/OpenGLRenderer: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
       9  E/eglCodecCommon: glUtilsParamSize: unknow param #
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#eaa#ff-#c#-#cd-a#a-fcee#c#, generation=#)
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#fd#b#-#c-#fe-#f#-#abb#aa#c#, generation=#)
       1  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=bcab#f#a-d#-#bcd-a#aa-#b#bb#, generation=#)
contact sheets: 15 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['5911', '9291', '10646', '12619', '13218', '14561', '15723']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 6
   skipped-frames events=6 max=41 total=214
== Davey: 0
== NativeLink: 0
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 2 block(s) {'FATAL': 2} → crashes.txt
```

## w29u36x

```
part w29u36x; APK: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
base APK: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642 bytes
host: 4 cpu, 15982 MB RAM
android 16 sdk 36; Physical size: 1080x2400; Physical density: 420; adb uid 0
RELEASE APK: rel-133.apk missing — built x86_64 app.apk
APK for this part: 1.2.48 70dfb4a built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000800; update manifest: the real one (releases/latest) size 4859414 bytes
installed:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
app locale: Locales for org.chyavorec.app for user 0 are [bg-BG]
camera permission: 
screen 1080x2400
HELPER installed: package:org.pc.helper
timezone → Europe/Sofia: prop Europe/Sofia; device Sun 2026-12-13 17:43 EET
TZ: Sun 2026-12-13 17:43:17 EET; persist.sys.timezone Europe/Sofia
## 1a. Install 1.2.47 (1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; ver) — fresh, clock 13 Dec 2026 10:00 Europe/Sofia
device date now: Sun Dec 13 10:00:02 EET 2026
installed base: 1.2.47 8ff0e84 built prodRelease (minified), x86_64 added, applicationId org.chyavorec.app, throwaway key; versionCode 2000700; update manifest: the real one (releases/latest) size 4841642;  versionCode=2000700 minSdk=26 targetSdk=37  versionName=1.2.47 
(dismissed '=Пропусни': text="Пропусни" text="Читалище Яворец" text="НЧ „Васил Левски – 1922“" )
EVENTS base (13 Dec 2026 10:01 EET): 22 rows
EVLIST ref: 18 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || Читалище || 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН || 6 / ЯНУ / Богоявление / Традиционен народен и религиозен празник. / НА || 7 / ЯНУ / Ивановден · Стоян Михайловски / 170 г. от рождението на Стоя || 12 / ЯНУ / Джек Лондон / 150 г. от рождението на Джек Лондон — америка || 13 / ЯНУ / Тодор Каблешков / 175 г. от рождението на Тодор Каблешков — || Силивистри || 15 / ЯНУ / Силивистри / Св. Силвестър по стар стил (по нов стил — 2 ян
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
WORK: workdb missing
STATE before: event-keys prefs []; notify_events []
STATE before: public cache — events:list PRESENT, events:list#sha256 PRESENT, events:v2 absent, events:v2#sha256 absent; 12 files
STATE before: app jobs in JobScheduler: 0 []
## 1c. adb install -r of the candidate over 1.2.47 (data kept), then open it
adb install -r: Success; now:  versionCode=2000800 minSdk=26 targetSdk=37  versionName=1.2.48 
SHORTCUTS after-install-not-opened:  |id=pin-event-eaae62c5 flags=0x86 [PinIc-rStr] shortLabel=Силивистри disabledMessage=null dat=chyavorec://app/...  |id=pin-event-65a25873 flags=0x86 [PinIc-rStr] shortLabel=Игнажден disabledMessage=null dat=chyavorec://app/...  |id=catalog flags=0x1a4 [ImManIc-rStr] shortLabel=Catalogue disabledMessage=null dat=chyavorec://app/...  |id=scan flags=0x1a4 [ImManIc-rStr] shortLabel=Scan disabledMessage=null dat=chyavorec://app/...  |id=card flags=0x1a4 [ImManIc-rStr] shortLabel=Library card disabledMessage=null dat=chyavorec://app/... 
first launch after the update: Status: ok LaunchState: COLD TotalTime: 2016 WaitTime: 2020 
WHATS-NEW 01-whats-new: not shown; screen: text="НЧ „Васил Левски – 1922“" text="с. Яворец" content-desc="Съобщения" text="Св. Евстратий и Евгений" text="Честит имен ден на Евгений и Адам!" content-desc="Изпрати честитка" content-desc="Скрий п
after the first launch: FATAL(any process)=0 of the app=0 ANR=0; process 7683
STATE after-open: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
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
WORK: workdb missing
STATE after-ui: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE after-ui: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 12 files
STATE after-ui: app jobs in JobScheduler: 0 []
UPGRADE: FATAL(any process)=0 of the app=0 ANR=0
## 2. The events list on the candidate (13 Dec 2026 10:00): cards, order, the calendar, the leaves
EVENTS dec13 (13 Dec 2026 10:10 EET): 24 rows
EVLIST dec13: 20 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || Читалище || 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в чита || 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН || 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалищ || ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || Умберто Еко || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск
  PASS no „Повтаря се всяка година“ text in the list
  PASS Никулден (6 Dec, past) absent: absent
  PASS Коледа listed with 18–23 and ДЕК: 18–23 / ДЕК / Коледа — Дядо Коледа пристига / Коледни тържества в читалището и ДГ „Дъга“. / КОЛЕДНО
  PASS Игнажден listed with 20: 20 / ДЕК / Игнажден / Традиционен народен обичай — Игнажден. / НАРОДЕН ОБИЧАЙ
  PASS Нова година listed with 21–23: 21–23 / ДЕК / Нова година / Новогодишни тържества и програма в читалището. / КОЛЕДНО
  PASS Празник на пелина listed with no day (month only): ДЕК / „Празник на пелина“ / Участие на фолклорната група — с. Змейово. / ФОЛКЛОР
  PASS Блага Димитрова 2 ЯНУ: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  FAIL Умберто Еко 5 ЯНУ: Умберто Еко
  PASS order Коледа < Игнажден < Нова година < Празник на пелина < Блага Димитрова < Умберто Еко: [8, 9, 10, 11, 12, 13]
  PASS no 2026 January event (Джек Лондон, Тодор Каблешков, Бенджамин Франклин, Райна Княгиня, Стоян Михайловски, old „Богоявление“) in the list: []
  PASS the 2027 „Богоявление · Йордановден“ is listed: 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен празник. / НАРОДЕН ОБИЧАЙ
EVCHECK dec13: FAIL (10/11)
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
HOME dec21 count: [45-ти общински фолклорен събор на народното творчество „От Т | 104 години история | 2446 документа в каталога | 10 събития през следващите 30 дни]
WIDGET widget-dec21: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-dec21: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 538 1013 1126]; texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2
WIDGET widget-dec21: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET dec21 texts: Читалище Яворец|Отворено до 16:30|Читалище · Отворено до 16:30|Сканирай|Каталог|Предстоящи събития|Коледа — Дядо Коледа пристига|18–23 декември 2026|Нова година|21–23 декември 2026|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
STATE dec21: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
STATE dec21: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE dec21: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 14 files
STATE dec21: app jobs in JobScheduler: 0 []
EVENT REMINDER NOTIFICATIONS: 1 [Игнажден] when 2026-12-21 10:00 EET
## 4b. Clock → 1 Jan 2027 10:00: December is gone, January 2027 is listed
device date now: Fri Jan  1 10:00:03 EET 2027
EVENTS jan01 (01 Jan 2027 10:00 EET): 24 rows
EVLIST jan01: 20 cards collected; first 14: Новини || Абонирай се за календара || Изглед календар || Всички || Библиотека || Народен обичай || Читалище || 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова —  || 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италианск || 6 / ЯНУ / Богоявление · Йордановден / Традиционен народен и религиозен || 7 / ЯНУ / Ивановден / Традиционен народен и религиозен празник. / НАРО || 9 / ЯНУ / Стефан Кралев / 100 г. от рождението на Стефан Кралев — бълг || Силивистри || ЯНУ / 95 г. от рождението на Умберто Еко — италиански писател и филосо
  PASS no „Повтаря се всяка година“ text in the list
  PASS no December 2026 event (Коледа, Игнажден, Нова година, Празник на пелина): []
  PASS January 2027 listed: Блага Димитрова (2 ЯНУ) before Умберто Еко: 2 / ЯНУ / Блага Димитрова / 105 г. от рождението на Блага Димитрова — българска писателка, поетеса и литератур
  PASS Умберто Еко listed: 5 / ЯНУ / Умберто Еко / 95 г. от рождението на Умберто Еко — италиански писател и философ (1932–2016). / БИБЛИ
  PASS no 2026 January event: []
EVCHECK jan01: PASS (5/5)
CAP list-jan01/cal-jan01: targets=24 MISSING=0 DOUBLE=0 SAME-LABEL=0 SMALL(<48dp)=0 | front: app | texts=97 ellipsized=0 | Новини · Календар · Абонирай се за календара · Изглед списък · Предишен месец · Януари 2027
CALENDAR jan01: marked days: [2, 5, 6, 7, 9, 15, 18, 21, 23, 31]; today cell: [1 януари 2027, днес]; header: text="Януари 2027" 
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | Начало | Каталог | Моето
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME jan01 upcoming: Предстоящи събития | Всички | 2 | ЯНУ | Блага Димитрова | 105 г. от рождението на Блага Димитрова — българска писателк | БИБЛИОТЕКА | 5 | ЯНУ | Умберто Еко | 95 г. от рождението на Умберто Еко — италиански писател и фи | БИБЛИОТЕКА | БИБЛИОТЕКА | Нови постъпления | Към каталога
HOME jan01 count: [45-ти общински фолклорен събор на народното творчество „От Т | 105 години история | 2446 документа в каталога | 11 събития през следващите 30 дни]
WIDGET widget-jan01: found after 0 page swipe(s) from the first home page; night: Night mode: no
WIDGET widget-jan01: views from org.chyavorec.app: 1 [ids: widget_catalog widget_event widget_event2 widget_event2_date widget_event2_title widget_event_column widget_event_date widget_event_title widget_guest widget_guest_text widget_logo widget_next_event_l]; bounds [67 538 1013 1126]; texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|Блага Димитрова|2 януари 2027|Умберто Еко|5 ян
WIDGET widget-jan01: bound ids [id=2 ]; providers:  1 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.BookOfTheDayWidgetReceiver  2 ComponentInfo{org.chyavorec.app/org.chyavorec.app.widget.ChitalishteWidgetReceiver 
WIDGET jan01 texts: Читалище Яворец|Отворено до 16:00|Читалище · Отворено до 16:00|Сканирай|Каталог|Предстоящи събития|Блага Димитрова|2 януари 2027|Умберто Еко|5 януари 2027|Влез с читателската си карта — тук ще виждаш сроковете на книгите си.|Вход|
STATE jan01: REMINDERS (2): ev:2026-12-20:игнажден [Игнажден] at 2026-12-19 18:00 EET ; ev:2027-01-15:силивистри [Силивистри] at 2027-01-14 18:00 EET
WORK: workdb missing
STATE jan01: event-keys prefs [<boolean name="v2-done" value="true" /> ]; notify_events []
STATE jan01: public cache — events:list absent, events:list#sha256 absent, events:v2 PRESENT (84563 bytes), events:v2#sha256 PRESENT; 15 files
STATE jan01: app jobs in JobScheduler: 0 []
timezone → Etc/UTC: prop Etc/UTC; device Fri 2027-01-01 08:02 UTC
device date now: Sun Dec 13 16:04:28 UTC 2026
## Z0. Crashes and ANRs of the whole part
W29C w29u36x (API 36): FATAL(any process)=0 of the app=0 ANR=0; FATAL lines 0, ANR lines 0, app process deaths 0
W29C w29u36x app FATAL blocks: 0; ANR of the app: 0
W29C w29u36x app log lines with events.key-migration / EventKey / WM errors: 12-13 15:42:48.456  2151  3026 I WM-WorkerWrapper: androidx.work.impl.WorkerStoppedException|12-13 15:42:49.545  1815  1968 E WM-WorkerWrapper: Work [ id=bf7336b2-9143-4552-a226-0b9208ac604e, tags={ com.google.apps.tiktok.contrib.work.TikTokListenableWorker,TikTokWorker#com.google.android.apps.search.googleapp.n|12-13 15:42:49.545  1815  1968 E WM-WorkerWrapper: java.lang.IllegalArgumentException|
contact sheets: 13 in sheets/
## Z. The app's local diagnostics log (Settings › Информация › Диагностика) and app W/E lines in logcat
DIAGLOG: empty (no entries)
DIAG SCREEN:  Бързодействие | Времената на стартиране и плавността на екраните, измерени на това устройство — само имената на екраните, без лични данни. | Версия 1.2.48 (2000800) | Профил: чака | Първи старт след обновяването | Първи кадър 1714 мс, пълно показване 2551 мс | Студен старт · 5 | Първи кадър: медиана 2087 мс, последен 2087 мс | Пълно показване: медиана 2646 мс, последно 2625 мс | Топъл старт · 2 | 
DIAG SCREEN (scrolled): text="Студен старт · 5" text="Първи кадър: медиана 2087 мс, последен 2087 мс" text="Пълно показване: медиана 2646 мс, последно 2625 мс" text="Топъл старт · 2" text="Първи кадър: медиана 712 мс, последен 668 мс" text="Насечени кадри по екрани" text="news: 0,4 % от 532 кадъра · най-бавен 273 мс" text="CPU време на кадъра (без видеокартата): средно 257 мс, най-бавен 501 мс" text="home: 0,2 % от 1057 кадъра · най-бавен 1069 мс" text="CPU време на кадъра (без видеокартата): средно 298 мс, най-бавен 1813 мс" text="event: 0,0 % от 88 кадъра · най-бавен 847 мс" text="CPU време на кадъра (без видеокартата): средно 317 мс, най-бавен 1314 мс" text="settings: 0,0 % от 39 кадъра · най-бавен 589 мс" text=
APP W/E lines (pids ['4447', '7683', '9105', '10930', '11549', '13197', '14494']): 1129 in 32 groups
     356  W/Codec2Client: query -- param skipped: index = #.
     253  W/ColorUtils: expected specified color aspects (#:#:#:#)
     104  W/HWUI: Image decoding logging dropped!
      89  E/MediaCodec: Media Quality Service not found.
      89  W/CCodec: This behavior is subject to change. It is recommended that app developers double check whether the requested m
      89  E/g.chyavorec.app: Failed to query component interface for required system resources: #
      19  W/JobInfo: Requested important-while-foreground flag for job# is ignored and takes no effect
      13  W/g.chyavorec.app: Unexpected CPU variant for x#: x#_#.
      13  W/g.chyavorec.app: Known variants: atom, sandybridge, silvermont, goldmont, goldmont-plus, goldmont-without-sha-xsaves, tremont, 
      13  E/g.chyavorec.app: Not starting debugger since process cannot load the jdwp agent.
      13  E/ashmem: Pinning is deprecated since Android Q. Please use trim or other methods.
      13  W/HWUI: Unknown dataspace #
      13  W/HWUI: Failed to choose config with EGL_SWAP_BEHAVIOR_PRESERVED, retrying without...
      13  W/HWUI: Failed to initialize #-# format, error = EGL_SUCCESS
       4  W/g.chyavorec.app: Suspending all threads took: #.#ms
       4  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#d#
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#e#-d#c#-#be-b#e-e#b#e, generation=#)
       2  W/g.chyavorec.app: Weak pointer dereference blocked for # milliseconds.
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object u#.u(java.lang.Object)
       2  W/g.chyavorec.app: Missing inline cache for java.lang.Object lt#.u(java.lang.Object)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=a#@daebfe#
       2  W/g.chyavorec.app: Cleared Reference was only reachable from finalizer (only reported once)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=a#@#fe#b#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=a#@f#
       2  W/AMessage: failed to deliver message as target handler # is gone.
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#f#b#
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@f#b#fc
       2  W/WM-Processor: Didn't find WorkSpec for id WorkGenerationalId(workSpecId=#b#c#a#-#a#-#c#-#c#b-#e#ef#d#, generation=#)
       2  W/WindowOnBackDispatcher: sendCancelIfRunning: isInProgress=false callback=q#@#b#
contact sheets: 14 in sheets/
## COMPLETE
## logcat findings
app pids seen: ['4447', '7683', '9105', '10930', '11549', '13197', '14494']
== FATAL: 0
== ANR: 0
== StrictMode: 0
== Skipped: 46
   skipped-frames events=46 max=92 total=2085
== Davey: 92
   davey events=92 max=2278ms median=974ms
== NativeLink: 13
== timeline (PERFCHECK markers, process deaths/kills not caused by force-stop)
CRASHES: 0 block(s)  → crashes.txt
```

