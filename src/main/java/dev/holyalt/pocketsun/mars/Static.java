package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import dev.holyalt.pocketsun.PocketSun;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Статическое электричество пыльной бури: копится на скафандре и на технике под открытым небом, стекает по заземлению. */
public final class Static {
    public static final int FULL = 1000, RADIUS = 14;
    private static final Map<BlockPos, Long> RODS = new HashMap<>();

    static void clear() {
        RODS.clear();
    }

    /** Ближайший работающий заземлитель в пределах reach; null - нет. */
    static BlockPos rod(Level level, BlockPos pos, int reach) {
        BlockPos best = null;
        if (level.dimension() != Mars.LEVEL) return null;
        for (var entry : RODS.entrySet()) if (entry.getValue() >= level.getGameTime() && entry.getKey().closerThan(pos, reach) && (best == null || entry.getKey().distSqr(pos) < best.distSqr(pos))) best = entry.getKey();
        return best;
    }

    private static boolean metal(BlockState state) {
        if (state.is(Mars.ROD.get()) || state.isAir()) return false;
        SoundType sound = state.getSoundType();
        return sound == SoundType.COPPER || sound == SoundType.METAL || sound == SoundType.NETHERITE_BLOCK || state.getBlock() instanceof Machine || state.getBlock() instanceof Cable;
    }

    /** Каждый тик игрока на Марсе. safe - игрок в герметичном помещении. */
    static void player(ServerPlayer player, boolean storm, boolean safe) {
        int charge = player.getData(Mars.CHARGE.get());
        if (!PocketSun.STATIC.get() || player.isCreative() || player.isSpectator()) {
            if (charge > 0) player.setData(Mars.CHARGE.get(), 0);
            return;
        }
        ServerLevel level = player.serverLevel();
        boolean out = storm && !safe && level.canSeeSky(player.blockPosition().above());
        if (!out && charge == 0) return;
        if (out && !player.getInventory().hasAnyMatching(stack -> stack.is(Mars.STRAP.get()))) charge += player.getKnownMovement().horizontalDistanceSqr() > 0.004 ? 2 : 1;
        else charge -= 2;
        if (charge > 0 && player.tickCount % 5 == 0 && rod(level, player.blockPosition(), 5) != null) charge -= 60;
        charge = Math.max(0, Math.min(FULL, charge));
        if (charge > 400 && player.tickCount % 12 == 0 && player.getRandom().nextInt(FULL) < charge) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1, player.getZ(), 2, 0.3, 0.5, 0.3, 0.02);
        if (charge >= FULL) charge = shock(player, charge, null);
        else if (charge > 350 && player.tickCount % 4 == 0) {
            // искра проскакивает от первого же железа, которого коснулся
            BlockPos feet = player.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(player.getX() - 0.45, player.getY() - 0.1, player.getZ() - 0.45), BlockPos.containing(player.getX() + 0.45, player.getY() + 1.6, player.getZ() + 0.45)))
                if (metal(level.getBlockState(p))) {
                    charge = shock(player, charge, p.immutable());
                    break;
                }
        }
        player.setData(Mars.CHARGE.get(), charge);
    }

    /** Игрок тронул блок рукой. */
    static void touch(ServerPlayer player, BlockPos pos) {
        int charge = player.getData(Mars.CHARGE.get());
        if (charge > 350 && metal(player.level().getBlockState(pos))) player.setData(Mars.CHARGE.get(), shock(player, charge, pos));
    }

    private static int shock(ServerPlayer player, int charge, BlockPos into) {
        ServerLevel level = player.serverLevel();
        Vec3 at = into == null ? player.position() : Vec3.atCenterOf(into);
        for (int i = 0; i <= 10; i++) {
            Vec3 p = player.position().add(0, 1, 0).lerp(at, i / 10.0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.05);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.35f, 1.9f);
        player.hurt(MarsDamage.of(level, MarsDamage.STATIC, null), 1 + charge / 220f);
        if (into != null && level.getBlockEntity(into) instanceof Machine.Entity machine) machine.jam(200);
        player.displayClientMessage(Component.translatable("pocketsun.static.shock"), true);
        return 0;
    }

    /** Станок под открытым небом в бурю: без заземления рано или поздно коротит. */
    static boolean strikes(ServerLevel level, BlockPos pos) {
        return PocketSun.STATIC.get() && level.dimension() == Mars.LEVEL && MarsData.get(level.getServer()).storm > 0 && level.random.nextInt(30) == 0 && level.canSeeSky(pos.above()) && rod(level, pos, RADIUS) == null && !indoors(level, pos);
    }

    /** Под куполом небо видно сквозь стекло, поэтому смотрим на воздух рядом. */
    static boolean indoors(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) if (Oxygen.breathable(level, pos.relative(side))) return true;
        return false;
    }

    static void sparks(ServerLevel level, BlockPos pos) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 14, 0.4, 0.4, 0.4, 0.15);
        level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0.01);
        level.playSound(null, pos, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.BLOCKS, 0.4f, 1.8f);
    }

    /** Молния ударила в стержень: ток уходит в ближайшие аккумуляторы. */
    static void feed(ServerLevel level, BlockPos rod) {
        for (BlockPos p : BlockPos.betweenClosed(rod.offset(-4, -3, -4), rod.offset(4, 2, 4)))
            if (level.getBlockEntity(p) instanceof Machine.Entity machine && machine.kind == Machine.Kind.BATTERY) {
                machine.energy.set(machine.energy.getEnergyStored() + 60000);
                sparks(level, p);
                return;
            }
    }

    /** Заземляющий стержень. */
    public static class Rod extends BaseEntityBlock {
        private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);

        public Rod(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends BaseEntityBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new Entity(pos, state);
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return level.isClientSide ? null : createTickerHelper(type, Mars.ROD_ENTITY.get(), (l, pos, s, entity) -> {
                if ((l.getGameTime() + pos.asLong()) % 20 != 0) return;
                // стержень работает, пока под ним грунт или ряд металла, уходящий в грунт
                BlockPos.MutableBlockPos down = pos.mutable();
                for (int i = 0; i < 5; i++) {
                    BlockState under = l.getBlockState(down.move(Direction.DOWN));
                    if (under.is(Mars.GROUND)) {
                        if (l.dimension() == Mars.LEVEL) RODS.put(pos.immutable(), l.getGameTime() + 40);
                        return;
                    }
                    if (!metal(under) && !under.is(this)) return;
                }
            });
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer server) {
                boolean works = rod(level, pos, 1) != null;
                int charge = server.getData(Mars.CHARGE.get());
                server.setData(Mars.CHARGE.get(), 0);
                if (charge > 100) sparks(server.serverLevel(), pos);
                server.displayClientMessage(Component.translatable(works ? "pocketsun.static.rod" : "pocketsun.static.loose", RADIUS), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    public static class Entity extends BlockEntity {
        public Entity(BlockPos pos, BlockState state) {
            super(Mars.ROD_ENTITY.get(), pos, state);
        }
    }
}
