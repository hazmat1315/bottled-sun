package works.halden.collider;

import java.util.ArrayList;
import java.util.List;

/**
 * The circle as plain numbers. A ring has a number of slots, each three blocks of tube long, and the tube is three blocks
 * thick. Everything is measured from the middle of the ring: x and z as in the world, y from the middle of the tube.
 * Slot 0 is the one behind the desk.
 */
public final class RingShape {
    /** How many slots a ring can have. All of them divide by eight, so that they look the same from all sides. */
    public static final int[] SIZES = {16, 24, 32, 48, 64, 96};
    public static final double SLOT = 3;
    public static final double TUBE = 1.5;
    /** The detector is fatter, and three slots long. */
    public static final double BARREL = 2.5;

    public final int slots;
    public final double radius;
    /** The direction from the middle to slot 0. */
    public final double start;

    public RingShape(int slots, double start) {
        this.slots = slots;
        this.start = start;
        radius = slots * SLOT / (2 * Math.PI);
    }

    /** From outside edge to outside edge, in blocks. */
    public static int across(int slots) {
        return (int) Math.round(slots * SLOT / Math.PI + 2 * TUBE);
    }

    /** From the desk to the middle of the ring. The desk stands just outside the tube, with room for the fat detector. */
    public static int deskToMiddle(int slots) {
        return (int) Math.ceil(slots * SLOT / (2 * Math.PI) + 3.1);
    }

    public int wrap(int slot) {
        return Math.floorMod(slot, slots);
    }

    /** The direction of the middle of a slot, plus so many blocks further along. */
    public double angle(int slot, double along) {
        return start + slot * 2 * Math.PI / slots + along / radius;
    }

    public double x(double angle) {
        return Math.cos(angle) * radius;
    }

    public double z(double angle) {
        return Math.sin(angle) * radius;
    }

    /** The slot at this place, whether there is tube there or not. */
    public int slotAt(double x, double z) {
        return wrap((int) Math.floor((Math.atan2(z, x) - start) * slots / (2 * Math.PI) + 0.5));
    }

    /** How far this place is from the middle of the tube. */
    public double depth(double x, double y, double z) {
        double r = Math.sqrt(x * x + z * z) - radius;
        return Math.sqrt(r * r + y * y);
    }

    /** Blocks of tube between this place and the middle of the slot, with a sign. */
    public double along(int slot, double x, double z) {
        double d = Math.atan2(z, x) - angle(slot, 0);
        d -= Math.floor(d / (2 * Math.PI) + 0.5) * 2 * Math.PI;
        return d * radius;
    }

    /** Is the block here part of an ordinary piece of tube? */
    public boolean tube(int x, int y, int z) {
        return Math.abs(y) <= 1 && depth(x, y, z) <= 1.3;
    }

    /** Is the block here part of a detector in the middle of this slot? */
    public boolean barrel(int slot, int x, int y, int z) {
        double s = Math.abs(along(slot, x, z));
        return Math.abs(y) <= 2 && s <= 1.5 * SLOT && depth(x, y, z) <= (s > 3.7 ? 1.75 : 2.45);
    }

    /** The block in the middle of a slot: x and z. */
    public int[] core(int slot) {
        double a = angle(slot, 0);
        return new int[] {(int) Math.round(x(a)), (int) Math.round(z(a))};
    }

    /** All the blocks of one slot, or of the detector in the middle of it: x, y and z of each. */
    public List<int[]> cells(int slot, boolean detector) {
        List<int[]> out = new ArrayList<>();
        int[] c = core(slot);
        int far = detector ? 8 : 4, up = detector ? 2 : 1;
        for (int y = -up; y <= up; y++) for (int x = c[0] - far; x <= c[0] + far; x++) for (int z = c[1] - far; z <= c[1] + far; z++) {
            if (detector ? barrel(slot, x, y, z) : tube(x, y, z) && slotAt(x, z) == slot) out.add(new int[] {x, y, z});
        }
        return out;
    }
}
