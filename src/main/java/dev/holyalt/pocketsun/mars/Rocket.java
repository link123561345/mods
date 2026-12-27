package dev.holyalt.pocketsun.mars;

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
    }

    private static Need need(Supplier<? extends net.minecraft.world.level.ItemLike> item, int count) {
        return new Need(null, () -> new ItemStack(item.get()), stack -> stack.is(item.get().asItem()), count);
    }

    /** Корпус, жизнеобеспечение, топливо, навигация. */
    public static final List<List<Need>> STAGES = List.of(
            List.of(need(Mars.TITANIUM_PLATE, 48), need(Mars.FIN, 4), need(Mars.NOSE, 1)),
            List.of(need(Mars.CANISTER, 16), new Need("pocketsun.rocket.rations", () -> new ItemStack(Items.BAKED_POTATO), stack -> stack.is(Mars.RATIONS), 64), need(Mars.HULL_GLASS, 16)),
            List.of(need(Mars.ENGINE, 2), need(Mars.TANK, 2), need(Mars.FUEL_CELL, 16)),
            List.of(need(Mars.NAVIGATION_CORE, 1), need(Mars.STAR_SHARD, 6), need(Mars.COPPER_PLATE, 16)));

    // ракета стоит к востоку от пульта
    private static final int OFFSET = 11;

    /** Забирает из инвентаря всё, что нужно текущему этапу. */
    public static void deliver(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        if (!data.built || data.stage >= STAGES.size() || !player.blockPosition().closerThan(data.crash, 12) || player.level().dimension() != Mars.LEVEL) return;
        List<Need> needs = STAGES.get(data.stage);
        boolean any = false, full = true;
        for (int i = 0; i < needs.size(); i++) {
            Need need = needs.get(i);
            for (int slot = 0; slot < player.getInventory().getContainerSize() && data.given[i] < need.count; slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.isEmpty() || !need.test.test(stack)) continue;
                int take = Math.min(stack.getCount(), need.count - data.given[i]);
                stack.shrink(take);
                data.given[i] += take;
                any = true;
            }
            full &= data.given[i] >= need.count;
        }
        ServerLevel level = player.serverLevel();
        if (any) level.playSound(null, data.crash, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1, 1);
        if (full) {
            data.stage++;
            data.given = new int[3];
            raise(level, data);
            level.playSound(null, data.crash, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 2, 0.8f);
            for (ServerPlayer other : level.players()) {
                MarsEvents.award(other, "hull");
                if (data.stage >= STAGES.size()) MarsEvents.award(other, "ready");
                MarsEvents.title(other, data.stage >= STAGES.size() ? "pocketsun.rocket.ready" : "pocketsun.rocket.stage" + data.stage + ".done", data.stage >= STAGES.size() ? "pocketsun.rocket.ready.sub" : "pocketsun.rocket.stage" + (data.stage + 1));
            }
        }
        data.setDirty();
        MarsNetwork.sendRocket(player, data);
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 2);
    }

    /** Ровная площадка, сломанный корпус, пульт и сундук с запасами. */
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
        raise(level, MarsData.get(level.getServer()));
    }

    /** Достраивает ракету до текущего этапа. */
    private static void raise(ServerLevel level, MarsData data) {
        BlockPos base = data.crash.offset(OFFSET, 0, 0);
        int[] tops = {3, 9, 14, 18, 24};
        int top = tops[Math.min(data.stage, 4)];
        for (int h = 0; h < top; h++) {
            // профиль: сопло, корпус, носовой конус
            if (h == 0) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (level.isEmptyBlock(base.offset(x * 1, 0, z * 1))) set(level, base.offset(x, 0, z), Mars.LAUNCH_PAD.get());
            double r = h < 2 ? 1.6 + h * 0.5 : h < 17 ? 3.2 : 3.2 * Math.sqrt(Math.max(0, 1 - Math.pow((h - 17) / 7.0, 2)));
            for (int x = -4; x <= 4; x++)
                for (int z = -4; z <= 4; z++) {
                    double d = Math.sqrt(x * x + z * z);
                    BlockPos at = base.offset(x, h, z);
                    boolean fin = h < 6 && (x == 0 || z == 0) && d > 3.2 && d <= 4.2 + (h < 4 ? 0.5 : 0);
                    if (fin && data.stage > 0) level.setBlock(at, Mars.SHELL.get().defaultBlockState(), 2);
                    if (d > r + 0.3) continue;
                    BlockState state;
                    if (d > r - 0.9 || h == 2 || h == 9 || h == 14) {
                        state = h < 2 ? Mars.BASALT.get().defaultBlockState() : h >= 17 ? Mars.SHELL.get().defaultBlockState()
                                : (h == 11 || h == 12) && (x == 0 || z == 0) ? Mars.HULL_GLASS.get().defaultBlockState()
                                : h == 7 || h == 15 ? Mars.SHELL.get().defaultBlockState() : h == 4 ? Mars.HAZARD.get().defaultBlockState()
                                : h == 2 || h == 9 || h == 14 ? Mars.HULL.get().defaultBlockState() : (x == 0 || z == 0) && h > 7 ? Mars.PILLAR.get().defaultBlockState() : Mars.PANEL.get().defaultBlockState();
                        if (data.stage == 0 && level.random.nextInt(3) == 0) continue;
                    } else state = h == 13 || h == 8 ? Mars.HULL_LIGHT.get().defaultBlockState() : Blocks.AIR.defaultBlockState();
                    level.setBlock(at, state, 2);
                }
        }
        if (data.stage > 0) {
            level.sendParticles(ParticleTypes.CLOUD, base.getX() + 0.5, base.getY() + 1, base.getZ() + 0.5, 150, 4, 3, 4, 0.05);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, base.getX() + 0.5, base.getY() + top - 2, base.getZ() + 0.5, 120, 3, 3, 3, 0.3);
        }
    }
}
