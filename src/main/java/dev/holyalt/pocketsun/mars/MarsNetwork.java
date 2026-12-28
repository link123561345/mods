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
    public record Status(int air, int max, boolean safe, boolean storm, int weather) implements CustomPacketPayload {
        public static final Type<Status> TYPE = new Type<>(Mars.id("mars_status"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.air);
            buf.writeVarInt(p.max);
            buf.writeBoolean(p.safe);
            buf.writeBoolean(p.storm);
            buf.writeVarInt(p.weather);
        }, buf -> new Status(buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt()));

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

    /** Сколько тиков ракета опускается в сцене посадки. */
    public static final int DESCENT = 236;

    /** Начало сцены посадки. full - ракета ещё в небе, иначе игрок сразу выходит из неё. */
    public record Scene(net.minecraft.core.BlockPos base, boolean full) implements CustomPacketPayload {
        public static final Type<Scene> TYPE = new Type<>(Mars.id("landing_scene"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Scene> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.base);
            buf.writeBoolean(p.full);
        }, buf -> new Scene(buf.readBlockPos(), buf.readBoolean()));

        @Override
        public Type<Scene> type() {
            return TYPE;
        }
    }

    /** Короткая сцена: 1 - сборка этапа ракеты (a - этап), 2 - пробуждение стража (a - существо), 3 - облёт подземелья (a - размах), 4 - рассыпается печать. */
    public record Cut(int kind, net.minecraft.core.BlockPos pos, int a, String text) implements CustomPacketPayload {
        public static final Type<Cut> TYPE = new Type<>(Mars.id("cut"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Cut> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.kind);
            buf.writeBlockPos(p.pos);
            buf.writeVarInt(p.a);
            buf.writeUtf(p.text);
        }, buf -> new Cut(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt(), buf.readUtf()));

        @Override
        public Type<Cut> type() {
            return TYPE;
        }
    }

    /** Показывает сцену всем, кто рядом. */
    static void cut(net.minecraft.server.level.ServerLevel level, int kind, net.minecraft.core.BlockPos pos, int a, double near) {
        for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(pos, near)) PacketDistributor.sendToPlayer(player, new Cut(kind, pos, a, ""));
    }

    /** Открывает сборочный стол. near - ракета достаточно близко. */
    public record Table(net.minecraft.core.BlockPos pos, boolean near, int stage, int a, int b, int c) implements CustomPacketPayload {
        public static final Type<Table> TYPE = new Type<>(Mars.id("table"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Table> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.pos);
            buf.writeBoolean(p.near);
            buf.writeVarInt(p.stage);
            buf.writeVarInt(p.a);
            buf.writeVarInt(p.b);
            buf.writeVarInt(p.c);
        }, buf -> new Table(buf.readBlockPos(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<Table> type() {
            return TYPE;
        }
    }

    /** Собрать проект на столе: 0 - ракета, 1..4 - марсоходы. */
    public record Assemble(net.minecraft.core.BlockPos table, int project) implements CustomPacketPayload {
        public static final Type<Assemble> TYPE = new Type<>(Mars.id("assemble"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Assemble> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.table);
            buf.writeVarInt(p.project);
        }, buf -> new Assemble(buf.readBlockPos(), buf.readVarInt()));

        @Override
        public Type<Assemble> type() {
            return TYPE;
        }
    }

    /** Команды с клиента: 0 - высадиться после катсцены, 2 - сцена посадки началась, 3 - закончилась. */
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
        var registrar = event.registrar("4");
        registrar.playToClient(Status.TYPE, Status.CODEC, (payload, context) -> MarsClient.accept(payload));
        registrar.playToClient(RocketState.TYPE, RocketState.CODEC, (payload, context) -> MarsScreens.rocket(payload));
        registrar.playToClient(Scene.TYPE, Scene.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.LandingScene.expect(payload));
        registrar.playToClient(Cut.TYPE, Cut.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.Director.play(payload));
        registrar.playToClient(Table.TYPE, Table.CODEC, (payload, context) -> MarsScreens.table(payload));
        registrar.playToServer(Assemble.TYPE, Assemble.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) AssemblyTable.assemble(player, payload.table, payload.project);
        });
        registrar.playToServer(Action.TYPE, Action.CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.kind == 0) Landing.request(player);
            else if (payload.kind == 2) Landing.begin(player);
            else if (payload.kind == 3) Landing.finish(player);
        });
    }

    @SubscribeEvent
    public static void capabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.MACHINE_ENTITY.get(), (machine, side) -> machine.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.CABLE_ENTITY.get(), (cable, side) -> cable.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, Mars.MACHINE_ENTITY.get(), (machine, side) -> machine.outside);
    }

    static void sendTable(ServerPlayer player, net.minecraft.core.BlockPos table) {
        MarsData data = MarsData.get(player.server);
        PacketDistributor.sendToPlayer(player, new Table(table, AssemblyTable.nearRocket(player, table), data.stage, data.given[0], data.given[1], data.given[2]));
    }

    public static void sendRocket(ServerPlayer player, MarsData data) {
        PacketDistributor.sendToPlayer(player, new RocketState(data.stage, data.given[0], data.given[1], data.given[2]));
    }
}
