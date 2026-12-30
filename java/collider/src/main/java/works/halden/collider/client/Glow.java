package works.halden.collider.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.joml.Quaternionf;

/** Light: coloured, added to what is behind it, hidden by walls but never hiding anything itself. */
final class Glow extends RenderStateShard {
    static final RenderType TYPE = make("haldencollider_glow", LEQUAL_DEPTH_TEST);
    /** The same, but seen through walls. For the marker on a faulty block. */
    static final RenderType THROUGH = make("haldencollider_marker", NO_DEPTH_TEST);

    private Glow() {
        super("haldencollider", () -> {}, () -> {});
    }

    private static RenderType make(String name, DepthTestStateShard depth) {
        return RenderType.create(name, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, true, RenderType.CompositeState.builder()
                .setShaderState(RENDERTYPE_LIGHTNING_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY).setCullState(NO_CULL).setDepthTestState(depth).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }

    static void quad(PoseStack.Pose pose, VertexConsumer out, float[] p, int c0, int c1, int c2, int c3) {
        out.addVertex(pose, p[0], p[1], p[2]).setColor(c0);
        out.addVertex(pose, p[3], p[4], p[5]).setColor(c1);
        out.addVertex(pose, p[6], p[7], p[8]).setColor(c2);
        out.addVertex(pose, p[9], p[10], p[11]).setColor(c3);
    }

    private static final float[] RIM = new float[16];

    static {
        for (int i = 0; i < 8; i++) {
            RIM[i * 2] = (float) Math.cos(i * Math.PI / 4);
            RIM[i * 2 + 1] = (float) Math.sin(i * Math.PI / 4);
        }
    }

    /** A soft round light that always faces the camera. */
    static void ball(PoseStack.Pose pose, VertexConsumer out, Quaternionf camera, float x, float y, float z, float r, int rgb, float alpha) {
        int mid = HallMesh.alpha(rgb, alpha), edge = rgb & 0xFFFFFF;
        org.joml.Vector3f v = new org.joml.Vector3f();
        for (int i = 0; i < 8; i += 2) {
            out.addVertex(pose, x, y, z).setColor(mid);
            for (int k = 0; k < 3; k++) {
                int j = (i + k) % 8 * 2;
                v.set(RIM[j] * r, RIM[j + 1] * r, 0).rotate(camera);
                out.addVertex(pose, x + v.x, y + v.y, z + v.z).setColor(edge);
            }
        }
    }

    /** A thin line of light along a straight bit of tube. */
    static void beam(PoseStack.Pose pose, VertexConsumer out, float x0, float z0, float x1, float z1, float y, float w, int rgb, float alpha) {
        int mid = HallMesh.alpha(rgb, alpha), edge = rgb & 0xFFFFFF;
        float dx = x1 - x0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dz * dz), nx = -dz / l * w, nz = dx / l * w;
        for (int s = -1; s <= 1; s += 2) {
            quad(pose, out, new float[] {x0, y, z0, x1, y, z1, x1, y + s * w, z1, x0, y + s * w, z0}, mid, mid, edge, edge);
            quad(pose, out, new float[] {x0, y, z0, x1, y, z1, x1 + s * nx, y, z1 + s * nz, x0 + s * nx, y, z0 + s * nz}, mid, mid, edge, edge);
        }
    }
}
