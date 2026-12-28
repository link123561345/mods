"""Тексты 3.3.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """item.pocketsun.phobosite_fin|Фобоситовый стабилизатор|Phobosite Fin|Фобоситовий стабілізатор
item.pocketsun.phobosite_nose_cone|Фобоситовый обтекатель|Phobosite Nose Cone|Фобоситовий обтічник
item.pocketsun.crystal_filter|Кристальный фильтр|Crystal Filter|Кристальний фільтр
item.pocketsun.crystal_engine|Кристальный двигатель|Crystal Engine|Кристальний двигун
item.pocketsun.crystal_tank|Кристальный бак|Crystal Tank|Кристальний бак
item.pocketsun.deep_navigation_core|Ядро дальней навигации|Deep Navigation Core|Ядро далекої навігації
pocketsun.rocket.stage5|Корпус|Hull|Корпус
pocketsun.rocket.stage6|Жизнеобеспечение|Life Support|Життєзабезпечення
pocketsun.rocket.stage7|Топливо|Fuel|Паливо
pocketsun.rocket.stage8|Навигация|Navigation|Навігація
pocketsun.rocket.stage5.done|Корпус второго уровня|Tier 2 Hull|Корпус другого рівня
pocketsun.rocket.stage6.done|Фильтры дышат|The filters are breathing|Фільтри дихають
pocketsun.rocket.stage7.done|Двигатели на кристаллах|Engines run on crystals|Двигуни на кристалах
pocketsun.flight.left|Снаружи остались: %s. Нажмите «Лететь» ещё раз, чтобы улететь без них.|Still outside: %s. Press "Launch" again to leave without them.|Зовні лишилися: %s. Натисніть «Летіти» ще раз, щоб полетіти без них.
pocketsun.recall.hint|Ракета стоит на теле «%s». Щёлкните по пульту крадучись, чтобы вызвать её домой.|The rocket is on %s. Sneak-click the console to call it home.|Ракета стоїть на тілі «%s». Клацніть по пульту крадькома, щоб викликати її додому.
pocketsun.recall.busy|Ракета с экипажем: %s|The rocket is there with a crew: %s|Ракета з екіпажем: %s
pocketsun.recall.go|Ракета возвращается: %s, Марс|The rocket is on its way: %s to Mars|Ракета повертається: %s, Марс
pocketsun.rescue.offer|Ракеты здесь нет. Нажмите сюда, чтобы вернуться на Марс в спасательной капсуле.|There is no rocket here. Click to return to Mars in a rescue pod.|Ракети тут немає. Натисніть сюди, щоб повернутися на Марс у рятувальній капсулі.
pocketsun.rescue.no|Капсула не нужна: ракета рядом или вы не на спутнике|No need for a pod: the rocket is here or you are not on a moon|Капсула не потрібна: ракета поруч або ви не на супутнику
pocketsun.sun.ops|На сервере карманное солнце ставит только оператор. Это меняется в настройке sunForOps.|On a server only an operator can place the Pocket Sun. The sunForOps setting changes this.|На сервері кишенькове сонце ставить лише оператор. Це змінюється в налаштуванні sunForOps.
pocketsun.guide.22.text|Упаковщик прессует четыре кристалла Деймоса в пустой стержень: это топливо второго уровня. На сборочном столе в ракете открываются те же четыре этапа, что у первой: корпус, жизнеобеспечение, топливо и навигация, но с деталями из фобосита и кристаллов. Для ядра дальней навигации нужен кристалл данных из построек предшественников. Пока улучшаете, ракета летает как раньше. Готовая заправляется только стержнями. Фобоситовый скафандр собирают поверх обычного: шлем сам даёт кислород, полный комплект держит радиацию Венеры и Меркурия пять минут.|The packer presses four Deimos crystals into an empty rod: that is tier 2 fuel. The assembly table in the rocket opens the same four stages as before: hull, life support, fuel and navigation, now with phobosite and crystal parts. The deep navigation core needs a data crystal from the predecessors' ruins. The rocket still flies while you upgrade it. The finished one only takes fuel rods. The phobosite suit is built on top of the ordinary one: the helmet makes oxygen, and a full set holds back the radiation of Venus and Mercury for five minutes.|Пакувальник пресує чотири кристали Деймоса в порожній стрижень: це паливо другого рівня. На складальному столі в ракеті відкриваються ті самі чотири етапи, що й у першої: корпус, життєзабезпечення, паливо й навігація, але з деталями з фобоситу та кристалів. Для ядра далекої навігації потрібен кристал даних із споруд попередників. Поки покращуєте, ракета літає як раніше. Готова заправляється лише стрижнями. Фобоситовий скафандр збирають поверх звичайного: шолом сам дає кисень, повний комплект тримає радіацію Венери й Меркурія п'ять хвилин.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang13", len(T))
