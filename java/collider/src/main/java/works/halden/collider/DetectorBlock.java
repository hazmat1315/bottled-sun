package works.halden.collider;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** The heart of the detector, three slots long. With 40 Tracker Shells and 80 Iron Yokes in it, it is finished. */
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        return level.getBlockEntity(pos) instanceof DetectorBlockEntity hall && hall.triggerEvent(id, param);
    }
}
