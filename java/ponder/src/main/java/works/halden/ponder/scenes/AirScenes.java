package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Ballistix turrets, and shooting down missiles. Facts: ballistix-common.toml, the Turret and Incoming quests */
public final class AirScenes {
    private AirScenes() { }
    public static void shelve(Shelf s) {
        s.add("air/turret", AirScenes::turret, "ballistix:ciwsturret", "ballistix:laserturret", "ballistix:railgunturret");
        s.add("air/defence", AirScenes::defence, "ballistix:firecontrolradar", "ballistix:samturret", "ballistix:radargun", "ballistix:ciwsturret");
    }
    private static ElementLink<EntityElement> visitor(Stage s, Vec3 at) {
        return s.b.world().createEntity(level -> { var z = EntityType.ZOMBIE.create(level); if (z == null) throw new IllegalStateException("no zombie today"); z.setPos(at); z.xo = z.xOld = at.x; z.yo = z.yOld = at.y; z.zo = z.zOld = at.z; z.setYRot(0); z.yRotO = 0; z.setYBodyRot(0); z.yBodyRotO = 0; z.setYHeadRot(0); z.yHeadRotO = 0; return z; });
    }

    static void turret(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "air_turret", "Turrets that work nights", 0, 8);
        Vec3 gun = s.mid(2, 3, 4).add(0, .6, -.4), ray = s.mid(5, 3, 4).add(0, .6, -.4);
        s.plate(); s.show(s.box(1, 1, 3, 7, 2, 5), Direction.UP); s.wait(8); s.show(s.one(2, 3, 4), Direction.DOWN); s.wait(6); s.show(s.one(5, 3, 4), Direction.DOWN); s.wait(14);
        s.say(s.side(2, 2, 4, Direction.NORTH), "Ballistix turrets aim by themselves. Power goes in from below and nowhere else");
        s.click(s.top(2, 3, 4), "ballistix:bullet", 60);
        s.say(s.side(2, 3, 4, Direction.WEST), "A CIWS fires 20mm Bullets. Put them in by hand or with a pipe, and keep plenty behind it");
        s.say(s.side(5, 3, 4, Direction.NORTH), "A Laser Turret needs no ammunition, only ten times the power. It has to stop and cool down when it gets hot");
        s.click(s.top(2, 3, 4), 60);
        s.say(s.top(2, 3, 4), "Open each one and set Target Mode to Hostile Mobs before you switch on the power. As it comes it shoots at everything alive, cows and you included", PonderPalette.RED);
        for (int i = 0; i < 2; i++) {
            Vec3 at = s.top(i == 0 ? 2 : 5, 0, 0).add(0, 0, .2), from = i == 0 ? gun : ray; var z = visitor(s, at); s.wait(16);
            s.beam(i == 0 ? ParticleTypes.CRIT : ParticleTypes.ELECTRIC_SPARK, from, at.add(0, 1.2, 0), i == 0 ? 5 : 14, 20); s.wait(20); s.remove(z); s.dust(ParticleTypes.POOF, at.add(0, 1, 0), .4, Vec3.ZERO, 5, 5); s.wait(14);
        }
        s.say(s.side(5, 3, 4, Direction.NORTH), "For anything on legs they need no radar. The CIWS starts at 25 blocks and the laser at 75, as long as they can see it", PonderPalette.GREEN);
        s.say(s.top(2, 3, 4), "Friends on your server can go on its player list, and so should you. It never shoots at anybody on there");
        s.done();
    }

    static void defence(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "air_defence", "Shooting down missiles", 0, 9);
        s.b.scaleSceneView(.8f); s.b.setSceneOffsetY(-1.2f);
        s.plate(); s.show(s.box(1, 1, 4, 7, 1, 6), Direction.UP); s.wait(5); s.show(s.one(2, 2, 5), Direction.DOWN); s.wait(4); s.show(s.one(2, 3, 5), Direction.DOWN); s.wait(14);
        s.say(s.mid(2, 3, 5), "A Fire Control Radar watches the sky for 550 blocks around. It needs power from below and nothing above it");
        s.show(s.box(6, 2, 5, 6, 2, 5), Direction.DOWN); s.wait(4); s.show(s.one(6, 3, 5), Direction.DOWN); s.wait(14);
        s.click(s.top(6, 3, 5), "ballistix:aamissile", 60);
        s.say(s.side(6, 3, 5, Direction.NORTH), "A SAM Turret launches Surface-to-Air Missiles. Put it within 32 blocks of the radar, and load it");
        s.b.overlay().showControls(s.top(2, 3, 5), net.createmod.catnip.math.Pointing.DOWN, 70).rightClick().whileSneaking().withItem(works.halden.ponder.Things.item("ballistix:radargun"));
        s.say(s.mid(2, 3, 5), "Now link them. Sneak and right-click the radar with a charged Radar Gun");
        s.click(s.top(6, 3, 5), "ballistix:radargun", 60); s.wait(10); s.beam(ParticleTypes.ELECTRIC_SPARK, s.mid(2, 3, 5), s.mid(6, 3, 5), 6, 14); s.yes(s.at(6, 3, 5));
        s.say(s.side(6, 3, 5, Direction.NORTH), "Then right-click the turret. A CIWS links the same way, and stops whatever the SAM lets through", PonderPalette.BLUE);
        s.show(s.one(7, 2, 6), Direction.DOWN); s.wait(8); s.every(30, () -> s.dust(ParticleTypes.NOTE, s.top(7, 2, 6), .2, Vec3.ZERO, .3f, 20));
        Vec3 far = new Vec3(-2, 13, -3), hit = new Vec3(3, 7.5, 2), up = s.top(6, 3, 5);
        var in = s.prop(far, "ballistix:missiletier1", 1.4f); s.fly(in, far, hit, 44, 1); s.after(18, () -> { var out = s.prop(up, "ballistix:aamissile", 1.1f); s.fly(out, up, hit, 26, 1.6); s.dust(ParticleTypes.CAMPFIRE_COSY_SMOKE, up, .2, new Vec3(0, .03, 0), 2, 14); s.after(27, () -> s.remove(out)); });
        for (int i = 1; i < 11; i++) { double k = i / 11.0; s.after(i * 4, () -> s.dust(ParticleTypes.SMOKE, far.lerp(hit, k), .1, Vec3.ZERO, 2, 4)); }
        s.wait(45); s.remove(in); s.dust(ParticleTypes.EXPLOSION, hit, .5, Vec3.ZERO, 2, 6); s.dust(ParticleTypes.LAVA, hit, .3, Vec3.ZERO, 3, 8); s.wait(14);
        s.say(hit, "When a raider Launch Site fires, you get a siren and 90 seconds. This does the rest", PonderPalette.GREEN);
        s.say(s.side(6, 3, 5, Direction.NORTH), "About seven in ten of these missiles hit. Two turrets are a good deal better than one", PonderPalette.RED);
        s.done();
    }
}
