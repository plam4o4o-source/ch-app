# -*- coding: utf-8 -*-
# Генератор на данните за именните дни (shared/.../domain/occasion/NameDaysData.kt) от календара на
# imenata.com (tools/namedays-imenata.json — изтеглен и изчистен: празникът и всички имена за деня).
# Тук са кратките заглавия (bg, en) и главните имена (3–6, най-очакваните първи); останалите имена
# са след тях в реда на сайта. Изпълнение от корена: python3 tools/generate_namedays.py
import json
import re

SRC = "tools/namedays-imenata.json"
OUT = "shared/src/main/kotlin/org/chyavorec/domain/occasion/NameDaysData.kt"

# ключ (дата „ММ-ДД“ или id на подвижния) → (id, заглавие bg, заглавие en, главни имена)
C = {
"01-01": ("vasilovden", "Васильовден", "St Basil’s Day", "Васил Василка Веселин Весела Веселина"),
"01-02": ("silvestar", "Ден на св. Силвестър", "St Sylvester’s Day", "Силвестър Силвия Силвана Пламен Огнян"),
"01-04": ("sedemdeset_apostoli", "Събор на 70-те апостоли", "Synaxis of the Seventy Apostles", "Тихомир Тихомира Тихомирка"),
"01-05": ("zimen_krastovden", "Зимен Кръстовден", "Winter Cross Day", "Кръстьо Кръстана"),
"01-06": ("yordanovden", "Йордановден", "Epiphany", "Йордан Йорданка Божидар Богдан Боян Бояна"),
"01-07": ("ivanovden", "Ивановден", "St John’s Day", "Иван Иванка Ивайло Йоан Ваня Жана"),
"01-11": ("teodosiy", "Ден на св. Теодосий", "St Theodosius’ Day", "Теодосий Богдан Богдана"),
"01-12": ("tatyana", "Св. мъченица Татяна", "St Tatiana’s Day", "Татяна Таня Траяна"),
"01-14": ("nina", "Ден на св. Нина", "St Nina’s Day", "Нина Нино Адам Калчо"),
"01-15": ("gavriil_lesnovski", "Св. Гавриил Лесновски", "St Gabriel of Lesnovo", "Гаврил"),
"01-16": ("verigi_petar", "Веригите на св. апостол Петър", "St Peter’s Chains", "Ромил"),
"01-17": ("antonovden", "Антоновден", "St Anthony’s Day", "Антон Антония Антоанета Андон Тони Тоня"),
"01-18": ("atanasovden", "Атанасовден", "St Athanasius’ Day", "Атанас Атанаска Наско Таньо Тинка"),
"01-19": ("makariy", "Св. Макарий Египетски", "St Macarius of Egypt", "Макарий"),
"01-20": ("evtimiy", "Св. патриарх Евтимий", "St Euthymius of Tarnovo", "Евтим Евтимий Ефтим Евтимия"),
"01-21": ("maksim", "Св. Максим Изповедник", "St Maximus the Confessor", "Максим Валери Валерия Неофит"),
"01-22": ("timotey", "Св. апостол Тимотей", "St Timothy’s Day", "Тимотей Тимофей"),
"01-24": ("kseniya", "Ден на св. Ксения", "St Xenia’s Day", "Ксения Аксиния Оксана"),
"01-25": ("grigoriy", "Св. Григорий Богослов", "St Gregory the Theologian", "Григор Григорий Гриша"),
"01-26": ("ksenofont", "Св. Ксенофонт и Мария", "Sts Xenophon and Mary", "Живко Живка Зоя"),
"01-28": ("efrem", "Св. Ефрем Сирин", "St Ephrem the Syrian", "Ефрем"),
"02-01": ("trifonovden", "Трифоновден", "St Tryphon’s Day", "Трифон Трифонка Лозан Лозанка"),
"02-02": ("sretenie", "Сретение Господне", "Candlemas", "Сретен Радост Радослав Радослава Радостин Радостина"),
"02-03": ("simeonovden", "Симеоновден", "St Simeon’s Day", "Симеон Симона Симо Мони Моника"),
"02-05": ("agatia", "Ден на св. Агатия", "St Agatha’s Day", "Агата Агатия Добрин Добринка"),
"02-06": ("fotiy", "Ден на св. Фотий", "St Photius’ Day", "Светла Светлана Светослав Пламен Пламена Огнян"),
"02-09": ("nikifor", "Св. мъченик Никифор", "St Nicephorus’ Day", "Никифор"),
"02-10": ("haralampiy", "Харалампиевден", "St Charalambos’ Day", "Харалампи Харалампий Валентин Валентина"),
"02-13": ("zoya", "Св. Зоя и св. Евлогий", "Sts Zoe and Eulogius", "Зоя Евлоги Евлогий Евлогия"),
"02-14": ("valentin", "Св. Валентин", "St Valentine’s Day", "Валентин Валентина Валя Вальо"),
"02-21": ("evstatiy", "Ден на св. Евстатий", "St Eustathius’ Day", "Евстати Евстатий Евстатия"),
"03-01": ("evdokia", "Ден на св. Евдокия", "St Eudocia’s Day", "Евдокия Марта Мартин"),
"03-04": ("gerasim", "Св. Герасим Йордански", "St Gerasimus of the Jordan", "Герасим"),
"03-06": ("amoriyski_machenitsi", "Св. 42 мъченици в Амория", "Forty-Two Martyrs of Amorium", "Красимир Красимира Красен"),
"03-09": ("mladentsi", "Младенци", "Forty Martyrs’ Day", "Вивиан Вивиана"),
"03-10": ("galina", "Ден на св. Галина", "St Galina’s Day", "Галина Галя"),
"03-17": ("aleksiy", "Св. Алексий, човек Божий", "St Alexius’ Day", "Алекси Алексей Алексий Алеко Алекса"),
"03-19": ("hrisant_daria", "Св. Хрисант и Дария", "Sts Chrysanthus and Daria", "Дария Дарина Дарин Найден Найда"),
"03-21": ("yakov", "Св. Яков Изповедник", "St James the Confessor", "Яков"),
"03-23": ("lidia", "Св. мъченица Лидия", "St Lydia’s Day", "Лидия"),
"03-24": ("zahariy", "Ден на св. Захарий", "St Zachary’s Day", "Захари Захарина Зарко Хари"),
"03-25": ("blagoveshtenie", "Благовещение", "Annunciation", "Благой Блага Благовеста"),
"03-26": ("arhangel_gavriil", "Събор на архангел Гавриил", "Synaxis of Archangel Gabriel", "Гаврил Габриела Габриел Гавраил"),
"03-28": ("boyan", "Ден на св. Боян", "St Boyan’s Day", "Боян Бояна Бойко Бойка Албена Иларион"),
"04-01": ("maria_egipetska", "Св. Мария Египетска", "St Mary of Egypt", "Аврам"),
"04-06": ("metodiy", "Успение на св. Методий", "Repose of St Methodius", "Страхил"),
"04-14": ("martin", "Св. Мартин, папа Римски", "St Martin the Confessor", "Мартин Марти"),
"04-18": ("viktor", "Св. мъченик Виктор", "St Victor’s Day", "Виктор Виктория"),
"05-01": ("tamara", "Ден на св. Тамара", "St Tamara’s Day", "Тамара"),
"05-02": ("borisovden", "Борисовден", "St Boris’ Day", "Борис Борислав Борислава Боряна"),
"05-05": ("irina", "Ден на св. Ирина", "St Irene’s Day", "Ирина Ирена Мира Мирослав Мирослава"),
"05-06": ("gergyovden", "Гергьовден", "St George’s Day", "Георги Гергана Галя Ганка Гинка Генчо"),
"05-11": ("kiril_metodiy", "Св. св. Кирил и Методий", "Sts Cyril and Methodius’ Day", "Кирил Методий Методи Киро"),
"05-12": ("german", "Ден на св. Герман", "St Germanus’ Day", "Герман Герасим Искра Искрен"),
"05-21": ("konstantin_elena", "Св. св. Константин и Елена", "Sts Constantine and Helen’s Day", "Константин Костадин Елена Костадинка Елеонора"),
"05-30": ("emilia", "Ден на св. Емилия", "St Emilia’s Day", "Емилия"),
"06-05": ("dorotey", "Ден на св. Доротей", "St Dorotheus’ Day", "Доротея Доротей"),
"06-07": ("valeria", "Св. мъченица Валерия", "St Valeria’s Day", "Валери Валерия"),
"06-13": ("akilina", "Св. мъченица Акилина", "St Aquilina’s Day", "Асен Аспарух"),
"06-15": ("amos", "Св. пророк Амос", "Prophet Amos’ Day", "Августин"),
"06-24": ("enyovden", "Еньовден", "Midsummer Day", "Еньо Енчо Яна Янко Деян Деница"),
"06-29": ("petrovden", "Петровден", "Sts Peter and Paul’s Day", "Петър Павел Павлина Петрана Камен Кремена"),
"06-30": ("dvanadeset_apostoli", "Събор на 12-те апостоли", "Synaxis of the Twelve Apostles", "Апостол"),
"07-01": ("kozma_damyan_lyato", "Св. Козма и Дамян", "Sts Cosmas and Damian", "Дамян Кузман"),
"07-07": ("nedelya", "Ден на св. Неделя", "St Kyriaki’s Day", "Неделчо Недялка Недялко Неделина"),
"07-14": ("nikodim", "Св. Никодим Светогорец", "St Nicodemus the Hagiorite", "Орлин"),
"07-15": ("vladimir", "Св. княз Владимир", "St Vladimir’s Day", "Владимир Владимира"),
"07-16": ("yulia", "Ден на св. Юлия", "St Julia’s Day", "Юлия Юлиян"),
"07-17": ("marina", "Маринин ден", "St Marina’s Day", "Марина Марин Маринела Маринка"),
"07-20": ("ilinden", "Илинден", "St Elijah’s Day", "Илия Илиян Илияна Илко"),
"07-22": ("magdalina", "Св. Мария Магдалина", "St Mary Magdalene’s Day", "Магдалена Магда Мадлен Миглена"),
"07-25": ("uspenie_anna", "Успение на св. Анна", "Dormition of St Anne", "Анна Ани Анка Яна Добри"),
"07-31": ("evdokim", "Ден на св. Евдоким", "St Eudocimus’ Day", "Евдоким Дочо"),
"08-01": ("makavei", "Св. мъченици Макавеи", "Holy Maccabees", "Здравко Здравка Макавей"),
"08-11": ("suzana", "Ден на св. Сузана", "St Susanna’s Day", "Сузана Лиляна"),
"08-15": ("golyama_bogoroditsa", "Голяма Богородица", "Dormition of the Mother of God", "Мария Марияна Мариана Мариела Марио"),
"08-26": ("adrian_natalia", "Св. Адриан и Наталия", "Sts Adrian and Natalia’s Day", "Наталия Наташа Адриан Адриана"),
"08-30": ("aleksandar", "Ден на св. Александър", "St Alexander’s Day", "Александър Александра Александрина Алеко"),
"08-31": ("poyas", "Поясът на Богородица", "The Virgin’s Belt", "Гена Гено"),
"09-01": ("simeon_stalpnik", "Св. Симеон Стълпник", "St Simeon the Stylite", "Симеон Симона"),
"09-05": ("zahariy_elisaveta", "Св. Захарий и Елисавета", "Sts Zachary and Elizabeth", "Елисавета Елза Захари Изабела"),
"09-14": ("krastovden", "Кръстовден", "Holy Cross Day", "Кръстьо Кръстю Кръстина Кристина Ставри"),
"09-16": ("lyudmila", "Ден на св. Людмила", "St Ludmila’s Day", "Людмила Людмил"),
"09-17": ("vyara_nadezhda_lyubov", "Вяра, Надежда и Любов", "Sts Faith, Hope and Love", "Вяра Вера Надежда Любов"),
"09-25": ("efrosinia", "Ден на св. Евфросиния", "St Euphrosyne’s Day", "Ефросиния Сергей"),
"10-03": ("dionisiy", "Св. Дионисий Ареопагит", "St Dionysius the Areopagite", "Денис Денислав Денислава"),
"10-09": ("yakov_alfeev", "Св. апостол Яков Алфеев", "St James, son of Alphaeus", "Аврам"),
"10-14": ("petkovden", "Петковден", "St Petka’s Day", "Петко Петка Петя Параскева Пенка Пенко"),
"10-18": ("zlata", "Св. Злата Мъгленска", "St Zlata of Meglen", "Злата Златка Златко Златина Златан Лука"),
"10-26": ("dimitrovden", "Димитровден", "St Demetrius’ Day", "Димитър Димитрина Митко Димо Димана Митра"),
"10-27": ("nestor", "Св. мъченик Нестор", "St Nestor’s Day", "Нестор"),
"10-28": ("paraskeva", "Ден на св. Параскева", "St Paraskevi’s Day", "Лъчезар Лъчезара Параскева"),
"10-30": ("zinoviy", "Св. Зиновий и Зиновия", "Sts Zenobius and Zenobia", "Зорница Зорка Зоран Зорица"),
"11-01": ("kozma_damyan", "Св. Козма и Дамян", "Sts Cosmas and Damian", "Аргир"),
"11-08": ("arhangelovden", "Архангеловден", "Archangels’ Day", "Михаил Михаела Ангел Ангелина Гаврил Рафаил"),
"11-11": ("minovden", "Миновден", "St Menas’ Day", "Мина Минка Минчо Виктор Виктория"),
"11-14": ("filipovden", "Филиповден", "St Philip’s Day", "Филип Филка Фильо"),
"11-16": ("matey", "Св. апостол Матей", "St Matthew’s Day", "Матей Матю"),
"11-23": ("aleksandar_nevski", "Св. Александър Невски", "St Alexander Nevsky", "Александър Александра Сашо Сашка"),
"11-24": ("ekaterina", "Ден на св. Екатерина", "St Catherine’s Day", "Екатерина Катерина Катя Катрин"),
"11-25": ("kliment", "Св. Климент Охридски", "St Clement of Ohrid", "Климент Климентина"),
"11-26": ("stiliyan", "Ден на св. Стилиян", "St Stylianos’ Day", "Стилиян Стилияна Стелян Стела Щерян"),
"11-30": ("andreevden", "Андреевден", "St Andrew’s Day", "Андрей Андреа Андрея Първан Храбър"),
"12-04": ("varvara", "Ден на св. Варвара", "St Barbara’s Day", "Варвара Барбара"),
"12-05": ("savinden", "Савинден", "St Sabbas’ Day", "Сава Савка Слави Славка Станислав Венцислав"),
"12-06": ("nikulden", "Никулден", "St Nicholas’ Day", "Никола Николай Николина Нина Никол"),
"12-09": ("aninden", "Анинден", "St Anne’s Day", "Анна Ана Анелия Анета Аня Яна"),
"12-12": ("spiridon", "Ден на св. Спиридон", "St Spyridon’s Day", "Спиридон Спиро"),
"12-13": ("evgeniy", "Св. Евстратий и Евгений", "Sts Eustratius and Eugene", "Евгений Адам"),
"12-14": ("snezhana", "Св. мъченици Тирс и Левкий", "Sts Thyrsus and Leucius", "Снежана Снежа Снежка Снежи"),
"12-15": ("elevteriy", "Ден на св. Елевтерий", "St Eleutherius’ Day", "Свобода"),
"12-17": ("daniil", "Св. пророк Даниил", "Prophet Daniel’s Day", "Даниел Даниела Данаил Дани"),
"12-20": ("ignazhden", "Игнажден", "St Ignatius’ Day", "Игнат Огнян Огняна Пламен Пламена Искра"),
"12-21": ("yuliania", "Ден на св. Юлиания", "St Juliana’s Day", "Юлиана Юлияна Юлиян Юлиан"),
"12-22": ("anastasia", "Ден на св. Анастасия", "St Anastasia’s Day", "Анастасия Ася Сийка Сия"),
"12-23": ("naum", "Св. Наум Охридски", "St Naum of Ohrid", "Наум Бисер Бисера Бистра"),
"12-24": ("badni_vecher", "Бъдни вечер", "Christmas Eve", "Евгени Евгения Женя Жени Бисер Бистра"),
"12-25": ("koleda", "Коледа", "Christmas", "Христо Христина Емил Младен Радослав Радослава"),
"12-26": ("sabor_bogoroditsa", "Събор на Богородица", "Synaxis of the Mother of God", "Йосиф Давид"),
"12-27": ("stefanovden", "Стефановден", "St Stephen’s Day", "Стефан Стефка Стефания Стоян Стоянка Станислав"),
# Подвижни (дни спрямо православния Великден).
"todorovden": ("todorovden", "Тодоровден", "St Theodore’s Day", "Тодор Тодорка Теодор Теодора Божидар Дора"),
"lazarovden": ("lazarovden", "Лазаровден", "Lazarus Saturday", "Лазар Лазарин Лазарка"),
"tsvetnitsa": ("tsvetnitsa", "Цветница", "Palm Sunday", "Цветан Цветелина Лилия Виолета Маргарита Росица"),
"easter": ("velikden", "Великден", "Easter", "Велико Велика Величко Величка Велин"),
"zhivopriemen": ("zhivopriemen", "Живоприемни източник", "Life-giving Spring", "Живко Живка Жива Зоя"),
"tomina": ("tomina", "Томина неделя", "Thomas Sunday", "Тома Томислав Томислава"),
"spasovden": ("spasovden", "Спасовден", "Ascension Day", "Спас Спаска Спасимир Сотир"),
"all_saints": ("vsichki_svetii", "Неделя на всички светии", "All Saints’ Sunday", "Панайот Панталей Панчо"),
"bg_saints": ("balgarski_svetii", "Неделя на българските светии", "Sunday of All Bulgarian Saints", "Асен Крум Аспарух Румен Румяна Чавдар"),
}

