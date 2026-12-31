package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.Countdown;
import dev.holyalt.pocketsun.PocketSun;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Последняя глава. У раны, которую вырвало карманное солнце, висят осколки коры. В рану кладут Сердце системы, и на свет
 * выходит последний осколок солнца. Его держат пять якорей, по одному на каждого из первой экспедиции, а шестым становится игрок.
 */
@EventBusSubscriber(modid = "pocketsun")
public final class Ending {
    /** Ещё ничего, бой с осколком, осколок успокоился, Земля вернулась. */
    public static final int NONE = 0, FIGHT = 1, CALM = 2, HOME = 3;
    /** Середина раны относительно площадки ракеты. */
    public static final BlockPos HEART = new BlockPos(-64, -2, 0);
    /** Расстояние от сердца до якорей и сколько тиков держат каждый. */
    private static final int RING = 21, HOLD = 130;
    /** Длина сцены рождения и того, что идёт после неё, в тиках. */
    public static final int BIRTH = 62 * 20, AFTER = 50 * 20;

    public static boolean here(Level level) {
        return level.dimension() == Space.EARTH;
    }

    /** Земля уже вернулась. */
    public static boolean done(ServerLevel level) {
        return MarsData.get(level.getServer()).ending == HOME;
    }

    /** Есть ли у игрока с собой Сердце системы. */
    static boolean core(Player player) {
        return player.getInventory().findSlotMatchingItem(new ItemStack(Mars.SYSTEM_CORE.get())) >= 0;
    }

    static BlockPos heart(MarsData data) {
        BlockPos pad = data.pads[Flight.EARTH];
        return pad == null ? null : pad.offset(HEART);
    }

    /** Якорь номер i относительно сердца. */
    public static BlockPos anchor(int i) {
        double a = Math.toRadians(i * 72 + 36);
        return new BlockPos((int) Math.round(Math.cos(a) * RING), 3, (int) Math.round(Math.sin(a) * RING));
    }

    // ------------------------------------------------------------------ осколки коры

    /** Остров: середина, высота площадки, радиус, толщина, из чего сделан. */
    private record Isle(int x, int z, int top, int r, int deep, int kind) {
    }

    private static final int PAD = 0, MEADOW = 1, SAND = 2, SNOW = 3, SEA = 4, WOOD = 5;
    private static final Isle[] ISLES = {new Isle(0, 0, 0, 14, 11, PAD), new Isle(-64, 0, 0, 38, 24, MEADOW), new Isle(-30, 46, 7, 13, 10, SAND), new Isle(-96, -48, 12, 14, 13, SNOW), new Isle(-20, -44, -6, 15, 11, SEA), new Isle(-108, 38, 5, 13, 12, WOOD), new Isle(24, 34, 14, 7, 7, WOOD), new Isle(30, -30, -9, 8, 8, SAND), new Isle(-64, 66, 16, 8, 9, SNOW)};

    private static double hash(int x, int y, int z) {
        int h = x * 73428767 ^ y * 9122831 ^ z * 4384243;
        h ^= h >>> 13;
        h *= 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535.0;
    }

    /** Плавный шум по сетке. */
    private static double soft(double x, double z, int salt) {
        int ix = Mth.floor(x), iz = Mth.floor(z);
        double fx = x - ix, fz = z - iz;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        return Mth.lerp(fz, Mth.lerp(fx, hash(ix, salt, iz), hash(ix + 1, salt, iz)), Mth.lerp(fx, hash(ix, salt, iz + 1), hash(ix + 1, salt, iz + 1)));
    }

    /** Высота поверхности острова в столбце или -999. */
    private static int surface(Isle isle, int x, int z) {
        double dx = x - isle.x, dz = z - isle.z, d = Math.hypot(dx, dz), edge = isle.r * (0.82 + 0.30 * soft(x * 0.13 + 50, z * 0.13, isle.kind + 3));
        if (d > edge) return -999;
        double h = isle.top - 0.6 + 2.2 * (soft(x * 0.11, z * 0.11, isle.kind + 20) - 0.5) * Math.min(1, d / 9);
        if (isle.kind == MEADOW) {
            // чаша раны: спуск к сердцу, по краю вал
            double bowl = Mth.clamp((12.5 - d) / 6, 0, 1);
            h -= 3.2 * bowl * bowl * (3 - 2 * bowl);
            h += 1.6 * Math.max(0, 1 - Math.abs(d - 14) / 3);
            // под якорями и у ворот ровно
            if (d > RING - 4 && d < RING + 4) h = Mth.lerp(0.7, h, isle.top + 0.4);
        }
        if (isle.kind == PAD) h = isle.top + 0.5;
        return Mth.floor(h);
    }

    private static BlockState of(java.util.function.Supplier<? extends Block> block) {
        return block.get().defaultBlockState();
    }

