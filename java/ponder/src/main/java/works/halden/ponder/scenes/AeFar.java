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

/** Applied Energistics 2 over a distance: tunnels, quantum bridges, wireless. Facts: AE2's guide, ae2-common.toml, AE2 Wireless Terminals */
public final class AeFar {
    private AeFar() { }
    public static void shelve(Shelf s) {
        s.add("ae/wireless", AeFar::wireless, "ae2:wireless_access_point", "ae2:wireless_terminal", "ae2:wireless_crafting_terminal", "ae2:wireless_booster");
        s.add("ae/p2p", AeFar::tunnel, "ae2:me_p2p_tunnel", "ae2:item_p2p_tunnel", "ae2:fluid_p2p_tunnel", "ae2:fe_p2p_tunnel", "ae2:redstone_p2p_tunnel", "ae2:memory_card");
        s.add("ae/quantum", AeFar::quantum, "ae2:quantum_ring", "ae2:quantum_link", "ae2:quantum_entangled_singularity");
    }

    static void wireless(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_wireless", "The network in your pocket", 0, 7);
        s.plate(); Wires.join(s, s.at(3, 3, 3), Direction.UP, false, 0); s.show(s.box(3, 1, 3, 5, 3, 3), Direction.UP); s.wait(8);
        s.show(s.one(3, 4, 3), Direction.DOWN); s.wait(8); Wires.join(s, s.at(3, 3, 3), Direction.UP, true, 0); s.wait(8);
        s.say(s.mid(3, 4, 3), "A Wireless Access Point sits on the end of a cable and takes one channel");
        s.click(s.mid(3, 4, 3), "ae2:wireless_crafting_terminal", 70);
        s.say(s.mid(3, 4, 3), "Open it and put your Wireless Terminal in the slot for a moment. That tells it which network is yours");
        Vec3 hand = s.mid(1, 2, 1); var t = s.prop(hand, "ae2:wireless_crafting_terminal", .9f);
        s.every(16, () -> s.beam(ParticleTypes.END_ROD, s.mid(3, 4, 3), hand, 1.5f, 6));
        s.say(hand, "Press O and your whole network opens, as long as you are close enough. A Charger fills the battery", PonderPalette.GREEN);
        s.click(s.mid(3, 4, 3), "ae2:wireless_booster", 70);
        s.say(s.mid(3, 4, 3), "It reaches 16 blocks. Wireless Boosters go in the same screen, and each one adds more than the last. Several Access Points work too");
        s.say(hand, "To use it from anywhere, build a Quantum Bridge and put a Quantum Bridge Card in the terminal", PonderPalette.BLUE);
        s.remove(t); s.done();
    }

    static void tunnel(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_p2p", "Thirty-two channels down one thin cable", 0, 9);
        s.b.scaleSceneView(.95f);
        Vec3 in = s.mid(2, 1, 3).add(-.3, 0, 0), out = s.mid(6, 1, 3).add(.3, 0, 0);
        s.show(s.box(0, 0, 0, 8, 0, 6), Direction.UP); s.wait(8); s.show(s.box(1, 1, 3, 1, 1, 5), Direction.DOWN); s.show(s.box(7, 1, 1, 7, 3, 5), Direction.DOWN); s.wait(14);
        s.say(s.mid(7, 1, 3), "These machines need 32 channels, and the Controller is a long way off. Dense Cable would do it, but there is a neater way");
        s.show(s.box(2, 1, 3, 6, 1, 3), Direction.DOWN); s.wait(14);
        s.say(in, "A P2P Tunnel is a pair of ends. Whatever goes in at one end comes out at the other");
        s.click(in, "ae2:memory_card", 60); s.say(in, "Hold a Memory Card. Sneak and right-click the end that things go into");
        s.click(out, "ae2:memory_card", 60); s.b.effects().createRedstoneParticles(s.at(6, 1, 3), 0xFFA030, 14); s.say(out, "Then right-click the other end. Four coloured squares on the back show which two belong together");
        s.every(14, () -> s.beam(ParticleTypes.ELECTRIC_SPARK, in, out, 1, 8));
        s.say(s.mid(4, 1, 3), "Each end uses up one channel of the orange cable, and between them they move 32. Three more pairs would still fit on it", PonderPalette.GREEN);
        s.show(s.one(2, 1, 4), Direction.NORTH); s.wait(12);
        s.say(s.mid(2, 1, 4).add(-.3, 0, 0), "The orange cable has to be a network of its own, so give it another colour. A Quartz Fiber shares the power without joining the two");
        for (String i : new String[] {"minecraft:hopper", "minecraft:bucket", "minecraft:redstone"}) { s.click(in, i, 24); s.wait(28); }
        s.say(in, "Click a tunnel with a hopper and it moves items instead. A bucket makes it carry fluids, redstone makes it carry a signal", PonderPalette.BLUE);
        s.done();
    }

