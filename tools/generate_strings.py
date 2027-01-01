# -*- coding: utf-8 -*-
# Генератор на values/strings.xml (bg) и values-en/strings.xml (en) — един източник за двата езика.
# Изпълнение от корена на проекта: python3 tools/generate_strings.py (в CI — с --check: само сравнява).
# key: (bg, en)
# Всеки ключ — само веднъж (и между блоковете, които се сливат в S/P): при повторен генераторът спира
# с грешка, вместо по-късният текст тихо да замени по-ранния.
#
# РЕЧНИК (вълна 30 „texts“) — новите текстове следват него:
# Български
#   - Обръщение: „ти“ навсякъде в интерфейса (Влез, Провери, Докосни, Опитай…; „твоят“, „си“).
#     „Вие“ остава само в текста на честитките към получателя („Бъдете здрави“, „за вас и близките ви“)
#     и в писмата до библиотеката („Здравейте,“).
#   - Гласът на приложението е „ние“: „Не открихме…“, „Зареждаме…“, „Избираме книга…“ (не „Зареждам“).
#   - Повторен опит: „Опитай отново“ (… след малко / … по-късно); не „опитай пак“.
#   - Изтегляне на файл/версия/документ: „изтегля(не)“, „изтеглени“; не „сваля(не)“.
#   - „Премахни“ — махане от списък/от телефона (книга от „Искам да прочета“, напомняне, оценка, снимка
#     от избора, бод, картата); „Изтрий“ — унищожаване на данни (шевица, бележки, сесия, профил и данни);
#     не „Махни“.
#   - Устройството на читателя: „телефона“ („на този телефон“, „само на телефона“). Изключение:
#     „Запомни ме на това устройство“ — цитира се дословно в политиката за поверителност.
#   - Проявите на читалището: „събития“ (не „прояви“). Сметката на читателя: „профил“ (не „акаунт“).
#   - Сайтът: „в сайта“ (не „на сайта“). Докосване: „докосни“, „с едно докосване“ (не „натисни“, „допир“;
#     „дълго натискане“ — както в Android).
#   - Поредица: „N дни подред“, „N месеца подред“ (не „поред“), и в единствено число.
#   - Дати (util/Formatters): дълга „5 декември 2026 г.“ — за събития, новини, членство; кратка
#     „05.12.2026“ — за записите на библиотеката (заемане, срок, наличност „към“, синхронизация);
#     без година „05.12“ — за близки срокове. Един вид факт — един формат на един екран.
# English (British)
#   - Organisation: “the community centre” in prose and in labels (“Community centre”); the app’s name
#     “Chitalishte Yavorets”; the formal name “Community Centre “Vasil Levski – 1922””.
#   - “email” (lower case in running text, “Email” at the start of a label); never “e-mail”.
#   - Sign in / sign out (not log in); library card; catalogue; colour; organisation; favourite.
#   - Retry: “Try again” / “Please try again later”. Download (not fetch) for files and versions.
#   - Remove (from a list or the phone) vs Delete (data is destroyed) — as in Bulgarian.
#   - The reader’s device: “phone” (except “Keep me signed in on this device”, quoted in the privacy policy).
#   - Ratings: “%d out of 5”. Settings paths in quotes: “Settings › Notifications”.
#   - Dates: “5 December 2026” (long), “5 Dec 2026” (short), “5 Dec” (no year); never US order.
#   - Sentence case for titles and buttons (“Yavorets quiz”, “Documents and archive”); no “&”.
#
# Вълна 27 „polish“: кратките надписи на „Отворено сега“ (когато пълният не се събира на един ред)
# и мерните единици на размера на файл (с неделим интервал — числото не остава само на реда).
_W27_POLISH = {
"open_now_short_closing": ("Затваря в %1$s", "Closes at %1$s"),
"open_now_short_opens_today": ("Отваря в %1$s", "Opens at %1$s"),
"open_now_short_opens_tomorrow": ("Отваря утре в %1$s", "Opens tomorrow at %1$s"),
"open_now_short_opens_on": ("Отваря %1$s в %2$s", "Opens %1$s at %2$s"),
"file_size_b": ("%1$s Б", "%1$s B"),
"file_size_kb": ("%1$s КБ", "%1$s KB"),
"file_size_mb": ("%1$s МБ", "%1$s MB"),
"file_size_gb": ("%1$s ГБ", "%1$s GB"),
}

# Вълна 21 „greet“: честитки, преки пътища на началния екран, „Извези шевица“.
_W21 = {
"greeting_send": ("Изпрати честитка", "Send a greeting card"),
"greeting_composer_title": ("Честитка от Яворец", "A greeting from Yavorets"),
"greeting_composer_text": ("Картичката се създава на телефона и излиза от него само когато я споделиш.", "The card is made on your phone and leaves it only when you share it."),
"greeting_line_label": ("Лично за (по желание)", "Personal line (optional)"),
"greeting_line_placeholder": ("Например: За баба Мария", "For example: For Grandma Maria"),
"greeting_line_support": ("Букви, цифри и обичайна пунктуация", "Letters, digits and ordinary punctuation"),
"greeting_share": ("Сподели картичката", "Share the card"),
"greeting_preview_cd": ("Преглед на картичката: %1$s. %2$s", "Card preview: %1$s. %2$s"),
# Закачане на пряк път на началния екран.
"pin_add": ("Добави на началния екран", "Add to home screen"),
"pin_more_cd": ("Още действия", "More actions"),
"pin_sheet_text": ("Пряк път на началния екран на телефона, който отваря избраното с едно докосване. Етикетът не показва лични данни.", "A shortcut on your phone’s home screen that opens the chosen screen with one tap. The label shows no personal data."),
"pin_failed": ("Прекият път не беше добавен.", "The shortcut wasn’t added."),
"pin_my_books": ("Моите книги", "My books"),
"pin_events": ("Събития", "Events"),
"pin_news": ("Новини", "News"),
"pin_card": ("Читателска карта", "Library card"),
"pin_embroidery": ("Шевица", "Embroidery"),
"pin_event_long": ("Събитие: %1$s", "Event: %1$s"),
# „Извези шевица“.
"embroidery_title": ("Извези шевица", "Embroider a pattern"),
"more_embroidery_desc": ("Бод по бод, като на кърпа", "Stitch by stitch, like folk embroidery"),
"embroidery_hint": ("Докосни или плъзни по платното, за да сложиш бод. Докосване върху бод със същия цвят го премахва.", "Tap or drag on the canvas to place a stitch. Tapping a stitch of the same colour removes it."),
"embroidery_canvas_cd": ("Платно за шевица, %1$d на %2$d клетки, %3$s. Рисува се с пръст; за екранен четец има режим с курсор.", "Embroidery canvas, %1$d by %2$d cells, %3$s. Draw with a finger; for screen readers there is a cursor mode."),
"embroidery_colour_burgundy": ("Бордо", "Burgundy"),
"embroidery_colour_gold": ("Злато", "Gold"),
"embroidery_colour_black": ("Черно", "Black"),
"embroidery_colour_cream": ("Кремаво", "Cream"),
"embroidery_colour_green": ("Зелено", "Green"),
"embroidery_colours": ("Цвят на конеца", "Thread colour"),
"embroidery_tool_stitch": ("Бод", "Stitch"),
"embroidery_tool_erase": ("Гума", "Eraser"),
"embroidery_mirror": ("Огледало", "Mirror"),
"embroidery_mirror_none": ("Без", "Off"),
"embroidery_mirror_two": ("Двойно огледало", "Two-way mirror"),
"embroidery_mirror_four": ("Четворно огледало", "Four-way mirror"),
"embroidery_undo": ("Върни", "Undo"),
"embroidery_redo": ("Повтори", "Redo"),
"embroidery_clear": ("Изчисти платното", "Clear the canvas"),
"embroidery_templates": ("Мотиви за начало", "Starting motifs"),
"embroidery_tpl_rhombus": ("Ромб", "Rhombus"),
"embroidery_tpl_rosette": ("Осморъка", "Rosette"),
"embroidery_tpl_tree": ("Дърво на живота", "Tree of life"),
"embroidery_tpl_zigzag": ("Кривулица", "Zigzag"),
"embroidery_tpl_cd": ("Започни от мотива „%1$s“", "Start from the “%1$s” motif"),
"embroidery_save": ("Запази шевицата", "Save the pattern"),
"embroidery_saved": ("Шевицата е запазена", "Pattern saved"),
"embroidery_save_empty": ("Първо извези нещо.", "Stitch something first."),
"embroidery_save_full": ("Можеш да пазиш до %1$d шевици — изтрий някоя.", "You can keep up to %1$d patterns — delete one first."),
"embroidery_mine": ("Моите шевици", "My patterns"),
"embroidery_mine_empty": ("Още няма запазени шевици.", "No saved patterns yet."),
"embroidery_open_item": ("Отвори шевицата от %1$s", "Open the pattern from %1$s"),
"embroidery_delete": ("Изтрий", "Delete"),
"embroidery_deleted": ("Шевицата е изтрита", "Pattern deleted"),
"embroidery_share": ("Сподели като картичка", "Share as a card"),
"embroidery_share_empty": ("Първо извези нещо, за да го споделиш.", "Stitch something first to share it."),
"embroidery_cursor": ("Курсор", "Cursor"),
"embroidery_cursor_pos": ("Ред %1$d, колона %2$d: %3$s", "Row %1$d, column %2$d: %3$s"),
"embroidery_cell_empty": ("празно", "empty"),
"embroidery_cell_stitch": ("%1$s бод", "%1$s stitch"),
"embroidery_up": ("Нагоре", "Up"),
"embroidery_down": ("Надолу", "Down"),
"embroidery_left": ("Наляво", "Left"),
"embroidery_right": ("Надясно", "Right"),
"embroidery_place": ("Постави бод", "Place stitch"),
"embroidery_remove": ("Премахни бод", "Remove stitch"),
"embroidery_card_label": ("Моята шевица", "My embroidery"),
"embroidery_card_note": ("Извезана в приложението на читалището", "Stitched in the community centre app"),
"embroidery_card_cd": ("Шевица: %1$s", "Embroidery: %1$s"),
}

# Вълна 26 „my“: гост в „Моето“ (покана за вход вместо „Сесията е изтекла“), срок в почивен ден — „до днес“.
_W26_MY = {
"notif_due_closed_return_today": ("%1$s библиотеката не работи — върни книгата до днес %2$s", "%1$s the library is closed — return the book by %2$s today"),
"guest_loans_title": ("Влез, за да видиш книгите си", "Sign in to see your books"),
"guest_loans_text": ("След вход тук са заетите ти книги и сроковете им — с напомняне преди срока и удължаване с едно докосване.", "Once you sign in, your borrowed books and their due dates are here — with a reminder before the due date and one-tap renewal."),
"guest_membership_title": ("Влез, за да видиш членството си", "Sign in to see your membership"),
"guest_membership_text": ("След вход тук е членството ти в читалището — номер, валидност и QR код за гишето.", "Once you sign in, your community centre membership is here — number, validity and a QR code for the desk."),
"guest_history_title": ("Влез, за да видиш прочетеното", "Sign in to see what you’ve read"),
"guest_history_text": ("След вход тук е историята на четенето ти, подобни книги и читателският дневник — оценките остават само на телефона.", "Once you sign in, your reading history, similar books and reading diary are here — your ratings stay on your phone."),
"guest_pin_note": ("Читателският номер и ПИН-ът са от библиотеката.", "Your reader number and PIN come from the library."),
}

# Вълна 27 „hours“: работното време на библиотеката (страницата „Библиотека“) е различно от това на
# читалището („Контакти“) — за книгите (срокове, „Отворено“ в каталога) е библиотечното.
_W27_HOURS = {
"library_fallback_hours": ("Понеделник – петък: 08:00 – 12:00\nСъбота и неделя: почивни дни", "Monday – Friday: 08:00 – 12:00\nSaturday and Sunday: closed"),
"contacts_hours_centre": ("Читалище", "Community centre"),
"contacts_hours_library": ("Библиотека", "Library"),
# „Начало“ и уиджетът (за TalkBack): „Отворено сега“ е за читалището; %1$s — надписът (open_now_*).
"open_now_centre": ("Читалище · %1$s", "Community centre · %1$s"),
# Кратко за библиотеката след надписа за читалището на „Начало“ (%1$s — часът на затваряне).
"open_now_with_library": ("%1$s · %2$s", "%1$s · %2$s"),
"open_now_library_until": ("библиотеката до %1$s", "library until %1$s"),
"open_now_library_closed": ("библиотеката е затворена", "library closed"),
}

# Вълна 27 „join“: „Стани член“ — заявлението за членство (както chyavorec.org/chlenstvo).
_W27_JOIN = {
"join_title": ("Стани член", "Become a member"),
"more_join_desc": ("Заявление · 2,00 € на година", "Application · €2.00 a year"),
"join_hero_title": ("Стани член на читалището", "Join the community centre"),
"join_hero_text": ("Попълни заявлението — то отива направо в читалището, без имейл. Членският внос се плаща на място.", "Fill in the application — it goes straight to the community centre, no email needed. The fee is paid in person."),
"join_fee_value": ("2,00 €", "€2.00"),
"join_fee_label": ("годишен членски внос", "annual membership fee"),
"join_since_value": ("от 1922", "since 1922"),
"join_since_label": ("в служба на Яворец", "serving Yavorets"),
"join_why_label": ("Защо да станеш член", "Why become a member"),
"join_why_1": ("Безплатен достъп до библиотеката и читалнята", "Free access to the library and the reading room"),
"join_why_2": ("Участие в самодейните групи, клубовете и курсовете", "Taking part in the amateur groups, clubs and courses"),
"join_why_3": ("Ранна информация за предстоящите събития", "Early news of upcoming events"),
"join_why_4": ("Право на глас в Общото събрание", "A vote at the General Assembly"),
"join_why_5": ("Принос към общностния живот на Яворец", "A part in the community life of Yavorets"),
"join_who_text": ("Членовете са индивидуални — действителни (навършили 18 г.) и спомагателни (до 18 г., със съгласие на родител) — и колективни (организации).", "Members are individuals — full members (18 and over) and associate members (under 18, with a parent’s consent) — or organisations."),
"join_form_label": ("Заявление за членство", "Membership application"),
"join_name": ("Име, презиме и фамилия", "First, middle and last name"),
"join_place": ("Населено място и адрес", "Town or village and address"),
"join_phone": ("Телефон", "Phone"),
"join_email": ("Имейл (ако имаш)", "Email (if you have one)"),
"join_required": ("задължително", "required"),
"join_kind_label": ("Вид членство", "Type of membership"),
"join_kind_adult": ("Индивидуално — действителен член (навършени 18 г.)", "Individual — full member (18 and over)"),
"join_kind_minor": ("Индивидуално — спомагателен член (до 18 г.)", "Individual — associate member (under 18)"),
"join_kind_org": ("Колективно — организация", "Collective — an organisation"),
"join_parent": ("Име на родител / настойник", "Parent’s or guardian’s name"),
"join_org": ("Наименование на организацията", "Name of the organisation"),
"join_interests_label": ("Интересува ме (по желание)", "I’m interested in (optional)"),
"join_int_library": ("Библиотека", "Library"),
"join_int_folklore": ("Фолклорна група", "Folk group"),
"join_int_dances": ("Народни танци", "Folk dances"),
"join_int_kids": ("„Яворски хлапета“", "“Yavorski hlapeta”"),
"join_int_clubs": ("Клубове и кръжоци", "Clubs and hobby groups"),
"join_int_volunteering": ("Доброволчество", "Volunteering"),
"join_note": ("Бележка (по желание)", "Note (optional)"),
"join_consent": ("Желая да бъда приет/а за член, запознат/а съм с Устава и се съгласявам данните ми да се ползват от читалището само за членството.", "I wish to be admitted as a member, I have read the Statute and I agree that the community centre may use my data only for my membership."),
"join_privacy_link": ("Политика за поверителност", "Privacy policy"),
"join_send": ("Изпрати заявлението", "Send the application"),
"join_sending": ("Изпраща се…", "Sending…"),
"join_send_note": ("Заявлението отива като писмо само до читалището (chitalishte_yavorec@abv.bg), през сайта chyavorec.org. Нито приложението, нито сайтът го записват.", "The application goes as a letter only to the community centre (chitalishte_yavorec@abv.bg), via the chyavorec.org website. Neither the app nor the website stores it."),
"join_err_name": ("Моля, напиши имената си.", "Please enter your full name."),
"join_err_place": ("Моля, напиши населено място и адрес.", "Please enter your town or village and address."),
"join_err_phone": ("Моля, напиши телефон за връзка.", "Please enter a phone number."),
"join_err_email": ("Имейлът изглежда непълен.", "The email address looks incomplete."),
"join_err_kind": ("Моля, избери вид членство.", "Please choose a type of membership."),
"join_err_parent": ("Моля, напиши името на родителя или настойника.", "Please enter the parent’s or guardian’s name."),
"join_err_org": ("Моля, напиши наименованието на организацията.", "Please enter the name of the organisation."),
"join_err_agree": ("Нужно е съгласие, за да бъде прието заявлението.", "Consent is needed for the application to be accepted."),
"join_err_summary": ("Провери отбелязаните полета.", "Please check the marked fields."),
"join_offline": ("Няма връзка с интернет. Заявлението е запазено — изпрати го, когато има връзка.", "No internet connection. Your application is kept — send it once you are online."),
"join_no_response": ("Сървърът не отговаря. Заявлението е запазено — опитай отново след малко.", "The server isn’t responding. Your application is kept — please try again shortly."),
"join_try_again": ("Провери данните и докосни „Изпрати заявлението“ още веднъж.", "Check the details and tap “Send the application” once more."),
"join_rate_limited": ("От тази мрежа са изпратени твърде много заявления. Опитай отново по-късно или се обади в читалището.", "Too many applications have been sent from this network. Try again later or call the community centre."),
"join_unavailable": ("Заявлението не можа да се изпрати автоматично. Изпрати го по друг начин:", "The application couldn’t be sent automatically. Send it another way:"),
"join_by_email": ("От моя имейл", "From my email"),
"join_open_site": ("В сайта", "On the website"),
"join_sent_title": ("Заявлението е изпратено", "Application sent"),
"join_sent_text_phone": ("Благодарим, %1$s! Заявлението ти е при читалището. Ще се свържем с теб по телефона.", "Thank you, %1$s! Your application is with the community centre. We’ll contact you by phone."),
"join_sent_text_email": ("Благодарим, %1$s! Заявлението ти е при читалището. Ще ти отговорим на %2$s или по телефона.", "Thank you, %1$s! Your application is with the community centre. We’ll reply to %2$s or by phone."),
"join_sent_fee": ("Членският внос (2,00 € на година) се плаща в читалището в работно време.", "The membership fee (€2.00 a year) is paid at the community centre during opening hours."),
"join_sent_hours": ("Адрес и работно време", "Address and opening hours"),
"join_done": ("Готово", "Done"),
"join_invite_title": ("Още не си член?", "Not a member yet?"),
"join_invite_text": ("Подай заявление от телефона — членският внос е 2,00 € на година.", "Apply from your phone — the fee is €2.00 a year."),
}

