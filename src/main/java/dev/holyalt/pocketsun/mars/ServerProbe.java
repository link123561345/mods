package dev.holyalt.pocketsun.mars;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.*;
import java.util.function.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Бот-выживальщик: настоящие рецепты, станки, кислород, прочность и мобы. Ходит по прямой, драки в подземельях не играет. */
@EventBusSubscriber(modid = "pocketsun")
public final class ServerProbe {
    interface Task { boolean step(); }
    record R(String id, String type, Item out, int n, List<Ingredient> in) { }
    static final Deque<Task> tasks = new ArrayDeque<>();
    static final Map<Item, Integer> stash = new HashMap<>();
    static final Map<Item, Double> cost = new HashMap<>(); static final Map<Item, R> how = new HashMap<>(); static final Map<Item, int[]> layer = new HashMap<>();
    static final List<R> recipes = new ArrayList<>();
    static ServerPlayer bot; static ServerLevel level; static EmbeddedChannel channel; static BlockPos home; static MinecraftServer server;
    static int t, clock, pause, deaths, dug, picks, cans, meals, hits, kills, trips, meters; static double hurt; static String doing = "";
    static final Map<String, Double> wounds = new TreeMap<>();

    static Item it(String s) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(s.contains(":") ? s : "pocketsun:" + s)); }
    static String nm(Item i) { return BuiltInRegistries.ITEM.getKey(i).getPath(); }
    static void log(String s) { System.out.println(String.format("PROBE [%d:%02d] %s", clock / 72000, clock / 1200 % 60, s)); }
    static int has(Item i) { return stash.getOrDefault(i, 0); }
    static void add(Item i, int n) { stash.merge(i, n, Integer::sum); if (stash.get(i) < 0) throw new IllegalStateException("минус " + nm(i)); }

    @SubscribeEvent public static void death(LivingDeathEvent e) {
        if (e.getEntity() != bot) return;
        e.setCanceled(true); deaths++; log("СМЕРТЬ " + e.getSource().getMsgId() + " за делом: " + doing + " воздух " + bot.getData(Mars.AIR.get()) + " еда " + bot.getFoodData().getFoodLevel()); bot.setHealth(20); bot.setData(Mars.AIR.get(), 6000); bot.getFoodData().setFoodLevel(18); pause += 1200;
    }
    @SubscribeEvent public static void wall(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) { if (e.getEntity() == bot && e.getSource().getMsgId().equals("inWall")) e.setCanceled(true); }
    @SubscribeEvent public static void wound(LivingDamageEvent.Post e) {
        if (e.getEntity() == bot) { hits++; wounds.merge(e.getSource().getEntity() == null ? e.getSource().getMsgId() : nm(e.getSource().getEntity()), (double) e.getNewDamage(), Double::sum); }
        else if (e.getSource().getEntity() == bot && e.getEntity().getHealth() <= 0) kills++;
    }
    static String nm(Entity e) { return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(); }

    @SubscribeEvent public static void tick(ServerTickEvent.Post e) {
        server = e.getServer();
        try {
            if (++t == 60) begin();
            if (t < 60 || bot == null) return;
            clock++;
            if (clock % 100 == 1 && !server.tickRateManager().isSprinting()) server.tickRateManager().requestGameToSprint(20000000);
            channel.outboundMessages().clear(); channel.runPendingTasks();
            bot.setOnGround(true); bot.fallDistance = 0; bot.setDeltaMovement(0, 0, 0); bot.hasChangedDimension(); bot.doTick(); body();
            if (pause > 0) { pause--; return; }
            for (int k = 0; k < 200 && pause <= 0; k++) { if (tasks.isEmpty()) { finish(); return; } Task now = tasks.peek(); if (now.step()) tasks.remove(now); else if (tasks.peek() == now) return; }
            if (clock > 72000 * 14) { log("не уложился в 14 часов на: " + doing); finish(); }
        } catch (Throwable x) { x.printStackTrace(); log("ОШИБКА " + x + " на: " + doing); finish(); }
    }
    static void finish() { if (bot == null) return; log("ИТОГ: смертей " + deaths + ", вскопано блоков " + dug + ", метров штольни " + meters + ", походов " + trips + ", кирок " + picks + ", баллонов " + cans + ", еды " + meals + ", ударов получено " + hits + ", убито " + kills + ", урон " + wounds); System.out.println("PROBE-DONE"); bot = null; server.halt(false); }

    /** Тело: еда, воздух, отпор. */
    static int swing;
    static void body() {
        if (clock % 20 == 0 && bot.getFoodData().getFoodLevel() <= 13) for (Item f : List.of(Items.BREAD, Items.BAKED_POTATO, Items.POTATO, it("oxyfruit"))) if (has(f) > 0) { add(f, -1); meals++; pause += 32; bot.getFoodData().eat(new ItemStack(f).getFoodProperties(bot)); break; }
        if (bot.getData(Mars.AIR.get()) < 900 && !Oxygen.breathable(bot.level(), BlockPos.containing(bot.getEyePosition()))) {
            if (carry(Mars.CANISTER.get()) > 0) { int was = bot.getData(Mars.AIR.get()); ItemStack one = take(Mars.CANISTER.get()); one.finishUsingItem(bot.level(), bot); cans++; pause += 44; if (cans == 1) log("первый баллон: " + was + " -> " + bot.getData(Mars.AIR.get())); }
        }
        if (++swing > 12) { var near = bot.level().getEntitiesOfClass(Monster.class, bot.getBoundingBox().inflate(3), m -> m.isAlive() && !(m instanceof MarsMobs.Sentinel s && s.dormant())); if (!near.isEmpty()) { swing = 0; ItemStack held = bot.getMainHandItem(); int slot = find(i -> i.getItem() instanceof SwordItem); if (slot >= 0) { bot.setItemInHand(InteractionHand.MAIN_HAND, bot.getInventory().getItem(slot)); bot.attack(near.get(0)); bot.setItemInHand(InteractionHand.MAIN_HAND, held); } else bot.attack(near.get(0)); } }
    }
    static int find(Predicate<ItemStack> p) { for (int s = 0; s < 36; s++) if (p.test(bot.getInventory().getItem(s))) return s; return -1; }
    static int carry(Item i) { return bot.getInventory().countItem(i); }
    static ItemStack take(Item i) { int s = find(x -> x.is(i)); return bot.getInventory().getItem(s).split(1); }

    // ------------------------------------------------------------------ старт
    static void begin() throws Exception {
        var profile = new GameProfile(UUIDUtil.createOfflinePlayerUUID("Bot"), "Bot"); var cookie = CommonListenerCookie.createInitial(profile, false);
        Landing.prepare(server); level = server.getLevel(Mars.LEVEL);
        ServerPlayer p = new ServerPlayer(server, server.overworld(), profile, cookie.clientInformation()); var c = new Connection(PacketFlow.SERVERBOUND); channel = new EmbeddedChannel(c);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(c); server.getPlayerList().placeNewPlayer(c, p, cookie); bot = p;
        bot.getInventory().items.clear(); Landing.land(bot); home = MarsData.get(server).crash; log("высадка " + home + " шлем " + bot.getItemBySlot(EquipmentSlot.HEAD));
        plan();
        run("сундук и отсек", () -> { loot(home.offset(-3, 1, -5), 1); return true; });
        waitUntil("ракета на площадке", () -> MarsData.get(server).touched);
        farm();
        goal("деревянная и каменная база", Map.of(Items.CRAFTING_TABLE, 1, Items.FURNACE, 4, Items.IRON_SWORD, 1));
        goal("вторая кирка и баллоны", Map.of(Items.IRON_PICKAXE, 2, Mars.CANISTER.get(), 12));
        goal("прессы и ток", Map.of(Mars.COMBUSTION.get().asItem(), 1, Mars.COMPRESSOR.get().asItem(), 1));
        run("станки", () -> { machine(Mars.COMPRESSOR.get(), 0); return true; });
        goal("скафандр первого уровня", Map.of(Mars.CHESTPLATE.get(), 1, Mars.LEGGINGS.get(), 1, Mars.BOOTS.get(), 1));
        run("надеть", () -> { wear(EquipmentSlot.CHEST, Mars.CHESTPLATE.get()); wear(EquipmentSlot.LEGS, Mars.LEGGINGS.get()); wear(EquipmentSlot.FEET, Mars.BOOTS.get()); log("броня " + bot.getArmorValue() + " запас воздуха " + Oxygen.capacity(bot)); return true; });
        goal("титановая кирка", Map.of(it("titanium_pickaxe"), 2, it("titanium_sword"), 1));
        goal("сборочный стол", Map.of(Mars.ASSEMBLY_TABLE.get().asItem(), 1));
        run("стол в ракету", () -> { add(Mars.ASSEMBLY_TABLE.get().asItem(), -1); level.setBlockAndUpdate(Flight.base(MarsData.get(server)).offset(0, 3, -2), Mars.ASSEMBLY_TABLE.get().defaultBlockState()); return true; });
        goal("очиститель", Map.of(Mars.REFINERY.get().asItem(), 1)); run("поставить очиститель", () -> { machine(Mars.REFINERY.get(), 1); return true; });
        stage(0); stage(1); stage(2); dungeon(); stage(3);
        fly(1); fly(0); fly(2); fly(0);
        goal("реактор Сабатье", Map.of(Mars.SABATIER.get().asItem(), 1)); 
        goal("упаковщик", Map.of(Mars.PACKER.get().asItem(), 1)); run("поставить упаковщик", () -> { machine(Mars.PACKER.get(), 2); return true; });
        stage(4); stage(5); stage(6); stage(7);
        goal("скафандр второго уровня", Map.of(Mars.HELMET_2.get(), 1, Mars.CHESTPLATE_2.get(), 1, Mars.LEGGINGS_2.get(), 1, Mars.BOOTS_2.get(), 1));
    }
    static void run(String n, Task k) { tasks.add(() -> { doing = n; return k.step(); }); }
    static void waitUntil(String n, BooleanSupplier k) { run(n, () -> { if (!k.getAsBoolean()) return false; log("готово: " + n); return true; }); }
    static void wear(EquipmentSlot s, Item i) { add(i, -1); bot.setItemSlot(s, new ItemStack(i)); }
    static void loot(BlockPos at, int pay) { if (bot.level().getBlockEntity(at) instanceof net.minecraft.world.Container c) { if (c instanceof net.minecraft.world.RandomizableContainer r) r.unpackLootTable(bot); var got = new TreeMap<String, Integer>(); for (int s = 0; s < c.getContainerSize(); s++) { ItemStack x = c.removeItemNoUpdate(s); if (!x.isEmpty()) { add(x.getItem(), x.getCount()); got.merge(nm(x.getItem()), x.getCount(), Integer::sum); } } if (pay > 0) log("сундук: " + got); pause += 60; } else log("нет сундука " + at); }

    // ------------------------------------------------------------------ рецепты
    static void raw(String i, double c, int dim, int y) { cost.put(it(i), c); layer.put(it(i), new int[]{dim, y}); }
    static void plan() {
        for (var h : server.getRecipeManager().getRecipes()) { var r = h.value(); String ty = BuiltInRegistries.RECIPE_TYPE.getKey(r.getType()).getPath(); ItemStack o = r.getResultItem(server.registryAccess()); if (o.isEmpty() || !List.of("crafting", "smelting").contains(ty)) continue; var in = r.getIngredients().stream().filter(g -> !g.isEmpty()).toList(); if (!in.isEmpty()) recipes.add(new R(h.id().toString(), ty, o.getItem(), o.getCount(), in)); }
        for (Item i : List.of(Mars.INGOT.get(), Items.IRON_INGOT, Items.COPPER_INGOT, Mars.PHOBOSITE.get())) recipes.add(new R("press", "press", Machine.pressed(new ItemStack(i)).getItem(), 1, List.of(Ingredient.of(i))));
        recipes.add(new R("refine", "refine", Mars.FUEL_CELL.get(), 1, List.of(Ingredient.of(Mars.HELIUM_CRYSTAL.get()), Ingredient.of(Mars.SULFUR_DUST.get()), Ingredient.of(Mars.SULFUR_DUST.get()))));
        var k = Ingredient.of(Mars.DEIMOS_CRYSTAL.get()); recipes.add(new R("pack", "pack", Mars.CRYSTAL_ROD.get(), 1, List.of(k, k, k, k, Ingredient.of(Mars.EMPTY_ROD.get()))));
        raw("minecraft:raw_iron", 6, 0, 36); raw("minecraft:raw_copper", 2.4, 0, 36); raw("minecraft:coal", 9, 0, 50); raw("mars_ice", 3.5, 0, 36); raw("minecraft:quartz", 17, 0, 36); raw("raw_titanium", 16, 0, -10); raw("minecraft:redstone", 4.5, 0, -18); raw("minecraft:raw_gold", 26, 0, -14); raw("minecraft:lapis_lazuli", 5.7, 0, -8); raw("sulfur", 9, 0, 6); raw("helium_crystal", 24, 0, -40); raw("minecraft:diamond", 45, 0, -48);
        raw("raw_phobosite", 8, 1, 14); raw("deimos_crystal", 13, 2, 46);
        for (var c : Map.of("mars_regolith", .5, "mars_sand", .6, "mars_stone", .7, "mars_cobblestone", .5, "mars_basalt", .8, "mars_lichen", 4.0, "minecraft:oak_log", 5.0, "aurorite_crystal", 25.0, "minecraft:potato", 3.0).entrySet()) cost.put(it(c.getKey()), c.getValue());
        for (var c : Map.of("raw_iridium", 100.0, "raw_nickel", 40.0, "star_shard", 200.0, "navigation_core", 2000.0, "data_crystal", 400.0, "minecraft:leather", 300.0).entrySet()) cost.put(it(c.getKey()), c.getValue());
        for (int n = 0; n < 60; n++) { boolean ch = false; for (R r : recipes) { double c = r.type.equals("crafting") ? .3 : 2; boolean ok = true; for (var g : r.in) { double b = 1e9; for (var s : g.getItems()) b = Math.min(b, cost.getOrDefault(s.getItem(), 1e9)); if (b > 1e8) { ok = false; break; } c += b; } if (ok && c / r.n < cost.getOrDefault(r.out, 1e9) - 1e-6) { cost.put(r.out, c / r.n); how.put(r.out, r); layer.remove(r.out); ch = true; } } if (!ch) break; }
        log("рецептов " + recipes.size() + ", известна цена " + cost.size());
    }
    static Item best(Ingredient g) { Item b = null; double c = 1e9; for (var s : g.getItems()) { double q = cost.getOrDefault(s.getItem(), 1e9) * (has(s.getItem()) > 0 ? .2 : 1); if (q < c) { c = q; b = s.getItem(); } } return b; }
    /** Чего не хватает в сырье на эти предметы. */
    static Map<Item, Integer> deficit(Map<Item, Integer> goal) {
        var have = new HashMap<>(stash); var need = new HashMap<>(goal); var out = new HashMap<Item, Integer>();
        while (!need.isEmpty()) { Item i = Collections.max(need.keySet(), Comparator.comparingDouble(x -> cost.getOrDefault(x, 1e12))); int q = need.remove(i), use = Math.min(q, have.getOrDefault(i, 0)); have.merge(i, -use, Integer::sum); q -= use; if (q <= 0) continue; R r = how.get(i); if (r == null) { out.merge(i, q, Integer::sum); continue; } int k = (q + r.n - 1) / r.n; have.merge(i, k * r.n - q, Integer::sum); for (var g : r.in) need.merge(best(g), k, Integer::sum); }
        return out;
    }
    static void goal(String name, Map<Item, Integer> what) {
        int[] from = {-1};
        tasks.add(() -> { doing = name; if (from[0] < 0) from[0] = clock; var lack = deficit(what); lack.values().removeIf(v -> v <= 0); if (!lack.isEmpty() && clock > told + 36000) { told = clock; var x = new TreeMap<String, Integer>(); lack.forEach((i, q) -> x.put(nm(i), q)); log("не хватает для «" + name + "»: " + x + " уголь " + has(Items.COAL) + " кирка " + kept); } if (clock - from[0] > 72000 * 4) throw new IllegalStateException("цель дольше 4 часов");
            if (!lack.isEmpty()) { fetch(lack); return false; }
            for (var w : what.entrySet()) if (has(w.getKey()) < w.getValue()) { make(w.getKey(), w.getValue()); return false; }
            log("цель «" + name + "» за " + (clock - from[0]) / 1200 + " мин"); return true; });
    }
    static int bench, told;
    static final Deque<Item> chain = new ArrayDeque<>(); static int asks; static final Map<String, Integer> asked = new TreeMap<>();
    static void make(Item i, int q) {
        if (++asks % 400 == 0) { log("много крафта подряд: " + asked + " стек " + tasks.size() + " запас " + nm(i) + " " + has(i) + "/" + q); asked.clear(); if (asks > 4000) throw new IllegalStateException("круг в крафте на " + nm(i)); } asked.merge(nm(i) + "x" + q + "(" + has(i) + ")", 1, Integer::sum);
        tasks.push(() -> { if (has(i) >= q) { asks = 0; return true; } R r = how.get(i); if (r == null) { fetch(new HashMap<>(Map.of(i, q - has(i)))); return false; } int k = (q - has(i) + r.n - 1) / r.n; var need = new LinkedHashMap<Item, Integer>(); for (var g : r.in) need.merge(best(g), k, Integer::sum);
            for (var n : need.entrySet()) if (has(n.getKey()) < n.getValue()) { make(n.getKey(), n.getValue()); return false; }
            if (r.type.equals("crafting")) { need.forEach((x, n) -> add(x, -n)); add(i, k * r.n); pause += Math.min(60, 8 + k); return true; }
            if (r.type.equals("smelting")) { if (has(Items.FURNACE) + 1 < 2 && i != Items.STONE) { } int coal = (k + 7) / 8; if (has(Items.COAL) < coal) { fetch(new HashMap<>(Map.of(Items.COAL, coal + 8))); return false; } add(Items.COAL, -coal); need.forEach((x, n) -> add(x, -n)); add(i, k); int f = Math.max(1, has(Items.FURNACE)); pause += 200 * ((k + f - 1) / f) + 40; return true; }
            int which = r.type.equals("press") ? 0 : r.type.equals("refine") ? 1 : 2; if (posts[which] == null) throw new IllegalStateException("нет станка для " + nm(i));
            work(which, r, i, k); return false; });
    }

    // ------------------------------------------------------------------ станки: настоящие блоки и ток
    static final BlockPos[] posts = new BlockPos[3];
    static void machine(Block b, int slot) {
        add(b.asItem(), -1); BlockPos at = home.offset(-6 + slot * 3, 0, 5); level.setBlockAndUpdate(at, b.defaultBlockState());
        if (has(Mars.COMBUSTION.get().asItem()) > 0) { add(Mars.COMBUSTION.get().asItem(), -1); gen = home.offset(-6, 0, 7); level.setBlockAndUpdate(gen, Mars.COMBUSTION.get().defaultBlockState()); }
        for (int x = -6; x <= -6 + slot * 3; x++) if (level.getBlockState(home.offset(x, 0, 6)).isAir() && has(Mars.CABLE.get().asItem()) > 0) { add(Mars.CABLE.get().asItem(), -1); level.setBlockAndUpdate(home.offset(x, 0, 6), Block.updateFromNeighbourShapes(Mars.CABLE.get().defaultBlockState(), level, home.offset(x, 0, 6))); }
        posts[slot] = at; log("станок " + nm(b.asItem()) + " стоит, кабеля осталось " + has(Mars.CABLE.get().asItem())); pause += 200;
    }
    static BlockPos gen;
    static void work(int slot, R r, Item out, int k) {
        int[] st = {0, clock, 0};
        tasks.push(() -> { var m = (Machine.Entity) level.getBlockEntity(posts[slot]); var g = (Machine.Entity) level.getBlockEntity(gen);
            if (g.items.getStackInSlot(0).getCount() < 8) { if (has(Items.COAL) < 4) { fetch(new HashMap<>(Map.of(Items.COAL, 24))); return false; } int q = Math.min(16, has(Items.COAL)); add(Items.COAL, -q); g.items.setStackInSlot(0, new ItemStack(Items.COAL, g.items.getStackInSlot(0).getCount() + q)); }
            ItemStack done = m.items.getStackInSlot(2); if (!done.isEmpty()) { add(done.getItem(), done.getCount()); st[2] += done.getCount(); m.items.setStackInSlot(2, ItemStack.EMPTY); st[1] = clock; }
            if (st[2] >= k) return true;
            if (st[0] < k && m.items.getStackInSlot(0).isEmpty()) { int part = Math.min(16, k - st[0]); st[0] += part; var need = new LinkedHashMap<Item, Integer>(); for (var x : r.in) need.merge(best(x), part, Integer::sum); int s = 0; for (var n : need.entrySet()) { if (has(n.getKey()) < n.getValue()) throw new IllegalStateException("нет " + nm(n.getKey())); add(n.getKey(), -n.getValue()); ItemStack in = m.items.getStackInSlot(s); m.items.setStackInSlot(s++, new ItemStack(n.getKey(), in.getCount() + n.getValue())); } }
            if (clock - st[1] > 6000) throw new IllegalStateException("станок " + nm(out) + " стоит: ток " + m.energy.getEnergyStored() + " генератор " + g.energy.getEnergyStored() + " вход " + m.items.getStackInSlot(0) + " " + m.items.getStackInSlot(1));
            pause += 20; return false; });
    }

    // ------------------------------------------------------------------ добыча
    static final Map<String, int[]> shafts = new HashMap<>();
    static void fetch(Map<Item, Integer> lack) {
        // что берут на поверхности и в пещерах рядом: время по нормативу
        for (var l : List.copyOf(lack.entrySet())) if (!layer.containsKey(l.getKey())) {
            Item i = l.getKey(); int q = l.getValue();
            if (i == Mars.RAW_IRIDIUM.get() || i == Mars.RAW_NICKEL.get()) { tasks.push(() -> meteor(i, has(i) + q)); return; }
            if (i == Mars.STAR_SHARD.get() || i == Mars.NAVIGATION_CORE.get() || i == Mars.DATA_CRYSTAL.get() || i == Items.LEATHER) { raid(i); return; }
            if (i == Items.POTATO || i == Items.BAKED_POTATO) { tasks.push(() -> { harvest(); pause += 200; return has(Items.POTATO) >= q; }); return; }
            double c = cost.getOrDefault(i, 1e9); if (c > 1e8) throw new IllegalStateException("не знаю, где взять " + nm(i)); add(i, q); pause += (int) (q * c * 20) + 100; return; }
        // рудный поход: слой выбираем по самому долгому дефициту
        Item top = Collections.max(lack.keySet(), Comparator.comparingDouble(i -> cost.get(i) * lack.get(i))); int[] l = layer.get(top); int place = MarsData.get(server).place;
        if (l[0] != place) throw new IllegalStateException("на теле " + place + " нет " + nm(top) + " x" + lack.get(top));
        trip(l[1], lack);
    }
    static ItemStack tool() { Item[] order = {it("phobosite_pickaxe"), it("titanium_pickaxe"), Items.IRON_PICKAXE, Items.STONE_PICKAXE}; for (Item i : order) if (has(i) > 0) { add(i, -1); return new ItemStack(i); } return ItemStack.EMPTY; }
    static ItemStack strong() { for (Item i : new Item[]{it("phobosite_pickaxe"), it("titanium_pickaxe"), Items.IRON_PICKAXE}) if (has(i) > 0) { add(i, -1); return new ItemStack(i); } return ItemStack.EMPTY; }
    static ItemStack kept = ItemStack.EMPTY;
    static BlockPos hearth() { return MarsData.get(server).place == 0 ? home : Flight.base(MarsData.get(server)).offset(0, 3, 0); }
    static void trip(int y, Map<Item, Integer> lack) {
        ServerLevel l = (ServerLevel) bot.level(); int place = MarsData.get(server).place; BlockPos h = hearth(); trips++;
        boolean deep = y <= 20 || place > 0; if (deep && kept.is(Items.STONE_PICKAXE)) { add(Items.STONE_PICKAXE, 1); kept = ItemStack.EMPTY; }
        if (kept.isEmpty()) kept = deep ? strong() : tool();
        if (kept.isEmpty()) { trips--;
            if (has(Items.COAL) >= 2) for (Item c : List.of(it("titanium_pickaxe"), Items.IRON_PICKAXE)) if (deficit(new HashMap<>(Map.of(c, 1))).values().stream().allMatch(v -> v <= 0)) { make(c, 1); return; }
            if (deep) { if (has(Items.COAL) < 8) fetch(new HashMap<>(Map.of(Items.COAL, 24))); else fetch(new HashMap<>(Map.of(Items.RAW_IRON, 12))); return; }
            make(Items.STONE_PICKAXE, 1); return; }
        bot.getInventory().items.clear(); bot.setItemInHand(InteractionHand.MAIN_HAND, kept); bot.getInventory().selected = 0; bot.getInventory().setItem(0, kept);
        ItemStack spare = deep ? strong() : tool(); if (!spare.isEmpty()) bot.getInventory().setItem(1, spare); for (Item s : List.of(it("titanium_sword"), Items.IRON_SWORD)) if (has(s) > 0) { bot.getInventory().setItem(2, new ItemStack(s)); break; }
        int take = Math.min(16, has(Mars.CANISTER.get())); if (take > 0) { add(Mars.CANISTER.get(), -take); bot.getInventory().setItem(3, new ItemStack(Mars.CANISTER.get(), take)); }
        String key = place + ":" + y; int[] s = shafts.computeIfAbsent(key, k -> new int[]{0, 0, 0, 0}); // ступеней, метров
        int dir = shafts.size() % 2 == 0 ? 1 : -1; int lane = (int) (y * 3 + 200) % 5; BlockPos mouth = h.offset(-14, 0, -20 - lane * 9); int surface = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mouth.getX(), mouth.getZ());
        int[] st = {0}; List<BlockPos> dig = new ArrayList<>(); var before = new HashMap<Item, Integer>(); int began = clock;
        int depth = Math.max(0, surface - y); pause += (int) (h.distManhattan(mouth) / 4.3 * 20) + (int) ((Math.min(s[0], depth) * 1.5 + s[1] % 100) / 4.3 * 20);
        tasks.push(() -> {
            // конец похода: всего хватает, полные карманы, нет воздуха или кирки
            ItemStack zero = bot.getInventory().getItem(0); if (!zero.isEmpty() && !(zero.getItem() instanceof PickaxeItem)) { bot.getInventory().setItem(0, ItemStack.EMPTY); add(zero.getItem(), zero.getCount()); } boolean pick = bot.getInventory().getItem(0).isEmpty(); if (pick && !bot.getInventory().getItem(1).isEmpty()) { bot.getInventory().setItem(0, bot.getInventory().getItem(1)); bot.getInventory().setItem(1, ItemStack.EMPTY); pick = false; picks++; }
            boolean air = bot.getData(Mars.AIR.get()) < 1300 + s[1] % 100 * 5 && carry(Mars.CANISTER.get()) == 0, full = bot.getInventory().getFreeSlot() < 0, enough = lack.entrySet().stream().allMatch(q -> !layer.containsKey(q.getKey()) || layer.get(q.getKey())[1] != y || carry(q.getKey()) >= q.getValue());
            if (pick || air || full || enough) { if (pick) picks++; kept = bot.getInventory().getItem(0); bot.getInventory().setItem(0, ItemStack.EMPTY); if (carry(Mars.CANISTER.get()) == 0 && has(Mars.CANISTER.get()) == 0 && air) { }
                int back = (int) ((s[1] % 100 + depth * 1.5 + 30) / 4.3 * 20); pause += back; var got = new TreeMap<String, Integer>(); tasks.push(() -> { bot.moveTo(h.getX() + .5, h.getY() + .1, h.getZ() + 1.5); for (int q = 0; q < 36; q++) { ItemStack x = bot.getInventory().removeItemNoUpdate(q); if (!x.isEmpty() && !(x.getItem() instanceof SwordItem)) { add(x.getItem(), x.getCount()); if (nm(x.getItem()).contains("raw") || List.of("coal", "redstone", "sulfur", "helium_crystal", "diamond", "deimos_crystal", "mars_ice").contains(nm(x.getItem()))) got.merge(nm(x.getItem()), x.getCount(), Integer::sum); } } if (trips % 4 == 1 || (clock - began) > 24000) log("поход " + trips + " y" + y + " воздух " + bot.getData(Mars.AIR.get()) + "/" + Oxygen.capacity(bot) + " " + (clock - began) / 1200 + " мин: " + got + (air2[0] ? " (кончился воздух)" : "") + " штольня " + s[1] + " м"); harvest(); pause += 100; tasks.remove(tasks.peek()); return true; }); air2[0] = air; ended = true; return true; }
            if (dig.isEmpty()) {
                if (s[0] < depth) { BlockPos a = mouth.offset(-s[0] % 24 * 1, 0, 0).atY(surface - s[0]); int turn = s[0] / 24 % 2 == 0 ? s[0] % 24 : 23 - s[0] % 24; a = new BlockPos(mouth.getX() - turn, surface - s[0], mouth.getZ() - s[0] / 24 * 2); dig.add(a.above(2)); dig.add(a.above()); dig.add(a); s[0]++; }
                else { int row = s[1] / 100, col = row % 2 == 0 ? s[1] % 100 : 99 - s[1] % 100; BlockPos a = new BlockPos(mouth.getX() - 26 + dir * col, y, mouth.getZ() - 14 - row * 4); dig.add(a.above()); dig.add(a); s[1]++; meters++; }
            }
            BlockPos at = dig.remove(0); BlockState b = l.getBlockState(at); bot.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5); pause += 2;
            if (!b.getFluidState().isEmpty()) { l.setBlock(at, Mars.COBBLE.get().defaultBlockState(), 2); pause += 8; }
            else if (!b.isAir() && b.getDestroySpeed(l, at) >= 0) { bot.setOnGround(true); float p = b.getDestroyProgress(bot, l, at); int need = p <= 0 ? 200 : (int) Math.ceil(1 / p); if (dug % 150 == 0) log("блок " + BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath() + " кирка " + bot.getMainHandItem() + " " + bot.getMainHandItem().getDamageValue() + " тиков " + need); pause += need; { ItemStack tl = bot.getMainHandItem(); var ds = bot.hasCorrectToolForDrops(b) ? Block.getDrops(b, l, at, l.getBlockEntity(at), bot, tl) : List.<ItemStack>of(); l.setBlock(at, Blocks.AIR.defaultBlockState(), 2); if (!tl.isEmpty()) tl.hurtAndBreak(1, bot, EquipmentSlot.MAINHAND); dug++; for (ItemStack x : ds) if (!junk(x) || carry(x.getItem()) <= 64) bot.getInventory().add(x); } }
            // руда, показавшаяся в стенах, выбирается вся
            for (Direction d : Direction.values()) { BlockPos n = at.relative(d); if (!dig.contains(n) && ore(l.getBlockState(n))) dig.add(0, n.immutable()); }
            return false; });
    }
    static final boolean[] air2 = {false}; static boolean ended;
    static boolean junk(ItemStack x) { String n = nm(x.getItem()); return n.contains("cobble") || n.contains("stone") || n.contains("basalt") || n.contains("regolith") || n.contains("slate") || n.contains("chondrite") || n.contains("sand"); }
    static boolean ore(BlockState b) { String n = BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath(); return n.endsWith("_ore") || n.equals("mars_ice") && has(Mars.ICE.get().asItem()) < 40; }
    /** Метеорит падает сам; ждём и вынимаем то, что упало рядом. */
    static int since; static boolean meteor(Item i, int want) {
        if (has(i) >= want) return true; doing = "метеориты ради " + nm(i); bot.moveTo(home.getX() + .5, home.getY() + .1, home.getZ() + 1.5); harvest(); pause += 200; int r = 100; int got = 0;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) { BlockPos c = home.offset(x, 0, z); if (!level.isLoaded(c)) continue; int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, c.getX(), c.getZ()); for (int y = top; y > top - 7; y--) { BlockState b = level.getBlockState(c.atY(y)); if (b.is(Mars.IRIDIUM_ORE.get())) { add(Mars.RAW_IRIDIUM.get(), 1); got++; pause += 60; } else if (b.is(Mars.METEORITE.get())) { add(Mars.RAW_NICKEL.get(), 1); pause += 40; } else continue; level.setBlock(c.atY(y), Blocks.AIR.defaultBlockState(), 2); } }
        if (got > 0) log("метеорит дал иридия " + got + ", всего " + has(Mars.RAW_IRIDIUM.get())); return false; }

    // ------------------------------------------------------------------ грядки у пульта: там аварийный воздух
    static final List<BlockPos> beds = new ArrayList<>();
    static void farm() { run("грядки", () -> { int n = has(Mars.HYDROPONIC.get().asItem()); for (int k = 0; k < n; k++) { BlockPos at = home.offset(1 + k % 4, -1, 2 + k / 4 * 2); level.setBlockAndUpdate(at, Mars.HYDROPONIC.get().defaultBlockState()); if (has(Items.POTATO) > 0) { add(Items.POTATO, -1); level.setBlockAndUpdate(at.above(), Blocks.POTATOES.defaultBlockState()); beds.add(at.above()); } } add(Mars.HYDROPONIC.get().asItem(), -n); log("грядок " + n); pause += 200; return true; }); }
    static int crop; static void harvest() { for (BlockPos p : beds) { BlockState b = level.getBlockState(p); if (b.getBlock() instanceof CropBlock c && c.isMaxAge(b)) { int q = 0; for (ItemStack x : Block.getDrops(b, level, p, null)) if (x.is(Items.POTATO)) q += x.getCount(); add(Items.POTATO, q - 1); crop += q - 1; level.setBlockAndUpdate(p, Blocks.POTATOES.defaultBlockState()); pause += 10; } } }

    // ------------------------------------------------------------------ ракета
    static void stage(int n) {
        var want = new LinkedHashMap<Item, Integer>(); for (var q : Rocket.STAGES.get(n)) want.put(q.icon().get().getItem(), q.count()); if (n == 2) { want.remove(Mars.METHANE_CELL.get()); want.put(Mars.FUEL_CELL.get(), 16); }
        goal("детали этапа " + (n + 1), want);
        run("этап " + (n + 1), () -> { BlockPos base = Flight.base(MarsData.get(server)); bot.getInventory().items.clear(); want.forEach((i, q) -> { add(i, -q); for (int left = q; left > 0; ) { int part = Math.min(left, new ItemStack(i).getMaxStackSize()); bot.getInventory().add(new ItemStack(i, part)); left -= part; } }); bot.moveTo(base.getX() - .5, base.getY() + 3, base.getZ() + .5); AssemblyTable.assemble(bot, base.offset(0, 3, -2), 0); log("сдано, осталось в карманах " + bot.getInventory().items.stream().filter(x -> !x.isEmpty()).toList()); return true; });
        waitUntil("ракета, этап " + (n + 1), () -> MarsData.get(server).stage > n);
    }
    static void dungeon() { goal("навигационное ядро", Map.of(Mars.NAVIGATION_CORE.get(), 1)); }
    static final Set<BlockPos> raided = new HashSet<>();
    /** Дорога пешком и сундуки настоящие; бой и поиск комнат - надбавка по времени. */
    static void raid(Item why) {
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE); String[] names = why == Mars.NAVIGATION_CORE.get() || why == Mars.STAR_SHARD.get() ? new String[]{"ancient_base"} : new String[]{"mine", "catacombs", "ancient_base"};
        for (String n : names) { var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(reg.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, Mars.id(n)))), home, 100, false); if (hit == null || !raided.add(hit.getFirst())) continue; var start = level.getChunk(hit.getFirst()).getStartForStructure(reg.get(Mars.id(n))); var box = start.getBoundingBox(); double far = Math.sqrt(hit.getFirst().distSqr(home)); int chests = 0, before = has(why);
            for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) for (var be : List.copyOf(level.getChunk(x, z).getBlockEntities().values())) if (be instanceof net.minecraft.world.RandomizableContainer && box.isInside(be.getBlockPos())) { loot(be.getBlockPos(), 0); chests++; }
            pause += (int) (far * 2 / 4.3 * 20) + 1200 * 12; log("поход в " + n + ": " + (int) far + " блоков, сундуков " + chests + ", " + nm(why) + " +" + (has(why) - before) + ", осколков " + has(Mars.STAR_SHARD.get()) + ", кристаллов данных " + has(Mars.DATA_CRYSTAL.get()) + ", титана " + has(Mars.INGOT.get())); return; }
        throw new IllegalStateException("нет построек ради " + nm(why));
    }
    static final int[] AIM = {0, 110, 60};
    static void fly(int to) {
        run("полёт " + to, () -> { BlockPos b = Flight.base(MarsData.get(server)); var d = MarsData.get(server); bot.getInventory().items.clear();
            if (d.place == 0 && Math.min(d.air, Math.min(d.food, d.fuel)) < Flight.need(0, to)) { log("нужна заправка " + d.air + " " + d.food + " " + d.fuel); }
            bot.moveTo(b.getX() - .5, b.getY() + 3, b.getZ() + .5); if (to > 0) make(Mars.CANISTER.get(), 16); return true; });
        run("старт " + to, () -> { BlockPos b = Flight.base(MarsData.get(server)); bot.moveTo(b.getX() - .5, b.getY() + 3, b.getZ() + .5); Flight.launch(bot, to); log("старт на " + Space.NAMES.get(to) + " идёт: " + (MarsData.get(server).flight > 0)); return true; });
        waitUntil("прилёт " + to, () -> MarsData.get(server).flight == 0 && MarsData.get(server).place == to);
        if (to > 0) { goal("добыча на " + Space.NAMES.get(to), to == 1 ? Map.of(Mars.RAW_PHOBOSITE.get(), 100) : Map.of(Mars.DEIMOS_CRYSTAL.get(), 62)); run("запасы", () -> { var d = MarsData.get(server); log("запасы ракеты " + d.air + " " + d.food + " " + d.fuel); return true; }); }
    }
}
