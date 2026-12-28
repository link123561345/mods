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
        Mars.ROVERS.values().forEach(type -> event.put(type.get(), Rover.attributes().build()));
    }

    @SubscribeEvent
    public static void placements(RegisterSpawnPlacementsEvent event) {
        event.register(Mars.CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(Mars.SENTINEL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
