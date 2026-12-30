package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Меркурий: воздуха нет, днём плавится свинец, ночью минус сто восемьдесят, а граница между ними ползёт по поверхности. */
@EventBusSubscriber(modid = "pocketsun")
public final class Mercury {
    /** Сколько блоков в одном обороте планеты и сколько тиков он длится: рассвет идёт на запад со скоростью блок в секунду. */
    public static final int ROUND = 6000, PERIOD = 120000;
    /** Коды погоды: спокойно, на Солнце видна вспышка, частицы дошли. */
    public static final int CALM = 20, WARNING = 21, FLARE = 22;
    public static final List<String> NAMES = List.of("mercury_calm", "mercury_warning", "mercury_flare");
    static final int NOTICE = 1200, LASTS = 900;
    public static final ResourceKey<Biome> SHADOW = ResourceKey.create(Registries.BIOME, Mars.id("eternal_shadow"));
    /** Пределы, в которых скафандр ничего не тратит. */
    public static final int HOT = 90, COLD = -120;

    public static boolean here(Level level) {
        return level.dimension() == Space.MERCURY;
    }

    // ------------------------------------------------------------------ солнце

    /** Угол Солнца над этим местом: 0 - восход на востоке, четверть круга - полдень. */
    public static double angle(double x, double time, int shift) {
        double k = x / ROUND + (time + shift) / PERIOD;
        return (k - Math.floor(k)) * Math.PI * 2;
    }

    /** Широта: к полюсам Солнце поднимается всё ниже. */
    public static double latitude(double z) {
        return Math.min(80, Math.abs(z) / 1650 * 80) * Math.PI / 180;
    }

    /** Высота Солнца от -1 до 1. */
    public static double sun(double x, double z, double time, int shift) {
        return Math.sin(angle(x, time, shift)) * Math.cos(latitude(z));
    }

    /** Сколько блоков до ближайшей границы дня и ночи и в какую сторону: плюс - на восток. */
    public static double twilight(double x, double time, int shift) {
        double a = angle(x, time, shift) / Math.PI / 2, best = 9;
        for (double at : new double[]{0, 0.5, 1}) if (Math.abs(at - a) < Math.abs(best)) best = at - a;
        return best * ROUND;
    }

    private static double open(double sun) {
        return -180 + 310 * VenusShape.smooth((sun + 0.22) / 0.44) + 300 * Math.max(0, sun - 0.12) / 0.88;
    }

    /** Жилой слой: выше камень прогревает и выстужает поверхность, ниже греет ядро. */
    public static final int SHALLOW = 10, DEEP = 36;

