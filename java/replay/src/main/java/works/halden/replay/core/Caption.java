package works.halden.replay.core;

/** A line of text at a moment. The id keeps the same thing from being said twice. Text is a language key, or plain text if literal. */
public record Caption(String id, long play, long day, long date, boolean literal, String text) {
    byte[] write() {
        Buf b = new Buf();
        b.text(id);
        b.num(play);
        b.num(Math.max(0, day));
        b.num(date);
        b.u8(literal ? 1 : 0);
        b.text(text);
        return b.bytes();
    }

    static Caption read(Buf b) {
        return new Caption(b.text(), b.num(), b.num(), b.num(), b.u8() == 1, b.text());
    }
}
