package works.halden.replay.core;

/** A chunk position packed into a long, the same way everywhere. */
public final class Tile {
    private Tile() {
    }

    public static long key(int cx, int cz) {
        return (long) cx << 32 | cz & 0xFFFFFFFFL;
    }

    public static int x(long key) {
        return (int) (key >> 32);
    }

    public static int z(long key) {
        return (int) key;
    }
}
