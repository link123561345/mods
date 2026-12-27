package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Rocket;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public final class MarsScreens {
    public static void tablet(int number) {
        Minecraft.getInstance().setScreen(new TabletScreen(number));
    }

    public static void guide() {
        Minecraft.getInstance().setScreen(new GuideScreen());
    }

    public static void rocket(MarsNetwork.RocketState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof RocketScreen open) open.state = state;
        else mc.setScreen(new RocketScreen(state));
    }

    /** Запись предшественников: знаки на глазах превращаются в текст. */
    static class TabletScreen extends Screen {
        private final int number;
        private final long opened = System.currentTimeMillis();

        TabletScreen(int number) {
            super(Component.translatable("pocketsun.tablet." + number + ".title"));
            this.number = number;
        }

        @Override
        protected void init() {
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(width / 2 - 50, height / 2 + 88, 100, 20).build());
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f));
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.renderBackground(g, mouseX, mouseY, partial);
            int w = Math.min(290, width - 20), x = (width - w) / 2, y = height / 2 - 92;
            frame(g, x, y, w, 172, 0xFF13201F, 0xFF6FE0C4);
            // светящиеся прожилки
            float t = (System.currentTimeMillis() - opened) / 1000f;
            for (int i = 0; i < 3; i++) {
                int a = (int) (40 + 30 * Math.sin(t * 1.4 + i * 2));
                g.fill(x + 6, y + 24 + i * 60, x + w - 6, y + 25 + i * 60, a << 24 | 0x6FE0C4);
            }
            g.drawCenteredString(font, title, width / 2, y + 10, 0xFFB8FFF0);
            String text = Component.translatable("pocketsun.tablet." + number + ".text").getString();
            int shown = Math.min(text.length(), (int) (t * 55));
            Component body = Component.literal(text.substring(0, shown)).append(Component.literal(text.substring(shown, Math.min(text.length(), shown + 24))).withStyle(ChatFormatting.OBFUSCATED, ChatFormatting.DARK_AQUA));
            int line = y + 32;
            for (FormattedCharSequence row : font.split(body, w - 28)) {
                g.drawString(font, row, x + 14, line, 0xFFD6EFE8);
                line += 11;
            }
        }
    }

    /** Справочник: разделы слева, текст справа. */
    static class GuideScreen extends Screen {
        private static final int PAGES = 8;
        private static int page;
        private final ItemStack[] icons = {new ItemStack(Mars.HELMET.get()), new ItemStack(Mars.GENERATOR.get()), new ItemStack(Mars.HYDROPONIC.get()), new ItemStack(Mars.TITANIUM.get()),
                new ItemStack(Mars.SOLAR.get()), new ItemStack(Mars.FIN.get()), new ItemStack(Mars.SCANNER.get()), new ItemStack(Mars.CRUST.get())};

        GuideScreen() {
            super(Component.translatable("item.pocketsun.colonist_guide"));
        }

        private int left() {
            return (width - panel()) / 2;
        }

        private int panel() {
            return Math.min(310, width - 8);
        }

        @Override
        protected void init() {
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(width / 2 - 50, height / 2 + 82, 100, 18).build());
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = left() + 10, y = height / 2 - 78;
            for (int i = 0; i < PAGES; i++) {
                if (mouseX < x || mouseX >= x + 20 || mouseY < y + i * 19 || mouseY >= y + i * 19 + 18) continue;
                page = i;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
            page = Math.floorMod(page - (int) Math.signum(dy), PAGES);
            return true;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.renderBackground(g, mouseX, mouseY, partial);
            int w = panel(), x = left(), y = height / 2 - 100;
            MarsUi.panel(g, x, y, w, 210);
            g.drawString(font, title, x + 12, y + 7, 0xFFE4E4EA, false);
            MarsUi.inset(g, x + 36, y + 20, w - 44, 158);
            for (int i = 0; i < PAGES; i++) {
                int sy = y + 23 + i * 19;
                if (i == page) g.fill(x + 9, sy - 2, x + 38, sy + 18, 0xFF3CC4E8);
                MarsUi.slot(g, x + 12, sy);
                g.renderItem(icons[i], x + 12, sy);
            }
            int tx = x + 44, ty = y + 27;
            g.drawString(font, Component.translatable("pocketsun.guide." + (page + 1) + ".title"), tx, ty, 0xFFF8B456);
            g.fill(tx, ty + 11, x + w - 16, ty + 12, 0xFF6A6875);
            ty += 17;
            for (FormattedCharSequence row : font.split(Component.translatable("pocketsun.guide." + (page + 1) + ".text"), w - 62)) {
                g.drawString(font, row, tx, ty, 0xFFDCE4EC, false);
                ty += 10;
            }
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.render(g, mouseX, mouseY, partial);
            int x = left() + 10, y = height / 2 - 78;
            if (mouseX >= x && mouseX < x + 20 && mouseY >= y && mouseY < y + PAGES * 19) g.renderTooltip(font, Component.translatable("pocketsun.guide." + ((mouseY - y) / 19 + 1) + ".title"), mouseX, mouseY);
        }
    }

    /** Пульт ракеты: четыре этапа и сдача материалов. */
    static class RocketScreen extends Screen {
        MarsNetwork.RocketState state;
        private Button load;

        RocketScreen(MarsNetwork.RocketState state) {
            super(Component.translatable("pocketsun.rocket.title"));
            this.state = state;
        }

        @Override
        protected void init() {
            load = addRenderableWidget(Button.builder(Component.translatable("pocketsun.rocket.load"), b -> PacketDistributor.sendToServer(new MarsNetwork.Action(1))).bounds(width / 2 - 104, height / 2 + 82, 136, 18).build());
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(width / 2 + 36, height / 2 + 82, 68, 18).build());
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.renderBackground(g, mouseX, mouseY, partial);
            boolean ready = state.stage() >= Rocket.STAGES.size();
            load.active = !ready;
            int w = Math.min(310, width - 8), x = (width - w) / 2, y = height / 2 - 100;
            MarsUi.panel(g, x, y, w, 210);
            g.drawString(font, title, x + 12, y + 7, 0xFFE4E4EA, false);
            MarsUi.inset(g, x + 8, y + 20, 56, 158);
            MarsUi.inset(g, x + 68, y + 20, w - 76, 158);
            // чертёж: ячейки деталей складываются в ракету
            int cx = x + 36;
            int[][] cells = {{0, 26, 3}, {0, 46, 1}, {0, 66, 1}, {0, 86, 0}, {0, 106, 0}, {-20, 126, 0}, {0, 126, 2}, {20, 126, 0}, {0, 146, 2}};
            net.minecraft.world.item.Item[] icons = {dev.holyalt.pocketsun.mars.Mars.NOSE.get(), dev.holyalt.pocketsun.mars.Mars.HULL_GLASS.get().asItem(), dev.holyalt.pocketsun.mars.Mars.CANISTER.get(), dev.holyalt.pocketsun.mars.Mars.TITANIUM_PLATE.get(), dev.holyalt.pocketsun.mars.Mars.TITANIUM_PLATE.get(),
                    dev.holyalt.pocketsun.mars.Mars.FIN.get(), dev.holyalt.pocketsun.mars.Mars.TANK.get(), dev.holyalt.pocketsun.mars.Mars.FIN.get(), dev.holyalt.pocketsun.mars.Mars.ENGINE.get()};
            cells[0][2] = 0;
            for (int i = 0; i < cells.length; i++) {
                int px = cx - 8 + cells[i][0], py = y + cells[i][1];
                boolean built = cells[i][2] < state.stage();
                MarsUi.slot(g, px, py);
                g.renderItem(new ItemStack(icons[i]), px, py);
                if (!built) g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), px, py, px + 16, py + 16, 0xB0211E29);
                else g.fill(px, py + 15, px + 16, py + 16, 0xFF58FF8C);
            }
            if (state.stage() > 2 && System.currentTimeMillis() / 150 % 2 == 0) g.fill(cx - 4, y + 164, cx + 4, y + 172, 0xFF3CC4E8);
            int tx = x + 76, ty = y + 27;
            for (int s = 0; s < Rocket.STAGES.size(); s++) {
                boolean done = s < state.stage(), now = s == state.stage();
                g.drawString(font, Component.literal(done ? "✔ " : now ? "▶ " : "· ").append(Component.translatable("pocketsun.rocket.stage" + (s + 1))), tx, ty, done ? 0xFF6FE08C : now ? 0xFFFFD27A : 0xFF6A7480);
                ty += 13;
                if (!now) continue;
                List<Rocket.Need> needs = Rocket.STAGES.get(s);
                int[] given = {state.a(), state.b(), state.c()};
                for (int i = 0; i < needs.size(); i++) {
                    Rocket.Need need = needs.get(i);
                    ItemStack icon = need.icon().get();
                    MarsUi.slot(g, tx + 3, ty - 3);
                    g.renderItem(icon, tx + 3, ty - 3);
                    float f = given[i] / (float) need.count();
                    int bx = tx + 24, bw = w - 76 - 24 - 22;
                    Component name = need.name() == null ? icon.getHoverName() : Component.translatable(need.name());
                    g.drawString(font, font.plainSubstrByWidth(name.getString(), bw - 40), bx, ty - 1, 0xFFDCE4EC);
                    String count = given[i] + "/" + need.count();
                    g.drawString(font, count, bx + bw - font.width(count), ty - 1, f >= 1 ? 0xFF6FE08C : 0xFFFFD27A);
                    g.fill(bx, ty + 9, bx + bw, ty + 12, 0xFF14121A);
                    g.fill(bx, ty + 9, bx + (int) (bw * f), ty + 12, f >= 1 ? 0xFF4FC070 : 0xFFE0A040);
                    ty += 19;
                }
                ty += 3;
            }
            if (ready) {
                // звёздная карта: дальше Марса курс ведёт в неизвестность
                int my = ty + 2, mw = w - 92;
                MarsUi.box(g, tx, my, mw, 46);
                for (int i = 0; i < 40; i++) g.fill(tx + 4 + (i * i * 37 + i * 101) % (mw - 8), my + 4 + (i * i * 13 + i * 7) % 38, tx + 5 + (i * i * 37 + i * 101) % (mw - 8), my + 5 + (i * i * 13 + i * 7) % 38, i % 3 == 0 ? 0xFF8B8994 : 0xFF504D5B);
                g.fill(tx + 10, my + 23, tx + mw - 10, my + 24, 0xFF3B3846);
                MarsUi.planet(g, tx + 8, my + 12, 24, new int[]{0xFFF8B456, 0xFFFFE08C, 0xFFFFFFFF}, 1);
                MarsUi.planet(g, tx + 46, my + 20, 8, new int[]{0xFF3B3846, 0xFF504D5B, 0xFF6382A8}, 2);
                MarsUi.planet(g, tx + 72, my + 16, 16, new int[]{0xFF7A3230, 0xFFBD5C33, 0xFFE3924B, 0xFFF0AE66}, 3);
                boolean blink = System.currentTimeMillis() / 500 % 2 == 0;
                MarsUi.planet(g, tx + mw - 40, my + 12, 24, blink ? new int[]{0xFF3F5078, 0xFF6382A8, 0xFF93B6D0, 0xFFC6E2EC} : new int[]{0xFF2B2834, 0xFF3B3846, 0xFF504D5B}, 4);
                g.drawCenteredString(font, "?", tx + mw - 28, my + 20, 0xFFFFFFFF);
                for (int k = tx + 92; k < tx + mw - 44; k += 6) g.fill(k, my + 23, k + 3, my + 25, 0xFF3CC4E8);
                int line = my + 50;
                for (FormattedCharSequence row : font.split(Component.translatable("pocketsun.rocket.course"), mw)) {
                    g.drawString(font, row, tx, line, 0xFF93B6D0, false);
                    line += 10;
                }
            }
        }
    }

    private static void frame(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) {
        g.fill(x, y, x + w, y + h, 0xFF05070A);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, edge);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF05070A);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, fill);
    }
}
