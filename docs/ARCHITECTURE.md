# Архитектура

## Слоеве и модули

```
┌──────────────────────────── :app (Android) ────────────────────────────┐
│  ui/          Compose екрани, ViewModel-и, навигация, тема, компоненти  │
│  notifications/  WorkManager: обща фонова задача, напомняния, известия  │
│  messages/    съобщенията от читалището: MessageCenter, проверка 1–6 ч. │
│  data/local/  файлов кеш, Room (любими, напомняния; FTS индекс на       │
│               каталога), DataStore                                      │
│  data/security/  Android Keystore (AES-256-GCM)                         │
│  network/     OkHttp (само TLS), наблюдение на връзката                 │
│  update/      самообновяване от GitHub Releases (само prodRelease)      │
│  widget/      уиджет (RemoteViews); diagnostics/ — файлът на дневника   │
│  di/          AppContainer (ръчно DI) + FlavorServices (dev/prod);      │
│               вход/изход на читателя, напомняния за срок, кешове        │
└──────────────────────────────┬──────────────────────────────────────────┘
                               │ зависи от
┌──────────────────────────── shared (чист Kotlin/JVM) ──────────────────┐
│  domain/model       модели: NewsArticle, Event, CatalogBook, Loan, …   │
│  domain/service     интерфейси: CatalogService, NewsService, …         │
│  domain/repository  PayloadCache, SessionStore, SelfCardStore          │
│  data/site          chyavorec.org (Vercel): news.json, index.json, …   │
│  data/catalog       katalog.json: парсер, търсачка в паметта           │
│  data/invlib        мостът към InvLib: RemoteInvLibClient,             │
│                     UnavailableInvLibServices (без INFLIB_API_URL)     │
│  data/repository    репозитори: мрежа → кеш, сесии, заемания           │
│  core               Outcome/AppError, Synced, часовник, дати, текст,   │
│                     локален дневник на грешките (Diagnostics)          │
└─────────────────────────────────────────────────────────────────────────┘
```

`:baselineprofile` — Macrobenchmark генератор на Baseline/Startup профила
(`Journeys.kt`); резултатът е в `app/src/main/generated/baselineProfiles/`.

`shared` е отделен Gradle build (`includeBuild("shared")`), затова може да се
компилира и тества **без Android SDK** (`cd shared && ../gradlew test`).

Пакетите съответстват на заданието: `core`, `data`, `domain`,
`presentation`/`ui`, `network`, `database` (`data/local`), `auth`
(`AuthRepository` + `SecureSessionStore`), `catalog`, `library`
(`LibraryRepository`), `news`, `events`, `profile`, `membership`,
`notifications`, `settings`.

## Интерфейси на услугите (заменяеми реализации)

| Интерфейс | Реализация днес | Бъдеща реализация |
|---|---|---|
| `CatalogService` | `GitHubCatalogService` (raw.githubusercontent → jsDelivr) | онлайн API на InvLib |
| `NewsService`, `EventsService`, `SiteContentService` | `ChyavorecSiteService` (JSON данните на сайта във Vercel + страници) | динамичен API на сайта, ако бъде добавен |
| `AuthenticationService`, `ReaderService`, `MembershipService` | `RemoteInvLibClient` (мостът, `INFLIB_API_URL`); без адрес — `UnavailableInvLibServices`; `DemoInvLibServices` (само dev) | същият договор директно от InvLib |

Смяната става само в `AppContainer` — репозиториите и UI не се променят.

## Репозитории

| Репозитори | Отговорност |
|---|---|
| `NewsRepository` | новини + пълни статии, кеш, ограничение на честотата (5 мин.) |
| `EventsRepository` | годишният календар на сайта (превърта се към следващото настъпване) |
| `CatalogRepository` | `katalog.json` (суровият JSON на диска за офлайн) + пълнотекстов индекс в Room (FTS4); при грешка на базата — индекс в паметта; празен или рязко по-малък файл не заменя кеша (`CatalogShrinkGuard`) |
| `SiteRepository` | раздели, страници, контакти, галерия, документи, индекс за търсене, празник на деня |
| `AuthRepository` | вход, подновяване на токена, изход (изтрива личния кеш), защита от налучкване (`AuthRepository.kt`) |
| `ReaderDataRepository` | общото хранилище на читателските данни: една заявка `/v1/me/all` (ако мостът я има), свежест по вид, шифрован кеш по читател |
| `ProfileRepository`, `LibraryRepository`, `MembershipRepository`, `ReaderMessagesRepository` | тънки репозиторита по екрани върху `ReaderDataRepository` (`ReaderRepositories.kt`) |
| `SelfCardRepository` | ръчно въведената карта (Code 39 валидиране) |

