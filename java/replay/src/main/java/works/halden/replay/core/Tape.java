package works.halden.replay.core;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.List;

/** A whole replay in memory. Palette numbers start at 1. */
public final class Tape {
    public final List<Pal> palette = new ArrayList<>();
    /** Every chunk as it was when first seen. */
    public final Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> ground = new Long2ObjectLinkedOpenHashMap<>();
    public final List<Frame> frames = new ArrayList<>();
    public final List<Caption> captions = new ArrayList<>();

    /** Frames before the player moved to where the factory really is, if next to nothing happened there. The show can skip these. */
    public int firstUseful() {
        int start = 0, work = 0;
        for (int i = 1; i < frames.size(); i++) {
            work += frames.get(i - 1).weight;
            if (!frames.get(i).rect.touches(frames.get(i - 1).rect)) {
                if (work < 150) start = i;
                work = 0;
            }
        }
        return start;
    }
}
