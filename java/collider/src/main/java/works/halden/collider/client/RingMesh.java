package works.halden.collider.client;

import works.halden.collider.Kind;
import works.halden.collider.RingShape;

/**
 * The ring as plain numbers, so that it can be drawn into the world, into a Ponder scene and by the preview tool alike.
 * Everything is bent round the circle: a place on the tube is so many blocks along the slot, an angle round the tube
 * (0 is the outside of the ring, a quarter turn is the top) and a distance from the beam. The origin is the middle of the ring.
 */
public final class RingMesh {
    public interface Sink {
        /** Four corners with their own directions, any way round. bright: shines in the dark. */
        void quad(String texture, float[] p, float[] uv, float[] n, int tint, boolean bright);
    }

    private static final double Q = Math.PI / 2;
    /** Half a slot, where two pieces meet, and where the collar starts. */
    private static final double END = RingShape.SLOT / 2, IN = 1.27, R = RingShape.TUBE;
    private static final int WHITE = 0xFFFFFF;
    private static final double GROOVE = Math.toRadians(7);

    private final Sink sink;
    private final RingShape ring;
    private final int bends;
    private int slot;
    private int tint = WHITE;

    public RingMesh(Sink sink, RingShape ring) {
        this.sink = sink;
        this.ring = ring;
        bends = ring.slots <= 32 ? 3 : ring.slots <= 48 ? 2 : 1;
    }

    // ================================================================ the building blocks
    /** along, round, out, and sideways on the skin; into p at i. */
    private void at(double s, double a, double r, double t, float[] p, int i) {
        double th = ring.angle(slot, s), c = Math.cos(th), n = Math.sin(th);
        double out = Math.cos(a) * r - Math.sin(a) * t, up = Math.sin(a) * r + Math.cos(a) * t;
        p[i] = (float) (c * (ring.radius + out));
        p[i + 1] = (float) up;
        p[i + 2] = (float) (n * (ring.radius + out));
    }

    /** A direction: so much along, so much out at that angle. */
    private void way(double s, double a, double along, double out, float[] n, int i) {
        double th = ring.angle(slot, s), c = Math.cos(th), q = Math.sin(th), l = Math.max(1e-9, Math.hypot(along, out));
        double o = Math.cos(a) * out / l, u = Math.sin(a) * out / l, w = along / l;
        n[i] = (float) (c * o - q * w);
        n[i + 1] = (float) u;
        n[i + 2] = (float) (q * o + c * w);
    }

    /**
     * A bit of skin turned round the tube, from s0 to s1 along and a0 to a1 round, with a radius at both ends.
     * The texture is laid out along (u) and round (v): u0 to u1 and the whole way round is 0 to 1, unless v is given.
     */
    private void skin(String tex, double s0, double s1, double r0, double r1, double a0, double a1, double u0, double u1, int sides, boolean inward, boolean bright) {
        int cuts = Math.max(1, (int) Math.ceil(bends * (s1 - s0) / RingShape.SLOT - 0.01));
        double slope = (r0 - r1) / Math.max(1e-6, s1 - s0), sign = inward ? -1 : 1;
        for (int k = 0; k < cuts; k++) {
            double f0 = (double) k / cuts, f1 = (k + 1.0) / cuts, sa = s0 + (s1 - s0) * f0, sb = s0 + (s1 - s0) * f1, ra = r0 + (r1 - r0) * f0, rb = r0 + (r1 - r0) * f1;
            float ua = (float) (u0 + (u1 - u0) * f0), ub = (float) (u0 + (u1 - u0) * f1);
            for (int i = 0; i < sides; i++) {
                double x = a0 + (a1 - a0) * i / sides, y = a0 + (a1 - a0) * (i + 1) / sides;
                float[] p = new float[12], n = new float[12];
                at(sa, x, ra, 0, p, 0);
                at(sa, y, ra, 0, p, 3);
                at(sb, y, rb, 0, p, 6);
                at(sb, x, rb, 0, p, 9);
                way(sa, x, slope * sign, sign, n, 0);
                way(sa, y, slope * sign, sign, n, 3);
                way(sb, y, slope * sign, sign, n, 6);
                way(sb, x, slope * sign, sign, n, 9);
                float vx = turn(x), vy = turn(y);
                if (vy <= vx) vy += 1;
                float whole = (float) Math.floor(vx + 1e-4);
                sink.quad(tex, p, new float[] {ua, vx - whole, ua, Math.min(1, vy - whole), ub, Math.min(1, vy - whole), ub, vx - whole}, n, tint, bright);
            }
        }
    }

