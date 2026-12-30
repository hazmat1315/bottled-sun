package works.halden.sub;

import net.minecraft.util.Mth;

/** The three hulls. The ordinal is what is synced and saved as "Hull". */
public enum HullType {
    COPPER("copper", 80, 0.26, 0.19, 70f),
    STEEL("steel", 180, 0.32, 0.21, 95f),
    ALLOY("alloy", 400, 0.40, 0.26, 130f);

    private static final HullType[] ALL = values();

    public final String id;
    /** Depth in blocks below sea level that the hull can take for ever. */
    public final int ratedDepth;
    /** Top speeds in blocks per tick. */
    public final double cruise;
    public final double climb;
    /** How far the lamps push the underwater fog back, in blocks. */
    public final float sight;

    HullType(String id, int ratedDepth, double cruise, double climb, float sight) {
        this.id = id;
        this.ratedDepth = ratedDepth;
        this.cruise = cruise;
        this.climb = climb;
        this.sight = sight;
    }

    public static HullType byId(int i) {
        return ALL[Mth.clamp(i, 0, ALL.length - 1)];
    }
}
