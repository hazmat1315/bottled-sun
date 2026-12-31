package works.halden.collider.client;

import java.util.Random;

/** What a collision looks like, as plain numbers. The tube runs along z through the origin, and one unit is one block. */
public final class Sparks {
    public interface Sink {
        /** Four corners that shine, each with its own colour. */
        void glow(float[] p, int c0, int c1, int c2, int c3);
    }

    private Sparks() {}

    // ================================================================ light
    private static final int[] COLOURS = {0x66F0FF, 0x66F0FF, 0x8CFFB4, 0xFFD25A, 0xFF7ADC, 0xFFFFFF};

    public static int alpha(int rgb, float a) {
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
