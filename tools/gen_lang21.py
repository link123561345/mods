"""Тексты бункера 5.0.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
for l in """item.pocketsun.bunker_kit|Складной бункер|Folding Bunker|Складаний бункер
item.pocketsun.bunker_kit.tip1|Шахта с лестницей, шлюз и комната на глубине 20: климат, воздух и ток уже внутри.|A ladder shaft, an airlock and a room 20 blocks down: climate, air and power included.|Шахта з драбиною, шлюз і кімната на глибині 20: клімат, повітря й струм уже всередині.
item.pocketsun.bunker_kit.tip2|Щёлкните по ровному грунту. Наверху нужно место 11 на 5 под солнечные панели.|Click level ground. The top needs 11 by 5 blocks for its solar panels.|Клацніть по рівному ґрунту. Нагорі потрібне місце 11 на 5 під сонячні панелі.""".split("\n"):
    k, *v = l.split("|"); T[k] = v
ADD = (" Проще всего взять складной бункер: он роет шахту и ставит всё это сам.", " The easiest way is the folding bunker: it digs the shaft and installs all of this by itself.", " Найпростіше взяти складаний бункер: він риє шахту й ставить усе це сам.")
MARK = ("климат-модуль, 40 FE за тик.", "a climate module, 40 FE per tick.", "клімат-модуль, 40 FE за тік.")
for k, n in enumerate(("ru_ru", "en_us", "uk_ua")):
    d = json.load(open(L+n+".json")); d.update({a: v[k] for a, v in T.items()})
    for a, v in d.items():
        if MARK[k] in v and ADD[k] not in v: d[a] = v.replace(MARK[k], MARK[k]+ADD[k])
    json.dump(d, open(L+n+".json", "w"), indent=1, ensure_ascii=False)
print("lang21", len(T))
