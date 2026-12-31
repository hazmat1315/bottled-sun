package works.halden.ponder.scenes;

import java.util.List;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/**
 * The Halden Collider. Facts: section A of book/ch_l_collider.txt. Nothing in here needs the mod itself: its blocks go by name like all the others.
 * The desk draws the whole ring, so a scene only puts one block into each slot and gives the desk a nudge.
 */
public final class ColliderScenes {
    private ColliderScenes() { }
    private static final String C = "haldencollider:";
    private static final int SLOTS = 16, X = 9, Y = 3, Z = 11;
    private static final double R = SLOTS * 3 / (2 * Math.PI);

    public static void shelve(Shelf s) {
        s.add("collider/ring", ColliderScenes::ring, C + "collider_controller", C + "beam_pipe", C + "bending_magnet", C + "injector", C + "accelerator_cavity", C + "cryo_pump", C + "detector");
        s.add("collider/hall", ColliderScenes::hall, C + "detector", C + "detector_tracker", C + "detector_yoke", C + "collider_controller");
        s.add("collider/cold", ColliderScenes::cold, C + "cryo_pump", C + "accelerator_cavity", C + "injector", C + "collider_controller", C + "detector", C + "detector_tracker", C + "detector_yoke", C + "beam_pipe", C + "bending_magnet");
    }

    // ---- the circle
    private static double angle(double slot) { return -Math.PI / 2 + slot * 2 * Math.PI / SLOTS; }
    private static BlockPos core(Stage s, int slot) { double a = angle(slot); return s.at(X + (int) Math.round(Math.cos(a) * R), Y, Z + (int) Math.round(Math.sin(a) * R)); }
    /** On top of the tube, or on its outside when out is more than nothing */
    private static Vec3 on(double slot, double up, double out) { double a = angle(slot); return new Vec3(X + .5 + Math.cos(a) * (R + out), Y + .5 + up, Z + .5 + Math.sin(a) * (R + out)); }
    private static void tell(Stage s, int id, int param) { s.b.world().modifyBlockEntity(s.at(9, 1, 0), BlockEntity.class, e -> e.triggerEvent(id, param)); }
    private static void put(Stage s, int slot, String part) {
        s.b.world().setBlock(core(s, slot), works.halden.ponder.Things.block(C + part), false); tell(s, 10, 0);
        s.dust(ParticleTypes.END_ROD, on(slot, 0, 0), 1.3, Vec3.ZERO, 5, 2);
    }
    private static Stage start(SceneBuilder b, SceneBuildingUtil u, String id, String title) {
        Stage s = new Stage(b, u, id, title, 0, 19);
        s.b.scaleSceneView(.38f); s.b.setSceneOffsetY(-1.5f); s.plate();
        s.show(s.one(9, 1, 0), Direction.DOWN); s.wait(4); tell(s, 11, SLOTS); s.wait(14);
        return s;
    }
    /** P pipe, M magnet, A cavity, I injector, C pump, D detector. A dot is left out */
    private static final String NAMES = "PMAICD";
    private static final String[] PARTS = {"beam_pipe", "bending_magnet", "accelerator_cavity", "injector", "cryo_pump", "detector"};
    private static final String WHOLE = "PIMAAMCAPMP.D.MC";
    private static void all(Stage s, String letters, boolean formed) {
        for (int i = 0; i < SLOTS; i++) { int k = NAMES.indexOf(letters.charAt(i)); if (k >= 0) s.b.world().setBlock(core(s, i), works.halden.ponder.Things.block(C + PARTS[k] + (k == 5 ? "[formed=" + formed + "]" : "")), false); }
        if (formed) whole(s);
        tell(s, 10, 0);
    }
    private static void whole(Stage s) { s.b.world().modifyBlockEntity(core(s, 12), BlockEntity.class, e -> { e.triggerEvent(3, 40); e.triggerEvent(4, 80); }); }

