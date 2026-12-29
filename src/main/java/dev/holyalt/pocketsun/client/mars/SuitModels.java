package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.mars.Mars;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/** Скафандры второго и третьего уровня: своя форма вместо перекрашенного первого. */
final class SuitModels {
    private static final Map<String, Supplier<LayerDefinition>> SHAPES = new HashMap<>(Map.of("head2", SuitShapes::head2, "chest2", SuitShapes::chest2, "legs2", SuitShapes::legs2, "feet2", SuitShapes::feet2,
            "head3", SuitShapes::head3, "chest3", SuitShapes::chest3, "legs3", SuitShapes::legs3, "feet3", SuitShapes::feet3, "pack4", SuitShapes::pack4));

    static {
        for (String part : java.util.List.of("head", "chest", "legs", "feet")) for (int tier = 4; tier < 6; tier++) SHAPES.put(part + tier, SHAPES.get(part + "3"));
        SHAPES.putAll(Map.of("head6", SuitShapes::head6, "chest6", SuitShapes::chest6, "legs6", SuitShapes::legs6, "feet6", SuitShapes::feet6));
        SHAPES.putAll(Map.of("head7", SuitShapes::head7, "chest7", SuitShapes::chest7, "legs7", SuitShapes::legs7, "feet7", SuitShapes::feet7));
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Mars.id("suit"), name);
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        SHAPES.forEach((name, shape) -> event.registerLayerDefinition(layer(name), shape));
    }

    static void register(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return Mars.id("block/liquid_methane_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return Mars.id("block/liquid_methane_flow");
            }

            @Override
            public org.joml.Vector3f modifyFogColor(net.minecraft.client.Camera camera, float partial, net.minecraft.client.multiplayer.ClientLevel level, int distance, float darken, org.joml.Vector3f color) {
                return new org.joml.Vector3f(0.34f, 0.19f, 0.07f);
            }

            @Override
            public void modifyFogRender(net.minecraft.client.Camera camera, net.minecraft.client.renderer.FogRenderer.FogMode mode, float distance, float partial, float near, float far, com.mojang.blaze3d.shaders.FogShape shape) {
                com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(0);
                com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(18);
            }
        }, Mars.METHANE_TYPE.get());
        event.registerItem(new Shape(2), Mars.HELMET_2.get(), Mars.CHESTPLATE_2.get(), Mars.LEGGINGS_2.get(), Mars.BOOTS_2.get());
        event.registerItem(new Shape(7), Mars.HELMET_7.get(), Mars.CHESTPLATE_7.get(), Mars.LEGGINGS_7.get(), Mars.BOOTS_7.get());
        event.registerItem(new Shape(6), Mars.HELMET_6.get(), Mars.CHESTPLATE_6.get(), Mars.LEGGINGS_6.get(), Mars.BOOTS_6.get());
        event.registerItem(new Shape(5), Mars.HELMET_5.get(), Mars.CHESTPLATE_5.get(), Mars.LEGGINGS_5.get(), Mars.BOOTS_5.get());
        event.registerItem(new Shape(4), Mars.HELMET_4.get(), Mars.CHESTPLATE_4.get(), Mars.LEGGINGS_4.get(), Mars.BOOTS_4.get());
        event.registerItem(new Shape(3), Mars.HELMET_3.get(), Mars.CHESTPLATE_3.get(), Mars.LEGGINGS_3.get(), Mars.BOOTS_3.get());
    }

    private static final class Shape implements IClientItemExtensions {
        private final int tier;
        private final Map<EquipmentSlot, HumanoidModel<LivingEntity>> models = new HashMap<>();

        Shape(int tier) {
            this.tier = tier;
        }

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (!slot.isArmor()) return original;
            return models.computeIfAbsent(slot, s -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer(s.getName() + tier))));
        }
    }

    private SuitModels() {
    }
}
