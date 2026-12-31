package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Screens;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** ComputerCraft: Tweaked. Facts: the programs inside its jar, Create's own peripherals, and the Hacker quests */
public final class CcScenes {
    private CcScenes() { }
    public static void shelve(Shelf s) {
        s.add("cc/first", CcScenes::first, "computercraft:computer_normal", "computercraft:computer_advanced");
        s.add("cc/peripherals", CcScenes::peripherals, "computercraft:wired_modem", "computercraft:cable", "computercraft:wired_modem_full", "computercraft:computer_normal", "computercraft:computer_advanced");
        s.add("cc/monitor", CcScenes::monitor, "computercraft:monitor_normal", "computercraft:monitor_advanced");
        s.add("cc/turtle", CcScenes::turtle, "computercraft:turtle_normal", "computercraft:turtle_advanced");
        s.add("cc/scram", CcScenes::scram, "computercraft:computer_advanced", "computercraft:computer_normal", "computercraft:redstone_relay");
    }
    /** A program, in green, with time to read it line by line */
    private static void code(Stage s, Vec3 at, String... lines) { int n = 50 + 26 * lines.length; s.b.overlay().showText(n).text(String.join("\n", lines)).pointAt(at).placeNearTarget().colored(PonderPalette.GREEN).attachKeyFrame(); s.wait(n + 10); }

