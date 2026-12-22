# LinkerBoost

Client-only NeoForge mod scaffold for Minecraft 1.21.1 / Java 21.

The version is set in one place: `mod_version` in `gradle.properties`.

## Current scope

Diagnostics plus distance culling. The FPS gain depends on the scene: it only
appears where many mobs are farther than the cull distance.

- `[optimizations]`: `enableEntityCulling` (on), `entityCullDistance` (48),
  `enableNameTagCulling` (on), `nameTagDistance` (32).
- Always drawn: players, armor stands, bosses, large, named, glowing, burning,
  leashed and ridden mobs. Nothing is culled while a screen is open or a spyglass is used.
- `/linkerboost on|off|toggle` switches mob and name tag culling; `/linkerboost hud`
  shows FPS and the number of mobs skipped in the last frame.
- `/linkerboost compare` measures 30 s with culling and 30 s without, and prints
  average, min, max and 1% low FPS.
- `culledMobRenders` in `[LB-SUMMARY]` shows how much was skipped.
- Client-only; no gameplay changes, no GL calls, no mixins, no worker threads of its own.
- Frame time: mean, p95, p99, max and long-frame count (fixed-size histogram).
- GC: stop-the-world pauses and concurrent cycles counted separately; pauses are
  matched with long frames by time.
- Detects Sodium, Iris and similar mods for the log, without touching them.

## Toolchain

- JDK 21 (64-bit)
- Gradle 8.8 or newer (the current NeoForge MDK uses ModDevGradle 2.x)
- NeoForge `21.1.268`
- Minecraft `1.21.1`

## Build

From this directory:

```bash
gradle build
```

The JAR will be in `build/libs/`.

To create a local Gradle wrapper once:

```bash
gradle wrapper --gradle-version 8.14.3
```

Then on Windows:

```bat
gradlew.bat build
```

## Install

Copy `build/libs/linkerboost-<version>.jar` into the client's `mods` folder.
The mod is client-only; it does not need to be installed on a server.

## Config

After the first launch, NeoForge creates:

`config/linkerboost-client.toml`

`[diagnostics]`: `enableFrameTiming`, `enableGcDiagnostics`, `logSummariesAtInfo`,
`summaryIntervalSeconds`, `warmupSeconds`, `longFrameThresholdMillis`,
`warnFrameMillis`, `gcPauseWarningMillis`. The old `enableFrameDiagnostics` and
`gcWarningMillis` keys are no longer used.

`enableAllocationOptimizer` and `enableResourceOptimizer` are reserved and do nothing.

## Reading the log

Reports are written to `logs/debug.log` (to `latest.log` as well when there is a
problem or `logSummariesAtInfo = true`). Only gameplay with no screen open and the
window focused is measured.

- `[LB-ENV]` GC beans and how they are classified.
- `[LB-SUMMARY]` `gcPause=count/total`, `gcConcurrent=count/total`.
- `[LB-CAUSES]`, `[LB-FRAME]` attribution of long frames. `render` is the time between
  the render frame events, `tick` is client ticks, `other` is everything else
  (queued tasks, buffer swap, FPS limiter, etc.).

## Engineering policy

Before adding a mixin:
1. Identify the exact hot method in a JFR/Spark/RenderDoc or frame-time capture.
2. Inspect the mapped Minecraft/NeoForge source for the exact 1.21.1 signature.
3. Check whether Sodium/Iris already replace or redirect that path.
4. Add one narrowly scoped injection, guarded by its own config and conflict set.
5. Test visual equivalence, multiplayer behavior, and performance over repeated runs.
6. Remove it if the gain is within measurement noise.

Never call OpenGL from worker threads. Workers may only process immutable CPU-side
snapshots; any GPU resource creation/deletion or GL state interaction must be
scheduled on the render thread. Any future cache must be bounded and invalidated
on resource reload, level/dimension change, and disconnect as applicable.