    private static float turn(double a) {
        double t = a / (Math.PI * 2);
        return (float) (t - Math.floor(t + 1e-6));
    }

    private void skin(String tex, double s0, double s1, double r, double a0, double a1, double u0, double u1, int sides) {
        skin(tex, s0, s1, r, r, a0, a1, u0, u1, sides, false, false);
    }

    /** A flat ring across the tube at s. to: which way it looks, 1 or -1. */
    private void face(String tex, double s, double r0, double r1, double a0, double a1, int sides, int to, double u0, double u1) {
        for (int i = 0; i < sides; i++) {
            double x = a0 + (a1 - a0) * i / sides, y = a0 + (a1 - a0) * (i + 1) / sides;
            float[] p = new float[12], n = new float[12];
            at(s, x, r0, 0, p, 0);
            at(s, y, r0, 0, p, 3);
            at(s, y, r1, 0, p, 6);
            at(s, x, r1, 0, p, 9);
            for (int k = 0; k < 12; k += 3) way(s, x, to, 0, n, k);
            float vx = turn(x), vy = turn(y);
            if (vy <= vx) vy += 1;
            sink.quad(tex, p, new float[] {(float) u0, vx, (float) u0, Math.min(1, vy), (float) u1, Math.min(1, vy), (float) u1, vx}, n, tint, false);
        }
    }

    /** A wall that runs along the tube at one angle, between two radii. up: 1 when it looks towards bigger angles. */
    private void wall(String tex, double s0, double s1, double a, double r0, double r1, int up) {
        int cuts = Math.max(1, (int) Math.ceil(bends * (s1 - s0) / RingShape.SLOT - 0.01));
        for (int k = 0; k < cuts; k++) {
            double x = s0 + (s1 - s0) * k / cuts, y = s0 + (s1 - s0) * (k + 1) / cuts;
            float[] p = new float[12], n = new float[12];
            at(x, a, r0, 0, p, 0);
            at(x, a, r1, 0, p, 3);
            at(y, a, r1, 0, p, 6);
            at(y, a, r0, 0, p, 9);
            for (int i = 0; i < 12; i += 3) way(x, a + up * Q, 0, 1, n, i);
            float u0 = (float) ((x + END) / 3), u1 = (float) ((y + END) / 3), h = (float) Math.min(1, Math.abs(r1 - r0));
            sink.quad(tex, p, new float[] {u0, 0, u0, h, u1, h, u1, 0}, n, tint, false);
        }
    }

    /** A box standing on the skin at angle a: s0 to s1 along, t0 to t1 sideways, r0 to r1 out. faces: textures for the lid, the long sides and the ends. */
    private void box(String lid, String side, String end, double s0, double s1, double a, double t0, double t1, double r0, double r1, boolean bright) {
        int cuts = Math.max(1, (int) Math.ceil(bends * (s1 - s0) / RingShape.SLOT - 0.01));
        float w = (float) Math.min(1, t1 - t0), h = (float) Math.min(1, r1 - r0);
        for (int k = 0; k < cuts; k++) {
            double x = s0 + (s1 - s0) * k / cuts, y = s0 + (s1 - s0) * (k + 1) / cuts;
            float u0 = (float) k / cuts, u1 = (k + 1F) / cuts, l0 = (float) Math.min(1, (s1 - s0)) * u0, l1 = (float) Math.min(1, (s1 - s0)) * u1;
            boxQuad(lid, x, y, a, t0, r1, t1, r1, u0, u1, 0, 1, 0, 1, bright);
            boxQuad(side, x, y, a, t0, r0, t1, r0, l0, l1, 0, w, 0, -1, false);
            boxQuad(side, x, y, a, t0, r0, t0, r1, l0, l1, 0, h, -1, 0, false);
            boxQuad(side, x, y, a, t1, r0, t1, r1, l0, l1, 0, h, 1, 0, false);
        }
        for (int e = -1; e <= 1; e += 2) {
            double s = e < 0 ? s0 : s1;
            float[] p = new float[12], n = new float[12];
            at(s, a, r0, t0, p, 0);
            at(s, a, r0, t1, p, 3);
            at(s, a, r1, t1, p, 6);
            at(s, a, r1, t0, p, 9);
            for (int i = 0; i < 12; i += 3) way(s, a, e, 0, n, i);
            sink.quad(end, p, new float[] {0, h, w, h, w, 0, 0, 0}, n, tint, false);
        }
    }

