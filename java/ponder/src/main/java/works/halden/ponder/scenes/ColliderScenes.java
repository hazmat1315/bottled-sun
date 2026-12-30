package works.halden.ponder.scenes;

import java.util.ArrayList;
import java.util.List;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** The Halden Collider. Facts: section A of book/ch_l_collider.txt. Nothing in here needs the mod itself: its blocks go by name like all the others */
public final class ColliderScenes {
    private ColliderScenes() { }
    private static final String C = "haldencollider:";
    private static final ParticleOptions TEAL = new DustParticleOptions(new Vector3f(.35f, .95f, .8f), 1.2f), RED = new DustParticleOptions(new Vector3f(.95f, .3f, .2f), 1.2f), BLUE = new DustParticleOptions(new Vector3f(.35f, .8f, 1), 1.1f), GOLD = new DustParticleOptions(new Vector3f(1, .75f, .3f), 1.1f);

    public static void shelve(Shelf s) {
        s.add("collider/ring", ColliderScenes::ring, C + "collider_controller", C + "beam_pipe", C + "bending_magnet", C + "injector", C + "accelerator_cavity", C + "cryo_pump");
        s.add("collider/hall", ColliderScenes::hall, C + "detector", C + "detector_tracker", C + "detector_yoke", C + "collider_controller");
        s.add("collider/cold", ColliderScenes::cold, C + "cryo_pump", C + "accelerator_cavity", C + "injector", C + "collider_controller", C + "detector", C + "detector_tracker", C + "detector_yoke", C + "beam_pipe", C + "bending_magnet");
    }

