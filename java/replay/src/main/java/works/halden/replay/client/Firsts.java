package works.halden.replay.client;

import java.util.HashMap;
import java.util.Map;

/** Blocks whose first appearance on the site deserves a line. */
final class Firsts {
    private static final Map<String, String> KEYS = new HashMap<>();

    static {
        put("furnace", "minecraft:furnace");
        put("wheel", "create:water_wheel", "create:large_water_wheel");
        put("windmill", "create:windmill_bearing");
        put("press", "create:mechanical_press");
        put("mixer", "create:mechanical_mixer");
        put("burner", "create:blaze_burner");
        put("steam", "create:steam_engine");
        put("crusher", "create:crushing_wheel");
        put("crafter", "create:mechanical_crafter");
        put("arm", "create:mechanical_arm");
        put("track", "create:track");
        put("vault", "create:item_vault");
        put("coke", "tfmg:coke_oven");
        put("blast", "tfmg:blast_furnace_output");
        put("oil", "createdieselgenerators:pumpjack_bearing", "tfmg:steel_distillation_controller", "createdieselgenerators:distillation_tank");
        put("stack", "tfmg:brick_smokestack", "tfmg:concrete_smokestack");
        put("storage", "ae2:controller");
        put("vat", "sta:steel_vat");
        put("drum", "sta:nuclear_waste_drum");
        put("tower", "sta:cooling_tower_basin");
        put("fusion", "mekanismgenerators:fusion_reactor_controller");
        put("scrubber", "bottledsun:smog_scrubber");
        put("intake", "bottledsun:intake");
        put("plinth", "bottledsun:bottle_plinth");
        put("collider", "haldencollider:collider_controller");
        put("railgun", "dysoncubeproject:em_railejector_controller");
        put("gate", "bottledsun:star_gate");
        put("bell", "minecraft:bell");
    }

    private Firsts() {
    }

    static String of(String block) {
        return KEYS.get(block);
    }

    private static void put(String key, String... blocks) {
        for (String b : blocks) KEYS.put(b, key);
    }
}
