package works.halden.collider;

/** What a piece of the ring does. The order is part of the network format. */
public enum Kind {
    PIPE, MAGNET, CAVITY, CONTROLLER, INJECTOR, DETECTOR, PUMP;

    static final Kind[] ALL = values();

    /** Only these can be burnt by a stray beam. */
    boolean burns() {
        return this == PIPE || this == MAGNET || this == CAVITY;
    }
}
