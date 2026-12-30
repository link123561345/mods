package dev.holyalt.pocketsun.mars;

import dev.holyalt.pocketsun.mixin.FloatAccessor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Реактивный ранец. Пристёгивается к любому нагруднику, поэтому скафандр снимать не нужно.
 * Летает на том, чем заправлен: чем лучше топливо, тем сильнее тяга и дольше полёт.
 */
@EventBusSubscriber(modid = "pocketsun")
public final class Jetpack {
    /** Сколько тиков даёт одна штука, прибавка скорости за тик, предел подъёма, рывок вперёд, цвет пламени. */
    public enum Fuel {
        COAL(120, 0.035f, 0.24f, 0.004f, 0xFF8A3C), METHANE(280, 0.05f, 0.38f, 0.012f, 0x5CA8FF), HELIUM(440, 0.065f, 0.50f, 0.020f, 0x9CF4FF), CRYSTAL(1200, 0.08f, 0.66f, 0.032f, 0xFF7CDC), EMBER(1800, 0.10f, 0.88f, 0.046f, 0xFFC850), PLASMA(3000, 0.12f, 1.05f, 0.060f, 0xC79CFF);

        public final int ticks, tone;
        public final float push, rise, side;

        Fuel(int ticks, float push, float rise, float side, int tone) {
            this.ticks = ticks;
            this.push = push;
            this.rise = rise;
            this.side = side;
            this.tone = tone;
        }

        public Component title() {
            return Component.translatable("pocketsun.jet.fuel." + ordinal());
        }

        static Fuel of(ItemStack stack) {
            return stack.is(Items.COAL) || stack.is(Items.CHARCOAL) ? COAL : stack.is(Mars.METHANE_CELL.get()) ? METHANE : stack.is(Mars.FUEL_CELL.get()) ? HELIUM : stack.is(Mars.CRYSTAL_ROD.get()) ? CRYSTAL : stack.is(Mars.EMBER_ROD.get()) ? EMBER : stack.is(Mars.PLASMA_ROD.get()) ? PLASMA : null;
        }
    }

    /** Бак по уровням в тиках: от трёх минут полёта до двенадцати. */
    private static final int[] TANKS = {3600, 6000, 9600, 14400};
    /** Во сколько раз сильнее тяга, быстрее подъём и рывок и во сколько раз медленнее тратится топливо. */
    private static final float[] PUSH = {1, 1.25f, 1.5f, 1.9f}, RISE = {1, 1.25f, 1.55f, 2.0f}, SIDE = {1, 1.4f, 1.9f, 2.6f}, SAVE = {1, 1.25f, 1.6f, 2.4f};
    /** В одном числе лежит всё: уровень ранца, остаток и вид топлива. */
    private static final int GRADE = 1000000;

    public static int grade(ItemStack stack) {
        return stack.getItem() instanceof Pack pack ? pack.grade : Math.min(4, stack.getOrDefault(Mars.JET.get(), 0) / GRADE + 1);
    }

    public static int tank(ItemStack stack) {
        return TANKS[grade(stack) - 1];
    }

    public static float push(ItemStack stack) {
        return fuel(stack).push * PUSH[grade(stack) - 1];
    }

    public static float rise(ItemStack stack) {
        return fuel(stack).rise * RISE[grade(stack) - 1];
    }

    public static float side(ItemStack stack) {
        return fuel(stack).side * SIDE[grade(stack) - 1];
    }

    static ItemStack pack(int grade) {
        return new ItemStack(grade < 2 ? Mars.JETPACK.get() : Mars.JETPACKS.get(Math.min(4, grade) - 2).get());
    }

    /** Картинка ранца этого уровня для прибора на экране. */
    public static ItemStack icon(ItemStack worn) {
        return pack(grade(worn));
    }
    /** 1 - подъём, 2 - зависание. Клиент напоминает о себе каждые десять тиков. */
    private static final Map<UUID, int[]> BURN = new HashMap<>();

    public static ItemStack worn(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        return chest.has(Mars.JET.get()) ? chest : ItemStack.EMPTY;
    }

