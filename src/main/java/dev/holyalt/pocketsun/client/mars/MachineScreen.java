package dev.holyalt.pocketsun.client.mars;

import dev.holyalt.pocketsun.client.Glass;
import dev.holyalt.pocketsun.mars.Machine;
import dev.holyalt.pocketsun.mars.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Окно станка: кольцо показывает работу, огоньки - куда что течёт, справа батарея. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    /** Сколько ячеек запаса сбоку. */
    private final int stock;
    private static final int BAT_X = 149, BAT_Y = 25, BAT_W = 14, BAT_H = 56;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        stock = menu.machine.kind.in() + menu.machine.kind.out();
        imageWidth = stock > 0 ? MachineMenu.SIDE + 68 : 176;
        imageHeight = 180;
        inventoryLabelY = 85;
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        Glass.write(g, Glass.text(title), 12, 7, 0xFFFFE9CC);
        Glass.write(g, Glass.small(playerInventoryTitle), 9, inventoryLabelY + 1, Glass.DIM);
        // что умеет синтезатор: выбранная руда горит, остальные приглушены
        for (int i = 0; i < ores.size(); i++) {
            g.renderItem(ores.get(i), 12 + i * 18, 22);
            if (menu.data.get(4) == i) Glass.bar(g, 12 + i * 18, 40, 16, 2, 1, 0xFF8CF0D0);
        }
    }

    private static int tone(Machine.Kind kind) {
        return switch (kind) {
            case COMBUSTION -> 0xFFFF8A3C;
            case REFINERY -> 0xFFB090FF;
            case SOLAR -> 0xFFFFD860;
            case LAMP -> 0xFFFF7AD8;
            case SABATIER -> 0xFF6CB8FF;
            case PACKER -> 0xFFFF9CE0;
            case DRILL -> 0xFFF0A830;
            case ACID -> 0xFFD0E040;
            case THERMO -> 0xFFFF80B8;
            case WIND -> 0xFFD8ECF8;
            case FORGE -> 0xFFFFC040;
            case CLIMATE -> 0xFF70F0B8;
            case SCOOP, SEPARATOR -> 0xFFE8B070;
            case HPRESS -> 0xFFB8C8FF;
            case CRYOSTAT -> 0xFF90E8FF;
            case PLASMA -> 0xFFC070FF;
            case SYNTH, FUSION -> 0xFF70FFE0;
            case LASER -> 0xFFFF5068;
            case SCOPE, RINGS -> 0xFFFFE0A0;
            case CONDENSER -> 0xFFB8F0FF;
            case PUMP -> 0xFFFFA850;
            case SINTER -> 0xFFFFC890;
            case CASCADE -> 0xFFFFE070;
            case GEYSER -> 0xFFB8F4FF;
            case CATCHER -> 0xFFE4FBFF;
            case MAGNET -> 0xFF7CF0E8;
            case COLLIDER -> 0xFF9C8CFF;
            case ANNIHILATOR -> 0xFFFF9CF0;
            case VAULT -> 0xFF5CA8FF;
            case RELIC -> 0xFFFFC8A0;
            case WIRE -> 0xFFFFA868;
            case LITHO -> 0xFFB478FF;
            case SOLDER -> 0xFF70E890;
            case ZEROG -> 0xFF9CD8FF;
            case NODE -> 0xFFFFE070;
            case MECH -> 0xFFFF9048;
            case ORES -> 0xFF8CF0D0;
            default -> 0xFF58D0F4;
        };
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        Machine.Kind kind = menu.machine.kind;
        MarsUi.panel(g, x, y, 176, imageHeight);
        if (stock > 0) {
            MarsUi.panel(g, x + MachineMenu.SIDE, y + 8, 68, stock > 9 ? 150 : 82);
            for (int k = 0; k * 9 < stock; k++) Glass.write(g, Glass.small(Component.translatable(k * 9 < kind.in() ? "pocketsun.machine.store.in" : "pocketsun.machine.store.out")), x + MachineMenu.SIDE + 8, y + 14 + k * 68, Glass.DIM);
        }
        MarsUi.inset(g, x + 8, y + 19, 133, 63);
        int energy = menu.data.get(0), progress = menu.data.get(1), times = dev.holyalt.pocketsun.mars.Power.times(menu.data.get(6)), rate = menu.data.get(3) * times, tone = tone(kind);
        float real = Math.min(1, progress / (float) Math.max(1, menu.data.get(2))), t = minecraft.level.getGameTime() % 72000 + partial;
        // новый цикл начинается с нуля сразу, остальное перетекает
        float done = real < 0.06f ? real : MenuMotion.smooth("done", real, 0.75f), charge = MenuMotion.smooth("energy", energy * kind.unit() / (float) kind.capacity, 0.7f);
        MarsUi.battery(g, x + BAT_X, y + BAT_Y, BAT_W, BAT_H, charge);
        boolean on = kind == Machine.Kind.FORGE ? progress > 0 : rate != 0;
        // где стоит кольцо, зависит от того, где слоты
        float cx = x + 74, cy = y + 44, r = 21, value = done;
        String centre = Math.round(done * 100) + "%";
        switch (kind) {
            case COMPRESSOR, ACID, SCOOP, CONDENSER, PUMP, RINGS, GEYSER -> {
                cx = x + 82;
                cy = y + 48;
                r = 17;
                MarsUi.flow(g, x + 61, cy, x + 65, cy, tone, on, t);
                MarsUi.flow(g, x + 99, cy, x + 103, cy, tone, on, t);
            }
            case REFINERY, SABATIER, PACKER, FORGE, HPRESS, CRYOSTAT -> {
                cx = x + 79;
                cy = y + 48;
                r = 18;
                MarsUi.flow(g, x + 53, y + 37, x + 63, y + 43, tone, on, t);
                MarsUi.flow(g, x + 53, y + 59, x + 63, y + 53, tone, on, t);
                MarsUi.flow(g, x + 97, cy, x + 103, cy, tone, on, t);
            }
            case COMBUSTION -> {
                cx = x + 102;
                cy = y + 46;
                MarsUi.flow(g, x + 69, y + 54, x + 82, y + 50, tone, on, t);
                centre = on ? "+" + rate : "0";
            }
            case OXYGEN -> {
                cx = x + 102;
                cy = y + 46;
                on = progress > 0;
                MarsUi.flow(g, x + 69, y + 54, x + 82, y + 50, tone, on, t);
                value = MenuMotion.smooth("air", Math.min(1, progress / 3600f), 0.8f);
                centre = menu.data.get(4) > 0 && on ? menu.data.get(5) == 1 ? "O₂" : "!" : "0";
            }
            case SEPARATOR -> {
                cx = x + 79;
                cy = y + 48;
                r = 17;
                MarsUi.flow(g, x + 53, cy, x + 61, cy, tone, on, t);
                for (int i = -1; i < 2; i++) MarsUi.flow(g, x + 97, cy + i * 6, x + 103, cy + i * 18, tone, on, t);
            }
            case PLASMA, SYNTH, SINTER, CASCADE, COLLIDER, WIRE, LITHO, SOLDER, ZEROG, MECH -> {
                cx = x + 76;
                cy = y + 43;
                for (int i = -1; i < 2; i++) MarsUi.flow(g, x + 43, y + 44 + i * 18, x + 54, cy + i * 7, tone, on, t);
                MarsUi.flow(g, x + 98, cy, x + 107, cy, tone, on, t);
            }
            case FUSION, ANNIHILATOR -> {
                cx = x + 96;
                cy = y + 46;
                MarsUi.flow(g, x + 47, y + 37, x + 74, y + 43, tone, on, t);
                MarsUi.flow(g, x + 47, y + 58, x + 74, y + 51, tone, on, t);
                centre = on ? "+" + rate : "0";
            }
            case LASER -> {
                cx = x + 76;
                cy = y + 46;
                MarsUi.flow(g, x + 47, cy, x + 54, cy, tone, on, t);
                MarsUi.flow(g, x + 98, cy, x + 107, cy, tone, on, t);
            }
            case SCOPE -> {
                cx = x + 96;
                cy = y + 35;
                r = 15;
                on = menu.data.get(5) == 1;
                value = MenuMotion.smooth("saturn", menu.data.get(4) / 4f, 0.85f);
                centre = menu.data.get(4) + "/4";
            }
            case ORES -> {
                cx = x + 62;
                cy = y + 57;
                r = 15;
                MarsUi.flow(g, x + 80, y + 58, x + 103, y + 58, tone, on, t);
            }
            case DRILL, CATCHER, RELIC -> {
                cx = x + 62;
                cy = y + 46;
                MarsUi.flow(g, x + 84, y + 48, x + 103, y + 48, tone, on, t);
            }
            case BATTERY, VAULT -> {
                value = charge;
                centre = Math.round(charge * 100) + "%";
            }
            case NODE -> {
                value = MenuMotion.smooth("node", Math.min(1, rate / 2400f), 0.9f);
                centre = "+" + rate;
            }
            case MAGNET -> {
                value = MenuMotion.smooth("field", progress / 100f, 0.9f);
                centre = "+" + rate;
            }
            case SOLAR, WIND, THERMO -> {
                value = MenuMotion.smooth("rate", Math.min(1, rate / (kind == Machine.Kind.SOLAR && menu.machine.getBlockState().getBlock() instanceof Machine panel ? new float[]{24, 24, 44, 72, 140, 260, 520, 1000, 1900, 3400}[panel.grade] : 80f)), 0.85f);
                centre = "+" + rate;
            }
            case LAMP, COOLER, CLIMATE -> {
                value = on ? 1 : 0;
                centre = on ? "−" + rate : "0";
            }
        }
        if (kind == Machine.Kind.THERMO) {
            // слева горячая сторона, справа холодная, между ними ток
            int hot = menu.data.get(1), cold = menu.data.get(2);
            for (int k = 0; k < 2; k++) {
                int side = k == 0 ? 0xFFFF8A3C : 0xFF6CC8FF;
                float px = x + (k == 0 ? 31 : 118);
                Glass.glow(g, px, cy, 20, side & 0xFFFFFF | 0x60000000);
                Glass.centre(g, Glass.text((k == 0 ? hot : cold) + "°"), px, cy - 5, side);
                MarsUi.flow(g, k == 0 ? px + 14 : px - 13, cy, k == 0 ? cx - 22 : cx + 22, cy, side, on, t);
            }
        }
        MarsUi.gauge(g, cx, cy, r, value, tone, on);
        if (on) switch (kind) {
            case COMBUSTION, SABATIER, REFINERY, SOLAR -> MarsUi.motes(g, cx, cy, r * 0.8f, 0, -1, tone, 7, t);
            case ACID, LAMP, PACKER, COMPRESSOR, DRILL -> MarsUi.motes(g, cx, cy, r * 0.8f, 0, 1, tone, 6, t);
            case SCOOP, PUMP, RINGS, GEYSER -> MarsUi.motes(g, cx, cy, r, 0, -1, tone, 9, t);
            case CONDENSER, CATCHER -> MarsUi.motes(g, cx, cy, r, 0, 1, tone, 9, t);
            case PLASMA, SYNTH, FUSION, SINTER, CASCADE, COLLIDER, ANNIHILATOR, MAGNET, RELIC, WIRE, LITHO, SOLDER, ZEROG, NODE, MECH, ORES -> MarsUi.motes(g, cx, cy, r * 1.2f, 0, -1, tone, 12, t * 1.6f);
            case LASER -> MarsUi.motes(g, cx, cy, r, 0, 1, tone, 14, t * 2.4f);
            case WIND -> MarsUi.motes(g, cx, cy, 44, 1, 0, tone, 11, t * (1 + rate / 30f));
            case COOLER -> MarsUi.motes(g, cx, cy, r * 1.6f, 0, 1, 0xFFE4FBFF, 10, t * 0.6f);
            default -> MarsUi.motes(g, cx, cy, r * 0.8f, 1, 0, tone, 5, t);
        }
        Glass.centre(g, Glass.text(centre), cx, cy - 5, on ? 0xFFFFFFFF : Glass.DIM);
        if (kind == Machine.Kind.SABATIER) Glass.bar(g, x + 101, y + 62, 24, 4, MenuMotion.smooth("water", menu.data.get(4) / 8000f, 0.8f), 0xFF4C9CF0);
        // вставленный усилитель: во сколько раз больше тока или быстрее работа
        if (times > 1) Glass.write(g, Glass.small(Component.literal("×" + times)), x + 126, y + 22, 0xFFFFD25A);
        for (Slot slot : menu.slots) MarsUi.slot(g, x + slot.x, y + slot.y);
        Glass.write(g, Glass.small(Component.literal(font.plainSubstrByWidth(status(kind), 150))), x + 14, y + 71, kind == Machine.Kind.OXYGEN && menu.data.get(4) > 0 ? menu.data.get(5) == 1 ? Glass.GREEN : Glass.RED : 0xFFB4C4D2);
    }

    private dev.holyalt.pocketsun.client.Glass.Button look;
    private java.util.List<net.minecraft.world.item.ItemStack> ores = java.util.List.of();
    private final java.util.List<Glass.Button> picks = new java.util.ArrayList<>();
    private final dev.holyalt.pocketsun.client.Glass.Button[] rings = new dev.holyalt.pocketsun.client.Glass.Button[3];

    @Override
    protected void init() {
        super.init();
        if (menu.machine.kind == Machine.Kind.ORES && menu.machine.getBlockState().getBlock() instanceof Machine synth) {
            ores = dev.holyalt.pocketsun.mars.Jovian.ores(synth.grade).stream().map(ore -> new net.minecraft.world.item.ItemStack(ore.get())).toList();
            picks.clear();
            for (int i = 0; i < ores.size(); i++) {
                int pick = i;
                picks.add(addRenderableWidget(new Glass.Button(leftPos + 11 + i * 18, topPos + 21, 18, 18, Component.empty(), 0xFF8CF0D0, () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, pick))));
            }
        }
        if (menu.machine.kind == Machine.Kind.RINGS) for (int i = 0; i < 3; i++) {
            int ring = i;
            rings[i] = addRenderableWidget(new dev.holyalt.pocketsun.client.Glass.Button(leftPos + 44 + i * 26, topPos + 21, 24, 12, Component.literal("ABC".substring(i, i + 1)), new int[]{0xFFE8DCC0, 0xFFFFE0A0, 0xFFB0A898}[i], () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ring)));
        }
        if (menu.machine.kind == Machine.Kind.SCOPE) look = addRenderableWidget(new dev.holyalt.pocketsun.client.Glass.Button(leftPos + 54, topPos + 52, 84, 14, Component.translatable("pocketsun.scope.look"), 0xFFFFE0A0, () -> minecraft.setScreen(new TelescopeScreen(menu))));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        for (int i = 0; i < picks.size(); i++) picks.get(i).active = menu.data.get(4) != i;
        if (rings[0] != null) for (int i = 0; i < 3; i++) rings[i].active = menu.data.get(4) != i;
        if (look != null) look.active = menu.data.get(5) == 1 && menu.data.get(4) < 4;
    }

    private String status(Machine.Kind kind) {
        int rate = menu.data.get(3) * dev.holyalt.pocketsun.mars.Power.times(menu.data.get(6)), seconds = menu.data.get(1);
        if (kind == Machine.Kind.OXYGEN) {
            if (seconds <= 0) return Component.translatable("pocketsun.generator.empty").getString();
            String time = String.format("%d:%02d", seconds / 60, seconds % 60);
            return Component.translatable(menu.data.get(5) == 1 ? "pocketsun.generator.sealed" : "pocketsun.generator.leak", time, menu.data.get(4)).getString();
        }
        if (kind == Machine.Kind.SABATIER && menu.data.get(5) == 0) return Component.translatable("pocketsun.sabatier.intake").getString();
        if (kind == Machine.Kind.ACID && menu.data.get(5) == 0) return Component.translatable("pocketsun.acid.sky").getString();
        if (kind == Machine.Kind.WIND && rate == 0) return Component.translatable("pocketsun.wind.none").getString();
        if (kind == Machine.Kind.WIND && menu.data.get(4) > 0) return Component.translatable("pocketsun.wind.crowd", rate, menu.data.get(4)).getString();
        if (kind == Machine.Kind.THERMO && rate == 0) return Component.translatable("pocketsun.thermo.none").getString();
        if (kind == Machine.Kind.COOLER) return rate == 0 ? Component.translatable("pocketsun.cooler.off").getString() : Component.translatable("pocketsun.cooler.on", rate, dev.holyalt.pocketsun.mars.Heat.REACH).getString();
        if (kind == Machine.Kind.FORGE) return Component.translatable(menu.data.get(5) > rate ? "pocketsun.forge.cold" : "pocketsun.forge.heat", rate, menu.data.get(5) > rate ? menu.data.get(5) : menu.data.get(4)).getString();
        if (kind == Machine.Kind.CLIMATE) return Component.translatable("pocketsun.climate." + (rate > 0 ? 0 : menu.data.get(5) == 1 ? 6 : menu.data.get(5)), menu.data.get(4)).getString();
        if (kind == Machine.Kind.SCOOP && menu.data.get(5) > 1) return Component.translatable("pocketsun.scoop." + menu.data.get(5)).getString();
        if (kind == Machine.Kind.CONDENSER && menu.data.get(5) > 1) return Component.translatable("pocketsun.condenser." + menu.data.get(5), dev.holyalt.pocketsun.mars.Saturn.RAIN).getString();
        if (kind == Machine.Kind.PUMP && menu.data.get(5) > 1) return Component.translatable("pocketsun.pump.2").getString();
        if (kind == Machine.Kind.RINGS) return Component.translatable("pocketsun.rings." + Math.max(1, menu.data.get(5)), "ABC".substring(menu.data.get(4), menu.data.get(4) + 1), Math.max(0, menu.data.get(2) - menu.data.get(1)) / 20).getString();
        if (kind == Machine.Kind.LASER) return Component.translatable("pocketsun.laser." + Math.max(1, menu.data.get(5)), menu.data.get(4), rate).getString();
        if (kind == Machine.Kind.SCOPE) return Component.translatable("pocketsun.scope." + (menu.data.get(4) >= 4 ? 0 : Math.max(1, menu.data.get(5)))).getString();
        if (kind == Machine.Kind.GEYSER) return Component.translatable("pocketsun.geyser." + Math.max(1, menu.data.get(5)), rate).getString();
        if (kind == Machine.Kind.RELIC) return Component.translatable("pocketsun.relic." + Math.max(1, menu.data.get(5)), rate).getString();
        if (kind == Machine.Kind.ZEROG && menu.data.get(5) != 1) return Component.translatable("pocketsun.zerog.2").getString();
        if (kind == Machine.Kind.CATCHER && menu.data.get(5) > 1) return Component.translatable("pocketsun.catcher." + menu.data.get(5)).getString();
        if (kind == Machine.Kind.MAGNET && menu.data.get(5) > 1) return Component.translatable("pocketsun.magnet.none").getString();
        if (kind.stores()) return (rate > 0 ? "+" : "") + rate + " FE/t";
        return (kind.generator() ? "+" : "−") + rate + " FE/t";
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        for (int i = 0; i < ores.size(); i++) if (isHovering(11 + i * 18, 21, 17, 17, mouseX, mouseY)) g.renderTooltip(font, ores.get(i), mouseX, mouseY);
        if (menu.machine.kind == Machine.Kind.SABATIER && isHovering(99, 59, 28, 10, mouseX, mouseY)) g.renderTooltip(font, Component.translatable("pocketsun.sabatier.water", menu.data.get(4)), mouseX, mouseY);
        if (isHovering(BAT_X, BAT_Y, BAT_W, BAT_H, mouseX, mouseY)) {
            g.renderTooltip(font, Component.literal(menu.data.get(0) * menu.machine.kind.unit() + " / " + menu.machine.kind.capacity + " FE"), mouseX, mouseY);
        } else if (menu.machine.kind == Machine.Kind.OXYGEN && isHovering(8, 68, 134, 13, mouseX, mouseY)) {
            g.renderTooltip(font, font.split(Component.literal(status(Machine.Kind.OXYGEN)).append("\n").append(Component.translatable("pocketsun.generator.power")), 190), mouseX, mouseY);
        }
    }
}
