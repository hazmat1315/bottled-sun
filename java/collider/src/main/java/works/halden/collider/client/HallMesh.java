package works.halden.collider.client;

import java.util.Random;

/**
 * The barrel detector as plain numbers, so that it can be drawn by the game and by the preview tool alike.
 * The tube runs along z through the origin; one unit is one block. Layers from the outside in: iron yoke in two wheels
 * on each side, copper coil, golden calorimeter, silicon tracker. Opening slides them apart along the tube, the outer
 * ones further, as the real ones do.
 */
public final class HallMesh {
    public interface Sink {
        /** Four corners, anticlockwise from outside. */
        void quad(String texture, float[] p, float[] uv, float nx, float ny, float nz);

        /** Four corners that shine, each with its own colour. */
        void glow(float[] p, int c0, int c1, int c2, int c3);
    }

    private static final int SIDES = 16;
    private static final float[] SIN = new float[SIDES + 1];
    private static final float[] COS = new float[SIDES + 1];
    private static final float YOKE_IN = 1.72F;
    private static final float YOKE_OUT = 2.44F;

    static {
        for (int i = 0; i <= SIDES; i++) {
            double a = (i - 0.5) / SIDES * Math.PI * 2;
            SIN[i] = (float) Math.sin(a);
            COS[i] = (float) Math.cos(a);
        }
    }

    private HallMesh() {}

    static float corner(float flat) {
        return flat / (float) Math.cos(Math.PI / SIDES);
    }

    /** open: 0 shut, 1 as far as it goes. near: with the small parts. */
    public static void hall(Sink s, float open, boolean near) {
        for (int side = -1; side <= 1; side += 2) {
            wheel(s, side, 0.02F, 1.20F, open * 0.98F, open, near, true);
            wheel(s, side, 1.26F, 2.46F, open * 1.32F, open, near, false);
            layer(s, side, "entity/hall_coil", 1.38F, 1.68F, 2.32F, open * 0.76F, open);
            layer(s, side, "entity/hall_calo", 0.93F, 1.36F, 2.22F, open * 0.54F, open);
            layer(s, side, "entity/hall_track", 0.30F, 0.91F, 2.12F, open * 0.32F, open);
        }
        tube(s);
        if (near) { // rails for the wheels to roll on
            for (int x = -1; x <= 1; x += 2) box(s, "block/steel", x * 1.25F - 0.12F, -2.5F, -2.5F - 1.3F * open, x * 1.25F + 0.12F, -2.41F, 2.5F + 1.3F * open);
        }
    }

    private static void wheel(Sink s, int side, float z0, float z1, float slide, float open, boolean near, boolean inner) {
        float a = side * (z0 + slide), b = side * (z1 + slide);
        float lo = Math.min(a, b), hi = Math.max(a, b);
        shell(s, "entity/hall_yoke", corner(YOKE_OUT), lo, hi, false, 0.5F);
        ring(s, YOKE_IN, YOKE_OUT, hi, true);
        ring(s, YOKE_IN, YOKE_OUT, lo, false);
        if (open > 0.02F) shell(s, "block/steel_dark", corner(YOKE_IN), lo, hi, true, 1);
        if (!near) return;
        // the cradle it stands on, the cable tray on top and the hatch on each flank
        float m = (lo + hi) / 2, w = 0.36F;
        box(s, "block/steel", -1.75F, -2.41F, m - w, 1.75F, -2.12F, m + w);
        for (int x = -1; x <= 1; x += 2) {
            box(s, "block/steel_dark", x > 0 ? 1.25F : -1.85F, -2.13F, m - w * 0.7F, x > 0 ? 1.85F : -1.25F, -1.62F, m + w * 0.7F);
            if (inner) {
                box(s, "block/steel", x > 0 ? 2.40F : -2.5F, -0.42F, m - 0.42F, x > 0 ? 2.5F : -2.40F, 0.42F, m + 0.42F);
                float px = x * 2.503F, q = 0.34F;
                float[] p = x > 0 ? new float[] {px, q, m + q, px, -q, m + q, px, -q, m - q, px, q, m - q} : new float[] {px, q, m - q, px, -q, m - q, px, -q, m + q, px, q, m + q};
                s.quad("block/hopper_top", p, new float[] {0, 0, 0, 1, 1, 1, 1, 0}, x, 0, 0);
            }
        }
        box(s, "block/steel_dark", -0.42F, 2.40F, lo + 0.06F, 0.42F, 2.5F, hi - 0.06F);
        box(s, "block/copper", -0.3F, 2.44F, lo + 0.1F, -0.1F, 2.54F, hi - 0.1F);
        box(s, "block/brass", 0.05F, 2.44F, lo + 0.1F, 0.25F, 2.53F, hi - 0.1F);
    }

