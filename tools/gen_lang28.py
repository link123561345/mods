"""Тексты 11.0.0: новые станки, панели, ранцы, подъёмник, прямые рейсы. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.mechanical_forge|Механическая кузня|Mechanical Forge|Механічна кузня
block.pocketsun.gravity_lift|Гравитационный подъёмник|Gravity Lift|Гравітаційний підйомник
item.pocketsun.jetpack_2|Реактивный ранец II|Jetpack II|Реактивний ранець II
item.pocketsun.jetpack_3|Реактивный ранец III|Jetpack III|Реактивний ранець III
item.pocketsun.jetpack_4|Реактивный ранец IV|Jetpack IV|Реактивний ранець IV
item.pocketsun.phobosite_rod|Фобоситовый стержень|Phobosite Rod|Фобоситовий стрижень
item.pocketsun.tungsten_rod|Вольфрамовый стержень|Tungsten Rod|Вольфрамовий стрижень
item.pocketsun.refractory_rod|Жаростойкий стержень|Refractory Rod|Жаростійкий стрижень
item.pocketsun.solar_rod|Стержень из солнечной стали|Solar Steel Rod|Стрижень із сонячної сталі
item.pocketsun.jovian_rod|Галилеев стержень|Galilean Rod|Галілеїв стрижень
item.pocketsun.kronian_rod|Стержень Кроноса|Kronian Rod|Стрижень Кроноса
item.pocketsun.caelian_rod|Небесный стержень|Caelian Rod|Небесний стрижень
item.pocketsun.abyssal_rod|Глубинный стержень|Abyssal Rod|Глибинний стрижень
pocketsun.jet.fuel.5|плазма|plasma|плазма
pocketsun.jet.grade|Уровень %s: бак на %s мин, подъём %s%%, рывок %s%%|Tier %s: %s min tank, climb %s%%, thrust %s%%|Рівень %s: бак на %s хв, підйом %s%%, ривок %s%%
pocketsun.jet.soft|Гасит любое падение, пока есть топливо|Softens any fall while there is fuel|Гасить будь-яке падіння, поки є паливо
pocketsun.lift.hint|Подъёмник несёт вверх. Присядьте, чтобы спуститься|The lift carries you up. Sneak to go down|Підйомник несе вгору. Присядьте, щоб спуститися
pocketsun.machine.store.in|Запас|Input|Запас
pocketsun.machine.store.out|Готовое|Output|Готове
pocketsun.scanner.core|Спуск к ядру: %s блоков на %s|Way down to the core: %s blocks %s|Спуск до ядра: %s блоків на %s
advancement.pocketsun.mech_forge|Куй железо|Strike While Hot|Куй залізо
advancement.pocketsun.mech_forge.desc|Соберите механическую кузню|Build a mechanical forge|Зберіть механічну кузню
advancement.pocketsun.synth|Руда из розетки|Ore From a Socket|Руда з розетки
advancement.pocketsun.synth.desc|Соберите синтезатор руд|Build an ore synthesizer|Зберіть синтезатор руд
advancement.pocketsun.jetpack4|Быстрее ветра Нептуна|Faster Than Neptune's Wind|Швидше за вітер Нептуна
advancement.pocketsun.jetpack4.desc|Соберите ранец четвёртого уровня|Build the tier four jetpack|Зберіть ранець четвертого рівня
pocketsun.flight.pick|Выберите на карте, куда лететь. Первая ракета достаёт до спутников Марса.|Pick a destination. The first rocket reaches the moons of Mars.|Оберіть на карті, куди летіти. Перша ракета дістає до супутників Марса.
pocketsun.flight.pick2|Вторая ракета достаёт до Венеры. Рейсы прямые, без пересадок.|The second rocket reaches Venus. Flights are direct.|Друга ракета дістає до Венери. Рейси прямі, без пересадок.
pocketsun.flight.pick3|Третья ракета достаёт до Меркурия, хоть прямо с Марса.|The third rocket reaches Mercury, even straight from Mars.|Третя ракета дістає до Меркурія, хоч прямо з Марса.
pocketsun.flight.pick4|Четвёртая ракета летит от Меркурия до Юпитера без пересадок. Щёлкните планету дважды, чтобы увидеть спутники.|The fourth rocket flies anywhere from Mercury to Jupiter. Click a planet twice to see its moons.|Четверта ракета летить від Меркурія до Юпітера без пересадок. Клацніть планету двічі, щоб побачити супутники.
pocketsun.flight.pick5|Пятая ракета достаёт до Сатурна. Щёлкните планету дважды, чтобы увидеть спутники.|The fifth rocket reaches Saturn. Click a planet twice to see its moons.|П'ята ракета дістає до Сатурна. Клацніть планету двічі, щоб побачити супутники.
pocketsun.flight.pick6|Шестая ракета достаёт до Урана. Щёлкните планету дважды, чтобы увидеть спутники.|The sixth rocket reaches Uranus. Click a planet twice to see its moons.|Шоста ракета дістає до Урана. Клацніть планету двічі, щоб побачити супутники.
pocketsun.flight.pick7|Седьмая ракета достаёт до Нептуна. Щёлкните планету дважды, чтобы увидеть спутники.|The seventh rocket reaches Neptune. Click a planet twice to see its moons.|Сьома ракета дістає до Нептуна. Клацніть планету двічі, щоб побачити супутники.
pocketsun.flight.pick8|Восьмая ракета достаёт до пояса Койпера. Выберите любой мир.|The eighth rocket reaches the Kuiper belt. Pick any world.|Восьма ракета дістає до поясу Койпера. Оберіть будь-який світ.
pocketsun.flight.tostation|Сюда долетит ракета четвёртого уровня|A tier four rocket can get here|Сюди долетить ракета четвертого рівня
pocketsun.beyond3.end|До Меркурия можно лететь прямо с Марса|Fly to Mercury straight from Mars|До Меркурія можна летіти прямо з Марса
pocketsun.beyond7.end|Теперь ракета достаёт до самого Нептуна|The rocket now reaches all the way to Neptune|Тепер ракета дістає до самого Нептуна
pocketsun.rocket.stage5|Фобоситовая обшивка|Phobosite Hull|Фобоситова обшивка
pocketsun.rocket.stage6|Равновесие|Balance|Рівновага
pocketsun.rocket.stage7|Кристальная тяга|Crystal Thrust|Кристальна тяга
pocketsun.rocket.stage8|Дальний курс|Long Course|Далекий курс
pocketsun.rocket.stage9|Тепловой щит|Heat Shield|Тепловий щит
pocketsun.rocket.stage10|Дыхание в жаре|Breath in the Heat|Дихання в спеці
pocketsun.rocket.stage11|Рениевые сопла|Rhenium Nozzles|Ренієві сопла
pocketsun.rocket.stage12|Нос и кили|Nose and Fins|Ніс і кілі
pocketsun.rocket.stage13|Светлый корпус|Bright Hull|Світлий корпус
pocketsun.rocket.stage14|Радиаторы|Radiators|Радіатори
pocketsun.rocket.stage15|Звёздные ускорители|Star Boosters|Зоряні прискорювачі
pocketsun.rocket.stage16|Курс на гигантов|Course for the Giants|Курс на гігантів
pocketsun.rocket.stage17|Магнитная броня|Magnetic Armour|Магнітна броня
pocketsun.rocket.stage18|Палладиевый воздух|Palladium Air|Паладієве повітря
pocketsun.rocket.stage19|Термоядерный пуск|Fusion Ignition|Термоядерний пуск
pocketsun.rocket.stage20|Глаза и мозг|Eyes and Brain|Очі та мозок
pocketsun.rocket.stage21|Кольцевая сталь|Ringsteel|Кільцева сталь
pocketsun.rocket.stage22|Накопители|Capacitors|Накопичувачі
pocketsun.rocket.stage23|Гелионовая тяга|Helion Thrust|Геліонова тяга
pocketsun.rocket.stage24|Воздух и курс|Air and Course|Повітря та курс
pocketsun.rocket.stage25|Корпус холодов|Coldproof Hull|Корпус холодів
pocketsun.rocket.stage26|Кольца сверхпроводника|Superconductor Rings|Кільця надпровідника
pocketsun.rocket.stage27|Сверхионная тяга|Superionic Thrust|Надіонна тяга
pocketsun.rocket.stage28|Курс на край|Course for the Edge|Курс на край
pocketsun.rocket.stage29|Глубинный корпус|Abyssal Hull|Глибинний корпус
pocketsun.rocket.stage30|Ловушки|Containment|Пастки
pocketsun.rocket.stage31|Антиматерия|Antimatter|Антиматерія
pocketsun.rocket.stage32|Последнее ядро|The Last Core|Останнє ядро""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
ROMAN = {2: "II", 3: "III", 4: "IV", 5: "V", 6: "VI", 7: "VII", 8: "VIII", 9: "IX"}
SUN = {2: ("Фобоситовая", "Phobosite", "Фобоситова"), 4: ("Золотистая", "Golden", "Золотиста"), 5: ("Йовиевая", "Jovian", "Йовієва"), 6: ("Кольцевая", "Ringsteel", "Кільцева"), 7: ("Небесная", "Skysteel", "Небесна"), 8: ("Глубинная", "Abyssal", "Глибинна"), 9: ("Рассветная", "Dawn", "Світанкова")}
for n, v in SUN.items(): T[f"block.pocketsun.solar_panel_{n}"] = (f"{v[0]} солнечная панель", f"{v[1]} Solar Panel", f"{v[2]} сонячна панель")
WHERE = {2: ("Марса", "Mars", "Марса"), 3: ("спутников Марса", "Mars Moons", "супутників Марса"), 4: ("Венеры", "Venus", "Венери"), 5: ("Меркурия", "Mercury", "Меркурія"), 6: ("Юпитера", "Jupiter", "Юпітера"), 7: ("Сатурна", "Saturn", "Сатурна"), 8: ("Урана", "Uranus", "Урана"), 9: ("Нептуна", "Neptune", "Нептуна")}
for n, v in WHERE.items(): T[f"block.pocketsun.ore_synthesizer_{n}"] = (f"Синтезатор руд {v[0]}", f"{v[1]} Ore Synthesizer", f"Синтезатор руд {v[2]}")
G = """#101|Спуски и подъёмники|Ways Down|Спуски й підйомники
Столб голубого света над провалом отмечает вход: лавовые трубки на Венере, ядро на Меркурии.|A pillar of blue light over a pit marks a way in: lava tubes on Venus, the core on Mercury.|Стовп блакитного світла над проваллям позначає вхід: лавові трубки на Венері, ядро на Меркурії.
По мостику дойдите до середины и войдите в свет. Он несёт вверх, а если присесть, мягко опускает.|Take the bridge to the middle and step into the light. It carries you up; sneak to be lowered gently.|Містком дійдіть до середини й увійдіть у світло. Воно несе вгору, а якщо присісти, м'яко опускає.
Такой же подъёмник стоит посередине лестницы в марсианских шахтах и базах предшественников.|The same lift runs up the middle of the stairs in Martian mines and precursor bases.|Такий самий підйомник стоїть посеред сходів у марсіанських шахтах і базах попередників.
Ближайший вход показывает сканер.|The scanner shows the nearest way in.|Найближчий вхід показує сканер.
#102|Кузня и синтезаторы|Forge and Synthesizers|Кузня й синтезатори
Механическая кузня делает рений из вольфрама, серы и угля, а жаростойкий сплав без жар-кристаллов. Рудный рений в ней даёт два слитка.|The mechanical forge makes rhenium from tungsten, sulfur and coal, and refractory alloy without ember crystals. Raw rhenium gives two ingots in it.|Механічна кузня робить реній із вольфраму, сірки й вугілля, а жаростійкий сплав без жар-кристалів. Рудний реній у ній дає два злитки.
Синтезатор превращает ток в руду прошлого этапа. Их восемь, у каждого свой набор руд, нужную выбирают кнопкой.|A synthesizer turns power into the ore of the previous stage. There are eight, each with its own ores; pick one with a button.|Синтезатор перетворює струм на руду минулого етапу. Їх вісім, у кожного свій набір руд, потрібну обирають кнопкою.
Солнечные панели есть для каждого уровня. Старшие лучше ловят слабый свет вдали от Солнца.|There is a solar panel for every tier. Higher ones catch the weak light far from the Sun better.|Сонячні панелі є для кожного рівня. Старші краще ловлять слабке світло далеко від Сонця.
У станков сбоку запас: девять ячеек, а у тех, что берут и отдают, два раза по девять. Воронки работают и с ним.|Machines have storage on the side: nine slots, or nine in and nine out. Hoppers use it too.|У верстатів збоку запас: дев'ять комірок, а в тих, що беруть і віддають, двічі по дев'ять. Лійки працюють і з ним."""
pages = {}
for l in G.split("\n"):
    if l[0] == "#": n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
# правки старых страниц: ключ, номер строки, новый текст
FIX = [
 (22, 1, "Ракета: четыре новых этапа с деталями из фобосита и кристаллов. Летать во время улучшения можно.", "Rocket: four new stages with parts of phobosite and crystals. You can fly while upgrading.", "Ракета: чотири нові етапи з деталями з фобоситу й кристалів. Літати під час поліпшення можна."),
 (34, 0, "Дорога: ракета третьего уровня летит сюда с Марса или с Венеры, пульт требует запас и на обратный путь.", "The way: a tier 3 rocket flies here from Mars or Venus; the console wants enough for the way back too.", "Дорога: ракета третього рівня летить сюди з Марса або з Венери, пульт вимагає запас і на зворотний шлях."),
 (35, 3, "Колодцы: круглые шахты ведут к железному ядру. Над каждой стоит столб света, это подъёмник.", "Wells: round shafts lead to the iron core. A pillar of light stands over each one; it is a lift.", "Колодязі: круглі шахти ведуть до залізного ядра. Над кожною стоїть стовп світла, це підйомник."),
 (25, 0, "Вход: провал в крыше со столбом света над ним. Его показывают сканер и метеостанция.", "Way in: a hole in the roof with a pillar of light above it. The scanner and the weather station show it.", "Вхід: провал у даху зі стовпом світла над ним. Його показують сканер і метеостанція."),
 (37, 1, "Сделать: слитки металла и стержни из него же, как в обычной игре. Или улучшить старый чертежом на кузнечном столе, тогда чары останутся.", "To make: ingots and rods of the same metal, as in the normal game. Or upgrade the old tool with a blueprint on a smithing table to keep its enchantments.", "Зробити: злитки металу і стрижні з нього ж, як у звичайній грі. Або поліпшити старий кресленням на ковальському столі, тоді чари залишаться."),
 (42, 0, "Нужна ракета 4 уровня. Она летит без пересадок между всеми мирами от Меркурия до Юпитера.", "You need a tier 4 rocket. It flies directly between all worlds from Mercury to Jupiter.", "Потрібна ракета 4 рівня. Вона летить без пересадок між усіма світами від Меркурія до Юпітера."),
 (42, 1, "До пояса уходит 20% запасов, до Юпитера 40%. Пульт следит, чтобы хватило и на обратный путь.", "The belt costs 20% of supplies, Jupiter 40%. The console makes sure there is enough for the way back.", "До поясу йде 20% запасів, до Юпітера 40%. Пульт стежить, щоб вистачило й на зворотний шлях."),
 (49, 2, "Одна криожидкость на двенадцать выстрелов. Её делает криостат: аммиак и соль Цереры или криоростки.", "One cryofluid lasts twelve shots. The cryostat makes it from ammonia and Ceres salt or cryo sprouts.", "Одна кріорідина на дванадцять пострілів. Її робить кріостат: аміак і сіль Церери або кріоростки."),
 (52, 0, "На спутники летают откуда угодно, а внутри системы Юпитера перелёт тратит всего 6% запасов.", "You can reach the moons from anywhere; within the Jupiter system a hop costs only 6% of supplies.", "На супутники літають звідки завгодно, а в межах системи Юпітера переліт витрачає лише 6% запасів."),
 (57, 0, "Синтезатор с кристаллом Сатурна делает два термоядерных стержня. Для ракеты их нужно четыре.", "With a Saturn crystal the synthesizer makes two fusion rods. The rocket needs four.", "Синтезатор із кристалом Сатурна робить два термоядерні стрижні. Для ракети їх потрібно чотири."),
 (57, 2, "Перелёты стоят втрое дешевле, чем первой ракете. До Сатурна долетит и прямо с Марса.", "Flights cost a third of what the first rocket paid. Saturn is reachable straight from Mars.", "Перельоти коштують утричі дешевше, ніж першій ракеті. До Сатурна долетить і прямо з Марса."),
 (61, 1, "Полёт длится меньше минуты: 10 пыли из A, 12 из B, 6 из C.", "A flight takes under a minute: 10 dust from A, 12 from B, 6 from C.", "Політ триває менше хвилини: 10 пилу з A, 12 з B, 6 з C."),
 (61, 2, "Печь керамики: две пыли A, две B и одна C дают три кольцевые керамики.", "Ring kiln: two dust A, two B and one C give three ring ceramics.", "Піч кераміки: дві пилу A, дві B і одна C дають три кільцеві кераміки."),
 (77, 0, "Сверхионные стержни: гелионовый стержень, два сверхионных льда и грозовой алмаз в коллайдере дают два. Ракете нужно четыре.", "Superionic rods: a helion rod, two superionic ice and a storm diamond in the collider make two. The rocket needs four.", "Надіонні стрижні: геліоновий стрижень, два надіонні льоди й грозовий алмаз у колайдері дають два. Ракеті потрібно чотири."),
 (77, 1, "Седьмая ракета достаёт до Нептуна и любого спутника на пути к нему, хоть прямо с Марса.", "The tier 7 rocket reaches Neptune and any moon on the way, even straight from Mars.", "Сьома ракета дістає до Нептуна й будь-якого супутника на шляху до нього, хоч прямо з Марса."),
 (96, 0, "Сетка девять на девять. Здесь собирают складной купол, двигатели и навигационные ядра с четвёртой ракеты, реакторы, коллайдер и «Стрижа».", "A nine by nine grid. The dome kit, engines and navigation cores from the fourth rocket on, reactors, the collider and the Swift are made here.", "Сітка дев'ять на дев'ять. Тут збирають складаний купол, двигуни й навігаційні ядра з четвертої ракети, реактори, колайдер і «Стрижа»."),
 (98, 1, "После запуска станция появится на карте ракеты рядом с Землёй. Летать к ней можно на четвёртой ракете откуда угодно.", "After launch the station appears on the rocket map beside Earth. A tier four rocket can fly there from anywhere it reaches.", "Після запуску станція з'явиться на карті ракети поряд із Землею. Літати до неї можна на четвертій ракеті звідки завгодно."),
 (13, 1, "Собирают на большом верстаке. Секции обшивки: главная часть цены.", "It is made on the grand workbench. Hull sections are most of the price.", "Збирають на великому верстаку. Секції обшивки: головна частина ціни."),
]
for k, f in enumerate(("ru_ru", "en_us", "uk_ua")):
    d = json.load(open(L+f+".json")); d.update({a: v[k] for a, v in T.items()})
    for page, row, *v in FIX: key = f"pocketsun.guide.{page}.text"; rows = d[key].split("\n"); rows[row] = v[k].replace("%", "%%") if "%%" in d[key] else v[k]; d[key] = "\n".join(rows)
    key = "pocketsun.guide.32.text"; rows = d[key].split("\n")
    rows.insert(4, ("Уровни: ранцев четыре. Каждый следующий собирают из прошлого, он сильнее и экономнее, а с третьего не страшны падения.", "Tiers: there are four packs. Each is built from the last, stronger and thriftier, and from the third on falls do not hurt.", "Рівні: ранців чотири. Кожен наступний збирають із попереднього, він сильніший і ощадніший, а з третього не страшні падіння.")[k]); d[key] = "\n".join(rows)
    json.dump(d, open(L+f+".json", "w"), ensure_ascii=False, indent=1)
print("lang28", len(T))
