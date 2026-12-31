package works.halden.sub;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ShipItem extends CraftItem {
    public final ShipType ship;

    public ShipItem(ShipType ship, Properties properties) {
        super(properties);
        this.ship = ship;
    }

    @Override
    protected HaldenCraft create(Level level) {
        return new ShipEntity(ship == ShipType.HAULER ? HaldenSub.HAULER.get() : HaldenSub.SHUTTLE.get(), level);
    }

    /** In space you can simply let go of it. */
    @Override
    protected boolean floatsHere(Level level, boolean diving) {
        return !diving && ShipEntity.isSpace(level);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.haldensub.fuel", stack.getOrDefault(HaldenSub.FUEL.get(), 0), ship.tank).withStyle(ChatFormatting.AQUA));
        describe(stack, lines);
        lines.add(Component.translatable("item.haldensub.gravity").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.haldensub.tip_" + ship.id).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
