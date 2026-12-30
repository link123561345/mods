package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Grand;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Окно большого верстака: слева сетка 9 на 9, справа чертежи, результат и инвентарь. */
public class GrandScreen extends AbstractContainerScreen<Grand.Menu> {
    private static final int LIST_X = 184, LIST_Y = 22, COLS = 9, ROWS = 3;
    /** Чертёж, который выбрали в прошлый раз, открывается снова. */
    private static net.minecraft.resources.ResourceLocation kept;
    private List<RecipeHolder<Grand.Recipe>> plans = List.of();
    private int chosen = -1, scroll;
    private Glass.Button lay, clear;

    public GrandScreen(Grand.Menu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 356;
        imageHeight = 200;
    }

    @Override
    protected void init() {
        super.init();
        plans = Grand.all(minecraft.level);
        chosen = -1;
        for (int i = 0; i < plans.size(); i++) if (plans.get(i).id().equals(kept)) chosen = i;
        lay = addRenderableWidget(new Glass.Button(leftPos + 184, topPos + 88, 82, 17, Component.translatable("pocketsun.grand.lay"), 0xFFFFC45C, () -> {
            if (chosen >= 0) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, Grand.Menu.PLANS + chosen);
        }));
        clear = addRenderableWidget(new Glass.Button(leftPos + 270, topPos + 88, 44, 17, Component.translatable("pocketsun.grand.clear"), 0xFF8CA8C0, () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, Grand.Menu.CLEAR)));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        lay.active = chosen >= 0;
    }

    private Grand.Recipe plan() {
        return chosen < 0 || chosen >= plans.size() ? null : plans.get(chosen).value();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        Glass.write(g, Glass.text(title), 12, 8, 0xFFFFE9CC);
        Glass.write(g, Glass.small(Component.translatable("pocketsun.grand.plans", plans.size())), 185, 10, Glass.DIM);
        // хватает ли деталей на выбранный чертёж
        if (plan() != null) Glass.fit(g, Glass.small(plan().result().getHoverName()), 185, 78, 160, 0xFFBFF0FF);
        else Glass.write(g, Glass.small(Component.translatable("pocketsun.grand.pick")), 185, 78, Glass.DIM);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        MarsUi.panel(g, x, y, imageWidth, imageHeight);
        MarsUi.inset(g, x + 6, y + 18, 170, 170);
        MarsUi.inset(g, x + LIST_X - 3, y + LIST_Y - 3, COLS * 18 + 4, ROWS * 18 + 4);
        for (Slot slot : menu.slots) MarsUi.slot(g, x + slot.x, y + slot.y);
        Grand.Recipe plan = plan();
        if (plan != null) for (int i = 0; i < Grand.CELLS; i++) {
            Ingredient want = plan.at(i);
            ItemStack there = menu.slots.get(1 + i).getItem();
            int sx = x + Grand.Menu.GRID_X + i % 9 * 18, sy = y + Grand.Menu.GRID_Y + i / 9 * 18;
            if (want.isEmpty()) {
                if (!there.isEmpty()) g.fill(sx, sy, sx + 16, sy + 16, 0x60FF4030);
                continue;
            }
            if (there.isEmpty()) {
                // призрак детали: видно, что куда ложится
                g.renderFakeItem(want.getItems()[0], sx, sy);
                g.fill(RenderType.guiGhostRecipeOverlay(), sx, sy, sx + 16, sy + 16, 0xA0141C28);
            } else g.fill(sx, sy, sx + 16, sy + 16, want.test(there) ? 0x5050E080 : 0x60FF4030);
        }
        int hot = under(mouseX, mouseY);
        for (int k = 0; k < COLS * ROWS; k++) {
            int i = k + scroll * COLS, sx = x + LIST_X + k % COLS * 18, sy = y + LIST_Y + k / COLS * 18;
            if (i >= plans.size()) break;
            if (i == chosen) Glass.panel(g, sx - 1, sy - 1, 18, 18, 3, 0.8f, 0xC0203448, 0xFFFFC45C);
            else if (i == hot) g.fill(sx, sy, sx + 16, sy + 16, 0x40FFFFFF);
            g.renderFakeItem(plans.get(i).value().result(), sx, sy);
            if (plans.get(i).value().result().getCount() > 1) g.renderItemDecorations(font, plans.get(i).value().result(), sx, sy);
        }
        int rows = (plans.size() + COLS - 1) / COLS;
        if (rows > ROWS) {
            int tall = ROWS * 18, bar = Math.max(8, tall * ROWS / rows);
            g.fill(x + LIST_X + COLS * 18 + 3, y + LIST_Y + (tall - bar) * scroll / (rows - ROWS), x + LIST_X + COLS * 18 + 5, y + LIST_Y + (tall - bar) * scroll / (rows - ROWS) + bar, 0xFF58C8FF);
        }
    }

    private int under(double mouseX, double mouseY) {
        int col = (int) Math.floor((mouseX - leftPos - LIST_X) / 18), row = (int) Math.floor((mouseY - topPos - LIST_Y) / 18), i = (row + scroll) * COLS + col;
        return col < 0 || col >= COLS || row < 0 || row >= ROWS || i >= plans.size() ? -1 : i;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int i = under(mouseX, mouseY);
        if (i >= 0) {
            chosen = i;
            kept = plans.get(i).id();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4f));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        int rows = (plans.size() + COLS - 1) / COLS;
        scroll = Math.max(0, Math.min(Math.max(0, rows - ROWS), scroll - (int) Math.signum(dy)));
        return true;
    }

    /** Состав чертежа: сколько чего нужно и сколько уже есть. */
    private List<Component> parts(Grand.Recipe plan) {
        List<Component> lines = new ArrayList<>();
        lines.add(plan.result().getHoverName().copy().withStyle(ChatFormatting.WHITE));
        Map<net.minecraft.world.item.Item, Integer> need = new LinkedHashMap<>();
        for (Ingredient in : plan.getIngredients()) if (!in.isEmpty()) need.merge(in.getItems()[0].getItem(), 1, Integer::sum);
        need.forEach((item, count) -> {
            int have = 0;
            for (Slot slot : menu.slots.subList(1, menu.slots.size())) if (slot.getItem().is(item)) have += slot.getItem().getCount();
            lines.add(Component.literal(Math.min(have, count) + "/" + count + "  ").append(new ItemStack(item).getHoverName()).withStyle(have >= count ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        });
        return lines;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        int i = under(mouseX, mouseY);
        if (i >= 0) g.renderComponentTooltip(font, parts(plans.get(i).value()), mouseX, mouseY);
        else if (plan() != null && hoveredSlot != null && hoveredSlot.index > 0 && hoveredSlot.index <= Grand.CELLS && !hoveredSlot.hasItem() && !plan().at(hoveredSlot.index - 1).isEmpty())
            g.renderTooltip(font, plan().at(hoveredSlot.index - 1).getItems()[0], mouseX, mouseY);
    }
}
