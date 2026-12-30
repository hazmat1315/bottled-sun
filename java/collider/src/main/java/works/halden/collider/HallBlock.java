package works.halden.collider;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** Tracker Shell and Iron Yoke. Once the hall is complete they turn invisible and the big barrel is drawn instead. */
public final class HallBlock extends Block {
    public HallBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BeamBlock.FORMED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(HallBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BeamBlock.FORMED);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        Index.hallTouched(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        super.onRemove(state, level, pos, now, moving);
        Index.hallTouched(level, pos);
    }

    /** The first shells wall the detector in, so a click on any of them counts as a click on the detector. Sneak to place one by hand. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int n = DetectorBlockEntity.REACH;
        if (!state.getValue(BeamBlock.FORMED) && Block.byItem(stack.getItem()) instanceof HallBlock)
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-n, -n, -n), pos.offset(n, n, n)))
                if (level.isLoaded(p) && level.getBlockEntity(p) instanceof DetectorBlockEntity hall && !hall.isFormed()) {
                    if (!level.isClientSide) hall.fill(player, stack);
                    return ItemInteractionResult.sidedSuccess(level.isClientSide);
                }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(BeamBlock.FORMED)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            DetectorBlockEntity hall = Index.hallAt(level, pos);
            if (hall != null) hall.open(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        BeamBlock.tip(this, lines);
    }
}
