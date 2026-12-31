package dev.holyalt.pocketsun.mars;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.SunData;
import java.io.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.function.*;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.opengl.GL11;

/** Съёмочная площадка трейлера: часы игры идут по кадрам, а не по времени, камера ездит по заданному пути. Живёт только в ветке съёмок. */
@EventBusSubscriber(modid = "pocketsun", value = Dist.CLIENT)
public final class Film {
    interface Act { void go(ServerPlayer a) throws Exception; }
    /** k от 0 до 1 -> глаз и точка взгляда относительно цели, угол обзора. */
    interface Cam { double[] at(double k); }
    record Shot(String name, int group, int warm, int frames, Act setup, Cam cam, boolean turn) { }

    static final int GROUP = Integer.getInteger("film.group", 0);
    static final boolean DRAFT = Boolean.getBoolean("film.draft");
    static final int W = 1920, H = 1080;
    static final List<Shot> ALL = new ArrayList<>();
    static volatile long clock = System.nanoTime();
    static MinecraftServer s; static ServerLevel m; static volatile Vec3 aim = Vec3.ZERO; static volatile Runnable during; static volatile boolean first; static volatile int jump;
    static Marker camera; static Process pipe; static OutputStream out; static ByteBuffer buf; static byte[] bytes;
    static int phase, index = -1, frame, hold; static long since, last; static double spin; static volatile int done; static List<Shot> mine;

