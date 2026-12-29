"""Тексты 7.0.0: Сатурн, Титан, Рея и Япет, кольца, «Вояджер», шестой уровень. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.titan_ice|Порода Титана|Titan Rock|Порода Титана
block.pocketsun.tholin_sand|Толиновый песок|Tholin Sand|Толіновий пісок
block.pocketsun.tholin_crust|Толиновая корка|Tholin Crust|Толінова кірка
block.pocketsun.titan_mud|Ил Титана|Titan Silt|Мул Титана
block.pocketsun.rhea_ice|Лёд Реи|Rhea Ice|Лід Реї
block.pocketsun.rhea_frost|Иней Реи|Rhea Frost|Іній Реї
block.pocketsun.iapetus_ice|Лёд Япета|Iapetus Ice|Лід Япета
block.pocketsun.iapetus_frost|Иней Япета|Iapetus Frost|Іній Япета
block.pocketsun.iapetus_dust|Чёрная пыль Япета|Iapetus Black Dust|Чорний пил Япета
block.pocketsun.tantalum_ore|Танталовая руда|Tantalum Ore|Танталова руда
block.pocketsun.hafnium_ore|Гафниевая руда|Hafnium Ore|Гафнієва руда
block.pocketsun.ruthenium_ore|Рутениевая руда|Ruthenium Ore|Рутенієва руда
block.pocketsun.liquid_methane|Жидкий метан|Liquid Methane|Рідкий метан
block.pocketsun.lumen_moss|Светящийся мох|Lumen Moss|Сяйний мох
block.pocketsun.reef_coral|Розовый риф|Rose Reef|Рожевий риф
block.pocketsun.golden_reef_coral|Золотой риф|Golden Reef|Золотий риф
block.pocketsun.amber_light|Янтарный светоч|Amber Light|Бурштиновий світоч
block.pocketsun.lantern_cap|Шляпка гриба-фонаря|Lantern Cap|Шапинка гриба-ліхтаря
block.pocketsun.lantern_stem|Ножка гриба-фонаря|Lantern Stem|Ніжка гриба-ліхтаря
block.pocketsun.glow_frond|Светлый папоротник|Glow Frond|Світла папороть
block.pocketsun.amber_bulb|Янтарная луковица|Amber Bulb|Бурштинова цибулина
block.pocketsun.star_lily|Звёздная лилия|Star Lily|Зоряна лілія
block.pocketsun.lumen_vine|Светящаяся нить|Lumen Vine|Сяйна нитка
block.pocketsun.reef_grass|Рифовая трава|Reef Grass|Рифова трава
block.pocketsun.reef_fan|Рифовый веер|Reef Fan|Рифове віяло
block.pocketsun.helium_condenser|Конденсатор гелия|Helium Condenser|Конденсатор гелію
block.pocketsun.methane_pump|Метановый насос|Methane Pump|Метановий насос
block.pocketsun.ring_harvester|Причал сборщика колец|Ring Harvester Dock|Причал збирача кілець
block.pocketsun.ring_kiln|Печь керамики|Ring Kiln|Піч кераміки
block.pocketsun.quantum_cascade|Квантовый каскад|Quantum Cascade|Квантовий каскад
block.pocketsun.kronium_block|Блок крония|Block of Kronium|Блок кронію
block.pocketsun.ring_ceramic_block|Блок кольцевой керамики|Block of Ring Ceramic|Блок кільцевої кераміки
block.pocketsun.kronian_plating|Обшивка из кольцевой стали|Ringsteel Plating|Обшивка з кільцевої сталі
block.pocketsun.kronian_plating_stairs|Ступени из кольцевой стали|Ringsteel Stairs|Сходи з кільцевої сталі
block.pocketsun.kronian_plating_slab|Плита из кольцевой стали|Ringsteel Slab|Плита з кільцевої сталі
block.pocketsun.kronian_plating_wall|Ограда из кольцевой стали|Ringsteel Wall|Огорожа з кільцевої сталі
block.pocketsun.kronian_panel|Панель Кроноса|Kronian Panel|Панель Кроноса
item.pocketsun.liquid_methane_bucket|Ведро жидкого метана|Bucket of Liquid Methane|Відро рідкого метану
item.pocketsun.saturn_gas|Баллон газа Сатурна|Saturn Gas Cylinder|Балон газу Сатурна
item.pocketsun.saturn_gas.tip|Газозаборник на платформе Сатурна. Разделитель выделит водород, дейтерий и гелий-3.|Gas scoop on the Saturn platform. A separator yields hydrogen, deuterium and helium-3.|Газозабірник на платформі Сатурна. Розділювач виділить водень, дейтерій і гелій-3.
item.pocketsun.deuterium_cell|Баллон дейтерия|Deuterium Cell|Балон дейтерію
item.pocketsun.deuterium_cell.tip|Тяжёлый водород. В реакторе даёт вдвое больше тока, чем обычный.|Heavy hydrogen. Gives a reactor twice the power of the ordinary kind.|Важкий водень. У реакторі дає вдвічі більше струму, ніж звичайний.
item.pocketsun.liquid_helium_cell|Баллон жидкого гелия|Liquid Helium Cell|Балон рідкого гелію
item.pocketsun.liquid_helium_cell.tip|Конденсатор на нижнем ярусе платформы Сатурна|Helium condenser on the lower deck of the Saturn platform|Конденсатор на нижньому ярусі платформи Сатурна
item.pocketsun.liquid_methane_cell|Баллон жидкого метана|Liquid Methane Cell|Балон рідкого метану
item.pocketsun.liquid_methane_cell.tip|Насос на озере Титана|A pump on a lake of Titan|Насос на озері Титана
item.pocketsun.ring_dust_a|Пыль кольца A|Ring A Dust|Пил кільця A
item.pocketsun.ring_dust_a.tip|Серый лёд с внешнего края|Grey ice from the outer edge|Сірий лід із зовнішнього краю
item.pocketsun.ring_dust_b|Пыль кольца B|Ring B Dust|Пил кільця B
item.pocketsun.ring_dust_b.tip|Самое яркое и плотное кольцо|The brightest and densest ring|Найяскравіше й найщільніше кільце
item.pocketsun.ring_dust_c|Пыль кольца C|Ring C Dust|Пил кільця C
item.pocketsun.ring_dust_c.tip|Прозрачная вуаль у самой планеты: пыли там мало|A clear veil close to the planet: dust is scarce there|Прозора вуаль біля самої планети: пилу там мало
item.pocketsun.kronium_fragment|Осколок крония|Kronium Fragment|Уламок кронію
item.pocketsun.kronium_fragment.tip|Лазерный бур на Сатурне, от трёх линз|Laser drill on Saturn, three lenses or more|Лазерний бур на Сатурні, від трьох лінз
item.pocketsun.deuterium_ice|Дейтериевый лёд|Deuterium Ice|Дейтерієвий лід
item.pocketsun.deuterium_ice.tip|Квантовый каскад: дейтерий, пыль кольца C, жидкий гелий|Quantum cascade: deuterium, ring C dust, liquid helium|Квантовий каскад: дейтерій, пил кільця C, рідкий гелій
item.pocketsun.helion_rod|Гелионовый стержень|Helion Rod|Геліоновий стрижень
item.pocketsun.helion_rod.tip|Топливо шестого уровня: термоядерный стержень, дейтериевый лёд и метан Титана|Tier 6 fuel: a fusion rod, deuterium ice and methane from Titan|Паливо шостого рівня: термоядерний стрижень, дейтерієвий лід і метан Титана
item.pocketsun.raw_saturnite|Рудный сатурнит|Raw Saturnite|Рудний сатурніт
item.pocketsun.raw_tantalum|Рудный тантал|Raw Tantalum|Рудний тантал
item.pocketsun.raw_hafnium|Рудный гафний|Raw Hafnium|Рудний гафній
item.pocketsun.raw_ruthenium|Рудный рутений|Raw Ruthenium|Рудний рутеній
item.pocketsun.saturnite_ingot|Слиток сатурнита|Saturnite Ingot|Злиток сатурніту
item.pocketsun.tantalum_ingot|Слиток тантала|Tantalum Ingot|Злиток танталу
item.pocketsun.hafnium_ingot|Слиток гафния|Hafnium Ingot|Злиток гафнію
item.pocketsun.ruthenium_ingot|Слиток рутения|Ruthenium Ingot|Злиток рутенію
item.pocketsun.ring_ceramic|Кольцевая керамика|Ring Ceramic|Кільцева кераміка
item.pocketsun.tanhaf_ingot|Слиток танталгафния|Tantalum-Hafnium Ingot|Злиток танталгафнію
item.pocketsun.ringsteel_ingot|Слиток кольцевой стали|Ringsteel Ingot|Злиток кільцевої сталі
item.pocketsun.ringsteel_plate|Пластина кольцевой стали|Ringsteel Plate|Пластина кільцевої сталі
item.pocketsun.kronium_ingot|Слиток крония|Kronium Ingot|Злиток кронію
subtitles.pocketsun.leviathan_song|Левиафан поёт|A leviathan sings|Левіафан співає
item.pocketsun.amber_resin|Янтарная смола|Amber Resin|Бурштинова смола
item.pocketsun.lumen_jelly|Светящееся желе|Lumen Jelly|Сяйне желе
item.pocketsun.raw_glimfish|Сырой мерцохвост|Raw Glimfish|Сирий мерехтохвіст
item.pocketsun.cooked_glimfish|Жареный мерцохвост|Cooked Glimfish|Смажений мерехтохвіст
item.pocketsun.kronian_fin|Кольцевой стабилизатор|Ringsteel Fin|Кільцевий стабілізатор
item.pocketsun.kronian_nose_cone|Кольцевой обтекатель|Ringsteel Nose Cone|Кільцевий обтічник
item.pocketsun.ruthenium_filter|Рутениевый фильтр|Ruthenium Filter|Рутенієвий фільтр
item.pocketsun.helion_engine|Гелионовый двигатель|Helion Engine|Геліоновий двигун
item.pocketsun.superfluid_tank|Сверхтекучий бак|Superfluid Tank|Надплинний бак
item.pocketsun.uranus_navigation_core|Навигационное ядро Урана|Uranus Navigation Core|Навігаційне ядро Урана
item.pocketsun.voyager_dish|Антенна «Вояджера»|Voyager Dish|Антена «Вояджера»
item.pocketsun.voyager_rtg|Изотопная батарея|Radioisotope Battery|Ізотопна батарея
item.pocketsun.golden_record|Золотая пластинка|Golden Record|Золота платівка
item.pocketsun.golden_record.tip|Голоса и музыка Земли для тех, кто её найдёт|Voices and music of Earth for whoever finds it|Голоси й музика Землі для тих, хто її знайде
item.pocketsun.voyager_craft|«Вояджер»|Voyager|«Вояджер»
item.pocketsun.voyager_craft.tip|Запускается с площадки зонда у Юпитера или Сатурна. Нужны два термоядерных стержня.|Launches from a probe pad at Jupiter or Saturn. Needs two fusion rods.|Запускається з майданчика зонда біля Юпітера або Сатурна. Потрібні два термоядерні стрижні.
item.pocketsun.voyager_tablet|Планшет «Вояджера»|Voyager Tablet|Планшет «Вояджера»
item.pocketsun.voyager_tablet.tip|Показывает снимки, которые прислал «Вояджер»|Shows the photos Voyager has sent|Показує знімки, які надіслав «Вояджер»
item.pocketsun.kronian_upgrade|Набор улучшения Кроноса|Kronian Upgrade Kit|Набір поліпшення Кроноса
item.pocketsun.kronian_upgrade.tip|Улучшает галилеев инструмент на кузнечном столе|Upgrades a Galilean tool at a smithing table|Поліпшує галілеїв інструмент на ковальському столі
item.pocketsun.kronian_pickaxe|Кирка Кроноса|Kronian Pickaxe|Кирка Кроноса
item.pocketsun.kronian_pickaxe.tip|Выбирает жилу до 48 блоков и плавит руду. Крадётесь: один сырой блок.|Takes a vein of up to 48 blocks and smelts it. Sneak for one raw block.|Вибирає жилу до 48 блоків і плавить руду. Крадетеся: один сирий блок.
item.pocketsun.kronian_axe|Топор Кроноса|Kronian Axe|Сокира Кроноса
item.pocketsun.kronian_shovel|Лопата Кроноса|Kronian Shovel|Лопата Кроноса
item.pocketsun.kronian_sword|Клинок Кроноса|Kronian Blade|Клинок Кроноса
item.pocketsun.kronian_sword.tip|Поджигает того, кого ударил|Sets its target on fire|Підпалює того, кого вдарив
item.pocketsun.stellar_suit_helmet|Звёздный шлем|Stellar Helmet|Зоряний шолом
item.pocketsun.stellar_suit_chestplate|Звёздный скафандр|Stellar Suit|Зоряний скафандр
item.pocketsun.stellar_suit_leggings|Звёздные штаны|Stellar Leggings|Зоряні штани
item.pocketsun.stellar_suit_boots|Звёздные ботинки|Stellar Boots|Зоряні черевики
item.pocketsun.kronian_suit_helmet|Шлем Кроноса|Kronian Helmet|Шолом Кроноса
item.pocketsun.kronian_suit_chestplate|Скафандр Кроноса|Kronian Suit|Скафандр Кроноса
item.pocketsun.kronian_suit_leggings|Штаны Кроноса|Kronian Leggings|Штани Кроноса
item.pocketsun.kronian_suit_boots|Ботинки Кроноса|Kronian Boots|Черевики Кроноса
pocketsun.suit4.air|Воздуха на 38 минут|38 minutes of air|Повітря на 38 хвилин
pocketsun.suit4.shield|Четвёртый уровень: пояс астероидов и Юпитер|Tier 4: the asteroid belt and Jupiter|Четвертий рівень: пояс астероїдів і Юпітер
pocketsun.suit5.air|Воздуха на 50 минут|50 minutes of air|Повітря на 50 хвилин
pocketsun.suit5.shield|Пятый уровень: Сатурн и его спутники|Tier 5: Saturn and its moons|П'ятий рівень: Сатурн і його супутники
pocketsun.suit6.air|Воздуха на 75 минут|75 minutes of air|Повітря на 75 хвилин
pocketsun.suit6.shield|Шестой уровень: рассчитан на Уран и Нептун|Tier 6: built for Uranus and Neptune|Шостий рівень: розрахований на Уран і Нептун
entity.pocketsun.lumen_jelly|Лампион|Lumen Jelly|Лампіон
entity.pocketsun.shellback|Панцирник|Shellback|Панцирник
entity.pocketsun.skitter|Искроножка|Skitter|Іскроніжка
entity.pocketsun.cave_stalker|Кромкорог|Cave Stalker|Кромкоріг
entity.pocketsun.glimfish|Мерцохвост|Glimfish|Мерехтохвіст
entity.pocketsun.leviathan|Левиафан|Leviathan|Левіафан
entity.pocketsun.tube_worm|Трубочник|Tube Worm|Трубковик
item.pocketsun.lumen_jelly_spawn_egg|Яйцо призыва: лампион|Lumen Jelly Spawn Egg|Яйце виклику: лампіон
item.pocketsun.shellback_spawn_egg|Яйцо призыва: панцирник|Shellback Spawn Egg|Яйце виклику: панцирник
item.pocketsun.skitter_spawn_egg|Яйцо призыва: искроножка|Skitter Spawn Egg|Яйце виклику: іскроніжка
item.pocketsun.cave_stalker_spawn_egg|Яйцо призыва: кромкорог|Cave Stalker Spawn Egg|Яйце виклику: кромкоріг
item.pocketsun.glimfish_spawn_egg|Яйцо призыва: мерцохвост|Glimfish Spawn Egg|Яйце виклику: мерехтохвіст
item.pocketsun.leviathan_spawn_egg|Яйцо призыва: левиафан|Leviathan Spawn Egg|Яйце виклику: левіафан
item.pocketsun.tube_worm_spawn_egg|Яйцо призыва: трубочник|Tube Worm Spawn Egg|Яйце виклику: трубковик
pocketsun.shellback.wait|Панцирник сыт. Смола появится позже.|The shellback is full. More resin later.|Панцирник ситий. Смола з'явиться пізніше.
biome.pocketsun.saturn_clouds|Облака Сатурна|Clouds of Saturn|Хмари Сатурна
biome.pocketsun.titan_dunes|Дюны Титана|Dunes of Titan|Дюни Титана
biome.pocketsun.titan_highlands|Нагорье Ксанаду|Xanadu Highlands|Нагір'я Ксанаду
biome.pocketsun.titan_lakes|Метановые озёра|Methane Lakes|Метанові озера
biome.pocketsun.rhea_plains|Равнины Реи|Plains of Rhea|Рівнини Реї
biome.pocketsun.rhea_cliffs|Ледяные обрывы|Ice Cliffs|Крижані урвища
biome.pocketsun.rhea_basin|Бассейн Тирава|Tirawa Basin|Басейн Тірава
biome.pocketsun.iapetus_bright|Светлая половина|The Bright Half|Світла половина
biome.pocketsun.iapetus_dark|Тёмная половина|The Dark Half|Темна половина
biome.pocketsun.iapetus_ridge|Экваториальный хребет|Equatorial Ridge|Екваторіальний хребет
pocketsun.body.saturn|Сатурн|Saturn|Сатурн
pocketsun.body.saturn.about|Газ, гелиевый дождь и пыль колец. Нужен скафандр 5 уровня.|Gas, helium rain and ring dust. Needs a tier 5 suit.|Газ, гелієвий дощ і пил кілець. Потрібен скафандр 5 рівня.
pocketsun.body.titan|Титан|Titan|Титан
pocketsun.body.titan.about|Туман, метановые озёра, тантал. Под корой живой мир.|Haze, methane lakes, tantalum. A living world under the crust.|Туман, метанові озера, тантал. Під корою живий світ.
pocketsun.body.rhea|Рея|Rhea|Рея
pocketsun.body.rhea.about|Белый лёд и обрывы. Гафний.|White ice and cliffs. Hafnium.|Білий лід і урвища. Гафній.
pocketsun.body.iapetus|Япет|Iapetus|Япет
pocketsun.body.iapetus.about|Одна половина чёрная, другая белая. Рутений.|One half is black, the other white. Ruthenium.|Одна половина чорна, інша біла. Рутеній.
pocketsun.saturn.title|Сатурн|Saturn|Сатурн
pocketsun.saturn.title.sub|Кольца во всё небо|Rings across the whole sky|Кільця на все небо
pocketsun.titan.title|Титан|Titan|Титан
pocketsun.titan.title.sub|Здесь идёт дождь, но не из воды|It rains here, but not water|Тут іде дощ, але не з води
pocketsun.rhea.title|Рея|Rhea|Рея
pocketsun.rhea.title.sub|Тишина и лёд до горизонта|Silence and ice to the horizon|Тиша й лід до обрію
pocketsun.iapetus.title|Япет|Iapetus|Япет
pocketsun.iapetus.title.sub|Отсюда кольца видно лучше всего|The best view of the rings is from here|Звідси кільця видно найкраще
pocketsun.flight.near.saturn|Сатурн и спутники|Saturn and its moons|Сатурн і супутники
pocketsun.flight.fromjovian|К Сатурну летают только с платформы Юпитера|Saturn is reached only from the Jupiter platform|До Сатурна літають лише з платформи Юпітера
pocketsun.flight.fromsaturn|Отсюда летают к Юпитеру и по системе Сатурна|From here you can reach Jupiter and the Saturn system|Звідси літають до Юпітера та системою Сатурна
pocketsun.flight.viasaturn|Сначала сядьте на платформу Сатурна|Land on the Saturn platform first|Спочатку сядьте на платформу Сатурна
pocketsun.flight.pick6|Выберите спутник или дорогу домой, к Юпитеру.|Pick a moon, or the way home to Jupiter.|Оберіть супутник або дорогу додому, до Юпітера.
pocketsun.flight.fromjupiter|Отсюда летают в пояс, на Цереру, на спутники Юпитера и к Сатурну|From here you can reach the belt, Ceres, Jupiter's moons and Saturn|Звідси літають у пояс, на Цереру, на супутники Юпітера та до Сатурна
pocketsun.rocket.stage21|Корпус|Hull|Корпус
pocketsun.rocket.stage22|Жизнеобеспечение|Life support|Життєзабезпечення
pocketsun.rocket.stage23|Топливо|Fuel|Паливо
pocketsun.rocket.stage24|Навигация|Navigation|Навігація
pocketsun.rocket.stage21.done|Корпус из пыли колец|A hull made of ring dust|Корпус із пилу кілець
pocketsun.rocket.stage22.done|Рутений и смола держат воздух|Ruthenium and resin hold the air|Рутеній і смола тримають повітря
pocketsun.rocket.stage23.done|Гелион ждёт искры|Helion awaits a spark|Геліон чекає на іскру
pocketsun.rocket.stage24.done|Курс на ледяных гигантов|Course for the ice giants|Курс на крижаних гігантів
pocketsun.table.rocket.fifth|Ракета уже летает. Металлы спутников Юпитера поднимут её до пятого уровня.|The rocket already flies. Metals from Jupiter's moons will raise it to tier 5.|Ракета вже літає. Метали супутників Юпітера піднімуть її до п'ятого рівня.
pocketsun.table.rocket.sixth|Ракета уже летает. Кольцевая сталь и кроний поднимут её до шестого уровня.|The rocket already flies. Ringsteel and kronium will raise it to tier 6.|Ракета вже літає. Кільцева сталь і кроній піднімуть її до шостого рівня.
pocketsun.beyond5.1|Ракета пятого уровня готова. В ней горит то же, что и в звёздах.|The tier 5 rocket is ready. It burns what the stars burn.|Ракета п'ятого рівня готова. У ній горить те саме, що й у зірках.
pocketsun.beyond5.end|Летите к Юпитеру, оттуда к кольцам|Fly to Jupiter, and from there to the rings|Летіть до Юпітера, звідти до кілець
pocketsun.beyond6.1|Ракета шестого уровня готова. Кольца остаются за кормой.|The tier 6 rocket is ready. The rings fall astern.|Ракета шостого рівня готова. Кільця лишаються за кормою.
pocketsun.beyond6.2|Впереди Уран: он лежит на боку и катится по своей орбите.|Uranus lies ahead, tipped on its side and rolling along its orbit.|Попереду Уран: він лежить на боці й котиться своєю орбітою.
pocketsun.beyond6.3|За ним Нептун, последняя планета. Дальше только «Вояджер».|Beyond it Neptune, the last planet. Farther out there is only Voyager.|За ним Нептун, остання планета. Далі лише «Вояджер».
pocketsun.beyond6.title|КУРС НА УРАН|COURSE FOR URANUS|КУРС НА УРАН
pocketsun.beyond6.end|Посадка появится в следующей главе|The landing comes in the next chapter|Посадка з'явиться в наступному розділі
pocketsun.saturn.storm|Гелиевый дождь|Helium Rain|Гелієвий дощ
pocketsun.saturn.storm.sub|Через минуту. Готовьте баллоны.|In one minute. Get your cylinders ready.|За хвилину. Готуйте балони.
pocketsun.saturn.storm.over|Гелиевый дождь кончился|The helium rain has stopped|Гелієвий дощ скінчився
pocketsun.scoop.2|Работает только на Юпитере и Сатурне|Works only on Jupiter and Saturn|Працює лише на Юпітері та Сатурні
pocketsun.laser.2|Работает только на Юпитере и Сатурне|Works only on Jupiter and Saturn|Працює лише на Юпітері та Сатурні
pocketsun.condenser.2|Работает только на Сатурне|Works only on Saturn|Працює лише на Сатурні
pocketsun.condenser.3|Слишком высоко: ставьте на %s или ниже|Too high: place it at %s or lower|Зависоко: ставте на %s або нижче
pocketsun.condenser.4|Рядом нет открытого воздуха|No open air next to it|Поруч немає відкритого повітря
pocketsun.pump.2|Под насосом нужно 9 блоков метана|Needs 9 methane blocks beneath|Під насосом потрібно 9 блоків метану
pocketsun.rings.1|Кольцо %s: ещё %s с|Ring %s: %s s left|Кільце %s: ще %s с
pocketsun.rings.2|Работает только на Сатурне|Works only on Saturn|Працює лише на Сатурні
pocketsun.rings.3|Небо над причалом закрыто|The sky above is blocked|Небо над причалом закрите
pocketsun.rings.4|Дрону нужен баллон водорода|The drone needs a hydrogen cell|Дрону потрібен балон водню
pocketsun.rings.5|Заберите пыль: трюм занят|Take the dust: the hold is full|Заберіть пил: трюм зайнятий
pocketsun.scanner.well|Колодец под кору: %s блоков на %s|Well through the crust: %s blocks %s|Колодязь під кору: %s блоків на %s
pocketsun.voyager.go|«Вояджер» ушёл. Он не вернётся, но раз в 20 минут будет присылать снимок.|Voyager is away. It will never return, but it will send a photo every 20 minutes.|«Вояджер» пішов. Він не повернеться, але раз на 20 хвилин надсилатиме знімок.
pocketsun.voyager.new|Снимок %s из %s с «Вояджера»: %s|Photo %s of %s from Voyager: %s|Знімок %s із %s з «Вояджера»: %s
pocketsun.voyager.count|Снимков: %s из %s|Photos: %s of %s|Знімків: %s із %s
pocketsun.voyager.next|Следующий снимок через %s|Next photo in %s|Наступний знімок за %s
pocketsun.voyager.end|Аппарат замолчал. Он летит дальше.|The craft has gone silent. It flies on.|Апарат замовк. Він летить далі.
pocketsun.voyager.none|«Вояджер» ещё не запущен. Соберите его и запустите с площадки зонда у Юпитера или Сатурна.|Voyager has not been launched yet. Build it and launch it from a probe pad at Jupiter or Saturn.|«Вояджер» ще не запущено. Зберіть його й запустіть із майданчика зонда біля Юпітера або Сатурна.
pocketsun.voyager.waiting|Аппарат в пути. Первый снимок придёт через двадцать минут после старта.|The craft is on its way. The first photo arrives twenty minutes after launch.|Апарат у дорозі. Перший знімок надійде за двадцять хвилин після старту.
pocketsun.voyager.wrong.twice|«Вояджер» уже в полёте|Voyager is already in flight|«Вояджер» уже в польоті
pocketsun.voyager.wrong.busy|Площадка занята|The pad is busy|Майданчик зайнятий
pocketsun.voyager.wrong.far|Запускайте от Юпитера или дальше|Launch from Jupiter or beyond|Запускайте від Юпітера або далі
pocketsun.voyager.wrong.sky|Над площадкой должно быть открытое небо|The pad needs open sky above|Над майданчиком має бути відкрите небо
pocketsun.voyager.wrong.fuel|Нужны два термоядерных стержня|Needs two fusion rods|Потрібні два термоядерні стрижні
pocketsun.guide.group.saturn|Сатурн и спутники|Saturn and its moons|Сатурн і супутники
pocketsun.journal.tab.saturn|Сатурн|Saturn|Сатурн""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
# снимки «Вояджера»: ключ|название|рассказ
for l in """jupiter|Юпитер;Jupiter;Юпітер|Первый снимок. На диске тень Ио, сама она чуть левее.|The first photo. The shadow of Io lies on the disc, Io itself a little to the left.|Перший знімок. На диску тінь Іо, сама вона трохи лівіше.
jupiter_spot|Большое Красное Пятно;The Great Red Spot;Велика Червона Пляма|Буря шире Земли. Ей не меньше полутора сотен лет.|A storm wider than Earth. It is at least a century and a half old.|Буря ширша за Землю. Їй щонайменше півтора століття.
jupiter_night|Ночь Юпитера;Night on Jupiter;Ніч Юпітера|Против Солнца видно тонкое кольцо. В облаках молнии, у полюса сияние.|Against the Sun a thin ring shows. Lightning in the clouds, an aurora at the pole.|Проти Сонця видно тонке кільце. У хмарах блискавки, біля полюса сяйво.
io|Ио;Io;Іо|Над краем диска голубой купол: это извергается вулкан.|The blue dome above the edge of the disc is a volcano erupting.|Над краєм диска блакитний купол: це вивергається вулкан.
europa|Европа;Europa;Європа|Трещины в коре длиннее любой реки Земли.|The cracks in its crust are longer than any river on Earth.|Тріщини в корі довші за будь-яку річку Землі.
ganymede|Ганимед;Ganymede;Ганімед|Самый большой спутник Солнечной системы.|The largest moon in the Solar System.|Найбільший супутник Сонячної системи.
callisto|Каллисто;Callisto;Каллісто|Каждая точка на этом снимке кратер.|Every dot in this photo is a crater.|Кожна цятка на цьому знімку кратер.
saturn|Сатурн;Saturn;Сатурн|Тень планеты лежит на кольцах, тень колец на планете.|The planet's shadow falls on the rings, the rings' shadow on the planet.|Тінь планети лежить на кільцях, тінь кілець на планеті.
saturn_eclipse|Затмение;Eclipse;Затемнення|Планета закрыла Солнце, и кольца светятся насквозь. Голубая искра слева: Земля.|The planet hides the Sun and the rings glow through. The blue spark on the left is Earth.|Планета закрила Сонце, і кільця світяться наскрізь. Блакитна іскра ліворуч: Земля.
saturn_pole|Шестиугольник;The Hexagon;Шестикутник|Буря на северном полюсе с шестью ровными сторонами. Каждая длиннее Земли.|A storm at the north pole with six straight sides, each longer than Earth.|Буря на північному полюсі з шістьма рівними сторонами. Кожна довша за Землю.
mimas|Мимас;Mimas;Мімас|Удар чуть не расколол его пополам.|The impact nearly split it in two.|Удар мало не розколов його навпіл.
enceladus|Энцелад;Enceladus;Енцелад|Фонтаны южного полюса выбрасывают в космос воду подлёдного океана.|Fountains at the south pole throw water from a hidden ocean into space.|Фонтани південного полюса викидають у космос воду підлідного океану.
tethys|Тефия;Tethys;Тефія|Каньон Итака тянется почти от полюса до полюса.|Ithaca Chasma runs almost from pole to pole.|Каньйон Ітака тягнеться майже від полюса до полюса.
dione|Диона;Dione;Діона|Кольца позади видны с ребра: они тоньше волоса.|The rings behind are seen edge-on, thinner than a hair.|Кільця позаду видно з ребра: вони тонші за волосину.
rhea|Рея;Rhea;Рея|Светлые полосы: ледяные обрывы в сотни метров.|The bright streaks are ice cliffs hundreds of metres tall.|Світлі смуги: крижані урвища в сотні метрів.
titan|Титан;Titan;Титан|Солнце за спутником, и видно каждый слой его тумана.|With the Sun behind the moon, every layer of its haze shows.|Сонце за супутником, і видно кожен шар його туману.
iapetus|Япет;Iapetus;Япет|Стена по экватору высотой с две вершины Эвереста.|The wall along its equator is twice as tall as Everest.|Стіна по екватору заввишки з два Еверести.
uranus|Уран;Uranus;Уран|Он лежит на боку: полюс смотрит почти прямо на Солнце.|It lies on its side: the pole points almost straight at the Sun.|Він лежить на боці: полюс дивиться майже просто на Сонце.
uranus_rings|Кольца Урана;The Rings of Uranus;Кільця Урана|Тёмные, как уголь, и узкие. Яркое только внешнее.|Dark as coal and narrow. Only the outer one is bright.|Темні, як вугілля, і вузькі. Яскраве лише зовнішнє.
uranus_night|Прощание с Ураном;Farewell to Uranus;Прощання з Ураном|Последний взгляд назад: бирюзовый серп.|The last look back: a turquoise crescent.|Останній погляд назад: бірюзовий серп.
miranda|Миранда;Miranda;Міранда|Будто её разбили и собрали заново, перепутав куски.|As if it had been smashed and put together again in the wrong order.|Ніби її розбили й зібрали наново, переплутавши шматки.
ariel|Ариэль;Ariel;Аріель|Самый светлый спутник Урана, весь в разломах.|The brightest moon of Uranus, riven with faults.|Найсвітліший супутник Урана, весь у розломах.
umbriel|Умбриэль;Umbriel;Умбріель|Тёмный шар с одним белым кольцом у полюса.|A dark globe with a single white ring near the pole.|Темна куля з одним білим кільцем біля полюса.
titania|Титания;Titania;Титанія|Разлом Мессина глубже любого ущелья на Земле.|Messina Chasma is deeper than any gorge on Earth.|Розлом Мессіна глибший за будь-яку ущелину на Землі.
oberon|Оберон;Oberon;Оберон|Дно кратеров залито чем-то чёрным. Чем, неизвестно.|The crater floors are filled with something black. Nobody knows what.|Дно кратерів залите чимось чорним. Чим, невідомо.
neptune|Нептун;Neptune;Нептун|Большое Тёмное Пятно и перья метанового льда вокруг него.|The Great Dark Spot with plumes of methane ice around it.|Велика Темна Пляма і пера метанового льоду довкола неї.
neptune_clouds|Облака Нептуна;Clouds of Neptune;Хмари Нептуна|Белые гряды бросают тени на синеву в пятидесяти километрах под ними.|White ridges cast shadows on the blue fifty kilometres below.|Білі пасма кидають тіні на синяву за п'ятдесят кілометрів під ними.
neptune_night|Нептун и Тритон;Neptune and Triton;Нептун і Тритон|Два серпа, большой и маленький. Планеты кончились.|Two crescents, large and small. There are no more planets.|Два серпи, великий і маленький. Планети скінчилися.
triton|Тритон;Triton;Тритон|Гейзеры азота оставили на розовом льду чёрные следы.|Nitrogen geysers left black streaks on the pink ice.|Гейзери азоту лишили на рожевому льоду чорні сліди.
earth|Бледная голубая точка;Pale Blue Dot;Бліда блакитна цятка|Точка в луче света: всё, что осталось от дома. Аппарат выключил камеру и летит дальше.|A dot in a beam of light: all that is left of home. The craft has switched off its camera and flies on.|Цятка в промені світла: усе, що лишилося від дому. Апарат вимкнув камеру й летить далі.""".split("\n"):
    k, nm, *v = l.split("|"); assert len(v) == 3, l; T["pocketsun.shot."+k] = nm.split(";"); T[f"pocketsun.shot.{k}.about"] = v
for l in """saturn_clouds||Медовые облака до горизонта. Платформа висит на восьми баллонах, над ней дуга колец.|Honey-coloured clouds to the horizon. The platform hangs from eight balloons beneath the arch of the rings.|Медові хмари до обрію. Платформа висить на восьми балонах, над нею дуга кілець.
titan_dunes||Песок здесь из сажи и льда. Дюны тянутся на сотни километров.|The sand is soot and ice. The dunes run for hundreds of kilometres.|Пісок тут із сажі та льоду. Дюни тягнуться на сотні кілометрів.
titan_highlands||Холмы водяного льда. Русла прорезал метановый дождь.|Hills of water ice, carved by methane rain.|Пагорби водяного льоду. Русла прорізав метановий дощ.
titan_lakes||Озёра жидкого метана. Волн почти не бывает.|Lakes of liquid methane. There are hardly ever any waves.|Озера рідкого метану. Хвиль майже не буває.
titan_garden|Сад под корой;Garden Beneath the Crust;Сад під корою|Тёплый воздух, мох и луковицы. Панцирники пасутся стадом.|Warm air, moss and bulbs. Shellbacks graze in herds.|Тепле повітря, мох і цибулини. Панцирники пасуться стадом.
titan_glow|Светящийся лес;The Glowing Forest;Сяйний ліс|Грибы-фонари высотой с дом. Между ними плавают лампионы, и кто-то за ними следит.|Lantern mushrooms as tall as a house. Lumen jellies drift between them, and something is watching.|Гриби-ліхтарі заввишки з дім. Між ними плавають лампіони, і хтось за ними стежить.
titan_reef|Подземное море;The Sunken Sea;Підземне море|Рифы светятся сами. Иногда мимо проходит левиафан.|The reefs give their own light. Sometimes a leviathan passes by.|Рифи світяться самі. Часом повз пропливає левіафан.
rhea_plains||Кратеры и иней. Тише места мы ещё не видели.|Craters and frost. We have never seen a quieter place.|Кратери та іній. Тихішого місця ми ще не бачили.
rhea_cliffs||Стена чистого льда. С орбиты она кажется белой царапиной.|A wall of clean ice. From orbit it looks like a white scratch.|Стіна чистого льоду. З орбіти вона здається білою подряпиною.
rhea_basin||Два удара легли один в другой. В середине поднялась гора.|Two impacts, one inside the other. A mountain rose in the middle.|Два удари лягли один в один. Посередині піднялася гора.
iapetus_bright||Снег, который испарился на тёмной стороне и осел здесь.|Snow that evaporated from the dark side and settled here.|Сніг, який випарувався на темному боці й осів тут.
iapetus_dark||Чёрная пыль прилетела с другого спутника, Фебы.|The black dust came from another moon, Phoebe.|Чорний пил прилетів з іншого супутника, Феби.
iapetus_ridge||Стена ровно по экватору. Откуда она, спорят до сих пор.|A wall exactly along the equator. Its origin is still disputed.|Стіна рівно по екватору. Звідки вона, сперечаються й досі.
helium_rain|Гелиевый дождь;Helium Rain;Гелієвий дощ|Капли жидкого гелия падают сквозь облака. Конденсаторы работают втрое быстрее.|Drops of liquid helium fall through the clouds. Condensers work three times faster.|Краплі рідкого гелію падають крізь хмари. Конденсатори працюють утричі швидше.""".split("\n"):
    k, nm, *v = l.split("|"); assert len(v) == 3, l; T["pocketsun.journal."+k] = nm.split(";") if nm else T["biome.pocketsun."+k]; T[f"pocketsun.journal.{k}.text"] = v
for l in """stellar_suit|Одеты по погоде|Dressed for the Weather|Одягнені за погодою|Соберите полный звёздный скафандр|Assemble a full stellar suit|Зберіть повний зоряний скафандр
saturn|Властелин колец|Lord of the Rings|Володар кілець|Сядьте на платформу Сатурна|Land on the Saturn platform|Сядьте на платформу Сатурна
helium_rain|Самый холодный дождь|The Coldest Rain|Найхолодніший дощ|Застаньте гелиевый дождь|Witness a helium rain|Застаньте гелієвий дощ
ring_dust|Кольцо на память|A Ring to Remember|Кільце на згадку|Привезите пыль колец|Bring back ring dust|Привезіть пил кілець
kronium_fragment|Сердце Кроноса|Heart of Kronos|Серце Кроноса|Поднимите осколок крония лазерным буром|Bring up a kronium fragment with a laser drill|Підніміть уламок кронію лазерним буром
titan|Море без воды|A Sea Without Water|Море без води|Сядьте на Титан|Land on Titan|Сядьте на Титан
under_titan|Свет внизу|Light Below|Світло внизу|Спуститесь под кору Титана|Go down beneath the crust of Titan|Спустіться під кору Титана
rhea|Тишина|Silence|Тиша|Сядьте на Рею|Land on Rhea|Сядьте на Рею
iapetus|Две стороны|Two Sides|Дві сторони|Сядьте на Япет|Land on Iapetus|Сядьте на Япет
iapetus_ridge|Стена мира|Wall of the World|Стіна світу|Поднимитесь на хребет Япета|Climb the ridge of Iapetus|Підніміться на хребет Япета
ringsteel|Сталь из пыли|Steel From Dust|Сталь із пилу|Получите кольцевую сталь|Make ringsteel|Отримайте кільцеву сталь
kronium|Золото времени|Gold of Time|Золото часу|Получите слиток крония|Make a kronium ingot|Отримайте злиток кронію
kronian_tools|Кольцо на древке|A Ring on the Shaft|Кільце на держаку|Улучшите кирку до кирки Кроноса|Upgrade a pickaxe to Kronian|Поліпште кирку до кирки Кроноса
suit6|Готовы ко льду|Ready for the Ice|Готові до льоду|Соберите полный скафандр Кроноса|Assemble a full Kronian suit|Зберіть повний скафандр Кроноса
helion_rod|Три холода и огонь|Three Colds and a Fire|Три холоди й вогонь|Получите гелионовый стержень|Make a helion rod|Отримайте геліоновий стрижень
rocket6|Дальше колец|Beyond the Rings|Далі за кільця|Соберите ракету шестого уровня|Build the tier 6 rocket|Зберіть ракету шостого рівня
voyager|Послание|The Message|Послання|Запустите «Вояджер»|Launch Voyager|Запустіть «Вояджер»
first_photo|Привет издалека|Greetings From Afar|Вітання здалеку|Получите первый снимок|Receive the first photo|Отримайте перший знімок
pale_dot|Бледная голубая точка|Pale Blue Dot|Бліда блакитна цятка|Получите все снимки «Вояджера»|Receive every photo from Voyager|Отримайте всі знімки «Вояджера»""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 6, l; T["advancement.pocketsun."+k] = v[:3]; T[f"advancement.pocketsun.{k}.desc"] = v[3:]
G = """#43|Пояс астероидов|Asteroid belt|Пояс астероїдів
Тяжести почти нет: прыжок уносит далеко, падать не больно. Между камнями удобно летать на ранце.|There is almost no gravity: a jump carries you far and falls do not hurt. A jetpack is handy between rocks.|Тяжіння майже немає: стрибок заносить далеко, падати не боляче. Між каменями зручно літати на ранці.
Космические лучи: звёздный скафандр 4 уровня их не замечает, третий держит около трёх минут.|Cosmic rays: the tier 4 stellar suit ignores them, tier 3 lasts about three minutes.|Космічні промені: зоряний скафандр 4 рівня їх не помічає, третій тримає близько трьох хвилин.
Если сорваться в пустоту, трос вернёт к ракете, но заберёт две минуты воздуха.|If you drift off into the void, the tether brings you back but costs two minutes of air.|Якщо зірватися в порожнечу, трос поверне до ракети, але забере дві хвилини повітря.
Платина: в железных осколках, нужна кирка из солнечной стали. Алмазы: в углистых камнях. Никель: в каменных. Лёд для воздуха: в ледяных.|Platinum: in iron shards, needs a solar steel pickaxe. Diamonds: in carbonaceous rocks. Nickel: in stony ones. Ice for air: in icy ones.|Платина: у залізних уламках, потрібна кирка із сонячної сталі. Алмази: у вуглистих каменях. Нікель: у кам'яних. Лід для повітря: у крижаних.
#44|Юпитер|Jupiter|Юпітер
Сначала нужен магнитный экран: живое железо из ядра Меркурия и платина из пояса. Щёлкните им по пульту ракеты.|First you need a magnetic shield: living iron from the core of Mercury and platinum from the belt. Use it on the rocket console.|Спершу потрібен магнітний екран: живе залізо з ядра Меркурія та платина з поясу. Клацніть ним по пульту ракети.
Поверхности нет. Ракета раскрывает платформу на четырёх баллонах, её можно достраивать.|There is no surface. The rocket unfolds a platform on four balloons, and you can build on to it.|Поверхні немає. Ракета розкриває платформу на чотирьох балонах, її можна добудовувати.
Радиация сильная: звёздный скафандр 4 уровня держит семь минут, третий меньше двух. В герметичной комнате защита восстанавливается.|Radiation is strong: the tier 4 stellar suit lasts seven minutes, tier 3 under two. A sealed room restores it.|Радіація сильна: зоряний скафандр 4 рівня тримає сім хвилин, третій менше двох. У герметичній кімнаті захист відновлюється.
Не падайте: ниже 60 блоков высоты давит атмосфера.|Do not fall: below height 60 the atmosphere crushes you.|Не падайте: нижче 60 блоків висоти тисне атмосфера.
#54|Сплавы спутников|Alloys of the moons|Сплави супутників
Плазменная печь греет водородом. Осмий и родий дают галилеев сплав, неодим и палладий магнитный.|The plasma furnace burns hydrogen. Osmium and rhodium make Galilean alloy, neodymium and palladium make magnet alloy.|Плазмова піч гріє воднем. Осмій і родій дають галілеїв сплав, неодим і паладій магнітний.
Осколок ядра и галилеев сплав дают йовий для скафандра 5 уровня и ракеты 5 уровня.|A core fragment and Galilean alloy make jovium for the tier 5 suit and the tier 5 rocket.|Уламок ядра та галілеїв сплав дають йовій для скафандра 5 рівня та ракети 5 рівня.
Галилеева кирка выбирает жилу до 28 блоков. Йовиевый скафандр нужен для Сатурна.|The Galilean pickaxe takes veins of up to 28 blocks. The Jovian suit is needed for Saturn.|Галілеєва кирка вибирає жилу до 28 блоків. Йовієвий скафандр потрібен для Сатурна.
#57|Ракета пятого уровня|Tier 5 rocket|Ракета п'ятого рівня
Синтезатор с кристаллом Сатурна делает термоядерный стержень. Для ракеты их нужно восемь.|With a Saturn crystal the synthesizer makes a fusion rod. The rocket needs eight.|Синтезатор із кристалом Сатурна робить термоядерний стрижень. Для ракети їх потрібно вісім.
Собирают её там же, где и прежние: у пульта на Марсе.|It is assembled where the others were: at the console on Mars.|Збирають її там само, де й попередні: біля пульта на Марсі.
Перелёты стоят втрое дешевле, чем первой ракете. К Сатурну летят с платформы Юпитера.|Flights cost a third of what the first rocket paid. Saturn is reached from the Jupiter platform.|Перельоти коштують утричі дешевше, ніж першій ракеті. До Сатурна летять із платформи Юпітера.
#58|Скафандры по планетам|Suits by planet|Скафандри за планетами
Второй уровень: радиация Марса и спутников. Третий: жар Венеры и Меркурия.|Tier 2: radiation on Mars and its moons. Tier 3: the heat of Venus and Mercury.|Другий рівень: радіація Марса та супутників. Третій: жар Венери й Меркурія.
Четвёртый, звёздный: пояс астероидов и Юпитер. Собирают из солнечной стали и звёздного сплава поверх третьего.|Tier 4, stellar: the asteroid belt and Jupiter. Built from solar steel and stellar alloy on top of tier 3.|Четвертий, зоряний: пояс астероїдів і Юпітер. Збирають із сонячної сталі та зоряного сплаву поверх третього.
Пятый, йовиевый: Сатурн. Шестой, Кроноса: Уран и Нептун.|Tier 5, Jovian: Saturn. Tier 6, Kronian: Uranus and Neptune.|П'ятий, йовієвий: Сатурн. Шостий, Кроноса: Уран і Нептун.
Скафандр своего уровня держит радиацию около семи минут, на уровень выше вдвое дольше. Под крышей защита восстанавливается.|A suit of the right tier holds radiation for about seven minutes, one tier higher twice as long. It recovers under a roof.|Скафандр свого рівня тримає радіацію близько семи хвилин, на рівень вищий удвічі довше. Під дахом захист відновлюється.
#59|Газ Сатурна|Saturn's gas|Газ Сатурна
Газозаборник на платформе Сатурна набирает свой газ. Разделитель даёт из баллона два водорода, а через раз дейтерий и гелий-3.|A gas scoop on the Saturn platform collects its own gas. A separator yields two hydrogen per cylinder, and deuterium or helium-3 in turn.|Газозабірник на платформі Сатурна набирає свій газ. Розділювач дає з балона два водні, а через раз дейтерій і гелій-3.
Реактор на дейтерии и гелии-3 даёт 960 FE/т, вдвое больше прежнего.|A reactor on deuterium and helium-3 gives 960 FE/t, twice as much as before.|Реактор на дейтерії та гелії-3 дає 960 FE/т, удвічі більше за попередній.
#60|Жидкий гелий|Liquid helium|Рідкий гелій
Спуститесь по лестнице на нижний ярус: конденсатор работает на высоте 108 и ниже.|Take the ladder to the lower deck: the condenser works at height 108 and below.|Спустіться драбиною на нижній ярус: конденсатор працює на висоті 108 і нижче.
В гелиевый дождь он работает где угодно и втрое быстрее. О дожде предупредят за минуту.|During helium rain it works anywhere and three times faster. You get a minute's warning.|Під час гелієвого дощу він працює будь-де і втричі швидше. Про дощ попередять за хвилину.
Ниже 60 блоков давление смертельно.|Below 60 blocks the pressure is deadly.|Нижче 60 блоків тиск смертельний.
#61|Пыль колец|Ring dust|Пил кілець
Поставьте причал под открытым небом, выберите кольцо A, B или C и дайте дрону баллон водорода.|Place the dock under open sky, pick ring A, B or C and give the drone a hydrogen cell.|Поставте причал просто неба, оберіть кільце A, B або C і дайте дрону балон водню.
Полёт длится полторы минуты: 5 пыли из A, 6 из B, 3 из C.|A flight takes a minute and a half: 5 dust from A, 6 from B, 3 from C.|Політ триває півтори хвилини: 5 пилу з A, 6 з B, 3 з C.
Печь керамики: две пыли A, две B и одна C дают две кольцевые керамики.|Ring kiln: two A, two B and one C dust make two ring ceramics.|Піч кераміки: два пили A, два B і один C дають дві кільцеві кераміки.
#62|Недра Сатурна|Saturn's depths|Надра Сатурна
Лазерный бур работает и здесь: сатурнит, алмазы, металлический водород, иногда кристалл Сатурна.|The laser drill works here too: saturnite, diamonds, metallic hydrogen, sometimes a Saturn crystal.|Лазерний бур працює й тут: сатурніт, алмази, металевий водень, іноді кристал Сатурна.
С трёх линз попадаются осколки крония: 16 из ста, с шестью линзами 46 из ста.|From three lenses on it finds kronium fragments: 16 in a hundred, with six lenses 46 in a hundred.|Із трьох лінз трапляються уламки кронію: 16 зі ста, із шістьма лінзами 46 зі ста.
#63|Титан|Titan|Титан
Метановый насос ставят прямо на озеро: под ним должно быть девять блоков метана.|Place the methane pump right on a lake, with nine methane blocks beneath it.|Метановий насос ставлять просто на озеро: під ним має бути дев'ять блоків метану.
Тантал лежит в породе ниже дюн. Нужна галилеева кирка.|Tantalum lies in the rock beneath the dunes. You need a Galilean pickaxe.|Тантал лежить у породі під дюнами. Потрібна галілеєва кирка.
#64|Под корой Титана|Beneath Titan's crust|Під корою Титана
Вниз ведут колодцы. Ближайший показывает сканер.|Wells lead down. The scanner points to the nearest one.|Униз ведуть колодязі. Найближчий показує сканер.
Там тепло, есть вода и свет. Лампионы, искроножки, панцирники, трубочники, мерцохвосты и левиафаны мирные, кромкорог нет.|It is warm there, with water and light. Lumen jellies, skitters, shellbacks, tube worms, glimfish and leviathans are peaceful. The cave stalker is not.|Там тепло, є вода й світло. Лампіони, іскроніжки, панцирники, трубковики, мерехтохвости й левіафани мирні, кромкоріг ні.
Угостите панцирника янтарной луковицей: он даст смолу. Она нужна для скафандра и фильтров.|Feed a shellback an amber bulb and it gives resin, needed for the suit and filters.|Пригостіть панцирника бурштиновою цибулиною: він дасть смолу. Вона потрібна для скафандра й фільтрів.
#65|Рея и Япет|Rhea and Iapetus|Рея та Япет
На Рее гафний, на Япете рутений. На обоих нет воздуха, но радиация слабее, чем у Сатурна.|Rhea holds hafnium, Iapetus ruthenium. Neither has air, but radiation is weaker than at Saturn.|На Реї гафній, на Япеті рутеній. На обох немає повітря, але радіація слабша, ніж біля Сатурна.
Япет единственный видит кольца не с ребра. Поднимитесь на хребет ночью.|Only from Iapetus are the rings not edge-on. Climb the ridge at night.|Лише з Япета кільця видно не з ребра. Підніміться на хребет уночі.
#66|Сплавы Сатурна|Saturn's alloys|Сплави Сатурна
Плазменная печь: тантал и гафний дают танталгафний, рутений, керамика и дейтерий дают кольцевую сталь.|Plasma furnace: tantalum and hafnium make tantalum-hafnium; ruthenium, ceramic and deuterium make ringsteel.|Плазмова піч: тантал і гафній дають танталгафній, рутеній, кераміка й дейтерій дають кільцеву сталь.
Квантовый каскад: осколок крония, сатурнит и два жидких гелия дают слиток крония.|Quantum cascade: a kronium fragment, saturnite and two liquid helium make a kronium ingot.|Квантовий каскад: уламок кронію, сатурніт і два рідкі гелії дають злиток кронію.
#67|«Вояджер»|Voyager|«Вояджер»
Соберите антенну, две батареи и золотую пластинку, запустите аппарат с площадки зонда у Юпитера или Сатурна.|Build the dish, two batteries and the golden record, then launch the craft from a probe pad at Jupiter or Saturn.|Зберіть антену, дві батареї та золоту платівку, запустіть апарат із майданчика зонда біля Юпітера або Сатурна.
Раз в 20 минут приходит новый снимок, всего их 30. Смотрите их в планшете: щелчок раскрывает снимок на весь экран.|A new photo arrives every 20 minutes, 30 in all. View them on the tablet: click a photo to fill the screen.|Раз на 20 хвилин надходить новий знімок, усього їх 30. Дивіться їх у планшеті: клацання розкриває знімок на весь екран.
#68|Шестой уровень|Tier 6|Шостий рівень
Гелионовый стержень варит каскад: термоядерный стержень, дейтериевый лёд, жидкий метан. Ракете нужно восемь.|The cascade makes helion rods from a fusion rod, deuterium ice and liquid methane. The rocket needs eight.|Геліоновий стрижень варить каскад: термоядерний стрижень, дейтерієвий лід, рідкий метан. Ракеті потрібно вісім.
Скафандр Кроноса собирают поверх йовиевого. Кирка Кроноса выбирает жилу до 48 блоков.|The Kronian suit is built on top of the Jovian one. The Kronian pickaxe takes veins of up to 48 blocks.|Скафандр Кроноса збирають поверх йовієвого. Кирка Кроноса вибирає жилу до 48 блоків.
Уран и Нептун откроются в следующей главе.|Uranus and Neptune open in the next chapter.|Уран і Нептун відкриються в наступному розділі.""".split("\n")
pages = {}
for l in G:
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()})
    json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang24", len(T))
