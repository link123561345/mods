package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Journal;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rover;
import dev.holyalt.pocketsun.mars.Space;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Журнал экспедиции: альбом мест со снимками, рекорды и список полётов. */
public final class JournalScreen extends Screen {
    private static final int SIDE = 98;
    /** Последний открытый раздел помнит сама игра, пока не закрыта. */
    private static int tab;
    private CompoundTag tag;
    private String chosen;
    private float scroll, aim;
    private int x, y, w, h, over = -1;
    private long shown = net.minecraft.Util.getNanos();

    private JournalScreen(CompoundTag tag) {
        super(Component.translatable("pocketsun.journal"));
        this.tag = tag;
    }

    public static void accept(CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        if (tag == null) return;
        if (mc.screen instanceof JournalScreen screen) screen.tag = tag;
        else mc.setScreen(new JournalScreen(tag));
    }

    /** Для проверки: открывает раздел и место. */
    void show(int tab, String place) {
        JournalScreen.tab = tab;
        chosen = place;
        scroll = aim = 0;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        w = Math.min(width - 12, 520);
        h = Math.min(height - 10, 300);
        x = (width - w) / 2;
        y = (height - h) / 2;
        if (chosen == null) return;
        int by = y + h - 28;
        addRenderableWidget(new Glass.Button(x + SIDE + 14, by, 80, 19, Component.translatable("gui.back"), Glass.CYAN, () -> turn(tab, null)));
        // переснять можно, только пока стоишь на этом месте
        Glass.Button again = new Glass.Button(x + SIDE + 102, by, 110, 19, Component.translatable("pocketsun.journal.again"), Glass.AMBER, () -> {
            Snapshots.ask(tag.getString("id"), chosen);
            onClose();
        });
        again.active = tag.getList("now", Tag.TAG_STRING).stream().anyMatch(t -> t.getAsString().equals(chosen));
        addRenderableWidget(again);
    }

