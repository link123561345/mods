"""Тексты 3.1.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.phobos_stone|Камень Фобоса|Phobos Stone|Камінь Фобоса
block.pocketsun.phobos_regolith|Реголит Фобоса|Phobos Regolith|Реголіт Фобоса
block.pocketsun.phobosite_ore|Фобоситовая руда|Phobosite Ore|Фобоситова руда
block.pocketsun.phobos_titanium_ore|Титановая руда Фобоса|Phobos Titanium Ore|Титанова руда Фобоса
block.pocketsun.deimos_stone|Камень Деймоса|Deimos Stone|Камінь Деймоса
block.pocketsun.deimos_regolith|Реголит Деймоса|Deimos Regolith|Реголіт Деймоса
block.pocketsun.deimos_slate|Сланец Деймоса|Deimos Slate|Сланець Деймоса
block.pocketsun.deimos_chondrite|Хондрит|Chondrite|Хондрит
block.pocketsun.deimos_gold_ore|Золотая руда Деймоса|Deimos Gold Ore|Золота руда Деймоса
block.pocketsun.deimos_diamond_ore|Алмазная руда Деймоса|Deimos Diamond Ore|Алмазна руда Деймоса
block.pocketsun.deimos_titanium_ore|Титановая руда Деймоса|Deimos Titanium Ore|Титанова руда Деймоса
block.pocketsun.deimos_helium_ore|Гелиевая руда Деймоса|Deimos Helium Ore|Гелієва руда Деймоса
block.pocketsun.deimos_crystal_ore|Руда кристаллов Деймоса|Deimos Crystal Ore|Руда кристалів Деймоса
block.pocketsun.phobosite_block|Фобоситовый блок|Block of Phobosite|Фобоситовий блок
block.pocketsun.phobosite_plating|Фобоситовая обшивка|Phobosite Plating|Фобоситова обшивка
block.pocketsun.deimos_crystal_block|Блок кристаллов Деймоса|Block of Deimos Crystal|Блок кристалів Деймоса
block.pocketsun.flight_console|Панель управления|Flight Console|Панель керування
item.pocketsun.raw_phobosite|Необработанный фобосит|Raw Phobosite|Необроблений фобосит
item.pocketsun.phobosite_ingot|Фобоситовый слиток|Phobosite Ingot|Фобоситовий злиток
item.pocketsun.phobosite_plate|Фобоситовая пластина|Phobosite Plate|Фобоситова пластина
item.pocketsun.deimos_crystal|Кристалл Деймоса|Deimos Crystal|Кристал Деймоса
item.pocketsun.phobosite_pickaxe|Фобоситовая кирка|Phobosite Pickaxe|Фобоситове кайло
item.pocketsun.phobosite_axe|Фобоситовый топор|Phobosite Axe|Фобоситова сокира
item.pocketsun.phobosite_shovel|Фобоситовая лопата|Phobosite Shovel|Фобоситова лопата
item.pocketsun.phobosite_sword|Фобоситовый меч|Phobosite Sword|Фобоситовий меч
item.pocketsun.breath_amulet.tip|Пока он с вами, в баллонах на минуту больше воздуха|While you carry it, your tanks hold one more minute of air|Поки він із вами, у балонах на хвилину більше повітря
entity.pocketsun.rocket_ship|Ракета|Rocket|Ракета
biome.pocketsun.phobos_plains|Фобос|Phobos|Фобос
biome.pocketsun.deimos_plains|Деймос|Deimos|Деймос
pocketsun.tier|Уровень %s|Tier %s|Рівень %s
pocketsun.table.far|Стол работает только внутри ракеты. Поставьте его в кабину.|The table only works inside the rocket. Place it in the cabin.|Стіл працює лише всередині ракети. Поставте його в кабіну.
pocketsun.rocket.hint|Детали устанавливают через сборочный стол. Поставьте его внутрь ракеты.|Parts are installed through the assembly table. Place it inside the rocket.|Деталі встановлюють через складальний стіл. Поставте його всередину ракети.
pocketsun.rocket.ready.sub|Панель управления ждёт внутри|The flight console is waiting inside|Панель керування чекає всередині
pocketsun.rocket.course|Все системы в норме. Поднимитесь на борт: на панели управления запасы, карта и запуск.|All systems nominal. Go aboard: the flight console shows supplies, the map and the launch button.|Усі системи в нормі. Підніміться на борт: на панелі керування запаси, карта й запуск.
pocketsun.flight.tier|Ракета %s уровня|Tier %s rocket|Ракета %s рівня
pocketsun.flight.here|Стоит: %s|Docked: %s|Стоїть: %s
pocketsun.flight.air|Воздух|Air|Повітря
pocketsun.flight.food|Пища|Food|Їжа
pocketsun.flight.fuel|Топливо|Fuel|Паливо
pocketsun.flight.fill|«+» берёт из инвентаря баллоны, любую еду, метан или топливные элементы.|"+" takes canisters, any food, methane or fuel cells from your inventory.|«+» бере з інвентаря балони, будь-яку їжу, метан або паливні елементи.
pocketsun.flight.pick|Выберите на карте, куда лететь. Ракета первого уровня долетит до спутников Марса.|Pick a destination on the map. A tier 1 rocket can reach the moons of Mars.|Виберіть на карті, куди летіти. Ракета першого рівня долетить до супутників Марса.
pocketsun.flight.go|Лететь|Launch|Летіти
pocketsun.flight.near|Марс и спутники|Mars and moons|Марс і супутники
pocketsun.flight.system|Солнечная система|Solar System|Сонячна система
pocketsun.flight.way|полёт|in flight|політ
pocketsun.flight.already|Ракета стоит здесь|The rocket is here|Ракета стоїть тут
pocketsun.flight.cost|Полёт заберёт %s%% воздуха, пищи и топлива|The flight takes %s%% of air, food and fuel|Політ забере %s%% повітря, їжі та палива
pocketsun.flight.need|Нужно по %s%% каждого запаса: с дорогой домой|You need %s%% of each supply, including the way home|Потрібно по %s%% кожного запасу: з дорогою додому
pocketsun.flight.short|Запасов не хватит на дорогу туда и обратно|Not enough supplies to get there and back|Запасів не вистачить на дорогу туди й назад
pocketsun.flight.locked|Нужна ракета %s уровня|Needs a tier %s rocket|Потрібна ракета %s рівня
pocketsun.flight.later|Курс рассчитан, посадка появится позже|Course plotted, landing comes later|Курс розраховано, посадка з'явиться пізніше
pocketsun.flight.never.sun|Слишком горячо|Far too hot|Надто гаряче
pocketsun.flight.never.earth|Садиться больше некуда|There is nowhere left to land|Сідати більше нікуди
pocketsun.flight.outside|Панель работает только в готовой ракете|The console only works in a finished rocket|Панель працює лише в готовій ракеті
pocketsun.body.sun|Солнце|The Sun|Сонце
pocketsun.body.sun.about|Настоящее. Оно пережило свою маленькую копию.|The real one. It outlived its small copy.|Справжнє. Воно пережило свою маленьку копію.
pocketsun.body.mercury|Меркурий|Mercury|Меркурій
pocketsun.body.mercury.about|Раскалённый камень с богатыми рудами.|Scorched rock with rich ores.|Розпечений камінь із багатими рудами.
pocketsun.body.venus|Венера|Venus|Венера
pocketsun.body.venus.about|Плотные облака, радиация и давление.|Dense clouds, radiation and pressure.|Щільні хмари, радіація й тиск.
pocketsun.body.earth|Земля|Earth|Земля
pocketsun.body.earth.about|Обломки дома на прежней орбите.|The wreckage of home, still in its orbit.|Уламки дому на колишній орбіті.
pocketsun.body.mars|Марс|Mars|Марс
pocketsun.body.mars.about|Новый дом. Дорога сюда стоит столько же, сколько отсюда.|The new home. The way here costs as much as the way out.|Новий дім. Дорога сюди коштує стільки ж, скільки звідси.
pocketsun.body.phobos|Фобос|Phobos|Фобос
pocketsun.body.phobos.about|Серая глыба в 27 километров. Фобосит, титан и лёд.|A grey rock 27 kilometres long. Phobosite, titanium and ice.|Сіра брила завдовжки 27 кілометрів. Фобосит, титан і лід.
pocketsun.body.deimos|Деймос|Deimos|Деймос
pocketsun.body.deimos.about|Засыпан пылью. Золото, алмазы, гелий и кристаллы.|Buried in dust. Gold, diamonds, helium and crystals.|Засипаний пилом. Золото, алмази, гелій і кристали.
pocketsun.body.jupiter|Юпитер|Jupiter|Юпітер
pocketsun.body.jupiter.about|Газовый гигант. Нужны руды Венеры и Меркурия.|A gas giant. You need ores from Venus and Mercury.|Газовий гігант. Потрібні руди Венери й Меркурія.
pocketsun.body.saturn|Сатурн|Saturn|Сатурн
pocketsun.body.saturn.about|Газовый гигант с кольцами изо льда.|A gas giant with rings of ice.|Газовий гігант із кільцями з льоду.
pocketsun.body.uranus|Уран|Uranus|Уран
pocketsun.body.uranus.about|Ледяной гигант, лежащий на боку.|An ice giant lying on its side.|Крижаний гігант, що лежить на боці.
pocketsun.body.neptune|Нептун|Neptune|Нептун
pocketsun.body.neptune.about|Самые быстрые ветры в системе.|The fastest winds in the system.|Найшвидші вітри в системі.
advancement.pocketsun.guardian.desc|Победите Верховного стража|Defeat the High Sentinel|Переможіть Верховного вартового
advancement.pocketsun.phobos|Страх|Fear|Страх
advancement.pocketsun.phobos.desc|Долетите до Фобоса|Fly to Phobos|Долетіть до Фобоса
advancement.pocketsun.deimos|Ужас|Dread|Жах
advancement.pocketsun.deimos.desc|Долетите до Деймоса|Fly to Deimos|Долетіть до Деймоса
advancement.pocketsun.phobosite|Серый металл|Grey Metal|Сірий метал
advancement.pocketsun.phobosite.desc|Выплавьте фобосит|Smelt phobosite|Виплавте фобосит
pocketsun.guide.6.text|Поставьте сборочный стол внутрь ракеты: снаружи он не работает. Детали загружают частями. 1. Корпус: титановые пластины, стабилизаторы, обтекатель. 2. Жизнеобеспечение: баллоны, еда, герметичное стекло. 3. Топливо: двигатели, баки, метан или топливные элементы. 4. Навигация: ядро из древней базы. Готовая ракета получает панель управления: на ней запасы, карта и запуск. Всё, что стоит внутри, летит с вами.|Place the assembly table inside the rocket: it does not work outside. Parts can be loaded in batches. 1. Hull: titanium plates, fins, nose cone. 2. Life support: canisters, food, sealed glass. 3. Fuel: engines, tanks, methane or fuel cells. 4. Navigation: the core from the ancient base. A finished rocket gets a flight console with supplies, a map and the launch button. Everything placed inside flies with you.|Поставте складальний стіл усередину ракети: зовні він не працює. Деталі завантажують частинами. 1. Корпус: титанові пластини, стабілізатори, обтічник. 2. Життєзабезпечення: балони, їжа, герметичне скло. 3. Паливо: двигуни, баки, метан або паливні елементи. 4. Навігація: ядро з давньої бази. Готова ракета отримує панель керування: на ній запаси, карта й запуск. Усе, що стоїть усередині, летить із вами.
pocketsun.guide.21.title|Фобос и Деймос|Phobos and Deimos|Фобос і Деймос
pocketsun.guide.21.text|Полёт на Фобос забирает 10%% воздуха, пищи и топлива, на Деймос 15%%, обратно столько же. Пульт не выпустит ракету без запаса на дорогу домой. Воздуха на спутниках нет, притяжение слабое, прыжок поднимает на несколько блоков. На Фобосе только титан, лёд и фобосит: из него лучшие инструменты. На Деймосе золото, алмазы, титан, гелий и кристаллы для топлива второго уровня. Если погибнете там, очнётесь в ракете.|A flight to Phobos takes 10%% of air, food and fuel, to Deimos 15%%, and the same on the way back. The console will not launch without supplies for the way home. The moons have no air and weak gravity, a jump carries you several blocks up. Phobos has only titanium, ice and phobosite, which makes the best tools. Deimos has gold, diamonds, titanium, helium and crystals for tier 2 fuel. If you die there, you wake up in the rocket.|Політ на Фобос забирає 10%% повітря, їжі та палива, на Деймос 15%%, назад стільки ж. Пульт не випустить ракету без запасу на дорогу додому. Повітря на супутниках немає, тяжіння слабке, стрибок піднімає на кілька блоків. На Фобосі лише титан, лід і фобосит: із нього найкращі інструменти. На Деймосі золото, алмази, титан, гелій і кристали для палива другого рівня. Якщо загинете там, отямитеся в ракеті.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang11", len(T))
