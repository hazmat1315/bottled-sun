package works.halden.replay.core;

import org.joml.Matrix4f;

/** Looks down on the diorama without perspective. */
public final class Camera {
    public float yaw = (float) Math.toRadians(40), pitch = (float) Math.toRadians(33);
    /** 1 fits what there is to see in the picture. */
    public float zoom = 1, panX, panY;
    private double x, z;
    private float y, span = 160;

    /** Glides towards the site, or cuts to it. */
    public void follow(Show show, float seconds, boolean cut) {
        Rect r = show.rect();
        if (r == null) return;
        float k = cut ? 1 : 1 - (float) Math.exp(-seconds * 1.1);
        float[] f = show.focus();
        x += (f[0] - x) * k;
        z += (f[1] - z) * k;
        y += (show.surface - y) * k;
        span += (f[2] - span) * k;
    }

    public double middleX() {
        return x;
    }

    public float middleY() {
        return y;
    }

    public double middleZ() {
        return z;
    }

    public float scale(float w, float h) {
        double across = span * 1.42, deep = span * 1.42 * Math.sin(pitch) + 46 * Math.cos(pitch);
        return (float) Math.min(w * 0.96 / across, h * 0.9 / deep) * zoom;
    }

    /** World (relative to the middle) to a w by h picture, y down, nearer things with a larger z. */
    public Matrix4f view(float w, float h) {
        float s = scale(w, h);
        return new Matrix4f().translation(w / 2 + panX, h / 2 + panY, 0).scale(s, -s, s).rotateX(pitch).rotateY(yaw);
    }

    public static Matrix4f flat(float w, float h) {
        return new Matrix4f().setOrtho(0, w, h, 0, -6000, 6000);
    }

    public void turn(float dx, float dy) {
        yaw += dx * 0.01F;
        pitch = Math.max(0.2F, Math.min(1.45F, pitch + dy * 0.008F));
    }
}
