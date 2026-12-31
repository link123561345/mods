package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.MachineMenu;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Observatory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Взгляд в телескоп: мышь ведёт трубу, колесо наводит резкость. Цель надо удержать в середине восемь секунд. */
final class TelescopeScreen extends Screen {
    private static final float HOLD = 160;
    private final MachineMenu menu;
    private final int target;
    private final ScaledScene view = new ScaledScene();
    private float aimX, aimY, wasX, wasY, focus = 0.15f, progress, seed = (float) Math.random() * 40;
    private int age, done;
    private long last;

    TelescopeScreen(MachineMenu menu) {
        super(Component.translatable("block.pocketsun.telescope"));
        this.menu = menu;
        target = Mth.clamp(menu.data.get(4), 0, Observatory.ALL - 1);
    }

    /** Где цель на небе: труба дрожит, спутники ещё и сами быстро движутся. */
    private float drift(float t, boolean up) {
        float fast = 0.010f + 0.004f * target;
        return up ? 0.42f * Mth.sin(t * fast * 1.3f + seed) + 0.03f * Mth.sin(t * 0.11f) : 0.75f * Mth.sin(t * fast + seed * 1.7f) + 0.03f * Mth.cos(t * 0.13f);
    }

    /** Резкость тоже уходит: воздух в трубе остывает. */
    private float sharp(float t) {
        return 0.55f + 0.30f * Mth.sin(t * 0.006f + seed);
    }

    private float offX(float t, float partial) {
        return drift(t, false) - Mth.lerp(partial, wasX, aimX);
    }

    private float offY(float t, float partial) {
        return drift(t, true) - Mth.lerp(partial, wasY, aimY);
    }

    private boolean held(float t) {
        return Math.hypot(offX(t, 1), offY(t, 1)) < 0.13 && Math.abs(focus - sharp(t)) < 0.09f;
    }

    @Override
    public void tick() {
        age++;
        wasX = aimX;
        wasY = aimY;
        // труба тяжёлая: идёт за мышью с задержкой
        double mx = minecraft.mouseHandler.xpos() / minecraft.getWindow().getScreenWidth() * 2 - 1, my = 1 - minecraft.mouseHandler.ypos() / minecraft.getWindow().getScreenHeight() * 2;
        aimX += ((float) mx * 1.1f - aimX) * 0.16f;
        aimY += ((float) my * 0.8f - aimY) * 0.16f;
        if (done > 0) {
            if (++done > 110) onClose();
            return;
        }
        progress = Mth.clamp(progress + (held(age) ? 1 / HOLD : -1 / 500f), 0, 1);
        if (progress >= 1) {
            done = 1;
            PacketDistributor.sendToServer(new MarsNetwork.HubAct(30, target, 0));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SPYGLASS_STOP_USING, 0.7f));
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        focus = Mth.clamp(focus + (float) dy * 0.035f, 0, 1);
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.COMPARATOR_CLICK, 1.4f + focus * 0.4f, 0.2f));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 87 || key == 265) return mouseScrolled(0, 0, 0, 1);
        if (key == 83 || key == 264) return mouseScrolled(0, 0, 0, -1);
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = net.minecraft.Util.getNanos();
        view.measure(last == 0 ? 0 : Math.min(0.1f, (time - last) / 1e9f));
        last = time;
        float part = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), t = age + part, blur = done > 0 ? 0 : Math.abs(focus - sharp(t));
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        if (SunShaders.telescope != null) {
            SunShaders.telescope.safeGetUniform("Path").set((float) target, blur, progress, held(t) || done > 0 ? 1f : 0f);
            view.draw(SunShaders.telescope, width, height, t / 20, done > 0 ? 0 : offX(t, part), done > 0 ? 0 : offY(t, part));
        }
        Glass.write(g, Glass.title(Component.translatable("pocketsun.scope.target." + target)), 16, 14, 0xFFFFE0A0);
        Glass.write(g, Glass.small(Component.translatable("pocketsun.scope.step", target + 1, Observatory.ALL)), 16, 28, Glass.DIM);
        int wide = Math.max(90, width / 2 - Math.round(height * 0.42f) - 24);
        Glass.block(g, Glass.small(Component.translatable(done > 0 ? "pocketsun.scope.found." + target : held(t) ? "pocketsun.scope.hold" : "pocketsun.scope.help")), 16, height / 2 - 30, wide, 10, height - 6, done > 0 ? 0xFFFFE9CC : 0xFFB8CCDC);
        // шкала резкости справа
        int x = width - 22, top = height / 2 - 60;
        g.fill(x, top, x + 3, top + 120, 0x60FFFFFF);
        g.fill(x - 4, top + 119 - Math.round(focus * 118), x + 7, top + 121 - Math.round(focus * 118), blur < 0.09f ? 0xFF7CF0A8 : 0xFFFFC060);
        Glass.centre(g, Glass.small(Component.translatable("pocketsun.scope.focus")), x - 2, top - 12, Glass.DIM);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (minecraft.player != null) minecraft.player.closeContainer();
        else super.onClose();
    }

    @Override
    public void removed() {
        view.close();
    }
}
