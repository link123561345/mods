"""Собирает отдельный проект prologue/: мод от установки Солнца до высадки на Марс, без марсианских блоков и предметов.
Общий код берётся из полной версии, поэтому обе части не расходятся."""
import json, os, re, shutil
SRC, OUT = "src/main/", "prologue/src/main/"; P = "java/dev/holyalt/pocketsun/"
shutil.rmtree("prologue", ignore_errors=True); os.makedirs(OUT+P+"client", exist_ok=True); os.makedirs(OUT+P+"landing", exist_ok=True)
rd = lambda p: open(SRC+p).read()
def wr(p, s): os.makedirs(os.path.dirname(OUT+p), exist_ok=True); open(OUT+p, "w").write(s)
def cut(s, a, b, new=""): i = s.index(a); j = s.index(b, i); return s[:i]+new+s[j:]
FIX = [("dev.holyalt.pocketsun.mars.Ending.done(home)", "false"), ("dev.holyalt.pocketsun.mars.Space.moon(mc.level)", "false"), ("dev.holyalt.pocketsun.mars.Space.harsh(player.level())", "player.level().dimension() == dev.holyalt.pocketsun.landing.RedLanding.LEVEL"), ("dev.holyalt.pocketsun.mars.Moons", "dev.holyalt.pocketsun.landing.Moons"), ("dev.holyalt.pocketsun.mars.MarsDamage.of(level, dev.holyalt.pocketsun.mars.MarsDamage.STAR, null)", "dev.holyalt.pocketsun.landing.RedLanding.starDamage(level)"), ("dev.holyalt.pocketsun.mars.Mars.LEVEL", "dev.holyalt.pocketsun.landing.RedLanding.LEVEL"), ("dev.holyalt.pocketsun.mars.Mars.LANDED", "dev.holyalt.pocketsun.landing.RedLanding.LANDED"), ("dev.holyalt.pocketsun.mars.Landing.prepare", "dev.holyalt.pocketsun.landing.RedLanding.prepare"), ("dev.holyalt.pocketsun.mars.Landing.land", "dev.holyalt.pocketsun.landing.RedLanding.land"),
       ("dev.holyalt.pocketsun.client.mars.LandingScene", "dev.holyalt.pocketsun.landing.LandingScene"), ("dev.holyalt.pocketsun.mars.MarsNetwork", "dev.holyalt.pocketsun.landing.RedNetwork"), ("dev.holyalt.pocketsun.mars.Mars.register", "dev.holyalt.pocketsun.landing.RedLanding.register")]
for f in ["Countdown", "HeatFront", "ScorchedBlock", "FinalePayload", "Network", "PocketSun", "SunBlock", "SunData", "SunSyncPayload", "Timeline"]+["client/"+x[:-5] for x in sorted(os.listdir(SRC+P+"client")) if x.endswith(".java") and x != "Glass.java"]:
    s = rd(P+f+".java")
    for a, b in FIX: s = s.replace(a, b)
    if f == "PocketSun":
        s = cut(s, '        builder.push("mars");', "        CONFIG = builder.build();"); s = re.sub(r"    public static final ModConfigSpec\.(BooleanValue|DoubleValue) .*\n|    public static final ModConfigSpec\.IntValue HAZE_CHUNKS;\n", "", s)
        s = cut(s, '\n                        .then(Commands.literal("kit")', ";\n    }\n}", "))")
    if f == "client/SunShaders":
        s = s.replace("marsSky, marsDust, moonSky, voyage, beyond", "marsSky"); s = re.sub(r'.*"(mars_dust|moon_sky|voyage|beyond|venus_sky|mercury_sky|far_sky|star_map|glass|telescope|ice_sky|orbit|station_sky|rebirth|dwarf_sky|kuiper|deep|rock|voyager)".*\n', "", s); s = s.replace("    public static ShaderInstance venusSky, mercurySky, farSky, starMap, glass, telescope, deep, rock, voyager, iceSky, dwarfSky, kuiper, orbit, stationSky, rebirth;\n", "")
        assert "venusSky" not in s and "starMap" not in s
    if f == "client/Cinema":
        s = re.sub(r"    /\*\* Под облаками Венеры[\s\S]*?\n    \}\n\n", "", s); s = s.replace("venus(mc) ? 0 : ", "").replace("venus(mc) ? 2.2f * dev.holyalt.pocketsun.client.mars.VenusClient.haze() : 0f", "0f").replace("mars(mc) || venus(mc)", "mars(mc)")
        s = s.replace(" || dev.holyalt.pocketsun.mars.Space.away(mc.level)", ""); assert "venus" not in s
    if f == "client/FinaleScreen": s = s.replace("        if (time > TITLE) title(g, time - TITLE);\n", ""); s = cut(s, "    /** Буквы по одной влетают", "    private static float clamp("); s = re.sub(r"    /\*\* Когда появляется .*\n    private static final float TITLE.*\n", "", s)
    assert "pocketsun.mars" not in s and "client.mars" not in s, (f, re.findall(r".*(?:pocketsun|client)\.mars.*", s))
    wr(P+f+".java", s)
