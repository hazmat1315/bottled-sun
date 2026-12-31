package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Big things that hold, move, dig and send. Facts: config/Mekanism/general.toml and tiers.toml. tools/harness/MekForm.java checks that each of them would form */
public final class MekStructureScenes {
    private MekStructureScenes() { }
    private static final Direction N = Direction.NORTH, D = Direction.DOWN, W = Direction.WEST;
    public static void shelve(Shelf s) {
        s.add("dynamic_tank/build", MekStructureScenes::tank, "mekanism:dynamic_tank", "mekanism:dynamic_valve", "mekanism:structural_glass");
        s.add("induction_matrix/build", MekStructureScenes::matrix, "mekanism:induction_casing", "mekanism:induction_port", "mekanism:basic_induction_cell", "mekanism:advanced_induction_cell", "mekanism:elite_induction_cell", "mekanism:ultimate_induction_cell", "mekanism:basic_induction_provider", "mekanism:advanced_induction_provider", "mekanism:elite_induction_provider", "mekanism:ultimate_induction_provider");
        s.add("digital_miner/dig", MekStructureScenes::miner, "mekanism:digital_miner");
        s.add("teleporter/gate", MekStructureScenes::teleporter, "mekanism:teleporter", "mekanism:teleporter_frame");
    }

    static void tank(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_tank", "A tank as big as you like", 0, 9); MekKit k = new MekKit(s);
        s.plate(); k.show(s.box(2, 1, 2, 6, 1, 6), D); s.wait(12);
        s.say(s.top(4, 1, 4), "A Dynamic Tank is a hollow box of Dynamic Tank blocks, from 3 to 18 blocks along each side");
        k.rise(2, 2, 2, 6, 5, 6, 6); s.wait(12);
        s.say(s.side(4, 3, 2, N), "The edges have to be Dynamic Tank. The faces can be Structural Glass, so that you can see how much is left");
        s.b.overlay().showOutline(PonderPalette.OUTPUT, "a", s.one(2, 2, 4), 120); s.b.overlay().showOutline(PonderPalette.INPUT, "b", s.one(4, 5, 4), 120);
        s.say(s.side(2, 2, 4, W), "Pipes only work on a Dynamic Valve. Put in as many as you need", PonderPalette.BLUE);
        for (int i = 1; i <= 8; i++) { float f = i / 10f; k.formed(s.at(2, 1, 2), s.at(2, 1, 2), s.at(6, 5, 6), 125, t -> { t.putFloat("scale", f); t.put("fluid", MekKit.fluid("minecraft:water")); }); s.wait(5); }
        s.say(s.side(4, 3, 2, N), "It holds one fluid or one chemical. This one takes 43,750 buckets. Pipes and pumps will be the slow part");
        s.say(s.top(4, 5, 4), "Red sparks round the edge mean that it has formed. If you see none, look for a wrong block in the frame", PonderPalette.GREEN);
        s.done();
    }

    static void matrix(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_matrix", "A battery for the whole works", 0, 9); MekKit k = new MekKit(s);
        s.plate(); k.show(s.box(2, 1, 2, 6, 1, 6), D); s.wait(12);
        s.say(s.top(4, 1, 4), "An Induction Matrix is a hollow box of Induction Casing, with glass in the faces if you like");
        k.show(s.box(3, 2, 3, 5, 2, 5), D); s.wait(6); k.show(s.box(3, 3, 3, 5, 3, 5), D); s.wait(12);
        s.say(s.top(3, 3, 3), "Cells decide how much it holds. One Basic Cell is 3.2 billion FE, or 2,000 Basic Energy Cubes", PonderPalette.GREEN);
        k.show(s.box(3, 4, 3, 5, 4, 3), D); s.wait(12);
        s.say(s.top(4, 4, 3), "Providers decide how fast it moves. A Basic one is 102,400 FE a tick. You need at least one of each", PonderPalette.BLUE);
        k.show(s.box(2, 2, 2, 6, 5, 6).substract(s.box(3, 2, 3, 5, 4, 5)), D); s.wait(16);
        s.b.overlay().showOutline(PonderPalette.INPUT, "in", s.one(2, 3, 4), 110);
        s.say(s.side(2, 3, 4, W), "Power goes in through an Induction Port", PonderPalette.INPUT);
        s.b.overlay().showOutline(PonderPalette.OUTPUT, "out", s.one(4, 3, 2), 160); s.click(s.side(4, 3, 2, N), "mekanism:configurator", 70);
        s.say(s.side(4, 3, 2, N), "Sneak and click a second Port with a Configurator, and that one gives it back", PonderPalette.OUTPUT);
        s.say(s.top(4, 5, 4), "The inside does not have to be full, and it does not matter where the Cells are. Add more when you can afford them");
        s.done();
    }

