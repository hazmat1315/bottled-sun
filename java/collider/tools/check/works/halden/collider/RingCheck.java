package works.halden.collider;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Walks rings of several shapes with the real code and prints what they reach. Run: tools/check/run.sh */
public final class RingCheck {
    static Map<BlockPos, Ring.Cell> draw(String turns) {
        // "N10 E20 ..." : go that many blocks in that direction; corners become magnets
        Map<BlockPos, Ring.Cell> m = new HashMap<>();
        String[] legs = turns.split(" ");
        BlockPos p = BlockPos.ZERO;
        for (int l = 0; l < legs.length; l++) {
            Direction d = dir(legs[l]), next = dir(legs[(l + 1) % legs.length]);
            int n = Integer.parseInt(legs[l].substring(1));
            for (int i = 1; i <= n; i++) {
                p = p.relative(d);
                boolean corner = i == n;
                m.put(p, new Ring.Cell(corner ? Kind.MAGNET : Kind.PIPE, d.getOpposite(), corner ? next : d, false, true));
            }
        }
        if (!p.equals(BlockPos.ZERO)) throw new IllegalStateException("not closed: " + turns + " " + p);
        return m;
    }

    static Direction dir(String s) {
        return switch (s.charAt(0)) { case 'N' -> Direction.NORTH; case 'S' -> Direction.SOUTH; case 'E' -> Direction.EAST; default -> Direction.WEST; };
    }

    static BlockPos put(Map<BlockPos, Ring.Cell> m, Ring r, Kind k, int from) {
        for (int i = from; i < r.length(); i++) {
            Ring.Cell c = r.cells.get(i);
            if (c.corner() || c.kind() != Kind.PIPE) continue;
            m.put(r.path.get(i), new Ring.Cell(k, c.a(), c.b(), false, true));
            return r.path.get(i);
        }
        throw new IllegalStateException("no room for " + k);
    }

    static void row(String name, String turns, int cavities, int dial, int pumpPower) {
        Map<BlockPos, Ring.Cell> m = draw(turns);
        BlockPos start = m.entrySet().stream().filter(e -> !e.getValue().corner()).map(Map.Entry::getKey).findFirst().orElseThrow();
        Ring r = Ring.trace(m::get, start);
        BlockPos desk = put(m, r, Kind.CONTROLLER, 0);
        for (Kind k : new Kind[] {Kind.INJECTOR, Kind.DETECTOR}) { r = Ring.trace(m::get, desk); put(m, r, k, 1); }
        r = Ring.trace(m::get, desk);
        double heat = Beam.heat(cavities, r.count(Kind.MAGNET), r.length(), dial);
        int pumps = (int) Math.ceil(heat / pumpPower);
        for (int i = 0; i < pumps; i++) { put(m, r, Kind.PUMP, 1); r = Ring.trace(m::get, desk); }
        for (int i = 0; i < cavities; i++) { put(m, r, Kind.CAVITY, 1); r = Ring.trace(m::get, desk); }
        if (!r.works()) System.out.println("  FAULT " + r.faults);
        double e = Beam.energy(cavities, r.sharpness, dial, 4);
        System.out.printf("%-34s len %3d corners %2d cav %2d dial %3d | %6.1f TeV | %9d FE/t | heat %5.0f = %d pumps | ramp %d t%n", name, r.length(), r.corners, cavities, dial, e,
                Beam.power(cavities, r.count(Kind.MAGNET), pumps, dial), heat, pumps, Beam.rampTicks(r.length()));
    }

    static void check(boolean ok, String what) {
        System.out.println((ok ? "ok    " : "WRONG ") + what);
        if (!ok) System.exit(1);
    }

