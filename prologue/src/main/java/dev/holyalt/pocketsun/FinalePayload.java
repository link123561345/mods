package dev.holyalt.pocketsun;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record FinalePayload() implements CustomPacketPayload {
   public static final FinalePayload INSTANCE = new FinalePayload();
   public static final Type<FinalePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("pocketsun", "finale"));
   public static final StreamCodec<RegistryFriendlyByteBuf, FinalePayload> CODEC = StreamCodec.unit(INSTANCE);

   public Type<FinalePayload> type() {
      return TYPE;
   }
}
