"""Тексты 5.1.0: пояс, Юпитер, сеть баз, контракты, правила, рассветные обвалы, буря в ядре. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.asteroid_carbon|Углистый астероид|Carbonaceous Asteroid Rock|Вуглистий астероїд
block.pocketsun.asteroid_stone|Каменный астероид|Stony Asteroid Rock|Кам'яний астероїд
block.pocketsun.asteroid_metal|Железный астероид|Metallic Asteroid Rock|Залізний астероїд
block.pocketsun.platinum_ore|Платиновая руда|Platinum Ore|Платинова руда
block.pocketsun.belt_nickel_ore|Никелевая руда астероида|Asteroid Nickel Ore|Нікелева руда астероїда
block.pocketsun.belt_diamond_ore|Алмазная руда астероида|Asteroid Diamond Ore|Алмазна руда астероїда
block.pocketsun.platinum_block|Платиновый блок|Block of Platinum|Платиновий блок
block.pocketsun.living_iron_ore|Живая жила|Living Vein|Жива жила
block.pocketsun.relay_terminal|Терминал связи|Relay Terminal|Термінал зв'язку
block.pocketsun.relay_beacon|Маяк программы|Programme Beacon|Маяк програми
item.pocketsun.raw_platinum|Рудная платина|Raw Platinum|Рудна платина
item.pocketsun.platinum_ingot|Платиновый слиток|Platinum Ingot|Платиновий злиток
item.pocketsun.living_iron|Живое железо|Living Iron|Живе залізо
item.pocketsun.living_iron.tip|Тянется к руке. Жила открывается только в бурю.|It leans towards your hand. Its vein opens only in a storm.|Тягнеться до руки. Жила відкривається лише в бурю.
item.pocketsun.magnetic_shield|Магнитный экран|Magnetic Shield|Магнітний екран
item.pocketsun.magnetic_shield.tip|Щёлкните им по пульту ракеты 4 уровня. Без него к Юпитеру не подойти.|Use it on the console of a tier 4 rocket. Jupiter is out of reach without it.|Клацніть ним по пульту ракети 4 рівня. Без нього до Юпітера не підійти.
biome.pocketsun.belt_carbon|Углистые камни|Carbonaceous Rocks|Вуглисті камені
biome.pocketsun.belt_stone|Каменные обломки|Stony Fragments|Кам'яні уламки
biome.pocketsun.belt_metal|Железные осколки|Iron Shards|Залізні уламки
biome.pocketsun.belt_ice|Ледяные глыбы|Icy Boulders|Крижані брили
biome.pocketsun.jupiter_clouds|Облака Юпитера|Clouds of Jupiter|Хмари Юпітера
pocketsun.body.belt|Пояс астероидов|Asteroid Belt|Пояс астероїдів
pocketsun.body.belt.about|Тысячи камней без воздуха. Здесь есть платина.|Thousands of airless rocks. There is platinum here.|Тисячі каменів без повітря. Тут є платина.
pocketsun.body.jupiter.about|Газовый гигант: сесть не на что, платформа висит в облаках.|A gas giant: nothing to land on, the platform hangs in the clouds.|Газовий гігант: сісти ні на що, платформа висить у хмарах.
pocketsun.flight.viabelt|Отсюда не долететь. Только из пояса астероидов.|Out of range from here. Only from the asteroid belt.|Звідси не долетіти. Лише з поясу астероїдів.
pocketsun.flight.frombelt|Отсюда летают на Марс и к Юпитеру|From here you can reach Mars and Jupiter|Звідси літають на Марс і до Юпітера
pocketsun.flight.fromjupiter|Отсюда летают только в пояс астероидов|From here you can only reach the asteroid belt|Звідси літають лише в пояс астероїдів
pocketsun.flight.noshield|Нужен магнитный экран: щёлкните им по пульту|A magnetic shield is needed: use it on the console|Потрібен магнітний екран: клацніть ним по пульту
pocketsun.flight.steer|WASD или стрелки: уводите ракету от камней|WASD or arrow keys: steer clear of the rocks|WASD або стрілки: відводьте ракету від каменів
pocketsun.flight.hits|Удары по обшивке: %s|Hull hits: %s|Удари по обшивці: %s
pocketsun.shield.done|Магнитный экран установлен. Дорога к Юпитеру открыта|Magnetic shield installed. The way to Jupiter is open|Магнітний екран встановлено. Шлях до Юпітера відкрито
pocketsun.shield.has|В этой ракете экран уже стоит|This rocket already has a shield|У цій ракеті екран уже стоїть
pocketsun.shield.early|Экран подходит только к ракете 4 уровня|The shield fits only a tier 4 rocket|Екран підходить лише до ракети 4 рівня
pocketsun.belt.title|Пояс астероидов|The Asteroid Belt|Пояс астероїдів
pocketsun.belt.title.sub|Осколки планеты, которая не сложилась|Pieces of a planet that never was|Уламки планети, яка не склалася
pocketsun.jupiter.title|Юпитер|Jupiter|Юпітер
pocketsun.jupiter.title.sub|Под ногами шестьдесят тысяч километров неба|Sixty thousand kilometres of sky beneath you|Під ногами шістдесят тисяч кілометрів неба
pocketsun.jupiter.atm|атм|atm|атм
pocketsun.belt.tether|Аварийный трос вернул вас к ракете: ушло две минуты воздуха|The emergency tether pulled you back: it cost two minutes of air|Аварійний трос повернув вас до ракети: пішло дві хвилини повітря
pocketsun.mercury.creak|Камень трещит от жара: сейчас что-то обвалится!|The rock is cracking in the heat: something is about to fall!|Камінь тріщить від жару: зараз щось обвалиться!
pocketsun.core.soon|Гул нарастает: ядро просыпается|The hum is rising: the core is waking|Гул наростає: ядро прокидається
pocketsun.core.start|Магнитная буря! Держитесь подальше от стен|Magnetic storm! Keep away from the walls|Магнітна буря! Тримайтеся подалі від стін
pocketsun.core.vein|Магнитная буря! Рядом открылась живая жила, ищите голубое свечение|Magnetic storm! A living vein has opened nearby, look for a blue glow|Магнітна буря! Поруч відкрилася жива жила, шукайте блакитне сяйво
pocketsun.core.over|Буря стихла. Жила закроется через полминуты|The storm is over. The vein closes in half a minute|Буря вщухла. Жила закриється за пів хвилини
pocketsun.core.hud|магнитная буря|magnetic storm|магнітна буря
pocketsun.core.hud.soon|ядро гудит|core humming|ядро гуде
pocketsun.hub.title|Сеть баз|Base Network|Мережа баз
pocketsun.hub.open|Сеть баз|Network|Мережа баз
pocketsun.hub.tab.bases|Базы|Bases|Бази
pocketsun.hub.tab.routes|Рейсы|Routes|Рейси
pocketsun.hub.tab.contracts|Контракты|Contracts|Контракти
pocketsun.hub.tab.rules|Сложность|Difficulty|Складність
pocketsun.hub.base|%s, база %s|%s, base %s|%s, база %s
pocketsun.hub.none|Баз пока нет. База появляется в сети, когда на ней стоит пульт базы. Имя ей даёт подписанная бирка.|No bases yet. A base joins the network once it has a base monitor. A named name tag gives it a name.|Баз поки немає. База з'являється в мережі, коли на ній стоїть пульт бази. Ім'я їй дає підписана бирка.
pocketsun.hub.nodocks|Грузовых площадок пока нет. Поставьте две и посадите на одну из них грузовую ракету.|No cargo docks yet. Build two and place a cargo rocket on one of them.|Вантажних майданчиків поки немає. Поставте два й посадіть на один із них вантажну ракету.
pocketsun.hub.fine|всё в порядке|all is well|усе гаразд
pocketsun.hub.never|показаний ещё не было|no readings yet|показань ще не було
pocketsun.hub.ago|никого рядом, показания %s назад|nobody near, readings from %s ago|нікого поруч, показання %s тому
pocketsun.hub.air|Воздух|Air|Повітря
pocketsun.hub.open_air|нет|none|немає
pocketsun.hub.power|Заряд|Charge|Заряд
pocketsun.hub.heat|Снаружи|Outside|Зовні
pocketsun.hub.alarm|Тревога! %s: %s|Alarm! %s: %s|Тривога! %s: %s
pocketsun.hub.alarm.1|воздух уходит|air is leaking|повітря виходить
pocketsun.hub.alarm.2|кончается воздух|running out of air|закінчується повітря
pocketsun.hub.alarm.3|кончился ток|out of power|закінчився струм
pocketsun.hub.load|груз %s/27, топливо %s|cargo %s/27, fuel %s|вантаж %s/27, паливо %s
pocketsun.hub.noship|ракеты нет|no rocket|ракети немає
pocketsun.hub.notarget|куда?|where to?|куди?
pocketsun.hub.every.off|без графика|no schedule|без графіка
pocketsun.hub.every|раз в %s мин|every %s min|раз на %s хв
pocketsun.hub.go|Пуск|Launch|Пуск
pocketsun.hub.next|следующий рейс через %s|next flight in %s|наступний рейс за %s
pocketsun.contract.trust|Выполнено: %s, награды больше на %s%%|Completed: %s, rewards up by %s%%|Виконано: %s, нагороди більші на %s%%
pocketsun.contract.fresh|новые через %s|new ones in %s|нові за %s
pocketsun.contract.bring|Привезти: %s, %s шт.|Deliver: %s, %s pcs.|Привезти: %s, %s шт.
pocketsun.contract.beacon|Починить погасший маяк|Repair a dead beacon|Полагодити згаслий маяк
pocketsun.contract.endure.mars|Простоять %s с под открытым небом в пылевую бурю|Stand outside for %s s in a dust storm|Простояти %s с просто неба в пилову бурю
pocketsun.contract.endure.venus|Простоять %s с под открытым небом в непогоду Венеры|Stand outside for %s s in Venusian weather|Простояти %s с просто неба в негоду Венери
pocketsun.contract.endure.mercury|Простоять %s с под открытым небом в солнечную вспышку|Stand outside for %s s in a solar flare|Простояти %s с просто неба в сонячний спалах
pocketsun.contract.freight|Привезти грузовой ракетой: занятых ячеек %s|Bring in by cargo rocket: %s filled slots|Привезти вантажною ракетою: зайнятих комірок %s
pocketsun.contract.prize|Награда|Reward|Нагорода
pocketsun.contract.take|Взять|Accept|Взяти
pocketsun.contract.give|Сдать|Hand in|Здати
pocketsun.contract.going|В работе|In progress|У роботі
pocketsun.contract.claim|Забрать|Claim|Забрати
pocketsun.contract.drop|Отказ|Drop|Відмова
pocketsun.contract.done|Контракт выполнен. Награда ждёт у терминала связи или пульта базы|Contract complete. Claim the reward at a relay terminal or base monitor|Контракт виконано. Нагорода чекає біля термінала зв'язку або пульта бази
pocketsun.contract.many|Больше трёх контрактов сразу не берут|No more than three contracts at once|Більше трьох контрактів одразу не беруть
pocketsun.contract.left|Осталось сдать: %s|Left to hand in: %s|Залишилося здати: %s
pocketsun.contract.plates|Для ремонта нужны медные пластины: %s|Copper plates needed for the repair: %s|Для ремонту потрібні мідні пластини: %s
pocketsun.rules.easy|Лёгкая|Easy|Легка
pocketsun.rules.normal|Обычная|Normal|Звичайна
pocketsun.rules.hard|Тяжёлая|Hard|Важка
pocketsun.rules.air|Расход воздуха|Air use|Витрата повітря
pocketsun.rules.air.about|как быстро пустеют баллоны|how fast the tanks run dry|як швидко порожніють балони
pocketsun.rules.suit|Износ защиты|Suit wear|Знос захисту
pocketsun.rules.suit.about|радиация, жар и холод против скафандра|radiation, heat and cold against the suit|радіація, жар і холод проти скафандра
pocketsun.rules.risk|Частота бедствий|Disasters|Частота лих
pocketsun.rules.risk.about|бури, толчки, вспышки; 0%% - никогда|storms, quakes, flares; 0%% means never|бурі, поштовхи, спалахи; 0%% - ніколи
pocketsun.rules.cost|Цена ракет|Rocket price|Ціна ракет
pocketsun.rules.cost.about|и марсоходов на сборочном столе|and rovers at the assembly table|і марсоходів на складальному столі
pocketsun.rules.note|Правила общие для всего мира и действуют сразу.|The rules are shared by the whole world and apply at once.|Правила спільні для всього світу й діють одразу.
pocketsun.rules.closed|Менять правила может только хозяин мира или оператор.|Only the world owner or an operator can change the rules.|Змінювати правила може лише господар світу або оператор.
pocketsun.guide.group.far|Дальше Марса|Beyond Mars|Далі за Марс
pocketsun.guide.group.network|Сеть и правила|Network and rules|Мережа й правила
pocketsun.journal.tab.far|Дальние|Far worlds|Далекі
pocketsun.journal.belt_stone|Каменные обломки|Stony fragments|Кам'яні уламки
pocketsun.journal.belt_stone.text|Самый частый камень пояса. На одном из них стоит ракета.|The most common rock of the belt. The rocket stands on one.|Найчастіший камінь поясу. На одному з них стоїть ракета.
pocketsun.journal.belt_carbon|Углистые камни|Carbonaceous rocks|Вуглисті камені
pocketsun.journal.belt_carbon.text|Чернее сажи. Внутри попадаются алмазы.|Blacker than soot. There are diamonds inside.|Чорніші за сажу. Усередині трапляються алмази.
pocketsun.journal.belt_metal|Железные осколки|Iron shards|Залізні уламки
pocketsun.journal.belt_metal.text|Куски ядра разбитой планеты. В них платина.|Pieces of a shattered planet's core. They hold platinum.|Шматки ядра розбитої планети. У них платина.
pocketsun.journal.belt_ice|Ледяные глыбы|Icy boulders|Крижані брили
pocketsun.journal.belt_ice.text|Лёд старше планет. Из него делают воздух.|Ice older than the planets. It can be made into air.|Лід старший за планети. З нього роблять повітря.
pocketsun.journal.jupiter_clouds|Облака Юпитера|Clouds of Jupiter|Хмари Юпітера
pocketsun.journal.jupiter_clouds.text|Аммиачные облака до горизонта и ни одного берега.|Ammonia clouds to the horizon and not a single shore.|Аміачні хмари до обрію й жодного берега.
pocketsun.journal.core_storm|Буря в ядре|Core storm|Буря в ядрі
pocketsun.journal.core_storm.text|Железо проснулось: скафандр тянет к стенам, приборы врут.|The iron woke up: the suit is dragged to the walls and the instruments lie.|Залізо прокинулося: скафандр тягне до стін, прилади брешуть.
advancement.pocketsun.network|На связи|On the Line|На зв'язку
advancement.pocketsun.network.desc|Откройте сеть баз|Open the base network|Відкрийте мережу баз
advancement.pocketsun.contract|Работа есть|There Is Work|Робота є
advancement.pocketsun.contract.desc|Выполните контракт программы|Complete a programme contract|Виконайте контракт програми
advancement.pocketsun.trusted|Незаменимый|Indispensable|Незамінний
advancement.pocketsun.trusted.desc|Выполните десять контрактов|Complete ten contracts|Виконайте десять контрактів
advancement.pocketsun.schedule|По расписанию|On Schedule|За розкладом
advancement.pocketsun.schedule.desc|Назначьте грузовой ракете график рейсов|Give a cargo rocket a flight schedule|Призначте вантажній ракеті графік рейсів
advancement.pocketsun.dawn_crack|Утро с треском|A Cracking Morning|Ранок із тріском
advancement.pocketsun.dawn_crack.desc|Окажитесь рядом с рассветным обвалом на Меркурии|Be near a dawn rockfall on Mercury|Опиніться поруч зі світанковим обвалом на Меркурії
advancement.pocketsun.core_storm|Железная хватка|Iron Grip|Залізна хватка
advancement.pocketsun.core_storm.desc|Переждите магнитную бурю в ядре Меркурия|Sit out a magnetic storm in the core of Mercury|Перечекайте магнітну бурю в ядрі Меркурія
advancement.pocketsun.belt|Между камней|Between the Rocks|Між каменів
advancement.pocketsun.belt.desc|Долетите до пояса астероидов|Reach the asteroid belt|Долетіть до поясу астероїдів
advancement.pocketsun.clean_flight|Ни царапины|Not a Scratch|Ані подряпини
advancement.pocketsun.clean_flight.desc|Пройдите пояс без единого удара|Cross the belt without a single hit|Пройдіть пояс без жодного удару
advancement.pocketsun.shield|Свой магнит|A Magnet of Your Own|Власний магніт
advancement.pocketsun.shield.desc|Поставьте в ракету магнитный экран|Install a magnetic shield in the rocket|Поставте в ракету магнітний екран
advancement.pocketsun.jupiter|Царь планет|King of Planets|Цар планет
advancement.pocketsun.jupiter.desc|Долетите до Юпитера|Reach Jupiter|Долетіть до Юпітера
death.attack.pocketsun.crush|%1$s раздавлен атмосферой|%1$s was crushed by the atmosphere|%1$s розчавлений атмосферою
death.attack.pocketsun.crush.player|%1$s раздавлен атмосферой, сражаясь с %2$s|%1$s was crushed by the atmosphere while fighting %2$s|%1$s розчавлений атмосферою в бою з %2$s""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
G = """#40|Рассветные обвалы|Dawn rockfalls|Світанкові обвали
Когда: на рассвете, пока солнце у самого горизонта. Именно там, где безопасно ходить.|When: at dawn, while the sun is right at the horizon. Exactly where it is safe to walk.|Коли: на світанку, поки сонце біля самого обрію. Саме там, де безпечно ходити.
Предупреждение: камень трещит, экран слегка дрожит. До обвала четыре секунды.|Warning: the rock creaks and the view shakes a little. Four seconds until the fall.|Попередження: камінь тріщить, екран трохи тремтить. До обвалу чотири секунди.
На склоне вниз летят глыбы: отойдите от стены. На ровном месте открывается щель.|On a slope boulders come down: step away from the wall. On flat ground a crack opens.|На схилі вниз летять брили: відійдіть від стіни. На рівному місці відкривається щілина.
Польза: в свежей стене часто видна руда.|The good side: fresh walls often show ore.|Користь: у свіжій стіні часто видно руду.
Базу и ракету обвалы не трогают.|Rockfalls spare your base and rocket.|Базу й ракету обвали не чіпають.
#41|Буря в ядре|Core storm|Буря в ядрі
Где: в железном ядре, ниже 42 блоков высоты. Начинается, только пока там кто-то есть.|Where: in the iron core, below height 42. It only builds up while somebody is there.|Де: у залізному ядрі, нижче 42 блоків висоти. Починається, лише поки там хтось є.
За двадцать секунд нарастает гул. Сама буря длится минуту.|The hum rises twenty seconds ahead. The storm itself lasts a minute.|За двадцять секунд наростає гул. Сама буря триває хвилину.
Скафандр волнами тянет к ближайшей стене, приборы врут.|The suit is pulled to the nearest wall in waves, and the instruments lie.|Скафандр хвилями тягне до найближчої стіни, прилади брешуть.
В одной из стен открывается живая жила: голубое свечение и искры. Добывают её киркой из солнечной стали.|A living vein opens in one of the walls: a blue glow and sparks. It takes a solar steel pickaxe.|В одній зі стін відкривається жива жила: блакитне сяйво та іскри. Добувають її киркою із сонячної сталі.
Через полминуты после бури жила закрывается.|Half a minute after the storm the vein closes.|За пів хвилини після бурі жила закривається.
#42|Дорога через пояс|Crossing the belt|Шлях крізь пояс
Нужна ракета 4 уровня. С Марса она летит в пояс астероидов, из пояса к Юпитеру.|You need a tier 4 rocket. From Mars it flies to the asteroid belt, and from the belt to Jupiter.|Потрібна ракета 4 рівня. З Марса вона летить у пояс астероїдів, із поясу до Юпітера.
Каждый перегон тратит 20% запасов. Полных баков хватает на всю дорогу туда и обратно.|Each leg uses 20% of the supplies. Full tanks last for the whole trip there and back.|Кожен перегін витрачає 20% запасів. Повних баків вистачає на всю дорогу туди й назад.
В пути ракету ведёте вы: WASD или стрелки. Каждый удар камня забирает чуть больше процента воздуха и топлива.|You steer the rocket yourself: WASD or arrow keys. Each hit costs a little over one percent of air and fuel.|У дорозі ракету ведете ви: WASD або стрілки. Кожен удар каменя забирає трохи більше відсотка повітря й палива.
Больше шести ударов за полёт не засчитывается.|No more than six hits count per flight.|Більше шести ударів за політ не рахується.
#43|Пояс астероидов|Asteroid belt|Пояс астероїдів
Тяжести почти нет: прыжок уносит далеко, падать не больно. Между камнями удобно летать на ранце.|There is almost no gravity: a jump carries you far and falls do not hurt. A jetpack is handy between rocks.|Тяжіння майже немає: стрибок заносить далеко, падати не боляче. Між каменями зручно літати на ранці.
Если сорваться в пустоту, трос вернёт к ракете, но заберёт две минуты воздуха.|If you drift off into the void, the tether brings you back but costs two minutes of air.|Якщо зірватися в порожнечу, трос поверне до ракети, але забере дві хвилини повітря.
Платина: в железных осколках, нужна кирка из солнечной стали.|Platinum: in iron shards, needs a solar steel pickaxe.|Платина: у залізних уламках, потрібна кирка із сонячної сталі.
Алмазы: в углистых камнях. Никель: в каменных. Лёд для воздуха: в ледяных.|Diamonds: in carbonaceous rocks. Nickel: in stony ones. Ice for air: in icy ones.|Алмази: у вуглистих каменях. Нікель: у кам'яних. Лід для повітря: у крижаних.
#44|Юпитер|Jupiter|Юпітер
Сначала нужен магнитный экран: живое железо из ядра Меркурия и платина из пояса. Щёлкните им по пульту ракеты.|First you need a magnetic shield: living iron from the core of Mercury and platinum from the belt. Use it on the rocket console.|Спершу потрібен магнітний екран: живе залізо з ядра Меркурія та платина з поясу. Клацніть ним по пульту ракети.
Поверхности нет. Ракета раскрывает платформу на четырёх баллонах, её можно достраивать.|There is no surface. The rocket unfolds a platform on four balloons, and you can build on to it.|Поверхні немає. Ракета розкриває платформу на чотирьох балонах, її можна добудовувати.
Радиация сильная: скафандр 3 уровня держит пять минут, второго меньше минуты. В герметичной комнате защита восстанавливается.|Radiation is strong: a tier 3 suit lasts five minutes, a tier 2 suit less than one. A sealed room restores it.|Радіація сильна: скафандр 3 рівня тримає п'ять хвилин, другого менше хвилини. У герметичній кімнаті захист відновлюється.
Не падайте: ниже 60 блоков высоты давит атмосфера.|Do not fall: below height 60 the atmosphere crushes you.|Не падайте: нижче 60 блоків висоти тисне атмосфера.
#45|Сеть баз|Base network|Мережа баз
Открывается с пульта базы кнопкой «Сеть баз» или с терминала связи.|Opens from a base monitor with the Network button, or from a relay terminal.|Відкривається з пульта бази кнопкою «Мережа баз» або з термінала зв'язку.
База попадает в сеть, когда на ней стоит пульт. Подписанная бирка даёт ей имя.|A base joins the network once it has a monitor. A named name tag gives it a name.|База потрапляє в мережу, коли на ній стоїть пульт. Підписана бирка дає їй ім'я.
Видны воздух, заряд и температура. О беде приходит сообщение в чат, где бы вы ни были.|You see air, charge and temperature. Trouble is reported in chat wherever you are.|Видно повітря, заряд і температуру. Про біду приходить повідомлення в чат, хоч би де ви були.
Пока рядом с базой никого нет, она стоит на паузе и показывает последние данные.|While nobody is near, a base is paused and shows its last readings.|Поки поруч із базою нікого немає, вона стоїть на паузі й показує останні дані.
#46|Рейсы по расписанию|Scheduled flights|Рейси за розкладом
Вкладка «Рейсы» показывает все грузовые площадки и ракеты между ними.|The Routes tab shows every cargo dock and the rockets between them.|Вкладка «Рейси» показує всі вантажні майданчики й ракети між ними.
Первая кнопка меняет цель, вторая - промежуток от 5 до 60 минут, третья отправляет сразу.|The first button changes the target, the second the interval from 5 to 60 minutes, the third launches now.|Перша кнопка змінює ціль, друга - проміжок від 5 до 60 хвилин, третя відправляє одразу.
Ракета ходит туда и обратно с тем, что лежит в трюме. Без топлива она ждёт и пробует снова.|The rocket goes back and forth with whatever is in the hold. Without fuel it waits and tries again.|Ракета ходить туди й назад із тим, що лежить у трюмі. Без палива вона чекає й пробує знову.
#47|Контракты и сложность|Contracts and difficulty|Контракти й складність
В сети всегда пять поручений из миров, где вы уже были. Взять можно три сразу.|The network always has five jobs from worlds you have visited. You can hold three at once.|У мережі завжди п'ять доручень зі світів, де ви вже були. Узяти можна три одразу.
Вещи сдают у терминала. Маяк ищут по координатам, издали виден столб искр, для ремонта нужны 4 медные пластины.|Items are handed in at the terminal. A beacon is found by coordinates and a column of sparks; the repair takes 4 copper plates.|Речі здають біля термінала. Маяк шукають за координатами, здалеку видно стовп іскор, для ремонту потрібні 4 мідні пластини.
Каждый контракт поднимает награды на 5%, до половины сверху.|Each contract raises rewards by 5%, up to half as much again.|Кожен контракт піднімає нагороди на 5%, до половини зверху.
Сложность: вкладка в той же сети или команда /pocketsun rules.|Difficulty: a tab in the same network, or the /pocketsun rules command.|Складність: вкладка в тій самій мережі або команда /pocketsun rules.""".split("\n")
pages = {}
for l in G:
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()})
    d["pocketsun.cargo.earth"] = ("Площадка работает на любой планете, кроме Земли", "Docks work on any world except Earth", "Майданчик працює на будь-якій планеті, крім Землі")[k]
    json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang22", len(T))
