package works.halden.collider;

import com.mojang.serialization.MapCodec;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;

/** Injector and Cryo Pump: straight pieces with an inventory. */
public class MachineBlock extends AxisBlock implements EntityBlock {
    private final BiFunction<BlockPos, BlockState, ? extends PartBlockEntity> maker;

    public MachineBlock(Properties properties, Kind kind, BiFunction<BlockPos, BlockState, ? extends PartBlockEntity> maker) {
        super(properties, kind);
        this.maker = maker;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(p -> new MachineBlock(p, kind, maker));
    }

    @Override
    protected void extraProperties(StateDefinition.Builder<Block, BlockState> builder) {}

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return maker.apply(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (kind == Kind.PUMP && stack.getCapability(Capabilities.FluidHandler.ITEM) != null) {
            if (!level.isClientSide) FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection());
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PartBlockEntity part) part.open(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        if (!state.is(now.getBlock()) && level.getBlockEntity(pos) instanceof PartBlockEntity part) part.spill();
        super.onRemove(state, level, pos, now, moving);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PartBlockEntity part ? part.signal() : 0;
    }
}