### Кеш и офлайн режим

`CachedResource` прилага едно правило навсякъде:

1. успех от мрежата → запис в кеша, `fromCache = false`;
2. неуспех → последните данни с `fromCache = true`, `syncedAt` и причината;
3. няма кеш → грешка (UI показва съобщение и „Опитай отново“).

UI показва `SyncBanner` („Няма интернет връзка. Показваме последно наличните
данни.“ + „Последна синхронизация: преди 2 часа“), а за наличност на книги,
заемания и членство — винаги и датата на данните. Заеманията от кеша са
отбелязани „може да не са актуални“ и бутонът „Поднови“ е скрит.

## Представяне (UI)

- **MVVM**: всеки екран има ViewModel със `StateFlow` на неизменимо състояние.
- `ScreenState<T>` — един модел за skeleton / съдържание / празно / грешка /
  опресняване / синхронизация; `StateContent` го рисува еднакво навсякъде.
- **Навигация**: Navigation Compose, долна лента с 5 раздела (Начало, Каталог,
  Моето, Новини, Още), анимирани преходи (fade/scale за разделите, slide за
  вътрешните екрани). В дългите списъци (каталогът, новините) долната лента се
  отдръпва при превъртане надолу (`BottomBarAutoHide`, правилата — `ScrollAwayBar`
  в `shared`): списъкът минава под нея с постоянен отстъп, а тя се мести само в
  слоя си; с TalkBack, клавиатура и намалено движение стои на място.
- **Широк прозорец** (от 840 × 480 dp): списък и детайл един до друг
  (`ListDetailPane`, кои екрани — `ListDetail`); при сгъване детайлът продължава на
  цял екран, при разгъване се връща отдясно (`moveDetailIntoPane`).
- **Компоненти**: `BookCover` (генерирана корица в цвета на УДК раздела),
  `LibraryCard` (карта в размер ID-1 с Code 39), `ContentBlocksView` (native
  рисуване на съдържание от сайта), `PressableCard` (micro-interaction),
  shimmer skeleton, pull-to-refresh.
- **Правила на дизайна** (Material 3 Expressive; пазят ги `FolkTokensTest` и `SmallTextContrastTest`):
  - *Бутони* (`AppButtons.kt`): плътен `AppButton` — главното действие, най-много един в област на екрана
    или лист; `AppTonalButton` (златен контейнер) — честото помощно действие; `AppOutlinedButton` —
    другата възможност и рядкото („Изход“); `TextButton` — връзка и бутоните на диалозите. Поне 48 dp, главният
    през цялата ширина (`prominent`) — 52 dp; винаги „хапче“. Бутон само с икона — `AppIconButton`: името му
    е и подсказка при задържане (с екранен четец — без нея).
  - *Карти*: `AppCard` — запълнена с тънка рамка; с `accent` — златна рамка за откроената; бележка,
    която може да се скрие (`InlineNotice`, подканите) — `surfaceContainerHigh` без рамка; редове в група —
    `ListGroup`/`GroupRow`. Заобляния — само от `AppShapes` (8 · 12 · 20 · 28: етикет · миниатюра · карта · голяма
    снимка и лист); число в `RoundedCornerShape` — само в рисунки и в картите ID-1.
  - *Отстояния* (`AppSpacing`): 4 · 8 · 12 · 16 · 24. Полето на екрана е 16, дългият текст за четене — 20, листовете,
    диалозите и екраните само с форма — 24; между карти 12, вътре в карта 16, над група 24.
  - *Заглавия*: група от карти или редове — `GroupLabel` (бодове и главни букви); раздел в съдържанието —
    `ContentHeading`/`SectionHeader` (Cormorant 22); лист — `titleLarge`.
  - *Цветове*: роли на темата или `LocalExtendedColors`; `Color(0x…)` — само в рисунки. Текст — поне 4,5:1;
    етикет за статус върху цветен контейнер стои на `surface`.
- **Анимации**: кратко въведение с логото (пръстен + появяване на името) след
  системния splash; въртяща се лента с новини с parallax; shared element
  преходи (корица на книга, снимка на новина) между списък и детайли;
  поетапно появяване на елементите; „подскачащи“ икони в долната навигация;
  анимирани броячи. Всички анимации се изключват при системната настройка
  „Премахване на анимациите“.
