package works.halden.collider;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

/** The six ways a flat tube can join two sides of a block. */
public enum BeamShape implements StringRepresentable {
    NS("ns", Direction.NORTH, Direction.SOUTH),
    EW("ew", Direction.EAST, Direction.WEST),
    NE("ne", Direction.NORTH, Direction.EAST),
    SE("se", Direction.SOUTH, Direction.EAST),
    SW("sw", Direction.SOUTH, Direction.WEST),
    NW("nw", Direction.NORTH, Direction.WEST);

    public final Direction a;
    public final Direction b;
    private final String name;

    BeamShape(String name, Direction a, Direction b) {
        this.name = name;
        this.a = a;
        this.b = b;
    }

    public boolean opens(Direction side) {
        return side == a || side == b;
    }

    public Direction other(Direction side) {
        return side == a ? b : a;
    }

    public boolean corner() {
        return this != NS && this != EW;
    }

    public static BeamShape of(Direction one, Direction two) {
        for (BeamShape s : values()) if (one != two && s.opens(one) && s.opens(two)) return s;
        return straight(one);
    }

    public static BeamShape straight(Direction along) {
        return along.getAxis() == Direction.Axis.X ? EW : NS;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
