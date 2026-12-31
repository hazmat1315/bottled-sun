package works.halden.collider;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Tracker Shell and Iron Yoke: they go into a Detector, as many as it takes. */
public final class ShellItem extends Item {
    public ShellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return context.getPlayer() == null ? InteractionResult.PASS : go(context.getLevel(), context.getPlayer(), context.getItemInHand());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return new InteractionResultHolder<>(go(level, player, stack), stack);
    }

    private static InteractionResult go(Level level, Player player, ItemStack stack) {
        Aim aim = Aim.look(level, player);
        int slot = aim == null ? -1 : aim.desk().owner(aim.slot());
        if (slot < 0 || !(level.getBlockEntity(aim.desk().core(slot)) instanceof DetectorBlockEntity hall)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.haldencollider.no_detector").withStyle(net.minecraft.ChatFormatting.YELLOW), true);
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) hall.fill(player, stack);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        RingBlock.tip(getDescriptionId(), lines);
    }
}
