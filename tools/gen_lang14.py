"""Тексты 3.4.0: марсиане. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """entity.pocketsun.martian|Марсианин|Martian|Марсіянин
item.pocketsun.martian_spawn_egg|Яйцо призыва: марсианин|Martian Spawn Egg|Яйце виклику: марсіянин
item.pocketsun.friend_seal|Печать друга|Seal of a Friend|Печатка друга
item.pocketsun.friend_seal.tip|Слово, которое забыли стражи. Пока печать с вами, они вас не тронут. Верховный страж стёр его навсегда.|The word the sentinels forgot. They leave you alone while you carry it. The High Sentinel has erased it for good.|Слово, яке забули вартові. Поки печатка з вами, вони вас не чіпають. Верховний вартовий стер його назавжди.
subtitles.pocketsun.martian_voice|Марсианин говорит|Martian speaks|Марсіянин говорить
pocketsun.martian.keeper|Орун, хранитель|Orun, the Keeper|Орун, хранитель
pocketsun.martian.gardener|Илая, садовница|Ilaya, the Gardener|Ілая, садівниця
pocketsun.martian.engineer|Тавр, инженер|Tavr, the Engineer|Тавр, інженер
pocketsun.martian.doctor|Сенна, врач|Senna, the Doctor|Сенна, лікарка
pocketsun.martian.stargazer|Вейр, звездочёт|Veir, the Stargazer|Вейр, зоречет
pocketsun.martian.kid1|Нури|Nuri|Нурі
pocketsun.martian.kid2|Кай|Kai|Кай
pocketsun.martian.offended|Мы проспали тысячу лет не для того, чтобы нас снова били. Приходи завтра.|We did not sleep a thousand years to be struck again. Come back tomorrow.|Ми проспали тисячу років не для того, щоб нас знову били. Приходь завтра.
pocketsun.martian.keeper.say1|Я записал твоё имя первым на новой стене. Старая закончилась.|I carved your name first on the new wall. The old one ran out of room.|Я вирізьбив твоє ім'я першим на новій стіні. На старій скінчилося місце.
pocketsun.martian.keeper.say2|Одиннадцать ковчегов ушли к вам. Посмотри на своих людей внимательно: может, мы родня.|Eleven arks left for your world. Look closely at your people: we may be family.|Одинадцять ковчегів пішли до вас. Придивися до своїх людей: може, ми родичі.
pocketsun.martian.keeper.say3|Солнце нельзя держать в кармане. Нам понадобилась тысяча лет, чтобы это выучить.|A sun does not belong in a pocket. It took us a thousand years to learn that.|Сонце не можна тримати в кишені. Нам знадобилася тисяча років, щоб це вивчити.
pocketsun.martian.keeper.say4|Если найдёшь глиняных кукол или идолов, принеси. Детям нужно знать, во что играли до них.|If you find clay dolls or idols, bring them. Children should know what others played with before them.|Якщо знайдеш глиняних ляльок чи ідолів, принеси. Дітям треба знати, чим гралися до них.
pocketsun.martian.gardener.say1|Лишайник пережил нас, как я и говорила. Но пшеница вкуснее.|The lichen outlived us, as I said it would. Wheat tastes better, though.|Лишайник пережив нас, як я й казала. Але пшениця смачніша.
pocketsun.martian.gardener.say2|Земля пахнет дождём. Я забыла этот запах, а руки помнят.|The soil smells of rain. I forgot that smell, but my hands remember.|Земля пахне дощем. Я забула цей запах, а руки пам'ятають.
pocketsun.martian.gardener.say3|Принеси семян с твоей планеты. Они не похожи на наши, и это прекрасно.|Bring seeds from your world. They are nothing like ours, and that is wonderful.|Принеси насіння зі своєї планети. Воно не схоже на наше, і це чудово.
pocketsun.martian.gardener.say4|Не топчи грядки. Тысяча лет без огорода, имей совесть.|Mind the beds. A thousand years without a garden, have a heart.|Не топчи грядки. Тисяча років без городу, май совість.
pocketsun.martian.engineer.say1|Зеркала на орбите твоя работа? Мы рисовали такие же, но не успели.|Are those mirrors in orbit yours? We drew the same ones and ran out of time.|Дзеркала на орбіті твоя робота? Ми малювали такі самі, але не встигли.
pocketsun.martian.engineer.say2|Я помогал собирать то самое солнце. С тех пор всё проверяю дважды.|I helped to build that sun. I have checked everything twice ever since.|Я допомагав збирати те саме сонце. Відтоді все перевіряю двічі.
pocketsun.martian.engineer.say3|Титан, медь, красная пыль. Неси, остальное я сделаю из воздуха. Он теперь есть.|Titanium, copper, red dust. Bring them, and I will make the rest from air. We have air now.|Титан, мідь, червоний пил. Неси, решту я зроблю з повітря. Воно тепер є.
pocketsun.martian.engineer.say4|Твоя ракета криво стоит. Нет, не криво. Показалось.|Your rocket stands crooked. No, it does not. My mistake.|Твоя ракета криво стоїть. Ні, не криво. Здалося.
pocketsun.martian.doctor.say1|Тысяча лет, а дальше я не считала. Кажется, я ошиблась всего на два дня.|A thousand years, and I did not count beyond that. It seems I was off by two days.|Тисяча років, а далі я не рахувала. Здається, я помилилася лише на два дні.
pocketsun.martian.doctor.say2|Пульс ровный, лёгкие чистые. Дыши, это теперь бесплатно.|Steady pulse, clear lungs. Breathe, it is free now.|Пульс рівний, легені чисті. Дихай, це тепер безкоштовно.
pocketsun.martian.doctor.say3|Гель тихоходки держит холод и не трогает живое. Без неё мы бы не проснулись.|Tardigrade gel holds the cold and spares the living. Without it we would not have woken.|Гель тихохідки тримає холод і не чіпає живе. Без неї ми б не прокинулися.
pocketsun.martian.doctor.say4|Приноси серу и пустые бутылки. Лекарства сами себя не сварят.|Bring sulfur and empty bottles. Medicine does not brew itself.|Принось сірку й порожні пляшки. Ліки самі себе не зварять.
pocketsun.martian.stargazer.say1|На ночной стороне вашей планеты когда-то горел один костёр. Потом два. Я считал их каждую ночь.|One fire once burned on the night side of your world. Then two. I counted them every night.|На нічному боці вашої планети колись горіло одне багаття. Потім два. Я рахував їх щоночі.
pocketsun.martian.stargazer.say2|Фобос падает на нас. Не спеши, у него ещё пятьдесят миллионов лет.|Phobos is falling toward us. No hurry, it has fifty million years left.|Фобос падає на нас. Не поспішай, у нього ще п'ятдесят мільйонів років.
pocketsun.martian.stargazer.say3|Второе солнце ещё спит. Пожалуйста, пусть спит.|The second sun is still asleep. Please, let it sleep.|Друге сонце ще спить. Будь ласка, нехай спить.
pocketsun.martian.stargazer.say4|Кристаллы Деймоса поют, если приложить к уху. Инженер говорит, что это не так. Он не слушал.|Deimos crystals sing if you hold them to your ear. The engineer says they do not. He has not listened.|Кристали Деймоса співають, якщо прикласти до вуха. Інженер каже, що ні. Він не слухав.
pocketsun.martian.kid1.say1|Вода мокрая! Ты знал?|Water is wet! Did you know?|Вода мокра! Ти знав?
pocketsun.martian.kid1.say2|А у вас на Земле тоже каждый вечер небо синее?|Is the sunset blue on your Earth too?|А у вас на Землі теж щовечора небо синє?
pocketsun.martian.kid2.say1|Догоняй!|Catch me!|Доганяй!
pocketsun.martian.kid2.say2|Дедушка Орун говорит, что ты с неба. Я тоже хочу с неба.|Grandpa Orun says you came from the sky. I want to come from the sky too.|Дідусь Орун каже, що ти з неба. Я теж хочу з неба.
pocketsun.wake.knock|Подо льдом что-то стучит. Сканер сигналов покажет дорогу к ледяному склепу.|Something is knocking under the ice. The signal scanner will show the way to the frost crypt.|Під кригою щось стукає. Сканер сигналів покаже дорогу до крижаного склепу.
pocketsun.wake.early|Фонарь горит. Лёд ответил тихим треском, но воздух ещё слишком тонкий: %s%% из %s%%.|The lantern is lit. The ice answered with a quiet crack, but the air is still too thin: %s%% of %s%%.|Ліхтар горить. Крига відповіла тихим тріском, але повітря ще надто тонке: %s%% із %s%%.
pocketsun.wake.crypt|Стук из ледяного склепа: %s м, %s. Записи просят оставить там фонарь.|Knocking from the frost crypt: %s m, %s. The records ask to leave a lantern there.|Стукіт із крижаного склепу: %s м, %s. Записи просять залишити там ліхтар.
pocketsun.wake.title|Тысяча лет прошла|A Thousand Years Have Passed|Тисяча років минула
pocketsun.wake.title.sub|Кто-то оставил им фонарь|Someone left them a lantern|Хтось залишив їм ліхтар
pocketsun.wake.line1|Тихо. Вы слышите? Наверху ветер. Настоящий, с водой.|Hush. Do you hear it? There is wind above. Real wind, with water in it.|Тихо. Чуєте? Нагорі вітер. Справжній, з водою.
pocketsun.wake.line2|Мы просили не будить нас. Ты и не будил. Ты просто оставил свет.|We asked you not to wake us. You did not. You only left a light.|Ми просили не будити нас. Ти й не будив. Ти просто залишив світло.
pocketsun.wake.line3|Возьми. Это слово «друг». Наши стражи забыли его, а мы нет.|Take this. It is the word "friend". Our sentinels forgot it. We did not.|Візьми. Це слово «друг». Наші вартові забули його, а ми ні.
pocketsun.wake.line4|Мы пойдём к реке. Приходи, когда увидишь дым.|We are going to the river. Come when you see the smoke.|Ми підемо до річки. Приходь, коли побачиш дим.
pocketsun.wake.where|Посёлок марсиан: %s м, %s|Martian settlement: %s m, %s|Селище марсіян: %s м, %s
pocketsun.wake.built|Марсиане достроили посёлок у реки|The Martians have finished their settlement by the river|Марсіяни добудували селище біля річки
pocketsun.wake.kids|В посёлке у реки слышны детские голоса|Children's voices can be heard in the settlement by the river|У селищі біля річки чути дитячі голоси
pocketsun.wake.lost|%s больше не с нами. Придёт кто-то другой из льда, но не скоро.|%s is gone. Another will come from the ice, but not soon.|%s більше не з нами. Прийде хтось інший з криги, але не скоро.
pocketsun.wake.wet|Дети бегали к воде и вернулись с мокрыми ногами. Как написано в первой записи.|The children ran to the water and came back with wet feet. Just as the first record says.|Діти бігали до води й повернулися з мокрими ногами. Як написано в першому записі.
pocketsun.village|Новый берег|New Shore|Новий берег
pocketsun.village.sub|Здесь снова живут|Someone lives here again|Тут знову живуть
pocketsun.village.new|Первый дым над Марсом|The first smoke over Mars|Перший дим над Марсом
advancement.pocketsun.awakening|Фонарь во льду|A Lantern in the Ice|Ліхтар у кризі
advancement.pocketsun.awakening.desc|Оставьте фонарь у саркофагов ледяного склепа, когда на Марсе можно дышать|Leave a lantern by the sarcophagi of the frost crypt once Mars can be breathed|Залиште ліхтар біля саркофагів крижаного склепу, коли на Марсі можна дихати
advancement.pocketsun.river_folk|Новый берег|New Shore|Новий берег
advancement.pocketsun.river_folk.desc|Найдите посёлок марсиан у реки|Find the Martian settlement by the river|Знайдіть селище марсіян біля річки
advancement.pocketsun.trade_martian|Древние монеты в ходу|Ancient Coins Still Work|Стародавні монети в обігу
advancement.pocketsun.trade_martian.desc|Поторгуйте с марсианином|Trade with a Martian|Поторгуйте з марсіянином
advancement.pocketsun.wet_feet|Мокрые ноги|Wet Feet|Мокрі ноги
advancement.pocketsun.wet_feet.desc|Увидьте, как марсианские дети бегут к воде|See Martian children run to the water|Побачте, як марсіянські діти біжать до води
pocketsun.guide.23.title|Те, кто ждал|Those Who Waited|Ті, хто чекав
pocketsun.guide.23.text|Когда терраформирование дойдёт до 95%, из ледяного склепа донесётся стук. Поставьте фонарь у саркофагов, можно и заранее: этого хватит. Проснувшиеся уйдут к реке и построят посёлок. Дорогу к склепу и к посёлку показывает сканер сигналов. Марсиане торгуют за древние монеты: их находят в руинах, ещё ими платят за урожай, титан и находки. С печатью друга обычные стражи вас не тронут. Не бейте марсиан: полдня обижаться будет весь посёлок.|When terraforming reaches 95%, a knock will sound from the frost crypt. Place a lantern by the sarcophagi, even ahead of time: that is enough. Those who wake go to the river and build a settlement. The signal scanner shows the way to the crypt and to the settlement. Martians trade for ancient coins: find them in ruins or earn them with crops, titanium and finds. With the Seal of a Friend ordinary sentinels leave you alone. Do not hit Martians: the whole settlement will stay offended for half a day.|Коли тераформування дійде до 95%, із крижаного склепу долине стукіт. Поставте ліхтар біля саркофагів, можна й заздалегідь: цього досить. Ті, хто прокинувся, підуть до річки й побудують селище. Дорогу до склепу й до селища показує сканер сигналів. Марсіяни торгують за стародавні монети: їх знаходять у руїнах, ще ними платять за врожай, титан і знахідки. З печаткою друга звичайні вартові вас не чіпатимуть. Не бийте марсіян: пів дня ображатиметься все селище.""".split("\n"):
    k, *v = l.split("|"); assert len(v) == 3, (k, len(v)); T[k] = v
for n, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang14", len(T))
