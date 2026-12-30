package works.halden.collider.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import works.halden.collider.ControllerBlockEntity;

/** What one desk remembers on the client: the track as a list, where the beads are, and which fault is being pointed at. */
final class DeskClient {
    double clock;
    double clockBefore;
    float glow;
    float glowBefore;
    HumSound hum;
    private int version = -1;
    private List<BlockPos> path = List.of();
    private AABB box;
    private BlockPos mark;
    private long markUntil;

    static DeskClient of(ControllerBlockEntity desk) {
        if (desk.clientState instanceof DeskClient c) return c;
        DeskClient c = new DeskClient();
        desk.clientState = c;
        return c;
    }

    private void refresh(ControllerBlockEntity desk) {
        if (version == desk.trackVersion && box != null) return;
        version = desk.trackVersion;
        path = desk.positions();
        box = new AABB(desk.getBlockPos());
        for (BlockPos p : path) box = box.minmax(new AABB(p));
        box = box.inflate(1);
    }

    List<BlockPos> path(ControllerBlockEntity desk) {
        refresh(desk);
        return path;
    }

    AABB box(ControllerBlockEntity desk) {
        refresh(desk);
        return box;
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
        float full = desk.top <= 0 ? 0 : Mth.clamp(desk.beam / desk.top, 0, 1);
        float want = desk.beam < 0.5F ? 0 : 0.15F + 0.85F * full;
        c.glowBefore = c.glow;
        c.glow += (want - c.glow) * 0.15F;
        c.clockBefore = c.clock;
        c.clock += 0.18 + 0.75 * c.glow;
        if (c.clock > 1.0E6) {
            int n = Math.max(1, desk.track.length);
            c.clock = c.clock % n;
            c.clockBefore = c.clock - 0.5;
        }
        if (c.glow > 0.03F && (c.hum == null || c.hum.isStopped())) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && c.box(desk).inflate(HumSound.EARSHOT).contains(mc.player.position())) {
                c.hum = new HumSound(desk, c);
                mc.getSoundManager().play(c.hum);
            }
        }
    }
}
