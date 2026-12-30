package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Jetpack;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Реактивный ранец на экране: управление, модель на спине, пламя, звук и прибор с топливом. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class JetpackClient {
    /** Кто сейчас летит: 1 - подъём, 2 - зависание. */
    private static final Map<Integer, Integer> BURN = new HashMap<>();
    private static final Map<Integer, Roar> SOUNDS = new HashMap<>();
    private static int held, mode, sent;
    private static float show;
    private static net.minecraft.client.multiplayer.ClientLevel world;

    public static void accept(MarsNetwork.Jet jet) {
        if (jet.mode() == 0) BURN.remove(jet.id());
        else BURN.put(jet.id(), jet.mode());
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        // в новом мире номера игроков другие: старые записи и звуки больше не нужны
        if (mc.level != world) {
            BURN.clear();
            SOUNDS.clear();
            mode = held = 0;
            world = mc.level;
        }
        if (mc.level == null || mc.player == null) return;
        if (mc.level.getGameTime() % 100 == 0) SOUNDS.values().removeIf(AbstractTickableSoundInstance::isStopped);
        if (mc.isPaused()) return;
        fly(mc.player);
        for (AbstractClientPlayer player : mc.level.players()) {
            int now = burning(player);
            if (now == 0) continue;
            ItemStack worn = Jetpack.worn(player);
            if (worn.isEmpty()) continue;
            if (!player.isInvisible()) smoke(mc, player, Jetpack.fuel(worn), now);
            if (!SOUNDS.containsKey(player.getId()) || SOUNDS.get(player.getId()).isStopped()) {
                Roar roar = new Roar(player);
                SOUNDS.put(player.getId(), roar);
                mc.getSoundManager().play(roar);
            }
        }
    }

    private static int burning(AbstractClientPlayer player) {
        return player instanceof LocalPlayer ? mode : BURN.getOrDefault(player.getId(), 0);
    }

    /** Прыжок держат - ранец тянет вверх. Вместе с приседанием он только удерживает высоту. */
    private static void fly(LocalPlayer player) {
        ItemStack worn = Jetpack.worn(player);
        boolean able = !worn.isEmpty() && Jetpack.left(worn) > 0 && player.isAlive() && !player.isSpectator() && !player.isPassenger() && !player.getAbilities().flying && !player.isFallFlying() && !player.isSleeping();
        held = player.input.jumping ? held + 1 : 0;
        int next = !able || held == 0 || player.onGround() && held < 4 || held < 5 && mode == 0 && player.getDeltaMovement().y > -0.25 ? 0 : player.input.shiftKeyDown ? 2 : 1;
        if (next != mode || next > 0 && ++sent >= 10) {
            PacketDistributor.sendToServer(new MarsNetwork.Action(13 + next));
            sent = 0;
        }
        mode = next;
        if (mode == 0) return;
        Vec3 v = player.getDeltaMovement();
        double pull = player.getGravity() + Jetpack.push(worn), aim = mode == 1 ? Jetpack.rise(worn) : 0, y = v.y < aim ? Math.min(aim, v.y + pull) : mode == 2 ? Math.max(aim, v.y - 0.05) : v.y;
        // рывок туда, куда жмёт игрок
        float side = player.input.leftImpulse, ahead = player.input.forwardImpulse, turn = player.getYRot() * Mth.DEG_TO_RAD, sin = Mth.sin(turn), cos = Mth.cos(turn);
        double x = side * cos - ahead * sin, z = ahead * cos + side * sin;
        float push = Jetpack.side(worn);
        player.setDeltaMovement(v.x + x * push, y, v.z + z * push);
        player.resetFallDistance();
    }

    // ------------------------------------------------------------------ дым и звук

    /** Сопла в мире: ранец висит за плечами. */
    private static Vec3 nozzle(AbstractClientPlayer player, int side) {
        float turn = player.yBodyRot * Mth.DEG_TO_RAD, sin = Mth.sin(turn), cos = Mth.cos(turn);
        double x = side * 0.37, z = -0.30, low = player.isCrouching() ? 0.45 : 0.62;
        return player.position().add(x * cos - z * sin, low, x * sin + z * cos);
    }

    private static void smoke(Minecraft mc, AbstractClientPlayer player, Jetpack.Fuel fuel, int now) {
        RandomSource random = mc.level.random;
        boolean own = player == mc.player && mc.options.getCameraType().isFirstPerson();
        Vec3 v = player.getDeltaMovement();
        Vector3f tone = new Vector3f((fuel.tone >> 16 & 255) / 255f, (fuel.tone >> 8 & 255) / 255f, (fuel.tone & 255) / 255f);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 at = nozzle(player, side);
            // от первого лица частицы ниже, чтобы не закрывать обзор
            if (own) at = at.add(0, -0.7, 0);
            for (int i = 0; i < 2; i++) mc.level.addParticle(new DustParticleOptions(tone, 0.7f), at.x + random.nextGaussian() * 0.04, at.y - random.nextDouble() * 0.4, at.z + random.nextGaussian() * 0.04, v.x, -0.4, v.z);
            if (fuel == Jetpack.Fuel.COAL) mc.level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, at.x, at.y - 0.3, at.z, v.x * 0.5, -0.15, v.z * 0.5);
            else if (random.nextInt(now == 2 ? 4 : 2) == 0) mc.level.addParticle(fuel == Jetpack.Fuel.METHANE ? ParticleTypes.SOUL_FIRE_FLAME : fuel == Jetpack.Fuel.EMBER ? ParticleTypes.FLAME : ParticleTypes.END_ROD, at.x, at.y - 0.2, at.z, v.x * 0.6 + random.nextGaussian() * 0.02, -0.25, v.z * 0.6 + random.nextGaussian() * 0.02);
        }
        // у самой земли струя поднимает пыль
        int ground = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, player.getBlockX(), player.getBlockZ());
        double near = 1 - (player.getY() - ground) / 5;
        if (near > 0 && near <= 1.2) for (int i = 0; i < 5 * near; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            mc.level.addParticle(mc.level.dimension() == Mars.LEVEL ? Mars.DUST.get() : ParticleTypes.POOF, player.getX() + Math.cos(a) * 0.5, ground + 0.15, player.getZ() + Math.sin(a) * 0.5, Math.cos(a) * 0.16, 0.02, Math.sin(a) * 0.16);
        }
    }

    /** Гул горелок: плавно включается и глохнет вместе с тягой. */
    private static final class Roar extends AbstractTickableSoundInstance {
        private final AbstractClientPlayer player;

        Roar(AbstractClientPlayer player) {
            super(SoundEvent.createVariableRangeEvent(Mars.id("jet_loop")), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.player = player;
            looping = true;
            delay = 0;
            volume = 0.02f;
            tick();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            int now = player.isRemoved() ? 0 : burning(player);
            Jetpack.Fuel fuel = Jetpack.fuel(Jetpack.worn(player));
            volume += ((now == 0 ? 0 : now == 2 ? 0.34f : 0.6f) - volume) * (now == 0 ? 0.35f : 0.25f);
            pitch = Mth.lerp(0.2f, pitch, 0.82f + 0.09f * fuel.ordinal() + (now == 2 ? -0.08f : 0));
            x = player.getX();
            y = player.getY() + 1;
            z = player.getZ();
            if (now == 0 && volume < 0.02f) stop();
        }
    }

    // ------------------------------------------------------------------ прибор и подсказка

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
        ItemStack worn = Jetpack.worn(mc.player);
        show = MenuMotion.smooth("jet", worn.isEmpty() ? 0 : 1, 0.85f);
        if (worn.isEmpty() || show < 0.05f) return;
        GuiGraphics g = event.getGuiGraphics();
        Jetpack.Fuel fuel = Jetpack.fuel(worn);
        int left = Jetpack.left(worn), x = Math.min(g.guiWidth() - 52, g.guiWidth() / 2 + 122), y = g.guiHeight() - 25 + Math.round((1 - show) * 30);
        float k = MenuMotion.smooth("jetfuel", left / (float) Jetpack.tank(worn), 0.9f);
        boolean low = left < 200, blink = low && mc.level.getGameTime() / 6 % 2 == 0;
        int tone = 0xFF000000 | fuel.tone;
        Glass.panel(g, x, y, 48, 22, 6, mode > 0 ? 0.8f : 0.1f, 0xB00B121C, mode > 0 ? tone : 0xFF3E7896);
        g.renderItem(Jetpack.icon(worn), x + 2, y + 3);
        Glass.write(g, Glass.small(Component.literal(String.format("%d:%02d", left / 1200, left / 20 % 60))), x + 20, y + 4, left == 0 || blink ? Glass.RED : Glass.WHITE);
        Glass.bar(g, x + 20, y + 13, 24, 4, k, low ? 0xFFFF6048 : tone);
    }

    /** Нагрудник с ранцем показывает топливо и как его снять. */
    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.has(Mars.JET.get()) || !(stack.getItem() instanceof ArmorItem)) return;
        event.getToolTip().add(1, Component.translatable("pocketsun.jet.worn").withStyle(net.minecraft.ChatFormatting.AQUA));
        event.getToolTip().add(2, Jetpack.state(stack));
        event.getToolTip().add(3, Component.translatable("pocketsun.jet.off").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }

    // ------------------------------------------------------------------ модель

    static void attach(EntityRenderersEvent.AddLayers event) {
        ModelPart shape = event.getEntityModels().bakeLayer(new ModelLayerLocation(Mars.id("suit"), "pack4")).getChild("body");
        for (var skin : event.getSkins()) if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new Pack(renderer, shape));
    }

    private static final class Pack extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        private static final ResourceLocation[] TEXTURE = {Mars.id("textures/models/armor/jetpack.png"), Mars.id("textures/models/armor/jetpack_2.png"), Mars.id("textures/models/armor/jetpack_3.png"), Mars.id("textures/models/armor/jetpack_4.png")};
        private final ModelPart shape;

        Pack(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, ModelPart shape) {
            super(parent);
            this.shape = shape;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float walk, float power, float partial, float age, float yaw, float pitch) {
            ItemStack worn = Jetpack.worn(player);
            if (worn.isEmpty() || player.isInvisible()) return;
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            shape.setPos(0, 0, 0);
            shape.setRotation(0, 0, 0);
            shape.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE[Jetpack.grade(worn) - 1])), light, OverlayTexture.NO_OVERLAY);
            Jetpack.Fuel fuel = Jetpack.fuel(worn);
            float left = Jetpack.left(worn) / (float) Jetpack.tank(worn);
            VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
            int now = burning(player);
            for (int side = -1; side <= 1; side += 2) {
                // столбик топлива на кожухе
                if (left > 0) strip(glow, pose.last().pose(), side * 6.3f / 16, (9.2f - 7.4f * left) / 16, 9.2f / 16, 7.02f / 16, 0.035f, fuel.tone);
                if (now == 0) continue;
                float beat = 0.82f + 0.18f * Mth.sin(age * 2.7f + side) + 0.1f * Mth.sin(age * 5.1f), size = (now == 2 ? 0.45f : 0.75f + 0.12f * fuel.ordinal()) * beat;
                cone(glow, pose.last().pose(), side * 6.3f / 16, 13.6f / 16, 4.8f / 16, 0.115f, size, fuel.tone, 150);
                cone(glow, pose.last().pose(), side * 6.3f / 16, 13.6f / 16, 4.8f / 16, 0.06f, size * 0.6f, 0xFFFFFF, 220);
            }
            pose.popPose();
        }

        private static void strip(VertexConsumer out, Matrix4f m, float x, float top, float low, float z, float half, int tone) {
            int r = tone >> 16 & 255, g = tone >> 8 & 255, b = tone & 255;
            out.addVertex(m, x - half, top, z).setColor(r, g, b, 230);
            out.addVertex(m, x + half, top, z).setColor(r, g, b, 230);
            out.addVertex(m, x + half, low, z).setColor(r, g, b, 230);
            out.addVertex(m, x - half, low, z).setColor(r, g, b, 230);
        }

        /** Язык пламени: сужается и тает книзу. */
        private static void cone(VertexConsumer out, Matrix4f m, float x, float y, float z, float half, float length, int tone, int alpha) {
            int r = tone >> 16 & 255, g = tone >> 8 & 255, b = tone & 255, n = 8;
            for (int i = 0; i < n; i++) {
                float a = i * Mth.TWO_PI / n, c = (i + 1) * Mth.TWO_PI / n, mid = y + length * 0.35f;
                float ax = Mth.cos(a), az = Mth.sin(a), cx = Mth.cos(c), cz = Mth.sin(c);
                out.addVertex(m, x + ax * half * 0.75f, y, z + az * half * 0.75f).setColor(r, g, b, alpha);
                out.addVertex(m, x + cx * half * 0.75f, y, z + cz * half * 0.75f).setColor(r, g, b, alpha);
                out.addVertex(m, x + cx * half, mid, z + cz * half).setColor(r, g, b, alpha * 2 / 3);
                out.addVertex(m, x + ax * half, mid, z + az * half).setColor(r, g, b, alpha * 2 / 3);
                out.addVertex(m, x + ax * half, mid, z + az * half).setColor(r, g, b, alpha * 2 / 3);
                out.addVertex(m, x + cx * half, mid, z + cz * half).setColor(r, g, b, alpha * 2 / 3);
                out.addVertex(m, x, y + length, z).setColor(r, g, b, 0);
                out.addVertex(m, x, y + length, z).setColor(r, g, b, 0);
            }
        }
    }

    private JetpackClient() {
    }
}
