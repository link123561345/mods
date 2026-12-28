"""Тексты 2.10.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.battery_bank|Аккумулятор|Battery Bank|Акумулятор
block.pocketsun.grow_lamp|Фитолампа|Grow Lamp|Фітолампа
block.pocketsun.mining_drill|Буровая установка|Mining Drill|Бурова установка
block.pocketsun.base_monitor|Пульт базы|Base Monitor|Пульт бази
block.pocketsun.seismograph|Сейсмограф|Seismograph|Сейсмограф
block.pocketsun.pressure_door|Автоматический шлюз|Pressure Door|Автоматичний шлюз
block.pocketsun.depth_crystal_ore|Базальт с кристаллом недр|Depth Crystal Ore|Базальт із кристалом надр
item.pocketsun.pressure_door|Автоматический шлюз|Pressure Door|Автоматичний шлюз
item.pocketsun.depth_crystal|Кристалл недр|Depth Crystal|Кристал надр
item.pocketsun.dome_kit|Складной жилой купол|Folding Habitat Dome|Складаний житловий купол
item.pocketsun.dome_kit.tip1|Щёлкните по ровному грунту: там встанет наружная дверь.|Click level ground: the outer door will stand there.|Клацніть по рівному ґрунту: там стане зовнішня дверця.
item.pocketsun.dome_kit.tip2|Нужно место: 19 блоков вперёд и 13 в ширину.|Needs room: 19 blocks ahead and 13 across.|Потрібне місце: 19 блоків уперед і 13 завширшки.
item.pocketsun.greenhouse_kit|Складная теплица|Folding Greenhouse|Складана теплиця
item.pocketsun.greenhouse_kit.tip1|Щёлкните по ровному грунту: там встанет наружная дверь.|Click level ground: the outer door will stand there.|Клацніть по рівному ґрунту: там стане зовнішня дверця.
item.pocketsun.greenhouse_kit.tip2|Внутри грядки и фитолампа. Нужны только семена.|Beds and a grow lamp inside. Just bring seeds.|Усередині грядки й фітолампа. Потрібне лише насіння.
item.pocketsun.tunnel_kit|Складной переход|Folding Tunnel|Складаний перехід
item.pocketsun.tunnel_kit.tip1|Щёлкните изнутри или снаружи по стене купола.|Click the wall of a dome.|Клацніть по стіні купола.
item.pocketsun.tunnel_kit.tip2|Сам дотянется до купола напротив, если он ближе 18 блоков.|Reaches the dome opposite if it is within 18 blocks.|Сам дотягнеться до купола навпроти, якщо він ближче 18 блоків.
pocketsun.kit.blocked|Не разворачивается: нужен ровный природный грунт без построек.|It won't unfold: it needs level natural ground with nothing built on it.|Не розгортається: потрібен рівний природний ґрунт без будівель.
pocketsun.kit.wall|Переход крепится снаружи к прямому участку стены купола.|A tunnel attaches to a straight part of a dome wall, from outside.|Перехід кріпиться ззовні до прямої ділянки стіни купола.
pocketsun.quake.1|Земля дрожит|The ground trembles|Земля тремтить
pocketsun.quake.2|Марсотрясение! Держитесь подальше от трещин|Marsquake! Keep away from the cracks|Марсотрус! Тримайтеся подалі від тріщин
pocketsun.quake.3|Сильное марсотрясение! Выходите из пещер|A strong marsquake! Get out of the caves|Сильний марсотрус! Виходьте з печер
pocketsun.quake.soon|Сейсмограф: толчки через %s с|Seismograph: tremors in %s s|Сейсмограф: поштовхи за %s с
pocketsun.quake.now|Перо мечется: толчки идут прямо сейчас|The needle is racing: tremors right now|Перо метається: поштовхи йдуть просто зараз
pocketsun.quake.forecast|Следующие толчки примерно через %s мин|Next tremors in about %s min|Наступні поштовхи приблизно за %s хв
pocketsun.quake.silent|Перо неподвижно. Этот прибор настроен на Марс|The needle is still. This device is tuned to Mars|Перо нерухоме. Цей прилад налаштовано на Марс
pocketsun.quake.last|Последний разлом: X %s, Z %s. До него %s блоков.|Last rift: X %s, Z %s. It is %s blocks away.|Останній розлом: X %s, Z %s. До нього %s блоків.
pocketsun.quake.rift|Разлом|The Rift|Розлом
pocketsun.quake.rift.sub|Планета показывает то, что прятала миллион лет|The planet shows what it hid for a million years|Планета показує те, що ховала мільйон років
pocketsun.base.air|Воздух|Air|Повітря
pocketsun.base.sealed|Герметично|Sealed|Герметично
pocketsun.base.space|Объём|Volume|Об'єм
pocketsun.base.open|Утечка|Leak|Витік
pocketsun.base.ice|Льда на|Ice for|Льоду на
pocketsun.base.power|Заряд|Charge|Заряд
pocketsun.base.flow|FE за тик|FE per tick|FE за тік
pocketsun.base.left|Хватит на|Lasts for|Вистачить на
pocketsun.base.machines|Станков|Machines|Верстатів
pocketsun.base.plants|Растений|Plants|Рослин
pocketsun.base.ripe|%s, спелых %s|%s, ripe %s|%s, стиглих %s
pocketsun.base.storm|Буря|Storm|Буря
pocketsun.base.quake|Толчки|Tremors|Поштовхи
pocketsun.base.now|сейчас|now|зараз
pocketsun.base.minutes|через %s мин|in %s min|за %s хв
pocketsun.base.no_seismo|нет прибора|no device|немає приладу
pocketsun.configuration.marsquakes|Марсотрясения|Marsquakes|Марсотруси
pocketsun.configuration.quakeShake|Дрожь камеры при толчках|Camera shake during quakes|Тремтіння камери під час поштовхів
advancement.pocketsun.dome|Крыша над головой|A Roof Overhead|Дах над головою
advancement.pocketsun.dome.desc|Разверните первый складной купол или переход|Unfold your first dome or tunnel|Розгорніть перший складаний купол або перехід
advancement.pocketsun.rift|До самого дна|All the Way Down|До самого дна
advancement.pocketsun.rift.desc|Добудьте кристалл недр в разломе|Mine a depth crystal in a rift|Здобудьте кристал надр у розломі
advancement.pocketsun.deep_drill|Пусть копает железо|Let the Iron Dig|Хай копає залізо
advancement.pocketsun.deep_drill.desc|Соберите буровую установку|Build a mining drill|Зберіть бурову установку
pocketsun.guide.13.title|Своя база|Your Own Base|Своя база
pocketsun.guide.13.text|Складной купол сам развернётся на ровном грунте: внутри воздух, кровать, пульт и солнечное поле за стеной. Теплице нужны только семена. Переход соединяет купола. Шлюз открывается сам, и две его двери никогда не открыты вместе. Аккумулятор держит свет ночью и в бурю. Фитолампа ускоряет рост. Бур ставьте на грунт, а рядом сундук. Не забывайте добавлять лёд.|A folding dome opens by itself on level ground: air, a bed, a monitor inside and a solar field behind the wall. The greenhouse only needs seeds. A tunnel joins domes. The pressure door opens on its own, and its two doors are never open together. A battery bank keeps the lights on at night and in storms. A grow lamp speeds up crops. Put a drill on the ground with a chest beside it. Remember to add ice.|Складаний купол сам розгорнеться на рівному ґрунті: усередині повітря, ліжко, пульт, а за стіною сонячне поле. Теплиці потрібне лише насіння. Перехід з'єднує куполи. Шлюз відчиняється сам, і дві його дверцята ніколи не відчинені разом. Акумулятор тримає світло вночі та в бурю. Фітолампа прискорює ріст. Бур ставте на ґрунт, а поруч скриню. Не забувайте додавати лід.
pocketsun.guide.14.title|Марсотрясения|Marsquakes|Марсотруси
pocketsun.guide.14.text|Сначала слышен далёкий гул, потом приходят толчки. Равнина раскрывается трещиной, а под ней каверна с рудой и кристаллами недр. Больше их нигде нет: из них делают бур, и горят они дольше угля. В пещерах сыплются камни, поэтому во время толчков лучше выйти наружу. Купола, ракету и постройки предшественников трещины обходят. Сейсмограф предупредит за полминуты, подаст сигнал редстоуна и подскажет, где последний разлом.|First comes a distant rumble, then the tremors. The plain splits open, and beneath lies a cavern with ore and depth crystals. They are found nowhere else: drills are made from them, and they burn longer than coal. Stones fall in caves, so go outside during a quake. Rifts avoid domes, the rocket and ancient buildings. A seismograph warns you half a minute ahead, sends a redstone signal and tells where the last rift is.|Спершу чути далекий гул, потім приходять поштовхи. Рівнина розкривається тріщиною, а під нею каверна з рудою та кристалами надр. Більше їх ніде немає: з них роблять бур, і горять вони довше за вугілля. У печерах сиплеться каміння, тож під час поштовхів краще вийти назовні. Куполи, ракету й будівлі попередників тріщини оминають. Сейсмограф попередить за пів хвилини, подасть сигнал редстоуну й підкаже, де останній розлом.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, k; T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang7", len(T))
