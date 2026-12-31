package works.halden.ponder.scenes;

import java.util.function.Consumer;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Lasers, stars, and the other two ways to boil water. Facts: config/Mekanism/generators.toml, the reactors' own code, the quests of chapters 8 to 10, 28_dyson_recipes.js. tools/harness/MekForm.java checks that each of them would form */
public final class MekReactorScenes {
    private MekReactorScenes() { }
    private static final Direction N = Direction.NORTH, D = Direction.DOWN, W = Direction.WEST, E = Direction.EAST, S = Direction.SOUTH;
    private static final String G = "mekanismgenerators:", M = "mekanism:";
    public static void shelve(Shelf s) {
        s.add("laser/charge", MekReactorScenes::laser, M + "laser", M + "laser_amplifier");
        s.add("fusion_reactor/frame", MekReactorScenes::frame, G + "fusion_reactor_controller", G + "fusion_reactor_frame", G + "fusion_reactor_port", G + "laser_focus_matrix", G + "reactor_glass");
        s.add("fusion_reactor/ignition", MekReactorScenes::ignition, G + "fusion_reactor_controller", G + "fusion_reactor_port", G + "hohlraum", G + "laser_focus_matrix", M + "laser_amplifier");
        s.add("sps/build", MekReactorScenes::sps, M + "sps_casing", M + "sps_port", M + "supercharged_coil");
        s.add("fission_reactor/build", MekReactorScenes::fissionBuild, G + "fission_reactor_casing", G + "fission_reactor_port", G + "fission_fuel_assembly", G + "control_rod_assembly", G + "fission_reactor_logic_adapter");
        s.add("fission_reactor/build", MekReactorScenes::fissionRun, G + "fission_reactor_casing", G + "fission_reactor_port", G + "fission_fuel_assembly", G + "fission_reactor_logic_adapter");
        s.add("boiler/build", MekReactorScenes::boiler, M + "boiler_casing", M + "boiler_valve", M + "superheating_element", M + "pressure_disperser");
        s.add("industrial_turbine/build", MekReactorScenes::turbine, G + "turbine_casing", G + "turbine_valve", G + "turbine_vent", G + "turbine_rotor", G + "turbine_blade", G + "rotational_complex", G + "electromagnetic_coil", G + "saturating_condenser", M + "pressure_disperser");
    }

    static void laser(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_laser", "Saving up light", 0, 11); MekKit k = new MekKit(s); s.b.scaleSceneView(1.05f);
        s.plate(); k.show(s.one(9, 1, 5), D); s.wait(6); k.show(s.one(10, 1, 5), W); s.wait(12);
        s.say(s.top(9, 1, 5), "A Laser turns 20,000 FE a tick into a straight beam. It cuts through blocks, and through you");
        k.show(s.one(5, 1, 5), D); s.wait(12); k.on(s.at(9, 1, 5));
        Stage.Loop one = s.every(5, () -> k.laser(s.side(9, 1, 5, W), W, 3, .08f, 5));
        s.say(s.top(5, 1, 5), "Point it at a Laser Amplifier and the energy stays in there. An Amplifier can hold a very great deal of it");
        k.show(s.one(5, 1, 9), D); s.wait(4); k.show(s.one(5, 1, 10), N); s.wait(12); k.on(s.at(5, 1, 9));
        Stage.Loop two = s.every(5, () -> k.laser(s.side(5, 1, 9, N), N, 3, .08f, 5));
        s.say(s.top(5, 1, 9), "Any side will take a beam except the front. Two Lasers save up 400 million FE in about eight minutes, and four take four", PonderPalette.BLUE);
        s.click(s.top(5, 1, 5), 60);
        s.say(s.side(5, 1, 5, W), "That is 1 GJ, enough to start a star. Set the minimum to 1 GJ and it waits until it has that much", PonderPalette.GREEN);
        k.show(s.one(1, 1, 5), D); s.wait(14);
        for (int i = 0; i < 6; i++) { k.laser(s.side(5, 1, 5, W), W, 3, .3f, 5); s.wait(5); }
        s.dust(ParticleTypes.FLAME, s.side(1, 1, 5, E), .3, new Vec3(.05, .05, 0), 6, 12); s.dust(ParticleTypes.END_ROD, s.side(1, 1, 5, E), .3, new Vec3(.08, .05, 0), 4, 12); s.wait(16);
        s.say(s.side(5, 1, 5, W), "Then it all leaves at once by the front. Check what is on the other side of the target, too");
        one.stop(); two.stop(); s.done();
    }

