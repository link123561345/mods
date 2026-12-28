"""Тексты 2.12.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.sabatier_reactor|Реактор Сабатье|Sabatier Reactor|Реактор Сабатьє
block.pocketsun.maglev_rail|Магнитный рельс|Maglev Rail|Магнітна рейка
block.pocketsun.maglev_station|Станция маглева|Maglev Station|Станція маглева
item.pocketsun.methane_cell|Баллон метана|Methane Cell|Балон метану
item.pocketsun.superconductor|Сверхпроводник|Superconductor|Надпровідник
item.pocketsun.maglev_engine|Головной вагон маглева|Maglev Engine|Головний вагон маглева
item.pocketsun.maglev_engine.tip1|Поставьте на магнитный рельс. Садитесь и ведите: вперёд, назад.|Place it on a maglev rail. Get in and drive: forward, back.|Поставте на магнітну рейку. Сідайте й ведіть: уперед, назад.
item.pocketsun.maglev_engine.tip2|Щелчок крадучись включает автопилот между станциями.|Sneak-click turns on the autopilot between stations.|Клацання крадькома вмикає автопілот між станціями.
item.pocketsun.maglev_cargo|Грузовой вагон маглева|Maglev Cargo Car|Вантажний вагон маглева
item.pocketsun.maglev_cargo.tip1|Щёлкните по рельсу рядом с поездом: вагон прицепится к хвосту.|Click a rail near a train: the car couples to its tail.|Клацніть по рейці біля поїзда: вагон причепиться до хвоста.
item.pocketsun.maglev_cargo.tip2|Восемь вагонов на поезд, в каждом сундук.|Eight cars per train, a chest in each.|Вісім вагонів на поїзд, у кожному скриня.
entity.pocketsun.maglev_engine|Маглев|Maglev|Маглев
entity.pocketsun.maglev_cargo|Грузовой вагон|Cargo Car|Вантажний вагон
pocketsun.sabatier.intake|Нужен марсианский воздух|Needs Martian air|Потрібне марсіанське повітря
pocketsun.sabatier.water|Вода: %s из 8000 мВ. Забирайте ведром|Water: %s of 8000 mB. Take it with a bucket|Вода: %s із 8000 мВ. Забирайте відром
pocketsun.sabatier.dry|Воды пока мало: %s из 1000 мВ|Not enough water yet: %s of 1000 mB|Води поки мало: %s із 1000 мВ
pocketsun.rocket.fuel|Топливо: метан или топливные элементы|Fuel: methane or fuel cells|Паливо: метан або паливні елементи
pocketsun.maglev.mode.stop|Станция: просто остановка|Station: just a stop|Станція: просто зупинка
pocketsun.maglev.mode.load|Станция: погрузка из сундуков в вагоны|Station: loading from chests into cars|Станція: завантаження зі скринь у вагони
pocketsun.maglev.mode.unload|Станция: разгрузка из вагонов в сундуки|Station: unloading from cars into chests|Станція: розвантаження з вагонів у скрині
pocketsun.maglev.speed|%s км/ч|%s km/h|%s км/год
pocketsun.maglev.auto|Автопилот: %s км/ч|Autopilot: %s km/h|Автопілот: %s км/год
pocketsun.maglev.wait|Автопилот: стоянка|Autopilot: stopped at a station|Автопілот: стоянка
pocketsun.maglev.on|Автопилот включён: поезд ходит между станциями|Autopilot on: the train runs between stations|Автопілот увімкнено: поїзд ходить між станціями
pocketsun.maglev.off|Автопилот выключен|Autopilot off|Автопілот вимкнено
pocketsun.maglev.busy|Здесь уже стоит вагон|A car is already here|Тут уже стоїть вагон
pocketsun.maglev.no_engine|Рядом нет поезда или за ним не хватает рельсов|No train nearby, or not enough rail behind it|Поруч немає поїзда або за ним бракує рейок
advancement.pocketsun.methane|Топливо из воздуха|Fuel from Thin Air|Паливо з повітря
advancement.pocketsun.methane.desc|Получите метан в реакторе Сабатье|Make methane in a Sabatier reactor|Отримайте метан у реакторі Сабатьє
advancement.pocketsun.maglev|Без трения|Frictionless|Без тертя
advancement.pocketsun.maglev.desc|Соберите головной вагон маглева|Build a maglev engine|Зберіть головний вагон маглева
pocketsun.guide.17.title|Реактор Сабатье|The Sabatier Reactor|Реактор Сабатьє
pocketsun.guide.17.text|Реактор берёт углекислый газ прямо из марсианского воздуха, а водород из льда. Получаются метан и вода. Катализатор нужен никелевый: слитка хватает на шестнадцать баллонов. Поставьте реактор снаружи или в стену купола, иначе дышать ему нечем. Метан подходит для ракеты, марсохода и топливного генератора. Воду заберите ведром или трубой. Если рядом стоит кислородный распределитель, вода сама уйдёт в него и станет воздухом.|The reactor takes carbon dioxide straight from Martian air and hydrogen from ice. Out come methane and water. It needs a nickel catalyst: one ingot lasts sixteen cells. Put it outside or in a dome wall, or it has nothing to breathe. Methane fuels the rocket, the rover and the combustion generator. Take the water with a bucket or a pipe. If an oxygen generator stands beside it, the water flows in and becomes air.|Реактор бере вуглекислий газ просто з марсіанського повітря, а водень із льоду. Виходять метан і вода. Каталізатор потрібен нікелевий: зливка вистачає на шістнадцять балонів. Поставте реактор ззовні або в стіну купола, інакше йому нічим дихати. Метан підходить для ракети, марсохода й паливного генератора. Воду заберіть відром або трубою. Якщо поруч стоїть кисневий розподільник, вода сама піде в нього й стане повітрям.
pocketsun.guide.18.title|Маглев|The Maglev|Маглев
pocketsun.guide.18.text|Поезд парит над магнитными рельсами и не тратит топлива: в них сверхпроводник из иридия. Рельсы гнутся и поднимаются, как обычные. Поставьте головной вагон, к нему прицепите до восьми грузовых. Щелчок крадучись по головному включает автопилот. На станции поезд стоит пять секунд. Щёлкните по станции, чтобы выбрать погрузку или разгрузку: вагоны сами обменяются с сундуками в двух блоках от пути. Поезд на автопилоте сам прогружает мир вокруг себя.|The train floats over magnetic rails and burns no fuel: they hold an iridium superconductor. Rails bend and climb like ordinary ones. Place the engine and couple up to eight cargo cars. Sneak-click the engine for the autopilot. The train waits five seconds at a station. Click the station to choose loading or unloading: cars trade with chests within two blocks of the track. A train on autopilot keeps the world around it loaded.|Поїзд ширяє над магнітними рейками й не витрачає палива: у них надпровідник з іридію. Рейки гнуться й піднімаються, як звичайні. Поставте головний вагон, до нього причепіть до восьми вантажних. Клацання крадькома по головному вмикає автопілот. На станції поїзд стоїть п'ять секунд. Клацніть по станції, щоб вибрати завантаження чи розвантаження: вагони самі обміняються зі скринями за два блоки від колії. Поїзд на автопілоті сам прогружає світ навколо себе.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang9", len(T))
