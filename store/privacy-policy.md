# Политика за поверителност — приложение „Читалище Яворец“

Последна актуализация: 25 декември 2026 г.

## Кой обработва данните

Приложението „Читалище Яворец“ е официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Яворец, общ. Габрово (наричано по-долу „читалището“). Връзка: chitalishte_yavorec@abv.bg.

## Принцип

Приложението събира възможно най-малко данни. То няма реклами, няма анализ на поведението (analytics), няма услуги за проследяване и не изпраща отчети за сривове към трети страни.

## Какви данни се обработват

Публично съдържание: новините, събитията, снимките и страниците се зареждат от сайта chyavorec.org, а библиотечният каталог — от публичния файл katalog.json на системата InvLib, хостван в GitHub (raw.githubusercontent.com и cdn.jsdelivr.net). При всяка такава заявка съответният сървър вижда IP адреса на устройството, както при посещение на обикновен уебсайт. Каталогът не съдържа лични данни на читатели. Кориците на книгите в публичния каталог се зареждат по ISBN от covers.openlibrary.org (Internet Archive) — този сървър вижда IP адреса и ISBN-а, нищо друго; ако в каталога е посочена сканирана корица, тя се зарежда от адреса, записан в каталога, и съответният сървър вижда IP адреса. И двете се изключват от „Настройки › Данни › Корици от интернет“. В личните екрани (история на четенето, заети книги, „Искам да прочета“, „За теб“, картата, както и страницата на книга, отворена от тях) корици от интернет не се зареждат никога — там кориците се рисуват на телефона.

Съобщения от читалището: приложението проверява публичния файл със съобщения на chyavorec.org най-често веднъж на час (по-рядко — до веднъж на 6 часа, докато няма нови съобщения) и спира проверките, ако не е отваряно 14 дни. Съобщенията „само за членове“ се показват, ако на устройството е въведена читателска карта, след вход или при вход с членската карта на читалището — тази проверка е на устройството и нищо не се изпраща към сайта. Прочетените съобщения се помнят само на устройството.

Лични съобщения от библиотеката: след вход, ако сървърът на читалището го поддържа, библиотеката може да ти изпрати лично съобщение (напр. за запазена книга). То идва по HTTPS от сървъра на читалището, пази се шифровано на телефона и се изтрива при изход; отбелязването „прочетено“ се изпраща към същия сървър. Известието за ново лично съобщение се подготвя на телефона; когато заключеният екран е настроен да скрива чувствително съдържание, там то показва само „Имаш лично съобщение от библиотеката“, без съдържанието.

Обновления: версията, инсталирана извън Google Play, проверява за нова версия във файла update.json в GitHub (github.com) и изтегля новата версия оттам. Изпраща се само обикновена заявка (IP адресът е видим за GitHub); не се изпращат лични данни. Автоматичното обновяване се изключва от „Настройки › Обновления“. Версията от Google Play се обновява от Google Play.

Данни само на устройството: настройки (тема, език, известия), запазени новини, напомняния за събития, история на търсенията и кеширано публично съдържание за офлайн работа. Те не напускат устройството и не се архивират в облака. Последната книга, отворена от публичния каталог, става пряк път към нея при задържане на иконата на приложението; той също е само на телефона и се маха при „Изход“ и „Изчисти временните данни“. Приложението пази и локален дневник на грешките само на устройството; той включва и времена на стартиране и плавност на екраните, без лични данни, и напуска устройството единствено ако го споделиш ти („Настройки › Информация › Диагностика“).

„Искам да прочета“: списъкът с отбелязаните книги (и дали да ти кажем, когато някоя е на рафта) се пази само на устройството — наличността се сравнява с публичния каталог на телефона, без да се изпраща кои книги са отбелязани; изходът не го изтрива, а „Изчисти списъка“ (в самия списък) и деинсталирането — да. Ако за някоя книга е включено „Кажи ми, когато е на рафта“, наличността се проверява и във фонов режим: около веднъж на 6 часа приложението тегли публичния каталог katalog.json от GitHub (raw.githubusercontent.com или cdn.jsdelivr.net), без да изпраща списъка (само при включени известия „Отново на рафта“ и докато приложението е отваряно в последните 14 дни).

