package dev.holyalt.pocketsun.mars;

import static dev.holyalt.pocketsun.mars.VenusShape.hash;
import static dev.holyalt.pocketsun.mars.VenusShape.lerp;
import static dev.holyalt.pocketsun.mars.VenusShape.smooth;

import dev.holyalt.pocketsun.mars.VenusShape.Field;

/** Рельеф Меркурия: кратерные равнины, Равнина Жары с трещинами из середины, обрывы, светлые впадины, полярные кратеры без солнца и колодцы к железному ядру. */
final class MercuryShape {
    static final int PLAINS = 0, CALORIS = 1, SCARP = 2, SHADOW = 3, HOLLOWS = 4;
    /** Ниже этого уровня начинается металл. */
    static final int CORE = 38;
    /** С какого расстояния от экватора начинаются полярные кратеры. */
    static final int POLE = 1350;
    private static final int BASIN = 3200, WELL = 260;

    /** Расстояние до линии обрыва со знаком: плюс - верхняя сторона. */
    private static double fault(Field f, double x, double z) {
        double n = f.at(x * 0.12 + 1500, 3, z * 0.12), a = (f.at((x + 4) * 0.12 + 1500, 3, z * 0.12) - f.at((x - 4) * 0.12 + 1500, 3, z * 0.12)) / 8, b = (f.at(x * 0.12 + 1500, 3, (z + 4) * 0.12) - f.at(x * 0.12 + 1500, 3, (z - 4) * 0.12)) / 8;
        return n / Math.max(0.0006, Math.hypot(a, b));
    }

    private static double broken(Field f, double x, double z) {
        return smooth((f.at(x * 0.06 + 500, 2, z * 0.06) + 0.10) / 0.12);
    }

    /** Большая ударная равнина: середина и радиус; null - в этой клетке её нет. Ближайшая к посадке есть всегда. */
    static double[] basin(Field f, int cx, int cz) {
        if (cx == 0 && cz == 0) return new double[]{800, 540, 380};
        double z = (cz + 0.5) * BASIN;
        if (hash(f, cx, cz, 80) > 0.5) return null;
        return new double[]{(cx + 0.35 + 0.3 * hash(f, cx, cz, 81)) * BASIN, z, 300 + 120 * hash(f, cx, cz, 82)};
    }

    static double[] basinAt(Field f, double x, double z) {
        double[] c = basin(f, (int) Math.floor(x / BASIN), (int) Math.floor(z / BASIN));
        return c != null && Math.hypot(x - c[0], z - c[1]) < c[2] * 1.7 ? c : null;
    }

