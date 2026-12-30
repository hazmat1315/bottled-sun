import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import org.joml.*;
import works.halden.replay.core.*;

/** Test stand-in for the game's model code: reads simple block models and textures straight from the jars. */
final class JarBook implements Shape.Book {
    final List<ZipFile> jars = new ArrayList<>();
    final List<Pal> palette;
    final Map<Integer, Shape> shapes = new HashMap<>();
    static final int SIZE = 4096;
    final int[] atlas = new int[SIZE * SIZE];
    int ax, ay, row;
    final Map<String, int[]> placed = new HashMap<>();

    JarBook(List<Pal> palette, String... paths) throws IOException {
        this.palette = palette;
        for (String p : paths) jars.add(new ZipFile(p));
    }

    InputStream open(String path) throws IOException {
        for (ZipFile z : jars) {
            ZipEntry e = z.getEntry(path);
            if (e != null) return z.getInputStream(e);
        }
        return null;
    }

    JsonObject json(String kind, String id) throws IOException {
        String[] p = id.contains(":") ? id.split(":") : new String[] {"minecraft", id};
        try (InputStream in = open("assets/" + p[0] + "/" + kind + "/" + p[1] + ".json")) {
            return in == null ? null : JsonParser.parseReader(new InputStreamReader(in)).getAsJsonObject();
        }
    }

