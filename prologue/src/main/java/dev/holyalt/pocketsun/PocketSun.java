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

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        RADIUS = builder.comment("Радиус разрушения вокруг Солнца в блоках. 0 = блоки не ломаются.")
                .defineInRange("destructionRadius", 64, 0, 128);
        SUN_OPS = builder.comment("На выделенном сервере карманное солнце может поставить только оператор: оно необратимо уничтожает Землю.").define("sunForOps", true);
        CINEMA = builder.comment("Свой шейдер: тени, лучи, свечение и цвет на Марсе и во время взрыва Солнца (только у себя).").define("cinemaShader", true);
        CONFIG = builder.build();
    }

    public PocketSun(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        PARTICLES.register(modBus);
        dev.holyalt.pocketsun.landing.RedLanding.register(modBus);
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
                            dev.holyalt.pocketsun.landing.RedLanding.land(context.getSource().getPlayerOrException());
                            return 1;
                        }))));
    }
}
