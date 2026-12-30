package works.halden.replay.core;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The recorder's memory: how the site looks now, what has changed since the last frame, and what still has to be written down. */
public final class Site {
    public final BaseFinder base = new BaseFinder();
    private final List<Pal> palette = new ArrayList<>();
    private final Object2IntOpenHashMap<String> index = new Object2IntOpenHashMap<>();
    private int saved;
    private final Long2ObjectOpenHashMap<int[][]> now = new Long2ObjectOpenHashMap<>();
    /** Columns that differ from the last frame, with what they were in it. */
    private final Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> before = new Long2ObjectLinkedOpenHashMap<>();
    private final Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> fresh = new Long2ObjectLinkedOpenHashMap<>();
    private int pending;

    public Site() {
    }

    /** Carries on from a saved replay. */
    public Site(Tape tape) {
        for (Pal p : tape.palette) pal(p.key(), p.rgb(), p.flags());
        saved = palette.size();
        tape.ground.long2ObjectEntrySet().forEach(e -> put(e.getLongKey(), e.getValue()));
        for (Frame f : tape.frames) f.tiles.long2ObjectEntrySet().forEach(e -> put(e.getLongKey(), e.getValue()));
    }

    private void put(long key, Int2ObjectOpenHashMap<int[]> cols) {
        int[][] t = now.get(key);
        if (t == null) {
            t = new int[256][];
            Arrays.fill(t, Column.VOID);
            now.put(key, t);
        }
        for (Int2ObjectMap.Entry<int[]> c : cols.int2ObjectEntrySet()) t[c.getIntKey()] = c.getValue();
    }

    public int pal(String key, int rgb, int flags) {
        int i = index.getInt(key);
        if (i == 0) {
            palette.add(new Pal(key, rgb, flags));
            i = palette.size();
            index.put(key, i);
        }
        return i;
    }

    public int flags(int pal) {
        return pal == 0 || pal > palette.size() ? 0 : palette.get(pal - 1).flags();
    }

    public Pal pal(int i) {
        return palette.get(i - 1);
    }

    public List<Pal> palette() {
        return List.copyOf(palette);
    }

    public boolean knows(int cx, int cz) {
        return now.containsKey(Tile.key(cx, cz));
    }

    /** The first complete look at a chunk. */
    public void ground(int cx, int cz, int[][] cols) {
        long k = Tile.key(cx, cz);
        now.put(k, cols);
        Int2ObjectOpenHashMap<int[]> m = new Int2ObjectOpenHashMap<>(256);
        for (int i = 0; i < 256; i++) m.put(i, cols[i]);
        fresh.put(k, m);
    }

    /** A later look at one column of a known chunk. Returns the new palette numbers that somebody built, or null if nothing was. */
    public int[] look(int cx, int cz, int i, int[] c) {
        long k = Tile.key(cx, cz);
        int[][] t = now.get(k);
        int[] old = t[i];
        if (Arrays.equals(old, c)) return null;
        t[i] = c;
        int work = work(old, c);
        if (work > 0) base.add(cx, cz, 1);
        Int2ObjectOpenHashMap<int[]> b = before.get(k);
        if (b == null) before.put(k, b = new Int2ObjectOpenHashMap<>());
        int[] was = b.putIfAbsent(i, old);
        if (was == null) {
            was = old;
            pending += work(was, c);
        } else {
            pending += work(was, c) - work(was, old);
            if (Arrays.equals(was, c)) b.remove(i);
        }
        if (work == 0) return null;
        int[] seen = new int[c.length / 2];
        int n = 0;
        for (int r = 0; r < c.length; r += 2) if ((flags(c[r + 1]) & (Pal.GROUND | Pal.NATURAL)) == 0 && Column.at(old, Column.top(c[r])) != c[r + 1]) seen[n++] = c[r + 1];
        return Arrays.copyOf(seen, n);
    }

    /** How many blocks differ between two versions of a column. Digging and terraforming count for a little, nature for nothing. */
    private int work(int[] a, int[] b) {
        int built = count(a, b, 0) + count(b, a, 0);
        if (built > 0) return Math.min(8, built);
        return Column.floor(a) != Column.floor(b) ? 1 : 0;
    }

    private int count(int[] a, int[] b, int n) {
        for (int r = 0; r < b.length && n < 8; r += 2) {
            int low = Column.bottom(b[r]), p = b[r + 1];
            if ((flags(p) & (Pal.GROUND | Pal.NATURAL)) != 0) continue;
            int top = Column.top(b[r]);
            for (int y = top; y >= Math.max(low, top - 8); y--) if (Column.at(a, y) != p) n++;
        }
        return n;
    }

    /** How much work is waiting for the next frame. */
    public int pending() {
        return Math.max(0, pending);
    }

    public boolean changed() {
        for (Int2ObjectOpenHashMap<int[]> m : before.values()) if (!m.isEmpty()) return true;
        return false;
    }

    public int freshTiles() {
        return fresh.size();
    }

    /** The changes as a frame, or null. Taking it starts the next one; not taking it leaves everything as it was. */
    public Frame frame(long play, long day, long date, boolean take) {
        if (base.rect == null || !changed() && take) return null;
        Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> tiles = new Long2ObjectLinkedOpenHashMap<>();
        before.long2ObjectEntrySet().forEach(e -> {
            if (e.getValue().isEmpty()) return;
            int[][] t = now.get(e.getLongKey());
            Int2ObjectOpenHashMap<int[]> m = new Int2ObjectOpenHashMap<>(e.getValue().size());
            for (int i : e.getValue().keySet()) m.put(i, t[i]);
            tiles.put(e.getLongKey(), m);
        });
        Frame f = new Frame(play, day, date, base.rect, pending(), tiles);
        if (take) {
            before.clear();
            pending = 0;
        }
        return f;
    }

    /** Palette entries nobody has saved yet. They are saved after this. */
    public List<Pal> takePalette() {
        List<Pal> l = List.copyOf(palette.subList(saved, palette.size()));
        saved = palette.size();
        return l;
    }

    public Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> takeGround() {
        Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> g = new Long2ObjectLinkedOpenHashMap<>(fresh);
        fresh.clear();
        return g;
    }
}