    static void ring(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "collider_ring", "Closing a ring", 0, 9);
        s.b.scaleSceneView(.8f); s.b.setSceneOffsetY(-1);
        s.plate();
        s.show(s.box(0, 1, 0, 8, 2, 8), Direction.UP); s.wait(8);
        for (int i = 0; i < 8; i++) {   // all four sides grow at once, each from its own corner. The machines are left out
            for (BlockPos p : List.of(s.at(i, 3, 0), s.at(8, 3, i), s.at(8 - i, 3, 8), s.at(0, 3, 8 - i))) if (!machine(p)) s.show(s.one(p.getX(), p.getY(), p.getZ()), Direction.DOWN);
            s.wait(4);
        }
        s.wait(8);
        s.say(s.top(3, 3, 0), "Lay Beam Pipe in a loop, all on one level. It joins up by itself, and a wrench turns any piece that guessed wrong");
        s.click(s.top(0, 3, 0), C + "bending_magnet", 60); s.wait(14);
        String[] shape = {"se", "sw", "nw", "ne"}; int[][] at = {{0, 0}, {8, 0}, {8, 8}, {0, 8}};
        for (int i = 0; i < 4; i++) { s.set(s.at(at[i][0], 3, at[i][1]), C + "bending_magnet[shape=" + shape[i] + ",scorched=false]", true); s.wait(8); }
        s.say(s.top(0, 3, 0), "Put a Bending Magnet in every corner. Right-click a corner pipe with one and the two change places");
        s.show(s.one(4, 3, 0), Direction.DOWN); s.wait(14);
        s.say(s.side(4, 3, 0, Direction.NORTH), "One Collider Desk goes in the ring like any other piece. Its screen has a map, and a list of what is still wrong");
        s.say(s.side(4, 3, 0, Direction.NORTH), "Click a line of that list and the place lights up red, which saves you walking round to look");
        s.show(s.one(0, 3, 4), Direction.DOWN); s.wait(14);
        s.say(s.side(0, 3, 4, Direction.WEST), "One Injector, for whatever you want to collide. Belts, funnels, hoppers and pipes can all fill it");
        s.show(s.one(2, 3, 0), Direction.DOWN); s.wait(4); s.show(s.one(6, 3, 0), Direction.DOWN); s.wait(4); s.show(s.one(8, 3, 3), Direction.DOWN); s.show(s.one(8, 3, 5), Direction.DOWN); s.wait(14);
        s.say(s.top(2, 3, 0), "Accelerator Cavities make the beam strong. Four times as many give double the energy, and so does a ring four times as long");
        s.show(s.one(0, 3, 2), Direction.DOWN); s.wait(4); s.show(s.one(0, 3, 6), Direction.DOWN); s.wait(14);
        s.say(s.side(0, 3, 2, Direction.WEST), "At least one Cryo Pump, because a warm magnet lets go of the beam");
        s.show(s.one(4, 3, 8), Direction.DOWN); s.wait(14); s.yes(s.at(4, 3, 8));
        s.say(s.top(4, 3, 8), "The last piece is a Detector. It gets a hall built round it, so leave two blocks of air under the tube");
        s.tweak(s.at(4, 3, 0), "active", "true"); race(s, 0, 0, 8, 8, 3);
        s.say(s.top(5, 3, 0), "When that hall is finished, two beams race round in opposite directions and meet in the middle of it", PonderPalette.BLUE);
        s.say(s.top(0, 3, 0), "Any loop from 20 to 400 blocks will run. Every corner costs energy, so a big square is best", PonderPalette.GREEN);
        s.done();
    }
    private static boolean machine(BlockPos p) { int x = p.getX(), z = p.getZ(); return x == 4 || z == 4 || z == 0 && (x == 2 || x == 6) || x == 0 && (z == 2 || z == 6) || x == 8 && (z == 3 || z == 5); }

    static void hall(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "collider_hall", "The detector hall", 0, 11);
        s.b.scaleSceneView(.75f); s.b.setSceneOffsetY(-1);
        s.plate(); s.show(s.box(0, 1, 5, 0, 2, 5).add(s.box(10, 1, 5, 10, 2, 5)), Direction.UP); s.wait(6);
        s.show(s.box(0, 3, 5, 4, 3, 5).add(s.box(6, 3, 5, 10, 3, 5)), Direction.DOWN); s.wait(8); s.show(s.one(5, 3, 5), Direction.DOWN); s.wait(14);
        s.frame(s.box(3, 3, 5, 7, 3, 5), "The Detector goes in a straight part of the ring, with two plain Beam Pipes on each side", PonderPalette.GREEN);
        s.frame(s.box(3, 1, 3, 7, 5, 7), "The hall is 5 by 5 by 5. Leave two blocks of air under the tube, or dig a pit", PonderPalette.BLUE);
        List<BlockPos> in = around(1), out = around(2);
        s.click(s.top(5, 3, 5), 60); s.wait(10);
        for (BlockPos p : in) s.dust(TEAL, Vec3.atCenterOf(p), .15, Vec3.ZERO, .25f, 90);
        for (int i = 0; i < 20; i++) s.dust(RED, Vec3.atCenterOf(out.get(i)), .15, Vec3.ZERO, .25f, 90);
        s.say(s.top(5, 3, 5), "Right-click it with an empty hand to see what is missing. Teal dust is for Tracker Shells and red is for Iron Yokes");
        s.click(s.top(5, 3, 5), C + "detector_tracker", 90); s.wait(12); s.show(eight(s, in, 0), Direction.DOWN); s.wait(12);
        s.say(s.side(3, 3, 4, Direction.WEST), "Hold the Tracker Shells and right-click the Detector. Each click puts eight of them where they belong");
        for (int i = 1; i < 5; i++) { s.show(eight(s, in, i), Direction.DOWN); s.wait(12); }
        s.wait(6);
        s.say(s.top(5, 4, 4), "Before long you cannot reach the Detector. Click any part of the hall instead. It counts as the same thing");
        s.click(s.top(5, 4, 4), C + "detector_yoke", 100); s.wait(10);
        for (int i = 0; i < 4; i++) { s.show(eight(s, out, i), Direction.DOWN); s.wait(10); }
        s.say(s.side(3, 3, 3, Direction.NORTH), "Then 80 Iron Yokes round the outside, eight at a time as before");
        for (int i = 4; i < 10; i++) { s.show(eight(s, out, i), Direction.DOWN); s.wait(9); }
        s.wait(16);
        // all in one tick: the mod draws one big barrel as soon as the detector says so, and the blocks themselves go blank
        s.b.world().modifyBlocks(s.box(3, 1, 3, 7, 5, 7), st -> { for (var q : st.getProperties()) if (q instanceof net.minecraft.world.level.block.state.properties.BooleanProperty f && q.getName().equals("formed")) return st.setValue(f, true); return st; }, false);
        s.dust(ParticleTypes.CLOUD, s.mid(5, 1, 5), 2.6, new Vec3(0, .03, 0), 6, 12); s.wait(24);
        s.say(s.mid(5, 5, 3), "With the last one in, the whole hall turns into one barrel", PonderPalette.GREEN);
        bang(s, 5, 3, 5, false); s.wait(30);
        s.every(130, () -> bang(s, 5, 3, 5, false));
        s.say(s.mid(5, 5, 3), "It opens at the first collision and then every eight seconds, one layer after another. It is worth standing next to");
        s.say(s.side(0, 3, 5, Direction.WEST), "A ring can have more than one hall. Each of them gets its own chance at the rare results", PonderPalette.BLUE);
        s.done();
    }
    /** The places in the order in which DetectorBlockEntity.fill visits them, so that each click looks as it does in the world */
    private static List<BlockPos> around(int r) {
        List<BlockPos> l = new ArrayList<>();
        for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++) if (Math.max(Math.abs(y), Math.abs(z)) == r) l.add(new BlockPos(5 + x, 3 + y, 5 + z));
        return l;
    }
    private static Selection eight(Stage s, List<BlockPos> l, int click) {
        Selection r = null;
        for (BlockPos p : l.subList(click * 8, click * 8 + 8)) { Selection q = s.one(p.getX(), p.getY(), p.getZ()); r = r == null ? q : r.add(q); }
        return r;
    }
    /** One collision, told to the detector the way the server tells it: the doors of the barrel are its own business */
    private static void bang(Stage s, int x, int y, int z, boolean last) {
        s.b.world().modifyBlockEntity(s.at(x, y, z), BlockEntity.class, e -> e.triggerEvent(last ? 2 : 1, (int) (Math.random() * 256)));
        s.dust(ParticleTypes.END_ROD, s.mid(x, y, z), .6, Vec3.ZERO, 3, 12);
    }

    static void cold(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "collider_cold", "Cold in, power in, gold out", 0, 12);
        s.b.scaleSceneView(.68f); s.b.setSceneOffsetY(-1);
        s.plate(); s.show(s.box(0, 1, 11, 11, 2, 11).add(s.box(0, 1, 5, 0, 2, 5)).add(s.box(11, 1, 5, 11, 2, 5)), Direction.UP); s.wait(6);
        s.show(s.box(0, 3, 8, 11, 3, 11).add(s.box(0, 3, 5, 5, 3, 7)).add(s.box(11, 3, 5, 11, 3, 7)), Direction.DOWN); s.wait(8); s.show(s.box(6, 1, 3, 10, 5, 7), Direction.DOWN); s.wait(16);
        s.click(s.top(2, 3, 5), "bottledsun:coolant_cell", 80);
        s.say(s.top(2, 3, 5), "A Cryo Pump takes ice, Coolant Cells, cooling fluid or liquid oxygen. The colder it is, the more heat it carries away");
        s.show(s.one(1, 4, 5), Direction.DOWN); s.wait(10);
        Stage.Loop ice = s.every(60, () -> { var e = s.drop(s.mid(1, 6, 5), Vec3.ZERO, "minecraft:blue_ice"); s.after(17, () -> s.remove(e)); });
        s.every(24, () -> s.dust(ParticleTypes.SNOWFLAKE, s.side(1, 3, 5, Direction.NORTH), .3, new Vec3(0, -.02, -.02), .4f, 24));
        s.say(s.top(1, 4, 5), "A hopper or a pipe keeps it going. One Blue Ice lasts a pump about a minute at full work");
        s.say(s.side(0, 3, 7, Direction.WEST), "The Desk shows heat on the left and cooling on the right. The right one should be the bigger");
        s.show(s.box(4, 1, 0, 4, 2, 5), Direction.SOUTH); s.wait(12);
        s.every(20, () -> { s.beam(ParticleTypes.ELECTRIC_SPARK, s.top(4, 1, 0), s.top(4, 1, 5), .8f, 20); s.beam(ParticleTypes.ELECTRIC_SPARK, s.side(4, 1, 5, Direction.NORTH), s.side(4, 3, 5, Direction.NORTH), .6f, 20); });
        s.say(s.side(4, 2, 5, Direction.NORTH), "Power goes into the Desk or into any Accelerator Cavity, whichever your cables can reach", PonderPalette.INPUT);
        s.click(s.top(0, 3, 9), "mekanism:ingot_lead", 60); s.wait(20);
        s.tweak(s.at(0, 3, 7), "active", "true"); Stage.Loop beam = race(s, 0, 5, 11, 11, 3);
        s.say(s.side(0, 3, 9, Direction.WEST), "8 lead in the Injector is a good first try. Alchemists worked on this for two thousand years without a ring");
        bang(s, 8, 3, 5, true); s.wait(56);
        s.show(s.box(8, 1, 0, 8, 2, 2), Direction.SOUTH); s.show(s.box(9, 1, 2, 11, 1, 2).add(s.box(12, 0, 2, 12, 1, 3)), Direction.WEST); s.wait(12);
        s.drain(s.at(8, 1, 2), s.at(8, 1, 1), Direction.SOUTH, 40, "minecraft:gold_ingot"); s.wait(20);
        s.say(s.side(8, 2, 2, Direction.NORTH), "What comes out can be taken from any block of the hall. A funnel does it, and so does a hopper underneath", PonderPalette.OUTPUT);
        ice.stop();
        for (int i = 0; i < 3; i++) { s.b.effects().createRedstoneParticles(s.at(0, 3, 7), 0xFF4030, 8); s.wait(12); }
        s.say(s.side(0, 3, 7, Direction.WEST), "If the pumps run dry, the Desk beeps for five seconds. Then the beam leaves, through a wall", PonderPalette.RED);
        beam.stop(); s.tweak(s.at(0, 3, 7), "active", "false"); s.tweak(s.at(3, 3, 5), "scorched", "true");
        s.beam(ParticleTypes.FLAME, s.mid(3, 3, 5), s.mid(-1, 6, -4), 10, 8); s.dust(ParticleTypes.LARGE_SMOKE, s.top(3, 3, 5), .3, new Vec3(0, .05, 0), .6f, 130); s.wait(16);
        s.say(s.top(3, 3, 5), "Nothing explodes, but one part of the ring is scorched. The lead stays in the Injector");
        s.click(s.top(3, 3, 5), "create:wrench", 50); s.wait(16); s.tweak(s.at(3, 3, 5), "scorched", "false"); s.yes(s.at(3, 3, 5));
        s.say(s.top(3, 3, 5), "Mend it with a wrench, or with a copper or steel sheet", PonderPalette.GREEN);
        s.done();
    }

    /** Two specks of light that chase round the ring in opposite directions, just above the tube. The mod's own beam is only drawn near the player's real eyes, so it cannot be used here */
    private static Stage.Loop race(Stage s, int x0, int z0, int x1, int z1, int y) {
        double[] at = {0}; double round = 2 * (x1 - x0 + z1 - z0);
        return s.every(20, () -> s.b.effects().emitParticles(s.mid(x0, y, z0), (level, x, y1, z) -> {
            at[0] += .55;
            Vec3 a = spot(at[0] % round, x0, z0, x1, z1, y), c = spot(round - at[0] % round, x0, z0, x1, z1, y);
            level.addParticle(BLUE, a.x, a.y, a.z, 0, 0, 0); level.addParticle(GOLD, c.x, c.y, c.z, 0, 0, 0);
        }, 1, 20));
    }
    private static Vec3 spot(double d, int x0, int z0, int x1, int z1, int y) {
        int w = x1 - x0, l = z1 - z0; double x, z;
        if (d < w) { x = x0 + d; z = z0; } else if (d < w + l) { x = x1; z = z0 + d - w; } else if (d < 2 * w + l) { x = x1 - (d - w - l); z = z1; } else { x = x0; z = z1 - (d - 2 * w - l); }
        return new Vec3(x + .5, y + 1.02, z + .5);
    }
}
