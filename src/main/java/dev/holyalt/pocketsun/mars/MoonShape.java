package dev.holyalt.pocketsun.mars;

import static dev.holyalt.pocketsun.mars.MercuryShape.craters;
import static dev.holyalt.pocketsun.mars.VenusShape.hash;
import static dev.holyalt.pocketsun.mars.VenusShape.lerp;
import static dev.holyalt.pocketsun.mars.VenusShape.smooth;

import dev.holyalt.pocketsun.mars.VenusShape.Field;

/** Рельеф Цереры и четырёх больших спутников Юпитера. Первые крупные места лежат недалеко от посадки у всех одинаково. */
final class MoonShape {
    static final int CERES = 0, IO = 1, EUROPA = 2, GANYMEDE = 3, CALLISTO = 4, TITAN = 5, RHEA = 6, IAPETUS = 7;
    /** Уровень лавы на Ио и воды под льдом Европы. */
    static final int SEA = 62;

    /** Зоны: у каждого мира свои, номер выбирает биом. */
    static int zone(int world, Field f, double x, double z) {
        return switch (world) {
            case CERES -> dome(x, z) < 1.3 ? 2 : occator(f, x, z) < 1.05 ? 1 : 0;
            case IO -> {
                double d = patera(f, x, z);
                yield d < 1.28 ? 3 : d > 1.5 && d < 2.5 && f.at(x * 0.3 + 70, 4, z * 0.3) > -0.05 ? 1 : f.at(x * 0.35 - 900, 7, z * 0.35) > 0.10 ? 2 : 0;
            }
            case EUROPA -> thin(f, x, z) > 0.5 ? 3 : Math.abs(ridge(f, x, z)) < 9 ? 1 : chaos(f, x, z) > 0.5 ? 2 : 0;
            case GANYMEDE -> range(f, x, z) > 0.30 ? 2 : grooved(f, x, z) > 0.5 ? 1 : 0;
            case CALLISTO -> valhalla(x, z) < 640 ? 2 : spires(f, x, z) > 0.5 ? 1 : 0;
            case TITAN -> lakes(f, x, z) > 0.5 ? 2 : xanadu(f, x, z) > 0.5 ? 1 : 0;
            case RHEA -> tirawa(x, z) < 1.1 ? 2 : Math.abs(cliff(f, x, z)) < 22 ? 1 : 0;
            case IAPETUS -> Math.abs(equator(f, x, z)) < 50 ? 2 : dark(f, x, z) > 0.5 ? 1 : 0;
            default -> IceShape.zone(world, f, x, z);
        };
    }

    static double height(int world, Field f, double x, double z) {
        double h = switch (world) {
            case CERES -> ceres(f, x, z);
            case IO -> io(f, x, z);
            case EUROPA -> europa(f, x, z);
            case GANYMEDE -> ganymede(f, x, z);
            case CALLISTO -> callisto(f, x, z);
            case TITAN -> titan(f, x, z);
            case RHEA -> rhea(f, x, z);
            case IAPETUS -> iapetus(f, x, z);
            default -> IceShape.height(world, f, x, z);
        };
        return Math.max(12, Math.min(236, h));
    }

    /** Расстояние до линии, где шум равен нулю, в блоках и со знаком. */
    private static double line(Field f, double x, double z, double k, double salt) {
        double n = f.at(x * k + salt, 3, z * k), a = (f.at((x + 4) * k + salt, 3, z * k) - f.at((x - 4) * k + salt, 3, z * k)) / 8, b = (f.at(x * k + salt, 3, (z + 4) * k) - f.at(x * k + salt, 3, (z - 4) * k)) / 8;
        return n / Math.max(0.0008, Math.hypot(a, b));
    }

    // ------------------------------------------------------------------ Церера

    /** Кратер с белыми пятнами соли: доля радиуса. Ближайший стоит всегда. */
    static double occator(Field f, double x, double z) {
        double best = Math.hypot(x - 330, z + 230) / 118;
        int cx = (int) Math.floor(x / 900), cz = (int) Math.floor(z / 900);
        if ((cx != 0 || cz != 0 && cz != -1) && hash(f, cx, cz, 200) < 0.4) best = Math.min(best, Math.hypot(x - (cx + 0.5) * 900, z - (cz + 0.5) * 900) / (80 + 50 * hash(f, cx, cz, 201)));
        return best;
    }

    /** Одинокая ледяная гора: самая высокая на Церере, с крутыми полосатыми боками. */
    static double dome(double x, double z) {
        return Math.hypot(x + 300, z - 260) / 62;
    }

