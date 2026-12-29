package dev.holyalt.pocketsun.mars;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD)
public final class MarsMobs {
    /** Пылевой ползун: ночной охотник марсианских равнин. */
    public static class Crawler extends Spider {
        public Crawler(EntityType<? extends Spider> type, Level level) {
            super(type, level);
        }

        @Override
        public float getVoicePitch() {
            return super.getVoicePitch() * 0.7f;
        }
    }

    /** Страж: последний робот вымершей цивилизации. */
    public static class Sentinel extends Zombie {
        public Sentinel(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        private static final String CROWN = "pocketsun_guardian";
        private final net.minecraft.server.level.ServerBossEvent bar = new net.minecraft.server.level.ServerBossEvent(net.minecraft.network.chat.Component.translatable("entity.pocketsun.high_sentinel"),
                net.minecraft.world.BossEvent.BossBarColor.YELLOW, net.minecraft.world.BossEvent.BossBarOverlay.NOTCHED_10);

        private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DORMANT = net.minecraft.network.syncher.SynchedEntityData.defineId(Sentinel.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
        /** Сколько тиков страж поднимается с колена. */
        public static final int WAKE = 76;
        /** 0 - на колене, 1 - стоит; только для рисунка. */
        public float rise = 1, riseOld = 1;
        private int waking;

        @Override
        protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(DORMANT, false);
        }

        public boolean dormant() {
            return entityData.get(DORMANT);
        }

        @Override
        public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putBoolean("dormant", dormant() || waking > 0);
        }

        @Override
        public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            // стражи из миров до версии 2.9 ещё не умели спать
            sleep(tag.getBoolean("dormant") || crowned() && !tag.contains("dormant") && getHealth() >= getMaxHealth());
        }

        private void sleep(boolean value) {
            entityData.set(DORMANT, value);
            // спящего не выдаёт ни полоса здоровья, ни музыка боя
            if (value) bar.removeAllPlayers();
            if (crowned()) setNoAi(value);
        }

        /** Спящий хранитель ждёт, пока к нему подойдут, и поднимается с колена. */
        @Override
        public void aiStep() {
            super.aiStep();
            riseOld = rise;
            if (level().isClientSide) {
                if (tickCount < 3 && dormant()) rise = riseOld = 0;
                rise = dormant() ? Math.max(0, rise - 0.1f) : Math.min(1, rise + 1f / WAKE);
                return;
            }
            if (waking > 0 && --waking == 0) setNoAi(false);
            if (tickCount % 5 == 0) announce();
            if (!dormant() || tickCount % 5 != 0) return;
            net.minecraft.world.entity.player.Player player = level().getNearestPlayer(getX(), getY(), getZ(), 11, p -> !p.isSpectator() && p instanceof net.minecraft.world.entity.player.Player near && !near.isCreative() && (crowned() || !Awake.friend(near)));
            if (player == null || !hasLineOfSight(player)) return;
            float turn = (float) Math.toDegrees(Math.atan2(player.getZ() - getZ(), player.getX() - getX())) - 90;
            setYRot(turn);
            yBodyRot = yHeadRot = turn;
            wake();
        }

