package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Getting to the Deep, the Underworks and the Crater, and staying alive there. Facts: 56_depths.js */
public final class DepthScenes {
    private DepthScenes() { }
    public static void shelve(Shelf s) {
        s.add("dive_bell/descent", DepthScenes::bell, "bottledsun:dive_bell");
        s.add("dive_bell/arrival", DepthScenes::deep, "bottledsun:dive_bell");
        s.add("habitat_core/dome", DepthScenes::dome, "bottledsun:habitat_core");
        s.add("habitat_core/breach", DepthScenes::breach, "bottledsun:habitat_core");
        s.add("pit_cage/descent", DepthScenes::cage, "bottledsun:pit_cage");
        s.add("pit_cage/arrival", DepthScenes::underworks, "bottledsun:pit_cage");
        s.add("coolant_post/cooling", DepthScenes::coolant, "bottledsun:coolant_post");
        s.add("crater_gate/crossing", DepthScenes::crater, "bottledsun:crater_gate");
    }

    static void bell(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "dive_bell_down", "Going down to the Deep", 0, 7);
        s.plate(); s.show(s.box(0, 1, 0, 6, 1, 6), Direction.UP); s.wait(4); s.show(s.box(5, 2, 5, 5, 3, 5), Direction.DOWN); s.wait(12);
        s.show(s.one(4, 2, 3), Direction.DOWN); s.wait(6); s.dust(ParticleTypes.SPLASH, s.top(4, 1, 3), .5, new Vec3(0, .1, 0), 6, 12); s.wait(12);
        s.say(s.side(4, 2, 3, Direction.WEST), "A Dive Bell has to touch water, and it has to be in the Overworld. A pond will do");
        var hat = s.prop(s.mid(2, 3, 3), "create:copper_diving_helmet", .8f); s.wait(8);
        s.say(s.mid(2, 3, 3), "Wear a diving helmet or a sealed suit first. The Bell checks, and it does not think much of your hat");
        s.remove(hat);
        s.click(s.top(4, 2, 3), 40); s.wait(12);
        s.dust(ParticleTypes.BUBBLE_POP, s.mid(4, 2, 3), .7, new Vec3(0, .08, 0), 5, 40); s.wait(16);
        s.say(s.top(4, 2, 3), "Right-click. It takes you and whatever you are carrying");
        s.done();
    }

    static void deep(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "dive_bell_arrival", "What waits at the bottom", 0, 9);
        s.b.scaleSceneView(.85f);
        s.plate(); s.show(s.box(0, 1, 0, 8, 1, 8), Direction.UP); s.wait(5);
        s.show(s.box(1, 2, 1, 7, 2, 7), Direction.DOWN); s.wait(6); s.show(s.one(4, 3, 4), Direction.DOWN); s.wait(6);
        s.show(s.one(0, 2, 7).add(s.one(1, 2, 0)).add(s.one(8, 2, 1)).add(s.box(8, 2, 7, 8, 3, 7)), Direction.DOWN); s.wait(10);
        s.every(30, () -> { s.dust(ParticleTypes.BUBBLE_POP, s.mid(4, 5, 4), 3.5, new Vec3(0, .04, 0), .5f, 30); s.dust(ParticleTypes.LARGE_SMOKE, s.top(0, 2, 7), .2, new Vec3(0, .08, 0), 1, 30); });
        s.frame(s.box(1, 2, 1, 7, 3, 7), "You land on a lit pad with a Bell of its own. This one is free, bolted down, and always your way home", PonderPalette.GREEN);
        s.say(s.top(4, 3, 4), "Close to the pad you can breathe and the pressure leaves you alone");
        s.say(s.mid(4, 6, 4), "Further out, watch the depth in the corner of the screen. Your helmet is rated for so many metres. Past that, it hurts", PonderPalette.RED);
        s.click(s.top(4, 3, 4), 60).whileSneaking();
        s.say(s.top(4, 3, 4), "Sneak and right-click the Bell for a sea chart with something large marked on it. One Works Token");
        s.click(s.top(4, 3, 4), 50);
        s.say(s.top(4, 3, 4), "Right-click it without sneaking to go home, to the Bell you came from");
        s.done();
    }

    // ---- the dome. The same sums as BD_SHELL
    static boolean shell(int x, int y, int z) { double d = Math.sqrt(x * x + y * y + z * z); return (y == -3 ? d < 7.5 : d >= 6.5 && d < 7.5) && !(z == -7 && x == 0 && (y == -2 || y == -1)); }
    static boolean frame(int x, int y, int z) { return y < 0 || x == 0 || z == 0 || y == 4; }
    private interface Pick { boolean at(int x, int y, int z); }
    /** every block of one layer that matches, or null if there is none */
    private static Selection layer(Stage s, int y, Pick p) {
        Selection r = null;
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) if (p.at(x, y, z)) { Selection q = s.one(8 + x, 5 + y, 8 + z); r = r == null ? q : r.add(q); }
        return r;
    }
    private static boolean inside(int x, int y, int z) { return Math.sqrt(x * x + y * y + z * z) < 6.5 && y > -3 && !(x == 0 && z == 0 && y <= 0); }

    static void dome(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "habitat_dome", "A dry place on the sea floor", 0, 17);
        s.b.scaleSceneView(.5f); s.b.setSceneOffsetY(-1.5f);
        s.plate(); s.show(s.box(0, 1, 0, 16, 1, 16), Direction.UP); s.wait(4);
        s.show(s.box(0, 2, 0, 16, 4, 16), Direction.DOWN); s.wait(10);
        s.show(s.box(0, 5, 0, 16, 12, 16), Direction.DOWN); s.wait(12);
        s.say(s.top(8, 5, 8), "A Habitat Core sits on a barrel, on the bed of the Deep. It builds you a room without any sea in it");
        s.click(s.side(8, 4, 8, Direction.WEST), "create:iron_sheet", 70);
        s.say(s.side(8, 4, 8, Direction.WEST), "Put 96 Iron Sheets in the barrel, or 32 Steel Plates. Pressure Alloy counts for twelve sheets each");
        s.b.rotateCameraY(60);
        for (int y = -3; y <= 7; y++) {
            Selection f = layer(s, y, (x, h, z) -> shell(x, h, z) && frame(x, h, z)), g = layer(s, y, (x, h, z) -> shell(x, h, z) && !frame(x, h, z));
            if (f != null) s.set(f, "bottledsun:hull_plating", false);
            if (g != null) s.set(g, "bottledsun:hull_glass", false);
            s.dust(ParticleTypes.ELECTRIC_SPARK, s.mid(8, 5 + y, 8), 6, Vec3.ZERO, 3, 6);
            s.wait(8);
        }
        s.b.rotateCameraY(-60);
        s.say(s.mid(8, 11, 4), "The dome builds itself in a few seconds. It is 15 wide, and it does not ask for planning permission");
        for (int y = -1; y >= -2; y--) { Selection w = layer(s, y, DepthScenes::inside); if (w != null) s.set(w, "minecraft:air", false); s.dust(ParticleTypes.SPLASH, s.mid(8, 5 + y, 8), 5, new Vec3(0, .1, 0), 8, 10); s.wait(12); }
        s.set(s.at(8, 3, 1), "minecraft:waxed_copper_door[facing=north,half=lower]", false); s.set(s.at(8, 4, 1), "minecraft:waxed_copper_door[facing=north,half=upper]", false);
        for (int i : new int[]{4, 12}) for (int k : new int[]{4, 12}) s.set(s.at(i, 2, k), "bottledsun:hull_light", false);
        s.wait(12);
        s.say(s.side(8, 3, 1, Direction.NORTH), "Then it drains the water, turns the lights on and hangs a door");
        s.hide(s.box(0, 5, 0, 7, 12, 7).add(s.box(8, 7, 0, 12, 12, 5)), Direction.UP); s.wait(16);
        var one = s.bird(s.top(6, 2, 5), ParrotPose.DancePose::new); s.wait(6);
        s.say(s.top(6, 3, 5), "Inside you can breathe, build and keep machines at any depth");
        s.done();
        s.b.special().hideElement(one, Direction.UP);
    }

    static void breach(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "habitat_breach", "Keeping the sea outside", 0, 17);
        s.b.scaleSceneView(.5f); s.b.setSceneOffsetY(-1.5f);
        s.plate(); s.show(s.box(0, 1, 0, 16, 12, 16), Direction.UP); s.wait(20);
        s.say(s.side(8, 4, 8, Direction.WEST), "The Core keeps eating plate to hold the walls. The deeper it stands, the more it eats");
        s.say(s.top(8, 5, 8), "Right-click it for the exact rate. Steel lasts three times as long as iron");
        s.dust(ParticleTypes.SMOKE, s.top(8, 5, 8), .3, new Vec3(0, .04, 0), 1, 120);
        s.say(s.top(8, 5, 8), "Out of plate, the walls get weaker. Below 60 per cent they start to go", PonderPalette.RED);
        int[][] holes = {{4, 7, 4}, {11, 5, 3}, {4, 4, 11}, {12, 6, 11}};
        for (int[] h : holes) { s.b.world().destroyBlock(s.at(h[0], h[1], h[2])); s.dust(ParticleTypes.SPLASH, s.mid(h[0], h[1], h[2]), .3, new Vec3(0, 0, 0), 5, 40); s.wait(16); }
        Selection wet = layer(s, -2, DepthScenes::inside);
        if (wet != null) s.set(wet, "minecraft:water", false);
        s.wait(10);
        s.say(s.mid(6, 4, 4), "One pane at a time. You will hear it, and then you will feel it in your socks");
        s.b.rotateCameraY(40); s.wait(14);
        s.click(s.side(8, 4, 8, Direction.WEST), "create:iron_sheet", 60); s.wait(20);
        for (int[] h : holes) { s.set(s.at(h[0], h[1], h[2]), "bottledsun:hull_glass", true); s.wait(8); }
        if (wet != null) s.set(wet, "minecraft:air", false);
        s.yes(s.at(8, 5, 8)); s.wait(8);
        s.say(s.top(8, 5, 8), "Feed it again and it patches the holes and pumps the room dry by itself");
        s.say(s.side(8, 4, 8, Direction.WEST), "If the dome fails completely it takes 24 sheets to start again. Bring a belt, or a very good memory", PonderPalette.SLOW);
        s.done();
    }

    static void cage(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "pit_cage_down", "Going down to the Underworks", 0, 7);
        s.b.scaleSceneView(.9f); s.b.setSceneOffsetY(-1);
        s.plate(); s.show(s.box(0, 1, 0, 6, 1, 6), Direction.UP); s.wait(4);
        s.show(s.box(5, 2, 0, 6, 5, 6).add(s.box(0, 2, 5, 4, 5, 6)), Direction.DOWN); s.wait(6); s.show(s.one(4, 2, 4), Direction.DOWN); s.wait(8);
        s.show(s.one(2, 2, 2), Direction.DOWN); s.wait(14);
        s.say(s.side(2, 2, 2, Direction.WEST), "A Pit Cage only works in the Overworld, at Y 0 or lower. The cable is not that long");
        s.click(s.top(2, 2, 2), 40); s.wait(10); s.dust(ParticleTypes.LARGE_SMOKE, s.mid(2, 2, 2), .6, new Vec3(0, .05, 0), 4, 40); s.wait(16);
        s.say(s.top(2, 2, 2), "Right-click it and hold on to something. There is nothing to hold on to");
        s.say(s.side(2, 2, 2, Direction.NORTH), "It is hot down there. Pack a few Coolant Cells, or at least a bucket of water");
        s.done();
    }

    static void underworks(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "pit_cage_arrival", "What waits underneath", 0, 9);
        s.b.scaleSceneView(.85f);
        s.plate(); s.show(s.box(0, 1, 0, 8, 1, 8), Direction.UP); s.wait(5); s.show(s.box(1, 2, 1, 7, 2, 7), Direction.DOWN); s.wait(6);
        s.show(s.one(4, 3, 4), Direction.DOWN); s.wait(6); s.show(s.box(8, 2, 8, 8, 3, 8).add(s.one(0, 2, 8)).add(s.one(8, 2, 0)), Direction.DOWN); s.wait(10);
        s.every(30, () -> s.dust(ParticleTypes.ASH, s.mid(4, 5, 4), 4, new Vec3(0, .01, 0), 3, 30));
        s.frame(s.box(1, 2, 1, 7, 3, 7), "The pad down here is cool and lit, and the Cage on it takes you home", PonderPalette.GREEN);
        s.dust(ParticleTypes.FLAME, s.top(0, 1, 0), .4, new Vec3(0, .03, 0), .5f, 120);
        s.say(s.top(0, 1, 0), "Everywhere else, the heat builds up. It climbs faster the lower you go, and so does the quality of the ore", PonderPalette.RED);
        var cell = s.prop(s.mid(2, 5, 2), "bottledsun:coolant_cell", .8f);
        s.say(s.mid(2, 5, 2), "Stand in water to cool off. Coolant Cells in your pockets go off by themselves when it gets bad", PonderPalette.BLUE);
        s.remove(cell);
        s.b.rotateCameraY(-60); s.wait(16);
        s.say(s.side(8, 3, 8, Direction.NORTH), "Lost Machines are worth breaking for parts. Nobody has come back for them in forty years");
        s.click(s.top(4, 3, 4), 60).whileSneaking();
        s.say(s.top(4, 3, 4), "Sneak and right-click the Cage for a chart. One Works Token");
        s.done();
    }

    static void coolant(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "coolant_post", "Cool air in a hot place", 0, 9);
        s.b.scaleSceneView(.85f);
        s.plate(); s.show(s.box(0, 1, 0, 8, 1, 8), Direction.UP); s.wait(8); s.show(s.one(4, 2, 4), Direction.DOWN); s.wait(6); s.show(s.one(4, 3, 4), Direction.DOWN); s.wait(12);
        Stage.Loop hot = s.every(30, () -> s.dust(ParticleTypes.FLAME, s.top(8, 1, 8), .5, new Vec3(0, .03, 0), .6f, 30));
        s.say(s.side(4, 3, 4, Direction.WEST), "A Coolant Post sits on a barrel in the Underworks and keeps the air around it bearable");
        s.show(s.one(4, 2, 3), Direction.SOUTH); s.wait(8);
        for (String i : new String[]{"minecraft:packed_ice", "bottledsun:coolant_cell", "minecraft:snow_block"}) { var e = s.drop(s.mid(4, 5, 3), Vec3.ZERO, i); s.wait(16); s.remove(e); }
        hot.stop();
        s.every(20, () -> s.dust(ParticleTypes.SNOWFLAKE, s.top(4, 3, 4).add(0, .4, 0), .7, new Vec3(0, .02, 0), 1.2f, 20));
        s.say(s.side(4, 2, 3, Direction.NORTH), "It takes Coolant Cells, snow blocks or any kind of ice");
        s.say(s.side(4, 2, 4, Direction.WEST), "Blue Ice lasts five minutes, a Coolant Cell three and Packed Ice two. Snow lasts twenty seconds, which is optimistic of it");
        var p = s.bird(s.top(2, 1, 2), ParrotPose.DancePose::new);
        s.b.overlay().showOutline(PonderPalette.BLUE, "cool", s.box(0, 2, 0, 8, 3, 8), 150);
        s.say(s.top(2, 2, 2), "Your heat drops while you stand within 16 blocks. Put one at every place you work", PonderPalette.BLUE);
        s.b.special().hideElement(p, Direction.UP);
        s.done();
    }

    static void crater(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "crater_gate", "The place where it nearly worked", 0, 9);
        s.b.scaleSceneView(.85f); s.b.removeShadow();
        s.plate(); s.show(s.one(4, 3, 4), Direction.DOWN); s.wait(16);
        s.say(s.side(4, 3, 4, Direction.WEST), "The Crater Gate works from anywhere in the Overworld. Right-click it when you are dressed for it");
        String[] suit = {"mekanism:hazmat_mask", "mekanism:hazmat_gown", "mekanism:hazmat_pants", "mekanism:hazmat_boots"};
        var a = s.prop(s.mid(1, 6, 1), suit[0], .8f); s.wait(4); var c = s.prop(s.mid(1, 5, 1), suit[1], .8f); s.wait(4); var d = s.prop(s.mid(1, 4, 1), suit[2], .8f); s.wait(4); var e = s.prop(s.mid(1, 3, 1), suit[3], .8f); s.wait(6);
        s.say(s.mid(1, 5, 1), "That means all four pieces of a hazmat suit, or a MekaSuit. Three pieces is a gap with a suit around it", PonderPalette.RED);
        s.remove(a); s.remove(c); s.remove(d); s.remove(e);
        s.click(s.top(4, 3, 4), 40); s.wait(10); s.dust(ParticleTypes.REVERSE_PORTAL, s.mid(4, 3, 4), .8, new Vec3(0, .1, 0), 10, 30); s.wait(24);
        s.show(s.box(1, 1, 1, 7, 2, 7), Direction.UP); s.wait(6); s.show(s.box(8, 1, 0, 8, 2, 8).add(s.box(0, 1, 8, 7, 2, 8)), Direction.UP); s.wait(12);
        s.every(30, () -> s.dust(glow(), s.mid(4, 4, 4), 4, new Vec3(0, .02, 0), .5f, 30));
        s.say(s.top(4, 3, 4), "You weigh very little over there. Every few minutes the ground lets go altogether, so stay near something");
        s.b.rotateCameraY(70); s.wait(18);
        s.say(s.side(8, 1, 4, Direction.EAST), "If you fall off the edge you are thrown back to the pad. Even the hole does not want you");
        s.click(s.top(4, 3, 4), 50);
        s.say(s.top(4, 3, 4), "This gate is the way home. Look for Revision Eight in the middle of it all, and bring your notes");
        s.done();
    }
    private static ParticleOptions glow() { return ParticleTypes.END_ROD; }
}
