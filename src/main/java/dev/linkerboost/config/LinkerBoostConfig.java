package dev.linkerboost.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client config. Reserved switches default to false.
 */
public final class LinkerBoostConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_FRAME_TIMING;
    public static final ModConfigSpec.BooleanValue ENABLE_GC_DIAGNOSTICS;
    public static final ModConfigSpec.BooleanValue LOG_SUMMARIES_AT_INFO;
    public static final ModConfigSpec.IntValue SUMMARY_INTERVAL_SECONDS;
    public static final ModConfigSpec.IntValue WARMUP_SECONDS;
    public static final ModConfigSpec.IntValue LONG_FRAME_MILLIS;
    public static final ModConfigSpec.IntValue WARN_FRAME_MILLIS;
    public static final ModConfigSpec.IntValue GC_PAUSE_WARNING_MILLIS;
    public static final ModConfigSpec.BooleanValue ENABLE_ALLOCATION_OPTIMIZER;
    public static final ModConfigSpec.BooleanValue ENABLE_ENTITY_CULLING;
    public static final ModConfigSpec.IntValue ENTITY_CULL_DISTANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_NAME_TAG_CULLING;
    public static final ModConfigSpec.IntValue NAME_TAG_DISTANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_RESOURCE_OPTIMIZER;

    public static final ModConfigSpec SPEC;

    static {
        BUILDER.push("diagnostics");
        ENABLE_FRAME_TIMING = BUILDER
                .comment("Measure frame times (mean, p95, p99, max, long frames). Measurement only.")
                .define("enableFrameTiming", true);
        ENABLE_GC_DIAGNOSTICS = BUILDER
                .comment("Track GC pauses and concurrent GC work, and match pauses with long frames.")
                .define("enableGcDiagnostics", true);
        LOG_SUMMARIES_AT_INFO = BUILDER
                .comment("false: ordinary summaries go to logs/debug.log only. true: also to latest.log.")
                .define("logSummariesAtInfo", false);
        SUMMARY_INTERVAL_SECONDS = BUILDER
                .comment("Seconds of actual gameplay covered by one report.")
                .defineInRange("summaryIntervalSeconds", 60, 10, 3600);
        WARMUP_SECONDS = BUILDER
                .comment("Ignored time after joining a world or changing dimension.")
                .defineInRange("warmupSeconds", 30, 0, 600);
        LONG_FRAME_MILLIS = BUILDER
                .comment("Frames longer than this are counted and analysed.")
                .defineInRange("longFrameThresholdMillis", 50, 1, 1000);
        WARN_FRAME_MILLIS = BUILDER
                .comment("A report is logged as a warning if its worst frame reaches this.")
                .defineInRange("warnFrameMillis", 150, 1, 60000);
        GC_PAUSE_WARNING_MILLIS = BUILDER
                .comment("A report is logged as a warning if a GC pause reaches this.")
                .defineInRange("gcPauseWarningMillis", 50, 1, 60000);
        BUILDER.pop();

        BUILDER.push("optimizations");
        ENABLE_ALLOCATION_OPTIMIZER = BUILDER
                .comment("Reserved switch. No allocation optimization is implemented in this build.")
                .define("enableAllocationOptimizer", false);
        ENABLE_ENTITY_CULLING = BUILDER
                .comment("Do not draw far-away mobs. They still exist and behave normally.")
                .define("enableEntityCulling", true);
        ENTITY_CULL_DISTANCE = BUILDER
                .comment("Mobs farther than this many blocks are not drawn. Lower = more FPS, more visible pop-in.")
                .defineInRange("entityCullDistance", 48, 24, 256);
        ENABLE_NAME_TAG_CULLING = BUILDER
                .comment("Do not draw far-away name tags of non-player entities.")
                .define("enableNameTagCulling", true);
        NAME_TAG_DISTANCE = BUILDER
                .comment("Name tags farther than this many blocks are not drawn.")
                .defineInRange("nameTagDistance", 32, 8, 64);
        ENABLE_RESOURCE_OPTIMIZER = BUILDER
                .comment("Reserved switch. No resource optimization is implemented in this build.")
                .define("enableResourceOptimizer", false);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private LinkerBoostConfig() {
    }
}
