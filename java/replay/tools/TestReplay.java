import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import works.halden.replay.core.*;

/** Grows a fake factory through the real recorder, file and player, checks every frame comes back, and draws it. Usage: TestReplay workdir preview.png jars... */
public final class TestReplay {
    static final int S = 256, H = 80;   // world is S x S, y 40 to 120
    static final short[] world = new short[S * S * H];
    static Site site;
    static final Random rnd = new Random(9);
    static int[] top = new int[S * S];

    static int p(String k) {
        int f = 0;
        String id = k.replaceAll("\\[.*", "");
        if (id.equals("minecraft:water")) f = Pal.NATURAL | Pal.FLUID;
        else if (List.of("minecraft:grass_block", "minecraft:dirt", "minecraft:stone", "minecraft:sand", "minecraft:gravel").contains(id)) f = Pal.GROUND;
        else if (id.contains("leaves")) f = Pal.NATURAL | Pal.LEAVES;
        else if (id.contains("_log") || List.of("minecraft:short_grass", "minecraft:poppy", "minecraft:oxeye_daisy").contains(id)) f = Pal.NATURAL;
        return site.pal(k, 0x808080, f);
    }

    static int i(int x, int y, int z) { return ((y - 40) * S + z) * S + x; }
    static void set(int x, int y, int z, String k) { if (x >= 0 && z >= 0 && x < S && z < S && y >= 40 && y < 120) world[i(x, y, z)] = (short) (k == null ? 0 : p(k)); }
    static void fill(int x0, int y0, int z0, int x1, int y1, int z1, String k) { for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) set(x, y, z, k); }

    static void terrain() {
        for (int z = 0; z < S; z++) for (int x = 0; x < S; x++) {
            double n = Math.sin(x * .021 + 1) * 4 + Math.cos(z * .027) * 4 + Math.sin((x + z) * .05) * 1.6 + Math.cos(x * .09 - z * .07) * .8;
            double hill = Math.max(0, 1 - Math.hypot(x - 60, z - 60) / 45) * 22, lake = Math.max(0, 1 - Math.hypot(x - 180, z - 172) / 34) * 16, flat = Math.min(1, Math.max(0, (Math.hypot(x - 128, z - 122) - 34) / 30));
            int h = (int) Math.round(66 + n * flat + hill - lake);
            top[z * S + x] = h;
            for (int y = 40; y <= h; y++) set(x, y, z, y < h - 3 ? "minecraft:stone" : h < 63 ? "minecraft:sand" : y < h ? "minecraft:dirt" : "minecraft:grass_block");
            for (int y = h + 1; y <= 62; y++) set(x, y, z, "minecraft:water");
            if (h >= 63 && rnd.nextInt(9) == 0) set(x, h + 1, z, rnd.nextInt(8) > 0 ? "minecraft:short_grass" : rnd.nextBoolean() ? "minecraft:poppy" : "minecraft:oxeye_daisy");
        }
        for (int t = 0; t < 330; t++) {
            int x = 3 + rnd.nextInt(S - 6), z = 3 + rnd.nextInt(S - 6), h = top[z * S + x];
            if (h < 63 || Math.hypot(x - 128, z - 122) < 30 + rnd.nextInt(22)) continue;
            int n = 4 + rnd.nextInt(3);
            for (int y = h + n - 2; y <= h + n + 1; y++) { int r = y > h + n - 1 ? 1 : 2; for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) if ((Math.abs(a) < r || Math.abs(b) < r || rnd.nextInt(3) == 0) && world[i(x + a, y, z + b)] == 0) set(x + a, y, z + b, "minecraft:oak_leaves"); }
            for (int y = h + 1; y < h + n; y++) set(x, y, z, "minecraft:oak_log");
        }
    }

    /** The factory as a list of jobs, one or a few per frame. */
    static List<Runnable> jobs() {
        List<Runnable> j = new ArrayList<>();
        int g = 66;
        j.add(() -> { fill(118, g + 1, 118, 118, g + 1, 118, "minecraft:crafting_table"); set(119, g + 1, 118, "minecraft:furnace[facing=south]"); set(120, g + 1, 118, "minecraft:oak_planks"); });
        for (int s = 0; s < 4; s++) { int q = s; j.add(() -> { fill(112, g + 1 + q, 108, 124, g + 1 + q, 108, "minecraft:spruce_planks"); fill(112, g + 1 + q, 114, 124, g + 1 + q, 114, "minecraft:spruce_planks"); fill(112, g + 1 + q, 108, 112, g + 1 + q, 114, "minecraft:spruce_planks"); fill(124, g + 1 + q, 108, 124, g + 1 + q, 114, "minecraft:spruce_planks"); if (q == 1 || q == 2) for (int x = 114; x < 123; x += 3) set(x, g + 1 + q, 114, "minecraft:glass"); }); }
        j.add(() -> fill(111, g + 5, 107, 125, g + 5, 115, "minecraft:bricks"));
        j.add(() -> { for (int x = 128; x < 150; x++) set(x, g + 1, 111, "create:shaft[axis=x]"); for (int x = 130; x < 150; x += 4) set(x, g + 1, 111, "create:cogwheel[axis=x]"); });
        for (int b = 0; b < 3; b++) { int z = 118 + b * 5; for (int s = 0; s < 4; s++) { int q = s; j.add(() -> { for (int x = 124 + q * 7; x < 131 + q * 7; x++) { set(x, g + 1, z, "minecraft:polished_andesite"); set(x, g, z + 1, "minecraft:stone_bricks"); set(x, g, z - 1, "minecraft:stone_bricks"); set(x, g, z, "minecraft:stone_bricks"); set(x, g, z + 2, "minecraft:stone_bricks"); } set(127 + q * 7, g + 1, z, "create:depot"); set(127 + q * 7, g + 3, z, "create:mechanical_press[facing=east]"); set(126 + q * 7, g + 3, z, "create:shaft[axis=x]"); set(124 + q * 7, g + 1, z + 1, "create:andesite_casing"); set(124 + q * 7, g + 2, z + 1, "create:andesite_casing"); }); } }
        for (int k = 0; k < 3; k++) { int x = 98 + k * 8; for (int s = 0; s < 3; s++) { int q = s; j.add(() -> { for (int y = g + 1 + q * 4; y < g + 5 + q * 4; y++) for (int a = 0; a < 4; a++) for (int c = 0; c < 4; c++) if (a % 3 > 0 && c % 3 > 0 || (a % 3 == 0) != (c % 3 == 0)) set(x + a, y, 128 + c, y % 4 == 3 ? "create:brass_casing" : "create:copper_casing"); }); } }
        for (int s = 0; s < 8; s++) { int q = s; j.add(() -> { for (int a = 0; a < 5; a++) for (int c = 0; c < 5; c++) { boolean ring = a % 4 == 0 != (c % 4 == 0) || (a == 1 || a == 3) && false; if (ring) for (int y = g + 1 + q * 3; y < g + 4 + q * 3; y++) set(108 + a, y, 140 + c, q % 3 == 2 ? "minecraft:red_terracotta" : "minecraft:bricks"); } }); }
        for (int s = 0; s < 6; s++) { int q = s; j.add(() -> { fill(136 + q * 4, g, 138, 139 + q * 4, g, 156, "minecraft:smooth_stone"); for (int y = g + 1; y < g + 8; y++) { set(136 + q * 4, y, 138, "minecraft:iron_block"); set(136 + q * 4, y, 156, "minecraft:iron_block"); for (int x = 137 + q * 4; x < 140 + q * 4; x++) { set(x, y, 138, y % 3 == 0 ? "minecraft:light_blue_stained_glass" : "minecraft:light_gray_concrete"); set(x, y, 156, y % 3 == 0 ? "minecraft:light_blue_stained_glass" : "minecraft:light_gray_concrete"); } } }); }
        j.add(() -> { for (int y = g + 1; y < g + 8; y++) for (int z = 139; z < 156; z++) { set(136, y, z, y % 3 == 0 ? "minecraft:light_blue_stained_glass" : "minecraft:light_gray_concrete"); set(159, y, z, y % 3 == 0 ? "minecraft:light_blue_stained_glass" : "minecraft:light_gray_concrete"); } });
        for (int s = 0; s < 6; s++) { int q = s; j.add(() -> { for (int x = 136 + q * 4; x < 140 + q * 4; x++) for (int z = 137; z < 158; z++) set(x, g + 8 + (z > 143 && z < 151 ? 1 : 0), z, z == 147 ? "minecraft:sea_lantern" : "minecraft:cyan_terracotta"); }); }
        for (int s = 0; s < 9; s++) { double a0 = s * Math.PI * 2 / 9; j.add(() -> { for (double a = a0; a < a0 + Math.PI * 2 / 9; a += .02) for (int r = 11; r < 14; r++) { int x = (int) Math.round(170 + Math.cos(a) * r), z = (int) Math.round(118 + Math.sin(a) * r); int h = 0; for (int y = 60; y < 90; y++) if (world[i(x, y, z)] != 0) h = y; fill(x, 67, z, x, 67, z, r == 12 ? "minecraft:sea_lantern" : "minecraft:waxed_oxidized_copper"); fill(x, 66, z, x, 66, z, "minecraft:polished_deepslate"); for (int y = 68; y < 80; y++) set(x, y, z, r == 12 && y == 68 ? "minecraft:yellow_stained_glass" : null); } }); }
        for (int s = 0; s < 30; s++) { int q = s; j.add(() -> { int x = 84 + q * 4; for (int k = x; k < x + 4; k++) { set(k, g + 4, 102, "minecraft:stone_brick_slab"); set(k, g + 4, 103, "minecraft:stone_brick_slab"); set(k, g + 5, 102, "minecraft:rail[shape=east_west]"); } for (int y = top[102 * S + x] + 1; y < g + 4; y++) set(x, y, 102, "minecraft:stone_bricks"); }); }
        // the hut goes, an office comes
        j.add(() -> fill(111, g + 1, 107, 125, g + 5, 115, null));
        for (int s = 0; s < 6; s++) { int q = s; j.add(() -> { for (int y = g + 1 + q * 3; y < g + 4 + q * 3; y++) for (int x = 112; x <= 123; x++) for (int z = 107; z <= 115; z++) { boolean e = x == 112 || x == 123 || z == 107 || z == 115, c = (x == 112 || x == 123) && (z == 107 || z == 115); if (e) set(x, y, z, c || y % 3 == (g + 1) % 3 ? "minecraft:smooth_quartz" : "minecraft:cyan_stained_glass"); else if (y % 3 == g % 3) set(x, y, z, q == 5 ? "minecraft:smooth_quartz" : "minecraft:sea_lantern"); } }); }
        int[][] lots = {{90, 108}, {99, 108}, {90, 117}, {99, 117}, {88, 136}, {97, 136}, {88, 145}, {97, 145}, {118, 136}, {127, 136}, {118, 145}, {127, 145}, {118, 154}, {127, 154}, {97, 154}, {92, 90}, {101, 90}, {110, 90}, {119, 90}, {128, 90}, {137, 90}, {146, 90}, {155, 90}, {109, 154}};
        for (int s = 0; s < lots.length; s++) {
            int X = lots[s][0], Z = lots[s][1], kind = s % 5;
            j.add(() -> { int hi = 60; for (int x = X; x < X + 8; x++) for (int z = Z; z < Z + 8; z++) hi = Math.max(hi, top[z * S + x]); for (int x = X; x < X + 8; x++) for (int z = Z; z < Z + 8; z++) { fill(x, hi + 1, z, x, hi + 9, z, null); fill(x, top[z * S + x], z, x, hi, z, "minecraft:stone_bricks"); set(x, hi, z, x == X || z == Z || x == X + 7 || z == Z + 7 ? "minecraft:smooth_stone" : "minecraft:gray_concrete"); top[z * S + x] = hi; } });
            for (int q0 = 0; q0 < 2; q0++) { int q = q0; j.add(() -> { int h = top[Z * S + X];
                if (kind == 0) for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) for (int y = h + 1 + q * 3; y < h + 4 + q * 3; y++) { fill(X + 1 + a * 3, y, Z + 1 + b * 3, X + 3 + a * 3 - 1, y, Z + 2 + b * 3, y == h + 6 ? "minecraft:waxed_cut_copper" : "minecraft:white_concrete"); }
                else if (kind == 1) { if (q == 0) for (int x = X + 1; x < X + 7; x++) for (int z = Z + 1; z < Z + 7; z++) { set(x, h, z, z % 3 == 0 ? "minecraft:water" : "minecraft:farmland"); if (z % 3 != 0) set(x, h + 1, z, "minecraft:wheat[age=7]"); } else for (int x = X; x < X + 8; x++) for (int z = Z; z < Z + 8; z++) { boolean e = x == X || z == Z || x == X + 7 || z == Z + 7; if (e) fill(x, h + 1, z, x, h + 3, z, "minecraft:glass"); set(x, h + 4, z, e ? "minecraft:oxidized_copper" : "minecraft:glass"); } }
                else if (kind == 2) for (int x = X + 1; x < X + 7; x++) for (int z = Z + 1 + q * 3; z < Z + 3 + q * 3; z++) { set(x, h + 1, z, "minecraft:iron_block"); set(x, h + 2, z, "minecraft:blue_glazed_terracotta"); }
                else if (kind == 3) { if (q == 0) for (int y = h + 1; y < h + 5; y++) for (int x = X; x < X + 8; x++) for (int z = Z; z < Z + 8; z++) { if (x == X || z == Z || x == X + 7 || z == Z + 7) set(x, y, z, (x == X || x == X + 7) && (z == Z || z == Z + 7) ? "create:brass_casing" : "minecraft:bricks"); } else for (int r = 0; r < 4; r++) fill(X + r, h + 5 + r, Z, X + 7 - r, h + 5 + r, Z + 7, r == 3 ? "minecraft:sea_lantern" : "minecraft:weathered_copper"); }
                else for (int y = h + 1 + q * 5; y < h + 6 + q * 5; y++) for (int x = X + 2; x < X + 6; x++) for (int z = Z + 2; z < Z + 6; z++) if ((x == X + 2 || x == X + 5) != (z == Z + 2 || z == Z + 5)) set(x, y, z, y % 4 == 0 ? "minecraft:orange_concrete" : "minecraft:light_gray_concrete");
            }); }
        }
        return j;
    }

    static final int[] work = Column.workspace();

    static int[] scan(int x, int z) {
        int t = 119;
        while (t >= 40 && world[i(x, t, z)] == 0) t--;
        return Column.scan(new Column.Source() {
            public int at(int y) { return world[i(x, y, z)]; }
            public int flags(int p) { return site.flags(p); }
        }, t, 40, work);
    }

    static void sweep() {
        Rect r = site.base.rect;
        for (int cz = r.z(); cz < r.z() + r.h(); cz++) for (int cx = r.x(); cx < r.x() + r.w(); cx++) {
            if (cx < 0 || cz < 0 || cx >= S / 16 || cz >= S / 16) continue;
            int[][] c = new int[256][];
            for (int k = 0; k < 256; k++) c[k] = scan(cx * 16 + (k & 15), cz * 16 + (k >> 4));
            if (!site.knows(cx, cz)) site.ground(cx, cz, c);
            else for (int k = 0; k < 256; k++) site.look(cx, cz, k, c[k]);
        }
    }

    static long hash(Show s) {
        Rect r = s.rect();
        long h = r.hashCode();
        try {
            var f = Show.class.getDeclaredField("grid"); f.setAccessible(true);
            for (int[] c : (int[][]) f.get(s)) h = h * 1000003 + Arrays.hashCode(c);
        } catch (Exception e) { throw new RuntimeException(e); }
        return h;
    }

    static long truth() {
        Rect r = site.base.rect;
        long h = r.hashCode();
        for (int z = r.z() * 16; z < (r.z() + r.h()) * 16; z++) for (int x = r.x() * 16; x < (r.x() + r.w()) * 16; x++) h = h * 1000003 + Arrays.hashCode(x < 0 || z < 0 || x >= S || z >= S ? null : scan(x, z));
        return h;
    }

    static void ok(boolean b, String what) { if (!b) throw new AssertionError(what); System.out.println("ok   " + what); }

    static void save(ReplayFile f, Frame fr) throws IOException {
        f.palette(site.takePalette());
        if (site.freshTiles() > 0) f.ground(site.takeGround());
        if (fr != null) f.frame(fr);
    }

    public static void main(String[] a) throws Exception {
        Path dir = Path.of(a[0]);
        Files.createDirectories(dir);
        Path file = dir.resolve("replay.hwr");
        Files.deleteIfExists(file);
        site = new Site();
        terrain();
        ReplayFile rf = new ReplayFile(file);
        ok(rf.load().frames.isEmpty(), "missing file is an empty tape");
        site.base.look(8, 8);
        long t0 = System.nanoTime();
        sweep();
        System.out.printf("     first sweep of %d columns: %.1f ms%n", site.base.rect.w() * site.base.rect.h() * 256, (System.nanoTime() - t0) / 1e6);
        save(rf, null);
        System.out.println("     bare ground on disk: " + Files.size(file) + " bytes");
        List<Runnable> jobs = jobs();
        System.out.println("     jobs " + jobs.size());
        List<Long> truths = new ArrayList<>();
        int frames = 200;
        for (int n = 0; n < frames; n++) {
            if (n < jobs.size()) jobs.get(n).run();
            else for (int k = 0; k < 6; k++) { int x = 96 + n % 40 * 2, z = 133 - k; int t = 100; while (world[i(x, t, z)] == 0) t--; if (n % 3 == 2) set(x, t, z, null); else set(x, t + 1, z, k == 0 ? "minecraft:lantern" : "create:brass_casing"); }
            sweep();
            if (site.base.look(8, 8)) sweep();
            Frame f = site.frame((n + 1) * 6000L, n * 6000L, 29000000L + n * 7, true);
            if (f == null) throw new AssertionError("no change in frame " + n);
            save(rf, f);
            truths.add(truth());
            if (n == 90) {   // quit and come back
                rf = new ReplayFile(file);
                BaseFinder b = site.base;
                Buf buf = new Buf(); b.write(buf);
                site = new Site(rf.load());
                site.base.read(new Buf(buf.bytes()));
                ok(site.base.rect.equals(b.rect), "base area survives a restart: " + b.rect);
            }
        }
        rf.caption(new Caption("t", 5, 1, 1, true, "Tea \u00A3"));
        long size = Files.size(file);
        System.out.println("     200 frames on disk: " + size + " bytes, area " + site.base.rect + ", kinds of block " + site.palette().size());
        Tape tape = new ReplayFile(file).load();
        ok(tape.frames.size() == frames && tape.captions.get(0).text().equals("Tea \u00A3"), "all frames and captions load");
        JarBook book = new JarBook(tape.palette, Arrays.copyOfRange(a, 2, a.length));
        t0 = System.nanoTime();
        Show show = new Show(tape, book);
        System.out.printf("     show ready in %.1f ms, %.1f s long%n", (System.nanoTime() - t0) / 1e6, show.length());
        int bad = 0;
        while (show.time() < show.length()) { show.advance(0.05F, 1); if (show.frame() >= 0 && hash(show) != truths.get(show.frame())) bad++; }
        ok(bad == 0 && show.frame() == frames - 1, "every frame plays back exactly, forwards");
        for (int k = 0; k < 300; k++) { show.seek(rnd.nextFloat() * show.length()); if (show.frame() >= 0 && hash(show) != truths.get(show.frame())) bad++; }
        ok(bad == 0, "300 random jumps restore exactly");
        // a torn tail
        byte[] all = Files.readAllBytes(file);
        Path torn = dir.resolve("torn.hwr");
        Files.write(torn, Arrays.copyOf(all, all.length * 2 / 3));
        ReplayFile tf = new ReplayFile(torn);
        Tape tt = tf.load();
        ok(tt.frames.size() > 60 && tt.frames.size() < frames, "a torn file keeps its first " + tt.frames.size() + " frames");
        tf.caption(new Caption("x", 1, 1, 1, false, "k"));
        ok(new ReplayFile(torn).load().captions.size() == 1, "and can be added to again");
        for (int k = 0; k < 400; k++) { byte[] c = all.clone(); for (int q = 0; q < 6; q++) c[9 + rnd.nextInt(c.length - 9)] ^= (byte) (1 + rnd.nextInt(255)); Files.write(torn, c); new ReplayFile(torn).load(); }
        ok(true, "400 damaged files load without an exception");
        Path other = dir.resolve("other.hwr"); Files.writeString(other, "this is a shopping list, not a replay");
        ok(new ReplayFile(other).load().frames.isEmpty() && Files.exists(dir.resolve("other.hwr.old")), "a foreign file is moved aside");
        // thinning
        Path thin = dir.resolve("thin.hwr"); Files.copy(file, thin, StandardCopyOption.REPLACE_EXISTING);
        ReplayFile th = new ReplayFile(thin); th.load();
        ok(!th.thin(1 << 30, 1000), "nothing to thin under the limit");
        ok(th.thin(1 << 30, 120) && th.frames() <= 90, "thinned by count to " + th.frames());
        Tape t2 = new ReplayFile(thin).load();
        Show s2 = new Show(t2, book); s2.seek(9999);
        ok(hash(s2) == truths.get(frames - 1), "thinned replay ends in the same place");
        ok(t2.frames.get(t2.frames.size() - 1).play == frames * 6000L && t2.frames.get(t2.frames.size() - 2).play == (frames - 1) * 6000L && t2.captions.size() == 1, "recent frames kept one by one");
        // a hundred hours of steady work
        Path longFile = dir.resolve("long.hwr"); Files.deleteIfExists(longFile);
        Site keep = site; site = new Site(tape); site.base.rect = keep.base.rect;
        ReplayFile lf = new ReplayFile(longFile); lf.load(); lf.palette(tape.palette); lf.ground(tape.ground);
        for (Frame f : tape.frames) lf.frame(f);
        for (int n = 200; n < 1200; n++) {
            for (int k = 0; k < 90; k++) { int x = 90 + rnd.nextInt(80), z = 92 + rnd.nextInt(70), t = 118; while (t > 41 && world[i(x, t, z)] == 0) t--; if (t > 68 && rnd.nextInt(3) > 0) set(x, t, z, null); else set(x, t + 1, z, rnd.nextBoolean() ? "minecraft:deepslate_tiles" : "create:brass_block"); }
            sweep();
            Frame f = site.frame(n * 6000L, n, n, true); if (f != null) lf.frame(f);
        }
        System.out.println("     100 hours, 1200 frames, 90 columns each: " + Files.size(longFile) + " bytes");
        t0 = System.nanoTime();
        boolean did = lf.thin(400_000, 1500);
        System.out.printf("     thinned to a 400 KB limit: %s, %d bytes, %d frames, %.0f ms%n", did, lf.size(), lf.frames(), (System.nanoTime() - t0) / 1e6);
        ok(lf.size() <= 400_000 && new ReplayFile(longFile).load().frames.size() == lf.frames(), "size limit holds");
        site = keep;
        // where is the base?
        BaseFinder bf = new BaseFinder(); bf.look(0, 0);
        ok(bf.rect.equals(new Rect(-4, -4, 8, 8)), "starts around the player");
        for (int k = 0; k < 5; k++) bf.add(40, 40, 2); bf.look(0, 0);
        ok(bf.rect.has(40, 40), "moves to the first real building: " + bf.rect);
        for (int k = 0; k < 90; k++) { bf.add(36 + k % 9, 38 + k % 7, 3); bf.look(0, 0); }
        ok(bf.rect.w() == 12 && bf.rect.has(36, 38) && bf.rect.has(44, 44), "grows with the factory: " + bf.rect);
        Rect was = bf.rect; for (int k = 0; k < 3; k++) bf.add(-30, 9, 20); bf.look(0, 0);
        ok(bf.rect.equals(was), "a shed far away does not move it");

        draw(tape, book, a[1], dir);
    }

    static void draw(Tape tape, JarBook book, String out, Path dir) throws Exception {
        Show show = new Show(tape, book);
        Mesher mesher = new Mesher(book);
        int w = 960, h = 540;
        BufferedImage sheet = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_RGB);
        float[] at = {0, 0.15F, 0.45F, 1};
        for (int k = 0; k < 4; k++) {
            show.seek(show.length() * at[k]);
            if (k > 0 && k < 3) for (int q = 0; q < 14; q++) show.advance(1 / 60F, 1);
            Camera c = new Camera();
            c.yaw += k * 0.3F;
            c.follow(show, 1, true);
            Raster r = new Raster(w * 2, h * 2, book);
            r.clear(k == 3 ? 0x2A2438 : 0x1E2A33, k == 3 ? 0xC98A4B : 0x6F8790);
            long t0 = System.nanoTime();
            int quads = r.draw(show, mesher, c, true);
            System.out.printf("     picture %d: frame %d, %d quads, %d popping, %d blocks, day %.1f%n", k, show.frame(), quads, show.pops().size(), show.blocks(), show.day() / 24000);
            int[] px = r.half();
            BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            im.setRGB(0, 0, w, h, px, 0, w);
            sheet.getGraphics().drawImage(im, k % 2 * w, k / 2 * h, null);
        }
        ImageIO.write(sheet, "png", new File(out));
        // close up
        Camera c = new Camera(); c.follow(show, 1, true); c.zoom = 1.9F; c.panX = 60; c.panY = 60;
        Raster r = new Raster(w * 2, h * 2, book); r.clear(0x2A2438, 0xC98A4B); r.draw(show, mesher, c, true);
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); im.setRGB(0, 0, w, h, r.half(), 0, w);
        ImageIO.write(im, "png", dir.resolve("close.png").toFile());
        // mesh speed, warmed up
        Rect rc = show.rect(); long best = Long.MAX_VALUE; int[] n = {0};
        for (int k = 0; k < 12; k++) { n[0] = 0; long t0 = System.nanoTime(); for (int cz = rc.z(); cz < rc.z() + rc.h(); cz++) for (int cx = rc.x(); cx < rc.x() + rc.w(); cx++) n[0] += mesher.tile(show, cx, cz, false, (g, x, y, z, sy, q, s) -> { }); best = Math.min(best, System.nanoTime() - t0); }
        System.out.printf("     meshing the whole site: %d quads in %.1f ms%n", n[0], best / 1e6);
        // gif
        show.seek(0); Path gif = dir.resolve("test.gif"); long t0 = System.nanoTime(); int shots = 60;
        try (Gif g = new Gif(new BufferedOutputStream(Files.newOutputStream(gif)), 512, 320, 8)) {
            c = new Camera(); c.follow(show, 1, true); Raster rr = new Raster(1024, 640, book);
            for (int k = 0; k < shots; k++) { for (int q = 0; q < 4; q++) show.advance(show.length() / shots / 4, 1); c.yaw += 0.02F; c.follow(show, 0.08F, false); rr.clear(0x1E2A33, 0x6F8790); rr.draw(show, mesher, c, true); g.add(rr.half(), k == shots - 1 ? 300 : 0); }
        }
        System.out.printf("     gif: %d pictures, %d bytes, %.1f s including drawing%n", shots, Files.size(gif), (System.nanoTime() - t0) / 1e9);
    }
}
