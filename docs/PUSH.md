# Незабавни известия (FCM) и App Check

Firebase проект `chitalishte-yavorec`, безплатният план Spark. Тук са Cloud Messaging и App Check; отчетите за
сривове, бързодействието и дистанционните настройки са във [FIREBASE.md](FIREBASE.md). Без
Analytics, Firestore, Authentication, Storage, Cloud Functions и реклами. Сървърната част е в хранилището на
сайта (`api/_lib/push`, `docs/PUSH.md` там).

## Как върви едно известие

1. Администраторът публикува новина или съобщение и отбелязва „Изпрати известие до приложението“.
2. Сайтът изчаква публикацията да е на живо, пази тихите часове (21:00–08:00, Europe/Sofia) и праща
   съобщение **само с данни** до тема: `news`, `events`, `announcements` или — за проба — `test`.
3. `PushService` (src/prod) го приема във всяко състояние на приложението, `PushInbox` го показва веднага в
   канала на вида, а `PushWorker` после сваля публикацията и добавя снимката тихо в същото известие.

Полетата: `v`=1, `type` (news / event / message), `id`, `title`, `body`, `sendId`, `sentAt`, `priority`, `urgent`,
`resend`, `test`, `members` — `PushMessage` в `shared`. Нищо лично не минава през темите.

## Без двойни известия

- `sendId` — едно изпращане се показва веднъж, колкото и пъти да е доставено.
- „Видяното“ е общо с редовните проверки (`NewsCheck.announcePush`, `MessageWorker.announcePush`): което научи
  първо, то известява.

Редовните проверки (`MessagePollWorker`) остават без промяна — за старите версии, за телефони без услугите на
Google Play и ако Firebase не работи.

## Абониране

`PushTopicSync`: темите следват „Настройки › Известия“ и разрешението на системата. Без разрешение нищо не се
регистрира; изключени и трите вида — регистрацията се маха. Без връзка — довършва `PushTopicWorker`.

## Проба

„Настройки › Диагностика › Тестово устройство“ записва телефона за темата `test`; от админ панела — „Изпрати
пробно“. Пробното известие е с „Проба:“ и не променя „видяното“.

Първото издание с Firebase (1.2.67) излиза като чернова за „Вътрешно тестване“ (docs/RELEASE.md): публикува се за
всички едва след успешно пробно известие на телефон с инсталация от Google Play.

## App Check

Заявките към `/api/javora` и `/api/javora/report` носят `X-Firebase-AppCheck`, ако има токен (до 4 s чакане; без
токен заявката тръгва както преди). Изданията са с Play Integrity (`src/appCheckPlay`), prodDebug — с
официалния Debug Provider (`src/appCheckDebug`; номерът му се вижда в logcat и се добавя на ръка във Firebase
Console, никога в хранилището). Режимът (наблюдение / задължителен) е на сървъра.

**Преди задължителен режим:** APK-ът от GitHub и телефоните без Google Play не минават Play Integrity
(PLAY_RECOGNIZED), а версиите до 1.2.66 не пращат токен — всички те биха останали само с готовите отговори
на ЯВОРА.

## Файлът google-services.json

Мястото му е `app/src/prod/google-services.json`; в dev Firebase няма. Той е клиентска настройка (влиза във всяко
APK), не сървърен ключ, но хранилището е публично, затова е в `.gitignore`. За GitHub Actions целият файл е в
тайната `GOOGLE_SERVICES_JSON` — стъпката „Firebase config“ в `android.yml` и `release.yml` го записва преди build-а.

Без файла build-ът минава, но известията през Firebase и App Check са изключени
(`PushTransport.available = false`); `release.yml` отказва издание без него.

Служебният ключ (`FIREBASE_SERVICE_ACCOUNT_JSON`) е само във Vercel и няма място тук.
