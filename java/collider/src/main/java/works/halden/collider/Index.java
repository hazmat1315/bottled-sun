package works.halden.collider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** The loaded desks of each world, so that a block of the ring can tell whose it is without any searching. */
public final class Index {
    // the two sides have their own lists, because in a world of your own they live in one program
    private static final Map<Level, List<ControllerBlockEntity>> SERVER = new WeakHashMap<>(), CLIENT = new WeakHashMap<>();

    /** A piece is being put up or taken down: its blocks are not to be answered one by one. Server only. */
    static boolean busy;
    /** The next piece that falls was broken in creative mode. */
    static boolean keepNothing;

    /** Whose block it is, and the slot of the piece. */
    public record Found(ControllerBlockEntity desk, int slot, Kind kind) {
        public BlockPos core() {
            return desk.core(slot);
        }
    }

    private Index() {}

    public static List<ControllerBlockEntity> desks(Level level) {
        return (level.isClientSide ? CLIENT : SERVER).getOrDefault(level, List.of());
    }

    static void add(Level level, ControllerBlockEntity desk) {
        List<ControllerBlockEntity> list = (level.isClientSide ? CLIENT : SERVER).computeIfAbsent(level, l -> new ArrayList<>());
        if (!list.contains(desk)) list.add(desk);
    }

    static void remove(Level level, ControllerBlockEntity desk) {
        List<ControllerBlockEntity> list = (level.isClientSide ? CLIENT : SERVER).get(level);
        if (list != null) list.remove(desk);
    }

    /** A world is closing. The lists hold desks, desks hold their world, so the weak keys alone never let go of it. */
    public static void forget(Level level) {
        (level.isClientSide ? CLIENT : SERVER).remove(level);
    }

    /** The desk whose circle runs through this place, if any. Rings that cross are told apart by what is really there. */
    static ControllerBlockEntity near(Level level, BlockPos pos) {
        ControllerBlockEntity best = null;
        for (ControllerBlockEntity desk : desks(level)) if (desk.reaches(pos)) {
            if (desk.pieceAt(pos) >= 0 || desk.middle(pos)) return desk;
            best = desk;
        }
        return best;
    }

    public static Found find(Level level, BlockPos pos) {
        for (ControllerBlockEntity desk : desks(level)) {
            int slot = desk.pieceAt(pos);
            if (slot >= 0) return new Found(desk, slot, desk.kindAt(slot));
        }
        return null;
    }

    static PartBlockEntity partAt(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof PartBlockEntity part) return part;
        Found f = find(level, pos);
        return f != null && level.getBlockEntity(f.core()) instanceof PartBlockEntity part ? part : null;
    }

    /** The middle of a piece came, went or changed. */
    static void touched(Level level, BlockPos pos) {
        if (!level.isClientSide) for (ControllerBlockEntity desk : desks(level)) if (desk.reaches(pos)) desk.touched();
    }
}