    /** Полярный кратер: расстояние до середины в долях радиуса или 9. */
    static double polar(Field f, double x, double z) {
        if (Math.abs(z) < POLE - 100) return 9;
        double best = 9;
        int cx = (int) Math.floor(x / 230), cz = (int) Math.floor(z / 230);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            int gx = cx + i, gz = cz + k;
            if (hash(f, gx, gz, 90) > 0.62) continue;
            double px = (gx + 0.35 + 0.3 * hash(f, gx, gz, 91)) * 230, pz = (gz + 0.35 + 0.3 * hash(f, gx, gz, 92)) * 230;
            if (Math.abs(pz) < POLE) continue;
            best = Math.min(best, Math.hypot(x - px, z - pz) / (52 + 34 * hash(f, gx, gz, 93)));
        }
        return best;
    }

    static double craters(Field f, double x, double z, int cell, double small, double large, double depth, double often, int salt) {
        double sum = 0;
        int cx = (int) Math.floor(x / cell), cz = (int) Math.floor(z / cell);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            int gx = cx + i, gz = cz + k;
            if (hash(f, gx, gz, salt) > often) continue;
            double r = lerp(hash(f, gx, gz, salt + 1), small, large), d = Math.hypot(x - (gx + 0.25 + 0.5 * hash(f, gx, gz, salt + 2)) * cell, z - (gz + 0.25 + 0.5 * hash(f, gx, gz, salt + 3)) * cell) / r;
            if (d > 1.6) continue;
            // у больших кратеров плоское дно и горка в середине
            double bowl = r > 34 ? Math.min(1, Math.max(d * d * 1.25, 0.18)) - 1 + 0.45 * smooth(1 - d / 0.22) : d * d * 1.16 - 1;
            sum += d < 1 ? depth * r * bowl : depth * r * 0.16 * smooth((1.6 - d) / 0.6);
        }
        return sum;
    }

    private static double pits(Field f, double x, double z) {
        return smooth((f.at(x * 0.22 - 2200, 6, z * 0.22) - 0.16) / 0.05) * smooth((f.at(x * 1.1 + 90, 8, z * 1.1) + 0.02) / 0.10);
    }

    static int zone(Field f, double x, double z) {
        if (polar(f, x, z) < 0.86) return SHADOW;
        double[] c = basinAt(f, x, z);
        if (c != null && Math.hypot(x - c[0], z - c[1]) < c[2] * 1.12) return CALORIS;
        double s = fault(f, x, z);
        if (s > -34 && s < 90 && broken(f, x, z) > 0.45) return SCARP;
        return f.at(x * 0.22 - 2200, 6, z * 0.22) > 0.15 ? HOLLOWS : PLAINS;
    }

    static double height(Field f, double x, double z) {
        double h = 106 + 8 * f.at(x * 0.45, 0, z * 0.45) + 2 * f.at(x * 2.0, 4, z * 2.0), pole = polar(f, x, z);
        double[] c = basinAt(f, x, z);
        double q = c == null ? 9 : Math.hypot(x - c[0], z - c[1]) / c[2], out = smooth((q - 0.9) / 0.3) * smooth((pole - 0.9) / 0.3);
        h += out * (craters(f, x, z, 250, 38, 84, 0.24, 0.62, 100) + craters(f, x, z, 84, 11, 26, 0.32, 0.62, 110)) + (0.35 + 0.65 * out) * craters(f, x, z, 30, 4, 9, 0.40, 0.5, 120);
        h -= 8 * out * pits(f, x, z);
        double s = fault(f, x, z), on = broken(f, x, z) * out;
        if (s > -5) h += on * (74 + 26 * f.at(x * 0.3, 14, z * 0.3)) * (s < 0 ? smooth((s + 5) / 5) : 1 - smooth(s / 300));
        if (q < 1.7) {
            double turn = Math.atan2(z - c[1], x - c[0]), r = q * c[2];
            // дно ровное, по краю кольцо гор
            h = lerp(1 - smooth((q - 0.88) / 0.1), h, 90 + 3 * f.at(x * 0.7, 17, z * 0.7));
            h += (40 + 22 * f.at(x * 0.9, 18, z * 0.9)) * smooth((q - 0.86) / 0.1) * (1 - smooth((q - 1.0) / 0.45));
            // «Паук»: трещины расходятся из середины
            double arm = turn * 17 / Math.PI / 2 + 0.35 * f.at(x * 0.5, 19, z * 0.5), off = Math.abs(arm - Math.round(arm)) * Math.PI * 2 / 17 * r, reach = c[2] * (0.50 + 0.22 * hash(f, (int) Math.round(arm), 5, 83));
            if (r > 24 && r < reach) h -= (30 - 14 * r / reach) * (1 - smooth((off - 2.2) / 2.4)) * smooth((reach - r) / 30);
            if (r < 34) h = lerp(1 - smooth((r - 25) / 8), h, 62 + 14 * (r / 26) * (r / 26));
        }
        if (pole < 1.5) h = pole < 1 ? lerp(1 - smooth((pole - 0.52) / 0.46), h + 6, 47 + 2 * f.at(x * 1.2, 22, z * 1.2)) : h + 6 * smooth((1.5 - pole) / 0.5);
        return Math.max(CORE + 5, Math.min(232, h));
    }

    // ------------------------------------------------------------------ ядро

    /** Колодец к ядру в клетке сетки: середина и радиус; null - клетка пуста. */
    static double[] well(Field f, int cx, int cz) {
        if (hash(f, cx, cz, 130) > 0.85) return null;
        double x = (cx + 0.3 + 0.4 * hash(f, cx, cz, 131)) * WELL, z = (cz + 0.3 + 0.4 * hash(f, cx, cz, 132)) * WELL;
        // не под площадкой ракеты и не в полярном кратере
        if (x * x + z * z < 150 * 150 || polar(f, x, z) < 1.2) return null;
        return new double[]{x, z, 6.5 + 2 * hash(f, cx, cz, 133)};
    }

    /** Подъёмник в середине колодца и мостик к его краю. */
    static Lift.Shaft shaft(Field f, double[] well) {
        int x = (int) Math.floor(well[0]), z = (int) Math.floor(well[1]), length = (int) Math.ceil(well[2]) + 3;
        int[] gap = hollow(f, x, z, well);
        int[] best = {1, 0};
        double low = 999;
        // туда, где край ниже: меньше шансов уткнуться мостиком в скалу
        for (int[] way : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            double h = height(f, x + way[0] * length, z + way[1] * length);
            if (h >= low) continue;
            low = h;
            best = way;
        }
        return new Lift.Shaft(x, z, gap == null ? 14 : gap[0], (int) Math.round(low), best[0], best[1], length);
    }

    static double[] nearest(Field f, double x, double z, double reach) {
        double[] best = null;
        double far = reach;
        int cx = (int) Math.floor(x / WELL), cz = (int) Math.floor(z / WELL);
        int n = Math.max(1, (int) Math.ceil(reach / WELL));
        for (int i = -n; i <= n; i++) for (int k = -n; k <= n; k++) {
            double[] c = well(f, cx + i, cz + k);
            if (c == null || Math.hypot(x - c[0], z - c[1]) >= far) continue;
            far = Math.hypot(x - c[0], z - c[1]);
            best = c;
        }
        return best;
    }

    /** Ходы в ядре: пол и потолок пустоты в этом столбце или null. */
    static int[] hollow(Field f, double x, double z, double[] well) {
        double n = f.at(x * 0.55 + 3100, 61, z * 0.55), a = (f.at((x + 2) * 0.55 + 3100, 61, z * 0.55) - f.at((x - 2) * 0.55 + 3100, 61, z * 0.55)) / 4, b = (f.at(x * 0.55 + 3100, 61, (z + 2) * 0.55) - f.at(x * 0.55 + 3100, 61, (z - 2) * 0.55)) / 4;
        double side = Math.abs(n) / Math.max(0.002, Math.hypot(a, b)), wide = 4.5 + 5 * Math.abs(f.at(x * 0.8, 63, z * 0.8)), floor = 17 + 9 * f.at(x * 0.35, 64, z * 0.35);
        int low = 99, high = -1;
        if (side < wide) {
            low = (int) Math.round(floor);
            high = (int) Math.round(floor + 7 * Math.sqrt(1 - side / wide * side / wide));
        }
        if (well != null) {
            // под колодцем зал
            double d = Math.hypot(x - well[0], z - well[1]) / 23;
            if (d < 1) {
                low = Math.min(low, 14 + (int) (3 * d * d));
                high = Math.max(high, 14 + (int) (18 * Math.sqrt(1 - d * d)));
            }
        }
        return high < low ? null : new int[]{Math.max(7, low), Math.min(CORE - 3, high)};
    }
}
