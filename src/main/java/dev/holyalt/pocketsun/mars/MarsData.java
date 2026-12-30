package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Состояние экспедиции: место крушения, ремонт ракеты, погода. */
public class MarsData extends SavedData {
    public boolean built;
    /** Место уже выбрано, но ещё не построено. */
    public boolean chosen;
    public BlockPos crash = BlockPos.ZERO;
    /** Ракета уже стоит на площадке. */
    public boolean touched;
    /** Посадку уже кто-то смотрит. Не сохраняется: после перезапуска ракета просто появится. */
    public boolean descending;
    /** Тиков до касания, 0 - посадки нет. */
    public int touchdown;
    /** Тиков до того, как летящие детали станут блоками. */
    public int raising;
    /** Марсотрясение: сколько тиков осталось, сила, место и форма разлома. */
    public int quake, quakePower = 1, quakeSeed, nextQuake = 15000;
    public BlockPos quakeAt, rift;
    /** Первую трещину показывает камера. */
    public boolean riftSeen;
    public int stage;
    public int[] given = new int[3];
    public int storm;
    public int nextStorm = 12000;
    public int nextMeteor = 3600;
    /** Редкая погода: 0 - нет, 1 - углекислый снег, 2 - ледяной туман, 3 - сияние, 4 - метеорный дождь; 5 - разряды, бывает только в бурю. */
    public int weather, weatherLeft;
    public int nextWeather = 9000;

    /** Терраформирование: тепло и газ от 0 до 100, общий прогресс, зеркала на орбите, сколько тиков они ещё наведены, пройденная ступень. */
    public float warmth, gas, terra;
    public int mirrors, aim, green;

    /** Ракета: где стоит (0 - Марс, 1 - Фобос, 2 - Деймос), площадки на спутниках, запасы в десятых процента. */
    public int place, air = 1000, food = 1000, fuel = 1000;
    public final BlockPos[] pads = new BlockPos[Space.PLACES.size()];
    /** Где площадку уже выровняли: второй раз землю не трогаем, вокруг могли построить базу. */
    public int paved;
    /** Полёт: сколько тиков прошло (0 - стоит), куда, кто внутри и что стояло внутри. */
    public int flight, flightTo;
    public final java.util.Set<java.util.UUID> riders = new java.util.HashSet<>();
    public net.minecraft.nbt.ListTag cargo = new net.minecraft.nbt.ListTag();

    /** Марсиане: ступень пробуждения, её время, фонарь в склепе, посёлок, вода рядом, что построено и сколько блоков текущей части. */
    public int wake, wakeTime, villageStage, villageAt;
    public BlockPos lantern, village, water;
    public int[] grounds = new int[8], away = new int[7];
    public final java.util.UUID[] folk = new java.util.UUID[7];

    /** Венера: погода, сколько она продлится, сколько до следующей и где извергается вулкан. */
    public int venusWeather = Venus.CALM, venusLeft, venusNext = 2400, venusPlan;
    public BlockPos venusFire;

    /** Меркурий: вспышка на Солнце, сколько она продлится, сколько до следующей, сдвиг солнца и была ли уже посадка. */
    public int mercuryWeather = Mercury.CALM, mercuryLeft, mercuryNext = 9000, mercuryShift;
    public boolean mercuryLit;
    /** Рассветные обвалы и буря в ядре: сколько до следующей, сколько идёт эта и где открылась живая жила. */
    public int mercuryCrack = 2400, coreNext = 6000, coreLeft;
    public BlockPos coreVein;
    /** В ракете стоит магнитный экран: без него к Юпитеру не подойти. */
    public boolean shielded;
    /** Красный смерч на Юпитере: сколько до следующего и сколько идёт этот. */
    public int jupiterNext = 14000, jupiterLeft;
    /** Гелиевый дождь на Сатурне: сколько до следующего и сколько идёт этот. */
    public int saturnNext = 12000, saturnLeft;
    /** Уран и Нептун: сколько до непогоды и сколько она ещё идёт. Титан: дождь и насколько поднялись озёра. */
    public final int[] iceNext = {9000, 9000}, iceLeft = {0, 0};
    public int titanNext = 9000, titanLeft, titanTide;
    /** Погода Плутона и Эриды; сколько летучих островов выросло у Урана и Нептуна. */
    public final int[] dwarfNext = {7000, 7000}, dwarfLeft = {0, 0}, isles = {0, 0};
    /** «Вояджер»: когда запущен по часам мира (0 - ещё нет) и сколько снимков уже пришло. */
    public long voyager;
    public int photos;
    /** Телескоп: сколько наблюдений Сатурна сделано из четырёх. */
    public int saturn;
    /** Правила сложности в процентах. */
    public final int[] rules = Rules.VALUES[1].clone();
    /** Сеть баз и контракты. */
    final java.util.List<Hub.Site> sites = new java.util.ArrayList<>();
    final java.util.List<Hub.Contract> contracts = new java.util.ArrayList<>();
    public int trust, lastContract, contractsNext;