    private static void layer(Sink s, int side, String texture, float in, float out, float length, float slide, float open) {
        float a = side * (0.01F + slide), b = side * (length + slide), lo = Math.min(a, b), hi = Math.max(a, b);
        if (open > 0.02F) shell(s, texture, corner(out), lo, hi, false, 0.5F);
        ring(s, in, out, side > 0 ? hi : lo, side > 0);
        if (open > 0.02F) ring(s, in, out, side > 0 ? lo : hi, side < 0);
    }

    /** The long faces of a barrel, seen from outside or from inside. density: texture sizes per block. */
    private static void shell(Sink s, String texture, float r, float lo, float hi, boolean inside, float density) {
        float width = 2 * r * (float) Math.sin(Math.PI / SIDES) * density, v = (hi - lo) * density;
        for (int i = 0; i < SIDES; i++) {
            float x0 = COS[i] * r, y0 = SIN[i] * r, x1 = COS[i + 1] * r, y1 = SIN[i + 1] * r;
            double mid = (double) i / SIDES * Math.PI * 2;
            float nx = (float) Math.cos(mid), ny = (float) Math.sin(mid), u = density == 0.5F && width > 0.4F ? i % 2 * 0.5F : 0;
            float u1 = u + Math.min(1 - u, width > 0.4F && density == 0.5F ? 0.5F : width);
            if (inside) s.quad(texture, new float[] {x0, y0, lo, x0, y0, hi, x1, y1, hi, x1, y1, lo}, new float[] {u, 0, u, Math.min(1, v), u1, Math.min(1, v), u1, 0}, -nx, -ny, 0);
            else s.quad(texture, new float[] {x0, y0, hi, x0, y0, lo, x1, y1, lo, x1, y1, hi}, new float[] {u, Math.min(1, v), u, 0, u1, 0, u1, Math.min(1, v)}, nx, ny, 0);
        }
    }

    /** A flat ring across the tube. front: seen from +z. */
    private static void ring(Sink s, float in, float out, float z, boolean front) {
        float a = corner(in), b = corner(out);
        for (int i = 0; i < SIDES; i++) {
            float[] p = {COS[i] * b, SIN[i] * b, z, COS[i + 1] * b, SIN[i + 1] * b, z, COS[i + 1] * a, SIN[i + 1] * a, z, COS[i] * a, SIN[i] * a, z};
            if (!front) p = new float[] {p[9], p[10], z, p[6], p[7], z, p[3], p[4], z, p[0], p[1], z};
            float[] uv = new float[8];
            for (int k = 0; k < 4; k++) {
                uv[k * 2] = 0.5F + p[k * 3] * 0.2F;
                uv[k * 2 + 1] = 0.5F - p[k * 3 + 1] * 0.2F;
            }
            s.quad("entity/hall_end", p, uv, 0, 0, front ? 1 : -1);
        }
    }

