"""Тексты 6.0.0: Церера, спутники Юпитера, газовая промышленность, лазерный бур, телескоп, зонд. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.ceres_rock|Порода Цереры|Ceres Rock|Порода Церери
block.pocketsun.ceres_regolith|Реголит Цереры|Ceres Regolith|Реголіт Церери
block.pocketsun.bright_salt|Яркая соль|Bright Salt|Яскрава сіль
block.pocketsun.io_rock|Лава Ио|Io Lava Rock|Лава Іо
block.pocketsun.sulfur_crust|Серная корка|Sulfur Crust|Сірчана кірка
block.pocketsun.red_sulfur|Красная сера|Red Sulfur|Червона сірка
block.pocketsun.sulfur_frost|Сернистый иней|Sulfur Frost|Сірчистий іній
block.pocketsun.europa_ice|Лёд Европы|Europa Ice|Лід Європи
block.pocketsun.europa_red_ice|Рыжий лёд Европы|Europa Rust Ice|Рудий лід Європи
block.pocketsun.europa_rock|Донная порода Европы|Europa Seafloor Rock|Донна порода Європи
block.pocketsun.ganymede_rock|Порода Ганимеда|Ganymede Rock|Порода Ганімеда
block.pocketsun.ganymede_dust|Пыль Ганимеда|Ganymede Dust|Пил Ганімеда
block.pocketsun.ganymede_ice|Лёд Ганимеда|Ganymede Ice|Лід Ганімеда
block.pocketsun.callisto_rock|Порода Каллисто|Callisto Rock|Порода Каллісто
block.pocketsun.callisto_dust|Пыль Каллисто|Callisto Dust|Пил Каллісто
block.pocketsun.callisto_ice|Лёд Каллисто|Callisto Ice|Лід Каллісто
block.pocketsun.osmium_ore|Осмиевая руда|Osmium Ore|Осмієва руда
block.pocketsun.rhodium_ore|Родиевая руда|Rhodium Ore|Родієва руда
block.pocketsun.neodymium_ore|Неодимовая руда|Neodymium Ore|Неодимова руда
block.pocketsun.palladium_ore|Палладиевая руда|Palladium Ore|Паладієва руда
block.pocketsun.galilean_vent|Фумарола|Fumarole|Фумарола
block.pocketsun.cryo_moss|Криомох|Cryo Moss|Кріомох
block.pocketsun.cryo_sprout|Криоросток|Cryo Sprout|Кріопаросток
block.pocketsun.spore_bulb|Споровая луковица|Spore Bulb|Спорова цибулина
block.pocketsun.gas_scoop|Газозаборник|Gas Scoop|Газозабірник
block.pocketsun.gas_separator|Разделитель газов|Gas Separator|Розділювач газів
block.pocketsun.diamond_press|Алмазный пресс|Diamond Press|Алмазний прес
block.pocketsun.cryostat|Криостат|Cryostat|Кріостат
block.pocketsun.plasma_furnace|Плазменная печь|Plasma Furnace|Плазмова піч
block.pocketsun.fuel_synthesizer|Синтезатор топлива|Fuel Synthesizer|Синтезатор палива
block.pocketsun.fusion_reactor|Термоядерный реактор|Fusion Reactor|Термоядерний реактор
block.pocketsun.laser_drill|Лазерный бур|Laser Drill|Лазерний бур
block.pocketsun.focus_lens|Фокусирующая линза|Focus Lens|Фокусувальна лінза
block.pocketsun.telescope|Телескоп|Telescope|Телескоп
block.pocketsun.probe_pad|Площадка зонда|Probe Pad|Майданчик зонда
block.pocketsun.galilean_block|Блок галилеева сплава|Block of Galilean Alloy|Блок галілеєвого сплаву
block.pocketsun.jovium_block|Йовиевый блок|Block of Jovium|Йовієвий блок
block.pocketsun.jovian_plating|Йовиевая обшивка|Jovian Plating|Йовієва обшивка
block.pocketsun.jovian_plating_stairs|Ступени из йовиевой обшивки|Jovian Plating Stairs|Сходи з йовієвої обшивки
block.pocketsun.jovian_plating_slab|Плита из йовиевой обшивки|Jovian Plating Slab|Плита з йовієвої обшивки
block.pocketsun.jovian_plating_wall|Стена из йовиевой обшивки|Jovian Plating Wall|Стіна з йовієвої обшивки
block.pocketsun.jovian_panel|Йовиевая панель|Jovian Panel|Йовієва панель
item.pocketsun.gas_cylinder|Пустой баллон|Empty Cylinder|Порожній балон
item.pocketsun.jovian_gas|Газ Юпитера|Jovian Gas|Газ Юпітера
item.pocketsun.jovian_gas.tip|Разделитель вынет водород, аммиак и гелий-3|A separator yields hydrogen, ammonia and helium-3|Розділювач дістане водень, аміак і гелій-3
item.pocketsun.hydrogen_cell|Баллон водорода|Hydrogen Cylinder|Балон водню
item.pocketsun.hydrogen_cell.tip|Для алмазного пресса, плазменной печи и реактора|For the diamond press, plasma furnace and reactor|Для алмазного преса, плазмової печі та реактора
item.pocketsun.ammonia_cell|Баллон аммиака|Ammonia Cylinder|Балон аміаку
item.pocketsun.ammonia_cell.tip|Криостат делает из него криожидкость|A cryostat turns it into cryofluid|Кріостат робить із нього кріорідину
item.pocketsun.helium3_cell|Баллон гелия-3|Helium-3 Cylinder|Балон гелію-3
item.pocketsun.helium3_cell.tip|Горит в реакторе и нужен для плазменных стержней|Burns in the reactor and goes into plasma rods|Горить у реакторі й потрібен для плазмових стрижнів
item.pocketsun.cryofluid_cell|Криожидкость|Cryofluid|Кріорідина
item.pocketsun.cryofluid_cell.tip|Охлаждает лазерный бур и телескоп|Cools the laser drill and the telescope|Охолоджує лазерний бур і телескоп
item.pocketsun.metallic_hydrogen|Металлический водород|Metallic Hydrogen|Металевий водень
item.pocketsun.metallic_hydrogen.tip|Основа топлива нового поколения|The base of next generation fuel|Основа палива нового покоління
item.pocketsun.core_fragment|Осколок ядра Юпитера|Fragment of Jupiter's Core|Уламок ядра Юпітера
item.pocketsun.core_fragment.tip|Его достаёт только лазерный бур с тремя линзами и больше|Only a laser drill with three or more lenses reaches it|Його дістає лише лазерний бур із трьома лінзами й більше
item.pocketsun.saturn_crystal|Кристалл Сатурна|Saturn Crystal|Кристал Сатурна
item.pocketsun.saturn_crystal.tip|Привезён зондом из колец. Третья часть термоядерного стержня.|Brought from the rings by a probe. The third part of a fusion rod.|Привезений зондом із кілець. Третя частина термоядерного стрижня.
item.pocketsun.plasma_rod|Плазменный стержень|Plasma Rod|Плазмовий стрижень
item.pocketsun.plasma_rod.tip|Полбака ракеты 4 уровня. Им же заправляют зонд.|Half a tank of a tier 4 rocket. Also fuels the probe.|Пів бака ракети 4 рівня. Ним же заправляють зонд.
item.pocketsun.fusion_rod|Термоядерный стержень|Fusion Rod|Термоядерний стрижень
item.pocketsun.fusion_rod.tip|Топливо для ракеты 5 уровня|Fuel for a tier 5 rocket|Паливо для ракети 5 рівня
item.pocketsun.raw_osmium|Рудный осмий|Raw Osmium|Рудний осмій
item.pocketsun.raw_rhodium|Рудный родий|Raw Rhodium|Рудний родій
item.pocketsun.raw_neodymium|Рудный неодим|Raw Neodymium|Рудний неодим
item.pocketsun.raw_palladium|Рудный палладий|Raw Palladium|Рудний паладій
item.pocketsun.osmium_ingot|Осмиевый слиток|Osmium Ingot|Осмієвий злиток
item.pocketsun.rhodium_ingot|Родиевый слиток|Rhodium Ingot|Родієвий злиток
item.pocketsun.neodymium_ingot|Неодимовый слиток|Neodymium Ingot|Неодимовий злиток
item.pocketsun.palladium_ingot|Палладиевый слиток|Palladium Ingot|Паладієвий злиток
item.pocketsun.galilean_ingot|Галилеев сплав|Galilean Alloy|Галілеїв сплав
item.pocketsun.galilean_plate|Пластина галилеева сплава|Galilean Alloy Plate|Пластина галілеєвого сплаву
item.pocketsun.magnet_ingot|Магнитный сплав|Magnet Alloy|Магнітний сплав
item.pocketsun.magnet_coil|Магнитная катушка|Magnet Coil|Магнітна котушка
item.pocketsun.jovium_ingot|Йовий|Jovium Ingot|Йовій
item.pocketsun.jovian_fin|Йовиевый стабилизатор|Jovian Fin|Йовієвий стабілізатор
item.pocketsun.jovian_nose_cone|Йовиевый обтекатель|Jovian Nose Cone|Йовієвий обтічник
item.pocketsun.palladium_filter|Палладиевый фильтр|Palladium Filter|Паладієвий фільтр
item.pocketsun.fusion_engine|Термоядерный двигатель|Fusion Engine|Термоядерний двигун
item.pocketsun.metallic_tank|Бак металлического водорода|Metallic Hydrogen Tank|Бак металевого водню
item.pocketsun.saturn_navigation_core|Навигатор к Сатурну|Saturn Navigation Core|Навігатор до Сатурна
item.pocketsun.saturn_probe|Зонд к Сатурну|Saturn Probe|Зонд до Сатурна
item.pocketsun.saturn_probe.tip|Щёлкните им по площадке. Нужен плазменный стержень и расчёт с телескопа.|Use it on a probe pad. Needs a plasma rod and the telescope's figures.|Клацніть ним по майданчику. Потрібні плазмовий стрижень і розрахунок із телескопа.
item.pocketsun.spore_bulb.tip|Полна кислорода: съешьте, и в баллонах прибавится 45 секунд|Full of oxygen: eat it for 45 seconds of air|Повна кисню: з'їжте, і в балонах додасться 45 секунд
item.pocketsun.jovian_upgrade|Галилеев набор улучшения|Galilean Upgrade Kit|Галілеїв набір поліпшення
item.pocketsun.jovian_upgrade.tip|Улучшает инструмент из солнечной стали на кузнечном столе|Upgrades a solar steel tool at a smithing table|Поліпшує інструмент із сонячної сталі на ковальському столі
item.pocketsun.jovian_pickaxe|Галилеева кирка|Galilean Pickaxe|Галілеєва кирка
item.pocketsun.jovian_pickaxe.tip|Выбирает жилу до 28 блоков и плавит руду. Крадётесь: один сырой блок.|Takes a vein of up to 28 blocks and smelts it. Sneak for one raw block.|Вибирає жилу до 28 блоків і плавить руду. Крадетеся: один сирий блок.
item.pocketsun.jovian_axe|Галилеев топор|Galilean Axe|Галілеєва сокира
item.pocketsun.jovian_shovel|Галилеева лопата|Galilean Shovel|Галілеєва лопата
item.pocketsun.jovian_sword|Галилеев клинок|Galilean Blade|Галілеїв клинок
item.pocketsun.jovian_sword.tip|Поджигает того, кого ударил|Sets its target on fire|Підпалює того, кого вдарив
item.pocketsun.jovian_suit_helmet|Йовиевый шлем|Jovian Helmet|Йовієвий шолом
item.pocketsun.jovian_suit_chestplate|Йовиевый скафандр|Jovian Suit|Йовієвий скафандр
item.pocketsun.jovian_suit_leggings|Йовиевые штаны|Jovian Leggings|Йовієві штани
item.pocketsun.jovian_suit_boots|Йовиевые ботинки|Jovian Boots|Йовієві черевики
item.pocketsun.ice_tardigrade_spawn_egg|Яйцо призыва: ледяная тихоходка|Ice Tardigrade Spawn Egg|Яйце виклику: крижана тихохідка
entity.pocketsun.ice_tardigrade|Ледяная тихоходка|Ice Tardigrade|Крижана тихохідка
pocketsun.suit4.air|Воздуха на сорок пять минут|Forty-five minutes of air|Повітря на сорок п'ять хвилин
pocketsun.suit4.shield|Полный комплект держит радиацию Юпитера вчетверо дольше третьего уровня|A full set resists Jupiter's radiation four times longer than tier 3|Повний комплект тримає радіацію Юпітера вчетверо довше за третій рівень
biome.pocketsun.ceres_plains|Равнины Цереры|Plains of Ceres|Рівнини Церери
biome.pocketsun.occator|Кратер Оккатор|Occator Crater|Кратер Оккатор
biome.pocketsun.ahuna_mons|Гора Ахуна|Ahuna Mons|Гора Ахуна
biome.pocketsun.io_plains|Серные равнины|Sulfur Plains|Сірчані рівнини
biome.pocketsun.io_rings|Красные кольца|Red Rings|Червоні кільця
biome.pocketsun.io_frost|Поля инея|Frost Fields|Поля інею
biome.pocketsun.io_patera|Лавовая патера|Lava Patera|Лавова патера
biome.pocketsun.europa_plains|Ледяные равнины|Ice Plains|Крижані рівнини
biome.pocketsun.europa_lineae|Рыжие гряды|Rust Ridges|Руді гряди
biome.pocketsun.europa_chaos|Хаос Европы|Europa Chaos|Хаос Європи
biome.pocketsun.europa_rift|Тонкий лёд|Thin Ice|Тонкий лід
biome.pocketsun.ganymede_dark|Тёмные земли|Dark Terrain|Темні землі
biome.pocketsun.ganymede_grooves|Борозды|Grooved Terrain|Борозни
biome.pocketsun.ganymede_peaks|Горы Ганимеда|Mountains of Ganymede|Гори Ганімеда
biome.pocketsun.callisto_plains|Поля кратеров|Cratered Plains|Поля кратерів
biome.pocketsun.callisto_spires|Ледяные шпили|Ice Spires|Крижані шпилі
biome.pocketsun.valhalla|Вальхалла|Valhalla|Вальгалла
pocketsun.body.ceres|Церера|Ceres|Церера
pocketsun.body.ceres.about|Самый большой камень пояса. Соль для криожидкости.|The largest rock of the belt. Salt for cryofluid.|Найбільший камінь поясу. Сіль для кріорідини.
pocketsun.body.io|Ио|Io|Іо
pocketsun.body.io.about|Сера и вулканы. Осмий. Сильнейшая радиация.|Sulfur and volcanoes. Osmium. The harshest radiation.|Сірка й вулкани. Осмій. Найсильніша радіація.
pocketsun.body.europa|Европа|Europa|Європа
pocketsun.body.europa.about|Лёд, под ним океан. Родий на дне.|Ice with an ocean beneath. Rhodium on the seafloor.|Лід, під ним океан. Родій на дні.
pocketsun.body.ganymede|Ганимед|Ganymede|Ганімед
pocketsun.body.ganymede.about|Самый большой спутник. Неодим, в горах живёт мох.|The largest moon. Neodymium, and moss in the mountains.|Найбільший супутник. Неодим, у горах живе мох.
pocketsun.body.callisto|Каллисто|Callisto|Каллісто
pocketsun.body.callisto.about|Радиации нет. Палладий и чистое небо для телескопа.|No radiation. Palladium and a clear sky for the telescope.|Радіації немає. Паладій і чисте небо для телескопа.
pocketsun.ceres.title|Церера|Ceres|Церера
pocketsun.ceres.title.sub|Солнце отсюда размером с искру|From here the Sun is the size of a spark|Сонце звідси завбільшки з іскру
pocketsun.io.title|Ио|Io|Іо
pocketsun.io.title.sub|Здесь всё время что-то извергается|Something here is always erupting|Тут увесь час щось вивергається
pocketsun.europa.title|Европа|Europa|Європа
pocketsun.europa.title.sub|Под ногами целый океан|There is a whole ocean under your feet|Під ногами цілий океан
pocketsun.ganymede.title|Ганимед|Ganymede|Ганімед
pocketsun.ganymede.title.sub|Спутник крупнее Меркурия|A moon larger than Mercury|Супутник більший за Меркурій
pocketsun.callisto.title|Каллисто|Callisto|Каллісто
pocketsun.callisto.title.sub|Самая старая поверхность, какую вы видели|The oldest surface you have ever seen|Найстаріша поверхня, яку ви бачили
pocketsun.flight.near.belt|Пояс и Церера|The belt and Ceres|Пояс і Церера
pocketsun.flight.near.jupiter|Юпитер и спутники|Jupiter and its moons|Юпітер і супутники
pocketsun.flight.fromjupiter|Отсюда летают в пояс, на Цереру и на спутники Юпитера|From here you can reach the belt, Ceres and Jupiter's moons|Звідси літають у пояс, на Цереру та на супутники Юпітера
pocketsun.flight.frombelt|Отсюда летают на Марс, на Цереру или в пояс и к Юпитеру|From here you can reach Mars, Ceres or the belt, and Jupiter|Звідси літають на Марс, на Цереру або в пояс і до Юпітера
pocketsun.flight.frommoon|Со спутника летают к Юпитеру и на другие его спутники|From a moon you can reach Jupiter and its other moons|Із супутника літають до Юпітера та на інші його супутники
pocketsun.flight.viajupiter|Сначала сядьте на платформу Юпитера|Land on the Jupiter platform first|Спочатку сядьте на платформу Юпітера
pocketsun.flight.viabelt|Отсюда не долететь. Только из пояса или с Цереры.|Out of range from here. Only from the belt or Ceres.|Звідси не долетіти. Лише з поясу або з Церери.
pocketsun.flight.saturn|Ракета готова, посадка будет в следующей главе|The rocket is ready, the landing comes in the next chapter|Ракета готова, посадка буде в наступному розділі
pocketsun.flight.fill4|«+» берёт баллоны, еду и стержни. Плазменный заменяет два обычных.|"+" takes canisters, food and rods. A plasma rod counts as two.|«+» бере балони, їжу та стрижні. Плазмовий замінює два звичайних.
pocketsun.flight.pick5|Выберите спутник. Перелёт короткий, но берите запас и на обратный путь.|Pick a moon. The hop is short, but keep enough for the way back.|Оберіть супутник. Переліт короткий, але беріть запас і на зворотний шлях.
pocketsun.rocket.stage17|Корпус|Hull|Корпус
pocketsun.rocket.stage18|Жизнеобеспечение|Life support|Життєзабезпечення
pocketsun.rocket.stage19|Топливо|Fuel|Паливо
pocketsun.rocket.stage20|Навигация|Navigation|Навігація
pocketsun.rocket.stage17.done|Корпус цвета бури|A hull the colour of storms|Корпус кольору бурі
pocketsun.rocket.stage18.done|Палладий держит воздух|Palladium holds the air|Паладій тримає повітря
pocketsun.rocket.stage19.done|Звезда в двигателе|A star in the engine|Зірка в двигуні
pocketsun.rocket.stage20.done|Курс на кольца|Course for the rings|Курс на кільця
pocketsun.beyond5.1|Ракета пятого уровня готова. В ней горит то же, что и в звёздах.|The tier 5 rocket is ready. It burns what the stars burn.|Ракета п'ятого рівня готова. У ній горить те саме, що й у зірках.
pocketsun.beyond5.2|За Юпитером видны кольца. Зонд там уже был.|Beyond Jupiter the rings are in sight. The probe has already been there.|За Юпітером видно кільця. Зонд там уже був.
pocketsun.beyond5.title|КУРС НА САТУРН|COURSE FOR SATURN|КУРС НА САТУРН
pocketsun.beyond5.end|Посадка появится в следующей главе|The landing comes in the next chapter|Посадка з'явиться в наступному розділі
pocketsun.jupiter.storm|Красный смерч|The Red Tornado|Червоний смерч
pocketsun.jupiter.storm.sub|Подойдёт через минуту. Пригнитесь или уйдите под крышу.|One minute away. Crouch or get under a roof.|Підійде за хвилину. Пригніться або сховайтеся під дах.
pocketsun.jupiter.storm.over|Красный смерч ушёл|The red tornado has passed|Червоний смерч пішов
pocketsun.scoop.2|Работает только на Юпитере|Works only on Jupiter|Працює лише на Юпітері
pocketsun.scoop.3|Рядом нет открытого воздуха|No open air next to it|Поруч немає відкритого повітря
pocketsun.laser.1|Линз: %s. Расход %s FE/т|Lenses: %s. Uses %s FE/t|Лінз: %s. Витрата %s FE/т
pocketsun.laser.2|Работает только на Юпитере|Works only on Jupiter|Працює лише на Юпітері
pocketsun.laser.3|Повесьте под буром линзы|Hang lenses under the drill|Повісьте під буром лінзи
pocketsun.laser.4|Луч во что-то упирается|Something blocks the beam|Промінь у щось упирається
pocketsun.laser.5|Нужна криожидкость|Needs cryofluid|Потрібна кріорідина
pocketsun.scope.0|Путь к Сатурну рассчитан|The path to Saturn is plotted|Шлях до Сатурна розраховано
pocketsun.scope.1|Готов к наблюдению|Ready to observe|Готовий до спостереження
pocketsun.scope.2|Нужно небо Цереры, Ганимеда или Каллисто|Needs the sky of Ceres, Ganymede or Callisto|Потрібне небо Церери, Ганімеда або Каллісто
pocketsun.scope.3|Небо над ним закрыто|The sky above it is blocked|Небо над ним закрите
pocketsun.scope.4|Дождитесь ночи|Wait for night|Дочекайтеся ночі
pocketsun.scope.5|Нужно 20000 FE|Needs 20000 FE|Потрібно 20000 FE
pocketsun.scope.6|Нужна криожидкость|Needs cryofluid|Потрібна кріорідина
pocketsun.scope.look|Смотреть|Observe|Дивитися
pocketsun.scope.focus|Резкость|Focus|Різкість
pocketsun.scope.step|Наблюдение %s из %s|Observation %s of %s|Спостереження %s з %s
pocketsun.scope.help|Мышь ведёт трубу, колесо или W и S наводят резкость. Держите цель в кольце.|The mouse moves the tube, the wheel or W and S focus. Keep the target in the ring.|Миша веде трубу, коліщатко або W і S наводять різкість. Тримайте ціль у кільці.
pocketsun.scope.hold|Держите, снимок идёт|Hold it, exposing|Тримайте, знімок триває
pocketsun.scope.target.0|Сатурн|Saturn|Сатурн
pocketsun.scope.target.1|Кольца|The rings|Кільця
pocketsun.scope.target.2|Титан|Titan|Титан
pocketsun.scope.target.3|Энцелад|Enceladus|Енцелад
pocketsun.scope.found.0|Планета легче воды. Если бы нашёлся такой океан, она бы в нём плавала.|A planet lighter than water. Given a large enough ocean, it would float.|Планета легша за воду. Якби знайшовся такий океан, вона б у ньому плавала.
pocketsun.scope.found.1|Кольца из льдинок и пыли. Среди них блестят кристаллы, которых нет больше нигде.|Rings of ice and dust. Crystals found nowhere else glint among them.|Кільця з крижинок і пилу. Серед них блищать кристали, яких більше ніде немає.
pocketsun.scope.found.2|Титан закрыт туманом. Под ним моря, но не из воды.|Titan is wrapped in haze. There are seas beneath it, but not of water.|Титан закритий туманом. Під ним моря, але не з води.
pocketsun.scope.found.3|Гейзеры Энцелада бросают лёд прямо в кольца. Окно для зонда найдено.|The geysers of Enceladus throw ice straight into the rings. The probe has its window.|Гейзери Енцелада кидають лід просто в кільця. Вікно для зонда знайдено.
pocketsun.scope.done|Путь к Сатурну рассчитан. Теперь туда можно послать зонд.|The path to Saturn is plotted. A probe can be sent now.|Шлях до Сатурна розраховано. Тепер туди можна послати зонд.
pocketsun.probe.blind|Путь не рассчитан: нужны четыре наблюдения в телескоп|No path plotted: four telescope observations are needed|Шлях не розраховано: потрібні чотири спостереження в телескоп
pocketsun.probe.far|Отсюда не добросить. Запускайте из пояса или дальше.|Too far from here. Launch from the belt or beyond.|Звідси не докинути. Запускайте з поясу або далі.
pocketsun.probe.sky|Над площадкой должно быть открытое небо|The pad needs open sky above|Над майданчиком має бути відкрите небо
pocketsun.probe.fuel|Нужен плазменный стержень|Needs a plasma rod|Потрібен плазмовий стрижень
pocketsun.probe.go|Зонд ушёл к Сатурну. Вернётся через 20 минут.|The probe is off to Saturn. It returns in 20 minutes.|Зонд пішов до Сатурна. Повернеться за 20 хвилин.
pocketsun.probe.empty|Площадка пуста. Щёлкните по ней зондом.|The pad is empty. Use a probe on it.|Майданчик порожній. Клацніть по ньому зондом.
pocketsun.probe.wait|Зонд вернётся через %s|The probe returns in %s|Зонд повернеться за %s
pocketsun.probe.home|Зонд вернулся. Кристаллов Сатурна: %s|The probe is back. Saturn crystals: %s|Зонд повернувся. Кристалів Сатурна: %s
pocketsun.guide.group.jovian|Юпитер и спутники|Jupiter and its moons|Юпітер і супутники
pocketsun.journal.tab.jovian|Юпитер|Jupiter|Юпітер""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
# журнал: ключ|название берётся из биома или задаётся|рассказ
for l in """ceres_plains||Серая пыль и тысячи мелких кратеров. Прыжок здесь длится пять секунд.|Grey dust and thousands of small craters. A jump here lasts five seconds.|Сірий пил і тисячі дрібних кратерів. Стрибок тут триває п'ять секунд.
occator||Белые пятна видно из космоса. Это соль: её вынес рассол из глубины.|The white spots are visible from space. It is salt, carried up by brine from below.|Білі плями видно з космосу. Це сіль: її виніс розсіл із глибини.
ahuna_mons||Одинокая гора из льда и соли. Её выдавило снизу, как пасту из тюбика.|A lone mountain of ice and salt, squeezed up from below like toothpaste.|Самотня гора з льоду й солі. Її видавило знизу, як пасту з тюбика.
io_plains||Кратеров нет ни одного: вулканы засыпают их серой быстрее, чем они появляются.|Not a single crater: volcanoes bury them in sulfur faster than they form.|Кратерів немає жодного: вулкани засипають їх сіркою швидше, ніж вони з'являються.
io_rings||Красный круг вокруг патеры: сера, остывшая на лету.|A red circle around a patera: sulfur that cooled in flight.|Червоне коло навколо патери: сірка, що охолола на льоту.
io_frost||Сернистый газ замёрз и лёг снегом.|Sulfur dioxide froze and settled as snow.|Сірчистий газ замерз і ліг снігом.
io_patera||Озеро лавы с чёрной коркой. Подходите с наветренной стороны.|A lake of lava under a black crust. Approach upwind.|Озеро лави з чорною кіркою. Підходьте з навітряного боку.
europa_plains||Самая гладкая поверхность в Солнечной системе.|The smoothest surface in the Solar System.|Найгладкіша поверхня в Сонячній системі.
europa_lineae||Двойные гряды тянутся за горизонт. Рыжей их делает соль из океана.|Double ridges run over the horizon. Ocean salt turns them rust red.|Подвійні гряди тягнуться за обрій. Рудими їх робить сіль з океану.
europa_chaos||Льдины раскололись, повернулись и вмёрзли снова.|Ice blocks that broke, turned and froze in again.|Крижини розкололися, повернулися й вмерзли знову.
europa_rift||Лёд здесь всего несколько блоков. Самый короткий путь к воде.|The ice is only a few blocks thick here. The shortest way to the water.|Лід тут лише кілька блоків. Найкоротший шлях до води.
europa_ocean|Океан Европы;Ocean of Europa;Океан Європи|Темно и тихо. На дне дымят трубы, вокруг них краснеет родий.|Dark and quiet. Chimneys smoke on the floor, rhodium blushes around them.|Темно й тихо. На дні димлять труби, навколо них червоніє родій.
ganymede_dark||Тёмной половине четыре миллиарда лет.|The dark half is four billion years old.|Темній половині чотири мільярди років.
ganymede_grooves||Ровные борозды: кору растянуло, как меха гармони.|Even grooves: the crust was stretched like an accordion.|Рівні борозни: кору розтягнуло, як міхи гармоні.
ganymede_peaks||По разломам под горами поднимается тёплая вода. Поэтому жизнь ищите здесь.|Warm water rises along faults under the mountains. Look for life here.|По розломах під горами піднімається тепла вода. Тому життя шукайте тут.
callisto_plains||Кратер на кратере. С тех пор здесь ничего не менялось.|Crater upon crater. Nothing has changed here since.|Кратер на кратері. Відтоді тут нічого не змінювалося.
callisto_spires||Лёд испарялся вокруг, а под камнями остались шпили.|The ice around evaporated, leaving spires under the stones.|Лід навколо випаровувався, а під каменями лишилися шпилі.
valhalla||Кольца хребтов вокруг светлой середины: след удара размером с континент.|Rings of ridges around a bright centre: the scar of a continent-sized impact.|Кільця хребтів навколо світлої середини: слід удару розміром із континент.
ice_grotto|Ледяной грот;Ice Grotto;Крижаний грот|Мох, ростки и тихоходки величиной с кошку. Сложнее никто не вырос.|Moss, sprouts and tardigrades the size of a cat. Nothing more complex ever grew.|Мох, паростки й тихохідки завбільшки з кота. Складнішим ніхто не виріс.
red_storm|Красный смерч;The Red Tornado;Червоний смерч|Большое Красное Пятно вблизи. Рядом с ним бежит малое.|The Great Red Spot up close. A smaller one runs beside it.|Велика Червона Пляма зблизька. Поруч із нею біжить мала.""".split("\n"):
    k, nm, *v = l.split("|"); assert len(v) == 3, l; T["pocketsun.journal."+k] = nm.split(";") if nm else T["biome.pocketsun."+k]; T[f"pocketsun.journal.{k}.text"] = v
for l in """ceres|Карликовая планета|Dwarf Planet|Карликова планета|Сядьте на Цереру|Land on Ceres|Сядьте на Цереру
occator|Свет в кратере|Light in the Crater|Світло в кратері|Дойдите до белого купола в кратере Оккатор|Reach the white dome in Occator crater|Дійдіть до білого купола в кратері Оккатор
gas|Ловец бури|Storm Catcher|Ловець бурі|Наберите баллон газа Юпитера|Fill a cylinder with Jovian gas|Наберіть балон газу Юпітера
metallic|Газ стал металлом|Gas Into Metal|Газ став металом|Сожмите водород в алмазном прессе|Crush hydrogen in a diamond press|Стисніть водень в алмазному пресі
plasma_rod|Новое поколение|Next Generation|Нове покоління|Получите плазменный стержень|Make a plasma rod|Отримайте плазмовий стрижень
red_storm|Око Юпитера|Eye of Jupiter|Око Юпітера|Встретьте красный смерч на платформе|Meet the red tornado on the platform|Зустріньте червоний смерч на платформі
io|Мир серы|World of Sulfur|Світ сірки|Сядьте на Ио|Land on Io|Сядьте на Іо
patera|Край котла|Edge of the Cauldron|Край казана|Спуститесь к лавовому озеру Ио|Go down to a lava lake on Io|Спустіться до лавового озера Іо
europa|Скорлупа|The Shell|Шкаралупа|Сядьте на Европу|Land on Europa|Сядьте на Європу
europa_ocean|Подо льдом|Under the Ice|Під кригою|Погрузитесь в океан Европы|Dive into Europa's ocean|Пориньте в океан Європи
ganymede|Самый большой|The Largest|Найбільший|Сядьте на Ганимед|Land on Ganymede|Сядьте на Ганімед
callisto|Старое лицо|An Old Face|Старе обличчя|Сядьте на Каллисто|Land on Callisto|Сядьте на Каллісто
valhalla|Врата Вальхаллы|Gates of Valhalla|Брама Вальгалли|Дойдите до середины колец на Каллисто|Reach the centre of the rings on Callisto|Дійдіть до середини кілець на Каллісто
simple_life|Не одни|Not Alone|Не самі|Найдите живой мох в горах Ганимеда или Каллисто|Find living moss in the mountains of Ganymede or Callisto|Знайдіть живий мох у горах Ганімеда або Каллісто
galilean|Сплав двух лун|Alloy of Two Moons|Сплав двох лун|Сплавьте осмий с Ио и родий с Европы|Alloy osmium from Io with rhodium from Europa|Сплавте осмій з Іо й родій з Європи
jovian_tools|Две кромки|Twin Edges|Дві крайки|Улучшите кирку до галилеевой|Upgrade a pickaxe to Galilean|Поліпште кирку до галілеєвої
laser|Луч вниз|Beam Downward|Промінь униз|Поднимите добычу лазерным буром|Bring something up with a laser drill|Підніміть здобич лазерним буром
core_fragment|До самого ядра|To the Very Core|До самого ядра|Достаньте осколок ядра Юпитера|Obtain a fragment of Jupiter's core|Дістаньте уламок ядра Юпітера
suit4|Кожа Юпитера|Skin of Jupiter|Шкіра Юпітера|Соберите полный йовиевый скафандр|Assemble a full Jovian suit|Зберіть повний йовієвий скафандр
fusion|Своё солнце|A Sun of Your Own|Власне сонце|Соберите термоядерный реактор|Build a fusion reactor|Зберіть термоядерний реактор
telescope|Первый свет|First Light|Перше світло|Сделайте наблюдение в телескоп|Make an observation with the telescope|Зробіть спостереження в телескоп
saturn_window|Окно к кольцам|Window to the Rings|Вікно до кілець|Проведите все четыре наблюдения|Complete all four observations|Проведіть усі чотири спостереження
saturn_probe|Гонец|The Messenger|Гінець|Отправьте зонд к Сатурну|Send a probe to Saturn|Відправте зонд до Сатурна
saturn_crystal|Кусочек колец|A Piece of the Rings|Шматочок кілець|Заберите кристаллы Сатурна у вернувшегося зонда|Collect Saturn crystals from a returned probe|Заберіть кристали Сатурна у зонда, що повернувся
fusion_rod|Топливо звёзд|Fuel of the Stars|Паливо зірок|Получите термоядерный стержень|Make a fusion rod|Отримайте термоядерний стрижень
rocket5|К властелину колец|To the Ringed Giant|До володаря кілець|Соберите ракету пятого уровня|Build the tier 5 rocket|Зберіть ракету п'ятого рівня""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 6, l; T["advancement.pocketsun."+k] = v[:3]; T[f"advancement.pocketsun.{k}.desc"] = v[3:]
G = """#48|Газ и новое топливо|Gas and new fuel|Газ і нове паливо
Поставьте на платформе газозаборник и положите в него пустые баллоны.|Place a gas scoop on the platform and load it with empty cylinders.|Поставте на платформі газозабірник і покладіть у нього порожні балони.
Разделитель даёт из каждого баллона два водорода, из каждого второго аммиак, из каждого третьего гелий-3.|A separator yields two hydrogen per cylinder, ammonia from every second and helium-3 from every third.|Розділювач дає з кожного балона два водні, з кожного другого аміак, з кожного третього гелій-3.
Алмазный пресс сжимает четыре водорода в металлический. Одного алмаза хватает на восемь раз.|A diamond press crushes four hydrogen into metallic hydrogen. One diamond lasts eight presses.|Алмазний прес стискає чотири водні в металевий. Одного алмазу вистачає на вісім разів.
Синтезатор: металлический водород и гелий-3 дают плазменный стержень, половину бака ракеты.|Synthesizer: metallic hydrogen and helium-3 make a plasma rod, half a rocket tank.|Синтезатор: металевий водень і гелій-3 дають плазмовий стрижень, половину бака ракети.
Энергия: ветряк здесь работает в полную силу, позже реактор на гелии-3 и водороде даёт 480 FE/т.|Power: wind turbines run at full strength here; later a reactor burning helium-3 and hydrogen gives 480 FE/t.|Енергія: вітряк тут працює на повну силу, згодом реактор на гелії-3 та водні дає 480 FE/т.
#49|Лазерный бур|Laser drill|Лазерний бур
Ставится на краю платформы: ниже него до самых облаков не должно быть блоков.|It goes on the edge of the platform: there must be no blocks below it, right down to the clouds.|Ставиться на краю платформи: нижче за нього до самих хмар не повинно бути блоків.
Под буром повесьте цепочкой от одной до шести линз. С каждой он быстрее, но берёт больше энергии.|Hang one to six lenses in a chain under the drill. Each makes it faster and hungrier.|Під буром повісьте ланцюжком від однієї до шести лінз. З кожною він швидший, але бере більше енергії.
Одна криожидкость на шесть выстрелов. Её делает криостат: аммиак и соль Цереры или криоростки.|One cryofluid per six shots. A cryostat makes it from ammonia and Ceres salt or cryo sprouts.|Одна кріорідина на шість пострілів. Її робить кріостат: аміак і сіль Церери або кріопаростки.
С трёх линз луч достаёт до ядра: осколок ядра нужен для йовия. Чем больше линз, тем чаще.|From three lenses the beam reaches the core: its fragments make jovium. More lenses, more fragments.|Від трьох лінз промінь дістає до ядра: уламок ядра потрібен для йовію. Що більше лінз, то частіше.
Добычу бур сам кладёт в соседний сундук.|The drill puts its yield into an adjacent chest.|Здобич бур сам кладе в сусідню скриню.
#50|Красный смерч|The red tornado|Червоний смерч
На горизонте всегда стоят два красных смерча, большой и малый.|Two red tornadoes always stand on the horizon, a large one and a small one.|На обрії завжди стоять два червоні смерчі, великий і малий.
Раз в 15-25 минут большой подходит к платформе на две минуты. Предупреждение приходит за минуту.|Every 15 to 25 minutes the large one passes the platform for two minutes. You get a minute's warning.|Раз на 15-25 хвилин великий підходить до платформи на дві хвилини. Попередження приходить за хвилину.
Ветер сносит с палубы. Пригнитесь, зайдите под крышу или в ракету.|The wind pushes you off the deck. Crouch, get under a roof or into the rocket.|Вітер зносить із палуби. Пригніться, зайдіть під дах або в ракету.
Газозаборники в это время качают втрое быстрее.|Gas scoops run three times faster meanwhile.|Газозабірники в цей час качають утричі швидше.
#51|Церера|Ceres|Церера
Самый большой камень пояса. Летают с Марса, из пояса и от Юпитера. Радиации нет.|The largest rock of the belt. Reached from Mars, the belt and Jupiter. No radiation.|Найбільший камінь поясу. Літають із Марса, з поясу та від Юпітера. Радіації немає.
Белые пятна в кратере Оккатор, к северо-востоку от начала координат, это яркая соль для криостата.|The white spots in Occator crater, north-east of the world origin, are bright salt for the cryostat.|Білі плями в кратері Оккатор, на північний схід від початку координат, це яскрава сіль для кріостата.
Солнце отсюда маленькое, а Юпитер виден почти всегда. Ночью рядом с ним видны и четыре спутника.|The Sun is small from here, and Jupiter is almost always up. At night its four moons show beside it.|Сонце звідси маленьке, а Юпітер видно майже завжди. Уночі поруч із ним видно й чотири супутники.
#52|Ио и Европа|Io and Europa|Іо та Європа
На спутники летают с платформы Юпитера и друг с друга, перелёт тратит 6% запасов.|Moons are reached from the Jupiter platform and from each other, a hop costs 6% of supplies.|На супутники літають із платформи Юпітера та один з одного, переліт витрачає 6% запасів.
Ио: осмий в чёрной породе и в горах. Радиация здесь в 2,6 раза сильнее, чем у Юпитера, прячьтесь под камень.|Io: osmium in the black rock and mountains. Radiation is 2.6 times Jupiter's, so shelter under rock.|Іо: осмій у чорній породі та в горах. Радіація тут у 2,6 раза сильніша, ніж біля Юпітера, ховайтеся під камінь.
Европа: пробейте лёд там, где он тонкий, и плывите ко дну. Под водой радиации нет.|Europa: break through where the ice is thin and swim down. There is no radiation under water.|Європа: пробийте лід там, де він тонкий, і пливіть до дна. Під водою радіації немає.
Родий лежит на дне, больше всего его вокруг дымящих труб.|Rhodium lies on the seafloor, most of it around the smoking chimneys.|Родій лежить на дні, найбільше його навколо труб, що димлять.
Все четыре руды берёт только кирка из солнечной стали.|All four ores need a solar steel pickaxe.|Усі чотири руди бере лише кирка із сонячної сталі.
#53|Ганимед, Каллисто и жизнь|Ganymede, Callisto and life|Ганімед, Каллісто та життя
Ганимед: неодим и сияние в небе. Каллисто: палладий и никакой радиации, лучшее место для базы.|Ganymede: neodymium and auroras. Callisto: palladium and no radiation, the best place for a base.|Ганімед: неодим і сяйво в небі. Каллісто: паладій і жодної радіації, найкраще місце для бази.
Под горами по разломам поднимается тёплая вода. В гротах растут криомох, ростки и споровые луковицы.|Warm water rises along faults under the mountains. Cryo moss, sprouts and spore bulbs grow in the grottoes.|Під горами по розломах піднімається тепла вода. У гротах ростуть кріомох, паростки та спорові цибулини.
Мох у воды сам выращивает новые ростки: заберите его на базу. Ростки годятся в пищу и как рационы для ракеты.|Moss near water grows new sprouts by itself, so take it to your base. Sprouts are food and rocket rations.|Мох біля води сам вирощує нові паростки: заберіть його на базу. Паростки годяться в їжу та як раціони для ракети.
#54|Сплавы спутников|Alloys of the moons|Сплави супутників
Плазменная печь греет водородом. Осмий и родий дают галилеев сплав, неодим и палладий магнитный.|The plasma furnace burns hydrogen. Osmium and rhodium make Galilean alloy, neodymium and palladium make magnet alloy.|Плазмова піч гріє воднем. Осмій і родій дають галілеїв сплав, неодим і паладій магнітний.
Осколок ядра и галилеев сплав дают йовий для скафандра 4 уровня и ракеты 5 уровня.|A core fragment and Galilean alloy make jovium for the tier 4 suit and the tier 5 rocket.|Уламок ядра та галілеїв сплав дають йовій для скафандра 4 рівня та ракети 5 рівня.
Галилеева кирка выбирает жилу до 28 блоков. Йовиевый скафандр держит радиацию вчетверо дольше.|The Galilean pickaxe takes veins of up to 28 blocks. The Jovian suit resists radiation four times longer.|Галілеєва кирка вибирає жилу до 28 блоків. Йовієвий скафандр тримає радіацію вчетверо довше.
#55|Телескоп|Telescope|Телескоп
Поставьте его под открытым небом Цереры, Ганимеда или Каллисто. Наблюдают ночью.|Place it under the open sky of Ceres, Ganymede or Callisto. Observe at night.|Поставте його просто неба на Церері, Ганімеді або Каллісто. Спостерігають уночі.
Каждое наблюдение стоит 20000 FE и одну криожидкость.|Each observation costs 20000 FE and one cryofluid.|Кожне спостереження коштує 20000 FE та одну кріорідину.
Мышью держите цель в кольце, колесом наводите резкость, пока не замкнётся дуга.|Keep the target in the ring with the mouse and focus with the wheel until the arc closes.|Мишею тримайте ціль у кільці, коліщатком наводьте різкість, доки не замкнеться дуга.
Сатурн, кольца, Титан, Энцелад: после четвёртого снимка путь к Сатурну рассчитан.|Saturn, its rings, Titan, Enceladus: after the fourth exposure the path to Saturn is plotted.|Сатурн, кільця, Титан, Енцелад: після четвертого знімка шлях до Сатурна розраховано.
#56|Зонд к Сатурну|Saturn probe|Зонд до Сатурна
Площадку ставят в поясе или дальше, под открытым небом. Щёлкните по ней зондом, один плазменный стержень уйдёт на заправку.|The pad goes in the belt or beyond, under open sky. Use the probe on it; one plasma rod is spent as fuel.|Майданчик ставлять у поясі або далі, просто неба. Клацніть по ньому зондом, один плазмовий стрижень піде на заправку.
Через 20 минут зонд вернётся сам и привезёт от трёх до пяти кристаллов. Ждать рядом не нужно.|In 20 minutes the probe returns by itself with three to five crystals. No need to wait nearby.|За 20 хвилин зонд повернеться сам і привезе від трьох до п'яти кристалів. Чекати поруч не потрібно.
Зонд многоразовый. Площадок может быть несколько.|The probe is reusable, and you can have several pads.|Зонд багаторазовий. Майданчиків може бути кілька.
#57|Ракета пятого уровня|Tier 5 rocket|Ракета п'ятого рівня
Синтезатор с кристаллом Сатурна делает термоядерный стержень. Для ракеты их нужно восемь.|With a Saturn crystal the synthesizer makes a fusion rod. The rocket needs eight.|Синтезатор із кристалом Сатурна робить термоядерний стрижень. Для ракети їх потрібно вісім.
Собирают её там же, где и прежние: у пульта на Марсе.|It is assembled where the others were: at the console on Mars.|Збирають її там само, де й попередні: біля пульта на Марсі.
Перелёты стоят втрое дешевле, чем первой ракете. Сатурн откроется в следующей главе.|Flights cost a third of what the first rocket paid. Saturn opens in the next chapter.|Перельоти коштують утричі дешевше, ніж першій ракеті. Сатурн відкриється в наступному розділі.""".split("\n")
pages = {}
for l in G:
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()})
    json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang23", len(T))
