package dev.holyalt.pocketsun.mars;

import static dev.holyalt.pocketsun.mars.MercuryShape.craters;
import static dev.holyalt.pocketsun.mars.VenusShape.hash;
import static dev.holyalt.pocketsun.mars.VenusShape.lerp;
import static dev.holyalt.pocketsun.mars.VenusShape.smooth;

import dev.holyalt.pocketsun.mars.VenusShape.Field;

/** Рельеф Энцелада и четырёх спутников ледяных гигантов: Миранды, Титании, Тритона и Протея. */
final class IceShape {
    static final int ENCELADUS = 8, MIRANDA = 9, TITANIA = 10, TRITON = 11, PROTEUS = 12;

    static int zone(int world, Field f, double x, double z) {
        return switch (world) {
            case ENCELADUS -> Math.abs(stripe(f, x, z)) < 26 && south(f, x, z) > 0.4 ? 1 : old(f, x, z) > 0.5 ? 2 : 0;
            case MIRANDA -> Math.abs(verona(f, x, z)) < 46 ? 2 : corona(f, x, z)[0] < 1 ? 1 : 0;
            case TITANIA -> gertrude(x, z) < 1.1 ? 2 : messina(f, x, z) < 1.12 ? 1 : 0;
            case TRITON -> cap(f, x, z) > 0.5 ? 1 : lake(f, x, z) < 1.1 ? 2 : 0;
            case PROTEUS -> pharos(x, z) < 1.15 ? 1 : facet(f, x, z)[1] < 7 ? 2 : 0;
            default -> DwarfShape.zone(world, f, x, z);
        };
    }

    static double height(int world, Field f, double x, double z) {
        return Math.max(12, Math.min(240, switch (world) {
            case ENCELADUS -> enceladus(f, x, z);
            case MIRANDA -> miranda(f, x, z);
            case TITANIA -> titania(f, x, z);
            case TRITON -> triton(f, x, z);
            case PROTEUS -> proteus(f, x, z);
            default -> DwarfShape.height(world, f, x, z);
        }));
    }

    // ------------------------------------------------------------------ Энцелад

    /** Южное поле, где лёд разорван: ближайшее лежит рядом с посадкой. */
    static double south(Field f, double x, double z) {
        double own = 1 - smooth((Math.hypot((x - 210) * 0.8, (z - 40) * 1.1) - 170) / 40);
        return Math.max(own, smooth((f.at(x * 0.11 + 1900, 80, z * 0.11) - 0.12) / 0.06));
    }

    /** Тигровые полосы: четыре почти параллельные трещины через каждые 86 блоков. Расстояние до ближайшей. */
    static double stripe(Field f, double x, double z) {
        double s = x * 0.93 + z * 0.37 + 26 * f.at(x * 0.45, 81, z * 0.45) + 4 * f.at(x * 2.0, 82, z * 2.0) + 4;
        return s - Math.round(s / 86) * 86;
    }

    /** Полыньи: места, где трещина дошла до самого океана. */
    static double hole(Field f, double x, double z) {
        double along = -x * 0.37 + z * 0.93, cell = Math.floor(along / 74);
        int line = (int) Math.round((x * 0.93 + z * 0.37) / 86);
        double at = (cell + 0.5) * 74 + 20 * (hash(f, (int) cell, line, 500) - 0.5);
        return south(f, x, z) > 0.6 && Math.floorMod((int) cell + line, 3) == 0 ? Math.hypot((along - at) / 1.5, stripe(f, x, z)) : 99;
    }

    private static double old(Field f, double x, double z) {
        return smooth((f.at(x * 0.15 - 3100, 83, z * 0.15) - 0.04) / 0.06);
    }

    static double floor(Field f, double x, double z) {
        return 22 + 9 * f.at(x * 0.7, 84, z * 0.7) + 3 * f.at(x * 2.6, 85, z * 2.6);
    }

    static double roof(Field f, double x, double z) {
        return 54 + 4 * f.at(x * 0.9, 86, z * 0.9) + 60 * smooth((9 - hole(f, x, z)) / 4);
    }

