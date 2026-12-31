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

/** The machines the player starts with in chapter 8. Facts: Mekanism's own recipes, the side set-up its items carry, 26_factory_recipes.js, 20_easy_start.js */
public final class MekBasicScenes {
    private MekBasicScenes() { }
    static final String[] TIERS = {"basic", "advanced", "elite", "ultimate"};
    static String[] tiers(String... of) { String[] a = new String[of.length * 4]; for (int i = 0; i < a.length; i++) a[i] = "mekanism:" + TIERS[i % 4] + "_" + of[i / 4]; return a; }
    public static void shelve(Shelf s) {
        s.add("metallurgic_infuser/alloys", MekBasicScenes::infuser, "mekanism:metallurgic_infuser");
        s.add("enrichment_chamber/basics", MekBasicScenes::enrich, "mekanism:enrichment_chamber");
        s.add("crusher/pair", MekBasicScenes::crusher, "mekanism:crusher", "mekanism:combiner");
        s.add("configurator/sides", MekBasicScenes::sides, "mekanism:configurator", "mekanism:enrichment_chamber", "mekanism:energized_smelter", "mekanism:crusher", "mekanism:metallurgic_infuser");
        s.add("factory/tiers", MekBasicScenes::factory, tiers("smelting_factory", "enriching_factory", "crushing_factory", "infusing_factory", "purifying_factory", "injecting_factory", "combining_factory", "compressing_factory", "sawing_factory"));
    }

    /** the machine at 3 2 3, its power, and the two belts */
    private static MekKit one(Stage s) {
        MekKit k = new MekKit(s); s.plate(); s.show(s.one(3, 1, 3), Direction.UP); k.show(s.one(3, 2, 3), Direction.DOWN); s.wait(14); return k;
    }
    private static void power(Stage s, MekKit k) { k.show(s.box(3, 1, 4, 3, 2, 5), Direction.NORTH); s.wait(16); k.fill(s.box(3, 1, 4, 3, 2, 4), "energy", 1); k.on(s.at(3, 2, 3)); }
    private static void belts(Stage s) {
        s.show(s.box(4, 1, 3, 6, 2, 3), Direction.WEST); s.show(s.box(6, 1, 4, 6, 1, 6).add(s.box(7, 0, 7, 7, 0, 7)).add(s.box(6, 1, 7, 7, 1, 7)), Direction.NORTH); s.wait(6);
        s.show(s.box(0, 1, 3, 2, 2, 3), Direction.EAST); s.show(s.box(0, 1, 4, 0, 1, 6).add(s.box(0, 0, 7, 1, 1, 7)), Direction.NORTH); s.wait(12);
    }
    private static Stage.Loop in(Stage s, String... what) { return s.feed(s.at(6, 1, 3), s.at(4, 1, 3), Direction.EAST, 26, what); }
    private static Stage.Loop out(Stage s, int every, String... what) { return s.drain(s.at(2, 1, 3), s.at(0, 1, 3), Direction.EAST, every, what); }
    private static void swap(Stage s, Stage.Loop a, Stage.Loop b) { a.stop(); b.stop(); s.clear(s.at(4, 1, 3)); s.clear(s.at(0, 1, 3)); }

    static void infuser(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_infuser", "Alloys and circuits", 0, 7);
        MekKit k = one(s);
        s.say(s.side(3, 2, 3, Direction.NORTH), "The Metallurgic Infuser dissolves one thing and soaks another in it. Most of Mekanism starts here");
        power(s, k);
        s.say(s.top(3, 1, 5), "Power goes in on any side", PonderPalette.BLUE);
        k.show(s.box(3, 1, 1, 3, 1, 3), Direction.UP); s.show(s.one(3, 1, 0), Direction.SOUTH); s.wait(12);
        k.run(34, 10, .4f, new String[]{"minecraft:redstone"}, s.mid(3, 1, 1), s.mid(3, 1, 3), s.mid(3, 2, 3));
        s.say(s.top(3, 1, 1), "Redstone goes in from underneath, and so do enriched carbon and diamond", PonderPalette.RED);
        belts(s); Stage.Loop a = in(s, "mekanism:ingot_osmium"), o = out(s, 40, "mekanism:basic_control_circuit"); s.wait(26);
        s.say(s.top(4, 1, 3), "The metal goes in on the left as you face it, or on top. The result comes out on the right");
        s.say(s.top(1, 1, 3), "Osmium and two redstone make a Basic Control Circuit", PonderPalette.OUTPUT);
        swap(s, a, o); in(s, "minecraft:copper_ingot"); out(s, 40, "mekanism:alloy_infused"); s.wait(26);
        s.say(s.top(1, 1, 3), "Copper and one redstone make Infused Alloy. Diamond turns that into Reinforced, and refined obsidian turns that into Atomic");
        var e = s.prop(s.mid(1, 3, 1), "mekanism:enriched_redstone", .9f);
        s.say(s.mid(1, 3, 1), "Run the redstone through an Enrichment Chamber first and one piece does the work of eight", PonderPalette.GREEN);
        s.remove(e);
        s.say(s.side(3, 2, 3, Direction.NORTH), "The tank holds one kind at a time. Going from redstone to diamond, empty it with the dump button first");
        s.done();
    }

