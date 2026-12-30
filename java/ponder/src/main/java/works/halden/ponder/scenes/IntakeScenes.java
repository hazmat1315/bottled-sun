package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Works Intake. Facts: bfIntake and bfDone in 55_factory.js */
public final class IntakeScenes {
    private IntakeScenes() { }
    public static void shelve(Shelf s) {
        s.add("intake/orders", IntakeScenes::orders, "bottledsun:intake");
        s.add("intake/seals", IntakeScenes::seals, "bottledsun:intake");
    }

    static void orders(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "intake_orders", "Filling a factory order", 0, 9);
        s.b.scaleSceneView(.85f);
        s.plate();
        s.show(s.box(3, 1, 3, 5, 1, 5), Direction.UP); s.wait(6);
        s.show(s.box(3, 2, 3, 5, 2, 5), Direction.DOWN); s.wait(12);
        s.show(s.one(4, 3, 4), Direction.DOWN); s.wait(16);
        s.frame(s.box(3, 2, 3, 5, 2, 5), "The Works Intake goes on the middle of nine barrels. It eats out of all of them", PonderPalette.GREEN);
        s.click(s.top(4, 3, 4), 50); s.wait(8);
        s.say(s.top(4, 3, 4), "Right-click it to see what the current order wants, and how much is left");

        s.show(s.box(0, 1, 4, 2, 2, 4), Direction.EAST); s.show(s.box(0, 0, 9, 1, 1, 9).add(s.box(0, 1, 5, 0, 1, 8)), Direction.WEST); s.wait(6);
        s.show(s.box(4, 1, 0, 4, 2, 2), Direction.SOUTH); s.show(s.box(5, 1, 0, 8, 1, 0).add(s.box(9, 0, 0, 9, 1, 1)), Direction.WEST); s.wait(14);
        Stage.Loop a = s.feed(s.at(0, 1, 4), s.at(2, 1, 4), Direction.WEST, 24, "create:iron_sheet", "create:iron_sheet", "create:copper_sheet");
        s.wait(10);
        Stage.Loop c = s.feed(s.at(4, 1, 0), s.at(4, 1, 2), Direction.NORTH, 24, "create:andesite_alloy");
        s.wait(30);
        s.say(s.top(2, 1, 4), "Belts and funnels fill the barrels. Which barrel gets what does not matter");
        Stage.Loop fx = s.every(60, () -> s.dust(ParticleTypes.ELECTRIC_SPARK, s.top(4, 3, 4).add(0, .1, 0), .25, new Vec3(0, .05, 0), 2, 6));
        s.say(s.top(4, 3, 4), "Up to once every ten seconds it takes one full set. For the first order that is 3 Iron Sheets, 2 Copper Sheets and 4 Andesite Alloy");
        s.b.rotateCameraY(60);
        s.wait(20);

        s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(10);
        for (int i = 0; i < 3; i++) { var e = s.drop(s.mid(3, 6, 3), new Vec3(0, 0, 0), "create:copper_sheet"); s.wait(14); s.remove(e); }
        s.say(s.side(3, 3, 3, Direction.NORTH), "Hoppers, pipes and storage networks all work too. Carrying it in by hand also works, but the belts will talk about you");
        s.b.rotateCameraY(-60);
        c.stop(); s.wait(26); s.clear(s.at(4, 1, 2)); fx.stop();
        s.dust(ParticleTypes.SMOKE, s.top(4, 3, 4), .2, new Vec3(0, .03, 0), .5f, 80);
        s.say(s.mid(4, 1, 1), "If one part runs out, the whole order waits for it. The slowest line sets the pace", PonderPalette.RED);
        s.done();
    }

    static void seals(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "intake_seals", "Works Seals, and how to get them out", 0, 9);
        s.b.scaleSceneView(.85f);
        s.plate();
        s.show(s.box(3, 1, 3, 5, 2, 5).substract(s.box(4, 1, 4, 4, 2, 4)), Direction.UP); s.wait(5);
        s.show(s.box(3, 3, 3, 5, 3, 5), Direction.DOWN); s.wait(5);
        s.show(s.one(4, 4, 4), Direction.DOWN); s.wait(14);
        s.dust(ParticleTypes.FIREWORK, s.top(4, 4, 4), .4, new Vec3(0, .12, 0), 3, 14);
        s.yes(s.at(4, 4, 4));
        var seal = s.prop(s.top(4, 4, 4).add(0, .7, 0), "bottledsun:seal_1", .9f);
        s.say(s.top(4, 4, 4), "When an order is full you get a new perk, and a few Works Seals drop into the middle barrel");
        s.say(s.top(4, 4, 4).add(0, .7, 0), "The next Core needs one Seal every time you make it, so you will want more than a few");
        s.fly(seal, s.top(4, 4, 4).add(0, .7, 0), s.mid(4, 3, 4), 12, 1); s.wait(12); s.remove(seal);
        s.click(s.top(4, 4, 4), 60); s.wait(6);
        s.say(s.top(4, 4, 4), "Between orders it makes spare Seals: one for every five sets. Right-click to choose which Seal, or to give it a rest");

        s.b.rotateCameraY(-35); s.wait(18);
        s.show(s.box(1, 1, 4, 4, 1, 4), Direction.UP); s.show(s.box(4, 1, 5, 4, 1, 8).add(s.box(4, 0, 9, 5, 1, 9)), Direction.NORTH); s.wait(6);
        s.show(s.box(0, 1, 4, 0, 2, 4), Direction.DOWN); s.show(s.one(1, 2, 4), Direction.DOWN); s.wait(6);
        s.show(s.one(4, 2, 4), Direction.UP); s.wait(12);
        int[] n = {0};
        s.every(46, () -> { if (n[0]++ > 0) { s.b.world().removeItemsFromBelt(s.at(1, 1, 4)); s.b.world().flapFunnel(s.at(1, 2, 4), false); } s.b.world().createItemOnBelt(s.at(4, 1, 4), Direction.UP, works.halden.ponder.Things.item("bottledsun:seal_1")); });
        s.say(s.side(4, 2, 4, Direction.WEST), "A brass funnel under the middle barrel takes them out");
        s.click(s.side(4, 2, 4, Direction.WEST), "bottledsun:seal_1", 60);
        s.say(s.side(4, 2, 4, Direction.WEST), "Put a Seal in its filter slot, or it will politely empty the whole Intake", PonderPalette.RED);
        s.done();
    }
}