    private static BlockState skin(Isle isle, int x, int z, double d) {
        double c = hash(x, 5, z), broad = soft(x * 0.22, z * 0.22, 9);
        return switch (isle.kind) {
            case PAD -> (d > 8.5 && d < 9.6 ? of(Mars.HAZARD) : d <= 8.5 ? (x + z & 1) == 0 ? of(Mars.HULL) : of(Mars.PANEL) : c < 0.5 ? Blocks.GRAVEL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
            case SAND -> (c < 0.12 ? Blocks.RED_SAND : broad > 0.62 ? Blocks.SANDSTONE : Blocks.SAND).defaultBlockState();
            case SNOW -> (broad > 0.6 ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK).defaultBlockState();
            case SEA -> (c < 0.18 ? Blocks.DEAD_BRAIN_CORAL_BLOCK : c < 0.3 ? Blocks.PRISMARINE : broad > 0.55 ? Blocks.GRAVEL : Blocks.SAND).defaultBlockState();
            case WOOD -> (c < 0.25 ? Blocks.COARSE_DIRT : c < 0.5 ? Blocks.ROOTED_DIRT : Blocks.PODZOL).defaultBlockState();
            default -> d < 9 ? (c < 0.30 ? Blocks.MAGMA_BLOCK : c < 0.62 ? Blocks.BLACKSTONE : Blocks.BASALT).defaultBlockState() : d < 13 ? (c < 0.18 ? Blocks.MAGMA_BLOCK : c < 0.6 ? Blocks.SMOOTH_BASALT : Blocks.TUFF).defaultBlockState()
                    : (c < 0.20 ? Blocks.GRAVEL : broad > 0.60 ? Blocks.TUFF : broad > 0.36 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT).defaultBlockState();
        };
    }

    /** Первая посадка: осколки собираются вокруг площадки. */
    static void unfold(ServerLevel level, BlockPos pad) {
        for (int cx = pad.getX() - 128 >> 4; cx <= pad.getX() + 48 >> 4; cx++) for (int cz = pad.getZ() - 80 >> 4; cz <= pad.getZ() + 88 >> 4; cz++) level.getChunk(cx, cz);
        for (Isle isle : ISLES) for (int x = isle.x - isle.r - 6; x <= isle.x + isle.r + 6; x++) for (int z = isle.z - isle.r - 6; z <= isle.z + isle.r + 6; z++) {
            int top = surface(isle, x, z);
            if (top == -999) continue;
            double d = Math.hypot(x - isle.x, z - isle.z), k = Math.min(1, d / isle.r);
            int low = top - 2 - (int) (isle.deep * Math.pow(Math.max(0, 1 - k * k), 0.65) * (0.55 + 0.75 * soft(x * 0.19, z * 0.19, 31)) + 2.5 * hash(x, 7, z));
            for (int y = low; y <= top; y++) {
                int under = top - y;
                BlockState state = under == 0 ? skin(isle, x, z, d) : under < 3 ? (isle.kind == SAND || isle.kind == SEA ? Blocks.SANDSTONE : isle.kind == SNOW ? Blocks.PACKED_ICE : Blocks.DIRT).defaultBlockState()
                        : y - low < 2 && hash(x, y, z) < 0.35 ? Blocks.MAGMA_BLOCK.defaultBlockState() : (under > 10 ? Blocks.DEEPSLATE : hash(x, y + 40, z) < 0.05 ? Blocks.IRON_ORE : Blocks.STONE).defaultBlockState();
                level.setBlock(pad.offset(x, y - 1, z), state, 2 | 16);
            }
            decorate(level, pad, isle, x, top, z, d);
        }
        road(level, pad);
        BlockPos heart = pad.offset(HEART);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
            for (int y = -4; y < 0; y++) level.setBlock(heart.offset(x, y, z), (corner ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_BLACKSTONE).defaultBlockState(), 2);
            for (int y = 0; y < 8; y++) level.setBlock(heart.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        }
        level.setBlock(heart, of(Mars.EARTH_CRADLE), 3);
        for (int i = 0; i < 5; i++) {
            BlockPos at = heart.offset(anchor(i));
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) + Math.abs(z) < 4) {
                level.setBlock(at.offset(x, -1, z), Math.abs(x) + Math.abs(z) == 3 ? of(Mars.HAZARD) : of(Mars.HULL), 2);
                level.setBlock(at.offset(x, -2, z), of(Mars.HULL), 2);
                for (int y = 0; y < 5; y++) level.setBlock(at.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
            }
            level.setBlock(at, of(Mars.EARTH_ANCHOR).setValue(Anchor.WHO, i), 3);
        }
        // дом бабушки Тараса: от него мало что осталось
        house(level, pad.offset(-88, 0, 17), false);
        // записка Юн Со у самой площадки ракеты лежит вместе с остальными планшетами, её кладёт Story
    }

