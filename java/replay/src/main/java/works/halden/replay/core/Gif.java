package works.halden.replay.core;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Writes an animated GIF one picture at a time: 255 colours chosen per picture, and pixels that did not change are left out. */
public final class Gif implements AutoCloseable {
    private static final int HASH = 9029;
    private static final int[] DITHER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    private final OutputStream out;
    private final int w, h, delay;
    private final int[] shown;
    private final byte[] index;
    private final int[] keys = new int[HASH], codes = new int[HASH];
    private final byte[] block = new byte[255];
    private int blockLen, bits, bitCount;
    private boolean first = true;

    /** delay: hundredths of a second for each picture. */
    public Gif(OutputStream out, int w, int h, int delay) throws IOException {
        this.out = out;
        this.w = w;
        this.h = h;
        this.delay = delay;
        shown = new int[w * h];
        index = new byte[w * h];
        out.write("GIF89a".getBytes(StandardCharsets.US_ASCII));
        u16(w);
        u16(h);
        out.write(new byte[] {0x70, 0, 0});
        out.write(new byte[] {0x21, (byte) 0xFF, 11});
        out.write("NETSCAPE2.0".getBytes(StandardCharsets.US_ASCII));
        out.write(new byte[] {3, 1, 0, 0, 0});   // for ever
    }

    /** Pixels as 0xRRGGBB, top row first. */
    public void add(int[] rgb, int hold) throws IOException {
        int[] count = new int[32768];
        for (int i = 0; i < rgb.length; i++) count[bin(rgb[i])]++;
        int[] pal = palette(count);
        short[] near = new short[32768];
        for (int i = 0; i < rgb.length; i++) {
            int c = rgb[i];
            if (!first && apart(c, shown[i]) < 14) {
                index[i] = (byte) 255;
                continue;
            }
            int d = (DITHER[(i / w & 3) * 4 + (i % w & 3)] - 8) / 2;
            int b = bin(clamp((c >> 16 & 255) + d) << 16 | clamp((c >> 8 & 255) + d) << 8 | clamp((c & 255) + d));
            if (near[b] == 0) near[b] = (short) (nearest(pal, spread(b)) + 1);
            index[i] = (byte) (near[b] - 1);
            shown[i] = pal[near[b] - 1];
        }
        out.write(new byte[] {0x21, (byte) 0xF9, 4, (byte) (first ? 4 : 5)});
        u16(hold > 0 ? hold : delay);
        out.write(255);
        out.write(0);
        out.write(0x2C);
        u16(0);
        u16(0);
        u16(w);
        u16(h);
        out.write(0x87);
        byte[] table = new byte[768];
        for (int i = 0; i < 255; i++) {
            table[i * 3] = (byte) (pal[i] >> 16);
            table[i * 3 + 1] = (byte) (pal[i] >> 8);
            table[i * 3 + 2] = (byte) pal[i];
        }
        out.write(table);
        lzw();
        first = false;
    }

    @Override
    public void close() throws IOException {
        out.write(0x3B);
        out.close();
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }

    private static int bin(int c) {
        return c >> 9 & 0x7C00 | c >> 6 & 0x3E0 | c >> 3 & 31;
    }

    private static int spread(int b) {
        int r = b >> 10, g = b >> 5 & 31, l = b & 31;
        return (r << 3 | r >> 2) << 16 | (g << 3 | g >> 2) << 8 | l << 3 | l >> 2;
    }

