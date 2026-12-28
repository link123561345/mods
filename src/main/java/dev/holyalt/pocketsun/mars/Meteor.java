package dev.holyalt.pocketsun.mars;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Летящий обломок Земли. */
public class Meteor extends Entity {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(Meteor.class, EntityDataSerializers.INT);

    public Meteor(EntityType<? extends Meteor> type, Level level) {
        super(type, level);
        noCulling = true;
        noPhysics = true;
    }

    /** Железный метеорит вместо обломка Земли. */
    public static final int IRON = 100;

    public static void launch(ServerLevel level, BlockPos target, boolean iron) {
        Meteor meteor = Mars.METEOR.get().create(level);
        if (meteor == null) return;
        double angle = level.random.nextDouble() * Math.PI * 2;
        Vec3 aim = Vec3.atCenterOf(target);
        Vec3 from = aim.add(Math.cos(angle) * 90, 150, Math.sin(angle) * 90);
        meteor.entityData.set(VARIANT, iron ? IRON : level.random.nextInt(EarthFragment.VARIANTS));
        meteor.moveTo(from);
        meteor.setDeltaMovement(aim.subtract(from).normalize().scale(1.6));
        level.addFreshEntity(meteor);
    }

    public int variant() {
        return entityData.get(VARIANT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VARIANT, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(VARIANT, tag.getInt("variant"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("variant", variant());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 300 * 300;
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 speed = getDeltaMovement(), from = position(), to = from.add(speed);
        if (level().isClientSide) {
            for (int i = 0; i < 6; i++) {
                double k = random.nextDouble();
                double x = from.x + speed.x * k + random.nextGaussian() * 0.9, y = from.y + 1.5 + speed.y * k + random.nextGaussian() * 0.9, z = from.z + speed.z * k + random.nextGaussian() * 0.9;
                level().addAlwaysVisibleParticle(i < 4 ? ParticleTypes.FLAME : ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x, y, z, -speed.x * 0.05, 0.02, -speed.z * 0.05);
            }
            setPos(to);
            return;
        }
        BlockHitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) {
            land((ServerLevel) level(), hit.getBlockPos());
            discard();
            return;
        }
        if (tickCount == 1 || tickCount % 40 == 0) playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 12, 0.4f);
        setPos(to);
        if (getY() < level().getMinBuildHeight() || tickCount > 600) discard();
    }

    /** Ядро метеорита: никелистое железо с жилами иридия, вокруг раскалённый камень. */
    private static void core(ServerLevel level, BlockPos pos) {
        var random = level.random;
        BlockPos mid = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos);
        double r = 1.9 + random.nextDouble();
        for (BlockPos p : BlockPos.betweenClosed(mid.offset(-5, -4, -5), mid.offset(5, 3, 5))) {
            double d = Math.sqrt(p.distSqr(mid)) + random.nextDouble() * 0.6;
            if (d < r) level.setBlock(p, (random.nextInt(100) < 24 ? Mars.IRIDIUM_ORE : Mars.METEORITE).get().defaultBlockState(), 2);
            else if (d < r + 2.4 && MarsFeatures.ground(level.getBlockState(p))) level.setBlock(p, (random.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK : Mars.CRUST.get()).defaultBlockState(), 2);
        }
        level.setBlock(mid, Mars.IRIDIUM_ORE.get().defaultBlockState(), 2);
        // осколки разлетаются по кратеру
        for (int i = 0; i < 16; i++) {
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, mid.offset(random.nextInt(21) - 10, 0, random.nextInt(21) - 10));
            if (MarsFeatures.ground(level.getBlockState(at.below()))) level.setBlock(i < 6 ? at.below() : at, i < 6 ? Mars.METEORITE.get().defaultBlockState() : i < 11 ? Blocks.FIRE.defaultBlockState() : Mars.COBBLE.get().defaultBlockState(), 3);
        }
        for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(mid, 300)) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("pocketsun.meteorite.down", mid.getX(), mid.getZ()));
            if (player.blockPosition().closerThan(mid, 160)) MarsEvents.award(player, "meteorite");
        }
    }

    private void land(ServerLevel level, BlockPos hit) {
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, hit);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(14))) {
            double d = entity.distanceTo(this);
            entity.hurt(MarsDamage.of(level, MarsDamage.METEOR, this), (float) Math.max(2, 18 - d * 1.4));
            Vec3 push = entity.position().subtract(position()).normalize().scale(Math.max(0.3, 1.8 - d * 0.1));
            entity.setDeltaMovement(entity.getDeltaMovement().add(push.x, 0.5, push.z));
            entity.hurtMarked = true;
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.WEATHER, 12, 0.6f);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.getX(), pos.getY() + 1, pos.getZ(), 6, 3, 1, 3, 0);
        level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, pos.getX(), pos.getY() + 2, pos.getZ(), 80, 4, 2, 4, 0.03);
        // чужие постройки не трогаем: обломок ложится только на природный грунт
        boolean iron = variant() == IRON;
        if (!MarsFeatures.ground(level.getBlockState(pos.below())) || !MarsFeatures.crater(level, level.random, pos, iron ? 7 + level.random.nextInt(4) : 6)) return;
        if (iron) {
            core(level, pos);
            return;
        }
        BlockPos bed = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos).above();
        int variant = variant();
        EarthFragment.fill(level, level.random, bed, variant, false);
        for (int i = 0; i < 14; i++) {
            BlockPos fire = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos.offset(level.random.nextInt(15) - 7, 0, level.random.nextInt(15) - 7));
            if (level.isEmptyBlock(fire)) level.setBlockAndUpdate(fire, Blocks.FIRE.defaultBlockState());
        }
        // кто-то пережил падение
        if (level.random.nextInt(5) < 3) {
            List<EntityType<?>> alive = variant == 3 ? List.of(EntityType.TURTLE, EntityType.AXOLOTL) : variant == 4 ? List.of(EntityType.CHICKEN, EntityType.RABBIT) : List.of(EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN, EntityType.WOLF, EntityType.CAT);
            EntityType<?> type = alive.get(level.random.nextInt(alive.size()));
            for (int i = 0; i < 2; i++) type.spawn(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.offset(5 + i, 0, 4)), MobSpawnType.EVENT);
        }
        for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(pos, 160)) MarsEvents.award(player, "earth_rain");
    }
}
