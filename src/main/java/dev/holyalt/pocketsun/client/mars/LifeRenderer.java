package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.holyalt.pocketsun.mars.Awake;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsLife;
import dev.holyalt.pocketsun.mars.MarsMobs;
import dev.holyalt.pocketsun.mars.Martian;
import dev.holyalt.pocketsun.mars.TitanLife;
import dev.holyalt.pocketsun.mars.Wild;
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

    /** У каждой роли марсианина своя одежда. */
    private static final ResourceLocation[] DRESS = new ResourceLocation[Martian.ROLES.length];

    static {
        for (int i = 0; i < DRESS.length; i++) DRESS[i] = Mars.id("textures/entity/martian_" + i + ".png");
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Mars.id(name), "main");
    }

    @Override
    public ResourceLocation getTextureLocation(T mob) {
        return mob instanceof Martian martian ? DRESS[martian.role()] : texture;
    }

    @Override
    protected void scale(T mob, PoseStack pose, float partial) {
        if (mob.isBaby()) pose.scale(0.5f, 0.5f, 0.5f);
        if (name.equals("ice_tardigrade")) pose.scale(0.58f, 0.58f, 0.58f);
        if (name.equals("leviathan")) pose.scale(2.4f, 2.4f, 2.4f);
        if (name.equals("shellback")) pose.scale(1.25f, 1.25f, 1.25f);
        // рыбка на суше лежит на боку
        if (mob instanceof TitanLife.Glimfish fish && !fish.isInWater()) pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90));
        // марсианин поднимается из саркофага
        if (mob instanceof Martian martian) pose.translate(0, 2.05f * (1 - rising(martian, partial)), 0);
        // червь поднимается из песка вместе с моделью
        if (mob instanceof MarsLife.Worm worm) pose.translate(0, 2.7f * (1 - Mth.lerp(partial, worm.riseOld, worm.rise)) + 2.9f * dying(mob, mob.tickCount + partial), 0);
    }

    @Override
    protected float getFlipDegrees(T mob) {
        // эти умирают по-своему и на бок не падают
        return name.equals("sand_worm") || name.equals("sentinel") || name.equals("shard_wisp") || name.equals("dust_ray") || name.endsWith("tardigrade") || name.equals("silicon_worm") || name.equals("lumen_jelly") || name.equals("comb_jelly") || name.equals("tube_worm") || name.equals("leviathan") ? 0 : name.equals("dust_crawler") || name.equals("rock_crab") ? 180 : 90;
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
            // вздрагивает от удара
            if (mob.hurtTime > 0 && mob.deathTime == 0) {
                float left = Mth.clamp((mob.hurtTime - (time - mob.tickCount)) / 10f, 0, 1), jerk = left * left;
                root.xRot -= 0.16f * jerk;
                root.z += 2.2f * jerk;
                root.zRot += sin(left * 19) * 0.08f * jerk;
            }
        }
    }

    private static float rising(Martian martian, float partial) {
        float k = Mth.lerp(partial, martian.riseOld, martian.rise);
        return k * k * (3 - 2 * k);
    }

    /** Смерть: от 0 до 1 за двадцать тиков. */
    private static float dying(Mob mob, float time) {
        if (mob.deathTime == 0) return 0;
        float k = Mth.clamp((mob.deathTime + time - mob.tickCount) / 19f, 0, 1);
        return k * k * (3 - 2 * k);
    }

    /** Редкая привычка: раз в period тиков длится len тиков. Возвращает ход от 0 до 1, вне её 0. У каждого существа своё время. */
    private static float habit(Mob mob, float time, int period, int len, boolean calm) {
        if (!calm || mob.isAggressive() || mob.hurtTime > 0 || mob.deathTime > 0) return 0;
        float at = (time + mob.getId() * 137) % period;
        return at < len ? at / len : 0;
    }

    /** Плавно появиться, подержаться и уйти. */
    private static float hold(float k) {
        return Mth.clamp(Math.min(k, 1 - k) * 5, 0, 1);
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
        // угроза: хвост поднят и дрожит, клешни раскрыты
        if (mob.isAggressive()) {
            float shiver = sin(time * 1.3f) * 0.04f;
            m.get("tail").xRot += 0.28f + shiver;
            m.get("sting").xRot += 0.35f + shiver * 2;
            m.get("body").xRot -= 0.10f;
            for (int s : new int[]{1, -1}) {
                m.get(s > 0 ? "claw_l" : "claw_r").yRot -= s * 0.30f;
                m.get(s > 0 ? "claw_l" : "claw_r").xRot -= 0.28f + sin(time * 0.5f + s) * 0.10f;
            }
        }
        // роется в песке передними лапами
        float dig = habit(mob, time, 420, 70, power < 0.05f), on = hold(dig);
        m.get("body").xRot += 0.16f * on;
        m.get("head").xRot += 0.35f * on;
        m.get("claw_l").xRot += (0.35f + sin(time * 0.9f) * 0.45f) * on;
        m.get("claw_r").xRot += (0.35f - sin(time * 0.9f) * 0.45f) * on;
        curl(m, dying(mob, time));
        m.get("tail").xRot -= 0.9f * dying(mob, time);
        m.get("tail2").xRot -= 0.7f * dying(mob, time);
    };

    /** Лапы поджимаются к брюху. */
    private static void curl(Model<?> m, float k) {
        if (k > 0) for (int i = 0; i < 6; i++) {
            m.get("leg" + i).zRot += (i % 2 == 0 ? 1 : -1) * 1.25f * k;
            m.get("leg" + i).y += k;
        }
    }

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
        // оглядывает зал: голова идёт рывками и замирает
        float scan = habit(mob, time, 360, 110, power < 0.05f);
        if (scan > 0) {
            float s = scan * 5, step5 = Mth.floor(s) + Mth.clamp((s - Mth.floor(s)) * 4, 0, 1);
            m.get("head").yRot += sin(step5 * 1.257f) * 0.95f * hold(scan);
            body.yRot += sin(step5 * 1.257f) * 0.18f * hold(scan);
        }
        kneel(m, body, Mth.lerp(time - mob.tickCount, mob.riseOld, mob.rise), time);
        strike(m, body, mob.act(), mob.phase(time - mob.tickCount), time);
        // рассыпается: колени, потом руки и голова
        float dead = dying(mob, time);
        if (dead > 0) {
            float late = Mth.clamp(dead * 1.6f - 0.6f, 0, 1);
            body.y += 9 * dead;
            body.xRot += 0.35f * dead;
            m.get("leg_l").zRot -= 1.35f * dead;
            m.get("leg_r").zRot += 1.35f * dead;
            m.get("leg_l").y += 9 * dead;
            m.get("leg_r").y += 9 * dead;
            for (int s : new int[]{1, -1}) {
                ModelPart arm = m.get(s > 0 ? "arm_l" : "arm_r");
                arm.x += s * 4 * late;
                arm.y += 11 * late;
                arm.zRot += s * -1.4f * late;
            }
            m.get("head").y += 13 * late;
            m.get("head").z -= 7 * late;
            m.get("head").xRot += 1.5f * late;
            m.get("head").zRot += 0.7f * late;
        }
    };

    /** Приёмы стража: удар о землю, луч из груди и бросок. */
    private static void strike(Model<?> m, ModelPart body, int act, float k, float time) {
        if (act == MarsMobs.Sentinel.NONE) return;
        ModelPart l = m.get("arm_l"), r = m.get("arm_r"), head = m.get("head");
        float out = Shots.ease(Mth.clamp((1 - k) / 0.18f, 0, 1));
        if (act == MarsMobs.Sentinel.SLAM) {
            // обе руки за голову, корпус назад, потом всем весом вниз
            float up = Shots.ease(Mth.clamp(k / 0.42f, 0, 1)), down = Mth.clamp((k - 0.48f) / 0.10f, 0, 1);
            down *= down;
            float raise = (up * (1 - down)) * out, low = down * out;
            for (ModelPart arm : new ModelPart[]{l, r}) arm.xRot += -2.9f * raise - 0.75f * low;
            l.zRot += 0.35f * raise + 0.25f * low;
            r.zRot -= 0.35f * raise + 0.25f * low;
            body.xRot += -0.32f * raise + 0.62f * low;
            body.y += -1.2f * raise + 4.5f * low;
            head.xRot += 0.25f * raise - 0.35f * low;
            head.y += 3.5f * low;
            for (String leg : new String[]{"leg_l", "leg_r"}) m.get(leg).xRot += (leg.endsWith("l") ? -0.45f : 0.35f) * low;
        } else if (act == MarsMobs.Sentinel.BEAM) {
            // разводит руки, грудь вперёд; пока луч бьёт, его трясёт от отдачи
            float open = Shots.ease(Mth.clamp(k / 0.38f, 0, 1)) * out, fire = k > 0.42f ? out : 0, shake = fire * sin(time * 2.9f) * 0.03f;
            l.zRot -= 1.25f * open;
            r.zRot += 1.25f * open;
            l.xRot += 0.55f * open + shake;
            r.xRot += 0.55f * open - shake;
            body.xRot += -0.24f * open + 0.16f * fire + shake;
            body.y += 1.5f * fire;
            head.xRot += -0.30f * open + 0.20f * fire;
        } else {
            // пригибается и отводит плечо, потом летит им вперёд
            float wind = Shots.ease(Mth.clamp(k / 0.36f, 0, 1)), go = Shots.ease(Mth.clamp((k - 0.38f) / 0.10f, 0, 1)) * out;
            wind *= (1 - go) * out;
            body.xRot += 0.30f * wind + 0.70f * go;
            body.yRot += 0.45f * wind - 0.55f * go;
            body.y += 3.2f * wind + 1.5f * go;
            r.xRot += 0.9f * wind - 1.3f * go;
            l.xRot += -0.4f * wind + 0.8f * go;
            m.get("leg_l").xRot += -0.5f * wind + 0.7f * go;
            m.get("leg_r").xRot += 0.4f * wind - 0.8f * go;
            head.y += 2.4f * wind + 1.2f * go;
            head.xRot -= 0.25f * go;
        }
    }

    /** Спящий страж стоит на колене; up от 0 до 1 - подъём, в конце он расправляет плечи. */
    private static void kneel(Model<?> m, ModelPart body, float up, float time) {
        if (up >= 1) return;
        float wake = Mth.clamp(up / 0.22f, 0, 1), k = Mth.clamp((up - 0.24f) / 0.50f, 0, 1), roar = sin(Mth.clamp((up - 0.76f) / 0.24f, 0, 1) * Mth.PI);
        k = k * k * (3 - 2 * k);
        float down = 1 - k, strain = up > 0.2f && k < 1 ? sin(time * 2.3f) * 0.025f : 0;
        body.y += 7 * down;
        body.xRot += 0.42f * down + strain - 0.30f * roar;
        body.zRot += strain;
        m.get("leg_l").y += 5.5f * down;
        m.get("leg_l").xRot -= 1.45f * down;
        m.get("leg_l").z -= 1.5f * down;
        m.get("leg_r").y += 6 * down;
        m.get("leg_r").xRot += 1.35f * down;
        // голова поднимается первой
        m.get("head").xRot += 0.75f * down * (1 - wake) - 0.45f * roar;
        m.get("arm_r").xRot -= 0.85f * down;
        m.get("arm_l").xRot -= 0.35f * down;
        m.get("arm_l").zRot -= 1.15f * roar;
        m.get("arm_r").zRot += 1.15f * roar;
    }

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
        // бочка: крылья прижаты, полный оборот
        float turn = habit(mob, time, 520, 34, true), soft = turn * turn * (3 - 2 * turn);
        body.zRot += soft * Mth.TWO_PI;
        // планирует, расправив крылья
        float glide = hold(habit(mob, time + 260, 310, 90, true)), dead = dying(mob, time);
        for (int s : new int[]{1, -1}) {
            ModelPart wing = m.get(s > 0 ? "wing_l" : "wing_r"), tip = m.get(s > 0 ? "tip_l" : "tip_r");
            wing.zRot = Mth.lerp(glide, wing.zRot, -s * 0.12f) + s * 0.9f * dead;
            tip.zRot = Mth.lerp(glide, tip.zRot, -s * 0.18f) + s * 0.7f * dead;
        }
        body.yRot += 3.4f * dead;
        body.xRot += 0.5f * dead;
        body.y += 6 * dead;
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
        // садится столбиком и умывает уши
        float wash = habit(mob, time, 380, 90, power < 0.05f && jump == 0), on = hold(wash);
        if (on > 0) {
            float rub = sin(time * 0.7f);
            body.xRot -= 0.55f * on;
            body.y -= 0.8f * on;
            head.y -= 2.6f * on;
            head.z += 1.2f * on;
            head.zRot += rub * 0.14f * on;
            for (int s : new int[]{1, -1}) {
                m.get(s > 0 ? "fore_l" : "fore_r").y -= 3.6f * on;
                m.get(s > 0 ? "fore_l" : "fore_r").xRot -= (1.7f + s * rub * 0.4f) * on;
                m.get(s > 0 ? "ear_l" : "ear_r").xRot += (0.5f + s * rub * 0.25f) * on;
            }
        }
        float dead = dying(mob, time);
        m.get("ear_l").xRot += 0.9f * dead;
        m.get("ear_r").xRot += 0.9f * dead;
        m.get("tail").xRot -= 0.8f * dead;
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
        // машет большой клешнёй, приподнявшись на лапах
        float wave = habit(mob, time, 340, 64, up > 0.95f && power < 0.05f), on = hold(wave);
        m.get("claw_l").xRot -= (1.15f + sin(time * 0.45f) * 0.30f) * on;
        m.get("claw_l").y -= 2 * on;
        m.get("claw_l").yRot += sin(time * 0.45f) * 0.25f * on;
        m.get("body").y -= on;
        m.get("body").zRot -= 0.07f * on;
        // иногда моргает: глаз уходит вниз и возвращается
        float blink = sin(habit(mob, time, 97, 9, up > 0.95f) * Mth.PI);
        m.get("stalk_l").y += 1.6f * blink;
        m.get("stalk_r").y += 1.6f * blink;
        curl(m, dying(mob, time));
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
        // ревёт: вытягивается вверх, жвала дрожат
        float roar = habit(mob, time, 260, 56, up > 0.95f), on = hold(roar), shake = sin(time * 1.9f) * 0.10f * on;
        m.get("mid").xRot -= 0.22f * on;
        m.get("top").xRot -= 0.35f * on;
        m.get("top").yRot += shake;
        m.get("jaw0").xRot += 0.6f * on + shake;
        m.get("jaw2").xRot -= 0.6f * on - shake;
        m.get("jaw1").zRot += 0.6f * on + shake;
        m.get("jaw3").zRot -= 0.6f * on - shake;
        // умирая, скручивается и уходит в песок
        float dead = dying(mob, time);
        m.get("base").yRot += 4 * dead;
        m.get("mid").xRot += 0.5f * dead;
        m.get("top").xRot += 0.9f * dead;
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
        // осколки сходятся к ядру и разлетаются, как вдох и выдох; в атаке прижаты
        float breath = sin(habit(mob, time, 220, 50, true) * Mth.PI), dead = dying(mob, time), wide = mob.isCharging() ? 0.7f : 1 + 0.45f * breath;
        core.xScale = core.yScale = core.zScale = (1 + 0.12f * sin(time * 0.2f) * (mob.isCharging() ? 1.8f : 0.5f)) * Math.max(0.01f, 1 - dead);
        for (int k = 0; k < 4; k++) {
            ModelPart shard = m.get("orbit" + k);
            float out = wide + 2.4f * dead, size = Math.max(0.01f, 1 - dead * dead);
            shard.xScale = shard.zScale = out * size;
            shard.yScale = size;
            shard.y += 8 * dead * dead;
        }
    };

    private static final Motion<Wild.Tardigrade> TARDIGRADE = (m, mob, walk, power, time, yaw, pitch) -> {
        float curl = Mth.lerp(time - mob.tickCount, mob.curlOld, mob.curl), dead = dying(mob, time), out = 1 - curl;
        ModelPart body = m.get("body"), head = m.get("head"), rump = m.get("rump");
        // переваливается с боку на бок, тело дышит волной
        body.zRot += sin(walk * 0.7f) * 0.09f * power;
        body.y += sin(time * 0.06f) * 0.25f + 4.5f * curl + 3 * dead;
        body.xScale = body.zScale = 1 + 0.02f * sin(time * 0.06f);
        head.yRot += yaw * 0.5f * out;
        head.xRot += (pitch * 0.4f + sin(time * 0.09f) * 0.08f) * out + 0.7f * curl;
        head.zRot += sin(walk * 0.7f + 0.8f) * 0.08f * power;
        // в бочонке голова и хвост втянуты
        head.z += 8 * curl;
        head.y += 4.5f * curl + 3 * dead;
        rump.z -= 6 * curl;
        rump.y += 4.5f * curl + 3 * dead;
        // обнюхивает пол
        float sniff = hold(habit(mob, time, 300, 80, power < 0.05f && curl < 0.02f));
        head.xRot += (0.35f + sin(time * 0.8f) * 0.10f) * sniff;
        head.yRot += sin(time * 0.11f) * 0.5f * sniff;
        for (int k = 0; k < 8; k++) {
            ModelPart leg = m.get("leg" + k);
            int side = k % 2 == 0 ? 1 : -1;
            float phase = walk * 0.9f + k / 2 * 1.5f + (side > 0 ? 0 : Mth.PI);
            leg.xRot += sin(phase) * 0.55f * power;
            leg.y += -Math.max(0, Mth.cos(phase)) * 1.6f * power + 3 * curl;
            leg.zRot += side * (-0.12f + 0.9f * curl + 1.0f * dead);
            leg.x -= side * 4 * curl;
            leg.xScale = leg.yScale = leg.zScale = 1 - 0.75f * curl;
        }
    };

    private static final Motion<Wild.SiliconWorm> SILICON = (m, mob, walk, power, time, yaw, pitch) -> {
        float hit = sin(mob.getAttackAnim(time - mob.tickCount) * Mth.PI), dead = dying(mob, time);
        ModelPart head = m.get("seg0");
        // тело повторяет путь головы: волна бежит назад
        for (int k = 1; k < 7; k++) {
            ModelPart seg = m.get("seg" + k);
            float wave = time * 0.10f + walk * 0.9f - k * 0.85f;
            seg.yRot += sin(wave) * (0.10f + 0.20f * power) + 0.55f * dead;
            seg.xRot += Mth.cos(wave * 1.3f) * 0.03f;
        }
        head.yRot += yaw * 0.35f + sin(time * 0.10f + walk * 0.9f) * 0.12f;
        head.xRot += -0.35f * hit;
        // поднимает голову и слушает камень
        float listen = hold(habit(mob, time, 240, 70, power < 0.05f));
        head.xRot -= 0.45f * listen;
        head.yRot += sin(time * 0.16f) * 0.45f * listen;
        float jaw = 0.18f + 0.10f * sin(time * 0.2f) + 0.7f * hit + 0.25f * listen;
        m.get("jaw_l").yRot -= jaw;
        m.get("jaw_r").yRot += jaw;
        root(m).y += 2 * dead;
    };

    private static ModelPart root(Model<?> m) {
        return m.root();
    }

    private static final Motion<Martian> MARTIAN = (m, mob, walk, power, time, yaw, pitch) -> {
        int role = mob.role();
        float part = time - mob.tickCount, up = rising(mob, part), sit = Mth.lerp(part, mob.sitOld, mob.sit), work = Mth.lerp(part, mob.workOld, mob.work), beat = time + mob.getId() * 31;
        boolean kid = role >= Awake.FOLK, asleep = mob.isSleeping();
        // под закрытой крышкой его не видно
        m.root().visible = up > 0.004f;
        for (String prop : new String[]{"p0", "p1", "p2", "p2b", "p2c", "p3", "p3b", "p4"}) m.get(prop).visible = prop.charAt(1) - '0' == role;
        m.get("orb").visible = role == 4;
        ModelPart body = m.get("body"), head = m.get("head"), left = m.get("arm_l"), right = m.get("arm_r"), eyes = m.get("eyes");
        float swing = Mth.cos(walk * 0.62f) * power, breath = sin(beat * 0.07f);
        m.get("leg_r").xRot += swing * 0.85f;
        m.get("leg_l").xRot -= swing * 0.85f;
        body.y -= Math.abs(sin(walk * 0.62f)) * power * 0.8f - breath * 0.12f;
        body.zRot += swing * 0.035f;
        right.xRot -= swing * 0.6f;
        left.xRot += swing * 0.6f;
        right.zRot += 0.07f + breath * 0.025f;
        left.zRot -= 0.07f + breath * 0.025f;
        m.get("tabard").xRot -= 0.04f + Math.abs(swing) * 0.6f;
        m.get("cape").xRot += 0.07f + power * 0.5f + breath * 0.03f;
        head.yRot += yaw;
        head.xRot += pitch + breath * 0.015f;
        // уши живут своей жизнью, глаза моргают
        float twitch = Math.max(0, sin(beat * 0.31f) * sin(beat * 0.047f) - 0.55f);
        m.get("ear_l").yRot += 0.12f * breath + twitch;
        m.get("ear_r").yRot -= 0.12f * breath + twitch * 0.6f;
        boolean blink = beat % 83 < 3 || beat % 217 < 3;
        eyes.visible = !asleep && mob.deathTime == 0 && up > 0.72f;
        eyes.yScale = blink ? 0.12f : 1;
        if (kid) head.xScale = head.yScale = head.zScale = 1.42f;
        // посох держат прямо
        if (role == 0) {
            right.xRot = -0.42f + swing * 0.12f - 0.25f * Math.max(0, sin(walk * 0.62f)) * power;
            m.get("p0").xRot -= right.xRot;
            m.get("p0").zRot -= right.zRot;
        }
        if (role == 2) right.xRot -= 0.25f * (1 - work);
        if (role == 4) {
            left.xRot -= 0.9f * (1 - sit);
            m.get("orb").y += sin(beat * 0.11f) * 0.8f;
            m.get("orb").yRot += beat * 0.08f;
        }
        if (work > 0.02f) {
            float hit = sin(beat * 0.38f);
            if (kid) {
                // прыгает и машет обеими руками
                m.root().y -= Math.abs(sin(beat * 0.33f)) * 4 * work;
                left.xRot -= 2.5f * work;
                right.xRot -= 2.5f * work;
                left.zRot -= (0.3f + hit * 0.3f) * work;
                right.zRot += (0.3f + hit * 0.3f) * work;
            } else if (role == 0) {
                head.xRot += (0.18f + hit * 0.04f) * work;
                left.xRot -= (0.75f + sin(beat * 0.09f) * 0.15f) * work;
            } else if (role == 1) {
                body.xRot += 0.32f * work;
                head.xRot -= 0.12f * work;
                left.xRot -= (0.95f + hit * 0.22f) * work;
                right.xRot -= (0.95f - hit * 0.22f) * work;
            } else if (role == 2) {
                body.xRot += (0.10f + 0.05f * hit) * work;
                right.xRot -= (1.25f + hit * 0.65f) * work;
                left.xRot -= 0.7f * work;
            } else if (role == 3) {
                left.xRot -= 1.05f * work;
                right.xRot -= (1.05f + sin(beat * 0.27f) * 0.12f) * work;
                right.yRot -= (0.35f + Mth.cos(beat * 0.27f) * 0.18f) * work;
                left.yRot += 0.35f * work;
                head.xRot += 0.2f * work;
            } else {
                head.xRot -= 0.55f * work;
                left.xRot -= (1.35f + breath * 0.1f) * work;
                right.xRot -= (0.5f + breath * 0.1f) * work;
            }
        }
        if (sit > 0.02f) {
            m.root().y += 10 * sit;
            m.get("leg_r").xRot = Mth.lerp(sit, m.get("leg_r").xRot, -1.42f);
            m.get("leg_l").xRot = Mth.lerp(sit, m.get("leg_l").xRot, -1.42f);
            m.get("leg_r").yRot += 0.16f * sit;
            m.get("leg_l").yRot -= 0.16f * sit;
            m.get("tabard").xRot -= 1.25f * sit;
            m.get("cape").xRot += 0.25f * sit;
            left.xRot -= 0.55f * sit;
            if (role != 0) right.xRot -= 0.55f * sit;
            body.xRot += (0.06f + breath * 0.02f) * sit;
        }
        if (mob.wave > 0 && up >= 1) {
            float k = hold(1 - (mob.wave - part) / 46);
            ModelPart arm = role == 0 ? left : right;
            int s = role == 0 ? -1 : 1;
            arm.xRot = Mth.lerp(k, arm.xRot, -2.75f);
            arm.zRot = Mth.lerp(k, arm.zRot, s * (0.25f + sin(time * 0.75f) * 0.32f));
            head.zRot += 0.10f * s * k;
        }
        if (up < 1) {
            // спит, скрестив руки; просыпаясь, распрямляется
            float still = 1 - up;
            head.xRot += 0.6f * still;
            for (int s : new int[]{1, -1}) {
                ModelPart arm = s > 0 ? left : right;
                arm.xRot = Mth.lerp(still, arm.xRot, -1.0f);
                arm.yRot += s * 0.75f * still;
            }
            body.xRot += 0.12f * still;
        }
    };

    // ------------------------------------------------------------------ жители Титана

    /** Купол сжимается толчком, щупальца тянутся следом с запозданием. */
    private static final Motion<TitanLife.Jelly> JELLY = (m, mob, walk, power, time, yaw, pitch) -> {
        float beat = time * 0.157f + mob.getId(), push = Math.max(0, sin(beat)), squeeze = push * push, dead = dying(mob, time);
        ModelPart bell = m.get("bell");
        bell.xScale = bell.zScale = 1 - 0.20f * squeeze + 0.05f * sin(beat * 0.5f);
        bell.yScale = 1 + 0.20f * squeeze - 0.75f * dead;
        bell.y += -1.6f * squeeze + 9 * dead;
        m.get("core").yRot = time * 0.04f;
        for (int i = 0; i < 6; i++) {
            float a = i * Mth.TWO_PI / 6, late = beat - 0.7f, open = 0.22f + 0.30f * Math.max(0, sin(late)) - 0.12f * squeeze;
            ModelPart arm = m.get("arm" + i), tip = m.get("tip" + i);
            arm.xRot = -Mth.cos(a) * open + sin(time * 0.05f + i) * 0.06f;
            arm.zRot = sin(a) * open + sin(time * 0.043f + i * 2) * 0.06f;
            tip.xRot = Mth.cos(a) * open * 1.3f + sin(beat - 1.5f + i) * 0.16f;
            tip.zRot = -sin(a) * open * 1.3f + sin(beat - 1.2f + i * 1.7f) * 0.12f;
        }
    };

    /** Тяжёлая поступь: панцирь качается, голова кивает и щиплет мох. */
    private static final Motion<TitanLife.Shellback> SHELLBACK = (m, mob, walk, power, time, yaw, pitch) -> {
        float step = walk * 0.75f, breath = sin(time * 0.05f + mob.getId());
        float graze = hold(habit(mob, time, 260, 90, power < 0.1f));
        ModelPart body = m.get("body"), head = m.get("head");
        body.zRot = sin(step) * 0.06f * power;
        body.y += Math.abs(Mth.cos(step)) * -0.8f * power + breath * 0.18f;
        head.yRot = yaw * 0.6f;
        head.xRot = pitch * 0.5f + 0.10f * sin(step * 2) * power + graze * (0.62f + 0.10f * sin(time * 0.5f));
        String[] legs = {"leg_fl", "leg_br", "leg_fr", "leg_bl"};
        for (int i = 0; i < 4; i++) {
            float phase = step + (i > 1 ? Mth.PI : 0) + (i % 2 == 0 ? 0 : 0.4f);
            m.get(legs[i]).xRot = Mth.cos(phase) * 0.55f * power;
            m.get(legs[i]).y += Math.min(0, -sin(phase)) * 1.4f * power;
        }
        m.get("tail").yRot = sin(time * 0.06f) * 0.20f;
        // грибы на панцире чуть шевелятся
        for (int i = 0; i < 3; i++) m.get("cap" + i).zRot += sin(time * 0.05f + i * 2) * 0.05f + sin(step + i) * 0.08f * power;
    };

    /** Шесть быстрых ножек и усики. */
    private static final Motion<TitanLife.Skitter> SKITTER = (m, mob, walk, power, time, yaw, pitch) -> {
        float step = walk * 2.4f, stop = habit(mob, time, 90, 40, power < 0.05f);
        m.get("body").y += Math.abs(sin(step)) * -0.5f * power;
        m.get("body").xRot = -0.35f * hold(stop);
        for (int i = 0; i < 3; i++) for (int s : new int[]{1, -1}) {
            ModelPart leg = m.get((s > 0 ? "leg_l" : "leg_r") + i);
            float phase = step + i * 2.1f + (s > 0 ? 0 : Mth.PI);
            leg.yRot += Mth.cos(phase) * 0.55f * power;
            leg.zRot += s * Math.max(0, sin(phase)) * -0.45f * power;
        }
        for (int s : new int[]{1, -1}) {
            ModelPart ant = m.get(s > 0 ? "ant_l" : "ant_r");
            ant.xRot += sin(time * 0.35f + s) * 0.18f;
            ant.zRot += s * sin(time * 0.27f) * 0.12f;
        }
        m.get("light").xScale = m.get("light").yScale = m.get("light").zScale = 1 + 0.14f * sin(time * 0.12f + mob.getId());
    };

    /** Хищник: крадётся низко, перед ударом припадает к земле, гребни на спине встают дыбом. */
    private static final Motion<TitanLife.Stalker> STALKER = (m, mob, walk, power, time, yaw, pitch) -> {
        float step = walk * 0.85f, angry = mob.isAggressive() ? 1 : 0, strike = mob.attackAnim > 0 ? sin(mob.getAttackAnim(time - mob.tickCount) * Mth.PI) : 0;
        ModelPart body = m.get("body"), head = m.get("head");
        body.y += 1.2f * angry - strike * 2 + sin(time * 0.08f) * 0.15f;
        body.xRot = 0.05f * sin(step * 2) * power - 0.22f * strike;
        head.yRot = yaw * 0.8f;
        head.xRot = pitch * 0.8f - 0.10f * angry + 0.35f * strike;
        m.get("jaw").xRot = 0.10f + 0.06f * sin(time * 0.1f) + 0.35f * angry * (0.5f + 0.5f * sin(time * 0.3f)) + 0.5f * strike;
        String[] legs = {"leg_fl", "leg_br", "leg_fr", "leg_bl"}, feet = {"foot_fl", "foot_br", "foot_fr", "foot_bl"};
        for (int i = 0; i < 4; i++) {
            float phase = step + (i > 1 ? Mth.PI : 0);
            m.get(legs[i]).xRot += Mth.cos(phase) * 0.75f * power;
            m.get(feet[i]).xRot += Math.max(0, sin(phase)) * 0.7f * power;
        }
        for (int i = 0; i < 4; i++) m.get("spine" + i).xRot += -0.55f * angry + sin(time * 0.1f + i) * 0.05f;
        m.get("tail").yRot = sin(time * 0.09f) * 0.25f + sin(step) * 0.2f * power;
        m.get("tail2").yRot = sin(time * 0.09f - 0.9f) * 0.40f;
    };

    private static final Motion<TitanLife.Glimfish> GLIMFISH = (m, mob, walk, power, time, yaw, pitch) -> {
        float beat = time * (mob.isInWater() ? 0.55f : 1.3f) + mob.getId();
        m.get("body").yRot = sin(beat) * 0.12f;
        m.get("tail").yRot = sin(beat - 0.9f) * 0.55f;
        for (int s : new int[]{1, -1}) m.get(s > 0 ? "fin_l" : "fin_r").zRot += s * (0.25f + 0.25f * sin(beat * 0.6f));
        m.get("lure").xRot += sin(time * 0.13f) * 0.2f;
    };

    /** Кит плывёт волной: тело, хвост и лопасть запаздывают друг за другом. */
    private static final Motion<TitanLife.Leviathan> LEVIATHAN = (m, mob, walk, power, time, yaw, pitch) -> {
        float beat = time * 0.075f + mob.getId(), dead = dying(mob, time);
        ModelPart body = m.get("body");
        body.xRot = pitch * 0.6f + sin(beat) * 0.05f;
        body.zRot = sin(time * 0.02f) * 0.05f + dead * Mth.PI;
        m.get("jaw").xRot = 0.05f + 0.16f * hold(habit(mob, time, 500, 120, true));
        m.get("tail").xRot = sin(beat - 0.7f) * 0.16f;
        m.get("tail2").xRot = sin(beat - 1.5f) * 0.26f;
        m.get("fluke").xRot = sin(beat - 2.3f) * 0.40f;
        for (int s : new int[]{1, -1}) {
            m.get(s > 0 ? "fin_l" : "fin_r").zRot += s * (0.12f + 0.26f * sin(beat * 0.8f));
            m.get(s > 0 ? "rear_l" : "rear_r").zRot += s * 0.20f * sin(beat * 0.8f - 0.8f);
        }
    };

    /** Гребневик покачивается, щупальца тянутся следом. */
    private static final Motion<dev.holyalt.pocketsun.mars.IceDecor.Comb> COMB = (m, mob, walk, power, time, yaw, pitch) -> {
        float beat = time * 0.12f + mob.getId(), push = Math.max(0, sin(beat)), dead = dying(mob, time);
        ModelPart bell = m.get("bell");
        bell.xScale = bell.zScale = 1 - 0.10f * push;
        bell.yScale = 1 + 0.08f * push - 0.6f * dead;
        bell.zRot = sin(time * 0.03f + mob.getId()) * 0.18f;
        bell.xRot = Mth.cos(time * 0.026f + mob.getId()) * 0.18f;
        for (int s = 0; s < 2; s++) m.get("lash" + s).xRot = sin(beat - 1 + s * 1.7f) * 0.35f;
    };

    /** Веер распускается и мгновенно прячется в трубку. */
    private static final Motion<TitanLife.Tube> TUBE = (m, mob, walk, power, time, yaw, pitch) -> {
        float hide = Mth.lerp(time - mob.tickCount, mob.hideOld, mob.hide), k = hide * hide * (3 - 2 * hide), dead = dying(mob, time);
        ModelPart head = m.get("head");
        head.y += 13 * Math.max(k, dead);
        for (int i = 0; i < 6; i++) {
            ModelPart frond = m.get("frond" + i);
            frond.xRot = Mth.lerp(k, -0.75f + sin(time * 0.07f + i * 1.1f) * 0.14f, -0.05f);
        }
        m.get("tube").zRot = sin(time * 0.03f + mob.getId()) * 0.03f;
        m.get("tube").yScale = 1 - 0.6f * dead;
    };

    private static final Map<String, Supplier<LayerDefinition>> SHAPES = new java.util.HashMap<>(Map.of("martian", MobShapes::martian, "dust_crawler", MobShapes::dustCrawler, "sentinel", MobShapes::sentinel, "dust_ray", MobShapes::dustRay, "rust_hopper", MobShapes::rustHopper,
            "rock_crab", MobShapes::rockCrab, "sand_worm", MobShapes::sandWorm, "shard_wisp", MobShapes::shardWisp, "tardigrade", MobShapes::tardigrade, "silicon_worm", MobShapes::siliconWorm));

    static {
        SHAPES.put("ice_tardigrade", MobShapes::tardigrade);
        SHAPES.put("comb_jelly", MobShapes::combJelly);
        SHAPES.putAll(Map.of("lumen_jelly", MobShapes::lumenJelly, "shellback", MobShapes::shellback, "skitter", MobShapes::skitter, "cave_stalker", MobShapes::caveStalker, "glimfish", MobShapes::glimfish, "leviathan", MobShapes::leviathan, "tube_worm", MobShapes::tubeWorm));
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        SHAPES.forEach((name, shape) -> event.registerLayerDefinition(layer(name), shape));
    }

    private static <T extends Mob> void add(EntityRenderersEvent.RegisterRenderers event, EntityType<? extends T> type, String name, float shadow, Motion<T> motion) {
        event.registerEntityRenderer(type, context -> new LifeRenderer<T>(context, name, shadow, motion));
    }

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        LifeRenderer.<Martian>add(event, Mars.MARTIAN.get(), "martian", 0.45f, MARTIAN);
        LifeRenderer.<MarsMobs.Crawler>add(event, Mars.CRAWLER.get(), "dust_crawler", 0.7f, CRAWLER);
        LifeRenderer.<MarsMobs.Sentinel>add(event, Mars.SENTINEL.get(), "sentinel", 0.5f, SENTINEL);
        LifeRenderer.<MarsLife.Ray>add(event, Mars.RAY.get(), "dust_ray", 0.6f, RAY);
        LifeRenderer.<MarsLife.Hopper>add(event, Mars.HOPPER.get(), "rust_hopper", 0.3f, HOPPER);
        LifeRenderer.<MarsLife.Crab>add(event, Mars.CRAB.get(), "rock_crab", 0.6f, CRAB);
        LifeRenderer.<MarsLife.Worm>add(event, Mars.WORM.get(), "sand_worm", 0, WORM);
        LifeRenderer.<Wild.Tardigrade>add(event, Mars.TARDIGRADE.get(), "tardigrade", 0.8f, TARDIGRADE);
        LifeRenderer.<Wild.Tardigrade>add(event, Mars.ICE_TARDIGRADE.get(), "ice_tardigrade", 0.45f, TARDIGRADE);
        LifeRenderer.<dev.holyalt.pocketsun.mars.IceDecor.Comb>add(event, Mars.COMB_JELLY.get(), "comb_jelly", 0.2f, COMB);
        LifeRenderer.<TitanLife.Jelly>add(event, Mars.LUMEN_JELLY_MOB.get(), "lumen_jelly", 0.3f, JELLY);
        LifeRenderer.<TitanLife.Shellback>add(event, Mars.SHELLBACK.get(), "shellback", 1.0f, SHELLBACK);
        LifeRenderer.<TitanLife.Skitter>add(event, Mars.SKITTER.get(), "skitter", 0.3f, SKITTER);
        LifeRenderer.<TitanLife.Stalker>add(event, Mars.STALKER.get(), "cave_stalker", 0.8f, STALKER);
        LifeRenderer.<TitanLife.Glimfish>add(event, Mars.GLIMFISH.get(), "glimfish", 0.2f, GLIMFISH);
        LifeRenderer.<TitanLife.Leviathan>add(event, Mars.LEVIATHAN.get(), "leviathan", 1.6f, LEVIATHAN);
        LifeRenderer.<TitanLife.Tube>add(event, Mars.TUBE_WORM.get(), "tube_worm", 0.2f, TUBE);
        LifeRenderer.<Wild.SiliconWorm>add(event, Mars.SILICON_WORM.get(), "silicon_worm", 0.6f, SILICON);
        LifeRenderer.<MarsLife.Wisp>add(event, Mars.WISP.get(), "shard_wisp", 0.2f, WISP);
    }
}
