package works.halden.replay.core;

/** Turns one chunk of a show into quads: only faces that can be seen from above, with soft corners and one sun. */
public final class Mesher {
    public interface Sink {
        /** Adds a quad at a place in the world. sy squashes it from the top. s: brightness of each corner. */
        void quad(boolean glass, float x, float y, float z, float sy, Shape.Quad q, float[] s);
    }

    private static final float[] SIDE = {0.5F, 1F, 0.76F, 0.86F, 0.62F, 0.72F};
    private static final float[] CORNER = {1F, 0.84F, 0.72F, 0.6F};
    private static final int[] DX = {0, 0, 0, 0, -1, 1}, DZ = {0, 0, -1, 1, 0, 0};
    private static final float SUN_X = 0.6F, SUN_Z = 0.4F, SHADE = 0.66F;
    private static final int SUN_STEPS = 14;

    private final Shape.Book book;
    private final float[] s = new float[4];
    private int quads;

    public Mesher(Shape.Book book) {
        this.book = book;
    }

    /** Returns the number of quads. In lite mode detailed models lose their smallest faces. */
    public int tile(Show show, int cx, int cz, boolean lite, Sink out) {
        quads = 0;
        if (show.rect == null || !show.rect.has(cx, cz)) return 0;
        for (int z = cz * 16; z < cz * 16 + 16; z++) for (int x = cx * 16; x < cx * 16 + 16; x++) {
            int[] c = show.column(x, z);
            if (c == null) continue;
            int[][] n = {null, null, show.column(x, z - 1), show.column(x, z + 1), show.column(x - 1, z), show.column(x + 1, z)};
            for (int r = 0; r < c.length; r += 2) {
                int pal = c[r + 1], top = Column.top(c[r]), low = Math.max(show.base, Column.bottom(c[r]));
                if (top < low) break;
                Shape shape = book.of(pal);
                int walls = low;
                if (shape.solid || shape.cube) {
                    // the ground next door hides everything below its own top
                    int hide = Integer.MAX_VALUE;
                    for (int d = 2; d < 6; d++) hide = Math.min(hide, floorOf(n[d]));
                    walls = Math.max(low, hide + 1);
                    if (walls > top) walls = top;   // the top block may still show its top
                }
                for (int y = top; y >= walls; y--) block(show, x, y, z, pal, shape, n, lite, out);
            }
        }
        return quads;
    }

    private int floorOf(int[] c) {
        if (c == null || c.length == 0) return Column.DEEP;
        return book.of(c[c.length - 1]).solid ? Column.floor(c) : Column.DEEP;
    }

    private void block(Show show, int x, int y, int z, int pal, Shape shape, int[][] n, boolean lite, Sink out) {
        if (!show.hidden.isEmpty() && show.hidden.contains(Show.pack(x, y, z))) return;
        boolean lit = shape.glow;
        float sun = -1, sy = 1;
        int above = show(show, x, y + 1, z);
        if (shape.fluid && above != pal) sy = 0.875F;
        if (above == 0 || !hides(shape, pal, above) || sy < 1) {
            sun = sun(show, x, y, z, 0.5F, 1.02F, 0.5F);
            for (Shape.Quad q : shape.sides[Shape.UP]) {
                for (int i = 0; i < 4; i++) {
                    if (lit) s[i] = 1.12F;
                    else if (!shape.solid) s[i] = sun;
                    else {
                        int ox = q.p()[i * 3] > 0.5F ? 1 : -1, oz = q.p()[i * 3 + 2] > 0.5F ? 1 : -1;
                        boolean a = solid(show, x + ox, y + 1, z), b = solid(show, x, y + 1, z + oz);
                        s[i] = sun * CORNER[a && b ? 3 : (a ? 1 : 0) + (b ? 1 : 0) + (solid(show, x + ox, y + 1, z + oz) ? 1 : 0)];
                    }
                }
                add(out, shape.glass, x, y, z, sy, q);
            }
        }
        for (int d = 2; d < 6; d++) {
            if (shape.sides[d].length == 0) continue;
            int beside = n[d] == null ? 0 : hiddenAt(show, x + DX[d], Column.at(n[d], y), y, z + DZ[d]);
            if (beside != 0 && hides(shape, pal, beside)) continue;
            float light = SIDE[d];
            // the cut edge of the model fades into the dark
            if (n[d] == null && y < show.surface) light *= 1 - 0.55F * Math.min(1, (show.surface - y) / (float) Math.max(1, show.surface - show.base));
            if (lit) light = 1.05F;
            else if (d == Shape.EAST || d == Shape.SOUTH) light *= sun(show, x + DX[d], y, z + DZ[d], 0.5F, 0.5F, 0.5F);
            boolean foot = !lit && n[d] != null && solid(show, x + DX[d], y - 1, z + DZ[d]);
            for (Shape.Quad q : shape.sides[d]) {
                for (int i = 0; i < 4; i++) s[i] = foot && q.p()[i * 3 + 1] < 0.5F ? light * 0.72F : light;
                add(out, shape.glass, x, y, z, sy, q);
            }
        }
        if (shape.free.length > 0) {
            if (above != 0 && book.of(above).solid && buried(show, x, y, z)) return;
            if (sun < 0) sun = sun(show, x, y, z, 0.5F, 0.9F, 0.5F);
            free(shape, x, y, z, 1, sun, lite, out);
        }
    }

