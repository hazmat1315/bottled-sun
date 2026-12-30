package works.halden.collider;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** One walk along the tube, starting at the desk. Made when something changes, then kept. */
public final class Ring {
    /** One block of tube: what it is, and its two open sides. */
    public record Cell(Kind kind, Direction a, Direction b, boolean scorched, boolean ready) {
        boolean opens(Direction side) {
            return side == a || side == b;
        }

        Direction other(Direction side) {
            return side == a ? b : a;
        }

        boolean corner() {
            return a.getAxis() != b.getAxis();
        }
    }

    /** What is at a position: a cell, null for something else, or UNLOADED. */
    @FunctionalInterface
    public interface View {
        Cell at(BlockPos pos);
    }

    public record Fault(String key, BlockPos pos, int number) {}

    public static final Cell UNLOADED = new Cell(Kind.PIPE, Direction.UP, Direction.DOWN, false, false);
    private static final int MAX_FAULTS = 4;

    public final List<BlockPos> path = new ArrayList<>();
    public final List<Cell> cells = new ArrayList<>();
    public final List<Fault> faults = new ArrayList<>();
    /** A loop, whatever else may be wrong with it. */
    public boolean closed;
    /** The walk ran into a chunk that is not there. Try again later. */
    public boolean waiting;
    public int corners;
    public double sharpness;
    private final int[] count = new int[Kind.ALL.length];

    public int length() {
        return path.size();
    }

    public int count(Kind kind) {
        return count[kind.ordinal()];
    }

    public boolean works() {
        return closed && faults.isEmpty();
    }

    public BlockPos first(Kind kind) {
        for (int i = 0; i < cells.size(); i++) if (cells.get(i).kind() == kind) return path.get(i);
        return null;
    }

    private void fault(String key, BlockPos pos, int number) {
        if (faults.size() < MAX_FAULTS) faults.add(new Fault(key, pos, number));
    }

    public static Ring trace(View view, BlockPos start) {
        Ring ring = new Ring();
        ring.walk(view, start.immutable());
        if (ring.closed) ring.inspect(start);
        return ring;
    }

    private void walk(View view, BlockPos start) {
        Cell cell = view.at(start);
        if (cell == null || cell == UNLOADED) {
            waiting = true;
            return;
        }
        BlockPos pos = start;
        Direction out = cell.b();
        while (true) {
            path.add(pos);
            cells.add(cell);
            count[cell.kind().ordinal()]++;
            BlockPos next = pos.relative(out);
            if (next.equals(start)) {
                closed = true;
                return;
            }
            if (path.size() >= Beam.MAX_LENGTH) {
                fault("too_long", next, Beam.MAX_LENGTH);
                return;
            }
            Cell there = view.at(next);
            if (there == UNLOADED) {
                waiting = true;
                return;
            }
            if (there == null) {
                fault("gap", next, 0);
                return;
            }
            Direction in = out.getOpposite();
            if (!there.opens(in)) {
                fault("turned", next, 0);
                return;
            }
            pos = next;
            cell = there;
            out = there.other(in);
        }
    }

    private void inspect(BlockPos start) {
        int n = path.size();
        List<Integer> turns = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Cell c = cells.get(i);
            if (c.corner()) {
                turns.add(i);
                if (c.kind() != Kind.MAGNET) fault("corner_pipe", path.get(i), 0);
            }
            if (c.scorched()) fault("scorched", path.get(i), 0);
            if (c.kind() == Kind.DETECTOR && !c.ready()) fault("hall", path.get(i), 0);
            if (c.kind() == Kind.CONTROLLER && i > 0) fault("two_desks", path.get(i), 0);
        }
        corners = turns.size();
        for (int i = 0; i < corners; i++) {
            int here = turns.get(i), before = turns.get((i + corners - 1) % corners), after = turns.get((i + 1) % corners);
            sharpness += 1 / Beam.gentleness(Math.floorMod(here - before, n) - 1, Math.floorMod(after - here, n) - 1);
        }
        if (n < Beam.MIN_LENGTH) fault("too_short", start, n);
        if (count(Kind.INJECTOR) == 0) fault("no_injector", start, 0);
        if (count(Kind.INJECTOR) > 1) fault("two_injectors", start, count(Kind.INJECTOR));
        if (count(Kind.DETECTOR) == 0) fault("no_detector", start, 0);
        if (count(Kind.CAVITY) == 0) fault("no_cavity", start, 0);
        if (count(Kind.PUMP) == 0) fault("no_pump", start, 0);
    }
}
