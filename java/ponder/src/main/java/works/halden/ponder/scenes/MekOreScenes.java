package works.halden.ponder.scenes;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import works.halden.ponder.Shelf;
import works.halden.ponder.Stage;

/** Two, three, four and five ingots for one ore. Facts: data/mekanism/recipe/processing/iron. All of these lines rely on Auto-eject, which is off when a machine is new */
public final class MekOreScenes {
    private MekOreScenes() { }
    private static final Direction N = Direction.NORTH, D = Direction.DOWN;
    public static void shelve(Shelf s) {
        s.add("ore/two", MekOreScenes::two, "mekanism:enrichment_chamber", "mekanism:energized_smelter");
        s.add("ore/three", MekOreScenes::three, "mekanism:purification_chamber", "mekanism:electrolytic_separator");
        s.add("ore/four", MekOreScenes::four, "mekanism:chemical_injection_chamber");
        s.add("ore/five", MekOreScenes::five, "mekanism:chemical_dissolution_chamber", "mekanism:chemical_washer", "mekanism:chemical_crystallizer");
    }
    /** shows a row from the east end to the west, switches it on, and sends ore through it. x is the first machine */
    private static void start(Stage s, MekKit k, int z, int x, String... stages) {
        int n = stages.length - 1; BlockPos[] all = new BlockPos[n]; for (int i = 0; i < n; i++) all[i] = s.at(x - i, 1, z);
        k.fill(s.box(x - n + 1, 1, z + 1, x, 1, z + 1), "energy", 1); k.on(all);
        Vec3[] stops = new Vec3[n + 1]; for (int i = 0; i <= n; i++) stops[i] = MekBasicScenes.over(s, x - i, tall(x - i, z), z);
        k.run(60, 12, .4f, new String[]{stages[0]}, s.mid(x + 2, 1, z), s.mid(x + 1, 1, z), s.mid(x, 1, z)); s.wait(14);
        k.hop(60, 20, .5f, stages, stops);
    }
    private static int tall(int x, int z) { return z == 3 && x >= 5 || z == 2 && x >= 5 && x != 99 ? 2 : 1; }   // over the tubes where there are any

    static void two(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_ore_two", "Two ingots from one ore", 0, 8); MekKit k = new MekKit(s); s.b.scaleSceneView(1.2f);
        s.plate(); k.show(s.one(4, 1, 3), D); s.wait(8); k.show(s.one(3, 1, 3), D); s.wait(14);
        s.say(s.side(4, 1, 3, N), "An Enrichment Chamber makes two dusts from an ore block, and an Energized Smelter makes ingots of them");
        k.show(s.box(3, 1, 4, 4, 1, 4), N); s.show(s.one(6, 1, 3), Direction.WEST); k.show(s.one(5, 1, 3), Direction.WEST); s.show(s.one(2, 1, 3), Direction.EAST); s.wait(16);
        k.fill(s.box(3, 1, 4, 4, 1, 4), "energy", 1); k.on(s.at(4, 1, 3), s.at(3, 1, 3));
        k.run(60, 12, .4f, new String[]{"minecraft:iron_ore"}, s.mid(6, 1, 3), s.mid(5, 1, 3), s.mid(4, 1, 3)); s.wait(14);
        k.hop(60, 20, .5f, new String[]{"minecraft:iron_ore", "mekanism:dust_iron", "minecraft:iron_ingot"}, MekBasicScenes.over(s, 4, 1, 3), MekBasicScenes.over(s, 3, 1, 3), MekBasicScenes.over(s, 2, 1, 3));
        s.say(s.top(5, 1, 3), "Ore comes in at the left end. This Transporter is set to Pull, so it helps itself from the barrel");
        s.click(s.side(4, 1, 3, N), 60);
        s.say(s.side(4, 1, 3, N), "Turn on Auto-eject in both machines, or everything stays where it is", PonderPalette.RED);
        s.say(s.top(3, 1, 4), "One cable along the back feeds the pair", PonderPalette.BLUE);
        s.say(s.top(2, 1, 3), "The Smelter drops the ingots straight into a barrel. Every longer line ends with these same two machines");
        s.done();
    }

