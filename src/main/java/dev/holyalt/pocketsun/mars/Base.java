package dev.holyalt.pocketsun.mars;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** Своя база: складные купола и переходы, шлюзовые двери, пульт. */
public final class Base {
    public enum Kit {
        HABITAT, GREENHOUSE, TUNNEL,
        /** Вольфрамовый купол для Венеры. */
        VAULT,
        /** Комната под камнем для Меркурия: шахта с лестницей, шлюз, климат-модуль. */
        BUNKER
    }

    // ------------------------------------------------------------------ чертежи

    private record Step(BlockPos pos, BlockState state, int delay) {
    }

    /** Чертёж в своих осях: a - к игроку вдоль шлюза, b - вбок, y - от уровня пола. */
    private static class Plan {
        final BlockPos center;
        final Direction back, side;
        final Map<BlockPos, Step> steps = new LinkedHashMap<>();

        Plan(BlockPos center, Direction back) {
            this.center = center;
            this.back = back;
            side = back.getClockWise();
        }

        BlockPos at(int a, int y, int b) {
            return center.relative(back, a).relative(side, b).above(y);
        }

        void put(int a, int y, int b, BlockState state, int delay) {
            BlockPos pos = at(a, y, b);
            // место в очереди берём последнее: мебель появляется после стен
            steps.remove(pos);
            steps.put(pos, new Step(pos, state, delay));
        }

        void put(int a, int y, int b, Block block, int delay) {
            put(a, y, b, block.defaultBlockState(), delay);
        }

