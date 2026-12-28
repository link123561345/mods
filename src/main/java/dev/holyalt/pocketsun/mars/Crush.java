package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.PocketSun;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Давление Венеры ломает базы: обычные стены копят усталость, покрываются трещинами и лопаются. Вольфрам держит всегда. */
@EventBusSubscriber(modid = "pocketsun")
public final class Crush {
    private static final int STEP = 40;
    /** Усталость стен: от 0 до 1. После перезапуска мира всё начинается сначала, поэтому время на ремонт есть всегда. */
    private static final Map<BlockPos, Float> STRESS = new HashMap<>();
    private static final Map<UUID, Long> WARNED = new HashMap<>();
    private static long creak;

    static void clear() {
        STRESS.clear();
        WARNED.clear();
        creak = 0;
    }

    /** Сколько тиков блок держится под обычным давлением; 0 - держит всегда. */
    private static int life(BlockState state) {
        if (state.isAir() || state.is(Mars.PROOF) || state.is(Mars.GROUND) || state.getBlock() instanceof Machine || state.getBlock().defaultDestroyTime() < 0) return 0;
        float hard = state.getBlock().getExplosionResistance();
        if (hard >= 100) return 0;
        double time = 2400 + 900 * Math.min(hard, 12);
        if (state.getBlock() instanceof TransparentBlock) time *= 0.62;
        if (state.is(Mars.TOUGH)) time *= 3;
        return (int) time;
    }