    static void frame(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_fusion_frame", "Building the cage for a star", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(.8f);
        s.plate(); k.show(s.box(2, 1, 2, 6, 1, 6), D); s.wait(14);
        s.say(s.top(4, 1, 4), "A Fusion Reactor is five blocks each way, and every face is a diamond: one, three, five, three, one");
        k.rise(2, 2, 2, 6, 4, 6, 10); s.wait(10);
        s.say(s.side(4, 2, 2, N), "Reactor Frame goes round the edge of each diamond, 36 in all. The corners of the cube stay empty");
        s.say(s.side(3, 3, 2, N), "The five places in the middle of a face can be Reactor Glass, Ports or Adapters");
        s.b.overlay().showOutline(PonderPalette.RED, "m", s.one(4, 3, 2), 130);
        s.say(s.side(4, 3, 2, N), "One of them has to be a Laser Focus Matrix, in the middle of a side. The starting shot goes in there", PonderPalette.RED);
        s.b.overlay().showOutline(PonderPalette.BLUE, "p", s.box(2, 3, 3, 2, 3, 4), 200);
        s.say(s.side(2, 3, 4, W), "Ports take the fuel in and give the power out. Two or three are plenty", PonderPalette.BLUE);
        s.click(s.side(2, 3, 4, W), "mekanism:configurator", 60); s.wait(20); k.on(s.at(2, 3, 4)); s.wait(10);
        s.say(s.side(2, 3, 4, W), "Sneak and click one with a Configurator to make it the way out", PonderPalette.OUTPUT);
        k.show(s.box(2, 5, 2, 6, 5, 6).substract(s.one(4, 5, 4)), D); s.wait(12); k.show(s.one(4, 5, 4), D); s.wait(16); s.dust(ParticleTypes.CRIT, s.mid(4, 3, 4), 2.6, Vec3.ZERO, 12, 14);
        s.say(s.top(4, 5, 4), "The Controller goes in the middle of the top. Red sparks mean that everything is where it should be", PonderPalette.GREEN);
        s.say(s.side(3, 3, 2, N), "Leave the inside empty. In a moment there will be something in there");
        s.done();
    }

