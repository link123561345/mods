package dev.holyalt.pocketsun.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Сколько тиков игрок висит в воздухе: с работающим ранцем счёт сбрасывается, иначе сервер выгоняет за полёт. */
@Mixin(ServerGamePacketListenerImpl.class)
public interface FloatAccessor {
    @Accessor("aboveGroundTickCount")
    void pocketsun$floating(int ticks);
}
