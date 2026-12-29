package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Церера и четыре больших спутника Юпитера: Ио, Европа, Ганимед, Каллисто. */
@EventBusSubscriber(modid = "pocketsun")
public final class Galilean {
    public static final List<String> NAMES = List.of("ceres", "io", "europa", "ganymede", "callisto", "titan", "rhea", "iapetus", "enceladus", "miranda", "titania", "triton", "proteus", "pluto", "charon", "haumea", "makemake", "eris");

    /** Номер мира из MoonShape или -1. */
    public static int world(Level level) {
        int place = Space.PLACES.indexOf(level.dimension());
        return place < Flight.CERES ? -1 : NAMES.indexOf(Space.NAMES.get(place));
    }

    public static boolean here(Level level) {
        return world(level) >= 0;
    }

    /** Во сколько раз быстрее, чем у платформы Юпитера, тратится защита: у Ио пояса самые злые, у Каллисто их уже нет. */
    static double harm(Level level) {
        return switch (world(level)) {
            case MoonShape.IO -> 2.6;
            case MoonShape.EUROPA -> 1.5;
            case MoonShape.GANYMEDE -> 0.5;
            case MoonShape.RHEA -> 0.8;
            case MoonShape.IAPETUS -> 0.6;
            case IceShape.ENCELADUS -> 0.9;
            case IceShape.MIRANDA -> 1.1;
            case IceShape.TITANIA, IceShape.TRITON -> 0.7;
            case IceShape.PROTEUS -> 1.2;
            // за гелиопаузой космические лучи злее, а атмосферы почти нет
            case DwarfShape.PLUTO, DwarfShape.CHARON -> 0.8;
            case DwarfShape.HAUMEA, DwarfShape.MAKEMAKE -> 1.0;
            case DwarfShape.ERIS -> 1.3;
            default -> 0;
        };
    }

