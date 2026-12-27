"""Тексты 2.3.0 и украинский перевод."""
import json
L = "src/main/resources/assets/pocketsun/lang/"
new = {
"item.pocketsun.colonist_guide": ("Справочник колониста", "Colonist's Guide", "Довідник колоніста"),
"item.pocketsun.colonist_guide.tip": ("ПКМ: что делать на Марсе", "Right-click: what to do on Mars", "ПКМ: що робити на Марсі"),
"pocketsun.finale.skip": ("Удерживайте ПРОБЕЛ, чтобы пропустить", "Hold SPACE to skip", "Утримуйте ПРОБІЛ, щоб пропустити"),
"death.attack.pocketsun.no_air": ("%1$s остался без воздуха", "%1$s ran out of air", "%1$s лишився без повітря"),
"death.attack.pocketsun.no_air.player": ("%1$s остался без воздуха, пока сражался с %2$s", "%1$s ran out of air while fighting %2$s", "%1$s лишився без повітря, поки бився з %2$s"),
"death.attack.pocketsun.star": ("%1$s сгорел в карманном солнце", "%1$s burned up in the pocket sun", "%1$s згорів у кишеньковому сонці"),
"death.attack.pocketsun.star.player": ("%1$s сгорел в карманном солнце, спасаясь от %2$s", "%1$s burned up in the pocket sun while escaping %2$s", "%1$s згорів у кишеньковому сонці, рятуючись від %2$s"),
"death.attack.pocketsun.meteor": ("На %1$s упал кусок Земли", "A piece of Earth fell on %1$s", "На %1$s упав шматок Землі"),
"death.attack.pocketsun.meteor.player": ("На %1$s упал кусок Земли, пока он сражался с %2$s", "A piece of Earth fell on %1$s while fighting %2$s", "На %1$s упав шматок Землі, поки він бився з %2$s"),
"pocketsun.info.oxygen": ("Кладите внутрь лёд. Наполняет воздухом закрытую комнату. С энергией лёд расходуется втрое медленнее.", "Put ice inside. Fills a sealed room with air. With power, ice lasts three times longer.", "Кладіть усередину лід. Наповнює повітрям закриту кімнату. З енергією лід витрачається втричі повільніше."),
"pocketsun.info.hydroponic": ("Всегда влажная. Растения на Марсе растут только там, где есть воздух.", "Always moist. On Mars plants only grow where there is air.", "Завжди волога. Рослини на Марсі ростуть лише там, де є повітря."),
"pocketsun.info.scanner": ("Показывает направление к ближайшей базе предшественников.", "Points to the nearest predecessor base.", "Показує напрямок до найближчої бази попередників."),
"pocketsun.info.core": ("Лежит в хранилище на самом дне базы предшественников.", "Lies in the vault at the very bottom of a predecessor base.", "Лежить у сховищі на самому дні бази попередників."),
"pocketsun.info.shard": ("Встречается в обломках Земли и в сундуках предшественников.", "Found in Earth fragments and predecessor chests.", "Трапляється в уламках Землі та скринях попередників."),
"pocketsun.guide.1.title": ("Первые минуты", "First Minutes", "Перші хвилини"),
"pocketsun.guide.1.text": ("В шлеме воздуха на 5 минут, без шлема считаные секунды. У бортового пульта дышать можно всегда: возвращайтесь туда, если баллоны пустеют. Припасы лежат в сундуке внутри упавшего отсека. Кислородный баллон добавляет 3 минуты. Полный скафандр удваивает запас.", "With a helmet you have 5 minutes of air, without one only seconds. You can always breathe near the rocket console: go back there when the tanks run low. Supplies are in the chest inside the fallen module. An oxygen canister adds 3 minutes. A suit with tanks doubles your air.", "У шоломі повітря на 5 хвилин, без шолома лічені секунди. Біля бортового пульта дихати можна завжди: повертайтеся туди, коли балони порожніють. Припаси лежать у скрині всередині відсіку, що впав. Кисневий балон додає 3 хвилини. Скафандр із балонами подвоює запас."),
"pocketsun.guide.2.title": ("Воздух в доме", "Air at Home", "Повітря в домі"),
"pocketsun.guide.2.text": ("Постройте закрытую комнату из целых блоков, поставьте шлюзовую дверь и кислородный распределитель, положите в него лёд. Надпись «Герметично» значит, что можно снять шлем. «Утечка» значит, что где-то щель: ищите открытую дверь, плиты и ступени в стенах. Лёд лежит на полюсе, в пещерах и жилах под песком.", "Build a closed room of full blocks, add an airlock door and an oxygen distributor, and put ice in it. \"Sealed\" means you can take the helmet off. \"Leak\" means there is a gap: check for open doors, slabs and stairs in the walls. Ice is found at the pole, in caves and in veins under the sand.", "Збудуйте закриту кімнату з цілих блоків, поставте шлюзові двері та кисневий розподільник, покладіть у нього лід. Напис «Герметично» означає, що шолом можна зняти. «Витік» означає, що десь щілина: шукайте відчинені двері, плити та сходи у стінах. Лід лежить на полюсі, у печерах і жилах під піском."),
"pocketsun.guide.3.title": ("Еда", "Food", "Їжа"),
"pocketsun.guide.3.text": ("Поставьте гидропонные грядки в герметичной комнате и посадите картофель. Поливать не нужно, нужен свет. Снаружи растения не растут. Другие семена, саженцы и животных ищите у обломков Земли. Лишайник из пещер светится и годится на палки, шерсть и землю.", "Place hydroponic beds in a sealed room and plant potatoes. No watering needed, only light. Plants do not grow outside. Look for other seeds, saplings and animals near fragments of Earth. Cave lichen glows and can be turned into sticks, wool and dirt.", "Поставте гідропонні грядки в герметичній кімнаті й посадіть картоплю. Поливати не треба, потрібне світло. Назовні рослини не ростуть. Інше насіння, саджанці та тварин шукайте біля уламків Землі. Лишайник із печер світиться і годиться на палиці, вовну та землю."),
"pocketsun.guide.4.title": ("Руды", "Ores", "Руди"),
"pocketsun.guide.4.text": ("Гематит даёт железо: он есть почти везде. Медь лежит неглубоко. Титан ищите в каньонах и ниже уровня 56, нужна железная кирка. Сера жёлтая, в чёрном базальте вулканического плато. Киноварь вместо редстоуна, ударные алмазы и гелий-3 лежат в самой глубине. Для гелия нужна титановая кирка.", "Hematite gives iron and is almost everywhere. Copper is shallow. Look for titanium in canyons and below level 56, with an iron pickaxe. Sulfur is yellow, in the black basalt of the volcanic plateau. Cinnabar replaces redstone; impact diamonds and helium-3 lie in the depths. Helium needs a titanium pickaxe.", "Гематит дає залізо: він є майже скрізь. Мідь лежить неглибоко. Титан шукайте в каньйонах і нижче рівня 56, потрібне залізне кайло. Сірка жовта, у чорному базальті вулканічного плато. Кіновар замість редстоуну, ударні алмази та гелій-3 лежать у самій глибині. Для гелію потрібне титанове кайло."),
"pocketsun.guide.5.title": ("Энергия и станки", "Power and Machines", "Енергія та верстати"),
"pocketsun.guide.5.text": ("Солнечная панель работает днём под открытым небом, в бурю почти не даёт тока. Топливный генератор сжигает серу, уголь и дерево. Соедините их кабелем со станками. Компрессор делает из слитков пластины. Топливный завод превращает гелий-3 и две серы в топливный элемент. С энергией распределитель тратит лёд втрое медленнее.", "A solar panel works by day under open sky and gives almost nothing in a storm. The combustion generator burns sulfur, coal and wood. Connect them to machines with cable. The compressor turns ingots into plates. The refinery turns helium-3 and two sulfur into a fuel cell. With power, the distributor uses ice three times slower.", "Сонячна панель працює вдень просто неба, у бурю майже не дає струму. Паливний генератор спалює сірку, вугілля та дерево. З'єднайте їх кабелем із верстатами. Компресор робить зі злитків пластини. Паливний завод перетворює гелій-3 і дві сірки на паливний елемент. З енергією розподільник витрачає лід утричі повільніше."),
"pocketsun.guide.6.title": ("Ракета", "The Rocket", "Ракета"),
"pocketsun.guide.6.text": ("Откройте бортовой пульт и загружайте детали, хоть по частям. 1. Корпус: титановые пластины, стабилизаторы, обтекатель. 2. Жизнеобеспечение: баллоны, еда, герметичное стекло. 3. Топливо: двигатели, баки, топливные элементы. 4. Навигация: ядро из базы предшественников, осколки звезды, медные пластины. После каждого этапа ракета достраивается сама.", "Open the rocket console and load parts, even a few at a time. 1. Hull: titanium plates, fins, nose cone. 2. Life support: canisters, food, pressurized glass. 3. Fuel: engines, tanks, fuel cells. 4. Navigation: the core from a predecessor base, star shards, copper plates. The rocket grows after every stage.", "Відкрийте бортовий пульт і завантажуйте деталі, хоч частинами. 1. Корпус: титанові пластини, стабілізатори, обтічник. 2. Життєзабезпечення: балони, їжа, герметичне скло. 3. Паливо: двигуни, баки, паливні елементи. 4. Навігація: ядро з бази попередників, уламки зірки, мідні пластини. Після кожного етапу ракета добудовується сама."),
"pocketsun.guide.7.title": ("Чужой сигнал", "A Strange Signal", "Чужий сигнал"),
"pocketsun.guide.7.text": ("Сканер из стартового сундука показывает направление к базе предшественников. На поверхности виден разбитый купол, под ним винтовая лестница, пять залов и хранилище. Внутри стоят стражи: возьмите меч, запас баллонов и факелы. Воздуха там нет. Навигационное ядро лежит на самом дне.", "The scanner from the starting chest points to a predecessor base. On the surface you will see a broken dome; below it are a spiral stair, five halls and a vault. Sentinels guard it: bring a sword, spare canisters and torches. There is no air inside. The navigation core lies at the very bottom.", "Сканер зі стартової скрині показує напрямок до бази попередників. На поверхні видно розбитий купол, під ним гвинтові сходи, п'ять залів і сховище. Усередині стоять вартові: візьміть меч, запас балонів і смолоскипи. Повітря там немає. Навігаційне ядро лежить на самому дні."),
"pocketsun.guide.8.title": ("Небо", "The Sky", "Небо"),
"pocketsun.guide.8.text": ("Пылевые бури приходят ночью. Они толкают вас, быстрее тратят воздух и срывают факелы, растения и ковры под открытым небом. Переждите внутри. Обломки Земли падают вдали от построек: сначала дождитесь удара, потом идите к сундуку внутри. Частоту бурь и расход воздуха можно изменить в настройках мода.", "Dust storms come at night. They push you, use up air faster and tear off torches, plants and carpets under open sky. Wait them out inside. Fragments of Earth fall far from buildings: wait for the impact, then go for the chest inside. Storms and air use can be changed in the mod config.", "Пилові бурі приходять уночі. Вони штовхають вас, швидше витрачають повітря і зривають смолоскипи, рослини та килими просто неба. Перечекайте всередині. Уламки Землі падають далеко від будівель: спершу дочекайтеся удару, потім ідіть до скрині всередині. Бурі та витрату повітря можна змінити в налаштуваннях мода."),
}
uk = """block.pocketsun.pocket_sun=Кишенькове Сонце
pocketsun.started=Сонце запалено. Скасувати це вже не можна.
pocketsun.timer=До наднової: %s
pocketsun.restored=Гравців повернено у виживання.
pocketsun.nothing_to_restore=Вибуху ще не було.
pocketsun.finale.title=Наднова
pocketsun.finale.earth_gone=Землі більше немає.
pocketsun.finale.universe_lives=А всесвіт живе далі.
pocketsun.finale.to_be_continued=ДАЛІ БУДЕ...
pocketsun.finale.continue=Висадитися на Марс
block.pocketsun.mars_regolith=Марсіанський реголіт
block.pocketsun.mars_sand=Марсіанський пісок
block.pocketsun.mars_stone=Марсіанський камінь
block.pocketsun.mars_cobblestone=Марсіанський кругляк
block.pocketsun.ochre_stone=Вохристий пісковик
block.pocketsun.pale_stone=Блідий пісковик
block.pocketsun.mars_basalt=Марсіанський базальт
block.pocketsun.salt_crust=Соляна кірка
block.pocketsun.mars_ice=Марсіанський лід
block.pocketsun.mars_bricks=Марсіанська цегла
block.pocketsun.polished_mars_stone=Полірований марсіанський камінь
block.pocketsun.mars_brick_stairs=Сходи з марсіанської цегли
block.pocketsun.mars_brick_slab=Плита з марсіанської цегли
block.pocketsun.hematite_ore=Гематитова руда
block.pocketsun.mars_copper_ore=Марсіанська мідна руда
block.pocketsun.titanium_ore=Титанова руда
block.pocketsun.sulfur_ore=Сірчана руда
block.pocketsun.cinnabar_ore=Кіноварна руда
block.pocketsun.impact_diamond_ore=Ударні алмази
block.pocketsun.helium_ore=Гелій-3 у базальті
block.pocketsun.titanium_block=Титановий блок
block.pocketsun.hull_plating=Обшивка корпусу
block.pocketsun.hull_stairs=Сходи з обшивки
block.pocketsun.hull_slab=Плита з обшивки
block.pocketsun.hull_glass=Герметичне скло
block.pocketsun.hull_light=Бортовий світильник
block.pocketsun.airlock_door=Шлюзові двері
block.pocketsun.ancient_metal=Давній метал
block.pocketsun.ancient_tile=Давня плитка
block.pocketsun.ancient_lamp=Давній світильник
block.pocketsun.fusion_crust=Оплавлена кірка
block.pocketsun.dormant_sun=Сонце, що спить
block.pocketsun.mars_lichen=Лишайник, що світиться
block.pocketsun.aurorite_crystal=Кристал авроріту
block.pocketsun.sulfur_vent=Сірчане джерело
block.pocketsun.hydroponic_bed=Гідропонна грядка
block.pocketsun.oxygen_generator=Кисневий розподільник
block.pocketsun.rocket_console=Бортовий пульт
item.pocketsun.raw_titanium=Рудний титан
item.pocketsun.titanium_ingot=Титановий злиток
item.pocketsun.sulfur=Сірка
item.pocketsun.helium_crystal=Кристал гелію-3
item.pocketsun.star_shard=Уламок зірки
item.pocketsun.navigation_core=Навігаційне ядро
item.pocketsun.oxygen_canister=Кисневий балон
item.pocketsun.signal_scanner=Сканер сигналів
item.pocketsun.martian_tablet=Запис попередників
item.pocketsun.spacesuit_helmet=Шолом скафандра
item.pocketsun.spacesuit_chestplate=Скафандр із балонами
item.pocketsun.spacesuit_leggings=Штани скафандра
item.pocketsun.spacesuit_boots=Черевики скафандра
item.pocketsun.titanium_pickaxe=Титанове кайло
item.pocketsun.titanium_axe=Титанова сокира
item.pocketsun.titanium_shovel=Титанова лопата
item.pocketsun.titanium_sword=Титановий меч
item.pocketsun.dust_crawler_spawn_egg=Яйце виклику пилового повзуна
item.pocketsun.sentinel_spawn_egg=Яйце виклику вартового
entity.pocketsun.dust_crawler=Пиловий повзун
entity.pocketsun.sentinel=Вартовий
entity.pocketsun.earth_meteor=Уламок Землі
biome.pocketsun.rust_plains=Іржаві рівнини
biome.pocketsun.dune_sea=Море дюн
biome.pocketsun.valles_canyon=Долини Маринера
biome.pocketsun.table_mountains=Столові гори
biome.pocketsun.tharsis_highlands=Плато Фарсида
biome.pocketsun.salt_flats=Дно давнього моря
biome.pocketsun.polar_cap=Полярна шапка
biome.pocketsun.lichen_caves=Лишайникові печери
biome.pocketsun.frozen_caves=Крижані печери
biome.pocketsun.aurorite_caves=Авророві печери
itemGroup.pocketsun.mars=Кишенькове Сонце: Марс
pocketsun.chapter2=РОЗДІЛ 2: МАРС
pocketsun.chapter2.sub=Ракету розбито. Повітря на п'ять хвилин.
pocketsun.air.low=Кисень закінчується!
item.pocketsun.oxygen_canister.tip=ПКМ: +3 хвилини повітря
item.pocketsun.signal_scanner.tip=ПКМ: шукає чужий сигнал під піском
item.pocketsun.martian_tablet.number=Запис %s з %s
pocketsun.generator.idle=Тут і так можна дихати
pocketsun.generator.empty=Потрібен лід
pocketsun.generator.starting=Генератор запускається…
pocketsun.generator.sealed=Герметично: %s, об'єм %s
pocketsun.generator.leak=Витік повітря: %s
pocketsun.scanner.none=Сигналів немає
pocketsun.scanner.here=Джерело сигналу просто під вами
pocketsun.scanner.found=Сигнал: %s блоків на %s
pocketsun.side.north=північ
pocketsun.side.south=південь
pocketsun.side.east=схід
pocketsun.side.west=захід
pocketsun.side.north_east=північний схід
pocketsun.side.north_west=північний захід
pocketsun.side.south_east=південний схід
pocketsun.side.south_west=південний захід
pocketsun.storm.soon=На обрії пилова буря. Приберіть усе незакріплене.
pocketsun.storm.start=Почалася пилова буря!
pocketsun.storm.over=Буря вщухає
pocketsun.meteor=У небі уламок Землі
pocketsun.dormant_sun=Усередині повільно б'ється друге серце. Не будіть його.
pocketsun.rocket.title=Бортовий пульт
pocketsun.rocket.load=Завантажити матеріали
pocketsun.rocket.rations=Будь-яка їжа
pocketsun.rocket.stage1=Корпус
pocketsun.rocket.stage2=Життєзабезпечення
pocketsun.rocket.stage3=Паливо
pocketsun.rocket.stage4=Навігація
pocketsun.rocket.stage1.done=Корпус відновлено
pocketsun.rocket.stage2.done=Системи дихають
pocketsun.rocket.stage3.done=Баки повні
pocketsun.rocket.ready=РАКЕТА ГОТОВА
pocketsun.rocket.ready.sub=Курс до наступної планети прокладено
pocketsun.rocket.course=Усі системи в нормі. Курс із навігаційного ядра веде далі від Сонця. Політ відбудеться в наступному розділі.
pocketsun.tablet.1.title=Запис 1. Купол
pocketsun.tablet.1.text=Якщо ти читаєш це, значить, ти дихаєш під нашим куполом або під тим, що від нього лишилося. Колись тут був берег. Діти бігали до води й поверталися з мокрими ногами. Тепер води немає, і берега немає. Спускайся. Ми лишили двері відчиненими.
pocketsun.tablet.2.title=Запис 2. Теплиця
pocketsun.tablet.2.text=Урожай знову загинув. Світло стало іншим: спершу золотим, потім білим. Рослини тягнулися до нього й згоряли. Садівник каже, що лишайник переживе нас усіх. Він світиться в печерах і не просить ні сонця, ні нас.
pocketsun.tablet.3.title=Запис 3. Житловий відсік
pocketsun.tablet.3.text=Ми назвали його кишеньковим сонцем. Маленьке, тепле, його можна було взяти в руки. Інженери обіцяли, що зим більше не буде. Ми поставили його на головній площі й влаштували свято. Музика грала три хвилини.
pocketsun.tablet.4.title=Запис 4. Лабораторія
pocketsun.tablet.4.text=Його не можна погасити. Ми перевірили все. Воно росте, виштовхує нас хвилями, змінює колір. Коли зірка стала блакитною, ми зрозуміли, що це не лампа, а яйце. Їх було два. Друге ще спить. Ми сховали його глибше, ніж уміємо копати.
pocketsun.tablet.5.title=Запис 5. Реактор
pocketsun.tablet.5.text=Повітря тане. Вартові отримали останній наказ: нікого не підпускати до сховища. Вони не зрозуміють, якщо прийде друг. Пробач нам за це. Гелій у глибинних породах ще годиться для польоту, ми самі на нього розраховували. Забракло одного дня.
pocketsun.tablet.6.title=Запис 6. Сховище
pocketsun.tablet.6.text=Ми бачили вашу планету. Блакитну, з вогнями на нічному боці. Ми надіслали вам попередження, але, здається, ви сприйняли його за креслення. Візьми навігаційне ядро. Там курс туди, звідки сонця прийшли до нас. Не буди друге. І не зупиняйся на Марсі.
advancement.pocketsun.landing=Червона земля
advancement.pocketsun.landing.desc=Висадіться на Марс
advancement.pocketsun.breathe=Глибокий вдих
advancement.pocketsun.breathe.desc=Наповніть повітрям герметичне приміщення
advancement.pocketsun.titanium=Міцніше за залізо
advancement.pocketsun.titanium.desc=Виплавте титановий злиток
advancement.pocketsun.suit=Вихід назовні
advancement.pocketsun.suit.desc=Зберіть скафандр із балонами: повітря вдвічі більше
advancement.pocketsun.earth_rain=Дощ із дому
advancement.pocketsun.earth_rain.desc=Побачте падіння уламка Землі
advancement.pocketsun.not_first=Ми тут не перші
advancement.pocketsun.not_first.desc=Знайдіть запис попередників
advancement.pocketsun.second_sun=Друге сонце
advancement.pocketsun.second_sun.desc=Заберіть навігаційне ядро зі сховища
advancement.pocketsun.helium=Паливо зірок
advancement.pocketsun.helium.desc=Здобудьте гелій-3 у глибині
advancement.pocketsun.hull=Знову в строю
advancement.pocketsun.hull.desc=Завершіть перший етап ремонту ракети
advancement.pocketsun.ready=Курс прокладено
advancement.pocketsun.ready.desc=Повністю відновіть ракету
block.pocketsun.solar_panel=Сонячна панель
block.pocketsun.combustion_generator=Паливний генератор
block.pocketsun.compressor=Компресор
block.pocketsun.fuel_refinery=Паливний завод
block.pocketsun.cable=Силовий кабель
block.pocketsun.machine_frame=Корпус машини
block.pocketsun.titanium_factory_block=Титановий заводський блок
block.pocketsun.titanium_panel=Титанова панель
block.pocketsun.titanium_pillar=Титанова колона
block.pocketsun.glowing_pillar=Колона, що світиться
block.pocketsun.hazard_panel=Панель із розміткою
block.pocketsun.rocket_shell=Обшивка ракети
block.pocketsun.launch_pad=Стартова плита
block.pocketsun.chiseled_mars_stone=Різьблений марсіанський камінь
block.pocketsun.mars_pillar=Марсіанська колона
item.pocketsun.titanium_plate=Титанова пластина
item.pocketsun.iron_plate=Залізна пластина
item.pocketsun.copper_plate=Мідна пластина
item.pocketsun.titanium_rod=Титановий стрижень
item.pocketsun.rocket_nose_cone=Носовий обтічник
item.pocketsun.rocket_fin=Стабілізатор ракети
item.pocketsun.rocket_engine=Ракетний двигун
item.pocketsun.fuel_tank=Паливний бак
item.pocketsun.fuel_cell=Паливний елемент
pocketsun.generator.power=З енергією (10 FE/t) лід витрачається втричі повільніше.
advancement.pocketsun.power=Світло для колонії
advancement.pocketsun.power.desc=Отримайте сонячну панель
advancement.pocketsun.plates=Під тиском
advancement.pocketsun.plates.desc=Спресуйте титанову пластину в компресорі
advancement.pocketsun.engine=Серце ракети
advancement.pocketsun.engine.desc=Зберіть ракетний двигун"""
uk = dict(l.split("=", 1) for l in uk.splitlines())
out = {}
for f, k in (("ru_ru", 0), ("en_us", 1)):
    j = json.load(open(L+f+".json")); j.update({a: v[k] for a, v in new.items()}); out[f] = j
out["uk_ua"] = {**uk, **{a: v[2] for a, v in new.items()}}
for f, j in out.items(): json.dump(j, open(L+f+".json", "w"), indent=1, ensure_ascii=False)
for f in ("en_us", "uk_ua"): assert set(out[f]) == set(out["ru_ru"]), (f, set(out[f]) ^ set(out["ru_ru"]))
print("lang ok", len(out["uk_ua"]))
