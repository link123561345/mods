package dev.holyalt.pocketsun;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class Countdown {
    private static final int CHECKS_PER_TICK = 40000;
    private static final int BLOCKS_PER_TICK = 900;
    // Смещения блоков, отсортированные по "рваному" расстоянию до центра.
    private static int[] offsets;
    private static int[] ends;
    private static int offsetsRadius = -1;

    private Countdown() {
    }

    static void start(ServerLevel level, BlockPos pos) {
        SunData data = SunData.get(level.getServer());
        if (data.isIdle()) {
            data.phase = SunData.Phase.COUNTDOWN;
            data.pos = pos.immutable();
            data.ticks = Timeline.DURATION;
            data.cursor = 0;
            data.setDirty();
            level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("pocketsun.started"), false);
            sync(level.getServer(), data);
        }
    }

    static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        SunData data = SunData.get(server);
        if (data.phase == SunData.Phase.COUNTDOWN) {
            data.ticks--;
            data.setDirty();
            if (data.ticks <= 0) {
                erupt(server, data);
                return;
            }
            ServerLevel level = server.overworld();
            int elapsed = Timeline.DURATION - data.ticks;
            clear(level, data, elapsed);
            flares(level, data, elapsed);
            shockwave(level, data, elapsed);
            starBody(level, data, elapsed);
            effects(level, data, elapsed);
            if (data.ticks % 10 == 0) sync(server, data);
        } else if (data.phase == SunData.Phase.ERUPTION) {
            data.ticks--;
            data.setDirty();
            int passed = Timeline.ERUPTION - data.ticks;
            clear(server.overworld(), data, Timeline.DURATION);
            if (passed == 30 || passed == 70 || passed == 130) playForEveryone(server, SoundEvents.GENERIC_EXPLODE.value());
            if (data.ticks <= 0) {
                data.phase = SunData.Phase.DESTROYED;
                sync(server, data);
                server.getPlayerList().getPlayers().forEach(Countdown::showFinale);
                dev.holyalt.pocketsun.mars.Landing.prepare(server);
            } else if (data.ticks % 10 == 0) {
                sync(server, data);
            }
        }
    }

    private static void sync(MinecraftServer server, SunData data) {
        SunSyncPayload payload = new SunSyncPayload(data.pos, data.phase.ordinal(), data.ticks, (Integer) PocketSun.RADIUS.get());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, payload, new CustomPacketPayload[0]);
        }
    }

    /** Распаковывает смещение блока от центра. */
    static void locate(BlockPos.MutableBlockPos at, BlockPos center, int packed) {
        at.setWithOffset(center, (packed >>> 18) - 256, (packed >>> 9 & 511) - 256, (packed & 511) - 256);
    }

    static int hash(int x, int y, int z) {
        int h = x * 73428767 ^ y * 9122831 ^ z * 4384243;
        h ^= h >>> 13;
        h *= 1274126177;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    private static int key(int x, int y, int z) {
        return (int) ((Math.sqrt(x * x + y * y + z * z) + (hash(x, y, z) % 1000) / 1000.0 * 2.5) * 4);
    }

    private static void prepare(int r) {
        if (offsetsRadius == r) return;
        int[] next = new int[(int) ((r + 3) * 4) + 8];
        for (int x = -r; x <= r; x++)
            for (int y = -r; y <= r; y++)
                for (int z = -r; z <= r; z++)
                    if (x * x + y * y + z * z <= r * r) next[key(x, y, z) + 1]++;
        for (int i = 1; i < next.length; i++) next[i] += next[i - 1];
        int[] result = new int[next[next.length - 1]];
        int[] write = next.clone();
        for (int x = -r; x <= r; x++)
            for (int y = -r; y <= r; y++)
                for (int z = -r; z <= r; z++)
                    if (x * x + y * y + z * z <= r * r)
                        result[write[key(x, y, z)]++] = (x + 256) << 18 | (y + 256) << 9 | (z + 256);
        offsets = result;
        ends = next;
        offsetsRadius = r;
    }

    private static boolean protectedBlock(BlockState state) {
        return state.isAir() || state.is((Block) PocketSun.SUN.get());
    }

    private static void clear(ServerLevel level, SunData data, int elapsed) {
        int max = (Integer) PocketSun.RADIUS.get();
        if (max <= 0) return;
        // жар идёт чуть дальше самого разрушения
        prepare(max + HeatFront.MARGIN);
        float front = Timeline.front(elapsed, max);
        // ends[k] - сколько смещений имеют ключ меньше k
        int allowed = ends[Math.min(ends.length - 1, (int) (front * 4) + (elapsed >= Timeline.DURATION ? 6 : 0))];
        HeatFront.begin(data.pos, data.cursor);
        HeatFront.spread(level, data.pos, offsets, ends, front);
        int checks = 0;
        int removed = 0;
        BlockPos.MutableBlockPos target = new BlockPos.MutableBlockPos();
        while (data.cursor < allowed && checks < CHECKS_PER_TICK && removed < BLOCKS_PER_TICK) {
            int packed = offsets[data.cursor++];
            checks++;
            int x = (packed >>> 18) - 256, y = (packed >>> 9 & 511) - 256, z = (packed & 511) - 256;
            target.setWithOffset(data.pos, x, y, z);
            if (level.isOutsideBuildHeight(target) || !level.isLoaded(target) || protectedBlock(level.getBlockState(target))) continue;
            BlockState old = level.getBlockState(target);
            if (!HeatFront.evaporate(level, data.pos, target, old)) {
                if (old.is(PocketSun.SCORCHED.get())) HeatFront.crumble(level, data.pos, target, 0.4f);
                level.setBlock(target, Blocks.AIR.defaultBlockState(), 18);
            } else if (!level.getBlockState(target).isAir()) level.setBlock(target, Blocks.AIR.defaultBlockState(), 18);
            removed++;
            // оплавленная корка под снятым блоком
            if (hash(x, y, z) % 17 == 0) {
                target.setWithOffset(data.pos, x, y - 1, z);
                if (!level.isOutsideBuildHeight(target) && !protectedBlock(level.getBlockState(target))) {
                    level.setBlock(target, (hash(x, y, z) % 2 == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : PocketSun.SCORCHED.get().defaultBlockState().setValue(ScorchedBlock.HEAT, 1)), 18);
                }
            }
        }
    }

    private static void flares(ServerLevel level, SunData data, int elapsed) {
        int max = (Integer) PocketSun.RADIUS.get();
        BlockPos.MutableBlockPos target = new BlockPos.MutableBlockPos();
        for (Timeline.Flare flare : Timeline.flares(data.pos.asLong(), elapsed, max)) {
            if (flare.age < 2 || flare.age > Timeline.FLARE_GROW || flare.age % 2 != 0) continue;
            float from = (flare.age - 2) / (float) Timeline.FLARE_GROW;
            float to = flare.age / (float) Timeline.FLARE_GROW;
            int steps = Math.max(1, (int) Math.ceil((to - from) * flare.length));
            for (int i = 1; i <= steps; i++) {
                float[] p = flare.point(from + (to - from) * i / steps);
                int x = Math.round(p[0]), y = Math.round(p[1]), z = Math.round(p[2]);
                target.setWithOffset(data.pos, x, y, z);
                if (level.isOutsideBuildHeight(target) || !level.isLoaded(target)) continue;
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(target).inflate(2.0))) {
                    entity.igniteForSeconds(6.0F);
                    entity.hurt(dev.holyalt.pocketsun.mars.MarsDamage.of(level, dev.holyalt.pocketsun.mars.MarsDamage.STAR, null), 5.0F);
                }
                if (max > 0) burn(level, data.pos, target, x, y, z);
            }
        }
    }

    private static void burn(ServerLevel level, BlockPos center, BlockPos.MutableBlockPos target, int x, int y, int z) {
        for (int ox = -1; ox <= 1; ox++)
            for (int oy = -1; oy <= 1; oy++)
                for (int oz = -1; oz <= 1; oz++) {
                    if (Math.abs(ox) + Math.abs(oy) + Math.abs(oz) > 1) continue;
                    target.setWithOffset(center, x + ox, y + oy, z + oz);
                    if (!level.isOutsideBuildHeight(target) && !protectedBlock(level.getBlockState(target))) {
                        level.setBlock(target, Blocks.AIR.defaultBlockState(), 18);
                    }
                }
        // огонь на первой твёрдой поверхности под дугой
        for (int down = 2; down <= 8; down++) {
            target.setWithOffset(center, x, y - down, z);
            if (level.isOutsideBuildHeight(target)) return;
            if (!level.getBlockState(target).isAir()) {
                if (level.getBlockState(target).is((Block) PocketSun.SUN.get())) return;
                target.setWithOffset(center, x, y - down + 1, z);
                if (level.getBlockState(target).isAir()) level.setBlock(target, Blocks.FIRE.defaultBlockState(), 18);
                return;
            }
        }
    }

    /** Звезда плотная: мобов выталкивает на поверхность, прикосновение обжигает. Игрока выталкивает его клиент. */
    private static void starBody(ServerLevel level, SunData data, int elapsed) {
        float radius = Timeline.starRadius(elapsed);
        Vec3 centre = Vec3.atCenterOf(data.pos);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(data.pos).inflate(radius + 1))) {
            if (entity.isSpectator()) continue;
            Vec3 away = entity.position().add(0, entity.getBbHeight() * 0.5, 0).subtract(centre);
            double depth = radius + entity.getBbHeight() * 0.4 - away.length();
            if (depth < -0.4) continue;
            entity.igniteForSeconds(4.0F);
            if (elapsed % 10 == 0) entity.hurt(dev.holyalt.pocketsun.mars.MarsDamage.of(level, dev.holyalt.pocketsun.mars.MarsDamage.STAR, null), 4.0F);
            if (depth > 0 && !(entity instanceof ServerPlayer)) {
                Vec3 out = away.lengthSqr() < 1.0E-3 ? new Vec3(1, 0, 0) : away.normalize();
                entity.setDeltaMovement(out.x * 0.5, Math.max(0.15, out.y * 0.4), out.z * 0.5);
                entity.hurtMarked = true;
            }
        }
    }

    // кого текущая волна уже отбросила
    private static final Set<UUID> pushed = new HashSet<>();
    private static int pushedWave = -1;

    private static void shockwave(ServerLevel level, SunData data, int elapsed) {
        int start = Timeline.waveStart(elapsed);
        if (start != pushedWave) {
            pushedWave = start;
            pushed.clear();
        }
        float radius = Timeline.waveRadius(elapsed - start);
        float reach = Timeline.waveReach(start);
        if (radius > reach + Timeline.WAVE_SPEED) return;
        Vec3 centre = Vec3.atCenterOf(data.pos);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(data.pos).inflate(radius))) {
            if (entity.isSpectator()) continue;
            Vec3 away = entity.position().add(0, entity.getBbHeight() * 0.5, 0).subtract(centre);
            float distance = (float) away.length();
            // отстающих больше чем на 4 блока волна уже прошла
            if (distance > radius || distance < radius - 4 - Timeline.WAVE_SPEED || !pushed.add(entity.getUUID())) continue;
            float push = Timeline.wavePush(start, distance);
            Vec3 flat = new Vec3(away.x, 0, away.z);
            flat = flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize().scale(push);
            entity.setDeltaMovement(entity.getDeltaMovement().add(flat.x, 0.25 + push * 0.28, flat.z));
            entity.hurtMarked = true;
        }
    }

    private static void effects(ServerLevel level, SunData data, int elapsed) {
        if (level.isLoaded(data.pos) && data.ticks % 10 == 0) {
            level.getEntitiesOfClass(LivingEntity.class, new AABB(data.pos).inflate(6.0)).forEach(entity -> entity.igniteForSeconds(3.0F));
        }
        if (elapsed % Timeline.STAGE_TICKS == 0) {
            playForEveryone(level.getServer(), SoundEvents.GENERIC_EXPLODE.value());
        }
        if (data.ticks % 20 == 0 && data.ticks > 200) {
            playForEveryone(level.getServer(), SoundEvents.WARDEN_HEARTBEAT);
        }
    }

    private static void playForEveryone(MinecraftServer server, SoundEvent sound) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.playNotifySound(sound, SoundSource.MASTER, 1.0F, 1.0F);
        }
    }

    private static void erupt(MinecraftServer server, SunData data) {
        data.phase = SunData.Phase.ERUPTION;
        data.ticks = Timeline.ERUPTION;
        data.setDirty();
        playForEveryone(server, SoundEvents.GENERIC_EXPLODE.value());
        server.getPlayerList().getPlayers().forEach(player -> player.setGameMode(GameType.SPECTATOR));
        sync(server, data);
    }

    private static void showFinale(ServerPlayer player) {
        player.setGameMode(GameType.SPECTATOR);
        PacketDistributor.sendToPlayer(player, FinalePayload.INSTANCE, new CustomPacketPayload[0]);
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SunData.Phase phase = SunData.get(player.server).phase;
            if (phase == SunData.Phase.DESTROYED && !player.getData(dev.holyalt.pocketsun.mars.Mars.LANDED.get())) showFinale(player);
            if (phase == SunData.Phase.ERUPTION) player.setGameMode(GameType.SPECTATOR);
        }
    }

    static void onServerStopped(ServerStoppedEvent event) {
    }

    /** Земля снова целая: солнце больше не считается. Возвращает место, где оно взошло. */
    public static BlockPos heal(MinecraftServer server) {
        SunData data = SunData.get(server);
        data.phase = SunData.Phase.IDLE;
        data.setDirty();
        if (server.overworld().getBlockState(data.pos).is((Block) PocketSun.SUN.get())) server.overworld().removeBlock(data.pos, false);
        sync(server, data);
        return data.pos;
    }

    static boolean restore(MinecraftServer server) {
        SunData data = SunData.get(server);
        if (data.phase != SunData.Phase.DESTROYED && data.phase != SunData.Phase.ERUPTION) {
            return false;
        }
        data.phase = SunData.Phase.IDLE;
        data.setDirty();
        if (server.overworld().getBlockState(data.pos).is((Block) PocketSun.SUN.get())) {
            server.overworld().removeBlock(data.pos, false);
        }
        sync(server, data);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.setGameMode(GameType.SURVIVAL);
            player.setData(dev.holyalt.pocketsun.mars.Mars.LANDED.get(), false);
            if (dev.holyalt.pocketsun.mars.Space.harsh(player.level())) {
                BlockPos home = server.overworld().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, server.overworld().getSharedSpawnPos());
                player.teleportTo(server.overworld(), home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0, 0);
                player.setRespawnPosition(null, null, 0, false, false);
            }
        }
        return true;
    }
}