    static void three(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_ore_three", "Three ingots from one ore", 0, 9); MekKit k = new MekKit(s);
        s.plate(); k.show(s.box(3, 1, 2, 4, 1, 2), D); k.show(s.one(2, 1, 2), D); s.wait(14);
        s.say(s.side(3, 1, 2, N), "Take the line that makes two and put a Crusher in front of it");
        k.show(s.one(5, 1, 2), D); s.wait(12);
        s.say(s.side(5, 1, 2, N), "In front of that goes a Purification Chamber. It blows oxygen through the ore and gets three clumps out of it");
        k.show(s.box(2, 1, 3, 5, 1, 3), N); s.show(s.one(7, 1, 2), Direction.WEST); k.show(s.one(6, 1, 2), Direction.WEST); s.show(s.one(1, 1, 2), Direction.EAST); s.wait(14);
        k.show(s.one(6, 1, 5), D); s.wait(6); k.show(s.box(6, 1, 6, 6, 1, 7), N); s.wait(8); k.fill(s.one(6, 1, 6), "minecraft:water", 1);
        k.sync(s.at(6, 1, 7), t -> { t.putFloat("scale", 1); t.put("fluid", MekKit.fluid("minecraft:water")); }); s.wait(6);
        s.say(s.top(6, 1, 5), "The oxygen is in the water. An Electrolytic Separator pulls it apart");
        k.show(s.box(5, 1, 5, 5, 2, 5).add(s.box(5, 2, 2, 5, 2, 4)), D); s.wait(14); k.fill(s.box(5, 1, 5, 5, 2, 5).add(s.box(5, 2, 2, 5, 2, 4)), "mekanism:oxygen", 1); k.on(s.at(6, 1, 5));
        s.say(s.top(5, 2, 4), "Oxygen leaves on the right. A Pressurized Tube takes it to the chamber, about 200 mB for each ore", PonderPalette.BLUE);
        start(s, k, 2, 5, "minecraft:iron_ore", "mekanism:clump_iron", "mekanism:dirty_dust_iron", "mekanism:dust_iron", "minecraft:iron_ingot"); s.wait(30);
        s.say(s.side(4, 1, 2, N), "The clumps are crushed into dirty dust, the Enrichment Chamber cleans that, and the Smelter does the rest");
        s.say(s.side(6, 1, 5, N), "The left side of the Separator fills with hydrogen. Use it or set that tank to Dumping, because when it is full the oxygen stops too", PonderPalette.RED);
        s.done();
    }

    static void four(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_ore_four", "Four ingots from one ore", 0, 10); MekKit k = new MekKit(s); s.b.scaleSceneView(.9f);
        s.plate(); k.show(s.box(2, 1, 2, 5, 1, 2), D); k.show(s.box(5, 2, 2, 5, 2, 3).add(s.box(2, 1, 3, 5, 1, 3)), D); s.wait(14); k.fill(s.one(5, 2, 2), "mekanism:oxygen", 1);
        s.say(s.side(4, 1, 2, N), "This is the line that makes three, with its oxygen in a tank");
        k.show(s.one(6, 1, 2).add(s.one(6, 1, 3)), D); s.wait(12);
        s.say(s.side(6, 1, 2, N), "The Chemical Injection Chamber goes in front. With hydrogen chloride it makes four shards from one ore");
        s.show(s.box(5, 1, 6, 7, 1, 6), Direction.UP); s.wait(4); k.show(s.one(6, 2, 6), D); s.wait(10);
        s.say(s.side(6, 2, 6, N), "A Chemical Infuser makes the gas. One goes in on the left, the other on the right, and the mixture comes out of the front");
        k.show(s.one(7, 2, 6), Direction.WEST); k.show(s.one(5, 2, 6), Direction.EAST); s.wait(12); k.on(s.at(6, 2, 6));
        s.say(s.top(7, 2, 6), "Hydrogen from splitting water, and chlorine from splitting brine. Two Separators keep it going");
        k.show(s.box(6, 2, 2, 6, 2, 5), D); s.wait(14); k.fill(s.box(6, 2, 2, 6, 2, 5), "mekanism:hydrogen_chloride", 1); s.wait(6);
        s.show(s.one(8, 1, 2), Direction.WEST); k.show(s.one(7, 1, 2), Direction.WEST); s.show(s.one(1, 1, 2), Direction.EAST); s.wait(12);
        start(s, k, 2, 6, "minecraft:iron_ore", "mekanism:shard_iron", "mekanism:clump_iron", "mekanism:dirty_dust_iron", "mekanism:dust_iron", "minecraft:iron_ingot"); s.wait(30);
        s.say(s.side(5, 1, 2, N), "The Purification Chamber takes shards one for one. From there nothing has changed");
        s.say(s.top(5, 2, 3), "Chambers will also take a little gas from an item. Flint has oxygen in it and salt has hydrogen chloride, which is enough to try things out", PonderPalette.GREEN);
        s.done();
    }

