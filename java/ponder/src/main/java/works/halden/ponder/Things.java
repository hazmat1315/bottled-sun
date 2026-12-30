package works.halden.ponder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Looks things up by name, late, and never minds if they are not there. */
public final class Things {
    private Things() { }
    public static boolean exists(String id) { ResourceLocation r = ResourceLocation.parse(id); return BuiltInRegistries.ITEM.containsKey(r) || BuiltInRegistries.BLOCK.containsKey(r); }
    /** "ns:block" or "ns:block[key=value,key=value]". Unknown blocks become air, unknown properties are ignored */
    public static BlockState block(String s) {
        int i = s.indexOf('[');
        BlockState st = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(i < 0 ? s : s.substring(0, i))).orElse(Blocks.AIR).defaultBlockState();
        if (i > 0) for (String kv : s.substring(i + 1, s.length() - 1).split(",")) {
            String[] w = kv.split("=");
            Property<?> p = st.getBlock().getStateDefinition().getProperty(w[0]);
            if (p != null) st = with(st, p, w[1]);
        }
        return st;
    }
    private static <T extends Comparable<T>> BlockState with(BlockState st, Property<T> p, String v) { return p.getValue(v).map(x -> st.setValue(p, x)).orElse(st); }
    /** An item, or a plain iron ingot standing in for it: an empty stack on a belt upsets the belt */
    public static ItemStack item(String id) { return item(id, 1); }
    public static ItemStack item(String id, int n) { return new ItemStack(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElse(Items.IRON_INGOT), n); }
    static Item icon(String id, Item other) { return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElse(other); }
}
