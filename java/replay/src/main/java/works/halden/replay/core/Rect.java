package works.halden.replay.core;

/** An area in chunks. */
public record Rect(int x, int z, int w, int h) {
    public boolean has(int cx, int cz) {
        return cx >= x && cz >= z && cx < x + w && cz < z + h;
    }

    public double midX() {
        return x + w / 2.0;
    }

    public double midZ() {
        return z + h / 2.0;
    }

    public Rect union(Rect o) {
        int x0 = Math.min(x, o.x), z0 = Math.min(z, o.z);
        return new Rect(x0, z0, Math.max(x + w, o.x + o.w) - x0, Math.max(z + h, o.z + o.h) - z0);
    }

    public boolean touches(Rect o) {
        return x < o.x + o.w && o.x < x + w && z < o.z + o.h && o.z < z + h;
    }

    void write(Buf b) {
        b.zig(x);
        b.zig(z);
        b.num(w);
        b.num(h);
    }

    static Rect read(Buf b) {
        return new Rect((int) b.zig(), (int) b.zig(), b.count(64), b.count(64));
    }
}
