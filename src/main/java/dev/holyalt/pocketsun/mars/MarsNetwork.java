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
    public record Status(int air, int max, boolean safe, boolean storm, int weather, int charge, int terra, int mirrors, int shield) implements CustomPacketPayload {
        public static final Type<Status> TYPE = new Type<>(Mars.id("mars_status"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.air);
            buf.writeVarInt(p.max);
            buf.writeBoolean(p.safe);
            buf.writeBoolean(p.storm);
            buf.writeVarInt(p.weather);
            buf.writeVarInt(p.charge);
            buf.writeVarInt(p.terra);
            buf.writeVarInt(p.mirrors);
            buf.writeVarInt(p.shield + 1);
        }, buf -> new Status(buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt() - 1));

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

    /** Короткая сцена: 1 - сборка этапа ракеты (a - этап), 2 - пробуждение стража (a - существо), 3 - облёт подземелья (a - размах), 4 - рассыпается печать, 6 - новая ступень терраформирования (a - ступень), 7 - взлёт и 8 - посадка (a - существо * 10 + куда), 9 - финал главы, 5 - раскрывается разлом (a - направление в градусах * 100 + половина длины). */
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

    /** Толчки: место, сила от 0 (предвестник) до 3, длительность. */
    public record Shake(net.minecraft.core.BlockPos at, int power, int ticks) implements CustomPacketPayload {
        public static final Type<Shake> TYPE = new Type<>(Mars.id("shake"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Shake> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.at);
            buf.writeVarInt(p.power);
            buf.writeVarInt(p.ticks);
        }, buf -> new Shake(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<Shake> type() {
            return TYPE;
        }
    }

    /** Пульт базы. values: объём, воздух в секундах, заряд и ёмкость в сотнях, приход, расход, станки, растения, спелые, буря, толчки; map - план сверху. */
    public record BaseState(boolean open, boolean sealed, int[] values, byte[] map) implements CustomPacketPayload {
        public static final Type<BaseState> TYPE = new Type<>(Mars.id("base_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, BaseState> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBoolean(p.open);
            buf.writeBoolean(p.sealed);
            buf.writeVarIntArray(p.values);
            buf.writeByteArray(p.map);
        }, buf -> new BaseState(buf.readBoolean(), buf.readBoolean(), buf.readVarIntArray(), buf.readByteArray()));

        @Override
        public Type<BaseState> type() {
            return TYPE;
        }
    }

    /** Метеостанция. values: мир (0 - Марс, 3 - Венера), видно ли небо, погода, сколько секунд осталось, что дальше (-1 - неизвестно), через сколько секунд, градусы, давление в десятых, угол ветра, скорость ветра,
     * есть ли место извержения и где оно, радиус вулкана и где он, есть ли вход в трубку и где он. */
    public record Forecast(boolean open, int[] values) implements CustomPacketPayload {
        public static final Type<Forecast> TYPE = new Type<>(Mars.id("forecast"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Forecast> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBoolean(p.open);
            buf.writeVarIntArray(p.values);
        }, buf -> new Forecast(buf.readBoolean(), buf.readVarIntArray()));

        @Override
        public Type<Forecast> type() {
            return TYPE;
        }
    }

    /** Пульт терраформирования. values: сколько блоков не хватает, всего блоков, заряд в сотнях, запас, горение, зеркала, тепло, газ и прогресс в десятых процента, работает, зеркала наведены. */
    public record TerraState(boolean open, boolean mirror, boolean formed, int[] values) implements CustomPacketPayload {
        public static final Type<TerraState> TYPE = new Type<>(Mars.id("terra_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TerraState> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBoolean(p.open);
            buf.writeBoolean(p.mirror);
            buf.writeBoolean(p.formed);
            buf.writeVarIntArray(p.values);
        }, buf -> new TerraState(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readVarIntArray()));

        @Override
        public Type<TerraState> type() {
            return TYPE;
        }
    }

    /** Пульт ракеты. values: этап, место, воздух, пища, топливо (в десятых процента), оживление Марса, тепло. */
    public record ShipState(boolean open, int[] values) implements CustomPacketPayload {
        public static final Type<ShipState> TYPE = new Type<>(Mars.id("ship_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShipState> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBoolean(p.open);
            buf.writeVarIntArray(p.values);
        }, buf -> new ShipState(buf.readBoolean(), buf.readVarIntArray()));

        @Override
        public Type<ShipState> type() {
            return TYPE;
        }
    }

    /** Окно грузовой площадки: всё, что о ней и об остальных площадках знает экспедиция. */
    public record CargoState(net.minecraft.nbt.CompoundTag tag) implements CustomPacketPayload {
        public static final Type<CargoState> TYPE = new Type<>(Mars.id("cargo_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CargoState> CODEC = StreamCodec.of((buf, p) -> buf.writeNbt(p.tag), buf -> new CargoState(buf.readNbt()));

        @Override
        public Type<CargoState> type() {
            return TYPE;
        }
    }

    /** Экран сети баз целиком. */
    public record HubState(boolean open, net.minecraft.nbt.CompoundTag tag) implements CustomPacketPayload {
        public static final Type<HubState> TYPE = new Type<>(Mars.id("hub_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HubState> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBoolean(p.open);
            buf.writeNbt(p.tag);
        }, buf -> new HubState(buf.readBoolean(), buf.readNbt()));

        @Override
        public Type<HubState> type() {
            return TYPE;
        }
    }

    /** Планшет экспедиции: какую запись открыть и какие уже найдены. */
    public record LogState(int log, long found) implements CustomPacketPayload {
        public static final Type<LogState> TYPE = new Type<>(Mars.id("log_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, LogState> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.log);
            buf.writeLong(p.found);
        }, buf -> new LogState(buf.readVarInt(), buf.readLong()));

        @Override
        public Type<LogState> type() {
            return TYPE;
        }
    }

    /** Стапель или пульт станции. */
    public record OutpostState(boolean open, net.minecraft.nbt.CompoundTag tag) implements CustomPacketPayload {
        public static final Type<OutpostState> TYPE = new Type<>(Mars.id("outpost_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OutpostState> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBoolean(p.open);
            buf.writeNbt(p.tag);
        }, buf -> new OutpostState(buf.readBoolean(), buf.readNbt()));

        @Override
        public Type<OutpostState> type() {
            return TYPE;
        }
    }

    public record OutpostAct(net.minecraft.core.BlockPos pos, int kind) implements CustomPacketPayload {
        public static final Type<OutpostAct> TYPE = new Type<>(Mars.id("outpost_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OutpostAct> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBlockPos(p.pos);
            buf.writeVarInt(p.kind);
        }, buf -> new OutpostAct(buf.readBlockPos(), buf.readVarInt()));

        @Override
        public Type<OutpostAct> type() {
            return TYPE;
        }
    }

    /** Кнопка сети баз. */
    public record HubAct(int kind, int a, int b) implements CustomPacketPayload {
        public static final Type<HubAct> TYPE = new Type<>(Mars.id("hub_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HubAct> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.kind);
            buf.writeVarInt(p.a);
            buf.writeVarInt(p.b + 1000);
        }, buf -> new HubAct(buf.readVarInt(), buf.readVarInt(), buf.readVarInt() - 1000));

        @Override
        public Type<HubAct> type() {
            return TYPE;
        }
    }

    /** Правила сложности: по ним клиент считает цены ракет. */
    public record RulesState(int[] values) implements CustomPacketPayload {
        public static final Type<RulesState> TYPE = new Type<>(Mars.id("rules"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RulesState> CODEC = StreamCodec.of((buf, p) -> buf.writeVarIntArray(p.values), buf -> new RulesState(buf.readVarIntArray()));

        @Override
        public Type<RulesState> type() {
            return TYPE;
        }
    }

    /** Снимки «Вояджера»: запущен ли он, сколько пришло и сколько тиков до следующего. */
    public record Photos(boolean launched, int count, int left) implements CustomPacketPayload {
        public static final Type<Photos> TYPE = new Type<>(Mars.id("photos"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Photos> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeBoolean(p.launched);
            buf.writeVarInt(p.count);
            buf.writeVarInt(p.left + 1);
        }, buf -> new Photos(buf.readBoolean(), buf.readVarInt(), buf.readVarInt() - 1));

        @Override
        public Type<Photos> type() {
            return TYPE;
        }
    }

    /** Кнопка грузовой площадки. */
    public record CargoAct(int kind, int value) implements CustomPacketPayload {
        public static final Type<CargoAct> TYPE = new Type<>(Mars.id("cargo_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CargoAct> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.kind);
            buf.writeVarInt(p.value);
        }, buf -> new CargoAct(buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<CargoAct> type() {
            return TYPE;
        }
    }

    /** Журнал экспедиции целиком. */
    public record JournalState(net.minecraft.nbt.CompoundTag tag) implements CustomPacketPayload {
        public static final Type<JournalState> TYPE = new Type<>(Mars.id("journal_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, JournalState> CODEC = StreamCodec.of((buf, p) -> buf.writeNbt(p.tag), buf -> new JournalState(buf.readNbt()));

        @Override
        public Type<JournalState> type() {
            return TYPE;
        }
    }

    /** В журнале появилась запись: клиент делает снимок. */
    public record Snap(String expedition, String key) implements CustomPacketPayload {
        public static final Type<Snap> TYPE = new Type<>(Mars.id("snap"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Snap> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeUtf(p.expedition);
            buf.writeUtf(p.key);
        }, buf -> new Snap(buf.readUtf(), buf.readUtf()));

        @Override
        public Type<Snap> type() {
            return TYPE;
        }
    }

    /** Показывает сцену всем, кто рядом. */
    static void cut(net.minecraft.server.level.ServerLevel level, int kind, net.minecraft.core.BlockPos pos, int a, double near) {
        for (ServerPlayer player : level.players()) if (player.blockPosition().closerThan(pos, near)) {
            guard(player, 170);
            PacketDistributor.sendToPlayer(player, new Cut(kind, pos, a, ""));
        }
    }

    /** Пока идёт сцена, управление у камеры, а мир на сервере не стоит: игрока в это время нельзя ранить. */
    static void guard(ServerPlayer player, int ticks) {
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, ticks, 4, false, false));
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

    /** У игрока рядом заработал или заглох реактивный ранец: 0 - выключен, 1 - подъём, 2 - зависание. */
    public record Jet(int id, int mode) implements CustomPacketPayload {
        public static final Type<Jet> TYPE = new Type<>(Mars.id("jet"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Jet> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.id);
            buf.writeVarInt(p.mode);
        }, buf -> new Jet(buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<Jet> type() {
            return TYPE;
        }
    }

    /** Команды с клиента: 0 - высадиться после катсцены, 2 - сцена посадки началась, 3 - закончилась, 4 - обновить пульт базы, 5 - пульт терраформирования, 6 - обновить пульт ракеты, 7 - обновить метеостанцию, 10..12 - пополнить запасы, 20.. - лететь. */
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
        var registrar = event.registrar("22");
        registrar.playToClient(Status.TYPE, Status.CODEC, (payload, context) -> MarsClient.accept(payload));
        registrar.playToClient(RocketState.TYPE, RocketState.CODEC, (payload, context) -> MarsScreens.rocket(payload));
        registrar.playToClient(Scene.TYPE, Scene.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.LandingScene.expect(payload));
        registrar.playToClient(Cut.TYPE, Cut.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.Director.play(payload));
        registrar.playToClient(Shake.TYPE, Shake.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.Tremor.start(payload));
        registrar.playToClient(BaseState.TYPE, BaseState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.BaseScreen.accept(payload));
        registrar.playToClient(TerraState.TYPE, TerraState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.TerraScreen.accept(payload));
        registrar.playToClient(ShipState.TYPE, ShipState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.StarMapScreen.accept(payload));
        registrar.playToClient(Forecast.TYPE, Forecast.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.StationScreen.accept(payload));
        registrar.playToClient(Table.TYPE, Table.CODEC, (payload, context) -> MarsScreens.table(payload));
        registrar.playToClient(CargoState.TYPE, CargoState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.CargoScreen.accept(payload.tag));
        registrar.playToClient(JournalState.TYPE, JournalState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.JournalScreen.accept(payload.tag));
        registrar.playToClient(Snap.TYPE, Snap.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.Snapshots.ask(payload.expedition, payload.key));
        registrar.playToClient(Jet.TYPE, Jet.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.JetpackClient.accept(payload));
        registrar.playToClient(HubState.TYPE, HubState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.HubScreen.accept(payload));
        registrar.playToClient(Photos.TYPE, Photos.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.VoyagerScreen.accept(payload));
        registrar.playToClient(RulesState.TYPE, RulesState.CODEC, (payload, context) -> Rules.accept(payload.values));
        registrar.playToClient(LogState.TYPE, LogState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.LogScreen.accept(payload));
        registrar.playToClient(OutpostState.TYPE, OutpostState.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.OutpostScreen.accept(payload));
        registrar.playToClient(Ending.State.TYPE, Ending.State.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.EndingClient.accept(payload));
        registrar.playToClient(Ending.Strike.TYPE, Ending.Strike.CODEC, (payload, context) -> dev.holyalt.pocketsun.client.mars.EndingClient.strike(payload));
        registrar.playToServer(OutpostAct.TYPE, OutpostAct.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) Outpost.act(player, payload.pos, payload.kind);
        });
        registrar.playToServer(HubAct.TYPE, HubAct.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) Hub.act(player, payload.kind, payload.a, payload.b);
        });
        registrar.playToServer(CargoAct.TYPE, CargoAct.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof Cargo.Menu menu) menu.act(player, payload.kind, payload.value);
        });
        registrar.playToServer(Assemble.TYPE, Assemble.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) AssemblyTable.assemble(player, payload.table, payload.project);
        });
        registrar.playToServer(Action.TYPE, Action.CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.kind == 0) Landing.request(player);
            else if (payload.kind == 2) Landing.begin(player);
            else if (payload.kind == 3) Landing.finish(player);
            else if (payload.kind == 4) Base.refresh(player);
            else if (payload.kind == 5) Titan.refresh(player);
            else if (payload.kind == 6) Flight.send(player, false);
            else if (payload.kind == 7) WeatherStation.refresh(player);
            else if (payload.kind == 8) Flight.scrape(player);
            else if (payload.kind == 9) Safe.hold(player, 40);
            else if (payload.kind == 16) Ending.home(player);
            else if (payload.kind >= 13 && payload.kind < 16) Jetpack.key(player, payload.kind - 13);
            else if (payload.kind >= 10 && payload.kind < 13) Flight.refill(player, payload.kind - 10);
            else if (payload.kind >= 20) Flight.launch(player, payload.kind - 20);
        });
    }

    @SubscribeEvent
    public static void capabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.MACHINE_ENTITY.get(), (machine, side) -> machine.kind == Machine.Kind.FORGE ? null : machine.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.MINER_ENTITY.get(), (dock, side) -> dock.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, Mars.MINER_ENTITY.get(), (dock, side) -> dock.outside);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.TITAN_ENTITY.get(), (titan, side) -> titan.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, Mars.TITAN_ENTITY.get(), (titan, side) -> titan.items);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, Mars.CARGO_ENTITY.get(), (cargo, side) -> cargo.outside());
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, Mars.CABLE_ENTITY.get(), (cable, side) -> cable.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, Mars.MACHINE_ENTITY.get(), (machine, side) -> machine.outside);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, Mars.MACHINE_ENTITY.get(), (machine, side) -> machine.kind == Machine.Kind.SABATIER ? machine.tank : null);
    }

    static void sendTable(ServerPlayer player, net.minecraft.core.BlockPos table) {
        MarsData data = MarsData.get(player.server);
        PacketDistributor.sendToPlayer(player, new Table(table, AssemblyTable.nearRocket(player, table), data.stage, data.given[0], data.given[1], data.given[2]));
    }

    public static void sendRocket(ServerPlayer player, MarsData data) {
        PacketDistributor.sendToPlayer(player, new RocketState(data.stage, data.given[0], data.given[1], data.given[2]));
    }
}
