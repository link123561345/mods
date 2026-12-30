package dev.holyalt.pocketsun.mars;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Карманные приборы из редких металлов: лежат в инвентаре, включаются правой кнопкой. */
public class Gadget extends Item {
    public enum Kind {
        /** Магнит притягивает предметы, визор видит в темноте, стабилизатор гасит падение, аптечка лечит один раз. */
        MAGNET, VISOR, FALL, MEDKIT
    }

    private final Kind kind;

    public Gadget(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    private static boolean on(ItemStack stack) {
        return stack.getOrDefault(Mars.ACTIVE.get(), false);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return on(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (kind == Kind.MEDKIT) {
            if (player.getHealth() >= player.getMaxHealth()) return InteractionResultHolder.pass(stack);
            if (!level.isClientSide) {
                player.heal(14);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
                player.getCooldowns().addCooldown(this, 300);
                stack.consume(1, player);
                level.playSound(null, player.blockPosition(), SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide) {
            boolean now = !on(stack);
            stack.set(Mars.ACTIVE.get(), now);
            if (!now && kind == Kind.VISOR) player.removeEffect(MobEffects.NIGHT_VISION);
            level.playSound(null, player.blockPosition(), now ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.5f, 1.8f);
            player.displayClientMessage(Component.translatable(now ? "pocketsun.gadget.on" : "pocketsun.gadget.off", stack.getHoverName()), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean held) {
        if (!(entity instanceof ServerPlayer player) || !on(stack) || player.isSpectator()) return;
        if (kind == Kind.VISOR && player.tickCount % 40 == 0) player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, false, false, false));
        else if (kind == Kind.FALL && player.fallDistance > 3) player.fallDistance = 3;
        else if (kind == Kind.MAGNET && player.tickCount % 2 == 0 && !player.isSecondaryUseActive()) {
            Vec3 to = player.position().add(0, 0.6, 0);
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(9), e -> !e.hasPickUpDelay())) {
                Vec3 way = to.subtract(item.position());
                item.setDeltaMovement(item.getDeltaMovement().scale(0.6).add(way.normalize().scale(0.32)));
                item.hurtMarked = true;
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack from, ItemStack to, boolean slotChanged) {
        return slotChanged || !from.is(to.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
    }
}