    private void boxQuad(String tex, double s0, double s1, double a, double t0, double r0, double t1, double r1, float u0, float u1, float v0, float v1, int side, int out, boolean bright) {
        float[] p = new float[12], n = new float[12];
        at(s0, a, r0, t0, p, 0);
        at(s0, a, r1, t1, p, 3);
        at(s1, a, r1, t1, p, 6);
        at(s1, a, r0, t0, p, 9);
        double dir = out != 0 ? (out > 0 ? a : a + Math.PI) : a + side * Q;
        for (int i = 0; i < 12; i += 3) way(s0, dir, 0, 1, n, i);
        sink.quad(tex, p, new float[] {u0, v0, u0, v1, u1, v1, u1, v0}, n, tint, bright);
    }

    /** A little tank lying along the tube at angle a, r from the beam. */
    private void pod(String tex, String cap, double s0, double s1, double a, double r, double rad, int sides) {
        double ca = Math.cos(a) * r, sa = Math.sin(a) * r;
        double[] s = {s0, s0 + rad * 0.45, s1 - rad * 0.45, s1}, q = {rad * 0.55, rad, rad, rad * 0.55};
        for (int k = 0; k < 3; k++) for (int i = 0; i < sides; i++) {
            double x = Math.PI * 2 * i / sides, y = Math.PI * 2 * (i + 1) / sides;
            float[] p = new float[12], n = new float[12];
            double slope = (q[k] - q[k + 1]) / Math.max(1e-6, s[k + 1] - s[k]);
            double[] ang = {x, y, y, x};
            int[] e = {k, k, k + 1, k + 1};
            for (int c = 0; c < 4; c++) {
                double o = ca + Math.cos(ang[c]) * q[e[c]], u = sa + Math.sin(ang[c]) * q[e[c]];
                at(s[e[c]], 0, o, u, p, c * 3);
                way(s[e[c]], ang[c], slope, 1, n, c * 3);
            }
            float u0 = (float) ((s[k] - s0) / (s1 - s0)), u1 = (float) ((s[k + 1] - s0) / (s1 - s0));
            sink.quad(tex, p, new float[] {u0, (float) i / sides, u0, (i + 1F) / sides, u1, (i + 1F) / sides, u1, (float) i / sides}, n, tint, false);
        }
        for (int e = -1; e <= 1; e += 2) for (int i = 0; i < sides; i += 2) {
            double at = e < 0 ? s0 : s1, x = Math.PI * 2 * i / sides, w = Math.PI * 2 / sides;
            float[] p = new float[12], n = new float[12], uv = new float[8];
            double[][] c = {{0, 0}, {Math.cos(x), Math.sin(x)}, {Math.cos(x + w), Math.sin(x + w)}, {Math.cos(x + 2 * w), Math.sin(x + 2 * w)}};
            for (int k = 0; k < 4; k++) {
                at(at, 0, ca + c[k][0] * rad * 0.55, sa + c[k][1] * rad * 0.55, p, k * 3);
                way(at, 0, e, 0, n, k * 3);
                uv[k * 2] = (float) (0.5 + c[k][0] * 0.45);
                uv[k * 2 + 1] = (float) (0.5 + c[k][1] * 0.45);
            }
            sink.quad(cap, p, uv, n, tint, false);
        }
    }

    // ================================================================ the pieces
    /** A whole slot. burnt: a stray beam went through it. stand: how far it is from the tube down to the ground at its near end, 0 for no leg. openA, openB: nothing is next to it there. */
    public void piece(int slot, Kind kind, boolean burnt, double stand, boolean openA, boolean openB) {
        this.slot = slot;
        tint = burnt ? 0x6E6258 : WHITE;
        switch (kind) {
            case MAGNET -> magnet();
            case CAVITY -> cavity();
            case PUMP -> pump();
            case INJECTOR -> injector();
            default -> pipe();
        }
        if (burnt) skin("ring_burn", -0.8, 0.9, 1.725, Math.toRadians(20), Math.toRadians(110), 0, 1, 5);
        tint = WHITE;
        collar(-END, -IN, -1, 1);
        collar(IN, END, 1, -1);
        if (stand > 0) leg(-END + 0.2, stand);
        if (openA) cap(-END + 0.06, -1);
        if (openB) cap(END - 0.06, 1);
    }

