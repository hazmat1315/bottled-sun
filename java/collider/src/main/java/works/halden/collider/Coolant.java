package works.halden.collider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/**
 * What a Cryo Pump can drink. cold: heat taken away by one item or one mB. power: heat per tick a pump manages with it.
 * Data maps: data/haldencollider/data_maps/item/coolant.json and data_maps/fluid/coolant.json
 */
public record Coolant(int cold, int power) {
    public static final Codec<Coolant> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, 10_000_000).fieldOf("cold").forGetter(Coolant::cold),
            Codec.intRange(1, 10_000).fieldOf("power").forGetter(Coolant::power)).apply(i, Coolant::new));

    public static final DataMapType<Item, Coolant> ITEMS = DataMapType.builder(HaldenCollider.id("coolant"), Registries.ITEM, CODEC).synced(CODEC, false).build();
    public static final DataMapType<Fluid, Coolant> FLUIDS = DataMapType.builder(HaldenCollider.id("coolant"), Registries.FLUID, CODEC).synced(CODEC, false).build();
}
