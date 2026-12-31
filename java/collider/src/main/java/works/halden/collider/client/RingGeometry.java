package works.halden.collider.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import works.halden.collider.ControllerBlockEntity;
import works.halden.collider.HaldenCollider;
import works.halden.collider.Kind;
import works.halden.collider.RingShape;

/**
 * Puts the still parts of the ring into the world's own meshes, next to the ordinary blocks. A big ring is tens of thousands
 * of faces, and this way they cost next to nothing: they are worked out once, when a piece comes or goes.
 */
final class RingGeometry {
    /** Everything about a ring that the picture depends on. Never changed once it is made, because other threads read it. */
    record Look(BlockPos centre, RingShape shape, Kind[] kinds, boolean[] gaps, boolean[] burnt, double[] stands, double cable) {}

    private record Job(Look look, int slot) {}

    private static final Map<BlockPos, Look> LOOKS = new HashMap<>();
    private static volatile Map<Long, List<Job>> jobs = Map.of();
    private static Level world;

    private RingGeometry() {}

    // ================================================================ keeping track, on the main thread
    static void show(ControllerBlockEntity desk, Look look) {
        if (desk.getLevel() != world) {
            LOOKS.clear();
            world = desk.getLevel();
        }
        Look old = LOOKS.put(desk.getBlockPos().immutable(), look);
        refresh(old, look);
    }

    static void hide(ControllerBlockEntity desk) {
        if (desk.getLevel() == world) refresh(LOOKS.remove(desk.getBlockPos()), null);
    }

    static void forget() {
        LOOKS.clear();
        jobs = Map.of();
        world = null;
    }

    private static void refresh(Look old, Look now) {
        Map<Long, List<Job>> before = jobs, after = new HashMap<>();
        for (Look l : LOOKS.values()) for (int i = 0; i < l.shape.slots; i++) if (l.kinds[i] != null && l.kinds[i] != Kind.DETECTOR || i == 0 && l.cable > 0) {
            Job j = new Job(l, i);
            for (long s : sections(l, i)) after.computeIfAbsent(s, k -> new ArrayList<>()).add(j);
        }
        jobs = after;
        LevelRenderer renderer = Minecraft.getInstance().levelRenderer;
        for (Look l : new Look[] {old, now}) if (l != null) for (int i = 0; i < l.shape.slots; i++) for (long s : sections(l, i)) {
            if (same(before.get(s), after.get(s), i)) continue;
            renderer.setSectionDirty(SectionPos.x(s), SectionPos.y(s), SectionPos.z(s));
        }
    }

