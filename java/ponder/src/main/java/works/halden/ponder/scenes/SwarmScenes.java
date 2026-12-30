package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** The railgun and the Ray Receiver of Dyson Cube Project. Facts: section B of book/ch_g_dyson.txt */
public final class SwarmScenes {
    private SwarmScenes() { }
    public static void shelve(Shelf s) {
        s.add("railgun/swarm", SwarmScenes::gun, "dysoncubeproject:em_railejector_controller", "dysoncubeproject:solar_sail_package", "dysoncubeproject:beam_package");
        s.add("ray_receiver/power", SwarmScenes::ray, "dysoncubeproject:ray_receiver_controller");
    }

    static void gun(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "railgun", "Launching a swarm", 0, 7);
        s.b.scaleSceneView(.85f); s.b.setSceneOffsetY(-1);
        s.plate(); s.show(s.box(1, 1, 1, 5, 2, 5), Direction.UP); s.wait(6); s.show(s.box(2, 3, 2, 4, 3, 4), Direction.DOWN); s.wait(10);
        s.frame(s.box(2, 4, 2, 4, 6, 4), "The railgun needs a clear space 3 by 3 and 3 high, with nothing at all above it. Even a tuft of grass counts as something", PonderPalette.GREEN);
        s.show(s.one(3, 4, 3), Direction.DOWN); s.wait(20);
        s.say(s.side(3, 4, 2, Direction.NORTH), "Place the one Controller in the middle of the bottom. The rest of the gun appears around it");
        for (int i = 1; i <= 10; i++) { aim(s, 90 - 5 * i); s.wait(3); }
        s.b.overlay().showOutline(PonderPalette.INPUT, "in", s.one(3, 3, 3), 150);
        s.say(s.side(3, 3, 3, Direction.NORTH), "Packages and power go in from underneath, below the Controller. Leave room for that before you pour the concrete", PonderPalette.INPUT);
        for (int i = 0; i < 3; i++) lift(s, "dysoncubeproject:beam_package");
        s.say(s.top(3, 1, 3), "An AE2 Export Bus or a Mekanism Logistical Transporter can push upwards. A hopper cannot");
        var beam = s.prop(s.mid(1, 4, 0), "dysoncubeproject:beam_package", 1); s.wait(4); var sail = s.prop(s.mid(0, 4, 2), "dysoncubeproject:solar_sail_package", 1); s.wait(6);
        s.say(s.mid(1, 4, 0), "Launch Beams first. Each Beam holds up 6 Sails, and Sails with nothing to hold on to are not launched at all", PonderPalette.RED);
        s.say(s.mid(0, 4, 2), "Then Sails, and keep the Beams a little ahead. One gun holds one kind, so two guns save an argument");
        s.remove(beam); s.remove(sail);
        for (int i = 1; i <= 4; i++) shot(s, i);
        s.say(s.top(3, 6, 3), "It fires every seven and a half seconds. With enough power each shot carries one package more than the last, up to five");
        s.say(s.top(3, 6, 3), "It works by day, in dry weather. Around noon the sun is straight overhead and it stops for a minute and a half. It is not broken", PonderPalette.BLUE);
        shot(s, 5);
        s.say(s.top(3, 6, 3), "Type /swarm for the numbers, or just look up");
        s.done();
    }
    /** 90 is level, 0 is straight up. The gun points east */
    private static void aim(Stage s, float pitch) { s.b.world().modifyBlockEntityNBT(s.one(3, 4, 3), BlockEntity.class, t -> { t.putFloat("currentPitch", pitch); t.putFloat("targetPitch", pitch); }); }
    /** in from the west side, under the deck, then up. The camera cannot see the middle */
    private static void lift(Stage s, String item) { Vec3 a = new Vec3(-.5, 2.45, 3.5), m = new Vec3(3.5, 2.45, 3.5), z = s.mid(3, 4, 3); var p = s.prop(a, item, .8f); s.fly(p, a, m, 16, 1); s.wait(16); s.fly(p, m, z, 8, 1); s.wait(8); s.remove(p); }
    private static void shot(Stage s, int n) {
        lift(s, "dysoncubeproject:solar_sail_package");
        Vec3 way = new Vec3(Math.sin(Math.toRadians(40)), Math.cos(Math.toRadians(40)), 0), from = s.mid(3, 6, 3).add(0, .2, 0).add(way), to = from.add(way.scale(16));
        s.dust(ParticleTypes.ELECTRIC_SPARK, from, .4, Vec3.ZERO, 4, 10); s.wait(10);
        for (int i = 0; i < n; i++) { Vec3 back = way.scale(-.7 * i); var p = s.prop(from.add(back), "dysoncubeproject:solar_sail_package", .5f); s.fly(p, from.add(back), to.add(back), 22, 1.5); s.after(23, () -> s.remove(p)); }
        s.beam(ParticleTypes.END_ROD, from, to, 8, 8); s.wait(28);
    }

    static void ray(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "ray_receiver", "Getting the power back down", 0, 7);
        s.b.scaleSceneView(.75f); s.b.setSceneOffsetY(-1.5f);
        s.plate(); s.show(s.box(1, 1, 1, 5, 2, 5).substract(s.box(1, 1, 3, 3, 2, 3)), Direction.UP); s.wait(6); s.show(s.box(2, 3, 2, 4, 3, 4), Direction.DOWN); s.wait(10);
        s.frame(s.box(2, 4, 2, 4, 9, 4), "A Ray Receiver wants 3 by 3, six high, and open sky", PonderPalette.GREEN);
        s.show(s.one(3, 4, 3), Direction.DOWN); s.wait(20);
        s.every(20, () -> s.beam(ParticleTypes.END_ROD, new Vec3(3.5, 18, 3.5), s.mid(3, 8, 3), 1.5f, 20));
        s.say(s.mid(3, 8, 3), "By day it collects what your swarm sends down. Noon is fine. Rain is not, and there is nothing at night");
        s.show(s.box(0, 1, 3, 3, 2, 3), Direction.EAST); s.wait(12);
        s.every(20, () -> { s.beam(ParticleTypes.ELECTRIC_SPARK, s.mid(3, 4, 3), s.mid(3, 1, 3), 1, 20); s.beam(ParticleTypes.ELECTRIC_SPARK, s.top(3, 1, 3), s.top(0, 1, 3), 1, 20); });
        s.b.overlay().showOutline(PonderPalette.OUTPUT, "out", s.one(3, 3, 3), 160);
        s.say(s.side(3, 3, 3, Direction.WEST), "Power only comes out of the bottom, into whatever is directly below. An Induction Port or a very serious cable goes there", PonderPalette.OUTPUT);
        s.say(s.mid(3, 8, 3), "Each hundredth of the full swarm is worth 480,000 FE a tick. One Receiver can take the whole lot");
        s.say(s.mid(3, 6, 3), "More Receivers share the light. They do not make more of it", PonderPalette.SLOW);
        s.done();
    }
}
