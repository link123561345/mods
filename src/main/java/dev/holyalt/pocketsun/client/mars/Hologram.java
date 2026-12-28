package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.mars.AssemblyTable;
import dev.holyalt.pocketsun.mars.Mars;
import dev.holyalt.pocketsun.mars.Rover;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Голограмма над сборочным столом: по очереди показывает то, что на нём собирают. */
class Hologram implements BlockEntityRenderer<AssemblyTable.Entity> {
    private static final int HOLD = 90;
    private final ItemStack[] shown = {new ItemStack(Mars.NOSE.get()), new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.SPARK).get()), new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.TWIN).get()),
            new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.ATLAS).get()), new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.NOMAD).get()), new ItemStack(Mars.ROVER_ITEMS.get(Rover.Kind.SALAMANDER).get())};

    @Override
    public void render(AssemblyTable.Entity table, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (table.getLevel() == null) return;
        float t = Math.floorMod(table.getLevel().getGameTime() + table.getBlockPos().hashCode() * 17L, 100000L) + partial, k = t % HOLD;
        // появление с перелётом, исчезновение сжатием в линию
        float in = Mth.clamp(k / 12, 0, 1) - 1, grow = 1 + 2.4f * in * in * in + 1.4f * in * in, out = Mth.clamp((HOLD - k) / 8, 0, 1);
        pose.pushPose();
        pose.translate(0.5, 1.22 + Mth.sin(t * 0.08f) * 0.035, 0.42);
        pose.mulPose(Axis.YP.rotationDegrees(t * 2.2f));
        float size = 0.55f * Math.max(0.01f, grow);
        pose.scale(size, size * out, size);
        Minecraft.getInstance().getItemRenderer().renderStatic(shown[(int) (t / HOLD) % shown.length], ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, overlay, pose, buffers, table.getLevel(), 0);
        pose.popPose();
    }
}
