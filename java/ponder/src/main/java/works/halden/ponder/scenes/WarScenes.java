package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;
import works.halden.ponder.Things;

/** Raider camps and the missiles they deserve. Facts: 57_camps.js, 27_missiles.js and the Ballistix config */
public final class WarScenes {
    private WarScenes() { }
    private static final String[] PAD = {
        "ballistix:launcherplatformtier1", "ballistix:launcherplatformtier2", "ballistix:launcherplatformtier3",
        "ballistix:launchercontrolpaneltier1", "ballistix:launchercontrolpaneltier2", "ballistix:launchercontrolpaneltier3",
        "ballistix:launchersupportframetier1", "ballistix:launchersupportframetier2", "ballistix:launchersupportframetier3"};
    public static void shelve(Shelf s) {
        s.add("camp_heart/shielded", WarScenes::byHand, "bottledsun:camp_heart", "bottledsun:camp_shield");
        s.add("camp_heart/shielded", WarScenes::byPost, "bottledsun:camp_heart", "bottledsun:camp_shield");
        s.add("launch_pad/setup", WarScenes::pad, PAD);
    }
    private static final int[][] POSTS = {{3, 3}, {13, 3}, {13, 13}, {3, 13}};

    private static void camp(Stage s) {
        s.b.scaleSceneView(.55f); s.b.setSceneOffsetY(-.5f);
        s.plate(); s.show(s.box(0, 1, 0, 16, 1, 16), Direction.UP); s.wait(4);
        s.show(s.box(10, 2, 6, 14, 4, 10).add(s.box(5, 2, 10, 9, 2, 10)).add(s.one(8, 2, 5)), Direction.DOWN); s.wait(6);
        for (int[] p : POSTS) { s.show(s.box(p[0], 2, p[1], p[0], 6, p[1]), Direction.DOWN); s.wait(3); }
        s.show(s.one(8, 2, 8), Direction.DOWN); s.wait(8);
        s.every(40, () -> s.dust(ParticleTypes.CAMPFIRE_COSY_SMOKE, s.top(6, 2, 10), .1, new Vec3(0, .06, 0), .2f, 40));
    }
    private static Stage.Loop hum(Stage s) { return s.every(24, () -> { for (int[] p : POSTS) s.beam(ParticleTypes.ELECTRIC_SPARK, s.mid(p[0], 5, p[1]), s.mid(8, 4, 8), .6f, 24); }); }

