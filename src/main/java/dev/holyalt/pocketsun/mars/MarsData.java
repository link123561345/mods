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
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("built", built);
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
        return tag;
    }
}
