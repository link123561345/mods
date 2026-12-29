package dev.holyalt.pocketsun.mars;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Где на Марсе можно дышать: герметичные помещения вокруг работающих генераторов. */
public final class Oxygen {
    public static final int BASE = 6000;
    private static final int ROOM_LIMIT = 6000;
    private static final int LEAK_RADIUS = 3;

    /** walls - блоки, которые держат воздух: по ним проверяется давление. */
    public record Room(LongOpenHashSet cells, boolean sealed, long until, LongOpenHashSet walls) {
    }

    /** Комнаты по мирам: на Марсе и спутниках бывают одинаковые координаты. */
    private static final Map<net.minecraft.resources.ResourceKey<Level>, Map<BlockPos, Room>> ROOMS = new HashMap<>();

    private static Map<BlockPos, Room> rooms(Level level) {
        return ROOMS.getOrDefault(level.dimension(), Map.of());
    }

    public static void clear() {
        ROOMS.clear();
    }

    public static void put(Level level, BlockPos generator, Room room) {
        ROOMS.computeIfAbsent(level.dimension(), key -> new HashMap<>()).put(generator.immutable(), room);
    }

    public static void remove(Level level, BlockPos generator) {
        if (ROOMS.containsKey(level.dimension())) ROOMS.get(level.dimension()).remove(generator);
    }

    public static boolean breathable(Level level, BlockPos pos) {
        if (!Space.harsh(level)) return true;
        if (level.dimension() == Mars.LEVEL) {
            MarsData data = MarsData.get(level.getServer());
            if (data.built && data.crash.closerThan(pos, 7) || Terra.air(level, pos)) return true;
        }
        if (Flight.aboard(level, pos)) return true;
        long cell = pos.asLong(), now = level.getGameTime();
        for (Room room : rooms(level).values()) if (room.until >= now && room.cells.contains(cell)) return true;
        return false;
    }

    /** Место внутри герметичной комнаты; утечка у распределителя не считается. */
    static boolean sealed(Level level, BlockPos pos) {
        for (Room room : rooms(level).values()) if (room.sealed && room.until >= level.getGameTime() && room.cells.contains(pos.asLong())) return true;
        return false;
    }

    static java.util.Collection<Room> all(Level level) {
        return rooms(level).values();
    }

    /** Комнаты, чей распределитель недалеко от места. */
    static java.util.List<Room> near(Level level, BlockPos pos, int distance) {
        java.util.List<Room> found = new java.util.ArrayList<>();
        rooms(level).forEach((generator, room) -> {
            if (generator.closerThan(pos, distance)) found.add(room);
        });
        return found;
    }

    /** Рядом с постройками игроков метеориты не падают. */
    public static boolean nearRoom(Level level, BlockPos pos, int distance) {
        for (BlockPos generator : rooms(level).keySet()) if (generator.closerThan(pos, distance)) return true;
        return false;
    }

    private static boolean airtight(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof DoorBlock) return !state.getValue(DoorBlock.OPEN);
        if (state.getBlock() instanceof TrapDoorBlock) return !state.getValue(TrapDoorBlock.OPEN);
        return state.isCollisionShapeFullBlock(level, pos);
    }

    /** Заливка от генератора. Если места больше предела - помещение не закрыто, воздух держится только рядом. */
    public static Room scan(Level level, BlockPos start, long until) {
        LongOpenHashSet seen = new LongOpenHashSet(), walls = new LongOpenHashSet();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start.asLong());
        queue.add(start);
        BlockPos.MutableBlockPos next = new BlockPos.MutableBlockPos();
        while (!queue.isEmpty() && seen.size() <= ROOM_LIMIT) {
            BlockPos at = queue.poll();
            for (Direction side : Direction.values()) {
                next.setWithOffset(at, side);
                if (seen.contains(next.asLong()) || !level.isLoaded(next)) continue;
                if (airtight(level, next, level.getBlockState(next))) {
                    walls.add(next.asLong());
                    continue;
                }
                seen.add(next.asLong());
                queue.add(next.immutable());
            }
        }
        if (seen.size() <= ROOM_LIMIT) return new Room(seen, true, until, walls);
        LongOpenHashSet near = new LongOpenHashSet();
        for (BlockPos p : BlockPos.betweenClosed(start.offset(-LEAK_RADIUS, -LEAK_RADIUS, -LEAK_RADIUS), start.offset(LEAK_RADIUS, LEAK_RADIUS, LEAK_RADIUS))) near.add(p.asLong());
        return new Room(near, false, until, new LongOpenHashSet());
    }

    public static boolean hasHelmet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(Mars.HELMET.get()) || player.getItemBySlot(EquipmentSlot.HEAD).is(Mars.HELMET_2.get()) || player.getItemBySlot(EquipmentSlot.HEAD).is(Mars.HELMET_3.get());
    }

    /** Баллоны в нагруднике: первый скафандр держит десять минут, второй двадцать, третий тридцать. */
    public static int capacity(Player player) {
        var chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return BASE + (chest.is(Mars.CHESTPLATE_7.get()) ? 120000 : chest.is(Mars.CHESTPLATE_6.get()) ? 84000 : chest.is(Mars.CHESTPLATE_5.get()) ? 54000 : chest.is(Mars.CHESTPLATE_4.get()) ? 40000 : chest.is(Mars.CHESTPLATE_3.get()) ? 30000 : chest.is(Mars.CHESTPLATE_2.get()) ? 18000 : chest.is(Mars.CHESTPLATE.get()) ? 6000 : 0) + (player.getInventory().hasAnyMatching(stack -> stack.is(Mars.BREATH_AMULET.get())) ? 1200 : 0);
    }
}
