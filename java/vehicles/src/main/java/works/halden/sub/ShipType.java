package works.halden.sub;

import net.minecraft.world.phys.Vec3;

/** The two spacecraft. Speeds are in blocks per tick. */
public enum ShipType {
    SHUTTLE("shuttle", 27, 1000, 0.85, 2.0, 0.24, 5.0F, 60F, 1.0F, 1.0F, 18.0 / 16.0,
            new Vec3(0.0, 1.77, 0.2), new Vec3(0.0, 1.77, -0.7)),
    HAULER("hauler", 54, 2400, 0.50, 1.7, 0.16, 2.4F, 35F, 1.6F, 1.7F, 26.0 / 16.0,
            new Vec3(0.45, 2.52, 1.25), new Vec3(-0.45, 2.52, 1.25), new Vec3(0.45, 2.52, 0.3), new Vec3(-0.45, 2.52, 0.3));

    public final String id;
    public final int slots;
    public final int tank;
    public final double cruise;
    public final double boost;
    /** Top speed of the weak hover under full gravity. */
    public final double hover;
    public final float turn;
    /** Steepest pitch in degrees. */
    public final float dive;
    public final float thirst;
    public final float laser;
    /** Height of the point the hull pitches and rolls around. */
    public final double pivot;
    /** Eye positions of the seats, x to the left, z ahead. The first one flies. */
    final Vec3[] eyes;

    ShipType(String id, int slots, int tank, double cruise, double boost, double hover, float turn, float dive, float thirst, float laser, double pivot, Vec3... eyes) {
        this.id = id;
        this.slots = slots;
        this.tank = tank;
        this.cruise = cruise;
        this.boost = boost;
        this.hover = hover;
        this.turn = turn;
        this.dive = dive;
        this.thirst = thirst;
        this.laser = laser;
        this.pivot = pivot;
        this.eyes = eyes;
    }
}
