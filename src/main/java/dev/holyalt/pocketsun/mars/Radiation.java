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

    /** Уровень скафандра, если он надет целиком: 0, 2 или 3. Детали разных уровней считаются по слабейшей. */
    public static int tier(Player player) {
        int least = 3;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var worn = player.getItemBySlot(slot);
            least = Math.min(least, worn.is(Mars.HELMET_3.get()) || worn.is(Mars.CHESTPLATE_3.get()) || worn.is(Mars.LEGGINGS_3.get()) || worn.is(Mars.BOOTS_3.get()) ? 3
                    : worn.is(Mars.HELMET_2.get()) || worn.is(Mars.CHESTPLATE_2.get()) || worn.is(Mars.LEGGINGS_2.get()) || worn.is(Mars.BOOTS_2.get()) ? 2 : 0);
        }
        return least;
    }

    /** Надет весь комплект второго уровня или лучше. */
    public static boolean shielded(Player player) {
        return tier(player) >= 2;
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
        boolean open = (venus || player.level().canSeeSky(eye)) && !Oxygen.sealed(player.level(), eye) && !Flight.aboard(player.level(), eye) && !(player.getVehicle() instanceof Flight.Ship) && !(player.getVehicle() instanceof Rover rover && rover.cools());
        boolean cooled = venus && Heat.cooled(player.level(), eye);
        if (open && !cooled && !player.isCreative() && !player.isSpectator()) {
            // без полного комплекта защита выгорает за пятнадцать секунд
            double worn = (shielded(player) ? 1 : 20) * (venus ? Venus.drain(player) : 1);
            int next = Math.max(0, left - (int) worn - (player.getRandom().nextDouble() < worn % 1 ? 1 : 0));
            // предупреждаем за минуту до конца
            int minute = venus && tier(player) >= 3 ? 300 : 1200;
            if (left > minute && next <= minute || left > 0 && next == 0) player.displayClientMessage(Component.translatable((venus ? "pocketsun.venus.suit." : "pocketsun.radiation.") + (next == 0 ? "over" : "low")), true);
            left = next;
            if (left == 0 && player.tickCount % 20 == 0) {
                player.hurt(MarsDamage.of(player.level(), venus ? MarsDamage.VENUS : MarsDamage.RADIATION, null), 3);
                if (venus) player.setRemainingFireTicks(30);
            }
        } else left = Math.min(FULL, left + (cooled ? 12 : 5));
        player.setData(Mars.SHIELD.get(), left);
        return left;
    }
}
