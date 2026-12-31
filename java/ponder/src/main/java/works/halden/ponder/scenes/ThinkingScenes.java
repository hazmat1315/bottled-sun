package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Living computers and the Number Cruncher. Facts: 63_bio.js, and startup_scripts/items7.js for what the numbers in "look" mean */
public final class ThinkingScenes {
    private ThinkingScenes() { }
    private static final int MOULD = 1, OOZE = 2, SLIME = 3, SPORE = 4, FROST = 5, CLERK = 6, EMBER = 7;

    public static void shelve(Shelf s) {
        s.add("culture_tank/first", ThinkingScenes::first, "bottledsun:culture_tank");
        s.add("culture_tank/company", ThinkingScenes::company, "bottledsun:culture_tank");
        s.add("culture_nursery/breed", ThinkingScenes::breed, "bottledsun:culture_nursery", "bottledsun:culture_tank");
        s.add("seed_bank/copies", ThinkingScenes::bank, "bottledsun:seed_bank");
        s.add("number_cruncher/chips", ThinkingScenes::cruncher, "bottledsun:number_cruncher");
    }
    /** who lives in a tank. 0 is nobody */
    private static void home(Stage s, BlockPos p, int kind, boolean awake) { s.tweak(p, "look", String.valueOf(kind == 0 || awake ? kind : kind + 9)); s.dust(ParticleTypes.SPLASH, Vec3.atCenterOf(p).add(0, .5, 0), .25, new Vec3(0, .05, 0), 3, 5); }
    private static void nursery(Stage s, BlockPos p, int look) { s.tweak(p, "look", String.valueOf(look)); }
    private static void hearts(Stage s, Vec3 at) { s.dust(ParticleTypes.HEART, at, .3, Vec3.ZERO, .5f, 10); }