    /** Сколько камня над этим местом. Высоту берём вокруг, поэтому дно ямы или колодца тоже считается глубиной. */
    public static int depth(Level level, BlockPos pos) {
        int sum = 0, n = 0;
        for (int[] d : new int[][]{{12, 0}, {-12, 0}, {0, 12}, {0, -12}, {0, 0}}) {
            // незагруженный кусок отдаёт нулевую высоту; середину берём, только если больше нечего
            if (d[0] == 0 && d[1] == 0 && n > 0 || !level.hasChunk(pos.getX() + d[0] >> 4, pos.getZ() + d[1] >> 4)) continue;
            sum += level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX() + d[0], pos.getZ() + d[1]);
            n++;
        }
        return n == 0 ? 0 : sum / n - pos.getY();
    }

    /** Температура в точке: снаружи солнце или ночь, в жилом слое почти ровно, у ядра под четыреста градусов. */
    public static int celsius(Level level, BlockPos pos, int shift) {
        int depth = depth(level, pos);
        double rock = depth < DEEP ? -25 + (depth - SHALLOW) * 2.2 : 32 + (depth - DEEP) * 9, near = Math.max(VenusShape.smooth((SHALLOW - depth) / 6.0), level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) > 12 ? 1 : 0);
        if (near <= 0) return (int) Math.round(Math.min(rock, 640));
        double out = level.getBiome(pos).is(SHADOW) ? -185 : open(sun(pos.getX(), pos.getZ(), level.getGameTime(), shift));
        return (int) Math.round(rock + (out - rock) * near);
    }

    /** Глубина, на которой климат-модуль справляется. */
    public static boolean habitable(int depth) {
        return depth >= SHALLOW && depth <= DEEP;
    }

    /** Подготовленная комната: жилой слой, воздух за герметичными стенами и работающий климат-модуль. */
    static boolean equipped(Level level, BlockPos eye) {
        return Oxygen.sealed(level, eye) && habitable(depth(level, eye)) && Heat.conditioned(level, eye);
    }

    static int celsius(ServerLevel level, BlockPos pos) {
        return celsius(level, pos, MarsData.get(level.getServer()).mercuryShift);
    }

    /** Прибор у ядра врёт: металл вокруг намагничен. */
    public static boolean magnetic(Level level, double y) {
        return here(level) && y < MercuryShape.CORE + 4;
    }

    /** Свет для солнечных панелей: у Солнца втрое ярче, чем на Марсе. */
    static double light(ServerLevel level, BlockPos pos) {
        if (level.getBiome(pos).is(SHADOW)) return 0;
        MarsData data = MarsData.get(level.getServer());
        double e = sun(pos.getX(), pos.getZ(), level.getGameTime(), data.mercuryShift);
        return e <= 0 ? 0 : Math.min(1, Math.sqrt(e) * 1.25) * 3 * (data.mercuryWeather == FLARE ? 4 : 1);
    }

    /** Первая посадка: подвинуть солнце так, чтобы ракета села перед самым рассветом. */
    static void arrive(ServerLevel level, MarsData data, BlockPos pad) {
        double k = -0.022 - pad.getX() / (double) ROUND - level.getGameTime() / (double) PERIOD;
        data.mercuryShift = (int) ((k - Math.floor(k)) * PERIOD);
        data.mercuryLit = true;
    }

    // ------------------------------------------------------------------ скафандр

    /** Во сколько раз быстрее обычного уходит защита; 0 - здесь терпимо. Вне полосы сумерек и лучший скафандр держится минуты. */
    static double drain(ServerPlayer player, BlockPos eye, int celsius) {
        if (equipped(player.level(), eye)) return 0;
        double k = celsius > HOT ? 3 + 5.0 * Math.min(1, (celsius - HOT) / 340.0) : celsius < COLD ? 3 + (COLD - celsius) / 12.0 : 0;
        if (exposed(player)) k += 9;
        // в глубине без скафандра холодно и там, где есть воздух: тепло даёт только климат-модуль
        if (k == 0 && !Radiation.shielded(player)) return 1;
        return k * (Radiation.tier(player) >= 3 ? 0.35 : 1) * (player.getVehicle() instanceof Rover rover && rover.cools() ? 0.4 : 1);
    }

    /** Под потоком частиц: вспышка идёт, а над головой небо. */
    static boolean exposed(ServerPlayer player) {
        return MarsData.get(player.server).mercuryWeather == FLARE && player.level().canSeeSky(player.blockPosition().above());
    }

    // ------------------------------------------------------------------ вспышки

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        MarsData data = MarsData.get(level.getServer());
        data.setDirty();
        Base.tick(level);
        dawn(level, data);
        core(level, data);
        if (data.mercuryWeather == FLARE) {
            if (--data.mercuryLeft <= 0) {
                data.mercuryWeather = CALM;
                data.mercuryNext = Rules.gap(7000 + level.random.nextInt(6000));
                say(level, "pocketsun.weather.mercury_flare.over");
                for (ServerPlayer player : level.players()) if (player.isAlive()) MarsEvents.award(player, "flare");
            }
            return;
        }
        data.mercuryNext--;
        if (data.mercuryNext <= NOTICE && data.mercuryWeather == CALM) {
            data.mercuryWeather = WARNING;
            say(level, "pocketsun.weather.mercury_warning");
            for (ServerPlayer player : level.players()) player.playNotifySound(Venus.sound("flare_alarm"), SoundSource.WEATHER, 0.8f, 1);
        }
        if (data.mercuryNext <= 0) {
            data.mercuryWeather = FLARE;
            data.mercuryLeft = LASTS;
            say(level, "pocketsun.weather.mercury_flare");
            for (ServerPlayer player : level.players()) player.playNotifySound(Venus.sound("flare_hit"), SoundSource.WEATHER, 1, 1);
        }
    }

    private static void say(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable(key), true);
    }

    /** Команда проверки: dawn_crack и core_storm начинаются сразу, остальное - обычная погода. */
    static boolean force(ServerLevel level, String name) {
        MarsData data = MarsData.get(level.getServer());
        if (name.equals("core_storm")) {
            data.coreLeft = 0;
            data.coreNext = 1;
            return true;
        }
        if (!name.equals("dawn_crack") || level.players().isEmpty()) return false;
        BlockPos at = aim(level, level.players().get(0));
        if (at == null) return false;
        crack(level, at);
        return true;
    }

    /** Команда: имя погоды и через сколько секунд ей начаться. */
    static boolean set(ServerLevel level, String name, int seconds) {
        int kind = NAMES.indexOf(name);
        if (kind < 0) return force(level, name);
        MarsData data = MarsData.get(level.getServer());
        data.mercuryWeather = CALM;
        data.mercuryLeft = 0;
        data.mercuryNext = kind == 0 ? 9000 : kind == 1 ? NOTICE + seconds * 20 : Math.max(1, seconds * 20);
        return true;
    }

    // ------------------------------------------------------------------ рассвет ломает камень

    /** За сколько тиков до обвала камень начинает трещать. */
    private static final int CREAK = 90;
    private static BlockPos wall;
    private static double turn;

    /** Восход: солнце у горизонта и поднимается. */
    static boolean dawning(double x, double z, double time, int shift) {
        double a = angle(x, time, shift);
        return Math.cos(a) > 0 && Math.abs(Math.sin(a) * Math.cos(latitude(z))) < 0.16;
    }

    /** На рассвете камень нагревается за минуты: со стен сыплются глыбы, на ровном месте открываются щели с рудой. */
    private static void dawn(ServerLevel level, MarsData data) {
        List<ServerPlayer> there = level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && level.canSeeSky(p.blockPosition().above()) && dawning(p.getX(), p.getZ(), level.getGameTime(), data.mercuryShift)).toList();
        if (there.isEmpty()) {
            // без людей на рассвете часы стоят, но обещанный обвал не ждёт никого
            if (data.mercuryCrack <= CREAK) data.mercuryCrack = Rules.gap(1200);
            return;
        }
        if (--data.mercuryCrack == CREAK) {
            ServerPlayer near = there.get(level.random.nextInt(there.size()));
            wall = aim(level, near);
            if (wall == null) {
                data.mercuryCrack = Rules.gap(300);
                return;
            }
            for (ServerPlayer player : there) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MarsNetwork.Shake(wall, 0, 60));
                player.displayClientMessage(Component.translatable("pocketsun.mercury.creak"), true);
            }
            level.playSound(null, wall, net.minecraft.sounds.SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 3, 0.4f);
        }
        if (data.mercuryCrack > 0) return;
        data.mercuryCrack = Rules.gap(2200 + level.random.nextInt(2600));
        if (wall != null) crack(level, wall);
        wall = null;
    }

    /** Нагретый склон недалеко от игрока, а если вокруг ровно - место для щели. */
    private static BlockPos aim(ServerLevel level, ServerPlayer near) {
        BlockPos best = null;
        int steep = 4;
        for (int i = 0; i < 60; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, far = 14 + level.random.nextDouble() * 22;
            BlockPos at = near.blockPosition().offset((int) (Math.cos(a) * far), 0, (int) (Math.sin(a) * far));
            if (!level.isLoaded(at)) continue;
            at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at).below();
            if (!MarsFeatures.ground(level.getBlockState(at)) || Oxygen.nearRoom(level, at, 30) || pad(level, at)) continue;
            int low = at.getY();
            double to = 0;
            for (int k = 0; k < 8; k++) {
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX() + (int) (Math.cos(k * 0.785) * 7), at.getZ() + (int) (Math.sin(k * 0.785) * 7));
                if (y < low) {
                    low = y;
                    to = k * 0.785;
                }
            }
            if (at.getY() - low > steep) {
                steep = at.getY() - low;
                best = at;
                turn = to;
            } else if (best == null && far > 17) {
                best = at;
                turn = Double.NaN;
            }
        }
        return best;
    }

    private static boolean pad(ServerLevel level, BlockPos at) {
        BlockPos pad = MarsData.get(level.getServer()).pads[Flight.MERCURY];
        return pad != null && Math.hypot(at.getX() - pad.getX(), at.getZ() - pad.getZ()) < 24;
    }

    /** Обвал или щель прямо сейчас. */
    static void crack(ServerLevel level, BlockPos at) {
        RandomSource random = level.random;
        for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(at, 90)) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MarsNetwork.Shake(at, 1, 70));
        level.playSound(null, at, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 3, 0.5f);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        if (!Double.isNaN(turn)) {
            // край склона отваливается целыми глыбами и катится вниз
            int left = 26 + random.nextInt(14);
            for (int i = 0; i < 260 && left > 0; i++) {
                p.set(at.getX() + random.nextInt(9) - 4, 0, at.getZ() + random.nextInt(9) - 4);
                p.setY(level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) - 1);
                BlockState rock = level.getBlockState(p);
                if (Math.abs(p.getY() - at.getY()) > 6 || !MarsFeatures.ground(rock)) continue;
                var stone = net.minecraft.world.entity.item.FallingBlockEntity.fall(level, p.immutable(), rock);
                double push = 0.35 + random.nextDouble() * 0.45;
                stone.setDeltaMovement(Math.cos(turn) * push + random.nextGaussian() * 0.06, 0.18 + random.nextDouble() * 0.22, Math.sin(turn) * push + random.nextGaussian() * 0.06);
                stone.setHurtsEntities(1.6f, 12);
                stone.hurtMarked = true;
                // под осыпью открывается свежая стена с рудой
                if (random.nextInt(4) == 0) vein(level, p.below(1 + random.nextInt(2)), random);
                left--;
            }
        } else {
            double a = random.nextDouble() * Math.PI, bend = random.nextDouble() * 6;
            int half = 7 + random.nextInt(6);
            for (int s = -half; s <= half; s++) {
                double off = Math.sin(s * 0.55 + bend) * 1.6, taper = 1 - Math.abs(s) / (half + 1.0);
                int x = at.getX() + (int) Math.round(Math.cos(a) * s - Math.sin(a) * off), z = at.getZ() + (int) Math.round(Math.sin(a) * s + Math.cos(a) * off), deep = 3 + (int) (11 * taper);
                for (int w = 0; w < (taper > 0.5 ? 4 : 3); w++) {
                    p.set(x + (Math.abs(Math.cos(a)) < 0.7 ? w - 1 : 0), 0, z + (Math.abs(Math.cos(a)) < 0.7 ? 0 : w - 1));
                    int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) - 1;
                    if (Math.abs(top - at.getY()) > 7) continue;
                    for (int y = top; y > top - deep + (w == 1 ? 0 : 2); y--) {
                        p.setY(y);
                        if (!MarsFeatures.ground(level.getBlockState(p))) break;
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                        if (top - y > 1 && random.nextInt(4) == 0) vein(level, p.relative(net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(random)), random);
                    }
                }
                level.sendParticles(ParticleTypes.POOF, x + 0.5, at.getY() + 1.2, z + 0.5, 4, 0.5, 0.3, 0.5, 0.05);
            }
        }
        for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(at, 40)) MarsEvents.award(player, "dawn_crack");
    }

    private static void vein(ServerLevel level, BlockPos at, RandomSource random) {
        if (!level.getBlockState(at).is(ROCK)) return;
        int roll = random.nextInt(100);
        level.setBlock(at, (roll < 34 ? Mars.MAGNESIUM_ORE : roll < 60 ? Mars.CHROMIUM_ORE : roll < 88 ? Mars.GRAPHITE_ORE : Mars.MERCURY_DIAMOND).get().defaultBlockState(), 2);
    }

    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> ROCK = net.minecraft.tags.TagKey.create(Registries.BLOCK, Mars.id("mercury_ore_replaceables"));

    // ------------------------------------------------------------------ буря в ядре

    /** За сколько тиков слышен нарастающий гул, сколько длится буря и сколько жила открыта после неё. */
    public static final int HUM = 400, STORM = 1200;
    private static final int AFTER = 500;

    /** Железо просыпается, пока в ядре кто-то есть: тянет к стенам, глушит приборы и открывает живую жилу. */
    private static void core(ServerLevel level, MarsData data) {
        List<ServerPlayer> there = level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && magnetic(level, p.getY())).toList();
        if (data.coreLeft > 0 || data.coreLeft < 0) {
            data.coreLeft--;
            if (data.coreLeft == 0) {
                // дальше отсчёт идёт ниже нуля: жила ещё открыта
                data.coreLeft = -1;
                for (ServerPlayer player : there) {
                    player.displayClientMessage(Component.translatable("pocketsun.core.over"), true);
                    MarsEvents.award(player, "core_storm");
                }
            }
            if (data.coreVein != null && level.getGameTime() % 8 == 0 && level.isLoaded(data.coreVein)) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, data.coreVein.getX() + 0.5, data.coreVein.getY() + 0.5, data.coreVein.getZ() + 0.5, 12, 2, 2, 2, 0.4);
            if (data.coreLeft < -AFTER) {
                close(level, data);
                data.coreLeft = 0;
                data.coreNext = Rules.gap(5200 + level.random.nextInt(4200));
            }
            return;
        }
        if (there.isEmpty()) return;
        if (--data.coreNext == HUM) for (ServerPlayer player : there) {
            player.displayClientMessage(Component.translatable("pocketsun.core.soon"), true);
            player.playNotifySound(Venus.sound("core_hum"), SoundSource.WEATHER, 1.6f, 0.6f);
        }
        if (data.coreNext > 0) return;
        data.coreLeft = STORM;
        data.coreVein = open(level, there.get(level.random.nextInt(there.size())));
        for (ServerPlayer player : there) {
            player.displayClientMessage(Component.translatable(data.coreVein == null ? "pocketsun.core.start" : "pocketsun.core.vein"), true);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MarsNetwork.Shake(player.blockPosition(), 2, 100));
            player.playNotifySound(Venus.sound("flare_hit"), SoundSource.WEATHER, 1, 0.5f);
        }
    }

    /** Жила открывается в стене туннеля, до которой ещё надо дойти. */
    private static BlockPos open(ServerLevel level, ServerPlayer near) {
        RandomSource random = level.random;
        for (int i = 0; i < 160; i++) {
            double a = random.nextDouble() * Math.PI * 2, far = 10 + random.nextDouble() * 20;
            BlockPos at = BlockPos.containing(near.getX() + Math.cos(a) * far, near.getY() + random.nextInt(9) - 3, near.getZ() + Math.sin(a) * far);
            if (!level.isLoaded(at) || !level.getBlockState(at).isAir() || at.getY() > MercuryShape.CORE) continue;
            net.minecraft.core.Direction side = net.minecraft.core.Direction.getRandom(random);
            for (int k = 0; k < 6; k++) if (level.getBlockState(at.relative(side)).isAir()) at = at.relative(side);
            BlockPos mid = at.relative(side, 1);
            if (!level.getBlockState(mid).is(CORE)) continue;
            int made = 0;
            for (BlockPos p : BlockPos.betweenClosed(mid.offset(-2, -2, -2), mid.offset(2, 2, 2))) if (made < 9 && p.distSqr(mid) < 5 && level.getBlockState(p).is(CORE) && (p.equals(mid) || random.nextInt(3) == 0)) {
                level.setBlock(p, Mars.LIVING_ORE.get().defaultBlockState(), 2);
                made++;
            }
            level.playSound(null, mid, net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 3, 0.5f);
            return mid.immutable();
        }
        return null;
    }

    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> CORE = net.minecraft.tags.TagKey.create(Registries.BLOCK, Mars.id("core_ore_replaceables"));

    private static void close(ServerLevel level, MarsData data) {
        if (data.coreVein == null) return;
        level.getChunk(data.coreVein);
        for (BlockPos p : BlockPos.betweenClosed(data.coreVein.offset(-2, -2, -2), data.coreVein.offset(2, 2, 2))) if (level.getBlockState(p).is(Mars.LIVING_ORE.get())) level.setBlock(p, Mars.CORE_IRON.get().defaultBlockState(), 2);
        level.playSound(null, data.coreVein, net.minecraft.sounds.SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2, 0.6f);
        data.coreVein = null;
    }

    // ------------------------------------------------------------------ рельеф

    public record Relief(NoiseHolder noise, String part) implements DensityFunction.SimpleFunction {
        public static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                NoiseHolder.CODEC.fieldOf("noise").forGetter(Relief::noise), Codec.STRING.fieldOf("part").forGetter(Relief::part)).apply(i, Relief::new));
        private static final KeyDispatchDataCodec<Relief> DISPATCH = KeyDispatchDataCodec.of(CODEC);

        @Override
        public double compute(FunctionContext context) {
            VenusShape.Field field = (x, y, z) -> noise.getValue(x, y, z) * 0.8;
            if (part.equals("zone")) return -0.8 + 0.4 * MercuryShape.zone(field, context.blockX(), context.blockZ());
            return (MercuryShape.height(field, context.blockX(), context.blockZ()) - 128) / 160;
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Relief(visitor.visitNoise(noise), part));
        }

        @Override
        public double minValue() {
            return -1;
        }

        @Override
        public double maxValue() {
            return 1;
        }

        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return DISPATCH;
        }
    }

    static VenusShape.Field field(ServerLevel level) {
        NormalNoise noise = level.getChunkSource().randomState().getOrCreateNoise(ResourceKey.create(Registries.NOISE, Mars.id("mercury")));
        return (x, y, z) -> noise.getValue(x, y, z) * 0.8;
    }

    /** Колодцы и ходы ядра, лёд на дне вечной тени: по одному разу на чанк. */
    static boolean carve(WorldGenLevel level, RandomSource random, BlockPos pos) {
        VenusShape.Field field = field(level.getLevel());
        int x0 = pos.getX() >> 4 << 4, z0 = pos.getZ() >> 4 << 4;
        double[] well = MercuryShape.nearest(field, x0 + 8, z0 + 8, 44);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState(), step = Mars.MERCURY_BASALT.get().defaultBlockState(), hot = Mars.HOT_CORE.get().defaultBlockState(), ore = Mars.CORE_ORE.get().defaultBlockState();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            int[] gap = MercuryShape.hollow(field, x, z, well);
            if (gap != null) {
                for (int y = gap[0]; y <= gap[1]; y++) level.setBlock(p.set(x, y, z), air, 2);
                // пол местами раскалён, из стен и потолка торчит руда
                int roll = random.nextInt(100);
                if (roll < 9) level.setBlock(p.set(x, gap[0] - 1, z), hot, 2);
                else if (roll < 15) level.setBlock(p.set(x, gap[0] - 1, z), ore, 2);
                if (random.nextInt(22) == 0) level.setBlock(p.set(x, gap[1] + 1, z), ore, 2);
            }
            if (well != null) {
                double d = Math.hypot(x - well[0], z - well[1]), turn = Math.atan2(z - well[1], x - well[0]) / Math.PI / 2 + 0.5;
                if (d < well[2] + 0.4) {
                    int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                    for (int y = top; y > 24; y--) {
                        // вдоль стены вьётся карниз в два блока: по нему можно и спуститься, и выйти
                        double up = y / 18.0 - turn;
                        boolean ledge = d > well[2] - 2.6 && (up - Math.floor(up)) * 18 < 1.2 && y < top - 1 && y > 28;
                        level.setBlock(p.set(x, y, z), ledge ? step : air, 2);
                    }
                }
            }
            if (MercuryShape.polar(field, x, z) < 0.6) {
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                double n = field.at(x * 2.6, 71, z * 2.6);
                if (n > 0.02) for (int k = 1; k <= (n > 0.16 ? 4 : 2); k++) level.setBlock(p.set(x, y - k, z), Mars.ANCIENT_ICE.get().defaultBlockState(), 2);
                if (n > 0.30 && random.nextInt(3) == 0) for (int k = 0; k < 1 + random.nextInt(4); k++) level.setBlock(p.set(x, y + k, z), Mars.ANCIENT_ICE.get().defaultBlockState(), 2);
            }
        }
        if (well != null) Lift.build(level, x0, z0, MercuryShape.shaft(field, well));
        return true;
    }

    /** Глыбы, выбитые из кратеров. */
    static boolean boulder(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!MarsFeatures.ground(level.getBlockState(pos.below()))) return false;
        BlockState rock = (random.nextInt(3) == 0 ? Mars.MERCURY_BASALT : Mars.MERCURY_ROCK).get().defaultBlockState();
        double r = 1 + random.nextDouble() * 2.4;
        int n = (int) Math.ceil(r);
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-n, -n, -n), pos.offset(n, n, n))) {
            double d = Math.hypot(Math.hypot(p.getX() - pos.getX(), (p.getY() - pos.getY()) * 1.3), p.getZ() - pos.getZ());
            if (d < r - 0.3 * random.nextDouble() && !level.getBlockState(p).isSolid()) level.setBlock(p, rock, 2);
        }
        return true;
    }

    private Mercury() {
    }
}
