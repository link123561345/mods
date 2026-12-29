package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Сатурн: такая же бездна, как Юпитер, только холоднее и тише. Раз в день из высоких туч идёт гелиевый дождь. */
@EventBusSubscriber(modid = "pocketsun")
public final class Saturn {
    private static final int R = 16;
    /** За сколько тиков предупреждают о дожде и сколько он идёт. */
    public static final int WARN = 1200, LONG = 3000;
    /** Ниже этой высоты капли гелия уже не испаряются на лету: там работает конденсатор. */
    public static final int RAIN = 108;

    public static boolean here(Level level) {
        return level.dimension() == Space.SATURN;
    }

    public static int celsius(double y) {
        return (int) Math.round(-139 + Math.max(0, Jupiter.DECK - y) * 1.6);
    }

    static void player(ServerPlayer player) {
        if (player.getY() >= Jupiter.DEEP || player.isCreative() || player.isSpectator() || player.tickCount % 10 != 0) return;
        player.hurt(MarsDamage.of(player.level(), MarsDamage.CRUSH, null), player.getY() < 10 ? 40 : 2 + (float) (Jupiter.DEEP - player.getY()) / 8);
    }

    @SubscribeEvent
    public static void level(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !here(level) || level.players().isEmpty()) return;
        Base.tick(level);
        MarsData data = MarsData.get(level.getServer());
        if (data.saturnLeft > 0) {
            if (--data.saturnLeft == 0) {
                data.saturnNext = Rules.gap(18000 + level.random.nextInt(12000));
                for (ServerPlayer player : level.players()) player.displayClientMessage(Component.translatable("pocketsun.saturn.storm.over"), true);
            }
            if (level.getGameTime() % 20 == 0) for (ServerPlayer player : level.players()) MarsEvents.award(player, "helium_rain");
        } else if (data.saturnNext-- == WARN) for (ServerPlayer player : level.players()) MarsEvents.title(player, "pocketsun.saturn.storm", "pocketsun.saturn.storm.sub");
        else if (data.saturnNext <= 0) data.saturnLeft = LONG;
        if (level.getGameTime() % 100 == 0) data.setDirty();
        // молнии здесь в тысячу раз сильнее земных, но бьют редко
        if (level.random.nextInt(Math.max(40, Rules.gap(data.saturnLeft > 0 ? 90 : 420))) == 0) {
            ServerPlayer near = level.players().get(level.random.nextInt(level.players().size()));
            double a = level.random.nextDouble() * Math.PI * 2, far = 56 + level.random.nextDouble() * 60;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt == null) return;
            bolt.moveTo(near.getX() + Math.cos(a) * far, Jupiter.DECK - 60 + level.random.nextInt(40), near.getZ() + Math.sin(a) * far);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 2);
    }

    /** Платформа шире юпитерианской: восемь баллонов, два яруса и причал для сборщика колец. */
    static void unfold(ServerLevel level, BlockPos pad) {
        for (int cx = pad.getX() - 24 >> 4; cx <= pad.getX() + 24 >> 4; cx++) for (int cz = pad.getZ() - 24 >> 4; cz <= pad.getZ() + 24 >> 4; cz++) level.getChunk(cx, cz);
        if (!level.isEmptyBlock(pad.below())) return;
        Block wall = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(Mars.id("jovian_plating_wall"));
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > R + 0.3) continue;
            boolean rim = false, beam = x == 0 || z == 0 || Math.abs(x) == Math.abs(z);
            for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) rim |= Math.hypot(x + i, z + k) > R + 0.3;
            put(level, pad.offset(x, -1, z), rim ? Mars.HAZARD.get() : Math.abs(d - 7.5) < 0.55 ? Mars.JOVIAN_PANEL.get() : beam && d > 7 ? Mars.HULL_LIGHT.get() : Mars.JOVIAN_PLATING.get());
            if (rim && Math.abs(x) > 1 && Math.abs(z) > 1) put(level, pad.offset(x, 0, z), wall);
            if (beam && !rim) put(level, pad.offset(x, -2, z), Mars.HULL.get());
        }
        for (int n = 0; n < 8; n++) {
            double a = Math.PI / 4 * n + Math.PI / 8;
            BlockPos mid = pad.offset((int) Math.round(Math.cos(a) * 15), -8, (int) Math.round(Math.sin(a) * 15));
            for (int x = -4; x <= 4; x++) for (int y = -4; y <= 4; y++) for (int z = -4; z <= 4; z++) {
                double d = Math.sqrt(x * x + y * y * 0.8 + z * z);
                if (d <= 4.3 && d > 3.2) put(level, mid.offset(x, y, z), y == 0 ? Mars.JOVIAN_PANEL.get() : Mars.GALILEAN_BLOCK.get());
            }
            for (int k = 0; k < 6; k++) put(level, pad.offset((int) Math.round(Math.cos(a) * (9 + k)), -2 - k / 2, (int) Math.round(Math.sin(a) * (9 + k))), Mars.HULL.get());
        }
        // нижний ярус на глубине гелиевого дождя: туда ведёт лестница в шахте
        BlockPos low = pad.offset(0, Saturn.RAIN - Jupiter.DECK - 3, 0);
        for (int x = -5; x <= 5; x++) for (int z = 9; z <= 14; z++) put(level, low.offset(x, 0, z), Math.abs(x) == 5 || z == 9 || z == 14 ? Mars.HAZARD.get() : Mars.JOVIAN_PLATING.get());
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, net.minecraft.core.Direction.SOUTH);
        for (int y = low.getY() + 1; y < pad.getY(); y++) {
            BlockPos at = new BlockPos(pad.getX(), y, pad.getZ() + 11);
            put(level, at, Mars.HULL.get());
            level.setBlock(at.south(), ladder, 2);
        }
        put(level, new BlockPos(pad.getX(), pad.getY() - 1, pad.getZ() + 11), Mars.HULL.get());
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            BlockPos at = pad.offset(x, 0, z);
            BlockState state = level.getBlockState(at);
            if (state.is(wall)) level.setBlock(at, Block.updateFromNeighbourShapes(state, level, at), 2);
        }
        for (int k = 3; k < 14; k++) level.setBlock(pad.offset(0, -k, 0), Blocks.CHAIN.defaultBlockState(), 2);
        put(level, pad.offset(0, -14, 0), Mars.HULL_LIGHT.get());
    }

    private Saturn() {
    }
}
