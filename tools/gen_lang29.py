"""Тексты концовки. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """block.pocketsun.earth_cradle|Ложе в ране Земли|Cradle in Earth's Wound|Ложе в рані Землі
block.pocketsun.earth_anchor|Якорь экспедиции|Expedition Anchor|Якір експедиції
block.pocketsun.cucumbers|Огурцы Тараса|Taras's Cucumbers|Огірки Тараса
item.pocketsun.cucumber|Огурец|Cucumber|Огірок
entity.pocketsun.crewmate|Член экспедиции|Expedition Member|Член експедиції
pocketsun.sun.once|Одного раза хватило.|Once was enough.|Одного разу вистачило.
pocketsun.flight.nocore|Без Сердца системы там нечего делать: возьмите его с собой|There is nothing to do there without the Heart of the System: bring it with you|Без Серця системи там нічого робити: візьміть його з собою
pocketsun.body.earth.about|Рана ещё тёплая. Осколки коры висят над ней.|The wound is still warm. Shards of crust hang above it.|Рана ще тепла. Уламки кори висять над нею.
pocketsun.body.earth.about.home|Дом. Он снова на месте.|Home. It is back where it belongs.|Дім. Він знову на місці.
pocketsun.earth.title|Земля|Earth|Земля
pocketsun.earth.title.sub|То, что от неё осталось|What is left of it|Те, що від неї лишилося
pocketsun.ending.empty|Ложе пустое. Сюда ложится Сердце системы|The cradle is empty. The Heart of the System belongs here|Ложе порожнє. Сюди лягає Серце системи
pocketsun.ending.hold|Якоря ещё не держат. Встаньте рядом с каждым|The anchors do not hold yet. Stand beside each one|Якорі ще не тримають. Станьте поруч із кожним
pocketsun.ending.shard|Последний осколок|The Last Shard|Останній уламок
pocketsun.ending.shard.sub|Он всё это время был внутри|It was inside all along|Він весь цей час був усередині
pocketsun.ending.radio|%s: %s|%s: %s|%s: %s
pocketsun.ending.start|Вижу вас! Это осколок того самого солнца. Вокруг пять якорей, стойте у каждого, пока не загорится. От волны прыгайте!|I see you! That is a shard of the same sun. There are five anchors around it, stand by each until it lights. Jump over the waves!|Бачу вас! Це уламок того самого сонця. Навколо п'ять якорів, стійте біля кожного, доки не засвітиться. Від хвилі стрибайте!
pocketsun.ending.anchor|Якорь держит %s. Постойте рядом, пока он не загорится|This anchor belongs to %s. Stand beside it until it lights|Якір тримає %s. Постійте поруч, доки він не засвітиться
pocketsun.ending.anchor.lit|%s держит|%s is holding|%s тримає
pocketsun.ending.name.taras|Тарас|Taras|Тарас
pocketsun.ending.name.ingrid|Ингрид|Ingrid|Інґрід
pocketsun.ending.name.samir|Самир|Samir|Самір
pocketsun.ending.name.yun|Юн|Yun|Юн
pocketsun.ending.name.anna|Анна|Anna|Анна
pocketsun.ending.taras|Держу! Я эти якоря из рельсов сварил, на Марсе. Говорил же, пригодятся.|Got it! I welded these anchors from rails, back on Mars. Told you they would come in handy.|Тримаю! Я ці якорі з рейок зварив, на Марсі. Казав же, знадобляться.
pocketsun.ending.ingrid|Кора подо мной живая. Двадцать восемь миров осмотрела, а красивее камня не нашла.|The crust under me is alive. I have studied twenty eight worlds and never found a lovelier rock.|Кора піді мною жива. Двадцять вісім світів оглянула, а гарнішого каменя не знайшла.
pocketsun.ending.samir|Слышу ваш пульс. И её тоже. Все поём, это предписание врача!|I can hear your pulse. Hers too. Everybody sing, doctor's orders!|Чую ваш пульс. І її теж. Усі співаємо, це припис лікаря!
pocketsun.ending.yun|Я здесь, прямо над вами. Видите огонёк? Фонарь всё ещё горит.|I am right above you. See the light? The lamp is still burning.|Я тут, просто над вами. Бачите вогник? Ліхтар досі горить.
pocketsun.ending.anna|Пять якорей держат. Нужен шестой. Мы всегда знали, что это будете вы.|Five anchors hold. We need a sixth. We always knew it would be you.|П'ять якорів тримають. Потрібен шостий. Ми завжди знали, що це будете ви.
pocketsun.ending.calm|Осколок затих|The Shard Is Quiet|Уламок затих
pocketsun.ending.calm.sub|Положите руку на ложе. Шестой якорь это вы|Lay your hand on the cradle. You are the sixth anchor|Покладіть руку на ложе. Шостий якір це ви
pocketsun.ending.sign.1|Огурцы.|Cucumbers.|Огірки.
pocketsun.ending.sign.2|Не топтать! Т.|Keep off! T.|Не топтати! Т.
pocketsun.ending.watered|Огурцы политы. Обещание выполнено|The cucumbers are watered. Promise kept|Огірки полито. Обіцянку виконано
pocketsun.ending.birth.1|Земля ещё тёплая.|Earth is still warm.|Земля ще тепла.
pocketsun.ending.birth.2|Её держат шестеро.|Six of us are holding it.|Її тримають шестеро.
pocketsun.ending.birth.3|Рана закрылась.|The wound closed.|Рана загоїлася.
pocketsun.ending.birth.4|Сначала камень остыл и стал землёй.|First the stone cooled and became ground.|Спершу камінь вистиг і став землею.
pocketsun.ending.birth.5|Потом вернулась вода, а за ней всё остальное.|Then the water came back, and everything else after it.|Потім повернулася вода, а за нею все інше.
pocketsun.ending.birth.6|Кто-то на орбите мигнул фонарём.|Somebody in orbit blinked a lamp.|Хтось на орбіті блимнув ліхтарем.
pocketsun.ending.birth.7|И Земля мигнула в ответ.|And Earth blinked back.|І Земля блимнула у відповідь.
pocketsun.ending.home|ДОМ|HOME|ДІМ
pocketsun.ending.home.1|Дом стоит. Стол тоже. И стульев ровно шесть.|The house stands. So does the table. And there are exactly six chairs.|Дім стоїть. Стіл теж. І стільців рівно шість.
pocketsun.ending.home.2|С неба идут пять огней.|Five lights are coming down.|З неба йдуть п'ять вогнів.
pocketsun.ending.home.3|«Подвиньте стулья! Мы умираем с голоду».|"Move the chairs! We are starving."|«Посуньте стільці! Ми вмираємо з голоду».
pocketsun.ending.home.4|И полейте, пожалуйста, огурцы.|And please, water the cucumbers.|І полийте, будь ласка, огірки.
pocketsun.ending.crew|Экспедиция|The Expedition|Експедиція
pocketsun.ending.credit.1|Анна Вегнер, командир|Anna Wegner, commander|Анна Вегнер, командир
pocketsun.ending.credit.2|Тарас Коваль, инженер|Taras Koval, engineer|Тарас Коваль, інженер
pocketsun.ending.credit.3|Ингрид Хольм, геолог|Ingrid Holm, geologist|Інґрід Гольм, геолог
pocketsun.ending.credit.4|Самир Наджар, врач|Samir Najjar, doctor|Самір Наджар, лікар
pocketsun.ending.credit.5|Юн Со, пилот|Yun Seo, pilot|Юн Со, пілот
pocketsun.ending.credit.6|%s, шестой|%s, the sixth|%s, шостий
pocketsun.ending.say.taras.1|Садитесь, шестой стул ваш. Я его сам сколотил, если скрипнет, так и задумано.|Sit down, the sixth chair is yours. I built it myself, if it creaks, that is by design.|Сідайте, шостий стілець ваш. Я його сам збив, якщо рипне, так і задумано.
pocketsun.ending.say.taras.2|Огурцы видели? Весь Марс мечтал об огурцах.|Seen the cucumbers? I dreamed of cucumbers all across Mars.|Огірки бачили? Увесь Марс мріяв про огірки.
pocketsun.ending.say.taras.3|Ракету не разбирайте. Мало ли, на Плутон за солью.|Do not scrap the rocket. We might need a trip to Pluto for salt.|Ракету не розбирайте. Хтозна, на Плутон по сіль.
pocketsun.ending.say.ingrid.1|Тот камешек с Венеры теперь лежит на Эриде. Пусть думают, как он туда попал.|That pebble from Venus is on Eris now. Let them wonder how it got there.|Той камінець із Венери тепер лежить на Ериді. Хай думають, як він туди потрапив.
pocketsun.ending.say.ingrid.2|Обычная трава. Обычная! Я проверила три раза.|Ordinary grass. Ordinary! I checked three times.|Звичайна трава. Звичайна! Я перевірила тричі.
pocketsun.ending.say.ingrid.3|Здесь все породы знакомые. Как же хорошо.|I know every rock here. How good that feels.|Тут усі породи знайомі. Як же добре.
pocketsun.ending.say.samir.1|Пациент Земля. Пульс ровный. Выписываю.|Patient: Earth. Pulse steady. Discharged.|Пацієнт Земля. Пульс рівний. Виписую.
pocketsun.ending.say.samir.2|Петь обязательно. Можно фальшиво, я проверял.|Singing is mandatory. Out of tune is fine, I have tested it.|Співати обов'язково. Можна фальшиво, я перевіряв.
pocketsun.ending.say.samir.3|Дышите. Просто так, без шлема. Рекомендую.|Breathe. Just like that, no helmet. I recommend it.|Дихайте. Просто так, без шолома. Рекомендую.
pocketsun.ending.say.yun.1|Вы мигнули в ответ. Я чуть ручку управления не выронила.|You blinked back. I nearly dropped the stick.|Ви блимнули у відповідь. Я ледь ручку керування не впустила.
pocketsun.ending.say.yun.2|Посадка на траву. Первая за всю карьеру.|A landing on grass. The first in my whole career.|Посадка на траву. Перша за всю кар'єру.
pocketsun.ending.say.yun.3|Фонарь я оставила на орбите. Кому-нибудь ещё пригодится.|I left the lamp in orbit. Someone else may need it.|Ліхтар я лишила на орбіті. Комусь іще знадобиться.
pocketsun.ending.say.anna.1|Последнюю запись я адресовала шестому. Рада наконец познакомиться.|I addressed the last tablet to the sixth. Glad to meet you at last.|Останній запис я адресувала шостому. Рада нарешті познайомитися.
pocketsun.ending.say.anna.2|Экспедиция окончена. Все на месте. Я трижды пересчитала.|The expedition is over. Everyone is here. I counted three times.|Експедицію завершено. Усі на місці. Я тричі перерахувала.
pocketsun.ending.say.anna.3|Больше никаких карманных солнц. Договорились?|No more pocket suns. Deal?|Більше ніяких кишенькових сонць. Домовилися?
advancement.pocketsun.earth|Обратный билет|Return Ticket|Зворотний квиток
advancement.pocketsun.earth.desc|Вернитесь туда, где была Земля|Go back to where Earth used to be|Поверніться туди, де була Земля
advancement.pocketsun.five_anchors|Пять якорей|Five Anchors|П'ять якорів
advancement.pocketsun.five_anchors.desc|Успокойте последний осколок солнца|Calm the last shard of the sun|Заспокойте останній уламок сонця
advancement.pocketsun.sixth|Шестой|The Sixth|Шостий
advancement.pocketsun.sixth.desc|Удержите Землю вместе с экспедицией|Hold the Earth together with the expedition|Утримайте Землю разом з експедицією
advancement.pocketsun.home|Дом|Home|Дім
advancement.pocketsun.home.desc|Вернитесь домой|Come home|Поверніться додому
advancement.pocketsun.watered|Обещание|A Promise|Обіцянка
advancement.pocketsun.watered.desc|Полейте огурцы|Water the cucumbers|Полийте огірки
advancement.pocketsun.whole_story.desc|Найдите все сорок записей|Find all forty logs|Знайдіть усі сорок записів
pocketsun.log.40.title|Садиться некуда|Nowhere to land|Сідати нікуди
pocketsun.log.40.who|пилот Юн Со|Pilot Yun Seo|пілот Юн Со
pocketsun.log.40.text|Долетела. Садиться некуда: одни осколки, а под ними огонь. Зато Тарас был прав, пять якорей встали как родные. Не хватает шестого и чего-то, что напомнит ей, какой она была. Сбрасываю планшет и ухожу на орбиту. Фонарь оставляю включённым.|I made it. There is nowhere to land: only shards, and fire below them. But Taras was right, the five anchors fit as if they had grown there. We are missing a sixth, and something that will remind her what she used to be. I am dropping this tablet and going up to orbit. I will leave the lamp on.|Долетіла. Сідати нікуди: самі уламки, а під ними вогонь. Зате Тарас мав рацію, п'ять якорів стали як рідні. Бракує шостого й чогось, що нагадає їй, якою вона була. Скидаю планшет і йду на орбіту. Ліхтар лишаю ввімкненим.
death.attack.pocketsun.shard|%1$s не удержал последний осколок|%1$s could not hold the last shard|%1$s не втримав останній уламок
death.attack.pocketsun.shard.player|%1$s не удержал последний осколок|%1$s could not hold the last shard|%1$s не втримав останній уламок
pocketsun.guide.103.title|Путь домой|The Way Home|Шлях додому""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, l; T[k] = v
G = [("Соберите девятую ракету и Сердце системы. С ним в инвентаре на карте открывается Земля.", "Build the ninth rocket and the Heart of the System. With it in your inventory, Earth opens on the map.", "Зберіть дев'яту ракету й Серце системи. З ним в інвентарі на карті відкривається Земля."),
     ("Сядете вы на осколок коры. По обломкам дороги дойдите до большого осколка: в его середине рана и ложе.", "You land on a shard of crust. Follow the broken road to the big shard: the wound and the cradle are in its middle.", "Сядете ви на уламок кори. Уламками дороги дійдіть до великого уламка: у його середині рана й ложе."),
     ("Положите Сердце в ложе и держитесь: поднимется последний осколок солнца. От волны прыгайте, из огненных кругов уходите.", "Put the Heart into the cradle and brace yourself: the last shard of the sun will rise. Jump over the waves, step out of the fiery circles.", "Покладіть Серце в ложе й тримайтеся: підніметься останній уламок сонця. Від хвилі стрибайте, з вогняних кіл виходьте."),
     ("Постойте рядом с каждым из пяти якорей, пока он не загорится. Вместе с друзьями выходит быстрее.", "Stand beside each of the five anchors until it lights. With friends it goes faster.", "Постійте поруч із кожним із п'яти якорів, доки він не засвітиться. Разом із друзями виходить швидше."),
     ("Когда осколок затихнет, положите руку на ложе.", "When the shard goes quiet, lay your hand on the cradle.", "Коли уламок затихне, покладіть руку на ложе.")]
T["pocketsun.guide.103.text"] = ["\n".join(g[k] for g in G) for k in range(3)]
FIX = [(81, 1, "Оно считает открытые миры. Когда их станет 28 из 28, сердце забьётся. С ним летят домой, к Земле.", "It counts the worlds you have reached. At 28 of 28 it starts to beat. You take it home, to Earth.", "Воно рахує відкриті світи. Коли їх стане 28 із 28, серце заб'ється. З ним летять додому, до Землі.")]
for k, f in enumerate(("ru_ru", "en_us", "uk_ua")):
    d = json.load(open(L+f+".json")); d.update({a: v[k] for a, v in T.items()})
    for page, row, *v in FIX: key = f"pocketsun.guide.{page}.text"; rows = d[key].split("\n"); rows[row] = v[k]; d[key] = "\n".join(rows)
    json.dump(d, open(L+f+".json", "w"), ensure_ascii=False, indent=1)
print("lang29", len(T))
