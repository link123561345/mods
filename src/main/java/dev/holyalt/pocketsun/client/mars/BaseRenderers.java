package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.mars.Machine;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Seismograph;
import dev.holyalt.pocketsun.mars.Titan;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Подвижные части базы: сверло бура и перо сейсмографа. */
final class BaseRenderers {
    static final ModelResourceLocation BIT = ModelResourceLocation.standalone(Mars.id("block/drill_bit")), ROTOR = ModelResourceLocation.standalone(Mars.id("block/wind_rotor")),
            CUPS = ModelResourceLocation.standalone(Mars.id("block/station_cups")), VANE = ModelResourceLocation.standalone(Mars.id("block/station_vane")),
            MINER = ModelResourceLocation.standalone(Mars.id("block/miner_craft")), DRONE = ModelResourceLocation.standalone(Mars.id("block/cargo_drone")), NOSE = ModelResourceLocation.standalone(Mars.id("block/cargo_nose")), PROBE = ModelResourceLocation.standalone(Mars.id("block/probe_flying")), VOYAGER = ModelResourceLocation.standalone(Mars.id("block/voyager_flying")), TUBE = ModelResourceLocation.standalone(Mars.id("block/telescope_tube"));

    /** Рисует отдельную модель, повёрнутую вокруг оси блока. */
    static void spin(ModelResourceLocation model, float angle, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.translate(-0.5, 0, -0.5);
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(RenderType.cutout()), null, mc.getModelManager().getModel(model), 1, 1, 1, light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
    }

    static class Drill implements BlockEntityRenderer<Machine.Entity> {
        @Override
        public void render(Machine.Entity machine, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (machine.getLevel() == null) return;
            if (machine.kind == Machine.Kind.WIND) spin(ROTOR, machine.getBlockState().getValue(Machine.LIT) ? Breeze.angle(partial) + machine.getBlockPos().getX() * 37 : machine.getBlockPos().getX() * 37, pose, buffers, light);
            if (machine.kind == Machine.Kind.FORGE && machine.getBlockState().getValue(Machine.LIT)) beams(machine, partial, pose, buffers);
            if (machine.kind == Machine.Kind.LASER && machine.getBlockState().getValue(Machine.LIT)) laser(machine, partial, pose, buffers);
            if (machine.kind == Machine.Kind.SCOPE) {
                // труба медленно ведёт небо, когда телескоп готов наблюдать
                float sky = Math.floorMod(machine.getLevel().getGameTime(), 72000L) + partial;
                pose.pushPose();
                pose.translate(0.5, 0.95, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(machine.getBlockState().getValue(Machine.LIT) ? 25 * Mth.sin(sky * 0.01f) : 0));
                pose.mulPose(Axis.XP.rotationDegrees(machine.getBlockState().getValue(Machine.LIT) ? 42 + 8 * Mth.sin(sky * 0.007f) : 20));
                pose.translate(-0.5, -0.5, -0.5);
                spin(TUBE, 0, pose, buffers, light);
                pose.popPose();
            }
            if (machine.kind != Machine.Kind.DRILL) return;
            boolean on = machine.getBlockState().getValue(Machine.LIT);
            float t = Math.floorMod(machine.getLevel().getGameTime(), 72000L) + partial;
            pose.pushPose();
            // сверло то уходит в грунт, то поднимается стряхнуть породу
            pose.translate(0.5, on ? -0.10 + 0.10 * Mth.sin(t * 0.09f) + 0.012 * Mth.sin(t * 2.3f) : 0.06, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(on ? t * 34 % 360 : 20));
            pose.translate(-0.5, 0, -0.5);
            Minecraft mc = Minecraft.getInstance();
            mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(RenderType.cutout()), null, mc.getModelManager().getModel(BIT), 1, 1, 1, light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, RenderType.cutout());
            pose.popPose();
        }