    private static void sun(MekKit k, double temperature) { Stage s = k.s; k.formed(s.at(8, 5, 8), s.at(6, 1, 6), s.at(10, 5, 10), 125, t -> { t.putBoolean("burning", temperature > 1e6); t.putDouble("plasma_temp", temperature); }); }
    static void ignition(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_fusion_ignition", "Lighting it", 0, 13); MekKit k = new MekKit(s); s.b.scaleSceneView(.6f);
        Selection near = s.box(6, 4, 6, 8, 5, 8).substract(s.one(8, 5, 8)).add(s.box(6, 3, 6, 7, 3, 6));   // the frame would hide the star from this side
        s.plate(); k.show(s.box(6, 1, 6, 10, 5, 10).substract(s.one(8, 5, 8)).substract(near), D); var lid = k.show(near, D); var top = k.show(s.one(8, 5, 8), D); s.wait(16);
        k.show(s.box(3, 1, 7, 5, 3, 7).add(s.box(3, 1, 9, 5, 3, 9)), E); s.wait(14); k.fill(s.box(4, 1, 7, 5, 3, 7), "mekanismgenerators:deuterium", 1); k.fill(s.box(4, 1, 9, 5, 3, 9), "mekanismgenerators:tritium", 1);
        s.say(s.top(3, 1, 7), "Before you start, pipe in deuterium and tritium, each to its own Port, and have about 70,000 mB of both in store", PonderPalette.BLUE);
        s.click(s.top(8, 5, 8), "mekanismgenerators:hohlraum", 70);
        s.say(s.top(8, 5, 8), "Put a full Hohlraum in the Controller. Leave the injection rate on 2");
        s.show(s.box(8, 1, 0, 8, 2, 3).add(s.box(12, 1, 3, 12, 2, 3)), Direction.UP); s.wait(4); k.show(s.one(8, 3, 3), S); k.show(s.one(8, 3, 0).add(s.one(12, 3, 3)), D); s.wait(14); k.on(s.at(8, 3, 0), s.at(12, 3, 3));
        Stage.Loop charge = s.every(5, () -> { k.laser(s.side(8, 3, 0, S), S, 2, .08f, 5); k.laser(s.side(12, 3, 3, W), W, 3, .08f, 5); });
        s.say(s.side(8, 3, 3, W), "Aim the Amplifier at the Focus Matrix, dead straight, and let it charge to 1 GJ");
        charge.stop(); k.off(s.at(8, 3, 0), s.at(12, 3, 3)); k.hide(lid, Direction.UP); s.wait(16); s.b.world().setBlocks(near, Blocks.AIR.defaultBlockState(), false); s.wait(4);
        s.say(s.mid(7, 4, 7), "This corner is only off so that you can see in. Leave yours on");
        for (int i = 0; i < 5; i++) { k.laser(s.side(8, 3, 3, S), S, 2, .32f, 5); s.wait(4); }
        s.dust(ParticleTypes.FLASH, s.mid(8, 3, 8), .1, Vec3.ZERO, 1, 2); s.dust(ParticleTypes.END_ROD, s.mid(8, 3, 8), .4, new Vec3(0, .02, 0), 14, 20);
        sun(k, 1.0e8); k.spin(top, 3); s.wait(20); sun(k, 1.6e8); s.every(6, () -> s.dust(ParticleTypes.FLAME, s.mid(8, 3, 8), 1, Vec3.ZERO, 1, 6)); s.wait(10);
        s.say(s.mid(8, 3, 8), "The shot takes it past 100 million degrees, the Hohlraum goes, and the fuel in the pipes catches", PonderPalette.RED);
        k.show(s.box(5, 1, 8, 5, 2, 8).add(s.box(2, 1, 8, 4, 1, 8)), E); s.wait(14); k.fill(s.box(3, 1, 8, 5, 2, 8), "energy", 1);
        s.say(s.top(3, 1, 8), "Power leaves by the Port that is set to output. It is a great deal, so use Ultimate cable", PonderPalette.GREEN);
        s.say(s.top(8, 5, 8), "Turn the injection rate up for more power. It uses fuel that much faster");
        s.say(s.top(3, 1, 9), "If either gas runs out, the star goes out, and you will need another Hohlraum and another shot", PonderPalette.RED);
        s.say(s.side(8, 3, 6, N), "With Combat on, the night shift turns up about a minute later to complain. Load the guns first");
        s.done();
    }

