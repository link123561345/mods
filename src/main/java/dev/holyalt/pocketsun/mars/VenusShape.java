package dev.holyalt.pocketsun.mars;

/** Рельеф Венеры: лавовые равнины, блинные купола и щитовые вулканы, складчатые плато, разломы и горы с металлическим инеем. */
final class VenusShape {
    static final int PLAINS = 0, DOMES = 1, PLATEAU = 2, CHASM = 3, PEAKS = 4;
    /** Ниже этого уровня всё, что открыто, залито лавой. */
    static final int LAVA = 22;
    private static final int CELL = 900, PAN = 96;

    interface Field {
        double at(double x, double y, double z);
    }

    static double smooth(double v) {
        v = Math.max(0, Math.min(1, v));
        return v * v * (3 - 2 * v);
    }

    static double lerp(double k, double a, double b) {
        return a + (b - a) * k;
    }

    static double hash(Field f, int x, int z, int salt) {
        long bits = Double.doubleToLongBits(f.at(x * 137.31 + salt * 11.7, salt * 3.3, z * 151.77 - salt * 7.1)) * 0x9E3779B97F4A7C15L;
        bits ^= bits >>> 31;
        return (bits >>> 9 & 0xFFFF) / 65535.0;
    }

    private static double peaks(Field f, double x, double z) {
        return smooth((f.at(x * 0.15 - 700, 5, z * 0.15) - 0.30) / 0.17);
    }

    private static double plateau(Field f, double x, double z) {
        return smooth((f.at(x * 0.17 + 300, 1, z * 0.17) - 0.17) / 0.07);
    }

    private static double rift(Field f, double x, double z) {
        double b = Math.abs(f.at(x * 0.13 + 900, 9, z * 0.13)), on = smooth((f.at(x * 0.08 - 200, 2, z * 0.08) + 0.10) / 0.12);
        return on * (1 - smooth((b - 0.010) / 0.070));
    }

    private static boolean pancakes(Field f, double x, double z) {
        return f.at(x * 0.20 - 1300, 7, z * 0.20) > 0.13;
    }

    /** Щитовой вулкан в клетке сетки: середина, радиус, высота кромки кратера; null - клетка пуста. */
    static double[] volcano(Field f, int cx, int cz) {
        if (hash(f, cx, cz, 60) > 0.72) return null;
        double x = (cx + 0.25 + 0.5 * hash(f, cx, cz, 61)) * CELL, z = (cz + 0.25 + 0.5 * hash(f, cx, cz, 62)) * CELL, r = 140 + 60 * hash(f, cx, cz, 63);
        // рядом с первой посадкой вулкана нет
        if (x * x + z * z < 430.0 * 430) return null;
        return new double[]{x, z, r, 68 + 62 * Math.pow(1 - 24 / r, 1.25) + 5};
    }

    static double[] volcanoAt(Field f, double x, double z) {
        double[] c = volcano(f, (int) Math.floor(x / CELL), (int) Math.floor(z / CELL));
        return c != null && Math.hypot(x - c[0], z - c[1]) < c[2] ? c : null;
    }

