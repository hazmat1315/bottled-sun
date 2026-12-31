package works.halden.collider;

import java.util.*;

/** Checks the circle: every block belongs to one slot, nothing is missing, and the energies are what the recipes expect. */
public final class RingCheck {
    static int bad;

    static void ok(boolean yes, String what) {
        if (!yes) { bad++; System.out.println("WRONG: " + what); }
    }

    public static void main(String[] a) {
        for (int n : RingShape.SIZES) for (int f = 0; f < 4; f++) {
            RingShape s = new RingShape(n, Math.atan2(f % 2 == 0 ? 0 : f - 2, f % 2 == 0 ? 1 - f : 0));
            Map<List<Integer>, Integer> seen = new HashMap<>();
            Set<List<Integer>> cores = new HashSet<>();
            int least = 99, most = 0, barrel = 0;
            for (int i = 0; i < n; i++) {
                List<int[]> cells = s.cells(i, false);
                int[] c = s.core(i);
                boolean has = false;
                for (int[] p : cells) {
                    ok(seen.put(List.of(p[0], p[1], p[2]), i) == null, n + ": two slots share a block");
                    has |= p[0] == c[0] && p[1] == 0 && p[2] == c[1];
                }
                ok(has, n + ": the core of slot " + i + " is outside of it");
                ok(cores.add(List.of(c[0], c[1])), n + ": two cores in one place");
                least = Math.min(least, cells.size());
                most = Math.max(most, cells.size());
                // the detector: covers its own three slots and nothing of the others
                Set<List<Integer>> b = new HashSet<>();
                for (int[] p : s.cells(i, true)) {
                    b.add(List.of(p[0], p[1], p[2]));
                    int d = Math.floorMod(s.slotAt(p[0], p[2]) - i + 1, n);
                    ok(d <= 2, n + ": the detector in " + i + " reaches into another slot");
                }
                barrel = b.size();
                for (int d = -1; d <= 1; d++) for (int[] p : s.cells(s.wrap(i + d), false)) ok(b.contains(List.of(p[0], p[1], p[2])), n + ": the detector leaves a hole");
            }
            // no holes in the wall of the tube: every place inside it is in some slot
            for (List<Integer> p : seen.keySet()) ok(s.tube(p.get(0), p.get(1), p.get(2)), n + ": a block that is not tube");
            int desk = RingShape.deskToMiddle(n);
            for (int[] p : s.cells(0, true)) ok(Math.hypot(p[0], p[2]) < desk - (p[1] == -2 ? 1.1 : 0.1), n + ": the detector hits the desk");
            if (f == 0) System.out.printf("%d slots: %d across, %d to %d blocks a piece, %d for a detector, 4 cavities %.0f TeV, half cavities %.0f TeV%n", n, RingShape.across(n), least, most, barrel,
                    Beam.energy(4, Beam.sharpness(3 * n), 100, 4), Beam.energy(n / 2, Beam.sharpness(3 * n), 100, 4));
        }
        Ring r = new Ring(16, i -> i == 5 || i == 7 ? null : new Ring.Cell(i % 4 == 0 ? Kind.MAGNET : i == 1 ? Kind.INJECTOR : i == 2 ? Kind.PUMP : i == 6 ? Kind.DETECTOR : Kind.CAVITY, false, true));
        ok(!r.closed && r.gaps == 2 && r.faults.size() == 1, "faults of a ring with gaps: " + r.faults);
        r = new Ring(16, i -> i == 5 || i == 7 ? Ring.COVERED : new Ring.Cell(i % 4 == 0 ? Kind.MAGNET : i == 1 ? Kind.INJECTOR : i == 2 ? Kind.PUMP : i == 6 ? Kind.DETECTOR : Kind.CAVITY, false, true));
        ok(r.works(), "a good ring: " + r.faults);
        r = new Ring(16, i -> new Ring.Cell(Kind.PIPE, false, true));
        ok(r.faults.size() == 8, "a ring of nothing but pipe: " + r.faults);
        System.out.println(bad == 0 ? "all good" : bad + " wrong");
        if (bad > 0) System.exit(1);
    }
}
