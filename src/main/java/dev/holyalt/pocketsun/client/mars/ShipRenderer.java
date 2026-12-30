package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.client.SunRenderer;
import dev.holyalt.pocketsun.mars.Flight;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rocket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Летящая ракета: те же блоки, что и на стоянке, плюс факел двигателя. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
final class ShipRenderer extends EntityRenderer<Flight.Ship> {
    private record Piece(int x, int h, int z, BlockState state) {
    }

    /** Готовые списки блоков по этапам: стоящая и летящая ракета бывают разными, пересобирать их каждый кадр дорого. */
    private static final java.util.Map<Integer, List<Piece>> BUILT = new java.util.HashMap<>();

    ShipRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0;
    }

    /** Наружные блоки: внутренние никто не увидит. */
    static void draw(PoseStack pose, MultiBufferSource buffers, int stage, int light) {
        List<Piece> pieces = BUILT.computeIfAbsent(stage, key -> {
            List<Piece> made = new ArrayList<>();
            for (int h = 0; h < Rocket.HEIGHT; h++) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                BlockState state = Rocket.part(stage, x, h, z, false);
                if (state != null && !state.isAir() && !state.is(Mars.HULL_LIGHT.get()) && !(state.is(Mars.HULL.get()) && Math.hypot(x, z) < 2.4)) made.add(new Piece(x, h, z, state));
            }
            return made;
        });
        var renderer = Minecraft.getInstance().getBlockRenderer();
        for (Piece p : pieces) {
            pose.pushPose();
            pose.translate(p.x - 0.5, p.h, p.z - 0.5);
            renderer.renderSingleBlock(p.state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    @Override
    public void render(Flight.Ship ship, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
    }

    /** Рисуем сами: в пустых секциях высоко над землёй игра существ пропускает. */
    @SubscribeEvent
    public static void body(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || mc.level == null) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        for (Entity entity : mc.level.entitiesForRendering()) if (entity instanceof Flight.Ship ship) {
            Vec3 at = ship.getPosition(partial).subtract(event.getCamera().getPosition());
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            if (ship.getEntityData().get(Flight.Ship.BURN)) pose.mulPose(Axis.ZP.rotationDegrees((float) Math.sin((ship.tickCount + partial) * 0.09f) * 0.8f));
            draw(pose, buffers, ship.getEntityData().get(Flight.Ship.STAGE), LightTexture.FULL_BRIGHT);
            pose.popPose();
            buffers.endBatch();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Flight.Ship ship) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    /** Дым и пыль от двигателя; зовётся раз в тик. */
    static void smoke(Minecraft mc) {
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Flight.Ship ship) || !ship.getEntityData().get(Flight.Ship.BURN)) continue;
            RandomSource random = mc.level.random;
            double x = ship.getX(), y = ship.getY(), z = ship.getZ();
            int ground = mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
            for (int i = 0; i < 6; i++) {
                mc.level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, x + random.nextGaussian() * 0.6, y - 0.4, z + random.nextGaussian() * 0.6, random.nextGaussian() * 0.04, -0.5, random.nextGaussian() * 0.04);
                if (i < 2) mc.level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + random.nextGaussian(), y - 2, z + random.nextGaussian(), 0, -0.05, 0);
            }
            double near = Math.max(0, 1 - (y - ground) / 26);
            for (int i = 0; i < 40 * near; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = 2 + random.nextDouble() * 3, push = 0.3 + random.nextDouble() * 0.5;
                // на спутниках пыль серая
                mc.level.addAlwaysVisibleParticle(dev.holyalt.pocketsun.mars.Space.moon(mc.level) ? ParticleTypes.POOF : Mars.DUST.get(), true, x + Math.cos(a) * r, ground + 0.3, z + Math.sin(a) * r, Math.cos(a) * push, 0.03, Math.sin(a) * push);
            }
        }
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
    public static void fire(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || mc.level == null) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Entity entity : mc.level.entitiesForRendering()) if (entity instanceof Flight.Ship ship && ship.getEntityData().get(Flight.Ship.BURN)) {
            Vec3 at = ship.getPosition(partial).subtract(event.getCamera().getPosition());
            float t = (ship.tickCount + partial) / 20;
            SunRenderer.plume(event.getModelViewMatrix(), (float) at.x, (float) at.y, (float) at.z, 15 + 2 * (float) Math.sin(t * 31), 2.1f, t);
        }
    }

    @SubscribeEvent
    public static void hide(RenderPlayerEvent.Pre event) {
        if (event.getEntity().getVehicle() instanceof Flight.Ship) event.setCanceled(true);
    }
}
