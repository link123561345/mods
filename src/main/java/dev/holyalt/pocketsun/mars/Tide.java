package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FlowingFluid;

/** Метановый дождь на Титане: озёра поднимаются на два блока и после дождя медленно уходят обратно в берега. */
public final class Tide {
    /** За сколько тиков предупреждают и сколько льёт. */
    public static final int WARN = 1200, LONG = 4800;
    /** Уровень озёр поднимается восьмыми долями блока, всего на два блока. */
    static final int TOP = 16;
    private static final int REACH = 56;

    static boolean raining(ServerLevel level) {
        return level.dimension() == Space.TITAN && MarsData.get(level.getServer()).titanLeft > 0;
    }

    static void tick(ServerLevel level) {
        MarsData data = MarsData.get(level.getServer());
        if (data.titanLeft > 0) {
            if (--data.titanLeft == 0) {
                data.titanNext = Rules.gap(22000 + level.random.nextInt(14000));
                for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable("pocketsun.titan.rain.over"), true);
            }
            if (data.titanLeft % 200 == 0 && data.titanTide < TOP) data.titanTide++;
            if (level.getGameTime() % 40 == 0) for (ServerPlayer player : level.players()) if (level.canSeeSky(player.blockPosition().above())) MarsEvents.award(player, "methane_rain");
        } else {
            if (data.titanNext-- == WARN) for (ServerPlayer player : level.players()) MarsEvents.title(player, "pocketsun.titan.rain", "pocketsun.titan.rain.sub");
            else if (data.titanNext <= 0) data.titanLeft = LONG;
            // стекает втрое медленнее, чем пришло
            if (data.titanTide > 0 && level.getGameTime() % 600 == 0) data.titanTide--;
        }
        if (level.getGameTime() % 100 == 0) data.setDirty();
        VenusShape.Field field = Galilean.field(level);
        RandomSource random = level.random;
        for (ServerPlayer player : level.players()) {
            if (player.getY() < TitanLife.CRUST) continue;
            for (int i = 0; i < (data.titanTide > 0 ? 220 : 50); i++) {
                int x = player.getBlockX() + random.nextInt(REACH * 2 + 1) - REACH, z = player.getBlockZ() + random.nextInt(REACH * 2 + 1) - REACH;
                level(level, field, x, z, data.titanTide);
            }
        }
    }

    /** Приводит один столб озера к нужному уровню. Трогает только открытую воду озера: постройки под крышей не заливает. */
    private static void level(ServerLevel level, VenusShape.Field field, int x, int z, int tide) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, MoonShape.METHANE, z);
        if (!level.isLoaded(p)) return;
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        if (top < MoonShape.METHANE - 1 || top > MoonShape.METHANE + 3 || MoonShape.lakes(field, x, z) < 0.35) return;
        for (int k = 1; k <= 2; k++) {
            int want = Math.max(0, Math.min(8, tide - 8 * (k - 1)));
            p.set(x, MoonShape.METHANE + k, z);
            BlockState now = level.getBlockState(p), below = level.getBlockState(p.below());
            boolean ours = now.getBlock() instanceof Methane && now.getValue(LiquidBlock.LEVEL) > 0;
            if (!now.isAir() && !ours) {
                // берег чуть выше озера: вода встанет на нём вторым слоем
                if (k == 1 && MarsFeatures.ground(now)) continue;
                return;
            }
            if (want == 0 || below.isAir()) {
                if (ours) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                continue;
            }
            // 8 - полный блок, но не источник: ведром его не зачерпнуть
            BlockState next = Mars.METHANE_BLOCK.get().defaultBlockState().setValue(LiquidBlock.LEVEL, want == 8 ? 8 : 8 - want);
            if (now != next) level.setBlock(p, next, Block.UPDATE_CLIENTS);
        }
    }

    /** Обычный жидкий метан, но прилив он держит сам: такие блоки не растекаются, пока их не уберёт отлив. */
    public static class Methane extends LiquidBlock {
        public Methane(FlowingFluid fluid, Properties properties) {
            super(fluid, properties);
        }

        private static boolean tide(BlockState state, Level level, BlockPos pos) {
            return state.getValue(LEVEL) > 0 && pos.getY() > MoonShape.METHANE && pos.getY() <= MoonShape.METHANE + 2 && level.dimension() == Space.TITAN;
        }

        @Override
        protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
            if (!tide(state, level, pos)) super.onPlace(state, level, pos, old, moved);
        }

        @Override
        protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
            if (!tide(state, level, pos)) super.neighborChanged(state, level, pos, block, from, moved);
        }

        @Override
        protected BlockState updateShape(BlockState state, net.minecraft.core.Direction side, BlockState other, net.minecraft.world.level.LevelAccessor access, BlockPos pos, BlockPos next) {
            return access instanceof Level level && tide(state, level, pos) ? state : super.updateShape(state, side, other, access, pos, next);
        }
    }

    private Tide() {
    }
}