    static void ring(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = start(b, u, "collider_ring", "Building a ring");
        s.say(s.top(9, 1, 0), "Put the Collider Desk down first. The ring goes behind it, and a blue outline shows where");
        s.click(s.top(9, 1, 0), 60); s.wait(10);
        s.say(s.top(9, 1, 0), "Right-click the Desk to choose a size. The smallest ring is 18 blocks across and the biggest is 95");
        s.click(on(1, 1.5, 0), C + "injector", 60); s.wait(14); put(s, 1, "injector"); s.wait(10);
        s.say(on(1, 0, 1.6), "Hold a part, aim at the outline and click. Each part fills one slot, three blocks long and three thick. Start with an Injector");
        for (int i : new int[]{0, 15, 14, 13}) { put(s, i, "beam_pipe"); s.wait(7); }
        s.say(on(14.5, 0, 1.6), "Beam Pipe fills whatever is left. Sneak while you click to put up eight in a row");
        for (int i : new int[]{2, 5, 9, 14}) { put(s, i, "bending_magnet"); s.wait(9); }
        s.say(on(14, 1.6, 0), "Every quarter of the ring needs a Bending Magnet. A magnet can take the place of a pipe, and you get the pipe back");
        for (int i : new int[]{3, 4, 7}) { put(s, i, "accelerator_cavity"); s.wait(9); }
        s.say(on(3, 1.6, 0), "Accelerator Cavities make the beam strong. Four times as many give double the energy, and so does a ring four times as big");
        for (int i : new int[]{15, 6}) { put(s, i, "cryo_pump"); s.wait(9); }
        s.say(on(15, 0, 1.6), "At least one Cryo Pump, because a warm magnet lets go of the beam");
        s.b.world().setBlock(core(s, 13), works.halden.ponder.Things.block("air"), false); tell(s, 10, 0); s.wait(8);
        put(s, 12, "detector"); s.wait(14);
        s.say(on(12, 0, 2.2), "One Detector, which takes three slots. It has a page of its own");
        for (int i : new int[]{8, 10}) { put(s, i, "beam_pipe"); s.wait(8); }
        s.wait(8); s.tweak(s.at(9, 1, 0), "active", "true"); s.b.world().setBlock(core(s, 12), works.halden.ponder.Things.block(C + "detector[formed=true]"), false); whole(s); tell(s, 10, 60);
        s.say(on(0, 1.6, 0), "When the circle is closed and the Desk has nothing left to complain about, the beam can run", PonderPalette.GREEN);
        s.say(on(12, 2.4, 0), "Break any block of a part and that part comes off. Break the Desk and the whole ring comes down, so think first", PonderPalette.RED);
        s.done();
    }

    static void hall(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = start(b, u, "collider_hall", "The Detector");
        s.b.scaleSceneView(.45f); BlockPos d = core(s, 12);
        all(s, WHOLE.replace('D', '.'), false); s.wait(14);
        s.click(on(12, 1.5, 0), C + "detector", 60); s.wait(14); put(s, 12, "detector[formed=false]"); s.wait(12);
        s.say(on(12, 0, 2), "A Detector needs three slots in a row, empty or with pipes in them. At first it is only a frame");
        s.click(on(12, 2, 0), C + "detector_tracker", 90); s.wait(10);
        for (int i = 1; i <= 8; i++) { int n = i * 5; s.b.world().modifyBlockEntity(d, BlockEntity.class, e -> e.triggerEvent(3, n)); s.wait(4); }
        s.say(on(12, 0, 2), "Click it with Tracker Shells in your hand and it takes what it needs. That is 40");
        s.click(on(12, 2, 0), C + "detector_yoke", 90); s.wait(10);
        for (int i = 1; i <= 16; i++) { int n = i * 5; s.b.world().modifyBlockEntity(d, BlockEntity.class, e -> e.triggerEvent(4, n)); s.wait(4); }
        s.b.world().setBlock(d, works.halden.ponder.Things.block(C + "detector[formed=true]"), false); whole(s); tell(s, 10, 0);
        s.dust(ParticleTypes.CLOUD, on(12, -2, 0), 2.6, new Vec3(0, .03, 0), 6, 12); s.wait(16);
        s.say(on(12, 0, 2.4), "Then 80 Iron Yokes, which are the armour. An empty hand tells you what is still missing");
        s.tweak(s.at(9, 1, 0), "active", "true"); tell(s, 10, 90); s.wait(20); bang(s, d, false); s.wait(26);
        s.every(150, () -> bang(s, d, false));
        s.say(on(12, 2.4, 0), "It slides open at the first collision and then every eight seconds. It is worth standing next to", PonderPalette.GREEN);
        s.say(on(12, 0, 2.4), "A big ring can have more than one. Each of them gets its own chance at the rare results", PonderPalette.BLUE);
        s.done();
    }
    /** One collision, told to the detector the way the server tells it: the doors are its own business */
    private static void bang(Stage s, BlockPos d, boolean last) { s.b.world().modifyBlockEntity(d, BlockEntity.class, e -> e.triggerEvent(last ? 2 : 1, (int) (Math.random() * 256))); }

