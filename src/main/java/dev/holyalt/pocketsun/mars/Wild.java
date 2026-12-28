package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Экстремофилы: те, кто живёт там, где жить нельзя. */
public final class Wild {
    /** Под землёй или на льду: там, где темно и холодно. */
    static boolean deep(EntityType<?> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!MarsLife.onGround(type, level, reason, pos, random)) return false;
        return !level.canSeeSky(pos) || level.getBlockState(pos.below()).is(Mars.ICE.get()) || reason == MobSpawnType.SPAWN_EGG;
    }

    /** Гигантская тихоходка: никого не трогает. Если её ранить, сворачивается в сухой бочонок и ждёт, пока опасность уйдёт. */
    public static class Tardigrade extends PathfinderMob {
        private static final EntityDataAccessor<Boolean> TUN = SynchedEntityData.defineId(Tardigrade.class, EntityDataSerializers.BOOLEAN);
        /** 0 - ходит, 1 - свернулась; только для рисунка. */
        public float curl, curlOld;
        private int sleep, milk;

        public Tardigrade(EntityType<? extends Tardigrade> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder attributes() {
            return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.13).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.ARMOR, 4);
        }

        public boolean tun() {
            return entityData.get(TUN);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(TUN, false);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new TemptGoal(this, 1.4, Ingredient.of(Mars.LICHEN.get()), false));
            goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1));
            goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6));
            goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            curlOld = curl;
            curl += ((tun() ? 1 : 0) - curl) * 0.12f;
            if (level().isClientSide) return;
            if (milk > 0) milk--;
            if (!tun()) return;
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().multiply(0.5, 1, 0.5));
            if (tickCount % 20 == 0) heal(2);
            if (--sleep <= 0) {
                entityData.set(TUN, false);
                playSound(SoundEvents.SLIME_SQUISH, 1, 0.6f);
            }
        }

        @Override
        public boolean isImmobile() {
            return tun() || super.isImmobile();
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            if (tun() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                if (!level().isClientSide) playSound(SoundEvents.SHIELD_BLOCK, 0.7f, 0.6f);
                return false;
            }
            boolean hit = super.hurt(source, amount);
            if (hit && isAlive() && !level().isClientSide && getHealth() < getMaxHealth() * 0.6f) {
                entityData.set(TUN, true);
                sleep = 400;
                playSound(SoundEvents.SLIME_SQUISH, 1.2f, 0.4f);
            }
            return hit;
        }

        /** Ей не страшны ни холод, ни жар, ни вакуум. */
        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FREEZING) || source.is(DamageTypeTags.IS_FALL) || super.isInvulnerableTo(source);
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(Mars.LICHEN.get().asItem()) && getHealth() < getMaxHealth()) {
                if (!level().isClientSide) {
                    stack.consume(1, player);
                    heal(10);
                    sleep = 0;
                    ((ServerLevel) level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1, getZ(), 8, 0.7, 0.5, 0.7, 0);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (!stack.is(Items.GLASS_BOTTLE) || tun()) return super.mobInteract(player, hand);
            if (!level().isClientSide) {
                if (milk > 0) player.displayClientMessage(net.minecraft.network.chat.Component.translatable("pocketsun.tardigrade.wait"), true);
                else {
                    milk = 6000;
                    stack.consume(1, player);
                    ItemStack gel = new ItemStack(Mars.CRYO_GEL.get());
                    if (!player.addItem(gel)) player.drop(gel, false);
                    playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1, 0.8f);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putInt("sleep", tun() ? sleep : 0);
            tag.putInt("milk", milk);
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            sleep = tag.getInt("sleep");
            milk = tag.getInt("milk");
            entityData.set(TUN, sleep > 0);
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return milk == 0 && !hasCustomName();
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return tun() ? null : SoundEvents.SNIFFER_IDLE;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SNIFFER_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SNIFFER_DEATH;
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState state) {
            playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.15f, 0.7f);
        }
    }

    /** Кремниевый червь: слеп и чует дрожь камня. Ползёт туда, где копают; того, кто крадётся, не замечает. */
    public static class SiliconWorm extends Monster {
        private Vec3 noise;
        private int memory;

        public SiliconWorm(EntityType<? extends SiliconWorm> type, Level level) {
            super(type, level);
            xpReward = 8;
        }

        public static AttributeSupplier.Builder attributes() {
            return createMonsterAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.FOLLOW_RANGE, 20);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
        }

        /** Рядом сломали блок. */
        void feel(Vec3 at) {
            noise = at;
            memory = 200;
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (!(level() instanceof ServerLevel server)) return;
            if (tickCount % 6 == 0 && getDeltaMovement().horizontalDistanceSqr() > 0.002) server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Mars.STONE.get().defaultBlockState()), getX(), getY() + 0.1, getZ(), 4, 0.4, 0.05, 0.4, 0.05);
            if (getTarget() instanceof Player player && player.isShiftKeyDown() && distanceTo(player) > 5) setTarget(null);
            if (memory <= 0 || getTarget() != null) return;
            memory--;
            if (tickCount % 10 != 0 || noise == null) return;
            getNavigation().moveTo(noise.x, noise.y, noise.z, 1.2);
            // добрался: хватает того, кто топает рядом
            Player near = server.getNearestPlayer(getX(), getY(), getZ(), 7, p -> !p.isSpectator() && !((Player) p).isCreative() && !p.isShiftKeyDown());
            if (near != null) {
                setTarget(near);
                playSound(SoundEvents.SILVERFISH_AMBIENT, 1.4f, 0.4f);
            }
        }

        @Override
        public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
            swing(InteractionHand.MAIN_HAND);
            return super.doHurtTarget(target);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.DEEPSLATE_STEP;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.CALCITE_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.CALCITE_BREAK;
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState state) {
            playSound(SoundEvents.GRAVEL_STEP, 0.25f, 0.5f);
        }
    }

    static void dig(ServerLevel level, Vec3 at) {
        for (SiliconWorm worm : level.getEntitiesOfClass(SiliconWorm.class, new net.minecraft.world.phys.AABB(at, at).inflate(20))) worm.feel(at);
    }
}
