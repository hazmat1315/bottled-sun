package works.halden.collider.client;

import java.util.List;
import java.util.Locale;
import works.halden.collider.Beam;

/** The picture on the control desk, drawn with nothing but rectangles and text, so that the preview tool can draw it too. */
public final class DeskPanel {
    public static final int WIDTH = 256;
    public static final int HEIGHT = 206;

    public interface Canvas {
        void fill(int x0, int y0, int x1, int y1, int argb);

        void text(String s, int x, int y, int rgb);

        int width(String s);

        String tr(String key, Object... args);

        List<String> wrap(String s, int width);

        /** icon: 0 and 1 are inputs, 2 and up are results. */
        void item(int icon, int x, int y);
    }

    public record Line(String text, String where) {}

    // what to show
    public float beam, top, need, kelvin, heat, cooling, progress;
    public long stored, buffer, draw;
    public int dial, magnets, cavities, status, inputs, results;
    /** The circle: how many slots, how many are filled, where slot 0 is, and how wide it is. */
    public int slots = 24, filled, across;
    public double start;
    public boolean on, closed;
    public String statusText = "";
    public List<Line> notices = List.of();
    public byte[] track = new byte[0];
    public double clock;
    public float glow;
    public int beamColour = 0x40D8FF;

    static final int MAP_X = 8, MAP_Y = 20, MAP = 104;
    static final int COL = 122, COL_W = 126;
    static final int NOTE_Y = 168;
    static final int BUTTON = 12;
    static final int DIAL_Y = 113;
    private static final int SIZE_Y = MAP_Y + MAP - BUTTON - 2;

    private static final int FRAME = 0xFF2A3038, EDGE = 0xFF59636F, DARK = 0xFF14181E, SCREEN = 0xFF08191F, LINE = 0xFF10303A;
    private static final int INK = 0xD8E2E8, DIM = 0x8C9AA6, CYAN = 0x78F0FF, AMBER = 0xFFC24A, GREEN = 0x7CF09A, RED = 0xFF6A5A;
    /** pipe, magnet, cavity, desk, injector, detector, pump */
    private static final int[] PARTS = {0xFF5C7C88, 0xFF4A8CFF, 0xFFE2D8F4, 0xFFFFFFFF, 0xFF4CE0C8, 0xFFFF5A48, 0xFFA8E8FF};

    /** Which button is under the mouse: 0 power, 1 less, 2 more, 3 a smaller ring, 4 a bigger one, -1 none. */
    public int button(double x, double y) {
        if (y >= 5 && y < 17 && x >= WIDTH - 42 && x < WIDTH - 8) return 0;
        if (y >= DIAL_Y && y < DIAL_Y + BUTTON) {
            if (x >= COL + 62 && x < COL + 62 + BUTTON) return 1;
            if (x >= COL + COL_W - BUTTON && x < COL + COL_W) return 2;
        }
        if (filled == 0 && y >= SIZE_Y && y < SIZE_Y + BUTTON) {
            if (x >= MAP_X + 2 && x < MAP_X + 2 + BUTTON) return 3;
            if (x >= MAP_X + MAP - 2 - BUTTON && x < MAP_X + MAP - 2) return 4;
        }
        return -1;
    }

    /** Which line of the fault list is under the mouse. */
    public static int notice(double x, double y) {
        return x >= 8 && x < WIDTH - 8 && y >= NOTE_Y + 3 && y < NOTE_Y + 3 + 30 ? (int) ((y - NOTE_Y - 3) / 10) : -1;
    }

    /** Where icon n goes. */
    public int iconX(int n) {
        return n < inputs ? COL + n * 18 : COL + inputs * 18 + 14 + (n - inputs) * 18;
    }

    public static final int ICON_Y = 149;

