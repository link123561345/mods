package dev.holyalt.pocketsun.mars;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Инструменты и мечи третьего уровня: из тугоплавкого сплава, рения и висмута. */
@EventBusSubscriber(modid = "pocketsun")
public final class Gear {
    private static final Tier HOT = new SimpleTier(wrong(4), 4600, 13, 6, 16, () -> Ingredient.of(Mars.REFRACTORY.get()));
    private static final Tier SOLAR = new SimpleTier(wrong(5), 6800, 15, 7.5f, 20, () -> Ingredient.of(Mars.SOLAR_STEEL.get()));
    private static final Tier ABYSSAL = new SimpleTier(wrong(9), 30000, 38, 19.5f, 36, () -> Ingredient.of(Mars.ABYSSAL.get()));
    private static final Tier CAELIAN = new SimpleTier(wrong(8), 20000, 30, 15.5f, 32, () -> Ingredient.of(Mars.SKYSTEEL.get()));
    private static final Tier KRONIAN = new SimpleTier(wrong(7), 14000, 24, 12.5f, 28, () -> Ingredient.of(Mars.RINGSTEEL.get()));
    private static final Tier JOVIAN = new SimpleTier(wrong(6), 9800, 18, 9.5f, 24, () -> Ingredient.of(Mars.GALILEAN.get()));
    private static final Tier SHARP = new SimpleTier(wrong(3), 2600, 10, 4, 24, () -> Ingredient.of(Mars.BISMUTH.get()));
    private static final Tier HEAVY = new SimpleTier(wrong(4), 6400, 8, 5, 10, () -> Ingredient.of(Mars.RHENIUM.get()));
    /** Грань, по которой игрок бьёт: по ней ложится квадрат молота. */
    private static final Map<Player, Direction> FACES = new WeakHashMap<>();
    private static boolean busy;

    /** Что инструменту этого уровня ещё не по зубам: титан, фобосит, вольфрам, тугоплавкий сплав, солнечная сталь. */
    static TagKey<Block> wrong(int level) {
        return TagKey.create(Registries.BLOCK, Mars.id("incorrect_for_tier_" + level));
    }