    /** The end of a piece with nothing next to it: a bulkhead with the beam pipe in the middle. */
    private void cap(double s, int look) {
        face("ring_dark", s, 0.93, 1.4, 0, Math.PI * 2, 24, look, 0, 0.4);
        face("ring_white", s, 0.42, 0.95, 0, Math.PI * 2, 16, look, 0, 0.5);
        face("ring_light", s, 0.34, 0.42, 0, Math.PI * 2, 16, look, 0, 0.2);
        face("ring_dark", s, 0.001, 0.34, 0, Math.PI * 2, 8, look, 0, 0.3);
    }

    /** Half of the dark ring where two pieces are bolted together. */
    private void collar(double s0, double s1, int inner, int look) {
        skin("ring_collar", s0, s1, 1.6, 0, Math.PI * 2, inner < 0 ? 0 : 0.5, inner < 0 ? 0.5 : 1, 24);
        face("ring_dark", look > 0 ? s1 : s0, 1.3, 1.6, 0, Math.PI * 2, 24, look, 0, 0.3);
        double m = look > 0 ? s0 + 0.1 : s1 - 0.1;
        for (int i = 0; i < 8; i++) { // white clamps across the joint
            double a = (i + 0.5) * Math.PI / 4;
            box("ring_clamp", "ring_white", "ring_white", Math.min(m - 0.1, m + 0.1), Math.max(m - 0.1, m + 0.1), a, -0.17, 0.17, 1.58, 1.69, false);
        }
    }

    /** The four panels with a glowing groove between them, from s0 to s1. */
    private void hull(String tex, double s0, double s1, boolean top, boolean outer, boolean bottom, boolean inner) {
        double u0 = (s0 + END) / 3, u1 = (s1 + END) / 3;
        boolean[] want = {outer, top, inner, bottom};
        for (int i = 0; i < 4; i++) {
            double mid = i * Q, half = Q / 2 - GROOVE;
            if (want[i]) { // the panel, with its edges rolled inwards
                skin(tex, s0, s1, R, mid - half, mid, u0, u1, 2);
                skin(tex, s0, s1, R, mid, mid + half, u0, u1, 2);
            }
            double g = mid + Q / 2;
            wall("ring_edge", s0, s1, g - GROOVE, 1.36, R, 1);
            wall("ring_edge", s0, s1, g + GROOVE, 1.36, R, -1);
            skin("ring_light", s0, s1, 1.38, 1.38, g - GROOVE, g + GROOVE, u0, u1, 1, false, true);
        }
    }

    /** The back that runs along the top of every piece: cables under a white cover. */
    private void spine(double s0, double s1) {
        box("ring_spine", "ring_white", "ring_white", s0, s1, Q, -0.3, 0.3, 1.46, 1.6, false);
    }

    private void pipe() {
        double w = Math.toRadians(23), e = 0.98;
        boolean wide = slot % 2 == 0;
        hull(slot % 4 < 2 ? "ring_hull" : "ring_hull_b", -IN, IN, true, !wide, true, !wide);
        spine(-IN, IN);
        if (!wide) return;
        for (int k = 0; k < 2; k++) { // windows on both flanks, with the beam behind them
            double m = k * Math.PI, half = Q / 2 - GROOVE;
            String t = "ring_hull";
            for (int e2 = -1; e2 <= 1; e2 += 2) {
                double a = e2 < 0 ? -IN : e, b = e2 < 0 ? -e : IN;
                skin(t, a, b, R, m - half, m, (a + END) / 3, (b + END) / 3, 2);
                skin(t, a, b, R, m, m + half, (a + END) / 3, (b + END) / 3, 2);
                skin(t, -e, e, R, e2 < 0 ? m - half : m + w, e2 < 0 ? m - w : m + half, (-e + END) / 3, (e + END) / 3, 1);
                wall("ring_edge", -e, e, m + e2 * w, 1.02, R, -e2);
                face("ring_dark", e2 * e, 1.02, R, m - w, m + w, 2, -e2, 0, 0.4);
            }
            window(-e, e, m, w);
        }
    }

