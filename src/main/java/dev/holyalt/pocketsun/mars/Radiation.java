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
        return Venus.here(level) || Mercury.here(level) || Jupiter.here(level) || Galilean.harm(level) > 0 || Space.harsh(level) && MarsData.get(level.getServer()).radiation;
    }

    /** Уровень скафандра, если он надет целиком: 0, 2, 3 или 4. Детали разных уровней считаются по слабейшей. */
    public static int tier(Player player) {
        int least = 4;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var worn = player.getItemBySlot(slot);
            least = Math.min(least, worn.is(Mars.HELMET_4.get()) || worn.is(Mars.CHESTPLATE_4.get()) || worn.is(Mars.LEGGINGS_4.get()) || worn.is(Mars.BOOTS_4.get()) ? 4 : worn.is(Mars.HELMET_3.get()) || worn.is(Mars.CHESTPLATE_3.get()) || worn.is(Mars.LEGGINGS_3.get()) || worn.is(Mars.BOOTS_3.get()) ? 3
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
        boolean venus = Venus.here(player.level()), mercury = Mercury.here(player.level());
        int celsius = mercury ? Mercury.celsius(player.serverLevel(), eye) : 0;
        double harm = mercury ? Mercury.drain(player, eye, celsius) : (Jupiter.here(player.level()) || Galilean.here(player.level())) && tier(player) < 3 ? 6 : 1;
        if (Galilean.harm(player.level()) > 0) harm *= Galilean.harm(player.level());
        // свинцово-йовиевая ткань четвёртого скафандра держит вчетверо дольше
        if (tier(player) >= 4 && !venus) harm *= 0.25;
        // от радиации прикроет и скала, а жара Венеры стоит везде, где нет герметичных стен
        boolean open = (venus || mercury ? harm > 0 : player.level().canSeeSky(eye)) && (mercury || !Oxygen.sealed(player.level(), eye)) && !Flight.aboard(player.level(), eye) && !(player.getVehicle() instanceof Flight.Ship) && (mercury || !(player.getVehicle() instanceof Rover rover && rover.cools()));
        boolean cooled = venus && Heat.cooled(player.level(), eye);
        if (open && !cooled && !player.isCreative() && !player.isSpectator()) {
            // без полного комплекта защита выгорает за пятнадцать секунд
            double worn = (shielded(player) ? 1 : 20) * (venus ? Venus.drain(player) : harm) * Rules.share(Rules.SUIT);
            int next = Math.max(0, left - (int) worn - (player.getRandom().nextDouble() < worn % 1 ? 1 : 0));
            // предупреждаем за минуту до конца
            int minute = (venus || mercury) && tier(player) >= 3 ? 300 : 1200;
            if (left > minute && next <= minute || left > 0 && next == 0) player.displayClientMessage(Component.translatable((venus ? "pocketsun.venus.suit." : !mercury ? "pocketsun.radiation." : Mercury.exposed(player) ? "pocketsun.mercury.flare." : celsius > Mercury.HOT ? "pocketsun.venus.suit." : "pocketsun.mercury.cold.") + (next == 0 ? "over" : "low")), true);
            left = next;
            if (left == 0 && player.tickCount % 20 == 0) {
                player.hurt(MarsDamage.of(player.level(), venus || mercury && !Mercury.exposed(player) && celsius > Mercury.HOT ? MarsDamage.VENUS : mercury && !Mercury.exposed(player) ? MarsDamage.COLD : MarsDamage.RADIATION, null), 3);
                if (venus) player.setRemainingFireTicks(30);
                if (mercury && celsius < Mercury.COLD) player.setTicksFrozen(200);
            }
        } else left = Math.min(FULL, left + (cooled || mercury && Mercury.equipped(player.level(), eye) ? 12 : 5));
        player.setData(Mars.SHIELD.get(), left);
        return left;
    }
}
