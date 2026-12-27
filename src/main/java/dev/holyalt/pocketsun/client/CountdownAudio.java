package dev.holyalt.pocketsun.client;

import dev.holyalt.pocketsun.Timeline;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class CountdownAudio {
    private static final List<SoundInstance> playing = new ArrayList<>();
    private static int stage = -1;
    private static boolean last;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        float elapsed = ClientSun.elapsed(0, 1, Timeline.DURATION);
        if (elapsed < 0) {
            if (stage >= 0 || last) {
                playing.forEach(mc.getSoundManager()::stop);
                playing.clear();
                stage = -1;
                last = false;
            }
            return;
        }
        mc.getMusicManager().stopPlaying();
        int now = Timeline.stage(elapsed);
        if (now > stage) {
            stage = now;
            // хто зайшов посеред етапу, почує музику з наступного
            if (elapsed - now * Timeline.STAGE_TICKS < 100) playing.add(Sounds.play("music_" + now, SoundSource.RECORDS));
        }
        if (!last && elapsed >= Timeline.DURATION - 200) {
            last = true;
            playing.add(Sounds.play("last_seconds", SoundSource.MASTER));
        }
    }
}
