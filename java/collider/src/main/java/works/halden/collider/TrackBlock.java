package works.halden.collider;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;

/** Beam Pipe and Bending Magnet: they find their own neighbours, straight or round a corner, much like rails. */
public final class TrackBlock extends BeamBlock {
    public static final EnumProperty<BeamShape> SHAPE = EnumProperty.create("shape", BeamShape.class);

    private static final VoxelShape Z = box(3, 0, 0, 13, 13, 16);
    private static final VoxelShape X = box(0, 0, 3, 16, 13, 13);
    private static final VoxelShape N = box(3, 0, 0, 13, 13, 13);
    private static final VoxelShape S = box(3, 0, 3, 13, 13, 16);
    private static final VoxelShape E = box(3, 0, 3, 16, 13, 13);
    private static final VoxelShape W = box(0, 0, 3, 13, 13, 13);
    private static final VoxelShape NE = Shapes.or(N, E);
    private static final VoxelShape SE = Shapes.or(S, E);
    private static final VoxelShape SW = Shapes.or(S, W);
    private static final VoxelShape NW = Shapes.or(N, W);

    public TrackBlock(Properties properties, Kind kind) {
        super(properties, kind);
        registerDefaultState(defaultBlockState().setValue(SHAPE, BeamShape.NS).setValue(SCORCHED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(p -> new TrackBlock(p, kind));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE, SCORCHED);
    }

    @Override
    public BeamShape shape(BlockState state) {
        return state.getValue(SHAPE);
    }

    /** The sides that lead nowhere yet. */
    private static List<Direction> loose(BlockGetter level, BlockPos pos, BlockState state) {
        BeamShape s = state.getValue(SHAPE);
        List<Direction> out = new ArrayList<>(2);
        if (!meets(level, pos, s.a)) out.add(s.a);
        if (!meets(level, pos, s.b)) out.add(s.b);
        return out;
    }

    /** Picks the two sides for a new piece: first the openings that point here, then loose ends that could be turned here. */
    private static BeamShape fit(BlockGetter level, BlockPos pos, BlockPlaceContext context) {
        List<Direction> sure = new ArrayList<>(4), maybe = new ArrayList<>(4);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (meets(level, pos, d)) {
                sure.add(d);
                continue;
            }
            BlockPos there = pos.relative(d);
            BlockState s = level.getBlockState(there);
            if (s.getBlock() instanceof TrackBlock && !loose(level, there, s).isEmpty()) maybe.add(d);
        }
        Direction clicked = context.getClickedFace().getOpposite();
        if (maybe.remove(clicked)) maybe.addFirst(clicked); // the piece you clicked on comes first
        if (sure.isEmpty() && maybe.isEmpty()) return BeamShape.straight(context.getHorizontalDirection());
        Direction one = sure.isEmpty() ? maybe.removeFirst() : sure.removeFirst();
        for (List<Direction> list : List.of(sure, maybe)) {
            if (list.contains(one.getOpposite())) return BeamShape.straight(one);
            if (!list.isEmpty()) return BeamShape.of(one, list.getFirst());
        }
        return BeamShape.straight(one);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(SHAPE, fit(context.getLevel(), context.getClickedPos(), context));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos there) {
        BeamShape s = state.getValue(SHAPE);
        if (side.getAxis().isVertical() || s.opens(side) || !(neighbour.getBlock() instanceof BeamBlock b) || !b.shape(neighbour).opens(side.getOpposite())) return state;
        List<Direction> loose = loose(level, pos, state);
        if (loose.isEmpty()) return state;
        return state.setValue(SHAPE, loose.size() == 2 ? BeamShape.straight(side) : BeamShape.of(s.other(loose.getFirst()), side));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(SCORCHED) && player.mayBuild()) {
            if (stack.is(Tags.Items.TOOLS_WRENCH)) {
                BeamShape[] all = BeamShape.values();
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(SHAPE, all[(state.getValue(SHAPE).ordinal() + 1) % all.length]), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
                    level.playSound(null, pos, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 0.7F, 1.4F);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            // a magnet in the hand goes straight into the place of a pipe
            if (kind == Kind.PIPE && stack.is(HaldenCollider.BENDING_MAGNET.asItem())) {
                if (!level.isClientSide) {
                    level.setBlock(pos, HaldenCollider.BENDING_MAGNET.get().defaultBlockState().setValue(SHAPE, state.getValue(SHAPE)), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
                    level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 0.9F, 0.9F);
                    stack.consume(1, player);
                    if (!player.hasInfiniteMaterials()) player.getInventory().placeItemBackInInventory(new ItemStack(this));
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (kind == Kind.MAGNET) return Shapes.block();
        return switch (state.getValue(SHAPE)) {
            case NS -> Z;
            case EW -> X;
            case NE -> NE;
            case SE -> SE;
            case SW -> SW;
            case NW -> NW;
        };
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BeamShape s = state.getValue(SHAPE);
        return state.setValue(SHAPE, BeamShape.of(rotation.rotate(s.a), rotation.rotate(s.b)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BeamShape s = state.getValue(SHAPE);
        return state.setValue(SHAPE, BeamShape.of(mirror.mirror(s.a), mirror.mirror(s.b)));
    }
}
