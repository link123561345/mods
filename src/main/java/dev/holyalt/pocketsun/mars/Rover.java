package dev.holyalt.pocketsun.mars;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** Марсоход. Собранный на столе работает сам, найденный в песках хранит записи с Земли. */
public class Rover extends PathfinderMob {
    public enum Kind {
        /** Искатель: быстрый, чаще всех находит артефакты. */
        SPARK("rover_spark", 1.0f, 1.1f, 0.24, 4, 14, 0.42f, 2),
        /** Солнечный разведчик: заряжается быстрее всех, ищет и руду, и артефакты. */
        TWIN("rover_twin", 1.5f, 1.6f, 0.17, 6, 26, 0.24f, 6),
        /** Бурильщик: достаёт руду с большой глубины. */
        ATLAS("rover_atlas", 1.6f, 1.7f, 0.14, 8, 56, 0.08f, 2),
        /** Вездеход: возит игрока и снабжает его воздухом. */
        NOMAD("rover_nomad", 2.1f, 2.35f, 0.36, 0, 0, 0, 3),
        /** Жаростойкая «Саламандра»: закрытая кабина на двоих, не боится Венеры и ходит по лаве. */
        SALAMANDER("rover_salamander", 2.3f, 2.4f, 0.31, 0, 0, 0, 2),
        /** Подлодка «Наутилус»: двое в сухой рубке, ходит по метану и в подлёдных океанах, сама собирает конкреции. */
        NAUTILUS("rover_nautilus", 2.0f, 2.2f, 0.08, 0, 0, 0, 2);

        public final String id;
        public final float width, height, luck;
        public final double speed;
        public final int reach, depth, solar;

        Kind(String id, float width, float height, double speed, int reach, int depth, float luck, int solar) {
            this.id = id;
            this.width = width;
            this.height = height;
            this.speed = speed;
            this.reach = reach;
            this.depth = depth;
            this.luck = luck;
            this.solar = solar;
        }

        /** На этих машинах ездят, остальные работают сами. */
        public boolean rides() {
            return this == NOMAD || this == SALAMANDER || this == NAUTILUS;
        }

        private static Rocket.Need n(java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> item, int count) {
            return Rocket.need(item, count);
        }

        /** Детали для сборки на столе. */
        public List<Rocket.Need> parts() {
            return switch (this) {
                case SPARK -> List.of(n(Mars.ROVER_CHASSIS, 1), n(Mars.ROVER_WHEEL, 6), n(Mars.ROVER_BATTERY, 1), n(Mars.ROVER_CORE, 1), n(Mars.CAMERA_MAST, 1), n(Mars.COPPER_PLATE, 12));
                case TWIN -> List.of(n(Mars.ROVER_CHASSIS, 1), n(Mars.ROVER_WHEEL, 6), n(Mars.ROVER_BATTERY, 2), n(Mars.ROVER_CORE, 1), n(Mars.CAMERA_MAST, 1), n(Mars.SOLAR_WING, 2), n(Mars.TITANIUM_PLATE, 12));
                case ATLAS -> List.of(n(Mars.ROVER_CHASSIS, 2), n(Mars.ROVER_WHEEL, 6), n(Mars.ROVER_BATTERY, 2), n(Mars.ROVER_CORE, 1), n(Mars.CAMERA_MAST, 1), n(Mars.DRILL_HEAD, 2), n(Mars.FUEL_CELL, 4), n(Mars.TITANIUM_PLATE, 24));
                case NOMAD -> List.of(n(Mars.ROVER_CHASSIS, 2), n(Mars.ROVER_WHEEL, 6), n(Mars.ROVER_BATTERY, 3), n(Mars.ROVER_CORE, 1), n(Mars.SOLAR_WING, 1), n(Mars.CANISTER, 8), n(() -> Items.LEATHER, 4), n(Mars.TITANIUM_PLATE, 20));
                case SALAMANDER -> List.of(n(Mars.ROVER_CHASSIS, 2), n(Mars.ROVER_WHEEL, 6), n(Mars.ROVER_BATTERY, 4), n(Mars.ROVER_CORE, 1), n(Mars.HEAT_TILES, 16), n(Mars.TUNGSTEN_PLATE, 24), n(Mars.REFRACTORY, 4), n(Mars.COOLANT, 4));
                case NAUTILUS -> List.of(n(Mars.ROVER_CHASSIS, 1), n(Mars.ROVER_BATTERY, 4), n(Mars.ROVER_CORE, 1), n(Mars.CAMERA_MAST, 1), n(Mars.GALILEAN_PLATE, 16), n(Mars.HULL_GLASS, 12), n(Mars.MAGNET_COIL, 2), n(Mars.CANISTER, 8));
            };
        }
    }

