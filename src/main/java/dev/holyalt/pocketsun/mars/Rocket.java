package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.PocketSun;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Место крушения и ремонт ракеты в четыре этапа. */
public final class Rocket {
    public record Need(String name, Supplier<ItemStack> icon, Predicate<ItemStack> test, int count) {
        /** Сколько штук нужно при нынешней сложности. */
        @Override
        public int count() {
            return Rules.price(count);
        }
    }

    static Need need(Supplier<? extends net.minecraft.world.level.ItemLike> item, int count) {
        return new Need(null, () -> new ItemStack(item.get()), stack -> stack.is(item.get().asItem()), count);
    }

    /** Корпус, жизнеобеспечение, топливо, навигация. */
    public static final List<List<Need>> STAGES = List.of(
            List.of(need(Mars.TITANIUM_PLATE, 40), need(Mars.FIN, 4), need(Mars.NOSE, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 64), need(Mars.HULL_GLASS, 16)),
            List.of(need(Mars.ENGINE, 2), need(Mars.TANK, 2), new Need("pocketsun.rocket.fuel", () -> new ItemStack(Mars.METHANE_CELL.get()), stack -> stack.is(Mars.METHANE_CELL.get()) || stack.is(Mars.FUEL_CELL.get()), 16)),
            List.of(need(Mars.NAVIGATION_CORE, 1), need(Mars.STAR_SHARD, 4), need(Mars.COPPER_PLATE, 16)),
            // второй уровень: те же четыре этапа с деталями из фобосита и кристаллов
            List.of(need(Mars.PHOBOSITE_PLATE, 32), need(Mars.FIN_2, 4), need(Mars.NOSE_2, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 64), need(Mars.FILTER_2, 4)),
            List.of(need(Mars.ENGINE_2, 2), need(Mars.TANK_2, 2), need(Mars.CRYSTAL_ROD, 8)),
            List.of(need(Mars.CORE_2, 1), need(Mars.STAR_SHARD, 4), need(Mars.PHOBOSITE_PLATING, 16)),
            // третий уровень: детали из металлов Венеры
            List.of(need(Mars.REFRACTORY_PLATE, 24), need(Mars.FIN_3, 4), need(Mars.NOSE_3, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 32), need(Mars.FILTER_3, 4)),
            List.of(need(Mars.ENGINE_3, 2), need(Mars.TANK_3, 2), need(Mars.EMBER_ROD, 8)),
            List.of(need(Mars.CORE_3, 1), need(Mars.BISMUTH_BLOCK, 4), need(Mars.REFRACTORY_PLATING, 16)),
            // четвёртый уровень: солнечная сталь и звёздный сплав с Меркурия
            List.of(need(Mars.SOLAR_PLATE, 24), need(Mars.FIN_4, 4), need(Mars.NOSE_4, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 32), need(Mars.FILTER_4, 4)),
            List.of(need(Mars.ENGINE_4, 2), need(Mars.TANK_4, 2), need(Mars.MAGNESIUM_ROD, 8)),
            List.of(need(Mars.CORE_4, 1), need(Mars.STELLAR, 4), need(Mars.SOLAR_PLATING, 16)),
            // пятый уровень: металлы спутников и термоядерные стержни с кристаллами Сатурна
            List.of(need(Mars.GALILEAN_PLATE, 24), need(Mars.FIN_5, 4), need(Mars.NOSE_5, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 32), need(Mars.FILTER_5, 4)),
            List.of(need(Mars.ENGINE_5, 2), need(Mars.TANK_5, 2), need(Mars.FUSION_ROD, 8)),
            List.of(need(Mars.CORE_5, 1), need(Mars.JOVIUM, 4), need(Mars.JOVIAN_PLATING, 16)),
            // шестой уровень: кольцевая сталь, кроний и гелионовые стержни
            List.of(need(Mars.RINGSTEEL_PLATE, 24), need(Mars.FIN_6, 4), need(Mars.NOSE_6, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 32), need(Mars.FILTER_6, 4)),
            List.of(need(Mars.ENGINE_6, 2), need(Mars.TANK_6, 2), need(Mars.HELION_ROD, 8)),
            List.of(need(Mars.CORE_6, 1), need(Mars.KRONIUM, 4), need(Mars.KRONIAN_PLATING, 16)),
            // седьмой уровень: небесная сталь, каэлий и сверхионные стержни
            List.of(need(Mars.SKYSTEEL_PLATE, 24), need(Mars.FIN_7, 4), need(Mars.NOSE_7, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 32), need(Mars.FILTER_7, 4)),
            List.of(need(Mars.ENGINE_7, 2), need(Mars.TANK_7, 2), need(Mars.SUPERIONIC_ROD, 8)),
            List.of(need(Mars.CORE_7, 1), need(Mars.CAELIUM, 4), need(Mars.SKYSTEEL_PLATING, 16)),
            // восьмой уровень: глубинный сплав, нептуний и стержни на антиматерии
            List.of(need(Mars.ABYSSAL_PLATE, 24), need(Mars.FIN_8, 4), need(Mars.NOSE_8, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 32), need(Mars.FILTER_8, 4)),
            List.of(need(Mars.ENGINE_8, 2), need(Mars.TANK_8, 2), need(Mars.ANTIMATTER_ROD, 6)),
            List.of(need(Mars.CORE_8, 1), need(Mars.NEPTUNIUM, 4), need(Mars.ABYSSAL_PLATING, 16)),
            // девятый, последний: рассветная сталь и по реликвии с каждого карлика
            List.of(need(Mars.DAWN_PLATE, 24), need(Mars.FIN_9, 4), need(Mars.NOSE_9, 1)),
            List.of(need(Mars.CANISTER, 16), need(Mars.FILTER_9, 4), need(Mars.RELICS.get(0), 1)),
            List.of(need(Mars.ENGINE_9, 2), need(Mars.RELICS.get(2), 1), need(Mars.ANTIMATTER_ROD, 8)),
            List.of(need(Mars.CORE_9, 1), need(Mars.RELICS.get(1), 1), need(Mars.RELICS.get(4), 1)));
    /** Сколько этапов занимает ракета первого уровня. */
    public static final int FIRST = 4;
    /** С какого этапа ракета второго и третьего уровня готова. */
    public static final int SECOND = 8, THIRD = 12, FOURTH = 16, FIFTH = 20, SIXTH = 24, SEVENTH = 28, EIGHTH = 32, NINTH = 36;

