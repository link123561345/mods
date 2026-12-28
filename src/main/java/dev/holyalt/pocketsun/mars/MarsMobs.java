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
        }

        private boolean crowned() {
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
            bar.setVisible(getTarget() != null);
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

        @Override
        public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
            super.startSeenByPlayer(player);
            if (crowned()) bar.addPlayer(player);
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
        event.register(Mars.WISP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, free);
        event.register(Mars.CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(Mars.SENTINEL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
