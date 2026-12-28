"""Тексты 4.3.0: третий уровень. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.refractory_block|Блок тугоплавкого сплава|Refractory Alloy Block|Блок тугоплавкого сплаву
block.pocketsun.refractory_plating|Тугоплавкая обшивка|Refractory Plating|Тугоплавка обшивка
block.pocketsun.refractory_plating_stairs|Ступени из тугоплавкой обшивки|Refractory Plating Stairs|Сходи з тугоплавкої обшивки
block.pocketsun.refractory_plating_slab|Плита из тугоплавкой обшивки|Refractory Plating Slab|Плита з тугоплавкої обшивки
block.pocketsun.refractory_plating_wall|Стена из тугоплавкой обшивки|Refractory Plating Wall|Стіна з тугоплавкої обшивки
block.pocketsun.refractory_panel|Тугоплавкая панель|Refractory Panel|Тугоплавка панель
block.pocketsun.refractory_panel_stairs|Ступени из тугоплавкой панели|Refractory Panel Stairs|Сходи з тугоплавкої панелі
block.pocketsun.refractory_panel_slab|Плита из тугоплавкой панели|Refractory Panel Slab|Плита з тугоплавкої панелі
block.pocketsun.refractory_panel_wall|Стена из тугоплавкой панели|Refractory Panel Wall|Стіна з тугоплавкої панелі
block.pocketsun.tungsten_panel|Вольфрамовая панель|Tungsten Panel|Вольфрамова панель
block.pocketsun.bismuth_panel|Висмутовая панель|Bismuth Panel|Вісмутова панель
block.pocketsun.ember_crystal_block|Блок жар-кристаллов|Ember Crystal Block|Блок жар-кристалів
block.pocketsun.bismuth_solar_panel|Висмутовая солнечная панель|Bismuth Solar Panel|Вісмутова сонячна панель
item.pocketsun.refractory_plate|Тугоплавкая пластина|Refractory Plate|Тугоплавка пластина
item.pocketsun.refractory_fin|Тугоплавкий стабилизатор|Refractory Fin|Тугоплавкий стабілізатор
item.pocketsun.refractory_nose_cone|Тугоплавкий обтекатель|Refractory Nose Cone|Тугоплавкий обтічник
item.pocketsun.heat_filter|Тепловой фильтр|Heat Filter|Тепловий фільтр
item.pocketsun.rhenium_engine|Рениевый двигатель|Rhenium Engine|Ренієвий двигун
item.pocketsun.refractory_tank|Тугоплавкий бак|Refractory Tank|Тугоплавкий бак
item.pocketsun.stellar_navigation_core|Ядро звёздной навигации|Stellar Navigation Core|Ядро зоряної навігації
item.pocketsun.ember_fuel_rod|Стержень с жар-кристаллами|Ember Fuel Rod|Стрижень із жар-кристалами
item.pocketsun.jetpack|Реактивный ранец|Jetpack|Реактивний ранець
item.pocketsun.jetpack.tip|ПКМ: пристегнуть к надетому нагруднику|Right-click: attach to the chestplate you wear|ПКМ: пристебнути до вдягненого нагрудника
item.pocketsun.refractory_pickaxe|Тугоплавкая кирка|Refractory Pickaxe|Тугоплавке кайло
item.pocketsun.refractory_pickaxe.tip|Плавит руду на месте. Крадётесь: добыча сырая.|Smelts ore as it mines. Sneak to keep it raw.|Плавить руду на місці. Крадетеся: здобич сира.
item.pocketsun.refractory_axe|Тугоплавкий топор|Refractory Axe|Тугоплавка сокира
item.pocketsun.refractory_shovel|Тугоплавкая лопата|Refractory Shovel|Тугоплавка лопата
item.pocketsun.refractory_sword|Тугоплавкий меч|Refractory Sword|Тугоплавкий меч
item.pocketsun.refractory_sword.tip|Поджигает врага на 6 секунд|Sets the enemy on fire for 6 seconds|Підпалює ворога на 6 секунд
item.pocketsun.bismuth_sabre|Висмутовая сабля|Bismuth Sabre|Вісмутова шабля
item.pocketsun.bismuth_sabre.tip|Бьёт быстро, разряд перескакивает на трёх врагов рядом|Strikes fast, a spark jumps to three enemies nearby|Б'є швидко, розряд перескакує на трьох ворогів поруч
item.pocketsun.rhenium_hammer|Рениевый молот|Rhenium Hammer|Ренієвий молот
item.pocketsun.rhenium_hammer.tip|Ломает квадрат 3×3. Крадётесь: один блок.|Breaks a 3×3 square. Sneak for a single block.|Ламає квадрат 3×3. Крадетеся: один блок.
pocketsun.jet.fuel.0|уголь|coal|вугілля
pocketsun.jet.fuel.1|метан|methane|метан
pocketsun.jet.fuel.2|гелий-3|helium-3|гелій-3
pocketsun.jet.fuel.3|кристаллы Деймоса|Deimos crystals|кристали Деймоса
pocketsun.jet.fuel.4|жар-кристаллы|ember crystals|жар-кристали
pocketsun.jet.empty|Бак пуст|Tank is empty|Бак порожній
pocketsun.jet.left|В баке: %s, %s|In the tank: %s, %s|У баку: %s, %s
pocketsun.jet.chest|Сначала наденьте нагрудник|Put on a chestplate first|Спершу вдягніть нагрудник
pocketsun.jet.already|На нагруднике уже есть ранец|The chestplate already has a jetpack|На нагруднику вже є ранець
pocketsun.jet.on|Ранец пристёгнут. Заправка: топливо в руку и ПКМ|Jetpack attached. To refuel: fuel in hand and right-click|Ранець пристебнуто. Заправка: паливо в руку і ПКМ
pocketsun.jet.other|В баке ещё есть %s. Крадучись + ПКМ: слить и залить новое|The tank still holds %s. Sneak + right-click: drain it and refill|У баку ще є %s. Крадучись + ПКМ: злити і залити нове
pocketsun.jet.full|Бак полон|The tank is full|Бак повний
pocketsun.jet.dry|Топливо в ранце кончилось|The jetpack is out of fuel|Паливо в ранці скінчилося
pocketsun.jet.worn|Пристёгнут реактивный ранец|Jetpack attached|Пристебнуто реактивний ранець
pocketsun.jet.off|В руке, крадучись + ПКМ: снять ранец|In hand, sneak + right-click: detach the jetpack|У руці, крадучись + ПКМ: зняти ранець
subtitles.pocketsun.jet_loop|Гудит реактивный ранец|Jetpack roars|Гуде реактивний ранець
pocketsun.rocket.stage9|Корпус|Hull|Корпус
pocketsun.rocket.stage10|Жизнеобеспечение|Life Support|Життєзабезпечення
pocketsun.rocket.stage11|Топливо|Fuel|Паливо
pocketsun.rocket.stage12|Навигация|Navigation|Навігація
pocketsun.rocket.stage9.done|Корпус готов|Hull Ready|Корпус готовий
pocketsun.rocket.stage10.done|Жар не страшен|Heat Tamed|Жар не страшний
pocketsun.rocket.stage11.done|Тяга выросла|More Thrust|Тяга зросла
pocketsun.rocket.stage5.done|Корпус усилен|Hull Reinforced|Корпус посилено
pocketsun.rocket.stage7.done|Новая тяга|New Thrust|Нова тяга
pocketsun.body.venus.about|465 °C, 90 атмосфер, кислотные дожди. Берите еду и дерево.|465 °C, 90 atmospheres, acid rain. Bring food and wood.|465 °C, 90 атмосфер, кислотні дощі. Беріть їжу й дерево.
pocketsun.titan.hint|Голограмма показывает места. Щелчок крадучись расставит блоки из инвентаря.|The hologram shows the places. Sneak-click sets blocks from your inventory.|Голограма показує місця. Клацання крадучись розставить блоки з інвентарю.
pocketsun.table.rocket.third|Ракета уже летает. Детали из металлов Венеры поднимут её до третьего уровня.|The rocket already flies. Parts made of Venus metals raise it to tier 3.|Ракета вже літає. Деталі з металів Венери піднімуть її до третього рівня.
pocketsun.flight.fill3|«+» берёт из инвентаря баллоны, еду и любые стержни|"+" takes canisters, food and any rods|«+» бере з інвентарю балони, їжу та будь-які стрижні
pocketsun.flight.pick3|Выберите на карте, куда лететь. Ракета третьего уровня тратит на треть меньше запасов.|Choose where to fly on the map. A tier 3 rocket uses a third less supplies.|Виберіть на карті, куди летіти. Ракета третього рівня витрачає на третину менше запасів.
pocketsun.beyond3.1|Ракета третьего уровня готова. Её собрали из того, что нашлось под облаками Венеры.|The tier 3 rocket is ready. It was built from what lay beneath the clouds of Venus.|Ракета третього рівня готова. Її зібрали з того, що знайшлося під хмарами Венери.
pocketsun.beyond3.2|Меркурий. Днём там плавится свинец, ночью замерзает всё остальное.|Mercury. By day lead melts there, by night everything else freezes.|Меркурій. Удень там плавиться свинець, уночі замерзає все інше.
pocketsun.beyond3.title|МЕРКУРИЙ БЛИЗКО|MERCURY IS NEAR|МЕРКУРІЙ БЛИЗЬКО
pocketsun.beyond3.end|Посадка появится в следующей главе|Landing comes in the next chapter|Посадка з'явиться в наступному розділі
advancement.pocketsun.fuel3|Топливо третьего уровня|Tier 3 Fuel|Паливо третього рівня
advancement.pocketsun.fuel3.desc|Упакуйте жар-кристаллы в топливный стержень|Pack ember crystals into a fuel rod|Упакуйте жар-кристали в паливний стрижень
advancement.pocketsun.rocket3|Дальше Венеры|Beyond Venus|Далі Венери
advancement.pocketsun.rocket3.desc|Улучшите ракету до третьего уровня|Upgrade the rocket to tier 3|Покращте ракету до третього рівня
advancement.pocketsun.jetpack|Без лестниц|No Stairs Needed|Без сходів
advancement.pocketsun.jetpack.desc|Пристегните реактивный ранец к нагруднику|Attach a jetpack to your chestplate|Пристебніть реактивний ранець до нагрудника
advancement.pocketsun.hammer|Девять за раз|Nine at Once|Дев'ять за раз
advancement.pocketsun.hammer.desc|Сделайте рениевый молот|Make a rhenium hammer|Зробіть ренієвий молот""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, k; T[k] = v
G = """#31|Ракета третьего уровня|Tier 3 Rocket|Ракета третього рівня
Из чего: тугоплавкий сплав, рений, висмут и жар-кристаллы. Всё это есть на Венере. Кристалл данных лежит в старых зондах, еду и баллоны берите с собой.|Made of: refractory alloy, rhenium, bismuth and ember crystals. All of it is on Venus. Old probes hold data crystals, bring food and canisters with you.|З чого: тугоплавкий сплав, реній, вісмут і жар-кристали. Усе це є на Венері. Кристал даних лежить у старих зондах, їжу й балони беріть із собою.
Сборка: тот же стол внутри ракеты, снова четыре этапа. Летать во время улучшения можно.|Assembly: the same table inside the rocket, four stages again. You can still fly while upgrading.|Збирання: той самий стіл усередині ракети, знову чотири етапи. Літати під час покращення можна.
Топливо: упаковщик делает стержень из четырёх жар-кристаллов и пустого стержня.|Fuel: the packer turns four ember crystals and an empty rod into a fuel rod.|Паливо: пакувальник робить стрижень із чотирьох жар-кристалів і порожнього стрижня.
Что даёт: перелёты на треть дешевле. Стержень с жар-кристаллами заменяет два обычных.|What it gives: flights cost a third less. An ember rod counts as two.|Що дає: перельоти на третину дешевші. Стрижень із жар-кристалами замінює два звичайні.
#32|Реактивный ранец|Jetpack|Реактивний ранець
Надеть: возьмите ранец в руку и нажмите ПКМ, он пристегнётся к нагруднику. Скафандр снимать не нужно.|Attach: hold the jetpack and right-click, it clips onto your chestplate. No need to take the suit off.|Вдягнути: візьміть ранець у руку й натисніть ПКМ, він пристебнеться до нагрудника. Скафандр знімати не треба.
Лететь: держите прыжок. Вместе с приседанием ранец удерживает высоту и тратит вдвое меньше. Прыжок у самой земли гасит падение.|Fly: hold jump. With sneak held too, it hovers and burns half as much. A burst just above the ground cancels the fall.|Летіти: тримайте стрибок. Разом із присіданням ранець тримає висоту й витрачає вдвічі менше. Стрибок біля самої землі гасить падіння.
Заправить: топливо в руку и ПКМ, крадучись зальёте полный бак.|Refuel: fuel in hand and right-click, sneak to fill the whole tank.|Заправити: паливо в руку і ПКМ, крадучись заллєте повний бак.
Топливо: уголь слабый и на 6 секунд, метан 14, гелий-3 22, кристаллы Деймоса минута, жар-кристаллы полторы минуты и самая сильная тяга.|Fuel: coal is weak and lasts 6 seconds, methane 14, helium-3 22, Deimos crystals a minute, ember crystals a minute and a half with the strongest thrust.|Паливо: вугілля слабке й на 6 секунд, метан 14, гелій-3 22, кристали Деймоса хвилина, жар-кристали півтори хвилини й найсильніша тяга.
Снять: возьмите нагрудник в руку и нажмите ПКМ крадучись.|Detach: hold the chestplate and right-click while sneaking.|Зняти: візьміть нагрудник у руку й натисніть ПКМ крадучись.
#33|Инструменты и панели|Tools and Panels|Інструменти й панелі
Тугоплавкая кирка: сразу плавит руду в слитки.|Refractory pickaxe: smelts ore into ingots right away.|Тугоплавке кайло: одразу плавить руду в злитки.
Рениевый молот: ломает квадрат 3×3. Крадётесь: один блок.|Rhenium hammer: breaks a 3×3 square. Sneak for a single block.|Ренієвий молот: ламає квадрат 3×3. Крадетеся: один блок.
Мечи: тугоплавкий поджигает, висмутовая сабля бьёт быстрее и задевает врагов рядом.|Swords: the refractory one ignites, the bismuth sabre is faster and hits enemies nearby.|Мечі: тугоплавкий підпалює, вісмутова шабля б'є швидше й зачіпає ворогів поруч.
Висмутовая солнечная панель: втрое сильнее обычной, под облаками Венеры в шесть раз.|Bismuth solar panel: three times stronger than the basic one, six times under the clouds of Venus.|Вісмутова сонячна панель: утричі сильніша за звичайну, під хмарами Венери вшестеро.
Обшивка и панели: выдерживают давление Венеры.|Plating and panels: withstand the pressure of Venus.|Обшивка й панелі: витримують тиск Венери.""".split("\n")
pages = {}
for l in G:
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang19", len(T))
