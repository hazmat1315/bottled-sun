import org.joml.*;
import works.halden.replay.core.*;

/** A small software renderer with the same matrices and the same quads as the game. */
final class Raster {
    final int w, h;
    final int[] rgb;
    final float[] depth;
    final JarBook book;

    Raster(int w, int h, JarBook book) {
        this.w = w; this.h = h; this.book = book;
        rgb = new int[w * h]; depth = new float[w * h];
    }

    void clear(int top, int bottom) {
        java.util.Arrays.fill(depth, -1e9f);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) rgb[y * w + x] = mix(top, bottom, (float) y / h);
    }

    static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s < 24; s += 8) r |= (int) ((a >> s & 255) * (1 - t) + (b >> s & 255) * t) << s;
        return r;
    }

    int draw(Show show, Mesher mesher, Camera cam, boolean glassToo) {
        Matrix4f m = cam.view(w, h).translate((float) -cam.middleX(), -cam.middleY(), (float) -cam.middleZ());
        int[] n = {0};
        Rect r = show.rect();
        for (int pass = 0; pass < 2; pass++) {
            boolean g = pass == 1;
            for (int cz = r.z(); cz < r.z() + r.h(); cz++) for (int cx = r.x(); cx < r.x() + r.w(); cx++)
                n[0] += mesher.tile(show, cx, cz, false, (glass, x, y, z, sy, q, s) -> { if (glass == g) quad(m, x, y, z, sy, 1, q, s, glass); });
            for (Show.Popping p : show.pops()) {
                float k = show.size(p);
                if (k > 0) mesher.loose(show, p, (glass, x, y, z, sy, q, s) -> { if (glass == g) quad(m, x, y, z, sy, k, q, s, glass); });
            }
        }
        return n[0] / 2;
    }

    final Vector3f[] v = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};

    void quad(Matrix4f m, float x, float y, float z, float sy, float k, Shape.Quad q, float[] s, boolean glass) {
        for (int i = 0; i < 4; i++) m.transformPosition(x + .5f + (q.p()[i * 3] - .5f) * k, y + q.p()[i * 3 + 1] * sy * k, z + .5f + (q.p()[i * 3 + 2] - .5f) * k, v[i]);
        tri(0, 1, 2, q, s, glass);
        tri(0, 2, 3, q, s, glass);
    }

    void tri(int a, int b, int c, Shape.Quad q, float[] s, boolean glass) {
        Vector3f A = v[a], B = v[b], C = v[c];
        float area = (B.x - A.x) * (C.y - A.y) - (B.y - A.y) * (C.x - A.x);
        if (java.lang.Math.abs(area) < 1e-4) return;
        int x0 = java.lang.Math.max(0, (int) java.lang.Math.min(A.x, java.lang.Math.min(B.x, C.x))), x1 = java.lang.Math.min(w - 1, (int) java.lang.Math.max(A.x, java.lang.Math.max(B.x, C.x)) + 1);
        int y0 = java.lang.Math.max(0, (int) java.lang.Math.min(A.y, java.lang.Math.min(B.y, C.y))), y1 = java.lang.Math.min(h - 1, (int) java.lang.Math.max(A.y, java.lang.Math.max(B.y, C.y)) + 1);
        for (int py = y0; py <= y1; py++) for (int px = x0; px <= x1; px++) {
            float X = px + .5f, Y = py + .5f;
            float wb = ((X - A.x) * (C.y - A.y) - (Y - A.y) * (C.x - A.x)) / area, wc = ((B.x - A.x) * (Y - A.y) - (B.y - A.y) * (X - A.x)) / area, wa = 1 - wb - wc;
            if (wa < 0 || wb < 0 || wc < 0) continue;
            float d = wa * A.z + wb * B.z + wc * C.z;
            int i = py * w + px;
            if (d < depth[i]) continue;
            int tu = (int) ((wa * q.uv()[a * 2] + wb * q.uv()[b * 2] + wc * q.uv()[c * 2]) * JarBook.SIZE), tv = (int) ((wa * q.uv()[a * 2 + 1] + wb * q.uv()[b * 2 + 1] + wc * q.uv()[c * 2 + 1]) * JarBook.SIZE);
            int t = book.atlas[java.lang.Math.min(tv, JarBook.SIZE - 1) * JarBook.SIZE + java.lang.Math.min(tu, JarBook.SIZE - 1)], al = t >>> 24;
            if (al < 26) continue;
            float light = wa * s[a] + wb * s[b] + wc * s[c];
            int out = 0;
            for (int sh = 0; sh < 24; sh += 8) {
                float col = java.lang.Math.min(255, (t >> sh & 255) * (q.rgb() >> sh & 255) / 255f * light);
                if (glass) { float o = al / 255f; col = col * o + (rgb[i] >> sh & 255) * (1 - o); }
                out |= (int) col << sh;
            }
            rgb[i] = out;
            depth[i] = d;
        }
    }

    int[] half() {
        int[] o = new int[w / 2 * (h / 2)];
        for (int y = 0; y < h / 2; y++) for (int x = 0; x < w / 2; x++) {
            int r = 0;
            for (int s = 0; s < 24; s += 8) r |= ((rgb[y * 2 * w + x * 2] >> s & 255) + (rgb[y * 2 * w + x * 2 + 1] >> s & 255) + (rgb[(y * 2 + 1) * w + x * 2] >> s & 255) + (rgb[(y * 2 + 1) * w + x * 2 + 1] >> s & 255)) / 4 << s;
            o[y * (w / 2) + x] = r;
        }
        return o;
    }
}