- **Lottie** (`ui/components/Lottie.kt`, lottie-compose): само смислени моменти —
  успех в снекбара, изпратено заявление, звънчето при включено известие, празна
  галерия, грешка, търсене без резултати. Файловете са собствени рисунки в
  `res/raw/lottie_<раздел>_<име>.json` (raw ресурси: `R.raw.*` и свиване на
  неизползваните; разделът е в името, защото `res/raw` няма подпапки), генерирани
  от `tools/lottie/generate_lottie.py` (CI проверява с `--check`). Слоевете са
  цветови роли (`accent`, `ink`, `paper`, `muted`) — `AppLottie` ги оцветява по
  текущата палитра и тема. Еднократни; при намалено движение — кадърът в покой.
  Вълна 33: празничните (`red`, `white` — мартеницата, яйцето) са отделни роли;
  конфетито за постижение (`ConfettiState.celebrate`, веднъж — `Celebrations` и
  `CelebrationStore`), празникът в самия ден до поздрава на „Начало“ (`FestiveDays`)
  и лампата за четене на реда „Тема“.
- **„Жива книга“** (`ui/components/LivingBook.kt`): истинска книга от геометрия, без файл — корицата се отваря, листата
  се прелистват, позлатата се избродира. Времената и точките са в `shared` (`core/book`: `LivingBookTimeline`,
  `LivingBookScene`, с тестове), а `LivingBookPainter` ги рисува в Canvas: напредъкът се чете само при рисуването, пътят,
  четките и преливките са едни за всички кадри. Къде: пълната (1,4 s) — веднъж на ден при първото обикновено отваряне на
  каталога (`Celebrations.dailyCatalogue`, `FirstCatalogueBook`; пази се само последната дата): над skeleton-а, а после в първия елемент на списъка, и на първия слайд на „Моята читателска година“;
  прелистването — над skeleton-а, само докато се зарежда; с отметка — в снекбара „Добавена в „Искам да прочета““ (под 22 dp
  на страница — опростена значка); кратката — до надписа „Книга на деня“, когато книгата е отворена от уиджета.
- **Честитките** (`ui/share/Greeting*.kt`): картичка 9:16 за всеки празник и имен ден. Рисунките се
  пишат в `tools/greeting-art/art/<id>.js` (макет 540×960), а `node tools/greeting-art/export.js` ги
  изнася в `res/raw/greet_<id>.txt` (ред = фигура: запълване, щрих, път) и сравнява изнесеното с
  оригинала пиксел по пиксел; `GreetingArtRenderer` ги чертае извън главната нишка. Не са
  VectorDrawable: там всяка преливка е отделен файл в APK-то. Текстовете (с източниците) са в
  `tools/greeting-art/texts/*.json` → `python3 tools/generate_greetings.py` → `CardTextsData.kt`;
  генераторът спира, ако липсва ден, рисунка или знак в шрифта. Годината, буквата на името и датата
  са жив текст върху рисунката.
- **Достъпност**: семантични заглавия, `contentDescription`, live regions за
  грешки/офлайн, статусите имат текст (не само цвят), мащабируем текст (sp),
  touch targets ≥ 48 dp, shimmer уважава „Премахване на анимациите“.

## Фонова работа

| Задача | Период | Какво |
|---|---|---|
| `PeriodicSyncWorker` | ~6 ч. | лични съобщения; заемания на ~12 ч. (ако са включени); новини на ~12 ч., само ако честата проверка не е питала; събития — само за уиджета; нова версия на ~24 ч.; „картата изтича“ (`CardExpiryStep`) и членският внос — без собствен период |
| `MessagePollWorker` | буди се ~1 ч., пита на 1–6 ч. (`MessagePollPolicy`) | общите съобщения от `/data/app-messages.json`; със същото събуждане — новините от `/data/news.json` на ~1 ч. през деня (`NewsPollPolicy`, `NewsCheck`) |
| `PushWorker`, `PushTopicWorker` | еднократно | след известие от Firebase: снимка и свежи данни, отложеното за 8:00; довършване на абонамента за темите ([PUSH.md](PUSH.md)) |
| `ReminderAlarm` (с `DayNoticeReceiver`) | в часа на най-близкото напомняне | срокът на заета книга и звънчето на проява — от собствена аларма, за да дойдат навреме и при ограничен фонов режим. Неотваряно поне 8 дни приложение получава една аларма на 24 часа, затова тогава тя (или утринната за празника) показва всичко за деня, а излязла между 7:00 и 8:00 — без звук. Отложеното от нощта се проверява само денем (10:00; в чужбина — когато е ден и там, а с една аларма на 24 часа — в първия такъв час, в който системата я пуска) и празникът в такъв ден го изчаква. Личните известия, дошли докато на телефона е нощ, са без звук; звънче, чийто обещан час е нощем, звъни |
| `LoanReminderWorker`, `EventReminderWorker` | еднократно | същите напомняния като резерва (без мрежа) — което стигне първо, показва; звънчетата се сверяват с всеки свеж календар (`EventBells`) |
| `DayNoticeWork`, `DayNoticeReceiver` | 8:00 местно време, само в ден с повод | „Празници и имени дни“ (без мрежа, канал `holidays`) |

