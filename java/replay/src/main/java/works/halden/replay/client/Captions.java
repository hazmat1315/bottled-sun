package works.halden.replay.client;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import works.halden.replay.core.Caption;
import works.halden.replay.core.Extras;
import works.halden.replay.core.Frame;
import works.halden.replay.core.Show;

/** The words around the picture. The same for the screen and for an export. */
final class Captions {
    private static final float STAY = 4.2F, LEAST = 1.7F, FADE = 0.3F;
    private static final int[][] SKY = {{0x18232C, 0x6B8794}, {0x25251F, 0x9A8F6A}, {0x2A2438, 0xC98A4B}, {0x0B0A1E, 0x4A3A78}};

    final List<Caption> all;
    private final Show show;
    private final float[] at;
    private int next, now = -1;
    private float age;

    Captions(Show show) {
        this.show = show;
        all = Extras.all(show);
        at = new float[all.size()];
        for (int i = 0; i < at.length; i++) at[i] = show.beginOf(all.get(i).play());
        jumped();
    }

    float at(int i) {
        return at[i];
    }

    Component text(int i) {
        Caption c = all.get(i);
        return c.literal() ? Component.literal(c.text()) : Component.translatable(c.text());
    }

    /** After a jump: the last thing said before this moment, if it was recent. */
    void jumped() {
        next = 0;
        while (next < at.length && at[next] <= show.time()) next++;
        now = next - 1;
        if (now >= 0) {
            age = show.time() - at[now];
            if (age > STAY) now = -1;
        }
    }

    void advance(float seconds) {
        age += seconds;
        if (now >= 0 && age > STAY && !show.over()) now = -1;
        if (next < at.length && at[next] <= show.time() && (now < 0 || age >= LEAST)) {
            // too far behind the picture: drop all but the latest few
            while (next + 3 < at.length && at[next + 3] <= show.time()) next++;
            now = next++;
            age = 0;
        }
    }

    /** Smog first, gold for the first sun, then the dark between the stars. */
    int[] sky() {
        double p = 0;
        if (all.stream().anyMatch(c -> c.id().startsWith("stage."))) {
            int stage = 0;
            for (int i = 0; i < all.size() && at[i] <= show.time(); i++) if (all.get(i).id().startsWith("stage.")) stage = Math.max(stage, Integer.parseInt(all.get(i).id().substring(6)));
            p = stage / 13.0;
        } else p = show.time() / show.length() * 0.66;
        if (Double.isNaN(eased)) eased = p;
        eased += (p - eased) * 0.03;
        double q = eased * (SKY.length - 1);
        int a = Mth.clamp((int) q, 0, SKY.length - 2);
        return new int[] {mix(SKY[a][0], SKY[a + 1][0], q - a), mix(SKY[a][1], SKY[a + 1][1], q - a)};
    }

    private double eased = Double.NaN;

    private static int mix(int a, int b, double t) {
        int r = 0xFF;
        for (int s = 16; s >= 0; s -= 8) r = r << 8 | (int) ((a >> s & 255) * (1 - t) + (b >> s & 255) * t);
        return r;
    }

    void draw(GuiGraphics g, Font font, int w, int h, int captionY) {
        Component title = Component.translatable("haldenreplay.title");
        g.drawString(font, title, 10, 10, 0xFFFFD25A);
        if (show.tape.frames.isEmpty()) return;
        g.drawString(font, Component.translatable("haldenreplay.day", (long) (show.day() / 24_000) + 1), 10, 22, 0xFFFFFFFF);
        long min = (long) (show.play() / 1200);
        Component time = Component.translatable("haldenreplay.time", min / 60, min % 60), blocks = Component.translatable("haldenreplay.blocks", String.format("%,d", show.blocks()));
        g.drawString(font, time, w - 10 - font.width(time), 10, 0xFFFFFFFF);
        g.drawString(font, blocks, w - 10 - font.width(blocks), 22, 0xFFC8D0D4);
        Frame f = show.tape.frames.get(Mth.clamp(show.frame(), show.first, show.tape.frames.size() - 1));
        Component date = Component.literal(java.time.LocalDate.ofEpochDay(f.date / 1440).format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", java.util.Locale.UK)));
        g.drawString(font, date, w - 10 - font.width(date), 34, 0xFF93A0A6);
        if (now < 0) return;
        float fade = Math.min(1, Math.min(age / FADE, show.over() ? 1 : (STAY - age) / FADE));
        int alpha = (int) (fade * 255);
        if (alpha < 8) return;
        List<FormattedCharSequence> lines = font.split(text(now), Math.min(w - 40, 360));
        int wide = 0;
        for (FormattedCharSequence l : lines) wide = Math.max(wide, font.width(l));
        int y = captionY - lines.size() * 11 - (int) ((1 - fade) * -4);
        g.fill(w / 2 - wide / 2 - 8, y - 5, w / 2 + wide / 2 + 8, y + lines.size() * 11 + 3, (int) (fade * 0x90) << 24);
        for (FormattedCharSequence l : lines) {
            g.drawString(font, l, w / 2 - font.width(l) / 2, y, alpha << 24 | 0xFFFFFF);
            y += 11;
        }
    }
}
