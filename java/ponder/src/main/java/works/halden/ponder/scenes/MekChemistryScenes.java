package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Waste, acid, heavy water and star fuel. Facts: Mekanism's recipes, 10_gates.js (waste and lithium), 60_space.js (helium-3), and the quests of chapters 8 and 9 */
public final class MekChemistryScenes {
    private MekChemistryScenes() { }
    private static final Direction N = Direction.NORTH, D = Direction.DOWN, W = Direction.WEST, E = Direction.EAST, S = Direction.SOUTH;
    public static void shelve(Shelf s) {
        s.add("solar_neutron_activator/polonium", MekChemistryScenes::polonium, "mekanism:solar_neutron_activator", "mekanism:pressurized_reaction_chamber", "mekanism:radioactive_waste_barrel", "mekanism:chemical_oxidizer");
        s.add("chemical_oxidizer/acid", MekChemistryScenes::acid, "mekanism:chemical_oxidizer", "mekanism:chemical_infuser", "mekanism:rotary_condensentrator");
        s.add("thermal_evaporation/tower", MekChemistryScenes::tower, "mekanism:thermal_evaporation_controller", "mekanism:thermal_evaporation_valve", "mekanism:thermal_evaporation_block");
        s.add("electric_pump/deuterium", MekChemistryScenes::deuterium, "mekanism:electric_pump", "mekanism:electrolytic_separator");
        s.add("chemical_infuser/fuel", MekChemistryScenes::fuel, "mekanism:chemical_infuser", "mekanismgenerators:hohlraum");
    }
    private static void water(MekKit k, net.minecraft.core.BlockPos tank) { k.sync(tank, t -> { t.putFloat("scale", 1); t.put("fluid", MekKit.fluid("minecraft:water")); }); }

    static void polonium(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_polonium", "Turning nuclear waste into polonium", 0, 10); MekKit k = new MekKit(s); s.b.scaleSceneView(.9f);
        s.plate(); k.show(s.one(7, 1, 4), D); s.show(s.one(9, 1, 4), W); s.wait(6); k.show(s.one(8, 1, 4), W); s.wait(12);
        k.run(50, 10, .4f, new String[]{"sta:nuclear_waste"}, s.mid(9, 1, 4), s.mid(7, 1, 4)); k.on(s.at(7, 1, 4));
        s.say(s.side(7, 1, 4, N), "The waste from your reactor is not rubbish. A Chemical Oxidizer turns each piece into 2,000 mB of gas");
        k.show(s.one(6, 1, 4), D); s.wait(14); k.on(s.at(6, 1, 4));
        s.say(s.top(6, 2, 4), "A Solar Neutron Activator goes next to it. Ten mB of waste make one of polonium. It needs open sky and stops at night");
        s.every(16, () -> s.dust(ParticleTypes.END_ROD, s.mid(6, 4, 4), .4, new Vec3(0, -.12, 0), .5f, 8));
        k.show(s.box(4, 1, 3, 6, 1, 3), S); s.wait(12); k.fill(s.box(4, 1, 3, 6, 1, 3), "polonium", 1);
        s.say(s.top(5, 1, 3), "Polonium leaves by the front, unlike most machines", PonderPalette.GREEN);
        k.show(s.one(3, 1, 3), D); s.wait(10); k.show(s.box(3, 1, 4, 3, 1, 6), N); s.show(s.box(3, 2, 3, 3, 3, 3), D); s.wait(12); water(k, s.at(3, 1, 6)); k.fill(s.box(3, 1, 4, 3, 1, 5), "minecraft:water", 1); k.on(s.at(3, 1, 3));
        s.say(s.side(3, 1, 3, N), "The Pressurized Reaction Chamber takes 1,000 mB of it with a bucket of water and one Fluorite Dust, and makes a pellet");
        k.show(s.one(2, 1, 3), E); s.wait(12);
        s.every(30, () -> s.dust(ParticleTypes.WITCH, s.top(2, 1, 3), .2, Vec3.ZERO, .4f, 10));
        s.say(s.side(2, 1, 3, W), "It also makes 1,000 mB of spent waste, which comes out on the right. A Radioactive Waste Barrel gets rid of it, one mB a second", PonderPalette.RED);
        k.face(s.at(3, 1, 3), N, PonderPalette.OUTPUT, 150); s.wait(4); k.show(s.one(3, 1, 2), S); s.show(s.one(3, 1, 1), S); s.wait(12);
        k.run(60, 12, .4f, new String[]{"mekanism:pellet_polonium"}, s.mid(3, 1, 3), s.mid(3, 1, 1));
        s.say(s.top(3, 1, 2), "The right side is taken, so set the front to Output for items and take the pellets out there");
        s.say(s.side(2, 1, 3, W), "If the Barrel fills up, everything stops. If you break it while it is full, it gets on everyone", PonderPalette.RED);
        s.done();
    }