    public void draw(Canvas c, int hover) {
        c.fill(0, 0, WIDTH, HEIGHT, 0xFF0A0C10);
        c.fill(1, 1, WIDTH - 1, HEIGHT - 1, EDGE);
        c.fill(2, 2, WIDTH - 1, HEIGHT - 1, FRAME);
        c.fill(2, 2, WIDTH - 2, 18, 0xFF363E48);
        for (int i = 0; i < 4; i++) c.fill(i % 2 == 0 ? 3 : WIDTH - 5, i < 2 ? 3 : HEIGHT - 5, i % 2 == 0 ? 5 : WIDTH - 3, i < 2 ? 5 : HEIGHT - 3, 0xFF8894A0);
        c.text(c.tr("block.haldencollider.collider_controller"), 8, 6, INK);
        button(c, WIDTH - 42, 5, 34, c.tr(on ? "gui.haldencollider.on" : "gui.haldencollider.off"), on ? GREEN : RED, hover == 0);

        map(c, hover);
        int y = MAP_Y + MAP + 4;
        c.text(c.tr("gui.haldencollider.pieces", filled, slots), 8, y, INK);
        c.text(c.tr("gui.haldencollider.across", across, magnets), 8, y + 10, DIM);
        c.text(c.tr("gui.haldencollider.cavities", cavities), 8, y + 20, DIM);
        String heatLine = c.tr("gui.haldencollider.heat", Math.round(heat), Math.round(cooling));
        c.text(heatLine, 8, y + 30, heat > cooling ? AMBER : DIM);

        List<String> lines = c.wrap(statusText, COL_W);
        for (int i = 0; i < Math.min(2, lines.size()); i++) c.text(lines.get(i), COL, 21 + i * 10, status);

        float scale = Math.max(need * 1.25F, Math.max(top * 1.1F, 10));
        bar(c, 43, c.tr("gui.haldencollider.energy"), number(beam) + (top > 0 ? " / " + number(top) : "") + " TeV", beam / scale, 0xFF000000 | beamColour, need > 0 ? need / scale : -1, top > 0 ? top / scale : -1);
        float cold = kelvin <= 0 ? 0 : (float) (Math.log(Math.max(1, kelvin)) / Math.log(300));
        bar(c, 61, c.tr("gui.haldencollider.temperature"), number(kelvin) + " K", cold, kelvin <= 10 ? 0xFF66C8FF : kelvin < 60 ? 0xFFFFC24A : 0xFFE0705A, -1, (float) (Math.log(60) / Math.log(300)));
        bar(c, 79, c.tr("gui.haldencollider.power"), Beam.si(stored) + "FE", buffer <= 0 ? 0 : (float) stored / buffer, 0xFFFF7A4A, -1, -1);
        bar(c, 97, c.tr("gui.haldencollider.run"), Math.round(progress * 100) + "%", progress, 0xFF7CF09A, -1, -1);

        c.text(c.tr("gui.haldencollider.voltage"), COL, DIAL_Y + 2, INK);
        button(c, COL + 62, DIAL_Y, BUTTON, "-", INK, hover == 1);
        button(c, COL + COL_W - BUTTON, DIAL_Y, BUTTON, "+", INK, hover == 2);
        String d = dial + "%";
        c.text(d, COL + 62 + BUTTON + (COL_W - 62 - 2 * BUTTON - c.width(d)) / 2, DIAL_Y + 2, dial > 100 ? AMBER : dial < 100 ? 0x9CD8FF : INK);
        c.text(c.tr("gui.haldencollider.draw", Beam.si(draw)), COL, DIAL_Y + 14, DIM);

        if (inputs > 0) {
            for (int i = 0; i < inputs + results; i++) {
                int x = iconX(i);
                c.fill(x - 1, ICON_Y - 1, x + 17, ICON_Y + 17, 0xFF0E1216);
                c.fill(x, ICON_Y, x + 17, ICON_Y + 17, EDGE);
                c.fill(x, ICON_Y, x + 16, ICON_Y + 16, 0xFF20262E);
                c.item(i, x, ICON_Y);
            }
            int ax = COL + inputs * 18 + 2;
            for (int i = 0; i < 4; i++) c.fill(ax + 3 + i, ICON_Y + 4 + i, ax + 4 + i, ICON_Y + 12 - i, 0xFF000000 | CYAN);
            c.fill(ax - 1, ICON_Y + 7, ax + 3, ICON_Y + 9, 0xFF000000 | CYAN);
            c.text(c.tr("gui.haldencollider.needs", number(need)), COL, ICON_Y - 11, top >= need ? GREEN : AMBER);
        }

        c.fill(8, NOTE_Y, WIDTH - 8, NOTE_Y + 33, DARK);
        c.fill(8, NOTE_Y, WIDTH - 8, NOTE_Y + 1, 0xFF0A0C10);
        c.fill(8, NOTE_Y, 10, NOTE_Y + 33, notices.isEmpty() ? 0xFF3C7A54 : 0xFFB83C30);
        if (notices.isEmpty()) c.text(c.tr("gui.haldencollider.fine"), 14, NOTE_Y + 4, 0x7CC896);
        for (int i = 0; i < Math.min(3, notices.size()); i++) {
            Line n = notices.get(i);
            boolean lit = hover == 10 + i && !n.where.isEmpty();
            c.text(n.text, 14, NOTE_Y + 4 + i * 10, lit ? 0xFFFFFF : 0xFFA090);
            c.text(n.where, WIDTH - 12 - c.width(n.where), NOTE_Y + 4 + i * 10, lit ? 0xFFFFFF : CYAN);
        }
    }

    private void button(Canvas c, int x, int y, int w, String s, int colour, boolean hover) {
        c.fill(x, y, x + w, y + BUTTON, 0xFF0A0C10);
        c.fill(x + 1, y + 1, x + w - 1, y + BUTTON - 1, hover ? 0xFF788492 : 0xFF4A545F);
        c.fill(x + 1, y + 1, x + w - 1, y + 2, hover ? 0xFFB0BCC8 : 0xFF77828E);
        c.text(s, x + (w - c.width(s) + 1) / 2, y + 2, hover ? 0xFFFFFF : colour);
    }