    static void byHand(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "camp_by_hand", "Closing a raider camp in person", 0, 17);
        camp(s);
        var one = s.bird(s.top(6, 1, 8), ParrotPose.DancePose::new); var two = s.bird(s.top(9, 1, 6), ParrotPose.FaceCursorPose::new); s.wait(8);
        s.say(s.top(8, 2, 8), "This is where the night shift lives. While a camp stands, attacks keep coming. /camps tells you where it is", PonderPalette.RED);
        s.say(s.side(8, 2, 8, Direction.WEST), "Every camp has a Camp Heart. Break that and the camp is finished. A pickaxe will do");
        Stage.Loop hum = hum(s);
        s.b.overlay().showOutline(PonderPalette.BLUE, "a", s.one(3, 5, 3), 130); s.b.overlay().showOutline(PonderPalette.BLUE, "b", s.one(13, 5, 3), 130); s.b.overlay().showOutline(PonderPalette.BLUE, "c", s.one(3, 5, 13), 130); s.b.overlay().showOutline(PonderPalette.BLUE, "d", s.one(13, 5, 13), 130);
        s.say(s.mid(3, 5, 3), "Some camps have Shield Emitters. The Heart will not budge while even one of them is left", PonderPalette.BLUE);
        s.b.rotateCameraY(45);
        for (int[] p : POSTS) {
            BlockPos q = s.at(p[0], 5, p[1]);
            s.b.overlay().showControls(s.top(p[0], 5, p[1]), net.createmod.catnip.math.Pointing.DOWN, 14).leftClick().withItem(Things.item("minecraft:diamond_pickaxe"));
            for (int i = 0; i < 6; i++) { s.b.world().incrementBlockBreakingProgress(q); s.wait(2); }
            s.b.world().destroyBlock(q); s.set(q.above(), "minecraft:air", true); s.wait(10);
        }
        hum.stop();
        s.b.rotateCameraY(-45); s.wait(14);
        s.b.overlay().showControls(s.top(8, 2, 8), net.createmod.catnip.math.Pointing.DOWN, 30).leftClick().withItem(Things.item("minecraft:diamond_pickaxe"));
        for (int i = 0; i < 9; i++) { s.b.world().incrementBlockBreakingProgress(s.at(8, 2, 8)); s.wait(3); }
        s.b.world().destroyBlock(s.at(8, 2, 8)); s.dust(ParticleTypes.EXPLOSION, s.mid(8, 2, 8), 1.2, Vec3.ZERO, 1, 10);
        s.b.special().hideElement(one, Direction.UP); s.b.special().hideElement(two, Direction.UP); s.wait(20);
        s.click(s.top(9, 2, 10), "bottledsun:works_token", 80);
        s.say(s.side(9, 2, 10, Direction.NORTH), "You get tokens and their flag, and the strongbox is yours. Everything goes quiet for a while, until somebody new moves in", PonderPalette.GREEN);
        s.done();
    }

    static void byPost(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "camp_by_missile", "Closing a raider camp by post", 0, 17);
        camp(s);
        Stage.Loop hum = hum(s);
        Vec3 high = new Vec3(8.5, 20, 2), hit = s.mid(8, 7, 8);
        arrive(s, high, hit, "ballistix:missiletier1");
        s.dust(ParticleTypes.EXPLOSION, hit, 1.5, Vec3.ZERO, 1, 8); s.dust(ParticleTypes.ELECTRIC_SPARK, s.mid(8, 5, 8), 5, Vec3.ZERO, 12, 14); s.wait(16);
        s.say(hit, "While the Shield Emitters stand, blasts slide off. That was a perfectly good missile", PonderPalette.RED);
        var emp = s.prop(s.mid(8, 8, 3), "ballistix:emp", 1.6f); s.wait(6);
        s.say(s.mid(8, 8, 3), "Send an EMP warhead first. It does no damage at all and switches everything off", PonderPalette.BLUE);
        s.remove(emp);
        arrive(s, high, hit, "ballistix:missiletier2");
        hum.stop();
        s.dust(ParticleTypes.ELECTRIC_SPARK, hit, 5, Vec3.ZERO, 30, 14); s.wait(6);
        for (int[] p : POSTS) { s.b.world().destroyBlock(s.at(p[0], 5, p[1])); s.set(s.at(p[0], 6, p[1]), "minecraft:air", true); s.wait(3); }
        s.say(s.top(3, 4, 3), "Antimatter does the same job and does not need the EMP. It is not a subtle letter");
        for (int i = 0; i < 2; i++) { arrive(s, high, s.mid(8, 2, 8), "ballistix:missiletier1"); s.dust(ParticleTypes.EXPLOSION, s.mid(8, 3, 8), 2.5, Vec3.ZERO, 2, 12); s.dust(ParticleTypes.LARGE_SMOKE, s.mid(8, 3, 8), 2.5, new Vec3(0, .1, 0), 6, 30); s.wait(14); }
        s.b.world().destroyBlock(s.at(8, 2, 8)); s.set(s.box(10, 2, 6, 11, 4, 10), "minecraft:air", true); s.wait(20);
        s.say(s.mid(8, 2, 8), "Now anything that goes bang will do. A few Condensive warheads close most small camps");
        s.say(s.mid(12, 3, 8), "Different camps mind different things. Hives hate fire, Bunkers need Breaching. The hit report says what to try next");
        s.say(s.side(9, 2, 10, Direction.NORTH), "Ordinary warheads leave the strongbox in one piece. Nuclear ones do not, and the fallout drifts home with a guest list", PonderPalette.SLOW);
        s.done();
    }
    private static void arrive(Stage s, Vec3 from, Vec3 to, String missile) {
        var m = s.prop(from, missile, 1.4f); s.fly(m, from, to, 22, 1.4);
        for (int i = 0; i < 10; i++) { double k = Math.pow((i * 2 + 1) / 22.0, 1.4); s.dust(ParticleTypes.CLOUD, from.lerp(to, k), .1, Vec3.ZERO, 3, 2); s.wait(2); }
        s.wait(2); s.remove(m);
    }

    static void pad(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "launch_pad", "Building a launch pad", 0, 7);
        s.plate(); s.show(s.box(1, 1, 1, 5, 1, 5), Direction.UP); s.wait(10);
        s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 2, 3, Direction.NORTH), "Start with a Launch Platform. This is where the missile stands");
        s.show(s.one(2, 2, 3), Direction.EAST); s.wait(12);
        s.say(s.side(2, 2, 3, Direction.WEST), "The Control Panel goes right next to it, with its back to the Platform. The side you use faces out");
        s.show(s.one(4, 2, 3), Direction.WEST); s.wait(12);
        s.b.rotateCameraY(-50); s.wait(12);
        s.say(s.side(4, 3, 3, Direction.NORTH), "The Support Frame goes on the other side, in the same line. Without one you can miss by 45 blocks", PonderPalette.RED);
        s.say(s.side(4, 3, 3, Direction.NORTH), "A tier 1 Frame brings that down to 30, tier 2 to 15. A tier 3 Frame does not miss");
        s.b.rotateCameraY(50); s.wait(12);
        s.b.effects().createRedstoneParticles(s.at(2, 2, 3), 0x66CCFF, 14);
        s.say(s.side(2, 2, 3, Direction.WEST), "Give the Panel power, from any side", PonderPalette.BLUE);
        s.click(s.top(3, 3, 3), "ballistix:missiletier1", 34); s.wait(20); load(s, "ballistix:missiletier1", ""); s.wait(20);
        s.click(s.top(3, 3, 3), "ballistix:condensive", 34); s.wait(20); load(s, "ballistix:missiletier1", "ballistix:condensive"); s.wait(20);
        s.say(s.top(3, 3, 3), "Load one missile and one warhead. Both go in the Platform, and neither may be a higher tier than it is");
        s.click(s.side(2, 2, 3, Direction.WEST), 60);
        s.say(s.side(2, 2, 3, Direction.WEST), "Type in the X and Z you want gone. /camps lists every camp you know of, with a button to copy the numbers");
        s.say(s.side(2, 2, 3, Direction.WEST), "A tier 1 Platform reaches 500 blocks, tier 2 reaches 3,000. Check that the numbers are not your own");
        s.say(s.side(2, 2, 3, Direction.WEST), "Press LAUNCH, or give the Panel a redstone signal if you would rather be further away", PonderPalette.GREEN);
        load(s, "", "");
        Vec3 from = s.mid(3, 3, 3), to = from.add(0, 14, 0); var m = s.prop(from, "ballistix:missiletier1", 1.2f);
        s.dust(ParticleTypes.FLAME, s.mid(3, 2, 3), .3, new Vec3(0, -.05, 0), 6, 36); s.dust(ParticleTypes.CAMPFIRE_COSY_SMOKE, s.mid(3, 2, 3), .9, new Vec3(0, .02, 0), 4, 40); s.wait(14);
        s.fly(m, from, to, 50, 2.6); s.wait(54); s.remove(m);
        s.done();
        s.wait(30);
    }
    /** Puts things in the Platform the way the mod saves them, so that its own model of the missile shows up */
    private static void load(Stage s, String missile, String warhead) {
        s.b.world().modifyBlockEntityNBT(s.one(3, 2, 3), BlockEntity.class, tag -> {
            CompoundTag rack = new CompoundTag(), all = tag.getCompound("propertydata");
            rack.put("0", item(missile)); rack.put("1", item(warhead)); rack.putInt("size", 2);
            all.put("machineinventory", rack); all.putBoolean("hasmissile", !missile.isEmpty()); all.putBoolean("hasexplosive", !warhead.isEmpty());
            tag.put("propertydata", all);
        });
    }
    private static CompoundTag item(String id) { CompoundTag t = new CompoundTag(); if (!id.isEmpty()) { t.putString("id", id); t.putInt("count", 1); } return t; }
}
