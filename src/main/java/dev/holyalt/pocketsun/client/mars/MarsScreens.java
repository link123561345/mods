package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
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
import net.minecraft.util.Mth;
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
        Minecraft.getInstance().setScreen(new Handbook());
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
        private final long opened = net.minecraft.Util.getMillis();

        TabletScreen(int number) {
            super(Component.translatable("pocketsun.tablet." + number + ".title"));
            this.number = number;
        }

        @Override
        protected void init() {
            addRenderableWidget(new Glass.Button(width / 2 - 50, height / 2 + 88, 100, 19, CommonComponents.GUI_DONE, 0xFF6FE0C4, this::onClose));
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
            float t = (net.minecraft.Util.getMillis() - opened) / 1000f;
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
        private final long opened = net.minecraft.Util.getMillis();

        RecordScreen(int number) {
            super(Component.translatable("pocketsun.record." + number + ".title"));
            this.number = number;
        }

        @Override
        protected void init() {
            addRenderableWidget(new Glass.Button(width / 2 - 50, height / 2 + 82, 100, 18, CommonComponents.GUI_DONE, Glass.CYAN, this::onClose));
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
            float t = (net.minecraft.Util.getMillis() - opened) / 1000f;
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
        /** Ракета и все марсоходы. */
        private static final int PROJECTS = dev.holyalt.pocketsun.mars.Rover.Kind.values().length + 1;
        MarsNetwork.Table state;
        private static int project;
        private dev.holyalt.pocketsun.client.Glass.Button build;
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
            build = addRenderableWidget(new dev.holyalt.pocketsun.client.Glass.Button(width / 2 - 84, height / 2 + 82, 130, 18, Component.translatable("pocketsun.table.build"), 0xFFFF9A48,
                    () -> PacketDistributor.sendToServer(new MarsNetwork.Assemble(state.pos(), project))));
            addRenderableWidget(new dev.holyalt.pocketsun.client.Glass.Button(width / 2 + 52, height / 2 + 82, 70, 18, CommonComponents.GUI_DONE, 0xFF58C8FF, this::onClose));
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
            for (int i = 0; i < PROJECTS; i++) {
                if (mouseX < x || mouseX >= x + 30 || mouseY < y + i * 26 || mouseY >= y + i * 26 + 24) continue;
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
            Glass.panel(g, x, y, w, 210, 10, 0.3f);
            Glass.write(g, Glass.text(title), x + 12, y + 7, Glass.WHITE);
            for (int i = 0; i < PROJECTS; i++) {
                int sy = y + 22 + i * 26;
                boolean on = i == project && Math.abs(MenuMotion.smooth("project", project, 0.93f) - project) < 0.3f, hot = mouseX >= x + 8 && mouseX < x + 38 && mouseY >= sy && mouseY < sy + 24;
                Glass.panel(g, x + 8, sy, 30, 24, 6, on ? 0.9f : hot ? 0.5f : 0, 0xC0121C28, on ? 0xFF6CDCFF : 0xFF34566C);
                g.pose().pushPose();
                g.pose().translate(x + 13, sy + 2, 0);
                g.pose().scale(1.25f, 1.25f, 1);
                g.renderItem(icon(i), 0, 0);
                g.pose().popPose();
            }
            // чертёж
            int bx = x + 42, by = y + 22, bw = 108, bh = 90;
            Glass.panel(g, bx, by, bw, bh, 6, 0.1f, 0xF0122E50, 0xFF4C90C0);
            for (int k = 8; k < bw - 1; k += 9) g.fill(bx + k, by + 3, bx + k + 1, by + bh - 3, 0x402C6CB0);
            for (int k = 8; k < bh - 1; k += 9) g.fill(bx + 3, by + k, bx + bw - 3, by + k + 1, 0x402C6CB0);
            boolean ready;
            Component name;
            List<Rocket.Need> needs;
            if (project == 0) {
                boolean done = state.stage() >= Rocket.STAGES.size();
                needs = done ? List.of() : Rocket.STAGES.get(state.stage());
                name = done ? Component.translatable("pocketsun.rocket.ready") : state.stage() >= Rocket.FIRST ? Component.literal(state.stage() % Rocket.FIRST + 1 + "/4 ").append(Component.translatable("pocketsun.rocket.stage" + (state.stage() + 1))) : Component.translatable("pocketsun.table.rocket", state.stage() + 1, Component.translatable("pocketsun.rocket.stage" + (state.stage() + 1)));
                ship(g, bx + bw / 2, by + bh - 6, state.stage());
                ready = !done && state.near();
            } else {
                var kind = dev.holyalt.pocketsun.mars.Rover.Kind.values()[project - 1];
                needs = kind.parts();
                name = Component.translatable("entity.pocketsun." + kind.id);
                var rover = models.computeIfAbsent(kind, k -> Mars.ROVERS.get(k).get().create(minecraft.level));
                if (rover != null) {
                    float turn = (net.minecraft.Util.getMillis() % 12000) / 12000f * (float) Math.PI * 2;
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
            Component about = project == 0 ? state.near() ? Component.translatable(needs.isEmpty() ? "pocketsun.rocket.ready.sub" : state.stage() >= Rocket.EIGHTH ? "pocketsun.table.rocket.ninth" : state.stage() >= Rocket.SEVENTH ? "pocketsun.table.rocket.eighth" : state.stage() >= Rocket.SIXTH ? "pocketsun.table.rocket.seventh" : state.stage() >= Rocket.FIFTH ? "pocketsun.table.rocket.sixth" : state.stage() >= Rocket.FOURTH ? "pocketsun.table.rocket.fifth" : state.stage() >= Rocket.THIRD ? "pocketsun.table.rocket.fourth" : state.stage() >= Rocket.SECOND ? "pocketsun.table.rocket.third" : state.stage() >= Rocket.FIRST ? "pocketsun.table.rocket.second" : "pocketsun.table.rocket.tip") : Component.translatable("pocketsun.table.far")
                    : !state.near() ? Component.translatable("pocketsun.table.far") : Component.translatable("item.pocketsun." + dev.holyalt.pocketsun.mars.Rover.Kind.values()[project - 1].id + ".tip");
            int ty = by + bh + 5;
            for (FormattedCharSequence row : font.split(Glass.small(about), bw)) {
                if (ty > y + 172) break;
                g.drawString(font, row, bx, ty, !state.near() ? 0xFFFF7A5C : 0xFF93B6D0, false);
                ty += 9;
            }
            // детали
            int lx = x + 154, lw = w - 162;
            Glass.panel(g, lx, y + 22, lw, 154, 6, 0, 0x90101A26, 0xFF2C4C60);
            Glass.write(g, Glass.text(name), lx + 6, y + 26, Glass.AMBER);
            int[] given = {state.a(), state.b(), state.c()};
            for (int i = 0; i < needs.size(); i++) {
                Rocket.Need need = needs.get(i);
                int row = y + 38 + i * 17, got = project == 0 ? given[i] : Math.min(need.count(), have(need));
                ItemStack icon = need.icon().get();
                g.renderItem(icon, lx + 4, row - 1);
                boolean full = got >= need.count();
                String count = got + "/" + need.count();
                Component label = need.name() == null ? icon.getHoverName() : Component.translatable(need.name());
                Glass.fit(g, Glass.small(label.copy()), lx + 23, row, lw - 35 - font.width(Glass.small(Component.literal(count))), full ? 0xFFBFE8C8 : Glass.WHITE);
                Glass.write(g, Glass.small(Component.literal(count)), lx + lw - 6 - font.width(Glass.small(Component.literal(count))), row, full ? Glass.GREEN : Glass.AMBER);
                int pw = lw - 28;
                Glass.bar(g, lx + 22, row + 10, pw, 4, MenuMotion.smooth("need" + project + "_" + i, got / (float) Math.max(1, need.count()), 0.8f), full ? 0xFF4FC070 : 0xFFE0A040);
            }
        }

        /** Силуэт ракеты: готовые части цветные. */
        private static void ship(GuiGraphics g, int cx, int base, int stage) {
            for (int h = 0; h < 78; h++) {
                double half = h < 6 ? 4 + h * 0.6 : h < 56 ? 8 : 8 * Math.sqrt(Math.max(0, 1 - Math.pow((h - 56) / 22.0, 2)));
                int part = h < 6 ? 3 : h < 30 ? 1 : h < 44 ? 2 : h < 56 ? 1 : 4, i = (int) half;
                boolean built = stage >= part, second = stage >= part + Rocket.FIRST, third = stage >= part + Rocket.SECOND;
                int c = !built ? 0xFF3C74A8 : h >= 56 || h > 28 && h < 32 ? 0xFFE8853A : h > 34 && h < 40 ? 0xFF9FE0FF : 0xFFC8CED5;
                g.fill(cx - i, base - h - 1, cx + i, base - h, c);
                // детали второго уровня серые, с розовыми кристаллами
                if (second) g.fill(cx - i, base - h - 1, cx + i, base - h, h > 54 && h < 58 || h > 72 || h == 32 || h == 42 ? 0xFFFF9CE0 : h % 9 == 0 ? 0xFF63626A : 0xFF9C9BA4);
                // третий уровень: тёмный сплав и раскалённые швы
                if (third) g.fill(cx - i, base - h - 1, cx + i, base - h, h > 54 && h < 58 || h > 72 || h == 32 || h == 42 ? 0xFFFFB040 : h % 9 == 0 ? 0xFF3A2620 : 0xFF6E4A3C);
                // четвёртый: светлая сталь и золото
                if (stage >= part + Rocket.THIRD) g.fill(cx - i, base - h - 1, cx + i, base - h, h > 54 && h < 58 || h > 72 || h == 32 || h == 42 ? 0xFFFFE890 : h % 9 == 0 ? 0xFFB89860 : 0xFFE8E0D0);
                if (built) g.fill(cx + i - 3, base - h - 1, cx + i, base - h, 0x40000000);
                if (h < 18) {
                    g.fill(cx - 8 - (18 - h) / 3, base - h - 1, cx - 8, base - h, stage > 12 ? 0xFFD8CCB4 : stage > 8 ? 0xFF7C5040 : stage > 6 ? 0xFF9C9BA4 : stage > 0 ? 0xFFC2562A : 0xFF3C74A8);
                    g.fill(cx + 8, base - h - 1, cx + 8 + (18 - h) / 3, base - h, stage > 12 ? 0xFFA08C64 : stage > 8 ? 0xFF4A3028 : stage > 6 ? 0xFF63626A : stage > 0 ? 0xFF8E3524 : 0xFF3C74A8);
                }
            }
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
            addRenderableWidget(new dev.holyalt.pocketsun.client.Glass.Button(width / 2 - 50, height / 2 + 82, 100, 18, CommonComponents.GUI_DONE, 0xFF58C8FF, this::onClose));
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
            Glass.panel(g, x, y, w, 210, 10, 0.3f);
            Glass.write(g, Glass.text(title), x + 12, y + 7, Glass.WHITE);
            Glass.panel(g, x + 8, y + 20, 56, 158, 6, 0, 0x90101A26, 0xFF2C4C60);
            Glass.panel(g, x + 68, y + 20, w - 76, 158, 6, 0, 0x90101A26, 0xFF2C4C60);
            // чертёж: ячейки деталей складываются в ракету
            int cx = x + 36;
            int[][] cells = {{0, 26, 3}, {0, 46, 1}, {0, 66, 1}, {0, 86, 0}, {0, 106, 0}, {-20, 126, 0}, {0, 126, 2}, {20, 126, 0}, {0, 146, 2}};
            net.minecraft.world.item.Item[] icons = {dev.holyalt.pocketsun.mars.Mars.NOSE.get(), dev.holyalt.pocketsun.mars.Mars.HULL_GLASS.get().asItem(), dev.holyalt.pocketsun.mars.Mars.CANISTER.get(), dev.holyalt.pocketsun.mars.Mars.TITANIUM_PLATE.get(), dev.holyalt.pocketsun.mars.Mars.TITANIUM_PLATE.get(),
                    dev.holyalt.pocketsun.mars.Mars.FIN.get(), dev.holyalt.pocketsun.mars.Mars.TANK.get(), dev.holyalt.pocketsun.mars.Mars.FIN.get(), dev.holyalt.pocketsun.mars.Mars.ENGINE.get()};
            var m2 = new net.minecraft.world.item.Item[]{Mars.NOSE_2.get(), Mars.FILTER_2.get(), Mars.PHOBOSITE_PLATE.get(), Mars.FIN_2.get(), Mars.TANK_2.get(), Mars.ENGINE_2.get()};
            net.minecraft.world.item.Item[] icons2 = {m2[0], m2[1], Mars.CANISTER.get(), m2[2], m2[2], m2[3], m2[4], m2[3], m2[5]};
            var m3 = new net.minecraft.world.item.Item[]{Mars.NOSE_3.get(), Mars.FILTER_3.get(), Mars.CANISTER.get(), Mars.REFRACTORY_PLATE.get(), Mars.REFRACTORY_PLATE.get(), Mars.FIN_3.get(), Mars.TANK_3.get(), Mars.FIN_3.get(), Mars.ENGINE_3.get()};
            var m4 = new net.minecraft.world.item.Item[]{Mars.NOSE_4.get(), Mars.FILTER_4.get(), Mars.CANISTER.get(), Mars.SOLAR_PLATE.get(), Mars.SOLAR_PLATE.get(), Mars.FIN_4.get(), Mars.TANK_4.get(), Mars.FIN_4.get(), Mars.ENGINE_4.get()};
            var m5 = new net.minecraft.world.item.Item[]{Mars.NOSE_5.get(), Mars.FILTER_5.get(), Mars.CANISTER.get(), Mars.GALILEAN_PLATE.get(), Mars.GALILEAN_PLATE.get(), Mars.FIN_5.get(), Mars.TANK_5.get(), Mars.FIN_5.get(), Mars.ENGINE_5.get()};
            var m8 = new net.minecraft.world.item.Item[]{Mars.NOSE_8.get(), Mars.FILTER_8.get(), Mars.CANISTER.get(), Mars.ABYSSAL_PLATE.get(), Mars.ABYSSAL_PLATE.get(), Mars.FIN_8.get(), Mars.TANK_8.get(), Mars.FIN_8.get(), Mars.ENGINE_8.get()};
            var m9 = new net.minecraft.world.item.Item[]{Mars.NOSE_9.get(), Mars.FILTER_9.get(), Mars.CANISTER.get(), Mars.DAWN_PLATE.get(), Mars.DAWN_PLATE.get(), Mars.FIN_9.get(), Mars.RELICS.get(2).get(), Mars.FIN_9.get(), Mars.ENGINE_9.get()};
            var m7 = new net.minecraft.world.item.Item[]{Mars.NOSE_7.get(), Mars.FILTER_7.get(), Mars.CANISTER.get(), Mars.SKYSTEEL_PLATE.get(), Mars.SKYSTEEL_PLATE.get(), Mars.FIN_7.get(), Mars.TANK_7.get(), Mars.FIN_7.get(), Mars.ENGINE_7.get()};
            var m6 = new net.minecraft.world.item.Item[]{Mars.NOSE_6.get(), Mars.FILTER_6.get(), Mars.CANISTER.get(), Mars.RINGSTEEL_PLATE.get(), Mars.RINGSTEEL_PLATE.get(), Mars.FIN_6.get(), Mars.TANK_6.get(), Mars.FIN_6.get(), Mars.ENGINE_6.get()};
            int first = Rocket.first(state.stage());
            cells[0][2] = 0;
            for (int i = 0; i < cells.length; i++) {
                int px = cx - 8 + cells[i][0], py = y + cells[i][1];
                boolean built = cells[i][2] < state.stage() - first;
                Glass.panel(g, px - 1, py - 1, 18, 18, 4, 0, 0xA0162230, 0xFF3A6480);
                g.renderItem(new ItemStack(first >= Rocket.EIGHTH ? m9[i] : first >= Rocket.SEVENTH ? m8[i] : first >= Rocket.SIXTH ? m7[i] : first >= Rocket.FIFTH ? m6[i] : first >= Rocket.FOURTH ? m5[i] : first >= Rocket.THIRD ? m4[i] : first >= Rocket.SECOND ? m3[i] : first >= Rocket.FIRST ? icons2[i] : icons[i]), px, py);
                if (!built) g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), px, py, px + 16, py + 16, 0xB0211E29);
                else g.fill(px, py + 15, px + 16, py + 16, 0xFF58FF8C);
            }
            if (state.stage() > 2 && net.minecraft.Util.getMillis() / 150 % 2 == 0) g.fill(cx - 4, y + 164, cx + 4, y + 172, 0xFF3CC4E8);
            int tx = x + 76, ty = y + 27;
            for (int s = first; s < first + Rocket.FIRST; s++) {
                boolean done = s < state.stage(), now = s == state.stage();
                Glass.write(g, Glass.text(Component.translatable("pocketsun.rocket.stage" + (s + 1))), tx + 10, ty, done ? Glass.GREEN : now ? Glass.AMBER : 0xFF5E7284);
                Glass.glow(g, tx + 3, ty + 5, now ? 6 : 4, done ? Glass.GREEN : now ? Glass.AMBER : 0xFF3A5064);
                ty += 13;
                if (!now) continue;
                List<Rocket.Need> needs = Rocket.STAGES.get(s);
                int[] given = {state.a(), state.b(), state.c()};
                for (int i = 0; i < needs.size(); i++) {
                    Rocket.Need need = needs.get(i);
                    ItemStack icon = need.icon().get();
                    Glass.panel(g, tx + 2, ty - 4, 18, 18, 4, 0, 0xA0162230, 0xFF3A6480);
                    g.renderItem(icon, tx + 3, ty - 3);
                    float f = given[i] / (float) need.count();
                    int bx = tx + 24, bw = w - 76 - 24 - 22;
                    Component name = need.name() == null ? icon.getHoverName() : Component.translatable(need.name());
                    Glass.write(g, Glass.small(name), bx, ty - 2, Glass.WHITE);
                    String count = given[i] + "/" + need.count();
                    Glass.write(g, Glass.small(Component.literal(count)), bx + bw - font.width(Glass.small(Component.literal(count))), ty - 2, f >= 1 ? Glass.GREEN : Glass.AMBER);
                    Glass.bar(g, bx, ty + 8, bw, 5, f, f >= 1 ? 0xFF4FC070 : 0xFFE0A040);
                    ty += 19;
                }
                ty += 3;
            }
            if (!ready) {
                for (FormattedCharSequence row : font.split(Glass.small(Component.translatable("pocketsun.rocket.hint")), w - 92)) {
                    g.drawString(font, row, tx, ty + 6, 0xFF93B6D0, false);
                    ty += 10;
                }
            }
            if (ready) {
                // звёздная карта: дальше Марса курс ведёт в неизвестность
                int my = ty + 2, mw = w - 92;
                Glass.panel(g, tx, my, mw, 40, 7, 0.4f, 0xC0142433, 0xFF6CDCFF);
                Glass.glow(g, tx + 24, my + 20, 26, 0xFFFFC060);
                Glass.glow(g, tx + 24, my + 20, 9, 0xFFFFFFFF);
                for (int k = 0; k < 7; k++) Glass.glow(g, tx + 58 + k * (mw - 96) / 7f, my + 20, 3, 0xFF6CDCFF);
                Glass.glow(g, tx + mw - 24, my + 20, 16, 0xFFFFD890);
                int line = my + 46;
                for (FormattedCharSequence row : font.split(Glass.small(Component.translatable("pocketsun.rocket.course")), mw)) {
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