    static void enrich(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_enrich", "Getting more out of nearly everything", 0, 7);
        MekKit k = one(s);
        s.say(s.side(3, 2, 3, Direction.NORTH), "The Enrichment Chamber squeezes. Things go in on the left and come out on the right");
        power(s, k); belts(s); Stage.Loop a = in(s, "minecraft:iron_ore"), o = out(s, 20, "mekanism:dust_iron"); s.wait(26);
        s.say(s.top(4, 1, 3), "One ore block gives two dusts, and every dust smelts into an ingot");
        s.say(s.top(5, 1, 3), "Raw ore gives less. Three pieces make four dusts, so bring Silk Touch");
        swap(s, a, o); a = in(s, "minecraft:diamond"); o = out(s, 34, "mekanism:enriched_diamond"); s.wait(26);
        s.say(s.top(1, 1, 3), "Diamonds, redstone, coal and refined obsidian dust come out enriched. One of those goes eight times as far in an infuser");
        swap(s, a, o); in(s, "tfmg:plastic_sheet"); out(s, 52, "mekanism:hdpe_sheet"); s.wait(26);
        s.say(s.top(1, 1, 3), "Two of your old plastic sheets make one HDPE sheet, which saves you building a plastics line", PonderPalette.GREEN);
        s.done();
    }

    static void crusher(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_crusher", "Taking things apart and putting them back", 0, 7);
        MekKit k = new MekKit(s); s.plate(); s.show(s.one(3, 1, 3), Direction.UP); var old = k.show(s.one(3, 2, 3), Direction.DOWN); s.wait(14);
        s.say(s.side(3, 2, 3, Direction.NORTH), "The Crusher turns ingots back into dust, cobblestone into gravel, and leftover plants into Bio Fuel");
        power(s, k); belts(s); Stage.Loop a = in(s, "mekanism:ingot_osmium"), o = out(s, 26, "mekanism:dust_osmium"); s.wait(26);
        s.say(s.top(1, 1, 3), "You need the dust for upgrades. Osmium dust makes Speed Upgrades and gold dust makes Energy Upgrades");
        swap(s, a, o); k.hide(old, Direction.UP); s.wait(16);
        var c = k.show(s.one(3, 5, 3), Direction.DOWN); s.b.world().moveSection(c, new Vec3(0, -3, 0), 0); k.on(s.at(3, 5, 3)); s.wait(16);
        s.say(s.side(3, 2, 3, Direction.NORTH), "A Combiner does the opposite. It puts ore back into stone");
        in(s, "minecraft:raw_iron"); out(s, 80, "minecraft:iron_ore"); s.wait(26);
        k.face(s.at(3, 2, 3), Direction.DOWN, PonderPalette.INPUT, 120);
        s.say(s.side(3, 2, 3, Direction.NORTH), "Eight raw iron go in on the left and a cobblestone goes in from below. Out comes one iron ore");
        s.say(s.top(1, 1, 3), "It takes eight raw iron to do it, so this is for decoration and not for profit", PonderPalette.SLOW);
        s.done();
    }

