package dev.holyalt.pocketsun.mars;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Маглев: рельсы со сверхпроводником, станции и поезд, который парит над ними и не тратит топлива. */
public final class Maglev {
    // ------------------------------------------------------------------ рельсы

    public static class Rail extends RailBlock {
        public Rail(Properties properties) {
            super(properties);
        }
    }

    public enum Mode implements net.minecraft.util.StringRepresentable {
        STOP, LOAD, UNLOAD;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** Станция: прямой участок, на котором поезд стоит пять секунд и меняется грузом с соседними сундуками. */
    public static class Station extends BaseRailBlock {
        public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);
        public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;

        public Station(Properties properties) {
            super(true, properties);
            registerDefaultState(defaultBlockState().setValue(SHAPE, RailShape.NORTH_SOUTH).setValue(MODE, Mode.STOP).setValue(WATERLOGGED, false));
        }

        @Override
        protected MapCodec<? extends BaseRailBlock> codec() {
            return MapCodec.unit(this);
        }

        @Override
        public net.minecraft.world.level.block.state.properties.Property<RailShape> getShapeProperty() {
            return SHAPE;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(SHAPE, MODE, WATERLOGGED);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide) {
                Mode next = Mode.values()[(state.getValue(MODE).ordinal() + 1) % 3];
                level.setBlock(pos, state.setValue(MODE, next), 3);
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.7f, 1 + next.ordinal() * 0.3f);
                player.displayClientMessage(Component.translatable("pocketsun.maglev.mode." + next.getSerializedName()), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    // ------------------------------------------------------------------ путь

    /** Конец рельса: сторона и поднят ли он на блок. */
    private record End(Direction side, boolean up) {
    }

    private static End[] ends(RailShape shape) {
        Direction n = Direction.NORTH, s = Direction.SOUTH, w = Direction.WEST, e = Direction.EAST;
        return switch (shape) {
            case NORTH_SOUTH -> new End[]{new End(n, false), new End(s, false)};
            case EAST_WEST -> new End[]{new End(e, false), new End(w, false)};
            case ASCENDING_EAST -> new End[]{new End(w, false), new End(e, true)};
            case ASCENDING_WEST -> new End[]{new End(e, false), new End(w, true)};
            case ASCENDING_NORTH -> new End[]{new End(s, false), new End(n, true)};
            case ASCENDING_SOUTH -> new End[]{new End(n, false), new End(s, true)};
            case SOUTH_EAST -> new End[]{new End(s, false), new End(e, false)};
            case SOUTH_WEST -> new End[]{new End(s, false), new End(w, false)};
            case NORTH_WEST -> new End[]{new End(n, false), new End(w, false)};
            case NORTH_EAST -> new End[]{new End(n, false), new End(e, false)};
        };
    }

    static boolean rail(BlockState state) {
        return state.getBlock() instanceof Rail || state.getBlock() instanceof Station;
    }

    private static RailShape shape(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return rail(state) ? state.getValue(((BaseRailBlock) state.getBlock()).getShapeProperty()) : null;
    }

    /** Место на пути: рельс, сторона, с которой в него вошли, и доля пройденного. left - сколько не удалось пройти. */
    record Track(BlockPos at, Direction from, double t, double left) {
        private static End end(RailShape shape, Direction side, boolean same) {
            End[] ends = ends(shape);
            return (ends[0].side == side) == same ? ends[0] : ends[1];
        }

        private static double length(RailShape shape) {
            End[] ends = ends(shape);
            return ends[0].up || ends[1].up ? 1.414 : ends[0].side.getAxis() == ends[1].side.getAxis() ? 1 : 0.8;
        }

        /** Соседний рельс за концом; null - путь кончился. */
        private static BlockPos next(Level level, BlockPos at, End end) {
            BlockPos beside = at.relative(end.side);
            for (BlockPos p : end.up ? new BlockPos[]{beside.above()} : new BlockPos[]{beside, beside.below()}) {
                RailShape shape = shape(level, p);
                if (shape == null) continue;
                boolean high = !end.up && p.getY() < at.getY();
                for (End e : ends(shape)) if (e.side == end.side.getOpposite() && e.up == high) return p;
            }
            return null;
        }

        Track walk(Level level, double way) {
            BlockPos at = this.at;
            Direction from = this.from;
            double t = this.t;
            for (int guard = 0; guard < 64; guard++) {
                RailShape shape = shape(level, at);
                if (shape == null) return new Track(at, from, t, way);
                // стрелку перевели, пока поезд стоял: берём ближайший конец
                if (ends(shape)[0].side != from && ends(shape)[1].side != from) from = ends(shape)[0].side;
                double length = length(shape), to = t + way / length;
                if (to >= 0 && to <= 1) return new Track(at, from, to, 0);
                boolean forward = to > 1;
                End out = end(shape, from, !forward);
                BlockPos next = next(level, at, out);
                double rest = forward ? (to - 1) * length : to * length;
                if (next == null) return new Track(at, from, forward ? 1 : 0, rest);
                RailShape beyond = shape(level, next);
                at = next;
                from = forward ? out.side.getOpposite() : end(beyond, out.side.getOpposite(), false).side;
                t = forward ? 0 : 1;
                way = rest;
            }
            return new Track(at, from, t, way);
        }

        private static Vec3 edge(End end) {
            return new Vec3(0.5 + end.side.getStepX() * 0.5, end.up ? 1 : 0, 0.5 + end.side.getStepZ() * 0.5);
        }

        /** Точка над рельсом и направление хода. */
        Vec3[] place(Level level) {
            RailShape shape = shape(level, at);
            if (shape == null) return null;
            Vec3 a = edge(end(shape, from, true)), b = edge(end(shape, from, false)), mid = new Vec3(0.5, (a.y + b.y) / 2, 0.5);
            Vec3 p = a.scale((1 - t) * (1 - t)).add(mid.scale(2 * t * (1 - t))).add(b.scale(t * t)), d = mid.subtract(a).scale(1 - t).add(b.subtract(mid).scale(t));
            return new Vec3[]{p.add(at.getX(), at.getY() + 0.26, at.getZ()), d.normalize()};
        }
    }

    // ------------------------------------------------------------------ вагоны

    private static final TicketType<ChunkPos> TICKET = TicketType.create("pocketsun_maglev", Comparator.comparingLong(ChunkPos::toLong), 80);
    private static final double GAP = 3.05, TOP = 1.7;
    private static final int LONGEST = 8;

    public static class Car extends Entity {
        private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(Car.class, EntityDataSerializers.FLOAT);
        public final boolean engine;
        private Track track;
        /** Только у головного: вагоны по порядку от него назад. */
        private final List<UUID> cars = new ArrayList<>();
        private UUID head;
        private boolean auto;
        /** Куда едет поезд: 1 - вперёд, -1 - назад. */
        private int way = 1, wait, lost;
        private double speed;
        private BlockPos visited;
        private final SimpleContainer cargo = new SimpleContainer(27) {
            @Override
            public boolean stillValid(Player player) {
                return Car.this.isAlive() && player.distanceToSqr(Car.this) < 64;
            }
        };
        // сглаживание у клиента
        private int steps;
        private double lx, ly, lz, lyaw, lpitch;

        public Car(EntityType<? extends Car> type, Level level, boolean engine) {
            super(type, level);
            this.engine = engine;
            noPhysics = true;
            blocksBuilding = true;
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            builder.define(SPEED, 0f);
        }

        /** Скорость со знаком, блоков за тик. */
        public float speed() {
            return entityData.get(SPEED);
        }

        void set(Track track) {
            this.track = track;
            place(true);
        }

        private boolean place(boolean snap) {
            Vec3[] p = track.place(level());
            if (p == null) return false;
            float yaw = (float) Math.toDegrees(Math.atan2(-p[1].x, p[1].z)), pitch = (float) -Math.toDegrees(Math.asin(p[1].y));
            if (snap) moveTo(p[0].x, p[0].y, p[0].z, yaw, pitch);
            else {
                setPos(p[0]);
                setRot(yaw, pitch);
            }
            return true;
        }

        @Override
        public void tick() {
            super.tick();
            if (level().isClientSide) {
                if (steps > 0) {
                    lerpPositionAndRotationStep(steps, lx, ly, lz, lyaw, lpitch);
                    steps--;
                }
                float v = Math.abs(speed());
                if (v > 0.08f && random.nextFloat() < v) level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() + random.nextGaussian() * 0.5, getY() - 0.05, getZ() + random.nextGaussian() * 0.5, 0, 0.02, 0);
                return;
            }
            if (track == null || !place(false)) {
                // рельсы сняли: вагон ложится на землю предметом
                drop();
                return;
            }
            if (engine) drive((ServerLevel) level());
            else if (tickCount % 40 == 0 && head != null) {
                // головной вагон сломали: дальше не едем, но ждём нового
                lost = ((ServerLevel) level()).getEntity(head) instanceof Car ? 0 : lost + 1;
                if (lost > 4) {
                    head = null;
                    entityData.set(SPEED, 0f);
                }
            }
        }

        private List<Car> train(ServerLevel level) {
            List<Car> all = new ArrayList<>(List.of(this));
            for (UUID id : cars) if (level.getEntity(id) instanceof Car car && car.isAlive() && car.track != null) all.add(car);
            return all;
        }

        /** Сколько поезд может пройти в сторону dir, не больше limit. */
        private double room(List<Car> all, int dir, double limit) {
            Car first = dir > 0 ? all.get(0) : all.get(all.size() - 1);
            return limit - Math.abs(first.track.walk(level(), dir * limit).left);
        }

        /** Вагон, который идёт первым: при движении назад это последний. */
        private Car lead(List<Car> all) {
            return way > 0 ? this : all.get(all.size() - 1);
        }

        /** Расстояние до следующей станции впереди поезда или -1. */
        private double station(List<Car> all, double limit) {
            Track t = lead(all).track;
            for (double d = 0; d < limit; d += 0.5) {
                if (level().getBlockState(t.at).getBlock() instanceof Station && !t.at.equals(visited)) return Math.max(0, d + (0.5 - (way > 0 ? t.t : 1 - t.t)));
                t = t.walk(level(), way * 0.5);
                if (Math.abs(t.left) > 0.01) return -1;
            }
            return -1;
        }

        private void drive(ServerLevel level) {
            List<Car> all = train(level);
            if (cars.size() + 1 != all.size() && ++lost > 100) {
                cars.clear();
                all.stream().skip(1).forEach(car -> cars.add(car.getUUID()));
                lost = 0;
            } else if (cars.size() + 1 == all.size()) lost = 0;
            Player driver = getFirstPassenger() instanceof Player player ? player : null;
            double want = 0;
            if (driver != null && Math.abs(driver.zza) > 0.01f) {
                // ручное управление: вперёд значит туда, куда смотрит водитель
                auto = false;
                wait = 0;
                double look = driver.getLookAngle().multiply(1, 0, 1).dot(Vec3.directionFromRotation(0, getYRot()));
                int dir = (look >= 0 ? 1 : -1) * (driver.zza > 0 ? 1 : -1);
                if (speed > 0.05 && dir != way) speed = Math.max(0, speed - 0.05);
                else {
                    way = dir;
                    want = TOP;
                }
            } else if (auto) {
                if (wait > 0) {
                    wait--;
                    if (wait % 4 == 0) all.forEach(car -> car.trade(level, mode()));
                } else want = TOP;
            }
            // станция снова считается, когда от неё ушёл весь поезд
            if (visited != null && wait == 0) {
                BlockPos from = visited;
                if (all.stream().noneMatch(car -> car.track.at.closerThan(from, 1.5))) visited = null;
            }
            if (want > 0) {
                // тормозим заранее, чтобы встать точно на станции или у конца пути
                double brake = speed * speed / 0.05 + 3, free = room(all, way, brake);
                double stop = auto ? station(all, brake) : -1;
                double reach = stop >= 0 ? Math.min(stop, free) : free < brake - 0.01 ? free : brake;
                speed = Math.min(speed + 0.02, Math.min(want, Math.sqrt(2 * 0.04 * reach) + 0.01));
                if (reach < 0.06) {
                    speed = 0;
                    if (auto) arrive(level, all, stop >= 0 && stop <= free + 0.01);
                }
            } else speed = Math.max(0, speed - (driver == null && !auto ? 0.012 : 0.03));
            double step = Math.min(speed, room(all, way, Math.max(speed, 0.01)));
            if (step > 0.0005) for (Car car : all) {
                car.track = car.track.walk(level, way * step);
                car.place(false);
            }
            for (Car car : all) {
                if (Math.abs(car.speed() - way * (float) step) > 0.004f) car.entityData.set(SPEED, way * (float) step);
                if (step > 0.35) car.push(level, step);
            }
            if (auto && tickCount % 40 == 0) level.getChunkSource().addRegionTicket(TICKET, chunkPosition(), 3, chunkPosition());
            if (step > 0.05 && tickCount % 24 == 0) level.playSound(null, this, SoundEvents.BEACON_AMBIENT, SoundSource.NEUTRAL, 0.7f, 0.7f + (float) step * 0.6f);
            if (driver != null && tickCount % 5 == 0) driver.displayClientMessage(Component.translatable(auto ? wait > 0 ? "pocketsun.maglev.wait" : "pocketsun.maglev.auto" : "pocketsun.maglev.speed", Math.round(step * 20 * 3.6)), true);
        }

        private Mode mode() {
            BlockState state = visited == null ? level().getBlockState(track.at) : level().getBlockState(visited);
            return state.getBlock() instanceof Station ? state.getValue(Station.MODE) : Mode.STOP;
        }

        private void arrive(ServerLevel level, List<Car> all, boolean station) {
            BlockPos stop = station ? lead(all).track.at : null;
            // путь кончился, но какой-то вагон стоит на станции: это тоже прибытие
            if (stop == null) for (Car car : all) if (level.getBlockState(car.track.at).getBlock() instanceof Station && !car.track.at.equals(visited)) stop = car.track.at;
            if (stop != null) {
                visited = stop;
                wait = 100;
                level.playSound(null, this, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 1.2f, 1.2f);
                // за станцией пути нет: обратно
                if (room(all, way, 1.2) < 1) way = -way;
            } else {
                way = -way;
                wait = 40;
            }
        }

        /** Одна стопка между вагоном и сундуками рядом. */
        private void trade(ServerLevel level, Mode mode) {
            if (engine || mode == Mode.STOP) return;
            InvWrapper own = new InvWrapper(cargo);
            for (BlockPos p : BlockPos.betweenClosed(blockPosition().offset(-2, -1, -2), blockPosition().offset(2, 2, 2))) {
                IItemHandler chest = level.getCapability(Capabilities.ItemHandler.BLOCK, p, null);
                if (chest == null) continue;
                IItemHandler from = mode == Mode.LOAD ? chest : own, to = mode == Mode.LOAD ? own : chest;
                for (int slot = 0; slot < from.getSlots(); slot++) {
                    ItemStack stack = from.extractItem(slot, 64, true);
                    if (stack.isEmpty()) continue;
                    ItemStack rest = ItemHandlerHelper.insertItem(to, stack.copy(), true);
                    int moved = stack.getCount() - rest.getCount();
                    if (moved <= 0) continue;
                    ItemHandlerHelper.insertItem(to, from.extractItem(slot, moved, false), false);
                    level.playSound(null, p, SoundEvents.BARREL_CLOSE, SoundSource.NEUTRAL, 0.3f, 1.4f);
                    return;
                }
            }
        }

        /** Кто не ушёл с пути, того отбрасывает. */
        private void push(ServerLevel level, double step) {
            if (tickCount % 2 != 0) return;
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.2), e -> !(e.getVehicle() instanceof Car))) {
                entity.hurt(damageSources().flyIntoWall(), (float) (step * 9));
                Vec3 away = entity.position().subtract(position()).multiply(1, 0, 1).normalize().scale(0.7 * step);
                entity.push(away.x, 0.35, away.z);
                entity.hurtMarked = true;
            }
        }

        // -------------------------------------------------------------- руки

        @Override
        public InteractionResult interact(Player player, InteractionHand hand) {
            if (player.isSecondaryUseActive() && engine) {
                if (!level().isClientSide) {
                    auto = !auto;
                    wait = auto ? 20 : 0;
                    visited = null;
                    level().playSound(null, this, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.NEUTRAL, 1, auto ? 1.6f : 0.8f);
                    player.displayClientMessage(Component.translatable(auto ? "pocketsun.maglev.on" : "pocketsun.maglev.off"), true);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (!engine) {
                if (player instanceof ServerPlayer server) server.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory, cargo), getDisplayName()));
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (isVehicle()) return InteractionResult.PASS;
            if (!level().isClientSide) return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
            return InteractionResult.SUCCESS;
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            if (level().isClientSide || isRemoved() || !(source.getEntity() instanceof Player player) || !source.isDirect()) return false;
            if (player.isCreative()) {
                Containers.dropContents(level(), this, cargo);
                discard();
            } else drop();
            return true;
        }

        private void drop() {
            Containers.dropContents(level(), this, cargo);
            spawnAtLocation(new ItemStack((engine ? Mars.MAGLEV_ENGINE : Mars.MAGLEV_CARGO).get()));
            level().playSound(null, this, SoundEvents.COPPER_BREAK, SoundSource.NEUTRAL, 1, 0.8f);
            discard();
        }

        /** Прицепляет вагон к хвосту; false - нет места. */
        boolean couple(ServerLevel level) {
            if (cars.size() >= LONGEST) return false;
            Track tail = track.walk(level, -GAP * (cars.size() + 1));
            if (Math.abs(tail.left) > 0.05) return false;
            Car car = Mars.CARGO_CAR.get().create(level);
            if (car == null) return false;
            car.head = getUUID();
            car.set(tail);
            level.addFreshEntity(car);
            cars.add(car.getUUID());
            return true;
        }

        @Override
        public ItemStack getPickResult() {
            return new ItemStack((engine ? Mars.MAGLEV_ENGINE : Mars.MAGLEV_CARGO).get());
        }

        @Override
        public boolean isPickable() {
            return !isRemoved();
        }

        @Override
        public boolean canBeCollidedWith() {
            return Math.abs(speed()) < 0.02f;
        }

        @Override
        protected Entity.MovementEmission getMovementEmission() {
            return MovementEmission.NONE;
        }

        @Override
        protected Vec3 getPassengerAttachmentPoint(Entity passenger, net.minecraft.world.entity.EntityDimensions size, float scale) {
            return new Vec3(0, 0.42, 0);
        }

        @Override
        public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
            Vec3 side = Vec3.directionFromRotation(0, getYRot() + 90).scale(1.5);
            for (Vec3 p : new Vec3[]{position().add(side), position().subtract(side)}) {
                BlockPos at = BlockPos.containing(p);
                if (level().getBlockState(at).getCollisionShape(level(), at).isEmpty() && level().getBlockState(at.above()).getCollisionShape(level(), at.above()).isEmpty()) return p;
            }
            return position().add(0, 1.2, 0);
        }

        @Override
        public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
            lx = x;
            ly = y;
            lz = z;
            lyaw = yaw;
            lpitch = pitch;
            this.steps = 3;
        }

        @Override
        public double lerpTargetX() {
            return steps > 0 ? lx : getX();
        }

        @Override
        public double lerpTargetY() {
            return steps > 0 ? ly : getY();
        }

        @Override
        public double lerpTargetZ() {
            return steps > 0 ? lz : getZ();
        }

        @Override
        public float lerpTargetXRot() {
            return steps > 0 ? (float) lpitch : getXRot();
        }

        @Override
        public float lerpTargetYRot() {
            return steps > 0 ? (float) lyaw : getYRot();
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {
            HolderLookup.Provider registries = registryAccess();
            if (track != null) {
                tag.putLong("rail", track.at.asLong());
                tag.putInt("from", track.from.get3DDataValue());
                tag.putDouble("t", track.t);
            }
            tag.put("cargo", cargo.createTag(registries));
            tag.putBoolean("auto", auto);
            tag.putInt("way", way);
            tag.putInt("wait", wait);
            tag.putDouble("speed", speed);
            if (head != null) tag.putUUID("head", head);
            ListTag list = new ListTag();
            cars.forEach(id -> list.add(NbtUtils.createUUID(id)));
            tag.put("cars", list);
        }

        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {
            if (tag.contains("rail")) track = new Track(BlockPos.of(tag.getLong("rail")), Direction.from3DDataValue(tag.getInt("from")), tag.getDouble("t"), 0);
            cargo.fromTag(tag.getList("cargo", Tag.TAG_COMPOUND), registryAccess());
            auto = tag.getBoolean("auto");
            way = tag.getInt("way") < 0 ? -1 : 1;
            wait = tag.getInt("wait");
            speed = tag.getDouble("speed");
            head = tag.hasUUID("head") ? tag.getUUID("head") : null;
            cars.clear();
            for (Tag id : tag.getList("cars", Tag.TAG_INT_ARRAY)) cars.add(NbtUtils.loadUUID(id));
        }
    }

    /** Вагон в руках: головной ставят на рельс, грузовой прицепляют к поезду рядом. */
    public static class Packed extends Item {
        private final boolean engine;

        public Packed(boolean engine, Properties properties) {
            super(properties);
            this.engine = engine;
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            RailShape shape = shape(level, pos);
            if (shape == null) return InteractionResult.PASS;
            if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
            boolean done = false;
            if (engine) {
                // носом туда, куда смотрит игрок
                Track track = new Track(pos, ends(shape)[0].side, 0.5, 0);
                Vec3 look = context.getPlayer() == null ? Vec3.ZERO : context.getPlayer().getLookAngle();
                if (track.place(level)[1].dot(look) < 0) track = new Track(pos, ends(shape)[1].side, 0.5, 0);
                Car car = Mars.ENGINE_CAR.get().create(server);
                if (car != null && level.getEntitiesOfClass(Car.class, new net.minecraft.world.phys.AABB(pos).inflate(0.8)).isEmpty()) {
                    car.set(track);
                    level.addFreshEntity(car);
                    done = true;
                }
            } else {
                Car near = level.getEntitiesOfClass(Car.class, new net.minecraft.world.phys.AABB(pos).inflate(30), car -> car.engine).stream().min(Comparator.comparingDouble(car -> car.distanceToSqr(Vec3.atCenterOf(pos)))).orElse(null);
                done = near != null && near.couple(server);
            }
            if (!done) {
                if (context.getPlayer() != null) context.getPlayer().displayClientMessage(Component.translatable(engine ? "pocketsun.maglev.busy" : "pocketsun.maglev.no_engine"), true);
                return InteractionResult.FAIL;
            }
            level.playSound(null, pos, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 1, 0.7f);
            context.getItemInHand().consume(1, context.getPlayer());
            return InteractionResult.CONSUME;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            for (int k = 1; k <= 2; k++) lines.add(Component.translatable(getDescriptionId() + ".tip" + k).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }
}