s = rd(P+"client/mars/LandingScene.java").replace("package dev.holyalt.pocketsun.client.mars;", "package dev.holyalt.pocketsun.landing;")
s = re.sub(r"import dev\.holyalt\.pocketsun\.mars\..*;\n", "", s)
for a, b in (("MarsNetwork", "RedNetwork"), ("Mars.LEVEL", "RedLanding.LEVEL"), ("Rocket.HEIGHT", "RocketShape.HEIGHT"), ("Rocket.part", "RocketShape.part"), ("Mars.HULL_LIGHT.get()", "Blocks.SEA_LANTERN"), ("Mars.DUST.get()", "ParticleTypes.CAMPFIRE_COSY_SMOKE"), ("Mars.SAND.get()", "Blocks.RED_SAND"), ("Mars.HULL.get()", "Blocks.POLISHED_DEEPSLATE")): s = s.replace(a, b)
s = s.replace("PacketDistributor.sendToServer(new RedNetwork.Action(3));", "PacketDistributor.sendToServer(new RedNetwork.Action(3));\n                mc.setScreen(new Ending());").replace("            mc.setCameraEntity(mc.player);\n", "            if (!tell || base == null) mc.setCameraEntity(mc.player);\n").replace("        camera = null;\n        mc.options.hideGui = hidden;", "        mc.options.hideGui = hidden;").replace("        Shots.clear();\n", "")
wr(P+"landing/Shots.java", rd(P+"client/mars/Shots.java").replace("package dev.holyalt.pocketsun.client.mars;", "package dev.holyalt.pocketsun.landing;"))
assert "Shots.clear" not in s
assert "if (!tell ||" in s
s = s.rstrip()[:-1]+'''
    /** Последний кадр: игрок у ракеты и надпись. На этом первая часть кончается, дальше только главное меню. */
    private static class Ending extends Screen {
        private int age;

        Ending() {
            super(Component.translatable("pocketsun.finale.to_be_continued"));
        }

        @Override
        public void tick() {
            if (++age == 90) button();
        }

        @Override
        protected void init() {
            Minecraft.getInstance().options.hideGui = true;
            if (age >= 90) button();
        }

        @Override
        public void removed() {
            Minecraft.getInstance().options.hideGui = hidden;
        }

        private void button() {
            addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 - 90, height - 46, 180, 24, Component.translatable("pocketsun.prologue.menu"), () -> {
                minecraft.level.disconnect();
                minecraft.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("menu.savingLevel")));
                minecraft.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            }));
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return false;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            float t = (age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) / 20f, in = ease(t / 1.4f);
            g.fillGradient(0, 0, width, height, (int) (150 * in) << 24, (int) (70 * in) << 24);
            int bars = (int) (height * 0.11f);
            g.fill(0, 0, width, bars, 0xFF000000);
            g.fill(0, height - bars, width, height, 0xFF000000);
            String text = title.getString();
            float gap = 2.2f, total = -gap;
            for (int i = 0; i < text.length(); i++) total += font.width(text.substring(i, i + 1)) + gap;
            float scale = Math.min(3, width * 0.82f / total), x = width / 2f - total * scale / 2;
            for (int i = 0; i < text.length(); i++) {
                String letter = text.substring(i, i + 1);
                float k = ease((t - 0.5f - i * 0.08f) / 0.8f), w = font.width(letter), size = scale * (1 + 0.9f * (1 - k));
                int alpha = (int) (255 * k);
                if (alpha > 8) {
                    g.pose().pushPose();
                    g.pose().translate(x + w * scale / 2, height * 0.42f, 0);
                    g.pose().scale(size, size, 1);
                    g.drawString(font, letter, (int) (-w / 2), -4, alpha << 24 | 0xFFD9A8, true);
                    g.pose().popPose();
                }
                x += (w + gap) * scale;
            }
        }
    }
}
'''
wr(P+"landing/LandingScene.java", s)
part = rd(P+"mars/Rocket.java"); part = part[part.index("    public static final int HEIGHT = 24;"):part.index("    /** Ставит ракету в состоянии")]
part = re.sub(r" *// второй уровень:.*\n| *if \(stage > [568] &&.*\n", "", part)          # в первой части ракета не выше первого уровня
for a, b in (("(stage < 8 ? Mars.SHELL : h == 17 || h > 21 ? Mars.CRYSTAL_BLOCK : Mars.PHOBOSITE_PLATING).get()", "Mars.SHELL.get()"), ("(stage > 4 ? Mars.PHOBOSITE_BLOCK : Mars.SHELL).get()", "Mars.SHELL.get()"), ("(stage > 4 ? Mars.PHOBOSITE_PLATING : Mars.PLATING).get()", "Mars.PLATING.get()")): assert a in part, a; part = part.replace(a, b)
for a, b in {"HULL_STAIRS": "POLISHED_DEEPSLATE_STAIRS", "HULL_LIGHT": "SEA_LANTERN", "HULL_GLASS": "LIGHT_BLUE_STAINED_GLASS", "HULL": "POLISHED_DEEPSLATE", "SHELL": "ORANGE_CONCRETE", "CRUST": "POLISHED_BLACKSTONE", "BASALT": "SMOOTH_BASALT", "HAZARD": "YELLOW_CONCRETE", "PLATING": "WHITE_CONCRETE"}.items(): part = part.replace(f"Mars.{a}.get()", f"Blocks.{b}").replace(f"Mars.{a} ", f"Blocks.{b} ")
part = part.replace("(landed && stage < 3 && roll < 55 ? Mars.CRUST : Mars.BASALT).get()", "(landed && stage < 3 && roll < 55 ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_BASALT)").replace("(landed && stage < 3 && roll < 55 ? Blocks.POLISHED_BLACKSTONE : Mars.BASALT).get()", "(landed && stage < 3 && roll < 55 ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_BASALT)")
assert "Mars." not in part, re.findall(r".*Mars\..*", part)
wr(P+"landing/RocketShape.java", "package dev.holyalt.pocketsun.landing;\n\nimport net.minecraft.world.level.block.Blocks;\nimport net.minecraft.world.level.block.state.BlockState;\n\n/** Форма ракеты из обычных блоков игры. */\nfinal class RocketShape {\n"+part.rstrip()+"\n}\n")
wr(P+"landing/RedNetwork.java", '''package dev.holyalt.pocketsun.landing;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class RedNetwork {
    /** Сколько тиков ракета опускается. */
    static final int DESCENT = 236;

    public record Scene(BlockPos base, boolean full) implements CustomPacketPayload {
        public static final Type<Scene> TYPE = new Type<>(RedLanding.id("landing_scene"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Scene> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.base);
            buf.writeBoolean(p.full);
        }, buf -> new Scene(buf.readBlockPos(), buf.readBoolean()));

        @Override
        public Type<Scene> type() {
            return TYPE;
        }
    }

    /** 0 - высадиться после катсцены, 2 - сцена посадки началась. */
    public record Action(int kind) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(RedLanding.id("landing_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.of((buf, p) -> buf.writeVarInt(p.kind), buf -> new Action(buf.readVarInt()));

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("prologue-1");
        registrar.playToClient(Scene.TYPE, Scene.CODEC, (payload, context) -> LandingScene.expect(payload));
        registrar.playToServer(Action.TYPE, Action.CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.kind == 0) RedLanding.request(player);
            else if (payload.kind == 2) RedLanding.begin(player);
        });
    }
}
''')
wr(P+"landing/RedLanding.java", '''package dev.holyalt.pocketsun.landing;

import com.mojang.serialization.Codec;
import dev.holyalt.pocketsun.SunData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Высадка на пустой Марс, сложенный из обычных блоков. На этом первая часть кончается. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME)
public final class RedLanding {
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, id("mars"));
    private static final ResourceKey<DamageType> STAR = ResourceKey.create(Registries.DAMAGE_TYPE, id("star"));
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "pocketsun");
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> LANDED = ATTACHMENTS.register("landed", () -> AttachmentType.<Boolean>builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());
    private static final AttributeModifier GRAVITY = new AttributeModifier(id("mars_gravity"), -0.45, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath("pocketsun", name);
    }

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
        bus.addListener(RedNetwork::register);
    }

    public static DamageSource starDamage(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(STAR));
    }

    /** Место посадки и время до касания. */
    static class Site extends SavedData {
        boolean chosen, built, touched;
        int touchdown;
        BlockPos base = BlockPos.ZERO;

        static Site get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Site::new, Site::load), "pocketsun_landing");
        }

        static Site load(CompoundTag tag, HolderLookup.Provider registries) {
            Site site = new Site();
            site.chosen = tag.getBoolean("chosen");
            site.built = tag.getBoolean("built");
            site.touched = tag.getBoolean("touched");
            site.touchdown = tag.getInt("touchdown");
            site.base = BlockPos.of(tag.getLong("base"));
            return site;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putBoolean("chosen", chosen);
            tag.putBoolean("built", built);
            tag.putBoolean("touched", touched);
            tag.putInt("touchdown", touchdown);
            tag.putLong("base", base.asLong());
            return tag;
        }
    }

    static void request(ServerPlayer player) {
        if (SunData.get(player.server).isDestroyed() && !player.getData(LANDED.get())) land(player);
    }

    /** Заранее, пока идёт катсцена, выбирает ровное место и строит чанки вокруг. */
    public static void prepare(MinecraftServer server) {
        ServerLevel mars = server.getLevel(LEVEL);
        Site site = Site.get(server);
        if (mars == null || site.chosen) return;
        var generator = mars.getChunkSource().getGenerator();
        var random = mars.getChunkSource().randomState();
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < 40 && best > 2; i++) {
            int x = (int) (Math.cos(i * 2.4) * i * 20), z = (int) (Math.sin(i * 2.4) * i * 20), low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
            for (int[] d : new int[][]{{0, 0}, {-10, 0}, {8, 0}, {0, 8}, {0, -8}}) {
                int y = generator.getBaseHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, mars, random);
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            if (high - low >= best) continue;
            best = high - low;
            site.base = new BlockPos(x, (low + high + 1) / 2, z);
        }
        site.chosen = true;
        site.setDirty();
        mars.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(site.base), 4, site.base);
    }

    public static void land(ServerPlayer player) {
        ServerLevel mars = player.server.getLevel(LEVEL);
        if (mars == null) return;
        prepare(player.server);
        Site site = Site.get(player.server);
        if (!site.built) {
            site.built = true;
            site.touchdown = 800;
            pad(mars, site.base);
        }
        site.setDirty();
        player.setData(LANDED.get(), true);
        player.setGameMode(GameType.ADVENTURE);
        BlockPos spot = site.base.offset(-8, 0, 0);
        player.teleportTo(mars, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 90, 0);
        player.setRespawnPosition(LEVEL, spot, 90, true, false);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 4, false, false));
        PacketDistributor.sendToPlayer(player, new RedNetwork.Scene(site.base, !site.touched));
    }

    /** Ровная площадка из красного песка с тёмным кругом под соплами. */
    private static void pad(ServerLevel level, BlockPos base) {
        for (int x = -13; x <= 9; x++)
            for (int z = -9; z <= 9; z++) {
                double d = Math.sqrt(Math.pow(x < 0 ? x * 0.7 : x, 2) + z * z);
                if (d > 9.4) continue;
                for (int y = 0; y < 26; y++) if (!level.isEmptyBlock(base.offset(x, y, z))) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                for (int y = -1; y > -6; y--) if (y == -1 || level.isEmptyBlock(base.offset(x, y, z))) level.setBlock(base.offset(x, y, z), (y < -1 ? Blocks.RED_SANDSTONE : d < 4 ? Blocks.POLISHED_BLACKSTONE : Blocks.RED_SAND).defaultBlockState(), 2);
            }
    }

    static void begin(ServerPlayer player) {
        Site site = Site.get(player.server);
        if (site.built && !site.touched) site.touchdown = RedNetwork.DESCENT;
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != LEVEL || level.players().isEmpty()) return;
        Site site = Site.get(level.getServer());
        if (site.touchdown <= 0 || --site.touchdown > 0 || site.touched) return;
        site.touched = true;
        site.setDirty();
        for (int h = 0; h < RocketShape.HEIGHT; h++)
            for (int x = -6; x <= 5; x++)
                for (int z = -5; z <= 5; z++) {
                    BlockState state = RocketShape.part(4, x, h, z, true);
                    if (state != null) level.setBlock(site.base.offset(x, h, z), state, 2);
                }
        Vec3 at = Vec3.atBottomCenterOf(site.base);
        level.playSound(null, site.base, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 3, 0.5f);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.5, at.z, 120, 4, 0.4, 4, 0.03);
    }

    /** На Марсе всё легче. */
    @SubscribeEvent
    public static void gravity(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide || event.getEntity().tickCount % 10 != 0) return;
        boolean mars = event.getEntity().level().dimension() == LEVEL;
        AttributeInstance gravity = event.getEntity().getAttribute(Attributes.GRAVITY), fall = event.getEntity().getAttribute(Attributes.SAFE_FALL_DISTANCE);
        if (gravity == null || fall == null || gravity.hasModifier(GRAVITY.id()) == mars) return;
        if (mars) {
            gravity.addTransientModifier(GRAVITY);
            fall.addTransientModifier(new AttributeModifier(GRAVITY.id(), 4, AttributeModifier.Operation.ADD_VALUE));
        } else {
            gravity.removeModifier(GRAVITY.id());
            fall.removeModifier(GRAVITY.id());
        }
    }

    /** Кто вернулся в мир после высадки, снова видит её конец: ходить по Марсу в этой части нельзя. */
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getData(LANDED.get()) && player.level().dimension() == LEVEL) PacketDistributor.sendToPlayer(player, new RedNetwork.Scene(Site.get(player.server).base, false));
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.getData(LANDED.get()) || player.level().dimension() == LEVEL || !SunData.get(player.server).isDestroyed()) return;
        ServerLevel mars = player.server.getLevel(LEVEL);
        BlockPos spot = Site.get(player.server).base.offset(-8, 0, 0);
        if (mars == null) return;
        player.teleportTo(mars, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 90, 0);
        PacketDistributor.sendToPlayer(player, new RedNetwork.Scene(Site.get(player.server).base, false));
    }
}
''')
m = rd(P+"client/mars/MarsClient.java"); sky = m[m.index("    static class Sky extends"):m.index("    /** Небо спутника:")].replace("static class Sky", "final class RedSky", 1).replace("        Sky() {", "        RedSky() {", 1).replace(", storm)", ", 0f)")
sky = sky.replace("dev.holyalt.pocketsun.mars.Moons", "Moons"); wr(P+"landing/Moons.java", rd(P+"mars/Moons.java").replace("package dev.holyalt.pocketsun.mars;", "package dev.holyalt.pocketsun.landing;"))
sky = re.sub(r'.*"Air".*\n', '            shader.safeGetUniform("Air").set(0f, 0f, 0f, 0f);\n', sky)
sky = "\n".join(l[4:] if l.startswith("    ") else l for l in sky.rstrip().split("\n"))
# терраформирования в первой части нет
for a, b in (("0.04f * red", "0.04f"), ("0.015f * red", "0.015f"), ("0.07f * red", "0.07f")): assert a in sky or a[4:] in sky, a; sky = sky.replace(a, b)
sky = re.sub(r' *shader\.safeGetUniform\("Terra"\).*\n', "", sky); sky = re.sub(r" *(float red = 1 - blue|left \*= 1 - 0\.22f).*\n", "", sky); assert "blue()" not in sky and "wet" not in sky
wr(P+"landing/RedSky.java", "package dev.holyalt.pocketsun.landing;\n\n"+"".join(f"import {x};\n" for x in ("com.mojang.blaze3d.systems.RenderSystem", "com.mojang.blaze3d.vertex.BufferBuilder", "com.mojang.blaze3d.vertex.BufferUploader", "com.mojang.blaze3d.vertex.DefaultVertexFormat", "com.mojang.blaze3d.vertex.PoseStack", "com.mojang.blaze3d.vertex.Tesselator", "com.mojang.blaze3d.vertex.VertexFormat", "dev.holyalt.pocketsun.client.SunShaders", "net.minecraft.client.Camera", "net.minecraft.client.multiplayer.ClientLevel", "net.minecraft.client.renderer.DimensionSpecialEffects", "net.minecraft.client.renderer.LightTexture", "net.minecraft.client.renderer.ShaderInstance", "net.minecraft.world.phys.Vec3", "net.neoforged.api.distmarker.Dist", "net.neoforged.bus.api.SubscribeEvent", "net.neoforged.fml.common.EventBusSubscriber", "net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent", "org.joml.Matrix4f", "org.joml.Vector3f"))+"\n/** Небо Марса: пыльный день, голубой закат и две луны. */\n"+sky+'''

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class RedSkySetup {
    @SubscribeEvent
    public static void effects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(RedLanding.id("mars"), new RedSky());
    }
}
''')
# ---------------------------------------------------------------- ресурсы
A, D = "resources/assets/pocketsun/", "resources/data/pocketsun/"
def cp(p): os.makedirs(os.path.dirname(OUT+p), exist_ok=True); shutil.copy(SRC+p, OUT+p)
def js(p, o): wr(p, json.dumps(o, indent=1, ensure_ascii=False))
for p in ("blockstates", "models/block", "models/item"): cp(A+p+"/pocket_sun.json")
for t in re.findall(r'"pocketsun:([a-z_/]+)"', rd(A+"models/block/pocket_sun.json")+rd(A+"models/item/pocket_sun.json")):
    for e in (".png", ".png.mcmeta"):
        if os.path.exists(SRC+A+"textures/"+t+e): cp(A+"textures/"+t+e)
