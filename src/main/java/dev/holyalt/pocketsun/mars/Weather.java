package dev.holyalt.pocketsun.mars;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Редкая погода, которая бывает на настоящем Марсе. Приходит раз в несколько игровых суток. */
public final class Weather {
    public static final List<String> NAMES = List.of("clear", "snow", "fog", "aurora", "meteors", "lightning", "storm", "rain");
    public static final int SNOW = 1, FOG = 2, AURORA = 3, METEORS = 4, LIGHTNING = 5, RAIN = 7;

    static void tick(ServerLevel level, MarsData data) {
        if (data.weather == LIGHTNING) {
            if (data.storm <= 0) end(level, data);
            else if (level.random.nextInt(130) == 0) strike(level);
            return;
        }
        if (data.storm > 0) {
            // обычную погоду буря сдувает, зато изредка сама копит заряд
            if (data.weather > 0) end(level, data);
            if (data.storm % 1200 == 600 && level.random.nextInt(5) == 0) start(level, data, LIGHTNING);
            return;
        }
        if (data.weather > 0) {
            if (--data.weatherLeft <= 0 || data.weather == AURORA && !level.isNight()) end(level, data);
            return;
        }
        if (--data.nextWeather > 0) return;
        long hour = level.getDayTime() % 24000;
        // туман ложится на рассвете, сияние и метеоры видны ночью, снег идёт в холодные часы
        int kind = hour > 22500 || hour < 500 ? FOG : hour > 13500 && hour < 20000 ? List.of(SNOW, AURORA, METEORS).get(level.random.nextInt(3)) : 0;
        // над ожившей планетой вместо углекислого снега и ледяного тумана идёт дождь
        if (data.terra >= Terra.RAIN && kind != AURORA && kind != METEORS) kind = RAIN;
        if (kind == 0) data.nextWeather = 200;
        else start(level, data, kind);
    }

    private static void start(ServerLevel level, MarsData data, int kind) {
        data.weather = kind;
        data.weatherLeft = 2600 + level.random.nextInt(2600);
        MarsEvents.say(level, "pocketsun.weather." + NAMES.get(kind));
    }

    private static void end(ServerLevel level, MarsData data) {
        data.weather = 0;
        data.nextWeather = Rules.gap(data.terra >= Terra.RAIN ? 7000 + level.random.nextInt(9000) : 30000 + level.random.nextInt(42000));
    }

    /** Разряд в пыльной буре: сухая молния без пожара и урона. */
    private static void strike(ServerLevel level) {
        ServerPlayer player = level.getRandomPlayer();
        if (player == null) return;
        double angle = level.random.nextDouble() * Math.PI * 2, far = 26 + level.random.nextInt(50);
        BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(player.getX() + Math.cos(angle) * far, 0, player.getZ() + Math.sin(angle) * far));
        // заземляющий стержень притягивает разряд и отдаёт ток аккумулятору
        BlockPos rod = Static.rod(level, player.blockPosition(), 70);
        if (rod != null && level.random.nextInt(3) > 0) {
            at = rod.above();
            Static.feed(level, rod);
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(Vec3.atBottomCenterOf(at));
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }

    public static boolean set(MinecraftServer server, String name) {
        int kind = NAMES.indexOf(name);
        ServerLevel level = server.getLevel(Mars.LEVEL);
        if (kind < 0 || level == null) return false;
        MarsData data = MarsData.get(server);
        data.setDirty();
        if (kind == 0) data.storm = Math.min(data.storm, 1);
        if (kind == 0) end(level, data);
        else if (kind == 6) data.storm = 3000;
        else {
            data.storm = kind == LIGHTNING ? 3000 : 0;
            if (data.nextStorm < 4000) data.nextStorm = 9000;
            start(level, data, kind);
        }
        return true;
    }
}
