package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.PocketSun;
import dev.holyalt.pocketsun.client.Sounds;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Толчки на экране: дрожь камеры, пыль из земли, песок с потолка и гул. */
@EventBusSubscriber(modid = "pocketsun", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class Tremor {
    private static MarsNetwork.Shake now;
    private static int age;
    private static float force, forceOld;

    public static void start(MarsNetwork.Shake shake) {
        now = shake;
        age = 0;
        Sounds.play(shake.power() == 0 ? "quake_far" : "quake", SoundSource.WEATHER, shake.power() == 0 ? 0.7f : 0.7f + 0.15f * shake.power());
    }

    /** Сила толчков в этот миг, от 0 до примерно 1. */
    static float force(float partial) {
        return Mth.lerp(partial, forceOld, force);
    }

    private static float want(Vec3 eye) {
        if (now == null || age >= now.ticks()) return 0;
        // толчки приходят волнами
        float in = Math.min(1, age / 14f), out = Math.min(1, (now.ticks() - age) / 50f), wave = 0.62f + 0.38f * Mth.sin(age * 0.13f) * Mth.sin(age * 0.047f + 1);
        float near = 1 / (1 + (float) Math.pow(Math.sqrt(eye.distanceToSqr(Vec3.atCenterOf(now.at()))) / 95, 2));
        return in * out * wave * (now.power() == 0 ? 0.14f : (0.25f + 0.25f * now.power()) * (0.45f + 0.55f * near));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        forceOld = force;
        if (mc.level == null || mc.player == null || mc.level.dimension() != Mars.LEVEL) {
            now = null;
            force = 0;
            return;
        }
        if (now == null || mc.isPaused()) return;
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        force = want(eye);
        if (++age > now.ticks() + 2) {
            now = null;
            force = 0;
            return;
        }
        dust(mc.level, eye);
    }

    private static void dust(ClientLevel level, Vec3 eye) {
        RandomSource random = level.random;
        for (int i = 0; i < 26 * force; i++) {
            double x = eye.x + random.nextGaussian() * 13, z = eye.z + random.nextGaussian() * 13;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(eye.y), Mth.floor(z));
            if (level.canSeeSky(BlockPos.containing(eye))) {
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ());
                BlockState ground = level.getBlockState(p.setY(y - 1));
                if (Math.abs(y - eye.y) > 14 || !ground.is(Mars.GROUND)) continue;
                if (i % 3 == 0) level.addParticle(Mars.DUST.get(), x, y + 0.1, z, random.nextGaussian() * 0.03, 0.03 + random.nextDouble() * 0.05, random.nextGaussian() * 0.03);
                else level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), x, y + 0.1, z, 0, 1.5 + random.nextDouble() * 2.5 * force, 0);
                continue;
            }
            // под сводом песок сыплется сверху
            for (int k = 0; k < 9; k++) {
                BlockState roof = level.getBlockState(p.move(0, 1, 0));
                if (roof.isAir()) continue;
                if (k > 0) level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, roof), x, p.getY() - 0.06, z, 0, 0, 0);
                break;
            }
        }
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        float k = force((float) event.getPartialTick()) * PocketSun.SHAKE.get().floatValue();
        if (k < 0.004f || Minecraft.getInstance().isPaused()) return;
        double t = net.minecraft.Util.getNanos() / 1.0e9;
        event.setYaw(event.getYaw() + k * (float) (1.5 * Math.sin(t * 31) + 0.9 * Math.sin(t * 53 + 1)));
        event.setPitch(event.getPitch() + k * (float) (1.7 * Math.sin(t * 37 + 2) + 0.9 * Math.sin(t * 61)));
        event.setRoll(event.getRoll() + k * (float) (2.2 * Math.sin(t * 9.1) + 0.8 * Math.sin(t * 43)));
    }
}