    static int celsius(Level level, BlockPos pos) {
        return switch (world(level)) {
            case MoonShape.CERES -> -105;
            case MoonShape.IO -> -130;
            case MoonShape.EUROPA -> pos.getY() < 58 ? -2 : -160;
            case MoonShape.GANYMEDE -> -140;
            // под корой Титана тепло: там вода и жизнь
            case MoonShape.TITAN -> pos.getY() < TitanLife.CRUST ? 4 : -179;
            case MoonShape.RHEA -> -174;
            case MoonShape.IAPETUS -> -143;
            // у трещин Энцелада лёд почти тёплый, а в океане плюс
            case IceShape.ENCELADUS -> pos.getY() < 58 ? 3 : pos.getY() < 74 ? -90 : -198;
            case IceShape.MIRANDA -> -187;
            case IceShape.TITANIA -> -184;
            case IceShape.TRITON -> -235;
            case IceShape.PROTEUS -> -222;
            case DwarfShape.PLUTO -> -229;
            case DwarfShape.CHARON -> -220;
            case DwarfShape.HAUMEA -> Dwarfs.lit(level) ? -223 : -241;
            case DwarfShape.MAKEMAKE -> -239;
            case DwarfShape.ERIS -> pos.getY() < 60 ? -236 : -243;
            default -> -139;
        };
    }

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && here(level) && !level.players().isEmpty()) {
            Base.tick(level);
            if (world(level) == MoonShape.TITAN) Tide.tick(level);
            if (Dwarfs.here(level)) Dwarfs.tick(level);
        }
    }

    static void player(ServerPlayer player) {
        if (player.tickCount % 40 != 0 || !player.isAlive() || player.isSpectator()) return;
        ServerLevel level = player.serverLevel();
        BlockPos at = player.blockPosition();
        int kind = world(level);
        VenusShape.Field field = field(level);
        if (kind == MoonShape.CERES && MoonShape.occator(field, at.getX(), at.getZ()) < 0.2) MarsEvents.award(player, "occator");
        if (kind == MoonShape.IO && MoonShape.patera(field, at.getX(), at.getZ()) < 1.1 && at.getY() < 90) MarsEvents.award(player, "patera");
        if (kind == MoonShape.EUROPA && player.isInWater() && at.getY() < 58) MarsEvents.award(player, "europa_ocean");
        if (kind == MoonShape.CALLISTO && MoonShape.valhalla(at.getX(), at.getZ()) < 96) MarsEvents.award(player, "valhalla");
        if (kind == MoonShape.TITAN && at.getY() < TitanLife.CRUST) MarsEvents.award(player, "under_titan");
        if (kind == MoonShape.IAPETUS && MoonShape.zone(kind, field, at.getX(), at.getZ()) == 2 && at.getY() > 150) MarsEvents.award(player, "iapetus_ridge");
        if (kind == IceShape.ENCELADUS && player.isInWater() && at.getY() < 56) MarsEvents.award(player, "enceladus_ocean");
        if (kind == IceShape.MIRANDA && at.getY() > 190 && Math.abs(IceShape.verona(field, at.getX(), at.getZ())) < 14) MarsEvents.award(player, "verona_edge");
        if (kind == IceShape.PROTEUS && IceShape.pharos(at.getX(), at.getZ()) < 0.2) MarsEvents.award(player, "pharos");
        if (kind >= DwarfShape.PLUTO) Dwarfs.player(player, level, kind, field, at);
        if (kind == MoonShape.GANYMEDE || kind == MoonShape.CALLISTO) for (BlockPos p : BlockPos.betweenClosed(at.offset(-3, -2, -3), at.offset(3, 2, 3))) if (level.getBlockState(p).is(Mars.CRYO_MOSS.get())) {
            MarsEvents.award(player, "simple_life");
            break;
        }
    }

    // ------------------------------------------------------------------ рельеф

    /** part: height - высота, zone - номер биома, ocean - пустота под льдом Европы (меньше нуля внутри). */
    public record Relief(NoiseHolder noise, String world, String part) implements DensityFunction.SimpleFunction {
        public static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(NoiseHolder.CODEC.fieldOf("noise").forGetter(Relief::noise),
                Codec.STRING.fieldOf("world").forGetter(Relief::world), Codec.STRING.fieldOf("part").forGetter(Relief::part)).apply(i, Relief::new));
        private static final KeyDispatchDataCodec<Relief> DISPATCH = KeyDispatchDataCodec.of(CODEC);

        @Override
        public double compute(FunctionContext context) {
            VenusShape.Field field = (x, y, z) -> noise.getValue(x, y, z) * 0.8;
            int kind = NAMES.indexOf(world), x = context.blockX(), z = context.blockZ();
            if (kind == MoonShape.TITAN && part.equals("under")) return TitanLife.caves(field, x, context.blockY(), z);
            return switch (part) {
                case "zone" -> -0.8 + 0.4 * MoonShape.zone(kind, field, x, z);
                case "floor" -> ((kind == IceShape.ENCELADUS ? IceShape.floor(field, x, z) : MoonShape.floor(field, x, z)) - 128) / 160;
                case "roof" -> ((kind == IceShape.ENCELADUS ? IceShape.roof(field, x, z) : MoonShape.roof(field, x, z)) - 128) / 160;
                default -> (MoonShape.height(kind, field, x, z) - 128) / 160;
            };
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Relief(visitor.visitNoise(noise), world, part));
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
        NormalNoise noise = level.getChunkSource().randomState().getOrCreateNoise(ResourceKey.create(Registries.NOISE, Mars.id("galilean")));
        return (x, y, z) -> noise.getValue(x, y, z) * 0.8;
    }

    /** Можно ли сажать здесь ракету: не в лаву, не на тонкий лёд и не на склон хребта. */
    static boolean fit(ServerLevel level, int x, int z) {
        int kind = world(level), zone = MoonShape.zone(kind, field(level), x, z);
        return zone == 0 || kind == MoonShape.IO && zone < 3 || kind == MoonShape.CALLISTO && zone == 1 || kind == MoonShape.RHEA && zone == 2 || kind == MoonShape.IAPETUS && zone == 1 || kind == IceShape.TRITON && zone > 0;
    }

    // ------------------------------------------------------------------ украшения мира

    /** Один раз на чанк: курильщики, соляные пятна, тёплые гроты в горах. */
    static boolean decorate(WorldGenLevel level, RandomSource random, BlockPos pos) {
        int kind = world(level.getLevel()), x0 = pos.getX() >> 4 << 4, z0 = pos.getZ() >> 4 << 4;
        if (kind < 0) return false;
        VenusShape.Field field = field(level.getLevel());
        if (kind == MoonShape.CERES) spots(level, field, x0, z0);
        if (kind == MoonShape.TITAN) TitanLife.decorate(level, field, random, x0, z0);
        if (kind >= DwarfShape.PLUTO) Dwarfs.decorate(level, field, random, kind, x0, z0);
        else if (kind >= IceShape.ENCELADUS || kind == MoonShape.EUROPA || kind == MoonShape.TITAN) IceDecor.decorate(level, field, random, kind, x0, z0);
        if (random.nextInt(4) == 0) boulder(level, kind, x0 + 2 + random.nextInt(12), z0 + 2 + random.nextInt(12), random);
        if (kind == MoonShape.IO && random.nextInt(5) == 0) vent(level, x0 + random.nextInt(16), z0 + random.nextInt(16), random);
        if (kind == MoonShape.EUROPA && random.nextInt(4) == 0) smoker(level, field, x0 + 4 + random.nextInt(8), z0 + 4 + random.nextInt(8), random);
        if (kind == MoonShape.GANYMEDE || kind == MoonShape.CALLISTO) {
            int x = x0 + 8, z = z0 + 8;
            // в горы вода поднимается по разломам: там гроты и живёт всё, что тут вообще живёт
            if (MoonShape.zone(kind, field, x, z) == 2 && random.nextInt(5) < 2) grotto(level, field, kind, x, z, random);
        }
        return true;
    }

    /** Соляной купол в середине Оккатора и россыпь пятен поменьше к востоку от него. */
    private static void spots(WorldGenLevel level, VenusShape.Field field, int x0, int z0) {
        if (MoonShape.occator(field, x0 + 8, z0 + 8) > 0.75) return;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            double d = MoonShape.occator(field, x, z), patch = field.at(x * 1.5 + 90, 17, z * 1.5);
            if (d > 0.19 + 0.05 * patch && (d > 0.6 || patch < 0.42)) continue;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            for (int h = 1; h <= 3; h++) level.setBlock(p.set(x, y - h, z), Mars.BRIGHT_SALT.get().defaultBlockState(), 2);
        }
    }

    private static void boulder(WorldGenLevel level, int kind, int x, int z, RandomSource random) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y - 1, z);
        if (y < 66 || !MarsFeatures.ground(level.getBlockState(p))) return;
        BlockState rock = List.of(Mars.CERES_ROCK, Mars.IO_ROCK, Mars.EUROPA_ICE, Mars.GANYMEDE_ROCK, Mars.CALLISTO_ROCK, Mars.TITAN_ICE, Mars.RHEA_ICE, Mars.IAPETUS_ICE, Mars.ENCELADUS_ICE, Mars.MIRANDA_ICE, Mars.TITANIA_ROCK, Mars.TRITON_ICE, Mars.PROTEUS_ROCK, Mars.PLUTO_ICE, Mars.CHARON_ICE, Mars.HAUMEA_ICE, Mars.MAKEMAKE_ICE, Mars.ERIS_ICE).get(kind).get().defaultBlockState();
        double r = 0.9 + random.nextDouble() * 1.3;
        for (int i = -2; i <= 2; i++) for (int k = -2; k <= 2; k++) for (int h = -2; h <= 2; h++)
            if (Math.sqrt(i * i + k * k + h * h * 1.5) + random.nextDouble() * 0.5 < r + 0.3) level.setBlock(p.set(x + i, y + h, z + k), rock, 2);
    }

    private static void vent(WorldGenLevel level, int x, int z, RandomSource random) {
        BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
        if (top.getY() < 70 || !level.getFluidState(top.below()).isEmpty()) return;
        for (int i = 0; i < 14; i++) {
            BlockPos at = top.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            at = new BlockPos(at.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, at.getX(), at.getZ()) - 1, at.getZ());
            if (MarsFeatures.ground(level.getBlockState(at))) level.setBlock(at, (random.nextInt(3) == 0 ? Mars.IO_ROCK : Mars.RED_SULFUR).get().defaultBlockState(), 2);
        }
        level.setBlock(top.below(), Mars.FUMAROLE.get().defaultBlockState(), 2);
    }

    /** Чёрный курильщик: труба на дне океана, вокруг самая богатая руда. */
    private static void smoker(WorldGenLevel level, VenusShape.Field field, int x, int z, RandomSource random) {
        int y = (int) Math.round(MoonShape.floor(field, x, z)), high = 5 + random.nextInt(7);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int h = -2; h <= high; h++) for (int i = -2; i <= 2; i++) for (int k = -2; k <= 2; k++) {
            if (Math.hypot(i, k) > 2.3 * (1 - h / (high + 3.0))) continue;
            p.set(x + i, y + h, z + k);
            if (level.getBlockState(p).isAir()) continue;
            level.setBlock(p, (random.nextInt(4) == 0 ? Mars.RHODIUM_ORE.get() : random.nextInt(9) == 0 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE).defaultBlockState(), 2);
        }
        p.set(x, y + high, z);
        level.setBlock(p, Mars.FUMAROLE.get().defaultBlockState(), 2);
    }

    /** Грот в склоне: пол во мху, в середине незамерзающая вода, вокруг растут ростки. */
    private static void grotto(WorldGenLevel level, VenusShape.Field field, int kind, int x, int z, RandomSource random) {
        int top = (int) MoonShape.height(kind, field, x, z), y = Math.max(74, top - 12 - random.nextInt(9));
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        double rx = 6 + random.nextInt(2), ry = 4 + random.nextInt(2);
        BlockState moss = Mars.CRYO_MOSS.get().defaultBlockState(), water = Blocks.WATER.defaultBlockState(), rock = (kind == MoonShape.GANYMEDE ? Mars.GANYMEDE_ROCK : Mars.CALLISTO_ROCK).get().defaultBlockState();
        for (int i = -7; i <= 7; i++) for (int k = -7; k <= 7; k++) for (int h = -4; h <= 6; h++) {
            double d = Math.pow(i / rx, 2) + Math.pow(k / rx, 2) + Math.pow(h / ry, 2);
            p.set(x + i, y + h, z + k);
            boolean solid = !level.getBlockState(p).isAir();
            if (d < 1 && h >= -1) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            else if (d < 1.5 && h < 0) {
                double pool = Math.hypot(i, k);
                level.setBlock(p, h == -2 && pool < 2.6 || h == -3 && pool < 1.8 ? water : h == -2 ? moss : rock, 2);
            } else if (d < 1.5 && solid && random.nextInt(4) == 0) level.setBlock(p, moss, 2);
        }
        // выход наружу: ход поднимается к поверхности в сторону склона
        double turn = 0, low = 999;
        for (int a = 0; a < 8; a++) {
            double h = MoonShape.height(kind, field, x + Math.cos(a * 0.785) * 15, z + Math.sin(a * 0.785) * 15);
            if (h < low) {
                low = h;
                turn = a * 0.785;
            }
        }
        for (int s = 4; s < 16; s++) for (int i = -1; i <= 1; i++) for (int h = 0; h < 3; h++) {
            // дальше шестнадцати блоков от середины чанка писать нельзя
            p.set(x + Math.round((float) (Math.cos(turn) * s - Math.sin(turn) * i)), y - 1 + h + (int) Math.max(0, (s - 6) * Math.max(0, low - y) / 10), z + Math.round((float) (Math.sin(turn) * s + Math.cos(turn) * i)));
            if (level.getFluidState(p).isEmpty()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        for (int n = random.nextInt(2); n > 0; n--) {
            Wild.Tardigrade mob = Mars.ICE_TARDIGRADE.get().create(level.getLevel());
            if (mob == null) break;
            mob.moveTo(x + 3.5 - random.nextInt(2) * 7, y - 1, z + 0.5, random.nextFloat() * 360, 0);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
        }
        for (int n = 0; n < 46; n++) {
            p.set(x + random.nextInt(13) - 6, y - 1, z + random.nextInt(13) - 6);
            if (level.getBlockState(p).isAir() && level.getBlockState(p.below()).is(Mars.CRYO_MOSS.get())) level.setBlock(p, (random.nextInt(5) == 0 ? Mars.SPORE_BULB : Mars.CRYO_SPROUT).get().defaultBlockState(), 2);
        }
    }

    // ------------------------------------------------------------------ блоки

    /** Фумарола: на Ио из неё бьёт сернистый газ, на дне Европы - горячая вода. */
    public static class Fumarole extends Block {
        public Fumarole(Properties properties) {
            super(properties);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            boolean wet = !level.getFluidState(pos.above()).isEmpty();
            for (int i = 0; i < (wet ? 5 : 3); i++) level.addAlwaysVisibleParticle(wet ? ParticleTypes.BUBBLE_COLUMN_UP : random.nextBoolean() ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CLOUD, true, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 1, pos.getZ() + 0.3 + random.nextDouble() * 0.4, random.nextGaussian() * 0.02, wet ? 0.4 : 0.12, random.nextGaussian() * 0.02);
            if (random.nextInt(12) == 0) level.playLocalSound(pos, wet ? SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT : SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 0.5f, false);
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.Entity entity) {
            if (!entity.isSteppingCarefully() && entity instanceof net.minecraft.world.entity.LivingEntity) entity.hurt(level.damageSources().hotFloor(), 1);
            super.stepOn(level, pos, state, entity);
        }
    }

    /** Самая простая жизнь: ростки и споры держатся на тёплом мху и свету не рады. */
    public static class Sprout extends BushBlock {
        private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 11, 13);

        public Sprout(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return state.is(Mars.CRYO_MOSS.get());
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(3) == 0) level.addParticle(Mars.MOTE.get(), pos.getX() + random.nextDouble(), pos.getY() + 0.5 + random.nextDouble() * 0.6, pos.getZ() + random.nextDouble(), 0, 0.004, 0);
        }
    }

    /** Мох растёт сам, пока рядом есть вода: ростки можно разводить на базе. */
    public static class Moss extends Block {
        public Moss(Properties properties) {
            super(properties);
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (!wet(level, pos) || !level.isEmptyBlock(pos.above()) || random.nextInt(3) > 0) return;
            level.setBlockAndUpdate(pos.above(), (random.nextInt(6) == 0 ? Mars.SPORE_BULB : Mars.CRYO_SPROUT).get().defaultBlockState());
        }

        private static boolean wet(LevelReader level, BlockPos pos) {
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)) return true;
            return false;
        }
    }

    /** Спора-луковица лопается в руке и даёт немного воздуха. */
    static void breathe(Player player) {
        player.setData(Mars.AIR.get(), Math.min(Oxygen.capacity(player), player.getData(Mars.AIR.get()) + 900));
    }

    private Galilean() {
    }
}
