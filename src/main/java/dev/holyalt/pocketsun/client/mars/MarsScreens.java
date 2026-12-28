package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Rocket;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public final class MarsScreens {
    /** Экран, который открывается плавно. */
    interface Smooth {
    }

    /** Экран предмета, который держат перед глазами. */
    interface Held extends Smooth {
    }

    public static void tablet(int number) {
        Minecraft.getInstance().setScreen(new TabletScreen(number));
    }

    public static void guide() {
        Minecraft.getInstance().setScreen(new GuideScreen());
    }

    public static void record(int number) {
        Minecraft.getInstance().setScreen(new RecordScreen(number));
    }

    public static void table(MarsNetwork.Table state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof TableScreen open) open.state = state;
        else if (!Director.running()) mc.setScreen(new TableScreen(state));
    }

    public static void rocket(MarsNetwork.RocketState state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof RocketScreen open) open.state = state;
        else mc.setScreen(new RocketScreen(state));
    }

    /** Запись предшественников: знаки на глазах превращаются в текст. */
    static class TabletScreen extends Screen implements Held {
        private final int number;
        private final long opened = System.currentTimeMillis();

        TabletScreen(int number) {
            super(Component.translatable("pocketsun.tablet." + number + ".title"));
            this.number = number;
        }

        @Override
        protected void init() {
            addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 - 50, height / 2 + 88, 100, 20, CommonComponents.GUI_DONE, this::onClose));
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

    /** Запись с Земли: экран старого терминала с помехами. */
    static class RecordScreen extends Screen implements Held {
        private final int number;
        private final long opened = System.currentTimeMillis();

        RecordScreen(int number) {
            super(Component.translatable("pocketsun.record." + number + ".title"));
            this.number = number;
        }

        @Override
        protected void init() {
            addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 - 50, height / 2 + 82, 100, 18, CommonComponents.GUI_DONE, this::onClose));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), 0.6f));
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.renderBackground(g, mouseX, mouseY, partial);
            int w = Math.min(300, width - 12), x = (width - w) / 2, y = height / 2 - 100;
            MarsUi.panel(g, x, y, w, 210);
            g.fill(x + 8, y + 8, x + w - 8, y + 178, 0xFF05080C);
            g.fillGradient(x + 10, y + 10, x + w - 10, y + 176, 0xFF0A2234, 0xFF061420);
            float t = (System.currentTimeMillis() - opened) / 1000f;
            // Земля, какой её запомнила машина
            int ex = x + w - 42, ey = y + 34;
            for (int j = -16; j <= 16; j++) {
                int half = (int) Math.sqrt(256 - j * j);
                for (int i = -half; i <= half; i += 2) {
                    int u = i + (int) (t * 5), land = (u * u / 9 + j * j / 5 + u * j / 7) % 19;
                    g.fill(ex + i, ey + j, ex + i + 2, ey + j + 1, Math.abs(j) > 13 ? 0xFFDCF0FA : land > 11 ? 0xFF3F9A5C : i > half / 2 ? 0xFF1A3E7C : 0xFF2F6CC0);
                }
            }
            g.drawString(font, title, x + 18, y + 17, 0xFF8FE0F0, false);
            g.drawString(font, Component.translatable("pocketsun.record.source"), x + 18, y + 29, 0xFF3F7C94, false);
            g.fill(x + 18, y + 41, x + w - 70, y + 42, 0xFF2A5A70);
            String text = Component.translatable("pocketsun.record." + number + ".text").getString();
            int shown = Math.min(text.length(), (int) (t * 60)), line = y + 56;
            for (FormattedCharSequence row : font.split(Component.literal(text.substring(0, shown) + (shown < text.length() || (int) (t * 2) % 2 == 0 ? "_" : "")), w - 40)) {
                g.drawString(font, row, x + 18, line, 0xFFC8F0F8, false);
                line += 10;
            }
            for (int k = y + 10; k < y + 176; k += 3) g.fill(x + 10, k, x + w - 10, k + 1, 0x22000000);
            int noise = y + 10 + (int) (t * 40 % 166);
            g.fill(x + 10, noise, x + w - 10, Math.min(y + 176, noise + 5), 0x149FE0FF);
        }
    }

    /** Сборочный стол: слева проекты, справа модель и список деталей. */
    static class TableScreen extends Screen implements Smooth {
        MarsNetwork.Table state;
        private static int project;
        private dev.holyalt.pocketsun.client.SpaceButton build;
        private final java.util.EnumMap<dev.holyalt.pocketsun.mars.Rover.Kind, dev.holyalt.pocketsun.mars.Rover> models = new java.util.EnumMap<>(dev.holyalt.pocketsun.mars.Rover.Kind.class);

        TableScreen(MarsNetwork.Table state) {
            super(Component.translatable("block.pocketsun.assembly_table"));
            this.state = state;
        }

        private int panel() {
            return Math.min(330, width - 6);
        }

        @Override
        protected void init() {
            build = addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 - 84, height / 2 + 82, 130, 18, Component.translatable("pocketsun.table.build"),
                    () -> PacketDistributor.sendToServer(new MarsNetwork.Assemble(state.pos(), project))));
            addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 + 52, height / 2 + 82, 70, 18, CommonComponents.GUI_DONE, this::onClose));
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        private int have(Rocket.Need need) {
            int n = 0;
            var inventory = minecraft.player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) if (need.test().test(inventory.getItem(i))) n += inventory.getItem(i).getCount();
            return n;
        }

        private ItemStack icon(int i) {
            return new ItemStack(i == 0 ? Mars.NOSE.get() : Mars.ROVER_ITEMS.get(dev.holyalt.pocketsun.mars.Rover.Kind.values()[i - 1]).get());
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = (width - panel()) / 2 + 8, y = height / 2 - 78;
            for (int i = 0; i < 5; i++) {
                if (mouseX < x || mouseX >= x + 30 || mouseY < y + i * 31 || mouseY >= y + i * 31 + 28) continue;
                project = i;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.3f));
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.renderBackground(g, mouseX, mouseY, partial);
            int w = panel(), x = (width - w) / 2, y = height / 2 - 100;
            MarsUi.panel(g, x, y, w, 210);
            g.drawString(font, title, x + 12, y + 7, 0xFFE4E4EA, false);
            for (int i = 0; i < 5; i++) {
                int sy = y + 22 + i * 31;
                boolean on = i == project && Math.abs(MenuMotion.smooth("project", project, 0.93f) - project) < 0.3f, hot = mouseX >= x + 8 && mouseX < x + 38 && mouseY >= sy && mouseY < sy + 28;
                g.fill(x + 8, sy, x + 38, sy + 28, 0xFF14121A);
                g.fill(x + 9, sy + 1, x + 37, sy + 27, on ? 0xFF3CC4E8 : hot ? 0xFF6A6875 : 0xFF3B3846);
                g.fill(x + 10, sy + 2, x + 36, sy + 26, 0xFF211E29);
                g.pose().pushPose();
                g.pose().translate(x + 11, sy + 2, 0);
                g.pose().scale(1.5f, 1.5f, 1);
                g.renderItem(icon(i), 0, 0);
                g.pose().popPose();
            }
            // рамка переезжает к выбранному проекту
            int frame = y + 22 + Math.round(MenuMotion.smooth("project", project, 0.93f) * 31);
            g.renderOutline(x + 7, frame - 1, 32, 30, 0xFF7CE8FF);
            // чертёж
            int bx = x + 42, by = y + 22, bw = 108, bh = 90;
            g.fill(bx, by, bx + bw, by + bh, 0xFF14121A);
            g.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, 0xFF16365C);
            for (int k = 8; k < bw - 1; k += 9) g.fill(bx + k, by + 1, bx + k + 1, by + bh - 1, 0xFF24508A);
            for (int k = 8; k < bh - 1; k += 9) g.fill(bx + 1, by + k, bx + bw - 1, by + k + 1, 0xFF24508A);
            boolean ready;
            Component name;
            List<Rocket.Need> needs;
            if (project == 0) {
                boolean done = state.stage() >= Rocket.STAGES.size();
                needs = done ? List.of() : Rocket.STAGES.get(state.stage());
                name = done ? Component.translatable("pocketsun.rocket.ready") : state.stage() >= Rocket.FIRST ? Component.literal(state.stage() - Rocket.FIRST + 1 + "/4 ").append(Component.translatable("pocketsun.rocket.stage" + (state.stage() + 1))) : Component.translatable("pocketsun.table.rocket", state.stage() + 1, Component.translatable("pocketsun.rocket.stage" + (state.stage() + 1)));
                ship(g, bx + bw / 2, by + bh - 6, state.stage());
                ready = !done && state.near();
            } else {
                var kind = dev.holyalt.pocketsun.mars.Rover.Kind.values()[project - 1];
                needs = kind.parts();
                name = Component.translatable("entity.pocketsun." + kind.id);
                var rover = models.computeIfAbsent(kind, k -> Mars.ROVERS.get(k).get().create(minecraft.level));
                if (rover != null) {
                    float turn = (System.currentTimeMillis() % 12000) / 12000f * (float) Math.PI * 2;
                    rover.yBodyRot = rover.yBodyRotO = rover.yHeadRot = rover.yHeadRotO = 0;
                    var pose = new org.joml.Quaternionf().rotationXYZ(0.42f, 0, (float) Math.PI).rotateY(turn);
                    g.enableScissor(bx + 1, by + 1, bx + bw - 1, by + bh - 1);
                    net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventory(g, bx + bw / 2f, by + bh - 24, 52 / Math.max(kind.width, 1.25f), new org.joml.Vector3f(0, 0, 0), pose, null, rover);
                    g.disableScissor();
                }
                ready = state.near() && (minecraft.player.isCreative() || needs.stream().allMatch(n -> have(n) >= n.count()));
            }
            build.active = ready;
            build.setMessage(Component.translatable(project == 0 ? "pocketsun.rocket.load" : "pocketsun.table.build"));
            Component about = project == 0 ? state.near() ? Component.translatable(needs.isEmpty() ? "pocketsun.rocket.ready.sub" : state.stage() >= Rocket.FIRST ? "pocketsun.table.rocket.second" : "pocketsun.table.rocket.tip") : Component.translatable("pocketsun.table.far")
                    : !state.near() ? Component.translatable("pocketsun.table.far") : Component.translatable("item.pocketsun." + dev.holyalt.pocketsun.mars.Rover.Kind.values()[project - 1].id + ".tip");
            int ty = by + bh + 5;
            for (FormattedCharSequence row : font.split(about, bw)) {
                if (ty > y + 172) break;
                g.drawString(font, row, bx, ty, !state.near() ? 0xFFFF7A5C : 0xFF93B6D0, false);
                ty += 9;
            }
            // детали
            int lx = x + 154, lw = w - 162;
            MarsUi.inset(g, lx, y + 22, lw, 154);
            g.drawString(font, font.plainSubstrByWidth(name.getString(), lw - 8), lx + 5, y + 26, 0xFFF8B456, false);
            int[] given = {state.a(), state.b(), state.c()};
            for (int i = 0; i < needs.size(); i++) {
                Rocket.Need need = needs.get(i);
                int row = y + 38 + i * 17, got = project == 0 ? given[i] : Math.min(need.count(), have(need));
                ItemStack icon = need.icon().get();
                g.renderItem(icon, lx + 4, row - 1);
                boolean full = got >= need.count();
                String count = got + "/" + need.count();
                Component label = need.name() == null ? icon.getHoverName() : Component.translatable(need.name());
                g.drawString(font, font.plainSubstrByWidth(label.getString(), lw - 30 - font.width(count)), lx + 23, row + 1, full ? 0xFFBFE8C8 : 0xFFDCE4EC, false);
                g.drawString(font, count, lx + lw - 5 - font.width(count), row + 1, full ? 0xFF58FF8C : 0xFFFFD27A, false);
                int pw = lw - 28;
                g.fill(lx + 23, row + 11, lx + 23 + pw, row + 13, 0xFF14121A);
                g.fill(lx + 23, row + 11, lx + 23 + Math.round(pw * MenuMotion.smooth("need" + project + "_" + i, got / (float) Math.max(1, need.count()), 0.8f)), row + 13, full ? 0xFF4FC070 : 0xFFE0A040);
            }
        }

        /** Силуэт ракеты: готовые части цветные. */
        private static void ship(GuiGraphics g, int cx, int base, int stage) {
            for (int h = 0; h < 78; h++) {
                double half = h < 6 ? 4 + h * 0.6 : h < 56 ? 8 : 8 * Math.sqrt(Math.max(0, 1 - Math.pow((h - 56) / 22.0, 2)));
                int part = h < 6 ? 3 : h < 30 ? 1 : h < 44 ? 2 : h < 56 ? 1 : 4, i = (int) half;
                boolean built = stage >= part, second = stage >= part + Rocket.FIRST;
                int c = !built ? 0xFF3C74A8 : h >= 56 || h > 28 && h < 32 ? 0xFFE8853A : h > 34 && h < 40 ? 0xFF9FE0FF : 0xFFC8CED5;
                g.fill(cx - i, base - h - 1, cx + i, base - h, c);
                // детали второго уровня серые, с розовыми кристаллами
                if (second) g.fill(cx - i, base - h - 1, cx + i, base - h, h > 54 && h < 58 || h > 72 || h == 32 || h == 42 ? 0xFFFF9CE0 : h % 9 == 0 ? 0xFF63626A : 0xFF9C9BA4);
                if (built) g.fill(cx + i - 3, base - h - 1, cx + i, base - h, 0x40000000);
                if (h < 18) {
                    g.fill(cx - 8 - (18 - h) / 3, base - h - 1, cx - 8, base - h, stage > 6 ? 0xFF9C9BA4 : stage > 0 ? 0xFFC2562A : 0xFF3C74A8);
                    g.fill(cx + 8, base - h - 1, cx + 8 + (18 - h) / 3, base - h, stage > 6 ? 0xFF63626A : stage > 0 ? 0xFF8E3524 : 0xFF3C74A8);
                }
            }
        }
    }

    /** Справочник: разделы слева, текст справа. */
    static class GuideScreen extends Screen implements Held {
        private static final int PAGES = 23, TAB = 7;
        private static int page;
        private long turned = System.currentTimeMillis();
        private final ItemStack[] icons = {new ItemStack(Mars.HELMET.get()), new ItemStack(Mars.GENERATOR.get()), new ItemStack(Mars.HYDROPONIC.get()), new ItemStack(Mars.TITANIUM.get()),
                new ItemStack(Mars.SOLAR.get()), new ItemStack(Mars.FIN.get()), new ItemStack(Mars.SCANNER.get()), new ItemStack(Mars.CRUST.get()), new ItemStack(Mars.ROVER_ITEMS.get(dev.holyalt.pocketsun.mars.Rover.Kind.TWIN).get()), new ItemStack(Mars.OXYFRUIT.get()), new ItemStack(Mars.CARVED_SUN_BRICK.get()), new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(Mars.id("rust_hopper_spawn_egg"))), new ItemStack(Mars.DOME_KIT.get()), new ItemStack(Mars.SEISMOGRAPH.get()), new ItemStack(Mars.IRIDIUM_ORE.get()), new ItemStack(Mars.ROD.get()), new ItemStack(Mars.METHANE_CELL.get()), new ItemStack(Mars.MAGLEV_ENGINE.get()), new ItemStack(Mars.GREENHOUSE_CORE.get()), new ItemStack(Mars.ORBITAL_MIRROR.get()), new ItemStack(Mars.PHOBOSITE_ORE.get()), new ItemStack(Mars.CRYSTAL_ROD.get()), new ItemStack(Mars.FRIEND.get())};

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
            addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 - 50, height / 2 + 82, 100, 18, CommonComponents.GUI_DONE, this::onClose));
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = left() + 10, y = height / 2 - 80;
            for (int i = 0; i < PAGES; i++) {
                if (mouseX < x || mouseX >= x + 20 || mouseY < y + i * TAB || mouseY >= y + (i + 1) * TAB) continue;
                if (page != i) turned = System.currentTimeMillis();
                page = i;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
            turned = System.currentTimeMillis();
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
            for (int i = 0; i < PAGES; i++) g.fill(x + 10, y + 20 + i * TAB, x + 37, y + 20 + (i + 1) * TAB, i % 2 == 0 ? 0xFF2B2834 : 0xFF322F3C);
            // выделение скользит к выбранному разделу
            int mark = y + 20 + Math.round(MenuMotion.smooth("guide", page, 0.93f) * TAB);
            g.fill(x + 10, mark, x + 39, mark + TAB, 0xFF2A8CC0);
            g.fill(x + 10, mark, x + 12, mark + TAB, 0xFF7CE8FF);
            for (int i = 0; i < PAGES; i++) {
                int sy = y + 20 + i * TAB;
                boolean hot = mouseX >= x + 10 && mouseX < x + 30 && mouseY >= sy && mouseY < sy + TAB;
                g.pose().pushPose();
                g.pose().translate(x + 23 + 2 * MenuMotion.smooth("icon" + i, hot || i == page ? 1 : 0, 0.9f), sy + TAB / 2f, 0);
                float zoom = 0.54f + 0.40f * MenuMotion.smooth("zoom" + i, hot ? 1 : 0, 0.9f);
                g.pose().scale(zoom, zoom, 1);
                g.renderItem(icons[i], -8, -8);
                g.pose().popPose();
            }
            // новый текст выезжает справа и проявляется
            float turn = Math.min(1, (System.currentTimeMillis() - turned) / 220f), rest = (1 - turn) * (1 - turn);
            int alpha = Math.max(16, (int) (255 * (1 - rest))) << 24;
            int tx = x + 44 + (int) (rest * 14), ty = y + 27;
            g.drawString(font, Component.translatable("pocketsun.guide." + (page + 1) + ".title"), tx, ty, alpha | 0xF8B456);
            g.fill(tx, ty + 11, x + 44 + (int) ((w - 60) * (1 - rest)), ty + 12, 0xFF6A6875);
            ty += 17;
            for (FormattedCharSequence row : font.split(Component.translatable("pocketsun.guide." + (page + 1) + ".text"), w - 62)) {
                g.drawString(font, row, tx, ty, alpha | 0xDCE4EC, false);
                ty += 10;
            }
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.render(g, mouseX, mouseY, partial);
            int x = left() + 10, y = height / 2 - 80;
            if (mouseX >= x && mouseX < x + 20 && mouseY >= y && mouseY < y + PAGES * TAB) g.renderTooltip(font, Component.translatable("pocketsun.guide." + ((mouseY - y) / TAB + 1) + ".title"), mouseX, mouseY);
        }
    }

    /** Пульт ракеты: четыре этапа и сдача материалов. */
    static class RocketScreen extends Screen implements Smooth {
        MarsNetwork.RocketState state;

        RocketScreen(MarsNetwork.RocketState state) {
            super(Component.translatable("pocketsun.rocket.title"));
            this.state = state;
        }

        @Override
        protected void init() {
            addRenderableWidget(new dev.holyalt.pocketsun.client.SpaceButton(width / 2 - 50, height / 2 + 82, 100, 18, CommonComponents.GUI_DONE, this::onClose));
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
            super.renderBackground(g, mouseX, mouseY, partial);
            boolean ready = state.stage() >= Rocket.STAGES.size();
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
            var m2 = new net.minecraft.world.item.Item[]{Mars.NOSE_2.get(), Mars.FILTER_2.get(), Mars.PHOBOSITE_PLATE.get(), Mars.FIN_2.get(), Mars.TANK_2.get(), Mars.ENGINE_2.get()};
            net.minecraft.world.item.Item[] icons2 = {m2[0], m2[1], Mars.CANISTER.get(), m2[2], m2[2], m2[3], m2[4], m2[3], m2[5]};
            boolean second = state.stage() >= Rocket.FIRST;
            cells[0][2] = 0;
            for (int i = 0; i < cells.length; i++) {
                int px = cx - 8 + cells[i][0], py = y + cells[i][1];
                boolean built = cells[i][2] < state.stage() - (state.stage() >= Rocket.FIRST && !ready ? Rocket.FIRST : 0);
                MarsUi.slot(g, px, py);
                g.renderItem(new ItemStack(second ? icons2[i] : icons[i]), px, py);
                if (!built) g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), px, py, px + 16, py + 16, 0xB0211E29);
                else g.fill(px, py + 15, px + 16, py + 16, 0xFF58FF8C);
            }
            if (state.stage() > 2 && System.currentTimeMillis() / 150 % 2 == 0) g.fill(cx - 4, y + 164, cx + 4, y + 172, 0xFF3CC4E8);
            int tx = x + 76, ty = y + 27;
            int first = state.stage() >= Rocket.FIRST ? Rocket.FIRST : 0;
            for (int s = first; s < first + Rocket.FIRST; s++) {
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
            if (!ready) {
                for (FormattedCharSequence row : font.split(Component.translatable("pocketsun.rocket.hint"), w - 92)) {
                    g.drawString(font, row, tx, ty + 6, 0xFF93B6D0, false);
                    ty += 10;
                }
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