    static void acid(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_acid", "Making sulfuric acid", 0, 10); MekKit k = new MekKit(s); s.b.scaleSceneView(.9f);
        s.plate(); k.show(s.one(7, 1, 6), D); s.show(s.one(9, 1, 6), W); s.wait(6); k.show(s.one(8, 1, 6), W); s.wait(12);
        k.run(50, 10, .4f, new String[]{"mekanism:dust_sulfur"}, s.mid(9, 1, 6), s.mid(7, 1, 6)); k.on(s.at(7, 1, 6));
        s.say(s.side(7, 1, 6, N), "A Chemical Oxidizer turns solids into gas. Sulfur dust becomes sulfur dioxide");
        k.show(s.one(6, 1, 6), D); s.wait(6); k.show(s.one(5, 1, 6), E); s.wait(12); k.on(s.at(6, 1, 6));
        s.say(s.side(6, 1, 6, N), "A Chemical Infuser mixes two gases, one from each side. Add oxygen and you have sulfur trioxide");
        k.show(s.one(6, 1, 5), N); k.show(s.one(6, 1, 4), D); s.wait(12); k.fill(s.one(6, 1, 5), "mekanism:sulfur_trioxide", 1);
        s.say(s.top(6, 1, 5), "The mixture leaves by the front, so the next Infuser is turned to catch it on its side");
        k.show(s.one(6, 1, 2), D); s.wait(6); k.show(s.box(4, 1, 2, 5, 1, 2), E); s.wait(10); water(k, s.at(4, 1, 2)); k.fill(s.one(5, 1, 2), "minecraft:water", 1); s.wait(8);
        s.say(s.side(6, 1, 2, N), "The last part is water vapour. A Rotary Condensentrator turns a fluid into gas, or back again. A button in its window decides which", PonderPalette.BLUE);
        s.b.rotateCameraY(-35); s.wait(12);
        k.show(s.box(7, 1, 2, 7, 1, 3).add(s.one(6, 1, 3)), W); s.wait(12); k.fill(s.box(7, 1, 2, 7, 1, 3).add(s.one(6, 1, 3)), "water_vapor", 1); k.on(s.at(6, 1, 2), s.at(6, 1, 4)); s.wait(8);
        s.say(s.top(7, 1, 2), "Its gas side is the left and its fluid side is the right");
        s.b.rotateCameraY(35); s.wait(12);
        k.show(s.box(3, 1, 4, 5, 1, 4), E); s.wait(12); k.fill(s.box(4, 1, 4, 5, 1, 4), "mekanism:sulfuric_acid", 1);
        s.say(s.top(4, 1, 4), "Trioxide and vapour make sulfuric acid, one mB from one of each. The Dissolution Chamber drinks this", PonderPalette.GREEN);
        s.done();
    }

    static void tower(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_evaporation", "Lithium out of water, slowly", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(.68f); s.b.setSceneOffsetY(-2);
        var solar = s.one(3, 7, 3).add(s.one(6, 7, 3)).add(s.one(3, 7, 6)).add(s.one(6, 7, 6));
        s.plate(); k.show(s.box(3, 1, 3, 6, 1, 6), D); s.wait(12);
        s.say(s.top(4, 1, 4), "A Thermal Evaporation Plant is a chimney. The floor is four by four and the middle is hollow");
        k.rise(3, 2, 3, 6, 4, 6, 6); s.wait(10);
        s.say(s.side(4, 3, 3, N), "One of the blocks in the wall has to be the Controller");
        s.say(s.side(3, 2, 4, W), "Valves let fluid in and out. Two or three will do", PonderPalette.BLUE);
        for (int y = 5; y <= 6; y++) { k.show(s.box(3, y, 3, 6, y, 6), D); s.wait(6); } k.show(s.box(3, 7, 3, 6, 7, 6).substract(solar), D); s.wait(12);
        s.say(s.top(4, 7, 3), "It can be up to 18 blocks high. Leave the top open. Taller holds more and boils faster");
        k.show(solar, D); s.wait(14);
        s.say(s.mid(3, 9, 3), "It runs on heat. An Advanced Solar Generator in each top corner warms it for nothing, and a Resistive Heater against a Valve is faster", PonderPalette.RED);
        k.formed(s.at(4, 3, 3), s.at(3, 1, 3), s.at(6, 7, 6), 112, t -> { t.putFloat("scale", .8f); t.put("fluid", MekKit.fluid("minecraft:water")); }); k.on(s.at(4, 3, 3));
        k.puff(ParticleTypes.CLOUD, s.mid(5, 7, 5), 12); s.wait(10);
        s.say(s.mid(4, 7, 4), "Water goes in and brine comes out, a tenth as much. Then a second tower turns ten brine into one lithium");
        s.say(s.side(3, 4, 5, W), "Lithium comes out as a fluid. A Rotary Condensentrator makes it a gas, and a Solar Neutron Activator makes that tritium", PonderPalette.GREEN);
        s.say(s.side(4, 3, 3, N), "If you have lithium ingots or helium-3 already, an Oxidizer gets you there with no tower at all");
        s.done();
    }

