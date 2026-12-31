package works.halden.collider.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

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

    /** A soft line of light between two places, w wide, seen from every side. */
    static void line(PoseStack.Pose pose, VertexConsumer out, float[] a, float[] b, float w, int c0, int c1) {
        float dx = b[0] - a[0], dz = b[2] - a[2], l = Math.max(1e-5F, (float) Math.sqrt(dx * dx + dz * dz)), nx = -dz / l * w, nz = dx / l * w;
        int e0 = c0 & 0xFFFFFF, e1 = c1 & 0xFFFFFF;
        for (int s = -1; s <= 1; s += 2) {
            quad(pose, out, new float[] {a[0], a[1], a[2], b[0], b[1], b[2], b[0], b[1] + s * w, b[2], a[0], a[1] + s * w, a[2]}, c0, c1, e1, e0);
            quad(pose, out, new float[] {a[0], a[1], a[2], b[0], b[1], b[2], b[0] + s * nx, b[1], b[2] + s * nz, a[0] + s * nx, a[1], a[2] + s * nz}, c0, c1, e1, e0);
        }
    }
}