    private static double ceres(Field f, double x, double z) {
        double o = occator(f, x, z), d = dome(x, z), out = smooth((o - 0.95) / 0.3) * smooth((d - 1.0) / 0.3);
        double h = 92 + 7 * f.at(x * 0.5, 0, z * 0.5) + 1.5 * f.at(x * 2.4, 4, z * 2.4) + out * (craters(f, x, z, 170, 26, 58, 0.26, 0.6, 210) + craters(f, x, z, 60, 8, 18, 0.34, 0.6, 220)) + (0.3 + 0.7 * out) * craters(f, x, z, 26, 3, 7, 0.42, 0.5, 230);
        if (o < 1.4) {
            h = o < 1 ? lerp(smooth((o - 0.62) / 0.36), 64 + 2 * f.at(x, 9, z), h + 9) : h + 9 * smooth((1.4 - o) / 0.4);
            // в середине провал, а в нём купол из соли
            if (o < 0.22) h += -9 * smooth((0.22 - o) / 0.05) + 15 * smooth((0.13 - o) / 0.11);
        }
        if (d < 1.15) h += (84 + 5 * f.at(x * 1.5, 12, z * 1.5)) * smooth((1.05 - d) / 0.62) - 5 * smooth((0.30 - d) / 0.2);
        return h;
    }

    // ------------------------------------------------------------------ Ио

