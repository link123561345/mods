package dev.holyalt.pocketsun;

/** Общая для сервера и клиента математика: этапы, радиус фронта и выбросы. */
public final class Timeline {
    public static final int DURATION = 3600;
    public static final int ERUPTION = 240;
    public static final int STAGES = 4;
    public static final int STAGE_TICKS = DURATION / STAGES;
    public static final int FLARE_GROW = 28;
    public static final int FLARE_LIFE = 50;
    private static final int SLOT = 20;

    private Timeline() {
    }

    public static int stage(float elapsed) {
        return Math.max(0, Math.min(STAGES - 1, (int) (elapsed / STAGE_TICKS)));
    }

    /** Плавный фронт: на каждом этапе мягкий разгон и торможение. */
    public static float front(float elapsed, int max) {
        int stage = stage(elapsed);
        float f = Math.max(0, Math.min(1, (elapsed - stage * STAGE_TICKS) / STAGE_TICKS));
        return max * (stage + f * f * (3 - 2 * f)) / STAGES;
    }

    /** Насколько звезда уже посинела: 0 - оранжевая, 1 - голубая. */
    public static float blue(float elapsed) {
        float b = Math.max(0, Math.min(1, (elapsed / DURATION - 0.6f) / 0.38f));
        return b * b * (3 - 2 * b);
    }

    /** Радиус плотного тела звезды: растёт с фронтом и толчком раздувается от каждой волны. */
    public static float starRadius(float elapsed) {
        float p = Math.max(0, Math.min(1, elapsed / DURATION));
        float since = elapsed % WAVE_PERIOD;
        float kick = since < 6 ? since / 6 : (float) Math.exp(-(since - 6) / 14);
        return 0.95f + 4.2f * front(elapsed, 1) * (0.55f + 0.45f * p) + (0.12f + 0.5f * p) * kick;
    }

    /** Извержение: звезда сжимается, затем взрывается наружу. */
    public static float eruptionRadius(float passed, float reach) {
        float time = passed / 20;
        if (time < 1.5f) return starRadius(DURATION - 1) * (1 - 0.78f * ease(time / 1.5f));
        float burst = 1 - (float) Math.exp(-(time - 1.5f) * 1.1f);
        return starRadius(DURATION - 1) * 0.22f + 15 * burst + reach * 1.6f * ease((time - 3.2f) / 8);
    }

    private static float ease(float v) {
        v = Math.max(0, Math.min(1, v));
        return v * v * (3 - 2 * v);
    }

    // Ударные волны: по три на этап, первая волна этапа самая сильная
    public static final int WAVE_PERIOD = STAGE_TICKS / 3;
    public static final float WAVE_SPEED = 1.6f;

    public static int waveStart(int elapsed) {
        return elapsed / WAVE_PERIOD * WAVE_PERIOD;
    }

    public static float waveRadius(float age) {
        return 1.5f + age * WAVE_SPEED;
    }

    public static float waveReach(int start) {
        return (40 + 25 * stage(start)) * (start % STAGE_TICKS == 0 ? 1.3f : 1.0f);
    }

    /** Сила толчка на расстоянии от эпицентра, в блоках за тик. */
    public static float wavePush(int start, float distance) {
        float fade = Math.max(0, 1 - distance / waveReach(start));
        float power = (1.0f + 0.35f * stage(start)) * (start % STAGE_TICKS == 0 ? 1.5f : 1.0f);
        return power * (0.25f + 0.75f * fade);
    }

    public static final class Flare {
        public int age;
        public float dx, dy, dz, length, arc;

        /** Смещение точки дуги от центра солнца, s от 0 до 1. */
        public float[] point(float s) {
            float lift = (float) Math.sin(Math.PI * s) * arc;
            return new float[]{dx * s * length, (dy * s + lift) * length, dz * s * length};
        }
    }

    public static java.util.List<Flare> flares(long seed, int elapsed, int max) {
        java.util.List<Flare> list = new java.util.ArrayList<>();
        for (int slot = Math.max(0, (elapsed - FLARE_LIFE) / SLOT); slot <= elapsed / SLOT; slot++) {
            int count = 1 + stage(slot * SLOT);
            for (int k = 0; k < count; k++) {
                int start = slot * SLOT + k * SLOT / count;
                int age = elapsed - start;
                if (age < 0 || age >= FLARE_LIFE) continue;
                java.util.Random random = new java.util.Random(seed * 31 + slot * 1009L + k * 7919L);
                random.nextInt();
                Flare flare = new Flare();
                double turn = random.nextDouble() * Math.PI * 2;
                double up = -0.12 + random.nextDouble() * 0.5;
                flare.age = age;
                flare.dx = (float) (Math.cos(turn) * Math.cos(up));
                flare.dy = (float) Math.sin(up);
                flare.dz = (float) (Math.sin(turn) * Math.cos(up));
                flare.length = 7 + front(start, max) * (0.9f + random.nextFloat() * 0.45f);
                flare.arc = 0.08f + random.nextFloat() * 0.35f;
                list.add(flare);
            }
        }
        return list;
    }
}
