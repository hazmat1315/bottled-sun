package works.halden.collider;

import com.mojang.serialization.MapCodec;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Injector and Cryo Pump: the pieces with something inside. */
public class MachineBlock extends RingBlock implements EntityBlock {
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return maker.apply(pos, state);
    }
}