„Празници и имени дни“ е с `AlarmManager` без разрешение за точни аларми: поставена е само алармата за
следващия ден с повод (`DayNoticePlan` в `shared`), в два вида за един момент — `setWindow` и
`setAndAllowWhileIdle` (Doze); първата печели. Поставя се наново след рестарт, сверен часовник, нова часова
зона или версия, при отваряне, при промяна в настройките и от `PeriodicSyncWorker`. Кое известие се пада и
какво казва — `DayNotices` и `DayNoticeTexts`; показаните дни се помнят, за да няма повторение. Картинката е
от едно място — `DayNoticeArt.bitmap`.

„Читателската карта изтича“ (`CardExpiryReminder` в `shared`, канал `reader_card`) не е насрочена задача: при всяко
пускане на `PeriodicSyncWorker` се пита „дължи ли се сега“ към запазения профил — веднъж от 30 и веднъж от 7 дни преди
датата, денем, без заявка; данни, по-стари от 14 дни, не напомнят. „Удължи всички“ (`RenewAllLoans` в `shared`) върви в
`appScope`: заявките са една след друга и продължават след излизане от екрана, а изходът на читателя ги спира.

Периодичните задачи искат интернет и „батерията не е изтощена“ и не питат мрежата,
ако резултатът не трябва на никого (изключени известия, няма уиджет, няма вход).

## Сигурност

| Мярка | Къде |
|---|---|
| Само HTTPS, без cleartext, само системни CA | `network_security_config.xml`, `ConnectionSpec.MODERN_TLS` |
| Токени, ръчна карта и читателски кеш — AES-256-GCM с ключ от Android Keystore | `KeystoreCipher`, `SecureSessionStore`, `FilePayloadCache(cipher)` |
| Паролата никога не се пази; `CharArray` се зачиства след заявката | `LoginViewModel`, `RemoteInvLibClient.login` |
| „Не ме помни“ → сесия само в паметта | `SecureSessionStore.save(persist = false)` |
| „Изход“ — първо изчистване на телефона (и без връзка, и при затворен екран), после анулиране на моста във фона | `AuthRepository.logout` |
| Какво изчезва и какво остава при изход, друг читател и временно нечетима сесия | `ReaderSessionWatcher` |
| Изтичане на токена → refresh; отказ → изход и изтриване на личния кеш | `AuthRepository.validSession` |
| Защита от налучкване (5 опита → 60 s, удвояване); оцелява при рестарт, не се нулира при изход | `LoginThrottle`, `DataStoreThrottleStore` |
| „Наш ли е адресът“ — точен хост на разчетения адрес, само `https`; чуждото — във външния браузър | `TrustedLinks` (`DeepLinks.forUrl`, `SitePageScreen`, `fetchPage`, `ScanCodes`) |
| Обновление само с проверена сума и същия подпис; неразчетен подпис = отказ | `AppUpdater.verifyApk`, `SigningCheck` |
| Ограничение на честотата на заявките към сайта/каталога | `CachedResource.minRefreshMillis` |
| Без архивиране в облака/прехвърляне на данни | `allowBackup=false`, `data_extraction_rules.xml` |
| Без логове с лични данни; R8 премахва `Log.d/i/v` в release | `proguard-rules.pro` |
| Без тайни в Git; конфигурация от среда/`.env` | `.env.example`, `.gitignore` |
| Production не може да ползва демо данни (кодът е само в `src/dev`) | `FlavorServices` |
| `INFLIB_API_URL` се приема само с `https://` | `AppConfig.inflibConfigured` |

