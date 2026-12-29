package dev.holyalt.pocketsun.mars;

import static dev.holyalt.pocketsun.mars.MercuryShape.craters;
import static dev.holyalt.pocketsun.mars.VenusShape.hash;
import static dev.holyalt.pocketsun.mars.VenusShape.lerp;
import static dev.holyalt.pocketsun.mars.VenusShape.smooth;

import dev.holyalt.pocketsun.mars.VenusShape.Field;

/** Рельеф миров за Нептуном: Плутон, Харон, Хаумеа, Макемаке и Эрида. */
final class DwarfShape {
    static final int PLUTO = 13, CHARON = 14, HAUMEA = 15, MAKEMAKE = 16, ERIS = 17;

    static int zone(int world, Field f, double x, double z) {
        return switch (world) {
            case PLUTO -> sputnik(f, x, z) < 1 ? 1 : blades(f, x, z) > 0.5 ? 2 : 0;
            case CHARON -> serenity(f, x, z) < 1.1 ? 1 : mordor(f, x, z) > 0.5 ? 2 : 0;
            case HAUMEA -> spot(f, x, z) < 1 ? 1 : shards(f, x, z) > 0.5 ? 2 : 0;
            case MAKEMAKE -> warm(f, x, z) < 1 ? 2 : tholin(f, x, z) > 0.5 ? 1 : 0;
            default -> Math.abs(rift(f, x, z)) < 24 ? 2 : rough(f, x, z) > 0.5 ? 1 : 0;
        };
    }

    static double height(int world, Field f, double x, double z) {
        return Math.max(12, Math.min(240, switch (world) {
            case PLUTO -> pluto(f, x, z);
            case CHARON -> charon(f, x, z);
            case HAUMEA -> haumea(f, x, z);
            case MAKEMAKE -> makemake(f, x, z);
            default -> eris(f, x, z);
        }));
    }

