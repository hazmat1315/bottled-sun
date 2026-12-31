package works.halden.collider.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;
import works.halden.collider.Aim;
import works.halden.collider.ControllerBlock;
import works.halden.collider.ControllerBlockEntity;
import works.halden.collider.DetectorBlockEntity;
import works.halden.collider.Index;
import works.halden.collider.Kind;
import works.halden.collider.PartItem;
import works.halden.collider.RingShape;

/**
 * Everything about the ring that moves: rings of light racing round it, the detector sliding open, the small picture over
 * the desk, and the outline of the pieces that are still missing. The still parts are in RingGeometry.
 */
final class RingRenderer implements BlockEntityRenderer<ControllerBlockEntity> {
    private static final double NEAR = 72;
    private static final double Q = Math.PI / 2;
    private static final int CYAN = 0x60E8FF, RED = 0xFF5040;

    RingRenderer(BlockEntityRendererProvider.Context context) {}

    /** Only for Ponder scenes. In the world a desk that was never in view would not be drawn at all, and the ring with it, so there everything goes through world(). */
    @Override
    public void render(ControllerBlockEntity desk, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!DeskClient.real(desk)) draw(desk, partial, pose, buffers, light);
    }

    /** After the block entities: every ring that can be seen. */
    static void world(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 eye = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = null;
        for (ControllerBlockEntity desk : Index.desks(mc.level)) {
            if (desk.isRemoved() || !event.getFrustum().isVisible(box(desk)) || !box(desk).inflate(200).contains(eye)) continue;
            if (buffers == null) buffers = mc.renderBuffers().bufferSource();
            BlockPos p = desk.getBlockPos();
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(p.getX() - eye.x, p.getY() - eye.y, p.getZ() - eye.z);
            draw(desk, event.getPartialTick().getGameTimeDeltaPartialTick(false), pose, buffers, LevelRenderer.getLightColor(mc.level, p.above()));
            pose.popPose();
        }
        if (buffers == null) return;
        buffers.endBatch(RenderType.cutout());
        buffers.endBatch(Glow.TYPE);
        buffers.endBatch(Glow.THROUGH);
    }

    private static void draw(ControllerBlockEntity desk, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        DeskClient c = DeskClient.of(desk);
        Minecraft mc = Minecraft.getInstance();
        boolean real = DeskClient.real(desk);
        BlockPos o = desk.getBlockPos(), m = desk.centre();
        RingShape ring = desk.shape();
        c.box(desk); // makes sure that everything is up to date
        double time = desk.getLevel().getGameTime() + partial;
        if (c.marked(desk) != null) marker(c.marked(desk), o, pose, buffers, time);
        float power = Mth.lerp(partial, c.glowBefore, c.glow);
        int colour = colour(desk.beam);
        double clock = Mth.lerp(partial, c.clockBefore, c.clock);

        pose.pushPose();
        pose.translate(m.getX() - o.getX() + 0.5, m.getY() - o.getY() + 0.5, m.getZ() - o.getZ() + 0.5);
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition().subtract(m.getX() + 0.5, m.getY() + 0.5, m.getZ() + 0.5);
        PoseStack.Pose at = pose.last();
        RingGeometry.Light lit = (x, y, z) -> real ? LevelRenderer.getLightColor(desk.getLevel(), BlockPos.containing(m.getX() + 0.5 + x, m.getY() + 0.5 + y, m.getZ() + 0.5 + z)) : light;
        RingMesh mesh = new RingMesh(new RingMesh.Sink() {
            private VertexConsumer out;

            @Override
            public void quad(String t, float[] p, float[] uv, float[] n, int tint, boolean bright) {
                if (out == null) out = buffers.getBuffer(RenderType.cutout());
                RingGeometry.quad(out, at, t, p, uv, n, tint, bright, 0, 0, 0, lit);
            }
        }, ring);
        if (!real) for (int i = 0; i < ring.slots; i++) {
            Kind k = desk.shownKind(i);
            if (k != null && k != Kind.DETECTOR) mesh.piece(i, k, desk.shownBurnt(i), c.stand(i), desk.shownGap(ring.wrap(i - 1)), desk.shownGap(ring.wrap(i + 1)));
        }
        float passed = Double.isNaN(c.openTime) ? 0 : (float) Mth.clamp(time - c.openTime, 0, 10);
        c.openTime = time;
        for (int i = 0; i < ring.slots; i++) if (desk.shownKind(i) == Kind.DETECTOR) detector(desk, c, mesh, ring, i, pose, buffers, time, passed, power, clock, real, eye);

        VertexConsumer glow = buffers.getBuffer(Glow.TYPE);
        if (desk.closed && power > 0.02F) race(desk, ring, at, glow, eye, real, power, clock, colour);
        if (!desk.closed) plan(desk, c, ring, at, glow, eye, real ? mc.player : null, time, real);
        pose.popPose();
        picture(desk, ring, pose, glow, power, clock, colour, time);
    }

    // ================================================================ the detector
    private static void detector(ControllerBlockEntity desk, DeskClient c, RingMesh mesh, RingShape ring, int slot, PoseStack pose, MultiBufferSource buffers, double time, float passed, float power, double clock, boolean real, Vec3 eye) {
        double a = ring.angle(slot, 0);
        if (real && eye.distanceToSqr(ring.x(a), 0, ring.z(a)) > 200 * 200) return;
        DetectorBlockEntity hall = desk.getLevel().getBlockEntity(desk.core(slot)) instanceof DetectorBlockEntity d ? d : null;
        float shells = hall == null || hall.isFormed() ? 1 : (float) hall.shells / DetectorBlockEntity.SHELLS, yokes = hall == null || hall.isFormed() ? 1 : (float) hall.yokes / DetectorBlockEntity.YOKES;
        float since = hall == null ? 1000 : (float) (time - hall.eventTime);
        boolean busy = hall != null && since < (hall.eventFinal ? 48 : 60);
        float open = c.open[slot];
        open += ((busy ? 1 : 0) - open) * (1 - (float) Math.exp(-passed * (busy ? 0.09 : 0.06)));
        c.open[slot] = open = !busy && open < 0.004F ? 0 : open;
        float ease = open * open * (3 - 2 * open);
        mesh.detector(slot, ease, shells, yokes, clock * 0.06 * (0.3 + power), Math.max(1, c.stand(slot)), desk.shownGap(ring.wrap(slot - 2)), desk.shownGap(ring.wrap(slot + 2)));
        if (hall == null || since > 60 || since < 0) return;
        pose.pushPose();
        pose.translate(ring.x(a), 0, ring.z(a));
        pose.mulPose(Axis.YP.rotation((float) -a)); // x points out of the ring, z along the tube
        PoseStack.Pose at = pose.last();
        VertexConsumer out = buffers.getBuffer(Glow.TYPE);
        Sparks.tracks((p, c0, c1, c2, c3) -> Glow.quad(at, out, p, c0, c1, c2, c3), hall.eventSeed, since, ease, hall.eventFinal);
        pose.popPose();
    }

    // ================================================================ the light
    /** A place on the skin: along the slot, round the tube, out from the beam. */
    private static float[] on(RingShape ring, double angle, double round, double out) {
        double r = ring.radius + Math.cos(round) * out;
        return new float[] {(float) (Math.cos(angle) * r), (float) (Math.sin(round) * out), (float) (Math.sin(angle) * r)};
    }

    private static void race(ControllerBlockEntity desk, RingShape ring, PoseStack.Pose at, VertexConsumer out, Vec3 eye, boolean real, float power, double clock, int colour) {
        int n = ring.slots;
        double length = n * RingShape.SLOT;
        // the four grooves light up, and the beam behind the windows
        for (int i = 0; i < n; i++) {
            Kind k = desk.shownKind(i);
            double a = ring.angle(i, 0);
            if (k == null || k == Kind.DETECTOR || real && eye.distanceToSqr(ring.x(a), 0, ring.z(a)) > NEAR * NEAR) continue;
            double beat = 0.5 + 0.5 * Math.sin((clock * 0.35 - i) * 0.8);
            float s = power * (0.25F + 0.3F * (float) beat);
            int c = Sparks.alpha(k == Kind.CAVITY ? 0xB070FF : colour, s);
            double h = RingShape.SLOT / 2 * 0.85 / ring.radius;
            boolean along = k == Kind.PIPE || k == Kind.PUMP || k == Kind.INJECTOR;
            for (int g = 0; g < 4; g++) {
                double r = along ? (g + 0.5) * Q : g * Q;
                Glow.line(at, out, on(ring, a - h, r, 1.47), on(ring, a, r, 1.47), 0.3F, c, c);
                Glow.line(at, out, on(ring, a, r, 1.47), on(ring, a + h, r, 1.47), 0.3F, c, c);
            }
            if (k == Kind.PIPE && i % 2 == 0) for (int g = 0; g < 2; g++) {
                int w = Sparks.alpha(0xFFFFFF, power * 0.8F);
                Glow.line(at, out, on(ring, a - h * 0.75, g * Math.PI, 1.2), on(ring, a + h * 0.75, g * Math.PI, 1.2), 0.14F, w, w);
            }
        }
        // hoops of light that chase each other round, each with a tail
        int hoops = Math.max(3, n / 5);
        for (int b = 0; b < hoops; b++) {
            double s = Mth.positiveModulo(clock + b * length / hoops, length), a = ring.angle(0, s);
            if (real && eye.distanceToSqr(ring.x(a), 0, ring.z(a)) > NEAR * NEAR) continue;
            int slot = (int) Mth.positiveModulo(Math.floor(s / RingShape.SLOT + 0.5), n);
            Kind here = desk.shownKind(slot);
            double r = here == null || here == Kind.DETECTOR ? 2.72 : 1.78;
            hoop(ring, at, out, a, r, (0.5 + 2.6 * power) / ring.radius, colour, 0.25F + 0.6F * power);
        }
    }

    /** A bright hoop round the tube with a tail behind it. */
    private static void hoop(RingShape ring, PoseStack.Pose at, VertexConsumer out, double a, double r, double tail, int colour, float alpha) {
        int mid = Sparks.alpha(colour, alpha), white = Sparks.alpha(0xFFFFFF, alpha), none = colour & 0xFFFFFF;
        double front = 0.16 / ring.radius;
        int sides = 20;
        for (int i = 0; i < sides; i++) {
            double x = Math.PI * 2 * i / sides, y = Math.PI * 2 * (i + 1) / sides;
            float[] p = on(ring, a, x, r), q = on(ring, a, y, r), p1 = on(ring, a - tail, x, r - 0.05), q1 = on(ring, a - tail, y, r - 0.05), p2 = on(ring, a + front, x, r), q2 = on(ring, a + front, y, r);
            Glow.quad(at, out, join(p, q, q1, p1), mid, mid, none, none);
            Glow.quad(at, out, join(p, q, q2, p2), white, white, none, none);
        }
    }

    private static float[] join(float[] a, float[] b, float[] c, float[] d) {
        return new float[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]};
    }

    // ================================================================ what is still missing
    private static void plan(ControllerBlockEntity desk, DeskClient c, RingShape ring, PoseStack.Pose at, VertexConsumer out, Vec3 eye, LocalPlayer player, double time, boolean real) {
        PartItem held = player == null ? null : player.getMainHandItem().getItem() instanceof PartItem a ? a : player.getOffhandItem().getItem() instanceof PartItem b ? b : null;
        boolean full = held != null || time < c.showUntil || !real;
        Aim aim = held == null || full && eye.lengthSqr() > (ring.radius + 20) * (ring.radius + 20) ? null : Aim.at(desk.getLevel(), player, held.kind);
        if (aim != null && aim.desk() != desk) aim = null;
        double h = RingShape.SLOT / 2 / ring.radius;
        for (int i = 0; i < ring.slots; i++) {
            if (!desk.shownGap(i)) continue;
            double a = ring.angle(i, 0), d = eye.distanceTo(new Vec3(ring.x(a), 0, ring.z(a)));
            if (real && d > 110) continue;
            float near = !real ? 1 : (float) Mth.clamp(1.4 - d / 90, 0.15, 1), s = (full ? 0.5F : 0.16F) * near * (0.85F + 0.15F * (float) Math.sin(time * 0.12 - i * 0.5));
            int colour = real && full && c.blocked(desk, i) ? RED : CYAN, col = Sparks.alpha(colour, s);
            float w = full ? 0.07F : 0.05F;
            for (int g = 0; g < 4; g++) {
                double r = (g + 0.5) * Q;
                Glow.line(at, out, on(ring, a - h, r, 1.5), on(ring, a, r, 1.5), w, col, col);
                Glow.line(at, out, on(ring, a, r, 1.5), on(ring, a + h, r, 1.5), w, col, col);
            }
            if (!full) continue;
            circle(ring, at, out, a - h, 1.5, 0.05F, col);
            if (desk.shownGap(ring.wrap(i + 1)) ) continue;
            circle(ring, at, out, a + h, 1.5, 0.05F, col);
        }
        if (aim == null) return;
        // the piece that a click would put here
        int reach = held.kind == Kind.DETECTOR ? 1 : 0;
        boolean bad = !desk.free(aim.slot(), held.kind) || !desk.obstacles(aim.slot(), held.kind).isEmpty();
        double r = reach > 0 ? 2.45 : 1.52, a = ring.angle(aim.slot(), 0), half = h * (1 + 2 * reach);
        int skin = Sparks.alpha(bad ? RED : CYAN, 0.14F + 0.05F * (float) Math.sin(time * 0.25)), line = Sparks.alpha(bad ? RED : 0xC8FAFF, 0.9F);
        for (int k = 0; k < 3; k++) for (int i = 0; i < 16; i++) {
            double x = Math.PI * i / 8, y = Math.PI * (i + 1) / 8, s0 = a - half + 2 * half * k / 3, s1 = a - half + 2 * half * (k + 1) / 3;
            Glow.quad(at, out, join(on(ring, s0, x, r), on(ring, s0, y, r), on(ring, s1, y, r), on(ring, s1, x, r)), skin, skin, skin, skin);
        }
        circle(ring, at, out, a - half, r, 0.08F, line);
        circle(ring, at, out, a + half, r, 0.08F, line);
    }

    private static void circle(RingShape ring, PoseStack.Pose at, VertexConsumer out, double a, double r, float w, int colour) {
        for (int i = 0; i < 16; i++) {
            float[] p = on(ring, a, Math.PI * i / 8, r - w), q = on(ring, a, Math.PI * (i + 1) / 8, r - w), p1 = on(ring, a, Math.PI * i / 8, r + w), q1 = on(ring, a, Math.PI * (i + 1) / 8, r + w);
            Glow.quad(at, out, join(p, q, q1, p1), colour, colour, colour, colour);
        }
    }

    // ================================================================ the little ring over the desk
    private static final int[] PARTS = {0xA8D8E8, 0x4A8CFF, 0xC890FF, 0xFFFFFF, 0xFFA040, 0xFF6A50, 0x90F0FF};

    private static void picture(ControllerBlockEntity desk, RingShape ring, PoseStack pose, VertexConsumer out, float power, double clock, int colour, double time) {
        pose.pushPose();
        pose.translate(0.5, 1.28 + 0.02 * Math.sin(time * 0.05), 0.5);
        PoseStack.Pose at = pose.last();
        float r = 0.44F;
        for (int i = 0; i < ring.slots; i++) {
            double h = Math.PI / ring.slots * 0.86, a = ring.angle(i, 0);
            Kind k = desk.shownKind(i);
            boolean gap = desk.shownGap(i), fat = k == Kind.DETECTOR;
            if (!gap && k == null) continue;
            if (fat) h *= 3;
            float w = fat ? 0.075F : gap ? 0.012F : 0.042F;
            int c = Sparks.alpha(desk.shownBurnt(i) ? 0xFF7020 : gap ? 0x4090A8 : PARTS[k.ordinal()], gap ? 0.35F : 0.55F);
            for (int s = 0; s < (fat ? 3 : 1); s++) {
                double a0 = a - h + 2 * h * s / (fat ? 3 : 1), a1 = a - h + 2 * h * (s + 1) / (fat ? 3 : 1);
                Glow.line(at, out, new float[] {(float) Math.cos(a0) * r, 0, (float) Math.sin(a0) * r}, new float[] {(float) Math.cos(a1) * r, 0, (float) Math.sin(a1) * r}, w, c, c);
            }
        }
        if (desk.closed && power > 0.02F) for (int b = 0; b < 4; b++) {
            double a = ring.angle(0, clock) + b * Q;
            int c = Sparks.alpha(colour, 0.9F * power);
            Glow.line(at, out, new float[] {(float) Math.cos(a - 0.22) * r, 0, (float) Math.sin(a - 0.22) * r}, new float[] {(float) Math.cos(a) * r, 0, (float) Math.sin(a) * r}, 0.07F, colour & 0xFFFFFF, c);
        }
        // the light it stands in
        int low = Sparks.alpha(0x40C8E8, 0.16F), none = 0x40C8E8;
        for (int i = 0; i < 12; i++) {
            double x = Math.PI * i / 6, y = Math.PI * (i + 1) / 6;
            float cx = (float) Math.cos(x), sx = (float) Math.sin(x), cy = (float) Math.cos(y), sy = (float) Math.sin(y);
            Glow.quad(at, out, new float[] {cx * 0.2F, -0.42F, sx * 0.2F, cy * 0.2F, -0.42F, sy * 0.2F, cy * r, 0, sy * r, cx * r, 0, sx * r}, low, low, none, none);
        }
        pose.popPose();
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

    /** A column of light over a faulty piece, so that it can be found from the other side of the ring. */
    private static void marker(BlockPos p, BlockPos origin, PoseStack pose, MultiBufferSource buffers, double time) {
        VertexConsumer out = buffers.getBuffer(Glow.THROUGH);
        PoseStack.Pose at = pose.last();
        float x = p.getX() - origin.getX() + 0.5F, y = p.getY() - origin.getY() + 0.5F, z = p.getZ() - origin.getZ() + 0.5F, h = 26, m = 0.14F;
        float a = 0.5F + 0.25F * (float) Math.sin(time * 0.3);
        int s = Sparks.alpha(RED, a), far = RED;
        Glow.quad(at, out, new float[] {x - m, y, z, x + m, y, z, x + m, y + h, z, x - m, y + h, z}, s, s, far, far);
        Glow.quad(at, out, new float[] {x, y, z - m, x, y, z + m, x, y + h, z + m, x, y + h, z - m}, s, s, far, far);
        int soft = Sparks.alpha(RED, a * 0.35F);
        for (int i = 0; i < 12; i++) {
            double u = Math.PI * i / 6 + time * 0.03, v = u + Math.PI / 6;
            float r = 2.1F, cu = (float) Math.cos(u) * r, su = (float) Math.sin(u) * r, cv = (float) Math.cos(v) * r, sv = (float) Math.sin(v) * r;
            Glow.quad(at, out, new float[] {x + cu, y - 1.6F, z + su, x + cv, y - 1.6F, z + sv, x + cv, y + 1.8F, z + sv, x + cu, y + 1.8F, z + su}, soft, soft, far, far);
        }
    }

    private static AABB box(ControllerBlockEntity desk) {
        DeskClient c = DeskClient.of(desk);
        BlockPos m = c.marked(desk);
        AABB box = c.box(desk);
        return m == null ? box : box.minmax(new AABB(m).expandTowards(0, 27, 0));
    }

    @Override
    public AABB getRenderBoundingBox(ControllerBlockEntity desk) {
        return DeskClient.real(desk) ? new AABB(desk.getBlockPos()) : AABB.INFINITE;
    }
}
