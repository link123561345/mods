"""Тексты 3.2.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.crystal_packer|Упаковщик кристаллов|Crystal Packer|Пакувальник кристалів
item.pocketsun.empty_fuel_rod|Пустой топливный стержень|Empty Fuel Rod|Порожній паливний стрижень
item.pocketsun.deimos_fuel_rod|Стержень с кристаллами Деймоса|Deimos Fuel Rod|Стрижень із кристалами Деймоса
item.pocketsun.phobosite_suit_helmet|Фобоситовый шлем|Phobosite Helmet|Фобоситовий шолом
item.pocketsun.phobosite_suit_chestplate|Фобоситовый скафандр|Phobosite Suit|Фобоситовий скафандр
item.pocketsun.phobosite_suit_leggings|Фобоситовые штаны|Phobosite Leggings|Фобоситові штани
item.pocketsun.phobosite_suit_boots|Фобоситовые ботинки|Phobosite Boots|Фобоситові черевики
pocketsun.suit2.air|Сам добывает кислород: запас не кончается|Makes its own oxygen: the supply never runs out|Сам добуває кисень: запас не закінчується
pocketsun.suit2.shield|Полный комплект держит радиацию пять минут|A full set holds back radiation for five minutes|Повний комплект тримає радіацію п'ять хвилин
pocketsun.radiation.low|Защита от радиации: осталась минута. Уйдите под крышу или под землю|Radiation shield: one minute left. Get under a roof or underground|Захист від радіації: лишилася хвилина. Сховайтеся під дах або під землю
pocketsun.radiation.over|Защита выгорела|The shield has burned out|Захист вигорів
death.attack.pocketsun.radiation|Радиация сожгла игрока %1$s|%1$s was burned by radiation|Радіація спалила гравця %1$s
death.attack.pocketsun.radiation.player|Радиация сожгла игрока %1$s, пока тот сражался с %2$s|%1$s was burned by radiation while fighting %2$s|Радіація спалила гравця %1$s, поки той бився з %2$s
pocketsun.rocket.stage5|Фобоситовый корпус|Phobosite Hull|Фобоситовий корпус
pocketsun.rocket.stage6|Кристальные фильтры|Crystal Filters|Кристальні фільтри
pocketsun.rocket.stage7|Двигатели второго уровня|Tier 2 Engines|Двигуни другого рівня
pocketsun.rocket.stage8|Щит от радиации|Radiation Shield|Щит від радіації
pocketsun.rocket.stage5.done|Корпус заменён|Hull replaced|Корпус замінено
pocketsun.rocket.stage6.done|Фильтры поют|The filters are singing|Фільтри співають
pocketsun.rocket.stage7.done|Двигатели на кристаллах|Engines run on crystals|Двигуни на кристалах
pocketsun.table.rocket.second|Ракета уже летает. Эти детали поднимут её до второго уровня.|The rocket already flies. These parts raise it to tier 2.|Ракета вже літає. Ці деталі піднімуть її до другого рівня.
pocketsun.flight.fill2|«+» берёт из инвентаря баллоны, любую еду и стержни с кристаллами Деймоса.|"+" takes canisters, any food and Deimos fuel rods from your inventory.|«+» бере з інвентаря балони, будь-яку їжу та стрижні з кристалами Деймоса.
pocketsun.flight.pick2|Ракета второго уровня дотянет до Венеры и Меркурия. Посадка там появится в следующей главе.|A tier 2 rocket can reach Venus and Mercury. Landing there comes in the next chapter.|Ракета другого рівня дотягне до Венери й Меркурія. Посадка там з'явиться в наступному розділі.
pocketsun.beyond.1|Марс остаётся позади. Ракета второго уровня готова к дальней дороге.|Mars falls behind. The tier 2 rocket is ready for the long road.|Марс лишається позаду. Ракета другого рівня готова до далекої дороги.
pocketsun.beyond.2|Венера. Под облаками лежат руды, которых нет больше нигде.|Venus. Under the clouds lie ores found nowhere else.|Венера. Під хмарами лежать руди, яких немає більше ніде.
pocketsun.beyond.3|Меркурий. Его металл не боится самого Солнца.|Mercury. Its metal does not fear the Sun itself.|Меркурій. Його метал не боїться самого Сонця.
pocketsun.beyond.4|Без руд Венеры и Меркурия до газовых гигантов не дойти.|Without the ores of Venus and Mercury the gas giants stay out of reach.|Без руд Венери й Меркурія до газових гігантів не дійти.
pocketsun.beyond.end|следующая глава: Венера|next chapter: Venus|наступний розділ: Венера
advancement.pocketsun.fuel2|Топливо второго уровня|Tier 2 Fuel|Паливо другого рівня
advancement.pocketsun.fuel2.desc|Упакуйте кристаллы Деймоса в топливный стержень|Pack Deimos crystals into a fuel rod|Запакуйте кристали Деймоса в паливний стрижень
advancement.pocketsun.suit2|Дышит сам|Breathes on Its Own|Дихає сам
advancement.pocketsun.suit2.desc|Соберите полный фобоситовый скафандр|Assemble the full phobosite suit|Зберіть повний фобоситовий скафандр
advancement.pocketsun.rocket2|Дальше Марса|Beyond Mars|Далі за Марс
advancement.pocketsun.rocket2.desc|Улучшите ракету до второго уровня|Upgrade the rocket to tier 2|Покращте ракету до другого рівня
pocketsun.guide.22.title|Второй уровень|Tier Two|Другий рівень
pocketsun.guide.22.text|Упаковщик прессует четыре кристалла Деймоса в пустой стержень: это топливо второго уровня. На сборочном столе в ракете после первого уровня открываются ещё четыре этапа: фобоситовый корпус, фильтры, двигатели и щит. Пока улучшаете, ракета летает как раньше. Готовая ракета заправляется только стержнями. Фобоситовый скафандр собирают поверх обычного: шлем сам даёт кислород, полный комплект держит радиацию Венеры и Меркурия пять минут. Под крышей и под землёй защита восстанавливается.|The packer presses four Deimos crystals into an empty rod: that is tier 2 fuel. After tier 1 the assembly table in the rocket opens four more stages: phobosite hull, filters, engines and shield. The rocket still flies while you upgrade it. The finished rocket only takes fuel rods. The phobosite suit is built on top of the ordinary one: the helmet makes oxygen, and a full set holds back the radiation of Venus and Mercury for five minutes. The shield recovers under a roof or underground.|Пакувальник пресує чотири кристали Деймоса в порожній стрижень: це паливо другого рівня. На складальному столі в ракеті після першого рівня відкриваються ще чотири етапи: фобоситовий корпус, фільтри, двигуни й щит. Поки покращуєте, ракета літає як раніше. Готова ракета заправляється лише стрижнями. Фобоситовий скафандр збирають поверх звичайного: шолом сам дає кисень, повний комплект тримає радіацію Венери й Меркурія п'ять хвилин. Під дахом і під землею захист відновлюється.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang12", len(T))