    static void log(String x) { System.out.println("FILM " + x); }
    static MarsData d() { return MarsData.get(s); }
    static ServerPlayer a() { return s.getPlayerList().getPlayers().get(0); }
    static Item item(String n) { var i = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(Mars.id(n)); if (i == Items.AIR) log("НЕТ ПРЕДМЕТА " + n); return i; }
    static Block block(String n) { var i = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(Mars.id(n)); if (i == Blocks.AIR) log("НЕТ БЛОКА " + n); return i; }
    static void time(long t) { s.overworld().setDayTime(t); }
    static BlockPos base() { return Flight.base(d()); }
    static int top(int x, int z) { m.getChunk(x >> 4, z >> 4); return m.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z); }
    static BlockPos on(int x, int z) { return new BlockPos(x, top(x, z), z); }
    static void stand(Vec3 p) { var q = a(); q.setGameMode(net.minecraft.world.level.GameType.SPECTATOR); q.teleportTo(m, p.x, p.y, p.z, 0, 0); }
    /** Цель съёмки: игрок-невидимка висит рядом, чтобы грузились чанки. */
    static void look(double x, double y, double z) { aim = new Vec3(x, y, z); stand(aim.add(0, 3, 0)); }
    static void look(BlockPos p) { look(p.getX() + .5, p.getY() + .5, p.getZ() + .5); }
    static void chunks(BlockPos o, int r) { for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) m.getChunk((o.getX() >> 4) + x, (o.getZ() >> 4) + z); }
    static void place(int k) { time(4000); m = Flight.level(s, k); log("прыжок " + Space.NAMES.get(k) + " " + Flight.jump(a(), k)); }
    static BlockPos biome(String n) { var r = m.findClosestBiome3d(h -> h.is(Mars.id(n)), base(), 3200, 32, 64); if (r == null) { log("НЕТ БИОМА " + n); return base(); } var p = r.getFirst(); return on(p.getX(), p.getZ()); }
    static BlockPos find(Block q, BlockPos o, int r, int y0, int y1) { chunks(o, (r >> 4) + 1); BlockPos best = null; double far = 1e9; for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = y0; y < y1; y++) { BlockPos p = new BlockPos(o.getX() + x, y, o.getZ() + z); if (m.getBlockState(p).is(q) && p.distSqr(o) < far) { far = p.distSqr(o); best = p; } } if (best == null) log("НЕ НАЙДЕН " + q); return best == null ? o : best; }
    static void use(Item i, BlockPos on, float yaw) { var q = a(); q.setGameMode(net.minecraft.world.level.GameType.CREATIVE); q.teleportTo(m, on.getX() + .5, on.getY() + 1, on.getZ() + .5, yaw, 0); ItemStack x = new ItemStack(i); q.setItemInHand(InteractionHand.MAIN_HAND, x); var r = net.neoforged.neoforge.common.CommonHooks.onPlaceItemIntoWorld(new net.minecraft.world.item.context.UseOnContext(q, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(on), Direction.UP, on, false))); q.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); log("поставил " + i + " " + r); }
    static void floor(BlockPos o, int rx, int rz, int up, Block with) { for (int x = -rx; x <= rx; x++) for (int z = -rz; z <= rz; z++) { for (int y = 0; y < up; y++) m.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); for (int y = 1; y < 6; y++) m.setBlock(o.offset(x, -y, z), with.defaultBlockState(), 2 | 16); } }
    static Machine.Entity be(BlockPos p) { return (Machine.Entity) m.getBlockEntity(p); }
    static void machine(BlockPos p, Block b, Direction f) { BlockState st = b.defaultBlockState(); for (var q : st.getProperties()) if (q.getName().equals("facing") && q instanceof net.minecraft.world.level.block.state.properties.DirectionProperty g && g.getPossibleValues().contains(f)) st = st.setValue(g, f); for (var q : st.getProperties()) if (q.getName().equals("lit") && q instanceof net.minecraft.world.level.block.state.properties.BooleanProperty g) st = st.setValue(g, true); m.setBlock(p, st, 3); if (m.getBlockEntity(p) instanceof Machine.Entity e) { try { e.energy.set(e.kind.capacity); } catch (Throwable t) { } } }
    static <T extends Mob> T mob(EntityType<T> type, double x, double y, double z, float yaw) { T e = type.create(m); e.moveTo(x, y, z, yaw, 0); e.setYBodyRot(yaw); e.setYHeadRot(yaw); e.setPersistenceRequired(); m.addFreshEntity(e); return e; }
    static Object call(Class<?> c, String n, Object on, Class<?>[] t, Object... v) throws Exception { var q = c.getDeclaredMethod(n, t); q.setAccessible(true); return q.invoke(on, v); }
    static void set(Object o, String n, Object v) throws Exception { var f = o.getClass().getDeclaredField(n); f.setAccessible(true); f.set(o, v); }

    static double L(double a, double b, double k) { return a + (b - a) * k; }
    /** Облёт: углы в градусах, радиус, высота глаза и взгляда. */
    static Cam orbit(double a0, double a1, double r0, double r1, double h0, double h1, double l0, double l1, double fov) { return k -> { double a = Math.toRadians(L(a0, a1, k)), r = L(r0, r1, k); return new double[]{Math.cos(a) * r, L(h0, h1, k), Math.sin(a) * r, 0, L(l0, l1, k), 0, fov}; }; }
    /** Проезд по прямой. */
    static Cam line(double[] e0, double[] e1, double[] l0, double[] l1, double fov) { return k -> new double[]{L(e0[0], e1[0], k), L(e0[1], e1[1], k), L(e0[2], e1[2], k), L(l0[0], l1[0], k), L(l0[1], l1[1], k), L(l0[2], l1[2], k), fov}; }
    static double[] v(double... q) { return q; }
    static void shot(String n, int g, int warm, int frames, boolean turn, Cam c, Act a) { ALL.add(new Shot(n, g, warm, frames, a, c, turn)); }

    static BlockPos o; static Rover car; static final List<Mob> cast = new ArrayList<>(); static int tick;
    static void sun(int elapsed) throws Exception { SunData q = SunData.get(s); set(q, "ticks", dev.holyalt.pocketsun.Timeline.DURATION - elapsed); }
    static void shots() {
        shot("b1_sun", 0, 60, 100, true, orbit(0, 38, 13, 9, 3.4, 2.2, 1.6, 1.3, 58), a -> { time(23300); o = biome0(); chunks(o, 5); m.setBlock(o, PocketSun.SUN.get().defaultBlockState(), 3); look(o); cue = q -> sun(300); });
        shot("b2_sun", 0, 330, 110, true, orbit(0, 26, 58, 40, 17, 10, 2, 3, 62), a -> { time(22900); if (o == null) { o = biome0(); chunks(o, 5); m.setBlock(o, PocketSun.SUN.get().defaultBlockState(), 3); } sun(2440); look(o); cue = q -> sun(2450); late = q -> set(SunData.get(s), "cursor", 1 << 30); });
        shot("m1_land", 1, 60, 110, true, orbit(0, 30, 27, 21, 6, 9, 5, 6, 58), a -> { time(700); look(base()); });
        shot("m3_storm", 1, 260, 110, true, orbit(0, 22, 25, 19, 4, 3, 6, 7, 66), a -> { time(12700); look(base()); Weather.set(s, "lightning"); bolts(22, 60); });
        shot("m4_aurora", 1, 300, 110, true, orbit(0, 16, 40, 34, 4, 5, 14, 17, 68), a -> { d().storm = 0; Weather.set(s, "clear"); time(15500); look(biome("polar_cap")); Weather.set(s, "aurora"); });
        shot("m5_dome", 1, 420, 110, false, orbit(62, 96, 25, 19, 6, 4, 2.5, 2.5, 58), a -> { Weather.set(s, "clear"); d().storm = 0; time(12500); o = base().offset(-54, 0, 40); o = on(o.getX(), o.getZ()); floor(o, 30, 20, 22, Mars.REGOLITH.get()); use(item("dome_kit"), o.offset(-9, -1, 7), 180); use(item("greenhouse_kit"), o.offset(9, -1, 7), 180); look(o); });
        shot("m6_rover", 1, 20, 120, false, k -> new double[]{-6.5 + 6 * k, 1.5 + .9 * k, 6.2 - .8 * k, 1.2, 1.1, 0, 60}, a -> { time(11500); o = base().offset(46, 0, 40); o = on(o.getX(), o.getZ()); floor(o, 34, 9, 18, Mars.SAND.get()); var rnd = new Random(3); for (int i = 0; i < 60; i++) { int x = rnd.nextInt(66) - 33, z = rnd.nextInt(16) - 8; if (Math.abs(z) > 2 && z < 6) m.setBlock(o.offset(x, 0, z), (rnd.nextInt(3) == 0 ? Mars.STONE : Mars.BASALT).get().defaultBlockState(), 2); } car = Mars.ROVERS.get(Rover.Kind.NOMAD).get().create(m); car.moveTo(o.getX() - 26.5, o.getY(), o.getZ() + .5, -90, 0); m.addFreshEntity(car); look(o.offset(-20, 0, 0)); cue = q -> { tick = 0; double x0 = o.getX() - 26.5, z0 = o.getZ() + .5; during = () -> { double x = x0 + ++tick * .36; if (x > o.getX() + 32) return; car.setPos(x, o.getY(), z0); car.setYRot(-90); aim = new Vec3(x, o.getY(), z0); }; }; });
        shot("m8_worm", 1, 44, 110, false, k -> new double[]{-1 + 2.4 * k, 1.5, 6.4 - 1.6 * k, 3.4, 1.6, 0, 62}, a -> { during = null; time(11800); o = base().offset(60, 0, 40); o = on(o.getX(), o.getZ()); floor(o, 18, 18, 14, Mars.SAND.get()); look(o); var w = mob(Mars.WORM.get(), o.getX() - 7.5, o.getY(), o.getZ() + .5, -90); var pig = mob(EntityType.PIG, o.getX() + 5.5, o.getY(), o.getZ() + .5, 90); pig.setInvisible(true); pig.setNoAi(true); w.setTarget(pig); cue = q -> w.moveTo(o.getX() - 7.5, o.getY(), o.getZ() + .5, -90, 0); });
        shot("r1_rocket", 2, 60, 130, false, line(v(-58, 3.5, 24), v(52, 9, 27), v(-46, 11, 0), v(40, 11, 0), 60), a -> { time(900); o = base().offset(0, 0, 90); o = on(o.getX(), o.getZ()); floor(o, 70, 12, 30, Mars.SAND.get()); for (int i = 0; i < 9; i++) Rocket.raise(m, o.offset(-56 + i * 14, 0, 0), (i + 1) * 4, true); look(o); });
        shot("r2_launch", 2, 26, 150, true, k -> new double[]{22 + 6 * k, 1.6, 12, 0, Math.max(6 + 8 * Math.min(1, k * 3), rise() + 2), 0, 66}, a -> { time(12100); look(base()); cue = q -> call(Flight.class, "depart", null, new Class<?>[]{MinecraftServer.class, MarsData.class, List.class, int.class, int.class}, s, d(), List.of(), 6, 0); });
        shot("v1_storm", 3, 260, 110, true, orbit(0, 24, 40, 30, 12, 9, 6, 8, 64), a -> { tier(5); place(3); look(biome("deep_chasm")); Venus.set(m, "venus_storm"); bolts(18, 60); });
        shot("v3_volcano", 3, 200, 110, true, orbit(0, 24, 58, 46, 18, 14, 10, 14, 62), a -> { look(biome("volcanic_domes")); cue = q -> { Venus.set(m, "venus_eruption"); landing2 = 20; }; });
        shot("h1_mercury", 3, 80, 110, false, orbit(30, 62, 50, 38, 14, 10, 6, 7, 62), a -> { place(4); look(biome("caloris_basin")); });
        shot("h2_well", 3, 60, 100, true, orbit(0, 60, 9, 6, 9, 5, 0, -14, 74), a -> { double[] w = MercuryShape.nearest(Mercury.field(m), a.getX(), a.getZ(), 900); var q = MercuryShape.shaft(Mercury.field(m), w); look(q.x(), q.top(), q.z()); });
        shot("j3_io", 3, 80, 110, false, orbit(0, 14, 44, 34, 13, 9, 7, 9, 62), a -> { tier(5); place(8); look(biome("io_patera")); });
        shot("j4_europa", 3, 80, 110, false, orbit(24, 46, 40, 30, 8, 5, 12, 16, 66), a -> { place(9); look(biome("europa_chaos")); });
        shot("j1_jupiter", 4, 100, 110, false, orbit(200, 232, 34, 27, 9, 12, 9, 10, 64), a -> { tier(5); place(6); look(base()); });
        shot("s1_saturn", 4, 100, 110, false, orbit(8, 34, 36, 28, 8, 9, 13, 15, 72), a -> { tier(6); place(12); look(base()); });
        shot("s3_ence", 4, 220, 110, true, orbit(0, 14, 26, 19, 5, 4, 9, 11, 68), a -> { place(16); BlockPos p = biome("enceladus_stripes"); look(find(block("cryo_geyser"), p, 48, p.getY() - 40, p.getY() + 30)); });
        shot("s2_titan", 4, 420, 110, true, orbit(0, 24, 24, 17, 4, 3, 3, 4, 66), a -> { tier(6); place(13); look(biome("titan_lakes")); Venus.set(m, "methane_rain"); });
        shot("u1_uranus", 5, 100, 110, false, orbit(110, 138, 34, 27, 8, 11, 12, 14, 66), a -> { tier(7); place(17); look(base()); });
        shot("u2_neptune", 5, 420, 110, false, orbit(240, 268, 36, 28, 7, 10, 12, 14, 66), a -> { tier(8); place(20); Venus.set(m, "dark_spot"); look(base()); });
        shot("u3_triton", 5, 160, 110, false, orbit(0, 26, 34, 26, 8, 6, 8, 10, 64), a -> { place(21); BlockPos p = biome("triton_cap"); look(find(block("nitrogen_geyser"), p, 48, p.getY() - 30, p.getY() + 30)); });
        shot("p1_pluto", 5, 120, 110, true, orbit(0, 24, 40, 30, 9, 7, 8, 10, 64), a -> { tier(9); place(23); look(biome("pluto_blades")); });
        shot("p2_eris", 5, 120, 110, true, orbit(0, 24, 38, 30, 6, 4, 4, 5, 64), a -> { place(27); look(biome("eris_rift")); });
        shot("t1_hall", 6, 60, 120, false, line(v(-12, 2.9, 6.6), v(9, 2.5, 5.4), v(-7, 1.0, 0), v(12, 1.0, 0), 58), a -> { time(12500); o = base().offset(-60, 0, -40); o = on(o.getX(), o.getZ()); floor(o, 24, 12, 16, Mars.HULL.get()); String[] n = {"mechanical_forge", "wire_mill", "lithograph", "solder_station", "ore_synthesizer_2", "ore_synthesizer_4", "ore_synthesizer_5", "ore_synthesizer_7", "ore_synthesizer_9", "fuel_synthesizer", "orbital_lab", "gas_separator"}; for (int i = 0; i < n.length; i++) machine(o.offset(-13 + i * 2, 0, 0), block(n[i]), Direction.SOUTH); String[] b = {"fusion_reactor", "quantum_cascade", "particle_collider", "annihilation_reactor", "energy_vault", "field_generator", "plasma_furnace", "relic_drill"}; for (int i = 0; i < b.length; i++) machine(o.offset(-13 + i * 3, 1, -3), block(b[i]), Direction.SOUTH); for (int x = -15; x <= 13; x++) { m.setBlock(o.offset(x, 0, -3), Mars.HULL.get().defaultBlockState(), 2); for (int y = 0; y < 5; y++) m.setBlock(o.offset(x, y, -5), (y == 3 || x % 4 == 0 ? Mars.HULL_LIGHT : Mars.PANEL).get().defaultBlockState(), 2); if (x % 3 == 0) m.setBlock(o.offset(x, -1, 2), Mars.HULL_LIGHT.get().defaultBlockState(), 2); } look(o); });
        shot("t2_core", 6, 20, 110, false, orbit(60, 110, 4.2, 3.0, 2.4, 1.9, .9, .9, 56), a -> { floor(o.offset(0, 0, 24), 10, 10, 12, Mars.HULL.get()); BlockPos c = o.offset(0, 0, 24); m.setBlock(c, Mars.SYSTEM_CORE.get().defaultBlockState(), 3); for (int i = 0; i < 12; i++) { double q = i * Math.PI / 6; m.setBlock(c.offset((int) Math.round(Math.cos(q) * 6), -1, (int) Math.round(Math.sin(q) * 6)), Mars.HULL_LIGHT.get().defaultBlockState(), 2); } look(c); });
        shot("t3_solar", 6, 20, 110, false, line(v(-13, 4.5, 9), v(12, 3.5, 7), v(-6, .4, 0), v(7, .4, 0), 56), a -> { time(1200); BlockPos c = o.offset(0, 0, 48); c = on(c.getX(), c.getZ()); floor(c, 16, 8, 14, Mars.SAND.get()); for (int i = 0; i < Mars.SOLARS.size(); i++) for (int z = -4; z <= 4; z += 2) for (int x = 0; x < 2; x++) m.setBlock(c.offset(-13 + i * 4 + x * 2, 0, z), Mars.SOLARS.get(i).get().defaultBlockState(), 3); look(c); });
        shot("t4_jet", 6, 6, 110, false, k -> new double[]{0, 0, 0, 0, 0, 1, 66}, a -> { time(400); BlockPos p = base().offset(30, 0, -26); p = on(p.getX(), p.getZ()); a.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); EquipmentSlot[] e = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; String[] n = {"helmet", "chestplate", "leggings", "boots"}; for (int i = 0; i < 4; i++) a.setItemSlot(e[i], new ItemStack(item("abyssal_suit_" + n[i]))); a.setData(Mars.AIR.get(), Oxygen.capacity(a)); a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Mars.JETPACKS.get(2).get())); a.teleportTo(m, p.getX() + .5, p.getY(), p.getZ() + .5, 40, 8); a.gameMode.useItem(a, m, a.getMainHandItem(), InteractionHand.MAIN_HAND); a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Mars.PLASMA_ROD.get(), 8)); a.setShiftKeyDown(true); a.gameMode.useItem(a, m, a.getMainHandItem(), InteractionHand.MAIN_HAND); a.setShiftKeyDown(false); a.getInventory().items.clear(); first = true; cue = q -> { jump = 1; }; });
        shot("t5_station", 6, 80, 120, false, orbit(200, 236, 56, 44, 16, 11, 3, 3, 58), a -> { a.setGameMode(net.minecraft.world.level.GameType.SPECTATOR); d().outpost = 127; tier(5); place(28); for (int i = 0; i < 6; i++) try { Outpost.build(m, base(), i, d().outpost); } catch (Exception x) { log("модуль " + i + " " + x); } look(base().offset(-15, 4, 0)); });
        shot("x1_boss", 7, 12, 110, false, k -> new double[]{-1.5 + 1.5 * k, 1.1 + .3 * k, 5.2 - .8 * k, -4.4 + 1.6 * k, 1.5, 0, 60}, a -> { time(12900); o = base().offset(-50, 0, 46); o = on(o.getX(), o.getZ()); floor(o, 20, 14, 14, Mars.BRICKS.get()); for (int i = 0; i < 8; i++) for (int y = 0; y < 6; y++) m.setBlock(o.offset(-14 + i * 4, y, -6), Mars.BRICKS.get().defaultBlockState(), 2); for (int i = -12; i <= 12; i += 6) m.setBlock(o.offset(i, 0, -5), Mars.HULL_LIGHT.get().defaultBlockState(), 2); look(o); cue = q -> boss(1); });
        shot("x2_beam", 7, 20, 110, false, k -> new double[]{-1 + 2 * k, 1.7, 5.4 - k, -2 + 1.5 * k, 1.4, 0, 64}, a -> { cast.forEach(q -> q.discard()); cast.clear(); look(o); cue = q -> boss(2); });
        shot("x3_wound", 7, 100, 120, false, orbit(60, 92, 62, 50, 26, 18, 2, 2, 62), a -> { cast.forEach(q -> q.discard()); place(29); look(Ending.heart(d()).offset(0, 1, 0)); });
        shot("x4_shard", 7, 330, 130, false, orbit(118, 150, 36, 28, 9, 11, 8, 8, 66), a -> { BlockPos h = Ending.heart(d()); call(Ending.class, "wake", null, new Class<?>[]{ServerLevel.class, MarsData.class, BlockPos.class}, m, d(), h); d().anchors = 0; look(h.offset(0, 1, 0)); during = () -> { if (a().isSpectator()) { a().setGameMode(net.minecraft.world.level.GameType.CREATIVE); a().getAbilities().flying = true; a().onUpdateAbilities(); a().setInvisible(true); a().teleportTo(m, h.getX() + 27.5, h.getY() + 3, h.getZ() + 5.5, 90, 0); } }; });
        shot("x5_beams", 7, 90, 130, false, orbit(206, 240, 34, 27, 11, 13, 6, 6, 66), a -> { BlockPos h = Ending.heart(d()); for (int i = 0; i < 4; i++) call(Ending.class, "light", null, new Class<?>[]{ServerLevel.class, MarsData.class, BlockPos.class, int.class}, m, d(), h, i); });
        // ------------------------------------------------ 9: проверка концовки как у игрока, с экранами
        shot("y5_land", 9, 40, 31, false, null, a -> { raw = true; d().stage = 36; place(29); BlockPos h = Ending.heart(d()); a.teleportTo(m, h.getX() + 30, h.getY() + 6, h.getZ() + 14, 115, 8); a.getAbilities().flying = false; a.onUpdateAbilities(); log("запись 40 рядом: " + BlockPos.betweenClosedStream(base().offset(-14, -4, -10), base().offset(14, 6, 10)).anyMatch(q -> m.getBlockState(q).is(Mars.EXPEDITION_LOG.get()))); });
        shot("y6_fight", 9, 10, 601, false, null, a -> { a.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); EquipmentSlot[] e = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; String[] n = {"helmet", "chestplate", "leggings", "boots"}; for (int i = 0; i < 4; i++) a.setItemSlot(e[i], new ItemStack(item("abyssal_suit_" + n[i]))); a.setData(Mars.AIR.get(), Oxygen.capacity(a)); BlockPos h = Ending.heart(d()); a.getInventory().add(new ItemStack(Mars.SYSTEM_CORE.get())); log("защита сцены была " + Safe.on(a)); Safe.clear(); a.removeAllEffects(); m.getBlockState(h).useWithoutItem(m, a, new BlockHitResult(Vec3.atCenterOf(h), Direction.UP, h, false)); log("ложе: глава " + d().ending + " осталось сердец " + a.getInventory().countItem(Mars.SYSTEM_CORE.get().asItem())); tick = 0; during = () -> { int i = Integer.numberOfTrailingZeros(~d().anchors); if (++tick % 10 == 0) log("бой " + tick + " запись " + BlockPos.betweenClosedStream(base().offset(-14, -4, -10), base().offset(14, 6, 10)).anyMatch(z -> m.getBlockState(z).is(Mars.EXPEDITION_LOG.get())) + " якоря " + d().anchors + " здоровье " + a().getHealth() + " глава " + d().ending); if (i < 5 && d().ending == 1) { BlockPos p = Ending.heart(d()).offset(Ending.anchor(i)); if (a().position().distanceToSqr(Vec3.atBottomCenterOf(p)) > 6) a().teleportTo(m, p.getX() + 1.5, p.getY(), p.getZ() + .5, 90, -5); if (!a().isAlive() || a().getHealth() < 4) { log("почти убит на тике " + tick); a().setHealth(20); } } }; });
    }
    static int landing2; static void ruin(String n) { var reg = m.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE); var h = reg.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, Mars.id(n))); var r = m.getChunkSource().getGenerator().findNearestMapStructure(m, HolderSet.direct(h), base(), 60, false); if (r == null) { log("РУИНЫ НЕТ " + n); return; } BlockPos p = r.getFirst(); chunks(p, 4); int n1 = 0, lo = 999, hi = -999; for (int x = -56; x <= 56; x++) for (int z = -56; z <= 56; z++) for (int y = m.getMinBuildHeight(); y < 200; y++) if (m.getBlockState(new BlockPos(p.getX() + x, y, p.getZ() + z)).is(Mars.LIFT.get())) { n1++; lo = Math.min(lo, y); hi = Math.max(hi, y); } log("руина " + n + " " + p.toShortString() + " подъёмник: блоков " + n1 + " от " + lo + " до " + hi + " поверхность " + top(p.getX(), p.getZ())); }
    static int Mth(double x) { return (int) Math.floor(x); }
    static double seen = -4;
    static double rise() { var mc = Minecraft.getInstance(); if (mc.level != null) for (var e : mc.level.entitiesForRendering()) if (e instanceof Flight.Ship) seen = e.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false)).y - aim.y + 10; return Math.min(170, seen); }
    static BlockPos biome0() { BlockPos p = s.overworld().getSharedSpawnPos(); int best = 999; BlockPos r = p; for (int i = 0; i < 120; i++) { int x = p.getX() + (int) (Math.cos(i * 2.4) * i * 6), z = p.getZ() + (int) (Math.sin(i * 2.4) * i * 6), lo = 999, hi = 0; for (int[] q : new int[][]{{0, 0}, {-14, 0}, {14, 0}, {0, 14}, {0, -14}}) { int y = top(x + q[0], z + q[1]); lo = Math.min(lo, y); hi = Math.max(hi, y); } if (lo > 63 && hi - lo < best) { best = hi - lo; r = on(x, z); } } return r; }
    static BlockPos cave(String n) { var r = m.findClosestBiome3d(h -> h.is(Mars.id(n)), base(), 2000, 16, 16); if (r == null) { log("НЕТ ПЕЩЕР"); return base(); } BlockPos p = r.getFirst(), best = p; int most = 0; chunks(p, 3); for (int x = -32; x <= 32; x += 2) for (int z = -32; z <= 32; z += 2) for (int y = -14; y <= 14; y += 2) { BlockPos q = p.offset(x, y, z); if (!m.getBlockState(q).isAir()) continue; int len = 0; for (Direction g : Direction.values()) { int k = 1; while (k < 14 && m.getBlockState(q.relative(g, k)).isAir()) k++; len += k; } if (len > most) { most = len; best = q; } } log("пещера " + best + " простор " + most); return best; }
    static void boss(int act) throws Exception { var b = Mars.SENTINEL.get().create(m); b.moveTo(o.getX() - 5.5, o.getY(), o.getZ() + .5, -90, 0); b.crown(); var tg = new net.minecraft.nbt.CompoundTag(); b.saveWithoutId(tg); tg.putBoolean("dormant", false); tg.putBoolean("NoAI", false); b.load(tg); b.setNoAi(false); m.addFreshEntity(b); var foe = mob(EntityType.PIG, o.getX() + 8.5, o.getY(), o.getZ() + .5, 90); foe.setNoAi(true); foe.setInvisible(true); cast.add(b); cast.add(foe); call(MarsMobs.Sentinel.class, "begin", b, new Class<?>[]{int.class, LivingEntity.class}, act, foe); }


    static void land(ServerPlayer a) { PocketSun.SCENES.set(false); if (!d().touched) { Landing.prepare(s); Landing.land(a); d().touchdown = 20; } m = s.getLevel(Mars.LEVEL); d().nextStorm = d().nextWeather = d().nextMeteor = d().nextQuake = 1000000; for (int i = 2; i < 10; i++) a.addTag("pocketsun_beyond" + i); a.addTag("pocketsun_beyond"); }
    static int landing = -1; static volatile Act cue, late; static boolean frozen;

    @SubscribeEvent public static void server(ServerTickEvent.Post e) {
        s = e.getServer();
        if (landing > 0) { landing--; if (d().touched && landing > 40) landing = 40; if (landing == 0) { d().raising = 0; log("посадка: " + d().touched + " " + (GROUP == 1 ? 0 : Flight.kit(a(), GROUP == 7 || GROUP == 8 ? 9 : 5))); a().getInventory().clearContent(); done = 1; } }
        if (landing2 > 0 && --landing2 == 0 && d().venusFire != null) look(d().venusFire);
        Runnable q = during; if (q != null) try { q.run(); } catch (Throwable t) { t.printStackTrace(); during = null; }
    }

    static void ask(Act act) { done = 0; s.execute(() -> { try { act.go(a()); } catch (Throwable t) { log("ОШИБКА " + t); t.printStackTrace(); } if (landing <= 0) done = 1; }); }

    @SubscribeEvent public static void screens(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null && mc.screen != null && mc.screen.getClass().getSimpleName().contains("Confirm")) { int skip = mc.screen.getClass().getSimpleName().startsWith("Backup") ? 1 : 0; for (var c : List.copyOf(mc.screen.children())) if (c instanceof net.minecraft.client.gui.components.Button b && skip-- == 0) { log("подтверждаю " + b.getMessage().getString()); b.onPress(); break; } }
    }

    static boolean ready(Minecraft mc) { if (raw) return true; int r = Math.min(9, mc.options.renderDistance().get() - 2), x = (int) aim.x >> 4, z = (int) aim.z >> 4; for (int i = -r; i <= r; i++) for (int k = -r; k <= r; k++) if (i * i + k * k <= r * r && !mc.level.getChunkSource().hasChunk(x + i, z + k)) return false; return mc.levelRenderer.hasRenderedAllSections(); }
    static volatile boolean raw; static int extra; static double fast = 1;
    static void bolts(double near, double far) { tick = 0; var rnd = new Random(4); during = () -> { if (++tick % 9 != 0) return; double q = rnd.nextDouble() * 6.28, d = near + rnd.nextDouble() * (far - near); var b = EntityType.LIGHTNING_BOLT.create(m); int x = Mth(aim.x + Math.cos(q) * d), z = Mth(aim.z + Math.sin(q) * d); b.moveTo(x + .5, top(x, z), z + .5); b.setVisualOnly(true); m.addFreshEntity(b); }; }
    static void tier(int t) { d().stage = t * 4; }

    @SubscribeEvent public static void before(RenderFrameEvent.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || s == null || phase == 0) return;
        if (raw) { mc.options.hideGui = false; return; }
        mc.levelRenderer.needsUpdate();
        mc.options.hideGui = true;
        if (mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen)) mc.setScreen(null);
        if (first) { mc.setCameraEntity(mc.player); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); mc.options.keyJump.setDown(phase == 4); mc.options.keyUp.setDown(phase == 4); return; }
        mc.options.keyJump.setDown(false); mc.options.keyUp.setDown(false); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
        if (camera == null || camera.level() != mc.level) camera = new Marker(EntityType.MARKER, mc.level);
        if (index < 0 || index >= mine.size()) return;
        double[] c = pose(phase == 4 ? frame / (double) (mine.get(index).frames - 1) : 0, spin); Vec3 eye = lift(mc, new Vec3(c[0], c[1], c[2])), to = new Vec3(c[3], c[4], c[5]), q = to.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-q.x, q.z)), pitch = (float) -Math.toDegrees(Math.atan2(q.y, Math.hypot(q.x, q.z)));
        camera.setPos(eye); camera.xo = camera.xOld = eye.x; camera.yo = camera.yOld = eye.y; camera.zo = camera.zOld = eye.z; camera.setYRot(yaw); camera.setXRot(pitch); camera.yRotO = yaw; camera.xRotO = pitch;
        if (mc.getCameraEntity() != camera) mc.setCameraEntity(camera);
    }

    /** Камера не проваливается под землю, если снимаем снаружи. */
    static Vec3 lift(Minecraft mc, Vec3 e) { for (int i = 0; i < 24 && !mc.level.getBlockState(BlockPos.containing(e.x, e.y - .4, e.z)).getCollisionShape(mc.level, BlockPos.containing(e.x, e.y - .4, e.z)).isEmpty(); i++) e = e.add(0, .5, 0); return e; }

    static double[] pose(double k, double turn) {
        double[] c = mine.get(index).cam.at(k); double cs = Math.cos(turn), sn = Math.sin(turn); Vec3 o = aim; if (car != null && !car.isRemoved() && mine.get(index).name.startsWith("m6")) { var e = Minecraft.getInstance().level.getEntity(car.getId()); if (e != null) o = e.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)); }
        return new double[]{o.x + c[0] * cs - c[2] * sn, o.y + c[1], o.z + c[0] * sn + c[2] * cs, o.x + c[3] * cs - c[5] * sn, o.y + c[4], o.z + c[3] * sn + c[5] * cs, c[6]};
    }

    /** Разворот всей траектории туда, где меньше скал между камерой и целью. */
    static double best(Minecraft mc) {
        double top = 0, most = -1;
        for (int i = 0; i < 24; i++) {
            double free = 0, turn = i * Math.PI / 12;
            for (double k = 0; k <= 1.01; k += .25) { double[] c = pose(k, turn); Vec3 e = lift(mc, new Vec3(c[0], c[1], c[2])), t = new Vec3(c[3], c[4], c[5]); if (!mc.level.getBlockState(BlockPos.containing(e)).isAir()) continue; double far = e.distanceTo(t); var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(e, t, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())); free += Math.min(1, (hit.getType() == HitResult.Type.MISS ? far : hit.getLocation().distanceTo(e)) / Math.max(1, far - 3)); }
            if (free > most + .05) { most = free; top = turn; }
        }
        return top;
    }

    @SubscribeEvent public static void fov(ViewportEvent.ComputeFov e) { if (phase > 0 && !first && !raw && index >= 0 && index < mine.size()) e.setFOV(mine.get(index).cam.at(phase == 4 ? frame / (double) (mine.get(index).frames - 1) : 0)[6]); }

    static void go(int p) { phase = p; since = System.nanoTime(); hold = 0; }

    @SubscribeEvent public static void after(RenderFrameEvent.Post e) {
        Minecraft mc = Minecraft.getInstance(); long now = System.nanoTime();
        if (phase == 0 && Util.timeSource.getAsLong() != clock) { clock = now; Util.timeSource = () -> clock; }
        // запись: ровно тридцатая доля секунды на кадр; ожидание: не больше тика за кадр
        clock += frozen ? 0 : phase == 4 ? (raw ? 100_000_000L : 33_333_333L) : Math.min(50_000_000L, Math.max(1_000_000L, now - last)); last = now;
        double sec = (now - since) / 1e9;
        switch (phase) {
            case 0 -> { if (mc.level != null && mc.player != null && s != null && mc.player.tickCount > 40) { shots(); mine = ALL.stream().filter(q -> q.group == GROUP && (System.getProperty("film.only", "").isEmpty() || List.of(System.getProperty("film.only").split("-")).contains(q.name.split("_")[0]))).toList(); log("группа " + GROUP + ": " + mine.size() + " кадров, окно " + mc.getMainRenderTarget().width + "x" + mc.getMainRenderTarget().height); go(1); if (GROUP > 0) ask(a -> { land(a); landing = 900; }); else ask(a -> { m = s.overworld(); }); } }
            case 1 -> { if (done == 1) { index++; if (index >= mine.size()) { log("СНЯТО"); mc.stop(); phase = 9; return; } during = null; first = false; jump = 0; extra = 0; log("кадр " + mine.get(index).name); ask(mine.get(index).setup); go(2); } }
            case 2 -> { if (done == 1 && sec > 6) { boolean ok = ready(mc); hold = ok ? hold + 1 : 0; if (hold > 12 || sec > 150) { log("мир загружен за " + (int) sec + " с, целиком " + ok); Act c = cue; cue = null; if (c != null) ask(c); go(3); } } }
            case 3 -> { boolean set = ready(mc); if (++hold >= mine.get(index).warm) { if (late != null) { Act c = late; late = null; ask(c); extra = 1; } frozen = extra > 0 && extra < 260 && GROUP == 0; if (frozen) { extra++; if (extra < 120 || !set) break; frozen = false; } else if (!set && ++extra < 400) break; } if (hold >= mine.get(index).warm) { extra = 0; log("поворот " + Math.round(Math.toDegrees(spin)) + " готово " + set); if (mine.get(index).turn && !first) spin = best(mc); else spin = 0; frame = 0; go(4); log("съёмка, разворот " + Math.round(Math.toDegrees(spin))); } else clock += 40_000_000L; }
            case 4 -> { boolean take = raw ? frame % 30 == 15 : !DRAFT || frame == 0 || frame == mine.get(index).frames / 2 || frame == mine.get(index).frames - 1; if (take) try { grab(mc); } catch (Exception x) { if (frame < 3) x.printStackTrace(); }
                if (++frame >= mine.get(index).frames) { if (out != null) try { out.close(); log("готово " + mine.get(index).name + " код " + pipe.waitFor() + " за " + (int) sec + " с"); } catch (Exception x) { x.printStackTrace(); } out = null; done = 1; go(1); } }
            default -> { }
        }
    }

    static void grab(Minecraft mc) throws Exception {
        RenderTarget t = mc.getMainRenderTarget(); String n = mine.get(index).name;
        if (DRAFT || raw) { try (var i = net.minecraft.client.Screenshot.takeScreenshot(t)) { new File("../shots").mkdirs(); i.writeToFile(new File("../shots/" + n + "_" + (raw ? 100 + frame / 30 : frame == 0 ? 0 : frame == mine.get(index).frames - 1 ? 2 : 1) + ".png")); } return; }
        int size = t.width * t.height * 4;
        if (buf == null || buf.capacity() != size) { buf = org.lwjgl.system.MemoryUtil.memAlloc(size); bytes = new byte[size]; }
        if (out == null) { new File("../shots").mkdirs(); pipe = new ProcessBuilder(("ffmpeg -y -loglevel error -f rawvideo -pix_fmt rgba -s " + t.width + "x" + t.height + " -r 30 -i - -vf vflip -c:v libx264 -crf 13 -preset veryfast -pix_fmt yuv420p ../shots/" + n + ".mp4").split(" ")).redirectOutput(ProcessBuilder.Redirect.INHERIT).redirectError(ProcessBuilder.Redirect.INHERIT).start(); out = new BufferedOutputStream(pipe.getOutputStream(), 1 << 20); }
        t.bindRead(); GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1); buf.clear(); GL11.glReadPixels(0, 0, t.width, t.height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf); t.unbindRead(); buf.get(0, bytes); out.write(bytes);
    }
}
