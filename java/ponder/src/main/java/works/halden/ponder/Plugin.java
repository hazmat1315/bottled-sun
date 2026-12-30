package works.halden.ponder;

import java.util.LinkedHashMap;
import java.util.Map;
import net.createmod.ponder.api.registration.MultiTagBuilder;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.registration.TagBuilder;
import net.createmod.ponder.api.scene.PonderStoryBoard;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Hands everything in {@link AllScenes} to Ponder. Nothing in here needs to change to add a scene. */
public final class Plugin implements PonderPlugin {
    public static final ResourceLocation TAG = ResourceLocation.fromNamespaceAndPath(HaldenPonder.ID, "halden_works");

    @Override public String getModId() { return HaldenPonder.ID; }

    @Override public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        for (Shelf.Entry e : AllScenes.shelf().entries())
            for (String id : e.blocks())
                if (Things.exists(id)) helper.addStoryBoard(ResourceLocation.parse(id), e.schematic(), safe(e.schematic(), e.board()), TAG);
    }

    @Override public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        TagBuilder t = helper.registerTag(TAG).addToIndex()
            .title("Halden Works")
            .description("Machines, monuments and mistakes, in the order they were made");
        Item icon = Things.icon("bottledsun:bottled_sun", Items.LANTERN);
        t.item(icon, true, false).register();
        MultiTagBuilder.Tag<ResourceLocation> tag = helper.addToTag(TAG);
        Map<String, Boolean> seen = new LinkedHashMap<>();
        for (Shelf.Entry e : AllScenes.shelf().entries())
            for (String id : e.blocks())
                if (seen.put(id, true) == null && Things.exists(id) && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id))) tag.add(ResourceLocation.parse(id));
    }

    /** A scene that trips over something leaves the pictures it had got to, and a line in the log. It never takes the game with it. */
    static PonderStoryBoard safe(String name, PonderStoryBoard board) {
        return (scene, util) -> {
            try { board.program(scene, util); }
            catch (RuntimeException | LinkageError x) { HaldenPonder.LOG.error("Ponder scene {} stopped early", name, x); }
        };
    }
}
