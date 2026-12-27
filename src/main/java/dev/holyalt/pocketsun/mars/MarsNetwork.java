package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.client.mars.MarsClient;
import dev.holyalt.pocketsun.client.mars.MarsScreens;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD)
public final class MarsNetwork {
    /** Кислород и погода для интерфейса. */
    public record Status(int air, int max, boolean safe, boolean storm) implements CustomPacketPayload {
        public static final Type<Status> TYPE = new Type<>(Mars.id("mars_status"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.air);
            buf.writeVarInt(p.max);
            buf.writeBoolean(p.safe);
            buf.writeBoolean(p.storm);
        }, buf -> new Status(buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean()));

        @Override
        public Type<Status> type() {
            return TYPE;
        }
    }

    /** Состояние ремонта: открывает экран пульта. */
    public record RocketState(int stage, int a, int b, int c) implements CustomPacketPayload {
        public static final Type<RocketState> TYPE = new Type<>(Mars.id("rocket"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RocketState> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.stage);
            buf.writeVarInt(p.a);
            buf.writeVarInt(p.b);
            buf.writeVarInt(p.c);
        }, buf -> new RocketState(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<RocketState> type() {
            return TYPE;
        }
    }

    /** Команды с клиента: 0 - высадиться после катсцены, 1 - сдать материалы. */
    public record Action(int kind) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(Mars.id("mars_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.of((buf, p) -> buf.writeVarInt(p.kind), buf -> new Action(buf.readVarInt()));

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2");
        registrar.playToClient(Status.TYPE, Status.CODEC, (payload, context) -> MarsClient.accept(payload));
        registrar.playToClient(RocketState.TYPE, RocketState.CODEC, (payload, context) -> MarsScreens.rocket(payload));
        registrar.playToServer(Action.TYPE, Action.CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.kind == 0) Landing.request(player);
            else Rocket.deliver(player);
        });
    }

    @SubscribeEvent
    public static void capabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.MACHINE_ENTITY.get(), (machine, side) -> machine.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.CABLE_ENTITY.get(), (cable, side) -> cable.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, Mars.MACHINE_ENTITY.get(), (machine, side) -> machine.outside);
    }

    public static void sendRocket(ServerPlayer player, MarsData data) {
        PacketDistributor.sendToPlayer(player, new RocketState(data.stage, data.given[0], data.given[1], data.given[2]));
    }
}
