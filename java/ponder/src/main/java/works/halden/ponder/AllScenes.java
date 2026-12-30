package works.halden.ponder;

import works.halden.ponder.scenes.ColliderScenes;
import works.halden.ponder.scenes.DepthScenes;
import works.halden.ponder.scenes.FactoryScenes;
import works.halden.ponder.scenes.IntakeScenes;
import works.halden.ponder.scenes.LivingScenes;
import works.halden.ponder.scenes.MonumentScenes;
import works.halden.ponder.scenes.SmallScenes;
import works.halden.ponder.scenes.SpaceScenes;
import works.halden.ponder.scenes.SwarmScenes;
import works.halden.ponder.scenes.ThinkingScenes;
import works.halden.ponder.scenes.WarScenes;

/** Every scene there is. New ones: write a class like the ones in scenes/, then add one line here. The order is the order in the Ponder index. */
public final class AllScenes {
    private AllScenes() { }
    public static Shelf shelf() {
        Shelf s = new Shelf();
        IntakeScenes.shelve(s);
        FactoryScenes.shelve(s);
        MonumentScenes.shelve(s);
        LivingScenes.shelve(s);
        SmallScenes.shelve(s);
        DepthScenes.shelve(s);
        WarScenes.shelve(s);
        SwarmScenes.shelve(s);
        SpaceScenes.shelve(s);
        ColliderScenes.shelve(s);
        ThinkingScenes.shelve(s);
        return s;
    }
}
