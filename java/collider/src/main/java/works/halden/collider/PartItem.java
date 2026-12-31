package works.halden.collider;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/** A piece of the ring in the hand. It can only go into a slot of the circle, wherever you look at it, and it bends itself to fit. */
public final class PartItem extends BlockItem {
    private static final Vector3f RED = new Vector3f(1F, 0.25F, 0.15F);
    private static final int AT_ONCE = 8;

    public final Kind kind;

    public PartItem(RingBlock block, Properties properties) {
        super(block, properties);
        kind = block.kind;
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

    private InteractionResult go(Level level, Player player, ItemStack stack) {
        Aim aim = Aim.at(level, player, kind);
        if (level.isClientSide) return aim == null ? InteractionResult.PASS : InteractionResult.SUCCESS;
        if (aim == null) {
            tell(player, Index.desks(level).stream().anyMatch(d -> d.getBlockPos().closerThan(player.blockPosition(), 80)) ? "aim" : "no_desk");
            return InteractionResult.PASS;
        }
        ControllerBlockEntity desk = aim.desk();
        int slot = aim.slot(), done = 0, most = player.isShiftKeyDown() && kind != Kind.DETECTOR && kind != Kind.INJECTOR ? AT_ONCE : 1;
        ControllerBlockEntity.Put last = null;
        while (done < most && !stack.isEmpty()) { // sneaking goes on round the circle
            last = desk.put(player, slot, kind);
            if (last != ControllerBlockEntity.Put.DONE) break;
            stack.consume(1, player);
            done++;
            BlockPos p = desk.core(slot);
            if (level instanceof ServerLevel server) server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 14, 1.3, 1.3, 1.3, 0.02);
            slot += aim.way();
        }
        if (done > 0) {
            level.playSound(null, desk.core(aim.slot()), SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 1.2F, 0.8F);
            level.playSound(null, desk.core(aim.slot()), SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 1.5F);
            int full = 0;
            for (int i = 0; i < desk.slots; i++) if (desk.owner(i) >= 0) full++;
            player.displayClientMessage(Component.translatable("message.haldencollider.placed", full, desk.slots).withStyle(full == desk.slots ? ChatFormatting.AQUA : ChatFormatting.GRAY), true);
            return InteractionResult.CONSUME;
        }
        if (last == ControllerBlockEntity.Put.IN_THE_WAY && player instanceof ServerPlayer sp && level instanceof ServerLevel server) {
            List<BlockPos> bad = desk.obstacles(slot, kind);
            for (BlockPos b : bad) server.sendParticles(sp, new DustParticleOptions(RED, 1.6F), true, b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
            player.displayClientMessage(Component.translatable("message.haldencollider.blocked", bad.size()).withStyle(ChatFormatting.YELLOW), true);
        } else if (last != null) tell(player, "put." + last.name().toLowerCase(java.util.Locale.ROOT));
        return InteractionResult.CONSUME;
    }

    private static void tell(Player player, String key) {
        player.displayClientMessage(Component.translatable("message.haldencollider." + key).withStyle(ChatFormatting.YELLOW), true);
    }
}