    static void five(SceneBuilder b, SceneBuildingUtil u) {
        Stage s = new Stage(b, u, "mek_ore_five", "Five ingots from one ore", 0, 12); MekKit k = new MekKit(s); s.b.scaleSceneView(.78f);
        s.plate(); k.show(s.box(2, 1, 3, 6, 1, 3).add(s.box(2, 1, 4, 6, 1, 4)).add(s.box(5, 2, 3, 6, 2, 4)), D); s.wait(14); k.fill(s.one(6, 2, 3), "mekanism:hydrogen_chloride", 1); k.fill(s.one(5, 2, 3), "mekanism:oxygen", 1);
        s.say(s.side(4, 1, 3, N), "This is the line that makes four. Three more machines go in front, and the ore spends most of its time as a liquid");
        k.show(s.one(9, 1, 3).add(s.one(9, 1, 4)), D); s.wait(8); k.show(s.box(9, 2, 3, 9, 2, 4), D); s.wait(12); k.fill(s.one(9, 2, 3), "mekanism:sulfuric_acid", 1); k.on(s.at(9, 1, 3));
        s.say(s.side(9, 1, 3, N), "The Dissolution Chamber melts an ore in sulfuric acid. You get 1,000 mB of dirty slurry");
        k.show(s.one(8, 1, 3).add(s.one(8, 1, 4)), D); s.wait(8); k.show(s.box(8, 2, 3, 8, 2, 4), D); s.wait(12); k.fill(s.one(8, 2, 3), "minecraft:water", 1); k.sync(s.at(8, 2, 4), t -> { t.putFloat("scale", 1); t.put("fluid", MekKit.fluid("minecraft:water")); }); k.on(s.at(8, 1, 3));
        s.say(s.side(8, 1, 3, N), "The Washer rinses it. That takes 5 mB of water for every mB of slurry, so give it a pump of its own", PonderPalette.BLUE);
        k.show(s.one(7, 1, 3).add(s.one(7, 1, 4)), D); s.wait(12); k.on(s.at(7, 1, 3));
        s.say(s.side(7, 1, 3, N), "The Crystallizer grows one crystal from every 200 mB of clean slurry, which is five crystals from each ore");
        s.show(s.one(11, 1, 3), Direction.WEST); k.show(s.one(10, 1, 3), Direction.WEST); s.show(s.one(1, 1, 3), Direction.EAST); s.wait(12);
        start(s, k, 3, 9, "minecraft:iron_ore", "mekanism:dirty_dust_iron", "mekanism:crystal_iron", "mekanism:crystal_iron", "mekanism:shard_iron", "mekanism:clump_iron", "mekanism:dirty_dust_iron", "mekanism:dust_iron", "minecraft:iron_ingot"); s.wait(40);
        s.say(s.side(6, 1, 3, N), "Crystals become shards, clumps, dirty dust, dust and ingots. Nothing is lost on the way");
        s.say(s.top(8, 1, 4), "Slurry passes from machine to machine by itself. Items only do with Auto-eject on, so switch that on from the Crystallizer to the Smelter", PonderPalette.RED);
        s.say(s.top(11, 1, 3), "Feed it ore blocks. Three raw ores only count as two blocks here");
        s.done();
    }
}
