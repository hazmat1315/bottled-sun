package works.halden.replay.core;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * The replay on disk: a log that only grows. Eight bytes of name, one of version, then records of
 * type (1), packed length (4), checksum (4), packed bytes. A torn or damaged tail is cut off and the rest still plays.
 * Not thread safe: the client uses it from its one replay thread.
 */
public final class ReplayFile {
    private static final byte[] MAGIC = "HWREPLAY".getBytes(StandardCharsets.US_ASCII);
    private static final int VERSION = 1, HEAD = 9, MAX_RECORD = 32 << 20;
    private static final int PALETTE = 1, GROUND = 2, FRAME = 3, CAPTION = 4;

    public final Path path;
    private long good;
    private int frames;

    public ReplayFile(Path path) {
        this.path = path;
    }

    public long size() {
        return good;
    }

    public int frames() {
        return frames;
    }

    /** Reads everything that is whole. A missing file is an empty tape; a file from some other program is moved aside, not overwritten. */
    public Tape load() throws IOException {
        Tape tape = new Tape();
        good = 0;
        frames = 0;
        if (!Files.exists(path)) return tape;
        byte[] all = Files.readAllBytes(path);
        if (all.length < HEAD || !new String(all, 0, 8, StandardCharsets.US_ASCII).equals("HWREPLAY") || all[8] != VERSION) {
            if (all.length > 0) Files.move(path, path.resolveSibling(path.getFileName() + ".old"), StandardCopyOption.REPLACE_EXISTING);
            return tape;
        }
        good = HEAD;
        ByteBuffer in = ByteBuffer.wrap(all);
        in.position(HEAD);
        CRC32 crc = new CRC32();
        while (in.remaining() >= 9) {
            int type = in.get(), len = in.getInt(), sum = in.getInt();
            if (len < 0 || len > in.remaining()) break;
            crc.reset();
            crc.update(all, in.position(), len);
            if ((int) crc.getValue() != sum) break;
            try {
                Buf b = new Buf(inflate(all, in.position(), len));
                switch (type) {
                    case PALETTE -> {
                        int n = b.count(1 << 20);
                        for (int i = 0; i < n; i++) tape.palette.add(new Pal(b.text(), b.u8() << 16 | b.u8() << 8 | b.u8(), b.u8()));
                    }
                    case GROUND -> Frame.readTiles(b).long2ObjectEntrySet().forEach(e -> tape.ground.putIfAbsent(e.getLongKey(), e.getValue()));
                    case FRAME -> tape.frames.add(Frame.read(b));
                    case CAPTION -> tape.captions.add(Caption.read(b));
                    default -> { }   // from a later version: skip it, keep it
                }
            } catch (DataFormatException | RuntimeException e) {
                break;
            }
            in.position(in.position() + len);
            good = in.position();
        }
        frames = tape.frames.size();
        return tape;
    }

    public void palette(List<Pal> added) throws IOException {
        if (!added.isEmpty()) append(PALETTE, paletteBytes(added));
    }

    public void ground(Long2ObjectLinkedOpenHashMap<Int2ObjectOpenHashMap<int[]>> tiles) throws IOException {
        Buf b = new Buf();
        Frame.writeTiles(b, tiles);
        append(GROUND, b.bytes());
    }

    public void frame(Frame f) throws IOException {
        append(FRAME, f.write());
        frames++;
    }

    public void caption(Caption c) throws IOException {
        append(CAPTION, c.write());
    }

    /**
     * Keeps the file under a size and a number of frames by joining neighbours, oldest first, so recent work stays detailed.
     * Returns true if the file was rewritten.
     */
    public boolean thin(long maxBytes, int maxFrames) throws IOException {
        if (good <= maxBytes && frames <= maxFrames) return false;
        Tape t = load();
        byte[] out = pack(t);
        long goal = maxBytes * 3 / 4;
        int frameGoal = maxFrames * 3 / 4;
        while ((out.length > goal || t.frames.size() > frameGoal) && t.frames.size() > 24) {
            int joinable = Math.max(2, t.frames.size() * 2 / 3);
            List<Frame> next = new ArrayList<>(t.frames.size());
            for (int i = 0; i < t.frames.size(); i++) {
                Frame f = t.frames.get(i);
                // never across a move to another place: the camera needs both sides of that cut
                if (i + 1 < joinable && f.rect.touches(t.frames.get(i + 1).rect)) next.add(f.merge(t.frames.get(++i)));
                else next.add(f);
            }
            if (next.size() == t.frames.size()) break;
            t.frames.clear();
            t.frames.addAll(next);
            out = pack(t);
        }
        Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.write(tmp, out);
        replace(tmp, path);
        good = out.length;
        frames = t.frames.size();
        return true;
    }

    public static void replace(Path tmp, Path to) throws IOException {
        try {
            Files.move(tmp, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static byte[] pack(Tape t) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
        out.writeBytes(MAGIC);
        out.write(VERSION);
        out.writeBytes(record(PALETTE, paletteBytes(t.palette)));
        Buf g = new Buf();
        Frame.writeTiles(g, t.ground);
        out.writeBytes(record(GROUND, g.bytes()));
        for (Frame f : t.frames) out.writeBytes(record(FRAME, f.write()));
        for (Caption c : t.captions) out.writeBytes(record(CAPTION, c.write()));
        return out.toByteArray();
    }

    private static byte[] paletteBytes(List<Pal> added) {
        Buf b = new Buf();
        b.num(added.size());
        for (Pal p : added) {
            b.text(p.key());
            b.u8(p.rgb() >> 16);
            b.u8(p.rgb() >> 8);
            b.u8(p.rgb());
            b.u8(p.flags());
        }
        return b.bytes();
    }

    private void append(int type, byte[] plain) throws IOException {
        Files.createDirectories(path.toAbsolutePath().getParent());
        byte[] rec = record(type, plain);
        try (RandomAccessFile f = new RandomAccessFile(path.toFile(), "rw")) {
            if (good < HEAD) {
                f.setLength(0);
                f.write(MAGIC);
                f.write(VERSION);
                good = HEAD;
            } else if (f.length() > good) f.setLength(good);   // half a record from a crash
            f.seek(good);
            f.write(rec);
        }
        good += rec.length;
    }

    private static byte[] record(int type, byte[] plain) {
        byte[] z = deflate(plain);
        CRC32 crc = new CRC32();
        crc.update(z);
        return ByteBuffer.allocate(9 + z.length).put((byte) type).putInt(z.length).putInt((int) crc.getValue()).put(z).array();
    }

    static byte[] deflate(byte[] plain) {
        Deflater d = new Deflater(7);
        try {
            d.setInput(plain);
            d.finish();
            ByteArrayOutputStream out = new ByteArrayOutputStream(plain.length / 2 + 32);
            byte[] part = new byte[8192];
            while (!d.finished()) out.write(part, 0, d.deflate(part));
            return out.toByteArray();
        } finally {
            d.end();
        }
    }

    static byte[] inflate(byte[] all, int at, int len) throws DataFormatException {
        Inflater i = new Inflater();
        try {
            i.setInput(all, at, len);
            ByteArrayOutputStream out = new ByteArrayOutputStream(len * 3 + 32);
            byte[] part = new byte[8192];
            while (!i.finished()) {
                int n = i.inflate(part);
                if (n == 0 && (i.needsInput() || i.needsDictionary())) throw new DataFormatException("record ends early");
                out.write(part, 0, n);
                if (out.size() > MAX_RECORD) throw new DataFormatException("record too big");
            }
            return out.toByteArray();
        } finally {
            i.end();
        }
    }
}
