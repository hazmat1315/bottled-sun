package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;
import works.halden.ponder.Wires;

/** Applied Energistics 2: charged certus, fluix, growing quartz, processors. Facts: AE2's guide and recipes, and what 20_easy_start.js changes about them */
public final class AeMaking {
    private AeMaking() { }
    public static void shelve(Shelf s) {
        s.add("ae/charger", AeMaking::charger, "ae2:charger", "ae2:crank", "ae2:charged_certus_quartz_crystal", "ae2:fluix_crystal");
        s.add("ae/certus", AeMaking::certus, "ae2:growth_accelerator", "ae2:certus_quartz_crystal", "ae2:flawless_budding_quartz", "ae2:flawed_budding_quartz", "ae2:chipped_budding_quartz", "ae2:damaged_budding_quartz");
        s.add("ae/inscriber", AeMaking::inscriber, "ae2:inscriber", "ae2:logic_processor", "ae2:calculation_processor", "ae2:engineering_processor", "ae2:logic_processor_press", "ae2:calculation_processor_press", "ae2:engineering_processor_press", "ae2:silicon_press");
        s.add("ae/processors", AeMaking::processors, "ae2:inscriber", "ae2:logic_processor", "ae2:calculation_processor", "ae2:engineering_processor");
    }

    static void charger(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_charger", "Charged certus and fluix", 0, 7);
        var c = s.at(1, 2, 2); var k = s.at(1, 3, 2);
        s.plate(); s.show(s.box(1, 1, 2, 1, 2, 2), Direction.DOWN); s.wait(6); s.show(s.one(1, 3, 2), Direction.DOWN); s.wait(14);
        s.click(s.side(1, 2, 2, Direction.NORTH), "ae2:certus_quartz_crystal", 40); s.wait(12); Wires.item(s, c, 0, "ae2:certus_quartz_crystal"); s.wait(24);
        s.click(s.top(1, 3, 2), 90); Stage.Loop turn = s.every(18, () -> { Wires.crank(s, k); s.dust(ParticleTypes.ELECTRIC_SPARK, s.mid(1, 2, 2), .3, Vec3.ZERO, .4f, 16); });
        s.say(s.top(1, 3, 2), "A Charger needs power from above or below. To begin with that can be a Crank and your own arm");
        turn.stop(); Wires.item(s, c, 0, "ae2:charged_certus_quartz_crystal"); s.b.effects().createRedstoneParticles(c, 0x8FD8FF, 16); s.wait(10);
        s.say(s.side(1, 2, 2, Direction.NORTH), "Certus quartz goes in and charged certus comes out. A funnel can only take finished ones, so it needs no filter");
        s.hide(s.one(1, 3, 2), Direction.UP); s.wait(16); s.set(s.at(1, 3, 2), "minecraft:air", false);
        s.show(s.one(1, 1, 3), Direction.NORTH); s.show(s.box(1, 2, 3, 1, 3, 3), Direction.NORTH); s.wait(4);
        s.set(k, "ae2:cable_bus", false); Wires.fresh(s, k, "ae2:fluix_glass_cable", Direction.DOWN, Direction.SOUTH); Wires.join(s, s.at(1, 3, 3), Direction.NORTH, true, 0); s.show(s.one(1, 3, 2), Direction.DOWN); s.wait(14);
        s.say(s.mid(1, 3, 2), "Later, run a cable to the top of it and retire the Crank. It is one crystal at a time, so build a few");
        s.b.rotateCameraY(-20); s.show(s.one(4, 1, 2), Direction.DOWN); s.wait(6); s.show(s.box(4, 1, 3, 5, 3, 4), Direction.DOWN); s.show(s.one(4, 3, 2), Direction.DOWN); s.wait(16);
        for (String i : new String[] {"ae2:charged_certus_quartz_crystal", "minecraft:quartz", "minecraft:redstone"}) { var e = s.drop(s.mid(4, 2, 2).add(0, .4, 0), Vec3.ZERO, i); s.wait(10); s.remove(e); }
        s.b.world().modifyBlockEntity(s.at(4, 3, 2), com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity.class, m -> m.startProcessingBasin());
        s.say(s.side(4, 1, 2, Direction.NORTH), "One charged certus, one nether quartz and one redstone in a Mixer. No heat needed");
        var f = s.prop(s.top(4, 1, 2).add(0, .5, -.2), "ae2:fluix_crystal", .7f);
        s.say(s.top(4, 1, 2).add(0, .5, -.2), "That makes two Fluix Crystals, which is what cables, drives and terminals are made from", PonderPalette.GREEN);
        s.remove(f); s.done();
    }

