"""Тексты 5.0.0: Меркурий, солнечная кузница, ракета 4 уровня, ступени инструментов. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.mercury_rock|Меркурианский камень|Mercury Rock|Меркуріанський камінь
block.pocketsun.mercury_regolith|Меркурианский реголит|Mercury Regolith|Меркуріанський реголіт
block.pocketsun.mercury_basalt|Меркурианский базальт|Mercury Basalt|Меркуріанський базальт
block.pocketsun.hollow_stone|Выветренный светлый камень|Hollow Stone|Вивітрений світлий камінь
block.pocketsun.ancient_ice|Древний лёд|Ancient Ice|Давній лід
block.pocketsun.core_iron|Железо ядра|Core Iron|Залізо ядра
block.pocketsun.hot_core|Раскалённое железо ядра|Hot Core Iron|Розпечене залізо ядра
block.pocketsun.core_ore|Ядровая руда|Core Ore|Ядрова руда
block.pocketsun.magnesium_ore|Магниевая руда|Magnesium Ore|Магнієва руда
block.pocketsun.chromium_ore|Хромовая руда|Chromium Ore|Хромова руда
block.pocketsun.graphite_ore|Графитовая руда|Graphite Ore|Графітова руда
block.pocketsun.mercury_diamond_ore|Меркурианская алмазная руда|Mercury Diamond Ore|Меркуріанська алмазна руда
block.pocketsun.mercury_bricks|Меркурианские кирпичи|Mercury Bricks|Меркуріанська цегла
block.pocketsun.mercury_brick_stairs|Ступени из меркурианских кирпичей|Mercury Brick Stairs|Сходи з меркуріанської цегли
block.pocketsun.mercury_brick_slab|Плита из меркурианских кирпичей|Mercury Brick Slab|Плита з меркуріанської цегли
block.pocketsun.mercury_brick_wall|Стена из меркурианских кирпичей|Mercury Brick Wall|Стіна з меркуріанської цегли
block.pocketsun.polished_mercury_basalt|Полированный меркурианский базальт|Polished Mercury Basalt|Полірований меркуріанський базальт
block.pocketsun.polished_mercury_basalt_stairs|Ступени из полированного меркурианского базальта|Polished Mercury Basalt Stairs|Сходи з полірованого меркуріанського базальту
block.pocketsun.polished_mercury_basalt_slab|Плита из полированного меркурианского базальта|Polished Mercury Basalt Slab|Плита з полірованого меркуріанського базальту
block.pocketsun.polished_mercury_basalt_wall|Стена из полированного меркурианского базальта|Polished Mercury Basalt Wall|Стіна з полірованого меркуріанського базальту
block.pocketsun.solar_steel_block|Блок солнечной стали|Solar Steel Block|Блок сонячної сталі
block.pocketsun.solar_steel_plating|Обшивка из солнечной стали|Solar Steel Plating|Обшивка із сонячної сталі
block.pocketsun.solar_steel_plating_stairs|Ступени из обшивки солнечной стали|Solar Steel Plating Stairs|Сходи з обшивки сонячної сталі
block.pocketsun.solar_steel_plating_slab|Плита из обшивки солнечной стали|Solar Steel Plating Slab|Плита з обшивки сонячної сталі
block.pocketsun.solar_steel_plating_wall|Стена из обшивки солнечной стали|Solar Steel Plating Wall|Стіна з обшивки сонячної сталі
block.pocketsun.solar_steel_panel|Панель из солнечной стали|Solar Steel Panel|Панель із сонячної сталі
block.pocketsun.stellar_block|Блок звёздного сплава|Stellar Alloy Block|Блок зоряного сплаву
block.pocketsun.diamond_glass|Алмазное стекло|Diamond Glass|Алмазне скло
block.pocketsun.heliostat|Зеркало кузницы|Forge Mirror|Дзеркало кузні
block.pocketsun.solar_forge|Солнечная кузница|Solar Forge|Сонячна кузня
block.pocketsun.climate_module|Климат-модуль|Climate Module|Клімат-модуль
pocketsun.climate.0|Держит +21 °C, глубина %s|Holds 21 °C, depth %s|Тримає +21 °C, глибина %s
pocketsun.climate.2|Слишком мелко: %s. Нужно от 10|Too shallow: %s. Needs 10 or more|Замілко: %s. Потрібно від 10
pocketsun.climate.3|Слишком глубоко: %s. Нужно до 36|Too deep: %s. Needs 36 or less|Заглибоко: %s. Потрібно до 36
pocketsun.climate.4|Нужен только на Меркурии|Only needed on Mercury|Потрібен лише на Меркурії
pocketsun.climate.5|Комната не герметична|The room is not sealed|Кімната не герметична
pocketsun.climate.6|Нет энергии: нужно 40 FE/t|No power: needs 40 FE/t|Немає енергії: потрібно 40 FE/t
pocketsun.mercury.depth|глубина %s|depth %s|глибина %s
advancement.pocketsun.climate|Дом под камнем|Home Under Stone|Дім під каменем
advancement.pocketsun.climate.desc|Подготовьте под землёй Меркурия комнату, где можно жить|Prepare a room under Mercury where you can live|Підготуйте під землею Меркурія кімнату, де можна жити
item.pocketsun.raw_magnesium|Рудный магний|Raw Magnesium|Рудний магній
item.pocketsun.magnesium_ingot|Магниевый слиток|Magnesium Ingot|Магнієвий злиток
item.pocketsun.raw_chromium|Рудный хром|Raw Chromium|Рудний хром
item.pocketsun.chromium_ingot|Хромовый слиток|Chromium Ingot|Хромовий злиток
item.pocketsun.graphite|Графит|Graphite|Графіт
item.pocketsun.raw_core|Кусок ядра|Core Fragment|Шматок ядра
item.pocketsun.solar_steel_ingot|Солнечная сталь|Solar Steel|Сонячна сталь
item.pocketsun.stellar_alloy|Звёздный сплав|Stellar Alloy|Зоряний сплав
item.pocketsun.solar_steel_plate|Пластина солнечной стали|Solar Steel Plate|Пластина сонячної сталі
item.pocketsun.stellar_fin|Звёздный стабилизатор|Stellar Fin|Зоряний стабілізатор
item.pocketsun.stellar_nose_cone|Звёздный обтекатель|Stellar Nose Cone|Зоряний обтічник
item.pocketsun.vacuum_filter|Вакуумный фильтр|Vacuum Filter|Вакуумний фільтр
item.pocketsun.stellar_engine|Звёздный двигатель|Stellar Engine|Зоряний двигун
item.pocketsun.stellar_tank|Звёздный бак|Stellar Tank|Зоряний бак
item.pocketsun.giant_navigation_core|Ядро навигации к гигантам|Giants Navigation Core|Ядро навігації до гігантів
item.pocketsun.magnesium_fuel_rod|Магниевый стержень|Magnesium Fuel Rod|Магнієвий стрижень
item.pocketsun.solar_pickaxe|Кирка из солнечной стали|Solar Steel Pickaxe|Кайло із сонячної сталі
item.pocketsun.solar_pickaxe.tip|Выбирает всю жилу и плавит руду. Крадётесь: один сырой блок.|Takes the whole vein and smelts it. Sneak for one raw block.|Вибирає всю жилу й плавить руду. Крадетеся: один сирий блок.
item.pocketsun.solar_axe|Топор из солнечной стали|Solar Steel Axe|Сокира із сонячної сталі
item.pocketsun.solar_shovel|Лопата из солнечной стали|Solar Steel Shovel|Лопата із сонячної сталі
item.pocketsun.solar_sword|Меч из солнечной стали|Solar Steel Sword|Меч із сонячної сталі
item.pocketsun.solar_sword.tip|Поджигает врага на 6 секунд|Sets the enemy on fire for 6 seconds|Підпалює ворога на 6 секунд
item.pocketsun.phobosite_upgrade|Чертёж: фобосит|Blueprint: Phobosite|Креслення: фобосит
item.pocketsun.phobosite_upgrade.tip|Кузнечный стол: чертёж, титановый инструмент и фобоситовый слиток. Чары остаются.|Smithing table: blueprint, titanium tool and a phobosite ingot. Enchantments stay.|Ковальський стіл: креслення, титановий інструмент і фобоситовий злиток. Чари лишаються.
item.pocketsun.tungsten_upgrade|Чертёж: вольфрам|Blueprint: Tungsten|Креслення: вольфрам
item.pocketsun.tungsten_upgrade.tip|Кузнечный стол: чертёж, фобоситовый инструмент и вольфрамовый слиток. Чары остаются.|Smithing table: blueprint, phobosite tool and a tungsten ingot. Enchantments stay.|Ковальський стіл: креслення, фобоситовий інструмент і вольфрамовий злиток. Чари лишаються.
item.pocketsun.refractory_upgrade|Чертёж: тугоплавкий сплав|Blueprint: Refractory Alloy|Креслення: тугоплавкий сплав
item.pocketsun.refractory_upgrade.tip|Кузнечный стол: чертёж, вольфрамовый инструмент и тугоплавкий слиток. Чары остаются.|Smithing table: blueprint, tungsten tool and a refractory ingot. Enchantments stay.|Ковальський стіл: креслення, вольфрамовий інструмент і тугоплавкий злиток. Чари лишаються.
item.pocketsun.solar_upgrade|Чертёж: солнечная сталь|Blueprint: Solar Steel|Креслення: сонячна сталь
item.pocketsun.solar_upgrade.tip|Кузнечный стол: чертёж, тугоплавкий инструмент и солнечная сталь. Чары остаются.|Smithing table: blueprint, refractory tool and solar steel. Enchantments stay.|Ковальський стіл: креслення, тугоплавкий інструмент і сонячна сталь. Чари лишаються.
biome.pocketsun.crater_plains|Кратерные равнины|Crater Plains|Кратерні рівнини
biome.pocketsun.caloris_basin|Равнина Жары|Caloris Basin|Рівнина Спеки
biome.pocketsun.fault_scarps|Великие обрывы|Great Scarps|Великі урвища
biome.pocketsun.bright_hollows|Светлые впадины|Bright Hollows|Світлі западини
biome.pocketsun.eternal_shadow|Кратер вечной тени|Crater of Eternal Shadow|Кратер вічної тіні
pocketsun.mercury.title|МЕРКУРИЙ|MERCURY|МЕРКУРІЙ
pocketsun.mercury.title.sub|Держитесь полосы рассвета|Stay in the band of dawn|Тримайтеся смуги світанку
pocketsun.mercury.twilight|сумерки|twilight|сутінки
pocketsun.mercury.metres|м|m|м
pocketsun.mercury.flare|ВСПЫШКА|FLARE|СПАЛАХ
pocketsun.mercury.soon|В УКРЫТИЕ|TAKE COVER|В УКРИТТЯ
pocketsun.mercury.barren|На Меркурии ничего не растёт, даже под крышей|Nothing grows on Mercury, not even indoors|На Меркурії нічого не росте, навіть під дахом
pocketsun.mercury.cold.low|Обогрев скафандра почти кончился|Suit heating is almost gone|Обігрів скафандра майже скінчився
pocketsun.mercury.cold.over|Скафандр замерзает!|The suit is freezing!|Скафандр замерзає!
pocketsun.mercury.flare.low|Частицы прожигают защиту. Уходите под крышу!|Particles burn through the shielding. Get under a roof!|Частинки пропалюють захист. Ідіть під дах!
pocketsun.mercury.flare.over|Защиты от частиц больше нет!|No protection from particles left!|Захисту від частинок більше немає!
pocketsun.weather.mercury_warning|На Солнце вспышка. Через минуту она дойдёт сюда|A flare on the Sun. It arrives in a minute|На Сонці спалах. За хвилину він дійде сюди
pocketsun.weather.mercury_flare|Вспышка дошла! Под крышу или в пещеру|The flare is here! Under a roof or into a cave|Спалах дійшов! Під дах або в печеру
pocketsun.weather.mercury_flare.over|Вспышка прошла|The flare has passed|Спалах минув
pocketsun.station.kind.mercury_calm|Солнце спокойно|the Sun is calm|Сонце спокійне
pocketsun.station.kind.mercury_warning|вспышка на Солнце|solar flare|спалах на Сонці
pocketsun.station.kind.mercury_flare|солнечная вспышка|solar flare|сонячний спалах
pocketsun.forge.cold|%s° из %s°. Нужно больше зеркал или солнца|%s° of %s°. Needs more mirrors or sun|%s° з %s°. Потрібно більше дзеркал або сонця
pocketsun.forge.heat|%s°, зеркал: %s|%s°, mirrors: %s|%s°, дзеркал: %s
pocketsun.body.mercury.about|Днём +430 °C, ночью −180 °C, воздуха нет.|430 °C by day, −180 °C at night, no air.|Удень +430 °C, уночі −180 °C, повітря немає.
pocketsun.flight.frommercury|Отсюда летают только к Венере|From here you can only fly to Venus|Звідси літають лише до Венери
pocketsun.flight.pick4|Выберите на карте, куда лететь. Ракета четвёртого уровня тратит вдвое меньше запасов.|Choose where to fly on the map. A tier 4 rocket uses half the supplies.|Виберіть на карті, куди летіти. Ракета четвертого рівня витрачає вдвічі менше запасів.
pocketsun.table.rocket.fourth|Ракета уже летает. Детали из металлов Меркурия поднимут её до четвёртого уровня.|The rocket already flies. Parts made of Mercury metals raise it to tier 4.|Ракета вже літає. Деталі з металів Меркурія піднімуть її до четвертого рівня.
pocketsun.rocket.stage13|Корпус|Hull|Корпус
pocketsun.rocket.stage14|Жизнеобеспечение|Life Support|Життєзабезпечення
pocketsun.rocket.stage15|Топливо|Fuel|Паливо
pocketsun.rocket.stage16|Навигация|Navigation|Навігація
pocketsun.rocket.stage13.done|Корпус сияет|Hull Shines|Корпус сяє
pocketsun.rocket.stage14.done|Вакуум снаружи|Vacuum Stays Out|Вакуум назовні
pocketsun.rocket.stage15.done|Звёздная тяга|Stellar Thrust|Зоряна тяга
pocketsun.beyond3.end|Летите с Венеры: 20%% запасов в одну сторону|Fly from Venus: 20%% of supplies one way|Летіть із Венери: 20%% запасів в один бік
pocketsun.beyond4.1|Ракета четвёртого уровня готова. Её сталь сварило само Солнце.|The tier 4 rocket is ready. Its steel was forged by the Sun itself.|Ракета четвертого рівня готова. Її сталь зварило саме Сонце.
pocketsun.beyond4.2|Юпитер. Там нет поверхности, зато вокруг летают целые миры.|Jupiter. It has no surface, but whole worlds circle around it.|Юпітер. Там немає поверхні, зате навколо літають цілі світи.
pocketsun.beyond4.title|ПУТЬ К ГИГАНТАМ|ROAD TO THE GIANTS|ШЛЯХ ДО ГІГАНТІВ
pocketsun.beyond4.end|Посадка появится в следующей главе|Landing comes in the next chapter|Посадка з'явиться в наступному розділі
subtitles.pocketsun.flare_alarm|Тревога: вспышка на Солнце|Alarm: solar flare|Тривога: спалах на Сонці
subtitles.pocketsun.flare_hit|Частицы бьют по скафандру|Particles hit the suit|Частинки б'ють по скафандру
subtitles.pocketsun.core_hum|Гудит железное ядро|The iron core hums|Гуде залізне ядро
advancement.pocketsun.mercury|Полоса рассвета|Band of Dawn|Смуга світанку
advancement.pocketsun.mercury.desc|Сядьте на Меркурий|Land on Mercury|Сядьте на Меркурій
advancement.pocketsun.flare|Под прицелом Солнца|In the Sun's Sights|Під прицілом Сонця
advancement.pocketsun.flare.desc|Переживите солнечную вспышку|Survive a solar flare|Переживіть сонячний спалах
advancement.pocketsun.eternal_shadow|Здесь не бывало утра|No Morning Here|Тут не бувало ранку
advancement.pocketsun.eternal_shadow.desc|Спуститесь в полярный кратер вечной тени|Enter a polar crater of eternal shadow|Спустіться в полярний кратер вічної тіні
advancement.pocketsun.forge|Зеркальный огонь|Mirror Fire|Дзеркальний вогонь
advancement.pocketsun.forge.desc|Сделайте солнечную кузницу|Make a solar forge|Зробіть сонячну кузню
advancement.pocketsun.solar_steel|Сварено Солнцем|Forged by the Sun|Зварено Сонцем
advancement.pocketsun.solar_steel.desc|Выплавьте солнечную сталь|Smelt solar steel|Виплавте сонячну сталь
advancement.pocketsun.core|Сердце из железа|Heart of Iron|Серце із заліза
advancement.pocketsun.core.desc|Спуститесь к ядру Меркурия|Descend to the core of Mercury|Спустіться до ядра Меркурія
advancement.pocketsun.solar_tools|Последняя ступень|The Last Step|Останній щабель
advancement.pocketsun.solar_tools.desc|Сделайте кирку из солнечной стали|Make a solar steel pickaxe|Зробіть кайло із сонячної сталі
advancement.pocketsun.stellar|Кусочек звезды|A Piece of a Star|Шматочок зорі
advancement.pocketsun.stellar.desc|Выплавьте звёздный сплав|Smelt stellar alloy|Виплавте зоряний сплав
advancement.pocketsun.rocket4|К гигантам|To the Giants|До гігантів
advancement.pocketsun.rocket4.desc|Улучшите ракету до четвёртого уровня|Upgrade the rocket to tier 4|Покращте ракету до четвертого рівня
pocketsun.guide.group.planet4|Меркурий|Mercury|Меркурій
pocketsun.journal.tab.mercury|Меркурий|Mercury|Меркурій
pocketsun.journal.crater_plains|Кратерные равнины|Crater Plains|Кратерні рівнини
pocketsun.journal.crater_plains.text|Кратер на кратере. Без воздуха следы ударов не стирались миллиарды лет.|Crater upon crater. With no air the scars have stayed for billions of years.|Кратер на кратері. Без повітря сліди ударів не стиралися мільярди років.
pocketsun.journal.caloris_basin|Равнина Жары|Caloris Basin|Рівнина Спеки
pocketsun.journal.caloris_basin.text|Сюда врезалось что-то огромное. Из середины во все стороны бегут трещины.|Something huge struck here. Cracks run from the middle in every direction.|Сюди врізалося щось величезне. Із середини в усі боки біжать тріщини.
pocketsun.journal.fault_scarps|Великие обрывы|Great Scarps|Великі урвища
pocketsun.journal.fault_scarps.text|Планета остывала и сжималась, а кора морщилась. Стена выше любого дома.|The planet cooled and shrank, and its crust wrinkled. The wall is taller than any house.|Планета холола й стискалася, а кора морщилася. Стіна вища за будь-який дім.
pocketsun.journal.bright_hollows|Светлые впадины|Bright Hollows|Світлі западини
pocketsun.journal.bright_hollows.text|Солнце выпарило из камня всё лёгкое, осталась светлая губка.|The Sun boiled away everything light and left a pale sponge of stone.|Сонце випарувало з каменю все легке, лишилася світла губка.
pocketsun.journal.eternal_shadow|Вечная тень|Eternal Shadow|Вічна тінь
pocketsun.journal.eternal_shadow.text|Сюда ни разу не попадало солнце. На дне лежит лёд.|Sunlight has never reached this place. Ice lies on the floor.|Сюди жодного разу не потрапляло сонце. На дні лежить лід.
pocketsun.journal.core_well|Колодец к ядру|Core Well|Колодязь до ядра
pocketsun.journal.core_well.text|Отвесная шахта с карнизом вдоль стены. Дна не видно.|A sheer shaft with a ledge along the wall. No bottom in sight.|Прямовисна шахта з карнизом уздовж стіни. Дна не видно.
pocketsun.journal.iron_core|Железное ядро|Iron Core|Залізне ядро
pocketsun.journal.iron_core.text|Вокруг сплошной металл. Приборы врут, и всё гудит.|Solid metal all around. The instruments lie and everything hums.|Навколо суцільний метал. Прилади брешуть, і все гуде.
pocketsun.journal.solar_flare|Солнечная вспышка|Solar Flare|Сонячний спалах
pocketsun.journal.solar_flare.text|Небо полыхает, стекло шлема рябит. Лучше смотреть из укрытия.|The sky blazes and the visor flickers. Better seen from shelter.|Небо палає, скло шолома рябить. Краще дивитися з укриття.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, k; T[k] = v
G = """#34|Меркурий|Mercury|Меркурій
Дорога: только с Венеры на ракете третьего уровня. 20% запасов в одну сторону, пульт требует запас на дорогу до Марса.|The way: only from Venus on a tier 3 rocket. 20% of supplies one way, the console wants enough to get back to Mars.|Дорога: лише з Венери на ракеті третього рівня. 20% запасів в один бік, пульт вимагає запас на дорогу до Марса.
Полоса рассвета: граница дня и ночи ползёт на запад, блок в секунду. Только в ней на поверхности можно работать спокойно.|Band of dawn: the line between day and night creeps west, one block a second. Only there can you work calmly on the surface.|Смуга світанку: межа дня й ночі повзе на захід, блок за секунду. Лише в ній на поверхні можна працювати спокійно.
Стрелка: слева на экране показывает, где ближайшие сумерки и сколько до них.|Arrow: on the left of the screen, it shows where the nearest twilight is and how far.|Стрілка: ліворуч на екрані показує, де найближчі сутінки і скільки до них.
Днём и ночью: +430 и −180 °C. Даже скафандр третьего уровня держится от двух до пяти минут. Купола и комнаты на поверхности не спасают.|Day and night: +430 and −180 °C. Even a tier 3 suit lasts two to five minutes. Domes and rooms on the surface do not help.|Удень і вночі: +430 і −180 °C. Навіть скафандр третього рівня тримається від двох до п'яти хвилин. Куполи й кімнати на поверхні не рятують.
Вспышки: тревога за минуту. Потом 45 секунд нельзя стоять под открытым небом. Станки снаружи замыкает, панели дают вчетверо больше.|Flares: the alarm comes a minute ahead. Then for 45 seconds stay out of the open. Machines outside short out, panels give four times more.|Спалахи: тривога за хвилину. Потім 45 секунд не можна стояти просто неба. Верстати зовні замикає, панелі дають учетверо більше.
#35|Места Меркурия|Places of Mercury|Місця Меркурія
Равнина Жары: ближайшая на юго-востоке от посадки. В трещинах больше всего хрома и магния.|Caloris Basin: the nearest is southeast of the landing. Its cracks hold the most chromium and magnesium.|Рівнина Спеки: найближча на південному сході від посадки. У тріщинах найбільше хрому й магнію.
Обрывы: стены по сотне блоков, пригодится реактивный ранец.|Scarps: walls a hundred blocks high, bring a jetpack.|Урвища: стіни по сотні блоків, стане в пригоді реактивний ранець.
Полюса: дальше 1350 блоков на север или юг. Солнце там низкое, а в кратерах вечной тени лежит лёд для воздуха.|Poles: more than 1350 blocks north or south. The Sun stays low there, and craters of eternal shadow hold ice for air.|Полюси: далі 1350 блоків на північ або південь. Сонце там низьке, а в кратерах вічної тіні лежить лід для повітря.
Колодцы: круглые шахты с карнизом ведут к железному ядру.|Wells: round shafts with a ledge lead to the iron core.|Колодязі: круглі шахти з карнизом ведуть до залізного ядра.
Ядро: почти 400 °C, приборы врут, пол местами раскалён. Руду берёт только кирка из солнечной стали.|Core: almost 400 °C, instruments lie and parts of the floor are red-hot. Only a solar steel pickaxe takes the ore.|Ядро: майже 400 °C, прилади брешуть, підлога місцями розпечена. Руду бере лише кайло із сонячної сталі.
#36|Солнечная кузница|Solar Forge|Сонячна кузня
Зеркала: ставьте вокруг кузницы не дальше 8 блоков, до 16 штук. Каждому нужно небо над собой.|Mirrors: place up to 16 within 8 blocks of the forge. Each needs open sky.|Дзеркала: ставте навколо кузні не далі 8 блоків, до 16 штук. Кожному потрібне небо над собою.
Жар: зависит от числа зеркал и высоты Солнца, энергия не нужна. Загрузите кузницу на рассвете и заберите сплав на закате.|Heat: depends on the number of mirrors and the height of the Sun, no power needed. Load the forge at dawn and collect the alloy at dusk.|Жар: залежить від кількості дзеркал і висоти Сонця, енергія не потрібна. Завантажте кузню на світанку й заберіть сплав на заході.
Солнечная сталь: хром и графит, 1400°.|Solar steel: chromium and graphite, 1400°.|Сонячна сталь: хром і графіт, 1400°.
Алмазное стекло: стекло корпуса и алмаз, 2000°.|Diamond glass: hull glass and a diamond, 2000°.|Алмазне скло: скло корпусу й алмаз, 2000°.
Звёздный сплав: солнечная сталь и кусок ядра, 2800°.|Stellar alloy: solar steel and a core fragment, 2800°.|Зоряний сплав: сонячна сталь і шматок ядра, 2800°.
#37|Ступени инструментов|Tool Tiers|Щаблі інструментів
Порядок: титан, фобосит, вольфрам, тугоплавкий сплав, солнечная сталь.|Order: titanium, phobosite, tungsten, refractory alloy, solar steel.|Порядок: титан, фобосит, вольфрам, тугоплавкий сплав, сонячна сталь.
Улучшение: на кузнечном столе положите чертёж, прошлый инструмент и слиток нового металла. Чары остаются.|Upgrade: on a smithing table put a blueprint, the previous tool and an ingot of the new metal. Enchantments stay.|Покращення: на ковальському столі покладіть креслення, попередній інструмент і злиток нового металу. Чари лишаються.
Венера: вольфрам и висмут берёт фобоситовая кирка, рений и жар-кристаллы вольфрамовая.|Venus: a phobosite pickaxe takes tungsten and bismuth, a tungsten one takes rhenium and ember crystals.|Венера: вольфрам і вісмут бере фобоситове кайло, реній і жар-кристали вольфрамове.
Меркурий: руды берёт тугоплавкая кирка, ядро только солнечная.|Mercury: a refractory pickaxe takes the ores, only a solar one takes the core.|Меркурій: руди бере тугоплавке кайло, ядро лише сонячне.
Солнечная кирка: за раз выбирает жилу до 12 блоков и сразу плавит.|Solar pickaxe: takes a vein of up to 12 blocks at once and smelts it.|Сонячне кайло: за раз вибирає жилу до 12 блоків і одразу плавить.
#39|Жизнь под камнем|Life Under Stone|Життя під каменем
Где жить: на глубине от 10 до 36 блоков. Глубина видна слева на экране, зелёная значит подходит.|Where to live: 10 to 36 blocks deep. The depth is shown on the left, green means it fits.|Де жити: на глибині від 10 до 36 блоків. Глибину видно ліворуч на екрані, зелена означає підходить.
Что нужно: герметичная комната, кислородный распределитель со льдом и климат-модуль, 40 FE за тик.|You need: a sealed room, an oxygen distributor with ice and a climate module, 40 FE per tick.|Що потрібно: герметична кімната, кисневий розподільник із льодом і клімат-модуль, 40 FE за тік.
Модуль: держит тепло на 12 блоков вокруг и быстро восстанавливает скафандр.|Module: keeps 12 blocks around warm and restores the suit quickly.|Модуль: тримає тепло на 12 блоків навколо й швидко відновлює скафандр.
Глубже: камень греет ядро. Ниже 40 блоков жарко даже в скафандре.|Deeper: the core heats the rock. Below 40 blocks it is hot even in a suit.|Глибше: камінь гріє ядро. Нижче 40 блоків спекотно навіть у скафандрі.
Энергия: панели ставьте наверху, а кабель ведите вниз. На ночь нужен аккумулятор.|Power: put panels on the surface and run a cable down. You need a battery for the night.|Енергія: панелі ставте нагорі, а кабель ведіть униз. На ніч потрібен акумулятор.
#38|Ракета четвёртого уровня|Tier 4 Rocket|Ракета четвертого рівня
Из чего: солнечная сталь, звёздный сплав, алмазное стекло, магний и графит.|Made of: solar steel, stellar alloy, diamond glass, magnesium and graphite.|З чого: сонячна сталь, зоряний сплав, алмазне скло, магній і графіт.
Топливо: упаковщик делает стержень из четырёх магниевых слитков и пустого стержня.|Fuel: the packer turns four magnesium ingots and an empty rod into a fuel rod.|Паливо: пакувальник робить стрижень із чотирьох магнієвих злитків і порожнього стрижня.
Что даёт: перелёты вдвое дешевле.|What it gives: flights cost half as much.|Що дає: перельоти вдвічі дешевші.""".split("\n")
pages = {}
for l in G:
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()})
    d["pocketsun.cargo.earth"] = ("Площадка работает только на Марсе, его спутниках, Венере и Меркурии", "Docks work only on Mars, its moons, Venus and Mercury", "Майданчик працює лише на Марсі, його супутниках, Венері й Меркурії")[k]
    json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang20", len(T))
