package works.halden.replay.core;

/** One kind of block in a replay: its name with the properties that change its looks, a plain colour as a fallback, and what sort of thing it is. */
public record Pal(String key, int rgb, int flags) {
    /** Dirt, stone, sand: scanning stops here. */
    public static final int GROUND = 1;
    /** Not made by anybody: leaves, flowers, water. */
    public static final int NATURAL = 2;
    public static final int LEAVES = 4;
    public static final int FLUID = 8;

    public boolean built() {
        return (flags & (GROUND | NATURAL)) == 0;
    }
}
