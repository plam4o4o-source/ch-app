# API документация

Приложението работи с три източника, и трите в production. Третият — онлайн
достъпът на читателите — е договорът по-долу; реализира го мостът на
chyavorec.org (раздел 3), а функциите извън него (заявяване, подновяване,
наличност, забравен ПИН, изтриване) остават предложение.

| # | Източник | Статус | Код |
|---|---|---|---|
| 1 | chyavorec.org (статичен сайт във Vercel): JSON данни + страници | ✅ съществува | `shared/.../data/site/` |
| 2 | Публичен каталог на InvLib (`katalog.json` в GitHub) | ✅ съществува | `shared/.../data/catalog/` |
| 3 | Онлайн достъп за читатели — мостът на chyavorec.org (данни от InvLib) | ✅ основните маршрути; ⚠️ останалото — предложение | `shared/.../data/invlib/RemoteInvLibClient.kt` |

---

## 1. chyavorec.org (Vercel)

Всички заявки: `GET`, HTTPS, `User-Agent: ChitalishteYavorec-Android/<версия>`.
Изходен код на сайта: `plam4o4o-source/site-yavorec`. Реализация:
`ChyavorecSiteService`, `SiteJsonParser`, `HtmlContentExtractor`,
`ContactsExtractor`, `SiteLinkClassifier`.

### 1.1 Новини — `GET /data/news.json` (+ `GET /rss.xml`)

```json
[{ "id": "news-mu7bidhw0ujc", "title": "…", "date": "2026-08-30", "category": "Състави",
   "excerpt": "…", "content": "<p>…</p>", "cover": "/assets/uploads/news/….webp",
   "tags": ["…"], "author": "pacho" }]
```

| Поле | В приложението |
|---|---|
| `id` | `NewsArticle.id` |
| `title`, `excerpt`, `category`, `author` | заглавие, резюме, категория, автор |
| `date` (ISO) | дата на публикуване (Europe/Sofia) |
| `cover` | снимка (абсолютен адрес) |
| `content` (HTML) | пълен текст → `ContentBlock`-ове (без втора заявка) |

Публичният адрес `/news/<slug>` (за споделяне и „Отвори в сайта“) идва от
`/rss.xml` по заглавие; ако RSS не се зареди — `/news`.

### 1.2 Търсещ индекс — `GET /javora/index.json`

`{"generated": "2026-09-26", "count": 160, "docs": [...]}`. Всеки документ има
`id, type, title, url, excerpt, text` и според типа:

| `type` | Допълнителни полета | Използва се за |
|---|---|---|
| `page`, `history` | — | раздели на сайта („Дейности“, „За читалището“) |
| `event` | `day`, `month`, `monthNum`, `badge` | календар на събитията |
| `archive` | `date`, `category` | търсене (експонати от изложбата) |
| `publication` | `fileUrl`, `category` | исторически публикации (PDF) |
| `document` | `fileUrl`, `date`, `category`, `size` | търсене |
| `news` | `date`, `category`, `cover` | (новините се четат от news.json) |

**Събития.** Календарът е годишен (ден + месец). Датата на събитие е най-близкото
предстоящо настъпване (29 февруари → 28 февруари в невисокосна година);
кешираният календар се „превърта“ към следващата година при нужда.
`badge` е категорията (напр. „Народен обичай“, „Библиотека“, „Читалище“).

### 1.3 Документи — `GET /data/files.json`

```json
[{ "id": "file-…", "title": "Отчет за дейност 2025", "date": "2026-04-30",
   "category": "Годишни отчети", "size": "393.1 KB",
   "url": "/assets/uploads/files/….pdf", "description": "…" }]
```

### 1.4 Празник на деня — `GET /api/calendar?d=Г-М-Д`

Vercel функция на сайта (кешира Православния календар). Приема само вчера,
днес или утре (софийско време), напр. `?d=2026-9-26`.
Отговор: `{"date":"2026-9-26","line":"… **Празник** …"}` — `**…**` се показва удебелено.

### 1.4a Съобщения до приложението — `GET /data/app-messages.json`

Пише се от админ панела на сайта (`admin.html` → „Съобщения до приложението“).
Липсващ файл (404) = няма съобщения.

```json
[{ "id": "msg-lx3k9a2b", "title": "Промяна в работното време", "body": "обикновен текст",
   "audience": "all", "priority": "normal", "createdAt": "2026-09-26T18:00:00Z",
   "expiresAt": "2026-10-10", "url": "https://chyavorec.org/news/…", "author": "pacho" }]
```

| Поле | В приложението |
|---|---|
| `audience` | `all` — всички; `members` — само ако потребителят е влязъл или е въвел членска карта (проверка на устройството) |
| `priority` | `high` → канал „Важни съобщения“ (изскачащо известие) |
| `expiresAt` | последен ден на показване (включително, софийско време) |
| `url` | бутон „Отвори връзката“ — само `https://` |