S = {
"app_title": ("Читалище Яворец", "Chitalishte Yavorets"),
"app_subtitle": ("НЧ „Васил Левски – 1922“", "Community Centre “Vasil Levski – 1922”"),
"org_short": ("НЧ „Васил Левски – 1922“", "“Vasil Levski – 1922”"),
"org_place": ("с. Яворец", "Yavorets village"),
"org_library_name": ("Библиотека при НЧ „Васил Левски – 1922“, с. Яворец", "Library of the “Vasil Levski – 1922” Community Centre, Yavorets"),
"tab_home": ("Начало", "Home"),
"tab_catalog": ("Каталог", "Catalogue"),
"tab_my": ("Моето", "My library"),
"tab_news": ("Новини", "News"),
"tab_more": ("Още", "More"),
"qa_card": ("Читателска карта", "Library card"),
"qa_about": ("За читалището", "About us"),
"qa_contacts": ("Контакти", "Contacts"),
"action_all": ("Всички", "All"),
"action_back": ("Назад", "Back"),
"action_cancel": ("Отказ", "Cancel"),
"action_catalog": ("Към каталога", "Open catalogue"),
"action_clear": ("Изчисти", "Clear"),
"action_clear_filters": ("Без филтри", "Reset filters"),
"action_close": ("Затвори", "Close"),
"action_edit": ("Промени", "Edit"),
"action_load_more": ("Покажи още", "Show more"),
"action_login": ("Вход", "Sign in"),
"action_logout": ("Изход", "Sign out"),
"action_ok": ("Добре", "OK"),
"action_open_site": ("Отвори в сайта", "Open on the website"),
"action_remove": ("Премахни", "Remove"),
"action_retry": ("Опитай отново", "Try again"),
"action_save": ("Запази", "Save"),
"action_unsave": ("Премахни от запазените", "Remove from saved"),
"action_save_named": ("Запази: %1$s", "Save: %1$s"),
"action_unsave_named": ("Премахни от запазените: %1$s", "Remove from saved: %1$s"),
"action_search": ("Търсене", "Search"),
"action_send": ("Изпрати", "Send"),
"action_share": ("Сподели", "Share"),
"action_undo": ("Отмени", "Undo"),
"loading": ("Зареждане…", "Loading…"),
"sync_never": ("никога", "never"),
"last_sync": ("Последна синхронизация: %1$s", "Last synced: %1$s"),
"offline_banner": ("Няма интернет връзка. Показваме последно наличните данни.", "No internet connection. Showing the last available data."),
"stale_banner": ("Временно не можем да обновим данните. Показваме последно наличните.", "We can’t refresh the data right now. Showing the last available data."),
"offline_global": ("Няма интернет връзка", "No internet connection"),
"demo_banner": ("ДЕМО ДАННИ — само за разработка, не са реални", "DEMO DATA — development only, not real"),
"error_title": ("Нещо се обърка", "Something went wrong"),
"error_offline_title": ("Няма връзка", "You’re offline"),
"error_network": ("Провери интернет връзката си и опитай отново.", "Check your internet connection and try again."),
"error_no_response_title": ("Няма отговор", "No response"),
"error_no_response": ("Телефонът е с интернет, но сървърът не отговаря. Опитай отново след малко.", "Your phone is online, but the server isn’t responding. Please try again shortly."),
"error_temporary": ("Временно не можем да заредим данните. Опитай отново след малко.", "We can’t load the data right now. Please try again shortly."),
"error_temporary_subject": ("Временно не можем да заредим %1$s. Опитай отново.", "We can’t load %1$s right now. Please try again."),
"error_unauthorized": ("Сесията е изтекла. Моля, влез отново.", "Your session has expired. Please sign in again."),
"error_not_found": ("Не открихме търсеното съдържание.", "We couldn’t find this content."),
"error_no_app": ("Няма приложение, което да отвори това.", "There’s no app that can open this."),
"subject_news": ("новините", "the news"),
"subject_article": ("статията", "the article"),
"subject_catalog": ("каталога", "the catalogue"),
"subject_events": ("събитията", "the events"),
"subject_loans": ("заеманията", "your loans"),
"subject_history": ("историята на четенето", "your reading history"),
"renew_requested": ("Заявката е изпратена. Библиотеката ще удължи срока при следващото обновяване на програмата си.", "Request sent. The library will extend the due date when its library software next syncs."),
"loan_renew_pending": ("Заявено удължаване · чака библиотеката", "Renewal requested · waiting for the library"),
"loan_renew_rejected": ("Удължаването е отказано: %1$s", "Renewal declined: %1$s"),
"loan_renew_rejected_noreason": ("Удължаването е отказано.", "Renewal declined."),
"loan_renew_done": ("Удължено ✓", "Renewed ✓"),
"na_history": ("Историята на четенето още не е включена от библиотеката.", "The library hasn’t switched on reading history yet."),
"na_messages": ("Личните съобщения още не са включени от библиотеката.", "The library hasn’t switched on personal messages yet."),
"renew_conflict_pending": ("Удължаването вече е заявено и чака библиотеката.", "A renewal has already been requested and is waiting for the library."),
"renew_conflict_not_allowed": ("Тази книга не може да се удължи онлайн. Попитай в библиотеката.", "This book can’t be renewed online. Please ask at the library."),
"renew_conflict_other": ("Удължаването не беше прието. Опитай отново по-късно.", "The renewal wasn’t accepted. Please try again later."),
"history_title": ("Прочетени книги", "Books read"),
"my_history_desc": ("Историята на четенето и подобни книги", "Your reading history and similar books"),
"history_empty": ("Още няма прочетени книги", "No books read yet"),
"history_empty_hint": ("Върнатите книги ще се появят тук след следващото обновяване от библиотеката.", "Returned books will appear here after the library’s next update."),
"history_year_all": ("Всички години", "All years"),
"history_source_note": ("Историята идва от библиотеката само за читатели, дали съгласие.", "Reading history comes from the library only for readers who have given consent."),
"history_similar": ("Подобни книги", "Similar books"),
"history_similar_note": ("Подбрани на телефона по раздел и автор — нищо не се изпраща.", "Picked on your phone by section and author — nothing is sent anywhere."),
# „Читателски дневник“: лични оценки (розетки) и бележки на ред — само на телефона.
"diary_question": ("Хареса ли ти?", "Did you like it?"),
"diary_rating_cd": ("Оценка на книгата", "Rating of the book"),
"diary_rating_state": ("%1$d от 5", "%1$d out of 5"),
"diary_rating_none": ("Без оценка", "Not rated"),
"diary_not_now": ("Не сега", "Not now"),
"diary_note_label": ("Бележка (по желание)", "Note (optional)"),
"diary_note_add": ("Добави бележка", "Add a note"),
"diary_note_count": ("%1$d/%2$d", "%1$d/%2$d"),
"diary_remove": ("Премахни оценката", "Remove rating"),
"diary_recommend": ("Препоръчай", "Recommend"),
"diary_private": ("Оценките и бележките са само на телефона.", "Ratings and notes stay on your phone."),
"diary_title": ("Читателски дневник", "Reading diary"),
"diary_share_title": ("Препоръчай книгата", "Recommend this book"),
"diary_share_include_note": ("Включи бележката", "Include my note"),
"diary_share_note_hint": ("Бележката ти е лична — без този избор в картинката няма да я има.", "Your note is private — without this choice it won’t be on the image."),
"diary_signin": ("Влез, за да водиш читателски дневник — оценки на прочетените книги, само на телефона.", "Sign in to keep a reading diary — ratings of the books you’ve read, kept on your phone only."),
"reading_title": ("Моето четене", "My reading"),
"reading_months_label": ("Книги по месеци", "Books per month"),
"reading_sections_label": ("По раздели", "By section"),
"reading_sections_other": ("Други", "Other"),
"reading_sections_cd": ("Книги по раздели: %1$s", "Books by section: %1$s"),
"reading_months_none_cd": ("Няма взети книги през последните 12 месеца", "No books borrowed in the last 12 months"),
"reading_open_history": ("Цялата история", "Full history"),
"reading_total": ("общо", "in total"),
"reading_favourite_author": ("любим автор", "favourite author"),
"reading_note": ("Изчислено на телефона от историята ти — нищо не се изпраща.", "Worked out on your phone from your history — nothing is sent anywhere."),
# „Моята читателска година“ — историята на цял екран (като „Wrapped“).
"year_title": ("Моята читателска година", "My reading year"),
"year_title_with": ("Моята читателска година %1$d", "My reading year %1$d"),
"year_card_text": ("Книгите ти, любимият автор и рекордният месец — като история на цял екран.", "Your books, favourite author and record month — as a full-screen story."),
"year_card_open": ("Виж историята", "Watch the story"),
"year_intro_title": ("твоята година с книгите", "your year in books"),
"year_intro_cd": ("%1$d — твоята година с книгите", "%1$d — your year in books"),
"year_books_label": ("Тази година взе", "This year you borrowed"),
"year_author_label": ("Любим автор", "Favourite author"),
"year_author_cd": ("Любим автор: %1$s — %2$d книги през годината.", "Favourite author: %1$s — %2$d books this year."),
"year_favourite_label": ("Най-харесана", "Your favourite"),
"year_favourite_text": ("%1$d от %2$d розетки в читателския ти дневник", "%1$d out of %2$d rosettes in your reading diary"),
"year_favourite_cd": ("Най-харесана книга: %1$s — %2$d от %3$d розетки в дневника.", "Favourite book: %1$s — %2$d out of %3$d rosettes in your diary."),
"year_section_label": ("Най-четен раздел", "Most-read section"),
"year_month_label": ("Рекорден месец", "Record month"),
"year_streak_label": ("Най-дългата ти поредица", "Your longest streak"),
"year_streak_text": ("Всеки месец — поне по една книга.", "At least one book every month."),
"year_type_label": ("Твоят читателски тип", "Your reader type"),
"year_type_cd": ("Твоят читателски тип: %1$s. %2$s", "Your reader type: %1$s. %2$s"),
"year_type_bookworm": ("Книжен дракон", "Book dragon"),
"year_type_bookworm_text": ("Поглъщаш книга след книга — рафтовете едва смогват.", "You devour book after book — the shelves can barely keep up."),
"year_type_loyal": ("Верен почитател", "Loyal fan"),
"year_type_loyal_text": ("Когато харесаш автор, оставаш му верен.", "When you like an author, you stay loyal."),
"year_type_explorer": ("Изследовател", "Explorer"),
"year_type_explorer_text": ("Обикаляш библиотеката — от раздел на раздел.", "You roam the library, section by section."),
"year_type_steady": ("Маратонец", "Marathon reader"),
"year_type_steady_text": ("Четеш постоянно — месец след месец.", "You read steadily, month after month."),
"year_type_curious": ("Любопитен читател", "Curious reader"),
"year_type_curious_text": ("Избираш книгите си внимателно — всяка е малко откритие.", "You choose your books with care — each one a small discovery."),
"year_outro_title": ("Благодарим ти, че четеш с нас!", "Thank you for reading with us!"),
"year_outro_text": ("Библиотеката на читалището те очаква и през %1$d г.", "The library looks forward to seeing you again in %1$d."),
"year_shevitsa_label": ("Твоята шевица", "Your own embroidery"),
"year_slide_state": ("Слайд %1$d от %2$d", "Slide %1$d of %2$d"),
"year_next": ("Следващ слайд", "Next slide"),
"year_previous": ("Предишен слайд", "Previous slide"),
"year_share_text": ("Моята читателска година %1$d в библиотеката на НЧ „Васил Левски – 1922“ — %2$s", "My %1$d reading year at the “Vasil Levski – 1922” library — %2$s"),
"year_empty": ("През тази година още няма взети книги.", "No books borrowed this year yet."),
"year_offline_text": ("Историята на четенето ти още не е на телефона. Провери връзката и опитай отново.", "Your reading history isn’t on this phone yet. Check your connection and try again."),
"year_error_title": ("Историята не се зареди", "Couldn’t load the story"),
# Споделяне като картинка (карта с QR код) — събитие, книга, новина, слайд от годината.
"share_as_image": ("Сподели като картинка", "Share as an image"),
"share_as_image_desc": ("Карта с QR код — за Instagram, Facebook, Viber…", "A card with a QR code — for Instagram, Facebook, Viber…"),
"share_as_link": ("Сподели връзката", "Share the link"),
"share_as_link_desc": ("Текст с адреса в сайта", "Text with the website address"),
"share_image_busy": ("Създава се картинка…", "Creating the image…"),
"share_image_failed": ("Картинката не можа да се създаде.", "Couldn’t create the image."),
"share_image_memory": ("Телефонът няма достатъчно свободна памет за картинката. Затвори други приложения и опитай отново.", "Not enough free memory for the image. Close other apps and try again."),
"share_card_event": ("Събитие", "Event"),
"share_card_book": ("Книга от библиотеката", "From our library"),
"share_card_news": ("Новина", "News"),
"share_card_scan": ("Сканирай за повече", "Scan for more"),
"share_card_book_cta": ("Търси я в библиотеката на читалището", "Find it at the community centre library"),
"share_card_recommend": ("Препоръка от читател", "A reader recommends"),
"share_card_recommend_by": ("препоръчва читател на %1$s", "recommended by a reader of %1$s"),
"share_card_recommend_cta": ("Търси я в библиотеката на читалището", "Find it at the community centre library"),
"history_range": ("взета %1$s · върната %2$s", "borrowed %1$s · returned %2$s"),
"history_range_open": ("взета %1$s · още не е върната", "borrowed %1$s · not returned yet"),
"scan_action": ("Сканирай баркод", "Scan barcode"),
"scan_title": ("Сканиране", "Scan"),
"scan_intro_title": ("Сканирай баркода на книгата", "Scan the book’s barcode"),
"scan_intro_text": ("Баркодът с ISBN на корицата или етикетът с инвентарния номер. Скенерът на Google Play услугите се отваря над приложението — то получава само разчетения номер.", "The ISBN barcode on the cover or the inventory label. The Google Play services scanner opens on top of the app — the app only receives the number it reads."),
"scan_unavailable_title": ("Скенерът не е достъпен", "The scanner isn’t available"),
"scan_unavailable": ("Скенерът на баркодове идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Въведи номера на ръка или опитай отново след малко.", "The barcode scanner comes with Google Play services — they’re missing here, or the scanner is still downloading. Enter the number manually or try again in a moment."),
"scan_catalog_loading": ("Зареждаме каталога…", "Loading the catalogue…"),
"scan_catalog_unavailable": ("Каталогът не се зареди — няма връзка. Ще опитаме отново, щом се свържеш.", "The catalogue didn’t load — no connection. We’ll try again once you’re online."),
"scan_code_waiting": ("Запазихме %1$s — ще го потърсим, щом каталогът се зареди.", "Saved %1$s — we’ll look it up once the catalogue loads."),
"scan_manual": ("Въведи номера на ръка", "Enter the number manually"),
"scan_manual_text": ("ISBN-ът (10 или 13 цифри под баркода) или инвентарният номер от етикета на библиотеката.", "The ISBN (10 or 13 digits under the barcode) or the inventory number on the library label."),
"scan_manual_label": ("ISBN или инвентарен номер", "ISBN or inventory number"),
"scan_manual_invalid": ("Това не е ISBN или инвентарен номер — провери цифрите.", "That isn’t an ISBN or an inventory number — check the digits."),
"scan_manual_search": ("Търси", "Search"),
"scan_open_book": ("Отвори книгата", "Open book"),
"scan_not_found_title": ("Няма я в библиотеката", "Not in the library"),
"scan_not_found_text": ("Не намерихме книга с %1$s в каталога.", "We couldn’t find a book with %1$s in the catalogue."),
"scan_search_catalog": ("Търси в каталога", "Search the catalogue"),
"scan_code_isbn": ("ISBN %1$s", "ISBN %1$s"),
"scan_code_inv": ("инв. № %1$s", "inv. no. %1$s"),
"subject_membership": ("членството", "your membership"),
"subject_messages": ("съобщенията", "the messages"),
"subject_gallery": ("галерията", "the gallery"),
"subject_contacts": ("контактите", "the contacts"),
"subject_documents": ("документите", "the documents"),
"subject_page": ("страницата", "the page"),
# Езикът, на който реално е интерфейсът (Formatters.isBulgarian) — не се превежда, а показва кой файл е зареден.
"ui_language": ("bg", "en"),
# Разделите по УДК (UdcLabels) — от приложението, не от каталога.
"udc_0": ("Общ отдел", "General works"),
"udc_1": ("Философия. Психология", "Philosophy. Psychology"),
"udc_2": ("Религия", "Religion"),
"udc_3": ("Обществени науки", "Social sciences"),
"udc_5": ("Природни науки", "Natural sciences"),
"udc_6": ("Приложни науки. Техника", "Applied sciences. Technology"),
"udc_7": ("Изкуство. Спорт", "Arts. Sport"),
"udc_8": ("Език. Литература", "Language. Literature"),
"udc_9": ("География. История", "Geography. History"),
"udc_none": ("Без раздел", "No section"),
"book_genre_udc": ("%1$s (УДК %2$s)", "%1$s (UDC %2$s)"),
"na_title": ("Все още не е достъпно", "Not available yet"),
"na_login": ("Онлайн входът още не е включен от библиотеката. Когато бъде включен, функцията ще се появи тук автоматично. За достъп ще ти трябва ПИН, който се издава в библиотеката.", "Online sign-in hasn’t been switched on by the library yet. It will appear here automatically once it is. You will need a PIN issued at the library."),
"na_loans": ("Заетите книги и сроковете ще се показват тук, когато библиотечната система предостави онлайн достъп.", "Borrowed books and due dates will appear here once the library system offers online access."),
"na_membership": ("Данните за членството ще се показват тук, когато библиотечната система предостави онлайн достъп.", "Membership details will appear here once the library system offers online access."),
"na_holds": ("Заявяването на книги онлайн още не се поддържа. Попитай в библиотеката.", "Online holds aren’t supported yet. Please ask at the library."),
"na_renew": ("Онлайн удължаване още не се поддържа. Попитай в библиотеката.", "Online renewals aren’t supported yet. Please ask at the library."),
"na_password_reset": ("Нов ПИН се издава само в библиотеката — обърни се към библиотекаря.", "A new PIN is issued only at the library — please contact the librarian."),
"na_account_deletion": ("Искане за изтриване на данни се подава в библиотеката или по имейл.", "Data deletion requests are made at the library or by email."),
"na_push": ("Сървърни известия още не се поддържат.", "Server notifications aren’t supported yet."),
"status_available": ("Налична", "Available"),
"a11y_open_photo": ("Отвори снимката в цял екран", "Open photo full screen"),
"content_open_file": ("Отвори файла", "Open file"),
"status_on_loan": ("Заета", "On loan"),
"status_not_on_shelf": ("Не е на рафта", "Not on the shelf"),
"status_unavailable": ("Недостъпна", "Unavailable"),
"due_today": ("Срокът е днес", "Due today"),
"membership_active": ("Активно", "Active"),
"membership_expired": ("Изтекло", "Expired"),
"membership_suspended": ("Спряно", "Suspended"),
"membership_unknown": ("Неизвестно", "Unknown"),
"label_calendar": ("Календар", "Calendar"),
"label_library": ("Библиотека", "Library"),
"label_news": ("Новини", "News"),
"label_shelf": ("Витрина", "Showcase"),
"home_search_hint": ("Търси книга, новина…", "Search books, news…"),
"more_group_chitalishte": ("Читалището", "Community centre"),
"more_group_app": ("Приложението", "The app"),
"hub_pane_hint": ("Избери раздел вляво — той ще се отвори тук.", "Pick a section on the left — it opens here."),
"hub_pane_hint_my": ("Избери раздел вляво — картата и книгите ти ще се отворят тук.", "Pick a section on the left — your card and books open here."),
"catalog_pane_hint": ("Избери книга вляво — тя ще се отвори тук.", "Pick a book on the left — it opens here."),
"more_group_pastimes": ("Занимания", "Pastimes"),
"home_upcoming": ("Предстоящи събития", "Upcoming events"),
"home_new_books": ("Нови постъпления", "New arrivals"),
"home_for_you": ("За теб", "For you"),
"home_for_you_personal": ("По твоето четене", "Based on your reading"),
"home_for_you_popular": ("Най-четени и нови", "Popular and new"),
"home_latest_news": ("Още новини", "More news"),
"news_search_hint": ("Търси в новините", "Search news"),
"news_saved": ("Запазени", "Saved"),
"news_empty": ("Няма новини по този критерий.", "No news match this filter."),
"news_no_saved": ("Все още нямаш запазени новини.", "You have no saved news yet."),
"news_unsaved": ("Новината е премахната от запазените.", "Removed from saved news."),
"article_gallery": ("Галерия", "Gallery"),
"photo_n": ("Снимка %1$d", "Photo %1$d"),
"photo_n_of_m": ("Снимка %1$d от %2$d", "Photo %1$d of %2$d"),
"photo_info": ("За снимката", "About this photo"),
"photo_in": ("%1$s – %2$s", "%1$s – %2$s"),
"photo_viewer_pane": ("Снимки: %1$s", "Photos: %1$s"),
"photo_unavailable": ("Снимката липсва", "Photo unavailable"),
"photo_unavailable_named": ("%1$s — снимката липсва", "%1$s — photo unavailable"),
"photo_not_loaded": ("Не се зареди", "Didn’t load"),
"photo_not_loaded_named": ("%1$s — снимката не се зареди", "%1$s — photo didn’t load"),
"photo_missing_on_site": ("Снимката липсва в сайта.", "This photo is missing from the website."),
"photo_load_failed": ("Снимката не се зареди — може да липсва в сайта или да няма връзка.", "The photo didn’t load — it may be missing from the website, or there’s no connection."),
"events_title": ("Събития", "Events"),
"events_empty": ("Няма събития за показване", "No events to show"),
"events_empty_hint": ("Събитията идват от годишния календар в сайта на читалището.", "Events come from the annual calendar on the community centre’s website."),
"events_calendar_view": ("Изглед календар", "Calendar view"),
"events_list_view": ("Изглед списък", "List view"),
"event_no_date": ("Без обявена дата", "Date not announced"),
"event_add_calendar": ("Добави в календара", "Add to calendar"),
"event_opened_calendar": ("Отворено в календара", "Opened in your calendar"),
"event_remind": ("Напомни ми", "Remind me"),
"event_remove_reminder": ("Премахни напомнянето", "Remove reminder"),
"event_source": ("Виж публикацията", "View the post"),
"event_weekdays": ("понеделник,вторник,сряда,четвъртък,петък,събота,неделя", "Monday,Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday"),
"event_countdown_today": ("днес", "today"),
"reminder_set": ("Ще получиш напомняне преди събитието.", "You’ll get a reminder before the event."),
"reminder_removed": ("Напомнянето е премахнато.", "Reminder removed."),
"reminder_past": ("Събитието е минало — не може да се зададе напомняне.", "The event has passed — a reminder can’t be set."),
"calendar_prev": ("Предишен месец", "Previous month"),
"calendar_next": ("Следващ месец", "Next month"),
"calendar_weekdays": ("Пн,Вт,Ср,Чт,Пт,Сб,Нд", "Mo,Tu,We,Th,Fr,Sa,Su"),
"calendar_has_events": ("има събития", "has events"),
"calendar_today": ("днес", "today"),
"calendar_show_day": ("покажи събитията за деня", "show events for this day"),
"calendar_month_empty": ("Няма събития през този месец.", "No events this month."),
"news_events_title": ("Новини и събития", "News and events"),
"news_segment_news": ("Новини", "News"),
"news_segment_calendar": ("Календар", "Calendar"),
"event_open_map": ("покажи мястото на картата", "show the place on the map"),
"ics_subscribe": ("Абонирай се за календара", "Subscribe to the calendar"),
"ics_subscribe_action": ("Абонирай се", "Subscribe"),
"ics_sheet_text": ("Добави събитията на читалището в календара на телефона си. Новите събития ще се появяват там сами.", "Add the community centre’s events to your phone’s calendar. New events will appear there on their own."),
"ics_google_hint": ("Google Календар на Android не може да се абонира направо. Копирай връзката и я добави от calendar.google.com в „Други календари › От URL адрес“ — после календарът се вижда и на телефона.", "Google Calendar on Android can’t subscribe directly. Copy the link and add it at calendar.google.com under “Other calendars › From URL” — the calendar then shows on your phone too."),
"ics_copy_link": ("Копирай връзката", "Copy link"),
"ics_link_label": ("Календар на читалището", "Community centre calendar"),
"catalog_filters": ("Филтри", "Filters"),
"catalog_hint_all": ("Търси навсякъде", "Search everything"),
"catalog_hint_title": ("Търси по заглавие", "Search by title"),
"catalog_hint_author": ("Търси по автор", "Search by author"),
"catalog_hint_isbn": ("Търси по ISBN", "Search by ISBN"),
"catalog_hint_keyword": ("Търси по ключова дума", "Search by keyword"),
"catalog_hint_inventory": ("Търси по инвентарен номер", "Search by inventory number"),
"catalog_no_results": ("Не открихме книги по това търсене.", "No books match this search."),
"catalog_no_results_hint": ("Опитай с друга дума, провери правописа или премахни филтрите.", "Try another word, check the spelling or remove the filters."),
"catalog_data_as_of": ("данни от InvLib към %1$s", "InvLib data as of %1$s"),
"catalog_searching": ("Търсим…", "Searching…"),
"field_all": ("Всичко", "Everything"),
"field_title": ("Заглавие", "Title"),
"field_author": ("Автор", "Author"),
"field_isbn": ("ISBN", "ISBN"),
"field_keyword": ("Ключова дума", "Keyword"),
"field_inventory": ("Инв. номер", "Inventory no."),
"sort_relevance": ("Най-подходящи", "Best match"),
"sort_title": ("Заглавие (А–Я)", "Title (A–Z)"),
"sort_author": ("Автор (А–Я)", "Author (A–Z)"),
"sort_year_desc": ("Година (нови първо)", "Year (newest first)"),
"sort_year_asc": ("Година (стари първо)", "Year (oldest first)"),
"sort_newest": ("Нови постъпления", "Recently added"),
"filter_all": ("Всички", "All"),
"filter_only_available": ("Само налични", "Available only"),
"filter_doc_type": ("Вид документ", "Document type"),
"filter_genre": ("Раздел (жанр)", "Section (genre)"),
"filter_department": ("Отдел", "Department"),
"filter_language": ("Език", "Language"),
"filter_year": ("Година на издаване", "Publication year"),
"book_status_as_of": ("Наличност към %1$s", "Availability as of %1$s"),
"book_hold": ("Заяви книгата", "Place a hold"),
"book_held": ("Заявена", "Hold placed"),
"book_held_note": ("Заявена на %1$s. Библиотеката ще отдели книгата за теб.", "Hold placed on %1$s. The library will set the book aside for you."),
"book_description": ("Описание", "Description"),
"book_details": ("Библиографски данни", "Bibliographic details"),
"book_other_authors": ("Други автори", "Other authors"),
"book_publisher": ("Издателство", "Publisher"),
"book_year": ("Година", "Year"),
"book_isbn": ("ISBN", "ISBN"),
"book_language": ("Език", "Language"),
"book_doc_type": ("Вид", "Type"),
"book_genre": ("Раздел", "Section"),
"book_keywords": ("Ключови думи", "Keywords"),
"book_call_number": ("Сигнатура", "Call number"),
"book_inventory": ("Инвентарен номер", "Inventory number"),
"book_department": ("Отдел", "Department"),
"book_library": ("Библиотека", "Library"),
"book_availability_note": ("Наличността идва от публичния каталог на библиотеката (InvLib) и се обновява, когато библиотекарят запише промени. „Не е на рафта“ означава, че книгата е заета или временно недостъпна.", "Availability comes from the library’s public catalogue (InvLib) and updates when the librarian saves changes. “Not on the shelf” means the item is on loan or temporarily unavailable."),
"book_same_author": ("От същия автор", "By the same author"),
"share_book_footer": ("В електронния каталог: %1$s", "In the online catalogue: %1$s"),
"book_ask_library": ("Попитай библиотеката", "Ask the library"),
"book_ask_text": ("Книгата сега не е на рафта. Обади се или пиши на библиотеката, за да разбереш кога ще е налична.", "This book isn’t on the shelf right now. Call or email the library to find out when it will be available."),
"book_ask_subject": ("Книга: %1$s", "Book: %1$s"),
"book_ask_body": ("Здравейте,\n\nИскам да попитам за книгата:\n\nЗаглавие: %1$s\nАвтор: %2$s\nСигнатура: %3$s\nИнвентарен номер: %4$s\n\n", "Hello,\n\nI’d like to ask about this book:\n\nTitle: %1$s\nAuthor: %2$s\nCall number: %3$s\nInventory number: %4$s\n\n"),
"book_search_author": ("Търси книги от автора", "Find books by this author"),
"action_copy": ("Копирай", "Copy"),
"copied": ("Копирано: %1$s", "Copied: %1$s"),
"hold_ok": ("Заявката е изпратена. Библиотеката ще отдели книгата за теб.", "Hold placed. The library will set the book aside for you."),
"hold_error_title": ("Заявката не е изпратена", "Hold not placed"),
"hold_login_needed": ("За да заявиш книга, влез в профила си.", "Sign in to place a hold."),
"my_card": ("Читателска карта", "Library card"),
"my_books": ("Моите книги", "My books"),
"want_title": ("Искам да прочета", "Want to read"),
"want_added": ("Добавена в „Искам да прочета“", "Added to “Want to read”"),
"want_removed": ("„%1$s“ е премахната от списъка", "“%1$s” removed from your list"),
"want_undo": ("Отмени", "Undo"),
"want_remove": ("Премахни от списъка", "Remove from list"),
"want_more": ("Още действия", "More actions"),
"want_notify": ("Кажи ми, когато е на рафта", "Notify me when it’s on the shelf"),
"want_notify_on": ("Ще ти кажем, когато е на рафта", "We’ll notify you when it’s on the shelf"),
"want_notify_stop": ("Не ми казвай", "Stop notifying me"),
"want_notify_set": ("Ще получиш известие, когато книгата е на рафта.", "You’ll get a notification when the book is on the shelf."),
"want_notify_unset": ("Няма да получаваш известие за тази книга.", "You won’t be notified about this book."),
"want_notify_blocked": ("Известията са изключени — няма как да ти кажем, когато книгата е на рафта.", "Notifications are off — we can’t tell you when the book is on the shelf."),
"want_library_off": ("Известията „Отново на рафта“ са изключени в приложението.", "“Back on the shelf” notifications are turned off in the app."),
"want_library_turn_on": ("Включи", "Turn on"),
"want_missing": ("Няма я в каталога", "Not in the catalogue"),
"want_empty": ("Списъкът е празен", "Your list is empty"),
"want_empty_hint": ("Отбележи книга с „Искам да прочета“ на страницата ѝ в каталога — тук ще виждаш дали е на рафта.", "Mark a book with “Want to read” on its catalogue page — here you’ll see whether it’s on the shelf."),
"want_clear": ("Изчисти списъка", "Clear list"),
"want_clear_confirm": ("Всички книги от „Искам да прочета“ ще бъдат премахнати от този телефон.", "All books in “Want to read” will be removed from this phone."),
"want_cleared": ("Списъкът е изчистен.", "List cleared."),
"want_hint_swipe": ("Плъзни книга настрани, за да я премахнеш.", "Swipe a book sideways to remove it."),
"notif_want_available": ("„%1$s“ вече е на рафта", "“%1$s” is now on the shelf"),
"notif_want_available_text": ("От списъка ти „Искам да прочета“ · по последния каталог на библиотеката", "From your “Want to read” list · according to the library’s latest catalogue"),
"notif_public_want": ("Книга от списъка ти е на рафта", "A book from your list is on the shelf"),
"my_membership": ("Членство в библиотеката", "Library membership"),
"my_membership_desc": ("Статус и валидност", "Status and validity"),
"my_profile": ("Моят профил", "My profile"),
"my_profile_desc": ("Читателски данни", "Reader details"),
"my_notifications": ("Известия", "Notifications"),
"my_notifications_desc": ("Кои да получаваш: срокове, събития, новини", "Choose which: due dates, events, news"),
# Вълна 23 (plain): примерната карта за читател без вход („Моето“ и входът)
"guest_card_hint": ("Така ще изглежда картата ти", "This is how your card will look"),
"reader_number": ("Читателски № %1$s", "Reader no. %1$s"),
"logout_title": ("Изход от профила?", "Sign out?"),
"logout_text": ("Сесията и всички запазени на телефона читателски данни ще бъдат изтрити.", "Your session and all reader data stored on this phone will be deleted."),
# Изходът при оценки/бележки в читателския дневник: отметка (сложена по подразбиране) и бележка, ако е махната.
"logout_delete_diary": ("Изтрий и бележките от читателския дневник", "Also delete the notes in the reading diary"),
"logout_diary_kept_note": ("Оценките и бележките остават само на този телефон и се показват пак, когато влезеш отново.", "Your ratings and notes stay on this phone only and come back when you sign in again."),
"login_title": ("Вход", "Sign in"),
"login_heading": ("Вход за читатели", "Reader sign-in"),
"login_card": ("Читателски номер", "Reader number"),
"login_password": ("ПИН (от библиотеката)", "PIN (from the library)"),
"login_show_password": ("Покажи ПИН-а", "Show PIN"),
"login_hide_password": ("Скрий ПИН-а", "Hide PIN"),
"login_remember": ("Запомни ме на това устройство", "Keep me signed in on this device"),
"login_forgot": ("Забравен ПИН?", "Forgot your PIN?"),
"login_reset_sent": ("Ако номерът е регистриран, ще получиш инструкции.", "If the number is registered, you’ll receive instructions."),
"login_wrong": ("Грешен читателски номер или ПИН.", "Wrong reader number or PIN."),
"login_caps_failed": ("Няма връзка със сървъра на библиотеката, затова не можем да проверим дали онлайн входът е включен. Провери интернет връзката и опитай отново.", "We can’t reach the library’s server, so we can’t check whether online sign-in is available. Check your internet connection and try again."),
"login_caps_failed_short": ("Не можем да проверим дали онлайн входът е включен.", "We can’t check whether online sign-in is available."),
"login_privacy_note": ("ПИН-ът не се съхранява на телефона. Сесията се пази шифрована с ключ от Android Keystore.", "Your PIN is never stored on the phone. The session is kept encrypted with an Android Keystore key."),
"login_demo_hint": ("Демо вход: DEMO-0001 / demo", "Demo sign-in: DEMO-0001 / demo"),
"card_add_manual": ("Добави читателска карта", "Add library card"),
"card_add_title": ("Дигитална карта", "Digital card"),
"card_add_text": ("Въведи номера от своята читателска карта. Приложението ще покаже баркод в същия формат (Code 39), в който библиотеката печата картите.", "Enter the number from your library card. The app shows a barcode in the same format (Code 39) the library prints on cards."),
"card_number_label": ("Номер на картата", "Card number"),
"card_number_hint": ("Главни латински букви, цифри и „-“", "Capital Latin letters, digits and “-”"),
"card_number_invalid": ("Номерът съдържа неразрешени знаци.", "The number contains invalid characters."),
"card_name_label": ("Име (по желание)", "Name (optional)"),
"card_show": ("Покажи картата", "Show card"),
"card_self_note": ("Номерът е въведен от теб и не е проверен от библиотеката. Пази се шифрован само на този телефон.", "You entered this number; it hasn’t been verified by the library. It is stored encrypted on this phone only."),
"card_usage_note": ("Покажи картата на библиотекаря; баркодът може да се сканира от четеца на гишето.", "Show the card to the librarian; the barcode can be scanned at the desk."),
"card_remove_title": ("Да премахнем ли картата от телефона?", "Remove the card from this phone?"),
"card_login_instead": ("Вход с читателски данни", "Sign in as a reader"),
"card_library_line": ("ЧИТАТЕЛСКА КАРТА", "LIBRARY CARD"),
"card_barcode_desc": ("Баркод на карта %1$s", "Barcode for card %1$s"),
"card_qr_desc": ("QR код на картата", "Card QR code"),
"card_flip": ("Обърни картата", "Flip the card"),
"card_band_cd": ("Твоята шевица за %1$d", "Your own embroidery for %1$d"),
"card_flip_hint": ("Докосни картата, за да видиш номера едро", "Tap the card to see the number in large print"),
"card_tile_add": ("Добави в бързите настройки", "Add to Quick Settings"),
"card_tile_dismiss": ("Не предлагай отново", "Don’t suggest again"),
"tile_card_label": ("Читателска карта", "Library card"),
"tile_card_subtitle": ("Покажи на гишето", "Show at the desk"),
"tile_card_subtitle_add": ("Добави картата", "Add your card"),
"widget_label": ("Читалище Яворец", "Chitalishte Yavorets"),
"widget_label_short": ("Читалище", "Chitalishte"),
"widget_description": ("Срокове за връщане, следващо събитие и бързо сканиране", "Due dates, the next event and a quick scan"),
"widget_next_event": ("Следващо събитие", "Next event"),
"widget_upcoming_events": ("Предстоящи събития", "Upcoming events"),
"widget_no_events": ("Няма предстоящи събития", "No upcoming events"),
"widget_next_due": ("Следващ срок", "Next due"),
"widget_due_today": ("днес", "today"),
"widget_due_tomorrow": ("утре", "tomorrow"),
"widget_no_due_date": ("без срок", "no due date"),
"widget_preview_due": ("след 3 дни", "in 3 days"),
"widget_preview_books": ("2 книги за връщане", "2 books to return"),
"widget_preview_date": ("15.10", "15 Oct"),
"widget_preview_event": ("Литературна вечер", "Literary evening"),
"widget_preview_event_date": ("18 октомври, 18:00", "18 October, 18:00"),
"widget_book_label": ("Книга на деня", "Book of the day"),
"widget_book_description": ("Всеки ден друга книга от каталога на читалището — с корицата, заглавието и автора", "A different book from the library catalogue every day, with its cover, title and author"),
"widget_book_empty": ("Отвори каталога в приложението, за да се зареди книга на деня", "Open the catalogue in the app to load today’s book"),
"widget_book_preview_title": ("Под игото", "Under the Yoke"),
"widget_book_preview_author": ("Иван Вазов", "Ivan Vazov"),
"widget_sign_in_hint": ("Влез с читателската си карта — тук ще виждаш сроковете на книгите си.", "Sign in with your library card to see your due dates here."),
"widget_closed_opens_today": ("Затворено · днес %1$s", "Closed · today %1$s"),
"widget_closing_at": ("Затваря в %1$s", "Closes at %1$s"),
"widget_closed_opens_tomorrow": ("Затворено · утре %1$s", "Closed · tomorrow %1$s"),
"widget_closed_opens_on": ("Затворено · %1$s %2$s", "Closed · %1$s %2$s"),
"widget_days_short": ("пон.,вт.,ср.,чет.,пет.,съб.,нед.", "Mon,Tue,Wed,Thu,Fri,Sat,Sun"),
"shortcut_catalog": ("Каталог", "Catalogue"),
"shortcut_card": ("Читателска карта", "Library card"),
"shortcut_scan": ("Сканирай", "Scan"),
"shortcut_catalog_long": ("Търсене в каталога", "Search the catalogue"),
"shortcut_card_long": ("Моята читателска карта", "My library card"),
"shortcut_scan_long": ("Сканирай баркод на книга", "Scan a book barcode"),
"loans_empty": ("Нямаш заети книги", "You have no borrowed books"),
"loans_empty_hint": ("Разгледай каталога — може би нещо ще те заинтригува.", "Browse the catalogue — something might catch your eye."),
"loan_borrowed": ("Взета на %1$s", "Borrowed on %1$s"),
"loan_due": ("Връщане: %1$s", "Due: %1$s"),
"loan_renew": ("Удължи срока", "Renew"),
"loan_stale_note": ("Последно синхронизирани данни — може да не са актуални.", "Last synced data — may be out of date."),
"loan_cannot_renew": ("Не може да се удължи онлайн — попитай в библиотеката", "Can’t be renewed online — please ask at the library"),
"loan_due_overdue": ("Срокът изтече на %1$s", "Was due on %1$s"),
"loan_renewing": ("Изпраща се заявка за удължаване", "Sending the renewal request"),
"loan_open_book": ("Отвори книгата в каталога", "Open the book in the catalogue"),
"stamp_seal_top": ("ВЪРНАТА", "RETURNED"),
"stamp_seal_bottom": ("Благодарим", "Thank you"),
"stamp_a11y": ("Върната: %1$s", "Returned: %1$s"),
"stamp_returned_on": ("Върната на %1$s", "Returned on %1$s"),
"home_loans_label_next": ("Следващ срок", "Next due"),
"home_loans_label_overdue": ("Просрочено", "Overdue"),
"home_loans_return_by": ("Върни до %1$s: %2$s", "Return by %1$s: %2$s"),
"home_loans_open": ("Отвори „Моите книги“", "Open “My books”"),
"wait_about": ("около %1$s", "about %1$s"),
"error_rate_limited_wait": ("Твърде много опити. Опитай отново след %1$s.", "Too many attempts. Try again in %1$s."),
"login_locked_countdown": ("Опитай отново след %1$s.", "Try again in %1$s."),
"login_locked_status": ("Твърде много грешни опити — входът е временно блокиран.", "Too many wrong attempts — sign-in is temporarily blocked."),
"login_forgot_title": ("Забравен ПИН", "Forgot your PIN"),
"login_forgot_subject_card": ("Забравен ПИН — читателска карта %1$s", "Forgotten PIN — library card %1$s"),
"login_forgot_no_contacts": ("Телефона и имейла на библиотеката ще намериш в „Още › Контакти“.", "You’ll find the library’s phone and email under “More › Contacts”."),
"book_status_now": ("Наличност в момента", "Availability right now"),
"renew_ok": ("Удължено до %1$s.", "Renewed until %1$s."),
"renew_leaf_cd": ("Нов срок: %1$s (беше %2$s)", "New due date: %1$s (was %2$s)"),
"membership_number": ("Членски номер", "Member number"),
"membership_since": ("Член от", "Member since"),
"membership_valid_until": ("Валидно до", "Valid until"),
"profile_photo": ("Профилна снимка", "Profile photo"),
"profile_reader_number": ("Читателски номер", "Reader number"),
"profile_category": ("Категория", "Category"),
"profile_email": ("Имейл", "Email"),
"profile_registered": ("Дата на регистрация", "Registration date"),
"profile_edit_note": ("Личните данни се поддържат от библиотеката. За промяна се обърни към библиотекаря.", "Personal details are managed by the library. Please ask the librarian to change them."),
"profile_delete_request": ("Искане за изтриване на данните", "Request data deletion"),
"profile_delete_text": ("Библиотеката ще получи искане да изтрие читателските ти данни съгласно ОРЗД. Заетите книги трябва да бъдат върнати.", "The library will receive a request to delete your reader data under the GDPR. Borrowed items must be returned first."),
"account_delete_web": ("Изтриване на профила и данните", "Delete account and data"),
"account_delete_web_desc": ("Искане за изтриване на читателския профил и свързаните с него данни (chyavorec.org)", "Request deletion of your reader account and its data (chyavorec.org)"),
"profile_delete_sent": ("Искането е изпратено.", "Request sent."),
"activities_title": ("Дейности", "Activities"),
"activities_intro": ("Дейностите, групите, проектите и историята на читалището — съдържанието идва директно от сайта chyavorec.org.", "The community centre’s activities, groups, projects and history — content comes straight from chyavorec.org."),
"activities_empty": ("Няма открити страници.", "No pages found."),
"page_empty": ("Страницата няма съдържание за показване.", "This page has no content to show."),
"page_source": ("Източник: %1$s", "Source: %1$s"),
"gallery_title": ("Галерия", "Gallery"),
"gallery_empty": ("Няма снимки за показване.", "No photos to show."),
"contacts_title": ("Контакти", "Contacts"),
"contacts_call": ("Обади се", "Call"),
"contacts_email": ("Изпрати имейл", "Send email"),
"contacts_map": ("Карта", "Map"),
"contacts_site": ("Отвори сайта", "Open website"),
"contacts_site_short": ("Сайт", "Website"),
"contacts_call_cd": ("Обади се на читалището", "Call the community centre"),
"contacts_call_person_cd": ("Обади се на %1$s: %2$s", "Call %1$s: %2$s"),
"contacts_email_cd": ("Изпрати имейл на читалището", "Email the community centre"),
"contacts_map_cd": ("Покажи читалището на картата", "Show the community centre on the map"),
"contacts_site_cd": ("Отвори сайта на читалището", "Open the community centre’s website"),
"contacts_address": ("Адрес", "Address"),
"contacts_see_site": ("Виж страницата „Контакти“ в сайта", "See the Contacts page on the website"),
"contacts_phone": ("Телефон", "Phone"),
"contacts_email_label": ("Имейл", "Email"),
"contacts_hours": ("Работно време", "Opening hours"),
# Вълна 25 „hours“: „Отворено сега“ (OpenNowBadge) — по работното време от сайта или вграденото.
"open_now_until": ("Отворено до %1$s", "Open until %1$s"),
"open_now_closing_soon": ("Затваря скоро — до %1$s", "Closing soon — until %1$s"),
"open_now_opens_today": ("Затворено · отваря днес в %1$s", "Closed · opens today at %1$s"),
"open_now_opens_tomorrow": ("Затворено · отваря утре в %1$s", "Closed · opens tomorrow at %1$s"),
"open_now_opens_on": ("Затворено · отваря %1$s в %2$s", "Closed · opens %1$s at %2$s"),
# Дните с предлога (понеделник…неделя), разделени със запетая — като event_weekdays.
"open_days_on": ("в понеделник,във вторник,в сряда,в четвъртък,в петък,в събота,в неделя", "on Monday,on Tuesday,on Wednesday,on Thursday,on Friday,on Saturday,on Sunday"),
"contacts_hours_unknown": ("Не е обявено в сайта", "Not listed on the website"),
# Вълна 26 „texts“: почивен ден в работното време, показано от разчетените часове (английски интерфейс).
"contacts_hours_closed": ("почивен ден", "closed"),
# Връзката към страницата в сайта под политиката/условията — на английски без българското ѝ заглавие.
"legal_site_page": ("Виж и страницата в сайта", "See also the page on the website (in Bulgarian)"),
"contacts_web": ("В интернет", "Online"),
"contacts_fallback_hours": ("Понеделник – четвъртък: 08:00 – 16:30\nПетък: 08:00 – 16:00\nСъбота и неделя: почивни дни", "Monday – Thursday: 08:00 – 16:30\nFriday: 08:00 – 16:00\nSaturday and Sunday: closed"),
"contacts_fallback_note": ("Контактите от сайта не се заредиха — показваме основните данни, вградени в приложението. Може да не са актуални.", "Contacts couldn’t be loaded from the website — showing the basic details built into the app. They may be out of date."),
"contacts_source": ("Данни от chyavorec.org", "Data from chyavorec.org"),
"more_events_desc": ("Календар на читалището", "Community centre calendar"),
"more_activities_desc": ("Групи, клубове, проекти", "Groups, clubs, projects"),
"more_about_desc": ("История и мисия", "History and mission"),
"more_digital_desc": ("Услуги, обучения, работно време", "Services, training, hours"),
"more_gallery_desc": ("Снимки от сайта", "Photos from the website"),
"more_contacts_desc": ("Адрес, телефон, местоположение", "Address, phone, location"),
"search_hint": ("Книги, автори, новини, събития…", "Books, authors, news, events…"),
"search_books": ("Книги", "Books"),
"search_authors": ("Автори", "Authors"),
"search_pages": ("Страници", "Pages"),
"search_show_all": ("Покажи всички (%1$d)", "Show all (%1$d)"),
"search_recent": ("Скорошни търсения", "Recent searches"),
"search_recent_cleared": ("Скорошните търсения са изчистени.", "Recent searches cleared."),
"search_start": ("Какво търсиш?", "What are you looking for?"),
"search_start_hint": ("Търсенето обхваща каталога, новините, събитията и страниците на читалището.", "Search covers the catalogue, news, events and the community centre’s pages."),
"search_no_results": ("Нищо не открихме", "No results"),
"search_no_results_hint": ("Опитай с друга дума или по-кратко търсене.", "Try another word or a shorter search."),
# Вълна 27 „search“: бърз отговор от сайта над резултатите — отговорите са само на български.
"search_quick_answer": ("Бърз отговор", "Quick answer · in Bulgarian"),
"search_quick_answer_source": ("Източник: %1$s", "Source: %1$s"),
"settings_title": ("Настройки", "Settings"),
"settings_appearance": ("Изглед", "Appearance"),
"settings_theme": ("Тема", "Theme"),
"settings_dynamic": ("Цветове от тапета", "Colours from wallpaper"),
"settings_dynamic_desc": ("Цветовете на телефона, взети от тапета, вместо тези на читалището — и в уиджета", "Your phone’s wallpaper colours instead of the community centre’s — in the widget too"),
"settings_widgets": ("Уиджети", "Widgets"),
"settings_widget_add": ("Добави уиджета „Читалище Яворец“", "Add the “Chitalishte Yavorets” widget"),
"settings_widget_add_desc": ("Срокове за връщане, следващо събитие и бързо сканиране на началния екран", "Due dates, the next event and a quick scan on your home screen"),
"settings_widget_book_add": ("Добави „Книга на деня“", "Add “Book of the day”"),
"settings_widget_book_add_desc": ("Всеки ден друга книга от каталога на началния екран", "A different catalogue book on your home screen every day"),
"settings_widget_pin_failed": ("Началният екран не позволява добавяне оттук — добави уиджета с дълго натискане върху празно място.", "Your home screen can’t add it from here — long-press an empty spot to add the widget."),
"settings_language": ("Език", "Language"),
"settings_notifications": ("Известия", "Notifications"),
"settings_notifications_desc": ("Заемания, събития, съобщения и новини — кои да получаваш", "Loans, events, messages and news — which ones you get"),
"settings_notifications_choose": ("Избери известията", "Choose notifications"),
"settings_text_size": ("Размер на текста", "Text size"),
"settings_text_size_note": ("Умножава размера на шрифта от настройките на телефона. В статиите бутонът „Аа“ го променя допълнително.", "Multiplies the font size set on your phone. In articles, the “Aa” button adjusts it further."),
"text_size_small": ("Малък", "Small"),
"text_size_standard": ("Стандартен", "Standard"),
"text_size_large": ("Голям", "Large"),
"text_size_xlarge": ("Много голям", "Extra large"),
"settings_data": ("Данни", "Data"),
"settings_clear_cache": ("Изчисти временните данни", "Clear temporary data"),
"settings_covers_online": ("Корици от интернет", "Covers from the internet"),
"settings_covers_online_desc": ("Корици по ISBN от covers.openlibrary.org и сканираните корици от каталога (сървърите виждат IP адреса). В личните екрани — никога", "Covers by ISBN from covers.openlibrary.org and scanned covers from the catalogue (the servers see your IP address). Never on personal screens"),
"settings_covers_wifi_only": ("Корици само по Wi-Fi", "Covers on Wi-Fi only"),
"settings_covers_wifi_only_desc": ("По мобилни данни — само вече заредените корици, без нови заявки", "On mobile data, only covers already loaded — no new downloads"),
"settings_seasonal": ("Сезонни украси", "Seasonal decorations"),
"settings_seasonal_desc": ("Празници, сезони и обичаи: поздрави, орнаменти, сняг и листа", "Holidays, seasons and traditions: greetings, ornaments, snow and leaves"),
"settings_shake_surprise": ("Разклащане за „Изненадай ме“", "Shake for “Surprise me”"),
"settings_shake_surprise_desc": ("Разклати телефона в каталога за случайна налична книга. Докато TalkBack е включен, не действа.", "Shake the phone in the catalogue for a random available book. Does nothing while TalkBack is on."),
"occ_spring_title": ("Честита пролет!", "Happy spring!"),
"occ_spring_text": ("Днес е пролетното равноденствие — денят и нощта са равни.", "Today is the spring equinox — day and night are equal."),
"occ_summer_title": ("Лятно слънцестоене", "Summer solstice"),
"occ_summer_text": ("Най-дългият ден в годината.", "The longest day of the year."),
"occ_autumn_title": ("Есенно равноденствие", "Autumn equinox"),
"occ_autumn_text": ("Започва астрономическата есен — време за книга и топъл чай.", "Astronomical autumn begins — time for a good book and a warm cup of tea."),
"occ_winter_title": ("Зимно слънцестоене", "Winter solstice"),
"occ_winter_text": ("Най-дългата нощ в годината. От утре денят расте.", "The longest night of the year. From tomorrow the days grow longer."),
"occ_new_year_title": ("Честита Нова година!", "Happy New Year!"),
"occ_new_year_text": ("Сурва, сурва година, весела година! Здраве и много хубави книги.", "Surva, surva godina — a merry year! Wishing you health and many good books."),
"occ_liberation_title": ("3 март – Ден на Освобождението", "3 March – Liberation Day"),
"occ_liberation_text": ("Национален празник на България. Честит празник!", "Bulgaria’s national holiday. Happy holiday!"),
"occ_labour_title": ("1 май – Ден на труда", "1 May – Labour Day"),
"occ_labour_text": ("Честит празник на всички, които работят!", "Happy holiday to all working people!"),
"occ_gergyovden_title": ("Честит Гергьовден!", "Happy St George’s Day!"),
"occ_gergyovden_text": ("Ден на храбростта и празник на Българската армия.", "Day of Bravery and of the Bulgarian Army."),
"occ_may24_title": ("24 май – Ден на светите Кирил и Методий", "24 May – Saints Cyril and Methodius Day"),
"occ_may24_text": ("Ден на българската азбука, просвета и култура и на славянската книжовност. Честит празник!", "Day of the Bulgarian alphabet, education and culture, and of Slavonic literature. Happy holiday!"),
"occ_unification_title": ("6 септември – Ден на Съединението", "6 September – Unification Day"),
"occ_unification_text": ("През 1885 г. Княжество България и Източна Румелия се обединяват. Честит празник!", "In 1885 the Principality of Bulgaria and Eastern Rumelia were united. Happy holiday!"),
"occ_independence_title": ("22 септември – Ден на Независимостта", "22 September – Independence Day"),
"occ_independence_text": ("През 1908 г. България е обявена за независима държава. Честит празник!", "In 1908 Bulgaria was proclaimed an independent state. Happy holiday!"),
"occ_good_friday_title": ("Разпети петък", "Good Friday"),
"occ_good_friday_text": ("Ден на тишина и помен.", "A day of silence and remembrance."),
"occ_easter_title": ("Христос воскресе!", "Christ is risen!"),
"occ_easter_text": ("Воистина воскресе! Честит Великден на всички!", "Truly He is risen! Happy Easter to everyone!"),
"occ_christmas_eve_title": ("Бъдни вечер", "Christmas Eve"),
"occ_christmas_eve_text": ("Нека трапезата е богата, а домът — топъл. Весели празници!", "May your table be rich and your home warm. Happy holidays!"),
"occ_christmas_title": ("Честито Рождество Христово!", "Merry Christmas!"),
"occ_christmas_text": ("Весела Коледа на всички от читалището!", "Merry Christmas to everyone from the community centre!"),
"occ_levski_memorial_title": ("Поклон пред Апостола", "In memory of the Apostle"),
"occ_levski_memorial_text": ("Днес почитаме паметта на Васил Левски, чието име носи нашето читалище.", "Today we honour the memory of Vasil Levski, whose name our community centre bears."),
"occ_levski_birth_title": ("Роден е Васил Левски", "Vasil Levski’s birthday"),
"occ_levski_birth_text": ("На 18 юли 1837 г. в Карлово е роден Апостолът на свободата — патронът на нашето читалище.", "The Apostle of Freedom, patron of our community centre, was born in Karlovo on 18 July 1837."),
"occ_botev_title": ("Ден на Ботев", "Botev Day"),
"occ_botev_text": ("Ден на Христо Ботев и на загиналите за свободата и независимостта на България. В 12 ч. — минута мълчание.", "Day of Hristo Botev and of those who died for Bulgaria’s freedom and independence. A minute of silence at noon."),
"occ_enlighteners_title": ("Ден на народните будители", "National Enlighteners’ Day"),
"occ_enlighteners_text": ("Почит към будителите — и към всички, които и днес пазят читалището живо. Честит празник!", "Honouring the enlighteners — and everyone who keeps our community centre alive today. Happy holiday!"),
"occ_children_book_title": ("Ден на детската книга", "International Children’s Book Day"),
"occ_children_book_text": ("Рожденият ден на Андерсен. Разгледай детските книги в библиотеката.", "Hans Christian Andersen’s birthday. Browse the children’s books in our library."),
"occ_book_day_title": ("Световен ден на книгата", "World Book Day"),
"occ_book_day_text": ("Отбележи го с нова книга — виж най-новите в библиотеката.", "Celebrate with a new book — see the latest additions to our library."),
"occ_children_day_title": ("Честит Ден на детето!", "Happy Children’s Day!"),
"occ_children_day_text": ("Усмивки, игри и книжки за всички деца!", "Smiles, games and books for all children!"),
"occ_jordan_title": ("Честит Йордановден!", "Happy Epiphany!"),
"occ_jordan_text": ("Богоявление. Честит празник!", "Theophany. Happy holiday!"),
"occ_babinden_title": ("Честит Бабинден!", "Happy Babinden!"),
"occ_babinden_text": ("Празник на бабите и на родилната помощ.", "The day of grandmothers and midwives."),
"occ_trifon_title": ("Трифон Зарезан", "Trifon Zarezan"),
"occ_trifon_text": ("Празник на лозаря — наздраве за богата реколта!", "The winegrowers’ feast — cheers to a rich harvest!"),
"occ_baba_marta_title": ("Честита Баба Марта!", "Happy Baba Marta!"),
"occ_baba_marta_text": ("Първа пролет! Закичи се с мартеница за здраве и късмет.", "The first day of spring! Wear a martenitsa for health and luck."),
"occ_lazarovden_title": ("Лазаровден", "Lazarovden"),
"occ_lazarovden_text": ("Лазарките пеят за здраве и плодородие.", "The lazarki girls sing for health and fertility."),
"occ_tsvetnitsa_title": ("Честита Цветница!", "Happy Palm Sunday!"),
"occ_tsvetnitsa_text": ("Върбови клонки за здраве — седмица преди Великден.", "Willow twigs for health — one week before Easter."),
"occ_forgiveness_title": ("Сирни заговезни", "Forgiveness Sunday"),
"occ_forgiveness_text": ("Прошка! — Простено да ти е. Утре започва Великият пост.", "Forgive me! — You are forgiven. Great Lent begins tomorrow."),
"occ_ascension_title": ("Спасовден", "Ascension Day"),
"occ_ascension_text": ("Възнесение Господне. Честит празник!", "The Ascension of the Lord. Happy holiday!"),
"occ_enyovden_title": ("Честит Еньовден!", "Happy Enyovden!"),
"occ_enyovden_text": ("Днес билките са най-лековити, а утринната роса носи здраве.", "Midsummer: herbs are most healing today and the morning dew brings health."),
"occ_ilinden_title": ("Илинден", "Ilinden"),
"occ_ilinden_text": ("Денят на свети Илия и годишнина от Илинденско-Преображенското въстание.", "St Elijah’s Day and the anniversary of the Ilinden–Preobrazhenie Uprising."),
"occ_assumption_title": ("Голяма Богородица", "Dormition of the Mother of God"),
"occ_assumption_text": ("Успение на Пресвета Богородица. Честит празник!", "The Dormition of the Most Holy Mother of God. Happy holiday!"),
"occ_dimitrovden_title": ("Честит Димитровден!", "Happy St Demetrius’ Day!"),
"occ_dimitrovden_text": ("Денят на свети Димитър — краят на стопанската година.", "St Demetrius’ Day — the end of the farming year."),
"occ_nikulden_title": ("Честит Никулден!", "Happy St Nicholas’ Day!"),
"occ_nikulden_text": ("Ден на рибарите и моряците.", "The day of fishermen and sailors."),
"occ_ignazhden_title": ("Игнажден", "Ignazhden"),
"occ_ignazhden_text": ("Започват коледните празници. Нека първият гост донесе късмет!", "The Christmas season begins. May your first guest bring luck!"),
"occ_dismiss": ("Скрий поздрава", "Hide greeting"),
"occ_open_books": ("Към книгите", "See the books"),
"catalog_view_shelf": ("Полица", "Shelf"),
# „Изненадай ме“ — случайна книга на рафта по вкуса на читателя (каталогът, бутон или разклащане).
"surprise_action": ("Изненадай ме", "Surprise me"),
"surprise_label": ("Предложение", "Suggestion"),
"surprise_announce": ("Предложение: %1$s — %2$s", "Suggestion: %1$s — %2$s"),
"surprise_shuffling": ("Избираме книга…", "Picking a book…"),
"surprise_empty": ("Няма налична книга за предложение", "No book on the shelf to suggest"),
"surprise_again": ("Още една", "Another one"),
"surprise_open": ("Към книгата", "Open the book"),
"shelf_copy_of": ("%1$s, екземпляр %2$d от %3$d", "%1$s, copy %2$d of %3$d"),
"reader_mode": ("Режим за четене", "Reading mode"),
"reader_font_size": ("Размер на шрифта", "Font size"),
"reader_mode_glyph": ("Аа", "Aa"),
"reader_size_s": ("Малък шрифт", "Small text"),
"reader_size_m": ("Нормален шрифт", "Normal text"),
"reader_size_l": ("Голям шрифт", "Large text"),
"reader_size_xl": ("Много голям шрифт", "Extra large text"),
"reader_width": ("Ширина на текста", "Text width"),
"reader_width_normal": ("Нормална", "Normal"),
"reader_width_narrow": ("Тясна", "Narrow"),
"settings_clear_cache_desc": ("Новините, събитията, каталогът, кориците и снимките, запазени за четене без интернет, и изтеглените документи. Изтеглят се наново при нужда", "News, events, catalogue, covers and images saved for reading offline, and downloaded documents. They’re downloaded again when needed"),
"settings_clear_cache_confirm": ("Временните данни (новини, събития, каталог, корици и снимки, запазени за четене без интернет, и изтеглените документи) ще бъдат изтрити и изтеглени отново при нужда. Входът, картата, запазените новини, „Искам да прочета“, напомнянията и историята остават.", "Temporary data (news, events, catalogue, covers and images saved for reading offline, and downloaded documents) will be deleted and downloaded again when needed. Your sign-in, card, saved news, “Want to read”, reminders and history stay."),
"settings_cache_cleared": ("Временните данни са изтрити.", "Temporary data cleared."),
"settings_privacy": ("Поверителност", "Privacy"),
"settings_require_unlock": ("Искай отключване за личните екрани", "Require unlock for personal screens"),
"settings_require_unlock_desc": ("Картата, заеманията, историята и личните съобщения се отварят след пръстов отпечатък, лице или ПИН-а на телефона.", "The card, loans, history and personal messages open only after your fingerprint, face or the phone’s PIN."),
"settings_require_unlock_unavailable": ("Не може да се включи: телефонът няма заключване на екрана. Задай ПИН, фигура или парола в настройките на телефона.", "Can’t be turned on: the phone has no screen lock. Set a PIN, pattern or password in the phone’s settings."),
"unlock_prompt_title": ("Отключи личните екрани", "Unlock personal screens"),
"unlock_prompt_subtitle": ("Читателска карта, заемания, история и съобщения", "Library card, loans, history and messages"),
"unlock_locked_title": ("Личният екран е заключен", "This personal screen is locked"),
"unlock_locked_desc": ("Отключи го с пръстов отпечатък, лице или ПИН-а на телефона.", "Unlock it with your fingerprint, face or the phone’s PIN."),
"action_unlock": ("Отключи", "Unlock"),
"settings_legal": ("Информация", "Information"),
"theme_system": ("Както системата", "System default"),
"theme_light": ("Светла", "Light"),
"theme_dark": ("Тъмна", "Dark"),
"settings_palette": ("Палитра", "Palette"),
"palette_yavorets": ("Яворец", "Yavorets"),
"palette_yavorets_desc": ("Злато и жито", "Gold and wheat"),
"palette_levski": ("Левски", "Levski"),
"palette_levski_desc": ("Зелено и сребро", "Green and silver"),
"palette_shevitsa": ("Шевица", "Shevitsa"),
"palette_shevitsa_desc": ("Червено, черно и слонова кост", "Red, black and ivory"),
"palette_dynamic_note": ("Не се прилага, докато са включени цветовете от тапета", "Not applied while “Colours from wallpaper” is on"),
"settings_oled": ("Черно (OLED)", "Black (OLED)"),
"settings_oled_desc": ("Чисто черен фон в тъмната тема — пести батерия на OLED екрани", "Pure black background in the dark theme — saves battery on OLED screens"),
"language_system": ("Както системата", "System default"),
"notifications_intro": ("Личните известия се подготвят на самия телефон. Нищо рекламно и без проследяване.", "Personal notifications are prepared on the phone itself. No advertising and no tracking."),
"notifications_loans_na": ("Ще работи, когато библиотечната система предостави онлайн достъп.", "Will work once the library system offers online access."),
"notifications_library_desc": ("Книги от „Искам да прочета“, които отново са на рафта", "Books from “Want to read” that are back on the shelf"),
# Седмичен преглед „Тази седмица в Яворец“ и напомняне „Утре: …“ (Настройки › Известия).
"digest_switch_title": ("Седмичен преглед", "Weekly digest"),
"digest_switch_desc": ("Едно тихо известие в неделя вечер: събития, нови книги и новини — само ако има нещо. Изключено по подразбиране.", "One quiet notification on Sunday evening: events, new books and news — only if there is something. Off by default."),
"digest_first_note": ("Първият преглед ще дойде в неделя вечер.", "The first digest arrives on Sunday evening."),
"digest_sections_title": ("Любими раздели", "Favourite sections"),
"digest_sections_desc": ("Ограничават реда „Нови на рафта“ в прегледа. Без избор — всички нови книги.", "Limit the “New on the shelf” line of the digest. With none selected, all new books are included."),
"digest_tomorrow_title": ("Напомняне „Утре“", "“Tomorrow” reminder"),
"digest_tomorrow_desc": ("Ден преди събитие на читалището с начален час — едно кратко известие. Изключено по подразбиране.", "The day before a community centre event that has a start time — one short notification. Off by default."),
"digest_open_events": ("Събития", "Events"),
"digest_open_books": ("Нови книги", "New books"),
"digest_open_news": ("Новини", "News"),
"notifications_system": ("Системни настройки за известия", "System notification settings"),
# Разрешение за известия: отказ, изключени в системата, обяснение при първото стартиране.
"notifications_open_settings": ("Отвори настройките", "Open settings"),
"notifications_blocked_app": ("Известията са изключени за приложението — нищо от изброеното долу няма да се показва.", "Notifications are turned off for the app — none of the ones below will be shown."),
"notifications_blocked_channels": ("Изключени в системните настройки: %1$s.", "Turned off in system settings: %1$s."),
"notifications_denied": ("Без разрешение за известия това известие няма да се показва.", "Without notification permission this notification won’t be shown."),
"notifications_rationale_title": ("Известия от читалището", "Notifications from the community centre"),
"notifications_rationale_text": ("Искаш ли известия за сроковете на книгите, съобщения, събития, празници и имени дни? Можеш да ги промениш по всяко време от „Настройки › Известия“.", "Would you like notifications about book due dates, messages, events, holidays and name days? You can change this any time in “Settings › Notifications”."),
"notifications_rationale_yes": ("Да", "Yes"),
"notifications_rationale_later": ("Не сега", "Not now"),
"reminder_set_at": ("Ще получиш напомняне на %1$s.", "You’ll get a reminder on %1$s."),
"reminder_blocked": ("Известията за събития са изключени — напомнянето няма да се покаже.", "Event notifications are turned off — the reminder won’t be shown."),
"notifications_push_note": ("Когато читалището изпрати известие, през деня то обикновено идва веднага, а нощното — след 8:00. Освен това приложението само проверява сайта за новини — около веднъж на час през деня.", "When the centre sends a notice, during the day it usually arrives right away, and one from the night after 8:00. The app also checks the website for news itself — about once an hour during the day."),
"channel_group_my_library": ("Моята библиотека", "My library"),
"channel_group_centre": ("Читалището", "Community centre"),
"channel_group_app": ("Приложението", "The app"),
"channel_loans": ("Срокове за връщане", "Due dates"),
"channel_loans_desc": ("Наближаващ или изтекъл срок на заета книга", "An upcoming or passed due date for a borrowed book"),
"channel_events": ("Събития", "Events"),
"channel_events_desc": ("Напомняния за събития", "Event reminders"),
"channel_news": ("Новини", "News"),
"channel_news_desc": ("Нова публикация в сайта", "A new post on the website"),
"channel_library": ("Отново на рафта", "Back on the shelf"),
"channel_library_desc": ("Книги от „Искам да прочета“, които отново са на рафта", "Books from “Want to read” that are back on the shelf"),
"channel_digest": ("Седмичен преглед", "Weekly digest"),
"channel_digest_desc": ("Тих преглед веднъж седмично: събития, нови книги и новини", "A quiet once-a-week summary: events, new books and news"),
"channel_updates": ("Обновления", "Updates"),
"channel_updates_desc": ("Нови версии на приложението", "New versions of the app"),
"settings_updates": ("Обновления", "Updates"),
"update_auto": ("Автоматично обновяване", "Automatic updates"),
"update_auto_desc": ("Проверка при отваряне и два пъти дневно; изтегляне по Wi-Fi; инсталиране, докато приложението не се използва (Android 12+), или с едно докосване", "Checked on launch and twice a day; downloaded over Wi-Fi; installed while the app isn’t in use (Android 12+) or with a single tap"),
"update_check_now": ("Провери за нова версия", "Check for updates"),
"update_status_checking": ("Проверка за нова версия…", "Checking for updates…"),
"update_status_current": ("Имаш последната версия (%1$s)", "You have the latest version (%1$s)"),
"update_status_available": ("Налична е версия %1$s", "Version %1$s is available"),
"update_status_downloading": ("Изтегляне на новата версия…", "Downloading the new version…"),
"update_status_ready": ("Версия %1$s е готова за инсталиране", "Version %1$s is ready to install"),
"update_disabled_play": ("Приложението се обновява автоматично от Google Play.", "The app is updated automatically by Google Play."),
"update_disabled_dev": ("Автоматичното обновяване работи в официалната версия от страницата с версиите.", "Automatic updates work in the official build from the releases page."),
"update_dialog_title": ("Нова версия %1$s", "New version %1$s"),
"update_dialog_available": ("Излезе нова версия на приложението.", "A new version of the app is available."),
"update_size": ("Размер: %1$s", "Size: %1$s"),
"update_notes": ("Какво ново", "What’s new"),
"whats_new_title": ("Какво ново във версия %1$s", "What’s new in version %1$s"),
"update_download": ("Изтегли и инсталирай", "Download and install"),
"update_install": ("Инсталирай", "Install"),
"update_later": ("По-късно", "Later"),
"update_hide": ("Скрий", "Hide"),
"update_progress": ("%1$d%%", "%1$d%%"),
"update_ready": ("Новата версия е изтеглена и проверена (контролна сума и подпис).", "The new version has been downloaded and verified (checksum and signature)."),
"update_card_ready": ("Версия %1$s е готова", "Version %1$s is ready"),
"update_card_ready_desc": ("Изтеглена и проверена — инсталирането отнема само миг.", "Downloaded and verified — installing takes just a moment."),
"update_card_available_desc": ("Изтегля се на заден план; после — с едно докосване.", "It downloads in the background, then installs with one tap."),
"update_permission": ("За да се обнови, разреши на „Читалище Яворец“ да инсталира приложения, след което се върни тук.", "To update, allow “Chitalishte Yavorets” to install apps, then come back here."),
"update_permission_action": ("Към настройките", "Open settings"),
"update_installing": ("Инсталиране… Приложението ще се затвори за момент.", "Installing… The app will close for a moment."),
"update_error_check": ("Проверката за нова версия не успя. Опитай отново по-късно.", "Couldn’t check for updates. Please try again later."),
"update_error_network": ("Изтеглянето не успя. Провери връзката и опитай отново.", "The download failed. Check your connection and try again."),
"update_error_checksum": ("Изтегленият файл не премина проверката и беше изтрит. Опитай отново.", "The downloaded file failed verification and was deleted. Please try again."),
"update_error_signature": ("Новата версия е подписана с различен ключ и не може да замени инсталираната. Изтегли я ръчно от страницата на версията (след деинсталиране на текущата).", "The new version is signed with a different key and can’t replace the installed one. Download it manually from the release page (after uninstalling the current one)."),
"update_error_install": ("Инсталирането не беше завършено.", "The installation wasn’t completed."),
"update_open_release": ("Страница на версията", "Release page"),
"notif_update_available": ("Налична е нова версия %1$s", "New version %1$s available"),
"notif_update_ready": ("Версия %1$s е готова за инсталиране", "Version %1$s is ready to install"),
"notif_update_text": ("Докосни, за да обновиш приложението.", "Tap to update the app."),
"notif_update_downloading": ("Изтегляне на версия %1$s — %2$d%%", "Downloading version %1$s — %2$d%%"),
"notif_update_downloading_unknown": ("Изтегляне на версия %1$s…", "Downloading version %1$s…"),
"notif_update_chip": ("%1$d%%", "%1$d%%"),
"notif_update_downloaded_text": ("Готово — докосни, за да инсталираш.", "Done — tap to install."),
"notif_update_failed": ("Версия %1$s не беше изтеглена", "Version %1$s wasn’t downloaded"),
"notif_update_failed_text": ("Докосни, за да опиташ отново.", "Tap to try again."),
"notif_updated": ("Обновено до версия %1$s", "Updated to version %1$s"),
"notif_updated_text": ("Докосни, за да отвориш приложението.", "Tap to open the app."),
"channel_messages": ("Съобщения", "Messages"),
"channel_messages_desc": ("Съобщения, изпратени от читалището до потребителите на приложението", "Messages the community centre sends to app users"),
"channel_messages_important": ("Важни съобщения", "Important messages"),
"channel_messages_important_desc": ("Съобщения, отбелязани от читалището като важни", "Messages the community centre marks as important"),
"messages_title": ("Съобщения", "Messages"),
"messages_empty": ("Няма съобщения от читалището", "No messages from the community centre"),
"messages_members_hint": ("Някои съобщения са само за членове. За да ги виждаш, въведи читателската си карта или влез в „Моето“ — с профила си или с членската карта.", "Some messages are for members only. To see them, enter your library card or sign in under “My library” — with your profile or your membership card."),
"messages_members_only": ("Само за членове", "Members only"),
"messages_new": ("Ново", "New"),
"messages_valid_until": ("Валидно до %1$s", "Valid until %1$s"),
"messages_open_link": ("Отвори връзката", "Open link"),
"messages_personal": ("Лично", "Personal"),
"messages_personal_title": ("Лично съобщение от библиотеката", "Personal message from the library"),
"messages_personal_notification_title": ("Лично съобщение от библиотеката", "Personal message from the library"),
"more_messages_desc": ("Съобщения и покани от читалището", "Announcements and invitations from the community centre"),
"notif_new_article": ("Нова публикация", "New post"),
"notif_new_event": ("Ново събитие", "New event"),
"notif_push_test": ("Проба: %1$s", "Test: %1$s"),
"notif_due_soon": ("Наближава срок за връщане", "Due date approaching"),
"notif_due_today": ("Днес е срокът за връщане", "Due back today"),
# Вълна 25 „hours“: срок в почивен ден (%1$s — „в петък“ от open_days_on; %2$s — ден, %3$s — час).
"notif_due_closed_day": ("%1$s библиотеката не работи", "%1$s the library is closed"),
"notif_due_closed_return_by": ("%1$s библиотеката не работи — върни книгата до %2$s %3$s", "%1$s the library is closed — return the book by %2$s %3$s"),
"notif_due_on": ("%1$s — до %2$s", "%1$s — due %2$s"),
"notif_overdue": ("Просрочена книга", "Overdue book"),
"notif_public_loan": ("Наближава срок за връщане на книга", "A library book is due soon"),
"notif_public_overdue": ("Изтекъл е срокът за връщане на книга", "A library book is overdue"),
"notif_public_message": ("Имаш лично съобщение от библиотеката", "You have a personal message from the library"),
"notif_public_renew": ("Отговор за удължаване на книга", "Update on a book renewal"),
"notif_loans_summary": ("Известия за заетите книги", "About your borrowed books"),
"notif_action_renew": ("Удължи", "Renew"),
"notif_action_route": ("Маршрут", "Directions"),
"notif_renew_sending": ("Изпраща се заявка за удължаване…", "Sending the renewal request…"),
"notif_renew_sent": ("Заявката за удължаване е изпратена", "Renewal request sent"),
"notif_renew_sent_text": ("„%1$s“: библиотеката ще удължи срока при следващото обновяване на програмата си.", "“%1$s”: the library will extend the due date when its library software next syncs."),
"notif_renew_failed": ("Удължаването не е заявено", "Renewal not requested"),
"notif_renew_failed_text": ("„%1$s“: %2$s", "“%1$s”: %2$s"),
"notif_renew_session_unavailable": ("Профилът ти временно не се отваря на този телефон. Опитай отново по-късно.", "Your account can’t be opened on this phone right now. Please try again later."),
"notif_renew_done_title": ("Срокът е удължен", "Due date extended"),
"notif_renew_done": ("Срокът на „%1$s“ е удължен до %2$s", "“%1$s” is now due back on %2$s"),
"notif_renew_rejected_title": ("Удължаването е отказано", "Renewal declined"),
"notif_renew_rejected": ("Удължаването на „%1$s“ е отказано: %2$s", "Renewal of “%1$s” was declined: %2$s"),
"notif_renew_rejected_noreason": ("Удължаването на „%1$s“ е отказано.", "Renewal of “%1$s” was declined."),
"notif_event_reminder": ("Напомняне за събитие", "Event reminder"),
"notif_event_live_text": ("Начало в %1$s", "Starts at %1$s"),
"notif_event_live_text_place": ("%1$s — начало в %2$s", "%1$s — starts at %2$s"),
"onb_skip": ("Пропусни", "Skip"),
"onb_next": ("Напред", "Next"),
"onb_login": ("Вход с читателски данни", "Sign in as a reader"),
"onb_guest": ("Продължи без вход", "Continue as guest"),
"onb_continue": ("Продължи", "Continue"),
"action_add_card": ("Добави читателска карта", "Add library card"),
"onb_welcome_title": ("Читалище Яворец", "Chitalishte Yavorets"),
"onb_welcome_text": ("Официалното приложение на читалището — винаги актуално от сайта chyavorec.org.", "The community centre’s official app — always up to date from chyavorec.org."),
"onb_catalog_title": ("Каталог и „Искам да прочета“", "Catalogue and “Want to read”"),
"onb_catalog_text": ("Търси книгите на библиотеката и си запази желаните — ще ти кажем, щом са на рафта.", "Search the library’s books and save the ones you want — we’ll tell you when they’re on the shelf."),
"onb_card_title": ("Читателска карта", "Library card"),
"onb_card_text": ("Картата в телефона — с баркод, който се сканира на гишето.", "Your card on your phone — with a barcode that can be scanned at the desk."),
"onb_news_title": ("Новини и събития", "News and events"),
"onb_news_text": ("Концерти, празници и срещи — с напомняне и добавяне в календара.", "Concerts, celebrations and meetings — set reminders and add them to your calendar."),
"onb_settings_title": ("Удобно за теб", "Make it yours"),
"onb_settings_text": ("Размерът на текста и известията — можеш да ги смениш и по-късно от „Настройки“.", "Text size and notifications — you can change them later in “Settings” too."),
"onb_notif_text": ("Сроковете на книгите, нови съобщения и събития.", "Book due dates, new messages and events."),
"onb_notif_allow": ("Разреши известията", "Allow notifications"),
"onb_notif_on": ("Известията са включени", "Notifications are on"),
"onb_notif_off": ("Засега без известия — включват се от „Настройки › Известия“.", "No notifications for now — turn them on in “Settings › Notifications”."),
"onb_page_of": ("Страница %1$d от %2$d", "Page %1$d of %2$d"),
"onb_sample_name": ("Мария Иванова", "Maria Ivanova"),
"onb_sample_card_cd": ("Примерна читателска карта с име, номер и баркод", "Sample library card with name, number and barcode"),
"onb_sample_hint": ("Така ще изглежда картата ти в телефона. Наклони го — фолиото блести.", "This is how your card will look on your phone. Tilt it — the foil shines."),
"onb_signin_title": ("Вход и читателска карта", "Sign in and library card"),
"onb_signin_text": ("Влез с данните си от библиотеката или добави читателската си карта. Можеш и по-късно — от „Моето“.", "Sign in with your library details or add your library card. You can also do it later from “My library”."),
"home_carousel": ("Последни новини", "Latest news"),
"home_carousel_next": ("Следваща новина", "Next story"),
"home_carousel_prev": ("Предишна новина", "Previous story"),
"stat_years": ("години история", "years of history"),
"contacts_persons": ("Лица за контакт", "Contact people"),
"documents_title": ("Документи и архив", "Documents and archive"),
"documents_tab_docs": ("Документи", "Documents"),
"documents_tab_publications": ("Исторически публикации", "Historical articles"),
"documents_empty": ("Няма документи за показване.", "No documents to show."),
# --- Старият вестник, Лента на времето, Познай Яворец (wave 21 · content) ---
"newspaper_title": ("Старият вестник", "The old newspaper"),
"newspaper_subtitle": ("Юбилеен вестник · 1959", "Jubilee newspaper · 1959"),
"newspaper_intro": ("Двадесет статии от юбилейния вестник — докосни, за да прочетеш. След първото отваряне се четат и без връзка.", "Twenty articles from the jubilee newspaper — tap to read. Once opened, they work offline."),
"newspaper_empty": ("Няма статии за показване.", "No articles to show."),
"newspaper_open": ("Прочети статията", "Read the article"),
"newspaper_open_external": ("Отвори във външно приложение", "Open in another app"),
"newspaper_page_desc": ("%1$s. Страница %2$d от %3$d. Щипни или докосни двукратно, за да увеличиш.", "%1$s. Page %2$d of %3$d. Pinch or double-tap to zoom."),
"newspaper_page_of": ("Страница %1$d от %2$d", "Page %1$d of %2$d"),
"newspaper_prev_page": ("Предишна страница", "Previous page"),
"newspaper_next_page": ("Следваща страница", "Next page"),
"newspaper_zoom_in": ("Увеличи", "Zoom in"),
"newspaper_zoom_out": ("Намали", "Zoom out"),
"newspaper_loading": ("Зареждаме статията…", "Loading the article…"),
"newspaper_error_title": ("Статията не се отвори", "The article didn’t open"),
"newspaper_error_network": ("Не успяхме да изтеглим статията. Провери връзката и опитай отново.", "We couldn’t download the article. Check your connection and try again."),
"newspaper_error_server": ("Сайтът не отговори както трябва. Опитай отново след малко.", "The website didn’t respond properly. Try again in a moment."),
"newspaper_error_corrupt": ("Този файл не може да се покаже тук. Можеш да го отвориш във външно приложение.", "This file can’t be shown here. You can open it in another app."),
"newspaper_error_password": ("Файлът е защитен с парола и не може да се покаже тук.", "The file is password-protected and can’t be shown here."),
"newspaper_error_memory": ("Страницата е твърде голяма за този телефон. Опитай във външно приложение.", "The page is too large for this phone. Try opening it in another app."),
"newspaper_page_failed": ("Страницата не се нарисува.", "The page couldn’t be drawn."),
"more_newspaper_desc": ("Статии от юбилейния вестник", "Articles from the jubilee newspaper"),
"share_card_newspaper": ("Старият вестник", "The old newspaper"),
"share_card_newspaper_cta": ("Прочети цялата статия", "Read the whole article"),
"timeline_title": ("Лента на времето", "Timeline"),
"timeline_subtitle": ("От 1900 г. до днес", "From 1900 to today"),
"timeline_page_title": ("История", "History"),
"timeline_fallback_title": ("Лентата не се показва", "The timeline isn’t available"),
"timeline_fallback": ("Страницата „История“ в сайта е с нов вид. Можеш да я прочетеш като обикновена страница.", "The website’s “History” page has changed. You can read it as a regular page."),
"timeline_open_page": ("Отвори страницата „История“", "Open the “History” page"),
"timeline_empty": ("Няма вехи за показване.", "No milestones to show."),
"timeline_decade": ("%1$d-те", "%1$ds"),
"timeline_title_decade": ("Лента на времето, %1$d-те години", "Timeline, the %1$ds"),
"subject_timeline_history": ("историята", "the history"),
"timeline_open": ("Отвори лентата на времето", "Open the timeline"),
"timeline_on_this_day": ("На този ден · %1$d г.", "On this day · %1$d"),
"more_timeline_desc": ("Историята на читалището от 1900 г.", "The history of the community centre since 1900"),
"quiz_title": ("Познай Яворец", "Yavorets quiz"),
"more_quiz_desc": ("Пет въпроса всеки ден", "Five questions every day"),
# „Дари спомен“ — стари снимки за фотоархива, писмо през приложението за имейл
"donate_title": ("Дари спомен", "Donate a memory"),
"more_donate_desc": ("Стари снимки за фотоархива", "Old photos for the archive"),
"donate_intro": ("Пазиш ли стари снимки от Яворец — хора, празници, къщи, улици? Изпрати ги на читалището и те ще останат във фотоархива на селото.", "Do you keep old photos of Yavorets — people, feasts, houses, streets? Send them to the community centre and they will stay in the village’s photo archive."),
"donate_photos_label": ("Снимки", "Photos"),
"donate_photos_empty": ("До 10 снимки от галерията на телефона.", "Up to 10 photos from your phone’s gallery."),
"donate_pick": ("Избери снимки", "Choose photos"),
"donate_pick_more": ("Добави още", "Add more"),
"donate_photos_count": ("%1$d от %2$d", "%1$d of %2$d"),
"donate_remove_photo": ("Премахни снимка %1$d", "Remove photo %1$d"),
"donate_preparing": ("Снимката се подготвя", "Preparing the photo"),
"donate_about_label": ("За снимките", "About the photos"),
"donate_who": ("Кой е на снимката", "Who is in the photo"),
"donate_when": ("Кога (приблизително)", "When (roughly)"),
"donate_where": ("Къде", "Where"),
"donate_contact_label": ("Връзка с теб", "How to reach you"),
"donate_contact": ("Твоето име и телефон (по желание)", "Your name and phone (optional)"),
"donate_consent": ("Съгласен/съгласна съм читалището да покаже снимките в архива си и в сайта си.", "I agree that the community centre may show the photos in its archive and on its website."),
"donate_need_photos": ("Избери поне една снимка.", "Choose at least one photo."),
"donate_need_consent": ("Отбележи съгласието, за да изпратиш.", "Tick the consent box to send."),
"donate_send_note": ("Ще се отвори твоето приложение за имейл с писмо до читалището. Приложението само не качва нищо.", "Your email app will open with a message to the community centre. The app itself uploads nothing."),
"donate_chooser": ("Изпрати с…", "Send with…"),
"donate_mail_subject": ("Дари спомен — %1$s", "Donate a memory — %1$s"),
"donate_mail_greeting": ("Здравейте,", "Hello,"),
"donate_mail_from": ("Изпраща", "From"),
"donate_mail_footer": ("Изпратено от приложението „Читалище Яворец“.", "Sent from the “Chitalishte Yavorets” app."),
"donate_exhibit_link": ("Имаш стари снимки? Дари спомен", "Have old photos? Donate a memory"),
"quiz_unavailable_title": ("Днес няма викторина", "No quiz today"),
"quiz_unavailable": ("Не успяхме да съставим въпроси. Провери връзката и опитай отново.", "We couldn’t put the questions together. Check your connection and try again."),
"quiz_question_of": ("Въпрос %1$d от %2$d", "Question %1$d of %2$d"),
"quiz_photo_desc": ("Снимка от фотодокументалната изложба", "A photo from the photo-documentary exhibition"),
"quiz_q_year": ("В коя година: „%1$s“?", "In which year: “%1$s”?"),
"quiz_q_event": ("Какво се случва в читалището през %1$s г.?", "What happened at the community centre in %1$s?"),
"quiz_q_author": ("Кой е авторът на „%1$s“?", "Who wrote “%1$s”?"),
"quiz_q_title": ("Коя от тези книги е написана от %1$s?", "Which of these books was written by %1$s?"),
"quiz_q_photo": ("Какво е на снимката?", "What is in the photo?"),
"quiz_progress_desc": ("%1$d верни от %2$d отговорени, общо %3$d въпроса", "%1$d correct out of %2$d answered, %3$d questions in all"),
"quiz_state_correct": ("Верен отговор", "Correct answer"),
"quiz_state_wrong": ("Грешен избор", "Wrong choice"),
"quiz_right": ("Вярно!", "Correct!"),
"quiz_wrong": ("Не точно", "Not quite"),
"quiz_correct_was": ("Верният отговор е: %1$s", "The correct answer is: %1$s"),
"quiz_see_result": ("Виж резултата", "See the result"),
"quiz_next": ("Напред", "Next"),
"quiz_band_title": ("Избродирай отговорите", "Embroider your answers"),
"quiz_band_done": ("Шевицата е цяла!", "The embroidery is complete!"),
"quiz_result_perfect": ("Отлично! Познаваш Яворец!", "Excellent! You know Yavorets!"),
"quiz_result_good": ("Добре! Почти всичко знаеш.", "Well done! You know most of it."),
"quiz_result_try": ("Утре ще е по-добре — Яворец има още какво да разкаже.", "Tomorrow will be better — Yavorets has more to tell."),
"quiz_best": ("Най-дълга серия: %1$d", "Longest streak: %1$d"),
"quiz_come_back": ("Нови въпроси — утре.", "New questions tomorrow."),
"quiz_share": ("Сподели резултата", "Share the result"),
"quiz_share_text": ("Познай Яворец: %1$d от %2$d. Опитай и ти — %3$s", "Yavorets quiz: %1$d out of %2$d. Give it a try — %3$s"),
"share_card_quiz": ("Познай Яворец", "Yavorets quiz"),
"share_card_quiz_score": ("%1$d верни от %2$d", "%1$d correct out of %2$d"),
"share_card_quiz_cta": ("Опитай и ти!", "Try it too!"),
"pdf_open_with_app": ("Отвори с приложение за PDF", "Open with a PDF app"),
"pdf_open_with_app_named": ("Отвори с приложение за PDF: %1$s", "Open with a PDF app: %1$s"),
"pdf_downloading": ("Изтегля се…", "Downloading…"),
"pdf_cancel_download": ("Откажи изтеглянето", "Cancel download"),
"pdf_download_failed": ("Файлът не се изтегли — отваряме го в браузъра", "Couldn’t download the file — opening it in the browser"),
"more_documents_desc": ("Устав, отчети, юбилейният вестник", "Statute, reports, jubilee newspaper"),
"catalog_title": ("Каталог", "Catalogue"),
"about_invlib_desc": ("Безплатната библиотечна система с отворен код, с която работи библиотеката. Оттук идва каталогът.", "The free, open-source library system the library uses. The catalogue comes from it."),
"about_catalog_desc": ("Книгите на библиотеката с актуална наличност — търсене по заглавие, автор, ключова дума.", "The library’s books with current availability — search by title, author, keyword."),
"about_creator": ("Създател", "Created by"),
"privacy_title": ("Политика за поверителност", "Privacy policy"),
"terms_title": ("Условия за използване", "Terms of use"),
"legal_site_version": ("Виж и: %1$s", "See also: %1$s"),
"about_title": ("За приложението", "About the app"),
"settings_share_crashes": ("Отчети за сривове", "Crash reports"),
"settings_share_crashes_desc": ("При срив, замръзване или сериозна грешка приложението изпраща технически отчет до Google Firebase — без имена, номера на карти, ПИН и въпроси към ЯВОРА", "When the app crashes, freezes or hits a serious error, it sends a technical report to Google Firebase — without names, card numbers, PINs or questions to YAVORA"),
"settings_share_performance": ("Данни за бързодействието", "Performance data"),
"settings_share_performance_desc": ("Колко бързо се отварят приложението, каталогът и новините — към Google Firebase, без съдържание и лични данни", "How quickly the app, the catalogue and the news open — sent to Google Firebase, without content or personal data"),
"notice_update": ("Има по-нова версия на приложението. Обнови я, за да работи всичко както трябва.", "A newer version of the app is available. Update it so that everything works properly."),
"notice_update_action": ("Обнови в Google Play", "Update in Google Play"),
"notice_more": ("Научи повече", "Learn more"),
"notice_hide": ("Скрий съобщението", "Hide the message"),
"settings_diagnostics": ("Диагностика", "Diagnostics"),
"settings_diagnostics_desc": ("Дневник на грешките — само на този телефон", "Error log — kept on this phone only"),
"diagnostics_intro": ("Тук приложението записва техническите грешки (време, място в кода и вид на грешката), за да могат да се открият и поправят. Без лични данни: номерата, ПИН-овете, имената и адресите се премахват. Дневникът остава само на телефона — напуска го единствено ако решиш да го споделиш.", "The app records technical errors here (time, place in the code and type of error) so they can be found and fixed. No personal data: numbers, PINs, names and addresses are removed. The log stays on this phone only — it leaves it only if you choose to share it."),
"diagnostics_empty": ("Няма записани грешки.", "No errors recorded."),
"diagnostics_count": ("Записи: %1$d", "Entries: %1$d"),
"diagnostics_cleared": ("Дневникът е изчистен", "The log has been cleared"),
"diagnostics_share_subject": ("Диагностика — Читалище Яворец", "Diagnostics — Chitalishte Yavorets"),
"perf_title": ("Бързодействие", "Performance"),
"push_title": ("Известия от читалището", "Notices from the centre"),
"push_topics": ("Този телефон получава веднага: %1$s.", "This phone receives instantly: %1$s."),
"push_none": ("Този телефон още не е записан за незабавни известия. Новините идват с редовната проверка на сайта.", "This phone isn’t signed up for instant notices yet. News arrives with the regular check of the website."),
"push_topic_test": ("пробни известия", "test notices"),
"push_test_device": ("Тестово устройство", "Test device"),
"push_test_device_desc": ("Само за служители: получава и пробните известия, преди да се пратят на всички", "Staff only: also receives test notices before they are sent to everyone"),
"perf_intro": ("Времената на стартиране и плавността на екраните, измерени на този телефон — само имената на екраните, без лични данни.", "Start-up times and screen smoothness measured on this phone — screen names only, no personal data."),
"perf_empty": ("Още няма измервания.", "No measurements yet."),
"perf_cold": ("Студен старт · %1$d", "Cold start · %1$d"),
"perf_warm": ("Топъл старт · %1$d", "Warm start · %1$d"),
"perf_first_frame": ("Първи кадър: медиана %1$s, последен %2$s", "First frame: median %1$s, last %2$s"),
"perf_fully_drawn": ("Пълно показване: медиана %1$s, последно %2$s", "Fully drawn: median %1$s, last %2$s"),
"perf_frames": ("Насечени кадри по екрани", "Janky frames by screen"),
"perf_route": ("%1$s: %2$s от %3$d кадъра · най-бавен %4$s", "%1$s: %2$s of %3$d frames · slowest %4$s"),
"perf_ms": ("%1$d мс", "%1$d ms"),
"perf_version": ("Версия %1$s (%2$d)", "Version %1$s (%2$d)"),
"perf_version_code": ("Версия с код %1$d", "Version code %1$d"),
"perf_version_unknown": ("Версия: неизвестна (по-стари измервания)", "Version: unknown (older measurements)"),
"perf_no_current": ("Още няма измервания за тази версия.", "No measurements for this version yet."),
"perf_earlier": ("Преди това · %1$s", "Earlier · %1$s"),
"perf_after_update": ("Първи старт след обновяването", "First start after the update"),
"perf_one_start": ("Първи кадър %1$s, пълно показване %2$s", "First frame %1$s, fully drawn %2$s"),
"perf_one_start_first": ("Първи кадър %1$s", "First frame %1$s"),
"perf_route_total": ("CPU време на кадъра (без видеокартата): средно %1$s, най-бавен %2$s", "Frame CPU time (no GPU): mean %1$s, slowest %2$s"),
"perf_profile": ("Профил: %1$s", "Profile: %1$s"),
"perf_profile_compiled": ("компилиран", "compiled"),
"perf_profile_pending": ("чака", "waiting"),
"perf_profile_none": ("няма", "none"),
"perf_profile_unknown": ("неизвестен", "unknown"),
"about_version": ("Версия %1$s", "Version %1$s"),
"about_version_full": ("Версия %1$s (%2$d)", "Version %1$s (%2$d)"),
"about_env": ("Среда: %1$s · демо данни: %2$s", "Environment: %1$s · demo data: %2$s"),
"about_invlib": ("Библиотечната система InvLib", "The InvLib library system"),
}
S.update(_W27_POLISH)