NAME = re.compile(r"[А-ЯЀ-Ѝ][а-яѐ-ѝ]+")


def main():
    entries = json.load(open(SRC, encoding="utf-8"))
    lines = []
    seen = set()
    for e in entries:
        key = e.get("date") or e["movable"]
        id_, bg, en, main_names = C[key]
        seen.add(key)
        # Само имена (на сайта към Еньовден има и „имена на билки“ — бележка, не име).
        names = [n for n in e["names"] if NAME.fullmatch(n)]
        names = list(dict.fromkeys(names))
        main_list = main_names.split()
        for n in main_list:
            assert n in names, (key, n)
        rest = [n for n in names if n not in main_list]
        if "date" in e:
            when = e["date"]
        else:
            off = e["easterOffset"]
            when = "E%+d" % off
        lines.append("|".join([when, id_, bg, en, " ".join(main_list), " ".join(rest)]))
    assert seen == set(C), set(C) - seen
    out = [
        "package org.chyavorec.domain.occasion",
        "",
        "// Генерирано от tools/generate_namedays.py — не се редактира на ръка.",
        "// Източник: календарът на именните дни на imenata.com (tools/namedays-imenata.json).",
        "// Ред: дата (ММ-ДД или E±N дни от Великден) | id | заглавие bg | заглавие en | главни имена | останалите имена.",
        "internal val NAME_DAY_ROWS: List<String> = listOf(",
    ]
    for l in lines:
        out.append('    "%s",' % l.replace("\\", "\\\\").replace('"', '\\"'))
    out.append(")")
    open(OUT, "w", encoding="utf-8").write("\n".join(out) + "\n")
    print(len(lines), "именни дни")


main()