    private static double enceladus(Field f, double x, double z) {
        double s = Math.abs(stripe(f, x, z)), in = south(f, x, z), o = old(f, x, z) * (1 - in), h = 92 + 5 * f.at(x * 0.35, 0, z * 0.35) + 1.2 * f.at(x * 1.8, 4, z * 1.8);
        h += o * (craters(f, x, z, 130, 18, 44, 0.28, 0.6, 460) + craters(f, x, z, 44, 6, 14, 0.36, 0.7, 470)) + (1 - o) * 1.6 * Math.sin((x * 0.5 - z * 0.8 + 20 * f.at(x * 0.6, 87, z * 0.6)) * 0.23);
        // по обе стороны трещины вал, сама она глубокая и узкая
        h += in * (15 * Math.exp(-Math.pow((s - 17) / 6.5, 2)) + 3 * f.at(x * 2.2, 88, z * 2.2) * smooth((34 - s) / 20));
        return lerp(in * smooth((12 - s) / 7), h, 66.5 + 1.5 * f.at(x * 1.5, 89, z * 1.5));
    }

    // ------------------------------------------------------------------ Миранда

    /** Верона - самый высокий обрыв Солнечной системы. Расстояние до его кромки. */
    static double verona(Field f, double x, double z) {
        return x * 0.55 - z * 0.835 - 215 + 30 * f.at(x * 0.45, 90, z * 0.45) + 8 * f.at(x * 1.7, 91, z * 1.7);
    }

