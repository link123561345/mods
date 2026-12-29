package dev.holyalt.pocketsun.mars;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Температура блоков и прохлада охладителей. */
public final class Heat {
    /** На сколько блоков достаёт охладитель. */
    public static final int REACH = 6;
    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> COOLERS = new HashMap<>();

    static void clear() {
        COOLERS.clear();
        CLIMATE.clear();
    }

    static void cool(Level level, BlockPos pos) {
        COOLERS.computeIfAbsent(level.dimension(), key -> new HashMap<>()).put(pos.immutable(), level.getGameTime() + 5);
    }

    /** Рядом работает охладитель: здесь можно стоять без скафандра и не бояться за лёд. */
    static boolean cooled(Level level, BlockPos pos) {
        Map<BlockPos, Long> near = COOLERS.get(level.dimension());
        if (near == null) return false;
        long now = level.getGameTime();
        near.values().removeIf(until -> until < now);
        for (BlockPos at : near.keySet()) if (at.distSqr(pos) <= (REACH + 0.6) * (REACH + 0.6)) return true;
        return false;
    }

    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> CLIMATE = new HashMap<>();
    /** На сколько блоков хватает климат-модуля. */
    public static final int COMFORT = 12;

    static void comfort(Level level, BlockPos pos) {
        CLIMATE.computeIfAbsent(level.dimension(), key -> new HashMap<>()).put(pos.immutable(), level.getGameTime() + 5);
    }

    static boolean conditioned(Level level, BlockPos pos) {
        Map<BlockPos, Long> near = CLIMATE.get(level.dimension());
        if (near == null) return false;
        long now = level.getGameTime();
        near.values().removeIf(until -> until < now);
        for (BlockPos at : near.keySet()) if (at.closerThan(pos, COMFORT + 0.6)) return true;
        return false;
    }

    /** Температура мира в этом месте, в градусах. */
    static int ambient(ServerLevel level, BlockPos pos) {
        if (Venus.here(level)) return Venus.celsius(pos.getY());
        if (Mercury.here(level)) return Mercury.celsius(level, pos);
        if (level.dimension() == Mars.LEVEL) return Math.round(-60 + 0.75f * MarsData.get(level.getServer()).warmth);
        if (Space.moon(level) || Belt.here(level)) return -110;
        if (Jupiter.here(level)) return Jupiter.celsius(pos.getY());
        if (Saturn.here(level)) return Saturn.celsius(pos.getY());
        if (IceGiant.here(level)) return IceGiant.celsius(level, pos.getY());
        if (Galilean.here(level)) return Galilean.celsius(level, pos);
        return level.dimensionType().ultraWarm() ? 480 : 15;
    }

    /** Насколько горяч или холоден сам блок. Обычный камень и воздух не отличаются от округи. */
    static int at(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getFluidState().is(FluidTags.LAVA)) return 1200;
        if (state.getBlock() instanceof MagmaBlock) return 760;
        if (Ember.hot(state)) return 820;
        if (state.is(BlockTags.FIRE) || state.is(BlockTags.CAMPFIRES) && state.getValue(BlockStateProperties.LIT)) return 600;
        if (state.is(Mars.COMBUSTION.get()) && state.getValue(Machine.LIT)) return 420;
        if (state.is(Mars.COOLER.get()) && state.getValue(Machine.LIT)) return -80;
        if (state.is(Blocks.BLUE_ICE)) return -60;
        if (state.is(Mars.ICE.get()) || state.is(BlockTags.ICE)) return -40;
        if (state.is(Mars.ANCIENT_ICE.get())) return -180;
        if (state.is(BlockTags.SNOW)) return -10;
        if (state.getFluidState().is(FluidTags.WATER)) return 15;
        return ambient(level, pos);
    }

    /** Ток термоэлемента: чем больше разница, тем выше и сам ток, и доля тепла, которая в него уходит. */
    static int current(int hot, int cold) {
        double gap = Math.max(0, hot - cold);
        return (int) Math.min(80, Math.round(gap * gap * 3.7e-5));
    }

    /** Лучшая пара противоположных сторон: горячая и холодная температура. */
    static int[] pair(ServerLevel level, BlockPos pos) {
        int[] best = {0, 0};
        for (Direction side : new Direction[]{Direction.UP, Direction.NORTH, Direction.EAST}) {
            int a = at(level, pos.relative(side)), b = at(level, pos.relative(side.getOpposite()));
            if (Math.abs(a - b) >= best[0] - best[1]) best = new int[]{Math.max(a, b), Math.min(a, b)};
        }
        return best;
    }
}