Приложението проверява на ~1 час (WorkManager) и при отваряне на началния
екран; всяко съобщение дава известие най-много веднъж. Файлът е публичен —
в съобщенията не се пишат лични данни. Невалидните записи се пропускат.

### 1.5 Страници — `GET /<адрес>`

Съдържанието е в `#hp .hp-inner`. Премахват се скриптове, стилове, форми,
навигация и скритите елементи; броячите (`data-target`) получават стойността
си; изображения без истински адрес, логото и подписът се пропускат. Заглавието
е `<title>` до „ | “.

### 1.6 Контакти — страницата `/kontakti`

Адресът (редовете след „Адрес“), лицата за контакт (Председател, Секретар),
`mailto:`/`tel:` връзки, работното време (ден + часове, дори на отделни редове)
и Facebook. Телефон се показва само ако е публикуван на сайта.

### 1.7 Галерия

Кориците на новините (албум „Новини“) и снимките в страниците:
фотодокументална изложба (с подписите `.exh-caption-title`), фолклорна група,
клуб за народни танци, „Яворски хлапета“, село Яворец, природа, история,
библиотека, проекти, клубове.

### 1.8 ЯВОРА с Claude и BgGPT — `/api/javora`

Приложението не знае никакъв ключ и не говори направо с моделите — само със сървъра на сайта.
Всички заявки са със заглавие `X-Yavora-App: 1` (без `Origin`/`Referer`) и без HTTP кеш.

- `GET /api/javora` → `{"ready": true|false, "claude"?: true}` — включен ли е BgGPT и включен ли е Claude. Без
  нито един, при грешка или липса на връзка изкуственият интелект не се споменава никъде в приложението; останалото работи.
- `POST /api/javora`, `Content-Type: application/json`:
  `{"q": "3–300 знака (с условията за Claude — до 600)", "terms": "2026-12-a"|"2026-12-c", "prev": ["до 2 предишни въпроса"], "stream": true}`.
  Отговорът е `application/x-ndjson`, по един JSON на ред: `{"step": "site"|"deep"|"wiki"|"web"|"write"}` … и накрая
  `{"done": true, …}` с едно от:
  - `"found": true, "from": "site"|"wiki"|"web", "answer", "sources": [{"title", "url", "kind", "date"}],
    "engine": "bggpt"|"claude"` (`url` при `site` е относителен адрес от сайта; `web` — страница с https;
    абзаците в `answer` са с нов ред);
  - `"found": false` и по избор `"article"` — тема за търсене в Уикипедия, и `"near": {"title", "url",
    "kind", "date"}` — най-близката страница от сайта („Не съм сигурен в отговора. Най-вероятно той е тук:“);
  - `"status", "error"` — готов текст на български; `"personal": true` — лични данни, `"terms": true` —
    нужно е ново съгласие (новите условия идват с нова версия на приложението).
- Кой отговаря, решават приетите условия: `YavoraRules.TERMS` („2026-12-a“, BgGPT, от 14 години) или
  `TERMS_CLAUDE` („2026-12-c“, Claude с BgGPT като резерва, от 18 години) — същите като в `api/javora.js`.
  `engine` казва кой наистина е отговорил. При смяна в сървъра трябва и ново издание на приложението (съгласието се иска пак).
- Въпрос с телефон, имейл, ЕГН или IBAN (`YavoraRules.isPersonal`) не напуска телефона.
- Лимити на сървъра: 4 въпроса в минута и 30 на ден за IP адрес, 12 (Claude — 30) в минута общо → 429.

**Докладване на отговор** (`api/javora/report.js`; писмо до пощата на читалището; при всеки друг отговор
приложението предлага писмо от читателя) —
`POST /api/javora/report`: `{"reason": "wrong"|"offensive"|"other", "q", "answer", "from": "site"|"wiki"|"web",
"engine": "bggpt"|"claude"}` →
200 `{"ok": true}`. Google Play изисква отговор на изкуствен интелект да може да се докладва в приложението.

---

## 2. Публичен каталог на InvLib

```
GET https://raw.githubusercontent.com/plam4o4o-source/yavorec-katalog/main/katalog.json   (основен)
GET https://cdn.jsdelivr.net/gh/plam4o4o-source/yavorec-katalog@main/katalog.json        (резервен)
```

Форматът е описан подробно в [ANALYSIS.md, раздел 2.2](../ANALYSIS.md).
Парсерът (`KatalogParser`) е толерантен: непознати ключове се пренебрегват;
`inv` и `av` се приемат като число, низ или булева стойност; записи без
инвентарен номер или заглавие се пропускат; `cv` се приема само ако е
http(s) адрес. Ключ `i` (ISBN) се чете, ако InvLib започне да го публикува.

