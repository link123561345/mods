package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.mars.Machine;
import dev.holyalt.pocketsun.mars.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Тёмная приборная панель: трубы, батарея и слоты станка. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int BAT_X = 148, BAT_Y = 22, BAT_W = 14, BAT_H = 50;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 180;
        inventoryLabelY = 85;
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 10, 7, 0xFFE4E4EA, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0xFF8B8994, false);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        Machine.Kind kind = menu.machine.kind;
        MarsUi.panel(g, x, y, imageWidth, imageHeight);
        MarsUi.inset(g, x + 6, y + 18, 164, 64);
        int energy = menu.data.get(0), progress = menu.data.get(1), total = Math.max(1, menu.data.get(2));
        float real = Math.min(1, progress / (float) total);
        // новый цикл начинается с нуля сразу, остальное перетекает
        float done = real < 0.06f ? real : MenuMotion.smooth("done", real, 0.75f);
        int accent = switch (kind) {
            case COMBUSTION -> 0xFFE8853A;
            case REFINERY -> 0xFFB090FF;
            case SOLAR -> 0xFFF8D860;
            case LAMP -> 0xFFFF7AD8;
            case SABATIER -> 0xFF6CB8FF;
            case PACKER -> 0xFFFF9CE0;
            case DRILL -> 0xFFF0A830;
            case ACID -> 0xFFC8D83C;
            case THERMO -> 0xFFE878B4;
            case WIND -> 0xFFE4F0F8;
            default -> 0xFF3CC4E8;
        };
        // трубы к батарее
        MarsUi.pipe(g, x + 122, y + 46, BAT_X - 124, false);
        MarsUi.battery(g, x + BAT_X, y + BAT_Y, BAT_W, BAT_H, MenuMotion.smooth("energy", energy * kind.unit() / (float) kind.capacity, 0.7f));
        switch (kind) {
            case SOLAR -> {
                MarsUi.box(g, x + 24, y + 28, 92, 36);
                for (int k = 0; k < 6; k++) for (int j = 0; j < 2; j++) {
                    int px = x + 28 + k * 14, py = y + 32 + j * 14;
                    g.fill(px, py, px + 12, py + 12, 0xFF1C3A78);
                    g.fill(px, py, px + 12, py + 2, 0xFF3C74C8);
                    if (menu.data.get(3) > k * 4) g.fill(px + 2, py + 4, px + 10, py + 10, 0xFF6CC0FF);
                }
            }
            case COMBUSTION -> {
                MarsUi.box(g, x + 78, y + 30, 38, 34);
                int h = (int) (28 * done);
                for (int k = 0; k < 8; k++) {
                    int flame = Math.max(0, h - (k * 7 + (int) (minecraft.level.getGameTime() / 3)) % 6);
                    g.fill(x + 81 + k * 4, y + 61 - flame, x + 85 + k * 4, y + 61, 0xFFE8853A);
                    g.fill(x + 81 + k * 4, y + 61 - flame / 2, x + 85 + k * 4, y + 61, 0xFFFFE08C);
                }
            }
            case BATTERY -> {
                // восемь ячеек наполняются по очереди
                float level = MenuMotion.smooth("energy", energy * kind.unit() / (float) kind.capacity, 0.7f) * 8;
                for (int k = 0; k < 8; k++) {
                    int px = x + 20 + k % 4 * 25, py = y + 26 + k / 4 * 22, h = (int) (14 * Math.max(0, Math.min(1, level - k)));
                    MarsUi.box(g, px, py, 21, 18);
                    g.fill(px + 2, py + 16 - h, px + 19, py + 16, 0xFF2A8CC0);
                    g.fill(px + 2, py + 16 - h, px + 6, py + 16, 0xFF7CE8FF);
                }
            }
            case LAMP -> {
                boolean on = menu.data.get(3) > 0;
                MarsUi.box(g, x + 44, y + 25, 52, 9);
                g.fill(x + 47, y + 30, x + 93, y + 32, on ? 0xFFFFB0F0 : 0xFF504D5B);
                if (on) g.fillGradient(x + 40, y + 34, x + 100, y + 62, 0x80FF7AD8, 0x10B060FF);
                for (int k = 0; k < 5; k++) {
                    int h = 6 + (int) (3 * Math.sin(minecraft.level.getGameTime() * 0.05 + k)) + k % 2 * 4;
                    g.fill(x + 47 + k * 11, y + 64 - h, x + 49 + k * 11, y + 64, 0xFF4AA850);
                    g.fill(x + 45 + k * 11, y + 63 - h, x + 51 + k * 11, y + 66 - h, 0xFF7CE070);
                }
            }
            case DRILL -> {
                boolean on = menu.data.get(3) > 0;
                int down = on ? (int) (3 + 3 * Math.sin(minecraft.level.getGameTime() * 0.3)) : 0;
                MarsUi.box(g, x + 38, y + 22, 26, 14);
                for (int k = 0; k < 6; k++) {
                    int w = 6 - k, turn = on ? (int) (minecraft.level.getGameTime() + k) % 2 : 0;
                    g.fill(x + 51 - w, y + 36 + down + k * 3, x + 51 + w, y + 38 + down + k * 3, turn == 0 ? 0xFFAEADB5 : 0xFF8B8994);
                }
                g.fill(x + 24, y + 58, x + 78, y + 66, 0xFF9C442F);
                g.fill(x + 24, y + 58, x + 78, y + 59, 0xFFD3773C);
                arrow(g, x + 80, y + 46, 20, done, accent);
            }
            case COMPRESSOR -> {
                MarsUi.pipe(g, x + 62, y + 46, 40, true);
                int press = (int) (8 * Math.abs(Math.sin(done * Math.PI * 4)));
                MarsUi.box(g, x + 74, y + 26 + press, 16, 14);
                MarsUi.box(g, x + 74, y + 56, 16, 10);
                arrow(g, x + 64, y + 46, 36, done, accent);
            }
            case SABATIER -> {
                MarsUi.pipe(g, x + 54, y + 34, 10, true);
                MarsUi.pipe(g, x + 54, y + 58, 10, true);
                // реакционная колонна: синее пламя и пузыри газа
                MarsUi.box(g, x + 64, y + 22, 16, 46);
                int h = (int) (40 * done);
                g.fill(x + 67, y + 65 - h, x + 77, y + 65, 0xFF2A60C8);
                g.fill(x + 67, y + 65 - h, x + 70, y + 65, 0xFF9CD8FF);
                if (menu.data.get(3) > 0) for (int k = 0; k < 4; k++) {
                    int up = (int) ((minecraft.level.getGameTime() * 2 + k * 11) % 40);
                    g.fill(x + 68 + k * 3 % 8, y + 63 - up, x + 70 + k * 3 % 8, y + 65 - up, 0xFFE8F8FF);
                }
                arrow(g, x + 82, y + 46, 18, done, accent);
                // бак воды справа от колонны, под стрелкой
                MarsUi.box(g, x + 83, y + 57, 38, 11);
                int water = (int) (34 * MenuMotion.smooth("water", menu.data.get(4) / 8000f, 0.8f));
                g.fill(x + 85, y + 59, x + 85 + water, y + 66, 0xFF2F74E0);
                g.fill(x + 85, y + 59, x + 85 + water, y + 61, 0xFF8CC8FF);
            }
            case PACKER -> {
                MarsUi.pipe(g, x + 54, y + 34, 10, true);
                MarsUi.pipe(g, x + 54, y + 58, 10, true);
                // стержень наполняется кристаллами, сверху ходит пресс
                MarsUi.box(g, x + 64, y + 22, 20, 46);
                boolean on = menu.data.get(3) > 0;
                int h = (int) (26 * done), press = on ? (int) (4 * Math.abs(Math.sin(minecraft.level.getGameTime() * 0.25))) : 0;
                g.fill(x + 69, y + 36, x + 79, y + 65, 0xFF3F5078);
                g.fill(x + 70, y + 64 - h, x + 78, y + 64, 0xFFA83C9C);
                g.fill(x + 70, y + 64 - h, x + 73, y + 64, 0xFFFFB4EC);
                g.fill(x + 70, y + 25, x + 78, y + 31 + press, 0xFFAEADB5);
                g.fill(x + 68, y + 30 + press, x + 80, y + 33 + press, 0xFFF4F4FA);
                arrow(g, x + 86, y + 46, 15, done, accent);
            }
            case REFINERY -> {
                MarsUi.pipe(g, x + 54, y + 34, 10, true);
                MarsUi.pipe(g, x + 54, y + 58, 10, true);
                MarsUi.box(g, x + 64, y + 26, 20, 42);
                int h = (int) (36 * done);
                g.fill(x + 67, y + 65 - h, x + 81, y + 65, 0xFF8260E4);
                g.fill(x + 67, y + 65 - h, x + 71, y + 65, 0xFFDCC8FF);
                arrow(g, x + 86, y + 46, 15, done, accent);
            }
            case WIND -> {
                // ротор сверху: лопасти бегут по кругу
                MarsUi.box(g, x + 22, y + 24, 96, 42);
                float turn = Breeze.angle(partial) * 0.0175f, on = menu.data.get(3) > 0 ? 1 : 0;
                for (int k = 0; k < 4; k++) {
                    float a = turn * on + k * (float) Math.PI / 2, depth = (float) Math.sin(a);
                    int cx = x + 70 + Math.round((float) Math.cos(a) * 28), shade = 0x70 + Math.round(0x50 * (depth + 1) / 2);
                    g.fill(cx - 3, y + 29, cx + 3, y + 61, 0xFF000000 | shade << 16 | shade + 8 << 8 | shade + 16);
                    g.fill(cx - 3, y + 29, cx + 3, y + 33, 0xFFE8853A);
                }
                g.fill(x + 68, y + 27, x + 72, y + 64, 0xFF8B8994);
                // струйки ветра
                for (int k = 0; k < 5; k++) {
                    int px = x + 25 + (int) ((minecraft.level.getGameTime() * (1 + menu.data.get(3) / 18) + k * 23) % 80);
                    if (on > 0) g.fill(px, y + 31 + k * 7, px + 10, y + 32 + k * 7, 0x50E4F0F8);
                }
            }
            case THERMO -> {
                int hot = menu.data.get(1), cold = menu.data.get(2);
                MarsUi.box(g, x + 22, y + 24, 96, 42);
                // тепло перетекает от горячей пластины к холодной
                for (int k = 0; k < 64; k++) {
                    float w = k / 63f, wave = 0.85f + 0.15f * (float) Math.sin(k * 0.5f - minecraft.level.getGameTime() * 0.25f);
                    int red = (int) ((255 * (1 - w) + 70 * w) * wave), green = (int) ((120 * (1 - w) + 170 * w) * wave), blue = (int) ((40 * (1 - w) + 240 * w) * wave);
                    g.fill(x + 38 + k, y + 28, x + 39 + k, y + 50, 0xFF000000 | red << 16 | green << 8 | blue);
                }
                g.fill(x + 26, y + 27, x + 36, y + 51, 0xFFE0602A);
                g.fill(x + 26, y + 27, x + 28, y + 51, 0xFFFFC070);
                g.fill(x + 104, y + 27, x + 114, y + 51, 0xFF3C8CD0);
                g.fill(x + 112, y + 27, x + 114, y + 51, 0xFFB0E4FF);
                g.drawString(font, hot + "°", x + 26, y + 55, 0xFFFFA860, false);
                g.drawString(font, cold + "°", x + 114 - font.width(cold + "°"), y + 55, 0xFF8CD0FF, false);
            }
            case COOLER -> {
                MarsUi.box(g, x + 46, y + 22, 48, 46);
                boolean on = menu.data.get(3) > 0;
                float turn = on ? (minecraft.level.getGameTime() + partial) * 0.5f : 0.4f;
                for (int k = 0; k < 6; k++) for (int j = 4; j < 19; j++) {
                    float a = turn + k * (float) Math.PI / 3 + j * 0.045f;
                    int px = x + 70 + Math.round((float) Math.cos(a) * j), py = y + 45 + Math.round((float) Math.sin(a) * j);
                    g.fill(px - 1, py - 1, px + 1, py + 1, on ? 0xFF7CD8F8 : 0xFF5A6474);
                }
                g.fill(x + 67, y + 42, x + 73, y + 48, on ? 0xFFE4FBFF : 0xFF8B8994);
                if (on) for (int k = 0; k < 7; k++) {
                    int up = (int) ((minecraft.level.getGameTime() + k * 13) % 44);
                    g.fill(x + 98 + k * 3 % 20, y + 24 + up, x + 99 + k * 3 % 20, y + 25 + up, 0xFFE4FBFF);
                }
            }
            case ACID -> {
                MarsUi.pipe(g, x + 62, y + 46, 12, true);
                // капли падают в колбу, пока она не наполнится
                MarsUi.box(g, x + 74, y + 22, 18, 46);
                int h = (int) (34 * done);
                g.fill(x + 77, y + 65 - h, x + 89, y + 65, 0xFFA8B428);
                g.fill(x + 77, y + 65 - h, x + 80, y + 65, 0xFFECF48C);
                if (menu.data.get(3) > 0) for (int k = 0; k < 2; k++) {
                    int fall = (int) ((minecraft.level.getGameTime() * 2 + k * 17) % Math.max(4, 38 - h));
                    g.fill(x + 82 + k * 3, y + 25 + fall, x + 83 + k * 3, y + 28 + fall, 0xFFECF48C);
                }
                arrow(g, x + 93, y + 46, 9, done, accent);
            }
            case OXYGEN -> {
                MarsUi.pipe(g, x + 70, y + 54, 12, true);
                MarsUi.box(g, x + 82, y + 26, 36, 40);
                int h = Math.round(34 * MenuMotion.smooth("air", Math.min(1, progress / 3600f), 0.8f));
                g.fill(x + 85, y + 63 - h, x + 115, y + 63, 0xFF2A8CC0);
                g.fill(x + 85, y + 63 - h, x + 95, y + 63, 0xFF7CE8FF);
            }
        }
        for (Slot slot : menu.slots) MarsUi.slot(g, x + slot.x, y + slot.y);
        String line = status(kind);
        g.drawString(font, font.plainSubstrByWidth(line, 132), x + 10, y + 71, kind == Machine.Kind.OXYGEN && menu.data.get(4) > 0 ? menu.data.get(5) == 1 ? 0xFF58FF8C : 0xFFFF7A5C : 0xFFAEADB5, false);
    }

    private String status(Machine.Kind kind) {
        int rate = menu.data.get(3), seconds = menu.data.get(1);
        if (kind == Machine.Kind.OXYGEN) {
            if (seconds <= 0) return Component.translatable("pocketsun.generator.empty").getString();
            String time = String.format("%d:%02d", seconds / 60, seconds % 60);
            return Component.translatable(menu.data.get(5) == 1 ? "pocketsun.generator.sealed" : "pocketsun.generator.leak", time, menu.data.get(4)).getString();
        }
        if (kind == Machine.Kind.SABATIER && menu.data.get(5) == 0) return Component.translatable("pocketsun.sabatier.intake").getString();
        if (kind == Machine.Kind.ACID && menu.data.get(5) == 0) return Component.translatable("pocketsun.acid.sky").getString();
        if (kind == Machine.Kind.WIND && rate == 0) return Component.translatable("pocketsun.wind.none").getString();
        if (kind == Machine.Kind.WIND && menu.data.get(4) > 0) return Component.translatable("pocketsun.wind.crowd", rate, menu.data.get(4)).getString();
        if (kind == Machine.Kind.THERMO && rate == 0) return Component.translatable("pocketsun.thermo.none").getString();
        if (kind == Machine.Kind.COOLER) return rate == 0 ? Component.translatable("pocketsun.cooler.off").getString() : Component.translatable("pocketsun.cooler.on", rate, dev.holyalt.pocketsun.mars.Heat.REACH).getString();
        if (kind == Machine.Kind.BATTERY) return (rate > 0 ? "+" : "") + rate + " FE/t";
        return (kind.generator() ? "+" : "−") + rate + " FE/t";
    }

    private static void arrow(GuiGraphics g, int x, int y, int w, float done, int color) {
        g.fill(x, y + 1, x + w, y + 4, 0xFF0F0D14);
        g.fill(x, y + 1, x + (int) (w * done), y + 4, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        if (menu.machine.kind == Machine.Kind.SABATIER && isHovering(83, 57, 38, 11, mouseX, mouseY)) g.renderTooltip(font, Component.translatable("pocketsun.sabatier.water", menu.data.get(4)), mouseX, mouseY);
        if (isHovering(BAT_X, BAT_Y, BAT_W, BAT_H, mouseX, mouseY)) {
            g.renderTooltip(font, Component.literal(menu.data.get(0) * menu.machine.kind.unit() + " / " + menu.machine.kind.capacity + " FE"), mouseX, mouseY);
        } else if (menu.machine.kind == Machine.Kind.OXYGEN && isHovering(8, 68, 134, 13, mouseX, mouseY)) {
            g.renderTooltip(font, font.split(Component.literal(status(Machine.Kind.OXYGEN)).append("\n").append(Component.translatable("pocketsun.generator.power")), 190), mouseX, mouseY);
        }
    }
}
