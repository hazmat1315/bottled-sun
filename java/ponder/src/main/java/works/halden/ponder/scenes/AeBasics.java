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

/** Applied Energistics 2: the network, and getting things in and out. Facts: AE2's own guide, ae2-common.toml, and the chapter 2 quests */
public final class AeBasics {
    private AeBasics() { }
    public static void shelve(Shelf s) {
        s.add("ae/first", AeBasics::first, "ae2:terminal", "ae2:crafting_terminal", "ae2:drive", "ae2:vibration_chamber", "ae2:energy_acceptor", "ae2:fluix_glass_cable");
        s.add("ae/drive", AeBasics::drive, "ae2:drive", "ae2:item_storage_cell_1k", "ae2:item_storage_cell_4k", "ae2:item_storage_cell_16k", "ae2:item_storage_cell_64k", "ae2:item_storage_cell_256k");
        s.add("ae/channels", AeBasics::channels, "ae2:controller", "ae2:fluix_smart_cable", "ae2:fluix_glass_cable");
        s.add("ae/controller", AeBasics::controller, "ae2:controller", "ae2:fluix_smart_cable", "ae2:fluix_smart_dense_cable", "ae2:fluix_covered_dense_cable");
        s.add("ae/shape", AeBasics::shape, "ae2:controller");
        s.add("ae/buses", AeBasics::buses, "ae2:import_bus", "ae2:export_bus");
        s.add("ae/storage_bus", AeBasics::storageBus, "ae2:storage_bus");
        s.add("ae/interface", AeBasics::stock, "ae2:interface", "ae2:cable_interface");
        s.add("ae/emitter", AeBasics::emitter, "ae2:level_emitter");
    }