Читателска карта: ако въведеш номера на своята карта, той (и името, ако го въведеш) се пази шифрован с ключ от Android Keystore само на това устройство.

Вход (само при съгласие, дадено в библиотеката, и издаден ПИН): номерът на читателската карта и ПИН-ът се изпращат само по HTTPS към сървъра на читалището (chyavorec.org) и ПИН-ът никога не се записва. При вход се изпраща и моделът на телефона (напр. „Pixel 8“), за да се разпознава сесията. Пази се само шифрован токен за сесията. Името ти, заетите книги, сроковете и членството идват от този сървър, който получава от библиотечната програма само данните на съгласилите се читатели (без ЕГН, адрес и телефон), и се кешират шифровано на устройството. Съгласието се оттегля в библиотеката — тогава данните ти се изтриват от сървъра при следващото обновяване.

Мениджър на пароли: запазването на номера на картата и ПИН-а в мениджъра на пароли на телефона е по желание — прави се само ако се съгласиш, и те се пазят от системния мениджър на пароли, а не от приложението. Ако мениджърът на пароли (напр. Google Password Manager) синхронизира паролите, той може да синхронизира номера и ПИН-а и с профила ти в Google (или при съответния доставчик) — по неговите условия.

Защита на входа: след няколко неуспешни опита за вход входът временно се блокира (на устройството и на сървъра), за да не може ПИН-ът да бъде отгатнат.

Отключване на личните екрани (по избор, „Настройки › Поверителност“): картата, заеманията, историята и личните съобщения се отварят след отключване със заключването на телефона (пръстов отпечатък, лице или ПИН) — проверката прави системата на телефона, а приложението никога не получава биометрични данни.

Уиджети на началния екран (ако ги добавиш): „Читалище Яворец“ показва само броя книги за връщане и сроковете им, а „Моята карта“ — само най-близкия срок и коя карта имаш (читателска, членска); баркодът и QR кодът се отварят в приложението. Без заглавия, без име и без номер на картата.

Скенер на баркодове: сканира скенерът на Google Play услугите — той включва камерата само докато е отворен и разчита кода на телефона; приложението няма достъп до камерата и получава само разчетения номер, а кадрите не се записват и не се изпращат от приложението. Когато сканираш, компонентът на Google за скенера може да изпраща до Google диагностични данни за работата си (с номер на инсталацията, който не служи да те разпознае — без име и без това, което сканираш), по условията на Google; приложението не ги получава.

История на четенето: за читатели, дали съгласие в библиотеката, списъкът с върнати книги идва от сървъра на читалището и се пази шифрован на телефона. „Подобни книги“ се подбират само на телефона. „Читателски дневник“: оценките и бележките ти за прочетени книги остават само на телефона, не се изпращат никъде и се изтриват при изход — освен ако в потвърждението на изхода махнеш отметката „Изтрий и бележките от читателския дневник“: тогава остават на телефона и се показват пак при следващия ти вход (вход на друг читател ги изтрива); в споделената картинка „Препоръчай“ влиза само оценката, а бележката — само ако я включиш. Целта за годината в „Моето“ (колко книги искаш да прочетеш) също е само на телефона и се изтрива при изход заедно с дневника (остава само ако остане и той).

Удължаване на срока: заявката се изпраща до сървъра на читалището и се изпълнява от библиотечната програма при следващото ѝ обновяване.

Заявка за книга: ако заявиш книга от каталога, заявката (коя книга) се изпраща до сървъра на читалището, за да може библиотеката да я отдели за теб. Телефонът помни седмица, че си я заявил (шифровано, изтрива се при изход).

Документи: „Отвори с приложение за PDF“ сваля документа от chyavorec.org във временните данни на приложението (пази се до седмица) и го отваря в избрано от теб приложение за PDF на телефона.

„Старият вестник“ сваля статията (PDF) от chyavorec.org във временните данни, за да я четеш и без връзка; „Познай Яворец“ съставя въпросите на телефона, а резултатите и серията ти се пазят само там.