    static void sps(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_sps", "Making antimatter", 0, 11); MekKit k = new MekKit(s); s.b.scaleSceneView(.6f); s.b.setSceneOffsetY(-.5f);
        s.plate(); k.show(s.box(2, 1, 2, 8, 1, 8), D); s.wait(14);
        s.say(s.top(5, 1, 5), "The Supercritical Phase Shifter is a hollow ball, seven blocks each way. SPS Casing makes the edges");
        k.rise(2, 2, 2, 8, 3, 8, 8); k.show(s.box(2, 4, 2, 8, 4, 8), D); s.wait(14);
        s.say(s.side(3, 3, 2, N), "The middle of each face can be Structural Glass or Ports. The corners are left out");
        s.b.overlay().showOutline(PonderPalette.BLUE, "c", s.box(5, 4, 2, 5, 4, 3), 150);
        s.say(s.top(5, 4, 3), "A Supercharged Coil stands inside with its back to a Port. That Port gets the power", PonderPalette.BLUE);
        k.rise(2, 5, 2, 8, 7, 8, 8); s.wait(12); s.dust(ParticleTypes.CRIT, s.mid(5, 4, 5), 3.6, Vec3.ZERO, 14, 14);
        s.b.overlay().showOutline(PonderPalette.GREEN, "i", s.one(2, 4, 5), 120);
        s.say(s.side(2, 4, 5, W), "Polonium goes in through a second Port", PonderPalette.GREEN);
        k.on(s.at(2, 5, 4)); s.b.overlay().showOutline(PonderPalette.OUTPUT, "o", s.one(2, 5, 4), 150);
        s.say(s.side(2, 5, 4, W), "Antimatter comes out of a third, set to output with a Configurator", PonderPalette.OUTPUT);
        Vec3 mid = s.mid(5, 4, 5), coil = s.mid(5, 4, 3);
        s.every(6, () -> { s.beam(ParticleTypes.ELECTRIC_SPARK, coil, mid, 3, 6); s.dust(ParticleTypes.END_ROD, mid, .25, Vec3.ZERO, 2, 6); s.dust(ParticleTypes.REVERSE_PORTAL, mid, 1.2, Vec3.ZERO, 3, 6); });
        s.wait(20);
        s.say(mid, "A thousand mB of polonium and 400 million FE make one mB. Keep the sun lit while you do this", PonderPalette.RED);
        s.say(s.side(5, 4, 2, N), "A Chemical Crystallizer turns the gas into pellets. More coils and more power make it faster");
        s.say(mid, "Do not stand in there while it runs. It hurts");
        s.done();
    }

    /** the five towers of fuel in fission_reactor/build */
    private static final int[][] TOWERS = {{3, 3}, {5, 3}, {4, 4}, {3, 5}, {5, 5}};
    private static void reactor(MekKit k, double burn, float water, float steam, float waste) {
        Stage s = k.s;
        k.formed(s.at(2, 1, 2), s.at(2, 1, 2), s.at(6, 6, 6), 150, t -> {
            ListTag l = new ListTag(); for (int[] a : TOWERS) { CompoundTag c = new CompoundTag(); c.put("position", NbtUtils.writeBlockPos(s.at(a[0], 2, a[1]))); c.putInt("height", 3); l.add(c); } t.put("assemblies", l);
            t.putDouble("burning", burn); t.putFloat("scale", water); t.putFloat("scale_2", steam); t.putFloat("scale_3", waste);
            t.put("fluid", water > 0 ? MekKit.fluid("minecraft:water") : new CompoundTag()); t.put("chemical_1", steam > 0 ? MekKit.chemical("mekanism:steam") : new CompoundTag());
        });
    }
    static void fissionBuild(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_fission_build", "Building a Fission Reactor", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(.7f); s.b.setSceneOffsetY(-1);
        s.plate(); k.show(s.box(2, 1, 2, 6, 1, 6), D); s.wait(14);
        s.say(s.top(4, 1, 4), "Mekanism has a Fission Reactor of its own. It is a box of casing, at least 3 by 4 by 3 and at most 18 each way");
        for (int y = 2; y <= 4; y++) { var q = s.one(3, y, 3).add(s.one(5, y, 3)).add(s.one(4, y, 4)).add(s.one(3, y, 5)).add(s.one(5, y, 5)); k.show(q, D); s.wait(8); } s.wait(8);
        s.say(s.top(3, 4, 3), "Stack Fuel Assemblies inside. Each one burns up to one mB of fuel a tick");
        k.show(s.one(3, 5, 3).add(s.one(5, 5, 3)).add(s.one(4, 5, 4)).add(s.one(3, 5, 5)).add(s.one(5, 5, 5)), D); s.wait(12);
        s.say(s.top(3, 5, 3), "Every stack needs a Control Rod Assembly on top", PonderPalette.GREEN);
        s.say(s.mid(4, 3, 3), "Put them like the squares on a chessboard. A stack with water on all four sides keeps cooler than one in a crowd", PonderPalette.BLUE);
        k.show(s.box(2, 2, 2, 6, 6, 6).substract(s.box(3, 2, 3, 5, 5, 5)), D); s.wait(16);
        s.say(s.side(3, 4, 2, N), "The faces can be Reactor Glass. The edges have to be casing");
        s.b.overlay().showOutline(PonderPalette.BLUE, "p", s.box(2, 3, 3, 2, 3, 5), 230); s.b.overlay().showOutline(PonderPalette.INPUT, "f", s.one(4, 6, 4), 230);
        s.say(s.side(2, 3, 4, W), "You need four Ports: water in, fuel in, steam out and waste out");
        s.click(s.side(2, 3, 5, W), "mekanism:configurator", 70);
        s.say(s.side(2, 3, 5, W), "Sneak and click a Port with a Configurator to choose between input, waste and coolant", PonderPalette.OUTPUT);
        s.say(s.side(4, 2, 2, N), "A Logic Adapter lets redstone watch it, or switch it off. Put one in now, while you are calm", PonderPalette.RED);
        s.done();
    }

