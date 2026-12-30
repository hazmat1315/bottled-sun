package works.halden.sub;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/**
 * What ships burn. The item tag haldensub:shuttle_fuel says what may go in the tank, and the data map
 * data/haldensub/data_maps/item/shuttle_fuel.json says how much each item is worth.
 */
public record ShuttleFuel(int fuel) {
    public static final Codec<ShuttleFuel> CODEC = Codec.intRange(1, 1_000_000).fieldOf("fuel").xmap(ShuttleFuel::new, ShuttleFuel::fuel).codec();
    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, HaldenSub.id("shuttle_fuel"));
    public static final DataMapType<Item, ShuttleFuel> MAP = DataMapType.builder(HaldenSub.id("shuttle_fuel"), Registries.ITEM, CODEC).synced(CODEC, false).build();
    /** For items that are in the tag without a value of their own. */
    private static final int PLAIN = 40;

    public static int of(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(TAG)) return 0;
        ShuttleFuel value = stack.getItemHolder().getData(MAP);
        return value == null ? PLAIN : value.fuel;
    }
}