    /** What is behind the glass: coils round a dark tube, and the bright line of the beam. */
    private void window(double s0, double s1, double m, double w) {
        for (int i = 0; i < 2; i++) {
            double a0 = m + (i - 1) * w, a1 = m + i * w;
            flat("ring_inside", s0, s1, 1.02, a0, a1, i * 0.5F, (i + 1) * 0.5F, false);
        }
        flat("ring_beam", s0, s1, 1.10, m - Math.toRadians(5), m + Math.toRadians(5), 0, 1, true);
        for (int i = 0; i < 2; i++) flat("ring_glass", s0, s1, 1.475, m + (i - 1) * w, m + i * w, i * 0.5F, (i + 1) * 0.5F, false);
    }

    /** Like skin, one facet round, with its own v. */
    private void flat(String tex, double s0, double s1, double r, double a0, double a1, float v0, float v1, boolean bright) {
        for (int k = 0; k < bends; k++) {
            double x = s0 + (s1 - s0) * k / bends, y = s0 + (s1 - s0) * (k + 1) / bends;
            float u0 = (float) k / bends, u1 = (k + 1F) / bends;
            float[] p = new float[12], n = new float[12];
            at(x, a0, r, 0, p, 0);
            at(x, a1, r, 0, p, 3);
            at(y, a1, r, 0, p, 6);
            at(y, a0, r, 0, p, 9);
            way(x, a0, 0, 1, n, 0);
            way(x, a1, 0, 1, n, 3);
            way(y, a1, 0, 1, n, 6);
            way(y, a0, 0, 1, n, 9);
            sink.quad(tex, p, new float[] {u0, v0, u0, v1, u1, v1, u1, v0}, n, tint, bright);
        }
    }

    private void magnet() {
        skin("ring_coil", -1.12, 1.12, 1.36, 0, Math.PI * 2, 0, 1, 24);
        for (int i = 0; i < 4; i++) { // fat white hoops round the winding
            double s = -1.27 + i * 0.735, e = s + 0.335;
            skin("ring_rib", s, s + 0.07, 1.62, 1.7, 0, Math.PI * 2, 0, 0.2, 24, false, false);
            skin("ring_rib", s + 0.07, e - 0.07, 1.7, 0, Math.PI * 2, 0.2, 0.8, 24);
            skin("ring_rib", e - 0.07, e, 1.7, 1.62, 0, Math.PI * 2, 0.8, 1, 24, false, false);
            face("ring_white", s, 1.34, 1.62, 0, Math.PI * 2, 24, -1, 0, 0.3);
            face("ring_white", e, 1.34, 1.62, 0, Math.PI * 2, 24, 1, 0, 0.3);
        }
        for (int i = 0; i < 4; i++) { // iron yokes across them, each with a lamp
            double a = (i + 0.5) * Q;
            box("ring_yoke", "ring_dark", "ring_dark", -1.2, 1.2, a, -0.34, 0.34, 1.3, 1.84, false);
        }
    }

    private void cavity() {
        int cells = 5;
        double len = 2.2, w = len / cells;
        for (int i = 0; i < cells; i++) { // polished metal bubbles
            double s = -len / 2 + i * w, u = (double) i / cells;
            double[] r = {1.08, 1.36, 1.47, 1.36, 1.08};
            for (int k = 0; k < 4; k++) skin("ring_niobium", s + 0.03 + k * (w - 0.06) / 4, s + 0.03 + (k + 1) * (w - 0.06) / 4, r[k], r[k + 1], 0, Math.PI * 2, u + k / 4.0 / cells, u + (k + 1) / 4.0 / cells, 24, false, false);
            if (i > 0) skin("ring_violet", s - 0.03, s + 0.03, 1.08, 1.08, 0, Math.PI * 2, 0, 1, 24, false, true);
        }
        for (int e = -1; e <= 1; e += 2) {
            double a = e < 0 ? -IN : 1.1, b = e < 0 ? -1.1 : IN;
            skin("ring_rib", a, b, 1.6, 0, Math.PI * 2, 0.2, 0.8, 24);
            face("ring_white", e < 0 ? b : a, 1.02, 1.6, 0, Math.PI * 2, 24, -e, 0, 0.6);
        }
        for (int i = 0; i < 4; i++) box("ring_rail", "ring_white", "ring_white", -1.1, 1.1, (i + 0.5) * Q, -0.24, 0.24, 1.46, 1.66, false);
        for (int i = 0; i < 4; i++) box("ring_violet", "ring_dark", "ring_dark", -1.1, 1.1, i * Q, -0.07, 0.07, 1.42, 1.56, true);
    }

