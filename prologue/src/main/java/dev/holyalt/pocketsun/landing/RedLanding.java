package dev.holyalt.pocketsun.landing;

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