    private void free(Shape shape, float x, float y, float z, float size, float sun, boolean lite, Sink out) {
        int m = lite ? Math.min(10, shape.free.length) : shape.free.length;
        for (int k = 0; k < m; k++) {
            Shape.Quad q = shape.free[k];
            float light = shape.glow ? 1.1F : q.dir() < 0 ? sun : SIDE[q.dir()] * sun;
            s[0] = s[1] = s[2] = s[3] = light;
            add(out, shape.glass, x, y, z, 1, q);
        }
    }

    /** A block that is still popping in: all of it, unlit by its neighbours. The caller sizes it. */
    public int loose(Show show, Show.Popping p, Sink out) {
        quads = 0;
        Shape shape = book.of(p.pal);
        float sun = sun(show, p.x, p.y, p.z, 0.5F, 1.02F, 0.5F);
        for (int d = 1; d < 6; d++) for (Shape.Quad q : shape.sides[d]) {
            s[0] = s[1] = s[2] = s[3] = shape.glow ? 1.1F : SIDE[d] * (d == 1 ? sun : 1);
            add(out, shape.glass, p.x, p.y, p.z, 1, q);
        }
        free(shape, p.x, p.y, p.z, 1, sun, true, out);
        return quads;
    }

    private void add(Sink out, boolean glass, float x, float y, float z, float sy, Shape.Quad q) {
        out.quad(glass, x, y, z, sy, q, s);
        quads++;
    }

    private boolean hides(Shape me, int pal, int other) {
        return book.of(other).solid || me.cube && other == pal || me.fluid && book.of(other).fluid;
    }

    private boolean buried(Show show, int x, int y, int z) {
        for (int d = 2; d < 6; d++) if (!solid(show, x + DX[d], y, z + DZ[d])) return false;
        return true;
    }

    private static int hiddenAt(Show show, int x, int pal, int y, int z) {
        return pal != 0 && !show.hidden.isEmpty() && show.hidden.contains(Show.pack(x, y, z)) ? 0 : pal;
    }

    private static int show(Show show, int x, int y, int z) {
        int[] c = show.column(x, z);
        return c == null ? 0 : hiddenAt(show, x, Column.at(c, y), y, z);
    }

    private boolean solid(Show show, int x, int y, int z) {
        int p = show(show, x, y, z);
        return p != 0 && book.of(p).solid;
    }

    /** 1 in the sun, less in the shade of something solid or leafy. */
    private float sun(Show show, int x, int y, int z, float fx, float fy, float fz) {
        float px = x + fx, py = y + fy, pz = z + fz;
        for (int i = 0; i < SUN_STEPS; i++) {
            px += SUN_X;
            py += 1;
            pz += SUN_Z;
            int[] c = show.column((int) Math.floor(px), (int) Math.floor(pz));
            if (c == null || c.length == 0) return 1;
            int cy = (int) Math.floor(py);
            if (cy > Column.top(c[0])) continue;
            int p = hiddenAt(show, (int) Math.floor(px), Column.at(c, cy), cy, (int) Math.floor(pz));
            if (p == 0) continue;
            Shape q = book.of(p);
            if (q.solid || q.cube && !q.glass) return SHADE;
        }
        return 1;
    }
}
