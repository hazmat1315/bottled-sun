package works.halden.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** Two slots of things to throw at each other. */
public final class InjectorBlockEntity extends PartBlockEntity {
    private final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            // one belt must not fill both slots with the same thing
            if (ItemStack.isSameItemSameComponents(items.getStackInSlot(1 - slot), stack)) return stack;
            return items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return items.isItemValid(slot, stack);
        }
    };

    public InjectorBlockEntity(BlockPos pos, BlockState state) {
        super(HaldenCollider.INJECTOR_BE.get(), pos, state, 2);
    }

    @Override
    boolean accepts(int slot, ItemStack stack) {
        return level == null || CollidingRecipe.uses(level, stack);
    }

    @Override
    IItemHandler automation() {
        return automation;
    }

    CollidingRecipe.Input input() {
        return new CollidingRecipe.Input(items.getStackInSlot(0), items.getStackInSlot(1));
    }

    void consume(CollidingRecipe recipe) {
        int[] take = recipe.plan(input());
        if (take == null) return;
        for (int i = 0; i < 2; i++) if (take[i] > 0) items.extractItem(i, take[i], false);
    }
}
