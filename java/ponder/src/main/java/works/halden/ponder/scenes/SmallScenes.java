package works.halden.ponder.scenes;

import java.util.ArrayList;
import java.util.List;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** The Reducer, the Small and the Chip Mask. Facts: 62_small.js */
public final class SmallScenes {
    private SmallScenes() { }
    public static void shelve(Shelf s) {
        s.add("reducer/trip", SmallScenes::trip, "bottledsun:reducer");
        s.add("reducer/mask", SmallScenes::mask, "bottledsun:reducer", "bottledsun:clean_bench");
    }

    static void trip(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "reducer", "Going somewhere very small", 0, 9);
        s.b.scaleSceneView(.85f);
        s.plate(); s.show(s.box(3, 1, 3, 5, 1, 5), Direction.UP); s.wait(6); s.show(s.one(4, 2, 4), Direction.DOWN); s.wait(14);
        s.say(s.side(4, 2, 4, Direction.WEST), "Place a Reducer anywhere, then empty eight inventory slots. The tools you are given need somewhere to go");
        var you = s.bird(s.top(3, 1, 3), ParrotPose.FacePointOfInterestPose::new); s.b.special().movePointOfInterest(s.at(4, 2, 4)); s.wait(14);
        s.click(s.top(4, 2, 4), 60); s.wait(10);
        s.dust(ParticleTypes.REVERSE_PORTAL, s.mid(3, 2, 3), .5, Vec3.ZERO, 5, 40);
        s.say(s.top(4, 2, 4), "Right-click it. You shrink for a second and a half, and then you are about four microns tall");
        s.b.special().hideElement(you, Direction.DOWN); s.wait(14);
        s.hide(s.box(3, 1, 3, 5, 2, 5), Direction.DOWN); s.b.rotateCameraY(180); s.wait(22);   // down there the desk is on the south side, and the lettering is meant to be read from it
        // the die is kept three blocks up in the schematic, and comes down to the floor here
        var die = s.piece(s.box(0, 4, 0, 8, 4, 7).add(s.box(0, 4, 8, 8, 5, 8)).add(s.one(1, 5, 4)).add(s.one(4, 5, 4)).add(s.one(7, 5, 4)), Direction.UP);
        List<ElementLink<WorldSectionElement>> wires = new ArrayList<>();
        s.b.world().moveSection(die, new Vec3(0, -3, 0), 0); s.wait(16);
        var there = s.bird(s.top(4, 1, 6), ParrotPose.FacePointOfInterestPose::new); s.b.special().movePointOfInterest(s.at(4, 2, 2)); s.wait(14);
        s.say(s.top(4, 1, 2), "This is a silicon chip, and the wiring is up to you. There is one for the whole world, so friends can help");
        for (int x : new int[]{2, 3, 5, 6}) { var t = s.piece(s.one(x, 5, 4), Direction.DOWN); wires.add(t); s.b.world().moveSection(t, new Vec3(0, -3, 0), 0); s.wait(7); }
        s.wait(8);
        s.say(s.mid(3, 2, 4), "Join the parts with Trace in the order the board gives you. Wires join anything they touch");
        for (int x = 1; x <= 7; x++) { if (x == 7 || x == 4 || x == 1) s.tweak(s.at(x, 5, 4), "lit", "true"); s.dust(ParticleTypes.ELECTRIC_SPARK, s.mid(x, 2, 4), .2, Vec3.ZERO, 2, 5); s.wait(6); }
        s.yes(s.at(7, 2, 4));
        s.say(s.top(7, 2, 4), "Right-click the air with the Probe to test it. A design that works gives you a Chip Mask", PonderPalette.GREEN);
        s.say(s.top(4, 2, 4), "Then make it faster, cooler and smaller. You can fly down here, and it is easier from above");
        s.b.overlay().showOutline(PonderPalette.OUTPUT, "home", s.one(1, 2, 8), 130); s.click(s.top(1, 2, 8), 60);
        s.say(s.side(1, 2, 8, Direction.SOUTH), "To leave, right-click the Way Home at the left end of the desk, or type /small home", PonderPalette.OUTPUT);
        s.b.special().hideElement(there, Direction.UP); s.wait(12);
        s.b.world().hideIndependentSection(die, Direction.DOWN); for (var t : wires) s.b.world().hideIndependentSection(t, Direction.DOWN); s.b.rotateCameraY(180); s.wait(22);
        s.show(s.box(3, 1, 3, 5, 2, 5), Direction.UP); s.wait(12);
        s.dust(ParticleTypes.REVERSE_PORTAL, s.mid(3, 2, 3), .5, Vec3.ZERO, 5, 20); s.wait(8); s.bird(s.top(3, 1, 3), ParrotPose.FaceCursorPose::new); s.wait(14);
        s.say(s.top(3, 2, 3), "You come back to the spot you left, at your usual height");
        s.done();
    }

    static void mask(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "chip_mask", "What the trip was for", 0, 7);
        s.plate(); s.show(s.box(3, 1, 3, 3, 2, 3), Direction.DOWN); s.wait(8); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        var m = s.prop(s.mid(1, 3, 5), "bottledsun:mask", 1); s.wait(6);
        s.say(s.mid(1, 3, 5), "A Chip Mask is your own design from the Small, on a sheet of glass");
        s.fly(m, s.mid(1, 3, 5), s.mid(2, 2, 3), 16, 1); s.wait(16); s.remove(m); s.click(s.side(3, 2, 3, Direction.WEST), "bottledsun:mask", 70); s.yes(s.at(3, 2, 3));
        s.say(s.side(3, 2, 3, Direction.WEST), "Put it in the barrel under a Clean Bench and leave it there. It never wears out");
        s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 6).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH); s.wait(12);
        s.feed(s.at(0, 1, 3), s.at(2, 1, 3), Direction.WEST, 40, "bottledsun:doped_wafer"); s.wait(30);
        s.every(40, () -> s.dust(ParticleTypes.END_ROD, s.top(3, 3, 3), .2, new Vec3(0, .02, 0), 1, 8));
        s.say(s.top(2, 1, 3), "Send in Doped Wafers as usual. The Bench now cuts every one of them to your design");
        s.b.rotateCameraY(25); s.wait(12);
        s.show(s.box(3, 1, 0, 3, 2, 2), Direction.SOUTH); s.show(s.box(4, 1, 2, 6, 1, 2).add(s.box(7, 0, 2, 7, 1, 3)), Direction.WEST); s.wait(12);
        s.drain(s.at(3, 1, 2), s.at(3, 1, 1), Direction.SOUTH, 26, "bottledsun:chip_a", "bottledsun:chip_s", "bottledsun:chip_a", "bottledsun:chip_b");
        s.say(s.side(3, 2, 2, Direction.NORTH), "Some chips come out Grade S. One of those makes circuit boards or processors by the handful", PonderPalette.OUTPUT);
        s.say(s.top(3, 3, 3), "A faster design makes more Grade S, a cooler one has fewer duds, and a smaller one gets more chips out of each wafer");
        s.say(s.side(3, 2, 3, Direction.WEST), "When you beat your own design you get a better mask. With several in the barrel, the Bench uses the best one", PonderPalette.GREEN);
        s.done();
    }
}