    private static boolean same(List<Job> a, List<Job> b, int slot) {
        if (a == null || b == null) return a == b;
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Job x = a.get(i), y = b.get(i);
            Look p = x.look, q = y.look;
            if (x.slot != y.slot || !p.centre.equals(q.centre) || p.shape != q.shape && p.shape.slots != q.shape.slots || p.kinds[x.slot] != q.kinds[y.slot] || p.burnt[x.slot] != q.burnt[y.slot]
                    || p.gaps[p.shape.wrap(x.slot - 1)] != q.gaps[p.shape.wrap(x.slot - 1)] || p.gaps[p.shape.wrap(x.slot + 1)] != q.gaps[p.shape.wrap(x.slot + 1)]
                    || p.stands[x.slot] != q.stands[y.slot] || p.cable != q.cable) return false;
        }
        return true;
    }

    /** The sections a slot can reach into, legs and all. */
    private static List<Long> sections(Look l, int slot) {
        double a = l.shape.angle(slot, 0), x = l.centre.getX() + 0.5 + l.shape.x(a), z = l.centre.getZ() + 0.5 + l.shape.z(a), y = l.centre.getY() + 0.5, r = slot == 0 ? 6 : 2.7;
        List<Long> out = new ArrayList<>(4);
        for (int sx = SectionPos.blockToSectionCoord(Mth.floor(x - r)); sx <= SectionPos.blockToSectionCoord(Mth.floor(x + r)); sx++)
            for (int sz = SectionPos.blockToSectionCoord(Mth.floor(z - r)); sz <= SectionPos.blockToSectionCoord(Mth.floor(z + r)); sz++)
                for (int sy = SectionPos.blockToSectionCoord(Mth.floor(y - 2 - Math.max(1, l.stands[slot]))); sy <= SectionPos.blockToSectionCoord(Mth.floor(y + 2)); sy++) out.add(SectionPos.asLong(sx, sy, sz));
        return out;
    }

    // ================================================================ drawing, on whatever thread builds the section
    static void add(AddSectionGeometryEvent event) {
        BlockPos o = event.getSectionOrigin();
        List<Job> mine = event.getLevel() == world ? jobs.get(SectionPos.asLong(o)) : null;
        if (mine == null || mine.isEmpty()) return;
        BlockPos origin = o.immutable();
        event.addRenderer(context -> {
            VertexConsumer out = context.getOrCreateChunkBuffer(RenderType.cutout());
            BlockAndTintGetter region = context.getRegion();
            for (Job j : mine) {
                Look l = j.look;
                float x = l.centre.getX() + 0.5F - origin.getX(), y = l.centre.getY() + 0.5F - origin.getY(), z = l.centre.getZ() + 0.5F - origin.getZ();
                RingMesh mesh = new RingMesh((t, p, uv, n, tint, bright) -> {
                    // every face belongs to the section its middle is in
                    // pulled in to the blocks of the tube, because Sodium never builds a section with nothing but air in it
                    float qx = (p[0] + p[3] + p[6] + p[9]) / 4, qy = (p[1] + p[4] + p[7] + p[10]) / 4, qz = (p[2] + p[5] + p[8] + p[11]) / 4;
                    double far = Math.max(1e-3, Math.sqrt(qx * qx + qz * qz)), in = Mth.clamp(far, l.shape.radius - 1, l.shape.radius + 1) / far;
                    float mx = (float) (x + qx * in), my = y + Math.min(qy, 1), mz = (float) (z + qz * in);
                    if (mx < 0 || my < 0 || mz < 0 || mx >= 16 || my >= 16 || mz >= 16) return;
                    quad(out, null, t, p, uv, n, tint, bright, x, y, z, (px, py, pz) -> light(region, origin, px, py, pz));
                }, l.shape);
                Kind k = l.kinds[j.slot];
                if (k != null && k != Kind.DETECTOR) mesh.piece(j.slot, k, l.burnt[j.slot], l.stands[j.slot], l.gaps[l.shape.wrap(j.slot - 1)], l.gaps[l.shape.wrap(j.slot + 1)]);
                if (j.slot == 0 && l.cable > 0) mesh.cable(l.cable);
            }
        });
    }

    private static int light(BlockAndTintGetter region, BlockPos origin, float x, float y, float z) {
        return LevelRenderer.getLightColor(region, BlockPos.containing(origin.getX() + x, origin.getY() + y, origin.getZ() + z));
    }

    interface Light {
        int at(float x, float y, float z);
    }

    /** One face of the ring into any buffer that takes block faces. The game's own shading is baked in, as it is for blocks. */
    static void quad(VertexConsumer out, com.mojang.blaze3d.vertex.PoseStack.Pose pose, String texture, float[] p, float[] uv, float[] n, int tint, boolean bright, float x, float y, float z, Light light) {
        TextureAtlasSprite sprite = sprite(texture);
        // which way round are the corners? Only faces that turn anticlockwise are seen
        float ax = p[3] - p[0], ay = p[4] - p[1], az = p[5] - p[2], bx = p[6] - p[0], by = p[7] - p[1], bz = p[8] - p[2];
        float gx = ay * bz - az * by, gy = az * bx - ax * bz, gz = ax * by - ay * bx;
        boolean turned = gx * (n[0] + n[6]) + gy * (n[1] + n[7]) + gz * (n[2] + n[8]) < 0;
        for (int k = 0; k < 4; k++) {
            int i = turned ? 3 - k : k;
            float nx = n[i * 3], ny = n[i * 3 + 1], nz = n[i * 3 + 2], px = x + p[i * 3], py = y + p[i * 3 + 1], pz = z + p[i * 3 + 2];
            float shade = bright ? 1 : Math.min(1, nx * nx * 0.6F + ny * ny * (ny > 0 ? 1 : 0.5F) + nz * nz * 0.8F);
            int c = 0xFF000000 | (int) ((tint >> 16 & 255) * shade) << 16 | (int) ((tint >> 8 & 255) * shade) << 8 | (int) ((tint & 255) * shade);
            int l = bright ? 0xF000F0 : light.at(px + nx * 0.45F, py + ny * 0.45F, pz + nz * 0.45F);
            float u = sprite.getU(0.002F + uv[i * 2] * 0.996F), v = sprite.getV(0.002F + uv[i * 2 + 1] * 0.996F);
            if (pose == null) out.addVertex(px, py, pz).setColor(c).setUv(u, v).setLight(l).setNormal(nx, ny, nz);
            else out.addVertex(pose, px, py, pz).setColor(c).setUv(u, v).setLight(l).setNormal(pose, nx, ny, nz);
        }
    }

    private static final Map<String, net.minecraft.resources.ResourceLocation> NAMES = new java.util.concurrent.ConcurrentHashMap<>();

    @SuppressWarnings("deprecation")
    private static TextureAtlasSprite sprite(String texture) {
        return Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(NAMES.computeIfAbsent(texture, t -> HaldenCollider.id("block/" + t)));
    }
}
