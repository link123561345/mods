package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Rules;
import dev.holyalt.pocketsun.mars.Space;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Сеть баз: четыре вкладки - базы, рейсы, контракты и правила. */
public final class HubScreen extends Screen {
    private static final String[] TABS = {"bases", "routes", "contracts", "rules"};
    private static final int ROW = 38, TOP = 34;
    private static int tab;
    private MarsNetwork.HubState state;
    private int age, w, h, x, y;
    private float scroll, aim;
    private long at = net.minecraft.Util.getNanos();
    private final float[] in = new float[4];
    /** Кнопки строк рисуются вместе со списком: место, цвет, подпись и действие. */
    private record Spot(float x, float y, float w, float h, Runnable act) {
    }

    private final List<Spot> spots = new ArrayList<>();

    private HubScreen(MarsNetwork.HubState state) {
        super(Component.translatable("pocketsun.hub.title"));
        this.state = state;
    }

    public static void accept(MarsNetwork.HubState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof HubScreen screen) {
            screen.state = state;
            screen.at = net.minecraft.Util.getNanos();
        } else if (state.open()) mc.setScreen(new HubScreen(state));
    }

    /** Для проверки: открыть нужную вкладку. */
    static void show(int to) {
        tab = to;
    }

    @Override
    protected void init() {
        w = Math.min(width - 12, 430);
        h = Math.min(height - 12, 240);
        x = (width - w) / 2;
        y = (height - h) / 2;
    }

    @Override
    public void tick() {
        if (++age % 20 == 0) act(0, 0, 0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private static void act(int kind, int a, int b) {
        PacketDistributor.sendToServer(new MarsNetwork.HubAct(kind, a, b));
    }

    private float side() {
        return (w - 20) / 4f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY >= y + 10 && mouseY < y + 27) for (int i = 0; i < 4; i++) if (mouseX >= x + 10 + i * side() && mouseX < x + 10 + (i + 1) * side() - 3) {
            tab = i;
            scroll = aim = 0;
            in[i] = 0;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.3f));
            return true;
        }
        if (mouseY > y + TOP && mouseY < y + h - 8) for (Spot spot : spots) if (mouseX >= spot.x && mouseX < spot.x + spot.w && mouseY >= spot.y && mouseY < spot.y + spot.h) {
            spot.act.run();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.5f));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        aim -= (float) dy * 26;
        return true;
    }

    private static String clock(int seconds) {
        seconds = Math.max(0, seconds);
        return seconds >= 3600 ? String.format("%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60) : String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    /** Кнопка внутри списка. */
    private void button(GuiGraphics g, float bx, float by, float bw, Component text, int tone, boolean on, int mouseX, int mouseY, Runnable act) {
        boolean hot = on && mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + 14;
        Glass.panel(g, bx, by, bw, 14, 6, hot ? 0.9f : 0, on ? 0xE0000000 | (tone >> 16 & 255) / 6 << 16 | (tone >> 8 & 255) / 6 << 8 | (tone & 255) / 5 : 0x9010161E, on ? tone : 0xFF3A4652);
        Component small = Glass.small(text);
        float wide = font.width(small), k = Math.min(1, (bw - 6) / Math.max(1, wide));
        Glass.fit(g, small, bx + (bw - wide * k) / 2, by + 4, bw - 6, on ? Glass.WHITE : 0xFF5E6C7A);
        if (on) spots.add(new Spot(bx, by, bw, 14, act));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        spots.clear();
        Glass.panel(g, x, y, w, h, 11, 0.3f);
        CompoundTag tag = state.tag();
        ListTag contracts = tag.getList("contracts", Tag.TAG_COMPOUND), sites = tag.getList("sites", Tag.TAG_COMPOUND);
        for (int i = 0; i < 4; i++) {
            in[i] += ((i == tab ? 1 : 0) - in[i]) * 0.22f;
            float tx = x + 10 + i * side(), tw = side() - 3;
            boolean hot = mouseX >= tx && mouseX < tx + tw && mouseY >= y + 10 && mouseY < y + 27;
            Glass.panel(g, tx, y + 10, tw, 17, 7, in[i] * 0.8f + (hot ? 0.2f : 0), i == tab ? 0xE0183246 : 0xA0101A26, i == tab ? Glass.CYAN : 0xFF2F5468);
            Glass.centre(g, Glass.small(Component.translatable("pocketsun.hub.tab." + TABS[i])), tx + tw / 2, y + 15, i == tab ? 0xFFFFFFFF : Glass.WHITE);
            // точка на вкладке: тревога на базе или готовый контракт
            boolean mark = i == 0 && sites.stream().anyMatch(t -> now((CompoundTag) t, 4) > 0) || i == 2 && contracts.stream().anyMatch(t -> ((CompoundTag) t).getBoolean("done"));
            if (mark) Glass.glow(g, tx + tw - 8, y + 18.5f, 4 + Mth.sin(age * 0.3f), i == 0 ? Glass.RED : Glass.GREEN);
        }
        int rows = tab == 0 ? sites.size() : tab == 1 ? tag.getList("docks", Tag.TAG_COMPOUND).size() : tab == 2 ? contracts.size() : 0;
        aim = Mth.clamp(aim, 0, Math.max(0, rows * ROW + (tab == 2 ? 14 : 0) - (h - TOP - 12)));
        scroll += (aim - scroll) * 0.35f;
        g.enableScissor(x + 4, y + TOP - 2, x + w - 4, y + h - 7);
        if (tab == 0) bases(g, sites);
        else if (tab == 1) routes(g, tag.getList("docks", Tag.TAG_COMPOUND), mouseX, mouseY);
        else if (tab == 2) contracts(g, contracts, mouseX, mouseY);
        else rules(g, mouseX, mouseY);
        g.disableScissor();
    }

    private void empty(GuiGraphics g, String key) {
        Glass.block(g, Glass.small(Component.translatable(key)), x + 24, y + TOP + 26, w - 48, 11, y + h - 10, Glass.DIM);
    }

    private static int now(CompoundTag site, int i) {
        int[] now = site.getIntArray("now");
        return now.length > i ? now[i] : 0;
    }

    private static int place(CompoundTag t) {
        return Mth.clamp(t.getInt("place"), 0, Space.NAMES.size() - 1);
    }

    private void world(GuiGraphics g, float px, float py, int place) {
        Glass.glow(g, px, py, 9, CargoScreen.tone(place));
        Glass.glow(g, px, py, 5, CargoScreen.tone(place));
    }

    /** Строка списка: рамка, которая светится по делу. */
    private float row(GuiGraphics g, int i, float extra, float glow, int edge) {
        float ry = y + TOP + extra + i * ROW - scroll;
        Glass.panel(g, x + 10, ry, w - 20, ROW - 4, 7, glow, 0xA0101A26, edge);
        return ry;
    }

    private void bases(GuiGraphics g, ListTag sites) {
        if (sites.isEmpty()) empty(g, "pocketsun.hub.none");
        for (int i = 0; i < sites.size(); i++) {
            CompoundTag site = sites.getCompound(i);
            int alarm = now(site, 4), ago = site.getInt("ago"), charge = now(site, 1), flow = now(site, 2), heat = now(site, 3);
            boolean live = site.getBoolean("live"), sealed = site.getBoolean("sealed");
            float ry = row(g, i, 0, alarm > 0 ? 0.5f + 0.4f * Mth.sin(age * 0.25f) : 0, alarm > 0 ? Glass.RED : 0xFF2F5468);
            world(g, x + 25, ry + 17, place(site));
            Component name = Component.Serializer.fromJson(site.getString("title"), minecraft.level.registryAccess());
            Glass.fit(g, Glass.text(name == null ? Component.empty() : name), x + 40, ry + 5, w * 0.36f, Glass.WHITE);
            Component under = ago < 0 ? Component.translatable("pocketsun.hub.never") : live ? Component.translatable(alarm > 0 ? "pocketsun.hub.alarm." + alarm : "pocketsun.hub.fine") : Component.translatable("pocketsun.hub.ago", clock(ago));
            Glass.fit(g, Glass.small(under), x + 40, ry + 19, w * 0.36f, alarm > 0 ? Glass.RED : live ? Glass.GREEN : Glass.DIM);
            if (ago < 0) continue;
            float cx = x + 46 + w * 0.36f, step = (w - 66 - w * 0.36f) / 3;
            Glass.write(g, Glass.small(Component.translatable("pocketsun.hub.air")), cx, ry + 5, Glass.DIM);
            Glass.fit(g, Glass.small(sealed ? Component.literal(clock(now(site, 0))) : Component.translatable("pocketsun.hub.open_air")), cx, ry + 16, step - 6, sealed && now(site, 0) > 120 ? Glass.CYAN : Glass.RED);
            Glass.write(g, Glass.small(Component.translatable("pocketsun.hub.power")), cx + step, ry + 5, Glass.DIM);
            Glass.write(g, Glass.small(Component.literal(charge + "%  " + (flow >= 0 ? "+" : "") + flow)), cx + step, ry + 16, charge < 10 && flow < 0 ? Glass.RED : flow < 0 ? Glass.AMBER : Glass.GREEN);
            Glass.bar(g, cx + step, ry + 26, step - 10, 3, charge / 100f, charge < 10 ? Glass.RED : Glass.CYAN);
            Glass.write(g, Glass.small(Component.translatable("pocketsun.hub.heat")), cx + step * 2, ry + 5, Glass.DIM);
            Glass.write(g, Glass.small(Component.literal((heat > 0 ? "+" : "") + heat + " °C")), cx + step * 2, ry + 16, heat > 90 ? Glass.AMBER : heat < -120 ? 0xFF80C8FF : Glass.WHITE);
        }
    }

    private static Component dock(CompoundTag dock) {
        return dock.getString("name").isEmpty() ? Component.translatable("pocketsun.body." + Space.NAMES.get(place(dock))).append(" " + dock.getInt("n")) : Component.literal(dock.getString("name"));
    }

    private void routes(GuiGraphics g, ListTag docks, int mouseX, int mouseY) {
        if (docks.isEmpty()) empty(g, "pocketsun.hub.nodocks");
        int since = (int) ((net.minecraft.Util.getNanos() - at) / 1000000000L);
        for (int i = 0; i < docks.size(); i++) {
            CompoundTag dock = docks.getCompound(i), to = null;
            for (Tag each : docks) if (((CompoundTag) each).getInt("id") == dock.getInt("target")) to = (CompoundTag) each;
            int id = dock.getInt("id"), every = dock.getInt("every"), eta = dock.getInt("eta");
            boolean ship = dock.getBoolean("ship");
            float ry = row(g, i, 0, every > 0 ? 0.25f : 0, every > 0 ? Glass.GREEN : 0xFF2F5468);
            world(g, x + 25, ry + 17, place(dock));
            Glass.fit(g, Glass.text(dock(dock)), x + 40, ry + 5, w * 0.27f, Glass.WHITE);
            Component under = eta >= 0 ? Component.translatable("pocketsun.cargo.row.eta", clock(eta - since)) : ship ? Component.translatable("pocketsun.hub.load", dock.getInt("filled"), dock.getInt("fuel")) : Component.translatable("pocketsun.hub.noship");
            Glass.fit(g, Glass.small(under), x + 40, ry + 19, w * 0.27f, eta >= 0 ? Glass.CYAN : ship ? Glass.GREEN : Glass.DIM);
            float bx = x + 46 + w * 0.27f, room = w - 60 - w * 0.27f, a = room * 0.40f, b = room * 0.33f, c = room * 0.27f;
            button(g, bx, ry + 4, a - 4, to == null ? Component.translatable("pocketsun.hub.notarget") : Component.literal("→ ").append(dock(to)), Glass.CYAN, docks.size() > 1, mouseX, mouseY, () -> act(1, id, 0));
            button(g, bx + a, ry + 4, b - 4, every == 0 ? Component.translatable("pocketsun.hub.every.off") : Component.translatable("pocketsun.hub.every", every), Glass.GREEN, ship, mouseX, mouseY, () -> act(2, id, 0));
            String why = dock.getString("why");
            button(g, bx + a + b, ry + 4, c, Component.translatable("pocketsun.hub.go"), Glass.AMBER, ship && why.isEmpty(), mouseX, mouseY, () -> act(3, id, 0));
            Component note = ship && !why.isEmpty() ? Component.translatable(why) : every > 0 && ship ? Component.translatable("pocketsun.hub.next", clock(dock.getInt("wait") - since)) : dock.getBoolean("shuttle") ? Component.translatable("pocketsun.cargo.shuttle.on") : Component.empty();
            Glass.fit(g, Glass.small(note), bx + 2, ry + 23, room - 4, ship && !why.isEmpty() ? Glass.RED : Glass.DIM);
        }
    }

    private static ItemStack stack(String id) {
        return id.isEmpty() ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    private void contracts(GuiGraphics g, ListTag contracts, int mouseX, int mouseY) {
        CompoundTag tag = state.tag();
        float head = y + TOP - scroll;
        Glass.write(g, Glass.small(Component.translatable("pocketsun.contract.trust", tag.getInt("trust"), Math.min(10, tag.getInt("trust")) * 5)), x + 14, head + 1, Glass.AMBER);
        Component fresh = Glass.small(Component.translatable("pocketsun.contract.fresh", clock(tag.getInt("fresh"))));
        Glass.write(g, fresh, x + w - 14 - font.width(fresh), head + 1, Glass.DIM);
        for (int i = 0; i < contracts.size(); i++) {
            CompoundTag c = contracts.getCompound(i);
            int[] is = c.getIntArray("is");
            if (is.length != 5) continue;
            int id = c.getInt("id"), kind = is[0], place = Mth.clamp(is[1], 0, Space.NAMES.size() - 1), need = is[2], have = is[3];
            boolean taken = c.getBoolean("taken"), done = c.getBoolean("done");
            float ry = row(g, i, 13, done ? 0.6f : taken ? 0.25f : 0, done ? Glass.GREEN : taken ? Glass.CYAN : 0xFF2F5468);
            ItemStack wanted = stack(c.getString("item")), prize = stack(c.getString("prize"));
            if (wanted.isEmpty()) world(g, x + 25, ry + 17, place);
            else g.renderItem(wanted, x + 17, (int) ry + 9);
            Component what = switch (kind) {
                case 0 -> Component.translatable("pocketsun.contract.bring", wanted.getHoverName(), need);
                case 1 -> Component.translatable("pocketsun.contract.beacon");
                case 2 -> Component.translatable("pocketsun.contract.endure." + Space.NAMES.get(place), need);
                default -> Component.translatable("pocketsun.contract.freight", need);
            };
            float wide = w * 0.46f;
            Glass.fit(g, Glass.text(what), x + 42, ry + 5, wide, Glass.WHITE);
            Component under = Component.translatable("pocketsun.body." + Space.NAMES.get(place));
            if (kind == 1 && c.contains("at") && taken) {
                BlockPos pos = BlockPos.of(c.getLong("at"));
                under = under.copy().append("  X " + pos.getX() + "  Z " + pos.getZ());
            } else if (taken && need > 1 && !done) under = under.copy().append("  " + have + "/" + need);
            Glass.fit(g, Glass.small(under), x + 42, ry + 19, wide, CargoScreen.tone(place));
            float px = x + 48 + wide;
            Glass.write(g, Glass.small(Component.translatable("pocketsun.contract.prize")), px, ry + 3, Glass.DIM);
            ItemStack shown = prize.copyWithCount(is[4]);
            g.renderItem(shown, (int) px, (int) ry + 13);
            g.renderItemDecorations(font, shown, (int) px, (int) ry + 13);
            if (mouseX >= px && mouseX < px + 16 && mouseY >= ry + 13 && mouseY < ry + 29) tip = prize;
            float bx = px + 48, bw = x + w - 16 - bx;
            boolean hand = kind == 0 && !done;
            button(g, bx, ry + (taken && !done ? 3 : 10), bw, Component.translatable(done ? "pocketsun.contract.claim" : !taken ? "pocketsun.contract.take" : hand ? "pocketsun.contract.give" : "pocketsun.contract.going"), done ? Glass.GREEN : Glass.CYAN, done || !taken || hand, mouseX, mouseY, () -> act(4, id, 0));
            if (taken && !done) button(g, bx, ry + 18, bw, Component.translatable("pocketsun.contract.drop"), Glass.RED, true, mouseX, mouseY, () -> act(5, id, 0));
        }
    }

    private ItemStack tip = ItemStack.EMPTY;

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        tip = ItemStack.EMPTY;
        super.render(g, mouseX, mouseY, partial);
        if (!tip.isEmpty()) g.renderTooltip(font, tip, mouseX, mouseY);
    }

    private void rules(GuiGraphics g, int mouseX, int mouseY) {
        boolean master = state.tag().getBoolean("master");
        float ry = y + TOP + 2, third = (w - 28) / 3f;
        for (int i = 0; i < 3; i++) {
            int set = i;
            boolean on = true;
            for (int k = 0; k < 4; k++) on &= Rules.get(k) == Rules.VALUES[i][k];
            button(g, x + 14 + i * third, ry, third - 4, Component.translatable("pocketsun.rules." + Rules.SETS.get(i)), on ? Glass.GREEN : Glass.CYAN, master, mouseX, mouseY, () -> act(6, set, 0));
        }
        for (int k = 0; k < 4; k++) {
            int rule = k, value = Rules.get(k);
            float ly = ry + 24 + k * 30;
            Glass.write(g, Glass.text(Component.translatable("pocketsun.rules." + Rules.NAMES.get(k))), x + 16, ly, Glass.WHITE);
            Glass.fit(g, Glass.small(Component.translatable("pocketsun.rules." + Rules.NAMES.get(k) + ".about")), x + 16, ly + 12, w * 0.5f, Glass.DIM);
            float bx = x + w * 0.55f;
            button(g, bx, ly + 2, 20, Component.literal("-"), Glass.CYAN, master && value > 0, mouseX, mouseY, () -> act(7, rule, -10));
            Glass.bar(g, bx + 26, ly + 7, w * 0.45f - 112, 4, MenuMotion.smooth("rule" + k, value / (float) Rules.MOST, 0.8f), value > 120 ? Glass.RED : value < 80 ? Glass.GREEN : Glass.CYAN);
            Component number = Glass.text(value + "%");
            Glass.centre(g, number, x + w - 58, ly + 4, value > 120 ? Glass.RED : value < 80 ? Glass.GREEN : Glass.WHITE);
            button(g, x + w - 36, ly + 2, 20, Component.literal("+"), Glass.CYAN, master && value < Rules.MOST, mouseX, mouseY, () -> act(7, rule, 10));
        }
        Glass.block(g, Glass.small(Component.translatable(master ? "pocketsun.rules.note" : "pocketsun.rules.closed")), x + 16, (int) ry + 148, w - 32, 10, y + h - 8, Glass.DIM);
    }
}