    /** Набор, которым на кузнечном столе улучшают инструмент прошлого уровня: чары остаются. */
    private static void upgrade(DeferredRegister.Items items, String name) {
        items.register(name + "_upgrade", () -> new Item(new Item.Properties().stacksTo(16)) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
                tip(stack, lines);
            }
        });
    }

    private static Item.Properties hot() {
        return new Item.Properties().fireResistant().rarity(Rarity.RARE);
    }

    private static void tip(ItemStack stack, List<Component> lines) {
        lines.add(Component.translatable(stack.getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    static void register(DeferredRegister.Items items) {
        items.register("refractory_pickaxe", () -> new PickaxeItem(HOT, hot().attributes(PickaxeItem.createAttributes(HOT, 1, -2.8f))) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
                tip(stack, lines);
            }
        });
        items.register("refractory_axe", () -> new AxeItem(HOT, hot().attributes(AxeItem.createAttributes(HOT, 5, -3))));
        items.register("refractory_shovel", () -> new ShovelItem(HOT, hot().attributes(ShovelItem.createAttributes(HOT, 1.5f, -3))));
        items.register("refractory_sword", () -> new Blade(HOT, hot().attributes(SwordItem.createAttributes(HOT, 3, -2.4f)), true));
        items.register("solar_pickaxe", () -> new Vein(SOLAR, 12, hot().rarity(Rarity.EPIC).attributes(PickaxeItem.createAttributes(SOLAR, 1, -2.8f))));
        items.register("solar_axe", () -> new AxeItem(SOLAR, hot().rarity(Rarity.EPIC).attributes(AxeItem.createAttributes(SOLAR, 5, -3))));
        items.register("solar_shovel", () -> new ShovelItem(SOLAR, hot().rarity(Rarity.EPIC).attributes(ShovelItem.createAttributes(SOLAR, 1.5f, -3))));
        items.register("solar_sword", () -> new Blade(SOLAR, hot().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(SOLAR, 3, -2.2f)), true));
        items.register("jovian_pickaxe", () -> new Vein(JOVIAN, 28, hot().rarity(Rarity.EPIC).attributes(PickaxeItem.createAttributes(JOVIAN, 1, -2.8f))));
        items.register("jovian_axe", () -> new AxeItem(JOVIAN, hot().rarity(Rarity.EPIC).attributes(AxeItem.createAttributes(JOVIAN, 5, -3))));
        items.register("jovian_shovel", () -> new ShovelItem(JOVIAN, hot().rarity(Rarity.EPIC).attributes(ShovelItem.createAttributes(JOVIAN, 1.5f, -3))));
        items.register("jovian_sword", () -> new Blade(JOVIAN, hot().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(JOVIAN, 3, -2.1f)), true));
        items.register("kronian_pickaxe", () -> new Vein(KRONIAN, 48, hot().rarity(Rarity.EPIC).attributes(PickaxeItem.createAttributes(KRONIAN, 1, -2.8f))));
        items.register("kronian_axe", () -> new AxeItem(KRONIAN, hot().rarity(Rarity.EPIC).attributes(AxeItem.createAttributes(KRONIAN, 5, -2.9f))));
        items.register("kronian_shovel", () -> new ShovelItem(KRONIAN, hot().rarity(Rarity.EPIC).attributes(ShovelItem.createAttributes(KRONIAN, 1.5f, -3))));
        items.register("kronian_sword", () -> new Blade(KRONIAN, hot().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(KRONIAN, 3, -2.0f)), true));
        items.register("caelian_pickaxe", () -> new Vein(CAELIAN, 64, hot().rarity(Rarity.EPIC).attributes(PickaxeItem.createAttributes(CAELIAN, 1, -2.8f))));
        items.register("caelian_axe", () -> new AxeItem(CAELIAN, hot().rarity(Rarity.EPIC).attributes(AxeItem.createAttributes(CAELIAN, 5, -2.9f))));
        items.register("caelian_shovel", () -> new ShovelItem(CAELIAN, hot().rarity(Rarity.EPIC).attributes(ShovelItem.createAttributes(CAELIAN, 1.5f, -3))));
        items.register("caelian_sword", () -> new Blade(CAELIAN, hot().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(CAELIAN, 3, -1.9f)), true));
        items.register("abyssal_pickaxe", () -> new Vein(ABYSSAL, 96, hot().rarity(Rarity.EPIC).attributes(PickaxeItem.createAttributes(ABYSSAL, 1, -2.8f))));
        items.register("abyssal_axe", () -> new AxeItem(ABYSSAL, hot().rarity(Rarity.EPIC).attributes(AxeItem.createAttributes(ABYSSAL, 5, -2.8f))));
        items.register("abyssal_shovel", () -> new ShovelItem(ABYSSAL, hot().rarity(Rarity.EPIC).attributes(ShovelItem.createAttributes(ABYSSAL, 1.5f, -3))));
        items.register("abyssal_sword", () -> new Blade(ABYSSAL, hot().rarity(Rarity.EPIC).attributes(SwordItem.createAttributes(ABYSSAL, 3, -1.8f)), true));
        for (String name : List.of("phobosite", "tungsten", "refractory", "solar", "jovian", "kronian", "caelian", "abyssal")) upgrade(items, name);
        items.register("bismuth_sabre", () -> new Blade(SHARP, hot().attributes(SwordItem.createAttributes(SHARP, 2, -1.7f)), false));
        items.register("rhenium_hammer", () -> new Hammer(hot().attributes(PickaxeItem.createAttributes(HEAVY, 5, -3.2f))));
    }

    /** Кирка плавит руду на месте; если красться, добыча остаётся сырой. */
    @SubscribeEvent
    public static void smelt(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player) || player.isShiftKeyDown() || !List.of(Mars.id("refractory_pickaxe"), Mars.id("solar_pickaxe"), Mars.id("jovian_pickaxe"), Mars.id("kronian_pickaxe"), Mars.id("caelian_pickaxe"), Mars.id("abyssal_pickaxe")).contains(BuiltInRegistries.ITEM.getKey(event.getTool().getItem()))) return;
        ServerLevel level = event.getLevel();
        boolean any = false;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack raw = drop.getItem();
            var input = new SingleRecipeInput(raw);
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level).orElse(null);
            if (recipe == null) continue;
            ItemStack made = recipe.value().assemble(input, level.registryAccess());
            // песок в стекло и брёвна в уголь не переводим: только металл
            if (made.isEmpty() || !BuiltInRegistries.ITEM.getKey(made.getItem()).getPath().endsWith("_ingot")) continue;
            made.setCount(Math.min(made.getMaxStackSize(), made.getCount() * raw.getCount()));
            drop.setItem(made);
            any = true;
        }
        BlockPos at = event.getPos();
        if (any) level.sendParticles(ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 8, 0.25, 0.25, 0.25, 0.02);
    }

    /** Раскалённый меч поджигает, висмутовая сабля передаёт удар соседям. */
    static class Blade extends SwordItem {
        private final boolean fire;

        Blade(Tier tier, Properties properties, boolean fire) {
            super(tier, properties);
            this.fire = fire;
        }

        @Override
        public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            super.postHurtEnemy(stack, target, attacker);
            if (!(attacker.level() instanceof ServerLevel level)) return;
            if (fire) {
                target.igniteForSeconds(6);
                level.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY(0.6), target.getZ(), 5, 0.2, 0.3, 0.2, 0);
                return;
            }
            // цепочка: до трёх врагов рядом, каждый получает меньше предыдущего
            float power = 5;
            LivingEntity from = target;
            java.util.Set<LivingEntity> hit = new java.util.HashSet<>(List.of(target, attacker));
            for (int i = 0; i < 3; i++) {
                LivingEntity next = level.getNearestEntity(level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(4.5), e -> e instanceof Enemy && e.isAlive() && !hit.contains(e)),
                        net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().ignoreInvisibilityTesting(), null, from.getX(), from.getY(), from.getZ());
                if (next == null) break;
                hit.add(next);
                for (int k = 0; k <= 8; k++) {
                    var at = from.position().add(0, from.getBbHeight() * 0.6, 0).lerp(next.position().add(0, next.getBbHeight() * 0.6, 0), k / 8.0);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
                }
                next.hurt(attacker instanceof Player player ? level.damageSources().playerAttack(player) : level.damageSources().mobAttack(attacker), power);
                power *= 0.7f;
                from = next;
            }
            if (from != target) level.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1, 1.6f);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            tip(stack, lines);
        }
    }

    /** Кирка из солнечной стали выбирает всю жилу, до двенадцати блоков, из галилеева сплава до двадцати восьми. Если красться, ломает один. */
    static class Vein extends PickaxeItem {
        private final int most;

        Vein(Tier tier, int most, Properties properties) {
            super(tier, properties);
            this.most = most;
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
            boolean done = super.mineBlock(stack, level, state, pos, miner);
            if (busy || !(miner instanceof ServerPlayer player) || player.isShiftKeyDown() || !state.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) return done;
            busy = true;
            try {
                java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>(List.of(pos.immutable()));
                for (int left = most - 1; left > 0 && !queue.isEmpty(); ) {
                    BlockPos from = queue.poll();
                    for (BlockPos at : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
                        if (left <= 0 || stack.isEmpty() || !level.getBlockState(at).is(state.getBlock())) continue;
                        BlockPos next = at.immutable();
                        if (!player.gameMode.destroyBlock(next)) continue;
                        queue.add(next);
                        left--;
                    }
                }
            } finally {
                busy = false;
            }
            return done;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            tip(stack, lines);
        }
    }

    @SubscribeEvent
    public static void face(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getLevel().isClientSide && event.getFace() != null) FACES.put(event.getEntity(), event.getFace());
    }

    /** Молот: квадрат три на три. Если красться, ломает один блок. */
    static class Hammer extends PickaxeItem {
        Hammer(Properties properties) {
            super(HEAVY, properties);
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
            boolean done = super.mineBlock(stack, level, state, pos, miner);
            if (busy || !(miner instanceof ServerPlayer player) || player.isShiftKeyDown() || !isCorrectToolForDrops(stack, state)) return done;
            Direction.Axis axis = FACES.getOrDefault(player, Direction.UP).getAxis();
            float hard = state.getDestroySpeed(level, pos);
            busy = true;
            try {
                for (BlockPos at : BlockPos.betweenClosed(pos.offset(axis == Direction.Axis.X ? 0 : -1, axis == Direction.Axis.Y ? 0 : -1, axis == Direction.Axis.Z ? 0 : -1), pos.offset(axis == Direction.Axis.X ? 0 : 1, axis == Direction.Axis.Y ? 0 : 1, axis == Direction.Axis.Z ? 0 : 1))) {
                    if (at.equals(pos) || stack.isEmpty()) continue;
                    BlockState other = level.getBlockState(at);
                    float speed = other.getDestroySpeed(level, at);
                    // заметно более прочное и всё, что с содержимым, молот не задевает
                    if (other.isAir() || speed < 0 || speed > hard + 3 || other.hasBlockEntity() || !isCorrectToolForDrops(stack, other)) continue;
                    player.gameMode.destroyBlock(at.immutable());
                }
            } finally {
                busy = false;
            }
            return done;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            tip(stack, lines);
        }
    }

    private Gear() {
    }
}
