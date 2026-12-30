package works.halden.replay.core;

import it.unimi.dsi.fastutil.longs.Long2FloatMap;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import java.util.ArrayList;
import java.util.List;

/**
 * Works out where the factory is from how much has been built in each chunk. The area is 8 to 12 chunks a side:
 * it grows as the factory does, never shrinks, and only moves when somewhere else has clearly become the bigger site.
 */
public final class BaseFinder {
    public static final int MIN = 8, MAX = 12;
    private static final float CAP = 160, SITE = 3;

    private final Long2FloatOpenHashMap heat = new Long2FloatOpenHashMap();
    public Rect rect;

    public void add(int cx, int cz, float work) {
        long k = Tile.key(cx, cz);
        heat.put(k, Math.min(CAP, heat.get(k) + work));
    }

    public float at(int cx, int cz) {
        return heat.get(Tile.key(cx, cz));
    }

    public boolean cold() {
        for (float f : heat.values()) if (f >= SITE) return false;
        return true;
    }

    /** Looks again. Returns true if the area changed. With nothing built yet it stays around the given chunk. */
    public boolean look(int homeX, int homeZ) {
        List<long[]> hot = new ArrayList<>();
        for (Long2FloatMap.Entry e : heat.long2FloatEntrySet()) if (e.getFloatValue() >= SITE) hot.add(new long[] {e.getLongKey(), (long) (e.getFloatValue() * 100)});
        if (hot.isEmpty()) {
            if (rect != null) return false;
            rect = new Rect(homeX - MIN / 2, homeZ - MIN / 2, MIN, MIN);
            return true;
        }
        if (hot.size() > 160) {
            hot.sort((a, b) -> Long.compare(b[1], a[1]));
            hot = hot.subList(0, 160);
        }
        long[] best = null;
        double bestScore = 0, here = 0;
        for (long[] a : hot) {
            double s = 0;
            for (long[] b : hot) if (Math.abs(Tile.x(a[0]) - Tile.x(b[0])) <= 5 && Math.abs(Tile.z(a[0]) - Tile.z(b[0])) <= 5) s += b[1] / 100.0;
            if (s > bestScore) {
                bestScore = s;
                best = a;
            }
            if (rect != null && rect.has(Tile.x(a[0]), Tile.z(a[0]))) here += a[1] / 100.0;
        }
        boolean stay = rect != null && here > 0 && bestScore <= here * 1.5 + 10;
        // the middle of the work
        double sx = 0, sz = 0, sw = 0;
        for (long[] a : hot) {
            int x = Tile.x(a[0]), z = Tile.z(a[0]);
            if (stay ? !rect.has(x, z) && !near(rect, x, z) : Math.abs(x - Tile.x(best[0])) > 5 || Math.abs(z - Tile.z(best[0])) > 5) continue;
            sx += (x + 0.5) * a[1];
            sz += (z + 0.5) * a[1];
            sw += a[1];
        }
        double mx = sx / sw, mz = sz / sw;
        int x0 = Integer.MAX_VALUE, z0 = x0, x1 = Integer.MIN_VALUE, z1 = x1;
        for (long[] a : hot) {
            int x = Tile.x(a[0]), z = Tile.z(a[0]);
            if (Math.abs(x + 0.5 - mx) > 6.5 || Math.abs(z + 0.5 - mz) > 6.5) continue;
            x0 = Math.min(x0, x);
            x1 = Math.max(x1, x);
            z0 = Math.min(z0, z);
            z1 = Math.max(z1, z);
        }
        if (x0 > x1) return false;
        int[] xs = fit(x0, x1, mx), zs = fit(z0, z1, mz);
        Rect next = new Rect(xs[0], zs[0], xs[1], zs[1]);
        if (stay) {
            Rect both = rect.union(next);
            if (both.w() <= MAX && both.h() <= MAX) next = both;
            else if (x0 > rect.x() && z0 > rect.z() && x1 < rect.x() + rect.w() - 1 && z1 < rect.z() + rect.h() - 1) next = rect;
        }
        if (next.equals(rect)) return false;
        rect = next;
        return true;
    }

    private static boolean near(Rect r, int x, int z) {
        return x >= r.x() - 2 && z >= r.z() - 2 && x < r.x() + r.w() + 2 && z < r.z() + r.h() + 2;
    }

    /** The work and two chunks of view around it, between the smallest and the largest size. */
    private static int[] fit(int lo, int hi, double mid) {
        int n = hi - lo + 5;
        if (n > MAX) {
            int at = (int) Math.round(mid - MAX / 2.0);
            return new int[] {Math.max(lo - 2, Math.min(at, hi + 3 - MAX)), MAX};
        }
        if (n >= MIN) return new int[] {lo - 2, n};
        return new int[] {lo - 2 - (MIN - n) / 2, MIN};
    }

    public void write(Buf b) {
        b.u8(rect == null ? 0 : 1);
        if (rect != null) rect.write(b);
        b.num(heat.size());
        for (Long2FloatMap.Entry e : heat.long2FloatEntrySet()) {
            b.zig(Tile.x(e.getLongKey()));
            b.zig(Tile.z(e.getLongKey()));
            b.num((long) (e.getFloatValue() * 10));
        }
    }

    public void read(Buf b) {
        rect = b.u8() == 1 ? Rect.read(b) : null;
        int n = b.count(1 << 20);
        for (int i = 0; i < n; i++) heat.put(Tile.key((int) b.zig(), (int) b.zig()), b.num() / 10F);
    }
}