    private void pump() {
        hull("ring_frost", -IN, IN, true, true, true, true);
        box("ring_spine", "ring_white", "ring_white", -IN, IN, Q, -0.2, 0.2, 1.46, 1.6, false);
        for (int i = -1; i <= 1; i += 2) {
            double a = Q + i * Math.toRadians(35);
            pod("ring_pod", "ring_pod_end", -1.0, 1.0, a, 1.62, 0.36, 12);
            for (int k = -1; k <= 1; k += 2) box("ring_dark", "ring_dark", "ring_dark", k * 0.55 - 0.07, k * 0.55 + 0.07, a, -0.42, 0.42, 1.45, 1.72, false);
        }
        for (int i = 0; i < 2; i++) box("ring_vent", "ring_white", "ring_white", -0.62, 0.62, i * Math.PI, -0.45, 0.45, 1.3, 1.56, false);
    }

    private void injector() {
        hull("ring_hull_b", -IN, IN, false, false, true, false);
        for (int i = 0; i < 3; i++) box("ring_port", "ring_white", "ring_white", -1.05, 1.05, i * Q, -0.78, 0.78, 1.0, 1.62, false);
        for (int i = 0; i < 3; i++) for (int e = -1; e <= 1; e += 2) {
            double a = e < 0 ? -IN : 1.05, b = e < 0 ? -1.05 : IN, m = i * Q, half = Q / 2 - GROOVE;
            skin("ring_hull", a, b, R, m - half, m, (a + END) / 3, (b + END) / 3, 2);
            skin("ring_hull", a, b, R, m, m + half, (a + END) / 3, (b + END) / 3, 2);
        }
        for (int i = 0; i < 4; i++) for (int e = -1; e <= 1; e += 2) { // what is left of the panels beside the hatches
            if (i == 3) continue;
            double m = i * Q, x = m + e * Math.toRadians(30), y = m + e * (Q / 2 - GROOVE);
            skin("ring_hull", -1.05, 1.05, R, Math.min(x, y), Math.max(x, y), 0.15, 0.85, 1);
        }
    }

    /** A dark cradle under the joint, and a leg down to whatever is there. */
    private void leg(double s, double down) {
        for (int i = -1; i <= 1; i += 2) {
            double a = -Q + i * Math.toRadians(24);
            box("ring_yoke", "ring_dark", "ring_dark", s - 0.16, s + 0.16, a, -0.3, 0.3, 1.52, 1.76, false);
        }
        double y0 = -1.7, y1 = -1.5 - down;
        post(s, -0.22, 0.22, y1 + 0.12, y0 + 0.12, 0.16, "ring_leg");
        post(s, -0.45, 0.45, y1, y1 + 0.12, 0.3, "ring_dark");
    }

    /** An upright box under the middle of the tube. */
    private void post(double s, double t0, double t1, double y0, double y1, double half, String tex) {
        float h = (float) (y1 - y0), w = (float) (t1 - t0), d = (float) (half * 2);
        int tall = Math.max(1, (int) Math.ceil(h - 0.01));
        for (int k = 0; k < tall; k++) {
            double a = y0 + h * k / tall, b = y0 + h * (k + 1) / tall;
            float v = Math.min(1, h / tall);
            for (int e = -1; e <= 1; e += 2) {
                upright(tex, new double[][] {{s + e * half, t0, a}, {s + e * half, t1, a}, {s + e * half, t1, b}, {s + e * half, t0, b}}, new float[] {0, v, Math.min(1, w), v, Math.min(1, w), 0, 0, 0}, e, 0, 0);
                double t = e < 0 ? t0 : t1;
                upright(tex, new double[][] {{s - half, t, a}, {s + half, t, a}, {s + half, t, b}, {s - half, t, b}}, new float[] {0, v, Math.min(1, d), v, Math.min(1, d), 0, 0, 0}, 0, e, 0);
            }
        }
        upright(tex, new double[][] {{s - half, t0, y1}, {s + half, t0, y1}, {s + half, t1, y1}, {s - half, t1, y1}}, new float[] {0, 0, Math.min(1, d), 0, Math.min(1, d), Math.min(1, w), 0, Math.min(1, w)}, 0, 0, 1);
    }

