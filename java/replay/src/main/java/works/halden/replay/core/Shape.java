package works.halden.replay.core;

/** What one kind of block looks like: quads that vanish against a solid neighbour, by side, and quads that never do. */
public final class Shape {
    public static final int DOWN = 0, UP = 1, NORTH = 2, SOUTH = 3, WEST = 4, EAST = 5;
    static final Quad[] NONE = new Quad[0];

    /** p: four corners, x y z each, in blocks. uv: four corners. dir: the side it faces, for the light. */
    public record Quad(float[] p, float[] uv, int rgb, int dir) {
        public float area() {
            float ax = p[3] - p[0], ay = p[4] - p[1], az = p[5] - p[2], bx = p[9] - p[0], by = p[10] - p[1], bz = p[11] - p[2];
            float x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx;
            return (float) Math.sqrt(x * x + y * y + z * z);
        }
    }

    public final Quad[][] sides = {NONE, NONE, NONE, NONE, NONE, NONE};
    public Quad[] free = NONE;
    /** A full cube you cannot see through. */
    public boolean solid;
    /** A full cube that hides faces against its own kind: glass, leaves, water. */
    public boolean cube;
    public boolean glass;
    public boolean glow;
    public boolean fluid;

    public interface Book {
        Shape of(int pal);

        int flags(int pal);
    }
}