        void door(int a, int b, int delay) {
            BlockState door = Mars.PRESSURE_DOOR.get().defaultBlockState().setValue(DoorBlock.FACING, back);
            put(a, 1, b, door, delay);
            put(a, 2, b, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), delay);
        }
    }

    private static final int R = 6;

    private static boolean in(int a, int y, int b) {
        int h = Math.max(0, y - 2);
        return a * a + b * b + h * h * 1.2 <= 39.7;
    }

    private static boolean shell(int a, int y, int b) {
        return !in(a + 1, y, b) || !in(a - 1, y, b) || !in(a, y, b + 1) || !in(a, y, b - 1) || !in(a, y + 1, b);
    }

    private static Plan dome(BlockPos center, Direction back, boolean garden) {
        Plan p = new Plan(center, back);
        for (int a = -R - 1; a <= R + 1; a++)
            for (int b = -R - 1; b <= R + 1; b++) {
                if (!in(a, 1, b)) continue;
                int ring = (int) (Math.sqrt(a * a + b * b) * 2.2);
                boolean edge = shell(a, 1, b);
                p.put(a, 0, b, garden && !edge && b != 0 && Math.abs(b) < 5 && Math.abs(a) < 5 ? Mars.HYDROPONIC.get() : edge ? Mars.HULL.get() : Mars.HULL_TILES.get(), ring);
                p.put(a, -1, b, Mars.HULL.get(), ring);
                double turn = (Math.atan2(b, a) / Math.PI + 1) * 5;
                for (int y = 1; y < 9; y++) {
                    if (!in(a, y, b)) continue;
                    boolean rib = y == 1 || a == 0 || b == 0 || Math.abs(a) == Math.abs(b) && y < 5;
                    Block block = !shell(a, y, b) ? Blocks.AIR : !in(a, y + 1, b) && a == 0 && b == 0 || y == 3 && Math.abs(a) == Math.abs(b) ? Mars.HULL_LIGHT.get() : rib ? Mars.HULL.get() : Mars.HULL_GLASS.get();
                    p.put(a, y, b, block, block == Blocks.AIR ? 2 : (int) (16 + y * 6 + turn));
                }
            }
        // шлюз: две двери, между ними два шага
        for (int a = R; a <= R + 3; a++)
            for (int b = -1; b <= 1; b++) {
                for (int y = 0; y <= 3; y++) p.put(a, y, b, b == 0 && (y == 1 || y == 2) ? Blocks.AIR : y == 3 && b == 0 && a == R + 2 ? Mars.HULL_LIGHT.get() : y == 3 && a == R + 3 ? Mars.HAZARD.get() : Mars.HULL.get(), 14 + y * 6);
                p.put(a, -1, b, Mars.HULL.get(), 12);
            }
        for (int a = R + 4; a <= R + 5; a++) for (int b = -1; b <= 1; b++) for (int y = 1; y <= 3; y++) p.put(a, y, b, Blocks.AIR, 2);
        // порог: если грунт у двери ниже, под ногами всё равно ровно
        for (int b = -1; b <= 1; b++) p.put(R + 4, 0, b, Mars.HULL_TILES.get(), 14);
        p.door(R, 0, 64);
        p.door(R + 3, 0, 68);
        // солнечное поле за куполом, аккумулятор вделан в стену
        for (int b = -3; b <= 3; b++) {
            for (int a = -R - 2; a < -R; a++) {
                p.put(a, 0, b, Mars.HULL_TILES.get(), 52);
                p.put(a, -1, b, Mars.HULL.get(), 50);
                for (int y = 2; y <= 3; y++) p.put(a, y, b, Blocks.AIR, 2);
            }
            p.put(-R - 1, 1, b, Mars.CABLE.get(), 58 + Math.abs(b));
            p.put(-R - 2, 1, b, Mars.SOLAR.get(), 62 + Math.abs(b) * 2);
        }
        // заземление солнечного поля
        p.put(-R - 2, 0, 4, Mars.HULL.get(), 52);
        p.put(-R - 2, -1, 4, Mars.HULL.get(), 50);
        p.put(-R - 2, 1, 4, Mars.ROD.get(), 70);
        p.put(-R, 1, 0, Mars.BATTERY.get().defaultBlockState().setValue(Machine.FACING, back), 60);
        p.put(-R + 1, 1, 0, Mars.GENERATOR.get().defaultBlockState().setValue(Machine.FACING, back), 70);
        p.put(-R + 1, 1, 1, Mars.MONITOR.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, back), 72);
        p.put(-R + 1, 1, -1, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, back), 72);
        if (garden) {
            // ток к лампе идёт под полом
            for (int a = -R; a <= 0; a++) {
                p.put(a, -1, 0, Mars.CABLE.get(), 40);
                p.put(a, -2, 0, Mars.HULL.get(), 12);
            }
            p.put(-R, 0, 0, Mars.CABLE.get(), 41);
            for (int y = 0; y < 5; y++) p.put(0, y, 0, Mars.CABLE.get(), 60 + y * 2);
            p.put(0, 5, 0, Mars.GROW_LAMP.get(), 74);
        } else {
            BlockState bed = Blocks.ORANGE_BED.defaultBlockState().setValue(BedBlock.FACING, back);
            p.put(1, 1, -4, bed, 76);
            p.put(2, 1, -4, bed.setValue(BedBlock.PART, BedPart.HEAD), 76);
            p.put(-2, 1, 4, Blocks.CRAFTING_TABLE, 74);
            p.put(-1, 1, 4, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, p.side.getOpposite()), 76);
            p.put(0, 1, 4, Mars.HULL_LIGHT.get(), 75);
        }
        return p;
    }

    /** Тот же купол, но из вольфрама и с ветряками вместо солнечных панелей. */
    private static Plan vault(BlockPos center, Direction back) {
        Plan p = dome(center, back, false);
        for (Map.Entry<BlockPos, Step> entry : p.steps.entrySet()) {
            Step step = entry.getValue();
            BlockState strong = Crush.strong(step.state);
            if (strong != null) entry.setValue(new Step(step.pos, strong, step.delay));
        }
        for (int b = -3; b <= 3; b++) p.put(-R - 2, 1, b, b % 3 == 0 ? Mars.WIND_TURBINE.get() : Mars.TUNGSTEN_PLATING.get(), 62 + Math.abs(b) * 2);
        // над ветряками пусто, иначе их не раскрутит
        for (int b = -3; b <= 3; b++) p.put(-R - 2, 2, b, Blocks.AIR, 2);
        // охладитель в полу посередине, чтобы холода хватило на весь купол; ток идёт к нему под плитами
        for (int a = -R; a <= 0; a++) {
            p.put(a, -1, 0, Mars.CABLE.get(), 40);
            p.put(a, -2, 0, Mars.TUNGSTEN_PLATING.get(), 12);
        }
        p.put(-R, 0, 0, Mars.CABLE.get(), 41);
        p.put(0, 0, 0, Mars.COOLER.get().defaultBlockState().setValue(Machine.FACING, back), 78);
        return p;
    }

    /** На сколько блоков ниже входа лежит пол бункера: середина жилого слоя Меркурия. */
    static final int DOWN = 20;

    /**
     * Бункер: наверху будка с лестницей и солнечные панели, внизу шлюз и комната девять на девять.
     * Воздух держат стены; кабель идёт снаружи, за обшивкой, а в комнату ток попадает через аккумуляторы, вделанные в стену.
     */
    private static Plan bunker(BlockPos center, Direction back) {
        Plan p = new Plan(center, back);
        Block wall = Mars.HULL.get(), floor = Mars.HULL_TILES.get(), lamp = Mars.HULL_LIGHT.get(), air = Blocks.AIR;
        // площадка наверху и воздух над ней
        for (int a = 1; a <= 11; a++) for (int b = -2; b <= 2; b++) {
            for (int y = 1; y <= 4; y++) p.put(a, DOWN + y, b, air, 2);
            p.put(a, DOWN, b, a > 6 && Math.abs(b) < 2 ? floor : wall, 6 + a);
        }
        // будка, потом шахта сверху вниз
        for (int a = 7; a <= 9; a++) for (int b = -1; b <= 1; b++) {
            for (int y = DOWN + 3; y >= 0; y--) {
                boolean hole = a == 8 && b == 0 && y > 0 && y < DOWN + 3 || a == 9 && b == 0 && (y == DOWN + 1 || y == DOWN + 2);
                int t = 14 + (DOWN + 3 - y) * 2;
                p.put(a, y, b, hole ? air : y == DOWN + 3 && a == 8 && b == 0 || a == 9 && b == 0 && y < DOWN && y % 6 == 3 ? lamp : y == DOWN + 3 && a == 9 ? Mars.HAZARD.get() : wall, t);
            }
        }
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, p.side.getOpposite());
        for (int y = DOWN + 1; y >= 1; y--) p.put(8, y, 0, ladder, 70 + (DOWN - y));
        // комната
        for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) for (int y = -1; y <= 5; y++) {
            boolean side = Math.abs(a) == 5 || Math.abs(b) == 5, edge = side || y <= 0 || y == 5;
            boolean light = y == 5 && Math.abs(a) == 2 && Math.abs(b) == 2 || side && y == 3 && (Math.abs(a) == 5 ? Math.abs(b) == 3 && a < 0 : Math.abs(a) == 3);
            p.put(a, y, b, !edge ? air : light ? lamp : y == 0 && !side ? floor : side && y == 1 && (a + b & 1) == 0 ? Mars.HAZARD.get() : wall, edge ? 66 + (5 - y) * 5 + Math.abs(b) : 60);
        }
        // шлюз между шахтой и комнатой
        for (int b = -1; b <= 1; b++) for (int y = -1; y <= 3; y++) p.put(6, y, b, b == 0 && (y == 1 || y == 2) ? air : b == 0 && y == 3 ? lamp : wall, 100);
        for (int a = 5; a <= 7; a += 2) for (int y = 1; y <= 2; y++) p.put(a, y, 0, air, 100);
        p.door(5, 0, 118);
        p.door(7, 0, 122);
        // ток: панели, кабель за обшивкой, два аккумулятора в стене
        Block cable = Mars.CABLE.get();
        for (int a = 2; a <= 6; a++) p.put(a, DOWN + 1, 0, cable, 80 + a);
        for (int a = 2; a <= 6; a++) for (int b = -1; b <= 1; b += 2) p.put(a, DOWN + 1, b, Mars.SOLAR.get(), 90 + a * 2);
        for (int y = DOWN; y >= 4; y--) p.put(6, y, 0, cable, 90 + (DOWN - y));
        p.put(6, 4, -1, cable, 112);
        for (int y = 4; y >= 1; y--) p.put(6, y, -2, cable, 113);
        for (int y = 1; y <= 2; y++) p.put(5, y, -2, Mars.BATTERY.get().defaultBlockState().setValue(Machine.FACING, back.getOpposite()), 116);
        p.put(4, 1, -2, Mars.GENERATOR.get().defaultBlockState().setValue(Machine.FACING, back.getOpposite()), 126);
        p.put(4, 2, -2, Mars.CLIMATE.get().defaultBlockState().setValue(Machine.FACING, back.getOpposite()), 130);
        // обстановка
        p.put(4, 1, 3, Mars.MONITOR.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, back.getOpposite()), 132);
        p.put(4, 1, 2, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, back.getOpposite()), 132);
        BlockState bed = Blocks.ORANGE_BED.defaultBlockState().setValue(BedBlock.FACING, back.getOpposite());
        p.put(-3, 1, -4, bed, 134);
        p.put(-4, 1, -4, bed.setValue(BedBlock.PART, BedPart.HEAD), 134);
        p.put(-1, 1, 4, Blocks.CRAFTING_TABLE, 134);
        p.put(-2, 1, 4, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, p.side.getOpposite()), 134);
        return p;
    }

    static boolean hull(BlockState state) {
        return state.is(Mars.TUNGSTEN_PLATING.get()) || state.is(Mars.TUNGSTEN_GLASS.get()) || state.is(Mars.TUNGSTEN_LIGHT.get()) || state.is(Mars.HEAT_TILES.get()) || state.is(Mars.HULL.get()) || state.is(Mars.HULL_GLASS.get()) || state.is(Mars.HULL_LIGHT.get()) || state.is(Mars.HULL_TILES.get());
    }

    /** Переход от стены купола: до соседнего купола напротив, а если его нет - девять блоков и дверь наружу. */
    private static Plan tunnel(Level level, BlockPos wall, Direction out) {
        BlockPos inside = wall.relative(out.getOpposite());
        if (!hull(level.getBlockState(wall)) || !level.getBlockState(inside).isAir()) return null;
        int drop = 0;
        while (drop < 8 && level.getBlockState(inside.below(drop + 1)).isAir()) drop++;
        BlockPos floor = wall.below(drop + 1);
        if (drop > 3) return null;
        int length = 9;
        boolean link = false;
        for (int k = 3; k <= 14 && !link; k++) {
            BlockPos far = floor.relative(out, k);
            if (hull(level.getBlockState(far.above())) && hull(level.getBlockState(far.above(2))) && level.getBlockState(far.relative(out).above()).isAir()) {
                link = true;
                length = k;
            }
        }
        Plan p = new Plan(floor, out);
        for (int a = 0; a <= length; a++)
            for (int b = -2; b <= 2; b++)
                for (int y = -1; y <= 4; y++) {
                    BlockState old = level.getBlockState(p.at(a, y, b));
                    boolean edge = Math.abs(b) == 2 || y <= 0 || y == 4, cap = a == 0 || a == length;
                    if (cap && edge && hull(old)) continue;
                    Block block;
                    if (a == 0 && !edge) block = hull(old) ? Blocks.AIR : Mars.HULL.get();
                    else if (a == length && !edge) block = Mars.HULL.get();
                    else if (!edge) block = Blocks.AIR;
                    else if (y == 0) block = Mars.HULL_TILES.get();
                    else if (y == 4 && b == 0 && a % 4 == 2) block = Mars.HULL_LIGHT.get();
                    else block = !cap && a % 3 != 0 && y > 1 && !(y == 4 && Math.abs(b) == 2) ? Mars.HULL_GLASS.get() : Mars.HULL.get();
                    p.put(a, y, b, block, block == Blocks.AIR && a > 0 ? 1 : a * 4 + Math.max(0, y) * 2 + (a == 0 ? 60 : 0));
                }
        p.door(length, 0, length * 4 + 14);
        // от вольфрамового купола идёт вольфрамовый переход
        BlockState from = level.getBlockState(wall);
        if (from.is(Mars.TUNGSTEN_GLASS.get()) || from.is(Mars.TUNGSTEN_PLATING.get())) for (Map.Entry<BlockPos, Step> entry : p.steps.entrySet()) {
            BlockState strong = Crush.strong(entry.getValue().state);
            if (strong != null) entry.setValue(new Step(entry.getKey(), strong, entry.getValue().delay));
        }
        return p;
    }

    /** Чертёж целиком ложится на природный грунт и ничего чужого не ломает. */
    private static boolean fits(Level level, Plan plan, Kit kit) {
        boolean tunnel = kit == Kit.TUNNEL;
        for (Step step : plan.steps.values()) {
            BlockState old = level.getBlockState(step.pos);
            if (!level.isLoaded(step.pos) || level.getBlockEntity(step.pos) != null) return false;
            // бункер режется сквозь любую породу, но не сквозь коренную и не сквозь чужую обшивку
            if (kit == Kit.BUNKER && !hull(old) && old.getDestroySpeed(level, step.pos) >= 0 && (step.pos.getY() < plan.center.getY() + DOWN || !old.isSolid())) continue;
            if (old.isAir() || old.canBeReplaced() || MarsFeatures.ground(old) || step.pos.getY() < plan.center.getY() && old.isSolid() && !hull(old) || tunnel && hull(old)) continue;
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ стройка

    private static class Job {
        final ServerLevel level;
        final List<Step> steps;
        final BlockPos center;
        final Kit kit;
        int time, next;

        Job(ServerLevel level, Plan plan, Kit kit) {
            this.level = level;
            this.kit = kit;
            center = plan.center;
            steps = new ArrayList<>(plan.steps.values());
            steps.sort(Comparator.comparingInt(Step::delay));
        }

        /** Возвращает true, когда всё построено. */
        boolean run(boolean all) {
            time++;
            int sounds = 0;
            while (next < steps.size() && (all || steps.get(next).delay <= time)) {
                Step step = steps.get(next++);
                BlockState state = step.state;
                if (level.getBlockState(step.pos).equals(state)) continue;
                if (state.getBlock() instanceof PipeBlock) state = Block.updateFromNeighbourShapes(state, level, step.pos);
                boolean pair = state.getBlock() instanceof DoorBlock || state.getBlock() instanceof BedBlock;
                level.setBlock(step.pos, state, pair ? 2 | 16 : 3);
                if (all || state.isAir()) continue;
                if (level.random.nextInt(4) == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, step.pos.getX() + 0.5, step.pos.getY() + 0.5, step.pos.getZ() + 0.5, 2, 0.4, 0.4, 0.4, 0.05);
                if (step.pos.getY() <= center.getY() && level.random.nextInt(3) == 0) level.sendParticles(Mars.DUST.get(), step.pos.getX() + 0.5, step.pos.getY() + 1, step.pos.getZ() + 0.5, 1, 0.3, 0.1, 0.3, 0.02);
                if (sounds++ == 0 && time % 2 == 0) level.playSound(null, step.pos, state.is(Mars.HULL_GLASS.get()) ? SoundEvents.GLASS_PLACE : SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 0.8f, 0.7f + time * 0.006f);
            }
            if (next < steps.size()) return false;
            finish();
            return true;
        }

        private void finish() {
            // опоры под полом там, где грунт ниже
            for (Step step : steps) {
                if (step.pos.getY() != center.getY() - 1) continue;
                for (int d = 1; d < 8; d++) {
                    BlockPos low = step.pos.below(d);
                    if (level.getBlockState(low).isSolid()) break;
                    level.setBlock(low, (kit == Kit.VAULT ? Mars.TUNGSTEN_PLATING : Mars.HULL).get().defaultBlockState(), 2);
                }
            }
            for (Step step : steps) if (level.getBlockEntity(step.pos) instanceof Machine.Entity machine) {
                // стартовый запас, чтобы внутри сразу можно было дышать
                if (machine.kind == Machine.Kind.BATTERY) machine.energy.set(60000);
                if (machine.kind == Machine.Kind.OXYGEN) machine.items.setStackInSlot(0, new ItemStack(Mars.ICE.get(), 16));
                machine.setChanged();
            }
            level.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 1.1f);
        }
    }

    private static final List<Job> JOBS = new ArrayList<>();

    static void tick(ServerLevel level) {
        for (Iterator<Job> it = JOBS.iterator(); it.hasNext(); ) {
            Job job = it.next();
            if (job.level == level && job.run(false)) it.remove();
        }
    }

    /** Перед выходом из мира недостроенное достраивается сразу. */
    static void flush() {
        for (Job job : JOBS) job.run(true);
        JOBS.clear();
        WATCHING.clear();
    }

    /** Складной купол или переход: разворачивается сам. */
    public static class Packed extends Item {
        private final Kit kit;

        public Packed(Kit kit, Properties properties) {
            super(properties);
            this.kit = kit;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            for (int k = 1; k <= 2; k++) lines.add(Component.translatable(getDescriptionId() + ".tip" + k).withStyle(net.minecraft.ChatFormatting.GRAY));
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            Level level = context.getLevel();
            Player player = context.getPlayer();
            if (level.isClientSide || !(player instanceof ServerPlayer server)) return InteractionResult.sidedSuccess(level.isClientSide);
            Direction face = context.getClickedFace();
            Plan plan = null;
            if (kit == Kit.TUNNEL) {
                if (face.getAxis().isHorizontal()) plan = tunnel(level, context.getClickedPos(), face);
            } else if (face == Direction.UP) {
                // туда, куда щёлкнули, встанет наружная дверь
                Direction way = context.getHorizontalDirection();
                BlockPos mid = context.getClickedPos().relative(way, R + 3);
                if (kit == Kit.BUNKER) mid = context.getClickedPos().relative(way, 10).below(DOWN);
                plan = kit == Kit.BUNKER ? bunker(mid, way.getOpposite()) : kit == Kit.VAULT ? vault(mid, way.getOpposite()) : dome(mid, way.getOpposite(), kit == Kit.GREENHOUSE);
            }
            if (plan == null || !fits(level, plan, kit)) {
                player.displayClientMessage(Component.translatable(plan == null && kit == Kit.TUNNEL ? "pocketsun.kit.wall" : "pocketsun.kit.blocked"), true);
                return InteractionResult.FAIL;
            }
            // всех, кто стоит на стройке, отодвигаем к двери
            JOBS.add(new Job((ServerLevel) level, plan, kit));
            context.getItemInHand().consume(1, player);
            level.playSound(null, context.getClickedPos(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.2f, 0.6f);
            if (kit != Kit.BUNKER) MarsEvents.award(server, "dome");
            if (kit == Kit.VAULT) MarsEvents.award(server, "vault");
            return InteractionResult.CONSUME;
        }
    }

    // ------------------------------------------------------------------ шлюзовая дверь

    /** Открывается сама перед игроком и закрывается за ним. Две рядом никогда не открыты вместе, поэтому воздух не уходит. */
    public static class PressureDoor extends DoorBlock {
        public PressureDoor(Properties properties) {
            super(BlockSetType.COPPER, properties);
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (!state.getValue(OPEN) || state.getValue(HALF) == DoubleBlockHalf.UPPER) return;
            Vec3 mid = Vec3.atBottomCenterOf(pos);
            for (Player player : level.players()) if (Math.abs(player.getY() - pos.getY()) < 2.5 && player.position().subtract(mid).horizontalDistance() < 1.85) {
                level.scheduleTick(pos, this, 5);
                return;
            }
            setOpen(null, level, state, pos, false);
            hiss(level, mid);
        }
    }

    private static void hiss(ServerLevel level, Vec3 at) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, 1.7f);
        level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 5, 0.3, 0.1, 0.3, 0.02);
    }

    static void doors(ServerPlayer player) {
        if (player.tickCount % 3 != 0 || player.isSpectator()) return;
        ServerLevel level = player.serverLevel();
        BlockPos at = player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 1, 2))) {
            BlockState state = level.getBlockState(p);
            if (!(state.getBlock() instanceof PressureDoor door) || state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER || state.getValue(DoorBlock.OPEN)) continue;
            Vec3 way = Vec3.atBottomCenterOf(p).subtract(player.position());
            double far = way.horizontalDistance();
            if (far > 1.75 || far > 0.4 && way.normalize().dot(player.getLookAngle().multiply(1, 0, 1).normalize()) < 0.3) continue;
            boolean busy = false;
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-4, 0, -4), p.offset(4, 0, 4))) {
                BlockState other = level.getBlockState(q);
                if (other.getBlock() instanceof PressureDoor && other.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && other.getValue(DoorBlock.OPEN)) busy = true;
            }
            if (busy) continue;
            BlockPos pos = p.immutable();
            door.setOpen(player, level, state, pos, true);
            hiss(level, Vec3.atBottomCenterOf(pos));
            level.scheduleTick(pos, door, 14);
            return;
        }
    }

    // ------------------------------------------------------------------ пульт базы

    public static final int MAP = 65;
    private static final Map<UUID, BlockPos> WATCHING = new HashMap<>();

    public static class Monitor extends HorizontalDirectionalBlock {
        public Monitor(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return com.mojang.serialization.MapCodec.unit(this);
        }

        @Override
        protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        /** Пульт сам вносит базу в общую сеть и сам из неё выбывает. */
        @Override
        protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
            super.onPlace(state, level, pos, old, moved);
            if (level instanceof ServerLevel server) Hub.add(server, pos);
        }

        @Override
        protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
            if (!state.is(next.getBlock()) && level instanceof ServerLevel server) Hub.remove(server, pos);
            super.onRemove(state, level, pos, next, moved);
        }

        @Override
        protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayer server && Hub.label(server, server.serverLevel(), pos, stack)) return net.minecraft.world.ItemInteractionResult.CONSUME;
            return stack.is(net.minecraft.world.item.Items.NAME_TAG) && stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) ? net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide) : net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer server) {
                Hub.add(server.serverLevel(), pos);
                WATCHING.put(server.getUUID(), pos.immutable());
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.5f, 1.6f);
                report(server, pos, true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /** Открытый экран раз в секунду просит свежие данные. */
    static void refresh(ServerPlayer player) {
        BlockPos pos = WATCHING.get(player.getUUID());
        if (pos != null && pos.closerThan(player.blockPosition(), 10) && player.level().getBlockState(pos).is(Mars.MONITOR.get())) report(player, pos, false);
    }

    /** Пульт, экран которого у игрока открыт, или null. */
    static BlockPos watching(ServerPlayer player) {
        BlockPos pos = WATCHING.get(player.getUUID());
        return pos != null && pos.closerThan(player.blockPosition(), 10) && player.level().getBlockState(pos).is(Mars.MONITOR.get()) ? pos : null;
    }

    /** Энергия и техника вокруг пульта: заряд, ёмкость, приход, расход, число станков, остаток воздуха в секундах. */
    static int[] power(ServerLevel level, BlockPos pos) {
        long energy = 0, capacity = 0;
        int make = 0, use = 0, machines = 0, air = 0;
        for (int cx = -2; cx <= 2; cx++) for (int cz = -2; cz <= 2; cz++) {
            if (!level.hasChunk((pos.getX() >> 4) + cx, (pos.getZ() >> 4) + cz)) continue;
            for (BlockEntity entity : level.getChunk((pos.getX() >> 4) + cx, (pos.getZ() >> 4) + cz).getBlockEntities().values()) {
                if (!(entity instanceof Machine.Entity machine)) continue;
                machines++;
                energy += machine.energy.getEnergyStored();
                capacity += machine.kind.capacity;
                if (machine.kind.generator()) make += machine.rate();
                else if (machine.kind != Machine.Kind.BATTERY) use += machine.rate();
                if (machine.kind == Machine.Kind.OXYGEN) air = Math.max(air, machine.airLeft());
            }
        }
        return new int[]{(int) (energy / 100), (int) (capacity / 100), make, use, machines, air};
    }

    static boolean plant(BlockState state) {
        return state.getBlock() instanceof CropBlock || state.getBlock() instanceof SaplingBlock || state.getBlock() instanceof StemBlock || state.getBlock() instanceof MarsPlants.Flower;
    }

    private static void report(ServerPlayer player, BlockPos pos, boolean open) {
        ServerLevel level = player.serverLevel();
        byte[] map = new byte[MAP * MAP];
        int crops = 0, ripe = 0, cells = 0, half = MAP / 2;
        boolean sealed = false;
        // комнаты, соединённые дверями, показываем все: берём каждую поблизости
        for (Oxygen.Room room : Oxygen.near(level, pos, 40)) {
            if (!room.sealed()) continue;
            sealed = true;
            cells += room.cells().size();
            for (long cell : room.cells()) {
                int x = BlockPos.getX(cell) - pos.getX() + half, z = BlockPos.getZ(cell) - pos.getZ() + half;
                if (x < 0 || z < 0 || x >= MAP || z >= MAP) continue;
                if (map[z * MAP + x] == 0) map[z * MAP + x] = 1;
                BlockState state = level.getBlockState(BlockPos.of(cell));
                if (!plant(state)) continue;
                crops++;
                if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) ripe++;
                map[z * MAP + x] = 4;
            }
        }
        long energy = 0, capacity = 0;
        int make = 0, use = 0, machines = 0, air = 0;
        boolean seismo = false;
        for (int cx = -2; cx <= 2; cx++) for (int cz = -2; cz <= 2; cz++) {
            if (!level.hasChunk((pos.getX() >> 4) + cx, (pos.getZ() >> 4) + cz)) continue;
            for (BlockEntity entity : level.getChunk((pos.getX() >> 4) + cx, (pos.getZ() >> 4) + cz).getBlockEntities().values()) {
                BlockPos at = entity.getBlockPos();
                if (entity instanceof Seismograph.Entity) seismo = true;
                if (!(entity instanceof Machine.Entity machine)) continue;
                machines++;
                energy += machine.energy.getEnergyStored();
                capacity += machine.kind.capacity;
                if (machine.kind.generator()) make += machine.rate();
                else if (machine.kind != Machine.Kind.BATTERY) use += machine.rate();
                if (machine.kind == Machine.Kind.OXYGEN) air = Math.max(air, machine.airLeft());
                int x = at.getX() - pos.getX() + half, z = at.getZ() - pos.getZ() + half;
                if (x >= 0 && z >= 0 && x < MAP && z < MAP) map[z * MAP + x] = (byte) (machine.kind.generator() ? 5 : 2);
            }
        }
        for (int x = 0; x < MAP; x++) for (int z = 0; z < MAP; z++) if (map[z * MAP + x] == 0) for (int y = -1; y <= 1; y++) {
            BlockState state = level.getBlockState(pos.offset(x - half, y, z - half));
            if (state.getBlock() instanceof DoorBlock) map[z * MAP + x] = 3;
            else if (hull(state) && y >= 0 && map[z * MAP + x] == 0) map[z * MAP + x] = 6;
        }
        MarsData data = MarsData.get(player.server);
        int storm = level.dimension() != Mars.LEVEL ? -2 : data.storm > 0 ? 0 : Math.max(1, data.nextStorm / 20);
        int quake = !seismo || level.dimension() != Mars.LEVEL ? -1 : data.quake > 0 ? 0 : Math.max(1, data.nextQuake / 20);
        PacketDistributor.sendToPlayer(player, new MarsNetwork.BaseState(open, sealed, new int[]{cells, air, (int) (energy / 100), (int) (capacity / 100), make, use, machines, crops, ripe, storm, quake, Crush.worst(level, pos, 40)}, map));
    }
}
