package works.halden.ponder;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import works.halden.ponder.scenes.MekBasicScenes;
import works.halden.ponder.scenes.MekChemistryScenes;
import works.halden.ponder.scenes.MekLogisticsScenes;
import works.halden.ponder.scenes.MekOreScenes;
import works.halden.ponder.scenes.MekReactorScenes;
import works.halden.ponder.scenes.MekStructureScenes;

/** The scenes about Mekanism, on two shelves of their own in the Ponder index. Without Mekanism there is nothing here. */
public final class MekPlugin implements PonderPlugin {
    private static final boolean THERE = Things.exists("mekanism:metallurgic_infuser");
    private record Room(ResourceLocation tag, String title, String about, String icon, Shelf shelf) { }
    private static final List<Room> ROOMS = List.of(
        room("mek_machines", "Mekanism: Machines", "Ore, alloys, acids, and the pipes between them", "mekanism:metallurgic_infuser", s -> { MekBasicScenes.shelve(s); MekOreScenes.shelve(s); MekLogisticsScenes.shelve(s); MekChemistryScenes.shelve(s); }),
        room("mek_reactors", "Mekanism: Reactors", "Things that are built out of many blocks and should not be stood in", "mekanismgenerators:fusion_reactor_controller", s -> { MekReactorScenes.shelve(s); MekStructureScenes.shelve(s); }));
    private static Room room(String id, String title, String about, String icon, java.util.function.Consumer<Shelf> fill) { Shelf s = new Shelf(); fill.accept(s); return new Room(ResourceLocation.fromNamespaceAndPath(HaldenPonder.ID, id), title, about, icon, s); }

    @Override public String getModId() { return HaldenPonder.ID; }
    @Override public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        if (THERE) for (Room r : ROOMS) for (Shelf.Entry e : r.shelf.entries()) for (String id : e.blocks()) if (Things.exists(id)) helper.addStoryBoard(ResourceLocation.parse(id), e.schematic(), Plugin.safe(e.schematic(), e.board()), r.tag);
    }
    @Override public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        if (THERE) for (Room r : ROOMS) {
            helper.registerTag(r.tag).addToIndex().title(r.title).description(r.about).item(Things.icon(r.icon, Items.IRON_BLOCK), true, false).register();
            Set<String> ids = new LinkedHashSet<>(); for (Shelf.Entry e : r.shelf.entries()) ids.addAll(e.blocks());
            var tag = helper.addToTag(r.tag); for (String id : ids) if (BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id))) tag.add(ResourceLocation.parse(id));
        }
    }
}