cp(A+"blockstates/scorched_rock.json"); cp("resources/data/minecraft/tags/block/mineable/pickaxe.json")
js("resources/data/minecraft/tags/block/mineable/pickaxe.json", {"values": ["pocketsun:scorched_rock"]})
for k in range(3): cp(A+f"models/block/scorched_rock_{k}.json"); [cp(A+f"textures/block/scorched_rock_{k}.png"+e) for e in ("", ".mcmeta") if os.path.exists(SRC+A+f"textures/block/scorched_rock_{k}.png"+e)]
for n in ("steam", "ember_ash"):
    cp(A+f"particles/{n}.json"); [cp(A+"textures/particle/"+x) for x in os.listdir(SRC+A+"textures/particle") if x.startswith(n)]
for f in os.listdir(SRC+A+"shaders/core"):
    if not f.startswith("mars_dust"): cp(A+"shaders/core/"+f)
snd = {k: v for k, v in json.loads(rd(A+"sounds.json")).items() if k in ("music_0", "music_1", "music_2", "music_3", "last_seconds", "earth_crack", "earth_boom", "moon_boom", "finale", "shockwave", "rocket_land", "entry", "hatch")}
js(A+"sounds.json", snd); [cp(A+f"sounds/{k}.ogg") for k in snd]
code = "".join(open(os.path.join(r, f)).read() for r, _, fs in os.walk(OUT+"java") for f in fs); lits = {x for x in re.findall(r'"((?:pocketsun|death|block|item)\.[a-z0-9_.]+)"', code)}
EXTRA = {"ru_ru": "В главное меню", "en_us": "Main menu", "uk_ua": "До головного меню"}
for l in EXTRA:
    j = json.loads(rd(A+f"lang/{l}.json")); o = {k: v for k, v in j.items() if "pocket_sun" in k or "scorched" in k or "star" in k and k.startswith("death") or any(k == x or x.endswith(".") and k.startswith(x) for x in lits)}; o["pocketsun.prologue.menu"] = EXTRA[l]; js(A+f"lang/{l}.json", o)