    /** Короны: угловатые поля борозд. [доля радиуса, расстояние от середины, поворот]. */
    static double[] corona(Field f, double x, double z) {
        double[] best = ring(x, z, -230, 190, 175, 0.5);
        int cx = (int) Math.floor(x / 620), cz = (int) Math.floor(z / 620);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            if (hash(f, cx + i, cz + k, 510) > 0.6 || cx + i == -1 && cz + k == 0) continue;
            double[] next = ring(x, z, (cx + i + 0.3 + 0.4 * hash(f, cx + i, cz + k, 511)) * 620, (cz + k + 0.3 + 0.4 * hash(f, cx + i, cz + k, 512)) * 620, 110 + 90 * hash(f, cx + i, cz + k, 513), hash(f, cx + i, cz + k, 514) * 1.57);
            if (next[0] < best[0]) best = next;
        }
        return best;
    }

    private static double[] ring(double x, double z, double at, double to, double r, double turn) {
        double a = (x - at) * Math.cos(turn) + (z - to) * Math.sin(turn), b = -(x - at) * Math.sin(turn) + (z - to) * Math.cos(turn), d = Math.max(Math.abs(a), Math.abs(b) * 1.15) * 0.82 + 0.18 * Math.hypot(a, b);
        return new double[]{d / r, d, a - Math.abs(b)};
    }

    private static double miranda(Field f, double x, double z) {
        double v = verona(f, x, z), h = 88 + 8 * f.at(x * 0.4, 0, z * 0.4) + 1.5 * f.at(x * 2.2, 4, z * 2.2);
        double[] c = corona(f, x, z);
        double in = smooth((1 - c[0]) / 0.06);
        h += (1 - in) * (craters(f, x, z, 150, 20, 56, 0.26, 0.65, 520) + craters(f, x, z, 52, 7, 17, 0.34, 0.74, 530) + craters(f, x, z, 26, 3, 8, 0.40, 0.6, 540));
        // борозды идут уступами, в самой середине - шеврон, сложенный углом
        double s = c[0] < 0.38 ? c[2] * 0.62 : c[1], saw = s / 17 - Math.floor(s / 17);
        h += in * (-9 + 11 * Math.pow(saw < 0.72 ? saw / 0.72 : (1 - saw) / 0.28, 1.3) + 5 * Math.sin(s * 0.031) + 2 * f.at(x * 1.6, 92, z * 1.6));
        h += c[0] > 1 && c[0] < 1.14 ? 9 * smooth((1.14 - c[0]) / 0.08) : 0;
        // обрыв: внизу дно на 70, наверху плато на 215, по стене вертикальные рёбра
        double up = smooth((v + 9 + 5 * Math.abs(f.at(x * 3.0, 93, z * 3.0))) / 15), back = 1 - smooth((v - 60) / 330), foot = smooth((v + 60) / 50);
        return lerp(up, h - 22 * foot * (1 - up), h + 118 * back) + (v < 0 && v > -40 ? 12 * smooth((v + 40) / 38) * (1 - up) : 0);
    }

    // ------------------------------------------------------------------ Титания

    /** Каньон Мессина: доля ширины до стены. */
    static double messina(Field f, double x, double z) {
        double a = Math.abs(z * 0.9 + x * 0.42 + 190 + 60 * f.at(x * 0.28, 95, z * 0.28)) / 62, b = Math.abs(f.at(x * 0.13 + 4100, 96, z * 0.13)) / 0.045;
        return Math.min(a, b);
    }

    static double gertrude(double x, double z) {
        return Math.hypot(x - 330, z - 330) / 200;
    }

    private static double titania(Field f, double x, double z) {
        double m = messina(f, x, z), g = gertrude(x, z), out = smooth((g - 1) / 0.3), h = 112 + 8 * f.at(x * 0.4, 0, z * 0.4) + 1.6 * f.at(x * 2.2, 4, z * 2.2);
        h += (0.3 + 0.7 * out) * (craters(f, x, z, 170, 24, 60, 0.24, 0.6, 550) + craters(f, x, z, 58, 8, 19, 0.34, 0.72, 560) + craters(f, x, z, 27, 4, 9, 0.40, 0.62, 570));
        // стены каньона спускаются тремя ступенями
        if (m < 1.05) {
            double t = 1 - m, step = 0;
            for (int i = 0; i < 3; i++) step += smooth((t - 0.02 - 0.15 * i) / 0.055) / 3;
            h = lerp(step, h, 58 + 4 * f.at(x * 0.9, 97, z * 0.9) + 2 * f.at(x * 3, 98, z * 3)) + 7 * smooth((m - 0.90) / 0.1) * smooth((1.05 - m) / 0.05);
        }
        if (g < 1.4) h += g < 1 ? -30 * (1 - Math.pow(g, 4)) + 46 * Math.pow(smooth((0.26 - g) / 0.24), 1.4) * (1 + 0.3 * f.at(x * 1.8, 99, z * 1.8)) : 13 * smooth((1.4 - g) / 0.38);
        return h;
    }

    // ------------------------------------------------------------------ Тритон

    /** Розовая шапка азотного снега. */
    static double cap(Field f, double x, double z) {
        double own = smooth((z - 95 + 60 * f.at(x * 0.35, 100, z * 0.35)) / 20) * (1 - smooth((Math.hypot(x, z - 300) - 420) / 80));
        return Math.max(own, smooth((f.at(x * 0.12 - 5200, 101, z * 0.12) - 0.10) / 0.05));
    }

    /** Криолавовые озёра: ровное дно, вокруг уступы. */
    static double lake(Field f, double x, double z) {
        double best = Math.hypot(x + 210, z + 150) / 95 * (1 + 0.22 * f.at(x * 0.9, 102, z * 0.9));
        int cx = (int) Math.floor(x / 700), cz = (int) Math.floor(z / 700);
        if (hash(f, cx, cz, 580) < 0.55 && (cx != -1 || cz != -1)) best = Math.min(best, Math.hypot(x - (cx + 0.5) * 700, z - (cz + 0.5) * 700) / (70 + 60 * hash(f, cx, cz, 581)) * (1 + 0.22 * f.at(x * 0.9, 102, z * 0.9)));
        return best;
    }

    private static double triton(Field f, double x, double z) {
        double c = cap(f, x, z), l = lake(f, x, z), h = 90 + 5 * f.at(x * 0.35, 0, z * 0.35);
        // дынная корка: ячейки по сорок блоков, между ними острые валы
        double near = 99, next = 99;
        double px = x + 9 * f.at(x * 0.9, 103, z * 0.9), pz = z + 9 * f.at(x * 0.9, 104, z * 0.9);
        int cx = (int) Math.floor(px / 44), cz = (int) Math.floor(pz / 44);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            double d = Math.hypot(px - (cx + i + 0.15 + 0.7 * hash(f, cx + i, cz + k, 590)) * 44, pz - (cz + k + 0.15 + 0.7 * hash(f, cx + i, cz + k, 591)) * 44);
            if (d < near) {
                next = near;
                near = d;
            } else next = Math.min(next, d);
        }
        double wall = smooth((9 - (next - near)) / 9), dome = 5 * smooth((13 - near) / 13);
        h += (1 - c) * (11 * wall - 6 + dome) + c * (6 + 3 * f.at(x * 0.8, 105, z * 0.8) + 2.5 * Math.sin((x * 0.3 + z + 30 * f.at(x * 0.5, 106, z * 0.5)) * 0.10));
        // длинные двойные гряды пересекают всё
        double s = Math.abs(f.at(x * 0.17 + 700, 107, z * 0.17)) * 260;
        h += 8 * Math.exp(-Math.pow((s - 5) / 2.4, 2)) - 4 * Math.exp(-s * s / 5);
        if (l < 1.25) h = l < 1 ? 78 + 2.2 * Math.floor(3 * smooth((l - 0.55) / 0.42)) : lerp(smooth((1.25 - l) / 0.2), h, 92);
        return h;
    }

    // ------------------------------------------------------------------ Протей

    /** Фарос: кратер размером почти с полспутника. */
    static double pharos(double x, double z) {
        return Math.hypot(x + 250, z - 260) / 210;
    }

    /** Протей угловатый: плоские грани на разной высоте. [высота грани, расстояние до ребра]. */
    static double[] facet(Field f, double x, double z) {
        int cx = (int) Math.floor(x / 210), cz = (int) Math.floor(z / 210), bx = 0, bz = 0;
        double near = 1e9, next = 1e9;
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            double d = Math.hypot(x - (cx + i + 0.1 + 0.8 * hash(f, cx + i, cz + k, 600)) * 210, z - (cz + k + 0.1 + 0.8 * hash(f, cx + i, cz + k, 601)) * 210);
            if (d < near) {
                next = near;
                near = d;
                bx = cx + i;
                bz = cz + k;
            } else next = Math.min(next, d);
        }
        double lean = (x - (bx + 0.5) * 210) * (hash(f, bx, bz, 602) - 0.5) * 0.42 + (z - (bz + 0.5) * 210) * (hash(f, bx, bz, 603) - 0.5) * 0.42;
        return new double[]{34 * hash(f, bx, bz, 604) + lean, (next - near) / 2};
    }

    private static double proteus(Field f, double x, double z) {
        double p = pharos(x, z), out = smooth((p - 1) / 0.25);
        double[] face = facet(f, x, z);
        double h = 84 + face[0] * smooth(face[1] / 12) + 14 * (1 - smooth(face[1] / 12)) + 3 * f.at(x * 0.9, 0, z * 0.9) + 1.5 * f.at(x * 2.6, 4, z * 2.6);
        h += (0.35 + 0.65 * out) * (craters(f, x, z, 160, 22, 58, 0.26, 0.7, 610) + craters(f, x, z, 56, 8, 20, 0.36, 0.8, 620) + craters(f, x, z, 26, 4, 10, 0.42, 0.75, 630));
        if (p < 1.4) h = p < 1 ? lerp(smooth((p - 0.60) / 0.38), 52 + 5 * f.at(x * 0.8, 108, z * 0.8) + 40 * smooth((0.17 - p) / 0.15), h) : h + 16 * smooth((1.4 - p) / 0.38);
        return h;
    }

    private IceShape() {
    }
}
