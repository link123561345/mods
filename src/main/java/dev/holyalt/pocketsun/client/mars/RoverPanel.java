package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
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
        Glass.panel(g, ix, iy, is, is, 6, 0.2f, 0xE0122E50, 0xFF4C90C0);
        g.pose().pushPose();
        g.pose().translate(ix + 1, iy + 1 + (speed > 1 && time % 4 < 2 ? 1 : 0), 0);
        g.pose().scale(2, 2, 1);
        g.renderItem(new ItemStack(Mars.ROVER_ITEMS.get(rover.kind).get()), 0, 0);
        g.pose().popPose();
        int lamp = !driving && !rover.working() ? 0xFF6A6875 : charge < 0.1f ? time / 6 % 2 == 0 ? 0xFFFF5040 : 0xFF5A1F24 : 0xFF58FF8C;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        Glass.glow(g, ix + is - 4, iy + 4, 5, lamp);
        Glass.glow(g, ix + is - 4, iy + 4, 2.4f, lamp);
        g.pose().popPose();

        int bx = x + 58, bw = W - 65;
        // в панели хватает собственного имени машины
        String name = rover.getDisplayName().getString();
        int from = name.indexOf('«'), to = name.indexOf('»');
        if (from >= 0 && to > from) name = name.substring(from + 1, to);
        Glass.write(g, Glass.text(name), x + 47, y + 5, Glass.AMBER);
        Glass.glow(g, x + 51, y + 22, 5, hull < 0.3f && time / 6 % 2 == 0 ? 0xFF5A1F24 : Glass.RED);
        bar(g, mc, bx, y + 17, bw, hull, hull > 0.6f ? 0xFF4FC070 : hull > 0.3f ? 0xFFE0A040 : 0xFFD04030, Mth.ceil(rover.getHealth()) + " / " + Mth.ceil(rover.getMaxHealth()));
        Glass.glow(g, x + 51, y + 34, 5, charge < 0.1f && time / 6 % 2 == 0 ? 0xFF5A1F24 : 0xFFFFE08C);
        String left = Math.round(charge * 100) + "%";
        if (rate < -1) {
            int seconds = (int) (rover.energy() / -rate);
            left += String.format("  %d:%02d", seconds / 60, seconds % 60);
        }
        bar(g, mc, bx, y + 29, bw, charge, charge > 0.1f ? 0xFF2FA4DC : 0xFFD04030, left);
        // бегущий огонёк: заряд растёт или тратится
        if (rate > 1 || rate < -1) {
            float k = time % 24 / 24f;
            Glass.glow(g, bx + (rate > 0 ? k : 1 - k) * bw * charge, y + 34, 5, 0x90FFFFFF);
        }
        // нижняя строка: скорость и состояние
        String key = hull < 0.3f ? "hull_low" : charge < 0.1f ? "charge_low" : rate > 1 ? "sun" : driving ? "drive" : rover.working() ? "search" : "idle";
        int color = hull < 0.3f || charge < 0.1f ? 0xFFFF7A5C : rate > 1 ? 0xFFFFD27A : 0xFF93B6D0;
        if (driving) {
            String v = Component.translatable("pocketsun.rover.hud.speed", Math.round(speed)).getString();
            Glass.centre(g, Glass.small(Component.literal(v)), ix + is / 2f, y + 44, Glass.CYAN);
        }
        Glass.write(g, Glass.small(Component.translatable("pocketsun.rover.hud." + key)), x + 47, y + 44, color);
        g.pose().popPose();
    }

    /** Полоса со значением поверх. */
    private static void bar(GuiGraphics g, Minecraft mc, int x, int y, int w, float level, int color, String text) {
        Glass.panel(g, x, y, w, 10, 4, 0, 0xE0060C14, MarsUi.EDGE);
        int full = Math.round((w - 2) * Mth.clamp(level, 0, 1));
        g.fillGradient(x + 1, y + 1, x + 1 + full, y + 9, color, color & 0xFFFFFF | 0x90000000);
        Component c = Glass.small(Component.literal(text));
        Glass.centre(g, c, x + w / 2f + 0.5f, y + 1.5f, 0xB0000000);
        Glass.centre(g, c, x + w / 2f, y + 1, 0xFFFFFFFF);
    }
}
