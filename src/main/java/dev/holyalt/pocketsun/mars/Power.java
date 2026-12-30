package dev.holyalt.pocketsun.mars;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Рост выработки по этапам. На каждой планете собирают усилитель следующего уровня: он ставится в любой генератор
 * и умножает его ток, а станок с ним во столько же раз быстрее работает и во столько же больше берёт.
 */
public final class Power {
    /** Во сколько раз усиливает уровень: 0 - без усилителя, дальше Марс, спутники, Венера, Меркурий, Юпитер, Сатурн, Уран, Нептун. */
    private static final int[] TIMES = {1, 2, 3, 4, 5, 6, 8, 10, 13};
    public static final int LEVELS = TIMES.length - 1;

    public static int times(int level) {
        return TIMES[Math.max(0, Math.min(LEVELS, level))];
    }

    /** Какой уровень у этого предмета, 0 - это не усилитель. */
    public static int level(ItemStack stack) {
        return stack.getItem() instanceof Amplifier amplifier ? amplifier.level : 0;
    }

    /** Куда усилитель вставить нельзя: хранилища, свет, воздух, климат и солнечная кузница работают по-своему. */
    static boolean fits(Machine.Kind kind) {
        return switch (kind) {
            case NODE, BATTERY, VAULT, LAMP, OXYGEN, COOLER, CLIMATE, FORGE, SCOPE -> false;
            default -> true;
        };
    }

    public static class Amplifier extends Item {
        public final int level;

        public Amplifier(int level, Properties properties) {
            super(properties);
            this.level = level;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("pocketsun.amp.power", times(level)).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("pocketsun.amp.tip").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("pocketsun.amp.tip2").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    private Power() {
    }
}
