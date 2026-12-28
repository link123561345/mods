package dev.holyalt.pocketsun.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** Власні звуки мода, відтворюються лише на клієнті. */
public final class Sounds {
    public static SoundInstance play(String name, SoundSource source) {
        return play(name, source, 1);
    }

    public static SoundInstance play(String name, SoundSource source, float volume) {
        return play(name, source, volume, 1);
    }

    public static SoundInstance play(String name, SoundSource source, float volume, float pitch) {
        SoundInstance sound = new SimpleSoundInstance(ResourceLocation.fromNamespaceAndPath("pocketsun", name), source,
                volume, pitch, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        Minecraft.getInstance().getSoundManager().play(sound);
        return sound;
    }
}