    /** Грузовые площадки и ракеты между ними. */
    public final java.util.List<Cargo.Dock> docks = new java.util.ArrayList<>();
    final java.util.List<Cargo.Trip> trips = new java.util.ArrayList<>();

    /** Имя папки, куда клиенты складывают снимки для журнала. */
    public String expedition = "";

    /** Станция: какие модули на орбите (ноль - ещё не запущена), этап на стапеле и что на него уже внесли. */
    public int outpost, yard;
    public int[] yardGiven = new int[3];
    /** Записи первой экспедиции: где уже разложены и какие найдены. */
    public int story;
    public long logs;

    /** Концовка: глава из Ending, какие якоря горят, где дом на живой Земле и вернулись ли за стол остальные. */
    public int ending, anchors;
    public BlockPos home;
    public boolean friends;

    /** Проверка защиты: радиация во всех мирах без воздуха. */
    public boolean radiation;

    public static MarsData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(MarsData::new, MarsData::load), "pocketsun_mars");
    }

    private static MarsData load(CompoundTag tag, HolderLookup.Provider registries) {
        MarsData data = new MarsData();
        data.built = tag.getBoolean("built");
        data.chosen = tag.getBoolean("chosen");
        data.crash = BlockPos.of(tag.getLong("crash"));
        data.touched = tag.contains("touched") ? tag.getBoolean("touched") : data.built;
        data.touchdown = tag.getInt("touchdown");
        data.raising = tag.getInt("raising");
        data.quake = tag.getInt("quake");
        data.quakePower = Math.max(1, tag.getInt("quakePower"));
        data.quakeSeed = tag.getInt("quakeSeed");
        if (tag.contains("nextQuake")) data.nextQuake = tag.getInt("nextQuake");
        if (tag.contains("quakeAt")) data.quakeAt = BlockPos.of(tag.getLong("quakeAt"));
        if (tag.contains("rift")) data.rift = BlockPos.of(tag.getLong("rift"));
        data.riftSeen = tag.getBoolean("riftSeen");
        data.stage = tag.getInt("stage");
        int[] given = tag.getIntArray("given");
        if (given.length == 3) data.given = given;
        data.storm = tag.getInt("storm");
        data.nextStorm = tag.getInt("nextStorm");
        data.nextMeteor = tag.getInt("nextMeteor");
        data.weather = tag.getInt("weather");
        data.weatherLeft = tag.getInt("weatherLeft");
        if (tag.contains("nextWeather")) data.nextWeather = tag.getInt("nextWeather");
        data.warmth = tag.getFloat("warmth");
        data.gas = tag.getFloat("gas");
        data.terra = tag.getFloat("terra");
        data.mirrors = tag.getInt("mirrors");
        data.green = tag.getInt("green");
        data.place = tag.getInt("place");
        if (tag.contains("air")) {
            data.air = tag.getInt("air");
            data.food = tag.getInt("food");
            data.fuel = tag.getInt("fuel");
        }
        for (int i = 0; i < data.pads.length; i++) if (tag.contains("pad" + i)) data.pads[i] = BlockPos.of(tag.getLong("pad" + i));
        if (tag.contains("paved")) data.paved = tag.getInt("paved");
        else for (int i = 0; i < data.pads.length; i++) if (data.pads[i] != null) data.paved |= 1 << i;
        data.flight = tag.getInt("flight");
        data.flightTo = tag.getInt("flightTo");
        for (var id : tag.getList("riders", net.minecraft.nbt.Tag.TAG_INT_ARRAY)) data.riders.add(net.minecraft.nbt.NbtUtils.loadUUID(id));
        data.cargo = tag.getList("cargo", net.minecraft.nbt.Tag.TAG_COMPOUND);
        data.wake = tag.getInt("wake");
        data.wakeTime = tag.getInt("wakeTime");
        data.villageStage = tag.getInt("villageStage");
        if (tag.contains("lantern")) data.lantern = BlockPos.of(tag.getLong("lantern"));
        if (tag.contains("village")) data.village = BlockPos.of(tag.getLong("village"));
        if (tag.contains("water")) data.water = BlockPos.of(tag.getLong("water"));
        if (tag.getIntArray("grounds").length == data.grounds.length) data.grounds = tag.getIntArray("grounds");
        if (tag.getIntArray("away").length == data.away.length) data.away = tag.getIntArray("away");
        for (int i = 0; i < data.folk.length; i++) if (tag.hasUUID("folk" + i)) data.folk[i] = tag.getUUID("folk" + i);
        if (tag.contains("venusWeather")) {
            data.venusWeather = tag.getInt("venusWeather");
            data.venusLeft = tag.getInt("venusLeft");
            data.venusNext = tag.getInt("venusNext");
            data.venusPlan = tag.getInt("venusPlan");
        }
        if (tag.contains("venusFire")) data.venusFire = BlockPos.of(tag.getLong("venusFire"));
        if (tag.contains("mercuryNext")) {
            data.mercuryWeather = tag.getInt("mercuryWeather");
            data.mercuryLeft = tag.getInt("mercuryLeft");
            data.mercuryNext = tag.getInt("mercuryNext");
            data.mercuryShift = tag.getInt("mercuryShift");
            data.mercuryLit = tag.getBoolean("mercuryLit");
        }
        if (tag.contains("coreNext")) {
            data.mercuryCrack = tag.getInt("mercuryCrack");
            data.coreNext = tag.getInt("coreNext");
            data.coreLeft = tag.getInt("coreLeft");
        }
        if (tag.contains("coreVein")) data.coreVein = BlockPos.of(tag.getLong("coreVein"));
        data.shielded = tag.getBoolean("shielded");
        if (tag.contains("jupiterNext")) data.jupiterNext = tag.getInt("jupiterNext");
        data.jupiterLeft = tag.getInt("jupiterLeft");
        data.saturn = tag.getInt("saturn");
        if (tag.contains("saturnNext")) data.saturnNext = tag.getInt("saturnNext");
        data.saturnLeft = tag.getInt("saturnLeft");
        for (int i = 0; i < 2 && tag.contains("dwarfNext0"); i++) {
            data.dwarfNext[i] = tag.getInt("dwarfNext" + i);
            data.dwarfLeft[i] = tag.getInt("dwarfLeft" + i);
            data.isles[i] = tag.getInt("isles" + i);
        }
        if (tag.contains("titanNext")) {
            data.titanNext = tag.getInt("titanNext");
            data.titanLeft = tag.getInt("titanLeft");
            data.titanTide = tag.getInt("titanTide");
            for (int i = 0; i < 2; i++) {
                data.iceNext[i] = tag.getInt("iceNext" + i);
                data.iceLeft[i] = tag.getInt("iceLeft" + i);
            }
        }
        data.voyager = tag.getLong("voyager");
        data.photos = tag.getInt("photos");
        int[] rules = tag.getIntArray("rules");
        if (rules.length == data.rules.length) System.arraycopy(rules, 0, data.rules, 0, rules.length);
        if (tag.contains("hub")) Hub.load(data, tag.getCompound("hub"));
        data.radiation = tag.getBoolean("radiation");
        data.expedition = tag.getString("expedition");
        data.outpost = tag.getInt("outpost");
        data.yard = tag.getInt("yard");
        if (tag.getIntArray("yardGiven").length == 3) data.yardGiven = tag.getIntArray("yardGiven");
        data.story = tag.getInt("story");
        data.logs = tag.getLong("logs");
        data.ending = tag.getInt("ending");
        data.anchors = tag.getInt("anchors");
        if (tag.contains("home")) data.home = BlockPos.of(tag.getLong("home"));
        data.friends = tag.getBoolean("friends");
        if (tag.contains("freight")) Cargo.load(data, tag.getCompound("freight"), registries);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("built", built);
        tag.putInt("outpost", outpost);
        tag.putInt("yard", yard);
        tag.putIntArray("yardGiven", yardGiven);
        tag.putInt("story", story);
        tag.putInt("ending", ending);
        tag.putInt("anchors", anchors);
        if (home != null) tag.putLong("home", home.asLong());
        tag.putBoolean("friends", friends);
        tag.putLong("logs", logs);
        tag.putBoolean("chosen", chosen);
        tag.putLong("crash", crash.asLong());
        tag.putBoolean("touched", touched);
        tag.putInt("touchdown", touchdown);
        tag.putInt("raising", raising);
        tag.putInt("quake", quake);
        tag.putInt("quakePower", quakePower);
        tag.putInt("quakeSeed", quakeSeed);
        tag.putInt("nextQuake", nextQuake);
        if (quakeAt != null) tag.putLong("quakeAt", quakeAt.asLong());
        if (rift != null) tag.putLong("rift", rift.asLong());
        tag.putBoolean("riftSeen", riftSeen);
        tag.putInt("stage", stage);
        tag.putIntArray("given", given);
        tag.putInt("storm", storm);
        tag.putInt("nextStorm", nextStorm);
        tag.putInt("nextMeteor", nextMeteor);
        tag.putInt("weather", weather);
        tag.putInt("weatherLeft", weatherLeft);
        tag.putInt("nextWeather", nextWeather);
        tag.putFloat("warmth", warmth);
        tag.putFloat("gas", gas);
        tag.putFloat("terra", terra);
        tag.putInt("mirrors", mirrors);
        tag.putInt("green", green);
        tag.putInt("place", place);
        tag.putInt("air", air);
        tag.putInt("food", food);
        tag.putInt("fuel", fuel);
        tag.putInt("paved", paved);
        for (int i = 0; i < pads.length; i++) if (pads[i] != null) tag.putLong("pad" + i, pads[i].asLong());
        tag.putInt("flight", flight);
        tag.putInt("flightTo", flightTo);
        net.minecraft.nbt.ListTag crew = new net.minecraft.nbt.ListTag();
        for (java.util.UUID id : riders) crew.add(net.minecraft.nbt.NbtUtils.createUUID(id));
        tag.put("riders", crew);
        tag.put("cargo", cargo);
        tag.putInt("wake", wake);
        tag.putInt("wakeTime", wakeTime);
        tag.putInt("villageStage", villageStage);
        if (lantern != null) tag.putLong("lantern", lantern.asLong());
        if (village != null) tag.putLong("village", village.asLong());
        if (water != null) tag.putLong("water", water.asLong());
        tag.putIntArray("grounds", grounds);
        tag.putIntArray("away", away);
        for (int i = 0; i < folk.length; i++) if (folk[i] != null) tag.putUUID("folk" + i, folk[i]);
        tag.putInt("venusWeather", venusWeather);
        tag.putInt("venusLeft", venusLeft);
        tag.putInt("venusNext", venusNext);
        tag.putInt("venusPlan", venusPlan);
        if (venusFire != null) tag.putLong("venusFire", venusFire.asLong());
        tag.putInt("mercuryWeather", mercuryWeather);
        tag.putInt("mercuryLeft", mercuryLeft);
        tag.putInt("mercuryNext", mercuryNext);
        tag.putInt("mercuryShift", mercuryShift);
        tag.putBoolean("mercuryLit", mercuryLit);
        tag.putInt("mercuryCrack", mercuryCrack);
        tag.putInt("coreNext", coreNext);
        tag.putInt("coreLeft", coreLeft);
        if (coreVein != null) tag.putLong("coreVein", coreVein.asLong());
        tag.putBoolean("shielded", shielded);
        tag.putInt("jupiterNext", jupiterNext);
        tag.putInt("jupiterLeft", jupiterLeft);
        tag.putInt("saturn", saturn);
        tag.putInt("saturnNext", saturnNext);
        tag.putInt("saturnLeft", saturnLeft);
        tag.putInt("titanNext", titanNext);
        tag.putInt("titanLeft", titanLeft);
        tag.putInt("titanTide", titanTide);
        for (int i = 0; i < 2; i++) {
            tag.putInt("dwarfNext" + i, dwarfNext[i]);
            tag.putInt("dwarfLeft" + i, dwarfLeft[i]);
            tag.putInt("isles" + i, isles[i]);
            tag.putInt("iceNext" + i, iceNext[i]);
            tag.putInt("iceLeft" + i, iceLeft[i]);
        }
        tag.putLong("voyager", voyager);
        tag.putInt("photos", photos);
        tag.putIntArray("rules", rules.clone());
        tag.put("hub", Hub.save(this));
        tag.putBoolean("radiation", radiation);
        tag.putString("expedition", expedition);
        if (!docks.isEmpty() || !trips.isEmpty()) tag.put("freight", Cargo.save(this, registries));
        return tag;
    }
}
