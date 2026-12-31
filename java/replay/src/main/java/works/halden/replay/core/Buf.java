package works.halden.replay.core;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** A growing byte array with variable length numbers. Small numbers take one byte. */
public final class Buf {
    public byte[] data;
    public int pos;
    public int end;

    public Buf() {
        data = new byte[256];
    }

    public Buf(byte[] bytes) {
        data = bytes;
        end = bytes.length;
    }

    public byte[] bytes() {
        return Arrays.copyOf(data, end);
    }

    public int left() {
        return end - pos;
    }

    public void u8(int v) {
        if (end == data.length) data = Arrays.copyOf(data, end * 2);
        data[end++] = (byte) v;
    }

    public void num(long v) {
        while ((v & ~127L) != 0) {
            u8((int) (v & 127) | 128);
            v >>>= 7;
        }
        u8((int) v);
    }

    /** Signed: 0, -1, 1, -2, 2 ... */
    public void zig(long v) {
        num(v << 1 ^ v >> 63);
    }

    public void text(String s) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        num(b.length);
        for (byte x : b) u8(x);
    }

    public int u8() {
        if (pos >= end) throw new IllegalStateException("record ends early");
        return data[pos++] & 255;
    }

    public long num() {
        long v = 0;
        for (int shift = 0; shift < 64; shift += 7) {
            int b = u8();
            v |= (long) (b & 127) << shift;
            if (b < 128) return v;
        }
        throw new IllegalStateException("number too long");
    }

    public int count(int max) {
        long v = num();
        if (v < 0 || v > max) throw new IllegalStateException("count out of range: " + v);
        return (int) v;
    }

    public long zig() {
        long v = num();
        return v >>> 1 ^ -(v & 1);
    }

    public String text() {
        int n = count(left());
        String s = new String(data, pos, n, StandardCharsets.UTF_8);
        pos += n;
        return s;
    }
}
