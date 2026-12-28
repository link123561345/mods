"""Тексты 2.9.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """pocketsun.place.sun_temple|Храм Солнца|Temple of the Sun|Храм Сонця
pocketsun.place.sun_temple.sub|Здесь молились звезде, которую построили сами|They prayed here to a star of their own making|Тут молилися зірці, яку збудували самі
pocketsun.place.ark|Ковчег|The Ark|Ковчег
pocketsun.place.ark.sub|Он должен был взлететь первым|It was meant to leave first|Він мав злетіти першим
pocketsun.place.catacombs|Катакомбы|The Catacombs|Катакомби
pocketsun.place.catacombs.sub|Город тех, кто остался|The city of those who stayed|Місто тих, хто залишився
pocketsun.place.observatory|Обсерватория|The Observatory|Обсерваторія
pocketsun.place.observatory.sub|Труба всё ещё смотрит на Землю|The telescope still points at Earth|Труба й досі дивиться на Землю
pocketsun.place.frost_crypt|Ледяной склеп|The Frost Crypt|Крижаний склеп
pocketsun.place.frost_crypt.sub|Не шумите. Они спят|Keep quiet. They are asleep|Не шуміть. Вони сплять
pocketsun.place.mine|Заброшенная шахта|The Abandoned Mine|Покинута шахта
pocketsun.place.mine.sub|Смена не окончена|The shift is not over|Зміна не закінчена
pocketsun.place.citadel|Цитадель|The Citadel|Цитадель
pocketsun.place.citadel.sub|Последний страж ещё на посту|The last sentinel is still at his post|Останній страж досі на посту
pocketsun.configuration.cutscenes|Короткие сцены на Марсе|Short scenes on Mars|Короткі сцени на Марсі""".split("\n"):
    k, *v = l.split("|"); T[k] = v
for i, n in enumerate(("ru_ru", "en_us", "uk_ua")):
    d = json.load(open(L+n+".json")); d.update({k: v[i] for k, v in T.items()}); json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
