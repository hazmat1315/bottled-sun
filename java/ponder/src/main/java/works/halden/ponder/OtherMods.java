package works.halden.ponder;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import works.halden.ponder.scenes.AeBasics;
import works.halden.ponder.scenes.AeCrafting;
import works.halden.ponder.scenes.AeFar;
import works.halden.ponder.scenes.AeMaking;
import works.halden.ponder.scenes.AirScenes;
import works.halden.ponder.scenes.CcScenes;

/** Scenes about other people's blocks. Every mod gets a page of its own in the Ponder index. A mod that is not installed has no page and no scenes */
public final class OtherMods implements PonderPlugin {
    private record Page(ResourceLocation tag, String icon, String title, String about, Shelf shelf) {
        boolean open() { return Things.exists(icon); }
    }
    private static final List<Page> PAGES = new ArrayList<>();
    /** @param icon a block or item of the mod. It is the picture on the page, and if it does not exist the page is left out */
    @SafeVarargs private static void page(String id, String icon, String title, String about, Consumer<Shelf>... scenes) {
        Shelf s = new Shelf(); for (Consumer<Shelf> c : scenes) c.accept(s);
        PAGES.add(new Page(ResourceLocation.fromNamespaceAndPath(HaldenPonder.ID, id), icon, title, about, s));
    }
    static {
        page("applied_energistics", "ae2:controller", "Applied Energistics", "All of your things in one place, and a machine that makes more of them", AeBasics::shelve, AeMaking::shelve, AeCrafting::shelve, AeFar::shelve);
        page("computers", "computercraft:computer_advanced", "Computers", "Little programs that watch the factory while you do something else", CcScenes::shelve);
        page("air_defence", "ballistix:radar", "Turrets and Radar", "For when the hills start shooting back", AirScenes::shelve);
    }

    @Override public String getModId() { return HaldenPonder.ID; }

    @Override public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        for (Page p : PAGES) if (p.open()) for (Shelf.Entry e : p.shelf().entries()) for (String id : e.blocks())
            if (Things.exists(id)) helper.addStoryBoard(ResourceLocation.parse(id), e.schematic(), Plugin.safe(e.schematic(), e.board()), p.tag());
    }

    @Override public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        for (Page p : PAGES) {
            if (!p.open()) continue;
            helper.registerTag(p.tag()).addToIndex().title(p.title()).description(p.about()).item(Things.icon(p.icon(), Items.BOOK), true, false).register();
            Set<String> ids = new LinkedHashSet<>(); for (Shelf.Entry e : p.shelf().entries()) ids.addAll(e.blocks());
            var tag = helper.addToTag(p.tag()); for (String id : ids) if (BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id))) tag.add(ResourceLocation.parse(id));
        }
    }
}
