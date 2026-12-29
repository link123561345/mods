package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.SunData;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Правила Марса: кислород, слабая гравитация, пылевые бури, дождь из обломков Земли. */
@EventBusSubscriber(modid = "pocketsun")
public final class MarsEvents {

    static void award(ServerPlayer player, String name) {
        AdvancementHolder holder = player.server.getAdvancements().get(Mars.id("mars/" + name));
        if (holder != null) player.getAdvancements().award(holder, "done");
    }

    static void title(ServerPlayer player, String title, String subtitle) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 80, 30));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(subtitle)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(title)));
    }

    static void gravity(LivingEntity entity) {
        double less = Space.gravity(entity.level());
        modify(entity.getAttribute(Attributes.GRAVITY), new AttributeModifier(Mars.id("mars_gravity"), less, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        modify(entity.getAttribute(Attributes.SAFE_FALL_DISTANCE), new AttributeModifier(Mars.id("mars_fall"), less < -0.7 ? 30 : less < -0.3 ? 4 : 0, AttributeModifier.Operation.ADD_VALUE));
    }

    /** Меняет поправку, только если она другая: у каждого тела своё притяжение. */
    private static void modify(AttributeInstance attribute, AttributeModifier modifier) {
        if (attribute == null) return;
        AttributeModifier old = attribute.getModifier(modifier.id());
        if (old == null ? modifier.amount() == 0 : old.amount() == modifier.amount()) return;
        attribute.removeModifier(modifier.id());
        if (modifier.amount() != 0) attribute.addTransientModifier(modifier);
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof LivingEntity living) gravity(living);
    }

    @SubscribeEvent
    public static void player(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 == 0) gravity(player);
        Base.doors(player);
        if (!Space.harsh(player.level())) return;
        boolean mars = player.level().dimension() == Mars.LEVEL;
        MarsData data = MarsData.get(player.server);
        int air = player.getData(Mars.AIR.get()), max = Oxygen.capacity(player);
        boolean safe = Oxygen.breathable(player.level(), BlockPos.containing(player.getEyePosition())) || player.getVehicle() instanceof Rover rover && rover.givesAir() || player.getVehicle() instanceof Flight.Ship || Safe.on(player);
        if (player.isAlive() && !player.isCreative() && !player.isSpectator()) {
            if (safe) air += 40;
            else {
                double use = (Oxygen.hasHelmet(player) ? mars && data.storm > 0 ? 1.5 : 1 : 40) * PocketSun.OXYGEN_USE.get() * Rules.share(Rules.AIR) * (mars ? Terra.thin(data.terra) : 1);
                air -= (int) use + (player.getRandom().nextDouble() < use % 1 ? 1 : 0);
            }
            air = Math.max(0, Math.min(max, air));
            if (air == 0 && player.tickCount % 20 == 0) player.hurt(MarsDamage.of(player.level(), MarsDamage.NO_AIR, null), 3);
        } else air = max;
        player.setData(Mars.AIR.get(), air);
        int shield = Radiation.tick(player);
        if (Venus.here(player.level())) {
            Venus.player(player, safe);
            if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, data.venusWeather == Venus.GALE, data.venusWeather, 0, Venus.celsius(player.getY()), Math.max(0, Venus.pressure(player.getY())), shield));
            return;
        }
        if (Mercury.here(player.level())) {
            if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, data.mercuryWeather == Mercury.FLARE, data.mercuryWeather, data.coreLeft > 0 ? 2 : data.coreNext <= Mercury.HUM ? 1 : 0, Mercury.celsius(player.serverLevel(), BlockPos.containing(player.getEyePosition())), data.mercuryShift, shield));
            // у ядра и в полярной тени открываются достижения
            if (player.tickCount % 40 == 0 && player.isAlive() && !player.isSpectator()) {
                if (Mercury.equipped(player.level(), BlockPos.containing(player.getEyePosition()))) award(player, "climate");
                if (player.getY() < MercuryShape.CORE - 4) award(player, "core");
                if (player.level().getBiome(player.blockPosition()).is(Mercury.SHADOW)) award(player, "eternal_shadow");
            }
            return;
        }
        if (Belt.here(player.level())) {
            Belt.player(player);
            if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, false, 0, 0, -110, 0, shield));
            return;
        }
        if (Jupiter.here(player.level())) {
            Jupiter.player(player);
            if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, data.jupiterLeft > 0, data.jupiterLeft > 0 ? 2 : data.jupiterNext <= Jupiter.WARN ? 1 : 0, 0, Jupiter.celsius(player.getY()), Math.max(0, Jupiter.pressure(player.getY())), shield));
            return;
        }
        if (IceGiant.here(player.level())) {
            IceGiant.player(player);
            boolean rough = IceGiant.rough(player.serverLevel());
            if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, rough, rough ? 2 : IceGiant.next(player.serverLevel()) <= IceGiant.WARN ? 1 : 0, 0, IceGiant.celsius(player.level(), player.getY()), Math.max(0, Jupiter.pressure(player.getY())), shield));
            return;
        }
        if (Saturn.here(player.level())) {
            Saturn.player(player);
            if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, data.saturnLeft > 0, data.saturnLeft > 0 ? 2 : data.saturnNext <= Saturn.WARN ? 1 : 0, 0, Saturn.celsius(player.getY()), Math.max(0, Jupiter.pressure(player.getY())), shield));
            return;
        }
        if (Galilean.here(player.level())) {
            Galilean.player(player);
            if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, Tide.raining(player.serverLevel()) || Dwarfs.rough(player.serverLevel()), Tide.raining(player.serverLevel()) || Dwarfs.rough(player.serverLevel()) ? 2 : player.level().dimension() == Space.TITAN && data.titanNext <= Tide.WARN || Dwarfs.warned(player.serverLevel()) ? 1 : 0, 0, Galilean.celsius(player.level(), BlockPos.containing(player.getEyePosition())), 0, shield));
            return;
        }
        Static.player(player, mars && data.storm > 0, safe && !(player.getVehicle() instanceof Rover));
        if (player.tickCount % 10 == 0) PacketDistributor.sendToPlayer(player, new MarsNetwork.Status(air, max, safe, mars && data.storm > 0, mars ? data.weather : 0, player.getData(Mars.CHARGE.get()), Math.round(data.terra * 10), data.aim > 0 ? data.mirrors : 0, shield));
    }

    /** Водитель чинит и заправляет марсоход, не выходя из него. */
    @SubscribeEvent
    public static void service(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity().getVehicle() instanceof Rover rover) || event.getLevel().isClientSide || !rover.service(event.getEntity(), event.getItemStack())) return;
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static final java.util.Map<String, Integer> SPANS = java.util.Map.of("sun_temple", 34, "ark", 38, "catacombs", 20, "observatory", 34, "frost_crypt", 20, "mine", 20, "citadel", 46);

    /** Первый вход в подземелье: название и облёт. Опирается на достижение, поэтому показывается один раз. */
    @SubscribeEvent
    public static void discovered(net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementEarnEvent event) {
        String name = event.getAdvancement().id().getPath().replace("mars/", "");
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getAdvancement().id().getNamespace().equals("pocketsun") || !SPANS.containsKey(name)) return;
        var structure = player.serverLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(Mars.id(name));
        if (structure == null) return;
        String text = "pocketsun.place." + name;
        var start = player.serverLevel().structureManager().getStructureWithPieceAt(player.blockPosition(), structure);
        if (!PocketSun.SCENES.get() || player.isPassenger() || !start.isValid() || !(start.getPieces().get(0) instanceof Ruins.Piece piece)) {
            title(player, text, text + ".sub");
            return;
        }
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 160, 4, false, false));
        PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(3, piece.origin(), SPANS.get(name), text));
    }

    @SubscribeEvent
    public static void moons(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && (Space.moon(level) || Belt.here(level))) Base.tick(level);
    }

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Mars.LEVEL || level.players().isEmpty()) return;
        MarsData data = MarsData.get(level.getServer());
        data.setDirty();
        Base.tick(level);
        Quake.tick(level, data);
        Terra.tick(level, data);
        Awake.tick(level, data);
        if (data.touchdown > 0 && --data.touchdown == 0 && !data.touched) Rocket.touch(level, data);
        // влажная почва больше не поднимается в воздух
        if (!PocketSun.STORMS.get() || data.terra >= Terra.RAIN) data.storm = 0;
        else if (data.storm > 0) {
            data.storm--;
            if (level.getGameTime() % 10 == 0) storm(level);
            if (data.storm == 0) {
                data.nextStorm = Rules.gap(14000 + level.random.nextInt(16000));
                say(level, "pocketsun.storm.over");
            }
        } else if (--data.nextStorm <= 0) {
            // бури приходят ночью
            if (level.isNight() || data.nextStorm < -12000) {
                data.storm = 2400 + level.random.nextInt(2400);
                say(level, "pocketsun.storm.start");
            }
        } else if (data.nextStorm == 600) say(level, "pocketsun.storm.soon");
        Weather.tick(level, data);
        if (PocketSun.METEORS.get() && --data.nextMeteor <= 0) {
            data.nextMeteor = Rules.gap((6000 + level.random.nextInt(9000)) * (data.terra >= Terra.RAIN ? 4 : 1));
            meteor(level);
        }
    }

    static void say(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable(key), true);
    }

    /** Ветер толкает тех, кто под открытым небом, и срывает незакреплённое. */
    private static void storm(ServerLevel level) {
        double angle = level.getGameTime() / 900.0;
        for (ServerPlayer player : level.players()) {
            BlockPos pos = player.blockPosition();
            if (player.isSpectator() || Oxygen.breathable(level, pos)) continue;
            if (level.canSeeSky(pos.above()) && !player.isCreative()) {
                double gust = 0.10 + 0.12 * level.random.nextDouble();
                player.setDeltaMovement(player.getDeltaMovement().add(new Vec3(Math.cos(angle) * gust, 0.01, Math.sin(angle) * gust)));
                player.hurtMarked = true;
            }
            for (int i = 0; i < 6; i++) {
                BlockPos top = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos.offset(level.random.nextInt(49) - 24, 0, level.random.nextInt(49) - 24)).below();
                BlockState state = level.getBlockState(top);
                if (state.is(Mars.LOOSE)) level.destroyBlock(top, true);
            }
        }
    }

    private static void meteor(ServerLevel level) {
        ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
        MarsData data = MarsData.get(level.getServer());
        for (int i = 0; i < 12; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2, far = 45 + level.random.nextDouble() * 45;
            BlockPos at = near.blockPosition().offset((int) (Math.cos(angle) * far), 0, (int) (Math.sin(angle) * far));
            if (!level.isLoaded(at)) continue;
            BlockPos target = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
            boolean crowded = level.players().stream().anyMatch(p -> p.blockPosition().closerThan(target, 28));
            if (crowded || Oxygen.nearRoom(level, target, 44) || data.built && data.crash.closerThan(target, 48) || !MarsFeatures.ground(level.getBlockState(target.below()))) continue;
            // чаще падает настоящий метеорит, реже кусок Земли
            boolean iron = level.random.nextInt(100) < 58;
            Meteor.launch(level, target, iron);
            say(level, iron ? "pocketsun.meteorite" : "pocketsun.meteor");
            return;
        }
    }

    /** Растения растут только там, где есть воздух. */
    @SubscribeEvent
    public static void grow(CropGrowEvent.Pre event) {
        if (event.getLevel() instanceof ServerLevel level && Space.harsh(level) && !Oxygen.breathable(level, event.getPos()) && !Terra.fertile(level, event.getPos())) event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
    }

    /** Саженцы ждут того же воздуха, что и посевы. */
    @SubscribeEvent
    public static void tree(net.neoforged.neoforge.event.level.BlockGrowFeatureEvent event) {
        if (event.getLevel() instanceof ServerLevel level && Space.harsh(level) && !Oxygen.breathable(level, event.getPos()) && !Terra.fertile(level, event.getPos())) event.setCanceled(true);
    }

    /** Сон на Марсе переводит общие часы. */
    @SubscribeEvent
    public static void sleep(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel level && Space.harsh(level)) level.getServer().overworld().setDayTime(event.getNewTime());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.getData(Mars.LANDED.get())) return;
        MarsData data = MarsData.get(player.server);
        ServerLevel mars = player.server.getLevel(Mars.LEVEL);
        if (mars == null || !data.built) return;
        player.setData(Mars.AIR.get(), Oxygen.BASE);
        if (Flight.home(player)) return;
        // Земли больше нет: если кровать потеряна, возвращаемся к ракете
        if (player.level().dimension() == Mars.LEVEL) Landing.helmet(player);
        else if (SunData.get(player.server).isDestroyed()) Landing.arrive(player, mars, data.crash);
    }

    @SubscribeEvent
    public static void touch(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && player.level().dimension() == Mars.LEVEL) Static.touch(player, event.getPos());
    }

    /** Жаростойкому скафандру не страшны ни раскалённый камень, ни огонь, а лава прожигает его медленно. */
    @SubscribeEvent
    public static void fireproof(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE) || Radiation.tier(player) < 3) return;
        if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.LAVA)) event.setAmount(event.getAmount() * 0.35f);
        else event.setCanceled(true);
    }

    /** Кремниевые черви чуют, где копают. */
    @SubscribeEvent
    public static void dig(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Mars.LEVEL) Wild.dig(level, Vec3.atCenterOf(event.getPos()));
    }

    @SubscribeEvent
    public static void stopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        Base.flush();
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        Oxygen.clear();
        Static.clear();
        Terra.clear();
        Awake.clear();
        Venus.clear();
        Flight.clear();
        Safe.clear();
        WeatherStation.clear();
        Hub.clear();
        Journal.clear();
    }
}
