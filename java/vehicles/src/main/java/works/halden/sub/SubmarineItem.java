package works.halden.sub;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class SubmarineItem extends CraftItem {
    public final HullType hull;

    public SubmarineItem(HullType hull, Properties properties) {
        super(properties);
        this.hull = hull;
    }

    @Override
    protected HaldenCraft create(Level level) {
        SubmarineEntity sub = new SubmarineEntity(HaldenSub.SUBMARINE.get(), level);
        sub.setHull(hull.ordinal());
        return sub;
    }

    @Override
    protected boolean sitsInWater() {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.haldensub.rated", hull.ratedDepth).withStyle(ChatFormatting.AQUA));
        describe(stack, lines);
        lines.add(Component.translatable("item.haldensub.tip_" + hull.id).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