PRIVACY_BG = """Последна актуализация: 1 януари 2027 г.

# Кой обработва данните

Приложението „Читалище Яворец“ е официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Яворец, общ. Габрово (наричано по-долу „читалището“). Връзка: chitalishte_yavorec@abv.bg.

# Принцип

Приложението събира възможно най-малко данни. То няма реклами, няма анализ на поведението (analytics), няма услуги за проследяване, а отчети за сривове и данни за бързодействието изпраща само ако сам ги включиш.

# Какви данни се обработват

Публично съдържание: новините, събитията, снимките и страниците се зареждат от сайта chyavorec.org, а библиотечният каталог — от публичния файл katalog.json на системата InvLib, хостван в GitHub (raw.githubusercontent.com и cdn.jsdelivr.net). При всяка такава заявка съответният сървър вижда IP адреса на устройството, както при посещение на обикновен уебсайт. Каталогът не съдържа лични данни на читатели. Кориците на книгите в публичния каталог се зареждат по ISBN от covers.openlibrary.org (Internet Archive) — този сървър вижда IP адреса и ISBN-а, нищо друго; ако в каталога е посочена сканирана корица, тя се зарежда от адреса, записан в каталога, и съответният сървър вижда IP адреса. И двете се изключват от „Настройки › Данни › Корици от интернет“. В личните екрани (история на четенето, заети книги, „Искам да прочета“, „За теб“, картата, както и страницата на книга, отворена от тях) корици от интернет не се зареждат никога — там кориците се рисуват на телефона.

Съобщения от читалището: приложението проверява публичния файл със съобщения на chyavorec.org най-често веднъж на час (по-рядко — до веднъж на 6 часа, докато няма нови съобщения) и спира проверките, ако не е отваряно 14 дни. Съобщенията „само за членове“ се показват, ако на устройството е въведена читателска карта, след вход или при вход с членската карта на читалището — тази проверка е на устройството и нищо не се изпраща към сайта. Прочетените съобщения се помнят само на устройството.

Лични съобщения от библиотеката: след вход, ако сървърът на читалището го поддържа, библиотеката може да ти изпрати лично съобщение (напр. за запазена книга). То идва по HTTPS от сървъра на читалището, пази се шифровано на телефона и се изтрива при изход; отбелязването „прочетено“ се изпраща към същия сървър. Известието за ново лично съобщение се подготвя на телефона; когато заключеният екран е настроен да скрива чувствително съдържание, там то показва само „Имаш лично съобщение от библиотеката“, без съдържанието.

Обновления: версията, инсталирана извън Google Play, проверява за нова версия във файла update.json в GitHub (github.com) и изтегля новата версия оттам. Изпраща се само обикновена заявка (IP адресът е видим за GitHub); не се изпращат лични данни. Автоматичното обновяване се изключва от „Настройки › Обновления“. Версията от Google Play се обновява от Google Play.

Данни само на устройството: настройки (тема, език, известия), запазени новини, напомняния за събития, история на търсенията и кеширано публично съдържание за офлайн работа. Те не напускат устройството и не се архивират в облака; единствено избраните видове известия се отразяват в темите, за които телефонът е записан (виж „Известия“). Последната книга, отворена от публичния каталог, става пряк път към нея при задържане на иконата на приложението; той също е само на телефона и се маха при „Изход“ и „Изчисти временните данни“. Приложението пази и локален дневник на грешките само на устройството; той включва и времена на стартиране и плавност на екраните, без лични данни, и напуска устройството единствено ако го споделиш ти („Настройки › Информация › Диагностика“).

„Искам да прочета“: списъкът с отбелязаните книги (и дали да ти кажем, когато някоя е на рафта) се пази само на устройството — наличността се сравнява с публичния каталог на телефона, без да се изпраща кои книги са отбелязани; изходът не го изтрива, а „Изчисти списъка“ (в самия списък) и деинсталирането — да. Ако за някоя книга е включено „Кажи ми, когато е на рафта“, наличността се проверява и във фонов режим: около веднъж на 6 часа приложението тегли публичния каталог katalog.json от GitHub (raw.githubusercontent.com или cdn.jsdelivr.net), без да изпраща списъка (само при включени известия „Отново на рафта“ и докато приложението е отваряно в последните 14 дни).

Читателска карта: ако въведеш номера на своята карта, той (и името, ако го въведеш) се пази шифрован с ключ от Android Keystore само на това устройство.

Вход (само при съгласие, дадено в библиотеката, и издаден ПИН): номерът на читателската карта и ПИН-ът се изпращат само по HTTPS към сървъра на читалището (chyavorec.org) и ПИН-ът никога не се записва. При вход се изпраща и моделът на телефона (напр. „Pixel 8“), за да се разпознава сесията. Пази се само шифрован токен за сесията. Името ти, заетите книги, сроковете и членството идват от този сървър, който получава от библиотечната програма само данните на съгласилите се читатели (без ЕГН, адрес и телефон), и се кешират шифровано на устройството. Съгласието се оттегля в библиотеката — тогава данните ти се изтриват от сървъра при следващото обновяване.

Мениджър на пароли: запазването на номера на картата и ПИН-а в мениджъра на пароли на телефона е по желание — прави се само ако се съгласиш, и те се пазят от системния мениджър на пароли, а не от приложението. Ако мениджърът на пароли (напр. Google Password Manager) синхронизира паролите, той може да синхронизира номера и ПИН-а и с профила ти в Google (или при съответния доставчик) — по неговите условия.

Защита на входа: след няколко неуспешни опита за вход входът временно се блокира (на устройството и на сървъра), за да не може ПИН-ът да бъде отгатнат.

Отключване на личните екрани (по избор, „Настройки › Поверителност“): картата, заеманията, историята и личните съобщения се отварят след отключване със заключването на телефона (пръстов отпечатък, лице или ПИН) — проверката прави системата на телефона, а приложението никога не получава биометрични данни.

Уиджети на началния екран (ако ги добавиш): „Читалище Яворец“ показва само броя книги за връщане и сроковете им, а „Моята карта“ — само най-близкия срок и коя карта имаш (читателска, членска); баркодът и QR кодът се отварят в приложението. Без заглавия, без име и без номер на картата.\n\nСкенер на баркодове: сканира скенерът на Google Play услугите — той включва камерата само докато е отворен и разчита кода на телефона; приложението няма достъп до камерата и получава само разчетения номер, а кадрите не се записват и не се изпращат от приложението. Когато сканираш, компонентът на Google за скенера може да изпраща до Google диагностични данни за работата си (с номер на инсталацията, който не служи да те разпознае — без име и без това, което сканираш), по условията на Google; приложението не ги получава.\n\nИстория на четенето: за читатели, дали съгласие в библиотеката, списъкът с върнати книги идва от сървъра на читалището и се пази шифрован на телефона. „Подобни книги“ се подбират само на телефона. „Читателски дневник“: оценките и бележките ти за прочетени книги остават само на телефона, не се изпращат никъде и се изтриват при изход — освен ако в потвърждението на изхода махнеш отметката „Изтрий и бележките от читателския дневник“: тогава остават на телефона и се показват пак при следващия ти вход (вход на друг читател ги изтрива). Остават и когато сесията изтече или библиотеката я прекрати (например при нов ПИН), без да си избрал „Изход“; в споделената картинка „Препоръчай“ влиза само оценката, а бележката — само ако я включиш. Целта за годината в „Моето“ (колко книги искаш да прочетеш) също е само на телефона и се изтрива при изход заедно с дневника (остава само ако остане и той).\n\nУдължаване на срока: заявката се изпраща до сървъра на читалището и се изпълнява от библиотечната програма при следващото ѝ обновяване.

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

BgGPT в ЯВОРА (по избор): ако приемеш условията на услугата (за лица на поне 14 години), ЯВОРА може да попита изкуствения интелект BgGPT 4 на INSAIT — с бутона „Попитай BgGPT“ или, докато е включено „BgGPT се включва сам“, когато няма точен отговор. По HTTPS до сървъра на читалището (chyavorec.org) се изпращат въпросът ти и до два предишни въпроса от същия разговор; както при всяка заявка, сървърът вижда и IP адреса на устройството. Сървърът сам избира откъси от публикуваното на сайта и изпраща на INSAIT въпросите и откъсите, но не и IP адреса ти. Съгласно общите условия на INSAIT (https://bggpt.ai/terms) те се обработват само за времето на заявката, в рамките на ЕС/ЕИП, и не се използват за обучение на модела. Ако на сайта няма отговор, а въпросът е общ, сървърът търси темата (например „Васил Левски“, а не самия въпрос) в българската Уикипедия; към нея не се изпращат данни за теб. Въпрос с телефон, имейл, ЕГН или банкова сметка (IBAN) се спира още на телефона и не се изпраща никъде. Моля, не пиши имена, здравни и други чувствителни данни. Сървърът не записва въпросите; готовият отговор (без въпроса) може да остане в паметта му до един час, а за защита от злоупотреба броят на въпросите по IP адрес се пази най-късно до следващия ден, като вместо адреса се записва само шифрован отпечатък. Приетите условия и изборът дали BgGPT се включва сам се помнят само на телефона; изключваш го под полето за писане или от „Настройки › Поверителност“, а там можеш и да оттеглиш съгласието — тогава въпросите спират да се изпращат. Отговорите на BgGPT са отбелязани с „Изкуствен интелект“ и може да съдържат грешки.

Claude в ЯВОРА (по избор, за лица на поне 18 години): когато Claude е включен на сайта на читалището и приемеш условията му, на въпросите отговаря изкуственият интелект Claude на Anthropic (Anthropic Ireland, Limited) — с бутона „Попитай Claude“ или, докато е включено „Claude се включва сам“, когато ЯВОРА няма точен отговор. Който е на 14–17 години или не желае Claude, избира „Само BgGPT“. До сървъра на читалището се изпращат същите данни, както при BgGPT, а той изпраща на Anthropic въпроса, до два предишни въпроса и откъси от публикуваното на сайта, но не и IP адреса ти. Ако отговорът не е на сайта, темата се търси в Уикипедия, а при нужда и в интернет чрез търсачката на Anthropic — с кратка заявка, а не със самия въпрос. Данните се съхраняват в САЩ, а обработката може да става и в други държави извън ЕС; предаването е по стандартните договорни клаузи на Европейския съюз. Anthropic пази въпросите и отговорите до 30 дни (по-дълго при нарушение на правилата за ползване или по закон) и не обучава модела с тях. Когато Claude не е достъпен, отговаря BgGPT при условията по-горе. Лични данни във въпроса и тук се спират още на телефона. Изключването и оттеглянето на съгласието са както при BgGPT и важат за двата. За да следи разходите, сайтът пази само общ брой отговори и използван обем текст по дни, без данни за теб.

Проверка на приложението: когато питаш изкуствения интелект в ЯВОРА или докладваш отговор, към заявката се добавя краткотраен технически знак от Google (Firebase App Check с Play Integrity), че тя идва от истинското приложение — защита от злоупотреба и излишни разходи. За целта Google проверява приложението и телефона; знакът не съдържа въпроса, името или картата ти, а сървърът на читалището не го записва — отбелязва само дали проверката е успешна. Без него (например на телефон без Google Play) въпросът пак се изпраща, но отговаря BgGPT, а не Claude.

Докладване на отговор: ако докладваш отговор на изкуствения интелект („Докладвай отговора“), до сървъра на читалището се изпращат само въпросът, отговорът, откъде е той (сайта, Уикипедия или интернет), дали го е написал Claude, или BgGPT, и причината, която избереш. Докладът се получава като писмо в пощата на читалището, изпратено през услугата Resend, без твоя IP адрес, и се изтрива до шест месеца след преглеждането му. Ако сървърът не приема доклади, приложението предлага писмо със същото съдържание до читалището — преглеждаш го и го изпращаш ти, от своето приложение за имейл.

Честитки, шевици и преки пътища: личният ред на честитката не се пази; шевиците, които извезваш, се пазят само на телефона (до 8 и една чернова) и излизат от него само като картинка, ако ги споделиш; прекият път на началния екран е на телефона и носи заглавие на книга или събитие само ако сам го добавиш.

Абонамент за календара: ако добавиш календара на читалището (https://chyavorec.org/events.ics) в приложение за календар, то или неговата услуга (напр. Google Календар) тегли файла от сайта по свой график — като обикновена заявка, без лични данни; приложението на читалището не участва в това.

Срок в календара: ако избереш „В календара“ за заета книга, заглавието ѝ, срокът и името на библиотеката се попълват в приложението за календар на телефона ти; то може да ги синхронизира с профила ти (напр. в Google) по своите условия.

# Известия

Новите публикации, новите събития и съобщенията от читалището могат да пристигат веднага чрез услугата Firebase Cloud Messaging на Google. Докато известията са разрешени, телефонът се регистрира в Google с технически номер на инсталацията (Firebase Installation ID), който не разкрива кой си, и се записва за темите, включени в „Настройки › Известия“: новини, събития, съобщения. За доставката Google обработва този номер, избраните теми, версията на приложението, общи технически данни (модел и марка на телефона, версия на Android, откъде е инсталирано приложението) и IP адреса на връзката. Самото известие носи само публичното заглавие, кратък публичен текст и номера на публикацията (за съобщение само до членове — единствено номера му); никога имена, номера на карти, ПИН, заемания или разговори с ЯВОРА. Читалището не получава номера на инсталацията и не знае кой е записан. Ако изключиш и трите вида или забраниш известията, приложението маха регистрацията при следващото си отваряне. Без тази услуга, както и във версиите на приложението до 1.2.66, новите публикации и съобщения се откриват само с периодична проверка на сайта.

Всички останали известия се подготвят на устройството: сроковете, читателската карта, личните съобщения и наличността на книгите от „Искам да прочета“. Незадължителният седмичен преглед „Тази седмица в Яворец“ се съставя на телефона от публичните събития, новини и каталог. Известията за празници и имени дни (сутринта в 8:00) се подготвят на телефона по календара в приложението и вече свалените местни празници от сайта — без интернет и без да се изпращат данни. Имената, които добавиш в „Само за моите хора“, остават само на телефона; изходът не ги изтрива, а „Изчисти списъка“ (под самия списък) и деинсталирането — да. Когато заключеният екран е настроен да скрива чувствително съдържание, личните известия (за срокове на заети книги, за изтичаща читателска карта, лични съобщения, книги от „Искам да прочета“, върнати на рафта, и имени дни на имена от твоя списък) показват там само общ текст (напр. „Наближава срок за връщане на книга“) — без заглавия и съдържание. Тази настройка е в системните настройки на телефона (известия на заключен екран); при показване на цялото съдържание се виждат и заглавията.

# Настройки, сривове и бързодействие

Дистанционни настройки: най-много веднъж на 12 часа приложението изтегля от Google (Firebase Remote Config) няколко общи настройки на читалището — например празничната украса, съобщение за профилактика или временно спиране на услуга. Те са еднакви за всички. За целта Google обработва технически номер на инсталацията (Firebase Installation ID), версията на приложението, езика, държавата по настройките на телефона, версията на Android и IP адреса на връзката. Данни за теб или за ползването на приложението не се изпращат; без връзка приложението работи с настройките по подразбиране.

Отчети за сривове (по избор, изключени по подразбиране): ако ги включиш от „Настройки › Данни“, при срив, замръзване или сериозна грешка приложението изпраща на Google (Firebase Crashlytics) вида на грешката и мястото ѝ в кода, състоянието на приложението, модела на телефона, версията на Android, свободната памет и технически номер на инсталацията. Номерата, адресите и имената в текста на грешката се премахват още на телефона; името, картата, ПИН-ът и разговорите с ЯВОРА не се изпращат. Google пази отчетите 90 дни, след което започва да ги изтрива.

Данни за бързодействието (по избор, изключени по подразбиране): ако ги включиш от „Настройки › Данни“, приложението изпраща на Google (Firebase Performance Monitoring) колко време отнемат отварянето му, зареждането на каталога, новините и събитията, отговорът на ЯВОРА и заявките към сайта, и кои екрани се движат насечено — заедно с модела на телефона, версията на Android, вида на връзката, държавата и технически номер на инсталацията. Търсенията, въпросите, отговорите и точните адреси не се изпращат. Google пази данните до 60 дни, след което започва да ги изтрива.

И двете се изключват по всяко време от същото място; неизпратените отчети за сривове тогава се изтриват от телефона. Читалището ползва данните само за да поправя и ускорява приложението.

# Твоите права

Можеш по всяко време да изтриеш данните на устройството: „Изход“ изтрива сесията, читателските данни, известията за заемания и лични съобщения, напомнянията за срокове и личните изображения в кеша — снимката в профила и кориците на заетите книги (без „Запомни ме на това устройство“ същото става и при следващото стартиране, ако приложението е било затворено); „Премахни“ изтрива въведената карта; „Изчисти временните данни“ изтрива публичното съдържание и свалените документи; деинсталирането премахва всичко. Изтриване на профила за приложението и данните ти от сървъра можеш да поискаш на https://chyavorec.org/app-delete, в читалището или по имейл. За данните, които библиотеката поддържа за теб като читател (по Наредба № 3 и ОРЗД), можеш да поискаш достъп, корекция или изтриване в читалището или по имейл. Имаш право на жалба до Комисията за защита на личните данни (www.cpdp.bg).

# Деца

Приложението не е насочено към деца под 13 години. То може да се използва без вход и без никакви лични данни. За член на читалището под 14 години съгласието за електронната членска карта дава родител или настойник. В ЯВОРА BgGPT е за лица на поне 14 години, а Claude — на поне 18 години; и двата са изключени, докато не бъдат приети условията им.

# Промени

При промяна на тази политика новата версия се публикува в приложението и в сайта на читалището."""

