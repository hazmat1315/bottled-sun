package works.halden.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** No slots. The screen reads the desk itself, which the server keeps up to date, and the buttons come back here. */
public final class ControllerMenu extends AbstractContainerMenu {
    public final ControllerBlockEntity desk;

    ControllerMenu(int id, Inventory inventory, ControllerBlockEntity desk) {
        super(HaldenCollider.CONTROLLER_MENU.get(), id);
        this.desk = desk;
        if (desk != null && !inventory.player.level().isClientSide) desk.viewers++;
    }

    static ControllerMenu onClient(int id, Inventory inventory, BlockPos pos) {
        BlockEntity be = inventory.player.level().getBlockEntity(pos);
        return new ControllerMenu(id, inventory, be instanceof ControllerBlockEntity desk ? desk : null);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        return desk != null && desk.press(button);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return desk != null && !desk.isRemoved() && player.canInteractWithBlock(desk.getBlockPos(), 6);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (desk != null && !player.level().isClientSide) desk.viewers--;
    }
}
