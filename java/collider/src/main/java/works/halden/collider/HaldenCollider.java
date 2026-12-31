package works.halden.collider;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@Mod(HaldenCollider.ID)
public final class HaldenCollider {
    public static final String ID = "haldencollider";

    /** Sheets that can patch a scorched part. */
    public static final TagKey<Item> PATCHES = ItemTags.create(id("patches"));
    /** What a piece of the ring pushes out of the way when it is put up: earth, stone, plants. */
    public static final TagKey<Block> DIGS = net.minecraft.tags.BlockTags.create(id("ring_digs"));

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final DeferredBlock<ControllerBlock> COLLIDER_CONTROLLER = block("collider_controller", () -> new ControllerBlock(metal(MapColor.QUARTZ).lightLevel(s -> s.getValue(ControllerBlock.ACTIVE) ? 10 : 6)), Rarity.RARE);
    public static final DeferredBlock<PartBlock> BEAM_PIPE = part("beam_pipe", () -> new PartBlock(hidden(MapColor.QUARTZ), Kind.PIPE), Rarity.COMMON);
    public static final DeferredBlock<PartBlock> BENDING_MAGNET = part("bending_magnet", () -> new PartBlock(hidden(MapColor.QUARTZ), Kind.MAGNET), Rarity.UNCOMMON);
    public static final DeferredBlock<PartBlock> ACCELERATOR_CAVITY = part("accelerator_cavity", () -> new PartBlock(hidden(MapColor.QUARTZ), Kind.CAVITY), Rarity.UNCOMMON);
    public static final DeferredBlock<MachineBlock> INJECTOR = part("injector", () -> new MachineBlock(hidden(MapColor.QUARTZ), Kind.INJECTOR, InjectorBlockEntity::new), Rarity.UNCOMMON);
    public static final DeferredBlock<MachineBlock> CRYO_PUMP = part("cryo_pump", () -> new MachineBlock(hidden(MapColor.QUARTZ), Kind.PUMP, PumpBlockEntity::new), Rarity.UNCOMMON);
    public static final DeferredBlock<DetectorBlock> DETECTOR = part("detector", () -> new DetectorBlock(hidden(MapColor.QUARTZ)), Rarity.RARE);
    public static final DeferredBlock<CasingBlock> CASING = BLOCKS.register("ring_casing", () -> new CasingBlock(hidden(MapColor.QUARTZ)));
    public static final DeferredItem<ShellItem> DETECTOR_TRACKER = ITEMS.register("detector_tracker", () -> new ShellItem(new Item.Properties()));
    public static final DeferredItem<ShellItem> DETECTOR_YOKE = ITEMS.register("detector_yoke", () -> new ShellItem(new Item.Properties()));

    public static Block part(Kind kind) {
        return switch (kind) {
            case PIPE -> BEAM_PIPE.get();
            case MAGNET -> BENDING_MAGNET.get();
            case CAVITY -> ACCELERATOR_CAVITY.get();
            case INJECTOR -> INJECTOR.get();
            case DETECTOR -> DETECTOR.get();
            case PUMP -> CRYO_PUMP.get();
            case CONTROLLER -> COLLIDER_CONTROLLER.get();
        };
    }

