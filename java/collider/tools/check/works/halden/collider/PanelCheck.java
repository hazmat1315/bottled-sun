package works.halden.collider;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import works.halden.collider.client.DeskPanel;

/** Draws the desk screen with the game's own letters. Arguments: en_us.json, the client's extra jar, out.png */
public final class PanelCheck {
    static BufferedImage font;
    static JsonObject lang;

    static int glyph(char ch) {
        if (ch == ' ') return 4;
        int gx = ch % 16 * 8, gy = ch / 16 * 8, w = 0;
        for (int x = 0; x < 8; x++) for (int y = 0; y < 8; y++) if ((font.getRGB(gx + x, gy + y) >>> 24) > 0) w = x + 1;
        return w + 1;
    }

    static DeskPanel.Canvas canvas(Graphics2D g, BufferedImage to, int ox, int oy) {
        return new DeskPanel.Canvas() {
            public void fill(int x0, int y0, int x1, int y1, int argb) {
                g.setColor(new Color(argb, true));
                g.fillRect(ox + x0, oy + y0, x1 - x0, y1 - y0);
            }

            public void text(String s, int x, int y, int rgb) {
                if (x + width(s) > DeskPanel.WIDTH - 3) System.out.println("TOO WIDE: " + s);
                for (char ch : s.toCharArray()) {
                    if (ch != ' ') for (int i = 0; i < 8; i++) for (int j = 0; j < 8; j++) if ((font.getRGB(ch % 16 * 8 + i, ch / 16 * 8 + j) >>> 24) > 0) to.setRGB(ox + x + i, oy + y + j, 0xFF000000 | rgb);
                    x += glyph(ch);
                }
            }

            public int width(String s) {
                int w = 0;
                for (char ch : s.toCharArray()) w += glyph(ch);
                return w;
            }

            public String tr(String key, Object... args) {
                return String.format(lang.get(key).getAsString(), args);
            }

            public List<String> wrap(String s, int width) {
                List<String> out = new ArrayList<>();
                StringBuilder b = new StringBuilder();
                for (String w : s.split(" ")) {
                    if (width(b + w) > width) {
                        out.add(b.toString().trim());
                        b.setLength(0);
                    }
                    b.append(w).append(' ');
                }
                out.add(b.toString().trim());
                if (out.size() > 2) System.out.println("MORE THAN TWO LINES: " + s);
                return out;
            }

            public void item(int icon, int x, int y) {
                g.setColor(new Color(Color.HSBtoRGB(icon * 0.23F + 0.1F, 0.6F, 0.9F)));
                g.fillOval(ox + x + 2, oy + y + 2, 12, 12);
            }
        };
    }

    /** letters as in ControllerBlockEntity.build; small letters are burnt, a space is a gap */
    static void ring(DeskPanel p, int slots, String letters) {
        p.slots = slots;
        p.across = RingShape.across(slots);
        p.start = Math.PI / 2;
        p.track = new byte[slots];
        p.filled = 0;
        for (int i = 0; i < slots; i++) {
            char ch = letters.charAt(i % letters.length());
            int k = "PMAxIDC".indexOf(Character.toUpperCase(ch));
            p.track[i] = ch == '.' ? 32 : k < 0 ? 0 : (byte) (k + 1 | (Character.isLowerCase(ch) ? 16 : 0));
            if (p.track[i] != 0) p.filled++;
            if (k == 1) p.magnets++;
            if (k == 2) p.cavities++;
        }
    }

    static String tr(String k, Object... a) {
        return String.format(lang.get(k).getAsString(), a);
    }

