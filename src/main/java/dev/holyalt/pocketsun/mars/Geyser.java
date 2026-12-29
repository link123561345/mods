package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Гейзер: на Энцеладе бьёт вода из-подо льда, на Тритоне - азот с чёрной пылью. Струя подбрасывает всё, что над ней. */
public class Geyser extends BaseEntityBlock {
    /** Полный круг и сколько тиков из него бьёт струя. */
    public static final int CYCLE = 700, BURST = 240;
    private final boolean nitrogen;

    public Geyser(boolean nitrogen, Properties properties) {
        super(properties);
        this.nitrogen = nitrogen;
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return com.mojang.serialization.MapCodec.unit(this);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Vent(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, Mars.GEYSER_ENTITY.get(), Vent::tick);
    }

    /** Сила струи от 0 до 1: у каждого гейзера свой такт, у всех игроков одинаковый. */
    public static float power(Level level, BlockPos pos) {
        long t = Math.floorMod(level.getGameTime() + (pos.getX() * 73L ^ pos.getZ() * 179L), CYCLE);
        return t >= BURST ? 0 : Math.min(1, Math.min(t / 30f, (BURST - t) / 40f));
    }

    public static class Vent extends BlockEntity {
        public Vent(BlockPos pos, BlockState state) {
            super(Mars.GEYSER_ENTITY.get(), pos, state);
        }

        static void tick(Level level, BlockPos pos, BlockState state, Vent vent) {
            BlockPos above = pos.above();
            // станция сверху забирает всю струю себе
            if (level.getBlockState(above).getBlock() instanceof Machine || level.getBlockState(above).isSolidRender(level, above)) return;
            float power = power(level, pos);
            boolean dark = state.getBlock() instanceof Geyser block && block.nitrogen;
            double x = pos.getX() + 0.5, y = pos.getY() + 1.05, z = pos.getZ() + 0.5;
            if (level.isClientSide) {
                var random = level.random;
                if (power <= 0) {
                    if (random.nextInt(6) == 0) level.addParticle(ParticleTypes.CLOUD, x, y, z, random.nextGaussian() * 0.01, 0.04, random.nextGaussian() * 0.01);
                    return;
                }
                for (int i = 0; i < 1 + 6 * power; i++) {
                    ParticleOptions kind = dark && random.nextInt(14) == 0 ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : random.nextInt(3) == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD;
                    double up = (dark ? 0.9 : 1.25) * power * (0.5 + 0.5 * random.nextDouble()) * (kind == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE ? 0.4 : 1);
                    level.addAlwaysVisibleParticle(kind, true, x + random.nextGaussian() * 0.18, y + random.nextDouble() * 2, z + random.nextGaussian() * 0.18, random.nextGaussian() * 0.035 + (dark ? 0.05 : 0), up, random.nextGaussian() * 0.035);
                }
                if (level.getGameTime() % 12 == 0) level.playLocalSound(x, y, z, SoundEvents.ELYTRA_FLYING, SoundSource.BLOCKS, 0.35f * power, 0.6f, false);
                return;
            }
            if (power < 0.25f) return;
            for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(pos).expandTowards(0, 16, 0).inflate(0.4, 0, 0.4))) {
                if (entity.isPassenger() || entity instanceof LivingEntity living && living.isShiftKeyDown()) continue;
                double far = 1 - (entity.getY() - y) / 20;
                Vec3 now = entity.getDeltaMovement();
                entity.setDeltaMovement(now.x * 0.96, Math.max(now.y, Math.min(1.5, now.y + 0.34 * power * far)), now.z * 0.96);
                entity.fallDistance = 0;
                entity.hurtMarked = true;
                if (entity instanceof ServerPlayer player) {
                    // струя подбрасывает высоко, поэтому первые секунды падения не опасны
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 120, 0, true, false));
                    MarsEvents.award(player, dark ? "nitrogen_geyser" : "plume_ride");
                }
            }
        }
    }
}