    private void bar(Canvas c, int y, String name, String value, float part, int colour, float tick, float mark) {
        c.text(name, COL, y, DIM);
        c.text(value, COL + COL_W - c.width(value), y, INK);
        int y0 = y + 9, y1 = y + 15, w = COL_W - 2;
        c.fill(COL, y0, COL + COL_W, y1, 0xFF0A0C10);
        c.fill(COL + 1, y0 + 1, COL + COL_W - 1, y1 - 1, 0xFF1C2229);
        int n = Math.round(Math.max(0, Math.min(1, part)) * w);
        c.fill(COL + 1, y0 + 1, COL + 1 + n, y1 - 1, colour);
        if (n > 0) c.fill(COL + 1, y0 + 1, COL + 1 + n, y0 + 2, mix(colour, 0xFFFFFFFF, 0.45F));
        if (mark >= 0) c.fill(COL + 1 + Math.round(mark * w), y0, COL + 2 + Math.round(mark * w), y1, 0xFF9CB0BE);
        if (tick >= 0) c.fill(COL + 1 + Math.round(tick * w), y0 - 1, COL + 3 + Math.round(tick * w), y1 + 1, 0xFFFFC24A);
    }

    /** The ring from above, with the light where it really is. */
    private void map(Canvas c, int hover) {
        c.fill(MAP_X, MAP_Y, MAP_X + MAP, MAP_Y + MAP, 0xFF0A0C10);
        c.fill(MAP_X + 1, MAP_Y + 1, MAP_X + MAP - 1, MAP_Y + MAP - 1, SCREEN);
        for (int i = 1; i < 6; i++) {
            c.fill(MAP_X + i * 17, MAP_Y + 1, MAP_X + i * 17 + 1, MAP_Y + MAP - 1, LINE);
            c.fill(MAP_X + 1, MAP_Y + i * 17, MAP_X + MAP - 1, MAP_Y + i * 17 + 1, LINE);
        }
        float mx = MAP_X + MAP / 2F, my = MAP_Y + MAP / 2F, r = 26 + 16F * Math.min(1, (slots - 16) / 80F);
        if (filled == 0) my -= 6;
        double one = Math.PI * 2 / slots;
        for (int q = 0; q < 4; q++) { // the lines between the quarters, each of which wants a magnet
            double a = start + (q - 0.5) * Math.PI / 2 - one / 2;
            for (int k = 0; k < 6; k++) spot(c, mx, my, a, r - 14 + k * 2, 0.5F, 0xFF1C5666);
        }
        int steps = Math.max(1, Math.round((float) (one * r / 1.6)));
        for (int i = 0; i < slots; i++) {
            int t = i < track.length ? track[i] : 0;
            boolean gap = t == 0, burnt = t > 0 && (t & 16) != 0;
            if (t == 32) continue;
            int kind = gap ? -1 : (t & 7) - 1;
            double a = start + i * one, half = one * (kind == 5 ? 1.45 : 0.40);
            int n = kind == 5 ? steps * 3 : steps;
            for (int k = 0; k <= n; k++) spot(c, mx, my, a - half + 2 * half * k / n, r, gap ? 0.5F : kind == 5 ? 4.5F : Math.min((float) (one * r * 0.6), kind == 0 ? 1.8F : 2.6F), gap ? 0xFF2F6E80 : burnt ? 0xFFFF6A2A : PARTS[kind]);
        }
        if (glow > 0.03F && closed) for (int b = 0; b < 5; b++) {
            double a = start + clock / 3 * one + b * Math.PI * 2 / 5;
            for (int k = 3; k >= 0; k--) spot(c, mx, my, a - k * 0.07, r, k == 0 ? 2 : 1.5F, k == 0 ? 0xFFFFFFFF : (0xC0 - k * 0x30) << 24 | beamColour & 0xFFFFFF);
        }
        if (filled > 0) return;
        String s = c.tr("gui.haldencollider.size", slots);
        c.text(s, MAP_X + (MAP - c.width(s)) / 2, SIZE_Y + 2, INK);
        button(c, MAP_X + 2, SIZE_Y, BUTTON, "-", INK, hover == 3);
        button(c, MAP_X + MAP - 2 - BUTTON, SIZE_Y, BUTTON, "+", INK, hover == 4);
    }

    private static void spot(Canvas c, float mx, float my, double a, float r, float w, int colour) {
        float x = mx + (float) Math.cos(a) * r, y = my + (float) Math.sin(a) * r;
        dot(c, x - w, y - w, x + w, y + w, colour);
    }

    private static void dot(Canvas c, float x0, float y0, float x1, float y1, int colour) {
        int a = Math.round(x0), b = Math.round(y0);
        c.fill(a, b, Math.max(a + 1, Math.round(x1)), Math.max(b + 1, Math.round(y1)), colour);
    }

    private static int mix(int a, int b, float t) {
        int out = 0xFF;
        for (int s = 16; s >= 0; s -= 8) out = out << 8 | Math.round((a >> s & 255) * (1 - t) + (b >> s & 255) * t);
        return out;
    }

    public static String number(float f) {
        return f < 10 && f != Math.round(f) ? String.format(Locale.ROOT, "%.1f", f) : String.valueOf(Math.round(f));
    }
}
