package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rover;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Приборная панель марсохода: корпус, заряд, скорость. Видна водителю и тому, кто смотрит на машину вблизи. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class RoverPanel {
    private static final int W = 146, H = 58;
    private static Rover rover;
    private static boolean driving;
    /** Плавные показания: появление панели, корпус, заряд, скорость, изменение заряда в секунду. */
    private static float show, hull, charge, speed, rate;
    private static int lastEnergy, sample, flash;
    private static float lastHealth;

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            rover = null;
            show = 0;
            return;
        }
        if (mc.isPaused()) return;
        Rover now = null;
        driving = mc.player.getVehicle() instanceof Rover;
        if (mc.player.getVehicle() instanceof Rover own) now = own;
        else if (mc.crosshairPickEntity instanceof Rover seen && !seen.derelict()) now = seen;
        if (now != null && now != rover) {
            rover = now;
            hull = now.getHealth() / now.getMaxHealth();
            charge = now.energy() / (float) Rover.FULL;
            lastEnergy = now.energy();
            lastHealth = now.getHealth();
            speed = rate = sample = flash = 0;
        }
        show = Mth.clamp(show + (now != null ? 0.14f : -0.14f), 0, 1);
        if (rover == null || show <= 0) {
            rover = null;
            return;
        }
        hull += (rover.getHealth() / rover.getMaxHealth() - hull) * 0.25f;
        charge += (rover.energy() / (float) Rover.FULL - charge) * 0.25f;
        double dx = rover.getX() - rover.xo, dz = rover.getZ() - rover.zo;
        speed += ((float) Math.sqrt(dx * dx + dz * dz) * 72 - speed) * 0.25f;
        if (rover.getHealth() < lastHealth - 0.1f) flash = 12;
        lastHealth = rover.getHealth();
        if (flash > 0) flash--;
        if (++sample >= 60) {
            rate = (rover.energy() - lastEnergy) / 3f;
            lastEnergy = rover.energy();
            sample = 0;
            if (driving && charge < 0.1f) Sounds.play("air_alarm", SoundSource.PLAYERS, 0.25f);
        }
    }

    /** Ряд сердец лошади марсоходу не нужен. */
    @SubscribeEvent
    static void hearts(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.VEHICLE_HEALTH) && Minecraft.getInstance().player != null && Minecraft.getInstance().player.getVehicle() instanceof Rover) event.setCanceled(true);
    }

    @SubscribeEvent
    static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (rover == null || show <= 0 || mc.options.hideGui || mc.player == null) return;
        GuiGraphics g = event.getGuiGraphics();
        float slide = 1 - (1 - show) * (1 - show);
        int x = g.guiWidth() - W - 5, y = g.guiHeight() - H - 5;
        // на узком экране панель поднимается над полоской предметов и сытостью
        if (x < g.guiWidth() / 2 + 95) y -= 48;
        g.pose().pushPose();
        g.pose().translate((1 - slide) * (W + 12), 0, 0);
        long time = mc.level.getGameTime();
        MarsUi.panel(g, x, y, W, H);
        if (flash > 0 && flash / 3 % 2 == 1) g.fill(x + 2, y + 2, x + W - 2, y + H - 2, 0x60E03020);

        // окошко с машиной на чертёжной сетке
        int ix = x + 7, iy = y + 7, is = 34;
        g.fill(ix - 1, iy - 1, ix + is + 1, iy + is + 1, 0xFF14121A);
        g.fill(ix, iy, ix + is, iy + is, 0xFF16365C);
        for (int k = 4; k < is; k += 6) {
            g.fill(ix + k, iy, ix + k + 1, iy + is, 0xFF24508A);
            g.fill(ix, iy + k, ix + is, iy + k + 1, 0xFF24508A);
        }
        g.pose().pushPose();
        g.pose().translate(ix + 1, iy + 1 + (speed > 1 && time % 4 < 2 ? 1 : 0), 0);
        g.pose().scale(2, 2, 1);
        g.renderItem(new ItemStack(Mars.ROVER_ITEMS.get(rover.kind).get()), 0, 0);
        g.pose().popPose();
        int lamp = !driving && !rover.working() ? 0xFF6A6875 : charge < 0.1f ? time / 6 % 2 == 0 ? 0xFFFF5040 : 0xFF5A1F24 : 0xFF58FF8C;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(ix + is - 5, iy + 1, ix + is - 1, iy + 5, 0xFF14121A);
        g.fill(ix + is - 4, iy + 2, ix + is - 2, iy + 4, lamp);
        g.pose().popPose();

        int bx = x + 58, bw = W - 65;
        // в панели хватает собственного имени машины
        String name = rover.getDisplayName().getString();
        int from = name.indexOf('«'), to = name.indexOf('»');
        if (from >= 0 && to > from) name = name.substring(from + 1, to);
        g.drawString(mc.font, mc.font.plainSubstrByWidth(name, W - 54), x + 47, y + 6, 0xFFF8B456, false);
        heart(g, x + 47, y + 18, hull < 0.3f && time / 6 % 2 == 0);
        bar(g, mc, bx, y + 17, bw, hull, hull > 0.6f ? 0xFF4FC070 : hull > 0.3f ? 0xFFE0A040 : 0xFFD04030, Mth.ceil(rover.getHealth()) + " / " + Mth.ceil(rover.getMaxHealth()));
        bolt(g, x + 47, y + 30, charge < 0.1f && time / 6 % 2 == 0);
        String left = Math.round(charge * 100) + "%";
        if (rate < -1) {
            int seconds = (int) (rover.energy() / -rate);
            left += String.format("  %d:%02d", seconds / 60, seconds % 60);
        }
        bar(g, mc, bx, y + 29, bw, charge, charge > 0.1f ? 0xFF2FA4DC : 0xFFD04030, left);
        // бегущие метки: заряд растёт или тратится
        if (rate > 1 || rate < -1) {
            int shift = (int) (time / 2 % 8);
            for (int k = 0; k < 3; k++) {
                int px = bx + 4 + (rate > 0 ? k * 8 + shift : 24 - k * 8 - shift);
                if (px > bx + 1 && px < bx + bw * charge - 4) for (int j = 0; j < 3; j++) g.fill(px + (rate > 0 ? j : 2 - j), y + 31 + j, px + (rate > 0 ? j : 2 - j) + 1, y + 36 - j, 0x90FFFFFF);
            }
        }
        // нижняя строка: скорость и состояние
        String key = hull < 0.3f ? "hull_low" : charge < 0.1f ? "charge_low" : rate > 1 ? "sun" : driving ? "drive" : rover.working() ? "search" : "idle";
        int color = hull < 0.3f || charge < 0.1f ? 0xFFFF7A5C : rate > 1 ? 0xFFFFD27A : 0xFF93B6D0;
        if (driving) {
            String v = Component.translatable("pocketsun.rover.hud.speed", Math.round(speed)).getString();
            g.drawString(mc.font, v, ix + (is - mc.font.width(v)) / 2, y + 43, 0xFFC0FBFF, false);
        }
        g.drawString(mc.font, mc.font.plainSubstrByWidth(Component.translatable("pocketsun.rover.hud." + key).getString(), W - 54), x + 47, y + 42, color, false);
        g.pose().popPose();
    }

    /** Полоса из десяти делений со значением поверх. */
    private static void bar(GuiGraphics g, Minecraft mc, int x, int y, int w, float level, int color, String text) {
        g.fill(x - 1, y - 1, x + w + 1, y + 11, 0xFF14121A);
        g.fill(x, y, x + w, y + 10, 0xFF211E29);
        int full = Math.round(w * Mth.clamp(level, 0, 1));
        g.fill(x, y, x + full, y + 10, color);
        g.fill(x, y, x + full, y + 2, 0x50FFFFFF);
        g.fill(x, y + 8, x + full, y + 10, 0x40000000);
        for (int k = 1; k < 10; k++) g.fill(x + w * k / 10, y, x + w * k / 10 + 1, y + 10, 0x7014121A);
        if (full > 1 && full < w) g.fill(x + full - 1, y, x + full, y + 10, 0xC0FFFFFF);
        g.drawString(mc.font, text, x + (w - mc.font.width(text)) / 2, y + 1, 0xFFFFFFFF, true);
    }

    private static final String[] WRENCH = {".##.##..", "#..#..#.", "#.....#.", ".#...#..", "..#.#...", "...#...."};

    private static void heart(GuiGraphics g, int x, int y, boolean dim) {
        for (int j = 0; j < WRENCH.length; j++)
            for (int i = 0; i < 7; i++) {
                int a = WRENCH[j].indexOf('#'), b = WRENCH[j].lastIndexOf('#');
                if (i < a || i > b || j == 0 && i == 3) continue;
                g.fill(x + i, y + j + 1, x + i + 1, y + j + 2, dim ? 0xFF5A1F24 : WRENCH[j].charAt(i) == '#' ? 0xFF8E2A24 : i < 3 && j < 3 ? 0xFFFF9A80 : 0xFFE0483A);
            }
    }

    private static final String[] BOLT = {"...##", "..##.", ".##..", "#####", "..##.", ".##..", "##..."};

    private static void bolt(GuiGraphics g, int x, int y, boolean dim) {
        for (int j = 0; j < BOLT.length; j++)
            for (int i = 0; i < 5; i++) if (BOLT[j].charAt(i) == '#') g.fill(x + i + 1, y + j, x + i + 2, y + j + 1, dim ? 0xFF5A1F24 : j < 4 ? 0xFFFFE08C : 0xFFF0A830);
    }
}