    /** Corners as along, out and up. */
    private void upright(String tex, double[][] c, float[] uv, int along, int out, int up) {
        float[] p = new float[12], n = new float[12];
        for (int i = 0; i < 4; i++) {
            at(c[i][0], 0, c[i][1], c[i][2], p, i * 3);
            if (up != 0) n[i * 3 + 1] = up;
            else way(c[i][0], 0, along, out, n, i * 3);
        }
        sink.quad(tex, p, uv, n, tint, false);
    }

    /** The cable along the floor from the desk to slot 0. far: from the middle of the ring to the back of the desk. */
    public void cable(double far) {
        slot = 0;
        tint = WHITE;
        double th = ring.angle(0, 0), c = Math.cos(th), n = Math.sin(th), from = ring.radius + 0.2, lo = -2.5, hi = -2.32;
        String[] tex = {"ring_dark", "ring_white"};
        for (int k = 0; k < 2; k++) {
            double w = k == 0 ? 0.3 : 0.12, top = k == 0 ? hi : hi + 0.05;
            float len = (float) Math.min(1, (far - from) / 3);
            double[][][] f = {{{from, top, -w}, {far, top, -w}, {far, top, w}, {from, top, w}}, {{from, lo, -w}, {far, lo, -w}, {far, top, -w}, {from, top, -w}}, {{from, lo, w}, {far, lo, w}, {far, top, w}, {from, top, w}}};
            for (int q = 0; q < 3; q++) {
                float[] p = new float[12], d = new float[12];
                for (int i = 0; i < 4; i++) {
                    double[] v = f[q][i];
                    p[i * 3] = (float) (c * v[0] - n * v[2]);
                    p[i * 3 + 1] = (float) v[1];
                    p[i * 3 + 2] = (float) (n * v[0] + c * v[2]);
                    double side = q == 0 ? 0 : q == 1 ? -1 : 1;
                    d[i * 3] = (float) (-n * side);
                    d[i * 3 + 1] = q == 0 ? 1 : 0;
                    d[i * 3 + 2] = (float) (c * side);
                }
                sink.quad(tex[k], p, new float[] {0, 0, len, 0, len, 0.5F, 0, 0.5F}, d, tint, false);
            }
        }
    }

