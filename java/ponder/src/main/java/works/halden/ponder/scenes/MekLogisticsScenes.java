package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Pipes, sorters, cubes, and the block that does without pipes. Facts: config/Mekanism/tiers.toml. 2.5 J is one FE */
public final class MekLogisticsScenes {
    private MekLogisticsScenes() { }
    private static final Direction N = Direction.NORTH, D = Direction.DOWN, W = Direction.WEST;
    public static void shelve(Shelf s) {
        s.add("pipes/tiers", MekLogisticsScenes::pipes, MekBasicScenes.tiers("universal_cable", "mechanical_pipe", "pressurized_tube"));
        String[] t = MekBasicScenes.tiers("logistical_transporter"); s.add("logistical_transporter/sorting", MekLogisticsScenes::sorting, t[0], t[1], t[2], t[3], "mekanism:logistical_sorter", "mekanism:restrictive_transporter", "mekanism:diversion_transporter");
        s.add("energy_cube/basics", MekLogisticsScenes::cube, MekBasicScenes.tiers("energy_cube"));
        s.add("quantum_entangloporter/pair", MekLogisticsScenes::entangled, "mekanism:quantum_entangloporter");
    }

    static void pipes(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_pipes", "Cables, pipes and tubes", 0, 9); MekKit k = new MekKit(s);
        s.plate(); k.show(s.box(1, 1, 1, 1, 1, 7).add(s.box(7, 1, 1, 7, 1, 7)), D); s.wait(10);
        k.sync(s.at(7, 1, 4), t -> { t.putFloat("scale", 1); t.put("fluid", MekKit.fluid("minecraft:water")); });
        var a = k.show(s.box(2, 1, 1, 6, 1, 1), D); s.wait(12); k.fill(s.box(2, 1, 1, 6, 1, 1), "energy", 1); k.on(s.at(1, 1, 1));
        s.say(s.top(4, 1, 1), "Universal Cable carries power. It works with FE, so Create's machines and Mekanism's can share it", PonderPalette.GREEN);
        var c = k.show(s.box(2, 1, 7, 6, 1, 7), D); s.wait(12); k.fill(s.box(2, 1, 7, 6, 1, 7), "mekanism:oxygen", 1); k.on(s.at(1, 1, 7));
        s.say(s.top(4, 1, 7), "Pressurized Tube carries chemicals: gases, slurries, and whatever is in the tank with the warning on it");
        var w = k.show(s.box(2, 1, 4, 6, 1, 4), D); s.wait(12);
        s.say(s.top(4, 1, 4), "Mechanical Pipe carries fluids. This one is empty, because the tank is waiting to be asked", PonderPalette.BLUE);
        s.click(s.side(6, 1, 4, N), "mekanism:configurator", 60); s.wait(20); k.ends(s.at(6, 1, 4), 0, 0, 0, 0, 0, 2); s.wait(8); k.fill(s.box(2, 1, 4, 6, 1, 4), "minecraft:water", 1); k.on(s.at(1, 1, 4)); s.wait(10);
        s.say(s.side(6, 1, 4, N), "Sneak and click the end with a Configurator until it says Pull. The end grows a collar, and the water moves", PonderPalette.GREEN);
        s.say(s.side(2, 1, 4, N), "Push only gives, and None closes that side. Handy when two pipes run next to each other and should not meet");
        s.click(s.top(4, 1, 1), "mekanism:alloy_infused", 50); s.wait(24);
        k.hide(a, D); k.hide(w, D); k.hide(c, D);
        for (int z : new int[]{1, 4, 7}) { var n = k.show(s.box(2, 5, z, 6, 5, z), D); s.b.world().moveSection(n, new Vec3(0, -4, 0), 0); }
        k.fill(s.box(2, 5, 1, 6, 5, 1), "energy", 1); k.fill(s.box(2, 5, 4, 6, 5, 4), "minecraft:water", 1); k.fill(s.box(2, 5, 7, 6, 5, 7), "mekanism:oxygen", 1); s.dust(ParticleTypes.HAPPY_VILLAGER, s.top(4, 1, 1), 1.6, Vec3.ZERO, 3, 8); s.wait(20);
        s.say(s.top(4, 1, 1), "You need not dig a pipe up to improve it. Use an alloy on it and up to eight pieces go up a tier at once");
        s.say(s.top(4, 1, 1), "Basic cable moves 3,200 FE a tick. Advanced moves 51,200, Elite 409,600 and Ultimate over three million", PonderPalette.BLUE);
        s.done();
    }