    /** Ячейки неправильной формы: [расстояние до середины, до ребра, номер от 0 до 1]. */
    static double[] cell(Field f, double x, double z, double size, int salt) {
        int cx = (int) Math.floor(x / size), cz = (int) Math.floor(z / size);
        double near = 1e9, next = 1e9, id = 0;
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            double d = Math.hypot(x - (cx + i + 0.15 + 0.7 * hash(f, cx + i, cz + k, salt)) * size, z - (cz + k + 0.15 + 0.7 * hash(f, cx + i, cz + k, salt + 1)) * size);
            if (d < near) {
                next = near;
                near = d;
                id = hash(f, cx + i, cz + k, salt + 2);
            } else next = Math.min(next, d);
        }
        return new double[]{near, (next - near) / 2, id};
    }

    // ------------------------------------------------------------------ Плутон

    /** Равнина Спутника, западная половина сердца: доля радиуса до берега. */
    static double sputnik(Field f, double x, double z) {
        return Math.hypot((x + 330) * 1.05, (z - 40) * 0.78) / 250 + 0.13 * f.at(x * 0.7, 120, z * 0.7) + 0.05 * f.at(x * 2.4, 121, z * 2.4);
    }

    /** Ребристая земля Тартара: ледяные лезвия выше дома. */
    static double blades(Field f, double x, double z) {
        double own = 1 - smooth((Math.hypot((x - 330) * 0.9, z + 60) - 170) / 40);
        return sputnik(f, x, z) < 1.5 ? 0 : Math.max(own, smooth((f.at(x * 0.12 + 6100, 122, z * 0.12) - 0.12) / 0.06));
    }

    /** Гора Райт, криовулкан с дырой вместо вершины. */
    static double wright(double x, double z) {
        return Math.hypot(x + 40, z - 400) / 170;
    }

    private static double pluto(Field f, double x, double z) {
        double s = sputnik(f, x, z), b = blades(f, x, z), w = wright(x, z), h = 104 + 9 * f.at(x * 0.35, 0, z * 0.35) + 2 * f.at(x * 1.9, 4, z * 1.9);
        h += (1 - b) * (craters(f, x, z, 160, 20, 58, 0.24, 0.55, 640) + craters(f, x, z, 54, 7, 18, 0.34, 0.66, 650));
        // лезвия тянутся с севера на юг, кромки острые
        double line = x * 0.94 + z * 0.22 + 14 * f.at(x * 0.9, 123, z * 0.9), saw = Math.abs(line / 19 - Math.floor(line / 19) - 0.5) * 2;
        h += b * (4 + (20 + 10 * f.at(x * 0.6, 124, z * 0.6)) * Math.pow(saw, 2.2));
        if (w < 1.2) h += w < 0.3 ? lerp(smooth((0.3 - w) / 0.22), 62, -22) : 62 * Math.pow(smooth((1.2 - w) / 0.9), 1.2) + 4 * f.at(x * 1.4, 125, z * 1.4) * smooth((1.2 - w) / 0.3);
        // ледник лежит на дне чаши, по берегу стоят глыбы водяного льда величиной с Альпы
        double rim = smooth((s - 0.98) / 0.05) * smooth((1.34 - s) / 0.18);
        if (rim > 0) {
            double[] block = cell(f, x, z, 46, 660);
            h += rim * (block[2] * 46 + (x * (block[2] - 0.5) + z * (hash(f, (int) (block[2] * 9999), 3, 663) - 0.5)) % 23 * 0.5) * smooth(block[1] / 6);
        }
        if (s < 1.02) {
            // азотный лёд кипит медленно, как каша: ячейки вздуты посередине, между ними желоба
            double[] pot = cell(f, x + 7 * f.at(x * 1.1, 126, z * 1.1), z + 7 * f.at(x * 1.1, 127, z * 1.1), 58, 670);
            h = lerp(smooth((1.02 - s) / 0.05), h, 72 + 2.6 * smooth(pot[1] / 14) - 2.4 * smooth((2.6 - pot[1]) / 2.2));
        }
        return h;
    }

    // ------------------------------------------------------------------ Харон

    /** Каньон Серенити: доля ширины до стены. */
    static double serenity(Field f, double x, double z) {
        return Math.min(Math.abs(z * 0.96 - x * 0.22 + 170 + 55 * f.at(x * 0.3, 130, z * 0.3)) / 54, Math.abs(z * 0.9 - x * 0.36 + 330 + 40 * f.at(x * 0.34, 131, z * 0.34)) / 34);
    }

    /** Красная шапка Мордор: толины, прилетевшие с Плутона. */
    static double mordor(Field f, double x, double z) {
        return Math.max(smooth((-z - 420 + 60 * f.at(x * 0.4, 132, z * 0.4)) / 24), 1 - smooth((Math.hypot(x - 250, (z - 210) * 1.1) - 130 + 22 * f.at(x * 0.8, 133, z * 0.8)) / 16));
    }

    /** Гора Кубрика: стоит в собственном рву. */
    static double kubrick(double x, double z) {
        return Math.hypot(x + 230, z - 220) / 92;
    }

    private static double charon(Field f, double x, double z) {
        double c = serenity(f, x, z), k = kubrick(x, z), h = 98 + 6 * f.at(x * 0.32, 0, z * 0.32) + 1.4 * f.at(x * 2.0, 4, z * 2.0);
        h += craters(f, x, z, 170, 20, 52, 0.22, 0.45, 680) + craters(f, x, z, 58, 7, 17, 0.34, 0.58, 690);
        // на юге разлился жидкий аммиачный лёд и застыл длинными жилами
        h += 1.8 * Math.sin((x * 0.25 + z * 0.8 + 24 * f.at(x * 0.5, 134, z * 0.5)) * 0.17) * smooth((z - 20) / 60);
        if (c < 1.06) {
            double t = 1 - c, step = 0;
            for (int i = 0; i < 4; i++) step += smooth((t - 0.01 - 0.11 * i) / 0.045) / 4;
            h = lerp(step, h, 40 + 6 * f.at(x * 0.8, 135, z * 0.8) + 2 * f.at(x * 3, 136, z * 3));
        } else if (c < 1.3) h += 9 * smooth((1.3 - c) / 0.2);
        if (k < 1.5) h += k < 0.72 ? 58 * Math.pow(smooth((0.72 - k) / 0.62), 0.9) * (1 + 0.14 * f.at(x * 1.7, 137, z * 1.7)) - 15 : -15 * smooth((1.5 - k) / 0.55);
        return h;
    }

    // ------------------------------------------------------------------ Хаумеа

    /** Тёмно-красное пятно: доля радиуса. */
    static double spot(Field f, double x, double z) {
        return Math.hypot(x + 230, (z + 190) * 1.2) / 135 + 0.16 * f.at(x * 0.9, 140, z * 0.9);
    }

    /** Поля кристаллов. */
    static double shards(Field f, double x, double z) {
        return Math.max(1 - smooth((Math.hypot((x - 230) * 0.8, z - 90) - 130) / 30), smooth((f.at(x * 0.14 - 7300, 141, z * 0.14) - 0.12) / 0.05));
    }

    private static double haumea(Field f, double x, double z) {
        // от вращения планета вытянулась: вдоль одной оси земля поднимается огромными плавными валами
        double h = 82 + 40 * (0.5 - 0.5 * Math.cos(x * Math.PI / 620)) + 7 * f.at(x * 0.4, 0, z * 0.4) + 1.6 * f.at(x * 2.0, 4, z * 2.0), s = shards(f, x, z), r = spot(f, x, z);
        h += (1 - 0.6 * s) * (craters(f, x, z, 180, 18, 50, 0.24, 0.42, 700) + craters(f, x, z, 60, 7, 18, 0.32, 0.5, 710));
        double[] face = cell(f, x, z, 27, 720);
        h += s * (face[2] * 9 - 2) * smooth(face[1] / 2.5);
        if (r < 1.15) h -= 14 * smooth((1.15 - r) / 0.5);
        return h;
    }

    // ------------------------------------------------------------------ Макемаке

    /** Тёплые тёмные пятна, где из глубины подходит метан. */
    static double warm(Field f, double x, double z) {
        double best = Math.hypot(x - 190, z + 150) / 82;
        int cx = (int) Math.floor(x / 480), cz = (int) Math.floor(z / 480);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) if (hash(f, cx + i, cz + k, 730) < 0.6 && (cx + i != 0 || cz + k != -1) && (cx + i != 0 || cz + k != 0))
            best = Math.min(best, Math.hypot(x - (cx + i + 0.25 + 0.5 * hash(f, cx + i, cz + k, 731)) * 480, z - (cz + k + 0.25 + 0.5 * hash(f, cx + i, cz + k, 732)) * 480) / (50 + 50 * hash(f, cx + i, cz + k, 733)));
        return best * (1 + 0.24 * f.at(x * 1.1, 145, z * 1.1));
    }

    static double tholin(Field f, double x, double z) {
        return smooth((f.at(x * 0.18 + 900, 146, z * 0.18) - 0.05) / 0.05);
    }

    private static double makemake(Field f, double x, double z) {
        double w = warm(f, x, z), t = tholin(f, x, z), h = 90 + 9 * f.at(x * 0.3, 0, z * 0.3) + 1.2 * f.at(x * 2.0, 4, z * 2.0);
        // метан слежался зёрнами с кулак и собрался в низкие валы, как галька на пляже
        double line = x * 0.42 + z * 0.9 + 34 * f.at(x * 0.42, 147, z * 0.42);
        h += (1 - t) * 3.6 * Math.pow(Math.abs(Math.sin(line * 0.058)), 1.6) - 6 * t;
        h += (0.4 + 0.3 * t) * craters(f, x, z, 150, 16, 46, 0.22, 0.4, 740);
        if (w < 1.2) h = lerp(smooth((1.2 - w) / 0.28), h, 82 + 26 * Math.pow(smooth((0.95 - w) / 0.9), 0.8) + 2 * f.at(x * 1.6, 148, z * 1.6));
        return h;
    }

    // ------------------------------------------------------------------ Эрида

    /** Трещина Раздора: расстояние до её середины. */
    static double rift(Field f, double x, double z) {
        double s = x * 0.86 - z * 0.52 - 170 + 44 * f.at(x * 0.36, 150, z * 0.36) + 6 * f.at(x * 2.0, 151, z * 2.0);
        return s - Math.round(s / 430) * 430;
    }

    static double rough(Field f, double x, double z) {
        return smooth((f.at(x * 0.16 + 3300, 152, z * 0.16) - 0.03) / 0.06);
    }

    private static double eris(Field f, double x, double z) {
        double s = Math.abs(rift(f, x, z)), r = rough(f, x, z), h = 96 + 6 * f.at(x * 0.3, 0, z * 0.3) + 0.8 * f.at(x * 1.8, 4, z * 1.8);
        // там, где воздух лёг снегом, всё гладко; старые хребты торчат из-под него
        double ridge = 1 - Math.abs(f.at(x * 0.7, 153, z * 0.7)) * 2.6;
        h += r * (26 * Math.pow(Math.max(0, ridge), 2.4) + 5 * f.at(x * 1.5, 154, z * 1.5)) + (0.25 + 0.75 * r) * craters(f, x, z, 170, 20, 54, 0.22, 0.5, 750);
        h += 8 * smooth((44 - s) / 16) * smooth((s - 18) / 8);
        return lerp(smooth((23 - s) / 9), h, 34 + 5 * f.at(x * 0.9, 155, z * 0.9));
    }

    private DwarfShape() {
    }
}
