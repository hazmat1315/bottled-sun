package works.halden.collider;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * One block of the ring. A piece of tube is about twenty of them: one core in the middle, which says what it is and holds
 * what it holds, and casing all round it. None of them is ever seen, because the round tube is drawn over them. Whatever
 * is done to one of them is done to the whole piece.
 */
public abstract class RingBlock extends Block {
    public static final BooleanProperty SCORCHED = BooleanProperty.create("scorched");
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    /** What the piece is. Nothing for casing. */
    public final Kind kind;

    protected RingBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    // ---------------------------------------------------------------- never seen, never in the way of light
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    // ---------------------------------------------------------------- hands
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof PartItem || stack.getItem() instanceof ShellItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION; // the item knows what to do
        Index.Found f = Index.find(level, pos);
        if (f == null) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        BlockPos core = f.core();
        BlockState there = level.getBlockState(core);
        boolean wrench = stack.is(Tags.Items.TOOLS_WRENCH);
        if (there.hasProperty(SCORCHED) && there.getValue(SCORCHED) && (wrench || stack.is(HaldenCollider.PATCHES))) {
            if (level instanceof ServerLevel server) {
                if (!wrench) stack.consume(1, player);
                level.setBlockAndUpdate(core, there.setValue(SCORCHED, false));
                level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.1F);
                server.sendParticles(ParticleTypes.WAX_OFF, core.getX() + 0.5, core.getY() + 0.5, core.getZ() + 0.5, 40, 1.4, 1.4, 1.4, 0.02);
                player.displayClientMessage(Component.translatable("message.haldencollider.repaired").withStyle(ChatFormatting.GREEN), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (there.is(HaldenCollider.CRYO_PUMP) && stack.getCapability(Capabilities.FluidHandler.ITEM) != null) {
            if (!level.isClientSide) FluidUtil.interactWithFluidHandler(player, hand, level, core, hit.getDirection());
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        PartBlockEntity part = Index.partAt(level, pos);
        if (part == null) return InteractionResult.PASS;
        if (!level.isClientSide) {
            if (part instanceof DetectorBlockEntity hall && !hall.isFormed()) hall.explain(player);
            else part.open(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader reader, BlockPos pos, BlockState state) {
        Index.Found f = reader instanceof Level level ? Index.find(level, pos) : null;
        return f == null ? new ItemStack(HaldenCollider.BEAM_PIPE.get()) : new ItemStack(HaldenCollider.part(f.kind()));
    }

    // ---------------------------------------------------------------- one block goes, the piece goes
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        Index.keepNothing = player.isCreative();
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        if (!state.is(now.getBlock())) {
            if (level.getBlockEntity(pos) instanceof PartBlockEntity part) part.spill();
            ControllerBlockEntity desk = level.isClientSide || Index.busy ? null : Index.near(level, pos);
            super.onRemove(state, level, pos, now, moving);
            if (desk != null) desk.lost(pos, kind);
        } else {
            super.onRemove(state, level, pos, now, moving);
            Index.touched(level, pos);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (kind != null) Index.touched(level, pos);
    }

    // ---------------------------------------------------------------- comparators
    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        PartBlockEntity part = Index.partAt(level, pos);
        return part == null ? 0 : part.signal();
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        tip(getDescriptionId(), lines);
    }

    static void tip(String id, List<Component> lines) {
        lines.add(Component.translatable(id + ".tip1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(id + ".tip2").withStyle(ChatFormatting.DARK_AQUA));
    }
}
