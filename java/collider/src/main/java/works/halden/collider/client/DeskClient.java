package works.halden.collider.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import works.halden.collider.ControllerBlockEntity;
import works.halden.collider.Kind;
import works.halden.collider.RingBlock;
import works.halden.collider.RingShape;

/** What one desk remembers on the client: what to draw where, how far the light has run, and which fault is being pointed at. */
final class DeskClient {
    /** Blocks the light has travelled, and how bright it is. */
    double clock;
    double clockBefore;
    float glow;
    float glowBefore;
    HumSound hum;
    /** Show where the ring goes until then, whatever is in the hand. */
    long showUntil;
    /** How far each detector is open. */
    final float[] open = new float[96];
    double openTime = Double.NaN;
    private int version = -1;
    private List<BlockPos> path = List.of();
    private AABB box;
    private double[] stands = new double[0];
    private BlockPos mark;
    private long markUntil;
    private boolean[] blocked = new boolean[0];
    private long blockedAt = -100;

    static DeskClient of(ControllerBlockEntity desk) {
        if (desk.clientState instanceof DeskClient c) return c;
        DeskClient c = new DeskClient();
        desk.clientState = c;
        return c;
    }

    private void refresh(ControllerBlockEntity desk) {
        if (version == desk.trackVersion && box != null) return;
        version = desk.trackVersion;
        path = new ArrayList<>();
        for (int i = 0; i < desk.slots; i++) if (!desk.shownGap(i)) path.add(desk.core(i));
        double r = desk.shape().radius + 3.5;
        box = AABB.ofSize(desk.centre().getCenter(), r * 2, 9, r * 2).minmax(new AABB(desk.getBlockPos()).expandTowards(0, 1, 0));
        look(desk, true);
    }

    /** The middles of all the pieces that are there. */
    List<BlockPos> path(ControllerBlockEntity desk) {
        refresh(desk);
        return path;
    }

    AABB box(ControllerBlockEntity desk) {
        refresh(desk);
        return box;
    }

    /** From the tube down to the ground under one end of a slot, or 0. */
    double stand(int slot) {
        return slot < stands.length ? stands[slot] : 0;
    }

    /** Is this desk in the real world, and not in a Ponder scene? */
    static boolean real(ControllerBlockEntity desk) {
        return desk.getLevel() == Minecraft.getInstance().level;
    }

    /** Hands the still parts to the world's meshes. Legs are measured again now and then, because the ground can change. */
    private void look(ControllerBlockEntity desk, boolean force) {
        double[] now = stands(desk);
        if (!force && Arrays.equals(now, stands)) return;
        stands = now;
        if (!real(desk)) return;
        Kind[] kinds = new Kind[desk.slots];
        boolean[] burnt = new boolean[desk.slots], gaps = new boolean[desk.slots];
        for (int i = 0; i < desk.slots; i++) {
            kinds[i] = desk.shownKind(i);
            burnt[i] = desk.shownBurnt(i);
            gaps[i] = desk.shownGap(i);
        }
        double cable = desk.shownGap(0) ? 0 : RingShape.deskToMiddle(desk.slots) - 0.5;
        RingGeometry.show(desk, new RingGeometry.Look(desk.centre(), desk.shape(), kinds, gaps, burnt, stands, cable));
    }

    private static double[] stands(ControllerBlockEntity desk) {
        Level level = desk.getLevel();
        RingShape shape = desk.shape();
        BlockPos c = desk.centre();
        double[] out = new double[desk.slots];
        for (int i = 0; i < desk.slots; i++) {
            if (desk.shownGap(i)) continue;
            double a = shape.angle(i, desk.shownKind(i) == Kind.DETECTOR ? 0 : 0.2 - RingShape.SLOT / 2);
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int d = 2; d < 14; d++) {
                p.set(Mth.floor(c.getX() + 0.5 + shape.x(a)), c.getY() - d, Mth.floor(c.getZ() + 0.5 + shape.z(a)));
                if (!level.isLoaded(p)) break;
                BlockState s = level.getBlockState(p);
                if (s.getBlock() instanceof RingBlock) continue;
                VoxelShape v = s.getCollisionShape(level, p);
                if (v.isEmpty()) continue;
                out[i] = Math.max(0.05, d - 1 - v.max(net.minecraft.core.Direction.Axis.Y));
                break;
            }
        }
        return out;
    }

    /** The slots where something is in the way of a piece of pipe. Looked at once a second, and only while it is shown. */
    boolean blocked(ControllerBlockEntity desk, int slot) {
        long now = desk.getLevel().getGameTime();
        if (now - blockedAt > 20 || blocked.length != desk.slots) {
            blockedAt = now;
            blocked = new boolean[desk.slots];
            for (int i = 0; i < desk.slots; i++) blocked[i] = desk.shownGap(i) && desk.getLevel().isLoaded(desk.core(i)) && !desk.obstacles(i, Kind.PIPE).isEmpty();
        }
        return blocked[slot];
    }

    void mark(ControllerBlockEntity desk, BlockPos pos) {
        mark = pos;
        markUntil = desk.getLevel().getGameTime() + 400;
    }

    BlockPos marked(ControllerBlockEntity desk) {
        if (mark != null && desk.getLevel() != null && desk.getLevel().getGameTime() > markUntil) mark = null;
        return mark;
    }

    /** Once per tick: a few sums, and the hum if somebody is near enough to hear it. */
    static void tick(ControllerBlockEntity desk) {
        DeskClient c = of(desk);
        c.refresh(desk);
        if (Math.floorMod(desk.getLevel().getGameTime() + desk.getBlockPos().getX(), 60) == 0) c.look(desk, false);
        float full = desk.top <= 0 ? 0 : Mth.clamp(desk.beam / desk.top, 0, 1);
        float want = desk.beam < 0.5F ? 0 : 0.15F + 0.85F * full;
        c.glowBefore = c.glow;
        c.glow += (want - c.glow) * 0.15F;
        c.clockBefore = c.clock;
        c.clock += 0.15 + 1.9 * c.glow * c.glow;
        if (c.clock > 1.0E6) {
            double n = desk.slots * RingShape.SLOT, step = c.clock - c.clockBefore;
            c.clock = c.clock % n;
            c.clockBefore = c.clock - step;
        }
        if (real(desk) && c.glow > 0.03F && (c.hum == null || c.hum.isStopped())) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && c.box(desk).inflate(HumSound.EARSHOT).contains(mc.player.position())) {
                c.hum = new HumSound(desk, c);
                mc.getSoundManager().play(c.hum);
            }
        }
    }
}