    static void first(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "culture_tank", "Starting a brain", 0, 7);
        s.plate(); s.show(s.one(1, 1, 1), Direction.DOWN); s.wait(14);
        s.click(s.top(1, 1, 1), "bottledsun:culture_jar", 70);
        s.say(s.top(1, 1, 1), "Right-click a composter with a Specimen Jar and you have a Canteen Mould. It is not a genius, but it is willing");
        s.hide(s.one(1, 1, 1), Direction.UP); s.wait(8);
        s.show(s.box(3, 1, 3, 3, 2, 3), Direction.DOWN); s.wait(8); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.click(s.top(3, 3, 3), "bottledsun:culture#1", 60); s.wait(14); home(s, s.at(3, 3, 3), MOULD, false);
        s.say(s.side(3, 3, 3, Direction.WEST), "Put a Culture Tank on a barrel and pour the jar in. It stays asleep until there is something to eat");
        s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 6).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH); s.wait(12);
        s.feed(s.at(0, 1, 3), s.at(2, 1, 3), Direction.WEST, 40, "minecraft:sugar", "minecraft:bone_meal"); s.wait(44);
        home(s, s.at(3, 3, 3), MOULD, true); hearts(s, s.top(3, 3, 3));
        s.say(s.top(2, 1, 3), "Sugar, bone meal or bio fuel in the barrel wakes it up. Culture Supper lasts six times as long");
        s.show(s.box(4, 1, 3, 4, 3, 3), Direction.DOWN); s.wait(14); s.click(s.top(4, 3, 3), "bottledsun:culture#2", 40); s.wait(12); home(s, s.at(4, 3, 3), OOZE, false); s.wait(24); home(s, s.at(4, 3, 3), OOZE, true); hearts(s, s.top(4, 3, 3)); s.wait(10);
        s.frame(s.box(3, 3, 3, 4, 3, 3), "Tanks that touch make one brain. They share the food and think together, so one barrel is enough", PonderPalette.GREEN);
        s.every(50, () -> s.dust(ParticleTypes.ENCHANT, s.top(3, 3, 3).add(.5, .6, 0), .5, new Vec3(0, .3, 0), 1, 14));
        s.b.rotateCameraY(25); s.wait(12);
        s.show(s.box(3, 1, 0, 3, 2, 2), Direction.SOUTH); s.show(s.box(4, 1, 2, 6, 1, 2).add(s.box(7, 0, 2, 7, 1, 3)), Direction.WEST); s.wait(12);
        s.drain(s.at(3, 1, 2), s.at(3, 1, 1), Direction.SOUTH, 60, "bottledsun:solution", "bottledsun:spent_jelly");
        s.say(s.side(3, 2, 2, Direction.NORTH), "Worked Solutions land in the same barrel, and the first takes about ten minutes. A filtered brass funnel can fetch them", PonderPalette.OUTPUT);
        s.say(s.side(3, 2, 2, Direction.NORTH), "Take the Spent Jelly out as well. Once there is a stack of it in the barrel, they think at half speed", PonderPalette.RED);
        s.click(s.side(3, 3, 3, Direction.WEST), 60);
        s.say(s.side(3, 3, 3, Direction.WEST), "Right-click a tank with an empty hand to see how it is getting on. If the food runs out they fall asleep again, and nobody dies");
        s.done();
    }

    static void company(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "culture_company", "Choosing the neighbours", 0, 7);
        s.plate(); s.show(s.box(1, 1, 2, 3, 1, 3), Direction.UP); s.wait(6); s.show(s.one(2, 2, 2), Direction.DOWN); s.wait(14);
        s.say(s.top(2, 2, 2), "This Glass Spore thinks well enough alone. What stands next to it makes a great deal of difference");
        s.show(s.one(3, 2, 2), Direction.WEST); s.wait(14);
        s.say(s.top(3, 2, 2), "A different kind next door makes it a fifth faster. Here that is a Rust Slime");
        s.show(s.one(1, 2, 2), Direction.EAST); s.wait(12); hearts(s, s.top(2, 2, 2).add(-.5, .2, 0));
        s.say(s.top(1, 2, 2), "A friend next door is worth twice as much. The jar says who that is, and for a Glass Spore it is the Lamp Ooze", PonderPalette.GREEN);
        s.show(s.one(2, 2, 3), Direction.NORTH); s.wait(12); s.dust(ParticleTypes.SMOKE, s.top(2, 2, 3), .25, new Vec3(0, .02, 0), 1, 30);
        s.say(s.top(2, 2, 3), "An exact copy only gets in the way and slows it down, so do not fill a brain with your favourite", PonderPalette.RED);
        home(s, s.at(2, 2, 3), MOULD, true); s.wait(16);
        s.show(s.box(0, 1, 2, 0, 1, 3), Direction.EAST); s.wait(5); s.show(s.box(5, 1, 2, 5, 1, 3), Direction.WEST); s.wait(12);
        s.every(24, () -> { s.dust(ParticleTypes.SNOWFLAKE, s.top(0, 1, 2).add(0, .2, .5), .4, new Vec3(0, .01, 0), .3f, 24); s.dust(ParticleTypes.FLAME, s.top(5, 1, 2).add(0, .2, .5), .4, new Vec3(0, .01, 0), .2f, 24); });
        s.say(s.top(0, 1, 2), "Each kind likes its own weather. Ice within two blocks makes a cold spot, and magma, lava or a campfire makes a warm one", PonderPalette.BLUE);
        s.say(s.top(1, 2, 2), "Light counts too. The Ooze wants it cold and dark, the Spore mild and bright. A hardy culture puts up with most things");
        s.show(s.one(1, 2, 3), Direction.DOWN); s.wait(5); s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(14);
        s.frame(s.box(1, 2, 2, 3, 2, 3), "Up to twelve tanks can think together, and every extra kind helps all of them. Leave a gap and you have a second brain", PonderPalette.GREEN);
        s.click(s.top(2, 2, 2), 70);
        s.say(s.top(2, 2, 2), "Right-click a tank and choose [change] to give the brain a job at home. It can run the Works Intake, fly the drones or watch the sky");
        s.say(s.top(2, 2, 2), "It prints no solutions while it does that, and only one brain can have a job", PonderPalette.SLOW);
        s.done();
    }

    static void breed(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "culture_nursery", "Breeding a better one", 0, 7);
        BlockPos n = s.at(3, 3, 3);
        s.plate(); s.show(s.box(2, 1, 3, 4, 2, 3), Direction.UP); s.wait(6); s.show(s.one(2, 3, 3), Direction.DOWN); s.show(s.one(4, 3, 3), Direction.DOWN); s.wait(8); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.frame(s.box(2, 3, 3, 4, 3, 3), "A Culture Nursery has to touch two Culture Tanks that are both awake", PonderPalette.GREEN);
        nursery(s, n, 1); Stage.Loop busy = s.every(16, () -> s.dust(ParticleTypes.BUBBLE_POP, s.top(3, 3, 3), .2, new Vec3(0, .03, 0), .4f, 16));
        s.say(s.side(3, 2, 3, Direction.NORTH), "It takes 4 food from the barrels of that brain. A minute or two later there is a young one");
        busy.stop(); nursery(s, n, MOULD + 1); hearts(s, s.top(3, 3, 3));
        s.say(s.side(3, 3, 3, Direction.NORTH), "Each trait comes from one parent or the other, and now and then one of them moves up or down by one");
        s.click(s.top(3, 3, 3), "bottledsun:culture_jar", 50); s.wait(16); nursery(s, n, 0); var jar = s.prop(s.top(3, 3, 3).add(0, .7, 0), "bottledsun:culture#1", .8f); s.wait(6);
        s.say(s.top(3, 3, 3).add(0, .7, 0), "Collect it with a Specimen Jar. If it is better than a parent, pour it into that parent's tank and go again", PonderPalette.GREEN);
        s.remove(jar); nursery(s, n, 1);
        s.show(s.box(3, 1, 0, 3, 2, 2), Direction.SOUTH); s.show(s.box(4, 1, 0, 6, 1, 0).add(s.box(7, 0, 0, 7, 1, 1)), Direction.WEST); s.wait(12);
        s.feed(s.at(3, 1, 0), s.at(3, 1, 2), Direction.NORTH, 34, "bottledsun:culture_jar", "minecraft:sugar"); s.wait(36);
        s.say(s.top(3, 1, 1), "Send empty jars to a barrel right under the Nursery and they fill themselves");
        nursery(s, n, CLERK + 1); hearts(s, s.top(3, 3, 3)); s.yes(n);
        s.say(s.top(3, 3, 3), "Some pairs have young of a kind that does not grow in the wild. Mould and Ooze sometimes make a Clerk", PonderPalette.BLUE);
        s.click(s.top(3, 3, 3), 60).whileSneaking();
        s.say(s.top(3, 3, 3), "Sneak and right-click to keep record breakers only. The rest are let go in the canal, where they do very well");
        s.done();
    }

    static void bank(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "seed_bank", "Insurance against butterfingers", 0, 7);
        s.plate(); s.show(s.one(3, 1, 3), Direction.UP); s.wait(5); s.show(s.one(3, 2, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 2, 3, Direction.WEST), "The Seed Bank remembers the best culture of every kind you have ever had. You do not have to ask it to");
        s.click(s.top(3, 2, 3), "bottledsun:culture#6", 60); s.wait(14); s.yes(s.at(3, 2, 3));
        s.say(s.top(3, 2, 3), "Right-click with a culture to store a copy as well. There are twelve shelves for these, and you keep the jar");
        s.click(s.top(3, 2, 3), 50); s.wait(12);
        var jar = s.prop(s.mid(1, 3, 5), "bottledsun:culture_jar", .8f); s.wait(5); var copy = s.prop(s.mid(1, 3, 5).add(.8, 0, -.8), "bottledsun:culture#6", .8f); s.wait(6);
        s.say(s.mid(1, 3, 5), "Right-click with an empty hand for the list. A copy of anything on it costs one Specimen Jar", PonderPalette.GREEN);
        s.remove(jar); s.remove(copy);
        s.show(s.box(5, 1, 1, 5, 2, 1), Direction.DOWN); s.wait(14);
        s.say(s.top(5, 2, 1), "Every Bank shows the same list, so put a second one wherever you do the breeding");
        s.say(s.top(3, 2, 3), "Type /cultures for the field guide. It has all nine kinds in it, including the ones you have not met");
        s.done();
    }

    static void cruncher(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "number_cruncher", "Answers without the conversation", 0, 7);
        s.plate(); s.show(s.box(3, 1, 3, 3, 2, 3), Direction.DOWN); s.wait(8); s.show(s.one(3, 3, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 3, 3, Direction.WEST), "The Number Cruncher sits on a barrel and turns chips into Worked Solutions");
        s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 6).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH); s.wait(12);
        s.feed(s.at(0, 1, 3), s.at(2, 1, 3), Direction.WEST, 22, "bottledsun:chip_c", "bottledsun:chip_c", "bottledsun:chip_b", "bottledsun:chip_a"); s.wait(26);
        s.every(30, () -> s.dust(ParticleTypes.ELECTRIC_SPARK, s.top(3, 3, 3), .35, Vec3.ZERO, 1, 6));
        s.say(s.top(2, 1, 3), "Grade C is worth 1 point, B is 2, A is 4 and S is 10. A solution takes 24 points on Medium");
        s.say(s.side(3, 2, 3, Direction.WEST), "It eats the worst ones first, so this is a good home for your grade C", PonderPalette.GREEN);
        s.b.rotateCameraY(25); s.wait(12);
        s.show(s.box(3, 1, 0, 3, 2, 2), Direction.SOUTH); s.show(s.box(4, 1, 2, 6, 1, 2).add(s.box(7, 0, 2, 7, 1, 3)), Direction.WEST); s.wait(12);
        s.drain(s.at(3, 1, 2), s.at(3, 1, 1), Direction.SOUTH, 80, "bottledsun:solution");
        s.say(s.side(3, 2, 2, Direction.NORTH), "Every two minutes it prints a solution into the same barrel. Set a brass funnel to those and leave it running", PonderPalette.OUTPUT);
        var book = s.prop(s.mid(1, 5, 1), "bottledsun:answer_book", 1); s.wait(6);
        s.say(s.mid(1, 5, 1), "On Medium, press 8 of them with a sheet of paper in a Basin for a Book of Answers. The late machines ask for those");
        s.remove(book);
        s.say(s.top(3, 3, 3), "One of these is slow. Nothing stops you building six", PonderPalette.SLOW);
        s.done();
    }
}