    static void certus(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_certus", "Growing certus quartz", 0, 7);
        var spots = new Direction[] {Direction.NORTH, Direction.WEST, Direction.UP}; var mid = s.at(3, 2, 3);
        s.plate(); s.show(s.one(1, 1, 1), Direction.DOWN); s.wait(14);
        var q = s.drop(s.mid(1, 3, 1), Vec3.ZERO, "ae2:quartz_block"); s.wait(8); var c = s.drop(s.mid(1, 3, 1), Vec3.ZERO, "ae2:charged_certus_quartz_crystal"); s.wait(18);
        s.say(s.top(1, 1, 1), "Drop a Certus Quartz Block and one charged certus into water. A moment later it is a budding block");
        s.remove(q); s.remove(c); s.dust(ParticleTypes.SPLASH, s.top(1, 1, 1), .3, Vec3.ZERO, 6, 10);
        var g = s.prop(s.top(1, 1, 1).add(0, .5, 0), "ae2:damaged_budding_quartz", .7f); s.wait(10);
        s.say(s.top(1, 1, 1).add(0, .5, 0), "Do it twice more with the same block, one charged certus each time. Damaged, then chipped, then flawed. Flawed lasts longest");
        s.fly(g, s.top(1, 1, 1).add(0, .5, 0), s.mid(3, 2, 3), 16, 1); s.wait(16); s.remove(g); s.show(s.one(3, 2, 3), Direction.UP); s.wait(12);
        for (Direction d : spots) { s.set(mid.relative(d), "ae2:small_quartz_bud[facing=" + d.getSerializedName() + "]", false); s.show(s.u.select().position(mid.relative(d)), d.getOpposite()); s.wait(4); }
        s.say(s.side(3, 2, 3, Direction.NORTH), "Buds grow on its open sides. Left alone this takes hours");
        s.show(s.one(4, 2, 3).add(s.one(3, 2, 4)).add(s.one(3, 1, 3)), Direction.UP); s.wait(8); s.show(s.box(3, 1, 4, 5, 1, 4).add(s.one(4, 1, 3)), Direction.NORTH); s.wait(12);
        for (int[] a : new int[][] {{4, 2, 3}, {3, 2, 4}, {3, 1, 3}}) s.tweak(s.at(a[0], a[1], a[2]), "powered", "true");
        Wires.power(s, s.box(3, 1, 3, 4, 1, 4), true);
        s.every(10, () -> s.dust(ParticleTypes.ELECTRIC_SPARK, s.mid(3, 2, 3), .8, Vec3.ZERO, .5f, 10));
        String[] size = {"medium_quartz_bud", "large_quartz_bud", "quartz_cluster"}; int[] n = {0};
        for (int i = 0; i < 9; i++) { int j = i; s.after(20 + i * 22, () -> { Direction d = spots[j % 3]; s.set(mid.relative(d), "ae2:" + size[j / 3] + "[facing=" + d.getSerializedName() + "]", false); }); }
        s.say(s.side(4, 2, 3, Direction.NORTH), "Put Growth Accelerators against it and give them power. They take it at the two ends with the pink bits");
        s.say(s.mid(3, 2, 4), "Each one makes it about ninety times faster. Three of them and three open sides is a good place to start");
        s.click(s.mid(3, 2, 2), "minecraft:iron_pickaxe", 50); s.wait(20); s.b.world().destroyBlock(s.at(3, 2, 2)); var got = s.drop(s.mid(3, 2, 2), new Vec3(0, .1, -.05), "ae2:certus_quartz_crystal"); s.wait(12);
        s.say(s.mid(3, 2, 2), "A fully grown cluster drops four crystals, or more with Fortune. Break it too soon and you get one lot of dust", PonderPalette.GREEN);
        s.remove(got); s.set(mid, "ae2:chipped_budding_quartz", true); s.wait(12);
        s.say(s.side(3, 2, 3, Direction.NORTH), "It wears out as it grows, one step at a time. Then it goes back in the water with another charged certus", PonderPalette.RED);
        s.say(s.top(3, 2, 3), "The other way is a drill on a Certus Quartz vein, which never wears out. It is chapter 3 before you can build one");
        s.done();
    }

