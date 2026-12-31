package works.halden.collider;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** The middle of the detector. Knows how much of it is built, and holds whatever fell out of the last collision. */
public final class DetectorBlockEntity extends PartBlockEntity {
    public static final int SHELLS = 40, YOKES = 80;

    /** How many of each are in it. */
    public int shells;
    public int yokes;

    /** For the renderer: a number for the shape of the last spray of tracks, when it was, and whether it was the last of the run. */
    public int eventSeed;
    public long eventTime = Long.MIN_VALUE / 2;
    public boolean eventFinal;
    public Object clientState;

    private final IItemHandler automation = new RangedWrapper(items, 0, 9) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }
    };

    public DetectorBlockEntity(BlockPos pos, BlockState state) {
        super(HaldenCollider.DETECTOR_BE.get(), pos, state, 9);
    }

    public boolean isFormed() {
        return getBlockState().getValue(RingBlock.FORMED);
    }

    @Override
    boolean accepts(int slot, ItemStack stack) {
        return false; // nothing goes in, except from the beam
    }

    @Override
    IItemHandler automation() {
        return automation;
    }

    int missingCount() {
        return SHELLS - shells + YOKES - yokes;
    }

    /** Puts in as many as fit from the hand. */
    void fill(Player player, ItemStack stack) {
        boolean shell = stack.is(HaldenCollider.DETECTOR_TRACKER.get());
        int n = Math.min(stack.getCount(), shell ? SHELLS - shells : YOKES - yokes);
        if (n <= 0) {
            explain(player);
            return;
        }
        if (shell) shells += n;
        else yokes += n;
        stack.consume(n, player);
        level.playSound(null, worldPosition, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 1F, shell ? 1.3F : 0.9F);
        settle();
        if (!isFormed()) explain(player);
    }

    /** All of it at once, for tests. */
    void finish() {
        shells = SHELLS;
        yokes = YOKES;
        settle();
    }

    private void settle() {
        setChanged();
        boolean whole = missingCount() == 0;
        if (whole != isFormed()) level.setBlock(worldPosition, getBlockState().setValue(RingBlock.FORMED, whole), Block.UPDATE_ALL);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        Index.touched(level, worldPosition);
        if (!whole) return;
        level.playSound(null, worldPosition, HaldenCollider.S_FORM.get(), SoundSource.BLOCKS, 2F, 1F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() - 1.5, worldPosition.getZ() + 0.5, 90, 3, 0.5, 3, 0.04);
            for (ServerPlayer p : server.players()) if (p.blockPosition().closerThan(worldPosition, 24)) {
                p.displayClientMessage(Component.translatable("message.haldencollider.formed").withStyle(ChatFormatting.AQUA), true);
                HaldenCollider.award(p, "hall");
            }
        }
    }

    /** Says what is missing. */
    void explain(Player player) {
        player.displayClientMessage(Component.translatable("message.haldencollider.missing", SHELLS - shells, YOKES - yokes).withStyle(ChatFormatting.YELLOW), true);
    }

    @Override
    void spill() {
        super.spill();
        if (level == null || Index.keepNothing) return;
        for (ItemStack s : new ItemStack[] {new ItemStack(HaldenCollider.DETECTOR_TRACKER.get(), shells), new ItemStack(HaldenCollider.DETECTOR_YOKE.get(), yokes)})
            if (!s.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("shells", shells);
        tag.putInt("yokes", yokes);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        shells = Math.clamp(tag.getInt("shells"), 0, SHELLS);
        yokes = Math.clamp(tag.getInt("yokes"), 0, YOKES);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        CompoundTag tag = super.getUpdateTag(lookup);
        tag.putInt("shells", shells);
        tag.putInt("yokes", yokes);
        return tag;
    }

    /** Is there room for everything this recipe could give? */
    boolean hasRoom(List<ItemStack> stacks) {
        net.neoforged.neoforge.items.ItemStackHandler copy = new net.neoforged.neoforge.items.ItemStackHandler(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) copy.setStackInSlot(i, items.getStackInSlot(i).copy());
        for (ItemStack s : stacks) if (!ItemHandlerHelper.insertItemStacked(copy, s.copy(), false).isEmpty()) return false;
        return true;
    }

    /** From the beam. Whatever does not fit falls on the floor, though the desk checks first. */
    void receive(ItemStack stack) {
        ItemStack left = stack.copy();
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < items.getSlots() && !left.isEmpty(); i++) {
            ItemStack in = items.getStackInSlot(i);
            if (pass == 0 ? !ItemStack.isSameItemSameComponents(in, left) : !in.isEmpty()) continue;
            int n = Math.min(left.getCount(), left.getMaxStackSize() - in.getCount());
            if (n <= 0) continue;
            items.setStackInSlot(i, left.copyWithCount(in.getCount() + n));
            left.shrink(n);
        }
        if (!left.isEmpty() && level != null) Block.popResource(level, worldPosition.above(3), left);
    }

    /** Shows one collision to everybody near. */
    void flash(boolean last) {
        if (level != null) level.blockEvent(worldPosition, getBlockState().getBlock(), last ? 2 : 1, level.random.nextInt(256));
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (level != null && level.isClientSide && (id == 3 || id == 4)) { // Ponder: this many shells or yokes
            if (id == 3) shells = param;
            else yokes = param;
            return true;
        }
        if (id != 1 && id != 2) return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) {
            eventSeed = param;
            eventFinal = id == 2;
            eventTime = level.getGameTime();
        }
        return true;
    }
}
