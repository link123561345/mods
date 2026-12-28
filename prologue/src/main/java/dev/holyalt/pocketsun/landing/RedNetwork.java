package dev.holyalt.pocketsun.landing;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class RedNetwork {
    /** Сколько тиков ракета опускается. */
    static final int DESCENT = 170;

    public record Scene(BlockPos base, boolean full) implements CustomPacketPayload {
        public static final Type<Scene> TYPE = new Type<>(RedLanding.id("landing_scene"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Scene> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.base);
            buf.writeBoolean(p.full);
        }, buf -> new Scene(buf.readBlockPos(), buf.readBoolean()));

        @Override
        public Type<Scene> type() {
            return TYPE;
        }
    }

    /** 0 - высадиться после катсцены, 2 - сцена посадки началась. */
    public record Action(int kind) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(RedLanding.id("landing_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.of((buf, p) -> buf.writeVarInt(p.kind), buf -> new Action(buf.readVarInt()));

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("prologue-1");
        registrar.playToClient(Scene.TYPE, Scene.CODEC, (payload, context) -> LandingScene.expect(payload));
        registrar.playToServer(Action.TYPE, Action.CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.kind == 0) RedLanding.request(player);
            else if (payload.kind == 2) RedLanding.begin(player);
        });
    }
}
