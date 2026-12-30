package works.halden.replay.core;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Arrays;

/** Everything that changed since the frame before: whole columns, by chunk and by place in the chunk (z * 16 + x). */
public final class Frame {
    public final long play;
    public final long day;
    /** Minutes since 1970, for the date. */
    public final long date;
    public final Rect rect;
    /** How much of the change was somebody's work. Sets how long the frame is shown. */
    public final int weight;
    public final Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> tiles;

    public Frame(long play, long day, long date, Rect rect, int weight, Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> tiles) {
        this.play = play;
        this.day = day;
        this.date = date;
        this.rect = rect;
        this.weight = weight;
        this.tiles = tiles;
    }

    public int columns() {
        int n = 0;
        for (Int2ObjectOpenHashMap<int[]> t : tiles.values()) n += t.size();
        return n;
    }

    byte[] write() {
        Buf b = new Buf();
        b.num(play);
        b.num(Math.max(0, day));
        b.num(date);
        rect.write(b);
        b.num(weight);
        writeTiles(b, tiles);
        return b.bytes();
    }

    static Frame read(Buf b) {
        return new Frame(b.num(), b.num(), b.num(), Rect.read(b), b.count(Integer.MAX_VALUE), readTiles(b));
    }

    static void writeTiles(Buf b, Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> tiles) {
        b.num(tiles.size());
        int[] last = {64};
        tiles.long2ObjectEntrySet().forEach(e -> {
            Int2ObjectOpenHashMap<int[]> cols = e.getValue();
            b.zig(Tile.x(e.getLongKey()));
            b.zig(Tile.z(e.getLongKey()));
            b.num(cols.size());
            int[] at = cols.keySet().toIntArray();
            Arrays.sort(at);
            int prev = -1;
            if (at.length < 256) for (int i : at) {
                b.num(i - prev - 1);
                prev = i;
            }
            for (int i : at) Column.write(b, cols.get(i), last);
        });
    }

    static Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> readTiles(Buf b) {
        int n = b.count(100_000);
        Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> tiles = new Long2ObjectLinkedOpenHashMap<>(n);
        int[] last = {64};
        for (int t = 0; t < n; t++) {
            long key = Tile.key((int) b.zig(), (int) b.zig());
            int m = b.count(256), prev = -1;
            int[] at = new int[m];
            for (int i = 0; i < m; i++) {
                at[i] = m == 256 ? i : prev + 1 + b.count(255);
                prev = at[i];
                if (prev > 255) throw new IllegalStateException("column out of range");
            }
            Int2ObjectOpenHashMap<int[]> cols = new Int2ObjectOpenHashMap<>(m);
            for (int i : at) cols.put(i, Column.read(b, last));
            tiles.put(key, cols);
        }
        return tiles;
    }

    /** This frame and the one after it as one. */
    Frame merge(Frame next) {
        Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> all = new Long2ObjectLinkedOpenHashMap<>(tiles);
        next.tiles.long2ObjectEntrySet().forEach(e -> {
            Int2ObjectOpenHashMap<int[]> old = all.get(e.getLongKey());
            if (old == null) all.put(e.getLongKey(), e.getValue());
            else {
                Int2ObjectOpenHashMap<int[]> both = new Int2ObjectOpenHashMap<>(old);
                for (Int2ObjectMap.Entry<int[]> c : e.getValue().int2ObjectEntrySet()) both.put(c.getIntKey(), c.getValue());
                all.put(e.getLongKey(), both);
            }
        });
        return new Frame(next.play, next.day, next.date, next.rect, weight + next.weight, all);
    }
}
