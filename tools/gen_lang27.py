"""Тексты 10.0.0: электроника, большой верстак, станция, добытчик и записи первой экспедиции. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.wire_mill|Волочильный станок|Wire Mill|Волочильний верстат
block.pocketsun.lithograph|Литограф|Lithograph|Літограф
block.pocketsun.solder_station|Паяльная станция|Soldering Station|Паяльна станція
block.pocketsun.orbital_lab|Орбитальная лаборатория|Orbital Lab|Орбітальна лабораторія
block.pocketsun.power_node|Силовой узел станции|Station Power Node|Силовий вузол станції
block.pocketsun.grand_table|Большой верстак|Grand Workbench|Великий верстак
block.pocketsun.miner_dock|Причал добытчика|Miner Dock|Причал видобувача
block.pocketsun.station_yard|Стапель станции|Station Shipyard|Стапель станції
block.pocketsun.station_console|Пульт станции|Station Console|Пульт станції
block.pocketsun.station_solar|Солнечная ячейка станции|Station Solar Cell|Сонячна комірка станції
block.pocketsun.expedition_log|Запись экспедиции|Expedition Log|Запис експедиції
item.pocketsun.silicon_wafer|Кремниевая пластина|Silicon Wafer|Кремнієва пластина
item.pocketsun.copper_wire|Медный провод|Copper Wire|Мідний дріт
item.pocketsun.nickel_wire|Никелевый провод|Nickel Wire|Нікелевий дріт
item.pocketsun.tungsten_wire|Вольфрамовая нить|Tungsten Wire|Вольфрамова нитка
item.pocketsun.niobium_wire|Ниобиевая жила|Niobium Wire|Ніобієва жила
item.pocketsun.optic_fiber|Оптоволокно|Optical Fibre|Оптоволокно
item.pocketsun.circuit_board|Печатная плата|Circuit Board|Друкована плата
item.pocketsun.wire_harness|Жгут проводов|Wire Harness|Джгут проводів
item.pocketsun.capacitor|Конденсатор|Capacitor|Конденсатор
item.pocketsun.servo|Сервопривод|Servo|Сервопривід
item.pocketsun.chip_1|Простой чип|Simple Chip|Простий чип
item.pocketsun.chip_2|Кристальный чип|Crystal Chip|Кристальний чип
item.pocketsun.chip_3|Жаростойкий чип|Heatproof Chip|Жаростійкий чип
item.pocketsun.chip_4|Солнечный чип|Solar Chip|Сонячний чип
item.pocketsun.chip_5|Родиевый процессор|Rhodium Processor|Родієвий процесор
item.pocketsun.chip_6|Рутениевый процессор|Ruthenium Processor|Рутенієвий процесор
item.pocketsun.chip_7|Фотонный процессор|Photonic Processor|Фотонний процесор
item.pocketsun.chip_8|Квантовый процессор|Quantum Processor|Квантовий процесор
item.pocketsun.chip_9|Рассветный разум|Dawn Mind|Світанковий розум
item.pocketsun.control_unit_1|Блок управления I|Control Unit I|Блок керування I
item.pocketsun.control_unit_2|Блок управления II|Control Unit II|Блок керування II
item.pocketsun.control_unit_3|Блок управления III|Control Unit III|Блок керування III
item.pocketsun.control_unit_4|Блок управления IV|Control Unit IV|Блок керування IV
item.pocketsun.control_unit_5|Блок управления V|Control Unit V|Блок керування V
item.pocketsun.control_unit_6|Блок управления VI|Control Unit VI|Блок керування VI
item.pocketsun.control_unit_7|Блок управления VII|Control Unit VII|Блок керування VII
item.pocketsun.control_unit_8|Блок управления VIII|Control Unit VIII|Блок керування VIII
item.pocketsun.control_unit_9|Блок управления IX|Control Unit IX|Блок керування IX
item.pocketsun.fuel_pump|Топливный насос|Fuel Pump|Паливний насос
item.pocketsun.gyroscope|Гироскоп|Gyroscope|Гіроскоп
item.pocketsun.heat_exchanger|Теплообменник|Heat Exchanger|Теплообмінник
item.pocketsun.radiator|Крыло радиатора|Radiator Wing|Крило радіатора
item.pocketsun.deflector|Отклоняющий контур|Deflector Coil|Відхильний контур
item.pocketsun.capacitor_bank|Накопительный блок|Capacitor Bank|Накопичувальний блок
item.pocketsun.super_circuit|Сверхпроводящий контур|Superconducting Circuit|Надпровідний контур
item.pocketsun.antimatter_injector|Инжектор антиматерии|Antimatter Injector|Інжектор антиматерії
item.pocketsun.phase_circuit|Фазовый контур|Phase Circuit|Фазовий контур
item.pocketsun.miner_craft|Добытчик «Стриж»|Swift Miner|Видобувач «Стриж»
item.pocketsun.miner_craft.tip|Ставится на причал. Летает на Марс, Венеру и Меркурий за тем, что попросят|Goes on a miner dock. Flies to Mars, Venus and Mercury for whatever you ask|Ставиться на причал. Літає на Марс, Венеру й Меркурій по те, що попросять
item.pocketsun.magnet_bracelet|Магнитный браслет|Magnet Bracelet|Магнітний браслет
item.pocketsun.magnet_bracelet.tip|Притягивает предметы за девять блоков. Правая кнопка включает, приседание приглушает|Pulls items from nine blocks away. Right-click to toggle, sneak to pause|Притягує предмети за дев'ять блоків. Права кнопка вмикає, присідання приглушує
item.pocketsun.night_visor|Ночной визор|Night Visor|Нічний візор
item.pocketsun.night_visor.tip|Пока включён и лежит в инвентаре, видно в темноте|See in the dark while it is on and in your inventory|Поки ввімкнений і лежить в інвентарі, видно в темряві
item.pocketsun.fall_stabilizer|Стабилизатор падения|Fall Stabilizer|Стабілізатор падіння
item.pocketsun.fall_stabilizer.tip|Пока включён, падать не больно с любой высоты|While on, no fall can hurt you|Поки ввімкнений, падати не боляче з будь-якої висоти
item.pocketsun.medkit|Аптечка|Medkit|Аптечка
item.pocketsun.medkit.tip|Лечит семь сердец и ещё десять секунд затягивает раны|Heals seven hearts, then keeps mending for ten seconds|Лікує сім сердець і ще десять секунд загоює рани
pocketsun.gadget.on|%s: включено|%s: on|%s: увімкнено
pocketsun.gadget.off|%s: выключено|%s: off|%s: вимкнено
pocketsun.zerog.2|Нужна невесомость: ставьте на станции|Needs microgravity: place it on the station|Потрібна невагомість: ставте на станції
pocketsun.grand.lay|Разложить|Lay out|Розкласти
pocketsun.grand.clear|Убрать|Clear|Прибрати
pocketsun.grand.plans|Чертежи: %s|Blueprints: %s|Креслення: %s
pocketsun.grand.pick|Выберите чертёж|Pick a blueprint|Оберіть креслення
pocketsun.jei.gathering|Добыча на планетах|Planetary Extraction|Видобуток на планетах
pocketsun.miner.go|Лететь|Launch|Летіти
pocketsun.miner.again|Повтор|Repeat|Повтор
pocketsun.miner.stop|Стоп|Stop|Стоп
pocketsun.miner.hold|Добыча|Haul|Здобич
pocketsun.miner.taken|На причале уже есть аппарат|There is already a craft on this dock|На причалі вже є апарат
pocketsun.miner.fly|В полёте, вернётся через %s|In flight, back in %s|У польоті, повернеться за %s
pocketsun.miner.ready|Готов. Привезёт %s за %s|Ready. Will bring %s in %s|Готовий. Привезе %s за %s
pocketsun.miner.load|За рейс: %s|Per trip: %s|За рейс: %s
pocketsun.miner.fuel|Баллон водорода|Hydrogen Cell|Балон водню
pocketsun.miner.why.1|Поставьте на причал «Стрижа»|Put a Swift on the dock|Поставте на причал «Стрижа»
pocketsun.miner.why.2|Сначала слетайте на эту планету сами|Visit this planet yourself first|Спершу злітайте на цю планету самі
pocketsun.miner.why.3|Над причалом должно быть небо|The dock needs open sky|Над причалом має бути небо
pocketsun.miner.why.4|Нужен баллон водорода|Needs a hydrogen cell|Потрібен балон водню
pocketsun.miner.why.5|Мало тока: нужно 60 000 FE|Not enough power: 60,000 FE needed|Мало струму: потрібно 60 000 FE
pocketsun.miner.why.6|Трюм полон, заберите добычу|The hold is full, take the haul|Трюм повний, заберіть здобич
pocketsun.miner.why.7|Аппарат в полёте|The craft is in flight|Апарат у польоті
pocketsun.miner.why.8|Отсюда добытчик не летает|The miner cannot fly from here|Звідси видобувач не літає
pocketsun.outpost.stage.1|Каркас|Frame|Каркас
pocketsun.outpost.stage.2|Энергия|Power|Енергія
pocketsun.outpost.stage.3|Жизнь и связь|Life and comms|Життя і зв'язок
pocketsun.outpost.stage.4|Разгонный блок|Booster|Розгінний блок
pocketsun.outpost.stage.1.about|Коридор, шлюз и причал для ракеты. Всё сложено внутрь капсулы.|The corridor, the airlock and the rocket pad, all folded inside the capsule.|Коридор, шлюз і причал для ракети. Усе складено всередину капсули.
pocketsun.outpost.stage.2.about|Стартовые крылья и аккумуляторы на первое время.|Starter wings and batteries for the first days.|Стартові крила й акумулятори на перший час.
pocketsun.outpost.stage.3.about|Воздух внутри станции будет всегда, шлем там не нужен.|There will always be air inside; no helmet needed.|Повітря всередині станції буде завжди, шолом там не потрібен.
pocketsun.outpost.stage.4.about|Двигатели унесут капсулу с Марса к Земле.|The engines carry the capsule from Mars to Earth.|Двигуни понесуть капсулу з Марса до Землі.
pocketsun.outpost.ready|Станция собрана. Запускайте: дальше она полетит сама.|The station is ready. Launch it and it will fly itself.|Станцію зібрано. Запускайте: далі вона полетить сама.
pocketsun.outpost.flying|«Заря» уже на орбите Земли. Она отмечена на карте ракеты.|Zarya is already in orbit around Earth. Find it on the rocket map.|«Зоря» вже на орбіті Землі. Вона позначена на карті ракети.
pocketsun.outpost.give|Внести детали|Add parts|Внести деталі
pocketsun.outpost.launch|Запустить станцию|Launch the station|Запустити станцію
pocketsun.outpost.sky|Нужно открытое небо Марса|Needs the open sky of Mars|Потрібне відкрите небо Марса
pocketsun.outpost.stands|Уже собрано|Already built|Уже зібрано
pocketsun.outpost.build|Построить модуль|Build the module|Побудувати модуль
pocketsun.outpost.done|Модуль пристыкован|Module attached|Модуль пристиковано
pocketsun.outpost.elsewhere|Пульт работает только на станции|The console only works on the station|Пульт працює лише на станції
pocketsun.outpost.module.energy|Энергоблок|Power Wings|Енергоблок
pocketsun.outpost.module.garden|Оранжерея|Garden|Оранжерея
pocketsun.outpost.module.lab|Лаборатория|Laboratory|Лабораторія
pocketsun.outpost.module.quarters|Каюты|Quarters|Каюти
pocketsun.outpost.module.cupola|Обзорный купол|Cupola|Оглядовий купол
pocketsun.outpost.module.hangar|Палуба добытчиков|Miner Deck|Палуба видобувачів
pocketsun.outpost.module.energy.about|Четыре пары крыльев. Силовой узел даёт 2400 FE/t вместо 160.|Four pairs of wings. The power node gives 2400 FE/t instead of 160.|Чотири пари крил. Силовий вузол дає 2400 FE/t замість 160.
pocketsun.outpost.module.garden.about|Стеклянная крыша и грядки: пшеница, морковь, картофель.|A glass roof and beds of wheat, carrots and potatoes.|Скляний дах і грядки: пшениця, морква, картопля.
pocketsun.outpost.module.lab.about|Орбитальная лаборатория: чипы в невесомости выходят по два.|An orbital lab: in microgravity every chip comes out as two.|Орбітальна лабораторія: чипи в невагомості виходять по два.
pocketsun.outpost.module.quarters.about|Четыре койки и шкафы. Здесь можно спать и возрождаться.|Four bunks and lockers. Sleep and respawn here.|Чотири койки й шафи. Тут можна спати й відроджуватися.
pocketsun.outpost.module.cupola.about|Стеклянный шар со стеклянным полом. Земля прямо под ногами.|A glass dome with a glass floor. Earth is right below your feet.|Скляна куля зі скляною підлогою. Земля просто під ногами.
pocketsun.outpost.module.hangar.about|Со станции добытчики летают вдвое быстрее, а с палубой берут в полтора раза больше.|Miners fly twice as fast from the station, and carry half as much again with this deck.|Зі станції видобувачі літають удвічі швидше, а з палубою беруть у півтора раза більше.
pocketsun.outpost.scene.1|Марс отпускает нас легко. Он всегда так делает.|Mars lets us go easily. It always does.|Марс відпускає нас легко. Він завжди так робить.
pocketsun.outpost.scene.2|Вот она. С тех пор на неё никто не смотрел так близко.|There she is. No one has looked at her this closely since.|Ось вона. Відтоді на неї ніхто не дивився так близько.
pocketsun.outpost.scene.3|Крылья раскрылись. У Земли снова есть огонёк на орбите.|The wings are open. Earth has a light in orbit again.|Крила розкрилися. У Землі знову є вогник на орбіті.
pocketsun.outpost.scene.end|СНОВА НА ОРБИТЕ|IN ORBIT AGAIN|ЗНОВУ НА ОРБІТІ
pocketsun.body.station|Станция «Заря»|Zarya Station|Станція «Зоря»
pocketsun.body.station.about|Своя база у разрушенной Земли. Внутри есть воздух, снаружи только трос.|Your own base above ruined Earth. Air inside, only a tether outside.|Своя база біля зруйнованої Землі. Усередині є повітря, зовні лише трос.
pocketsun.flight.tostation|Сюда летают с Марса на ракете четвёртого уровня, а на седьмой откуда угодно|Fly here from Mars with a tier 4 rocket, or from anywhere with tier 7|Сюди літають із Марса на ракеті четвертого рівня, а на сьомій звідки завгодно
pocketsun.station.title|СТАНЦИЯ «ЗАРЯ»|ZARYA STATION|СТАНЦІЯ «ЗОРЯ»
pocketsun.station.title.sub|Дом под ногами, и он ещё горит|Home is below you, and still burning|Дім під ногами, і він ще горить
biome.pocketsun.station_orbit|Орбита Земли|Earth Orbit|Орбіта Землі
pocketsun.log.none|Пока не найдено ни одной записи экспедиции|No expedition logs found yet|Поки не знайдено жодного запису експедиції
pocketsun.log.where|%s · %s|%s · %s|%s · %s
advancement.pocketsun.electronics|Мозги для ракеты|Brains for a Rocket|Мізки для ракети
advancement.pocketsun.electronics.desc|Сделайте первый чип в литографе|Make your first chip in a lithograph|Зробіть перший чип у літографі
advancement.pocketsun.grand_table|Девять на девять|Nine by Nine|Дев'ять на дев'ять
advancement.pocketsun.grand_table.desc|Соберите что-нибудь по чертежу большого верстака|Craft something from a grand workbench blueprint|Зберіть щось за кресленням великого верстака
advancement.pocketsun.miner|Пусть сам летает|Let It Do the Flying|Хай сам літає
advancement.pocketsun.miner.desc|Отправьте добытчика за рудой|Send a miner out for ore|Відправте видобувача по руду
advancement.pocketsun.station_launch|Снова на орбите|In Orbit Again|Знову на орбіті
advancement.pocketsun.station_launch.desc|Запустите станцию со стапеля|Launch the station from the shipyard|Запустіть станцію зі стапеля
advancement.pocketsun.station|Окно на Землю|A Window on Earth|Вікно на Землю
advancement.pocketsun.station.desc|Прилетите на станцию|Arrive at the station|Прилетіть на станцію
advancement.pocketsun.station_full|Все модули в сборе|Fully Assembled|Усі модулі зібрано
advancement.pocketsun.station_full.desc|Постройте все шесть модулей станции|Build all six station modules|Збудуйте всі шість модулів станції
advancement.pocketsun.first_log|Мы были здесь|We Were Here|Ми були тут
advancement.pocketsun.first_log.desc|Прочтите запись первой экспедиции|Read a log left by the first expedition|Прочитайте запис першої експедиції
advancement.pocketsun.whole_story|До последней страницы|To the Last Page|До останньої сторінки
advancement.pocketsun.whole_story.desc|Найдите все тридцать девять записей|Find all thirty-nine logs|Знайдіть усі тридцять дев'ять записів""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
# ---------------------------------------------------------------- записи экспедиции: номер, кто говорит, заголовок, текст на трёх языках
W = {"A": ("командир Анна Вегнер", "Commander Anna Wegner", "командир Анна Вегнер"), "T": ("инженер Тарас Коваль", "Engineer Taras Koval", "інженер Тарас Коваль"), "I": ("геолог Ингрид Хольм", "Geologist Ingrid Holm", "геолог Інґрід Гольм"), "S": ("врач Самир Наджар", "Doctor Samir Najjar", "лікар Самір Наджар"), "Y": ("пилот Юн Со", "Pilot Yun Seo", "пілот Юн Со")}
LOG = """1|A|Первый день|Day One|Перший день
Если вы это нашли, значит, шли от ракеты прямо, как и мы. Нас пятеро: Тарас, Ингрид, Самир, Юн и я. Земля думает, что мы ищем воду. Это правда, но не вся. В архиве предшественников есть курс. Он ведёт туда, откуда к ним пришли солнца.
If you found this, you walked straight out of the rocket, just like we did. There are five of us: Taras, Ingrid, Samir, Yun and me. Earth thinks we are looking for water. That is true, but not all of it. The old archive holds a course. It leads to where the suns came from.
Якщо ви це знайшли, отже, йшли від ракети просто, як і ми. Нас п'ятеро: Тарас, Інґрід, Самір, Юн і я. Земля думає, що ми шукаємо воду. Це правда, але не вся. В архіві попередників є курс. Він веде туди, звідки до них прийшли сонця.
2|T|Про планшеты|About the tablets|Про планшети
Анна велела оставлять планшет у каждой посадки. Говорит, для порядка. А я видел, как она положила первый: экраном вверх и чуть повернула к тропинке, чтобы было удобно читать. Так что это для вас. Привет! Батареи хватит лет на сто.
Anna ordered a tablet left at every landing site. For the record, she says. But I saw her set down the first one: screen up, turned a little towards the path so it is easy to read. So this is for you. Hello! The battery should last a century.
Анна звеліла лишати планшет біля кожної посадки. Каже, для порядку. А я бачив, як вона поклала перший: екраном угору й трохи повернула до стежки, щоб зручно було читати. Тож це для вас. Привіт! Батареї вистачить років на сто.
3|I|Борозды|The grooves|Борозни
Фобос весь в царапинах, будто его точили о Марс. Через пятьдесят миллионов лет он упадёт. Юн спросила, успеем ли мы улететь. Я сказала, что если поторопимся. Она не засмеялась, а пошла прогревать двигатели.
Phobos is covered in scratches, as if someone had sharpened it on Mars. In fifty million years it will fall. Yun asked if we would be gone by then. If we hurry, I said. She did not laugh. She went to warm up the engines.
Фобос увесь у подряпинах, наче його точили об Марс. За п'ятдесят мільйонів років він упаде. Юн спитала, чи встигнемо ми полетіти. Я сказала, що якщо поквапимося. Вона не засміялася, а пішла прогрівати двигуни.
4|Y|Прыжок|The jump|Стрибок
На Деймосе я подпрыгнула и летела так долго, что успела передумать. С высоты видно всю нашу дорогу: красный Марс, синяя точка дома, а дальше пусто. Именно туда нам и надо. Я не сказала остальным, как мне страшно. Говорю вам.
On Deimos I jumped, and was in the air long enough to change my mind. From up there you can see our whole road: red Mars, the blue dot of home, and beyond that nothing. The nothing is where we are going. I did not tell the others how scared I am. I am telling you.
На Деймосі я підстрибнула й летіла так довго, що встигла передумати. З висоти видно всю нашу дорогу: червоний Марс, синя цятка дому, а далі порожньо. Саме туди нам і треба. Я не сказала іншим, як мені страшно. Кажу вам.
5|S|Пульс|Pulse|Пульс
Девяносто атмосфер. Скафандр Тараса скрипит, пульс сто сорок, а он поёт. Спросил, зачем. Ответил: чтобы вы слышали, что я ещё тут. С сегодняшнего дня петь обязаны все. Это медицинское предписание.
Ninety atmospheres. Taras's suit is creaking, his pulse is one hundred and forty, and he is singing. I asked why. So you can hear I am still here, he said. From today everyone is required to sing. Doctor's orders.
Дев'яносто атмосфер. Скафандр Тараса рипить, пульс сто сорок, а він співає. Спитав, навіщо. Відповів: щоб ви чули, що я ще тут. Відсьогодні співати зобов'язані всі. Це медичний припис.
6|I|Она была похожа|She was alike|Вона була схожа
Под лавой есть старый берег. Галька, ил, следы волн. Венера была такой же, как Земля, а потом стало чуть теплее, и ещё чуть теплее. Я взяла один камешек с пляжа. Пусть будет у меня. Кто-то же должен помнить, что здесь купались.
There is an old shoreline under the lava. Pebbles, silt, ripple marks. Venus was just like Earth, and then it got a little warmer, and a little warmer again. I took one pebble from the beach to keep. Somebody ought to remember there was a sea here.
Під лавою є старий берег. Галька, мул, сліди хвиль. Венера була такою ж, як Земля, а потім стало трохи тепліше, і ще трохи тепліше. Я взяла один камінець із пляжу. Хай буде в мене. Хтось же має пам'ятати, що тут було море.
7|T|Граница|The line|Межа
Здесь между днём и ночью можно пройти пешком, если не останавливаться. Мы шли шесть часов по самой границе: левому боку жарко, правому холодно. Анна сказала, что так выглядит вся наша экспедиция. Мне понравилось.
Here you can walk between day and night, as long as you never stop. We followed the line for six hours: left side roasting, right side freezing. Anna said that is what our whole expedition looks like. I liked that.
Тут між днем і ніччю можна йти пішки, якщо не зупинятися. Ми йшли шість годин самою межею: лівому боку спекотно, правому холодно. Анна сказала, що так виглядає вся наша експедиція. Мені сподобалося.
8|A|Настоящее|The real one|Справжнє
Отсюда Солнце втрое больше. Настоящее, старое, наше. Оно горит пять миллиардов лет и ни разу не попросило взять его в руки. Дома готовятся зажечь своё. Я отправила им просьбу подождать, пока мы не вернёмся. Ответили: ценим ваше мнение.
From here the Sun is three times larger. The real one, the old one, ours. It has burned for five billion years and never once asked to be held. At home they are getting ready to light their own. I asked them to wait until we return. They replied: we value your opinion.
Звідси Сонце втричі більше. Справжнє, старе, наше. Воно горить п'ять мільярдів років і жодного разу не попросило взяти його в руки. Вдома готуються запалити своє. Я надіслала прохання зачекати, доки ми не повернемося. Відповіли: цінуємо вашу думку.
9|Y|Между камнями|Between the rocks|Між камінням
Все думают, что в поясе камни летят стеной. На самом деле от одного до другого час пути, и всё это время ты совсем один. Я включила музыку на весь корабль. Самир танцевал с огнетушителем. Лучший вечер за всю дорогу.
Everyone thinks the belt is a wall of flying rock. Really it is an hour from one stone to the next, and all that time you are completely alone. I put music on through the whole ship. Samir danced with the fire extinguisher. Best evening of the trip.
Усі думають, що в поясі каміння летить стіною. Насправді від одного до другого година шляху, і весь цей час ти зовсім сам. Я ввімкнула музику на весь корабель. Самір танцював із вогнегасником. Найкращий вечір за всю дорогу.
10|T|Нет дна|No floor|Немає дна
Уронил гаечный ключ. Он будет падать, пока его не сплющит. Стоишь на палубе, а под тобой планета, у которой нет земли. Ингрид попробовала взять образец грунта и написала в отчёте: не найден. Мы повесили этот отчёт на холодильник.
Dropped a wrench. It will fall until it is crushed flat. You stand on a deck above a planet with no ground. Ingrid tried to take a soil sample and wrote in her report: not found. We stuck the report on the fridge.
Упустив гайковий ключ. Він падатиме, доки його не сплющить. Стоїш на палубі, а під тобою планета, у якої немає землі. Інґрід спробувала взяти зразок ґрунту й написала у звіті: не знайдено. Ми повісили цей звіт на холодильник.
11|A|Чужой якорь|Someone's anchor|Чужий якір
На глубине висит что-то старое. Не наше. Цепь толщиной с дом уходит вниз, к ядру, и на звеньях те же знаки, что на Марсе. Предшественники были здесь. Они тоже шли по этому курсу. Значит, мы не первые, и это почему-то утешает.
Something old hangs in the deep. Not ours. A chain as thick as a house runs down towards the core, and its links carry the same signs we saw on Mars. The ones before us were here. They followed this course too. So we are not the first, and somehow that is a comfort.
На глибині висить щось старе. Не наше. Ланцюг завтовшки з дім іде вниз, до ядра, і на ланках ті самі знаки, що на Марсі. Попередники були тут. Вони теж ішли цим курсом. Отже, ми не перші, і це чомусь утішає.
12|I|Соль|Salt|Сіль
Блестящие пятна в кратере оказались солью. Под коркой рассол, под рассолом, может быть, целое море. Самир посолил ею картошку. Я кричала. Он сказал: вкусно, очень старая соль. Записываю как первый контакт кухни с Церерой.
The bright spots in the crater turned out to be salt. Under the crust there is brine, and under the brine perhaps a whole sea. Samir put it on his potatoes. I screamed. Tasty, he said, very old salt. I am logging it as first contact between Ceres and our kitchen.
Блискучі плями в кратері виявилися сіллю. Під кіркою розсіл, під розсолом, може, ціле море. Самір посолив нею картоплю. Я кричала. Він сказав: смачно, дуже стара сіль. Записую як перший контакт кухні з Церерою.
13|S|Шумно|Loud|Гучно
Ио не бывает тихой. Она ворчит, плюётся и светится по ночам. Тарас сказал: как моя бабушка. Потом рассказывал про неё весь вечер. Я впервые слышал, чтобы он говорил о доме дольше минуты. Держится. Мы все держимся.
Io is never quiet. It grumbles, spits and glows at night. Just like my grandmother, said Taras. Then he talked about her all evening. First time I have heard him speak of home for more than a minute. He is holding on. We all are.
Іо не буває тихою. Вона бурчить, плюється і світиться вночі. Тарас сказав: як моя бабуся. Потім розповідав про неї весь вечір. Я вперше чув, щоб він говорив про дім довше за хвилину. Тримається. Ми всі тримаємося.
14|I|Подо льдом|Under the ice|Під кригою
Мы опустили в трещину микрофон. Сто километров воды и ни звука. А потом звук: долгий, низкий, как будто кто-то закрыл дверь. Приборы говорят, что это лёд. Я тоже так говорю. Но ночью мы все слушали ещё раз.
We lowered a microphone into the crack. A hundred kilometres of water and not a sound. Then a sound: long and low, as if someone had closed a door. The instruments say it was the ice. So do I. But that night we all listened to it again.
Ми опустили в тріщину мікрофон. Сто кілометрів води й жодного звуку. А потім звук: довгий, низький, ніби хтось зачинив двері. Прилади кажуть, що це крига. Я теж так кажу. Але вночі ми всі слухали ще раз.
15|Y|Спор|The argument|Суперечка
Пришло письмо с Земли: испытания через месяц, возвращаться не нужно, поздравьте нас. Тарас хотел повернуть. Анна сказала, что мы не успеем, даже если выбросим всё, кроме кресел. Он считал всю ночь. Утром вышел и сказал: она права.
A letter from Earth: tests in one month, no need to come back, congratulate us. Taras wanted to turn around. Anna said we would not make it even if we threw out everything but the seats. He did the maths all night. In the morning he came out and said: she is right.
Прийшов лист із Землі: випробування за місяць, повертатися не треба, привітайте нас. Тарас хотів повернути. Анна сказала, що ми не встигнемо, навіть якщо викинемо все, крім крісел. Він рахував усю ніч. Вранці вийшов і сказав: вона має рацію.
16|T|Рисунок на льду|Drawing on ice|Малюнок на кризі
У Ганимеда своё полярное сияние. Мы выключили фонари и лежали на спине, как в детстве на крыше. Юн спросила, что мы сделаем первым делом, когда вернёмся. Я сказал: полью огурцы. Все засмеялись, а я серьёзно.
Ganymede has its own aurora. We switched off the lamps and lay on our backs, like kids on a roof. Yun asked what we would each do first when we got home. Water the cucumbers, I said. Everybody laughed. I meant it.
У Ганімеда своє полярне сяйво. Ми вимкнули ліхтарі й лежали на спині, як у дитинстві на даху. Юн спитала, що ми зробимо насамперед, коли повернемося. Я сказав: поллю огірки. Усі засміялися, а я серйозно.
17|S|Самая старая земля|The oldest ground|Найстаріша земля
На Каллисто ничего не менялось четыре миллиарда лет. Наши следы останутся здесь навсегда. Анна попросила всех пройтись аккуратно, в ряд, будто мы шли вместе и не торопились. Так и было. Поищите: пять дорожек, одна всё время сворачивает к камням.
Nothing has changed on Callisto for four billion years. Our footprints will stay here forever. Anna asked us to walk neatly, side by side, as if we were together and in no hurry. And so we were. Look for them: five trails, one of which keeps wandering off towards the rocks.
На Каллісто нічого не змінювалося чотири мільярди років. Наші сліди лишаться тут назавжди. Анна попросила всіх пройтися акуратно, в ряд, ніби ми йшли разом і не поспішали. Так і було. Пошукайте: п'ять доріжок, одна весь час звертає до каміння.
18|Y|Вспышка|The flash|Спалах
Я вела ракету между кольцами. Самое красивое, что я видела. А потом за кормой стало светло, как будто кто-то включил лампу в пустой комнате. Синяя точка сделалась белой. Потом рыжей. Я знала, что это. Все знали. Связь молчит третий час.
I was flying us between the rings. The most beautiful thing I have ever seen. Then it grew bright behind us, as if someone had switched on a lamp in an empty room. The blue dot turned white. Then orange. I knew what it was. We all knew. Third hour of silence on the radio.
Я вела ракету між кільцями. Найгарніше, що я бачила. А потім за кормою стало світло, ніби хтось увімкнув лампу в порожній кімнаті. Синя цятка стала білою. Потім рудою. Я знала, що це. Усі знали. Зв'язок мовчить третю годину.
19|A|Приказ|Orders|Наказ
Сутки никто не говорил. Потом Тарас встал и починил кофеварку. Приказ по экипажу: идём дальше. Если где-то знают, как солнца зажигают, там могут знать и всё остальное. Мы теперь не экспедиция. Мы те, кто остался и ещё может что-то сделать.
For a day nobody spoke. Then Taras got up and fixed the coffee maker. Orders to crew: we go on. If there is a place where they know how suns are lit, they may know the rest too. We are not an expedition any more. We are the ones who are left and can still do something.
Добу ніхто не говорив. Потім Тарас устав і полагодив кавоварку. Наказ екіпажу: йдемо далі. Якщо десь знають, як сонця запалюють, там можуть знати й решту. Ми тепер не експедиція. Ми ті, хто лишився і ще може щось зробити.
20|I|Дождь|Rain|Дощ
На Титане дождь падает медленно, крупными каплями. Мы не слышали дождя два года. Вышли все пятеро и просто стояли. Никто никого не утешал. Дождь шёл, и этого хватало.
On Titan the rain falls slowly, in fat drops. We had not heard rain for two years. All five of us went out and just stood there. Nobody tried to comfort anybody. It rained, and that was enough.
На Титані дощ падає повільно, великими краплями. Ми не чули дощу два роки. Вийшли всі п'ятеро й просто стояли. Ніхто нікого не втішав. Дощ ішов, і цього вистачало.
21|S|Под корой|Below the crust|Під корою
Внизу светло и всё живое. Мох, рыбы, большие тени в тёплом озере. Ингрид плакала и считала виды, сбилась на сороковом. Я записал в медицинский журнал: экипажу стало лучше. Причина: оказалось, что жизнь не только у нас.
It is bright down there, and everything is alive. Moss, fish, big shadows in a warm lake. Ingrid cried and counted species and lost track at forty. In the medical log I wrote: crew condition improved. Cause: it turns out life was not only ours.
Унизу світло і все живе. Мох, риби, великі тіні в теплому озері. Інґрід плакала й рахувала види, збилася на сороковому. Я записав у медичний журнал: екіпажу стало краще. Причина: виявилося, що життя не лише в нас.
22|T|Уборка|Housekeeping|Прибирання
Рея гладкая и пустая. Разобрал старый запас: восемь писем, которые мы не успели отправить. Прочитали вслух, по очереди, каждый не своё. Потом я прибил их к стойке антенны. Пусть идут. Может, до кого-то и долетят.
Rhea is smooth and empty. Went through the old stores and found eight letters we never got to send. We read them aloud, each of us someone else's. Then I pinned them to the antenna mast. Let them go out. Maybe they will reach somebody.
Рея гладка й порожня. Розібрав старий запас: вісім листів, які ми не встигли надіслати. Прочитали вголос, по черзі, кожен не свій. Потім я прибив їх до щогли антени. Хай ідуть. Може, до когось і долетять.
23|I|Две стороны|Two sides|Дві сторони
Япет наполовину чёрный, наполовину белый, и граница проходит прямо по нашему лагерю. Анна спит на белой стороне. Говорит, к утру всё равно окажется на чёрной. Я передвинула её палатку, пока она не видела.
Iapetus is half black and half white, and the border runs right through our camp. Anna sleeps on the white side. By morning I always end up on the black one, she says. I moved her tent while she was not looking.
Япет наполовину чорний, наполовину білий, і межа проходить просто через наш табір. Анна спить на білому боці. Каже, до ранку однаково опиниться на чорному. Я пересунула її намет, поки вона не бачила.
24|Y|Снег вверх|Snow going up|Сніг угору
Здесь снег падает вверх. Океан бьёт из трещин, замерзает и улетает в кольцо. Я пролетела сквозь струю с открытыми заслонками, чтобы помыть иллюминаторы. Тарас ругался. Но теперь видно звёзды.
Here the snow falls upwards. The ocean bursts out of the cracks, freezes and flies off to the ring. I flew through a plume with the shutters open to wash the windows. Taras swore at me. But now we can see the stars.
Тут сніг падає вгору. Океан б'є з тріщин, замерзає і відлітає в кільце. Я пролетіла крізь струмінь із відкритими заслінками, щоб помити ілюмінатори. Тарас лаявся. Але тепер видно зорі.
25|T|Станция|The station|Станція
Строим аэростат. Не потому, что нужен: потому, что умеем. Анна говорит, что тем, кто пойдёт следом, пригодится место, где можно посидеть. Я поставил шесть стульев. Самир спросил, зачем шестой. Я сказал: ну вот же, для них.
We are building an aerostat. Not because we need it, but because we know how. Anna says whoever comes after us will want a place to sit down. I put in six chairs. Samir asked what the sixth was for. Well, them, I said.
Будуємо аеростат. Не тому, що потрібен: тому, що вміємо. Анна каже, що тим, хто піде слідом, знадобиться місце, де можна посидіти. Я поставив шість стільців. Самір спитав, навіщо шостий. Я сказав: ну ось же, для них.
26|I|Стена|The cliff|Стіна
Уступ Вероны: двадцать километров вниз. Если бросить камень, он упадёт через двенадцать минут. Мы бросили и ждали молча, все пятеро, с секундомером. Двенадцать минут тишины. Не знаю, по кому, но всем стало легче.
Verona Rupes: twenty kilometres straight down. Drop a stone and it lands twelve minutes later. We dropped one and waited in silence, all five of us, with a stopwatch. Twelve minutes of silence. I do not know who it was for, but we all felt lighter.
Уступ Верони: двадцять кілометрів униз. Якщо кинути камінь, він упаде за дванадцять хвилин. Ми кинули й чекали мовчки, всі п'ятеро, із секундоміром. Дванадцять хвилин тиші. Не знаю, по кому, але всім стало легше.
27|S|Осмотр|Check-up|Огляд
Титания. Осмотр экипажа. Тарас: рёбра. Юн: не спит. Ингрид: разговаривает с камнями, но они, говорит, начали первыми. Анна: на осмотр не явилась. Врач: здоров. Это последнее неправда, но кому мне жаловаться.
Titania. Crew check-up. Taras: ribs. Yun: not sleeping. Ingrid: talks to rocks, though she says they started it. Anna: did not show up. Doctor: healthy. That last one is a lie, but who would I complain to.
Титанія. Огляд екіпажу. Тарас: ребра. Юн: не спить. Інґрід: розмовляє з камінням, але воно, каже, почало першим. Анна: на огляд не з'явилася. Лікар: здоровий. Останнє неправда, але кому мені скаржитися.
28|A|Мысль|A thought|Думка
Ветер две тысячи километров в час, а мы внутри, пьём чай. Я всё думаю про того, кто найдёт планшеты. Одно место в ракете, так они писали. Значит, вы один. Тогда слушайте: вы не один. Вы шестой.
Wind at two thousand kilometres an hour, and we sit inside drinking tea. I keep thinking about whoever finds these tablets. One seat in the rocket, they wrote. So you are alone. Then listen: you are not alone. You are the sixth.
Вітер дві тисячі кілометрів на годину, а ми всередині, п'ємо чай. Я все думаю про того, хто знайде планшети. Одне місце в ракеті, так вони писали. Отже, ви сам. Тоді слухайте: ви не сам. Ви шостий.
29|Y|Задом наперёд|Backwards|Задом наперед
Тритон кружит не в ту сторону. Все спутники туда, а он обратно. Я его сразу полюбила. Самир остаётся здесь: сердце. Он сам себе поставил диагноз и сам себе запретил лететь. Мы сложили ему дом с видом на гейзеры.
Triton orbits the wrong way. Every moon goes one way and it goes the other. I loved it at once. Samir is staying here: his heart. He diagnosed himself and grounded himself. We built him a house with a view of the geysers.
Тритон кружляє не в той бік. Усі супутники туди, а він назад. Я його одразу полюбила. Самір лишається тут: серце. Він сам собі поставив діагноз і сам собі заборонив летіти. Ми склали йому дім із видом на гейзери.
30|T|Угловатый|Rough edges|Кутастий
Протей кривой, как картофелина. Ещё немного, и он стал бы круглым, но не хватило самой малости. Мы молчали весь день без Самира. Вечером приёмник ожил: он пел. Фальшиво, громко, по предписанию врача.
Proteus is as lumpy as a potato. A little bigger and it would have become round, but it fell just short. We were silent all day without Samir. In the evening the radio came alive: he was singing. Out of tune, loudly, on doctor's orders.
Протей кривий, як картоплина. Ще трохи, і він став би круглим, але забракло дрібки. Ми мовчали весь день без Саміра. Увечері приймач ожив: він співав. Фальшиво, гучно, за приписом лікаря.
31|I|Сердце|The heart|Серце
Все знают эту картинку: Плутон с сердцем. Оно настоящее и бьётся: лёд в нём медленно поднимается и опускается. Мы достали керн, и внутри оказалась тёплая искра. Тарас сказал: это деталь. Я сказала: это чудо. Мы оба правы.
Everyone knows the picture: Pluto with a heart. It is real, and it beats: the ice in it slowly rises and sinks. We pulled up a core and found a warm spark inside. It is a component, said Taras. It is a miracle, I said. We are both right.
Усі знають цю картинку: Плутон із серцем. Воно справжнє і б'ється: крига в ньому повільно піднімається й опускається. Ми дістали керн, і всередині виявилася тепла іскра. Тарас сказав: це деталь. Я сказала: це диво. Ми обоє маємо рацію.
32|A|Пять вещей|Five things|П'ять речей
Курс предшественников кончается не точкой, а списком. Пять миров, на каждом что-то спрятано во льду. Они разложили это так далеко, чтобы никто не взял по ошибке. Только тот, кому очень нужно. Нам очень нужно.
The old course does not end in a point but in a list. Five worlds, each with something hidden in its ice. They put it all so far away that nobody could take it by mistake. Only someone who needed it badly. We need it badly.
Курс попередників закінчується не точкою, а списком. П'ять світів, на кожному щось сховано в кризі. Вони розклали це так далеко, щоб ніхто не взяв помилково. Лише той, кому дуже треба. Нам дуже треба.
33|Y|Паром|The ferry|Пором
Харон и Плутон всегда смотрят друг на друга одной стороной. Как двое за столом. Ингрид остаётся на Плутоне, у сердца: говорит, что нельзя бросать такое без присмотра. Каждый вечер мигаем друг другу фонарём. Она отвечает.
Charon and Pluto always face each other. Like two people at a table. Ingrid is staying on Pluto, by the heart: you cannot leave a thing like that unattended, she says. Every evening we blink a lamp at each other. She answers.
Харон і Плутон завжди дивляться одне на одного одним боком. Як двоє за столом. Інґрід лишається на Плутоні, біля серця: каже, що не можна кидати таке без нагляду. Щовечора блимаємо одне одному ліхтарем. Вона відповідає.
34|T|Карусель|Merry-go-round|Карусель
Четыре минуты день, четыре минуты ночь. Завтрак, ужин, завтрак. Я перестал считать и выключил часы. Анна смеётся: вот теперь ты в отпуске. Мы нашли то, что искали, и не взяли. Оставили на месте. Оно не для нас.
Two minutes of day, two minutes of night. Breakfast, supper, breakfast. I stopped counting and switched off the clock. Now you are finally on holiday, laughs Anna. We found what we were looking for and did not take it. We left it in place. It is not for us.
Дві хвилини день, дві хвилини ніч. Сніданок, вечеря, сніданок. Я перестав рахувати й вимкнув годинник. Анна сміється: оце тепер ти у відпустці. Ми знайшли те, що шукали, і не взяли. Лишили на місці. Воно не для нас.
35|A|Почему мы не взяли|Why we left it|Чому ми не взяли
Чтобы собрать всё, нужна ракета, какой у нас нет, и годы, которых у нас нет. Зато у нас есть дорога. Мы прошли её и отметили каждую посадку. Вы идёте по нашим следам, только быстрее, злее и лучше. Так и задумано.
To gather it all you need a rocket we do not have and years we do not have. What we do have is the road. We walked it and marked every landing. You are following our tracks, only faster, angrier and better. That was the plan.
Щоб зібрати все, потрібна ракета, якої в нас немає, і роки, яких у нас немає. Зате в нас є дорога. Ми пройшли її й позначили кожну посадку. Ви йдете нашими слідами, тільки швидше, зліше й краще. Так і задумано.
36|T|Конец дороги|End of the road|Кінець дороги
Эрида. Дальше только звёзды. В синей трещине мы нашли место, откуда пришли солнца. Двенадцать пустых гнёзд во льду, ровно по кругу, и ещё одно, закрытое. Мы не стали его трогать. Анна положила рядом камешек с Венеры, который отдала нам Ингрид.
Eris. Beyond this, only stars. In the blue rift we found the place the suns came from. Twelve empty nests in the ice, in a perfect circle, and one more, closed. We did not touch it. Anna laid a pebble beside it, the one from Venus that Ingrid gave us.
Ерида. Далі тільки зорі. У синій тріщині ми знайшли місце, звідки прийшли сонця. Дванадцять порожніх гнізд у кризі, рівно по колу, і ще одне, закрите. Ми не стали його чіпати. Анна поклала поряд камінець із Венери, який віддала нам Інґрід.
37|A|Шестому|To the sixth|Шостому
Это последний планшет. Дальше не ходите, здесь больше ничего нет. Развернитесь. Видите тусклую точку у самого Солнца? Она ещё тёплая. Мы не смогли, а вы уже зашли дальше нас. Идите домой. И полейте, пожалуйста, огурцы.
This is the last tablet. Do not go any further, there is nothing more here. Turn around. See the dim dot right beside the Sun? It is still warm. We could not do it, but you have already come further than we did. Go home. And please, water the cucumbers.
Це останній планшет. Далі не йдіть, тут більше нічого немає. Розверніться. Бачите тьмяну цятку біля самого Сонця? Вона ще тепла. Ми не змогли, а ви вже зайшли далі за нас. Ідіть додому. І полийте, будь ласка, огірки.
38|Y|Принято на орбите|Received in orbit|Прийнято на орбіті
Приёмник станции поймал старый сигнал, он ходил по системе много лет. «Я развернула ракету и лечу обратно, посмотреть. Анна разрешила. Если долечу, помигаю фонарём с орбиты. Если увидите огонёк, помигайте в ответ».
The station receiver caught an old signal that had wandered the system for years. "I have turned the rocket round and I am flying back to take a look. Anna said I could. If I make it, I will blink a lamp from orbit. If you see a light, blink back."
Приймач станції спіймав старий сигнал, він ходив системою багато років. «Я розвернула ракету й лечу назад, подивитися. Анна дозволила. Якщо долечу, поблимаю ліхтарем з орбіти. Якщо побачите вогник, поблимайте у відповідь».
39|S|Предписание|Prescription|Припис
Второй сигнал, с Тритона, повторяется каждые шесть часов. Мужской голос поёт, фальшиво и громко. В конце всегда одно и то же: «Врач экспедиции на связи. Все, кто меня слышит, обязаны петь». Запись сделана давно. Или нет.
A second signal, from Triton, repeats every six hours. A man's voice, singing loudly and out of tune. It always ends the same way: "Expedition doctor on the line. Everyone who can hear me is required to sing." The recording was made long ago. Or it was not.
Другий сигнал, з Тритона, повторюється кожні шість годин. Чоловічий голос співає, фальшиво й гучно. Наприкінці завжди те саме: «Лікар експедиції на зв'язку. Усі, хто мене чує, зобов'язані співати». Запис зроблено давно. Або ні.""".split("\n")
assert len(LOG) == 39*4, len(LOG)
for q in range(39):
    n, w, *t = LOG[q*4].split("|"); assert int(n) == q+1 and len(t) == 3, LOG[q*4]; T[f"pocketsun.log.{n}.title"] = t; T[f"pocketsun.log.{n}.who"] = list(W[w]); T[f"pocketsun.log.{n}.text"] = LOG[q*4+1:q*4+4]
# ---------------------------------------------------------------- справочник
T["pocketsun.guide.group.parts"] = ["Электроника", "Electronics", "Електроніка"]
G = """#94|Провода и чипы|Wires and Chips|Дроти й чипи
Волочильный станок делает из слитка четыре провода, а из кремния две пластины.|The wire mill turns an ingot into four wires, and silicon into two wafers.|Волочильний верстат робить зі зливка чотири дроти, а з кремнію дві пластини.
Кремний получается из кварца в печи.|Smelt quartz to get silicon.|Кремній виходить із кварцу в печі.
Литограф выжигает чипы. Каждый следующий растёт на предыдущем и просит металлы своей планеты.|The lithograph etches chips. Each new one grows on the last and needs metals from its own planet.|Літограф випалює чипи. Кожен наступний росте на попередньому й просить метали своєї планети.
Паяльная станция собирает из двух чипов, платы и проводов блок управления. Он нужен каждой ракете.|The soldering station joins two chips, a board and wire into a control unit. Every rocket needs them.|Паяльна станція збирає з двох чипів, плати й дротів блок керування. Він потрібен кожній ракеті.
#95|Узлы ракет|Rocket Parts|Вузли ракет
У каждой ракеты свой особый узел, без него не закрыть этап.|Every rocket has a part of its own, and a stage will not close without it.|У кожної ракети свій особливий вузол, без нього не закрити етап.
I: топливный насос. II: гироскоп. III: теплообменник. IV: крыло радиатора.|I: fuel pump. II: gyroscope. III: heat exchanger. IV: radiator wing.|I: паливний насос. II: гіроскоп. III: теплообмінник. IV: крило радіатора.
Эти четыре собирают на обычном верстаке, остальные на паяльной станции.|These four are made on a normal crafting table, the rest at the soldering station.|Ці чотири збирають на звичайному верстаку, решту на паяльній станції.
V: отклоняющий контур. VI: накопительный блок. VII: сверхпроводящий контур. VIII: инжектор антиматерии. IX: фазовый контур.|V: deflector coil. VI: capacitor bank. VII: superconducting circuit. VIII: antimatter injector. IX: phase circuit.|V: відхильний контур. VI: накопичувальний блок. VII: надпровідний контур. VIII: інжектор антиматерії. IX: фазовий контур.
#96|Большой верстак|Grand Workbench|Великий верстак
Сетка девять на девять. Здесь собирают двигатели и навигационные ядра с четвёртой ракеты, реакторы, коллайдер и «Стрижа».|A nine by nine grid. Engines and navigation cores from the fourth rocket on, reactors, the collider and the Swift are made here.|Сітка дев'ять на дев'ять. Тут збирають двигуни й навігаційні ядра з четвертої ракети, реактори, колайдер і «Стрижа».
Справа чертежи. Выберите один, и на сетке появится подсказка, а кнопка «Разложить» сама достанет детали из инвентаря.|Blueprints are on the right. Pick one to see it on the grid, and press Lay out to place the parts from your inventory.|Праворуч креслення. Оберіть одне, і на сітці з'явиться підказка, а кнопка «Розкласти» сама дістане деталі з інвентарю.
Наведите на чертёж, чтобы увидеть, чего не хватает. Детали остаются на верстаке, даже если его закрыть.|Hover over a blueprint to see what is missing. Parts stay on the bench even after you close it.|Наведіть на креслення, щоб побачити, чого бракує. Деталі лишаються на верстаку, навіть якщо його закрити.
#97|Добытчик «Стриж»|The Swift Miner|Видобувач «Стриж»
Летательный аппарат этапа Юпитера. Собирается на большом верстаке и ставится на причал под открытым небом.|A Jupiter-age craft. Build it on the grand workbench and put it on a dock under open sky.|Літальний апарат етапу Юпітера. Збирається на великому верстаку й ставиться на причал просто неба.
Выберите Марс, Венеру или Меркурий и что привезти. Рейс стоит баллон водорода и 60 000 FE.|Choose Mars, Venus or Mercury and what to bring. A trip costs a hydrogen cell and 60,000 FE.|Оберіть Марс, Венеру або Меркурій і що привезти. Рейс коштує балон водню й 60 000 FE.
Летает только туда, где вы уже были. Чем дальше причал от Солнца, тем дольше рейс, а со станции вдвое быстрее.|It only flies where you have been. The further the dock is from the Sun the longer the trip, but from the station it is twice as fast.|Літає лише туди, де ви вже були. Що далі причал від Сонця, то довший рейс, а зі станції вдвічі швидше.
Воронки кладут водород и забирают добычу, «Повтор» отправляет аппарат снова и снова.|Hoppers can feed hydrogen and take the haul, and Repeat sends the craft out again and again.|Лійки кладуть водень і забирають здобич, «Повтор» відправляє апарат знову і знову.
#98|Станция «Заря»|Zarya Station|Станція «Зоря»
Стапель собирают на большом верстаке и ставят на Марсе под открытым небом. Четыре этапа, потом запуск.|Build the shipyard on the grand workbench and place it on Mars under open sky. Four stages, then launch.|Стапель збирають на великому верстаку й ставлять на Марсі просто неба. Чотири етапи, потім запуск.
После запуска станция появится на карте ракеты рядом с Землёй. Летать к ней можно с Марса на четвёртой ракете.|After launch the station appears on the rocket map beside Earth. Fly there from Mars with the fourth rocket.|Після запуску станція з'явиться на карті ракети поряд із Землею. Літати до неї можна з Марса на четвертій ракеті.
Внутри всегда есть воздух. Снаружи нужен скафандр, а кто сорвётся, того вернёт трос.|There is always air inside. Outside you need a suit, and if you fall the tether brings you back.|Усередині завжди є повітря. Зовні потрібен скафандр, а хто зірветься, того поверне трос.
С пульта достраивают шесть модулей: энергоблок, оранжерею, лабораторию, каюты, обзорный купол и палубу добытчиков.|The console adds six modules: power wings, garden, laboratory, quarters, cupola and miner deck.|З пульта добудовують шість модулів: енергоблок, оранжерею, лабораторію, каюти, оглядовий купол і палубу видобувачів.
#99|Записи экспедиции|Expedition Logs|Записи експедиції
У каждой посадки лежит светящийся планшет, иногда два. Их оставила первая экспедиция.|A glowing tablet lies at every landing site, sometimes two. The first expedition left them.|Біля кожної посадки лежить світний планшет, інколи два. Їх лишила перша експедиція.
Прочитанные записи общие для всех игроков. Перечитать их можно, взяв журнал экспедиции и присев.|Logs you have read are shared by all players. To read them again, sneak and use the expedition journal.|Прочитані записи спільні для всіх гравців. Перечитати їх можна, взявши журнал експедиції і присівши.
#100|Карманные приборы|Pocket Gadgets|Кишенькові прилади
Магнитный браслет тянет предметы, ночной визор видит в темноте, стабилизатор спасает от любых падений.|The magnet bracelet pulls items, the night visor sees in the dark, and the stabilizer saves you from any fall.|Магнітний браслет тягне предмети, нічний візор бачить у темряві, стабілізатор рятує від будь-яких падінь.
Их включают правой кнопкой, дальше они работают прямо из инвентаря.|Right-click to switch them on; after that they work from your inventory.|Їх вмикають правою кнопкою, далі вони працюють просто з інвентарю.
Аптечка из тантала и гафния лечит семь сердец.|A medkit of tantalum and hafnium heals seven hearts.|Аптечка з танталу й гафнію лікує сім сердець."""
pages = {}
for l in G.split("\n"):
    if l[0] == "#": n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for k, f in enumerate(("ru_ru", "en_us", "uk_ua")):
    d = json.load(open(L+f+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+f+".json", "w"), ensure_ascii=False, indent=1)
print("lang27", len(T))
