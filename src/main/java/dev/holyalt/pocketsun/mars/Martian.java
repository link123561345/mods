package dev.holyalt.pocketsun.mars;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** Марсианин, проснувшийся во льду. Днём занят своим делом, вечером сидит у огня, ночью спит дома. */
public class Martian extends AbstractVillager {
    public static final String[] ROLES = {"keeper", "gardener", "engineer", "doctor", "stargazer", "kid1", "kid2"};
    public static final int NONE = 0, FROZEN = 1, SIT = 2, WORK = 3, PLAY = 4;
    /** Сколько тиков он поднимается изо льда. */
    public static final int RISE = 80;
    private static final byte WAVE = 70;
    private static final EntityDataAccessor<Integer> ROLE = SynchedEntityData.defineId(Martian.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Martian.class, EntityDataSerializers.INT);

    /** 0 - во льду, 1 - на ногах; только для рисунка. */
    public float rise = 1, riseOld = 1, sit, sitOld, work, workOld;
    /** Сколько тиков ещё машет рукой. */
    public int wave;

    private int restock, offended, task, plan, greeted;
    private Vec3 goal;

    public Martian(EntityType<? extends Martian> type, Level level) {
        super(type, level);
        ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROLE, 0);
        builder.define(ACT, NONE);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ROLE.equals(key)) refreshDimensions();
    }

    public int role() {
        return Math.floorMod(entityData.get(ROLE), ROLES.length);
    }

    public int act() {
        return entityData.get(ACT);
    }

    void act(int act) {
        if (act() != act) entityData.set(ACT, act);
    }

    /** Задаёт роль: облик, имя, товары. */
    void become(int role) {
        entityData.set(ROLE, role);
        if (role >= Awake.FOLK) setPathfindingMalus(PathType.WATER, 0);
    }

    @Override
    public boolean isBaby() {
        return role() >= Awake.FOLK;
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable("pocketsun.martian." + ROLES[role()]);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 0.75));
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Monster.class, 8, 0.6, 0.7));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 7));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    // ------------------------------------------------------------------ пробуждение

    void freeze() {
        act(FROZEN);
        setNoAi(true);
        rise = riseOld = 0;
    }

    void wake() {
        act(NONE);
        level().playSound(null, blockPosition(), SoundEvents.GLASS_BREAK, getSoundSource(), 1.2f, 0.6f + random.nextFloat() * 0.3f);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.PACKED_ICE.defaultBlockState()), getX(), getY() + 0.4, getZ(), 40, 0.35, 0.2, 0.35, 0.1);
            server.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.3, getZ(), 14, 0.3, 0.1, 0.3, 0.02);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        riseOld = rise;
        sitOld = sit;
        workOld = work;
        if (level().isClientSide) {
            boolean frozen = act() == FROZEN;
            if (tickCount < 3 && frozen) rise = riseOld = 0;
            rise = frozen ? Math.max(0, rise - 0.05f) : Math.min(1, rise + 1f / RISE);
            sit += ((act() == SIT ? 1 : 0) - sit) * 0.18f;
            work += ((act() == WORK || act() == PLAY ? 1 : 0) - work) * 0.15f;
            if (wave > 0) wave--;
            if (rise > 0 && rise < 0.9f && random.nextInt(3) == 0) level().addParticle(ParticleTypes.SNOWFLAKE, getRandomX(0.6), getY() + random.nextDouble() * 1.8, getRandomZ(0.6), 0, 0.01, 0);
            return;
        }
        if (offended > 0) offended--;
        if (greeted > 0) greeted--;
        if (++restock > 12000) {
            restock = 0;
            if (offers != null) offers.forEach(MerchantOffer::resetUses);
        }
        if (tickCount % 40 == 0 && getHealth() < getMaxHealth()) heal(1);
    }

    // ------------------------------------------------------------------ день марсианина

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 5 != 0 || !(level() instanceof ServerLevel server)) return;
        MarsData data = MarsData.get(server.getServer());
        if (level().dimension() != Mars.LEVEL || data.wake < Awake.SETTLED || data.village == null) return;
        long time = server.getDayTime() % 24000;
        boolean night = time > 13000 && time < 23200, evening = time > 11200 && time <= 13000;
        if (isSleeping()) {
            if (!night) stopSleeping();
            return;
        }
        // покупатель ушёл или пропал, не закрыв окно
        if (getTradingPlayer() != null && (!(getTradingPlayer().containerMenu instanceof net.minecraft.world.inventory.MerchantMenu) || getTradingPlayer().distanceTo(this) > 9)) setTradingPlayer(null);
        if (isTrading() || getLastHurtByMob() != null) {
            act(NONE);
            return;
        }
        greet(server);
        BlockPos bed = night ? Awake.bed(server, data, role()) : null;
        if (bed != null) {
            if (position().distanceToSqr(bed.getCenter()) < 5) {
                act(NONE);
                getNavigation().stop();
                startSleeping(bed);
            } else go(bed.getCenter(), 0.55, 1.6);
        } else if (night || evening) {
            Vec3 seat = Awake.seat(data, role());
            if (seat == null || go(seat, 0.5, 1.9)) sitBy(data);
        } else if (role() >= Awake.FOLK) play(server, data);
        else labour(server, data);
    }

    /** Идёт к месту. true - уже пришёл. */
    private boolean go(Vec3 to, double speed, double near) {
        if (position().distanceToSqr(to) < near * near) {
            getNavigation().stop();
            return true;
        }
        act(NONE);
        if (getNavigation().isDone() || goal == null || goal.distanceToSqr(to) > 1) {
            goal = to;
            getNavigation().moveTo(to.x, to.y, to.z, speed);
        }
        return false;
    }

    private void sitBy(MarsData data) {
        act(SIT);
        BlockPos fire = data.village;
        getLookControl().setLookAt(fire.getX() + 0.5, getEyeY() - 0.4, fire.getZ() + 0.5);
        if (goal != null && position().distanceToSqr(goal) < 4) setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
    }

    private void labour(ServerLevel level, MarsData data) {
        task -= 5;
        // пока посёлок строится, все при деле у новой стены
        BlockPos site = Awake.building();
        if (site != null) {
            double a = role() * 1.257 + data.villageStage;
            Vec3 by = new Vec3(site.getX() + 0.5 + Math.cos(a) * 7.5, site.getY(), site.getZ() + 0.5 + Math.sin(a) * 7.5);
            if (go(by, 0.5, 3)) {
                act(WORK);
                getLookControl().setLookAt(site.getX() + 0.5, site.getY() + 1.5, site.getZ() + 0.5);
                if (tickCount % 20 == 0) swing(InteractionHand.MAIN_HAND);
            }
            return;
        }
        if (task <= 0) {
            task = 160 + random.nextInt(260);
            plan = random.nextInt(3);
            goal = null;
            if (plan == 0) {
                Vec3 walk = LandRandomPos.getPos(this, 12, 5);
                if (walk != null && walk.distanceTo(data.village.getCenter()) < 30) goal = walk;
            }
        }
        if (plan == 0) {
            act(NONE);
            if (goal != null && getNavigation().isDone() && position().distanceToSqr(goal) > 4) getNavigation().moveTo(goal.x, goal.y, goal.z, 0.42);
            return;
        }
        BlockPos post = Awake.post(level, data, role());
        if (post == null || go(post.getCenter(), 0.45, 2)) {
            act(WORK);
            if (post != null) getLookControl().setLookAt(post.getX() + 0.5, post.getY() + 0.7, post.getZ() + 0.5);
        }
    }

    private void play(ServerLevel level, MarsData data) {
        task -= 5;
        if (task <= 0) {
            task = 200 + random.nextInt(200);
            plan = random.nextInt(4);
        }
        if (plan < 2 && data.water != null) {
            // к воде, как когда-то
            if (go(Awake.splash(data, role()), 0.75, 2)) act(PLAY);
            if (isInWater()) for (ServerPlayer player : level.players()) if (player.distanceTo(this) < 32) Awake.wet(player);
            return;
        }
        if (plan == 2) {
            // догонялки
            List<Martian> kids = level.getEntitiesOfClass(Martian.class, getBoundingBox().inflate(24), m -> m != this && m.isBaby());
            Vec3 at = kids.isEmpty() ? data.village.getCenter() : kids.get(0).position();
            if (go(at, 0.8, 1.6)) act(PLAY);
            return;
        }
        double a = tickCount * 0.03 + role();
        go(new Vec3(data.village.getX() + 0.5 + Math.cos(a) * 5, data.village.getY(), data.village.getZ() + 0.5 + Math.sin(a) * 5), 0.7, 1.2);
    }

    private void greet(ServerLevel level) {
        if (greeted > 0) return;
        Player near = level.getNearestPlayer(this, 7);
        if (near == null || !hasLineOfSight(near)) return;
        greeted = 2400 + random.nextInt(1200);
        getLookControl().setLookAt(near);
        level.broadcastEntityEvent(this, WAVE);
        playSound(Awake.VOICE, 0.8f, isBaby() ? 1.5f : voice());
    }

    private float voice() {
        return new float[]{0.82f, 1.12f, 0.92f, 1.04f, 0.98f, 1.5f, 1.6f}[role()];
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == WAVE) wave = 46;
        else super.handleEntityEvent(id);
    }

    // ------------------------------------------------------------------ разговор и торговля

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isTrading() || act() == FROZEN || isSleeping() || player.getItemInHand(hand).is(Mars.MARTIAN_EGG.get())) return InteractionResult.PASS;
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.CONSUME;
        String name = ROLES[role()];
        if (offended > 0) say(player, "pocketsun.martian.offended");
        else if (isBaby()) {
            say(player, "pocketsun.martian." + name + ".say" + (1 + random.nextInt(2)));
            level().broadcastEntityEvent(this, WAVE);
        } else {
            say(player, "pocketsun.martian." + name + ".say" + (1 + random.nextInt(4)));
            setTradingPlayer(player);
            openTradingScreen(player, getDisplayName(), 1);
        }
        return InteractionResult.CONSUME;
    }

    void say(Player player, String key) {
        player.sendSystemMessage(line(key));
        playSound(Awake.VOICE, 0.9f, voice());
    }

    Component line(String key) {
        return Component.empty().append(getTypeName().copy().withStyle(ChatFormatting.GOLD)).append(Component.literal(": ").withStyle(ChatFormatting.GRAY)).append(Component.translatable(key));
    }

    private void sell(ItemLike what, int count, int coins, int uses) {
        offers.add(new MerchantOffer(new ItemCost(Mars.ANCIENT_COIN.get(), coins), new ItemStack(what, count), uses, 3, 0));
    }

    private void buy(ItemLike what, int count, int coins, int uses) {
        offers.add(new MerchantOffer(new ItemCost(what, count), Optional.empty(), new ItemStack(Mars.ANCIENT_COIN.get(), coins), uses, 2, 0));
    }

    @Override
    protected void updateTrades() {
        if (offers == null) return;
        switch (role()) {
            case 0 -> {
                buy(Mars.CLAY_DOLL.get(), 1, 3, 8);
                buy(Mars.SUN_IDOL.get(), 1, 6, 8);
                buy(Items.BOOK, 4, 1, 12);
                sell(Mars.ANCIENT_LANTERN.get(), 2, 1, 16);
                sell(Mars.SUN_LAMP.get(), 4, 2, 16);
                sell(Mars.FRIEND.get(), 1, 12, 4);
            }
            case 1 -> {
                buy(Items.WHEAT, 16, 1, 16);
                buy(Items.POTATO, 20, 1, 16);
                buy(Items.OAK_SAPLING, 4, 1, 12);
                buy(Items.BEETROOT_SEEDS, 12, 1, 12);
                sell(Mars.OXYFRUIT.get(), 6, 1, 16);
                sell(Items.GOLDEN_CARROT, 4, 2, 12);
                sell(Items.HONEY_BOTTLE, 2, 1, 12);
                sell(Items.CHERRY_SAPLING, 2, 3, 6);
            }
            case 2 -> {
                buy(Mars.INGOT.get(), 6, 1, 16);
                buy(Items.COPPER_INGOT, 16, 1, 16);
                buy(Items.REDSTONE, 24, 1, 12);
                sell(Mars.NICKEL.get(), 4, 2, 12);
                sell(Mars.IRIDIUM.get(), 1, 4, 8);
                sell(Mars.SUPERCONDUCTOR.get(), 1, 6, 6);
                sell(Mars.DATA_CRYSTAL.get(), 1, 9, 4);
            }
            case 3 -> {
                buy(Mars.SULFUR_DUST.get(), 16, 1, 12);
                buy(Items.GLASS_BOTTLE, 12, 1, 12);
                sell(Mars.CANISTER.get(), 6, 1, 16);
                sell(Mars.CRYO_GEL.get(), 1, 3, 8);
                sell(Items.GOLDEN_APPLE, 1, 5, 8);
                sell(Items.TOTEM_OF_UNDYING, 1, 24, 1);
            }
            case 4 -> {
                buy(Items.AMETHYST_SHARD, 12, 1, 12);
                buy(Mars.RAW_PHOBOSITE.get(), 12, 1, 12);
                buy(Mars.EARTH_RECORD.get(), 1, 4, 8);
                sell(Items.SPYGLASS, 1, 2, 4);
                sell(Mars.DEIMOS_CRYSTAL.get(), 4, 3, 12);
                sell(Mars.DEPTH_CRYSTAL.get(), 1, 5, 6);
                sell(Mars.STAR_SHARD.get(), 1, 10, 4);
            }
            default -> {
            }
        }
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        if (getTradingPlayer() instanceof ServerPlayer player) MarsEvents.award(player, "trade_martian");
        level().addFreshEntity(new ExperienceOrb(level(), getX(), getY() + 0.5, getZ(), 2 + random.nextInt(3)));
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    // ------------------------------------------------------------------ прочее

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (act() == FROZEN && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        boolean hit = super.hurt(source, amount);
        if (hit && !level().isClientSide && source.getEntity() instanceof Player player && !player.isCreative()) {
            // обиду помнят весь день и всем посёлком
            for (Martian all : level().getEntitiesOfClass(Martian.class, getBoundingBox().inflate(48))) all.offended = 12000;
        }
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel server) Awake.lost(server, this);
        super.die(source);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isSleeping() || act() == FROZEN ? null : Awake.VOICE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 700;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5f;
    }

    @Override
    public float getVoicePitch() {
        return voice() + (random.nextFloat() - 0.5f) * 0.08f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return Awake.VOICE;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return Awake.VOICE;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return Awake.VOICE;
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean good) {
        return Awake.VOICE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("role", role());
        tag.putBoolean("frozen", act() == FROZEN);
        tag.putInt("restock", restock);
        tag.putInt("offended", offended);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        become(tag.getInt("role"));
        if (tag.getBoolean("frozen")) act(FROZEN);
        restock = tag.getInt("restock");
        offended = tag.getInt("offended");
    }

    static boolean bedAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof BedBlock;
    }
}
