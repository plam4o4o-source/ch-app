# Сривове, бързодействие и дистанционни настройки

Firebase проект `chitalishte-yavorec`, безплатният план Spark. Незабавните известия и App Check са в
[PUSH.md](PUSH.md). Без Google Analytics: `firebase-analytics` не се включва, а CI спира издание, в което го има.
Всичко е само във варианта `prod` (`app/src/prod/.../firebase`); в `dev` и в тестовете няма Firebase.

## Crashlytics и Performance Monitoring

- **Изключени по подразбиране** — и в манифеста, и в `AppSettings`. Включват се от „Настройки › Данни“
  (`shareCrashes`, `sharePerformance`). Записаното преди съгласието се трие, а при отказ — и неизпратеното.
- Сривовете и замръзванията (ANR, Android 11+) идват от Crashlytics. „Значимите“ грешки са онези, които приложението вече
  отбелязва с `Diagnostics.record`, без обичайните (няма връзка, прекъсната задача) и най-много по няколко на
  отваряне — `NonFatalFilter`.
- `SafeThrowable` подменя текста на грешката, преди да напусне телефона: без числа, адреси и имена. Няма потребителски
  номер, логове и собствени ключове освен мястото в кода.
- **Версията на Crashlytics е закована на 21.0.1**, под тази от BoM. От 21.1.0 при недостиг на памет (Android 17+)
  библиотеката качва снимка на цялата памет на приложението, а в нея може да има номер на карта или разговор с ЯВОРА. Ключът
  за това е само на сървъра на Google. CI спира издание с този код, а Dependabot не вдига версията. Вдига се ръчно, ако
  Google даде изключване в приложението.
- Измерванията са малко: старт (`app_cold_start`, `app_warm_start`), каталог, новини, събития, ЯВОРА, насечени екрани
  (`ui_jank`, само при значимо забавяне) и заявките към сайта. Плъгинът на Firebase Performance **не** се ползва: той би
  записвал истинските адреси. `NetworkLabel` ги свежда до предварително изброени шаблони; останалите заявки не се мерят.

### R8 mapping

Качва се само при `CRASHLYTICS_MAPPING_UPLOAD=true` (истинско издание — стъпката „Build release“ в `release.yml`). За задачата е нужен само
`google-services.json`. Работните клонове не качват нищо.

### Проба

Само prodDebug (`src/prodDebug`), само от adb:

```
adb shell am broadcast -n org.chyavorec.app/.firebase.CrashTestReceiver --es kind consent
adb shell am broadcast -n org.chyavorec.app/.firebase.CrashTestReceiver --es kind nonfatal   # или crash; anr иска и -f 0x10000000
adb shell am broadcast -n org.chyavorec.app/.firebase.CrashTestReceiver --es kind withdraw
```

Срив и ANR се изпращат при следващото отваряне. В отчета номерът на картата и адресът от пробния текст трябва да липсват.

## Remote Config

Приложението пита най-много веднъж на 12 часа (`RemoteSettings`; при грешка — пак след час), пази последните стойности и
ги прилага при следващо отваряне на началния екран. Без връзка и при негодна стойност остава обичайното поведение
(`RemoteFlags.DEFAULT`). Няма постоянна връзка за промени на живо: аварийно изключване стига до телефоните до около
12 часа след следващото им събуждане. Затова бързото спиране на известия и на ЯВОРА остава на сайта
(`PUSH_ENABLED` и настройките на ЯВОРА във Vercel).

Шаблон за внасяне: [remote-config-template.json](remote-config-template.json) (Firebase Console › Remote Config › ⋮ ›
„Publish from a file“). Празен проект също е наред — всичко е по подразбиране.

| Параметър | По подразбиране | Стойности |
| --- | --- | --- |
| `season` | `auto` | `auto` (по календара), `off`, `christmas`, `easter`, `harvest` |
| `seasonal_animations` | `true` | падащ сняг, листа и сцените по празниците; дните на почит остават тихи винаги |
| `book_animation` | `true` | голямата книга при първото отваряне на каталога за деня |
| `features` | празно | имена на нови функционалности, разделени със запетая |
| `banner` | празно | `{"id":"b1","bg":"…","en":"…","url":"https://chyavorec.org/…","until":"2027-01-07"}` |
| `maintenance` | празно | същото; `until` е задължително и до 3 дни напред, фоновите проверки спират дотогава |
| `recommended_version` | `0` | `versionCode`; покана за обновяване само в изданието от Google Play, без принуда |
| `yavora_enabled` | `true` | `false` — остават готовите отговори, без изкуствен интелект |
| `push_enabled` | `true` | `false` — телефонът се отписва от Firebase, остава проверката на сайта |
| `poll_messages_minutes`, `poll_news_minutes` | `60` | 30–1440 |

**Никога** ключове, пароли или лични данни: стойностите се четат от всяко инсталирано приложение. Настройките не отменят
проверките на сървъра и избора на читателя.

## Разходи

По ценовата страница на Firebase (30 декември 2026 г.): Crashlytics, Performance Monitoring, Cloud Messaging и App Check са
безплатни; Remote Config е безплатен до 100 000 изтегляния на ден за проект (от 1 септември 2026 г.). При 12 часа
интервал това са около 50 000 телефона всеки ден. Проектът е без платежен профил, затова начисляване не е възможно.

## Връщане назад

- Веднага, без ново издание: в конзолата — `push_enabled`, `yavora_enabled`, `seasonal_animations`, `book_animation`.
- Изцяло: премахват се трите зависимости и плъгинът `com.google.firebase.crashlytics` от `app/build.gradle.kts`, файловете
  `FirebaseTelemetry` и `FirebaseConfigSource`, а `FlavorServices` в `prod` връща `Telemetry.None` и
  `RemoteConfigSource.None` като в `dev`. Запазените настройки остават без значение.