    int[] texture(String id) throws IOException {
        int[] at = placed.get(id);
        if (at != null) return at;
        String[] p = id.contains(":") ? id.split(":") : new String[] {"minecraft", id};
        BufferedImage im;
        try (InputStream in = open("assets/" + p[0] + "/textures/" + p[1] + ".png")) {
            if (in == null) return null;
            im = ImageIO.read(in);
        }
        int w = im.getWidth(), h = java.lang.Math.min(im.getHeight(), w);
        if (ax + w > SIZE) { ax = 0; ay += row; row = 0; }
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) atlas[(ay + y) * SIZE + ax + x] = im.getRGB(x, y);
        at = new int[] {ax, ay, w, h};
        ax += w;
        row = java.lang.Math.max(row, h);
        placed.put(id, at);
        return at;
    }

    public int flags(int pal) {
        return palette.get(pal - 1).flags();
    }

    public Shape of(int pal) {
        return shapes.computeIfAbsent(pal, i -> {
            try {
                return make(palette.get(i - 1));
            } catch (Exception e) {
                throw new RuntimeException(palette.get(i - 1).key(), e);
            }
        });
    }

    Shape make(Pal p) throws IOException {
        Shape s = new Shape();
        String key = p.key(), id = key.replaceAll("\\[.*", "");
        Map<String, String> props = new HashMap<>();
        if (key.contains("[")) for (String kv : key.substring(key.indexOf('[') + 1, key.length() - 1).split(",")) props.put(kv.split("=")[0], kv.split("=")[1]);
        if ((p.flags() & Pal.FLUID) != 0) {
            box(s, texture("block/water_still"), 0x3F76E4);
            s.glass = s.cube = s.fluid = true;
            return s;
        }
        JsonObject st = json("blockstates", id);
        List<Shape.Quad> free = new ArrayList<>();
        List<List<Shape.Quad>> sides = new ArrayList<>();
        for (int i = 0; i < 6; i++) sides.add(new ArrayList<>());
        List<JsonObject> use = new ArrayList<>();
        if (st != null && st.has("variants")) {
            JsonObject best = null; int score = -1;
            for (var v : st.getAsJsonObject("variants").entrySet()) {
                int n = 0; boolean ok = true;
                for (String kv : v.getKey().split(",")) if (kv.contains("=")) { String have = props.get(kv.split("=")[0]); if (have == null) { if (kv.endsWith("=false") || kv.endsWith("=north") || kv.endsWith("=0")) n++; } else if (have.equals(kv.split("=")[1])) n += 10; else ok = false; }
                if (ok && n > score) { score = n; best = v.getValue().isJsonArray() ? v.getValue().getAsJsonArray().get(0).getAsJsonObject() : v.getValue().getAsJsonObject(); }
            }
            if (best != null) use.add(best);
        } else if (st != null && st.has("multipart")) for (JsonElement e : st.getAsJsonArray("multipart")) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("when") && !(o.get("when").toString().contains("true"))) continue;
            JsonElement a = o.get("apply");
            use.add(a.isJsonArray() ? a.getAsJsonArray().get(0).getAsJsonObject() : a.getAsJsonObject());
        }
        String particle = null;
        for (JsonObject v : use) {
            Map<String, String> tex = new HashMap<>();
            JsonArray els = null;
            for (String m = v.get("model").getAsString(); m != null; ) {
                JsonObject j = json("models", m);
                if (j == null) break;
                if (j.has("textures")) for (var t : j.getAsJsonObject("textures").entrySet()) if (t.getValue().isJsonPrimitive()) tex.putIfAbsent(t.getKey(), t.getValue().getAsString());
                if (els == null && j.has("elements")) els = j.getAsJsonArray("elements");
                m = j.has("parent") ? j.get("parent").getAsString() : null;
            }
            particle = look(tex, "#particle");
            if (els != null) for (JsonElement e : els) element(e.getAsJsonObject(), tex, v, free, sides, id);
        }
        boolean full = true;
        for (int i = 0; i < 6; i++) { s.sides[i] = sides.get(i).toArray(new Shape.Quad[0]); full &= sides.get(i).size() > 0 && sides.get(i).get(0).area() > 0.99; }
        free.removeIf(q -> q.dir() == 0);
        free.sort((a, b) -> Float.compare(b.area(), a.area()));
        s.free = free.toArray(new Shape.Quad[0]);
        if (free.isEmpty() && s.sides[1].length + s.sides[2].length == 0) { int[] t = particle == null ? null : texture(particle); box(s, t == null ? texture("block/gray_concrete") : t, 0xFFFFFF); full = false; }
        boolean see = id.contains("glass") || id.contains("window") || (p.flags() & Pal.LEAVES) != 0;
        s.solid = full && !see;
        s.cube = full;
        s.glass = id.contains("stained_glass");
        s.glow = id.contains("lantern") || id.contains("lamp") || id.contains("glowstone") || id.contains("froglight");
        return s;
    }

    static String look(Map<String, String> tex, String t) {
        for (int i = 0; i < 9 && t != null && t.startsWith("#"); i++) t = tex.get(t.substring(1));
        return t;
    }

    static final String[] DIRS = {"down", "up", "north", "south", "west", "east"};

    void element(JsonObject e, Map<String, String> tex, JsonObject v, List<Shape.Quad> free, List<List<Shape.Quad>> sides, String id) throws IOException {
        float[] a = floats(e.getAsJsonArray("from")), b = floats(e.getAsJsonArray("to"));
        Matrix4f turn = new Matrix4f().translate(.5f, .5f, .5f).rotateY((float) java.lang.Math.toRadians(-(v.has("y") ? v.get("y").getAsInt() : 0))).rotateX((float) java.lang.Math.toRadians(-(v.has("x") ? v.get("x").getAsInt() : 0))).translate(-.5f, -.5f, -.5f);
        if (e.has("rotation")) {
            JsonObject r = e.getAsJsonObject("rotation");
            float[] o = floats(r.getAsJsonArray("origin"));
            float g = (float) java.lang.Math.toRadians(r.get("angle").getAsFloat());
            String x = r.get("axis").getAsString();
            turn.translate(o[0] / 16, o[1] / 16, o[2] / 16).rotate(g, x.equals("x") ? 1 : 0, x.equals("y") ? 1 : 0, x.equals("z") ? 1 : 0).translate(-o[0] / 16, -o[1] / 16, -o[2] / 16);
        }
        for (var f : e.getAsJsonObject("faces").entrySet()) {
            int d = Arrays.asList(DIRS).indexOf(f.getKey());
            JsonObject face = f.getValue().getAsJsonObject();
            String t = look(tex, face.get("texture").getAsString());
            int[] at = t == null ? null : texture(t);
            if (at == null) continue;
            float x0 = a[0] / 16, y0 = a[1] / 16, z0 = a[2] / 16, x1 = b[0] / 16, y1 = b[1] / 16, z1 = b[2] / 16;
            float[][] c = switch (d) {
                case 0 -> new float[][] {{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}};
                case 1 -> new float[][] {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}};
                case 2 -> new float[][] {{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}};
                case 3 -> new float[][] {{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}};
                case 4 -> new float[][] {{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}};
                default -> new float[][] {{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}};
            };
            float[] uv = face.has("uv") ? floats(face.getAsJsonArray("uv")) : switch (d) {
                case 0, 1 -> new float[] {a[0], a[2], b[0], b[2]};
                case 2, 3 -> new float[] {a[0], 16 - b[1], b[0], 16 - a[1]};
                default -> new float[] {a[2], 16 - b[1], b[2], 16 - a[1]};
            };
            int rot = face.has("rotation") ? face.get("rotation").getAsInt() / 90 : 0;
            float[] p = new float[12], q = new float[8];
            for (int i = 0; i < 4; i++) {
                Vector3f w = turn.transformPosition(new Vector3f(c[i][0], c[i][1], c[i][2]));
                p[i * 3] = w.x; p[i * 3 + 1] = w.y; p[i * 3 + 2] = w.z;
                int k = (i + rot) & 3;
                q[i * 2] = (at[0] + (k < 2 ? uv[0] : uv[2]) / 16 * at[2]) / SIZE;
                q[i * 2 + 1] = (at[1] + (k == 0 || k == 3 ? uv[1] : uv[3]) / 16 * at[3]) / SIZE;
            }
            int rgb = face.has("tintindex") ? id.contains("leaves") ? 0x77AB2F : id.contains("grass") || id.contains("fern") ? 0x91BD59 : 0xFFFFFF : 0xFFFFFF;
            Vector3f nn = turn.transformDirection(new Vector3f(d == 5 ? 1 : d == 4 ? -1 : 0, d == 1 ? 1 : d == 0 ? -1 : 0, d == 3 ? 1 : d == 2 ? -1 : 0));
            int nd = nn.y > .7 ? 1 : nn.y < -.7 ? 0 : java.lang.Math.abs(nn.x) > java.lang.Math.abs(nn.z) ? nn.x > 0 ? 5 : 4 : nn.z > 0 ? 3 : 2;
            Shape.Quad quad = new Shape.Quad(p, q, rgb, nd);
            if (face.has("cullface") && !id.contains("large_cog")) sides.get(nd).add(quad); else free.add(quad);
        }
    }

    static float[] floats(JsonArray a) {
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat();
        return f;
    }

    void box(Shape s, int[] at, int rgb) {
        float u0 = (float) at[0] / SIZE, v0 = (float) at[1] / SIZE, u1 = (float) (at[0] + at[2]) / SIZE, v1 = (float) (at[1] + at[3]) / SIZE;
        float[] uv = {u0, v0, u0, v1, u1, v1, u1, v0};
        s.sides[1] = new Shape.Quad[] {new Shape.Quad(new float[] {0, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0}, uv, rgb, 1)};
        s.sides[2] = new Shape.Quad[] {new Shape.Quad(new float[] {1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0}, uv, rgb, 2)};
        s.sides[3] = new Shape.Quad[] {new Shape.Quad(new float[] {0, 1, 1, 0, 0, 1, 1, 0, 1, 1, 1, 1}, uv, rgb, 3)};
        s.sides[4] = new Shape.Quad[] {new Shape.Quad(new float[] {0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1}, uv, rgb, 4)};
        s.sides[5] = new Shape.Quad[] {new Shape.Quad(new float[] {1, 1, 1, 1, 0, 1, 1, 0, 0, 1, 1, 0}, uv, rgb, 5)};
    }
}