    /** The bit of beam pipe inside the middle block, which is otherwise empty once the hall is formed. */
    private static void tube(Sink s) {
        float r = 0.2F;
        for (int i = 0; i < 8; i++) {
            double a0 = (i - 0.5) / 8 * Math.PI * 2, a1 = (i + 0.5) / 8 * Math.PI * 2, m = i / 8.0 * Math.PI * 2;
            float x0 = (float) Math.cos(a0) * r, y0 = (float) Math.sin(a0) * r, x1 = (float) Math.cos(a1) * r, y1 = (float) Math.sin(a1) * r;
            s.quad("block/collar", new float[] {x0, y0, 0.5F, x0, y0, -0.5F, x1, y1, -0.5F, x1, y1, 0.5F}, new float[] {0, 1, 0, 0, 0.2F, 0, 0.2F, 1}, (float) Math.cos(m), (float) Math.sin(m), 0);
        }
    }

    private static void box(Sink s, String t, float x0, float y0, float z0, float x1, float y1, float z1) {
        float w = Math.min(1, x1 - x0), h = Math.min(1, y1 - y0), d = Math.min(1, z1 - z0);
        s.quad(t, new float[] {x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0}, new float[] {0, 0, 0, d, w, d, w, 0}, 0, 1, 0);
        s.quad(t, new float[] {x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1}, new float[] {0, 0, 0, d, w, d, w, 0}, 0, -1, 0);
        s.quad(t, new float[] {x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1}, new float[] {0, 0, 0, h, w, h, w, 0}, 0, 0, 1);
        s.quad(t, new float[] {x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0}, new float[] {0, 0, 0, h, w, h, w, 0}, 0, 0, -1);
        s.quad(t, new float[] {x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1}, new float[] {0, 0, 0, h, d, h, d, 0}, -1, 0, 0);
        s.quad(t, new float[] {x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0}, new float[] {0, 0, 0, h, d, h, d, 0}, 1, 0, 0);
    }

    // ================================================================ light
    private static final int[] COLOURS = {0x66F0FF, 0x66F0FF, 0x8CFFB4, 0xFFD25A, 0xFF7ADC, 0xFFFFFF};

    static int alpha(int rgb, float a) {
        return Math.max(0, Math.min(255, (int) (a * 255))) << 24 | rgb & 0xFFFFFF;
    }

    /** One collision: two sprays of curved tracks back to back, a few strays, and the cells they hit lighting up. age in ticks. */
    public static void tracks(Sink s, int seed, float age, float open, boolean last) {
        float life = last ? 44 : 27;
        if (age < 0 || age > life || open < 0.05F) return;
        float grow = Math.min(1, age / 5), fade = Math.min(1, (life - age) / (life * 0.55F)) * Math.min(1, open * 1.5F);
        Random r = new Random(seed * 7919L + 13);
        double jet = r.nextDouble() * Math.PI * 2;
        int n = last ? 30 : 18;
        for (int i = 0; i < n; i++) {
            boolean stray = i % 4 == 3, muon = i % 9 == 4;
            double phi = stray ? r.nextDouble() * Math.PI * 2 : jet + (i % 2) * Math.PI + r.nextGaussian() * 0.32;
            double bend = r.nextGaussian() * (muon ? 0.12 : 0.55);
            float slope = (float) (r.nextGaussian() * 0.24), length = muon ? 3.1F : 0.9F + r.nextFloat() * 0.75F;
            int colour = muon ? 0xFF5A5A : COLOURS[r.nextInt(COLOURS.length)];
            float x = 0, y = 0;
            int steps = 9;
            float step = length * grow / steps, w = muon ? 0.022F : 0.017F;
            for (int k = 0; k < steps; k++) {
                double a = phi + bend * k * step;
                float dx = (float) Math.cos(a) * step, dy = (float) Math.sin(a) * step, px = -dy / step * w, py = dx / step * w;
                float z0 = slope * k * step, z1 = slope * (k + 1) * step;
                int c0 = alpha(colour, fade * (1 - 0.45F * k / steps)), c1 = alpha(colour, fade * (1 - 0.45F * (k + 1) / steps));
                s.glow(new float[] {x + px, y + py, z0, x - px, y - py, z0, x + dx - px, y + dy - py, z1, x + dx + px, y + dy + py, z1}, c0, c0, c1, c1);
                s.glow(new float[] {x, y, z0 + w, x, y, z0 - w, x + dx, y + dy, z1 - w, x + dx, y + dy, z1 + w}, c0, c0, c1, c1);
                x += dx;
                y += dy;
            }
        }
        if (age > 3) { // towers of light where the sprays end
            float up = Math.min(1, (age - 3) / 4);
            for (int i = 0; i < (last ? 18 : 11); i++) {
                double a = Math.round((i % 4 == 3 ? r.nextDouble() * Math.PI * 2 : jet + (i % 2) * Math.PI + r.nextGaussian() * 0.3) * 16) / 16.0;
                float tall = (0.15F + r.nextFloat() * r.nextFloat() * 1.1F) * up, z = (r.nextInt(7) - 3) * 0.13F, h = 0.05F;
                tower(s, a, 1.0F, 1.0F + tall, z, h, i % 3 == 0 ? 0x66F0FF : 0xFFC24A, fade * 0.75F);
            }
        }
        float flash = Math.max(0, 1 - age / (last ? 14 : 8));
        if (flash > 0) disc(s, 0, 0, 0, 0.25F + (1 - flash) * 0.6F, 0xFFFFFF, flash);
        if (last && age < 22) { // the whole detector takes a breath
            float q = age / 22, rad = 0.4F + q * 2.7F;
            hoop(s, rad, 0.10F + 0.25F * q, 0x8CF6FF, (1 - q) * 0.8F);
        }
    }

