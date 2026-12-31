package works.halden.replay.core;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A replay being played: the state of the world at one moment, in both directions, and the blocks that are just popping in. */
public final class Show {
    private static final int MAX_POPS = 900;
    private static final float POP = 0.45F;

    private record Step(long[] tile, int[] at, int[][] neu, int[][] old) {
    }

    /** A block on its way in. */
    public static final class Popping {
        public final int x, y, z, pal;
        final float start;
        private final long key;

        Popping(int x, int y, int z, int pal, float start) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.pal = pal;
            this.start = start;
            this.key = pack(x, y, z);
        }
    }

    public final Tape tape;
    public final int first;
    private final Shape.Book book;
    private final Step[] steps;
    /** When each frame begins, in seconds at normal speed. One more at the end. */
    private final float[] begins;
    private final int[] blocks;
    /** Where the building is after each frame, and how wide: x, z, width. Width 0 means there is none to speak of. */
    private final float[][] focus;
    private final Long2ObjectOpenHashMap<int[][]> tiles = new Long2ObjectOpenHashMap<>();
    /** Number of frames applied. */
    private int at;
    private float time;
    private boolean roofless;

    Rect rect;
    int[][] grid = new int[0][];
    int gx, gz, gw, gd;
    /** The bottom of the diorama, and roughly where its surface is. */
    public int base, surface;
    private boolean moved;
    private float clock;
    private final List<Popping> pops = new ArrayList<>();
    final LongOpenHashSet hidden = new LongOpenHashSet();
    public final LongLinkedOpenHashSet dirty = new LongLinkedOpenHashSet();

    public Show(Tape tape, Shape.Book book) {
        this.tape = tape;
        this.book = book;
        first = tape.firstUseful();
        tape.ground.long2ObjectEntrySet().forEach(e -> {
            int[][] t = new int[256][];
            Arrays.fill(t, Column.VOID);
            for (Int2ObjectMap.Entry<int[]> c : e.getValue().int2ObjectEntrySet()) t[c.getIntKey()] = c.getValue();
            tiles.put(e.getLongKey(), t);
        });
        int n = tape.frames.size();
        steps = new Step[n];
        blocks = new int[n + 1];
        double[] sum = new double[5];   // blocks, x, z, x squared, z squared
        for (var e : tiles.long2ObjectEntrySet()) for (int i = 0; i < 256; i++) {
            int b = built(e.getValue()[i]);
            blocks[0] += b;
            if (b > 0) weigh(sum, e.getLongKey(), i, b);
        }
        focus = new float[n + 1][];
        focus[0] = focus(sum);
        // run it once to learn what each frame replaced
        for (int i = 0; i < n; i++) {
            Frame f = tape.frames.get(i);
            int m = f.columns(), k = 0;
            long[] key = new long[m];
            int[] pos = new int[m];
            int[][] neu = new int[m][], old = new int[m][];
            blocks[i + 1] = blocks[i];
            if (i > 0 && !f.rect.touches(tape.frames.get(i - 1).rect)) java.util.Arrays.fill(sum, 0);
            for (var e : f.tiles.long2ObjectEntrySet()) {
                int[][] t = tiles.get(e.getLongKey());
                if (t == null) {
                    t = new int[256][];
                    Arrays.fill(t, Column.VOID);
                    tiles.put(e.getLongKey(), t);
                }
                for (Int2ObjectMap.Entry<int[]> c : e.getValue().int2ObjectEntrySet()) {
                    int[] was = t[c.getIntKey()], is = c.getValue();
                    if (Arrays.equals(was, is)) continue;
                    key[k] = e.getLongKey();
                    pos[k] = c.getIntKey();
                    neu[k] = is;
                    old[k++] = was;
                    t[c.getIntKey()] = is;
                    int more = built(is) - built(was);
                    blocks[i + 1] += more;
                    if (more > 0) weigh(sum, e.getLongKey(), c.getIntKey(), more);
                }
            }
            focus[i + 1] = focus(sum);
            steps[i] = new Step(Arrays.copyOf(key, k), Arrays.copyOf(pos, k), Arrays.copyOf(neu, k), Arrays.copyOf(old, k));
        }
        for (int i = n - 1; i >= 0; i--) swap(steps[i], false);
        begins = new float[n + 1];
        float total = 0;
        for (int i = 0; i < n; i++) {
            begins[i] = total;
            if (i >= first) total += 0.3F + Math.min(1.2F, tape.frames.get(i).weight * 0.004F);
        }
        begins[n] = total;
        float scale = total > 75 ? 75 / total : 1;
        for (int i = 0; i <= n; i++) begins[i] = begins[i] * scale + 0.8F;   // a moment of quiet grass first
        seek(0);
    }

    private static void weigh(double[] sum, long tile, int i, int blocks) {
        double w = Math.min(blocks, 6), x = Tile.x(tile) * 16 + (i & 15) + 0.5, z = Tile.z(tile) * 16 + (i >> 4) + 0.5;
        sum[0] += w;
        sum[1] += w * x;
        sum[2] += w * z;
        sum[3] += w * x * x;
        sum[4] += w * z * z;
    }

    private static float[] focus(double[] s) {
        if (s[0] < 12) return new float[3];
        double x = s[1] / s[0], z = s[2] / s[0], wide = Math.sqrt(Math.max(0, Math.max(s[3] / s[0] - x * x, s[4] / s[0] - z * z)));
        return new float[] {(float) x, (float) z, (float) (wide * 3.2 + 36)};
    }

    /** The part worth looking at now: x, z and width in blocks. */
    public float[] focus() {
        float[] f = focus[at];
        float full = Math.max(rect.w(), rect.h()) * 16, mx = (float) rect.midX() * 16, mz = (float) rect.midZ() * 16;
        if (f[2] == 0 || at <= first || f[2] >= full || !rect.has((int) Math.floor(f[0]) >> 4, (int) Math.floor(f[1]) >> 4)) return new float[] {mx, mz, full};
        // the wider the view, the more it is centred on the whole site
        float k = f[2] / full;
        return new float[] {f[0] + (mx - f[0]) * k * k, f[1] + (mz - f[1]) * k * k, f[2]};
    }

    private int built(int[] c) {
        int n = 0;
        for (int r = 0; r < c.length - 2; r += 2) if ((book.flags(c[r + 1]) & (Pal.GROUND | Pal.NATURAL)) == 0) n += Column.top(c[r]) - Column.bottom(c[r]) + 1;
        return n;
    }

    private void swap(Step s, boolean forward) {
        if (forward) for (int i = 0; i < s.tile.length; i++) tiles.get(s.tile[i])[s.at[i]] = s.neu[i];
        else for (int i = s.tile.length - 1; i >= 0; i--) tiles.get(s.tile[i])[s.at[i]] = s.old[i];
    }

    /** Seconds from start to finish at normal speed. */
    public float length() {
        return begins[begins.length - 1] + 1.2F;
    }

    public float time() {
        return time;
    }

    public boolean over() {
        return time >= length();
    }

    /** The frame on show, or -1 before the first. */
    public int frame() {
        return at - 1;
    }

    /** Blocks somebody placed that can be seen now. */
    public int blocks() {
        return blocks[at];
    }

    /** Built blocks after a number of frames. */
    public int blocksAt(int frames) {
        return blocks[frames];
    }

    public Rect rect() {
        return rect;
    }

    public float beginOf(long play) {
        if (tape.frames.isEmpty() || play < tape.frames.get(first).play) return 0.2F;
        for (int i = first; i < tape.frames.size(); i++) if (tape.frames.get(i).play >= play) return begins[i];
        return begins[begins.length - 1];
    }

    /** Ticks played at this moment, gliding between frames. */
    public double play() {
        return glide(true);
    }

    public double day() {
        return glide(false);
    }

    private double glide(boolean play) {
        int n = tape.frames.size();
        if (n == 0) return 0;
        int i = Math.max(first, Math.min(at, n - 1));
        Frame b = tape.frames.get(i), a = tape.frames.get(Math.max(first, i - 1));
        double t = i == first || at >= n ? 1 : Math.max(0, Math.min(1, (time - begins[i - 1]) / Math.max(0.01, begins[i] - begins[i - 1])));
        return play ? a.play + (b.play - a.play) * t : a.day + (b.day - a.day) * t;
    }

    /** Lets time pass. Frames that begin pop their blocks in. */
    public void advance(float seconds, float speed) {
        clock += seconds;
        time = Math.min(length(), time + seconds * speed);
        int before = at;
        while (at < steps.length && begins[at] <= time) {
            float hold = (at + 1 < begins.length ? begins[at + 1] - begins[at] : 1) / speed;
            step(at++, hold);
        }
        if (at != before) area();
        settle();
    }

    /** Jumps to a moment. Nothing pops. */
    public void seek(float to) {
        time = Math.max(0, Math.min(length(), to));
        clearPops();
        while (at < steps.length && (begins[at] <= time || at < first)) {
            swap(steps[at], true);
            mark(steps[at++]);
        }
        while (at > first && begins[at - 1] > time) {
            swap(steps[--at], false);
            mark(steps[at]);
        }
        area();
    }

    public void setRoofless(boolean off) {
        if (roofless == off) return;
        roofless = off;
        clearPops();
        fill();
    }

    public boolean roofless() {
        return roofless;
    }

    private void step(int i, float hold) {
        Step s = steps[i];
        swap(s, true);
        int room = MAX_POPS - pops.size(), from = pops.size();
        for (int k = 0; k < s.tile.length && room > 0 && !roofless; k++) {
            int cx = Tile.x(s.tile[k]), cz = Tile.z(s.tile[k]), x = cx * 16 + (s.at[k] & 15), z = cz * 16 + (s.at[k] >> 4);
            if (rect == null || !rect.has(cx, cz)) continue;
            int[] c = s.neu[k];
            for (int r = 0; r < c.length - 2 && room > 0; r += 2) {
                int p = c[r + 1];
                if ((book.flags(p) & (Pal.GROUND | Pal.FLUID)) != 0) continue;
                for (int y = Column.top(c[r]); y >= Column.bottom(c[r]) && room > 0; y--) {
                    if (Column.at(s.old[k], y) == p) continue;
                    pops.add(new Popping(x, y, z, p, 0));
                    room--;
                }
            }
        }
        // from the ground up, with a little disorder, all landed before the next frame but one
        List<Popping> mine = pops.subList(from, pops.size());
        mine.sort((a, b) -> Float.compare(a.y + (hash(a) & 63) / 20F, b.y + (hash(b) & 63) / 20F));
        float spread = Math.min(1.2F, hold * 0.8F);
        for (int k = 0; k < mine.size(); k++) {
            Popping p = mine.get(k);
            Popping q = new Popping(p.x, p.y, p.z, p.pal, clock + spread * k / mine.size());
            mine.set(k, q);
            hidden.add(q.key);
        }
        mark(s);
    }

    private static int hash(Popping p) {
        return (p.x * 31 + p.y) * 131 + p.z * 17 ^ p.x >> 2;
    }

    private void settle() {
        if (pops.isEmpty()) return;
        // a chunk is redrawn once, when its last block has landed, not once a block
        LongOpenHashSet busy = new LongOpenHashSet();
        for (Popping p : pops) if (clock < p.start + POP) busy.add(Tile.key(p.x >> 4, p.z >> 4));
        pops.removeIf(p -> {
            if (busy.contains(Tile.key(p.x >> 4, p.z >> 4))) return false;
            hidden.remove(p.key);
            mark(p.x, p.z);
            return true;
        });
    }

    private void clearPops() {
        for (Popping p : pops) mark(p.x, p.z);
        pops.clear();
        hidden.clear();
    }

    public List<Popping> pops() {
        return pops;
    }

    /** Size of a popping block now: 0 before its turn, a little over 1 on the bounce, then 1. */
    public float size(Popping p) {
        float t = (clock - p.start) / POP;
        if (t <= 0) return 0;
        if (t >= 1) return 1;
        float u = t - 1;
        return 1 + 2.7F * u * u * u + 1.7F * u * u;
    }

    private void mark(Step s) {
        for (int i = 0; i < s.tile.length; i++) mark(Tile.x(s.tile[i]) * 16 + (s.at[i] & 15), Tile.z(s.tile[i]) * 16 + (s.at[i] >> 4));
    }

    /** The chunks whose picture a column can change: its own, its neighbours at the edge, and those in its shadow. */
    private void mark(int x, int z) {
        int cx = x >> 4, cz = z >> 4;
        dirty.add(Tile.key(cx, cz));
        int x0 = x - 1 >> 4, x1 = x + 1 >> 4, z0 = z - 1 >> 4, z1 = z + 1 >> 4, sx = x - 8 >> 4, sz = z - 5 >> 4;
        if (x0 != cx || z0 != cz) {
            dirty.add(Tile.key(x0, cz));
            dirty.add(Tile.key(cx, z0));
            dirty.add(Tile.key(x0, z0));
        }
        if (x1 != cx) dirty.add(Tile.key(x1, cz));
        if (z1 != cz) dirty.add(Tile.key(cx, z1));
        if (sx != cx || sz != cz) {
            dirty.add(Tile.key(sx, cz));
            dirty.add(Tile.key(cx, sz));
            dirty.add(Tile.key(sx, sz));
        }
    }

    /** True once after the picture moved to a different place, so the camera can cut instead of flying there. */
    public boolean takeMoved() {
        boolean m = moved;
        moved = false;
        return m;
    }

    private void area() {
        Rect r = tape.frames.isEmpty() ? around() : tape.frames.get(Math.max(first, Math.min(at, tape.frames.size()) - 1)).rect;
        if (r.equals(rect)) {
            for (long k : dirty) refresh(k);
            return;
        }
        if (rect == null || !rect.touches(r)) moved = true;
        rect = r;
        fill();
    }

    private Rect around() {
        if (tape.ground.isEmpty()) return new Rect(0, 0, 1, 1);
        Rect r = null;
        for (long k : tape.ground.keySet()) {
            Rect one = new Rect(Tile.x(k), Tile.z(k), 1, 1);
            r = r == null ? one : r.union(one);
        }
        return r;
    }

    private void refresh(long k) {
        int cx = Tile.x(k), cz = Tile.z(k);
        int[][] t = tiles.get(k);
        if (t == null || !rect.has(cx, cz)) return;
        for (int i = 0; i < 256; i++) grid[cell(k, i)] = roofless ? unroof(t[i]) : t[i];
    }

    private void fill() {
        gx = rect.x() * 16;
        gz = rect.z() * 16;
        gw = rect.w() * 16;
        gd = rect.h() * 16;
        grid = new int[gw * gd][];
        int[] tops = new int[gw * gd], floors = new int[gw * gd];
        int n = 0;
        for (int cz = rect.z(); cz < rect.z() + rect.h(); cz++) for (int cx = rect.x(); cx < rect.x() + rect.w(); cx++) {
            long k = Tile.key(cx, cz);
            refresh(k);
            dirty.add(k);
            Int2ObjectMap<int[]> g = tape.ground.get(k);
            if (g != null) for (int[] c : g.values()) if (c.length > 0) {
                floors[n] = Column.floor(c);
                int top = floors[n];
                for (int r = 0; r < c.length; r += 2) if ((book.flags(c[r + 1]) & Pal.FLUID) != 0) {
                    top = Column.top(c[r]);
                    break;
                }
                tops[n++] = top;
            }
        }
        if (n == 0) {
            base = surface = 0;
            return;
        }
        Arrays.sort(tops, 0, n);
        Arrays.sort(floors, 0, n);
        surface = tops[n / 2];
        base = Math.max(floors[n / 40] - 5, surface - 20);
    }

    private int cell(long tile, int i) {
        return (Tile.z(tile) * 16 + (i >> 4) - gz) * gw + Tile.x(tile) * 16 + (i & 15) - gx;
    }

    /** Takes off a built lid of up to three blocks with three or more of air under it. */
    int[] unroof(int[] c) {
        int r = 0;
        while (r < c.length - 2) {
            if ((book.flags(c[r + 1]) & (Pal.GROUND | Pal.NATURAL)) != 0) return c;
            int low = Column.bottom(c[r]);
            if (Column.top(c[0]) - low >= 3) return c;
            r += 2;
            int gap = low - 1 - Column.top(c[r]);
            if (gap >= 3) return Arrays.copyOfRange(c, r, c.length);
            if (gap > 0) return c;
        }
        return c;
    }

    int[] column(int x, int z) {
        int i = x - gx, k = z - gz;
        return i < 0 || k < 0 || i >= gw || k >= gd ? null : grid[k * gw + i];
    }

    static long pack(int x, int y, int z) {
        return (long) (x & 0x3FFFFFF) << 38 | (long) (z & 0x3FFFFFF) << 12 | y & 0xFFF;
    }
}