    /** Патера - провал с лавовым озером: расстояние в долях радиуса. */
    static double patera(Field f, double x, double z) {
        double best = Math.hypot(x - 190, z - 120) / 40;
        int cx = (int) Math.floor(x / 330), cz = (int) Math.floor(z / 330);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            int gx = cx + i, gz = cz + k;
            if (hash(f, gx, gz, 240) > 0.55) continue;
            double px = (gx + 0.3 + 0.4 * hash(f, gx, gz, 241)) * 330, pz = (gz + 0.3 + 0.4 * hash(f, gx, gz, 242)) * 330;
            if (Math.hypot(px, pz) < 130) continue;
            best = Math.min(best, Math.hypot(x - px, z - pz) / (24 + 34 * hash(f, gx, gz, 243)) * (1 + 0.16 * f.at(x * 1.3, 15, z * 1.3)));
        }
        return best;
    }

    private static double io(Field f, double x, double z) {
        double d = patera(f, x, z), h = 86 + 6 * f.at(x * 0.4, 0, z * 0.4) + 1.2 * f.at(x * 2.2, 5, z * 2.2);
        // слоистые равнины: невысокие уступы серы
        double step = f.at(x * 0.7 + 40, 6, z * 0.7) * 5;
        h += (Math.floor(step) + smooth((step - Math.floor(step) - 0.7) / 0.3)) * 2.4;
        // горы Ио стоят поодиночке: плита, поднятая одним краем
        int cx = (int) Math.floor(x / 560), cz = (int) Math.floor(z / 560);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            int gx = cx + i, gz = cz + k;
            if (hash(f, gx, gz, 250) > 0.55) continue;
            double px = (gx + 0.3 + 0.4 * hash(f, gx, gz, 251)) * 560, pz = (gz + 0.3 + 0.4 * hash(f, gx, gz, 252)) * 560, turn = hash(f, gx, gz, 253) * Math.PI * 2;
            if (Math.hypot(px, pz) < 210) continue;
            double a = (x - px) * Math.cos(turn) + (z - pz) * Math.sin(turn), b = -(x - px) * Math.sin(turn) + (z - pz) * Math.cos(turn), wide = 74 + 40 * hash(f, gx, gz, 254);
            double up = smooth((a + wide) / (wide * 1.7)) * smooth((wide - a) / 14) * smooth((wide * 0.8 - Math.abs(b) + 10 * f.at(x, 21, z)) / 18);
            h += up * (62 + 58 * hash(f, gx, gz, 255)) * smooth((d - 1.2) / 0.5) * (1 + 0.12 * f.at(x * 1.8, 22, z * 1.8));
        }
        if (d < 1.35) {
            // обрыв, чёрное дно, в середине лава с островами
            h += 3.5 * smooth((1.35 - d) / 0.3);
            h = lerp(smooth((1.02 - d) / 0.16), h, 60.5 + 4 * smooth((d - 0.72) / 0.2) + 6 * smooth((f.at(x * 3.2, 31, z * 3.2) - 0.22) / 0.1));
        }
        return h;
    }

    // ------------------------------------------------------------------ Европа

    /** Двойные рыжие гряды: расстояние до ближайшей из двух сеток. */
    static double ridge(Field f, double x, double z) {
        double a = line(f, x, z, 0.16, 400), b = line(f, x, z, 0.24, -1300);
        return Math.abs(a) < Math.abs(b) ? a : b;
    }

    private static double chaos(Field f, double x, double z) {
        return smooth((f.at(x * 0.20 + 2100, 8, z * 0.20) - 0.14) / 0.05);
    }

    /** Свежая трещина: лёд в ней толщиной всего несколько блоков. Одна такая лежит возле посадки. */
    static double thin(Field f, double x, double z) {
        double own = 1 - smooth((Math.hypot((x + 90) / 26, (z - 40) / 9) - 0.8) / 0.4);
        double n = Math.abs(line(f, x, z, 0.10, 5200)), on = smooth((f.at(x * 0.25 - 40, 19, z * 0.25) - 0.20) / 0.06);
        return Math.max(own, on * (1 - smooth((n - 5) / 4)));
    }

    /** Подводное дно: где кончается океан. */
    static double floor(Field f, double x, double z) {
        return 24 + 9 * f.at(x * 0.8, 40, z * 0.8) + 3 * f.at(x * 2.6, 41, z * 2.6);
    }

    /** Нижняя сторона льда. */
    static double roof(Field f, double x, double z) {
        return 56 + 3 * f.at(x * 0.9, 45, z * 0.9);
    }

    private static double europa(Field f, double x, double z) {
        double h = 90 + 4 * f.at(x * 0.35, 0, z * 0.35), s = Math.abs(ridge(f, x, z)), c = chaos(f, x, z), t = thin(f, x, z);
        // гряда двойная: два вала и ложбина между ними
        h += (1 - c) * (s < 9 ? 5.5 * Math.exp(-Math.pow((s - 4.5) / 2.0, 2)) - 2.5 * Math.exp(-s * s / 3) : 0);
        if (c > 0) {
            // хаос: льдины раскололись, повернулись и вмёрзли
            int cx = (int) Math.floor(x / 26), cz = (int) Math.floor(z / 26), bx = 0, bz = 0;
            double near = 99, next = 99;
            for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
                double d = Math.hypot(x - (cx + i + 0.2 + 0.6 * hash(f, cx + i, cz + k, 260)) * 26, z - (cz + k + 0.2 + 0.6 * hash(f, cx + i, cz + k, 261)) * 26);
                if (d < near) {
                    next = near;
                    near = d;
                    bx = cx + i;
                    bz = cz + k;
                } else next = Math.min(next, d);
            }
            double lean = (x - bx * 26) * (hash(f, bx, bz, 262) - 0.5) * 0.35 + (z - bz * 26) * (hash(f, bx, bz, 263) - 0.5) * 0.35;
            h += c * (smooth((next - near - 1) / 3) * (4 + 9 * hash(f, bx, bz, 264) + lean) - 4);
        }
        return lerp(t, h, 69);
    }

    // ------------------------------------------------------------------ Ганимед

    static double range(Field f, double x, double z) {
        // хребет поднимается недалеко от посадки, дальше горы стоят где придётся
        double own = 0.62 * (1 - smooth((Math.abs((x - 260) * 0.8 + (z + 60) * 0.6) - 30) / 60)) * (1 - smooth((Math.abs((z + 60) * 0.8 - (x - 260) * 0.6) - 190) / 80));
        return Math.max(own, smooth((f.at(x * 0.14 + 800, 2, z * 0.14) - 0.20) / 0.22) * 0.9);
    }

    private static double grooved(Field f, double x, double z) {
        return smooth((f.at(x * 0.17 - 640, 6, z * 0.17) + 0.02) / 0.05);
    }

    private static double ganymede(Field f, double x, double z) {
        double g = grooved(f, x, z), m = range(f, x, z), h = 92 + 7 * f.at(x * 0.4, 0, z * 0.4) + 1.5 * f.at(x * 2.3, 4, z * 2.3);
        h += (1 - g) * (craters(f, x, z, 150, 20, 52, 0.22, 0.6, 270) + craters(f, x, z, 46, 6, 14, 0.32, 0.55, 280)) + 0.4 * craters(f, x, z, 120, 12, 26, 0.24, 0.3, 290);
        // борозды: пучки ровных гряд, в каждом поле своё направление
        double turn = Math.floor(f.at(x * 0.10 + 60, 11, z * 0.10) * 6) * 1.1, s = x * Math.cos(turn) + z * Math.sin(turn) + 14 * f.at(x * 0.5, 12, z * 0.5);
        h += g * (1 - smooth((m - 0.1) / 0.3)) * 3.6 * Math.sin(s * 0.44) * (0.7 + 0.3 * Math.sin(s * 0.071));
        // горы: острые гребни
        double crest = 1 - Math.min(1, Math.abs(f.at(x * 0.9 + 33, 13, z * 0.9)) * 3.2), fine = 1 - Math.min(1, Math.abs(f.at(x * 2.4, 14, z * 2.4)) * 3);
        return h + m * (42 + 74 * crest * crest + 12 * fine);
    }

    // ------------------------------------------------------------------ Каллисто

    /** Расстояние до середины Вальхаллы, самого большого кольцевого бассейна. */
    static double valhalla(double x, double z) {
        return Math.hypot(x - 420, z + 380);
    }

    private static double spires(Field f, double x, double z) {
        return smooth((f.at(x * 0.20 + 1700, 5, z * 0.20) - 0.02) / 0.05);
    }

    private static double callisto(Field f, double x, double z) {
        double v = valhalla(x, z), out = smooth((v - 600) / 80), h = 94 + 6 * f.at(x * 0.45, 0, z * 0.45) + 1.4 * f.at(x * 2.2, 4, z * 2.2);
        // кратер на кратере: поверхность не менялась четыре миллиарда лет
        h += (0.35 + 0.65 * out) * (craters(f, x, z, 190, 30, 66, 0.22, 0.75, 300) + craters(f, x, z, 74, 10, 24, 0.30, 0.8, 310) + craters(f, x, z, 30, 4, 10, 0.38, 0.75, 320));
        if (v < 660) {
            // кольца хребтов вокруг светлой середины: внешний склон пологий, внутренний крутой
            double ring = v / 54 + 0.22 * f.at(x * 0.6, 24, z * 0.6), at = ring - Math.floor(ring), up = at < 0.82 ? smooth(at / 0.82) : smooth((1 - at) / 0.18);
            h += v < 96 ? -10 + 4 * f.at(x, 25, z) : (24 + 30 * hash(f, (int) Math.floor(ring), 7, 330)) * Math.pow(up, 1.6) * smooth((660 - v) / 120) * (0.75 + 0.5 * Math.abs(f.at(x * 1.2, 26, z * 1.2)));
        }
        double on = spires(f, x, z) * out;
        if (on > 0) {
            // ледяные шпили: остатки древних валов
            int cx = (int) Math.floor(x / 30), cz = (int) Math.floor(z / 30);
            double top = 0;
            for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
                if (hash(f, cx + i, cz + k, 340) > 0.62) continue;
                double r = 5 + 6 * hash(f, cx + i, cz + k, 341), d = Math.hypot(x - (cx + i + 0.2 + 0.6 * hash(f, cx + i, cz + k, 342)) * 30, z - (cz + k + 0.2 + 0.6 * hash(f, cx + i, cz + k, 343)) * 30) / r;
                if (d < 1) top = Math.max(top, (14 + 34 * hash(f, cx + i, cz + k, 344)) * Math.pow(1 - d, 1.15));
            }
            h += on * top;
        }
        return h;
    }

    // ------------------------------------------------------------------ Титан

    /** Уровень метановых озёр. */
    static final int METHANE = 74;

    static double lakes(Field f, double x, double z) {
        // одно озеро всегда недалеко от посадки
        double own = 1 - smooth((Math.hypot(x + 170, (z + 130) * 1.3) + 26 * f.at(x * 1.4, 61, z * 1.4) - 74) / 26);
        return Math.max(own, smooth((f.at(x * 0.16 + 3300, 2, z * 0.16) - 0.17) / 0.06));
    }

    static double xanadu(Field f, double x, double z) {
        return smooth((f.at(x * 0.15 - 2100, 5, z * 0.15) - 0.06) / 0.08);
    }

    private static double titan(Field f, double x, double z) {
        double lake = lakes(f, x, z), high = xanadu(f, x, z) * (1 - lake), h = 86 + 4 * f.at(x * 0.4, 0, z * 0.4);
        // дюны: длинные параллельные валы, которые сходятся и расходятся
        double s = z * 0.96 + x * 0.28 + 30 * f.at(x * 0.35, 8, z * 0.35), wave = Math.abs(Math.sin(s * 0.062)), crest = 1 - wave;
        h += (1 - high) * (1 - lake) * (9 * Math.pow(crest, 1.7) * (0.7 + 0.6 * f.at(x * 0.7, 9, z * 0.7)) - 1);
        // нагорье Ксанаду: ледяные холмы, прорезанные руслами метановых рек
        double rough = 1 - Math.min(1, Math.abs(f.at(x * 0.7 + 50, 10, z * 0.7)) * 3), river = smooth((Math.abs(line(f, x, z, 0.42, 7700)) - 3) / 9);
        h += high * (10 + 34 * rough * rough + 6 * f.at(x * 2, 11, z * 2)) * (0.12 + 0.88 * river);
        // озёра: пологие берега, острова, в середине глубже
        if (lake > 0) h = lerp(lake, h, 68 - 7 * Math.max(0, f.at(x * 0.6, 12, z * 0.6)) + 16 * smooth((f.at(x * 1.1, 13, z * 1.1) - 0.22) / 0.12));
        // криовулкан
        double cone = Math.hypot(x - 380, z - 300) / 105;
        if (cone < 1) h = Math.max(h, 88 + 92 * Math.pow(1 - cone, 1.25) - 60 * smooth((0.20 - cone) / 0.12) + 4 * f.at(x * 2, 14, z * 2));
        return h;
    }

    // ------------------------------------------------------------------ Рея

    /** Ледяной обрыв: расстояние до линии разлома. */
    static double cliff(Field f, double x, double z) {
        return line(f, x, z, 0.13, 9100);
    }

    /** Бассейн Тирава: два удара один в другом. */
    static double tirawa(double x, double z) {
        return Math.hypot(x + 420, z - 330) / 190;
    }

    private static double rhea(Field f, double x, double z) {
        double t = tirawa(x, z), out = smooth((t - 1) / 0.3), s = cliff(f, x, z), h = 94 + 6 * f.at(x * 0.45, 0, z * 0.45) + 1.4 * f.at(x * 2.2, 4, z * 2.2);
        h += (0.3 + 0.7 * out) * (craters(f, x, z, 180, 26, 62, 0.28, 0.65, 400) + craters(f, x, z, 66, 9, 22, 0.34, 0.72, 410) + craters(f, x, z, 28, 4, 9, 0.40, 0.66, 420));
        // светлые полосы Реи - обрывы изо льда: одна сторона поднята стеной
        h += 21 * smooth((s + 5) / 10) * (1 - smooth((s - 30) / 70)) * out;
        if (t < 1.4) h += t < 1 ? -24 * (1 - t * t) + 30 * smooth((0.16 - t) / 0.12) - 9 * smooth((0.55 - Math.hypot(x + 380, z - 290) / 190) / 0.1) : 10 * smooth((1.4 - t) / 0.4);
        return h;
    }

    // ------------------------------------------------------------------ Япет

    /** Расстояние до хребта, который опоясывает Япет ровно по экватору. */
    static double equator(Field f, double x, double z) {
        return z - 150 + 9 * f.at(x * 0.5, 70, 0) + 3 * f.at(x * 2, 71, z);
    }

    /** Тёмная половина: пыль, которую Япет собирает передней стороной. */
    static double dark(Field f, double x, double z) {
        return smooth((x * 0.0022 + 0.9 * f.at(x * 0.5 + 900, 72, z * 0.5) + 0.25 * f.at(x * 2.4, 73, z * 2.4)) / 0.05);
    }

    private static double iapetus(Field f, double x, double z) {
        double s = Math.abs(equator(f, x, z)), h = 90 + 7 * f.at(x * 0.4, 0, z * 0.4) + 1.4 * f.at(x * 2.2, 4, z * 2.2), out = smooth((s - 50) / 25);
        h += (0.15 + 0.85 * out) * (craters(f, x, z, 230, 40, 84, 0.24, 0.6, 430) + craters(f, x, z, 70, 10, 24, 0.34, 0.74, 440) + craters(f, x, z, 29, 4, 10, 0.40, 0.7, 450));
        // стена высотой с Эверест: крутые бока, острые вершины, кое-где перевалы
        if (s < 58) h += (112 + 34 * f.at(x * 0.8, 74, 0) - 58 * smooth((Math.abs(f.at(x * 0.33 + 40, 75, 0)) - 0.27) / 0.08)) * Math.pow(Math.max(0, 1 - s / 58), 1.12) + 5 * f.at(x * 1.8, 76, z * 1.8) * (1 - s / 58);
        return h;
    }

    private MoonShape() {
    }
}