Адресите се конфигурират с `CATALOG_URLS` (виж `.env.example`).

---

## 3. Онлайн достъп за читатели — мостът на chyavorec.org

> Реализация: Vercel функция в сайта на читалището
> (`site-yavorec/api/invlib/`), базов адрес
> **`https://chyavorec.org/api/invlib/yavorec`** (`INFLIB_API_URL`, вграден в
> приложението). Данните идват от InvLib: след активация програмата изпраща на
> няколко минути снимка на **съгласилите се** читатели (`POST …/sync`, Bearer =
> ключ за качване, + Ed25519 код за активация) — карта, scrypt хеш на ПИН,
> отворени заемания, валидност на членството; без ЕГН/ЛК/адрес/телефон/имейл.
> Мостът пази снимката шифрована (AES-256-GCM) във Vercel Blob под
> `invlib/{lib}/` и обслужва маршрутите по-долу. Паролата в `/v1/auth/login`
> е **ПИН-ът** (6 цифри), издаден в библиотеката. Реализирани са
> `capabilities`, `login`, `refresh`, `logout`, `me`, `me/loans`,
> `me/membership`, `me/history`, `me/messages`, `me/all`, „прочетено“ и
> удължаването (`renew`); останалото по-долу (holds, availability, reset,
> deletion) остава предложение (`false` в capabilities).

### 3.1 Общи правила

- Само HTTPS (TLS 1.2+). Базов адрес, напр. `https://api.example.bg/invlib`.
- JSON (UTF-8), дати в ISO-8601 (`2026-10-03`).
- Удостоверяване: `Authorization: Bearer <accessToken>`.
- Грешки: HTTP код + тяло `{"error":"<код>","message":"<текст>"}`.
  Приложението разпознава: `401` → невалиден/изтекъл access токен
  (приложението подновява токена веднъж и повтаря заявката; ако пак е `401`
  или подновяването е отказано → нов вход); `403` → „нямаш право на това
  действие“ — показва се грешка, сесията се запазва (изключение:
  `POST /v1/auth/refresh`, вж. 3.4); `404`; `429` + `Retry-After` (секунди);
  `5xx`.
- Непознати полета се пренебрегват (сървърът може да добавя полета свободно).
- Сървърът **трябва** да ограничава опитите за вход (напр. 5 опита / 15 мин.
  на карта и IP) — приложението има и собствено ограничение, но то не е
  достатъчна защита.

### 3.2 `GET /v1/capabilities`

Без удостоверяване. Казва на приложението кои функции да покаже.

```json
{
  "apiVersion": 1,
  "login": true,
  "profile": true,
  "loans": true,
  "membership": true,
  "holds": false,
  "renew": false,
  "passwordReset": false,
  "accountDeletion": false,
  "push": false,
  "availability": true,
  "history": false,
  "messages": false,
  "all": false,
  "messagesBatchRead": false
}
```

Липсващ ключ = `false` (по-стар мост). `history`, `messages`, `all` и
`messagesBatchRead` отключват маршрутите в 3.10a.

Бутоните „Заяви книгата“, „Поднови“, „Забравена парола“ и „Искане за
изтриване на данните“ се показват **само** при `true`.

### 3.3 `POST /v1/auth/login`

```json
{ "cardNumber": "R-0042", "password": "…", "deviceName": "Pixel 8" }
```
Отговор `200`:
```json
{ "accessToken": "…", "refreshToken": "…", "expiresIn": 3600, "readerId": "123" }
```
`401` при грешни данни. Паролата/ПИН-ът се съхранява на сървъра само като
хеш (Argon2id/bcrypt). `cardNumber` = `readers.card_no` в InvLib.

### 3.4 `POST /v1/auth/refresh`

`{ "refreshToken": "…" }` → същият отговор като при вход. `401` (невалиден,
изтекъл или анулиран refresh токен) → приложението изтрива сесията и личните
кеширани данни (нужен е нов вход); оценките и бележките от читателския дневник
остават за същия читател. `403` прекратява сесията само с тяло
`{ "error": "…" }` от моста — страница на защитна стена или портал на Wi-Fi не е изход.
Мостът на читалището: refresh токен 90 дни, сесия най-много 180 дни от входа,
край и при първата заявка след смяна на ПИН-а.

### 3.5 `POST /v1/auth/logout`

С Bearer токен; анулира refresh токена. Отговор `204`.

### 3.6 `POST /v1/auth/password-reset` (по избор)

`{ "cardNumber": "R-0042" }` → `202` винаги (без да издава дали картата
съществува). Изисква имейл на читателя в InvLib.

