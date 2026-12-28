package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.audio.Channel;
import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import dev.holyalt.pocketsun.mars.Oxygen;
import dev.holyalt.pocketsun.mixin.ChannelAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

/**
 * Звук в скафандре. Снаружи почти вакуум: всё доносится глухо, через ботинки и стекло шлема.
 * Настоящий фильтр низких частот OpenAL срезает верх; своё дыхание и датчики слышны ясно.
 */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class SuitSound {
    /** 0 - без шлема, 1 - шлем в воздухе базы, 2 - шлем под открытым небом, 3 - плотный воздух Венеры. Читает звуковой поток. */
    private static volatile int mode;
    private static int filter = -1;
    private static boolean broken;
    private static int breath, beep;
    private static float effort;

    static void off() {
        mode = 0;
    }

    static void tick(Minecraft mc, MarsNetwork.Status status) {
        boolean helmet = PocketSun.SUIT_SOUND.get() && status != null && Oxygen.hasHelmet(mc.player) && !mc.player.isSpectator();
        mode = !helmet ? 0 : status.safe() ? 1 : VenusClient.here(mc) ? 3 : 2;
        if (mode < 2) {
            breath = 20;
            return;
        }
        // после бега дышится чаще и громче
        effort += ((mc.player.isSprinting() ? 1 : mc.player.getHealth() < mc.player.getMaxHealth() * 0.4f ? 0.6f : 0) - effort) * 0.012f;
        float thin = status.air() < 2400 ? 0.5f : 0;
        if (--breath <= 0) {
            float hard = Math.min(1, effort + thin);
            Sounds.play("breath", SoundSource.PLAYERS, 0.16f + 0.42f * hard, 0.96f + 0.22f * hard);
            breath = (int) (118 - 54 * hard);
        }
        if (--beep <= 0) {
            Sounds.play("suit_beep", SoundSource.PLAYERS, status.storm() ? 0.20f : 0.10f, status.storm() ? 1.12f : 1);
            beep = status.storm() ? 90 : 240;
        }
    }

    private static boolean outside(SoundInstance sound) {
        SoundSource source = sound.getSource();
        if (source == SoundSource.MUSIC || source == SoundSource.VOICE || source == SoundSource.MASTER || source == SoundSource.RECORDS) return false;
        String path = sound.getLocation().getPath();
        if (sound.getLocation().getNamespace().equals("pocketsun") && (path.equals("breath") || path.equals("air_alarm") || path.equals("suit_beep") || path.equals("static"))) return false;
        return !path.startsWith("ui.");
    }

    private static void apply(SoundInstance sound, Channel channel) {
        int now = mode;
        if (broken || now == 0 || sound == null || !outside(sound) || !((Object) channel instanceof ChannelAccessor access)) return;
        try {
            if (filter < 0) {
                if (!ALC10.alcIsExtensionPresent(ALC10.alcGetContextsDevice(ALC10.alcGetCurrentContext()), "ALC_EXT_EFX")) {
                    broken = true;
                    return;
                }
                filter = EXTEfx.alGenFilters();
                EXTEfx.alFilteri(filter, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
            }
            // источник запоминает значения фильтра в момент подключения, поэтому одного хватает на все звуки
            EXTEfx.alFilterf(filter, EXTEfx.AL_LOWPASS_GAIN, now == 2 ? 0.55f : now == 3 ? 0.95f : 0.85f);
            EXTEfx.alFilterf(filter, EXTEfx.AL_LOWPASS_GAINHF, now == 2 ? 0.035f : now == 3 ? 0.12f : 0.28f);
            // в воздухе, который плотнее земного в девяносто раз, всё звучит ниже и гуще
            if (now == 3) channel.setPitch(sound.getPitch() * 0.8f);
            AL11.alSourcei(access.pocketsun$source(), EXTEfx.AL_DIRECT_FILTER, filter);
            int error = AL10.alGetError();
            if (error != AL10.AL_NO_ERROR) {
                broken = true;
                System.out.println("[Collapse planet] suit sound filter is off, OpenAL error " + error);
            }
        } catch (Throwable error) {
            broken = true;
        }
    }

    @SubscribeEvent
    public static void sound(PlaySoundSourceEvent event) {
        apply(event.getSound(), event.getChannel());
    }

    @SubscribeEvent
    public static void stream(PlayStreamingSourceEvent event) {
        apply(event.getSound(), event.getChannel());
    }

    /** Для проверки: работает ли фильтр. */
    static String state() {
        return "mode " + mode + " filter " + filter + " broken " + broken;
    }
}