    static void inscriber(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_inscriber", "Making a processor by hand", 0, 5);
        s.b.scaleSceneView(1.2f); var p = s.at(2, 2, 2); Vec3 out = s.mid(0, 2, 1), front = s.side(2, 2, 2, Direction.NORTH);
        s.plate(); s.show(s.box(2, 1, 2, 2, 2, 2), Direction.DOWN); s.wait(6); s.show(s.box(2, 1, 3, 2, 2, 3), Direction.NORTH); s.wait(14);
        s.say(front, "An Inscriber stamps circuits. It needs power on any side, and a press in the top slot");
        s.click(s.top(2, 2, 2), "ae2:logic_processor_press", 40); s.wait(14); Wires.item(s, p, 0, "ae2:logic_processor_press"); s.wait(16);
        s.click(front, "minecraft:gold_ingot", 40); s.wait(14); Wires.item(s, p, 2, "minecraft:gold_ingot"); s.wait(14); Wires.stamp(s, p); s.wait(16); Wires.item(s, p, 2, null);
        var a = s.prop(out, "ae2:printed_logic_processor", .7f); s.wait(6);
        s.say(out, "The logic press and a gold ingot make a printed logic circuit. The press stays in and does not wear out");
        Wires.item(s, p, 0, "ae2:silicon_press"); s.wait(8); Wires.item(s, p, 2, "ae2:silicon"); s.wait(12); Wires.stamp(s, p); s.wait(16); Wires.item(s, p, 2, null);
        Vec3 out2 = out.add(0, .9, 0); var c = s.prop(out2, "ae2:printed_silicon", .7f); s.wait(6);
        s.say(out2, "Swap in the silicon press and do the same with silicon. For silicon, mill certus into dust and smelt it");
        Wires.item(s, p, 0, null); s.fly(a, out, s.top(2, 2, 2), 14, 1); s.fly(c, out2, s.side(2, 2, 2, Direction.WEST), 14, 1); s.wait(14); s.remove(a); s.remove(c);
        Wires.item(s, p, 0, "ae2:printed_logic_processor"); Wires.item(s, p, 1, "ae2:printed_silicon"); s.wait(6); s.click(front, "minecraft:redstone", 40); s.wait(14); Wires.item(s, p, 2, "minecraft:redstone");
        s.say(front, "Now without a press: one circuit at the top, the other at the bottom and redstone in between");
        Wires.stamp(s, p); s.wait(16); for (int i = 0; i < 3; i++) Wires.item(s, p, i, null);
        var done = s.prop(out, "ae2:logic_processor", .8f); s.yes(p); s.wait(6);
        s.say(out, "One Logic Processor. Certus quartz makes a Calculation Processor and diamond makes an Engineering one, each with its own press", PonderPalette.GREEN);
        s.say(front, "In a hurry, a heated Mixer does it in one go: gold, certus or diamond, with silicon and redstone. All the presses come out of a Mixer too");
        s.remove(done); s.done();
    }

