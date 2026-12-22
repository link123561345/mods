package dev.linkerboost.command;

import com.mojang.brigadier.context.CommandContext;
import dev.linkerboost.LinkerBoost;
import dev.linkerboost.config.LinkerBoostConfig;
import dev.linkerboost.optimization.DistanceCulling;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * Local /linkerboost command (handled by the client, not sent to the server)
 * and the small on-screen counter.
 */
@EventBusSubscriber(modid = LinkerBoost.MOD_ID, value = Dist.CLIENT)
public final class ClientCommands {
    private static boolean hud;

    private ClientCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("linkerboost")
                .executes(ClientCommands::status)
                .then(Commands.literal("on").executes(context -> setCulling(context, true)))
                .then(Commands.literal("off").executes(context -> setCulling(context, false)))
                .then(Commands.literal("toggle").executes(context ->
                        setCulling(context, !LinkerBoostConfig.ENABLE_ENTITY_CULLING.get())))
                .then(Commands.literal("compare").executes(context -> {
                    if (Comparison.isRunning()) {
                        return reply(context, "LinkerBoost: порівняння вже триває.");
                    }
                    Comparison.start();
                    return reply(context, "LinkerBoost: міряю близько хвилини. Закрий чат, стій на місці й не крути камерою.");
                }))
                .then(Commands.literal("hud").executes(context -> {
                    hud = !hud;
                    return reply(context, "LinkerBoost HUD: " + onOff(hud));
                })));
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!hud || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        String text = "LinkerBoost " + onOff(LinkerBoostConfig.ENABLE_ENTITY_CULLING.get())
                + " | FPS " + mc.getFps()
                + " | skipped mobs " + DistanceCulling.lastFrameCulledCount();
        event.getGuiGraphics().drawString(mc.font, text, 4, 4, 0xFFFFFF);
    }

    /** Switches mob and name tag culling together, and keeps the choice in the config file. */
    private static int setCulling(CommandContext<CommandSourceStack> context, boolean enabled) {
        if (Comparison.isRunning()) {
            return reply(context, "LinkerBoost: зачекай, поки закінчиться порівняння.");
        }
        LinkerBoostConfig.ENABLE_ENTITY_CULLING.set(enabled);
        LinkerBoostConfig.ENABLE_NAME_TAG_CULLING.set(enabled);
        LinkerBoostConfig.SPEC.save();
        return reply(context, "LinkerBoost culling: " + onOff(enabled));
    }

    private static int status(CommandContext<CommandSourceStack> context) {
        return reply(context, "LinkerBoost culling: " + onOff(LinkerBoostConfig.ENABLE_ENTITY_CULLING.get())
                + ", distance " + LinkerBoostConfig.ENTITY_CULL_DISTANCE.get()
                + ". /linkerboost on|off|toggle|hud|compare");
    }

    private static int reply(CommandContext<CommandSourceStack> context, String text) {
        context.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }
}