    /** Уровень готовой ракеты: недоделанное улучшение летать не мешает. */
    public static int tier(int stage) {
        return stage >= NINTH ? 9 : stage >= EIGHTH ? 8 : stage >= SEVENTH ? 7 : stage >= SIXTH ? 6 : stage >= FIFTH ? 5 : stage >= FOURTH ? 4 : stage >= THIRD ? 3 : stage >= SECOND ? 2 : 1;
    }

    /** Первый этап того уровня, который сейчас собирают (или последнего готового). */
    public static int first(int stage) {
        return Math.min(stage / FIRST, STAGES.size() / FIRST - 1) * FIRST;
    }

    // ракета стоит к востоку от пульта
    private static final int OFFSET = 11;

    /** Забирает из инвентаря всё, что нужно текущему этапу. */
    static void deliver(ServerPlayer player, BlockPos table) {
        MarsData data = MarsData.get(player.server);
        if (!data.touched || data.raising > 0 || data.stage >= STAGES.size()) return;
        List<Need> needs = STAGES.get(data.stage);
        boolean any = false, full = true;
        for (int i = 0; i < needs.size(); i++) {
            Need need = needs.get(i);
            int left = Math.max(0, need.count() - data.given[i]), taken = player.isCreative() ? left : take(player, need, left);
            data.given[i] += taken;
            any |= taken > 0;
            full &= data.given[i] >= need.count();
        }
        ServerLevel level = player.serverLevel();
        if (any) level.playSound(null, table, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1, 1);
        if (full) {
            data.stage++;
            data.given = new int[3];
            if (PocketSun.SCENES.get()) {
                // детали прилетают по воздуху, блоки встанут на место в конце сцены
                data.raising = BUILD;
                MarsNetwork.cut(level, 1, Flight.base(data), data.stage, 96);
            } else complete(level, data);
        }
        data.setDirty();
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 2);
    }

    /** Ровная площадка, упавший грузовой отсек, пульт и сундук с запасами. */
    public static void crash(ServerLevel level, BlockPos pos) {
        RandomSource random = level.random;
        int y = pos.getY();
        for (int x = -9; x <= OFFSET + 7; x++)
            for (int z = -9; z <= 9; z++) {
                boolean pad = (x - OFFSET) * (x - OFFSET) + z * z <= 38;
                if (!pad && x * x + z * z > 80) continue;
                for (int h = 0; h < 26; h++) if (!level.isEmptyBlock(pos.offset(x, h, z))) set(level, pos.offset(x, h, z), Blocks.AIR);
                for (int h = -1; h > -14; h--) {
                    BlockPos at = pos.offset(x, h, z);
                    if (h < -3 && level.getBlockState(at).isSolid()) break;
                    set(level, at, h == -1 && pad ? ((x - OFFSET) * (x - OFFSET) + z * z > 26 ? Mars.HAZARD.get() : Mars.HULL.get()) : h == -1 && random.nextInt(7) == 0 ? Mars.CRUST.get() : Mars.REGOLITH.get());
                }
            }
        // лежащий на боку отсек с пробоинами
        for (int z = -7; z <= -1; z++)
            for (int x = -3; x <= 3; x++)
                for (int h = 0; h <= 5; h++) {
                    double d = Math.sqrt(x * x + (h - 2.2) * (h - 2.2));
                    BlockPos at = pos.offset(x - 3, h, z);
                    if (d > 3.3) continue;
                    if (d > 2.4 || z == -7) {
                        if (h == 0 || random.nextInt(5) > 0) set(level, at, h == 0 ? Mars.HULL.get() : z == -4 && random.nextBoolean() ? Mars.HULL_GLASS.get() : Mars.HULL.get());
                    }
                }
        set(level, pos.offset(-3, 4, -4), Mars.HULL_LIGHT.get());
        for (int i = 0; i < 16; i++) {
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.offset(random.nextInt(17) - 8, 0, random.nextInt(8) + 1));
            if (at.getY() - y < 2 && at.getX() - pos.getX() < 4 && !at.closerThan(pos, 2.5)) set(level, at, i < 7 ? Mars.HULL_SLAB.get() : i < 10 ? Mars.CRUST.get() : Blocks.FIRE);
        }
        level.setBlock(pos, Mars.CONSOLE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.SOUTH), 3);
        BlockPos chest = pos.offset(-3, 1, -5);
        set(level, chest, Blocks.CHEST);
        RandomizableContainer.setBlockEntityLootTable(level, random, chest, ResourceKey.create(Registries.LOOT_TABLE, Mars.id("chests/crash_site")));
        // стартовая площадка 3 на 3 и осветительные мачты по углам
        BlockPos pad = pos.offset(OFFSET, 0, 0);
        for (int x : new int[]{-5, 5}) for (int z : new int[]{-4, 4}) {
            for (int h = 0; h < 3; h++) level.setBlock(pad.offset(x, h, z), Mars.GLOW_PILLAR.get().defaultBlockState(), 2);
            set(level, pad.offset(x, 3, z), Mars.HULL_SLAB.get());
        }
        // неподалёку - первый замолчавший марсоход, чтобы было что искать
        for (int i = 0; i < 12; i++) {
            double angle = random.nextDouble() * Math.PI * 2, far = 38 + random.nextInt(22);
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.offset((int) (Math.cos(angle) * far), 0, (int) (Math.sin(angle) * far)));
            if (Math.abs(at.getY() - y) < 14 && MarsFeatures.ground(level.getBlockState(at.below())) && MarsFeatures.leave(level, random, at, Rover.Kind.TWIN)) break;
        }
    }

    /** Центр основания ракеты. */
    public static BlockPos base(BlockPos crash) {
        return crash.offset(OFFSET, 0, 0);
    }

    public static final int HEIGHT = 24;

    /**
     * Блок ракеты в точке относительно основания; null - вне корпуса. stage от 0 до 4, landed - стоит на земле:
     * тогда открыт люк, выдвинут трап и видны повреждения.
     */
    public static BlockState part(int stage, int x, int h, int z, boolean landed) {
        if (stage > 8 && x > -99) return third(stage, x, h, z, landed);
        BlockState air = Blocks.AIR.defaultBlockState();
        if (landed && z == 0 && h < 3 && x == h - 6) return Mars.HULL_STAIRS.get().defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.EAST);
        if (landed && z == 0 && (x == -4 && h < 2 || x == -5 && h == 0)) return Mars.HULL.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        double r = h < 2 ? 1.6 + h * 0.5 : h < 17 ? 3.2 : 3.2 * Math.sqrt(Math.max(0, 1 - Math.pow((h - 17) / 7.0, 2)));
        // второй уровень: стабилизаторы выше и из фобосита, на концах кристаллы
        if (stage > 6 && h < 8 && (x > 0 && z == 0 || x == 0) && d > 3.5 && d <= 4.2 + (h < 5 ? 0.5 : 0)) return (h == 7 || h == 4 && d > 4.2 ? Mars.CRYSTAL_BLOCK : Mars.PHOBOSITE_BLOCK).get().defaultBlockState();
        if (h < 6 && (x > 0 && z == 0 || x == 0) && d > 3.5 && d <= 4.2 + (h < 4 ? 0.5 : 0)) return stage > 0 || !landed ? Mars.SHELL.get().defaultBlockState() : h < 3 ? Mars.CRUST.get().defaultBlockState() : null;
        if (d > r + 0.3) return null;
        boolean deck = h == 2 || h == 9 || h == 14;
        if (d <= r - 0.9 && !deck) return (h == 8 || h == 13) && x == 0 && z == 0 ? Mars.HULL_LIGHT.get().defaultBlockState() : air;
        int roll = Math.floorMod((x * 73428767 ^ h * 9122831 ^ z * 4384243) * 1274126177 >>> 9, 100);
        if (h < 2) return (landed && stage < 3 && roll < 55 ? Mars.CRUST : Mars.BASALT).get().defaultBlockState();
        if (z == 0 && x < -2 && (h == 3 || h == 4)) return landed ? air : Mars.HAZARD.get().defaultBlockState();
        // обгоревшие и сорванные листы обшивки
        if (landed && stage == 0 && !deck && h > 4 && roll < 26) return roll < 15 ? air : Mars.CRUST.get().defaultBlockState();
        if (h >= 17) return (stage < 8 ? Mars.SHELL : h == 17 || h > 21 ? Mars.CRYSTAL_BLOCK : Mars.PHOBOSITE_PLATING).get().defaultBlockState();
        if ((h == 11 || h == 12) && (x == 0 || z == 0)) return landed && stage < 2 ? air : Mars.HULL_GLASS.get().defaultBlockState();
        if (stage > 5 && (h == 10 || h == 13) && (x == 0 || z == 0)) return Mars.CRYSTAL_BLOCK.get().defaultBlockState();
        if (deck) return Mars.HULL.get().defaultBlockState();
        if (h == 7 || h == 15) return (stage > 4 ? Mars.PHOBOSITE_BLOCK : Mars.SHELL).get().defaultBlockState();
        if (h == 5) return Mars.HAZARD.get().defaultBlockState();
        return (stage > 4 ? Mars.PHOBOSITE_PLATING : Mars.PLATING).get().defaultBlockState();
    }

    /** Ставит ракету в состоянии текущего этапа. */
    static void raise(ServerLevel level, MarsData data, boolean fresh) {
        raise(level, Flight.base(data), data.stage, fresh);
        Flight.fit(level, Flight.base(data), data.stage);
    }

    /** fresh - площадка пуста, внутри ничего нет. Иначе то, что игроки поставили внутрь, остаётся на месте. */
    static void raise(ServerLevel level, BlockPos base, int stage, boolean fresh) {
        for (int h = 0; h < HEIGHT; h++)
            for (int x = -6; x <= 5; x++)
                for (int z = -5; z <= 5; z++) {
                    BlockState state = part(stage, x, h, z, true);
                    if (state == null) continue;
                    BlockPos at = base.offset(x, h, z);
                    if (!fresh && state.isAir() && !level.getBlockState(at).equals(part(stage - 1, x, h, z, true))) continue;
                    if (!fresh && level.getBlockState(at).is(Blocks.LADDER)) continue;
                    level.setBlock(at, state, 2);
                }
        if (!fresh) {
            level.sendParticles(ParticleTypes.CLOUD, base.getX() + 0.5, base.getY() + 1, base.getZ() + 0.5, 150, 4, 3, 4, 0.05);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, base.getX() + 0.5, base.getY() + 12, base.getZ() + 0.5, 160, 3, 7, 3, 0.3);
        }
    }

    /** Третий уровень: на том же корпусе тёмный сплав, раскалённые кристаллы, четыре ускорителя по углам и высокие стабилизаторы. */
    private static BlockState third(int stage, int x, int h, int z, boolean landed) {
        if (stage > THIRD) return fourth(stage, x, h, z, landed);
        BlockState was = part(SECOND, x, h, z, landed), ember = Mars.EMBER_BLOCK.get().defaultBlockState(), block = Mars.REFRACTORY_BLOCK.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        if (stage > 10 && Math.abs(x) == 3 && Math.abs(z) == 3 && h < 12) return h == 0 ? Mars.BASALT.get().defaultBlockState() : h == 1 || h == 11 ? ember : h % 5 == 0 ? Mars.HEAT_TILES.get().defaultBlockState() : Mars.TUNGSTEN_BLOCK.get().defaultBlockState();
        if (h < 11 && (x > 0 && z == 0 || x == 0) && d > 3.5 && d <= 4.2 + (h < 7 ? 0.8 : 0)) return h == 10 || h == 6 && d > 4.2 ? ember : block;
        if (was == null || was.isAir()) return was;
        if (was.is(Mars.BASALT.get())) return stage > 10 ? Mars.HEAT_TILES.get().defaultBlockState() : was;
        if (h >= 17) return h == 17 || h > 21 ? stage > 11 ? ember : was : (stage > 11 ? Mars.BISMUTH_PANEL : Mars.REFRACTORY_PLATING).get().defaultBlockState();
        if (was.is(Mars.CRYSTAL_BLOCK.get())) return stage > 9 ? ember : was;
        if (was.is(Mars.PHOBOSITE_BLOCK.get())) return block;
        return was.is(Mars.PHOBOSITE_PLATING.get()) ? Mars.REFRACTORY_PLATING.get().defaultBlockState() : was;
    }

    /** Четвёртый уровень: светлая солнечная сталь, золотые пояса, ускорители во всю высоту и кольцо стёкол под носом. */
    private static BlockState fourth(int stage, int x, int h, int z, boolean landed) {
        if (stage > FOURTH) return fifth(stage, x, h, z, landed);
        BlockState was = part(THIRD, x, h, z, landed), plate = Mars.SOLAR_PLATING.get().defaultBlockState(), star = Mars.STELLAR_BLOCK.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        if (stage > 14 && Math.abs(x) == 3 && Math.abs(z) == 3 && h < 15) return h == 0 ? Mars.HEAT_TILES.get().defaultBlockState() : h == 1 || h == 14 || h == 8 ? star : plate;
        if (stage > 14 && h < 5 && h > 0 && Math.abs(x) == 4 && Math.abs(z) == 4) return h == 4 ? star : Mars.SOLAR_BLOCK.get().defaultBlockState();
        if (was == null || was.isAir()) return was;
        if (h < 11 && d > 3.5) return h == 10 || h == 6 && d > 4.2 ? star : Mars.SOLAR_BLOCK.get().defaultBlockState();
        if (h >= 17) return stage < 16 ? was : h == 18 ? Mars.DIAMOND_GLASS.get().defaultBlockState() : h == 17 || h > 21 ? star : plate;
        if (was.is(Mars.EMBER_BLOCK.get())) return stage > 13 ? star : was;
        if (was.is(Mars.HULL_GLASS.get())) return stage > 13 ? Mars.DIAMOND_GLASS.get().defaultBlockState() : was;
        if (was.is(Mars.REFRACTORY_BLOCK.get())) return Mars.SOLAR_BLOCK.get().defaultBlockState();
        return was.is(Mars.REFRACTORY_PLATING.get()) ? h % 4 == 0 ? Mars.SOLAR_PANEL_BLOCK.get().defaultBlockState() : plate : was;
    }

    /** Пятый уровень: тёмно-синий йовиевый корпус, бирюзовые жилы, кольцевой магнит у двигателей и острые кили. */
    private static BlockState fifth(int stage, int x, int h, int z, boolean landed) {
        if (stage > EIGHTH) return ninth(stage, x, h, z, landed);
        if (stage > SEVENTH) return eighth(stage, x, h, z, landed);
        if (stage > SIXTH) return seventh(stage, x, h, z, landed);
        if (stage > FIFTH) return sixth(stage, x, h, z, landed);
        BlockState was = part(FOURTH, x, h, z, landed), plate = Mars.JOVIAN_PLATING.get().defaultBlockState(), panel = Mars.JOVIAN_PANEL.get().defaultBlockState(), glow = Mars.JOVIUM_BLOCK.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        // кольцо магнита стоит на киле между ускорителями
        if (stage > 18 && (h == 5 || h == 6) && d > 4.2 && d <= 5.2 && !(x < 0 && Math.abs(z) < 3)) return h == 5 ? glow : panel;
        if (was == null || was.isAir()) return was;
        if (was.is(Mars.STELLAR_BLOCK.get())) return glow;
        if (was.is(Mars.SOLAR_BLOCK.get())) return Mars.GALILEAN_BLOCK.get().defaultBlockState();
        if (was.is(Mars.SOLAR_PANEL_BLOCK.get())) return panel;
        if (h >= 17) return stage < FIFTH || was.is(Mars.DIAMOND_GLASS.get()) ? was : h == 20 ? panel : plate;
        if (was.is(Mars.SOLAR_PLATING.get())) return Math.abs(x) == 3 && Math.abs(z) == 3 ? stage > 18 ? plate : was : (x == 0 || z == 0) && h % 3 == 0 && stage > 17 ? panel : plate;
        return was;
    }

    /** Восьмой уровень: чёрно-синий глубинный сплав, по углам ловушки с антиматерией, на носу корона из нептуния. */
    private static BlockState eighth(int stage, int x, int h, int z, boolean landed) {
        BlockState was = part(SEVENTH, x, h, z, landed), plate = Mars.ABYSSAL_PLATING.get().defaultBlockState(), panel = Mars.ABYSSAL_PANEL.get().defaultBlockState(), core = Mars.NEPTUNIUM_BLOCK.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        // ловушки: стеклянные колонны, внутри которых светится нептуний
        if (stage > 30 && Math.abs(x) == 4 && Math.abs(z) == 4 && h < 13) return h == 0 || h == 12 ? plate : h == 1 || h == 6 || h == 11 ? core : Mars.DIAMOND_GLASS.get().defaultBlockState();
        if (stage > 31 && h > 17 && h < 21 && d > 3.0 && d <= 4.4 && Math.min(Math.abs(x), Math.abs(z)) == 0) return h == 20 ? core : plate;
        if (was == null || was.isAir()) return was;
        if (was.is(Mars.CAELIUM_BLOCK.get())) return core;
        if (was.is(Mars.SKYSTEEL_PANEL.get()) || was.is(Mars.RING_CERAMIC_BLOCK.get())) return panel;
        // пояса седьмой ракеты остаются бирюзовыми
        if (was.is(Mars.KRONIAN_PLATING.get())) return h >= 17 && stage < EIGHTH ? was : h == 11 ? Mars.SKYSTEEL_PLATING.get().defaultBlockState() : plate;
        if (was.is(Mars.SKYSTEEL_PLATING.get())) return h >= 17 && stage < EIGHTH ? was : (h == 4 || h == 8 || h == 16) && stage > 29 ? panel : plate;
        return was;
    }

    /** Девятый уровень: белая рассветная сталь, розовые жилы и нимб вокруг носа. Дальше улучшать некуда. */
    private static BlockState ninth(int stage, int x, int h, int z, boolean landed) {
        BlockState was = part(EIGHTH, x, h, z, landed), plate = Mars.DAWN_PLATING.get().defaultBlockState(), panel = Mars.DAWN_PANEL.get().defaultBlockState(), core = Mars.DAWN_BLOCK.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        // нимб: кольцо шире корпуса на четырёх спицах
        if (stage > 35 && h == 19 && d > 4.0 && d <= 5.4 && x > -6) return d > 4.6 ? core : Math.min(Math.abs(x), Math.abs(z)) < 1 || Math.abs(x) == Math.abs(z) ? plate : was;
        if (stage > 34 && h < 14 && Math.abs(x) == 4 && Math.abs(z) == 4) return h == 13 ? core : h == 0 ? plate : h % 4 == 2 ? core : plate;
        if (was == null || was.isAir()) return was;
        if (was.is(Mars.NEPTUNIUM_BLOCK.get())) return core;
        if (was.is(Mars.ABYSSAL_PANEL.get())) return panel;
        if (was.is(Mars.SKYSTEEL_PLATING.get())) return panel;
        if (was.is(Mars.ABYSSAL_PLATING.get())) return h >= 17 && stage < NINTH || h == 9 && stage < 35 ? was : plate;
        return was;
    }

    /** Седьмой уровень: тёмная небесная сталь с бирюзовыми швами и три кольца сверхпроводника вокруг двигателей. */
    private static BlockState seventh(int stage, int x, int h, int z, boolean landed) {
        BlockState was = part(SIXTH, x, h, z, landed), plate = Mars.SKYSTEEL_PLATING.get().defaultBlockState(), panel = Mars.SKYSTEEL_PANEL.get().defaultBlockState(), core = Mars.CAELIUM_BLOCK.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        boolean ring = h == 5 || h == 9 || h == 13;
        if (stage > 27 && ring && d > 3.6 && d <= 4.9 && !(x < 0 && Math.abs(z) < 2)) return d > 4.3 && Math.min(Math.abs(x), Math.abs(z)) < 1 ? core : plate;
        if (was == null || was.isAir()) return was;
        if (was.is(Mars.KRONIUM_BLOCK.get())) return core;
        if (was.is(Mars.RING_CERAMIC_BLOCK.get())) return h % 4 == 2 && stage > 26 ? was : plate;
        if (was.is(Mars.KRONIAN_PANEL.get())) return h == 7 || h == 15 ? panel : plate;
        // светлые пояса кольцевой стали не дают корпусу слиться в одно пятно
        if (was.is(Mars.KRONIAN_PLATING.get())) return h >= 17 && stage < SEVENTH || h == 3 || h == 11 || h == 12 ? was : plate;
        return was;
    }

    /** Шестой уровень: светлая кольцевая сталь, золотые жилы крония и пояс кристаллов под носом, как у самой планеты. */
    private static BlockState sixth(int stage, int x, int h, int z, boolean landed) {
        BlockState was = part(FIFTH, x, h, z, landed), plate = Mars.KRONIAN_PLATING.get().defaultBlockState(), panel = Mars.KRONIAN_PANEL.get().defaultBlockState(), gold = Mars.KRONIUM_BLOCK.get().defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        // кольцо вокруг корпуса
        if (stage > 23 && h == 13 && d > 3.6 && d <= 4.9 && !(x < 0 && Math.abs(z) < 2)) return d > 4.3 ? gold : Mars.RING_CERAMIC_BLOCK.get().defaultBlockState();
        if (was == null || was.isAir()) return was;
        if (was.is(Mars.JOVIUM_BLOCK.get())) return gold;
        if (was.is(Mars.GALILEAN_BLOCK.get())) return stage > 22 ? Mars.RING_CERAMIC_BLOCK.get().defaultBlockState() : was;
        if (was.is(Mars.JOVIAN_PANEL.get())) return panel;
        if (was.is(Mars.JOVIAN_PLATING.get())) return h >= 17 && stage < SIXTH ? was : plate;
        return was;
    }

    /** Длина сцены сборки до последней детали. */
    public static final int BUILD = 86;

    static void complete(ServerLevel level, MarsData data) {
        data.raising = 0;
        raise(level, data, false);
        boolean ready = data.stage % FIRST == 0;
        if (ready) data.air = data.food = data.fuel = 1000;
        level.playSound(null, Flight.base(data), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 2, 0.8f);
        for (ServerPlayer other : level.players()) {
            MarsEvents.award(other, "hull");
            if (data.stage == FIRST) MarsEvents.award(other, "ready");
            if (data.stage >= SECOND && data.stage % FIRST == 0) {
                // вся ракета улучшена: финал главы
                MarsEvents.award(other, "rocket" + tier(data.stage));
                other.addTag("pocketsun_beyond");
                if (data.stage > SECOND) other.addTag("pocketsun_beyond" + tier(data.stage));
                // стол закрываем сами: рассказ о Венере и Меркурии начинается сразу
                if (other.containerMenu != other.inventoryMenu) other.closeContainer();
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(other, new MarsNetwork.Cut(9, Flight.base(data), tier(data.stage), ""));
            } else MarsEvents.title(other, ready ? "pocketsun.rocket.ready" : "pocketsun.rocket.stage" + data.stage + ".done", ready ? "pocketsun.rocket.ready.sub" : "pocketsun.rocket.stage" + (data.stage + 1));
        }
        data.setDirty();
    }

    /** Касание: ракета становится настоящими блоками. */
    static void touch(ServerLevel level, MarsData data) {
        data.touchdown = 0;
        data.touched = true;
        data.setDirty();
        raise(level, data, true);
        BlockPos base = base(data.crash);
        level.playSound(null, base, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 3, 0.5f);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, base.getX() + 0.5, base.getY() + 0.5, base.getZ() + 0.5, 120, 4, 0.4, 4, 0.03);
    }

    static int count(ServerPlayer player, Need need) {
        int n = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) if (need.test().test(player.getInventory().getItem(slot))) n += player.getInventory().getItem(slot).getCount();
        return n;
    }

    /** Забирает из инвентаря до limit предметов и возвращает, сколько взято. */
    static int take(ServerPlayer player, Need need, int limit) {
        int taken = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && taken < limit; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty() || !need.test().test(stack)) continue;
            int n = Math.min(stack.getCount(), limit - taken);
            stack.shrink(n);
            taken += n;
        }
        return taken;
    }
}