    static void processors(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_processors", "Processors without you", 0, 7);
        s.plate(); s.show(s.box(2, 1, 3, 4, 1, 3), Direction.UP); s.wait(5);
        for (int x = 2; x < 5; x++) { s.show(s.one(x, 2, 3), Direction.DOWN); s.wait(5); }
        s.show(s.box(2, 2, 4, 4, 2, 4).add(s.box(5, 1, 4, 5, 2, 4)), Direction.NORTH); s.wait(14);
        s.say(s.top(3, 2, 3), "Three Inscribers in a row can make processors by themselves");
        s.click(s.top(2, 2, 3), "ae2:logic_processor_press", 50); s.wait(12); Wires.item(s, s.at(2, 2, 3), 0, "ae2:logic_processor_press"); s.click(s.top(4, 2, 3), "ae2:silicon_press", 50); s.wait(12); Wires.item(s, s.at(4, 2, 3), 0, "ae2:silicon_press"); s.wait(8);
        s.say(s.top(2, 2, 3), "One outer Inscriber gets the logic press, the other gets the silicon press. The middle one gets none");
        s.show(s.box(0, 1, 3, 1, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 6).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH);
        s.show(s.box(5, 1, 3, 6, 2, 3), Direction.WEST); s.show(s.box(6, 1, 4, 6, 1, 6).add(s.box(6, 0, 7, 7, 1, 7)), Direction.NORTH); s.wait(12);
        s.feed(s.at(0, 1, 3), s.at(1, 1, 3), Direction.WEST, 44, "minecraft:gold_ingot"); s.feed(s.at(6, 1, 3), s.at(5, 1, 3), Direction.EAST, 44, "ae2:silicon"); s.wait(30);
        s.every(44, () -> { Wires.item(s, s.at(2, 2, 3), 2, "minecraft:gold_ingot"); Wires.item(s, s.at(4, 2, 3), 2, "ae2:silicon"); s.after(8, () -> { Wires.stamp(s, s.at(2, 2, 3)); Wires.stamp(s, s.at(4, 2, 3)); });
            s.after(24, () -> { Wires.item(s, s.at(2, 2, 3), 2, null); Wires.item(s, s.at(4, 2, 3), 2, null); Wires.send(s, "ae2:printed_logic_processor", s.mid(2, 2, 3).add(0, .2, -.6), s.mid(3, 2, 3).add(0, .2, -.6)); Wires.send(s, "ae2:printed_silicon", s.mid(4, 2, 3).add(0, -.1, -.6), s.mid(3, 2, 3).add(0, -.1, -.6)); }); });
        s.say(s.side(1, 1, 3, Direction.WEST), "Gold comes in on one side and silicon on the other");
        s.say(s.side(3, 2, 3, Direction.NORTH), "Open all three and switch on the button that pushes results out. The circuits then move to the middle on their own", PonderPalette.RED);
        s.show(s.box(3, 1, 0, 3, 2, 2), Direction.SOUTH); s.show(s.box(4, 1, 0, 6, 1, 0).add(s.box(7, 0, 0, 7, 1, 1)), Direction.WEST); s.wait(10);
        s.feed(s.at(3, 1, 0), s.at(3, 1, 2), Direction.NORTH, 44, "minecraft:redstone"); s.wait(30);
        s.every(44, () -> { Wires.item(s, s.at(3, 2, 3), 2, "minecraft:redstone"); s.after(6, () -> Wires.stamp(s, s.at(3, 2, 3))); s.after(22, () -> { Wires.item(s, s.at(3, 2, 3), 2, null); Wires.send(s, "ae2:logic_processor", s.mid(3, 2, 3), s.mid(3, 1, 3)); }); });
        s.say(s.side(3, 1, 2, Direction.WEST), "Redstone goes straight to the middle one, which does the last step");
        s.say(s.side(3, 1, 3, Direction.WEST), "It drops the processor in the barrel underneath. An Import Bus can pick it up from there", PonderPalette.GREEN);
        s.say(s.top(2, 2, 3), "Change the press and the metal for the other two kinds. Acceleration Cards make an Inscriber a great deal faster, and each takes four");
        s.done();
    }
}
