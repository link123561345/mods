package dev.holyalt.pocketsun;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class SunData extends SavedData {
    Phase phase = Phase.IDLE;
    BlockPos pos = BlockPos.ZERO;
    int ticks;
    int cursor;

    public static SunData get(MinecraftServer server) {
        return (SunData) server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(SunData::new, SunData::load), "pocketsun");
    }

    public boolean isIdle() {
        return phase == Phase.IDLE;
    }

    public boolean isDestroyed() {
        return phase == Phase.DESTROYED;
    }

    private static SunData load(CompoundTag tag, HolderLookup.Provider registries) {
        SunData data = new SunData();
        data.phase = Phase.values()[tag.getInt("phase")];
        data.pos = BlockPos.of(tag.getLong("pos"));
        data.ticks = tag.getInt("ticks");
        data.cursor = tag.getInt("offset");
        return data;
    }

    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("phase", phase.ordinal());
        tag.putLong("pos", pos.asLong());
        tag.putInt("ticks", ticks);
        tag.putInt("offset", cursor);
        return tag;
    }

    public static enum Phase {
        IDLE, COUNTDOWN, DESTROYED, ERUPTION
    }
}
