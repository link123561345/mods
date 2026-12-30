package dev.holyalt.pocketsun.mars;

import com.mojang.datafixers.util.Pair;
import dev.holyalt.pocketsun.client.mars.MarsScreens;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class MarsItems {
    public static final int TABLETS = 14;

    public static ItemStack tablet(int number) {
        ItemStack stack = new ItemStack(Mars.TABLET.get());
        stack.set(Mars.TABLET_NUMBER.get(), number);
        return stack;
    }

    public static final int RECORDS = 16;

    public static ItemStack record(int number) {
        ItemStack stack = new ItemStack(Mars.EARTH_RECORD.get());
        stack.set(Mars.RECORD_NUMBER.get(), number);
        return stack;
    }

    /** Запись с Земли из памяти марсохода. */
    public static class EarthRecord extends Item {
        public EarthRecord(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide) MarsScreens.record(stack.getOrDefault(Mars.RECORD_NUMBER.get(), 1));
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("pocketsun.record." + stack.getOrDefault(Mars.RECORD_NUMBER.get(), 1) + ".title").withStyle(ChatFormatting.AQUA));
        }
    }

    /** Находка с описанием. */
    public static class Find extends Item {
        public Find(Properties properties) {
            super(properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }

    /** Кислородный плод: еда и минута воздуха. */
    public static class OxyFruit extends Find {
        public OxyFruit(Properties properties) {
            super(properties);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
            if (!level.isClientSide && entity instanceof Player player) player.setData(Mars.AIR.get(), Math.min(Oxygen.capacity(player), player.getData(Mars.AIR.get()) + 1200));
            return super.finishUsingItem(stack, level, entity);
        }
    }

    /** Гель тихоходки: клетки засыпают и почти не тратят воздух. */
    public static class CryoGel extends Find {
        public CryoGel(Properties properties) {
            super(properties);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
            if (!level.isClientSide && entity instanceof Player player) {
                player.setData(Mars.AIR.get(), Math.min(Oxygen.capacity(player), player.getData(Mars.AIR.get()) + 2400));
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 1200, 1));
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 1200, 0));
            }
            return super.finishUsingItem(stack, level, entity);
        }
    }

    /** Хладагент для скафандра: две минуты защиты на Венере. */
    public static class Coolant extends Find {
        public Coolant(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            int left = player.getData(Mars.SHIELD.get());
            if (level instanceof ServerLevel) {
                if (left > Radiation.FULL - 400) {
                    player.displayClientMessage(Component.translatable("pocketsun.venus.suit.cool"), true);
                    return InteractionResultHolder.fail(stack);
                }
                player.setData(Mars.SHIELD.get(), Math.min(Radiation.FULL, left + 2400));
                player.clearFire();
                player.getCooldowns().addCooldown(this, 30);
                stack.consume(1, player);
                level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7f, 1.4f);
                ((ServerLevel) level).sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1, player.getZ(), 26, 0.4, 0.7, 0.4, 0.03);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    public static class Canister extends Item {
        public Canister(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getData(Mars.AIR.get()) >= Oxygen.capacity(player) - 200) return InteractionResultHolder.pass(stack);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        /** Сколько тиков длится вдох. */
        public static final int BREATH = 44;

        @Override
        public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
            return BREATH;
        }

        @Override
        public net.minecraft.world.item.UseAnim getUseAnimation(ItemStack stack) {
            return net.minecraft.world.item.UseAnim.TOOT_HORN;
        }

        @Override
        public void onUseTick(Level level, net.minecraft.world.entity.LivingEntity entity, ItemStack stack, int left) {
            int t = BREATH - left;
            if (level.isClientSide) {
                if (t < 9 || t % 3 != 0) return;
                // струйка от вентиля к шлему
                var look = entity.getViewVector(1);
                level.addParticle(net.minecraft.core.particles.ParticleTypes.WHITE_SMOKE, entity.getX() + look.x * 0.8, entity.getEyeY() - 0.45, entity.getZ() + look.z * 0.8, -look.x * 0.03, 0.03, -look.z * 0.03);
                return;
            }
            if (t == 7) level.playSound(null, entity.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.6f, 1.9f);
            if (t == 9 || t == 24) level.playSound(null, entity.blockPosition(), SoundEvents.BREEZE_INHALE, SoundSource.PLAYERS, 0.8f, 1.25f);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
            if (!level.isClientSide && entity instanceof Player player) {
                player.setData(Mars.AIR.get(), Math.min(Oxygen.capacity(player), player.getData(Mars.AIR.get()) + 3600));
                level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.6f, 1.9f);
                player.getCooldowns().addCooldown(this, 10);
                stack.consume(1, player);
            }
            return stack;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.oxygen_canister.tip").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Сторона света, в которой лежит точка. */
    static Component side(Player player, BlockPos to) {
        double x = to.getX() - player.getX(), z = to.getZ() - player.getZ();
        return Component.translatable("pocketsun.side." + Scanner.SIDES[Mth.floor(Mth.positiveModulo(Math.toDegrees(Math.atan2(-x, z)) + 22.5, 360) / 45) % 8]);
    }

    /** Ищет ближайшую базу предшественников. */
    public static class Scanner extends Item {
        private static final String[] SIDES = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};

        public Scanner(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level instanceof ServerLevel server) {
                player.getCooldowns().addCooldown(this, 60);
                if (Venus.here(level)) {
                    // на Венере искать некого: сканер показывает вход в трубку и вулкан
                    int[] hole = Tubes.entrance(server, player.blockPosition());
                    if (hole == null) player.displayClientMessage(Component.translatable("pocketsun.scanner.none"), true);
                    else {
                        BlockPos at = new BlockPos(hole[0], player.getBlockY(), hole[1]);
                        player.displayClientMessage(Component.translatable("pocketsun.scanner.tube", (int) Math.sqrt(at.distSqr(player.blockPosition())), side(player, at)), true);
                    }
                    double[] cone = VenusShape.nearest(Venus.field(server), player.getX(), player.getZ(), 900);
                    if (cone != null) {
                        BlockPos at = BlockPos.containing(cone[0], player.getY(), cone[1]);
                        player.sendSystemMessage(Component.translatable("pocketsun.scanner.volcano", (int) Math.sqrt(at.distSqr(player.blockPosition())), side(player, at)));
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1, hole == null ? 0.6f : 1.6f);
                    return InteractionResultHolder.sidedSuccess(stack, false);
                }
                if (Mercury.here(level)) {
                    // на Меркурии сканер ведёт к ближайшему спуску в ядро
                    double[] hole = MercuryShape.nearest(Mercury.field(server), player.getX(), player.getZ(), 900);
                    if (hole == null) player.displayClientMessage(Component.translatable("pocketsun.scanner.none"), true);
                    else {
                        BlockPos at = BlockPos.containing(hole[0], player.getY(), hole[1]);
                        player.displayClientMessage(Component.translatable("pocketsun.scanner.core", (int) Math.sqrt(at.distSqr(player.blockPosition())), side(player, at)), true);
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1, hole == null ? 0.6f : 1.6f);
                    return InteractionResultHolder.sidedSuccess(stack, false);
                }
                if (Galilean.world(level) == MoonShape.TITAN) {
                    // на Титане сканер ведёт к колодцу в коре
                    int[] hole = TitanLife.entrance(Galilean.field(server), player.getX(), player.getZ());
                    BlockPos at = new BlockPos(hole[0], player.getBlockY(), hole[1]);
                    player.displayClientMessage(Component.translatable("pocketsun.scanner.well", (int) Math.sqrt(at.distSqr(player.blockPosition())), side(player, at)), true);
                    level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1, 1.6f);
                    return InteractionResultHolder.sidedSuccess(stack, false);
                }
                BlockPos found = level.dimension() == Mars.LEVEL ? server.findNearestMapStructure(player.isShiftKeyDown() ? Mars.RUINS : Mars.BASES, player.blockPosition(), 40, false) : null;
                if (found == null) {
                    player.displayClientMessage(Component.translatable("pocketsun.scanner.none"), true);
                } else {
                    double dx = found.getX() - player.getX(), dz = found.getZ() - player.getZ();
                    int distance = (int) Math.sqrt(dx * dx + dz * dz);
                    int side = Mth.floor(Mth.positiveModulo(Math.toDegrees(Math.atan2(-dx, dz)) + 22.5, 360) / 45) % 8;
                    player.displayClientMessage(distance < 24 ? Component.translatable("pocketsun.scanner.here")
                            : Component.translatable("pocketsun.scanner.found", distance, Component.translatable("pocketsun.side." + SIDES[side])), true);
                }
                // к тем, кто стучит подо льдом, а потом к их посёлку
                MarsData data = MarsData.get(server.getServer());
                if (level.dimension() == Mars.LEVEL && data.wake == Awake.KNOCK) {
                    BlockPos crypt = Awake.findCrypt(server, player.blockPosition());
                    if (crypt != null) player.sendSystemMessage(Component.translatable("pocketsun.wake.crypt", (int) Math.hypot(crypt.getX() - player.getX(), crypt.getZ() - player.getZ()), side(player, crypt)));
                } else if (level.dimension() == Mars.LEVEL && data.wake == Awake.SETTLED && data.village != null) player.sendSystemMessage(Awake.where(player, data));
                // второй строкой - направление на вулкан
                BlockPos fire = level.dimension() == Mars.LEVEL ? Volcano.nearest(server, player.blockPosition()) : null;
                if (fire != null) {
                    double vx = fire.getX() - player.getX(), vz = fire.getZ() - player.getZ();
                    player.sendSystemMessage(Component.translatable("pocketsun.scanner.volcano", (int) Math.sqrt(vx * vx + vz * vz), Component.translatable("pocketsun.side." + SIDES[Mth.floor(Mth.positiveModulo(Math.toDegrees(Math.atan2(-vx, vz)) + 22.5, 360) / 45) % 8])));
                }
                level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1, found == null ? 0.6f : 1.6f);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.signal_scanner.tip").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("item.pocketsun.signal_scanner.tip2").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    /** Справочник колониста: что делать и в каком порядке. */
    public static class Guide extends Item {
        public Guide(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (level.isClientSide) MarsScreens.guide();
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.colonist_guide.tip").withStyle(ChatFormatting.GRAY));
        }
    }

    public static class Tablet extends Item {
        public Tablet(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide) MarsScreens.tablet(stack.getOrDefault(Mars.TABLET_NUMBER.get(), 1));
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.pocketsun.martian_tablet.number", stack.getOrDefault(Mars.TABLET_NUMBER.get(), 1), TABLETS).withStyle(ChatFormatting.AQUA));
        }
    }
}