    public static int left(ItemStack stack) {
        return stack.getOrDefault(Mars.JET.get(), 0) % GRADE / 10;
    }

    public static Fuel fuel(ItemStack stack) {
        return Fuel.values()[Math.min(Fuel.values().length - 1, stack.getOrDefault(Mars.JET.get(), 0) % 10)];
    }

    private static void fill(ItemStack stack, Fuel fuel, int ticks) {
        stack.set(Mars.JET.get(), (grade(stack) - 1) * GRADE + Math.max(0, Math.min(tank(stack), ticks)) * 10 + fuel.ordinal());
    }

    /** Строка о топливе для подсказок. */
    public static Component state(ItemStack stack) {
        int left = left(stack);
        return left == 0 ? Component.translatable("pocketsun.jet.empty").withStyle(ChatFormatting.RED)
                : Component.translatable("pocketsun.jet.left", fuel(stack).title(), String.format("%d:%02d", left / 1200, left / 20 % 60)).withStyle(style -> style.withColor(fuel(stack).tone));
    }

    // ------------------------------------------------------------------ предмет

    public static class Pack extends Item {
        final int grade;

        Pack(int grade, Properties properties) {
            super(properties);
            this.grade = grade;
        }

        /** Пристёгивает ранец к надетому нагруднику. */
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack pack = player.getItemInHand(hand), chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!(chest.getItem() instanceof ArmorItem) || chest.has(Mars.JET.get())) {
                if (!level.isClientSide) player.displayClientMessage(Component.translatable(chest.has(Mars.JET.get()) ? "pocketsun.jet.already" : "pocketsun.jet.chest"), true);
                return InteractionResultHolder.fail(pack);
            }
            if (player instanceof ServerPlayer server) {
                chest.set(Mars.JET.get(), (grade - 1) * GRADE + pack.getOrDefault(Mars.JET.get(), 0) % GRADE);
                pack.shrink(1);
                level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE.value(), SoundSource.PLAYERS, 1, 0.8f);
                player.displayClientMessage(Component.translatable("pocketsun.jet.on"), true);
                MarsEvents.award(server, "jetpack");
            }
            return InteractionResultHolder.sidedSuccess(pack, level.isClientSide);
        }

        @Override
        public boolean isBarVisible(ItemStack stack) {
            return left(stack) > 0;
        }

        @Override
        public int getBarWidth(ItemStack stack) {
            return Math.max(1, 13 * left(stack) / tank(stack));
        }

        @Override
        public int getBarColor(ItemStack stack) {
            return fuel(stack).tone;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(state(stack));
            lines.add(Component.translatable("item.pocketsun.jetpack.tip").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("pocketsun.jet.grade", grade, tank(stack) / 1200, Math.round(RISE[grade - 1] * 100), Math.round(SIDE[grade - 1] * 100)).withStyle(ChatFormatting.GOLD));
            if (grade > 2) lines.add(Component.translatable("pocketsun.jet.soft").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    // ------------------------------------------------------------------ заправка и снятие

    /** Топливо в руке заправляет надетый ранец; нагрудник в руке, если красться, отдаёт ранец обратно. */
    @SubscribeEvent
    public static void click(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (held.has(Mars.JET.get()) && held.getItem() instanceof ArmorItem && player.isSecondaryUseActive()) {
            if (!event.getLevel().isClientSide) {
                ItemStack pack = pack(grade(held));
                pack.set(Mars.JET.get(), held.getOrDefault(Mars.JET.get(), 0));
                held.remove(Mars.JET.get());
                if (!player.getInventory().add(pack)) player.drop(pack, false);
                player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 1, 1.1f);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        Fuel fuel = Fuel.of(held);
        ItemStack worn = worn(player);
        if (fuel == null || worn.isEmpty() || player.isPassenger()) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (event.getLevel().isClientSide) return;
        int left = left(worn);
        if (left > 0 && fuel(worn) != fuel) {
            // разное топливо не смешивают: старое можно только слить
            if (!player.isSecondaryUseActive()) {
                player.displayClientMessage(Component.translatable("pocketsun.jet.other", fuel(worn).title()), true);
                return;
            }
            left = 0;
        }
        if (left + fuel.ticks / 3 > tank(worn)) {
            player.displayClientMessage(Component.translatable("pocketsun.jet.full"), true);
            return;
        }
        // одно нажатие - одна штука, а если красться, то полный бак
        do {
            left += fuel.ticks;
            held.consume(1, player);
        } while (player.isSecondaryUseActive() && !held.isEmpty() && left + fuel.ticks / 3 <= tank(worn));
        fill(worn, fuel, left);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8f, 0.7f);
        player.displayClientMessage(state(worn), true);
    }

    // ------------------------------------------------------------------ полёт

    /** Клиент нажал или отпустил прыжок. */
    static void key(ServerPlayer player, int mode) {
        int[] now = BURN.get(player.getUUID());
        if (mode > 0 && !able(player)) mode = 0;
        if (mode == 0) {
            if (now != null) stop(player);
            return;
        }
        if (now == null) BURN.put(player.getUUID(), now = new int[]{0, 0, 0});
        if (now[0] != mode) tell(player, mode);
        now[0] = mode;
        now[1] = 0;
    }

    private static boolean able(ServerPlayer player) {
        ItemStack worn = worn(player);
        return !worn.isEmpty() && left(worn) > 0 && player.isAlive() && !player.isSpectator() && !player.isPassenger() && !player.isSleeping();
    }

    private static void tell(ServerPlayer player, int mode) {
        PacketDistributor.sendToPlayersTrackingEntity(player, new MarsNetwork.Jet(player.getId(), mode));
    }

    private static void stop(ServerPlayer player) {
        if (BURN.remove(player.getUUID()) != null) tell(player, 0);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // третий ранец и выше сам гасит падение, пока в баке что-то есть
        if (player.fallDistance > 3) {
            ItemStack back = worn(player);
            if (!back.isEmpty() && grade(back) > 2 && left(back) > 0) player.resetFallDistance();
        }
        int[] now = BURN.get(player.getUUID());
        if (now == null) return;
        if (++now[1] > 30 || !able(player)) {
            stop(player);
            return;
        }
        player.resetFallDistance();
        // сервер не должен принять полёт за жульничество
        if (player.connection instanceof FloatAccessor counter) counter.pocketsun$floating(0);
        // зависание вдвое экономнее; бак в предмете меняем раз в десять тиков, чтобы не слать его каждый тик
        now[2] += now[0] == 2 ? 1 : 2;
        if (player.isCreative()) now[2] = 0;
        ItemStack worn = worn(player);
        int step = Math.round(20 * SAVE[grade(worn) - 1]);
        if (now[2] < step) return;
        now[2] -= step;
        Fuel fuel = fuel(worn);
        int left = left(worn) - 10;
        if (left <= 0) {
            // такое же топливо из рюкзака подаётся само
            for (ItemStack spare : player.getInventory().items) if (Fuel.of(spare) == fuel) {
                spare.shrink(1);
                left = fuel.ticks;
                player.level().playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.5f, 0.9f);
                break;
            }
        }
        fill(worn, fuel, left);
        if (left <= 0) {
            stop(player);
            player.displayClientMessage(Component.translatable("pocketsun.jet.dry"), true);
            player.serverLevel().sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 0.8, player.getZ(), 10, 0.3, 0.2, 0.3, 0.01);
        }
    }

    /** Кто подошёл посмотреть на летящего, сразу видит пламя. */
    @SubscribeEvent
    public static void seen(PlayerEvent.StartTracking event) {
        int[] now = BURN.get(event.getTarget().getUUID());
        if (now != null && event.getEntity() instanceof ServerPlayer watcher) PacketDistributor.sendToPlayer(watcher, new MarsNetwork.Jet(event.getTarget().getId(), now[0]));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        BURN.remove(event.getEntity().getUUID());
    }

    private Jetpack() {
    }
}
