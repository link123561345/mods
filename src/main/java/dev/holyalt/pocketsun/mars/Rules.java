package dev.holyalt.pocketsun.mars;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Сложность экспедиции: проценты от обычного. Своя у каждого мира, на клиент приходит с сервера. */
@EventBusSubscriber(modid = "pocketsun")
public final class Rules {
    /** Расход воздуха, износ защиты скафандра, частота бедствий, цена ракет и марсоходов. */
    public static final int AIR = 0, SUIT = 1, RISK = 2, COST = 3, MOST = 300;
    public static final List<String> NAMES = List.of("air", "suit", "risk", "cost"), SETS = List.of("easy", "normal", "hard");
    public static final int[][] VALUES = {{60, 60, 50, 60}, {100, 100, 100, 100}, {150, 150, 170, 150}};
    private static volatile int[] now = VALUES[1].clone();

    public static int get(int rule) {
        return now[rule];
    }

    static double share(int rule) {
        return now[rule] / 100.0;
    }

    /** Цена детали с учётом сложности: одиночные детали не дробятся. */
    static int price(int count) {
        return count <= 1 ? count : Math.max(1, Math.round(count * now[COST] / 100f));
    }

    /** Через сколько тиков придёт следующее бедствие; ноль процентов - никогда. */
    static int gap(int ticks) {
        return now[RISK] == 0 ? Integer.MAX_VALUE / 2 : (int) (ticks * 100L / now[RISK]);
    }

    public static void accept(int[] values) {
        if (values.length == VALUES[1].length) now = values;
    }

    static void set(MinecraftServer server, int[] values) {
        MarsData data = MarsData.get(server);
        int old = data.rules[RISK];
        for (int i = 0; i < values.length; i++) data.rules[i] = Math.max(0, Math.min(MOST, values[i]));
        now = data.rules.clone();
        if (old != data.rules[RISK]) {
            // уже назначенные бедствия переносятся в той же доле
            data.nextStorm = move(data.nextStorm, old);
            data.nextMeteor = move(data.nextMeteor, old);
            data.nextQuake = move(data.nextQuake, old);
            data.nextWeather = move(data.nextWeather, old);
            data.venusNext = move(data.venusNext, old);
            data.mercuryNext = move(data.mercuryNext, old);
            data.mercuryCrack = move(data.mercuryCrack, old);
            data.coreNext = move(data.coreNext, old);
        }
        data.setDirty();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) send(player);
    }

    private static int move(int left, int old) {
        if (old == 0) return gap(9000);
        return now[RISK] == 0 ? Integer.MAX_VALUE / 2 : (int) Math.max(60, Math.min(Integer.MAX_VALUE / 2, (long) left * old / now[RISK]));
    }

    /** Команда: имя готового набора или одного правила с процентами. */
    public static boolean command(MinecraftServer server, String name, int percent) {
        int set = SETS.indexOf(name), rule = NAMES.indexOf(name);
        if (set >= 0) set(server, VALUES[set]);
        else if (rule >= 0 && percent >= 0) {
            int[] values = MarsData.get(server).rules.clone();
            values[rule] = percent;
            set(server, values);
        } else return false;
        return true;
    }

    private static void send(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new MarsNetwork.RulesState(now.clone()));
    }

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        now = MarsData.get(event.getServer()).rules.clone();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) send(player);
    }

    private Rules() {
    }
}
