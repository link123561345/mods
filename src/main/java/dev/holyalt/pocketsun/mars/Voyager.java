package dev.holyalt.pocketsun.mars;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** «Вояджер»: улетает навсегда и раз в двадцать минут присылает новый снимок. Снимки не повторяются. */
@EventBusSubscriber(modid = "pocketsun")
public final class Voyager {
    /** Между снимками двадцать минут. */
    public static final int GAP = 24000;
    /** Снимки по порядку полёта: по три на планету, по одному на спутник, последний - Земля издалека. */
    public static final String[] SHOTS = {"jupiter", "jupiter_spot", "jupiter_night", "io", "europa", "ganymede", "callisto", "saturn", "saturn_eclipse", "saturn_pole", "mimas", "enceladus", "tethys", "dione", "rhea", "titan", "iapetus",
            "uranus", "uranus_rings", "uranus_night", "miranda", "ariel", "umbriel", "titania", "oberon", "neptune", "neptune_clouds", "neptune_night", "triton", "earth"};

    static void launch(ServerPlayer pilot) {
        MarsData data = MarsData.get(pilot.server);
        data.voyager = Math.max(1, pilot.level().getGameTime());
        data.photos = 0;
        data.setDirty();
        for (ServerPlayer other : pilot.server.getPlayerList().getPlayers()) other.sendSystemMessage(Component.translatable("pocketsun.voyager.go").withStyle(ChatFormatting.GOLD));
        MarsEvents.award(pilot, "voyager");
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 40 != 0) return;
        MarsData data = MarsData.get(server);
        if (data.voyager == 0 || data.photos >= SHOTS.length || server.overworld().getGameTime() - data.voyager < (long) GAP * (data.photos + 1)) return;
        String shot = SHOTS[data.photos++];
        data.setDirty();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.translatable("pocketsun.voyager.new", data.photos, SHOTS.length, Component.translatable("pocketsun.shot." + shot)).withStyle(ChatFormatting.AQUA));
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 1.4f);
            MarsEvents.award(player, "first_photo");
            if (data.photos == SHOTS.length) MarsEvents.award(player, "pale_dot");
        }
    }

    static void send(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        int left = data.voyager == 0 || data.photos >= SHOTS.length ? -1 : (int) Math.max(0, data.voyager + (long) GAP * (data.photos + 1) - player.level().getGameTime());
        PacketDistributor.sendToPlayer(player, new MarsNetwork.Photos(data.voyager != 0, data.photos, left));
    }

    /** Планшет: показывает всё, что пришло с борта. */
    public static class Tablet extends Item {
        public Tablet(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer reader) send(reader);
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.voyager_tablet.tip").withStyle(ChatFormatting.GRAY));
        }
    }

    private Voyager() {
    }
}
