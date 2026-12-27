package dev.holyalt.pocketsun.client.mars;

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
            load = addRenderableWidget(Button.builder(Component.translatable("pocketsun.rocket.load"), b -> PacketDistributor.sendToServer(new MarsNetwork.Action(1))).bounds(width / 2 - 104, height / 2 + 84, 136, 20).build());
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(width / 2 + 36, height / 2 + 84, 68, 20).build());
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
            int w = Math.min(300, width - 12), x = (width - w) / 2, y = height / 2 - 96;
            frame(g, x, y, w, 174, 0xFF141A22, 0xFF8B929C);
            g.drawCenteredString(font, title, width / 2, y + 8, 0xFFEEF2F6);
            // силуэт ракеты собирается вместе с этапами
            int rx = x + 34, base = y + 158;
            int[] tops = {18, 52, 86, 112, 134};
            for (int h = 0; h < 134; h++) {
                double half = h < 8 ? 5 + h * 0.6 : h < 104 ? 12 : 12 * Math.sqrt(Math.max(0, 1 - Math.pow((h - 104) / 30.0, 2)));
                boolean built = h < tops[Math.min(4, state.stage())];
                int c = !built ? 0xFF26303C : h >= 104 || h > 40 && h < 45 ? 0xFFC8502C : h > 74 && h < 82 ? 0xFF9FD6F4 : 0xFFB9C0C8;
                int i = (int) half;
                g.fill(rx - i, base - h - 1, rx + i, base - h, c);
                if (built) g.fill(rx + i - 4, base - h - 1, rx + i, base - h, 0x40000000);
                if (h < 26) g.fill(rx - 12 - (26 - h) / 3, base - h - 1, rx - 12, base - h, state.stage() > 0 ? 0xFFC8502C : 0xFF26303C);
                if (h < 26) g.fill(rx + 12, base - h - 1, rx + 12 + (26 - h) / 3, base - h, state.stage() > 0 ? 0xFF9C3C20 : 0xFF26303C);
            }
            int tx = x + 68, ty = y + 26;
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
                    g.renderItem(icon, tx + 4, ty - 2);
                    float f = given[i] / (float) need.count();
                    int bx = tx + 24, bw = w - 68 - 24 - 14;
                    Component name = need.name() == null ? icon.getHoverName() : Component.translatable(need.name());
                    g.drawString(font, font.plainSubstrByWidth(name.getString(), bw - 40), bx, ty - 1, 0xFFDCE4EC);
                    String count = given[i] + "/" + need.count();
                    g.drawString(font, count, bx + bw - font.width(count), ty - 1, f >= 1 ? 0xFF6FE08C : 0xFFFFD27A);
                    g.fill(bx, ty + 9, bx + bw, ty + 12, 0xFF2A323C);
                    g.fill(bx, ty + 9, bx + (int) (bw * f), ty + 12, f >= 1 ? 0xFF4FC070 : 0xFFE0A040);
                    ty += 19;
                }
                ty += 3;
            }
            if (ready) {
                int line = ty + 8;
                for (FormattedCharSequence row : font.split(Component.translatable("pocketsun.rocket.course"), w - 84)) {
                    g.drawString(font, row, tx, line, 0xFF9FE0FF);
                    line += 11;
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
