package works.halden.collider;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import org.joml.Vector3f;

/** The middle of the hall. Knows whether the hall is complete, and holds whatever fell out of the last collision. */
public final class DetectorBlockEntity extends PartBlockEntity {
    /** Two blocks in every direction: 5 x 5 x 5 with the tube running through the middle. */
    static final int REACH = 2;
    private static final int PER_CLICK = 8;
    private static final Vector3f TEAL = new Vector3f(0.35F, 0.95F, 0.8F);
    private static final Vector3f RED = new Vector3f(0.95F, 0.3F, 0.2F);

    /** For the renderer: a number for the shape of the last spray of tracks, when it was, and whether it was the last of the run. */
    public int eventSeed;
    public long eventTime = Long.MIN_VALUE / 2;
    public boolean eventFinal;
    public Object clientState;

    private boolean busy;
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
        return getBlockState().getValue(BeamBlock.FORMED);
    }

    public Direction.Axis axis() {
        return getBlockState().getValue(AxisBlock.AXIS);
    }

    @Override
    boolean accepts(int slot, ItemStack stack) {
        return false; // nothing goes in, except from the beam
    }

    @Override
    IItemHandler automation() {
        return automation;
    }

    boolean reaches(BlockPos pos) {
        return Math.abs(pos.getX() - worldPosition.getX()) <= REACH && Math.abs(pos.getY() - worldPosition.getY()) <= REACH && Math.abs(pos.getZ() - worldPosition.getZ()) <= REACH;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            Index.add(level, this);
            checkSoon(20);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide) Index.remove(level, this);
        super.setRemoved();
    }

    void checkSoon(int ticks) {
        if (!busy && level != null) level.scheduleTick(worldPosition, getBlockState().getBlock(), ticks);
    }

    /** Which block belongs at this place: r is the distance from the tube. */
    private static Block wanted(int r) {
        return r == 1 ? HaldenCollider.DETECTOR_TRACKER.get() : HaldenCollider.DETECTOR_YOKE.get();
    }

    private interface Visit {
        void at(BlockPos pos, int r, int along);
    }

    private static void each(BlockPos middle, Direction.Axis axis, Visit visit) {
        Direction out = DetectorBlock.along(axis), side = out.getClockWise();
        for (int r = 0; r <= REACH; r++) // inside first, so that filling it by hand goes from the inside out
            for (int along = -REACH; along <= REACH; along++)
                for (int up = -REACH; up <= REACH; up++)
                    for (int across = -REACH; across <= REACH; across++)
                        if (Math.max(Math.abs(up), Math.abs(across)) == r) visit.at(middle.relative(out, along).relative(side, across).above(up), r, along);
    }

    private boolean missing(BlockPos pos, int r, int along) {
        BlockState s = level.getBlockState(pos);
        if (r > 0) return !s.is(wanted(r));
        return along != 0 && !(s.is(HaldenCollider.BEAM_PIPE.get()) && s.getValue(TrackBlock.SHAPE) == BeamShape.straight(DetectorBlock.along(axis())));
    }

    /** Looks at the 124 blocks round it. Only after a change. */
    void check(Level world) {
        if (!world.isLoaded(worldPosition.offset(-REACH, 0, -REACH)) || !world.isLoaded(worldPosition.offset(REACH, 0, REACH))
                || !world.isLoaded(worldPosition.offset(-REACH, 0, REACH)) || !world.isLoaded(worldPosition.offset(REACH, 0, -REACH))) {
            checkSoon(100);
            return;
        }
        boolean[] ok = {true};
        each(worldPosition, axis(), (pos, r, along) -> ok[0] &= !missing(pos, r, along));
        boolean was = isFormed();
        if (!ok[0] && !was) return;
        busy = true;
        setShell(world, worldPosition, axis(), ok[0]);
        if (was != ok[0]) {
            world.setBlock(worldPosition, getBlockState().setValue(BeamBlock.FORMED, ok[0]), Block.UPDATE_ALL);
            if (ok[0]) {
                world.playSound(null, worldPosition, HaldenCollider.S_FORM.get(), SoundSource.BLOCKS, 2F, 1F);
                if (world instanceof ServerLevel server) {
                    server.sendParticles(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() - 1.5, worldPosition.getZ() + 0.5, 60, 2.4, 0.4, 2.4, 0.03);
                    for (ServerPlayer p : server.players()) if (p.blockPosition().closerThan(worldPosition, 24)) {
                        p.displayClientMessage(Component.translatable("message.haldencollider.formed").withStyle(ChatFormatting.AQUA), true);
                        HaldenCollider.award(p, "hall");
                    }
                }
            } else {
                world.playSound(null, worldPosition, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1F, 0.6F);
            }
        }
        busy = false;
    }

    /** Turns the shell blocks into the big barrel, or back. */
    static void setShell(Level level, BlockPos middle, Direction.Axis axis, boolean formed) {
        each(middle, axis, (pos, r, along) -> {
            if (r == 0 || !level.isLoaded(pos)) return;
            BlockState s = level.getBlockState(pos);
            if (s.getBlock() instanceof HallBlock && s.getValue(BeamBlock.FORMED) != formed) {
                level.setBlock(pos, s.setValue(BeamBlock.FORMED, formed), Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
                level.invalidateCapabilities(pos);
            }
        });
    }

    /** Puts up to eight shell blocks from the hand where they belong. */
    void fill(Player player, ItemStack stack) {
        Block block = Block.byItem(stack.getItem());
        int[] done = {0};
        boolean[] blocked = {false};
        each(worldPosition, axis(), (pos, r, along) -> {
            if (r == 0 || wanted(r) != block || !missing(pos, r, along) || done[0] >= PER_CLICK || stack.isEmpty()) return;
            if (!level.isLoaded(pos) || !level.getBlockState(pos).canBeReplaced() || !player.mayBuild() || !level.mayInteract(player, pos) || level.isOutsideBuildHeight(pos)) {
                blocked[0] = true;
                return;
            }
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
            stack.consume(1, player);
            done[0]++;
        });
        if (done[0] > 0) level.playSound(null, worldPosition, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 0.9F, 1.1F);
        else if (blocked[0]) player.displayClientMessage(Component.translatable("message.haldencollider.blocked").withStyle(ChatFormatting.YELLOW), true);
        else explain(player);
    }

    /** Says what is missing, and marks the places with coloured dust. */
    void explain(Player player) {
        int[] n = new int[REACH + 1];
        List<BlockPos> marks = new ArrayList<>();
        List<Vector3f> colours = new ArrayList<>();
        each(worldPosition, axis(), (pos, r, along) -> {
            if (!missing(pos, r, along)) return;
            n[r]++;
            if (marks.size() < 60) {
                marks.add(pos.immutable());
                colours.add(r == 2 ? RED : TEAL);
            }
        });
        if (player instanceof ServerPlayer sp && level instanceof ServerLevel server) for (int i = 0; i < marks.size(); i++) {
            BlockPos p = marks.get(i);
            server.sendParticles(sp, new DustParticleOptions(colours.get(i), 1.4F), true, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, 0.12, 0.12, 0.12, 0);
        }
        player.displayClientMessage(n[0] > 0 ? Component.translatable("message.haldencollider.missing_pipe", n[0]).withStyle(ChatFormatting.YELLOW)
                : Component.translatable("message.haldencollider.missing", n[1], n[2]).withStyle(ChatFormatting.YELLOW), true);
    }

    int missingCount() {
        int[] n = {0};
        each(worldPosition, axis(), (pos, r, along) -> n[0] += level.isLoaded(pos) && missing(pos, r, along) ? 1 : 0);
        return n[0];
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
        if (!left.isEmpty() && level != null) Block.popResource(level, worldPosition.above(REACH + 1), left);
    }

    /** Shows one collision to everybody near. */
    void flash(boolean last) {
        if (level != null) level.blockEvent(worldPosition, getBlockState().getBlock(), last ? 2 : 1, level.random.nextInt(256));
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != 1 && id != 2) return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) {
            eventSeed = param;
            eventFinal = id == 2;
            eventTime = level.getGameTime();
        }
        return true;
    }
}