    private static void tower(Sink s, double a, float r0, float r1, float z, float h, int colour, float alpha) {
        float c = (float) Math.cos(a), n = (float) Math.sin(a), px = -n * h, py = c * h;
        int lo = alpha(colour, alpha), hi = alpha(colour, alpha * 0.35F);
        float x0 = c * r0, y0 = n * r0, x1 = c * r1, y1 = n * r1;
        for (int k = -1; k <= 1; k += 2) {
            s.glow(new float[] {x0 + px, y0 + py, z + k * h, x0 - px, y0 - py, z + k * h, x1 - px, y1 - py, z + k * h, x1 + px, y1 + py, z + k * h}, lo, lo, hi, hi);
            s.glow(new float[] {x0 + k * px, y0 + k * py, z + h, x0 + k * px, y0 + k * py, z - h, x1 + k * px, y1 + k * py, z - h, x1 + k * px, y1 + k * py, z + h}, lo, lo, hi, hi);
        }
    }

    private static void hoop(Sink s, float r, float w, int colour, float alpha) {
        int mid = alpha(colour, alpha), edge = alpha(colour, 0);
        for (int i = 0; i < 32; i++) {
            float c0 = (float) Math.cos(i * Math.PI / 16), n0 = (float) Math.sin(i * Math.PI / 16), c1 = (float) Math.cos((i + 1) * Math.PI / 16), n1 = (float) Math.sin((i + 1) * Math.PI / 16);
            s.glow(new float[] {c0 * r, n0 * r, 0, c1 * r, n1 * r, 0, c1 * (r + w), n1 * (r + w), 0, c0 * (r + w), n0 * (r + w), 0}, mid, mid, edge, edge);
            s.glow(new float[] {c0 * r, n0 * r, 0, c1 * r, n1 * r, 0, c1 * (r - w), n1 * (r - w), 0, c0 * (r - w), n0 * (r - w), 0}, mid, mid, edge, edge);
        }
    }

    /** A round soft light in the plane across the tube. */
    static void disc(Sink s, float x, float y, float z, float r, int colour, float alpha) {
        int mid = alpha(colour, alpha), edge = alpha(colour, 0);
        for (int i = 0; i < 6; i++) {
            float[] p = new float[12];
            p[0] = x;
            p[1] = y;
            p[2] = z;
            for (int k = 0; k < 3; k++) {
                double a = (i * 2 + k) * Math.PI / 6;
                p[3 + k * 3] = x + (float) Math.cos(a) * r;
                p[4 + k * 3] = y + (float) Math.sin(a) * r;
                p[5 + k * 3] = z;
            }
            s.glow(p, mid, edge, edge, edge);
        }
    }
}
