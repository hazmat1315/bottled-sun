package works.halden.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/** One menu for the three small inventories: Injector, Detector and Cryo Pump. */
public final class PartMenu extends AbstractContainerMenu {
    public static final int WIDTH = 176;
    public static final int HEIGHT = 166;

    public final PartBlockEntity part;
    public final Kind kind;
    private final int own;
    /** Pump only: cold left in 1/1000, its power, mB in the tank, and the fluid in two halves. */
    private final ContainerData data;

    PartMenu(int id, Inventory inventory, PartBlockEntity part) {
        super(HaldenCollider.PART_MENU.get(), id);
        this.part = part;
        this.kind = part instanceof InjectorBlockEntity ? Kind.INJECTOR : part instanceof DetectorBlockEntity ? Kind.DETECTOR : Kind.PUMP;
        this.own = part == null ? 0 : part.items.getSlots();
        switch (kind) {
            case INJECTOR -> {
                add(0, 53, 35);
                add(1, 107, 35);
            }
            case DETECTOR -> {
                for (int i = 0; i < 9; i++) add(i, 62 + i % 3 * 18, 17 + i / 3 * 18);
            }
            default -> {
                if (own > 0) add(0, 44, 35);
            }
        }
        for (int i = 0; i < 27; i++) addSlot(new Slot(inventory, 9 + i, 8 + i % 9 * 18, 84 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inventory, i, 8 + i * 18, 142));
        data = part instanceof PumpBlockEntity pump && !inventory.player.level().isClientSide ? new ContainerData() {
            @Override
            public int get(int i) {
                int fluid = BuiltInRegistries.FLUID.getId(pump.tank.getFluid().getFluid());
                return switch (i) {
                    case 0 -> (int) Math.ceil(pump.cold * 1000 / pump.coldMax);
                    case 1 -> pump.available();
                    case 2 -> pump.tank.getFluidAmount();
                    case 3 -> fluid & 0x7FFF;
                    default -> fluid >> 15;
                };
            }

            @Override
            public void set(int i, int value) {}

            @Override
            public int getCount() {
                return 5;
            }
        } : new SimpleContainerData(5);
        addDataSlots(data);
    }

    private void add(int slot, int x, int y) {
        addSlot(new SlotItemHandler(part.items, slot, x, y));
    }

    static PartMenu onClient(int id, Inventory inventory, BlockPos pos) {
        return new PartMenu(id, inventory, inventory.player.level().getBlockEntity(pos) instanceof PartBlockEntity p ? p : null);
    }

    public float cold() {
        return data.get(0) / 1000F;
    }

    public int power() {
        return data.get(1);
    }

    public FluidStack fluid() {
        Fluid f = BuiltInRegistries.FLUID.byId(data.get(3) | data.get(4) << 15);
        return data.get(2) <= 0 || f == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(f, data.get(2));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (index < own ? !moveItemStackTo(stack, own, slots.size(), true) : own == 0 || !moveItemStackTo(stack, 0, own, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return part != null && !part.isRemoved() && player.canInteractWithBlock(part.getBlockPos(), 6);
    }
}
