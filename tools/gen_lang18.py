"""4.2.1: справочник короткими пунктами по главам, запас воздуха скафандров. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
G = """#1|Первые минуты|First Minutes|Перші хвилини
Воздух: в шлеме хватает на 5 минут, без шлема на считаные секунды.|Air: a helmet holds 5 minutes, without one you have seconds.|Повітря: у шоломі вистачає на 5 хвилин, без шолома на лічені секунди.
Укрытие: у бортового пульта дышать можно всегда.|Shelter: you can always breathe near the ship console.|Укриття: біля бортового пульта дихати можна завжди.
Припасы: сундук лежит в грузовом отсеке рядом с ракетой.|Supplies: the chest is in the cargo bay next to the rocket.|Припаси: скриня лежить у вантажному відсіку поруч із ракетою.
Запас побольше: баллон даёт 3 минуты, нагрудник скафандра доводит запас до 10.|More air: a canister gives 3 minutes, the suit chestplate raises the limit to 10.|Більший запас: балон дає 3 хвилини, нагрудник скафандра доводить запас до 10.
#2|Воздух в доме|Air at Home|Повітря в домі
Что нужно: закрытая комната из целых блоков, шлюзовая дверь и кислородный распределитель со льдом.|You need: a closed room of full blocks, an airlock door and an oxygen distributor with ice.|Що потрібно: закрита кімната з цілих блоків, шлюзові двері та кисневий розподільник із льодом.
«Герметично»: шлем можно снять.|"Sealed": the helmet can come off.|«Герметично»: шолом можна зняти.
«Утечка»: ищите открытую дверь, плиты и ступени в стенах.|"Leak": look for an open door, slabs or stairs in the walls.|«Витік»: шукайте відчинені двері, плити та сходи у стінах.
Лёд: на полюсе, в пещерах и жилах под песком.|Ice: at the pole, in caves and in veins under the sand.|Лід: на полюсі, у печерах і жилах під піском.
#3|Еда|Food|Їжа
Грядка: гидропоника в герметичной комнате и свет. Поливать не нужно.|Farm: hydroponic beds in a sealed room and light. No watering.|Грядка: гідропоніка в герметичній кімнаті та світло. Поливати не треба.
Семена: картофель есть на старте, остальное ищите у обломков Земли.|Seeds: you start with potatoes, look for the rest near Earth fragments.|Насіння: картопля є на старті, решту шукайте біля уламків Землі.
Лишайник: светится, годится на палки, шерсть и землю.|Lichen: glows and makes sticks, wool and dirt.|Лишайник: світиться, годиться на палиці, вовну та землю.
#4|Руды|Ores|Руди
Близко: железо и уголь почти везде, медь и кварц неглубоко.|Shallow: iron and coal almost everywhere, copper and quartz near the surface.|Близько: залізо й вугілля майже всюди, мідь і кварц неглибоко.
Титан: в каньонах и ниже уровня 56, нужна железная кирка.|Titanium: in canyons and below level 56, needs an iron pickaxe.|Титан: у каньйонах і нижче рівня 56, потрібне залізне кайло.
Глубоко: золото, лазурит, редстоун, алмазы. Изумруды в горах.|Deep: gold, lapis, redstone, diamonds. Emeralds are in the mountains.|Глибоко: золото, лазурит, редстоун, алмази. Смарагди в горах.
Сера: жёлтая, больше всего на вулканическом плато.|Sulfur: yellow, most of it on the volcanic plateau.|Сірка: жовта, найбільше на вулканічному плато.
Гелий-3: нужна титановая или алмазная кирка.|Helium-3: needs a titanium or diamond pickaxe.|Гелій-3: потрібне титанове або алмазне кайло.
#5|Энергия и станки|Power and Machines|Енергія та верстати
Солнечная панель: днём под открытым небом, в бурю почти не работает.|Solar panel: by day under the open sky, almost nothing in a storm.|Сонячна панель: удень просто неба, у бурю майже не працює.
Топливный генератор: сжигает серу, уголь и дерево.|Combustion generator: burns sulfur, coal and wood.|Паливний генератор: спалює сірку, вугілля та дерево.
Компрессор: прессует слитки в пластины. Соедините станки кабелем.|Compressor: presses ingots into plates. Connect machines with cable.|Компресор: пресує зливки у пластини. З'єднайте верстати кабелем.
Топливный завод: гелий-3 и две серы дают топливный элемент.|Fuel refinery: helium-3 and two sulfur make a fuel cell.|Паливний завод: гелій-3 і дві сірки дають паливний елемент.
#6|Ракета|Rocket|Ракета
Сборочный стол: ставьте внутрь ракеты, снаружи он не работает.|Assembly table: place it inside the rocket, it does not work outside.|Складальний стіл: ставте всередину ракети, зовні він не працює.
Этапы: корпус, жизнеобеспечение, топливо, навигация. Детали можно сдавать частями.|Stages: hull, life support, fuel, navigation. Parts can be delivered bit by bit.|Етапи: корпус, життєзабезпечення, паливо, навігація. Деталі можна здавати частинами.
Навигационное ядро: лежит в древней базе.|Navigation core: found in an ancient base.|Навігаційне ядро: лежить у давній базі.
Пульт: появляется в готовой ракете. На нём запасы, карта и запуск. Всё, что внутри, летит с вами.|Console: appears in the finished rocket with supplies, map and launch. Everything inside flies with you.|Пульт: з'являється в готовій ракеті. На ньому запаси, карта й запуск. Усе, що всередині, летить із вами.
#7|Чужой сигнал|Alien Signal|Чужий сигнал
Сканер: показывает, где база предшественников. Сверху виден разбитый купол.|Scanner: points to the forerunner base. A broken dome marks it.|Сканер: показує, де база попередників. Зверху видно розбитий купол.
Внутри: пять залов, стражи и хранилище. Воздуха нет.|Inside: five halls, guards and a vault. No air.|Усередині: п'ять залів, вартові та сховище. Повітря немає.
Возьмите: меч, баллоны, факелы. Ядро лежит на самом дне.|Take: a sword, canisters, torches. The core is at the very bottom.|Візьміть: меч, балони, смолоскипи. Ядро лежить на самому дні.
#8|Небо|Sky|Небо
Пылевая буря: приходит ночью, толкает, быстрее тратит воздух и срывает факелы и растения.|Dust storm: comes at night, pushes you, uses more air and tears off torches and plants.|Пилова буря: приходить уночі, штовхає, швидше витрачає повітря та зриває смолоскипи й рослини.
Обломки Земли: дождитесь удара, потом идите к сундуку внутри.|Earth fragments: wait for the impact, then go for the chest inside.|Уламки Землі: дочекайтеся удару, потім ідіть до скрині всередині.
#9|Марсоходы|Rovers|Марсоходи
Найденные: стоят по всей планете. Вставьте новый модуль управления, и машина заработает.|Found: they stand all over the planet. Fit a new control module and the machine works.|Знайдені: стоять по всій планеті. Вставте новий модуль керування, і машина запрацює.
Свои: собирайте на столе. «Искра» ищет артефакты, «Близнец» всего понемногу, «Атлас» бурит, «Кочевник» возит вас.|Your own: assemble at the table. Spark finds artefacts, Twin a bit of everything, Atlas drills, Nomad carries you.|Свої: складайте на столі. «Іскра» шукає артефакти, «Близнюк» усього потроху, «Атлас» бурить, «Кочівник» возить вас.
Уход: заряд от солнца или топливного элемента, ремонт железной пластиной.|Care: charge from the sun or a fuel cell, repair with an iron plate.|Догляд: заряд від сонця або паливного елемента, ремонт залізною пластиною.
#10|Живое|Living Things|Живе
Где: только там, где жили предшественники, на древней почве. Выкопанная почва рассыпается.|Where: only where the forerunners lived, on ancient soil. Dug up soil crumbles.|Де: лише там, де жили попередники, на давньому ґрунті. Викопаний ґрунт розсипається.
Польза: кислородный плод даёт минуту воздуха, тростник плавится в стекло, цветы дают красители.|Use: oxyfruit gives a minute of air, reed smelts into glass, flowers make dyes.|Користь: кисневий плід дає хвилину повітря, очерет плавиться у скло, квіти дають барвники.
#11|Подземелья|Dungeons|Підземелля
Как найти: сканером, если использовать его крадучись.|How to find: use the scanner while sneaking.|Як знайти: сканером, якщо використати його крадучись.
Ключ: сокровищница закрыта светящейся печатью, ключ лежит в том же подземелье.|Key: the treasury is behind a glowing seal, the key is in the same dungeon.|Ключ: скарбниця закрита сяйливою печаткою, ключ лежить у тому ж підземеллі.
Верховный страж: ждёт в храме, катакомбах, склепе и цитадели.|High guardian: waits in the temple, catacombs, crypt and citadel.|Верховний вартовий: чекає в храмі, катакомбах, склепі та цитаделі.
Храм Солнца: пол осыпается, но резные кирпичи безопасны.|Temple of the Sun: the floor crumbles, carved bricks are safe.|Храм Сонця: підлога осипається, але різьблена цегла безпечна.
#12|Живность и погода|Wildlife and Weather|Живність і погода
Безобидные: тушканчики и скаты, из них получают кожу.|Harmless: hoppers and rays, they give leather.|Безпечні: тушканчики та скати, з них отримують шкіру.
Скалокраб: валун с блестящим кристаллом может ожить.|Rock crab: a boulder with a shiny crystal may come alive.|Скелекраб: валун із блискучим кристалом може ожити.
Песчаный червь: бьёт снизу. Не стойте на месте или заберитесь на камень.|Sand worm: strikes from below. Keep moving or climb a rock.|Піщаний черв: б'є знизу. Не стійте на місці або вилізьте на камінь.
Редкая погода: ледяной туман, углекислый снег, сияние, метеорный дождь.|Rare weather: ice fog, dry snow, aurora, meteor shower.|Рідкісна погода: крижаний туман, вуглекислий сніг, сяйво, метеорний дощ.
#13|Своя база|Your Base|Своя база
Складной купол: сам развернётся на ровном грунте. Внутри воздух, кровать, пульт и солнечное поле.|Dome kit: unfolds on flat ground with air, a bed, a monitor and a solar field.|Складаний купол: сам розгорнеться на рівному ґрунті. Усередині повітря, ліжко, пульт і сонячне поле.
Секции обшивки: главная часть цены. Разбирать купол ради блоков невыгодно.|Hull sections: most of the price. Taking a dome apart for blocks does not pay.|Секції обшивки: головна частина ціни. Розбирати купол заради блоків невигідно.
Переход: соединяет купола. Две двери шлюза никогда не открыты вместе.|Tunnel: joins domes. The two airlock doors are never open together.|Перехід: з'єднує куполи. Двоє дверей шлюзу ніколи не відчинені разом.
Не забывайте: добавлять лёд. Бур ставьте на грунт, рядом сундук.|Remember: add ice. Put a drill on the ground with a chest beside it.|Не забувайте: додавати лід. Бур ставте на ґрунт, поруч скриню.
#14|Марсотрясения|Marsquakes|Марсотруси
Сначала: далёкий гул. Потом равнина раскрывается трещиной.|First: a distant rumble. Then the plain opens up.|Спершу: далекий гул. Потім рівнина розкривається тріщиною.
Внутри: каверна с рудой и кристаллами недр, больше их нигде нет.|Inside: a cavern with ore and depth crystals found nowhere else.|Усередині: каверна з рудою та кристалами надр, більше їх ніде немає.
Опасность: в пещерах сыплются камни, выходите наружу.|Danger: rocks fall in caves, get outside.|Небезпека: у печерах сиплеться каміння, виходьте назовні.
Сейсмограф: предупредит за полминуты и покажет последний разлом.|Seismograph: warns half a minute ahead and shows the latest rift.|Сейсмограф: попередить за пів хвилини й покаже останній розлам.
#15|Вулканы и метеориты|Volcanoes and Meteorites|Вулкани та метеорити
Вулкан: сканер покажет ближайший. Внутри пустая камера и лавовые трубки, только там есть никель.|Volcano: the scanner shows the nearest. Inside are an empty chamber and lava tubes, the only place with nickel.|Вулкан: сканер покаже найближчий. Усередині порожня камера й лавові трубки, лише там є нікель.
Иридий: в ядре упавшего метеорита. Место придёт сообщением.|Iridium: in the core of a fallen meteorite. You get a message with the place.|Іридій: у ядрі метеорита, що впав. Місце прийде повідомленням.
Тихоходки: с них бутылкой собирают гель.|Tardigrades: collect gel from them with a bottle.|Тихоходи: з них пляшкою збирають гель.
Кремниевые черви: слепы и ползут на звук кирки, крадитесь.|Silicon worms: blind, they come to the sound of a pickaxe, so sneak.|Кремнієві черви: сліпі й повзуть на звук кайла, крадіться.
#16|Заряд бури|Storm Charge|Заряд бурі
Заряд: пыль трётся о скафандр. Тронете металл, и ударит током.|Charge: dust rubs against the suit. Touch metal and you get a shock.|Заряд: пил треться об скафандр. Торкнетеся металу, і вдарить струмом.
Защита: антистатический браслет в инвентаре или касание заземлителя.|Protection: a grounding strap in the inventory or touching a grounding rod.|Захист: антистатичний браслет в інвентарі або дотик до заземлювача.
Станки: под открытым небом нужен заземлитель в 14 блоках. Складные купола ставят его сами.|Machines: in the open they need a grounding rod within 14 blocks. Dome kits place one.|Верстати: просто неба потрібен заземлювач у 14 блоках. Складані куполи ставлять його самі.
#17|Реактор Сабатье|Sabatier Reactor|Реактор Сабатьє
Что делает: из воздуха Марса и льда выходят метан и вода.|What it does: makes methane and water from Martian air and ice.|Що робить: з повітря Марса та льоду виходять метан і вода.
Место: снаружи или в стене купола, иначе дышать ему нечем.|Place: outside or in a dome wall, otherwise it has nothing to breathe.|Місце: зовні або у стіні купола, інакше йому немає чим дихати.
Катализатор: слитка никеля хватает на шестнадцать баллонов.|Catalyst: a nickel ingot lasts for sixteen cells.|Каталізатор: зливка нікелю вистачає на шістнадцять балонів.
Вода: забирайте ведром. В распределитель рядом она уходит сама.|Water: take it with a bucket. It flows into a nearby distributor by itself.|Вода: забирайте відром. У розподільник поруч вона тече сама.
#18|Маглев|Maglev|Маглев
Поезд: парит над рельсами без топлива. К головному вагону цепляется до восьми грузовых.|Train: floats over the rails with no fuel. The engine pulls up to eight cargo cars.|Потяг: ширяє над рейками без палива. До головного вагона чіпляється до восьми вантажних.
Автопилот: щёлкните по головному вагону крадучись.|Autopilot: click the engine while sneaking.|Автопілот: клацніть по головному вагону крадучись.
Станция: стоянка пять секунд, погрузка или разгрузка из сундуков в двух блоках от пути.|Station: a five second stop, loading or unloading chests within two blocks of the track.|Станція: стоянка п'ять секунд, завантаження або розвантаження зі скринь у двох блоках від колії.
#19|Парниковый генератор|Greenhouse Generator|Парниковий генератор
Башня: двенадцать блоков в высоту. Голограмма покажет ярусы, щелчок крадучись расставит блоки.|Tower: twelve blocks tall. A hologram shows the tiers, a sneaking click places the blocks.|Вежа: дванадцять блоків заввишки. Голограма покаже яруси, клік крадучись розставить блоки.
Питание: метан и 300 FE за тик. Кабель ведите к пульту.|Supply: methane and 300 FE per tick. Run the cable to the console.|Живлення: метан і 300 FE за тик. Кабель ведіть до пульта.
Итог: один баллон даёт процент атмосферы.|Result: one cell gives one percent of atmosphere.|Підсумок: один балон дає відсоток атмосфери.
#20|Орбитальные зеркала|Orbital Mirrors|Орбітальні дзеркала
Станция: запускает до двенадцати зеркал. Без тока они отворачиваются.|Station: launches up to twelve mirrors. Without power they turn away.|Станція: запускає до дванадцяти дзеркал. Без струму вони відвертаються.
Тепло и газ: нужны вместе.|Heat and gas: you need both.|Тепло і газ: потрібні разом.
Ступени: 15%% тает лёд, 35%% вода, 60%% дождь, 78%% деревья, 95%% можно снять шлем.|Steps: 15%% ice melts, 35%% water, 60%% rain, 78%% trees, 95%% helmets off.|Щаблі: 15%% тане лід, 35%% вода, 60%% дощ, 78%% дерева, 95%% можна зняти шолом.
#21|Фобос и Деймос|Phobos and Deimos|Фобос і Деймос
Дорога: до Фобоса 10%% запасов, до Деймоса 15%%, обратно столько же.|The trip: 10%% of supplies to Phobos, 15%% to Deimos, the same back.|Дорога: до Фобоса 10%% запасів, до Деймоса 15%%, назад стільки ж.
Фобос: титан, лёд и фобосит для инструментов и ракеты.|Phobos: titanium, ice and phobosite for tools and the rocket.|Фобос: титан, лід і фобосит для інструментів та ракети.
Деймос: золото, алмазы, титан, гелий и кристаллы для топлива.|Deimos: gold, diamonds, titanium, helium and fuel crystals.|Деймос: золото, алмази, титан, гелій і кристали для палива.
Гибель: очнётесь в ракете.|Death: you wake up in the rocket.|Загибель: отямитеся в ракеті.
#22|Второй уровень|Second Tier|Другий рівень
Топливо: упаковщик прессует четыре кристалла Деймоса в пустой стержень.|Fuel: the packer presses four Deimos crystals into an empty rod.|Паливо: пакувальник пресує чотири кристали Деймоса в порожній стрижень.
Ракета: те же четыре этапа, но с деталями из фобосита и кристаллов. Летать во время улучшения можно.|Rocket: the same four stages with phobosite and crystal parts. You can fly while upgrading.|Ракета: ті самі чотири етапи, але з деталями з фобоситу та кристалів. Літати під час поліпшення можна.
Скафандр: воздуха на 20 минут, вдвое больше первого. Полный комплект держит радиацию и жар пять минут.|Suit: 20 minutes of air, twice the first one. The full set holds radiation and heat for five minutes.|Скафандр: повітря на 20 хвилин, удвічі більше за перший. Повний комплект тримає радіацію та жар п'ять хвилин.
#23|Те, кто ждал|Those Who Waited|Ті, хто чекав
Когда: терраформирование на 95%%. Из ледяного склепа донесётся стук.|When: terraforming at 95%%. You will hear knocking from the frost crypt.|Коли: тераформування на 95%%. З крижаного склепу долине стукіт.
Что делать: поставьте фонарь у саркофагов.|What to do: place a lantern by the sarcophagi.|Що робити: поставте ліхтар біля саркофагів.
Посёлок: марсиане строят его у реки и торгуют за древние монеты. Не бейте их.|Village: Martians build it by the river and trade for ancient coins. Do not hit them.|Селище: марсіани будують його біля річки й торгують за давні монети. Не бийте їх.
#24|Венера|Venus|Венера
Дорога: 35%% запасов, пульт требует 70%% на оба пути.|The trip: 35%% of supplies, the console asks for 70%% both ways.|Дорога: 35%% запасів, пульт вимагає 70%% на обидва шляхи.
Жар: полный скафандр держит его, без скафандра 15 секунд. Отдых в ракете или герметичной комнате.|Heat: a full suit holds it, without one you have 15 seconds. Rest in the rocket or a sealed room.|Жар: повний скафандр тримає його, без скафандра 15 секунд. Відпочинок у ракеті або герметичній кімнаті.
Берите с собой: дерево, еду, лёд и хладагент. Снаружи дерево горит, а лёд испаряется.|Bring along: wood, food, ice and coolant. Outside wood burns and ice evaporates.|Беріть із собою: дерево, їжу, лід і холодоагент. Зовні дерево горить, а лід випаровується.
Руды: вольфрам на равнинах и у куполов, висмут на плато, рений и жар-кристаллы в разломах и трубках.|Ores: tungsten on plains and domes, bismuth on the plateau, rhenium and ember crystals in chasms and tubes.|Руди: вольфрам на рівнинах і біля куполів, вісмут на плато, реній і жар-кристали в розламах і трубках.
#25|Лавовые трубки|Lava Tubes|Лавові трубки
Вход: провал в крыше. Его показывают сканер и метеостанция.|Way in: a hole in the roof. The scanner and the weather station show it.|Вхід: провал у даху. Його показують сканер і метеостанція.
Жар-кристаллы: горячие взрываются. Сначала щёлкните ячейкой хладагента или поставьте охладитель.|Ember crystals: hot ones explode. Use a coolant cell first or place a cooler.|Жар-кристали: гарячі вибухають. Спершу клацніть коміркою холодоагенту або поставте охолоджувач.
Остывшие: синеют и держат холод чуть больше минуты.|Cooled ones: turn blue and stay so for a little over a minute.|Остиглі: синіють і тримають холод трохи більше хвилини.
Обвалы: сыплются камни, значит, отходите. В извержение их вчетверо больше.|Cave-ins: if rocks crumble, move away. Eruptions make them four times as frequent.|Обвали: сиплеться каміння, отже, відходьте. Під час виверження їх учетверо більше.
#26|Давление|Pressure|Тиск
Что ломается: стекло первым, потом обшивка. Титан втрое крепче.|What breaks: glass first, then hull. Titanium is three times tougher.|Що ламається: скло першим, потім обшивка. Титан утричі міцніший.
Признаки: скрип, трещины и усталость стен на пульте базы.|Signs: creaking, cracks and wall stress on the base monitor.|Ознаки: скрип, тріщини та втома стін на пульті бази.
Укрепить: щёлкните вольфрамовой пластиной. Одной хватает на четыре блока рядом.|Reinforce: click with a tungsten plate. One is enough for four blocks side by side.|Укріпити: клацніть вольфрамовою пластиною. Однієї вистачає на чотири блоки поруч.
Держат всегда: скала, вольфрам, шлюзовые двери и купол из вольфрама.|Always hold: rock, tungsten, pressure doors and the tungsten dome.|Тримають завжди: скеля, вольфрам, шлюзові двері та купол із вольфраму.
#27|Энергия на Венере|Power on Venus|Енергія на Венері
Ветрогенератор: крутится всегда, на высоте и в ураган сильнее, рядом с другими слабее.|Wind turbine: always turns, stronger up high and in a gale, weaker next to others.|Вітрогенератор: крутиться завжди, на висоті та в ураган сильніше, поруч з іншими слабше.
Термоэлемент: горячее с одной стороны, холодное с другой. Лава и охладитель дают больше всего.|Thermocouple: hot on one side, cold on the other. Lava and a cooler give the most.|Термоелемент: гаряче з одного боку, холодне з іншого. Лава й охолоджувач дають найбільше.
Охладитель: прохлада на шесть блоков для людей, льда и кристаллов.|Cooler: coolness within six blocks for people, ice and crystals.|Охолоджувач: прохолода на шість блоків для людей, льоду та кристалів.
Кислота: сборщик наполняет склянки, в дождь впятеро быстрее. В распределителе она заменяет лёд.|Acid: the collector fills flasks, five times faster in rain. In a distributor it replaces ice.|Кислота: збирач наповнює склянки, у дощ уп'ятеро швидше. У розподільнику вона замінює лід.
#28|Метеостанция|Weather Station|Метеостанція
Прогноз: за минуту до кислоты, грозы, урагана и извержения. На Марсе ждёт бурь.|Forecast: a minute ahead of acid, thunder, gales and eruptions. On Mars it watches for storms.|Прогноз: за хвилину до кислоти, грози, урагану та виверження. На Марсі чекає бур.
Радар: показывает, где рванёт вулкан и где вход в трубку.|Radar: shows where the volcano will blow and where a tube entrance is.|Радар: показує, де рвоне вулкан і де вхід у трубку.
Редстоун: подаёт сигнал, пока опасно.|Redstone: gives a signal while it is dangerous.|Редстоун: подає сигнал, поки небезпечно.
#29|Грузовая ракета|Cargo Rocket|Вантажна ракета
Площадки: поставьте их под открытым небом на обоих концах пути.|Docks: place them under the open sky at both ends of the route.|Майданчики: поставте їх просто неба на обох кінцях шляху.
Рейс: на спутники минута и одна ячейка топлива, на Венеру три минуты и две ячейки.|A trip: a minute and one fuel cell to the moons, three minutes and two cells to Venus.|Рейс: на супутники хвилина й одна комірка палива, на Венеру три хвилини й дві комірки.
Вызов: ракету можно позвать к себе, даже если рядом с ней никого нет.|Calling: you can call the rocket even if nobody is near it.|Виклик: ракету можна покликати до себе, навіть якщо поруч із нею нікого немає.
Челнок: сам летит полным и возвращается пустым. Грузят и разгружают воронки.|Shuttle: leaves full and returns empty by itself. Hoppers load and unload it.|Човник: сам летить повним і повертається порожнім. Вантажать і розвантажують лійки.
#30|Журнал экспедиции|Expedition Journal|Журнал експедиції
Что внутри: места, явления, рекорды и полёты. Заполняется сам.|What is inside: places, events, records and flights. It fills itself.|Що всередині: місця, явища, рекорди та польоти. Заповнюється сам.
Снимки: неудачный можно переснять, если вернуться на место.|Pictures: a bad one can be retaken if you go back.|Знімки: невдалий можна перезняти, якщо повернутися на місце.
Потеряли: соберите новый из книги, медной пластины и редстоуна. Записи останутся.|Lost it: make a new one from a book, a copper plate and redstone. The notes stay.|Загубили: зберіть новий із книги, мідної пластини та редстоуну. Записи залишаться."""
pages, cur = {}, None
for l in G.split("\n"):
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for l in """pocketsun.guide.group.survive|Выживание|Survival|Виживання
pocketsun.guide.group.base|База и энергия|Base and Power|База та енергія
pocketsun.guide.group.travel|Транспорт|Travel|Транспорт
pocketsun.guide.group.mars|Марс|Mars|Марс
pocketsun.guide.group.revive|Марс оживает|Mars Revives|Марс оживає
pocketsun.guide.group.venus|Венера|Venus|Венера
pocketsun.guide.group.mercury|Третий уровень|Third Tier|Третій рівень
pocketsun.suit2.air|Воздуха на двадцать минут, вдвое больше первого скафандра|Twenty minutes of air, twice the first suit|Повітря на двадцять хвилин, удвічі більше за перший скафандр
pocketsun.suit3.air|Воздуха на тридцать минут|Thirty minutes of air|Повітря на тридцять хвилин
advancement.pocketsun.suit2|Второе дыхание|Second Wind|Друге дихання
item.pocketsun.hull_section|Секция обшивки|Hull Section|Секція обшивки
item.pocketsun.hull_section.tip|Сложенный кусок купола. Нужна для складных куполов и переходов.|A folded piece of a dome. Used for dome and tunnel kits.|Складений шматок купола. Потрібна для складаних куполів і переходів.
item.pocketsun.tungsten_section|Вольфрамовая секция|Tungsten Section|Вольфрамова секція
item.pocketsun.tungsten_section.tip|Выдерживает давление Венеры. Нужна для складного купола из вольфрама.|Holds the pressure of Venus. Used for the tungsten dome kit.|Витримує тиск Венери. Потрібна для складаного купола з вольфраму.
pocketsun.pressure.creak|Стены трещат под давлением. Укрепите их вольфрамовыми пластинами: %s %s %s|The walls creak under pressure. Reinforce them with tungsten plates: %s %s %s|Стіни тріщать під тиском. Укріпіть їх вольфрамовими пластинами: %s %s %s""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, k; T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang18", len(T))
