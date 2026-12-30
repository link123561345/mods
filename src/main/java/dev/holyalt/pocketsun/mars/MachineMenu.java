package dev.holyalt.pocketsun.mars;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Одно меню на все станки: до двух входов, выход и инвентарь. */
public class MachineMenu extends AbstractContainerMenu {
    public final Machine.Entity machine;
    public final ContainerData data;
    private final int own;
    /** Где начинается панель запаса. */
    public static final int SIDE = 178;

    public MachineMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, find(inventory.player, buf.readBlockPos()), new SimpleContainerData(Machine.Entity.DATA));
    }

    private static Machine.Entity find(Player player, BlockPos pos) {
        if (player.level().getBlockEntity(pos) instanceof Machine.Entity entity) return entity;
        // блок ещё не дошёл до клиента: показываем пустой станок, сервер сам закроет окно, если его нет
        return new Machine.Entity(pos, Mars.COMPRESSOR.get().defaultBlockState());
    }

    public MachineMenu(int id, Inventory inventory, Machine.Entity machine, ContainerData data) {
        super(Mars.MACHINE_MENU.get(), id);
        this.machine = machine;
        this.data = data;
        switch (machine.kind) {
            case COMBUSTION -> addSlot(new SlotItemHandler(machine.items, 0, 52, 46));
            case OXYGEN -> {
                addSlot(new SlotItemHandler(machine.items, 0, 52, 46));
                // на Венере воздух делают из кислоты, и пустые склянки надо куда-то складывать
                if (inventory.player.level().dimension() == Space.VENUS) addSlot(new SlotItemHandler(machine.items, 2, 24, 46));
            }
            case COMPRESSOR, ACID, SCOOP, CONDENSER, PUMP, RINGS, GEYSER -> {
                addSlot(new SlotItemHandler(machine.items, 0, 44, 40));
                addSlot(new SlotItemHandler(machine.items, 2, 104, 40));
            }
            case REFINERY, SABATIER, PACKER, FORGE, HPRESS, CRYOSTAT -> {
                addSlot(new SlotItemHandler(machine.items, 0, 36, 28));
                addSlot(new SlotItemHandler(machine.items, 1, 36, 52));
                addSlot(new SlotItemHandler(machine.items, 2, 104, 40));
            }
            case SEPARATOR -> {
                addSlot(new SlotItemHandler(machine.items, 0, 36, 40));
                for (int i = 0; i < 3; i++) addSlot(new SlotItemHandler(machine.items, 2 + i, 104, 22 + i * 18));
            }
            case PLASMA, SYNTH, SINTER, CASCADE, COLLIDER, WIRE, LITHO, SOLDER, ZEROG, MECH -> {
                addSlot(new SlotItemHandler(machine.items, 0, 26, 18));
                addSlot(new SlotItemHandler(machine.items, 1, 26, 36));
                addSlot(new SlotItemHandler(machine.items, 3, 26, 54));
                addSlot(new SlotItemHandler(machine.items, 2, 108, 36));
            }
            case FUSION, ANNIHILATOR -> {
                addSlot(new SlotItemHandler(machine.items, 0, 30, 28));
                addSlot(new SlotItemHandler(machine.items, 1, 30, 50));
            }
            case LASER -> {
                addSlot(new SlotItemHandler(machine.items, 0, 30, 40));
                addSlot(new SlotItemHandler(machine.items, 2, 108, 40));
            }
            case SCOPE -> addSlot(new SlotItemHandler(machine.items, 0, 30, 40));
            case ORES -> addSlot(new SlotItemHandler(machine.items, 2, 104, 50));
            case DRILL, CATCHER, RELIC -> addSlot(new SlotItemHandler(machine.items, 2, 104, 40));
            default -> {
            }
        }
        // запас сбоку: девять ячеек, а у станков со входом и выходом два раза по девять
        for (int i = 0; i < machine.kind.in() + machine.kind.out(); i++) addSlot(new SlotItemHandler(machine.items, Machine.Entity.STORE + i, SIDE + 8 + i % 3 * 18, 24 + i / 3 * 18 + i / 9 * 14));
        own = slots.size();
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 96 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 154));
        addDataSlots(data);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        boolean moved = index < own ? moveItemStackTo(stack, own, slots.size(), true) : own > 0 && moveItemStackTo(stack, 0, own, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    /** Кнопки причала: какое кольцо собирать. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        machine.aim(id);
        return machine.kind == Machine.Kind.RINGS || machine.kind == Machine.Kind.ORES;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(player.level(), machine.getBlockPos()), player, machine.getBlockState().getBlock());
    }
}