    static void sides(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_sides", "Telling a machine which side is which", 1, 7); MekKit k = new MekKit(s); s.b.scaleSceneView(1.45f);
        s.plate(); s.show(s.box(2, 1, 4, 4, 1, 4), Direction.UP); s.wait(4); k.show(s.one(4, 2, 4), Direction.DOWN); s.wait(14);
        BlockPos m = s.at(4, 2, 4);
        s.say(s.side(4, 2, 4, Direction.NORTH), "Every side of a Mekanism machine has a job. Open it and look for the Side Configuration tab on the left");
        k.face(m, Direction.NORTH, PonderPalette.RED, 400); k.face(m, Direction.UP, PonderPalette.RED, 400);
        s.say(s.top(4, 2, 4), "Red sides take things in. To begin with that is the front, the top, the bottom and the left", PonderPalette.RED);
        k.face(m, Direction.WEST, PonderPalette.BLUE, 270);
        s.say(s.side(4, 2, 4, Direction.WEST), "Blue is the way out, and it is on the right as you face the machine", PonderPalette.BLUE);
        s.say(s.side(4, 2, 4, Direction.WEST), "Blue only means that something may take things out here. The machine does not push them out by itself");
        k.show(s.one(3, 2, 4), Direction.EAST); s.show(s.one(2, 2, 4), Direction.EAST); s.wait(14);
        s.click(s.side(4, 2, 4, Direction.NORTH), 60);
        s.say(s.side(4, 2, 4, Direction.NORTH), "Switch on Auto-eject in the same tab and it will", PonderPalette.GREEN);
        k.on(m, s.at(3, 2, 4)); k.hop(60, 20, .5f, new String[]{"minecraft:iron_ore", "mekanism:dust_iron", "minecraft:iron_ingot"}, over(s, 4, 2, 4), over(s, 3, 2, 4), over(s, 2, 2, 4)); s.wait(40);
        s.say(s.side(3, 2, 4, Direction.NORTH), "Now stand machines shoulder to shoulder. Each one's right touches the next one's left, and no pipes are needed");
        s.click(s.side(3, 2, 4, Direction.NORTH), "mekanism:configurator", 80);
        s.say(s.side(3, 2, 4, Direction.NORTH), "Without opening anything, click a side with a Configurator to hear its job. Sneak and click to change it");
        s.say(s.side(3, 2, 4, Direction.NORTH), "Sneak and scroll to choose what you are changing: items, fluids, chemicals, energy or heat. In Rotate mode, the side you click becomes the front");
        s.done();
    }
    static Vec3 over(Stage s, int x, int y, int z) { return s.top(x, y, z).add(0, .4, 0); }

    static void factory(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_factory", "One machine that works like nine", 2, 5); MekKit k = new MekKit(s); s.b.scaleSceneView(1.8f);
        s.plate(); var m = k.show(s.one(4, 1, 4), Direction.DOWN); s.wait(14); k.on(s.at(4, 1, 4));
        s.say(s.side(4, 1, 4, Direction.NORTH), "This Energized Smelter does one thing at a time");
        String[] say = {"Use a Basic Tier Installer on it and it becomes a Factory with three slots. Everything inside stays where it was", "Advanced has five", "Elite has seven", "Ultimate has nine, and they all run at once"};
        for (int i = 0; i < 4; i++) {
            s.click(s.top(4, 1, 4), "mekanism:" + TIERS[i] + "_tier_installer", 26); s.wait(16);
            k.hide(m, Direction.DOWN); int up = 1 + i; m = k.show(s.one(4, 1 + up, 4), Direction.UP); s.b.world().moveSection(m, new Vec3(0, -up, 0), 0); k.on(s.at(4, 1 + up, 4)); s.dust(ParticleTypes.HAPPY_VILLAGER, s.mid(4, 1, 4), .6, Vec3.ZERO, 3, 8); s.wait(16);
            if (i == 0) s.say(s.side(4, 1, 4, Direction.NORTH), say[i]); else s.also(s.side(4, 1, 4, Direction.NORTH), say[i]);
        }
        s.say(s.side(4, 1, 4, Direction.NORTH), "Turn on Auto-sort in its window, or one stack will sit in the first slot while the others watch", PonderPalette.GREEN);
        s.say(s.top(4, 1, 4), "The installers have to go on in order. It works on smelters, enrichers, crushers, infusers, combiners, compressors, sawmills and the purifying and injecting chambers");
        s.done();
    }
}
