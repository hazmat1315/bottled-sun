package works.halden.replay.core;

import java.util.Arrays;

/**
 * One column of the world as seen from outside: runs of equal blocks from the top down, two ints each
 * (top << 16 | bottom, palette number). The last run goes down for ever. An empty array is the void.
 */
public final class Column {
    public static final int[] VOID = new int[0];
    public static final int DEEP = Short.MIN_VALUE;
    private static final int MAX_RUNS = 12;
    private static final int GROUND_DEPTH = 5;
    private static final int MAX_DEPTH = 220;

    private Column() {
    }

    /** What the scanner needs to know about a column. Palette number 0 is air. */
    public interface Source {
        int at(int y);

        int flags(int pal);
    }

    public static int top(int run) {
        return run >> 16;
    }

    public static int bottom(int run) {
        return (short) run;
    }

    public static int run(int top, int bottom) {
        return top << 16 | bottom & 0xFFFF;
    }

    /** Reads down from the top until five blocks into real ground. A thin stone roof does not count as ground. */
    public static int[] scan(Source s, int top, int minY, int[] work) {
        int n = 0, cur = 0, ground = Integer.MAX_VALUE, stop = Math.max(minY, top - MAX_DEPTH);
        for (int y = top; y >= stop; y--) {
            int p = s.at(y);
            if (p == 0) {
                if (ground != Integer.MAX_VALUE) {
                    if (ground - y >= 3) break;
                    ground = Integer.MAX_VALUE;
                }
                cur = 0;
                continue;
            }
            if (p == cur) work[n - 2] = run(top(work[n - 2]), y);
            else {
                if (n == MAX_RUNS * 2) {   // a very busy column: forget something in the middle
                    System.arraycopy(work, 18, work, 16, n - 18);
                    n -= 2;
                }
                work[n] = run(y, y);
                work[n + 1] = p;
                n += 2;
                cur = p;
            }
            if ((s.flags(p) & Pal.GROUND) != 0) {
                if (ground == Integer.MAX_VALUE) ground = y;
            }
            if (ground != Integer.MAX_VALUE && ground - y >= GROUND_DEPTH) break;
        }
        if (n == 0) return VOID;
        work[n - 2] = run(top(work[n - 2]), DEEP);
        return Arrays.copyOf(work, n);
    }

    public static int[] workspace() {
        return new int[MAX_RUNS * 2];
    }

    /** The palette number at a height, 0 for air. */
    public static int at(int[] c, int y) {
        for (int i = 0; i < c.length; i += 2) {
            int r = c[i];
            if (y > r >> 16) return 0;
            if (y >= (short) r) return c[i + 1];
        }
        return 0;
    }

    /** Top of the run that goes down for ever, or DEEP for the void. */
    public static int floor(int[] c) {
        return c.length == 0 ? DEEP : c[c.length - 2] >> 16;
    }

    static void write(Buf b, int[] c, int[] lastTop) {
        b.num(c.length / 2);
        int y = lastTop[0];
        for (int i = 0; i < c.length; i += 2) {
            int t = top(c[i]);
            if (i == 0) {
                b.zig(t - y);
                lastTop[0] = t;
            } else b.num(y - t);
            b.num(c[i + 1]);
            if (i < c.length - 2) {
                int low = bottom(c[i]);
                b.num(t - low);
                y = low - 1;
            }
        }
    }

    static int[] read(Buf b, int[] lastTop) {
        int n = b.count(64);
        if (n == 0) return VOID;
        int[] c = new int[n * 2];
        int y = lastTop[0];
        for (int i = 0; i < c.length; i += 2) {
            int t = i == 0 ? y + (int) b.zig() : y - (int) b.num();
            if (i == 0) lastTop[0] = t;
            c[i + 1] = (int) b.num();
            int low = DEEP;
            if (i < c.length - 2) {
                low = t - (int) b.num();
                y = low - 1;
            }
            c[i] = run(t, low);
        }
        return c;
    }
}
