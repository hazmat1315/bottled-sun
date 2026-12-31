package works.halden.sub;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The six row chest screen, except that it refuses boxes inside boxes. Clients see an ordinary large chest. */
final class HoldMenu extends AbstractContainerMenu {
    private static final int HOLD = 54;
    private final Container hold;

    HoldMenu(int id, Inventory inventory, Container hold) {
        super(MenuType.GENERIC_9x6, id);
        checkContainerSize(hold, HOLD);
        this.hold = hold;
        hold.startOpen(inventory.player);
        for (int i = 0; i < HOLD; i++) {
            addSlot(new Slot(hold, i, 8 + i % 9 * 18, 18 + i / 9 * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return hold.canPlaceItem(getContainerSlot(), stack);
                }
            });
        }
        for (int i = 0; i < 27; i++) addSlot(new Slot(inventory, 9 + i, 8 + i % 9 * 18, 139 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inventory, i, 8 + i * 18, 197));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (index < HOLD ? !moveItemStackTo(stack, HOLD, slots.size(), true) : !moveItemStackTo(stack, 0, HOLD, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return hold.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        hold.stopOpen(player);
    }
}
