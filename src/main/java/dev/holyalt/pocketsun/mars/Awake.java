package dev.holyalt.pocketsun.mars;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Пробуждение марсиан. В ледяном склепе пятеро ждут тысячу лет и просят не будить их, а просто оставить фонарь.
 * Когда воздухом Марса снова можно дышать и у саркофагов горит фонарь, они просыпаются, уходят к реке и строят посёлок.
 */
@EventBusSubscriber(modid = "pocketsun")
public final class Awake {
    public static final int FOLK = 5, KIDS = 2, SCENE = 216;
    /** Ступени: спят, слышен стук, просыпаются, живут у реки. */
    static final int ASLEEP = 0, KNOCK = 1, WAKING = 2, SETTLED = 3;
    static final SoundEvent VOICE = SoundEvent.createVariableRangeEvent(Mars.id("martian_voice"));
    private static final SoundEvent CHOIR = SoundEvent.createVariableRangeEvent(Mars.id("ice_wake"));
    private static final int GAP = 1800, PARTS = 8;

    // ------------------------------------------------------------------ общий ход

    static void tick(ServerLevel level, MarsData data) {
        if (data.wake < WAKING) {
            if (data.terra < Terra.AIR) return;
            if (data.wake == ASLEEP && ++data.wakeTime > 700) {
                data.wake = KNOCK;
                for (ServerPlayer player : level.players()) player.sendSystemMessage(Component.translatable("pocketsun.wake.knock").withStyle(ChatFormatting.AQUA));
            }
            if (data.lantern != null && level.getGameTime() % 20 == 0 && level.isLoaded(data.lantern)) {
                if (!lamp(level.getBlockState(data.lantern))) data.lantern = null;
                else if (!witnesses(level, data.lantern, 22).isEmpty()) start(level, data);
            }
        } else if (data.wake == WAKING) scene(level, data, data.wakeTime++);
        else village(level, data);
    }