cp(D+"damage_type/star.json"); cp(D+"dimension_type/mars.json")
for f in os.listdir(SRC+"resources/data/minecraft/tags/damage_type"):
    o = json.loads(rd("resources/data/minecraft/tags/damage_type/"+f)); o["values"] = [v for v in o["values"] if v == "pocketsun:star"]
    if o["values"]: js("resources/data/minecraft/tags/damage_type/"+f, o)
BLK = {"mars_ice": "minecraft:packed_ice", "mars_stone": "minecraft:terracotta", "mars_basalt": "minecraft:smooth_basalt", "mars_regolith": "minecraft:red_sand", "ochre_stone": "minecraft:orange_terracotta", "mars_sand": "minecraft:red_sand", "pale_stone": "minecraft:white_terracotta", "salt_crust": "minecraft:calcite"}
# вулканы есть только в полном моде: их генератор написан в его коде
n_ = json.loads(rd(D+"worldgen/noise_settings/mars.json")); r_ = n_["noise_router"]; r_["continents"] = r_["continents"]["when_out_of_range"]; b_ = r_["final_density"]["argument"]["argument2"]["argument"]; b_["argument"] = b_["argument"]["argument1"]
def calm(o):
    if isinstance(o, list): return [calm(x) for x in o if "olympus_plateau" not in json.dumps(x.get("if_true", "") if isinstance(x, dict) else "")]
    return {k: calm(v) for k, v in o.items()} if isinstance(o, dict) else o
