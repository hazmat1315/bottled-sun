package works.halden.collider;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** The heart of the detector. Wrapped in 40 Tracker Shells and 80 Iron Yokes it becomes the hall. */
public final class DetectorBlock extends MachineBlock {
    public DetectorBlock(Properties properties) {
        super(properties, Kind.DETECTOR, DetectorBlockEntity::new);
        registerDefaultState(defaultBlockState().setValue(FORMED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(DetectorBlock::new);
    }

    @Override
    protected void extraProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(FORMED) && Block.byItem(stack.getItem()) instanceof HallBlock) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof DetectorBlockEntity hall) hall.fill(player, stack);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(FORMED)) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof DetectorBlockEntity hall) hall.explain(player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof DetectorBlockEntity hall) hall.check(level);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        boolean gone = !state.is(now.getBlock());
        super.onRemove(state, level, pos, now, moving);
        if (gone && state.getValue(FORMED)) DetectorBlockEntity.setShell(level, pos, state.getValue(AXIS), false);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        return level.getBlockEntity(pos) instanceof DetectorBlockEntity hall && hall.triggerEvent(id, param);
    }

    static Direction along(Direction.Axis axis) {
        return axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
    }
}
