package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Bottle Plinth and Smog Scrubber. Facts: BF_LAYERS and the plinth events in 55_factory.js, bsMinute in 50_world.js */
public final class MonumentScenes {
    private MonumentScenes() { }
    public static void shelve(Shelf s) {
        s.add("bottle_plinth/growth", MonumentScenes::bottle, "bottledsun:bottle_plinth");
        s.add("bottle_plinth/fittings", MonumentScenes::fittings, "bottledsun:bottle_plinth");
        s.add("smog_scrubber/air", MonumentScenes::scrubber, "bottledsun:smog_scrubber");
    }

    static void bottle(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "bottle_growth", "Growing the Bottle", 3, 13);
        s.b.scaleSceneView(.41f); s.b.setSceneOffsetY(-6);
        s.plate();
        s.show(s.box(9, 1, 9, 9, 2, 9), Direction.DOWN); s.wait(14);
        s.say(s.top(9, 2, 9), "Put the Bottle Plinth somewhere with a view. You are going to be looking at it for a while");
        s.frame(s.box(5, 1, 5, 13, 19, 13), "The Bottle grows here, 9 wide and 19 tall. Anything already in the way is left alone, so clear the space first", PonderPalette.GREEN);
        Vec3 c = s.mid(9, 3, 9);
        s.show(s.box(5, 1, 5, 13, 1, 13).substract(s.one(9, 1, 9)), Direction.UP); s.wait(4); s.show(ringOf(s, 2), Direction.DOWN); s.wait(4); s.show(s.box(5, 3, 5, 13, 3, 13), Direction.DOWN); s.wait(8);
        s.say(s.side(9, 3, 5, Direction.NORTH), "Every factory order you fill adds the next part. This is the first");
        s.b.rotateCameraY(90);
        int[][] steps = {{4, 5}, {6, 7}, {8, 9}, {10, 11}, {12, 14}, {15, 18}, {19, 19}};
        for (int[] q : steps) for (int y = q[0]; y <= q[1]; y++) { s.show(s.box(5, y, 5, 13, y, 13).substract(s.box(7, 7, 7, 11, 11, 11)), Direction.DOWN); s.wait(y == q[1] ? 12 : 5); }
        s.b.rotateCameraY(-90);
        s.yes(s.at(9, 19, 9)); s.wait(10);
        s.say(s.side(9, 12, 5, Direction.NORTH), "After eight orders the glass is finished. It looks a little empty, which is the point of the rest of the game");
        s.show(s.box(7, 7, 7, 11, 11, 11), Direction.DOWN); s.every(12, () -> s.dust(ParticleTypes.END_ROD, s.mid(9, 9, 9), 2.4, Vec3.ZERO, .7f, 12)); s.wait(24);
        s.say(s.mid(9, 9, 9), "The sun arrives when you light the reactor");
        s.show(s.box(0, 10, 0, 18, 10, 18).substract(s.box(5, 10, 5, 13, 10, 13)), Direction.UP); s.wait(12); s.b.rotateCameraY(45);
        s.show(s.box(0, 14, 0, 18, 14, 18).substract(s.box(5, 14, 5, 13, 14, 13)), Direction.UP); s.wait(22);
        s.say(s.side(9, 10, 2, Direction.NORTH), "Orders nine and ten add the rings");
        s.click(s.top(9, 2, 5), 60);
        s.say(c, "Creeper damage? Right-click the Plinth and it fills the gaps. Break the Plinth and the whole Bottle folds away, ready to move");
        s.done();
    }
    private static Selection ringOf(Stage s, int y) { return s.box(5, y, 5, 13, y, 13).substract(s.one(9, y, 9)); }

    static void fittings(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "bottle_fittings", "Fittings for the Bottle Plinth", 0, 5);
        s.plate();
        s.show(s.box(1, 1, 1, 3, 1, 3), Direction.UP); s.wait(5); s.show(s.box(1, 2, 1, 3, 2, 3), Direction.DOWN); s.wait(14);
        s.say(s.top(2, 2, 2), "Fittings from space go on the Plinth. Right-click with one in your hand. They work for ever, everywhere");
        fit(s, "bottledsun:upgrade_moon", "Lunar Filter Core: every Smog Scrubber works twice as hard");
        fit(s, "bottledsun:upgrade_mars", "Martian Early Warning: 90 seconds of notice before an attack, and smaller attacks");
        fit(s, "bottledsun:upgrade_venus", "Venusian Pressure Feed: the Works Intake runs at double speed");
        fit(s, "bottledsun:upgrade_mercury", "Mercurial Drive: drones bring back double");
        s.b.rotateCameraY(90); s.wait(16);
        fit(s, "bottledsun:long_ear", "The Long Ear, from the space jobs board: distress calls come twice as often");
        fit(s, "bottledsun:meteor_net", "Meteor Net: meteorites are twice as big. You asked for this");
        fit(s, "bottledsun:flare_sail", "Flare Sail: Relay Masts catch double, and every solar flare gives the Intake a free boost");
        s.done();
    }
    private static void fit(Stage s, String item, String text) {
        Vec3 up = s.top(2, 2, 2).add(0, 1.1, 0), in = s.top(2, 2, 2).add(0, .1, 0);
        var e = s.prop(up, item, .8f); s.click(s.top(2, 2, 2).add(0, .5, 0), item, 30);
        s.say(up, text, PonderPalette.BLUE);
        s.fly(e, up, in, 10, 2); s.wait(10); s.remove(e); s.dust(ParticleTypes.END_ROD, in, .3, new Vec3(0, .06, 0), 2, 8); s.wait(8);
    }

    static void scrubber(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "smog_scrubber", "Cleaning the air", 0, 7);
        s.plate();
        s.show(s.box(4, 1, 3, 5, 4, 5), Direction.DOWN); s.wait(12);
        Stage.Loop smoke = s.every(20, () -> { s.dust(ParticleTypes.CAMPFIRE_COSY_SMOKE, s.top(5, 4, 5), .2, new Vec3(-.01, .06, -.01), .6f, 20); s.dust(ParticleTypes.LARGE_SMOKE, s.top(4, 2, 5), .3, new Vec3(0, .05, 0), .4f, 20); s.dust(ParticleTypes.LARGE_SMOKE, s.top(5, 2, 3), .3, new Vec3(0, .05, 0), .4f, 20); });
        s.wait(20);
        s.say(s.top(5, 4, 5), "Anything that burns makes smog. Smog spoils the air, and it tells every raider for miles where you live", PonderPalette.RED);
        s.show(s.box(2, 1, 2, 2, 2, 2), Direction.DOWN); s.wait(6); s.show(s.one(2, 3, 2), Direction.DOWN); s.wait(14);
        s.say(s.side(2, 3, 2, Direction.WEST), "A Smog Scrubber sits on a barrel, anywhere near the factory");
        s.show(s.box(2, 1, 0, 2, 2, 1), Direction.SOUTH); s.show(s.box(3, 1, 0, 6, 1, 0).add(s.box(7, 0, 0, 7, 1, 1)), Direction.WEST); s.wait(10);
        s.feed(s.at(2, 1, 0), s.at(2, 1, 1), Direction.NORTH, 50, "bottledsun:carbon_filter"); s.wait(40);
        s.every(16, () -> s.dust(ParticleTypes.CLOUD, s.top(2, 3, 2).add(0, .1, 0), .2, new Vec3(0, .07, 0), .5f, 16));
        s.say(s.side(2, 2, 2, Direction.WEST), "It wants Carbon Filters in the barrel. One lasts about five minutes");
        s.every(18, () -> s.beam(ParticleTypes.SMOKE, s.top(5, 4, 5), s.top(2, 3, 2), .8f, 18));
        s.say(s.top(2, 3, 2), "One running Scrubber clears as much as six Blaze Burners put out");
        smoke.stop();
        s.say(s.top(2, 3, 2), "Type /smog to see how the air is doing. Clear skies mean fewer visitors", PonderPalette.GREEN);
        s.done();
    }
}
