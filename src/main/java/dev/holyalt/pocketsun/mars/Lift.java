package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Гравитационный подъёмник первой экспедиции: столб света несёт вверх, а если присесть - вниз.
 * Верхняя часть столба никого не несёт, она нужна, чтобы вход было видно издалека.
 */
public class Lift extends Block {
    public static final BooleanProperty BEAM = BooleanProperty.create("beam");

    public Lift(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BEAM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BEAM);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    /** Лава и вода столб не смывают. */
    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }

    private static boolean carries(BlockState state) {
        return state.is(Mars.LIFT.get()) && !state.getValue(BEAM);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (state.getValue(BEAM) || !(entity instanceof Player player) || player.isSpectator() || player.getAbilities().flying || player.isPassenger()) return;
        // тело занимает два-три блока столба, считаем только тот, в котором ноги
        if (pos.getY() != player.getBlockY() && carries(level.getBlockState(player.blockPosition()))) return;
        player.resetFallDistance();
        Vec3 v = player.getDeltaMovement();
        boolean top = !carries(level.getBlockState(pos.above()));
        double y = player.isShiftKeyDown() ? Math.max(v.y - 0.10, -0.42) : top ? Math.max(Math.min(v.y, 0.12), player.getGravity()) : Math.min(v.y + 0.12, 0.46);
        // в шахте столб мягко держит у середины, а наверху отпускает
        double hold = top ? 0 : 0.05;
        player.setDeltaMovement(v.x + (pos.getX() + 0.5 - player.getX()) * hold, y, v.z + (pos.getZ() + 0.5 - player.getZ()) * hold);
        if (!level.isClientSide && level.getGameTime() % 60 == 0) player.displayClientMessage(Component.translatable("pocketsun.lift.hint"), true);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(state.getValue(BEAM) ? 9 : 4) == 0) level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + random.nextDouble(), pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.12, 0);
    }

    // ------------------------------------------------------------------ вход в подземелье

    /** Вход с подъёмником: середина, пол внизу, уровень площадки, куда и насколько тянется мостик до края провала. */
    public record Shaft(int x, int z, int floor, int top, int dx, int dz, int length) {
        boolean near(int x0, int z0) {
            return x >= x0 - 48 && x < x0 + 64 && z >= z0 - 48 && z < z0 + 64;
        }
    }

    private static final int GLOW = 40;

    /** Часть входа, которая попала в этот чанк. */
    static void build(WorldGenLevel level, int x0, int z0, Shaft s) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState(), plate = Mars.HULL.get().defaultBlockState(), stripe = Mars.HAZARD.get().defaultBlockState(), lamp = Mars.HULL_LIGHT.get().defaultBlockState(), post = Mars.GLOW_PILLAR.get().defaultBlockState();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            int a = x - s.x, b = z - s.z, ring = Math.max(Math.abs(a), Math.abs(b));
            // вдоль мостика и поперёк него
            int along = a * s.dx + b * s.dz, across = Math.abs(a * s.dz - b * s.dx);
            if (ring == 0) {
                level.setBlock(p.set(x, s.floor - 1, z), lamp, 2);
                for (int y = s.floor; y <= s.top + 2; y++) level.setBlock(p.set(x, y, z), Mars.LIFT.get().defaultBlockState(), 2);
                for (int y = s.top + 3; y < s.top + GLOW; y++) level.setBlock(p.set(x, y, z), Mars.LIFT.get().defaultBlockState().setValue(BEAM, true), 2);
                continue;
            }
            if (ring == 1) {
                level.setBlock(p.set(x, s.floor - 1, z), stripe, 2);
                for (int y = s.floor; y < s.top; y++) if (!level.getBlockState(p.set(x, y, z)).isAir()) level.setBlock(p, air, 2);
            }
            boolean deck = ring > 0 && ring <= 2, bridge = along > 2 && along <= s.length && across <= 1;
            if (!deck && !bridge) continue;
            level.setBlock(p.set(x, s.top, z), ring == 1 || across == 1 && bridge || ring == 2 && Math.abs(a) == Math.abs(b) ? stripe : plate, 2);
            for (int y = s.top + 1; y <= s.top + 4; y++) level.setBlock(p.set(x, y, z), air, 2);
            boolean corner = ring == 2 && Math.abs(a) == Math.abs(b), gate = bridge && across == 1 && (along == s.length || along % 7 == 0);
            if (corner || gate) {
                for (int y = s.top + 1; y <= s.top + (along == s.length ? 3 : 1); y++) level.setBlock(p.set(x, y, z), post, 2);
                if (along == s.length) level.setBlock(p.set(x, s.top + 4, z), lamp, 2);
            }
        }
    }
}