PRIVACY_EN = """Last updated: 1 January 2027

# Who processes the data

“Chitalishte Yavorets” is the official mobile app of the “Vasil Levski – 1922” Community Centre (chitalishte), Yavorets village, Gabrovo municipality, Bulgaria (“the centre”). Contact: chitalishte_yavorec@abv.bg.

# Principle

The app collects as little data as possible. It has no ads, no behavioural analytics, no tracking services, and it sends crash reports and performance data only if you switch them on yourself.

# What data is processed

Public content: news, events, photos and pages are loaded from chyavorec.org, and the library catalogue from the public katalog.json file of the InvLib system hosted on GitHub (raw.githubusercontent.com and cdn.jsdelivr.net). Each such server sees the device’s IP address, as with any website visit. The catalogue contains no reader data. Book covers in the public catalogue are fetched by ISBN from covers.openlibrary.org (Internet Archive) — that server sees the IP address and the ISBN, nothing else; if the catalogue lists a scanned cover, it is loaded from the address given in the catalogue, and that server sees the IP address. Both are turned off in “Settings › Data › Covers from the internet”. Personal screens (reading history, borrowed books, “Want to read”, “For you”, the card, and a book’s page opened from them) never load covers from the internet — there covers are drawn on the phone.

Messages from the centre: the app checks the public messages file on chyavorec.org at most once an hour (less often — down to once every 6 hours — while there are no new messages) and stops checking if it has not been opened for 14 days. Members-only messages are shown if a library card has been entered on the device, after signing in, or when signed in to the community centre’s membership card — this check happens on the device and nothing is sent to the website. Read messages are remembered only on the device.

Personal messages from the library: after signing in, if the centre’s server supports it, the library can send you a personal message (e.g. about a reserved book). It comes over HTTPS from the centre’s server, is kept encrypted on the phone and is deleted when you sign out; marking it as read is sent to the same server. The notification for a new personal message is prepared on the phone; when the lock screen is set to hide sensitive content, it shows only “You have a personal message from the library” there, without the content.

Updates: the version installed outside Google Play checks for a new version in the update.json file on GitHub (github.com) and downloads it from there. Only a plain request is sent (GitHub sees the IP address); no personal data is sent. Automatic updates can be turned off in “Settings › Updates”. The Google Play version is updated by Google Play.

Data kept only on the device: settings (theme, language, notifications), saved news, event reminders, search history and cached public content for offline use. It never leaves the device and is not backed up to the cloud; only the kinds of notifications you choose are reflected in the topics the phone is signed up for (see “Notifications”). The last book you opened from the public catalogue becomes a shortcut to it when you long-press the app icon; it also stays on the phone and is removed by “Sign out” and “Clear temporary data”. The app also keeps a local error log on the device only; it also includes start-up times and screen smoothness, without personal data, and leaves the device only if you share it yourself (“Settings › Information › Diagnostics”).

“Want to read”: the list of books you mark (and whether to tell you when one is on the shelf) is kept only on the device — availability is compared with the public catalogue on the phone, without sending which books are marked; signing out does not delete it, while “Clear list” (in the list itself) and uninstalling do. If “Notify me when it’s on the shelf” is on for a book, availability is also checked in the background: about once every 6 hours the app downloads the public katalog.json from GitHub (raw.githubusercontent.com or cdn.jsdelivr.net), without sending the list (only while “Back on the shelf” notifications are on and the app has been opened in the last 14 days).

Library card: if you enter your card number, it (and your name, if entered) is stored encrypted with an Android Keystore key on this device only.

Sign-in (only with consent given at the library and an issued PIN): your library card number and PIN are sent only over HTTPS to the centre’s server (chyavorec.org), and the PIN is never stored. The phone’s model name (e.g. “Pixel 8”) is also sent at sign-in so that the session can be recognised. Only an encrypted session token is kept. Your name, borrowed items, due dates and membership come from this server, which receives from the library software only the data of readers who have consented (no personal ID number (EGN), address or phone number), and are cached encrypted on the device. Consent is withdrawn at the library — your data is then deleted from the server at the next sync.

Password manager: saving your card number and PIN in the phone’s password manager is optional — it happens only if you agree, and they are kept by the system’s password manager, not by the app. If the password manager (e.g. Google Password Manager) syncs passwords, it may also sync the card number and PIN to your Google account (or the provider’s) — under the provider’s own terms.

Sign-in protection: after several failed sign-in attempts, sign-in is temporarily blocked (on the device and on the server) so that the PIN cannot be guessed.

Unlock for personal screens (optional, “Settings › Privacy”): the card, loans, history and personal messages open only after unlocking with the phone’s screen lock (fingerprint, face or PIN) — the phone’s system does the check, and the app never receives any biometric data.

Home-screen widgets (if you add them): “Chitalishte Yavorets” shows only the number of books due and their due dates, and “My card” shows only the nearest due date and which card you have (library, membership); the barcode and the QR code open in the app. No titles, no name and no card number.\n\nBarcode scanner: scanning is done by the Google Play services code scanner — it turns the camera on only while it is open and reads the code on the phone; the app has no camera access and receives only the decoded number, and frames are never stored or sent by the app. When you scan, Google’s scanner component may send diagnostic data about how it works to Google (with an installation identifier that is not meant to identify you — no name and nothing you scan), under Google’s terms; the app does not receive this data.\n\nReading history: for readers who consented at the library, the list of returned books comes from the centre’s server and is kept encrypted on the phone. “Similar books” are picked on the phone only. Reading diary: your ratings and notes on books you have read stay on the phone only, are never sent anywhere and are deleted when you sign out — unless, when confirming sign-out, you untick “Also delete the notes in the reading diary”: then they stay on the phone and come back at your next sign-in (a different reader signing in deletes them). They also stay when the session expires or is ended by the library (for example after a new PIN) rather than by “Sign out”; the shared “Recommend” image carries only the rating, and the note only if you include it. Your yearly goal in “My library” (how many books you want to read) is also kept on the phone only and is deleted at sign-out together with the diary (it stays only if the diary stays).\n\nRenewals: a renewal request goes to the centre’s server and is carried out by the library program at its next update.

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

BgGPT in YAVORA (optional): if you accept the service’s terms (for people aged at least 14), YAVORA can ask INSAIT’s artificial intelligence BgGPT 4 — with the “Ask BgGPT” button or, while “BgGPT steps in by itself” is on, when it has no exact answer. Your question and up to two earlier questions from the same conversation are sent over HTTPS to the centre’s server (chyavorec.org); as with any request, the server also sees the device’s IP address. The server itself picks excerpts from what is published on the website and sends INSAIT the questions and the excerpts, but not your IP address. Under INSAIT’s terms (https://bggpt.ai/terms) they are processed only for the duration of the request, within the EU/EEA, and are not used to train the model. If the website has no answer and the question is a general one, the server looks up the topic (for example “Vasil Levski”, not the question itself) in the Bulgarian Wikipedia; no data about you is sent there. A question with a phone number, e-mail, personal ID number (EGN) or bank account (IBAN) is stopped on the phone and is not sent anywhere. Please don’t write names, health or other sensitive information. The server does not record questions; a finished answer (without the question) may stay in its memory for up to an hour and, to prevent abuse, the number of questions per IP address is kept until the next day at the latest, with only an encrypted fingerprint recorded instead of the address. The accepted terms and whether BgGPT steps in by itself are remembered only on the phone; you can turn it off below the input field or in “Settings › Privacy”, where you can also withdraw your consent — your questions then stop being sent. BgGPT’s answers are marked “Artificial intelligence” and may contain mistakes.

Claude in YAVORA (optional, for people aged at least 18): when Claude is switched on for the centre’s website and you accept its terms, questions are answered by the artificial intelligence Claude by Anthropic (Anthropic Ireland, Limited) — with the “Ask Claude” button or, while “Claude steps in by itself” is on, when YAVORA has no exact answer. Anyone aged 14–17, or who doesn’t want Claude, chooses “BgGPT only”. The centre’s server receives the same data as with BgGPT and sends Anthropic the question, up to two earlier questions and excerpts from what is published on the website, but not your IP address. If the answer isn’t on the website, the topic is looked up in Wikipedia and, if needed, on the internet with Anthropic’s search — with a short query, not the question itself. The data is stored in the USA, and processing may also take place in other countries outside the EU; the transfer is under the European Union’s standard contractual clauses. Anthropic keeps questions and answers for up to 30 days (longer if its usage rules are broken or the law requires it) and does not train the model on them. When Claude isn’t available, BgGPT answers under the conditions above. Personal data in a question is stopped on the phone here too. Turning it off and withdrawing consent work as with BgGPT and apply to both. To keep track of costs, the website stores only the total number of answers and the amount of text used per day, with no data about you.

App check: when you ask the artificial intelligence in YAVORA or report an answer, the request carries a short-lived technical token from Google (Firebase App Check with Play Integrity) showing that it comes from the genuine app — protection against abuse and needless costs. For this, Google checks the app and the phone; the token does not contain your question, name or card, and the centre’s server does not store it — it only notes whether the check succeeded. Without it (for example on a phone without Google Play) the question is still sent, but BgGPT answers instead of Claude.

Reporting an answer: if you report an artificial intelligence answer (“Report this answer”), only the question, the answer, where it came from (the website, Wikipedia or the internet), whether Claude or BgGPT wrote it and the reason you choose are sent to the centre’s server. The report arrives as an e-mail in the centre’s mailbox, delivered by the Resend service, without your IP address, and is deleted within six months of being reviewed. If the server doesn’t accept reports, the app offers an e-mail with the same content to the centre — you review it and send it yourself, from your own e-mail app.

Greeting cards, embroidery and shortcuts: the personal line of a greeting card is not stored; the patterns you embroider are kept only on the phone (up to 8 and one draft) and leave it only as an image if you share them; a home-screen shortcut lives on the phone and carries a book or event title only if you add it yourself.

Calendar subscription: if you add the centre’s calendar (https://chyavorec.org/events.ics) to a calendar app, that app or its service (e.g. Google Calendar) fetches the file from the website on its own schedule — as a plain request, without personal data; the centre’s app is not involved.

Due date in the calendar: if you choose “To calendar” for a borrowed book, its title, the due date and the name of the library are filled in in your phone’s calendar app; that app may sync them with your account (e.g. Google) under its own terms.

# Notifications

New posts, new events and messages from the centre can arrive instantly through Google’s Firebase Cloud Messaging service. While notifications are allowed, the phone registers with Google under a technical installation number (Firebase Installation ID) that does not reveal who you are, and signs up for the topics switched on in “Settings › Notifications”: news, events, messages. To deliver them, Google processes this number, the chosen topics, the app version, general technical data (phone model and brand, Android version, where the app was installed from) and the IP address of the connection. The notification itself carries only the public title, a short public text and the number of the post (for a members-only message, just its number); never names, card numbers, PINs, loans or conversations with YAVORA. The centre does not receive the installation number and does not know who has signed up. If you switch off all three kinds or block notifications, the app removes the registration the next time it is opened. Without this service, and in app versions up to 1.2.66, new posts and messages are found only by a periodic check of the website.

All other notifications are prepared on the device: due dates, the reader card, personal messages and the availability of “Want to read” books. The optional weekly digest “This week in Yavorets” is put together on the phone from the public events, news and catalogue. Holiday and name day notifications (at 8:00 in the morning) are prepared on the phone from the calendar in the app and the local holidays already downloaded from the website — without the internet and without sending any data. The names you add under “Only for my people” stay on the phone only; signing out does not delete them, but “Clear list” (under the list itself) and uninstalling do. When the lock screen is set to hide sensitive content, personal notifications (about due dates, an expiring reader card, personal messages, “Want to read” books back on the shelf and name days of names from your list) show only a generic text there (e.g. “A library book is due soon”) — no titles or content. This is chosen in the phone’s system settings (notifications on the lock screen); when all content is shown, titles are visible too.

# Settings, crashes and performance

Remote settings: at most once every 12 hours the app downloads a few general settings of the centre from Google (Firebase Remote Config) — for example the festive decorations, a maintenance notice or a temporary switch-off of a service. They are the same for everyone. For this, Google processes a technical installation number (Firebase Installation ID), the app version, the language, the country set on the phone, the Android version and the IP address of the connection. Nothing about you or your use of the app is sent; without a connection the app works with its default settings.

Crash reports (optional, off by default): if you switch them on in “Settings › Data”, then when the app crashes, freezes or hits a serious error it sends Google (Firebase Crashlytics) the type of the error and its place in the code, the state of the app, the phone model, the Android version, the free memory and a technical installation number. Numbers, addresses and names in the text of the error are removed on the phone; your name, card, PIN and conversations with YAVORA are not sent. Google keeps the reports for 90 days and then starts deleting them.

Performance data (optional, off by default): if you switch it on in “Settings › Data”, the app sends Google (Firebase Performance Monitoring) how long it takes to open, to load the catalogue, the news and the events, to get an answer from YAVORA and to reach the website, and which screens stutter — together with the phone model, the Android version, the type of connection, the country and a technical installation number. Your searches, questions, answers and exact addresses are not sent. Google keeps the data for up to 60 days and then starts deleting it.

Both can be switched off at any time in the same place; crash reports not yet sent are then deleted from the phone. The centre uses the data only to fix the app and make it faster.

# Your rights

You can delete the data on the device at any time: “Sign out” deletes the session, reader data, loan and personal-message notifications, due-date reminders and the personal images in the cache — your profile photo and the covers of books you borrowed (without “Keep me signed in on this device” the same happens at the next start if the app was closed); “Remove” deletes the entered card; “Clear temporary data” deletes public content and downloaded documents; uninstalling removes everything. You can request deletion of your app account and your data on the server at https://chyavorec.org/app-delete, at the centre or by email. For the data the library keeps about you as a reader (under Bulgarian Ordinance No. 3 and the GDPR), you can request access, correction or deletion at the centre or by email. You may lodge a complaint with the Bulgarian Commission for Personal Data Protection (www.cpdp.bg).

# Children

The app is not directed at children under 13. It can be used without signing in and without any personal data. For a member of the centre under 14, consent to the electronic membership card is given by a parent or guardian. In YAVORA, BgGPT is for people aged at least 14 and Claude for people aged at least 18; both stay off until their terms are accepted.

# Changes

If this policy changes, the new version is published in the app and on the centre’s website."""

