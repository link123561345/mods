package dev.holyalt.pocketsun.landing;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** Где сейчас Фобос и Деймос. Фобос несётся навстречу солнцу и проходит небо за несколько минут, Деймос ползёт в другую сторону. */
public final class Moons {
    private static final double PHOBOS = 9600, DEIMOS = 52000, DRIFT = 40800;

    /** Для шейдера неба: угол и наклон Фобоса, угол и наклон Деймоса. */
    public static float[] places(Level level, float partial) {
        double t = level.getDayTime() + partial;
        return new float[]{angle(t / PHOBOS + 0.2), (float) (0.34 * Math.sin(t / DRIFT * Math.PI * 2)), angle(t / DEIMOS + 0.45), (float) (-0.40 * Math.cos(t / DRIFT * Math.PI * 1.4))};
    }

    private static float angle(double turns) {
        return (float) ((turns - Math.floor(turns)) * Math.PI * 2);
    }

    /** Насколько Фобос закрыл солнце: от 0 до 1. */
    public static float eclipse(Level level, float partial) {
        float[] m = places(level, partial);
        double a = level.getTimeOfDay(partial) * Math.PI * 2, x = -Math.sin(a), y = Math.cos(a), size = Math.sqrt(1 + m[1] * m[1]);
        if (y < 0.02) return 0;
        double far = Math.acos(Mth.clamp((x * Math.sin(m[0]) + y * Math.cos(m[0])) / size, -1, 1));
        float k = (float) Mth.clamp((0.074 - far) / 0.052, 0, 1);
        return k * k * (3 - 2 * k);
    }
}
