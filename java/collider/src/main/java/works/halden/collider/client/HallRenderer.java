package works.halden.collider.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import works.halden.collider.DetectorBlockEntity;
import works.halden.collider.HaldenCollider;

/** Draws the big barrel in place of the 120 shell blocks, and opens it like an onion when something happens inside. */
final class HallRenderer implements BlockEntityRenderer<DetectorBlockEntity> {
    private static final Map<String, RenderType> TYPES = new HashMap<>();
    private static final int FAR = 160;
    private static final int NEAR = 40;

    /** How far the barrel is open, remembered from frame to frame. */
    private static final class Doors {
        float open;
        double last = Double.NaN;
    }

    HallRenderer(BlockEntityRendererProvider.Context context) {}

    private static RenderType type(String texture) {
        return TYPES.computeIfAbsent(texture, t -> RenderType.entityCutout(HaldenCollider.id("textures/" + t + ".png")));
    }

    @Override
    public void render(DetectorBlockEntity hall, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = hall.getLevel();
        if (level == null || !hall.isFormed()) return;
        Doors doors = hall.clientState instanceof Doors d ? d : new Doors();
        hall.clientState = doors;
        double now = level.getGameTime() + partial;
        float since = (float) (now - hall.eventTime);
        float passed = Double.isNaN(doors.last) ? 0 : (float) Mth.clamp(now - doors.last, 0, 10);
        doors.last = now;
        boolean busy = since < (hall.eventFinal ? 48 : 60);
        doors.open += ((busy ? 1 : 0) - doors.open) * (1 - (float) Math.exp(-passed * (busy ? 0.09 : 0.06)));
        if (!busy && doors.open < 0.004F) doors.open = 0;

        int bright = around(level, hall.getBlockPos());
        double distance = Vec3.atCenterOf(hall.getBlockPos()).distanceTo(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        if (hall.axis() == Direction.Axis.X) pose.mulPose(Axis.YP.rotationDegrees(90));
        PoseStack.Pose at = pose.last();
        HallMesh.Sink sink = new HallMesh.Sink() {
            private String texture;
            private VertexConsumer out;

            @Override
            public void quad(String t, float[] p, float[] uv, float nx, float ny, float nz) {
                if (!t.equals(texture)) {
                    texture = t;
                    out = buffers.getBuffer(type(t));
                }
                for (int i = 0; i < 4; i++) {
                    out.addVertex(at, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]).setColor(-1).setUv(uv[i * 2], uv[i * 2 + 1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(bright).setNormal(at, nx, ny, nz);
                }
            }

            @Override
            public void glow(float[] p, int c0, int c1, int c2, int c3) {
                if (!"glow".equals(texture)) {
                    texture = "glow";
                    out = buffers.getBuffer(Glow.TYPE);
                }
                Glow.quad(at, out, p, c0, c1, c2, c3);
            }
        };
        float ease = doors.open * doors.open * (3 - 2 * doors.open);
        HallMesh.hall(sink, ease, distance < NEAR);
        if (since < 60) HallMesh.tracks(sink, hall.eventSeed, since, ease, hall.eventFinal);
        pose.popPose();
    }

    /** The middle block sits in the dark, so the light comes from outside the hall. */
    private static int around(Level level, BlockPos p) {
        int block = 0, sky = 0;
        for (Direction d : Direction.values()) {
            if (d == Direction.DOWN) continue;
            int l = LevelRenderer.getLightColor(level, p.relative(d, 3));
            block = Math.max(block, LightTexture.block(l));
            sky = Math.max(sky, LightTexture.sky(l));
        }
        return LightTexture.pack(block, sky);
    }

    @Override
    public boolean shouldRenderOffScreen(DetectorBlockEntity hall) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return FAR;
    }

    @Override
    public AABB getRenderBoundingBox(DetectorBlockEntity hall) {
        return new AABB(hall.getBlockPos()).inflate(3.5);
    }
}