        private void wake() {
            entityData.set(DORMANT, false);
            waking = WAKE;
            setNoAi(true);
            playSound(SoundEvents.WARDEN_EMERGE, 1.6f, 0.8f);
            if (!dev.holyalt.pocketsun.PocketSun.SCENES.get()) return;
            for (net.minecraft.world.entity.player.Player player : level().players()) if (player.distanceTo(this) < 24 && player instanceof net.minecraft.server.level.ServerPlayer near) {
                near.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, WAKE + 20, 4, false, false));
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(near, new MarsNetwork.Cut(2, blockPosition(), getId(), crowned() ? "entity.pocketsun.high_sentinel" : ""));
            }
        }

        @Override
        public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
            if (!level().isClientSide && (dormant() || waking > 0) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                if (dormant()) wake();
                return false;
            }
            return super.hurt(source, amount);
        }

        /** Делает стража хранителем подземелья. */
        void crown() {
            addTag(CROWN);
            setPersistenceRequired();
            setCustomName(net.minecraft.network.chat.Component.translatable("entity.pocketsun.high_sentinel"));
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(130);
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(9);
            getAttribute(Attributes.ARMOR).setBaseValue(12);
            getAttribute(Attributes.SCALE).setBaseValue(1.45);
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25);
            setHealth(130);
            sleep(true);
        }

        boolean crowned() {
            return getTags().contains(CROWN);
        }

        @Override
        protected net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> getDefaultLootTable() {
            return crowned() ? net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Mars.id("entities/high_sentinel")) : super.getDefaultLootTable();
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            if (!crowned()) return;
            bar.setProgress(getHealth() / getMaxHealth());
            // удар о землю отбрасывает тех, кто стоит вплотную
            if (getTarget() != null && tickCount % 110 == 0 && distanceTo(getTarget()) < 5 && level() instanceof net.minecraft.server.level.ServerLevel server) {
                playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.7f);
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, getX(), getY() + 0.2, getZ(), 50, 2, 0.1, 2, 0.05);
                for (net.minecraft.world.entity.player.Player player : server.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, getBoundingBox().inflate(4, 1, 4))) {
                    player.knockback(1.3, getX() - player.getX(), getZ() - player.getZ());
                    player.hurtMarked = true;
                }
            }
        }

        /** Полоса появляется у того, кто сам подошёл к проснувшемуся стражу и видит его, и пропадает, если он ушёл далеко. */
        private void announce() {
            for (net.minecraft.server.level.ServerPlayer player : java.util.List.copyOf(bar.getPlayers())) if (dormant() || waking > 0 || !player.isAlive() || player.level() != level() || player.distanceTo(this) > 36) bar.removePlayer(player);
            if (!crowned() || dormant() || waking > 0) return;
            for (net.minecraft.world.entity.player.Player near : level().players()) if (near instanceof net.minecraft.server.level.ServerPlayer player && !player.isSpectator() && player.isAlive() && player.distanceTo(this) < 15 && hasLineOfSight(player)) bar.addPlayer(player);
        }

        @Override
        public void die(net.minecraft.world.damagesource.DamageSource source) {
            super.die(source);
            if (crowned()) for (net.minecraft.server.level.ServerPlayer player : bar.getPlayers()) MarsEvents.award(player, "guardian");
            bar.removeAllPlayers();
        }

        @Override
        public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
            super.stopSeenByPlayer(player);
            bar.removePlayer(player);
        }

        @Override
        protected boolean isSunSensitive() {
            return false;
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }

        @Override
        public boolean isBaby() {
            return false;
        }

        @Override
        public void setBaby(boolean baby) {
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.CONDUIT_AMBIENT_SHORT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.IRON_GOLEM_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.IRON_GOLEM_DEATH;
        }

        @Override
        protected SoundEvent getStepSound() {
            return SoundEvents.IRON_GOLEM_STEP;
        }
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(Mars.CRAWLER.get(), Spider.createAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.32).build());
        event.put(Mars.SENTINEL.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 32).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.ARMOR, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0).build());
    }

    @SubscribeEvent
    public static void rovers(EntityAttributeCreationEvent event) {
        event.put(Mars.HOPPER.get(), net.minecraft.world.entity.animal.Rabbit.createAttributes().add(Attributes.MAX_HEALTH, 6).build());
        event.put(Mars.RAY.get(), MarsLife.Ray.attributes().build());
        event.put(Mars.CRAB.get(), MarsLife.Crab.attributes().build());
        event.put(Mars.WORM.get(), MarsLife.Worm.attributes().build());
        event.put(Mars.MARTIAN.get(), Martian.attributes().build());
        event.put(Mars.TARDIGRADE.get(), Wild.Tardigrade.attributes().build());
        event.put(Mars.ICE_TARDIGRADE.get(), Wild.Tardigrade.attributes().add(Attributes.MAX_HEALTH, 16).build());
        event.put(Mars.COMB_JELLY.get(), IceDecor.Comb.attributes().build());
        event.put(Mars.LUMEN_JELLY_MOB.get(), TitanLife.Jelly.attributes().build());
        event.put(Mars.SHELLBACK.get(), TitanLife.Shellback.attributes().build());
        event.put(Mars.SKITTER.get(), TitanLife.Skitter.attributes().build());
        event.put(Mars.STALKER.get(), TitanLife.Stalker.attributes().build());
        event.put(Mars.GLIMFISH.get(), TitanLife.Glimfish.attributes().build());
        event.put(Mars.LEVIATHAN.get(), TitanLife.Leviathan.attributes().build());
        event.put(Mars.TUBE_WORM.get(), TitanLife.Tube.attributes().build());
        event.put(Mars.SILICON_WORM.get(), Wild.SiliconWorm.attributes().build());
        event.put(Mars.WISP.get(), net.minecraft.world.entity.monster.Vex.createAttributes().build());
        Mars.ROVERS.values().forEach(type -> event.put(type.get(), Rover.attributes().build()));
    }

    @SubscribeEvent
    public static void placements(RegisterSpawnPlacementsEvent event) {
        var free = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(Mars.HOPPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MarsLife::onGround, free);
        event.register(Mars.RAY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MarsLife::onGround, free);
        event.register(Mars.CRAB.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MarsLife::hostile, free);
        event.register(Mars.WORM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MarsLife::hostile, free);
        event.register(Mars.TARDIGRADE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Wild::deep, free);
        event.register(Mars.ICE_TARDIGRADE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(Mars.CRYO_MOSS.get()) || reason == net.minecraft.world.entity.MobSpawnType.SPAWN_EGG, free);
        for (EntityType<? extends net.minecraft.world.entity.Mob> type : java.util.List.of(Mars.LUMEN_JELLY_MOB.get(), Mars.SHELLBACK.get(), Mars.SKITTER.get(), Mars.TUBE_WORM.get())) event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, TitanLife::under, free);
        event.register(Mars.STALKER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && TitanLife.under(type, level, reason, pos, random) && (reason == net.minecraft.world.entity.MobSpawnType.SPAWN_EGG || TitanLife.lone(level, pos)), free);
        for (EntityType<? extends net.minecraft.world.entity.Mob> type : java.util.List.of(Mars.GLIMFISH.get(), Mars.LEVIATHAN.get(), Mars.COMB_JELLY.get())) event.register(type, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, TitanLife::under, free);
        event.register(Mars.SILICON_WORM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, free);
        event.register(Mars.WISP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, free);
        event.register(Mars.CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(Mars.SENTINEL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