    // ================================================================ the detector
    /**
     * The fat piece where it happens. open: 0 shut, 1 with both halves pulled apart. trackers and plates: how much of it is
     * built, 0 to 1. turn: how far the bright hoop has turned.
     */
    public void detector(int slot, double open, float trackers, float plates, double turn, double stand, boolean openA, boolean openB) {
        this.slot = slot;
        tint = WHITE;
        double L = 1.5 * RingShape.SLOT, B = 2.42;
        if (openA) cap(-L + 0.06, -1);
        if (openB) cap(L - 0.06, 1);
        for (int e = -1; e <= 1; e += 2) {
            collar(e < 0 ? -L : L - (END - IN), e < 0 ? -L + (END - IN) : L, e, -e);
            double a = e < 0 ? -L + (END - IN) : 3.55, b = e < 0 ? -3.55 : L - (END - IN);
            skin("ring_hull", a, b, R, 0, Math.PI * 2, e < 0 ? 0.08 : 0.7, e < 0 ? 0.32 : 0.92, 24);
        }
        // the frame, always there
        for (double s : new double[] {-3.4, 3.4}) {
            skin("ring_frame", s - 0.16, s + 0.16, 2.0, 0, Math.PI * 2, 0, 1, 24);
            face("ring_dark", s - 0.16, 1.3, 2.0, 0, Math.PI * 2, 24, -1, 0, 0.6);
            face("ring_dark", s + 0.16, 1.3, 2.0, 0, Math.PI * 2, 24, 1, 0, 0.6);
        }
        for (int i = 0; i < 8; i++) box("ring_frame", "ring_dark", "ring_dark", -3.3, 3.3, (i + 0.5) * Math.PI / 4, -0.09, 0.09, 1.8, 1.96, false);
        skin("ring_white", -3.3, 3.3, trackers >= 1 ? 0.14 : 0.34, 0, Math.PI * 2, 0, 1, 8);
        // the tracker: layers of silicon round the tube, brightest in the middle
        if (trackers > 0) {
            double half = 3.2 * Math.min(1, trackers);
            double gap = trackers >= 1 ? open * 0.85 : 0; // the two halves of it part as well, or nobody would see a thing
            for (int e = -1; e <= 1; e += 2) {
                double a0 = e < 0 ? -half : gap, b0 = e < 0 ? -gap : half;
                skin("ring_track", a0, b0, 1.05, 1.05, 0, Math.PI * 2, 0.5 + a0 / 6.4, 0.5 + b0 / 6.4, 16, false, false);
                face("ring_calo", e * half, 0.34, 1.05, 0, Math.PI * 2, 16, e, 0, 0.4);
                if (gap > 0) face("ring_track", e * gap, 0.18, 1.05, 0, Math.PI * 2, 16, -e, 0.3, 0.5);
                if (trackers >= 1) {
                    double g = 0.62 + open * 0.7, a = e < 0 ? -3.2 : g, b = e < 0 ? -g : 3.2;
                    skin("ring_calo", a, b, 1.75, 0, Math.PI * 2, e < 0 ? 0 : 0.6, e < 0 ? 0.4 : 1, 24);
                    face("ring_calo", e * g, 1.05, 1.75, 0, Math.PI * 2, 24, -e, 0, 0.4);
                }
            }
        }
        // sixteen armour plates, eight on each side of the gap
        int n = Math.round(16 * Math.min(1, plates));
        double slide = open * 1.15, lift = open * 0.2;
        for (int k = 0; k < n; k++) {
            int e = k % 2 == 0 ? -1 : 1, i = k / 2;
            double mid = i * Math.PI / 4, half = Math.PI / 8 - 0.022, a0 = mid - half, a1 = mid + half, up = lift;
            double s0 = 0.30, s1 = 3.02, s2 = 3.6;
            double x0 = e * (s0 + slide), x1 = e * (s1 + slide * 0.8), x2 = e * (s2 + slide * 0.8), r = B + up, q = 1.72 + up, in = r - 0.42;
            double ua = 0.0, ub = 0.82;
            if (e > 0) {
                skin("ring_plate", x0, x1, r, a0, a1, ua, ub, 3);
                skin("ring_plate", x1, x2, r, q, a0, a1, ub, 1, 3, false, false);
            } else {
                skin("ring_plate", x1, x0, r, a0, a1, ub, ua, 3);
                skin("ring_plate", x2, x1, q, r, a0, a1, 1, ub, 3, false, false);
            }
            face("ring_plate_end", x0, in, r, a0, a1, 3, -e, 0, 1);
            if (open > 0.01) skin("ring_dark", Math.min(x0, x2), Math.max(x0, x2), in - 0.02, in - 0.02, a0, a1, 0, 1, 3, true, false);
            double lo = Math.min(x0, x1), hi = Math.max(x0, x1);
            wall("ring_edge", lo, hi, a0, in, r, -1);
            wall("ring_edge", lo, hi, a1, in, r, 1);
        }
        if (plates >= 1) { // the bright hoop in the gap, and the eight clamps that ride on it
            for (int e = -1; e <= 1; e += 2) skin("ring_rib", e < 0 ? -0.26 : 0.1, e < 0 ? -0.1 : 0.26, 2.34, 0, Math.PI * 2, 0.2, 0.8, 24);
            skin("ring_hoop", -0.1, 0.1, 2.3, 2.3, turn, turn + Math.PI * 2, 0, 1, 32, false, true);
            face("ring_dark", -0.26, 1.98, 2.34, 0, Math.PI * 2, 24, -1, 0, 0.3);
            face("ring_dark", 0.26, 1.98, 2.34, 0, Math.PI * 2, 24, 1, 0, 0.3);
            for (int i = 0; i < 8; i++) box("ring_clamp", "ring_white", "ring_white", -0.3, 0.3, (i + 0.5) * Math.PI / 4, -0.14, 0.14, 2.2, 2.46, false);
        }
        if (stand > 0) for (double s : new double[] {-L + 0.2, L - 0.2}) leg(s, stand);
        for (double s : new double[] {-2.4, 2.4}) for (int i = -1; i <= 1; i += 2) post(s, i * 1.5 - 0.25, i * 1.5 + 0.25, -1.5 - Math.max(stand, 1), -1.4, 0.4, "ring_dark");
    }
}