    private static List<ServerPlayer> witnesses(ServerLevel level, BlockPos at, double far) {
        return level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && p.blockPosition().closerThan(at, far)).toList();
    }

    private static boolean lamp(BlockState state) {
        return state.getBlock() instanceof LanternBlock;
    }

    /** У игрока с печатью друга старые стражи узнают своего. */
    static boolean friend(Player player) {
        return player.getInventory().hasAnyMatching(stack -> stack.is(Mars.FRIEND.get()));
    }

    static void wet(ServerPlayer player) {
        var holder = player.server.getAdvancements().get(Mars.id("mars/wet_feet"));
        if (holder == null || player.getAdvancements().getOrStartProgress(holder).isDone()) return;
        MarsEvents.award(player, "wet_feet");
        player.sendSystemMessage(Component.translatable("pocketsun.wake.wet").withStyle(ChatFormatting.AQUA));
    }

    // ------------------------------------------------------------------ фонарь

    private static List<BlockPos> beds(ServerLevel level, BlockPos near) {
        List<BlockPos> beds = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(near.offset(-14, -5, -14), near.offset(14, 5, 14))) if (level.isLoaded(pos) && level.getBlockState(pos).is(Mars.SARCOPHAGUS.get())) beds.add(pos.immutable());
        beds.sort(Comparator.comparingDouble(p -> p.distSqr(near)));
        if (beds.size() > FOLK) beds = new ArrayList<>(beds.subList(0, FOLK));
        beds.sort(Comparator.comparingInt((BlockPos p) -> p.getX()).thenComparingInt(BlockPos::getZ));
        return beds;
    }

    private static Structure crypt(ServerLevel level) {
        return level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(Mars.id("frost_crypt"));
    }

    static BlockPos findCrypt(ServerLevel level, BlockPos from) {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var holder = registry.getHolder(ResourceKey.create(Registries.STRUCTURE, Mars.id("frost_crypt")));
        if (holder.isEmpty()) return null;
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder.get()), from, 60, false);
        return found == null ? null : found.getFirst();
    }

    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Mars.LEVEL || !lamp(event.getPlacedBlock()) || !(event.getEntity() instanceof ServerPlayer player)) return;
        MarsData data = MarsData.get(level.getServer());
        if (data.wake >= WAKING) return;
        BlockPos pos = event.getPos().immutable();
        Structure crypt = crypt(level);
        if (crypt == null || !level.structureManager().getStructureWithPieceAt(pos, crypt).isValid() || beds(level, pos).stream().noneMatch(p -> p.closerThan(pos, 9))) return;
        data.lantern = pos;
        data.setDirty();
        if (data.terra < Terra.AIR) player.sendSystemMessage(Component.translatable("pocketsun.wake.early", Math.round(data.terra), Terra.AIR).withStyle(ChatFormatting.AQUA));
    }

    // ------------------------------------------------------------------ пробуждение

    private static final List<Martian> risen = new ArrayList<>();

    static void clear() {
        risen.clear();
        plan = null;
        site = null;
    }

    /** Для проверки и для тех, у кого склеп разрушен: разбудить рядом с собой. */
    public static boolean force(ServerPlayer player) {
        MarsData data = MarsData.get(player.server);
        if (player.level().dimension() != Mars.LEVEL || data.wake >= WAKING) return false;
        data.lantern = player.blockPosition();
        start(player.serverLevel(), data);
        return true;
    }

    private static void start(ServerLevel level, MarsData data) {
        data.wake = WAKING;
        data.wakeTime = 0;
    }

    private static void scene(ServerLevel level, MarsData data, int t) {
        BlockPos lantern = data.lantern;
        List<BlockPos> beds = t == 0 ? beds(level, lantern) : List.of();
        if (t == 0) {
            risen.clear();
            for (int k = 0; k < FOLK; k++) {
                BlockPos bed = beds.isEmpty() ? null : beds.get(k % beds.size());
                Martian martian = Mars.MARTIAN.get().create(level);
                martian.become(new int[]{4, 1, 0, 2, 3}[k]);
                float turn = 180;
                Vec3 at;
                if (bed != null) {
                    turn = level.getBlockState(bed).getValue(HorizontalDirectionalBlock.FACING).toYRot();
                    at = bed.getBottomCenter().add(k >= beds.size() ? 0.5 : 0, 0.2, k >= beds.size() ? -1 : 0);
                } else at = lantern.getBottomCenter().add(k * 1.6 - 3.2, 0, 3);
                martian.moveTo(at.x, at.y, at.z, turn, 0);
                martian.yBodyRot = martian.yHeadRot = turn;
                martian.freeze();
                martian.setInvulnerable(true);
                level.addFreshEntity(martian);
                risen.add(martian);
            }
            // стражи и прочие обитатели склепа расступаются
            for (Monster mob : level.getEntitiesOfClass(Monster.class, new AABB(lantern).inflate(26, 10, 26))) {
                if (mob instanceof MarsMobs.Sentinel sentinel && sentinel.crowned()) continue;
                level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 1, mob.getZ(), 16, 0.3, 0.6, 0.3, 0.02);
                mob.discard();
            }
            BlockPos middle = risen.get(2).blockPosition();
            level.playSound(null, middle, CHOIR, SoundSource.RECORDS, 2, 1);
            for (ServerPlayer player : witnesses(level, lantern, 40)) {
                MarsNetwork.guard(player, SCENE + 60);
                PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(10, middle, Math.round(risen.get(2).yBodyRot), "pocketsun.wake.title"));
            }
        }
        if (risen.isEmpty()) {
            // мир перезапустили посреди сцены: продолжаем с посёлка
            for (Martian left : level.getEntitiesOfClass(Martian.class, new AABB(lantern).inflate(24))) left.discard();
            if (t > 40) found(level, data);
            return;
        }
        for (int k = 0; k < FOLK; k++) if (t == 56 + new int[]{24, 12, 0, 18, 30}[k]) {
            Martian martian = risen.get(k);
            BlockPos bed = martian.blockPosition();
            if (level.getBlockState(bed).is(Mars.SARCOPHAGUS.get())) level.setBlockAndUpdate(bed, level.getBlockState(bed).setValue(RuinBlocks.Sarcophagus.OPEN, true));
            martian.wake();
        }
        if (t < 60 && t % 14 == 5) level.playSound(null, risen.get(t / 14 % FOLK).blockPosition(), SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 1, 0.5f);
        if (t == SCENE - 20) for (Martian martian : risen) {
            martian.setNoAi(false);
            // из саркофага шагают вперёд
            Vec3 front = Vec3.directionFromRotation(0, martian.yBodyRot);
            martian.moveTo(martian.getX() + front.x * 1.2, martian.getY(), martian.getZ() + front.z * 1.2, martian.yBodyRot, 0);
        }
        Martian keeper = risen.get(2);
        int line = switch (t) {
            case SCENE + 10 -> 1;
            case SCENE + 90 -> 2;
            case SCENE + 180 -> 3;
            case SCENE + 270 -> 4;
            default -> 0;
        };
        if (line > 0) for (ServerPlayer player : witnesses(level, lantern, 40)) {
            keeper.say(player, "pocketsun.wake.line" + line);
            keeper.getLookControl().setLookAt(player);
            if (line != 3) continue;
            ItemStack seal = new ItemStack(Mars.FRIEND.get());
            if (!friend(player) && !player.addItem(seal)) player.drop(seal, false);
        }
        if (t > 20 && t <= SCENE + 238) warm(level, lantern, t - 21);
        if (t == SCENE + 240) data.village = settle(level, lantern);
        if (t < SCENE + 340) return;
        for (Martian martian : risen) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, martian.getX(), martian.getY() + 1, martian.getZ(), 40, 0.4, 0.9, 0.4, 0.04);
            level.sendParticles(ParticleTypes.CLOUD, martian.getX(), martian.getY() + 0.6, martian.getZ(), 12, 0.3, 0.6, 0.3, 0.02);
            martian.discard();
        }
        level.playSound(null, keeper.blockPosition(), SoundEvents.POWDER_SNOW_BREAK, SoundSource.NEUTRAL, 1, 0.7f);
        for (ServerPlayer player : witnesses(level, lantern, 40)) MarsEvents.award(player, "awakening");
        found(level, data);
    }

    private static void found(ServerLevel level, MarsData data) {
        if (data.village == null) data.village = settle(level, data.lantern);
        data.wake = SETTLED;
        data.wakeTime = 0;
        risen.clear();
        for (ServerPlayer player : level.players()) player.sendSystemMessage(where(player, data).withStyle(ChatFormatting.AQUA));
    }

    /** «Посёлок у реки: 120 м на северо-запад». */
    static net.minecraft.network.chat.MutableComponent where(Player player, MarsData data) {
        return Component.translatable("pocketsun.wake.where", (int) Math.hypot(data.village.getX() - player.getX(), data.village.getZ() - player.getZ()), MarsItems.side(player, data.village));
    }

    // ------------------------------------------------------------------ место для посёлка

    private static final int RANGE = 15;

    /** Высоты вокруг считаются понемногу, пока идёт сцена, чтобы выбор места не остановил игру. */
    private static void warm(ServerLevel level, BlockPos from, int t) {
        int side = RANGE * 2 + 3;
        for (int k = t * 3; k < t * 3 + 3 && k < side * side; k++) Terra.plain(level, Math.floorDiv(from.getX(), 16) - RANGE - 1 + k % side, Math.floorDiv(from.getZ(), 16) - RANGE - 1 + k / side);
    }

    /** Ровное место рядом со склепом, где до русла два десятка шагов. Чанки не загружаются. */
    private static BlockPos settle(ServerLevel level, BlockPos from) {
        MarsData data = MarsData.get(level.getServer());
        record Spot(int x, int z, int low, double cost) {
        }
        List<Spot> spots = new ArrayList<>();
        int cx = Math.floorDiv(from.getX(), 16), cz = Math.floorDiv(from.getZ(), 16);
        for (int gx = cx - RANGE; gx <= cx + RANGE; gx++) for (int gz = cz - RANGE; gz <= cz + RANGE; gz++) {
            int x = gx * 16, z = gz * 16;
            double far = Math.hypot(x - from.getX(), z - from.getZ());
            if (far < 60 || far > 236 || data.built && Math.hypot(x - data.crash.getX(), z - data.crash.getZ()) < 90) continue;
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                int y = Terra.plain(level, gx + a, gz + b);
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            if (low < Terra.sea(100) + 3) continue;
            // у полюса после таяния сплошные озёра
            boolean polar = level.getBiome(new BlockPos(x, high, z)).is(Mars.id("polar_cap"));
            spots.add(new Spot(x, z, (low + high) / 2, (polar ? 60 : 0) + (high - low) * 3 + Math.abs(Terra.river(x, z) - 27) * 0.5 + far * 0.04 + Math.max(0, high - 95)));
        }
        spots.sort(Comparator.comparingDouble(Spot::cost));
        data.water = null;
        for (Spot spot : spots.subList(0, Math.min(40, spots.size()))) {
            BlockPos water = water(level, spot.x, spot.z);
            if (water == null || ruins(level, new BlockPos(spot.x, spot.low, spot.z))) continue;
            data.water = water;
            return new BlockPos(spot.x, spot.low, spot.z);
        }
        if (spots.isEmpty()) return from.offset(70, 0, 0);
        return new BlockPos(spots.get(0).x, spots.get(0).low, spots.get(0).z);
    }

    private static boolean ruins(ServerLevel level, BlockPos at) {
        for (var tag : List.of(Mars.RUINS, Mars.BASES)) {
            BlockPos found = level.findNearestMapStructure(tag, at, 5, false);
            if (found != null && Math.hypot(found.getX() + 8 - at.getX(), found.getZ() + 8 - at.getZ()) < 72) return true;
        }
        return false;
    }

    /** Ближайшая к точке середина русла. */
    private static BlockPos water(ServerLevel level, int x, int z) {
        BlockPos best = null;
        double near = 1e9;
        for (int dx = -40; dx <= 40; dx += 2) for (int dz = -40; dz <= 40; dz += 2) {
            double far = Math.hypot(dx, dz);
            if (far < 23 || far > 40 || far >= near || Terra.river(x + dx, z + dz) > 1.6f) continue;
            int bed = Terra.bed(level, x + dx, z + dz);
            if (bed < 0) continue;
            near = far;
            best = new BlockPos(x + dx, bed, z + dz);
        }
        return best;
    }

    static boolean near(MarsData data, BlockPos at, double far) {
        return data.wake >= SETTLED && data.village != null && Math.hypot(data.village.getX() - at.getX(), data.village.getZ() - at.getZ()) < far;
    }

    // ------------------------------------------------------------------ посёлок

    private record Put(BlockPos pos, BlockState state, boolean soft) {
    }

    private static List<Put> plan;
    private static int planned = -1;
    /** Дом, который строится прямо сейчас и на глазах. */
    private static BlockPos site;

    static BlockPos building() {
        return site;
    }

    private static void village(ServerLevel level, MarsData data) {
        BlockPos mid = data.village;
        data.wakeTime++;
        if (level.getGameTime() % 40 == 0) visit(level, data);
        if (data.villageStage < PARTS) build(level, data);
        else site = null;
        if (level.getGameTime() % 100 == 0 && data.villageStage > 0 && level.isPositionEntityTicking(mid)) people(level, data);
    }

    /** Кто подошёл впервые, видит название; кто пришёл в готовый посёлок - облёт. */
    private static void visit(ServerLevel level, MarsData data) {
        for (ServerPlayer player : witnesses(level, data.village.atY(level.getSeaLevel()), 400)) {
            if (!near(data, player.blockPosition(), 30) || Math.abs(player.getY() - data.village.getY()) > 24) continue;
            var holder = player.server.getAdvancements().get(Mars.id("mars/river_folk"));
            if (holder == null) return;
            boolean known = player.getAdvancements().getOrStartProgress(holder).isDone();
            if (!known && data.villageStage > 0) {
                MarsEvents.award(player, "river_folk");
                if (data.villageStage < PARTS) MarsEvents.title(player, "pocketsun.village", "pocketsun.village.new");
            }
            if (data.villageStage < PARTS || player.getTags().contains("pocketsun_village") || player.isPassenger()) continue;
            player.addTag("pocketsun_village");
            if (!dev.holyalt.pocketsun.PocketSun.SCENES.get()) {
                MarsEvents.title(player, "pocketsun.village", "pocketsun.village.sub");
                continue;
            }
            MarsNetwork.guard(player, 150);
            PacketDistributor.sendToPlayer(player, new MarsNetwork.Cut(3, data.village, 27, "pocketsun.village"));
        }
    }

    /** Все чанки вокруг загружены и уже позеленели: можно строить, река своё русло проложила. */
    private static boolean ready(ServerLevel level, BlockPos mid) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            var chunk = level.getChunkSource().getChunkNow((mid.getX() >> 4) + x, (mid.getZ() >> 4) + z);
            if (chunk == null || chunk.getData(Mars.GREEN.get()) < Terra.AIR) return false;
        }
        return true;
    }

    private static void build(ServerLevel level, MarsData data) {
        int stage = data.villageStage;
        boolean late = data.wakeTime > (stage + 1) * GAP;
        if (data.wakeTime < stage * GAP) {
            site = null;
            return;
        }
        if (level.getGameTime() % 4 != 0 && !late) return;
        if (planned != stage || plan == null) {
            if (level.getGameTime() % 20 != 0 || !ready(level, data.village)) return;
            plan = plan(level, data, stage);
            planned = stage;
            data.villageAt = 0;
        }
        boolean seen = level.players().stream().anyMatch(p -> near(data, p.blockPosition(), 70));
        site = stage < 2 ? null : (stage == 7 ? field(data) : house(data, stage - 2)).atY(data.grounds[stage]);
        // без зрителей и при отставании строят быстро
        int left = seen ? late ? 2 : 1 : 40;
        while (left > 0 && data.villageAt < plan.size()) {
            Put put = plan.get(data.villageAt++);
            BlockState old = level.getBlockState(put.pos);
            if (old.equals(put.state) || put.state.isAir() && old.isAir() || put.soft && old.isSolid()) continue;
            level.setBlock(put.pos, put.state, put.state.getBlock() instanceof BedBlock ? 18 : 3);
            left--;
            if (!seen || put.state.isAir()) continue;
            SoundType sound = put.state.getSoundType(level, put.pos, null);
            level.playSound(null, put.pos, sound.getPlaceSound(), SoundSource.BLOCKS, 0.7f, sound.getPitch() * 0.8f);
            level.sendParticles(ParticleTypes.CLOUD, put.pos.getX() + 0.5, put.pos.getY() + 0.5, put.pos.getZ() + 0.5, 3, 0.35, 0.35, 0.35, 0.01);
        }
        if (data.villageAt < plan.size()) return;
        plan = null;
        planned = -1;
        site = null;
        data.villageAt = 0;
        data.villageStage++;
        if (data.villageStage == PARTS) for (ServerPlayer player : level.players()) player.sendSystemMessage(Component.translatable("pocketsun.wake.built").withStyle(ChatFormatting.AQUA));
    }

    // ------------------------------------------------------------------ жители

    private static void people(ServerLevel level, MarsData data) {
        int all = data.villageStage >= PARTS && data.wakeTime > PARTS * GAP + 6000 ? FOLK + KIDS : FOLK;
        for (int role = 0; role < all; role++) {
            if (data.folk[role] != null) {
                Entity entity = level.getEntity(data.folk[role]);
                if (entity instanceof Martian martian && martian.isAlive()) data.away[role] = 0;
                else if (++data.away[role] > 14) {
                    data.folk[role] = null;
                    data.away[role] = 0;
                }
                continue;
            }
            // вместо погибшего из льда приходит другой, но не сразу
            if (data.away[role] > 0 && (data.away[role] += 1) < 240 + 15) continue;
            data.away[role] = 0;
            Martian martian = Mars.MARTIAN.get().create(level);
            martian.become(role);
            double a = role * 1.257;
            BlockPos at = data.village.offset((int) Math.round(Math.cos(a) * 3), 0, (int) Math.round(Math.sin(a) * 3)).atY(data.grounds[0] + 1);
            martian.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(a) + 90, 0);
            level.addFreshEntity(martian);
            level.sendParticles(ParticleTypes.SNOWFLAKE, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 20, 0.3, 0.8, 0.3, 0.03);
            data.folk[role] = martian.getUUID();
            if (role == FOLK) for (ServerPlayer player : level.players()) player.sendSystemMessage(Component.translatable("pocketsun.wake.kids").withStyle(ChatFormatting.AQUA));
        }
    }

    static void lost(ServerLevel level, Martian martian) {
        MarsData data = MarsData.get(level.getServer());
        for (int role = 0; role < data.folk.length; role++) if (martian.getUUID().equals(data.folk[role])) {
            data.folk[role] = null;
            data.away[role] = 15;
            for (ServerPlayer player : level.players()) player.sendSystemMessage(Component.translatable("pocketsun.wake.lost", martian.getDisplayName()).withStyle(ChatFormatting.GRAY));
        }
    }

    @SubscribeEvent
    public static void spawns(MobSpawnEvent.PositionCheck event) {
        if (!(event.getEntity() instanceof Enemy) || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Mars.LEVEL) return;
        MarsData now = MarsData.get(level.getServer());
        if (now.wake == WAKING && now.lantern != null && now.lantern.closerToCenterThan(new Vec3(event.getX(), event.getY(), event.getZ()), 30)) event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        if (event.getSpawnType() == net.minecraft.world.entity.MobSpawnType.NATURAL && near(MarsData.get(level.getServer()), BlockPos.containing(event.getX(), event.getY(), event.getZ()), 52)) event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    /** Печать возвращает стражам забытое слово. Верховный страж стёр его окончательно. */
    @SubscribeEvent
    public static void target(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof MarsMobs.Sentinel && event.getNewAboutToBeSetTarget() instanceof Martian) event.setCanceled(true);
        else if (event.getEntity() instanceof MarsMobs.Sentinel sentinel && !sentinel.crowned() && event.getNewAboutToBeSetTarget() instanceof Player player && sentinel.getLastHurtByMob() != player && friend(player)) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ где что стоит

    private static double heading(MarsData data) {
        return data.water == null ? 0 : Math.atan2(data.water.getZ() - data.village.getZ(), data.water.getX() - data.village.getX());
    }

    /** Дом роли: пять домов кругом, проход к воде свободен. */
    private static BlockPos house(MarsData data, int role) {
        double a = heading(data) + (role + 1) * Math.PI / 3;
        return data.village.offset((int) Math.round(Math.cos(a) * 17), 0, (int) Math.round(Math.sin(a) * 17));
    }

    private static Direction door(MarsData data, int role) {
        BlockPos home = house(data, role);
        return Direction.getNearest(data.village.getX() - home.getX(), 0, data.village.getZ() - home.getZ());
    }

    /** Внутри дома дверь всегда на севере; отсюда поворот всего остального. */
    private static Rotation turn(Direction door) {
        return switch (door) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static final BlockPos BED = new BlockPos(-2, 1, 1), POST = new BlockPos(2, 1, 1), KID1 = new BlockPos(0, 1, 1), KID2 = new BlockPos(2, 1, -1);

    static BlockPos bed(ServerLevel level, MarsData data, int role) {
        int owner = role >= FOLK ? 1 : role;
        if (data.villageStage <= owner + 2) return null;
        BlockPos shift = role == FOLK ? KID1 : role > FOLK ? KID2 : BED;
        BlockPos at = house(data, owner).atY(data.grounds[owner + 2]).offset(shift.rotate(turn(door(data, owner))));
        BlockState state = level.getBlockState(at);
        if (!(state.getBlock() instanceof BedBlock) || state.getValue(BedBlock.OCCUPIED)) return null;
        return at;
    }

    static BlockPos post(ServerLevel level, MarsData data, int role) {
        if (role == 1 && data.villageStage >= PARTS) return field(data).atY(data.grounds[7] + 1);
        if (role >= FOLK || data.villageStage <= role + 2) return null;
        return house(data, role).atY(data.grounds[role + 2]).offset(POST.rotate(turn(door(data, role))));
    }

    static Vec3 seat(MarsData data, int role) {
        if (data.villageStage < 1) return null;
        double a = role * Math.PI * 2 / (FOLK + KIDS) + 0.4;
        return new Vec3(data.village.getX() + Math.round(Math.cos(a) * 3) + 0.5, data.grounds[0] + 1, data.village.getZ() + Math.round(Math.sin(a) * 3) + 0.5);
    }

    /** Мелководье у причала. */
    static Vec3 splash(MarsData data, int role) {
        double a = heading(data), side = role == FOLK ? 3.6 : -3.6;
        return new Vec3(data.water.getX() + 0.5 - Math.cos(a) - Math.sin(a) * side, data.water.getY() + 0.5, data.water.getZ() + 0.5 - Math.sin(a) + Math.cos(a) * side);
    }

    private static BlockPos field(MarsData data) {
        double a = heading(data) + 2 * Math.PI / 3;
        return data.village.offset((int) Math.round(Math.cos(a) * 29), 0, (int) Math.round(Math.sin(a) * 29));
    }

    // ------------------------------------------------------------------ чертежи

    /** Земля без деревьев и травы. */
    private static int surface(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y, z);
        for (BlockState state = level.getBlockState(p); y > level.getMinBuildHeight() + 1 && (state.isAir() || state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.canBeReplaced() && state.getFluidState().isEmpty()); state = level.getBlockState(p)) p.setY(--y);
        return y;
    }

    private static int ground(ServerLevel level, BlockPos mid, int r) {
        int[] ys = new int[9];
        int k = 0;
        for (int x = -r; x <= r; x += r) for (int z = -r; z <= r; z += r) ys[k++] = surface(level, mid.getX() + x, mid.getZ() + z);
        java.util.Arrays.sort(ys);
        return ys[4];
    }

    private static double oct(int x, int z) {
        return Math.max(Math.max(Math.abs(x), Math.abs(z)), (Math.abs(x) + Math.abs(z)) * 0.7071);
    }

    /** Чертёж в местных координатах: дверь на севере, пол на нуле. */
    private static class Draft {
        final List<Put> list = new ArrayList<>();
        final BlockPos at;
        final Rotation turn;

        Draft(BlockPos at, Rotation turn) {
            this.at = at;
            this.turn = turn;
        }

        void put(int x, int y, int z, BlockState state) {
            list.add(new Put(at.offset(new BlockPos(x, y, z).rotate(turn)), state.rotate(turn), false));
        }

        void put(int x, int y, int z, Block block) {
            put(x, y, z, block.defaultBlockState());
        }

        void soft(int x, int y, int z, Block block) {
            list.add(new Put(at.offset(new BlockPos(x, y, z).rotate(turn)), block.defaultBlockState(), true));
        }

        /** Расчистить место и подвести основание. */
        void clear(ServerLevel level, double r, int high, Block base) {
            int n = Mth.ceil(r);
            for (int y = high; y >= 1; y--) for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
                BlockPos p = at.offset(x, y, z);
                if (oct(x, z) <= r + 0.4 && (y <= high - 5 || level.getBlockState(p).is(BlockTags.LOGS) || level.getBlockState(p).is(BlockTags.LEAVES)) && !level.getBlockState(p).isAir()) put0(p, Blocks.AIR.defaultBlockState());
            }
            for (int y = -5; y < 0; y++) for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) if (oct(x, z) <= r + 0.4) soft(x, y, z, base);
        }

        private void put0(BlockPos p, BlockState state) {
            list.add(new Put(p, state, false));
        }
    }

    private static Block find(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(Mars.id(id));
    }

    private static List<Put> plan(ServerLevel level, MarsData data, int stage) {
        if (stage == 0) return plaza(level, data);
        if (stage == 1) return path(level, data);
        if (stage == 7) return garden(level, data);
        int role = stage - 2;
        BlockPos home = house(data, role);
        if (data.grounds[stage] == 0) data.grounds[stage] = ground(level, home, 4);
        Draft d = new Draft(home.atY(data.grounds[stage]), turn(door(data, role)));
        switch (role) {
            case 0 -> dome(level, d, 5, 3, Mars.SUN_BRICK.get(), Mars.SUN_PILLAR.get(), find("ochre_bricks"), find("sun_brick_slab"), Mars.STAR_GLASS.get(), new int[]{5, 4, 3, 1, -1});
            case 1 -> dome(level, d, 5, 3, find("mossy_mars_bricks"), find("mars_pillar"), Mars.STAR_GLASS.get(), find("mars_brick_slab"), Mars.STAR_GLASS.get(), new int[]{5, 4, 2, -1});
            case 2 -> dome(level, d, 4, 3, find("polished_mars_basalt"), find("titanium_pillar"), find("basalt_bricks"), find("basalt_brick_slab"), Mars.STAR_GLASS.get(), new int[]{4, 3, 1, -1});
            case 3 -> dome(level, d, 4, 3, find("salt_bricks"), find("mars_pillar"), find("pale_bricks"), find("salt_brick_slab"), Mars.STAR_GLASS.get(), new int[]{4, 3, 1, -1});
            default -> tower(level, d);
        }
        furnish(d, role);
        // дорожка от порога к площади
        lane(level, d.list, d.at.relative(door(data, role), role < 2 ? 6 : 5), data.village, 0, 7);
        return d.list;
    }

    private static void dome(ServerLevel level, Draft d, int r, int wall, Block brick, Block pillar, Block roof, Block eave, Block glass, int[] rings) {
        d.clear(level, r + 1, wall + rings.length + 8, brick);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (oct(x, z) <= r + 0.4) d.put(x, 0, z, oct(x, z) < 1.5 ? Mars.SUN_BRICK.get() : (x + z) % 2 == 0 ? find("polished_mars_stone") : find("pale_bricks"));
        for (int y = 1; y <= wall; y++) for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            double q = oct(x, z);
            if (q > r + 0.4 || q <= r - 0.6) continue;
            boolean gate = z < 0 && (Math.abs(x) <= 1 && y < 3 || x == 0 && y == 3), corner = Math.abs(Math.abs(x) - Math.abs(z)) <= (r > 4 ? 1 : 0);
            if (gate) continue;
            boolean window = y == 2 && (Math.abs(x) <= 1 && z > 0 || Math.abs(z) <= 1);
            d.put(x, y, z, corner ? pillar : window ? glass : brick);
        }
        int y = wall + 1;
        for (int k = 0; k + 1 < rings.length; k++, y++) {
            for (int x = -r - 1; x <= r + 1; x++) for (int z = -r - 1; z <= r + 1; z++) {
                double q = oct(x, z);
                if (k == 0 && q > r + 0.4 && q <= r + 1.4) d.put(x, y, z, eave);
                else if (q <= rings[k] + 0.4 && q > rings[k + 1] + 0.4) d.put(x, y, z, x == 0 && z == 0 && k > 0 ? Mars.SUN_LAMP.get() : roof);
            }
        }
        d.put(0, y - 2, 0, Mars.ANCIENT_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    /** Башня звездочёта: внизу жильё, наверху купол из звёздного стекла. */
    private static void tower(ServerLevel level, Draft d) {
        int r = 4, high = 10;
        Block brick = find("basalt_bricks"), glass = Mars.STAR_GLASS.get();
        d.clear(level, r + 1, high + 10, brick);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (oct(x, z) <= r + 0.4) d.put(x, 0, z, (x + z) % 2 == 0 ? find("polished_mars_basalt") : Mars.CARVED_ICE.get());
        for (int y = 1; y <= high; y++) {
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                double q = oct(x, z);
                if (q > r + 0.4) continue;
                if (q <= r - 0.6) {
                    if (y == 6 && !(x == 0 && z == 3)) d.put(x, y, z, find("polished_mars_basalt"));
                    continue;
                }
                if (z < 0 && y < 4 && (Math.abs(x) <= 1 && y < 3 || x == 0)) continue;
                boolean corner = Math.abs(x) == Math.abs(z), slit = x == 0 && z < 0 || z == 0;
                d.put(x, y, z, corner ? Mars.SUN_PILLAR.get() : slit && y % 3 == 2 || y == high ? glass : y == 6 ? Mars.SUN_BRICK.get() : brick);
            }
            if (y > 0 && y <= 6) d.put(0, y, 3, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
        int[] rings = {4, 3, 1, -1};
        for (int k = 0; k < 3; k++) for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            double q = oct(x, z);
            if (q <= rings[k] + 0.4 && q > rings[k + 1] + 0.4) d.put(x, high + 1 + k, z, x == 0 && z == 0 ? Mars.SUN_LAMP.get() : glass);
        }
        d.put(0, 5, 0, Mars.ANCIENT_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, true));
        d.put(0, 7, 0, Mars.STAR_MAP.get());
        d.put(-1, 7, 0, find("carved_sun_brick"));
    }

    private static void furnish(Draft d, int role) {
        Block bed = new Block[]{Blocks.RED_BED, Blocks.GREEN_BED, Blocks.ORANGE_BED, Blocks.LIGHT_BLUE_BED, Blocks.PURPLE_BED}[role];
        rest(d, BED, bed);
        Block post = new Block[]{Blocks.LECTERN, Blocks.COMPOSTER, Blocks.SMITHING_TABLE, Blocks.BREWING_STAND, Blocks.CARTOGRAPHY_TABLE}[role];
        d.put(POST.getX(), POST.getY(), POST.getZ(), post);
        d.put(2, 1, 2, Mars.CLAY_URN.get());
        d.put(-1, 1, -1, new Block[]{Blocks.RED_CARPET, Blocks.GREEN_CARPET, Blocks.ORANGE_CARPET, Blocks.LIGHT_BLUE_CARPET, Blocks.PURPLE_CARPET}[role]);
        d.put(1, 1, -1, new Block[]{Blocks.RED_CARPET, Blocks.GREEN_CARPET, Blocks.ORANGE_CARPET, Blocks.LIGHT_BLUE_CARPET, Blocks.PURPLE_CARPET}[role]);
        if (role == 1) {
            // детям места в теплице хватит
            rest(d, KID1, Blocks.YELLOW_BED);
            rest(d, KID2, Blocks.CYAN_BED);
        }
    }

    /** Кровать изголовьем на юг. */
    private static void rest(Draft d, BlockPos head, Block bed) {
        BlockState state = bed.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH);
        d.put(head.getX(), head.getY(), head.getZ() - 1, state.setValue(BedBlock.PART, BedPart.FOOT));
        d.put(head.getX(), head.getY(), head.getZ(), state.setValue(BedBlock.PART, BedPart.HEAD));
    }

    /** Талую воду вокруг площади засыпают, русло реки остаётся. */
    private static void dry(ServerLevel level, MarsData data) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -32; dx <= 32; dx++) for (int dz = -32; dz <= 32; dz++) {
            int x = data.village.getX() + dx, z = data.village.getZ() + dz;
            if (dx * dx + dz * dz > 1024 || data.water != null && Terra.river(x, z) < 6.5f) continue;
            int y = surface(level, x, z);
            BlockState top = level.getBlockState(p.set(x, y, z));
            if (top.is(Mars.ICE.get())) level.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            for (int k = 0; k < 9 && !level.getFluidState(p.set(x, y - k, z)).isEmpty(); k++) level.setBlock(p, (k == 0 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
        }
    }

    private static List<Put> plaza(ServerLevel level, MarsData data) {
        if (data.grounds[0] == 0) data.grounds[0] = ground(level, data.village, 5);
        int y = data.grounds[0];
        data.village = data.village.atY(y);
        dry(level, data);
        Draft d = new Draft(data.village, Rotation.NONE);
        d.clear(level, 7, 12, find("mars_bricks"));
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            double q = Math.hypot(x, z);
            if (q > 7.2) continue;
            d.put(x, 0, z, q < 1 ? Blocks.HAY_BLOCK : q < 2.2 ? find("mars_bricks") : q > 6.2 ? find("polished_mars_stone") : (int) (Math.atan2(z, x) * 8 / Math.PI + 16) % 2 == 0 ? Mars.SUN_BRICK.get() : find("pale_bricks"));
        }
        d.put(0, 1, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
        for (int[] c : new int[][]{{5, 4}, {-5, 4}, {5, -4}, {-5, -4}}) {
            d.put(c[0], 1, c[1], Mars.SUN_PILLAR.get());
            d.put(c[0], 2, c[1], Mars.SUN_PILLAR.get());
            d.put(c[0], 3, c[1], Mars.ANCIENT_LANTERN.get());
        }
        return d.list;
    }

    /** Мостовая с ровным уклоном от высоты низа до высоты верха: пригорки срезаны, ямы подсыпаны. Первые lead и последние skip шагов не трогает. */
    private static void lane(ServerLevel level, List<Put> list, BlockPos from, BlockPos to, double lead, double skip) {
        double dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ(), far = Math.hypot(dx, dz), run = Math.max(1, far - lead - skip);
        java.util.Set<Long> done = new java.util.HashSet<>();
        for (double t = lead; t <= far - skip; t += 0.5) for (int s = -1; s <= 1; s++) {
            int x = Mth.floor(from.getX() + 0.5 + dx * t / far - dz * s * 0.7 / far), z = Mth.floor(from.getZ() + 0.5 + dz * t / far + dx * s * 0.7 / far);
            if (!done.add(BlockPos.asLong(x, 0, z)) || !level.getFluidState(new BlockPos(x, surface(level, x, z), z)).isEmpty()) continue;
            BlockPos p = new BlockPos(x, (int) Math.round(Mth.lerp((t - lead) / run, from.getY(), to.getY())), z);
            for (int k = 3; k > 0; k--) if (!level.getBlockState(p.above(k)).isAir()) list.add(new Put(p.above(k), Blocks.AIR.defaultBlockState(), false));
            for (int k = 3; k > 0; k--) list.add(new Put(p.below(k), find("mars_bricks").defaultBlockState(), true));
            list.add(new Put(p, (Mth.murmurHash3Mixer(x * 31 + z) & 3) == 0 ? find("pale_bricks").defaultBlockState() : Mars.SUN_BRICK.get().defaultBlockState(), false));
        }
    }

    /** Дорога к воде и причал: дети возвращаются отсюда с мокрыми ногами. */
    private static List<Put> path(ServerLevel level, MarsData data) {
        List<Put> list = new ArrayList<>();
        if (data.water == null) return list;
        double a = heading(data), far = Math.hypot(data.water.getX() - data.village.getX(), data.water.getZ() - data.village.getZ());
        BlockPos from = data.village.offset((int) Math.round(Math.cos(a) * 7), 0, (int) Math.round(Math.sin(a) * 7));
        lane(level, list, from, data.water.above(), 1, 3);
        int y = data.water.getY() + 1;
        for (double t = -3; t <= 2; t += 0.5) for (int s = -1; s <= 1; s++) {
            int x = Mth.floor(data.water.getX() + 0.5 + Math.cos(a) * t - Math.sin(a) * s), z = Mth.floor(data.water.getZ() + 0.5 + Math.sin(a) * t + Math.cos(a) * s);
            BlockPos p = new BlockPos(x, y, z);
            if (level.getBlockState(p).isSolid()) continue;
            list.add(new Put(p, Blocks.OAK_PLANKS.defaultBlockState(), false));
            if (t == 2 && s != 0) {
                for (int k = 1; k < 5; k++) list.add(new Put(p.below(k), Blocks.OAK_LOG.defaultBlockState(), true));
                list.add(new Put(p.above(), Blocks.OAK_FENCE.defaultBlockState(), false));
                list.add(new Put(p.above(2), Mars.ANCIENT_LANTERN.get().defaultBlockState(), false));
            }
        }
        return list;
    }

    /** Огород за домом садовницы. */
    private static List<Put> garden(ServerLevel level, MarsData data) {
        BlockPos mid = field(data);
        if (data.grounds[7] == 0) data.grounds[7] = ground(level, mid, 4);
        Draft d = new Draft(mid.atY(data.grounds[7]), turn(Direction.getNearest(data.village.getX() - mid.getX(), 0, data.village.getZ() - mid.getZ())));
        d.clear(level, 5, 10, Mars.STONE.get());
        Block[] crops = {Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.WHEAT};
        for (int x = -5; x <= 5; x++) for (int z = -4; z <= 4; z++) {
            boolean edge = Math.abs(x) == 5 || Math.abs(z) == 4;
            if (edge) d.put(x, 0, z, Math.abs(x) == 5 && Math.abs(z) == 4 ? Mars.SUN_PILLAR.get() : find("mars_bricks"));
            else if (z == 0) d.put(x, 0, z, Blocks.WATER);
            else d.put(x, 0, z, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
        }
        for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) if (z != 0) {
            Block crop = crops[(z + 3) / 2 % 4];
            d.put(x, 1, z, crop.defaultBlockState().setValue(CropBlock.AGE, Math.floorMod(x * 7 + z * 3, 8)));
        }
        for (int x : new int[]{-5, 5}) for (int z : new int[]{-4, 4}) d.put(x, 1, z, Mars.ANCIENT_LANTERN.get());
        // тропа в обход дома: иначе с огорода в низине не выбраться
        double a = heading(data) + 2 * Math.PI / 3, c = Math.cos(a), s = Math.sin(a);
        BlockPos bend = data.village.offset((int) Math.round(c * 26 - s * 9), 0, (int) Math.round(s * 26 + c * 9)).atY(d.at.getY()), end = data.village.offset((int) Math.round(c * 3 - s * 6.5), 0, (int) Math.round(s * 3 + c * 6.5));
        lane(level, d.list, d.at, bend, 6, 0);
        lane(level, d.list, bend, end, 0, 0);
        return d.list;
    }
}
