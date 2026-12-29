"""Тексты 8.0.0: Энцелад, Уран, Нептун и их спутники, усилители, «Наутилус», седьмой уровень. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.enceladus_ice|Лёд Энцелада|Enceladus Ice|Лід Енцелада
block.pocketsun.enceladus_snow|Снег Энцелада|Enceladus Snow|Сніг Енцелада
block.pocketsun.enceladus_rock|Порода Энцелада|Enceladus Rock|Порода Енцелада
block.pocketsun.vent_silica|Кремнезём курильщика|Vent Silica|Кремнезем курця
block.pocketsun.tiger_ice|Тигровый лёд|Tiger Ice|Тигровий лід
block.pocketsun.nodule_bed|Дно с конкрециями|Nodule Bed|Дно з конкреціями
block.pocketsun.cryo_geyser|Криогейзер|Cryogeyser|Кріогейзер
block.pocketsun.nitrogen_geyser|Азотный гейзер|Nitrogen Geyser|Азотний гейзер
block.pocketsun.miranda_ice|Лёд Миранды|Miranda Ice|Лід Міранди
block.pocketsun.miranda_frost|Иней Миранды|Miranda Frost|Іній Міранди
block.pocketsun.miranda_ridge_ice|Полосатый лёд Миранды|Miranda Ridge Ice|Смугастий лід Міранди
block.pocketsun.titania_rock|Порода Титании|Titania Rock|Порода Титанії
block.pocketsun.titania_dust|Пыль Титании|Titania Dust|Пил Титанії
block.pocketsun.triton_ice|Дынный лёд Тритона|Triton Cantaloupe Ice|Динний лід Тритона
block.pocketsun.nitrogen_snow|Азотный снег|Nitrogen Snow|Азотний сніг
block.pocketsun.triton_soot|Чёрная сажа Тритона|Triton Soot|Чорна сажа Тритона
block.pocketsun.proteus_rock|Порода Протея|Proteus Rock|Порода Протея
block.pocketsun.proteus_dust|Пыль Протея|Proteus Dust|Пил Протея
block.pocketsun.germanium_ore|Германиевая руда|Germanium Ore|Германієва руда
block.pocketsun.niobium_ore|Ниобиевая руда|Niobium Ore|Ніобієва руда
block.pocketsun.yttrium_ore|Иттриевая руда|Yttrium Ore|Ітрієва руда
block.pocketsun.scandium_ore|Скандиевая руда|Scandium Ore|Скандієва руда
block.pocketsun.vanadium_ore|Ванадиевая руда|Vanadium Ore|Ванадієва руда
block.pocketsun.geyser_station|Гейзерная станция|Geyser Station|Гейзерна станція
block.pocketsun.diamond_catcher|Ловец алмазов|Diamond Catcher|Ловець алмазів
block.pocketsun.field_generator|Магнитный генератор|Magnetic Field Generator|Магнітний генератор
block.pocketsun.particle_collider|Коллайдер|Particle Collider|Колайдер
block.pocketsun.annihilation_reactor|Аннигиляционный реактор|Annihilation Reactor|Анігіляційний реактор
block.pocketsun.energy_vault|Криохранилище энергии|Cryogenic Energy Vault|Кріосховище енергії
block.pocketsun.super_cable|Сверхпроводящий кабель|Superconducting Cable|Надпровідний кабель
block.pocketsun.system_core|Сердце системы|Heart of the System|Серце системи
block.pocketsun.caelium_block|Блок каэлия|Block of Caelium|Блок каелію
block.pocketsun.neptunium_block|Блок нептуния|Block of Neptunium|Блок нептунію
block.pocketsun.skysteel_plating|Обшивка из небесной стали|Skysteel Plating|Обшивка з небесної сталі
block.pocketsun.skysteel_plating_stairs|Ступени из небесной стали|Skysteel Stairs|Сходи з небесної сталі
block.pocketsun.skysteel_plating_slab|Плита из небесной стали|Skysteel Slab|Плита з небесної сталі
block.pocketsun.skysteel_plating_wall|Ограда из небесной стали|Skysteel Wall|Огорожа з небесної сталі
block.pocketsun.skysteel_panel|Панель из небесной стали|Skysteel Panel|Панель з небесної сталі
block.pocketsun.abyssal_plating|Обшивка из глубинного сплава|Abyssal Plating|Обшивка з глибинного сплаву
block.pocketsun.abyssal_plating_stairs|Ступени из глубинного сплава|Abyssal Stairs|Сходи з глибинного сплаву
block.pocketsun.abyssal_plating_slab|Плита из глубинного сплава|Abyssal Slab|Плита з глибинного сплаву
block.pocketsun.abyssal_plating_wall|Ограда из глубинного сплава|Abyssal Wall|Огорожа з глибинного сплаву
item.pocketsun.uranus_gas|Баллон газа Урана|Uranus Gas Cylinder|Балон газу Урана
item.pocketsun.uranus_gas.tip|Газозаборник на платформе Урана. Дейтерий и гелий-3 выходят из каждого баллона.|Gas scoop on the Uranus platform. Every cylinder yields deuterium and helium-3.|Газозабірник на платформі Урана. Дейтерій і гелій-3 виходять із кожного балона.
item.pocketsun.neptune_gas|Баллон газа Нептуна|Neptune Gas Cylinder|Балон газу Нептуна
item.pocketsun.neptune_gas.tip|Самый богатый газ в системе: газозаборник на платформе Нептуна|The richest gas in the system: a gas scoop on the Neptune platform|Найбагатший газ у системі: газозабірник на платформі Нептуна
item.pocketsun.geyser_brine|Баллон рассола Энцелада|Enceladus Brine Cell|Балон розсолу Енцелада
item.pocketsun.geyser_brine.tip|Гейзерная станция на криогейзере Энцелада|A geyser station on a cryogeyser of Enceladus|Гейзерна станція на кріогейзері Енцелада
item.pocketsun.liquid_nitrogen_cell|Баллон жидкого азота|Liquid Nitrogen Cell|Балон рідкого азоту
item.pocketsun.liquid_nitrogen_cell.tip|Гейзерная станция на азотном гейзере Тритона|A geyser station on a nitrogen geyser of Triton|Гейзерна станція на азотному гейзері Тритона
item.pocketsun.superionic_ice|Сверхионный лёд|Superionic Ice|Надіонний лід
item.pocketsun.superionic_ice.tip|Чёрный горячий лёд из недр Урана и Нептуна. Его достаёт лазерный бур.|Hot black ice from the depths of Uranus and Neptune. Raised by a laser drill.|Чорний гарячий лід із надр Урана й Нептуна. Його дістає лазерний бур.
item.pocketsun.storm_diamond|Грозовой алмаз|Storm Diamond|Грозовий алмаз
item.pocketsun.storm_diamond.tip|Ловец алмазов на платформе Урана или Нептуна|Diamond catcher on the Uranus or Neptune platform|Ловець алмазів на платформі Урана або Нептуна
item.pocketsun.caelium_fragment|Осколок каэлия|Caelium Fragment|Уламок каелію
item.pocketsun.caelium_fragment.tip|Лазерный бур над Ураном, от трёх линз|Laser drill above Uranus, three lenses or more|Лазерний бур над Ураном, від трьох лінз
item.pocketsun.neptunium_fragment|Осколок нептуния|Neptunium Fragment|Уламок нептунію
item.pocketsun.neptunium_fragment.tip|Лазерный бур над Нептуном, от трёх линз|Laser drill above Neptune, three lenses or more|Лазерний бур над Нептуном, від трьох лінз
item.pocketsun.superionic_rod|Сверхионный стержень|Superionic Rod|Надіонний стрижень
item.pocketsun.superionic_rod.tip|Топливо седьмого уровня. Варит коллайдер.|Tier 7 fuel, made in a collider.|Паливо сьомого рівня. Варить колайдер.
item.pocketsun.antimatter_cell|Ловушка с антиматерией|Antimatter Trap|Пастка з антиматерією
item.pocketsun.antimatter_cell.tip|Одной хватает реактору на две минуты и 28 миллионов FE|One feeds the reactor for two minutes and 28 million FE|Однієї вистачає реактору на дві хвилини й 28 мільйонів FE
item.pocketsun.sea_nodule|Донная конкреция|Sea Nodule|Донна конкреція
item.pocketsun.sea_nodule.tip|Лежит на дне озёр Титана и подлёдных океанов. «Наутилус» собирает её сам.|Found on the beds of Titan's lakes and the hidden oceans. The Nautilus gathers it by itself.|Лежить на дні озер Титана й підлідних океанів. «Наутилус» збирає її сам.
item.pocketsun.raw_germanium|Сырой германий|Raw Germanium|Сирий германій
item.pocketsun.raw_niobium|Сырой ниобий|Raw Niobium|Сирий ніобій
item.pocketsun.raw_yttrium|Сырой иттрий|Raw Yttrium|Сирий ітрій
item.pocketsun.raw_scandium|Сырой скандий|Raw Scandium|Сирий скандій
item.pocketsun.raw_vanadium|Сырой ванадий|Raw Vanadium|Сирий ванадій
item.pocketsun.germanium_ingot|Слиток германия|Germanium Ingot|Злиток германію
item.pocketsun.niobium_ingot|Слиток ниобия|Niobium Ingot|Злиток ніобію
item.pocketsun.yttrium_ingot|Слиток иттрия|Yttrium Ingot|Злиток ітрію
item.pocketsun.scandium_ingot|Слиток скандия|Scandium Ingot|Злиток скандію
item.pocketsun.vanadium_ingot|Слиток ванадия|Vanadium Ingot|Злиток ванадію
item.pocketsun.biopolymer|Биополимер|Biopolymer|Біополімер
item.pocketsun.cryoconductor_ingot|Слиток криопроводника|Cryoconductor Ingot|Злиток кріопровідника
item.pocketsun.skysteel_ingot|Слиток небесной стали|Skysteel Ingot|Злиток небесної сталі
item.pocketsun.skysteel_plate|Пластина небесной стали|Skysteel Plate|Пластина небесної сталі
item.pocketsun.caelium_ingot|Слиток каэлия|Caelium Ingot|Злиток каелію
item.pocketsun.abyssal_ingot|Слиток глубинного сплава|Abyssal Ingot|Злиток глибинного сплаву
item.pocketsun.neptunium_ingot|Слиток нептуния|Neptunium Ingot|Злиток нептунію
item.pocketsun.skysteel_fin|Небесный стабилизатор|Skysteel Fin|Небесний стабілізатор
item.pocketsun.skysteel_nose_cone|Небесный обтекатель|Skysteel Nose Cone|Небесний обтічник
item.pocketsun.biopolymer_filter|Живой фильтр|Biopolymer Filter|Живий фільтр
item.pocketsun.superionic_engine|Сверхионный двигатель|Superionic Engine|Надіонний двигун
item.pocketsun.cryoconductor_tank|Криопроводящий бак|Cryoconductor Tank|Кріопровідний бак
item.pocketsun.neptune_navigation_core|Навигационное ядро Нептуна|Neptune Navigation Core|Навігаційне ядро Нептуна
item.pocketsun.caelian_upgrade|Набор небесного улучшения|Caelian Upgrade Kit|Набір небесного поліпшення
item.pocketsun.caelian_upgrade.tip|Улучшает инструмент Кроноса на кузнечном столе|Upgrades a Kronian tool at a smithing table|Поліпшує інструмент Кроноса на ковальському столі
item.pocketsun.caelian_pickaxe|Небесная кирка|Caelian Pickaxe|Небесна кирка
item.pocketsun.caelian_pickaxe.tip|Выбирает жилу до 64 блоков и плавит руду. Крадётесь: один сырой блок.|Takes a vein of up to 64 blocks and smelts it. Sneak for one raw block.|Вибирає жилу до 64 блоків і плавить руду. Крадетеся: один сирий блок.
item.pocketsun.caelian_axe|Небесный топор|Caelian Axe|Небесна сокира
item.pocketsun.caelian_shovel|Небесная лопата|Caelian Shovel|Небесна лопата
item.pocketsun.caelian_sword|Небесный клинок|Caelian Blade|Небесний клинок
item.pocketsun.caelian_sword.tip|Поджигает того, кого ударил|Sets its target on fire|Підпалює того, кого вдарив
item.pocketsun.amplifier_1|Усилитель I: Марс|Amplifier I: Mars|Підсилювач I: Марс
item.pocketsun.amplifier_2|Усилитель II: Фобос|Amplifier II: Phobos|Підсилювач II: Фобос
item.pocketsun.amplifier_3|Усилитель III: Венера|Amplifier III: Venus|Підсилювач III: Венера
item.pocketsun.amplifier_4|Усилитель IV: Меркурий|Amplifier IV: Mercury|Підсилювач IV: Меркурій
item.pocketsun.amplifier_5|Усилитель V: Юпитер|Amplifier V: Jupiter|Підсилювач V: Юпітер
item.pocketsun.amplifier_6|Усилитель VI: Сатурн|Amplifier VI: Saturn|Підсилювач VI: Сатурн
item.pocketsun.amplifier_7|Усилитель VII: Уран|Amplifier VII: Uranus|Підсилювач VII: Уран
pocketsun.amp.power|Умножает на %s|Multiplies by %s|Множить на %s
pocketsun.amp.tip|Генератор даёт больше тока. Станок работает быстрее и берёт больше.|A generator gives more power. A machine works faster and draws more.|Генератор дає більше струму. Верстат працює швидше й бере більше.
pocketsun.amp.tip2|ПКМ по станку: вставить. Крадучись с пустой рукой: вынуть.|Right-click a machine to fit it. Sneak with an empty hand to take it out.|ПКМ по верстату: вставити. Крадькома з порожньою рукою: вийняти.
pocketsun.amp.done|Усилитель вставлен: ×%s|Amplifier fitted: ×%s|Підсилювач вставлено: ×%s
pocketsun.amp.same|Здесь уже стоит такой же|The same one is already fitted|Тут уже стоїть такий самий
pocketsun.amp.no|Этому станку усилитель не нужен|This machine takes no amplifier|Цьому верстату підсилювач не потрібен
pocketsun.geyser.1|Струя бьёт, −%s FE/t|The jet is up, −%s FE/t|Струмінь б'є, −%s FE/t
pocketsun.geyser.2|Поставьте станцию на гейзер|Place the station on a geyser|Поставте станцію на гейзер
pocketsun.geyser.3|Затишье, −%s FE/t|Quiet spell, −%s FE/t|Затишшя, −%s FE/t
pocketsun.catcher.2|Алмазы падают на Уране и Нептуне|Diamonds fall on Uranus and Neptune|Алмази падають на Урані й Нептуні
pocketsun.catcher.3|Нужно открытое небо|Needs open sky|Потрібне відкрите небо
pocketsun.magnet.none|Поле есть у Урана и Нептуна|Only Uranus and Neptune have the field|Поле є в Урана й Нептуна
pocketsun.core.worlds|Открыто миров: %s из %s|Worlds reached: %s of %s|Відкрито світів: %s з %s
pocketsun.core.ready|Вся система открыта|The Whole System Is Open|Уся система відкрита
pocketsun.core.ready.sub|Сердце бьётся. Осталось вернуть Землю.|The heart is beating. Now to bring back Earth.|Серце б'ється. Лишилося повернути Землю.
entity.pocketsun.rover_nautilus|Подлодка «Наутилус»|"Nautilus" Submarine|Підводний човен «Наутилус»
item.pocketsun.rover_nautilus|Подлодка «Наутилус»|"Nautilus" Submarine|Підводний човен «Наутилус»
item.pocketsun.rover_nautilus.tip|Сухая рубка на двоих с воздухом и светом. Плавает в воде и метане, сама собирает конкреции.|A dry cabin for two with air and light. Sails water and methane and gathers nodules by itself.|Суха рубка на двох із повітрям і світлом. Плаває у воді й метані, сама збирає конкреції.
pocketsun.rover.controls.nautilus|ПКМ по воде: спустить. Вперёд плывёт туда, куда вы смотрите.|Right-click water to launch. Forward sails where you look.|ПКМ по воді: спустити. Вперед пливе туди, куди ви дивитеся.
entity.pocketsun.comb_jelly|Гребневик|Comb Jelly|Гребінник
item.pocketsun.comb_jelly_spawn_egg|Яйцо призыва: гребневик|Comb Jelly Spawn Egg|Яйце виклику: гребінник
biome.pocketsun.enceladus_snow|Снежные поля Энцелада|Snowfields of Enceladus|Снігові поля Енцелада
biome.pocketsun.enceladus_stripes|Тигровые полосы|Tiger Stripes|Тигрові смуги
biome.pocketsun.enceladus_craters|Старый север|The Old North|Стара північ
biome.pocketsun.uranus_clouds|Облака Урана|Clouds of Uranus|Хмари Урана
biome.pocketsun.miranda_plains|Равнины Миранды|Plains of Miranda|Рівнини Міранди
biome.pocketsun.miranda_corona|Корона Инвернесс|Inverness Corona|Корона Інвернес
biome.pocketsun.miranda_verona|Уступ Верона|Verona Rupes|Уступ Верона
biome.pocketsun.titania_plains|Равнины Титании|Plains of Titania|Рівнини Титанії
biome.pocketsun.titania_canyon|Каньон Мессина|Messina Chasma|Каньйон Мессіна
biome.pocketsun.titania_basin|Бассейн Гертруда|Gertrude Basin|Басейн Гертруда
biome.pocketsun.neptune_clouds|Облака Нептуна|Clouds of Neptune|Хмари Нептуна
biome.pocketsun.triton_rind|Дынная корка|Cantaloupe Terrain|Динна кірка
biome.pocketsun.triton_cap|Розовая шапка|The Pink Cap|Рожева шапка
biome.pocketsun.triton_lakes|Замёрзшие озёра|Frozen Lakes|Замерзлі озера
biome.pocketsun.proteus_plains|Равнины Протея|Plains of Proteus|Рівнини Протея
biome.pocketsun.proteus_pharos|Кратер Фарос|Pharos Crater|Кратер Фарос
biome.pocketsun.proteus_edges|Грани Протея|Edges of Proteus|Грані Протея
pocketsun.body.enceladus|Энцелад|Enceladus|Енцелад
pocketsun.body.enceladus.about|Гейзеры и океан подо льдом. Германий.|Geysers and an ocean under the ice. Germanium.|Гейзери й океан під кригою. Германій.
pocketsun.body.uranus|Уран|Uranus|Уран
pocketsun.body.uranus.about|Сверхионный лёд, каэлий и алмазный дождь. Скафандр 6 уровня.|Superionic ice, caelium and diamond rain. Tier 6 suit.|Надіонний лід, каелій і алмазний дощ. Скафандр 6 рівня.
pocketsun.body.miranda|Миранда|Miranda|Міранда
pocketsun.body.miranda.about|Самый высокий обрыв в системе. Ниобий.|The tallest cliff in the system. Niobium.|Найвище урвище в системі. Ніобій.
pocketsun.body.titania|Титания|Titania|Титанія
pocketsun.body.titania.about|Каньон через весь спутник. Иттрий.|A canyon across the whole moon. Yttrium.|Каньйон через увесь супутник. Ітрій.
pocketsun.body.neptune|Нептун|Neptune|Нептун
pocketsun.body.neptune.about|Нептуний, самый сильный ветер и Тёмное пятно. Ракета 7 уровня.|Neptunium, the fiercest wind and the Dark Spot. Tier 7 rocket.|Нептуній, найсильніший вітер і Темна пляма. Ракета 7 рівня.
pocketsun.body.triton|Тритон|Triton|Тритон
pocketsun.body.triton.about|Азотные гейзеры на розовом снегу. Скандий.|Nitrogen geysers on pink snow. Scandium.|Азотні гейзери на рожевому снігу. Скандій.
pocketsun.body.proteus|Протей|Proteus|Протей
pocketsun.body.proteus.about|Чёрная угловатая глыба с огромным кратером. Ванадий.|A black angular boulder with a giant crater. Vanadium.|Чорна кутаста брила з величезним кратером. Ванадій.
pocketsun.enceladus.title|Энцелад|Enceladus|Енцелад
pocketsun.enceladus.title.sub|Лёд здесь дышит|The ice here breathes|Лід тут дихає
pocketsun.uranus.title|Уран|Uranus|Уран
pocketsun.uranus.title.sub|Планета, которая лежит на боку|The planet that lies on its side|Планета, що лежить на боці
pocketsun.miranda.title|Миранда|Miranda|Міранда
pocketsun.miranda.title.sub|Собрана из обломков и сшита кое-как|Put together from pieces, and badly|Складена з уламків і зшита абияк
pocketsun.titania.title|Титания|Titania|Титанія
pocketsun.titania.title.sub|Королева фей в каменном платье|The fairy queen in a dress of stone|Королева фей у кам'яній сукні
pocketsun.neptune.title|Нептун|Neptune|Нептун
pocketsun.neptune.title.sub|Последняя планета|The last planet|Остання планета
pocketsun.triton.title|Тритон|Triton|Тритон
pocketsun.triton.title.sub|Он кружит не в ту сторону|It circles the wrong way|Він кружляє не в той бік
pocketsun.proteus.title|Протей|Proteus|Протей
pocketsun.proteus.title.sub|Чёрный камень у края света|A black stone at the edge of the world|Чорний камінь на краю світу
pocketsun.flight.near.uranus|Уран и спутники|Uranus and its moons|Уран і супутники
pocketsun.flight.near.neptune|Нептун и спутники|Neptune and its moons|Нептун і супутники
pocketsun.flight.viahost|Сначала сядьте на платформу: %s|Land on the platform first: %s|Спочатку сядьте на платформу: %s
pocketsun.flight.fromgiant|Летают от платформы к соседней платформе|Fly from one platform to the next|Літають від платформи до сусідньої платформи
pocketsun.flight.fromsaturn|Отсюда летают к Юпитеру, к Урану и по системе Сатурна|From here you can reach Jupiter, Uranus and the Saturn system|Звідси літають до Юпітера, до Урана та системою Сатурна
pocketsun.flight.frombeyond|Отсюда летают к соседней планете и к своим спутникам|From here you can reach the next planet and the local moons|Звідси літають до сусідньої планети та до своїх супутників
pocketsun.flight.pick7|Выберите спутник или соседнюю планету.|Pick a moon or the next planet.|Оберіть супутник або сусідню планету.
pocketsun.flight.pick8|Седьмая ракета летит напрямик: с Марса хоть на Тритон.|The tier 7 rocket flies direct, even from Mars to Triton.|Сьома ракета летить навпростець: із Марса хоч на Тритон.
pocketsun.flight.fill7|«+» берёт баллоны, еду и стержни. Сверхионный заменяет два обычных.|"+" takes canisters, food and rods. A superionic rod counts as two.|«+» бере балони, їжу та стрижні. Надіонний замінює два звичайних.
pocketsun.rocket.stage25|Корпус|Hull|Корпус
pocketsun.rocket.stage26|Жизнеобеспечение|Life support|Життєзабезпечення
pocketsun.rocket.stage27|Топливо|Fuel|Паливо
pocketsun.rocket.stage28|Навигация|Navigation|Навігація
pocketsun.rocket.stage25.done|Корпус держит любой холод|The hull holds against any cold|Корпус тримає будь-який холод
pocketsun.rocket.stage26.done|Воздух чистит то, что росло подо льдом|The air is cleaned by what grew under the ice|Повітря чистить те, що росло під кригою
pocketsun.rocket.stage27.done|В баках лёд, который горит|There is burning ice in the tanks|У баках лід, що горить
pocketsun.rocket.stage28.done|Курс на край системы|Course for the edge of the system|Курс на край системи
pocketsun.table.rocket.seventh|Ракета уже летает. Небесная сталь и каэлий поднимут её до седьмого уровня.|The rocket already flies. Skysteel and caelium will raise it to tier 7.|Ракета вже літає. Небесна сталь і каелій піднімуть її до сьомого рівня.
pocketsun.beyond6.end|Летите к Сатурну, оттуда к Урану|Fly to Saturn, and from there to Uranus|Летіть до Сатурна, звідти до Урана
pocketsun.beyond7.1|Ракета седьмого уровня готова. Уран уменьшается за кормой.|The tier 7 rocket is ready. Uranus shrinks astern.|Ракета сьомого рівня готова. Уран меншає за кормою.
pocketsun.beyond7.2|Впереди Нептун: ветер там обгоняет звук.|Neptune lies ahead, where the wind outruns sound.|Попереду Нептун: вітер там обганяє звук.
pocketsun.beyond7.3|За Тритоном планет больше нет.|Beyond Triton there are no more planets.|За Тритоном планет більше немає.
pocketsun.beyond7.title|КУРС НА НЕПТУН|COURSE FOR NEPTUNE|КУРС НА НЕПТУН
pocketsun.beyond7.end|Теперь ракета летит напрямик куда угодно|Now the rocket flies direct to any world|Тепер ракета летить навпростець куди завгодно
pocketsun.uranus.rain|Алмазный дождь|Diamond Rain|Алмазний дощ
pocketsun.uranus.rain.sub|Через минуту. Включайте ловцы.|In one minute. Switch on the catchers.|За хвилину. Вмикайте ловці.
pocketsun.uranus.rain.over|Алмазный дождь кончился|The diamond rain has stopped|Алмазний дощ скінчився
pocketsun.neptune.storm|Тёмное пятно|The Dark Spot|Темна пляма
pocketsun.neptune.storm.sub|Через минуту накроет платформу. Держитесь или пригнитесь.|It reaches the platform in one minute. Hold on or crouch.|За хвилину накриє платформу. Тримайтеся або пригніться.
pocketsun.neptune.storm.over|Тёмное пятно прошло|The Dark Spot has passed|Темна пляма минула
pocketsun.titan.rain|Метановый дождь|Methane Rain|Метановий дощ
pocketsun.titan.rain.sub|Через минуту. Озёра поднимутся на два блока.|In one minute. The lakes will rise two blocks.|За хвилину. Озера піднімуться на два блоки.
pocketsun.titan.rain.over|Дождь кончился, озёра отступают|The rain is over, the lakes are falling back|Дощ скінчився, озера відступають
pocketsun.guide.group.ice|Уран и Нептун|Uranus and Neptune|Уран і Нептун
pocketsun.journal.tab.ice|Уран и Нептун|Uranus, Neptune|Уран і Нептун""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
for l in """enceladus_snow||Снег падает из гейзеров и копится миллионы лет.|The snow falls from the geysers and has been piling up for millions of years.|Сніг падає з гейзерів і накопичується мільйони років.
enceladus_stripes||Трещины, из которых бьёт океан. Встаньте на гейзер и подождите.|Cracks the ocean jets out of. Stand on a geyser and wait.|Тріщини, з яких б'є океан. Станьте на гейзер і зачекайте.
enceladus_craters||Здесь лёд старый и весь в оспинах.|The ice here is old and pockmarked.|Тут лід старий і весь у віспинах.
enceladus_ocean|Океан Энцелада;The Ocean of Enceladus;Океан Енцелада|На дне белые башни курильщиков, вокруг них риф и гребневики.|White vent towers stand on the bed, ringed by reef and comb jellies.|На дні білі вежі курців, довкола них риф і гребінники.
uranus_clouds||Бирюзовая дымка, и кольца встают стеной над головой.|Turquoise haze, with the rings standing like a wall overhead.|Бірюзовий серпанок, і кільця стоять стіною над головою.
miranda_plains||Старые кратеры под серым инеем.|Old craters under grey frost.|Старі кратери під сірим інеєм.
miranda_corona||Борозды уложены углом, будто их пахали.|Grooves laid at an angle, as if ploughed.|Борозни вкладені кутом, ніби їх орали.
miranda_verona||Двадцать километров вниз. Падать здесь двенадцать минут.|Twenty kilometres down. The fall takes twelve minutes.|Двадцять кілометрів униз. Падати тут дванадцять хвилин.
titania_plains||Бурая пыль и тишина.|Brown dust and silence.|Бура пилюка й тиша.
titania_canyon||Спутник замёрз изнутри, раздулся и треснул.|The moon froze from within, swelled and split.|Супутник замерз ізсередини, роздувся й тріснув.
titania_basin||Самый большой кратер Титании, в середине гора.|The largest crater on Titania, with a mountain in the middle.|Найбільший кратер Титанії, посередині гора.
neptune_clouds||Синее без дна. Белые перья проносятся быстрее звука.|Blue without a bottom. White plumes race past faster than sound.|Синє без дна. Білі пера проносяться швидше за звук.
triton_rind||Корка в ямках, как у дыни. Почему, никто не знает.|A rind dimpled like a melon. Nobody knows why.|Кірка в ямках, як у дині. Чому, ніхто не знає.
triton_cap||Розовый азотный снег и чёрные хвосты гейзеров.|Pink nitrogen snow and the black tails of geysers.|Рожевий азотний сніг і чорні хвости гейзерів.
triton_lakes||Когда-то тут разлился лёд, жидкий как лава.|Ice once spilled here, runny as lava.|Колись тут розлився лід, рідкий як лава.
proteus_plains||Темнее сажи. Солнце отсюда просто яркая звезда.|Darker than soot. From here the Sun is just a bright star.|Темніше за сажу. Сонце звідси просто яскрава зоря.
proteus_pharos||Ещё немного, и удар разбил бы Протей.|A little harder, and the impact would have shattered Proteus.|Ще трохи, і удар розбив би Протей.
proteus_edges||Протей не круглый: у него есть грани и рёбра.|Proteus is not round: it has faces and edges.|Протей не круглий: він має грані й ребра.
methane_rain|Метановый дождь;Methane Rain;Метановий дощ|Крупные капли падают медленно, как снег. Озёра выходят из берегов.|Big drops fall as slowly as snow. The lakes leave their banks.|Великі краплі падають повільно, як сніг. Озера виходять із берегів.
diamond_rain|Алмазный дождь;Diamond Rain;Алмазний дощ|Давление выжимает из метана алмазы. Ловцы работают вшестеро быстрее.|Pressure squeezes diamonds out of methane. Catchers work six times faster.|Тиск вичавлює з метану алмази. Ловці працюють ушестеро швидше.
dark_spot|Тёмное пятно;The Dark Spot;Темна пляма|Буря размером с Землю. Ветряки на платформе дают втрое больше.|A storm the size of Earth. Turbines on the platform give three times more.|Буря завбільшки з Землю. Вітряки на платформі дають утричі більше.""".split("\n"):
    k, nm, *v = l.split("|"); assert len(v) == 3, l; T["pocketsun.journal."+k] = nm.split(";") if nm else T["biome.pocketsun."+k]; T[f"pocketsun.journal.{k}.text"] = v
for l in """amplifier|Больше тока|More Power|Більше струму|Вставьте усилитель в генератор или станок|Fit an amplifier into a generator or machine|Вставте підсилювач у генератор або верстат
nautilus|Двадцать тысяч лье|Twenty Thousand Leagues|Двадцять тисяч льє|Выйдите в плавание на «Наутилусе»|Set sail in the Nautilus|Вийдіть у плавання на «Наутилусі»
methane_rain|Без зонта|No Umbrella|Без парасольки|Попадите под метановый дождь|Get caught in methane rain|Потрапте під метановий дощ
enceladus|Свежий снег|Fresh Snow|Свіжий сніг|Сядьте на Энцеладе|Land on Enceladus|Сядьте на Енцеладі
plume_ride|Лифт|Going Up|Ліфт|Взлетите на струе криогейзера|Ride a cryogeyser jet|Злетіть на струмені кріогейзера
enceladus_ocean|Затерянный город|The Lost City|Загублене місто|Нырните в океан Энцелада|Dive into the ocean of Enceladus|Пірніть в океан Енцелада
uranus|На боку|Sideways|На боці|Сядьте на платформу Урана|Land on the Uranus platform|Сядьте на платформу Урана
diamond_rain|Дождь, который звенит|The Rain That Rings|Дощ, що дзвенить|Застаньте алмазный дождь|Witness a diamond rain|Застаньте алмазний дощ
caelium_fragment|Осколок неба|A Piece of Sky|Уламок неба|Поднимите осколок каэлия лазерным буром|Raise a caelium fragment with the laser drill|Підніміть уламок каелію лазерним буром
miranda|Мир из заплат|A World of Patches|Світ із латок|Сядьте на Миранде|Land on Miranda|Сядьте на Міранді
verona_edge|Не смотри вниз|Don't Look Down|Не дивись униз|Встаньте на краю обрыва Верона|Stand on the edge of Verona Rupes|Станьте на краю урвища Верона
titania|Королева фей|The Fairy Queen|Королева фей|Сядьте на Титании|Land on Titania|Сядьте на Титанії
skysteel|Небесная сталь|Skysteel|Небесна сталь|Сварите слиток небесной стали|Smelt a skysteel ingot|Зваріть злиток небесної сталі
caelian_tools|Острее не бывает|None Sharper|Гостріше не буває|Улучшите кирку до небесной|Upgrade a pickaxe to Caelian|Поліпште кирку до небесної
rocket7|Напрямик|As the Crow Flies|Навпростець|Соберите ракету седьмого уровня|Build the tier 7 rocket|Зберіть ракету сьомого рівня
neptune|Последняя планета|The Last Planet|Остання планета|Сядьте на платформу Нептуна|Land on the Neptune platform|Сядьте на платформу Нептуна
dark_spot|В глазу|In the Eye|В оці|Переждите Тёмное пятно на платформе|Sit through the Dark Spot on the platform|Перечекайте Темну пляму на платформі
neptunium_fragment|Дно системы|The Bottom of the System|Дно системи|Поднимите осколок нептуния|Raise a neptunium fragment|Підніміть уламок нептунію
triton|Против течения|Against the Current|Проти течії|Сядьте на Тритоне|Land on Triton|Сядьте на Тритоні
nitrogen_geyser|Чёрный фонтан|Black Fountain|Чорний фонтан|Взлетите на азотном гейзере|Ride a nitrogen geyser|Злетіть на азотному гейзері
proteus|Угловатый|The Angular One|Кутастий|Сядьте на Протее|Land on Proteus|Сядьте на Протеї
pharos|Маяк без огня|A Lighthouse Without a Light|Маяк без вогню|Дойдите до середины кратера Фарос|Reach the middle of Pharos|Дійдіть до середини кратера Фарос
antimatter|Не уронить|Do Not Drop|Не впустити|Получите антиматерию в коллайдере|Make antimatter in the collider|Отримайте антиматерію в колайдері
annihilation|Всё в энергию|All Into Energy|Усе в енергію|Соберите аннигиляционный реактор|Build an annihilation reactor|Зберіть анігіляційний реактор
whole_system|Вся система|The Whole System|Уся система|Побывайте во всех 23 мирах и коснитесь сердца системы|Visit all 23 worlds and touch the Heart of the System|Побувайте в усіх 23 світах і торкніться серця системи""".split("\n"):
    k, a, b, c, d, e, f = l.split("|"); T[f"advancement.pocketsun.{k}"] = [a, b, c]; T[f"advancement.pocketsun.{k}.desc"] = [d, e, f]
G = """#68|Шестой уровень|Tier 6|Шостий рівень
Гелионовый стержень варит каскад: термоядерный стержень, дейтериевый лёд, жидкий метан. Ракете нужно восемь.|The cascade makes helion rods from a fusion rod, deuterium ice and liquid methane. The rocket needs eight.|Геліоновий стрижень варить каскад: термоядерний стрижень, дейтерієвий лід, рідкий метан. Ракеті потрібно вісім.
Скафандр Кроноса собирают поверх йовиевого. Кирка Кроноса выбирает жилу до 48 блоков.|The Kronian suit is built on top of the Jovian one. The Kronian pickaxe takes veins of up to 48 blocks.|Скафандр Кроноса збирають поверх йовієвого. Кирка Кроноса вибирає жилу до 48 блоків.
Шестая ракета летит от Сатурна к Урану.|The tier 6 rocket flies from Saturn to Uranus.|Шоста ракета летить від Сатурна до Урана.
#69|Усилители|Amplifiers|Підсилювачі
На каждой планете собирают усилитель следующего уровня: ×2, ×3, ×4, ×5, ×6, ×8 и ×10.|Each planet lets you build the next amplifier: ×2, ×3, ×4, ×5, ×6, ×8 and ×10.|На кожній планеті збирають підсилювач наступного рівня: ×2, ×3, ×4, ×5, ×6, ×8 і ×10.
В генераторе он умножает ток. В станке ускоряет работу, но и энергии уходит во столько же раз больше.|In a generator it multiplies the power. In a machine it speeds the work up, at the same multiple of energy.|У генераторі він множить струм. У верстаті пришвидшує роботу, але й енергії йде у стільки ж разів більше.
ПКМ по станку вставляет. Крадучись с пустой рукой вынимает. Новый усилитель собирают из прежнего.|Right-click a machine to fit it, sneak with an empty hand to take it out. Each new one is built from the last.|ПКМ по верстату вставляє. Крадькома з порожньою рукою виймає. Новий підсилювач збирають із попереднього.
#70|Ток по этапам|Power by stage|Струм за етапами
Марс: топливный генератор 30, панель 24. Венера: термоэлементы и ветряки. Меркурий: висмутовая панель 72.|Mars: combustion generator 30, solar panel 24. Venus: thermo plates and turbines. Mercury: bismuth panel 72.|Марс: паливний генератор 30, панель 24. Венера: термоелементи й вітряки. Меркурій: вісмутова панель 72.
Юпитер: реактор 480. Сатурн: он же на дейтерии 960. Уран и Нептун: магнитный генератор от 500 до 2200.|Jupiter: fusion reactor 480. Saturn: the same on deuterium, 960. Uranus and Neptune: field generator, 500 to 2200.|Юпітер: реактор 480. Сатурн: він же на дейтерії 960. Уран і Нептун: магнітний генератор від 500 до 2200.
Нептун: аннигиляционный реактор 12000. Обычный кабель пропускает 2400 за тик, сверхпроводящий 120000.|Neptune: annihilation reactor 12000. A plain cable carries 2400 a tick, a superconducting one 120000.|Нептун: анігіляційний реактор 12000. Звичайний кабель пропускає 2400 за тік, надпровідний 120000.
#71|«Наутилус»|The Nautilus|«Наутилус»
Соберите подлодку на сборочном столе и спустите её правой кнопкой прямо на воду или метан.|Build the submarine at the assembly table and launch it with a right-click on water or methane.|Зберіть підводний човен на складальному столі й спустіть його правою кнопкою просто на воду або метан.
Лодка идёт туда, куда вы смотрите. Внутри есть воздух и свет, места для двоих.|It sails where you look. There is air and light inside, and room for two.|Човен іде туди, куди ви дивитеся. Усередині є повітря й світло, місця для двох.
На дне озёр Титана и океанов Европы и Энцелада лежат конкреции. Лодка сама берёт их в трюм.|Nodules lie on the beds of Titan's lakes and the oceans of Europa and Enceladus. The boat takes them aboard by itself.|На дні озер Титана й океанів Європи та Енцелада лежать конкреції. Човен сам бере їх у трюм.
#72|Метановый дождь|Methane rain|Метановий дощ
Изредка на Титане идёт дождь, о нём предупреждают за минуту. Он длится четыре минуты.|Now and then it rains on Titan, with a minute's warning. The rain lasts four minutes.|Зрідка на Титані йде дощ, про нього попереджають за хвилину. Він триває чотири хвилини.
Озёра поднимаются на два блока, потом медленно уходят. База под крышей останется сухой.|The lakes rise two blocks, then slowly fall back. A base under a roof stays dry.|Озера піднімаються на два блоки, потім повільно відступають. База під дахом лишиться сухою.
#73|Энцелад|Enceladus|Енцелад
Летите туда от Сатурна. Вдоль тигровых полос бьют гейзеры: встаньте на струю, и она поднимет вас.|Fly there from Saturn. Geysers jet along the tiger stripes: step onto one and it will lift you.|Летіть туди від Сатурна. Уздовж тигрових смуг б'ють гейзери: станьте на струмінь, і він підніме вас.
Гейзерная станция прямо на гейзере наполняет баллоны рассолом. Рассол и две конкреции в печи керамики дают биополимер.|A geyser station on top of a geyser fills cylinders with brine. Brine and two nodules in the ring kiln make biopolymer.|Гейзерна станція просто на гейзері наповнює балони розсолом. Розсіл і дві конкреції в печі кераміки дають біополімер.
Местами трещина доходит до океана. Германий лежит на дне и в башнях курильщиков.|In places the crack reaches the ocean. Germanium lies on the bed and in the vent towers.|Подекуди тріщина сягає океану. Германій лежить на дні й у вежах курців.
#74|Уран|Uranus|Уран
Нужны шестая ракета и скафандр Кроноса. Летят от платформы Сатурна.|You need the tier 6 rocket and a Kronian suit. Fly from the Saturn platform.|Потрібні шоста ракета й скафандр Кроноса. Летять від платформи Сатурна.
Лазерный бур поднимает сверхионный лёд, а с трёх линз ещё и осколки каэлия.|The laser drill raises superionic ice, and from three lenses on, caelium fragments too.|Лазерний бур піднімає надіонний лід, а з трьох лінз іще й уламки каелію.
Ловец алмазов работает под открытым небом. В алмазный дождь он вшестеро быстрее. Не ставьте ловцы вплотную.|The diamond catcher needs open sky. In diamond rain it is six times faster. Don't place catchers side by side.|Ловець алмазів працює просто неба. В алмазний дощ він ушестеро швидший. Не ставте ловці впритул.
#75|Миранда и Титания|Miranda and Titania|Міранда й Титанія
На Миранде ниобий. Уступ Верона отвесный: берите ранец.|Miranda has niobium. Verona Rupes is sheer, so bring a jetpack.|На Міранді ніобій. Уступ Верона прямовисний: беріть ранець.
На Титании иттрий, легче всего искать его в стенах каньона. Обеим рудам нужна кирка Кроноса.|Titania has yttrium, easiest to find in the canyon walls. Both ores need a Kronian pickaxe.|На Титанії ітрій, найлегше шукати його в стінах каньйону. Обом рудам потрібна кирка Кроноса.
#76|Коллайдер|The collider|Колайдер
Плазменная печь: ниобий и германий дают криопроводник, иттрий и криопроводник дают небесную сталь.|Plasma furnace: niobium and germanium make cryoconductor; yttrium and cryoconductor make skysteel.|Плазмова піч: ніобій і германій дають кріопровідник, ітрій і кріопровідник дають небесну сталь.
Коллайдер: осколок каэлия, два сверхионных льда и два жидких гелия дают слиток каэлия.|Collider: a caelium fragment, two superionic ice and two liquid helium make a caelium ingot.|Колайдер: уламок каелію, два надіонні льоди й два рідкі гелії дають злиток каелію.
Он берёт от 700 до 2000 FE за тик, поэтому сначала поставьте магнитные генераторы.|It draws 700 to 2000 FE a tick, so set up field generators first.|Він бере від 700 до 2000 FE за тік, тому спершу поставте магнітні генератори.
#77|Седьмой уровень|Tier 7|Сьомий рівень
Сверхионный стержень: гелионовый стержень, два сверхионных льда и грозовой алмаз в коллайдере. Ракете нужно восемь.|Superionic rod: a helion rod, two superionic ice and a storm diamond in the collider. The rocket needs eight.|Надіонний стрижень: геліоновий стрижень, два надіонні льоди й грозовий алмаз у колайдері. Ракеті потрібно вісім.
Седьмая ракета летит напрямик: с Марса сразу к Нептуну или на любой спутник за поясом.|The tier 7 rocket flies direct: from Mars straight to Neptune or any moon beyond the belt.|Сьома ракета летить навпростець: із Марса одразу до Нептуна або на будь-який супутник за поясом.
Небесная кирка выбирает жилу до 64 блоков. Без неё не добыть руды у Нептуна.|The Caelian pickaxe takes veins of up to 64 blocks. Without it you cannot mine the ores at Neptune.|Небесна кирка вибирає жилу до 64 блоків. Без неї не добути руди біля Нептуна.
#78|Нептун|Neptune|Нептун
Скафандр Кроноса держит и здесь. Бур поднимает осколки нептуния.|The Kronian suit holds here too. The drill raises neptunium fragments.|Скафандр Кроноса тримає й тут. Бур піднімає уламки нептунію.
Ветряк даёт до 300 FE за тик, а в Тёмном пятне втрое больше. Пятно сносит с палубы: пригнитесь или спрячьтесь.|A turbine gives up to 300 FE a tick, three times that in the Dark Spot. The Spot blows you off the deck: crouch or hide.|Вітряк дає до 300 FE за тік, а в Темній плямі втричі більше. Пляма зносить із палуби: пригніться або сховайтеся.
#79|Тритон и Протей|Triton and Proteus|Тритон і Протей
На розовой шапке Тритона гейзеры жидкого азота, их видно по чёрным хвостам. Там же скандий.|Liquid nitrogen geysers stand on Triton's pink cap, marked by black tails. Scandium is there too.|На рожевій шапці Тритона гейзери рідкого азоту, їх видно за чорними хвостами. Там само скандій.
На Протее ванадий. Скандий, ванадий и жидкий азот в плазменной печи дают глубинный сплав.|Proteus has vanadium. Scandium, vanadium and liquid nitrogen in a plasma furnace make abyssal alloy.|На Протеї ванадій. Скандій, ванадій і рідкий азот у плазмовій печі дають глибинний сплав.
#80|Антиматерия|Antimatter|Антиматерія
Коллайдер: металлический водород, грозовой алмаз и жидкий азот дают ловушку с антиматерией. На неё уходит 1,6 миллиона FE.|Collider: metallic hydrogen, a storm diamond and liquid nitrogen make an antimatter trap. It costs 1.6 million FE.|Колайдер: металевий водень, грозовий алмаз і рідкий азот дають пастку з антиматерією. На неї йде 1,6 мільйона FE.
Реактор вернёт 28 миллионов. Храните их в криохранилище на 40 миллионов FE.|The reactor gives back 28 million. Store it in a vault that holds 40 million FE.|Реактор поверне 28 мільйонів. Зберігайте їх у кріосховищі на 40 мільйонів FE.
#81|Последний этап|The last stage|Останній етап
Соберите сердце системы: в нём по частице каждой планеты и голос Земли, запись с марсохода.|Build the Heart of the System: a piece of every planet and the voice of Earth, a record from a rover.|Зберіть серце системи: у ньому по частинці кожної планети й голос Землі, запис із марсохода.
Оно считает открытые миры. Когда их станет 23 из 23, сердце забьётся.|It counts the worlds you have reached. At 23 of 23 the heart begins to beat.|Воно рахує відкриті світи. Коли їх стане 23 з 23, серце заб'ється.
Дальше дорога домой: вернуть Земле ядро, моря и небо. Об этом следующая глава.|Then comes the road home: to give Earth back its core, seas and sky. That is the next chapter.|Далі дорога додому: повернути Землі ядро, моря й небо. Про це наступний розділ.""".split("\n")
pages = {}
for l in G:
    if l[0] == "#":
        n, *v = l[1:].split("|"); assert len(v) == 3, l; cur = pages[n] = [v, []]
    else: v = l.split("|"); assert len(v) == 3, l; cur[1].append(v)
for n, (title, pts) in pages.items(): T[f"pocketsun.guide.{n}.title"] = title; T[f"pocketsun.guide.{n}.text"] = ["\n".join(p[k] for p in pts) for k in range(3)]
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()})
    json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang25", len(T))