Картинки за споделяне: картинките (на събитие, книга, новина или от „Моята читателска година“) се създават на телефона и излизат от него само ако ти избереш да ги споделиш и къде.

„Дари спомен“: снимките и текстът, които избереш, излизат от телефона само с писмо от твоето приложение за имейл до читалището — приложението само не качва нищо.

„Стани член“: попълненото заявление (имена, населено място и адрес, телефон, по желание имейл, вид членство, име на родител или организация, интереси и бележка) се изпраща по HTTPS до сайта на читалището (chyavorec.org), който го препраща като писмо само до имейла на читалището чрез пощенската услуга Resend; имейлът ти, ако си го написал, е само адрес за отговор. Нито приложението, нито сайтът записват заявлението; докато не е изпратено, черновата е само в паметта на приложението (не се пише на диска) и изчезва при затварянето му. Данните се ползват от читалището само за членството.

Членска карта на читалището (отделно от читателската карта на библиотеката): при вход членският номер и ПИН-ът се изпращат по шифрована връзка (HTTPS) до сървъра на читалището на chyavorec.org, който ги сверява с регистъра на членовете. ПИН-ът не се пази никъде — на телефона остават само ключовете за достъп, шифровани с ключ от Android Keystore, във файл, който не се архивира. Картата (име, членски №, вид и статус на членството, платен ли е членският внос) и офлайн пропускът се пазят шифровани на телефона, за да се показват и без връзка; изходът ги изтрива. Само на телефона се помни и за кои години печатът „Платено“ вече е показан, за да не се повтаря — изтрива се при изход. QR кодът на картата е шифрован и подписан от сървъра и важи кратко (живият код — 5 минути, офлайн пропускът — до 14 дни); в него са името, членският №, видът на членството и дали вносът е платен.

Членската карта извън приложението: докато си влязъл като член, при задържане на иконата на приложението има пряк път „Членска карта“, а в бързите настройки можеш да добавиш плочка със същото име. Те показват само този надпис — без име и членски № — и отварят картата в приложението; прекият път се маха при изход.

Проверка на членска карта (само за служители на читалището): служителят влиза с код, издаден от администратора на читалището; ключовете за проверка се пазят шифровани на телефона му. Сканираният код се проверява от сървъра на читалището по актуалния регистър, а без връзка — на самия телефон с ключовете. Служителят вижда името, членския №, статуса и вноса на члена; нито сървърът, нито приложението записват кои кодове са сканирани и какъв е резултатът. Сканира скенерът на Google Play услугите (както при баркодовете).

ЯВОРА: разговорът с помощника на читалището е само в паметта на приложението — не се записва на диска, не влиза в дневника на грешките и изчезва с „Нов разговор“, при „Изход“ на читателя и при затваряне на приложението. Собствените си отговори ЯВОРА съставя на телефона от данните на сайта и публичния каталог, без да изпраща въпроса.