    public static final DeferredItem<Item> STRANGE_MATTER = ITEMS.register("strange_matter", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()) {
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.haldencollider.strange_matter.tip1").withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("item.haldencollider.strange_matter.tip2").withStyle(ChatFormatting.DARK_AQUA));
        }
    });

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ControllerBlockEntity>> CONTROLLER_BE = entity("collider_controller", ControllerBlockEntity::new, COLLIDER_CONTROLLER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InjectorBlockEntity>> INJECTOR_BE = entity("injector", InjectorBlockEntity::new, INJECTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBlockEntity>> PUMP_BE = entity("cryo_pump", PumpBlockEntity::new, CRYO_PUMP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DetectorBlockEntity>> DETECTOR_BE = entity("detector", DetectorBlockEntity::new, DETECTOR);

    public static final DeferredHolder<MenuType<?>, MenuType<ControllerMenu>> CONTROLLER_MENU = MENUS.register("collider_controller",
            () -> IMenuTypeExtension.create((id, inventory, buf) -> ControllerMenu.onClient(id, inventory, buf.readBlockPos())));
    public static final DeferredHolder<MenuType<?>, MenuType<PartMenu>> PART_MENU = MENUS.register("part",
            () -> IMenuTypeExtension.create((id, inventory, buf) -> PartMenu.onClient(id, inventory, buf.readBlockPos())));

    public static final DeferredHolder<RecipeType<?>, RecipeType<CollidingRecipe>> COLLIDING = TYPES.register("colliding", () -> RecipeType.simple(id("colliding")));
    public static final DeferredHolder<RecipeSerializer<?>, CollidingRecipe.Serializer> COLLIDING_SERIALIZER = SERIALIZERS.register("colliding", CollidingRecipe.Serializer::new);

    public static final DeferredHolder<SoundEvent, SoundEvent> S_HUM = sound("hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_COLLIDE = sound("collide");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_DUMP = sound("dump");
    public static final DeferredHolder<SoundEvent, SoundEvent> S_FORM = sound("form");

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.haldencollider")).icon(() -> new ItemStack(COLLIDER_CONTROLLER.get()))
            .displayItems((params, out) -> {
                List.<Supplier<? extends net.minecraft.world.level.ItemLike>>of(COLLIDER_CONTROLLER, BEAM_PIPE, BENDING_MAGNET, ACCELERATOR_CAVITY, INJECTOR, CRYO_PUMP, DETECTOR, DETECTOR_TRACKER, DETECTOR_YOKE).forEach(b -> out.accept(new ItemStack(b.get())));
                out.accept(STRANGE_MATTER.get());
            }).build());

    public HaldenCollider(IEventBus modBus) {
        for (DeferredRegister<?> r : List.of(BLOCKS, ITEMS, ENTITIES, MENUS, TYPES, SERIALIZERS, SOUNDS, TABS)) r.register(modBus);
        modBus.addListener(HaldenCollider::capabilities);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.LevelEvent.Unload e) -> {
            if (e.getLevel() instanceof net.minecraft.world.level.Level level) Index.forget(level);
        });
        modBus.addListener((RegisterDataMapTypesEvent e) -> {
            e.register(Coolant.ITEMS);
            e.register(Coolant.FLUIDS);
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3F, 6F).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion()
                .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).isRedstoneConductor((s, l, p) -> false);
    }

    /** The blocks inside the ring. They give off a little light, so that the white shows at night. */
    private static BlockBehaviour.Properties hidden(MapColor colour) {
        return metal(colour).noLootTable().lightLevel(s -> s.getBlock() instanceof CasingBlock ? 0 : 8).isValidSpawn((s, l, p, t) -> false).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK);
    }

    private static <T extends RingBlock> DeferredBlock<T> part(String name, Supplier<T> maker, Rarity rarity) {
        DeferredBlock<T> b = BLOCKS.register(name, maker);
        ITEMS.register(name, () -> new PartItem(b.get(), new Item.Properties().rarity(rarity)));
        return b;
    }

    private static <T extends Block> DeferredBlock<T> block(String name, Supplier<T> maker, Rarity rarity) {
        DeferredBlock<T> b = BLOCKS.register(name, maker);
        ITEMS.registerSimpleBlockItem(b, new Item.Properties().rarity(rarity));
        return b;
    }

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> entity(String name, BlockEntityType.BlockEntitySupplier<T> maker, DeferredBlock<?> block) {
        return ENTITIES.register(name, () -> BlockEntityType.Builder.of(maker, block.get()).build(null));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name)));
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CONTROLLER_BE.get(), (desk, side) -> desk.energyIn);
        // every block of a piece passes things on: items to the injector, the pump and the detector, liquids to the pump, power through a cavity to the desk
        Block[] ring = {CASING.get(), INJECTOR.get(), CRYO_PUMP.get(), DETECTOR.get(), ACCELERATOR_CAVITY.get()};
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, be, side) -> {
            PartBlockEntity part = Index.partAt(level, pos);
            return part == null ? null : part.automation();
        }, ring);
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, be, side) -> Index.partAt(level, pos) instanceof PumpBlockEntity pump ? pump.fluidIn() : null, ring);
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, be, side) -> {
            Index.Found f = Index.find(level, pos);
            return f != null && f.kind() == Kind.CAVITY ? f.desk().energyIn : null;
        }, ring);
    }

    /** Silent advancements, for the quest book: haldencollider:ring, hall, collision, energy_100, energy_200, strange_matter, dump. */
    static void award(ServerPlayer player, String name) {
        AdvancementHolder a = player.server.getAdvancements().get(id(name));
        if (a != null) player.getAdvancements().award(a, "done");
    }
}
