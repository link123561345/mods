package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Outpost;
import dev.holyalt.pocketsun.mars.Rocket;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** Стапель на Марсе и пульт на самой станции: слева этапы или модули, справа чертёж и что для него нужно. */
public final class OutpostScreen extends Screen {
    private static final int LIST = 128, ROW = 25;
    private CompoundTag state;
    private int chosen, age, x, y, w, h;
    private Glass.Button act;

    private OutpostScreen(CompoundTag state) {
        super(Component.translatable(state.getBoolean("yard") ? "block.pocketsun.station_yard" : "block.pocketsun.station_console"));
        this.state = state;
        chosen = yard() ? Math.min(3, state.getInt("stage")) : 0;
        if (!yard()) for (int i = 0; i < Outpost.COSTS.size(); i++) if (!built(i)) {
            chosen = i;
            break;
        }
    }

    public static void accept(MarsNetwork.OutpostState packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof OutpostScreen screen) {
            boolean next = screen.yard() && packet.tag().getInt("stage") != screen.state.getInt("stage");
            screen.state = packet.tag();
            if (next) screen.chosen = Math.min(3, screen.state.getInt("stage"));
        } else if (packet.open()) mc.setScreen(new OutpostScreen(packet.tag()));
    }

    private boolean yard() {
        return state.getBoolean("yard");
    }

    private boolean built(int module) {
        return (state.getInt("mask") & 2 << module) != 0;
    }

    private boolean ready() {
        return yard() && state.getInt("stage") >= 4;
    }

    private List<List<Rocket.Need>> needs() {
        return yard() ? Outpost.STAGES : Outpost.COSTS;
    }

    private void send(int kind) {
        PacketDistributor.sendToServer(new MarsNetwork.OutpostAct(BlockPos.of(state.getLong("pos")), kind));
    }

    @Override
    protected void init() {
        w = Math.min(width - 12, 372);
        h = Math.min(height - 10, 222);
        x = (width - w) / 2;
        y = (height - h) / 2;
        act = addRenderableWidget(new Glass.Button(x + LIST + 18, y + h - 30, w - LIST - 32, 19, Component.empty(), 0xFFFF9A48, () -> {
            if (ready()) {
                send(2);
                onClose();
            } else send(yard() ? 1 : 10 + chosen);
        }));
    }

    @Override
    public void tick() {
        if (++age % 10 == 0) send(0);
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int i = (int) Math.floor((mouseY - y - 30) / ROW);
        if (mouseX > x + 8 && mouseX < x + LIST + 6 && i >= 0 && i < needs().size()) {
            chosen = i;
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.4f));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int have(int i) {
        int[] row = ((net.minecraft.nbt.IntArrayTag) state.getList("have", Tag.TAG_INT_ARRAY).get(chosen)).getAsIntArray();
        int given = yard() && chosen == state.getInt("stage") ? state.getIntArray("given")[i] : 0;
        return yard() && chosen < state.getInt("stage") ? 9999 : given + row[i];
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        int stage = state.getInt("stage"), mask = state.getInt("mask");
        float t = age + partial;
        Glass.panel(g, x, y, w, h, 10, 0.3f);
        Glass.write(g, Glass.text(title), x + 14, y + 11, 0xFFFFE9CC);
        for (int i = 0; i < needs().size(); i++) {
            int ry = y + 30 + i * ROW;
            boolean done = yard() ? i < stage || mask != 0 : built(i), now = yard() && i == stage && mask == 0;
            Glass.panel(g, x + 9, ry, LIST - 3, ROW - 3, 5, i == chosen ? 0.7f : 0.1f, i == chosen ? 0xC0203448 : 0x80141C28, done ? 0xFF7CF0A8 : now || !yard() ? 0xFFFFC45C : 0xFF506478);
            Component name = Component.translatable(yard() ? "pocketsun.outpost.stage." + (i + 1) : "pocketsun.outpost.module." + Outpost.MODULES.get(i + 1));
            Glass.fit(g, Glass.small(name), x + 26, ry + 7, LIST - 26, i == chosen ? Glass.WHITE : done ? 0xFFA8E8C0 : 0xFFB8CCDC);
            Glass.glow(g, x + 18, ry + 11, 3.5f + (now ? Mth.sin(t * 0.15f) : 0), done ? 0xFF7CF0A8 : now ? 0xFFFFC45C : 0xFF405468);
        }
        int px = x + LIST + 18, pw = w - LIST - 32;
        // чертёж: станция сверху, светятся готовые части
        Glass.panel(g, px, y + 30, pw, 74, 7, 0.2f, 0xD00C1826, 0xFF3C74A8);
        plan(g, px + pw / 2f, y + 67, t, mask);
        String about = yard() ? mask != 0 ? "pocketsun.outpost.flying" : ready() ? "pocketsun.outpost.ready" : "pocketsun.outpost.stage." + (chosen + 1) + ".about" : "pocketsun.outpost.module." + Outpost.MODULES.get(chosen + 1) + ".about";
        int line = Glass.block(g, Glass.small(Component.translatable(about)), px, y + 110, pw, 9, y + 134, 0xFF9CB4C8);
        List<Rocket.Need> need = needs().get(chosen);
        boolean enough = true, shown = !(yard() && (ready() || mask != 0));
        if (shown) for (int i = 0; i < 3; i++) {
            Rocket.Need n = need.get(i);
            int ry = y + 138 + i * 17, got = Math.min(n.count(), have(i));
            ItemStack icon = n.icon().get();
            enough &= got >= n.count();
            g.renderItem(icon, px + 2, ry - 4);
            Glass.fit(g, Glass.small(n.name() == null ? icon.getHoverName() : Component.translatable(n.name())), px + 22, ry, pw - 62, 0xFFD8E4F0);
            Component count = Glass.small(Component.literal(got + "/" + n.count()));
            Glass.write(g, count, px + pw - 4 - font.width(count), ry, got >= n.count() ? Glass.GREEN : 0xFFFFB090);
            Glass.bar(g, px + 22, ry + 9, pw - 26, 2, got / (float) n.count(), got >= n.count() ? 0xFF7CF0A8 : 0xFFFFA050);
        }
        boolean clear = state.getBoolean("sky") && state.getBoolean("mars");
        act.visible = !(yard() && mask != 0);
        act.active = yard() ? ready() ? clear : chosen == stage : enough && !built(chosen);
        act.setMessage(Component.translatable(yard() ? ready() ? clear ? "pocketsun.outpost.launch" : "pocketsun.outpost.sky" : chosen < stage ? "pocketsun.outpost.stands" : "pocketsun.outpost.give" : built(chosen) ? "pocketsun.outpost.stands" : "pocketsun.outpost.build"));
    }

    private void box(GuiGraphics g, float cx, float cy, float x0, float y0, float x1, float y1, boolean on, boolean pick, float t) {
        int tone = pick ? 0xFFFFC45C : on ? 0xFF7CF0C8 : 0xFF34506C;
        int a = pick ? 0x50 + (int) (0x20 * Mth.sin(t * 0.2f)) : on ? 0x50 : 0x18;
        int l = Math.round(cx + x0), r = Math.round(cx + x1), u = Math.round(cy + y0), d = Math.round(cy + y1);
        g.fill(l, u, r, d, a << 24 | tone & 0xFFFFFF);
        g.renderOutline(l, u, r - l, d - u, tone);
    }

    /** Вид сверху: коридор, боковые модули, крылья и палуба. На стапеле этапы закрашивают его слева направо. */
    private void plan(GuiGraphics g, float cx, float cy, float t, int mask) {
        boolean yard = yard();
        int stage = state.getInt("stage"), on = yard ? mask != 0 ? 1 : 0 : mask, pick = yard ? -1 : chosen + 1;
        float k = 1.55f;
        cx += 25 * k;
        if (yard) for (int i = 0; i < 4; i++) box(g, cx, cy, (-41 + i * 7) * k, -4 * k, (-34 + i * 7) * k, 4 * k, i < stage || mask != 0, i == chosen && mask == 0, t);
        else box(g, cx, cy, -41 * k, -4 * k, -13 * k, 4 * k, true, false, t);
        box(g, cx, cy, -13 * k, -2 * k, -8 * k, 2 * k, on != 0, false, t);
        box(g, cx, cy, -8 * k, -8 * k, 8 * k, 8 * k, on != 0, false, t);
        box(g, cx, cy, -24 * k, -19 * k, -16 * k, -4 * k, (on & 1 << Outpost.GARDEN) != 0, pick == Outpost.GARDEN, t);
        box(g, cx, cy, -24 * k, 4 * k, -16 * k, 19 * k, (on & 1 << Outpost.LAB) != 0, pick == Outpost.LAB, t);
        box(g, cx, cy, -38 * k, -19 * k, -30 * k, -4 * k, (on & 1 << Outpost.QUARTERS) != 0, pick == Outpost.QUARTERS, t);
        box(g, cx, cy, -40 * k, 7 * k, -28 * k, 20 * k, (on & 1 << Outpost.CUPOLA) != 0, pick == Outpost.CUPOLA, t);
        box(g, cx, cy, -58 * k, -9 * k, -41 * k, 9 * k, (on & 1 << Outpost.HANGAR) != 0, pick == Outpost.HANGAR, t);
        for (int side = -1; side <= 1; side += 2) box(g, cx, cy, -28 * k, side < 0 ? -22 * k : 4 * k, -26 * k, side < 0 ? -4 * k : 22 * k, (on & 1 << Outpost.ENERGY) != 0, pick == Outpost.ENERGY, t);
    }
}