    public static final int FULL = 24000;
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final EntityDataAccessor<Boolean> WORKING = SynchedEntityData.defineId(Rover.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DERELICT = SynchedEntityData.defineId(Rover.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ENERGY = SynchedEntityData.defineId(Rover.class, EntityDataSerializers.INT);

    public final Kind kind;
    private boolean looted;
    private int pause = 100;
    private int charge, stall;
    private Vec3 spot = Vec3.ZERO;
    private final SimpleContainer cargo = new SimpleContainer(27) {
        @Override
        public boolean stillValid(Player player) {
            return Rover.this.isAlive() && player.distanceToSqr(Rover.this) < 64;
        }
    };

    public Rover(EntityType<? extends Rover> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        setPersistenceRequired();
        goalSelector.addGoal(1, new RandomStrollGoal(this, 1, 60, false) {
            @Override
            public boolean canUse() {
                return working() && energy() > 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return working() && super.canContinueToUse();
            }
        });
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(kind.speed);
        if (kind == Kind.SALAMANDER) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(120);
            setHealth(120);
            // по лаве едет как по дороге
            setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.LAVA, 0);
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ARMOR, 10).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.SAFE_FALL_DISTANCE, 12);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WORKING, false);
        builder.define(DERELICT, false);
        builder.define(ENERGY, FULL / 2);
    }

    public boolean working() {
        return entityData.get(WORKING);
    }

    public boolean derelict() {
        return entityData.get(DERELICT);
    }

    public int energy() {
        return entityData.get(ENERGY);
    }

    private void energy(int value) {
        entityData.set(ENERGY, Math.max(0, Math.min(FULL, value)));
    }

    /** Брошенный марсоход: не двигается и ждёт, пока его найдут. */
    public void abandon() {
        entityData.set(DERELICT, true);
        energy(0);
        setNoAi(true);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (kind == Kind.SALAMANDER) wade();
        if (kind == Kind.NAUTILUS) sail();
        if (level().isClientSide || derelict()) return;
        if (tickCount % 80 == 0 && kind != Kind.SALAMANDER && Venus.here(level()) && !Venus.shelter(level(), blockPosition().above())) melt();
        if (stall > 0) {
            stall--;
            setDeltaMovement(getDeltaMovement().multiply(0.3, 1, 0.3));
            if (stall % 15 == 0) Static.sparks((ServerLevel) level(), blockPosition().above());
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(stall > 0 ? 0 : kind.speed);
        }
        boolean ridden = getControllingPassenger() != null;
        if (tickCount % 20 == 0) {
            int gain = level().isDay() && level().canSeeSky(blockPosition().above(2)) ? kind.solar * 8 : 0;
            boolean stormy = level().dimension() == Mars.LEVEL && MarsData.get(getServer()).storm > 0;
            boolean moving = position().subtract(spot).horizontalDistanceSqr() > 0.5;
            spot = position();
            // стоящая машина почти не тратит заряд, езда опустошает батарею примерно за десять минут
            // в бурю корпус копит заряд; без заземления рядом электроника отключается на несколько секунд
            if (stormy && dev.holyalt.pocketsun.PocketSun.STATIC.get() && level().canSeeSky(blockPosition().above(2)) && Static.rod(level(), blockPosition(), Static.RADIUS) == null) {
                if (++charge >= 55 && random.nextInt(4) == 0) {
                    charge = 0;
                    stall = 90;
                    energy(energy() - 1500);
                    Static.sparks((ServerLevel) level(), blockPosition().above());
                    if (getFirstPassenger() instanceof Player rider) rider.displayClientMessage(net.minecraft.network.chat.Component.translatable("pocketsun.static.rover"), true);
                }
            } else charge = 0;
            // «Саламандру» греет лава под колёсами: термоэлементы в днище заряжают батарею
            if (kind == Kind.SALAMANDER && (isInLava() || level().getFluidState(blockPosition().below()).is(net.minecraft.tags.FluidTags.LAVA))) gain += 150;
            int cost = ridden ? moving ? 40 : 6 : working() ? 14 : 0;
            // кабину надо охлаждать
            if (kind == Kind.SALAMANDER && ridden && Venus.here(level())) cost += 8;
            energy(energy() + (stormy ? gain / 6 : gain) - cost);
        }
        if (!working() || kind.rides() || --pause > 0) return;
        pause = 90 + random.nextInt(110);
        if (energy() < 150) return;
        energy(energy() - 150);
        survey((ServerLevel) level());
    }

    /** Лодка в жидкости: вода, метан, что угодно. */
    private boolean afloat(double up) {
        return !level().getFluidState(BlockPos.containing(getX(), getY() + up, getZ())).isEmpty();
    }

    /** В рубке сухо и светло, а рука лодки сама подбирает конкреции со дна. */
    private void sail() {
        for (net.minecraft.world.entity.Entity rider : getPassengers()) {
            if (energy() > 0) rider.setAirSupply(rider.getMaxAirSupply());
            if (!level().isClientSide && tickCount % 40 == 0 && energy() > 0 && afloat(1.4) && rider instanceof Player player) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 320, 0, true, false, false));
        }
        if (level().isClientSide) {
            if (afloat(0.6) && getDeltaMovement().lengthSqr() > 0.004) {
                Vec3 tail = position().add(Vec3.directionFromRotation(0, getYRot()).scale(-1.9));
                for (int i = 0; i < 2; i++) level().addParticle(ParticleTypes.BUBBLE, tail.x + random.nextGaussian() * 0.2, getY() + 0.9 + random.nextGaussian() * 0.2, tail.z + random.nextGaussian() * 0.2, 0, 0.02, 0);
            }
            return;
        }
        if (tickCount % 12 != 0 || getControllingPassenger() == null || !afloat(0.6)) return;
        if (getFirstPassenger() instanceof ServerPlayer captain) MarsEvents.award(captain, "nautilus");
        for (BlockPos at : BlockPos.betweenClosed(blockPosition().offset(-3, -3, -3), blockPosition().offset(3, 1, 3))) {
            if (!level().getBlockState(at).is(Mars.NODULE_BED.get())) continue;
            level().setBlockAndUpdate(at, (level().dimension() == Space.TITAN ? Mars.TITAN_MUD.get() : level().dimension() == Space.ENCELADUS ? Mars.ENCELADUS_ROCK.get() : Mars.EUROPA_ROCK.get()).defaultBlockState());
            ((ServerLevel) level()).sendParticles(ParticleTypes.BUBBLE_POP, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.02);
            playSound(SoundEvents.ITEM_PICKUP, 0.7f, 0.7f);
            store(new ItemStack(Mars.NODULE.get(), 2 + random.nextInt(2)));
            return;
        }
    }

    /** Лодка плывёт туда, куда смотрит водитель. Без тяги висит на месте, у поверхности всплывает сама. */
    @Override
    public void travel(Vec3 to) {
        if (kind != Kind.NAUTILUS || !afloat(0.4)) {
            super.travel(to);
            return;
        }
        Vec3 push = Vec3.ZERO;
        if (getControllingPassenger() != null && to.z != 0) push = getControllingPassenger().getLookAngle().scale(to.z * 0.042);
        boolean top = !afloat(1.25);
        // из воды лодка не выпрыгивает
        if (top) push = new Vec3(push.x, Math.min(push.y, afloat(1.0) ? 0.004 : -0.02), push.z);
        else if (push == Vec3.ZERO && !afloat(2.6)) push = new Vec3(0, 0.006, 0);
        setDeltaMovement(getDeltaMovement().scale(0.90).add(push));
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        // берег не держит: на отмели лодка переваливает через уступ
        if (horizontalCollision && top && push.horizontalDistanceSqr() > 0) setDeltaMovement(getDeltaMovement().x, 0.10, getDeltaMovement().z);
        fallDistance = 0;
        calculateEntityAnimation(false);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return kind == Kind.NAUTILUS;
    }

    @Override
    public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) {
        return kind != Kind.NAUTILUS && super.canDrownInFluidType(type);
    }

    @Override
    public boolean dismountsUnderwater() {
        return kind != Kind.NAUTILUS && super.dismountsUnderwater();
    }

    @Override
    public boolean isPushedByFluid(net.neoforged.neoforge.fluids.FluidType type) {
        return kind != Kind.NAUTILUS && super.isPushedByFluid(type);
    }

    /** Держится на поверхности лавы, как лавомерка. */
    private void wade() {
        if (!isInLava()) return;
        var context = net.minecraft.world.phys.shapes.CollisionContext.of(this);
        if (context.isAbove(net.minecraft.world.level.block.LiquidBlock.STABLE_SHAPE, blockPosition(), true) && !level().getFluidState(blockPosition().above()).is(net.minecraft.tags.FluidTags.LAVA)) setOnGround(true);
        else setDeltaMovement(getDeltaMovement().scale(0.5).add(0, 0.06, 0));
    }

    @Override
    public boolean canStandOnFluid(net.minecraft.world.level.material.FluidState fluid) {
        return kind == Kind.SALAMANDER && fluid.is(net.minecraft.tags.FluidTags.LAVA);
    }

    /** Марсианская техника на Венере плавится: её электроника рассчитана на холод. */
    private void melt() {
        hurt(MarsDamage.of(level(), MarsDamage.VENUS, null), 3);
        energy(energy() - 240);
        ((ServerLevel) level()).sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + kind.height * 0.6, getZ(), 12, 0.5, 0.4, 0.5, 0.02);
        for (Player player : level().players()) if (player.distanceTo(this) < 24) player.displayClientMessage(Component.translatable("pocketsun.rover.melts", getDisplayName()), true);
    }

    /** Один замер: достаёт настоящую руду под собой и иногда поднимает артефакт. */
    private void survey(ServerLevel level) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(blockPosition().below())), getX(), getY() + 0.1, getZ(), 24, 0.4, 0.1, 0.4, 0.1);
        playSound(SoundEvents.GRINDSTONE_USE, 0.5f, 0.6f);
        if (random.nextFloat() < kind.luck * 0.35f) {
            LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Mars.id("gameplay/rover_finds")));
            for (ItemStack stack : table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.GIFT))) store(stack);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + kind.height, getZ(), 8, 0.4, 0.3, 0.4, 0);
            playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8f, 1.6f);
        }
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 500; i++) {
            at.set(getBlockX() + random.nextInt(kind.reach * 2 + 1) - kind.reach, getBlockY() - 1 - random.nextInt(kind.depth), getBlockZ() + random.nextInt(kind.reach * 2 + 1) - kind.reach);
            if (at.getY() <= level.getMinBuildHeight() || !level.isLoaded(at)) continue;
            BlockState ore = level.getBlockState(at);
            if (!ore.is(ORES)) continue;
            List<ItemStack> drops = Block.getDrops(ore, level, at, null, this, new ItemStack(Items.DIAMOND_PICKAXE));
            level.setBlockAndUpdate(at, Mars.COBBLE.get().defaultBlockState());
            drops.forEach(this::store);
            return;
        }
    }

    private void store(ItemStack stack) {
        ItemStack left = cargo.addItem(stack);
        if (left.isEmpty()) return;
        spawnAtLocation(left);
        entityData.set(WORKING, false);
        for (Player player : level().players()) if (player.distanceTo(this) < 64) player.displayClientMessage(Component.translatable("pocketsun.rover.full", getDisplayName()), true);
    }

    // ---------------------------------------------------------------- игрок
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level().isClientSide) return hand == InteractionHand.MAIN_HAND ? InteractionResult.SUCCESS : InteractionResult.PASS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (derelict()) {
            // новый модуль управления возвращает машину к жизни
            if (held.is(Mars.ROVER_CORE.get())) {
                held.consume(1, player);
                fill(player);
                entityData.set(DERELICT, false);
                setNoAi(false);
                energy(FULL / 3);
                playSound(SoundEvents.BEACON_ACTIVATE, 1, 1.4f);
                if (player instanceof ServerPlayer server) MarsEvents.award(server, "own_rover");
                say(player, "revived");
                return InteractionResult.CONSUME;
            }
            fill(player);
            open(player);
            return InteractionResult.CONSUME;
        }
        if (service(player, held)) return InteractionResult.CONSUME;
        if (kind.rides()) {
            if (player.isSecondaryUseActive()) open(player);
            else {
                player.startRiding(this);
                if (kind == Kind.SALAMANDER && player instanceof ServerPlayer driver && Venus.here(level())) MarsEvents.award(driver, "salamander");
            }
        } else if (player.isSecondaryUseActive()) {
            entityData.set(WORKING, !working());
            if (working()) restrictTo(blockPosition(), 40);
            else getNavigation().stop();
            playSound(SoundEvents.NOTE_BLOCK_BIT.value(), 1, working() ? 1.6f : 0.8f);
            say(player, working() ? "work" : "stop");
        } else open(player);
        return InteractionResult.CONSUME;
    }

    /** Заправка топливным элементом и починка железной пластиной. Работает и с места водителя. */
    public boolean service(Player player, ItemStack held) {
        if (derelict() || player.getCooldowns().isOnCooldown(held.getItem())) return false;
        if ((held.is(Mars.FUEL_CELL.get()) || held.is(Mars.METHANE_CELL.get())) && energy() < FULL - 1000) {
            player.getCooldowns().addCooldown(held.getItem(), 20);
            int fuel = held.is(Mars.FUEL_CELL.get()) ? 12000 : 8000;
            held.consume(1, player);
            energy(energy() + fuel);
            playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.8f, 1.4f);
            if (getFirstPassenger() != player) say(player, "energy");
            return true;
        }
        if (held.is(Mars.IRON_PLATE.get()) && getHealth() < getMaxHealth()) {
            player.getCooldowns().addCooldown(held.getItem(), 10);
            held.consume(1, player);
            heal(15);
            playSound(SoundEvents.IRON_GOLEM_REPAIR, 1, 1.2f);
            return true;
        }
        return false;
    }

    private void say(Player player, String key) {
        player.displayClientMessage(Component.translatable("pocketsun.rover." + key, energy() * 100 / FULL), true);
    }

    private void open(Player player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory, cargo), getDisplayName()));
    }

    /** Добыча брошенной машины появляется при первом осмотре. */
    private void fill(Player player) {
        if (looted) return;
        looted = true;
        ServerLevel level = (ServerLevel) level();
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/derelict_" + kind.id.substring(6))));
        table.fill(cargo, new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, position()).create(LootContextParamSets.CHEST), random.nextLong());
        playSound(SoundEvents.IRON_TRAPDOOR_OPEN, 1, 0.6f);
        for (int i = 0; i < 20; i++) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + kind.height * 0.7, getZ(), 1, 0.4, 0.3, 0.4, 0.05);
    }

    /** Удар крадучись складывает марсоход в предмет. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (derelict() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!level().isClientSide && source.getDirectEntity() instanceof Player player && player.isShiftKeyDown()) {
            ejectPassengers();
            Containers.dropContents(level(), this, cargo);
            ItemStack item = new ItemStack(Mars.ROVER_ITEMS.get(kind).get());
            if (!player.getInventory().add(item)) spawnAtLocation(item);
            playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1, 0.8f);
            discard();
            return true;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        Containers.dropContents(level(), this, cargo);
    }

    // ---------------------------------------------------------------- вождение
    @Override
    public LivingEntity getControllingPassenger() {
        return kind.rides() && energy() > 0 && getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected void tickRidden(Player player, Vec3 travel) {
        super.tickRidden(player, travel);
        float turn = net.minecraft.util.Mth.wrapDegrees(player.getYRot() - getYRot());
        setRot(getYRot() + net.minecraft.util.Mth.clamp(turn, -7, 7), 0);
        yRotO = yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travel) {
        float forward = player.zza;
        return new Vec3(0, 0, forward < 0 ? forward * 0.5f : forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    /** Бортовая система снабжает водителя воздухом, пока есть заряд. */
    public boolean givesAir() {
        return kind.rides() && energy() > 0;
    }

    /** В закрытой кабине «Саламандры» прохладно. */
    public boolean cools() {
        return kind == Kind.SALAMANDER && energy() > 0;
    }

    /** В «Саламандре» два места: водитель впереди, пассажир за ним. */
    @Override
    protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        return getPassengers().size() < (kind == Kind.SALAMANDER || kind == Kind.NAUTILUS ? 2 : 1);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(net.minecraft.world.entity.Entity passenger, net.minecraft.world.entity.EntityDimensions size, float scale) {
        if (kind == Kind.NAUTILUS) return new Vec3(getPassengers().size() < 2 ? 0 : getPassengers().indexOf(passenger) == 1 ? -0.28 : 0.28, 0.50, 0.80).yRot(-getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
        if (kind != Kind.SALAMANDER) return super.getPassengerAttachmentPoint(passenger, size, scale);
        return new Vec3(0, 1.0, getPassengers().indexOf(passenger) == 1 ? -0.31 : 0.44).yRot(-getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
    }

    // ---------------------------------------------------------------- прочее
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return !derelict();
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
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (random.nextInt(4) == 0) playSound(SoundEvents.PISTON_CONTRACT, 0.12f, 1.7f);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Mars.ROVER_ITEMS.get(kind).get());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("working", working());
        tag.putBoolean("derelict", derelict());
        tag.putBoolean("looted", looted);
        tag.putInt("energy", energy());
        tag.put("cargo", cargo.createTag(registryAccess()));
        if (hasRestriction()) tag.putLong("home", getRestrictCenter().asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(WORKING, tag.getBoolean("working"));
        entityData.set(DERELICT, tag.getBoolean("derelict"));
        looted = tag.getBoolean("looted");
        energy(tag.getInt("energy"));
        cargo.fromTag(tag.getList("cargo", Tag.TAG_COMPOUND), registryAccess());
        if (tag.contains("home")) restrictTo(BlockPos.of(tag.getLong("home")), 40);
    }

    /** Предмет, который разворачивается в марсоход. */
    public static class Packed extends Item {
        private final Kind kind;

        public Packed(Kind kind, Properties properties) {
            super(properties);
            this.kind = kind;
        }

        /** Лодку спускают прямо на воду. */
        @Override
        public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (kind != Kind.NAUTILUS) return super.use(world, player, hand);
            var hit = getPlayerPOVHitResult(world, player, net.minecraft.world.level.ClipContext.Fluid.ANY);
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || world.getFluidState(hit.getBlockPos()).isEmpty()) return net.minecraft.world.InteractionResultHolder.pass(stack);
            if (!(world instanceof ServerLevel level)) return net.minecraft.world.InteractionResultHolder.success(stack);
            Rover rover = Mars.ROVERS.get(kind).get().create(level);
            if (rover == null) return net.minecraft.world.InteractionResultHolder.fail(stack);
            rover.moveTo(hit.getLocation().x, hit.getLocation().y - 0.9, hit.getLocation().z, player.getYRot(), 0);
            rover.yBodyRot = rover.yHeadRot = rover.getYRot();
            if (!level.noCollision(rover)) return net.minecraft.world.InteractionResultHolder.fail(stack);
            level.addFreshEntity(rover);
            rover.playSound(SoundEvents.PLAYER_SPLASH, 1, 0.8f);
            stack.consume(1, player);
            if (player instanceof ServerPlayer server) MarsEvents.award(server, "own_rover");
            return net.minecraft.world.InteractionResultHolder.consume(stack);
        }

        @Override
        public net.minecraft.world.InteractionResult useOn(UseOnContext context) {
            if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            if (context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
            Rover rover = Mars.ROVERS.get(kind).get().create(level);
            if (rover == null) return InteractionResult.FAIL;
            rover.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, context.getRotation(), 0);
            rover.yBodyRot = rover.yHeadRot = rover.getYRot();
            if (!level.noCollision(rover)) return InteractionResult.FAIL;
            level.addFreshEntity(rover);
            rover.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1, 0.8f);
            context.getItemInHand().shrink(1);
            if (context.getPlayer() instanceof ServerPlayer player) MarsEvents.award(player, "own_rover");
            return InteractionResult.CONSUME;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun." + kind.id + ".tip").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable(kind == Kind.NAUTILUS ? "pocketsun.rover.controls.nautilus" : kind.rides() ? "pocketsun.rover.controls.nomad" : "pocketsun.rover.controls").withStyle(ChatFormatting.DARK_AQUA));
            if (kind.rides()) lines.add(Component.translatable("pocketsun.rover.controls.nomad2").withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