n_["surface_rule"] = calm(n_["surface_rule"]); t = json.dumps(n_, indent=1)
for a, b in BLK.items(): t = t.replace(f'"Name": "pocketsun:{a}"', f'"Name": "{b}"')
assert '"Name": "pocketsun' not in t; wr(D+"worldgen/noise_settings/mars.json", t); d_ = json.loads(rd(D+"dimension/mars.json")); s_ = d_["generator"]["biome_source"]; s_["biomes"] = [x for x in s_["biomes"] if "olympus" not in x["biome"]]; js(D+"dimension/mars.json", d_)
for k in ("density_function/mars", "noise"): [cp(D+f"worldgen/{k}/{f}") for f in os.listdir(SRC+D+f"worldgen/{k}") if "volcano" not in f]
o_ = json.loads(rd(D+"worldgen/density_function/mars/offset.json")); o_["argument"]["argument"] = o_["argument"]["argument"]["argument1"]; js(D+"worldgen/density_function/mars/offset.json", o_)
for f in os.listdir(SRC+D+"worldgen/biome"):
    if "olympus" in f: continue
    o = json.loads(rd(D+"worldgen/biome/"+f)); o["features"] = []; o["spawners"] = {}; o["effects"].pop("music", None); o.pop("creature_spawn_probability", None); js(D+"worldgen/biome/"+f, o)
