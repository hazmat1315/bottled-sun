package works.halden.replay;

import java.util.function.Consumer;

/** Where messages from the server go. The client half puts its own handlers here, so this side never names a client class. */
public final class Inbox {
    public static Consumer<Marks> marks = m -> { };
    public static Consumer<Line> line = l -> { };

    private Inbox() {
    }
}