TERMS_BG = """# Предназначение

Приложението предоставя информация за дейността на НЧ „Васил Левски – 1922“, с. Яворец, и достъп до публичния каталог на библиотеката. Използването е безплатно.

# Съдържание

Новините, събитията, снимките и текстовете са собственост на читалището или на посочените автори и се зареждат от сайта chyavorec.org. Споделянето им е позволено с връзка към източника.

# Наличност на книгите

Наличността в каталога е информативна и отразява последното публикуване от библиотечната система. Окончателното потвърждение се дава в библиотеката.

# Отговорност

Читалището полага грижа данните да са точни, но не носи отговорност за временна недостъпност на услугата или на външните сайтове.

# Контакт

chitalishte_yavorec@abv.bg"""

TERMS_EN = """# Purpose

The app provides information about the activities of the “Vasil Levski – 1922” Community Centre, Yavorets, and access to the library’s public catalogue. It is free to use.

# Content

News, events, photos and texts belong to the centre or the credited authors and are loaded from chyavorec.org. Sharing is allowed with a link to the source.

# Book availability

Catalogue availability is informative and reflects the latest publication by the library system. Final confirmation is given at the library.

# Liability

The centre takes care that the data is accurate but is not liable for temporary unavailability of the service or of external websites.

# Contact

chitalishte_yavorec@abv.bg"""

