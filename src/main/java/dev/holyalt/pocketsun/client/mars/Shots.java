package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Cinema;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Оператор катсцен: ставит камеру, меняет угол объектива, держит резкость и чуть покачивает кадр, как в руках. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class Shots {
    private static boolean on;
    private static float fov, fovOld, hand, rumble, roll, rollOld;

    static float ease(float v) {
        v = Mth.clamp(v, 0, 1);
        return v * v * (3 - 2 * v);
    }

    /** Ещё мягче у краёв: для долгих проездов. */
    static float glide(float v) {
        v = Mth.clamp(v, 0, 1);
        return v * v * v * (v * (v * 6 - 15) + 10);
    }

    static float mix(float a, float b, float k) {
        return a + (b - a) * k;
    }

    static Vec3 around(Vec3 center, double angle, double radius, double height) {
        return center.add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
    }

    /** Выбирает из вариантов съёмки тот, где скалы меньше закрывают вид. path даёт пары: откуда, куда. */
    static double pick(double[] options, java.util.function.DoubleFunction<Vec3[]> path) {
        Minecraft mc = Minecraft.getInstance();
        double best = options[0];
        int most = -1;
        for (double option : options) {
            Vec3[] p = path.apply(option);
            int free = 0;
            for (int i = 0; i + 1 < p.length; i += 2) {
                Vec3 eye = above(p[i]), way = p[i + 1].subtract(eye).normalize(), side = new Vec3(-way.z, 0, way.x).normalize();
                for (int s = -2; s <= 2; s++) {
                    Vec3 from = eye.add(side.scale(s * 0.9)), to = p[i + 1].add(side.scale(s * 1.5));
                    // последние блоки у цели не считаем: там сама ракета
                    to = to.subtract(way.scale(5));
                    if (mc.level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == net.minecraft.world.phys.HitResult.Type.MISS) free += s == 0 ? 2 : 1;
                }
            }
            if (free > most) {
                most = free;
                best = option;
            }
        }
        return best;
    }

    /** Не под землёй. */
    private static Vec3 above(Vec3 eye) {
        int ground = Minecraft.getInstance().level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(eye.x), Mth.floor(eye.z));
        return new Vec3(eye.x, Math.max(eye.y, ground + 0.7), eye.z);
    }

    /** Ставит камеру; cut - склейка, без плавного перехода от прошлого места. */
    static void place(Marker camera, Vec3 eye, Vec3 look, boolean cut) {
        point(camera, above(eye), look, cut);
    }

    static void point(Marker camera, Vec3 eye, Vec3 look, boolean cut) {
        Vec3 d = look.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        camera.xo = camera.xOld = cut ? eye.x : camera.getX();
        camera.yo = camera.yOld = cut ? eye.y : camera.getY();
        camera.zo = camera.zOld = cut ? eye.z : camera.getZ();
        float old = camera.getYRot();
        yaw = cut ? yaw : old + Mth.wrapDegrees(yaw - old);
        camera.yRotO = cut ? yaw : old;
        camera.xRotO = cut ? pitch : camera.getXRot();
        camera.setPos(eye);
        camera.setYRot(yaw);
        camera.setXRot(pitch);
    }

    /** Объектив: угол обзора, на каком расстоянии резко и насколько размыто остальное. */
    static void lens(float angle, float focus, float blur, boolean cut) {
        fovOld = cut || !on ? angle : fov;
        fov = angle;
        on = true;
        Cinema.focus = focus;
        Cinema.blurring = blur;
    }

    /** Покачивание руки, дрожь от двигателя и наклон кадра. */
    static void body(float sway, float power, float tilt, boolean cut) {
        hand = sway;
        rumble = power;
        rollOld = cut ? tilt : roll;
        roll = tilt;
    }

    static void clear() {
        on = false;
        Cinema.focus = Cinema.blurring = hand = rumble = roll = rollOld = 0;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (on && Minecraft.getInstance().level == null) clear();
    }

    @SubscribeEvent
    public static void zoom(ViewportEvent.ComputeFov event) {
        if (on && event.usedConfiguredFov()) event.setFOV(Mth.lerp(event.getPartialTick(), fovOld, fov));
    }

    @SubscribeEvent
    public static void sway(ViewportEvent.ComputeCameraAngles event) {
        if (!on) return;
        double n = net.minecraft.Util.getNanos() / 1.0e9;
        // дальнобойный объектив усиливает дрожь, поэтому на узком угле её меньше
        float k = fov / 70, soft = hand * k, hard = rumble * k;
        event.setYaw(event.getYaw() + soft * (float) (Math.sin(n * 0.83) + 0.6 * Math.sin(n * 1.71 + 1)) + hard * (float) (Math.sin(n * 47) + 0.5 * Math.sin(n * 31 + 2)));
        event.setPitch(event.getPitch() + soft * (float) (Math.sin(n * 0.97 + 2) + 0.5 * Math.sin(n * 2.03)) + hard * (float) (Math.sin(n * 59) + 0.5 * Math.sin(n * 37)));
        event.setRoll(event.getRoll() + Mth.lerp((float) event.getPartialTick(), rollOld, roll) + soft * 0.4f * (float) Math.sin(n * 0.61) + hard * 0.5f * (float) Math.sin(n * 41));
    }

    /** Огонь, вода и блок у глаз игрока в кадр катсцены не попадают. */
    @SubscribeEvent
    public static void overlay(net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent event) {
        if (on) event.setCanceled(true);
    }

    static void bars(GuiGraphics g, int width, int height, float amount) {
        int h = (int) (height * 0.11f * amount);
        g.fill(0, 0, width, h, 0xFF000000);
        g.fill(0, height - h, width, height, 0xFF000000);
    }

    /** Название места или врага: буквы проявляются по одной, под ними растёт тонкая черта. */
    static void name(GuiGraphics g, Font font, int width, int y, String title, String under, float since, float left) {
        float fade = ease(left / 0.7f), gap = 2;
        if (since < 0 || fade < 0.03f) return;
        float total = -gap;
        for (int i = 0; i < title.length(); i++) total += font.width(title.substring(i, i + 1)) + gap;
        float scale = Math.min(2.4f, width * 0.7f / total), x = width / 2f - total * scale / 2;
        for (int i = 0; i < title.length(); i++) {
            String letter = title.substring(i, i + 1);
            float in = ease((since - i * 0.045f) / 0.6f);
            int alpha = (int) (255 * in * fade);
            if (alpha > 8) {
                g.pose().pushPose();
                g.pose().translate(x, y + (1 - in) * 6, 0);
                g.pose().scale(scale, scale, 1);
                g.drawString(font, letter, 0, 0, alpha << 24 | 0xFFE3BE, true);
                g.pose().popPose();
            }
            x += (font.width(letter) + gap) * scale;
        }
        int half = (int) (total * scale * 0.5f * ease((since - 0.3f) / 1.1f)), line = y + (int) (11 * scale);
        g.fill(width / 2 - half, line, width / 2 + half, line + 1, (int) (190 * fade) << 24 | 0xE0A060);
        int alpha = (int) (230 * fade * ease((since - 0.9f) / 0.6f));
        if (alpha > 8 && !under.isEmpty()) g.drawCenteredString(font, Component.literal(under), width / 2, line + 6, alpha << 24 | 0xE8C8A8);
    }
}
