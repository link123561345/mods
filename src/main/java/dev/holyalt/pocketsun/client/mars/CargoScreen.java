package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Cargo;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Space;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

/** Пульт грузовой площадки: трюм ракеты, бак и список площадок, куда её можно отправить или откуда вызвать. */
public final class CargoScreen extends AbstractContainerScreen<Cargo.Menu> {
    private static final int LIST = 188, ROW = 28, ROWS = 5;
    private CompoundTag state = new CompoundTag();
    private int first;
    private long at = net.minecraft.Util.getNanos();
    private Glass.Button go, shuttle;

    public CargoScreen(Cargo.Menu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 316;
        imageHeight = 208;
    }

    public static void accept(CompoundTag tag) {
        if (!(Minecraft.getInstance().screen instanceof CargoScreen screen) || tag == null) return;
        screen.state = tag;
        screen.at = net.minecraft.Util.getNanos();
        screen.menu.open = tag.getBoolean("ship") && tag.getInt("phase") == 0;
        screen.refresh();
    }

    @Override
    protected void init() {
        super.init();
        go = addRenderableWidget(new Glass.Button(leftPos + LIST, topPos + imageHeight - 27, imageWidth - LIST - 10, 19, Component.translatable("pocketsun.cargo.send"), Glass.CYAN, () -> act(1, 0)));
        shuttle = addRenderableWidget(new Glass.Button(leftPos + 94, topPos + 87, 78, 18, Component.translatable("pocketsun.cargo.shuttle"), Glass.GREEN, () -> act(2, 0)));
        refresh();
    }

    private void act(int kind, int value) {
        PacketDistributor.sendToServer(new MarsNetwork.CargoAct(kind, value));
    }

    private ListTag docks() {
        return state.getList("docks", Tag.TAG_COMPOUND);
    }

    private CompoundTag target() {
        for (Tag each : docks()) if (((CompoundTag) each).getInt("id") == state.getInt("target")) return (CompoundTag) each;
        return null;
    }

    private void refresh() {
        if (go == null) return;
        CompoundTag to = target();
        go.setMessage(Component.translatable(menu.open || to == null || !to.getBoolean("ship") ? "pocketsun.cargo.send" : "pocketsun.cargo.call"));
        go.active = to != null && to.getString("why").isEmpty();
        shuttle.active = menu.open;
        shuttle.setMessage(Component.translatable(state.getBoolean("shuttle") ? "pocketsun.cargo.shuttle.on" : "pocketsun.cargo.shuttle"));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        first = Mth.clamp(first - (int) Math.signum(dy), 0, Math.max(0, docks().size() - ROWS));
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int row = (int) Math.floor((y - topPos - 26) / ROW);
        if (x >= leftPos + LIST && x < leftPos + imageWidth - 10 && row >= 0 && row < ROWS && first + row < docks().size()) {
            act(0, docks().getCompound(first + row).getInt("id"));
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.4f));
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    private static Component name(CompoundTag dock) {
        return dock.getString("name").isEmpty() ? Component.translatable("pocketsun.body." + Space.NAMES.get(Mth.clamp(dock.getInt("place"), 0, Space.NAMES.size() - 1))).append(" " + dock.getInt("n")) : Component.literal(dock.getString("name"));
    }

    private static String clock(int seconds) {
        return String.format("%d:%02d", Math.max(0, seconds) / 60, Math.max(0, seconds) % 60);
    }