ABOUT_BG = """Официалното мобилно приложение на Народно читалище „Васил Левски – 1922“, с. Яворец — основано на 17 декември 1922 г.

# Откъде идват данните

Новини, събития, снимки, документи и страници — направо от данните, които публикува сайтът chyavorec.org. Библиотечният каталог — от публичния каталог на системата InvLib, която библиотеката използва. Нищо не се въвежда два пъти: служителите поддържат съдържанието само в сайта и в InvLib.

# Поверителност

Без реклами, без проследяване, без анализ на поведението. Личните данни на устройството се пазят шифровани."""

ABOUT_EN = """The official mobile app of the “Vasil Levski – 1922” Community Centre in Yavorets — founded on 17 December 1922.

# Where the data comes from

News, events, photos, documents and pages — straight from the data published by chyavorec.org. The library catalogue — from the public catalogue of the InvLib system the library uses. Nothing is entered twice: staff maintain content only on the website and in InvLib.

# Privacy

No ads, no tracking, no behavioural analytics. Personal data on the device is stored encrypted."""

# Един низ в Android не може да е над 32 767 байта (UTF-8) — aapt2 тихо го заменя със „STRING_TOO_LARGE“.
# Затова политиката е в две части (втората започва от „Известия“), а генераторът спира при дълъг низ (виж края).
def split_at(text, heading):
    head, tail = text.split("\n\n" + heading + "\n", 1)
    return head, heading + "\n" + tail

privacy_bg, privacy_en = split_at(PRIVACY_BG, "# Известия"), split_at(PRIVACY_EN, "# Notifications")
S["privacy_body"] = (privacy_bg[0], privacy_en[0])
S["privacy_body_more"] = (privacy_bg[1], privacy_en[1])
S["terms_body"] = (TERMS_BG, TERMS_EN)
S["about_body"] = (ABOUT_BG, ABOUT_EN)

P = {
"history_year_count": (("%1$d книга", "%1$d книги"), ("%1$d book", "%1$d books")),
"stamp_year_label": (("върната книга през %1$d г.", "върнати книги през %1$d г."), ("book returned in %1$d", "books returned in %1$d")),
"my_want_count": (("%1$d книга в списъка", "%1$d книги в списъка"), ("%1$d book on your list", "%1$d books on your list")),
"book_available_copies": (("%1$d наличен", "%1$d налични"), ("%1$d available", "%1$d available")),
"book_copies": (("%1$d екземпляр", "%1$d екземпляра"), ("%1$d copy", "%1$d copies")),
"book_more_on_shelf": (("Друг екземпляр е на рафта", "Други %1$d екземпляра са на рафта"), ("Another copy is on the shelf", "%1$d other copies are on the shelf")),
"catalog_count": (("%1$d резултат", "%1$d резултата"), ("%1$d result", "%1$d results")),
"catalog_show_results": (("Покажи %1$d резултат", "Покажи %1$d резултата"), ("Show %1$d result", "Show %1$d results")),
"due_days_left": (("остава %1$d ден", "остават %1$d дни"), ("%1$d day left", "%1$d days left")),
"due_overdue_days": (("просрочена с %1$d ден", "просрочена с %1$d дни"), ("%1$d day overdue", "%1$d days overdue")),
"messages_unread": (("Съобщения (%1$d непрочетено)", "Съобщения (%1$d непрочетени)"), ("Messages (%1$d unread)", "Messages (%1$d unread)")),
"widget_books_to_return": (("%1$d книга за връщане", "%1$d книги за връщане"), ("%1$d book to return", "%1$d books to return")),
"widget_books_count": (("%1$d книга", "%1$d книги"), ("%1$d book", "%1$d books")),
"widget_due_in_days": (("след %1$d ден", "след %1$d дни"), ("in %1$d day", "in %1$d days")),
"widget_due_overdue": (("просрочена", "просрочени"), ("overdue", "overdue")),
"photos_count": (("%1$d снимка", "%1$d снимки"), ("%1$d photo", "%1$d photos")),
"donate_failed": (("%1$d снимка не се прочете", "%1$d снимки не се прочетоха"), ("%1$d photo couldn’t be read", "%1$d photos couldn’t be read")),
"donate_mail_intro": (("Изпращам %1$d стара снимка за фотоархива на читалището.", "Изпращам %1$d стари снимки за фотоархива на читалището."), ("I’m sending %1$d old photo for the community centre’s photo archive.", "I’m sending %1$d old photos for the community centre’s photo archive.")),
"wait_seconds": (("%1$d секунда", "%1$d секунди"), ("%1$d second", "%1$d seconds")),
"wait_minutes": (("%1$d минута", "%1$d минути"), ("%1$d minute", "%1$d minutes")),
"wait_hours": (("%1$d час", "%1$d часа"), ("%1$d hour", "%1$d hours")),
"login_attempts_left": (("Остава %1$d опит преди временно блокиране.", "Остават %1$d опита преди временно блокиране."), ("%1$d attempt left before a temporary block.", "%1$d attempts left before a temporary block.")),
"loan_renewed_times": (("Удължавана %1$d път", "Удължавана %1$d пъти"), ("Renewed %1$d time", "Renewed %1$d times")),
"home_loans_overdue": (("%1$d книга е просрочена", "%1$d книги са просрочени"), ("%1$d book is overdue", "%1$d books are overdue")),
"home_loans_total": (("%1$d заета книга", "%1$d заети книги"), ("%1$d book borrowed", "%1$d books borrowed")),
"reading_months_cd": (("%1$d книга за последните 12 месеца, най-много през %2$s", "%1$d книги за последните 12 месеца, най-много през %2$s"), ("%1$d book in the last 12 months, most in %2$s", "%1$d books in the last 12 months, most in %2$s")),
"year_books_unit": (("книга", "книги"), ("book", "books")),
"year_books_months": (("в %1$d месец от годината", "в %1$d различни месеца"), ("in %1$d month of the year", "across %1$d different months")),
"year_books_cd": (("През %2$d г. взе %1$d книга от библиотеката.", "През %2$d г. взе %1$d книги от библиотеката."), ("In %2$d you borrowed %1$d book from the library.", "In %2$d you borrowed %1$d books from the library.")),
"year_section_cd": (("Най-четен раздел: %2$s — %1$d книга.", "Най-четен раздел: %2$s — %1$d книги."), ("Most-read section: %2$s — %1$d book.", "Most-read section: %2$s — %1$d books.")),
"year_month_cd": (("Рекорден месец: %2$s — %1$d книга.", "Рекорден месец: %2$s — %1$d книги."), ("Record month: %2$s — %1$d book.", "Record month: %2$s — %1$d books.")),
"year_shevitsa_cd": (("Твоята шевица: лента, избродирана от %1$d книга през годината.", "Твоята шевица: лента, избродирана от %1$d книги през годината."), ("Your own embroidery: a band stitched from %1$d book this year.", "Your own embroidery: a band stitched from %1$d books this year.")),
"year_streak_unit": (("месец подред", "месеца подред"), ("month in a row", "months in a row")),
"year_streak_cd": (("Най-дълга поредица: %1$d месец подред с поне една книга.", "Най-дълга поредица: %1$d месеца подред с поне една книга."), ("Longest streak: %1$d month in a row with at least one book.", "Longest streak: %1$d months in a row with at least one book.")),
"year_card_books": (("%1$d книга · виж историята", "%1$d книги · виж историята"), ("%1$d book · watch the story", "%1$d books · watch the story")),
# Под брояча на „Начало“ (числото е отделно, над текста).
"stat_books": (("документ в каталога", "документа в каталога"), ("catalogue item", "catalogue items")),
"timeline_years_ago": (("Преди %1$d година", "Преди %1$d години"), ("%1$d year ago", "%1$d years ago")),
"quiz_streak": (("Серия: %1$d ден подред", "Серия: %1$d дни подред"), ("Streak: %1$d day in a row", "Streak: %1$d days in a row")),
"share_card_quiz_streak": (("Серия: %1$d ден подред", "Серия: %1$d дни подред"), ("Streak: %1$d day in a row", "Streak: %1$d days in a row")),
"stat_events": (("събитие през следващите 30 дни", "събития през следващите 30 дни"), ("event in the next 30 days", "events in the next 30 days")),
# Листът на събитието: колко дни остават/са минали.
"event_in_days": (("след %1$d ден", "след %1$d дни"), ("in %1$d day", "in %1$d days")),
"event_days_ago": (("преди %1$d ден", "преди %1$d дни"), ("%1$d day ago", "%1$d days ago")),
}
# Вълна 28 „namedays“: именните дни — поздрав на „Начало“ и честитка (имената идват от NameDays в shared;
# на английски са на латиница). Показват се главните имена (до 6) и „всички, които празнуват“; всички
# имена от календара (imenata.com) — под „Всички имена“ и в споделения текст.
_W28_NAMEDAYS = {
# Между последните две имена: „Анна, Ана и Ани“.
"nameday_and": ("и", "and"),
# След главните имена, ако празнуват и други: „Анна, Ана, Яна и всички, които празнуват“.
"nameday_everyone": ("всички, които празнуват", "everyone celebrating"),
# Празник и имен ден: ред под текста на празника; и редът с всички имена в споделения текст.
"nameday_home_line": ("Имен ден: %1$s", "Name day: %1$s"),
# Разгъва/свива всички имена в поздрава на „Начало“ (%1$d — колко са).
"nameday_all_names": ("Всички имена (%1$d)", "All names (%1$d)"),
"nameday_all_names_hide": ("Скрий имената", "Hide the names"),
# Чист имен ден на „Начало“ (под заглавието-празник); в празник — ред в споделения текст.
"nameday_card_line": ("Честит имен ден на %1$s!", "Happy name day to %1$s!"),
}
# Вълна 29 „events“: календарът на сайта е по години — прояви без обявен ден (под месеца си),
# изключените „Събития“ при звънчето (едно докосване ги включва) и закачен пряк път към проява,
# която вече я няма в календара (launcher-ът го показва изключен с този текст).
_W29_EVENTS = {
# Проява без обявен ден: „декември 2026 — без точен ден“.
"event_month_only": ("%1$s — без точен ден", "%1$s — day not announced"),
"reminder_events_switch_off": ("Напомнянията за събития са изключени в Настройки › Известия.", "Event reminders are turned off in Settings › Notifications."),
"reminder_events_switch_on": ("Включи", "Turn on"),
# Описанието на превключвателя „Събития“ в Настройки › Известия (каналът на системата си има свое).
"settings_events_switch_desc": ("Нови събития и напомнянията, зададени със звънчето", "New events and the reminders you set with the bell"),
"pin_event_gone": ("Събитието вече не е в календара", "This event is no longer in the calendar"),
}
# Вълна 30 „ui“: „⋮“ на ред от „Искам да прочета“ — с името на книгата (TalkBack: всички бутони
# в списъка не са едно и също „Още действия“). %1$s — заглавието.
_W30_UI = {
"want_more_book": ("Още действия: %1$s", "More actions: %1$s"),
}
S.update(_W21)
S.update(_W26_MY)
S.update(_W27_HOURS)
S.update(_W27_JOIN)
S.update(_W28_NAMEDAYS)
S.update(_W29_EVENTS)
# Вълна 30 „logic“: „в ремонт“ (режимът „поддръжка“ на сайта, /data/maintenance.json) и „Последна
# синхронизация: преди 5 минути“ — от ресурсите на приложението (не на телефона, както DateUtils).
_W30_LOGIC = {
"error_maintenance_title": ("В ремонт", "Under maintenance"),
"error_maintenance": ("Тази част от сайта на читалището временно е в ремонт. Опитай отново по-късно.", "This part of the community centre’s website is temporarily under maintenance. Please try again later."),
"sync_just_now": ("току-що", "just now"),
"sync_yesterday": ("вчера", "yesterday"),
}
_W30_LOGIC_P = {
"sync_minutes_ago": (("преди %1$d минута", "преди %1$d минути"), ("%1$d minute ago", "%1$d minutes ago")),
"sync_hours_ago": (("преди %1$d час", "преди %1$d часа"), ("%1$d hour ago", "%1$d hours ago")),
"sync_days_ago": (("преди %1$d ден", "преди %1$d дни"), ("%1$d day ago", "%1$d days ago")),
}
S.update(_W30_LOGIC)
P.update(_W30_LOGIC_P)
S.update(_W30_UI)
# Вълна 31 „google“: „Стани член“ — при „спомагателен член (до 18 г.)“ кратка бележка, че заявлението
# попълва и изпраща родител или настойник (одит за Google Play: формуляр и непълнолетни).
_W31_GOOGLE = {
"join_minor_note": ("За член до 18 г. заявлението попълва и изпраща родител или настойник.", "For a member under 18, a parent or guardian fills in and sends the application."),
}
S.update(_W31_GOOGLE)
# Вълна 31 „book“: страницата на книгата — свързаната двойка под главното действие (кратките
# надписи; името за TalkBack остава пълното „Попитай библиотеката“ / „Кажи ми, когато е на рафта“,
# в което е видимият надпис), разделът в лентата с данните и свитата таблица.
_W31_BOOK = {
"book_ask_short": ("Попитай", "Ask"),
"book_notify_short": ("Кажи ми", "Notify me"),
"book_notify_short_on": ("Ще ти кажем", "We’ll notify you"),
# В лентата с данните: „УДК 82“ (названието на раздела е в таблицата и за TalkBack).
"book_udc_short": ("УДК %1$s", "UDC %1$s"),
"book_details_less": ("По-малко", "Show less"),
}
S.update(_W31_BOOK)
# Вълна 31 „screens“: голямото число на срока на заетата книга („4 / дни“, „+5 / дни“, „днес“ — в
# „Моите книги“ и на картата „Следващ срок“; чипът до него казва същото с думи) и мястото в
# класацията „Най-търсени“ на „Начало“ (за TalkBack, заедно със заглавието).
_W31_SCREENS = {
"due_numeral_today": ("днес", "today"),
"due_numeral_overdue": ("+%1$d", "+%1$d"),
"home_rank_place": ("Място %1$d", "Number %1$d"),
}
_W31_SCREENS_P = {
"due_numeral_days": (("ден", "дни"), ("day", "days")),
}
S.update(_W31_SCREENS)
P.update(_W31_SCREENS_P)
# Вълна 31 „motion“: събитията по месеци (залепена заглавка с броя и „след N дни“ до предстоящите) и
# работното време като таблица в „Контакти“ (днешният ден, официален празник, редът за TalkBack).
_W31_MOTION = {
"event_hint_today": ("днес", "today"),
"event_hint_tomorrow": ("утре", "tomorrow"),
"hours_today": ("днес", "today"),
# TalkBack: „Сряда, днес“ — денят в таблицата на работното време.
"hours_today_day_cd": ("%1$s, днес", "%1$s, today"),
# TalkBack: „Сряда — читалище: от 08:00 до 16:30; библиотека: почивен ден“.
"hours_row_cd": ("%1$s — %2$s: %3$s; %4$s: %5$s", "%1$s — %2$s: %3$s; %4$s: %5$s"),
"hours_range_cd": ("от %1$s до %2$s", "%1$s to %2$s"),
"hours_holiday_cell": ("празник", "holiday"),
"hours_holiday_note": ("Днес е официален празник — читалището и библиотеката не работят.", "Today is a public holiday — the community centre and the library are closed."),
}
_W31_MOTION_P = {
"events_month_count": (("%1$d събитие", "%1$d събития"), ("%1$d event", "%1$d events")),
"event_hint_in_days": (("след %1$d ден", "след %1$d дни"), ("in %1$d day", "in %1$d days")),
}
S.update(_W31_MOTION)
P.update(_W31_MOTION_P)
# Вълна 31 „catalog“: бутоните с думи под търсенето (подредба, филтри с броя им), азбучният
# показалец и заглавията с няколко екземпляра („3 екземпляра · 2 на рафта“).
_W31_CATALOG = {
"catalog_sort_cd": ("Подреждане: %1$s", "Sort: %1$s"),
"catalog_letters": ("Азбучен показалец", "Alphabetical index"),
"catalog_letters_other": ("цифри и латиница", "numbers and Latin letters"),
}
_W31_CATALOG_P = {
"catalog_copies_on_shelf": (("%1$d на рафта", "%1$d на рафта"), ("%1$d on the shelf", "%1$d on the shelf")),
"catalog_filters_active": (("Филтри: %1$d избран", "Филтри: %1$d избрани"), ("Filters: %1$d selected", "Filters: %1$d selected")),
}
S.update(_W31_CATALOG)
P.update(_W31_CATALOG_P)
# Вълна 32 „palette“: четвъртата палитра „Нощ“ — тъмносиньо и виолетово (по избор, до другите три).
_W32_PALETTE = {
"palette_night": ("Нощ", "Night"),
"palette_night_desc": ("Тъмносиньо и виолетово", "Navy and violet"),
}
S.update(_W32_PALETTE)

# Вълна 32 „about“: „За читалището“ като един разказ от страниците на сайта — името върху снимката
# на сградата, заглавките на разделите (историята, групите, клубовете, постиженията, проектите) и
# поканата в края. Съдържанието е от сайта (на български); тук са само надписите на приложението.
_W32_ABOUT = {
"about_story_org_label": ("Народно читалище", "Community centre"),
"about_story_org_name": ("„Васил Левски – 1922“", "“Vasil Levski – 1922”"),
"about_story_place": ("с. Яворец", "Yavorets"),
"about_story_founded": ("основано през %1$d г.", "founded in %1$d"),
"about_story_history_label": ("История", "History"),
"about_story_history_title": ("Пътят ни през годините", "Our path through the years"),
"about_story_timeline": ("Цялата лента на времето", "The full timeline"),
"about_story_read_page": ("Прочети цялата страница", "Read the full page"),
"about_story_archive_label": ("Из архива", "From the archive"),
"about_story_groups_label": ("Самодейност", "Folk arts"),
"about_story_groups_title": ("Групи и състави", "Groups and ensembles"),
"about_story_clubs_label": ("Общност", "Community"),
"about_story_clubs_title": ("Клубове и кръжоци", "Clubs and circles"),
"about_story_achievements_label": ("Успехи", "Achievements"),
"about_story_achievements_title": ("С какво се гордеем", "What we are proud of"),
"about_story_projects_label": ("Проекти", "Projects"),
"about_story_projects_title": ("Реализирани проекти", "Completed projects"),
"about_story_join_label": ("Присъедини се", "Join us"),
"about_story_join_title": ("Стани част от нашата общност", "Become part of our community"),
"about_story_join_text": ("Ела в читалището, пиши ни или подай заявление за членство направо от приложението.", "Visit the community centre, write to us or apply for membership right from the app."),
# TalkBack: какво прави докосването на карта (група, клуб, проект) — като „покажи мястото на картата“.
"about_story_open": ("отвори страницата", "open the page"),
"about_story_bare": ("Не успяхме да подредим разказа от сайта на читалището — цялата страница е там.", "We couldn’t put the story together from the community centre’s website — the full page is there."),
}
S.update(_W32_ABOUT)
# Вълна 32 „credit“: сайтът на създателя под логото в „За приложението“ (логото води към него).
_W32_CREDIT = {
"about_creator_site": ("phdigital.eu", "phdigital.eu"),
"about_creator_site_cd": ("Създател: phdigital.eu — отвори сайта", "Created by phdigital.eu — open the website"),
}
S.update(_W32_CREDIT)
# Вълна 32 „home“: поздравът на „Начало“ според часа (с малкото име на влязъл читател — на английски
# на латиница) и снимките от галерията („Из галерията · Всички снимки“).
_W32_HOME = {
"home_hello_morning": ("Добро утро", "Good morning"),
"home_hello_day": ("Добър ден", "Good afternoon"),
"home_hello_evening": ("Добър вечер", "Good evening"),
"home_hello_morning_name": ("Добро утро, %1$s", "Good morning, %1$s"),
"home_hello_day_name": ("Добър ден, %1$s", "Good afternoon, %1$s"),
"home_hello_evening_name": ("Добър вечер, %1$s", "Good evening, %1$s"),
"home_gallery_title": ("Из галерията", "From the gallery"),
"home_gallery_all": ("Всички снимки", "All photos"),
}
S.update(_W32_HOME)
# Вълна 33 „actions“: „Дари спомен“ след „Изпрати“ — пликът се запечатва и отлита, а писмото
# чака в приложението за имейл (приложението само нищо не изпраща).
_W33_ACTIONS = {
"donate_handed_title": ("Писмото е готово", "Your letter is ready"),
"donate_handed_text": ("Довърши го в приложението си за имейл — щом го изпратиш, снимките тръгват към читалището. Благодарим ти, че пазиш спомените на Яворец!", "Finish it in your email app — once you send it, the photos are on their way to the community centre. Thank you for keeping the memories of Yavorets!"),
}
S.update(_W33_ACTIONS)
# Вълна 33 „loans“: първият вход — читателската карта „се издава“ (излиза от чекмеджето на каталога
# и логото се отпечатва); името на анимацията за екранния четец.
_W33_LOANS = {
"card_issue_cd": ("Читателската ти карта е издадена", "Your library card has been issued"),
}
S.update(_W33_LOANS)
# Вълна 33 „refresh“: надписът под прелистващата се книга при първото зареждане на каталога и новините.
_W33_REFRESH = {
"loading_pages_catalog": ("Прелистваме каталога…", "Leafing through the catalogue…"),
"loading_pages_news": ("Прелистваме новините…", "Leafing through the news…"),
}
S.update(_W33_REFRESH)
# Вълна 33 „celebrate“: постиженията с конфети — първата книга в „Искам да прочета“ и кръглите
# числа прочетени книги (10, 25, 50 …) в „Какво съм чел“; всяко веднъж.
_W33_CELEBRATE = {
"want_first_added": ("Първата ти книга в „Искам да прочета“ — хубаво начало!", "Your first book in “Want to read” — a fine start!"),
}
_W33_CELEBRATE_P = {
"milestone_read_books": (("Прочете %1$d книга — браво!", "Прочете %1$d книги — браво!"), ("You’ve read %1$d book — well done!", "You’ve read %1$d books — well done!")),
}
S.update(_W33_CELEBRATE)
P.update(_W33_CELEBRATE_P)
# Вълна 34 „welcome“: „Стани член“ — попълненото и вярно заявление (ръкостискането става сърце
# от шевица над бутона); изпраща само бутонът.
_W34_WELCOME = {
"join_ready": ("Всичко е попълнено — остава само да натиснеш „Изпрати заявлението“.", "Everything is filled in — all that’s left is to press “Send the application”."),
}
S.update(_W34_WELCOME)
# Вълна 34 „seasons“: рожденият ден на читалището (17 декември 1922) — поздравът на „Начало“
# (с броя на годините); текстът на честитката е в generate_greetings.py.
_W34_SEASONS = {
"occ_chitalishte_birthday_title": ("Честит рожден ден, читалище!", "Happy birthday, community centre!"),
"occ_chitalishte_birthday_text": ("Днес читалището в Яворец навършва %1$d години — от 17 декември 1922 г. Благодарим ти, че си част от него!", "Today our community centre turns %1$d — counting from 17 December 1922. Thank you for being part of it!"),
}
S.update(_W34_SEASONS)
# Вълна 34 „reader“: именният ден на читателя в „Моето“ (китка здравец), серията на четене
# (кандилото в „Моето четене“) и читателското дръвче в „Моята година“.
_W34_READER = {
"nameday_reader_greeting": ("Честит имен ден, %1$s!", "Happy name day, %1$s!"),
"nameday_reader_wish": ("Читалището ти пожелава здраве, радост и много хубави книги.", "The community centre wishes you health, joy and many good books."),
"reading_week_streak_note": ("Всяка седмица — поне една върната книга", "At least one book returned every week"),
"year_tree_label": ("Читателското ти дръвче", "Your reading tree"),
"year_tree_text": ("Всяка прочетена книга му даде ново листо.", "Every book you read gave it a new leaf."),
}
_W34_READER_P = {
"reading_week_streak": (("%1$d седмица поред", "%1$d седмици поред"), ("%1$d week in a row", "%1$d weeks in a row")),
"year_tree_leaves": (("%1$d листо", "%1$d листа"), ("%1$d leaf", "%1$d leaves")),
"year_tree_cd": (("Читателското ти дръвче през %2$d г.: %1$d листо — по едно за всяка прочетена книга.", "Читателското ти дръвче през %2$d г.: %1$d листа — по едно за всяка прочетена книга."),
                 ("Your reading tree in %2$d: %1$d leaf — one for every book you read.", "Your reading tree in %2$d: %1$d leaves — one for every book you read.")),
}
S.update(_W34_READER)
P.update(_W34_READER_P)
# Електронна членска карта (етап 1): членството в ЧИТАЛИЩЕТО — отделно от читателската карта на
# библиотеката. Вход с членски номер и 6-цифрен ПИН, картата с QR код, членският внос (срок 31.12)
# и напомнянето през декември.
_MEMBER_CARD = {
"member_card_title": ("Членска карта", "Membership card"),
"member_login_heading": ("Електронна членска карта", "Electronic membership card"),
"member_login_intro": ("За членовете на читалището. Номерът и ПИН-ът са различни от тези на читателската карта — получаваш ги в читалището.", "For members of the community centre. The number and PIN are different from those of your library card — you get them at the community centre."),
"member_login_number": ("Членски номер", "Member number"),
"member_login_pin": ("ПИН (6 цифри)", "PIN (6 digits)"),
"member_login_pin_format": ("ПИН-ът е от 6 цифри.", "The PIN has 6 digits."),
"member_login_wrong": ("Грешен членски номер или ПИН.", "Wrong member number or PIN."),
"member_login_locked": ("Твърде много опити с този номер. Опитай отново след %1$s.", "Too many attempts with this number. Try again in %1$s."),
"member_login_privacy": ("ПИН-ът не се пази на телефона. Картата и вносът се пазят шифровани, за да ги виждаш и без интернет.", "Your PIN isn’t stored on the phone. The card and dues are kept encrypted so you can see them offline."),
"member_error_unavailable": ("Електронната членска карта още не е включена. Опитай отново по-късно.", "The electronic membership card isn’t switched on yet. Please try again later."),
"member_session_ended": ("Входът в членската карта е прекратен. Влез отново с номера и ПИН-а си.", "Your membership card sign-in has ended. Sign in again with your number and PIN."),
"member_number": ("Членски № %1$s", "Member no. %1$s"),
"member_status_active": ("Активно членство", "Active membership"),
"member_status_inactive": ("Неактивно членство", "Inactive membership"),
"member_dues_paid_for": ("Вносът за %1$d е платен", "Dues for %1$d paid"),
"member_dues_unpaid_for": ("Вносът за %1$d не е платен", "Dues for %1$d not paid"),
"member_qr_cd": ("QR код на членската карта № %1$s. Покажи го в читалището.", "QR code of membership card no. %1$s. Show it at the community centre."),
"member_qr_refresh_note": ("Кодът се подновява сам на няколко минути.", "The code renews itself every few minutes."),
"member_qr_offline": ("Свържете се с интернет за нов код.", "Connect to the internet for a new code."),
"member_qr_no_response": ("Временно няма нов код. Опитайте отново след малко.", "No new code right now. Please try again shortly."),
"member_qr_fullscreen": ("Покажи на цял екран", "Show full screen"),
"member_offline_note": ("Няма връзка — показваме последните запазени данни.", "You’re offline — showing the last saved data."),
"member_logout": ("Изход от членската карта", "Sign out of the membership card"),
"member_logout_title": ("Изход от членската карта?", "Sign out of the membership card?"),
"member_logout_text": ("Картата и вносът ще бъдат премахнати от телефона. Читателската карта остава.", "The card and dues will be removed from this phone. Your library card stays."),
"member_dues_title": ("Членски внос", "Membership dues"),
"member_dues_open": ("Отвори членския внос", "Open membership dues"),
"member_dues_year_title": ("Членски внос за %1$d", "Membership dues for %1$d"),
"member_dues_status_paid": ("Платен", "Paid"),
"member_dues_status_unpaid": ("Неплатен", "Not paid"),
"member_dues_status_overdue": ("Просрочен", "Overdue"),
"member_dues_amount": ("Сума", "Amount"),
"member_dues_deadline_label": ("Срок", "Deadline"),
"member_dues_deadline": ("Срок: %1$s", "Deadline: %1$s"),
"member_dues_overdue_years": ("Неплатени минали години: %1$s", "Unpaid past years: %1$s"),
"member_dues_how": ("Как да платя", "How to pay"),
"member_dues_how_intro": ("По банков път с данните по-долу или на място в читалището.", "By bank transfer with the details below, or in person at the community centre."),
"member_dues_iban": ("IBAN", "IBAN"),
"member_dues_holder": ("Получател", "Recipient"),
"member_dues_bank": ("Банка", "Bank"),
"member_dues_reason": ("Основание за плащане", "Payment reference"),
"member_dues_no_payment": ("Банковите данни още не са въведени — плати на място в читалището.", "The bank details aren’t available yet — please pay in person at the community centre."),
"member_dues_history": ("По години", "By year"),
"member_copy": ("Копирай: %1$s", "Copy: %1$s"),
"channel_member_dues": ("Членски внос", "Membership dues"),
"channel_member_dues_desc": ("Напомняне през декември, ако членският внос за годината още не е платен", "A reminder in December if this year’s membership dues aren’t paid yet"),
"notifications_member_dues_desc": ("През декември, ако вносът за годината не е платен — само при вход в „Членска карта“", "In December, if this year’s dues aren’t paid — only when you’re signed in to “Membership card”"),
"notif_member_dues_title": ("Членски внос за %1$d", "Membership dues for %1$d"),
"notif_member_dues_text": ("Срокът е 31 декември. Докосни, за да видиш как да платиш.", "The deadline is 31 December. Tap to see how to pay."),
"notif_member_dues_text_last": ("Остават няколко дни до 31 декември. Докосни, за да видиш как да платиш.", "Only a few days left until 31 December. Tap to see how to pay."),
"notif_public_member": ("Напомняне от читалището", "A reminder from the community centre"),
}
S.update(_MEMBER_CARD)
# Вълна 35 „hub“: новото „Моето“ — картата „Днес“ (срокове и „Удължи“), читателската карта в
# заглавката, трите бързи действия, членството на едно място, гостът (примерна карта и ползите)
# и „Сподели годината“.
_MY35_HUB = {
"my35_today_label": ("Днес", "Today"),
"my35_today_all_good": ("Всичко е наред", "All good"),
"my35_today_next_due": ("Следващият срок е %1$s — „%2$s“", "Next due on %1$s — “%2$s”"),
"my35_today_due_soon": ("Срокът наближава", "Due soon"),
"my35_today_overdue_oldest": ("Най-отдавна: „%1$s“", "Longest overdue: “%1$s”"),
"my35_renew_short": ("Удължи", "Renew"),
"my35_renew_cd": ("Удължи срока на „%1$s“", "Renew “%1$s”"),
"my35_action_card": ("Карта", "Card"),
"my35_action_books": ("Книги", "Books"),
"my35_guest_title": ("Твоята читателска карта — в телефона", "Your library card — on your phone"),
"my35_guest_benefit_due": ("Сроковете на книгите ти и удължаване с едно докосване", "Your due dates, and renewal with one tap"),
"my35_guest_benefit_remind": ("Напомняне, преди да изтече срокът", "A reminder before a book is due"),
"my35_guest_benefit_year": ("Прочетените книги и твоята читателска година", "The books you’ve read and your reading year"),
"my35_year_share": ("Сподели годината", "Share the year"),
}
S.update(_MY35_HUB)
# Вълна 35 „shelf“: „Сега чета“ в „Моето“ — заетите книги като корици с лентичка за срока и
# пръстен на срока; „Една година назад“ — книгата, взета около същата дата преди година.
_MY35_SHELF = {
"my_shelf_title": ("Сега чета", "Reading now"),
"my_shelf_all_cd": ("Всички заети книги", "All borrowed books"),
"my_shelf_due_today": ("срокът е днес", "due today"),
"my_shelf_overdue": ("просрочена", "overdue"),
"my_shelf_open_loans": ("Отвори „Моите книги“", "Open “My books”"),
"my_year_ago_title": ("Преди година четеше…", "A year ago you were reading…"),
"my_year_ago_borrowed": ("Взе я на %1$s", "You borrowed it on %1$s"),
"my_year_ago_open_history": ("Отвори „Прочетени книги“", "Open “Books read”"),
}
_MY35_SHELF_P = {
"my_year_ago_more": (("и още %1$d книга около тази дата", "и още %1$d книги около тази дата"), ("and %1$d more book around that date", "and %1$d more books around that date")),
}
S.update(_MY35_SHELF)
P.update(_MY35_SHELF_P)

