package works.halden.collider;

import java.util.Locale;

/**
 * The physics, such as it is. Real rings lose energy in every bend and win it back in the cavities, so the beam settles
 * where the two are equal: energy = 10 x sqrt(cavities x voltage / sharpness). Sharpness is the sum of 1 / r over all
 * corners, where r is the length of the straights on both sides of it, the shorter one counted twice.
 */
public final class Beam {
    public static final int MIN_LENGTH = 20;
    public static final int MAX_LENGTH = 400;
    public static final int MIN_DIAL = 50;
    public static final int MAX_DIAL = 150;

    static final double SCALE = 10;
    static final int CAVITY_FE = 25_000;
    static final int MAGNET_FE = 4_000;
    static final int PUMP_FE = 1_000;
    static final double CAVITY_HEAT = 10;
    static final double MAGNET_HEAT = 3;
    static final double BLOCK_HEAT = 0.1;

    /** Kelvin: as cold as it gets, where the beam starts to suffer, where the magnets give up, and a warm room. */
    static final double COLD = 4;
    static final double COOL_ENOUGH = 10;
    static final double QUENCH = 60;
    static final double ROOM = 293;

    private Beam() {}

    /** r of one corner. */
    public static double gentleness(int straightA, int straightB) {
        double shorter = Math.max(0.5, Math.min(straightA, straightB)), longer = Math.max(0.5, Math.max(straightA, straightB));
        return (2 * shorter + longer) / 3;
    }

    /** The energy the beam settles at, in TeV. */
    public static double energy(int cavities, double sharpness, int dial, double kelvin) {
        if (cavities <= 0 || sharpness <= 0) return 0;
        return SCALE * Math.sqrt(cavities * (dial / 100.0) / sharpness) * coldness(kelvin);
    }

    /** 1 up to 10 K, 0.6 at 60 K, nothing above that. */
    public static double coldness(double kelvin) {
        if (kelvin <= COOL_ENOUGH) return 1;
        return kelvin >= QUENCH ? 0 : 1 - 0.4 * (kelvin - COOL_ENOUGH) / (QUENCH - COOL_ENOUGH);
    }

    /** FE per tick with the beam up, before the extra that a recipe asks for. */
    public static long power(int cavities, int magnets, int pumps, int dial) {
        return (long) (cavities * (CAVITY_FE * (dial / 100.0))) + idlePower(magnets, pumps);
    }

    /** FE per tick while cooling down. */
    public static long idlePower(int magnets, int pumps) {
        return (long) magnets * MAGNET_FE + (long) pumps * PUMP_FE;
    }

    /** Heat per tick. Voltage counts squared, so pushing a cavity hard is dear and running it gently is cheap. */
    public static double heat(int cavities, int magnets, int length, int dial) {
        double v = dial / 100.0;
        return cavities * CAVITY_HEAT * v * v + magnets * MAGNET_HEAT + length * BLOCK_HEAT;
    }

    /** Where the temperature ends up when this much heat meets this much cooling. */
    public static double settles(double heat, double cooling) {
        if (cooling <= 0) return ROOM;
        return Math.min(ROOM, cooling >= heat ? COLD : COLD + 120 * (heat / cooling - 1));
    }

    /** Runs go faster with energy to spare, up to four times. */
    public static double speed(double energy, double needed) {
        return needed <= 0 ? 4 : Math.min(4, Math.pow(Math.max(1, energy / needed), 1.5));
    }

    /** Rare results get likelier with energy to spare, up to three times. */
    public static double luck(double energy, double needed) {
        return needed <= 0 ? 3 : Math.min(3, Math.max(1, energy / needed));
    }

    /** Ticks from an empty ring to a full beam. */
    public static int rampTicks(int length) {
        return 100 + length;
    }

    /** 420000 becomes "420 k", ready for a unit. */
    public static String si(long n) {
        if (n < 10_000) return n + " ";
        if (n < 1_000_000) return Math.round(n / 1000.0) + " k";
        double m = n / 1.0E6;
        return n < 1_000_000_000 ? (m < 100 ? String.format(Locale.ROOT, "%.1f M", m) : Math.round(m) + " M") : String.format(Locale.ROOT, "%.2f G", n / 1.0E9);
    }
}
