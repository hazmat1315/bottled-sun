package works.halden.collider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** The loaded desks and detectors of each world, so that a changed block can tell the right one without any searching. Server side only. */
final class Index {
    private static final Map<Level, Index> ALL = new WeakHashMap<>();

    private final List<ControllerBlockEntity> desks = new ArrayList<>();
    private final List<DetectorBlockEntity> halls = new ArrayList<>();

    private Index() {}

    private static Index of(Level level) {
        return ALL.computeIfAbsent(level, l -> new Index());
    }

    static void add(Level level, ControllerBlockEntity desk) {
        Index i = of(level);
        if (!i.desks.contains(desk)) i.desks.add(desk);
    }

    static void add(Level level, DetectorBlockEntity hall) {
        Index i = of(level);
        if (!i.halls.contains(hall)) i.halls.add(hall);
    }

    static void remove(Level level, ControllerBlockEntity desk) {
        Index i = ALL.get(level);
        if (i != null) i.desks.remove(desk);
    }

    static void remove(Level level, DetectorBlockEntity hall) {
        Index i = ALL.get(level);
        if (i != null) i.halls.remove(hall);
    }

    /** A piece of tube came, went or changed. */
    static void touched(Level level, BlockPos pos) {
        Index i = level.isClientSide ? null : ALL.get(level);
        if (i == null) return;
        for (ControllerBlockEntity desk : i.desks) desk.touched(pos);
        hallTouched(level, pos);
    }

    /** A block that may belong to a detector hall came or went. */
    static void hallTouched(Level level, BlockPos pos) {
        Index i = level.isClientSide ? null : ALL.get(level);
        if (i == null) return;
        for (DetectorBlockEntity hall : i.halls) if (hall.reaches(pos)) hall.checkSoon(2);
    }

    static DetectorBlockEntity hallAt(Level level, BlockPos pos) {
        Index i = ALL.get(level);
        if (i != null) for (DetectorBlockEntity hall : i.halls) if (hall.isFormed() && hall.reaches(pos)) return hall;
        return null;
    }

    static ControllerBlockEntity deskOf(Level level, BlockPos pos) {
        Index i = ALL.get(level);
        if (i != null) for (ControllerBlockEntity desk : i.desks) if (desk.owns(pos)) return desk;
        return null;
    }
}
