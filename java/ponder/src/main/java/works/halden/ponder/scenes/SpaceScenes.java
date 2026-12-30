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

/** Relay Mast, Star Gate, Ignition Dock, Star Uplink. Facts: 61_space_life.js and 59_longdark.js */
public final class SpaceScenes {
    private SpaceScenes() { }
    public static void shelve(Shelf s) {
        s.add("relay_mast/jobs", SpaceScenes::jobs, "bottledsun:relay_mast");
        s.add("relay_mast/jobs", SpaceScenes::flares, "bottledsun:relay_mast");
        s.add("star_gate/ring", SpaceScenes::gate, "bottledsun:star_gate");
        s.add("ignition_dock/relight", SpaceScenes::dock, "bottledsun:ignition_dock");
        s.add("star_uplink/post", SpaceScenes::uplink, "bottledsun:star_uplink");
    }

    static void jobs(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "relay_jobs", "Work has followed you to space", 0, 7);
        s.plate(); s.show(s.box(0, 1, 0, 6, 1, 6), Direction.UP); s.wait(4); s.show(s.box(6, 2, 5, 6, 2, 6), Direction.DOWN); s.wait(6); s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(6); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.click(s.top(3, 3, 3), 70);
        s.say(s.top(3, 3, 3), "Right-click a Relay Mast for the jobs board. Goods to deliver that you are carrying are handed over at the same time");
        s.say(s.side(3, 3, 3, Direction.WEST), "There are always three jobs. They never expire, and you can swap three a day");
        s.show(s.one(3, 2, 2), Direction.SOUTH); s.wait(8);
        for (int i = 0; i < 2; i++) { var e = s.drop(s.mid(3, 5, 2), Vec3.ZERO, "create:iron_sheet"); s.wait(16); s.remove(e); }
        s.dust(ParticleTypes.END_ROD, s.top(3, 3, 3), .1, new Vec3(0, .15, 0), 2, 20);
        s.say(s.side(3, 2, 3, Direction.WEST), "Stand the Mast on a barrel and belts, hoppers and pipes can do the delivering");
        s.say(s.top(3, 3, 3), "One Mast on every planet is a good start. One at home works as well");
        s.done();
    }

    static void flares(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "relay_flares", "Catching a solar flare", 0, 7);
        s.plate(); s.show(s.box(0, 1, 0, 6, 2, 6), Direction.UP); s.wait(8); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.click(s.side(3, 2, 3, Direction.WEST), "bottledsun:flare_flask", 70);
        s.say(s.side(3, 2, 3, Direction.WEST), "Put Empty Flare Flasks in the barrel under the Mast. The Mast needs open sky");
        s.every(20, () -> { for (int i = 0; i < 3; i++) s.beam(ParticleTypes.END_ROD, new Vec3(1 + i * 2, 12, -1), new Vec3(2 + i, 1, 3.5), 1.4f, 20); });
        s.say(s.mid(3, 6, 1), "In orbit and on Mercury the sun sometimes loses its temper for a minute. Get under a solid roof. Glass does not count", PonderPalette.RED);
        for (int i = 0; i < 3; i++) { s.beam(ParticleTypes.ELECTRIC_SPARK, new Vec3(3.5, 9, 3.5), s.top(3, 3, 3), 12, 8); s.yes(s.at(3, 3, 3)); s.wait(20); }
        s.stopAll();
        var f = s.prop(s.mid(1, 4, 1), "bottledsun:flare_flask_full", .9f);
        s.say(s.mid(1, 4, 1), "The Mast fills one Flask every ten seconds. On Venus, lightning does the same");
        s.say(s.mid(1, 4, 1), "Use a Bottled Flare anywhere and the Works Intake runs at double speed for three minutes. You get the Flask back", PonderPalette.GREEN);
        s.remove(f);
        s.done();
    }

    static void gate(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "star_gate", "Opening the Long Dark", 0, 11);
        s.b.scaleSceneView(.7f); s.b.setSceneOffsetY(-1.5f);
        s.plate(); s.show(s.one(5, 1, 5), Direction.DOWN); s.wait(14);
        s.say(s.top(5, 1, 5), "A Star Gate can stand in the open anywhere you like. Leave it plenty of room");
        s.b.overlay().showOutline(PonderPalette.GREEN, "room", s.box(1, 1, 5, 9, 9, 5), 120);
        s.say(s.mid(5, 6, 5), "The ring is 9 wide and 9 tall, with the Gate at the bottom. Anything in the way leaves a hole in it", PonderPalette.GREEN);
        for (int y = 1; y <= 9; y++) { int h = y; Selection r = pick(s, h, true); if (r != null) s.show(r, Direction.DOWN); s.dust(ParticleTypes.PORTAL, s.mid(5, h, 5), 3.5, Vec3.ZERO, 4, 6); s.wait(5); }
        s.wait(10);
        for (int y = 2; y <= 8; y++) { Selection r = pick(s, y, false); if (r != null) s.show(r, Direction.SOUTH); s.wait(3); }
        s.every(24, () -> s.dust(ParticleTypes.REVERSE_PORTAL, s.mid(5, 5, 5), 2.6, new Vec3(0, 0, -.05), 1.5f, 24));
        s.wait(14);
        s.say(s.mid(5, 5, 5), "Walk through it, or right-click the Gate. On the other side it is very dark and there are eight dead suns");
        s.say(s.side(5, 1, 5, Direction.NORTH), "Break the Gate and the ring folds away with it. If a piece is missing, place the Gate again");
        s.done();
    }
    private static Selection pick(Stage s, int y, boolean rim) {
        Selection r = null;
        for (int a = -4; a <= 4; a++) { double d = Math.hypot(a, y - 5); if ((a != 0 || y != 1) && d < 4.5 && (d >= 3.5) == rim) { Selection q = s.one(5 + a, y, 5); r = r == null ? q : r.add(q); } }
        return r;
    }

    static void dock(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ignition_dock", "Relighting a dead sun", 0, 12);
        s.b.scaleSceneView(.62f); s.b.setSceneOffsetY(-2.5f); s.b.removeShadow();
        s.show(s.box(1, 1, 1, 6, 1, 6), Direction.UP); s.wait(5); s.show(s.box(2, 2, 2, 4, 2, 4).add(s.box(1, 2, 6, 1, 4, 6)).add(s.one(6, 2, 1)), Direction.DOWN); s.wait(5); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(6);
        s.show(s.box(5, 3, 5, 11, 9, 11), Direction.DOWN); s.wait(16);
        s.say(s.mid(8, 6, 8), "Every dead sun has an island with a Broken Dock on it");
        s.click(s.top(3, 3, 3), "bottledsun:ignition_dock", 40); s.wait(20); s.set(s.at(3, 3, 3), "bottledsun:ignition_dock", true); s.wait(14);
        s.say(s.top(3, 3, 3), "Right-click it with an Ignition Dock. The sun wakes up enough to say what it wants. The Dock stays there for good");
        String[] food = {"tfmg:plastic_sheet", "tfmg:rubber_sheet", "mekanism:hdpe_sheet"};
        int[] n = {0};
        Stage.Loop eat = s.every(30, () -> { var e = s.prop(s.top(3, 3, 3), food[n[0]++ % 3], .6f); s.fly(e, s.top(3, 3, 3), s.mid(7, 6, 7), 24, 1); s.after(26, () -> s.remove(e)); });
        s.frame(s.box(2, 2, 2, 4, 2, 4), "Put the goods in the nine barrels under the Dock, or send them from home with a Star Uplink", PonderPalette.GREEN);
        s.say(s.mid(6, 5, 6), "It eats an order bit by bit, whether you watch or not. Each sun has its own strange rule, and playing along makes it eat much faster");
        eat.stop(); s.wait(30);
        s.click(s.top(3, 3, 3), "bottledsun:bottled_star", 50); s.wait(14);
        s.say(s.top(3, 3, 3), "When it is full, right-click the Dock with one Bottled Star. This part you do by hand", PonderPalette.BLUE);
        var star = s.prop(s.top(3, 3, 3).add(0, .4, 0), "bottledsun:bottled_star", 1); s.fly(star, s.top(3, 3, 3).add(0, .4, 0), s.mid(8, 6, 8), 40, 2); s.beam(ParticleTypes.END_ROD, s.top(3, 3, 3), s.mid(8, 6, 8), 2, 40); s.wait(40); s.remove(star);
        for (int r = 0; r <= 3; r++) for (int k = -1; k <= 1; k += 2) {
            if (r == 0 && k > 0) continue;
            Selection q = ball(s, r * k); if (q != null) s.set(q, "bottledsun:sun_2", true); s.wait(6);
        }
        s.dust(ParticleTypes.END_ROD, s.mid(8, 6, 8), 3.5, Vec3.ZERO, 6, 60); s.wait(20);
        s.say(s.mid(8, 6, 8), "Stand back and enjoy it. It stays lit, and it gives you something for good", PonderPalette.GREEN);
        s.done();
    }
    private static Selection ball(Stage s, int y) {
        Selection r = null;
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.sqrt(x * x + y * y + z * z) < 3.3) { Selection q = s.one(8 + x, 6 + y, 8 + z); r = r == null ? q : r.add(q); }
        return r;
    }

    static void uplink(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "star_uplink", "Post for a dead sun", 0, 9);
        s.b.scaleSceneView(.85f);
        s.plate(); s.show(s.box(3, 1, 3, 5, 1, 5), Direction.UP); s.wait(4); s.show(s.box(3, 2, 3, 5, 2, 5), Direction.DOWN); s.wait(6); s.show(s.one(4, 3, 4), Direction.DOWN); s.wait(14);
        s.frame(s.box(3, 2, 3, 5, 2, 5), "The Star Uplink goes on the middle of nine barrels, just like the Works Intake. It works from any world", PonderPalette.GREEN);
        s.show(s.box(0, 1, 4, 2, 2, 4), Direction.EAST); s.show(s.box(0, 1, 5, 0, 1, 8).add(s.box(0, 0, 9, 1, 1, 9)), Direction.NORTH); s.wait(10);
        s.feed(s.at(0, 1, 4), s.at(2, 1, 4), Direction.WEST, 26, "mekanism:ingot_steel", "tfmg:plastic_sheet", "create:brass_sheet"); s.wait(26);
        s.every(60, () -> s.dust(ParticleTypes.END_ROD, s.top(4, 3, 4), .15, new Vec3(0, .25, 0), 2, 16));
        s.say(s.top(2, 1, 4), "Whatever a waiting sun needs is taken from the barrels and arrives at once. The rest stays put");
        s.b.effects().createRedstoneParticles(s.at(4, 3, 4), 0xFFD24A, 20);
        s.say(s.side(4, 3, 4, Direction.WEST), "It also wants a great deal of power by cable, 250 million FE a bite on Medium. This is what the swarm was for", PonderPalette.RED);
        s.click(s.top(4, 3, 4), 60);
        s.say(s.top(4, 3, 4), "Right-click to send everything to one sun. Left alone, it feeds whichever one is hungry");
        s.done();
    }
}
