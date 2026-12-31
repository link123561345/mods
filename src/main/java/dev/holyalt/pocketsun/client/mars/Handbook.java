package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rover;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Справочник: слева подписанные разделы по главам, справа короткие пункты вместо сплошного текста. */
final class Handbook extends Screen implements MarsScreens.Held {
    private static final String[] GROUPS = {"survive", "base", "travel", "mars", "revive", "venus", "mercury", "planet4", "far", "jovian", "saturn", "ice", "kuiper", "parts", "network"};
    private static final int[][] PAGES = {{1, 2, 3, 8, 14, 16}, {13, 5, 17, 69, 70, 27, 28}, {6, 9, 18, 21, 22, 29, 30}, {4, 7, 10, 11, 12, 15}, {19, 20, 23}, {24, 25, 26}, {31, 32, 33}, {34, 39, 35, 40, 41, 36, 37, 38}, {42, 43, 44}, {48, 49, 50, 51, 52, 53, 54, 55, 56, 57}, {58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 71, 72, 73}, {74, 75, 76, 77, 78, 79, 82, 80, 81}, {83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 103}, {94, 95, 96, 102, 101, 97, 98, 100, 99}, {45, 46, 47}};
    private static final int LIST = 132, ROW = 17, HEAD = 15;
    private static int page = 1;
    private static float listAim;
    private final ItemStack[] icons = {new ItemStack(Mars.HELMET.get()), new ItemStack(Mars.GENERATOR.get()), new ItemStack(Mars.HYDROPONIC.get()), new ItemStack(Mars.TITANIUM.get()),
                           new ItemStack(Mars.SOLAR.get()), new ItemStack(Mars.FIN.get()), new ItemStack(Mars.SCANNER.get()), new ItemStack(Mars.CRUST.get()), new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.TWIN).get()), new ItemStack(Mars.OXYFRUIT.get()), new ItemStack(Mars.CARVED_SUN_BRICK.get()), new ItemStack(BuiltInRegistries.ITEM.get(Mars.id("rust_hopper_spawn_egg"))), new ItemStack(Mars.DOME_KIT.get()), new ItemStack(Mars.SEISMOGRAPH.get()), new ItemStack(Mars.IRIDIUM_ORE.get()), new ItemStack(Mars.ROD.get()), new ItemStack(Mars.METHANE_CELL.get()), new ItemStack(Mars.MAGLEV_ENGINE.get()), new ItemStack(Mars.GREENHOUSE_CORE.get()), new ItemStack(Mars.ORBITAL_MIRROR.get()), new ItemStack(Mars.PHOBOSITE_ORE.get()), new ItemStack(Mars.CRYSTAL_ROD.get()), new ItemStack(Mars.FRIEND.get()), new ItemStack(Mars.VENUS_CRYSTAL.get()), new ItemStack(Mars.EMBER_CLUSTER.get()), new ItemStack(Mars.TUNGSTEN_GLASS.get()), new ItemStack(Mars.THERMO.get()), new ItemStack(Mars.STATION.get()), new ItemStack(Mars.CARGO_ROCKET.get()), new ItemStack(Mars.EXPEDITION_JOURNAL.get()), new ItemStack(Mars.ENGINE_3.get()), new ItemStack(Mars.JETPACK.get()), new ItemStack(Mars.SOLAR_3.get()), new ItemStack(Mars.MERCURY_ROCK.get()), new ItemStack(Mars.CORE_ORE.get()), new ItemStack(Mars.SOLAR_FORGE.get()), new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(Mars.id("solar_pickaxe"))), new ItemStack(Mars.ENGINE_4.get()), new ItemStack(Mars.CLIMATE.get()), new ItemStack(Mars.CHROMIUM_ORE.get()), new ItemStack(Mars.LIVING_IRON.get()), new ItemStack(Mars.ASTEROID_STONE.get()), new ItemStack(Mars.PLATINUM.get()), new ItemStack(Mars.MAGNET_SHIELD.get()), new ItemStack(Mars.TERMINAL.get()), new ItemStack(Mars.CARGO_ROCKET.get()), new ItemStack(Mars.COPPER_PLATE.get()),
            new ItemStack(Mars.JOVIAN_GAS.get()), new ItemStack(Mars.LASER.get()), new ItemStack(Mars.RED_SULFUR.get()), new ItemStack(Mars.BRIGHT_SALT.get()), new ItemStack(Mars.YELLOW_SULFUR.get()), new ItemStack(Mars.EUROPA_RED_ICE.get()), new ItemStack(Mars.CRYO_SPROUT_ITEM.get()), new ItemStack(Mars.GALILEAN.get()), new ItemStack(Mars.TELESCOPE.get()), new ItemStack(Mars.FUSION_ROD.get()),
            new ItemStack(Mars.CHESTPLATE_5.get()), new ItemStack(Mars.SATURN_GAS.get()), new ItemStack(Mars.LIQUID_HELIUM.get()), new ItemStack(Mars.DUST_B.get()), new ItemStack(Mars.KRONIUM_FRAGMENT.get()), new ItemStack(Mars.THOLIN_SAND.get()), new ItemStack(Mars.AMBER_BULB.get()), new ItemStack(Mars.IAPETUS_DUST.get()), new ItemStack(Mars.RINGSTEEL.get()), new ItemStack(Mars.VOYAGER_TABLET.get()), new ItemStack(Mars.HELION_ROD.get()),
            new ItemStack(Mars.AMPLIFIERS.get(0).get()), new ItemStack(Mars.FIELD_GENERATOR.get()), new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.NAUTILUS).get()), new ItemStack(Mars.METHANE_BUCKET.get()), new ItemStack(Mars.CRYO_GEYSER.get()), new ItemStack(Mars.SUPERIONIC_ICE.get()), new ItemStack(Mars.MIRANDA_RIDGE.get()), new ItemStack(Mars.CAELIUM.get()), new ItemStack(Mars.SUPERIONIC_ROD.get()), new ItemStack(Mars.NEPTUNIUM_FRAGMENT.get()), new ItemStack(Mars.NITROGEN_SNOW.get()), new ItemStack(Mars.ANTIMATTER.get()), new ItemStack(Mars.SYSTEM_CORE.get()),
            new ItemStack(Mars.STORM_CRYSTAL.get()), new ItemStack(Mars.ENGINE_8.get()), new ItemStack(Mars.CHESTPLATE_7.get()), new ItemStack(Mars.RELIC_DRILL.get()), new ItemStack(Mars.RELICS.get(0).get()), new ItemStack(Mars.RELICS.get(1).get()), new ItemStack(Mars.RELICS.get(2).get()), new ItemStack(Mars.RELICS.get(3).get()), new ItemStack(Mars.RELICS.get(4).get()), new ItemStack(Mars.DAWNSTEEL.get()), new ItemStack(Mars.CORE_9.get()), new ItemStack(Mars.DAWN_BLOCK.get()),
            new ItemStack(Mars.CHIPS.get(0).get()), new ItemStack(Mars.GYRO.get()), new ItemStack(Mars.GRAND_TABLE.get()), new ItemStack(Mars.MINER_CRAFT.get()), new ItemStack(Mars.STATION_YARD.get()), new ItemStack(Mars.EXPEDITION_LOG.get()), new ItemStack(Mars.MAGNET_BRACELET.get()), new ItemStack(Mars.GLOW_PILLAR.get()), new ItemStack(Mars.MECH_FORGE.get()), new ItemStack(Mars.EARTH_CRADLE.get())};
    private int x, y, w, h;
    private float list = listAim, text, textAim;
    private long turned = net.minecraft.Util.getNanos();

    Handbook() {
        super(Component.translatable("item.pocketsun.colonist_guide"));
    }

    @Override
    protected void init() {
        w = Math.min(width - 12, 480);
        h = Math.min(height - 10, 290);
        x = (width - w) / 2;
        y = (height - h) / 2;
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
        // стрелками листают по порядку глав
        if (key == 264 || key == 265) {
            List<Integer> all = new ArrayList<>();
            for (int[] group : PAGES) for (int p : group) if (known(p)) all.add(p);
            turn(all.get(Math.floorMod(all.indexOf(page) + (key == 264 ? 1 : -1), all.size())));
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private static boolean known(int page) {
        return net.minecraft.client.resources.language.I18n.exists("pocketsun.guide." + page + ".title");
    }

    private void turn(int to) {
        if (page == to) return;
        page = to;
        text = textAim = 0;
        turned = net.minecraft.Util.getNanos();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
        int at = place(to);
        if (at < listAim) listAim = at;
        if (at + ROW > listAim + h - 40) listAim = at + ROW - h + 40;
    }

    /** Высота раздела в списке. */
    private static int place(int wanted) {
        int at = 0;
        for (int[] group : PAGES) {
            if (!shown(group)) continue;
            at += HEAD;
            for (int p : group) {
                if (!known(p)) continue;
                if (p == wanted) return at;
                at += ROW;
            }
            at += 4;
        }
        return at;
    }

    private static boolean shown(int[] group) {
        for (int p : group) if (known(p)) return true;
        return false;
    }

    private int under(double mouseX, double mouseY) {
        if (mouseX < x + 8 || mouseX > x + LIST || mouseY < y + 28 || mouseY > y + h - 10) return -1;
        for (int[] group : PAGES) for (int p : group) if (known(p)) {
            float top = y + 30 + place(p) - list;
            if (mouseY >= top && mouseY < top + ROW) return p;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int p = under(mouseX, mouseY);
        if (p > 0) {
            turn(p);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        if (mouseX < x + LIST + 6) listAim -= (float) dy * 34;
        else textAim -= (float) dy * 26;
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        listAim = Mth.clamp(listAim, 0, Math.max(0, place(-1) - (h - 42)));
        list += (listAim - list) * 0.3f;
        text += (textAim - text) * 0.3f;
        Glass.panel(g, x, y, w, h, 10, 0.3f);
        // название не шире списка, иначе наезжает на картинку раздела
        Component head = Glass.text(title);
        float size = Math.min(1.15f, (LIST - 14f) / font.width(head));
        g.pose().pushPose();
        g.pose().translate(x + 12, y + 14, 0);
        g.pose().scale(size, size, 1);
        Glass.write(g, head, 0, 0, 0xFFFFE9CC);
        g.pose().popPose();
        int hover = under(mouseX, mouseY);
        g.enableScissor(x + 6, y + 28, x + LIST + 4, y + h - 9);
        int at = 0;
        for (int i = 0; i < PAGES.length; i++) {
            if (!shown(PAGES[i])) continue;
            float top = y + 30 + at - list;
            Glass.write(g, Glass.small(Component.translatable("pocketsun.guide.group." + GROUPS[i])), x + 12, top + 4, Glass.AMBER);
            at += HEAD;
            for (int p : PAGES[i]) {
                if (!known(p)) continue;
                top = y + 30 + at - list;
                at += ROW;
                if (top < y + 8 || top > y + h) continue;
                boolean here = p == page;
                if (here || p == hover) Glass.panel(g, x + 9, top, LIST - 10, ROW - 2, 5, here ? 0.6f : 0.3f, here ? 0xE0183246 : 0x90142434, here ? Glass.CYAN : MarsUi.EDGE);
                g.pose().pushPose();
                g.pose().translate(x + 13, top + 1.5f, 0);
                g.pose().scale(0.75f, 0.75f, 0.75f);
                g.renderItem(icons[p - 1], 0, 0);
                g.pose().popPose();
                Component name = Glass.small(Component.translatable("pocketsun.guide." + p + ".title"));
                float fit = Math.min(1, (LIST - 36f) / font.width(name));
                g.pose().pushPose();
                g.pose().translate(x + 29, top + 4 + 4 * (1 - fit), 0);
                g.pose().scale(fit, fit, 1);
                Glass.write(g, name, 0, 0, here ? 0xFFFFFFFF : 0xFFC4D4E0);
                g.pose().popPose();
            }
            at += 4;
        }
        g.flush();
        g.disableScissor();
        article(g);
    }

    private static String capital(String text) {
        return text.isEmpty() ? text : text.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + text.substring(1);
    }

    /** Раздел: картинка, название и пункты. Начало пункта до двоеточия выделено. */
    private void article(GuiGraphics g) {
        int left = x + LIST + 14, wide = w - LIST - 28, top = y + 14, bottom = y + h - 12;
        float in = Mth.clamp((net.minecraft.Util.getNanos() - turned) / 0.28e9f, 0, 1), rest = (1 - in) * (1 - in);
        int alpha = Math.max(16, (int) (255 * (1 - rest))) << 24;
        Glass.panel(g, left - 4, top, 30, 30, 7, 0.4f, 0xE0122030, 0xFF3E7896);
        g.pose().pushPose();
        g.pose().translate(left - 1, top + 3, 0);
        g.pose().scale(1.5f, 1.5f, 1);
        g.renderItem(icons[page - 1], 0, 0);
        g.pose().popPose();
        Component name = Glass.title(Component.translatable("pocketsun.guide." + page + ".title"));
        float fit = Math.min(1, (wide - 36f) / font.width(name));
        g.pose().pushPose();
        g.pose().translate(left + 34 + rest * 12, top + 12, 0);
        g.pose().scale(fit, fit, 1);
        Glass.write(g, name, 0, 0, alpha | 0xFFE9CC);
        g.pose().popPose();
        top += 38;
        int full = 0;
        g.enableScissor(left - 6, top - 2, x + w - 6, bottom + 2);
        String[] points = Component.translatable("pocketsun.guide." + page + ".text").getString().split("\n");
        for (int i = 0; i < points.length; i++) {
            float show = Mth.clamp(in * (points.length + 2) - i, 0, 1);
            int cut = points[i].indexOf(": ");
            boolean lead = cut > 0 && cut < 34;
            List<FormattedCharSequence> rows = font.split(Glass.text(lead ? capital(points[i].substring(cut + 2)) : points[i]), wide - 16);
            int tall = rows.size() * 11 + (lead ? 11 : 0) + 7;
            float py = top + full - text + (1 - show) * 5;
            full += tall + 4;
            int a = Math.max(16, (int) (255 * show)) << 24;
            Glass.panel(g, left - 2, py, wide + 2, tall, 6, 0, 0x90142030, 0x902F5468);
            g.fill(left - 2, (int) py + 4, left, (int) py + tall - 4, a | 0x58C8E8);
            float ty = py + 4;
            if (lead) {
                Glass.write(g, Glass.text(points[i].substring(0, cut)), left + 7, ty, a | 0xFFC070);
                ty += 11;
            }
            for (FormattedCharSequence row : rows) {
                g.drawString(font, row, left + 7, ty, a | 0xD4E0EA, false);
                ty += 11;
            }
        }
        g.flush();
        g.disableScissor();
        textAim = Mth.clamp(textAim, 0, Math.max(0, full - (bottom - top)));
        if (full > bottom - top) {
            int room = bottom - top, size = Math.max(14, room * room / full);
            Glass.bar(g, x + w - 9, top + (room - size) * (text / Math.max(1, full - room)), 3, size, 1, 0xFF3E7896);
        }
    }
}