    private static void decorate(ServerLevel level, BlockPos pad, Isle isle, int x, int top, int z, double d) {
        double c = hash(x, 77, z);
        BlockPos at = pad.offset(x, top, z);
        if (isle.kind == PAD) return;
        if (isle.kind == MEADOW) {
            if (d < 15 || Math.abs(d - RING) < 4 || Math.abs(z) < 5 && x > -64) return;
            // вокруг дома чисто
            if (x > -94 && x < -72 && z > 10 && z < 32) return;
            if (c < 0.012) tree(level, at, 4 + (int) (hash(x, 3, z) * 4));
            else if (c < 0.07) level.setBlock(at, Blocks.DEAD_BUSH.defaultBlockState(), 2);
            else if (c < 0.085) level.setBlock(at, Blocks.COBBLESTONE_WALL.defaultBlockState(), 2);
        } else if (isle.kind == WOOD) {
            if (c < 0.05) tree(level, at, 5 + (int) (hash(x, 3, z) * 5));
            else if (c < 0.12) level.setBlock(at, Blocks.DEAD_BUSH.defaultBlockState(), 2);
        } else if (isle.kind == SAND) {
            if (c < 0.014) for (int h = 0; h < 2 + (int) (hash(x, 3, z) * 2); h++) level.setBlock(at.above(h), Blocks.CACTUS.defaultBlockState(), 2 | 16);
            else if (c < 0.05) level.setBlock(at, Blocks.DEAD_BUSH.defaultBlockState(), 2);
        } else if (isle.kind == SEA) {
            if (c < 0.05) level.setBlock(at, Blocks.DEAD_TUBE_CORAL.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false), 2 | 16);
            else if (c < 0.062) for (int h = 0; h < 3; h++) level.setBlock(at.above(h), Blocks.DEAD_HORN_CORAL_BLOCK.defaultBlockState(), 2);
        } else if (c < 0.02) for (int h = 0; h < 2 + (int) (hash(x, 3, z) * 6); h++) level.setBlock(at.above(h), Blocks.BLUE_ICE.defaultBlockState(), 2);
    }

    /** Обгоревший ствол с парой сучьев. */
    private static void tree(ServerLevel level, BlockPos at, int high) {
        for (int h = 0; h < high; h++) level.setBlock(at.above(h), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), 2);
        for (Direction side : Direction.Plane.HORIZONTAL) if (hash(at.getX() + side.getStepX() * 3, 8, at.getZ() + side.getStepZ() * 3) < 0.5)
            level.setBlock(at.above(high - 2).relative(side), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, side.getAxis()), 2);
    }

    /** Обломки дороги между площадкой и большим осколком: прыгать при слабом притяжении легко, но под ногами ядро. */
    private static void road(ServerLevel level, BlockPos pad) {
        for (int x = -27; x <= -9; x++) for (int z = -3; z <= 3; z++) {
            boolean gap = (x == -16 || x == -17 || x == -22 || x == -23) && hash(x, 1, z) < 0.92;
            if (gap || Math.abs(z) == 3 && hash(x, 2, z) < 0.55) continue;
            int y = -1 + (x < -23 ? 0 : x < -17 ? -1 : 0);
            level.setBlock(pad.offset(x, y, z), (z == 0 && Math.floorMod(x, 4) < 2 ? Blocks.WHITE_CONCRETE : hash(x, 4, z) < 0.2 ? Blocks.GRAVEL : Blocks.GRAY_CONCRETE).defaultBlockState(), 2);
            level.setBlock(pad.offset(x, y - 1, z), Blocks.STONE.defaultBlockState(), 2);
            if (hash(x, 6, z) < 0.5) level.setBlock(pad.offset(x, y - 2, z), Blocks.DIRT.defaultBlockState(), 2);
        }
    }

    // ------------------------------------------------------------------ дом

    /** Дом с огородом и столом на шестерых. На осколке он сгоревший, на живой Земле целый. at - угол пола. */
    static void house(ServerLevel level, BlockPos at, boolean alive) {
        BlockState air = Blocks.AIR.defaultBlockState(), log = (alive ? Blocks.SPRUCE_LOG : Blocks.STRIPPED_DARK_OAK_LOG).defaultBlockState(), plank = (alive ? Blocks.CALCITE : Blocks.BLACKSTONE).defaultBlockState();
        // ровная площадка под дом, стол и грядку
        for (int x = -4; x <= 14; x++) for (int z = -4; z <= 17; z++) {
            for (int y = 0; y < 10; y++) level.setBlock(at.offset(x, y, z), air, 2 | 16);
            BlockPos ground = at.offset(x, -1, z);
            level.setBlock(ground, (alive ? Blocks.GRASS_BLOCK : hash(x, 1, z) < 0.4 ? Blocks.GRAVEL : Blocks.COARSE_DIRT).defaultBlockState(), 2);
            for (int y = 2; y < (alive ? 9 : 4); y++) if (!level.getBlockState(at.offset(x, -y, z)).isSolid()) level.setBlock(at.offset(x, -y, z), Blocks.DIRT.defaultBlockState(), 2);
        }
        for (int x = 0; x <= 9; x++) for (int z = 0; z <= 6; z++) {
            boolean wx = x == 0 || x == 9, wz = z == 0 || z == 6;
            level.setBlock(at.offset(x, -1, z), (alive ? Blocks.SPRUCE_PLANKS : hash(x, 8, z) < 0.3 ? Blocks.COARSE_DIRT : Blocks.DARK_OAK_PLANKS).defaultBlockState(), 2);
            for (int y = 0; y < 4; y++) {
                if (!wx && !wz) continue;
                // у сгоревшего дома стены обвалились неровно
                if (!alive && y > 0 && hash(x * 3, y, z * 3) < 0.28 + 0.22 * y) continue;
                boolean window = y == 1 && (wz && (x == 2 || x == 7) || wx && z == 3) || y == 2 && (wz && (x == 2 || x == 7) || wx && z == 3);
                boolean door = z == 6 && x == 4 && y < 2;
                level.setBlock(at.offset(x, y, z), door ? air : wx && wz ? log : window ? alive ? Blocks.GLASS_PANE.defaultBlockState() : air : plank, 2);
            }
        }
        if (alive) {
            // двускатная крыша из тёмной ели
            for (int k = 0; k <= 4; k++) for (int x = -1; x <= 10; x++) for (int s = 0; s < 2; s++) {
                int z = s == 0 ? -1 + k : 7 - k;
                level.setBlock(at.offset(x, 3 + k + (k == 4 ? 0 : 0), z), k == 4 ? Blocks.DARK_OAK_SLAB.defaultBlockState() : Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, s == 0 ? Direction.SOUTH : Direction.NORTH), 2);
                if ((x == 0 || x == 9) && k > 0) for (int y = 4; y < 3 + k; y++) level.setBlock(at.offset(x, y, z), plank, 2);
            }
            for (int y = 3; y < 9; y++) level.setBlock(at.offset(8, y, 1), Blocks.BRICKS.defaultBlockState(), 2);
            level.setBlock(at.offset(8, 9, 1), Blocks.CAMPFIRE.defaultBlockState(), 2);
            BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(net.minecraft.world.level.block.DoorBlock.FACING, Direction.NORTH);
            level.setBlock(at.offset(4, 0, 6), door, 18);
            level.setBlock(at.offset(4, 1, 6), door.setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 18);
            level.setBlock(at.offset(4, 2, 5), Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 18);
            level.setBlock(at.offset(4, 3, 5), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
            for (int k = 0; k < 2; k++) {
                BlockState bed = Blocks.WHITE_BED.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
                level.setBlock(at.offset(1, 0, 2 - k), bed.setValue(net.minecraft.world.level.block.BedBlock.PART, k == 0 ? net.minecraft.world.level.block.state.properties.BedPart.FOOT : net.minecraft.world.level.block.state.properties.BedPart.HEAD), 18);
            }
            level.setBlock(at.offset(8, 0, 2), Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST), 2);
            level.setBlock(at.offset(8, 0, 3), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
            level.setBlock(at.offset(8, 0, 4), Blocks.BARREL.defaultBlockState(), 2);
            for (int[] p : new int[][]{{-3, -3}, {13, -3}, {-3, 16}, {13, 16}}) {
                level.setBlock(at.offset(p[0], 0, p[1]), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                level.setBlock(at.offset(p[0], 1, p[1]), Blocks.LANTERN.defaultBlockState(), 2);
            }
        }
        // стол и шесть стульев
        for (int x = 3; x <= 5; x++) for (int z = 10; z <= 11; z++) level.setBlock(at.offset(x, 0, z), (alive ? Blocks.SPRUCE_SLAB : Blocks.DARK_OAK_SLAB).defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP), 2);
        Block chair = alive ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS;
        for (int x = 3; x <= 5; x++) for (int s = 0; s < 2; s++) if (alive || x != 5 || s == 0) level.setBlock(at.offset(x, 0, s == 0 ? 9 : 12), chair.defaultBlockState().setValue(StairBlock.FACING, s == 0 ? Direction.NORTH : Direction.SOUTH), 2);
        if (alive) {
            level.setBlock(at.offset(4, 1, 10), Blocks.LANTERN.defaultBlockState(), 2);
            level.setBlock(at.offset(3, 1, 11), Blocks.POTTED_DANDELION.defaultBlockState(), 2);
        }
        // грядка
        for (int x = 9; x <= 12; x++) for (int z = 9; z <= 14; z++) {
            boolean row = x == 9 || x == 11;
            level.setBlock(at.offset(x, -1, z), !alive ? Blocks.COARSE_DIRT.defaultBlockState() : row ? Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7) : x == 10 && z == 11 ? Blocks.WATER.defaultBlockState() : Blocks.DIRT_PATH.defaultBlockState(), 2);
            if (row) level.setBlock(at.offset(x, 0, z), alive ? of(Mars.CUCUMBER).setValue(Cucumber.AGE, 1 + (x + z) % 3) : Blocks.DEAD_BUSH.defaultBlockState(), 2 | 16);
        }
        BlockPos sign = at.offset(9, 0, 8);
        level.setBlock(sign, Blocks.OAK_SIGN.defaultBlockState().setValue(net.minecraft.world.level.block.StandingSignBlock.ROTATION, 0), 2);
        if (level.getBlockEntity(sign) instanceof SignBlockEntity board) board.setText(board.getFrontText().setMessage(1, Component.translatable("pocketsun.ending.sign.1")).setMessage(2, Component.translatable("pocketsun.ending.sign.2")), true);
    }

    // ------------------------------------------------------------------ что знает клиент

    /** Состояние концовки: глава, зажжённые якоря, сколько держат каждый, где сердце, размер и цвет осколка, возраст ударной волны. */
    public record State(int phase, int lit, int[] held, BlockPos heart, float radius, float blue, int wave, BlockPos home) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(Mars.id("ending"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.phase);
            buf.writeVarInt(p.lit);
            buf.writeVarIntArray(p.held);
            buf.writeBlockPos(p.heart);
            buf.writeFloat(p.radius);
            buf.writeFloat(p.blue);
            buf.writeVarInt(p.wave + 1);
            buf.writeBlockPos(p.home);
        }, buf -> new State(buf.readVarInt(), buf.readVarInt(), buf.readVarIntArray(), buf.readBlockPos(), buf.readFloat(), buf.readFloat(), buf.readVarInt() - 1, buf.readBlockPos()));

        @Override
        public Type<State> type() {
            return TYPE;
        }
    }

    /** Протуберанец бьёт в эту точку; left - сколько тиков до удара. */
    public record Strike(BlockPos pos, int left) implements CustomPacketPayload {
        public static final Type<Strike> TYPE = new Type<>(Mars.id("ending_strike"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Strike> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.pos);
            buf.writeVarInt(p.left);
        }, buf -> new Strike(buf.readBlockPos(), buf.readVarInt()));

        @Override
        public Type<Strike> type() {
            return TYPE;
        }
    }

    private static State state(MarsData data) {
        BlockPos heart = heart(data);
        int lit = Integer.bitCount(data.anchors);
        float size = data.ending == FIGHT ? (5.2f - 0.72f * lit) * grown : data.ending == CALM ? 1.1f : 0;
        return new State(data.ending, data.anchors, held.clone(), heart == null ? BlockPos.ZERO : heart, size, data.ending == CALM ? 0.9f : 0.12f * lit, wave, data.home == null ? BlockPos.ZERO : data.home);
    }

    // ------------------------------------------------------------------ бой

    private static final int[] held = new int[5];
    private static final List<int[]> strikes = new ArrayList<>();
    private static final java.util.Set<java.util.UUID> hit = new java.util.HashSet<>();
    private static int clock, wave = -1, rest;
    private static float grown = 1;
    private static final ServerBossEvent BAR = new ServerBossEvent(Component.translatable("pocketsun.ending.shard"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_6);

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        clear();
        leaving.clear();
    }

    private static void clear() {
        java.util.Arrays.fill(held, 0);
        strikes.clear();
        hit.clear();
        clock = 0;
        wave = -1;
        rest = 0;
        grown = 1;
        BAR.removeAllPlayers();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MarsData data = MarsData.get(player.server);
        PacketDistributor.sendToPlayer(player, state(data));
        // кто вышел из игры посреди финала, просыпается уже дома
        if (data.ending == HOME && here(player.level())) home(player);
    }

    private static void tell(MinecraftServer server, State state) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) PacketDistributor.sendToPlayer(player, state);
    }

    /** Голос по радио: имя и слова в чат, звук помех. */
    private static void radio(ServerLevel level, String who, String key) {
        Component line = Component.translatable("pocketsun.ending.radio", Component.translatable("pocketsun.ending.name." + who).withStyle(net.minecraft.ChatFormatting.GOLD), Component.translatable(key)).withStyle(net.minecraft.ChatFormatting.WHITE);
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(line);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.MASTER, 0.7f, 1.4f);
        }
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        MarsData data = MarsData.get(level.getServer());
        BlockPos heart = heart(data);
        if (heart == null || data.ending == HOME) return;
        // под ногами открытое ядро: сорвавшихся возвращает трос
        for (ServerPlayer player : List.copyOf(level.players())) if (player.getY() < heart.getY() - 40 && player.isAlive() && !player.isSpectator()) {
            BlockPos back = heart.offset(RING + 9, 3, 0);
            if (player.isPassenger()) player.stopRiding();
            player.teleportTo(level, back.getX() + 0.5, back.getY() + 0.5, back.getZ() + 0.5, 90, 0);
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0;
            player.hurt(level.damageSources().generic(), 3);
            player.displayClientMessage(Component.translatable("pocketsun.belt.tether"), true);
        }
        if (data.ending == FIGHT) fight(level, data, heart);
        else if (data.ending == CALM && level.getGameTime() % 40 == 0) level.sendParticles(ParticleTypes.END_ROD, heart.getX() + 0.5, heart.getY() + 2, heart.getZ() + 0.5, 6, 0.6, 0.8, 0.6, 0.01);
        if (level.getGameTime() % (data.ending == FIGHT ? 4 : 40) == 0) {
            State now = state(data);
            for (ServerPlayer player : level.players()) PacketDistributor.sendToPlayer(player, now);
        }
    }

    private static void fight(ServerLevel level, MarsData data, BlockPos heart) {
        List<ServerPlayer> near = level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && p.blockPosition().closerThan(heart, 60)).toList();
        for (ServerPlayer player : List.copyOf(BAR.getPlayers())) if (!near.contains(player)) BAR.removePlayer(player);
        near.forEach(BAR::addPlayer);
        clock++;
        grown = Math.min(1, clock / 70f);
        int lit = Integer.bitCount(data.anchors);
        float part = 0;
        for (int i = 0; i < 5; i++) {
            if ((data.anchors & 1 << i) != 0) continue;
            BlockPos at = heart.offset(anchor(i));
            long hands = near.stream().filter(p -> p.position().distanceToSqr(Vec3.atBottomCenterOf(at)) < 3.4 * 3.4).count();
            if (hands > 0 && clock > 70) {
                held[i] = Math.min(HOLD, held[i] + (int) Math.min(3, hands));
                if (clock % 6 == 0) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.getX() + 0.5, at.getY() + 1.4, at.getZ() + 0.5, 5, 0.3, 0.6, 0.3, 0.05);
                    level.playSound(null, at, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.6f, 0.6f + 1.2f * held[i] / HOLD);
                }
                if (held[i] >= HOLD) {
                    light(level, data, heart, i);
                    return;
                }
            } else if (clock % 3 == 0) held[i] = Math.max(0, held[i] - 1);
            part = Math.max(part, held[i] / (float) HOLD);
        }
        BAR.setProgress(Mth.clamp(1 - (lit + part) / 6f, 0, 1));
        // волна по земле: её перепрыгивают
        if (wave >= 0) {
            float r = wave * 0.85f;
            for (ServerPlayer player : near) {
                double d = Math.hypot(player.getX() - heart.getX() - 0.5, player.getZ() - heart.getZ() - 0.5);
                if (Math.abs(d - r) > 1.3 || !player.onGround() || !hit.add(player.getUUID())) continue;
                if (player.hurt(MarsDamage.of(level, MarsDamage.SHARD, null), 5)) {
                    player.push((player.getX() - heart.getX() - 0.5) / Math.max(1, d) * 0.9, 0.35, (player.getZ() - heart.getZ() - 0.5) / Math.max(1, d) * 0.9);
                    player.hurtMarked = true;
                }
            }
            if (++wave * 0.85f > 36) wave = -1;
        }
        // удары протуберанцев: круг искр на земле, через секунду с лишним огонь
        for (int k = strikes.size() - 1; k >= 0; k--) {
            int[] s = strikes.get(k);
            double x = s[0] + 0.5, y = s[1] + 0.15, z = s[2] + 0.5;
            if (--s[3] > 0) {
                if (s[3] % 3 == 0) for (int n = 0; n < 10; n++) {
                    double a = n * Math.PI / 5 + s[3] * 0.1;
                    level.sendParticles(ParticleTypes.FLAME, x + Math.cos(a) * 2.3, y, z + Math.sin(a) * 2.3, 1, 0, 0, 0, 0);
                }
                continue;
            }
            strikes.remove(k);
            level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 1.3f);
            level.sendParticles(ParticleTypes.LAVA, x, y, z, 24, 0.9, 0.2, 0.9, 0);
            level.sendParticles(ParticleTypes.EXPLOSION, x, y + 0.6, z, 2, 0.5, 0.2, 0.5, 0);
            for (ServerPlayer player : near) if (player.position().distanceToSqr(x, y, z) < 2.6 * 2.6 && player.hurt(MarsDamage.of(level, MarsDamage.SHARD, null), 7)) player.igniteForSeconds(2);
        }
        if (rest > 0) {
            rest--;
            return;
        }
        if (clock < 110 || near.isEmpty()) return;
        RandomSource random = level.random;
        int beat = 150 - 14 * lit;
        if (clock % beat == beat - 24) level.playSound(null, heart, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3, 0.7f);
        if (clock % beat == 0) {
            wave = 0;
            hit.clear();
            level.playSound(null, heart, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3, 0.6f);
        }
        if (clock % Math.max(16, 44 - 6 * lit) == 0) {
            ServerPlayer aim = near.get(random.nextInt(near.size()));
            Vec3 run = aim.getDeltaMovement().multiply(14, 0, 14);
            BlockPos to = BlockPos.containing(aim.getX() + run.x + random.nextGaussian() * 0.8, aim.getY(), aim.getZ() + run.z + random.nextGaussian() * 0.8);
            for (int k = 0; k < 6 && level.getBlockState(to.below()).isAir(); k++) to = to.below();
            strikes.add(new int[]{to.getX(), to.getY(), to.getZ(), 27});
            for (ServerPlayer player : near) PacketDistributor.sendToPlayer(player, new Strike(to, 27));
        }
        if (lit >= 2 && clock % 420 == 0 && level.getEntitiesOfClass(MarsLife.Wisp.class, new net.minecraft.world.phys.AABB(heart).inflate(48)).size() < 4) for (int k = 0; k < 2; k++) {
            var wisp = Mars.WISP.get().create(level);
            if (wisp == null) continue;
            wisp.moveTo(heart.getX() + random.nextInt(9) - 4, heart.getY() + 8, heart.getZ() + random.nextInt(9) - 4, 0, 0);
            wisp.setTarget(near.get(random.nextInt(near.size())));
            level.addFreshEntity(wisp);
        }
    }

    private static final String[] CREW = {"taras", "ingrid", "samir", "yun", "anna"};

    private static void light(ServerLevel level, MarsData data, BlockPos heart, int i) {
        data.anchors |= 1 << i;
        data.setDirty();
        BlockPos at = heart.offset(anchor(i));
        level.setBlock(at, level.getBlockState(at).setValue(Anchor.LIT, true), 3);
        level.playSound(null, at, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 3, 0.8f + 0.1f * Integer.bitCount(data.anchors));
        level.playSound(null, at, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 1.2f, 1.4f);
        level.sendParticles(ParticleTypes.FLASH, at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 0.5, 1, 0, 0, 0, 0);
        radio(level, CREW[i], "pocketsun.ending." + CREW[i]);
        for (ServerPlayer player : level.players()) if (player.isAlive() && player.blockPosition().closerThan(heart, 60)) player.heal(8);
        rest = 70;
        strikes.clear();
        wave = -1;
        if (data.anchors != 31) return;
        // все пятеро держат: осколок больше не рвётся наружу
        data.ending = CALM;
        data.setDirty();
        clear();
        for (var wisp : level.getEntitiesOfClass(MarsLife.Wisp.class, new net.minecraft.world.phys.AABB(heart).inflate(64))) wisp.discard();
        level.playSound(null, heart, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 4, 0.5f);
        for (ServerPlayer player : level.players()) {
            player.clearFire();
            MarsEvents.title(player, "pocketsun.ending.calm", "pocketsun.ending.calm.sub");
            MarsEvents.award(player, "five_anchors");
        }
        tell(level.getServer(), state(data));
    }

    /** Сердце системы легло в рану. */
    private static void wake(ServerLevel level, MarsData data, BlockPos heart) {
        clear();
        grown = 0;
        data.ending = FIGHT;
        data.setDirty();
        level.setBlock(heart, level.getBlockState(heart).setValue(Cradle.FULL, true), 3);
        level.playSound(null, heart, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 3, 0.5f);
        level.playSound(null, heart, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 3, 0.6f);
        level.sendParticles(ParticleTypes.LAVA, heart.getX() + 0.5, heart.getY() + 1, heart.getZ() + 0.5, 90, 1.5, 1, 1.5, 0);
        for (ServerPlayer player : level.players()) MarsEvents.title(player, "pocketsun.ending.shard", "pocketsun.ending.shard.sub");
        radio(level, "yun", "pocketsun.ending.start");
        tell(level.getServer(), state(data));
    }

    // ------------------------------------------------------------------ возвращение

    /** Кого ещё не перенесли домой и когда это сделать, если клиент промолчит. */
    private static final java.util.Map<java.util.UUID, Integer> leaving = new java.util.HashMap<>();

    /** Шестой якорь - сам игрок. */
    private static void sixth(ServerLevel level, MarsData data, ServerPlayer who) {
        data.ending = HOME;
        data.setDirty();
        int now = level.getServer().getTickCount();
        for (ServerPlayer player : List.copyOf(level.players())) {
            Safe.hold(player, BIRTH + AFTER + 200);
            leaving.put(player.getUUID(), now + BIRTH + 200);
            MarsEvents.award(player, "sixth");
            PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(13, player.blockPosition(), 0, ""));
        }
        prepare(level.getServer(), data);
        tell(level.getServer(), state(data));
    }

    @SubscribeEvent
    public static void late(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        MarsData data = MarsData.get(server);
        // полоса осколка видна только тем, кто у раны
        if (server.getTickCount() % 10 == 0) for (ServerPlayer player : List.copyOf(BAR.getPlayers())) if (data.ending != FIGHT || !here(player.level())) BAR.removePlayer(player);
        if (data.ending != HOME) return;
        // огни садятся, и через полминуты за столом уже сидят
        if (!data.friends && data.home != null && server.overworld().players().stream().anyMatch(p -> p.blockPosition().closerThan(data.home, 40)) && ++waited >= LANDED) {
            waited = 0;
            data.friends = true;
            data.setDirty();
            gather(server.overworld(), data.home);
        }
        for (var entry : List.copyOf(leaving.entrySet())) {
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) leaving.remove(entry.getKey());
            else if (server.getTickCount() > entry.getValue()) home(player);
        }
    }

    /** Через сколько тиков после возвращения все сидят за столом. */
    public static final int LANDED = 470;
    private static int waited;
    /** Стулья: сдвиг от угла дома и куда смотрит тот, кто сидит. Шестой, крайний, остаётся игроку. */
    public static final int[][] SEATS = {{3, 9, 0}, {4, 9, 0}, {5, 9, 0}, {3, 12, 180}, {4, 12, 180}};

    private static void gather(ServerLevel level, BlockPos home) {
        for (int i = 0; i < 5; i++) {
            Friend friend = Mars.CREWMATE.get().create(level);
            if (friend == null) continue;
            BlockPos at = home.offset(SEATS[i][0], 0, SEATS[i][1]);
            friend.getEntityData().set(Friend.WHO, i);
            friend.moveTo(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, SEATS[i][2], 0);
            friend.setYBodyRot(SEATS[i][2]);
            friend.setYHeadRot(SEATS[i][2]);
            level.addFreshEntity(friend);
            level.sendParticles(ParticleTypes.CLOUD, at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, 14, 0.3, 0.4, 0.3, 0.03);
            level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 10, 0.3, 0.5, 0.3, 0.04);
        }
        level.playSound(null, home.offset(4, 0, 10), SoundEvents.WOOD_PLACE, SoundSource.NEUTRAL, 1, 0.8f);
    }

    /** У дома спокойно: ночные гости сюда не ходят. */
    @SubscribeEvent
    public static void guard(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.monster.Enemy) || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        MarsData data = MarsData.get(level.getServer());
        if (data.home != null && event.getEntity().blockPosition().closerThan(data.home, 56)) event.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    /** Клиент досмотрел рождение Земли: пора домой. */
    static void home(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        leaving.remove(player.getUUID());
        if (data.ending != HOME || data.home == null) return;
        ServerLevel earth = player.server.overworld();
        BlockPos at = data.home;
        if (player.isPassenger()) player.stopRiding();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        // сцена шла минуту, а закат должен дождаться
        if (!data.friends && waited == 0) earth.setDayTime(earth.getDayTime() / 24000 * 24000 + 11700);
        player.teleportTo(earth, at.getX() + 7.5, at.getY(), at.getZ() + 16.5, 150, 2);
        player.setRespawnPosition(Level.OVERWORLD, at.offset(4, 0, 8), 180, true, false);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        player.clearFire();
        player.setHealth(player.getMaxHealth());
        MarsEvents.gravity(player);
        Safe.hold(player, AFTER + 100);
        MarsEvents.award(player, "home");
        PacketDistributor.sendToPlayer(player, state(data));
    }

    /** Возвращает обычный мир, ставит дом и переносит к нему ракету. */
    private static void prepare(MinecraftServer server, MarsData data) {
        ServerLevel earth = server.overworld();
        BlockPos wound = Countdown.heal(server);
        if (data.home == null) data.home = find(earth, wound);
        BlockPos at = data.home;
        for (int cx = at.getX() - 40 >> 4; cx <= at.getX() + 60 >> 4; cx++) for (int cz = at.getZ() - 40 >> 4; cz <= at.getZ() + 40 >> 4; cz++) earth.getChunk(cx, cz);
        smooth(earth, at.offset(5, 0, 6), 17);
        house(earth, at, true);
        earth.setDayTime(earth.getDayTime() / 24000 * 24000 + 24000 + 11700);
        earth.setWeatherParameters(24000, 0, false, false);
        earth.setDefaultSpawnPos(at.offset(4, 0, 8), 180);
        // ракета возвращается вместе с экипажем
        if (data.place == Flight.EARTH && data.flight == 0) Flight.bring(server, data, earth, land(earth, at));
        data.setDirty();
    }

    /** Площадка для ракеты недалеко от дома. */
    private static BlockPos land(ServerLevel level, BlockPos home) {
        BlockPos best = home.offset(38, 0, 6);
        int least = 999;
        for (int i = 0; i < 12; i++) {
            double a = -0.9 + i * 0.16;
            int x = home.getX() + 5 + (int) (Math.cos(a) * 36), z = home.getZ() + 6 + (int) (Math.sin(a) * 36), low = 999, high = -999;
            for (int[] d : new int[][]{{0, 0}, {-8, 0}, {8, 0}, {0, -8}, {0, 8}}) {
                int y = ground(level, x + d[0], z + d[1]);
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            if (high - low >= least) continue;
            least = high - low;
            best = new BlockPos(x, (low + high + 1) / 2, z);
        }
        smooth(level, best, 10);
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            double d = Math.hypot(x, z);
            if (d > 7.3) continue;
            level.setBlock(best.offset(x, -1, z), d > 6.3 ? of(Mars.HAZARD) : (x + z & 1) == 0 ? of(Mars.HULL) : of(Mars.PANEL), 2);
            for (int y = 0; y < 26; y++) if (!level.isEmptyBlock(best.offset(x, y, z))) level.setBlock(best.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        }
        return best;
    }

    private static int ground(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        while (p.getY() > level.getMinBuildHeight() + 4 && (level.isEmptyBlock(p.below()) || level.getBlockState(p.below()).is(net.minecraft.tags.BlockTags.LOGS) || level.getBlockState(p.below()).is(net.minecraft.tags.BlockTags.LEAVES))) p.move(Direction.DOWN);
        return p.getY();
    }

    /** Ровная поляна: внутри плоско, к краю сходит на нет. */
    private static void smooth(ServerLevel level, BlockPos mid, int r) {
        int wide = r + 9;
        for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
            double d = Math.hypot(x, z);
            if (d > wide) continue;
            int px = mid.getX() + x, pz = mid.getZ() + z, was = ground(level, px, pz), want = d <= r ? mid.getY() : (int) Math.round(Mth.lerp((d - r) / 9, mid.getY(), was));
            for (int y = want; y < Math.max(was, want) + (d <= r + 4 ? 22 : 1); y++) if (!level.isEmptyBlock(new BlockPos(px, y, pz))) level.setBlock(new BlockPos(px, y, pz), Blocks.AIR.defaultBlockState(), 2 | 16);
            for (int y = Math.min(was, want - 4); y < want; y++) level.setBlock(new BlockPos(px, y, pz), (y == want - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
            if (d > 11 && level.isEmptyBlock(new BlockPos(px, want, pz))) {
                double c = hash(px, 9, pz);
                if (c < 0.28) level.setBlock(new BlockPos(px, want, pz), (c < 0.20 ? Blocks.SHORT_GRASS : c < 0.23 ? Blocks.POPPY : c < 0.26 ? Blocks.CORNFLOWER : Blocks.OXEYE_DAISY).defaultBlockState(), 2);
            }
        }
    }

    /** Самое ровное сухое место у точки появления, но не в воронке от карманного солнца. */
    private static BlockPos find(ServerLevel level, BlockPos wound) {
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        BlockPos spawn = level.getSharedSpawnPos(), best = spawn;
        int least = Integer.MAX_VALUE, clear = PocketSun.RADIUS.get() + 70;
        for (int i = 0; i < 90 && least > 2; i++) {
            int x = spawn.getX() + (int) (Math.cos(i * 2.4) * i * 9), z = spawn.getZ() + (int) (Math.sin(i * 2.4) * i * 9), low = 999, high = -999;
            if (Math.hypot(x - wound.getX(), z - wound.getZ()) < clear) continue;
            for (int[] d : new int[][]{{0, 0}, {-12, 0}, {16, 0}, {0, -12}, {0, 16}, {40, 6}}) {
                int y = generator.getBaseHeight(x + d[0], z + d[1], Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            int score = high - low + (low <= level.getSeaLevel() ? 60 : 0);
            if (score >= least) continue;
            least = score;
            best = new BlockPos(x, Math.max(level.getSeaLevel() + 1, (low + high + 1) / 2), z);
        }
        return best;
    }

    // ------------------------------------------------------------------ блоки

    /** Ложе в ране: сюда кладут Сердце системы, а потом берут его в руки. */
    public static class Cradle extends Block {
        public static final BooleanProperty FULL = BooleanProperty.create("full");
        private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 9, 16);

        public Cradle(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(FULL, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FULL);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer who)) return InteractionResult.SUCCESS;
            MarsData data = MarsData.get(server.getServer());
            if (!here(level) || !pos.equals(heart(data))) return InteractionResult.CONSUME;
            if (data.ending == NONE) {
                int slot = who.getInventory().findSlotMatchingItem(new ItemStack(Mars.SYSTEM_CORE.get()));
                if (slot < 0 && !who.isCreative()) {
                    who.displayClientMessage(Component.translatable("pocketsun.ending.empty"), true);
                    return InteractionResult.CONSUME;
                }
                if (!who.isCreative()) who.getInventory().removeItem(slot, 1);
                wake(server, data, pos);
            } else if (data.ending == FIGHT) who.displayClientMessage(Component.translatable("pocketsun.ending.hold"), true);
            else if (data.ending == CALM) sixth(server, data, who);
            return InteractionResult.CONSUME;
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            level.addParticle(state.getValue(FULL) ? ParticleTypes.END_ROD : ParticleTypes.SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 0.7, pos.getZ() + random.nextDouble(), 0, 0.03, 0);
        }
    }

    /** Кто-то из первой экспедиции за столом. Сидит, оборачивается на игрока и может рассказать пару слов. */
    public static class Friend extends net.minecraft.world.entity.PathfinderMob {
        public static final net.minecraft.network.syncher.EntityDataAccessor<Integer> WHO = net.minecraft.network.syncher.SynchedEntityData.defineId(Friend.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
        private int said;

        public Friend(net.minecraft.world.entity.EntityType<? extends Friend> type, Level level) {
            super(type, level);
            setNoGravity(true);
            setPersistenceRequired();
        }

        @Override
        protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(WHO, 0);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, Player.class, 9));
        }

        @Override
        public Component getName() {
            return hasCustomName() ? super.getName() : Component.translatable("pocketsun.ending.name." + CREW[Mth.clamp(entityData.get(WHO), 0, 4)]);
        }

        @Override
        protected InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
            if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && !level().isClientSide) {
                player.sendSystemMessage(Component.translatable("pocketsun.ending.radio", getName().copy().withStyle(net.minecraft.ChatFormatting.GOLD), Component.translatable("pocketsun.ending.say." + CREW[Mth.clamp(entityData.get(WHO), 0, 4)] + "." + (1 + said++ % 3))));
                playSound(SoundEvents.VILLAGER_AMBIENT, 0.5f, entityData.get(WHO) % 2 == 0 ? 0.8f : 1.2f);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        @Override
        public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
            return source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL) && super.hurt(source, amount);
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        protected void doPush(net.minecraft.world.entity.Entity other) {
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return false;
        }

        @Override
        public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putInt("who", entityData.get(WHO));
        }

        @Override
        public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            entityData.set(WHO, tag.getInt("who"));
        }
    }

    /** Якорь: рядом с ним просто стоят, пока он не загорится. У каждого свой хозяин. */
    public static class Anchor extends Block {
        public static final BooleanProperty LIT = BooleanProperty.create("lit");
        public static final IntegerProperty WHO = IntegerProperty.create("who", 0, 4);
        private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

        public Anchor(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(WHO, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(LIT, WHO);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable(state.getValue(LIT) ? "pocketsun.ending.anchor.lit" : "pocketsun.ending.anchor", Component.translatable("pocketsun.ending.name." + CREW[state.getValue(WHO)])), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (state.getValue(LIT) && random.nextInt(2) == 0) level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, random.nextGaussian() * 0.02, 0.10, random.nextGaussian() * 0.02);
        }
    }

    private Ending() {
    }
}