    /** Снаружи у стены пустота, а не скала: только тогда на неё давит воздух. */
    private static boolean bare(ServerLevel level, BlockPos pos, Oxygen.Room room) {
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            if (!room.cells().contains(next.asLong()) && level.isLoaded(next) && !Oxygen.sealed(level, next) && !level.getBlockState(next).isCollisionShapeFullBlock(level, next)) return true;
        }
        return false;
    }

    /** Самая уставшая стена рядом, в процентах, или -1, если давить не на что. */
    static int worst(ServerLevel level, BlockPos near, int reach) {
        if (!Venus.here(level) || !PocketSun.PRESSURE.get()) return -1;
        float max = 0;
        for (var entry : STRESS.entrySet()) if (entry.getKey().closerThan(near, reach)) max = Math.max(max, entry.getValue());
        return Math.round(max * 100);
    }

    static void tick(ServerLevel level) {
        long time = level.getGameTime();
        if (time % STEP != 0) return;
        if (!PocketSun.PRESSURE.get()) {
            STRESS.keySet().forEach(pos -> crack(level, pos, -1));
            STRESS.clear();
            return;
        }
        Set<BlockPos> live = new HashSet<>();
        BlockPos worst = null;
        float max = 0;
        MarsData data = MarsData.get(level.getServer());
        int weather = data.venusWeather;
        // корпус ракеты рассчитан на любой воздух
        BlockPos ship = data.place == Flight.VENUS ? Flight.base(data) : null;
        for (Oxygen.Room room : java.util.List.copyOf(Oxygen.all(level))) {
            if (!room.sealed() || room.until() < time) continue;
            for (long cell : room.walls()) {
                BlockPos pos = BlockPos.of(cell);
                if (live.contains(pos) || !level.isLoaded(pos) || ship != null && Math.abs(pos.getX() - ship.getX()) < 7 && Math.abs(pos.getZ() - ship.getZ()) < 7 && pos.getY() > ship.getY() - 3 && pos.getY() < ship.getY() + 28) continue;
                int life = life(level.getBlockState(pos));
                if (life == 0 || !bare(level, pos, room)) continue;
                live.add(pos);
                // у каждого блока свой запас, поэтому стена трещит в одном месте, а не вся сразу
                float luck = 0.7f + 0.9f * ((pos.hashCode() * 0x9E3779B9 >>> 12 & 255) / 255f);
                float add = STEP / (life * luck) * Venus.pressure(pos.getY()) / 920f * (weather == Venus.GALE || weather == Venus.ERUPTION ? 1.5f : 1);
                float now = STRESS.merge(pos, add, Float::sum);
                if (now > max) {
                    max = now;
                    worst = pos;
                }
            }
        }
        for (Iterator<Map.Entry<BlockPos, Float>> it = STRESS.entrySet().iterator(); it.hasNext(); ) {
            var entry = it.next();
            BlockPos pos = entry.getKey();
            if (!level.isLoaded(pos)) continue;
            if (!live.contains(pos)) {
                // комната открыта или стену укрепили: напряжение уходит
                entry.setValue(life(level.getBlockState(pos)) == 0 ? 0f : entry.getValue() * 0.97f);
                if (entry.getValue() < 0.02f) {
                    crack(level, pos, -1);
                    it.remove();
                    continue;
                }
            }
            crack(level, pos, entry.getValue() < 0.3f ? -1 : Math.min(9, (int) ((entry.getValue() - 0.3f) / 0.7f * 10)));
        }
        if (worst == null || max < 0.42f) return;
        warn(level, worst, max);
        if (max >= 1) burst(level, worst);
    }

    /** Трещины рисует сама игра, как при добыче блока. */
    private static void crack(ServerLevel level, BlockPos pos, int stage) {
        level.destroyBlockProgress(-1000 - (pos.hashCode() & 0x3FFFFFFF), pos, stage);
    }

    private static void warn(ServerLevel level, BlockPos pos, float max) {
        long time = level.getGameTime();
        if (time >= creak) {
            level.playSound(null, pos, Venus.sound("hull_creak"), SoundSource.BLOCKS, 1 + max, 1.15f - 0.35f * max);
            BlockState state = level.getBlockState(pos);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.5, 0.5, 0.5, 0);
            creak = time + (max > 0.85f ? 50 : max > 0.65f ? 110 : 220);
        }
        for (ServerPlayer player : level.players()) {
            if (!player.blockPosition().closerThan(pos, 32) || WARNED.getOrDefault(player.getUUID(), 0L) > time) continue;
            boolean soon = max > 0.82f;
            player.displayClientMessage(Component.translatable(soon ? "pocketsun.pressure.soon" : "pocketsun.pressure.creak", pos.getX(), pos.getY(), pos.getZ()), true);
            WARNED.put(player.getUUID(), time + (soon ? 160 : 700));
        }
    }

    /** Стена лопается внутрь: воздух снаружи в девяносто раз плотнее. */
    private static void burst(ServerLevel level, BlockPos pos) {
        STRESS.remove(pos);
        crack(level, pos, -1);
        BlockState state = level.getBlockState(pos);
        level.levelEvent(2001, pos, Block.getId(state));
        level.removeBlock(pos, false);
        Vec3 at = Vec3.atCenterOf(pos);
        level.playSound(null, pos, Venus.sound("implosion"), SoundSource.BLOCKS, 3, 0.95f + level.random.nextFloat() * 0.1f);
        level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 60, 0.4, 0.4, 0.4, 0.35);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 14, 0.8, 0.8, 0.8, 0.04);
        for (ServerPlayer player : level.players()) {
            double far = player.position().distanceTo(at);
            if (far > 40) continue;
            PacketDistributor.sendToPlayer(player, new MarsNetwork.Shake(pos, 1, 30));
            player.displayClientMessage(Component.translatable("pocketsun.pressure.burst", pos.getX(), pos.getY(), pos.getZ()), true);
            WARNED.put(player.getUUID(), level.getGameTime() + 200);
            MarsEvents.award(player, "crushed");
            if (far > 7 || player.isCreative() || player.isSpectator()) continue;
            Vec3 push = player.position().subtract(at).normalize().scale(1.1 - far * 0.1);
            player.setDeltaMovement(player.getDeltaMovement().add(push.x, 0.25, push.z));
            player.hurtMarked = true;
            if (far < 3.5) player.hurt(MarsDamage.of(level, MarsDamage.CRUSH, null), 6);
        }
    }

    // ------------------------------------------------------------------ укрепление

    /** Вольфрамовый двойник блока или null. */
    static BlockState strong(BlockState state) {
        if (state.is(Mars.HULL.get())) return Mars.TUNGSTEN_PLATING.get().defaultBlockState();
        if (state.is(Mars.HULL_TILES.get())) return Mars.HEAT_TILES.get().defaultBlockState();
        if (state.is(Mars.HULL_GLASS.get()) || state.is(Blocks.GLASS)) return Mars.TUNGSTEN_GLASS.get().defaultBlockState();
        if (state.is(Mars.HULL_LIGHT.get())) return Mars.TUNGSTEN_LIGHT.get().defaultBlockState();
        ResourceLocation name = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!name.getNamespace().equals("pocketsun") || !name.getPath().startsWith("hull_") || !(name.getPath().endsWith("_stairs") || name.getPath().endsWith("_slab") || name.getPath().endsWith("_wall"))) return null;
        Block twin = BuiltInRegistries.BLOCK.get(Mars.id("tungsten_plating" + name.getPath().substring(name.getPath().lastIndexOf('_'))));
        return twin == Blocks.AIR ? null : twin.withPropertiesOf(state);
    }

    /** Щелчок вольфрамовой пластиной превращает обшивку в вольфрамовую прямо на месте. */
    @SubscribeEvent
    public static void reinforce(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (!held.is(Mars.TUNGSTEN_PLATE.get())) return;
        BlockState state = event.getLevel().getBlockState(event.getPos()), next = strong(state);
        if (next == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getEntity().mayUseItemAt(event.getPos(), event.getFace() == null ? Direction.UP : event.getFace(), held)) return;
        // одной пластины хватает на четыре одинаковых блока рядом
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>(java.util.List.of(event.getPos().immutable()));
        for (int left = 4; left > 0 && !queue.isEmpty(); left--) {
            BlockPos at = queue.poll();
            BlockState old = level.getBlockState(at), twin = strong(old);
            if (twin == null) {
                left++;
                continue;
            }
            level.setBlock(at, twin, 3);
            for (Direction side : Direction.values()) if (level.getBlockState(at.relative(side)).is(old.getBlock())) queue.add(at.relative(side));
        }
        held.consume(1, event.getEntity());
        level.playSound(null, event.getPos(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.7f, 1.2f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, event.getPos().getX() + 0.5, event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, 10, 0.55, 0.55, 0.55, 0.05);
        if (event.getEntity() instanceof ServerPlayer player) MarsEvents.award(player, "reinforce");
    }
}