    private void turn(int to, String place) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.1f, 0.6f));
        tab = to;
        chosen = place;
        shown = net.minecraft.Util.getNanos();
        rebuildWidgets();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        Snapshots.release();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        aim -= (float) dy * 34;
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && mx >= x + 8 && mx < x + SIDE) {
            int row = (int) Math.floor((my - y - 32) / row());
            if (row >= 0 && row < Journal.TABS.size() + 2) {
                scroll = aim = 0;
                turn(row, null);
                return true;
            }
        }
        if (button == 0 && chosen == null && over >= 0 && tab < Journal.TABS.size()) {
            String key = Journal.PLACES.get(tab).get(over);
            if (places().contains(key)) {
                turn(tab, key);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    /** Высота одной вкладки: все должны поместиться. */
    private int row() {
        return Math.min(24, (h - 40) / (Journal.TABS.size() + 2));
    }

    private CompoundTag places() {
        return tag.getCompound("places");
    }

    private int found(int group) {
        int n = 0;
        for (String key : Journal.PLACES.get(group)) if (places().contains(key)) n++;
        return n;
    }

    // ------------------------------------------------------------------ рисунок

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        scroll += (aim - scroll) * 0.25f;
        Glass.panel(g, x, y, w, h, 10, 0.3f);
        Glass.write(g, Glass.title(title), x + 14, y + 12, 0xFFFFE9CC);
        Component day = Glass.text(Component.translatable("pocketsun.journal.day", (int) num("days")));
        Glass.write(g, day, x + w - 14 - font.width(day), y + 11, Glass.DIM);
        for (int i = 0; i < Journal.TABS.size() + 2; i++) {
            int ty = y + 32 + i * row();
            boolean here = i == tab, hover = mouseX >= x + 8 && mouseX < x + SIDE && mouseY >= ty && mouseY < ty + row() - 3;
            boolean group = i < Journal.TABS.size();
            Glass.panel(g, x + 8, ty, SIDE - 8, row() - 3, 6, here ? 0.7f : hover ? 0.4f : 0, here ? 0xE0183246 : 0xA0101A26, here ? Glass.CYAN : 0xFF2F5468);
            Glass.write(g, Glass.small(Component.translatable("pocketsun.journal.tab." + (group ? Journal.TABS.get(i) : i == Journal.TABS.size() ? "records" : "flights"))), x + 15, ty + row() / 2f - 5.5f, here ? 0xFFFFFFFF : Glass.WHITE);
            if (group) {
                int n = found(i), all = Journal.PLACES.get(i).size();
                Component c = Glass.small(Component.literal(n + "/" + all));
                Glass.write(g, c, x + SIDE - 7 - font.width(c), ty + row() / 2f - 5, n == all ? Glass.GREEN : Glass.DIM);
            }
        }
        int gx = x + SIDE + 12, gy = y + 30, gw = w - SIDE - 24, gh = h - 40;
        over = -1;
        if (chosen != null) page(g, gx, gy, gw, gh);
        else if (tab < Journal.TABS.size()) album(g, gx, gy, gw, gh, mouseX, mouseY);
        else if (tab == Journal.TABS.size()) records(g, gx, gy, gw, gh);
        else flights(g, gx, gy, gw, gh);
    }

    private void picture(GuiGraphics g, ResourceLocation photo, float px, float py, int pw, int ph, boolean known, float glow) {
        g.fill((int) px + 1, (int) py + 1, (int) px + pw - 1, (int) py + ph - 1, 0xFF070D15);
        if (photo != null) g.blit(photo, (int) px + 1, (int) py + 1, pw - 2, ph - 2, 0, 0, 480, 270, 480, 270);
        else Glass.centre(g, Glass.title(Component.literal(known ? "…" : "?")), px + pw / 2f, py + ph / 2f - 4, known ? Glass.DIM : 0xFF34506A);
        Glass.panel(g, px, py, pw, ph, 5, glow, 0, known ? 0xFF6FA8C4 : 0xFF24405A);
    }

    private void album(GuiGraphics g, int gx, int gy, int gw, int gh, int mouseX, int mouseY) {
        List<String> keys = Journal.PLACES.get(tab);
        int cols = gw > 380 ? 4 : 3, cw = (gw - (cols - 1) * 7) / cols, ch = cw * 9 / 16, row = ch + 20, rows = (keys.size() + cols - 1) / cols;
        aim = Mth.clamp(aim, 0, Math.max(0, rows * row - gh));
        g.enableScissor(gx - 6, gy - 4, gx + gw + 6, gy + gh);
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            float px = gx + i % cols * (cw + 7), py = gy + i / cols * row - Math.round(scroll);
            if (py > gy + gh || py + row < gy) continue;
            boolean known = places().contains(key), hover = mouseX >= px && mouseX < px + cw && mouseY >= py && mouseY < py + ch + 12 && mouseY >= gy && mouseY < gy + gh;
            if (hover) over = i;
            picture(g, known ? Snapshots.photo(tag.getString("id"), key) : null, px, py, cw, ch, known, known && hover ? 1 : 0);
            Component name = Glass.small(Component.translatable(known ? "pocketsun.journal." + key : "pocketsun.journal.unknown"));
            float wide = font.width(name), fit = Math.min(1, cw / wide);
            g.pose().pushPose();
            g.pose().translate(px + cw / 2f, py + ch + 5, 0);
            g.pose().scale(fit, fit, 1);
            Glass.centre(g, name, 0, 0, known ? hover ? 0xFFFFFFFF : Glass.WHITE : 0xFF46607A);
            g.pose().popPose();
        }
        g.flush();
        g.disableScissor();
        if (rows * row > gh) Glass.bar(g, gx + gw - 40, gy + gh + 3, 40, 3, Mth.clamp((scroll + gh) / (rows * row), 0, 1), 0xFF3E7896);
    }

    private void page(GuiGraphics g, int gx, int gy, int gw, int gh) {
        CompoundTag entry = places().getCompound(chosen);
        int ph = Math.min(gh - 82, gw * 9 / 16), pw = ph * 16 / 9;
        float in = Mth.clamp((net.minecraft.Util.getNanos() - shown) / 0.35e9f, 0, 1);
        picture(g, Snapshots.photo(tag.getString("id"), chosen), gx + (gw - pw) / 2f, gy - 3, pw, ph, true, 0.5f * (1 - in));
        int ty = gy + ph + 3;
        Glass.write(g, Glass.title(Component.translatable("pocketsun.journal." + chosen)), gx, ty + 3, 0xFFFFE9CC);
        int[] at = entry.getIntArray("at");
        MutableComponent where = Component.translatable("pocketsun.body." + Space.NAMES.get(Mth.clamp(entry.getInt("place"), 0, Space.NAMES.size() - 1))).append("   ").append(Component.translatable("pocketsun.journal.day", entry.getInt("day")));
        if (at.length == 3) where.append("   " + at[0] + " " + at[1] + " " + at[2]);
        Component line = Glass.small(where);
        Glass.write(g, line, gx + gw - font.width(line), ty + 4, Glass.DIM);
        Glass.block(g, Glass.text(Component.translatable("pocketsun.journal." + chosen + ".text")), gx, ty + 20, gw, 11, y + h - 38, 0xFFC4D4E0);
    }

    private double num(String key) {
        return tag.getCompound("num").getDouble(key);
    }

    private static String far(double metres) {
        return metres < 1000 ? Component.translatable("pocketsun.journal.m", (int) metres).getString() : Component.translatable("pocketsun.journal.km", String.format(Locale.ROOT, "%.1f", metres / 1000)).getString();
    }

    private String value(String key) {
        double v = num(key);
        if (!tag.getCompound("num").contains(key)) return "–";
        return switch (key) {
            case "walk", "drive" -> far(v);
            case "fly" -> Component.translatable("pocketsun.journal.mkm", String.format(Locale.ROOT, v < 1 ? "%.3f" : "%.1f", v)).getString();
            case "outside" -> String.format("%d:%02d", (int) v / 60, (int) v % 60);
            case "high", "low" -> "Y " + (int) v;
            case "hot", "cold" -> (int) v + " °C";
            default -> String.valueOf((int) v);
        };
    }

    private static final Map<String, java.util.function.Supplier<ItemStack>> ICONS = Map.ofEntries(Map.entry("days", () -> new ItemStack(Items.CLOCK)), Map.entry("walk", () -> new ItemStack(Mars.BOOTS.get())),
            Map.entry("drive", () -> new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.NOMAD).get())), Map.entry("flights", () -> new ItemStack(Mars.COCKPIT.get())), Map.entry("fly", () -> new ItemStack(Items.SPYGLASS)),
            Map.entry("cargo", () -> new ItemStack(Mars.CARGO_ROCKET.get())), Map.entry("outside", () -> new ItemStack(Mars.HELMET.get())), Map.entry("ores", () -> new ItemStack(Items.IRON_PICKAXE)),
            Map.entry("high", () -> new ItemStack(Items.FEATHER)), Map.entry("low", () -> new ItemStack(Mars.DEPTH_CRYSTAL.get())), Map.entry("hot", () -> new ItemStack(Mars.EMBER_CLUSTER.get())), Map.entry("cold", () -> new ItemStack(Mars.ICE.get())),
            Map.entry("storms", () -> new ItemStack(Mars.STATION.get())), Map.entry("quakes", () -> new ItemStack(Mars.SEISMOGRAPH.get())), Map.entry("deaths", () -> new ItemStack(Items.SKELETON_SKULL)));

    private void records(GuiGraphics g, int gx, int gy, int gw, int gh) {
        int cw = (gw - 8) / 2, rows = (Journal.RECORDS.size() + 1) / 2, row = Math.min(27, gh / rows);
        for (int i = 0; i < Journal.RECORDS.size(); i++) {
            String key = Journal.RECORDS.get(i);
            int px = gx + i % 2 * (cw + 8), py = gy + i / 2 * row;
            Glass.panel(g, px, py, cw, row - 4, 5, 0, 0xA0142030, 0xFF2F5468);
            g.renderItem(ICONS.get(key).get(), px + 5, py + (row - 20) / 2);
            Glass.write(g, Glass.small(Component.translatable("pocketsun.journal.record." + key)), px + 26, py + (row - 11) / 2f, 0xFFB4C4D2);
            Component c = Glass.text(value(key));
            Glass.write(g, c, px + cw - 7 - font.width(c), py + (row - 11) / 2f, 0xFFFFE9CC);
        }
    }

    private void flights(GuiGraphics g, int gx, int gy, int gw, int gh) {
        ListTag list = tag.getList("flights", Tag.TAG_COMPOUND);
        if (list.isEmpty()) {
            Glass.block(g, Glass.text(Component.translatable("pocketsun.journal.no_flights")), gx, gy + 6, gw, 12, gy + gh, Glass.DIM);
            return;
        }
        aim = Mth.clamp(aim, 0, Math.max(0, list.size() * 22 - gh));
        g.enableScissor(gx - 6, gy - 4, gx + gw + 6, gy + gh);
        for (int i = 0; i < list.size(); i++) {
            float py = gy + i * 22 - Math.round(scroll);
            if (py > gy + gh || py < gy - 24) continue;
            CompoundTag f = list.getCompound(i);
            Glass.panel(g, gx, py, gw, 18, 5, 0, 0xA0142030, 0xFF2F5468);
            Glass.write(g, Glass.small(Component.translatable("pocketsun.journal.day", f.getInt("day"))), gx + 8, py + 5, Glass.DIM);
            Glass.write(g, Glass.text(Component.translatable("pocketsun.body." + Space.NAMES.get(f.getInt("from"))).append(" → ").append(Component.translatable("pocketsun.body." + Space.NAMES.get(f.getInt("to"))))), gx + 70, py + 5.5f, 0xFFFFE9CC);
            Component crew = Glass.small(Component.literal(f.getString("crew")));
            Glass.write(g, crew, gx + gw - 8 - font.width(crew), py + 5, 0xFFB4C4D2);
        }
        g.flush();
        g.disableScissor();
    }
}