    static void fissionRun(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_fission_run", "Running it, and how it ends", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(.7f); s.b.setSceneOffsetY(-1);
        s.plate(); k.show(s.box(2, 1, 2, 6, 6, 6), D); s.wait(16);
        k.show(s.box(0, 3, 3, 1, 3, 3), E); s.wait(12); k.fill(s.box(0, 3, 3, 1, 3, 3), "minecraft:water", 1);
        for (int i = 1; i <= 9; i++) { reactor(k, 0, i / 10f, 0, 0); s.wait(4); }
        s.say(s.side(1, 3, 3, W), "Water first, always, and more of it than you think. One mB of fuel boils about 20 buckets", PonderPalette.BLUE);
        k.show(s.one(4, 7, 4), D); s.wait(10); k.fill(s.one(4, 7, 4), "fissile_fuel", 1);
        s.say(s.top(4, 7, 4), "Then Fissile Fuel, which is uranium, fluorite and acid at the end of a long line of machines");
        s.click(s.side(4, 3, 2, N), 60); s.wait(20); reactor(k, 1, .85f, .2f, .1f);
        s.say(s.side(4, 3, 2, N), "Press Activate. It starts at 0.1 mB a tick. Turn that up in small steps and watch the temperature", PonderPalette.GREEN);
        k.show(s.box(0, 3, 4, 1, 3, 4), E); s.wait(12); k.fill(s.box(0, 3, 4, 1, 3, 4), "mekanism:steam", 1);
        s.say(s.side(1, 3, 4, W), "Steam comes out of the coolant Port. Send it to an Industrial Turbine and bring the water back");
        k.show(s.box(0, 3, 5, 1, 3, 5), E); s.wait(12); k.fill(s.box(0, 3, 5, 1, 3, 5), "nuclear_waste", 1);
        s.say(s.side(1, 3, 5, W), "Waste comes out of the other, one mB for every mB of fuel. If the waste has nowhere to go, it leaks out as radiation", PonderPalette.RED);
        k.fill(s.box(0, 3, 3, 1, 3, 3), "minecraft:water", 0);
        for (int i = 8; i >= 1; i--) { reactor(k, 1, i / 10f, .2f, .1f); s.wait(4); }
        reactor(k, 1, 0, 0, .1f); s.every(8, () -> { s.dust(ParticleTypes.LAVA, s.mid(4, 4, 4), 1.2, Vec3.ZERO, .5f, 8); s.dust(ParticleTypes.LARGE_SMOKE, s.top(4, 6, 4), 1.6, new Vec3(0, .06, 0), 2, 8); });
        s.say(s.side(4, 4, 2, N), "If the water stops, it heats up. Above 1,200 K the damage starts, and it does not wait for you to come back", PonderPalette.RED);
        s.say(s.side(4, 2, 2, N), "Press SCRAM and it stops burning. Damage goes away by itself once it is cool");
        s.dust(ParticleTypes.EXPLOSION_EMITTER, s.mid(4, 3, 4), .5, Vec3.ZERO, 1, 2); s.dust(ParticleTypes.FLASH, s.mid(4, 3, 4), .1, Vec3.ZERO, 1, 2); s.wait(4);
        for (int y = 6; y >= 2; y--) for (int x = 2; x <= 6; x++) for (int z = 2; z <= 6; z++) if ((x * 7 + y * 3 + z * 5) % 4 != 0) s.set(s.at(x, y, z), "minecraft:air", false);
        s.dust(ParticleTypes.LARGE_SMOKE, s.mid(4, 3, 4), 2, new Vec3(0, .1, 0), 8, 60); s.dust(ParticleTypes.EXPLOSION, s.mid(4, 3, 4), 2, Vec3.ZERO, 2, 12); s.wait(24);
        s.say(s.top(4, 2, 4), "At 100 damage it melts down. That takes the building with it and leaves radiation over everything for a long time", PonderPalette.RED);
        s.done();
    }

