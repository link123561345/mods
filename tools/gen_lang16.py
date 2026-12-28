"""Тексты 4.1.0: лавовые трубки, давление, станки Венеры, метеостанция, скафандр 3 уровня, «Саламандра». Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.ember_cluster|Друза жар-кристаллов|Ember Crystal Cluster|Друза жар-кристалів
block.pocketsun.glazed_basalt|Оплавленный базальт|Glazed Basalt|Оплавлений базальт
block.pocketsun.basalt_fang|Базальтовый потёк|Basalt Fang|Базальтовий потік
block.pocketsun.tungsten_glass|Вольфрамовое стекло|Tungsten Glass|Вольфрамове скло
block.pocketsun.tungsten_light|Вольфрамовый светильник|Tungsten Light|Вольфрамовий світильник
block.pocketsun.wind_turbine|Ветрогенератор|Wind Turbine|Вітрогенератор
block.pocketsun.thermo_plate|Термоэлемент из висмута|Bismuth Thermocouple|Термоелемент із вісмуту
block.pocketsun.cooler|Охладитель|Cooler|Охолоджувач
block.pocketsun.acid_collector|Сборщик кислоты|Acid Collector|Збирач кислоти
block.pocketsun.weather_station|Метеостанция|Weather Station|Метеостанція
item.pocketsun.acid_flask|Склянка с кислотой|Acid Flask|Склянка з кислотою
item.pocketsun.acid_flask.tip|В кислородном распределителе заменяет лёд. Из двух рудных кусков и склянки выходит три слитка.|Replaces ice in the oxygen distributor. Two raw ores and a flask make three ingots.|У кисневому розподільнику замінює лід. З двох шматків руди та склянки виходить три зливки.
item.pocketsun.vault_kit|Складной купол из вольфрама|Tungsten Dome Kit|Складаний купол із вольфраму
item.pocketsun.vault_kit.tip1|Держит давление Венеры. Внутри охладитель, снаружи три ветрогенератора.|Holds the pressure of Venus. Cooler inside, three wind turbines outside.|Тримає тиск Венери. Усередині охолоджувач, зовні три вітрогенератори.
item.pocketsun.vault_kit.tip2|Нужно место: 19 блоков вперёд и 13 в ширину.|Needs room: 19 blocks forward and 13 wide.|Потрібне місце: 19 блоків уперед і 13 завширшки.
item.pocketsun.coolant_cell.tip|Возвращает скафандру две минуты охлаждения, скафандру 3 уровня восемь. Ей же остужают жар-кристаллы.|Gives a suit two minutes of cooling, a tier 3 suit eight. Also cools ember crystals.|Повертає скафандру дві хвилини охолодження, скафандру 3 рівня вісім. Нею ж остуджують жар-кристали.
item.pocketsun.refractory_suit_helmet|Шлем жаростойкого скафандра|Refractory Suit Helmet|Шолом жаростійкого скафандра
item.pocketsun.refractory_suit_chestplate|Нагрудник жаростойкого скафандра|Refractory Suit Chestplate|Нагрудник жаростійкого скафандра
item.pocketsun.refractory_suit_leggings|Штаны жаростойкого скафандра|Refractory Suit Leggings|Штани жаростійкого скафандра
item.pocketsun.refractory_suit_boots|Ботинки жаростойкого скафандра|Refractory Suit Boots|Черевики жаростійкого скафандра
pocketsun.suit3.air|Воздуха на пятнадцать минут|Fifteen minutes of air|Повітря на п'ятнадцять хвилин
pocketsun.suit3.shield|Полный комплект держит жар Венеры двадцать минут, не боится огня и кислоты|The full set holds the heat of Venus for twenty minutes and ignores fire and acid|Повний комплект тримає жар Венери двадцять хвилин, не боїться вогню й кислоти
entity.pocketsun.rover_salamander|Вездеход «Саламандра»|"Salamander" Rover|Всюдихід «Саламандра»
item.pocketsun.rover_salamander|Вездеход «Саламандра»|"Salamander" Rover|Всюдихід «Саламандра»
item.pocketsun.rover_salamander.tip|Закрытая кабина на двоих с воздухом и прохладой. Ездит по лаве и заряжается от её жара.|A sealed cabin for two with air and cooling. Drives on lava and charges from its heat.|Закрита кабіна на двох із повітрям і прохолодою. Їздить по лаві та заряджається від її жару.
pocketsun.rover.melts|%s плавится: эта машина рассчитана на холод|%s is melting: this machine is made for the cold|%s плавиться: ця машина розрахована на холод
pocketsun.ember.hot|Кристалл был горячим и взорвался. Сначала остудите его ячейкой хладагента.|The crystal was hot and exploded. Cool it with a coolant cell first.|Кристал був гарячим і вибухнув. Спершу остудіть його коміркою холодоагенту.
pocketsun.tube.cavein|Свод трещит. Отойдите!|The roof is cracking. Move away!|Склепіння тріщить. Відійдіть!
pocketsun.scanner.tube|Вход в лавовую трубку: %s блоков на %s|Lava tube entrance: %s blocks %s|Вхід у лавову трубку: %s блоків на %s
pocketsun.pressure.creak|Стены трещат под давлением. Укрепите их вольфрамовыми пластинами: %s %s %s|The walls creak under pressure. Reinforce them with tungsten plates: %s %s %s|Стіни тріщать під тиском. Укріпіть їх вольфрамовими пластинами: %s %s %s
pocketsun.pressure.soon|Стена вот-вот лопнет: %s %s %s|A wall is about to burst: %s %s %s|Стіна ось-ось лусне: %s %s %s
pocketsun.pressure.burst|Разгерметизация! Пробоина: %s %s %s|Decompression! Breach at %s %s %s|Розгерметизація! Пробоїна: %s %s %s
pocketsun.base.pressure|Стены устали|Wall stress|Стіни втомлені
pocketsun.base.holds|держат|hold|тримають
pocketsun.acid.sky|Нужно открытое небо Венеры|Needs the open sky of Venus|Потрібне відкрите небо Венери
pocketsun.wind.none|Ветра нет или ротору мешают|No wind or the rotor is blocked|Вітру немає або ротору заважають
pocketsun.wind.crowd|+%s FE/t, рядом ещё %s|+%s FE/t, %s more nearby|+%s FE/t, поруч ще %s
pocketsun.thermo.none|Нет разницы температур|No temperature difference|Немає різниці температур
pocketsun.cooler.off|Нет энергии|No energy|Немає енергії
pocketsun.cooler.on|−%s FE/t, холод на %s блоков|−%s FE/t, cools %s blocks|−%s FE/t, холод на %s блоків
pocketsun.station.soon|Метеостанция: через %s с %s|Weather station: in %s s %s|Метеостанція: через %s с %s
pocketsun.station.erupts|Метеостанция: вулкан рванёт в %s м на %s (%s, %s)|Weather station: the volcano will blow %s m %s (%s, %s)|Метеостанція: вулкан рвоне за %s м на %s (%s, %s)
pocketsun.station.kind.clear|ясно|clear|ясно
pocketsun.station.kind.storm|пылевая буря|dust storm|пилова буря
pocketsun.station.kind.venus_calm|спокойно|calm|спокійно
pocketsun.station.kind.venus_acid|кислотный дождь|acid rain|кислотний дощ
pocketsun.station.kind.venus_storm|гроза|thunderstorm|гроза
pocketsun.station.kind.venus_gale|ураган|gale|ураган
pocketsun.station.kind.venus_eruption|извержение|eruption|виверження
pocketsun.station.now|Сейчас|Now|Зараз
pocketsun.station.next|Дальше|Next|Далі
pocketsun.station.unknown|станет ясно за минуту|known a minute ahead|стане ясно за хвилину
pocketsun.station.temperature|Температура|Temperature|Температура
pocketsun.station.pressure|Давление|Pressure|Тиск
pocketsun.station.wind|Ветер|Wind|Вітер
pocketsun.station.speed|%s м/с|%s m/s|%s м/с
pocketsun.station.metres|%s м|%s m|%s м
pocketsun.station.fire|До извержения|To the eruption|До виверження
pocketsun.station.tube|Трубка|Lava tube|Трубка
pocketsun.station.volcano|Вулкан|Volcano|Вулкан
pocketsun.station.north|С|N|Пн
pocketsun.station.blind|Станции нужно открытое небо Марса или Венеры.|The station needs the open sky of Mars or Venus.|Станції потрібне відкрите небо Марса або Венери.
pocketsun.info.ember|Растёт в лавовых трубках Венеры. Горячий кристалл взрывается под киркой: сначала остудите его ячейкой хладагента или охладителем.|Grows in the lava tubes of Venus. A hot crystal explodes under a pickaxe: cool it first with a coolant cell or a cooler.|Росте в лавових трубках Венери. Гарячий кристал вибухає під кайлом: спершу остудіть його коміркою холодоагенту або охолоджувачем.
pocketsun.info.thermo|Даёт ток, когда с двух противоположных сторон разная температура: например, снизу лава, а сверху охладитель. Чем больше разница, тем больше энергии.|Makes power when two opposite sides differ in temperature: for example lava below and a cooler above. The larger the difference, the more power.|Дає струм, коли з двох протилежних боків різна температура: наприклад, знизу лава, а зверху охолоджувач. Що більша різниця, то більше енергії.
death.attack.pocketsun.crush|%1$s раздавлен воздухом Венеры|%1$s was crushed by the air of Venus|%1$s розчавлений повітрям Венери
death.attack.pocketsun.crush.player|%1$s раздавлен воздухом Венеры, сражаясь с %2$s|%1$s was crushed by the air of Venus while fighting %2$s|%1$s розчавлений повітрям Венери, б'ючись із %2$s
subtitles.pocketsun.implosion|Лопается стена|Wall bursts|Лускає стіна
advancement.pocketsun.tube|Река под камнем|River Under Stone|Ріка під каменем
advancement.pocketsun.tube.desc|Спуститесь в лавовую трубку на Венере|Descend into a lava tube on Venus|Спустіться в лавову трубку на Венері
advancement.pocketsun.ember|Холодная голова|Cool Head|Холодна голова
advancement.pocketsun.ember.desc|Остудите жар-кристалл и добудьте его целым|Cool an ember crystal and mine it intact|Остудіть жар-кристал і добудьте його цілим
advancement.pocketsun.thermo|Огонь и лёд|Fire and Ice|Вогонь і лід
advancement.pocketsun.thermo.desc|Соберите термоэлемент из висмута|Make a bismuth thermocouple|Зберіть термоелемент із вісмуту
advancement.pocketsun.acid|Воздух из кислоты|Air from Acid|Повітря з кислоти
advancement.pocketsun.acid.desc|Наполните склянку кислотой из облаков Венеры|Fill a flask with acid from the clouds of Venus|Наповніть склянку кислотою з хмар Венери
advancement.pocketsun.station|Прогноз: пекло|Forecast: Hell|Прогноз: пекло
advancement.pocketsun.station.desc|Соберите метеостанцию|Build a weather station|Зберіть метеостанцію
advancement.pocketsun.crushed|Девяносто атмосфер|Ninety Atmospheres|Дев'яносто атмосфер
advancement.pocketsun.crushed.desc|Увидьте, как давление Венеры ломает стену|See the pressure of Venus break a wall|Побачте, як тиск Венери ламає стіну
advancement.pocketsun.reinforce|Второй слой|Second Layer|Другий шар
advancement.pocketsun.reinforce.desc|Укрепите обшивку вольфрамовой пластиной|Reinforce hull plating with a tungsten plate|Укріпіть обшивку вольфрамовою пластиною
advancement.pocketsun.vault|Дом на Венере|A Home on Venus|Дім на Венері
advancement.pocketsun.vault.desc|Разверните купол из вольфрама|Deploy the tungsten dome|Розгорніть купол із вольфраму
advancement.pocketsun.salamander|По лаве как по дороге|Lava Is a Road|По лаві, як по дорозі
advancement.pocketsun.salamander.desc|Сядьте в «Саламандру» на Венере|Board the "Salamander" on Venus|Сядьте в «Саламандру» на Венері
advancement.pocketsun.suit3|Одет для пекла|Dressed for Hell|Одягнений для пекла
advancement.pocketsun.suit3.desc|Соберите полный жаростойкий скафандр|Assemble the full refractory suit|Зберіть повний жаростійкий скафандр
pocketsun.guide.25.title|Лавовые трубки|Lava Tubes|Лавові трубки
pocketsun.guide.25.text|Под равнинами и куполами Венеры тянутся туннели с лавовыми реками. Вход - провал, где крыша рухнула: его показывают сканер сигналов и метеостанция. На стенах растут жар-кристаллы и рений. Горячий кристалл под киркой взрывается и поджигает соседей: сначала щёлкните по нему ячейкой хладагента или поставьте рядом охладитель. Остывшие синеют, холод держится чуть больше минуты. Свод иногда рушится: увидели, что сыплются камни, отходите. Во время извержений обвалы вчетверо чаще. Глубоко внизу жарче, охлаждение тратится быстрее.|Tunnels with rivers of lava run beneath the plains and domes of Venus. The way in is a pit where the roof has collapsed: the signal scanner and the weather station point to it. Ember crystals and rhenium grow on the walls. A hot crystal explodes under a pickaxe and sets off its neighbours: use a coolant cell on it first or put a cooler nearby. Cooled crystals turn blue and stay so for a little over a minute. The roof falls at times: if you see crumbs, move away. During eruptions cave-ins are four times as frequent. It is hotter down there and cooling runs out faster.|Під рівнинами й куполами Венери тягнуться тунелі з лавовими ріками. Вхід - провал, де дах обвалився: його показують сканер сигналів і метеостанція. На стінах ростуть жар-кристали та реній. Гарячий кристал під кайлом вибухає й підпалює сусідів: спершу клацніть по ньому коміркою холодоагенту або поставте поруч охолоджувач. Остиглі синіють, холод тримається трохи більше хвилини. Склепіння часом обвалюється: побачили, що сиплеться каміння, відходьте. Під час вивержень обвали вчетверо частіші. Глибоко внизу спекотніше, охолодження витрачається швидше.
pocketsun.guide.26.title|Давление|Pressure|Тиск
pocketsun.guide.26.text|Воздух Венеры в девяносто раз плотнее земного и ломает обычные стены. Герметичная комната держится несколько минут: стекло сдаётся первым, потом обшивка, титан втрое крепче. Перед поломкой слышен скрип, на блоке видны трещины, а пульт базы показывает усталость стен. Щёлкните по обшивке или стеклу вольфрамовой пластиной: блок сразу станет вольфрамовым и выдержит всё. Скала, вольфрам и шлюзовые двери держат всегда. Складной купол из вольфрама разворачивается готовым. На Марсе и спутниках такого давления нет.|The air of Venus is ninety times denser than on Earth and it breaks ordinary walls. A sealed room lasts a few minutes: glass gives in first, then hull plating, titanium is three times tougher. Before a wall breaks you hear creaking and see cracks, and the base monitor shows wall stress. Use a tungsten plate on hull plating or glass: the block turns into tungsten at once and holds for good. Rock, tungsten and pressure doors always hold. The tungsten dome kit unfolds ready to use. Mars and its moons have no such pressure.|Повітря Венери в дев'яносто разів щільніше за земне й ламає звичайні стіни. Герметична кімната тримається кілька хвилин: скло здається першим, потім обшивка, титан утричі міцніший. Перед поломкою чути скрип, на блоці видно тріщини, а пульт бази показує втому стін. Клацніть по обшивці чи склу вольфрамовою пластиною: блок одразу стане вольфрамовим і витримає все. Скеля, вольфрам і шлюзові двері тримають завжди. Складаний купол із вольфраму розгортається готовим. На Марсі та супутниках такого тиску немає.
pocketsun.guide.27.title|Энергия и кислота|Power and Acid|Енергія та кислота
pocketsun.guide.27.text|Солнца под облаками почти нет. Ветрогенератор крутится всегда, на высоте и в ураган сильнее, рядом с соседями слабее; на Марсе он ждёт бури. Термоэлемент из висмута даёт ток, когда с одной стороны горячо, а с противоположной холодно: лава против воздуха - уже хорошо, лава против охладителя - втрое лучше. В холодных мирах лава от этого застывает. Охладитель спасает людей без укрытия, бережёт лёд и остужает кристаллы. Сборщик кислоты наполняет склянки, в кислотный дождь впятеро быстрее. Кислота заменяет лёд в распределителе воздуха.|There is almost no sun below the clouds. A wind turbine always turns, stronger up high and in a gale, weaker next to others; on Mars it waits for a storm. A bismuth thermocouple makes power when one side is hot and the opposite side is cold: lava against air is good, lava against a cooler is three times better. On cold worlds this makes the lava set. A cooler keeps people alive without shelter, saves ice and cools crystals. An acid collector fills flasks, five times faster in acid rain. Acid replaces ice in the oxygen distributor.|Сонця під хмарами майже немає. Вітрогенератор крутиться завжди, на висоті та в ураган сильніше, поруч із сусідами слабше; на Марсі він чекає бурі. Термоелемент із вісмуту дає струм, коли з одного боку гаряче, а з протилежного холодно: лава проти повітря - уже добре, лава проти охолоджувача - утричі краще. У холодних світах лава від цього застигає. Охолоджувач рятує людей без укриття, береже лід і остуджує кристали. Збирач кислоти наповнює склянки, у кислотний дощ уп'ятеро швидше. Кислота замінює лід у розподільнику повітря.
pocketsun.guide.28.title|Прогноз и третий уровень|Forecast and Tier Three|Прогноз і третій рівень
pocketsun.guide.28.text|Метеостанция под открытым небом за минуту предупреждает о кислоте, грозе, урагане и извержении, подаёт сигнал редстоуна и показывает на радаре, где рванёт вулкан. На Марсе она ждёт пылевых бурь. Жаростойкий скафандр собирают из фобоситового: полный комплект держит жар двадцать минут, не горит и не боится кислоты. Вездеход «Саламандра» собирают на столе в ракете: в кабине двое, внутри воздух и прохлада, лава ему как дорога и заряжает батарею. Остальные марсоходы на Венере плавятся.|A weather station under the open sky warns a minute ahead of acid, thunderstorms, gales and eruptions, gives a redstone signal and shows on its radar where the volcano will blow. On Mars it watches for dust storms. The refractory suit is built from the phobosite one: a full set holds the heat for twenty minutes, does not burn and ignores acid. The "Salamander" rover is assembled at the table in the rocket: a cabin for two with air and cooling, lava is its road and charges its battery. Other rovers melt on Venus.|Метеостанція просто неба за хвилину попереджає про кислоту, грозу, ураган і виверження, подає сигнал редстоуна й показує на радарі, де рвоне вулкан. На Марсі вона чекає пилових бур. Жаростійкий скафандр збирають із фобоситового: повний комплект тримає жар двадцять хвилин, не горить і не боїться кислоти. Всюдихід «Саламандра» збирають на столі в ракеті: у кабіні двоє, усередині повітря й прохолода, лава йому як дорога й заряджає батарею. Інші марсоходи на Венері плавляться.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang16", len(T))
