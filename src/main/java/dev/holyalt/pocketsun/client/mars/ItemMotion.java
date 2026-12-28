package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.MarsItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Движения предметов в руке: вдох из баллона, чтение записей, поиск сигнала. */
final class ItemMotion {
    private static float reading, readingOld, scan, scanOld;

    /** Экран с записью открыт: предмет подносят к глазам. */
    static void tick(Minecraft mc) {
        readingOld = reading;
        scanOld = scan;
        boolean open = mc.screen instanceof MarsScreens.Held;
        reading += ((open ? 1 : 0) - reading) * 0.35f;
        boolean busy = mc.player != null && mc.player.getCooldowns().isOnCooldown(Mars.SCANNER.get());
        scan += ((busy ? 1 : 0) - scan) * 0.25f;
    }

    private static float ease(float v) {
        v = Mth.clamp(v, 0, 1);
        return v * v * (3 - 2 * v);
    }

    static float drained(ItemStack stack, LivingEntity entity) {
        if (entity == null || !entity.isUsingItem() || entity.getUseItem() != stack) return 0;
        return Mth.clamp((entity.getTicksUsingItem() - 8f) / (MarsItems.Canister.BREATH - 10f), 0, 1);
    }

    static void properties() {
        ItemProperties.register(Mars.CANISTER.get(), Mars.id("drained"), (stack, level, entity, seed) -> drained(stack, entity));
    }

    static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(new Base() {
            @Override
            void move(PoseStack pose, LocalPlayer player, int side, ItemStack stack, float partial) {
                if (!player.isUsingItem() || player.getUseItem() != stack) return;
                float t = player.getTicksUsingItem() + partial, total = MarsItems.Canister.BREATH;
                // поднести к шлему, повернуть вентиль, дышать, опустить
                float up = ease(t / 7) * ease((total - t) / 5), twist = ease((t - 6) / 5);
                float breath = up * Mth.sin((t - 8) * 0.42f) * (t > 8 ? 1 : 0);
                pose.translate(side * -0.36f * up, 0.24f * up + breath * 0.018f, -0.02f * up + breath * 0.03f);
                pose.mulPose(Axis.YP.rotationDegrees(side * (-70 * twist * up)));
                pose.mulPose(Axis.XP.rotationDegrees(-18 * up + breath * 2.5f));
                pose.mulPose(Axis.ZP.rotationDegrees(side * (26 * up + Mth.sin(t * 1.9f) * 1.4f * up)));
            }
        }, Mars.CANISTER.get());
        event.registerItem(new Base() {
            @Override
            void move(PoseStack pose, LocalPlayer player, int side, ItemStack stack, float partial) {
                float k = ease(Mth.lerp(partial, readingOld, reading));
                pose.translate(side * -0.5f * k, 0.26f * k, 0.10f * k);
                pose.mulPose(Axis.YP.rotationDegrees(side * 12 * k));
                pose.mulPose(Axis.XP.rotationDegrees(14 * k));
                float idle = Mth.sin((player.tickCount + partial) * 0.06f);
                pose.translate(0, idle * 0.006f, 0);
            }
        }, Mars.GUIDE.get(), Mars.TABLET.get(), Mars.EARTH_RECORD.get());
        event.registerItem(new Base() {
            @Override
            void move(PoseStack pose, LocalPlayer player, int side, ItemStack stack, float partial) {
                // медленно ведёт антенной из стороны в сторону
                float k = ease(Mth.lerp(partial, scanOld, scan)), t = player.tickCount + partial;
                pose.translate(side * -0.22f * k, 0.12f * k, -0.05f * k);
                pose.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.16f) * 24 * k));
                pose.mulPose(Axis.XP.rotationDegrees(-8 * k + Mth.sin(t * 0.9f) * 1.2f * k));
            }
        }, Mars.SCANNER.get());
        event.registerItem(new Base() {
            @Override
            void move(PoseStack pose, LocalPlayer player, int side, ItemStack stack, float partial) {
                // легче воздуха: парит над ладонью и поворачивается
                float t = player.tickCount + partial;
                pose.translate(0, 0.05f + Mth.sin(t * 0.09f) * 0.025f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.045f) * 28));
            }
        }, Mars.STAR_SHARD.get(), Mars.HELIUM_CRYSTAL.get(), Mars.DATA_CRYSTAL.get(), Mars.NAVIGATION_CORE.get(), Mars.SUN_IDOL.get(), Mars.BREATH_AMULET.get());
        event.registerItem(new Base() {
            @Override
            void move(PoseStack pose, LocalPlayer player, int side, ItemStack stack, float partial) {
                // тяжёлый замах: короткий отвод назад, быстрый удар, мягкий возврат
                float hit = player.getAttackAnim(partial), wind = hit < 0.25f ? ease(hit / 0.25f) : ease((1 - hit) / 0.75f), strike = Mth.sin(Mth.sqrt(hit) * Mth.PI);
                pose.translate(side * 0.05f * wind, 0.07f * wind - 0.05f * strike, -0.16f * strike);
                pose.mulPose(Axis.ZP.rotationDegrees(side * -14 * strike));
                pose.mulPose(Axis.XP.rotationDegrees(16 * wind * (1 - strike)));
                float walk = Mth.sin((player.tickCount + partial) * 0.07f);
                pose.mulPose(Axis.ZP.rotationDegrees(walk * 1.2f));
            }
        }, java.util.stream.Stream.of("titanium_pickaxe", "titanium_axe", "titanium_shovel", "titanium_sword", "phobosite_pickaxe", "phobosite_axe", "phobosite_shovel", "phobosite_sword").map(tool -> net.minecraft.core.registries.BuiltInRegistries.ITEM.get(Mars.id(tool))).toArray(net.minecraft.world.item.Item[]::new));
    }

    /** Обычное положение предмета в руке плюс своё движение. */
    private abstract static class Base implements IClientItemExtensions {
        abstract void move(PoseStack pose, LocalPlayer player, int side, ItemStack stack, float partial);

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partial, float equip, float swing) {
            int side = arm == HumanoidArm.RIGHT ? 1 : -1;
            float root = Mth.sqrt(swing);
            pose.translate(side * -0.4f * Mth.sin(root * Mth.PI), 0.2f * Mth.sin(root * Mth.TWO_PI), -0.2f * Mth.sin(swing * Mth.PI));
            pose.translate(side * 0.56f, -0.52f - equip * 0.6f, -0.72f);
            move(pose, player, side, stack, partial);
            float a = Mth.sin(swing * swing * Mth.PI), b = Mth.sin(root * Mth.PI);
            pose.mulPose(Axis.YP.rotationDegrees(side * (45 - a * 20)));
            pose.mulPose(Axis.ZP.rotationDegrees(side * b * -20));
            pose.mulPose(Axis.XP.rotationDegrees(b * -80));
            pose.mulPose(Axis.YP.rotationDegrees(side * -45));
            return true;
        }
    }
}
