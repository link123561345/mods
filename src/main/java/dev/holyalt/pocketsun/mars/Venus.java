package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Венера: ничего живого, камень раскалён, воздух давит и разъедает. Здесь собрано всё, чем она отличается от Марса. */
@EventBusSubscriber(modid = "pocketsun")
public final class Venus {
    /** Погода в пакете состояния: спокойно, кислотный дождь, гроза, ураган, извержение. */
    public static final int CALM = 10, ACID = 11, STORM = 12, GALE = 13, ERUPTION = 14;
    public static final String[] NAMES = {"venus_calm", "venus_acid", "venus_storm", "venus_gale", "venus_eruption"};

    static boolean here(Level level) {
        return level.dimension() == Space.VENUS;
    }

    // ------------------------------------------------------------------ рельеф

    /** Плотность для генератора: высота поверхности или номер биома. */
    public record Relief(NoiseHolder noise, String part) implements DensityFunction.SimpleFunction {
        public static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                NoiseHolder.CODEC.fieldOf("noise").forGetter(Relief::noise), Codec.STRING.fieldOf("part").forGetter(Relief::part)).apply(i, Relief::new));
        private static final KeyDispatchDataCodec<Relief> DISPATCH = KeyDispatchDataCodec.of(CODEC);

        @Override
        public double compute(FunctionContext context) {
            VenusShape.Field field = (x, y, z) -> noise.getValue(x, y, z) * SCALE;
            if (part.equals("zone")) return -0.8 + 0.4 * VenusShape.zone(field, context.blockX(), context.blockZ());
            // трубка: расстояние до середины, ширина и провал крыши
            if (part.equals("tube_side")) return VenusShape.tube(field, context.blockX(), context.blockZ())[0] / 64;
            if (part.equals("tube_wide")) return VenusShape.tube(field, context.blockX(), context.blockZ())[1] / 16;
            if (part.equals("tube_open")) return VenusShape.tube(field, context.blockX(), context.blockZ())[2];
            return (VenusShape.height(field, context.blockX(), context.blockZ()) - 128) / 160;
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

    private static final double SCALE = 0.8;

    static VenusShape.Field field(ServerLevel level) {
        NormalNoise noise = level.getChunkSource().randomState().getOrCreateNoise(ResourceKey.create(Registries.NOISE, Mars.id("venus")));
        return (x, y, z) -> noise.getValue(x, y, z) * SCALE;
    }

    // ------------------------------------------------------------------ что стоит на поверхности

    /** Лавовое озеро в кратере: по одному разу на чанк. */
    static boolean lake(WorldGenLevel level, RandomSource random, BlockPos pos) {
        VenusShape.Field field = field(level.getLevel());
        int x0 = pos.getX() >> 4 << 4, z0 = pos.getZ() >> 4 << 4;
        if (VenusShape.nearest(field, x0 + 8, z0 + 8, 60) == null) return false;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            int top = VenusShape.lake(field, x, z);
            if (top < 0) continue;
            for (int y = top; y > top - 26 && level.getBlockState(p.set(x, y, z)).isAir(); y--) level.setBlock(p, Blocks.LAVA.defaultBlockState(), 2);
        }
        return true;
    }

    private static boolean solid(WorldGenLevel level, BlockPos pos) {
        return MarsFeatures.ground(level.getBlockState(pos));
    }

    /** Плоские каменные плиты, вросшие в грунт под углом. */
    static boolean slabs(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!solid(level, pos.below())) return false;
        boolean high = level.getBlockState(pos.below()).is(Mars.TESSERA.get()) || level.getBlockState(pos.below()).is(Mars.METAL_FROST.get());
        BlockState main = (high ? Mars.TESSERA : random.nextInt(3) == 0 ? Mars.VENUS_BASALT : Mars.VENUS_ROCK).get().defaultBlockState();
        for (int n = 0; n < 1 + random.nextInt(3); n++) {
            BlockPos mid = pos.offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
            double turn = random.nextDouble() * Math.PI, tilt = random.nextDouble() * 0.5, a = 1.6 + random.nextDouble() * 2.6, b = 1.2 + random.nextDouble() * 1.6;
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                double u = x * Math.cos(turn) + z * Math.sin(turn), v = z * Math.cos(turn) - x * Math.sin(turn);
                if (Math.abs(u) > a || Math.abs(v) > b) continue;
                int up = (int) Math.round(u * tilt);
                for (int y = -2; y <= up; y++) if (!level.getBlockState(mid.offset(x, y, z)).isSolid()) level.setBlock(mid.offset(x, y, z), main, 2);
            }
        }
        return true;
    }

    /** Жерло с серной коркой, из него бьёт пар. */
    static boolean fumarole(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!solid(level, pos.below())) return false;
        int r = 2 + random.nextInt(3);
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -3, -r), pos.offset(r, 2, r))) {
            double d = Math.hypot(p.getX() - pos.getX(), p.getZ() - pos.getZ());
            if (d > r + 0.4 || !solid(level, p) || !level.getBlockState(p.above()).isAir()) continue;
            level.setBlock(p, (d < 0.6 ? Mars.VENT : d < 1.7 ? Mars.GLOWING_BASALT : random.nextInt(3) > 0 ? Mars.SULFUR_CRUST : Mars.VENUS_BASALT).get().defaultBlockState(), 2);
        }
        return true;
    }

    /** Базальтовые столбы по краям разлома. */
    static boolean columns(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!solid(level, pos.below())) return false;
        for (int n = 0; n < 9 + random.nextInt(8); n++) {
            int x = pos.getX() + random.nextInt(9) - 4, z = pos.getZ() + random.nextInt(9) - 4, y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            if (Math.abs(y - pos.getY()) > 4) continue;
            int tall = 2 + random.nextInt(6);
            BlockState state = random.nextInt(8) == 0 ? Mars.VENUS_CRYSTAL_ORE.get().defaultBlockState() : Mars.VENUS_BASALT.get().defaultBlockState();
            for (int k = -2; k < tall; k++) if (!level.getBlockState(new BlockPos(x, y + k, z)).isSolid()) level.setBlock(new BlockPos(x, y + k, z), k == tall - 1 ? state : Mars.VENUS_BASALT.get().defaultBlockState(), 2);
        }
        return true;
    }

    /** Земной зонд, который продержался здесь меньше часа. */
    static boolean probe(WorldGenLevel level, RandomSource random, BlockPos pos) {
        if (!solid(level, pos.below())) return false;
        BlockState shell = Mars.TITANIUM_BLOCK.get().defaultBlockState(), ring = Mars.PANEL.get().defaultBlockState(), dark = Mars.HEAT_TILES.get().defaultBlockState();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            double d = Math.hypot(x, z);
            for (int k = 1; k < 5 && d < 2.6 && !level.getBlockState(pos.offset(x, -k, z)).isSolid(); k++) level.setBlock(pos.offset(x, -k, z), Mars.VENUS_ROCK.get().defaultBlockState(), 2);
            if (d < 2.6) level.setBlock(pos.offset(x, 0, z), d > 1.6 ? ring : dark, 2);
            if (d < 1.6) for (int y = 1; y <= 3; y++) if (y < 3 || d < 1.2) level.setBlock(pos.offset(x, y, z), random.nextInt(7) == 0 ? dark : shell, 2);
        }
        level.setBlock(pos.above(4), Mars.PANEL.get().defaultBlockState(), 2);
        BlockPos chest = pos.offset(0, 1, 2);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH), 2);
        if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) box.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/venus_probe")), random.nextLong());
        return true;
    }

    // ------------------------------------------------------------------ жара, давление, кислота

    /** Градусы на высоте y: чем выше, тем прохладнее, но ненамного. */
    public static int celsius(double y) {
        return (int) Math.round(465 - (y - 64) * 0.55);
    }

    /** Давление в десятых долях атмосферы. */
    public static int pressure(double y) {
        return (int) Math.round(920 - (y - 64) * 2.4);
    }

    /** Укрытие: ракета, герметичная комната или место рядом с охладителем. Пещера от жары не спасает. */
    static boolean shelter(Level level, BlockPos eye) {
        return Oxygen.sealed(level, eye) || Flight.aboard(level, eye) || Heat.cooled(level, eye);
    }

    /** Во сколько раз быстрее обычного изнашивается защита. */
    static double drain(ServerPlayer player) {
        double y = player.getY(), k = y > 118 ? 0.6 : y < 42 ? 1.6 : 1;
        // жаростойкий скафандр держит вчетверо дольше
        if (Radiation.tier(player) >= 3) k *= 0.25;
        if (acid(player)) k += 0.8;
        if (player.isInLava()) k += 12;
        return k;
    }

    private static boolean acid(ServerPlayer player) {
        return MarsData.get(player.server).venusWeather == ACID && player.level().canSeeSky(player.blockPosition().above());
    }

    /** Куда дует ветер. */
    static double angle(Level level) {
        return level.getGameTime() / 1400.0;
    }

    /** Раз в тик на каждого игрока под открытым небом. */
    static void player(ServerPlayer player, boolean safe) {
        MarsData data = MarsData.get(player.server);
        if (safe || player.isCreative() || player.isSpectator()) return;
        boolean hard = Radiation.tier(player) >= 3;
        if (acid(player) && !hard && player.tickCount % 80 == 0) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack worn = player.getItemBySlot(slot);
                if (worn.isDamageableItem()) worn.hurtAndBreak(1, player, slot);
            }
            player.level().playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.25f, 1.7f);
        }
        if (data.venusWeather == GALE && player.level().canSeeSky(player.blockPosition().above()) && player.tickCount % 10 == 0) {
            double angle = angle(player.level()), gust = (0.16 + 0.16 * player.getRandom().nextDouble()) * (hard ? 0.4 : 1);
            player.setDeltaMovement(player.getDeltaMovement().add(new Vec3(Math.cos(angle) * gust, 0.02, Math.sin(angle) * gust)));
            player.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ дерево горит, лёд испаряется, ничего не растёт

    private static final Map<BlockPos, Long> doomed = new HashMap<>();

    static void clear() {
        doomed.clear();
        Heat.clear();
        Crush.clear();
        Tubes.clear();
    }

    private static boolean ice(BlockState state) {
        return state.is(Mars.ICE.get()) || state.is(BlockTags.ICE) || state.is(BlockTags.SNOW);
    }

    private static boolean burns(BlockState state) {
        return state.ignitedByLava() || state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS) || state.is(BlockTags.LEAVES) || state.is(BlockTags.SAPLINGS) || state.is(BlockTags.FLOWERS) || state.is(BlockTags.CROPS) || state.is(BlockTags.WOOL);
    }

    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level)) return;
        BlockState state = event.getPlacedBlock();
        if (!ice(state) && !burns(state)) return;
        doomed.put(event.getPos().immutable(), level.getGameTime() + 40);
        if (event.getEntity() instanceof ServerPlayer player && !shelter(level, event.getPos())) player.displayClientMessage(Component.translatable(ice(state) ? "pocketsun.venus.melts" : "pocketsun.venus.burns", celsius(event.getPos().getY())), true);
    }

    private static void consume(ServerLevel level) {
        if (doomed.isEmpty() || level.getGameTime() % 5 != 0) return;
        for (var entry : Map.copyOf(doomed).entrySet()) {
            BlockPos pos = entry.getKey();
            if (entry.getValue() > level.getGameTime() || !level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (!ice(state) && !burns(state)) {
                doomed.remove(pos);
                continue;
            }
            // под крышей с воздухом дерево живёт, но разгерметизации не переживёт
            if (shelter(level, pos) || Direction.stream().anyMatch(side -> shelter(level, pos.relative(side)))) {
                doomed.put(pos, level.getGameTime() + 200);
                continue;
            }
            doomed.remove(pos);
            boolean wet = ice(state);
            level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.sendParticles(wet ? ParticleTypes.CLOUD : ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.03);
            if (!wet) level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0);
            level.playSound(null, pos, wet ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.7f, wet ? 1.2f : 0.7f);
        }
    }

    /** Вырастить здесь нельзя ничего, даже под куполом. */
    @SubscribeEvent
    public static void grow(CropGrowEvent.Pre event) {
        if (event.getLevel() instanceof Level level && (here(level) || Mercury.here(level))) event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
    }

    @SubscribeEvent
    public static void tree(BlockGrowFeatureEvent event) {
        if (event.getLevel() instanceof Level level && (here(level) || Mercury.here(level))) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void meal(BonemealEvent event) {
        if (!here(event.getLevel()) && !Mercury.here(event.getLevel())) return;
        event.setCanceled(true);
        if (event.getPlayer() != null && !event.getLevel().isClientSide) event.getPlayer().displayClientMessage(Component.translatable(here(event.getLevel()) ? "pocketsun.venus.barren" : "pocketsun.mercury.barren"), true);
    }

    // ------------------------------------------------------------------ погода

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        MarsData data = MarsData.get(level.getServer());
        data.setDirty();
        Base.tick(level);
        consume(level);
        Crush.tick(level);
        Tubes.tick(level, data);
        if (data.venusWeather == CALM) {
            data.venusNext--;
            if (data.venusNext <= WARNING && data.venusPlan == 0) plan(level, data, next(level, data));
            if (data.venusNext <= 0) begin(level, data, data.venusPlan);
            return;
        }
        if (--data.venusLeft <= 0) {
            say(level, "pocketsun.weather." + NAMES[data.venusWeather - CALM] + ".over");
            data.venusWeather = CALM;
            data.venusPlan = 0;
            data.venusNext = Rules.gap(3600 + level.random.nextInt(5200));
            return;
        }
        if (data.venusWeather == STORM && level.random.nextInt(75) == 0) strike(level);
        if (data.venusWeather == ERUPTION) erupt(level, data);
    }

    private static int next(ServerLevel level, MarsData data) {
        ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
        double[] c = VenusShape.nearest(field(level), near.getX(), near.getZ(), 420);
        // рядом с вулканом извержение вероятнее
        if (c != null && level.random.nextInt(100) < 42) return ERUPTION;
        return ACID + level.random.nextInt(3);
    }

    /** За сколько тиков до события метеостанция уже знает, каким оно будет. */
    static final int WARNING = 1200;

    /** Решает, что начнётся, и если это извержение, то где. */
    private static void plan(ServerLevel level, MarsData data, int kind) {
        data.venusPlan = kind;
        if (kind != ERUPTION || level.players().isEmpty()) return;
        ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
        double[] c = VenusShape.nearest(field(level), near.getX(), near.getZ(), 420);
        if (c == null) {
            // вулкана поблизости нет: лопается сама равнина
            double a = level.random.nextDouble() * Math.PI * 2, far = 70 + level.random.nextInt(50);
            int x = near.getBlockX() + (int) (Math.cos(a) * far), z = near.getBlockZ() + (int) (Math.sin(a) * far);
            data.venusFire = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        } else data.venusFire = BlockPos.containing(c[0], c[3] - 6, c[1]);
    }

    static void begin(ServerLevel level, MarsData data, int kind) {
        if (level.players().isEmpty()) kind = CALM;
        if (kind == ERUPTION && (data.venusPlan != ERUPTION || data.venusFire == null)) plan(level, data, kind);
        data.venusPlan = 0;
        data.venusWeather = kind;
        data.venusLeft = kind == ERUPTION ? 1300 + level.random.nextInt(700) : 1900 + level.random.nextInt(1700);
        if (kind == CALM) {
            data.venusLeft = 0;
            data.venusNext = Math.max(data.venusNext, 3600);
        }
        if (kind == ERUPTION) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersInDimension(level, new MarsNetwork.Cut(11, data.venusFire, data.venusLeft, ""));
            for (ServerPlayer player : level.players()) player.playNotifySound(sound("quake"), SoundSource.WEATHER, 1, 0.8f);
        }
        if (kind != CALM) say(level, "pocketsun.weather." + NAMES[kind - CALM]);
    }

    /** Для команды: событие начнётся через столько секунд, а метеостанция успеет о нём сказать. */
    public static boolean later(ServerLevel level, String name, int seconds) {
        if (Mercury.here(level)) return Mercury.set(level, name, seconds);
        int kind = java.util.List.of(NAMES).indexOf(name);
        if (!here(level) || kind <= 0) return false;
        MarsData data = MarsData.get(level.getServer());
        data.venusWeather = CALM;
        data.venusLeft = 0;
        data.venusNext = seconds * 20;
        plan(level, data, CALM + kind);
        return true;
    }

    static SoundEvent sound(String name) {
        return SoundEvent.createVariableRangeEvent(Mars.id(name));
    }

    private static void say(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable(key), true);
    }

    private static void strike(ServerLevel level) {
        ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
        double a = level.random.nextDouble() * Math.PI * 2, far = level.random.nextInt(4) == 0 ? 6 + level.random.nextInt(12) : 26 + level.random.nextInt(60);
        int x = near.getBlockX() + (int) (Math.cos(a) * far), z = near.getBlockZ() + (int) (Math.sin(a) * far);
        BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z), pad = Flight.base(MarsData.get(level.getServer()));
        if (!level.isLoaded(at) || pad != null && pad.closerThan(at, 14)) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        bolt.moveTo(Vec3.atBottomCenterOf(at));
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
        for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(at, 3.5) && !Oxygen.sealed(level, player.blockPosition().above())) player.hurt(level.damageSources().lightningBolt(), 8);
        // камень под ударом оплавляется
        if (level.getBlockState(at.below()).is(Mars.GROUND)) level.setBlockAndUpdate(at.below(), Mars.GLOWING_BASALT.get().defaultBlockState());
    }

    private static void far(ServerLevel level, ParticleOptions what, Vec3 at, int count, double wide, double high, double speed) {
        for (ServerPlayer player : level.players()) if (player.distanceToSqr(at) < 420 * 420) level.sendParticles(player, what, true, at.x, at.y, at.z, count, wide, high, wide, speed);
    }

    private static void erupt(ServerLevel level, MarsData data) {
        BlockPos fire = data.venusFire;
        if (fire == null) return;
        Vec3 at = Vec3.atCenterOf(fire);
        long time = level.getGameTime();
        if (time % 4 == 0) {
            far(level, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at.add(0, 6, 0), 7, 4, 3, 0.05);
            far(level, ParticleTypes.LAVA, at.add(0, 3, 0), 9, 4, 1, 0);
        }
        if (time % 100 == 0) for (ServerPlayer player : level.players()) {
            player.playNotifySound(sound("quake_far"), SoundSource.WEATHER, 1, 0.7f + level.random.nextFloat() * 0.3f);
            if (player.blockPosition().closerThan(fire, 200)) MarsEvents.award(player, "eruption");
        }
        // толчки извержения обваливают своды трубок
        if (level.isLoaded(fire) && time % 7 == 0) bomb(level, at.add(level.random.nextGaussian() * 3, 3, level.random.nextGaussian() * 3), new Vec3(level.random.nextGaussian() * 0.55, 1.2 + level.random.nextDouble() * 0.9, level.random.nextGaussian() * 0.55));
        // вулканические бомбы долетают и до тех, кто далеко
        if (time % 28 == 0) {
            ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
            double a = level.random.nextDouble() * Math.PI * 2, r = 8 + level.random.nextInt(30);
            BlockPos drop = near.blockPosition().offset((int) (Math.cos(a) * r), 46, (int) (Math.sin(a) * r)), pad = Flight.base(data);
            if (level.isLoaded(drop) && level.canSeeSky(drop) && (pad == null || Math.hypot(pad.getX() - drop.getX(), pad.getZ() - drop.getZ()) > 13)) bomb(level, Vec3.atCenterOf(drop), new Vec3(level.random.nextGaussian() * 0.12, -0.3, level.random.nextGaussian() * 0.12));
        }
    }

    private static void bomb(ServerLevel level, Vec3 at, Vec3 speed) {
        BlockPos pos = BlockPos.containing(at);
        if (!level.getBlockState(pos).isAir()) return;
        FallingBlockEntity rock = FallingBlockEntity.fall(level, pos, (level.random.nextInt(3) == 0 ? Mars.VENUS_BASALT : Mars.GLOWING_BASALT).get().defaultBlockState());
        rock.setHurtsEntities(1.5f, 12);
        rock.disableDrop();
        rock.setDeltaMovement(speed);
        rock.setRemainingFireTicks(200);
        rock.hurtMarked = true;
    }

    /** Какая погода бывает в этом мире: подсказки для команды. */
    public static java.util.List<String> kinds(ServerLevel level) {
        if (Jupiter.here(level) || Saturn.here(level)) return java.util.List.of(Saturn.here(level) ? "helium_rain" : "red_storm");
        if (IceGiant.here(level)) return java.util.List.of(IceGiant.neptune(level) ? "dark_spot" : "diamond_rain");
        if (level.dimension() == Space.TITAN) return java.util.List.of("methane_rain");
        if (Dwarfs.sky(level) >= 0) return java.util.List.of(Dwarfs.sky(level) == 0 ? "nitrogen_wind" : "air_fall");
        return here(level) ? java.util.List.of(NAMES) : Mercury.here(level) ? java.util.List.of("mercury_calm", "mercury_warning", "mercury_flare", "dawn_crack", "core_storm") : Weather.NAMES;
    }

    /** Погода по команде: на Венере своя, в остальных мирах марсианская. */
    public static boolean set(ServerLevel level, String name) {
        if (Mercury.here(level)) return Mercury.set(level, name, 0);
        if (Dwarfs.sky(level) >= 0) {
            if (!kinds(level).contains(name)) return false;
            MarsData.get(level.getServer()).dwarfNext[Dwarfs.sky(level)] = 1;
            return true;
        }
        if (IceGiant.here(level) || level.dimension() == Space.TITAN) {
            if (!kinds(level).contains(name)) return false;
            if (IceGiant.here(level)) MarsData.get(level.getServer()).iceNext[IceGiant.neptune(level) ? 1 : 0] = 1;
            else MarsData.get(level.getServer()).titanNext = 1;
            return true;
        }
        if (Jupiter.here(level) || Saturn.here(level)) {
            if (!kinds(level).contains(name)) return false;
            if (Saturn.here(level)) MarsData.get(level.getServer()).saturnNext = 1;
            else MarsData.get(level.getServer()).jupiterNext = 1;
            return true;
        }
        if (!here(level)) return Weather.set(level.getServer(), name);
        int kind = java.util.List.of(NAMES).indexOf(name);
        if (kind < 0) return false;
        begin(level, MarsData.get(level.getServer()), CALM + kind);
        return true;
    }

    static ResourceLocation id(String name) {
        return Mars.id(name);
    }
}
