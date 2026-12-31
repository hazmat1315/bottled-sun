package works.halden.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** An inventory in the ring. None of these tick: the desk does all the thinking. */
public abstract class PartBlockEntity extends BlockEntity {
    /** Goes up whenever the contents change, so that the desk only looks when there is something to see. */
    int changes;

    final ItemStackHandler items;

    protected PartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        items = new ItemStackHandler(slots) {
            @Override
            protected void onContentsChanged(int slot) {
                changed();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return accepts(slot, stack);
            }
        };
    }

    void changed() {
        changes++;
        setChanged();
        if (level == null || level.isClientSide || signal() == shown) return;
        shown = signal();
        Index.Found f = Index.find(level, worldPosition);
        if (f != null) f.desk().tellComparators(f.slot(), f.kind());
    }

    private int shown = -1;

    /** Back from an unloaded chunk: the desk looks again, and pipes stop talking to the old copy. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null) Index.touched(level, worldPosition);
    }

    /** May this item go in by hand or by machine? */
    boolean accepts(int slot, ItemStack stack) {
        return true;
    }

    /** What pipes, hoppers and funnels see. */
    abstract IItemHandler automation();

    final void open(Player player) {
        MenuProvider menu = new SimpleMenuProvider((id, inventory, p) -> new PartMenu(id, inventory, this), Component.translatable(getBlockState().getBlock().getDescriptionId()));
        player.openMenu(menu, worldPosition);
    }

    void spill() {
        if (level == null) return;
        for (int i = 0; i < items.getSlots(); i++) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(i));
    }

    int signal() {
        return ItemHandlerHelper.calcRedstoneFromInventory(items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("items", items.serializeNBT(lookup));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        if (tag.contains("items")) {
            CompoundTag saved = tag.getCompound("items").copy();
            saved.putInt("Size", items.getSlots());
            items.deserializeNBT(lookup, saved);
        }
        changes++;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
