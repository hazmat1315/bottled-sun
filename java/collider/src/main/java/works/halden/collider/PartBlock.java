package works.halden.collider;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Beam Pipe, Bending Magnet and Accelerator Cavity: the pieces a stray beam can burn. */
public final class PartBlock extends RingBlock {
    public PartBlock(Properties properties, Kind kind) {
        super(properties, kind);
        registerDefaultState(defaultBlockState().setValue(SCORCHED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(p -> new PartBlock(p, kind));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SCORCHED);
    }
}
