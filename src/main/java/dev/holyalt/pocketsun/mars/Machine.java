package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Станки колонии: генераторы, компрессор, кислородный распределитель, топливный завод. */
public class Machine extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape PANEL = Block.box(0, 0, 0, 16, 6, 16), MAST = net.minecraft.world.phys.shapes.Shapes.or(Block.box(2, 0, 2, 14, 4, 14), Block.box(6, 4, 6, 10, 16, 10));

    public enum Kind {
        SOLAR(20000), COMBUSTION(20000), COMPRESSOR(12000), OXYGEN(12000), REFINERY(20000), BATTERY(400000), LAMP(8000), DRILL(40000), SABATIER(24000), PACKER(40000),
        /** Ветряк, термоэлемент, охладитель и сборщик кислоты появляются на Венере, но работают не только там. */
        WIND(20000), THERMO(20000), COOLER(24000), ACID(24000),
        /** Солнечная кузница: вместо заряда у неё жар в градусах. */
        FORGE(3500),
        /** Климат-модуль: греет или студит подземную комнату на Меркурии. */
        CLIMATE(40000),
        /** Газозаборник: качает атмосферу Юпитера в баллоны. */
        SCOOP(20000),
        /** Разделитель: водород, аммиак и гелий-3 из одного баллона. */
        SEPARATOR(20000),
        /** Алмазный пресс: водород под миллионами атмосфер становится металлом. */
        HPRESS(30000),
        CRYOSTAT(20000),
        /** Плазменная печь: сплавы спутников, вместо угля водород. */
        PLASMA(80000),
        /** Синтезатор топлива нового поколения. */
        SYNTH(80000),
        /** Термоядерный реактор на гелии-3. */
        FUSION(400000),
        LASER(120000),
        /** Телескоп: энергия и криожидкость уходят на наблюдения. */
        SCOPE(80000),
        /** Конденсатор: ловит капли жидкого гелия под палубой Сатурна. */
        CONDENSER(40000),
        /** Насос: стоит на метановом озере и наполняет баллоны. */
        PUMP(20000),
        /** Причал сборщика: дрон летает к кольцу A, B или C и привозит пыль. */
        RINGS(60000),
        /** Печь для керамики из пыли трёх колец. */
        SINTER(60000),
        /** Квантовый каскад: кроний, дейтериевый лёд и гелионовые стержни. */
        CASCADE(120000),
        /** Гейзерная станция: стоит на гейзере Энцелада или Тритона и ловит струю в баллоны. */
        GEYSER(30000),
        /** Ловец алмазов: купол, который собирает алмазный дождь Урана и Нептуна. */
        CATCHER(60000),
        /** Магнитный генератор: ток из наклонённых полей ледяных гигантов. */
        MAGNET(200000),
        /** Коллайдер: каэлий, нептуний, сверхионные стержни и антиматерия. */
        COLLIDER(600000),
        /** Аннигиляционный реактор: самый сильный источник тока во всей системе. */
        ANNIHILATOR(4000000),
        /** Криохранилище энергии: в сто раз больше обычного аккумулятора. */
        VAULT(40000000),
        /** Реликтовый бур: достаёт керны карликовых планет. У каждой свой нрав и свои условия. */
        RELIC(1200000),
        /** Волочильный станок, литограф и паяльная станция: провода, чипы и блоки управления. */
        WIRE(20000), LITHO(60000), SOLDER(60000),
        /** Орбитальная лаборатория: в невесомости кристаллы растут без изъянов. */
        ZEROG(400000),
        /** Силовой узел станции: ток с её крыльев. */
        NODE(4000000),
        /** Механическая кузня: рений и жаростойкий сплав другим путём. */
        MECH(60000),
        /** Синтезатор руд: из одной энергии делает руду предыдущего уровня. */
        ORES(400000);

        public final int capacity;

        Kind(int capacity) {
            this.capacity = capacity;
        }

        /** Меню передаёт числа до 32767, поэтому заряд аккумулятора идёт в крупных единицах. */
        public int unit() {
            return capacity > 30000000 ? 2000 : capacity > 2000000 ? 200 : this == BATTERY || capacity > 32000 ? 20 : 1;
        }

        public boolean generator() {
            return this == SOLAR || this == COMBUSTION || this == WIND || this == THERMO || this == FUSION || this == MAGNET || this == ANNIHILATOR || this == NODE;
        }

        /** Сколько ячеек запаса на входе. Если выхода нет, под вход уходит и вторая половина. */
        public int in() {
            return switch (this) {
                case COMBUSTION, OXYGEN, SCOPE -> 9;
                case FUSION, ANNIHILATOR -> 18;
                default -> plain() || out() == 9 && lone() ? 0 : 9;
            };
        }

        /** Сколько ячеек под готовое. */
        public int out() {
            return plain() || this == COMBUSTION || this == OXYGEN || this == SCOPE || this == FUSION || this == ANNIHILATOR ? 0 : 9;
        }

        /** Станки, которые ничего не берут, а только добывают. */
        private boolean lone() {
            return this == DRILL || this == CATCHER || this == RELIC || this == ORES;
        }

        /** Станки совсем без предметов. */
        private boolean plain() {
            return this == SOLAR || this == WIND || this == THERMO || this == MAGNET || this == NODE || this == LAMP || this == COOLER || this == CLIMATE || stores();
        }

        /** Копит чужой ток, сам ничего не делает. */
        public boolean stores() {
            return this == BATTERY || this == VAULT;
        }
    }

    public final Kind kind;
    /** Уровень солнечной панели или синтезатора руд, у остальных единица. */
    public final int grade;

    public Machine(Kind kind, Properties properties) {
        this(kind, 1, properties);
    }

    public Machine(Kind kind, int grade, Properties properties) {
        super(properties);
        this.kind = kind;
        this.grade = grade;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return kind == Kind.SOLAR ? PANEL : kind == Kind.WIND ? MAST : super.getShape(state, level, pos, context);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Mars.MACHINE_ENTITY.get(), Entity::tick);
    }

    /** Воду из реактора набирают ведром. */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (kind == Kind.SABATIER && level.getBlockEntity(pos) instanceof Entity entity && stack.is(Items.BUCKET)) {
            if (!level.isClientSide) {
                if (entity.tank.getFluidAmount() < 1000) player.displayClientMessage(Component.translatable("pocketsun.sabatier.dry", entity.tank.getFluidAmount()), true);
                else net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(player, hand, entity.tank);
            }
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        int level_ = Power.level(stack);
        if (level_ > 0 && level.getBlockEntity(pos) instanceof Entity entity) {
            if (level.isClientSide) return net.minecraft.world.ItemInteractionResult.SUCCESS;
            if (!Power.fits(kind) || entity.amp == level_) {
                player.displayClientMessage(Component.translatable(entity.amp == level_ ? "pocketsun.amp.same" : "pocketsun.amp.no"), true);
                return net.minecraft.world.ItemInteractionResult.CONSUME;
            }
            ItemStack old = entity.amplify(level_);
            stack.consume(1, player);
            if (!old.isEmpty()) player.getInventory().placeItemBackInInventory(old);
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.9f, 0.8f + level_ * 0.1f);
            ((ServerLevel) level).sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 24, 0.4, 0.4, 0.4, 0.15);
            player.displayClientMessage(Component.translatable("pocketsun.amp.done", Power.times(level_)), true);
            if (player instanceof ServerPlayer server) MarsEvents.award(server, "amplifier");
            return net.minecraft.world.ItemInteractionResult.CONSUME;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof Entity entity) {
            // крадучись и с пустой рукой усилитель вынимают
            if (player.isSecondaryUseActive() && player.getMainHandItem().isEmpty() && entity.amp > 0) {
                player.getInventory().placeItemBackInInventory(entity.amplify(0));
                level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.6f, 1.4f);
            } else server.openMenu(entity, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof Entity entity) {
            for (int i = 0; i < entity.items.getSlots(); i++) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), entity.items.getStackInSlot(i));
            ItemStack amp = entity.amplify(0);
            if (!amp.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), amp);
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Компаратор показывает заряд станка. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof Entity entity ? (int) Math.ceil(entity.energy.getEnergyStored() * 15.0 / kind.capacity) : 0;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        Direction front = state.getValue(FACING);
        double x = pos.getX() + 0.5 + front.getStepX() * 0.55, z = pos.getZ() + 0.5 + front.getStepZ() * 0.55;
        double side = random.nextDouble() * 0.5 - 0.25;
        x += front.getStepZ() * side;
        z += front.getStepX() * side;
        switch (kind) {
            case COMBUSTION -> {
                level.addParticle(ParticleTypes.FLAME, x, pos.getY() + 0.6, z, 0, 0, 0);
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 0, 0.04, 0);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8f, 0.8f, false);
            }
            case COMPRESSOR -> {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 0.4, z, front.getStepX() * 0.1, 0.05, front.getStepZ() * 0.1);
                if (random.nextInt(6) == 0) level.playLocalSound(pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.25f, 0.6f, false);
            }
            case OXYGEN -> level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + 0.55, z, front.getStepX() * 0.06, 0.01, front.getStepZ() * 0.06);
            case LAMP -> {
                if (random.nextInt(2) == 0) level.addParticle(Mars.MOTE.get(), pos.getX() + random.nextDouble() * 3 - 1, pos.getY() - 0.2 - random.nextDouble(), pos.getZ() + random.nextDouble() * 3 - 1, 0, 0, 0);
            }
            case DRILL -> {
                BlockState under = level.getBlockState(pos.below());
                for (int i = 0; i < 4; i++) level.addParticle(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, under), pos.getX() + 0.5 + random.nextGaussian() * 0.25, pos.getY() + 0.12, pos.getZ() + 0.5 + random.nextGaussian() * 0.25, random.nextGaussian() * 0.6, 1.2, random.nextGaussian() * 0.6);
                level.addParticle(Mars.DUST.get(), pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, random.nextGaussian() * 0.05, 0.02, random.nextGaussian() * 0.05);
                level.playLocalSound(pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.22f, 0.5f, false);
            }
            case SABATIER -> {
                level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0, 0.05, 0);
                level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, pos.getY() + 0.45 + random.nextDouble() * 0.2, z, 0, 0.004, 0);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.4f, 0.7f, false);
            }
            case PACKER -> level.addParticle(ParticleTypes.END_ROD, x, pos.getY() + 1.05, z, 0, 0.03, 0);
            case COOLER -> {
                for (int i = 0; i < 2; i++) level.addParticle(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5 + random.nextGaussian() * 2.2, pos.getY() + 0.4 + random.nextDouble() * 2.4, pos.getZ() + 0.5 + random.nextGaussian() * 2.2, 0, -0.02, 0);
                level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + 0.5, z, front.getStepX() * 0.07, -0.01, front.getStepZ() * 0.07);
                if (random.nextInt(7) == 0) level.playLocalSound(pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.35f, 1.6f, false);
            }
            case ACID -> {
                level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + random.nextGaussian() * 0.2, pos.getY() + 1.1, pos.getZ() + 0.5 + random.nextGaussian() * 0.2, 0, 0.02, 0);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.5f, 0.7f, false);
            }
            case THERMO -> level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + 1.02, pos.getZ() + random.nextDouble(), 0, 0.02, 0);
            case SCOOP -> {
                for (int i = 0; i < 2; i++) level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + random.nextGaussian() * 1.4, pos.getY() - 0.3 - random.nextDouble(), pos.getZ() + 0.5 + random.nextGaussian() * 1.4, 0, 0.09, 0);
                if (random.nextInt(9) == 0) level.playLocalSound(pos, SoundEvents.ELYTRA_FLYING, SoundSource.BLOCKS, 0.10f, 1.5f, false);
            }
            case SEPARATOR -> level.addParticle(random.nextBoolean() ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0, 0.05, 0);
            case HPRESS -> {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 0.5, z, 0, 0.06, 0);
                if (random.nextInt(5) == 0) level.playLocalSound(pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.35f, 0.4f, false);
            }
            case CRYOSTAT -> level.addParticle(ParticleTypes.SNOWFLAKE, x, pos.getY() + 0.6, z, front.getStepX() * 0.03, -0.02, front.getStepZ() * 0.03);
            case PLASMA, SYNTH -> {
                level.addParticle(kind == Kind.PLASMA ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD, x, pos.getY() + 0.45 + random.nextDouble() * 0.2, z, 0, 0.02, 0);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.6f, 1.5f, false);
            }
            case FUSION -> {
                for (int i = 0; i < 3; i++) {
                    double a = random.nextDouble() * Math.PI * 2;
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5 + Math.cos(a) * 0.75, pos.getY() + 0.5, pos.getZ() + 0.5 + Math.sin(a) * 0.75, -Math.sin(a) * 0.4, 0, Math.cos(a) * 0.4);
                }
                if (random.nextInt(10) == 0) level.playLocalSound(pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.8f, 0.6f, false);
            }
            case CONDENSER -> {
                for (int i = 0; i < 2; i++) level.addParticle(ParticleTypes.FALLING_WATER, pos.getX() + 0.5 + random.nextGaussian() * 0.5, pos.getY() + 1.4 + random.nextDouble(), pos.getZ() + 0.5 + random.nextGaussian() * 0.5, 0, 0, 0);
                level.addParticle(ParticleTypes.SNOWFLAKE, x, pos.getY() + 0.4, z, front.getStepX() * 0.03, -0.02, front.getStepZ() * 0.03);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, SoundSource.BLOCKS, 0.8f, 1.5f, false);
            }
            case PUMP -> {
                level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5 + random.nextGaussian() * 0.4, pos.getY() - 0.05, pos.getZ() + 0.5 + random.nextGaussian() * 0.4, 0, 0.02, 0);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.5f, 0.6f, false);
            }
            case RINGS -> {
                double a = random.nextDouble() * Math.PI * 2;
                level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5 + Math.cos(a) * 0.9, pos.getY() + 1.1, pos.getZ() + 0.5 + Math.sin(a) * 0.9, -Math.sin(a) * 0.05, 0.01, Math.cos(a) * 0.05);
            }
            case GEYSER -> {
                for (int i = 0; i < 2; i++) level.addParticle(random.nextBoolean() ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE, pos.getX() + 0.5 + random.nextGaussian() * 0.2, pos.getY() + 1.05, pos.getZ() + 0.5 + random.nextGaussian() * 0.2, 0, 0.10, 0);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.6f, 0.8f, false);
            }
            case CATCHER -> {
                level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5 + random.nextGaussian() * 0.6, pos.getY() + 3 + random.nextDouble() * 2, pos.getZ() + 0.5 + random.nextGaussian() * 0.6, 0, -0.16, 0);
                if (random.nextInt(9) == 0) level.playLocalSound(pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9f, 1.4f, false);
            }
            case MAGNET, COLLIDER, ANNIHILATOR, RELIC -> {
                double a = random.nextDouble() * Math.PI * 2, r = 0.75;
                level.addParticle(kind == Kind.ANNIHILATOR ? ParticleTypes.END_ROD : kind == Kind.COLLIDER ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5 + Math.cos(a) * r, pos.getY() + 0.6 + random.nextDouble() * 0.5, pos.getZ() + 0.5 + Math.sin(a) * r, -Math.sin(a) * 0.08, 0.01, Math.cos(a) * 0.08);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.8f, kind == Kind.MAGNET ? 0.6f : 1.8f, false);
            }
            case MECH -> {
                level.addParticle(ParticleTypes.LAVA, x, pos.getY() + 0.6, z, 0, 0, 0);
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0, 0.04, 0);
                if (random.nextInt(5) == 0) level.playLocalSound(pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.16f, 0.7f, false);
            }
            case WIRE, LITHO, SOLDER, ZEROG, NODE, ORES -> {
                if (random.nextInt(3) == 0) level.addParticle(kind == Kind.LITHO || kind == Kind.ZEROG ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 0.55 + random.nextDouble() * 0.2, z, 0, 0.02, 0);
                if (random.nextInt(14) == 0) level.playLocalSound(pos, kind == Kind.WIRE ? SoundEvents.GRINDSTONE_USE : SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.18f, 1.7f, false);
            }
            case SINTER, CASCADE -> {
                level.addParticle(kind == Kind.SINTER ? ParticleTypes.FLAME : ParticleTypes.REVERSE_PORTAL, x, pos.getY() + 0.45 + random.nextDouble() * 0.2, z, 0, 0.02, 0);
                if (random.nextInt(8) == 0) level.playLocalSound(pos, kind == Kind.SINTER ? SoundEvents.FIRE_AMBIENT : SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.6f, 1.6f, false);
            }
            case REFINERY -> level.addParticle(ParticleTypes.WITCH, x, pos.getY() + 0.5, z, 0, 0.05, 0);
            default -> {
            }
        }
    }

    public static class Cell extends EnergyStorage {
        public Cell(int capacity, int in, int out) {
            super(capacity, in, out);
        }

        public void set(int value) {
            energy = Math.max(0, Math.min(capacity, value));
        }
    }

    /** Что плавит солнечная кузница: два предмета, результат и нужный жар. */
    public record Melt(java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> a, java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> b, java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> out, int heat) {
    }

    /** На сколько блоков от кузницы ставят зеркала. */
    public static final int MIRRORS = 8;
    public static final java.util.List<Melt> MELTS = java.util.List.of(new Melt(Mars.CHROMIUM, Mars.GRAPHITE, Mars.SOLAR_STEEL, 1400), new Melt(Mars.HULL_GLASS, () -> Items.DIAMOND, Mars.DIAMOND_GLASS, 2000), new Melt(Mars.SOLAR_STEEL, Mars.RAW_CORE, Mars.STELLAR, 2800));

    /** Пластина для слитка или пустая стопка. */
    public static ItemStack pressed(ItemStack in) {
        if (in.is(Mars.INGOT.get())) return new ItemStack(Mars.TITANIUM_PLATE.get());
        if (in.is(Items.IRON_INGOT)) return new ItemStack(Mars.IRON_PLATE.get());
        if (in.is(Items.COPPER_INGOT)) return new ItemStack(Mars.COPPER_PLATE.get());
        if (in.is(Mars.PHOBOSITE.get())) return new ItemStack(Mars.PHOBOSITE_PLATE.get());
        if (in.is(Mars.TUNGSTEN.get())) return new ItemStack(Mars.TUNGSTEN_PLATE.get());
        if (in.is(Mars.REFRACTORY.get())) return new ItemStack(Mars.REFRACTORY_PLATE.get());
        if (in.is(Mars.SOLAR_STEEL.get())) return new ItemStack(Mars.SOLAR_PLATE.get());
        if (in.is(Mars.ABYSSAL.get())) return new ItemStack(Mars.ABYSSAL_PLATE.get());
        if (in.is(Mars.DAWNSTEEL.get())) return new ItemStack(Mars.DAWN_PLATE.get());
        if (in.is(Mars.SKYSTEEL.get())) return new ItemStack(Mars.SKYSTEEL_PLATE.get());
        if (in.is(Mars.RINGSTEEL.get())) return new ItemStack(Mars.RINGSTEEL_PLATE.get());
        if (in.is(Mars.GALILEAN.get())) return new ItemStack(Mars.GALILEAN_PLATE.get());
        return ItemStack.EMPTY;
    }

    static int ice(ItemStack stack) {
        if (stack.is(Mars.ICE.get().asItem()) || stack.is(Items.ICE) || stack.is(Mars.ANCIENT_ICE.get().asItem())) return 3600;
        if (stack.is(Items.PACKED_ICE)) return 32400;
        if (stack.is(Items.SNOW_BLOCK)) return 1200;
        // из серной кислоты выделяют воду, а из воды кислород: единственный местный воздух на Венере
        if (stack.is(Mars.ACID_FLASK.get())) return 3600;
        return 0;
    }

    public static class Entity extends BlockEntity implements MenuProvider {
        public static final int DATA = 7;
        public final Kind kind;
        public final Cell energy;
        /** С пятой ячейки начинается запас: сначала вход, за ним готовое. */
        public static final int STORE = 5, SLOTS = STORE + 18;
        /** 0 и 1 - вход, 2 - выход. 3 и 4: третий вход или ещё два выхода у газовых станков. */
        public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
            /** В старых мирах у станка было пять ячеек: размер берём свой, а вещи остаются на местах. */
            @Override
            public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
                CompoundTag wide = tag.copy();
                wide.putInt("Size", SLOTS);
                super.deserializeNBT(registries, wide);
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return accepts(slot, stack);
            }
        };
        /** Для воронок и труб: кладут на вход, забирают только готовое. */
        public final net.neoforged.neoforge.items.IItemHandler outside = new net.neoforged.neoforge.items.IItemHandler() {
            @Override
            public int getSlots() {
                return items.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return items.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return items.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return slot < items.getSlots() && (slot >= STORE ? slot >= STORE + kind.in() : slot == 2 || !accepts(slot, items.getStackInSlot(slot))) ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return items.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return accepts(slot, stack);
            }
        };
        int progress;
        int total;
        private int rate;
        private int wait;
        private int cells;
        private boolean sealed;

        final ContainerData data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> energy.getEnergyStored() / kind.unit();
                    case 1 -> kind == Kind.OXYGEN ? Math.min(32000, progress / 20) : kind == Kind.THERMO ? sides[0] : progress;
                    case 2 -> kind == Kind.THERMO ? sides[1] : total;
                    case 3 -> rate;
                    case 4 -> kind == Kind.SABATIER ? tank.getFluidAmount() : cells;
                    case 6 -> amp;
                    default -> kind.ordinal() >= Kind.GEYSER.ordinal() || kind == Kind.FORGE || kind == Kind.CLIMATE || kind == Kind.SCOOP || kind == Kind.LASER || kind == Kind.SCOPE || kind == Kind.CONDENSER || kind == Kind.PUMP || kind == Kind.RINGS ? need : kind == Kind.SABATIER || kind == Kind.ACID ? intake ? 1 : 0 : sealed ? 1 : 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return DATA;
            }
        };

        public Entity(BlockPos pos, BlockState state) {
            super(Mars.MACHINE_ENTITY.get(), pos, state);
            kind = state.getBlock() instanceof Machine machine ? machine.kind : Kind.OXYGEN;
            energy = new Cell(kind.capacity, kind.generator() ? 0 : kind == Kind.VAULT ? 200000 : kind == Kind.BATTERY ? 4000 : Math.max(1200, kind.capacity / 8), kind == Kind.VAULT || kind == Kind.ANNIHILATOR ? 200000 : kind == Kind.FUSION || kind == Kind.MAGNET ? 20000 : kind.generator() || kind == Kind.BATTERY ? 4000 : 0);
        }

        /** Сколько энергии станок даёт или берёт за тик. */
        public int rate() {
            return rate * times();
        }

        /** Уровень вставленного усилителя, 0 - пусто. */
        private int amp;

        public int times() {
            return Power.times(amp);
        }

        /** Вставляет усилитель и возвращает прежний. Хуже, чем уже стоит, не ставится. */
        ItemStack amplify(int level) {
            ItemStack old = amp == 0 ? ItemStack.EMPTY : new ItemStack(Mars.AMPLIFIERS.get(amp - 1).get());
            amp = level;
            setChanged();
            return old;
        }

        /** На сколько секунд хватит льда вместе с тем, что ещё лежит в станке. */
        int airLeft() {
            return kind == Kind.OXYGEN ? (progress + ice(items.getStackInSlot(0)) * items.getStackInSlot(0).getCount()) / 20 : 0;
        }

        public boolean accepts(int slot, ItemStack stack) {
            // в запас кладут всё, что станок возьмёт хотя бы в одну рабочую ячейку
            if (slot >= STORE) return slot < STORE + kind.in() && (accepts(0, stack) || accepts(1, stack) || accepts(3, stack));
            return switch (kind) {
                case COMBUSTION -> slot == 0 && stack.getBurnTime(null) > 0;
                case COMPRESSOR -> slot == 0 && !pressed(stack).isEmpty();
                case OXYGEN -> slot == 0 && ice(stack) > 0;
                case REFINERY -> slot == 0 && stack.is(Mars.HELIUM_CRYSTAL.get()) || slot == 1 && stack.is(Mars.SULFUR_DUST.get());
                case SABATIER -> slot == 0 && ice(stack) > 0 && !stack.is(Mars.ACID_FLASK.get()) || slot == 1 && stack.is(Mars.NICKEL.get());
                case PACKER -> slot == 0 && (stack.is(Mars.DEIMOS_CRYSTAL.get()) || stack.is(Mars.VENUS_CRYSTAL.get()) || stack.is(Mars.MAGNESIUM.get())) || slot == 1 && stack.is(Mars.EMPTY_ROD.get());
                case ACID -> slot == 0 && stack.is(Items.GLASS_BOTTLE);
                case FORGE -> slot < 2 && MELTS.stream().anyMatch(m -> stack.is((slot == 0 ? m.a : m.b).get().asItem()));
                case SCOOP -> slot == 0 && stack.is(Mars.CYLINDER.get());
                case SEPARATOR -> slot == 0 && (stack.is(Mars.JOVIAN_GAS.get()) || stack.is(Mars.SATURN_GAS.get()) || stack.is(Mars.URANUS_GAS.get()) || stack.is(Mars.NEPTUNE_GAS.get()));
                case CONDENSER, PUMP, GEYSER -> slot == 0 && stack.is(Mars.CYLINDER.get());
                case RINGS -> slot == 0 && stack.is(Mars.HYDROGEN.get());
                case HPRESS -> slot == 0 && stack.is(Mars.HYDROGEN.get()) || slot == 1 && stack.is(Items.DIAMOND);
                case CRYOSTAT, PLASMA, SYNTH, SINTER, CASCADE, COLLIDER, WIRE, LITHO, SOLDER, ZEROG, MECH -> Jovian.uses(kind, slot, stack);
                case FUSION -> slot == 0 && stack.is(Mars.HELIUM3.get()) || slot == 1 && (stack.is(Mars.HYDROGEN.get()) || stack.is(Mars.DEUTERIUM.get()));
                case LASER, SCOPE -> slot == 0 && stack.is(Mars.CRYOFLUID.get());
                case ANNIHILATOR -> slot == 0 && stack.is(Mars.ANTIMATTER.get()) || slot == 1 && stack.is(Mars.HYDROGEN.get());
                case SOLAR, BATTERY, LAMP, DRILL, WIND, THERMO, COOLER, CLIMATE, CATCHER, MAGNET, VAULT, RELIC, NODE, ORES -> false;
            };
        }

        /** Сколько тиков станок закорочен разрядом. */
        private int jam;

        void jam(int ticks) {
            jam = Math.max(jam, ticks);
        }

        /** Подаёт из запаса в рабочие ячейки, а готовое убирает в запас, чтобы станок не вставал. */
        private void stock(ServerLevel level, BlockPos pos) {
            int in = STORE + kind.in(), end = in + kind.out();
            for (int i = STORE; i < in; i++) {
                ItemStack spare = items.getStackInSlot(i);
                if (spare.isEmpty()) continue;
                for (int slot : INPUTS) {
                    if (!accepts(slot, spare)) continue;
                    ItemStack left = items.insertItem(slot, spare.copy(), false);
                    if (left.getCount() == spare.getCount()) continue;
                    items.setStackInSlot(i, left);
                    break;
                }
            }
            if (end == in) return;
            for (int slot = 2; slot < STORE; slot++) {
                ItemStack made = items.getStackInSlot(slot);
                if (made.isEmpty() || slot > 2 && kind != Kind.SEPARATOR) continue;
                for (int i = in; i < end && !made.isEmpty(); i++) made = pour(i, made);
                if (made.getCount() != items.getStackInSlot(slot).getCount()) items.setStackInSlot(slot, made);
            }
            // добывающие станки сами кладут добычу в соседний сундук
            if (level.getGameTime() % 10 != 0 || !kind.lone() && kind != Kind.LASER) return;
            for (Direction side : Direction.values()) {
                if (level.getBlockEntity(pos.relative(side)) instanceof Entity) continue;
                var chest = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(side), side.getOpposite());
                if (chest == null) continue;
                for (int i = in; i < end; i++) {
                    ItemStack made = items.getStackInSlot(i);
                    if (made.isEmpty()) continue;
                    ItemStack left = net.neoforged.neoforge.items.ItemHandlerHelper.insertItem(chest, made.copy(), false);
                    if (left.getCount() != made.getCount()) items.setStackInSlot(i, left);
                }
            }
        }

        private static final int[] INPUTS = {0, 1, 3};

        /** Доливает стопку в ячейку в обход проверки входа. Возвращает остаток. */
        private ItemStack pour(int slot, ItemStack stack) {
            ItemStack there = items.getStackInSlot(slot);
            if (!there.isEmpty() && !ItemStack.isSameItemSameComponents(there, stack)) return stack;
            int move = Math.min(stack.getCount(), stack.getMaxStackSize() - there.getCount());
            if (move <= 0) return stack;
            items.setStackInSlot(slot, stack.copyWithCount(there.getCount() + move));
            return stack.copyWithCount(stack.getCount() - move);
        }

        static void tick(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level.getGameTime() % 2 == 0 && entity.kind.in() + entity.kind.out() > 0) entity.stock((ServerLevel) level, pos);
            if (!entity.kind.stores() && (level.getGameTime() + pos.asLong()) % 40 == 0 && Static.strikes((ServerLevel) level, pos)) {
                entity.jam(500);
                entity.energy.set(entity.energy.getEnergyStored() * 3 / 5);
                Static.sparks((ServerLevel) level, pos);
                for (Player player : level.players()) if (player.blockPosition().closerThan(pos, 48)) player.displayClientMessage(Component.translatable("pocketsun.static.machine", state.getBlock().getName()), true);
            }
            // вспышка на Солнце закорачивает всё, что стоит под открытым небом, кроме панелей и кузницы
            if (!entity.kind.stores() && entity.kind != Kind.SOLAR && entity.kind != Kind.FORGE && (level.getGameTime() + pos.asLong()) % 40 == 0 && Mercury.here(level) && MarsData.get(level.getServer()).mercuryWeather == Mercury.FLARE && level.canSeeSky(pos.above())) entity.jam(100);
            if (entity.jam > 0) {
                entity.rate = 0;
                if (--entity.jam % 25 == 0) ((ServerLevel) level).sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 5, 0.35, 0.35, 0.35, 0.1);
                if (state.getValue(LIT)) level.setBlock(pos, state.setValue(LIT, false), 3);
                return;
            }
            int times = entity.times();
            boolean lit = entity.once((ServerLevel) level, pos);
            if (times > 1) {
                if (entity.kind.generator()) entity.energy.set(entity.energy.getEnergyStored() + entity.rate * (times - 1));
                // станок с усилителем за один тик делает несколько шагов и за каждый платит
                else for (int i = 1; i < times && lit; i++) lit = entity.once((ServerLevel) level, pos);
            }
            if (entity.kind.generator() || entity.kind.stores()) entity.share(level, pos);
            if (level.getGameTime() % 20 == 0) level.updateNeighbourForOutputSignal(pos, state.getBlock());
            if (state.getValue(LIT) != lit) level.setBlock(pos, state.setValue(LIT, lit), 3);
        }

        private boolean once(ServerLevel level, BlockPos pos) {
            Entity entity = this;
            return switch (kind) {
                case SOLAR -> entity.solar(level, pos);
                case COMBUSTION -> entity.combustion();
                case COMPRESSOR -> entity.press();
                case REFINERY -> entity.refine();
                case PACKER -> entity.pack();
                case OXYGEN -> entity.oxygen(level, pos);
                case BATTERY, VAULT -> entity.store();
                case SABATIER -> entity.react(level, pos);
                case LAMP -> entity.grow(level, pos);
                case DRILL -> entity.dig(level, pos);
                case WIND -> entity.turn(level, pos);
                case THERMO -> entity.heat(level, pos);
                case COOLER -> entity.chill(level, pos);
                case ACID -> entity.condense(level, pos);
                case FORGE -> entity.melt(level, pos);
                case CLIMATE -> entity.condition(level, pos);
                case SCOOP -> entity.scoop(level, pos);
                case SEPARATOR -> entity.separate();
                case HPRESS -> entity.squeeze();
                case CRYOSTAT, PLASMA, SYNTH, SINTER, CASCADE, COLLIDER, WIRE, LITHO, SOLDER, MECH -> entity.process();
                case ORES -> entity.synthesize();
                case ZEROG -> entity.weightless(level);
                case NODE -> entity.wings(level);
                case GEYSER -> entity.tap(level, pos);
                case CATCHER -> entity.gather(level, pos);
                case MAGNET -> entity.induce(level, pos);
                case ANNIHILATOR -> entity.annihilate();
                case RELIC -> entity.core(level, pos);
                case CONDENSER -> entity.drip(level, pos);
                case PUMP -> entity.draw(level, pos);
                case RINGS -> entity.reap(level, pos);
                case FUSION -> entity.fuse();
                case LASER -> entity.lase(level, pos);
                case SCOPE -> entity.watch(level, pos);
            };
        }

        /** Вода, которую даёт реакция. Её забирают ведром или трубой. */
        public final net.neoforged.neoforge.fluids.capability.templates.FluidTank tank = new net.neoforged.neoforge.fluids.capability.templates.FluidTank(8000) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }

            @Override
            public boolean isFluidValid(net.neoforged.neoforge.fluids.FluidStack stack) {
                return stack.is(net.minecraft.world.level.material.Fluids.WATER);
            }
        };
        private boolean intake;
        private int wear;

        /** Реакция Сабатье: CO2 + 4H2 = CH4 + 2H2O. Углекислый газ из атмосферы, водород из льда, катализатор - никель. */
        private boolean react(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0) {
                // воздухозаборнику нужен марсианский воздух: стена купола подходит, середина комнаты нет
                intake = false;
                if (level.dimension() == Mars.LEVEL) for (Direction side : Direction.values()) {
                    BlockPos next = pos.relative(side);
                    if (level.getBlockState(next).isAir() && !Oxygen.sealed(level, next)) intake = true;
                }
                // вода сама уходит в кислородный распределитель рядом
                for (Direction side : Direction.values()) if (tank.getFluidAmount() >= 250 && level.getBlockEntity(pos.relative(side)) instanceof Entity other && other.kind == Kind.OXYGEN && other.progress < 7200) {
                    tank.drain(250, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                    other.progress += 900;
                }
            }
            boolean ready = intake && !items.getStackInSlot(0).isEmpty() && (!items.getStackInSlot(1).isEmpty() || wear > 0) && tank.getSpace() >= 500;
            return work(ready ? new ItemStack(Mars.METHANE_CELL.get()) : ItemStack.EMPTY, 200, 90, () -> {
                items.extractItem(0, 1, false);
                // слитка никеля хватает на шестнадцать реакций
                if (wear <= 0) {
                    items.extractItem(1, 1, false);
                    wear = 16;
                }
                wear--;
                tank.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 500), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
            });
        }

        /** Горячая и холодная сторона термоэлемента. */
        private int[] sides = {0, 0};

        /** Ветряк: на Венере воздух густой и работает всегда, на Марсе нужна буря. */
        private boolean turn(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || total == 0) {
                total = 1;
                cells = 0;
                // соседние ветряки отбирают ветер друг у друга
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))) if (!p.equals(pos) && level.getBlockState(p).is(Mars.WIND_TURBINE.get())) cells++;
                BlockState up = level.getBlockState(pos.above());
                boolean open = level.canSeeSky(pos.above()) && up.getCollisionShape(level, pos.above()).isEmpty() && !Oxygen.sealed(level, pos.above());
                rate = open ? (int) Math.round(breeze(level, pos.getY()) * Math.max(0.35, 1 - 0.13 * cells)) : 0;
            }
            energy.set(energy.getEnergyStored() + rate);
            return rate > 0;
        }

        /** Сила ветра в мире на этой высоте. */
        static double breeze(ServerLevel level, int y) {
            MarsData data = MarsData.get(level.getServer());
            if (Venus.here(level)) return new double[]{15, 20, 36, 72, 24}[Math.max(0, Math.min(4, data.venusWeather - Venus.CALM))] * (1 + Math.max(-0.35, Math.min(0.9, (y - 68) / 65.0)));
            if (level.dimension() == Mars.LEVEL) return data.storm > 0 ? 34 : 3 + data.terra * 0.07;
            if (Jupiter.here(level)) return Jovian.breeze(level);
            if (Saturn.here(level)) return data.saturnLeft > 0 ? 130 : 60;
            if (IceGiant.here(level)) return IceGiant.breeze(level);
            if (Galilean.world(level) == MoonShape.TITAN) return y > TitanLife.CRUST ? 14 : 0;
            if (Space.harsh(level)) return 0;
            return level.isThundering() ? 26 : level.isRaining() ? 16 : 9;
        }

        /** Термоэлемент: ток рождается между горячей и холодной стороной. */
        private boolean heat(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 10 == 0 || total == 0) {
                total = 1;
                sides = Heat.pair(level, pos);
                rate = Heat.current(sides[0], sides[1]);
            }
            energy.set(energy.getEnergyStored() + rate);
            // в холодном мире лава рядом постепенно застывает
            if (rate > 8 && sides[0] >= 1200 && !Venus.here(level) && level.random.nextInt(7000) == 0) for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (!level.getFluidState(next).is(net.minecraft.tags.FluidTags.LAVA)) continue;
                level.setBlockAndUpdate(next, (level.dimension() == Mars.LEVEL ? Mars.ROPE.get() : net.minecraft.world.level.block.Blocks.OBSIDIAN).defaultBlockState());
                level.playSound(null, next, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 0.8f);
                break;
            }
            return rate > 0;
        }

        /** Охладитель: прохлада для людей, льда и жар-кристаллов, холодная сторона для термоэлементов. */
        private boolean chill(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 10 == 0) {
                cells = 0;
                for (Direction side : Direction.values()) if (level.getBlockEntity(pos.relative(side)) instanceof Entity other && other.kind == Kind.THERMO) cells++;
            }
            // каждый термоэлемент греет охладитель, и на это уходит энергия
            int cost = 12 + 14 * cells;
            rate = 0;
            if (energy.getEnergyStored() < cost) return false;
            energy.set(energy.getEnergyStored() - cost);
            rate = cost;
            Heat.cool(level, pos);
            if (level.getGameTime() % 60 == 0) Ember.chill(level, pos, Heat.REACH);
            return true;
        }

        /** Сборщик кислоты: сгущает облака Венеры в склянки, в кислотный дождь впятеро быстрее. */
        private boolean condense(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0) intake = Venus.here(level) && level.canSeeSky(pos.above()) && !Oxygen.sealed(level, pos.above());
            boolean ready = intake && !items.getStackInSlot(0).isEmpty(), lit = false;
            int speed = ready && MarsData.get(level.getServer()).venusWeather == Venus.ACID ? 5 : 1;
            for (int i = 0; i < speed; i++) lit = work(ready && !items.getStackInSlot(0).isEmpty() ? new ItemStack(Mars.ACID_FLASK.get()) : ItemStack.EMPTY, 360, speed == 1 ? 30 : 8, () -> items.extractItem(0, 1, false));
            return lit;
        }

        private int before;

        /** Приход или расход аккумулятора за тик. */
        private boolean store() {
            rate = energy.getEnergyStored() - before;
            before = energy.getEnergyStored();
            return before > 0;
        }

        /** Фитолампа: растения под ней растут в несколько раз быстрее. */
        private boolean grow(ServerLevel level, BlockPos pos) {
            rate = 0;
            if (energy.getEnergyStored() < 8) return false;
            energy.set(energy.getEnergyStored() - 8);
            rate = 8;
            if (level.getGameTime() % 10 == 0) for (int i = 0; i < 12; i++) {
                BlockPos at = pos.offset(level.random.nextInt(9) - 4, -level.random.nextInt(7), level.random.nextInt(9) - 4);
                BlockState state = level.getBlockState(at);
                if (!Base.plant(state) || !Oxygen.breathable(level, at)) continue;
                state.randomTick(level, at, level.random);
                if (!level.getBlockState(at).equals(state)) level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.getX() + 0.5, at.getY() + 0.4, at.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
            }
            return true;
        }

        /** Бур: стоит на грунте, добычу кладёт в соседний сундук. */
        private boolean dig(ServerLevel level, BlockPos pos) {
            total = 200;
            rate = 0;
            if (!level.getBlockState(pos.below()).is(Mars.GROUND)) {
                progress = 0;
                return false;
            }
            ItemStack out = items.getStackInSlot(2);
            for (Direction side : Direction.values()) {
                if (out.isEmpty()) break;
                var chest = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(side), side.getOpposite());
                if (chest != null && !(level.getBlockEntity(pos.relative(side)) instanceof Entity)) out = net.neoforged.neoforge.items.ItemHandlerHelper.insertItem(chest, out.copy(), false);
                items.setStackInSlot(2, out);
            }
            if (!out.isEmpty() || energy.getEnergyStored() < 60) return false;
            energy.set(energy.getEnergyStored() - 60);
            rate = 60;
            if (++progress >= total) {
                progress = 0;
                items.setStackInSlot(2, find(level.random));
            }
            return true;
        }

        private static ItemStack find(RandomSource random) {
            int roll = random.nextInt(1000);
            if (roll < 420) return new ItemStack(Mars.COBBLE.get(), 2);
            if (roll < 540) return new ItemStack(Items.RAW_IRON, 1 + random.nextInt(2));
            if (roll < 640) return new ItemStack(Items.RAW_COPPER, 1 + random.nextInt(3));
            if (roll < 730) return new ItemStack(Mars.ICE.get());
            if (roll < 800) return new ItemStack(Mars.RAW_TITANIUM.get());
            if (roll < 860) return new ItemStack(Items.COAL, 1 + random.nextInt(2));
            if (roll < 910) return new ItemStack(Items.REDSTONE, 1 + random.nextInt(3));
            if (roll < 928) return new ItemStack(Mars.SULFUR_DUST.get(), 2);
            if (roll < 940) return new ItemStack(Mars.RAW_NICKEL.get());
            if (roll < 965) return new ItemStack(Items.RAW_GOLD);
            if (roll < 985) return new ItemStack(Mars.HELIUM_CRYSTAL.get());
            return new ItemStack(roll < 995 ? Items.DIAMOND : Mars.DEPTH_CRYSTAL.get());
        }

        /** Ток панели в полдень по уровням. */
        private static final int[] SUN = {0, 24, 44, 72, 140, 260, 520, 1000, 1900, 3400};

        /** Помеха свету: чем выше уровень панели, тем лучше она собирает рассеянный и далёкий свет. */
        private static double shade(double times, int grade, int fits) {
            return 1 / Math.pow(times, grade >= fits + 2 ? 0.25 : grade >= fits ? 0.5 : 1);
        }

        private boolean solar(ServerLevel level, BlockPos pos) {
            rate = 0;
            int grade = getBlockState().getBlock() instanceof Machine panel ? panel.grade : 1;
            if (level.canSeeSky(pos.above())) {
                double light = SUN[grade];
                if (Mercury.here(level)) light *= Mercury.light(level, pos);
                else {
                    light *= Math.max(0, Math.min(1, Math.cos(level.getTimeOfDay(1) * Math.PI * 2) * 1.6));
                    if (level.dimension() == Mars.LEVEL && MarsData.get(level.getServer()).storm > 0) light *= shade(8, grade, 3);
                    // сквозь облака Венеры света почти нет
                    if (Venus.here(level)) light *= shade(4, grade, 3);
                    // дальше от Солнца света меньше
                    int far = Flight.system(Space.PLACES.indexOf(level.dimension())), moon = Galilean.world(level);
                    if (far > 0) light *= shade(moon == MoonShape.TITAN ? 24 : new int[]{1, 2, 4, 8, 16, 24, 32}[far], grade, far + 3);
                }
                rate = (int) Math.round(light);
            }
            energy.set(energy.getEnergyStored() + rate);
            return rate > 0;
        }

        /** Синтезатор руд: ничего, кроме тока. Что делать, выбирают кнопкой, цена растёт с уровнем. */
        private boolean synthesize() {
            int grade = getBlockState().getBlock() instanceof Machine synth ? synth.grade : 2;
            var ores = Jovian.ores(grade);
            ring = Math.min(ring, ores.size() - 1);
            cells = ring;
            need = grade;
            return work(new ItemStack(ores.get(ring).get(), 2), 200, Jovian.ORE_COST[grade], () -> { });
        }

        private boolean combustion() {
            rate = 0;
            if (progress <= 0 && energy.getEnergyStored() < kind.capacity) {
                ItemStack fuel = items.getStackInSlot(0);
                int burn = fuel.isEmpty() ? 0 : fuel.getBurnTime(null);
                if (burn > 0) {
                    total = progress = Math.min(30000, burn);
                    ItemStack left = fuel.getCraftingRemainingItem();
                    if (fuel.getCount() == 1 && !left.isEmpty()) items.setStackInSlot(0, left);
                    else items.extractItem(0, 1, false);
                }
            }
            if (progress <= 0) return false;
            progress--;
            rate = 30;
            energy.set(energy.getEnergyStored() + rate);
            return true;
        }

        private boolean work(ItemStack result, int time, int cost, Runnable consume) {
            total = time;
            boolean room = !result.isEmpty() && items.getStackInSlot(2).getCount() + result.getCount() <= result.getMaxStackSize() && (items.getStackInSlot(2).isEmpty() || ItemStack.isSameItemSameComponents(items.getStackInSlot(2), result));
            rate = room ? cost : 0;
            if (!room) {
                progress = 0;
                return false;
            }
            if (energy.getEnergyStored() < cost) return false;
            energy.set(energy.getEnergyStored() - cost);
            if (++progress >= time) {
                progress = 0;
                ItemStack out = items.getStackInSlot(2).isEmpty() ? result.copy() : items.getStackInSlot(2).copyWithCount(items.getStackInSlot(2).getCount() + result.getCount());
                items.setStackInSlot(2, out);
                consume.run();
            }
            return true;
        }

        /** Кузница: зеркала вокруг собирают свет в тигель. Жар зависит от их числа и высоты Солнца, энергия не нужна. */
        private boolean melt(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 40 == 0) {
                cells = 0;
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-MIRRORS, -3, -MIRRORS), pos.offset(MIRRORS, 5, MIRRORS))) if (level.getBlockState(p).is(Mars.HELIOSTAT.get()) && level.canSeeSky(p.above())) cells++;
            }
            double sun = Mercury.here(level) ? Mercury.light(level, pos) : level.dimension() == Mars.LEVEL && MarsData.get(level.getServer()).storm == 0 || Space.moon(level) ? Math.max(0, Math.cos(level.getTimeOfDay(1) * Math.PI * 2)) : 0;
            int heat = energy.getEnergyStored(), aim = (int) Math.min(kind.capacity, 20 + Math.min(16, cells) * 88 * sun);
            energy.set(heat < aim ? Math.min(aim, heat + 5) : Math.max(aim, heat - 3));
            Melt made = MELTS.stream().filter(m -> items.getStackInSlot(0).is(m.a.get().asItem()) && items.getStackInSlot(1).is(m.b.get().asItem())).findFirst().orElse(null);
            need = made == null ? 0 : made.heat;
            boolean lit = work(made != null && heat >= made.heat ? new ItemStack(made.out.get()) : ItemStack.EMPTY, 160, 0, () -> {
                items.extractItem(0, 1, false);
                items.extractItem(1, 1, false);
            });
            rate = heat;
            if (lit && level.getGameTime() % 30 == 0) level.playSound(null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.7f, 0.6f);
            return lit;
        }

        /** Климат-модуль работает только в жилом слое: у поверхности и у ядра разница слишком велика. */
        private boolean condition(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || need == 0) {
                boolean mercury = Mercury.here(level);
                cells = mercury ? Mercury.depth(level, pos) : -999;
                need = !mercury ? 4 : cells < Mercury.SHALLOW ? 2 : cells > Mercury.DEEP ? 3 : java.util.Arrays.stream(Direction.values()).anyMatch(side -> Oxygen.sealed(level, pos.relative(side))) ? 1 : 5;
            }
            rate = 0;
            if (need != 1 || energy.getEnergyStored() < 40) return false;
            energy.set(energy.getEnergyStored() - 40);
            rate = 40;
            Heat.comfort(level, pos);
            return true;
        }

        // ------------------------------------------------------------------ станки Юпитера

        /** Газозаборник: рядом должен быть открытый воздух Юпитера. В смерч качает втрое быстрее. need: 1 - работает, 2 - не Юпитер, 3 - нет воздуха рядом. */
        private boolean scoop(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || need == 0) {
                need = Jupiter.here(level) || Saturn.here(level) || IceGiant.here(level) ? 3 : 2;
                if (need == 3) for (Direction side : Direction.values()) if (level.getBlockState(pos.relative(side)).isAir() && !Oxygen.sealed(level, pos.relative(side))) need = 1;
            }
            boolean saturn = Saturn.here(level), storm = IceGiant.here(level) ? IceGiant.rough(level) : saturn ? MarsData.get(level.getServer()).saturnLeft > 0 : MarsData.get(level.getServer()).jupiterLeft > 0, lit = false;
            for (int i = 0; i < (storm ? 3 : 1); i++) lit = work(need == 1 && !items.getStackInSlot(0).isEmpty() ? new ItemStack((IceGiant.uranus(level) ? Mars.URANUS_GAS : IceGiant.neptune(level) ? Mars.NEPTUNE_GAS : saturn ? Mars.SATURN_GAS : Mars.JOVIAN_GAS).get()) : ItemStack.EMPTY, 80, 40, () -> items.extractItem(0, 1, false));
            return lit;
        }

        /** Из каждого баллона выходит водород, из каждого второго ещё аммиак, из каждого третьего гелий-3. */
        private boolean separate() {
            // у Сатурна вместо аммиака дейтерий, а гелия-3 больше
            boolean uranus = items.getStackInSlot(0).is(Mars.URANUS_GAS.get()), neptune = items.getStackInSlot(0).is(Mars.NEPTUNE_GAS.get());
            // газ ледяных гигантов богаче: дейтерий и гелий-3 выходят из каждого баллона
            ItemStack[] made = uranus || neptune ? new ItemStack[]{new ItemStack(Mars.HYDROGEN.get(), neptune ? 3 : 2), new ItemStack(Mars.DEUTERIUM.get(), neptune && wear % 2 == 0 ? 2 : 1), new ItemStack(Mars.HELIUM3.get(), neptune && wear % 2 == 1 ? 2 : 1)} : items.getStackInSlot(0).is(Mars.SATURN_GAS.get()) ? new ItemStack[]{new ItemStack(Mars.HYDROGEN.get(), 2), wear % 2 == 1 ? new ItemStack(Mars.DEUTERIUM.get()) : ItemStack.EMPTY, wear % 2 == 0 ? new ItemStack(Mars.HELIUM3.get()) : ItemStack.EMPTY} : new ItemStack[]{new ItemStack(Mars.HYDROGEN.get(), 2), wear % 2 == 1 ? new ItemStack(Mars.AMMONIA.get()) : ItemStack.EMPTY, wear % 3 == 2 ? new ItemStack(Mars.HELIUM3.get()) : ItemStack.EMPTY};
            boolean ready = !items.getStackInSlot(0).isEmpty();
            for (int i = 0; i < 3; i++) if (!made[i].isEmpty()) {
                ItemStack there = items.getStackInSlot(2 + i);
                ready &= there.isEmpty() || there.is(made[i].getItem()) && there.getCount() + made[i].getCount() <= there.getMaxStackSize();
            }
            return spend(ready, 80, 80, () -> {
                items.extractItem(0, 1, false);
                for (int i = 0; i < 3; i++) if (!made[i].isEmpty()) items.setStackInSlot(2 + i, made[i].copyWithCount(made[i].getCount() + items.getStackInSlot(2 + i).getCount()));
                wear = (wear + 1) % 6;
            });
        }

        /** Четыре баллона водорода сжимаются в каплю металла. Алмазных наковален хватает на восемь раз. */
        private boolean squeeze() {
            ItemStack there = items.getStackInSlot(2);
            boolean ready = items.getStackInSlot(0).getCount() >= 4 && (wear > 0 || !items.getStackInSlot(1).isEmpty()) && there.getCount() < 64;
            return spend(ready, 160, 120, () -> {
                items.extractItem(0, 4, false);
                if (wear <= 0) {
                    items.extractItem(1, 1, false);
                    wear = 8;
                }
                wear--;
                items.setStackInSlot(2, new ItemStack(Mars.METALLIC_HYDROGEN.get(), items.getStackInSlot(2).getCount() + 1));
            });
        }

        /** Лаборатория работает только на станции: need 1 - невесомость, 2 - тяжесть всё портит. */
        private boolean weightless(ServerLevel level) {
            need = Outpost.here(level) ? 1 : 2;
            if (need == 1) return process();
            rate = 0;
            progress = 0;
            return false;
        }

        private boolean wings(ServerLevel level) {
            rate = Outpost.here(level) ? Outpost.power(MarsData.get(level.getServer())) : 0;
            energy.set(energy.getEnergyStored() + rate);
            return rate > 0;
        }

        /** Станки с рецептами из общего списка. */
        private boolean process() {
            Jovian.Process made = Jovian.find(kind, items.getStackInSlot(0), items.getStackInSlot(1), items.getStackInSlot(3));
            ItemStack there = items.getStackInSlot(2);
            boolean ready = made != null && (there.isEmpty() || there.is(made.out().get().asItem()) && there.getCount() + made.count() <= there.getMaxStackSize());
            return spend(ready, made == null ? 200 : made.time(), made == null ? 0 : made.cost(), () -> {
                items.extractItem(0, made.na(), false);
                if (made.b() != null) items.extractItem(1, made.nb(), false);
                if (made.c() != null) items.extractItem(3, made.nc(), false);
                items.setStackInSlot(2, new ItemStack(made.out().get(), items.getStackInSlot(2).getCount() + made.count()));
            });
        }

        /** Один шаг работы: ток, полоса, в конце результат. */
        private boolean spend(boolean ready, int time, int cost, Runnable done) {
            total = time;
            rate = ready ? cost : 0;
            if (!ready) {
                progress = 0;
                return false;
            }
            if (energy.getEnergyStored() < cost) return false;
            energy.set(energy.getEnergyStored() - cost);
            if (++progress >= time) {
                progress = 0;
                done.run();
            }
            return true;
        }

        /** Реактор: баллон гелия-3 и баллон водорода горят две минуты. */
        private boolean fuse() {
            rate = 0;
            if (progress <= 0 && energy.getEnergyStored() < kind.capacity && !items.getStackInSlot(0).isEmpty() && !items.getStackInSlot(1).isEmpty()) {
                // дейтерий горит вдвое жарче водорода
                wear = items.getStackInSlot(1).is(Mars.DEUTERIUM.get()) ? 1 : 0;
                items.extractItem(0, 1, false);
                items.extractItem(1, 1, false);
                total = progress = 2400;
            }
            if (progress <= 0) return false;
            progress--;
            rate = wear == 1 ? 960 : 480;
            energy.set(energy.getEnergyStored() + rate);
            return true;
        }

        /** Лазерный бур: need 1 - работает, 2 - не Юпитер, 3 - нет линз, 4 - луч упирается, 5 - нет криожидкости. */
        private boolean lase(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || need == 0) {
                cells = Jovian.lenses(level, pos);
                need = !Jupiter.here(level) && !Saturn.here(level) && !IceGiant.here(level) ? 2 : cells == 0 ? 3 : !Jovian.clear(level, pos.below(cells)) ? 4 : 1;
            }
            // готовое сам кладёт в соседний сундук
            ItemStack out = items.getStackInSlot(2);
            if (!out.isEmpty() && level.getGameTime() % 10 == 0) for (Direction side : Direction.values()) {
                var chest = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(side), side.getOpposite());
                if (chest != null && !(level.getBlockEntity(pos.relative(side)) instanceof Entity)) out = net.neoforged.neoforge.items.ItemHandlerHelper.insertItem(chest, out.copy(), false);
                items.setStackInSlot(2, out);
            }
            boolean cold = wear > 0 || !items.getStackInSlot(0).isEmpty();
            if (need == 1 && !cold) need = 5;
            else if (need == 5 && cold) need = 1;
            boolean lit = spend(need == 1 && items.getStackInSlot(2).isEmpty(), 380 - 40 * cells, 100 + 50 * cells, () -> {
                if (wear <= 0) {
                    items.extractItem(0, 1, false);
                    wear = 12;
                }
                wear--;
                items.setStackInSlot(2, Jovian.loot(level.random, cells, level));
                for (Player player : level.players()) if (player.blockPosition().closerThan(pos, 24) && player instanceof ServerPlayer near) MarsEvents.award(near, items.getStackInSlot(2).is(Mars.CORE_FRAGMENT.get()) ? "core_fragment" : items.getStackInSlot(2).is(Mars.KRONIUM_FRAGMENT.get()) ? "kronium_fragment" : items.getStackInSlot(2).is(Mars.CAELIUM_FRAGMENT.get()) ? "caelium_fragment" : items.getStackInSlot(2).is(Mars.NEPTUNIUM_FRAGMENT.get()) ? "neptunium_fragment" : "laser");
            });
            if (lit && level.getGameTime() % 40 == 0) level.playSound(null, pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.4f, 0.5f);
            return lit;
        }

        // ------------------------------------------------------------------ станки ледяных гигантов

        /** Гейзерная станция: need 1 - струя бьёт, 2 - под станцией нет гейзера, 3 - затишье, качаем вчетверо медленнее. */
        private boolean tap(ServerLevel level, BlockPos pos) {
            BlockState below = level.getBlockState(pos.below());
            boolean brine = below.is(Mars.CRYO_GEYSER.get()), nitrogen = below.is(Mars.NITROGEN_GEYSER.get());
            need = !brine && !nitrogen ? 2 : Geyser.power(level, pos.below()) > 0 ? 1 : 3;
            boolean ready = need != 2 && !items.getStackInSlot(0).isEmpty(), lit = false;
            for (int i = 0; i < (need == 1 ? 4 : 1); i++) lit = work(ready && !items.getStackInSlot(0).isEmpty() ? new ItemStack((nitrogen ? Mars.LIQUID_NITROGEN : Mars.GEYSER_BRINE).get(), 2) : ItemStack.EMPTY, 240, 40, () -> items.extractItem(0, 1, false));
            return lit;
        }

        /** Ловец: need 1 - ловит, 2 - не та планета, 3 - закрыто небо. В алмазный дождь и в Тёмном пятне вшестеро быстрее. */
        private boolean gather(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || need == 0) {
                need = !IceGiant.here(level) ? 2 : !level.canSeeSky(pos.above()) ? 3 : 1;
                // соседние купола перехватывают алмазы друг у друга
                cells = 0;
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) if (!p.equals(pos) && level.getBlockState(p).is(Mars.CATCHER.get())) cells++;
            }
            boolean lit = false;
            for (int i = 0; i < (need == 1 && IceGiant.rough(level) ? 6 : 1); i++) lit = work(need == 1 ? new ItemStack(Mars.STORM_DIAMOND.get()) : ItemStack.EMPTY, 360 + 120 * cells, 60, () -> { });
            return lit;
        }

        /** Магнитный генератор: need 1 - работает, 2 - поля здесь нет. Поле меняется, у Нептуна оно сильнее. */
        private boolean induce(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || need == 0) {
                int place = Space.PLACES.indexOf(level.dimension()), system = Flight.system(place);
                need = system == Flight.ICE || system == Flight.ICE + 1 ? 1 : 2;
                cells = 0;
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))) if (!p.equals(pos) && level.getBlockState(p).is(Mars.FIELD_GENERATOR.get())) cells++;
                // на спутниках поле слабее, чем у самой планеты
                rate = need == 2 ? 0 : (int) Math.round((system == Flight.ICE ? 1500 : 2200) * (IceGiant.here(level) ? 1 : 0.6) * IceGiant.field(level) * Math.max(0.4, 1 - 0.15 * cells));
                total = 100;
                progress = need == 2 ? 0 : (int) Math.round(IceGiant.field(level) * 100);
            }
            energy.set(energy.getEnergyStored() + rate);
            return rate > 0;
        }

        /** Реликтовый бур: need из Dwarfs.relic. Керн выходит за минуту, на Эриде без снегопада впятеро медленнее. */
        private boolean core(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || need == 0) need = Dwarfs.relic(level, pos);
            if (need == 7 && level.getGameTime() % 5 != 0) return progress > 0;
            return work(need == 1 || need == 7 ? Dwarfs.sample(level) : ItemStack.EMPTY, 600, 1600, () -> { });
        }

        /** Реактор на антиматерии: одна ячейка и баллон водорода горят две минуты. */
        private boolean annihilate() {
            rate = 0;
            if (progress <= 0 && energy.getEnergyStored() < kind.capacity && !items.getStackInSlot(0).isEmpty() && !items.getStackInSlot(1).isEmpty()) {
                items.extractItem(0, 1, false);
                items.extractItem(1, 1, false);
                total = progress = 2400;
            }
            if (progress <= 0) return false;
            progress--;
            rate = 12000;
            energy.set(energy.getEnergyStored() + rate);
            return true;
        }

        // ------------------------------------------------------------------ станки Сатурна

        /** Конденсатор: нужен открытый воздух ниже уровня гелиевого дождя, а в сам дождь работает где угодно и втрое быстрее. need: 1 - работает, 2 - не Сатурн, 3 - слишком высоко, 4 - нет воздуха. */
        private boolean drip(ServerLevel level, BlockPos pos) {
            boolean rain = MarsData.get(level.getServer()).saturnLeft > 0, lit = false;
            if (level.getGameTime() % 20 == 0 || need == 0) {
                need = !Saturn.here(level) ? 2 : pos.getY() > Saturn.RAIN && !rain ? 3 : 4;
                if (need == 4) for (Direction side : Direction.values()) if (level.getBlockState(pos.relative(side)).isAir() && !Oxygen.sealed(level, pos.relative(side))) need = 1;
            }
            for (int i = 0; i < (rain ? 3 : 1); i++) lit = work(need == 1 && !items.getStackInSlot(0).isEmpty() ? new ItemStack(Mars.LIQUID_HELIUM.get()) : ItemStack.EMPTY, 100, 60, () -> items.extractItem(0, 1, false));
            return lit;
        }

        /** Насос стоит прямо на озере: под ним нужно хотя бы девять блоков метана. need: 1 - работает, 2 - нет озера. */
        private boolean draw(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 20 == 0 || need == 0) {
                cells = 0;
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, -1, 1))) if (level.getFluidState(p).is(Mars.METHANE.get())) cells++;
                need = cells >= 9 ? 1 : 2;
            }
            return work(need == 1 && !items.getStackInSlot(0).isEmpty() ? new ItemStack(Mars.LIQUID_METHANE.get()) : ItemStack.EMPTY, 60, 30, () -> items.extractItem(0, 1, false));
        }

        /** Какое кольцо выбрано: 0 - A, 1 - B, 2 - C. */
        private int ring;

        void aim(int to) {
            if (kind != Kind.RINGS && kind != Kind.ORES || ring == to || to < 0 || kind == Kind.RINGS && to > 2 || kind == Kind.ORES && to >= Jovian.ores(getBlockState().getBlock() instanceof Machine synth ? synth.grade : 2).size()) return;
            ring = to;
            progress = 0;
            setChanged();
        }

        /** Причал: дрон летит полторы минуты на баллоне водорода. need: 1 - готов, 2 - не Сатурн, 3 - закрыто небо, 4 - нет водорода, 5 - трюм занят. */
        private boolean reap(ServerLevel level, BlockPos pos) {
            cells = ring;
            Item dust = List.of(Mars.DUST_A, Mars.DUST_B, Mars.DUST_C).get(ring).get();
            ItemStack there = items.getStackInSlot(2);
            int bring = ring == 1 ? 12 : ring == 0 ? 10 : 6;
            if (level.getGameTime() % 20 == 0 || need == 0) {
                need = !Saturn.here(level) ? 2 : !level.canSeeSky(pos.above()) ? 3 : 1;
                if (need == 1 && items.getStackInSlot(0).isEmpty()) need = 4;
                if (need == 1 && !there.isEmpty() && (!there.is(dust) || there.getCount() + bring > there.getMaxStackSize())) need = 5;
            }
            boolean ready = need == 1 && !items.getStackInSlot(0).isEmpty() && (there.isEmpty() || there.is(dust) && there.getCount() + bring <= there.getMaxStackSize());
            if (ready && progress == 1) {
                level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 1.4f, 0.7f);
                for (int i = 0; i < 24; i++) level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1 + i * 0.7, pos.getZ() + 0.5, 2, 0.05, 0.1, 0.05, 0.01);
            }
            return spend(ready, 1000, 30, () -> {
                items.extractItem(0, 1, false);
                items.setStackInSlot(2, new ItemStack(dust, items.getStackInSlot(2).getCount() + bring));
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.4f, 0.8f);
                for (Player player : level.players()) if (player.blockPosition().closerThan(pos, 32) && player instanceof ServerPlayer near) MarsEvents.award(near, "ring_dust");
            });
        }

        /** Тратит всё нужное на наблюдение, если можно наблюдать прямо сейчас. */
        boolean observe(ServerLevel level) {
            if (Observatory.ready(level, worldPosition, energy.getEnergyStored(), !items.getStackInSlot(0).isEmpty()) != 1) return false;
            energy.set(energy.getEnergyStored() - Observatory.POWER);
            items.extractItem(0, 1, false);
            return true;
        }

        /** Телескоп: need говорит, что мешает наблюдать (1 - всё готово). */
        private boolean watch(ServerLevel level, BlockPos pos) {
            rate = 0;
            if (level.getGameTime() % 20 == 0 || need == 0) need = Observatory.ready(level, pos, energy.getEnergyStored(), !items.getStackInSlot(0).isEmpty());
            cells = MarsData.get(level.getServer()).saturn;
            return need == 1;
        }

        /** Какой жар нужен тому, что лежит в кузнице; у климат-модуля - почему он стоит. */
        private int need;

        private boolean press() {
            return work(pressed(items.getStackInSlot(0)), 80, 20, () -> items.extractItem(0, 1, false));
        }

        private boolean refine() {
            boolean ready = !items.getStackInSlot(0).isEmpty() && items.getStackInSlot(1).getCount() >= 2;
            return work(ready ? new ItemStack(Mars.FUEL_CELL.get()) : ItemStack.EMPTY, 160, 40, () -> {
                items.extractItem(0, 1, false);
                items.extractItem(1, 2, false);
            });
        }

        /** Четыре кристалла прессуются в один пустой стержень. */
        private boolean pack() {
            boolean ready = items.getStackInSlot(0).getCount() >= 4 && !items.getStackInSlot(1).isEmpty();
            return work(ready ? new ItemStack(items.getStackInSlot(0).is(Mars.MAGNESIUM.get()) ? Mars.MAGNESIUM_ROD.get() : items.getStackInSlot(0).is(Mars.VENUS_CRYSTAL.get()) ? Mars.EMBER_ROD.get() : Mars.CRYSTAL_ROD.get()) : ItemStack.EMPTY, 240, 120, () -> {
                items.extractItem(0, 4, false);
                items.extractItem(1, 1, false);
            });
        }

        /** Без энергии распределитель работает аварийно и тратит лёд втрое быстрее. */
        private boolean oxygen(ServerLevel level, BlockPos pos) {
            if (!Space.harsh(level)) return false;
            int worth = ice(items.getStackInSlot(0));
            if (progress <= 40 && worth > 0) {
                if (items.extractItem(0, 1, false).is(Mars.ACID_FLASK.get())) {
                    // пустая склянка возвращается
                    ItemStack back = items.getStackInSlot(2);
                    if (back.isEmpty() || back.is(Items.GLASS_BOTTLE) && back.getCount() < 64) items.setStackInSlot(2, new ItemStack(Items.GLASS_BOTTLE, back.getCount() + 1));
                    else Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, new ItemStack(Items.GLASS_BOTTLE));
                }
                progress += worth;
            }
            if (progress <= 0) {
                if (cells > 0) {
                    Oxygen.remove(level, pos);
                    cells = 0;
                    sealed = false;
                    level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1, 0.8f);
                }
                rate = 0;
                return false;
            }
            boolean powered = energy.getEnergyStored() >= 10;
            if (powered) energy.set(energy.getEnergyStored() - 10);
            rate = powered ? 10 : 0;
            progress = Math.max(0, progress - (powered ? 1 : 3));
            if (wait-- > 0) return true;
            wait = 40;
            Oxygen.Room room = Oxygen.scan(level, pos, level.getGameTime() + 60);
            Oxygen.put(level, pos, room);
            if (room.sealed() && !sealed) {
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, 1.2f);
                for (ServerPlayer player : level.players()) if (room.cells().contains(player.blockPosition().asLong())) MarsEvents.award(player, "breathe");
            }
            sealed = room.sealed();
            cells = Math.min(32000, room.cells().size());
            setChanged();
            return true;
        }

        private void share(Level level, BlockPos pos) {
            for (Direction side : Direction.values()) {
                if (energy.getEnergyStored() <= 0) return;
                // два аккумулятора рядом делят заряд поровну, а не перебрасывают его туда и обратно
                if (kind.stores() && level.getBlockEntity(pos.relative(side)) instanceof Entity twin && twin.kind == kind) {
                    int flow = Math.min(kind == Kind.VAULT ? 100000 : 2000, (energy.getEnergyStored() - twin.energy.getEnergyStored()) / 2);
                    if (flow > 0) energy.set(energy.getEnergyStored() - twin.energy.receiveEnergy(flow, false));
                    continue;
                }
                IEnergyStorage other = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(side), side.getOpposite());
                if (other != null && other.canReceive()) energy.set(energy.getEnergyStored() - other.receiveEnergy(Math.min(kind == Kind.VAULT ? 200000 : kind == Kind.BATTERY ? 2000 : Math.max(200, rate() * 2), energy.getEnergyStored()), false));
            }
            if (level.getGameTime() % 40 == 0) setChanged();
        }

        @Override
        public void setRemoved() {
            super.setRemoved();
            if (level != null && !level.isClientSide && kind == Kind.OXYGEN) Oxygen.remove(level, worldPosition);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            energy.set(tag.getInt("energy"));
            progress = tag.contains("fuel") ? tag.getInt("fuel") : tag.getInt("progress");
            total = tag.getInt("total");
            jam = tag.getInt("jam");
            if (tag.contains("tank")) tank.readFromNBT(registries, tag.getCompound("tank"));
            wear = tag.getInt("wear");
            ring = tag.getInt("ring");
            amp = tag.getInt("amp");
            if (tag.contains("items")) items.deserializeNBT(registries, tag.getCompound("items"));
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putInt("energy", energy.getEnergyStored());
            tag.putInt("progress", progress);
            tag.putInt("total", total);
            tag.putInt("jam", jam);
            if (kind == Kind.SABATIER) tag.put("tank", tank.writeToNBT(registries, new CompoundTag()));
            tag.putInt("wear", wear);
            tag.putInt("ring", ring);
            tag.putInt("amp", amp);
            tag.put("items", items.serializeNBT(registries));
        }

        @Override
        public Component getDisplayName() {
            return getBlockState().getBlock().getName();
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new MachineMenu(id, inventory, this, data);
        }
    }
}
