package works.halden.replay;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;

/**
 * Reads the pack's own records out of the data KubeJS keeps on the server: "bs" (stage, dysonStep), "bsfactory" and "bsdark" (JSON).
 * KubeJS is optional and is only touched by name. Without it, or with other scripts, there are simply no story captions.
 */
final class MarksReader {
    private Method data;
    private boolean looked;
    private String factory = "", dark = "";
    private int orders, suns, x, z;
    private boolean landmark;

    Marks read(MinecraftServer server) {
        CompoundTag d = persistent(server);
        if (d == null) return Marks.NONE;
        CompoundTag bs = d.getCompound("bs");
        String f = d.getString("bsfactory"), k = d.getString("bsdark");
        if (!f.equals(factory)) {
            factory = f;
            JsonObject o = parse(f);
            orders = number(o.get("done"));
            landmark = o.get("plinth") instanceof JsonObject p && p.has("x") && p.has("z");
            if (landmark) {
                x = number(o.getAsJsonObject("plinth").get("x"));
                z = number(o.getAsJsonObject("plinth").get("z"));
            }
        }
        if (!k.equals(dark)) {
            dark = k;
            suns = 0;
            if (parse(k).get("s") instanceof JsonArray s) for (int i = 1; i <= 9 && i < s.size(); i++) if (s.get(i) instanceof JsonObject o && number(o.get("st")) >= 4) suns |= 1 << i;
        }
        return new Marks(bs.getInt("stage"), orders, bs.getInt("dysonStep"), suns, landmark, landmark ? x : 0, landmark ? z : 0);
    }

    private CompoundTag persistent(MinecraftServer server) {
        if (!looked) {
            looked = true;
            try {
                data = server.getClass().getMethod("kjs$getPersistentData");
            } catch (ReflectiveOperationException | LinkageError e) {
                LogUtils.getLogger().info("Halden Works Replay: no KubeJS data here, so no story captions");
            }
        }
        if (data == null) return null;
        try {
            return (CompoundTag) data.invoke(server);
        } catch (ReflectiveOperationException | ClassCastException e) {
            data = null;
            LogUtils.getLogger().warn("Halden Works Replay: cannot read KubeJS data", e);
            return null;
        }
    }

    private static JsonObject parse(String s) {
        try {
            return s.isEmpty() ? new JsonObject() : JsonParser.parseString(s).getAsJsonObject();
        } catch (RuntimeException e) {
            return new JsonObject();
        }
    }

    private static int number(JsonElement e) {
        try {
            return e == null || e.isJsonNull() ? 0 : (int) Math.floor(e.getAsDouble());
        } catch (RuntimeException x) {
            return 0;
        }
    }
}
