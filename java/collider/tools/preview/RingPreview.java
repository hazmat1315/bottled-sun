import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import works.halden.collider.Kind;
import works.halden.collider.RingShape;
import works.halden.collider.client.RingMesh;

/** Looks at the ring without starting the game. Arguments: texture folder, output folder, then names of pictures or nothing for all. */
public class RingPreview {
    static final Map<String, BufferedImage> TEX = new HashMap<>();
    static String dir;
    static int W = 1600, H = 900;
    static final int SS = 2;
    int w = W * SS, h = H * SS;
    float[] z = new float[w * h], c = new float[w * h * 3], bloom = new float[w * h * 3];
    double[] eye, fx, fy, fz;
    double zoom;
    boolean night;
    int quads;

    RingPreview(double[] eye, double[] look, double fov, boolean night) {
        this.eye = eye; this.night = night;
        fz = norm(new double[] {look[0] - eye[0], look[1] - eye[1], look[2] - eye[2]});
        fx = norm(cross(fz, new double[] {0, 1, 0}));
        fy = cross(fx, fz);
        zoom = h / 2.0 / Math.tan(Math.toRadians(fov) / 2);
        Arrays.fill(z, Float.MAX_VALUE);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            double[] d = ray(x, y);
            int i = (y * w + x);
            double t = d[1] < -1e-4 ? (-2.5 - eye[1]) / d[1] : 1e9;
            float r, g, b;
            if (t < 400) {
                double px = eye[0] + d[0] * t, pz = eye[2] + d[2] * t, q = Math.hypot(px, pz);
                boolean line = Math.floorMod((int) Math.floor(px), 8) == 0 && false;
                int k = Math.floorMod((int) Math.floor(px) + (int) Math.floor(pz), 2);
                float v = k == 0 ? 0.40F : 0.43F; r = v * 0.92F; g = v * 0.98F; b = v * 1.1F;
                float fog = (float) Math.min(1, t / 160); float sr = .62F, sg = .76F, sb = .92F;
                r += (sr - r) * fog; g += (sg - g) * fog; b += (sb - b) * fog;
                z[i] = (float) (t * dot(d, fz));
            } else { double u = Math.max(0, d[1]); r = (float) (.62 - .3 * u); g = (float) (.76 - .25 * u); b = (float) (.92 - .12 * u); }
            float n = night ? 0.09F : 1;
            c[i * 3] = r * n; c[i * 3 + 1] = g * n; c[i * 3 + 2] = b * n * (night ? 1.6F : 1);
        }
    }

    double[] ray(int x, int y) {
        double a = (x + .5 - w / 2.0) / zoom, b = -(y + .5 - h / 2.0) / zoom;
        return norm(new double[] {fz[0] + fx[0] * a + fy[0] * b, fz[1] + fx[1] * a + fy[1] * b, fz[2] + fx[2] * a + fy[2] * b});
    }

    static BufferedImage tex(String t) {
        return TEX.computeIfAbsent(t, k -> { try { return ImageIO.read(new File(dir, k + ".png")); } catch (Exception e) { throw new RuntimeException(k, e); } });
    }

    /** soft shadow of the ring on the floor: just a darker band under it */
    void ground(RingShape s, double x0, double z0) {
        for (int i = 0; i < w * h; i++) {
            if (z[i] == Float.MAX_VALUE) continue;
            double[] d = ray(i % w, i / w);
            if (d[1] > -1e-4) continue;
            double t = (-2.5 - eye[1]) / d[1];
            double px = eye[0] + d[0] * t, pz = eye[2] + d[2] * t, q = Math.abs(Math.hypot(px, pz) - s.radius);
            float k = (float) (q < 1.2 ? .55 : q < 2.6 ? .55 + .45 * (q - 1.2) / 1.4 : 1);
            for (int e = 0; e < 3; e++) c[i * 3 + e] *= k;
        }
    }

    final RingMesh.Sink sink = (t, p, uv, n, tint, bright) -> {
        quads++;
        double ax = p[3] - p[0], ay = p[4] - p[1], az = p[5] - p[2], bx = p[6] - p[0], by = p[7] - p[1], bz = p[8] - p[2];
        double[] g = {ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx};
        double sn = g[0] * (n[0] + n[6]) + g[1] * (n[1] + n[7]) + g[2] * (n[2] + n[8]);
        if (sn < 0) for (int i = 0; i < 3; i++) g[i] = -g[i];
        if (g[0] * (eye[0] - p[0]) + g[1] * (eye[1] - p[1]) + g[2] * (eye[2] - p[2]) <= 0) return; // culled
        double[][] s = new double[4][];
        for (int i = 0; i < 4; i++) {
            double x = p[i * 3] - eye[0], y = p[i * 3 + 1] - eye[1], q = p[i * 3 + 2] - eye[2], dz = x * fz[0] + y * fz[1] + q * fz[2];
            if (dz < 0.1) return;
            double lit = bright ? 1 : shade(n[i * 3], n[i * 3 + 1], n[i * 3 + 2]) * (night ? .28 : 1);
            s[i] = new double[] {w / 2.0 + (x * fx[0] + y * fx[1] + q * fx[2]) / dz * zoom, h / 2.0 - (x * fy[0] + y * fy[1] + q * fy[2]) / dz * zoom, dz, uv[i * 2], uv[i * 2 + 1], lit};
        }
        BufferedImage im = tex(t);
        tri(s[0], s[1], s[2], im, tint, bright);
        tri(s[0], s[2], s[3], im, tint, bright);
    };

    static double shade(double x, double y, double z) { return Math.min(1, x * x * .6 + y * y * (y > 0 ? 1 : .5) + z * z * .8); }

    void tri(double[] a, double[] b, double[] d, BufferedImage im, int tint, boolean bright) {
        int x0 = (int) Math.max(0, Math.min(a[0], Math.min(b[0], d[0]))), x1 = (int) Math.min(w - 1, Math.max(a[0], Math.max(b[0], d[0])) + 1);
        int y0 = (int) Math.max(0, Math.min(a[1], Math.min(b[1], d[1]))), y1 = (int) Math.min(h - 1, Math.max(a[1], Math.max(b[1], d[1])) + 1);
        double D = (b[1] - d[1]) * (a[0] - d[0]) + (d[0] - b[0]) * (a[1] - d[1]);
        if (Math.abs(D) < 1e-9) return;
        int tw = im.getWidth(), th = im.getHeight();
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            double l1 = ((b[1] - d[1]) * (x + .5 - d[0]) + (d[0] - b[0]) * (y + .5 - d[1])) / D, l2 = ((d[1] - a[1]) * (x + .5 - d[0]) + (a[0] - d[0]) * (y + .5 - d[1])) / D, l3 = 1 - l1 - l2;
            if (l1 < -1e-7 || l2 < -1e-7 || l3 < -1e-7) continue;
            double iz = l1 / a[2] + l2 / b[2] + l3 / d[2], q = 1 / iz;
            int i = y * w + x;
            if (q >= z[i]) continue;
            double u = (l1 * a[3] / a[2] + l2 * b[3] / b[2] + l3 * d[3] / d[2]) * q, v = (l1 * a[4] / a[2] + l2 * b[4] / b[2] + l3 * d[4] / d[2]) * q, lit = (l1 * a[5] / a[2] + l2 * b[5] / b[2] + l3 * d[5] / d[2]) * q;
            int px = im.getRGB(Math.min(tw - 1, Math.max(0, (int) (u * tw))), Math.min(th - 1, Math.max(0, (int) (v * th))));
            if ((px >>> 24) < 128) continue;
            z[i] = (float) q;
            for (int e = 0; e < 3; e++) {
                float val = (px >> (16 - 8 * e) & 255) / 255F * (tint >> (16 - 8 * e) & 255) / 255F * (float) lit;
                c[i * 3 + e] = val;
                bloom[i * 3 + e] = bright ? val : 0;
            }
        }
    }

    void save(String f) throws Exception {
        BufferedImage o = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        float[] s = new float[W * H * 3], b = new float[W * H * 3];
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) for (int e = 0; e < 3; e++) {
            float t = 0, u = 0;
            for (int j = 0; j < SS; j++) for (int i = 0; i < SS; i++) { int k = ((y * SS + j) * w + x * SS + i) * 3 + e; t += Math.min(1, c[k]); u += bloom[k]; }
            s[(y * W + x) * 3 + e] = t / SS / SS; b[(y * W + x) * 3 + e] = u / SS / SS;
        }
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) { int v = 0; for (int e = 0; e < 3; e++) v = v << 8 | (int) (Math.min(1, s[(y * W + x) * 3 + e]) * 255); o.setRGB(x, y, v); }
        ImageIO.write(o, "png", new File(f));
    }

    static Kind[] layout(int n) {
        Kind[] k = new Kind[n];
        Arrays.fill(k, Kind.PIPE);
        for (int i = 0; i < 4; i++) k[(i * n / 4 + n / 8) % n] = Kind.MAGNET;
        k[n / 2] = Kind.DETECTOR; k[n / 2 - 1] = k[n / 2 + 1] = null;
        k[2] = Kind.INJECTOR; k[n - 2] = Kind.PUMP; k[4] = Kind.CAVITY; k[5] = Kind.CAVITY; k[n - 4] = Kind.CAVITY; k[n - 5] = Kind.CAVITY;
        if (n > 20) { k[7] = Kind.CAVITY; k[n - 7] = Kind.PUMP; }
        return k;
    }

    void ring(RingShape s, Kind[] k, double open, int burnt) {
        RingMesh m = new RingMesh(sink, s);
        for (int i = 0; i < s.slots; i++) {
            if (k[i] == null) continue;
            if (k[i] == Kind.DETECTOR) m.detector(i, open, 1, 1, .3, 1, false, false);
            else m.piece(i, k[i], i == burnt, 1, k[s.wrap(i - 1)] == null, k[s.wrap(i + 1)] == null);
        }
    }

    public static void main(String[] a) throws Exception {
        dir = a[0];
        Set<String> want = new HashSet<>(Arrays.asList(a).subList(2, a.length));
        RingShape s = new RingShape(24, 0), t = new RingShape(16, 0);
        if (want.isEmpty() || want.contains("whole")) { RingPreview v = new RingPreview(new double[] {24, 15, 19}, new double[] {-1, -2, -1}, 46, false); v.ground(s, 0, 0); v.ring(s, layout(24), 0, -1); v.save(a[1] + "/whole.png"); System.out.println("whole " + v.quads + " quads"); }
        if (want.isEmpty() || want.contains("near")) { RingPreview v = new RingPreview(new double[] {17.5, 1.2, 7}, new double[] {5, -.6, 10.5}, 62, false); v.ground(s, 0, 0); v.ring(s, layout(24), 0, -1); v.save(a[1] + "/near.png"); }
        if (want.isEmpty() || want.contains("hall")) { RingPreview v = new RingPreview(new double[] {-22, 3.4, 6}, new double[] {-11, -.4, 0}, 55, false); v.ground(s, 0, 0); v.ring(s, layout(24), 0, -1); v.save(a[1] + "/hall.png"); }
        if (want.isEmpty() || want.contains("open")) { RingPreview v = new RingPreview(new double[] {-20, 2.6, 5}, new double[] {-11.4, -.4, 0}, 55, true); v.ring(s, layout(24), 1, -1); v.save(a[1] + "/open.png"); }
        if (want.isEmpty() || want.contains("night")) { RingPreview v = new RingPreview(new double[] {17, 5, -13}, new double[] {-2, -1, 2}, 60, true); v.ring(s, layout(24), .8, -1); v.save(a[1] + "/night.png"); }
        if (want.contains("parts")) {
            RingShape l = new RingShape(32, 0);
            Kind[] all = new Kind[32];
            Kind[] show = {Kind.PIPE, Kind.PIPE, Kind.MAGNET, Kind.CAVITY, Kind.PUMP, Kind.INJECTOR};
            for (int i = 0; i < 6; i++) all[(32 + i - 3) % 32] = show[i];
            RingPreview v = new RingPreview(new double[] {l.radius + 12, 3, 0}, new double[] {l.radius - 2, -.4, 0}, 62, false); v.ground(l, 0, 0); v.ring(l, all, 0, 30); v.save(a[1] + "/parts.png");
        }
    }
    static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    static double[] cross(double[] a, double[] b) { return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }
    static double[] norm(double[] a) { double l = Math.sqrt(dot(a, a)); return new double[] {a[0] / l, a[1] / l, a[2] / l}; }
}
