package works.halden.replay;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** One caption from a script. */
public record Line(String text) implements CustomPacketPayload {
    public static final Type<Line> TYPE = new Type<>(HaldenReplay.id("line"));
    private static final int MAX = 200;
    public static final StreamCodec<RegistryFriendlyByteBuf, Line> CODEC = StreamCodec.of(
            (b, l) -> b.writeUtf(l.text.length() > MAX ? l.text.substring(0, MAX) : l.text, MAX), b -> new Line(b.readUtf(MAX)));

    @Override
    public Type<Line> type() {
        return TYPE;
    }
}
