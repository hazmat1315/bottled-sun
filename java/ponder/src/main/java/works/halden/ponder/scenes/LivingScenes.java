package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Clean Bench, Ooze Bed, Black Smoker. Facts: 31_long_lines.js and startup_scripts/items5.js */
public final class LivingScenes {
    private LivingScenes() { }
    public static void shelve(Shelf s) {
        s.add("clean_bench/grades", LivingScenes::bench, "bottledsun:clean_bench");
        s.add("ooze_bed/lamps", LivingScenes::ooze, "bottledsun:ooze_bed", "bottledsun:spore_lamp");
        s.add("smoker_vent/heat", LivingScenes::smoker, "bottledsun:smoker_vent");
    }

    static void bench(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "clean_bench", "Making good chips", 0, 7);
        s.plate(); s.show(s.box(1, 1, 1, 5, 1, 5), Direction.UP); s.wait(6); s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(6); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.click(s.side(3, 2, 3, Direction.WEST), "bottledsun:doped_wafer", 70);
        s.say(s.side(3, 2, 3, Direction.WEST), "The Clean Bench sits on a barrel of Doped Wafers and cuts each one into four chips. The chips go back in the same barrel");
        var a = s.prop(s.mid(1, 4, 1), "bottledsun:chip_a", .8f); s.wait(3); var c = s.prop(s.mid(1, 3, 1).add(.5, 0, -.5), "bottledsun:chip_b", .8f); s.wait(3); var d = s.prop(s.mid(1, 2, 1).add(1, 0, -1), "bottledsun:chip_c", .8f); s.wait(6);
        s.say(s.mid(1, 4, 1), "Every chip is graded A, B or C. How clean the room is decides how many of each. It scores five points");
        s.remove(a); s.remove(c); s.remove(d);
        s.show(s.box(5, 2, 1, 5, 4, 5).add(s.box(1, 2, 5, 4, 4, 5)), Direction.DOWN); s.wait(6); s.show(s.box(1, 5, 1, 5, 5, 5), Direction.DOWN); s.wait(12); s.yes(s.at(3, 3, 3));
        s.say(s.top(3, 5, 1), "One for a roof. Any roof", PonderPalette.GREEN);
        s.click(s.side(3, 2, 3, Direction.WEST), "bottledsun:carbon_filter", 60); s.yes(s.at(3, 3, 3));
        s.say(s.side(3, 2, 3, Direction.WEST), "One for a Carbon Filter in the barrel. It lasts for about 24 wafers", PonderPalette.GREEN);
        s.dust(ParticleTypes.CLOUD, s.mid(2, 4, 2), 1.2, new Vec3(-.02, 0, -.02), .6f, 60); s.yes(s.at(3, 3, 3));
        s.say(s.mid(2, 4, 2), "One for clean air outside. If the sky is smoggy, build Smog Scrubbers", PonderPalette.GREEN);
        var p = s.bird(s.top(2, 1, 2), ParrotPose.FacePointOfInterestPose::new); s.b.special().movePointOfInterest(s.at(3, 3, 3)); s.wait(8);
        s.say(s.top(2, 2, 2), "One for nobody standing within three blocks. You are the dust", PonderPalette.RED);
        s.b.special().hideElement(p, Direction.WEST); s.wait(14); s.yes(s.at(3, 3, 3));
        s.click(s.side(3, 2, 3, Direction.WEST), "bottledsun:helium3", 60); s.yes(s.at(3, 3, 3));
        s.say(s.side(3, 2, 3, Direction.WEST), "The last one is for Helium-3, which keeps the probes cold. That one is optional", PonderPalette.BLUE);
        s.every(24, () -> s.dust(ParticleTypes.END_ROD, s.top(3, 3, 3), .3, new Vec3(0, .02, 0), .4f, 10));
        s.click(s.top(3, 3, 3), 60);
        s.say(s.top(3, 3, 3), "Right-click the Bench to see the score, and what you can expect once you have gone away");
        s.done();
    }

    static void ooze(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ooze_bed", "Farming Spore Lamps", 0, 7);
        s.plate(); s.show(s.box(0, 1, 0, 6, 1, 6), Direction.UP); s.wait(5);
        s.set(s.box(1, 3, 2, 3, 3, 2), "minecraft:water", false);
        s.show(s.box(1, 2, 2, 3, 3, 2), Direction.DOWN); s.wait(14);
        s.say(s.side(2, 2, 2, Direction.NORTH), "An Ooze Bed grows a Spore Lamp on top, as long as there is water right above it");
        int[] order = {2, 1, 3};
        for (int x : order) { s.dust(ParticleTypes.BUBBLE_POP, s.mid(x, 3, 2), .4, new Vec3(0, .04, 0), 3, 10); s.set(s.at(x, 3, 2), "bottledsun:spore_lamp[waterlogged=true]", true); s.wait(16); }
        s.say(s.mid(3, 3, 2), "Each bed averages one Lamp every two and a half minutes. They do not hurry and they do not stop");
        s.b.overlay().showControls(s.top(3, 3, 2), net.createmod.catnip.math.Pointing.DOWN, 24).leftClick(); s.wait(12);
        s.b.world().destroyBlock(s.at(3, 3, 2)); s.set(s.at(3, 3, 2), "minecraft:water", false); var e = s.drop(s.mid(3, 3, 2), new Vec3(0, .1, -.08), "bottledsun:spore_lamp"); s.wait(14);
        s.say(s.side(3, 2, 2, Direction.NORTH), "Break the Lamp and leave the Bed. It grows another", PonderPalette.GREEN); s.remove(e);
        s.show(s.one(1, 3, 3), Direction.NORTH); s.show(s.box(1, 3, 4, 1, 3, 6).add(s.box(1, 2, 7, 2, 3, 7)), Direction.NORTH); s.wait(12);
        for (int i = 0; i < 8; i++) { s.b.world().incrementBlockBreakingProgress(s.at(1, 3, 2)); s.wait(3); }
        s.b.world().destroyBlock(s.at(1, 3, 2)); s.set(s.at(1, 3, 2), "minecraft:water", false); var g = s.drop(s.mid(1, 3, 2), new Vec3(-.04, .1, -.06), "bottledsun:spore_lamp"); s.wait(12);
        s.say(s.side(1, 3, 3, Direction.WEST), "A Mechanical Drill does the picking for you"); s.remove(g);
        var o = s.prop(s.mid(4, 4, 1), "bottledsun:living_ooze_bucket", 1);
        s.say(s.mid(4, 4, 1), "Press two Lamps in a Basin for Living Ooze. It eats Spent Acid and gives you good acid back. Try not to name it");
        s.remove(o);
        s.done();
    }

    static void smoker(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "smoker_vent", "Free heat, for ever", 0, 7);
        s.plate(); s.show(s.box(0, 1, 0, 6, 1, 6), Direction.UP); s.wait(6);
        s.show(s.one(1, 2, 4).add(s.box(4, 2, 1, 5, 2, 2)).add(s.one(4, 2, 5)), Direction.DOWN); s.wait(8);
        s.every(20, () -> s.dust(ParticleTypes.LARGE_SMOKE, s.top(1, 2, 4), .25, new Vec3(0, .05, 0), .6f, 20));
        s.say(s.top(1, 2, 4), "A Black Smoker in the Deep counts as a burning Blaze Burner. It never needs feeding and it makes no smog");
        s.say(s.side(1, 2, 4, Direction.WEST), "You cannot take it home. It breaks if you try, so build the factory around it", PonderPalette.RED);
        s.show(s.one(1, 3, 4), Direction.DOWN); s.wait(5); s.show(s.one(1, 5, 4), Direction.DOWN); s.show(s.box(1, 2, 5, 1, 5, 5), Direction.NORTH); s.wait(12);
        s.b.world().modifyBlockEntity(s.at(1, 5, 4), com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity.class, m -> m.startProcessingBasin()); s.wait(20);
        s.say(s.side(1, 3, 4, Direction.WEST), "A Basin on top is a heated Basin. Everything that asks for heat works here");
        s.show(s.box(4, 3, 1, 5, 4, 2), Direction.DOWN); s.wait(6); s.show(s.one(3, 4, 1), Direction.EAST); s.show(s.box(1, 4, 0, 1, 4, 2), Direction.DOWN); s.wait(12);
        s.dust(ParticleTypes.CLOUD, s.mid(4, 5, 1), .4, new Vec3(0, .06, 0), .5f, 100);
        s.say(s.side(4, 4, 1, Direction.NORTH), "Boilers take it too. Each Smoker is one more flame under the tank, and steam engines run on it for nothing");
        s.b.rotateCameraY(-60); s.wait(10);
        s.show(s.one(4, 2, 6), Direction.NORTH); s.wait(12);
        s.dust(ParticleTypes.FLAME, s.side(4, 2, 5, Direction.NORTH), .3, new Vec3(0, 0, -.08), 1.5f, 120);
        s.say(s.side(4, 2, 5, Direction.NORTH), "Blow a fan through one and it smelts whatever is in the way");
        s.done();
    }
}