    static void miner(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_miner", "Digging without digging", 0, 11); MekKit k = new MekKit(s); s.b.scaleSceneView(.66f); s.b.setSceneOffsetY(-1);
        var land = s.box(1, 1, 1, 9, 4, 9);
        BlockPos[] ore = {s.at(1, 3, 1), s.at(3, 3, 1), s.at(1, 3, 3), s.at(1, 2, 5), s.at(4, 2, 1), s.at(1, 3, 7), s.at(6, 3, 1), s.at(8, 3, 1)};
        for (BlockPos p : ore) s.set(p, "mekanism:osmium_ore", false);
        s.plate(); s.show(land, Direction.UP); s.wait(14); k.show(s.one(5, 5, 5), D); s.wait(16);
        s.say(s.side(5, 6, 4, N), "The Digital Miner takes out the ores and leaves the hill standing. It is three blocks wide, so clear some room");
        s.click(s.side(5, 5, 4, N), 60);
        s.say(s.side(5, 5, 4, N), "Stop it, open the settings and add filters. A tag such as c:ores is the quickest way to say everything");
        k.sync(s.at(5, 5, 5), t -> { t.putInt("radius", 5); t.putInt("min", 1); t.putInt("max", 5); }); k.call(s.at(5, 5, 5), "toggleClientRendering"); s.wait(4);
        s.say(s.side(0, 4, 5, W), "Set how far it reaches, up to 32 blocks each way, and how deep. The eye button shows you the area", PonderPalette.BLUE);
        k.call(s.at(5, 5, 5), "toggleClientRendering");
        s.show(s.one(5, 5, 7), Direction.UP); s.show(s.one(5, 6, 7), D); s.wait(12); k.on(s.at(5, 5, 5));
        for (BlockPos p : ore) { s.b.world().destroyBlock(p); s.beam(ParticleTypes.ELECTRIC_SPARK, Vec3.atCenterOf(p), s.mid(5, 6, 5), 2, 6); s.wait(9); }
        s.say(s.side(1, 3, 1, N), "Press Start. It takes the matching blocks through the ground, one every four seconds, and nobody has to go down there", PonderPalette.GREEN);
        s.b.rotateCameraY(180); s.wait(26);
        s.say(s.top(5, 6, 7), "Everything ends up inside it. Turn on Auto-eject and it goes into a chest at the back, one block up");
        s.say(s.side(6, 5, 5, Direction.EAST), "Power goes in on the left, the right or underneath, in the middle of each");
        s.b.rotateCameraY(-180); s.wait(26);
        s.say(s.side(5, 5, 4, N), "Silk Touch costs twelve times the power. If your next stop is the five ingot line, it is worth it", PonderPalette.SLOW);
        s.done();
    }

    static void teleporter(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_teleporter", "Doors to somewhere else", 1, 7); MekKit k = new MekKit(s); s.b.scaleSceneView(1.1f);
        s.plate(); k.show(s.one(4, 1, 4), D); s.wait(14);
        s.say(s.side(4, 1, 4, N), "The Teleporter goes in the bottom of the frame, in the middle");
        k.show(s.one(3, 1, 4).add(s.one(5, 1, 4)), D); s.wait(6); for (int y = 2; y <= 3; y++) { k.show(s.one(3, y, 4).add(s.one(5, y, 4)), D); s.wait(6); } k.show(s.box(3, 4, 4, 5, 4, 4), D); s.wait(14);
        s.say(s.side(5, 3, 4, N), "Build Teleporter Frame round it, three wide and four high, with a hole you can walk through");
        s.click(s.side(4, 1, 4, N), 60);
        s.say(s.side(4, 1, 4, N), "Give it power and a frequency. Build another one like it wherever you want to come out, and choose the same frequency there");
        k.sync(s.at(4, 1, 4), t -> { t.putBoolean("rendering", true); t.putInt("color", 5); }); s.every(8, () -> s.dust(ParticleTypes.PORTAL, s.mid(4, 3, 4), .5, new Vec3(0, .1, 0), 2, 6)); s.wait(16);
        s.say(s.mid(4, 3, 4), "When both ends are ready, the hole fills in. Walk into it", PonderPalette.GREEN);
        var p = s.bird(s.top(4, 0, 1), ParrotPose.FacePointOfInterestPose::new); s.b.special().movePointOfInterest(s.at(4, 2, 4)); s.wait(10); s.b.special().moveParrot(p, new Vec3(0, 0, 2.6), 24); s.wait(24);
        s.dust(ParticleTypes.REVERSE_PORTAL, s.mid(4, 1, 3), .4, Vec3.ZERO, 6, 16); s.b.special().hideElement(p, Direction.SOUTH); s.wait(20);
        s.say(s.side(4, 1, 4, N), "Every trip costs power, and more the further it is. Going to another dimension costs extra, but not much");
        s.done();
    }
}
