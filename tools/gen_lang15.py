"""Тексты 4.0.0: Венера и новый пульт. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
# плиты, ступени и стены: (название блока-основы, родительный падеж ru, en, родительный uk)
for key, ru, en, uk in (("venus_rock", "венерианской породы", "Venus Rock", "венеріанської породи"), ("venus_brick", "венерианского кирпича", "Venus Brick", "венеріанської цегли"), ("tessera_brick", "тессерного кирпича", "Tessera Brick", "тесерної цегли"),
                        ("polished_venus_basalt", "полированного базальта Венеры", "Polished Venus Basalt", "полірованого базальту Венери"), ("tungsten_plating", "вольфрамовой обшивки", "Tungsten Plating", "вольфрамової обшивки")):
    T[f"block.pocketsun.{key}_stairs"] = [f"Ступени из {ru}", f"{en} Stairs", f"Сходи з {uk}"]; T[f"block.pocketsun.{key}_slab"] = [f"Плита из {ru}", f"{en} Slab", f"Плита з {uk}"]; T[f"block.pocketsun.{key}_wall"] = [f"Стена из {ru}", f"{en} Wall", f"Стіна з {uk}"]
for l in """block.pocketsun.venus_rock|Венерианская порода|Venus Rock|Венеріанська порода
block.pocketsun.venus_regolith|Венерианский реголит|Venus Regolith|Венеріанський реголіт
block.pocketsun.venus_basalt|Базальт Венеры|Venus Basalt|Базальт Венери
block.pocketsun.glowing_basalt|Раскалённый базальт|Glowing Basalt|Розжарений базальт
block.pocketsun.tessera_rock|Складчатая порода|Tessera Rock|Складчаста порода
block.pocketsun.sulfur_crust|Серная корка|Sulfur Crust|Сірчана кірка
block.pocketsun.metal_frost|Металлический иней|Metal Frost|Металевий іній
block.pocketsun.tungsten_ore|Вольфрамовая руда|Tungsten Ore|Вольфрамова руда
block.pocketsun.rhenium_ore|Рениевая руда|Rhenium Ore|Ренієва руда
block.pocketsun.bismuth_ore|Висмутовая руда|Bismuth Ore|Вісмутова руда
block.pocketsun.venus_crystal_ore|Руда жар-кристалла|Ember Crystal Ore|Руда жар-кристала
block.pocketsun.venus_titanium_ore|Венерианская титановая руда|Venus Titanium Ore|Венеріанська титанова руда
block.pocketsun.venus_iron_ore|Венерианская железная руда|Venus Iron Ore|Венеріанська залізна руда
block.pocketsun.venus_bricks|Венерианские кирпичи|Venus Bricks|Венеріанська цегла
block.pocketsun.tessera_bricks|Тессерные кирпичи|Tessera Bricks|Тесерна цегла
block.pocketsun.polished_venus_basalt|Полированный базальт Венеры|Polished Venus Basalt|Полірований базальт Венери
block.pocketsun.tungsten_block|Блок вольфрама|Block of Tungsten|Блок вольфраму
block.pocketsun.tungsten_plating|Вольфрамовая обшивка|Tungsten Plating|Вольфрамова обшивка
block.pocketsun.heat_tiles|Теплозащитная плитка|Heat Tiles|Теплозахисна плитка
block.pocketsun.bismuth_block|Блок висмута|Block of Bismuth|Блок вісмуту
item.pocketsun.raw_tungsten|Рудный вольфрам|Raw Tungsten|Сирий вольфрам
item.pocketsun.raw_rhenium|Рудный рений|Raw Rhenium|Сирий реній
item.pocketsun.raw_bismuth|Рудный висмут|Raw Bismuth|Сирий вісмут
item.pocketsun.tungsten_ingot|Вольфрамовый слиток|Tungsten Ingot|Вольфрамовий злиток
item.pocketsun.rhenium_ingot|Рениевый слиток|Rhenium Ingot|Ренієвий злиток
item.pocketsun.bismuth_ingot|Висмутовый слиток|Bismuth Ingot|Вісмутовий злиток
item.pocketsun.refractory_ingot|Слиток жаростойкого сплава|Refractory Alloy Ingot|Злиток жаростійкого сплаву
item.pocketsun.refractory_ingot.tip|Вольфрам, рений и жар-кристалл. Понадобится для ракеты третьего уровня.|Tungsten, rhenium and an ember crystal. The tier 3 rocket will need it.|Вольфрам, реній і жар-кристал. Знадобиться для ракети третього рівня.
item.pocketsun.tungsten_plate|Вольфрамовая пластина|Tungsten Plate|Вольфрамова пластина
item.pocketsun.venus_crystal|Жар-кристалл|Ember Crystal|Жар-кристал
item.pocketsun.coolant_cell|Ячейка хладагента|Coolant Cell|Комірка холодоагенту
item.pocketsun.coolant_cell.tip|Охлаждает скафандр на две минуты. На Венере держите под рукой.|Cools the suit for two minutes. Keep it at hand on Venus.|Охолоджує скафандр на дві хвилини. На Венері тримайте під рукою.
item.pocketsun.tungsten_pickaxe|Вольфрамовая кирка|Tungsten Pickaxe|Вольфрамове кайло
item.pocketsun.tungsten_axe|Вольфрамовый топор|Tungsten Axe|Вольфрамова сокира
item.pocketsun.tungsten_shovel|Вольфрамовая лопата|Tungsten Shovel|Вольфрамова лопата
item.pocketsun.tungsten_sword|Вольфрамовый меч|Tungsten Sword|Вольфрамовий меч
biome.pocketsun.lava_plains|Лавовые равнины|Lava Plains|Лавові рівнини
biome.pocketsun.volcanic_domes|Вулканические купола|Volcanic Domes|Вулканічні куполи
biome.pocketsun.folded_plateau|Складчатое плато|Folded Plateau|Складчасте плато
biome.pocketsun.deep_chasm|Глубокий разлом|Deep Chasm|Глибокий розлам
biome.pocketsun.metal_peaks|Горы металлического инея|Metal Frost Peaks|Гори металевого інею
death.attack.pocketsun.venus|%1$s не выдержал жара Венеры|%1$s could not take the heat of Venus|%1$s не витримав жару Венери
death.attack.pocketsun.venus.player|%1$s не выдержал жара Венеры, сражаясь с %2$s|%1$s could not take the heat of Venus while fighting %2$s|%1$s не витримав жару Венери, б'ючись із %2$s
subtitles.pocketsun.hull_creak|Скафандр скрипит под давлением|Suit creaks under pressure|Скафандр скрипить під тиском
pocketsun.venus.title|ВЕНЕРА|VENUS|ВЕНЕРА
pocketsun.venus.title.sub|Здесь никогда никто не жил|Nothing has ever lived here|Тут ніколи ніхто не жив
pocketsun.venus.melts|Лёд испаряется: снаружи %s °C|The ice boils away: %s °C outside|Лід випаровується: зовні %s °C
pocketsun.venus.burns|Дерево загорается само: снаружи %s °C|Wood catches fire by itself: %s °C outside|Дерево займається саме: зовні %s °C
pocketsun.venus.barren|На Венере ничего не растёт, даже под крышей|Nothing grows on Venus, not even under a roof|На Венері нічого не росте, навіть під дахом
pocketsun.venus.suit.low|Охлаждения на минуту. Вернитесь в ракету или вставьте ячейку хладагента.|One minute of cooling left. Get back to the rocket or use a coolant cell.|Охолодження на хвилину. Поверніться в ракету або вставте комірку холодоагенту.
pocketsun.venus.suit.over|Охлаждение кончилось!|Cooling is gone!|Охолодження скінчилося!
pocketsun.venus.suit.cool|Скафандр и так холодный|The suit is cool already|Скафандр і так холодний
pocketsun.venus.atm|атм|atm|атм
pocketsun.venus.acid|КИСЛОТА|ACID|КИСЛОТА
pocketsun.weather.venus_acid|Начинается кислотный дождь. Спрячьтесь под камень или в ракету.|Acid rain is starting. Hide under rock or in the rocket.|Починається кислотний дощ. Сховайтеся під камінь або в ракету.
pocketsun.weather.venus_acid.over|Кислотный дождь кончился|The acid rain is over|Кислотний дощ скінчився
pocketsun.weather.venus_storm|Гроза в облаках: молнии бьют в вершины|Lightning in the clouds: it strikes the high ground|Гроза в хмарах: блискавки б'ють у вершини
pocketsun.weather.venus_storm.over|Гроза ушла|The storm has passed|Гроза минула
pocketsun.weather.venus_gale|Плотный ветер сбивает с ног. Держитесь за скалами.|Dense wind knocks you off your feet. Stay behind the rocks.|Щільний вітер збиває з ніг. Тримайтеся за скелями.
pocketsun.weather.venus_gale.over|Ветер стих|The wind has died down|Вітер ущух
pocketsun.weather.venus_eruption|Земля дрожит: рядом просыпается вулкан|The ground trembles: a volcano is waking nearby|Земля тремтить: поруч прокидається вулкан
pocketsun.weather.venus_eruption.over|Извержение закончилось|The eruption is over|Виверження скінчилося
pocketsun.flight.near.venus|Венера|Venus|Венера
pocketsun.flight.pick|Выберите на карте, куда лететь. Ракета первого уровня долетит до спутников Марса.|Pick a destination on the map. A tier 1 rocket can reach the moons of Mars.|Виберіть на карті, куди летіти. Ракета першого рівня долетить до супутників Марса.
pocketsun.flight.pick2|Выберите на карте, куда лететь. Ракета второго уровня долетит от Марса до Венеры.|Pick a destination on the map. A tier 2 rocket can fly from Mars to Venus.|Виберіть на карті, куди летіти. Ракета другого рівня долетить від Марса до Венери.
pocketsun.flight.fill|«+» берёт из инвентаря баллоны, еду, метан или топливные элементы|"+" takes canisters, food, methane or fuel cells from your inventory|«+» бере з інвентарю балони, їжу, метан або паливні елементи
pocketsun.flight.fill2|«+» берёт из инвентаря баллоны, еду и стержни с кристаллами|"+" takes canisters, food and crystal rods from your inventory|«+» бере з інвентарю балони, їжу та стрижні з кристалами
pocketsun.flight.viavenus|Отсюда не долететь. Только от Венеры и на ракете 3 уровня.|Out of reach from here. Only from Venus and with a tier 3 rocket.|Звідси не долетіти. Лише від Венери й на ракеті 3 рівня.
pocketsun.flight.third|Нужна ракета 3 уровня из металлов Венеры|Needs a tier 3 rocket made of Venus metals|Потрібна ракета 3 рівня з металів Венери
pocketsun.flight.viamars|Сюда летают только от Марса|This place is reached only from Mars|Сюди літають лише від Марса
pocketsun.body.venus.about|465 °C, 90 атмосфер и кислотные дожди. Дерево и еду берите с собой.|465 °C, 90 atmospheres and acid rain. Bring wood and food with you.|465 °C, 90 атмосфер і кислотні дощі. Дерево та їжу беріть із собою.
pocketsun.beyond.title|ВЕНЕРА ЖДЁТ|VENUS AWAITS|ВЕНЕРА ЧЕКАЄ
pocketsun.beyond.1|Ракета второго уровня готова. Марс можно оставить позади.|The tier 2 rocket is ready. Mars can be left behind.|Ракета другого рівня готова. Марс можна залишити позаду.
pocketsun.beyond.2|Венера. Там никогда не было жизни, зато под облаками лежит вольфрам и рений.|Venus. It has never known life, but tungsten and rhenium lie beneath the clouds.|Венера. Там ніколи не було життя, зате під хмарами лежать вольфрам і реній.
pocketsun.beyond.3|Меркурий. От Марса до него не дотянуть, только от Венеры и на ракете из её металлов.|Mercury. Out of reach from Mars, only from Venus and on a rocket made of its metals.|Меркурій. Від Марса до нього не дотягти, лише від Венери й на ракеті з її металів.
pocketsun.beyond.end|35%% запасов в одну сторону. Дерево и еду берите с собой.|35%% of your supplies one way. Bring wood and food with you.|35%% запасів в один бік. Дерево та їжу беріть із собою.
advancement.pocketsun.venus|Под облаками|Beneath the Clouds|Під хмарами
advancement.pocketsun.venus.desc|Приземлитесь на Венере|Land on Venus|Приземліться на Венері
advancement.pocketsun.tungsten|Тяжёлый металл|Heavy Metal|Важкий метал
advancement.pocketsun.tungsten.desc|Выплавьте вольфрамовый слиток|Smelt a tungsten ingot|Виплавте вольфрамовий злиток
advancement.pocketsun.bismuth|Радуга в камне|Rainbow in Stone|Веселка в камені
advancement.pocketsun.bismuth.desc|Найдите висмут в складчатом плато|Find bismuth in the folded plateau|Знайдіть вісмут у складчастому плато
advancement.pocketsun.refractory|Не боится огня|Unafraid of Fire|Не боїться вогню
advancement.pocketsun.refractory.desc|Сплавьте вольфрам, рений и жар-кристалл|Alloy tungsten, rhenium and an ember crystal|Сплавте вольфрам, реній і жар-кристал
advancement.pocketsun.metal_frost|Снег, который не тает|Snow That Never Melts|Сніг, що не тане
advancement.pocketsun.metal_frost.desc|Поднимитесь в горы, где вместо снега выпадает металл|Climb the peaks where metal falls instead of snow|Підніміться в гори, де замість снігу випадає метал
advancement.pocketsun.eruption|Первый ряд|Front Row|Перший ряд
advancement.pocketsun.eruption.desc|Окажитесь рядом с извержением на Венере|Be close to an eruption on Venus|Опиніться поруч із виверженням на Венері
pocketsun.guide.24.title|Венера|Venus|Венера
pocketsun.guide.24.text|Дорога забирает 35%% воздуха, пищи и топлива, пульт требует 70%%: хватит и на обратный путь. Полный фобоситовый скафандр держит жар пять минут, без него пятнадцать секунд. В горах прохладнее, в разломах жарче, пещеры не спасают. Отдохнуть можно в ракете или в герметичной комнате. Ячейка хладагента добавляет две минуты, готовьте её на Марсе. Дерево снаружи загорается, лёд испаряется, ничего не растёт. Вольфрам ищите на равнинах и у куполов, висмут в складчатом плато, рений и жар-кристаллы в разломах. Оттуда же металл для ракеты третьего уровня.|The trip takes 35%% of air, food and fuel, and the console asks for 70%% so that you can come back. A full phobosite suit holds the heat for five minutes, without it you have fifteen seconds. Peaks are cooler, chasms are hotter, caves do not help. Rest in the rocket or in a sealed room. A coolant cell adds two minutes, make them on Mars. Wood outside catches fire, ice boils away, nothing grows. Look for tungsten on the plains and near the domes, bismuth in the folded plateau, rhenium and ember crystals in the chasms. The tier 3 rocket will be built of these metals.|Дорога забирає 35%% повітря, їжі й палива, пульт вимагає 70%%: вистачить і на зворотний шлях. Повний фобоситовий скафандр тримає жар п'ять хвилин, без нього п'ятнадцять секунд. У горах прохолодніше, у розломах спекотніше, печери не рятують. Відпочити можна в ракеті або в герметичній кімнаті. Комірка холодоагенту додає дві хвилини, готуйте її на Марсі. Дерево зовні займається, лід випаровується, нічого не росте. Вольфрам шукайте на рівнинах і біля куполів, вісмут у складчастому плато, реній і жар-кристали в розломах. Звідти ж метал для ракети третього рівня.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang15", len(T))