    static void quantum(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ae_quantum", "One network on two worlds", 0, 12);
        s.b.scaleSceneView(.8f);
        s.show(s.box(0, 0, 1, 4, 0, 6), Direction.UP); s.wait(6);
        ring(s, 2); s.wait(12);
        s.say(s.mid(2, 2, 3), "Eight Quantum Rings around a Quantum Link Chamber. It can also lie flat");
        s.show(s.box(7, 0, 1, 11, 0, 6), Direction.UP); s.wait(6); ring(s, 9); s.wait(12);
        s.say(s.mid(9, 2, 3), "Build another one wherever you want your network to be. The Moon is fine");
        Vec3 bang = s.mid(5, 3, 2); var one = s.prop(bang, "ae2:singularity", .8f); var two = s.prop(bang.add(.7, -.4, 0), "minecraft:ender_pearl", .6f);
        s.say(bang, "They need a matched pair of singularities. Drop one Singularity and one Ender Pearl on the ground and blow them up. TNT works, and so does a creeper");
        s.remove(one); s.remove(two); s.dust(ParticleTypes.EXPLOSION, bang, .4, Vec3.ZERO, 1, 6); s.wait(8);
        var l = s.prop(bang.add(-.6, 0, 0), "ae2:quantum_entangled_singularity", .7f); var r = s.prop(bang.add(.6, 0, 0), "ae2:quantum_entangled_singularity", .7f); s.wait(24);
        s.fly(l, bang.add(-.6, 0, 0), s.mid(2, 2, 3), 24, 1); s.fly(r, bang.add(.6, 0, 0), s.mid(9, 2, 3), 24, 1); s.wait(24); s.remove(l); s.remove(r);
        s.say(s.mid(2, 2, 3), "One goes in each Link Chamber. They are always a pair, so do not mix them up with another two");
        s.show(s.box(0, 1, 3, 0, 2, 4), Direction.EAST); s.show(s.one(11, 2, 3), Direction.WEST); s.wait(12);
        for (int c : new int[] {2, 9}) for (int a = -1; a < 2; a++) for (int h = -1; h < 2; h++) { boolean corner = a != 0 && h != 0; Wires.bridge(s, s.at(c + a, 2 + h, 3), 64 | (corner ? 16 : 0) | (a == 0 && h == 0 ? 32 : 0)); }
        redraw(s); s.every(16, () -> { s.dust(ParticleTypes.PORTAL, s.mid(2, 2, 3), .6, Vec3.ZERO, 2, 16); s.dust(ParticleTypes.PORTAL, s.mid(9, 2, 3), .6, Vec3.ZERO, 2, 16); }); s.wait(10);
        s.say(s.side(1, 2, 3, Direction.NORTH), "Cables join on at the middle of each edge, not at the corners. Up to 32 channels go across");
        s.say(s.mid(11, 2, 3), "Now it is one network. You can open your storage at home from up here", PonderPalette.GREEN);
        s.say(s.mid(9, 2, 3), "Both ends have to stay loaded, so put a chunk loader next to each. If one end goes to sleep, the machines there stop until you come back", PonderPalette.RED);
        s.done();
    }
    private static void ring(Stage s, int c) {
        for (int h = 1; h < 4; h++) for (int a = -1; a < 2; a++) { s.set(s.at(c + a, h, 3), (a == 0 && h == 2 ? "ae2:quantum_link" : "ae2:quantum_ring") + "[formed=false]", false); s.show(s.one(c + a, h, 3), Direction.DOWN); s.wait(3); }
        s.wait(8); for (int h = 1; h < 4; h++) for (int a = -1; a < 2; a++) s.tweak(s.at(c + a, h, 3), "formed", "true");
        for (int h = 1; h < 4; h++) for (int a = -1; a < 2; a++) Wires.bridge(s, s.at(c + a, h, 3), a != 0 && h != 2 ? 16 : 0);
        redraw(s);
    }
    /** a block that is set to what it already is still gets drawn again */
    private static void redraw(Stage s) { s.b.world().modifyBlocks(s.box(1, 1, 3, 10, 3, 3), x -> x, false); }
}
