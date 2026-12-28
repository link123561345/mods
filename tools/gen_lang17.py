"""Тексты 4.2.0: грузовая ракета и журнал экспедиции. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.cargo_dock|Грузовая площадка|Cargo Dock|Вантажний майданчик
item.pocketsun.cargo_rocket|Грузовая ракета|Cargo Rocket|Вантажна ракета
item.pocketsun.cargo_rocket.tip|Поставьте на грузовую площадку. Возит 27 ячеек груза между площадками на Марсе, спутниках и Венере.|Place it on a cargo dock. Carries 27 slots of cargo between docks on Mars, its moons and Venus.|Поставте на вантажний майданчик. Возить 27 комірок вантажу між майданчиками на Марсі, супутниках і Венері.
item.pocketsun.expedition_journal|Журнал экспедиции|Expedition Journal|Журнал експедиції
item.pocketsun.expedition_journal.tip|Сам записывает места, рекорды и полёты и делает снимки. Записи не теряются вместе с книгой.|Writes down places, records and flights by itself and takes pictures. Losing the book does not lose the notes.|Сам записує місця, рекорди й польоти та робить знімки. Записи не губляться разом із книгою.
pocketsun.cargo.no_ship|Здесь нет ракеты|No rocket here|Тут немає ракети
pocketsun.cargo.moving|Ракета уже взлетает|The rocket is already lifting off|Ракета вже злітає
pocketsun.cargo.no_target|Выберите площадку|Choose a dock|Виберіть майданчик
pocketsun.cargo.busy|Площадка занята|The dock is taken|Майданчик зайнятий
pocketsun.cargo.sky|Над площадкой нужно небо|The dock needs open sky|Над майданчиком потрібне небо
pocketsun.cargo.fuel|Мало топлива|Not enough fuel|Замало палива
pocketsun.cargo.taken|Площадка занята: одна ракета уже стоит или летит сюда|The dock is taken: a rocket is standing here or on its way|Майданчик зайнятий: одна ракета вже стоїть або летить сюди
pocketsun.cargo.earth|Площадка работает только на Марсе, его спутниках и Венере|Docks work only on Mars, its moons and Venus|Майданчик працює лише на Марсі, його супутниках і Венері
pocketsun.cargo.arrived|Грузовая ракета села: %s|Cargo rocket landed: %s|Вантажна ракета сіла: %s
pocketsun.cargo.send|Отправить|Send|Відправити
pocketsun.cargo.call|Вызвать сюда|Call here|Викликати сюди
pocketsun.cargo.shuttle|Челнок: нет|Shuttle: off|Човник: ні
pocketsun.cargo.shuttle.on|Челнок: да|Shuttle: on|Човник: так
pocketsun.cargo.fuel_slot|Топливо|Fuel|Паливо
pocketsun.cargo.cost|на рейс: %s|per flight: %s|на рейс: %s
pocketsun.cargo.wait|Связь с площадкой…|Contacting the dock…|Зв'язок із майданчиком…
pocketsun.cargo.none|Поставьте сюда грузовую ракету|Place a cargo rocket here|Поставте сюди вантажну ракету
pocketsun.cargo.none.call|Вызовите ракету или поставьте свою|Call a rocket or place one here|Викличте ракету або поставте свою
pocketsun.cargo.coming|Ракета летит сюда|The rocket is on its way here|Ракета летить сюди
pocketsun.cargo.gone|Ракета в пути|The rocket is in flight|Ракета в дорозі
pocketsun.cargo.docks|Площадки|Docks|Майданчики
pocketsun.cargo.alone|Других площадок пока нет. Поставьте вторую там, куда нужно возить груз.|No other docks yet. Build a second one where the cargo should go.|Інших майданчиків поки немає. Поставте другий там, куди треба возити вантаж.
pocketsun.cargo.row.eta|летит туда: %s|arriving in %s|летить туди: %s
pocketsun.cargo.row.ship|ракета стоит там|the rocket is there|ракета стоїть там
pocketsun.cargo.row.free|свободна, лететь %s|free, %s away|вільний, летіти %s
subtitles.pocketsun.cargo_engine|Грузовая ракета|Cargo rocket|Вантажна ракета
pocketsun.journal|Журнал экспедиции|Expedition journal|Журнал експедиції
pocketsun.journal.new|Новая запись в журнале: %s|New journal entry: %s|Новий запис у журналі: %s
pocketsun.journal.day|День %s|Day %s|День %s
pocketsun.journal.again|Переснять|Retake|Перезняти
pocketsun.journal.unknown|не найдено|not found|не знайдено
pocketsun.journal.no_flights|Полётов пока не было. Здесь появится каждый рейс и его экипаж.|No flights yet. Every trip and its crew will appear here.|Польотів поки не було. Тут з'явиться кожен рейс і його екіпаж.
pocketsun.journal.m|%s м|%s m|%s м
pocketsun.journal.km|%s км|%s km|%s км
pocketsun.journal.mkm|%s млн км|%s mln km|%s млн км
pocketsun.journal.tab.mars|Марс|Mars|Марс
pocketsun.journal.tab.under|Под землёй|Below|Під землею
pocketsun.journal.tab.moons|Спутники|Moons|Супутники
pocketsun.journal.tab.venus|Венера|Venus|Венера
pocketsun.journal.tab.sky|Явления|Events|Явища
pocketsun.journal.tab.records|Рекорды|Records|Рекорди
pocketsun.journal.tab.flights|Полёты|Flights|Польоти
pocketsun.journal.record.days|Дней|Days|Днів
pocketsun.journal.record.walk|Пешком|On foot|Пішки
pocketsun.journal.record.drive|За рулём|Driven|За кермом
pocketsun.journal.record.flights|Полётов|Flights|Польотів
pocketsun.journal.record.fly|В космосе|In space|У космосі
pocketsun.journal.record.cargo|Послано груза|Cargo sent|Надіслано вантажу
pocketsun.journal.record.outside|Без укрытия|In the open|Без укриття
pocketsun.journal.record.ores|Добыто руды|Ores mined|Видобуто руди
pocketsun.journal.record.high|Выше всего|Highest|Найвище
pocketsun.journal.record.low|Ниже всего|Lowest|Найнижче
pocketsun.journal.record.hot|Жарче всего|Hottest|Найгарячіше
pocketsun.journal.record.cold|Холоднее всего|Coldest|Найхолодніше
pocketsun.journal.record.storms|Пережито бурь|Storms|Пережито бур
pocketsun.journal.record.quakes|Толчков|Quakes|Поштовхів
pocketsun.journal.record.deaths|Гибелей|Deaths|Загибелей
@landing|Место посадки|Landing site|Місце посадки|Первые следы на красной пыли - наши. Отсюда всё началось.|The first footprints in the red dust are ours. It all began here.|Перші сліди на червоному пилу - наші. Звідси все почалося.
@home|Свой дом|Our own home|Власний дім|Шлем можно снять. За стеной нет ничего, чем дышат, а здесь пахнет металлом и хлебом.|Helmets off. There is nothing to breathe behind the wall, but in here it smells of metal and bread.|Шолом можна зняти. За стіною немає чим дихати, а тут пахне металом і хлібом.
@rust_plains|Ржавые равнины|Rust Plains|Іржаві рівнини|Рыжая равнина до самого горизонта. Ветер стирает следы за один день.|A red plain all the way to the horizon. The wind erases tracks within a day.|Руда рівнина аж до обрію. Вітер стирає сліди за один день.
@dune_sea|Море дюн|Dune Sea|Море дюн|Дюны медленно ползут, и карта вчерашнего дня уже врёт.|The dunes creep along, and yesterday's map is already wrong.|Дюни повільно повзуть, і вчорашня карта вже бреше.
@valles_canyon|Долины Маринера|Valles Marineris|Долини Маринера|Другой край не виден. Крикнули вниз - ответа не дождались.|The far side is out of sight. We shouted down and never heard it land.|Іншого краю не видно. Гукнули вниз - відповіді не дочекалися.
@tharsis_highlands|Плато Фарсида|Tharsis Highlands|Плато Фарсида|Нагорье, которое подняли вулканы. Воздуха здесь ещё меньше, зато видно всё.|Highlands raised by volcanoes. Even less air here, but the view is worth it.|Нагір'я, яке підняли вулкани. Повітря тут ще менше, зате видно все.
@olympus_plateau|Вулканическое плато|Olympus Plateau|Вулканічне плато|Старая лава лежит волнами, будто остыла вчера.|Old lava lies in waves as if it had cooled yesterday.|Стара лава лежить хвилями, ніби охолола вчора.
@table_mountains|Столовые горы|Table Mountains|Столові гори|Плоские вершины стоят на одной высоте: когда-то это была одна равнина.|Flat tops all at one height: this used to be a single plain.|Пласкі вершини стоять на одній висоті: колись це була одна рівнина.
@salt_flats|Дно древнего моря|Ancient Seabed|Дно давнього моря|Под ногами хрустит соль. Здесь плескалась вода.|Salt crunches underfoot. Water once splashed here.|Під ногами хрумтить сіль. Тут хлюпалася вода.
@polar_cap|Полярная шапка|Polar Cap|Полярна шапка|Водяной лёд, а сверху сухой иней. Самое белое место на Марсе.|Water ice under dry frost. The whitest place on Mars.|Водяний лід, а зверху сухий іній. Найбіліше місце на Марсі.
@rift|Разлом|The Rift|Розлам|После толчков земля разошлась на наших глазах. Из глубины идёт тёплый воздух.|The ground split before our eyes after the quake. Warm air rises from below.|Після поштовхів земля розійшлася на наших очах. З глибини йде тепле повітря.
@village|Посёлок марсиан|Martian Village|Селище марсіан|Они проспали целую эпоху, а теперь зажигают огни в окнах.|They slept through an entire age, and now they light their windows.|Вони проспали цілу епоху, а тепер запалюють вогні у вікнах.
@frozen_caves|Ледяные пещеры|Frozen Caves|Крижані печери|Лёд звенит от каждого шага. Лучше не топать.|The ice rings with every step. Better tread lightly.|Лід дзвенить від кожного кроку. Краще не тупати.
@lichen_caves|Лишайниковые пещеры|Lichen Caves|Лишайникові печери|Стены светятся сами. Кажется, пещера дышит.|The walls glow on their own. The cave seems to breathe.|Стіни світяться самі. Здається, печера дихає.
@aurorite_caves|Аврорические пещеры|Aurorite Caves|Авророві печери|Кристаллы переливаются, как сияние над полюсом, только под землёй.|Crystals shimmer like a polar aurora, only underground.|Кристали переливаються, як сяйво над полюсом, тільки під землею.
@ancient_base|База предшественников|Forerunner Base|База попередників|Дверь открылась сама. Кто-то жил здесь задолго до нас.|The door opened by itself. Someone lived here long before us.|Двері відчинилися самі. Хтось жив тут задовго до нас.
@mine|Заброшенная шахта|Abandoned Mine|Покинута шахта|Крепь ещё держит, вагонетки стоят на местах. Ушли в спешке.|The supports still hold, the carts are in place. They left in a hurry.|Кріплення ще тримає, вагонетки стоять на місцях. Пішли поспіхом.
@sun_temple|Храм Солнца|Temple of the Sun|Храм Сонця|Здесь молились звезде, которую построили сами.|Here they prayed to a star they had built themselves.|Тут молилися зорі, яку збудували самі.
@ark|Ковчег|The Ark|Ковчег|Огромный корпус под землёй. Он должен был взлететь первым.|A huge hull under the ground. It was meant to launch first.|Величезний корпус під землею. Він мав злетіти першим.
@catacombs|Катакомбы|Catacombs|Катакомби|Город тех, кто остался. Мы говорили шёпотом.|The city of those who stayed. We spoke in whispers.|Місто тих, хто залишився. Ми говорили пошепки.
@observatory|Обсерватория|Observatory|Обсерваторія|Труба всё ещё смотрит туда, где была Земля.|The telescope still points to where Earth used to be.|Труба досі дивиться туди, де була Земля.
@frost_crypt|Ледяной склеп|Frost Crypt|Крижаний склеп|За льдом видны лица. Они спят, а не умерли.|Faces show behind the ice. They are asleep, not dead.|За кригою видно обличчя. Вони сплять, а не померли.
@citadel|Цитадель|Citadel|Цитадель|Последний страж ещё на посту. Он нас заметил.|The last guard is still at his post. He noticed us.|Останній вартовий ще на посту. Він нас помітив.
@phobos_plains|Фобос|Phobos|Фобос|Прыгнули - и повисли. Марс занимает полнеба.|We jumped and just hung there. Mars fills half the sky.|Стрибнули - і зависли. Марс займає пів неба.
@deimos_plains|Деймос|Deimos|Деймос|Пыль по колено и тишина. Марс отсюда как монета.|Knee-deep dust and silence. From here Mars is a coin.|Пил по коліна й тиша. Марс звідси як монета.
@lava_plains|Лавовые равнины|Lava Plains|Лавові рівнини|Небо оранжевое, камень почти светится. Скафандр просит вернуться.|The sky is orange, the rock almost glows. The suit asks to go back.|Небо помаранчеве, камінь майже світиться. Скафандр просить повернутися.
@volcanic_domes|Вулканические купола|Volcanic Domes|Вулканічні куполи|Круглые, как блины на сковороде. Сковорода горячая.|Round as pancakes in a pan. The pan is hot.|Круглі, як млинці на пательні. Пательня гаряча.
@folded_plateau|Складчатое плато|Folded Plateau|Складчасте плато|Камень смят, будто бумага. Ровного места для ночлега не нашли.|The rock is crumpled like paper. We found no flat place to camp.|Камінь зім'ятий, наче папір. Рівного місця для ночівлі не знайшли.
@deep_chasm|Глубокий разлом|Deep Chasm|Глибокий розлам|Чем ниже, тем плотнее воздух. На дне он уже толкает, как вода.|The lower, the denser the air. At the bottom it pushes like water.|Що нижче, то густіше повітря. На дні воно вже штовхає, як вода.
@metal_peaks|Горы металлического инея|Metal Frost Peaks|Гори металевого інею|На вершинах иней, но не снег: это осел металл.|There is frost on the peaks, but not snow: it is metal.|На вершинах іній, але не сніг: це осів метал.
@crater|Кратер вулкана|Volcano Crater|Кратер вулкана|Стоим на краю лавового озера. Долго здесь стоять не хочется.|Standing at the edge of a lava lake. Not for long.|Стоїмо на краю лавового озера. Довго тут стояти не хочеться.
@lava_tube|Лавовая трубка|Lava Tube|Лавова трубка|Река огня течёт под камнем, свод потрескивает. Кристаллы не трогать, пока горячие.|A river of fire runs beneath the rock and the roof crackles. Do not touch the crystals while they are hot.|Ріка вогню тече під каменем, склепіння потріскує. Кристалів не чіпати, поки гарячі.
@dust_storm|Пылевая буря|Dust Storm|Пилова буря|День стал ночью за три минуты. Идём по приборам.|Day turned to night in three minutes. Walking by instruments.|День став ніччю за три хвилини. Йдемо за приладами.
@discharge|Разряды в буре|Storm Discharges|Розряди в бурі|Пыль трётся о пыль и искрит. Станки лучше заземлить.|Dust rubs against dust and sparks. Better ground the machines.|Пил треться об пил та іскрить. Верстати краще заземлити.
@meteor_shower|Метеорный дождь|Meteor Shower|Метеорний дощ|Небо чертит полосы. Загадали желание и надели шлемы.|The sky draws lines. We made a wish and put our helmets on.|Небо креслить смуги. Загадали бажання й одягли шоломи.
@aurora|Сияние|Aurora|Сяйво|Зелёные ленты над красной землёй. Никто не говорил ни слова.|Green ribbons over red ground. Nobody said a word.|Зелені стрічки над червоною землею. Ніхто не сказав ні слова.
@dry_snow|Углекислый снег|Dry Snow|Вуглекислий сніг|Снег, из которого не слепить снежок: он сразу становится газом.|Snow you cannot make a snowball from: it turns straight into gas.|Сніг, з якого не зліпиш сніжку: він одразу стає газом.
@ice_fog|Ледяной туман|Ice Fog|Крижаний туман|Вокруг фонаря светится кольцо. Дальше вытянутой руки пусто.|A ring glows around the lamp. Beyond arm's reach there is nothing.|Навколо ліхтаря світиться кільце. Далі витягнутої руки порожньо.
@quake|Марсотрясение|Marsquake|Марсотрус|Сначала зазвенела посуда, потом поехала земля.|First the dishes rattled, then the ground slid.|Спершу задзвенів посуд, потім поїхала земля.
@acid_rain|Кислотный дождь|Acid Rain|Кислотний дощ|Капли испаряются, не долетев до земли. Те, что долетают, дымятся.|Most drops evaporate before landing. The ones that land smoke.|Краплі випаровуються, не долетівши до землі. Ті, що долітають, димлять.
@thunder|Гроза на Венере|Venusian Thunderstorm|Гроза на Венері|Молнии бьют без перерыва, а гром низкий, как под водой.|Lightning strikes without a pause, and the thunder is low, as if underwater.|Блискавки б'ють без перерви, а грім низький, як під водою.
@gale|Ураган|Gale|Ураган|Ветер медленный, но валит с ног: воздух здесь почти жидкий.|The wind is slow but knocks you down: the air here is almost liquid.|Вітер повільний, але валить з ніг: повітря тут майже рідке.
@eruption|Извержение|Eruption|Виверження|Фонтан лавы выше ракеты. Снимок удался, теперь бежим.|A fountain of lava taller than the rocket. Got the shot, now run.|Фонтан лави вищий за ракету. Знімок удався, тепер біжимо.
advancement.pocketsun.cargo|Почта Солнечной системы|Solar System Mail|Пошта Сонячної системи
advancement.pocketsun.cargo.desc|Отправьте грузовую ракету|Send a cargo rocket|Відправте вантажну ракету
advancement.pocketsun.chronicler|Летописец|Chronicler|Літописець
advancement.pocketsun.chronicler.desc|Соберите в журнале двенадцать записей|Collect twelve journal entries|Зберіть у журналі дванадцять записів
advancement.pocketsun.atlas|Полный атлас|Complete Atlas|Повний атлас
advancement.pocketsun.atlas.desc|Заполните все страницы журнала|Fill every page of the journal|Заповніть усі сторінки журналу
pocketsun.guide.29.title|Грузовая ракета|Cargo Rocket|Вантажна ракета
pocketsun.guide.29.text|Поставьте площадки под открытым небом на Марсе, спутниках или Венере. На одну из них поставьте грузовую ракету, загрузите трюм и положите в бак топливные ячейки. На спутники рейс идёт минуту и стоит одну ячейку, на Венеру - три минуты и две ячейки. Ракету можно и вызвать к себе, даже если рядом с ней никого нет: пусть стоит на Марсе загруженной. Сигнал редстоуна отправляет её по выбранному пути. В режиме челнока она сама летит, когда трюм полон, и возвращается пустой за новым грузом: дома её загружают воронки, на другом конце разгружают.|Build cargo docks under the open sky on Mars, its moons or Venus. Put a cargo rocket on one of them, load the hold and put fuel cells in the tank. A trip to the moons takes a minute and one cell, to Venus three minutes and two cells. You can also call the rocket to you even if nobody is near it: leave it loaded on Mars. A redstone signal sends it along the chosen route. In shuttle mode it leaves by itself when the hold is full and returns empty for more: hoppers load it at home and unload it at the other end.|Поставте майданчики просто неба на Марсі, супутниках або Венері. На один із них поставте вантажну ракету, завантажте трюм і покладіть у бак паливні комірки. На супутники рейс триває хвилину й коштує одну комірку, на Венеру - три хвилини й дві комірки. Ракету можна й викликати до себе, навіть якщо поруч із нею нікого немає: хай стоїть на Марсі завантаженою. Сигнал редстоуна відправляє її обраним шляхом. У режимі човника вона сама летить, коли трюм повний, і повертається порожньою по новий вантаж: удома її завантажують лійки, на іншому кінці розвантажують.
pocketsun.guide.30.title|Журнал экспедиции|Expedition Journal|Журнал експедиції
pocketsun.guide.30.text|Журнал появляется в сумке сам, а потерянный можно собрать из книги, медной пластины и редстоуна: записи при этом останутся. Он отмечает каждое новое место и явление, ставит день и координаты и сразу делает снимок. Если кадр не удался, вернитесь туда, откройте запись и нажмите «Переснять». Ещё в нём рекорды экспедиции и список всех полётов с экипажем. Снимки лежат в папке игры, в collapse_planet.|The journal appears in your bag by itself, and a lost one can be made from a book, a copper plate and redstone: the notes stay. It marks every new place and event with the day and coordinates and takes a picture at once. If the shot is bad, go back, open the entry and press Retake. It also keeps expedition records and a list of all flights with their crew. The pictures are in the game folder, in collapse_planet.|Журнал з'являється в сумці сам, а загублений можна зібрати з книги, мідної пластини й редстоуну: записи при цьому залишаться. Він позначає кожне нове місце і явище, ставить день і координати й одразу робить знімок. Якщо кадр не вдався, поверніться туди, відкрийте запис і натисніть «Перезняти». Ще в ньому рекорди експедиції та список усіх польотів з екіпажем. Знімки лежать у теці гри, в collapse_planet.""".split("\n"):
    k, *v = l.split("|")
    if k[0] == "@":
        assert len(v) == 6, (k, len(v)); T["pocketsun.journal."+k[1:]] = v[:3]; T["pocketsun.journal."+k[1:]+".text"] = v[3:]
    else: assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang17", len(T))
