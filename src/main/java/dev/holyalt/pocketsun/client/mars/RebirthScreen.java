package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.client.ScaledScene;
import dev.holyalt.pocketsun.client.SunShaders;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/** Последняя сцена: шестеро держат Землю, рана закрывается, остывает кора, возвращаются вода, зелень и огонёк с орбиты. */
final class RebirthScreen extends Screen {
    private static final int END = 61 * 20;
    /** Начало и конец каждой строки в тиках. */
    private static final int[][] LINES = {{50, 135}, {150, 222}, {410, 510}, {530, 620}, {650, 740}, {890, 985}, {1000, 1095}};
    private final ScaledScene view = new ScaledScene();
    private int age;
    private float lookX, lookY;
    private long last;
    private boolean told;
    private SimpleSoundInstance music;

    private RebirthScreen() {
        super(Component.empty());
    }

    static void open() {
        if (PocketSun.SCENES.get()) Minecraft.getInstance().setScreen(new RebirthScreen());
        else leave();
    }

    /** Сервер переносит игрока домой, а там уже ждут титры. */
    private static void leave() {
        EndingClient.homecoming = true;
        PacketDistributor.sendToServer(new MarsNetwork.Action(16));
    }

    @Override
    protected void init() {
        if (music != null) return;
        music = SimpleSoundInstance.forMusic(SoundEvent.createVariableRangeEvent(Mars.id("music_rebirth")));
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(music);
    }

    @Override
    public void tick() {
        if (age % 20 == 0) PacketDistributor.sendToServer(new MarsNetwork.Action(9));
        if (++age >= END && !told) finish();
    }

    private void finish() {
        told = true;
        leave();
    }

    @Override
    public void onClose() {
        // сцену закрывает только переход домой
        if (!told) finish();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return age > 60;
    }

    @Override
    public void removed() {
        view.close();
        if (!told) finish();
        if (music != null) minecraft.getSoundManager().stop(music);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = net.minecraft.Util.getNanos();
        float dt = last == 0 ? 0 : Math.min(0.1f, (time - last) / 1.0e9f), follow = 1 - (float) Math.exp(-dt * 3);
        last = time;
        view.measure(dt);
        lookX += (mouseX * 2f / Math.max(1, width) - 1 - lookX) * follow;
        lookY += (1 - mouseY * 2f / Math.max(1, height) - lookY) * follow;
        float t = Math.min(END, age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        g.fill(0, 0, width, height, 0xFF000000);
        g.flush();
        if (told) {
            g.fill(0, 0, width, height, 0xFFF4F6FA);
            return;
        }
        view.draw(SunShaders.rebirth, width, height, t / 20, lookX, lookY);
        Shots.bars(g, width, height, Math.min(1, (END - t) / 80));
        g.pose().pushPose();
        g.pose().translate(0, 0, 500);
        for (int i = 0; i < LINES.length; i++) {
            if (t < LINES[i][0] || t > LINES[i][1]) continue;
            int alpha = (int) (255 * Shots.ease(Math.min((t - LINES[i][0]) / 18, (LINES[i][1] - t) / 14))), y = height - (int) (height * 0.11f) - 30;
            if (alpha > 8) for (FormattedCharSequence row : font.split(Glass.text(Component.translatable("pocketsun.ending.birth." + (i + 1))), Math.min(width - 40, 380))) {
                g.drawCenteredString(font, row, width / 2, y, alpha << 24 | 0xFFF3DC);
                y += 12;
            }
        }
        // в конце камера ныряет в облака
        float white = Shots.ease((t - END + 44) / 40);
        if (white > 0.02f) g.fill(0, 0, width, height, (int) (255 * white) << 24 | 0xF4F6FA);
        float dark = 1 - Shots.ease(t / 30);
        if (dark > 0.02f) g.fill(0, 0, width, height, (int) (255 * dark) << 24);
        g.pose().popPose();
    }
}
