"""Тексты 9.0.0: летучие острова, восьмой уровень, пояс Койпера, реликвии и последняя ракета. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.clathrate_ice|Клатратный лёд|Clathrate Ice|Клатратний лід
block.pocketsun.wind_ice|Лёд Нептуна|Windswept Ice|Лід Нептуна
block.pocketsun.storm_crystal|Грозовой кристалл|Storm Crystal|Грозовий кристал
block.pocketsun.pluto_ice|Лёд Плутона|Pluto Ice|Лід Плутона
block.pocketsun.pluto_tholin|Толин Плутона|Pluto Tholin|Толін Плутона
block.pocketsun.nitrogen_ice|Азотный лёд|Nitrogen Ice|Азотний лід
block.pocketsun.blade_ice|Лезвийный лёд|Bladed Ice|Лезовий лід
block.pocketsun.charon_ice|Лёд Харона|Charon Ice|Лід Харона
block.pocketsun.charon_dust|Пыль Харона|Charon Dust|Пил Харона
block.pocketsun.mordor_tholin|Толин Мордора|Mordor Tholin|Толін Мордору
block.pocketsun.haumea_ice|Лёд Хаумеа|Haumea Ice|Лід Гаумеа
block.pocketsun.haumea_frost|Иней Хаумеа|Haumea Frost|Іній Гаумеа
block.pocketsun.haumea_red|Красный иней Хаумеа|Haumea Red Frost|Червоний іній Гаумеа
block.pocketsun.haumea_crystal|Кристалл Хаумеа|Haumea Crystal|Кристал Гаумеа
block.pocketsun.makemake_ice|Лёд Макемаке|Makemake Ice|Лід Макемаке
block.pocketsun.methane_pebbles|Метановая галька|Methane Pebbles|Метанова галька
block.pocketsun.makemake_tar|Смола Макемаке|Makemake Tar|Смола Макемаке
block.pocketsun.eris_ice|Лёд Эриды|Eris Ice|Лід Ериди
block.pocketsun.eris_snow|Снег Эриды|Eris Snow|Сніг Ериди
block.pocketsun.eris_deep_ice|Глубинный лёд Эриды|Eris Deep Ice|Глибинний лід Ериди
block.pocketsun.plutonium_ore|Плутониевая руда|Plutonium Ore|Плутонієва руда
block.pocketsun.cesium_ore|Цезиевая руда|Caesium Ore|Цезієва руда
block.pocketsun.lutetium_ore|Лютециевая руда|Lutetium Ore|Лютецієва руда
block.pocketsun.selenium_ore|Селеновая руда|Selenium Ore|Селенова руда
block.pocketsun.holmium_ore|Гольмиевая руда|Holmium Ore|Гольмієва руда
block.pocketsun.relic_drill|Реликтовый бур|Relic Drill|Реліктовий бур
block.pocketsun.abyssal_panel|Панель из глубинного сплава|Abyssal Panel|Панель із глибинного сплаву
block.pocketsun.dawn_block|Блок рассветной стали|Block of Dawnsteel|Блок світанкової сталі
block.pocketsun.dawn_panel|Панель из рассветной стали|Dawnsteel Panel|Панель зі світанкової сталі
block.pocketsun.dawn_plating|Обшивка из рассветной стали|Dawnsteel Plating|Обшивка зі світанкової сталі
block.pocketsun.dawn_plating_stairs|Ступени из рассветной стали|Dawnsteel Stairs|Сходи зі світанкової сталі
block.pocketsun.dawn_plating_slab|Плита из рассветной стали|Dawnsteel Slab|Плита зі світанкової сталі
block.pocketsun.dawn_plating_wall|Ограда из рассветной стали|Dawnsteel Wall|Огорожа зі світанкової сталі
item.pocketsun.antimatter_rod|Аннигиляционный стержень|Antimatter Rod|Анігіляційний стрижень
item.pocketsun.antimatter_rod.tip|Топливо восьмого уровня: одного хватает на полный бак. Варит коллайдер.|Tier 8 fuel: one fills the whole tank. Made in a collider.|Паливо восьмого рівня: одного вистачає на повний бак. Варить колайдер.
item.pocketsun.raw_plutonium|Сырой плутоний|Raw Plutonium|Сирий плутоній
item.pocketsun.raw_cesium|Сырой цезий|Raw Caesium|Сирий цезій
item.pocketsun.raw_lutetium|Сырой лютеций|Raw Lutetium|Сирий лютецій
item.pocketsun.raw_selenium|Сырой селен|Raw Selenium|Сирий селен
item.pocketsun.raw_holmium|Сырой гольмий|Raw Holmium|Сирий гольмій
item.pocketsun.plutonium_ingot|Слиток плутония|Plutonium Ingot|Злиток плутонію
item.pocketsun.cesium_ingot|Слиток цезия|Caesium Ingot|Злиток цезію
item.pocketsun.lutetium_ingot|Слиток лютеция|Lutetium Ingot|Злиток лютецію
item.pocketsun.selenium_ingot|Слиток селена|Selenium Ingot|Злиток селену
item.pocketsun.holmium_ingot|Слиток гольмия|Holmium Ingot|Злиток гольмію
item.pocketsun.abyssal_plate|Пластина глубинного сплава|Abyssal Plate|Пластина глибинного сплаву
item.pocketsun.dawnsteel_ingot|Слиток рассветной стали|Dawnsteel Ingot|Злиток світанкової сталі
item.pocketsun.dawnsteel_plate|Пластина рассветной стали|Dawnsteel Plate|Пластина світанкової сталі
item.pocketsun.pluto_sample|Керн Плутона|Pluto Core Sample|Керн Плутона
item.pocketsun.pluto_sample.tip|Реликтовый бур на равнине Спутника|Relic drill on Sputnik Planitia|Реліктовий бур на рівнині Супутника
item.pocketsun.charon_sample|Керн Харона|Charon Core Sample|Керн Харона
item.pocketsun.charon_sample.tip|Реликтовый бур на красной шапке Мордор|Relic drill on the red cap of Mordor|Реліктовий бур на червоній шапці Мордор
item.pocketsun.haumea_sample|Керн Хаумеа|Haumea Core Sample|Керн Гаумеа
item.pocketsun.haumea_sample.tip|Реликтовый бур на Хаумеа, пока светит Солнце|Relic drill on Haumea while the Sun is up|Реліктовий бур на Гаумеа, поки світить Сонце
item.pocketsun.makemake_sample|Керн Макемаке|Makemake Core Sample|Керн Макемаке
item.pocketsun.makemake_sample.tip|Реликтовый бур на Макемаке, вдали от работающих генераторов|Relic drill on Makemake, away from running generators|Реліктовий бур на Макемаке, подалі від працюючих генераторів
item.pocketsun.eris_sample|Керн Эриды|Eris Core Sample|Керн Ериди
item.pocketsun.eris_sample.tip|Реликтовый бур на Эриде, быстрее всего под падающим воздухом|Relic drill on Eris, fastest while the air is falling|Реліктовий бур на Ериді, найшвидше під повітрям, що падає
item.pocketsun.pluto_heart|Сердце Плутона|Heart of Pluto|Серце Плутона
item.pocketsun.pluto_heart.tip|Тёплый плутоний в азотном льду. Нужен девятой ракете.|Warm plutonium in nitrogen ice. The tier 9 rocket needs it.|Теплий плутоній в азотному льоду. Потрібен дев'ятій ракеті.
item.pocketsun.charon_key|Ключ Харона|Charon's Key|Ключ Харона
item.pocketsun.charon_key.tip|Атомные часы из цезия: не собьются и за миллиард лет. Нужен девятой ракете.|A caesium clock that will not drift in a billion years. The tier 9 rocket needs it.|Цезієвий годинник: не зіб'ється й за мільярд років. Потрібен дев'ятій ракеті.
item.pocketsun.haumea_flywheel|Маховик Хаумеа|Haumea Flywheel|Маховик Гаумеа
item.pocketsun.haumea_flywheel.tip|Крутится с тех пор, как его сняли с пресса. Нужен девятой ракете.|It has been spinning since the day it was made. The tier 9 rocket needs it.|Крутиться відтоді, як його зняли з преса. Потрібен дев'ятій ракеті.
item.pocketsun.makemake_lens|Линза Макемаке|Makemake Lens|Лінза Макемаке
item.pocketsun.makemake_lens.tip|Селен видит свет, которого почти нет. Идёт в обтекатель девятой ракеты.|Selenium sees light that is barely there. Goes into the tier 9 nose cone.|Селен бачить світло, якого майже немає. Іде в обтічник дев'ятої ракети.
item.pocketsun.eris_apple|Яблоко Эриды|Apple of Eris|Яблуко Ериди
item.pocketsun.eris_apple.tip|Из-за такого однажды началась война. Нужно девятой ракете.|One like this once started a war. The tier 9 rocket needs it.|Через таке колись почалася війна. Потрібне дев'ятій ракеті.
item.pocketsun.abyssal_fin|Глубинный стабилизатор|Abyssal Fin|Глибинний стабілізатор
item.pocketsun.abyssal_nose_cone|Глубинный обтекатель|Abyssal Nose Cone|Глибинний обтічник
item.pocketsun.nitrogen_filter|Азотный фильтр|Nitrogen Filter|Азотний фільтр
item.pocketsun.antimatter_engine|Двигатель на антиматерии|Antimatter Engine|Двигун на антиматерії
item.pocketsun.containment_tank|Магнитная ловушка|Containment Tank|Магнітна пастка
item.pocketsun.pluto_navigation_core|Навигационное ядро Плутона|Pluto Navigation Core|Навігаційне ядро Плутона
item.pocketsun.dawn_fin|Рассветный стабилизатор|Dawnsteel Fin|Світанковий стабілізатор
item.pocketsun.dawn_nose_cone|Рассветный обтекатель|Dawnsteel Nose Cone|Світанковий обтічник
item.pocketsun.dawn_filter|Цезиевый фильтр|Caesium Filter|Цезієвий фільтр
item.pocketsun.dawn_engine|Рассветный двигатель|Dawn Engine|Світанковий двигун
item.pocketsun.earth_navigation_core|Навигационное ядро Земли|Earth Navigation Core|Навігаційне ядро Землі
item.pocketsun.abyssal_upgrade|Набор глубинного улучшения|Abyssal Upgrade Kit|Набір глибинного поліпшення
item.pocketsun.abyssal_upgrade.tip|Улучшает небесный инструмент на кузнечном столе|Upgrades a Caelian tool at a smithing table|Поліпшує небесний інструмент на ковальському столі
item.pocketsun.abyssal_pickaxe|Глубинная кирка|Abyssal Pickaxe|Глибинна кирка
item.pocketsun.abyssal_pickaxe.tip|Выбирает жилу до 96 блоков и плавит руду. Крадётесь: один сырой блок.|Takes a vein of up to 96 blocks and smelts it. Sneak for one raw block.|Вибирає жилу до 96 блоків і плавить руду. Крадетеся: один сирий блок.
item.pocketsun.abyssal_axe|Глубинный топор|Abyssal Axe|Глибинна сокира
item.pocketsun.abyssal_shovel|Глубинная лопата|Abyssal Shovel|Глибинна лопата
item.pocketsun.abyssal_sword|Глубинный клинок|Abyssal Blade|Глибинний клинок
item.pocketsun.abyssal_sword.tip|Поджигает того, кого ударил|Sets its target on fire|Підпалює того, кого вдарив
item.pocketsun.abyssal_suit_helmet|Глубинный шлем|Abyssal Helmet|Глибинний шолом
item.pocketsun.abyssal_suit_chestplate|Глубинный скафандр|Abyssal Suit|Глибинний скафандр
item.pocketsun.abyssal_suit_leggings|Глубинные штаны|Abyssal Leggings|Глибинні штани
item.pocketsun.abyssal_suit_boots|Глубинные ботинки|Abyssal Boots|Глибинні черевики
item.pocketsun.amplifier_8|Усилитель VIII: Нептун|Amplifier VIII: Neptune|Підсилювач VIII: Нептун
pocketsun.suit7.air|Воздуха на 105 минут|105 minutes of air|Повітря на 105 хвилин
pocketsun.suit7.shield|Седьмой уровень: рассчитан на пояс Койпера|Tier 7: built for the Kuiper belt|Сьомий рівень: розрахований на пояс Койпера
pocketsun.relic.1|Бурит, −%s FE/t|Drilling, −%s FE/t|Бурить, −%s FE/t
pocketsun.relic.2|Реликтовый лёд есть только на карликах|Relic ice is only found on dwarf planets|Реліктовий лід є лише на карликах
pocketsun.relic.3|Поставьте на азотную равнину|Place it on the nitrogen plain|Поставте на азотну рівнину
pocketsun.relic.4|Поставьте на красную шапку|Place it on the red cap|Поставте на червону шапку
pocketsun.relic.5|Ночь. Ждём восхода.|Night. Waiting for sunrise.|Ніч. Чекаємо сходу.
pocketsun.relic.6|Рядом греется генератор|A generator nearby is warm|Поруч гріється генератор
pocketsun.relic.7|Без снегопада медленно, −%s FE/t|Slow without airfall, −%s FE/t|Без снігопаду повільно, −%s FE/t
biome.pocketsun.pluto_highlands|Нагорья Плутона|Highlands of Pluto|Нагір'я Плутона
biome.pocketsun.pluto_sputnik|Равнина Спутника|Sputnik Planitia|Рівнина Супутника
biome.pocketsun.pluto_blades|Земля Тартара|Tartarus Dorsa|Земля Тартара
biome.pocketsun.charon_plains|Равнина Вулкана|Vulcan Planitia|Рівнина Вулкана
biome.pocketsun.charon_serenity|Каньон Серенити|Serenity Chasma|Каньйон Сереніті
biome.pocketsun.charon_mordor|Пятно Мордор|Mordor Macula|Пляма Мордор
biome.pocketsun.haumea_plains|Ледяные валы Хаумеа|Ice Swells of Haumea|Крижані вали Гаумеа
biome.pocketsun.haumea_spot|Красное пятно Хаумеа|Red Spot of Haumea|Червона пляма Гаумеа
biome.pocketsun.haumea_shards|Поле осколков|Shard Field|Поле уламків
biome.pocketsun.makemake_plains|Галечные равнины|Pebble Plains|Галькові рівнини
biome.pocketsun.makemake_tholin|Ржавые низины|Rusty Lowlands|Іржаві низини
biome.pocketsun.makemake_warm|Тёплое пятно|Warm Spot|Тепла пляма
biome.pocketsun.eris_plains|Поля упавшего воздуха|Fields of Fallen Air|Поля впалого повітря
biome.pocketsun.eris_ridges|Старые хребты Эриды|Old Ridges of Eris|Старі хребти Ериди
biome.pocketsun.eris_rift|Трещина Раздора|Rift of Discord|Тріщина Розбрату
pocketsun.body.pluto|Плутон|Pluto|Плутон
pocketsun.body.pluto.about|Азотный ледник в форме сердца и голубая дымка. Плутоний.|A heart-shaped nitrogen glacier under blue haze. Plutonium.|Азотний льодовик у формі серця й блакитний серпанок. Плутоній.
pocketsun.body.charon|Харон|Charon|Харон
pocketsun.body.charon.about|Плутон висит над ним и никогда не заходит. Цезий.|Pluto hangs above it and never sets. Caesium.|Плутон висить над ним і ніколи не заходить. Цезій.
pocketsun.body.haumea|Хаумеа|Haumea|Гаумеа
pocketsun.body.haumea.about|Планета-яйцо с кольцом. Сутки длятся четыре минуты. Лютеций.|An egg-shaped world with a ring. A day lasts four minutes. Lutetium.|Планета-яйце з кільцем. Доба триває чотири хвилини. Лютецій.
pocketsun.body.makemake|Макемаке|Makemake|Макемаке
pocketsun.body.makemake.about|Метановая галька и чёрные тёплые пятна. Селен.|Methane pebbles and warm black spots. Selenium.|Метанова галька й чорні теплі плями. Селен.
pocketsun.body.eris|Эрида|Eris|Ерида
pocketsun.body.eris.about|Самый дальний мир. Воздух здесь падает снегом. Гольмий.|The farthest world. The air falls here as snow. Holmium.|Найдальший світ. Повітря тут падає снігом. Гольмій.
pocketsun.body.kuiper|Пояс Койпера|Kuiper Belt|Пояс Койпера
pocketsun.pluto.title|Плутон|Pluto|Плутон
pocketsun.pluto.title.sub|У него есть сердце|It has a heart|Він має серце
pocketsun.charon.title|Харон|Charon|Харон
pocketsun.charon.title.sub|Перевозчик ждёт|The ferryman is waiting|Перевізник чекає
pocketsun.haumea.title|Хаумеа|Haumea|Гаумеа
pocketsun.haumea.title.sub|Здесь всё куда-то летит|Everything here is racing somewhere|Тут усе кудись летить
pocketsun.makemake.title|Макемаке|Makemake|Макемаке
pocketsun.makemake.title.sub|Тихий и ржавый|Quiet and rusty|Тихий та іржавий
pocketsun.eris.title|Эрида|Eris|Ерида
pocketsun.eris.title.sub|Дальше только звёзды|Beyond this, only stars|Далі тільки зорі
pocketsun.flight.near.kuiper|Рядом с ракетой|Near the rocket|Поруч із ракетою
pocketsun.flight.pick9|Выберите любой мир от Марса до Эриды.|Pick any world from Mars to Eris.|Оберіть будь-який світ від Марса до Ериди.
pocketsun.flight.fill8|«+» берёт баллоны, еду и стержни. Аннигиляционный наполняет бак целиком.|"+" takes canisters, food and rods. An antimatter rod fills the tank.|«+» бере балони, їжу та стрижні. Анігіляційний наповнює бак повністю.
pocketsun.rocket.stage29|Корпус|Hull|Корпус
pocketsun.rocket.stage30|Жизнеобеспечение|Life support|Життєзабезпечення
pocketsun.rocket.stage31|Топливо|Fuel|Паливо
pocketsun.rocket.stage32|Навигация|Navigation|Навігація
pocketsun.rocket.stage33|Корпус|Hull|Корпус
pocketsun.rocket.stage34|Сердце|Heart|Серце
pocketsun.rocket.stage35|Двигатель|Engine|Двигун
pocketsun.rocket.stage36|Навигация|Navigation|Навігація
pocketsun.rocket.stage29.done|Корпус темнее неба за Нептуном|The hull is darker than the sky past Neptune|Корпус темніший за небо за Нептуном
pocketsun.rocket.stage30.done|Воздух замерзает и тает на ходу|The air freezes and thaws on the way|Повітря замерзає й тане на ходу
pocketsun.rocket.stage31.done|Антиматерия висит в ловушках и ничего не касается|Antimatter hangs in its traps, touching nothing|Антиматерія висить у пастках і нічого не торкається
pocketsun.rocket.stage32.done|Курс на пояс Койпера|Course for the Kuiper belt|Курс на пояс Койпера
pocketsun.rocket.stage33.done|Корпус светится, как утро|The hull glows like morning|Корпус світиться, як ранок
pocketsun.rocket.stage34.done|У ракеты бьётся сердце|The rocket has a beating heart|У ракети б'ється серце
pocketsun.rocket.stage35.done|Маховик раскручен и больше не остановится|The flywheel is spinning and will not stop|Маховик розкручено, і він більше не зупиниться
pocketsun.rocket.stage36.done|Курс на Землю|Course for Earth|Курс на Землю
pocketsun.table.rocket.eighth|Ракета уже летает. Глубинный сплав и антиматерия поднимут её до восьмого уровня.|The rocket already flies. Abyssal alloy and antimatter will raise it to tier 8.|Ракета вже літає. Глибинний сплав і антиматерія піднімуть її до восьмого рівня.
pocketsun.table.rocket.ninth|Последнее улучшение. Нужна рассветная сталь и по реликвии с каждого карлика.|The last upgrade. It takes dawnsteel and a relic from every dwarf planet.|Останнє поліпшення. Потрібна світанкова сталь і по реліквії з кожного карлика.
pocketsun.beyond8.1|Ракета восьмого уровня готова. Нептун уменьшается за кормой.|The tier 8 rocket is ready. Neptune shrinks astern.|Ракета восьмого рівня готова. Нептун меншає за кормою.
pocketsun.beyond8.2|Дальше живут карлики. У Плутона есть сердце, и оно ледяное.|Dwarfs live out here. Pluto has a heart, and it is made of ice.|Далі живуть карлики. Плутон має серце, і воно крижане.
pocketsun.beyond8.3|Их четверо: Плутон, Хаумеа, Макемаке, Эрида. У каждого своя реликвия.|There are four: Pluto, Haumea, Makemake, Eris. Each keeps a relic.|Їх четверо: Плутон, Гаумеа, Макемаке, Ерида. Кожен має свою реліквію.
pocketsun.beyond8.title|КУРС НА ПЛУТОН|COURSE FOR PLUTO|КУРС НА ПЛУТОН
pocketsun.beyond8.end|Наденьте глубинный скафандр|Put on the Abyssal suit|Одягніть глибинний скафандр
pocketsun.beyond9.1|Девятая ракета готова. Лучше построить уже нельзя.|The tier 9 rocket is ready. There is no building a better one.|Дев'ята ракета готова. Кращу збудувати вже неможливо.
pocketsun.beyond9.2|Вы были везде, где есть на что встать.|You have been everywhere there is ground to stand on.|Ви були всюди, де є на що стати.
pocketsun.beyond9.3|Кроме одного места. Оно ещё горит.|Except one place. It is still burning.|Крім одного місця. Воно ще горить.
pocketsun.beyond9.title|КУРС НА ЗЕМЛЮ|COURSE FOR EARTH|КУРС НА ЗЕМЛЮ
pocketsun.beyond9.end|Продолжение в последней главе|To be continued in the final chapter|Продовження в останній главі
pocketsun.pluto.wind|Азотный ветер|Nitrogen Wind|Азотний вітер
pocketsun.pluto.wind.sub|Через минуту понесёт позёмку. С ног не собьёт.|Drifting snow in one minute. It will not knock you down.|За хвилину понесе поземок. З ніг не зіб'є.
pocketsun.pluto.wind.over|Ветер стих|The wind has died down|Вітер ущух
pocketsun.eris.fall|Воздух падает|The Air Is Falling|Повітря падає
pocketsun.eris.fall.sub|Через минуту. Реликтовый бур заработает впятеро быстрее.|In one minute. The relic drill will work five times faster.|За хвилину. Реліктовий бур запрацює вп'ятеро швидше.
pocketsun.eris.fall.over|Воздух лёг снегом и затих|The air has settled as snow|Повітря лягло снігом і затихло
pocketsun.guide.group.kuiper|Пояс Койпера|Kuiper Belt|Пояс Койпера
pocketsun.journal.tab.kuiper|Пояс Койпера|Kuiper Belt|Пояс Койпера""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
for l in """aerostat|Аэростат;The Aerostat;Аеростат|Станция первой экспедиции. Баллон наверху ещё держит часть острова.|A station of the first expedition. The balloon above still holds part of the isle.|Станція першої експедиції. Балон угорі ще тримає частину острова.
pluto_highlands||Бурые нагорья в красных пятнах. По вечерам над ними синеет дымка.|Brown highlands blotched with red. In the evening a blue haze stands over them.|Бурі нагір'я в червоних плямах. Увечері над ними синіє серпанок.
pluto_sputnik||Лёд здесь медленно кипит: ячейки поднимаются посередине и тонут по краям.|The ice here slowly boils: cells rise in the middle and sink at the edges.|Лід тут повільно кипить: комірки піднімаються посередині й тонуть по краях.
pluto_blades||Метановые лезвия выше небоскрёба. Солнце точит их миллионы лет.|Methane blades taller than a skyscraper. The Sun has been sharpening them for millions of years.|Метанові леза вищі за хмарочос. Сонце гострить їх мільйони років.
charon_plains||Когда-то здесь разлился аммиачный лёд и застыл жилами.|Ammonia ice once spilled here and froze in ropes.|Колись тут розлився аміачний лід і застиг жилами.
charon_serenity||Океан внутри Харона замёрз, и кора лопнула вдоль экватора.|The ocean inside Charon froze, and the crust burst along the equator.|Океан усередині Харона замерз, і кора луснула вздовж екватора.
charon_mordor||Эта краснота прилетела с Плутона: Харон ловит его воздух.|This red came from Pluto: Charon catches its air.|Ця червінь прилетіла з Плутона: Харон ловить його повітря.
haumea_plains||Планета крутится так быстро, что вытянулась в яйцо.|The planet spins so fast it has stretched into an egg.|Планета крутиться так швидко, що витяглася в яйце.
haumea_spot||Единственное тёмное место на белом мире.|The only dark place on a white world.|Єдине темне місце на білому світі.
haumea_shards||Обломки старого удара. Лёд здесь чистый, как стекло.|Debris of an old impact. The ice is clear as glass.|Уламки давнього удару. Лід тут чистий, як скло.
makemake_plains||Метан слежался зёрнами с горошину и хрустит под ногами.|Methane has caked into grains the size of peas and crunches underfoot.|Метан злежався зернами з горошину й хрустить під ногами.
makemake_tholin||Свет превращает метан в ржавчину, но очень не спеша.|Light turns methane to rust, in no hurry at all.|Світло перетворює метан на іржу, але дуже неквапно.
makemake_warm||Здесь из глубины до сих пор сочится тепло.|Warmth still seeps up from the deep here.|Тут із глибини досі сочиться тепло.
eris_plains||Это не снег, а замёрзший воздух. Через двести лет он снова станет воздухом.|This is not snow but frozen air. In two hundred years it will be air again.|Це не сніг, а замерзле повітря. За двісті років воно знову стане повітрям.
eris_ridges||Хребты старше Плутона торчат из-под белого.|Ridges older than Pluto stick out of the white.|Хребти, старші за Плутон, стирчать з-під білого.
eris_rift||Из-за Эриды Плутон перестал быть планетой. Она не жалеет.|Eris is why Pluto stopped being a planet. She is not sorry.|Через Ериду Плутон перестав бути планетою. Вона не шкодує.
nitrogen_wind|Азотный ветер;Nitrogen Wind;Азотний вітер|Ледник испаряется на солнце, и воздух бежит от него прочь.|The glacier evaporates in the sun, and the air runs away from it.|Льодовик випаровується на сонці, і повітря тікає від нього.
air_fall|Падение воздуха;Airfall;Падіння повітря|Эрида уходит от Солнца, и её небо ложится на землю.|Eris is leaving the Sun, and her sky is settling on the ground.|Ерида йде від Сонця, і її небо лягає на землю.""".split("\n"):
    k, nm, *v = l.split("|"); assert len(v) == 3, l; T["pocketsun.journal."+k] = nm.split(";") if nm else T["biome.pocketsun."+k]; T[f"pocketsun.journal.{k}.text"] = v
for l in """aerostat|Последний остров|The Last Isle|Останній острів|Дойдите по летучим островам до заброшенной станции|Cross the floating isles to the abandoned station|Дійдіть летючими островами до покинутої станції
abyssal|Глубже некуда|No Deeper|Глибше нікуди|Раскатайте пластину глубинного сплава|Press an abyssal plate|Розкатайте пластину глибинного сплаву
abyssal_tools|Темнее ночи|Darker Than Night|Темніше за ніч|Улучшите кирку до глубинной|Upgrade a pickaxe to Abyssal|Поліпште кирку до глибинної
suit7|Водолаз|The Diver|Водолаз|Соберите полный глубинный скафандр|Assemble a full Abyssal suit|Зберіть повний глибинний скафандр
rocket8|За последнюю планету|Past the Last Planet|За останню планету|Соберите ракету восьмого уровня|Build the tier 8 rocket|Зберіть ракету восьмого рівня
pluto|Девять лет пути|Nine Years Away|Дев'ять років дороги|Сядьте на Плутоне|Land on Pluto|Сядьте на Плутоні
pluto_heart_walk|По сердцу|Across the Heart|По серцю|Выйдите на равнину Спутника|Walk out onto Sputnik Planitia|Вийдіть на рівнину Супутника
wright_mons|Ледяной вулкан|Ice Volcano|Крижаний вулкан|Поднимитесь к жерлу горы Райт|Climb to the pit of Wright Mons|Підніміться до жерла гори Райт
nitrogen_wind|Лёгкий бриз|A Light Breeze|Легкий бриз|Попадите под азотный ветер|Get caught in nitrogen wind|Потрапте під азотний вітер
charon|Перевозчик|The Ferryman|Перевізник|Сядьте на Хароне|Land on Charon|Сядьте на Хароні
serenity|Безмятежность|Serenity|Безтурботність|Спуститесь на дно каньона Серенити|Go down to the floor of Serenity Chasma|Спустіться на дно каньйону Сереніті
haumea|Четыре минуты до завтра|Four Minutes to Tomorrow|Чотири хвилини до завтра|Сядьте на Хаумеа|Land on Haumea|Сядьте на Гаумеа
shard_field|Стеклянный лес|Glass Forest|Скляний ліс|Войдите в поле осколков|Enter the shard field|Увійдіть у поле уламків
makemake|Пасхальный кролик|Easter Bunny|Великодній кролик|Сядьте на Макемаке|Land on Makemake|Сядьте на Макемаке
eris|Край|The Edge|Край|Сядьте на Эриде|Land on Eris|Сядьте на Ериді
air_fall|Небо под ногами|Sky Underfoot|Небо під ногами|Застаньте, как падает воздух Эриды|Watch the air of Eris fall|Застаньте, як падає повітря Ериди
discord|Яблоко раздора|Apple of Discord|Яблуко розбрату|Спуститесь в трещину Раздора|Go down into the Rift of Discord|Спустіться в тріщину Розбрату
pluto_heart|Тёплое сердце|A Warm Heart|Тепле серце|Соберите Сердце Плутона|Make the Heart of Pluto|Зберіть Серце Плутона
charon_key|Плата за проезд|The Fare|Плата за проїзд|Соберите Ключ Харона|Make Charon's Key|Зберіть Ключ Харона
haumea_flywheel|Вечный двигатель|Perpetual Motion|Вічний двигун|Соберите Маховик Хаумеа|Make the Haumea Flywheel|Зберіть Маховик Гаумеа
makemake_lens|Видеть в темноте|Seeing in the Dark|Бачити в темряві|Соберите Линзу Макемаке|Make the Makemake Lens|Зберіть Лінзу Макемаке
eris_apple|Прекраснейшей|To the Fairest|Найпрекраснішій|Соберите Яблоко Эриды|Make the Apple of Eris|Зберіть Яблуко Ериди
dawnsteel|Цвет рассвета|The Colour of Dawn|Колір світанку|Сварите рассветную сталь|Smelt dawnsteel|Зваріть світанкову сталь
rocket9|Пора домой|Time to Go Home|Час додому|Соберите ракету девятого, последнего уровня|Build the tier 9 rocket, the last one|Зберіть ракету дев'ятого, останнього рівня
whole_system|Вся система|The Whole System|Уся система|Побывайте во всех 28 мирах и коснитесь сердца системы|Visit all 28 worlds and touch the Heart of the System|Побувайте в усіх 28 світах і торкніться серця системи""".split("\n"):
    k, a, b, c, d, e, f = l.split("|"); T[f"advancement.pocketsun.{k}"] = [a, b, c]; T[f"advancement.pocketsun.{k}.desc"] = [d, e, f]
G = """#69|Усилители|Amplifiers|Підсилювачі
На каждой планете собирают усилитель следующего уровня: ×2, ×3, ×4, ×5, ×6, ×8, ×10 и ×13 после Нептуна.|Each planet lets you build the next amplifier: ×2, ×3, ×4, ×5, ×6, ×8, ×10 and ×13 after Neptune.|На кожній планеті збирають підсилювач наступного рівня: ×2, ×3, ×4, ×5, ×6, ×8, ×10 і ×13 після Нептуна.
В генераторе он умножает ток. В станке ускоряет работу, но и энергии уходит во столько же раз больше.|In a generator it multiplies the power. In a machine it speeds the work up, and draws as many times more energy.|У генераторі він множить струм. У верстаті пришвидшує роботу, але й енергії йде в стільки ж разів більше.
ПКМ по станку вставляет. Крадучись с пустой рукой вынимает. Новый усилитель собирают из прежнего.|Right-click a machine to fit it, sneak with an empty hand to take it out. Each new amplifier is built from the last one.|ПКМ по верстату вставляє. Крадькома з порожньою рукою виймає. Новий підсилювач збирають із попереднього.
#81|Сердце системы|Heart of the System|Серце системи
Соберите сердце системы: в нём по частице каждой планеты и голос Земли, запись с марсохода.|Build the Heart of the System: a piece of every planet and the voice of Earth, a record from a rover.|Зберіть серце системи: у ньому по частинці кожної планети й голос Землі, запис із марсохода.
Оно считает открытые миры. Когда их станет 28 из 28, сердце забьётся.|It counts the worlds you have reached. At 28 of 28 the heart begins to beat.|Воно рахує відкриті світи. Коли їх стане 28 із 28, серце заб'ється.
#82|Летучие острова|Floating isles|Летючі острови
От причала на восток уходит старый мост. По нему и дальше по островам можно дойти до станции первой экспедиции.|An old bridge runs east from the dock. Follow it and the isles beyond to a station of the first expedition.|Від причалу на схід веде старий міст. Ним і далі островами можна дійти до станції першої експедиції.
Настил местами сорван: берите ранец. Падать здесь некуда.|Parts of the deck are gone, so bring a jetpack. There is no bottom to land on.|Настил місцями зірвано: беріть ранець. Падати тут нікуди.
На островах растут грозовые кристаллы. Взрослый даёт один-два алмаза, а в непогоду они растут в семь раз быстрее.|Storm crystals grow on the isles. A full-grown one gives one or two diamonds, and in bad weather they grow seven times faster.|На островах ростуть грозові кристали. Дорослий дає один-два алмази, а в негоду вони ростуть усемеро швидше.
#83|Восьмой уровень|Tier 8|Восьмий рівень
Корпус из глубинного сплава, жилы из нептуния. Глубинная кирка выбирает жилу до 96 блоков.|The hull is abyssal alloy with veins of neptunium. The Abyssal pickaxe takes veins of up to 96 blocks.|Корпус із глибинного сплаву, жили з нептунію. Глибинна кирка вибирає жилу до 96 блоків.
Аннигиляционный стержень: сверхионный стержень, ловушка с антиматерией и грозовой алмаз в коллайдере. Ракете нужно шесть.|Antimatter rod: a superionic rod, an antimatter trap and a storm diamond in the collider. The rocket needs six.|Анігіляційний стрижень: надіонний стрижень, пастка з антиматерією та грозовий алмаз у колайдері. Ракеті потрібно шість.
Восьмая ракета летит сразу к любому карлику, даже с Марса.|The tier 8 rocket flies straight to any dwarf planet, even from Mars.|Восьма ракета летить одразу до будь-якого карлика, навіть із Марса.
#84|Глубинный скафандр|Abyssal suit|Глибинний скафандр
Собирается поверх скафандра Кроноса. Воздуха на 105 минут.|Built on top of the Kronian suit. It holds 105 minutes of air.|Збирається поверх скафандра Кроноса. Повітря на 105 хвилин.
За Нептуном космические лучи злее. В старом скафандре защита сгорает вчетверо быстрее.|Cosmic rays are fiercer past Neptune. An older suit loses its shielding four times faster.|За Нептуном космічні промені лютіші. У старому скафандрі захист згоряє вчетверо швидше.
#85|Реликтовый бур|Relic drill|Реліктовий бур
Достаёт керн карлика за минуту и берёт 1600 FE за тик. Усилители на него действуют.|Raises a core sample in a minute and draws 1600 FE a tick. Amplifiers work on it.|Дістає керн карлика за хвилину й бере 1600 FE за тік. Підсилювачі на нього діють.
У каждого карлика своё условие, оно написано в окне бура. Генератор берите с собой: солнца здесь почти нет.|Each dwarf sets its own condition, shown in the drill window. Bring a generator: there is hardly any sunlight.|У кожного карлика своя умова, вона написана у вікні бура. Генератор беріть із собою: сонця тут майже немає.
Четыре керна, четыре местных слитка и одна редкость в коллайдере дают реликвию.|Four samples, four local ingots and one rarity make a relic in the collider.|Чотири керни, чотири місцеві злитки й одна рідкість у колайдері дають реліквію.
#86|Плутон|Pluto|Плутон
Бур работает только на равнине Спутника, это светлый азотный лёд к западу от посадки.|The drill only works on Sputnik Planitia, the pale nitrogen ice west of the landing site.|Бур працює лише на рівнині Супутника, це світлий азотний лід на захід від посадки.
Сердце: четыре керна, четыре слитка плутония и два баллона жидкого азота.|The Heart: four samples, four plutonium ingots and two liquid nitrogen cells.|Серце: чотири керни, чотири злитки плутонію та два балони рідкого азоту.
Недалеко от площадки привал первой экспедиции и макет «Новых горизонтов».|Near the pad stands a camp of the first expedition and a model of New Horizons.|Недалеко від майданчика привал першої експедиції й макет «Нових горизонтів».
#87|Харон|Charon|Харон
Бур ставят на красную шапку Мордор. Ближайшее красное пятно к юго-востоку от посадки.|Set the drill on the red cap of Mordor. The nearest red patch lies southeast of the landing site.|Бур ставлять на червону шапку Мордор. Найближча червона пляма на південний схід від посадки.
Ключ: четыре керна, четыре слитка цезия и два грозовых алмаза.|The Key: four samples, four caesium ingots and two storm diamonds.|Ключ: чотири керни, чотири злитки цезію та два грозові алмази.
#88|Хаумеа|Haumea|Гаумеа
Сутки длятся четыре минуты. Бур работает, пока Солнце над горизонтом.|A day lasts four minutes. The drill works while the Sun is up.|Доба триває чотири хвилини. Бур працює, поки Сонце над обрієм.
Маховик: четыре керна, четыре слитка лютеция и слиток каэлия.|The Flywheel: four samples, four lutetium ingots and a caelium ingot.|Маховик: чотири керни, чотири злитки лютецію та злиток каелію.
#89|Макемаке|Makemake|Макемаке
Керн тает от тепла: в десяти блоках от бура не должно быть работающих генераторов. Тяните кабель.|Heat melts the sample: keep running generators more than ten blocks from the drill. Run a cable.|Керн тане від тепла: за десять блоків від бура не має бути працюючих генераторів. Тягніть кабель.
Линза: четыре керна, четыре слитка селена и два грозовых алмаза.|The Lens: four samples, four selenium ingots and two storm diamonds.|Лінза: чотири керни, чотири злитки селену та два грозові алмази.
#90|Эрида|Eris|Ерида
Бур работает всегда, но пока падает воздух, он впятеро быстрее. О снегопаде предупреждают за минуту.|The drill always works, but it is five times faster while the air is falling. You get a minute's warning.|Бур працює завжди, але поки падає повітря, він уп'ятеро швидший. Про снігопад попереджають за хвилину.
Яблоко: четыре керна, четыре слитка гольмия и слиток нептуния.|The Apple: four samples, four holmium ingots and a neptunium ingot.|Яблуко: чотири керни, чотири злитки гольмію та злиток нептунію.
#91|Рассветная сталь|Dawnsteel|Світанкова сталь
Плазменная печь: лютеций с Хаумеа, гольмий с Эриды и два баллона водорода дают два слитка.|Plasma furnace: lutetium from Haumea, holmium from Eris and two hydrogen cells make two ingots.|Плазмова піч: лютецій із Гаумеа, гольмій з Ериди та два балони водню дають два злитки.
Пластины катает компрессор.|The compressor rolls the plates.|Пластини катає компресор.
#92|Девятая ракета|The tier 9 rocket|Дев'ята ракета
Последний уровень. В неё идут все пять реликвий: линза в обтекатель, сердце, маховик, ключ и яблоко прямо в ракету.|The last tier. It takes all five relics: the lens goes into the nose cone; the heart, flywheel, key and apple go straight into the rocket.|Останній рівень. У неї йдуть усі п'ять реліквій: лінза в обтічник, серце, маховик, ключ і яблуко просто в ракету.
Навигационному ядру нужна ещё одна запись с Земли.|The navigation core needs one more record from Earth.|Навігаційному ядру потрібен ще один запис із Землі.
Девятая ракета тратит почти вдвое меньше восьмой.|The tier 9 rocket spends almost half as much as tier 8.|Дев'ята ракета витрачає майже вдвічі менше за восьму.
#93|Что дальше|What comes next|Що далі
Вся система открыта, лучшая ракета построена. Осталась Земля.|The whole system is open and the best rocket is built. Only Earth is left.|Уся система відкрита, найкраща ракета збудована. Лишилася Земля.
Её ядро остыло, моря выкипели, а кора ещё тлеет. Последняя глава о том, как её вернуть.|Its core has cooled, the seas have boiled away and the crust still smoulders. The last chapter is about bringing it back.|Її ядро охололо, моря википіли, а кора ще тліє. Остання глава про те, як її повернути.""".split("\n")
pages = {}
for l in G:
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()})
    json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang26", len(T))
