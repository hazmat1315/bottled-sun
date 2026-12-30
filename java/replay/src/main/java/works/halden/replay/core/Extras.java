package works.halden.replay.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Captions that need no recording, because the replay itself shows them: the first day, big numbers, anniversaries, a change of address. */
public final class Extras {
    private static final int[] BLOCKS = {100, 500, 1000, 2500, 5000, 10_000, 25_000, 50_000};
    private static final int[] DAYS = {7, 30, 100, 200, 365, 500, 1000};

    private Extras() {
    }

    public static List<Caption> all(Show show) {
        Tape t = show.tape;
        List<Caption> out = new ArrayList<>(t.captions);
        if (!t.frames.isEmpty()) {
            Frame a = t.frames.get(show.first);
            boolean new_ = a.play < 24_000;
            out.add(say(new_ ? "begin.new" : "begin.old", new Frame(0, a.day, a.date, a.rect, 0, a.tiles)));
            int start = show.blocksAt(show.first);
            for (int n : BLOCKS) for (int i = show.first; i < t.frames.size(); i++) if (show.blocksAt(i + 1) >= n) {
                if (start < n) out.add(say("blocks." + n, t.frames.get(i)));
                break;
            }
            long from = a.day / 24_000;
            for (int n : DAYS) for (int i = show.first; i < t.frames.size(); i++) if (t.frames.get(i).day / 24_000 + 1 >= n) {
                if (from + 1 < n) out.add(say("day." + n, t.frames.get(i)));
                break;
            }
            for (int i = show.first + 1; i < t.frames.size(); i++) if (!t.frames.get(i).rect.touches(t.frames.get(i - 1).rect)) out.add(say("moved", t.frames.get(i)));
        }
        out.sort(Comparator.comparingLong(Caption::play));
        Set<String> seen = new HashSet<>();
        out.removeIf(c -> !c.id().isEmpty() && !c.id().equals("moved") && !seen.add(c.id()));
        return out;
    }

    private static Caption say(String id, Frame f) {
        return new Caption(id, f.play, f.day, f.date, false, "haldenreplay.caption." + id);
    }
}
