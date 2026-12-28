package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Радиация Венеры и Меркурия. Полный скафандр второго уровня держит её пять минут; под крышей и под землёй защита восстанавливается. */
public final class Radiation {
    public static final int FULL = 6000;

    /** Есть ли здесь радиация. Команда /pocketsun radiation включает её для проверки в любом мире без воздуха. */
    static boolean here(Level level) {
        return Venus.here(level) || level.dimension() == Space.MERCURY || Space.harsh(level) && MarsData.get(level.getServer()).radiation;
    }

    /** Надет весь комплект второго уровня. */
    public static boolean shielded(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(Mars.HELMET_2.get()) && player.getItemBySlot(EquipmentSlot.CHEST).is(Mars.CHESTPLATE_2.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(Mars.LEGGINGS_2.get()) && player.getItemBySlot(EquipmentSlot.FEET).is(Mars.BOOTS_2.get());
    }

    /** Раз в тик. Возвращает остаток защиты или -1, если радиации нет. */
    static int tick(ServerPlayer player) {
        int left = player.getData(Mars.SHIELD.get());
        if (!here(player.level())) {
            if (left < FULL) player.setData(Mars.SHIELD.get(), Math.min(FULL, left + 5));
            return -1;
        }
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        boolean venus = Venus.here(player.level());
        // от радиации прикроет и скала, а жара Венеры стоит везде, где нет герметичных стен
        boolean open = (venus || player.level().canSeeSky(eye)) && !Oxygen.sealed(player.level(), eye) && !Flight.aboard(player.level(), eye) && !(player.getVehicle() instanceof Flight.Ship);
        if (open && !player.isCreative() && !player.isSpectator()) {
            // без полного комплекта защита выгорает за пятнадцать секунд
            double worn = (shielded(player) ? 1 : 20) * (venus ? Venus.drain(player) : 1);
            int next = Math.max(0, left - (int) worn - (player.getRandom().nextDouble() < worn % 1 ? 1 : 0));
            if (left > 1200 && next <= 1200 || left > 0 && next == 0) player.displayClientMessage(Component.translatable((venus ? "pocketsun.venus.suit." : "pocketsun.radiation.") + (next == 0 ? "over" : "low")), true);
            left = next;
            if (left == 0 && player.tickCount % 20 == 0) {
                player.hurt(MarsDamage.of(player.level(), venus ? MarsDamage.VENUS : MarsDamage.RADIATION, null), 3);
                if (venus) player.setRemainingFireTicks(30);
            }
        } else left = Math.min(FULL, left + 5);
        player.setData(Mars.SHIELD.get(), left);
        return left;
    }
}
