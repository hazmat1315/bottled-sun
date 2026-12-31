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

/** Applied Energistics 2: autocrafting. Facts: AE2's guide, and the Autocrafting quest in chapter 6 */
public final class AeCrafting {
    private AeCrafting() { }
    public static void shelve(Shelf s) {
        s.add("ae/autocraft", AeCrafting::autocraft, "ae2:pattern_provider", "ae2:molecular_assembler", "ae2:pattern_encoding_terminal", "ae2:blank_pattern", "ae2:1k_crafting_storage");
        s.add("ae/provider", AeCrafting::provider, "ae2:pattern_provider", "ae2:cable_pattern_provider");
        s.add("ae/cpu", AeCrafting::cpu, "ae2:1k_crafting_storage", "ae2:4k_crafting_storage", "ae2:16k_crafting_storage", "ae2:64k_crafting_storage", "ae2:256k_crafting_storage", "ae2:crafting_unit", "ae2:crafting_accelerator", "ae2:crafting_monitor");
    }

    static void autocraft(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_autocraft", "Your first automatic recipe", 0, 7);
        s.plate(); Wires.join(s, s.at(3, 1, 3), Direction.UP, false, 0); Wires.join(s, s.at(4, 1, 3), Direction.EAST, false, 0);
        s.show(s.box(1, 1, 3, 4, 1, 4), Direction.DOWN); s.wait(14);
        s.say(s.side(4, 1, 3, Direction.NORTH), "A working network can also do your crafting. It needs three more things");
        s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(8); Wires.join(s, s.at(3, 1, 3), Direction.UP, true, 0); s.wait(4);
        s.say(s.side(3, 2, 3, Direction.WEST), "First a Pattern Provider. It holds nine recipes and hands out the ingredients");
        s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 3, 3, Direction.WEST), "Then a Molecular Assembler, touching the Provider. It is the crafting table");
        s.show(s.one(5, 1, 3), Direction.WEST); Wires.join(s, s.at(4, 1, 3), Direction.EAST, true, 0); s.wait(14);
        s.say(s.side(5, 1, 3, Direction.NORTH), "And a Crafting Storage, which works out the order and keeps hold of the parts. One block is enough to begin with");
        s.click(s.side(2, 1, 3, Direction.NORTH), "ae2:blank_pattern", 70);
        s.say(s.side(2, 1, 3, Direction.NORTH), "Put a Blank Pattern in the Pattern Encoding Terminal, lay out the recipe and press the arrow. Here that is a Cogwheel");
        Vec3 enc = s.mid(2, 1, 2); var pat = s.prop(enc, "ae2:blank_pattern", .55f); s.fly(pat, enc, s.side(3, 2, 3, Direction.WEST), 18, 1); s.wait(18); s.remove(pat); s.b.effects().indicateSuccess(s.at(3, 2, 3));
        s.say(s.side(3, 2, 3, Direction.WEST), "The finished pattern goes in the Provider. From now on the Terminal knows how to make one");
        s.click(s.side(4, 1, 3, Direction.NORTH), "create:cogwheel", 60); s.wait(20);
        s.every(44, () -> { for (String i : new String[] {"create:shaft", "minecraft:oak_planks"}) { double o = i.startsWith("c") ? .12 : -.12; Wires.send(s, i, s.mid(1, 1, 3), s.mid(3, 1, 3).add(o, 0, 0), s.mid(3, 3, 3).add(o, 0, 0)); }
            s.after(24, () -> s.dust(ParticleTypes.CRIT, s.mid(3, 3, 3), .35, Vec3.ZERO, 2, 8)); s.after(30, () -> Wires.send(s, "create:cogwheel", s.mid(3, 3, 3), s.mid(3, 1, 3), s.mid(1, 1, 3))); });
        s.say(s.side(4, 1, 3, Direction.NORTH), "Ask for sixty Cogwheels. The parts come out of storage, the Assembler does the work, and the Cogwheels go back in", PonderPalette.GREEN);
        s.say(s.side(3, 3, 3, Direction.WEST), "If a part has a pattern of its own, the network makes that first. Teach it the whole chain and you only ever ask for the end of it");
        s.done();
    }

    static void provider(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_provider", "Letting the network run your machines", 0, 7);
        s.plate(); s.show(s.box(1, 1, 4, 5, 1, 4).add(s.one(5, 1, 3)), Direction.DOWN); s.wait(6); s.show(s.one(3, 1, 3), Direction.DOWN); s.show(s.box(3, 1, 5, 3, 3, 5).add(s.box(3, 3, 3, 3, 3, 4)), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 1, 3, Direction.NORTH), "Not everything is made on a crafting table. The network can work a Mixer, a Press or a Crusher as well");
        s.show(s.one(2, 1, 3), Direction.EAST); s.wait(14);
        s.say(s.side(2, 1, 3, Direction.NORTH), "Put a Pattern Provider right against the machine. It pushes the ingredients into whatever it touches");
        s.click(s.side(2, 1, 3, Direction.NORTH), "ae2:blank_pattern", 70);
        s.say(s.side(2, 1, 3, Direction.NORTH), "Encode a processing pattern, not a crafting one: this goes in, that comes out. It never asks what happens in between");
        s.show(s.one(4, 1, 3), Direction.NORTH); s.wait(14);
        s.say(s.mid(4, 1, 3), "Something has to bring the result back. An Import Bus on the Basin will do");
        s.click(s.mid(4, 1, 3), "create:andesite_alloy", 70);
        s.say(s.mid(4, 1, 3), "Set it to the finished item only. Otherwise it pulls the ingredients straight out again and nothing gets made", PonderPalette.RED);
        s.every(70, () -> { Wires.send(s, "minecraft:andesite", s.mid(1, 1, 4), s.mid(2, 1, 4), s.mid(2, 1, 3), s.mid(3, 1, 3).add(0, .2, 0)); s.after(5, () -> Wires.send(s, "minecraft:iron_nugget", s.mid(1, 1, 4), s.mid(2, 1, 4), s.mid(2, 1, 3), s.mid(3, 1, 3).add(0, .2, 0)));
            s.after(22, () -> s.b.world().modifyBlockEntity(s.at(3, 3, 3), com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity.class, m -> m.startProcessingBasin()));
            s.after(52, () -> Wires.send(s, "create:andesite_alloy", s.mid(3, 1, 3).add(0, .2, 0), s.mid(4, 1, 3), s.mid(4, 1, 4), s.mid(1, 1, 4))); });
        s.say(s.top(3, 1, 3), "Now order Andesite Alloy like anything else, and the Mixer starts when you need some");
        s.say(s.side(2, 1, 3, Direction.NORTH), "With Blocking Mode on, the Provider waits until the Basin is empty. Use it for anything that two recipes have to share", PonderPalette.BLUE);
        s.done();
    }

    static void cpu(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_cpu", "A bigger crafting computer", 0, 7);
        s.plate(); s.show(s.box(5, 1, 4, 6, 1, 4), Direction.DOWN); s.wait(5);
        s.show(s.one(4, 1, 4), Direction.DOWN); s.wait(3); s.show(s.box(4, 1, 3, 4, 1, 3), Direction.DOWN); s.wait(3); s.show(s.box(3, 1, 3, 3, 1, 3), Direction.DOWN); s.wait(3); s.show(s.box(2, 1, 3, 2, 1, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(4, 1, 3, Direction.NORTH), "One lot of Crafting Storage does one job at a time. Big orders need more storage, because all the parts wait in there");
        s.show(s.one(4, 2, 3), Direction.DOWN); s.wait(4); s.show(s.one(2, 2, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(4, 2, 3, Direction.NORTH), "Co-Processing Units send work out faster. They are worth having when one Provider feeds several Assemblers");
        s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 2, 3, Direction.NORTH), "A Crafting Monitor shows what it is busy with. It is only there to look at");
        s.frame(s.box(2, 1, 3, 4, 2, 4), "All of it together has to be one solid box. This one still has holes at the back, so it does nothing", PonderPalette.RED);
        s.b.rotateCameraY(-70); s.wait(18);
        s.show(s.one(3, 1, 4), Direction.NORTH); s.wait(4); s.show(s.one(2, 1, 4), Direction.NORTH); s.wait(4); s.show(s.box(2, 2, 4, 4, 2, 4), Direction.DOWN); s.wait(16);
        for (int x = 2; x < 5; x++) for (int y = 1; y < 3; y++) for (int z = 3; z < 5; z++) { s.tweak(s.at(x, y, z), "formed", "true"); s.tweak(s.at(x, y, z), "powered", "true"); }
        s.b.effects().createRedstoneParticles(s.at(3, 2, 3), 0x8FD8FF, 20); s.yes(s.at(2, 1, 3)); s.wait(10);
        s.say(s.side(2, 2, 4, Direction.WEST), "Fill the gaps with plain Crafting Units. When the lines between the blocks disappear, it is working", PonderPalette.GREEN);
        s.b.rotateCameraY(70); s.wait(18);
        s.say(s.side(3, 1, 3, Direction.NORTH), "However big it is, it does one job at a time and takes one channel. For two orders at once, build a second box that does not touch the first");
        s.done();
    }
}
