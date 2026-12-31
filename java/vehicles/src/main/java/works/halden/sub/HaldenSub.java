package works.halden.sub;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@Mod(HaldenSub.ID)
public final class HaldenSub {
    public static final String ID = "haldensub";

    private static final ResourceKey<CreativeModeTab> TOOLS_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, ID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, ID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ID);

    /** "haldensub:sited", for the pack's own buildings: finds level ground and stands on it. */
    public static final DeferredHolder<StructureType<?>, StructureType<SitedStructure>> SITED = STRUCTURES.register("sited", () -> () -> SitedStructure.CODEC);

    public static final DeferredHolder<EntityType<?>, EntityType<SubmarineEntity>> SUBMARINE = ENTITIES.register("submarine",
            () -> EntityType.Builder.<SubmarineEntity>of(SubmarineEntity::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F).eyeHeight(1.4F).clientTrackingRange(10).updateInterval(2).build(ID + ":submarine"));

    public static final DeferredHolder<EntityType<?>, EntityType<ShipEntity>> SHUTTLE = ENTITIES.register("shuttle",
            () -> EntityType.Builder.<ShipEntity>of(ShipEntity::new, MobCategory.MISC)
                    .sized(2.6F, 2.1F).eyeHeight(1.7F).fireImmune().clientTrackingRange(12).updateInterval(2).build(ID + ":shuttle"));
    public static final DeferredHolder<EntityType<?>, EntityType<ShipEntity>> HAULER = ENTITIES.register("hauler",
            () -> EntityType.Builder.<ShipEntity>of(ShipEntity::new, MobCategory.MISC)
                    .sized(3.6F, 3.1F).eyeHeight(2.5F).fireImmune().clientTrackingRange(12).updateInterval(2).build(ID + ":hauler"));

    /** Hull integrity of a packed craft, 0 to 100. Missing means 100. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> INTEGRITY = COMPONENTS.register("integrity",
            () -> DataComponentType.<Float>builder().persistent(Codec.floatRange(0F, 100F)).networkSynchronized(ByteBufCodecs.FLOAT).build());

    /** Fuel units in the tank of a packed ship. Missing means none. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> FUEL = COMPONENTS.register("fuel",
            () -> DataComponentType.<Integer>builder().persistent(Codec.intRange(0, 1_000_000)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DeferredItem<ShipItem> SHUTTLE_ITEM = ITEMS.register("shuttle", () -> new ShipItem(ShipType.SHUTTLE, new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()));
    public static final DeferredItem<ShipItem> HAULER_ITEM = ITEMS.register("hauler", () -> new ShipItem(ShipType.HAULER, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<SubmarineItem> COPPER = item(HullType.COPPER, Rarity.COMMON);
    public static final DeferredItem<SubmarineItem> STEEL = item(HullType.STEEL, Rarity.UNCOMMON);
    public static final DeferredItem<SubmarineItem> ALLOY = item(HullType.ALLOY, Rarity.RARE);

    public static final DeferredHolder<SoundEvent, SoundEvent> S_ENGINE = sound("engine");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_CREAK = sound("creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_BUMP = sound("bump");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_LEAK = sound("leak");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_IMPLODE = sound("implode");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_REPAIR = sound("repair");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_HATCH = sound("hatch");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_THRUSTER = sound("thruster");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_LASER = sound("laser");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_REFUEL = sound("refuel");

    public HaldenSub(IEventBus modBus) {
        ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        STRUCTURES.register(modBus);
        ITEMS.register(modBus);
        SOUNDS.register(modBus);
        modBus.addListener(HaldenSub::fillTab);
        modBus.addListener(HaldenSub::capabilities);
        modBus.addListener((RegisterDataMapTypesEvent e) -> e.register(ShuttleFuel.MAP));
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToServer(ShipControls.TYPE, ShipControls.CODEC, ShipControls::handle));
        NeoForge.EVENT_BUS.register(RiderEvents.class);
    }

    public static SubmarineItem itemFor(HullType hull) {
        return switch (hull) {
            case COPPER -> COPPER.get();
            case STEEL -> STEEL.get();
            case ALLOY -> ALLOY.get();
        };
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    private static DeferredItem<SubmarineItem> item(HullType hull, Rarity rarity) {
        return ITEMS.register("submarine_" + hull.id, () -> new SubmarineItem(hull, new Item.Properties().stacksTo(1).rarity(rarity)));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name)));
    }

    private static void fillTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == TOOLS_TAB) {
            event.accept(COPPER.get());
            event.accept(STEEL.get());
            event.accept(ALLOY.get());
            event.accept(SHUTTLE_ITEM.get());
            event.accept(HAULER_ITEM.get());
        }
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        for (EntityType<? extends HaldenCraft> type : List.of(SUBMARINE.get(), SHUTTLE.get(), HAULER.get())) {
            event.registerEntity(Capabilities.ItemHandler.ENTITY, type, (craft, ctx) -> new InvWrapper(craft));
            event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, type, (craft, side) -> new InvWrapper(craft));
        }
    }
}
