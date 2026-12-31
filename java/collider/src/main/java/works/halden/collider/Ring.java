package works.halden.collider;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** What stands in every slot of a circle, and what is wrong with it. */
public final class Ring {
    /** One slot. ready: only a detector can be unfinished. A detector fills the slots on both sides of it as well: those are COVERED. */
    public record Cell(Kind kind, boolean scorched, boolean ready) {}

    /** number: whatever the message wants to say, slot: where, or -1. */
    public record Fault(String key, int slot, int number) {}

    public static final Cell UNLOADED = new Cell(Kind.PIPE, false, false);
    public static final Cell COVERED = new Cell(null, false, true);

    public final int slots;
    public final Cell[] cells;
    public final List<Fault> faults = new ArrayList<>();
    /** No gaps left. */
    public boolean closed;
    /** Part of it is in a chunk that is not loaded. */
    public boolean waiting;
    public int gaps;
    /** How much a lap costs the beam. The bigger the circle, the gentler the bend. */
    public final double sharpness;

    public Ring(int slots, IntFunction<Cell> look) {
        this.slots = slots;
        cells = new Cell[slots];
        sharpness = Beam.sharpness(length());
        for (int i = 0; i < slots; i++) {
            Cell c = look.apply(i);
            if (c == UNLOADED) waiting = true;
            else cells[i] = c;
        }
        if (!waiting) inspect();
    }

    /** Blocks of tube. */
    public int length() {
        return (int) (slots * RingShape.SLOT);
    }

    public int count(Kind kind) {
        int n = 0;
        for (Cell c : cells) if (c != null && c.kind == kind) n++;
        return n;
    }

    public int first(Kind kind) {
        for (int i = 0; i < slots; i++) if (cells[i] != null && cells[i].kind == kind) return i;
        return -1;
    }

    /** Is there a magnet in this quarter? The first one starts an eighth of the way before slot 0. */
    public boolean bends(int quarter) {
        for (int i = 0; i < slots; i++) if (quarter(i) == quarter && cells[i] != null && cells[i].kind == Kind.MAGNET) return true;
        return false;
    }

    public int quarter(int slot) {
        return Math.floorMod(slot + slots / 8, slots) * 4 / slots;
    }

    public boolean works() {
        return closed && faults.isEmpty();
    }

    private void inspect() {
        int gap = -1;
        for (int i = 0; i < slots; i++) if (cells[i] == null) {
            if (gap < 0) gap = i;
            gaps++;
        }
        closed = gaps == 0;
        if (gaps == slots) {
            faults.add(new Fault("empty", -1, slots));
            return;
        }
        if (gaps > 0) faults.add(new Fault("gap", gap, gaps));
        for (int i = 0; i < slots; i++) {
            Cell c = cells[i];
            if (c == null || c == COVERED) continue;
            if (c.scorched) faults.add(new Fault("scorched", i, 0));
            if (!c.ready) faults.add(new Fault("hall", i, 0));
        }
        int injectors = count(Kind.INJECTOR);
        if (injectors == 0) faults.add(new Fault("no_injector", -1, 0));
        if (injectors > 1) faults.add(new Fault("two_injectors", first(Kind.INJECTOR), injectors));
        if (count(Kind.DETECTOR) == 0) faults.add(new Fault("no_detector", -1, 0));
        for (int q = 0; q < 4; q++) if (!bends(q)) faults.add(new Fault("no_magnet", q * slots / 4, 0));
        if (count(Kind.CAVITY) == 0) faults.add(new Fault("no_cavity", -1, 0));
        if (count(Kind.PUMP) == 0) faults.add(new Fault("no_pump", -1, 0));
    }
}