    static void sorting(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_transporter", "Sending items to the right place", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(1.2f);
        s.plate(); s.show(s.one(7, 1, 4), D); s.wait(6); k.show(s.one(6, 1, 4), D); s.wait(14);
        s.say(s.side(6, 1, 4, N), "A Logistical Sorter goes against a chest or barrel and hands its contents to a Transporter");
        k.show(s.box(2, 1, 4, 5, 1, 4), Direction.EAST); s.show(s.one(1, 1, 4), D); s.wait(14); k.on(s.at(6, 1, 4));
        Vec3[] ahead = {s.mid(6, 1, 4), s.mid(3, 1, 4), s.mid(1, 1, 4)}, left = {s.mid(6, 1, 4), s.mid(3, 1, 4), s.mid(3, 1, 2), s.mid(2, 1, 2)}, right = {s.mid(6, 1, 4), s.mid(3, 1, 4), s.mid(3, 1, 6), s.mid(2, 1, 6)};
        Stage.Loop all = k.run(24, 8, .4f, new String[]{"minecraft:iron_ingot", "minecraft:copper_ingot", "minecraft:redstone"}, ahead);
        s.say(s.top(4, 1, 4), "Everything goes to the nearest place that has room for it");
        k.show(s.box(3, 1, 2, 3, 1, 3).add(s.box(3, 1, 5, 3, 1, 6)), D); s.show(s.one(2, 1, 2).add(s.one(2, 1, 6)), D); s.wait(16);
        s.click(s.side(6, 1, 4, N), 60); all.stop(); s.wait(20);
        k.run(72, 8, .4f, new String[]{"minecraft:iron_ingot"}, ahead); s.wait(24); k.run(72, 8, .4f, new String[]{"minecraft:copper_ingot"}, left); s.wait(24); k.run(72, 8, .4f, new String[]{"minecraft:redstone"}, right);
        s.say(s.side(6, 1, 4, N), "Give the Sorter a filter for each kind of item, and a colour for each filter");
        s.b.overlay().showOutline(PonderPalette.OUTPUT, "l", s.box(3, 1, 2, 3, 1, 3), 130); s.b.overlay().showOutline(PonderPalette.RED, "r", s.box(3, 1, 5, 3, 1, 6), 130);
        s.say(s.side(3, 1, 2, N), "Sneak and click a piece of Transporter with a Configurator to paint it. A painted piece only lets its own colour past", PonderPalette.OUTPUT);
        s.say(s.top(5, 1, 4), "Without a Sorter, set the first end to Pull. Basic takes one item at a time and Ultimate takes a stack", PonderPalette.GREEN);
        s.say(s.top(4, 1, 4), "Restrictive Transporter is only used when there is no other way. Diversion Transporter opens and shuts with redstone");
        s.done();
    }

    static void cube(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_cube", "Keeping power for later", 0, 9); MekKit k = new MekKit(s); s.b.scaleSceneView(1.2f);
        s.plate(); k.show(s.one(4, 1, 4), D); s.wait(14);
        s.say(s.side(4, 1, 4, W), "An Energy Cube gives power out of the side with the lit port, and takes it in on the other five");
        k.show(s.one(8, 1, 4), D); s.wait(6); k.show(s.box(5, 1, 4, 7, 1, 4), W); s.wait(12); k.on(s.at(8, 1, 4)); k.fill(s.box(5, 1, 4, 7, 1, 4), "energy", 1);
        s.say(s.top(6, 1, 4), "Put it between whatever makes the power and whatever uses it");
        k.show(s.box(2, 1, 4, 3, 1, 4), Direction.EAST); k.show(s.one(1, 1, 4), D); s.wait(14); k.fill(s.box(2, 1, 4, 3, 1, 4), "energy", 1); k.on(s.at(1, 1, 4));
        s.say(s.top(3, 1, 4), "It keeps going when the generator stops, for as long as there is anything in it", PonderPalette.GREEN);
        s.click(s.side(4, 1, 4, N), "mekanism:configurator", 70);
        s.say(s.side(4, 1, 4, N), "The sides can be changed like any other machine's. In its window there are slots for charging tools");
        for (int i = 0; i < 4; i++) { k.show(s.one(7 - 2 * i, 1, 1), D); s.wait(6); }
        s.wait(8);
        s.say(s.top(7, 1, 1), "Basic holds 1.6 million FE and gives 1,600 a tick. Every tier after that holds four times as much");
        s.say(s.top(1, 1, 1), "Ultimate holds 102 million. Break one and it keeps its charge, so you can carry power somewhere in your pocket", PonderPalette.BLUE);
        s.done();
    }

    static void entangled(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_entangloporter", "A pipe without the pipe", 0, 11); MekKit k = new MekKit(s); s.b.scaleSceneView(1.05f);
        s.plate(); k.show(s.one(8, 1, 3), D); s.wait(6); s.show(s.box(1, 1, 5, 3, 1, 9), Direction.UP); s.wait(8); k.show(s.one(2, 2, 7), D); s.wait(14);
        s.say(s.side(8, 1, 3, N), "Two Quantum Entangloporters on the same frequency are one block in two places");
        s.click(s.side(8, 1, 3, N), 60);
        s.say(s.side(8, 1, 3, N), "Make a frequency in the first one, give it a name, and choose the same name in the second");
        k.show(s.one(9, 1, 3), W); k.show(s.one(7, 1, 3), Direction.EAST); s.wait(14);
        Vec3 one = s.mid(8, 1, 3), two = s.mid(2, 2, 7);
        s.every(12, () -> { s.dust(ParticleTypes.PORTAL, one, .4, new Vec3(0, .3, 0), 2, 6); s.dust(ParticleTypes.REVERSE_PORTAL, two, .4, Vec3.ZERO, 2, 6); });
        s.say(s.top(9, 1, 3), "Power, fluids, chemicals, items and heat that go in here", PonderPalette.INPUT);
        k.show(s.one(2, 2, 6), Direction.SOUTH); s.wait(12); k.on(s.at(2, 2, 6));
        s.say(s.side(2, 2, 6, W), "come out there. The other end can be in the Nether, or on the Moon", PonderPalette.OUTPUT);
        s.say(s.side(2, 2, 7, W), "When it is new only the front gives things out, and Auto-eject is off for all five. Set the sides, then switch it on", PonderPalette.RED);
        s.say(s.top(8, 1, 3), "Both ends have to be loaded. An Anchor Upgrade in each keeps them awake while you are somewhere else");
        s.done();
    }
}
