package dev.holyalt.pocketsun;

import dev.holyalt.pocketsun.client.ClientSun;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.MOD)
public final class Network {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(SunSyncPayload.TYPE, SunSyncPayload.CODEC, (payload, context) -> ClientSun.accept(payload));
    }
}
