package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.mars.VenusShape.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Что разбросано по ледяным лунам: гейзеры, следы сажи, конкреции на дне и дымящиеся башни в океане Энцелада. */
public final class IceDecor {
    static void decorate(WorldGenLevel level, Field f, RandomSource random, int kind, int x0, int z0) {
        if (kind == MoonShape.EUROPA || kind == IceShape.ENCELADUS || kind == MoonShape.TITAN) nodules(level, random, kind, x0, z0);
        if (kind == IceShape.ENCELADUS) {
            stripes(level, f, x0, z0);
            if (random.nextInt(4) == 0) tower(level, f, random, x0 + 5 + random.nextInt(6), z0 + 5 + random.nextInt(6));
            if (random.nextInt(4) == 0) swarm(level, random, x0 + 8, z0 + 8);
        }
        if (kind == IceShape.TRITON && IceShape.cap(f, x0 + 8, z0 + 8) > 0.6 && random.nextInt(7) == 0) plume(level, random, x0 + 3 + random.nextInt(5), z0 + 5 + random.nextInt(6));
    }

    /** Вдоль трещин через равные промежутки бьют гейзеры. */
    private static void stripes(WorldGenLevel level, Field f, int x0, int z0) {
        int bx = -1, bz = 0;
        double best = 1.2;
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            double s = Math.abs(IceShape.stripe(f, x, z));
            if (s < best && IceShape.south(f, x, z) > 0.8 && IceShape.hole(f, x, z) > 16) {
                best = s;
                bx = x;
                bz = z;
            }
        }
        if (best >= 1.2) return;
        vent(level, new BlockPos(bx, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, bx, bz) - 1, bz), Mars.CRYO_GEYSER.get(), Mars.TIGER_ICE.get(), 3);
    }

    private static void vent(WorldGenLevel level, BlockPos at, Block vent, Block round, int r) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = -r; i <= r; i++) for (int k = -r; k <= r; k++) {
            if (Math.hypot(i, k) > r + 0.3) continue;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, at.getX() + i, at.getZ() + k) - 1;
            if (MarsFeatures.ground(level.getBlockState(p.set(at.getX() + i, y, at.getZ() + k)))) level.setBlock(p, round.defaultBlockState(), 2);
        }
        level.setBlock(at, vent.defaultBlockState(), 2);
    }

    /** Гейзер Тритона: ветер уносит чёрную пыль в одну сторону, и на снегу остаётся длинный след. */
    private static void plume(WorldGenLevel level, RandomSource random, int x, int z) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int s = 1; s < 19; s++) for (int w = -3; w <= 3; w++) {
            if (Math.abs(w) > 0.6 + s * 0.16 || random.nextInt(18) < s - 5) continue;
            int sx = x + s, sz = z + w + s / 5;
            p.set(sx, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, sx, sz) - 1, sz);
            if (level.getBlockState(p).is(Mars.NITROGEN_SNOW.get())) level.setBlock(p, Mars.TRITON_SOOT.get().defaultBlockState(), 2);
        }
        vent(level, new BlockPos(x, y, z), Mars.NITROGEN_GEYSER.get(), Mars.TRITON_SOOT.get(), 1);
    }

    /** Конкреции лежат на дне озёр и океанов кучками. */
    private static void nodules(WorldGenLevel level, RandomSource random, int kind, int x0, int z0) {
        if (random.nextInt(3) > 0) return;
        int x = x0 + 4 + random.nextInt(8), z = z0 + 4 + random.nextInt(8);
        // на Титане дна два: метановое озеро наверху и тёплое море под корой
        int from = kind == MoonShape.TITAN ? random.nextBoolean() ? MoonShape.METHANE : TitanLife.POOL : 52;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 9; i++) {
            int px = x + random.nextInt(9) - 4, pz = z + random.nextInt(9) - 4;
            p.set(px, from, pz);
            if (level.getFluidState(p).isEmpty()) continue;
            while (p.getY() > level.getMinBuildHeight() + 4 && !level.getFluidState(p).isEmpty()) p.move(0, -1, 0);
            if (level.getBlockState(p).isSolid()) level.setBlock(p, Mars.NODULE_BED.get().defaultBlockState(), 2);
        }
    }

    /** Белая башня из кремния, как в Затерянном городе на дне Атлантики. */
    private static void tower(WorldGenLevel level, Field f, RandomSource random, int x, int z) {
        int y = (int) Math.round(IceShape.floor(f, x, z)), high = 8 + random.nextInt(14);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState wall = Mars.VENT_SILICA.get().defaultBlockState(), lit = Mars.AMBER_CRYSTAL.get().defaultBlockState();
        for (int h = -3; h <= high; h++) for (int i = -3; i <= 3; i++) for (int k = -3; k <= 3; k++) {
            double r = 2.9 * (1 - h / (high + 4.0)) + 0.5 * Math.sin(h * 1.3 + i);
            if (Math.hypot(i, k) > r) continue;
            p.set(x + i, y + h, z + k);
            if (!level.getBlockState(p).isAir()) level.setBlock(p, h > 2 && random.nextInt(24) == 0 ? lit : random.nextInt(9) == 0 ? Mars.GERMANIUM_ORE.get().defaultBlockState() : wall, 2);
        }
        level.setBlock(p.set(x, y + high, z), Mars.FUMAROLE.get().defaultBlockState(), 2);
        // вокруг башни растёт риф
        for (int n = 0; n < 40; n++) {
            p.set(x + random.nextInt(15) - 7, y + 6, z + random.nextInt(15) - 7);
            while (p.getY() > 8 && level.getBlockState(p).is(Blocks.WATER)) p.move(0, -1, 0);
            if (!level.getBlockState(p).isSolid() || !level.getBlockState(p.above()).is(Blocks.WATER)) continue;
            if (n % 3 == 0) level.setBlock(p, (n % 2 == 0 ? Mars.REEF_CORAL : Mars.REEF_CORAL_GOLD).get().defaultBlockState(), 2);
            else level.setBlock(p.above(), (n % 2 == 0 ? Mars.REEF_FAN : Mars.REEF_GRASS).get().defaultBlockState(), 2);
        }
    }

    private static void swarm(WorldGenLevel level, RandomSource random, int x, int z) {
        BlockPos at = new BlockPos(x, 34 + random.nextInt(12), z);
        if (!level.getFluidState(at).is(net.minecraft.tags.FluidTags.WATER)) return;
        boolean fish = random.nextInt(3) == 0;
        for (int i = 0; i < 4; i++) {
            Mob mob = (fish ? Mars.GLIMFISH : Mars.COMB_JELLY).get().create(level.getLevel());
            if (mob == null) return;
            mob.moveTo(x + 0.5 + random.nextGaussian() * 2, at.getY() + random.nextGaussian(), z + 0.5 + random.nextGaussian() * 2, random.nextFloat() * 360, 0);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
        }
    }

    /** Гребневик: прозрачный, по восьми гребням бежит радуга. Плывёт рывками вверх и медленно тонет. */
    public static class Comb extends WaterAnimal {
        private Vec3 way = Vec3.ZERO;

        public Comb(EntityType<? extends Comb> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder attributes() {
            return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.3);
        }

        @Override
        public void travel(Vec3 to) {
            if (!isEffectiveAi() || !isInWater()) {
                super.travel(to);
                return;
            }
            if (tickCount % 70 == getId() % 70 || way == Vec3.ZERO) {
                double a = random.nextDouble() * Math.PI * 2;
                way = new Vec3(Math.cos(a) * 0.05, random.nextDouble() * 0.05 - 0.02, Math.sin(a) * 0.05);
                if (!level().getFluidState(blockPosition().above(2)).is(net.minecraft.tags.FluidTags.WATER)) way = new Vec3(way.x, -0.04, way.z);
                if (!level().getFluidState(blockPosition().below(2)).is(net.minecraft.tags.FluidTags.WATER)) way = new Vec3(way.x, 0.05, way.z);
            }
            double push = Math.max(0, Math.sin(tickCount * 0.12 + getId()));
            setDeltaMovement(getDeltaMovement().scale(0.92).add(way.scale(0.1 + 0.4 * push * (hurtTime > 0 ? 5 : 1))));
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        }

        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING) || super.isInvulnerableTo(source);
        }

        @Override
        protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SLIME_HURT_SMALL;
        }
    }

    private IceDecor() {
    }
}
