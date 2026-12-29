package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.PocketSun;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.network.PacketDistributor;

/** Марсотрясение: предвестник, толчки, трещина, которая расходится по равнине, и пещера с редкой рудой на её дне. */
public final class Quake {
    /** Тики от начала толчков: когда трещина начинает раскрываться и сколько раскрывается. */
    private static final int OPEN = 40, CARVE = 120, TOTAL = 230, HINT = 160;

    static void tick(ServerLevel level, MarsData data) {
        if (data.quake > 0) {
            run(level, data, TOTAL - data.quake);
            data.quake--;
            return;
        }
        if (!PocketSun.QUAKES.get()) return;
        data.nextQuake--;
        // предвестник чувствуют все, где бы они ни были
        if (data.nextQuake == HINT) for (ServerPlayer player : level.players()) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MarsNetwork.Shake(player.blockPosition(), 0, 50));
        if (data.nextQuake <= 0) start(level, data, 0);
    }

    /** power от 1 до 3; 0 - выбрать самим. */
    static void start(ServerLevel level, MarsData data, int power) {
        RandomSource random = level.random;
        int roll = random.nextInt(100);
        data.quakePower = power > 0 ? power : roll < 50 ? 1 : roll < 85 ? 2 : 3;
        data.quakeSeed = random.nextInt();
        data.quake = TOTAL;
        data.nextQuake = Rules.gap(26000 + random.nextInt(34000));
        data.quakeAt = null;
        ServerPlayer near = level.players().get(random.nextInt(level.players().size()));
        for (int i = 0; i < 40 && data.quakeAt == null; i++) {
            double angle = random.nextDouble() * Math.PI * 2, far = 36 + data.quakePower * 6 + random.nextDouble() * 34;
            BlockPos at = near.blockPosition().offset((int) (Math.cos(angle) * far), 0, (int) (Math.sin(angle) * far));
            if (!level.isLoaded(at)) continue;
            at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at).below();
            if (free(level, data, at)) data.quakeAt = at;
        }
        shake(level, data.quakeAt == null ? near.blockPosition() : data.quakeAt, data.quakePower, TOTAL);
        MarsEvents.say(level, "pocketsun.quake." + data.quakePower);
    }

    private static int reach(MarsData data) {
        return 9 + data.quakePower * 7;
    }

    /** Трещина не проходит под базами, ракетой и постройками предшественников. */
    private static boolean free(ServerLevel level, MarsData data, BlockPos at) {
        if (Oxygen.nearRoom(level, at, 26 + reach(data)) || data.built && data.crash.closerThan(at, 34 + reach(data))) return false;
        for (int k = -3; k <= 3; k++) {
            double s = k / 3.0;
            BlockPos p = BlockPos.containing(x(data, at, s), at.getY(), z(data, at, s));
            if (!level.isLoaded(p)) return false;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p).below();
            if (!MarsFeatures.ground(level.getBlockState(top)) || Math.abs(top.getY() - at.getY()) > 9) return false;
            if (level.structureManager().hasAnyStructureAt(top) || level.structureManager().hasAnyStructureAt(top.below(12))) return false;
            for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(top, 7)) return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ линия разлома: s от -1 до 1

    private static double angle(MarsData data) {
        return (data.quakeSeed & 1023) / 1023.0 * Math.PI;
    }

    private static double bend(MarsData data, double s) {
        double p = (data.quakeSeed >> 10 & 63) / 10.0;
        return (Math.sin(s * 3.3 + p) * 3.4 + Math.sin(s * 8.1 + p * 2) * 1.5 + Math.sin(s * 19 + p * 3) * 0.6) * (0.5 + 0.25 * data.quakePower);
    }

    private static double x(MarsData data, BlockPos at, double s) {
        double a = angle(data);
        return at.getX() + 0.5 + Math.cos(a) * s * reach(data) - Math.sin(a) * bend(data, s);
    }

    private static double z(MarsData data, BlockPos at, double s) {
        double a = angle(data);
        return at.getZ() + 0.5 + Math.sin(a) * s * reach(data) + Math.cos(a) * bend(data, s);
    }

    private static int depth(MarsData data) {
        return 11 + data.quakePower * 7;
    }

    // ------------------------------------------------------------------ ход событий

    private static void run(ServerLevel level, MarsData data, int t) {
        if (t % 5 == 0) for (ServerPlayer player : level.players()) stones(level, player, data.quakePower);
        if (data.quakeAt == null) return;
        BlockPos at = data.quakeAt;
        if (t == OPEN - 12) {
            data.rift = at;
            if (!data.riftSeen && PocketSun.SCENES.get()) {
                data.riftSeen = true;
                for (ServerPlayer player : level.players()) if (!player.isPassenger() && player.blockPosition().closerThan(at, 110)) {
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 170, 4, false, false));
                    PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(5, at, (int) Math.toDegrees(angle(data)) * 100 + reach(data), "pocketsun.quake.rift"));
                }
            }
        }
        int steps = reach(data) * 2;
        if (t >= OPEN && t < OPEN + CARVE) {
            // из середины к обоим концам
            int from = (t - OPEN) * steps / CARVE, to = (t - OPEN + 1) * steps / CARVE;
            for (int k = from; k < to; k++) for (int side = -1; side <= 1; side += 2) cut(level, data, at, side * k / (double) steps);
        }
        if (t == OPEN + CARVE) hollow(level, data, at);
    }

    private static boolean natural(BlockState state) {
        return state.is(Mars.GROUND) || state.is(Blocks.SNOW_BLOCK) || state.is(Mars.CRYSTAL.get()) || state.is(Mars.LICHEN.get()) || !state.isAir() && state.canBeReplaced();
    }

    /** Один шаг трещины: клин, который сужается книзу и к концам. */
    private static void cut(ServerLevel level, MarsData data, BlockPos at, double s) {
        RandomSource random = level.random;
        double cx = x(data, at, s), cz = z(data, at, s), taper = Math.sqrt(Math.max(0, 1 - s * s)), wide = (1.1 + 0.8 * data.quakePower) * taper + 0.7, deep = depth(data) * (1 - Math.pow(Math.abs(s), 2.2)) + 2;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int r = (int) Math.ceil(wide), low = level.getMinBuildHeight() + 8;
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++) {
                int x = (int) Math.floor(cx) + dx, z = (int) Math.floor(cz) + dz;
                double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz) / wide;
                if (d > 1) continue;
                int bottom = Math.max(low, at.getY() - (int) (deep * Math.pow(1 - d * 0.92, 0.55)));
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                for (int y = top; y > bottom; y--) {
                    p.set(x, y, z);
                    BlockState state = level.getBlockState(p);
                    if (state.isAir()) continue;
                    // чужие постройки трещина обходит
                    if (!natural(state)) break;
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    if (y < at.getY() - 7 && random.nextInt(26) == 0) vein(level, p, random, (at.getY() - y) / (double) depth(data));
                }
                p.set(x, bottom, z);
                if (natural(level.getBlockState(p))) level.setBlock(p, (at.getY() - bottom < depth(data) * 0.7 ? Mars.BASALT.get() : random.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK : random.nextInt(2) == 0 ? Mars.CRUST.get() : Mars.BASALT.get()).defaultBlockState(), 2);
            }
        BlockPos rim = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, BlockPos.containing(cx, 0, cz));
        level.sendParticles(Mars.DUST.get(), cx, at.getY() + 1.5, cz, 9, wide * 0.7, 0.8, wide * 0.7, 0.12);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Mars.REGOLITH.get().defaultBlockState()), cx, at.getY() + 1, cz, 16, wide * 0.6, 0.5, wide * 0.6, 0.25);
        if (random.nextInt(4) == 0) level.playSound(null, rim.getX(), at.getY(), rim.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.6f, 0.4f + random.nextFloat() * 0.2f);
        if (random.nextInt(2) == 0) level.playSound(null, rim.getX(), at.getY(), rim.getZ(), SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 2.5f, 0.4f);
    }

    /** Жила в стене трещины: чем глубже, тем ценнее. */
    private static void vein(ServerLevel level, BlockPos air, RandomSource random, double down) {
        BlockPos at = air.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random), 1 + random.nextInt(2));
        BlockState old = level.getBlockState(at);
        if (!old.is(Mars.GROUND) || old.is(Mars.LICHEN.get())) return;
        level.setBlock(at, ore(random, down), 2);
    }

    private static BlockState ore(RandomSource random, double down) {
        int roll = random.nextInt(100);
        if (down > 0.6 && roll < 34) return Mars.DEPTH_ORE.get().defaultBlockState();
        roll = random.nextInt(100);
        return (roll < 26 ? Mars.HEMATITE : roll < 42 ? Mars.COPPER : roll < 60 ? Mars.TITANIUM : roll < 72 ? Mars.GOLD_ORE : roll < 84 ? Mars.CINNABAR : roll < 93 ? Mars.HELIUM : Mars.DIAMOND).get().defaultBlockState();
    }

    /** Каверна под серединой разлома: кристаллы недр и аврорит. */
    private static void hollow(ServerLevel level, MarsData data, BlockPos at) {
        RandomSource random = level.random;
        double rx = 5 + data.quakePower * 1.5, ry = 3.6 + data.quakePower * 0.4;
        BlockPos mid = BlockPos.containing(x(data, at, 0), Math.max(level.getMinBuildHeight() + 14, at.getY() - depth(data) + 1), z(data, at, 0));
        int r = (int) Math.ceil(rx) + 1;
        for (BlockPos p : BlockPos.betweenClosed(mid.offset(-r, -6, -r), mid.offset(r, 6, r))) {
            double dx = (p.getX() - mid.getX()) / rx, dy = (p.getY() - mid.getY()) / ry, dz = (p.getZ() - mid.getZ()) / rx, d = dx * dx + dy * dy + dz * dz;
            BlockState old = level.getBlockState(p);
            if (!natural(old) && !old.is(Blocks.MAGMA_BLOCK)) continue;
            if (d < 1) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            else if (d < 1.55) level.setBlock(p, random.nextInt(12) == 0 ? ore(random, 1) : dy < -0.5 && random.nextInt(5) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : random.nextInt(9) == 0 ? Mars.CRUST.get().defaultBlockState() : Mars.BASALT.get().defaultBlockState(), 2);
        }
        // гарантированная находка: несколько кристаллов на стенах и друза на полу
        int placed = 0;
        for (int i = 0; i < 400 && placed < 5 + data.quakePower * 2; i++) {
            BlockPos p = mid.offset(random.nextInt(2 * r + 1) - r, random.nextInt(9) - 5, random.nextInt(2 * r + 1) - r);
            if (!level.getBlockState(p).isAir()) continue;
            Direction side = Direction.getRandom(random);
            BlockPos wall = p.relative(side);
            if (!level.getBlockState(wall).is(Mars.BASALT.get())) continue;
            level.setBlock(wall, Mars.DEPTH_ORE.get().defaultBlockState(), 2);
            if (random.nextInt(2) == 0) level.setBlock(p, Mars.CRYSTAL.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, side.getOpposite()), 2);
            placed++;
        }
        level.playSound(null, at, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4, 0.35f);
        level.sendParticles(Mars.DUST.get(), at.getX() + 0.5, at.getY() + 2, at.getZ() + 0.5, 90, 5, 2, 5, 0.25);
    }

    /** В пещерах с потолка сыплются камни. Рядом с базой своды держатся. */
    private static void stones(ServerLevel level, ServerPlayer player, int power) {
        RandomSource random = level.random;
        BlockPos at = player.blockPosition();
        if (player.isSpectator() || level.canSeeSky(at) || Oxygen.nearRoom(level, at, 16) || random.nextInt(5 - power) != 0) return;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(at.getX() + random.nextInt(11) - 5, at.getY() + 1, at.getZ() + random.nextInt(11) - 5);
        if (!level.getBlockState(p).isAir()) return;
        for (int k = 0; k < 15; k++) {
            p.move(Direction.UP);
            BlockState state = level.getBlockState(p);
            if (state.isAir()) continue;
            if (k < 2 || !state.is(Mars.GROUND) || level.structureManager().hasAnyStructureAt(p)) return;
            FallingBlockEntity stone = FallingBlockEntity.fall(level, p.immutable(), Mars.COBBLE.get().defaultBlockState());
            stone.setHurtsEntities(1.2f, 8);
            stone.disableDrop();
            level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Mars.SAND.get().defaultBlockState()), p.getX() + 0.5, p.getY() - 0.1, p.getZ() + 0.5, 8, 0.4, 0, 0.4, 0);
            level.playSound(null, p, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 1, 0.6f);
            return;
        }
    }

    private static void shake(ServerLevel level, BlockPos at, int power, int ticks) {
        for (ServerPlayer player : level.players()) PacketDistributor.sendToPlayer(player, new MarsNetwork.Shake(at, power, ticks));
    }

    public static boolean command(MinecraftServer server, int power) {
        ServerLevel level = server.getLevel(Mars.LEVEL);
        if (level == null || level.players().isEmpty()) return false;
        MarsData data = MarsData.get(server);
        if (data.quake > 0) return false;
        start(level, data, power);
        data.setDirty();
        return true;
    }
}