### 3.7 `GET /v1/me`

```json
{
  "readerId": "123",
  "cardNumber": "R-0042",
  "fullName": "Иван Иванов",
  "photoUrl": null,
  "category": "възрастен",
  "email": "ivan@example.bg",
  "registeredOn": "2021-03-15"
}
```
Източник в InvLib: `readers` (`name`, `card_no`, `category`, `email`,
`registered_at`). **Никога** не се връщат ЕГН, № на лична карта, адрес.

### 3.8 `GET /v1/me/loans`

```json
{
  "loans": [
    {
      "loanId": "9876",
      "inv": 156,
      "title": "Под игото",
      "author": "Иван Вазов",
      "coverUrl": null,
      "dateOut": "2026-09-12",
      "dateDue": "2026-10-03",
      "renewals": 0,
      "canRenew": true
    }
  ]
}
```
Източник: `loans` с `date_in IS NULL` за читателя + `books`. Индикаторът
(🟢 достатъчно време / 🟠 наближава — до 3 дни / 🔴 просрочена) се изчислява
в приложението от `dateDue` и днешната дата (`LoanDueCalculator`).

### 3.9 `GET /v1/me/membership`

```json
{
  "memberNumber": "R-0042",
  "holderName": "Иван Иванов",
  "since": "2021-03-15",
  "validUntil": "2026-12-31",
  "status": "active",
  "barcode": "R-0042"
}
```
`status`: `active` | `expired` | `suspended`. Приложението допълнително
отбелязва членството като изтекло, ако `validUntil` е минала.
Източник: `readers.registered_at`, `re_registered_at`, `status`,
`suspended_until`. `barcode` = съдържанието на Code 39 баркода от картата.

### 3.10 По избор

| Метод | Тяло / отговор | Източник в InvLib |
|---|---|---|
| `POST /v1/me/holds` | `{ "inv": 156 }` → `201` | `holds` |
| `POST /v1/me/loans/{loanId}/renew` | → `202` + `LoanDto` с `renewPending: true` (решава InvLib при следващата синхронизация); `409` `{ "error": "pending" }` — вече е заявено, приложението го показва като изпратено | `loans.renewals`, `settings.extensions_count`, `extension_days` |
| `GET /v1/books/{inv}/availability` | `{ "inv":156, "status":"available|on_loan|unavailable", "dueOn": "2026-10-03" }` | `books.status`, `inventory`, `loans` |
| `DELETE /v1/me` | → `202` (искане за изтриване по чл. 17 ОРЗД) | обработва се от библиотекаря |
| `POST /v1/me/devices` | `{ "fcmToken": "…" }` (незаето: известията от сайта вървят по теми, без списък с устройства — [PUSH.md](PUSH.md)) | нова таблица |

### 3.10a Допълнителни маршрути (само при съответния ключ в capabilities)

| Метод | Ключ | Отговор |
|---|---|---|
| `GET /v1/me/history` | `history` | `{ "items": [{ "loanId", "inv", "title", "author", "dateOut", "dateIn" }], "generated" }` — „Какво съм чел“ |
| `GET /v1/me/messages` | `messages` | `{ "items": [{ "id", "title", "text", "at", "read" }], "generated" }` — лични съобщения, най-новите първо |
| `POST /v1/me/messages/{id}/read` | `messages` | празно тяло → `202` (идемпотентно) |
| `POST /v1/me/messages/read` | `messagesBatchRead` | `{ "ids": [ … ] }` (до 50) → `202` |
| `GET /v1/me/all` | `all` | `{ "profile", "membership", "loans", "history", "messages", "generated" }` — всичко с една заявка; липсваща част се иска поотделно |

Кодът: `ReaderDataRepository` (една заявка `all` за всички кешове) и
`RemoteInvLibClient`; DTO — `shared/.../data/invlib/InvLibDtos.kt`.

### 3.11 Архитектура на моста (препоръка)

InvLib е офлайн програма на Windows — не бива да се излага директно в
интернет. Препоръчителен вариант:

```
[InvLib (Windows, SQLite)] --(периодичен износ само на нужните колони, шифрован)-->
[Мост-сървър (HTTPS, напр. малък VPS/облачна функция)] <--(HTTPS, Bearer)-- [Приложението]
```

- Износът съдържа само: `readers(id, card_no, name, category, email,
  registered_at, re_registered_at, status, suspended_until)`, отворените
  `loans`, `holds`, хеш на ПИН за вход. Без ЕГН/ЛК/адреси.
- Заявките за действия (заявяване, подновяване) се записват в опашка, която
  InvLib изтегля и потвърждава.
- InvLib вече има модел за публикуване (git → GitHub за каталога); мостът
  може да ползва същия подход с частно хранилище или директен HTTPS upload.
