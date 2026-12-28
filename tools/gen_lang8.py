"""Тексты 2.11.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.nickel_ore|Никелевая руда|Nickel Ore|Нікелева руда
block.pocketsun.meteorite_iron|Метеоритное железо|Meteoric Iron|Метеоритне залізо
block.pocketsun.iridium_ore|Метеорит с иридием|Iridium-Bearing Meteorite|Метеорит з іридієм
block.pocketsun.lava_rope|Канатная лава|Ropy Lava|Канатна лава
block.pocketsun.spore_pod|Споровик|Spore Pod|Споровик
block.pocketsun.grounding_rod|Заземлитель|Grounding Rod|Заземлювач
item.pocketsun.raw_nickel|Рудный никель|Raw Nickel|Рудний нікель
item.pocketsun.nickel_ingot|Никелевый слиток|Nickel Ingot|Нікелевий зливок
item.pocketsun.raw_iridium|Рудный иридий|Raw Iridium|Рудний іридій
item.pocketsun.iridium_ingot|Иридиевый слиток|Iridium Ingot|Іридієвий зливок
item.pocketsun.silicon|Кремний|Silicon|Кремній
item.pocketsun.cryo_gel|Гель тихоходки|Tardigrade Gel|Гель тихохідки
item.pocketsun.cryo_gel.tip|Минуту защищает от ударов и жара и восполняет две минуты воздуха. Набирают в стеклянную бутылку.|Protects from blows and heat for a minute and restores two minutes of air. Collected with a glass bottle.|Хвилину захищає від ударів і жару та поповнює дві хвилини повітря. Набирають у скляну пляшку.
item.pocketsun.grounding_strap|Антистатический браслет|Anti-Static Strap|Антистатичний браслет
item.pocketsun.grounding_strap.tip|Пока лежит в инвентаре, скафандр не копит заряд в бурю.|While carried, your suit gathers no charge in storms.|Поки лежить в інвентарі, скафандр не накопичує заряд у бурю.
item.pocketsun.tardigrade_spawn_egg|Яйцо призыва: гигантская тихоходка|Giant Tardigrade Spawn Egg|Яйце виклику: гігантська тихохідка
item.pocketsun.silicon_worm_spawn_egg|Яйцо призыва: кремниевый червь|Silicon Worm Spawn Egg|Яйце виклику: кремнієвий черв'як
entity.pocketsun.tardigrade|Гигантская тихоходка|Giant Tardigrade|Гігантська тихохідка
entity.pocketsun.silicon_worm|Кремниевый червь|Silicon Worm|Кремнієвий черв'як
biome.pocketsun.olympus_plateau|Вулканическое плато|Volcanic Plateau|Вулканічне плато
pocketsun.tardigrade.wait|Тихоходка ещё не набралась сил|The tardigrade has not recovered yet|Тихохідка ще не набралася сил
pocketsun.scanner.volcano|Ближайший вулкан: %s блоков, %s|Nearest volcano: %s blocks, %s|Найближчий вулкан: %s блоків, %s
pocketsun.meteorite|В небе вспыхнул метеорит|A meteorite flares across the sky|У небі спалахнув метеорит
pocketsun.meteorite.down|Метеорит упал: X %s, Z %s. В ядре может быть иридий.|A meteorite landed at X %s, Z %s. Its core may hold iridium.|Метеорит упав: X %s, Z %s. У ядрі може бути іридій.
pocketsun.eclipse|Фобос закрывает солнце|Phobos is crossing the sun|Фобос закриває сонце
pocketsun.static.shock|Разряд статики! Держите при себе браслет или касайтесь заземлителя|Static shock! Carry a strap or touch a grounding rod|Розряд статики! Носіть браслет або торкайтеся заземлювача
pocketsun.static.machine|Буря закоротила станок: %s. Нужен заземлитель|The storm shorted a machine: %s. It needs a grounding rod|Буря закоротила верстат: %s. Потрібен заземлювач
pocketsun.static.rover|Марсоход отключился от разряда. Сейчас перезапустится|The rover shut down from a discharge. Restarting|Марсохід вимкнувся від розряду. Зараз перезапуститься
pocketsun.static.rod|Заземлитель работает: %s блоков вокруг в безопасности|Grounding works: %s blocks around are safe|Заземлювач працює: %s блоків навколо в безпеці
pocketsun.static.loose|Стержень не касается грунта. Поставьте его на землю или на металл, уходящий в грунт|The rod does not reach the ground. Put it on soil or on metal that goes into it|Стрижень не торкається ґрунту. Поставте його на землю або на метал, що йде в ґрунт
death.attack.pocketsun.static|%1$s не заземлился в бурю|%1$s was not grounded in the storm|%1$s не заземлився в бурю
death.attack.pocketsun.static.player|%1$s не заземлился в бурю, сражаясь с %2$s|%1$s was not grounded while fighting %2$s|%1$s не заземлився в бурю, б'ючись із %2$s
pocketsun.configuration.staticCharge|Статическое электричество в бурю|Static charge in storms|Статична електрика в бурю
pocketsun.configuration.suitSound|Глухой звук в скафандре|Muffled sound in the suit|Приглушений звук у скафандрі
advancement.pocketsun.volcano|Крыша Марса|The Roof of Mars|Дах Марса
advancement.pocketsun.volcano.desc|Поднимитесь на вулканическое плато|Climb onto a volcanic plateau|Підніміться на вулканічне плато
advancement.pocketsun.meteorite|Гость издалека|A Guest from Afar|Гість здалеку
advancement.pocketsun.meteorite.desc|Окажитесь рядом с упавшим метеоритом|Be near when a meteorite lands|Опиніться поруч із метеоритом, що впав
advancement.pocketsun.tardigrade|Самое живучее существо|The Toughest Creature Alive|Найживучіша істота
advancement.pocketsun.tardigrade.desc|Соберите гель гигантской тихоходки|Collect gel from a giant tardigrade|Зберіть гель гігантської тихохідки
pocketsun.guide.15.title|Вулканы и метеориты|Volcanoes and Meteorites|Вулкани й метеорити
pocketsun.guide.15.text|Далеко от места посадки стоят потухшие вулканы. Сканер покажет направление на ближайший. На вершине двойная кальдера и жерло, под ним пустая магматическая камера. От неё к подножию тянутся лавовые трубки, по ним можно войти снизу. Только там есть никель. Иридий падает с неба: в ядре метеорита его несколько жил, а место падения придёт сообщением. В пещерах живут тихоходки, с них бутылкой собирают гель. Кремниевые черви слепы и ползут на звук кирки: крадитесь.|Extinct volcanoes stand far from the landing site. The scanner points to the nearest one. At the top is a double caldera with a vent, and under it an empty magma chamber. Lava tubes run from it to the foot, so you can enter from below. Nickel is found only there. Iridium falls from the sky: a meteorite's core holds a few veins, and a message tells you where it landed. Tardigrades live in caves; collect their gel with a bottle. Silicon worms are blind and crawl toward the sound of a pickaxe: sneak.|Далеко від місця посадки стоять згаслі вулкани. Сканер покаже напрямок на найближчий. На вершині подвійна кальдера й жерло, під ним порожня магматична камера. Від неї до підніжжя тягнуться лавові трубки, ними можна зайти знизу. Лише там є нікель. Іридій падає з неба: у ядрі метеорита його кілька жил, а місце падіння надійде повідомленням. У печерах живуть тихохідки, з них пляшкою збирають гель. Кремнієві черв'яки сліпі й повзуть на звук кайла: крадіться.
pocketsun.guide.16.title|Заряд бури|Storm Charge|Заряд бурі
pocketsun.guide.16.text|В бурю пыль трётся о скафандр и копит заряд. Столбик с молнией рядом с баллонами показывает, сколько его. Тронете металл, и ударит током, а станок ненадолго отключится. Помогут антистатический браслет в инвентаре или заземлитель: коснитесь его, и заряд уйдёт. Станки под открытым небом буря коротит, если в 14 блоках нет заземлителя, а марсоход глохнет. Складные купола ставят заземлитель сами. Стержень ещё и ловит молнии: рядом с аккумулятором он его подзарядит.|In a storm, dust rubs against your suit and builds up charge. The bar with a bolt beside your tanks shows how much. Touch metal and you get a shock, and the machine shuts down for a moment. An anti-static strap in your inventory helps, or touch a grounding rod to drain it. Storms short out open-air machines with no rod within 14 blocks, and rovers stall. Folding domes place a rod by themselves. A rod also catches lightning: next to a battery bank, it charges it.|У бурю пил треться об скафандр і накопичує заряд. Стовпчик із блискавкою біля балонів показує, скільки його. Торкнетеся металу, і вдарить струмом, а верстат ненадовго вимкнеться. Допоможуть антистатичний браслет в інвентарі або заземлювач: торкніться його, і заряд стече. Верстати просто неба буря коротить, якщо в 14 блоках немає заземлювача, а марсохід глухне. Складані куполи ставлять заземлювач самі. Стрижень ще й ловить блискавки: поруч з акумулятором він його підзарядить.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang8", len(T))