    static void cold(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = start(b, u, "collider_cold", "Cold in, power in, gold out");
        all(s, WHOLE, true); BlockPos d = core(s, 12); s.wait(20);
        s.click(on(15, 1.6, 0), "bottledsun:coolant_cell", 80);
        s.say(on(15, 1.6, 0), "A Cryo Pump takes ice, Coolant Cells, cooling fluid or liquid oxygen. The colder it is, the more heat it carries away");
        s.show(s.box(4, 1, 1, 4, 3, 2), Direction.DOWN); s.wait(10);
        Stage.Loop ice = s.every(60, () -> { var e = s.drop(s.mid(4, 5, 1), Vec3.ZERO, "minecraft:blue_ice"); s.after(17, () -> s.remove(e)); });
        s.every(24, () -> s.dust(ParticleTypes.SNOWFLAKE, on(15, 0, 1.7), .5, new Vec3(0, -.02, 0), .5f, 24));
        s.say(s.top(4, 3, 1), "A hopper or a pipe keeps it going, on any block of the piece. One Blue Ice lasts a pump about a minute at full work");
        s.say(s.top(9, 1, 0), "The Desk shows heat and cooling side by side. Cooling should be the bigger number");
        s.show(s.box(5, 1, 0, 8, 1, 0), Direction.EAST); s.wait(12);
        s.every(20, () -> s.beam(ParticleTypes.ELECTRIC_SPARK, s.mid(5, 1, 0), s.mid(9, 1, 0), .8f, 20));
        s.say(s.top(6, 1, 0), "Power goes into the Desk or into any Accelerator Cavity, whichever your cables can reach", PonderPalette.INPUT);
        s.click(on(1, 1.6, 0), "mekanism:ingot_lead", 60); s.wait(20);
        s.tweak(s.at(9, 1, 0), "active", "true"); tell(s, 10, 45);
        s.say(on(1, 0, 1.6), "8 lead in the Injector is a good first try. Alchemists worked on this for two thousand years without a ring");
        bang(s, d, true); s.wait(56);
        s.click(on(12, 1, 2.2), 60); for (int i = 0; i < 4; i++) { s.drop(on(12, -.5, 2.8), new Vec3(-.03, .05, -.01), "minecraft:gold_ingot"); s.wait(6); }
        s.say(on(12, 0, 2.4), "What comes out can be taken from any block of the Detector, by hand, funnel, hopper or pipe", PonderPalette.OUTPUT);
        ice.stop();
        for (int i = 0; i < 3; i++) { s.b.effects().createRedstoneParticles(s.at(9, 1, 0), 0xFF4030, 8); s.wait(12); }
        s.say(s.top(9, 1, 0), "If the pumps run dry, the Desk beeps for five seconds. Then the beam leaves, through a wall", PonderPalette.RED);
        s.tweak(s.at(9, 1, 0), "active", "false"); s.b.world().setBlock(core(s, 0), works.halden.ponder.Things.block(C + "beam_pipe[scorched=true]"), false); tell(s, 10, 0);
        s.beam(ParticleTypes.FLAME, on(0, 0, 0), on(15, 4, 9), 10, 8); s.dust(ParticleTypes.LARGE_SMOKE, on(0, 1.6, 0), .6, new Vec3(0, .05, 0), .8f, 130); s.wait(16);
        s.say(on(0, 1.6, 0), "Nothing explodes, but one part of the ring is scorched. The lead stays in the Injector");
        s.click(on(0, 1.6, 0), "create:wrench", 50); s.wait(16); s.b.world().setBlock(core(s, 0), works.halden.ponder.Things.block(C + "beam_pipe"), false); tell(s, 10, 0);
        s.say(on(0, 1.6, 0), "Mend it with a wrench, or with a copper or steel sheet", PonderPalette.GREEN);
        s.done();
    }
}