    /** Ближайший вулкан или null. */
    static double[] nearest(Field f, double x, double z, double reach) {
        double[] best = null;
        double far = reach;
        int cx = (int) Math.floor(x / CELL), cz = (int) Math.floor(z / CELL);
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            double[] c = volcano(f, cx + i, cz + k);
            if (c == null || Math.hypot(x - c[0], z - c[1]) >= far) continue;
            far = Math.hypot(x - c[0], z - c[1]);
            best = c;
        }
        return best;
    }

    /** Уровень лавового озера в кратере или -1. */
    static int lake(Field f, int x, int z) {
        double[] c = volcanoAt(f, x, z);
        return c != null && Math.hypot(x - c[0], z - c[1]) < 23 ? (int) c[3] - 8 : -1;
    }

    static int zone(Field f, double x, double z) {
        if (volcanoAt(f, x, z) != null) return DOMES;
        if (rift(f, x, z) > 0.30) return CHASM;
        if (peaks(f, x, z) > 0.25) return PEAKS;
        if (plateau(f, x, z) > 0.45) return PLATEAU;
        return pancakes(f, x, z) ? DOMES : PLAINS;
    }

    static double height(Field f, double x, double z) {
        double h = 66 + 7 * f.at(x * 0.5, 0, z * 0.5) + 2.4 * f.at(x * 2.1, 4, z * 2.1);
        double t = plateau(f, x, z), p = peaks(f, x, z), k = rift(f, x, z), flat = (1 - t) * (1 - p);
        // русла застывшей лавы и валы сжатия
        h -= 5.5 * flat * (1 - smooth(Math.abs(f.at(x * 0.33 + 50, 11, z * 0.33)) / 0.030));
        h += 3.5 * flat * (1 - smooth(Math.abs(f.at(x * 0.70, 13, z * 0.70)) / 0.055));
        if (t > 0) {
            // складки в двух направлениях, как смятая бумага
            double a = Math.abs(f.at((x * 0.86 + z * 0.50) * 0.95, 21, (z * 0.86 - x * 0.50) * 0.30)), b = Math.abs(f.at((x * 0.40 - z * 0.92) * 0.80, 23, (z * 0.40 + x * 0.92) * 0.26));
            h += t * (1 - p) * (22 + 17 * smooth((0.26 - a) / 0.26) + 11 * smooth((0.24 - b) / 0.24) - 7 * smooth((b - 0.34) / 0.2));
        }
        if (p > 0) {
            double m = Math.max(0, 1 - Math.abs(f.at(x * 0.50, 31, z * 0.50)) * 2.3), n = Math.max(0, 1 - Math.abs(f.at(x * 1.25, 33, z * 1.25)) * 2.2);
            h += p * (30 + 92 * m * m * (0.45 + 0.55 * p) + 20 * n * m);
        }
        if (k > 0) {
            // стены спускаются ступенями
            double q = k * 5, s = Math.min(1, (Math.floor(q) + smooth((q - Math.floor(q) - 0.5) / 0.5)) / 5);
            h = lerp(s, h, 17 + 5 * f.at(x * 1.3, 41, z * 1.3));
        }
        double pan = 0;
        int cx = (int) Math.floor(x / PAN), cz = (int) Math.floor(z / PAN);
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int gx = cx + i, gz = cz + j;
            if (hash(f, gx, gz, 70) > 0.70) continue;
            double px = (gx + 0.3 + 0.4 * hash(f, gx, gz, 71)) * PAN, pz = (gz + 0.3 + 0.4 * hash(f, gx, gz, 72)) * PAN;
            if (!pancakes(f, px, pz) || rift(f, px, pz) > 0.05 || peaks(f, px, pz) > 0.05) continue;
            double r = 20 + 26 * hash(f, gx, gz, 73), high = 9 + 13 * hash(f, gx, gz, 74), d = Math.hypot(x - px, z - pz) / r;
            if (d > 1.1) continue;
            double turn = Math.atan2(z - pz, x - px), crack = smooth((Math.abs(Math.sin(turn * 3.5 + gx)) - 0.10) / 0.12);
            pan = Math.max(pan, high * smooth((1.04 - d) / 0.17) - 2.6 * (1 - smooth(d / 0.28)) - 1.8 * (1 - crack) * smooth((d - 0.2) / 0.2) * smooth((0.95 - d) / 0.1));
        }
        h += pan * (1 - k);
        double[] c = volcanoAt(f, x, z);
        if (c != null) {
            double r = Math.hypot(x - c[0], z - c[1]), turn = Math.atan2(z - c[1], x - c[0]);
            double rough = 2.6 * Math.abs(Math.sin(turn * 15 + Math.sin(r / 23) * 0.7 + c[0])) * smooth((r - 26) / 20) * smooth((c[2] - r) / 40);
            double cone = 60 + 70 * Math.pow(Math.max(0, 1 - r / c[2]), 1.25) + rough;
            h = Math.max(h, cone);
            if (r < 34) h = lerp(smooth((r - 21) / 7), c[3] - 17, Math.max(h, c[3] - 0.10 * (r - 24)));
        }
        return Math.max(9, Math.min(228, h));
    }

    // ------------------------------------------------------------------ лавовые трубки

    /** Уровень, по которому ходят в трубке. Лава в русле стоит на два блока ниже. */
    static final int FLOOR = 23;

    private static double line(Field f, double x, double z) {
        return f.at(x * 0.19 + 2100, 51, z * 0.19);
    }

    /** Трубка под этим местом: расстояние до её середины со знаком, полуширина (0 - трубки нет), насколько провалена крыша, от 0 до 1. */
    static double[] tube(Field f, double x, double z) {
        double n = line(f, x, z), a = (line(f, x + 3, z) - line(f, x - 3, z)) / 6, b = (line(f, x, z + 3) - line(f, x, z - 3)) / 6, s = n / Math.max(0.0005, Math.hypot(a, b));
        if (Math.abs(s) > 60) return new double[]{Math.copySign(60, s), 0, 0};
        double w = Math.max(5, Math.min(11, 7.6 + 13 * f.at(x * 0.9 - 500, 53, z * 0.9))) * (1 - plateau(f, x, z)) * (1 - peaks(f, x, z));
        return new double[]{s, w < 3.2 ? 0 : w, smooth((f.at(x * 0.7 + 700, 55, z * 0.7) - 0.19) / 0.09)};
    }

    /** Ближайший провал, через который можно спуститься в трубку, или null. */
    static int[] skylight(Field f, int x, int z, int reach) {
        int[] best = null;
        double far = reach;
        int cx = Math.floorDiv(x, GRID), cz = Math.floorDiv(z, GRID), n = reach / GRID + 1;
        for (int i = -n; i <= n; i++) for (int k = -n; k <= n; k++) {
            Lift.Shaft s = shaft(f, cx + i, cz + k);
            if (s == null || Math.hypot(s.x() - x, s.z() - z) >= far) continue;
            far = Math.hypot(s.x() - x, s.z() - z);
            best = new int[]{s.x() + s.dx() * s.length(), s.z() + s.dz() * s.length()};
        }
        return best;
    }

    /** Входы, которые могут задеть этот чанк. */
    static java.util.List<Lift.Shaft> shafts(Field f, int x0, int z0) {
        java.util.List<Lift.Shaft> found = new java.util.ArrayList<>();
        for (int cx = Math.floorDiv(x0 - 48, GRID); cx <= Math.floorDiv(x0 + 64, GRID); cx++) for (int cz = Math.floorDiv(z0 - 48, GRID); cz <= Math.floorDiv(z0 + 64, GRID); cz++) {
            Lift.Shaft s = shaft(f, cx, cz);
            if (s != null && s.near(x0, z0)) found.add(s);
        }
        return found;
    }

    private static final int GRID = 128;
    private static final java.util.Map<Long, java.util.Optional<Lift.Shaft>> SHAFTS = new java.util.concurrent.ConcurrentHashMap<>();

    static void clear() {
        SHAFTS.clear();
    }

    /** Вход с подъёмником: в клетке сетки берём самое широкое место самого глубокого провала. */
    static Lift.Shaft shaft(Field f, int cx, int cz) {
        return SHAFTS.computeIfAbsent((long) cx << 32 | cz & 0xFFFFFFFFL, key -> java.util.Optional.ofNullable(find(f, cx, cz))).orElse(null);
    }

    private static Lift.Shaft find(Field f, int cx, int cz) {
        double best = 5;
        int bx = 0, bz = 0;
        for (int i = 4; i < GRID; i += 6) for (int k = 4; k < GRID; k += 6) {
            int x = cx * GRID + i, z = cz * GRID + k;
            double[] c = tube(f, x, z);
            if (c[1] < 5 || c[2] < 0.95) continue;
            double good = c[1] - Math.abs(c[0]);
            if (good <= best) continue;
            best = good;
            bx = x;
            bz = z;
        }
        if (best <= 5) return null;
        double[] c = tube(f, bx, bz);
        int floor = (int) Math.ceil(FLOOR - 0.5 + 7 * c[2] * Math.max(0, 1 - Math.abs(c[0]) / c[1])) + 1;
        // мостик идёт туда, где край провала ближе
        int[][] ways = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        int length = 99, dx = 1, dz = 0;
        for (int[] way : ways) for (int d = 4; d < Math.min(length, 40); d++) {
            double x = bx + way[0] * d, z = bz + way[1] * d, y = height(f, x, z);
            double[] q = tube(f, x, z);
            if (q[1] >= 3 && tunnel(y - 1, Math.abs(q[0]), q[1], q[2]) < 0.2) continue;
            length = d;
            dx = way[0];
            dz = way[1];
            break;
        }
        if (length > 40) return null;
        return new Lift.Shaft(bx, bz, floor, (int) Math.round(height(f, bx + dx * (length + 1), bz + dz * (length + 1))), dx, dz, length + 2);
    }

    /** Форма трубки: меньше нуля - пустота. Свод, ровный пол, русло посередине; под провалом воронка до поверхности и куча обломков. */
    static double tunnel(double y, double s, double w, double q) {
        if (w < 3 || y < 17) return 1;
        double k = s / w;
        if (y < FLOOR) return q > 0.35 ? 1 : (s - Math.max(1.4, (w - 5) * 0.75)) / 2;
        double up = (y - FLOOR) / (7.5 + 0.35 * w + 62 * q), wide = w * ((1 - q) * Math.sqrt(Math.max(0, 1 - up * up)) + q * (up > 1 ? 0 : 0.95 + 0.026 * (y - FLOOR)));
        return Math.max(Math.max(-1, Math.min(1, (s - wide) / 3)), Math.max(-1, (FLOOR - 0.5 + 7 * q * Math.max(0, 1 - k) - y) / 2));
    }
}
