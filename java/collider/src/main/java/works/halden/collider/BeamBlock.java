package works.halden.collider;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.Tags;

/** Anything the beam passes through. Always two open sides, always level. */
public abstract class BeamBlock extends Block {
    public static final BooleanProperty SCORCHED = BooleanProperty.create("scorched");
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    public final Kind kind;

    protected BeamBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    /** The two open sides. */
    public abstract BeamShape shape(BlockState state);

    public final Ring.Cell cell(BlockState state) {
        BeamShape s = shape(state);
        return new Ring.Cell(kind, s.a, s.b, state.hasProperty(SCORCHED) && state.getValue(SCORCHED), !state.hasProperty(FORMED) || state.getValue(FORMED));
    }

    /** Does the neighbour on that side have an opening towards us? */
    static boolean meets(BlockGetter level, BlockPos pos, Direction side) {
        BlockState s = level.getBlockState(pos.relative(side));
        return s.getBlock() instanceof BeamBlock b && b.shape(s).opens(side.getOpposite());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        Index.touched(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        super.onRemove(state, level, pos, now, moving);
        Index.touched(level, pos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.hasProperty(SCORCHED) && state.getValue(SCORCHED)) {
            boolean wrench = stack.is(Tags.Items.TOOLS_WRENCH);
            if (!wrench && !stack.is(HaldenCollider.PATCHES)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
            if (level instanceof ServerLevel server) {
                if (!wrench) stack.consume(1, player);
                level.setBlockAndUpdate(pos, state.setValue(SCORCHED, false));
                level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.1F);
                server.sendParticles(ParticleTypes.WAX_OFF, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 14, 0.4, 0.4, 0.4, 0.02);
                player.displayClientMessage(Component.translatable("message.haldencollider.repaired").withStyle(ChatFormatting.GREEN), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        tip(this, lines);
    }

    static void tip(Block block, List<Component> lines) {
        lines.add(Component.translatable(block.getDescriptionId() + ".tip1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(block.getDescriptionId() + ".tip2").withStyle(ChatFormatting.DARK_AQUA));
    }
}
