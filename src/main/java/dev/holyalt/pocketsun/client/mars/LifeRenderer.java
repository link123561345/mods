package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsLife;
import dev.holyalt.pocketsun.mars.MarsMobs;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Рисует всех существ Марса: общая модель, у каждого своя анимация и светящиеся глаза. */
class LifeRenderer<T extends Mob> extends MobRenderer<T, LifeRenderer.Model<T>> {
    /** Движение: части модели, существо, фаза шага, сила шага, время с дробной частью, поворот и наклон головы в радианах. */
    interface Motion<T extends Mob> {
        void play(Model<T> m, T mob, float walk, float power, float time, float yaw, float pitch);
    }

    private final ResourceLocation texture;
    private final String name;

    private LifeRenderer(EntityRendererProvider.Context context, String name, float shadow, Motion<T> motion) {
        super(context, new Model<>(context.bakeLayer(layer(name)), motion), shadow);
        this.name = name;
        texture = Mars.id("textures/entity/" + name + ".png");
        RenderType glow = RenderType.eyes(Mars.id("textures/entity/" + name + "_glow.png"));
        addLayer(new EyesLayer<>((RenderLayerParent<T, Model<T>>) this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Mars.id(name), "main");
    }

    @Override
    public ResourceLocation getTextureLocation(T mob) {
        return texture;
    }

    @Override
    protected void scale(T mob, PoseStack pose, float partial) {
        if (mob.isBaby()) pose.scale(0.5f, 0.5f, 0.5f);
        // червь поднимается из песка вместе с моделью
        if (mob instanceof MarsLife.Worm worm) pose.translate(0, 2.7f * (1 - Mth.lerp(partial, worm.riseOld, worm.rise)), 0);
    }

    @Override
    protected float getFlipDegrees(T mob) {
        return name.equals("sand_worm") ? 0 : name.equals("dust_crawler") || name.equals("rock_crab") ? 180 : 90;
    }

    static class Model<T extends Mob> extends HierarchicalModel<T> {
        private final ModelPart root;
        private final Motion<T> motion;
        private final Map<String, ModelPart> parts = new HashMap<>();

        Model(ModelPart root, Motion<T> motion) {
            this.root = root;
            this.motion = motion;
        }

        ModelPart get(String part) {
            return parts.computeIfAbsent(part, p -> getAnyDescendantWithName(p).orElseThrow());
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(T mob, float walk, float power, float time, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            motion.play(this, mob, walk, Math.min(1, power), time, yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD);
        }
    }

    private static float sin(float v) {
        return Mth.sin(v);
    }

    /** Ноги-лапки волной: каждая следующая пара отстаёт на треть шага. */
    private static void legs(Model<?> m, float walk, float power, float tuck) {
        for (int k = 0; k < 6; k++) {
            ModelPart leg = m.get("leg" + k);
            int side = k % 2 == 0 ? 1 : -1;
            float phase = walk * 1.1f + k / 2 * 2.1f + (side > 0 ? 0 : Mth.PI);
            leg.yRot += sin(phase) * 0.55f * power + side * (k / 2 - 1) * -0.28f;
            leg.zRot += side * (-Math.max(0, Mth.cos(phase)) * 0.5f * power - tuck);
        }
    }

    private static final Motion<MarsMobs.Crawler> CRAWLER = (m, mob, walk, power, time, yaw, pitch) -> {
        legs(m, walk, power, 0);
        float breath = sin(time * 0.09f), hit = sin(mob.getAttackAnim(time - mob.tickCount) * Mth.PI);
        m.get("body").y += breath * 0.3f - Math.abs(sin(walk * 1.1f)) * power * 0.8f;
        m.get("head").yRot += yaw * 0.6f;
        m.get("head").xRot += pitch * 0.5f;
        for (String side : new String[]{"l", "r"}) {
            int s = side.equals("l") ? 1 : -1;
            m.get("claw_" + side).yRot += s * (-0.22f + sin(time * 0.13f + s) * 0.09f + hit * 0.7f);
            m.get("claw_" + side).xRot += -hit * 0.5f;
        }
        m.get("tail").xRot += 0.18f + breath * 0.05f;
        m.get("tail2").xRot += 0.10f + breath * 0.07f - hit * 0.6f;
        m.get("sting").xRot += 0.25f + sin(time * 0.17f) * 0.10f - hit * 0.9f;
        m.get("tail").yRot += sin(time * 0.07f) * 0.12f + sin(walk * 0.55f) * 0.25f * power;
    };

    private static final Motion<MarsMobs.Sentinel> SENTINEL = (m, mob, walk, power, time, yaw, pitch) -> {
        // тяжёлый шаг: корпус качается, голова доворачивается рывками, как механизм
        float step = walk * 0.62f, hit = mob.getAttackAnim(time - mob.tickCount), swing = sin(hit * Mth.PI), wind = sin(Math.min(1, hit * 2.2f) * Mth.PI);
        ModelPart body = m.get("body");
        body.y += -Math.abs(sin(step)) * 1.1f * power;
        body.zRot += sin(step) * 0.07f * power;
        body.xRot += 0.10f * power + swing * 0.25f;
        body.yRot += sin(step) * 0.12f * power - swing * 0.35f;
        m.get("head").yRot += yaw - body.yRot;
        m.get("head").xRot += pitch - body.xRot + sin(time * 0.05f) * 0.03f;
        m.get("leg_l").xRot += Mth.cos(step) * 0.95f * power;
        m.get("leg_r").xRot -= Mth.cos(step) * 0.95f * power;
        boolean angry = mob.isAggressive();
        m.get("arm_l").xRot += -Mth.cos(step) * 0.7f * power - (angry ? 0.5f : 0) - swing * 0.6f;
        m.get("arm_r").xRot += Mth.cos(step) * 0.6f * power - (angry ? 0.95f : 0) - wind * 1.5f + swing * 0.9f;
        m.get("arm_l").zRot += -0.06f - sin(time * 0.06f) * 0.03f;
        m.get("arm_r").zRot += 0.06f + sin(time * 0.06f) * 0.03f + swing * 0.3f;
    };

    private static final Motion<MarsLife.Ray> RAY = (m, mob, walk, power, time, yaw, pitch) -> {
        float flap = time * 0.16f + mob.getId(), lift = (float) mob.getDeltaMovement().y;
        ModelPart body = m.get("body");
        body.y += -4 + sin(flap) * 1.2f;
        body.xRot += Mth.clamp(-lift * 3, -0.5f, 0.5f) + sin(flap + 0.8f) * 0.04f;
        body.zRot += sin(time * 0.05f + mob.getId()) * 0.10f;
        for (int s : new int[]{1, -1}) {
            m.get(s > 0 ? "wing_l" : "wing_r").zRot += s * sin(flap) * 0.42f;
            // кончик крыла запаздывает
            m.get(s > 0 ? "tip_l" : "tip_r").zRot += s * sin(flap - 0.9f) * 0.55f;
        }
        m.get("tail").yRot += sin(time * 0.11f) * 0.22f;
        m.get("tail2").yRot += sin(time * 0.11f - 1) * 0.35f;
        m.get("tail").xRot += sin(flap - 1.4f) * 0.12f;
    };

    private static final Motion<MarsLife.Hopper> HOPPER = (m, mob, walk, power, time, yaw, pitch) -> {
        float jump = mob.getJumpCompletion(time - mob.tickCount), arc = sin(jump * Mth.PI), stretch = sin(jump * Mth.TWO_PI);
        ModelPart body = m.get("body"), head = m.get("head");
        body.y -= arc * 1.6f;
        head.y -= arc * 2.2f;
        body.xRot += -stretch * 0.28f;
        head.yRot += yaw * 0.8f;
        head.xRot += pitch + arc * 0.15f;
        // уши отстают от прыжка, иногда вздрагивают
        float twitch = Math.max(0, sin(time * 0.08f + mob.getId()) - 0.93f) * 12 * sin(time * 1.7f);
        for (int s : new int[]{1, -1}) {
            m.get(s > 0 ? "ear_l" : "ear_r").xRot += -arc * 0.9f + sin(time * 0.06f + s) * 0.05f;
            m.get(s > 0 ? "ear_l" : "ear_r").zRot += s * (0.05f * sin(time * 0.05f)) + (s > 0 ? twitch * 0.25f : 0);
            m.get(s > 0 ? "hind_l" : "hind_r").xRot += arc * 1.1f;
            m.get(s > 0 ? "hind_l" : "hind_r").y -= arc;
            m.get(s > 0 ? "fore_l" : "fore_r").xRot += -arc * 1.0f;
        }
        m.get("tail").xRot += 0.55f + stretch * 0.5f + sin(time * 0.1f) * 0.06f;
        m.get("tail").yRot += sin(time * 0.07f + mob.getId()) * 0.25f;
        m.get("tuft").xRot += -0.3f - stretch * 0.4f;
    };

    private static final Motion<MarsLife.Crab> CRAB = (m, mob, walk, power, time, yaw, pitch) -> {
        float up = Mth.lerp(time - mob.tickCount, mob.riseOld, mob.rise), down = 1 - up, hit = sin(mob.getAttackAnim(time - mob.tickCount) * Mth.PI);
        legs(m, walk, power * up, 0);
        m.get("body").y += 4 * down - Math.abs(sin(walk * 1.1f)) * power * 0.7f - up * sin(time * 0.1f) * 0.2f;
        m.get("body").zRot += sin(walk * 0.55f) * 0.06f * power;
        // спящий краб прячет всё под панцирь
        for (int k = 0; k < 6; k++) {
            m.get("leg" + k).x *= 1 - 0.75f * down;
            m.get("leg" + k).y += 2 * down;
            m.get("leg" + k).xScale = m.get("leg" + k).yScale = m.get("leg" + k).zScale = 0.05f + 0.95f * up;
        }
        for (int s : new int[]{1, -1}) {
            ModelPart claw = m.get(s > 0 ? "claw_l" : "claw_r"), stalk = m.get(s > 0 ? "stalk_l" : "stalk_r");
            claw.xScale = claw.yScale = claw.zScale = 0.05f + 0.95f * up;
            claw.x *= 1 - 0.6f * down;
            claw.z += 5 * down;
            claw.yRot += s * (-0.35f + sin(time * 0.12f + s) * 0.10f + hit * 0.8f);
            claw.xRot += -hit * 0.7f - (mob.isAggressive() ? 0.35f + sin(time * 0.35f + s) * 0.12f : 0);
            stalk.y += 6 * down;
            stalk.z += 3 * down;
            stalk.zRot += s * 0.12f + sin(time * 0.09f + s * 2) * 0.10f;
        }
    };

    private static final Motion<MarsLife.Worm> WORM = (m, mob, walk, power, time, yaw, pitch) -> {
        float hit = sin(mob.getAttackAnim(time - mob.tickCount) * Mth.PI), up = mob.rise;
        m.get("base").yRot += time * 0.01f;
        m.get("mid").xRot += sin(time * 0.09f) * 0.12f + hit * 0.35f + 0.10f;
        m.get("mid").zRot += Mth.cos(time * 0.07f) * 0.12f;
        m.get("top").xRot += sin(time * 0.09f - 0.9f) * 0.18f + hit * 0.6f + 0.15f;
        m.get("top").zRot += Mth.cos(time * 0.07f - 0.9f) * 0.16f;
        float open = 0.30f + sin(time * 0.13f) * 0.12f + hit * 0.9f + (1 - up) * 0.6f;
        m.get("jaw0").xRot += open;
        m.get("jaw2").xRot -= open;
        m.get("jaw1").zRot += open;
        m.get("jaw3").zRot -= open;
    };

    private static final Motion<MarsLife.Wisp> WISP = (m, mob, walk, power, time, yaw, pitch) -> {
        float fast = mob.isCharging() ? 2.6f : 1;
        ModelPart core = m.get("core");
        core.y += sin(time * 0.12f) * 1.5f;
        core.yRot += yaw + sin(time * 0.05f) * 0.3f;
        core.zRot += sin(time * 0.08f) * 0.12f;
        for (int k = 0; k < 4; k++) {
            ModelPart shard = m.get("orbit" + k);
            shard.yRot += time * 0.11f * fast + k * Mth.HALF_PI + (k % 2) * Mth.PI;
            shard.xRot += sin(time * 0.06f + k) * 0.35f;
            shard.y += sin(time * 0.15f + k * 1.7f) * 2;
        }
    };

    private static final Map<String, Supplier<LayerDefinition>> SHAPES = Map.of("dust_crawler", MobShapes::dustCrawler, "sentinel", MobShapes::sentinel, "dust_ray", MobShapes::dustRay, "rust_hopper", MobShapes::rustHopper,
            "rock_crab", MobShapes::rockCrab, "sand_worm", MobShapes::sandWorm, "shard_wisp", MobShapes::shardWisp);

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        SHAPES.forEach((name, shape) -> event.registerLayerDefinition(layer(name), shape));
    }

    private static <T extends Mob> void add(EntityRenderersEvent.RegisterRenderers event, EntityType<? extends T> type, String name, float shadow, Motion<T> motion) {
        event.registerEntityRenderer(type, context -> new LifeRenderer<T>(context, name, shadow, motion));
    }

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        LifeRenderer.<MarsMobs.Crawler>add(event, Mars.CRAWLER.get(), "dust_crawler", 0.7f, CRAWLER);
        LifeRenderer.<MarsMobs.Sentinel>add(event, Mars.SENTINEL.get(), "sentinel", 0.5f, SENTINEL);
        LifeRenderer.<MarsLife.Ray>add(event, Mars.RAY.get(), "dust_ray", 0.6f, RAY);
        LifeRenderer.<MarsLife.Hopper>add(event, Mars.HOPPER.get(), "rust_hopper", 0.3f, HOPPER);
        LifeRenderer.<MarsLife.Crab>add(event, Mars.CRAB.get(), "rock_crab", 0.6f, CRAB);
        LifeRenderer.<MarsLife.Worm>add(event, Mars.WORM.get(), "sand_worm", 0, WORM);
        LifeRenderer.<MarsLife.Wisp>add(event, Mars.WISP.get(), "shard_wisp", 0.2f, WISP);
    }
}
