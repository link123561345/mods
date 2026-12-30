package dev.holyalt.pocketsun.client.mars;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Miner;
import dev.holyalt.pocketsun.mars.Space;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Окно причала добытчика: планета, что привезти, запуск и добыча. */
public class MinerScreen extends AbstractContainerScreen<Miner.Menu> {
    private static final int[] TONES = {0xFFE8804C, 0xFFFFC45C, 0xFFB8B0A8};
    private final Glass.Button[] planets = new Glass.Button[3];
    private Glass.Button go, again;

    public MinerScreen(Miner.Menu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 222;
        imageHeight = 212;
    }

    private void press(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 3; i++) {
            int planet = i;
            planets[i] = addRenderableWidget(new Glass.Button(leftPos + 12 + i * 47, topPos + 24, 45, 15, Component.translatable("pocketsun.body." + Space.NAMES.get(Miner.PLANETS[i])), TONES[i], () -> press(planet)));
        }
        go = addRenderableWidget(new Glass.Button(leftPos + 36, topPos + 91, 62, 17, Component.translatable("pocketsun.miner.go"), 0xFFFF9A48, () -> press(Miner.Menu.LAUNCH)));
        again = addRenderableWidget(new Glass.Button(leftPos + 101, topPos + 91, 50, 17, Component.translatable("pocketsun.miner.again"), 0xFF58C8FF, () -> press(Miner.Menu.REPEAT)));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        boolean home = menu.data.get(4) == 0 && menu.data.get(7) != 7;
        for (int i = 0; i < 3; i++) planets[i].active = home && menu.data.get(1) != i && (menu.data.get(8) & 1 << i) != 0;
        go.active = menu.data.get(7) == 0 && home;
        again.setMessage(Component.translatable(menu.data.get(3) == 1 ? "pocketsun.miner.stop" : "pocketsun.miner.again"));
    }

    private int planet() {
        return Mth.clamp(menu.data.get(1), 0, 2);
    }

    private int under(double mouseX, double mouseY) {
        int col = (int) Math.floor((mouseX - leftPos - 14) / 18), row = (int) Math.floor((mouseY - topPos - 44) / 18), i = row * 7 + col;
        return col < 0 || col > 6 || row < 0 || row > 1 || i >= Miner.ORES.get(planet()).size() ? -1 : i;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int i = under(mouseX, mouseY);
        if (i >= 0 && menu.data.get(4) == 0) {
            press(10 + i);
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.4f));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        Glass.write(g, Glass.text(title), 12, 8, 0xFFFFE9CC);
        Glass.write(g, Glass.small(playerInventoryTitle), 31, 118, Glass.DIM);
        Glass.write(g, Glass.small(Component.translatable("pocketsun.miner.hold")), 158, 45, Glass.DIM);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        MarsUi.panel(g, x, y, imageWidth, imageHeight);
        MarsUi.inset(g, x + 11, y + 41, 142, 42);
        var ores = Miner.ORES.get(planet());
        int hot = under(mouseX, mouseY), left = menu.data.get(4), total = Math.max(1, menu.data.get(5)), why = menu.data.get(7);
        for (int i = 0; i < ores.size(); i++) {
            int sx = x + 14 + i % 7 * 18, sy = y + 44 + i / 7 * 18;
            if (i == menu.data.get(2)) Glass.panel(g, sx - 1, sy - 1, 18, 18, 3, 0.8f, 0xC0203448, TONES[planet()]);
            else if (i == hot) g.fill(sx, sy, sx + 16, sy + 16, 0x40FFFFFF);
            g.renderFakeItem(new ItemStack(ores.get(i).item().get()), sx, sy);
        }
        for (Slot slot : menu.slots) MarsUi.slot(g, x + slot.x, y + slot.y);
        MarsUi.battery(g, x + 204, y + 24, 10, 84, MenuMotion.smooth("miner", menu.data.get(6) * 100f / Miner.CAPACITY, 0.8f));
        // дорога: точка летит к планете и обратно
        int lx = x + 160, lw = 40, ly = y + 32;
        Glass.bar(g, lx, ly, lw, 3, left > 0 ? 1 - left / (float) total : 0, 0xFFFF9A48);
        Glass.glow(g, lx + lw + 1, ly + 1, 4, TONES[planet()]);
        String line = left > 0 ? Component.translatable("pocketsun.miner.fly", String.format("%d:%02d", left / 60, left % 60)).getString() : why == 0 ? Component.translatable("pocketsun.miner.ready", menu.data.get(9), String.format("%d:%02d", total / 60, total % 60)).getString() : Component.translatable("pocketsun.miner.why." + why).getString();
        Glass.fit(g, Glass.small(Component.literal(line)), x + 36, y + 111, 166, left > 0 ? 0xFFBFF0FF : why == 0 ? Glass.GREEN : 0xFFFFB090);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        int i = under(mouseX, mouseY);
        if (i >= 0) {
            Miner.Ore ore = Miner.ORES.get(planet()).get(i);
            g.renderTooltip(font, java.util.List.of(new ItemStack(ore.item().get()).getHoverName(), Component.translatable("pocketsun.miner.load", ore.count()).withStyle(net.minecraft.ChatFormatting.GRAY)), java.util.Optional.empty(), mouseX, mouseY);
        } else if (isHovering(204, 24, 10, 84, mouseX, mouseY)) g.renderTooltip(font, Component.literal(menu.data.get(6) * 100 + " / " + Miner.CAPACITY + " FE"), mouseX, mouseY);
        else if (hoveredSlot != null && hoveredSlot.index == 0 && !hoveredSlot.hasItem()) g.renderTooltip(font, Component.translatable("pocketsun.miner.fuel"), mouseX, mouseY);
    }

    /** Сам аппарат: на причале чуть покачивается, в полёте кренится. */
    static class Craft implements BlockEntityRenderer<Miner.Entity> {
        @Override
        public void render(Miner.Entity dock, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Vec3 at = dock.at(partial);
            if (at == null || dock.getLevel() == null) return;
            boolean fly = dock.back > 0;
            float t = Math.floorMod(dock.getLevel().getGameTime(), 72000L) + partial;
            pose.pushPose();
            pose.translate(at.x + 0.5, at.y + 0.42 + (fly ? 0.03 * Mth.sin(t * 1.3f) : 0), at.z + 0.5);
            if (fly) pose.mulPose(Axis.XP.rotationDegrees((float) Math.min(22, Math.abs(at.z) * 3) * (at.z < 0 ? -1 : 1)));
            pose.scale(1.15f, 1.15f, 1.15f);
            pose.translate(-0.5, 0, -0.5);
            BaseRenderers.spin(BaseRenderers.MINER, at.z < 0 ? 0 : 180, pose, buffers, at.y > 2 ? LightTexture.FULL_SKY : light);
            pose.popPose();
        }

        @Override
        public boolean shouldRenderOffScreen(Miner.Entity dock) {
            return dock.back > 0;
        }

        @Override
        public int getViewDistance() {
            return 160;
        }

        @Override
        public net.minecraft.world.phys.AABB getRenderBoundingBox(Miner.Entity dock) {
            return new net.minecraft.world.phys.AABB(dock.getBlockPos()).inflate(dock.back > 0 ? 60 : 2);
        }
    }
}
