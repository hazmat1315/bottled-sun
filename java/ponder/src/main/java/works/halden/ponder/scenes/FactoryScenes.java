package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Surplus Bin, Dispatch Hatch and Drone Pad. Facts: bfBin, bfHatch and bfPad in 55_factory.js */
public final class FactoryScenes {
    private FactoryScenes() { }
    public static void shelve(Shelf s) {
        s.add("surplus_bin/intro", FactoryScenes::surplus, "bottledsun:surplus_bin");
        s.add("dispatch_hatch/orders", FactoryScenes::hatch, "bottledsun:dispatch_hatch");
        s.add("drone_pad/flights", FactoryScenes::drones, "bottledsun:drone_pad");
    }

    static void surplus(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "surplus_bin", "Turning spare goods into tokens", 0, 7);
        s.plate();
        s.show(s.box(3, 1, 3, 3, 2, 3), Direction.DOWN); s.wait(8);
        s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 3, 3, Direction.WEST), "The Surplus Bin sits on one barrel and buys whatever your factory made too much of");
        s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 6).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH); s.wait(12);
        s.feed(s.at(0, 1, 3), s.at(2, 1, 3), Direction.WEST, 22, "create:iron_sheet", "create:electron_tube", "minecraft:copper_ingot", "create:brass_ingot");
        s.wait(26);
        s.every(66, () -> s.dust(ParticleTypes.HAPPY_VILLAGER, s.top(3, 3, 3), .3, Vec3.ZERO, 1, 8));
        s.say(s.top(2, 1, 3), "It takes ingots, sheets, processors, plastic and other factory goods. A Precision Mechanism is worth eight Iron Sheets");
        s.say(s.top(3, 3, 3), "Every 100 points make one Works Token. Click the Bin to see the count");
        s.b.rotateCameraY(25); s.wait(12);
        s.show(s.box(3, 1, 0, 3, 2, 2), Direction.SOUTH); s.show(s.box(4, 1, 2, 6, 1, 2).add(s.box(7, 0, 2, 7, 1, 3)), Direction.WEST); s.wait(12);
        s.drain(s.at(3, 1, 2), s.at(3, 1, 1), Direction.SOUTH, 60, "bottledsun:works_token");
        s.say(s.side(3, 2, 2, Direction.NORTH), "Tokens land in the same barrel. Set a brass funnel to Works Tokens and they come out on their own");
        s.say(s.top(3, 3, 3), "The first 40 tokens a day are paid in full. After that it pays half, and sighs", PonderPalette.SLOW);
        s.say(s.side(3, 2, 3, Direction.WEST), "Anything it does not recognise stays in the barrel, so keep the cobblestone to yourself");
        s.done();
    }

    static void hatch(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "dispatch_hatch", "Shipping town orders", 0, 7);
        s.plate();
        s.show(s.box(3, 1, 3, 3, 2, 3).add(s.box(5, 1, 5, 5, 2, 5)), Direction.DOWN); s.wait(8);
        s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 3, 3, Direction.WEST), "The Dispatch Hatch sends goods to the towns. It sits on one barrel");
        String[] want = {"minecraft:bread", "create:iron_sheet", "create:cogwheel"};
        Vec3[] at = {s.mid(3, 5, 3).add(.9, 0, -.9), s.mid(3, 5, 3), s.mid(3, 5, 3).add(-.9, 0, .9)};
        @SuppressWarnings({"unchecked", "rawtypes"}) ElementLink<EntityElement>[] card = new ElementLink[3];
        for (int i = 0; i < 3; i++) { card[i] = s.prop(at[i], want[i], .55f); s.wait(5); }
        s.click(s.top(3, 3, 3), 60);
        s.say(s.mid(3, 5, 3), "There are always three orders open. Right-click the Hatch to read them. They never expire");
        s.show(s.box(3, 1, 0, 3, 2, 2), Direction.SOUTH); s.show(s.box(4, 1, 0, 6, 1, 0).add(s.box(7, 0, 0, 7, 1, 1)), Direction.WEST); s.wait(12);
        Stage.Loop f = s.feed(s.at(3, 1, 0), s.at(3, 1, 2), Direction.NORTH, 24, "create:iron_sheet");
        s.wait(26);
        s.every(70, () -> s.dust(ParticleTypes.CLOUD, s.top(3, 3, 3), .2, new Vec3(0, .06, 0), 1, 8));
        s.say(s.top(3, 1, 1), "Anything in the barrel that somebody ordered is shipped. A bit at a time is fine");
        f.stop();
        s.fly(card[1], at[1], at[1].add(0, 5, 0), 26, 2); s.dust(ParticleTypes.CLOUD, at[1], .2, new Vec3(0, .1, 0), 2, 20); s.wait(26); s.remove(card[1]); s.clear(s.at(3, 1, 2));
        s.yes(s.at(3, 3, 3));
        var pay = s.prop(s.top(3, 3, 3).add(0, .5, 0), "bottledsun:works_token", .8f);
        s.say(s.top(3, 3, 3).add(0, .5, 0), "A finished order pays Works Tokens into the barrel. Then a new one turns up, because towns");
        s.remove(pay);
        var fresh = s.prop(at[1], "create:shaft", .55f); s.wait(4);
        s.say(at[2], "Do not like one? Swap it from the same list. Three swaps a day, and only if you have not shipped any of it yet");
        s.remove(fresh);
        s.done();
    }

    static void drones(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "drone_pad", "Sending drones to do the mining", 0, 7);
        s.plate();
        s.show(s.box(2, 1, 2, 4, 1, 4).substract(s.one(2, 1, 3)), Direction.UP); s.wait(4);
        s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(6);
        s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 3, 3, Direction.WEST), "A Drone Pad works once factory order 7 is filled, and only for places you have been to yourself");
        s.click(s.top(3, 3, 3), 60);
        s.say(s.top(3, 3, 3), "Right-click to choose where it goes: the Moon, the Asteroids, Mars, Venus or Mercury");
        s.show(s.one(3, 2, 2), Direction.SOUTH); s.wait(8);
        var d = s.drop(s.mid(3, 5, 2), Vec3.ZERO, "bottledsun:prospector_drone"); s.wait(16); s.remove(d);
        for (int i = 0; i < 2; i++) { var r = s.drop(s.mid(3, 5, 2), Vec3.ZERO, "minecraft:firework_rocket"); s.wait(14); s.remove(r); }
        s.say(s.side(3, 2, 2, Direction.NORTH), "Each trip needs one Prospector Drone and 4 Firework Rockets in the barrel");
        Vec3 home = s.top(3, 3, 3).add(0, .35, 0), sky = home.add(0, 13, 0);
        var drone = s.prop(home, "bottledsun:prospector_drone", .9f); s.wait(10);
        s.dust(ParticleTypes.CAMPFIRE_COSY_SMOKE, s.top(3, 3, 3), .3, new Vec3(0, .02, 0), 1.5f, 24);
        s.fly(drone, home, sky, 50, 2.6);
        s.dust(ParticleTypes.FIREWORK, home, .15, new Vec3(0, -.1, 0), 3, 30); s.wait(54); s.remove(drone);
        s.say(s.top(3, 3, 3), "Six minutes there and back. It does not need you to watch. It prefers it, honestly");
        var back = s.prop(sky, "bottledsun:prospector_drone", .9f); s.fly(back, sky, home, 46, .5); s.wait(40);
        s.dust(ParticleTypes.CLOUD, home, .3, new Vec3(0, .02, 0), 2, 12); s.wait(10); s.remove(back); s.yes(s.at(3, 3, 3));
        s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(1, 1, 4, 1, 1, 6).add(s.box(1, 0, 7, 2, 1, 7)), Direction.NORTH); s.wait(10);
        s.drain(s.at(2, 1, 3), s.at(1, 1, 3), Direction.EAST, 34, "northstar:raw_titanium_ore", "bottledsun:helium3", "northstar:raw_glowstone_ore");
        s.say(s.side(3, 2, 3, Direction.WEST), "The cargo and the drone both land in the same barrel. Filter out the ore and it can leave again at once");
        s.click(s.top(3, 3, 3), "bottledsun:flare_flask_full", 70);
        s.say(s.top(3, 3, 3), "In a hurry? Use a Bottled Flare on the Pad and the drone comes straight home. You keep the flask", PonderPalette.BLUE);
        s.done();
    }
}