    public static void main(String[] a) throws Exception {
        lang = JsonParser.parseString(Files.readString(Path.of(a[0]))).getAsJsonObject();
        try (ZipFile z = new ZipFile(a[1])) {
            font = ImageIO.read(z.getInputStream(z.getEntry("assets/minecraft/textures/font/ascii.png")));
        }
        BufferedImage img = new BufferedImage(DeskPanel.WIDTH * 2 + 30, DeskPanel.HEIGHT * 2 + 30, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0x50606A));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        DeskPanel p = new DeskPanel();
        p.beam = 81.5F; p.top = 109.5F; p.need = 90; p.kelvin = 4; p.heat = 184; p.cooling = 240; p.progress = 0; p.stored = 212_000_000; p.buffer = 400_000_000; p.draw = 420_000; p.dial = 100;
        p.on = true; p.closed = true; p.status = 0x78F0FF; p.statusText = tr("status.haldencollider.ramp"); ring(p, 32, "PIPAMAAPCPAMAAC.D.AACAMAAPPAAMAAC"); p.clock = 3; p.glow = 0.8F; p.beamColour = 0x8A78FF; p.inputs = 2; p.results = 2;
        p.draw(canvas(g, img, 10, 10), 2);
        p = new DeskPanel();
        p.beam = 0; p.top = 0; p.need = 0; p.kelvin = 41; p.heat = 76; p.cooling = 60; p.stored = 3_100_000; p.buffer = 400_000_000; p.draw = 168_000; p.dial = 80;
        p.on = true; p.closed = true; p.status = 0xFF6A5A; p.statusText = tr("status.haldencollider.fault"); ring(p, 16, "PIAMAC.D.CpMAMAM");
        p.notices = List.of(new DeskPanel.Line(tr("notice.haldencollider.no_power"), ""), new DeskPanel.Line(tr("fault.haldencollider.scorched"), "-1204 -58 30288"), new DeskPanel.Line(tr("fault.haldencollider.hall", 113), "-1204 -58 30288"));
        p.draw(canvas(g, img, DeskPanel.WIDTH + 20, 10), 11);
        p = new DeskPanel();
        p.beam = 210; p.top = 211; p.need = 110; p.kelvin = 28; p.heat = 452; p.cooling = 400; p.progress = 0.62F; p.stored = 390_000_000; p.buffer = 400_000_000; p.draw = 4_024_000; p.dial = 130;
        p.on = true; p.closed = true; p.status = 0xFFC850; p.statusText = tr("status.haldencollider.low_power", Beam.si(13_000_000)); ring(p, 96, "PIPAMAAPCPAMAAC.D.AACAMAAPPAAMAACPPAAPAAMAAPCAAPP"); p.glow = 1; p.clock = 40; p.beamColour = 0xD8A0FF; p.inputs = 1; p.results = 4;
        p.draw(canvas(g, img, 10, DeskPanel.HEIGHT + 20), 0);
        p = new DeskPanel();
        p.kelvin = 293; p.buffer = 400_000_000; p.dial = 100; p.on = false; p.status = 0xFF6A5A; p.statusText = tr("status.haldencollider.empty"); ring(p, 24, " ");
        p.notices = List.of(new DeskPanel.Line(tr("fault.haldencollider.empty", 24), ""));
        p.draw(canvas(g, img, DeskPanel.WIDTH + 20, DeskPanel.HEIGHT + 20), -1);
        for (String k : lang.keySet()) { // every line that can appear in a narrow place
            int w = canvas(g, img, 0, 0).width(String.format(lang.get(k).getAsString(), 113, 113, 113));
            if (k.startsWith("fault.") && w > (k.contains("no_") || k.contains("short") ? 225 : 142)) System.out.println("LONG " + w + " " + k);
            if (k.startsWith("notice.") && w > 225) System.out.println("LONG " + w + " " + k);
            if (k.startsWith("status.")) canvas(g, img, 0, 0).wrap(String.format(lang.get(k).getAsString(), 400, "13.0 M "), 126);
        }
        BufferedImage big = new BufferedImage(img.getWidth() * 2, img.getHeight() * 2, BufferedImage.TYPE_INT_RGB);
        big.createGraphics().drawImage(img, 0, 0, big.getWidth(), big.getHeight(), null);
        ImageIO.write(big, "png", new File(a[2]));
    }
}