# Вълна 35 „goals“ („Моето“): целта за годината (само на телефона), значките с шевици и
# „Следваща книга за теб“ (личните препоръки на „За теб“).
_MY35_GOALS = {
"goal_title": ("Цел за %1$d", "Goal for %1$d"),
"goal_invite_text": ("Колко книги искаш да прочетеш през %1$d? Целта се пази само на телефона ти.", "How many books would you like to read in %1$d? Your goal is kept only on your phone."),
"goal_set_action": ("Постави цел", "Set a goal"),
"goal_edit": ("Промени целта", "Change the goal"),
"goal_progress": ("%1$d от %2$d", "%1$d of %2$d"),
"goal_on_track": ("Вървиш по план — остават %1$d книги.", "You’re on track — %1$d books to go."),
"goal_per_month": ("Остават %1$d книги — по около %2$d на месец.", "%1$d books to go — about %2$d a month."),
"goal_last_one": ("Остава само една книга!", "Just one book to go!"),
"goal_reached_title": ("Целта е постигната!", "Goal reached!"),
"goal_reached_text": ("Браво! Всяка следваща книга е подарък за теб.", "Well done! Every book from here on is a bonus."),
"goal_upcoming_text": ("Започва на 1 януари — напредъкът ще е тук.", "It starts on 1 January — your progress will show here."),
"goal_sheet_question": ("Колко книги искаш да прочетеш през %1$d?", "How many books would you like to read in %1$d?"),
"goal_preset_6": ("по една на два месеца", "one every two months"),
"goal_preset_12": ("по една на месец", "one a month"),
"goal_preset_24": ("по две на месец", "two a month"),
"goal_preset_52": ("по една на седмица", "one a week"),
"goal_less": ("По-малко", "Fewer"),
"goal_more": ("Повече", "More"),
"goal_save": ("Запази целта", "Save the goal"),
"goal_remove": ("Премахни целта", "Remove the goal"),
"goal_private_note": ("Целта се пази само на този телефон и се брои от взетите през годината книги.", "Your goal is kept only on this phone and counts the books you borrow during the year."),
"goal_progress_cd": ("Цел за %1$d: %2$d от %3$d книги", "Goal for %1$d: %2$d of %3$d books"),
"badges_title": ("Значки", "Badges"),
"badge_first_book": ("Първа книга", "First book"),
"badge_ten_books": ("10 книги", "10 books"),
"badge_four_weeks": ("4 седмици подред", "4 weeks in a row"),
"badge_five_sections": ("5 раздела", "5 sections"),
"badge_first_book_text": ("За първата прочетена и върната книга — началото на всяко четене.", "For your first book read and returned — where all reading begins."),
"badge_ten_books_text": ("За десет различни прочетени книги.", "For ten different books read."),
"badge_four_weeks_text": ("За поне една върната книга всяка седмица, четири седмици подред.", "For returning at least one book every week, four weeks in a row."),
"badge_five_sections_text": ("За книги от пет различни раздела на библиотеката — от поезия до история.", "For books from five different sections of the library — from poetry to history."),
"badge_first_book_motif": ("Шевицата „семе“ — малък ромб, от който всичко започва.", "The “seed” motif — a small rhombus where everything begins."),
"badge_ten_books_motif": ("Осмолъчната звезда — знак за светлина и път.", "The eight-pointed star — a sign of light and of the way."),
"badge_four_weeks_motif": ("Четири ромба — по един за всяка седмица.", "Four rhombuses — one for each week."),
"badge_five_sections_motif": ("Цвете с пет листа — по едно за всеки раздел.", "A flower with five petals — one for each section."),
"badge_first_book_hint": ("Върни първата си книга", "Return your first book"),
"badge_four_weeks_hint": ("Връщай по книга всяка седмица", "Return a book every week"),
"badge_sections_progress": ("%1$d от 5 раздела", "%1$d of 5 sections"),
"badge_earned": ("Спечелена", "Earned"),
"badge_not_yet": ("Още не", "Not yet"),
"next_book_title": ("Следваща книга за теб", "Your next book"),
}
_MY35_GOALS_P = {
"badge_books_left": (("Още %1$d книга", "Още %1$d книги"), ("%1$d more book", "%1$d more books")),
"badge_weeks_best": (("Най-много: %1$d седмица подред", "Най-много: %1$d седмици подред"), ("Best: %1$d week in a row", "Best: %1$d weeks in a row")),
"goal_books": (("%1$d книга", "%1$d книги"), ("%1$d book", "%1$d books")),
}
S.update(_MY35_GOALS)
P.update(_MY35_GOALS_P)
# Вълна 35 „stats“: „Моето четене“ — трите числа в един ред (книги тази година, любим автор,
# най-дълга поредица от месеци); числата са големи, а думите под тях са според броя.
_MY35_STATS_P = {
"reading_stat_books": (("книга тази година", "книги тази година"), ("book this year", "books this year")),
"reading_stat_months": (("месец поред — рекорд", "месеца поред — рекорд"), ("month in a row — your best", "months in a row — your best")),
}
P.update(_MY35_STATS_P)
# Електронна членска карта (етап 2): QR „CHM2“ — живият код и офлайн пропускът на члена, и режимът
# „Проверка на членска карта“ за служителите (вход с код от CHITALIUM, проверка и без интернет).
_MEMBER_CARD_2 = {
"member_pass_label": ("Офлайн пропуск, данни към %1$s", "Offline pass, data as of %1$s"),
"member_pass_note": ("Пропускът важи до %1$s. С интернет тук се показва жив код.", "The pass is valid until %1$s. When you’re online, a live code is shown here."),
"member_kind_regular": ("Действителен член", "Full member"),
"member_kind_supporting": ("Спомагателен член", "Supporting member"),
"member_kind_collective": ("Колективен член", "Collective member"),
"verify_title": ("Проверка на членска карта", "Membership card check"),
"verify_login_intro": ("За служителите на читалището. Въведете кода за проверка (16 знака), който сте получили от администратора.", "For community centre staff. Enter the 16-character check code you received from the administrator."),
"verify_login_code": ("Код за проверка", "Check code"),
"verify_login_code_format": ("Кодът е от 16 знака — латински букви и цифри (тиретата не са задължителни).", "The code has 16 characters — Latin letters and digits (dashes are optional)."),
"verify_login_wrong": ("Грешен код за проверка.", "Wrong check code."),
"verify_login_locked": ("Твърде много грешни кодове. Опитайте отново след %1$s.", "Too many wrong codes. Try again in %1$s."),
"verify_login_offline": ("Няма интернет връзка — за вход е нужен интернет.", "No internet connection — signing in needs the internet."),
"verify_error_unavailable": ("Проверката още не е включена — данните на членовете не са качени. Опитайте по-късно.", "Checking isn’t switched on yet — member data hasn’t been uploaded. Please try again later."),
"verify_login_privacy": ("Кодът не се пази на телефона. Достъпът и ключовете за проверка без интернет се пазят шифровани само на това устройство.", "The code isn’t stored on the phone. The access and the keys for offline checking are kept encrypted on this device only."),
"verify_session_ended": ("Достъпът за проверка е спрян. Поискайте нов код от администратора.", "Checking access has been stopped. Ask the administrator for a new code."),
"verify_signed_in_as": ("Проверяващ: %1$s", "Checking as %1$s"),
"verify_keys_until": ("Проверка и без интернет — до %1$s", "Offline checking until %1$s"),
"verify_keys_expired": ("Проверката без интернет е спряна. Свържете се с интернет, за да опресните ключовете.", "Offline checking is paused. Connect to the internet to refresh the keys."),
"verify_hint": ("Помолете члена да отвори „Членска карта“ в приложението и сканирайте QR кода. Сравнете името с човека.", "Ask the member to open “Membership card” in the app and scan the QR code. Compare the name with the person."),
"verify_scan": ("Сканиране на QR код", "Scan QR code"),
"verify_scan_next": ("Сканиране на следващ код", "Scan the next code"),
"verify_scanner_unavailable": ("Скенерът идва с Google Play услугите — тук те липсват или скенерът още се изтегля. Опитайте отново след малко.", "The scanner comes with Google Play services — they’re missing here, or the scanner is still downloading. Try again in a moment."),
"verify_checking": ("Проверка…", "Checking…"),
"verify_valid": ("Валидна карта", "Valid card"),
"verify_invalid": ("Невалидна", "Invalid"),
"verify_reason_not_card": ("Това не е членска карта на читалището или кодът е подправен.", "This isn’t a membership card of the community centre, or the code has been tampered with."),
"verify_reason_expired": ("Кодът е изтекъл — членът да отвори картата отново.", "The code has expired — the member should open the card again."),
"verify_reason_not_member": ("Членът вече не ползва електронната карта (оттеглено съгласие или отписан).", "The member no longer uses the electronic card (consent withdrawn or membership ended)."),
"verify_reason_unknown_key": ("Непознат ключ — свържете се с интернет, за да опресните ключовете.", "Unknown key — connect to the internet to refresh the keys."),
"verify_keys_expired_title": ("Не може да се провери без интернет", "Can’t check offline"),
"verify_live_code": ("Жив код", "Live code"),
"verify_offline_pass": ("Офлайн пропуск, издаден %1$s", "Offline pass issued %1$s"),
"verify_checked_online": ("Проверено онлайн · регистър към %1$s", "Checked online · register as of %1$s"),
"verify_checked_online_plain": ("Проверено онлайн — текущото състояние", "Checked online — current status"),
"verify_checked_offline": ("Проверено без интернет · данни към %1$s", "Checked offline · data as of %1$s"),
"verify_pass_caution": ("Пропускът може да е снимка на екрана — сравнете името с човека, при съмнение поискайте документ.", "A pass can be a screenshot — compare the name with the person and ask for an ID if in doubt."),
"verify_dues_paid": ("Внос: платен за %1$d", "Dues: paid for %1$d"),
"verify_dues_unpaid": ("Внос: неплатен за %1$d", "Dues: not paid for %1$d"),
"verify_logout": ("Изход от проверката", "Sign out of checking"),
"verify_logout_title": ("Изход от проверката?", "Sign out of checking?"),
"verify_logout_text": ("Достъпът и ключовете ще бъдат изтрити от телефона. За нов вход е нужен кодът за проверка.", "The access and keys will be removed from this phone. You’ll need the check code to sign in again."),
}
S.update(_MEMBER_CARD_2)
# Вълна 37 „member“: членската карта със свой вид (зелено и злато, розетка), обръщане към QR кода,
# членският внос като печати по години, „За членове“ под картата и „Покани приятел“.
_W37_MEMBER = {
"member_card_number": ("Член № %1$s", "Member no. %1$s"),
"member_since_year": ("Член от %1$d г.", "Member since %1$d"),
"member_since_first_year": ("първа година", "first year"),
"member_card_show_qr": ("Покажи QR кода", "Show QR code"),
"member_card_show_front": ("Покажи лицето на картата", "Show the front of the card"),
"member_card_flip_hint": ("Докосни картата, за да я обърнеш", "Tap the card to turn it over"),
"member_card_back_title": ("QR код за проверка", "QR code for checking"),
"member_stamp_paid": ("Платено", "Paid"),
"member_stamp_unpaid": ("Неплатено", "Not paid"),
"member_stamp_due": ("до %1$s", "by %1$s"),
"member_stamp_cd_paid": ("%1$d: платено", "%1$d: paid"),
"member_stamp_cd_paid_on": ("%1$d: платено на %2$s", "%1$d: paid on %2$s"),
"member_stamp_cd_due": ("%1$d: още не е платено, срокът е до %2$s", "%1$d: not paid yet, the deadline is %2$s"),
"member_stamp_cd_overdue": ("%1$d: неплатено, срокът е минал", "%1$d: not paid, the deadline has passed"),
"member_stamp_details": ("Покажи подробности", "Show details"),
"member_stamp_how_to_pay": ("Покажи как да платя", "Show how to pay"),
"members_corner_title": ("За членове", "For members"),
"members_corner_messages": ("Съобщения за членове", "Messages for members"),
"members_corner_events": ("Предстоящи събития", "Upcoming events"),
"members_corner_all_messages": ("Всички съобщения", "All messages"),
"member_invite_title": ("Покани приятел да стане член", "Invite a friend to become a member"),
"member_invite_text": ("Читалището живее с членовете си. Сподели връзката към заявлението — в съобщението няма нищо лично.", "The community centre lives through its members. Share the link to the application — there’s nothing personal in the message."),
"member_invite_share": ("Покани приятел", "Invite a friend"),
"member_invite_fill_here": ("Попълни заявление тук", "Fill in the application here"),
"member_invite_share_title": ("Стани член на читалището", "Become a member of the community centre"),
"member_invite_share_text": ("Ела в читалище „Васил Левски – 1922“ в Яворец! Заявлението за членство е тук: %1$s", "Join the community centre “Vasil Levski – 1922” in Yavorets! The membership application is here: %1$s"),
}
_W37_MEMBER_P = {
"member_years": (("%1$d година", "%1$d години"), ("%1$d year", "%1$d years")),
}
S.update(_W37_MEMBER)
P.update(_W37_MEMBER_P)

# Вълна 37 (входове): членската карта на един допир извън „Моето“ — бързо действие на „Начало“,
# пряк път на иконата и плочка в бързите настройки (само надписът, без име и номер); и редът за
# служителите в „Настройки“ към „Проверка на членска карта“.
_W37_ENTRY = {
"qa_member_card": ("Членска карта", "Membership card"),
"shortcut_member_card": ("Членска карта", "Membership card"),
"shortcut_member_card_long": ("Моята членска карта", "My membership card"),
"tile_member_card_label": ("Членска карта", "Membership card"),
"tile_member_card_subtitle": ("Покажи QR кода", "Show the QR code"),
"tile_member_card_subtitle_add": ("Влез като член", "Member sign-in"),
"settings_staff": ("За служителите на читалището", "For community centre staff"),
"settings_staff_verify": ("Проверка на членска карта", "Membership card check"),
"settings_staff_verify_out": ("Вход с код от администратора", "Sign in with a code from the administrator"),
"settings_staff_verify_in": ("Влязъл служител · Сканирай карта", "Staff signed in · Scan a card"),
}
S.update(_W37_ENTRY)
# Вълна 37 „hub“: „Моето“ според това кой е човекът — читател на библиотеката, член на читалището,
# и двете (картите като в портфейл) или никое (трите врати); редът за вноса, „Сканирай карта“ за
# служителите и поканата за другата карта.
_W37_HUB = {
"hub37_library": ("Библиотека", "Library"),
"hub37_centre": ("Читалище", "Community centre"),
"hub37_wallet_switch": ("Покажи другата карта", "Show the other card"),
"hub37_wallet_front": ("Отпред: %1$s", "In front: %1$s"),
"hub37_library_status": ("Читател на библиотеката · статус и валидност", "Library reader · status and validity"),
"hub37_dues_until": ("Вносът за %1$d — до %2$s", "Dues for %1$d — by %2$s"),
"hub37_show_qr": ("Покажи QR кода", "Show the QR code"),
"hub37_dues_desc": ("Сума, срок и как да платиш", "Amount, deadline and how to pay"),
"hub37_member_loading": ("Зареждаме членската карта…", "Loading your membership card…"),
"hub37_scan_title": ("Сканирай карта", "Scan a card"),
"hub37_scan_desc": ("Проверка на членска карта на читалището", "Check a community centre membership card"),
"hub37_door_library_title": ("Чета в библиотеката", "I read at the library"),
"hub37_door_library_desc": ("Читателската карта, сроковете и удължаване", "Your library card, due dates and renewals"),
"hub37_door_member_title": ("Член съм на читалището", "I’m a member of the community centre"),
"hub37_door_member_desc": ("Членската карта с QR код и членският внос", "Your membership card with QR code, and dues"),
"hub37_door_join_title": ("Искам да стана член", "I want to become a member"),
"hub37_door_join_desc": ("Танци, песни, клубове — заявление за членство", "Dance, song, clubs — apply for membership"),
"hub37_hint_member": ("Член си и на читалището? Добави членската си карта", "Also a member of the community centre? Add your membership card"),
"hub37_hint_reader": ("Четеш и в библиотеката? Влез с читателската си карта", "Do you also read at the library? Sign in with your library card"),
"hub37_hint_add_card": ("Добави карта", "Add card"),
"hub37_hint_dismiss": ("Скрий поканата", "Hide this suggestion"),
}
S.update(_W37_HUB)
# Вълна 38 „widget“: уиджетът „Моята карта“ — най-близкият срок и баркодът / QR кодът с едно докосване.
# Само състояние и дата (началният екран се вижда от всеки): без номер, име, заглавие и брой книги.
_W38_WIDGET = {
"mycard_widget_label": ("Моята карта", "My card"),
"mycard_widget_description": ("Най-близкият срок и баркодът или QR кодът ти — с едно докосване", "Your nearest due date and your barcode or QR code — one tap away"),
"mycard_widget_barcode": ("Баркод", "Barcode"),
"mycard_widget_qr": ("QR код", "QR code"),
"mycard_widget_due": ("Връщане до %1$s", "Return by %1$s"),
"mycard_widget_due_compact": ("До %1$s · %2$s", "By %1$s · %2$s"),
"mycard_widget_due_short": ("до %1$s · %2$s", "by %1$s · %2$s"),
"mycard_widget_due_tiny": ("до %1$s", "by %1$s"),
"mycard_widget_today": ("Срокът за връщане е днес", "Due back today"),
"mycard_widget_overdue": ("Срокът изтече на %1$s", "Was due %1$s"),
"mycard_widget_overdue_compact": ("Просрочено · %1$s", "Overdue · %1$s"),
"mycard_widget_overdue_tiny": ("изтекъл", "overdue"),
"mycard_widget_none": ("Няма заети книги", "No books on loan"),
"mycard_widget_undated": ("Заетите книги са без срок", "No due date on your books"),
"mycard_widget_unknown": ("Сроковете още не са заредени", "Due dates not loaded yet"),
"mycard_widget_locked": ("Сроковете се виждат след отключване", "Unlock to see your due dates"),
"mycard_widget_locked_short": ("Сроковете са скрити", "Due dates are hidden"),
"mycard_widget_saved": ("Запазена на телефона", "Saved on this phone"),
"mycard_widget_guest": ("Влез или запази картата си в „Моето“ и баркодът е на едно докосване.", "Sign in or save your card in “My library” to open your barcode in one tap."),
"mycard_widget_guest_short": ("Добави картата си в „Моето“", "Add your card in “My library”"),
"mycard_widget_guest_button": ("Към „Моето“", "Add a card"),
"mycard_widget_cd_library": ("Читателска карта. %1$s. Отваря баркода.", "Library card. %1$s. Opens the barcode."),
"mycard_widget_cd_member": ("Членска карта на читалището. Отваря QR кода.", "Community centre membership card. Opens the QR code."),
"mycard_widget_preview_due": ("До 15 октомври · остават 3 дни", "By 15 October · 3 days left"),
"settings_widget_card_add": ("Добави „Моята карта“", "Add “My card”"),
"settings_widget_card_add_desc": ("Най-близкият срок и картата с едно докосване — без име и номер на началния екран", "Your nearest due date and your card one tap away — no name or number on the home screen"),
}
_W38_WIDGET_P = {
"mycard_widget_days": (("%1$d ден", "%1$d дни"), ("%1$d day", "%1$d days")),
"mycard_widget_days_ago": (("преди %1$d ден", "преди %1$d дни"), ("%1$d day ago", "%1$d days ago")),
}
S.update(_W38_WIDGET)
P.update(_W38_WIDGET_P)

# Вълна 38 „hub“: едно изречение за валидността на читателската карта, „Докосни за QR кода“ под
# членската, вносът със сумата и малката карта под лентата при превъртане.
_W38_HUB = {
"hub38_tap_for_qr": ("Докосни за QR кода", "Tap for the QR code"),
"hub38_valid": ("Валидна", "Valid"),
"hub38_valid_until": ("Валидна до %1$s", "Valid until %1$s"),
"hub38_expires_today": ("Изтича днес", "Expires today"),
"hub38_expires_tomorrow": ("Изтича утре", "Expires tomorrow"),
"hub38_expired": ("Изтекла", "Expired"),
"hub38_expired_on": ("Изтекла на %1$s", "Expired on %1$s"),
"hub38_suspended": ("Спряна от библиотеката", "Suspended by the library"),
"hub38_how_to_renew": ("Как се подновява", "How to renew"),
"hub38_renew_note": ("Читателската карта се подновява в библиотеката. Попитай какво е нужно, преди да дойдеш.", "Your library card is renewed at the library. Ask what you need before you come."),
"hub38_renew_subject": ("Подновяване на читателска карта", "Renewing a library card"),
"hub38_dues_amount": ("%1$s · виж как да платиш", "%1$s · see how to pay"),
}
_W38_HUB_P = {
"hub38_expires_in": (("Изтича след %1$d ден", "Изтича след %1$d дни"), ("Expires in %1$d day", "Expires in %1$d days")),
}
S.update(_W38_HUB)
P.update(_W38_HUB_P)