    private static int apart(int a, int b) {
        return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255));
    }

    private static int nearest(int[] pal, int c) {
        int best = 0, dist = Integer.MAX_VALUE, r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        for (int i = 0; i < 255; i++) {
            int x = (pal[i] >> 16 & 255) - r, y = (pal[i] >> 8 & 255) - g, z = (pal[i] & 255) - b, d = x * x * 2 + y * y * 4 + z * z;
            if (d < dist) {
                dist = d;
                best = i;
            }
        }
        return best;
    }

    /** Median cut over the 15 bit histogram. */
    private static int[] palette(int[] count) {
        int n = 0;
        int[] used = new int[32768];
        for (int i = 0; i < 32768; i++) if (count[i] > 0) used[n++] = i;
        List<int[]> boxes = new ArrayList<>(255);   // from, to, widest channel, score
        boxes.add(box(used, 0, n, count));
        while (boxes.size() < 255) {
            int pick = -1;
            for (int i = 0; i < boxes.size(); i++) if (boxes.get(i)[3] > 0 && (pick < 0 || boxes.get(i)[3] > boxes.get(pick)[3])) pick = i;
            if (pick < 0) break;
            int[] b = boxes.get(pick);
            int shift = b[2];
            long[] sorted = new long[b[1] - b[0]];
            long total = 0;
            for (int i = b[0]; i < b[1]; i++) {
                sorted[i - b[0]] = (long) (used[i] >> shift & 31) << 32 | used[i];
                total += count[used[i]];
            }
            Arrays.sort(sorted);
            long run = 0;
            int cut = b[0] + 1;
            for (int i = 0; i < sorted.length; i++) {
                used[b[0] + i] = (int) sorted[i];
                run += count[used[b[0] + i]];
                if (run <= total / 2) cut = b[0] + i + 1;
            }
            cut = Math.max(b[0] + 1, Math.min(cut, b[1] - 1));
            boxes.set(pick, box(used, b[0], cut, count));
            boxes.add(box(used, cut, b[1], count));
        }
        int[] pal = new int[255];
        for (int i = 0; i < boxes.size(); i++) {
            long r = 0, g = 0, l = 0, t = 0;
            for (int k = boxes.get(i)[0]; k < boxes.get(i)[1]; k++) {
                int c = spread(used[k]), m = count[used[k]];
                r += (long) (c >> 16) * m;
                g += (long) (c >> 8 & 255) * m;
                l += (long) (c & 255) * m;
                t += m;
            }
            if (t > 0) pal[i] = (int) (r / t) << 16 | (int) (g / t) << 8 | (int) (l / t);
        }
        return pal;
    }

    private static int[] box(int[] used, int from, int to, int[] count) {
        int widest = 0, width = 0;
        long total = 0;
        for (int i = from; i < to; i++) total += count[used[i]];
        for (int shift = 0; shift <= 10; shift += 5) {
            int lo = 31, hi = 0;
            for (int i = from; i < to; i++) {
                int v = used[i] >> shift & 31;
                lo = Math.min(lo, v);
                hi = Math.max(hi, v);
            }
            int size = (hi - lo) * (shift == 5 ? 3 : 2);
            if (size > width) {
                width = size;
                widest = shift;
            }
        }
        return new int[] {from, to, widest, to - from < 2 ? 0 : (int) (Math.sqrt(total) * width * 4)};
    }

    private void lzw() throws IOException {
        out.write(8);
        blockLen = bits = bitCount = 0;
        int size = 9, next = 258;
        Arrays.fill(keys, -1);
        put(256, size);
        int prefix = index[0] & 255;
        for (int i = 1; i < index.length; i++) {
            int c = index[i] & 255, key = prefix << 8 | c, slot = (key * 0x9E3779B1 >>> 8) % HASH;
            while (keys[slot] != -1 && keys[slot] != key) slot = slot + 1 == HASH ? 0 : slot + 1;
            if (keys[slot] == key) {
                prefix = codes[slot];
                continue;
            }
            put(prefix, size);
            prefix = c;
            if (next < 4096) {
                if (next == 1 << size) size++;
                keys[slot] = key;
                codes[slot] = next++;
            } else {
                put(256, size);
                Arrays.fill(keys, -1);
                size = 9;
                next = 258;
            }
        }
        put(prefix, size);
        put(257, size);
        if (bitCount > 0) octet(bits);
        flush();
        out.write(0);
    }

    private void put(int code, int size) throws IOException {
        bits |= code << bitCount;
        bitCount += size;
        while (bitCount >= 8) {
            octet(bits & 255);
            bits >>>= 8;
            bitCount -= 8;
        }
    }

    private void octet(int b) throws IOException {
        block[blockLen++] = (byte) b;
        if (blockLen == 255) flush();
    }

    private void flush() throws IOException {
        if (blockLen == 0) return;
        out.write(blockLen);
        out.write(block, 0, blockLen);
        blockLen = 0;
    }

    private void u16(int v) throws IOException {
        out.write(v & 255);
        out.write(v >> 8 & 255);
    }
}