## Build варианти

| Вариант | applicationId | Демо данни |
|---|---|---|
| `devDebug` / `devRelease` | `org.chyavorec.app.dev` | по `USE_MOCK_DATA` (по подразбиране `true`) |
| `prodDebug` / `prodRelease` | `org.chyavorec.app` | **никога** |
| `prodPlay` (AAB за Google Play) | `org.chyavorec.app` | **никога** |

Самообновяване (`AppUpdater`, стъпка в `PeriodicSyncWorker`, `UpdateInstallReceiver`) е
включено само в `prodRelease` (`BuildConfig.SELF_UPDATE`). Останалото приложение го вижда само
през интерфейса `update/SelfUpdate` (`AppContainer.updater`). Кодът му е в `app/src/selfUpdate/`
и се компилира само в build-овете извън Google Play (debug — за тестовете, release); `prodPlay` (и
производните му за профила) компилира празната реализация от `app/src/noSelfUpdate/` — без
PackageInstaller, адрес на update.json (`BuildConfig.UPDATE_MANIFEST_URL` липсва), настройки и
диалог (изборът — `androidComponents.onVariants` в `app/build.gradle.kts`). `prodPlay` е
`release` + `src/play/AndroidManifest.xml`, който премахва
`REQUEST_INSTALL_PACKAGES`, `UPDATE_PACKAGES_WITHOUT_USER_ACTION` и receiver-а;
CI проверява, че ги няма в слетия манифест, а в dex-а на AAB-а — `PackageInstaller$Session`,
адреса на update.json и receiver-а (APK-ът от GitHub — обратното). Подробно — README,
„Автоматично обновяване“.

## Тестове

| Вид | Къде | Какво покрива |
|---|---|---|
| Unit | `shared/src/test` | дати, празници, нормализиране на текст, URL, ISBN, сроковете, членство, фоновите правила, дневника |
| Парсери | `SiteParsingTest`, `KatalogParserTest` | реалните news.json, rss.xml, index.json, files.json, страниците „За нас“ и „Контакти“, реален katalog.json |
| Търсене | `CatalogSearchEngineTest`, `CatalogFtsSearchTest`, `CatalogFtsRepositoryTest` | всички полета, филтри, сортиране, FTS индексът срещу търсачката в паметта, 15 000 записа < 200 ms |
| Repository | `RepositoryTest`, `CachingTest`, `AuthRepositoryTest`, `LoginFlowsTest`, `ReaderDataTest`, `LoanRenewTest`, `ReaderMessagesTest` | офлайн fallback, ограничение на честотата, сесии, refresh, изход, brute-force, читателските данни |
| Обновяване | `UpdateCheckerTest`, `app/.../AppUpdaterTest` | update.json (строга проверка на адреса и SHA-256), по-нова версия/minSdk, отхвърляне на повреден или чужд файл, изключено извън prodRelease |
| API | `HttpServicesTest` (MockWebServer) | резервен източник на каталога, данните на сайта, предложеният InvLib API, грешки |
| Сигурно съхранение | `app/.../SecureStorageTest` | шифроване на диска, повреден кеш, сесия без запомняне |
| ViewModel | `app/.../ViewModelTest`, `HomeViewModelTest`, `LoansViewModelTest`, `MessagesViewModelTest` | debounce търсене, филтри на новини, любими, офлайн грешка, заемания, съобщения |
| Фонова работа | `app/.../PeriodicSyncWorkerTest`, `MessagePollWorkerTest`, `LoanReminderWorkerTest` … | стъпките на задачите, известията, напомнянията |
| База | `app/.../AppDatabaseMigrationTest`, `CatalogIndexStoreTest` | миграциите срещу `app/schemas/`, FTS индексът |
| UI (Compose + Robolectric) | `app/.../MainFlowsUiTest`, `TabNavigationTest`, `DeepLinksTest` | начален екран от сайта, търсене в каталога → книга, гост → ръчна карта, демо вход → „Моите книги“, навигация, връзки |
| Снимки на екраните | `app/.../ScreenshotTest`, `LargeFontScreenshotTest`, `VisualsScreenshotTest`, `HolidayDecorScreenshotTest`, `PlayScreenshotTest` | PNG в клона `screenshots` при всеки push; за Play — `store/screenshots/` |