js("resources/pack.mcmeta", {"pack": {"description": "Collapse planet: Prologue", "pack_format": 34}}); cp("resources/pocketsun_logo.png")
t = rd("resources/META-INF/neoforge.mods.toml"); t = t.replace('displayName = "Collapse planet"', 'displayName = "Collapse planet: Prologue"'); t = re.sub(r'\[\[mixins\]\]\nconfig = .*\n\n', "", t); t = re.sub(r'description = ".*"', 'description = "Поставьте Солнце, попрощайтесь с Землёй и высадитесь на Марс. Продолжение следует."', t); t = re.sub(r'\n\[\[dependencies\.pocketsun\]\]\nmodId = "ad_astra"[\s\S]*', "\n", t); wr("resources/META-INF/neoforge.mods.toml", t)
g = open("build.gradle").read(); g = g.replace("collapse-planet-neoforge", "collapse-planet-prologue-neoforge"); g = re.sub(r"repositories \{[\s\S]*?\n\}\n\n", "", g); g = re.sub(r"dependencies \{[\s\S]*?\n\}\n\n", "", g); open("prologue/build.gradle", "w").write(g)
shutil.copy("settings.gradle", "prologue/settings.gradle") if os.path.exists("settings.gradle") else None
if os.path.exists("gradle.properties"): shutil.copy("gradle.properties", "prologue/")
open("prologue/README.md", "w").write("# Collapse planet: Prologue\n\nПервая часть мода отдельно: Солнце, гибель Земли, полёт и высадка на Марс. Марсианских блоков, предметов и существ здесь нет, планета сложена из обычных блоков игры.\n\nПапка создаётся скриптом `tools/make_prologue.py`. Ставьте либо эту часть, либо полный мод, но не оба сразу.\n")
print("prologue ok", len(code), "java chars", {k: len(json.load(open(OUT+A+f'lang/{k}.json'))) for k in EXTRA})
for n in ("moon_sky", "voyage", "beyond", "venus_sky", "star_map", "glass", "telescope", "far_sky", "mercury_sky", "ice_sky", "deep", "rock", "voyager"):                       # космос после Марса первой части не нужен
    for e in ("fsh", "json", "vsh"): os.path.exists(OUT+f"resources/assets/pocketsun/shaders/core/{n}.{e}") and os.remove(OUT+f"resources/assets/pocketsun/shaders/core/{n}.{e}")
os.makedirs(OUT+"resources/data/pocketsun/recipe", exist_ok=True); shutil.copy(SRC+"resources/data/pocketsun/recipe/pocket_sun.json", OUT+"resources/data/pocketsun/recipe/pocket_sun.json")