# Вълна 39 „ui“: разговорът с ЯВОРА и BgGPT. ЯВОРА говори на „вие“, както на сайта; Настройки и входовете — на „ти“,
# както останалото приложение. Надписите за изкуствения интелект и Уикипедия са условие на INSAIT и на лиценза.
_W39_YAVORA = {
"yavora_title": ("ЯВОРА", "YAVORA"),
"yavora_new": ("Нов разговор", "New conversation"),
"yavora_subtitle": ("отговаря от данните на сайта и каталога", "answers from the website and the catalogue"),
"yavora_subtitle_ai": ("отговаря от данните на сайта, а при нужда — с %1$s", "answers from the website and, when needed, with %1$s"),
"yavora_engine_bggpt": ("BgGPT", "BgGPT"),
"yavora_engine_claude": ("Claude", "Claude"),
"yavora_engine_bggpt_maker": ("BgGPT на INSAIT", "INSAIT’s BgGPT"),
"yavora_engine_claude_maker": ("Claude на Anthropic", "Anthropic’s Claude"),
"yavora_greeting": ("Здравейте! Аз съм ЯВОРА — помощникът на читалището. Отговарям само с истински данни от сайта и библиотечния каталог; каквото не зная, ще си призная.", "Hello! I am YAVORA, the community centre’s assistant. I answer only with real information from the website and the library catalogue; if I don’t know something, I will say so."),
"yavora_greeting_try": ("Попитайте ме например:", "For example, ask me:"),
"yavora_greeting_ai": ("Ако отговорът ми не стига, под него натиснете „Попитай %1$s“ — изкуствен интелект, който чете сайта, а при нужда и Уикипедия.", "If my answer isn’t enough, tap “Ask %1$s” below it — an artificial intelligence that reads the website and, if needed, Wikipedia."),
"yavora_greeting_ai_claude": ("Ако отговорът ми не стига, под него натиснете „Попитай %1$s“ — изкуствен интелект, който чете сайта, а при нужда Уикипедия и интернет.", "If my answer isn’t enough, tap “Ask %1$s” below it — an artificial intelligence that reads the website and, if needed, Wikipedia and the internet."),
"yavora_language_note": ("ЯВОРА разбира въпроси на български и отговаря на български.", "YAVORA understands questions in Bulgarian and answers in Bulgarian."),
"yavora_input_hint": ("Попитайте ме нещо…", "Ask me something…"),
"yavora_input_label": ("Вашият въпрос", "Your question"),
"yavora_searching": ("Търся…", "Searching…"),
"yavora_you": ("Вие: %1$s", "You: %1$s"),
# Собствените отговори
"yavora_hello": ("Здравейте! С какво да помогна? Мога да намеря книга, проява по дата или нещо от историята на Яворец.", "Hello! How can I help? I can find a book, an event by date or something from the history of Yavorets."),
"yavora_how_are_you": ("Добре съм, благодаря! С какво да помогна?", "I’m well, thank you! How can I help?"),
"yavora_thanks": ("Моля! Ако потрябва още нещо — питайте.", "You’re welcome! If you need anything else, just ask."),
"yavora_goodbye": ("Довиждане! Заповядайте и в читалището — вратите са отворени.", "Goodbye! Do visit the community centre — the doors are open."),
"yavora_help": ("Аз съм ЯВОРА — помощникът на читалището. Не съм изкуствен интелект: отговарям само с това, което наистина е на сайта и в библиотечния каталог.", "I am YAVORA, the community centre’s assistant. I am not an artificial intelligence: I answer only with what is really on the website and in the library catalogue."),
"yavora_help_quick": ("Бързи справки", "Quick facts"),
"yavora_help_quick_desc": ("часове, адрес, членство, председател — с източник", "opening hours, address, membership, chairperson — with the source"),
"yavora_help_books": ("Книги", "Books"),
"yavora_help_books_desc": ("„детски книги“, „нови книги“, „налични от Вазов“", "“детски книги” (children’s books), “нови книги” (new books), “налични от Вазов” (available by Vazov)"),
"yavora_help_events": ("Прояви по дата", "Events by date"),
"yavora_help_events_desc": ("„какво има този уикенд“, „през декември“, „кога е Коледа“", "“какво има този уикенд” (this weekend), “през декември” (in December), “кога е Коледа” (when is Christmas)"),
"yavora_help_site": ("Всичко от сайта", "Everything on the website"),
"yavora_help_site_desc": ("история, архив, новини, документи", "history, archive, news, documents"),
"yavora_events_none": ("За „%1$s“ в календара на читалището няма обявени прояви.", "No events are announced in the centre’s calendar for “%1$s”."),
"yavora_events_upcoming": ("Най-близките предстоящи:", "The nearest upcoming events:"),
"yavora_events_past": ("Календарът за следващата година още не е публикуван — ето какво имаше %1$s %2$d г.:", "Next year’s calendar hasn’t been published yet — here is what was on in %2$d (“%1$s”):"),
"yavora_events_calendar": ("Културен календар", "Calendar of events"),
"yavora_when_is": ("%1$s — %2$s", "%1$s — %2$s"),
"yavora_when_was": ("%1$s беше на %2$s", "%1$s was on %2$s"),
"yavora_when_undated": ("%1$s е в календара на читалището, но без точна дата.", "%1$s is in the centre’s calendar, but without an exact date."),
"yavora_books_all": ("Книги", "Books"),
"yavora_books_children": ("Детски книги", "Children’s books"),
"yavora_books_local": ("Краеведски книги", "Local history books"),
"yavora_books_reference": ("Справочни издания", "Reference books"),
"yavora_books_newest": ("Най-новите постъпления", "Latest arrivals"),
"yavora_books_only_available": ("само наличните", "available only"),
"yavora_books_author": ("от „%1$s“", "by “%1$s”"),
"yavora_books_none": ("%1$s — в каталога не открих такива.", "%1$s — I found none in the catalogue."),
"yavora_books_found": ("%1$s в каталога: %2$s, %3$s, от тях %4$s.", "%1$s in the catalogue: %2$s, %3$s, of which %4$s."),
"yavora_books_found_only": ("%1$s в каталога: %2$s, %3$s.", "%1$s in the catalogue: %2$s, %3$s."),
"yavora_books_catalog": ("Електронен каталог", "Library catalogue"),
"yavora_near": ("Най-близкото до въпроса, което намерих на сайта:", "The closest to your question that I found on the website:"),
"yavora_results": ("Намерих %1$s за „%2$s“. Най-близко до въпроса:", "I found %1$s for “%2$s”. The closest matches:"),
"yavora_results_both": ("%1$s и %2$s", "%1$s and %2$s"),
"yavora_show_all": ("Покажи всички", "Show all"),
"yavora_open_search": ("Всички резултати за „%1$s“ са в търсенето.", "All results for “%1$s” are in the search."),
"yavora_nothing": ("Не открих нищо за „%1$s“. Опитайте с друга дума — разбирам само каквото наистина има на сайта.", "I found nothing for “%1$s”. Try another word — I only understand what is really on the website."),
"yavora_failed": ("Нещо се обърка при търсенето. Опитайте пак или потърсете направо.", "Something went wrong while searching. Try again or use the search."),
# Предложението и условията
"yavora_ask_ai": ("Попитай %1$s", "Ask %1$s"),
"yavora_offer_title": ("Не е това, което търсите?", "Not what you were looking for?"),
"yavora_offer_text": ("BgGPT ще прочете новините и страниците на сайта, а ако отговорът не е там — и Уикипедия.", "BgGPT will read the news and pages of the website and, if the answer isn’t there, Wikipedia."),
"yavora_offer_text_claude": ("Claude ще прочете новините и страниците на сайта, а ако отговорът не е там — Уикипедия и интернет.", "Claude will read the news and pages of the website and, if the answer isn’t there, Wikipedia and the internet."),
"yavora_offer_small": ("Питахте за друго?", "Did you mean something else?"),
"yavora_consent_title": ("Преди първия въпрос", "Before the first question"),
"yavora_consent_text": ("Ще отговори изкуствен интелект — BgGPT 4 на INSAIT, създаден върху модела Gemma на Google.", "An artificial intelligence will answer — BgGPT 4 by INSAIT, built on Google’s Gemma model."),
"yavora_consent_text_claude": ("Ще отговори изкуствен интелект — Claude на Anthropic (САЩ). Когато той не е достъпен, отговаря BgGPT 4 на INSAIT, създаден върху модела Gemma на Google.", "An artificial intelligence will answer — Claude by Anthropic (USA). When it isn’t available, BgGPT 4 by INSAIT answers, built on Google’s Gemma model."),
"yavora_consent_1": ("Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия.", "Your question, up to two earlier questions and excerpts from our website are sent. If the answer isn’t there, we look the topic up in Wikipedia."),
"yavora_consent_1_claude": ("Изпращат се въпросът ви, до два предишни въпроса и откъси от нашия сайт. Ако отговорът не е там, търсим темата в Уикипедия и в интернет.", "Your question, up to two earlier questions and excerpts from our website are sent. If the answer isn’t there, we look the topic up in Wikipedia and on the internet."),
"yavora_consent_kept_claude": ("Anthropic съхранява въпросите и отговорите в САЩ, обикновено до 30 дни, и не обучава модела с тях.", "Anthropic stores questions and answers in the USA, usually for up to 30 days, and does not train the model on them."),
"yavora_consent_2": ("Не пишете имена, телефони, ЕГН и здравни данни.", "Don’t write names, phone numbers, personal ID numbers (EGN) or health information."),
"yavora_consent_3": ("Може да сгреши. Проверете по посочения източник.", "It can make mistakes. Check against the source shown."),
"yavora_consent_4": ("После %1$s ще се включва сам, когато аз нямам точен отговор. Може да го изключите.", "After that %1$s will step in by itself when I don’t have an exact answer. You can turn this off."),
"yavora_consent_check": ("На поне 14 години съм и приемам общите условия на BgGPT.", "I am at least 14 years old and I accept the BgGPT terms of use."),
"yavora_consent_check_claude": ("На поне 18 години съм. Съгласявам се Claude да обработва въпросите ми и приемам общите условия на BgGPT.", "I am at least 18 years old. I agree to Claude processing my questions and I accept the BgGPT terms of use."),
"yavora_consent_only_bggpt": ("Само BgGPT (от 14 години)", "BgGPT only (from age 14)"),
"yavora_consent_terms": ("Общи условия на BgGPT", "BgGPT terms of use"),
"yavora_consent_accept": ("Приемам и питам", "Accept and ask"),
"yavora_consent_decline": ("Не, благодаря", "No, thank you"),
"yavora_consent_error": ("Отбележете, че приемате условията.", "Tick the box to accept the terms."),
"yavora_auto": ("%1$s се включва сам", "%1$s steps in by itself"),
# Отговорът на изкуствения интелект
"yavora_step_site": ("%1$s чете сайта…", "%1$s is reading the website…"),
"yavora_step_deep": ("Обмислям по-задълбочено…", "Thinking it through…"),
"yavora_step_wiki": ("Търся в Уикипедия…", "Searching Wikipedia…"),
"yavora_step_web": ("Търся в интернет…", "Searching the internet…"),
"yavora_step_write": ("Пиша отговора…", "Writing the answer…"),
"yavora_ai_tag": ("Изкуствен интелект · BgGPT 4", "Artificial intelligence · BgGPT 4"),
"yavora_ai_tag_claude": ("Изкуствен интелект · Claude", "Artificial intelligence · Claude"),
"yavora_ai_wiki": ("На нашия сайт няма отговор. Това е от Уикипедия:", "There is no answer on our website. This is from Wikipedia:"),
"yavora_ai_web": ("На нашия сайт няма отговор. Това е намерено в интернет — проверете източника:", "There is no answer on our website. This was found on the internet — please check the source:"),
"yavora_ai_sources": ("Откъде е отговорът", "Where the answer comes from"),
"yavora_ai_note_site": ("Създадено от %1$s по текстове от сайта. Може да съдържа грешки.", "Created by %1$s from texts on the website. It may contain mistakes."),
"yavora_ai_note_wiki": ("Създадено от %1$s по текстове от Уикипедия (CC BY-SA). Може да съдържа грешки.", "Created by %1$s from Wikipedia texts (CC BY-SA). It may contain mistakes."),
"yavora_ai_note_web": ("Създадено от %1$s по текстове от посочените страници. Може да съдържа грешки.", "Created by %1$s from texts on the pages shown. It may contain mistakes."),
"yavora_ai_not_found_article": ("Не открих сигурен отговор на този въпрос. Може да потърсите темата в Уикипедия:", "I didn’t find a reliable answer to this question. You can look the topic up in Wikipedia:"),
"yavora_ai_not_found_near": ("Не съм сигурен в отговора. Най-вероятно той е тук:", "I’m not sure of the answer. It is most likely here:"),
"yavora_ai_also_wiki": ("Потърсете и в Уикипедия: %1$s", "Look it up in Wikipedia too: %1$s"),
"yavora_ai_not_found": ("Не открих сигурен отговор на този въпрос. Най-добре попитайте читалището.", "I didn’t find a reliable answer to this question. It’s best to ask the community centre."),
"yavora_ai_contacts": ("Контакти и телефони", "Contacts and phone numbers"),
"yavora_ai_offline": ("Няма връзка с изкуствения интелект. Опитайте пак след малко.", "Can’t reach the artificial intelligence. Please try again shortly."),
"yavora_ai_busy": ("Изкуственият интелект е зает в момента. Опитайте пак след минута.", "The artificial intelligence is busy right now. Please try again in a minute."),
"yavora_ai_server": ("Изкуственият интелект не отговаря в момента. Опитайте пак след малко.", "The artificial intelligence isn’t responding right now. Please try again shortly."),
"yavora_ai_retry": ("Опитай пак", "Try again"),
"yavora_ai_personal": ("Във въпроса има лични данни (телефон, имейл или номер). Не е изпратено нищо — напишете го без тях.", "Your question contains personal data (a phone number, e-mail or ID number). Nothing was sent — please write it without them."),
"yavora_ai_outdated": ("Изкуственият интелект вече е с нови условия. Обновете приложението, за да ги приемете.", "The artificial intelligence now has new terms. Update the app to accept them."),
# Докладване (изискване на Google Play — в самото приложение)
"yavora_report": ("Докладвай отговора", "Report this answer"),
"yavora_reported": ("Отговорът е докладван", "Answer reported"),
"yavora_report_question": ("Какво не е наред с отговора?", "What is wrong with the answer?"),
"yavora_report_wrong": ("Грешен е", "It is wrong"),
"yavora_report_offensive": ("Обиден или вреден е", "It is offensive or harmful"),
"yavora_report_other": ("Друго", "Something else"),
"yavora_report_sent_data": ("До читалището се изпращат само въпросът ви, отговорът, откъде е той, кой изкуствен интелект го е написал и избраната причина.", "Only your question, the answer, where it came from, which artificial intelligence wrote it and the reason you choose are sent to the community centre."),
"yavora_report_sending": ("Изпращане…", "Sending…"),
"yavora_report_thanks": ("Благодарим! Докладът е изпратен до читалището.", "Thank you! Your report has been sent to the community centre."),
"yavora_report_offline": ("Няма връзка. Докладът не е изпратен.", "No connection. The report was not sent."),
"yavora_report_unavailable": ("Докладът не можа да се изпрати оттук. Може да го изпратите с имейл до читалището — текстът е готов, вие го преглеждате и изпращате.", "The report couldn’t be sent from here. You can e-mail it to the community centre — the text is ready, and you review and send it yourself."),
"yavora_report_email": ("Изпрати с имейл", "Send by e-mail"),
"yavora_report_email_subject": ("Доклад за отговор на изкуствения интелект в ЯВОРА", "Report about an artificial intelligence answer in YAVORA"),
"yavora_report_email_body": ("Причина: %1$s\n\nВъпрос: %2$s\n\nОтговор: %3$s\n\nОтговорът е от: %4$s\n\nНаписан от: %5$s", "Reason: %1$s\n\nQuestion: %2$s\n\nAnswer: %3$s\n\nThe answer is from: %4$s\n\nWritten by: %5$s"),
"yavora_report_from_site": ("сайта", "the website"),
"yavora_report_from_wiki": ("Уикипедия", "Wikipedia"),
"yavora_report_from_web": ("интернет", "the internet"),
"yavora_report_close": ("Готово", "Done"),
# Входовете и настройките
"yavora_entry": ("Попитай ЯВОРА", "Ask YAVORA"),
"yavora_entry_desc": ("Помощникът на читалището отговаря на въпроси", "The community centre’s assistant answers questions"),
"yavora_entry_query": ("Попитай ЯВОРА: „%1$s“", "Ask YAVORA: “%1$s”"),
"settings_yavora_auto_desc": ("Когато ЯВОРА няма точен отговор, пита %1$s (изкуствен интелект), без да натискаш бутона.", "When YAVORA has no exact answer, it asks %1$s (artificial intelligence) without you tapping the button."),
"settings_yavora_withdraw": ("Оттегли съгласието за BgGPT", "Withdraw consent for BgGPT"),
"settings_yavora_withdraw_both": ("Оттегли съгласието за Claude и BgGPT", "Withdraw consent for Claude and BgGPT"),
"settings_yavora_withdraw_desc": ("Въпросите ти спират да се изпращат. ЯВОРА отговаря и без изкуствен интелект, а преди следващо питане ще поиска съгласие отново.", "Your questions stop being sent. YAVORA works without artificial intelligence and will ask for consent again before the next use."),
"settings_yavora_withdrawn": ("Съгласието за изкуствения интелект е оттеглено", "Consent for the artificial intelligence withdrawn"),
}
_W39_YAVORA_P = {
"yavora_events_found": (("%2$s има една проява:", "%2$s има %1$d прояви:"), ("“%2$s”: there is one event:", "“%2$s”: there are %1$d events:")),
"yavora_titles": (("%1$d заглавие", "%1$d заглавия"), ("%1$d title", "%1$d titles")),
"yavora_available": (("%1$d наличен", "%1$d налични"), ("%1$d available", "%1$d available")),
"yavora_found_books": (("%1$d книга", "%1$d книги"), ("%1$d book", "%1$d books")),
"yavora_found_pages": (("%1$d материал от сайта", "%1$d материала от сайта"), ("%1$d item from the website", "%1$d items from the website")),
}
S.update(_W39_YAVORA)
P.update(_W39_YAVORA_P)

# Вълна 40 „известие в 8:00“: празници и имени дни. Самите текстове на известията са в shared
# (DayNoticeTexts) — тук са каналът, бутоните, листът за деня и настройките.
_W40_NOTIF = {
"channel_holidays": ("Празници и имени дни", "Holidays and name days"),
"channel_holidays_desc": ("Сутринта в 8:00: кой празник е днес и кой има имен ден", "At 8:00 in the morning: today’s holiday and who has a name day"),
"notif_day_send": ("Изпрати честитка", "Send a card"),
"notif_day_about": ("За празника", "About the holiday"),
"notif_day_about_quiet": ("За деня", "About the day"),
"notif_day_names": ("Всички имена", "All names"),
"day_names_title": ("Имен ден имат", "Name day"),
"day_names_title_feast": ("Имен ден · %1$s", "Name day · %1$s"),
"day_also": ("На тази дата е и %1$s.", "This date is also %1$s."),
"notice_group": ("Празници и имени дни", "Holidays and name days"),
"notice_holidays": ("Празници", "Holidays"),
"notice_holidays_desc": ("Сутринта в 8:00 в деня на празника", "At 8:00 in the morning on the day itself"),
"notice_name_days": ("Имени дни", "Name days"),
"notice_name_days_desc": ("Сутринта в 8:00 — кой празнува днес", "At 8:00 in the morning — who celebrates today"),
"notice_only_mine": ("Само за моите хора", "Only for my people"),
"notice_only_mine_desc": ("Известие за имен ден само ако празнува име от твоя списък", "A name day notification only if a name from your list celebrates"),
"notice_note": ("Известията се подготвят на телефона, без интернет и без да се изпращат данни. В дни на памет известието е без покана за честитка.", "These notifications are prepared on the phone, without the internet and without sending any data. On days of remembrance there is no invitation to send a card."),
"notice_people_title": ("Моите хора (%1$d от %2$d)", "My people (%1$d of %2$d)"),
"notice_people_empty": ("Добави поне едно име — докато списъкът е празен, известия за имени дни няма.", "Add at least one name — while the list is empty, there are no name day notifications."),
"notice_people_field": ("Име", "Name"),
"notice_people_hint": ("Само малкото име, напр. Стефан", "First name only, e.g. Stefan"),
"notice_people_found": ("Имен ден: %1$s", "Name day: %1$s"),
"notice_people_unknown": ("„%1$s“ няма имен ден в календара на приложението.", "“%1$s” has no name day in the app’s calendar."),
"notice_people_duplicate": ("„%1$s“ вече е в списъка.", "“%1$s” is already on the list."),
"notice_people_full": ("Списъкът е пълен — премахни име, за да добавиш друго.", "The list is full — remove a name to add another."),
"notice_people_add": ("Добави", "Add"),
"notice_people_remove": ("Премахни %1$s", "Remove %1$s"),
"notice_people_clear_confirm": ("Всички имена от „Моите хора“ ще бъдат премахнати от този телефон.", "All names in “My people” will be removed from this phone."),
"notice_people_private": ("Имената остават само на този телефон.", "The names stay on this phone only."),
}
S.update(_W40_NOTIF)
# Вълна 40 „card“: новите картички за честитка — етикетът на кутията с факта, кой празнува и редакторът
# (празник или имен ден, буквата). Самите текстове са в tools/greeting-art/texts (generate_greetings.py).
_W40_CARD = {
"greeting_fact_custom": ("ОБИЧАЯТ", "THE CUSTOM"),
"greeting_fact_feast": ("ПРАЗНИКЪТ", "THE FEAST"),
"greeting_fact_name": ("ИМЕТО", "THE NAME"),
"greeting_fact_season": ("СЕЗОНЪТ", "THE SEASON"),
# „Празнуват Стефан, Стефка, Стефания и други.“; само едно име — „Празнува Гаврил.“
"greeting_celebrate": ("Празнуват %1$s.", "Celebrating: %1$s."),
"greeting_celebrates_one": ("Празнува %1$s.", "Celebrating: %1$s."),
"greeting_and_others": ("и други", "and others"),
"greeting_kind_holiday": ("Празник", "Holiday"),
"greeting_kind_name_day": ("Имен ден", "Name day"),
"greeting_kind_season": ("Сезон", "Season"),
"greeting_letter": ("Буквата на картичката", "The letter on the card"),
# Без буква в рисунката, но с два слети именни дни: името решава кой от тях се честити.
"greeting_name_choice": ("За чие име е картичката", "Whose name the card is for"),
}
S.update(_W40_CARD)
# Вълна 42 „loans“: „Удължи всички“, срокът в календара на телефона и напомнянето, че читателската карта изтича.
_W42_LOANS = {
"renew_all": ("Удължи всички", "Renew all"),
"renew_all_confirm_text": ("За всяка книга изпращаме отделна заявка до библиотеката. Новият срок ще видиш тук, когато тя го потвърди.", "We send the library a separate request for each book. You’ll see the new due date here once the library confirms it."),
"renew_all_confirm_rest": ("Останалите ти книги не могат да се удължат сега.", "Your other books can’t be renewed right now."),
"renew_all_progress": ("Изпращаме заявки за удължаване: %1$d от %2$d", "Sending renewal requests: %1$d of %2$d"),
"renew_all_done": ("Всички заявки са приети", "All requests were accepted"),
"renew_all_partial": ("Не всички заявки са приети", "Not all requests were accepted"),
"renew_all_none": ("Няма приета заявка", "No request was accepted"),
"renew_all_no_answer": ("„%1$s“: не получихме отговор. Дръпни списъка надолу, за да видиш дали удължаването е заявено.", "“%1$s”: we got no answer. Pull the list down to see whether the renewal was requested."),
"renew_all_book": ("„%1$s“", "“%1$s”"),
"loan_calendar": ("Добави срока в календара", "Add due date to calendar"),
"loan_calendar_short": ("В календара", "To calendar"),
"loan_calendar_event": ("Да върна „%1$s“", "Return “%1$s”"),
"loan_calendar_note": ("Краен срок за връщане в: %1$s\nАко удължиш книгата, новият срок е в „Моите книги“ — тук датата не се променя сама.", "Due back at: %1$s\nIf you renew the book, the new due date is in “My books” — the date here doesn’t change on its own."),
"error_no_calendar": ("На този телефон няма приложение за календар.", "There’s no calendar app on this phone."),
"channel_reader_card": ("Читателска карта", "Library card"),
"channel_reader_card_desc": ("Напомняне 30 и 7 дни преди читателската карта да изтече", "A reminder 30 and 7 days before your library card expires"),
"notif_reader_card_title": ("Читателската карта изтича скоро", "Your library card expires soon"),
"notif_reader_card_text": ("Валидна е до %1$s. Виж как се подновява.", "It’s valid until %1$s. See how to renew it."),
"notif_reader_card_check_title": ("Провери срока на читателската карта", "Check when your library card expires"),
"notif_reader_card_check_text": ("По данни от %1$s е валидна до %2$s. Виж как се подновява.", "As of %1$s it was valid until %2$s. See how to renew it."),
"notif_public_reader_card": ("Напомняне от библиотеката", "A reminder from the library"),
}
_W42_LOANS_P = {
"renew_all_confirm_title": (("Удължаване на %1$d книга", "Удължаване на %1$d книги"), ("Renew %1$d book", "Renew %1$d books")),
"renew_all_requested": (
    ("Заявено е удължаване на %1$d книга. Библиотеката ще удължи срока при следващото обновяване на програмата си.", "Заявено е удължаване на %1$d книги. Библиотеката ще удължи сроковете при следващото обновяване на програмата си."),
    ("Renewal requested for %1$d book. The library will extend the due date when its library software next syncs.", "Renewal requested for %1$d books. The library will extend the due dates when its library software next syncs."),
),
"renew_all_renewed": (
    ("Удължен е срокът на %1$d книга. Новата дата е на картата ѝ.", "Удължени са сроковете на %1$d книги. Новите дати са на картите им."),
    ("%1$d book renewed. The new due date is on its card.", "%1$d books renewed. The new due dates are on their cards."),
),
# %2$s — заглавията
"renew_all_not_sent": (
    ("Без заявка остана %1$d книга: %2$s.", "Без заявка останаха %1$d книги: %2$s."),
    ("%1$d book still has no renewal request: %2$s.", "%1$d books still have no renewal request: %2$s."),
),
}
S.update(_W42_LOANS)
P.update(_W42_LOANS_P)
# Вълна 42 „hub“: разделите на „Моето“ и въртележката с корици.
_W42_HUB = {
"hub42_tab_today": ("Днес", "Today"),
"hub42_tab_reading": ("Четене", "Reading"),
"hub42_tab_profile": ("Профил", "Profile"),
"hub42_next_book": ("Следваща книга", "Next book"),
"hub42_previous_book": ("Предишна книга", "Previous book"),
# Броят на книгите в списъка; с думи е за екранния четец.
"hub42_all_count": ("Всички (%1$d)", "All (%1$d)"),
}
S.update(_W42_HUB)
# Вълна 44 „icons“: състоянието на бутона с отметката в „Документи“ (за екранния четец).
_W44_ICONS = {
"pdf_downloaded": ("Изтеглен", "Downloaded"),
}
S.update(_W44_ICONS)
# Вълна 48 „одит“: неуспешен запис при пълна памет, заключените лични екрани и ЯВОРА без данни или спряна.
_W48_AUDIT = {
"card_save_failed": ("Картата не е запазена. Провери свободното място на телефона и опитай отново.", "The card wasn’t saved. Check the free space on your phone and try again."),
"embroidery_delete_failed": ("Шевицата не е изтрита. Опитай отново.", "The pattern wasn’t deleted. Try again."),
"embroidery_save_failed": ("Шевицата не е запазена. Провери свободното място на телефона.", "The pattern wasn’t saved. Check the free space on your phone."),
"settings_not_saved": ("Промяната не е запазена. Провери свободното място на телефона.", "The change wasn’t saved. Check the free space on your phone."),
"unlock_hidden": ("Личните данни са скрити", "Personal details are hidden"),
"unlock_hub_desc": ("Името, номерът, сроковете и историята се показват след пръстов отпечатък, лице или ПИН-а на телефона.", "Your name, number, due dates and history appear after a fingerprint, face or your phone’s PIN."),
"unlock_hub_title": ("Личните екрани са заключени", "Personal screens are locked"),
"yavora_no_data": ("Данните от сайта още не са на телефона и сега не успях да ги изтегля. Проверете връзката и опитайте пак.", "The website’s data isn’t on your phone yet and I couldn’t download it just now. Check the connection and try again."),
"yavora_stop": ("Спри", "Stop"),
# Бутонът „Всички“ за екранния четец — какво отваря.
"all_news_cd": ("Всички новини", "All news"),
"all_events_cd": ("Всички събития", "All events"),
"all_author_books_cd": ("Всички книги от автора", "All books by this author"),
"book_details_all_cd": ("Всички библиографски данни", "All bibliographic details"),
"book_details_less_cd": ("По-малко библиографски данни", "Fewer bibliographic details"),
# Уиджетът, когато целият надпис („Отворено до 16:30“) не се събира до бутоните.
"widget_open_short": ("Отворено", "Open"),
"widget_closed_short": ("Затворено", "Closed"),
}
S.update(_W48_AUDIT)
_W48_AUDIT_P = {
"embroidery_stitches": (("%1$d бод", "%1$d бода"), ("%1$d stitch", "%1$d stitches")),
}
P.update(_W48_AUDIT_P)

def esc(s):
    s = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    s = s.replace("\\", "\\\\").replace("'", "\\'").replace('"', '\\"')
    s = s.replace("\n", "\\n")
    if s.startswith("@") or s.startswith("?"):
        s = "\\" + s
    return s

def render(idx):
    out = ['<?xml version="1.0" encoding="utf-8"?>', '<resources>']
    for k in sorted(S):
        v = S[k][idx]
        fmt = "%1$" in v or "%2$" in v
        attr = '' if fmt else ''
        out.append('    <string name="%s"%s>%s</string>' % (k, attr, esc(v)))
    for k in sorted(P):
        one, other = P[k][idx]
        out.append('    <plurals name="%s">' % k)
        out.append('        <item quantity="one">%s</item>' % esc(one))
        out.append('        <item quantity="other">%s</item>' % esc(other))
        out.append('    </plurals>')
    out.append('</resources>')
    return "\n".join(out) + "\n"

def write(path, idx):
    open(path, 'w', encoding='utf-8').write(render(idx))

import sys
import subprocess


def duplicate_keys():
    """Ключове, дадени повече от веднъж: в един речник или в два блока, слети в S (или P) с update/[]=."""
    import ast
    tree = ast.parse(open(__file__, encoding='utf-8').read())
    dicts = {}
    merged = {'S': ['S'], 'P': ['P']}
    direct = {'S': [], 'P': []}
    for node in tree.body:
        if isinstance(node, ast.Assign) and len(node.targets) == 1:
            t = node.targets[0]
            if isinstance(t, ast.Name) and isinstance(node.value, ast.Dict):
                dicts[t.id] = [(k.value, k.lineno) for k in node.value.keys if isinstance(k, ast.Constant)]
            elif isinstance(t, ast.Subscript) and isinstance(t.value, ast.Name) and t.value.id in direct:
                key = t.slice.value if type(t.slice).__name__ == 'Index' else t.slice  # Python < 3.9: ast.Index
                if isinstance(key, ast.Constant):
                    direct[t.value.id].append((key.value, t.lineno))
        elif isinstance(node, ast.Expr) and isinstance(node.value, ast.Call):
            f, args = node.value.func, node.value.args
            if (isinstance(f, ast.Attribute) and f.attr == 'update' and isinstance(f.value, ast.Name)
                    and f.value.id in merged and args and isinstance(args[0], ast.Name)):
                merged[f.value.id].append(args[0].id)
    problems = []
    for target, names in merged.items():
        seen = {}
        entries = [(name, k, line) for name in names for k, line in dicts.get(name, [])]
        entries += [(target + '[]', k, line) for k, line in direct[target]]
        for name, key, line in entries:
            if key in seen:
                problems.append('%s: „%s“ (ред %d в %s) вече е на ред %d в %s' % (target, key, line, name, seen[key][1], seen[key][0]))
            else:
                seen[key] = (name, line)
    return problems


dups = duplicate_keys()
if dups:
    print("ГРЕШКА: повторени ключове — по-късният текст би заменил тихо по-ранния:", file=sys.stderr)
    for d in dups:
        print("  " + d, file=sys.stderr)
    sys.exit(1)

keys = set(subprocess.run("grep -rhoE 'R\\.string\\.[a-zA-Z0-9_]+' app/src | sed 's/R.string.//' | sort -u", shell=True, capture_output=True, text=True).stdout.split())
keys.discard('app_name')
too_long = [k for k, v in S.items() if max(len(t.encode("utf-8")) for t in v) > 32000]
if too_long:
    raise SystemExit("Твърде дълъг низ (над 32 000 байта — aapt2 го реже): " + ", ".join(too_long))
missing = keys - set(S)
extra = set(S) - keys
print("missing:", sorted(missing))
print("unused:", sorted(extra))
base = 'app/src/main/res/'
if '--check' in sys.argv[1:]:
    # За CI: низ, поправен направо във файла (а не тук), би изчезнал при следващото генериране.
    stale = [path for path, idx in ((base + 'values/strings.xml', 0), (base + 'values-en/strings.xml', 1))
             if open(path, encoding='utf-8').read() != render(idx)]
    if missing or stale:
        print("ГРЕШКА: " + ", ".join(stale or ["липсващи низове"]) + " не отговаря на tools/generate_strings.py — промени низа тук и генерирай наново.", file=sys.stderr)
        sys.exit(1)
    print("Низовете отговарят на генератора.")
else:
    write(base + 'values/strings.xml', 0)
    write(base + 'values-en/strings.xml', 1)
