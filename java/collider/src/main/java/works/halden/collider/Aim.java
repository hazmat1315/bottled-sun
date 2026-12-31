package works.halden.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The slot somebody is looking at, and which way round the circle they look: 1 or -1. The same on both sides, so that the picture shows what a click will do. */
public record Aim(ControllerBlockEntity desk, int slot, int way) {
    private static final double REACH = 8;

    /** Where a piece of this kind would go. Looking at a piece that is there already means the free slot next to it. */
    public static Aim at(Level level, Player player, Kind kind) {
        Aim a = look(level, player);
        if (a == null || a.desk.free(a.slot, kind)) return a;
        int owner = a.desk.owner(a.slot), from = owner < 0 ? a.slot : owner;
        for (int step = 1; step <= 3; step++) for (int d : new int[] {a.way, -a.way})
            if (a.desk.free(from + d * step, kind)) return new Aim(a.desk, a.desk.shape().wrap(from + d * step), d);
        return a;
    }

    /** The first bit of circle along the line of sight, built or not. */
    public static Aim look(Level level, Player player) {
        Vec3 eye = player.getEyePosition(), dir = player.getViewVector(1);
        HitResult hit = level.clip(new ClipContext(eye, eye.add(dir.scale(REACH)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        double far = hit.getType() == HitResult.Type.MISS ? REACH : Math.min(REACH, hit.getLocation().distanceTo(eye) + 0.3);
        for (double t = 0.3; t <= far; t += 0.1) {
            Vec3 p = eye.add(dir.scale(t));
            for (ControllerBlockEntity desk : Index.desks(level)) {
                BlockPos c = desk.centre();
                double x = p.x - c.getX() - 0.5, y = p.y - c.getY() - 0.5, z = p.z - c.getZ() - 0.5;
                if (Math.abs(y) > 3 || desk.shape().depth(x, y, z) > (t > far - 0.35 ? 1.8 : RingShape.TUBE)) continue;
                int slot = desk.shape().slotAt(x, z);
                double a = desk.shape().angle(slot, 0), along = dir.x * -Math.sin(a) + dir.z * Math.cos(a);
                return new Aim(desk, slot, along < 0 ? -1 : 1);
            }
        }
        return null;
    }
}