        /** Луч бура: тонкая белая нить в красном ореоле уходит в облака. С каждой линзой толще. */
        private static void laser(Machine.Entity drill, float partial, PoseStack pose, MultiBufferSource buffers) {
            int n = dev.holyalt.pocketsun.mars.Jovian.lenses(drill.getLevel(), drill.getBlockPos());
            if (n == 0) return;
            float t = drill.getLevel().getGameTime() % 72000 + partial, beat = 0.80f + 0.20f * Mth.sin(t * 0.9f) * Mth.sin(t * 0.37f), low = -(drill.getBlockPos().getY() + 60);
            var out = buffers.getBuffer(RenderType.lightning());
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(t * 3 % 360));
            var m = pose.last().pose();
            for (int k = 0; k < 3; k++) {
                float a = (k == 0 ? 0.05f : k == 1 ? 0.13f : 0.26f) * (0.6f + 0.12f * n), top = -n;
                int r = 255, g = k == 0 ? 235 : k == 1 ? 90 : 40, b = k == 0 ? 225 : k == 1 ? 80 : 60, alpha = (int) ((k == 0 ? 230 : k == 1 ? 95 : 40) * beat);
                float[][] c = {{-a, -a}, {a, -a}, {a, a}, {-a, a}};
                for (int s = 0; s < 4; s++) {
                    float[] from = c[s], to = c[(s + 1) % 4];
                    out.addVertex(m, from[0], top, from[1]).setColor(r, g, b, alpha);
                    out.addVertex(m, to[0], top, to[1]).setColor(r, g, b, alpha);
                    out.addVertex(m, to[0] * 1.6f, low, to[1] * 1.6f).setColor(r, g, b, alpha / 3);
                    out.addVertex(m, from[0] * 1.6f, low, from[1] * 1.6f).setColor(r, g, b, alpha / 3);
                }
            }
            pose.popPose();
        }

        /** Где стоят зеркала вокруг каждой кузницы: пересчитываем раз в две секунды. */
        private static final java.util.Map<net.minecraft.core.BlockPos, java.util.List<net.minecraft.core.BlockPos>> MIRRORS = new java.util.HashMap<>();
        private static long scanned;

        /** Лучи от зеркал сходятся над тиглем. */
        private static void beams(Machine.Entity forge, float partial, PoseStack pose, MultiBufferSource buffers) {
            long now = forge.getLevel().getGameTime();
            net.minecraft.core.BlockPos at = forge.getBlockPos();
            if (Math.abs(now - scanned) > 40) {
                MIRRORS.clear();
                scanned = now;
            }
            var mirrors = MIRRORS.computeIfAbsent(at.immutable(), key -> {
                java.util.List<net.minecraft.core.BlockPos> found = new java.util.ArrayList<>();
                int r = Machine.MIRRORS;
                for (var p : net.minecraft.core.BlockPos.betweenClosed(key.offset(-r, -3, -r), key.offset(r, 5, r))) if (forge.getLevel().getBlockState(p).is(Mars.HELIOSTAT.get())) found.add(p.subtract(key).immutable());
                return found;
            });
            var out = buffers.getBuffer(RenderType.lightning());
            var m = pose.last().pose();
            float t = now % 72000 + partial, beat = 0.85f + 0.15f * Mth.sin(t * 0.4f), tx = 0.5f, ty = 1.12f, tz = 0.5f;
            for (var p : mirrors) {
                float x = p.getX() + 0.5f, y = p.getY() + 0.95f, z = p.getZ() + 0.5f;
                net.minecraft.world.phys.Vec3 way = new net.minecraft.world.phys.Vec3(tx - x, ty - y, tz - z), side = way.cross(new net.minecraft.world.phys.Vec3(0, 1, 0)).normalize(), up = side.cross(way).normalize();
                for (int k = 0; k < 2; k++) {
                    var s = k == 0 ? side : up;
                    float a = 0.20f, b = 0.05f;
                    out.addVertex(m, x + (float) s.x * a, y + (float) s.y * a, z + (float) s.z * a).setColor(255, 214, 130, (int) (34 * beat));
                    out.addVertex(m, x - (float) s.x * a, y - (float) s.y * a, z - (float) s.z * a).setColor(255, 214, 130, (int) (34 * beat));
                    out.addVertex(m, tx - (float) s.x * b, ty - (float) s.y * b, tz - (float) s.z * b).setColor(255, 240, 200, (int) (120 * beat));
                    out.addVertex(m, tx + (float) s.x * b, ty + (float) s.y * b, tz + (float) s.z * b).setColor(255, 240, 200, (int) (120 * beat));
                }
            }
        }

        @Override
        public boolean shouldRenderOffScreen(Machine.Entity machine) {
            return machine.kind == Machine.Kind.LASER;
        }

        /** Ротор ветряка выше самого блока. */
        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(Machine.Entity machine) {
            net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(machine.getBlockPos());
            return machine.kind == Machine.Kind.FORGE ? box.inflate(Machine.MIRRORS) : machine.kind == Machine.Kind.WIND ? box.expandTowards(0, 1.1, 0).inflate(0.3) : machine.kind == Machine.Kind.LASER ? box.expandTowards(0, -200, 0) : machine.kind == Machine.Kind.SCOPE ? box.inflate(1.2) : box;
        }
    }

    /** Метеостанция: чашки ловят ветер, флюгер показывает, куда он дует. */
    static class Station implements BlockEntityRenderer<dev.holyalt.pocketsun.mars.WeatherStation.Entity> {
        @Override
        public void render(dev.holyalt.pocketsun.mars.WeatherStation.Entity station, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (station.getLevel() == null) return;
            spin(CUPS, Breeze.angle(partial) * 1.7f, pose, buffers, light);
            float t = Math.floorMod(station.getLevel().getGameTime(), 72000L) + partial;
            spin(VANE, -Breeze.heading() - 90 + 5 * Mth.sin(t * 0.07f) + Breeze.force * 0.3f * Mth.sin(t * 0.9f), pose, buffers, light);
        }

        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(dev.holyalt.pocketsun.mars.WeatherStation.Entity station) {
            return new net.minecraft.world.phys.AABB(station.getBlockPos()).expandTowards(0, 0.8, 0).inflate(0.4);
        }
    }

    /** Грузовая ракета на площадке, на взлёте и на посадке. */
    static class Port implements BlockEntityRenderer<dev.holyalt.pocketsun.mars.Cargo.Entity> {
        @Override
        public void render(dev.holyalt.pocketsun.mars.Cargo.Entity dock, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            double h = dock.height(partial);
            if (dock.getLevel() == null || h < 0) return;
            float t = dock.getLevel().getGameTime() - dock.start + partial;
            boolean burn = dock.phase != 0;
            pose.pushPose();
            // перед отрывом ракету трясёт, в воздухе она медленно поворачивается
            pose.translate(burn && h < 0.05 ? 0.012 * Mth.sin(t * 2.9f) : 0, 0.3125 + h, burn && h < 0.05 ? 0.012 * Mth.cos(t * 3.7f) : 0);
            float turn = (float) Math.min(90, h * 3);
            if (h > 2) light = LightTexture.FULL_SKY;
            spin(DRONE, turn, pose, buffers, light);
            pose.translate(0, 2, 0);
            spin(NOSE, turn, pose, buffers, light);
            pose.popPose();
        }

        @Override
        public boolean shouldRenderOffScreen(dev.holyalt.pocketsun.mars.Cargo.Entity dock) {
            return dock.phase != 0;
        }

        @Override
        public int getViewDistance() {
            return 160;
        }

        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(dev.holyalt.pocketsun.mars.Cargo.Entity dock) {
            return new net.minecraft.world.phys.AABB(dock.getBlockPos()).expandTowards(0, dock.phase == 0 ? 3 : 70, 0).inflate(1);
        }
    }

    /** Зонд на площадке, на взлёте и на посадке. */
    /** Планеты над сердцем системы: Солнце посередине, восемь шаров на своих орбитах. */
    static class Orrery implements BlockEntityRenderer<dev.holyalt.pocketsun.mars.SystemCore.Entity> {
        private static final float[][] ORBITS = {{0.34f, 0.050f, 4.1f}, {0.44f, 0.075f, 3.0f}, {0.55f, 0.080f, 2.4f}, {0.66f, 0.062f, 1.9f}, {0.86f, 0.170f, 1.0f}, {1.08f, 0.145f, 0.75f}, {1.27f, 0.110f, 0.53f}, {1.44f, 0.108f, 0.42f}};
        private net.minecraft.world.level.block.state.BlockState[] balls;

        @Override
        public void render(dev.holyalt.pocketsun.mars.SystemCore.Entity core, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (balls == null) balls = new net.minecraft.world.level.block.state.BlockState[]{Mars.MERCURY_ROCK.get().defaultBlockState(), Mars.VENUS_ROCK.get().defaultBlockState(), net.minecraft.world.level.block.Blocks.WARPED_WART_BLOCK.defaultBlockState(), Mars.REGOLITH.get().defaultBlockState(),
                    net.minecraft.world.level.block.Blocks.STRIPPED_ACACIA_WOOD.defaultBlockState(), Mars.KRONIUM_BLOCK.get().defaultBlockState(), Mars.CAELIUM_BLOCK.get().defaultBlockState(), Mars.NEPTUNIUM_BLOCK.get().defaultBlockState()};
            float t = core.getLevel() == null ? 0 : core.getLevel().getGameTime() % 720000 + partial;
            pose.pushPose();
            pose.translate(0.5, 1.45 + 0.04 * Math.sin(t * 0.05), 0.5);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(9));
            ball(net.minecraft.world.level.block.Blocks.SHROOMLIGHT.defaultBlockState(), 0.24f, t * 1.2f, pose, buffers);
            for (int i = 0; i < ORBITS.length; i++) {
                double a = t * 0.012 * ORBITS[i][2] + i * 2.4;
                pose.pushPose();
                pose.translate(Math.cos(a) * ORBITS[i][0], 0, Math.sin(a) * ORBITS[i][0]);
                ball(balls[i], ORBITS[i][1], t * 2 + i * 40, pose, buffers);
                // кольца Сатурна
                if (i == 5) {
                    pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(24));
                    pose.scale(1, 0.05f, 1);
                    ball(Mars.RING_CERAMIC_BLOCK.get().defaultBlockState(), 0.27f, t, pose, buffers);
                }
                pose.popPose();
            }
            pose.popPose();
        }

        /** Шар из трёх повёрнутых кубов: в таком размере граней не видно. */
        private static void ball(net.minecraft.world.level.block.state.BlockState state, float size, float turn, PoseStack pose, MultiBufferSource buffers) {
            for (int k = 0; k < 3; k++) {
                pose.pushPose();
                pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(turn + k * 30));
                if (k > 0) pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(k * 45));
                pose.scale(size, size, size);
                pose.translate(-0.5, -0.5, -0.5);
                net.minecraft.client.Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
                pose.popPose();
            }
        }

        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(dev.holyalt.pocketsun.mars.SystemCore.Entity core) {
            return new net.minecraft.world.phys.AABB(core.getBlockPos()).inflate(1.5);
        }
    }

    static class Probe implements BlockEntityRenderer<dev.holyalt.pocketsun.mars.Observatory.Entity> {
        @Override
        public void render(dev.holyalt.pocketsun.mars.Observatory.Entity pad, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            double h = pad.height(partial);
            if (h < 0) return;
            pose.pushPose();
            pose.translate(0, 0.375 + h, 0);
            spin(pad.away ? VOYAGER : PROBE, (float) (h * (pad.away ? 3 : 9) % 360), pose, buffers, h > 2 ? LightTexture.FULL_SKY : light);
            pose.popPose();
        }

        @Override
        public boolean shouldRenderOffScreen(dev.holyalt.pocketsun.mars.Observatory.Entity pad) {
            return pad.back != 0;
        }

        @Override
        public int getViewDistance() {
            return 160;
        }

        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(dev.holyalt.pocketsun.mars.Observatory.Entity pad) {
            return new net.minecraft.world.phys.AABB(pad.getBlockPos()).expandTowards(0, pad.back == 0 ? 2 : 115, 0).inflate(1);
        }
    }

    /** Голограмма недостроенной машины: два нижних незаконченных яруса уменьшенными блоками на своих местах. */
    static class Blueprint implements BlockEntityRenderer<Titan.Entity> {
        @Override
        public void render(Titan.Entity titan, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (titan.formed || titan.getLevel() == null) return;
            net.minecraft.core.Direction facing = titan.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            net.minecraft.core.BlockPos core = titan.getBlockPos();
            float t = Math.floorMod(titan.getLevel().getGameTime(), 72000L) + partial;
            int first = 99;
            for (var entry : Titan.plan(titan.mirror).entrySet()) {
                int y = entry.getKey().getY();
                if (y > first + 1) break;
                net.minecraft.core.BlockPos at = Titan.at(core, facing, entry.getKey());
                BlockState there = titan.getLevel().getBlockState(at);
                if (there.is(entry.getValue())) continue;
                first = Math.min(first, y);
                float size = 0.40f + 0.05f * Mth.sin(t * 0.12f + at.getX() + at.getZ());
                pose.pushPose();
                pose.translate(at.getX() - core.getX() + 0.5, at.getY() - core.getY() + 0.5, at.getZ() - core.getZ() + 0.5);
                pose.scale(size, size, size);
                pose.translate(-0.5, -0.5, -0.5);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(entry.getValue().defaultBlockState(), pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }

        @Override
        public boolean shouldRenderOffScreen(Titan.Entity titan) {
            return !titan.formed;
        }

        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(Titan.Entity titan) {
            return new net.minecraft.world.phys.AABB(titan.getBlockPos()).inflate(8, 13, 8);
        }
    }

    static class Needle implements BlockEntityRenderer<Seismograph.Entity> {
        /** Какой толчок был бы виден на бумаге в этот миг. */
        private static float wave(float t, float force) {
            float quiet = 0.03f * Mth.sin(t * 0.21f) + 0.02f * Mth.sin(t * 0.53f);
            return Mth.clamp(quiet + force * (0.8f * Mth.sin(t * 1.9f) + 0.5f * Mth.sin(t * 3.1f + 1)), -1, 1);
        }

        private static void box(PoseStack pose, MultiBufferSource buffers, BlockState state, float x, float y, float z, float w, float h, float d, int light) {
            pose.pushPose();
            pose.translate(x, y, z);
            pose.scale(w, h, d);
            pose.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        @Override
        public void render(Seismograph.Entity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (entity.getLevel() == null) return;
            float t = Math.floorMod(entity.getLevel().getGameTime(), 72000L) + partial, force = Tremor.force(partial) * 1.6f;
            boolean alarm = entity.getBlockState().getValue(Seismograph.POWERED);
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(-entity.getBlockState().getValue(HorizontalDirectionalBlock.FACING).toYRot()));
            // барабан с бумагой
            pose.pushPose();
            pose.translate(0, 0.60, 0.10);
            pose.mulPose(Axis.XP.rotationDegrees(t * 1.5f % 360));
            box(pose, buffers, Blocks.SNOW_BLOCK.defaultBlockState(), 0, 0, 0, 0.62f, 0.26f, 0.26f, light);
            pose.mulPose(Axis.XP.rotationDegrees(45));
            box(pose, buffers, Blocks.SNOW_BLOCK.defaultBlockState(), 0, 0, 0, 0.615f, 0.26f, 0.26f, light);
            pose.popPose();
            // свежий след пера: точки уезжают назад по барабану
            BlockState ink = (force > 0.05f || alarm ? Blocks.RED_CONCRETE : Blocks.BLACK_CONCRETE).defaultBlockState();
            for (int k = 0; k < 14; k++) {
                float a = 0.35f + k * 0.11f;
                box(pose, buffers, ink, wave(t - k * 1.4f, force) * 0.26f, 0.60f + Mth.sin(a + 0.6f) * 0.188f, 0.10f - Mth.cos(a + 0.6f) * 0.188f * -1, 0.022f, 0.02f, 0.02f, light);
            }
            // перо качается от стойки спереди
            float swing = wave(t, force);
            pose.pushPose();
            pose.translate(0, 0.46, 0.42);
            pose.mulPose(Axis.ZP.rotationDegrees(0));
            pose.mulPose(Axis.YP.rotationDegrees(-swing * 45));
            box(pose, buffers, Blocks.COPPER_BLOCK.defaultBlockState(), 0, 0.17f, -0.09f, 0.03f, 0.03f, 0.22f, light);
            box(pose, buffers, Blocks.COPPER_BLOCK.defaultBlockState(), 0, 0.08f, 0.02f, 0.05f, 0.22f, 0.05f, light);
            pose.popPose();
            if (alarm) box(pose, buffers, Blocks.REDSTONE_BLOCK.defaultBlockState(), 0.36f, 0.55f + 0.02f * Mth.sin(t * 0.6f), 0.36f, 0.10f, 0.10f, 0.10f, (int) t / 5 % 2 == 0 ? LightTexture.FULL_BRIGHT : light);
            pose.popPose();
        }
    }
}