    static void first(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_first", "Your first storage network", 0, 7);
        s.plate(); s.show(s.one(1, 1, 2), Direction.DOWN); s.wait(14);
        s.click(s.side(1, 1, 2, Direction.NORTH), "ae2:item_storage_cell_1k", 50); s.wait(16); Wires.cell(s, s.at(1, 1, 2), 0, "ae2:item_storage_cell_1k", "empty"); s.wait(10);
        s.say(s.side(1, 1, 2, Direction.NORTH), "A Drive holds storage cells, and the cells hold your things. Put one in");
        s.show(s.box(2, 1, 2, 4, 1, 2), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 1, 2, Direction.NORTH), "Fluix Cable joins everything up, and a Terminal sticks to the side of the cable");
        s.show(s.one(5, 1, 2), Direction.WEST); s.wait(14);
        s.click(s.top(5, 1, 2), "minecraft:coal", 50); s.wait(20); s.tweak(s.at(5, 1, 2), "active", "true");
        Wires.power(s, s.box(1, 1, 2, 4, 1, 2), true); s.b.effects().createRedstoneParticles(s.at(3, 1, 2), 0xB06CE0, 16);
        s.every(24, () -> s.dust(ParticleTypes.SMOKE, s.top(5, 1, 2), .2, new Vec3(0, .02, 0), .4f, 20));
        s.say(s.side(5, 1, 2, Direction.NORTH), "A Vibration Chamber burns coal for power. That is the whole network, and it works");
        s.click(s.side(3, 1, 2, Direction.NORTH), "create:iron_sheet", 60);
        Wires.cell(s, s.at(1, 1, 2), 0, "ae2:item_storage_cell_1k", "not_empty");
        String[] t = {"create:iron_sheet", "minecraft:redstone", "create:cogwheel"}; int[] n = {0};
        s.every(28, () -> Wires.send(s, t[n[0]++ % 3], s.mid(3, 1, 1), s.mid(3, 1, 2), s.mid(1, 1, 2)));
        s.say(s.side(3, 1, 2, Direction.NORTH), "Click the Terminal to put things in, take them out or search for them");
        s.b.rotateCameraY(-50); s.wait(16);
        s.show(s.one(4, 1, 3), Direction.NORTH); Wires.join(s, s.at(4, 1, 2), Direction.SOUTH, true, 0); s.wait(8);
        s.show(s.box(4, 1, 4, 4, 1, 7).add(s.one(5, 0, 7)), Direction.NORTH); s.wait(14);
        s.say(s.top(4, 1, 3), "Power from other mods goes in through an Energy Acceptor. An Alternator right next to it does nicely, and the coal can stay in the ground");
        s.b.rotateCameraY(50); s.wait(16);
        s.say(s.side(1, 1, 2, Direction.NORTH), "Up to eight devices will do without a Controller. The Drive and the Terminal make two. Cable and power do not count", PonderPalette.GREEN);
        s.done();
    }

    static void drive(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_drive", "Cells, bytes and types", 0, 5);
        s.b.scaleSceneView(1.25f);
        s.plate(); s.show(s.one(1, 1, 2), Direction.DOWN); s.wait(6); s.show(s.box(2, 1, 2, 4, 1, 2), Direction.DOWN); s.wait(14);
        s.click(s.side(1, 1, 2, Direction.NORTH), "ae2:item_storage_cell_1k", 60);
        for (int i = 0; i < 4; i++) { Wires.cell(s, s.at(1, 1, 2), i, "ae2:item_storage_cell_1k", i < 2 ? "not_empty" : "empty"); s.wait(7); }
        Vec3 front = s.side(1, 1, 2, Direction.NORTH);
        s.say(front, "A Drive has room for ten cells. Take a cell out and everything stored on it goes with it");
        s.say(front, "Eight items take up one byte. A 1k cell full of nothing but cobblestone holds about 8,000");
        s.say(front, "It can also only hold 63 different things. AE2 calls those types");
        Wires.cell(s, s.at(1, 1, 2), 0, "ae2:item_storage_cell_1k", "types_full"); s.wait(6);
        var sword = s.prop(s.mid(1, 3, 1), "minecraft:iron_sword", .7f); var hat = s.prop(s.mid(2, 3, 1), "minecraft:golden_helmet", .7f);
        s.say(s.mid(1, 3, 1), "Every worn or enchanted tool is a type of its own. Send those somewhere else, or one mob farm fills a cell by itself", PonderPalette.RED);
        s.remove(sword); s.remove(hat);
        s.say(front, "Green lamp: empty. Blue: something in it. Orange: no room for new types. Red: full");
        s.click(front, "ae2:item_storage_cell_4k", 60); s.wait(10); for (int i = 4; i < 7; i++) { Wires.cell(s, s.at(1, 1, 2), i, "ae2:item_storage_cell_4k", "empty"); s.wait(7); }
        s.say(front, "A 4k cell holds four times as much, but still 63 types. Several small cells beat one big one at the start");
        s.done();
    }

    static void channels(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_channels", "Channels, or why it is always nine", 0, 7);
        s.plate(); s.show(s.one(1, 1, 3), Direction.DOWN); s.wait(4);
        var cables = s.box(2, 1, 3, 5, 1, 3); Wires.join(s, s.at(5, 1, 3), Direction.EAST, false, 0); Wires.lines(s, s.box(2, 1, 3, 5, 2, 3), 0);
        s.show(cables, Direction.DOWN); s.wait(10);
        int[] n = {0};
        for (int x = 2; x < 6; x++) { int i = x; s.show(s.one(i, 1, 4), Direction.DOWN); s.wait(5); Wires.lines(s, s.box(2, 1, 3, 5, 2, 3), ++n[0]); s.wait(5); }
        for (int x = 2; x < 6; x++) { int i = x; s.show(s.one(i, 2, 3), Direction.DOWN); s.wait(5); Wires.lines(s, s.box(2, 1, 3, 5, 2, 3), ++n[0]); s.wait(5); }
        s.say(s.mid(3, 1, 3), "Drives, terminals, buses and most other machines each need one channel. Smart Cable shows how many are in use");
        s.frame(s.box(2, 1, 3, 5, 2, 4), "Four Drives and four Terminals make eight. A network without a Controller stops there", PonderPalette.GREEN);
        s.show(s.one(6, 1, 3).add(s.one(6, 1, 4)), Direction.DOWN); Wires.join(s, s.at(5, 1, 3), Direction.EAST, true, 0); s.wait(12);
        Wires.power(s, s.box(2, 1, 3, 6, 2, 4), false); Wires.lines(s, s.box(2, 1, 3, 6, 2, 3), 0);
        s.dust(ParticleTypes.SMOKE, s.mid(4, 2, 3), 1.5, new Vec3(0, .02, 0), 2, 24); s.wait(10);
        s.say(s.top(6, 1, 4), "Add a ninth and nothing works any more. Not just the ninth, all of it", PonderPalette.RED);
        s.hide(s.one(1, 1, 3), Direction.WEST); s.wait(16); s.set(s.at(1, 1, 3), "ae2:controller[state=online,type=block]", false); s.show(s.one(1, 1, 3), Direction.DOWN); s.wait(12);
        Wires.power(s, s.box(2, 1, 3, 5, 2, 4), true); Wires.lines(s, s.box(2, 1, 3, 5, 1, 3), 8); Wires.lines(s, s.box(2, 2, 3, 5, 2, 3), 1);
        s.say(s.top(1, 1, 3), "A Controller wakes the rest up again. It wants power too, and an Energy Acceptor can go on any side of it");
        s.say(s.side(6, 1, 4, Direction.NORTH), "But one cable carries eight channels and no more, so number nine is still dark. It needs a cable of its own, from another side of the Controller", PonderPalette.BLUE);
        s.done();
    }

    static void controller(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_controller", "What a Controller is for", 0, 8);
        s.b.scaleSceneView(.95f);
        s.plate(); s.show(s.box(4, 1, 5, 4, 1, 6), Direction.DOWN); s.wait(14);
        s.say(s.top(4, 1, 5), "Each side of a Controller gives out 32 channels. Think of a tree: the Controller is the trunk");
        s.show(s.box(1, 1, 5, 3, 2, 5), Direction.EAST); s.wait(6); s.show(s.box(1, 1, 6, 2, 1, 6), Direction.NORTH); s.wait(14);
        s.say(s.mid(2, 1, 5), "An ordinary cable takes eight of them. This one has four in use and room for four more");
        s.show(s.box(4, 1, 2, 4, 1, 4), Direction.SOUTH); s.wait(12);
        s.say(s.mid(4, 1, 3), "Dense Cable takes all 32. Buses and terminals do not fit on it");
        s.show(s.box(5, 1, 2, 7, 1, 2), Direction.WEST); s.show(s.box(1, 1, 2, 3, 1, 2), Direction.EAST); s.show(s.box(4, 1, 0, 4, 1, 1), Direction.SOUTH); s.show(s.box(4, 2, 2, 4, 3, 2), Direction.DOWN); s.wait(16);
        s.say(s.mid(4, 1, 2), "So run Dense Cable across the factory, and split it into four ordinary cables at the far end. Picture eight machines on each");
        s.b.overlay().showOutline(PonderPalette.RED, "loop", s.box(1, 1, 3, 1, 1, 4), 130);
        s.say(s.mid(1, 1, 4), "Do not join the ends of two branches. In a loop the channels all take the shortest way, and one cable fills up while the other sits empty", PonderPalette.RED);
        s.say(s.mid(2, 1, 5), "Cables of different colours do not touch each other, which helps when two run side by side. The colour does nothing else");
        s.done();
    }

    static void shape(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_shape", "Building a bigger Controller", 0, 7);
        s.plate(); s.show(s.box(3, 1, 3, 3, 1, 4), Direction.DOWN); s.wait(6); s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(5); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.say(s.mid(3, 2, 3), "Out of sides? Put more Controllers against the first one. They work as one, and one network can only have one");
        s.set(s.one(2, 2, 3).add(s.one(4, 2, 3)), "ae2:controller[state=conflicted,type=block]", false); s.show(s.one(2, 2, 3), Direction.EAST); s.show(s.one(4, 2, 3), Direction.WEST); s.wait(12);
        for (int y = 1; y < 4; y++) s.set(s.at(3, y, 3), "ae2:controller[state=conflicted,type=block]", false);
        s.wait(6);
        s.say(s.mid(3, 2, 3), "Red means you built a plus sign. No block may sit in the middle of two lines at once", PonderPalette.RED);
        s.hide(s.one(2, 2, 3), Direction.WEST); s.hide(s.one(4, 2, 3), Direction.EAST); s.wait(16);
        for (int y = 1; y < 4; y++) s.set(s.at(3, y, 3), "ae2:controller[state=online,type=" + (y == 2 ? "column_y" : "block") + "]", false);
        s.show(s.one(2, 3, 3).add(s.one(2, 1, 3)), Direction.EAST); s.wait(5); s.show(s.box(1, 1, 3, 1, 3, 3), Direction.EAST); s.wait(14);
        s.say(s.mid(2, 2, 3), "Lines, corners and hollow frames are all fine, up to 7 blocks each way", PonderPalette.GREEN);
        s.say(s.top(3, 3, 3), "Every block of it uses power all day, so two or three will do for a long time");
        s.done();
    }

    static void buses(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_buses", "Import and export", 0, 7);
        s.plate();
        s.show(s.box(1, 1, 3, 1, 2, 3), Direction.DOWN); s.show(s.box(1, 1, 0, 1, 2, 2).add(s.box(2, 1, 0, 8, 1, 0)).add(s.box(8, 0, 1, 8, 1, 1)), Direction.SOUTH); s.wait(8);
        s.show(s.box(4, 1, 4, 4, 2, 4), Direction.DOWN); s.show(s.box(2, 2, 3, 2, 3, 4), Direction.DOWN); Wires.stick(s, s.at(2, 2, 3), Direction.EAST, null); s.wait(4);
        s.show(s.one(3, 2, 4), Direction.DOWN); Wires.stick(s, s.at(3, 2, 4), Direction.NORTH, null); s.wait(10);
        s.feed(s.at(1, 1, 0), s.at(1, 1, 2), Direction.NORTH, 26, "ae2:certus_quartz_crystal"); s.wait(30);
        s.every(26, () -> Wires.send(s, "ae2:certus_quartz_crystal", s.mid(1, 2, 3), s.mid(2, 2, 3), s.mid(2, 2, 4), s.mid(2, 3, 4)));
        s.say(s.mid(2, 2, 3).add(-.3, 0, 0), "An Import Bus empties whatever it touches into the network. Here it clears the barrel at the end of a belt");
        s.show(s.box(3, 1, 3, 7, 1, 3).add(s.one(3, 2, 3)), Direction.DOWN); s.wait(8); Wires.stick(s, s.at(2, 2, 3), Direction.EAST, "ae2:export_bus"); s.wait(10);
        s.say(s.mid(2, 2, 3).add(.3, 0, 0), "An Export Bus sends things the other way. It does nothing until you open it and choose what to send", PonderPalette.RED);
        s.every(40, () -> Wires.send(s, "ae2:certus_quartz_crystal", s.mid(2, 3, 4), s.mid(2, 2, 4), s.mid(2, 2, 3), s.mid(3, 2, 3)));
        s.every(12, () -> s.dust(ParticleTypes.CRIT, s.mid(3, 2, 3).add(0, .3, 0), .25, Vec3.ZERO, .5f, 12));
        s.say(s.top(3, 2, 3), "This one keeps a Millstone fed with certus quartz, for as long as the network has any");
        Wires.stick(s, s.at(3, 2, 4), Direction.NORTH, "ae2:import_bus"); s.wait(8);
        s.every(40, () -> Wires.send(s, "ae2:certus_quartz_dust", s.mid(3, 2, 3), s.mid(3, 2, 4), s.mid(2, 2, 4), s.mid(2, 3, 4)));
        s.say(s.mid(3, 2, 4), "A second Import Bus brings the dust back. Choose the dust in this one, or it may take the quartz out again");
        s.click(s.mid(2, 2, 3), "ae2:speed_card", 70);
        s.say(s.mid(2, 2, 3), "Buses are slow, one item at a time. An Acceleration Card makes that eight, and four cards make it 96", PonderPalette.BLUE);
        s.done();
    }

    static void storageBus(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_storage_bus", "Using the chests you already have", 0, 7);
        s.plate(); for (int x = 1; x < 4; x++) { s.show(s.one(x, 1, 3), Direction.DOWN); s.wait(4); } s.wait(8);
        s.show(s.box(5, 1, 3, 5, 2, 3), Direction.DOWN); s.show(s.box(1, 2, 3, 4, 2, 3), Direction.DOWN); s.wait(16);
        s.say(s.mid(2, 2, 3), "A Storage Bus makes a chest part of the network. Everything inside shows up in the Terminal, and nothing has to move");
        String[] t = {"minecraft:cobblestone", "create:cogwheel", "minecraft:oak_log"}; int[] n = {0};
        s.every(30, () -> { int i = n[0]++ % 3; Wires.send(s, t[i], s.mid(4, 2, 2), s.mid(4, 2, 3), s.mid(1 + i, 2, 3), s.mid(1 + i, 1, 3)); });
        s.say(s.side(4, 2, 3, Direction.NORTH), "It works both ways. Things you put in at the Terminal can end up in the chests, so you can start without a Drive");
        s.say(s.top(3, 1, 3).add(0, -.4, -.5), "Barrels, chests and Item Vaults all do. Each bus takes one channel, so one large vault is better than nine small chests");
        s.click(s.mid(1, 2, 3), "minecraft:cobblestone", 70);
        s.say(s.mid(1, 2, 3), "Set a bus to cobblestone and give it a higher priority. All cobblestone then goes in that barrel, and your cells stay free", PonderPalette.GREEN);
        s.done();
    }

    static void stock(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_interface", "Keeping things in stock", 0, 7);
        s.plate(); s.show(s.box(5, 1, 3, 5, 2, 4), Direction.DOWN); s.show(s.box(4, 2, 3, 4, 2, 4), Direction.DOWN); s.wait(6); s.show(s.box(3, 1, 3, 3, 2, 3), Direction.DOWN); s.wait(14);
        s.say(s.top(3, 2, 3), "An Interface is the front door of a network. Funnels, pipes and hoppers can all use it");
        s.show(s.box(3, 1, 0, 3, 2, 2).add(s.box(4, 1, 0, 7, 1, 0)).add(s.box(7, 0, 0, 7, 1, 1)), Direction.SOUTH); s.wait(10);
        Stage.Loop in = s.feed(s.at(3, 1, 0), s.at(3, 1, 2), Direction.NORTH, 24, "minecraft:raw_iron", "minecraft:raw_copper"); s.wait(26);
        Stage.Loop go = s.every(24, () -> Wires.send(s, "minecraft:raw_iron", s.mid(3, 2, 3), s.mid(4, 2, 3), s.mid(5, 2, 3)));
        s.say(s.side(3, 2, 3, Direction.NORTH), "Leave it empty, and whatever you push in goes straight into storage. One Interface can take in a whole belt");
        in.stop(); go.stop(); s.wait(24); s.clear(s.at(3, 1, 2));
        s.click(s.top(3, 2, 3), "create:iron_sheet", 70);
        s.say(s.top(3, 2, 3), "Or tell it what to keep: 64 Iron Sheets, say. It has room for nine different things");
        s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 7).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH); s.wait(10);
        s.drain(s.at(2, 1, 3), s.at(0, 1, 3), Direction.EAST, 30, "create:iron_sheet");
        s.every(30, () -> Wires.send(s, "create:iron_sheet", s.mid(5, 2, 3), s.mid(4, 2, 3), s.mid(3, 2, 3)));
        s.say(s.side(2, 2, 3, Direction.WEST), "Take some out and it fills itself up again. This is how you feed a machine from storage without filling it to the brim");
        s.click(s.top(3, 2, 3), "ae2:crafting_card", 60);
        s.say(s.top(3, 2, 3), "With a Crafting Card in it, the network makes more when it runs out. That needs autocrafting, which comes later", PonderPalette.BLUE);
        s.done();
    }

    static void emitter(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_emitter", "Enough is enough", 0, 7);
        s.plate(); s.show(s.box(3, 1, 3, 3, 2, 3), Direction.DOWN); s.show(s.box(5, 1, 3, 5, 3, 3), Direction.DOWN); s.wait(6);
        Wires.stick(s, s.at(2, 3, 3), Direction.DOWN, null);
        s.show(s.box(2, 3, 3, 4, 3, 3), Direction.DOWN); s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 7).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH); s.wait(12);
        Stage.Loop f = s.feed(s.at(0, 1, 3), s.at(2, 1, 3), Direction.WEST, 24, "minecraft:gravel"); s.wait(20);
        s.say(s.top(2, 1, 3), "This barrel is on the network, and gravel keeps coming. Left alone it will fill the barrel, and then your cells");
        Wires.stick(s, s.at(2, 3, 3), Direction.DOWN, "ae2:level_emitter"); s.wait(8);
        s.say(s.mid(2, 3, 3).add(0, -.3, 0), "A Level Emitter counts one item in the whole network and gives a redstone signal. It needs no channel");
        s.click(s.mid(2, 3, 3), "minecraft:gravel", 70);
        s.say(s.mid(2, 3, 3), "Set it to gravel and a number, and tell it to switch on when there is that much or more");
        f.stop(); s.wait(4);
        Wires.lamp(s, s.at(2, 3, 3), Direction.DOWN, true); s.tweak(s.at(2, 2, 3), "powered", "true"); s.b.effects().createRedstoneParticles(s.at(2, 2, 3), 0xFF2020, 14);
        s.wait(10);
        s.say(s.side(2, 2, 3, Direction.WEST), "Now it does. A funnel with a redstone signal stays shut, so the belt waits", PonderPalette.RED);
        s.say(s.mid(2, 3, 3), "It also works upside down: a signal when you are running low, to start a drill or a crusher", PonderPalette.GREEN);
        s.done();
    }
}