    public static void main(String[] a) {
        String sq12 = "N11 E11 S11 W11";
        row("starter 12 x 12", sq12, 6, 100, 60);
        row("starter 12 x 12, hard", sq12, 12, 100, 60);
        row("square 22 x 22", "N21 E21 S21 W21", 12, 100, 60);
        row("square 22 x 22, packed", "N21 E21 S21 W21", 36, 100, 60);
        row("square 22 x 22, dial 150", "N21 E21 S21 W21", 12, 150, 60);
        row("square 22 x 22, dial 50", "N21 E21 S21 W21", 12, 50, 60);
        row("square 32 x 32", "N31 E31 S31 W31", 16, 100, 60);
        row("racetrack 6 x 58 (same length)", "N5 E57 S5 W57", 16, 100, 60);
        row("L shape (same length)", "N31 E15 S15 E16 S16 W31", 16, 100, 60);
        row("staircase, 12 corners", "N31 E11 S11 E10 S10 E10 S10 W31", 16, 100, 60);
        row("square 51 x 51", "N50 E50 S50 W50", 24, 100, 60);
        row("square 51 x 51, few cavities", "N50 E50 S50 W50", 8, 100, 60);
        row("square 101 x 101", "N100 E100 S100 W100", 40, 100, 60);
        row("square 101 x 101, few cavities", "N100 E100 S100 W100", 10, 100, 60);

        // faults
        BlockPos start = new BlockPos(0, 0, -3);
        Map<BlockPos, Ring.Cell> m = draw(sq12);
        m.remove(new BlockPos(5, 0, -11));
        Ring r = Ring.trace(m::get, start);
        check(!r.closed && r.faults.size() == 1 && r.faults.get(0).key().equals("gap") && r.faults.get(0).pos().equals(new BlockPos(5, 0, -11)) || r.faults.get(0).pos().equals(new BlockPos(5, 0, -11)), "gap is found at its place: " + r.faults);
        m = draw(sq12);
        m.put(new BlockPos(11, 0, -11), new Ring.Cell(Kind.PIPE, Direction.WEST, Direction.SOUTH, false, true));
        r = Ring.trace(m::get, start);
        check(r.closed && r.faults.stream().anyMatch(f -> f.key().equals("corner_pipe") && f.pos().equals(new BlockPos(11, 0, -11))), "a pipe in a corner is refused: " + r.faults);
        m.put(new BlockPos(5, 0, 0), new Ring.Cell(Kind.PIPE, Direction.NORTH, Direction.SOUTH, false, true));
        r = Ring.trace(m::get, start);
        check(!r.closed && r.faults.get(0).key().equals("turned"), "a pipe across the ring: " + r.faults);
        r = Ring.trace(draw("N150 E150 S150 W150")::get, start);
        check(!r.closed && r.faults.get(0).key().equals("too_long") && r.length() == Beam.MAX_LENGTH, "600 blocks is too long");
        r = Ring.trace(draw("N4 E4 S4 W4")::get, start);
        check(r.closed && r.faults.stream().anyMatch(f -> f.key().equals("too_short")), "16 blocks is too short");
        Map<BlockPos, Ring.Cell> big = draw("N100 E100 S100 W100");
        check(Ring.trace(big::get, start).closed && Ring.trace(big::get, start).length() == 400, "400 blocks is allowed");
        check(Ring.trace(p -> p.getX() > 8 ? Ring.UNLOADED : big.get(p), start).waiting, "an unloaded chunk makes it wait");
        long t = System.nanoTime();
        for (int i = 0; i < 1000; i++) Ring.trace(big::get, start);
        System.out.printf("one walk of 400 blocks: %.3f ms%n", (System.nanoTime() - t) / 1e9);
        for (BeamShape s : BeamShape.values()) check(BeamShape.of(s.a, s.b) == s && BeamShape.of(s.b, s.a) == s && s.other(s.a) == s.b, "shape " + s);
        System.out.println("speed and luck at 1x, 1.5x, 2x, 3x: " + java.util.stream.DoubleStream.of(1, 1.5, 2, 3).mapToObj(o -> String.format("%.2f/%.2f", Beam.speed(o, 1), Beam.luck(o, 1))).toList());
        System.out.println("settles at heat/cooling 1, 1.1, 1.2, 1.3, 1.4: " + java.util.stream.DoubleStream.of(1, 1.1, 1.2, 1.3, 1.4).mapToObj(o -> String.format("%.0f K x%.2f", Beam.settles(o, 1), Beam.coldness(Beam.settles(o, 1)))).toList());
        double k = Beam.ROOM; int n = 0;
        while (k > Beam.COOL_ENOUGH) { k += (Beam.COLD - k) * 0.09; n++; }
        System.out.println("cooling down takes " + n * 10 / 20.0 + " s");
        k = 4; n = 0;
        while (k < Beam.QUENCH) { k += (Beam.ROOM - k) * 0.02; n++; }
        System.out.println("without coolant the beam is lost after " + n * 10 / 20.0 + " s");
    }
}
