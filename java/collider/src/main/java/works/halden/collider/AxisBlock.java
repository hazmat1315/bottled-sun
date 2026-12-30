package works.halden.collider;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** A piece that only goes straight through: the Accelerator Cavity, and the base of the machines. */
public class AxisBlock extends BeamBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    public AxisBlock(Properties properties, Kind kind) {
        super(properties, kind);
        BlockState s = defaultBlockState().setValue(AXIS, Direction.Axis.Z);
        if (s.hasProperty(SCORCHED)) s = s.setValue(SCORCHED, false);
        registerDefaultState(s);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(p -> new AxisBlock(p, kind));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
        extraProperties(builder);
    }

    /** Runs before the constructor is finished, so it can not look at the kind. */
    protected void extraProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SCORCHED);
    }

    @Override
    public BeamShape shape(BlockState state) {
        return state.getValue(AXIS) == Direction.Axis.X ? BeamShape.EW : BeamShape.NS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, along(context.getLevel(), context.getClickedPos(), context));
    }

    static Direction.Axis along(BlockGetter level, BlockPos pos, BlockPlaceContext context) {
        Direction clicked = context.getClickedFace().getOpposite();
        if (clicked.getAxis().isHorizontal() && level.getBlockState(pos.relative(clicked)).getBlock() instanceof BeamBlock) return clicked.getAxis();
        for (Direction d : Direction.Plane.HORIZONTAL) if (meets(level, pos, d)) return d.getAxis();
        return context.getHorizontalDirection().getAxis();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return rotation == Rotation.NONE || rotation == Rotation.CLOCKWISE_180 ? state : state.cycle(AXIS);
    }
}