    static void boiler(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_boiler", "Steam from something hot", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(.75f); s.b.setSceneOffsetY(-.5f);
        s.plate(); k.show(s.box(2, 1, 2, 6, 1, 6), D); s.wait(12);
        s.say(s.top(4, 1, 4), "A Thermoelectric Boiler turns heat into steam. You only need one if your heat does not come as steam already");
        k.show(s.box(3, 2, 3, 5, 2, 5), D); s.wait(12);
        s.say(s.top(4, 2, 4), "Superheating Elements go on the floor inside. They have to touch each other", PonderPalette.RED);
        k.show(s.box(2, 2, 2, 6, 4, 6).substract(s.box(3, 2, 3, 5, 4, 5)), D); s.wait(10); k.show(s.box(3, 5, 3, 5, 5, 5), D); s.wait(12);
        s.say(s.top(4, 5, 4), "Somewhere above them goes a whole layer of Pressure Dispersers, wall to wall. Water stays below it and steam collects above", PonderPalette.GREEN);
        k.show(s.box(2, 5, 2, 6, 7, 6).substract(s.box(3, 5, 3, 5, 6, 5)), D); s.wait(14);
        Consumer<float[]> level = v -> k.formed(s.at(2, 1, 2), s.at(2, 1, 2), s.at(6, 7, 6), 91, t -> { t.putFloat("scale", v[0]); t.putFloat("scale_alt", v[1]); t.putInt("lower_volume", 50); t.put("render_y", NbtUtils.writeBlockPos(s.at(2, 6, 2))); t.put("fluid", v[0] > 0 ? MekKit.fluid("minecraft:water") : new CompoundTag()); t.put("chemical", v[1] > 0 ? MekKit.chemical("mekanism:steam") : new CompoundTag()); });
        k.show(s.box(0, 3, 3, 1, 3, 3), E); s.wait(10); k.fill(s.box(0, 3, 3, 1, 3, 3), "minecraft:water", 1); for (int i = 1; i <= 8; i++) { level.accept(new float[]{i / 10f, 0}); s.wait(4); }
        s.say(s.side(1, 3, 3, W), "Water goes in through a Valve in the lower half", PonderPalette.BLUE);
        k.show(s.box(0, 3, 4, 1, 3, 5), E); s.wait(12); k.fill(s.box(0, 3, 4, 1, 3, 4), "mekanism:superheated_sodium", 1); k.fill(s.box(0, 3, 5, 1, 3, 5), "mekanism:sodium", 1); s.set(s.box(3, 2, 3, 5, 2, 5), "mekanism:superheating_element[active=true]", false); level.accept(new float[]{.7f, .6f});
        s.say(s.side(1, 3, 4, W), "A Fission Reactor cooled with sodium gives you superheated sodium. It goes in hot and comes out cold, and goes back to the reactor", PonderPalette.RED);
        k.show(s.box(0, 6, 4, 1, 6, 4), E); s.wait(10); k.fill(s.box(0, 6, 4, 1, 6, 4), "mekanism:steam", 1);
        s.say(s.side(1, 6, 4, W), "Steam comes out of a Valve at the top. Set it with a Configurator, then run it to a turbine", PonderPalette.OUTPUT);
        s.say(s.side(4, 3, 2, N), "Without a reactor, stand Resistive or Fuelwood Heaters against the casing. It works, but it is not much");
        s.done();
    }

