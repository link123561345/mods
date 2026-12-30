package dev.holyalt.pocketsun;

import dev.holyalt.pocketsun.client.ClientFinale;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(PocketSun.ID)
public class PocketSun {
    public static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    public static final String ID = "pocketsun";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredBlock<SunBlock> SUN = BLOCKS.register("pocket_sun", () -> new SunBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> 15)
                    .sound(SoundType.AMETHYST)
                    .noLootTable()));
    /** Обугленный звездой блок. */
    public static final DeferredBlock<ScorchedBlock> SCORCHED = BLOCKS.register("scorched_rock", () -> new ScorchedBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.8F).sound(SoundType.BASALT).randomTicks().noLootTable()
                    .lightLevel(state -> new int[]{0, 5, 12}[state.getValue(ScorchedBlock.HEAT)]).emissiveRendering((state, level, pos) -> state.getValue(ScorchedBlock.HEAT) == 2)));
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(net.minecraft.core.registries.Registries.PARTICLE_TYPE, ID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.core.particles.ParticleType<?>, net.minecraft.core.particles.SimpleParticleType> STEAM = PARTICLES.register("steam", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.core.particles.ParticleType<?>, net.minecraft.core.particles.SimpleParticleType> EMBER = PARTICLES.register("ember_ash", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final DeferredItem<BlockItem> SUN_ITEM = ITEMS.registerSimpleBlockItem(
            SUN, new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant());
    private static final java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> ADMIN = source -> source.hasPermission(2);
    public static final ModConfigSpec CONFIG;
    public static final ModConfigSpec.IntValue RADIUS;
    public static final net.neoforged.neoforge.common.ModConfigSpec.BooleanValue CINEMA, SUN_OPS;
    public static final ModConfigSpec.BooleanValue STORMS, METEORS, VISOR, DUST_DEVILS, HAZE, MOTION, MOTES, SCENES, QUAKES, STATIC, SUIT_SOUND, PRESSURE, CAVE_INS;
    public static final ModConfigSpec.IntValue HAZE_CHUNKS;
    public static final ModConfigSpec.DoubleValue OXYGEN_USE, SHAKE, TERRA;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        RADIUS = builder.comment("Радиус разрушения вокруг Солнца в блоках. 0 = блоки не ломаются.")
                .defineInRange("destructionRadius", 64, 0, 128);
        SUN_OPS = builder.comment("На выделенном сервере карманное солнце может поставить только оператор: оно необратимо уничтожает Землю.").define("sunForOps", true);
        CINEMA = builder.comment("Свой шейдер: тени, лучи, свечение и цвет на Марсе и во время взрыва Солнца (только у себя).").define("cinemaShader", true);
        builder.push("mars");
        OXYGEN_USE = builder.comment("Расход кислорода на Марсе. 1 = обычный, 0.5 = вдвое медленнее, 0 = воздух не тратится.").defineInRange("oxygenUse", 1.0, 0.0, 5.0);
        STORMS = builder.comment("Пылевые бури.").define("dustStorms", true);
        STATIC = builder.comment("Статическое электричество в пыльную бурю: заряд на скафандре и замыкание незаземлённой техники.").define("staticCharge", true);
        SUIT_SOUND = builder.comment("Глухой звук снаружи, дыхание и датчики в скафандре (только у себя).").define("suitSound", true);
        QUAKES = builder.comment("Марсотрясения и разломы. Базы, ракету и постройки предшественников они не трогают.").define("marsquakes", true);
        SHAKE = builder.comment("Как сильно дрожит камера при марсотрясении. 0 = не дрожит (только у себя).").defineInRange("quakeShake", 1.0, 0.0, 2.0);
        TERRA = builder.comment("Скорость терраформирования. 1 = обычная, 5 = впятеро быстрее.").defineInRange("terraformSpeed", 1.0, 0.0, 100.0);
        PRESSURE = builder.comment("Давление Венеры ломает стены баз, которые не из вольфрама.").define("venusPressure", true);
        CAVE_INS = builder.comment("Обвалы в лавовых трубках Венеры.").define("caveIns", true);
        METEORS = builder.comment("Падение обломков Земли.").define("earthFragments", true);
        VISOR = builder.comment("Рамка стекла шлема на экране (только у себя).").define("helmetVisor", true);
        DUST_DEVILS = builder.comment("Пылевые смерчи на горизонте (только у себя).").define("dustDevils", true);
        SCENES = builder.comment("Короткие сцены на Марсе: сборка ракеты, пробуждение стража, первый вход в подземелье.").define("cutscenes", true);
        MOTES = builder.comment("Пылинки, которые медленно падают в воздухе Марса (только у себя).").define("dustMotes", true);
        MOTION = builder.comment("Особые движения игрока на Марсе (только у себя).").define("playerMotion", true);
        HAZE = builder.comment("Пыльная дымка вдали. Она же сокращает прорисовку чанков на Марсе (только у себя).").define("dustHaze", true);
        HAZE_CHUNKS = builder.comment("Сколько чанков видно сквозь дымку (только у себя).").defineInRange("hazeChunks", 9, 4, 32);
        builder.pop();
        CONFIG = builder.build();
    }

    public PocketSun(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        PARTICLES.register(modBus);
        dev.holyalt.pocketsun.mars.Mars.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, CONFIG);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(SUN_ITEM.get());
        });
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1")
                .playToClient(FinalePayload.TYPE, FinalePayload.CODEC, (payload, context) -> ClientFinale.open()));
        NeoForge.EVENT_BUS.addListener(Countdown::onServerTick);
        NeoForge.EVENT_BUS.addListener(Countdown::onLogin);
        NeoForge.EVENT_BUS.addListener(Countdown::onServerStopped);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> event.getDispatcher().register(
                Commands.literal("pocketsun")
                        .then(Commands.literal("restore").requires(ADMIN).executes(context -> {
                            boolean done = Countdown.restore(context.getSource().getServer());
                            context.getSource().sendSuccess(() -> Component.translatable(
                                    done ? "pocketsun.restored" : "pocketsun.nothing_to_restore"), true);
                            return done ? 1 : 0;
                        }))
                        .then(Commands.literal("mars").requires(ADMIN).executes(context -> {
                            dev.holyalt.pocketsun.mars.Landing.land(context.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("kit").requires(ADMIN).then(Commands.argument("tier", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 9))
                                .executes(context -> dev.holyalt.pocketsun.mars.Flight.kit(context.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "tier")))))
                        .then(Commands.literal("jump").requires(ADMIN).then(Commands.argument("place", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((context, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(dev.holyalt.pocketsun.mars.Space.NAMES, builder))
                                .executes(context -> dev.holyalt.pocketsun.mars.Flight.jump(context.getSource().getPlayerOrException(), dev.holyalt.pocketsun.mars.Space.NAMES.indexOf(com.mojang.brigadier.arguments.StringArgumentType.getString(context, "place"))))))
                        .then(Commands.literal("weather").requires(ADMIN).then(Commands.argument("kind", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((context, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(dev.holyalt.pocketsun.mars.Venus.kinds(context.getSource().getLevel()), builder))
                                .executes(context -> dev.holyalt.pocketsun.mars.Venus.set(context.getSource().getLevel(), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "kind")) ? 1 : 0)
                                .then(Commands.argument("seconds", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 3600)).executes(context -> dev.holyalt.pocketsun.mars.Venus.later(context.getSource().getLevel(), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "kind"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "seconds")) ? 1 : 0))))
                        .then(Commands.literal("rules").requires(ADMIN).then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((context, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(dev.holyalt.pocketsun.mars.Rules.SETS.stream(), dev.holyalt.pocketsun.mars.Rules.NAMES.stream()), builder))
                                .executes(context -> dev.holyalt.pocketsun.mars.Rules.command(context.getSource().getServer(), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "name"), -1) ? 1 : 0)
                                .then(Commands.argument("percent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 300)).executes(context -> dev.holyalt.pocketsun.mars.Rules.command(context.getSource().getServer(),
                                        com.mojang.brigadier.arguments.StringArgumentType.getString(context, "name"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "percent")) ? 1 : 0))))
                        .then(Commands.literal("quake").requires(ADMIN).then(Commands.argument("power", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 3))
                                .executes(context -> dev.holyalt.pocketsun.mars.Quake.command(context.getSource().getServer(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "power")) ? 1 : 0)))
                        .then(Commands.literal("rescue").executes(context -> {
                            boolean done = dev.holyalt.pocketsun.mars.Flight.rescue(context.getSource().getPlayerOrException());
                            if (!done) context.getSource().sendFailure(Component.translatable("pocketsun.rescue.no"));
                            return done ? 1 : 0;
                        }))
                        .then(Commands.literal("radiation").requires(ADMIN).then(Commands.argument("on", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                                .executes(context -> {
                                    var data = dev.holyalt.pocketsun.mars.MarsData.get(context.getSource().getServer());
                                    data.radiation = com.mojang.brigadier.arguments.BoolArgumentType.getBool(context, "on");
                                    data.setDirty();
                                    return 1;
                                })))
                        .then(Commands.literal("awaken").requires(ADMIN).executes(context -> dev.holyalt.pocketsun.mars.Awake.force(context.getSource().getPlayerOrException()) ? 1 : 0))
                        .then(Commands.literal("terra").requires(ADMIN).then(Commands.argument("percent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 100))
                                .executes(context -> dev.holyalt.pocketsun.mars.Terra.set(context.getSource().getServer(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "percent")) ? 1 : 0)))));
    }
}
