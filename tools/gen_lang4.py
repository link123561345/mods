"""Тексты 2.6.0. Порядок: русский, английский, украинский."""
import json
L = "src/main/resources/assets/pocketsun/lang/"; T = {}
FAM = """mars_stone|марсианского камня|Martian Stone|марсіанського каменю
mars_cobblestone|марсианского булыжника|Martian Cobblestone|марсіанського кругляка
mars_basalt|марсианского базальта|Martian Basalt|марсіанського базальту
ochre_stone|охристого камня|Ochre Stone|вохристого каменю
pale_stone|бледного камня|Pale Stone|блідого каменю
polished_mars_stone|полированного марсианского камня|Polished Martian Stone|полірованого марсіанського каменю
ancient_metal|древнего металла|Ancient Metal|давнього металу
ancient_tile|древней плитки|Ancient Tile|давньої плитки
rocket_plating|белой обшивки|White Plating|білої обшивки
titanium_panel|титановых панелей|Titanium Panel|титанових панелей
cracked_sun_brick|треснувшего солнечного кирпича|Cracked Sun Brick|тріснутої сонячної цегли
basalt_brick|базальтового кирпича|Basalt Brick|базальтової цегли
polished_mars_basalt|полированного базальта|Polished Martian Basalt|полірованого базальту
ochre_brick|охристого кирпича|Ochre Brick|вохристої цегли
pale_brick|бледного кирпича|Pale Brick|блідої цегли
salt_brick|соляного кирпича|Salt Brick|соляної цегли
ice_brick|ледяного кирпича|Ice Brick|крижаної цегли
cracked_mars_brick|треснувшего марсианского кирпича|Cracked Martian Brick|тріснутої марсіанської цегли
mossy_mars_brick|замшелого марсианского кирпича|Mossy Martian Brick|замшілої марсіанської цегли
hull_tile|плитки обшивки|Hull Tile|плитки обшивки
mars_brick|марсианского кирпича|Martian Brick|марсіанської цегли
hull|обшивки|Hull|обшивки
sun_brick|солнечного кирпича|Sun Brick|сонячної цегли"""
for l in FAM.splitlines():
    k, r, e, u = l.split("|")
    for s, a, b, c in (("stairs", "Ступени", "Stairs", "Сходи"), ("slab", "Плита", "Slab", "Плита"), ("wall", "Ограда", "Wall", "Огорожа")):
        if k in ("mars_brick", "hull") and s != "wall" or k == "sun_brick" and s == "stairs": continue
        T[f"block.pocketsun.{k}_{s}"] = (f"{a} из {r}", f"{e} {b}", f"{c} з {u}")
for l in """block.pocketsun.basalt_bricks|Базальтовые кирпичи|Basalt Bricks|Базальтова цегла
block.pocketsun.polished_mars_basalt|Полированный марсианский базальт|Polished Martian Basalt|Полірований марсіанський базальт
block.pocketsun.ochre_bricks|Охристые кирпичи|Ochre Bricks|Вохриста цегла
block.pocketsun.pale_bricks|Бледные кирпичи|Pale Bricks|Бліда цегла
block.pocketsun.salt_bricks|Соляные кирпичи|Salt Bricks|Соляна цегла
block.pocketsun.ice_bricks|Ледяные кирпичи|Ice Bricks|Крижана цегла
block.pocketsun.cracked_mars_bricks|Треснувшие марсианские кирпичи|Cracked Martian Bricks|Тріснута марсіанська цегла
block.pocketsun.mossy_mars_bricks|Замшелые марсианские кирпичи|Mossy Martian Bricks|Замшіла марсіанська цегла
block.pocketsun.hull_tiles|Плитка обшивки|Hull Tiles|Плитка обшивки
entity.pocketsun.dust_ray|Пылевой скат|Dust Ray|Пиловий скат
entity.pocketsun.rust_hopper|Ржавый тушканчик|Rust Hopper|Іржавий тушканчик
entity.pocketsun.rock_crab|Скалокраб|Rock Crab|Скелекраб
entity.pocketsun.sand_worm|Песчаный червь|Sand Worm|Піщаний хробак
entity.pocketsun.shard_wisp|Осколочный дух|Shard Wisp|Уламковий дух
advancement.pocketsun.worm|Не стой на месте|Keep Moving|Не стій на місці
advancement.pocketsun.worm.desc|Победите песчаного червя|Defeat a sand worm|Переможіть піщаного хробака
pocketsun.weather.snow|Пошёл снег из углекислоты|Carbon dioxide snow is falling|Пішов сніг із вуглекислоти
pocketsun.weather.fog|Лёг ледяной туман|An ice fog has settled|Ліг крижаний туман
pocketsun.weather.aurora|В небе разгорается сияние|An aurora is rising|У небі розгоряється сяйво
pocketsun.weather.meteors|Начался метеорный дождь|A meteor shower has begun|Почався метеорний дощ
pocketsun.weather.lightning|Пыль в буре наэлектризовалась|The storm dust is charged|Пил у бурі наелектризувався
pocketsun.guide.12.title|Живность и погода|Wildlife and Weather|Живність і погода
pocketsun.guide.12.text|Тушканчики и скаты безобидны, из них получают кожу. Валун с блестящим кристаллом может оказаться скалокрабом. Бугорок, бегущий по песку, это червь: он бьёт снизу, поэтому не стойте на месте, а лучше заберитесь на камень. В пещерах летают осколочные духи. Изредка приходит особая погода: ледяной туман на рассвете, снег из углекислоты, полярное сияние и метеорный дождь ночью, молнии в пыльной буре.|Hoppers and rays are harmless and give leather. A boulder with a shiny crystal may be a rock crab. A mound running across the sand is a worm: it strikes from below, so keep moving or climb onto stone. Shard wisps fly in the caves. Special weather comes rarely: ice fog at dawn, carbon dioxide snow, aurora and meteor showers at night, lightning in dust storms.|Тушканчики та скати нешкідливі, з них отримують шкіру. Валун із блискучим кристалом може виявитися скелекрабом. Горбок, що біжить піском, це хробак: він б'є знизу, тож не стійте на місці, а краще залізьте на камінь. У печерах літають уламкові духи. Зрідка приходить особлива погода: крижаний туман на світанку, сніг із вуглекислоти, полярне сяйво та метеорний дощ уночі, блискавки в пиловій бурі.""".splitlines(): k, *v = l.split("|"); T[k] = v
for n in ("dust_ray", "rust_hopper", "rock_crab", "sand_worm", "shard_wisp"): a, b, c = T["entity.pocketsun."+n]; T[f"item.pocketsun.{n}_spawn_egg"] = (f"Яйцо призыва: {a.lower()}", f"{b} Spawn Egg", f"Яйце виклику: {c.lower()}")
for f, k in (("ru_ru", 0), ("en_us", 1), ("uk_ua", 2)):
    j = json.load(open(L+f+".json")); j.update({a: v[k] for a, v in T.items()}); json.dump(j, open(L+f+".json", "w"), indent=1, ensure_ascii=False)
print("lang4", len(T))
