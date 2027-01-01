package works.halden.sub;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * What the pack asks Create: Deep Seas, by Maxenonyme. This is our own code. It is not made or endorsed by them, and none of theirs is in here:
 * it looks their methods up by name when it is first needed, so this jar loads the same without their mod.
 * If an update of theirs moves something, it says so once in the log and every answer leans towards keeping the player alive.
 */
public final class DeepSeas {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String ID = "create_submarine", AT = "com.maxenonyme.createsubmarine.submarine.";
    private static final boolean ON = ModList.get() != null && ModList.get().isLoaded(ID);
    private static Calls calls;
    private static boolean broken;

    private record Calls(Method room, Method weakest, Method all, Method set, Method of, Method depth, Method chance) {
        static Calls find() throws ReflectiveOperationException {
            Class<?> tracker = Class.forName(AT + "compartment.CompartmentTracker"), pressure = Class.forName(AT + "system.SubmarinePressureSystem");
            Class<?> hulls = Class.forName(AT + "config.HullStrengthConfig"), entry = Class.forName(AT + "config.HullStrengthConfig$HullProperty");
            return new Calls(tracker.getMethod("findSealedSublevelExact", Level.class, Vec3.class), pressure.getMethod("getWeakestHullDepth", UUID.class, Level.class),
                hulls.getMethod("getValues"), hulls.getMethod("update", String.class, int.class, float.class), hulls.getMethod("getFor", BlockState.class),
                entry.getMethod("maxWaterDepth"), entry.getMethod("implosionChance"));
        }
    }

    private interface Ask<T> {
        T of(Calls c) throws ReflectiveOperationException;
    }

    private DeepSeas() {
    }

    private static <T> T ask(T otherwise, Ask<T> question) {
        if (!ON || broken) return otherwise;
        try {
            if (calls == null) calls = Calls.find();
            return question.of(calls);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            broken = true;
            LOG.error("Create: Deep Seas has changed and the pack can't ask it about hulls any more. Any craft with an Oxygen Diffuser on board now counts as safe", e);
            return otherwise;
        }
    }

    /** Is their mod here? */
    public static boolean here() {
        return ON;
    }

    private static UUID room(Entity e) {
        return ask(null, c -> {
            UUID id = (UUID) c.room.invoke(null, e.level(), e.getEyePosition());
            return id != null ? id : (UUID) c.room.invoke(null, e.level(), e.position().add(0.0, 0.1, 0.0));
        });
    }

    /** Is somebody in a room that their mod keeps dry? That takes a closed hull and a running Oxygen Diffuser, or a boat that is afloat. */
    public static boolean dry(Entity e) {
        if (!ON) return false;
        UUID id = room(e);
        return broken ? DryHull.carries(e, ID + ":oxygene_diffuser", 12) : id != null;
    }

    /** How deep the hull round somebody can go before its weakest block gives, in blocks. 0 if it is not known. */
    public static int rating(Entity e) {
        UUID id = room(e);
        return id == null ? 0 : Math.max(0, ask(0, c -> (Integer) c.weakest.invoke(null, id, e.level())));
    }

    /** What one block is rated to right now. 0 if it is not known. */
    public static int rated(String block) {
        return ask(0, c -> {
            Optional<?> p = (Optional<?>) c.of.invoke(null, BuiltInRegistries.BLOCK.get(ResourceLocation.parse(block)).defaultBlockState());
            return p.isEmpty() ? 0 : (Integer) c.depth.invoke(p.get());
        });
    }

    /**
     * Sets how deep blocks can go as part of a hull. Their own machines get one number, the blocks in the list get theirs, and nothing else gets more than the cap.
     * Their globalMaxDepthCap can't do this: the ratings are worked out and written to disk before that setting has been read.
     *
     * @param list "id=depth" with commas between
     * @return how many ratings changed
     */
    public static int rateHulls(int cap, int machines, String list) {
        Map<String, Integer> ours = new HashMap<>();
        for (String s : list.split(",")) {
            int at = s.indexOf('=');
            if (at > 0) ours.put(s.substring(0, at).trim(), Integer.parseInt(s.substring(at + 1).trim()));
        }
        return ask(0, c -> {
            int changed = 0;
            for (Map.Entry<?, ?> b : ((Map<?, ?>) c.all.invoke(null)).entrySet()) {
                String id = (String) b.getKey();
                int is = (Integer) c.depth.invoke(b.getValue());
                Integer want = ours.get(id);
                if (want == null) want = id.startsWith(ID + ":") ? machines : Math.min(is, cap);
                if (want == is) continue;
                // the tougher the block, the slower it goes once it is past its rating
                float chance = (Float) c.chance.invoke(b.getValue());
                c.set.invoke(null, id, want, want > is ? Math.min(chance, 0.15F) : chance);
                changed++;
            }
            return changed;
        });
    }
}
