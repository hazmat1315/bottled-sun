package works.halden.collider;

import java.io.PrintWriter;
import works.halden.collider.client.HallMesh;

/** Writes the detector barrel as JSON for tools/render_hall.py */
public final class HallCheck {
    static int quads, glows;

    static void dump(String file, float open, int seed, float age, boolean last) throws Exception {
        try (PrintWriter w = new PrintWriter(file)) {
            w.print("[");
            HallMesh.Sink sink = new HallMesh.Sink() {
                boolean first = true;

                @Override
                public void quad(String t, float[] p, float[] uv, float nx, float ny, float nz) {
                    quads++;
                    float ax = p[3] - p[0], ay = p[4] - p[1], az = p[5] - p[2], bx = p[6] - p[0], by = p[7] - p[1], bz = p[8] - p[2];
                    float cx = ay * bz - az * by, cy = az * bx - ax * bz, cz = ax * by - ay * bx;
                    if (cx * nx + cy * ny + cz * nz <= 0) throw new IllegalStateException("inside out: " + t);
                    for (float f : uv) if (f < 0 || f > 1) throw new IllegalStateException("uv " + f + " " + t);
                    out("{\"t\":\"" + t + "\",\"p\":" + java.util.Arrays.toString(p) + ",\"uv\":" + java.util.Arrays.toString(uv) + "}");
                }

                @Override
                public void glow(float[] p, int a, int b, int c, int d) {
                    glows++;
                    out("{\"c\":[" + Integer.toUnsignedLong(a) + "," + Integer.toUnsignedLong(b) + "," + Integer.toUnsignedLong(c) + "," + Integer.toUnsignedLong(d) + "],\"p\":" + java.util.Arrays.toString(p) + "}");
                }

                void out(String x) {
                    w.print((first ? "" : ",\n") + x);
                    first = false;
                }
            };
            HallMesh.hall(sink, open, true);
            HallMesh.tracks(sink, seed, age, open, last);
            w.print("]");
        }
        System.out.println(file + ": " + quads + " quads, " + glows + " glows");
        quads = glows = 0;
    }

    public static void main(String[] a) throws Exception {
        dump(a[0] + "/hall_shut.json", 0, 0, -1, false);
        dump(a[0] + "/hall_half.json", 0.5F, 3, 6, false);
        dump(a[0] + "/hall_open.json", 1, 9, 10, true);
    }
}