    static void turbine(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_turbine", "Power out of steam", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(.56f); s.b.setSceneOffsetY(-1.5f);
        s.plate(); k.show(s.box(2, 1, 2, 6, 1, 6), D); s.wait(12);
        s.say(s.top(4, 1, 4), "An Industrial Turbine has a square floor with an odd number of blocks, from 5 to 17");
        var shaft = k.show(s.box(4, 2, 4, 4, 5, 4), D); s.wait(16);
        s.say(s.side(4, 3, 4, N), "A stack of Turbine Rotors goes up the middle. Click each one with two Turbine Blades");
        k.show(s.box(3, 6, 3, 5, 6, 5), D); s.wait(12);
        s.say(s.top(4, 6, 4), "A Rotational Complex goes on top of that, with Pressure Dispersers filling the rest of the layer", PonderPalette.GREEN);
        k.show(s.box(4, 7, 4, 5, 7, 4), D); s.wait(12);
        s.say(s.top(4, 7, 4), "Electromagnetic Coils go above the Complex, touching it and each other. One coil looks after four blades", PonderPalette.BLUE);
        k.show(s.box(3, 7, 3, 5, 7, 5).substract(s.box(4, 7, 4, 5, 7, 4)).substract(s.box(4, 7, 3, 5, 7, 3)), D); s.wait(12);
        s.say(s.top(3, 7, 4), "Saturating Condensers turn used steam back into water. Leave them out if you do not need it back");
        k.show(s.box(2, 2, 2, 6, 5, 6).substract(s.one(4, 2, 4).add(s.box(4, 3, 4, 4, 5, 4))), D); s.wait(6); k.show(s.box(2, 6, 2, 6, 9, 6).substract(s.box(3, 6, 3, 5, 7, 5)), D); s.wait(16);
        s.say(s.side(2, 7, 4, W), "The walls above the dispersers are where the Turbine Vents go. Steam has to get out, so use plenty");
        k.show(s.box(0, 3, 4, 1, 3, 4), E); s.wait(12); k.fill(s.box(0, 3, 4, 1, 3, 4), "mekanism:steam", 1); k.spin(shaft, 4); s.wait(20); k.spin(shaft, 12);
        s.every(8, () -> { s.dust(ParticleTypes.CLOUD, s.side(2, 7, 4, W), .8, new Vec3(-.06, .03, 0), .8f, 8); s.dust(ParticleTypes.CLOUD, s.side(4, 7, 2, N), .8, new Vec3(0, .03, -.06), .8f, 8); });
        s.say(s.side(1, 3, 4, W), "Steam goes in through a Valve below the dispersers");
        k.show(s.box(4, 1, 0, 4, 2, 1), S); s.wait(12); k.fill(s.box(4, 1, 0, 4, 2, 1), "energy", 1);
        s.say(s.side(4, 2, 1, N), "Power comes out of any Valve. A taller one has more blades, and more blades get more out of the same steam", PonderPalette.GREEN);
        s.done();
    }
}
