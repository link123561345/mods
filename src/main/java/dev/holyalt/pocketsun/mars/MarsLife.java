package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Живность Марса, пережившая и моря, и предшественников. */
public final class MarsLife {
    static boolean onGround(EntityType<?> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(Mars.GROUND);
    }

    static boolean hostile(EntityType<?> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && onGround(type, level, reason, pos, random);
    }

    /** Тушканчик: прыгает по дюнам и ест всё, что растёт. */
    public static class Hopper extends Rabbit {
        public Hopper(EntityType<? extends Rabbit> type, Level level) {
            super(type, level);
        }

        @Override
        public Rabbit getBreedOffspring(ServerLevel level, AgeableMob other) {
            return Mars.HOPPER.get().create(level);
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return stack.is(Mars.OXYFRUIT.get()) || super.isFood(stack);
        }
    }

    /** Пылевой скат: парит над равниной и никого не трогает. */
    public static class Ray extends PathfinderMob {
        public Ray(EntityType<? extends Ray> type, Level level) {
            super(type, level);
            moveControl = new FlyingMoveControl(this, 12, true);
        }

        public static AttributeSupplier.Builder attributes() {
            return createMobAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.FLYING_SPEED, 0.5).add(Attributes.MOVEMENT_SPEED, 0.25);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new PanicGoal(this, 1.5));
            goalSelector.addGoal(1, new WaterAvoidingRandomFlyingGoal(this, 1));
        }

        @Override
        protected PathNavigation createNavigation(Level level) {
            FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
            navigation.setCanOpenDoors(false);
            return navigation;
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (level().isClientSide) {
                if (tickCount % 5 == 0) level().addParticle(ParticleTypes.WHITE_ASH, getX(), getY(), getZ(), 0, 0, 0);
                return;
            }
            // держится в нескольких блоках над землёй
            double up = getY() - level().getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x, v.y + (up < 3 ? 0.02 : up > 9 ? -0.02 : 0) + Math.sin(tickCount * 0.07) * 0.002, v.z);
        }

        @Override
        public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.PHANTOM_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.PHANTOM_DEATH;
        }
    }

    /** Скалокраб: притворяется валуном, пока к нему не подойдут. */
    public static class Crab extends Monster {
        private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BOOLEAN);
        /** 0 - камень, 1 - на ногах; только для рисунка. */
        public float rise, riseOld;
        private int calm;

        public Crab(EntityType<? extends Crab> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder attributes() {
            return createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.7);
        }

        public boolean awake() {
            return entityData.get(AWAKE);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(AWAKE, false);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7) {
                @Override
                public boolean canUse() {
                    return awake() && super.canUse();
                }
            });
            goalSelector.addGoal(6, new RandomLookAroundGoal(this) {
                @Override
                public boolean canUse() {
                    return awake() && super.canUse();
                }
            });
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
                @Override
                protected double getFollowDistance() {
                    return awake() ? 14 : 4.5;
                }
            });
        }

        @Override
        public void aiStep() {
            super.aiStep();
            riseOld = rise;
            rise += ((awake() ? 1 : 0) - rise) * 0.22f;
            if (level().isClientSide) return;
            if (getTarget() != null) {
                calm = 0;
                if (!awake()) {
                    entityData.set(AWAKE, true);
                    playSound(SoundEvents.DEEPSLATE_BREAK, 1.2f, 0.6f);
                    ((ServerLevel) level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Mars.STONE.get().defaultBlockState()), getX(), getY() + 0.5, getZ(), 40, 0.5, 0.3, 0.5, 0.1);
                }
            } else if (awake() && ++calm > 240 && onGround()) {
                entityData.set(AWAKE, false);
                getNavigation().stop();
            }
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            return super.hurt(source, awake() ? amount : amount * 0.4f);
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return super.removeWhenFarAway(distance);
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.DEEPSLATE_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.DEEPSLATE_BREAK;
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState state) {
            playSound(SoundEvents.SPIDER_STEP, 0.2f, 0.7f);
        }
    }

    /** Песчаный червь: плывёт под песком и бросается снизу. */
    public static class Worm extends Monster {
        private static final EntityDataAccessor<Boolean> UP = SynchedEntityData.defineId(Worm.class, EntityDataSerializers.BOOLEAN);
        public float rise, riseOld;
        private int timer = 40;

        public Worm(EntityType<? extends Worm> type, Level level) {
            super(type, level);
            xpReward = 15;
        }

        public static AttributeSupplier.Builder attributes() {
            return createMonsterAttributes().add(Attributes.MAX_HEALTH, 48).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 26);
        }

        public boolean up() {
            return entityData.get(UP);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(UP, false);
        }

        @Override
        protected void registerGoals() {
            targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, null));
        }

        private static boolean soft(BlockState state) {
            return state.is(Mars.SAND.get()) || state.is(Mars.REGOLITH.get()) || state.is(Mars.SALT.get()) || state.is(Mars.OCHRE.get());
        }

        @Override
        public void aiStep() {
            super.aiStep();
            riseOld = rise;
            rise += ((up() ? 1 : 0) - rise) * (up() ? 0.34f : 0.2f);
            if (!(level() instanceof ServerLevel server)) return;
            LivingEntity target = getTarget();
            BlockState under = level().getBlockState(BlockPos.containing(getX(), getY() - 0.3, getZ()));
            if (!up()) {
                if (target == null) return;
                // бугорок песка бежит к добыче
                Vec3 to = target.position().subtract(position());
                double far = to.horizontalDistance();
                if (far > 1.1) {
                    double x = getX() + to.x / far * 0.3, z = getZ() + to.z / far * 0.3;
                    int y = level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
                    if (Math.abs(y - getY()) <= 2.1 && soft(level().getBlockState(BlockPos.containing(x, y - 0.5, z)))) setPos(x, y, z);
                }
                if (tickCount % 2 == 0) server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under.isAir() ? Mars.SAND.get().defaultBlockState() : under), getX(), getY() + 0.1, getZ(), 7, 0.4, 0.05, 0.4, 0.1);
                if (tickCount % 9 == 0) playSound(SoundEvents.SAND_BREAK, 0.7f, 0.5f);
                if (--timer > 0 || far > 2.2) return;
                entityData.set(UP, true);
                timer = 90;
                playSound(SoundEvents.RAVAGER_ROAR, 1, 0.8f);
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Mars.SAND.get().defaultBlockState()), getX(), getY() + 0.3, getZ(), 90, 1, 0.4, 1, 0.3);
                bite(2.2, 0.75);
                return;
            }
            if (target != null) {
                getLookControl().setLookAt(target, 30, 30);
                yBodyRot = Mth.approachDegrees(yBodyRot, (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90, 12);
                if (timer % 25 == 0) bite(2.9, 0.25);
            }
            if (--timer <= 0) {
                entityData.set(UP, false);
                timer = 50;
                playSound(SoundEvents.SAND_BREAK, 1.2f, 0.4f);
            }
        }

        private void bite(double reach, double lift) {
            swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            for (LivingEntity prey : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach - 0.6, 1, reach - 0.6))) {
                if (prey == this || prey instanceof Worm || distanceTo(prey) > reach + 0.6 || !doHurtTarget(prey)) continue;
                prey.push(0, lift, 0);
                prey.hurtMarked = true;
            }
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            return (up() || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) && super.hurt(source, amount);
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        public boolean isPickable() {
            return up() && super.isPickable();
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.RAVAGER_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.RAVAGER_DEATH;
        }
    }

    /** Осколочный дух: ожившая друза из пещер аврорита. */
    public static class Wisp extends Vex {
        public Wisp(EntityType<? extends Vex> type, Level level) {
            super(type, level);
        }

        @Override
        protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        }

        @Override
        public void tick() {
            super.tick();
            if (level().isClientSide && tickCount % 3 == 0) level().addParticle(ParticleTypes.END_ROD, getRandomX(0.8), getRandomY(), getRandomZ(0.8), 0, 0.01, 0);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.AMETHYST_BLOCK_CHIME;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.AMETHYST_BLOCK_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.AMETHYST_CLUSTER_BREAK;
        }
    }
}
