package dev.holyalt.pocketsun.mixin;

import com.mojang.blaze3d.audio.Channel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Номер источника OpenAL: к нему подключается фильтр скафандра. */
@Mixin(Channel.class)
public interface ChannelAccessor {
    @Accessor("source")
    int pocketsun$source();
}
