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

        /** Что страж делает прямо сейчас: приёмы видны по позе раньше, чем бьют. */
        public static final int NONE = 0, SLAM = 1, BEAM = 2, DASH = 3;
        private static final int[] LAST = {0, 26, 62, 30}, HIT = {0, 15, 26, 12};
        private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> ACT = net.minecraft.network.syncher.SynchedEntityData.defineId(Sentinel.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
        private int acting, rest = 60;
        private net.minecraft.world.phys.Vec3 aim = net.minecraft.world.phys.Vec3.ZERO;

        public int act() {
            return entityData.get(ACT);
        }

        /** Доля приёма от 0 до 1; для рисунка. */
        public float phase(float partial) {
            int act = act();
            return act == NONE ? 0 : Math.min(1, (acting + partial) / LAST[act]);
        }

        @Override
        public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key) {
            super.onSyncedDataUpdated(key);
            if (ACT.equals(key) && level().isClientSide) acting = 0;
        }

        private void begin(int act, net.minecraft.world.entity.LivingEntity target) {
            entityData.set(ACT, act);
            acting = 0;
            aim = target.position().subtract(position()).multiply(1, 0, 1).normalize();
            getNavigation().stop();
            playSound(act == BEAM ? SoundEvents.WARDEN_SONIC_CHARGE : act == DASH ? SoundEvents.RAVAGER_STUNNED : SoundEvents.WARDEN_ANGRY, 1.4f, act == BEAM ? 1.3f : 0.8f);
        }

        /** Выбирает приём по расстоянию: вплотную бьёт о землю, издали жжёт лучом, между ними бросается вперёд. */
        private void choose() {
            net.minecraft.world.entity.LivingEntity target = getTarget();
            if (rest > 0) rest--;
            if (target == null || rest > 0 || !target.isAlive() || !hasLineOfSight(target)) return;
            double far = distanceTo(target);
            if (!crowned()) {
                // простой страж умеет только бросок
                if (far > 4 && far < 9 && onGround()) begin(DASH, target);
                return;
            }
            if (far < 5) begin(SLAM, target);
            else if (far < 20 && (far > 9 || random.nextBoolean())) begin(BEAM, target);
            else if (far < 11 && onGround()) begin(DASH, target);
        }

        private void perform(net.minecraft.server.level.ServerLevel server) {
            int act = act(), t = ++acting;
            net.minecraft.world.entity.LivingEntity target = getTarget();
            getNavigation().stop();
            // луч доворачивает медленно: от него можно уйти вбок
            if (target != null && (act == BEAM || t < HIT[act])) {
                net.minecraft.world.phys.Vec3 want = target.position().subtract(position()).multiply(1, 0, 1).normalize();
                aim = aim.lerp(want, act == BEAM && t > HIT[act] ? 0.07 : 0.3).normalize();
            }
            float turn = (float) Math.toDegrees(Math.atan2(aim.z, aim.x)) - 90;
            setYRot(turn);
            yBodyRot = yHeadRot = turn;
            if (act == SLAM && t == HIT[SLAM]) slam(server);
            else if (act == BEAM && t >= HIT[BEAM] && t < LAST[BEAM] - 8) beam(server, target, t);
            else if (act == DASH && t >= HIT[DASH] && t < HIT[DASH] + 9) {
                if (t == HIT[DASH]) playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.4f, 0.6f);
                setDeltaMovement(aim.x * 0.85, Math.min(0, getDeltaMovement().y), aim.z * 0.85);
                hasImpulse = true;
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, getX(), getY() + 0.1, getZ(), 4, 0.3, 0.05, 0.3, 0.02);
                for (net.minecraft.world.entity.player.Player player : server.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, getBoundingBox().inflate(0.5))) if (player.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                    player.knockback(1.1, -aim.x, -aim.z);
                    player.hurtMarked = true;
                }
            }
            if (t < LAST[act]) return;
            entityData.set(ACT, NONE);
            acting = 0;
            // чем меньше здоровья, тем чаще приёмы
            rest = crowned() ? 26 + (int) (54 * getHealth() / getMaxHealth()) : 130;
        }

        /** Удар о землю: волна расходится по полу, кто в прыжке - того не заденет. */
        private void slam(net.minecraft.server.level.ServerLevel server) {
            playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4f, 0.7f);
            for (int ring = 1; ring <= 3; ring++) for (int k = 0; k < 14 * ring; k++) {
                double a = k * Math.PI * 2 / (14 * ring);
                server.sendParticles(ring == 3 ? net.minecraft.core.particles.ParticleTypes.CLOUD : net.minecraft.core.particles.ParticleTypes.CRIT, getX() + Math.cos(a) * ring * 1.7, getY() + 0.15, getZ() + Math.sin(a) * ring * 1.7, 1, 0, 0.05, 0, 0.05);
            }
            for (net.minecraft.world.entity.player.Player player : server.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, getBoundingBox().inflate(5, 1, 5))) {
                if (!player.onGround() || !player.hurt(damageSources().mobAttack(this), 7)) continue;
                player.knockback(1.3, getX() - player.getX(), getZ() - player.getZ());
                player.setDeltaMovement(player.getDeltaMovement().add(0, 0.25, 0));
                player.hurtMarked = true;
            }
        }

        /** Луч из груди: упирается в стены, жжёт всех на своём пути. */
        private void beam(net.minecraft.server.level.ServerLevel server, net.minecraft.world.entity.LivingEntity target, int t) {
            net.minecraft.world.phys.Vec3 from = position().add(aim.x * 0.6, getBbHeight() * 0.62, aim.z * 0.6);
            double lean = target == null ? 0 : net.minecraft.util.Mth.clamp((target.getY() + target.getBbHeight() * 0.5 - from.y) / Math.max(2, distanceTo(target)), -0.5, 0.5);
            net.minecraft.world.phys.Vec3 way = new net.minecraft.world.phys.Vec3(aim.x, lean, aim.z).normalize(), to = from.add(way.scale(20));
            var wall = server.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
            to = wall.getLocation();
            double far = to.distanceTo(from);
            if (t % 8 == 2) playSound(SoundEvents.BEACON_ACTIVATE, 1.1f, 1.9f);
            for (double d = 0.4; d < far; d += 0.45) server.sendParticles(d % 0.9 < 0.45 ? net.minecraft.core.particles.ParticleTypes.END_ROD : net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, from.x + way.x * d, from.y + way.y * d, from.z + way.z * d, 1, 0.03, 0.03, 0.03, 0);
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA, to.x, to.y, to.z, 1, 0.1, 0.1, 0.1, 0);
            if (t % 5 != 0) return;
            for (net.minecraft.world.entity.player.Player player : server.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, new net.minecraft.world.phys.AABB(from, to).inflate(0.6))) {
                if (player.getBoundingBox().inflate(0.35).clip(from, to).isEmpty()) continue;
                if (player.hurt(damageSources().mobAttack(this), 4)) player.setRemainingFireTicks(30);
            }
        }

        /** Пока идёт приём, обычных ударов нет. */
        @Override
        public boolean doHurtTarget(net.minecraft.world.entity.Entity victim) {
            return act() == NONE && super.doHurtTarget(victim);
        }

        @Override
        protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(DORMANT, false);
            builder.define(ACT, NONE);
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
                if (act() != NONE) acting++;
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
            if (level() instanceof net.minecraft.server.level.ServerLevel server) {
                if (act() != NONE) perform(server);
                else choose();
            }
            if (crowned()) bar.setProgress(getHealth() / getMaxHealth());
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
        event.put(Mars.CREWMATE.get(), net.minecraft.world.entity.Mob.createMobAttributes().build());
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
