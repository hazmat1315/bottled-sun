package works.halden.collider.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import works.halden.collider.ControllerBlockEntity;

/** The beads of light that chase each other round the ring, and the marker on a faulty block. Only what is near is drawn. */
final class RingRenderer implements BlockEntityRenderer<ControllerBlockEntity> {
    private static final double NEAR = 44;
    private static final double CLOSE = 22;
    private static final int GAP = 7;
    private static final float HEIGHT = 0.5F;

    RingRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ControllerBlockEntity desk, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        DeskClient c = DeskClient.of(desk);
        BlockPos origin = desk.getBlockPos();
        Minecraft mc = Minecraft.getInstance();
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        Quaternionf camera = mc.gameRenderer.getMainCamera().rotation();
        if (c.marked(desk) != null) marker(c.marked(desk), origin, pose, buffers, desk.getLevel().getGameTime() + partial);
        float power = Mth.lerp(partial, c.glowBefore, c.glow);
        List<BlockPos> path = c.path(desk);
        int n = path.size();
        if (!desk.closed || n < 2 || power < 0.02F) return;
        VertexConsumer out = buffers.getBuffer(Glow.TYPE);
        PoseStack.Pose at = pose.last();
        int colour = colour(desk.beam);
        double clock = Mth.lerp(partial, c.clockBefore, c.clock);

        // the beam itself, through the windows of the pipes
        for (int i = 0; i < n; i++) {
            BlockPos p = path.get(i), next = path.get((i + 1) % n);
            if (eye.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) > CLOSE * CLOSE) continue;
            float x = p.getX() - origin.getX() + 0.5F, z = p.getZ() - origin.getZ() + 0.5F;
            Glow.beam(at, out, x, z, x + next.getX() - p.getX(), z + next.getZ() - p.getZ(), HEIGHT, 0.05F, colour, 0.35F + 0.4F * power);
        }
        // the beads, each with a short tail
        int beads = Math.max(2, n / GAP);
        double apart = (double) n / beads;
        float[] q = new float[2];
        for (int b = 0; b < beads; b++) {
            double s = Mth.positiveModulo(clock + b * apart, n);
            BlockPos p = path.get(Math.min(n - 1, (int) s));
            if (eye.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) > NEAR * NEAR) continue;
            for (int tail = 0; tail < 4; tail++) {
                place(path, Mth.positiveModulo(s - tail * 0.28, n), q);
                float k = 1 - tail * 0.23F;
                Glow.ball(at, out, camera, q[0] - origin.getX(), HEIGHT, q[1] - origin.getZ(), (0.34F + 0.16F * power) * k, colour, (0.25F + 0.55F * power) * k * k);
            }
            place(path, s, q);
            Glow.ball(at, out, camera, q[0] - origin.getX(), HEIGHT, q[1] - origin.getZ(), 0.15F, 0xFFFFFF, 0.5F + 0.5F * power);
        }
    }

    /** Where the beam is after s blocks. Corners are rounded. */
    private static void place(List<BlockPos> path, double s, float[] out) {
        int n = path.size(), i = Math.min(n - 1, (int) s);
        float t = (float) (s - i), u = 1 - t;
        BlockPos p = path.get(i), before = path.get((i + n - 1) % n), after = path.get((i + 1) % n);
        float x = p.getX() + 0.5F, z = p.getZ() + 0.5F;
        float ax = x + (before.getX() - p.getX()) * 0.5F, az = z + (before.getZ() - p.getZ()) * 0.5F, bx = x + (after.getX() - p.getX()) * 0.5F, bz = z + (after.getZ() - p.getZ()) * 0.5F;
        out[0] = u * u * ax + 2 * u * t * x + t * t * bx;
        out[1] = u * u * az + 2 * u * t * z + t * t * bz;
    }

    /** Cyan for a small ring, then violet, then nearly white. */
    static int colour(float tev) {
        float t = Mth.clamp(tev / 120F, 0, 2);
        return t < 1 ? mix(0x40D8FF, 0xA060FF, t) : mix(0xA060FF, 0xFFC8F0, t - 1);
    }

    private static int mix(int a, int b, float t) {
        int r = (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255), l = (int) Mth.lerp(t, a & 255, b & 255);
        return r << 16 | g << 8 | l;
    }

    private static void marker(BlockPos p, BlockPos origin, PoseStack pose, MultiBufferSource buffers, double time) {
        VertexConsumer out = buffers.getBuffer(Glow.THROUGH);
        PoseStack.Pose at = pose.last();
        float x = p.getX() - origin.getX(), y = p.getY() - origin.getY(), z = p.getZ() - origin.getZ(), g = 0.06F;
        float a = 0.22F + 0.14F * (float) Math.sin(time * 0.3);
        int c = HallMesh.alpha(0xFF5040, a), far = 0xFF5040;
        float x0 = x - g, x1 = x + 1 + g, y0 = y - g, y1 = y + 1 + g, z0 = z - g, z1 = z + 1 + g;
        Glow.quad(at, out, new float[] {x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, c, c, c, c);
        Glow.quad(at, out, new float[] {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, c, c, c, c);
        Glow.quad(at, out, new float[] {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, c, c, c, c);
        Glow.quad(at, out, new float[] {x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0}, c, c, c, c);
        Glow.quad(at, out, new float[] {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}, c, c, c, c);
        // a column of light above it, so that it can be found from the other side of the ring
        int s = HallMesh.alpha(0xFF5040, 0.45F);
        float h = 24, m = 0.12F;
        Glow.quad(at, out, new float[] {x + 0.5F - m, y1, z + 0.5F, x + 0.5F + m, y1, z + 0.5F, x + 0.5F + m, y1 + h, z + 0.5F, x + 0.5F - m, y1 + h, z + 0.5F}, s, s, far, far);
        Glow.quad(at, out, new float[] {x + 0.5F, y1, z + 0.5F - m, x + 0.5F, y1, z + 0.5F + m, x + 0.5F, y1 + h, z + 0.5F + m, x + 0.5F, y1 + h, z + 0.5F - m}, s, s, far, far);
    }

    @Override
    public boolean shouldRenderOffScreen(ControllerBlockEntity desk) {
        return true; // the ring may be in view when the desk is not
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public boolean shouldRender(ControllerBlockEntity desk, Vec3 eye) {
        return DeskClient.of(desk).box(desk).inflate(NEAR).contains(eye) || DeskClient.of(desk).marked(desk) != null;
    }

    @Override
    public AABB getRenderBoundingBox(ControllerBlockEntity desk) {
        DeskClient c = DeskClient.of(desk);
        BlockPos m = c.marked(desk);
        AABB box = c.box(desk);
        return m == null ? box : box.minmax(new AABB(m).expandTowards(0, 25, 0));
    }
}
