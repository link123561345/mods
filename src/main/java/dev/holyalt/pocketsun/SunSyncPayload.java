package dev.holyalt.pocketsun;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SunSyncPayload(BlockPos pos, int phase, int ticks, int radius) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SunSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("pocketsun", "sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SunSyncPayload> CODEC = StreamCodec.of(
            (RegistryFriendlyByteBuf buf, SunSyncPayload p) -> {
                buf.writeBlockPos(p.pos);
                buf.writeVarInt(p.phase);
                buf.writeVarInt(p.ticks);
                buf.writeVarInt(p.radius);
            },
            (RegistryFriendlyByteBuf buf) -> new SunSyncPayload(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

    public CustomPacketPayload.Type<SunSyncPayload> type() {
        return TYPE;
    }
}
