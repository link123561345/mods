package dev.holyalt.pocketsun.mars;

import static dev.holyalt.pocketsun.mars.VenusShape.hash;

import com.mojang.serialization.MapCodec;
import dev.holyalt.pocketsun.mars.VenusShape.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Под корой Титана: пещеры с тёплой водой, где жизнь никогда не видела света и светится сама. */
public final class TitanLife {
    /** Ниже этой высоты начинается живой мир, вода в нём стоит на уровне POOL. */
    public static final int CRUST = 60, POOL = 22;

    // ------------------------------------------------------------------ пещеры

    /** 0 - сад из мха, 1 - светящийся лес, 2 - подземное море с рифом. */
    static int kind(Field f, double x, double z) {
        double n = f.at(x * 0.42 + 300, 50, z * 0.42);
        return n > 0.10 ? 2 : n < -0.10 ? 1 : 0;
    }

    static String region(Field f, double x, double z) {
        return new String[]{"titan_garden", "titan_glow", "titan_reef"}[kind(f, x, z)];
    }

    /** Колодец в коре: через него спускаются вниз. Ближайший всегда рядом с посадкой. Возвращает расстояние до середины. */
    static double well(Field f, double x, double z) {
        double best = Math.hypot(x - 62, z - 44);
        int cx = (int) Math.floor(x / 300), cz = (int) Math.floor(z / 300);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) if (hash(f, cx + i, cz + k, 500) < 0.6) best = Math.min(best, Math.hypot(x - (cx + i + 0.2 + 0.6 * hash(f, cx + i, cz + k, 501)) * 300, z - (cz + k + 0.2 + 0.6 * hash(f, cx + i, cz + k, 502)) * 300));
        return best;
    }

    /** Середина ближайшего колодца: её показывает сканер. */
    static int[] entrance(Field f, double x, double z) {
        int[] best = {62, 44};
        double near = Math.hypot(x - 62, z - 44);
        int cx = (int) Math.floor(x / 300), cz = (int) Math.floor(z / 300);
        for (int i = -2; i <= 2; i++) for (int k = -2; k <= 2; k++) if (hash(f, cx + i, cz + k, 500) < 0.6) {
            double wx = (cx + i + 0.2 + 0.6 * hash(f, cx + i, cz + k, 501)) * 300, wz = (cz + k + 0.2 + 0.6 * hash(f, cx + i, cz + k, 502)) * 300;
            if (Math.hypot(x - wx, z - wz) < near) {
                near = Math.hypot(x - wx, z - wz);
                best = new int[]{(int) wx, (int) wz};
            }
        }
        return best;
    }

    private static double floor(Field f, double x, double z) {
        double n = f.at(x * 0.42 + 300, 50, z * 0.42), sea = VenusShape.smooth((n - 0.06) / 0.10), hole = VenusShape.smooth((14 - well(f, x, z)) / 7);
        double h = 25 + 6 * f.at(x * 1.1, 51, z * 1.1) + 2.5 * f.at(x * 3.4, 52, z * 3.4) - 12 * sea + 13 * sea * VenusShape.smooth((f.at(x * 1.7, 56, z * 1.7) - 0.22) / 0.1);
        return Math.max(8, h - (h - 11) * hole);
    }

    /** Плотность: больше нуля - порода, меньше - пустота. */
    static double caves(Field f, double x, double y, double z) {
        double w = well(f, x, z), shaft = 6.5 + 1.8 * f.at(x * 3, y * 2, z * 3);
        double low = floor(f, x, z), high = 49 + 5 * f.at(x * 0.9, 53, z * 0.9) - 5 * Math.max(0, f.at(x * 3.6, 54, z * 3.6));
        if (w < shaft && y > low) return -Math.min(1, (shaft - w) / 3);
        double open = Math.min(y - low, high - y) / 6, pillar = Math.max(0, f.at(x * 1.5 + 70, 55, z * 1.5) - 0.17) * 14;
        return Mth.clamp(-open + pillar + 0.5 * f.at(x * 2.4, y * 2.8, z * 2.4), -1, 1);
    }

    /** Озёра метана наверху, вода внизу, всё живое по стенам и полу. Зовётся один раз на чанк. */
    static void decorate(WorldGenLevel level, Field f, RandomSource random, int x0, int z0) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState methane = Mars.METHANE_BLOCK.get().defaultBlockState(), water = Blocks.WATER.defaultBlockState(), air = Blocks.AIR.defaultBlockState();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            for (int y = MoonShape.METHANE; y > CRUST; y--) {
                p.set(x, y, z);
                if (!level.getBlockState(p).isAir()) break;
                if (MoonShape.lakes(f, x, z) > 0.35 && well(f, x, z) > 16) level.setBlock(p, methane, 2);
            }
            int kind = kind(f, x, z);
            boolean dry = false;
            for (int y = POOL; y > 4; y--) {
                p.set(x, y, z);
                BlockState there = level.getBlockState(p);
                if (there.isAir()) level.setBlock(p, water, 2);
                else if (y == POOL) dry = true;
            }
            // пол и потолок
            for (int y = 6; y < CRUST - 2; y++) {
                p.set(x, y, z);
                if (!MarsFeatures.ground(level.getBlockState(p))) continue;
                BlockState above = level.getBlockState(p.above()), below = level.getBlockState(p.below());
                boolean wet = above.is(Blocks.WATER);
                if (above.isAir() || wet) {
                    int roll = random.nextInt(100);
                    BlockState top = wet ? (kind == 2 && roll < 34 ? Mars.REEF_CORAL : kind == 2 && roll < 52 ? Mars.REEF_CORAL_GOLD : Mars.TITAN_MUD).get().defaultBlockState() : (kind == 1 && roll < 30 ? Mars.TITAN_MUD : Mars.LUMEN_MOSS).get().defaultBlockState();
                    level.setBlock(p, top, 2);
                    int grow = random.nextInt(100);
                    p.move(0, 1, 0);
                    if (wet) {
                        if (grow < (kind == 2 ? 30 : 12)) level.setBlock(p, (grow % 3 == 0 ? Mars.REEF_FAN : Mars.REEF_GRASS).get().defaultBlockState(), 2);
                    } else if (top.is(Mars.LUMEN_MOSS.get())) {
                        if (grow < 16) level.setBlock(p, Mars.GLOW_FROND.get().defaultBlockState(), 2);
                        else if (grow < 21) level.setBlock(p, Mars.AMBER_BULB.get().defaultBlockState(), 2);
                        else if (grow < 24) level.setBlock(p, Mars.STAR_LILY.get().defaultBlockState(), 2);
                    }
                } else if (below.isAir() && y > POOL + 8) {
                    // с потолка свисают нити
                    if (random.nextInt(9) == 0) {
                        int len = 2 + random.nextInt(kind == 1 ? 9 : 5);
                        for (int k = 1; k <= len; k++) {
                            p.set(x, y - k, z);
                            if (!level.getBlockState(p).isAir() || !level.getBlockState(p.below()).isAir()) break;
                            level.setBlock(p, Mars.LUMEN_VINE.get().defaultBlockState(), 2);
                        }
                    } else if (random.nextInt(60) == 0) level.setBlock(p, Mars.AMBER_CRYSTAL.get().defaultBlockState(), 2);
                }
            }
        }
        int mx = x0 + 8, mz = z0 + 8, kind = kind(f, mx, mz);
        // деревья-грибы светящегося леса
        if (kind == 1) for (int n = 0; n < 2; n++) tree(level, random, x0 + 3 + random.nextInt(10), z0 + 3 + random.nextInt(10));
        if (random.nextInt(kind == 2 ? 5 : 3) == 0) settle(level, random, kind, mx, mz);
    }

    private static int bottom(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = 12; y < CRUST - 12; y++) if (!level.getBlockState(p.set(x, y, z)).isAir() && level.getFluidState(p).isEmpty() && level.getBlockState(p.above()).canBeReplaced() && level.getFluidState(p.above()).isEmpty()) return y + 1;
        return -1;
    }

    /** Гриб в несколько блоков высотой: светлая ножка, шляпка с огнями снизу. */
    private static void tree(WorldGenLevel level, RandomSource random, int x, int z) {
        int y = bottom(level, x, z), high = 6 + random.nextInt(8), r = 2 + random.nextInt(3);
        if (y < 0) return;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int h = 0; h < high + 3; h++) if (!level.getBlockState(p.set(x, y + h, z)).canBeReplaced()) return;
        BlockState stem = Mars.LANTERN_STEM.get().defaultBlockState(), cap = Mars.LANTERN_CAP.get().defaultBlockState(), light = Mars.AMBER_CRYSTAL.get().defaultBlockState();
        for (int h = 0; h < high; h++) level.setBlock(p.set(x, y + h, z), stem, 2);
        for (int i = -r; i <= r; i++) for (int k = -r; k <= r; k++) {
            double d = Math.hypot(i, k);
            if (d > r + 0.4) continue;
            int top = high + (d < r * 0.55 ? 1 : 0);
            if (level.getBlockState(p.set(x + i, y + top, z + k)).canBeReplaced()) level.setBlock(p, cap, 2);
            if (d > r - 0.7 && level.getBlockState(p.set(x + i, y + top - 1, z + k)).canBeReplaced()) level.setBlock(p, random.nextInt(5) == 0 ? light : cap, 2);
            else if (d < r - 0.7 && d > 0.5 && random.nextInt(4) == 0 && level.getBlockState(p.set(x + i, y + top - 1, z + k)).canBeReplaced()) level.setBlock(p, Mars.LUMEN_VINE.get().defaultBlockState(), 2);
        }
    }

    /** Первые жители. Дальше они появляются сами. */
    private static void settle(WorldGenLevel level, RandomSource random, int kind, int x, int z) {
        int y = kind == 2 ? 16 : bottom(level, x, z);
        if (y < 0) return;
        EntityType<? extends Mob> type;
        int n;
        if (kind == 2) {
            if (!level.getFluidState(new BlockPos(x, y, z)).is(FluidTags.WATER)) return;
            boolean whale = random.nextInt(7) == 0;
            type = whale ? Mars.LEVIATHAN.get() : Mars.GLIMFISH.get();
            n = whale ? 1 : 5;
        } else {
            int roll = random.nextInt(kind == 1 ? 7 : 6);
            type = roll == 5 ? Mars.TUBE_WORM.get() : roll < 2 ? Mars.LUMEN_JELLY_MOB.get() : roll < 3 ? Mars.SHELLBACK.get() : roll < 5 ? Mars.SKITTER.get() : Mars.STALKER.get();
            n = type == Mars.SKITTER.get() ? 5 : type == Mars.STALKER.get() ? 1 : type == Mars.TUBE_WORM.get() ? 4 : 2;
        }
        for (int i = 0; i < n; i++) {
            Mob mob = type.create(level.getLevel());
            if (mob == null) return;
            mob.moveTo(x + 0.5 + random.nextGaussian(), y + (type == Mars.LUMEN_JELLY_MOB.get() ? 4 : 0), z + 0.5 + random.nextGaussian(), random.nextFloat() * 360, 0);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
        }
    }

    /** Все жители подземелья появляются только под корой. */
    static boolean under(EntityType<?> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return reason == MobSpawnType.SPAWN_EGG || pos.getY() < CRUST - 4 && (level.getBlockState(pos.below()).is(Mars.GROUND) || level.getFluidState(pos).is(FluidTags.WATER));
    }

    /** Хищник держит свою охотничью землю: второго рядом не бывает. */
    static boolean lone(LevelAccessor level, BlockPos pos) {
        return level.getEntitiesOfClass(Stalker.class, new net.minecraft.world.phys.AABB(pos).inflate(44, 30, 44)).size() < 2;
    }

    // ------------------------------------------------------------------ растения

    private static final VoxelShape LOW = Block.box(2, 0, 2, 14, 13, 14), HANG = Block.box(4, 0, 4, 12, 16, 12);

    /** Растёт на светящемся мху и светится сам. */
    public static class Plant extends BushBlock {
        public Plant(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return LOW;
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return state.is(Mars.LUMEN_MOSS.get()) || state.is(Mars.CRYO_MOSS.get());
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(5) == 0) level.addParticle(Mars.MOTE.get(), pos.getX() + random.nextDouble(), pos.getY() + 0.6 + random.nextDouble() * 0.6, pos.getZ() + random.nextDouble(), 0, 0.006, 0);
        }
    }

    /** Нить висит, пока есть за что держаться. */
    public static class Vine extends BushBlock {
        public Vine(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return HANG;
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            BlockState above = level.getBlockState(pos.above());
            return above.is(this) || above.isFaceSturdy(level, pos.above(), Direction.DOWN) || above.is(Mars.LANTERN_CAP.get());
        }
    }

    public static class Weed extends SeagrassBlock {
        public Weed(Properties properties) {
            super(properties);
        }

        @Override
        public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
            return false;
        }
    }

    // ------------------------------------------------------------------ существа

    private static AttributeSupplier.Builder body(double health, double speed) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, speed);
    }

    /** Лампион: медуза, которая плавает в густом воздухе пещер. Тронешь - гаснет и уплывает вверх. */
    public static class Jelly extends PathfinderMob {
        private Vec3 way = Vec3.ZERO;

        public Jelly(EntityType<? extends Jelly> type, Level level) {
            super(type, level);
            setNoGravity(true);
        }

        public static AttributeSupplier.Builder attributes() {
            return body(12, 0.1).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
        }

        @Override
        protected void customServerAiStep() {
            if (tickCount % 60 == getId() % 60 || way == Vec3.ZERO) {
                double a = random.nextDouble() * Math.PI * 2;
                way = new Vec3(Math.cos(a) * 0.05, (random.nextDouble() - 0.5) * 0.05, Math.sin(a) * 0.05);
                // не прилипать к полу и потолку
                if (!level().getBlockState(blockPosition().below(2)).isAir()) way = new Vec3(way.x, 0.04, way.z);
                if (!level().getBlockState(blockPosition().above(3)).isAir()) way = new Vec3(way.x, -0.03, way.z);
            }
            // толчок купола раз в две секунды
            double push = Math.max(0, Math.sin(tickCount * 0.157 + getId()));
            setDeltaMovement(getDeltaMovement().multiply(0.93, 0.93, 0.93).add(way.scale(0.12 + 0.5 * push * push * (hurtTime > 0 ? 6 : 1))));
            if (way.horizontalDistance() > 0.01) setYRot(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(way.z, way.x) * 180 / Math.PI) - 90, 3));
        }

        @Override
        public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SLIME_SQUISH_SMALL;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SLIME_DEATH_SMALL;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.AMETHYST_BLOCK_CHIME;
        }

        @Override
        protected float getSoundVolume() {
            return 0.35f;
        }
    }

    /** Панцирник: тяжёлый и добрый. Щиплет мох, за янтарную луковицу отдаёт каплю смолы. */
    public static class Shellback extends PathfinderMob {
        private int resin;

        public Shellback(EntityType<? extends Shellback> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder attributes() {
            return body(44, 0.15).add(Attributes.ARMOR, 12).add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new PanicGoal(this, 1.6));
            goalSelector.addGoal(2, new TemptGoal(this, 1.2, Ingredient.of(Mars.AMBER_BULB.get()), false));
            goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1));
            goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6));
            goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (resin > 0 && !level().isClientSide) resin--;
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(Mars.AMBER_BULB.get().asItem())) return super.mobInteract(player, hand);
            if (!level().isClientSide) {
                if (resin > 0) player.displayClientMessage(net.minecraft.network.chat.Component.translatable("pocketsun.shellback.wait"), true);
                else {
                    resin = 4800;
                    stack.consume(1, player);
                    heal(12);
                    spawnAtLocation(new ItemStack(Mars.AMBER_RESIN.get(), 1 + random.nextInt(2)));
                    playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1, 0.7f);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        @Override
        public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putInt("resin", resin);
        }

        @Override
        public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            resin = tag.getInt("resin");
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.TURTLE_AMBIENT_LAND;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.TURTLE_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.TURTLE_DEATH;
        }
    }

    /** Искроножка: мелочь, которая бегает стайками и разбегается от всего большого. */
    public static class Skitter extends PathfinderMob {
        public Skitter(EntityType<? extends Skitter> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder attributes() {
            return body(6, 0.32);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new PanicGoal(this, 1.5));
            goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7, 1, 1.4, p -> !p.isShiftKeyDown() && !p.isSpectator()));
            goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Stalker.class, 9, 1, 1.4));
            goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1));
            goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.SILVERFISH_AMBIENT;
        }

        @Override
        protected float getSoundVolume() {
            return 0.3f;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SILVERFISH_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SILVERFISH_DEATH;
        }
    }

    /** Кромкорог: единственный хищник пещер. Охотится на искроножек и на гостей. */
    public static class Stalker extends Monster {
        public Stalker(EntityType<? extends Stalker> type, Level level) {
            super(type, level);
            xpReward = 12;
        }

        public static AttributeSupplier.Builder attributes() {
            return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 46).add(Attributes.MOVEMENT_SPEED, 0.30).add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.FOLLOW_RANGE, 22).add(Attributes.ARMOR, 4).add(Attributes.STEP_HEIGHT, 1.1);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
            targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Skitter.class, 40, true, false, null));
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.HOGLIN_AMBIENT;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.HOGLIN_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.HOGLIN_DEATH;
        }

        @Override
        public float getVoicePitch() {
            return 0.6f + random.nextFloat() * 0.1f;
        }
    }

    /** Мерцохвост: рыбка подземного моря. */
    public static class Glimfish extends AbstractSchoolingFish {
        public Glimfish(EntityType<? extends Glimfish> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder attributes() {
            return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 4);
        }

        @Override
        public ItemStack getBucketItemStack() {
            return new ItemStack(Items.WATER_BUCKET);
        }

        @Override
        protected SoundEvent getFlopSound() {
            return SoundEvents.TROPICAL_FISH_FLOP;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.TROPICAL_FISH_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.TROPICAL_FISH_DEATH;
        }
    }

    private static final SoundEvent SONG = SoundEvent.createVariableRangeEvent(Mars.id("leviathan_song"));

    /** Трубочник: живёт на одном месте и прячется в трубку, как только кто-то подходит. */
    public static class Tube extends PathfinderMob {
        /** 0 - весь снаружи, 1 - спрятался; только для рисунка. */
        public float hide, hideOld;

        public Tube(EntityType<? extends Tube> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder attributes() {
            return body(10, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1);
        }

        @Override
        public void aiStep() {
            super.aiStep();
            hideOld = hide;
            boolean scared = hurtTime > 0 || level().getNearestPlayer(this, isBaby() ? 2 : 4.5) != null;
            hide = Mth.clamp(hide + (scared ? 0.2f : -0.025f), 0, 1);
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        protected void doPush(net.minecraft.world.entity.Entity other) {
        }

        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return source.is(DamageTypeTags.IS_DROWNING) || super.isInvulnerableTo(source);
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.SHULKER_HURT_CLOSED;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.SHULKER_DEATH;
        }
    }

    /** Левиафан: огромный и мирный, как кит. Поёт, когда всплывает. */
    public static class Leviathan extends WaterAnimal {
        public Leviathan(EntityType<? extends Leviathan> type, Level level) {
            super(type, level);
            moveControl = new SmoothSwimmingMoveControl(this, 45, 4, 0.02f, 0.1f, true);
            lookControl = new SmoothSwimmingLookControl(this, 6);
        }

        public static AttributeSupplier.Builder attributes() {
            return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 160).add(Attributes.MOVEMENT_SPEED, 0.7).add(Attributes.KNOCKBACK_RESISTANCE, 1);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(1, new RandomSwimmingGoal(this, 1, 10));
            goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        }

        @Override
        protected PathNavigation createNavigation(Level level) {
            return new WaterBoundPathNavigation(this, level);
        }

        @Override
        public void travel(Vec3 to) {
            if (isEffectiveAi() && isInWater()) {
                moveRelative(0.012f, to);
                move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
                setDeltaMovement(getDeltaMovement().scale(0.92));
            } else super.travel(to);
        }

        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return source.is(DamageTypeTags.IS_DROWNING) || super.isInvulnerableTo(source);
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SONG;
        }

        @Override
        public int getAmbientSoundInterval() {
            return 500;
        }

        @Override
        protected float getSoundVolume() {
            return 3;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.DOLPHIN_HURT;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return false;
        }
    }

    private TitanLife() {
    }
}
