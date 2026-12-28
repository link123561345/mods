"""Тексты 3.0.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.greenhouse_core|Парниковый генератор|Greenhouse Gas Generator|Парниковий генератор
block.pocketsun.mirror_station|Станция орбитальных зеркал|Orbital Mirror Station|Станція орбітальних дзеркал
item.pocketsun.orbital_mirror|Орбитальное зеркало|Orbital Mirror|Орбітальне дзеркало
item.pocketsun.orbital_mirror.tip|Плёнка из иридия шириной в километр, сложенная до размера ящика|A kilometre of iridium film folded into a crate|Плівка з іридію завширшки кілометр, складена до розміру ящика
pocketsun.titan.missing|Не хватает блоков:|Blocks still needed:|Бракує блоків:
pocketsun.titan.loaded|Загружено: %s|Loaded: %s|Завантажено: %s
pocketsun.titan.orbit|Зеркало раскрылось на орбите: %s из %s|A mirror has unfolded in orbit: %s of %s|Дзеркало розкрилося на орбіті: %s із %s
pocketsun.titan.hint|Голограмма показывает, куда что ставить. Щёлкните по пульту крадучись: он сам расставит блоки из инвентаря.|The hologram shows what goes where. Sneak-click the console and it will place blocks from your inventory.|Голограма показує, куди що ставити. Клацніть по пульту крадькома: він сам розставить блоки з інвентаря.
pocketsun.titan.blocks|Собрано|Built|Зібрано
pocketsun.titan.power|Заряд|Charge|Заряд
pocketsun.titan.stock|В запасе|In stock|У запасі
pocketsun.titan.methane|Метан|Methane|Метан
pocketsun.titan.orbit_|На орбите|In orbit|На орбіті
pocketsun.titan.burn|Горит ещё|Burning for|Горить ще
pocketsun.terra.warmth|Тепло|Warmth|Тепло
pocketsun.terra.gas|Давление|Pressure|Тиск
pocketsun.terra.terra|Оживление|Terraforming|Оживлення
pocketsun.terra.next|На %s%%: %s|At %s%%: %s|На %s%%: %s
pocketsun.terra.done|Марс живёт сам. Снимайте шлем.|Mars lives on its own. Take off your helmet.|Марс живе сам. Знімайте шолом.
pocketsun.terra.stage1|Оттепель|The Thaw|Відлига
pocketsun.terra.stage1.sub|тает лёд на полюсах|the polar ice is melting|тане лід на полюсах
pocketsun.terra.stage2|Первая вода|First Water|Перша вода
pocketsun.terra.stage2.sub|на дне каньонов стоит вода, небо светлеет|water stands in the canyons and the sky grows lighter|на дні каньйонів стоїть вода, небо світлішає
pocketsun.terra.stage3|Первый дождь|First Rain|Перший дощ
pocketsun.terra.stage3.sub|реки нашли русла, по берегам пошла трава|rivers have found their beds, grass spreads along the banks|річки знайшли русла, берегами пішла трава
pocketsun.terra.stage4|Зелёный Марс|Green Mars|Зелений Марс
pocketsun.terra.stage4.sub|на равнинах поднимаются деревья|trees are rising on the plains|на рівнинах здіймаються дерева
pocketsun.terra.stage5|Новый мир|A New World|Новий світ
pocketsun.terra.stage5.sub|воздухом можно дышать, шлем больше не нужен|the air is breathable, you no longer need a helmet|повітрям можна дихати, шолом більше не потрібен
pocketsun.weather.rain|Над Марсом идёт дождь|It is raining on Mars|Над Марсом іде дощ
advancement.pocketsun.titan|Сдвинуть планету|Moving a Planet|Зрушити планету
advancement.pocketsun.titan.desc|Соберите машину терраформирования|Build a terraforming machine|Зберіть машину тераформування
advancement.pocketsun.blue_sky|Голубое небо|Blue Sky|Блакитне небо
advancement.pocketsun.blue_sky.desc|Дождитесь первой открытой воды на Марсе|See the first open water on Mars|Дочекайтеся першої відкритої води на Марсі
advancement.pocketsun.new_world|Новый мир|A New World|Новий світ
advancement.pocketsun.new_world.desc|Сделайте воздух Марса пригодным для дыхания|Make the air of Mars breathable|Зробіть повітря Марса придатним для дихання
pocketsun.guide.19.title|Парниковый генератор|Greenhouse Gas Generator|Парниковий генератор
pocketsun.guide.19.text|Башня высотой в двенадцать блоков, сгущает атмосферу. Поставьте пульт, голограмма покажет ярусы, а щелчок крадучись расставит блоки из инвентаря. Работает на метане из реактора Сабатье и токе: 300 FE за тик. Один баллон даёт процент атмосферы, башен может быть сколько угодно. Кабель ведите к пульту.|A tower twelve blocks tall that thickens the atmosphere. Place the console, the hologram shows the layers, and a sneak-click places blocks from your inventory. It runs on methane from the Sabatier reactor and 300 FE per tick. One cell gives one percent of the atmosphere, and you can build as many towers as you like. Run the cable to the console.|Вежа заввишки дванадцять блоків, згущує атмосферу. Поставте пульт, голограма покаже яруси, а клацання крадькома розставить блоки з інвентаря. Працює на метані з реактора Сабатьє та струмі: 300 FE за тік. Один балон дає відсоток атмосфери, веж може бути скільки завгодно. Кабель ведіть до пульта.
pocketsun.guide.20.title|Орбитальные зеркала|Orbital Mirrors|Орбітальні дзеркала
pocketsun.guide.20.text|Станция запускает зеркала, до двенадцати, и держит их наведёнными: без тока они отворачиваются. Чем больше зеркал, тем быстрее теплеет, ночью их видно в небе. Тепло и газ нужны вместе. На 15%% тает лёд, на 35%% вода заполняет каньоны, на 60%% идёт дождь и появляются реки, на 78%% растут деревья, на 95%% можно снять шлем.|The station launches up to twelve mirrors and keeps them aimed: without power they turn away. More mirrors warm the planet faster, and you can see them in the night sky. Heat and gas are needed together. At 15%% the ice melts, at 35%% water fills the canyons, at 60%% it rains and rivers run, at 78%% trees grow, at 95%% you can take off your helmet.|Станція запускає дзеркала, до дванадцяти, і тримає їх наведеними: без струму вони відвертаються. Що більше дзеркал, то швидше теплішає, вночі їх видно в небі. Тепло й газ потрібні разом. На 15%% тане лід, на 35%% вода заповнює каньйони, на 60%% іде дощ і з'являються річки, на 78%% ростуть дерева, на 95%% можна зняти шолом.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang10", len(T))