    static int tone(int place) {
        return new int[]{0xFFE8804C, 0xFFB09A8A, 0xFFC8BCA8, 0xFFFFC860, 0xFFB4B0AC, 0xFF9AA4B4, 0xFFE8B890, 0xFFB8B4AC, 0xFFFFE860, 0xFFC8E4F4, 0xFFB4A898, 0xFF9C8C7C, 0xFFF0D490, 0xFFE8A048, 0xFFD8DCE0, 0xFFC8B8A4, 0xFFE8F8FF, 0xFF9CE8E8, 0xFFB8BCC4, 0xFFC8BCB0, 0xFF5C8CFF, 0xFFF0C8C0, 0xFF8C8884, 0xFFE8CCA8, 0xFFA8A0A0, 0xFFF0F4FF, 0xFFE8A078, 0xFFFFFFFF}[Mth.clamp(place, 0, 27)];
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        Glass.panel(g, x, y, imageWidth, imageHeight, 10, 0.3f);
        Glass.write(g, Glass.title(state.isEmpty() ? title : name(state)), x + 11, y + 11, 0xFFFFE9CC);
        for (Slot slot : menu.slots) {
            boolean hold = slot.index <= Cargo.SLOTS;
            int sx = x + slot.x, sy = y + slot.y;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, hold && !menu.open ? 0x40203040 : 0xFF2A4458);
            g.fill(sx, sy, sx + 16, sy + 16, hold && !menu.open ? 0x80080E16 : slot.index == Cargo.SLOTS ? 0xFF1A1610 : 0xFF0C141E);
        }
        float since = (net.minecraft.Util.getNanos() - at) / 1.0e9f;
        if (menu.open) {
            Glass.write(g, Glass.small(Component.translatable("pocketsun.cargo.fuel_slot")), x + 32, y + 87, Glass.DIM);
            CompoundTag to = target();
            if (to != null) Glass.write(g, Glass.small(Component.translatable("pocketsun.cargo.cost", to.getInt("cost"))), x + 32, y + 97, Glass.AMBER);
        } else {
            // ракеты нет: на месте трюма видно, где она
            boolean trip = state.contains("left"), coming = state.getBoolean("here");
            Component text = Component.translatable(state.isEmpty() ? "pocketsun.cargo.wait" : trip ? coming ? "pocketsun.cargo.coming" : "pocketsun.cargo.gone" : docks().stream().anyMatch(d -> ((CompoundTag) d).getBoolean("ship")) ? "pocketsun.cargo.none.call" : "pocketsun.cargo.none");
            Glass.panel(g, x + 14, y + 34, 154, 38, 7, trip ? 0.4f : 0, 0xE00B1420, trip ? Glass.CYAN : 0xFF2F5468);
            Glass.centre(g, Glass.small(text), x + 91, y + (trip ? 41 : 49), Glass.WHITE);
            if (trip) {
                float left = state.getInt("left") - since;
                Glass.centre(g, Glass.text(clock((int) Math.ceil(left))), x + 91, y + 51, Glass.CYAN);
                Glass.bar(g, x + 24, y + 64, 134, 3, Mth.clamp(1 - left / Math.max(1, state.getInt("total")), 0, 1), Glass.CYAN);
            }
        }
        Glass.write(g, Glass.small(playerInventoryTitle), x + 10, y + 112, Glass.DIM);
        // площадки
        int lw = imageWidth - LIST - 10;
        ListTag docks = docks();
        Glass.write(g, Glass.small(Component.translatable("pocketsun.cargo.docks")), x + LIST + 2, y + 13, Glass.DIM);
        if (docks.isEmpty()) Glass.block(g, Glass.small(Component.translatable("pocketsun.cargo.alone")), x + LIST + 2, y + 30, lw - 4, 10, y + 170, 0xFFB4C4D2);
        for (int i = 0; i < ROWS && first + i < docks.size(); i++) {
            CompoundTag dock = docks.getCompound(first + i);
            int ry = y + 26 + i * ROW;
            boolean mine = dock.getInt("id") == state.getInt("target"), hover = mouseX >= x + LIST && mouseX < x + LIST + lw && mouseY >= ry && mouseY < ry + ROW - 3;
            Glass.panel(g, x + LIST, ry, lw, ROW - 3, 5, mine ? 0.7f : hover ? 0.4f : 0, mine ? 0xE0183246 : 0xA0101A26, mine ? Glass.CYAN : 0xFF2F5468);
            Glass.glow(g, x + LIST + 10, ry + 12.5f, 7, tone(dock.getInt("place")));
            Glass.glow(g, x + LIST + 10, ry + 12.5f, 4, tone(dock.getInt("place")));
            Glass.write(g, Glass.small(name(dock)), x + LIST + 20, ry + 3.5f, Glass.WHITE);
            int eta = dock.getInt("eta");
            Component under = eta >= 0 ? Component.translatable("pocketsun.cargo.row.eta", clock((int) (eta - since))) : dock.getBoolean("ship") ? Component.translatable("pocketsun.cargo.row.ship") : Component.translatable("pocketsun.cargo.row.free", clock(dock.getInt("time")));
            Glass.write(g, Glass.small(under), x + LIST + 20, ry + 13, eta >= 0 ? Glass.CYAN : dock.getBoolean("ship") ? Glass.GREEN : Glass.DIM);
        }
        CompoundTag to = target();
        if (to != null && !to.getString("why").isEmpty() && menu.open) Glass.centre(g, Glass.small(Component.translatable(to.getString("why"))), x + LIST + lw / 2f, y + imageHeight - 38, Glass.RED);
    }
}