BgGPT в ЯВОРА (по избор): ако приемеш условията на услугата (за лица на поне 14 години), ЯВОРА може да попита изкуствения интелект BgGPT 4 на INSAIT — с бутона „Попитай BgGPT“ или, докато е включено „BgGPT се включва сам“, когато няма точен отговор. По HTTPS до сървъра на читалището (chyavorec.org) се изпращат въпросът ти и до два предишни въпроса от същия разговор; както при всяка заявка, сървърът вижда и IP адреса на устройството. Сървърът сам избира откъси от публикуваното на сайта и изпраща на INSAIT въпросите и откъсите, но не и IP адреса ти. Съгласно общите условия на INSAIT (https://bggpt.ai/terms) те се обработват само за времето на заявката, в рамките на ЕС/ЕИП, и не се използват за обучение на модела. Ако на сайта няма отговор, а въпросът е общ, сървърът търси темата (например „Васил Левски“, а не самия въпрос) в българската Уикипедия; към нея не се изпращат данни за теб. Въпрос с телефон, имейл, ЕГН или банкова сметка (IBAN) се спира още на телефона и не се изпраща никъде. Моля, не пиши имена, здравни и други чувствителни данни. Сървърът не записва въпросите; готовият отговор (без въпроса) може да остане в паметта му до един час, а за защита от злоупотреба броят на въпросите по IP адрес — до едно денонощие. Приетите условия и изборът дали BgGPT се включва сам се помнят само на телефона; изключваш го под полето за писане или от „Настройки › Поверителност“, а там можеш и да оттеглиш съгласието — тогава въпросите спират да се изпращат. Отговорите на BgGPT са отбелязани с „Изкуствен интелект“ и може да съдържат грешки.

Claude в ЯВОРА (по избор, за лица на поне 18 години): когато Claude е включен на сайта на читалището и приемеш условията му, на въпросите отговаря изкуственият интелект Claude на Anthropic (Anthropic Ireland, Limited) — с бутона „Попитай Claude“ или, докато е включено „Claude се включва сам“, когато ЯВОРА няма точен отговор. Който е на 14–17 години или не желае Claude, избира „Само BgGPT“. До сървъра на читалището се изпращат същите данни, както при BgGPT, а той изпраща на Anthropic въпроса, до два предишни въпроса и откъси от публикуваното на сайта, но не и IP адреса ти. Ако отговорът не е на сайта, темата се търси в Уикипедия, а при нужда и в интернет чрез търсачката на Anthropic — с кратка заявка, а не със самия въпрос. Данните се съхраняват в САЩ, а обработката може да става и в други държави извън ЕС; предаването е по стандартните договорни клаузи на Европейския съюз. Anthropic пази въпросите и отговорите до 30 дни (по-дълго при нарушение на правилата за ползване или по закон) и не обучава модела с тях. Когато Claude не е достъпен, отговаря BgGPT при условията по-горе. Лични данни във въпроса и тук се спират още на телефона. Изключването и оттеглянето на съгласието са както при BgGPT и важат за двата. За да следи разходите, сайтът пази само общ брой отговори и използван обем текст по дни, без данни за теб.

Докладване на отговор: ако докладваш отговор на изкуствения интелект („Докладвай отговора“), до сървъра на читалището се изпращат само въпросът, отговорът, откъде е той (сайта, Уикипедия или интернет), дали го е написал Claude, или BgGPT, и причината, която избереш. Докладът се получава като писмо в пощата на читалището, изпратено през услугата Resend, без твоя IP адрес, и се изтрива до шест месеца след преглеждането му. Ако сървърът не приема доклади, приложението предлага писмо със същото съдържание до читалището — преглеждаш го и го изпращаш ти, от своето приложение за имейл.

Честитки, шевици и преки пътища: личният ред на честитката не се пази; шевиците, които извезваш, се пазят само на телефона (до 8 и една чернова) и излизат от него само като картинка, ако ги споделиш; прекият път на началния екран е на телефона и носи заглавие на книга или събитие само ако сам го добавиш.

Абонамент за календара: ако добавиш календара на читалището (https://chyavorec.org/events.ics) в приложение за календар, то или неговата услуга (напр. Google Календар) тегли файла от сайта по свой график — като обикновена заявка, без лични данни; приложението на читалището не участва в това.

Срок в календара: ако избереш „В календара“ за заета книга, заглавието ѝ, срокът и името на библиотеката се попълват в приложението за календар на телефона ти; то може да ги синхронизира с профила ти (напр. в Google) по своите условия.

## Известия

Известията се подготвят на устройството (периодична проверка за нови публикации, съобщения, срокове и наличност на книгите от „Искам да прочета“). Не се използват сървъри за push известия. Незадължителният седмичен преглед „Тази седмица в Яворец“ се съставя на телефона от публичните събития, новини и каталог. Известията за празници и имени дни (сутринта в 8:00) се подготвят на телефона по календара в приложението и вече свалените местни празници от сайта — без интернет и без да се изпращат данни. Имената, които добавиш в „Само за моите хора“, остават само на телефона; изходът не ги изтрива, а „Изчисти списъка“ (под самия списък) и деинсталирането — да. Когато заключеният екран е настроен да скрива чувствително съдържание, личните известия (за срокове на заети книги, за изтичаща читателска карта, лични съобщения, книги от „Искам да прочета“, върнати на рафта, и имени дни на имена от твоя списък) показват там само общ текст (напр. „Наближава срок за връщане на книга“) — без заглавия и съдържание. Тази настройка е в системните настройки на телефона (известия на заключен екран); при показване на цялото съдържание се виждат и заглавията.

## Твоите права

Можеш по всяко време да изтриеш данните на устройството: „Изход“ изтрива сесията, читателските данни, известията за заемания и лични съобщения, напомнянията за срокове и личните изображения в кеша — снимката в профила и кориците на заетите книги (без „Запомни ме на това устройство“ същото става и при следващото стартиране, ако приложението е било затворено); „Премахни“ изтрива въведената карта; „Изчисти временните данни“ изтрива публичното съдържание и свалените документи; деинсталирането премахва всичко. Изтриване на профила за приложението и данните ти от сървъра можеш да поискаш на https://chyavorec.org/app-delete, в читалището или по имейл. За данните, които библиотеката поддържа за теб като читател (по Наредба № 3 и ОРЗД), можеш да поискаш достъп, корекция или изтриване в читалището или по имейл. Имаш право на жалба до Комисията за защита на личните данни (www.cpdp.bg).

## Деца

Приложението не е насочено към деца под 13 години. То може да се използва без вход и без никакви лични данни. В ЯВОРА BgGPT е за лица на поне 14 години, а Claude — на поне 18 години; и двата са изключени, докато не бъдат приети условията им.

## Промени

При промяна на тази политика новата версия се публикува в приложението и в сайта на читалището.

---

# Privacy policy — “Chitalishte Yavorets” app

Last updated: 25 December 2026

## Who processes the data

“Chitalishte Yavorets” is the official mobile app of the “Vasil Levski – 1922” Community Centre (chitalishte), Yavorets village, Gabrovo municipality, Bulgaria (“the centre”). Contact: chitalishte_yavorec@abv.bg.

## Principle

The app collects as little data as possible. It has no ads, no behavioural analytics, no tracking services and does not send crash reports to third parties.

## What data is processed

Public content: news, events, photos and pages are loaded from chyavorec.org, and the library catalogue from the public katalog.json file of the InvLib system hosted on GitHub (raw.githubusercontent.com and cdn.jsdelivr.net). Each such server sees the device’s IP address, as with any website visit. The catalogue contains no reader data. Book covers in the public catalogue are fetched by ISBN from covers.openlibrary.org (Internet Archive) — that server sees the IP address and the ISBN, nothing else; if the catalogue lists a scanned cover, it is loaded from the address given in the catalogue, and that server sees the IP address. Both are turned off in “Settings › Data › Covers from the internet”. Personal screens (reading history, borrowed books, “Want to read”, “For you”, the card, and a book’s page opened from them) never load covers from the internet — there covers are drawn on the phone.

Messages from the centre: the app checks the public messages file on chyavorec.org at most once an hour (less often — down to once every 6 hours — while there are no new messages) and stops checking if it has not been opened for 14 days. Members-only messages are shown if a library card has been entered on the device, after signing in, or when signed in to the community centre’s membership card — this check happens on the device and nothing is sent to the website. Read messages are remembered only on the device.

Personal messages from the library: after signing in, if the centre’s server supports it, the library can send you a personal message (e.g. about a reserved book). It comes over HTTPS from the centre’s server, is kept encrypted on the phone and is deleted when you sign out; marking it as read is sent to the same server. The notification for a new personal message is prepared on the phone; when the lock screen is set to hide sensitive content, it shows only “You have a personal message from the library” there, without the content.

Updates: the version installed outside Google Play checks for a new version in the update.json file on GitHub (github.com) and downloads it from there. Only a plain request is sent (GitHub sees the IP address); no personal data is sent. Automatic updates can be turned off in “Settings › Updates”. The Google Play version is updated by Google Play.

Data kept only on the device: settings (theme, language, notifications), saved news, event reminders, search history and cached public content for offline use. It never leaves the device and is not backed up to the cloud. The last book you opened from the public catalogue becomes a shortcut to it when you long-press the app icon; it also stays on the phone and is removed by “Sign out” and “Clear temporary data”. The app also keeps a local error log on the device only; it also includes start-up times and screen smoothness, without personal data, and leaves the device only if you share it yourself (“Settings › Information › Diagnostics”).

“Want to read”: the list of books you mark (and whether to tell you when one is on the shelf) is kept only on the device — availability is compared with the public catalogue on the phone, without sending which books are marked; signing out does not delete it, while “Clear list” (in the list itself) and uninstalling do. If “Notify me when it’s on the shelf” is on for a book, availability is also checked in the background: about once every 6 hours the app downloads the public katalog.json from GitHub (raw.githubusercontent.com or cdn.jsdelivr.net), without sending the list (only while “Back on the shelf” notifications are on and the app has been opened in the last 14 days).

Library card: if you enter your card number, it (and your name, if entered) is stored encrypted with an Android Keystore key on this device only.

Sign-in (only with consent given at the library and an issued PIN): your library card number and PIN are sent only over HTTPS to the centre’s server (chyavorec.org), and the PIN is never stored. The phone’s model name (e.g. “Pixel 8”) is also sent at sign-in so that the session can be recognised. Only an encrypted session token is kept. Your name, borrowed items, due dates and membership come from this server, which receives from the library software only the data of readers who have consented (no personal ID number (EGN), address or phone number), and are cached encrypted on the device. Consent is withdrawn at the library — your data is then deleted from the server at the next sync.

Password manager: saving your card number and PIN in the phone’s password manager is optional — it happens only if you agree, and they are kept by the system’s password manager, not by the app. If the password manager (e.g. Google Password Manager) syncs passwords, it may also sync the card number and PIN to your Google account (or the provider’s) — under the provider’s own terms.

Sign-in protection: after several failed sign-in attempts, sign-in is temporarily blocked (on the device and on the server) so that the PIN cannot be guessed.

Unlock for personal screens (optional, “Settings › Privacy”): the card, loans, history and personal messages open only after unlocking with the phone’s screen lock (fingerprint, face or PIN) — the phone’s system does the check, and the app never receives any biometric data.

Home-screen widgets (if you add them): “Chitalishte Yavorets” shows only the number of books due and their due dates, and “My card” shows only the nearest due date and which card you have (library, membership); the barcode and the QR code open in the app. No titles, no name and no card number.

Barcode scanner: scanning is done by the Google Play services code scanner — it turns the camera on only while it is open and reads the code on the phone; the app has no camera access and receives only the decoded number, and frames are never stored or sent by the app. When you scan, Google’s scanner component may send diagnostic data about how it works to Google (with an installation identifier that is not meant to identify you — no name and nothing you scan), under Google’s terms; the app does not receive this data.

Reading history: for readers who consented at the library, the list of returned books comes from the centre’s server and is kept encrypted on the phone. “Similar books” are picked on the phone only. Reading diary: your ratings and notes on books you have read stay on the phone only, are never sent anywhere and are deleted when you sign out — unless, when confirming sign-out, you untick “Also delete the notes in the reading diary”: then they stay on the phone and come back at your next sign-in (a different reader signing in deletes them); the shared “Recommend” image carries only the rating, and the note only if you include it. Your yearly goal in “My library” (how many books you want to read) is also kept on the phone only and is deleted at sign-out together with the diary (it stays only if the diary stays).

Renewals: a renewal request goes to the centre’s server and is carried out by the library program at its next update.

Holds: if you place a hold on a book in the catalogue, the request (which book) goes to the centre’s server so that the library can set the book aside for you. The phone remembers for a week that you placed it (encrypted, deleted when you sign out).

Documents: “Open with a PDF app” downloads the document from chyavorec.org into the app’s temporary data (kept for up to a week) and opens it in a PDF app of your choice on the phone.

“The old newspaper” downloads the article (PDF) from chyavorec.org into temporary data so you can read it offline; “Yavorets quiz” builds its questions on the phone, and your results and streak stay only there.

Share images: images (of an event, a book, a news story or from “My reading year”) are created on the phone and leave it only if you choose to share them, and where.

“Donate a memory”: the photos and text you choose leave the phone only in an e-mail sent by your own e-mail app to the community centre — the app itself uploads nothing.

“Become a member”: the application you fill in (names, town or village and address, phone, optionally e-mail, type of membership, parent’s or organisation’s name, interests and note) is sent over HTTPS to the centre’s website (chyavorec.org), which forwards it as a letter only to the centre’s e-mail address through the Resend mail service; your e-mail, if you gave one, is only the reply-to address. Neither the app nor the website stores the application; until it is sent, the draft is kept only in the app’s memory (never written to storage) and is gone when the app is closed. The centre uses the data only for the membership.

Centre membership card (separate from the library reader card): when you sign in, your member number and PIN are sent over an encrypted connection (HTTPS) to the centre’s server on chyavorec.org, which checks them against the register of members. The PIN is not stored anywhere — the phone keeps only the access keys, encrypted with a key from the Android Keystore, in a file that is not backed up. The card (name, member number, type and status of membership, whether the membership fee is paid) and the offline pass are kept encrypted on the phone so they can be shown without a connection; signing out deletes them. The phone also remembers, on this device only, the years for which the “Paid” stamp has already been shown, so it is not repeated — signing out deletes this too. The card’s QR code is encrypted and signed by the server and is valid for a short time (the live code for 5 minutes, the offline pass for up to 14 days); it contains the name, member number, membership type and whether the fee is paid.

The membership card outside the app: while you are signed in as a member, long-pressing the app icon offers a “Membership card” shortcut, and you can add a tile with the same name to Quick Settings. They show only that label — no name or member number — and open the card in the app; the shortcut is removed when you sign out.

Membership card check (for the centre’s staff only): staff sign in with a code issued by the centre’s administrator; the keys for checking are kept encrypted on their phone. A scanned code is checked by the centre’s server against the current register, and without a connection on the phone itself with the keys. Staff see the member’s name, member number, status and fee; neither the server nor the app records which codes were scanned or the result. Scanning is done by the Google Play services scanner (as with barcodes).

YAVORA: the conversation with the centre’s assistant is kept only in the app’s memory — it is never written to storage or to the error log, and is gone with “New conversation”, when the reader signs out and when the app is closed. YAVORA’s own answers are put together on the phone from the website’s data and the public catalogue, without sending your question.

BgGPT in YAVORA (optional): if you accept the service’s terms (for people aged at least 14), YAVORA can ask INSAIT’s artificial intelligence BgGPT 4 — with the “Ask BgGPT” button or, while “BgGPT steps in by itself” is on, when it has no exact answer. Your question and up to two earlier questions from the same conversation are sent over HTTPS to the centre’s server (chyavorec.org); as with any request, the server also sees the device’s IP address. The server itself picks excerpts from what is published on the website and sends INSAIT the questions and the excerpts, but not your IP address. Under INSAIT’s terms (https://bggpt.ai/terms) they are processed only for the duration of the request, within the EU/EEA, and are not used to train the model. If the website has no answer and the question is a general one, the server looks up the topic (for example “Vasil Levski”, not the question itself) in the Bulgarian Wikipedia; no data about you is sent there. A question with a phone number, e-mail, personal ID number (EGN) or bank account (IBAN) is stopped on the phone and is not sent anywhere. Please don’t write names, health or other sensitive information. The server does not record questions; a finished answer (without the question) may stay in its memory for up to an hour and, to prevent abuse, the number of questions per IP address for up to a day. The accepted terms and whether BgGPT steps in by itself are remembered only on the phone; you can turn it off below the input field or in “Settings › Privacy”, where you can also withdraw your consent — your questions then stop being sent. BgGPT’s answers are marked “Artificial intelligence” and may contain mistakes.

Claude in YAVORA (optional, for people aged at least 18): when Claude is switched on for the centre’s website and you accept its terms, questions are answered by the artificial intelligence Claude by Anthropic (Anthropic Ireland, Limited) — with the “Ask Claude” button or, while “Claude steps in by itself” is on, when YAVORA has no exact answer. Anyone aged 14–17, or who doesn’t want Claude, chooses “BgGPT only”. The centre’s server receives the same data as with BgGPT and sends Anthropic the question, up to two earlier questions and excerpts from what is published on the website, but not your IP address. If the answer isn’t on the website, the topic is looked up in Wikipedia and, if needed, on the internet with Anthropic’s search — with a short query, not the question itself. The data is stored in the USA, and processing may also take place in other countries outside the EU; the transfer is under the European Union’s standard contractual clauses. Anthropic keeps questions and answers for up to 30 days (longer if its usage rules are broken or the law requires it) and does not train the model on them. When Claude isn’t available, BgGPT answers under the conditions above. Personal data in a question is stopped on the phone here too. Turning it off and withdrawing consent work as with BgGPT and apply to both. To keep track of costs, the website stores only the total number of answers and the amount of text used per day, with no data about you.

Reporting an answer: if you report an artificial intelligence answer (“Report this answer”), only the question, the answer, where it came from (the website, Wikipedia or the internet), whether Claude or BgGPT wrote it and the reason you choose are sent to the centre’s server. The report arrives as an e-mail in the centre’s mailbox, delivered by the Resend service, without your IP address, and is deleted within six months of being reviewed. If the server doesn’t accept reports, the app offers an e-mail with the same content to the centre — you review it and send it yourself, from your own e-mail app.

Greeting cards, embroidery and shortcuts: the personal line of a greeting card is not stored; the patterns you embroider are kept only on the phone (up to 8 and one draft) and leave it only as an image if you share them; a home-screen shortcut lives on the phone and carries a book or event title only if you add it yourself.

Calendar subscription: if you add the centre’s calendar (https://chyavorec.org/events.ics) to a calendar app, that app or its service (e.g. Google Calendar) fetches the file from the website on its own schedule — as a plain request, without personal data; the centre’s app is not involved.

Due date in the calendar: if you choose “To calendar” for a borrowed book, its title, the due date and the name of the library are filled in in your phone’s calendar app; that app may sync them with your account (e.g. Google) under its own terms.

## Notifications

Notifications are prepared on the device (periodic checks for new posts, messages, due dates and the availability of “Want to read” books). No push notification servers are used. The optional weekly digest “This week in Yavorets” is put together on the phone from the public events, news and catalogue. Holiday and name day notifications (at 8:00 in the morning) are prepared on the phone from the calendar in the app and the local holidays already downloaded from the website — without the internet and without sending any data. The names you add under “Only for my people” stay on the phone only; signing out does not delete them, but “Clear list” (under the list itself) and uninstalling do. When the lock screen is set to hide sensitive content, personal notifications (about due dates, an expiring reader card, personal messages, “Want to read” books back on the shelf and name days of names from your list) show only a generic text there (e.g. “A library book is due soon”) — no titles or content. This is chosen in the phone’s system settings (notifications on the lock screen); when all content is shown, titles are visible too.

## Your rights

You can delete the data on the device at any time: “Sign out” deletes the session, reader data, loan and personal-message notifications, due-date reminders and the personal images in the cache — your profile photo and the covers of books you borrowed (without “Keep me signed in on this device” the same happens at the next start if the app was closed); “Remove” deletes the entered card; “Clear temporary data” deletes public content and downloaded documents; uninstalling removes everything. You can request deletion of your app account and your data on the server at https://chyavorec.org/app-delete, at the centre or by email. For the data the library keeps about you as a reader (under Bulgarian Ordinance No. 3 and the GDPR), you can request access, correction or deletion at the centre or by email. You may lodge a complaint with the Bulgarian Commission for Personal Data Protection (www.cpdp.bg).

## Children

The app is not directed at children under 13. It can be used without signing in and without any personal data. In YAVORA, BgGPT is for people aged at least 14 and Claude for people aged at least 18; both stay off until their terms are accepted.

## Changes

If this policy changes, the new version is published in the app and on the centre’s website.