    static void first(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "cc_first", "Your first program", 0, 5);
        s.b.scaleSceneView(1.15f);
        var pc = s.at(2, 1, 2); Vec3 face = s.side(2, 1, 2, Direction.NORTH);
        s.plate(); s.show(s.one(2, 1, 2), Direction.DOWN); s.wait(6); s.show(s.one(2, 1, 3), Direction.DOWN); s.wait(14);
        s.click(s.side(2, 1, 2, Direction.NORTH), 40); s.wait(20); s.tweak(pc, "state", "blinking"); s.wait(6);
        s.say(s.side(2, 1, 2, Direction.NORTH), "A Computer runs small programs that you write yourself. Right-click it and type edit startup");
        code(s, face, "while true do", "  redstone.setOutput(\"back\", true)", "  sleep(1)", "  redstone.setOutput(\"back\", false)", "  sleep(1)", "end");
        s.say(face, "This one switches the redstone at its back on and off. Press Ctrl for the menu, then Save, then Exit");
        s.tweak(pc, "state", "on"); boolean[] lit = {false};
        s.every(20, () -> { lit[0] = !lit[0]; s.tweak(s.at(2, 1, 3), "lit", String.valueOf(lit[0])); });
        s.say(s.top(2, 1, 3), "Type startup to run it. A program with that name also starts by itself every time the Computer switches on", PonderPalette.GREEN);
        s.say(s.side(2, 1, 2, Direction.WEST), "The sides are called front, back, left, right, top and bottom. Left means the Computer's own left, not yours");
        s.say(s.side(2, 1, 2, Direction.NORTH), "Stuck in a loop? Hold Ctrl and T for a second and it stops", PonderPalette.RED);
        s.done();
    }

    static void peripherals(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "cc_peripherals", "Reading your machines", 0, 7);
        Vec3 face = s.side(1, 1, 2, Direction.NORTH);
        s.plate(); s.show(s.one(1, 1, 2), Direction.DOWN); s.wait(5); s.show(s.box(5, 1, 2, 5, 1, 7).add(s.one(6, 0, 7)), Direction.NORTH); s.show(s.one(3, 2, 2), Direction.DOWN); s.wait(14);
        s.say(s.side(1, 1, 2, Direction.NORTH), "A Computer can ask other blocks how they are getting on. If one is right next to it, it needs nothing else");
        s.show(s.box(2, 1, 2, 4, 1, 2), Direction.UP); s.wait(14);
        s.say(s.mid(3, 1, 2), "For anything further away, use Networking Cable with a Wired Modem at each end");
        s.click(s.mid(4, 1, 2), 30); s.wait(14); s.tweak(s.at(4, 1, 2), "modem", "east_on_peripheral"); s.wait(10); s.click(s.mid(3, 1, 2), 30); s.wait(14); s.tweak(s.at(3, 1, 2), "modem", "up_on_peripheral"); s.wait(6);
        s.say(s.mid(4, 1, 2), "Right-click every modem to switch it on. It turns red, and the chat tells you the name of what it found", PonderPalette.RED);
        code(s, face, "s = peripheral.find(\"Create_Speedometer\")", "print(s.getSpeed())", "> 64");
        s.say(s.top(5, 1, 2), "That asks the Speedometer. Create's gauges, stations and gearshifts all answer, and so do most of Mekanism's machines");
        code(s, face, "b = peripheral.find(\"minecraft:barrel\")", "print(b.getItemDetail(1).displayName)", "> Iron Sheet");
        s.say(s.side(3, 2, 2, Direction.NORTH), "Barrels and chests can say what is in them, and move it to another chest on the same cable", PonderPalette.GREEN);
        s.say(s.side(1, 1, 2, Direction.NORTH), "Not sure what a block can do? Type peripherals for a list of names. The rest is on the ComputerCraft wiki");
        s.done();
    }

    static void monitor(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "cc_monitor", "A wall of screens", 0, 6);
        Vec3 face = new Vec3(2.5, 1.35, 2.97);
        s.plate(); s.show(s.one(4, 1, 3), Direction.DOWN); s.wait(5); for (int x = 3; x > 0; x--) { s.show(s.box(x, 1, 3, x, 2, 3), Direction.DOWN); s.wait(5); } s.wait(12); Screens.glass(s, new Vec3(2.5, 2, 2.99), Direction.NORTH, 2.78f, 1.78f); s.wait(4);
        s.say(s.side(2, 2, 3, Direction.NORTH), "Monitors placed next to each other join up into one big screen");
        s.say(s.side(4, 1, 3, Direction.NORTH), "One of them has to touch the Computer, or be joined to it with Wired Modems");
        code(s, s.side(4, 1, 3, Direction.NORTH), "m = peripheral.find(\"monitor\")", "m.setTextScale(2)", "m.write(\"Hello\")");
        var hello = Screens.write(s, face.add(.6, .9, 0), Direction.NORTH, 2, Screens.WHITE, "Hello"); s.wait(6);
        s.say(s.side(4, 1, 3, Direction.NORTH), "Find it, choose how big the letters are, and write something");
        s.remove(hello);
        ElementLink<?>[] last = {null}; int[] n = {0};
        s.every(24, () -> { @SuppressWarnings("unchecked") var old = (ElementLink<EntityElement>) last[0]; if (old != null) s.remove(old); n[0]++; last[0] = Screens.write(s, face, Direction.NORTH, 1.3f, Screens.AMBER, "HALDEN WORKS\nSteel   " + (412 + n[0] * 6) + "\nPlastic  " + (96 + n[0]) + "\nNaphtha OK"); });
        s.wait(8);
        s.say(s.side(2, 2, 3, Direction.NORTH), "Put that in a loop and you have a control room", PonderPalette.GREEN);
        s.click(s.side(2, 2, 3, Direction.NORTH), 70);
        s.say(s.side(2, 2, 3, Direction.NORTH), "Advanced Monitors show colours, and your program can tell when somebody touches them. That is how you make buttons", PonderPalette.BLUE);
        s.done();
    }

    static void turtle(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "cc_turtle", "A computer with a pickaxe", 0, 7);
        Vec3 home = s.mid(1, 1, 3);
        s.plate(); s.show(s.box(3, 1, 3, 6, 2, 5), Direction.DOWN); s.wait(6); var t = s.piece(s.one(1, 1, 3), Direction.DOWN); s.wait(16);
        s.say(home, "A Turtle is a Computer that can move, dig and build");
        s.click(home, "minecraft:diamond_pickaxe", 60);
        s.say(home, "It needs a tool. Craft it together with a diamond pickaxe and it becomes a Mining Turtle");
        s.click(home, "minecraft:coal", 60); s.wait(6);
        s.say(home, "It needs fuel to move. Open it, put coal in and type refuel all. One piece of coal is good for 80 blocks", PonderPalette.RED);
        code(s, home, "while turtle.getFuelLevel() > 0 do", "  turtle.dig()", "  turtle.forward()", "end");
        s.b.world().moveSection(t, new Vec3(1, 0, 0), 8); s.wait(12);
        for (int x = 3; x < 6; x++) { for (int i = 0; i < 8; i++) { s.b.world().incrementBlockBreakingProgress(s.at(x, 1, 3)); s.wait(1); } s.b.world().destroyBlock(s.at(x, 1, 3)); s.wait(4); s.b.world().moveSection(t, new Vec3(1, 0, 0), 8); s.wait(12); }
        s.say(s.top(4, 2, 3), "This digs a tunnel until the fuel runs out. What it digs goes in its own sixteen slots", PonderPalette.GREEN);
        s.say(s.top(4, 2, 3), "Some programs are built in. Type excavate 5 and it digs a hole five blocks wide, all the way down, and carries the lot back up");
        s.say(s.top(4, 2, 3), "It stops if you leave and nothing keeps its chunk loaded. You will find it exactly where it was, in the dark");
        s.done();
    }

    static void scram(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "cc_scram", "An automatic emergency stop", 0, 7);
        var out = s.box(2, 1, 1, 2, 1, 2);
        s.plate(); s.show(s.box(2, 1, 0, 2, 1, 7).add(s.one(3, 0, 7)), Direction.DOWN); s.wait(8); s.show(s.one(5, 1, 3), Direction.DOWN); s.wait(12);
        Stage.Loop dig = s.every(8, () -> s.dust(ParticleTypes.CRIT, s.side(2, 1, 0, Direction.SOUTH), .3, Vec3.ZERO, .5f, 8));
        s.say(s.side(2, 1, 1, Direction.WEST), "Something is running, and one day it will need to stop before you get there");
        s.show(s.one(4, 1, 3), Direction.EAST); s.wait(12);
        s.say(s.top(4, 1, 3), "A Comparator turns how full something is into a number from 0 to 15. On a reactor, put it on the core");
        s.show(s.one(3, 1, 3), Direction.DOWN); s.wait(8);
        code(s, s.side(3, 1, 3, Direction.NORTH), "while true do", "  if redstone.getAnalogInput(\"right\") > 10 then", "    redstone.setOutput(\"left\", true)", "  end", "  sleep(0.5)", "end");
        s.say(s.side(3, 1, 3, Direction.NORTH), "The Computer reads that number twice a second. Above 10, it sends redstone to the Clutch on its other side");
        s.tweak(s.at(4, 1, 3), "powered", "true"); s.b.effects().createRedstoneParticles(s.at(4, 1, 3), 0xFF2020, 12); s.wait(12);
        s.tweak(s.at(2, 1, 3), "powered", "true"); s.b.effects().createRedstoneParticles(s.at(2, 1, 3), 0xFF2020, 12); s.b.world().setKineticSpeed(out, 0); dig.stop(); s.wait(8);
        s.say(s.side(2, 1, 3, Direction.WEST), "The drive stops. For control rods, use a Gearshift instead: it turns them round and sends them down", PonderPalette.RED);
        s.say(s.top(5, 1, 3), "Name the program startup, and try it once on purpose before you need it", PonderPalette.GREEN);
        s.done();
    }
}