    static void deuterium(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_deuterium", "Heavy water", 0, 10); MekKit k = new MekKit(s); s.b.scaleSceneView(.9f);
        s.plate(); s.wait(6); k.show(s.one(6, 1, 6), D); s.wait(14);
        s.say(s.side(6, 1, 6, W), "An Electric Pump stands on top of what it pumps. The sea is fine. It does not run out");
        s.click(s.top(6, 1, 6), "mekanism:upgrade_filter", 70);
        s.say(s.top(6, 1, 6), "Put a Filter Upgrade in it and it keeps only the heavy water", PonderPalette.BLUE);
        k.show(s.box(6, 2, 4, 6, 2, 6).add(s.one(6, 1, 4)), D); s.wait(12); k.fill(s.box(6, 2, 4, 6, 2, 6).add(s.one(6, 1, 4)), "mekanism:heavy_water", 1); k.on(s.at(6, 1, 6)); s.wait(6);
        s.say(s.top(6, 2, 5), "It comes out of the top. Pumps have power on any side, like everything else");
        k.show(s.one(6, 1, 3), D); s.wait(14); k.on(s.at(6, 1, 3));
        s.say(s.side(6, 1, 3, N), "An Electrolytic Separator splits it");
        k.show(s.box(7, 1, 3, 8, 1, 3), W); s.wait(12); k.fill(s.one(7, 1, 3), "mekanismgenerators:deuterium", 1);
        s.say(s.top(7, 1, 3), "Deuterium leaves on the left, one mB for every mB of heavy water", PonderPalette.RED);
        k.show(s.box(3, 1, 3, 5, 1, 3), E); s.wait(12); k.fill(s.box(4, 1, 3, 5, 1, 3), "mekanism:oxygen", 1);
        s.say(s.top(4, 1, 3), "Oxygen leaves on the right. Send it to your ore line or set it to Dumping, or it will hold up the deuterium", PonderPalette.BLUE);
        s.say(s.top(8, 1, 3), "Lighting a star takes about 70,000 mB of deuterium in store, which is a bit more than one Basic Chemical Tank");
        s.done();
    }

    static void fuel(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_fuel", "Fuel for the first spark", 1, 7); MekKit k = new MekKit(s); s.b.scaleSceneView(1.4f);
        s.plate(); k.show(s.one(4, 1, 5), D); s.wait(8); k.show(s.one(5, 1, 5), W); k.show(s.one(3, 1, 5), E); s.wait(14);
        s.say(s.top(5, 1, 5), "Deuterium on one side of a Chemical Infuser", PonderPalette.RED);
        s.say(s.top(3, 1, 5), "and tritium on the other. It does not mind which way round", PonderPalette.GREEN);
        k.show(s.box(4, 1, 3, 4, 1, 4), S); s.wait(12); k.fill(s.one(4, 1, 4), "mekanismgenerators:fusion_fuel", 1); k.on(s.at(4, 1, 5));
        s.say(s.top(4, 1, 4), "D-T Fuel comes out of the front. Collect a little of it in a Chemical Tank");
        var h = s.prop(s.mid(4, 3, 3), "mekanismgenerators:hohlraum", .9f); s.wait(6);
        s.say(s.mid(4, 3, 3), "This is a Hohlraum. It is a gold can the size of a pea and it holds 10 mB");
        s.fly(h, s.mid(4, 3, 3), s.mid(4, 1, 3), 16, 1); s.wait(16); s.remove(h); s.click(s.side(4, 1, 3, N), "mekanismgenerators:hohlraum", 60); s.yes(s.at(4, 1, 3));
        s.say(s.side(4, 1, 3, N), "Put it in the slot of the Tank and it fills up. It has to be full, or the reactor will not notice it", PonderPalette.GREEN);
        s.say(s.top(3, 1, 5), "You only mix fuel for the start. The running reactor wants deuterium and tritium in separate pipes");
        s.done();
    }
}
