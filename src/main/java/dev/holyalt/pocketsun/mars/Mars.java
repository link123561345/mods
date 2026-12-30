package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.holyalt.pocketsun.PocketSun;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Все регистрации второй главы. */
public final class Mars {
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, id("mars"));
    public static final TagKey<Block> GROUND = TagKey.create(Registries.BLOCK, id("mars_ground"));
    public static final TagKey<Block> LOOSE = TagKey.create(Registries.BLOCK, id("storm_loose"));
    /** Уровень снаряжения показывает подсказка предмета. */
    public static final TagKey<Item> TIER_1 = TagKey.create(Registries.ITEM, id("tier_1")), TIER_2 = TagKey.create(Registries.ITEM, id("tier_2")), TIER_3 = TagKey.create(Registries.ITEM, id("tier_3")), TIER_4 = TagKey.create(Registries.ITEM, id("tier_4")), TIER_5 = TagKey.create(Registries.ITEM, id("tier_5")), TIER_6 = TagKey.create(Registries.ITEM, id("tier_6")), TIER_7 = TagKey.create(Registries.ITEM, id("tier_7")), TIER_8 = TagKey.create(Registries.ITEM, id("tier_8")), TIER_9 = TagKey.create(Registries.ITEM, id("tier_9"));
    /** Что держит давление Венеры всегда и что держит втрое дольше обычного. */
    public static final TagKey<Block> PROOF = TagKey.create(Registries.BLOCK, id("pressure_proof")), TOUGH = TagKey.create(Registries.BLOCK, id("pressure_tough"));
    public static final TagKey<Item> RATIONS = TagKey.create(Registries.ITEM, id("rations"));
    public static final TagKey<Structure> RUINS = TagKey.create(Registries.STRUCTURE, id("ruins"));
    public static final TagKey<Structure> BASES = TagKey.create(Registries.STRUCTURE, id("ancient_base"));

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PocketSun.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PocketSun.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PocketSun.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, PocketSun.ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, PocketSun.ID);
    private static final DeferredRegister<ArmorMaterial> ARMOR = DeferredRegister.create(Registries.ARMOR_MATERIAL, PocketSun.ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PocketSun.ID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, PocketSun.ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PocketSun.ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, PocketSun.ID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, PocketSun.ID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, PocketSun.ID);
    private static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, PocketSun.ID);
    private static final DeferredRegister<net.neoforged.neoforge.fluids.FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, PocketSun.ID);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(PocketSun.ID, path);
    }

    // ---------------------------------------------------------------- блоки
    private static BlockBehaviour.Properties stone(MapColor color, float hard) {
        return BlockBehaviour.Properties.of().mapColor(color).requiresCorrectToolForDrops().strength(hard, 6).sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties metal(float hard) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(hard, 12).sound(SoundType.COPPER);
    }

    private static <B extends Block> DeferredBlock<B> block(String name, Supplier<B> make) {
        DeferredBlock<B> block = BLOCKS.register(name, make);
        ITEMS.registerSimpleBlockItem(name, block, new Item.Properties());
        return block;
    }

    private static DeferredBlock<Block> plain(String name, Supplier<BlockBehaviour.Properties> props) {
        return block(name, () -> new Block(props.get()));
    }

    private static DeferredBlock<Machine> machine(String name, Machine.Kind kind) {
        return machine(name, kind, 1);
    }

    private static DeferredBlock<Machine> machine(String name, Machine.Kind kind, int grade) {
        return block(name, () -> new Machine(kind, grade, (kind == Machine.Kind.DRILL || kind == Machine.Kind.WIND || kind.ordinal() >= Machine.Kind.SCOOP.ordinal() ? metal(3).noOcclusion() : metal(3)).lightLevel(s -> kind == Machine.Kind.SOLAR || kind == Machine.Kind.DRILL || kind == Machine.Kind.WIND || !s.getValue(Machine.LIT) ? 0 : kind == Machine.Kind.LAMP ? 15 : 9)));
    }

    private static DeferredBlock<Block> ore(String name, SoundType sound, int light, int minXp, int maxXp) {
        return block(name, () -> new DropExperienceBlock(UniformInt.of(minXp, maxXp),
                stone(MapColor.TERRACOTTA_ORANGE, 3.5f).sound(sound).lightLevel(s -> light)));
    }

    public static final DeferredBlock<Block> REGOLITH = plain("mars_regolith", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.6f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> SAND = block("mars_sand", () -> new ColoredFallingBlock(new ColorRGBA(0xFFCD824E), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.5f).sound(SoundType.SAND)));
    public static final DeferredBlock<Block> STONE = plain("mars_stone", () -> stone(MapColor.TERRACOTTA_RED, 1.5f));
    public static final DeferredBlock<Block> COBBLE = plain("mars_cobblestone", () -> stone(MapColor.TERRACOTTA_RED, 2));
    public static final DeferredBlock<Block> OCHRE = plain("ochre_stone", () -> stone(MapColor.TERRACOTTA_YELLOW, 1.2f));
    public static final DeferredBlock<Block> PALE = plain("pale_stone", () -> stone(MapColor.TERRACOTTA_WHITE, 1.2f));
    public static final DeferredBlock<Block> BASALT = plain("mars_basalt", () -> stone(MapColor.TERRACOTTA_BLACK, 2.2f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> SALT = plain("salt_crust", () -> stone(MapColor.QUARTZ, 0.8f).sound(SoundType.CALCITE));
    public static final DeferredBlock<Block> ICE = plain("mars_ice", () -> stone(MapColor.ICE, 0.8f).sound(SoundType.GLASS).friction(0.96f));
    public static final DeferredBlock<Block> BRICKS = plain("mars_bricks", () -> stone(MapColor.TERRACOTTA_RED, 2));
    public static final DeferredBlock<Block> POLISHED = plain("polished_mars_stone", () -> stone(MapColor.TERRACOTTA_RED, 2));
    public static final DeferredBlock<StairBlock> BRICK_STAIRS = block("mars_brick_stairs", () -> new StairBlock(BRICKS.get().defaultBlockState(), stone(MapColor.TERRACOTTA_RED, 2)));
    public static final DeferredBlock<SlabBlock> BRICK_SLAB = block("mars_brick_slab", () -> new SlabBlock(stone(MapColor.TERRACOTTA_RED, 2)));

    public static final DeferredBlock<Block> HEMATITE = ore("hematite_ore", SoundType.STONE, 0, 0, 1);
    public static final DeferredBlock<Block> COPPER = ore("mars_copper_ore", SoundType.STONE, 0, 0, 1);
    public static final DeferredBlock<Block> TITANIUM = ore("titanium_ore", SoundType.STONE, 0, 1, 3);
    public static final DeferredBlock<Block> SULFUR = ore("sulfur_ore", SoundType.BASALT, 0, 1, 3);
    public static final DeferredBlock<Block> CINNABAR = ore("cinnabar_ore", SoundType.STONE, 3, 1, 5);
    public static final DeferredBlock<Block> DIAMOND = ore("impact_diamond_ore", SoundType.STONE, 0, 3, 7);
    public static final DeferredBlock<Block> HELIUM = ore("helium_ore", SoundType.BASALT, 6, 4, 9);

    /** Кристаллы недр встречаются только в разломах, которые открывает марсотрясение. */
    public static final DeferredBlock<Block> DEPTH_ORE = ore("depth_crystal_ore", SoundType.BASALT, 7, 4, 9);
    public static final DeferredBlock<Block> NICKEL_ORE = ore("nickel_ore", SoundType.BASALT, 0, 1, 3);
    public static final DeferredBlock<Block> METEORITE = plain("meteorite_iron", () -> metal(4).mapColor(MapColor.TERRACOTTA_BLACK).sound(SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<Block> IRIDIUM_ORE = block("iridium_ore", () -> new DropExperienceBlock(UniformInt.of(5, 10), metal(5).mapColor(MapColor.TERRACOTTA_BLACK).sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> 3)));
    public static final DeferredBlock<Block> ROPE = plain("lava_rope", () -> stone(MapColor.COLOR_BLACK, 1.8f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> COAL_ORE = ore("mars_coal_ore", SoundType.STONE, 0, 0, 2);
    public static final DeferredBlock<Block> GOLD_ORE = ore("mars_gold_ore", SoundType.STONE, 0, 0, 1);
    public static final DeferredBlock<Block> LAPIS_ORE = ore("mars_lapis_ore", SoundType.STONE, 0, 2, 5);
    public static final DeferredBlock<Block> EMERALD_ORE = ore("mars_emerald_ore", SoundType.STONE, 0, 3, 7);
    public static final DeferredBlock<Block> QUARTZ_ORE = ore("mars_quartz_ore", SoundType.STONE, 0, 2, 5);

    private static BlockBehaviour.Properties plant(int light) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).lightLevel(s -> light).randomTicks().offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY);
    }

    public static final DeferredBlock<Block> ANCIENT_SOIL = plain("ancient_soil", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.7f).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<MarsPlants.Flower> EMBER_BLOOM = block("ember_bloom", () -> new MarsPlants.Flower(plant(4)));
    public static final DeferredBlock<MarsPlants.Flower> NIGHT_BELL = block("night_bell", () -> new MarsPlants.Flower(plant(10)));
    public static final DeferredBlock<MarsPlants.Flower> RUST_FERN = block("rust_fern", () -> new MarsPlants.Flower(plant(0)));
    public static final DeferredBlock<MarsPlants.OxyBush> OXY_BUSH = block("oxy_bush", () -> new MarsPlants.OxyBush(plant(0)));
    public static final DeferredBlock<MarsPlants.SporePod> SPORE_POD = block("spore_pod", () -> new MarsPlants.SporePod(plant(9)));
    public static final DeferredBlock<MarsPlants.Reed> GLASS_REED = BLOCKS.register("glass_reed", () -> new MarsPlants.Reed(plant(6)));
    public static final DeferredItem<Item> GLASS_REED_ITEM = ITEMS.register("glass_reed", () -> new DoubleHighBlockItem(GLASS_REED.get(), new Item.Properties()));
    public static final DeferredBlock<AssemblyTable> ASSEMBLY_TABLE = block("assembly_table", () -> new AssemblyTable(metal(3).noOcclusion()));

    public static final DeferredBlock<Block> SUN_BRICK = plain("sun_brick", () -> stone(MapColor.GOLD, 2.4f));
    public static final DeferredBlock<Block> CRACKED_SUN_BRICK = plain("cracked_sun_brick", () -> stone(MapColor.GOLD, 2));
    public static final DeferredBlock<Block> CARVED_SUN_BRICK = plain("carved_sun_brick", () -> stone(MapColor.GOLD, 2.4f));
    public static final DeferredBlock<Block> SUN_LAMP = plain("sun_lamp", () -> stone(MapColor.GOLD, 2).lightLevel(s -> 14));
    public static final DeferredBlock<RotatedPillarBlock> SUN_PILLAR = block("sun_pillar", () -> new RotatedPillarBlock(stone(MapColor.GOLD, 2.4f)));
    public static final DeferredBlock<StairBlock> SUN_BRICK_STAIRS = block("sun_brick_stairs", () -> new StairBlock(SUN_BRICK.get().defaultBlockState(), stone(MapColor.GOLD, 2.4f)));
    public static final DeferredBlock<Block> RUNE_BLOCK = plain("rune_block", () -> stone(MapColor.TERRACOTTA_RED, 2.4f).lightLevel(s -> 5));
    public static final DeferredBlock<RuinBlocks.Crumbling> CRUMBLING_BRICK = block("crumbling_brick", () -> new RuinBlocks.Crumbling(stone(MapColor.GOLD, 0.6f)));
    public static final DeferredBlock<RuinBlocks.Vent> VENT_TILE = block("vent_tile", () -> new RuinBlocks.Vent(stone(MapColor.COLOR_CYAN, 2)));
    public static final DeferredBlock<RuinBlocks.Sarcophagus> SARCOPHAGUS = block("sarcophagus", () -> new RuinBlocks.Sarcophagus(stone(MapColor.TERRACOTTA_RED, 2.4f).noOcclusion()));
    public static final DeferredBlock<RuinBlocks.Urn> CLAY_URN = block("clay_urn", () -> new RuinBlocks.Urn(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instabreak().sound(SoundType.DECORATED_POT).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<net.minecraft.world.level.block.IronBarsBlock> ANCIENT_BARS = block("ancient_bars", () -> new net.minecraft.world.level.block.IronBarsBlock(metal(4).noOcclusion()));
    public static final DeferredBlock<net.minecraft.world.level.block.LanternBlock> ANCIENT_LANTERN = block("ancient_lantern", () -> new net.minecraft.world.level.block.LanternBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2).sound(SoundType.LANTERN).lightLevel(s -> 14).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<net.minecraft.world.level.block.TransparentBlock> STAR_GLASS = block("star_glass", () -> new net.minecraft.world.level.block.TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(0.6f).sound(SoundType.GLASS).lightLevel(s -> 4).noOcclusion().isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<Block> STAR_MAP = plain("star_map", () -> stone(MapColor.COLOR_BLUE, 2.4f).lightLevel(s -> 7));
    public static final DeferredBlock<Block> CARVED_ICE = plain("carved_ice_bricks", () -> stone(MapColor.ICE, 1.5f).sound(SoundType.GLASS).lightLevel(s -> 6));
    public static final DeferredBlock<RotatedPillarBlock> FROST_PILLAR = block("frost_pillar", () -> new RotatedPillarBlock(stone(MapColor.ICE, 1.5f).sound(SoundType.GLASS)));
    public static final DeferredBlock<RotatedPillarBlock> MINE_BEAM = block("mine_beam", () -> new RotatedPillarBlock(metal(3)));
    public static final DeferredBlock<RuinBlocks.Seal> SEAL = block("ancient_seal", () -> new RuinBlocks.Seal(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(-1, 3600000).noLootTable().sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> 9).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> PLATING = plain("rocket_plating", () -> metal(4));

    public static final DeferredBlock<Block> TITANIUM_BLOCK = plain("titanium_block", () -> metal(5));
    public static final DeferredBlock<Block> HULL = plain("hull_plating", () -> metal(3));
    public static final DeferredBlock<StairBlock> HULL_STAIRS = block("hull_stairs", () -> new StairBlock(HULL.get().defaultBlockState(), metal(3)));
    public static final DeferredBlock<SlabBlock> HULL_SLAB = block("hull_slab", () -> new SlabBlock(metal(3)));
    public static final DeferredBlock<Block> HULL_GLASS = block("hull_glass", () -> new TransparentBlock(BlockBehaviour.Properties.of().strength(1.5f, 12).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<Block> HULL_LIGHT = plain("hull_light", () -> metal(2).lightLevel(s -> 15));
    public static final DeferredBlock<DoorBlock> AIRLOCK = BLOCKS.register("airlock_door", () -> new DoorBlock(BlockSetType.COPPER, metal(3).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<Item> AIRLOCK_ITEM = ITEMS.register("airlock_door", () -> new DoubleHighBlockItem(AIRLOCK.get(), new Item.Properties()));

    public static final DeferredBlock<Block> ANCIENT_METAL = plain("ancient_metal", () -> metal(6));
    public static final DeferredBlock<Block> ANCIENT_TILE = plain("ancient_tile", () -> metal(4).sound(SoundType.DEEPSLATE_TILES));
    public static final DeferredBlock<Block> ANCIENT_LAMP = plain("ancient_lamp", () -> metal(3).lightLevel(s -> 11));
    public static final DeferredBlock<Block> CRUST = plain("fusion_crust", () -> stone(MapColor.COLOR_BLACK, 2).lightLevel(s -> 4));
    public static final DeferredBlock<MarsBlocks.DormantSun> DORMANT_SUN = block("dormant_sun", () -> new MarsBlocks.DormantSun(BlockBehaviour.Properties.of().strength(-1, 3600000).lightLevel(s -> 7).sound(SoundType.AMETHYST).noLootTable()));

    public static final DeferredBlock<CarpetBlock> LICHEN = block("mars_lichen", () -> new CarpetBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1f).sound(SoundType.MOSS_CARPET).lightLevel(s -> 5).noCollission().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<AmethystClusterBlock> CRYSTAL = block("aurorite_crystal", () -> new AmethystClusterBlock(10, 3, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER).lightLevel(s -> 11).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<MarsBlocks.Vent> VENT = block("sulfur_vent", () -> new MarsBlocks.Vent(stone(MapColor.COLOR_YELLOW, 2).sound(SoundType.BASALT).lightLevel(s -> 5)));
    public static final DeferredBlock<MarsBlocks.Hydroponic> HYDROPONIC = block("hydroponic_bed", () -> new MarsBlocks.Hydroponic(metal(2)));
    public static final DeferredBlock<Machine> GENERATOR = machine("oxygen_generator", Machine.Kind.OXYGEN);
    public static final DeferredBlock<Machine> SOLAR = machine("solar_panel", Machine.Kind.SOLAR);
    public static final DeferredBlock<Machine> COMBUSTION = machine("combustion_generator", Machine.Kind.COMBUSTION);
    public static final DeferredBlock<Machine> COMPRESSOR = machine("compressor", Machine.Kind.COMPRESSOR);
    public static final DeferredBlock<Machine> REFINERY = machine("fuel_refinery", Machine.Kind.REFINERY);
    public static final DeferredBlock<Machine> BATTERY = machine("battery_bank", Machine.Kind.BATTERY);
    public static final DeferredBlock<Machine> GROW_LAMP = machine("grow_lamp", Machine.Kind.LAMP);
    public static final DeferredBlock<Machine> DRILL = machine("mining_drill", Machine.Kind.DRILL);
    public static final DeferredBlock<Machine> SABATIER = machine("sabatier_reactor", Machine.Kind.SABATIER);
    /** Упаковывает кристаллы Деймоса в стержни - топливо второго уровня. */
    public static final DeferredBlock<Machine> PACKER = machine("crystal_packer", Machine.Kind.PACKER);

    // ---------------------------------------------------------------- станки Венеры
    public static final DeferredBlock<Machine> WIND_TURBINE = machine("wind_turbine", Machine.Kind.WIND);
    public static final DeferredBlock<Machine> THERMO = machine("thermo_plate", Machine.Kind.THERMO);
    public static final DeferredBlock<Machine> COOLER = machine("cooler", Machine.Kind.COOLER);
    public static final DeferredBlock<Machine> ACID_COLLECTOR = machine("acid_collector", Machine.Kind.ACID);
    public static final DeferredBlock<WeatherStation> STATION = block("weather_station", () -> new WeatherStation(metal(2).noOcclusion().lightLevel(s -> s.getValue(WeatherStation.POWERED) ? 10 : 3)));

    private static BlockBehaviour.Properties track() {
        return BlockBehaviour.Properties.of().noCollission().strength(0.9f).sound(SoundType.COPPER).lightLevel(s -> 5);
    }

    public static final DeferredBlock<Maglev.Rail> MAGLEV_RAIL = block("maglev_rail", () -> new Maglev.Rail(track()));
    public static final DeferredBlock<Cargo> CARGO_DOCK = block("cargo_dock", () -> new Cargo(metal(3).noOcclusion().lightLevel(s -> 6)));
    public static final DeferredBlock<Maglev.Station> MAGLEV_STATION = block("maglev_station", () -> new Maglev.Station(track()));
    public static final DeferredBlock<Titan> GREENHOUSE_CORE = block("greenhouse_core", () -> new Titan(false, metal(4).lightLevel(s -> s.getValue(Titan.LIT) ? 12 : 3)));
    public static final DeferredBlock<Titan> MIRROR_STATION = block("mirror_station", () -> new Titan(true, metal(4).lightLevel(s -> s.getValue(Titan.LIT) ? 12 : 3)));
    // ---------------------------------------------------------------- спутники
    public static final DeferredBlock<Block> PHOBOS_STONE = plain("phobos_stone", () -> stone(MapColor.STONE, 1.6f).sound(SoundType.TUFF));
    public static final DeferredBlock<Block> PHOBOS_REGOLITH = plain("phobos_regolith", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.6f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> PHOBOSITE_ORE = ore("phobosite_ore", SoundType.TUFF, 0, 2, 5);
    public static final DeferredBlock<Block> PHOBOS_TITANIUM = ore("phobos_titanium_ore", SoundType.TUFF, 0, 1, 3);
    public static final DeferredBlock<Block> DEIMOS_STONE = plain("deimos_stone", () -> stone(MapColor.TERRACOTTA_BROWN, 1.6f).sound(SoundType.TUFF));
    public static final DeferredBlock<Block> DEIMOS_REGOLITH = plain("deimos_regolith", () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6f).sound(SoundType.SAND));
    public static final DeferredBlock<Block> DEIMOS_SLATE = plain("deimos_slate", () -> stone(MapColor.TERRACOTTA_BLACK, 2.2f).sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> CHONDRITE = plain("deimos_chondrite", () -> stone(MapColor.TERRACOTTA_GRAY, 1.8f).sound(SoundType.TUFF));
    public static final DeferredBlock<Block> DEIMOS_GOLD = ore("deimos_gold_ore", SoundType.TUFF, 0, 0, 1);
    public static final DeferredBlock<Block> DEIMOS_DIAMOND = ore("deimos_diamond_ore", SoundType.TUFF, 0, 3, 7);
    public static final DeferredBlock<Block> DEIMOS_TITANIUM = ore("deimos_titanium_ore", SoundType.TUFF, 0, 1, 3);
    public static final DeferredBlock<Block> DEIMOS_HELIUM = ore("deimos_helium_ore", SoundType.TUFF, 6, 4, 9);
    public static final DeferredBlock<Block> DEIMOS_CRYSTAL_ORE = ore("deimos_crystal_ore", SoundType.AMETHYST, 8, 5, 10);
    public static final DeferredBlock<Block> PHOBOSITE_BLOCK = plain("phobosite_block", () -> metal(6));
    public static final DeferredBlock<Block> PHOBOSITE_PLATING = plain("phobosite_plating", () -> metal(5));
    public static final DeferredBlock<Block> CRYSTAL_BLOCK = plain("deimos_crystal_block", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(3, 9).sound(SoundType.AMETHYST).lightLevel(s -> 13));
    // ---------------------------------------------------------------- Венера
    public static final DeferredBlock<Block> VENUS_BASALT = plain("venus_basalt", () -> stone(MapColor.COLOR_BLACK, 2.4f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> VENUS_ROCK = plain("venus_rock", () -> stone(MapColor.TERRACOTTA_ORANGE, 1.9f));
    public static final DeferredBlock<Block> VENUS_REGOLITH = plain("venus_regolith", () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.7f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> TESSERA = plain("tessera_rock", () -> stone(MapColor.TERRACOTTA_LIGHT_GRAY, 2.6f).sound(SoundType.TUFF));
    public static final DeferredBlock<Block> SULFUR_CRUST = plain("sulfur_crust", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(SoundType.CALCITE));
    public static final DeferredBlock<Block> METAL_FROST = plain("metal_frost", () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.8f).sound(SoundType.AMETHYST));
    /** Базальт с трещинами, в которых видна лава. Обжигает не хуже магмы. */
    public static final DeferredBlock<Block> GLOWING_BASALT = block("glowing_basalt", () -> new net.minecraft.world.level.block.MagmaBlock(stone(MapColor.COLOR_ORANGE, 2.2f).sound(SoundType.BASALT).lightLevel(s -> 9)));
    public static final DeferredBlock<Block> TUNGSTEN_ORE = ore("tungsten_ore", SoundType.BASALT, 0, 3, 6);
    public static final DeferredBlock<Block> RHENIUM_ORE = ore("rhenium_ore", SoundType.BASALT, 0, 5, 10);
    public static final DeferredBlock<Block> BISMUTH_ORE = ore("bismuth_ore", SoundType.TUFF, 0, 3, 7);
    /** Жар-кристаллы взрываются, если добывать их горячими. */
    public static final DeferredBlock<Ember.Ore> VENUS_CRYSTAL_ORE = block("venus_crystal_ore", () -> new Ember.Ore(UniformInt.of(6, 11), stone(MapColor.TERRACOTTA_ORANGE, 3.5f).sound(SoundType.AMETHYST).lightLevel(s -> s.getValue(Ember.COLD) ? 4 : 9)));
    public static final DeferredBlock<Ember.Cluster> EMBER_CLUSTER = block("ember_cluster", () -> new Ember.Cluster(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5f).requiresCorrectToolForDrops().forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER).lightLevel(s -> s.getValue(Ember.COLD) ? 5 : 12).pushReaction(PushReaction.DESTROY)));
    /** Стенка трубки, по которой текла лава. */
    public static final DeferredBlock<Block> GLAZED_BASALT = plain("glazed_basalt", () -> stone(MapColor.COLOR_BLACK, 2.6f).sound(SoundType.BASALT));
    public static final DeferredBlock<Tubes.Fang> BASALT_FANG = block("basalt_fang", () -> new Tubes.Fang(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.7f).noOcclusion().noCollission().sound(SoundType.POINTED_DRIPSTONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> VENUS_TITANIUM = ore("venus_titanium_ore", SoundType.STONE, 0, 1, 3);
    public static final DeferredBlock<Block> VENUS_IRON = ore("venus_iron_ore", SoundType.STONE, 0, 0, 2);
    public static final DeferredBlock<Block> VENUS_BRICKS = plain("venus_bricks", () -> stone(MapColor.TERRACOTTA_ORANGE, 2.2f));
    public static final DeferredBlock<Block> TESSERA_BRICKS = plain("tessera_bricks", () -> stone(MapColor.TERRACOTTA_LIGHT_GRAY, 2.6f).sound(SoundType.TUFF_BRICKS));
    public static final DeferredBlock<Block> POLISHED_VENUS_BASALT = plain("polished_venus_basalt", () -> stone(MapColor.COLOR_BLACK, 2.4f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> TUNGSTEN_BLOCK = plain("tungsten_block", () -> metal(8));
    public static final DeferredBlock<Block> TUNGSTEN_PLATING = plain("tungsten_plating", () -> metal(6));
    public static final DeferredBlock<Block> HEAT_TILES = plain("heat_tiles", () -> metal(4).sound(SoundType.DEEPSLATE_TILES));
    /** Стекло и свет для баз под давлением: обычные здесь лопаются. */
    public static final DeferredBlock<Block> TUNGSTEN_GLASS = block("tungsten_glass", () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5, 40).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<Block> TUNGSTEN_LIGHT = plain("tungsten_light", () -> metal(5).lightLevel(s -> 15));
    // ---------------------------------------------------------------- Меркурий
    public static final DeferredBlock<Block> MERCURY_ROCK = plain("mercury_rock", () -> stone(MapColor.TERRACOTTA_LIGHT_GRAY, 2.4f));
    public static final DeferredBlock<Block> MERCURY_REGOLITH = plain("mercury_regolith", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.7f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> MERCURY_BASALT = plain("mercury_basalt", () -> stone(MapColor.COLOR_BLACK, 2.8f).sound(SoundType.BASALT));
    /** Светлая порода впадин: из неё на солнце улетучилось всё лёгкое. */
    public static final DeferredBlock<Block> HOLLOW_STONE = plain("hollow_stone", () -> stone(MapColor.ICE, 1.6f).sound(SoundType.CALCITE));
    public static final DeferredBlock<Block> ANCIENT_ICE = plain("ancient_ice", () -> BlockBehaviour.Properties.of().mapColor(MapColor.ICE).requiresCorrectToolForDrops().strength(1.2f).friction(0.97f).sound(SoundType.GLASS));
    public static final DeferredBlock<Block> CORE_IRON = plain("core_iron", () -> metal(9));
    public static final DeferredBlock<Block> HOT_CORE = block("hot_core", () -> new net.minecraft.world.level.block.MagmaBlock(metal(9).lightLevel(s -> 11)));
    public static final DeferredBlock<Block> CORE_ORE = ore("core_ore", SoundType.METAL, 4, 6, 12);
    public static final DeferredBlock<Block> MAGNESIUM_ORE = ore("magnesium_ore", SoundType.STONE, 0, 3, 6);
    public static final DeferredBlock<Block> CHROMIUM_ORE = ore("chromium_ore", SoundType.STONE, 0, 4, 8);
    public static final DeferredBlock<Block> GRAPHITE_ORE = ore("graphite_ore", SoundType.BASALT, 0, 2, 5);
    public static final DeferredBlock<Block> MERCURY_DIAMOND = ore("mercury_diamond_ore", SoundType.BASALT, 0, 4, 8);
    /** Открывается в стенах ядра только во время магнитной бури. */
    public static final DeferredBlock<Block> LIVING_ORE = ore("living_iron_ore", SoundType.METAL, 12, 10, 18);
    // пояс астероидов
    public static final DeferredBlock<Block> ASTEROID_CARBON = plain("asteroid_carbon", () -> stone(MapColor.COLOR_BLACK, 1.8f).sound(SoundType.TUFF));
    public static final DeferredBlock<Block> ASTEROID_STONE = plain("asteroid_stone", () -> stone(MapColor.STONE, 2.2f).sound(SoundType.TUFF));
    public static final DeferredBlock<Block> ASTEROID_METAL = plain("asteroid_metal", () -> metal(5));
    public static final DeferredBlock<Block> PLATINUM_ORE = ore("platinum_ore", SoundType.METAL, 0, 5, 10);
    public static final DeferredBlock<Block> BELT_NICKEL = ore("belt_nickel_ore", SoundType.TUFF, 0, 2, 5);
    public static final DeferredBlock<Block> BELT_DIAMOND = ore("belt_diamond_ore", SoundType.TUFF, 0, 4, 8);
    public static final DeferredBlock<Block> PLATINUM_BLOCK = plain("platinum_block", () -> metal(8));
    // ---------------------------------------------------------------- Церера и спутники Юпитера
    private static DeferredBlock<Block> dust(String name, MapColor color) {
        return plain(name, () -> BlockBehaviour.Properties.of().mapColor(color).strength(0.6f).sound(SoundType.GRAVEL));
    }

    private static DeferredBlock<Block> ice(String name, float hard) {
        return plain(name, () -> BlockBehaviour.Properties.of().mapColor(MapColor.ICE).requiresCorrectToolForDrops().strength(hard).friction(0.97f).sound(SoundType.GLASS));
    }

    public static final DeferredBlock<Block> CERES_ROCK = plain("ceres_rock", () -> stone(MapColor.COLOR_GRAY, 2.2f).sound(SoundType.TUFF)), CERES_REGOLITH = dust("ceres_regolith", MapColor.COLOR_GRAY);
    /** Белые пятна Оккатора: соль, которая вышла на поверхность вместе с рассолом. */
    public static final DeferredBlock<Block> BRIGHT_SALT = plain("bright_salt", () -> stone(MapColor.QUARTZ, 0.9f).sound(SoundType.CALCITE).lightLevel(s -> 3));
    public static final DeferredBlock<Block> IO_ROCK = plain("io_rock", () -> stone(MapColor.COLOR_BLACK, 2.6f).sound(SoundType.BASALT)), YELLOW_SULFUR = dust("yellow_sulfur", MapColor.COLOR_YELLOW), RED_SULFUR = dust("red_sulfur", MapColor.COLOR_RED), SULFUR_FROST = dust("sulfur_frost", MapColor.SNOW);
    public static final DeferredBlock<Block> EUROPA_ICE = ice("europa_ice", 1.4f), EUROPA_RED_ICE = ice("europa_red_ice", 1.4f), EUROPA_ROCK = plain("europa_rock", () -> stone(MapColor.TERRACOTTA_GRAY, 2.6f).sound(SoundType.TUFF));
    public static final DeferredBlock<Block> GANYMEDE_ROCK = plain("ganymede_rock", () -> stone(MapColor.TERRACOTTA_BROWN, 2.4f)), GANYMEDE_DUST = dust("ganymede_dust", MapColor.TERRACOTTA_GRAY), GANYMEDE_ICE = ice("ganymede_ice", 1.6f);
    public static final DeferredBlock<Block> CALLISTO_ROCK = plain("callisto_rock", () -> stone(MapColor.TERRACOTTA_BLACK, 2.6f)), CALLISTO_DUST = dust("callisto_dust", MapColor.TERRACOTTA_BLACK), CALLISTO_ICE = ice("callisto_ice", 1.8f);
    public static final DeferredBlock<Block> OSMIUM_ORE = ore("osmium_ore", SoundType.BASALT, 0, 6, 12), RHODIUM_ORE = ore("rhodium_ore", SoundType.TUFF, 5, 6, 12), NEODYMIUM_ORE = ore("neodymium_ore", SoundType.STONE, 0, 6, 12), PALLADIUM_ORE = ore("palladium_ore", SoundType.STONE, 0, 6, 12);
    public static final DeferredBlock<Galilean.Fumarole> FUMAROLE = block("galilean_vent", () -> new Galilean.Fumarole(stone(MapColor.COLOR_ORANGE, 2).lightLevel(s -> 7)));
    /** Простая жизнь в горных гротах Ганимеда и Каллисто. */
    public static final DeferredBlock<Galilean.Moss> CRYO_MOSS = block("cryo_moss", () -> new Galilean.Moss(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.6f).sound(SoundType.MOSS).lightLevel(s -> 4).randomTicks()));
    public static final DeferredBlock<Galilean.Sprout> CRYO_SPROUT = BLOCKS.register("cryo_sprout", () -> new Galilean.Sprout(plant(7))), SPORE_BULB = BLOCKS.register("spore_bulb", () -> new Galilean.Sprout(plant(12)));
    public static final DeferredItem<Item> CRYO_SPROUT_ITEM = ITEMS.register("cryo_sprout", () -> new net.minecraft.world.item.ItemNameBlockItem(CRYO_SPROUT.get(), new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.5f).build())));
    /** Луковица полна кислорода: её можно съесть прямо в шлеме. */
    public static final DeferredItem<Item> SPORE_BULB_ITEM = ITEMS.register("spore_bulb", () -> new net.minecraft.world.item.ItemNameBlockItem(SPORE_BULB.get(), new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible().build())) {
        @Override
        public ItemStack finishUsingItem(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity user) {
            if (!level.isClientSide && user instanceof net.minecraft.world.entity.player.Player player) Galilean.breathe(player);
            return super.finishUsingItem(stack, level, user);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.spore_bulb.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });
    // промышленность Юпитера
    public static final DeferredBlock<Machine> SCOOP = machine("gas_scoop", Machine.Kind.SCOOP), SEPARATOR = machine("gas_separator", Machine.Kind.SEPARATOR), HPRESS = machine("diamond_press", Machine.Kind.HPRESS), CRYOSTAT = machine("cryostat", Machine.Kind.CRYOSTAT),
            PLASMA_FURNACE = machine("plasma_furnace", Machine.Kind.PLASMA), SYNTHESIZER = machine("fuel_synthesizer", Machine.Kind.SYNTH), FUSION = machine("fusion_reactor", Machine.Kind.FUSION), LASER = machine("laser_drill", Machine.Kind.LASER), TELESCOPE = machine("telescope", Machine.Kind.SCOPE);
    /** Линзы висят под буром цепочкой: каждая усиливает луч. */
    public static final DeferredBlock<Block> LENS = block("focus_lens", () -> new TransparentBlock(metal(3).noOcclusion().lightLevel(s -> 6)));
    public static final DeferredBlock<Observatory.Pad> PROBE_PAD = block("probe_pad", () -> new Observatory.Pad(metal(3).noOcclusion()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Observatory.Entity>> PROBE_ENTITY = BLOCK_ENTITIES.register("probe_pad", () -> BlockEntityType.Builder.of(Observatory.Entity::new, PROBE_PAD.get()).build(null));
    public static final DeferredBlock<Block> GALILEAN_BLOCK = plain("galilean_block", () -> metal(14)), JOVIUM_BLOCK = plain("jovium_block", () -> metal(18).lightLevel(s -> 13)), JOVIAN_PLATING = plain("jovian_plating", () -> metal(12)), JOVIAN_PANEL = plain("jovian_panel", () -> metal(11).lightLevel(s -> 6));
    // ---------------------------------------------------------------- Сатурн и его спутники
    public static final DeferredBlock<Block> TITAN_ICE = plain("titan_ice", () -> stone(MapColor.TERRACOTTA_BROWN, 2.4f).sound(SoundType.TUFF)), THOLIN_SAND = dust("tholin_sand", MapColor.TERRACOTTA_ORANGE), THOLIN_CRUST = plain("tholin_crust", () -> stone(MapColor.TERRACOTTA_ORANGE, 1.6f)), TITAN_MUD = dust("titan_mud", MapColor.TERRACOTTA_BLACK);
    public static final DeferredBlock<Block> RHEA_ICE = ice("rhea_ice", 2.0f), RHEA_FROST = dust("rhea_frost", MapColor.SNOW), IAPETUS_ICE = ice("iapetus_ice", 2.2f), IAPETUS_FROST = dust("iapetus_frost", MapColor.QUARTZ), IAPETUS_DUST = dust("iapetus_dust", MapColor.COLOR_BLACK);
    public static final DeferredBlock<Block> TANTALUM_ORE = ore("tantalum_ore", SoundType.TUFF, 0, 8, 16), HAFNIUM_ORE = ore("hafnium_ore", SoundType.GLASS, 0, 8, 16), RUTHENIUM_ORE = ore("ruthenium_ore", SoundType.GLASS, 0, 8, 16);
    /** Метан Титана: первая настоящая жидкость мода. Лёгкий, холодный и прозрачный. */
    public static final DeferredHolder<net.neoforged.neoforge.fluids.FluidType, net.neoforged.neoforge.fluids.FluidType> METHANE_TYPE = FLUID_TYPES.register("liquid_methane", () -> new net.neoforged.neoforge.fluids.FluidType(net.neoforged.neoforge.fluids.FluidType.Properties.create()
            .descriptionId("block.pocketsun.liquid_methane").density(450).viscosity(500).temperature(94).canSwim(true).canDrown(true).canConvertToSource(false).fallDistanceModifier(0).sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, net.neoforged.neoforge.fluids.BaseFlowingFluid.Source> METHANE = FLUIDS.register("liquid_methane", () -> new net.neoforged.neoforge.fluids.BaseFlowingFluid.Source(methane()));
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing> METHANE_FLOW = FLUIDS.register("flowing_liquid_methane", () -> new net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing(methane()));
    public static final DeferredBlock<net.minecraft.world.level.block.LiquidBlock> METHANE_BLOCK = BLOCKS.register("liquid_methane", () -> new Tide.Methane(METHANE.get(), BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).replaceable().noCollission().strength(100).pushReaction(PushReaction.DESTROY).noLootTable().liquid().sound(SoundType.EMPTY)));
    public static final DeferredItem<Item> METHANE_BUCKET = ITEMS.register("liquid_methane_bucket", () -> new net.minecraft.world.item.BucketItem(METHANE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private static net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties methane() {
        return new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(METHANE_TYPE, METHANE, METHANE_FLOW).block(METHANE_BLOCK).bucket(METHANE_BUCKET).slopeFindDistance(3).levelDecreasePerBlock(1);
    }

    /** Живой мир под корой Титана. */
    public static final DeferredBlock<Block> LUMEN_MOSS = plain("lumen_moss", () -> BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_NYLIUM).strength(0.6f).sound(SoundType.MOSS).lightLevel(s -> 5)), REEF_CORAL = plain("reef_coral", () -> stone(MapColor.COLOR_PINK, 1).sound(SoundType.CORAL_BLOCK).lightLevel(s -> 5)), REEF_CORAL_GOLD = plain("golden_reef_coral", () -> stone(MapColor.GOLD, 1).sound(SoundType.CORAL_BLOCK).lightLevel(s -> 7)),
            AMBER_CRYSTAL = plain("amber_light", () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.6f).sound(SoundType.SHROOMLIGHT).lightLevel(s -> 15)), LANTERN_CAP = plain("lantern_cap", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.8f).sound(SoundType.WART_BLOCK).lightLevel(s -> 6));
    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> LANTERN_STEM = block("lantern_stem", () -> new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.4f).sound(SoundType.STEM).lightLevel(s -> 3)));
    public static final DeferredBlock<TitanLife.Plant> GLOW_FROND = block("glow_frond", () -> new TitanLife.Plant(plant(6))), AMBER_BULB = block("amber_bulb", () -> new TitanLife.Plant(plant(11))), STAR_LILY = block("star_lily", () -> new TitanLife.Plant(plant(9)));
    public static final DeferredBlock<TitanLife.Vine> LUMEN_VINE = block("lumen_vine", () -> new TitanLife.Vine(plant(8).offsetType(BlockBehaviour.OffsetType.NONE)));
    public static final DeferredBlock<TitanLife.Weed> REEF_GRASS = block("reef_grass", () -> new TitanLife.Weed(plant(4).sound(SoundType.WET_GRASS))), REEF_FAN = block("reef_fan", () -> new TitanLife.Weed(plant(8).sound(SoundType.WET_GRASS)));
    // ---------------------------------------------------------------- Энцелад, Уран, Нептун и их спутники
    public static final DeferredBlock<Block> ENCELADUS_ICE = ice("enceladus_ice", 2.0f), ENCELADUS_SNOW = dust("enceladus_snow", MapColor.SNOW), TIGER_ICE = block("tiger_ice", () -> new net.minecraft.world.level.block.HalfTransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).requiresCorrectToolForDrops().strength(1.6f, 4).friction(0.96f).sound(SoundType.GLASS).lightLevel(s -> 4))), ENCELADUS_ROCK = plain("enceladus_rock", () -> stone(MapColor.STONE, 2.2f)), VENT_SILICA = plain("vent_silica", () -> stone(MapColor.QUARTZ, 1.6f).sound(SoundType.CALCITE)), NODULE_BED = plain("nodule_bed", () -> stone(MapColor.TERRACOTTA_BLACK, 1.2f));
    public static final DeferredBlock<Block> MIRANDA_ICE = ice("miranda_ice", 2.2f), MIRANDA_FROST = dust("miranda_frost", MapColor.METAL), MIRANDA_RIDGE = ice("miranda_ridge_ice", 2.2f), TITANIA_ROCK = plain("titania_rock", () -> stone(MapColor.TERRACOTTA_WHITE, 2.4f)), TITANIA_DUST = dust("titania_dust", MapColor.TERRACOTTA_LIGHT_GRAY);
    public static final DeferredBlock<Block> TRITON_ICE = ice("triton_ice", 2.0f), NITROGEN_SNOW = dust("nitrogen_snow", MapColor.COLOR_PINK), TRITON_SOOT = dust("triton_soot", MapColor.COLOR_BLACK), PROTEUS_ROCK = plain("proteus_rock", () -> stone(MapColor.DEEPSLATE, 2.8f).sound(SoundType.DEEPSLATE)), PROTEUS_DUST = dust("proteus_dust", MapColor.DEEPSLATE);
    public static final DeferredBlock<Block> GERMANIUM_ORE = ore("germanium_ore", SoundType.GLASS, 0, 8, 16), NIOBIUM_ORE = ore("niobium_ore", SoundType.GLASS, 0, 9, 18), YTTRIUM_ORE = ore("yttrium_ore", SoundType.STONE, 0, 9, 18), SCANDIUM_ORE = ore("scandium_ore", SoundType.GLASS, 0, 10, 20), VANADIUM_ORE = ore("vanadium_ore", SoundType.DEEPSLATE, 0, 10, 20);
    public static final DeferredBlock<Geyser> CRYO_GEYSER = block("cryo_geyser", () -> new Geyser(false, stone(MapColor.COLOR_LIGHT_BLUE, 3).sound(SoundType.GLASS).lightLevel(s -> 7))), NITROGEN_GEYSER = block("nitrogen_geyser", () -> new Geyser(true, stone(MapColor.COLOR_PINK, 3).sound(SoundType.GLASS).lightLevel(s -> 4)));
    public static final DeferredBlock<Machine> GEYSER_STATION = machine("geyser_station", Machine.Kind.GEYSER), CATCHER = machine("diamond_catcher", Machine.Kind.CATCHER), FIELD_GENERATOR = machine("field_generator", Machine.Kind.MAGNET), COLLIDER = machine("particle_collider", Machine.Kind.COLLIDER), ANNIHILATOR = machine("annihilation_reactor", Machine.Kind.ANNIHILATOR), VAULT = machine("energy_vault", Machine.Kind.VAULT);
    public static final DeferredBlock<Block> CAELIUM_BLOCK = plain("caelium_block", () -> metal(26).lightLevel(s -> 14)), SKYSTEEL_PLATING = plain("skysteel_plating", () -> metal(18)), SKYSTEEL_PANEL = plain("skysteel_panel", () -> metal(17).lightLevel(s -> 8)), NEPTUNIUM_BLOCK = plain("neptunium_block", () -> metal(30).lightLevel(s -> 15)), ABYSSAL_PLATING = plain("abyssal_plating", () -> metal(20));
    // ---------------------------------------------------------------- острова ледяных гигантов и пояс Койпера
    public static final DeferredBlock<Block> CLATHRATE_ICE = ice("clathrate_ice", 1.8f), WIND_ICE = ice("wind_ice", 1.8f);
    public static final DeferredBlock<Isles.Crystal> STORM_CRYSTAL = block("storm_crystal", () -> new Isles.Crystal(BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noOcclusion().requiresCorrectToolForDrops().strength(1.2f, 3).sound(SoundType.AMETHYST_CLUSTER).randomTicks().lightLevel(s -> 3 + 3 * s.getValue(Isles.Crystal.AGE)).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> PLUTO_ICE = ice("pluto_ice", 2.2f), PLUTO_THOLIN = dust("pluto_tholin", MapColor.TERRACOTTA_BROWN), NITROGEN_ICE = ice("nitrogen_ice", 1.2f), BLADE_ICE = ice("blade_ice", 1.8f), CHARON_ICE = ice("charon_ice", 2.4f), CHARON_DUST = dust("charon_dust", MapColor.STONE), MORDOR_THOLIN = dust("mordor_tholin", MapColor.TERRACOTTA_RED);
    public static final DeferredBlock<Block> HAUMEA_ICE = ice("haumea_ice", 2.2f), HAUMEA_FROST = dust("haumea_frost", MapColor.SNOW), HAUMEA_RED = dust("haumea_red", MapColor.TERRACOTTA_RED), HAUMEA_CRYSTAL = block("haumea_crystal", () -> new net.minecraft.world.level.block.HalfTransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).requiresCorrectToolForDrops().strength(1.6f, 4).sound(SoundType.AMETHYST).noOcclusion().isViewBlocking((s, l, p) -> false).lightLevel(s -> 5)));
    public static final DeferredBlock<Block> MAKEMAKE_ICE = ice("makemake_ice", 2.0f), METHANE_PEBBLES = dust("methane_pebbles", MapColor.TERRACOTTA_ORANGE), MAKEMAKE_TAR = plain("makemake_tar", () -> stone(MapColor.TERRACOTTA_BLACK, 1.4f).sound(SoundType.MUD_BRICKS)), ERIS_ICE = ice("eris_ice", 2.4f), ERIS_SNOW = dust("eris_snow", MapColor.SNOW), ERIS_DEEP_ICE = plain("eris_deep_ice", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).requiresCorrectToolForDrops().strength(2.4f).friction(0.98f).sound(SoundType.GLASS).lightLevel(s -> 4));
    public static final DeferredBlock<Block> PLUTONIUM_ORE = ore("plutonium_ore", SoundType.GLASS, 5, 11, 22), CESIUM_ORE = ore("cesium_ore", SoundType.GLASS, 0, 11, 22), LUTETIUM_ORE = ore("lutetium_ore", SoundType.GLASS, 0, 12, 24), SELENIUM_ORE = ore("selenium_ore", SoundType.GLASS, 0, 12, 24), HOLMIUM_ORE = ore("holmium_ore", SoundType.GLASS, 0, 13, 26);
    public static final DeferredBlock<Machine> RELIC_DRILL = machine("relic_drill", Machine.Kind.RELIC);
    public static final DeferredBlock<Block> ABYSSAL_PANEL = plain("abyssal_panel", () -> metal(19).lightLevel(s -> 8)), DAWN_PLATING = plain("dawn_plating", () -> metal(24)), DAWN_PANEL = plain("dawn_panel", () -> metal(23).lightLevel(s -> 10)), DAWN_BLOCK = plain("dawn_block", () -> metal(34).lightLevel(s -> 15));
    // ---------------------------------------------------------------- 10.0.0: электроника, большой верстак, станция, добытчики
    public static final DeferredBlock<Machine> WIRE_MILL = machine("wire_mill", Machine.Kind.WIRE), LITHOGRAPH = machine("lithograph", Machine.Kind.LITHO), SOLDER_STATION = machine("solder_station", Machine.Kind.SOLDER), ORBITAL_LAB = machine("orbital_lab", Machine.Kind.ZEROG), POWER_NODE = machine("power_node", Machine.Kind.NODE);
    public static final DeferredBlock<Grand.Table> GRAND_TABLE = block("grand_table", () -> new Grand.Table(metal(4).noOcclusion().lightLevel(s -> 6)));
    public static final DeferredBlock<Miner> MINER_DOCK = block("miner_dock", () -> new Miner(metal(4).noOcclusion().lightLevel(s -> 5)));
    public static final DeferredBlock<Outpost.Yard> STATION_YARD = block("station_yard", () -> new Outpost.Yard(metal(5).noOcclusion().lightLevel(s -> 5)));
    public static final DeferredBlock<Outpost.Console> STATION_CONSOLE = block("station_console", () -> new Outpost.Console(metal(5).noOcclusion().lightLevel(s -> 9)));
    public static final DeferredBlock<Block> STATION_SOLAR = plain("station_solar", () -> metal(3).lightLevel(s -> 2));
    public static final DeferredBlock<Story> EXPEDITION_LOG = block("expedition_log", () -> new Story(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.4f).sound(SoundType.COPPER).noCollission().lightLevel(s -> 7).noLootTable().pushReaction(PushReaction.BLOCK)));
    /** Концовка: ложе в ране Земли, пять якорей и огурцы Тараса. */
    public static final DeferredBlock<Ending.Cradle> EARTH_CRADLE = block("earth_cradle", () -> new Ending.Cradle(metal(9).strength(-1, 3600000).noLootTable().noOcclusion().lightLevel(s -> s.getValue(Ending.Cradle.FULL) ? 15 : 6)));
    public static final DeferredBlock<Ending.Anchor> EARTH_ANCHOR = block("earth_anchor", () -> new Ending.Anchor(metal(9).strength(-1, 3600000).noLootTable().noOcclusion().lightLevel(s -> s.getValue(Ending.Anchor.LIT) ? 15 : 5)));
    public static final DeferredBlock<Cucumber> CUCUMBER = BLOCKS.register("cucumbers", () -> new Cucumber(plant(0).randomTicks()));
    public static final DeferredItem<Item> CUCUMBER_FRUIT = ITEMS.register("cucumber", () -> new net.minecraft.world.item.ItemNameBlockItem(CUCUMBER.get(), new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build())));
    public static final DeferredBlock<SystemCore> SYSTEM_CORE = block("system_core", () -> new SystemCore(metal(30).noOcclusion().lightLevel(s -> 15)));
    // промышленность Сатурна
    public static final DeferredBlock<Machine> CONDENSER = machine("helium_condenser", Machine.Kind.CONDENSER), PUMP = machine("methane_pump", Machine.Kind.PUMP), RING_DOCK = machine("ring_harvester", Machine.Kind.RINGS), SINTER = machine("ring_kiln", Machine.Kind.SINTER), CASCADE = machine("quantum_cascade", Machine.Kind.CASCADE);
    public static final DeferredBlock<Block> KRONIUM_BLOCK = plain("kronium_block", () -> metal(22).lightLevel(s -> 14)), RING_CERAMIC_BLOCK = plain("ring_ceramic_block", () -> metal(14).lightLevel(s -> 4)), KRONIAN_PLATING = plain("kronian_plating", () -> metal(15)), KRONIAN_PANEL = plain("kronian_panel", () -> metal(14).lightLevel(s -> 7));
    /** Связь между базами и маяк из контракта. */
    public static final DeferredBlock<Hub.Terminal> TERMINAL = block("relay_terminal", () -> new Hub.Terminal(metal(3).lightLevel(s -> 7)));
    public static final DeferredBlock<Hub.Beacon> BEACON = block("relay_beacon", () -> new Hub.Beacon(metal(3).noOcclusion().lightLevel(s -> s.getValue(Hub.Beacon.LIT) ? 15 : 2)));
    public static final DeferredBlock<Block> MERCURY_BRICKS = plain("mercury_bricks", () -> stone(MapColor.TERRACOTTA_LIGHT_GRAY, 2.6f));
    public static final DeferredBlock<Block> POLISHED_MERCURY = plain("polished_mercury_basalt", () -> stone(MapColor.COLOR_BLACK, 2.8f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> SOLAR_BLOCK = plain("solar_steel_block", () -> metal(12));
    public static final DeferredBlock<Block> SOLAR_PLATING = plain("solar_steel_plating", () -> metal(10));
    public static final DeferredBlock<Block> SOLAR_PANEL_BLOCK = plain("solar_steel_panel", () -> metal(9));
    public static final DeferredBlock<Block> STELLAR_BLOCK = plain("stellar_block", () -> metal(14).lightLevel(s -> 15));
    public static final DeferredBlock<Block> DIAMOND_GLASS = block("diamond_glass", () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).requiresCorrectToolForDrops().strength(8, 200).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<Machine> CLIMATE = machine("climate_module", Machine.Kind.CLIMATE);
    public static final DeferredBlock<Block> HELIOSTAT = plain("heliostat", () -> metal(3).noOcclusion());
    public static final DeferredBlock<Machine> SOLAR_FORGE = machine("solar_forge", Machine.Kind.FORGE);
    // ---------------------------------------------------------------- третий уровень
    public static final DeferredBlock<Block> REFRACTORY_BLOCK = plain("refractory_block", () -> metal(10));
    public static final DeferredBlock<Block> REFRACTORY_PLATING = plain("refractory_plating", () -> metal(8));
    public static final DeferredBlock<Block> REFRACTORY_PANEL = plain("refractory_panel", () -> metal(7));
    public static final DeferredBlock<Block> TUNGSTEN_PANEL = plain("tungsten_panel", () -> metal(6));
    public static final DeferredBlock<Block> BISMUTH_PANEL = plain("bismuth_panel", () -> metal(5).lightLevel(s -> 6));
    public static final DeferredBlock<Block> EMBER_BLOCK = plain("ember_crystal_block", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(4, 12).sound(SoundType.AMETHYST).lightLevel(s -> 15));
    /** Ловит и тот свет, что проходит сквозь облака и бурю. */
    public static final DeferredBlock<Machine> SOLAR_3 = machine("bismuth_solar_panel", Machine.Kind.SOLAR, 3);
    /** Панели остальных уровней: второй, а дальше с четвёртого по девятый. */
    public static final List<DeferredBlock<Machine>> SOLARS = java.util.stream.IntStream.of(2, 4, 5, 6, 7, 8, 9).mapToObj(n -> machine("solar_panel_" + n, Machine.Kind.SOLAR, n)).toList();
    /** Синтезаторы руд: станок уровня n делает руду уровня n - 1. */
    public static final List<DeferredBlock<Machine>> SYNTHS = java.util.stream.IntStream.rangeClosed(2, 9).mapToObj(n -> machine("ore_synthesizer_" + n, Machine.Kind.ORES, n)).toList();
    public static final DeferredBlock<Machine> MECH_FORGE = machine("mechanical_forge", Machine.Kind.MECH);
    public static final DeferredBlock<Lift> LIFT = BLOCKS.register("gravity_lift", () -> new Lift(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).noCollission().noOcclusion().replaceable().strength(-1, 3600000).noLootTable().sound(SoundType.AMETHYST).lightLevel(s -> s.getValue(Lift.BEAM) ? 9 : 12).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> BISMUTH_BLOCK = plain("bismuth_block", () -> metal(4).sound(SoundType.AMETHYST));
    public static final DeferredBlock<Flight.Cockpit> COCKPIT = block("flight_console", () -> new Flight.Cockpit(metal(4).noOcclusion().lightLevel(s -> 9).noLootTable()));
    public static final DeferredBlock<Base.Monitor> MONITOR = block("base_monitor", () -> new Base.Monitor(metal(3).lightLevel(s -> 7)));
    public static final DeferredBlock<Seismograph> SEISMOGRAPH = block("seismograph", () -> new Seismograph(metal(2).noOcclusion().lightLevel(s -> s.getValue(Seismograph.POWERED) ? 9 : 2)));
    public static final DeferredBlock<Static.Rod> ROD = block("grounding_rod", () -> new Static.Rod(metal(2).noOcclusion()));
    public static final DeferredBlock<Base.PressureDoor> PRESSURE_DOOR = BLOCKS.register("pressure_door", () -> new Base.PressureDoor(metal(3).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<Item> PRESSURE_DOOR_ITEM = ITEMS.register("pressure_door", () -> new DoubleHighBlockItem(PRESSURE_DOOR.get(), new Item.Properties()));
    /** Беспилотник для грузовых площадок. */
    public static final DeferredItem<Item> CARGO_ROCKET = ITEMS.register("cargo_rocket", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()) {
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.cargo_rocket.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });
    public static final DeferredItem<Item> EXPEDITION_JOURNAL = ITEMS.register("expedition_journal", () -> new Journal.Book(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()));
    /** Сложенный кусок купола: из таких собирают складные купола. */
    public static final DeferredItem<Item> HULL_SECTION = told("hull_section", new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> TUNGSTEN_SECTION = told("tungsten_section", new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).fireResistant());

    /** Предмет без поведения, но с пояснением. */
    private static DeferredItem<Item> told(String name, Item.Properties properties) {
        return ITEMS.register(name, () -> new Item(properties) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> lines, net.minecraft.world.item.TooltipFlag flag) {
                lines.add(Component.translatable("item.pocketsun." + name + ".tip").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        });
    }

    public static final DeferredItem<Item> DOME_KIT = ITEMS.register("dome_kit", () -> new Base.Packed(Base.Kit.HABITAT, new Item.Properties().stacksTo(4).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> GREENHOUSE_KIT = ITEMS.register("greenhouse_kit", () -> new Base.Packed(Base.Kit.GREENHOUSE, new Item.Properties().stacksTo(4).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> TUNNEL_KIT = ITEMS.register("tunnel_kit", () -> new Base.Packed(Base.Kit.TUNNEL, new Item.Properties().stacksTo(16)));
    /** Купол из вольфрама: единственный, который выдерживает Венеру. */
    public static final DeferredItem<Item> VAULT_KIT = ITEMS.register("vault_kit", () -> new Base.Packed(Base.Kit.VAULT, new Item.Properties().stacksTo(4).rarity(Rarity.RARE).fireResistant()));
    /** Бункер: готовая комната под камнем, единственный дом на Меркурии. */
    public static final DeferredItem<Item> BUNKER_KIT = ITEMS.register("bunker_kit", () -> new Base.Packed(Base.Kit.BUNKER, new Item.Properties().stacksTo(4).rarity(Rarity.RARE).fireResistant()));
    public static final DeferredItem<Item> DEPTH_CRYSTAL = ITEMS.register("depth_crystal", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredBlock<Cable> CABLE = block("cable", () -> new Cable(metal(1).noOcclusion())), SUPER_CABLE = block("super_cable", () -> new Cable(Cable.SUPER, metal(2).noOcclusion().lightLevel(s -> 3)));
    public static final DeferredBlock<Block> FRAME = plain("machine_frame", () -> metal(3));
    public static final DeferredBlock<Block> FACTORY = plain("titanium_factory_block", () -> metal(4));
    public static final DeferredBlock<Block> PANEL = plain("titanium_panel", () -> metal(4));
    public static final DeferredBlock<Block> HAZARD = plain("hazard_panel", () -> metal(3));
    public static final DeferredBlock<Block> SHELL = plain("rocket_shell", () -> metal(4));
    public static final DeferredBlock<Block> CHISELED = plain("chiseled_mars_stone", () -> stone(MapColor.TERRACOTTA_ORANGE, 2));
    public static final DeferredBlock<RotatedPillarBlock> PILLAR = block("titanium_pillar", () -> new RotatedPillarBlock(metal(4)));
    public static final DeferredBlock<RotatedPillarBlock> GLOW_PILLAR = block("glowing_pillar", () -> new RotatedPillarBlock(metal(4).lightLevel(s -> 13)));
    public static final DeferredBlock<RotatedPillarBlock> STONE_PILLAR = block("mars_pillar", () -> new RotatedPillarBlock(stone(MapColor.TERRACOTTA_ORANGE, 2)));
    public static final DeferredBlock<Block> LAUNCH_PAD = block("launch_pad", () -> new MarsBlocks.Pad(metal(3)));

    public static final DeferredBlock<RocketConsole> CONSOLE = block("rocket_console", () -> new RocketConsole(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(-1, 3600000).sound(SoundType.COPPER).lightLevel(s -> 8).noLootTable()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Machine.Entity>> MACHINE_ENTITY =
            BLOCK_ENTITIES.register("machine", () -> BlockEntityType.Builder.of(Machine.Entity::new, java.util.stream.Stream.of(SOLARS.stream(), SYNTHS.stream(), java.util.stream.Stream.of(MECH_FORGE, WIRE_MILL, LITHOGRAPH, SOLDER_STATION, ORBITAL_LAB, POWER_NODE, GENERATOR, SOLAR, SOLAR_3, COMBUSTION, COMPRESSOR, REFINERY, BATTERY, GROW_LAMP, DRILL, SABATIER, PACKER, WIND_TURBINE, THERMO, COOLER, ACID_COLLECTOR, SOLAR_FORGE, CLIMATE, SCOOP, SEPARATOR, HPRESS, CRYOSTAT, PLASMA_FURNACE, SYNTHESIZER, FUSION, LASER, TELESCOPE, CONDENSER, PUMP, RING_DOCK, SINTER, CASCADE, GEYSER_STATION, CATCHER, FIELD_GENERATOR, COLLIDER, ANNIHILATOR, VAULT, RELIC_DRILL)).flatMap(x -> x).map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Grand.Entity>> GRAND_ENTITY = BLOCK_ENTITIES.register("grand_table", () -> BlockEntityType.Builder.of(Grand.Entity::new, GRAND_TABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Miner.Entity>> MINER_ENTITY = BLOCK_ENTITIES.register("miner_dock", () -> BlockEntityType.Builder.of(Miner.Entity::new, MINER_DOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Outpost.YardEntity>> YARD_ENTITY = BLOCK_ENTITIES.register("station_yard", () -> BlockEntityType.Builder.of(Outpost.YardEntity::new, STATION_YARD.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<Grand.Menu>> GRAND_MENU = MENUS.register("grand_table", () -> IMenuTypeExtension.create(Grand.Menu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<Miner.Menu>> MINER_MENU = MENUS.register("miner_dock", () -> IMenuTypeExtension.create(Miner.Menu::new));
    private static final DeferredRegister<net.minecraft.world.item.crafting.RecipeType<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_TYPE, PocketSun.ID);
    private static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, PocketSun.ID);
    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<Grand.Recipe>> GRAND_RECIPE = RECIPES.register("grand", () -> net.minecraft.world.item.crafting.RecipeType.simple(id("grand")));
    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, Grand.Serializer> GRAND_SERIALIZER = SERIALIZERS.register("grand", Grand.Serializer::new);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Geyser.Vent>> GEYSER_ENTITY = BLOCK_ENTITIES.register("geyser", () -> BlockEntityType.Builder.of(Geyser.Vent::new, CRYO_GEYSER.get(), NITROGEN_GEYSER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SystemCore.Entity>> SYSTEM_CORE_ENTITY = BLOCK_ENTITIES.register("system_core", () -> BlockEntityType.Builder.of(SystemCore.Entity::new, SYSTEM_CORE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WeatherStation.Entity>> STATION_ENTITY =
            BLOCK_ENTITIES.register("weather_station", () -> BlockEntityType.Builder.of(WeatherStation.Entity::new, STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Titan.Entity>> TITAN_ENTITY =
            BLOCK_ENTITIES.register("titan", () -> BlockEntityType.Builder.of(Titan.Entity::new, GREENHOUSE_CORE.get(), MIRROR_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Seismograph.Entity>> SEISMOGRAPH_ENTITY =
            BLOCK_ENTITIES.register("seismograph", () -> BlockEntityType.Builder.of(Seismograph.Entity::new, SEISMOGRAPH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Cable.Entity>> CABLE_ENTITY =
            BLOCK_ENTITIES.register("cable", () -> BlockEntityType.Builder.of(Cable.Entity::new, CABLE.get(), SUPER_CABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Cargo.Entity>> CARGO_ENTITY =
            BLOCK_ENTITIES.register("cargo_dock", () -> BlockEntityType.Builder.of(Cargo.Entity::new, CARGO_DOCK.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<Cargo.Menu>> CARGO_MENU = MENUS.register("cargo_dock", () -> IMenuTypeExtension.create(Cargo.Menu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MACHINE_MENU = MENUS.register("machine", () -> IMenuTypeExtension.create(MachineMenu::new));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Static.Entity>> ROD_ENTITY =
            BLOCK_ENTITIES.register("grounding_rod", () -> BlockEntityType.Builder.of(Static.Entity::new, ROD.get()).build(null));

    static {
        // кислородные генераторы из версии 2.0.0
        BLOCK_ENTITIES.addAlias(id("oxygen_generator"), id("machine"));
    }

    // ---------------------------------------------------------------- семейства: ступени, плиты, стены
    public static final DeferredBlock<Block> BASALT_BRICKS = plain("basalt_bricks", () -> stone(MapColor.TERRACOTTA_BLACK, 2.4f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> POLISHED_BASALT = plain("polished_mars_basalt", () -> stone(MapColor.TERRACOTTA_BLACK, 2.4f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> OCHRE_BRICKS = plain("ochre_bricks", () -> stone(MapColor.TERRACOTTA_YELLOW, 2));
    public static final DeferredBlock<Block> PALE_BRICKS = plain("pale_bricks", () -> stone(MapColor.TERRACOTTA_WHITE, 2));
    public static final DeferredBlock<Block> SALT_BRICKS = plain("salt_bricks", () -> stone(MapColor.QUARTZ, 1.5f).sound(SoundType.CALCITE));
    public static final DeferredBlock<Block> ICE_BRICKS = plain("ice_bricks", () -> stone(MapColor.ICE, 1.2f).sound(SoundType.GLASS).friction(0.96f));
    public static final DeferredBlock<Block> CRACKED_BRICKS = plain("cracked_mars_bricks", () -> stone(MapColor.TERRACOTTA_RED, 2));
    public static final DeferredBlock<Block> MOSSY_BRICKS = plain("mossy_mars_bricks", () -> stone(MapColor.WARPED_NYLIUM, 2));
    public static final DeferredBlock<Block> HULL_TILES = plain("hull_tiles", () -> metal(3));

    /** Регистрирует недостающие формы блока. Имя без окончания множественного числа: mars_bricks - mars_brick_wall. */
    private static void family(String stem, DeferredBlock<Block> base, boolean stairs, boolean slab, boolean wall) {
        if (stairs) block(stem + "_stairs", () -> new StairBlock(base.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(base.get())));
        if (slab) block(stem + "_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(base.get())));
        if (wall) block(stem + "_wall", () -> new net.minecraft.world.level.block.WallBlock(BlockBehaviour.Properties.ofFullCopy(base.get()).forceSolidOn()));
    }

    static {
        for (DeferredBlock<Block> base : List.of(STONE, COBBLE, BASALT, OCHRE, PALE, POLISHED, ANCIENT_METAL, ANCIENT_TILE, PLATING, PANEL, CRACKED_SUN_BRICK, BASALT_BRICKS, POLISHED_BASALT, OCHRE_BRICKS, PALE_BRICKS, SALT_BRICKS, ICE_BRICKS, CRACKED_BRICKS, MOSSY_BRICKS, HULL_TILES)) {
            String name = base.getId().getPath();
            family(name.endsWith("bricks") || name.endsWith("tiles") ? name.substring(0, name.length() - 1) : name, base, true, true, true);
        }
        for (DeferredBlock<Block> base : List.of(VENUS_ROCK, VENUS_BRICKS, TESSERA_BRICKS, POLISHED_VENUS_BASALT, TUNGSTEN_PLATING, REFRACTORY_PLATING, REFRACTORY_PANEL, MERCURY_BRICKS, POLISHED_MERCURY, SOLAR_PLATING, JOVIAN_PLATING, KRONIAN_PLATING, SKYSTEEL_PLATING, ABYSSAL_PLATING, DAWN_PLATING)) family(base.getId().getPath().endsWith("bricks") ? base.getId().getPath().substring(0, base.getId().getPath().length() - 1) : base.getId().getPath(), base, true, true, true);
        family("mars_brick", BRICKS, false, false, true);
        family("hull", HULL, false, false, true);
        family("sun_brick", SUN_BRICK, false, true, true);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyTable.Entity>> TABLE_ENTITY =
            BLOCK_ENTITIES.register("assembly_table", () -> BlockEntityType.Builder.of(AssemblyTable.Entity::new, ASSEMBLY_TABLE.get()).build(null));

    // ---------------------------------------------------------------- существа
    public static final DeferredHolder<EntityType<?>, EntityType<IceDecor.Comb>> COMB_JELLY = ENTITIES.register("comb_jelly", () -> EntityType.Builder.<IceDecor.Comb>of(IceDecor.Comb::new, MobCategory.WATER_AMBIENT).sized(0.6f, 0.9f).clientTrackingRange(8).build("comb_jelly"));
    /** Подземный мир Титана. */
    public static final DeferredHolder<EntityType<?>, EntityType<TitanLife.Jelly>> LUMEN_JELLY_MOB = ENTITIES.register("lumen_jelly", () -> EntityType.Builder.<TitanLife.Jelly>of(TitanLife.Jelly::new, MobCategory.AMBIENT).sized(0.9f, 1.1f).clientTrackingRange(10).build("lumen_jelly"));
    public static final DeferredHolder<EntityType<?>, EntityType<TitanLife.Shellback>> SHELLBACK = ENTITIES.register("shellback", () -> EntityType.Builder.<TitanLife.Shellback>of(TitanLife.Shellback::new, MobCategory.CREATURE).sized(1.7f, 1.5f).clientTrackingRange(10).build("shellback"));
    public static final DeferredHolder<EntityType<?>, EntityType<TitanLife.Skitter>> SKITTER = ENTITIES.register("skitter", () -> EntityType.Builder.<TitanLife.Skitter>of(TitanLife.Skitter::new, MobCategory.AMBIENT).sized(0.6f, 0.45f).clientTrackingRange(8).build("skitter"));
    public static final DeferredHolder<EntityType<?>, EntityType<TitanLife.Stalker>> STALKER = ENTITIES.register("cave_stalker", () -> EntityType.Builder.<TitanLife.Stalker>of(TitanLife.Stalker::new, MobCategory.MONSTER).sized(1.3f, 1.5f).clientTrackingRange(10).build("cave_stalker"));
    public static final DeferredHolder<EntityType<?>, EntityType<TitanLife.Glimfish>> GLIMFISH = ENTITIES.register("glimfish", () -> EntityType.Builder.<TitanLife.Glimfish>of(TitanLife.Glimfish::new, MobCategory.WATER_AMBIENT).sized(0.5f, 0.4f).clientTrackingRange(6).build("glimfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<TitanLife.Leviathan>> LEVIATHAN = ENTITIES.register("leviathan", () -> EntityType.Builder.<TitanLife.Leviathan>of(TitanLife.Leviathan::new, MobCategory.WATER_CREATURE).sized(3.0f, 1.8f).clientTrackingRange(16).build("leviathan"));
    public static final DeferredHolder<EntityType<?>, EntityType<TitanLife.Tube>> TUBE_WORM = ENTITIES.register("tube_worm", () -> EntityType.Builder.<TitanLife.Tube>of(TitanLife.Tube::new, MobCategory.AMBIENT).sized(0.6f, 1.7f).clientTrackingRange(8).build("tube_worm"));
    /** Ледяная тихоходка: та же, что на Марсе, но вдвое меньше и живёт в гротах Ганимеда и Каллисто. */
    public static final DeferredHolder<EntityType<?>, EntityType<Wild.Tardigrade>> ICE_TARDIGRADE = ENTITIES.register("ice_tardigrade", () -> EntityType.Builder.<Wild.Tardigrade>of(Wild.Tardigrade::new, MobCategory.AMBIENT).sized(0.8f, 0.65f).fireImmune().clientTrackingRange(8).build("ice_tardigrade"));
    public static final DeferredHolder<EntityType<?>, EntityType<MarsLife.Hopper>> HOPPER = ENTITIES.register("rust_hopper", () -> EntityType.Builder.<MarsLife.Hopper>of(MarsLife.Hopper::new, MobCategory.CREATURE).sized(0.6f, 0.75f).clientTrackingRange(8).build("rust_hopper"));
    public static final DeferredHolder<EntityType<?>, EntityType<MarsLife.Ray>> RAY = ENTITIES.register("dust_ray", () -> EntityType.Builder.<MarsLife.Ray>of(MarsLife.Ray::new, MobCategory.CREATURE).sized(1.4f, 0.6f).clientTrackingRange(10).build("dust_ray"));
    public static final DeferredHolder<EntityType<?>, EntityType<MarsLife.Crab>> CRAB = ENTITIES.register("rock_crab", () -> EntityType.Builder.<MarsLife.Crab>of(MarsLife.Crab::new, MobCategory.MONSTER).sized(1.1f, 0.9f).clientTrackingRange(8).build("rock_crab"));
    public static final DeferredHolder<EntityType<?>, EntityType<MarsLife.Worm>> WORM = ENTITIES.register("sand_worm", () -> EntityType.Builder.<MarsLife.Worm>of(MarsLife.Worm::new, MobCategory.MONSTER).sized(1.1f, 2.3f).clientTrackingRange(10).updateInterval(2).build("sand_worm"));
    public static final DeferredHolder<EntityType<?>, EntityType<MarsLife.Wisp>> WISP = ENTITIES.register("shard_wisp", () -> EntityType.Builder.<MarsLife.Wisp>of(MarsLife.Wisp::new, MobCategory.MONSTER).sized(0.6f, 0.8f).fireImmune().clientTrackingRange(8).build("shard_wisp"));
    public static final DeferredHolder<EntityType<?>, EntityType<Wild.Tardigrade>> TARDIGRADE = ENTITIES.register("tardigrade", () -> EntityType.Builder.<Wild.Tardigrade>of(Wild.Tardigrade::new, MobCategory.AMBIENT).sized(1.4f, 1.1f).fireImmune().clientTrackingRange(8).build("tardigrade"));
    public static final DeferredHolder<EntityType<?>, EntityType<Wild.SiliconWorm>> SILICON_WORM = ENTITIES.register("silicon_worm", () -> EntityType.Builder.<Wild.SiliconWorm>of(Wild.SiliconWorm::new, MobCategory.MONSTER).sized(1.1f, 0.8f).fireImmune().clientTrackingRange(8).build("silicon_worm"));
    public static final DeferredHolder<EntityType<?>, EntityType<MarsMobs.Crawler>> CRAWLER = ENTITIES.register("dust_crawler", () -> EntityType.Builder.<MarsMobs.Crawler>of(MarsMobs.Crawler::new, MobCategory.MONSTER).sized(1.4f, 0.9f).eyeHeight(0.65f).clientTrackingRange(8).build("dust_crawler"));
    public static final DeferredHolder<EntityType<?>, EntityType<MarsMobs.Sentinel>> SENTINEL = ENTITIES.register("sentinel", () -> EntityType.Builder.<MarsMobs.Sentinel>of(MarsMobs.Sentinel::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.74f).clientTrackingRange(8).build("sentinel"));
    public static final DeferredHolder<EntityType<?>, EntityType<Martian>> MARTIAN = ENTITIES.register("martian", () -> EntityType.Builder.<Martian>of(Martian::new, MobCategory.MISC).sized(0.6f, 2.05f).eyeHeight(1.75f).clientTrackingRange(10).build("martian"));
    public static final DeferredHolder<EntityType<?>, EntityType<Ending.Friend>> CREWMATE = ENTITIES.register("crewmate", () -> EntityType.Builder.<Ending.Friend>of(Ending.Friend::new, MobCategory.MISC).sized(0.6f, 1.3f).eyeHeight(1.1f).clientTrackingRange(10).fireImmune().build("crewmate"));
    public static final DeferredItem<Item> MARTIAN_EGG = ITEMS.register("martian_spawn_egg", () -> new DeferredSpawnEggItem(MARTIAN, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<Item> FRIEND = ITEMS.register("friend_seal", () -> new MarsItems.Find(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final EnumMap<Rover.Kind, DeferredHolder<EntityType<?>, EntityType<Rover>>> ROVERS = new EnumMap<>(Rover.Kind.class);
    public static final EnumMap<Rover.Kind, DeferredItem<Item>> ROVER_ITEMS = new EnumMap<>(Rover.Kind.class);

    static {
        for (Rover.Kind kind : Rover.Kind.values()) {
            ROVERS.put(kind, ENTITIES.register(kind.id, () -> EntityType.Builder.<Rover>of((type, level) -> new Rover(type, level, kind), MobCategory.MISC)
                    .sized(kind.width, kind.height).passengerAttachments(0.95f).clientTrackingRange(10).fireImmune().build(kind.id)));
            ROVER_ITEMS.put(kind, ITEMS.register(kind.id, () -> new Rover.Packed(kind, new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant())));
        }
    }

    public static final DeferredHolder<EntityType<?>, EntityType<Maglev.Car>> ENGINE_CAR = ENTITIES.register("maglev_engine", () -> EntityType.Builder.<Maglev.Car>of((type, level) -> new Maglev.Car(type, level, true), MobCategory.MISC).sized(1.7f, 1.0f).clientTrackingRange(12).updateInterval(1).fireImmune().build("maglev_engine"));
    public static final DeferredHolder<EntityType<?>, EntityType<Maglev.Car>> CARGO_CAR = ENTITIES.register("maglev_cargo", () -> EntityType.Builder.<Maglev.Car>of((type, level) -> new Maglev.Car(type, level, false), MobCategory.MISC).sized(1.7f, 1.2f).clientTrackingRange(12).updateInterval(1).fireImmune().build("maglev_cargo"));
    public static final DeferredHolder<EntityType<?>, EntityType<Flight.Ship>> SHIP = ENTITIES.register("rocket_ship", () -> EntityType.Builder.<Flight.Ship>of(Flight.Ship::new, MobCategory.MISC).sized(6, 24).clientTrackingRange(20).updateInterval(1).fireImmune().noSave().noSummon().build("rocket_ship"));
    public static final DeferredHolder<EntityType<?>, EntityType<Meteor>> METEOR = ENTITIES.register("earth_meteor", () -> EntityType.Builder.<Meteor>of(Meteor::new, MobCategory.MISC).sized(3, 3).clientTrackingRange(16).updateInterval(2).fireImmune().noSummon().build("earth_meteor"));

    // ---------------------------------------------------------------- предметы
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TABLET_NUMBER = COMPONENTS.register("tablet", () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RECORD_NUMBER = COMPONENTS.register("record", () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final DeferredItem<Item> EARTH_RECORD = ITEMS.register("earth_record", () -> new MarsItems.EarthRecord(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> OXYFRUIT = ITEMS.register("oxyfruit", () -> new MarsItems.OxyFruit(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.5f).alwaysEdible().build())));
    public static final DeferredItem<Item> DATA_CRYSTAL = ITEMS.register("data_crystal", () -> new MarsItems.Find(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> SUN_IDOL = ITEMS.register("sun_idol", () -> new MarsItems.Find(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> CLAY_DOLL = ITEMS.register("clay_doll", () -> new MarsItems.Find(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> ANCIENT_COIN = ITEMS.register("ancient_coin", () -> new MarsItems.Find(new Item.Properties()));
    public static final DeferredItem<Item> BREATH_AMULET = ITEMS.register("breath_amulet", () -> new MarsItems.Find(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<Item> SEAL_KEY = ITEMS.register("seal_key", () -> new MarsItems.Find(new Item.Properties().stacksTo(16).rarity(Rarity.RARE).fireResistant()));
    public static final DeferredItem<Item> ROVER_WHEEL = ITEMS.registerSimpleItem("rover_wheel");
    public static final DeferredItem<Item> ROVER_CHASSIS = ITEMS.registerSimpleItem("rover_chassis");
    public static final DeferredItem<Item> ROVER_BATTERY = ITEMS.registerSimpleItem("rover_battery");
    public static final DeferredItem<Item> ROVER_CORE = ITEMS.registerSimpleItem("rover_core");
    public static final DeferredItem<Item> CAMERA_MAST = ITEMS.registerSimpleItem("camera_mast");
    public static final DeferredItem<Item> DRILL_HEAD = ITEMS.registerSimpleItem("drill_head");
    public static final DeferredItem<Item> SOLAR_WING = ITEMS.registerSimpleItem("solar_wing");
    public static final DeferredItem<Item> RAW_TITANIUM = ITEMS.registerSimpleItem("raw_titanium");
    public static final DeferredItem<Item> INGOT = ITEMS.registerSimpleItem("titanium_ingot");
    public static final DeferredItem<Item> SULFUR_DUST = ITEMS.registerSimpleItem("sulfur");
    public static final DeferredItem<Item> HELIUM_CRYSTAL = ITEMS.registerSimpleItem("helium_crystal");
    public static final DeferredItem<Item> RAW_NICKEL = ITEMS.registerSimpleItem("raw_nickel");
    public static final DeferredItem<Item> NICKEL = ITEMS.registerSimpleItem("nickel_ingot");
    public static final DeferredItem<Item> RAW_IRIDIUM = ITEMS.register("raw_iridium", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredItem<Item> IRIDIUM = ITEMS.register("iridium_ingot", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredItem<Item> SILICON = ITEMS.registerSimpleItem("silicon");
    public static final DeferredItem<Item> CRYO_GEL = ITEMS.register("cryo_gel", () -> new MarsItems.CryoGel(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(1).saturationModifier(0.1f).alwaysEdible().build())));
    public static final DeferredItem<Item> RAW_TUNGSTEN = ITEMS.registerSimpleItem("raw_tungsten"), TUNGSTEN = ITEMS.register("tungsten_ingot", () -> new Item(new Item.Properties().fireResistant())), RAW_RHENIUM = ITEMS.registerSimpleItem("raw_rhenium"),
            RHENIUM = ITEMS.register("rhenium_ingot", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.UNCOMMON))), RAW_BISMUTH = ITEMS.registerSimpleItem("raw_bismuth"), BISMUTH = ITEMS.registerSimpleItem("bismuth_ingot");
    public static final DeferredItem<Item> TUNGSTEN_PLATE = ITEMS.register("tungsten_plate", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredItem<Item> VENUS_CRYSTAL = ITEMS.register("venus_crystal", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.UNCOMMON)));
    /** Тугоплавкий сплав: без него не построить ракету третьего уровня. */
    public static final DeferredItem<Item> REFRACTORY = ITEMS.register("refractory_ingot", () -> new MarsItems.Find(new Item.Properties().fireResistant().rarity(Rarity.RARE)));
    /** Баллон хладагента: возвращает скафандру две минуты защиты. */
    public static final DeferredItem<Item> COOLANT = ITEMS.register("coolant_cell", () -> new MarsItems.Coolant(new Item.Properties().stacksTo(16)));
    /** Серная кислота из облаков. Из неё же получают воду, а значит, и воздух. */
    public static final DeferredItem<Item> ACID_FLASK = ITEMS.register("acid_flask", () -> new MarsItems.Find(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
    public static final DeferredItem<Item> STRAP = ITEMS.register("grounding_strap", () -> new MarsItems.Find(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> METHANE_CELL = ITEMS.registerSimpleItem("methane_cell");
    public static final DeferredItem<Item> SUPERCONDUCTOR = ITEMS.register("superconductor", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> ORBITAL_MIRROR = ITEMS.register("orbital_mirror", () -> new MarsItems.Find(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> MAGLEV_ENGINE = ITEMS.register("maglev_engine", () -> new Maglev.Packed(true, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> MAGLEV_CARGO = ITEMS.register("maglev_cargo", () -> new Maglev.Packed(false, new Item.Properties().stacksTo(8)));
    public static final DeferredItem<Item> RAW_PHOBOSITE = ITEMS.register("raw_phobosite", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredItem<Item> PHOBOSITE = ITEMS.register("phobosite_ingot", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredItem<Item> PHOBOSITE_PLATE = ITEMS.register("phobosite_plate", () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredItem<Item> DEIMOS_CRYSTAL = ITEMS.register("deimos_crystal", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));
    /** Детали ракеты второго уровня. */
    public static final DeferredItem<Item> FIN_2 = ITEMS.register("phobosite_fin", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> NOSE_2 = ITEMS.register("phobosite_nose_cone", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> FILTER_2 = ITEMS.register("crystal_filter", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> ENGINE_2 = ITEMS.register("crystal_engine", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> TANK_2 = ITEMS.register("crystal_tank", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> CORE_2 = ITEMS.register("deep_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    /** Детали ракеты третьего уровня: всё из металлов Венеры. */
    public static final DeferredItem<Item> REFRACTORY_PLATE = ITEMS.register("refractory_plate", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> FIN_3 = ITEMS.register("refractory_fin", () -> new Item(new Item.Properties().stacksTo(16).fireResistant()));
    public static final DeferredItem<Item> NOSE_3 = ITEMS.register("refractory_nose_cone", () -> new Item(new Item.Properties().stacksTo(16).fireResistant()));
    public static final DeferredItem<Item> FILTER_3 = ITEMS.register("heat_filter", () -> new Item(new Item.Properties().stacksTo(16).fireResistant()));
    public static final DeferredItem<Item> ENGINE_3 = ITEMS.register("rhenium_engine", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE).fireResistant()));
    public static final DeferredItem<Item> TANK_3 = ITEMS.register("refractory_tank", () -> new Item(new Item.Properties().stacksTo(16).fireResistant()));
    public static final DeferredItem<Item> CORE_3 = ITEMS.register("stellar_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    public static final DeferredItem<Item> EMBER_ROD = ITEMS.register("ember_fuel_rod", () -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    /** Металлы Меркурия и детали ракеты четвёртого уровня. */
    public static final DeferredItem<Item> RAW_MAGNESIUM = ITEMS.registerSimpleItem("raw_magnesium"), MAGNESIUM = ITEMS.registerSimpleItem("magnesium_ingot"), RAW_CHROMIUM = ITEMS.registerSimpleItem("raw_chromium"), CHROMIUM = ITEMS.register("chromium_ingot", () -> new Item(new Item.Properties().fireResistant())), GRAPHITE = ITEMS.registerSimpleItem("graphite");
    public static final DeferredItem<Item> RAW_CORE = ITEMS.register("raw_core", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.RARE)));
    /** Плавится только в солнечной кузнице. */
    public static final DeferredItem<Item> SOLAR_STEEL = ITEMS.register("solar_steel_ingot", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.RARE)));
    public static final DeferredItem<Item> STELLAR = ITEMS.register("stellar_alloy", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> SOLAR_PLATE = ITEMS.register("solar_steel_plate", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> FIN_4 = part("stellar_fin"), NOSE_4 = part("stellar_nose_cone"), FILTER_4 = part("vacuum_filter"), ENGINE_4 = part("stellar_engine"), TANK_4 = part("stellar_tank");
    public static final DeferredItem<Item> CORE_4 = ITEMS.register("giant_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    public static final DeferredItem<Item> RAW_PLATINUM = ITEMS.registerSimpleItem("raw_platinum"), PLATINUM = ITEMS.register("platinum_ingot", () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> LIVING_IRON = ITEMS.register("living_iron", () -> new MarsItems.Find(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
    /** Ставится на пульт ракеты: уводит радиационные пояса Юпитера. */
    public static final DeferredItem<Item> MAGNET_SHIELD = ITEMS.register("magnetic_shield", () -> new MarsItems.Find(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> MAGNESIUM_ROD = ITEMS.register("magnesium_fuel_rod", () -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    // ---------------------------------------------------------------- Юпитер и его спутники
    private static DeferredItem<Item> cell(String name, Rarity rarity) {
        return told(name, new Item.Properties().stacksTo(64).fireResistant().rarity(rarity));
    }

    public static final DeferredItem<Item> CYLINDER = ITEMS.registerSimpleItem("gas_cylinder"), JOVIAN_GAS = cell("jovian_gas", Rarity.COMMON), HYDROGEN = cell("hydrogen_cell", Rarity.COMMON), AMMONIA = cell("ammonia_cell", Rarity.COMMON), HELIUM3 = cell("helium3_cell", Rarity.UNCOMMON), CRYOFLUID = cell("cryofluid_cell", Rarity.UNCOMMON),
            METALLIC_HYDROGEN = cell("metallic_hydrogen", Rarity.RARE), CORE_FRAGMENT = cell("core_fragment", Rarity.EPIC), SATURN_CRYSTAL = cell("saturn_crystal", Rarity.EPIC), PLASMA_ROD = cell("plasma_rod", Rarity.RARE), FUSION_ROD = cell("fusion_rod", Rarity.EPIC);
    public static final DeferredItem<Item> RAW_OSMIUM = ITEMS.registerSimpleItem("raw_osmium"), RAW_RHODIUM = ITEMS.registerSimpleItem("raw_rhodium"), RAW_NEODYMIUM = ITEMS.registerSimpleItem("raw_neodymium"), RAW_PALLADIUM = ITEMS.registerSimpleItem("raw_palladium"),
            OSMIUM = metalItem("osmium_ingot", Rarity.UNCOMMON), RHODIUM = metalItem("rhodium_ingot", Rarity.UNCOMMON), NEODYMIUM = metalItem("neodymium_ingot", Rarity.UNCOMMON), PALLADIUM = metalItem("palladium_ingot", Rarity.UNCOMMON),
            GALILEAN = metalItem("galilean_ingot", Rarity.RARE), MAGNET_ALLOY = metalItem("magnet_ingot", Rarity.RARE), JOVIUM = metalItem("jovium_ingot", Rarity.EPIC), GALILEAN_PLATE = metalItem("galilean_plate", Rarity.RARE), MAGNET_COIL = metalItem("magnet_coil", Rarity.RARE);
    public static final DeferredItem<Item> FIN_5 = part("jovian_fin"), NOSE_5 = part("jovian_nose_cone"), FILTER_5 = part("palladium_filter"), ENGINE_5 = part("fusion_engine"), TANK_5 = part("metallic_tank");
    public static final DeferredItem<Item> CORE_5 = ITEMS.register("saturn_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    public static final DeferredItem<Item> PROBE = told("saturn_probe", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    // Уран и Нептун: газ, сверхионный лёд, алмазы бури, жидкий азот, антиматерия
    public static final DeferredItem<Item> URANUS_GAS = cell("uranus_gas", Rarity.COMMON), NEPTUNE_GAS = cell("neptune_gas", Rarity.COMMON), GEYSER_BRINE = cell("geyser_brine", Rarity.UNCOMMON), LIQUID_NITROGEN = cell("liquid_nitrogen_cell", Rarity.UNCOMMON), SUPERIONIC_ICE = cell("superionic_ice", Rarity.RARE), STORM_DIAMOND = cell("storm_diamond", Rarity.RARE),
            CAELIUM_FRAGMENT = cell("caelium_fragment", Rarity.EPIC), NEPTUNIUM_FRAGMENT = cell("neptunium_fragment", Rarity.EPIC), SUPERIONIC_ROD = cell("superionic_rod", Rarity.EPIC), ANTIMATTER = cell("antimatter_cell", Rarity.EPIC), NODULE = cell("sea_nodule", Rarity.COMMON);
    public static final DeferredItem<Item> RAW_GERMANIUM = ITEMS.registerSimpleItem("raw_germanium"), RAW_NIOBIUM = ITEMS.registerSimpleItem("raw_niobium"), RAW_YTTRIUM = ITEMS.registerSimpleItem("raw_yttrium"), RAW_SCANDIUM = ITEMS.registerSimpleItem("raw_scandium"), RAW_VANADIUM = ITEMS.registerSimpleItem("raw_vanadium"),
            GERMANIUM = metalItem("germanium_ingot", Rarity.UNCOMMON), NIOBIUM = metalItem("niobium_ingot", Rarity.UNCOMMON), YTTRIUM = metalItem("yttrium_ingot", Rarity.UNCOMMON), SCANDIUM = metalItem("scandium_ingot", Rarity.UNCOMMON), VANADIUM = metalItem("vanadium_ingot", Rarity.UNCOMMON),
            BIOPOLYMER = metalItem("biopolymer", Rarity.UNCOMMON), CRYOCONDUCTOR = metalItem("cryoconductor_ingot", Rarity.RARE), SKYSTEEL = metalItem("skysteel_ingot", Rarity.RARE), SKYSTEEL_PLATE = metalItem("skysteel_plate", Rarity.RARE), CAELIUM = metalItem("caelium_ingot", Rarity.EPIC), ABYSSAL = metalItem("abyssal_ingot", Rarity.RARE), NEPTUNIUM = metalItem("neptunium_ingot", Rarity.EPIC);
    public static final DeferredItem<Item> FIN_7 = part("skysteel_fin"), NOSE_7 = part("skysteel_nose_cone"), FILTER_7 = part("biopolymer_filter"), ENGINE_7 = part("superionic_engine"), TANK_7 = part("cryoconductor_tank");
    public static final DeferredItem<Item> CORE_7 = ITEMS.register("neptune_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    // пояс Койпера: металлы, керны, реликвии, рассветная сталь и детали двух последних ракет
    public static final DeferredItem<Item> ANTIMATTER_ROD = cell("antimatter_rod", Rarity.EPIC), RAW_PLUTONIUM = ITEMS.registerSimpleItem("raw_plutonium"), RAW_CESIUM = ITEMS.registerSimpleItem("raw_cesium"), RAW_LUTETIUM = ITEMS.registerSimpleItem("raw_lutetium"), RAW_SELENIUM = ITEMS.registerSimpleItem("raw_selenium"), RAW_HOLMIUM = ITEMS.registerSimpleItem("raw_holmium"),
            PLUTONIUM = metalItem("plutonium_ingot", Rarity.RARE), CESIUM = metalItem("cesium_ingot", Rarity.RARE), LUTETIUM = metalItem("lutetium_ingot", Rarity.RARE), SELENIUM = metalItem("selenium_ingot", Rarity.RARE), HOLMIUM = metalItem("holmium_ingot", Rarity.RARE), ABYSSAL_PLATE = metalItem("abyssal_plate", Rarity.RARE), DAWNSTEEL = metalItem("dawnsteel_ingot", Rarity.EPIC), DAWN_PLATE = metalItem("dawnsteel_plate", Rarity.EPIC);
    /** Керны и реликвии по порядку: Плутон, Харон, Хаумеа, Макемаке, Эрида. */
    public static final List<DeferredItem<Item>> SAMPLES = java.util.stream.Stream.of("pluto", "charon", "haumea", "makemake", "eris").map(n -> cell(n + "_sample", Rarity.RARE)).toList(), RELICS = java.util.stream.Stream.of("pluto_heart", "charon_key", "haumea_flywheel", "makemake_lens", "eris_apple").map(n -> cell(n, Rarity.EPIC)).toList();
    public static final DeferredItem<Item> FIN_8 = part("abyssal_fin"), NOSE_8 = part("abyssal_nose_cone"), FILTER_8 = part("nitrogen_filter"), ENGINE_8 = part("antimatter_engine"), TANK_8 = part("containment_tank"), FIN_9 = part("dawn_fin"), NOSE_9 = part("dawn_nose_cone"), FILTER_9 = part("dawn_filter"), ENGINE_9 = part("dawn_engine");
    public static final DeferredItem<Item> CORE_8 = ITEMS.register("pluto_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant())), CORE_9 = ITEMS.register("earth_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    // электроника: провода, платы, девять чипов, девять блоков управления и по особому узлу на каждую ракету
    public static final DeferredItem<Item> WAFER = ITEMS.registerSimpleItem("silicon_wafer"), COPPER_WIRE = ITEMS.registerSimpleItem("copper_wire"), NICKEL_WIRE = ITEMS.registerSimpleItem("nickel_wire"), TUNGSTEN_WIRE = ITEMS.registerSimpleItem("tungsten_wire"), NIOBIUM_WIRE = ITEMS.registerSimpleItem("niobium_wire"),
            FIBER = ITEMS.registerSimpleItem("optic_fiber"), BOARD = ITEMS.registerSimpleItem("circuit_board"), HARNESS = ITEMS.registerSimpleItem("wire_harness"), CAPACITOR = ITEMS.registerSimpleItem("capacitor"), SERVO = ITEMS.registerSimpleItem("servo");
    public static final List<DeferredItem<Item>> CHIPS = java.util.stream.IntStream.rangeClosed(1, 9).mapToObj(n -> metalItem("chip_" + n, n < 4 ? Rarity.UNCOMMON : n < 8 ? Rarity.RARE : Rarity.EPIC)).toList(), CONTROLS = java.util.stream.IntStream.rangeClosed(1, 9).mapToObj(n -> metalItem("control_unit_" + n, n < 4 ? Rarity.UNCOMMON : n < 8 ? Rarity.RARE : Rarity.EPIC)).toList();
    public static final DeferredItem<Item> FUEL_PUMP = metalItem("fuel_pump", Rarity.UNCOMMON), GYRO = metalItem("gyroscope", Rarity.UNCOMMON), HEAT_EXCHANGER = metalItem("heat_exchanger", Rarity.UNCOMMON), RADIATOR = metalItem("radiator", Rarity.RARE), DEFLECTOR = metalItem("deflector", Rarity.RARE),
            CAPACITOR_BANK = metalItem("capacitor_bank", Rarity.RARE), SUPER_CIRCUIT = metalItem("super_circuit", Rarity.RARE), INJECTOR = metalItem("antimatter_injector", Rarity.EPIC), PHASE = metalItem("phase_circuit", Rarity.EPIC);
    public static final DeferredItem<Item> MINER_CRAFT = told("miner_craft", new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant());
    public static final DeferredItem<Item> MAGNET_BRACELET = ITEMS.register("magnet_bracelet", () -> new Gadget(Gadget.Kind.MAGNET, new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant())), VISOR = ITEMS.register("night_visor", () -> new Gadget(Gadget.Kind.VISOR, new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant())),
            STABILIZER = ITEMS.register("fall_stabilizer", () -> new Gadget(Gadget.Kind.FALL, new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant())), MEDKIT = ITEMS.register("medkit", () -> new Gadget(Gadget.Kind.MEDKIT, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> ACTIVE = COMPONENTS.register("active", () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());
    /** Усилители по этапам: Марс, спутники, Венера, Меркурий, Юпитер, Сатурн, Уран, Нептун. */
    public static final List<DeferredItem<Power.Amplifier>> AMPLIFIERS = java.util.stream.IntStream.rangeClosed(1, Power.LEVELS).mapToObj(n -> ITEMS.register("amplifier_" + n, () -> new Power.Amplifier(n, new Item.Properties().stacksTo(16).fireResistant().rarity(n < 3 ? Rarity.UNCOMMON : n < 6 ? Rarity.RARE : Rarity.EPIC)))).toList();

    // Сатурн: газы, жидкости, пыль колец и сплавы
    public static final DeferredItem<Item> SATURN_GAS = cell("saturn_gas", Rarity.COMMON), DEUTERIUM = cell("deuterium_cell", Rarity.UNCOMMON), LIQUID_HELIUM = cell("liquid_helium_cell", Rarity.RARE), LIQUID_METHANE = cell("liquid_methane_cell", Rarity.UNCOMMON),
            DUST_A = cell("ring_dust_a", Rarity.UNCOMMON), DUST_B = cell("ring_dust_b", Rarity.UNCOMMON), DUST_C = cell("ring_dust_c", Rarity.RARE), KRONIUM_FRAGMENT = cell("kronium_fragment", Rarity.EPIC), DEUTERIUM_ICE = cell("deuterium_ice", Rarity.EPIC), HELION_ROD = cell("helion_rod", Rarity.EPIC);
    public static final DeferredItem<Item> RAW_SATURNITE = ITEMS.registerSimpleItem("raw_saturnite"), RAW_TANTALUM = ITEMS.registerSimpleItem("raw_tantalum"), RAW_HAFNIUM = ITEMS.registerSimpleItem("raw_hafnium"), RAW_RUTHENIUM = ITEMS.registerSimpleItem("raw_ruthenium"),
            SATURNITE = metalItem("saturnite_ingot", Rarity.RARE), TANTALUM = metalItem("tantalum_ingot", Rarity.UNCOMMON), HAFNIUM = metalItem("hafnium_ingot", Rarity.UNCOMMON), RUTHENIUM = metalItem("ruthenium_ingot", Rarity.UNCOMMON),
            RING_CERAMIC = metalItem("ring_ceramic", Rarity.RARE), TANHAF = metalItem("tanhaf_ingot", Rarity.RARE), RINGSTEEL = metalItem("ringsteel_ingot", Rarity.RARE), RINGSTEEL_PLATE = metalItem("ringsteel_plate", Rarity.RARE), KRONIUM = metalItem("kronium_ingot", Rarity.EPIC), AMBER_RESIN = metalItem("amber_resin", Rarity.UNCOMMON);
    public static final DeferredItem<Item> LUMEN_JELLY = ITEMS.register("lumen_jelly", () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(5).saturationModifier(0.8f).alwaysEdible().effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 1800), 1).build())));
    public static final DeferredItem<Item> RAW_GLIMFISH = ITEMS.register("raw_glimfish", () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).build())));
    public static final DeferredItem<Item> COOKED_GLIMFISH = ITEMS.register("cooked_glimfish", () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(8).saturationModifier(0.9f).build())));
    public static final DeferredItem<Item> FIN_6 = part("kronian_fin"), NOSE_6 = part("kronian_nose_cone"), FILTER_6 = part("ruthenium_filter"), ENGINE_6 = part("helion_engine"), TANK_6 = part("superfluid_tank");
    public static final DeferredItem<Item> CORE_6 = ITEMS.register("uranus_navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    /** «Вояджер»: антенна, батарея на тепле распада, золотая пластинка и сам аппарат. */
    public static final DeferredItem<Item> DISH = part("voyager_dish"), RTG = part("voyager_rtg"), GOLDEN_RECORD = told("golden_record", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()), VOYAGER = told("voyager_craft", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    public static final DeferredItem<Item> VOYAGER_TABLET = ITEMS.register("voyager_tablet", () -> new Voyager.Tablet(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()));

    private static DeferredItem<Item> metalItem(String name, Rarity rarity) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().fireResistant().rarity(rarity)));
    }

    private static DeferredItem<Item> part(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(16).fireResistant().rarity(Rarity.RARE)));
    }

    /** Топливо ранца: сорт в младшей цифре, дальше оставшиеся тики. Лежит и на самом ранце, и на нагруднике, к которому он пристёгнут. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> JET = COMPONENTS.register("jet", () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final DeferredItem<Item> JETPACK = ITEMS.register("jetpack", () -> new Jetpack.Pack(1, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    /** Ранцы посильнее: второй, третий и четвёртый. */
    public static final List<DeferredItem<Jetpack.Pack>> JETPACKS = java.util.stream.IntStream.rangeClosed(2, 4).mapToObj(n -> ITEMS.register("jetpack_" + n, () -> new Jetpack.Pack(n, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()))).toList();
    public static final DeferredItem<Item> EMPTY_ROD = ITEMS.registerSimpleItem("empty_fuel_rod");
    public static final DeferredItem<Item> CRYSTAL_ROD = ITEMS.register("deimos_fuel_rod", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> TITANIUM_PLATE = ITEMS.registerSimpleItem("titanium_plate");
    public static final DeferredItem<Item> IRON_PLATE = ITEMS.registerSimpleItem("iron_plate");
    public static final DeferredItem<Item> COPPER_PLATE = ITEMS.registerSimpleItem("copper_plate");
    public static final DeferredItem<Item> TITANIUM_ROD = ITEMS.registerSimpleItem("titanium_rod");
    /** Рукояти инструментов: у каждого металла своя. */
    public static final List<DeferredItem<Item>> HANDLES = java.util.stream.Stream.of("phobosite", "tungsten", "refractory", "solar", "jovian", "kronian", "caelian", "abyssal").map(n -> ITEMS.register(n + "_rod", () -> new Item(new Item.Properties().fireResistant()))).toList();
    public static final DeferredItem<Item> NOSE = ITEMS.register("rocket_nose_cone", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> FIN = ITEMS.register("rocket_fin", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> ENGINE = ITEMS.register("rocket_engine", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> TANK = ITEMS.register("fuel_tank", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> FUEL_CELL = ITEMS.registerSimpleItem("fuel_cell");
    public static final DeferredItem<Item> STAR_SHARD = ITEMS.register("star_shard", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredItem<Item> NAVIGATION_CORE = ITEMS.register("navigation_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
    public static final DeferredItem<Item> CANISTER = ITEMS.register("oxygen_canister", () -> new MarsItems.Canister(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> SCANNER = ITEMS.register("signal_scanner", () -> new MarsItems.Scanner(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> GUIDE = ITEMS.register("colonist_guide", () -> new MarsItems.Guide(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> TABLET = ITEMS.register("martian_tablet", () -> new MarsItems.Tablet(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    private static final Supplier<Ingredient> REPAIR = () -> Ingredient.of(INGOT.get());
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SUIT = ARMOR.register("spacesuit", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, 3);
        defense.put(ArmorItem.Type.LEGGINGS, 6);
        defense.put(ArmorItem.Type.CHESTPLATE, 8);
        defense.put(ArmorItem.Type.HELMET, 3);
        defense.put(ArmorItem.Type.BODY, 11);
        return new ArmorMaterial(defense, 10, SoundEvents.ARMOR_EQUIP_IRON, REPAIR, List.of(new ArmorMaterial.Layer(id("spacesuit"))), 2, 0);
    });
    /** Скафандр второго уровня: прочнее незеритового, вдвое больше воздуха и держит радиацию. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SUIT_2 = ARMOR.register("phobosite_suit", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, 3);
        defense.put(ArmorItem.Type.LEGGINGS, 6);
        defense.put(ArmorItem.Type.CHESTPLATE, 8);
        defense.put(ArmorItem.Type.HELMET, 4);
        defense.put(ArmorItem.Type.BODY, 12);
        return new ArmorMaterial(defense, 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(PHOBOSITE.get()), List.of(new ArmorMaterial.Layer(id("phobosite_suit"))), 3.5f, 0.1f);
    });

    private static DeferredItem<Item> suit2(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(SUIT_2, type, new Item.Properties().rarity(Rarity.RARE).fireResistant().durability(type.getDurability(40))) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
                lines.add(Component.translatable(type == ArmorItem.Type.CHESTPLATE ? "pocketsun.suit2.air" : "pocketsun.suit2.shield").withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC));
            }
        });
    }

    /** Скафандр третьего уровня: жаростойкий сплав и охлаждающие нити висмута. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SUIT_3 = ARMOR.register("refractory_suit", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, 4);
        defense.put(ArmorItem.Type.LEGGINGS, 7);
        defense.put(ArmorItem.Type.CHESTPLATE, 9);
        defense.put(ArmorItem.Type.HELMET, 4);
        defense.put(ArmorItem.Type.BODY, 14);
        return new ArmorMaterial(defense, 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(REFRACTORY.get()), List.of(new ArmorMaterial.Layer(id("refractory_suit"))), 4, 0.15f);
    });

    private static DeferredItem<Item> suit3(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(SUIT_3, type, new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(type.getDurability(55))) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
                lines.add(Component.translatable(type == ArmorItem.Type.CHESTPLATE ? "pocketsun.suit3.air" : "pocketsun.suit3.shield").withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC));
            }
        });
    }

    /** Скафандры дальше Меркурия: защита, прочность и чем чинить. */
    private static DeferredHolder<ArmorMaterial, ArmorMaterial> shell(String name, int feet, int legs, int chest, int head, float tough, float firm, Supplier<Item> fix) {
        return ARMOR.register(name, () -> {
            EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
            defense.put(ArmorItem.Type.BOOTS, feet);
            defense.put(ArmorItem.Type.LEGGINGS, legs);
            defense.put(ArmorItem.Type.CHESTPLATE, chest);
            defense.put(ArmorItem.Type.HELMET, head);
            defense.put(ArmorItem.Type.BODY, feet + chest);
            return new ArmorMaterial(defense, 18, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(fix.get()), List.of(new ArmorMaterial.Layer(id(name))), tough, firm);
        });
    }

    /** Четвёртый - звёздный, для пояса и Юпитера; пятый - юпитерианский, для Сатурна; шестой - кроносовый, для Урана и Нептуна. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SUIT_4 = shell("stellar_suit", 4, 8, 9, 5, 4.5f, 0.18f, () -> SOLAR_STEEL.get()), SUIT_5 = shell("jovian_suit", 5, 8, 10, 5, 5, 0.2f, () -> GALILEAN.get()), SUIT_6 = shell("kronian_suit", 6, 9, 11, 6, 6, 0.25f, () -> RINGSTEEL.get()), SUIT_7 = shell("abyssal_suit", 7, 10, 12, 7, 7, 0.3f, () -> ABYSSAL.get());

    private static DeferredItem<Item> worn(String name, int tier, DeferredHolder<ArmorMaterial, ArmorMaterial> shell, ArmorItem.Type type) {
        return ITEMS.register(name + "_" + type.getName(), () -> new ArmorItem(shell, type, new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(type.getDurability(tier == 4 ? 65 : tier == 5 ? 80 : tier == 6 ? 110 : 150))) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
                lines.add(Component.translatable("pocketsun.suit" + tier + (type == ArmorItem.Type.CHESTPLATE ? ".air" : ".shield")).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC));
            }
        });
    }

    public static final DeferredItem<Item> HELMET_7 = worn("abyssal_suit", 7, SUIT_7, ArmorItem.Type.HELMET), CHESTPLATE_7 = worn("abyssal_suit", 7, SUIT_7, ArmorItem.Type.CHESTPLATE), LEGGINGS_7 = worn("abyssal_suit", 7, SUIT_7, ArmorItem.Type.LEGGINGS), BOOTS_7 = worn("abyssal_suit", 7, SUIT_7, ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> HELMET_6 = worn("kronian_suit", 6, SUIT_6, ArmorItem.Type.HELMET), CHESTPLATE_6 = worn("kronian_suit", 6, SUIT_6, ArmorItem.Type.CHESTPLATE), LEGGINGS_6 = worn("kronian_suit", 6, SUIT_6, ArmorItem.Type.LEGGINGS), BOOTS_6 = worn("kronian_suit", 6, SUIT_6, ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> HELMET_5 = worn("jovian_suit", 5, SUIT_5, ArmorItem.Type.HELMET), CHESTPLATE_5 = worn("jovian_suit", 5, SUIT_5, ArmorItem.Type.CHESTPLATE), LEGGINGS_5 = worn("jovian_suit", 5, SUIT_5, ArmorItem.Type.LEGGINGS), BOOTS_5 = worn("jovian_suit", 5, SUIT_5, ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> HELMET_4 = worn("stellar_suit", 4, SUIT_4, ArmorItem.Type.HELMET), CHESTPLATE_4 = worn("stellar_suit", 4, SUIT_4, ArmorItem.Type.CHESTPLATE), LEGGINGS_4 = worn("stellar_suit", 4, SUIT_4, ArmorItem.Type.LEGGINGS), BOOTS_4 = worn("stellar_suit", 4, SUIT_4, ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> HELMET_3 = suit3("refractory_suit_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> CHESTPLATE_3 = suit3("refractory_suit_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> LEGGINGS_3 = suit3("refractory_suit_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> BOOTS_3 = suit3("refractory_suit_boots", ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> HELMET_2 = suit2("phobosite_suit_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> CHESTPLATE_2 = suit2("phobosite_suit_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> LEGGINGS_2 = suit2("phobosite_suit_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> BOOTS_2 = suit2("phobosite_suit_boots", ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> HELMET = suit("spacesuit_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> CHESTPLATE = suit("spacesuit_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> LEGGINGS = suit("spacesuit_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> BOOTS = suit("spacesuit_boots", ArmorItem.Type.BOOTS);

    private static DeferredItem<Item> suit(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(SUIT, type, new Item.Properties().durability(type.getDurability(33))));
    }

    private static final Tier TIER = new SimpleTier(Gear.wrong(1), 1100, 7.5f, 2.5f, 14, REPAIR);

    static {
        ITEMS.register("titanium_pickaxe", () -> new PickaxeItem(TIER, new Item.Properties().attributes(PickaxeItem.createAttributes(TIER, 1, -2.8f))));
        ITEMS.register("titanium_axe", () -> new AxeItem(TIER, new Item.Properties().attributes(AxeItem.createAttributes(TIER, 5.5f, -3))));
        ITEMS.register("titanium_shovel", () -> new ShovelItem(TIER, new Item.Properties().attributes(ShovelItem.createAttributes(TIER, 1.5f, -3))));
        ITEMS.register("titanium_sword", () -> new SwordItem(TIER, new Item.Properties().attributes(SwordItem.createAttributes(TIER, 3, -2.4f))));
        Tier grey = new SimpleTier(Gear.wrong(2), 2100, 9.5f, 4, 15, () -> Ingredient.of(PHOBOSITE.get()));
        ITEMS.register("phobosite_pickaxe", () -> new PickaxeItem(grey, new Item.Properties().fireResistant().attributes(PickaxeItem.createAttributes(grey, 1, -2.8f))));
        ITEMS.register("phobosite_axe", () -> new AxeItem(grey, new Item.Properties().fireResistant().attributes(AxeItem.createAttributes(grey, 5, -3))));
        ITEMS.register("phobosite_shovel", () -> new ShovelItem(grey, new Item.Properties().fireResistant().attributes(ShovelItem.createAttributes(grey, 1.5f, -3))));
        ITEMS.register("phobosite_sword", () -> new SwordItem(grey, new Item.Properties().fireResistant().attributes(SwordItem.createAttributes(grey, 3, -2.4f))));
        Tier hard = new SimpleTier(Gear.wrong(3), 3400, 11, 5, 12, () -> Ingredient.of(TUNGSTEN.get()));
        ITEMS.register("tungsten_pickaxe", () -> new PickaxeItem(hard, new Item.Properties().fireResistant().attributes(PickaxeItem.createAttributes(hard, 1, -2.8f))));
        ITEMS.register("tungsten_axe", () -> new AxeItem(hard, new Item.Properties().fireResistant().attributes(AxeItem.createAttributes(hard, 5, -3))));
        ITEMS.register("tungsten_shovel", () -> new ShovelItem(hard, new Item.Properties().fireResistant().attributes(ShovelItem.createAttributes(hard, 1.5f, -3))));
        ITEMS.register("tungsten_sword", () -> new SwordItem(hard, new Item.Properties().fireResistant().attributes(SwordItem.createAttributes(hard, 3, -2.4f))));
        Gear.register(ITEMS);
        ITEMS.register("dust_crawler_spawn_egg", () -> new DeferredSpawnEggItem(CRAWLER, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
        for (var entry : List.<java.util.Map.Entry<String, java.util.function.Supplier<? extends EntityType<? extends net.minecraft.world.entity.Mob>>>>of(java.util.Map.entry("comb_jelly", COMB_JELLY), java.util.Map.entry("lumen_jelly", LUMEN_JELLY_MOB), java.util.Map.entry("shellback", SHELLBACK), java.util.Map.entry("skitter", SKITTER), java.util.Map.entry("cave_stalker", STALKER), java.util.Map.entry("glimfish", GLIMFISH), java.util.Map.entry("leviathan", LEVIATHAN), java.util.Map.entry("tube_worm", TUBE_WORM), java.util.Map.entry("dust_ray", RAY), java.util.Map.entry("tardigrade", TARDIGRADE), java.util.Map.entry("ice_tardigrade", ICE_TARDIGRADE), java.util.Map.entry("silicon_worm", SILICON_WORM), java.util.Map.entry("rust_hopper", HOPPER), java.util.Map.entry("rock_crab", CRAB), java.util.Map.entry("sand_worm", WORM), java.util.Map.entry("shard_wisp", WISP)))
            ITEMS.register(entry.getKey() + "_spawn_egg", () -> new DeferredSpawnEggItem(entry.getValue(), 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
        ITEMS.register("sentinel_spawn_egg", () -> new DeferredSpawnEggItem(SENTINEL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

        TABS.register("mars", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.pocketsun.mars"))
                .icon(() -> new ItemStack(HELMET.get())).displayItems((params, out) -> ITEMS.getEntries().forEach(entry -> {
                    if (entry.get() == EARTH_RECORD.get()) for (int n = 1; n <= MarsItems.RECORDS; n++) out.accept(MarsItems.record(n));
                    else if (entry.get() != TABLET.get()) out.accept(entry.get());
                    else for (int n = 1; n <= MarsItems.TABLETS; n++) out.accept(MarsItems.tablet(n));
                })).build());
    }

    // ---------------------------------------------------------------- данные игрока
    /** Запас кислорода в тиках. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> AIR = ATTACHMENTS.register("air", () -> AttachmentType.<Integer>builder(() -> Oxygen.BASE).serialize(Codec.INT).build());
    /** Статический заряд скафандра, от 0 до 1000. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CHARGE = ATTACHMENTS.register("charge", () -> AttachmentType.<Integer>builder(() -> 0).serialize(Codec.INT).build());
    /** Сколько тиков ещё выдержит защита от радиации. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SHIELD = ATTACHMENTS.register("shield", () -> AttachmentType.<Integer>builder(() -> Radiation.FULL).serialize(Codec.INT).build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> LANDED = ATTACHMENTS.register("landed", () -> AttachmentType.<Boolean>builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());

    /** Журнал экспедиции: места, рекорды и полёты этого игрока. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<net.minecraft.nbt.CompoundTag>> JOURNAL = ATTACHMENTS.register("journal", () -> AttachmentType.<net.minecraft.nbt.CompoundTag>builder(() -> new net.minecraft.nbt.CompoundTag()).serialize(net.minecraft.nbt.CompoundTag.CODEC).copyOnDeath().build());

    /** До какого процента терраформирования этот чанк уже изменился. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> GREEN = ATTACHMENTS.register("green", () -> AttachmentType.<Integer>builder(() -> 0).serialize(Codec.INT).build());

    // ---------------------------------------------------------------- генерация
    public static final DeferredHolder<StructureType<?>, StructureType<AncientBase>> BASE_TYPE = STRUCTURES.register("ancient_base", () -> () -> AncientBase.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> BASE_PIECE = PIECES.register("ancient_base", () -> (context, tag) -> new AncientBase.Piece(tag));

    public static final DeferredHolder<StructureType<?>, StructureType<Ruins>> RUIN_TYPE = STRUCTURES.register("ruin", () -> () -> Ruins.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> RUIN_PIECE = PIECES.register("ruin", () -> (context, tag) -> new Ruins.Piece(tag));

    private static void feature(String name, MarsFeatures.Builder builder) {
        FEATURES.register(name, () -> new MarsFeatures.CodeFeature(NoneFeatureConfiguration.CODEC, builder));
    }

    static {
        feature("crater", (level, random, pos) -> MarsFeatures.crater(level, random, pos, 4 + random.nextInt(4)));
        feature("big_crater", (level, random, pos) -> MarsFeatures.crater(level, random, pos, 10 + random.nextInt(4)));
        feature("boulder", MarsFeatures::boulder);
        feature("hoodoo", MarsFeatures::hoodoo);
        feature("sulfur_vents", MarsFeatures::vents);
        feature("ice_spike", MarsFeatures::iceSpike);
        feature("old_earth_fragment", (level, random, pos) -> EarthFragment.build(level, random, pos, random.nextInt(EarthFragment.VARIANTS), true));
        feature("ancient_garden", MarsFeatures::garden);
        feature("derelict_rover", MarsFeatures::rover);
        feature("lichen_patch", MarsFeatures::lichen);
        feature("spore_field", MarsFeatures::spores);
        feature("fumaroles", MarsFeatures::fumaroles);
        feature("crystal_cluster", MarsFeatures::crystals);
        feature("frost_cluster", MarsFeatures::frost);
        feature("moon_boulder", MarsFeatures::moonRock);
        feature("venus_lake", Venus::lake);
        feature("venus_slabs", Venus::slabs);
        feature("venus_fumarole", Venus::fumarole);
        feature("venus_columns", Venus::columns);
        feature("venus_probe", Venus::probe);
        feature("venus_tube", Tubes::fill);
        feature("mercury_carve", Mercury::carve);
        feature("mercury_boulder", Mercury::boulder);
        feature("galilean_decor", Galilean::decorate);
    }

    private static final DeferredRegister<MapCodec<? extends net.minecraft.world.level.levelgen.DensityFunction>> DENSITY = DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, PocketSun.ID);

    static {
        DENSITY.register("volcano", () -> Volcano.CODEC);
        DENSITY.register("moon_relief", () -> Space.Relief.CODEC);
        DENSITY.register("venus_relief", () -> Venus.Relief.CODEC);
        DENSITY.register("mercury_relief", () -> Mercury.Relief.CODEC);
        DENSITY.register("galilean_relief", () -> Galilean.Relief.CODEC);
        DENSITY.register("belt_relief", () -> Belt.Relief.CODEC);
        DENSITY.register("venus_tube", () -> Tubes.Bore.CODEC);
    }

    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, "pocketsun");
    /** Мягкий клуб марсианской пыли. */
    public static final DeferredHolder<net.minecraft.core.particles.ParticleType<?>, net.minecraft.core.particles.SimpleParticleType> DUST = PARTICLES.register("dust_puff", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    /** Снежинка из углекислоты. */
    public static final DeferredHolder<net.minecraft.core.particles.ParticleType<?>, net.minecraft.core.particles.SimpleParticleType> DRY_SNOW = PARTICLES.register("dry_snow", () -> new net.minecraft.core.particles.SimpleParticleType(true));

    /** Пылинка, медленно падающая в воздухе. */
    public static final DeferredHolder<net.minecraft.core.particles.ParticleType<?>, net.minecraft.core.particles.SimpleParticleType> MOTE = PARTICLES.register("dust_mote", () -> new net.minecraft.core.particles.SimpleParticleType(false));
    /** Светлячок у древних растений. */
    public static final DeferredHolder<net.minecraft.core.particles.ParticleType<?>, net.minecraft.core.particles.SimpleParticleType> FIREFLY = PARTICLES.register("firefly", () -> new net.minecraft.core.particles.SimpleParticleType(false));

    public static void register(IEventBus bus) {
        for (DeferredRegister<?> r : List.of(RECIPES, SERIALIZERS, PARTICLES, DENSITY, FLUID_TYPES, FLUIDS, BLOCKS, ITEMS, BLOCK_ENTITIES, MENUS, ENTITIES, ARMOR, TABS, COMPONENTS, ATTACHMENTS, FEATURES, STRUCTURES, PIECES)) r.register(bus);
    }
}
